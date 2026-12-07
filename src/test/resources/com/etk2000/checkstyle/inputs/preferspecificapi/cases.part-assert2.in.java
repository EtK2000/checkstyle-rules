package com.etk2000.checkstyle.inputs.preferspecificapi;

// === case: assert_equals_true_enum_constant_boolean_reads ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertEqualsTrueEnumConstantBooleanReadsSliceViolation {
	enum Palette {
		LIGHT;

		static void inside() {
			assertEquals(true, LIGHT.enabled); // violation: Use 'assertTrue' instead of 'assertEquals' with a 'true' literal.
			assertEquals(true, LIGHT.isOn()); // violation: Use 'assertTrue' instead of 'assertEquals' with a 'true' literal.
		}

		boolean enabled = true;

		boolean isOn() {
			return enabled;
		}
	}

	void outside() {
		assertEquals(true, Palette.LIGHT.enabled); // violation: Use 'assertTrue' instead of 'assertEquals' with a 'true' literal.
	}
}
// === end ===

// === case: assert_equals_true_greater_equal_operand ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertEqualsTrueGreaterEqualOperandSliceViolation {
	void m(int a, int b) {
		assertEquals(true, a >= b); // violation: Use 'assertTrue' instead of 'assertEquals' with a 'true' literal.
	}
}
// === end ===

// === case: assert_equals_true_greater_than_operand ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertEqualsTrueGreaterThanOperandSliceViolation {
	void m(int a, int b) {
		assertEquals(true, a > b); // violation: Use 'assertTrue' instead of 'assertEquals' with a 'true' literal.
	}
}
// === end ===

// === case: assert_equals_true_instanceof_operand ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertEqualsTrueInstanceofOperandSliceViolation {
	void m(Object o) {
		assertEquals(true, o instanceof String); // violation: Use 'assertTrue' instead of 'assertEquals' with a 'true' literal.
	}
}
// === end ===

// === case: assert_equals_true_instanceof_pattern_operand ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertEqualsTrueInstanceofPatternOperandSliceViolation {
	void m(Object o) {
		assertEquals(true, o instanceof String text); // violation: Use 'assertTrue' instead of 'assertEquals' with a 'true' literal.
	}
}
// === end ===

// === case: assert_equals_true_less_equal_operand ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertEqualsTrueLessEqualOperandSliceViolation {
	void m(int a, int b) {
		assertEquals(true, a <= b); // violation: Use 'assertTrue' instead of 'assertEquals' with a 'true' literal.
	}
}
// === end ===

// === case: assert_equals_true_less_than_operand ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertEqualsTrueLessThanOperandSliceViolation {
	void m(int a, int b) {
		assertEquals(true, a < b); // violation: Use 'assertTrue' instead of 'assertEquals' with a 'true' literal.
	}
}
// === end ===

// === case: assert_equals_true_less_than_operand_reversed ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertEqualsTrueLessThanOperandReversedSliceViolation {
	void m(int a, int b) {
		assertEquals(a < b, true); // violation: Use 'assertTrue' instead of 'assertEquals' with a 'true' literal.
	}
}
// === end ===

// === case: assert_equals_true_logical_and_operand ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertEqualsTrueLogicalAndOperandSliceViolation {
	void m(boolean p, boolean q) {
		assertEquals(true, p && q); // violation: Use 'assertTrue' instead of 'assertEquals' with a 'true' literal.
	}
}
// === end ===

// === case: assert_equals_true_logical_not_operand ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertEqualsTrueLogicalNotOperandSliceViolation {
	void m(boolean flag) {
		assertEquals(true, !flag); // violation: Use 'assertTrue' instead of 'assertEquals' with a 'true' literal.
	}
}
// === end ===

// === case: assert_equals_true_logical_or_operand ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertEqualsTrueLogicalOrOperandSliceViolation {
	void m(boolean p, boolean q) {
		assertEquals(true, p || q); // violation: Use 'assertTrue' instead of 'assertEquals' with a 'true' literal.
	}
}
// === end ===

// === case: assert_equals_true_mixed_ternary ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertEqualsTrueMixedTernarySliceViolation {
	void m(boolean pick, boolean flag, Boolean boxed) {
		assertEquals(true, pick ? flag : boxed); // violation: Use 'assertTrue' instead of 'assertEquals' with a 'true' literal.
	}
}
// === end ===

// === case: assert_equals_true_multiline_switch_operand ===
// skip-reason: cannot rewrite: unrecognized API pattern
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertEqualsTrueMultilineSwitchOperandSliceViolation {
	void m(int k, int a, int b) {
		assertEquals( // violation: Use 'assertTrue' instead of 'assertEquals' with a 'true' literal.
				true,
				switch (k) {
					case 1 -> a < b;
					default -> a > b;
				}
		);
	}
}
// === end ===

// === case: assert_equals_true_negated_logical_and_operand ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertEqualsTrueNegatedLogicalAndOperandSliceViolation {
	void m(boolean p, boolean q) {
		assertEquals(true, !(p && q)); // violation: Use 'assertTrue' instead of 'assertEquals' with a 'true' literal.
	}
}
// === end ===

// === case: assert_equals_true_not_equal_operand ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertEqualsTrueNotEqualOperandSliceViolation {
	void m(int a, int b) {
		assertEquals(true, a != b); // violation: Use 'assertTrue' instead of 'assertEquals' with a 'true' literal.
	}
}
// === end ===

// === case: assert_equals_true_parenthesized_comparison_operand ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertEqualsTrueParenthesizedComparisonOperandSliceViolation {
	void m(int a, int b) {
		assertEquals(true, ((a < b))); // violation: Use 'assertTrue' instead of 'assertEquals' with a 'true' literal.
	}
}
// === end ===

// === case: assert_equals_true_parenthesized_literal ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertEqualsTrueParenthesizedLiteralSliceViolation {
	void m(boolean flag) {
		assertEquals((true), flag); // violation: Use 'assertTrue' instead of 'assertEquals' with a 'true' literal.
	}
}
// === end ===

// === case: assert_equals_true_reversed ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertAssertEqualsTrueReversedSliceViolation {
	void assertEqualsTrueReversed() {
		assertEquals(1 == 1, true); // violation: Use 'assertTrue' instead of 'assertEquals' with a 'true' literal.
	}
}
// === end ===

// === case: assert_equals_true_same_file_boolean_method ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertEqualsTrueSameFileBooleanMethodSliceViolation {
	void m() {
		assertEquals(true, ready()); // violation: Use 'assertTrue' instead of 'assertEquals' with a 'true' literal.
	}

	boolean ready() {
		return hashCode() > 0;
	}
}
// === end ===

// === case: assert_equals_true_static_boolean_call ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertEqualsTrueStaticBooleanCallSliceViolation {
	void m(String text) {
		assertEquals(true, Boolean.parseBoolean(text)); // violation: Use 'assertTrue' instead of 'assertEquals' with a 'true' literal.
	}
}
// === end ===

// === case: assert_equals_true_switch_comparison_arms ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertEqualsTrueSwitchComparisonArmsSliceViolation {
	void m(int k, int a, int b) {
		final var picked = switch (k) {
			case 1 -> a < b;
			default -> a > b;
		};
		assertEquals(true, picked); // violation: Use 'assertTrue' instead of 'assertEquals' with a 'true' literal.
	}
}
// === end ===

// === case: assert_equals_true_ternary_comparison_arms ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertEqualsTrueTernaryComparisonArmsSliceViolation {
	void m(boolean pick, int a, int b) {
		assertEquals(true, pick ? a < b : a > b); // violation: Use 'assertTrue' instead of 'assertEquals' with a 'true' literal.
	}
}
// === end ===

// === case: assert_equals_true_var_local_from_boolean_call ===
// imports: java.util.List
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertEqualsTrueVarLocalFromBooleanCallSliceViolation {
	void m(List<String> list) {
		final var done = list.isEmpty();
		assertEquals(true, done); // violation: Use 'assertTrue' instead of 'assertEquals' with a 'true' literal.
	}
}
// === end ===

// === case: assert_equals_true_var_local_from_comparison ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertEqualsTrueVarLocalFromComparisonSliceViolation {
	void m(int a, int b) {
		final var same = a == b;
		assertEquals(true, same); // violation: Use 'assertTrue' instead of 'assertEquals' with a 'true' literal.
	}
}
// === end ===

// === case: assert_equals_wildcard_with_message_null ===
// imports: static org.junit.Assert.*
class InputSpecificApiAssertEqualsWildcardWithMessageNullSliceViolation {
	void m(Object value) {
		assertEquals("msg", null, value); // violation: Use 'assertNull' instead of 'assertEquals' with a 'null' literal.
	}
}
// === end ===

// === case: assert_equals_wildcard_with_message_null_reversed ===
// imports: static org.junit.Assert.*
class InputSpecificApiAssertEqualsWildcardWithMessageNullReversedSliceViolation {
	void m(Object value) {
		assertEquals("msg", value, null); // violation: Use 'assertNull' instead of 'assertEquals' with a 'null' literal.
	}
}
// === end ===

// === case: assert_equals_with_message_false ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertAssertEqualsWithMessageFalseSliceViolation {
	void assertEqualsWithMessageFalse() {
		assertEquals("msg", false, 1 == 2); // violation: Use 'assertFalse' instead of 'assertEquals' with a 'false' literal.
	}
}
// === end ===

// === case: assert_equals_with_message_false_reversed ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertAssertEqualsWithMessageFalseReversedSliceViolation {
	void assertEqualsWithMessageFalseReversed() {
		assertEquals("msg", 1 == 2, false); // violation: Use 'assertFalse' instead of 'assertEquals' with a 'false' literal.
	}
}
// === end ===

// === case: assert_equals_with_message_null ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertAssertEqualsWithMessageNullSliceViolation {
	void assertEqualsWithMessageNull() {
		assertEquals("msg", null, new Object()); // violation: Use 'assertNull' instead of 'assertEquals' with a 'null' literal.
	}
}
// === end ===

// === case: assert_equals_with_message_null_reversed ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertAssertEqualsWithMessageNullReversedSliceViolation {
	void assertEqualsWithMessageNullReversed() {
		assertEquals("msg", new Object(), null); // violation: Use 'assertNull' instead of 'assertEquals' with a 'null' literal.
	}
}
// === end ===

// === case: assert_equals_with_message_true ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertAssertEqualsWithMessageTrueSliceViolation {
	void assertEqualsWithMessageTrue() {
		assertEquals("msg", true, 1 == 1); // violation: Use 'assertTrue' instead of 'assertEquals' with a 'true' literal.
	}
}
// === end ===

// === case: assert_equals_with_message_true_boolean_parameter ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertEqualsWithMessageTrueBooleanParameterSliceViolation {
	void m(boolean flag) {
		assertEquals("msg", true, flag); // violation: Use 'assertTrue' instead of 'assertEquals' with a 'true' literal.
	}
}
// === end ===

// === case: assert_equals_with_message_true_reversed ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertAssertEqualsWithMessageTrueReversedSliceViolation {
	void assertEqualsWithMessageTrueReversed() {
		assertEquals("msg", 1 == 1, true); // violation: Use 'assertTrue' instead of 'assertEquals' with a 'true' literal.
	}
}
// === end ===

// === case: assert_extends_unrelated_classpath_class ===
// imports: java.util.ArrayList
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertExtendsUnrelatedClasspathClassSliceViolation extends ArrayList<String> {
	void m(Object value) {
		assertEquals(null, value); // violation: Use 'assertNull' instead of 'assertEquals' with a 'null' literal.
	}
}
// === end ===

// === case: assert_in_anonymous_class_method ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertInAnonymousClassMethodSliceViolation {
	void m(Object value) {
		final var probe = new Object() {
			void run() {
				assertEquals(null, value); // violation: Use 'assertNull' instead of 'assertEquals' with a 'null' literal.
			}
		};
		probe.run();
	}
}
// === end ===

// === case: assert_in_class_implementing_interface_with_static_assert_equals ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathAssertEqualsInterfaceStatic
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertInClassImplementingInterfaceWithStaticAssertEqualsSliceViolation implements ClasspathAssertEqualsInterfaceStatic {
	void m(Object value) {
		assertEquals(null, value); // violation: Use 'assertNull' instead of 'assertEquals' with a 'null' literal.
	}
}
// === end ===

// === case: assert_literal_first_pattern_in_comment_not_anchored ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertAssertLiteralFirstPatternInCommentNotAnchoredSliceViolation {
	void m() {
		/* assertEquals(true, x) */ assertEquals(true, 1 == 1); // violation: Use 'assertTrue' instead of 'assertEquals' with a 'true' literal.
	}
}
// === end ===

// === case: assert_literal_last_pattern_in_comment_not_anchored ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertAssertLiteralLastPatternInCommentNotAnchoredSliceViolation {
	void m(boolean b) {
		/* assertEquals(x, true) */ assertEquals(b, true); // violation: Use 'assertTrue' instead of 'assertEquals' with a 'true' literal.
	}
}
// === end ===

// === case: assert_literal_middle_pattern_in_comment_not_anchored ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertAssertLiteralMiddlePatternInCommentNotAnchoredSliceViolation {
	void m() {
		/* assertEquals(a, null, b) */ assertEquals("msg", null, new Object()); // violation: Use 'assertNull' instead of 'assertEquals' with a 'null' literal.
	}
}
// === end ===

// === case: assert_not_equals_false ===
// imports: static org.junit.Assert.assertNotEquals
class InputSpecificApiAssertAssertNotEqualsFalseSliceViolation {
	void assertNotEqualsFalse() {
		assertNotEquals(false, 1 == 1); // violation: Use 'assertTrue' instead of 'assertNotEquals' with a 'false' literal.
	}
}
// === end ===

// === case: assert_not_equals_false_reversed ===
// imports: static org.junit.Assert.assertNotEquals
class InputSpecificApiAssertAssertNotEqualsFalseReversedSliceViolation {
	void assertNotEqualsFalseReversed() {
		assertNotEquals(1 == 1, false); // violation: Use 'assertTrue' instead of 'assertNotEquals' with a 'false' literal.
	}
}
// === end ===

// === case: assert_not_equals_null ===
// imports: static org.junit.Assert.assertNotEquals
class InputSpecificApiAssertAssertNotEqualsNullSliceViolation {
	void assertNotEqualsNull() {
		assertNotEquals(null, new Object()); // violation: Use 'assertNotNull' instead of 'assertNotEquals' with a 'null' literal.
	}
}
// === end ===

// === case: assert_not_equals_null_boxed_boolean ===
// imports: static org.junit.Assert.assertNotEquals
class InputSpecificApiAssertNotEqualsNullBoxedBooleanSliceViolation {
	void m(Boolean boxed) {
		assertNotEquals(null, boxed); // violation: Use 'assertNotNull' instead of 'assertNotEquals' with a 'null' literal.
	}
}
// === end ===

// === case: assert_not_equals_null_reversed ===
// imports: static org.junit.Assert.assertNotEquals
class InputSpecificApiAssertAssertNotEqualsNullReversedSliceViolation {
	void assertNotEqualsNullReversed() {
		assertNotEquals(new Object(), null); // violation: Use 'assertNotNull' instead of 'assertNotEquals' with a 'null' literal.
	}
}
// === end ===

// === case: assert_not_equals_true ===
// imports: static org.junit.Assert.assertNotEquals
class InputSpecificApiAssertAssertNotEqualsTrueSliceViolation {
	void assertNotEqualsTrue() {
		assertNotEquals(true, 1 == 2); // violation: Use 'assertFalse' instead of 'assertNotEquals' with a 'true' literal.
	}
}
// === end ===

// === case: assert_not_equals_true_reversed ===
// imports: static org.junit.Assert.assertNotEquals
class InputSpecificApiAssertAssertNotEqualsTrueReversedSliceViolation {
	void assertNotEqualsTrueReversed() {
		assertNotEquals(1 == 2, true); // violation: Use 'assertFalse' instead of 'assertNotEquals' with a 'true' literal.
	}
}
// === end ===

// === case: assert_not_equals_with_message_false ===
// imports: static org.junit.Assert.assertNotEquals
class InputSpecificApiAssertAssertNotEqualsWithMessageFalseSliceViolation {
	void assertNotEqualsWithMessageFalse() {
		assertNotEquals("msg", false, 1 == 1); // violation: Use 'assertTrue' instead of 'assertNotEquals' with a 'false' literal.
	}
}
// === end ===

// === case: assert_not_equals_with_message_false_reversed ===
// imports: static org.junit.Assert.assertNotEquals
class InputSpecificApiAssertAssertNotEqualsWithMessageFalseReversedSliceViolation {
	void assertNotEqualsWithMessageFalseReversed() {
		assertNotEquals("msg", 1 == 1, false); // violation: Use 'assertTrue' instead of 'assertNotEquals' with a 'false' literal.
	}
}
// === end ===

// === case: assert_not_equals_with_message_null ===
// imports: static org.junit.Assert.assertNotEquals
class InputSpecificApiAssertAssertNotEqualsWithMessageNullSliceViolation {
	void assertNotEqualsWithMessageNull() {
		assertNotEquals("msg", null, new Object()); // violation: Use 'assertNotNull' instead of 'assertNotEquals' with a 'null' literal.
	}
}
// === end ===

// === case: assert_not_equals_with_message_null_reversed ===
// imports: static org.junit.Assert.assertNotEquals
class InputSpecificApiAssertAssertNotEqualsWithMessageNullReversedSliceViolation {
	void assertNotEqualsWithMessageNullReversed() {
		assertNotEquals("msg", new Object(), null); // violation: Use 'assertNotNull' instead of 'assertNotEquals' with a 'null' literal.
	}
}
// === end ===

// === case: assert_not_equals_with_message_true ===
// imports: static org.junit.Assert.assertNotEquals
class InputSpecificApiAssertAssertNotEqualsWithMessageTrueSliceViolation {
	void assertNotEqualsWithMessageTrue() {
		assertNotEquals("msg", true, 1 == 2); // violation: Use 'assertFalse' instead of 'assertNotEquals' with a 'true' literal.
	}
}
// === end ===

// === case: assert_not_equals_with_message_true_reversed ===
// imports: static org.junit.Assert.assertNotEquals
class InputSpecificApiAssertAssertNotEqualsWithMessageTrueReversedSliceViolation {
	void assertNotEqualsWithMessageTrueReversed() {
		assertNotEquals("msg", 1 == 2, true); // violation: Use 'assertFalse' instead of 'assertNotEquals' with a 'true' literal.
	}
}
// === end ===

// === case: assert_not_reported_bare_assert_null_in_message_slot ===
// imports: org.junit.Assert
class InputSpecificApiAssertNotReportedBareAssertNullInMessageSlotSliceViolation {
	void m(Object result) {
		Assert.assertEquals(null, "foo", result);
	}
}
// === end ===

// === case: assert_not_reported_bare_assert_receiver_on_demand_import ===
// imports: org.junit.*
class InputSpecificApiAssertNotReportedBareAssertReceiverOnDemandImportSliceViolation {
	void m(Object value) {
		Assert.assertEquals(null, value);
	}
}
// === end ===

// === case: assert_not_reported_bare_receiver_in_a_class_with_an_unreadable_supertype ===
// imports: com.nonexistent.Base
// imports: org.junit.Assert
class InputSpecificApiAssertNotReportedBareReceiverInAClassWithAnUnreadableSupertypeSliceViolation extends Base {
	void m(Object value) {
		Assert.assertEquals(null, value);
	}
}
// === end ===

// === case: assert_not_reported_bare_receiver_inherited_member_type ===
// imports: org.junit.Assert
class InputSpecificApiAssertNotReportedBareReceiverInheritedMemberTypeSliceViolation {
	static class Base {
		static class Assert {
			static void assertEquals(Object expected, Object actual) {
			}
		}
	}

	static class Sub extends Base {
		void m(Object value) {
			Assert.assertEquals(null, value);
		}
	}
}
// === end ===

// === case: assert_not_reported_bare_receiver_local_class_beside_junit_import ===
// imports: org.junit.Assert
class InputSpecificApiAssertNotReportedBareReceiverLocalClassBesideJunitImportSliceViolation {
	Class<?> holder() {
		return Assert.class;
	}

	void m(Object value) {
		class Assert {
			static void assertEquals(Object expected, Object actual) {
			}
		}

		Assert.assertEquals(null, value);
	}
}
// === end ===

// === case: assert_not_reported_bare_receiver_same_file_class ===
class InputSpecificApiAssertNotReportedBareReceiverSameFileClassSliceViolation {
	static class Assert {
		static void assertEquals(Object expected, Object actual) {
		}
	}

	void m(Object value) {
		Assert.assertEquals(null, value);
	}
}
// === end ===

// === case: assert_not_reported_bare_receiver_same_file_class_beside_junit_import ===
// imports: org.junit.Assert
class InputSpecificApiAssertNotReportedBareReceiverSameFileClassBesideJunitImportSliceViolation {
	static class Assert {
		static void assertEquals(Object expected, Object actual) {
		}
	}

	void m(Object value) {
		Assert.assertEquals(null, value);
	}
}
// === end ===

// === case: assert_not_reported_bare_receiver_same_file_enum_beside_junit_import ===
// imports: org.junit.Assert
class InputSpecificApiAssertNotReportedBareReceiverSameFileEnumBesideJunitImportSliceViolation {
	enum Assert {
		INSTANCE;

		static void assertEquals(Object expected, Object actual) {
		}
	}

	void m(Object value) {
		Assert.assertEquals(null, value);
	}
}
// === end ===

// === case: assert_not_reported_bare_receiver_same_file_interface_beside_junit_import ===
// imports: org.junit.Assert
class InputSpecificApiAssertNotReportedBareReceiverSameFileInterfaceBesideJunitImportSliceViolation {
	interface Assert {
		static void assertEquals(Object expected, Object actual) {
		}
	}

	void m(Object value) {
		Assert.assertEquals(null, value);
	}
}
// === end ===

// === case: assert_not_reported_bare_receiver_same_file_record_beside_junit_import ===
// imports: org.junit.Assert
class InputSpecificApiAssertNotReportedBareReceiverSameFileRecordBesideJunitImportSliceViolation {
	record Assert() {
		static void assertEquals(Object expected, Object actual) {
		}
	}

	void m(Object value) {
		Assert.assertEquals(null, value);
	}
}
// === end ===

// === case: assert_not_reported_bare_receiver_single_static_import_of_a_field_named_assert ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathTypeNamedFields.Assert
// imports: org.junit.Assert
class InputSpecificApiAssertNotReportedBareReceiverSingleStaticImportOfAFieldNamedAssertSliceViolation {
	void m(Object value) {
		Assert.assertEquals(null, value);
	}
}
// === end ===

// === case: assert_not_reported_bare_receiver_static_on_demand_import_of_an_unreadable_class ===
// imports: static com.nonexistent.Holder.*
// imports: org.junit.Assert
class InputSpecificApiAssertNotReportedBareReceiverStaticOnDemandImportOfAnUnreadableClassSliceViolation {
	void m(Object value) {
		Assert.assertEquals(null, value);
	}
}
// === end ===

// === case: assert_not_reported_bare_testng_assert_receiver ===
// imports: org.testng.Assert
class InputSpecificApiAssertNotReportedBareTestngAssertReceiverSliceViolation {
	void m(Object value) {
		Assert.assertEquals(null, value);
	}
}
// === end ===

// === case: assert_not_reported_both_junit_wildcards ===
// imports: static org.junit.Assert.*
// imports: static org.junit.jupiter.api.Assertions.*
class InputSpecificApiAssertNotReportedBothJunitWildcardsSliceViolation {
	void m(Object value) {
		assertEquals("msg", null, value);
	}
}
// === end ===

// === case: assert_not_reported_catch_parameter_obscures_imported_assert ===
// imports: org.junit.Assert
class InputSpecificApiAssertNotReportedCatchParameterObscuresImportedAssertSliceViolation {
	static class HelperException extends RuntimeException {
		void assertEquals(Object expected, Object actual) {
		}
	}

	Class<?> holder() {
		return Assert.class;
	}

	void m(Runnable action, Object value) {
		try {
			action.run();
		}
		catch (HelperException Assert) {
			Assert.assertEquals(null, value);
		}
	}
}
// === end ===

// === case: assert_not_reported_classpath_field_obscures_imported_assert ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathAssertField
// imports: org.junit.Assert
class InputSpecificApiAssertNotReportedClasspathFieldObscuresImportedAssertSliceViolation extends ClasspathAssertField {
	Class<?> holder() {
		return Assert.class;
	}

	void m(Object value) {
		Assert.assertEquals(null, value);
	}
}
// === end ===

// === case: assert_not_reported_classpath_inherited_member_type_shadows_imported_assert ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathAssertMemberType
// imports: org.junit.Assert
class InputSpecificApiAssertNotReportedClasspathInheritedMemberTypeShadowsImportedAssertSliceViolation extends ClasspathAssertMemberType {
	void m(Object value) {
		Assert.assertEquals(null, value);
	}
}
// === end ===

// === case: assert_not_reported_enum_constant_obscures_imported_assert ===
// imports: org.junit.Assert
class InputSpecificApiAssertNotReportedEnumConstantObscuresImportedAssertSliceViolation {
	enum Helper {
		Assert;

		void assertEquals(Object expected, Object actual) {
		}

		void m(Object value) {
			Assert.assertEquals(null, value);
		}
	}

	Class<?> holder() {
		return Assert.class;
	}
}
// === end ===

// === case: assert_not_reported_equals_false_boxed_boolean ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedEqualsFalseBoxedBooleanSliceViolation {
	void m(Boolean boxed) {
		assertEquals(false, boxed);
	}
}
// === end ===

// === case: assert_not_reported_equals_true_boxed_boolean ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedEqualsTrueBoxedBooleanSliceViolation {
	void m(Boolean boxed) {
		assertEquals(true, boxed);
	}
}
// === end ===

// === case: assert_not_reported_equals_true_enum_constant_boxed_field ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedEqualsTrueEnumConstantBoxedFieldSliceViolation {
	enum Palette {
		LIGHT;

		static void inside() {
			assertEquals(true, LIGHT.enabled);
		}

		Boolean enabled = true;
	}
}
// === end ===

// === case: assert_not_reported_equals_with_trailing_message_null ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedEqualsWithTrailingMessageNullSliceViolation {
	void m() {
		assertEquals(null, new Object(), "msg");
	}
}
// === end ===

// === case: assert_not_reported_extends_assert ===
// imports: org.junit.Assert
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedExtendsAssertSliceViolation extends Assert {
	void m(Object value) {
		assertEquals(null, value);
	}
}
// === end ===

// === case: assert_not_reported_extends_assert_without_static_import ===
// imports: org.junit.Assert
class InputSpecificApiAssertNotReportedExtendsAssertWithoutStaticImportSliceViolation extends Assert {
	void assertNotReportedExtendsAssertWithoutStaticImport(Object x) {
		assertEquals(null, x);
	}
}
// === end ===

// === case: assert_not_reported_extends_assertions ===
// imports: org.junit.jupiter.api.Assertions
// imports: static org.junit.jupiter.api.Assertions.assertEquals
class InputSpecificApiAssertNotReportedExtendsAssertionsSliceViolation extends Assertions {
	void m(Object value) {
		assertEquals(null, value);
	}
}
// === end ===

// === case: assert_not_reported_field_obscures_imported_assert ===
// imports: org.junit.Assert
class InputSpecificApiAssertNotReportedFieldObscuresImportedAssertSliceViolation {
	static class Helper {
		void assertEquals(Object expected, Object actual) {
		}
	}

	Helper Assert = new Helper();

	Class<?> holder() {
		return Assert.class;
	}

	void m(Object value) {
		Assert.assertEquals(null, value);
	}
}
// === end ===