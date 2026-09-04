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

// === case: equals_empty_qualified_string_parameter ===
class InputSpecificApiStringMethodEqualsEmptyQualifiedStringParameterSliceViolation {
	void m(String s) {
		if (s.isEmpty())
			System.out.println("empty");
	}
}
// === end ===

// === case: shadowing_inverse_get_zero ===
// imports: java.util.List
// imports: java.util.Map
class InputSpecificApiReflectionShadowingInverseGetZeroSliceViolation {
	private final Map<Integer, String> shared = Map.of();

	void shadowingInverseGetZero(List<List<String>> lists) {
		lists.forEach(shared -> System.out.println(shared.getFirst()));
	}
}
// === end ===

// === case: strip_is_blank_qualified_string_parameter ===
class InputSpecificApiStripIsBlankQualifiedStringParameterSliceViolation {
	boolean m(String s) {
		return s.isBlank();
	}
}
// === end ===

// === case: to_array_qualified ===
// imports: java.util.List
class InputSpecificApiToArrayToArrayQualifiedSliceViolation {
	void toArrayQualified(List<String> list) {
		final var arr = list.toArray(String[]::new);
	}
}
// === end ===