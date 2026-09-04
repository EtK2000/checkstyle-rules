package com.etk2000.checkstyle.gradle.fix;

import static com.etk2000.checkstyle.gradle.fix.FixerTestUtil.assertSkipResult;
import static java.util.Objects.requireNonNull;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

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
		final var url = requireNonNull(
				LambdaParameterTypeFixerTest.class.getResource("/com/etk2000/checkstyle/inputs/" + TOPIC + "/" + file)
		);
		final var lines = new ArrayList<>(Files.readAllLines(Path.of(url.toURI()), StandardCharsets.UTF_8));
		for (var i = 0; i < lines.size(); ++i) {
			if (lines.get(i).contains(lineNeedle))
				return fixer.fix(lines, i, lines.get(i).indexOf(columnNeedle));
		}
		throw new IllegalArgumentException("no [" + lineNeedle + "] in " + file);
	}

	@Test
	public void testAnnotatedListAlreadyOnVarIsAlreadyFixed() throws Exception {
		assertEquals(
				new SkipResult(SkipMessages.LAMBDA_PARAM_SKIP_ALREADY_FIXED),
				fixAt("cases.clean.java", "(@A var x, @B var y)", "@A var x")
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
	public void testCommentInsideAMultilineListIsUncollapsible() throws Exception {
		assertEquals(
				new SkipResult(SkipMessages.LAMBDA_PARAM_SKIP_UNCOLLAPSIBLE),
				fixAt("cases.clean.java", "(String x, // first", "String x")
		);
	}

	@Test
	public void testImplicitListIsAlreadyFixed() throws Exception {
		assertEquals(
				new SkipResult(SkipMessages.LAMBDA_PARAM_SKIP_ALREADY_FIXED),
				fixAt("cases.clean.java", "list.sort((x, y) ->", "x, y")
		);
	}

	@Test
	public void testNoArrow() throws Exception {
		assertSkipResult(fixer, TOPIC, "no_arrow_skip", SkipMessages.FIX_UNPARSEABLE);
	}
}