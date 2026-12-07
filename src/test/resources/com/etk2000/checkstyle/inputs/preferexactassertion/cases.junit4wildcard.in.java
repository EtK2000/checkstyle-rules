package com.etk2000.checkstyle.inputs.preferexactassertion;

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