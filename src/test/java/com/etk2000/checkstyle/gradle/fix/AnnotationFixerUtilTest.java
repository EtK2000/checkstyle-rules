package com.etk2000.checkstyle.gradle.fix;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import java.util.List;

public class AnnotationFixerUtilTest {
	@Test
	public void testParseAnnotationsBareAt() {
		final var result = AnnotationFixerUtil.parseAnnotations("@");
		assertEquals(List.of(), result.annotations());
		assertEquals("@", result.remaining());
	}

	@Test
	public void testParseAnnotationsBareAtWithParen() {
		final var result = AnnotationFixerUtil.parseAnnotations("@(");
		assertEquals(List.of(), result.annotations());
		assertEquals("@(", result.remaining());
	}

	@Test
	public void testParseAnnotationsCharLiteral() {
		final var result = AnnotationFixerUtil.parseAnnotations("@A('\\'') @B void f()");
		assertEquals(List.of("@A('\\'')", "@B"), result.annotations());
		assertEquals("void f()", result.remaining());
	}

	@Test
	public void testParseAnnotationsEmpty() {
		final var result = AnnotationFixerUtil.parseAnnotations("");
		assertTrue(result.annotations().isEmpty());
		assertEquals("", result.remaining());
	}

	@Test
	public void testParseAnnotationsEscapedString() {
		final var result = AnnotationFixerUtil.parseAnnotations("@A(\"he said \\\"hi\\\"\") @B void f()");
		assertEquals(List.of("@A(\"he said \\\"hi\\\"\")", "@B"), result.annotations());
		assertEquals("void f()", result.remaining());
	}

	@Test
	public void testParseAnnotationsMultiple() {
		final var result = AnnotationFixerUtil.parseAnnotations("@A @B @C void f()");
		assertEquals(List.of("@A", "@B", "@C"), result.annotations());
		assertEquals("void f()", result.remaining());
	}

	@Test
	public void testParseAnnotationsNestedAnnotation() {
		final var result = AnnotationFixerUtil.parseAnnotations("@A(@B) void f()");
		assertEquals(List.of("@A(@B)"), result.annotations());
		assertEquals("void f()", result.remaining());
	}

	@Test
	public void testParseAnnotationsNestedParens() {
		final var result = AnnotationFixerUtil.parseAnnotations("@A(v = (1 + 2)) void f()");
		assertEquals(List.of("@A(v = (1 + 2))"), result.annotations());
		assertEquals("void f()", result.remaining());
	}

	@Test
	public void testParseAnnotationsNoAnnotation() {
		final var result = AnnotationFixerUtil.parseAnnotations("void f()");
		assertTrue(result.annotations().isEmpty());
		assertEquals("void f()", result.remaining());
	}

	@Test
	public void testParseAnnotationsQualified() {
		final var result = AnnotationFixerUtil.parseAnnotations("@javax.annotation.Nonnull void f()");
		assertEquals(List.of("@javax.annotation.Nonnull"), result.annotations());
		assertEquals("void f()", result.remaining());
	}

	@Test
	public void testParseAnnotationsSingleMarker() {
		final var result = AnnotationFixerUtil.parseAnnotations("@Override void f()");
		assertEquals(List.of("@Override"), result.annotations());
		assertEquals("void f()", result.remaining());
	}

	@Test
	public void testParseAnnotationsSingleWithValue() {
		final var result = AnnotationFixerUtil.parseAnnotations("@SuppressWarnings(\"unused\") void f()");
		assertEquals(List.of("@SuppressWarnings(\"unused\")"), result.annotations());
		assertEquals("void f()", result.remaining());
	}

	@Test
	public void testParseAnnotationsSpaceAfterAtIsNotAnAnnotation() {
		// `@ Deprecated` is legal Java; emitting a bare "@" splits it onto its own line
		final var result = AnnotationFixerUtil.parseAnnotations("@ Deprecated void f()");
		assertEquals(List.of(), result.annotations());
		assertEquals("@ Deprecated void f()", result.remaining());
	}

	@Test
	public void testParseAnnotationsSupplementaryInName() {
		// a char-wise name scan stops inside the surrogate pair and splits it across the
		// annotation and the remaining content
		final var result = AnnotationFixerUtil.parseAnnotations("@A\uD835\uDC00b @B void f()");
		assertEquals(List.of("@A\uD835\uDC00b", "@B"), result.annotations());
		assertEquals("void f()", result.remaining());
	}

	@Test
	public void testParseAnnotationsTabSeparated() {
		final var result = AnnotationFixerUtil.parseAnnotations("@A\t@B void f()");
		assertEquals(List.of("@A", "@B"), result.annotations());
		assertEquals("void f()", result.remaining());
	}

	@Test
	public void testParseAnnotationsUnterminatedBareParen() {
		final var result = AnnotationFixerUtil.parseAnnotations("@A(");
		assertEquals(List.of(), result.annotations());
		assertEquals("@A(", result.remaining());
	}

	@Test
	public void testParseAnnotationsUnterminatedCharLiteral() {
		final var result = AnnotationFixerUtil.parseAnnotations("@A('\\");
		assertEquals(List.of(), result.annotations());
		assertEquals("@A('\\", result.remaining());
	}

	@Test
	public void testParseAnnotationsUnterminatedNestedAnnotation() {
		final var result = AnnotationFixerUtil.parseAnnotations("@A(@B");
		assertEquals(List.of(), result.annotations());
		assertEquals("@A(@B", result.remaining());
	}

	@Test
	public void testParseAnnotationsUnterminatedString() {
		final var result = AnnotationFixerUtil.parseAnnotations("@A(\"unterminated");
		assertEquals(List.of(), result.annotations());
		assertEquals("@A(\"unterminated", result.remaining());
	}

	@Test
	public void testParseAnnotationsValidThenSpaceAfterAt() {
		final var result = AnnotationFixerUtil.parseAnnotations("@A @ Deprecated void f()");
		assertEquals(List.of("@A"), result.annotations());
		assertEquals("@ Deprecated void f()", result.remaining());
	}

	@Test
	public void testParseAnnotationsValidThenUnterminatedParen() {
		final var result = AnnotationFixerUtil.parseAnnotations("@A @B(");
		assertEquals(List.of("@A"), result.annotations());
		assertEquals("@B(", result.remaining());
	}
}