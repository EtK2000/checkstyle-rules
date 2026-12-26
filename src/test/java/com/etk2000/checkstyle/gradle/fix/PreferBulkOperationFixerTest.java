package com.etk2000.checkstyle.gradle.fix;

import static java.util.Objects.requireNonNull;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.etk2000.checkstyle.BaseCheckTest;
import com.etk2000.checkstyle.PreferBulkOperationCheck;
import com.etk2000.checkstyle.TestResources;
import com.puppycrawl.tools.checkstyle.api.SeverityLevel;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

public class PreferBulkOperationFixerTest {
	private static final String TOPIC = "preferbulkoperation";

	/**
	 * A fixed loop's imports, or the skip itself: the loops into a {@code List} target are
	 * warnings, which the fixer refuses.
	 */
	@CheckReturnValue
	@Nonnull
	private static Object outcome(@Nonnull FixAttempt attempt) {
		return attempt instanceof FixResult fix ? fix.importsToAdd() : attempt;
	}

	private final CheckstyleFixer fixer = new PreferBulkOperationFixer();

	/**
	 * The fixer refuses an {@code addAll} loop the check only warns about, as the pipeline never
	 * hands it one, and rewrites the loop beside it into a {@code HashSet}, whose {@code addAll} does
	 * not copy the source.
	 */
	@Test
	public void testCopyingAddAllWarningSkips() throws Exception {
		final var source = FullPipelineRunner.stripViolationComments(
				String.join("\n", TestResources.loadCaseSlice(TOPIC, "for_each_add_all_parenthesized_target").inputLines())
		);
		final var lines = List.of(source.split("\n"));
		final var outcomes = new ArrayList<>();
		for (var event : BaseCheckTest.runCheckInline(PreferBulkOperationCheck.class, source)) {
			final var lineIndex = event.getLine() - 1;
			final var column = CheckstyleFixAction.eventCharIndex(lines.get(lineIndex), event);
			outcomes.add(List.of(event.getSeverityLevel(), outcome(fixer.fix(lines, lineIndex, column))));
		}
		assertEquals(
				List.of(
						List.of(SeverityLevel.ERROR, Set.of()),
						List.of(SeverityLevel.WARNING, new SkipResult(SkipMessages.PREFER_BULK_SKIP_MAY_COPY))
				),
				outcomes
		);
	}

	/**
	 * The positive partner of {@link #testSiblingHomonymsLeaveNothingToRewrite}: a single-type import
	 * names the JDK class outright (JLS 7.5.1), so the fixer handed the file's path still reaches
	 * every loop beside the sibling homonyms.
	 */
	@Test
	public void testExplicitImportBeatsSiblingHomonym() throws Exception {
		final var resource = "/com/etk2000/checkstyle/inputs/" + TOPIC
				+ "/siblinghomonym/InputExplicitImportBeatsSiblingHomonym.java";
		final var file = Path.of(requireNonNull(PreferBulkOperationFixerTest.class.getResource(resource)).toURI());
		final var lines = Files.readAllLines(file, StandardCharsets.UTF_8);
		final var outcomes = new ArrayList<>();
		FixContext.setFilePath(file.toString());
		try {
			for (var line = 0; line < lines.size(); ++line) {
				final var column = lines.get(line).indexOf("for (");
				if (column >= 0)
					outcomes.add(outcome(fixer.fix(lines, line, column)));
			}
		}
		finally {
			FixContext.clearFilePath();
		}
		final var mayCopy = new SkipResult(SkipMessages.PREFER_BULK_SKIP_MAY_COPY);
		assertEquals(
				List.of(mayCopy, Set.of("java.util.Collections"), mayCopy, Set.of("java.util.Arrays")),
				outcomes,
				"one entry per loop in file order: addAll, addArray, addFrom, fill"
		);
	}

	/**
	 * The sibling {@code ArrayList.java}, {@code Arrays.java}, {@code Collections.java} and
	 * {@code System.java} take those names beside the file, so the fixer, handed the file's path as
	 * the pipeline hands it, finds no loop to rewrite. Without a path it reaches each one.
	 */
	@Test
	public void testSiblingHomonymsLeaveNothingToRewrite() throws Exception {
		final var resource = "/com/etk2000/checkstyle/inputs/" + TOPIC + "/siblinghomonym/cases.clean.java";
		final var file = Path.of(requireNonNull(PreferBulkOperationFixerTest.class.getResource(resource)).toURI());
		final var lines = Files.readAllLines(file, StandardCharsets.UTF_8);
		final var withoutPath = new ArrayList<>();
		for (var line = 0; line < lines.size(); ++line) {
			final var column = lines.get(line).indexOf("for (");
			if (column < 0)
				continue;
			withoutPath.add(outcome(fixer.fix(lines, line, column)));
			FixContext.setFilePath(file.toString());
			try {
				assertEquals(
						new SkipResult(SkipMessages.FIX_NO_TARGET), fixer.fix(lines, line, column), lines.get(line)
				);
			}
			finally {
				FixContext.clearFilePath();
			}
		}
		final var mayCopy = new SkipResult(SkipMessages.PREFER_BULK_SKIP_MAY_COPY);
		assertEquals(
				List.of(mayCopy, Set.of("java.util.Collections"), mayCopy, Set.of(), Set.of("java.util.Arrays")),
				withoutPath,
				"one entry per loop in file order: addAll, addArray, addFrom, copy, fill"
		);
	}
}