package com.etk2000.checkstyle.gradle.fix;

import static com.etk2000.checkstyle.gradle.fix.FixerTestUtil.assertSkipResult;
import static java.util.Objects.requireNonNull;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.etk2000.checkstyle.BaseCheckTest;
import com.etk2000.checkstyle.PreferSpecificApiCheck;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import javax.annotation.Nonnull;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

public class PreferSpecificApiFixerTest {
	private static final String TOPIC = "preferspecificapi";
	private static final String UNRECOGNIZED = "cannot rewrite: unrecognized API pattern";

	private final CheckstyleFixer fixer = new PreferSpecificApiFixer();

	/**
	 * A bare statement beside an import is not a compilation unit.
	 */
	@Test
	public void testAssertImportBesideBareStatementRefused() throws Exception {
		assertSkipResult(fixer, TOPIC, "assert_import_beside_bare_statement_refused", "cannot rewrite: unrecognized API pattern");
	}

	/**
	 * The rewrite drops the literal with what separates it from the argument beside it, and only on
	 * the call's own line, so an assertion whose other argument sits on the next line is refused. No
	 * slice can carry it: MultilineCallFormatting rejects an argument on the opening paren line.
	 */
	@ParameterizedTest
	@ValueSource(strings = {"null,\n\t\t\t\tvalue", "value,\n\t\t\t\tnull"})
	public void testAssertionWithAnArgumentOnTheNextLineSkips(@Nonnull String arguments) throws Exception {
		final var source = "import static org.junit.Assert.assertEquals;\n\nclass P {\n\tvoid m(Object value) {\n\t\tassertEquals(" + arguments + ");\n\t}\n}";
		final var lines = List.of(source.split("\n"));
		final var events = BaseCheckTest.runCheckInline(PreferSpecificApiCheck.class, source);
		assertEquals(1, events.size());
		final var lineIndex = events.getFirst().getLine() - 1;
		final var column = CheckstyleFixAction.eventCharIndex(lines.get(lineIndex), events.getFirst());
		assertEquals(new SkipResult(UNRECOGNIZED), fixer.fix(lines, lineIndex, column));
	}

	/**
	 * JUnit 4's first argument is the message, so a {@code null} there is no expected value: the
	 * locator refuses it at a position the check did not report (a stale buffer).
	 */
	@Test
	public void testAssertJ4NullInMessageSlotStaleTargetRefused() throws Exception {
		assertSkipResult(fixer, TOPIC, "assert_j4_null_in_message_slot_stale_target_refused", "cannot rewrite: unrecognized API pattern");
	}

	/**
	 * The check never reports an assertion that does not resolve to a JUnit holder, so only a fixer
	 * run at a position it did not report (a stale buffer) reaches the locator's holder refusal.
	 */
	@Test
	public void testAssertNonJunitHolderStaleTargetRefused() throws Exception {
		assertSkipResult(fixer, TOPIC, "assert_non_junit_holder_stale_target_refused", "cannot rewrite: unrecognized API pattern");
	}

	/**
	 * {@code assertTrue} takes only a {@code boolean}, so the locator refuses a {@code true} literal
	 * beside an {@code Object} at a position the check did not report (a stale buffer).
	 */
	@Test
	public void testAssertTrueObjectOperandStaleTargetRefused() throws Exception {
		assertSkipResult(fixer, TOPIC, "assert_true_object_operand_stale_target_refused", "cannot rewrite: unrecognized API pattern");
	}

	/**
	 * An invalid escape is rejected by the <em>lexer</em>, so no parseable file can carry one and
	 * these two cases can only ever be fragments.
	 */
	@Test
	public void testIndexOfCharRefusesInvalidEscape() throws Exception {
		assertSkipResult(fixer, TOPIC, "index_of_char_refuses_invalid_escape", "cannot rewrite: unrecognized API pattern");
	}

	@Test
	public void testIndexOfCharRefusesInvalidUnicodeEscape() throws Exception {
		assertSkipResult(fixer, TOPIC, "index_of_char_refuses_invalid_unicode_escape", "cannot rewrite: unrecognized API pattern");
	}

	/**
	 * The check reads the sibling {@code Collections.java} as the wrapper's type and so reports the
	 * JDK {@code Arrays.asList} inside it on its own; the fixer has to read the same sibling to find
	 * that rule at the reported position.
	 */
	@Test
	public void testSiblingCollectionsWrapperRewritesTheJdkArraysInside() throws Exception {
		final var resource = "preferspecificapi/siblingshadow/InputSiblingCollectionsWrapsJdkArrays.java";
		final var file = Path.of(requireNonNull(PreferSpecificApiFixerTest.class.getResource("/com/etk2000/checkstyle/inputs/" + resource)).toURI());
		final var lines = Files.readAllLines(file, StandardCharsets.UTF_8);
		final var events = BaseCheckTest.runCheck(PreferSpecificApiCheck.class, resource, "minSdk", "35");
		assertEquals(1, events.size());
		final var lineIndex = events.getFirst().getLine() - 1;
		final var column = CheckstyleFixAction.eventCharIndex(lines.get(lineIndex), events.getFirst());
		FixContext.setFilePath(file.toString());
		try {
			assertEquals(
					new FixResult(lineIndex, lineIndex, List.of("\t\treturn Collections.unmodifiableList(List.of(\"a\", \"b\"));"), Set.of("java.util.List")),
					fixer.fix(lines, lineIndex, column)
			);
		}
		finally {
			FixContext.clearFilePath();
		}
	}

	/**
	 * The sibling {@code Map.java} takes the name the rewrite's {@code import java.util.Map} would
	 * shadow, so the fixer handed the file's path leaves {@code Collections.emptyMap()} alone. Without
	 * a path there is nothing to look beside, which is what makes the path the deciding input.
	 */
	@Test
	public void testSiblingHomonymMapLeavesTheFactoryAlone() throws Exception {
		final var file = Path.of(requireNonNull(
				PreferSpecificApiFixerTest.class.getResource("/com/etk2000/checkstyle/inputs/" + TOPIC + "/siblinghomonym/cases.clean.java")
		).toURI());
		final var lines = Files.readAllLines(file, StandardCharsets.UTF_8);
		final var lineIndex = lines.indexOf("\t\treturn Collections.emptyMap();");
		final var column = lines.get(lineIndex).indexOf("emptyMap()") + "emptyMap".length();
		assertEquals(
				new FixResult(lineIndex, lineIndex, List.of("\t\treturn Map.of();"), Set.of("java.util.Map")),
				fixer.fix(lines, lineIndex, column)
		);

		FixContext.setFilePath(file.toString());
		try {
			assertEquals(new SkipResult(SkipMessages.PREFER_API_SKIP), fixer.fix(lines, lineIndex, column));
		}
		finally {
			FixContext.clearFilePath();
		}
	}

	/**
	 * The positive partner of {@link #testSiblingHomonymMapLeavesTheFactoryAlone}: a single-type
	 * import of {@code java.util.Map} beats the sibling, so the fixer handed the path still rewrites.
	 */
	@Test
	public void testSiblingHomonymMapYieldsToTheSingleTypeImport() throws Exception {
		final var file = Path.of(requireNonNull(
				PreferSpecificApiFixerTest.class.getResource("/com/etk2000/checkstyle/inputs/" + TOPIC + "/siblinghomonym/InputExplicitImportBeatsSiblingHomonym.java")
		).toURI());
		final var lines = Files.readAllLines(file, StandardCharsets.UTF_8);
		final var lineIndex = lines.indexOf("\t\treturn Collections.emptyMap();");
		final var column = lines.get(lineIndex).indexOf("emptyMap()") + "emptyMap".length();
		FixContext.setFilePath(file.toString());
		try {
			assertEquals(
					new FixResult(lineIndex, lineIndex, List.of("\t\treturn Map.of();"), Set.of("java.util.Map")),
					fixer.fix(lines, lineIndex, column)
			);
		}
		finally {
			FixContext.clearFilePath();
		}
	}

	/** Unbalanced parens: the buffer does not parse, so there is no tree to locate a rule in. */
	@Test
	public void testUnmodifiableAsListUnbalanced() throws Exception {
		assertSkipResult(fixer, TOPIC, "unmodifiable_as_list_unbalanced", "cannot rewrite: unrecognized API pattern");
	}
}