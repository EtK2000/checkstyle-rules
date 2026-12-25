package com.etk2000.checkstyle.gradle.fix;

import static com.etk2000.checkstyle.gradle.fix.FqnResolver.resolveFqcn;
import static com.etk2000.checkstyle.gradle.fix.FqnResolver.stripCommentsAndBom;
import static com.etk2000.checkstyle.gradle.fix.FqnResolver.stripCommentsForClassification;
import static java.util.Objects.requireNonNull;
import static java.util.Objects.requireNonNullElse;

import com.etk2000.checkstyle.AstSpan;
import com.etk2000.checkstyle.AstSpan.TextPos;
import com.etk2000.checkstyle.AstSpan.TextSpan;
import com.etk2000.checkstyle.FieldConsolidationCheck;
import com.etk2000.checkstyle.ImportLine;
import com.etk2000.checkstyle.JavaLineScanner;
import com.etk2000.checkstyle.JavaLineScanner.LexerState;
import com.etk2000.checkstyle.LineText;
import com.etk2000.checkstyle.PreferStaticImportConstantCheck;
import com.etk2000.checkstyle.ProvenTypes;
import com.etk2000.checkstyle.SpanComments;
import com.etk2000.checkstyle.ast.AstIndent;
import com.etk2000.checkstyle.ast.AstText;
import com.etk2000.checkstyle.format.SpanReformat;
import com.etk2000.checkstyle.gradle.fix.FixerAst.ThrowingParser;
import com.puppycrawl.tools.checkstyle.JavaParser;
import com.puppycrawl.tools.checkstyle.api.CheckstyleException;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.FileText;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import java.io.File;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.IntStream;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Removes a {@code static final X = Class.Member;} alias field and requests
 * {@code import static <FQCN>.<Member>;} to replace the lost name. Handles
 * parenthesized RHS ({@code (Class.Member)}), fully-qualified RHS
 * ({@code com.foo.Class.Member}), and nested-class RHS
 * ({@code Outer.Inner.Member}).
 */
class PreferStaticImportConstantFixer implements CheckstyleFixer {
	/** A variable of a multi-variable declaration the fix converts, and the rewrite of its {@code Cls.MEMBER} uses to the bare member. */
	private record ConvertedAlias(@Nonnull String name, @Nonnull Rewrite qualifiedUse) {}

	private record MultiVarParse(int firstNameStart, @Nonnull List<VarSegment> segments) {}

	private record Rewrite(@Nonnull String target, @Nonnull String replacement) {}

	/**
	 * One variable of a multi-variable declaration, as written: the text between the comma ahead of it and
	 * its name ({@code lead}, empty for the first), its name, the text between the name and its {@code =}
	 * ({@code mid}: comments, a C-style array suffix) and its initializer, which starts at {@code rhsStart} in the
	 * stitched declaration.
	 */
	private record VarSegment(
			@Nonnull String lead,
			@Nonnull String name,
			@Nonnull String mid,
			@Nonnull String rhs,
			int rhsStart
	) {}

	private static final List<String> PAIRED_DIRECTIVE_MARKERS =
			List.of("<editor-fold", "</editor-fold", "@formatter:", "CHECKSTYLE:");
	private static final Set<String> PAIRED_DIRECTIVE_WORDS = Set.of("#endregion", "#region", "endregion", "region");
	private static final Set<String> PRIMITIVE_OR_STRING_TYPES =
			Set.of("String", "boolean", "byte", "char", "double", "float", "int", "java.lang.String", "long", "short");
	private static final Set<Integer> SWITCH_LITERALS = Set.of(
			TokenTypes.CHAR_LITERAL,
			TokenTypes.NUM_DOUBLE,
			TokenTypes.NUM_FLOAT,
			TokenTypes.NUM_INT,
			TokenTypes.NUM_LONG,
			TokenTypes.STRING_LITERAL,
			TokenTypes.TEXT_BLOCK_LITERAL_BEGIN
	);
	private static final LexerState IN_BLOCK_COMMENT = new LexerState(true, false);
	private static final String NOINSPECTION = "noinspection";
	private static final String UNTYPED_CASE_LABEL = "case label of a switch that may be over an enum";

	/**
	 * The first line of the comment written directly above line {@code top} (no blank line between) that goes
	 * with the declaration or statement starting there, or {@code top} when none does. The last Javadoc of the
	 * run goes, with every comment line between it and {@code top}, unless one of those is a paired directive
	 * (see {@link #isPairedDirective}). So does a {@code noinspection} line right above that, or right above
	 * {@code top}, since it only covers the statement below it. Any other comment stays, its text kept where it
	 * was written, whatever follows the removed code. A block comment opened on a line of code above is left to
	 * that code.
	 */
	@CheckReturnValue
	private static int attachedCommentTop(@Nonnull List<String> lines, int top, @Nonnull boolean[] inBlockCommentMask) {
		final var runTop = commentRunTop(lines, top, inBlockCommentMask);
		var ownedTop = javadocTop(lines, runTop, top, inBlockCommentMask);
		while (ownedTop > runTop && !inBlockCommentMask[ownedTop - 1]
				&& NOINSPECTION.equals(commentWord(lines.get(ownedTop - 1))))
			--ownedTop;
		return ownedTop;
	}

	/** {@code fixed} as a fix of {@code lines}, over the smallest range covering every line that differs. */
	@CheckReturnValue
	@Nonnull
	private static FixResult changedLines(
			@Nonnull List<String> lines, @Nonnull List<String> fixed, @Nonnull Set<String> importsToAdd
	) {
		var prefix = 0;
		while (prefix < lines.size() && prefix < fixed.size() && lines.get(prefix).equals(fixed.get(prefix)))
			++prefix;
		var suffix = 0;
		while (suffix < lines.size() - prefix && suffix < fixed.size() - prefix
				&& lines.get(lines.size() - 1 - suffix).equals(fixed.get(fixed.size() - 1 - suffix)))
			++suffix;
		return new FixResult(
				prefix,
				lines.size() - 1 - suffix,
				List.copyOf(fixed.subList(prefix, fixed.size() - suffix)),
				importsToAdd
		);
	}

	/**
	 * Drops the blank line a run of deleted ({@code null}) lines leaves beside another blank line, or between the
	 * opening line of a body and its closing brace.
	 */
	private static void collapseBlankAroundDeleted(@Nonnull String[] edited) {
		final var kept = new ArrayList<String>();
		final var keptIndex = new int[edited.length];
		for (var i = 0; i < edited.length; ++i) {
			if (edited[i] != null) {
				keptIndex[i] = kept.size();
				kept.add(edited[i]);
			}
		}
		final var masked = FixerAst.maskAll(kept);
		for (var i = 0; i < edited.length; ++i) {
			if (edited[i] != null || (i > 0 && edited[i - 1] == null))
				continue;
			var below = i;
			while (below < edited.length && edited[below] == null)
				++below;
			final var above = i - 1;
			final var aboveBlank = above >= 0 && edited[above].isBlank();
			final var belowBlank = below < edited.length && edited[below].isBlank();
			if (aboveBlank
					&& (below == edited.length || belowBlank || masked.get(keptIndex[below]).strip().startsWith("}")))
				edited[above] = null;
			else if (belowBlank && (above < 0 || masked.get(keptIndex[above]).stripTrailing().endsWith("{")))
				edited[below] = null;
		}
	}

	/**
	 * Where the comments written right before {@code index} on {@code line}, after the code ahead of them, begin,
	 * or {@code index} when none is; {@code masked} is {@code line} with its comments and literals blanked.
	 */
	@CheckReturnValue
	private static int commentLeadStart(@Nonnull String line, @Nonnull String masked, int index) {
		var start = index;
		while (start > 0 && Character.isWhitespace(masked.charAt(start - 1)))
			--start;
		return line.substring(start, index).equals(masked.substring(start, index)) ? index : start;
	}

	/**
	 * The first line of the run of comment-only lines written directly above line {@code top} (no blank line
	 * between), or {@code top} when there is none. A block comment opened on a line of code above is left to that
	 * code.
	 */
	@CheckReturnValue
	private static int commentRunTop(@Nonnull List<String> lines, int top, @Nonnull boolean[] inBlockCommentMask) {
		final var masked = FixerAst.maskAll(lines);
		var runTop = top;
		while (runTop > 0 && !lines.get(runTop - 1).isBlank() && masked.get(runTop - 1).isBlank())
			--runTop;
		while (runTop < top && inBlockCommentMask[runTop])
			++runTop;
		return runTop;
	}

	/** Every comment in {@code text}, as written, which starts outside any comment or literal and may span lines. */
	@CheckReturnValue
	@Nonnull
	private static List<String> commentsIn(@Nonnull String text) {
		final var pieces = List.of(text.split("\n", -1));
		return SpanComments.inside(
				pieces,
				new TextSpan(new TextPos(0, 0), new TextPos(pieces.size() - 1, pieces.getLast().length())),
				List.of()
		);
	}

	/** The first word of the comment on {@code line}, past its {@code //}, {@code /*} or {@code *} lead. */
	@CheckReturnValue
	@Nonnull
	private static String commentWord(@Nonnull String line) {
		var body = line.strip();
		while (body.startsWith("/") || body.startsWith("*"))
			body = body.substring(1);
		return body.strip().split("\\s+", 2)[0];
	}

	/**
	 * @return {@code true} when the file already contains
	 * {@code import static <prefix>.<memberName>;} where {@code <prefix>}
	 * is something other than {@code expectedFqcnPrefix}. Adding our
	 * own static import would create a duplicate-member compile error.
	 */
	@CheckReturnValue
	static boolean conflictsWithExistingStaticImport(
			@Nonnull List<String> lines,
			@Nonnull boolean[] inTextBlockMask,
			@Nonnull String expectedFqcnPrefix,
			@Nonnull String memberName
	) {
		for (var lineIdx = 0; lineIdx < lines.size(); ++lineIdx) {
			if (inTextBlockMask[lineIdx])
				continue;
			final var stripped = stripCommentsAndBom(lines.get(lineIdx), lineIdx);
			final var parsed = ImportLine.parse(stripped);
			if (parsed == null || !parsed.staticImport() || parsed.wildcard())
				continue;
			final var fqn = parsed.fqn();
			final var lastDot = fqn.lastIndexOf('.');
			if (lastDot <= 0 || lastDot == fqn.length() - 1)
				continue;
			final var importedMember = fqn.substring(lastDot + 1);
			if (!importedMember.equals(memberName))
				continue;
			final var importedPrefix = fqn.substring(0, lastDot);
			if (!importedPrefix.equals(expectedFqcnPrefix))
				return true;
		}
		return false;
	}

	@CheckReturnValue
	private static boolean containsFinalToken(@Nonnull String text) {
		final var len = text.length();
		var i = 0;
		while (i < len) {
			while (i < len && Character.isWhitespace(text.charAt(i)))
				++i;
			final var start = i;
			while (i < len && !Character.isWhitespace(text.charAt(i)))
				++i;
			if (i - start == 5 && "final".regionMatches(0, text, start, 5))
				return true;
		}
		return false;
	}

	/**
	 * Whether {@code use} provably reads {@code declaration}: a field of the type whose body most closely encloses
	 * {@code use}, or a parameter or local variable declared ahead of it, in that same body, by a scope enclosing it.
	 * A name declared anywhere else may reach {@code use} through a supertype or an enclosing type instead.
	 */
	@CheckReturnValue
	private static boolean declarationReaches(@Nonnull DetailAST declaration, @Nonnull DetailAST use) {
		final var body = innermostBody(use);
		final var parent = declaration.getParent();
		if (parent.getType() == TokenTypes.OBJBLOCK)
			return parent == body && declaration.getType() == TokenTypes.VARIABLE_DEF;
		if (innermostBody(declaration) != body
				|| declaration.getLineNo() > use.getLineNo()
				|| declaration.getLineNo() == use.getLineNo() && declaration.getColumnNo() >= use.getColumnNo())
			return false;
		final var scope = switch (declaration.getType()) {
			case TokenTypes.PARAMETER_DEF -> parent.getType() == TokenTypes.PARAMETERS ? parent.getParent() : parent;
			case TokenTypes.VARIABLE_DEF ->
					parent.getType() == TokenTypes.FOR_EACH_CLAUSE || parent.getType() == TokenTypes.FOR_INIT
							? parent.getParent()
							: parent;
			default -> null;
		};
		for (var node = use; node != null && scope != null; node = node.getParent()) {
			if (node == scope)
				return true;
		}
		return false;
	}

	/**
	 * Where lines holding {@code fieldDef}'s declaration must split for it to start its own line,
	 * in source order: right after the code that ends ahead of the declaration on its first line
	 * (a {@code });}, an earlier field, enum constants), so a comment between that code and the
	 * declaration goes with the declaration, and after its annotations when one wraps and closes
	 * on the line its modifiers or type begin. The fix reads and deletes whole lines from there,
	 * so either would otherwise be taken for part of the declaration. A type body opened on the
	 * declaration's line and closed after it on that same line is the exception: the fix already
	 * handles a body written on one line, and splitting it would reflow that body.
	 */
	@CheckReturnValue
	@Nonnull
	private static List<TextPos> declarationSplits(@Nonnull List<String> lines, @Nonnull DetailAST fieldDef) {
		final var first = firstDeclarator(fieldDef);
		final var masked = FixerAst.maskAll(lines);
		final var splits = new ArrayList<TextPos>();
		final var start = requireNonNull(AstSpan.spanStart(lines, first));
		final var leading = masked.get(start.line()).substring(0, start.index()).stripTrailing();
		final var semi = requireNonNull(FieldConsolidationCheck.semi(FieldConsolidationCheck.declarationGroup(first)));
		final var semiLine = semi.getLineNo() - 1;
		final var codeAfterSemi = !masked.get(semiLine).substring(
				LineText.charIndexOfColumn(lines.get(semiLine), semi.getColumnNo()) + 1
		).isBlank();
		if (!leading.isBlank() && (!leading.endsWith("{") || !codeAfterSemi))
			splits.add(new TextPos(start.line(), leading.length()));
		var afterAnnotations = first.findFirstToken(TokenTypes.MODIFIERS).getFirstChild();
		while (afterAnnotations != null && afterAnnotations.getType() == TokenTypes.ANNOTATION)
			afterAnnotations = afterAnnotations.getNextSibling();
		final var body = requireNonNull(
				AstSpan.spanStart(
						lines, afterAnnotations != null ? afterAnnotations : first.findFirstToken(TokenTypes.TYPE)
				)
		);
		if (body.line() > start.line() && !masked.get(body.line()).substring(0, body.index()).isBlank())
			splits.add(body);
		return splits;
	}

	/** The type {@code declaration} is declared with as written ({@code int}, {@code java.lang.String}), or null when it is no plain name. */
	@CheckReturnValue
	@Nullable
	private static String declaredTypeName(@Nonnull DetailAST declaration) {
		final var type = declaration.findFirstToken(TokenTypes.TYPE);
		if (type == null || type.getChildCount() != 1)
			return null;
		final var name = type.getFirstChild();
		return name.getType() == TokenTypes.DOT ? AstText.dottedName(name) : name.getText();
	}

	@CheckReturnValue
	@Nonnull
	static List<String> dropAllBlankReplacement(@Nonnull List<String> replacement) {
		for (var line : replacement) {
			if (!line.isBlank())
				return replacement;
		}
		return replacement.isEmpty() ? replacement : List.of();
	}

	/** The names of every type whose body encloses {@code objBlock}, each spelled every way {@link #typeNames} spells it. */
	@CheckReturnValue
	@Nonnull
	private static Set<String> enclosingTypeNames(@Nonnull DetailAST objBlock) {
		final var names = new HashSet<String>();
		for (var node = objBlock.getParent(); node != null; node = node.getParent()) {
			if (node.getType() == TokenTypes.OBJBLOCK)
				names.addAll(typeNames(node));
		}
		return names;
	}

	/** The identifier starting at code-point column {@code col} of {@code line}, or null when none does. */
	@CheckReturnValue
	@Nullable
	private static String extractIdentForward(@Nonnull String line, int col) {
		final var start = LineText.charIndexOfColumn(line, col);
		if (start < 0 || start >= line.length() || !Character.isJavaIdentifierStart(line.codePointAt(start)))
			return null;
		return line.substring(start, LineText.identEnd(line, start));
	}

	/**
	 * Post-processes the basic field/static-block deletion so the resulting
	 * source matches the converged pipeline output without relying on
	 * follow-up fixers.
	 */
	@CheckReturnValue
	@Nonnull
	static FixResult finalizeBodyFix(
			@Nonnull List<String> lines,
			@Nullable DetailAST fieldDef,
			@Nullable DetailAST staticInit,
			int baseStart,
			int baseEnd,
			@Nonnull List<String> baseReplacement,
			@Nonnull Set<String> importsToAdd
	) {
		final var stripped = dropAllBlankReplacement(baseReplacement);
		final var defaultResult = new FixResult(baseStart, baseEnd, stripped, importsToAdd);
		if (fieldDef == null)
			return defaultResult;
		final var objBlock = fieldDef.getParent();
		if (objBlock == null || objBlock.getType() != TokenTypes.OBJBLOCK)
			return defaultResult;
		final var parent = objBlock.getParent();
		if (parent == null)
			return defaultResult;
		final var parentType = parent.getType();

		final var remainingEnumConsts = new ArrayList<DetailAST>();
		var hasOtherRemaining = false;
		for (var child = objBlock.getFirstChild(); child != null; child = child.getNextSibling()) {
			if (child == fieldDef || child == staticInit)
				continue;
			final var t = child.getType();
			if (t == TokenTypes.LCURLY || t == TokenTypes.RCURLY || t == TokenTypes.SEMI || t == TokenTypes.EMPTY_STAT)
				continue;
			if (t == TokenTypes.ENUM_CONSTANT_DEF) {
				remainingEnumConsts.add(child);
				continue;
			}
			hasOtherRemaining = true;
			break;
		}
		if (hasOtherRemaining)
			return defaultResult;

		if (parentType == TokenTypes.ENUM_DEF && !remainingEnumConsts.isEmpty()) {
			return finalizeEnumTrailingSemi(
					lines, objBlock, remainingEnumConsts, baseStart, baseEnd, stripped, importsToAdd, defaultResult
			);
		}

		if (!remainingEnumConsts.isEmpty())
			return defaultResult;
		// a line the fix keeps between the removed parts (a comment) would be lost to the collapse
		if (parentType != TokenTypes.RECORD_DEF || !stripped.isEmpty())
			return defaultResult;
		return finalizeEmptyRecordBody(lines, objBlock, baseStart, baseEnd, importsToAdd, defaultResult);
	}

	@CheckReturnValue
	@Nonnull
	private static FixResult finalizeEmptyRecordBody(
			@Nonnull List<String> lines,
			@Nonnull DetailAST objBlock,
			int baseStart,
			int baseEnd,
			@Nonnull Set<String> importsToAdd,
			@Nonnull FixResult defaultResult
	) {
		final var lcurly = objBlock.findFirstToken(TokenTypes.LCURLY);
		final var rcurly = objBlock.findFirstToken(TokenTypes.RCURLY);
		if (lcurly == null || rcurly == null)
			return defaultResult;
		final var lcurlyLine = lcurly.getLineNo() - 1;
		final var lcurlyCol = SpanReformat.charColumn(lines, lcurly);
		final var rcurlyLine = rcurly.getLineNo() - 1;
		final var rcurlyCol = SpanReformat.charColumn(lines, rcurly);
		if (lcurlyLine < 0 || rcurlyLine >= lines.size() || lcurlyLine >= rcurlyLine)
			return defaultResult;
		if (lcurlyLine < baseStart - 1 || rcurlyLine > baseEnd + 1)
			return defaultResult;

		final var openText = lines.get(lcurlyLine);
		if (lcurlyCol < 0 || lcurlyCol >= openText.length() || openText.charAt(lcurlyCol) != '{')
			return defaultResult;
		if (!openText.substring(lcurlyCol + 1).isBlank())
			return defaultResult;

		final var closeText = lines.get(rcurlyLine);
		if (rcurlyCol < 0 || rcurlyCol >= closeText.length() || closeText.charAt(rcurlyCol) != '}')
			return defaultResult;
		if (!closeText.substring(0, rcurlyCol).isBlank())
			return defaultResult;

		final var collapsed = openText.substring(0, lcurlyCol) + "{}" + closeText.substring(rcurlyCol + 1);
		return new FixResult(lcurlyLine, rcurlyLine, List.of(collapsed), importsToAdd);
	}

	@CheckReturnValue
	@Nonnull
	private static FixResult finalizeEnumTrailingSemi(
			@Nonnull List<String> lines,
			@Nonnull DetailAST objBlock,
			@Nonnull List<DetailAST> remainingEnumConsts,
			int baseStart,
			int baseEnd,
			@Nonnull List<String> strippedReplacement,
			@Nonnull Set<String> importsToAdd,
			@Nonnull FixResult defaultResult
	) {
		DetailAST trailingSemi = null;
		for (var child = objBlock.getFirstChild(); child != null; child = child.getNextSibling()) {
			if (child.getType() == TokenTypes.SEMI) {
				trailingSemi = child;
				break;
			}
		}
		if (trailingSemi == null)
			return defaultResult;
		final var semiLine = trailingSemi.getLineNo() - 1;
		final var semiCol = SpanReformat.charColumn(lines, trailingSemi);
		if (semiLine < 0 || semiLine >= lines.size())
			return defaultResult;
		if (semiLine >= baseStart && semiLine <= baseEnd)
			return defaultResult;
		final var semiText = lines.get(semiLine);
		if (semiCol < 0 || semiCol >= semiText.length() || semiText.charAt(semiCol) != ';')
			return defaultResult;
		if (!semiText.substring(semiCol + 1).isBlank())
			return defaultResult;

		final var lastConst = remainingEnumConsts.getLast();
		final var lastConstLine = lastConst.getLineNo() - 1;
		if (lastConstLine == semiLine) {
			final var newSemiLine = (semiText.substring(0, semiCol) + semiText.substring(semiCol + 1)).stripTrailing();
			final var newStart = Math.min(baseStart, semiLine);
			final var newEnd = Math.max(baseEnd, semiLine);
			final var newReplacement = new ArrayList<String>(newEnd - newStart + 1);
			for (var i = newStart; i <= newEnd; ++i) {
				if (i == semiLine) {
					newReplacement.add(newSemiLine);
					continue;
				}
				if (i >= baseStart && i <= baseEnd) {
					final var localIdx = i - baseStart;
					if (localIdx < strippedReplacement.size())
						newReplacement.add(strippedReplacement.get(localIdx));
					continue;
				}
				if (i > semiLine && i < baseStart && lines.get(i).isBlank())
					continue;
				newReplacement.add(lines.get(i));
			}
			return new FixResult(newStart, newEnd, newReplacement, importsToAdd);
		}

		if (!semiText.substring(0, semiCol).isBlank())
			return defaultResult;
		var dropStart = semiLine;
		while (dropStart > lastConstLine + 1 && lines.get(dropStart - 1).isBlank())
			--dropStart;
		final var newStart = Math.min(baseStart, dropStart);
		final var newEnd = Math.max(baseEnd, semiLine);
		final var newReplacement = new ArrayList<String>(newEnd - newStart + 1);
		for (var i = newStart; i <= newEnd; ++i) {
			if (i >= dropStart && i <= semiLine)
				continue;
			if (i >= baseStart && i <= baseEnd) {
				final var localIdx = i - baseStart;
				if (localIdx < strippedReplacement.size())
					newReplacement.add(strippedReplacement.get(localIdx));
				continue;
			}
			if (i > semiLine && i < baseStart && lines.get(i).isBlank())
				continue;
			newReplacement.add(lines.get(i));
		}
		return new FixResult(newStart, newEnd, newReplacement, importsToAdd);
	}

	/**
	 * Scans backward from the violation line to find the line that contains
	 * the {@code final} keyword. For multi-var declarations on continuation
	 * lines, the modifiers (and {@code final}) live on an earlier line; this
	 * helper finds that line so the full declaration can be stitched. Lines
	 * that begin inside a multi-line text block or block comment are skipped
	 * so the word {@code final} appearing in such content is not mistaken
	 * for a real modifier.
	 */
	@CheckReturnValue
	private static int findDeclarationStart(
			@Nonnull List<String> lines,
			int violationLine,
			@Nonnull boolean[] inTextBlockMask,
			@Nonnull boolean[] inBlockCommentMask
	) {
		for (var i = violationLine; i >= 0; --i) {
			if (inTextBlockMask[i] || inBlockCommentMask[i])
				continue;
			if (containsFinalToken(stripAnnotations(stripCommentsForClassification(lines.get(i), inTextBlockMask[i]))))
				return i;
		}
		return violationLine;
	}

	@CheckReturnValue
	@Nullable
	private static DetailAST findFieldDef(@Nullable DetailAST root, @Nonnull String name, int lineNo, int columnNo) {
		final var stack = new ArrayDeque<DetailAST>();
		for (var sibling = root; sibling != null; sibling = sibling.getNextSibling())
			stack.push(sibling);
		while (!stack.isEmpty()) {
			final var node = stack.pop();
			if (node.getType() == TokenTypes.VARIABLE_DEF) {
				final var parent = node.getParent();
				if (parent != null && parent.getType() == TokenTypes.OBJBLOCK) {
					final var ident = node.findFirstToken(TokenTypes.IDENT);
					if (ident != null && name.equals(ident.getText())
							&& ident.getLineNo() == lineNo
							&& ident.getColumnNo() == columnNo)
						return node;
				}
			}
			for (var c = node.getFirstChild(); c != null; c = c.getNextSibling())
				stack.push(c);
		}
		return null;
	}

	@CheckReturnValue
	@Nullable
	private static DetailAST findFieldDefForInline(@Nonnull List<String> lines, int lineIndex, int column) {
		return findFieldDefForInlineUsing(lines, lineIndex, column, FixerAst.DEFAULT_PARSER);
	}

	@CheckReturnValue
	@Nullable
	static DetailAST findFieldDefForInlineUsing(
			@Nonnull List<String> lines,
			int lineIndex,
			int column,
			@Nonnull ThrowingParser parser
	) {
		if (lineIndex < 0 || lineIndex >= lines.size())
			return null;
		final var lineText = lines.get(lineIndex);
		final var name = extractIdentForward(lineText, column);
		if (name == null)
			return null;
		final var root = FixerAst.parseOrNull(lines, parser);
		if (root == null)
			return null;
		return findFieldDef(root, name, lineIndex + 1, column);
	}

	/**
	 * What else in {@code lines} declares {@code name}, ignoring the {@code removed} declarations the fix deletes,
	 * or null when nothing does.
	 */
	@CheckReturnValue
	@Nullable
	private static String findShadowKind(
			@Nonnull List<String> lines,
			@Nonnull String name,
			@Nonnull Collection<DetailAST> removed
	) {
		return findShadowKindUsing(lines, name, removed, FixerAst.DEFAULT_PARSER);
	}

	@CheckReturnValue
	@Nullable
	static String findShadowKindUsing(
			@Nonnull List<String> lines,
			@Nonnull String name,
			@Nonnull Collection<DetailAST> removed,
			@Nonnull ThrowingParser parser
	) {
		final var root = FixerAst.parseOrNull(lines, parser);
		if (root == null)
			return "potential shadow (file does not parse cleanly)";
		return walkForShadow(root, name, removed);
	}

	/** The first declarator of the declaration {@code fieldDef} belongs to, the one holding its modifiers. */
	@CheckReturnValue
	@Nonnull
	private static DetailAST firstDeclarator(@Nonnull DetailAST fieldDef) {
		var first = fieldDef;
		while (first.getPreviousSibling() != null && first.getPreviousSibling().getType() == TokenTypes.COMMA)
			first = first.getPreviousSibling().getPreviousSibling();
		return first;
	}

	/**
	 * Handles a violation on a blank-final field whose value is assigned in a
	 * sibling {@code static { ... }} block by removing both the field
	 * declaration and the cinit assignment statement.
	 */
	@CheckReturnValue
	@Nonnull
	private static FixAttempt fixCinit(
			@Nonnull List<String> lines,
			int lineIndex,
			@Nonnull DetailAST fieldDef,
			int endLine,
			int endCol,
			@Nonnull boolean[] inTextBlockMask,
			@Nonnull boolean[] inBlockCommentMask
	) {
		final var fieldName = fieldDef.findFirstToken(TokenTypes.IDENT).getText();
		final var root = requireNonNull(FixerAst.parseOrNull(lines));
		final var objBlock = fieldDef.getParent();
		final var enclosingTypeName = AstText.getEnclosingTypeName(objBlock);
		final var packageName = AstText.getPackageName(root);
		final var cinitAssign = PreferStaticImportConstantCheck.findStaticInitAssign(objBlock, fieldName);
		if (cinitAssign == null)
			return new SkipResult(SkipMessages.PREFER_STATIC_IMPORT_CONSTANT_SKIP_CINIT);

		final var cinitLine = cinitAssign.getLineNo() - 1;
		if (cinitLine < 0 || cinitLine >= lines.size())
			return new SkipResult(SkipMessages.PREFER_STATIC_IMPORT_CONSTANT_SKIP_CINIT);

		final var cinitLineText = lines.get(cinitLine);
		final var lhsNode = cinitAssign.getFirstChild();
		if (lhsNode == null)
			return new SkipResult(SkipMessages.PREFER_STATIC_IMPORT_CONSTANT_SKIP_CINIT);

		var leftmostLhs = lhsNode;
		while (leftmostLhs.getFirstChild() != null)
			leftmostLhs = leftmostLhs.getFirstChild();
		final var lhsLeftmostColumn = SpanReformat.charColumn(lines, leftmostLhs);
		if (leftmostLhs.getLineNo() - 1 != cinitLine)
			return new SkipResult(SkipMessages.PREFER_STATIC_IMPORT_CONSTANT_SKIP_CINIT);

		// TODO: a literal '=' or ';' in a string/char literal earlier on the
		// line could misalign these scans, though the AST already ensures the
		// line is a real assignment; a comment-/literal-aware scan would be
		// more robust. The field's own line is scanned from its start, so an `=`
		// ahead of the field there is taken for the assignment's
		final var rhsEqPos = cinitLineText.indexOf('=', lineIndex == cinitLine ? 0 : lhsLeftmostColumn);
		final var rhsSemiPos = cinitLineText.indexOf(';', rhsEqPos + 1);
		if (rhsEqPos < 0 || rhsSemiPos < 0)
			return new SkipResult(SkipMessages.PREFER_STATIC_IMPORT_CONSTANT_SKIP_CINIT);

		DetailAST staticInit = null;
		DetailAST staticInitRcurly = null;
		final var cinitExpr = cinitAssign.getParent();
		if (cinitExpr != null) {
			final var slist = cinitExpr.getParent();
			if (slist != null && slist.getType() == TokenTypes.SLIST) {
				var onlyCinit = true;
				for (var child = slist.getFirstChild(); child != null; child = child.getNextSibling()) {
					if (child == cinitExpr
							|| child.getType() == TokenTypes.RCURLY
							|| child.getType() == TokenTypes.SEMI
							|| child.getType() == TokenTypes.EMPTY_STAT)
						continue;
					onlyCinit = false;
					break;
				}
				if (onlyCinit) {
					final var maybeStaticInit = slist.getParent();
					final var lastChild = slist.getLastChild();
					if (maybeStaticInit != null && maybeStaticInit.getType() == TokenTypes.STATIC_INIT
							&& lastChild != null && lastChild.getType() == TokenTypes.RCURLY
							&& maybeStaticInit.getLineNo() - 1 >= 0
							&& maybeStaticInit.getLineNo() - 1 < lines.size()
							&& lastChild.getLineNo() - 1 >= 0
							&& lastChild.getLineNo() - 1 < lines.size()
							&& lastChild.getLineNo() >= maybeStaticInit.getLineNo()) {
						staticInit = maybeStaticInit;
						staticInitRcurly = lastChild;
					}
				}
			}
		}

		if (lhsLeftmostColumn < 0 || lhsLeftmostColumn > rhsEqPos)
			return new SkipResult(SkipMessages.PREFER_STATIC_IMPORT_CONSTANT_SKIP_CINIT);
		final var beforeAssign = stripCommentsForClassification(cinitLineText.substring(lhsLeftmostColumn, rhsEqPos));
		final var beforeAssignTrimmed = beforeAssign.replaceAll("\\s+", "");
		final var qualifiedLhs = enclosingTypeName == null ? null : enclosingTypeName + "." + fieldName;
		final var fqLhs = (packageName == null || qualifiedLhs == null) ? null : packageName + "." + qualifiedLhs;
		if (!beforeAssignTrimmed.equals(fieldName)
				&& (qualifiedLhs == null || !beforeAssignTrimmed.equals(qualifiedLhs))
				&& (fqLhs == null || !beforeAssignTrimmed.equals(fqLhs)))
			return new SkipResult(SkipMessages.PREFER_STATIC_IMPORT_CONSTANT_SKIP_CINIT);

		final var rhsText = cinitLineText.substring(rhsEqPos + 1, rhsSemiPos).strip();
		final var aliasParts = parseAliasFromRhs(rhsText);
		if (aliasParts == null)
			return new SkipResult(SkipMessages.PREFER_STATIC_IMPORT_CONSTANT_SKIP_CINIT);
		final var classChain = aliasParts[0];
		final var constName = aliasParts[1];

		if (!isPrivate(fieldDef))
			return new SkipResult(SkipMessages.PREFER_STATIC_IMPORT_CONSTANT_SKIP_VISIBILITY);

		final var fqcn = resolveFqcn(lines, inTextBlockMask, classChain, FixContext.getFilePath());
		if (fqcn == null)
			return new SkipResult(SkipMessages.PREFER_STATIC_IMPORT_CONSTANT_SKIP);

		final var group = FieldConsolidationCheck.declarationGroup(firstDeclarator(fieldDef));
		final var renameNeeded = !fieldName.equals(constName);
		final var removed = List.of(fieldDef);
		final var qualifiedUse = new Rewrite(classChain + "." + constName, constName);
		// only a blank final declared beside others has its `Cls.MEMBER` uses rewritten when it keeps its name
		final var shadowKind = renameNeeded
				|| group.size() > 1 && rewritesQualifiedUse(lines, cinitLine, cinitLine, qualifiedUse)
				? localNameClash(lines, fieldName, removed, renameNeeded)
				: null;
		if (shadowKind != null) {
			return new SkipResult(
					SkipMessages.PREFER_STATIC_IMPORT_CONSTANT_SKIP_SHADOW.formatted(shadowKind)
			);
		}
		if (renameNeeded
				&& (findShadowKind(lines, constName, removed) != null || hasBareUse(lines, constName, removed))) {
			return new SkipResult(
					SkipMessages.PREFER_STATIC_IMPORT_CONSTANT_SKIP_RENAME_TARGET.formatted(constName)
			);
		}

		final var importsToAdd = Set.of("static " + fqcn + "." + constName);

		final var targets = renameNeeded
				? List.of(qualifiedUse.target(), fieldName)
				: List.of(qualifiedUse.target());

		if (lineIndex == cinitLine) {
			if (fieldDef.getLineNo() - 1 != lineIndex)
				return new SkipResult(SkipMessages.PREFER_STATIC_IMPORT_CONSTANT_SKIP_CINIT);
			final var assignmentStart =
					commentLeadStart(cinitLineText, FixerAst.maskAll(lines).get(cinitLine), lhsLeftmostColumn);
			final var removeBlock = staticInit != null
					&& !staticBlockHasComments(
							lines,
							staticInit.getLineNo() - 1,
							staticInitRcurly.getLineNo() - 1,
							SpanReformat.charColumn(lines, staticInit),
							SpanReformat.charColumn(lines, staticInitRcurly),
							cinitLine,
							assignmentStart,
							rhsSemiPos
					);
			if (removeBlock
					&& (staticInit.getLineNo() - 1 != cinitLine || staticInitRcurly.getLineNo() - 1 != cinitLine))
				return new SkipResult(SkipMessages.PREFER_STATIC_IMPORT_CONSTANT_SKIP_CINIT);
			final var removedFrom = removeBlock
					? requireNonNull(AstSpan.tokenStart(lines, staticInit))
					: new TextPos(cinitLine, assignmentStart);
			final var removedTo = removeBlock
					? requireNonNull(AstSpan.tokenEnd(lines, staticInitRcurly))
					: new TextPos(cinitLine, rhsSemiPos + 1);
			if (group.size() > 1) {
				return fixCinitDeclarator(
						lines, group, fieldDef, removedFrom, removedTo, targets, constName, importsToAdd
				);
			}
			final var fieldDeclStart = SpanReformat.charColumn(lines, fieldDef);
			final var lineText = lines.get(lineIndex);
			if (fieldDeclStart < 0 || fieldDeclStart > endCol
					|| endCol >= removedFrom.index()
					|| removedFrom.index() > lineText.length()
					|| removedTo.index() < removedFrom.index()
					|| removedTo.index() > lineText.length())
				return new SkipResult(SkipMessages.PREFER_STATIC_IMPORT_CONSTANT_SKIP_CINIT);
			final var rest = lineText.substring(endCol + 1, removedFrom.index())
					+ lineText.substring(removedTo.index());
			final var rawNewLine =
					requireNonNullElse(joinAround(lineText.substring(0, fieldDeclStart), rest), "").stripTrailing();
			var newLine = rawNewLine;
			if (renameNeeded) {
				final var editedLines = new ArrayList<>(lines);
				editedLines.set(lineIndex, rawNewLine);
				final var editedKeep = unrenamableNames(editedLines);
				if (editedKeep == null)
					return new SkipResult(SkipMessages.PREFER_STATIC_IMPORT_CONSTANT_SKIP_CINIT);
				final var keepOnLine = new HashSet<TextPos>();
				for (var pos : editedKeep) {
					if (pos.line() == lineIndex)
						keepOnLine.add(new TextPos(0, pos.index()));
				}
				newLine = rewriteOutsideLiterals(
						List.of(rawNewLine), -1, -1, targets, constName, keepOnLine
				).getOrDefault(0, rawNewLine);
			}
			// a line left holding nothing but a comment goes, comment and all, unless the comment runs on below
			// it or is a paired directive, whose pair deleting it would unbalance
			final var emptied = JavaLineScanner.stripCommentsAndStrings(newLine, LexerState.NONE).isBlank();
			if (emptied
					&& (lineIndex + 1 < lines.size() && inBlockCommentMask[lineIndex + 1]
							|| isPairedDirective(newLine)))
				return new SkipResult(SkipMessages.PREFER_STATIC_IMPORT_CONSTANT_SKIP_CINIT);
			final var deleteTop = emptied
					? attachedCommentTop(lines, lineIndex, inBlockCommentMask)
					: lineIndex;
			final var modifiedLines = renameNeeded
					? rewriteOutsideLiterals(
							lines, deleteTop, lineIndex, targets, constName, requireNonNull(unrenamableNames(lines))
					)
					: new TreeMap<Integer, String>();
			if (modifiedLines.isEmpty()) {
				if (!emptied)
					return new FixResult(lineIndex, lineIndex, List.of(newLine), importsToAdd);
				final var deletion = LineDeletion.deleteRange(lines, deleteTop, lineIndex, importsToAdd);
				return finalizeBodyFix(
						lines,
						fieldDef,
						removeBlock ? staticInit : null,
						deletion.startLine(),
						deletion.endLine(),
						deletion.replacement(),
						importsToAdd
				);
			}
			final var rangeStart = Math.min(deleteTop, modifiedLines.firstKey());
			final var rangeEnd = Math.max(lineIndex, modifiedLines.lastKey());
			final var replacement = new ArrayList<String>();
			for (var i = rangeStart; i <= rangeEnd; ++i) {
				if (i == lineIndex && !emptied)
					replacement.add(newLine);
				else if (i < deleteTop || i > lineIndex)
					replacement.add(modifiedLines.getOrDefault(i, lines.get(i)));
			}
			return new FixResult(rangeStart, rangeEnd, replacement, importsToAdd);
		}

		if (!stripCommentsForClassification(lines.get(endLine).substring(endCol + 1)).isEmpty())
			return new SkipResult(SkipMessages.PREFER_STATIC_IMPORT_CONSTANT_SKIP_CINIT);
		final var cinitTop = attachedCommentTop(lines, cinitLine, inBlockCommentMask);
		// a static block holding nothing but the assignment and the comments above it still goes, and those
		// comments, which are kept, move out to where it was. A paired directive among them stays in the block,
		// whose span it may mark
		final var runTop = commentRunTop(lines, cinitTop, inBlockCommentMask);
		final var commentTop = group.size() > 1
				|| IntStream.range(runTop, cinitTop).anyMatch(i -> isPairedDirective(lines.get(i)))
				? cinitTop
				: runTop;
		final var removeBlock = staticInit != null
				&& staticBlockEmptiedBy(lines, staticInit, staticInitRcurly, commentTop, cinitLine);
		// a block comment closing ahead of the assignment on its line, and not a Javadoc going with it, stays whole
		final var commentTail = inBlockCommentMask[cinitLine] && cinitTop == cinitLine
				? cinitLineText.substring(0, cinitLineText.indexOf("*/") + 2)
				: "";
		final var carriedOut = new ArrayList<String>();
		if (removeBlock) {
			carriedOut.addAll(lines.subList(commentTop, cinitTop));
			if (!commentTail.isEmpty() && commentTop < cinitTop)
				carriedOut.add(commentTail);
		}
		// code sharing the assignment's line stays on it, and only the assignment is cut out
		final var leadsWithCode = !stripCommentsForClassification(
				cinitLineText.substring(commentTail.length(), lhsLeftmostColumn)
		).isEmpty();
		final var trailingCode = stripCommentsForClassification(cinitLineText.substring(rhsSemiPos + 1));
		final var spliced = !removeBlock && (leadsWithCode || !trailingCode.isEmpty() || !commentTail.isEmpty());
		// the brace of a block the assignment ended would be left at the assignment's indent
		if (spliced && !leadsWithCode && trailingCode.startsWith("}"))
			return new SkipResult(SkipMessages.PREFER_STATIC_IMPORT_CONSTANT_SKIP_CINIT);
		// deleting the assignment's line alone would strand the opener of a block comment running on below it
		if (!removeBlock && !spliced && cinitLine + 1 < lines.size() && inBlockCommentMask[cinitLine + 1])
			return new SkipResult(SkipMessages.PREFER_STATIC_IMPORT_CONSTANT_SKIP_CINIT);
		final var assignmentStart = Math.max(
				commentTail.length(),
				commentLeadStart(cinitLineText, FixerAst.maskAll(lines).get(cinitLine), lhsLeftmostColumn)
		);
		var removedFrom = removeBlock
				? requireNonNull(AstSpan.tokenStart(lines, staticInit))
				: new TextPos(spliced ? cinitLine : cinitTop, spliced ? assignmentStart : 0);
		final var removedTo = removeBlock
				? requireNonNull(AstSpan.tokenEnd(lines, staticInitRcurly))
				: new TextPos(cinitLine, spliced ? rhsSemiPos + 1 : cinitLineText.length());
		final var blockHeaded = removeBlock && !inBlockCommentMask[removedFrom.line()]
				&& FixerAst.maskAll(lines).get(removedFrom.line()).substring(0, removedFrom.index()).isBlank();
		if (group.size() > 1) {
			if (blockHeaded)
				removedFrom = headedBlockStart(lines, removedFrom.line(), inBlockCommentMask);
			return fixCinitDeclarator(lines, group, fieldDef, removedFrom, removedTo, targets, constName, importsToAdd);
		}
		// deleting the field's last line would strand the opener of a block comment running on below it
		if (endLine + 1 < lines.size() && inBlockCommentMask[endLine + 1])
			return new SkipResult(SkipMessages.PREFER_STATIC_IMPORT_CONSTANT_SKIP_CINIT);
		final var astFieldLine = Math.max(0, fieldDef.getLineNo() - 1);
		final var declTop = Math.min(lineIndex, astFieldLine);
		// deleting from a line that begins inside a block comment would strand the comment's opener
		if (inBlockCommentMask[declTop])
			return new SkipResult(SkipMessages.PREFER_STATIC_IMPORT_CONSTANT_SKIP_CINIT);
		if (blockHeaded)
			removedFrom = headedBlockStart(lines, removedFrom.line(), inBlockCommentMask);
		final String remainder;
		if (spliced) {
			final var head = cinitLineText.substring(0, removedFrom.index()).stripTrailing();
			final var tail = cinitLineText.substring(removedTo.index()).strip();
			remainder = head.isBlank()
					? LineText.extractIndent(cinitLineText) + tail
					: tail.isEmpty() ? head : head + " " + tail;
		}
		else if (removeBlock) {
			remainder = joinAround(
					lines.get(removedFrom.line()).substring(0, removedFrom.index()),
					lines.get(removedTo.line()).substring(removedTo.index())
			);
		}
		else
			remainder = null;
		final var deleteTop = attachedCommentTop(lines, declTop, inBlockCommentMask);

		var rangeStart = Math.min(deleteTop, removedFrom.line());
		var rangeEnd = Math.max(endLine, removedTo.line());
		final var modifiedLines = renameNeeded
				? rewriteOutsideLiterals(
						lines, deleteTop, endLine, targets, constName, requireNonNull(unrenamableNames(lines))
				)
				: new TreeMap<Integer, String>();
		if (remainder != null
				&& (modifiedLines.containsKey(removedFrom.line()) || modifiedLines.containsKey(removedTo.line())))
			return new SkipResult(SkipMessages.PREFER_STATIC_IMPORT_CONSTANT_SKIP_CINIT);
		if (!modifiedLines.isEmpty()) {
			rangeStart = Math.min(rangeStart, modifiedLines.firstKey());
			rangeEnd = Math.max(rangeEnd, modifiedLines.lastKey());
		}
		final var replacement = new ArrayList<String>();
		for (var i = rangeStart; i <= rangeEnd; ++i) {
			if (i >= deleteTop && i <= endLine)
				continue;
			if (i >= removedFrom.line() && i <= removedTo.line()) {
				if (i == removedFrom.line() && !carriedOut.isEmpty()) {
					final var indent = LineText.extractIndent(lines.get(removedFrom.line()));
					final var innerIndent = LineText.extractIndent(carriedOut.getFirst()).length();
					for (var comment : carriedOut) {
						final var outdented = comment.length() >= innerIndent
								&& comment.substring(0, innerIndent).isBlank()
								? comment.substring(innerIndent)
								: comment.stripLeading();
						replacement.add(indent + outdented.stripTrailing());
					}
				}
				if (i == removedFrom.line() && remainder != null)
					replacement.add(remainder);
				continue;
			}
			replacement.add(modifiedLines.getOrDefault(i, lines.get(i)));
		}
		return finalizeBodyFix(
				lines, fieldDef, removeBlock ? staticInit : null, rangeStart, rangeEnd, replacement, importsToAdd
		);
	}

	/**
	 * {@link #fixCinit} for a blank final declared beside other names ({@code private static final int X, Y;}).
	 * Only the converted name leaves the declaration, the way {@link #fixMultiVar} drops a converted variable,
	 * and {@code [assignmentFrom, assignmentTo)}, its static-block assignment or the whole block, goes with it.
	 */
	@CheckReturnValue
	@Nonnull
	private static FixAttempt fixCinitDeclarator(
			@Nonnull List<String> lines,
			@Nonnull List<DetailAST> group,
			@Nonnull DetailAST fieldDef,
			@Nonnull TextPos assignmentFrom,
			@Nonnull TextPos assignmentTo,
			@Nonnull List<String> targets,
			@Nonnull String constName,
			@Nonnull Set<String> importsToAdd
	) {
		final var index = group.indexOf(fieldDef);
		final var last = index == group.size() - 1;
		// a later name goes with the comma ahead of it, any other with the comma after it
		final var declFrom = requireNonNull(
				AstSpan.tokenStart(
						lines, last ? fieldDef.getPreviousSibling() : fieldDef.findFirstToken(TokenTypes.IDENT)
				)
		);
		final var declTo = requireNonNull(AstSpan.tokenStart(
				lines,
				last
						? requireNonNull(FieldConsolidationCheck.semi(group))
						: group.get(index + 1).findFirstToken(TokenTypes.IDENT)
		));
		// a comment written with the name that leaves has no declarator left to sit by, so its text goes
		// on a line of its own above the declaration, as fixMultiVar's rebuild puts it
		final var comments = SpanComments.inside(lines, new TextSpan(declFrom, declTo), List.of());
		if (!SpanComments.mergeable(comments))
			return new SkipResult(SkipMessages.FIX_UNMERGEABLE_COMMENT);
		final var carried = SpanComments.merge(comments);
		final var masks = FqnResolver.computeLineMasks(lines);
		final var declStart = findDeclarationStart(
				lines, fieldDef.findFirstToken(TokenTypes.IDENT).getLineNo() - 1, masks.inTextBlock(), masks.inBlockComment()
		);
		final var edited = lines.toArray(String[]::new);
		// the later span goes first, so the positions of the earlier one still hold
		if (assignmentFrom.line() < declFrom.line()
				|| assignmentFrom.line() == declFrom.line() && assignmentFrom.index() < declFrom.index()) {
			removeSpan(edited, declFrom, declTo);
			removeSpan(edited, assignmentFrom, assignmentTo);
		}
		else {
			removeSpan(edited, assignmentFrom, assignmentTo);
			removeSpan(edited, declFrom, declTo);
		}
		collapseBlankAroundDeleted(edited);
		final var fixed = new ArrayList<String>();
		var commentAt = 0;
		for (var i = 0; i < edited.length; ++i) {
			if (edited[i] == null)
				continue;
			if (i < declStart)
				++commentAt;
			fixed.add(edited[i]);
		}
		final var keep = unrenamableNames(fixed);
		if (keep == null)
			return new SkipResult(SkipMessages.PREFER_STATIC_IMPORT_CONSTANT_SKIP_CINIT);
		rewriteOutsideLiterals(fixed, -1, -1, targets, constName, keep).forEach(fixed::set);
		if (!carried.isEmpty())
			fixed.add(commentAt, LineText.extractIndent(lines.get(declStart)) + carried);
		return changedLines(lines, fixed, importsToAdd);
	}

	/**
	 * Handles a violation on one variable of a multi-variable declaration by
	 * deleting EVERY convertible alias in that declaration and adding a static
	 * import for each, so the declaration converges in a single pass. Non-alias
	 * variables stay in place; when none remain the declaration is deleted outright.
	 */
	@CheckReturnValue
	@Nonnull
	private static FixAttempt fixMultiVar(
			@Nonnull List<String> lines,
			int lineIndex,
			@Nonnull DetailAST fieldDef,
			int endLine,
			int endCol,
			@Nonnull boolean[] inTextBlockMask,
			@Nonnull boolean[] inBlockCommentMask
	) {
		final var varName = fieldDef.findFirstToken(TokenTypes.IDENT).getText();
		// only comments follow the `;`, since the caller refuses code there: the rebuild writes them
		// after its own `;`, and a deletion keeps them on a line of their own
		final var trailing = lines.get(endLine).substring(endCol + 1);

		final var declStart = findDeclarationStart(lines, lineIndex, inTextBlockMask, inBlockCommentMask);
		// The AST's VARIABLE_DEF starts above `declStart` when modifiers or annotations sit on
		// their own line above the `final` keyword. Those lines belong to the declaration being
		// dropped, so both the deletion span and every scan below have to reach them.
		final var declTop = Math.clamp(fieldDef.getLineNo() - 1, 0, declStart);
		// Deleting from a `declTop` that begins inside a block comment would strand the
		// unterminated opener on a prior line.
		if (inBlockCommentMask[declTop])
			return new SkipResult(SkipMessages.PREFER_STATIC_IMPORT_CONSTANT_SKIP_MULTI_VAR);
		for (var i = declTop; i <= endLine; ++i) {
			if (inTextBlockMask[i] || inBlockCommentMask[i])
				continue;
			if (hasUnconfinedLineComment(i == endLine ? lines.get(i).substring(0, endCol + 1) : lines.get(i)))
				return new SkipResult(SkipMessages.PREFER_STATIC_IMPORT_CONSTANT_SKIP_MULTI_VAR);
		}

		final var stitched = stitchDeclaration(lines, declStart, endLine);
		final var parse = parseMultiVarSegments(stitched);
		if (parse == null || parse.segments().size() < 2)
			return new SkipResult(SkipMessages.PREFER_STATIC_IMPORT_CONSTANT_SKIP_MULTI_VAR);

		var targetIndex = -1;
		for (var i = 0; i < parse.segments().size(); ++i) {
			if (parse.segments().get(i).name().equals(varName)) {
				targetIndex = i;
				break;
			}
		}
		if (targetIndex < 0)
			return new SkipResult(SkipMessages.PREFER_STATIC_IMPORT_CONSTANT_SKIP_MULTI_VAR);

		final var aliasParts = parseAliasFromRhs(parse.segments().get(targetIndex).rhs());
		if (aliasParts == null)
			return new SkipResult(SkipMessages.PREFER_STATIC_IMPORT_CONSTANT_SKIP);
		if (!isPrivate(fieldDef))
			return new SkipResult(SkipMessages.PREFER_STATIC_IMPORT_CONSTANT_SKIP_VISIBILITY);

		final var fqcn = resolveFqcn(lines, inTextBlockMask, aliasParts[0], FixContext.getFilePath());
		if (fqcn == null)
			return new SkipResult(SkipMessages.PREFER_STATIC_IMPORT_CONSTANT_SKIP);

		final var aliasClasses = new HashSet<String>();
		final var convertible = new ArrayList<Integer>();
		final var converted = new ArrayList<ConvertedAlias>();
		final var convertedNames = new HashSet<String>();
		final var claimedMembers = new LinkedHashMap<String, String>();
		final var renames = new ArrayList<Rewrite>();
		final var siblingImports = new TreeSet<String>();
		final var siblingRewrites = new ArrayList<Rewrite>();
		for (var i = 0; i < parse.segments().size(); ++i) {
			final var seg = parse.segments().get(i);
			final var parts = i == targetIndex ? aliasParts : parseAliasFromRhs(seg.rhs());
			if (parts == null)
				continue;
			final var segFqcn = i == targetIndex
					? fqcn
					: resolveFqcn(lines, inTextBlockMask, parts[0], FixContext.getFilePath());
			if (segFqcn == null || conflictsWithExistingStaticImport(lines, inTextBlockMask, segFqcn, parts[1]))
				continue;
			// Two aliases of the same member name from different classes cannot both be
			// static-imported. Converting one and leaving the other declared just hands the
			// collision to that sibling's own violation, whose conflict scan runs before this
			// pass's imports are inserted and so cannot see them.
			final var claimedBy = claimedMembers.putIfAbsent(parts[1], segFqcn);
			if (claimedBy != null && !claimedBy.equals(segFqcn))
				return new SkipResult(SkipMessages.PREFER_STATIC_IMPORT_CONSTANT_SKIP_CONFLICT);
			final var qualifiedUse = new Rewrite(parts[0] + "." + parts[1], parts[1]);
			aliasClasses.add(parts[0]);
			convertible.add(i);
			converted.add(new ConvertedAlias(seg.name(), qualifiedUse));
			convertedNames.add(seg.name());
			siblingImports.add("static " + segFqcn + "." + parts[1]);
			siblingRewrites.add(qualifiedUse);
			if (!seg.name().equals(parts[1]))
				renames.add(new Rewrite(seg.name(), parts[1]));
		}
		siblingRewrites.addAll(renames);

		final var removed = new ArrayList<DetailAST>();
		for (var declarator : FieldConsolidationCheck.declarationGroup(firstDeclarator(fieldDef))) {
			if (convertedNames.contains(declarator.findFirstToken(TokenTypes.IDENT).getText())) {
				removed.add(declarator);
				continue;
			}
			// the rebuild rewrites a converted name a kept initializer writes bare, but `Cls.A` would lose its field
			final var qualified = qualifiedReference(lines, inTextBlockMask, declarator, convertedNames, aliasClasses);
			if (qualified != null) {
				return new SkipResult(
						SkipMessages.PREFER_STATIC_IMPORT_CONSTANT_SKIP_QUALIFIED_REFERENCE.formatted(qualified)
				);
			}
		}
		// every converted alias hands its `Cls.MEMBER` uses, and when renamed its local name, to the bare member, so
		// each has to clear the same shadow checks, not just the reported variable
		for (var alias : converted) {
			final var renamed = !alias.name().equals(alias.qualifiedUse().replacement());
			if (!renamed && !rewritesQualifiedUse(lines, declTop, endLine, alias.qualifiedUse()))
				continue;
			final var shadowKind = localNameClash(lines, alias.name(), removed, renamed);
			if (shadowKind != null) {
				return new SkipResult(
						SkipMessages.PREFER_STATIC_IMPORT_CONSTANT_SKIP_SHADOW.formatted(shadowKind)
				);
			}
		}
		// a converted sibling named like the member is the one use of that bare name the static import takes over rightly
		for (var rename : renames) {
			if (findShadowKind(lines, rename.replacement(), removed) != null
					|| !convertedNames.contains(rename.replacement())
							&& hasBareUse(lines, rename.replacement(), removed)) {
				return new SkipResult(
						SkipMessages.PREFER_STATIC_IMPORT_CONSTANT_SKIP_RENAME_TARGET.formatted(rename.replacement())
				);
			}
		}

		final var importsToAdd = Set.copyOf(siblingImports);
		final var keep = requireNonNull(unrenamableNames(lines));
		final var modifiedLines = rewriteOutsideLiterals(lines, declTop, endLine, siblingRewrites, keep);

		// the rebuild below would emit a bare `private static final int ;`
		if (convertible.size() == parse.segments().size()) {
			final var deleteTop = attachedCommentTop(lines, declTop, inBlockCommentMask);
			// a comment written among the declarators has no declaration left to sit in, so its text stays
			// behind where the declaration was, on one line of its own. A directive keeps every comment
			// as written, each on its own line in source order: only deleted code sat between them, so
			// a pair still brackets the same code, and a lone one still reaches the lines after it
			final var inside = SpanComments.inside(
					lines,
					new TextSpan(new TextPos(declTop, 0), new TextPos(endLine, endCol + 1)),
					List.of()
			);
			final var indent = LineText.extractIndent(lines.get(declTop));
			final var merged = SpanComments.merge(inside);
			final var carried = new ArrayList<String>();
			if (!SpanComments.mergeable(inside)) {
				// a block comment's later lines are listed from their line start, indentation and all
				for (var comment : inside)
					carried.add(comment.startsWith("/") ? indent + comment.strip() : comment.stripTrailing());
			}
			else if (!merged.isEmpty())
				carried.add(indent + merged);
			final var kept = trailing.strip();
			if (modifiedLines.isEmpty() && carried.isEmpty() && kept.isEmpty()) {
				final var baseDeletion = LineDeletion.deleteRange(lines, deleteTop, endLine, importsToAdd);
				return finalizeBodyFix(
						lines,
						fieldDef,
						null,
						baseDeletion.startLine(),
						baseDeletion.endLine(),
						baseDeletion.replacement(),
						importsToAdd
				);
			}
			final var wideStart = modifiedLines.isEmpty() ? deleteTop : Math.min(deleteTop, modifiedLines.firstKey());
			final var wideEnd = modifiedLines.isEmpty() ? endLine : Math.max(endLine, modifiedLines.lastKey());
			final var wide = new ArrayList<String>();
			for (var i = wideStart; i <= wideEnd; ++i) {
				if (i == declTop)
					wide.addAll(carried);
				if (i == declTop && !kept.isEmpty())
					wide.add(indent + kept);
				if (i >= deleteTop && i <= endLine)
					continue;
				wide.add(modifiedLines.getOrDefault(i, lines.get(i)));
			}
			return new FixResult(wideStart, wideEnd, wide, importsToAdd);
		}

		final var sb = new StringBuilder();
		final var prefix = stitched.substring(0, parse.firstNameStart());
		final var typeEnd = JavaLineScanner.stripCommentsAndStrings(prefix, LexerState.NONE).stripTrailing().length();
		// a comment written with a converted name, between the type and a converted first name included, has no
		// declarator left to sit by, so its text goes on a line of its own above the declaration
		final var carried = new ArrayList<String>();
		if (convertible.contains(0))
			carried.addAll(commentsIn(prefix.substring(typeEnd)));
		sb.append(convertible.contains(0) && !prefix.substring(typeEnd).isBlank()
				? prefix.substring(0, typeEnd) + ' '
				: prefix
		);
		var first = true;
		for (var i = 0; i < parse.segments().size(); ++i) {
			if (convertible.contains(i)) {
				final var dropped = parse.segments().get(i);
				carried.addAll(commentsIn(dropped.lead()));
				carried.addAll(commentsIn(dropped.mid()));
				carried.addAll(commentsIn(dropped.rhs()));
				continue;
			}
			if (!first)
				sb.append(", ");
			first = false;
			final var segment = parse.segments().get(i);
			final var lead = segment.lead().strip();
			if (!lead.isEmpty())
				sb.append(lead).append(' ');
			sb.append(segment.name());
			final var mid = segment.mid().strip();
			if (!mid.isEmpty())
				sb.append(mid.startsWith("[") ? "" : " ").append(mid);
			sb.append(" = ").append(
					rewriteOutsideLiterals(
							segment.rhs(), renames, keepWithin(keep, stitched, declStart, segment.rhsStart())
					)
			);
		}
		if (!SpanComments.mergeable(carried))
			return new SkipResult(SkipMessages.FIX_UNMERGEABLE_COMMENT);
		sb.append(';').append(trailing);
		final var newDecl = sb.toString();

		final var rangeStart = modifiedLines.isEmpty()
				? declStart
				: Math.min(declStart, modifiedLines.firstKey());
		final var rangeEnd = modifiedLines.isEmpty()
				? endLine
				: Math.max(endLine, modifiedLines.lastKey());
		final var newDeclLines = List.of(newDecl.split("\n", -1));
		final var carriedComment = SpanComments.merge(carried);
		final var replacement = new ArrayList<String>();
		for (var i = rangeStart; i <= rangeEnd; ++i) {
			if (i == declStart) {
				if (!carriedComment.isEmpty())
					replacement.add(LineText.extractIndent(lines.get(declStart)) + carriedComment);
				replacement.addAll(newDeclLines);
			}
			else if (i > declStart && i <= endLine)
				continue;
			else
				replacement.add(modifiedLines.getOrDefault(i, lines.get(i)));
		}
		return new FixResult(rangeStart, rangeEnd, replacement, importsToAdd);
	}

	/**
	 * Whether {@code lines} name {@code name} bare outside {@code removed}, not as a qualified member or a name
	 * {@link #isUnrenamable} holds for. Such a use already reads something a static wildcard import or a supertype
	 * provides, and a single static import of {@code name} would silently take it over.
	 */
	@CheckReturnValue
	private static boolean hasBareUse(
			@Nonnull List<String> lines, @Nonnull String name, @Nonnull Collection<DetailAST> removed
	) {
		final var stack = new ArrayDeque<DetailAST>();
		stack.push(requireNonNull(FixerAst.parseOrNull(lines)));
		while (!stack.isEmpty()) {
			final var node = stack.pop();
			if (node.getType() == TokenTypes.VARIABLE_DEF && isRemoved(node, removed))
				continue;
			if (node.getType() == TokenTypes.IDENT && name.equals(node.getText()) && !isUnrenamable(node)
					&& !(node.getParent().getType() == TokenTypes.DOT && node.getPreviousSibling() != null))
				return true;
			for (var child = node.getFirstChild(); child != null; child = child.getNextSibling())
				stack.push(child);
		}
		return false;
	}

	/**
	 * Scans {@code text} for a real {@code //} or {@code /*} comment marker
	 * whose start column falls within {@code [from, to)}. The scan tracks
	 * string, char, and text-block literal state from the beginning of the
	 * line so a {@code //} sitting inside {@code "//"} or {@code """ ... //
	 * ... """} is not mistaken for a comment marker.
	 */
	@CheckReturnValue
	static boolean hasCommentMarker(@Nonnull String text, int from, int to) {
		final var upper = Math.min(to, text.length());
		final var lower = Math.max(0, from);
		var offset = 0;
		while (offset < text.length()) {
			final var rel = JavaLineScanner.firstCommentMarker(text.substring(offset), LexerState.NONE);
			if (rel < 0)
				return false;
			final var col = offset + rel;
			if (col >= lower && col < upper)
				return true;
			if (col >= upper)
				return false;
			// a `//` runs to end of line, so no marker can start in the range after it
			if (text.charAt(col + 1) == '/')
				return false;
			final var closeRel = JavaLineScanner.multilineLiteralCloseIndex(text.substring(col + 2), IN_BLOCK_COMMENT);
			if (closeRel < 0)
				return false;
			offset = col + 2 + closeRel;
		}
		return false;
	}

	/**
	 * State-aware scan returning {@code true} when {@code line} contains a
	 * real {@code //} line-comment marker (i.e. one not sitting inside a
	 * string, char, text-block, or block-comment literal).
	 */
	@CheckReturnValue
	private static boolean hasUnconfinedLineComment(@Nonnull String line) {
		var offset = 0;
		while (offset < line.length()) {
			final var rel = JavaLineScanner.firstCommentMarker(line.substring(offset), LexerState.NONE);
			if (rel < 0)
				return false;
			final var col = offset + rel;
			if (line.charAt(col + 1) == '/')
				return true;
			final var closeRel = JavaLineScanner.multilineLiteralCloseIndex(line.substring(col + 2), IN_BLOCK_COMMENT);
			if (closeRel < 0)
				return false;
			offset = col + 2 + closeRel;
		}
		return false;
	}

	/**
	 * Whether {@code root} writes {@code name} bare as a case label of a switch {@link #switchesOverPrimitiveOrString}
	 * cannot type. Such a label may name a constant of an enum rather than a field, and renaming it would change it.
	 */
	@CheckReturnValue
	private static boolean hasUnprovenCaseLabel(@Nonnull DetailAST root, @Nonnull String name) {
		final var stack = new ArrayDeque<DetailAST>();
		stack.push(root);
		while (!stack.isEmpty()) {
			final var node = stack.pop();
			if (node.getType() == TokenTypes.IDENT && name.equals(node.getText())
					&& node.getParent().getType() == TokenTypes.EXPR
					&& node.getParent().getParent().getType() == TokenTypes.LITERAL_CASE
					&& !switchesOverPrimitiveOrString(root, node.getParent().getParent().getParent().getParent()))
				return true;
			for (var child = node.getFirstChild(); child != null; child = child.getNextSibling())
				stack.push(child);
		}
		return false;
	}

	/**
	 * Where a removed static block whose {@code static} starts line {@code staticLine} begins once the comment
	 * heading it (see {@link #attachedCommentTop}) goes too: that comment's first line, past its indent.
	 */
	@CheckReturnValue
	@Nonnull
	private static TextPos headedBlockStart(
			@Nonnull List<String> lines, int staticLine, @Nonnull boolean[] inBlockCommentMask
	) {
		final var top = attachedCommentTop(lines, staticLine, inBlockCommentMask);
		final var text = lines.get(top);
		return new TextPos(top, text.length() - text.stripLeading().length());
	}

	@CheckReturnValue
	@Nullable
	private static String identifyLambdaShadow(@Nonnull DetailAST node, @Nonnull String name) {
		for (var c = node.getFirstChild(); c != null; c = c.getNextSibling()) {
			if (c.getType() == TokenTypes.IDENT && name.equals(c.getText()))
				return "lambda parameter";
		}
		return null;
	}

	@CheckReturnValue
	@Nullable
	private static String identifyParameterDefShadow(@Nonnull DetailAST node, @Nonnull String name) {
		if (!matchesIdent(node, name))
			return null;
		final var parent = node.getParent();
		if (parent == null)
			return "parameter in an unrecognized context";
		if (parent.getType() == TokenTypes.LITERAL_CATCH)
			return "catch parameter";
		if (parent.getType() == TokenTypes.LAMBDA)
			return "lambda parameter";
		if (parent.getType() == TokenTypes.PARAMETERS) {
			final var grandparent = parent.getParent();
			if (grandparent != null) {
				if (grandparent.getType() == TokenTypes.METHOD_DEF)
					return "method parameter";
				if (grandparent.getType() == TokenTypes.CTOR_DEF)
					return "constructor parameter";
				if (grandparent.getType() == TokenTypes.LAMBDA)
					return "lambda parameter";
			}
		}
		return "parameter in an unrecognized context";
	}

	@CheckReturnValue
	@Nullable
	private static String identifyShadow(
			@Nonnull DetailAST node,
			@Nonnull String name,
			@Nonnull Collection<DetailAST> removed
	) {
		return switch (node.getType()) {
			case TokenTypes.ANNOTATION_DEF ->
					matchesIdent(node, name) ? "annotation type with the same name" : null;
			case TokenTypes.ANNOTATION_FIELD_DEF ->
					matchesIdent(node, name) ? "member of an annotation type" : null;
			case TokenTypes.CLASS_DEF ->
					matchesIdent(node, name) ? "nested class with the same name" : null;
			case TokenTypes.ENUM_CONSTANT_DEF ->
					matchesIdent(node, name) ? "enum constant with the same name" : null;
			case TokenTypes.ENUM_DEF ->
					matchesIdent(node, name) ? "nested enum with the same name" : null;
			case TokenTypes.INTERFACE_DEF ->
					matchesIdent(node, name) ? "nested interface with the same name" : null;
			case TokenTypes.LAMBDA -> identifyLambdaShadow(node, name);
			case TokenTypes.METHOD_DEF ->
					matchesIdent(node, name) ? "method with the same name" : null;
			case TokenTypes.PARAMETER_DEF -> identifyParameterDefShadow(node, name);
			case TokenTypes.PATTERN_VARIABLE_DEF ->
					matchesIdent(node, name) ? "pattern variable" : null;
			case TokenTypes.RECORD_COMPONENT_DEF ->
					matchesIdent(node, name) ? "record component with the same name" : null;
			case TokenTypes.RECORD_DEF ->
					matchesIdent(node, name) ? "nested record with the same name" : null;
			case TokenTypes.RESOURCE ->
					matchesIdent(node, name) ? "try-with-resources variable" : null;
			case TokenTypes.TYPE_PARAMETER ->
					matchesIdent(node, name) ? "type parameter with the same name" : null;
			case TokenTypes.VARIABLE_DEF -> identifyVariableDefShadow(node, name, removed);
			default -> null;
		};
	}

	@CheckReturnValue
	@Nullable
	private static String identifyVariableDefShadow(
			@Nonnull DetailAST node,
			@Nonnull String name,
			@Nonnull Collection<DetailAST> removed
	) {
		if (!matchesIdent(node, name) || isRemoved(node, removed))
			return null;
		final var parent = node.getParent();
		if (parent == null)
			return "variable in an unrecognized context";
		return switch (parent.getType()) {
			case TokenTypes.FOR_EACH_CLAUSE -> "for-each variable";
			case TokenTypes.FOR_INIT -> "for-loop variable";
			case TokenTypes.OBJBLOCK -> "field with the same name";
			default -> "local variable";
		};
	}

	/** The body of the type that most closely encloses {@code node}, or null when no type does. */
	@CheckReturnValue
	@Nullable
	private static DetailAST innermostBody(@Nonnull DetailAST node) {
		var body = node.getParent();
		while (body != null && body.getType() != TokenTypes.OBJBLOCK)
			body = body.getParent();
		return body;
	}

	/**
	 * Detects a multi-variable declaration ({@code TYPE A = ..., B = ...;}).
	 * Two shapes indicate one:
	 * <ul>
	 *   <li>A {@code ,} at paren-depth 0 between the first {@code =} and the
	 *       terminating {@code ;} (seen when the violation is on the first
	 *       variable; the stitched declaration spans the whole statement).</li>
	 *   <li>No {@code final} keyword in the prefix before the first {@code =}
	 *       (seen when the violation is on a continuation line; the stitched
	 *       declaration starts from that line and misses the modifiers of the
	 *       overall declaration).</li>
	 * </ul>
	 * Commas inside generic type arguments ({@code Map<String, Integer>}) sit
	 * before the first {@code =}, so they don't trigger the depth-0 scan.
	 */
	@CheckReturnValue
	private static boolean isMultiVariableDeclaration(@Nonnull String declarationText, boolean startsInTextBlock) {
		final var text = stripAnnotations(stripCommentsForClassification(declarationText, startsInTextBlock));
		final var eq = text.indexOf('=');
		if (eq < 0)
			return false;
		var hasFinal = false;
		for (var token : text.substring(0, eq).split("\\s+")) {
			if (token.equals("final")) {
				hasFinal = true;
				break;
			}
		}
		if (!hasFinal)
			return true;
		var depth = 0;
		for (var i = eq + 1; i < text.length(); ++i) {
			final var c = text.charAt(i);
			if (c == '(')
				++depth;
			else if (c == ')')
				--depth;
			else if (depth == 0 && c == ',')
				return true;
			else if (depth == 0 && c == ';')
				return false;
		}
		return false;
	}

	/**
	 * Whether the comment on {@code line} marks one end of a pair: a span checks or formatting are switched off
	 * for, or a folding region. Moving or deleting it would change what the pair covers.
	 */
	@CheckReturnValue
	private static boolean isPairedDirective(@Nonnull String line) {
		final var text = line.strip();
		for (var marker : PAIRED_DIRECTIVE_MARKERS) {
			if (text.contains(marker))
				return true;
		}
		return PAIRED_DIRECTIVE_WORDS.contains(commentWord(text));
	}

	/** Whether the declaration {@code fieldDef} belongs to is {@code private}, wherever its modifiers are written. */
	@CheckReturnValue
	private static boolean isPrivate(@Nonnull DetailAST fieldDef) {
		return firstDeclarator(fieldDef).findFirstToken(TokenTypes.MODIFIERS)
				.findFirstToken(TokenTypes.LITERAL_PRIVATE) != null;
	}

	/**
	 * Whether the variable {@code declaration} is one of {@code removed}. Matched by where its name is written, not
	 * by identity, since {@code removed} may come from another parse of the same buffer.
	 */
	@CheckReturnValue
	private static boolean isRemoved(@Nonnull DetailAST declaration, @Nonnull Collection<DetailAST> removed) {
		final var ident = declaration.findFirstToken(TokenTypes.IDENT);
		for (var removedDeclaration : removed) {
			final var removedIdent = removedDeclaration.findFirstToken(TokenTypes.IDENT);
			if (removedIdent.getLineNo() == ident.getLineNo() && removedIdent.getColumnNo() == ident.getColumnNo())
				return true;
		}
		return false;
	}

	/**
	 * Whether {@code ident} names something other than a variable, which a static import of a field never rebinds: a
	 * label, the label a {@code break} or {@code continue} names, the method a method reference names, or the element
	 * an annotation argument names.
	 */
	@CheckReturnValue
	private static boolean isUnrenamable(@Nonnull DetailAST ident) {
		return switch (ident.getParent().getType()) {
			case TokenTypes.ANNOTATION_MEMBER_VALUE_PAIR -> ident.getPreviousSibling() == null;
			case TokenTypes.LABELED_STAT, TokenTypes.LITERAL_BREAK, TokenTypes.LITERAL_CONTINUE -> true;
			case TokenTypes.METHOD_REF -> ident.getPreviousSibling() != null;
			default -> false;
		};
	}

	/**
	 * The first line of the last Javadoc among the comment-only lines {@code [runTop, top)}, or {@code top} when
	 * there is none, or when a paired directive sits between its end and {@code top}.
	 */
	@CheckReturnValue
	private static int javadocTop(
			@Nonnull List<String> lines, int runTop, int top, @Nonnull boolean[] inBlockCommentMask
	) {
		for (var start = top - 1; start >= runTop; --start) {
			final var opener = lines.get(start).strip();
			if (inBlockCommentMask[start] || !opener.startsWith("/**") || opener.startsWith("/**/"))
				continue;
			var end = start;
			while (end + 1 < top && inBlockCommentMask[end + 1])
				++end;
			for (var i = end + 1; i < top; ++i) {
				if (isPairedDirective(lines.get(i)))
					return top;
			}
			return start;
		}
		return top;
	}

	/** {@code head} and {@code tail} rejoined around removed text, or null when nothing but whitespace is left. */
	@CheckReturnValue
	@Nullable
	private static String joinAround(@Nonnull String head, @Nonnull String tail) {
		if (tail.isBlank())
			return head.isBlank() ? null : head.stripTrailing();
		return head.isBlank() ? head + tail.stripLeading() : head + tail;
	}

	/**
	 * {@code keep}'s positions counted from {@code offset} in {@code stitched}, the lines from {@code firstLine} on
	 * joined by newlines, for a rewrite of the text starting there.
	 */
	@CheckReturnValue
	@Nonnull
	private static Set<TextPos> keepWithin(
			@Nonnull Set<TextPos> keep, @Nonnull String stitched, int firstLine, int offset
	) {
		final var lineStart = stitched.lastIndexOf('\n', offset - 1) + 1;
		final var line = firstLine + (int) stitched.substring(0, lineStart).chars().filter(c -> c == '\n').count();
		final var index = offset - lineStart;
		final var within = new HashSet<TextPos>();
		for (var pos : keep) {
			if (pos.line() > line)
				within.add(new TextPos(pos.line() - line, pos.index()));
			else if (pos.line() == line && pos.index() >= index)
				within.add(new TextPos(0, pos.index() - index));
		}
		return within;
	}

	/**
	 * What clashes with an alias's local name {@code name}, or null when nothing does: a declaration
	 * {@link #findShadowKind} finds, which would capture the bare member the fix writes for {@code Cls.MEMBER} or, for a
	 * {@code renamed} alias, have its own uses renamed, and for a {@code renamed} alias a case label
	 * {@link #hasUnprovenCaseLabel} holds for, which the rename would rewrite.
	 */
	@CheckReturnValue
	@Nullable
	private static String localNameClash(
			@Nonnull List<String> lines,
			@Nonnull String name,
			@Nonnull Collection<DetailAST> removed,
			boolean renamed
	) {
		final var shadowKind = findShadowKind(lines, name, removed);
		if (shadowKind != null || !renamed)
			return shadowKind;
		return hasUnprovenCaseLabel(requireNonNull(FixerAst.parseOrNull(lines)), name) ? UNTYPED_CASE_LABEL : null;
	}

	@CheckReturnValue
	private static boolean matchesIdent(@Nonnull DetailAST node, @Nonnull String name) {
		final var ident = node.findFirstToken(TokenTypes.IDENT);
		return ident != null && name.equals(ident.getText());
	}

	/**
	 * Parses {@code = [(]+ Ident ( . Ident )+ [)]+ ;} starting from the first
	 * {@code =} in the stitched declaration.
	 *
	 * @return {@code {classChain, memberName}} on success, where
	 * {@code classChain} joins all segments before the final dot with
	 * {@code "."}. Returns {@code null} when the RHS isn't a pure
	 * parenthesized dot chain.
	 */
	@CheckReturnValue
	@Nullable
	private static String[] parseAlias(@Nonnull String declarationText) {
		final var text = stripAnnotations(stripCommentsForClassification(declarationText));
		final var eq = text.indexOf('=');
		if (eq < 0)
			return null;
		var pos = skipWhitespace(text, eq + 1);

		var parenDepth = 0;
		while (pos < text.length() && text.charAt(pos) == '(') {
			++parenDepth;
			pos = skipWhitespace(text, pos + 1);
		}

		final var segments = new ArrayList<String>();
		while (true) {
			if (pos >= text.length()
					|| !LineText.isIdentifierStart(text.charAt(pos)))
				return null;
			final var segStart = pos;
			while (pos < text.length()
					&& LineText.isIdentifierPart(text.charAt(pos)))
				++pos;
			segments.add(text.substring(segStart, pos));
			pos = skipWhitespace(text, pos);
			if (pos >= text.length() || text.charAt(pos) != '.')
				break;
			pos = skipWhitespace(text, pos + 1);
		}
		if (segments.size() < 2)
			return null;

		while (pos < text.length() && text.charAt(pos) == ')') {
			if (parenDepth == 0)
				return null;
			--parenDepth;
			pos = skipWhitespace(text, pos + 1);
		}
		if (parenDepth != 0)
			return null;

		if (pos >= text.length() || text.charAt(pos) != ';')
			return null;

		final var member = segments.removeLast();
		return new String[]{String.join(".", segments), member};
	}

	@CheckReturnValue
	@Nullable
	private static String[] parseAliasFromRhs(@Nonnull String rhs) {
		return parseAlias("X = " + rhs + ";");
	}

	@CheckReturnValue
	@Nonnull
	static DetailAST parseLinesToAst(@Nonnull List<String> lines) throws CheckstyleException {
		return JavaParser.parseFileText(
				new FileText(new File("synthetic.java"), lines),
				JavaParser.Options.WITHOUT_COMMENTS
		);
	}

	/**
	 * Splits the stitched declaration into each variable's name and verbatim RHS, plus the position
	 * of the first variable's name (where the verbatim modifiers+type prefix ends). Comments, string,
	 * char and text-block content are masked, and {@code ()}/{@code {}} depth is tracked, so commas and
	 * semicolons inside them don't split the declaration. Unicode escapes (JLS 3.3) are not
	 * translated.
	 */
	@CheckReturnValue
	@Nullable
	private static MultiVarParse parseMultiVarSegments(@Nonnull String stitched) {
		final var masked = JavaLineScanner.stripCommentsAndStrings(stitched, LexerState.NONE);
		final var len = masked.length();
		var i = 0;
		var depth = 0;
		var lastIdentStart = -1;
		var lastIdentEnd = -1;

		// Annotation argument lists sit at paren depth > 0, so any '='/','/';' inside them is skipped
		// without a dedicated annotation scan.
		while (i < len) {
			final var c = masked.charAt(i);
			if (c == '(' || c == '{') {
				++depth;
				lastIdentStart = lastIdentEnd = -1;
				++i;
			}
			else if (c == ')' || c == '}') {
				if (--depth < 0)
					return null;
				lastIdentStart = lastIdentEnd = -1;
				++i;
			}
			else if (depth == 0 && c == '=')
				break;
			else if (LineText.isIdentifierPart(c)) {
				if (lastIdentEnd != i)
					lastIdentStart = i;
				lastIdentEnd = i + 1;
				++i;
			}
			else
				++i;
		}

		if (i >= len || lastIdentStart < 0)
			return null;

		final var firstNameStart = lastIdentStart;
		final var segments = new ArrayList<VarSegment>();
		var lead = "";
		while (true) {
			final var name = stitched.substring(lastIdentStart, lastIdentEnd);
			final var mid = stitched.substring(lastIdentEnd, i);
			++i;
			final var rhsStart = i;
			while (i < len) {
				final var c = masked.charAt(i);
				if (c == '(' || c == '{')
					++depth;
				else if (c == ')' || c == '}') {
					if (--depth < 0)
						return null;
				}
				else if (depth == 0 && (c == ',' || c == ';'))
					break;
				++i;
			}
			if (i >= len)
				return null;
			final var rhs = stitched.substring(rhsStart, i);
			segments.add(new VarSegment(
					lead, name, mid, rhs.strip(), rhsStart + rhs.length() - rhs.stripLeading().length()
			));
			if (masked.charAt(i) == ';')
				return new MultiVarParse(firstNameStart, segments);
			final var comma = i;
			do ++i;
			while (i < len && Character.isWhitespace(masked.charAt(i)));
			if (i >= len || !LineText.isIdentifierStart(masked.charAt(i)))
				return null;
			lead = stitched.substring(comma + 1, i);
			lastIdentStart = i;
			while (i < len && LineText.isIdentifierPart(masked.charAt(i)))
				++i;
			lastIdentEnd = i;
			while (i < len && Character.isWhitespace(masked.charAt(i)))
				++i;
			if (i >= len || masked.charAt(i) != '=')
				return null;
		}
	}

	/**
	 * Whether {@code qualifier}, a plain name, provably names a type other than the one whose body is {@code objBlock}:
	 * one of {@code aliasClasses}, which a converted alias already reads its member through, a type whose body
	 * encloses {@code objBlock}, or a class an import, a sibling source file or {@code java.lang} binds it to. Any other
	 * name, one only a wildcard import could bind among them, may be a variable of the declaring type.
	 */
	@CheckReturnValue
	private static boolean provablyOtherType(
			@Nonnull List<String> lines,
			@Nonnull boolean[] inTextBlockMask,
			@Nonnull DetailAST objBlock,
			@Nonnull String qualifier,
			@Nonnull Set<String> aliasClasses
	) {
		if (typeNames(objBlock).contains(qualifier))
			return false;
		if (aliasClasses.contains(qualifier) || enclosingTypeNames(objBlock).contains(qualifier))
			return true;
		return switch (FqnResolver.resolve(
				lines, inTextBlockMask, qualifier.split("\\.", 2)[0], FixContext.getFilePath()
		).source()) {
			case EXPLICIT_IMPORT, JAVA_LANG, SAME_PACKAGE_SIBLING -> true;
			case NONE, WILDCARD -> false;
		};
	}

	/**
	 * The first of {@code names} that {@code declarator}'s initializer reaches through a qualifier the static import
	 * cannot stand in for, or null when it reaches none that way: a field of a qualifier that is no provably other
	 * type than the declaring one (see {@link #provablyOtherType}), such as the declaring type itself ({@code Cls.A},
	 * {@code Outer.Cls.A}, {@code pkg.Cls.A}) or a variable ({@code INSTANCE.A}), or a field or method reference of a
	 * qualifier that is no name at all ({@code self().A}, {@code self()::A}). {@code aliasClasses} are the classes the
	 * converted aliases read their members through.
	 */
	@CheckReturnValue
	@Nullable
	private static String qualifiedReference(
			@Nonnull List<String> lines,
			@Nonnull boolean[] inTextBlockMask,
			@Nonnull DetailAST declarator,
			@Nonnull Set<String> names,
			@Nonnull Set<String> aliasClasses
	) {
		final var stack = new ArrayDeque<DetailAST>();
		final var assign = declarator.findFirstToken(TokenTypes.ASSIGN);
		if (assign != null)
			stack.push(assign);
		while (!stack.isEmpty()) {
			final var node = stack.pop();
			final var parentType = node.getParent().getType();
			if (node.getType() == TokenTypes.IDENT && names.contains(node.getText())
					&& node.getPreviousSibling() != null
					&& (parentType == TokenTypes.DOT || parentType == TokenTypes.METHOD_REF)) {
				final var qualifier = qualifierName(node.getParent().getFirstChild());
				if (qualifier == null
						|| parentType == TokenTypes.DOT
								&& !provablyOtherType(
										lines, inTextBlockMask, declarator.getParent(), qualifier, aliasClasses
								))
					return node.getText();
			}
			for (var child = node.getFirstChild(); child != null; child = child.getNextSibling())
				stack.push(child);
		}
		return null;
	}

	/** {@code qualifier} as written when it is a plain name ({@code Cls}, {@code pkg.Cls}), or null when it is any other expression. */
	@CheckReturnValue
	@Nullable
	private static String qualifierName(@Nonnull DetailAST qualifier) {
		final var stack = new ArrayDeque<DetailAST>();
		stack.push(qualifier);
		while (!stack.isEmpty()) {
			final var node = stack.pop();
			if (node.getType() != TokenTypes.DOT && node.getType() != TokenTypes.IDENT)
				return null;
			for (var child = node.getFirstChild(); child != null; child = child.getNextSibling())
				stack.push(child);
		}
		return qualifier.getType() == TokenTypes.IDENT ? qualifier.getText() : AstText.dottedName(qualifier);
	}

	/** Removes {@code [from, to)} from {@code edited}, rejoining the rest of its first and last lines (see {@link #joinAround}). */
	private static void removeSpan(@Nonnull String[] edited, @Nonnull TextPos from, @Nonnull TextPos to) {
		final var head = edited[from.line()].substring(0, from.index());
		final var tail = edited[to.line()].substring(to.index());
		for (var i = from.line() + 1; i <= to.line(); ++i)
			edited[i] = null;
		edited[from.line()] = joinAround(head, tail);
	}

	/**
	 * {@code text}, which may span lines, with {@code rewrites} applied as {@link #rewriteOutsideLiterals} applies them to a file,
	 * {@code keep} counted from the start of {@code text}.
	 */
	@CheckReturnValue
	@Nonnull
	private static String rewriteOutsideLiterals(
			@Nonnull String text, @Nonnull List<Rewrite> rewrites, @Nonnull Set<TextPos> keep
	) {
		final var lines = List.of(text.split("\n", -1));
		final var rewritten = new ArrayList<>(lines);
		rewriteOutsideLiterals(lines, -1, -1, rewrites, keep).forEach(rewritten::set);
		return String.join("\n", rewritten);
	}

	/** Applies {@code rewrites} to every whole-identifier match outside literals and comments, except the names written at {@code keep}. */
	@CheckReturnValue
	@Nonnull
	private static SortedMap<Integer, String> rewriteOutsideLiterals(
			@Nonnull List<String> lines,
			int skipStart,
			int skipEnd,
			@Nonnull List<Rewrite> rewrites,
			@Nonnull Set<TextPos> keep
	) {
		final var modified = new TreeMap<Integer, String>();
		final var maskedLines = FixerAst.maskAll(lines);
		for (var lineIdx = 0; lineIdx < lines.size(); ++lineIdx) {
			if (lineIdx >= skipStart && lineIdx <= skipEnd)
				continue;
			final var line = lines.get(lineIdx);
			final var masked = maskedLines.get(lineIdx);
			final var sb = new StringBuilder();
			var i = 0;
			while (i < line.length()) {
				var matched = false;
				for (var rewrite : rewrites) {
					final var target = rewrite.target();
					if (i + target.length() > line.length())
						continue;
					if (!masked.regionMatches(i, target, 0, target.length()))
						continue;
					final var prev = i == 0 ? ' ' : line.charAt(i - 1);
					final var next = i + target.length() >= line.length()
							? ' '
							: line.charAt(i + target.length());
					if (LineText.isIdentifierPart(prev) || prev == '.')
						continue;
					if (LineText.isIdentifierPart(next))
						continue;
					if (keep.contains(new TextPos(lineIdx, i)))
						continue;
					sb.append(rewrite.replacement());
					i += target.length();
					matched = true;
					break;
				}
				if (!matched) {
					sb.append(line.charAt(i));
					++i;
				}
			}
			if (!sb.toString().equals(line))
				modified.put(lineIdx, sb.toString());
		}
		return modified;
	}

	@CheckReturnValue
	@Nonnull
	static SortedMap<Integer, String> rewriteOutsideLiterals(
			@Nonnull List<String> lines,
			int skipStart,
			int skipEnd,
			@Nonnull List<String> targets,
			@Nonnull String replacement,
			@Nonnull Set<TextPos> keep
	) {
		final var rewrites = new ArrayList<Rewrite>(targets.size());
		for (var target : targets)
			rewrites.add(new Rewrite(target, replacement));
		return rewriteOutsideLiterals(lines, skipStart, skipEnd, rewrites, keep);
	}

	/**
	 * Whether {@code lines} outside {@code [skipStart, skipEnd]} write the {@code Cls.MEMBER} that {@code qualifiedUse}
	 * rewrites to the bare member, which a declaration of the same name in scope there would capture.
	 */
	@CheckReturnValue
	private static boolean rewritesQualifiedUse(
			@Nonnull List<String> lines, int skipStart, int skipEnd, @Nonnull Rewrite qualifiedUse
	) {
		return !rewriteOutsideLiterals(lines, skipStart, skipEnd, List.of(qualifiedUse), Set.of()).isEmpty();
	}

	@CheckReturnValue
	private static int skipWhitespace(@Nonnull String s, int pos) {
		while (pos < s.length() && Character.isWhitespace(s.charAt(pos)))
			++pos;
		return pos;
	}

	/**
	 * Whether nothing but stray {@code ;} is left inside the static block {@code staticInit}, closing on
	 * {@code rcurly}, once lines {@code [from, to]} are deleted from it.
	 */
	@CheckReturnValue
	private static boolean staticBlockEmptiedBy(
			@Nonnull List<String> lines,
			@Nonnull DetailAST staticInit,
			@Nonnull DetailAST rcurly,
			int from,
			int to
	) {
		final var masked = FixerAst.maskAll(lines);
		final var open = requireNonNull(AstSpan.tokenEnd(lines, staticInit.findFirstToken(TokenTypes.SLIST)));
		final var close = requireNonNull(AstSpan.tokenStart(lines, rcurly));
		for (var i = open.line(); i <= close.line(); ++i) {
			if (i >= from && i <= to)
				continue;
			final var start = i == open.line() ? open.index() : 0;
			final var end = i == close.line() ? close.index() : lines.get(i).length();
			final var text = lines.get(i).substring(start, end);
			if (!text.equals(masked.get(i).substring(start, end)) || !text.replace(";", "").isBlank())
				return false;
		}
		return true;
	}

	@CheckReturnValue
	static boolean staticBlockHasComments(
			@Nonnull List<String> lines,
			int staticStartLine,
			int staticEndLine,
			int staticStartCol,
			int staticEndCol,
			int cinitLine,
			int lhsLeftmostColumn,
			int rhsSemiPos
	) {
		for (var i = staticStartLine; i <= staticEndLine; ++i) {
			final var line = lines.get(i);
			final var from = i == staticStartLine ? staticStartCol : 0;
			final var to = i == staticEndLine ? staticEndCol + 1 : line.length();
			if (i == staticStartLine && i != cinitLine
					&& !line.substring(0, Math.clamp(staticStartCol, 0, line.length())).isBlank())
				return true;
			if (i == staticEndLine && i != cinitLine
					&& !line.substring(Math.clamp(staticEndCol + 1, 0, line.length())).isBlank())
				return true;
			if (i == cinitLine) {
				if (hasCommentMarker(line, from, lhsLeftmostColumn)
						|| hasCommentMarker(line, rhsSemiPos + 1, to))
					return true;
			}
			else if (hasCommentMarker(line, from, to))
				return true;
		}
		return false;
	}

	@CheckReturnValue
	@Nonnull
	private static String stitchDeclaration(@Nonnull List<String> lines, int startLine, int endLine) {
		final var sb = new StringBuilder();
		for (var i = startLine; i <= endLine; ++i) {
			if (i > startLine)
				sb.append('\n');
			sb.append(lines.get(i));
		}
		return sb.toString();
	}

	/**
	 * Drops annotations so an element-value {@code =} ({@code @A(x = 1)})
	 * can't masquerade as the field's initializer.
	 */
	@CheckReturnValue
	@Nonnull
	private static String stripAnnotations(@Nonnull String text) {
		final var sb = new StringBuilder();
		for (var i = 0; i < text.length(); ++i) {
			final var c = text.charAt(i);
			if (c != '@') {
				sb.append(c);
				continue;
			}
			var j = i + 1;
			while (j < text.length() && LineText.isIdentifierPart(text.charAt(j)))
				++j;
			while (j < text.length() && Character.isWhitespace(text.charAt(j)))
				++j;
			if (j >= text.length() || text.charAt(j) != '(') {
				i = j - 1;
				continue;
			}
			var depth = 0;
			for (; j < text.length(); ++j) {
				final var cj = text.charAt(j);
				if (cj == '(')
					++depth;
				else if (cj == ')') {
					--depth;
					if (depth == 0) {
						++j;
						break;
					}
				}
			}
			i = j - 1;
		}
		return sb.toString();
	}

	/**
	 * Whether {@code literalSwitch} provably switches over a primitive or a {@code String}: its selector is a literal,
	 * or a name every declaration in {@code root} gives such a type, one of which provably reaches the selector (see
	 * {@link #declarationReaches}). A {@code var} declaration gives the type {@link ProvenTypes} proves for it. Over
	 * anything else, an enum among them, a bare case label may name a constant of the selector's type.
	 */
	@CheckReturnValue
	private static boolean switchesOverPrimitiveOrString(@Nonnull DetailAST root, @Nonnull DetailAST literalSwitch) {
		final var selector = literalSwitch.findFirstToken(TokenTypes.EXPR).getFirstChild();
		if (SWITCH_LITERALS.contains(selector.getType()))
			return true;
		if (selector.getType() != TokenTypes.IDENT)
			return false;
		final var name = selector.getText();
		var reached = false;
		final var stack = new ArrayDeque<DetailAST>();
		stack.push(root);
		while (!stack.isEmpty()) {
			final var node = stack.pop();
			final var nodeType = node.getType();
			if (nodeType == TokenTypes.LAMBDA && identifyLambdaShadow(node, name) != null)
				return false;
			if ((nodeType == TokenTypes.PARAMETER_DEF || nodeType == TokenTypes.PATTERN_VARIABLE_DEF
					|| nodeType == TokenTypes.RECORD_COMPONENT_DEF || nodeType == TokenTypes.RESOURCE
					|| nodeType == TokenTypes.VARIABLE_DEF) && matchesIdent(node, name)) {
				final var written = declaredTypeName(node);
				final var type = "var".equals(written) ? ProvenTypes.declaredTypeKey(node) : written;
				if (type == null || !PRIMITIVE_OR_STRING_TYPES.contains(type))
					return false;
				reached |= declarationReaches(node, selector);
			}
			for (var child = node.getFirstChild(); child != null; child = child.getNextSibling())
				stack.push(child);
		}
		return reached;
	}

	/**
	 * The names the type whose body is {@code objBlock} can be written as: {@code Inner}, {@code Outer.Inner}, and,
	 * for a type nested in no method or anonymous class, the same with its package in front.
	 */
	@CheckReturnValue
	@Nonnull
	private static Set<String> typeNames(@Nonnull DetailAST objBlock) {
		final var names = new HashSet<String>();
		var block = objBlock;
		var name = "";
		while (true) {
			final var simpleName = AstText.getEnclosingTypeName(block);
			if (simpleName == null)
				return names;
			name = name.isEmpty() ? simpleName : simpleName + "." + name;
			names.add(name);
			final var outer = block.getParent().getParent();
			if (outer == null || outer.getType() == TokenTypes.COMPILATION_UNIT)
				break;
			if (outer.getType() != TokenTypes.OBJBLOCK)
				return names;
			block = outer;
		}
		final var packageName = AstText.getPackageName(objBlock);
		if (packageName != null)
			names.add(packageName + "." + name);
		return names;
	}

	/** Where {@code lines} write a name {@link #isUnrenamable} holds for, or null when they do not parse. */
	@CheckReturnValue
	@Nullable
	private static Set<TextPos> unrenamableNames(@Nonnull List<String> lines) {
		final var root = FixerAst.parseOrNull(lines);
		if (root == null)
			return null;
		final var positions = new HashSet<TextPos>();
		final var stack = new ArrayDeque<DetailAST>();
		stack.push(root);
		while (!stack.isEmpty()) {
			final var node = stack.pop();
			if (node.getType() == TokenTypes.IDENT && isUnrenamable(node))
				positions.add(requireNonNull(AstSpan.tokenStart(lines, node)));
			for (var child = node.getFirstChild(); child != null; child = child.getNextSibling())
				stack.push(child);
		}
		return positions;
	}

	/**
	 * Iterative depth-first AST walk. Avoids stack overflow on
	 * generator-produced files with thousand-level-deep call chains where a
	 * recursive walker would blow the JVM stack.
	 */
	@CheckReturnValue
	@Nullable
	private static String walkForShadow(
			@Nullable DetailAST root,
			@Nonnull String name,
			@Nonnull Collection<DetailAST> removed
	) {
		final var stack = new ArrayDeque<DetailAST>();
		for (var sibling = root; sibling != null; sibling = sibling.getNextSibling())
			stack.push(sibling);
		while (!stack.isEmpty()) {
			final var node = stack.pop();
			final var kind = identifyShadow(node, name, removed);
			if (kind != null)
				return kind;
			for (var c = node.getFirstChild(); c != null; c = c.getNextSibling())
				stack.push(c);
		}
		return null;
	}

	@Nonnull
	@Override
	public FixAttempt fix(@Nonnull List<String> lines, int lineIndex, int charColumn) {
		final var line = lines.get(lineIndex);
		if (charColumn == line.length())
			return new SkipResult(SkipMessages.FIX_POSITION_BOUNDS);
		final var fieldDef =
				requireNonNull(findFieldDefForInline(lines, lineIndex, LineText.columnOfCharIndex(line, charColumn)));
		final var splits = declarationSplits(lines, fieldDef);
		if (splits.isEmpty())
			return fixDeclaration(lines, lineIndex, fieldDef);

		final var split = new ArrayList<>(lines);
		var splitLineIndex = lineIndex;
		var splitColumn = charColumn;
		// the line being split may open on a continuation indent (a wrapped annotation, a text
		// block's closer), and a kept declaration is rebuilt at this one
		final var indent = "\t".repeat(AstIndent.tabsFor(fieldDef));
		for (var at : splits.reversed()) {
			final var text = split.get(at.line());
			final var rest = text.substring(at.index()).stripLeading();
			split.set(at.line(), text.substring(0, at.index()).stripTrailing());
			split.add(at.line() + 1, indent + rest);
			if (at.line() == splitLineIndex)
				splitColumn = indent.length() + splitColumn - (text.length() - rest.length());
			if (at.line() <= splitLineIndex)
				++splitLineIndex;
		}
		final var splitFieldDef = findFieldDefForInline(
				split, splitLineIndex, LineText.columnOfCharIndex(split.get(splitLineIndex), splitColumn)
		);
		final var attempt = fixDeclaration(split, splitLineIndex, requireNonNull(splitFieldDef));
		if (!(attempt instanceof FixResult result))
			return attempt;
		final var fixed = new ArrayList<>(split);
		fixed.subList(result.startLine(), result.endLine() + 1).clear();
		fixed.addAll(result.startLine(), result.replacement());
		return changedLines(lines, fixed, result.importsToAdd());
	}

	@CheckReturnValue
	@Nonnull
	private FixAttempt fixDeclaration(@Nonnull List<String> lines, int lineIndex, @Nonnull DetailAST fieldDef) {
		final var masks = FqnResolver.computeLineMasks(lines);
		final var inBlockCommentMask = masks.inBlockComment();
		final var inTextBlockMask = masks.inTextBlock();
		final var semi = requireNonNull(
				FieldConsolidationCheck.semi(FieldConsolidationCheck.declarationGroup(firstDeclarator(fieldDef)))
		);
		final var endLine = semi.getLineNo() - 1;
		final var endCol = LineText.charIndexOfColumn(lines.get(endLine), semi.getColumnNo());

		final var stitched = stitchDeclaration(lines, lineIndex, endLine);
		final var fieldDeclEndInStitched = stitched.length() - lines.get(endLine).length() + endCol + 1;
		final var fieldDeclOnly = stitched.substring(0, fieldDeclEndInStitched);
		if (stripAnnotations(
				stripCommentsForClassification(fieldDeclOnly, inTextBlockMask[lineIndex])
		).indexOf('=') < 0) {
			// If the violation line starts inside a multi-line block comment
			// (the closing `*/` appears on this line), deleting the field would
			// strand the opening `/*` on a prior line.
			if (inBlockCommentMask[lineIndex])
				return new SkipResult(SkipMessages.PREFER_STATIC_IMPORT_CONSTANT_SKIP);
			return fixCinit(lines, lineIndex, fieldDef, endLine, endCol, inTextBlockMask, inBlockCommentMask);
		}

		final var trailing = stripCommentsForClassification(lines.get(endLine).substring(endCol + 1));
		if (!trailing.isEmpty())
			return new SkipResult(SkipMessages.PREFER_STATIC_IMPORT_CONSTANT_SKIP);

		if (isMultiVariableDeclaration(stitched, inTextBlockMask[lineIndex]))
			return fixMultiVar(lines, lineIndex, fieldDef, endLine, endCol, inTextBlockMask, inBlockCommentMask);

		// If the decl line starts inside a multi-line block comment,
		// deleting the line would strand the opening `/*` on a prior line, and if
		// its last line opens one running on below, the opener would go and leave the rest.
		if (inBlockCommentMask[lineIndex] || endLine + 1 < lines.size() && inBlockCommentMask[endLine + 1])
			return new SkipResult(SkipMessages.PREFER_STATIC_IMPORT_CONSTANT_SKIP);

		final var parsed = parseAlias(stitched);
		if (parsed == null)
			return new SkipResult(SkipMessages.PREFER_STATIC_IMPORT_CONSTANT_SKIP);
		final var classChain = parsed[0];
		final var constName = parsed[1];

		if (!isPrivate(fieldDef))
			return new SkipResult(SkipMessages.PREFER_STATIC_IMPORT_CONSTANT_SKIP_VISIBILITY);

		final var fqcn = resolveFqcn(lines, inTextBlockMask, classChain, FixContext.getFilePath());
		if (fqcn == null)
			return new SkipResult(SkipMessages.PREFER_STATIC_IMPORT_CONSTANT_SKIP);

		final var localFieldName = fieldDef.findFirstToken(TokenTypes.IDENT).getText();
		final var renameNeeded = !localFieldName.equals(constName);

		// The AST's VARIABLE_DEF can begin on a line above `lineIndex` (the IDENT
		// line) when modifiers or annotations sit on their own line(s) above the
		// field name. Those lines belong to the declaration: the rename must skip
		// them and the deletion must reach them, since deleting only the IDENT
		// line would strand a dangling annotation/modifier (invalid Java).
		final var declTop = Math.clamp(fieldDef.getLineNo() - 1, 0, lineIndex);
		// A block comment that opens above `declTop` and closes on it makes `declTop`
		// begin inside a comment; deleting from there would strand the unterminated
		// opener on a prior line. The IDENT-line guard above misses this when modifiers
		// push `declTop` above `lineIndex`.
		if (inBlockCommentMask[declTop])
			return new SkipResult(SkipMessages.PREFER_STATIC_IMPORT_CONSTANT_SKIP);
		final var deleteTop = attachedCommentTop(lines, declTop, inBlockCommentMask);

		final var removed = List.of(fieldDef);
		final var qualifiedUse = new Rewrite(classChain + "." + constName, constName);
		final var shadowKind = renameNeeded || rewritesQualifiedUse(lines, deleteTop, endLine, qualifiedUse)
				? localNameClash(lines, localFieldName, removed, renameNeeded)
				: null;
		if (shadowKind != null) {
			return new SkipResult(
					SkipMessages.PREFER_STATIC_IMPORT_CONSTANT_SKIP_SHADOW.formatted(shadowKind)
			);
		}
		if (renameNeeded
				&& (findShadowKind(lines, constName, removed) != null || hasBareUse(lines, constName, removed))) {
			return new SkipResult(
					SkipMessages.PREFER_STATIC_IMPORT_CONSTANT_SKIP_RENAME_TARGET.formatted(constName)
			);
		}
		final var importsToAdd = Set.of("static " + fqcn + "." + constName);

		final var targets = renameNeeded
				? List.of(qualifiedUse.target(), localFieldName)
				: List.of(qualifiedUse.target());
		final var modifiedLines = rewriteOutsideLiterals(
				lines, deleteTop, endLine, targets, constName, requireNonNull(unrenamableNames(lines))
		);

		if (modifiedLines.isEmpty()) {
			final var baseDeletion = LineDeletion.deleteRange(lines, deleteTop, endLine, importsToAdd);
			return finalizeBodyFix(
					lines,
					fieldDef,
					null,
					baseDeletion.startLine(),
					baseDeletion.endLine(),
					baseDeletion.replacement(),
					importsToAdd
			);
		}

		final var rangeStart = Math.min(deleteTop, modifiedLines.firstKey());
		final var rangeEnd = Math.max(endLine, modifiedLines.lastKey());
		final var replacement = new ArrayList<String>();
		for (var i = rangeStart; i <= rangeEnd; ++i) {
			if (i >= deleteTop && i <= endLine)
				continue;
			replacement.add(modifiedLines.getOrDefault(i, lines.get(i)));
		}
		return new FixResult(rangeStart, rangeEnd, replacement, importsToAdd);
	}
}