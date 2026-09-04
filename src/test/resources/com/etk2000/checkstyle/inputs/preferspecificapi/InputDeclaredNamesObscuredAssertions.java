package com.etk2000.checkstyle.inputs.preferspecificapi;

import org.junit.jupiter.api.Assertions;

/**
 * A parameter named {@code Assertions} obscures the imported class (JLS 6.4.2), so the call is on the
 * helper and is not reported.
 */
class InputDeclaredNamesObscuredAssertions {
	static class Helper {
		void assertEquals(Object expected, Object actual) {
		}
	}

	Class<?> holder() {
		return Assertions.class;
	}

	void m(Helper Assertions, Object value) {
		Assertions.assertEquals(null, value);
	}
}