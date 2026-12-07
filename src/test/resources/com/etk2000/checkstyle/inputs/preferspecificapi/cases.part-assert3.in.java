package com.etk2000.checkstyle.inputs.preferspecificapi;

// === case: assert_not_reported_for_each_variable_obscures_imported_assert ===
// imports: java.util.List
// imports: org.junit.Assert
class InputSpecificApiAssertNotReportedForEachVariableObscuresImportedAssertSliceViolation {
	static class Helper {
		void assertEquals(Object expected, Object actual) {
		}
	}

	Class<?> holder() {
		return Assert.class;
	}

	void m(List<Helper> helpers, Object value) {
		for (var Assert : helpers)
			Assert.assertEquals(null, value);
	}
}
// === end ===

// === case: assert_not_reported_helper_in_a_parameterized_inner_supertype ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedHelperInAParameterizedInnerSupertypeSliceViolation {
	static class Outer<T> {
		class Inner {
			void assertEquals(Object expected, Object actual) {
			}
		}
	}

	static class Sub extends Outer<Object>.Inner {
		Sub(Outer<Object> outer) {
			outer.super();
		}

		void m(Object value) {
			assertEquals(null, value);
		}
	}
}
// === end ===

// === case: assert_not_reported_helper_in_enclosing_superclass ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedHelperInEnclosingSuperclassSliceViolation {
	static class Base {
		static void assertEquals(Object expected, Object actual) {
		}
	}

	static class Sub extends Base {
		void m(Object value) {
			assertEquals(null, value);
		}
	}
}
// === end ===

// === case: assert_not_reported_helper_in_outer_class ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedHelperInOuterClassSliceViolation {
	static class Inner {
		void m(Object value) {
			assertEquals(null, value);
		}
	}

	static void assertEquals(Object expected, Object actual) {
	}
}
// === end ===

// === case: assert_not_reported_in_anonymous_subclass_of_a_helper ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedInAnonymousSubclassOfAHelperSliceViolation {
	static class Helper {
		void assertEquals(Object expected, Object actual) {
		}
	}

	Object m(Object value) {
		return new Helper() {
			void run() {
				assertEquals(null, value);
			}
		};
	}
}
// === end ===

// === case: assert_not_reported_inherited_field_obscures_imported_assert ===
// imports: org.junit.Assert
class InputSpecificApiAssertNotReportedInheritedFieldObscuresImportedAssertSliceViolation {
	static class Helper {
		void assertEquals(Object expected, Object actual) {
		}
	}

	static class Base {
		Helper Assert = new Helper();
	}

	static class Sub extends Base {
		void m(Object value) {
			Assert.assertEquals(null, value);
		}
	}

	Class<?> holder() {
		return Assert.class;
	}
}
// === end ===

// === case: assert_not_reported_junit3_only ===
// imports: static junit.framework.Assert.assertEquals
class InputSpecificApiAssertNotReportedJunit3OnlySliceViolation {
	void assertNotReportedJunit3Only(Object x) {
		assertEquals(null, x);
	}
}
// === end ===

// === case: assert_not_reported_junit_and_other_class_single_imports ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathAssertEqualsHolder.assertEquals
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedJunitAndOtherClassSingleImportsSliceViolation {
	void m(Object value) {
		assertEquals(null, value);
	}
}
// === end ===

// === case: assert_not_reported_junit_static_import_of_other_member ===
// imports: org.junit.Assert
// imports: static org.junit.Assert.assertNotEquals
class InputSpecificApiAssertNotReportedJunitStaticImportOfOtherMemberSliceViolation extends Assert {
	void assertNotReportedJunitStaticImportOfOtherMember(Object a, Object b, Object x) {
		assertNotEquals(a, b);
		assertEquals(null, x);
	}
}
// === end ===

// === case: assert_not_reported_junit_wildcard_beside_declaring_wildcard ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathAssertEqualsHolder.*
// imports: static org.junit.Assert.*
class InputSpecificApiAssertNotReportedJunitWildcardBesideDeclaringWildcardSliceViolation {
	void m(Object value) {
		assertEquals(null, value);
	}
}
// === end ===

// === case: assert_not_reported_junit_wildcard_beside_interface_static_wildcard ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathAssertEqualsInterfaceStatic.*
// imports: static org.junit.Assert.*
class InputSpecificApiAssertNotReportedJunitWildcardBesideInterfaceStaticWildcardSliceViolation {
	void m(Object value) {
		assertEquals(null, value);
	}
}
// === end ===

// === case: assert_not_reported_lambda_parameter_obscures_imported_assert ===
// imports: java.util.function.Consumer
// imports: org.junit.Assert
class InputSpecificApiAssertNotReportedLambdaParameterObscuresImportedAssertSliceViolation {
	static class Helper {
		void assertEquals(Object expected, Object actual) {
		}
	}

	Class<?> holder() {
		return Assert.class;
	}

	Consumer<Helper> m(Object value) {
		return Assert -> Assert.assertEquals(null, value);
	}
}
// === end ===

// === case: assert_not_reported_lookalike_import ===
// imports: static com.example.Helper.assertEquals
class InputSpecificApiAssertNotReportedLookalikeImportSliceViolation {
	void assertNotReportedLookalikeImport(Object x) {
		assertEquals(null, x);
	}
}
// === end ===

// === case: assert_not_reported_lookalike_imports_only ===
// imports: static com.example.Helper.assertEquals
// imports: static uk.example.Helper.assertSame
class InputSpecificApiAssertNotReportedLookalikeImportsOnlySliceViolation {
	void assertNotReportedLookalikeImportsOnly(Object a, Object b, Object x) {
		assertSame(a, b);
		assertEquals(null, x);
	}
}
// === end ===

// === case: assert_not_reported_lookalike_wildcard ===
// imports: static com.example.Helper.*
class InputSpecificApiAssertNotReportedLookalikeWildcardSliceViolation {
	void assertNotReportedLookalikeWildcard(Object x) {
		assertEquals(null, x);
	}
}
// === end ===

// === case: assert_not_reported_lookalike_wildcard_then_j4_wildcard ===
// imports: static com.example.Helper.*
// imports: static org.junit.Assert.*
class InputSpecificApiAssertNotReportedLookalikeWildcardThenJ4WildcardSliceViolation {
	void assertNotReportedLookalikeWildcardThenJ4Wildcard(Object x) {
		assertEquals(null, x);
	}
}
// === end ===

// === case: assert_not_reported_message_true_object_operand ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedMessageTrueObjectOperandSliceViolation {
	void m(Object value) {
		assertEquals("msg", true, value);
	}
}
// === end ===

// === case: assert_not_reported_multi_parameter_lambda_first_obscures_imported_assert ===
// imports: java.util.function.BiConsumer
// imports: org.junit.Assert
class InputSpecificApiAssertNotReportedMultiParameterLambdaFirstObscuresImportedAssertSliceViolation {
	static class Helper {
		void assertEquals(Object expected, Object actual) {
		}
	}

	Class<?> holder() {
		return Assert.class;
	}

	BiConsumer<Helper, Object> m() {
		return (Assert, value) -> Assert.assertEquals(null, value);
	}
}
// === end ===

// === case: assert_not_reported_multi_parameter_lambda_second_obscures_imported_assert ===
// imports: java.util.function.BiConsumer
// imports: org.junit.Assert
class InputSpecificApiAssertNotReportedMultiParameterLambdaSecondObscuresImportedAssertSliceViolation {
	static class Helper {
		void assertEquals(Object expected, Object actual) {
		}
	}

	Class<?> holder() {
		return Assert.class;
	}

	BiConsumer<Object, Helper> m() {
		return (value, Assert) -> Assert.assertEquals(null, value);
	}
}
// === end ===

// === case: assert_not_reported_negated_pattern_obscures_imported_assert ===
// imports: org.junit.Assert
class InputSpecificApiAssertNotReportedNegatedPatternObscuresImportedAssertSliceViolation {
	static class Helper {
		void assertEquals(Object expected, Object actual) {
		}
	}

	Class<?> holder() {
		return Assert.class;
	}

	void m(Object candidate, Object value) {
		if (!(candidate instanceof Helper Assert))
			return;

		Assert.assertEquals(null, value);
	}
}
// === end ===

// === case: assert_not_reported_non_static_junit_wildcard ===
// imports: org.junit.*
class InputSpecificApiAssertNotReportedNonStaticJunitWildcardSliceViolation extends Assert {
	void assertNotReportedNonStaticJunitWildcard(Object x) {
		assertEquals(null, x);
	}
}
// === end ===

// === case: assert_not_reported_not_equals_false_boxed_boolean ===
// imports: static org.junit.Assert.assertNotEquals
class InputSpecificApiAssertNotReportedNotEqualsFalseBoxedBooleanSliceViolation {
	void m(Boolean boxed) {
		assertNotEquals(false, boxed);
	}
}
// === end ===

// === case: assert_not_reported_not_equals_true_boxed_boolean ===
// imports: static org.junit.Assert.assertNotEquals
class InputSpecificApiAssertNotReportedNotEqualsTrueBoxedBooleanSliceViolation {
	void m(Boolean boxed) {
		assertNotEquals(true, boxed);
	}
}
// === end ===

// === case: assert_not_reported_not_equals_true_boxed_var_local ===
// imports: static org.junit.Assert.assertNotEquals
class InputSpecificApiAssertNotReportedNotEqualsTrueBoxedVarLocalSliceViolation {
	void m(String text) {
		final var boxed = Boolean.valueOf(text);
		assertNotEquals(true, boxed);
	}
}
// === end ===

// === case: assert_not_reported_not_equals_with_trailing_message_null ===
// imports: static org.junit.Assert.assertNotEquals
class InputSpecificApiAssertNotReportedNotEqualsWithTrailingMessageNullSliceViolation {
	void m() {
		assertNotEquals(null, new Object(), "msg");
	}
}
// === end ===

// === case: assert_not_reported_not_same_with_trailing_message ===
// imports: static org.junit.Assert.assertNotSame
class InputSpecificApiAssertNotReportedNotSameWithTrailingMessageSliceViolation {
	void m() {
		assertNotSame(null, new Object(), "msg");
	}
}
// === end ===

// === case: assert_not_reported_null_in_message_slot ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedNullInMessageSlotSliceViolation {
	void m(Object result) {
		assertEquals(null, "foo", result);
	}
}
// === end ===

// === case: assert_not_reported_null_message_object_operand_true ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedNullMessageObjectOperandTrueSliceViolation {
	void m(Object result) {
		assertEquals(null, result, true);
	}
}
// === end ===

// === case: assert_not_reported_parameter_obscures_imported_assert ===
// imports: org.junit.Assert
class InputSpecificApiAssertNotReportedParameterObscuresImportedAssertSliceViolation {
	static class Helper {
		void assertEquals(Object expected, Object actual) {
		}
	}

	Class<?> holder() {
		return Assert.class;
	}

	void m(Helper Assert, Object value) {
		Assert.assertEquals(null, value);
	}
}
// === end ===

// === case: assert_not_reported_pattern_obscures_imported_assert ===
// imports: org.junit.Assert
class InputSpecificApiAssertNotReportedPatternObscuresImportedAssertSliceViolation {
	static class Helper {
		void assertEquals(Object expected, Object actual) {
		}
	}

	Class<?> holder() {
		return Assert.class;
	}

	void m(Object candidate, Object value) {
		if (candidate instanceof Helper Assert)
			Assert.assertEquals(null, value);
	}
}
// === end ===

// === case: assert_not_reported_qualified_null_in_message_slot ===
class InputSpecificApiAssertNotReportedQualifiedNullInMessageSlotSliceViolation {
	void m(Object result) {
		org.junit.Assert.assertEquals(null, "foo", result);
	}
}
// === end ===

// === case: assert_not_reported_record_component_obscures_imported_assert ===
// imports: org.junit.Assert
class InputSpecificApiAssertNotReportedRecordComponentObscuresImportedAssertSliceViolation {
	static class Helper {
		void assertEquals(Object expected, Object actual) {
		}
	}

	record Wrapper(Helper Assert) {
		void m(Object value) {
			Assert.assertEquals(null, value);
		}
	}

	Class<?> holder() {
		return Assert.class;
	}
}
// === end ===

// === case: assert_not_reported_record_pattern_component_obscures_imported_assert ===
// imports: org.junit.Assert
class InputSpecificApiAssertNotReportedRecordPatternComponentObscuresImportedAssertSliceViolation {
	static class Helper {
		void assertEquals(Object expected, Object actual) {
		}
	}

	record Box(Helper inner) {}

	Class<?> holder() {
		return Assert.class;
	}

	void m(Object candidate, Object value) {
		if (candidate instanceof Box(Helper Assert))
			Assert.assertEquals(null, value);
	}
}
// === end ===

// === case: assert_not_reported_resource_obscures_imported_assert ===
// imports: org.junit.Assert
class InputSpecificApiAssertNotReportedResourceObscuresImportedAssertSliceViolation {
	static class Helper implements AutoCloseable {
		void assertEquals(Object expected, Object actual) {
		}

		@Override
		public void close() {
		}
	}

	Class<?> holder() {
		return Assert.class;
	}

	void m(Object value) {
		try (var Assert = new Helper()) {
			Assert.assertEquals(null, value);
		}
	}
}
// === end ===

// === case: assert_not_reported_same_file_helper ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedSameFileHelperSliceViolation {
	static void assertEquals(Object expected, Object actual) {
	}

	void m(Object value) {
		assertEquals(null, value);
	}
}
// === end ===

// === case: assert_not_reported_same_with_trailing_message ===
// imports: static org.junit.Assert.assertSame
class InputSpecificApiAssertNotReportedSameWithTrailingMessageSliceViolation {
	void m() {
		assertSame(null, new Object(), "msg");
	}
}
// === end ===

// === case: assert_not_reported_switch_record_pattern_component_obscures_imported_assert ===
// imports: org.junit.Assert
class InputSpecificApiAssertNotReportedSwitchRecordPatternComponentObscuresImportedAssertSliceViolation {
	static class Helper {
		void assertEquals(Object expected, Object actual) {
		}
	}

	record Box(Helper inner) {}

	Class<?> holder() {
		return Assert.class;
	}

	void m(Object candidate, Object value) {
		switch (candidate) {
			case Box(Helper Assert) -> Assert.assertEquals(null, value);
			default -> System.out.println(value);
		}
	}
}
// === end ===

// === case: assert_not_reported_testng_single_then_j4_wildcard ===
// imports: static org.testng.Assert.assertEquals
// imports: static org.junit.Assert.*
class InputSpecificApiAssertNotReportedTestngSingleThenJ4WildcardSliceViolation {
	void m(Object value) {
		assertEquals(null, value);
	}
}
// === end ===

// === case: assert_not_reported_true_bitwise_and_int_operands ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedTrueBitwiseAndIntOperandsSliceViolation {
	void m(int a, int b) {
		assertEquals(true, a & b);
	}
}
// === end ===

// === case: assert_not_reported_true_bitwise_and_parenthesized_left_unproven_right ===
// imports: java.util.Objects
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedTrueBitwiseAndParenthesizedLeftUnprovenRightSliceViolation {
	void m(boolean flag, Boolean boxed) {
		assertEquals(true, (flag) & Objects.requireNonNull(boxed));
	}
}
// === end ===

// === case: assert_not_reported_true_bitwise_not_operand ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedTrueBitwiseNotOperandSliceViolation {
	void m(int count) {
		assertEquals(true, ~count);
	}
}
// === end ===

// === case: assert_not_reported_true_bitwise_or_int_operands ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedTrueBitwiseOrIntOperandsSliceViolation {
	void m(int a, int b) {
		assertEquals(true, a | b);
	}
}
// === end ===

// === case: assert_not_reported_true_bitwise_xor_int_operands ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedTrueBitwiseXorIntOperandsSliceViolation {
	void m(int a, int b) {
		assertEquals(true, a ^ b);
	}
}
// === end ===

// === case: assert_not_reported_true_boolean_value_of ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedTrueBooleanValueOfSliceViolation {
	void m(String text) {
		assertEquals(true, Boolean.valueOf(text));
	}
}
// === end ===

// === case: assert_not_reported_true_boxed_cast ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedTrueBoxedCastSliceViolation {
	void m(Object value) {
		assertEquals(true, (Boolean) value);
	}
}
// === end ===

// === case: assert_not_reported_true_boxed_cast_literal ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedTrueBoxedCastLiteralSliceViolation {
	void m(boolean flag) {
		assertEquals((Boolean) true, flag);
	}
}
// === end ===

// === case: assert_not_reported_true_generic_operand ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedTrueGenericOperandSliceViolation {
	<T> void m(T value) {
		assertEquals(true, value);
	}
}
// === end ===

// === case: assert_not_reported_true_int_operand ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedTrueIntOperandSliceViolation {
	void m(int count) {
		assertEquals(true, count);
	}
}
// === end ===

// === case: assert_not_reported_true_map_boolean_value ===
// imports: java.util.Map
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedTrueMapBooleanValueSliceViolation {
	void m(Map<String, Boolean> flags) {
		assertEquals(true, flags.get("enabled"));
	}
}
// === end ===

// === case: assert_not_reported_true_map_object_value ===
// imports: java.util.Map
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedTrueMapObjectValueSliceViolation {
	void m(Map<String, Object> json) {
		assertEquals(true, json.get("enabled"));
	}
}
// === end ===

// === case: assert_not_reported_true_object_parameter ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedTrueObjectParameterSliceViolation {
	void m(Object value) {
		assertEquals(true, value);
	}
}
// === end ===

// === case: assert_not_reported_true_object_parameter_literal_last ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedTrueObjectParameterLiteralLastSliceViolation {
	void m(Object value) {
		assertEquals(value, true);
	}
}
// === end ===

// === case: assert_not_reported_true_string_operand ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedTrueStringOperandSliceViolation {
	void m(String text) {
		assertEquals(true, text);
	}
}
// === end ===

// === case: assert_not_reported_true_switch_boolean_and_boxed_arms ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedTrueSwitchBooleanAndBoxedArmsSliceViolation {
	void m(int k, boolean flag, Boolean boxed) {
		assertEquals(
				true,
				switch (k) {
					case 1 -> flag;
					default -> boxed;
				}
		);
	}
}
// === end ===

// === case: assert_not_reported_true_ternary_boxed_arms ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedTrueTernaryBoxedArmsSliceViolation {
	void m(boolean pick, Boolean boxed, Boolean other) {
		assertEquals(true, pick ? boxed : other);
	}
}
// === end ===

// === case: assert_not_reported_true_ternary_parenthesized_arm ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedTrueTernaryParenthesizedArmSliceViolation {
	void m(boolean pick, boolean flag, Boolean other) {
		assertEquals(true, pick ? (flag) : other);
	}
}
// === end ===

// === case: assert_not_reported_true_ternary_parenthesized_condition ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedTrueTernaryParenthesizedConditionSliceViolation {
	void m(boolean pick, boolean flag, Boolean other) {
		assertEquals(true, (pick) ? flag : other);
	}
}
// === end ===

// === case: assert_not_reported_true_unresolvable_call ===
// imports: com.nonexistent.Settings
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedTrueUnresolvableCallSliceViolation {
	void m(Settings settings) {
		assertEquals(true, settings.enabled());
	}
}
// === end ===

// === case: assert_not_reported_true_unresolvable_field ===
// imports: com.nonexistent.Settings
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedTrueUnresolvableFieldSliceViolation {
	void m(Settings settings) {
		assertEquals(true, settings.enabled);
	}
}
// === end ===

// === case: assert_not_reported_variable_obscures_imported_assert ===
// imports: org.junit.Assert
class InputSpecificApiAssertNotReportedVariableObscuresImportedAssertSliceViolation {
	static class Helper {
		void assertEquals(Object expected, Object actual) {
		}
	}

	Class<?> holder() {
		return Assert.class;
	}

	void m(Object value) {
		final var Assert = new Helper();
		Assert.assertEquals(null, value);
	}
}
// === end ===

// === case: assert_not_reported_wildcard_null_in_message_slot ===
// imports: static org.junit.Assert.*
class InputSpecificApiAssertNotReportedWildcardNullInMessageSlotSliceViolation {
	void m(Object result) {
		assertEquals(null, "foo", result);
	}
}
// === end ===

// === case: assert_not_same_null ===
// imports: static org.junit.Assert.assertNotSame
class InputSpecificApiAssertAssertNotSameNullSliceViolation {
	void assertNotSameNull() {
		assertNotSame(null, new Object()); // violation: Use 'assertNotNull' instead of 'assertNotSame' with a 'null' literal.
	}
}
// === end ===

// === case: assert_not_same_null_reversed ===
// imports: static org.junit.Assert.assertNotSame
class InputSpecificApiAssertAssertNotSameNullReversedSliceViolation {
	void assertNotSameNullReversed() {
		assertNotSame(new Object(), null); // violation: Use 'assertNotNull' instead of 'assertNotSame' with a 'null' literal.
	}
}
// === end ===

// === case: assert_not_same_with_message ===
// imports: static org.junit.Assert.assertNotSame
class InputSpecificApiAssertAssertNotSameWithMessageSliceViolation {
	void assertNotSameWithMessage() {
		assertNotSame("msg", null, new Object()); // violation: Use 'assertNotNull' instead of 'assertNotSame' with a 'null' literal.
	}
}
// === end ===

// === case: assert_not_same_with_message_reversed ===
// imports: static org.junit.Assert.assertNotSame
class InputSpecificApiAssertAssertNotSameWithMessageReversedSliceViolation {
	void assertNotSameWithMessageReversed() {
		assertNotSame("msg", new Object(), null); // violation: Use 'assertNotNull' instead of 'assertNotSame' with a 'null' literal.
	}
}
// === end ===

// === case: assert_qualified_beside_same_file_helper ===
// imports: org.junit.Assert
class InputSpecificApiAssertQualifiedBesideSameFileHelperSliceViolation {
	static void assertEquals(Object expected, Object actual) {
	}

	void m(Object value) {
		Assert.assertEquals(null, value); // violation: Use 'assertNull' instead of 'assertEquals' with a 'null' literal.
	}
}
// === end ===

// === case: assert_qualified_beside_static_donor ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertQualifiedBesideStaticDonorSliceViolation {
	void assertQualifiedBesideStaticDonor(Object a, Object b, Object x) {
		assertEquals(a, b);
		org.junit.Assert.assertSame(null, x); // violation: Use 'assertNull' instead of 'assertSame' with a 'null' literal.
	}
}
// === end ===

// === case: assert_same_null ===
// imports: static org.junit.Assert.assertSame
class InputSpecificApiAssertAssertSameNullSliceViolation {
	void assertSameNull() {
		assertSame(null, new Object()); // violation: Use 'assertNull' instead of 'assertSame' with a 'null' literal.
	}
}
// === end ===

// === case: assert_same_null_reversed ===
// imports: static org.junit.Assert.assertSame
class InputSpecificApiAssertAssertSameNullReversedSliceViolation {
	void assertSameNullReversed() {
		assertSame(new Object(), null); // violation: Use 'assertNull' instead of 'assertSame' with a 'null' literal.
	}
}
// === end ===

// === case: assert_same_with_message ===
// imports: static org.junit.Assert.assertSame
class InputSpecificApiAssertAssertSameWithMessageSliceViolation {
	void assertSameWithMessage() {
		assertSame("msg", null, new Object()); // violation: Use 'assertNull' instead of 'assertSame' with a 'null' literal.
	}
}
// === end ===

// === case: assert_same_with_message_reversed ===
// imports: static org.junit.Assert.assertSame
class InputSpecificApiAssertAssertSameWithMessageReversedSliceViolation {
	void assertSameWithMessageReversed() {
		assertSame("msg", new Object(), null); // violation: Use 'assertNull' instead of 'assertSame' with a 'null' literal.
	}
}
// === end ===

// === case: assert_two_calls_in_lambdas ===
// imports: static org.junit.jupiter.api.Assertions.assertAll
// imports: static org.junit.jupiter.api.Assertions.assertEquals
class InputSpecificApiAssertTwoCallsInLambdasSliceViolation {
	void assertTwoCallsInLambdas(Object a, Object b, Object c) {
		assertAll(() -> assertEquals(a, b), () -> assertEquals(c, null)); // violation: Use 'assertNull' instead of 'assertEquals' with a 'null' literal.
	}
}
// === end ===