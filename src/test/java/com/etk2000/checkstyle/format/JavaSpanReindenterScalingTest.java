package com.etk2000.checkstyle.format;

import static com.etk2000.checkstyle.ScalingAssertions.assertScalesLinearly;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.etk2000.checkstyle.ScalingAssertions.SizedInput;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Isolated;

import java.util.List;

import javax.annotation.Nonnull;

@Isolated
public class JavaSpanReindenterScalingTest {
	private static void assertClosingBraceReindentScalesLinearly(
			@Nonnull SizedInput<List<String>> inputs
	) throws Exception {
		assertScalesLinearly(
				2000,
				32000,
				inputs,
				(size, lines) -> {
					final var start = System.nanoTime();
					assertEquals("}", JavaSpanReindenter.reindent(lines, 0).get(1));
					return System.nanoTime() - start;
				}
		);
	}

	@Test
	public void testBraceAfterLongCommentBeforeConstructorArgsScalesLinearly() throws Exception {
		assertClosingBraceReindentScalesLinearly(size ->
				List.of("x(new Outer /*" + "a".repeat(size) + "*/ () {", "}", ")")
		);
	}

	@Test
	public void testBraceAfterManyGenericNewsScalesLinearly() throws Exception {
		assertClosingBraceReindentScalesLinearly(size ->
				List.of("x(" + "new A<".repeat(size) + "B" + ">".repeat(size) + "() {", "}", ")")
		);
	}
}