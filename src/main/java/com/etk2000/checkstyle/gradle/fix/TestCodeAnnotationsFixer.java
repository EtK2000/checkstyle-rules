package com.etk2000.checkstyle.gradle.fix;

import com.etk2000.checkstyle.LineText;
import com.etk2000.checkstyle.TestCodeAnnotationsCheck;
import com.etk2000.checkstyle.TestCodeAnnotationsCheck.MissingAnnotation;
import com.etk2000.checkstyle.ast.AstQuery;
import com.etk2000.checkstyle.ast.AstText;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import java.util.List;
import java.util.Set;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

import org.jetbrains.annotations.VisibleForTesting;

/**
 * Adds the annotation {@link TestCodeAnnotationsCheck} reports missing, at its alphabetical place
 * among the declaration's own annotations: inline before a parameter or record component, on a line
 * of its own above a method or field. Imports it when the file does not already.
 */
class TestCodeAnnotationsFixer implements CheckstyleFixer {
	/**
	 * The token the new annotation goes in front of: the first existing annotation sorting after it,
	 * else the declaration's first token past its annotations.
	 */
	@CheckReturnValue
	@Nonnull
	private static DetailAST anchorOf(@Nonnull DetailAST declaration, @Nonnull String name) {
		var modifiers = declaration.findFirstToken(TokenTypes.MODIFIERS);
		if (modifiers == null)
			modifiers = declaration.findFirstToken(TokenTypes.ANNOTATIONS);
		for (var child = modifiers.getFirstChild(); child != null; child = child.getNextSibling()) {
			if (child.getType() != TokenTypes.ANNOTATION || AstText.annotationName(child).compareToIgnoreCase(name) > 0)
				return child;
		}
		return modifiers.getNextSibling();
	}

	/**
	 * Writes {@code missing} into {@code lines}, or the skip its refusal names. Visible to tests
	 * because a fix through {@link #fix} chooses its family from the real classpath, which always
	 * holds {@code javax.annotation} in this build, so no refusal for a classpath without a family
	 * reaches it there.
	 */
	@CheckReturnValue
	@Nonnull
	@VisibleForTesting
	static FixAttempt insert(@Nonnull List<String> lines, @Nonnull MissingAnnotation missing) {
		final var annotation = missing.annotation();
		if (annotation.refusal() != null) {
			final var reason = switch (annotation.refusal()) {
				case NAME_TAKEN -> SkipMessages.TEST_CODE_ANNOTATIONS_SKIP_NAME_TAKEN;
				case NO_FAMILY -> SkipMessages.TEST_CODE_ANNOTATIONS_SKIP_NO_FAMILY;
				case UNAVAILABLE -> SkipMessages.TEST_CODE_ANNOTATIONS_SKIP_UNAVAILABLE;
			};
			return new SkipResult(reason);
		}
		final var anchor = anchorOf(missing.declaration(), annotation.name());
		final var lineIndex = AstQuery.firstLine(anchor) - 1;
		final var line = lines.get(lineIndex);
		final var index = LineText.charIndexOfColumn(line, AstQuery.firstColumn(anchor));
		final var imports = annotation.importToAdd() == null ? Set.<String>of() : Set.of(annotation.importToAdd());
		final var before = line.substring(0, index);
		if (!missing.ownLine())
			return new FixResult(lineIndex, lineIndex, List.of(before + '@' + annotation.name() + ' ' + line.substring(index)), imports);
		if (!before.isBlank())
			return new SkipResult(SkipMessages.TEST_CODE_ANNOTATIONS_SKIP_PLACEMENT);
		return new FixResult(lineIndex, lineIndex, List.of(before + '@' + annotation.name(), line), imports);
	}

	@Nonnull
	@Override
	public FixAttempt fix(@Nonnull List<String> lines, int lineIndex, int column) {
		final var missing = FixerAst.locate(lines, lineIndex, column, TestCodeAnnotationsCheck::missingAt);
		return missing == null ? FixerAst.noTarget(lines, lineIndex, column) : insert(lines, missing);
	}
}