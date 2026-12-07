package com.etk2000.checkstyle.inputs.preferexactassertion;

// === case: junit4_wildcard_comparison_in_class_extending_junit_assertions_fires ===
// skip-reason: cannot rewrite the assertion: a comparison needs the operand types to rewrite
// imports: org.junit.jupiter.api.Assertions
// imports: static org.junit.Assert.*
class Junit4WildcardComparisonInClassExtendingJunitAssertionsFiresSlice extends Assertions {
	void m(int a, int b) {
		assertTrue(a == b); // violation: Use 'assertEquals' instead of 'assertTrue' with '=='.
	}
}
// === end ===

// === case: junit4_wildcard_negation_in_class_extending_junit_assertions_fires ===
// imports: org.junit.jupiter.api.Assertions
// imports: static org.junit.Assert.*
class Junit4WildcardNegationInClassExtendingJunitAssertionsFiresSlice extends Assertions {
	void m(boolean flag) {
		assertTrue(!flag); // violation: Use 'assertFalse' instead of 'assertTrue' with a negated argument.
	}
}
// === end ===

// === case: junit4_wildcard_unqualified_comparison_fires ===
// skip-reason: cannot rewrite the assertion: a comparison needs the operand types to rewrite
// imports: static org.junit.Assert.*
class Junit4WildcardUnqualifiedComparisonFiresSlice {
	void m() {
		assertTrue(1 > 0); // violation: Use 'assertEquals' against an exact expected value instead of 'assertTrue' with '>'.
	}
}
// === end ===

// === case: junit4_wildcard_unqualified_negation_fires ===
// imports: static org.junit.Assert.*
class Junit4WildcardUnqualifiedNegationFiresSlice {
	void m(boolean flag) {
		assertTrue(!flag); // violation: Use 'assertFalse' instead of 'assertTrue' with a negated argument.
	}
}
// === end ===