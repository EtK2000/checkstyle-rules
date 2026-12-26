package com.etk2000.checkstyle.inputs.prefervar;

// === case: jdk_receiver_returning_the_declared_primitive_converts ===
// imports: java.util.Objects
class InputPreferVarJdkReceiverReturningTheDeclaredPrimitiveConvertsSliceViolation {
	int code() {
		final var code = Objects.hash("a");

		return code;
	}
}
// === end ===