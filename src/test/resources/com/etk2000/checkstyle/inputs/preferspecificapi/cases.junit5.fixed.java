// === case: qualified_assertions_fqcn_null_junit5 ===
// imports: org.junit.jupiter.api.Assertions
class InputSpecificApiAssertQualifiedAssertionsFqcnNullJunit5SliceViolation {
	void m(Object value) {
		Assertions.assertNull(value);
	}
}
// === end ===

// === case: qualified_assertions_fqcn_with_trailing_message_null_junit5 ===
// imports: org.junit.jupiter.api.Assertions
class InputSpecificApiAssertQualifiedAssertionsFqcnWithTrailingMessageNullJunit5SliceViolation {
	void m(Object value) {
		Assertions.assertNull(value, "msg");
	}
}
// === end ===

// === case: qualified_assertions_fqcn_with_trailing_message_null_reversed_junit5 ===
// imports: org.junit.jupiter.api.Assertions
class InputSpecificApiAssertQualifiedAssertionsFqcnWithTrailingMessageNullReversedJunit5SliceViolation {
	void m(Object value) {
		Assertions.assertNull(value, "msg");
	}
}
// === end ===