package com.etk2000.checkstyle.inputs.preferexactassertion;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

@SuppressWarnings("unused")
class InputPreferExactAssertionClean {
	interface Provider {
		boolean hasCurrentValue();
	}

	interface Section {
		Provider resolveDefaultValueProviderInstance();
	}

	interface Settings {
		Section getNestedConfigurationSection();
	}

	private static class TestHelper {
		void assertTrue(boolean cond) {
		}
	}

	private static Object anyObject() {
		return "x";
	}

	void assertEqualsNotFlagged() {
		assertEquals(5, 3 + 2);
	}

	void assertFalseNoComparison() {
		assertFalse(false);
	}

	void assertTrueCompoundCondition() {
		final var a = 1;
		final var b = 2;
		assertTrue(a > 0 && b > 0);
		assertTrue(a > 0 || b < 5);
		assertFalse(a >= 0 && b <= 10);
		assertFalse(a == 1 || b != 2);
	}

	void assertTrueDoubleNegationInsideCompound(boolean a, boolean b) {
		assertTrue(!!a && b);
	}

	void assertTrueInstanceOfPatternBinding() {
		final var o = anyObject();
		assertTrue(o instanceof String s && !s.isEmpty());
	}

	void assertTrueInstanceOfPatternBindingJunit4MessageFirst() {
		final var o = anyObject();
		assertTrue("msg", o instanceof String s && !s.isEmpty());
	}

	void assertTrueMethodCall() {
		assertTrue("hello".isEmpty());
	}

	void assertTrueNoComparison() {
		assertTrue(true);
	}

	private void customAssertTrue(boolean flag) {
	}

	void junit4ChainedReceiverInstanceOfSuppressed() {
		final var o = anyObject();
		someHelper().assertTrue(o instanceof String);
	}

	void junit4FullyQualifiedTypeSuppressed() {
		final var o = anyObject();
		assertTrue(o instanceof java.lang.String);
	}

	void junit4MessageFirstInstanceOfSuppressed() {
		final var o = anyObject();
		assertTrue("should be a string", o instanceof String);
	}

	void junit4QualifiedAssertFalseInstanceOfSuppressed() {
		final var o = anyObject();
		org.junit.Assert.assertFalse(o instanceof Integer);
	}

	void junit4QualifiedAssertInstanceOfSuppressed() {
		final var o = anyObject();
		org.junit.Assert.assertTrue(o instanceof String);
	}

	void junit4UnqualifiedInstanceOfAssertFalseSuppressed() {
		final var o = anyObject();
		assertFalse(o instanceof Integer);
	}

	void junit4UnqualifiedInstanceOfSuppressed() {
		final var o = anyObject();
		assertTrue(o instanceof String);
	}

	void negationChainBudgetEvenOverLimit(Settings userSettings) {
		assertTrue(
				!!userSettings.getNestedConfigurationSection().resolveDefaultValueProviderInstance().hasCurrentValue()
		);
	}

	void negationChainBudgetOddOverLimit(Settings userSettings) {
		assertFalse(
				!!!userSettings.getNestedConfigurationSection().resolveDefaultValueProviderInstance().hasCurrentValue()
		);
	}

	void noFireOnSimilarMethodName() {
		customAssertTrue(1 > 0);
	}

	void noFireOnTwoArgNoComparison() {
		assertTrue("message", true);
		assertFalse("message", false);
	}

	void otherAssertMethodsNotFlagged() {
		final var a = 1;
		final var b = 2;
		assertEquals(a, b);
		assertNotEquals(a, b);
		assertNull(null);
		assertNotNull(a);
		assertSame(a, b);
		assertNotSame(a, b);
	}

	void otherMethodWithComparison() {
		final var a = 1;
		someMethod(a > 0);
	}

	private TestHelper someHelper() {
		return new TestHelper();
	}

	private void someMethod(boolean flag) {
	}
}

@SuppressWarnings("unused")
class InputPreferExactAssertionSameFileHolderClean {
	private static class Assertions {
		static void assertTrue(boolean condition) {
		}
	}

	void localAssertClass(int a, int b) {
		class Assert {
			static void assertTrue(boolean condition) {
			}
		}

		Assert.assertTrue(a == b);
	}

	void nestedAssertionsClass(int a, int b, Object o, boolean flag) {
		Assertions.assertTrue(a == b);
		Assertions.assertTrue(o instanceof String);
		Assertions.assertTrue(!flag);
	}
}