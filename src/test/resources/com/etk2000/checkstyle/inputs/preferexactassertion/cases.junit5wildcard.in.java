package com.etk2000.checkstyle.inputs.preferexactassertion;

// === case: junit5_wildcard_unqualified_comparison_fires ===
// skip-reason: cannot rewrite the assertion: a comparison needs the operand types to rewrite
// imports: static org.junit.jupiter.api.Assertions.*
class Junit5WildcardUnqualifiedComparisonFiresSlice {
	void m() {
		assertTrue(1 > 0); // violation: Use 'assertEquals' against an exact expected value instead of 'assertTrue' with '>'.
	}
}
// === end ===

// === case: junit5_wildcard_unqualified_instanceof_fires ===
// imports: static org.junit.jupiter.api.Assertions.*
class Junit5WildcardUnqualifiedInstanceofFiresSlice {
	void m(Object o) {
		assertTrue(o instanceof String); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===