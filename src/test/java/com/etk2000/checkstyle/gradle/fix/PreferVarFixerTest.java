package com.etk2000.checkstyle.gradle.fix;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.etk2000.checkstyle.BaseCheckTest;
import com.etk2000.checkstyle.PreferVarCheck;
import com.etk2000.checkstyle.TestResources;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.annotation.Nonnull;

public class PreferVarFixerTest {
	private static final String TOPIC = "prefervar";

	/**
	 * One production pass of the fixer over the slice {@code caseName}, which must yield its {@code .out}
	 * with {@code skips} refused. For a slice holding a fix and a skip together, which the slice
	 * harness cannot check, since its multi-violation sweep requires every error to be fixed.
	 */
	private static void assertOnePass(@Nonnull String caseName, @Nonnull List<String> skips) throws Exception {
		final var slice = TestResources.loadCaseSlice(TOPIC, caseName);
		final var input = FullPipelineRunner.stripViolationComments(String.join("\n", slice.inputLines()));
		final var events = BaseCheckTest.runCheckInline(PreferVarCheck.class, input);
		final var lines = new ArrayList<>(List.of(input.split("\n", -1)));
		final var result = CheckstyleFixAction.applyFixes(
				lines, new ArrayList<>(events), CheckstyleFixAction.FIXERS, CheckstyleFixAction.MODULE_ID_FIXERS
		);
		assertEquals(slice.fixedLines(), lines);
		assertEquals(Map.of("PreferVarCheck", skips), result.skippedReasons());
	}

	private final CheckstyleFixer fixer = new PreferVarFixer();

	/**
	 * A sibling fix in the same pass can hand the constructor an argument that pins the type
	 * variable, so the diamond event is re-read on the current text rather than trusted.
	 */
	@Test
	public void testDiamondEventOnAnArgumentThatNowPinsTheTypeVariableSkips() throws Exception {
		final var input = new ArrayList<>(
				FixerTestUtil.strippedSlice(TOPIC, "same_file_primitive_parameter_the_argument_cannot_take")
		);
		final var events = BaseCheckTest.runCheckInline(PreferVarCheck.class, String.join("\n", input));
		assertEquals(1, events.size());
		final var event = events.getFirst();
		final var lineIndex = event.getLine() - 1;
		final var reported = input.get(lineIndex);
		final var charColumn = CheckstyleFixAction.eventCharIndex(reported, event);
		input.set(lineIndex, reported.replace("(4, ", "(true, "));
		assertEquals(new SkipResult(SkipMessages.PREFER_VAR_ALREADY_VAR), fixer.fix(input, lineIndex, charColumn));
	}

	@Test
	public void testTryResourceInsideAWrappedExplicitArrayInitializerConverts() throws Exception {
		assertOnePass(
				"try_resource_inside_a_wrapped_explicit_array_initializer_converts",
				List.of(SkipMessages.PREFER_VAR_SKIP_SPLIT_ARRAY_INITIALIZER)
		);
	}

	/**
	 * The pipeline hands a fixer errors only, so the warning is driven here directly, the way a quick fix
	 * offered on it would be.
	 */
	@Test
	public void testTypeArgumentsWarningSkips() throws Exception {
		final var input =
				FixerTestUtil.strippedSlice(TOPIC, "generic_return_on_an_enclosing_type_qualified_call_warns");
		final var events = BaseCheckTest.runCheckInline(PreferVarCheck.class, String.join("\n", input)).stream()
				.filter(event -> PreferVarCheck.MSG_TYPE_ARGS.equals(event.getViolation().getKey()))
				.toList();
		assertEquals(1, events.size());
		final var event = events.getFirst();
		final var lineIndex = event.getLine() - 1;
		FixContext.setBufferVersion(0);
		FixContext.setViolation(event.getViolation());
		try {
			assertEquals(
					new SkipResult(SkipMessages.PREFER_VAR_SKIP_TYPE_ARGS),
					fixer.fix(
							new ArrayList<>(input),
							lineIndex,
							CheckstyleFixAction.eventCharIndex(input.get(lineIndex), event)
					)
			);
		}
		finally {
			FixContext.clearBufferVersion();
			FixContext.clearViolation();
		}
	}
}