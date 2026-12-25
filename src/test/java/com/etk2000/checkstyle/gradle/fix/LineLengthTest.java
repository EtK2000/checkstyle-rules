package com.etk2000.checkstyle.gradle.fix;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import javax.annotation.Nonnull;

public class LineLengthTest {
	private static final String SUPPLEMENTARY = Character.toString(0x10400);

	@AfterEach
	public void cleanup() {
		FixContext.clearMaxLineLength();
	}

	@Test
	public void testAlignedTab() {
		assertEquals(8, LineLength.tabExpandedLength("xxxx\t"));
	}

	@Test
	public void testEmpty() {
		assertEquals(0, LineLength.tabExpandedLength(""));
	}

	@Test
	public void testLoneSurrogateBeforeACharCountsOneEach() {
		assertEquals(2, LineLength.tabExpandedLength(Character.toString(0xD800) + "x"));
	}

	@Test
	public void testLoneSurrogateCountsOne() {
		assertEquals(1, LineLength.tabExpandedLength("\uD800"));
	}

	@Test
	public void testMaxDefaultsOutsideARun() {
		assertEquals(LineLength.DEFAULT_MAX_LINE_LENGTH, LineLength.max());
	}

	@Test
	public void testMaxFollowsTheConfiguredLimit() {
		FixContext.setMaxLineLength(100);
		assertEquals(100, LineLength.max());
	}

	@Test
	public void testMixedSpacesAndTab() {
		assertEquals(4, LineLength.tabExpandedLength("  \t"));
	}

	@Test
	public void testNoTabs() {
		assertEquals(5, LineLength.tabExpandedLength("hello"));
	}

	@ParameterizedTest
	@ValueSource(ints = {1, 100, 999999999, Integer.MAX_VALUE})
	public void testParseMaxLineLengthAcceptsAPositiveInt(int max) {
		assertEquals(max, LineLength.parseMaxLineLength(String.valueOf(max)));
	}

	@ParameterizedTest
	@ValueSource(strings = {"0", "-1", "+1", "abc", "", " 100", "100 ", "100.0", "01", "2147483648", "99999999999"})
	public void testParseMaxLineLengthRejectsAnythingElse(@Nonnull String text) {
		final var thrown = assertThrows(IllegalArgumentException.class, () -> LineLength.parseMaxLineLength(text));
		assertEquals("maxLineLength must be a positive integer, got " + text, thrown.getMessage());
	}

	@Test
	public void testSingleTab() {
		assertEquals(4, LineLength.tabExpandedLength("\t"));
	}

	@Test
	public void testSupplementaryCountsOneColumn() {
		assertEquals(1, LineLength.tabExpandedLength(SUPPLEMENTARY));
	}

	@Test
	public void testTabAfterOneChar() {
		assertEquals(4, LineLength.tabExpandedLength("x\t"));
	}

	@Test
	public void testTabAfterThreeChars() {
		assertEquals(4, LineLength.tabExpandedLength("xxx\t"));
	}

	@Test
	public void testTabAfterThreeSupplementary() {
		assertEquals(4, LineLength.tabExpandedLength(SUPPLEMENTARY.repeat(3) + "\t"));
	}

	@Test
	public void testTabAfterTwoChars() {
		assertEquals(4, LineLength.tabExpandedLength("xx\t"));
	}

	@Test
	public void testTabAtStartFollowedByChar() {
		assertEquals(5, LineLength.tabExpandedLength("\tx"));
	}

	@Test
	public void testTwoTabs() {
		assertEquals(8, LineLength.tabExpandedLength("\t\t"));
	}

	/** The second name is not the last, so the comma after it counts: 100 wide with it, 99 without. */
	@Test
	public void testWrapFieldListCountsTheCommaAfterANameThatIsNotLast() {
		final var first = "a".repeat(44);
		final var second = "b".repeat(45);
		final var names = List.of(first, second, "c");
		FixContext.setMaxLineLength(100);
		assertEquals(
				List.of("\tint " + first + ", " + second + ",", "\t\t\tc;"),
				LineLength.wrapFieldList("\tint ", names, ";", "\t\t\t")
		);
		FixContext.setMaxLineLength(99);
		assertEquals(
				List.of("\tint " + first + ",", "\t\t\t" + second + ", c;"),
				LineLength.wrapFieldList("\tint ", names, ";", "\t\t\t")
		);
	}

	@Test
	public void testWrapFieldListOneLineAtExactlyTheLimit() {
		FixContext.setMaxLineLength(100);
		final var first = "a".repeat(44);
		final var second = "b".repeat(45);
		assertEquals(
				List.of("\tint " + first + ", " + second + ";"),
				LineLength.wrapFieldList("\tint ", List.of(first, second), ";", "\t\t\t")
		);
	}

	@Test
	public void testWrapFieldListWrapsOneOverTheLimit() {
		FixContext.setMaxLineLength(99);
		final var first = "a".repeat(44);
		final var second = "b".repeat(45);
		assertEquals(
				List.of("\tint " + first + ",", "\t\t\t" + second + ";"),
				LineLength.wrapFieldList("\tint ", List.of(first, second), ";", "\t\t\t")
		);
	}
}