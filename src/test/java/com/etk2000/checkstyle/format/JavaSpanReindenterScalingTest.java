package com.etk2000.checkstyle.format;

import static com.etk2000.checkstyle.ScalingAssertions.assertScalesLinearly;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.etk2000.checkstyle.Scaling;
import com.etk2000.checkstyle.ScalingAssertions.SizedInput;
import com.etk2000.checkstyle.work.WorkCounter;

import org.junit.jupiter.api.Test;

import java.util.List;

import javax.annotation.Nonnull;

public class JavaSpanReindenterScalingTest {
	private static void assertClosingBraceReindentScalesLinearly(
			@Nonnull SizedInput<List<String>> inputs
	) throws Exception {
		assertScalesLinearly(
				2000,
				32000,
				inputs,
				(size, lines) -> {
					final var start = WorkCounter.count();
					assertEquals("}", JavaSpanReindenter.reindent(lines, 0).get(1));
					return WorkCounter.count() - start;
				}
		);
	}

	@Scaling
	@Test
	public void testBraceAfterLongCommentBeforeConstructorArgsScalesLinearly() throws Exception {
		assertClosingBraceReindentScalesLinearly(size ->
				List.of("x(new Outer /*" + "a".repeat(size) + "*/ () {", "}", ")")
		);
	}

	@Scaling
	@Test
	public void testBraceAfterManyGenericNewsScalesLinearly() throws Exception {
		assertClosingBraceReindentScalesLinearly(size ->
				List.of("x(" + "new A<".repeat(size) + "B" + ">".repeat(size) + "() {", "}", ")")
		);
	}
}