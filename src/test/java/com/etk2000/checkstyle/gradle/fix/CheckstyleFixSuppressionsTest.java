package com.etk2000.checkstyle.gradle.fix;

import static com.etk2000.checkstyle.gradle.fix.FullPipelineRunner.PIPELINE_TOPIC;
import static com.etk2000.checkstyle.gradle.fix.FullPipelineRunner.TRAILING_WHITESPACE_CASE;
import static com.etk2000.checkstyle.gradle.fix.FullPipelineRunner.TRAILING_WHITESPACE_TOPIC;
import static com.etk2000.checkstyle.gradle.fix.FullPipelineRunner.pipelineSource;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etk2000.checkstyle.FieldSortingCheck;
import com.etk2000.checkstyle.TestResources;
import com.puppycrawl.tools.checkstyle.DefaultConfiguration;
import com.puppycrawl.tools.checkstyle.api.CheckstyleException;
import com.puppycrawl.tools.checkstyle.checks.UpperEllCheck;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * The fix pipeline honours the {@code suppressions.xml} in the config directory the way the
 * checkstyle task does. These runs leave a suppressed violation in place on purpose, so they live
 * apart from {@link CheckstyleFixIntegrationTest}, whose every test verifies a violation-free result.
 */
public class CheckstyleFixSuppressionsTest {
	record SuppressedRun(int fixed, @Nonnull String content) {}

	private static final String SUPPRESS_FIELD_SORTING = "<suppress checks=\"FieldSortingCheck\" files=\"Suppressed\\.java\" />";
	private static final String SUPPRESSED_JAVA = "Suppressed.java";
	private static final String UPPER_ELL = "do_execute_suppressed_upper_ell";

	@CheckReturnValue
	@Nonnull
	private static String fixed(@Nonnull String caseName) throws IOException, URISyntaxException {
		return String.join("\n", TestResources.loadCaseSlice(PIPELINE_TOPIC, caseName).fixedLines());
	}

	/** A {@code suppressions.xml} holding the one {@code suppress} element. */
	@CheckReturnValue
	@Nonnull
	private static String suppressions(@Nonnull String suppress) {
		return String.join(
				"\n",
				"<?xml version=\"1.0\"?>",
				"<!DOCTYPE suppressions PUBLIC \"-//Checkstyle//DTD SuppressionFilter Configuration 1.2//EN\" \"https://checkstyle.org/dtds/suppressions_1_2.dtd\">",
				"<suppressions>",
				suppress,
				"</suppressions>"
		);
	}

	@Nonnull
	@TempDir
	Path tempDir;

	/**
	 * Saves {@code source} as {@code Suppressed.java} and builds the checker config for a config
	 * directory holding {@code suppressionsXml} as its {@code suppressions.xml}, or no such file when
	 * it is null.
	 */
	@Nonnull
	private DefaultConfiguration configFor(@Nonnull String source, @Nullable String suppressionsXml) throws Exception {
		Files.writeString(tempDir.resolve(SUPPRESSED_JAVA), source);
		final var configDirectory = Files.createDirectories(tempDir.resolve("config"));
		if (suppressionsXml != null)
			Files.writeString(configDirectory.resolve("suppressions.xml"), suppressionsXml);
		return CheckstyleFixAction.createCheckerConfig(String.valueOf(Integer.MAX_VALUE), configDirectory.toFile());
	}

	@Test
	public void doExecuteClearsTheSuppressionPredicateAfterAPassThatFixes() throws Exception {
		final var suppressedDuringThePass = new AtomicBoolean();
		final CheckstyleFixer records = (lines, lineIndex, column) -> {
			suppressedDuringThePass.set(FixContext.isSuppressed(FieldSortingCheck.class, lineIndex + 1));
			return new FixResult(lineIndex, lineIndex, List.of(lines.get(lineIndex).replace("3000000000l", "3000000000L")));
		};
		final var config = configFor(pipelineSource(UPPER_ELL), suppressions(SUPPRESS_FIELD_SORTING));
		final var file = tempDir.resolve(SUPPRESSED_JAVA).toFile();
		final var fixers = Map.of(UpperEllCheck.class.getName(), records);
		assertEquals(1, CheckstyleFixAction.doExecute(config, false, List.of(file), new ArrayList<>(), fixers, Map.of())[1]);
		assertTrue(suppressedDuringThePass.get(), "the predicate answered false during the pass, so the clear below proves nothing");
		assertFalse(FixContext.isSuppressed(FieldSortingCheck.class, 1));
	}

	/**
	 * The predicate closes over the run's filters and the file being fixed, so a pass that throws
	 * must still drop it: a pooled worker thread outlives the run, and the next one to read it would
	 * answer from this file's suppressions.
	 */
	@Test
	public void doExecuteClearsTheSuppressionPredicateWhenAFixBreaksTheParse() throws Exception {
		final var suppressedDuringThePass = new AtomicBoolean();
		final CheckstyleFixer breaksTheParse = (lines, lineIndex, column) -> {
			suppressedDuringThePass.set(FixContext.isSuppressed(FieldSortingCheck.class, lineIndex + 1));
			return new FixResult(lineIndex, lineIndex, List.of("\tlong x = ("));
		};
		final var config = configFor(pipelineSource(UPPER_ELL), suppressions(SUPPRESS_FIELD_SORTING));
		final var file = tempDir.resolve(SUPPRESSED_JAVA).toFile();
		final var fixers = Map.of(UpperEllCheck.class.getName(), breaksTheParse);
		assertThrows(
				FixBrokeParseError.class,
				() -> CheckstyleFixAction.doExecute(config, false, List.of(file), new ArrayList<>(), fixers, Map.of())
		);
		assertTrue(suppressedDuringThePass.get(), "the predicate answered false during the pass, so the clear below proves nothing");
		assertFalse(FixContext.isSuppressed(FieldSortingCheck.class, 1));
	}

	@Test
	public void doExecuteFixesAFileSuppressionsXmlLeavesOut() throws Exception {
		final var xml = suppressions("<suppress checks=\"UpperEllCheck\" files=\"Other\\.java\" />");
		assertEquals(new SuppressedRun(1, fixed(UPPER_ELL)), fixUnderSuppressions(pipelineSource(UPPER_ELL), xml));
	}

	@Test
	public void doExecuteFixesAFileSuppressionsXmlPinsLinesInAnotherFile() throws Exception {
		final var xml = suppressions("<suppress checks=\"FieldSortingCheck\" files=\"Other\\.java\" lines=\"2\" />");
		assertEquals(new SuppressedRun(1, fixed(UPPER_ELL)), fixUnderSuppressions(pipelineSource(UPPER_ELL), xml));
	}

	@Test
	public void doExecuteFixesWithoutASuppressionsXml() throws Exception {
		assertEquals(new SuppressedRun(1, fixed(UPPER_ELL)), fixUnderSuppressions(pipelineSource(UPPER_ELL), null));
	}

	@Test
	public void doExecuteMergesInTheOrderWrittenWhereSuppressionsXmlSuppressesFieldSorting() throws Exception {
		final var run = fixUnderSuppressions(pipelineSource("field_consolidation_names_out_of_order"), suppressions(SUPPRESS_FIELD_SORTING));
		assertEquals(1, run.fixed());
		assertEquals(List.of("\tint zeta, alpha;"), run.content().lines().filter(line -> line.startsWith("\t")).toList());
	}

	/**
	 * A {@code suppress} element pinning lines or columns in the file, whichever check it names, stops
	 * covering what it covered once a fix adds, removes or moves a line, so no fixer runs on the file.
	 */
	@CsvSource(delimiter = '|', value = {
			"<suppress checks=\"FieldSortingCheck\" files=\"Suppressed\\.java\" lines=\"2\" />",
			"<suppress checks=\"FieldSortingCheck\" files=\"Suppressed\\.java\" columns=\"1\" />",
			"<suppress checks=\"FieldSortingCheck\" lines=\"2\" />",
			"<suppress id=\"NoTrailingWhitespace\" files=\"Suppressed\" lines=\"1-3\" />"
	})
	@ParameterizedTest
	public void doExecuteRefusesAFileSuppressionsXmlPinsPositionsIn(@Nonnull String suppress) throws Exception {
		final var config = configFor(pipelineSource(UPPER_ELL), suppressions(suppress));
		final var file = tempDir.resolve(SUPPRESSED_JAVA).toFile();
		final var lines = new ArrayList<>(FixerTestUtil.readSourceLines(file.toPath()));
		final var result = CheckstyleFixAction.applyFixes(
				lines,
				FullPipelineRunner.runChecks(file, String.valueOf(Integer.MAX_VALUE)),
				CheckstyleFixAction.FIXERS,
				CheckstyleFixAction.MODULE_ID_FIXERS,
				SuppressionPositions.read(config).pinsPositionsIn(file.getPath())
		);
		assertEquals(0, result.fixCount());
		assertEquals(Map.of("UpperEllCheck", List.of(SkipMessages.FIX_SUPPRESSIONS_POSITIONS)), result.skippedReasons());
		assertEquals(new SuppressedRun(0, pipelineSource(UPPER_ELL)), fixUnderSuppressions(pipelineSource(UPPER_ELL), suppressions(suppress)));
	}

	@Test
	public void doExecuteRefusesAMalformedSuppressionsXml() throws Exception {
		final var source = pipelineSource(UPPER_ELL);
		assertThrows(CheckstyleException.class, () -> fixUnderSuppressions(source, "<suppressions><suppress"));
	}

	@Test
	public void doExecuteSkipsACheckerModuleSuppressionsXmlSuppressesById() throws Exception {
		final var xml = suppressions("<suppress id=\"NoTrailingWhitespace\" files=\"Suppressed\\.java\" />");
		final var source = String.join("\n", FixerTestUtil.strippedSlice(TRAILING_WHITESPACE_TOPIC, TRAILING_WHITESPACE_CASE));
		assertEquals(new SuppressedRun(0, source), fixUnderSuppressions(source, xml));
	}

	@Test
	public void doExecuteSkipsAFileSuppressionsXmlSuppresses() throws Exception {
		final var xml = suppressions("<suppress checks=\"UpperEllCheck\" files=\"Suppressed\\.java\" />");
		final var source = pipelineSource(UPPER_ELL);
		assertEquals(new SuppressedRun(0, source), fixUnderSuppressions(source, xml));
	}

	/** Runs one fix pass over the file and config {@link #configFor} sets up. */
	@Nonnull
	private SuppressedRun fixUnderSuppressions(@Nonnull String source, @Nullable String suppressionsXml) throws Exception {
		final var config = configFor(source, suppressionsXml);
		final var file = tempDir.resolve(SUPPRESSED_JAVA).toFile();
		final var result = CheckstyleFixAction.doExecute(config, false, List.of(file));
		return new SuppressedRun(result[1], Files.readString(file.toPath()));
	}

	@Test
	public void readRefusesAMalformedSuppressionsXml() throws Exception {
		final var config = configFor(pipelineSource(UPPER_ELL), "<suppressions><suppress");
		final var thrown = assertThrows(CheckstyleException.class, () -> SuppressionPositions.read(config));
		assertTrue(thrown.getMessage().startsWith("Cannot read "));
	}
}