package com.etk2000.checkstyle.gradle.fix;

import static com.etk2000.checkstyle.ast.AstTestSupport.answeredFromIndex;
import static java.util.Objects.requireNonNullElse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etk2000.checkstyle.BaseCheckTest;
import com.etk2000.checkstyle.LambdaParameterTypeCheck;
import com.etk2000.checkstyle.MultilineCallFormattingCheck;
import com.etk2000.checkstyle.NoArrayTrailingCommaCheck;
import com.etk2000.checkstyle.PreferDirectBooleanReturnCheck;
import com.etk2000.checkstyle.PreferExactAssertionCheck;
import com.etk2000.checkstyle.PreferImportCheck;
import com.etk2000.checkstyle.PreferVarCheck;
import com.etk2000.checkstyle.RedundantNumericSuffixCheck;
import com.etk2000.checkstyle.ast.AstQuery;
import com.etk2000.checkstyle.gradle.fix.CheckstyleFixAction.ApplyFixesResult;
import com.etk2000.checkstyle.gradle.fix.FixerAst.AstFunction;
import com.puppycrawl.tools.checkstyle.ConfigurationLoader;
import com.puppycrawl.tools.checkstyle.DefaultConfiguration;
import com.puppycrawl.tools.checkstyle.TreeWalker;
import com.puppycrawl.tools.checkstyle.api.AuditEvent;
import com.puppycrawl.tools.checkstyle.api.CheckstyleException;
import com.puppycrawl.tools.checkstyle.api.Configuration;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.SeverityLevel;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import com.puppycrawl.tools.checkstyle.api.Violation;
import com.puppycrawl.tools.checkstyle.checks.UpperEllCheck;
import com.puppycrawl.tools.checkstyle.checks.coding.FinalLocalVariableCheck;
import com.puppycrawl.tools.checkstyle.checks.coding.OneStatementPerLineCheck;
import com.puppycrawl.tools.checkstyle.checks.imports.RedundantImportCheck;
import com.puppycrawl.tools.checkstyle.checks.imports.UnusedImportsCheck;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.xml.sax.InputSource;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Stream;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class CheckstyleFixUtilTest {
	private static final List<String> FIVE_FIELDS =
			List.of("class T {", "\tint a;", "\tint b;", "\tint c;", "\tint d;", "\tint e;", "}");
	// one check per fix, so a blame message names which fix it means
	private static final List<Class<?>> SOURCE_CLASSES =
			List.of(Object.class, Number.class, Integer.class, Long.class, Short.class);
	/**
	 * Checks that inherit a version property's setter from a resolving base, which every resolving
	 * check extends, but gate nothing on it.
	 */
	private static final Map<String, Set<String>> UNGATED_INHERITORS = Map.of(
			"javaRelease",
			Set.of(
					"PreferBulkOperationCheck",
					"PreferCollectionInterfaceCheck",
					"PreferLiteralSuffixCheck",
					"RedundantArrayCreationCheck",
					"RedundantNumericSuffixCheck"
			),
			"minSdk",
			Set.of(
					"PreferBulkOperationCheck",
					"PreferCollectionInterfaceCheck",
					"PreferLambdaCheck",
					"PreferLiteralSuffixCheck",
					"PreferVarCheck",
					"RedundantArrayCreationCheck",
					"RedundantNumericSuffixCheck"
			)
	);
	private static final SkipResult REFUSES = new SkipResult("the stub fixer refuses");
	private static final CheckstyleFixer BREAKS =
			(lines, lineIndex, column) -> new FixResult(lineIndex, lineIndex, List.of("\tint x = (;"));
	// breaks the buffer without returning its change, so no landed fix accounts for the break
	private static final CheckstyleFixer BREAKS_IN_PLACE = (lines, lineIndex, column) -> {
		lines.set(lineIndex, "\tint x = (;");
		return REFUSES;
	};
	private static final CheckstyleFixer EDITS = (lines, lineIndex, column) -> new FixResult(
			lineIndex, lineIndex, List.of(lines.get(lineIndex).replace(";", "x;"))
	);
	private static final CheckstyleFixer LOOKS =
			(lines, lineIndex, column) -> requireNonNullElse(FixerAst.withAst(lines, root -> REFUSES), REFUSES);

	/**
	 * Runs {@code fixesBottomUp} over {@code lines}, the first on the line above the closing one and
	 * each next one a line higher, each under its own {@link #SOURCE_CLASSES} check.
	 */
	@CheckReturnValue
	@Nonnull
	private static ApplyFixesResult applyBottomUp(
			@Nonnull List<String> lines,
			@Nonnull List<CheckstyleFixer> fixesBottomUp
	) {
		final var events = new ArrayList<AuditEvent>();
		final var fixers = new HashMap<String, CheckstyleFixer>();
		for (var i = 0; i < fixesBottomUp.size(); ++i) {
			events.add(createEventWithColumn(lines.size() - 1 - i, 1, SOURCE_CLASSES.get(i)));
			fixers.put(SOURCE_CLASSES.get(i).getName(), fixesBottomUp.get(i));
		}
		return CheckstyleFixAction.applyFixes(lines, events, fixers);
	}

	/**
	 * Fix sequences over {@link #FIVE_FIELDS} and the fix each must blame. Where a later fix repairs a
	 * break and another breaks it again, the bisection's pick among the breakers is pinned.
	 */
	@CheckReturnValue
	@Nonnull
	private static Stream<Arguments> blameSequences() {
		return Stream.of(
				Arguments.of("single", List.of(BREAKS), "Object fix at Test.java:6"),
				Arguments.of("first of five", List.of(BREAKS, EDITS, EDITS, EDITS, EDITS), "Object fix at Test.java:6"),
				Arguments.of(
						"middle of five", List.of(EDITS, EDITS, BREAKS, EDITS, EDITS), "Integer fix at Test.java:4"
				),
				Arguments.of("last of five", List.of(EDITS, EDITS, EDITS, EDITS, BREAKS), "Short fix at Test.java:2"),
				Arguments.of("second of four", List.of(EDITS, BREAKS, EDITS, EDITS), "Number fix at Test.java:5"),
				Arguments.of("third of four", List.of(EDITS, EDITS, BREAKS, EDITS), "Integer fix at Test.java:4"),
				Arguments.of(
						"repaired, broken again two later",
						List.of(BREAKS, EDITS, restores(5), EDITS, BREAKS),
						"Object fix at Test.java:6"
				),
				Arguments.of(
						"alternating breaks and repairs",
						List.of(BREAKS, restores(5), BREAKS, restores(3), BREAKS),
						"Integer fix at Test.java:4"
				),
				Arguments.of(
						"repaired early, broken late",
						List.of(BREAKS, restores(5), EDITS, EDITS, BREAKS),
						"Short fix at Test.java:2"
				)
		);
	}

	@Nonnull
	private static AuditEvent createEvent(
			int line,
			@Nonnull SeverityLevel severity,
			@Nullable String moduleId,
			@Nonnull Class<?> sourceClass
	) {
		final var violation = new Violation(
				line, 0, "", "", null, severity, moduleId, sourceClass, "test"
		);
		return new AuditEvent(new Object(), "Test.java", violation);
	}

	@CheckReturnValue
	@Nonnull
	private static AuditEvent createEventWithColumn(int line, int column, @Nonnull Class<?> sourceClass) {
		final var violation = new Violation(
				line, column, "", "", null, SeverityLevel.ERROR, null, sourceClass, "test"
		);
		return new AuditEvent(new Object(), "Test.java", violation);
	}

	/** Contents and the terminator a rewrite of each writes its lines with. */
	@CheckReturnValue
	@Nonnull
	private static Stream<Arguments> dominantLineSeparators() {
		return Stream.of(
				Arguments.of("all LF", "a\nb\nc", "\n"),
				Arguments.of("all CRLF", "a\r\nb\r\nc", "\r\n"),
				Arguments.of("all CR", "a\rb\rc", "\r"),
				Arguments.of("CRLF ahead of one LF", "a\r\nb\r\nc\nd", "\r\n"),
				Arguments.of("LF ahead of one CRLF", "a\nb\nc\r\nd", "\n"),
				Arguments.of("CR ahead of one CRLF", "a\rb\rc\r\nd", "\r"),
				Arguments.of("LF tied with CRLF", "a\nb\r\nc", "\n"),
				Arguments.of("LF tied with CR", "a\nb\rc", "\n"),
				Arguments.of("CRLF tied with CR", "a\r\nb\rc", "\r\n"),
				Arguments.of("one CRLF ending the file", "a\r\n", "\r\n"),
				Arguments.of("LF then CR is two terminators", "a\n\rb", "\n"),
				Arguments.of("no terminator", "a", "\n"),
				Arguments.of("empty", "", "\n")
		);
	}

	/** First fixes over {@link #FIVE_FIELDS}' last line that change the line count or touch only imports. */
	@CheckReturnValue
	@Nonnull
	private static Stream<Arguments> lineCountChanges() {
		return Stream.of(
				Arguments.of("merge into the line above", new FixResult(4, 5, List.of("\tint d, e;"))),
				Arguments.of("import only", new FixResult(5, 5, List.of("\tint e;"), Set.of("java.util.List"))),
				Arguments.of("insert above", new FixResult(5, 4, List.of("\tint f;"))),
				Arguments.of("pure delete", new FixResult(5, 5, List.of())),
				Arguments.of("span from two lines above", new FixResult(3, 5, List.of("\tint c, d, e;")))
		);
	}

	@CheckReturnValue
	@Nonnull
	private static Map<String, String> maxLineLengthsByModule(
			@Nonnull Configuration config
	) throws CheckstyleException {
		return valuesByModule(config, LineLength.MAX_LINE_LENGTH_PROPERTY);
	}

	/** The name of every module under {@code config}, at any depth. */
	@CheckReturnValue
	@Nonnull
	private static Set<String> moduleNames(@Nonnull Configuration config) {
		final var names = new HashSet<String>();
		for (var child : config.getChildren()) {
			names.add(child.getName());
			names.addAll(moduleNames(child));
		}
		return names;
	}

	@CheckReturnValue
	@Nonnull
	private static Map<String, String> regexpMessagesById(@Nonnull Configuration config) throws CheckstyleException {
		final var messages = new HashMap<String, String>();
		for (var child : config.getChildren()) {
			if (child.getName().startsWith("Regexp"))
				messages.put(child.getProperty("id"), child.getProperty("message"));
		}
		return messages;
	}

	/** A fix putting back line {@code index} of {@link #FIVE_FIELDS}, whichever event it answers. */
	@CheckReturnValue
	@Nonnull
	private static CheckstyleFixer restores(int index) {
		return (lines, lineIndex, column) -> new FixResult(index, index, List.of(FIVE_FIELDS.get(index)));
	}

	/**
	 * Fixes for an event on line 5 of {@code a..e} that end above the line over it and change the
	 * line count, and the later event's line, which the change shifts.
	 */
	@CheckReturnValue
	@Nonnull
	private static Stream<Arguments> shiftingFixes() {
		return Stream.of(
				Arguments.of("grow", new FixResult(0, 0, List.of("top", "extra")), 3),
				Arguments.of("shrink", new FixResult(0, 0, List.of()), 3),
				Arguments.of("pure insert", new FixResult(1, 0, List.of("new")), 2),
				Arguments.of("merge", new FixResult(0, 1, List.of("ab")), 4)
		);
	}

	/** The shipped {@code checkstyle.xml}, with {@code maxLineLength} set to the given value or left to its default. */
	@CheckReturnValue
	@Nonnull
	private static Configuration shippedConfig(@Nullable String maxLineLength) throws CheckstyleException {
		final var shippedUrl = CheckstyleFixAction.class.getResource("/com/etk2000/checkstyle/checkstyle.xml");
		assertNotNull(shippedUrl);
		return ConfigurationLoader.loadConfiguration(
				new InputSource(shippedUrl.toExternalForm()),
				name -> LineLength.MAX_LINE_LENGTH_PROPERTY.equals(name) ? maxLineLength : "",
				ConfigurationLoader.IgnoredModulesOptions.EXECUTE
		);
	}

	/**
	 * Another check's event and what its fixer returns, a statement split's event, and whether the
	 * split still runs in the pass, over a four-line buffer.
	 */
	@CheckReturnValue
	@Nonnull
	private static Stream<Arguments> statementSplitOrders() {
		return Stream.of(
				Arguments.of("same line, split ahead", 2, 2, REFUSES, 2, 6, true),
				Arguments.of("same line, split behind", 2, 6, REFUSES, 2, 2, true),
				Arguments.of("line above rewritten in place", 1, 0, new FixResult(0, 0, List.of("A")), 3, 0, true),
				Arguments.of("line above grows", 1, 0, new FixResult(0, 0, List.of("A", "A2")), 3, 0, false),
				Arguments.of("own line rewritten in place", 2, 2, new FixResult(1, 1, List.of("B")), 2, 6, false),
				Arguments.of("line below grows", 4, 0, new FixResult(3, 3, List.of("D", "D2")), 2, 0, true)
		);
	}

	/** {@code property}'s value on each module under {@code config} that sets it, at any depth. */
	@CheckReturnValue
	@Nonnull
	private static Map<String, String> valuesByModule(
			@Nonnull Configuration config, @Nonnull String property
	) throws CheckstyleException {
		final var found = new HashMap<String, String>();
		for (var child : config.getChildren()) {
			if (List.of(child.getPropertyNames()).contains(property))
				found.put(child.getName(), child.getProperty(property));
			found.putAll(valuesByModule(child, property));
		}
		return found;
	}

	@Test
	public void computeHintClampsStaleTotalUpToFixable() {
		assertEquals(
				"Run ./gradlew checkstyleFix to auto-fix all 5 violations.",
				CheckstyleFixAction.computeHint(5, 3, "checkstyleFix")
		);
	}

	@Test
	public void computeHintEqualTotalNoClamp() {
		assertEquals(
				"Run ./gradlew checkstyleFix to auto-fix all 4 violations.",
				CheckstyleFixAction.computeHint(4, 4, "checkstyleFix")
		);
	}

	@Test
	public void computeHintLargerTotalNoClamp() {
		assertEquals(
				"Run ./gradlew checkstyleFix to auto-fix 2 of 7 violations.",
				CheckstyleFixAction.computeHint(2, 7, "checkstyleFix")
		);
	}

	@Test
	public void computeHintNegativeDryRunTotalClamps() {
		assertEquals(
				"Run ./gradlew checkstyleFix to auto-fix all 3 violations.",
				CheckstyleFixAction.computeHint(3, -1, "checkstyleFix")
		);
	}

	@Test
	public void computeHintNegativeFixableReturnsNull() {
		assertNull(CheckstyleFixAction.computeHint(-1, 5, "checkstyleFix"));
	}

	@Test
	public void computeHintSingleFixable() {
		assertEquals(
				"Run ./gradlew checkstyleFix to auto-fix all 1 violations.",
				CheckstyleFixAction.computeHint(1, 0, "checkstyleFix")
		);
	}

	@Test
	public void computeHintZeroFixableReturnsNull() {
		assertNull(CheckstyleFixAction.computeHint(0, 5, "checkstyleFix"));
	}

	@MethodSource("dominantLineSeparators")
	@ParameterizedTest
	public void dominantLineSeparator(@Nonnull String name, @Nonnull String content, @Nonnull String expected) {
		assertEquals(expected, CheckstyleFixAction.dominantLineSeparator(content));
	}

	@Test
	public void formatHintMessageAllFixable() {
		assertEquals(
				"Run ./gradlew checkstyleFix to auto-fix all 5 violations.",
				CheckstyleFixAction.formatHintMessage(5, 5, "checkstyleFix")
		);
	}

	@Test
	public void formatHintMessageNegativeFixable() {
		assertNull(CheckstyleFixAction.formatHintMessage(-1, 5, "checkstyleFix"));
	}

	@Test
	public void formatHintMessagePartiallyFixable() {
		assertEquals(
				"Run ./gradlew checkstyleFixAll to auto-fix 3 of 10 violations.",
				CheckstyleFixAction.formatHintMessage(3, 10, "checkstyleFixAll")
		);
	}

	@Test
	public void formatHintMessageSingleFixable() {
		assertEquals(
				"Run ./gradlew checkstyleFix to auto-fix all 1 violations.",
				CheckstyleFixAction.formatHintMessage(1, 1, "checkstyleFix")
		);
	}

	@Test
	public void formatHintMessageZeroFixable() {
		assertNull(CheckstyleFixAction.formatHintMessage(0, 5, "checkstyleFix"));
	}

	@Test
	public void formatHintMessageZeroTotal() {
		assertNull(CheckstyleFixAction.formatHintMessage(0, 0, "checkstyleFix"));
	}

	@Test
	public void splitPreservingTrailingNewlineBom() {
		assertEquals(List.of("\uFEFFcode", ""), CheckstyleFixAction.splitPreservingTrailingNewline("\uFEFFcode\n"));
	}

	@Test
	public void splitPreservingTrailingNewlineCrlf() {
		assertEquals(List.of("code", ""), CheckstyleFixAction.splitPreservingTrailingNewline("code\r\n"));
	}

	@Test
	public void splitPreservingTrailingNewlineDouble() {
		final var content = "code\n\n";
		final var lines = CheckstyleFixAction.splitPreservingTrailingNewline(content);
		assertEquals(List.of("code", "", ""), lines);
		assertEquals(content, String.join("\n", lines));
	}

	@Test
	public void splitPreservingTrailingNewlineEmpty() {
		assertEquals(List.of(), CheckstyleFixAction.splitPreservingTrailingNewline(""));
	}

	@Test
	public void splitPreservingTrailingNewlineLoneCr() {
		assertEquals(List.of("code", ""), CheckstyleFixAction.splitPreservingTrailingNewline("code\r"));
	}

	@Test
	public void splitPreservingTrailingNewlineMultiLineNoTrailing() {
		final var content = "a\nb\nc";
		final var lines = CheckstyleFixAction.splitPreservingTrailingNewline(content);
		assertEquals(List.of("a", "b", "c"), lines);
		assertEquals(content, String.join("\n", lines));
	}

	@Test
	public void splitPreservingTrailingNewlineMultiLineTrailing() {
		final var content = "a\nb\nc\n";
		final var lines = CheckstyleFixAction.splitPreservingTrailingNewline(content);
		assertEquals(List.of("a", "b", "c", ""), lines);
		assertEquals(content, String.join("\n", lines));
	}

	@Test
	public void splitPreservingTrailingNewlineNoTrailing() {
		final var content = "code";
		final var lines = CheckstyleFixAction.splitPreservingTrailingNewline(content);
		assertEquals(List.of("code"), lines);
		assertEquals(content, String.join("\n", lines));
	}

	@Test
	public void splitPreservingTrailingNewlineOnlyNewline() {
		final var content = "\n";
		final var lines = CheckstyleFixAction.splitPreservingTrailingNewline(content);
		assertEquals(List.of("", ""), lines);
		assertEquals(content, String.join("\n", lines));
	}

	@Test
	public void splitPreservingTrailingNewlineSingle() {
		final var content = "code\n";
		final var lines = CheckstyleFixAction.splitPreservingTrailingNewline(content);
		assertEquals(List.of("code", ""), lines);
		assertEquals(content, String.join("\n", lines));
	}

	@Test
	public void splitPreservingTrailingNewlineTriple() {
		final var content = "code\n\n\n";
		final var lines = CheckstyleFixAction.splitPreservingTrailingNewline(content);
		assertEquals(List.of("code", "", "", ""), lines);
		assertEquals(content, String.join("\n", lines));
	}

	@Test
	public void testApplyFixesBoundsCheckAllowsStartLineEqualToSize() {
		final var event = createEventWithColumn(1, 0, Object.class);
		final var lines = new ArrayList<>(List.of("a"));
		final CheckstyleFixer appendFixer = (l, i, c) -> new FixResult(1, 0, List.of("appended"));
		final var result = CheckstyleFixAction.applyFixes(
				lines,
				new ArrayList<>(List.of(event)),
				Map.of("java.lang.Object", appendFixer),
				Map.of()
		);
		assertEquals(1, result.fixCount());
		assertEquals(List.of("a", "appended"), lines);
		assertFalse(result.skippedReasons().getOrDefault("Object", List.of()).contains(SkipMessages.FIX_BOUNDS));
	}

	@Test
	public void testApplyFixesBoundsCheckRejectsEndLineBeyondSize() {
		final var event = createEventWithColumn(1, 0, Object.class);
		final var lines = new ArrayList<>(List.of("a"));
		final CheckstyleFixer outOfBoundsFixer = (l, i, c) -> new FixResult(0, 100, List.of("x"));
		final var result = CheckstyleFixAction.applyFixes(
				lines,
				new ArrayList<>(List.of(event)),
				Map.of("java.lang.Object", outOfBoundsFixer),
				Map.of()
		);
		assertEquals(0, result.fixCount());
		assertTrue(result.skippedReasons().getOrDefault("Object", List.of()).contains(SkipMessages.FIX_BOUNDS));
	}

	@Test
	public void testApplyFixesBoundsCheckRejectsEventLineBeyondSize() {
		final var event = createEventWithColumn(5, 0, Object.class);
		final var lines = new ArrayList<>(List.of("a"));
		final CheckstyleFixer neverInvokedFixer = (l, i, c) -> {
			throw new AssertionError("fixer must not be invoked for an out-of-range line index");
		};
		final var result = CheckstyleFixAction.applyFixes(
				lines,
				new ArrayList<>(List.of(event)),
				Map.of("java.lang.Object", neverInvokedFixer),
				Map.of()
		);
		assertEquals(0, result.fixCount());
		assertTrue(result.skippedReasons().getOrDefault("Object", List.of()).contains(SkipMessages.FIX_BOUNDS));
	}

	@Test
	public void testApplyFixesBoundsCheckRejectsNegativeEventLine() {
		final var deletingEvent = createEventWithColumn(4, 0, Object.class);
		final var negativeEvent = createEventWithColumn(0, 0, String.class);
		final var lines = new ArrayList<>(List.of("a", "b", "c", "d"));
		final CheckstyleFixer deletingFixer = (l, i, c) -> new FixResult(1, 2, List.of());
		final CheckstyleFixer neverInvokedFixer = (l, i, c) -> {
			throw new AssertionError("fixer must not be invoked for a negative line index");
		};
		final var result = CheckstyleFixAction.applyFixes(
				lines,
				new ArrayList<>(List.of(deletingEvent, negativeEvent)),
				Map.of("java.lang.Object", deletingFixer, "java.lang.String", neverInvokedFixer),
				Map.of()
		);
		assertEquals(1, result.fixCount());
		assertTrue(result.skippedReasons().getOrDefault("String", List.of()).contains(SkipMessages.FIX_BOUNDS));
		assertEquals(List.of("a", "d"), lines);
	}

	@Test
	public void testApplyFixesBoundsCheckRejectsNegativeStartLine() {
		final var event = createEventWithColumn(1, 0, Object.class);
		final var lines = new ArrayList<>(List.of("a"));
		final CheckstyleFixer outOfBoundsFixer = (l, i, c) -> new FixResult(-1, -1, List.of("x"));
		final var result = CheckstyleFixAction.applyFixes(
				lines,
				new ArrayList<>(List.of(event)),
				Map.of("java.lang.Object", outOfBoundsFixer),
				Map.of()
		);
		assertEquals(0, result.fixCount());
		assertTrue(result.skippedReasons().getOrDefault("Object", List.of()).contains(SkipMessages.FIX_BOUNDS));
	}

	@Test
	public void testApplyFixesBoundsCheckRejectsStartLineBeyondSize() {
		final var event = createEventWithColumn(1, 0, Object.class);
		final var lines = new ArrayList<>(List.of("a"));
		final CheckstyleFixer outOfBoundsFixer = (l, i, c) -> new FixResult(2, 0, List.of("x"));
		final var result = CheckstyleFixAction.applyFixes(
				lines,
				new ArrayList<>(List.of(event)),
				Map.of("java.lang.Object", outOfBoundsFixer),
				Map.of()
		);
		assertEquals(0, result.fixCount());
		assertTrue(result.skippedReasons().getOrDefault("Object", List.of()).contains(SkipMessages.FIX_BOUNDS));
	}

	@Test
	public void testApplyFixesClearsFilePathEvenWhenFixerThrows() {
		FixContext.clearFilePath();
		final var event = createEvent(1, SeverityLevel.ERROR, null, Object.class);
		final var lines = new ArrayList<>(List.of("content"));
		final CheckstyleFixer throwingFixer = (l, i, c) -> {
			throw new RuntimeException("boom");
		};
		try {
			CheckstyleFixAction.applyFixes(
					lines, new ArrayList<>(List.of(event)), Map.of("java.lang.Object", throwingFixer), Map.of()
			);
		}
		catch (RuntimeException ignored) {
		}
		assertNull(FixContext.getFilePath());
	}

	@ParameterizedTest
	@ValueSource(booleans = {false, true})
	public void testApplyFixesClearsThePositionIndexRegistration(boolean breaks) {
		final var parsed = new AtomicReference<DetailAST>();
		final CheckstyleFixer captures = (lines, lineIndex, column) -> {
			parsed.set(FixerAst.parseOrNull(lines));
			return REFUSES;
		};
		final var lines = new ArrayList<>(FIVE_FIELDS);
		if (breaks)
			assertThrows(FixBrokeParseError.class, () -> applyBottomUp(lines, List.of(captures, BREAKS)));
		else
			assertEquals(0, applyBottomUp(lines, List.of(captures)).fixCount());
		final var root = parsed.get();
		assertNotNull(root);
		final var field = AstQuery.collectMatching(
				root, node -> node.getType() == TokenTypes.IDENT && "e".equals(node.getText())
		).getFirst();
		assertFalse(answeredFromIndex(root, field));
	}

	/**
	 * A classifier that throws is an error reported per violation, not a refusal the pipeline cannot
	 * tell from "nothing at that position", and the file still gets its other fixes.
	 */
	@Test
	public void testApplyFixesContinuesAfterAClassifierThrows() {
		final var throwingEvent = createEventWithColumn(2, 0, Object.class);
		final var fixableEvent = createEventWithColumn(1, 0, String.class);
		final var lines = new ArrayList<>(List.of("class T {", "}"));
		final AstFunction<FixAttempt> rejects = root -> {
			throw new CheckstyleException("classifier rejected the tree");
		};
		final CheckstyleFixer classifierFixer = (l, i, c) -> FixerAst.withAst(l, rejects);
		final CheckstyleFixer replacingFixer = (l, i, c) -> new FixResult(0, 0, List.of("class U {"));
		final var result = CheckstyleFixAction.applyFixes(
				lines,
				new ArrayList<>(List.of(throwingEvent, fixableEvent)),
				Map.of("java.lang.Object", classifierFixer, "java.lang.String", replacingFixer),
				Map.of()
		);
		assertEquals(1, result.fixCount());
		assertEquals(List.of("class U {", "}"), lines);
		assertEquals(List.of(SkipMessages.FIX_ERROR), result.skippedReasons().get("Object"));
	}

	@Test
	public void testApplyFixesContinuesAfterFixerThrows() {
		final var throwingEvent = createEventWithColumn(2, 0, Object.class);
		final var fixableEvent = createEventWithColumn(1, 0, String.class);
		final var lines = new ArrayList<>(List.of("a", "b"));
		final CheckstyleFixer throwingFixer = (l, i, c) -> {
			throw new IllegalStateException("boom");
		};
		final CheckstyleFixer replacingFixer = (l, i, c) -> new FixResult(0, 0, List.of("fixed"));
		final var result = CheckstyleFixAction.applyFixes(
				lines,
				new ArrayList<>(List.of(throwingEvent, fixableEvent)),
				Map.of("java.lang.Object", throwingFixer, "java.lang.String", replacingFixer),
				Map.of()
		);
		assertEquals(1, result.fixCount());
		assertEquals(List.of("fixed", "b"), lines);
		assertTrue(result.skippedReasons().getOrDefault("Object", List.of()).contains(SkipMessages.FIX_ERROR));
	}

	@Test
	public void testApplyFixesContinuesAfterFixerThrowsError() {
		final var throwingEvent = createEventWithColumn(2, 0, Object.class);
		final var fixableEvent = createEventWithColumn(1, 0, String.class);
		final var lines = new ArrayList<>(List.of("a", "b"));
		final CheckstyleFixer throwingFixer = (l, i, c) -> {
			throw new StackOverflowError();
		};
		final CheckstyleFixer replacingFixer = (l, i, c) -> new FixResult(0, 0, List.of("fixed"));
		final var result = CheckstyleFixAction.applyFixes(
				lines,
				new ArrayList<>(List.of(throwingEvent, fixableEvent)),
				Map.of("java.lang.Object", throwingFixer, "java.lang.String", replacingFixer),
				Map.of()
		);
		assertEquals(1, result.fixCount());
		assertEquals(List.of("fixed", "b"), lines);
		assertTrue(result.skippedReasons().getOrDefault("Object", List.of()).contains(SkipMessages.FIX_ERROR));
	}

	@Test
	public void testApplyFixesEmptyViolationsLeavesFilePathUnchanged() {
		FixContext.clearFilePath();
		final var lines = new ArrayList<>(List.of("content"));
		CheckstyleFixAction.applyFixes(lines, new ArrayList<>(), Map.of(), Map.of());
		assertNull(FixContext.getFilePath());
	}

	@Test
	public void testApplyFixesFilePathStaysSetAcrossMultipleViolations() {
		FixContext.clearFilePath();
		final var event1 = createEvent(1, SeverityLevel.ERROR, null, Object.class);
		final var event2 = createEvent(2, SeverityLevel.ERROR, null, Object.class);
		final var lines = new ArrayList<>(List.of("a", "b"));
		final var seen = new ArrayList<String>();
		final CheckstyleFixer recordingFixer = (l, i, c) -> {
			seen.add(FixContext.getFilePath());
			return REFUSES;
		};
		CheckstyleFixAction.applyFixes(
				lines, new ArrayList<>(List.of(event1, event2)), Map.of("java.lang.Object", recordingFixer), Map.of()
		);
		assertEquals(List.of("Test.java", "Test.java"), seen);
		assertNull(FixContext.getFilePath());
	}

	@Test
	public void testApplyFixesLeavesFilePathUnsetWhenFirstFileNameIsNull() {
		FixContext.clearFilePath();
		final var violation = new Violation(
				1, 0, "", "", null, SeverityLevel.ERROR, null, Object.class, "test"
		);
		final var event = new AuditEvent(new Object(), null, violation);
		final var lines = new ArrayList<>(List.of("content"));
		final String[] recorded = {"sentinel"};
		final CheckstyleFixer recordingFixer = (l, i, c) -> {
			recorded[0] = FixContext.getFilePath();
			return REFUSES;
		};
		CheckstyleFixAction.applyFixes(
				lines, new ArrayList<>(List.of(event)), Map.of("java.lang.Object", recordingFixer), Map.of()
		);
		assertNull(recorded[0]);
		assertNull(FixContext.getFilePath());
	}

	@Test
	public void testApplyFixesNoChangeDeletingNothingIsNotAFix() {
		final var event = createEventWithColumn(1, 0, Object.class);
		final var lines = new ArrayList<>(List.of("a"));
		final CheckstyleFixer emptyInsertFixer = (l, i, c) -> new FixResult(1, 0, List.of());
		final var result = CheckstyleFixAction.applyFixes(
				lines, new ArrayList<>(List.of(event)), Map.of("java.lang.Object", emptyInsertFixer), Map.of()
		);
		assertEquals(0, result.fixCount());
		assertEquals(List.of("a"), lines);
		assertTrue(result.skippedReasons().getOrDefault("Object", List.of()).contains(SkipMessages.FIX_NO_CHANGE));
	}

	@Test
	public void testApplyFixesNoChangeIsNotCountedAsAFix() {
		final var event = createEventWithColumn(1, 0, Object.class);
		final var lines = new ArrayList<>(List.of("a", "b"));
		final CheckstyleFixer echoFixer = (l, i, c) -> new FixResult(0, 1, List.of("a", "b"));
		final var result = CheckstyleFixAction.applyFixes(
				lines, new ArrayList<>(List.of(event)), Map.of("java.lang.Object", echoFixer), Map.of()
		);
		assertEquals(0, result.fixCount());
		assertEquals(List.of("a", "b"), lines);
		assertTrue(result.skippedReasons().getOrDefault("Object", List.of()).contains(SkipMessages.FIX_NO_CHANGE));
	}

	@Test
	public void testApplyFixesOneCharacterChangeIsCountedAsAFix() {
		final var event = createEventWithColumn(1, 0, Object.class);
		final var lines = new ArrayList<>(List.of("a", "b"));
		final CheckstyleFixer nudgeFixer = (l, i, c) -> new FixResult(0, 1, List.of("a", "c"));
		final var result = CheckstyleFixAction.applyFixes(
				lines, new ArrayList<>(List.of(event)), Map.of("java.lang.Object", nudgeFixer), Map.of()
		);
		assertEquals(1, result.fixCount());
		assertEquals(List.of("a", "c"), lines);
	}

	/**
	 * Driven through {@code applyFixes} rather than through the slice harness on purpose: the
	 * harness populates the reported positions from its own {@code reportedPositionsOf}, so only
	 * this layer exercises the pre-pass that production builds. Inserting {@code final} here would
	 * leave a file that parses and does not compile, which no parse gate in the pipeline catches.
	 */
	@Test
	public void testApplyFixesRefusesAPartlyReportedDeclaratorRun() throws Exception {
		final var expected = List.of(
				"class T",
				"{",
				"\tvoid m()",
				"\t{",
				"\t\tRunnable s, other = () -> {};",
				"\t\ts = () -> {};",
				"\t\ts = () -> {};",
				"\t\ts.run();",
				"\t\tother.run();",
				"\t}",
				"}"
		);
		final var source = String.join("\n", expected);
		final var lines = new ArrayList<>(expected);
		final var result = CheckstyleFixAction.applyFixes(
				lines,
				new ArrayList<>(BaseCheckTest.runCheckInline(FinalLocalVariableCheck.class, source)),
				Map.of(FinalLocalVariableCheck.class.getName(), new FinalLocalVariableFixer()),
				Map.of()
		);
		assertEquals(0, result.fixCount());
		assertEquals(expected, lines);
		assertTrue(
				result.skippedReasons()
						.getOrDefault("FinalLocalVariableCheck", List.of())
						.contains(SkipMessages.FINAL_LOCAL_MULTI_VAR)
		);
	}

	@Test
	public void testApplyFixesReportsPositionBoundsForAnEventOnAnEmptyLine() {
		final var event = createEventWithColumn(1, 5, Object.class);
		final var lines = new ArrayList<>(List.of(""));
		final var result = CheckstyleFixAction.applyFixes(
				lines,
				new ArrayList<>(List.of(event)),
				Map.of("java.lang.Object", new UpperEllFixer()),
				Map.of()
		);
		assertEquals(0, result.fixCount());
		assertTrue(
				result.skippedReasons().getOrDefault("Object", List.of()).contains(SkipMessages.FIX_POSITION_BOUNDS)
		);
	}

	@Test
	public void testApplyFixesSetsEachEventsViolationDuringItsFixerCall() {
		final var seen = new ArrayList<String>();
		CheckstyleFixAction.applyFixes(
				new ArrayList<>(List.of("a", "b")),
				new ArrayList<>(List.of(
						new AuditEvent(
								new Object(),
								"Test.java",
								new Violation(
										1, 0, "", "", new Object[0], SeverityLevel.ERROR, null, Object.class, "first"
								)
						),
						new AuditEvent(
								new Object(),
								"Test.java",
								new Violation(
										2, 0, "", "", new Object[0], SeverityLevel.ERROR, null, Object.class, "second"
								)
						)
				)),
				Map.of(
						"java.lang.Object",
						(l, i, c) -> {
							seen.add(FixContext.getViolationMessage());
							return REFUSES;
						}
				),
				Map.of()
		);
		assertEquals(List.of("second", "first"), seen);
		assertNull(FixContext.getViolationMessage());
	}

	@Test
	public void testApplyFixesSetsFilePathDuringFixerCallAndClearsAfter() {
		FixContext.clearFilePath();
		final var event = createEvent(1, SeverityLevel.ERROR, null, Object.class);
		final var lines = new ArrayList<>(List.of("content"));
		final String[] recorded = {null};
		final CheckstyleFixer recordingFixer = (l, i, c) -> {
			recorded[0] = FixContext.getFilePath();
			return REFUSES;
		};
		CheckstyleFixAction.applyFixes(
				lines, new ArrayList<>(List.of(event)), Map.of("java.lang.Object", recordingFixer), Map.of()
		);
		assertEquals("Test.java", recorded[0]);
		assertNull(FixContext.getFilePath());
	}

	@Test
	public void testApplyFixesSetsTheBufferVersionPerCallAndClearsIt() {
		final var versions = new ArrayList<Integer>();
		CheckstyleFixAction.applyFixes(
				new ArrayList<>(List.of("a", "b")),
				new ArrayList<>(List.of(
						createEvent(1, SeverityLevel.ERROR, null, Object.class),
						createEvent(2, SeverityLevel.ERROR, null, Object.class)
				)),
				Map.of(
						"java.lang.Object",
						(l, i, c) -> {
							versions.add(FixContext.getBufferVersion());
							return new FixResult(i, i, List.of("x"));
						}
				),
				Map.of()
		);
		assertEquals(List.of(0, 1), versions);
		assertNull(FixContext.getBufferVersion());
	}

	@Test
	public void testApplyFixesUnchangedLinesWithAnImportIsStillAFix() {
		final var event = createEventWithColumn(1, 0, Object.class);
		final var lines = new ArrayList<>(List.of("a"));
		final CheckstyleFixer importOnlyFixer =
				(l, i, c) -> new FixResult(0, 0, List.of("a"), Set.of("java.util.List"));
		final var result = CheckstyleFixAction.applyFixes(
				lines, new ArrayList<>(List.of(event)), Map.of("java.lang.Object", importOnlyFixer), Map.of()
		);
		assertEquals(1, result.fixCount());
		assertFalse(result.skippedReasons().getOrDefault("Object", List.of()).contains(SkipMessages.FIX_NO_CHANGE));
	}

	@Test
	public void testBrokenParseBlameNamesTheCulpritsOwnParseError() {
		final var lines = new ArrayList<>(FIVE_FIELDS);
		final var error = assertThrows(
				FixBrokeParseError.class, () -> applyBottomUp(lines, List.of(BREAKS, EDITS, restores(5), EDITS, BREAKS))
		);
		assertEquals(
				"Object fix at Test.java:6 left the file unparseable: 6:10: no viable alternative at input '(;'",
				error.getMessage()
		);
	}

	@MethodSource("blameSequences")
	@ParameterizedTest
	public void testBrokenParseBlamesABreakingFix(
			@Nonnull String name,
			@Nonnull List<CheckstyleFixer> fixesBottomUp,
			@Nonnull String culprit
	) {
		final var lines = new ArrayList<>(FIVE_FIELDS);
		final var error = assertThrows(FixBrokeParseError.class, () -> applyBottomUp(lines, fixesBottomUp));
		assertTrue(error.getMessage().startsWith(culprit + " left the file unparseable: "), error.getMessage());
	}

	@Test
	public void testBrokenParseBlamesAModuleIdFixByItsId() {
		final var lines = new ArrayList<>(FIVE_FIELDS);
		final var events = new ArrayList<>(List.of(createEvent(6, SeverityLevel.ERROR, "SomeModule", Object.class)));
		final var error = assertThrows(
				FixBrokeParseError.class,
				() -> CheckstyleFixAction.applyFixes(lines, events, Map.of(), Map.of("SomeModule", BREAKS))
		);
		assertEquals(
				"SomeModule fix at Test.java:6 left the file unparseable: 6:10: no viable alternative at input '(;'",
				error.getMessage()
		);
	}

	@MethodSource("lineCountChanges")
	@ParameterizedTest
	public void testBrokenParseBlamesTheFixAfterLineCountChanges(@Nonnull String name, @Nonnull FixResult first) {
		final var lines = new ArrayList<>(FIVE_FIELDS);
		final var events = new ArrayList<>(List.of(
				createEventWithColumn(6, 1, Object.class), createEventWithColumn(3, 1, Number.class)
		));
		final CheckstyleFixer firstFix = (buffer, lineIndex, column) -> first;
		final var error = assertThrows(
				FixBrokeParseError.class,
				() -> CheckstyleFixAction.applyFixes(
						lines, events, Map.of(Object.class.getName(), firstFix, Number.class.getName(), BREAKS)
				)
		);
		assertTrue(
				error.getMessage().startsWith("Number fix at Test.java:3 left the file unparseable: "),
				error.getMessage()
		);
	}

	@Test
	public void testBrokenParseBlamesTheFixOverItsImports() {
		final var lines = new ArrayList<>(List.of("package p;", "", "class C {", "\tint a;", "}"));
		final CheckstyleFixer breaksWithImport = (buffer, lineIndex, column) -> new FixResult(
				lineIndex, lineIndex, List.of("\tint x = (;"), Set.of("java.util.List")
		);
		final var error = assertThrows(FixBrokeParseError.class, () -> applyBottomUp(lines, List.of(breaksWithImport)));
		assertTrue(
				error.getMessage().startsWith("Object fix at Test.java:4 left the file unparseable: "),
				error.getMessage()
		);
	}

	@Test
	public void testBrokenParseBlamesTheImportInsertion() {
		final var lines = new ArrayList<>(List.of("package p;", "", "class C {", "\tint a;", "}"));
		final CheckstyleFixer editsWithImport = (buffer, lineIndex, column) -> new FixResult(
				lineIndex, lineIndex, List.of("\tint ax;"), Set.of("a.B c")
		);
		final var error = assertThrows(FixBrokeParseError.class, () -> applyBottomUp(lines, List.of(editsWithImport)));
		assertEquals(
				"Inserting imports [a.B c] into Test.java left it unparseable: 3:11: mismatched input 'c' expecting ';'",
				error.getMessage()
		);
	}

	@Test
	public void testBrokenParseByAFixerItselfPropagatesUnblamed() {
		final var thrown = new FixBrokeParseError("thrown by the fixer");
		final CheckstyleFixer throwing = (lines, lineIndex, column) -> {
			throw thrown;
		};
		final var lines = new ArrayList<>(FIVE_FIELDS);
		assertSame(thrown, assertThrows(FixBrokeParseError.class, () -> applyBottomUp(lines, List.of(throwing))));
	}

	@Test
	public void testBrokenParseClearsTheContext() {
		final var lines = new ArrayList<>(FIVE_FIELDS);
		assertThrows(FixBrokeParseError.class, () -> applyBottomUp(lines, List.of(BREAKS, LOOKS)));
		assertNull(FixContext.getBufferVersion());
		assertNull(FixContext.getFilePath());
		assertNull(FixContext.liveSourceOf(lines));
		assertNotNull(FixerAst.parseOrNull(FIVE_FIELDS));
	}

	@Test
	public void testBrokenParseImportInsertionAfterAPackageLineCommentPasses() {
		final var lines = new ArrayList<>(List.of("package p; /* note", "*/ class C {", "\tint a;", "}"));
		final CheckstyleFixer editsWithImport = (buffer, lineIndex, column) -> new FixResult(
				lineIndex, lineIndex, List.of("\tint ax;"), Set.of("java.util.List")
		);
		final var result = applyBottomUp(lines, List.of(editsWithImport));
		assertEquals(1, result.fixCount());
		assertTrue(result.needsAnotherPass());
		assertEquals(
				List.of("package p;", "", "import java.util.List;", "", "/* note", "*/ class C {", "\tint ax;", "}"),
				lines
		);
	}

	@Test
	public void testBrokenParseImportInsertionThatParsesPasses() {
		final var lines = new ArrayList<>(List.of("package p;", "", "class C {", "\tint a;", "}"));
		final CheckstyleFixer editsWithImport = (buffer, lineIndex, column) -> new FixResult(
				lineIndex, lineIndex, List.of("\tint ax;"), Set.of("java.util.List")
		);
		assertEquals(1, applyBottomUp(lines, List.of(editsWithImport)).fixCount());
		assertEquals(List.of("package p;", "", "import java.util.List;", "", "class C {", "\tint ax;", "}"), lines);
	}

	@Test
	public void testBrokenParseInPlaceBreakIsNotBlamedOnImports() {
		final var lines = new ArrayList<>(FIVE_FIELDS);
		final var error =
				assertThrows(FixBrokeParseError.class, () -> applyBottomUp(lines, List.of(EDITS, BREAKS_IN_PLACE)));
		assertEquals(
				"The fixes in Test.java left it unparseable, though every prefix of them replays parseable: 5:10: no viable alternative at input '(;'",
				error.getMessage()
		);
	}

	@Test
	public void testBrokenParseKindAFixerLookingFailsTheRun() throws Exception {
		final var source = "class T {\n\tlong x = 100L;\n\tint[] a = {1, 2,};\n}";
		final var events = BaseCheckTest.runCheckInline(RedundantNumericSuffixCheck.class, source);
		assertEquals(1, events.size(), "guard: the check reports the suffix");
		events.add(createEventWithColumn(3, 16, NoArrayTrailingCommaCheck.class));
		final CheckstyleFixer breaker =
				(lines, lineIndex, column) -> new FixResult(lineIndex, lineIndex, List.of("\tint[] a = {1, 2,"));
		final var lines = new ArrayList<>(List.of(source.split("\n")));
		final var fixers = Map.of(
				NoArrayTrailingCommaCheck.class.getName(),
				breaker,
				RedundantNumericSuffixCheck.class.getName(),
				new RedundantNumericSuffixFixer()
		);
		final var error =
				assertThrows(FixBrokeParseError.class, () -> CheckstyleFixAction.applyFixes(lines, events, fixers));
		assertTrue(
				error.getMessage().startsWith(
						"NoArrayTrailingCommaCheck fix at Test.java:3 left the file unparseable: "
				),
				error.getMessage()
		);
	}

	@Test
	public void testBrokenParseKindAFixerWithoutABreakFixes() throws Exception {
		final var source = "class T {\n\tlong x = 100L;\n\tint[] a = {1, 2,};\n}";
		final var events = BaseCheckTest.runCheckInline(RedundantNumericSuffixCheck.class, source);
		events.add(createEventWithColumn(3, 16, NoArrayTrailingCommaCheck.class));
		final CheckstyleFixer refuses = (lines, lineIndex, column) -> REFUSES;
		final var lines = new ArrayList<>(List.of(source.split("\n")));
		final var fixers = Map.of(
				NoArrayTrailingCommaCheck.class.getName(),
				refuses,
				RedundantNumericSuffixCheck.class.getName(),
				new RedundantNumericSuffixFixer()
		);
		assertEquals(1, CheckstyleFixAction.applyFixes(lines, events, fixers).fixCount());
		assertEquals("\tlong x = 100;", lines.get(1));
	}

	@Test
	public void testBrokenParseLookAfterABreakFailsTheRun() {
		final var lines = new ArrayList<>(FIVE_FIELDS);
		final var error = assertThrows(FixBrokeParseError.class, () -> applyBottomUp(lines, List.of(BREAKS, LOOKS)));
		assertEquals(
				"Object fix at Test.java:6 left the file unparseable: 6:10: no viable alternative at input '(;'",
				error.getMessage()
		);
	}

	@Test
	public void testBrokenParseLookAfterAnInPlaceBreakPropagatesTheParseFailure() {
		final var lines = new ArrayList<>(FIVE_FIELDS);
		final var error = assertThrows(
				FixBrokeParseError.class, () -> applyBottomUp(lines, List.of(EDITS, BREAKS_IN_PLACE, LOOKS))
		);
		assertEquals("The buffer stopped parsing after 1 fixes in Test.java", error.getMessage());
	}

	@Test
	public void testBrokenParseLookBetweenBreakAndRepairFailsTheRun() {
		final var lines = new ArrayList<>(FIVE_FIELDS);
		final var error =
				assertThrows(FixBrokeParseError.class, () -> applyBottomUp(lines, List.of(BREAKS, LOOKS, restores(5))));
		assertTrue(
				error.getMessage().startsWith("Object fix at Test.java:6 left the file unparseable: "),
				error.getMessage()
		);
	}

	@Test
	public void testBrokenParseLookBlamesTheBreakNotTheLastFix() {
		final var lines = new ArrayList<>(FIVE_FIELDS);
		final var error =
				assertThrows(FixBrokeParseError.class, () -> applyBottomUp(lines, List.of(BREAKS, EDITS, LOOKS)));
		assertTrue(
				error.getMessage().startsWith("Object fix at Test.java:6 left the file unparseable: "),
				error.getMessage()
		);
	}

	@Test
	public void testBrokenParseLookOnAnUnparseableSourceAfterAFixRefuses() {
		final var lines = new ArrayList<>(List.of("class T {", "\tint a;", "\tint b;"));
		final var result = applyBottomUp(lines, List.of(EDITS, LOOKS));
		assertEquals(1, result.fixCount());
		assertEquals(Map.of("Number", List.of(REFUSES.reason())), result.skippedReasons());
	}

	@Test
	public void testBrokenParseLookOnAnUnparseableSourceRefuses() {
		final var lines = new ArrayList<>(List.of("class T {", "\tint a;"));
		final var result = applyBottomUp(lines, List.of(LOOKS));
		assertEquals(0, result.fixCount());
		assertEquals(Map.of("Object", List.of(REFUSES.reason())), result.skippedReasons());
	}

	@Test
	public void testBrokenParseNeverWhenEveryFixParses() {
		final var lines = new ArrayList<>(FIVE_FIELDS);
		assertEquals(5, applyBottomUp(lines, List.of(EDITS, EDITS, EDITS, EDITS, EDITS)).fixCount());
		assertEquals(List.of("class T {", "\tint ax;", "\tint bx;", "\tint cx;", "\tint dx;", "\tint ex;", "}"), lines);
		assertNull(FixContext.liveSourceOf(lines));
	}

	@Test
	public void testBrokenParseNeverWhenTheSourceDidNotParse() {
		final var lines = new ArrayList<>(List.of("class T {", "\tint a;", "\tint b;"));
		assertEquals(1, applyBottomUp(lines, List.of(BREAKS)).fixCount());
		assertEquals(List.of("class T {", "\tint x = (;", "\tint b;"), lines);
	}

	/** Accepted blind spot: a break no fixer parses through and a later fix repairs is never seen. */
	@Test
	public void testBrokenParseRepairedUnseenPasses() {
		final var lines = new ArrayList<>(FIVE_FIELDS);
		assertEquals(2, applyBottomUp(lines, List.of(BREAKS, restores(5))).fixCount());
		assertEquals(FIVE_FIELDS, lines);
	}

	/**
	 * Each fixable check the shipped config gates on {@code property} gets it, at the value given, and
	 * no other does.
	 */
	@ParameterizedTest
	@ValueSource(strings = {"javaRelease", "minSdk"})
	public void testCreateCheckerConfigGatesMatchTheShippedConfig(@Nonnull String property) throws Exception {
		final var fixConfig =
				CheckstyleFixAction.createCheckerConfig("19", "7", LineLength.DEFAULT_MAX_LINE_LENGTH, null);
		final var shippedUrl = CheckstyleFixAction.class.getResource("/com/etk2000/checkstyle/checkstyle.xml");
		assertNotNull(shippedUrl);
		final var shipped = valuesByModule(
				ConfigurationLoader.loadConfiguration(
						new InputSource(shippedUrl.toExternalForm()),
						name -> switch (name) {
							case "javaRelease" -> "7";
							case "minSdk" -> "19";
							default -> "";
						},
						ConfigurationLoader.IgnoredModulesOptions.EXECUTE
				),
				property
		);
		final var fixAction = valuesByModule(fixConfig, property);
		shipped.keySet().retainAll(moduleNames(fixConfig));
		assertEquals(shipped, fixAction);
		assertEquals(
				"javaRelease".equals(property)
						? CheckstyleFixAction.JAVA_RELEASE_GATED_CHECKS
						: CheckstyleFixAction.MIN_SDK_GATED_CHECKS,
				fixAction.keySet()
		);
		assertEquals(Set.of("javaRelease".equals(property) ? "7" : "19"), Set.copyOf(fixAction.values()));
	}

	@Test
	public void testCreateCheckerConfigMaxLineLengthMatchesTheShippedConfig() throws Exception {
		final var limited = maxLineLengthsByModule(CheckstyleFixAction.createCheckerConfig("21", 100, null));
		assertEquals(
				Map.of(
						LambdaParameterTypeCheck.class.getName(), "100",
						MultilineCallFormattingCheck.class.getName(), "100",
						PreferDirectBooleanReturnCheck.class.getName(), "100",
						PreferExactAssertionCheck.class.getName(), "100"
				),
				limited
		);
		assertEquals(limited, maxLineLengthsByModule(shippedConfig("100")));
		assertEquals(
				maxLineLengthsByModule(CheckstyleFixAction.createCheckerConfig("21")),
				maxLineLengthsByModule(shippedConfig(null))
		);
	}

	@Test
	public void testCreateCheckerConfigReadsFilesAsUtf8() throws Exception {
		assertEquals(
				StandardCharsets.UTF_8.name(), CheckstyleFixAction.createCheckerConfig("21").getProperty("charset")
		);
	}

	@Test
	public void testCreateCheckerConfigRegexpMessagesMatchTheShippedConfig() throws Exception {
		final var shippedUrl = CheckstyleFixAction.class.getResource("/com/etk2000/checkstyle/checkstyle.xml");
		assertNotNull(shippedUrl);
		final var shipped = regexpMessagesById(ConfigurationLoader.loadConfiguration(
				new InputSource(shippedUrl.toExternalForm()),
				name -> "",
				ConfigurationLoader.IgnoredModulesOptions.EXECUTE
		));
		final var fixAction = regexpMessagesById(CheckstyleFixAction.createCheckerConfig("21"));
		assertEquals(
				Set.of(
						"BlankLineAfterBreak",
						"NoBlankLineAfterClassBrace",
						"NoBlankLineBeforeClosingBrace",
						"NoDoubleBlankLines",
						"NoTrailingNewline",
						"NoTrailingWhitespace"
				),
				fixAction.keySet()
		);

		final var expected = new HashMap<>(shipped);
		expected.keySet().retainAll(fixAction.keySet());
		assertEquals(expected, fixAction);
	}

	@Test
	public void testCreateCheckerConfigSetsIgnoredAnnotations() throws Exception {
		final var ignoredAnnotations = new ArrayList<String>();
		for (var module : CheckstyleFixAction.createCheckerConfig("21").getChildren()) {
			for (var check : module.getChildren()) {
				if (check.getName().equals(PreferImportCheck.class.getName()))
					ignoredAnnotations.add(check.getProperty("ignoredAnnotations"));
			}
		}
		assertEquals(List.of(CheckstyleFixAction.fixerIgnoredAnnotations()), ignoredAnnotations);
	}

	@Test
	public void testCreateCheckerConfigSetsTheCheckersTabWidth() throws Exception {
		assertEquals(
				String.valueOf(LineLength.TAB_WIDTH),
				CheckstyleFixAction.createCheckerConfig("21").getProperty("tabWidth")
		);
	}

	@Test
	public void testExpansionStalesItsLineForTheSameCheckToo() {
		final var calls = new ArrayList<Integer>();
		final var result = CheckstyleFixAction.applyFixes(
				new ArrayList<>(List.of("a", "bbbbbbbbbb", "c")),
				new ArrayList<>(List.of(
						createEventWithColumn(2, 10, Object.class), createEventWithColumn(2, 5, Object.class)
				)),
				Map.of(
						"java.lang.Object",
						(l, i, c) -> {
							calls.add(c);
							return new FixResult(1, 1, List.of("bbbbbbbbbx", "y", "z"));
						}
				),
				Map.of()
		);
		assertEquals(List.of(9), calls);
		assertEquals(1, result.fixCount());
		assertEquals(List.of(SkipMessages.FIX_SUPPRESSED), result.skippedReasons().get("Object"));
		assertTrue(result.needsAnotherPass());
	}

	@Test
	public void testExtractCheckShortNameModuleIdPreferred() {
		final var event = createEvent(1, SeverityLevel.ERROR, "NoDoubleBlankLines", Object.class);
		final var lines = new ArrayList<>(List.of("line1"));
		final CheckstyleFixer refusingFixer = (l, i, c) -> REFUSES;
		final var result = CheckstyleFixAction.applyFixes(
				lines, new ArrayList<>(List.of(event)), Map.of(), Map.of("NoDoubleBlankLines", refusingFixer)
		);
		assertTrue(result.skippedReasons().containsKey("NoDoubleBlankLines"));
		assertTrue(result.skippedReasons().get("NoDoubleBlankLines").contains(REFUSES.reason()));
	}

	@Test
	public void testFixerReceivesCharIndexZeroForColumnZero() {
		final var calls = new ArrayList<Integer>();
		final var result = CheckstyleFixAction.applyFixes(
				new ArrayList<>(List.of("\tint a;")),
				new ArrayList<>(List.of(createEventWithColumn(1, 0, Object.class))),
				Map.of(
						"java.lang.Object",
						(l, i, c) -> {
							calls.add(c);
							return REFUSES;
						}
				),
				Map.of()
		);
		assertEquals(List.of(0), calls);
		assertEquals(0, result.fixCount());
	}

	@Test
	public void testFixerReceivesTheCharIndexPastASupplementaryCharacterAheadOfATab() throws Exception {
		final var line = "\tString s = \"" + new String(Character.toChars(0x1D465)) + "\";\tlong x = 0l;";
		final var violations = BaseCheckTest.runCheckInline(UpperEllCheck.class, "class T {\n" + line + "\n}");
		final var calls = new ArrayList<Integer>();
		final var result = CheckstyleFixAction.applyFixes(
				new ArrayList<>(List.of("class T {", line, "}")),
				new ArrayList<>(violations),
				Map.of(
						UpperEllCheck.class.getName(),
						(l, i, c) -> {
							calls.add(c);
							return REFUSES;
						}
				),
				Map.of()
		);
		assertEquals(List.of(line.indexOf("0l")), calls);
		assertEquals(0, result.fixCount());
	}

	@Test
	public void testFixerReceivesTheCharIndexPastTabsAndSupplementaryCharacters() throws Exception {
		final var line = "\t\tString s = \"" + new String(Character.toChars(0x1D465)).repeat(3) + "\"; long x = 0l;";
		final var violations = BaseCheckTest.runCheckInline(UpperEllCheck.class, "class T {\n" + line + "\n}");
		final var calls = new ArrayList<Integer>();
		final var result = CheckstyleFixAction.applyFixes(
				new ArrayList<>(List.of("class T {", line, "}")),
				new ArrayList<>(violations),
				Map.of(
						UpperEllCheck.class.getName(),
						(l, i, c) -> {
							calls.add(c);
							return REFUSES;
						}
				),
				Map.of()
		);
		assertEquals(List.of(line.indexOf("0l")), calls);
		assertEquals(0, result.fixCount());
	}

	/** Events apply bottom-up, so the line-3 import lands and the line-2 one, of the same simple name, waits. */
	@Test
	public void testImportOfAQueuedSimpleNameWaitsForTheNextPass() {
		final var lines =
				new ArrayList<>(List.of("class T {", "\tjava.awt.List awt;", "\tjava.util.List<String> names;", "}"));
		final CheckstyleFixer awt = (l, i, c) -> new FixResult(1, 1, List.of("\tList awt;"), Set.of("java.awt.List"));
		final CheckstyleFixer util =
				(l, i, c) -> new FixResult(2, 2, List.of("\tList<String> names;"), Set.of("java.util.List"));
		final var result = CheckstyleFixAction.applyFixes(
				lines,
				new ArrayList<>(List.of(
						createEventWithColumn(2, 1, Object.class), createEventWithColumn(3, 1, Number.class)
				)),
				Map.of("java.lang.Object", awt, "java.lang.Number", util),
				Map.of()
		);
		assertEquals(1, result.fixCount());
		assertEquals(List.of(SkipMessages.FIX_SUPPRESSED), result.skippedReasons().get("Object"));
		assertTrue(result.needsAnotherPass());
		assertEquals(
				List.of(
						"import java.util.List;", "", "class T {", "\tjava.awt.List awt;", "\tList<String> names;", "}"
				),
				lines
		);
	}

	@Test
	public void testInsertOnlyFixDefersLaterEventOnItsLine() {
		final var event1 = createEventWithColumn(2, 10, Object.class);
		final var event2 = createEventWithColumn(2, 5, Number.class);
		final var lines = new ArrayList<>(List.of("a", "b", "c"));
		final CheckstyleFixer insertFixer = (l, i, c) -> new FixResult(1, 0, List.of("inserted"));
		final CheckstyleFixer refusingFixer = (l, i, c) -> REFUSES;
		final var result = CheckstyleFixAction.applyFixes(
				lines,
				new ArrayList<>(List.of(event1, event2)),
				Map.of("java.lang.Object", insertFixer, "java.lang.Number", refusingFixer),
				Map.of()
		);
		assertEquals(1, result.fixCount());
		assertEquals(List.of(SkipMessages.FIX_SUPPRESSED), result.skippedReasons().get("Number"));
		assertTrue(result.needsAnotherPass());
	}

	@Test
	public void testIntactTextBeforeColumnDoesNotDeferUnusedImportsDelete() {
		final var lines = new ArrayList<>(List.of("import java.util.List;", "bbbbbbbbbb"));
		final var result = CheckstyleFixAction.applyFixes(
				lines,
				new ArrayList<>(List.of(
						createEventWithColumn(2, 10, Object.class),
						createEventWithColumn(2, 5, Object.class),
						createEventWithColumn(1, 1, UnusedImportsCheck.class)
				)),
				Map.of(
						"java.lang.Object", (l, i, c) -> c == 9 ? new FixResult(1, 1, List.of("bbbbbbbbbx")) : REFUSES,
						UnusedImportsCheck.class.getName(), new UnusedImportsFixer()
				),
				Map.of()
		);
		assertEquals(2, result.fixCount());
		assertEquals(List.of("bbbbbbbbbx"), lines);
		assertFalse(result.needsAnotherPass());
	}

	@Test
	public void testJoinWithLineBelowStalesItsLineForTheSameCheck() {
		final var calls = new ArrayList<Integer>();
		final var result = CheckstyleFixAction.applyFixes(
				new ArrayList<>(List.of("a", "bbbbbbbbbb", "c")),
				new ArrayList<>(List.of(
						createEventWithColumn(2, 10, Object.class), createEventWithColumn(2, 5, Object.class)
				)),
				Map.of(
						"java.lang.Object",
						(l, i, c) -> {
							calls.add(c);
							return new FixResult(1, 2, List.of("bbbbbbbbbb c"));
						}
				),
				Map.of()
		);
		assertEquals(List.of(9), calls);
		assertEquals(1, result.fixCount());
		assertEquals(List.of(SkipMessages.FIX_SUPPRESSED), result.skippedReasons().get("Object"));
		assertTrue(result.needsAnotherPass());
	}

	@Test
	public void testMaxLineLengthOfDefaultsWhenNoCheckCarriesOne() throws Exception {
		final var treeWalker = new DefaultConfiguration(TreeWalker.class.getName());
		treeWalker.addChild(new DefaultConfiguration(UpperEllCheck.class.getName()));
		final var checker = new DefaultConfiguration("Checker");
		checker.addChild(treeWalker);
		assertEquals(LineLength.DEFAULT_MAX_LINE_LENGTH, CheckstyleFixAction.maxLineLengthOf(checker));
		assertEquals(
				100, CheckstyleFixAction.maxLineLengthOf(CheckstyleFixAction.createCheckerConfig("21", 100, null))
		);
	}

	@Test
	public void testMaxLineLengthOfSkipsTheSuppressionFilter() throws Exception {
		final var config = CheckstyleFixAction.createCheckerConfig("21", 100, new File("config"));
		assertEquals("SuppressionFilter", config.getChildren()[0].getName());
		assertEquals(100, CheckstyleFixAction.maxLineLengthOf(config));
	}

	@Test
	public void testMultipleSkipReasonsPerCheckAccumulated() {
		final var event1 = createEvent(1, SeverityLevel.WARNING, null, Object.class);
		final var event2 = createEvent(1, SeverityLevel.ERROR, null, Object.class);
		final var lines = new ArrayList<>(List.of("only line"));
		final CheckstyleFixer refusingFixer = (l, i, c) -> REFUSES;
		final var result = CheckstyleFixAction.applyFixes(
				lines,
				new ArrayList<>(List.of(event1, event2)),
				Map.of("java.lang.Object", refusingFixer),
				Map.of()
		);
		assertEquals(0, result.fixCount());
		assertTrue(result.skippedReasons().containsKey("Object"));
		final var reasons = result.skippedReasons().get("Object");
		assertEquals(2, reasons.size());
		assertTrue(reasons.contains(SkipMessages.FIX_SEVERITY));
		assertTrue(reasons.contains(REFUSES.reason()));
	}

	@Test
	public void testNullFixerReturnIsAFixError() {
		final var lines = new ArrayList<>(List.of("a", "b"));
		final CheckstyleFixer nullFixer = (l, i, c) -> null;
		final CheckstyleFixer replacingFixer = (l, i, c) -> new FixResult(0, 0, List.of("fixed"));
		final var result = CheckstyleFixAction.applyFixes(
				lines,
				new ArrayList<>(List.of(
						createEventWithColumn(2, 0, Object.class), createEventWithColumn(1, 0, String.class)
				)),
				Map.of("java.lang.Object", nullFixer, "java.lang.String", replacingFixer),
				Map.of()
		);
		assertEquals(1, result.fixCount());
		assertEquals(List.of("fixed", "b"), lines);
		assertEquals(Map.of("Object", List.of(SkipMessages.FIX_ERROR)), result.skippedReasons());
	}

	@Test
	public void testParseBreakBothUnparseable() {
		assertNull(CheckstyleFixAction.parseBreak(List.of("class T {"), List.of("class T {", "int a")));
	}

	@Test
	public void testParseBreakFixedFileStillParses() {
		assertNull(
				CheckstyleFixAction.parseBreak(
						List.of("class T {", "int a;", "int b;", "}"), List.of("class T {", "int a, b;", "}")
				)
		);
	}

	@Test
	public void testParseBreakNamesTheFirstError() {
		final var error =
				CheckstyleFixAction.parseBreak(List.of("class T {", "int a;", "}"), List.of("class T {", "int a", "}"));
		assertNotNull(error);
		assertTrue(error.startsWith("3:"), error);
	}

	@Test
	public void testParseBreakUnparseableInputLeftToTheFixers() {
		assertNull(CheckstyleFixAction.parseBreak(List.of("class T {", "int a"), List.of("class T {", "int a;", "}")));
	}

	@Test
	public void testPreferVarMustOnPinnedPrimitiveFixes() throws Exception {
		final var events = BaseCheckTest.runCheckInline(
				PreferVarCheck.class, "class T {\n\tvoid f(int x) {\n\t\tfinal long y = (long) x;\n\t}\n}"
		);
		assertEquals(
				SeverityLevel.ERROR,
				events.getFirst().getSeverityLevel(),
				"guard: the cast pins the type, so 'var' is a must"
		);
		final var lines =
				new ArrayList<>(List.of("class T {", "\tvoid f(int x) {", "\t\tfinal long y = (long) x;", "\t}", "}"));
		final var result = CheckstyleFixAction.applyFixes(
				lines, new ArrayList<>(events), CheckstyleFixAction.FIXERS, CheckstyleFixAction.MODULE_ID_FIXERS
		);
		assertEquals(1, result.fixCount());
		assertEquals(List.of("class T {", "\tvoid f(int x) {", "\t\tfinal var y = (long) x;", "\t}", "}"), lines);
	}

	@Test
	public void testPreferVarMustOnProvenReferenceFixes() throws Exception {
		final var source =
				"import java.util.List;\nclass T {\n\tvoid f(List<String> typed) {\n\t\tfinal List raw = (List) typed;\n\t}\n}";
		final var events = BaseCheckTest.runCheckInline(PreferVarCheck.class, source);
		assertEquals(
				SeverityLevel.ERROR,
				events.getFirst().getSeverityLevel(),
				"guard: the cast proves the type, so 'var' is a must"
		);
		final var lines = new ArrayList<>(List.of(
				"import java.util.List;",
				"class T {",
				"\tvoid f(List<String> typed) {",
				"\t\tfinal List raw = (List) typed;",
				"\t}",
				"}"
		));
		final var result = CheckstyleFixAction.applyFixes(
				lines, new ArrayList<>(events), CheckstyleFixAction.FIXERS, CheckstyleFixAction.MODULE_ID_FIXERS
		);
		assertEquals(1, result.fixCount());
		assertEquals(
				List.of(
						"import java.util.List;",
						"class T {",
						"\tvoid f(List<String> typed) {",
						"\t\tfinal var raw = (List) typed;",
						"\t}",
						"}"
				),
				lines
		);
	}

	@Test
	public void testPreferVarQualifiedExplicitArrayTakesTheShorthandInOnePass() throws Exception {
		final var source = List.of(
				"class T {",
				"\tvoid f() {",
				"\t\tfinal java.lang.String[] both = new java.lang.String[]{\"b\"};",
				"\t\tfinal java.lang.String cStyle[] = new java.lang.String[]{\"c\"};",
				"\t\tfinal java.util.Date[] dates = new java.util.Date[]{new java.util.Date()};",
				"\t}",
				"}"
		);
		final var events = BaseCheckTest.runCheckInline(PreferVarCheck.class, String.join("\n", source));
		assertEquals(
				SeverityLevel.ERROR,
				events.getFirst().getSeverityLevel(),
				"guard: the creation names the declared type, so the shorthand is a must"
		);
		final var lines = new ArrayList<>(source);
		final var result = CheckstyleFixAction.applyFixes(
				lines, new ArrayList<>(events), CheckstyleFixAction.FIXERS, CheckstyleFixAction.MODULE_ID_FIXERS
		);
		assertEquals(3, result.fixCount());
		assertEquals(
				List.of(
						"class T {",
						"\tvoid f() {",
						"\t\tfinal java.lang.String[] both = {\"b\"};",
						"\t\tfinal java.lang.String cStyle[] = {\"c\"};",
						"\t\tfinal java.util.Date[] dates = {new java.util.Date()};",
						"\t}",
						"}"
				),
				lines
		);
	}

	@Test
	public void testPreferVarStaleColumnInsideAnInitializerSkips() throws Exception {
		final var events = BaseCheckTest.runCheckInline(
				PreferVarCheck.class, "class T {\n\tvoid f() {\n\t\tint xxxxxxxx; int[] q = new int[]{2};\n\t}\n}"
		);
		assertEquals(
				SeverityLevel.ERROR,
				events.getFirst().getSeverityLevel(),
				"guard: the creation names the declared type, so the shorthand is a must"
		);
		final var stale = List.of(
				"class T {", "\tvoid f() {", "\t\tint[] b = new int[]{2}; Object[] c = new String[]{\"x\"};", "\t}", "}"
		);
		assertEquals(16, stale.get(2).indexOf("int[]{2}"), "guard: the stale column lands on b's creation type");
		final var lines = new ArrayList<>(stale);
		final var result = CheckstyleFixAction.applyFixes(
				lines, new ArrayList<>(events), CheckstyleFixAction.FIXERS, CheckstyleFixAction.MODULE_ID_FIXERS
		);
		assertEquals(0, result.fixCount());
		assertEquals(
				Map.of("PreferVarCheck", List.of(SkipMessages.PREFER_VAR_SKIP_UNRECOGNIZED)), result.skippedReasons()
		);
		assertEquals(stale, lines);
	}

	@Test
	public void testPreferVarStaleMustOnLiteralNoLongerPinningSkips() throws Exception {
		final var events = BaseCheckTest.runCheckInline(
				PreferVarCheck.class, "class T {\n\tvoid f() {\n\t\tfinal long y = 5L;\n\t}\n}"
		);
		assertEquals(
				SeverityLevel.ERROR,
				events.getFirst().getSeverityLevel(),
				"guard: the suffix pins the type, so 'var' is a must"
		);
		final var lines = new ArrayList<>(List.of("class T {", "\tvoid f() {", "\t\tfinal long y = 5;", "\t}", "}"));
		final var result = CheckstyleFixAction.applyFixes(
				lines, new ArrayList<>(events), CheckstyleFixAction.FIXERS, CheckstyleFixAction.MODULE_ID_FIXERS
		);
		assertEquals(0, result.fixCount());
		assertEquals(
				Map.of("PreferVarCheck", List.of(SkipMessages.PREFER_VAR_SKIP_TYPE_UNPINNED)), result.skippedReasons()
		);
		assertEquals(List.of("class T {", "\tvoid f() {", "\t\tfinal long y = 5;", "\t}", "}"), lines);
	}

	@Test
	public void testPreferVarStaleMustOnUnparseableBufferSkips() throws Exception {
		final var events = BaseCheckTest.runCheckInline(
				PreferVarCheck.class, "class T {\n\tvoid f() {\n\t\tfinal String s = \"x\";\n\t}\n}"
		);
		assertEquals(
				SeverityLevel.ERROR,
				events.getFirst().getSeverityLevel(),
				"guard: a string literal proves 'String', so 'var' is a must"
		);
		final var lines = new ArrayList<>(List.of("class T {", "\tvoid f() {", "\t\tfinal String s = \"x\";", "\t}"));
		final var result = CheckstyleFixAction.applyFixes(
				lines, new ArrayList<>(events), CheckstyleFixAction.FIXERS, CheckstyleFixAction.MODULE_ID_FIXERS
		);
		assertEquals(0, result.fixCount());
		assertEquals(
				Map.of("PreferVarCheck", List.of(SkipMessages.PREFER_VAR_SKIP_TYPE_UNPINNED)), result.skippedReasons()
		);
		assertEquals(List.of("class T {", "\tvoid f() {", "\t\tfinal String s = \"x\";", "\t}"), lines);
	}

	@Test
	public void testPreferVarStaleMustOnUnpinnedPrimitiveSkips() throws Exception {
		final var events = BaseCheckTest.runCheckInline(
				PreferVarCheck.class, "class T {\n\tvoid f(int x) {\n\t\tfinal long y = (long) x;\n\t}\n}"
		);
		assertEquals(
				SeverityLevel.ERROR,
				events.getFirst().getSeverityLevel(),
				"guard: the cast pins 'long', so 'var' is a must"
		);
		final var lines =
				new ArrayList<>(List.of("class T {", "\tvoid f(int x) {", "\t\tfinal long y = x;", "\t}", "}"));
		final var result = CheckstyleFixAction.applyFixes(
				lines, new ArrayList<>(events), CheckstyleFixAction.FIXERS, CheckstyleFixAction.MODULE_ID_FIXERS
		);
		assertEquals(0, result.fixCount());
		assertEquals(
				Map.of("PreferVarCheck", List.of(SkipMessages.PREFER_VAR_SKIP_TYPE_UNPINNED)), result.skippedReasons()
		);
		assertEquals(List.of("class T {", "\tvoid f(int x) {", "\t\tfinal long y = x;", "\t}", "}"), lines);
	}

	@Test
	public void testPreferVarStaleMustOnUnprovenPrimitiveArraySkips() throws Exception {
		final var cache =
				"\tstatic class Cache {\n\t\t<V> V get(String key) {\n\t\t\treturn null;\n\t\t}\n\t}\n\n\tvoid f(Cache cache) {\n";
		final var events = BaseCheckTest.runCheckInline(
				PreferVarCheck.class,
				"class T {\n" + cache + "\t\tfinal int[] ids = (int[]) cache.get(\"ids\");\n\t}\n}"
		);
		assertEquals(
				SeverityLevel.ERROR,
				events.getFirst().getSeverityLevel(),
				"guard: the cast proves 'int[]', so 'var' is a must"
		);
		final var stale = List.of(
				"class T {",
				"\tstatic class Cache {",
				"\t\t<V> V get(String key) {",
				"\t\t\treturn null;",
				"\t\t}",
				"\t}",
				"",
				"\tvoid f(Cache cache) {",
				"\t\tfinal int[] ids = cache.get(\"ids\");",
				"\t}",
				"}"
		);
		final var lines = new ArrayList<>(stale);
		final var result = CheckstyleFixAction.applyFixes(
				lines, new ArrayList<>(events), CheckstyleFixAction.FIXERS, CheckstyleFixAction.MODULE_ID_FIXERS
		);
		assertEquals(0, result.fixCount());
		assertEquals(
				Map.of("PreferVarCheck", List.of(SkipMessages.PREFER_VAR_SKIP_TYPE_UNPROVEN)), result.skippedReasons()
		);
		assertEquals(stale, lines);
	}

	@Test
	public void testPreferVarStaleMustOnUnprovenQualifiedResourceSkips() throws Exception {
		final var open =
				"\tstatic java.io.BufferedReader open() {\n\t\treturn null;\n\t}\n\n\tvoid f() throws Exception {\n";
		final var events = BaseCheckTest.runCheckInline(
				PreferVarCheck.class,
				"class T {\n" + open
						+ "\t\ttry (final java.io.Closeable c = (java.io.Closeable) open()) {\n\t\t\tc.close();\n\t\t}\n\t}\n}"
		);
		assertEquals(
				SeverityLevel.ERROR,
				events.getFirst().getSeverityLevel(),
				"guard: the cast proves 'Closeable', so 'var' is a must"
		);
		final var stale = List.of(
				"class T {",
				"\tstatic java.io.BufferedReader open() {",
				"\t\treturn null;",
				"\t}",
				"",
				"\tvoid f() throws Exception {",
				"\t\ttry (final java.io.Closeable c = open()) {",
				"\t\t\tc.close();",
				"\t\t}",
				"\t}",
				"}"
		);
		final var lines = new ArrayList<>(stale);
		final var result = CheckstyleFixAction.applyFixes(
				lines, new ArrayList<>(events), CheckstyleFixAction.FIXERS, CheckstyleFixAction.MODULE_ID_FIXERS
		);
		assertEquals(0, result.fixCount());
		assertEquals(
				Map.of("PreferVarCheck", List.of(SkipMessages.PREFER_VAR_SKIP_TYPE_UNPROVEN)), result.skippedReasons()
		);
		assertEquals(stale, lines);
	}

	@Test
	public void testPreferVarStaleMustOnUnprovenReferenceSkips() throws Exception {
		final var source =
				"import java.util.List;\nclass T {\n\tvoid f(List<String> typed) {\n\t\tfinal List raw = (List) typed;\n\t}\n}";
		final var events = BaseCheckTest.runCheckInline(PreferVarCheck.class, source);
		assertEquals(
				SeverityLevel.ERROR,
				events.getFirst().getSeverityLevel(),
				"guard: the cast proves the raw 'List', so 'var' is a must"
		);
		final var lines = new ArrayList<>(List.of(
				"import java.util.List;",
				"class T {",
				"\tvoid f(List<String> typed) {",
				"\t\tfinal List raw = typed;",
				"\t}",
				"}"
		));
		final var result = CheckstyleFixAction.applyFixes(
				lines, new ArrayList<>(events), CheckstyleFixAction.FIXERS, CheckstyleFixAction.MODULE_ID_FIXERS
		);
		assertEquals(0, result.fixCount());
		assertEquals(
				Map.of("PreferVarCheck", List.of(SkipMessages.PREFER_VAR_SKIP_TYPE_UNPROVEN)), result.skippedReasons()
		);
		assertEquals(
				List.of(
						"import java.util.List;",
						"class T {",
						"\tvoid f(List<String> typed) {",
						"\t\tfinal List raw = typed;",
						"\t}",
						"}"
				),
				lines
		);
	}

	@Test
	public void testPreferVarStaleShorthandOnACreationUsedAsAReceiverSkips() throws Exception {
		final var events = BaseCheckTest.runCheckInline(
				PreferVarCheck.class, "class T {\n\tvoid f() {\n\t\tint[] a = new int[]{1};\n\t}\n}"
		);
		assertEquals(
				SeverityLevel.ERROR,
				events.getFirst().getSeverityLevel(),
				"guard: the creation names the declared type, so the shorthand is a must"
		);
		final var stale = List.of("class T {", "\tvoid f() {", "\t\tint[] a = new int[]{1}.clone();", "\t}", "}");
		final var lines = new ArrayList<>(stale);
		final var result = CheckstyleFixAction.applyFixes(
				lines, new ArrayList<>(events), CheckstyleFixAction.FIXERS, CheckstyleFixAction.MODULE_ID_FIXERS
		);
		assertEquals(0, result.fixCount());
		assertEquals(
				Map.of("PreferVarCheck", List.of(SkipMessages.PREFER_VAR_SKIP_ARRAY_INITIALIZER_UNPROVEN)),
				result.skippedReasons()
		);
		assertEquals(stale, lines);
	}

	@Test
	public void testPreferVarStaleShorthandOnAMultiVariableDeclarationSkips() throws Exception {
		final var events = BaseCheckTest.runCheckInline(
				PreferVarCheck.class, "class T {\n\tvoid f() {\n\t\tfinal int[] same = new int[]{1};\n\t}\n}"
		);
		assertEquals(
				SeverityLevel.ERROR,
				events.getFirst().getSeverityLevel(),
				"guard: the creation names the declared type, so the shorthand is a must"
		);
		final var stale = List.of(
				"class T {", "\tvoid f() {", "\t\tfinal int[] same = new int[]{1}, other = new int[]{2};", "\t}", "}"
		);
		final var lines = new ArrayList<>(stale);
		final var result = CheckstyleFixAction.applyFixes(
				lines, new ArrayList<>(events), CheckstyleFixAction.FIXERS, CheckstyleFixAction.MODULE_ID_FIXERS
		);
		assertEquals(0, result.fixCount());
		assertEquals(Map.of("PreferVarCheck", List.of(SkipMessages.PREFER_VAR_SKIP)), result.skippedReasons());
		assertEquals(stale, lines);
	}

	@Test
	public void testPreferVarStaleShorthandOnAnotherArrayTypeSkips() throws Exception {
		final var events = BaseCheckTest.runCheckInline(
				PreferVarCheck.class,
				"class T {\n\tvoid f() {\n\t\tfinal String[] values = new String[]{\"a\"};\n\t}\n}"
		);
		assertEquals(
				SeverityLevel.ERROR,
				events.getFirst().getSeverityLevel(),
				"guard: the creation names the declared type, so the shorthand is a must"
		);
		final var stale =
				List.of("class T {", "\tvoid f() {", "\t\tfinal Object[] values = new String[]{\"a\"};", "\t}", "}");
		final var lines = new ArrayList<>(stale);
		final var result = CheckstyleFixAction.applyFixes(
				lines, new ArrayList<>(events), CheckstyleFixAction.FIXERS, CheckstyleFixAction.MODULE_ID_FIXERS
		);
		assertEquals(0, result.fixCount());
		assertEquals(
				Map.of("PreferVarCheck", List.of(SkipMessages.PREFER_VAR_SKIP_ARRAY_INITIALIZER_UNPROVEN)),
				result.skippedReasons()
		);
		assertEquals(stale, lines);
	}

	@Test
	public void testPreferVarStaleShorthandOnAShiftedColumnSkips() throws Exception {
		final var events = BaseCheckTest.runCheckInline(
				PreferVarCheck.class, "class T {\n\tvoid f() {\n\t\tint[] a = new int[]{1};\n\t}\n}"
		);
		assertEquals(
				SeverityLevel.ERROR,
				events.getFirst().getSeverityLevel(),
				"guard: the creation names the declared type, so the shorthand is a must"
		);
		final var stale = List.of("class T {", "\tvoid f() {", "\t\t\tint[] a = new int[]{1};", "\t}", "}");
		final var lines = new ArrayList<>(stale);
		final var result = CheckstyleFixAction.applyFixes(
				lines, new ArrayList<>(events), CheckstyleFixAction.FIXERS, CheckstyleFixAction.MODULE_ID_FIXERS
		);
		assertEquals(0, result.fixCount());
		assertEquals(
				Map.of("PreferVarCheck", List.of(SkipMessages.PREFER_VAR_SKIP_ARRAY_INITIALIZER_UNPROVEN)),
				result.skippedReasons()
		);
		assertEquals(stale, lines);
	}

	@Test
	public void testPreferVarStaleShorthandOnUnparseableBufferSkips() throws Exception {
		final var events = BaseCheckTest.runCheckInline(
				PreferVarCheck.class,
				"class T {\n\tvoid f() {\n\t\tfinal String[] values = new String[]{\"a\"};\n\t}\n}"
		);
		assertEquals(
				SeverityLevel.ERROR,
				events.getFirst().getSeverityLevel(),
				"guard: the creation names the declared type, so the shorthand is a must"
		);
		final var stale =
				List.of("class T {", "\tvoid f() {", "\t\tfinal String[] values = new String[]{\"a\"};", "\t}");
		final var lines = new ArrayList<>(stale);
		final var result = CheckstyleFixAction.applyFixes(
				lines, new ArrayList<>(events), CheckstyleFixAction.FIXERS, CheckstyleFixAction.MODULE_ID_FIXERS
		);
		assertEquals(0, result.fixCount());
		assertEquals(
				Map.of("PreferVarCheck", List.of(SkipMessages.PREFER_VAR_SKIP_ARRAY_INITIALIZER_UNPROVEN)),
				result.skippedReasons()
		);
		assertEquals(stale, lines);
	}

	@Test
	public void testRewrittenSpanChecksEverySpanStartingAbove() {
		final var calls = new ArrayList<Integer>();
		final var result = CheckstyleFixAction.applyFixes(
				new ArrayList<>(List.of("a", "b", "c", "dddddddddd", "e")),
				new ArrayList<>(List.of(
						createEventWithColumn(5, 1, Number.class),
						createEventWithColumn(4, 10, Object.class),
						createEventWithColumn(3, 1, Integer.class)
				)),
				Map.of(
						"java.lang.Object",
						(l, i, c) -> new FixResult(0, 3, List.of("w", "x", "y", "dddddddddz")),
						"java.lang.Number",
						(l, i, c) -> new FixResult(1, 1, List.of("v")),
						"java.lang.Integer",
						(l, i, c) -> {
							calls.add(i);
							return REFUSES;
						}
				),
				Map.of()
		);
		assertEquals(List.of(), calls);
		assertEquals(2, result.fixCount());
		assertEquals(List.of(SkipMessages.FIX_SUPPRESSED), result.skippedReasons().get("Integer"));
		assertTrue(result.needsAnotherPass());
	}

	@MethodSource("shiftingFixes")
	@ParameterizedTest
	public void testRewrittenSpanCoversTheLinesALineCountChangeShifts(
			@Nonnull String name, @Nonnull FixResult fix, int eventLine
	) {
		final var calls = new ArrayList<Integer>();
		final var result = CheckstyleFixAction.applyFixes(
				new ArrayList<>(List.of("a", "b", "c", "d", "e")),
				new ArrayList<>(List.of(
						createEventWithColumn(5, 1, Object.class), createEventWithColumn(eventLine, 1, Number.class)
				)),
				Map.of(
						"java.lang.Object",
						(l, i, c) -> fix,
						"java.lang.Number",
						(l, i, c) -> {
							calls.add(i);
							return REFUSES;
						}
				),
				Map.of()
		);
		assertEquals(List.of(), calls);
		assertEquals(1, result.fixCount());
		assertEquals(List.of(SkipMessages.FIX_SUPPRESSED), result.skippedReasons().get("Number"));
		assertTrue(result.needsAnotherPass());
	}

	@Test
	public void testRewrittenSpanDeferralLeavesOtherFixersAboveRunning() {
		final var lines = new ArrayList<>(List.of("top", "a", "b", "c"));
		final var result = CheckstyleFixAction.applyFixes(
				lines,
				new ArrayList<>(List.of(
						createEventWithColumn(4, 1, Object.class),
						createEventWithColumn(3, 1, Number.class),
						createEventWithColumn(1, 1, Integer.class)
				)),
				Map.of(
						"java.lang.Object", (l, i, c) -> new FixResult(1, 3, List.of("x", "y", "z")),
						"java.lang.Number", (l, i, c) -> REFUSES,
						"java.lang.Integer", (l, i, c) -> new FixResult(0, 0, List.of("TOP"))
				),
				Map.of()
		);
		assertEquals(2, result.fixCount());
		assertEquals(List.of("TOP", "x", "y", "z"), lines);
		assertEquals(List.of(SkipMessages.FIX_SUPPRESSED), result.skippedReasons().get("Number"));
		assertTrue(result.needsAnotherPass());
	}

	@Test
	public void testRewrittenSpanDeferralSurvivesAlreadyPresentImport() {
		final var lines = new ArrayList<>(List.of("import java.util.List;", "a", "b", "c"));
		final var result = CheckstyleFixAction.applyFixes(
				lines,
				new ArrayList<>(List.of(
						createEventWithColumn(4, 1, Object.class), createEventWithColumn(3, 1, Number.class)
				)),
				Map.of(
						"java.lang.Object", (l, i, c) -> new FixResult(1, 3, List.of("x", "y", "List"), Set.of("java.util.List")),
						"java.lang.Number", (l, i, c) -> REFUSES
				),
				Map.of()
		);
		assertEquals(1, result.fixCount());
		assertEquals(List.of("import java.util.List;", "x", "y", "List"), lines);
		assertTrue(result.needsAnotherPass());
	}

	@Test
	public void testRewrittenSpanDefersUnusedImportsDelete() {
		final var lines = new ArrayList<>(List.of("import java.util.List;", "a", "b", "c"));
		final var result = CheckstyleFixAction.applyFixes(
				lines,
				new ArrayList<>(List.of(
						createEventWithColumn(4, 1, Object.class),
						createEventWithColumn(3, 1, Number.class),
						createEventWithColumn(1, 1, UnusedImportsCheck.class)
				)),
				Map.of(
						"java.lang.Object", (l, i, c) -> new FixResult(1, 3, List.of("x", "y", "z")),
						"java.lang.Number", (l, i, c) -> REFUSES,
						UnusedImportsCheck.class.getName(), new UnusedImportsFixer()
				),
				Map.of()
		);
		assertEquals(1, result.fixCount());
		assertEquals(List.of("import java.util.List;", "x", "y", "z"), lines);
		assertEquals(List.of(SkipMessages.FIX_SUPPRESSED), result.skippedReasons().get("UnusedImportsCheck"));
		assertTrue(result.needsAnotherPass());
	}

	@Test
	public void testRewrittenSpanEndsAtTheFixEndLine() {
		final var calls = new ArrayList<Integer>();
		final var result = CheckstyleFixAction.applyFixes(
				new ArrayList<>(List.of("a", "b", "c", "d")),
				new ArrayList<>(List.of(
						createEventWithColumn(4, 1, Object.class), createEventWithColumn(3, 1, Number.class)
				)),
				Map.of(
						"java.lang.Object",
						(l, i, c) -> new FixResult(0, 0, List.of("top")),
						"java.lang.Number",
						(l, i, c) -> {
							calls.add(i);
							return REFUSES;
						}
				),
				Map.of()
		);
		assertEquals(List.of(2), calls);
		assertEquals(List.of(REFUSES.reason()), result.skippedReasons().get("Number"));
		assertFalse(result.needsAnotherPass());
		assertEquals(1, result.fixCount());
	}

	@Test
	public void testRewrittenSpanKeepsTheWiderOfTwoSpansFromOneLine() {
		final var calls = new ArrayList<Integer>();
		final var result = CheckstyleFixAction.applyFixes(
				new ArrayList<>(List.of("a", "b", "c", "d", "e", "ffffffffff")),
				new ArrayList<>(List.of(
						createEventWithColumn(6, 10, Object.class),
						createEventWithColumn(5, 1, Number.class),
						createEventWithColumn(3, 1, Integer.class)
				)),
				Map.of(
						"java.lang.Object",
						(l, i, c) -> new FixResult(1, 2, List.of("x", "y")),
						"java.lang.Number",
						(l, i, c) -> new FixResult(1, 1, List.of("w")),
						"java.lang.Integer",
						(l, i, c) -> {
							calls.add(i);
							return REFUSES;
						}
				),
				Map.of()
		);
		assertEquals(List.of(), calls);
		assertEquals(2, result.fixCount());
		assertEquals(List.of(SkipMessages.FIX_SUPPRESSED), result.skippedReasons().get("Integer"));
		assertTrue(result.needsAnotherPass());
	}

	@Test
	public void testRewrittenSpanLeavesLineAboveOpen() {
		final var lines = new ArrayList<>(List.of("a", "b", "c", "d"));
		final var result = CheckstyleFixAction.applyFixes(
				lines,
				new ArrayList<>(List.of(
						createEventWithColumn(4, 1, Object.class), createEventWithColumn(1, 1, Number.class)
				)),
				Map.of(
						"java.lang.Object", (l, i, c) -> new FixResult(1, 3, List.of("x", "y", "z")),
						"java.lang.Number", (l, i, c) -> new FixResult(0, 0, List.of("top"))
				),
				Map.of()
		);
		assertEquals(2, result.fixCount());
		assertEquals(List.of("top", "x", "y", "z"), lines);
		assertFalse(result.needsAnotherPass());
	}

	@Test
	public void testRewrittenSpanLineCountChangeBelowItsEventLeavesLinesAboveOpen() {
		final var lines = new ArrayList<>(List.of("a", "b", "c", "d"));
		final var result = CheckstyleFixAction.applyFixes(
				lines,
				new ArrayList<>(List.of(
						createEventWithColumn(2, 1, Object.class), createEventWithColumn(1, 1, Number.class)
				)),
				Map.of(
						"java.lang.Object", (l, i, c) -> new FixResult(3, 3, List.of("d", "d2")),
						"java.lang.Number", (l, i, c) -> new FixResult(0, 0, List.of("top"))
				),
				Map.of()
		);
		assertEquals(2, result.fixCount());
		assertEquals(List.of("top", "b", "c", "d", "d2"), lines);
		assertFalse(result.needsAnotherPass());
	}

	@Test
	public void testRewrittenSpanLineCountChangeEndingOnTheLineAboveSuppresses() {
		final var calls = new ArrayList<Integer>();
		final var result = CheckstyleFixAction.applyFixes(
				new ArrayList<>(List.of("a", "b", "c", "d", "e")),
				new ArrayList<>(List.of(
						createEventWithColumn(5, 1, Object.class), createEventWithColumn(3, 1, Number.class)
				)),
				Map.of(
						"java.lang.Object",
						(l, i, c) -> new FixResult(0, 3, List.of("w", "x")),
						"java.lang.Number",
						(l, i, c) -> {
							calls.add(i);
							return REFUSES;
						}
				),
				Map.of()
		);
		assertEquals(List.of(), calls);
		assertEquals(1, result.fixCount());
		assertEquals(List.of(SkipMessages.FIX_SUPPRESSED), result.skippedReasons().get("Number"));
		assertTrue(result.needsAnotherPass());
	}

	@Test
	public void testRewrittenSpanLineCountChangeLeavesLineAboveItsStartOpen() {
		final var lines = new ArrayList<>(List.of("a", "b", "c", "d", "e"));
		final var result = CheckstyleFixAction.applyFixes(
				lines,
				new ArrayList<>(List.of(
						createEventWithColumn(5, 1, Object.class), createEventWithColumn(1, 1, Number.class)
				)),
				Map.of(
						"java.lang.Object", (l, i, c) -> new FixResult(1, 1, List.of("x", "y")),
						"java.lang.Number", (l, i, c) -> new FixResult(0, 0, List.of("top"))
				),
				Map.of()
		);
		assertEquals(2, result.fixCount());
		assertEquals(List.of("top", "x", "y", "c", "d", "e"), lines);
		assertFalse(result.needsAnotherPass());
	}

	@Test
	public void testRewrittenSpanStalesEventsOwnLineEvenWithItsTextIntact() {
		final var calls = new ArrayList<Integer>();
		final var result = CheckstyleFixAction.applyFixes(
				new ArrayList<>(List.of("a", "b", "c", "dddddddddd")),
				new ArrayList<>(List.of(
						createEventWithColumn(4, 10, Object.class), createEventWithColumn(4, 5, Object.class)
				)),
				Map.of(
						"java.lang.Object",
						(l, i, c) -> {
							calls.add(c);
							return new FixResult(1, 3, List.of("x", "y", "dddddddddx"));
						}
				),
				Map.of()
		);
		assertEquals(List.of(9), calls);
		assertEquals(1, result.fixCount());
		assertEquals(List.of(SkipMessages.FIX_SUPPRESSED), result.skippedReasons().get("Object"));
		assertTrue(result.needsAnotherPass());
	}

	@Test
	public void testRewrittenSpanSuppressesEventInside() {
		final var calls = new ArrayList<Integer>();
		final var result = CheckstyleFixAction.applyFixes(
				new ArrayList<>(List.of("a", "b", "c", "d")),
				new ArrayList<>(List.of(
						createEventWithColumn(4, 1, Object.class), createEventWithColumn(3, 1, Number.class)
				)),
				Map.of(
						"java.lang.Object",
						(l, i, c) -> new FixResult(1, 3, List.of("x", "y", "z")),
						"java.lang.Number",
						(l, i, c) -> {
							calls.add(i);
							return REFUSES;
						}
				),
				Map.of()
		);
		assertEquals(List.of(), calls);
		assertEquals(1, result.fixCount());
		assertEquals(List.of(SkipMessages.FIX_SUPPRESSED), result.skippedReasons().get("Number"));
		assertTrue(result.needsAnotherPass());
	}

	@Test
	public void testRewrittenSpanSuppressesEventOnItsFirstLine() {
		final var calls = new ArrayList<Integer>();
		final var result = CheckstyleFixAction.applyFixes(
				new ArrayList<>(List.of("a", "b", "c", "d")),
				new ArrayList<>(List.of(
						createEventWithColumn(4, 1, Object.class), createEventWithColumn(2, 1, Number.class)
				)),
				Map.of(
						"java.lang.Object",
						(l, i, c) -> new FixResult(1, 3, List.of("x", "y", "z")),
						"java.lang.Number",
						(l, i, c) -> {
							calls.add(i);
							return REFUSES;
						}
				),
				Map.of()
		);
		assertEquals(List.of(), calls);
		assertEquals(1, result.fixCount());
		assertEquals(List.of(SkipMessages.FIX_SUPPRESSED), result.skippedReasons().get("Number"));
		assertTrue(result.needsAnotherPass());
	}

	@Test
	public void testRewrittenSpanSuppressesEventsOnOwnLineWhoseTextChanged() {
		final var calls = new ArrayList<Integer>();
		final var result = CheckstyleFixAction.applyFixes(
				new ArrayList<>(List.of("a", "b", "c", "dddddddddd")),
				new ArrayList<>(List.of(
						createEventWithColumn(4, 10, Object.class), createEventWithColumn(4, 5, Number.class)
				)),
				Map.of(
						"java.lang.Object",
						(l, i, c) -> new FixResult(1, 3, List.of("x", "y", "ddddx")),
						"java.lang.Number",
						(l, i, c) -> {
							calls.add(i);
							return REFUSES;
						}
				),
				Map.of()
		);
		assertEquals(List.of(), calls);
		assertEquals(1, result.fixCount());
		assertEquals(List.of(SkipMessages.FIX_SUPPRESSED), result.skippedReasons().get("Number"));
		assertTrue(result.needsAnotherPass());
	}

	@Test
	public void testRoundTripThroughCheckstyleTabExpansion() throws Exception {
		final var source = "class Test {\n\t\tlong x = 0l;\n}\n";
		final var violations = BaseCheckTest.runCheckInline(UpperEllCheck.class, source);
		assertEquals(1, violations.size());
		final var event = violations.getFirst();
		final var line = source.split("\n", -1)[event.getLine() - 1];
		assertEquals(
				line.indexOf("0l"),
				CheckstyleFixAction.tabColumnToCodePointColumn(line, event.getColumn() - 1)
		);
	}

	@Test
	public void testSameLineEventAheadOfChangeAfterSupplementaryCharacterRuns() {
		final var wide = new String(Character.toChars(0x1D465));
		final var line = "String s = \"" + wide + "\"; int b = 0;";
		final var calls = new ArrayList<Integer>();
		final var result = CheckstyleFixAction.applyFixes(
				new ArrayList<>(List.of(line)),
				new ArrayList<>(List.of(
						createEventWithColumn(1, 21, Object.class), createEventWithColumn(1, 19, Object.class)
				)),
				Map.of(
						"java.lang.Object",
						(l, i, c) -> {
							calls.add(c);
							return c == 21
									? new FixResult(0, 0, List.of("String s = \"" + wide + "\"; intb = 0;"))
									: REFUSES;
						}
				),
				Map.of()
		);
		// the fixer receives char indexes, one past the code-point columns once past the wide char
		assertEquals(List.of(21, 19), calls);
		assertEquals(1, result.fixCount());
		assertFalse(result.needsAnotherPass());
	}

	@Test
	public void testSameLineEventAheadOfChangeRuns() {
		final var calls = new ArrayList<Integer>();
		final var result = CheckstyleFixAction.applyFixes(
				new ArrayList<>(List.of("this.a, this.b")),
				new ArrayList<>(List.of(
						createEventWithColumn(1, 13, Object.class), createEventWithColumn(1, 8, Object.class)
				)),
				Map.of(
						"java.lang.Object",
						(l, i, c) -> {
							calls.add(c);
							return c == 12 ? new FixResult(0, 0, List.of("this.a, b")) : REFUSES;
						}
				),
				Map.of()
		);
		assertEquals(List.of(12, 7), calls);
		assertEquals(1, result.fixCount());
		assertFalse(result.needsAnotherPass());
	}

	@Test
	public void testSameLineEventAtChangeIsStale() {
		final var calls = new ArrayList<Integer>();
		final var result = CheckstyleFixAction.applyFixes(
				new ArrayList<>(List.of("this.a, this.b")),
				new ArrayList<>(List.of(
						createEventWithColumn(1, 13, Object.class), createEventWithColumn(1, 9, Object.class)
				)),
				Map.of(
						"java.lang.Object",
						(l, i, c) -> {
							calls.add(c);
							return c == 12 ? new FixResult(0, 0, List.of("this.a, b")) : REFUSES;
						}
				),
				Map.of()
		);
		assertEquals(List.of(12), calls);
		assertEquals(List.of(SkipMessages.FIX_SUPPRESSED), result.skippedReasons().get("Object"));
		assertEquals(1, result.fixCount());
		assertTrue(result.needsAnotherPass());
	}

	@Test
	public void testSameLineEventColumnPastEndKeptOpenByAppend() {
		final var calls = new ArrayList<Integer>();
		final var result = CheckstyleFixAction.applyFixes(
				new ArrayList<>(List.of("int a;")),
				new ArrayList<>(List.of(
						createEventWithColumn(1, 50, Object.class), createEventWithColumn(1, 5, Object.class)
				)),
				Map.of(
						"java.lang.Object",
						(l, i, c) -> {
							calls.add(c);
							return c > 5 ? new FixResult(0, 0, List.of("int a; // x")) : REFUSES;
						}
				),
				Map.of()
		);
		assertEquals(List.of(6, 4), calls);
		assertFalse(result.needsAnotherPass());
		assertEquals(1, result.fixCount());
	}

	@Test
	public void testSameLineEventColumnPastEndOnSupplementaryLineKeptOpen() {
		final var line = "int " + new String(Character.toChars(0x1D465)) + ";";
		final var calls = new ArrayList<Integer>();
		final var result = CheckstyleFixAction.applyFixes(
				new ArrayList<>(List.of(line)),
				new ArrayList<>(List.of(
						createEventWithColumn(1, 50, Object.class), createEventWithColumn(1, 5, Object.class)
				)),
				Map.of(
						"java.lang.Object",
						(l, i, c) -> {
							calls.add(c);
							return c > 5 ? new FixResult(0, 0, List.of(line + " // x")) : REFUSES;
						}
				),
				Map.of()
		);
		assertEquals(List.of(7, 4), calls);
		assertEquals(1, result.fixCount());
		assertFalse(result.needsAnotherPass());
	}

	@Test
	public void testSameLineEventColumnPastEndStaleOnAnyEdit() {
		final var result = CheckstyleFixAction.applyFixes(
				new ArrayList<>(List.of("int a;")),
				new ArrayList<>(List.of(
						createEventWithColumn(1, 50, Object.class), createEventWithColumn(1, 5, Number.class)
				)),
				Map.of(
						"java.lang.Object",
						(l, i, c) -> new FixResult(0, 0, List.of("int b;")),
						"java.lang.Number",
						(l, i, c) -> REFUSES
				),
				Map.of()
		);
		assertEquals(List.of(SkipMessages.FIX_SUPPRESSED), result.skippedReasons().get("Number"));
		assertTrue(result.needsAnotherPass());
		assertEquals(1, result.fixCount());
	}

	@Test
	public void testSameLineEventRunsAfterInsertBelow() {
		final var calls = new ArrayList<Integer>();
		final var result = CheckstyleFixAction.applyFixes(
				new ArrayList<>(List.of("a", "bbbbbbbbbb", "c")),
				new ArrayList<>(List.of(
						createEventWithColumn(2, 10, Object.class), createEventWithColumn(2, 5, Number.class)
				)),
				Map.of(
						"java.lang.Object",
						(l, i, c) -> new FixResult(2, 1, List.of("inserted")),
						"java.lang.Number",
						(l, i, c) -> {
							calls.add(i);
							return REFUSES;
						}
				),
				Map.of()
		);
		assertEquals(List.of(1), calls);
		assertFalse(result.needsAnotherPass());
		assertEquals(1, result.fixCount());
	}

	@Test
	public void testSameLineEventStaleAfterChangeAheadOfSupplementaryCharacter() {
		final var wide = new String(Character.toChars(0x1D465));
		final var line = "String s = \"" + wide + "\"; int b = 0;";
		final var calls = new ArrayList<Integer>();
		final var result = CheckstyleFixAction.applyFixes(
				new ArrayList<>(List.of(line)),
				new ArrayList<>(List.of(
						createEventWithColumn(1, 21, Object.class), createEventWithColumn(1, 20, Object.class)
				)),
				Map.of(
						"java.lang.Object",
						(l, i, c) -> {
							calls.add(c);
							return c == 21
									? new FixResult(0, 0, List.of("String s = \"" + wide + "\"; intb = 0;"))
									: REFUSES;
						}
				),
				Map.of()
		);
		// the space the fix removed is code point 19 but char 20, the first char that changed
		assertEquals(List.of(21), calls);
		assertEquals(List.of(SkipMessages.FIX_SUPPRESSED), result.skippedReasons().get("Object"));
		assertEquals(1, result.fixCount());
		assertTrue(result.needsAnotherPass());
	}

	@Test
	public void testSameLineEventStaleWhenIndentChanges() {
		final var result = CheckstyleFixAction.applyFixes(
				new ArrayList<>(List.of("\t\tint a = 0, b = 0;")),
				new ArrayList<>(List.of(
						createEventWithColumn(1, 20, Object.class), createEventWithColumn(1, 13, Number.class)
				)),
				Map.of(
						"java.lang.Object",
						(l, i, c) -> new FixResult(0, 0, List.of("\tint a = 0, b;")),
						"java.lang.Number",
						(l, i, c) -> REFUSES
				),
				Map.of()
		);
		assertEquals(List.of(SkipMessages.FIX_SUPPRESSED), result.skippedReasons().get("Number"));
		assertTrue(result.needsAnotherPass());
		assertEquals(1, result.fixCount());
	}

	@Test
	public void testSameLineEventTabIndentedTextKept() {
		final var result = CheckstyleFixAction.applyFixes(
				new ArrayList<>(List.of("\t\tint a = 0, b = 0;")),
				new ArrayList<>(List.of(
						createEventWithColumn(1, 20, Object.class), createEventWithColumn(1, 13, Object.class)
				)),
				Map.of(
						"java.lang.Object",
						(l, i, c) -> c == 13 ? new FixResult(0, 0, List.of("\t\tint a = 0, b;")) : REFUSES
				),
				Map.of()
		);
		assertEquals(List.of(REFUSES.reason()), result.skippedReasons().get("Object"));
		assertFalse(result.needsAnotherPass());
		assertEquals(1, result.fixCount());
	}

	@Test
	public void testSameLineMultiLineFixAfterInPlaceOneStalesEveryLaterEvent() {
		final var calls = new ArrayList<Integer>();
		final var result = CheckstyleFixAction.applyFixes(
				new ArrayList<>(List.of("aaaaaaaaaaaa")),
				new ArrayList<>(List.of(
						createEventWithColumn(1, 12, Object.class),
						createEventWithColumn(1, 9, Object.class),
						createEventWithColumn(1, 3, Object.class)
				)),
				Map.of(
						"java.lang.Object",
						(l, i, c) -> {
							calls.add(c);
							return c == 11
									? new FixResult(0, 0, List.of("aaaaaaaaaaaX"))
									: new FixResult(0, 0, List.of("aaaaaaaaaaaX", "next"));
						}
				),
				Map.of()
		);
		assertEquals(List.of(11, 8), calls);
		assertEquals(2, result.fixCount());
		assertEquals(List.of(SkipMessages.FIX_SUPPRESSED), result.skippedReasons().get("Object"));
		assertTrue(result.needsAnotherPass());
	}

	@Test
	public void testSameLineOtherCheckEventAheadOfChangeIsStale() {
		final var result = CheckstyleFixAction.applyFixes(
				new ArrayList<>(List.of("this.a, this.b")),
				new ArrayList<>(List.of(
						createEventWithColumn(1, 13, Object.class), createEventWithColumn(1, 8, Number.class)
				)),
				Map.of(
						"java.lang.Object",
						(l, i, c) -> new FixResult(0, 0, List.of("this.a, b")),
						"java.lang.Number",
						(l, i, c) -> REFUSES
				),
				Map.of()
		);
		assertEquals(List.of(SkipMessages.FIX_SUPPRESSED), result.skippedReasons().get("Number"));
		assertEquals(1, result.fixCount());
		assertTrue(result.needsAnotherPass());
	}

	@Test
	public void testSameLineOtherCheckEventStaleAfterTwoInPlaceFixes() {
		final var result = CheckstyleFixAction.applyFixes(
				new ArrayList<>(List.of("aaaaaaaaaaaa")),
				new ArrayList<>(List.of(
						createEventWithColumn(1, 12, Object.class),
						createEventWithColumn(1, 9, Object.class),
						createEventWithColumn(1, 3, Number.class)
				)),
				Map.of(
						"java.lang.Object",
						(l, i, c) -> c == 11 ? new FixResult(0, 0, List.of("aaaaaaaaaaaY")) : new FixResult(0, 0, List.of("aaaaaaaaXaaY")),
						"java.lang.Number",
						(l, i, c) -> REFUSES
				),
				Map.of()
		);
		assertEquals(List.of(SkipMessages.FIX_SUPPRESSED), result.skippedReasons().get("Number"));
		assertEquals(2, result.fixCount());
		assertTrue(result.needsAnotherPass());
	}

	@Test
	public void testSameLineSecondInPlaceFixMovesStaleFrom() {
		final var calls = new ArrayList<Integer>();
		final var result = CheckstyleFixAction.applyFixes(
				new ArrayList<>(List.of("aaaaaaaaaaaa")),
				new ArrayList<>(List.of(
						createEventWithColumn(1, 12, Object.class),
						createEventWithColumn(1, 9, Object.class),
						createEventWithColumn(1, 6, Object.class),
						createEventWithColumn(1, 3, Object.class)
				)),
				Map.of(
						"java.lang.Object",
						(l, i, c) -> {
							calls.add(c);
							return switch (c) {
								case 8 -> new FixResult(0, 0, List.of("aaaXaaaaaaaY"));
								case 11 -> new FixResult(0, 0, List.of("aaaaaaaaaaaY"));
								default -> REFUSES;
							};
						}
				),
				Map.of()
		);
		// the second fix changed char 3, so the event at char 5 points into new text while char 2 does not
		assertEquals(List.of(11, 8, 2), calls);
		assertEquals(2, result.fixCount());
		assertTrue(result.needsAnotherPass());
	}

	/**
	 * Every module of the shipped config and of the test-resources one whose check takes
	 * {@code property} is handed it, fixable or not, but those that only inherit its setter and gate
	 * nothing on it ({@link #UNGATED_INHERITORS}), which neither config hands it.
	 */
	@ParameterizedTest
	@ValueSource(strings = {"javaRelease", "minSdk"})
	public void testShippedConfigsHandEveryGatedCheckItsVersion(@Nonnull String property) throws Exception {
		final var setter = "set" + Character.toUpperCase(property.charAt(0)) + property.substring(1);
		for (var config : List.of(
				shippedConfig(null),
				ConfigurationLoader.loadConfiguration(
						"config/checkstyle/checkstyle-test-resources.xml",
						name -> "",
						ConfigurationLoader.IgnoredModulesOptions.EXECUTE
				)
		)) {
			final var expected = new HashSet<String>();
			for (var module : moduleNames(config)) {
				if (!module.startsWith("com.etk2000.checkstyle.")
						|| UNGATED_INHERITORS.get(property).contains(module.substring(module.lastIndexOf('.') + 1)))
					continue;
				if (Stream.of(Class.forName(module).getMethods()).anyMatch(method -> method.getName().equals(setter)))
					expected.add(module);
			}
			assertEquals(expected, valuesByModule(config, property).keySet());
		}
	}

	@Test
	public void testSkippedMiddleEventDoesNotStaleTheLine() {
		final var calls = new ArrayList<Integer>();
		final var result = CheckstyleFixAction.applyFixes(
				new ArrayList<>(List.of("bbbbbbbbbbbb")),
				new ArrayList<>(List.of(
						createEventWithColumn(1, 12, Object.class),
						createEventWithColumn(1, 8, Object.class),
						createEventWithColumn(1, 5, Object.class)
				)),
				Map.of(
						"java.lang.Object",
						(l, i, c) -> {
							calls.add(c);
							return c == 11 ? new FixResult(0, 0, List.of("bbbbbbbbbbbx")) : REFUSES;
						}
				),
				Map.of()
		);
		assertEquals(List.of(11, 7, 4), calls);
		assertEquals(1, result.fixCount());
		assertFalse(result.needsAnotherPass());
	}

	@Test
	public void testStaleLineDoesNotLeakToLineAbove() {
		final var calls = new ArrayList<Integer>();
		final var result = CheckstyleFixAction.applyFixes(
				new ArrayList<>(List.of("a", "bbbbbbbbbb")),
				new ArrayList<>(List.of(
						createEventWithColumn(2, 10, Object.class),
						createEventWithColumn(2, 5, Number.class),
						createEventWithColumn(1, 1, Integer.class)
				)),
				Map.of(
						"java.lang.Object",
						(l, i, c) -> new FixResult(1, 1, List.of("x")),
						"java.lang.Number",
						(l, i, c) -> REFUSES,
						"java.lang.Integer",
						(l, i, c) -> {
							calls.add(i);
							return REFUSES;
						}
				),
				Map.of()
		);
		assertEquals(List.of(0), calls);
		assertEquals(1, result.fixCount());
		assertTrue(result.needsAnotherPass());
	}

	@Test
	public void testStaleLineMovesToTheNextFixedLineWithItsOwnCheck() {
		final var calls = new ArrayList<Integer>();
		final var result = CheckstyleFixAction.applyFixes(
				new ArrayList<>(List.of("aaaaaaaaaa", "bbbbbbbbbb")),
				new ArrayList<>(List.of(
						createEventWithColumn(2, 10, Object.class),
						createEventWithColumn(1, 10, Number.class),
						createEventWithColumn(1, 5, Object.class)
				)),
				Map.of(
						"java.lang.Object",
						(l, i, c) -> {
							calls.add(i);
							return i == 1 ? new FixResult(1, 1, List.of("bbbbbbbbbX")) : REFUSES;
						},
						"java.lang.Number",
						(l, i, c) -> new FixResult(0, 0, List.of("aaaaaaaaaX"))
				),
				Map.of()
		);
		assertEquals(List.of(1), calls);
		assertEquals(List.of(SkipMessages.FIX_SUPPRESSED), result.skippedReasons().get("Object"));
		assertEquals(2, result.fixCount());
		assertTrue(result.needsAnotherPass());
	}

	@Test
	public void testStaleLineSuppressesEveryLaterEventOnIt() {
		final var result = CheckstyleFixAction.applyFixes(
				new ArrayList<>(List.of("bbbbbbbbbbbb")),
				new ArrayList<>(List.of(
						createEventWithColumn(1, 12, Object.class),
						createEventWithColumn(1, 8, Number.class),
						createEventWithColumn(1, 5, Integer.class)
				)),
				Map.of(
						"java.lang.Object", (l, i, c) -> new FixResult(0, 0, List.of("x")),
						"java.lang.Number", (l, i, c) -> REFUSES,
						"java.lang.Integer", (l, i, c) -> REFUSES
				),
				Map.of()
		);
		assertEquals(List.of(SkipMessages.FIX_SUPPRESSED), result.skippedReasons().get("Number"));
		assertEquals(List.of(SkipMessages.FIX_SUPPRESSED), result.skippedReasons().get("Integer"));
		assertEquals(1, result.fixCount());
		assertTrue(result.needsAnotherPass());
	}

	@Test
	public void testStaleSkipDefersUnusedImportsDelete() {
		final var lines = new ArrayList<>(List.of("import java.util.List;", "bbbbbbbbbb"));
		final var result = CheckstyleFixAction.applyFixes(
				lines,
				new ArrayList<>(List.of(
						createEventWithColumn(2, 10, Object.class),
						createEventWithColumn(2, 5, Number.class),
						createEventWithColumn(1, 1, UnusedImportsCheck.class)
				)),
				Map.of(
						"java.lang.Object", (l, i, c) -> new FixResult(1, 1, List.of("x")),
						"java.lang.Number", (l, i, c) -> REFUSES,
						UnusedImportsCheck.class.getName(), new UnusedImportsFixer()
				),
				Map.of()
		);
		assertEquals(List.of("import java.util.List;", "x"), lines);
		assertEquals(List.of(SkipMessages.FIX_SUPPRESSED), result.skippedReasons().get("UnusedImportsCheck"));
		assertTrue(result.needsAnotherPass());
		assertEquals(1, result.fixCount());
	}

	@MethodSource("statementSplitOrders")
	@ParameterizedTest(name = "{0}")
	public void testStatementSplitRunsAfterEveryOtherEvent(
			@Nonnull String name,
			int otherLine,
			int otherColumn,
			@Nonnull FixAttempt otherAttempt,
			int splitLine,
			int splitColumn,
			boolean splitRuns
	) {
		final var calls = new ArrayList<String>();
		final var result = CheckstyleFixAction.applyFixes(
				new ArrayList<>(List.of("a", "bbbbbbbb", "c", "d")),
				new ArrayList<>(List.of(
						createEventWithColumn(splitLine, splitColumn, OneStatementPerLineCheck.class),
						createEventWithColumn(otherLine, otherColumn, Object.class)
				)),
				Map.of(
						OneStatementPerLineCheck.class.getName(),
						(l, i, c) -> {
							calls.add("split");
							return REFUSES;
						},
						"java.lang.Object",
						(l, i, c) -> {
							calls.add("other");
							return otherAttempt;
						}
				),
				Map.of()
		);
		assertEquals(splitRuns ? List.of("other", "split") : List.of("other"), calls);
		assertEquals(
				List.of(splitRuns ? REFUSES.reason() : SkipMessages.FIX_SUPPRESSED),
				result.skippedReasons().get("OneStatementPerLineCheck")
		);
		assertEquals(!splitRuns, result.needsAnotherPass());
	}

	@Test
	public void testSuppressedLineDefersUnusedImportsDelete() {
		final var lines = new ArrayList<>(List.of("import java.util.List;", "a", "b", "c"));
		final var result = CheckstyleFixAction.applyFixes(
				lines,
				new ArrayList<>(List.of(
						createEventWithColumn(4, 10, Object.class),
						createEventWithColumn(4, 5, Number.class),
						createEventWithColumn(1, 1, UnusedImportsCheck.class)
				)),
				Map.of(
						"java.lang.Object", (l, i, c) -> new FixResult(3, 3, List.of()),
						"java.lang.Number", (l, i, c) -> REFUSES,
						UnusedImportsCheck.class.getName(), new UnusedImportsFixer()
				),
				Map.of()
		);
		assertEquals(List.of("import java.util.List;", "a", "b"), lines);
		assertEquals(List.of(SkipMessages.FIX_SUPPRESSED), result.skippedReasons().get("Number"));
		assertEquals(List.of(SkipMessages.FIX_SUPPRESSED), result.skippedReasons().get("UnusedImportsCheck"));
		assertTrue(result.needsAnotherPass());
		assertEquals(1, result.fixCount());
	}

	@Test
	public void testSuppressedLineDeleterOnShiftedCodeDefers() {
		final var lines = new ArrayList<>(List.of("import a.B;", "class T {}"));
		final var result = CheckstyleFixAction.applyFixes(
				lines,
				new ArrayList<>(List.of(
						createEventWithColumn(1, 2, RedundantImportCheck.class),
						createEventWithColumn(1, 1, UnusedImportsCheck.class)
				)),
				Map.of(
						RedundantImportCheck.class.getName(),
						new DeleteLineFixer(),
						UnusedImportsCheck.class.getName(),
						new UnusedImportsFixer()
				),
				Map.of()
		);
		assertEquals(List.of("class T {}"), lines);
		assertEquals(List.of(SkipMessages.FIX_SUPPRESSED), result.skippedReasons().get("UnusedImportsCheck"));
		assertTrue(result.needsAnotherPass());
		assertEquals(1, result.fixCount());
	}

	@Test
	public void testSuppressedLineDeleterOnShiftedWhitespaceLineDefers() {
		final var lines = new ArrayList<>(List.of("import a.B;", "\t", "class T {}"));
		final var result = CheckstyleFixAction.applyFixes(
				lines,
				new ArrayList<>(List.of(
						createEventWithColumn(1, 2, RedundantImportCheck.class),
						createEventWithColumn(1, 1, UnusedImportsCheck.class)
				)),
				Map.of(
						RedundantImportCheck.class.getName(),
						new DeleteLineFixer(),
						UnusedImportsCheck.class.getName(),
						new UnusedImportsFixer()
				),
				Map.of()
		);
		assertEquals(List.of("\t", "class T {}"), lines);
		assertEquals(List.of(SkipMessages.FIX_SUPPRESSED), result.skippedReasons().get("UnusedImportsCheck"));
		assertTrue(result.needsAnotherPass());
		assertEquals(1, result.fixCount());
	}

	@Test
	public void testSuppressedLineDoesNotFireOnSingleLineInPlaceRewrite() {
		final var event1 = createEventWithColumn(2, 10, Object.class);
		final var event2 = createEventWithColumn(2, 5, Object.class);
		final var lines = new ArrayList<>(List.of("a", "bbbbbbbbbb", "c"));
		final CheckstyleFixer rewriteFixer =
				(l, i, c) -> c == 9 ? new FixResult(1, 1, List.of("bbbbbbbbbreplaced")) : REFUSES;
		final var result = CheckstyleFixAction.applyFixes(
				lines,
				new ArrayList<>(List.of(event1, event2)),
				Map.of("java.lang.Object", rewriteFixer),
				Map.of()
		);
		assertEquals(1, result.fixCount());
		assertTrue(result.skippedReasons().getOrDefault("Object", List.of()).contains(REFUSES.reason()));
		assertFalse(result.needsAnotherPass());
	}

	@Test
	public void testSuppressedLineFiresOnPureDeleteSameLine() {
		final var event1 = createEventWithColumn(3, 10, Object.class);
		final var event2 = createEventWithColumn(3, 5, Number.class);
		final var lines = new ArrayList<>(List.of("a", "b", "c", "d"));
		final CheckstyleFixer deleteFixer = (l, i, c) -> new FixResult(2, 2, List.of());
		final CheckstyleFixer refusingFixer = (l, i, c) -> REFUSES;
		final var result = CheckstyleFixAction.applyFixes(
				lines,
				new ArrayList<>(List.of(event1, event2)),
				Map.of("java.lang.Object", deleteFixer, "java.lang.Number", refusingFixer),
				Map.of()
		);
		assertEquals(1, result.fixCount());
		assertTrue(result.skippedReasons().getOrDefault("Number", List.of()).contains(SkipMessages.FIX_SUPPRESSED));
		assertTrue(result.needsAnotherPass());
	}

	@Test
	public void testSuppressedLineFiresWhenLineIndexPastReplacementRange() {
		final var event1 = createEventWithColumn(5, 10, Object.class);
		final var event2 = createEventWithColumn(5, 5, Number.class);
		final var lines = new ArrayList<>(List.of("a", "b", "c", "d", "e"));
		final CheckstyleFixer shrinkFixer = (l, i, c) -> new FixResult(1, 4, List.of("x", "y"));
		final CheckstyleFixer refusingFixer = (l, i, c) -> REFUSES;
		final var result = CheckstyleFixAction.applyFixes(
				lines,
				new ArrayList<>(List.of(event1, event2)),
				Map.of("java.lang.Object", shrinkFixer, "java.lang.Number", refusingFixer),
				Map.of()
		);
		assertEquals(1, result.fixCount());
		assertTrue(result.skippedReasons().getOrDefault("Number", List.of()).contains(SkipMessages.FIX_SUPPRESSED));
		assertTrue(result.needsAnotherPass());
	}

	@Test
	public void testSuppressedLineNonDeleterOnShiftedBlankDefers() {
		final var lines = new ArrayList<>(List.of("import a.B;", "", "class T {}"));
		final var result = CheckstyleFixAction.applyFixes(
				lines,
				new ArrayList<>(List.of(
						createEventWithColumn(1, 2, RedundantImportCheck.class),
						createEventWithColumn(1, 1, Number.class)
				)),
				Map.of(
						RedundantImportCheck.class.getName(),
						new DeleteLineFixer(),
						"java.lang.Number",
						(l, i, c) -> REFUSES
				),
				Map.of()
		);
		assertEquals(List.of(SkipMessages.FIX_SUPPRESSED), result.skippedReasons().get("Number"));
		assertTrue(result.needsAnotherPass());
		assertEquals(1, result.fixCount());
	}

	@Test
	public void testSuppressedLinePassThroughBlankBelowIsDouble() {
		final var lines = new ArrayList<>(List.of("package p;", "import java.lang.String;", "", "", "class T {}"));
		final var result = CheckstyleFixAction.applyFixes(
				lines,
				new ArrayList<>(List.of(
						createEventWithColumn(2, 2, UnusedImportsCheck.class),
						createEventWithColumn(2, 1, RedundantImportCheck.class)
				)),
				Map.of(
						RedundantImportCheck.class.getName(),
						new DeleteLineFixer(),
						UnusedImportsCheck.class.getName(),
						new UnusedImportsFixer()
				),
				Map.of()
		);
		assertEquals(List.of("package p;", "", "class T {}"), lines);
		assertEquals(2, result.fixCount());
		assertFalse(result.needsAnotherPass());
	}

	@Test
	public void testSuppressedLinePassThroughDoesNotDefer() {
		final var lines = new ArrayList<>(List.of("import java.lang.String;", "", "class T {}"));
		final var result = CheckstyleFixAction.applyFixes(
				lines,
				new ArrayList<>(List.of(
						createEventWithColumn(1, 2, UnusedImportsCheck.class),
						createEventWithColumn(1, 1, RedundantImportCheck.class)
				)),
				Map.of(
						RedundantImportCheck.class.getName(),
						new DeleteLineFixer(),
						UnusedImportsCheck.class.getName(),
						new UnusedImportsFixer()
				),
				Map.of()
		);
		assertEquals(List.of("class T {}"), lines);
		assertEquals(2, result.fixCount());
		assertFalse(result.needsAnotherPass());
	}

	@Test
	public void testSuppressedLinePassThroughOnlyOnce() {
		final var lines = new ArrayList<>(List.of("import java.lang.String;", "", "", "class T {}"));
		final var result = CheckstyleFixAction.applyFixes(
				lines,
				new ArrayList<>(List.of(
						createEventWithColumn(1, 3, UnusedImportsCheck.class),
						createEventWithColumn(1, 2, RedundantImportCheck.class),
						createEventWithColumn(1, 1, Integer.class)
				)),
				Map.of(
						RedundantImportCheck.class.getName(), new DeleteLineFixer(),
						UnusedImportsCheck.class.getName(), new UnusedImportsFixer(),
						"java.lang.Integer", new DeleteLineFixer()
				),
				Map.of()
		);
		assertEquals(List.of("", "class T {}"), lines);
		assertEquals(List.of(SkipMessages.FIX_SUPPRESSED), result.skippedReasons().get("Integer"));
		assertTrue(result.needsAnotherPass());
		assertEquals(2, result.fixCount());
	}

	/** A lone blank the delete shifted up separates the imports from the class, so it stays. */
	@Test
	public void testSuppressedLinePassThroughSingleBlankDefers() {
		final var lines = new ArrayList<>(List.of("package p;", "import a.B;", "", "class T {}"));
		final var result = CheckstyleFixAction.applyFixes(
				lines,
				new ArrayList<>(List.of(
						createEventWithColumn(2, 2, RedundantImportCheck.class),
						createEventWithColumn(2, 1, UnusedImportsCheck.class)
				)),
				Map.of(
						RedundantImportCheck.class.getName(),
						new DeleteLineFixer(),
						UnusedImportsCheck.class.getName(),
						new UnusedImportsFixer()
				),
				Map.of()
		);
		assertEquals(List.of("package p;", "", "class T {}"), lines);
		assertEquals(List.of(SkipMessages.FIX_SUPPRESSED), result.skippedReasons().get("UnusedImportsCheck"));
		assertTrue(result.needsAnotherPass());
		assertEquals(1, result.fixCount());
	}

	@Test
	public void testTabColumnConversion() {
		assertEquals(0, CheckstyleFixAction.tabColumnToCodePointColumn("hello", 0));
		assertEquals(5, CheckstyleFixAction.tabColumnToCodePointColumn("hello", 5));
		assertEquals(1, CheckstyleFixAction.tabColumnToCodePointColumn("\thello", 4));
		assertEquals(2, CheckstyleFixAction.tabColumnToCodePointColumn("\t\thello", 8));
		assertEquals(6, CheckstyleFixAction.tabColumnToCodePointColumn("\thello world", 9));
	}

	@Test
	public void testTabColumnConversionBeyondLine() {
		assertEquals(5, CheckstyleFixAction.tabColumnToCodePointColumn("hello", 10));
	}

	@Test
	public void testTabColumnConversionMidLineTab() {
		assertEquals(3, CheckstyleFixAction.tabColumnToCodePointColumn("ab\tcd", 4));
		assertEquals(4, CheckstyleFixAction.tabColumnToCodePointColumn("ab\tcd", 5));
	}

	@Test
	public void testTabColumnConversionNoTabs() {
		assertEquals(0, CheckstyleFixAction.tabColumnToCodePointColumn("abcdef", 0));
		assertEquals(3, CheckstyleFixAction.tabColumnToCodePointColumn("abcdef", 3));
		assertEquals(6, CheckstyleFixAction.tabColumnToCodePointColumn("abcdef", 6));
	}

	@Test
	public void testTabColumnConversionTabAtStartColZero() {
		assertEquals(0, CheckstyleFixAction.tabColumnToCodePointColumn("\thello", 0));
		assertEquals(0, CheckstyleFixAction.tabColumnToCodePointColumn("\t", 0));
	}

	@Test
	public void testTabColumnConversionTabOnAlignmentBoundary() {
		assertEquals(5, CheckstyleFixAction.tabColumnToCodePointColumn("abcd\tef", 8));
		assertEquals(4, CheckstyleFixAction.tabColumnToCodePointColumn("abcd\tef", 4));
	}

	@Test
	public void testUnusedImportsDeleteRunsWithoutDeferredEvent() {
		final var lines = new ArrayList<>(List.of("import java.util.List;", "a", "b", "c"));
		final var result = CheckstyleFixAction.applyFixes(
				lines,
				new ArrayList<>(List.of(
						createEventWithColumn(4, 1, Object.class), createEventWithColumn(1, 1, UnusedImportsCheck.class)
				)),
				Map.of(
						"java.lang.Object", (l, i, c) -> new FixResult(1, 3, List.of("x", "y", "z")),
						UnusedImportsCheck.class.getName(), new UnusedImportsFixer()
				),
				Map.of()
		);
		assertEquals(2, result.fixCount());
		assertEquals(List.of("x", "y", "z"), lines);
		assertFalse(result.needsAnotherPass());
	}
}