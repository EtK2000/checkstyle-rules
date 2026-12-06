package com.etk2000.checkstyle.inputs.testcodeannotations;

// === case: android_support_family ===
// imports: android.support.annotation.CheckResult
class InputTestCodeAnnotationsAndroidSupportFamilySliceViolation {
	void nul(String s) { // violation: Parameter 's' of method 'nul' must be annotated as non-null or nullable.
		if (s == null)
			System.out.println();
	}

	@CheckResult
	int one() {
		return 1;
	}

	String text() { // violation: Method 'text' returns a value without side effects, so it must be annotated with '@CheckReturnValue' or '@CheckResult'.
		return "a";
	}

	void use(String s) {} // violation: Parameter 's' of method 'use' must be annotated as non-null or nullable.
}
// === end ===

// === case: check_return_value_after_earlier_annotation ===
class InputTestCodeAnnotationsCheckReturnValueAfterEarlierAnnotationSliceViolation {
	@AnyThread // violation: Method 'text' returns a value without side effects, so it must be annotated with '@CheckReturnValue' or '@CheckResult'.
	String text() {
		return "a";
	}
}
// === end ===

// === case: check_return_value_after_javadoc ===
class InputTestCodeAnnotationsCheckReturnValueAfterJavadocSliceViolation {
	/** Returns a constant. */
	String text() { // violation: Method 'text' returns a value without side effects, so it must be annotated with '@CheckReturnValue' or '@CheckResult'.
		return "a";
	}
}
// === end ===

// === case: check_return_value_and_nullness_generic ===
class InputTestCodeAnnotationsCheckReturnValueAndNullnessGenericSliceViolation {
	<T> T id(T value) { // violation: Method 'id' returns a value without side effects, so it must be annotated with '@CheckReturnValue' or '@CheckResult'. // violation: Parameter 'value' of method 'id' must be annotated as non-null or nullable.
		return value;
	}
}
// === end ===

// === case: check_return_value_androidx_family ===
// imports: androidx.annotation.NonNull
class InputTestCodeAnnotationsCheckReturnValueAndroidxFamilySliceViolation {
	String echo(@NonNull String s) { // violation: Method 'echo' returns a value without side effects, so it must be annotated with '@CheckReturnValue' or '@CheckResult'.
		return s;
	}
}
// === end ===

// === case: check_return_value_anonymous_class ===
class InputTestCodeAnnotationsCheckReturnValueAnonymousClassSliceViolation {
	void m() {
		System.out.println(new Object() {
			int one() { // violation: Method 'one' returns a value without side effects, so it must be annotated with '@CheckReturnValue' or '@CheckResult'.
				return 1;
			}
		});
	}
}
// === end ===

// === case: check_return_value_array_creation ===
class InputTestCodeAnnotationsCheckReturnValueArrayCreationSliceViolation {
	int[] values() { // violation: Method 'values' returns a value without side effects, so it must be annotated with '@CheckReturnValue' or '@CheckResult'.
		return new int[]{1};
	}
}
// === end ===

// === case: check_return_value_before_later_annotation ===
class InputTestCodeAnnotationsCheckReturnValueBeforeLaterAnnotationSliceViolation {
	@Nonnull // violation: Method 'text' returns a value without side effects, so it must be annotated with '@CheckReturnValue' or '@CheckResult'.
	String text() {
		return "a";
	}
}
// === end ===

// === case: check_return_value_between_annotations ===
class InputTestCodeAnnotationsCheckReturnValueBetweenAnnotationsSliceViolation {
	@AnyThread // violation: Method 'text' returns a value without side effects, so it must be annotated with '@CheckReturnValue' or '@CheckResult'.
	@Nonnull
	String text() {
		return "a";
	}
}
// === end ===

// === case: check_return_value_block_comment_before_method ===
// skip-reason: cannot add the annotation: no annotation slot of the method starts its own line, so it has no line of its own to go on
class InputTestCodeAnnotationsCheckReturnValueBlockCommentBeforeMethodSliceViolation {
	/* c */ String text() { // violation: Method 'text' returns a value without side effects, so it must be annotated with '@CheckReturnValue' or '@CheckResult'.
		return "a";
	}
}
// === end ===

// === case: check_return_value_deprecated_only ===
class InputTestCodeAnnotationsCheckReturnValueDeprecatedOnlySliceViolation {
	@Deprecated // violation: Method 'one' returns a value without side effects, so it must be annotated with '@CheckReturnValue' or '@CheckResult'.
	int one() {
		return 1;
	}
}
// === end ===

// === case: check_return_value_enum ===
enum InputTestCodeAnnotationsCheckReturnValueEnumSliceViolation {
	A;

	int one() { // violation: Method 'one' returns a value without side effects, so it must be annotated with '@CheckReturnValue' or '@CheckResult'.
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

	int two() { // violation: Method 'two' returns a value without side effects, so it must be annotated with '@CheckReturnValue' or '@CheckResult'.
		return 2;
	}
}
// === end ===

// === case: check_return_value_inner_class ===
class InputTestCodeAnnotationsCheckReturnValueInnerClassSliceViolation {
	class Inner {
		int one() { // violation: Method 'one' returns a value without side effects, so it must be annotated with '@CheckReturnValue' or '@CheckResult'.
			return 1;
		}
	}
}
// === end ===

// === case: check_return_value_interface_default ===
interface InputTestCodeAnnotationsCheckReturnValueInterfaceDefaultSliceViolation {
	default int one() { // violation: Method 'one' returns a value without side effects, so it must be annotated with '@CheckReturnValue' or '@CheckResult'.
		return 1;
	}
}
// === end ===

// === case: check_return_value_jetbrains_family ===
// imports: org.jetbrains.annotations.NotNull
class InputTestCodeAnnotationsCheckReturnValueJetbrainsFamilySliceViolation {
	String echo(@NotNull String s) { // violation: Method 'echo' returns a value without side effects, so it must be annotated with '@CheckReturnValue' or '@CheckResult'.
		return s;
	}
}
// === end ===

// === case: check_return_value_local_class ===
class InputTestCodeAnnotationsCheckReturnValueLocalClassSliceViolation {
	void m() {
		class Local {
			int one() { // violation: Method 'one' returns a value without side effects, so it must be annotated with '@CheckReturnValue' or '@CheckResult'.
				return 1;
			}
		}

		System.out.println(new Local());
	}
}
// === end ===

// === case: check_return_value_pure_arithmetic ===
class InputTestCodeAnnotationsCheckReturnValuePureArithmeticSliceViolation {
	int sum(int a, int b) { // violation: Method 'sum' returns a value without side effects, so it must be annotated with '@CheckReturnValue' or '@CheckResult'.
		return a + b;
	}
}
// === end ===

// === case: check_return_value_record ===
record InputTestCodeAnnotationsCheckReturnValueRecordSliceViolation(int value) {
	int doubled() { // violation: Method 'doubled' returns a value without side effects, so it must be annotated with '@CheckReturnValue' or '@CheckResult'.
		return value * 2;
	}
}
// === end ===

// === case: check_return_value_static_modifier ===
class InputTestCodeAnnotationsCheckReturnValueStaticModifierSliceViolation {
	static int one() { // violation: Method 'one' returns a value without side effects, so it must be annotated with '@CheckReturnValue' or '@CheckResult'.
		return 1;
	}
}
// === end ===

// === case: check_return_value_static_nested_class ===
class InputTestCodeAnnotationsCheckReturnValueStaticNestedClassSliceViolation {
	static class Nested {
		int one() { // violation: Method 'one' returns a value without side effects, so it must be annotated with '@CheckReturnValue' or '@CheckResult'.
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

	static String[] unnamed() { // violation: Method 'unnamed' returns a value without side effects, so it must be annotated with '@CheckReturnValue' or '@CheckResult'.
		return new String[]{"a"};
	}

	@MethodSource("named")
	@ParameterizedTest
	void test(@Nonnull String s) {}
}
// === end ===

// === case: nullness_abstract_method ===
interface InputTestCodeAnnotationsNullnessAbstractMethodSliceViolation {
	void use(String s); // violation: Parameter 's' of method 'use' must be annotated as non-null or nullable.
}
// === end ===

// === case: nullness_after_receiver_parameter ===
class InputTestCodeAnnotationsNullnessAfterReceiverParameterSliceViolation {
	void use(InputTestCodeAnnotationsNullnessAfterReceiverParameterSliceViolation this, String s) {} // violation: Parameter 's' of method 'use' must be annotated as non-null or nullable.
}
// === end ===

// === case: nullness_androidx_family ===
// imports: androidx.annotation.CheckResult
class InputTestCodeAnnotationsNullnessAndroidxFamilySliceViolation {
	@CheckResult
	int one() {
		return 1;
	}

	void use(String s) {} // violation: Parameter 's' of method 'use' must be annotated as non-null or nullable.
}
// === end ===

// === case: nullness_androidx_nullable ===
// imports: androidx.annotation.NonNull
class InputTestCodeAnnotationsNullnessAndroidxNullableSliceViolation {
	void use(@NonNull String label, String s) { // violation: Parameter 's' of method 'use' must be annotated as non-null or nullable.
		if (s == null)
			System.out.println(label);
	}
}
// === end ===

// === case: nullness_array ===
class InputTestCodeAnnotationsNullnessArraySliceViolation {
	void use(int[] values) {} // violation: Parameter 'values' of method 'use' must be annotated as non-null or nullable.
}
// === end ===

// === case: nullness_compared_with_null ===
class InputTestCodeAnnotationsNullnessComparedWithNullSliceViolation {
	void use(String s) { // violation: Parameter 's' of method 'use' must be annotated as non-null or nullable.
		if (s == null)
			System.out.println();
	}
}
// === end ===

// === case: nullness_compared_with_null_parenthesized ===
class InputTestCodeAnnotationsNullnessComparedWithNullParenthesizedSliceViolation {
	void use(String s) { // violation: Parameter 's' of method 'use' must be annotated as non-null or nullable.
		if ((s) == null)
			System.out.println();
	}
}
// === end ===

// === case: nullness_compared_with_null_reversed ===
class InputTestCodeAnnotationsNullnessComparedWithNullReversedSliceViolation {
	void use(String s) { // violation: Parameter 's' of method 'use' must be annotated as non-null or nullable.
		if (null != s)
			System.out.println();
	}
}
// === end ===

// === case: nullness_compared_with_other_parameter ===
class InputTestCodeAnnotationsNullnessComparedWithOtherParameterSliceViolation {
	void use(String a, String b) { // violation: Parameter 'a' of method 'use' must be annotated as non-null or nullable. // violation: Parameter 'b' of method 'use' must be annotated as non-null or nullable.
		if (a == b)
			System.out.println();
	}
}
// === end ===

// === case: nullness_deprecated_only ===
class InputTestCodeAnnotationsNullnessDeprecatedOnlySliceViolation {
	void use(@Deprecated String s) {} // violation: Parameter 's' of method 'use' must be annotated as non-null or nullable.
}
// === end ===

// === case: nullness_family_wildcard_beside_jdk_wildcard ===
// imports: androidx.annotation.*
// imports: java.util.*
class InputTestCodeAnnotationsNullnessFamilyWildcardBesideJdkWildcardSliceViolation {
	void use(String s) {} // violation: Parameter 's' of method 'use' must be annotated as non-null or nullable.
}
// === end ===

// === case: nullness_family_wildcard_beside_unknown_wildcard ===
// skip-reason: cannot add the annotation: its simple name already names another type in the file, through an import from another package or two on-demand imports
// imports: androidx.annotation.*
// imports: lombok.*
class InputTestCodeAnnotationsNullnessFamilyWildcardBesideUnknownWildcardSliceViolation {
	void use(String s) {} // violation: Parameter 's' of method 'use' must be annotated as non-null or nullable.
}
// === end ===

// === case: nullness_family_wildcard_import ===
// imports: androidx.annotation.*
class InputTestCodeAnnotationsNullnessFamilyWildcardImportSliceViolation {
	void use(String s) {} // violation: Parameter 's' of method 'use' must be annotated as non-null or nullable.
}
// === end ===

// === case: nullness_generic_type ===
// imports: java.util.List
class InputTestCodeAnnotationsNullnessGenericTypeSliceViolation {
	void use(List<String> values) {} // violation: Parameter 'values' of method 'use' must be annotated as non-null or nullable.
}
// === end ===

// === case: nullness_helper_in_test_anonymous_class ===
class InputTestCodeAnnotationsNullnessHelperInTestAnonymousClassSliceViolation {
	@Test
	void test() {
		System.out.println(new Object() {
			void helper(String s) {} // violation: Parameter 's' of method 'helper' must be annotated as non-null or nullable.
		});
	}
}
// === end ===

// === case: nullness_imported ===
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsNullnessImportedSliceViolation {
	void use(@Nonnull String a, String b) {} // violation: Parameter 'b' of method 'use' must be annotated as non-null or nullable.
}
// === end ===

// === case: nullness_jetbrains_family ===
// imports: org.jetbrains.annotations.NotNull
class InputTestCodeAnnotationsNullnessJetbrainsFamilySliceViolation {
	void use(@NotNull String a, String b) {} // violation: Parameter 'b' of method 'use' must be annotated as non-null or nullable.
}
// === end ===

// === case: nullness_multi_first_and_last ===
class InputTestCodeAnnotationsNullnessMultiFirstAndLastSliceViolation {
	void use(String a, int b, String c) {} // violation: Parameter 'a' of method 'use' must be annotated as non-null or nullable. // violation: Parameter 'c' of method 'use' must be annotated as non-null or nullable.
}
// === end ===

// === case: nullness_multi_line_parameters ===
class InputTestCodeAnnotationsNullnessMultiLineParametersSliceViolation {
	void use(
			String firstParameterWithAVeryLongNameIndeed, // violation: Parameter 'firstParameterWithAVeryLongNameIndeed' of method 'use' must be annotated as non-null or nullable.
			String secondParameterWithAVeryLongNameIndeed, // violation: Parameter 'secondParameterWithAVeryLongNameIndeed' of method 'use' must be annotated as non-null or nullable.
			String thirdParameterWithAVeryLongNameIndeed // violation: Parameter 'thirdParameterWithAVeryLongNameIndeed' of method 'use' must be annotated as non-null or nullable.
	) {}
}
// === end ===

// === case: nullness_multi_missing_first ===
class InputTestCodeAnnotationsNullnessMultiMissingFirstSliceViolation {
	void use(String a, @Nullable String b) {} // violation: Parameter 'a' of method 'use' must be annotated as non-null or nullable.
}
// === end ===

// === case: nullness_name_taken_by_foreign_import ===
// skip-reason: cannot add the annotation: its simple name already names another type in the file, through an import from another package or two on-demand imports
// imports: androidx.annotation.Nullable
// imports: lombok.NonNull
class InputTestCodeAnnotationsNullnessNameTakenByForeignImportSliceViolation {
	void use(@NonNull String a, @Nullable String b, String c) {} // violation: Parameter 'c' of method 'use' must be annotated as non-null or nullable.
}
// === end ===

// === case: nullness_parameterized_test ===
class InputTestCodeAnnotationsNullnessParameterizedTestSliceViolation {
	@ParameterizedTest
	@ValueSource(strings = "a")
	void test(String s) {} // violation: Parameter 's' of method 'test' must be annotated as non-null or nullable.
}
// === end ===

// === case: nullness_parameterized_test_array_and_varargs ===
class InputTestCodeAnnotationsNullnessParameterizedTestArrayAndVarargsSliceViolation {
	@ParameterizedTest
	void test(int[] a, String... b) {} // violation: Parameter 'a' of method 'test' must be annotated as non-null or nullable. // violation: Parameter 'b' of method 'test' must be annotated as non-null or nullable.
}
// === end ===

// === case: nullness_parameterized_test_named_by_bare_source ===
class InputTestCodeAnnotationsNullnessParameterizedTestNamedByBareSourceSliceViolation {
	static String[] test() {
		return new String[]{"a"};
	}

	@MethodSource
	@ParameterizedTest
	void test(String s) {} // violation: Parameter 's' of method 'test' must be annotated as non-null or nullable.
}
// === end ===

// === case: nullness_primitive_varargs ===
class InputTestCodeAnnotationsNullnessPrimitiveVarargsSliceViolation {
	void use(int... values) {} // violation: Parameter 'values' of method 'use' must be annotated as non-null or nullable.
}
// === end ===

// === case: nullness_qualified_nested_type ===
class InputTestCodeAnnotationsNullnessQualifiedNestedTypeSliceViolation {
	static class Holder {}

	void use(InputTestCodeAnnotationsNullnessQualifiedNestedTypeSliceViolation.Holder holder) {} // violation: Parameter 'holder' of method 'use' must be annotated as non-null or nullable.
}
// === end ===

// === case: nullness_reference ===
class InputTestCodeAnnotationsNullnessReferenceSliceViolation {
	void use(String s) {} // violation: Parameter 's' of method 'use' must be annotated as non-null or nullable.
}
// === end ===

// === case: nullness_suppress_warnings_only ===
class InputTestCodeAnnotationsNullnessSuppressWarningsOnlySliceViolation {
	void use(@SuppressWarnings("unused") String s) {} // violation: Parameter 's' of method 'use' must be annotated as non-null or nullable.
}
// === end ===

// === case: nullness_two_family_wildcards_ambiguous ===
// skip-reason: cannot add the annotation: its simple name already names another type in the file, through an import from another package or two on-demand imports
// imports: androidx.annotation.*
// imports: javax.annotation.*
class InputTestCodeAnnotationsNullnessTwoFamilyWildcardsAmbiguousSliceViolation {
	void use(String s) { // violation: Parameter 's' of method 'use' must be annotated as non-null or nullable.
		if (s == null)
			System.out.println();
	}
}
// === end ===

// === case: nullness_two_family_wildcards_distinct_name_fixed ===
// imports: androidx.annotation.*
// imports: javax.annotation.*
class InputTestCodeAnnotationsNullnessTwoFamilyWildcardsDistinctNameFixedSliceViolation {
	void use(String s) {} // violation: Parameter 's' of method 'use' must be annotated as non-null or nullable.
}
// === end ===

// === case: nullness_type_argument_annotation ===
// imports: java.util.List
class InputTestCodeAnnotationsNullnessTypeArgumentAnnotationSliceViolation {
	void use(List<@Nonnull String> values) {} // violation: Parameter 'values' of method 'use' must be annotated as non-null or nullable.
}
// === end ===

// === case: nullness_type_use_foreign_nullable_on_qualified_type ===
// skip-reason: cannot add the annotation: its simple name already names another type in the file, through an import from another package or two on-demand imports
// imports: org.jspecify.annotations.Nullable
class InputTestCodeAnnotationsNullnessTypeUseForeignNullableOnQualifiedTypeSliceViolation {
	static class Holder {}

	void other(@Nullable String s) {}

	void use(InputTestCodeAnnotationsNullnessTypeUseForeignNullableOnQualifiedTypeSliceViolation.Holder holder) { // violation: Parameter 'holder' of method 'use' must be annotated as non-null or nullable.
		if (holder == null)
			System.out.println();
	}
}
// === end ===

// === case: nullness_type_variable ===
class InputTestCodeAnnotationsNullnessTypeVariableSliceViolation {
	<T> void use(T value) {} // violation: Parameter 'value' of method 'use' must be annotated as non-null or nullable.
}
// === end ===

// === case: nullness_varargs ===
class InputTestCodeAnnotationsNullnessVarargsSliceViolation {
	void use(String... values) {} // violation: Parameter 'values' of method 'use' must be annotated as non-null or nullable.
}
// === end ===