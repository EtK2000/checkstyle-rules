package com.etk2000.checkstyle.inputs.prefervar;

// === case: jdk_receiver_returning_the_declared_primitive_warns ===
// imports: java.util.Objects
class InputPreferVarJdkReceiverReturningTheDeclaredPrimitiveWarnsSliceViolation {
	int code() {
		final int code = Objects.hash("a");

		return code;
	}
}
// === end ===