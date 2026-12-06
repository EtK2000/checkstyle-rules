// === case: assert_equals_true_logical_not_operand ===
// imports: static org.junit.Assert.assertFalse
class InputSpecificApiAssertEqualsTrueLogicalNotOperandSliceViolation {
	void m(boolean flag) {
		assertFalse(flag);
	}
}
// === end ===

// === case: assert_equals_true_negated_logical_and_operand ===
// imports: static org.junit.Assert.assertFalse
class InputSpecificApiAssertEqualsTrueNegatedLogicalAndOperandSliceViolation {
	void m(boolean p, boolean q) {
		assertFalse(p && q);
	}
}
// === end ===