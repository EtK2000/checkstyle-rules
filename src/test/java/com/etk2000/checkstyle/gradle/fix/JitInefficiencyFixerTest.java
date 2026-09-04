package com.etk2000.checkstyle.gradle.fix;

import static com.etk2000.checkstyle.gradle.fix.FixerTestUtil.assertSkipResult;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.etk2000.checkstyle.JavaLineScanner.LexerState;
import com.etk2000.checkstyle.JitInefficiencyCheck;
import com.etk2000.checkstyle.TopLevelScan;
import com.etk2000.checkstyle.TopLevelScan.Brackets;
import com.etk2000.checkstyle.TopLevelScan.Underflow;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

public class JitInefficiencyFixerTest {
	private static final String TOPIC = "jitinefficiency";

	private static final TopLevelScan ASSIGNMENT_SCAN = new TopLevelScan(Brackets.ALL, Underflow.CLAMP);

	private final CheckstyleFixer fixer = new JitInefficiencyFixer();

	@Test
	public void anUnparseableBufferYieldsNoFix() throws Exception {
		assertSkipResult(
				fixer,
				TOPIC,
				"string_concat_array_lhs_classic_for_unparseable_header_bails",
				SkipMessages.FIX_UNPARSEABLE
		);
	}

	@AfterEach
	@BeforeEach
	public void clearCache() {
		FixerAst.clearCache();
	}

	@CsvSource(delimiter = '|', value = {
			"a = b|2",
			"= b|0",
			"a =|2",
			"a == b = c|7",
			"a != b = c|7",
			"a <= b = c|7",
			"a >= b = c|7",
			"a >>= b|-1",
			"a <<= b|-1",
			"a >>>= b|-1",
			"a += b|3",
			"a -= b|3",
			"a *= b|3",
			"a /= b|3",
			"a %= b|3",
			"a &= b|3",
			"'a |= b'|3",
			"a ^= b|3",
			"a == b|-1",
			"a != b|-1",
			"a <= b|-1",
			"a >= b|-1",
			"f(a = b)|-1",
			"a = b, c = d|2"
	})
	@ParameterizedTest
	public void testAssignmentEqualsTarget(String text, int expected) {
		assertEquals(expected, ASSIGNMENT_SCAN.indexOf(text, JitInefficiencyFixer.ASSIGNMENT_EQUALS));
	}

	@CsvSource(delimiter = '|', value = {
			"a.b = c;|a.b|false|true",
			"a.b += c;|a.b|false|true",
			"a.b -= c;|a.b|false|true",
			"a.b *= c;|a.b|false|true",
			"a.b /= c;|a.b|false|true",
			"a.b %= c;|a.b|false|true",
			"a.b &= c;|a.b|false|true",
			"'a.b |= c;'|a.b|false|true",
			"a.b ^= c;|a.b|false|true",
			"x.a.b = c;|a.b|false|false",
			"a.b == c;|a.b|false|false",
			"a.b >= c;|a.b|false|false",
			"a.b <= c;|a.b|false|false",
			"a.b != c;|a.b|false|false",
			"a.b >>= c;|a.b|false|false",
			"a.bc = d;|a.b|false|false",
			"1a.b = c;|a.b|false|false",
			"a.b|a.b|false|false",
			"a.b = c;|a.b|true|false",
			"*/ a.b = c;|a.b|true|true"
	})
	@ParameterizedTest
	public void testContainsChainAssignment(String line, String chain, boolean inBlockComment, boolean expected) {
		final var entryState = new LexerState(inBlockComment, false);
		assertEquals(expected, JitInefficiencyFixer.containsChainAssignment(line, chain, entryState));
	}

	@CsvSource(delimiter = '|', value = {
			"k = c;|k|false|true",
			"k += c;|k|false|true",
			"k -= c;|k|false|true",
			"k *= c;|k|false|true",
			"k /= c;|k|false|true",
			"k %= c;|k|false|true",
			"k &= c;|k|false|true",
			"'k |= c;'|k|false|true",
			"k ^= c;|k|false|true",
			"k <<= c;|k|false|true",
			"k >>= c;|k|false|true",
			"k >>>= c;|k|false|true",
			"++k;|k|false|true",
			"--k;|k|false|true",
			"k++;|k|false|true",
			"k--;|k|false|true",
			"k == c;|k|false|false",
			"k >= c;|k|false|false",
			"k <= c;|k|false|false",
			"k != c;|k|false|false",
			"k << c;|k|false|false",
			"obj.k = c;|k|false|false",
			"kc = d;|k|false|false",
			"++kc;|k|false|false",
			"k|k|false|false",
			"k = c;|k|true|false",
			"*/ k = c;|k|true|true"
	})
	@ParameterizedTest
	public void testMutatesIdentifier(String line, String name, boolean inBlockComment, boolean expected) {
		final var entryState = new LexerState(inBlockComment, false);
		assertEquals(expected, JitInefficiencyFixer.mutatesIdentifier(line, name, entryState));
	}

	@ParameterizedTest
	@ValueSource(strings = {"explicit_form_do_while_tier2", "string_concat_tier2_do_while_chained_expands_to_tier3"})
	public void testTier2DoWhileFixKeepsTheLiveBufferCached(String caseName) throws Exception {
		final var input = FixerTestUtil.strippedSlice(TOPIC, caseName);
		final var root = FixerAst.parseOrNull(input);
		assertNotNull(root);
		final var results = FixerTestUtil.eachEventResults(JitInefficiencyCheck.class, fixer, TOPIC, caseName);
		assertEquals(1, results.size());
		assertInstanceOf(FixResult.class, results.getFirst());
		assertSame(root, FixerAst.parseOrNull(input));
	}
}