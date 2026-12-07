package com.etk2000.checkstyle.inputs.preferspecificapi;

// === case: assert_equals_true_enum_constant_boolean_reads ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertEqualsTrueEnumConstantBooleanReadsSliceViolation {
	enum Palette {
		LIGHT;

		static void inside() {
			assertTrue(LIGHT.enabled);
			assertTrue(LIGHT.isOn());
		}

		boolean enabled = true;

		boolean isOn() {
			return enabled;
		}
	}

	void outside() {
		assertTrue(Palette.LIGHT.enabled);
	}
}
// === end ===

// === case: assert_equals_true_greater_equal_operand ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertEqualsTrueGreaterEqualOperandSliceViolation {
	void m(int a, int b) {
		assertTrue(a >= b);
	}
}
// === end ===

// === case: assert_equals_true_greater_than_operand ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertEqualsTrueGreaterThanOperandSliceViolation {
	void m(int a, int b) {
		assertTrue(a > b);
	}
}
// === end ===

// === case: assert_equals_true_instanceof_operand ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertEqualsTrueInstanceofOperandSliceViolation {
	void m(Object o) {
		assertTrue(o instanceof String);
	}
}
// === end ===

// === case: assert_equals_true_instanceof_pattern_operand ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertEqualsTrueInstanceofPatternOperandSliceViolation {
	void m(Object o) {
		assertTrue(o instanceof String text);
	}
}
// === end ===

// === case: assert_equals_true_less_equal_operand ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertEqualsTrueLessEqualOperandSliceViolation {
	void m(int a, int b) {
		assertTrue(a <= b);
	}
}
// === end ===

// === case: assert_equals_true_less_than_operand ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertEqualsTrueLessThanOperandSliceViolation {
	void m(int a, int b) {
		assertTrue(a < b);
	}
}
// === end ===

// === case: assert_equals_true_less_than_operand_reversed ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertEqualsTrueLessThanOperandReversedSliceViolation {
	void m(int a, int b) {
		assertTrue(a < b);
	}
}
// === end ===

// === case: assert_equals_true_logical_and_operand ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertEqualsTrueLogicalAndOperandSliceViolation {
	void m(boolean p, boolean q) {
		assertTrue(p && q);
	}
}
// === end ===

// === case: assert_equals_true_logical_not_operand ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertEqualsTrueLogicalNotOperandSliceViolation {
	void m(boolean flag) {
		assertTrue(!flag);
	}
}
// === end ===

// === case: assert_equals_true_logical_or_operand ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertEqualsTrueLogicalOrOperandSliceViolation {
	void m(boolean p, boolean q) {
		assertTrue(p || q);
	}
}
// === end ===

// === case: assert_equals_true_mixed_ternary ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertEqualsTrueMixedTernarySliceViolation {
	void m(boolean pick, boolean flag, Boolean boxed) {
		assertTrue(pick ? flag : boxed);
	}
}
// === end ===

// === case: assert_equals_true_multiline_switch_operand ===
// skip-reason: cannot rewrite: unrecognized API pattern
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertEqualsTrueMultilineSwitchOperandSliceViolation {
	void m(int k, int a, int b) {
		assertEquals(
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
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertEqualsTrueNegatedLogicalAndOperandSliceViolation {
	void m(boolean p, boolean q) {
		assertTrue(!(p && q));
	}
}
// === end ===

// === case: assert_equals_true_not_equal_operand ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertEqualsTrueNotEqualOperandSliceViolation {
	void m(int a, int b) {
		assertTrue(a != b);
	}
}
// === end ===

// === case: assert_equals_true_parenthesized_comparison_operand ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertEqualsTrueParenthesizedComparisonOperandSliceViolation {
	void m(int a, int b) {
		assertTrue(((a < b)));
	}
}
// === end ===

// === case: assert_equals_true_parenthesized_literal ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertEqualsTrueParenthesizedLiteralSliceViolation {
	void m(boolean flag) {
		assertTrue(flag);
	}
}
// === end ===

// === case: assert_equals_true_reversed ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertAssertEqualsTrueReversedSliceViolation {
	void assertEqualsTrueReversed() {
		assertTrue(1 == 1);
	}
}
// === end ===

// === case: assert_equals_true_same_file_boolean_method ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertEqualsTrueSameFileBooleanMethodSliceViolation {
	void m() {
		assertTrue(ready());
	}

	boolean ready() {
		return hashCode() > 0;
	}
}
// === end ===

// === case: assert_equals_true_static_boolean_call ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertEqualsTrueStaticBooleanCallSliceViolation {
	void m(String text) {
		assertTrue(Boolean.parseBoolean(text));
	}
}
// === end ===

// === case: assert_equals_true_switch_comparison_arms ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertEqualsTrueSwitchComparisonArmsSliceViolation {
	void m(int k, int a, int b) {
		final var picked = switch (k) {
			case 1 -> a < b;
			default -> a > b;
		};
		assertTrue(picked);
	}
}
// === end ===

// === case: assert_equals_true_ternary_comparison_arms ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertEqualsTrueTernaryComparisonArmsSliceViolation {
	void m(boolean pick, int a, int b) {
		assertTrue(pick ? a < b : a > b);
	}
}
// === end ===

// === case: assert_equals_true_var_local_from_boolean_call ===
// imports: java.util.List
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertEqualsTrueVarLocalFromBooleanCallSliceViolation {
	void m(List<String> list) {
		final var done = list.isEmpty();
		assertTrue(done);
	}
}
// === end ===

// === case: assert_equals_true_var_local_from_comparison ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertEqualsTrueVarLocalFromComparisonSliceViolation {
	void m(int a, int b) {
		final var same = a == b;
		assertTrue(same);
	}
}
// === end ===

// === case: assert_equals_wildcard_with_message_null ===
// imports: static org.junit.Assert.*
class InputSpecificApiAssertEqualsWildcardWithMessageNullSliceViolation {
	void m(Object value) {
		assertNull("msg", value);
	}
}
// === end ===

// === case: assert_equals_wildcard_with_message_null_reversed ===
// imports: static org.junit.Assert.*
class InputSpecificApiAssertEqualsWildcardWithMessageNullReversedSliceViolation {
	void m(Object value) {
		assertNull("msg", value);
	}
}
// === end ===

// === case: assert_equals_with_message_false ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertFalse
class InputSpecificApiAssertAssertEqualsWithMessageFalseSliceViolation {
	void assertEqualsWithMessageFalse() {
		assertFalse("msg", 1 == 2);
	}
}
// === end ===

// === case: assert_equals_with_message_false_reversed ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertFalse
class InputSpecificApiAssertAssertEqualsWithMessageFalseReversedSliceViolation {
	void assertEqualsWithMessageFalseReversed() {
		assertFalse("msg", 1 == 2);
	}
}
// === end ===

// === case: assert_equals_with_message_null ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertNull
class InputSpecificApiAssertAssertEqualsWithMessageNullSliceViolation {
	void assertEqualsWithMessageNull() {
		assertNull("msg", new Object());
	}
}
// === end ===

// === case: assert_equals_with_message_null_reversed ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertNull
class InputSpecificApiAssertAssertEqualsWithMessageNullReversedSliceViolation {
	void assertEqualsWithMessageNullReversed() {
		assertNull("msg", new Object());
	}
}
// === end ===

// === case: assert_equals_with_message_true ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertAssertEqualsWithMessageTrueSliceViolation {
	void assertEqualsWithMessageTrue() {
		assertTrue("msg", 1 == 1);
	}
}
// === end ===

// === case: assert_equals_with_message_true_boolean_parameter ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertEqualsWithMessageTrueBooleanParameterSliceViolation {
	void m(boolean flag) {
		assertTrue("msg", flag);
	}
}
// === end ===

// === case: assert_equals_with_message_true_reversed ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertAssertEqualsWithMessageTrueReversedSliceViolation {
	void assertEqualsWithMessageTrueReversed() {
		assertTrue("msg", 1 == 1);
	}
}
// === end ===

// === case: assert_extends_unrelated_classpath_class ===
// imports: java.util.ArrayList
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertNull
class InputSpecificApiAssertExtendsUnrelatedClasspathClassSliceViolation extends ArrayList<String> {
	void m(Object value) {
		assertNull(value);
	}
}
// === end ===

// === case: assert_in_anonymous_class_method ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertNull
class InputSpecificApiAssertInAnonymousClassMethodSliceViolation {
	void m(Object value) {
		final var probe = new Object() {
			void run() {
				assertNull(value);
			}
		};
		probe.run();
	}
}
// === end ===

// === case: assert_in_class_implementing_interface_with_static_assert_equals ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathAssertEqualsInterfaceStatic
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertNull
class InputSpecificApiAssertInClassImplementingInterfaceWithStaticAssertEqualsSliceViolation implements ClasspathAssertEqualsInterfaceStatic {
	void m(Object value) {
		assertNull(value);
	}
}
// === end ===

// === case: assert_literal_first_pattern_in_comment_not_anchored ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertAssertLiteralFirstPatternInCommentNotAnchoredSliceViolation {
	void m() {
		/* assertEquals(true, x) */ assertTrue(1 == 1);
	}
}
// === end ===

// === case: assert_literal_last_pattern_in_comment_not_anchored ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertAssertLiteralLastPatternInCommentNotAnchoredSliceViolation {
	void m(boolean b) {
		/* assertEquals(x, true) */ assertTrue(b);
	}
}
// === end ===

// === case: assert_literal_middle_pattern_in_comment_not_anchored ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertNull
class InputSpecificApiAssertAssertLiteralMiddlePatternInCommentNotAnchoredSliceViolation {
	void m() {
		/* assertEquals(a, null, b) */ assertNull("msg", new Object());
	}
}
// === end ===

// === case: assert_not_equals_false ===
// imports: static org.junit.Assert.assertNotEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertAssertNotEqualsFalseSliceViolation {
	void assertNotEqualsFalse() {
		assertTrue(1 == 1);
	}
}
// === end ===

// === case: assert_not_equals_false_reversed ===
// imports: static org.junit.Assert.assertNotEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertAssertNotEqualsFalseReversedSliceViolation {
	void assertNotEqualsFalseReversed() {
		assertTrue(1 == 1);
	}
}
// === end ===

// === case: assert_not_equals_null ===
// imports: static org.junit.Assert.assertNotEquals
// imports: static org.junit.Assert.assertNotNull
class InputSpecificApiAssertAssertNotEqualsNullSliceViolation {
	void assertNotEqualsNull() {
		assertNotNull(new Object());
	}
}
// === end ===

// === case: assert_not_equals_null_boxed_boolean ===
// imports: static org.junit.Assert.assertNotEquals
// imports: static org.junit.Assert.assertNotNull
class InputSpecificApiAssertNotEqualsNullBoxedBooleanSliceViolation {
	void m(Boolean boxed) {
		assertNotNull(boxed);
	}
}
// === end ===

// === case: assert_not_equals_null_reversed ===
// imports: static org.junit.Assert.assertNotEquals
// imports: static org.junit.Assert.assertNotNull
class InputSpecificApiAssertAssertNotEqualsNullReversedSliceViolation {
	void assertNotEqualsNullReversed() {
		assertNotNull(new Object());
	}
}
// === end ===

// === case: assert_not_equals_true ===
// imports: static org.junit.Assert.assertNotEquals
// imports: static org.junit.Assert.assertFalse
class InputSpecificApiAssertAssertNotEqualsTrueSliceViolation {
	void assertNotEqualsTrue() {
		assertFalse(1 == 2);
	}
}
// === end ===

// === case: assert_not_equals_true_reversed ===
// imports: static org.junit.Assert.assertNotEquals
// imports: static org.junit.Assert.assertFalse
class InputSpecificApiAssertAssertNotEqualsTrueReversedSliceViolation {
	void assertNotEqualsTrueReversed() {
		assertFalse(1 == 2);
	}
}
// === end ===

// === case: assert_not_equals_with_message_false ===
// imports: static org.junit.Assert.assertNotEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertAssertNotEqualsWithMessageFalseSliceViolation {
	void assertNotEqualsWithMessageFalse() {
		assertTrue("msg", 1 == 1);
	}
}
// === end ===

// === case: assert_not_equals_with_message_false_reversed ===
// imports: static org.junit.Assert.assertNotEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertAssertNotEqualsWithMessageFalseReversedSliceViolation {
	void assertNotEqualsWithMessageFalseReversed() {
		assertTrue("msg", 1 == 1);
	}
}
// === end ===

// === case: assert_not_equals_with_message_null ===
// imports: static org.junit.Assert.assertNotEquals
// imports: static org.junit.Assert.assertNotNull
class InputSpecificApiAssertAssertNotEqualsWithMessageNullSliceViolation {
	void assertNotEqualsWithMessageNull() {
		assertNotNull("msg", new Object());
	}
}
// === end ===

// === case: assert_not_equals_with_message_null_reversed ===
// imports: static org.junit.Assert.assertNotEquals
// imports: static org.junit.Assert.assertNotNull
class InputSpecificApiAssertAssertNotEqualsWithMessageNullReversedSliceViolation {
	void assertNotEqualsWithMessageNullReversed() {
		assertNotNull("msg", new Object());
	}
}
// === end ===

// === case: assert_not_equals_with_message_true ===
// imports: static org.junit.Assert.assertNotEquals
// imports: static org.junit.Assert.assertFalse
class InputSpecificApiAssertAssertNotEqualsWithMessageTrueSliceViolation {
	void assertNotEqualsWithMessageTrue() {
		assertFalse("msg", 1 == 2);
	}
}
// === end ===

// === case: assert_not_equals_with_message_true_reversed ===
// imports: static org.junit.Assert.assertNotEquals
// imports: static org.junit.Assert.assertFalse
class InputSpecificApiAssertAssertNotEqualsWithMessageTrueReversedSliceViolation {
	void assertNotEqualsWithMessageTrueReversed() {
		assertFalse("msg", 1 == 2);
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