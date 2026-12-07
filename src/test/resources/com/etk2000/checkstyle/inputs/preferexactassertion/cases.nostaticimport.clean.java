package com.etk2000.checkstyle.inputs.preferexactassertion;

import com.etk2000.checkstyle.testhelpers.ClasspathAssertionsHidingChild;
import org.junit.jupiter.api.Assertions;

class InputPreferExactAssertionNoStaticImportAssertBase {
	static void assertFalse(boolean cond) {
	}

	static void assertTrue(boolean cond) {
	}
}

@SuppressWarnings("unused")
class InputPreferExactAssertionNoStaticImportClean extends InputPreferExactAssertionNoStaticImportAssertBase {
	private static Object anyObject() {
		return "x";
	}

	void inheritedAssertComparisonClean() {
		final var a = 1;
		final var b = 2;
		assertTrue(a == b);
		assertFalse(a != b);
		assertTrue(a < b);
		assertFalse(a >= b);
	}

	void inheritedAssertInstanceofClean() {
		final var o = anyObject();
		assertTrue(o instanceof String);
		assertFalse(o instanceof Integer);
	}

	void inheritedAssertNegationClean() {
		final var flag = true;
		final var o = anyObject();
		assertTrue(!flag);
		assertFalse(!flag);
		assertTrue(!!flag);
		assertFalse(!!!flag);
		assertTrue(!(o instanceof String));
		assertFalse(!(o instanceof Integer));
	}
}

@SuppressWarnings("unused")
class InputPreferExactAssertionNoStaticImportHidingAssertionsChildClean extends ClasspathAssertionsHidingChild {
	void instanceOf(Object o) {
		assertTrue(o instanceof String);
	}
}

class InputPreferExactAssertionNoStaticImportMidHidesAssertTrue extends Assertions {
	static void assertTrue(boolean condition) {
	}
}

@SuppressWarnings("unused")
class InputPreferExactAssertionNoStaticImportMidHidesAssertTrueClean extends InputPreferExactAssertionNoStaticImportMidHidesAssertTrue {
	void instanceOf(Object o) {
		assertTrue(o instanceof String);
	}
}

class InputPreferExactAssertionNoStaticImportMidHidesAssertFalse extends Assertions {
	static void assertFalse(boolean condition) {
	}
}

@SuppressWarnings("unused")
class InputPreferExactAssertionNoStaticImportMidHidesAssertFalseClean extends InputPreferExactAssertionNoStaticImportMidHidesAssertFalse {
	void negation(boolean flag) {
		assertTrue(!flag);
	}
}