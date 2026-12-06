package com.etk2000.checkstyle.gradle.fix;

import static com.etk2000.checkstyle.gradle.fix.FixerTestUtil.assertSkipResult;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.etk2000.checkstyle.TestResources;

import org.junit.jupiter.api.Test;

import java.util.List;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

public class LambdaParameterTypeFixerTest {
	private static final String TOPIC = "lambdaparametertype";

	private final CheckstyleFixer fixer = new LambdaParameterTypeFixer();

	/**
	 * The check is silent on every shape this addresses, so no slice reaches the fixer there: only a
	 * buffer an earlier fix in the same pass mutated does.
	 */
	@CheckReturnValue
	@Nonnull
	private FixAttempt fixAt(
			@Nonnull String file, @Nonnull String lineNeedle, @Nonnull String columnNeedle
	) throws Exception {
		final var lines = TestResources.readResourceLines("/com/etk2000/checkstyle/inputs/" + TOPIC + "/" + file);
		for (var i = 0; i < lines.size(); ++i) {
			if (lines.get(i).contains(lineNeedle))
				return fixer.fix(lines, i, lines.get(i).indexOf(columnNeedle));
		}
		throw new IllegalArgumentException("no [" + lineNeedle + "] in " + file);
	}

	/**
	 * The fix of a {@code list.sort(...)} call written as {@code call}, at the parameter starting at
	 * {@code columnNeedle}. Inline because a {@code final} lambda parameter fails NoFinalParameters
	 * in every lint-clean slice.
	 */
	@CheckReturnValue
	@Nonnull
	private FixAttempt fixSort(@Nonnull String call, @Nonnull String columnNeedle) {
		final var line = "\t\t" + call;
		final var lines = List.of("class C {", "\tvoid m(List<String> list) {", line, "\t}", "}");
		return fixer.fix(lines, 2, line.indexOf(columnNeedle));
	}

	@Test
	public void testAnnotatedFinalParameterKeepsFinal() {
		assertEquals(
				new FixResult(2, 2, List.of("\t\tlist.sort((@A final var x, var y) -> x.compareTo(y));")),
				fixSort("list.sort((@A final String x, String y) -> x.compareTo(y));", "@A")
		);
	}

	@Test
	public void testAnnotatedListAlreadyOnVarIsAlreadyFixed() throws Exception {
		assertEquals(
				new SkipResult(SkipMessages.LAMBDA_PARAM_SKIP_ALREADY_FIXED),
				fixAt("cases.part-misc.clean.java", "(@A var x, @B var y)", "@A var x")
		);
	}

	@Test
	public void testAnnotationSpanCrossingACommentIsUnsliceable() throws Exception {
		assertEquals(
				new SkipResult(SkipMessages.LAMBDA_PARAM_SKIP_UNSLICEABLE),
				fixAt("InputLocatorPositions.java", "(String x, // first", "String x")
		);
	}

	@Test
	public void testFinalBeforeAnnotationKeepsFinal() {
		assertEquals(
				new FixResult(2, 2, List.of("\t\tlist.sort((final @A var x, var y) -> x.compareTo(y));")),
				fixSort("list.sort((final @A String x, String y) -> x.compareTo(y));", "final")
		);
	}

	@Test
	public void testFinalParameterBesideAnAnnotatedOneKeepsFinal() {
		assertEquals(
				new FixResult(2, 2, List.of("\t\tlist.sort((@A var x, final var y) -> x.compareTo(y));")),
				fixSort("list.sort((@A String x, final String y) -> x.compareTo(y));", "@A")
		);
	}

	@Test
	public void testImplicitListIsAlreadyFixed() throws Exception {
		assertEquals(
				new SkipResult(SkipMessages.LAMBDA_PARAM_SKIP_ALREADY_FIXED),
				fixAt("cases.part-misc.clean.java", "list.sort((x, y) ->", "x, y")
		);
	}

	@Test
	public void testMultilineListOverTheBudgetIsUncollapsible() throws Exception {
		assertEquals(
				new SkipResult(SkipMessages.LAMBDA_PARAM_SKIP_UNCOLLAPSIBLE),
				fixAt(
						"cases.part-misc.clean.java",
						"(String firstParameterPaddedTo37CharactersAbc,",
						"String firstParameterPaddedTo37CharactersAbc"
				)
		);
	}

	@Test
	public void testNoArrow() throws Exception {
		assertSkipResult(fixer, TOPIC, "no_arrow_skip", SkipMessages.FIX_UNPARSEABLE);
	}
}