package com.etk2000.checkstyle;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.puppycrawl.tools.checkstyle.api.SeverityLevel;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

public class RedundantNumericSuffixCheckTest {
	/**
	 * A single-type import names the JDK class outright (JLS 7.5.1), so the sibling
	 * {@code Point2D.java} does not take the name and the {@code double} field's suffix is reported.
	 */
	@Test
	public void testExplicitImportBeatsSiblingHomonym() throws Exception {
		assertEquals(
				List.of("12:error:Remove the redundant 'L' suffix."),
				BaseCheckTest.runCheck(RedundantNumericSuffixCheck.class, "redundantnumericsuffix/siblinghomonym/InputExplicitImportBeatsSiblingHomonym.java").stream()
						.map(event -> event.getLine() + ":" + event.getSeverityLevel() + ":" + event.getMessage())
						.toList()
		);
	}

	@ParameterizedTest
	@ValueSource(strings = {
			"class T { long x = 1L; }",
			"class T { java.lang.Object x = (long) 1L; }",
			"class T { java.lang.Long x = (long) 1L; }",
			"class T { java.lang.Long[] x = new java.lang.Long[]{(long) 1L}; }",
			"class T { java.lang.Object m() { return new long[]{1L}; } }",
			"class T { long x; java.lang.Object y = x = 1L; }"
	})
	public void testPrimitiveTargetReported(String source) throws Exception {
		final var events = BaseCheckTest.runCheckInline(RedundantNumericSuffixCheck.class, source);
		assertEquals(1, events.size(), events::toString);
		assertEquals(1, events.getFirst().getLine());
		assertEquals(source.indexOf("1L") + 1, events.getFirst().getColumn());
		assertEquals(SeverityLevel.ERROR, events.getFirst().getSeverityLevel());
		assertEquals("Remove the redundant 'L' suffix.", events.getFirst().getMessage());
	}

	@ParameterizedTest
	@ValueSource(strings = {
			"class T { java.lang.Long x = 1L; }",
			"class T { java.lang.Float x = 1f; }",
			"class T { java.lang.Double x = 1d; }",
			"class T { @interface TypeUse {} java.lang.@TypeUse Long x = 1L; }",
			"class T { java.lang.Long[] x = {1L}; }",
			"class T { java.lang.Long x[] = {1L}; }",
			"class T { java.lang.Long[][] x = {{1L}}; }",
			"class T { java.lang.Object x = 1L; }",
			"class T { java.lang.Number x = 1L; }",
			"class T { java.lang.Object[] x = {1L}; }",
			"class T { java.io.Serializable x = 1L; }",
			"class T { java.lang.Comparable<Long> x = 1L; }",
			"class T { java.lang.Comparable<java.lang.Long> x = 1L; }",
			"class T { boolean flag; java.lang.Object x = flag ? 1L : 2; }",
			"interface T { java.lang.Long X = 1L; }",
			"class T { Object x = (java.lang.Long) 1L; }",
			"class T { java.lang.Long m() { return 1L; } }",
			"class T { java.lang.Object m() { return 1f; } }",
			"class T { java.lang.Long[] m() { return new java.lang.Long[]{1L}; } }",
			"class T { Object[] x = new java.lang.Long[]{1L}; }",
			"class T { java.lang.Object[] x = new java.lang.Object[]{1f}; }",
			"class T { java.lang.Long x; void m() { x = 1L; } }",
			"class T { java.lang.Object x; void m() { x = 1L; } }",
			"class T { void m() { for (Object o : new java.lang.Long[]{1L}) System.out.println(o); } }",
			"class T { void m() { final java.lang.Long x = 1L; } }"
	})
	public void testQualifiedReferenceTargetNotReported(String source) throws Exception {
		assertEquals(List.of(), BaseCheckTest.runCheckInline(RedundantNumericSuffixCheck.class, source));
	}

	/** None of these compiles, since nothing here may return a value, but all of them parse. */
	@ParameterizedTest
	@ValueSource(strings = {
			"class T { T() { return 1L; } }",
			"class T { { return 1L; } }",
			"class T { static { return 1L; } }",
			"record T(long v) { T { return 1L; } }"
	})
	public void testReturnOutsideAMethodNotReported(String source) throws Exception {
		assertEquals(List.of(), BaseCheckTest.runCheckInline(RedundantNumericSuffixCheck.class, source));
	}

	/**
	 * The sibling {@code Point2D.java} takes the name ahead of {@code java.awt.geom.*} (JLS 6.4.1),
	 * and its field is an {@code Object}, which the suffix decides the box of.
	 */
	@Test
	public void testSiblingHomonymTakesTheFieldOwner() throws Exception {
		assertEquals(List.of(), BaseCheckTest.runCheck(RedundantNumericSuffixCheck.class, "redundantnumericsuffix/siblinghomonym/cases.clean.java"));
	}
}