package com.etk2000.checkstyle.inputs.preferspecificapi;

// === case: assert_bare_assertions_receiver_with_trailing_message_null_junit5 ===
// imports: org.junit.jupiter.api.Assertions
class InputSpecificApiAssertBareAssertionsReceiverWithTrailingMessageNullJunit5SliceViolation {
	void m(Object value) {
		Assertions.assertNull(value, "msg");
	}
}
// === end ===

// === case: assert_bare_assertions_receiver_with_trailing_message_null_reversed_junit5 ===
// imports: org.junit.jupiter.api.Assertions
class InputSpecificApiAssertBareAssertionsReceiverWithTrailingMessageNullReversedJunit5SliceViolation {
	void m(Object value) {
		Assertions.assertNull(value, "msg");
	}
}
// === end ===

// === case: assert_equals_false_junit5 ===
// imports: static org.junit.jupiter.api.Assertions.assertEquals
// imports: static org.junit.jupiter.api.Assertions.assertFalse
class InputSpecificApiAssertAssertEqualsFalseJunit5SliceViolation {
	void assertEqualsFalseJunit5(boolean result) {
		assertFalse(result);
	}
}
// === end ===

// === case: assert_equals_true_junit5 ===
// imports: static org.junit.jupiter.api.Assertions.assertEquals
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class InputSpecificApiAssertAssertEqualsTrueJunit5SliceViolation {
	void assertEqualsTrueJunit5(boolean result) {
		assertTrue(result);
	}
}
// === end ===

// === case: assert_equals_wildcard_with_trailing_message_null_junit5 ===
// imports: static org.junit.jupiter.api.Assertions.*
class InputSpecificApiAssertEqualsWildcardWithTrailingMessageNullJunit5SliceViolation {
	void m(Object value) {
		assertNull(value, "msg");
	}
}
// === end ===

// === case: assert_equals_wildcard_with_trailing_message_null_reversed_junit5 ===
// imports: static org.junit.jupiter.api.Assertions.*
class InputSpecificApiAssertEqualsWildcardWithTrailingMessageNullReversedJunit5SliceViolation {
	void m(Object value) {
		assertNull(value, "msg");
	}
}
// === end ===

// === case: assert_equals_with_trailing_message_false_junit5 ===
// imports: static org.junit.jupiter.api.Assertions.assertEquals
// imports: static org.junit.jupiter.api.Assertions.assertFalse
class InputSpecificApiAssertEqualsWithTrailingMessageFalseJunit5SliceViolation {
	void m() {
		assertFalse(1 == 2, "msg");
	}
}
// === end ===

// === case: assert_equals_with_trailing_message_false_reversed_junit5 ===
// imports: static org.junit.jupiter.api.Assertions.assertEquals
// imports: static org.junit.jupiter.api.Assertions.assertFalse
class InputSpecificApiAssertEqualsWithTrailingMessageFalseReversedJunit5SliceViolation {
	void m(boolean flag) {
		assertFalse(flag, "msg");
	}
}
// === end ===

// === case: assert_equals_with_trailing_message_null_junit5 ===
// imports: static org.junit.jupiter.api.Assertions.assertEquals
// imports: static org.junit.jupiter.api.Assertions.assertNull
class InputSpecificApiAssertEqualsWithTrailingMessageNullJunit5SliceViolation {
	void m() {
		assertNull(new Object(), "msg");
	}
}
// === end ===

// === case: assert_equals_with_trailing_message_null_reversed_junit5 ===
// imports: static org.junit.jupiter.api.Assertions.assertEquals
// imports: static org.junit.jupiter.api.Assertions.assertNull
class InputSpecificApiAssertEqualsWithTrailingMessageNullReversedJunit5SliceViolation {
	void m(Object value) {
		assertNull(value, "msg");
	}
}
// === end ===

// === case: assert_equals_with_trailing_message_true_junit5 ===
// imports: static org.junit.jupiter.api.Assertions.assertEquals
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class InputSpecificApiAssertEqualsWithTrailingMessageTrueJunit5SliceViolation {
	void m() {
		assertTrue(1 == 1, "msg");
	}
}
// === end ===

// === case: assert_equals_with_trailing_message_true_reversed_junit5 ===
// imports: static org.junit.jupiter.api.Assertions.assertEquals
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class InputSpecificApiAssertEqualsWithTrailingMessageTrueReversedJunit5SliceViolation {
	void m(boolean flag) {
		assertTrue(flag, "msg");
	}
}
// === end ===

// === case: assert_not_equals_null_junit5 ===
// imports: static org.junit.jupiter.api.Assertions.assertNotEquals
// imports: static org.junit.jupiter.api.Assertions.assertNotNull
class InputSpecificApiAssertAssertNotEqualsNullJunit5SliceViolation {
	void assertNotEqualsNullJunit5(Object result) {
		assertNotNull(result);
	}
}
// === end ===

// === case: assert_not_equals_with_trailing_message_false_junit5 ===
// imports: static org.junit.jupiter.api.Assertions.assertNotEquals
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class InputSpecificApiAssertNotEqualsWithTrailingMessageFalseJunit5SliceViolation {
	void m() {
		assertTrue(1 == 1, "msg");
	}
}
// === end ===

// === case: assert_not_equals_with_trailing_message_null_junit5 ===
// imports: static org.junit.jupiter.api.Assertions.assertNotEquals
// imports: static org.junit.jupiter.api.Assertions.assertNotNull
class InputSpecificApiAssertNotEqualsWithTrailingMessageNullJunit5SliceViolation {
	void m() {
		assertNotNull(new Object(), "msg");
	}
}
// === end ===

// === case: assert_not_equals_with_trailing_message_true_junit5 ===
// imports: static org.junit.jupiter.api.Assertions.assertNotEquals
// imports: static org.junit.jupiter.api.Assertions.assertFalse
class InputSpecificApiAssertNotEqualsWithTrailingMessageTrueJunit5SliceViolation {
	void m() {
		assertFalse(1 == 2, "msg");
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
// imports: static org.junit.jupiter.api.Assertions.assertNotNull
class InputSpecificApiAssertAssertNotSameNullJunit5SliceViolation {
	void assertNotSameNullJunit5(Object result) {
		assertNotNull(result);
	}
}
// === end ===

// === case: assert_not_same_with_trailing_message_junit5 ===
// imports: static org.junit.jupiter.api.Assertions.assertNotSame
// imports: static org.junit.jupiter.api.Assertions.assertNotNull
class InputSpecificApiAssertNotSameWithTrailingMessageJunit5SliceViolation {
	void m() {
		assertNotNull(new Object(), "msg");
	}
}
// === end ===

// === case: assert_same_null_junit5 ===
// imports: static org.junit.jupiter.api.Assertions.assertSame
// imports: static org.junit.jupiter.api.Assertions.assertNull
class InputSpecificApiAssertAssertSameNullJunit5SliceViolation {
	void assertSameNullJunit5(Object result) {
		assertNull(result);
	}
}
// === end ===

// === case: assert_same_with_trailing_message_junit5 ===
// imports: static org.junit.jupiter.api.Assertions.assertSame
// imports: static org.junit.jupiter.api.Assertions.assertNull
class InputSpecificApiAssertSameWithTrailingMessageJunit5SliceViolation {
	void m() {
		assertNull(new Object(), "msg");
	}
}
// === end ===

// === case: qualified_assertions_fqcn_null_junit5 ===
class InputSpecificApiAssertQualifiedAssertionsFqcnNullJunit5SliceViolation {
	void m(Object value) {
		org.junit.jupiter.api.Assertions.assertNull(value);
	}
}
// === end ===

// === case: qualified_assertions_fqcn_with_trailing_message_null_junit5 ===
class InputSpecificApiAssertQualifiedAssertionsFqcnWithTrailingMessageNullJunit5SliceViolation {
	void m(Object value) {
		org.junit.jupiter.api.Assertions.assertNull(value, "msg");
	}
}
// === end ===

// === case: qualified_assertions_fqcn_with_trailing_message_null_reversed_junit5 ===
class InputSpecificApiAssertQualifiedAssertionsFqcnWithTrailingMessageNullReversedJunit5SliceViolation {
	void m(Object value) {
		org.junit.jupiter.api.Assertions.assertNull(value, "msg");
	}
}
// === end ===