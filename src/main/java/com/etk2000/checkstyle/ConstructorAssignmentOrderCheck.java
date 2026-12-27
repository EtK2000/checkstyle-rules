package com.etk2000.checkstyle;

import com.etk2000.checkstyle.ast.AstQuery;
import com.etk2000.checkstyle.ast.AstResolve;
import com.etk2000.checkstyle.ast.AstText;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Checkstyle check that enforces field assignments in constructors and
 * instance initializers are ordered in three groups:
 * (1) simple one-line assignments without movable local variables,
 * (2) multi-line assignments without movable local variables,
 * (3) assignments that use movable local variables (sub-grouped by variable
 * declaration order). A local is movable only when no other statement sits
 * between its declaration and the assignment; one declared above such a
 * statement is a fixed input.
 * Within each group/sub-group, assignments must be alphabetical by field
 * name, with field-to-field dependency exceptions. An assignment whose field
 * the statement right after its run reads is pinned there, and is left out
 * of the ordering.
 */
public class ConstructorAssignmentOrderCheck extends AbstractAstCheck {
	/**
	 * One {@code this.field = ...} assignment in a constructor/initializer body: its {@code EXPR}
	 * node, the assigned field name, its {@link #GROUP_SIMPLE}/{@link #GROUP_MULTI}/{@link #GROUP_VAR}
	 * group, the {@code subGroup} (max declaration order of the movable locals it references,
	 * {@code -1} outside {@code GROUP_VAR}), {@code fieldRefs} (the other assigned fields its RHS
	 * reads, for dependency ordering), {@code usedVars} (the movable local variables its RHS reads),
	 * the 0-based {@code startLine}/{@code endLine} span of its source text (a multi-line assignment,
	 * e.g. an anonymous class or text block, spans more than one line), and whether it is
	 * {@code pinned}: a local declared after the last assignment of its run (a sequence of
	 * assignments and local declarations), or the statement right after the run, reads its field, so
	 * it stays at the end of that run.
	 */
	public record Assignment(
			@Nonnull DetailAST ast,
			@Nonnull String fieldName,
			int group,
			int subGroup,
			@Nonnull Set<String> fieldRefs,
			@Nonnull Set<String> usedVars,
			int startLine,
			int endLine,
			boolean pinned
	) {}

	/**
	 * The classified body: its {@code this.field} assignments and local-var declarations (both in
	 * source order), plus the 0-based lines occupied by any other top-level statement (a bare call,
	 * a non-{@code this} assignment).
	 */
	public record BodyClassification(
			@Nonnull List<Assignment> assignments,
			@Nonnull List<LocalVar> localVars,
			@Nonnull Set<Integer> statementLines
	) {}

	/**
	 * A local variable declared in the body: its {@code VARIABLE_DEF} node, name, 0-based
	 * declaration order, the 0-based {@code startLine}/{@code endLine} span of its source text (a
	 * declaration whose initializer wraps spans more than one line), {@code usedVars} (the
	 * earlier movable local variables its initializer reads), and {@code fieldRefs} (the assigned
	 * fields its initializer reads).
	 */
	public record LocalVar(
			@Nonnull DetailAST ast,
			@Nonnull String name,
			int order,
			int startLine,
			int endLine,
			@Nonnull Set<String> usedVars,
			@Nonnull Set<String> fieldRefs
	) {}

	/** The 0-based line span the fixer rewrites and the local variables declared inside it. */
	public record Region(int start, int end, @Nonnull List<LocalVar> vars) {}

	public static final int GROUP_MULTI = 1;
	public static final int GROUP_SIMPLE = 0;
	public static final int GROUP_VAR = 2;
	private static final String MSG_DEPENDENCY = "constructor.assign.dependency";
	private static final String MSG_MULTI_BEFORE_SIMPLE = "constructor.assign.multi.before.simple";
	private static final String MSG_NON_VAR_BEFORE_VAR = "constructor.assign.non.var.before.var";
	private static final String MSG_ORDER = "constructor.assign.order";
	private static final String MSG_VAR_GROUP_ORDER = "constructor.assign.var.group.order";
	private static final String THIS_RECEIVER = "this";

	private static void addRoot(@Nonnull Set<String> receivers, @Nonnull DetailAST expression) {
		final var root = receiverRoot(expression);
		if (root != null)
			receivers.add(root);
	}

	/**
	 * Locates the constructor/instance-initializer body {@code SLIST} that owns the assignment the
	 * check reported at {@code (line, column)} (0-based), or {@code null} when no {@code EXPR} sits
	 * there or the enclosing block is not a constructor/initializer body.
	 */
	@CheckReturnValue
	@Nullable
	public static DetailAST bodyAt(@Nonnull DetailAST root, int line, int column) {
		final var expr = AstQuery.findNodeAt(root, line, column, node -> node.getType() == TokenTypes.EXPR);
		if (expr == null)
			return null;
		final var body = expr.getParent();
		if (body == null || body.getType() != TokenTypes.SLIST)
			return null;
		final var owner = body.getParent();
		if (owner == null)
			return null;
		return switch (owner.getType()) {
			case TokenTypes.COMPACT_CTOR_DEF, TokenTypes.CTOR_DEF, TokenTypes.INSTANCE_INIT -> body;
			default -> null;
		};
	}

	/**
	 * Classifies a constructor/initializer {@code SLIST} body into its {@code this.field}
	 * assignments and local-var declarations, computing each assignment's group, sub-group,
	 * field-dependency set, referenced movable local variables, source-line span and pinning, and
	 * collecting the lines of any other top-level statement.
	 */
	@CheckReturnValue
	@Nonnull
	public static BodyClassification classify(@Nonnull DetailAST body) {
		final var localVarOrder = new HashMap<String, Integer>();
		final var localVars = new ArrayList<LocalVar>();
		final var movableVarNames = new HashSet<String>();
		final var pinned = new HashSet<Integer>();
		final var statementLines = new HashSet<Integer>();
		final var trailingLocalPins = new HashSet<Integer>();
		var runStart = 0;
		final var scanned = new ArrayList<Assignment>();

		for (var child = body.getFirstChild(); child != null; child = child.getNextSibling()) {
			if (child.getType() == TokenTypes.VARIABLE_DEF) {
				final var ident = child.findFirstToken(TokenTypes.IDENT);
				if (ident != null) {
					final var varUsedVars = new HashSet<String>();
					final var init = child.findFirstToken(TokenTypes.ASSIGN);
					if (init != null) {
						collectLocalVarReferences(init, movableVarNames, varUsedVars);
						if (scanned.size() > runStart)
							pinFieldsReadBy(init.getFirstChild(), scanned, runStart, trailingLocalPins);
					}
					localVarOrder.put(ident.getText(), localVars.size());
					localVars.add(new LocalVar(
							child,
							ident.getText(),
							localVars.size(),
							child.getLineNo() - 1,
							AstQuery.lastLine(child) - 1,
							Set.copyOf(varUsedVars),
							Set.of()
					));
					movableVarNames.add(ident.getText());
				}
				continue;
			}

			if (child.getType() == TokenTypes.EXPR) {
				final var fieldName = extractFieldName(child);
				if (fieldName != null) {
					final var usedVars = new HashSet<String>();
					final var assign = child.getFirstChild();
					if (assign != null && assign.getChildCount() > 1)
						collectLocalVarReferences(assign.getLastChild(), movableVarNames, usedVars);

					// an EXPR takes the line of its operator, so `this.beta` / `= 1;` would start on the `=` line
					final var firstLine = AstQuery.firstLine(child);
					final int group;
					final int subGroup;
					if (usedVars.isEmpty()) {
						group = AstQuery.lastLine(child) > firstLine ? GROUP_MULTI : GROUP_SIMPLE;
						subGroup = -1;
					}
					else {
						group = GROUP_VAR;
						subGroup = usedVars.stream()
								.mapToInt(v -> localVarOrder.getOrDefault(v, -1))
								.max()
								.orElse(-1);
					}

					scanned.add(new Assignment(
							child,
							fieldName,
							group,
							subGroup,
							Set.of(),
							Set.copyOf(usedVars),
							firstLine - 1,
							AstQuery.lastLine(child) - 1,
							false
					));
					trailingLocalPins.clear();
					continue;
				}
			}

			if (child.getType() == TokenTypes.RCURLY || child.getType() == TokenTypes.SEMI)
				continue;
			for (var ln = AstQuery.firstLine(child); ln <= AstQuery.lastLine(child); ++ln)
				statementLines.add(ln - 1);
			// the comma between the declarators of `int a, b;` ends no run
			if (child.getType() == TokenTypes.COMMA)
				continue;

			if (scanned.size() > runStart)
				pinFieldsReadBy(child, scanned, runStart, pinned);
			pinned.addAll(trailingLocalPins);
			movableVarNames.clear();
			runStart = scanned.size();
		}
		pinned.addAll(trailingLocalPins);

		final var assignedFields = new HashSet<String>();
		for (var info : scanned)
			assignedFields.add(info.fieldName());

		final var vars = new ArrayList<LocalVar>(localVars.size());
		for (var lv : localVars) {
			final var init = lv.ast().findFirstToken(TokenTypes.ASSIGN);
			vars.add(new LocalVar(
					lv.ast(),
					lv.name(),
					lv.order(),
					lv.startLine(),
					lv.endLine(),
					lv.usedVars(),
					fieldReferences(init == null ? null : init.getFirstChild(), assignedFields)
			));
		}

		final var assignments = new ArrayList<Assignment>(scanned.size());
		for (var i = 0; i < scanned.size(); ++i) {
			final var info = scanned.get(i);
			final var assign = info.ast().getFirstChild();
			final var fieldRefs = fieldReferences(
					assign != null && assign.getChildCount() > 1 ? assign.getLastChild() : null,
					assignedFields
			);
			assignments.add(new Assignment(
					info.ast(),
					info.fieldName(),
					info.group(),
					info.subGroup(),
					fieldRefs,
					info.usedVars(),
					info.startLine(),
					info.endLine(),
					pinned.contains(i)
			));
		}

		return new BodyClassification(assignments, vars, statementLines);
	}

	/**
	 * Collects into {@code read} the {@code fields} that {@code root} reads, through a
	 * {@code this.field} access ({@link #isOwnThis}, always a field, whatever shadows it) or a bare
	 * name that binds the field ({@link #readsField}). Member accesses on another receiver
	 * ({@code other.field}, an outer class's {@code Outer.this.field}),
	 * method-call and method-reference names ({@code field()}, {@code this::field}), {@code case}
	 * constants and declared names are no field reads.
	 */
	private static void collectFieldReferences(
			@Nonnull DetailAST root,
			@Nonnull Set<String> fields,
			@Nonnull Set<String> read
	) {
		final var stack = new ArrayDeque<DetailAST>();
		stack.push(root);
		while (!stack.isEmpty()) {
			final var ast = stack.pop();
			if (ast.getType() == TokenTypes.DOT) {
				final var receiver = ast.getFirstChild();
				if (receiver == null)
					continue;
				final var memberName = ast.getLastChild().getType() == TokenTypes.IDENT ? ast.getLastChild() : null;
				if (memberName != null
						&& isOwnThis(receiver, root)
						&& fields.contains(memberName.getText()))
					read.add(memberName.getText());
				// a parenthesized receiver, `(flag ? a : b).x`, puts its parens beside it, so every
				// child but the member name is part of the receiver, and `this.new Inner(beta)` has
				// no member name at all
				for (var child = receiver; child != memberName; child = child.getNextSibling())
					stack.push(child);
				continue;
			}
			if (ast.getType() == TokenTypes.IDENT) {
				if (fields.contains(ast.getText())
						&& !isCallNameOrCaseConstant(ast)
						&& !isDeclaredName(ast)
						&& readsField(ast, root))
					read.add(ast.getText());
				continue;
			}
			for (var child = ast.getFirstChild(); child != null; child = child.getNextSibling())
				stack.push(child);
		}
	}

	private static void collectLocalVarReferences(
			@Nonnull DetailAST root,
			@Nonnull Set<String> localVarNames,
			@Nonnull Set<String> result
	) {
		final var stack = new ArrayDeque<DetailAST>();
		stack.push(root);
		while (!stack.isEmpty()) {
			final var ast = stack.pop();
			// skip this.field patterns entirely (the IDENT child is a field name, not a local var)
			if (ast.getType() == TokenTypes.DOT
					&& AstQuery.isThisReference(ast.getFirstChild(), false)
					&& ast.getLastChild().getType() == TokenTypes.IDENT)
				continue;

			if (ast.getType() == TokenTypes.IDENT && localVarNames.contains(ast.getText()))
				result.add(ast.getText());

			for (var child = ast.getFirstChild(); child != null; child = child.getNextSibling())
				stack.push(child);
		}
	}

	/**
	 * Whether the {@code new} expression {@code creation} instantiates an inner class whose
	 * construction runs code that could read {@code this}: an anonymous class of any supertype but
	 * {@code Object} (whose constructor could call an overridden method; an {@code Object} one runs
	 * only its own body, which the caller scans like the rest of the value), or a same-file local
	 * class or non-static member class of anything but an interface or annotation (whose member
	 * classes are implicitly static). A type this file does not declare counts as no inner class.
	 */
	@CheckReturnValue
	private static boolean createsInnerInstance(@Nonnull DetailAST creation) {
		final var name = AstText.typeName(creation.getFirstChild());
		if (creation.findFirstToken(TokenTypes.OBJBLOCK) != null)
			return !"Object".equals(name) && !"java.lang.Object".equals(name);
		if (name == null)
			return false;
		final DetailAST type;
		if (name.contains("."))
			type = AstResolve.sameFileClassDef(creation, name);
		else {
			final var body = AstResolve.sameFileTypeBody(creation, name);
			type = body == null ? null : body.getParent();
		}
		if (type == null
				|| type.getType() != TokenTypes.CLASS_DEF
				|| AstQuery.hasModifier(type, TokenTypes.LITERAL_STATIC))
			return false;
		final var scope = type.getParent();
		if (scope == null)
			return false;
		if (scope.getType() == TokenTypes.SLIST)
			return true;
		final var owner = scope.getParent();
		return scope.getType() == TokenTypes.OBJBLOCK
				&& owner != null
				&& owner.getType() != TokenTypes.ANNOTATION_DEF
				&& owner.getType() != TokenTypes.INTERFACE_DEF;
	}

	/**
	 * Computes each region var's emission slot: the index in {@code ordered} of the earliest
	 * assignment that needs it, either directly or through another var that needs it, or
	 * {@link Integer#MAX_VALUE} when no assignment needs it (emitted at the tail). A var dependency
	 * always points at an earlier declaration, so propagating a dependent's slot down to the var it
	 * reads (processing later declarations first) reaches a fixed point in one backward pass.
	 */
	@CheckReturnValue
	@Nonnull
	public static int[] emissionSlots(@Nonnull List<Assignment> ordered, @Nonnull List<LocalVar> regionVars) {
		final var slot = new int[regionVars.size()];
		for (var i = 0; i < regionVars.size(); ++i) {
			slot[i] = Integer.MAX_VALUE;
			for (var a = 0; a < ordered.size(); ++a) {
				if (ordered.get(a).usedVars().contains(regionVars.get(i).name())) {
					slot[i] = a;
					break;
				}
			}
		}
		for (var i = regionVars.size() - 1; i >= 0; --i) {
			for (var j = i + 1; j < regionVars.size(); ++j) {
				if (regionVars.get(j).usedVars().contains(regionVars.get(i).name()))
					slot[i] = Math.min(slot[i], slot[j]);
			}
		}
		return slot;
	}

	/** The name of the type whose body holds {@code node}, or {@code null} inside an anonymous class. */
	@CheckReturnValue
	@Nullable
	private static String enclosingTypeName(@Nonnull DetailAST node) {
		for (var current = node.getParent(); current != null; current = current.getParent()) {
			final var type = current.getType();
			if (type == TokenTypes.CLASS_DEF
					|| type == TokenTypes.ENUM_DEF
					|| type == TokenTypes.INTERFACE_DEF
					|| type == TokenTypes.RECORD_DEF)
				return current.findFirstToken(TokenTypes.IDENT).getText();
			if (type == TokenTypes.LITERAL_NEW && current.findFirstToken(TokenTypes.OBJBLOCK) != null)
				return null;
		}
		return null;
	}

	/**
	 * Extends {@code regionStart} upward over the contiguous run of local-variable declarations
	 * immediately above the first assignment (blank lines between them are skipped). A leading var
	 * group must travel with the assignment that uses it, so it belongs to the reordered region.
	 */
	@CheckReturnValue
	private static int extendOverLeadingVars(
			@Nonnull List<String> lines,
			@Nonnull List<LocalVar> localVars,
			int regionStart,
			int bodyStartLine
	) {
		var start = regionStart;
		for (;;) {
			var i = start - 1;
			while (i > bodyStartLine && lines.get(i).isBlank())
				--i;
			if (i <= bodyStartLine)
				break;
			final var lv = varEndingAt(localVars, i);
			if (lv == null || lv.startLine() <= bodyStartLine)
				break;
			start = lv.startLine();
		}
		return start;
	}

	@CheckReturnValue
	@Nullable
	private static String extractFieldName(@Nonnull DetailAST exprStatement) {
		final var expr = exprStatement.getFirstChild();
		if (expr == null || expr.getType() != TokenTypes.ASSIGN)
			return null;

		final var lhs = expr.getFirstChild();
		if (lhs == null || lhs.getType() != TokenTypes.DOT)
			return null;

		final var thisToken = lhs.getFirstChild();
		if (thisToken == null || thisToken.getType() != TokenTypes.LITERAL_THIS)
			return null;

		final var fieldIdent = thisToken.getNextSibling();
		if (fieldIdent == null || fieldIdent.getType() != TokenTypes.IDENT)
			return null;

		return fieldIdent.getText();
	}

	/**
	 * Returns the {@code assignedFields} that {@code value} (an assignment's RHS, a local's
	 * initializer or a statement) reads ({@link #collectFieldReferences}).
	 */
	@CheckReturnValue
	@Nonnull
	private static Set<String> fieldReferences(@Nullable DetailAST value, @Nonnull Set<String> assignedFields) {
		final var read = new HashSet<String>();
		if (value != null)
			collectFieldReferences(value, assignedFields, read);
		return read;
	}

	/**
	 * Whether {@code ident} is the name of a method call or method reference ({@code this::alpha}),
	 * or a {@code case} constant (an enum constant or a compile-time constant, never a field a
	 * constructor assigns).
	 */
	@CheckReturnValue
	private static boolean isCallNameOrCaseConstant(@Nonnull DetailAST ident) {
		final var parent = ident.getParent();
		if (parent == null)
			return false;
		if (parent.getType() == TokenTypes.METHOD_CALL)
			return parent.getFirstChild() == ident;
		if (parent.getType() == TokenTypes.METHOD_REF)
			return parent.getFirstChild() != ident;
		final var label = parent.getParent();
		return parent.getType() == TokenTypes.EXPR && label != null && label.getType() == TokenTypes.LITERAL_CASE;
	}

	/** Whether {@code ident} is the name a method, variable or pattern variable declaration introduces. */
	@CheckReturnValue
	private static boolean isDeclaredName(@Nonnull DetailAST ident) {
		final var parent = ident.getParent();
		return AstQuery.isDeclaratorName(ident)
				|| parent.getType() == TokenTypes.METHOD_DEF
				|| parent.getType() == TokenTypes.PATTERN_VARIABLE_DEF;
	}

	/** Whether {@code node} is {@code ancestor} or lies beneath it. */
	@CheckReturnValue
	private static boolean isInside(@Nonnull DetailAST node, @Nonnull DetailAST ancestor) {
		for (var current = node; current != null; current = current.getParent()) {
			if (current == ancestor)
				return true;
		}
		return false;
	}

	/**
	 * Whether {@code receiver} is {@code this}, or a qualified {@code Owner.this} naming the type whose
	 * body holds {@code site}. An outer class's {@code Outer.this} is another object.
	 */
	@CheckReturnValue
	private static boolean isOwnThis(@Nonnull DetailAST receiver, @Nonnull DetailAST site) {
		if (receiver.getType() == TokenTypes.LITERAL_THIS)
			return true;
		if (receiver.getType() != TokenTypes.DOT || receiver.getLastChild().getType() != TokenTypes.LITERAL_THIS)
			return false;
		final var qualifier = receiver.getFirstChild();
		return qualifier.getType() == TokenTypes.IDENT && qualifier.getText().equals(enclosingTypeName(site));
	}

	/**
	 * Whether {@code node} sits in the argument list of a call or {@code new} expression inside
	 * {@code value}, where the callee could invoke it.
	 */
	@CheckReturnValue
	private static boolean isPassedToCall(@Nonnull DetailAST node, @Nonnull DetailAST value) {
		for (var current = node.getParent(); current != null && current != value; current = current.getParent()) {
			if (current.getType() == TokenTypes.ELIST)
				return true;
		}
		return false;
	}

	/**
	 * Orders the assignments by group, sub-group, and field name, with the pinned ones last in their
	 * input order, then refines that order with a stable topological sort so a field is assigned
	 * before any assignment that reads it (Kahn's, always taking the assignment earliest in the
	 * initial order among those with no unplaced dependency). Returns {@code null} when a
	 * field-dependency cycle leaves some assignment permanently blocked, since no order satisfies
	 * every dependency.
	 */
	@CheckReturnValue
	@Nullable
	public static List<Assignment> orderByDependency(@Nonnull List<Assignment> assignments) {
		final var sorted = new ArrayList<Assignment>(assignments.size());
		final var pinned = new ArrayList<Assignment>();
		for (var a : assignments)
			(a.pinned() ? pinned : sorted).add(a);
		sorted.sort(Comparator
				.comparingInt(Assignment::group)
				.thenComparingInt(Assignment::subGroup)
				.thenComparing(Assignment::fieldName, String.CASE_INSENSITIVE_ORDER));
		sorted.addAll(pinned);

		final var n = sorted.size();
		final var indegree = new int[n];
		final var dependents = new ArrayList<List<Integer>>(n);
		for (var i = 0; i < n; ++i)
			dependents.add(new ArrayList<>());
		for (var a = 0; a < n; ++a) {
			for (var b = 0; b < n; ++b) {
				if (a != b && sorted.get(a).fieldRefs().contains(sorted.get(b).fieldName())) {
					++indegree[a];
					dependents.get(b).add(a);
				}
			}
		}
		final var ordered = new ArrayList<Assignment>(n);
		final var emitted = new boolean[n];
		for (var step = 0; step < n; ++step) {
			var pick = -1;
			for (var i = 0; i < n; ++i) {
				if (!emitted[i] && indegree[i] == 0) {
					pick = i;
					break;
				}
			}
			if (pick < 0)
				return null;
			ordered.add(sorted.get(pick));
			emitted[pick] = true;
			for (var d : dependents.get(pick))
				--indegree[d];
		}
		return ordered;
	}

	/**
	 * Adds to {@code pinned} the index of every assignment of the run starting at {@code runStart}
	 * whose field {@code reader} reads.
	 */
	private static void pinFieldsReadBy(
			@Nullable DetailAST reader,
			@Nonnull List<Assignment> scanned,
			int runStart,
			@Nonnull Set<Integer> pinned
	) {
		final var runFields = new HashSet<String>();
		for (var i = runStart; i < scanned.size(); ++i)
			runFields.add(scanned.get(i).fieldName());
		final var read = fieldReferences(reader, runFields);
		for (var i = runStart; i < scanned.size(); ++i) {
			if (read.contains(scanned.get(i).fieldName()))
				pinned.add(i);
		}
	}

	/**
	 * Whether the bare name {@code ident} in {@code value} binds a field of the enclosing type rather
	 * than a pattern variable, a local, a parameter (an implicitly typed lambda's included) or a
	 * resource, or the field of a class declared inside {@code value}. A name nothing in the file
	 * binds may be a field inherited from outside it, so it counts as a field.
	 */
	@CheckReturnValue
	private static boolean readsField(@Nonnull DetailAST ident, @Nonnull DetailAST value) {
		final var name = ident.getText();
		if (AstResolve.patternVariableInScope(ident, name) != null)
			return false;
		final var declarator = AstResolve.variableDeclarator(ident, name);
		if (declarator == null)
			return ProvenTypes.nakedParameterLambda(ident, name) == null;
		return declarator.getParent().getType() == TokenTypes.OBJBLOCK && !isInside(declarator, value);
	}

	/** Whether {@code from} reads the field of a pinned assignment, directly or transitively. */
	@CheckReturnValue
	private static boolean readsPinnedField(@Nonnull List<Assignment> assignments, @Nonnull Assignment from) {
		for (var assignment : assignments) {
			if (assignment.pinned() && readsTransitively(assignments, from, assignment.fieldName()))
				return true;
		}
		return false;
	}

	/**
	 * Whether {@code from} reads {@code fieldName}, directly or through the fields it reads and the
	 * fields those assignments read in turn.
	 */
	@CheckReturnValue
	private static boolean readsTransitively(
			@Nonnull List<Assignment> assignments, @Nonnull Assignment from, @Nonnull String fieldName
	) {
		final var seen = new HashSet<String>();
		final var pending = new ArrayDeque<>(from.fieldRefs());
		while (!pending.isEmpty()) {
			final var read = pending.pop();
			if (read.equals(fieldName))
				return true;
			if (!seen.add(read))
				continue;
			for (var assignment : assignments) {
				if (assignment.fieldName().equals(read))
					pending.addAll(assignment.fieldRefs());
			}
		}
		return false;
	}

	/**
	 * The root of the receiver chain {@code expression} (a call or an argument) starts at:
	 * {@code this} for an implicit-{@code this} or {@code super} call and for {@code this} or
	 * {@code Outer.this} itself, the leftmost name otherwise, or {@code null} when the chain starts at
	 * something else (a literal, a {@code new} expression).
	 */
	@CheckReturnValue
	@Nullable
	private static String receiverRoot(@Nonnull DetailAST expression) {
		var node = expression;
		for (;;) {
			switch (node.getType()) {
				case TokenTypes.DOT -> {
					if (AstQuery.isThisReference(node, true))
						return THIS_RECEIVER;
					node = node.getFirstChild();
					while (node.getType() == TokenTypes.LPAREN)
						node = node.getNextSibling();
				}
				case TokenTypes.IDENT -> {
					return node.getText();
				}
				case TokenTypes.INDEX_OP -> node = node.getFirstChild();
				case TokenTypes.LITERAL_SUPER, TokenTypes.LITERAL_THIS -> {
					return THIS_RECEIVER;
				}
				case TokenTypes.METHOD_CALL -> {
					node = node.getFirstChild();
					if (node.getType() == TokenTypes.IDENT)
						return THIS_RECEIVER;
				}
				default -> {
					return null;
				}
			}
		}
	}

	/**
	 * The {@link Region} the fixer rewrites for {@code classification}, whose assignments must not be
	 * empty: the lines from the first to the last assignment, extended upward over the local
	 * declarations directly above the first one that start below the body's opening brace line
	 * ({@code bodyStartLine}, 0-based).
	 */
	@CheckReturnValue
	@Nonnull
	public static Region region(
			@Nonnull BodyClassification classification,
			@Nonnull List<String> lines,
			int bodyStartLine
	) {
		final var assignments = classification.assignments();
		var regionEnd = assignments.getFirst().endLine();
		var regionStart = assignments.getFirst().startLine();
		for (var a : assignments) {
			regionEnd = Math.max(regionEnd, a.endLine());
			regionStart = Math.min(regionStart, a.startLine());
		}
		regionStart = extendOverLeadingVars(lines, classification.localVars(), regionStart, bodyStartLine);
		final var vars = new ArrayList<LocalVar>();
		for (var lv : classification.localVars()) {
			if (lv.startLine() >= regionStart && lv.endLine() <= regionEnd)
				vars.add(lv);
		}
		return new Region(regionStart, regionEnd, vars);
	}

	/**
	 * The value a region statement evaluates: an assignment's right-hand side, a local's
	 * initializer, or {@code null} for a local declared without one.
	 */
	@CheckReturnValue
	@Nullable
	private static DetailAST statementValue(@Nonnull DetailAST statement) {
		if (statement.getType() == TokenTypes.EXPR)
			return statement.getFirstChild().getLastChild();
		final var init = statement.findFirstToken(TokenTypes.ASSIGN);
		return init == null ? null : init.getFirstChild();
	}

	/**
	 * Whether the fixer's rebuild of {@code region} in the {@code ordered} order swaps two statements
	 * (assignments, or the local declarations it moves to their first reader) whose values could
	 * interfere: both touch the same receiver ({@link #touchedReceivers}), either one touches
	 * {@code this} (which could read the field the other assigns), or either one increments,
	 * decrements or assigns.
	 */
	@CheckReturnValue
	public static boolean swapsInterferingStatements(@Nonnull List<Assignment> ordered, @Nonnull Region region) {
		final var regionVars = region.vars();
		final var slots = emissionSlots(ordered, regionVars);
		final var rebuilt = new ArrayList<DetailAST>();
		for (var a = 0; a < ordered.size(); ++a) {
			for (var i = 0; i < regionVars.size(); ++i) {
				if (slots[i] == a)
					rebuilt.add(regionVars.get(i).ast());
			}
			rebuilt.add(ordered.get(a).ast());
		}
		for (var i = 0; i < regionVars.size(); ++i) {
			if (slots[i] == Integer.MAX_VALUE)
				rebuilt.add(regionVars.get(i).ast());
		}

		final var position = new IdentityHashMap<DetailAST, Integer>();
		for (var i = 0; i < rebuilt.size(); ++i)
			position.put(rebuilt.get(i), i);
		final var source = new ArrayList<>(rebuilt);
		source.sort(Comparator.comparingInt(DetailAST::getLineNo).thenComparingInt(DetailAST::getColumnNo));
		final var receivers = new ArrayList<Set<String>>(source.size());
		final var risky = new boolean[source.size()];
		for (var i = 0; i < source.size(); ++i) {
			final var value = statementValue(source.get(i));
			final var touched = value == null ? Set.<String>of() : touchedReceivers(value);
			receivers.add(touched);
			risky[i] = touched.contains(THIS_RECEIVER) || value != null && !AstQuery.isSideEffectFree(value, true);
		}
		for (var i = 0; i < source.size(); ++i) {
			for (var j = i + 1; j < source.size(); ++j) {
				if (position.get(source.get(j)) > position.get(source.get(i)))
					continue;
				if (risky[i] || risky[j] || !Collections.disjoint(receivers.get(i), receivers.get(j)))
					return true;
			}
		}
		return false;
	}

	/**
	 * The receivers {@code value} touches, each named by the root of its receiver chain
	 * ({@link #receiverRoot}: {@code a.b().c()} is {@code a}, a static call's is its class): the
	 * receiver of each method call and of each qualified {@code outer.new Inner()}, and the root of
	 * every call and constructor argument, so {@code List.copyOf(items)} touches {@code items}. It
	 * touches {@code this} through an implicit-{@code this} or {@code super} call, an argument of
	 * {@code this} or {@code Outer.this}, a {@code this::m} or {@code super::m} method reference passed
	 * to a call ({@link #isPassedToCall}), and an instantiation of an inner class
	 * ({@link #createsInnerInstance}).
	 */
	@CheckReturnValue
	@Nonnull
	private static Set<String> touchedReceivers(@Nonnull DetailAST value) {
		final var receivers = new HashSet<String>();
		final var touching = AstQuery.collectMatching(
				value,
				node -> node.getType() == TokenTypes.LITERAL_NEW
						|| node.getType() == TokenTypes.METHOD_CALL
						|| node.getType() == TokenTypes.METHOD_REF
		);
		for (var node : touching) {
			switch (node.getType()) {
				case TokenTypes.LITERAL_NEW -> {
					if (createsInnerInstance(node))
						receivers.add(THIS_RECEIVER);
					final var parent = node.getParent();
					if (parent.getType() == TokenTypes.DOT && parent.getLastChild() == node)
						addRoot(receivers, parent.getFirstChild());
				}
				case TokenTypes.METHOD_CALL -> addRoot(receivers, node);
				default -> {
					if (AstQuery.isThisReference(node.getFirstChild(), true) && isPassedToCall(node, value))
						receivers.add(THIS_RECEIVER);
				}
			}
			for (var argument : AstQuery.argumentsIn(node)) {
				final var unwrapped = AstQuery.unwrapParensAndExpr(argument);
				if (unwrapped != null)
					addRoot(receivers, unwrapped);
			}
		}
		return receivers;
	}

	@CheckReturnValue
	@Nullable
	private static LocalVar varEndingAt(@Nonnull List<LocalVar> localVars, int line) {
		for (var lv : localVars) {
			if (lv.endLine() == line)
				return lv;
		}
		return null;
	}

	private void checkAssignmentOrder(@Nonnull DetailAST body) {
		final var classification = classify(body);
		final var assignments = classification.assignments();
		if (assignments.size() < 2)
			return;

		// the fixer reorders the whole body, so when that order swaps an interfering pair, it
		// refuses every violation here, and each one is only a warning
		final var ordered = orderByDependency(assignments);
		final var warning = ordered != null && swapsInterferingStatements(
				ordered,
				region(classification, List.of(getLines()), body.getLineNo() - 1)
		);

		// a reader of a pinned field follows it to the end too, so like the pinned ones it has no
		// place among the rest
		final var unpinned = assignments.stream()
				.filter(a -> !a.pinned() && !readsPinnedField(assignments, a))
				.toList();
		for (var i = 1; i < unpinned.size(); ++i) {
			final var prev = unpinned.get(i - 1);
			final var curr = unpinned.get(i);
			if (prev.group() > curr.group()) {
				// a data dependency (curr reads a field prev assigns) forces curr after prev, so the
				// group order cannot be satisfied; don't report an unfixable violation
				if (!curr.fieldRefs().contains(prev.fieldName())) {
					if (prev.group() == GROUP_VAR)
						report(warning, curr.ast(), MSG_NON_VAR_BEFORE_VAR, curr.fieldName());
					else
						report(warning, curr.ast(), MSG_MULTI_BEFORE_SIMPLE, curr.fieldName());
				}
				continue;
			}
			if (prev.group() < curr.group())
				continue;

			if (prev.group() == GROUP_VAR) {
				if (prev.subGroup() > curr.subGroup()) {
					report(warning, curr.ast(), MSG_VAR_GROUP_ORDER, curr.fieldName(), prev.fieldName());
					continue;
				}
				if (prev.subGroup() < curr.subGroup())
					continue;
			}

			if (curr.fieldRefs().contains(prev.fieldName()))
				continue;

			if (prev.fieldRefs().contains(curr.fieldName())) {
				// a cycle has no order to report, however long it is
				if (!readsTransitively(assignments, curr, prev.fieldName()))
					report(warning, prev.ast(), MSG_DEPENDENCY, prev.fieldName(), curr.fieldName());
				continue;
			}

			if (curr.fieldName().compareToIgnoreCase(prev.fieldName()) < 0)
				report(warning, curr.ast(), MSG_ORDER, curr.fieldName(), prev.fieldName());
		}
	}

	@Nonnull
	@Override
	public int[] getDefaultTokens() {
		return new int[]{
				TokenTypes.COMPACT_CTOR_DEF,
				TokenTypes.CTOR_DEF,
				TokenTypes.INSTANCE_INIT
		};
	}

	private void report(boolean warning, @Nonnull DetailAST ast, @Nonnull String msgKey, @Nonnull Object... args) {
		if (warning)
			logWarning(ast, msgKey, args);
		else
			log(ast, msgKey, args);
	}

	@Override
	public void visitToken(@Nonnull DetailAST ast) {
		final var body = ast.findFirstToken(TokenTypes.SLIST);
		if (body != null)
			checkAssignmentOrder(body);
	}
}