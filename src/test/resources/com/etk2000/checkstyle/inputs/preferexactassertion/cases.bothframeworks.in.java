package com.etk2000.checkstyle.inputs.preferexactassertion;

// === case: negation_both_frameworks_import_ambiguous ===
// skip-reason: cannot rewrite the assertion: both JUnit 4 and JUnit 5 assertions are statically imported
// imports: static org.junit.Assert.assertTrue
// imports: static org.junit.jupiter.api.Assertions.assertFalse
class NegationBothFrameworksImportAmbiguousSlice {
	void m(boolean flag) {
		assertTrue(!flag); // violation: Use 'assertFalse' instead of 'assertTrue' with a negated argument.
		// keeps the JUnit 5 import in use, so the unused-import fixer cannot resolve the ambiguity first
		assertFalse(flag);
	}
}
// === end ===

// === case: negation_both_frameworks_import_in_class_extending_junit_assertions_fixed ===
// imports: org.junit.jupiter.api.Assertions
// imports: static org.junit.Assert.assertTrue
// imports: static org.junit.jupiter.api.Assertions.assertFalse
class NegationBothFrameworksImportInClassExtendingJunitAssertionsFixedSlice extends Assertions {
	void m(boolean flag) {
		assertTrue(!flag); // violation: Use 'assertFalse' instead of 'assertTrue' with a negated argument.
		assertFalse(flag);
	}
}
// === end ===

// === case: negation_chain_both_frameworks_even_fixed ===
// imports: static org.junit.Assert.assertTrue
// imports: static org.junit.jupiter.api.Assertions.assertFalse
class NegationChainBothFrameworksEvenFixedSlice {
	void m(boolean flag) {
		assertTrue(!!flag); // violation: Remove the redundant negations from the 'assertTrue' argument.
		// keeps the JUnit 5 import in use, so the unused-import fixer cannot resolve the ambiguity first
		assertFalse(flag);
	}
}
// === end ===

// === case: negation_chain_both_frameworks_odd_ambiguous ===
// skip-reason: cannot rewrite the assertion: both JUnit 4 and JUnit 5 assertions are statically imported
// imports: static org.junit.Assert.assertTrue
// imports: static org.junit.jupiter.api.Assertions.assertFalse
class NegationChainBothFrameworksOddAmbiguousSlice {
	void m(boolean flag) {
		assertTrue(!!!flag); // violation: Use 'assertFalse' instead of 'assertTrue' with a negated argument.
		// keeps the JUnit 5 import in use, so the unused-import fixer cannot resolve the ambiguity first
		assertFalse(flag);
	}
}
// === end ===