package com.etk2000.checkstyle;

import static java.util.Objects.requireNonNull;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etk2000.checkstyle.ast.AstTestSupport;
import com.puppycrawl.tools.checkstyle.api.SeverityLevel;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/**
 * Multi-file runs proving {@link MultilineCallFormattingCheck} carries no per-file state into the
 * next file. Every other harness entry point runs one file per checker, so these are the only tests
 * that can observe such a leak. Also the check's sweep over the {@code ControlFlowBraces} fixtures
 * whose headers, calls among them, span lines.
 */
public class MultilineCallFormattingStateTest {
	private static final int LINES_LEAK_VIOLATION_LINE = 19;
	private static final String CONTEXT_LEAK_A = "multilinecallformatting/InputMultilineCallContextLeakA.java";
	private static final String LINES_LEAK_A = "multilinecallformatting/InputMultilineCallLinesLeakA.java";

	@CheckReturnValue
	private static int lineCount(@Nonnull String inputPath) throws Exception {
		final var url = BaseCheckTest.class.getResource("/com/etk2000/checkstyle/inputs/" + inputPath);
		return Files.readAllLines(Path.of(requireNonNull(url, inputPath).toURI())).size();
	}

	@Test
	public void contextReceiverNamesDoNotLeakBetweenFiles() throws Exception {
		// B uses the name `ctx` for a String receiver in the layout that is exempt only when the call
		// counts as a special inline block, so a leaked name turns B's clean call into an opening- and
		// closing-paren violation
		final var events = BaseCheckTest.runCheckOnFiles(
				MultilineCallFormattingCheck.class,
				CONTEXT_LEAK_A,
				"multilinecallformatting/InputMultilineCallContextLeakB.java"
		);

		assertEquals(0, events.size(), "expected no violations, got " + events);
	}

	@Test
	public void controlFlowBracesMultilineHeaderResourcesAreClean() throws Exception {
		BaseCheckTest.assertNoViolations(
				MultilineCallFormattingCheck.class,
				"controlflowbraces/cases.part-header.in.java",
				"controlflowbraces/cases.part-header.out.java"
		);
	}

	/** A file whose visit throws is never finished, so the next one to begin has to drop its state. */
	@ParameterizedTest
	@ValueSource(booleans = {false, true})
	public void fileLeavesNoContextReceiversOrLinesBehind(boolean finished) throws Exception {
		final var root = FieldInitializersTest.parse(
				TestResources.readResourceLines("/com/etk2000/checkstyle/inputs/" + CONTEXT_LEAK_A)
		);
		final var cachedLines = MultilineCallFormattingCheck.class.getDeclaredField("cachedLines");
		cachedLines.setAccessible(true);
		final var declarators = ContextReceiverIndex.class.getDeclaredField("declarators");
		declarators.setAccessible(true);

		final var check = new MultilineCallFormattingCheck();
		check.beginTree(root);
		cachedLines.set(check, new String[]{"a line of that file"});
		assertEquals(1, ((Set<?>) declarators.get(check.contextReceivers)).size());

		if (finished)
			check.finishTree(root);
		else
			check.beginTree(null);
		assertNull(cachedLines.get(check));
		assertEquals(Set.of(), declarators.get(check.contextReceivers));
	}

	@Test
	public void finishedFileLeavesNoResolverBehind() throws Exception {
		ProvenTypes.clearForRoot();
		BaseCheckTest.runCheckOnFiles(
				MultilineCallFormattingCheck.class, "multilinecallformatting/cases.part-misc1.in.java"
		);
		assertFalse(AstTestSupport.holdsResolver());
	}

	@Test
	public void setMaxLineLengthAcceptsOne() {
		assertDoesNotThrow(() -> new MultilineCallFormattingCheck().setMaxLineLength(1));
	}

	@ParameterizedTest
	@ValueSource(ints = {0, -1, Integer.MIN_VALUE})
	public void setMaxLineLengthRejectsANonPositiveValue(int maxLineLength) {
		final var check = new MultilineCallFormattingCheck();
		final var thrown = assertThrows(IllegalArgumentException.class, () -> check.setMaxLineLength(maxLineLength));
		assertEquals("maxLineLength must be positive, got " + maxLineLength, thrown.getMessage());
	}

	@Test
	public void sourceLinesDoNotLeakBetweenFiles() throws Exception {
		// asserted as a clamp rather than an equality so a grown A cannot be repaired by bumping a
		// constant, which is the very edit that would destroy the invariant
		final var linesLeakALineCount = lineCount(LINES_LEAK_A);
		assertEquals(
				linesLeakALineCount,
				Math.min(linesLeakALineCount, LINES_LEAK_VIOLATION_LINE - 1),
				"A must stay shorter than B's violation line " + LINES_LEAK_VIOLATION_LINE
						+ ", or a leaked array still resolves B's span and the leak goes unnoticed"
		);
		final var events = BaseCheckTest.runCheckOnFiles(
				MultilineCallFormattingCheck.class,
				LINES_LEAK_A,
				"multilinecallformatting/InputMultilineCallLinesLeakB.java"
		);

		assertEquals(1, events.size(), "expected only B's violation, got " + events);
		final var event = events.getFirst();
		assertTrue(event.getFileName().endsWith("InputMultilineCallLinesLeakB.java"), event.getFileName());
		assertEquals(LINES_LEAK_VIOLATION_LINE, event.getLine());
		assertEquals(SeverityLevel.ERROR, event.getSeverityLevel());
		assertEquals(
				"Simple 'new JSONObject().put(...)' that fits must be on one line.",
				event.getMessage()
		);
	}
}