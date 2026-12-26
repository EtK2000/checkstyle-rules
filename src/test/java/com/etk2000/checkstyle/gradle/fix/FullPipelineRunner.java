package com.etk2000.checkstyle.gradle.fix;

import com.etk2000.checkstyle.CheckerCache;
import com.etk2000.checkstyle.TestResources;
import com.puppycrawl.tools.checkstyle.DefaultConfiguration;
import com.puppycrawl.tools.checkstyle.TreeWalker;
import com.puppycrawl.tools.checkstyle.api.AuditEvent;
import com.puppycrawl.tools.checkstyle.checks.imports.RedundantImportCheck;
import com.puppycrawl.tools.checkstyle.checks.imports.UnusedImportsCheck;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/**
 * Shared full-pipeline driver for integration-style tests. Delegates to
 * {@link CheckstyleFixAction#createCheckerConfig} so the test path exercises
 * the same Checkstyle configuration that the production fix task uses.
 */
public final class FullPipelineRunner {
	/**
	 * {@code residualFixCount} is what one more pass would fix on {@code content}, and
	 * {@code rewrapPasses} how many passes only wrapped long lines, which the run's {@code maxPasses}
	 * does not count.
	 */
	record PipelineRun(@Nonnull String content, int passes, int rewrapPasses, int residualFixCount) {
		/** Whether a pass found nothing left to do before the last one a run of {@code maxPasses} allows. */
		@CheckReturnValue
		boolean settledBeforeLastPass(int maxPasses) {
			return passes < maxPasses + rewrapPasses;
		}
	}

	private static final Pattern VIOLATION_MARKER_PREFIX =
			Pattern.compile("// violation(?:\\s*\\(warning\\))?(?:\\s*\\[[^\\]]+\\])*(?:\\s*@opener)?\\s*:");
	static final String MIN_SDK = String.valueOf(Integer.MAX_VALUE);
	static final String PIPELINE_TOPIC = "pipeline";
	static final String TRAILING_WHITESPACE_CASE = "trailing_whitespace_after_a_text_block_opener";
	static final String TRAILING_WHITESPACE_TOPIC = "trailingwhitespace";

	@CheckReturnValue
	@Nonnull
	private static DefaultConfiguration importCleanupConfig() {
		final var treeWalkerConfig = new DefaultConfiguration(TreeWalker.class.getName());
		treeWalkerConfig.addProperty("tabWidth", String.valueOf(LineLength.TAB_WIDTH));
		treeWalkerConfig.addChild(new DefaultConfiguration(RedundantImportCheck.class.getName()));
		treeWalkerConfig.addChild(new DefaultConfiguration(UnusedImportsCheck.class.getName()));
		final var checkerConfig = new DefaultConfiguration("Checker");
		checkerConfig.addChild(treeWalkerConfig);
		return checkerConfig;
	}

	@CheckReturnValue
	@Nonnull
	private static String numberLines(@Nonnull String content) {
		final var lines = content.split("\n", -1);
		final var sb = new StringBuilder();
		for (var i = 0; i < lines.length; ++i)
			sb.append(i + 1).append('\t').append(lines[i]).append('\n');
		return sb.toString();
	}

	/** The full pipeline's output for the {@code pipeline} slice {@code caseName}, as the file a run leaves. */
	@CheckReturnValue
	@Nonnull
	static String pipelineFixed(@Nonnull String caseName) throws IOException, URISyntaxException {
		return String.join("\n", TestResources.loadCaseSlice(PIPELINE_TOPIC, caseName).fixedLines());
	}

	/** The input of the {@code pipeline} slice {@code caseName}, directives expanded, as the file a test writes. */
	@CheckReturnValue
	@Nonnull
	static String pipelineSource(@Nonnull String caseName) throws IOException, URISyntaxException {
		return String.join("\n", TestResources.loadCaseSlice(PIPELINE_TOPIC, caseName).inputLines());
	}

	@CheckReturnValue
	@Nonnull
	public static List<AuditEvent> runChecks(@Nonnull File file, @Nonnull String minSdk) throws Exception {
		return runChecks(file, minSdk, String.valueOf(Integer.MAX_VALUE));
	}

	@CheckReturnValue
	@Nonnull
	public static List<AuditEvent> runChecks(
			@Nonnull File file, @Nonnull String minSdk, @Nonnull String javaRelease
	) throws Exception {
		return CheckerCache.process(
				CheckstyleFixAction.createCheckerConfig(minSdk, javaRelease, LineLength.DEFAULT_MAX_LINE_LENGTH, null),
				FullPipelineRunner.class.getClassLoader(),
				file
		);
	}

	@CheckReturnValue
	@Nonnull
	public static String runFixToFixedPoint(@Nonnull File file, @Nonnull String minSdk) throws Exception {
		return runUntilSettled(file, minSdk, CheckstyleFixAction.MAX_FIX_PASSES).content();
	}

	/**
	 * Runs only {@link UnusedImportsCheck} and {@link RedundantImportCheck}.
	 * Equivalent to running the full ruleset and keeping just those two
	 * checks' violations (they are independent TreeWalker checks), but skips
	 * instantiating and visiting the rest of the modules.
	 */
	@CheckReturnValue
	@Nonnull
	public static List<AuditEvent> runImportCleanupChecks(@Nonnull File file) throws Exception {
		return CheckerCache.process(importCleanupConfig(), FullPipelineRunner.class.getClassLoader(), file);
	}

	/**
	 * Fixes {@code file} pass after pass until a pass fixes nothing or {@code maxPasses} have run,
	 * counting passes as {@link CheckstyleFixAction#fixUntilSettled} does: the last pass, which finds
	 * nothing to fix, counts too. Once a pass fixes nothing, the long lines the fixes left are wrapped
	 * and, when that changed anything, checked again, as there, that pass not being one of
	 * {@code maxPasses}. A run that stops at its last pass re-checks its output for the residual, since
	 * no pass looked at it.
	 */
	@CheckReturnValue
	@Nonnull
	static PipelineRun runUntilSettled(@Nonnull File file, @Nonnull String minSdk, int maxPasses) throws Exception {
		final var lines = new ArrayList<>(FixerTestUtil.readSourceLines(file.toPath()));
		final var originals = Set.copyOf(lines);
		var limit = maxPasses;
		for (var pass = 0; pass < limit; ++pass) {
			final var current = String.join("\n", lines);
			Files.writeString(file.toPath(), current);
			final List<AuditEvent> violations;
			try {
				violations = runChecks(file, minSdk);
			}
			catch (Exception e) {
				throw new IllegalStateException(
						"A fixer produced unparseable Java on pass " + pass
								+ " (checkstyle could not re-parse the pipeline output). Offending content:\n"
								+ numberLines(current),
						e
				);
			}
			if (CheckstyleFixAction.applyFixes(
					lines, violations, CheckstyleFixAction.FIXERS, CheckstyleFixAction.MODULE_ID_FIXERS
			).fixCount() == 0) {
				if (LongLineWrap.rewrapAll(lines, originals, line -> false, file.getPath()) == 0)
					return new PipelineRun(String.join("\n", lines), pass + 1, limit - maxPasses, 0);
				++limit;
			}
		}
		final var content = String.join("\n", lines);
		Files.writeString(file.toPath(), content);
		final var residual = CheckstyleFixAction.applyFixes(
				new ArrayList<>(lines), runChecks(file, minSdk), CheckstyleFixAction.FIXERS, CheckstyleFixAction.MODULE_ID_FIXERS
		);
		return new PipelineRun(content, limit, limit - maxPasses, residual.fixCount());
	}

	/**
	 * Strips {@code // violation: ...} marker text from each line, leaving
	 * only the code prefix.
	 * <p>Limitation: if a line embeds the marker text inside a string
	 * literal (e.g. {@code String s = "// violation: foo";}), the strip
	 * truncates the line at the literal's opening, producing corrupt
	 * Java. No existing {@code cases.*.java} resource carries marker
	 * text inside a string literal or text block, so the limitation is
	 * currently inert. The same limitation applies symmetrically to the
	 * comparison in {@code FullPipelineRegressionTest}: both sides get
	 * stripped, so the assertion still passes on corrupt-but-equal
	 * strings, a false-pass risk if a future resource adds such
	 * a literal.
	 */
	@CheckReturnValue
	@Nonnull
	public static String stripViolationComments(@Nonnull String content) {
		final var lines = content.split("\n", -1);
		for (var i = 0; i < lines.length; ++i) {
			final var m = VIOLATION_MARKER_PREFIX.matcher(lines[i]);
			if (!m.find())
				continue;
			var end = m.start();
			while (end > 0 && (lines[i].charAt(end - 1) == ' ' || lines[i].charAt(end - 1) == '\t'))
				--end;
			lines[i] = lines[i].substring(0, end);
		}
		return String.join("\n", lines);
	}

	private FullPipelineRunner() {
	}
}