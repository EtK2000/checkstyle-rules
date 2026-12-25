package com.etk2000.checkstyle;

import com.etk2000.checkstyle.ast.AstQuery;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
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

	public static final int GROUP_MULTI = 1;
	public static final int GROUP_SIMPLE = 0;
	public static final int GROUP_VAR = 2;
	private static final String MSG_DEPENDENCY = "constructor.assign.dependency";
	private static final String MSG_MULTI_BEFORE_SIMPLE = "constructor.assign.multi.before.simple";
	private static final String MSG_NON_VAR_BEFORE_VAR = "constructor.assign.non.var.before.var";
	private static final String MSG_ORDER = "constructor.assign.order";
	private static final String MSG_VAR_GROUP_ORDER = "constructor.assign.var.group.order";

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

	@CheckReturnValue
	@Nonnull
	private static List<DetailAST> childrenOfType(@Nullable DetailAST parent, int type) {
		final var children = new ArrayList<DetailAST>();
		if (parent == null)
			return children;
		for (var child = parent.getFirstChild(); child != null; child = child.getNextSibling()) {
			if (child.getType() == type)
				children.add(child);
		}
		return children;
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
		final var parent = body.getParent();
		final var shadowedNames = parent == null ? new HashSet<String>() : AstQuery.collectParameterNames(parent);

		final var localVarNames = new HashSet<String>();
		final var localVarOrder = new HashMap<String, Integer>();
		final var localVars = new ArrayList<LocalVar>();
		final var movableVarNames = new HashSet<String>();
		final var pinned = new HashSet<Integer>();
		final var statementLines = new HashSet<Integer>();
		final var trailingLocalPins = new HashSet<Integer>();
		var afterAssignment = false;
		var runStart = 0;
		var varDeclCount = 0;
		final var scanned = new ArrayList<Assignment>();
		final var scopeAtAssignment = new ArrayList<Set<String>>();

		for (var child = body.getFirstChild(); child != null; child = child.getNextSibling()) {
			if (child.getType() == TokenTypes.VARIABLE_DEF) {
				final var ident = child.findFirstToken(TokenTypes.IDENT);
				if (ident != null) {
					final var varUsedVars = new HashSet<String>();
					final var init = child.findFirstToken(TokenTypes.ASSIGN);
					if (init != null) {
						collectLocalVarReferences(init, movableVarNames, varUsedVars);
						if (afterAssignment) {
							pinFieldsReadBy(
									init.getFirstChild(),
									scanned,
									runStart,
									namesInScope(shadowedNames, localVarNames),
									trailingLocalPins
							);
						}
					}
					localVars.add(new LocalVar(
							child,
							ident.getText(),
							varDeclCount,
							child.getLineNo() - 1,
							AstQuery.lastLine(child) - 1,
							Set.copyOf(varUsedVars),
							Set.of()
					));
					localVarNames.add(ident.getText());
					localVarOrder.put(ident.getText(), varDeclCount);
					movableVarNames.add(ident.getText());
					++varDeclCount;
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
					scopeAtAssignment.add(namesInScope(shadowedNames, localVarNames));
					afterAssignment = true;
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

			if (afterAssignment)
				pinFieldsReadBy(child, scanned, runStart, namesInScope(shadowedNames, localVarNames), pinned);
			pinned.addAll(trailingLocalPins);
			afterAssignment = false;
			movableVarNames.clear();
			runStart = scanned.size();
		}
		pinned.addAll(trailingLocalPins);

		final var assignedFields = new HashSet<String>();
		for (var info : scanned)
			assignedFields.add(info.fieldName());

		// a local is in scope only from its own declaration on, so a name an initializer reads is
		// shadowed by the parameters and the locals declared above it, never by one declared later
		final var varShadowedNames = new HashSet<>(shadowedNames);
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
					fieldReferences(init == null ? null : init.getFirstChild(), varShadowedNames, assignedFields)
			));
			varShadowedNames.add(lv.name());
		}

		final var assignments = new ArrayList<Assignment>(scanned.size());
		for (var i = 0; i < scanned.size(); ++i) {
			final var info = scanned.get(i);
			final var assign = info.ast().getFirstChild();
			final var fieldRefs = fieldReferences(
					assign != null && assign.getChildCount() > 1 ? assign.getLastChild() : null,
					scopeAtAssignment.get(i),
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
	 * Collects field references from an RHS expression into two sets: {@code qualified}
	 * for {@code this.field} accesses (always a field regardless of shadowing) and
	 * {@code bare} for lone identifiers (a field only when not shadowed by a local or
	 * parameter of the same name). Member accesses on another receiver ({@code other.field}),
	 * method-call and method-reference names ({@code field()}, {@code this::field}), {@code case}
	 * constants, the names {@code root} declares, and those names wherever they are in scope (a
	 * lambda, method or catch parameter, a nested block's or a for loop's local, a try resource, an
	 * anonymous class's field, a pattern binding) are not treated as bare field references.
	 */
	private static void collectFieldReferences(
			@Nonnull DetailAST root,
			@Nonnull Set<String> qualified,
			@Nonnull Set<String> bare
	) {
		final var stack = new ArrayDeque<DetailAST>();
		final var hiddenNames = new ArrayDeque<Set<String>>();
		stack.push(root);
		hiddenNames.push(patternBindingsOutsideCaseLabels(root));
		while (!stack.isEmpty()) {
			final var ast = stack.pop();
			final var hidden = hiddenNames.pop();
			if (ast.getType() == TokenTypes.DOT) {
				final var receiver = ast.getFirstChild();
				if (receiver == null)
					continue;
				final var memberName = ast.getLastChild().getType() == TokenTypes.IDENT ? ast.getLastChild() : null;
				if (memberName != null && isThisReference(receiver))
					qualified.add(memberName.getText());
				// a parenthesized receiver, `(flag ? a : b).x`, puts its parens beside it, so every
				// child but the member name is part of the receiver, and `this.new Inner(beta)` has
				// no member name at all
				for (var child = receiver; child != memberName; child = child.getNextSibling()) {
					stack.push(child);
					hiddenNames.push(hidden);
				}
				continue;
			}
			if (ast.getType() == TokenTypes.IDENT) {
				if (!hidden.contains(ast.getText()) && !isCallNameOrCaseConstant(ast) && !isDeclaredName(ast))
					bare.add(ast.getText());
				continue;
			}
			var scope = hidden;
			for (var child = ast.getFirstChild(); child != null; child = child.getNextSibling()) {
				// a block's local is in scope from its own declaration to the end of the block
				if (ast.getType() == TokenTypes.SLIST && child.getType() == TokenTypes.VARIABLE_DEF)
					scope = withDeclaredNames(scope, List.of(child));
				stack.push(child);
				hiddenNames.push(hiddenInside(ast, child, scope));
			}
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
					&& isThisReference(ast.getFirstChild())
					&& ast.getLastChild().getType() == TokenTypes.IDENT)
				continue;

			if (ast.getType() == TokenTypes.IDENT && localVarNames.contains(ast.getText()))
				result.add(ast.getText());

			for (var child = ast.getFirstChild(); child != null; child = child.getNextSibling())
				stack.push(child);
		}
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
	 * Returns the assigned fields referenced by {@code value} (an assignment's RHS or a local's
	 * initializer), combining {@code this.field} accesses with bare identifiers that are not
	 * shadowed by a local variable or parameter, then restricting to fields assigned in this body.
	 */
	@CheckReturnValue
	@Nonnull
	private static Set<String> fieldReferences(
			@Nullable DetailAST value,
			@Nonnull Set<String> shadowedNames,
			@Nonnull Set<String> assignedFields
	) {
		final var qualified = new HashSet<String>();
		final var bare = new HashSet<String>();
		if (value != null)
			collectFieldReferences(value, qualified, bare);
		bare.removeAll(shadowedNames);
		qualified.addAll(bare);
		qualified.retainAll(assignedFields);
		return qualified;
	}

	/**
	 * {@code hidden} plus the names {@code ast} binds for its {@code child}: a lambda's or local
	 * class method's parameters, a catch parameter, a for loop's locals (a for-each variable only in the loop body),
	 * try resources (not in the catch or finally blocks), an anonymous or local class's fields, or
	 * the pattern variables the {@code case} labels of a switch rule or case group bind for it.
	 */
	@CheckReturnValue
	@Nonnull
	private static Set<String> hiddenInside(
			@Nonnull DetailAST ast,
			@Nonnull DetailAST child,
			@Nonnull Set<String> hidden
	) {
		return switch (ast.getType()) {
			case TokenTypes.CASE_GROUP, TokenTypes.SWITCH_RULE -> {
				final var names = new HashSet<>(hidden);
				for (var label = ast.getFirstChild(); label != null; label = label.getNextSibling()) {
					if (label.getType() != TokenTypes.LITERAL_CASE)
						continue;
					for (var binding : AstQuery.collectMatching(label, node -> node.getType() == TokenTypes.PATTERN_VARIABLE_DEF)) {
						final var ident = binding.findFirstToken(TokenTypes.IDENT);
						if (ident != null)
							names.add(ident.getText());
					}
				}
				yield names;
			}
			case TokenTypes.LAMBDA, TokenTypes.METHOD_DEF -> {
				final var names = new HashSet<>(hidden);
				names.addAll(AstQuery.collectParameterNames(ast));
				final var single = ast.getFirstChild();
				if (ast.getType() == TokenTypes.LAMBDA && single != null && single.getType() == TokenTypes.IDENT)
					names.add(single.getText());
				yield names;
			}
			case TokenTypes.LITERAL_CATCH -> withDeclaredNames(hidden, childrenOfType(ast, TokenTypes.PARAMETER_DEF));
			case TokenTypes.LITERAL_FOR -> {
				final var forEach = ast.findFirstToken(TokenTypes.FOR_EACH_CLAUSE);
				if (forEach != null) {
					yield child == forEach
							? hidden
							: withDeclaredNames(hidden, childrenOfType(forEach, TokenTypes.VARIABLE_DEF));
				}
				final var init = ast.findFirstToken(TokenTypes.FOR_INIT);
				yield init == null ? hidden : withDeclaredNames(hidden, childrenOfType(init, TokenTypes.VARIABLE_DEF));
			}
			case TokenTypes.LITERAL_TRY -> {
				final var resources = ast.findFirstToken(TokenTypes.RESOURCE_SPECIFICATION);
				if (resources == null
						|| child.getType() == TokenTypes.LITERAL_CATCH
						|| child.getType() == TokenTypes.LITERAL_FINALLY)
					yield hidden;
				final var declared = new ArrayList<DetailAST>();
				final var list = resources.findFirstToken(TokenTypes.RESOURCES);
				for (var resource : childrenOfType(list, TokenTypes.RESOURCE)) {
					// `try (existing)` reads `existing` rather than declaring it
					if (resource.findFirstToken(TokenTypes.TYPE) != null)
						declared.add(resource);
				}
				yield withDeclaredNames(hidden, declared);
			}
			case TokenTypes.OBJBLOCK -> withDeclaredNames(hidden, childrenOfType(ast, TokenTypes.VARIABLE_DEF));
			default -> hidden;
		};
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

	/**
	 * Whether {@code ident} is the name a method or variable declaration introduces. The other
	 * declared names (parameters, resources, pattern bindings) are already hidden in their own scope.
	 */
	@CheckReturnValue
	private static boolean isDeclaredName(@Nonnull DetailAST ident) {
		final var parent = ident.getParent();
		return parent != null
				&& (parent.getType() == TokenTypes.METHOD_DEF || parent.getType() == TokenTypes.VARIABLE_DEF);
	}

	/** Whether {@code ast} is {@code this} or a qualified {@code Outer.this}. */
	@CheckReturnValue
	private static boolean isThisReference(@Nullable DetailAST ast) {
		return ast != null && (ast.getType() == TokenTypes.LITERAL_THIS
				|| ast.getType() == TokenTypes.DOT && ast.getLastChild().getType() == TokenTypes.LITERAL_THIS);
	}

	/** The parameters plus the locals declared so far, which shadow a bare field name. */
	@CheckReturnValue
	@Nonnull
	private static Set<String> namesInScope(@Nonnull Set<String> parameterNames, @Nonnull Set<String> localVarNames) {
		final var names = new HashSet<>(parameterNames);
		names.addAll(localVarNames);
		return names;
	}

	/**
	 * The names the pattern variables in {@code root} bind, other than those of a {@code case} label,
	 * which bind only for their own switch rule or case group. A binding's scope depends on flow, so
	 * it is taken as the whole of {@code root}.
	 */
	@CheckReturnValue
	@Nonnull
	private static Set<String> patternBindingsOutsideCaseLabels(@Nonnull DetailAST root) {
		final var names = new HashSet<String>();
		for (var binding : AstQuery.collectMatching(root, node -> node.getType() == TokenTypes.PATTERN_VARIABLE_DEF)) {
			var inCaseLabel = false;
			for (var node = binding.getParent(); node != null && node != root && !inCaseLabel; node = node.getParent())
				inCaseLabel = node.getType() == TokenTypes.LITERAL_CASE;
			final var ident = binding.findFirstToken(TokenTypes.IDENT);
			if (!inCaseLabel && ident != null)
				names.add(ident.getText());
		}
		return names;
	}

	/**
	 * Adds to {@code pinned} the index of every assignment of the run starting at {@code runStart}
	 * whose field {@code reader} reads.
	 */
	private static void pinFieldsReadBy(
			@Nullable DetailAST reader,
			@Nonnull List<Assignment> scanned,
			int runStart,
			@Nonnull Set<String> shadowingNames,
			@Nonnull Set<Integer> pinned
	) {
		final var runFields = new HashSet<String>();
		for (var i = runStart; i < scanned.size(); ++i)
			runFields.add(scanned.get(i).fieldName());
		final var read = fieldReferences(reader, shadowingNames, runFields);
		for (var i = runStart; i < scanned.size(); ++i) {
			if (read.contains(scanned.get(i).fieldName()))
				pinned.add(i);
		}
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

	/** {@code hidden} plus the names {@code declarations} introduce. */
	@CheckReturnValue
	@Nonnull
	private static Set<String> withDeclaredNames(@Nonnull Set<String> hidden, @Nonnull List<DetailAST> declarations) {
		if (declarations.isEmpty())
			return hidden;
		final var names = new HashSet<>(hidden);
		for (var declaration : declarations) {
			final var ident = declaration.findFirstToken(TokenTypes.IDENT);
			if (ident != null)
				names.add(ident.getText());
		}
		return names;
	}

	private void checkAssignmentOrder(@Nonnull DetailAST body) {
		final var assignments = classify(body).assignments();

		for (var i = 1; i < assignments.size(); ++i) {
			final var prev = assignments.get(i - 1);
			final var curr = assignments.get(i);
			if (prev.pinned() || curr.pinned())
				continue;

			if (prev.group() > curr.group()) {
				// a data dependency (curr reads a field prev assigns) forces curr after prev, so the
				// group order cannot be satisfied; don't report an unfixable violation
				if (!curr.fieldRefs().contains(prev.fieldName())) {
					if (prev.group() == GROUP_VAR)
						log(curr.ast(), MSG_NON_VAR_BEFORE_VAR, curr.fieldName());
					else
						log(curr.ast(), MSG_MULTI_BEFORE_SIMPLE, curr.fieldName());
				}
				continue;
			}
			if (prev.group() < curr.group())
				continue;

			if (prev.group() == GROUP_VAR) {
				if (prev.subGroup() > curr.subGroup()) {
					log(curr.ast(), MSG_VAR_GROUP_ORDER, curr.fieldName(), prev.fieldName());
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
					log(prev.ast(), MSG_DEPENDENCY, prev.fieldName(), curr.fieldName());
				continue;
			}

			if (curr.fieldName().compareToIgnoreCase(prev.fieldName()) < 0)
				log(curr.ast(), MSG_ORDER, curr.fieldName(), prev.fieldName());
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

	@Override
	public void visitToken(@Nonnull DetailAST ast) {
		final var body = ast.findFirstToken(TokenTypes.SLIST);
		if (body != null)
			checkAssignmentOrder(body);
	}
}