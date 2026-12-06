package com.etk2000.checkstyle.inputs.testcodeannotations;

// The full pipeline runs on files outside any src/test/ directory, so it leaves every slice as it is.

// === case: android_support_family ===
// imports: android.support.annotation.CheckResult
class InputTestCodeAnnotationsAndroidSupportFamilySliceViolation {
	void nul(String s) {
		if (s == null)
			System.out.println();
	}

	@CheckResult
	int one() {
		return 1;
	}

	String text() {
		return "a";
	}

	void use(String s) {}
}
// === end ===

// === case: check_return_value_after_earlier_annotation ===
class InputTestCodeAnnotationsCheckReturnValueAfterEarlierAnnotationSliceViolation {
	@AnyThread
	String text() {
		return "a";
	}
}
// === end ===

// === case: check_return_value_after_javadoc ===
class InputTestCodeAnnotationsCheckReturnValueAfterJavadocSliceViolation {
	/** Returns a constant. */
	String text() {
		return "a";
	}
}
// === end ===

// === case: check_return_value_and_nullness_generic ===
class InputTestCodeAnnotationsCheckReturnValueAndNullnessGenericSliceViolation {
	<T> T id(T value) {
		return value;
	}
}
// === end ===

// === case: check_return_value_androidx_family ===
// imports: androidx.annotation.NonNull
class InputTestCodeAnnotationsCheckReturnValueAndroidxFamilySliceViolation {
	String echo(@NonNull String s) {
		return s;
	}
}
// === end ===

// === case: check_return_value_anonymous_class ===
class InputTestCodeAnnotationsCheckReturnValueAnonymousClassSliceViolation {
	void m() {
		System.out.println(new Object() {
			int one() {
				return 1;
			}
		});
	}
}
// === end ===

// === case: check_return_value_array_creation ===
class InputTestCodeAnnotationsCheckReturnValueArrayCreationSliceViolation {
	int[] values() {
		return new int[]{1};
	}
}
// === end ===

// === case: check_return_value_before_later_annotation ===
class InputTestCodeAnnotationsCheckReturnValueBeforeLaterAnnotationSliceViolation {
	@Nonnull
	String text() {
		return "a";
	}
}
// === end ===

// === case: check_return_value_between_annotations ===
class InputTestCodeAnnotationsCheckReturnValueBetweenAnnotationsSliceViolation {
	@AnyThread
	@Nonnull
	String text() {
		return "a";
	}
}
// === end ===

// === case: check_return_value_deprecated_only ===
class InputTestCodeAnnotationsCheckReturnValueDeprecatedOnlySliceViolation {
	@Deprecated
	int one() {
		return 1;
	}
}
// === end ===

// === case: check_return_value_enum ===
enum InputTestCodeAnnotationsCheckReturnValueEnumSliceViolation {
	A;

	int one() {
		return 1;
	}
}
// === end ===

// === case: check_return_value_imported ===
// imports: javax.annotation.CheckReturnValue
class InputTestCodeAnnotationsCheckReturnValueImportedSliceViolation {
	@CheckReturnValue
	int one() {
		return 1;
	}

	int two() {
		return 2;
	}
}
// === end ===

// === case: check_return_value_inner_class ===
class InputTestCodeAnnotationsCheckReturnValueInnerClassSliceViolation {
	class Inner {
		int one() {
			return 1;
		}
	}
}
// === end ===

// === case: check_return_value_interface_default ===
interface InputTestCodeAnnotationsCheckReturnValueInterfaceDefaultSliceViolation {
	default int one() {
		return 1;
	}
}
// === end ===

// === case: check_return_value_jetbrains_family ===
// imports: org.jetbrains.annotations.NotNull
class InputTestCodeAnnotationsCheckReturnValueJetbrainsFamilySliceViolation {
	String echo(@NotNull String s) {
		return s;
	}
}
// === end ===

// === case: check_return_value_local_class ===
class InputTestCodeAnnotationsCheckReturnValueLocalClassSliceViolation {
	void m() {
		class Local {
			int one() {
				return 1;
			}
		}

		System.out.println(new Local());
	}
}
// === end ===

// === case: check_return_value_pure_arithmetic ===
class InputTestCodeAnnotationsCheckReturnValuePureArithmeticSliceViolation {
	int sum(int a, int b) {
		return a + b;
	}
}
// === end ===

// === case: check_return_value_record ===
record InputTestCodeAnnotationsCheckReturnValueRecordSliceViolation(int value) {
	int doubled() {
		return value * 2;
	}
}
// === end ===

// === case: check_return_value_static_modifier ===
class InputTestCodeAnnotationsCheckReturnValueStaticModifierSliceViolation {
	static int one() {
		return 1;
	}
}
// === end ===

// === case: check_return_value_static_nested_class ===
class InputTestCodeAnnotationsCheckReturnValueStaticNestedClassSliceViolation {
	static class Nested {
		int one() {
			return 1;
		}
	}
}
// === end ===

// === case: check_return_value_unnamed_provider ===
class InputTestCodeAnnotationsCheckReturnValueUnnamedProviderSliceViolation {
	static String[] named() {
		return new String[]{"a"};
	}

	static String[] unnamed() {
		return new String[]{"a"};
	}

	@MethodSource("named")
	@ParameterizedTest
	void test(@Nonnull String s) {}
}
// === end ===

// === case: nullness_abstract_method ===
interface InputTestCodeAnnotationsNullnessAbstractMethodSliceViolation {
	void use(String s);
}
// === end ===

// === case: nullness_after_receiver_parameter ===
class InputTestCodeAnnotationsNullnessAfterReceiverParameterSliceViolation {
	void use(InputTestCodeAnnotationsNullnessAfterReceiverParameterSliceViolation this, String s) {}
}
// === end ===

// === case: nullness_androidx_family ===
// imports: androidx.annotation.CheckResult
class InputTestCodeAnnotationsNullnessAndroidxFamilySliceViolation {
	@CheckResult
	int one() {
		return 1;
	}

	void use(String s) {}
}
// === end ===

// === case: nullness_androidx_nullable ===
// imports: androidx.annotation.NonNull
class InputTestCodeAnnotationsNullnessAndroidxNullableSliceViolation {
	void use(@NonNull String label, String s) {
		if (s == null)
			System.out.println(label);
	}
}
// === end ===

// === case: nullness_array ===
class InputTestCodeAnnotationsNullnessArraySliceViolation {
	void use(int[] values) {}
}
// === end ===

// === case: nullness_compared_with_null ===
class InputTestCodeAnnotationsNullnessComparedWithNullSliceViolation {
	void use(String s) {
		if (s == null)
			System.out.println();
	}
}
// === end ===

// === case: nullness_compared_with_null_parenthesized ===
class InputTestCodeAnnotationsNullnessComparedWithNullParenthesizedSliceViolation {
	void use(String s) {
		if ((s) == null)
			System.out.println();
	}
}
// === end ===

// === case: nullness_compared_with_null_reversed ===
class InputTestCodeAnnotationsNullnessComparedWithNullReversedSliceViolation {
	void use(String s) {
		if (null != s)
			System.out.println();
	}
}
// === end ===

// === case: nullness_compared_with_other_parameter ===
class InputTestCodeAnnotationsNullnessComparedWithOtherParameterSliceViolation {
	void use(String a, String b) {
		if (a == b)
			System.out.println();
	}
}
// === end ===

// === case: nullness_deprecated_only ===
class InputTestCodeAnnotationsNullnessDeprecatedOnlySliceViolation {
	void use(@Deprecated String s) {}
}
// === end ===

// === case: nullness_family_wildcard_beside_jdk_wildcard ===
// imports: androidx.annotation.*
// imports: java.util.*
class InputTestCodeAnnotationsNullnessFamilyWildcardBesideJdkWildcardSliceViolation {
	void use(String s) {}
}
// === end ===

// === case: nullness_family_wildcard_import ===
// imports: androidx.annotation.*
class InputTestCodeAnnotationsNullnessFamilyWildcardImportSliceViolation {
	void use(String s) {}
}
// === end ===

// === case: nullness_generic_type ===
// imports: java.util.List
class InputTestCodeAnnotationsNullnessGenericTypeSliceViolation {
	void use(List<String> values) {}
}
// === end ===

// === case: nullness_helper_in_test_anonymous_class ===
class InputTestCodeAnnotationsNullnessHelperInTestAnonymousClassSliceViolation {
	@Test
	void test() {
		System.out.println(new Object() {
			void helper(String s) {}
		});
	}
}
// === end ===

// === case: nullness_imported ===
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsNullnessImportedSliceViolation {
	void use(@Nonnull String a, String b) {}
}
// === end ===

// === case: nullness_jetbrains_family ===
// imports: org.jetbrains.annotations.NotNull
class InputTestCodeAnnotationsNullnessJetbrainsFamilySliceViolation {
	void use(@NotNull String a, String b) {}
}
// === end ===

// === case: nullness_multi_first_and_last ===
class InputTestCodeAnnotationsNullnessMultiFirstAndLastSliceViolation {
	void use(String a, int b, String c) {}
}
// === end ===

// === case: nullness_multi_line_parameters ===
class InputTestCodeAnnotationsNullnessMultiLineParametersSliceViolation {
	void use(
			String firstParameterWithAVeryLongNameIndeed,
			String secondParameterWithAVeryLongNameIndeed,
			String thirdParameterWithAVeryLongNameIndeed
	) {}
}
// === end ===

// === case: nullness_multi_missing_first ===
class InputTestCodeAnnotationsNullnessMultiMissingFirstSliceViolation {
	void use(String a, @Nullable String b) {}
}
// === end ===

// === case: nullness_parameterized_test ===
class InputTestCodeAnnotationsNullnessParameterizedTestSliceViolation {
	@ParameterizedTest
	@ValueSource(strings = "a")
	void test(String s) {}
}
// === end ===

// === case: nullness_parameterized_test_array_and_varargs ===
class InputTestCodeAnnotationsNullnessParameterizedTestArrayAndVarargsSliceViolation {
	@ParameterizedTest
	void test(int[] a, String... b) {}
}
// === end ===

// === case: nullness_parameterized_test_named_by_bare_source ===
class InputTestCodeAnnotationsNullnessParameterizedTestNamedByBareSourceSliceViolation {
	static String[] test() {
		return new String[]{"a"};
	}

	@MethodSource
	@ParameterizedTest
	void test(String s) {}
}
// === end ===

// === case: nullness_primitive_varargs ===
class InputTestCodeAnnotationsNullnessPrimitiveVarargsSliceViolation {
	void use(int... values) {}
}
// === end ===

// === case: nullness_qualified_nested_type ===
class InputTestCodeAnnotationsNullnessQualifiedNestedTypeSliceViolation {
	static class Holder {}

	void use(InputTestCodeAnnotationsNullnessQualifiedNestedTypeSliceViolation.Holder holder) {}
}
// === end ===

// === case: nullness_reference ===
class InputTestCodeAnnotationsNullnessReferenceSliceViolation {
	void use(String s) {}
}
// === end ===

// === case: nullness_suppress_warnings_only ===
class InputTestCodeAnnotationsNullnessSuppressWarningsOnlySliceViolation {
	void use(@SuppressWarnings("unused") String s) {}
}
// === end ===

// === case: nullness_two_family_wildcards_distinct_name_fixed ===
// imports: androidx.annotation.*
// imports: javax.annotation.*
class InputTestCodeAnnotationsNullnessTwoFamilyWildcardsDistinctNameFixedSliceViolation {
	void use(String s) {}
}
// === end ===

// === case: nullness_type_argument_annotation ===
// imports: java.util.List
class InputTestCodeAnnotationsNullnessTypeArgumentAnnotationSliceViolation {
	void use(List<@Nonnull String> values) {}
}
// === end ===

// === case: nullness_type_variable ===
class InputTestCodeAnnotationsNullnessTypeVariableSliceViolation {
	<T> void use(T value) {}
}
// === end ===

// === case: nullness_varargs ===
class InputTestCodeAnnotationsNullnessVarargsSliceViolation {
	void use(String... values) {}
}
// === end ===