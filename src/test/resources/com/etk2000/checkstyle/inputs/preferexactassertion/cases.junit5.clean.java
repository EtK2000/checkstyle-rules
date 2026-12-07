package com.etk2000.checkstyle.inputs.preferexactassertion;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etk2000.checkstyle.testhelpers.ClasspathAssertReplacementHelpers;
import com.etk2000.checkstyle.testhelpers.ClasspathAssertTrueDefault;
import com.etk2000.checkstyle.testhelpers.ClasspathAssertionHelpers;
import com.etk2000.checkstyle.testhelpers.ClasspathAssertionHelpersChild;
import com.etk2000.checkstyle.testhelpers.ClasspathAssertionsHidingChild;
import com.etk2000.checkstyle.testhelpers.ClasspathStaticAssertTrue;
import com.example.AssertionHelpers;
import org.junit.Assert;
import org.junit.jupiter.api.Assertions;

@SuppressWarnings("unused")
class InputPreferExactAssertionJunit5Clean {
	private static class TestHelper {
		void assertTrue(boolean cond) {
		}
	}

	private static Object anyObject() {
		return "x";
	}

	void chainedReceiverInstanceOfSuppressed() {
		final var o = anyObject();
		someHelper().assertTrue(o instanceof String);
	}

	void junit5SimpleNameAssertSuppressed() {
		final var o = anyObject();
		Assert.assertTrue(o instanceof String);
	}

	void patternBindingSuppressed() {
		final var o = anyObject();
		assertTrue(o instanceof String s);
		assertTrue(o instanceof String s2, "msg");
	}

	private TestHelper someHelper() {
		return new TestHelper();
	}

	void unusedAssertTrueToConsumeImport() {
		assertTrue(true);
	}
}

@SuppressWarnings("unused")
class InputPreferExactAssertionAnonymousHelperBindsClean {
	void anonymousBodyDeclares(Object o) {
		new Object() {
			void assertTrue(boolean condition) {
			}

			void check() {
				assertTrue(o instanceof String);
			}
		};
	}
}

@SuppressWarnings("unused")
class InputPreferExactAssertionEnclosingHelperBindsClean {
	class Inner {
		void innerClassCall(Object o) {
			assertTrue(o instanceof String);
		}
	}

	void anonymousBodyCall(Object o) {
		new Object() {
			void check() {
				assertTrue(o instanceof String);
			}
		};
	}

	void assertTrue(boolean condition) {
	}
}

@SuppressWarnings("unused")
class InputPreferExactAssertionExtendsAssertionsHidesAssertTrueClean extends Assertions {
	static void assertTrue(boolean condition) {
	}

	void instanceOf(Object o) {
		assertTrue(o instanceof String);
	}
}

class InputPreferExactAssertionInFileHelperBase {
	void assertTrue(boolean condition) {
	}
}

@SuppressWarnings("unused")
class InputPreferExactAssertionInFileBaseHelperBindsClean extends InputPreferExactAssertionInFileHelperBase {
	void instanceOf(Object o) {
		assertTrue(o instanceof String);
	}
}

@SuppressWarnings("unused")
class InputPreferExactAssertionInheritedDefaultHelperBindsClean implements ClasspathAssertTrueDefault {
	void instanceOf(Object o) {
		assertTrue(o instanceof String);
	}

	void negation(boolean flag) {
		assertTrue(!flag);
	}
}

@SuppressWarnings("unused")
class InputPreferExactAssertionInheritedGrandparentHelperBindsClean extends ClasspathAssertionHelpersChild {
	void instanceOf(Object o) {
		assertTrue(o instanceof String);
	}
}

@SuppressWarnings("unused")
class InputPreferExactAssertionInheritedHelperBindsClean extends ClasspathAssertionHelpers {
	class Inner {
		void innerClassCall(Object o) {
			assertTrue(o instanceof String);
		}
	}

	class UnreadableInner extends AssertionHelpers {
		void unreadableInnerClassCall(Object o) {
			assertTrue(o instanceof String);
		}
	}

	static class Y {
	}

	void doubleNegation(boolean flag) {
		assertTrue(!!flag);
	}

	void instanceOf(Object o) {
		assertTrue(o instanceof String);
	}

	void instanceofInsideParensInMessage(Object x) {
		assertTrue("got: " + (x instanceof Y), x instanceof Y);
	}

	void messageFirst(Object o) {
		assertTrue("should be a string", o instanceof String);
	}

	void negation(boolean flag) {
		assertTrue(!flag);
	}

	void parenthesizedInstanceof(Object o) {
		assertTrue("msg", (o instanceof String));
	}

	void textBlockInstanceofInMessage(Object o) {
		assertTrue("""
			x instanceof Y""", o instanceof String);
	}

	void threeArgs(Object o) {
		assertTrue(o instanceof String, "msg", "extra");
	}

	void threeArgsNegationChain(boolean flag) {
		assertTrue(!!flag, "msg", "extra");
	}

	void tripleNegation(boolean flag) {
		assertTrue(!!!flag);
	}
}

@SuppressWarnings("unused")
class InputPreferExactAssertionInheritedHidingAssertionsChildClean extends ClasspathAssertionsHidingChild {
	void instanceOf(Object o) {
		assertTrue(o instanceof String);
	}
}

@SuppressWarnings("unused")
class InputPreferExactAssertionInheritedReplacementHelperBindsClean extends ClasspathAssertReplacementHelpers {
	void instanceOf(Object o) {
		assertTrue(o instanceof String);
	}

	void negation(boolean flag) {
		assertTrue(!flag);
	}
}

@SuppressWarnings("unused")
class InputPreferExactAssertionInheritedStaticHelperBindsClean extends ClasspathStaticAssertTrue {
	static void instanceOf(Object o) {
		assertTrue(o instanceof String);
	}
}

@SuppressWarnings("unused")
class InputPreferExactAssertionMessageFirstHelperBindsClean {
	static class Y {
	}

	void assertTrue(String message, boolean condition) {
	}

	void instanceofInsideParensInMessage(Object x) {
		assertTrue("got: " + (x instanceof Y), x instanceof Y);
	}

	void messageFirst(Object o) {
		assertTrue("should be a string", o instanceof String);
	}

	void parenthesizedInstanceof(Object o) {
		assertTrue("msg", (o instanceof String));
	}

	void textBlockInstanceofInMessage(Object o) {
		assertTrue("""
			x instanceof Y""", o instanceof String);
	}
}

@SuppressWarnings("unused")
class InputPreferExactAssertionOneArgHelperBindsClean {
	void assertTrue(boolean condition) {
	}

	void doubleNegation(boolean flag) {
		assertTrue(!!flag);
	}

	void instanceOf(Object o) {
		assertTrue(o instanceof String);
	}

	void negation(boolean flag) {
		assertTrue(!flag);
	}

	void tripleNegation(boolean flag) {
		assertTrue(!!!flag);
	}
}

@SuppressWarnings("unused")
class InputPreferExactAssertionReplacementHelperBindsClean {
	class Inner {
		void innerClassCall(Object o) {
			assertTrue(o instanceof String);
		}
	}

	void assertEquals(Object expected, Object actual) {
	}

	void assertFalse(boolean condition) {
	}

	void assertInstanceOf(Class<?> type, Object actual) {
	}

	void assertNotEquals(Object unexpected, Object actual) {
	}

	void comparison(int a, int b) {
		assertTrue(a == b);
		assertTrue(a != b);
	}

	void instanceOf(Object o) {
		assertTrue(o instanceof String);
	}

	void negation(boolean flag) {
		assertTrue(!flag);
	}
}

@SuppressWarnings("unused")
class InputPreferExactAssertionThreeArgHelperBindsClean {
	void assertTrue(boolean condition, String message, String detail) {
	}

	void instanceOf(Object o) {
		assertTrue(o instanceof String, "msg", "extra");
	}

	void negationChain(boolean flag) {
		assertTrue(!!flag, "msg", "extra");
	}
}