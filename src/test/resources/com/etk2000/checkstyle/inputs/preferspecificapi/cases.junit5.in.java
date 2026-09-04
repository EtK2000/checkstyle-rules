package com.etk2000.checkstyle.inputs.preferspecificapi;

// === case: assert_bare_assertions_receiver_with_trailing_message_null_junit5 ===
// imports: org.junit.jupiter.api.Assertions
class InputSpecificApiAssertBareAssertionsReceiverWithTrailingMessageNullJunit5SliceViolation {
	void m(Object value) {
		Assertions.assertEquals(null, value, "msg"); // violation [minSdk>=35]: Use 'assertNull' instead of 'assertEquals' with a 'null' literal.
	}
}
// === end ===

// === case: assert_bare_assertions_receiver_with_trailing_message_null_reversed_junit5 ===
// imports: org.junit.jupiter.api.Assertions
class InputSpecificApiAssertBareAssertionsReceiverWithTrailingMessageNullReversedJunit5SliceViolation {
	void m(Object value) {
		Assertions.assertEquals(value, null, "msg"); // violation [minSdk>=35]: Use 'assertNull' instead of 'assertEquals' with a 'null' literal.
	}
}
// === end ===

// === case: assert_equals_false_junit5 ===
// imports: static org.junit.jupiter.api.Assertions.assertEquals
class InputSpecificApiAssertAssertEqualsFalseJunit5SliceViolation {
	void assertEqualsFalseJunit5(boolean result) {
		assertEquals(false, result); // violation [minSdk>=35]: Use 'assertFalse' instead of 'assertEquals' with a 'false' literal.
	}
}
// === end ===

// === case: assert_equals_true_junit5 ===
// imports: static org.junit.jupiter.api.Assertions.assertEquals
class InputSpecificApiAssertAssertEqualsTrueJunit5SliceViolation {
	void assertEqualsTrueJunit5(boolean result) {
		assertEquals(true, result); // violation [minSdk>=35]: Use 'assertTrue' instead of 'assertEquals' with a 'true' literal.
	}
}
// === end ===

// === case: assert_equals_wildcard_with_trailing_message_null_junit5 ===
// imports: static org.junit.jupiter.api.Assertions.*
class InputSpecificApiAssertEqualsWildcardWithTrailingMessageNullJunit5SliceViolation {
	void m(Object value) {
		assertEquals(null, value, "msg"); // violation [minSdk>=35]: Use 'assertNull' instead of 'assertEquals' with a 'null' literal.
	}
}
// === end ===

// === case: assert_equals_wildcard_with_trailing_message_null_reversed_junit5 ===
// imports: static org.junit.jupiter.api.Assertions.*
class InputSpecificApiAssertEqualsWildcardWithTrailingMessageNullReversedJunit5SliceViolation {
	void m(Object value) {
		assertEquals(value, null, "msg"); // violation [minSdk>=35]: Use 'assertNull' instead of 'assertEquals' with a 'null' literal.
	}
}
// === end ===

// === case: assert_equals_with_trailing_message_false_junit5 ===
// imports: static org.junit.jupiter.api.Assertions.assertEquals
class InputSpecificApiAssertEqualsWithTrailingMessageFalseJunit5SliceViolation {
	void m() {
		assertEquals(false, 1 == 2, "msg"); // violation [minSdk>=35]: Use 'assertFalse' instead of 'assertEquals' with a 'false' literal.
	}
}
// === end ===

// === case: assert_equals_with_trailing_message_false_reversed_junit5 ===
// imports: static org.junit.jupiter.api.Assertions.assertEquals
class InputSpecificApiAssertEqualsWithTrailingMessageFalseReversedJunit5SliceViolation {
	void m(boolean flag) {
		assertEquals(flag, false, "msg"); // violation [minSdk>=35]: Use 'assertFalse' instead of 'assertEquals' with a 'false' literal.
	}
}
// === end ===

// === case: assert_equals_with_trailing_message_null_junit5 ===
// imports: static org.junit.jupiter.api.Assertions.assertEquals
class InputSpecificApiAssertEqualsWithTrailingMessageNullJunit5SliceViolation {
	void m() {
		assertEquals(null, new Object(), "msg"); // violation [minSdk>=35]: Use 'assertNull' instead of 'assertEquals' with a 'null' literal.
	}
}
// === end ===

// === case: assert_equals_with_trailing_message_null_reversed_junit5 ===
// imports: static org.junit.jupiter.api.Assertions.assertEquals
class InputSpecificApiAssertEqualsWithTrailingMessageNullReversedJunit5SliceViolation {
	void m(Object value) {
		assertEquals(value, null, "msg"); // violation [minSdk>=35]: Use 'assertNull' instead of 'assertEquals' with a 'null' literal.
	}
}
// === end ===

// === case: assert_equals_with_trailing_message_true_junit5 ===
// imports: static org.junit.jupiter.api.Assertions.assertEquals
class InputSpecificApiAssertEqualsWithTrailingMessageTrueJunit5SliceViolation {
	void m() {
		assertEquals(true, 1 == 1, "msg"); // violation [minSdk>=35]: Use 'assertTrue' instead of 'assertEquals' with a 'true' literal.
	}
}
// === end ===

// === case: assert_equals_with_trailing_message_true_reversed_junit5 ===
// imports: static org.junit.jupiter.api.Assertions.assertEquals
class InputSpecificApiAssertEqualsWithTrailingMessageTrueReversedJunit5SliceViolation {
	void m(boolean flag) {
		assertEquals(flag, true, "msg"); // violation [minSdk>=35]: Use 'assertTrue' instead of 'assertEquals' with a 'true' literal.
	}
}
// === end ===

// === case: assert_not_equals_null_junit5 ===
// imports: static org.junit.jupiter.api.Assertions.assertNotEquals
class InputSpecificApiAssertAssertNotEqualsNullJunit5SliceViolation {
	void assertNotEqualsNullJunit5(Object result) {
		assertNotEquals(null, result); // violation [minSdk>=35]: Use 'assertNotNull' instead of 'assertNotEquals' with a 'null' literal.
	}
}
// === end ===

// === case: assert_not_equals_with_trailing_message_false_junit5 ===
// imports: static org.junit.jupiter.api.Assertions.assertNotEquals
class InputSpecificApiAssertNotEqualsWithTrailingMessageFalseJunit5SliceViolation {
	void m() {
		assertNotEquals(false, 1 == 1, "msg"); // violation [minSdk>=35]: Use 'assertTrue' instead of 'assertNotEquals' with a 'false' literal.
	}
}
// === end ===

// === case: assert_not_equals_with_trailing_message_null_junit5 ===
// imports: static org.junit.jupiter.api.Assertions.assertNotEquals
class InputSpecificApiAssertNotEqualsWithTrailingMessageNullJunit5SliceViolation {
	void m() {
		assertNotEquals(null, new Object(), "msg"); // violation [minSdk>=35]: Use 'assertNotNull' instead of 'assertNotEquals' with a 'null' literal.
	}
}
// === end ===

// === case: assert_not_equals_with_trailing_message_true_junit5 ===
// imports: static org.junit.jupiter.api.Assertions.assertNotEquals
class InputSpecificApiAssertNotEqualsWithTrailingMessageTrueJunit5SliceViolation {
	void m() {
		assertNotEquals(true, 1 == 2, "msg"); // violation [minSdk>=35]: Use 'assertFalse' instead of 'assertNotEquals' with a 'true' literal.
	}
}
// === end ===

// === case: assert_not_reported_object_operand_true_with_trailing_message_junit5 ===
// imports: static org.junit.jupiter.api.Assertions.assertEquals
class InputSpecificApiAssertNotReportedObjectOperandTrueWithTrailingMessageJunit5SliceViolation {
	void m(Object value) {
		assertEquals(value, true, "msg");
	}
}
// === end ===

// === case: assert_not_reported_true_object_operand_with_trailing_message_junit5 ===
// imports: static org.junit.jupiter.api.Assertions.assertEquals
class InputSpecificApiAssertNotReportedTrueObjectOperandWithTrailingMessageJunit5SliceViolation {
	void m(Object value) {
		assertEquals(true, value, "msg");
	}
}
// === end ===

// === case: assert_not_same_null_junit5 ===
// imports: static org.junit.jupiter.api.Assertions.assertNotSame
class InputSpecificApiAssertAssertNotSameNullJunit5SliceViolation {
	void assertNotSameNullJunit5(Object result) {
		assertNotSame(null, result); // violation [minSdk>=35]: Use 'assertNotNull' instead of 'assertNotSame' with a 'null' literal.
	}
}
// === end ===

// === case: assert_not_same_with_trailing_message_junit5 ===
// imports: static org.junit.jupiter.api.Assertions.assertNotSame
class InputSpecificApiAssertNotSameWithTrailingMessageJunit5SliceViolation {
	void m() {
		assertNotSame(null, new Object(), "msg"); // violation [minSdk>=35]: Use 'assertNotNull' instead of 'assertNotSame' with a 'null' literal.
	}
}
// === end ===

// === case: assert_same_null_junit5 ===
// imports: static org.junit.jupiter.api.Assertions.assertSame
class InputSpecificApiAssertAssertSameNullJunit5SliceViolation {
	void assertSameNullJunit5(Object result) {
		assertSame(null, result); // violation [minSdk>=35]: Use 'assertNull' instead of 'assertSame' with a 'null' literal.
	}
}
// === end ===

// === case: assert_same_with_trailing_message_junit5 ===
// imports: static org.junit.jupiter.api.Assertions.assertSame
class InputSpecificApiAssertSameWithTrailingMessageJunit5SliceViolation {
	void m() {
		assertSame(null, new Object(), "msg"); // violation [minSdk>=35]: Use 'assertNull' instead of 'assertSame' with a 'null' literal.
	}
}
// === end ===

// === case: qualified_assertions_fqcn_null_junit5 ===
class InputSpecificApiAssertQualifiedAssertionsFqcnNullJunit5SliceViolation {
	void m(Object value) {
		org.junit.jupiter.api.Assertions.assertEquals(null, value); // violation [minSdk>=35]: Use 'assertNull' instead of 'assertEquals' with a 'null' literal.
	}
}
// === end ===

// === case: qualified_assertions_fqcn_with_trailing_message_null_junit5 ===
class InputSpecificApiAssertQualifiedAssertionsFqcnWithTrailingMessageNullJunit5SliceViolation {
	void m(Object value) {
		org.junit.jupiter.api.Assertions.assertEquals(null, value, "msg"); // violation [minSdk>=35]: Use 'assertNull' instead of 'assertEquals' with a 'null' literal.
	}
}
// === end ===

// === case: qualified_assertions_fqcn_with_trailing_message_null_reversed_junit5 ===
class InputSpecificApiAssertQualifiedAssertionsFqcnWithTrailingMessageNullReversedJunit5SliceViolation {
	void m(Object value) {
		org.junit.jupiter.api.Assertions.assertEquals(value, null, "msg"); // violation [minSdk>=35]: Use 'assertNull' instead of 'assertEquals' with a 'null' literal.
	}
}
// === end ===