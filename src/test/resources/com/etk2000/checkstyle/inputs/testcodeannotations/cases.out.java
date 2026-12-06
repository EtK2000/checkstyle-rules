package com.etk2000.checkstyle.inputs.testcodeannotations;

// === case: android_support_family ===
// imports: android.support.annotation.CheckResult
// imports: android.support.annotation.NonNull
// imports: android.support.annotation.Nullable
class InputTestCodeAnnotationsAndroidSupportFamilySliceViolation {
	void nul(@Nullable String s) {
		if (s == null)
			System.out.println();
	}

	@CheckResult
	int one() {
		return 1;
	}

	@CheckResult
	String text() {
		return "a";
	}

	void use(@NonNull String s) {}
}
// === end ===

// === case: check_return_value_after_earlier_annotation ===
// imports: javax.annotation.CheckReturnValue
class InputTestCodeAnnotationsCheckReturnValueAfterEarlierAnnotationSliceViolation {
	@AnyThread
	@CheckReturnValue
	String text() {
		return "a";
	}
}
// === end ===

// === case: check_return_value_after_javadoc ===
// imports: javax.annotation.CheckReturnValue
class InputTestCodeAnnotationsCheckReturnValueAfterJavadocSliceViolation {
	/** Returns a constant. */
	@CheckReturnValue
	String text() {
		return "a";
	}
}
// === end ===

// === case: check_return_value_and_nullness_generic ===
// imports: javax.annotation.CheckReturnValue
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsCheckReturnValueAndNullnessGenericSliceViolation {
	@CheckReturnValue
	<T> T id(@Nonnull T value) {
		return value;
	}
}
// === end ===

// === case: check_return_value_androidx_family ===
// imports: androidx.annotation.CheckResult
// imports: androidx.annotation.NonNull
class InputTestCodeAnnotationsCheckReturnValueAndroidxFamilySliceViolation {
	@CheckResult
	String echo(@NonNull String s) {
		return s;
	}
}
// === end ===

// === case: check_return_value_anonymous_class ===
// imports: javax.annotation.CheckReturnValue
class InputTestCodeAnnotationsCheckReturnValueAnonymousClassSliceViolation {
	void m() {
		System.out.println(new Object() {
			@CheckReturnValue
			int one() {
				return 1;
			}
		});
	}
}
// === end ===

// === case: check_return_value_array_creation ===
// imports: javax.annotation.CheckReturnValue
class InputTestCodeAnnotationsCheckReturnValueArrayCreationSliceViolation {
	@CheckReturnValue
	int[] values() {
		return new int[]{1};
	}
}
// === end ===

// === case: check_return_value_before_later_annotation ===
// imports: javax.annotation.CheckReturnValue
class InputTestCodeAnnotationsCheckReturnValueBeforeLaterAnnotationSliceViolation {
	@CheckReturnValue
	@Nonnull
	String text() {
		return "a";
	}
}
// === end ===

// === case: check_return_value_between_annotations ===
// imports: javax.annotation.CheckReturnValue
class InputTestCodeAnnotationsCheckReturnValueBetweenAnnotationsSliceViolation {
	@AnyThread
	@CheckReturnValue
	@Nonnull
	String text() {
		return "a";
	}
}
// === end ===

// === case: check_return_value_block_comment_before_method ===
// skip-reason: cannot add the annotation: no annotation slot of the method starts its own line, so it has no line of its own to go on
class InputTestCodeAnnotationsCheckReturnValueBlockCommentBeforeMethodSliceViolation {
	/* c */ String text() {
		return "a";
	}
}
// === end ===

// === case: check_return_value_deprecated_only ===
// imports: javax.annotation.CheckReturnValue
class InputTestCodeAnnotationsCheckReturnValueDeprecatedOnlySliceViolation {
	@CheckReturnValue
	@Deprecated
	int one() {
		return 1;
	}
}
// === end ===

// === case: check_return_value_enum ===
// imports: javax.annotation.CheckReturnValue
enum InputTestCodeAnnotationsCheckReturnValueEnumSliceViolation {
	A;

	@CheckReturnValue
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

	@CheckReturnValue
	int two() {
		return 2;
	}
}
// === end ===

// === case: check_return_value_inner_class ===
// imports: javax.annotation.CheckReturnValue
class InputTestCodeAnnotationsCheckReturnValueInnerClassSliceViolation {
	class Inner {
		@CheckReturnValue
		int one() {
			return 1;
		}
	}
}
// === end ===

// === case: check_return_value_interface_default ===
// imports: javax.annotation.CheckReturnValue
interface InputTestCodeAnnotationsCheckReturnValueInterfaceDefaultSliceViolation {
	@CheckReturnValue
	default int one() {
		return 1;
	}
}
// === end ===

// === case: check_return_value_jetbrains_family ===
// imports: org.jetbrains.annotations.CheckReturnValue
// imports: org.jetbrains.annotations.NotNull
class InputTestCodeAnnotationsCheckReturnValueJetbrainsFamilySliceViolation {
	@CheckReturnValue
	String echo(@NotNull String s) {
		return s;
	}
}
// === end ===

// === case: check_return_value_local_class ===
// imports: javax.annotation.CheckReturnValue
class InputTestCodeAnnotationsCheckReturnValueLocalClassSliceViolation {
	void m() {
		class Local {
			@CheckReturnValue
			int one() {
				return 1;
			}
		}

		System.out.println(new Local());
	}
}
// === end ===

// === case: check_return_value_pure_arithmetic ===
// imports: javax.annotation.CheckReturnValue
class InputTestCodeAnnotationsCheckReturnValuePureArithmeticSliceViolation {
	@CheckReturnValue
	int sum(int a, int b) {
		return a + b;
	}
}
// === end ===

// === case: check_return_value_record ===
// imports: javax.annotation.CheckReturnValue
record InputTestCodeAnnotationsCheckReturnValueRecordSliceViolation(int value) {
	@CheckReturnValue
	int doubled() {
		return value * 2;
	}
}
// === end ===

// === case: check_return_value_static_modifier ===
// imports: javax.annotation.CheckReturnValue
class InputTestCodeAnnotationsCheckReturnValueStaticModifierSliceViolation {
	@CheckReturnValue
	static int one() {
		return 1;
	}
}
// === end ===

// === case: check_return_value_static_nested_class ===
// imports: javax.annotation.CheckReturnValue
class InputTestCodeAnnotationsCheckReturnValueStaticNestedClassSliceViolation {
	static class Nested {
		@CheckReturnValue
		int one() {
			return 1;
		}
	}
}
// === end ===

// === case: check_return_value_unnamed_provider ===
// imports: javax.annotation.CheckReturnValue
class InputTestCodeAnnotationsCheckReturnValueUnnamedProviderSliceViolation {
	static String[] named() {
		return new String[]{"a"};
	}

	@CheckReturnValue
	static String[] unnamed() {
		return new String[]{"a"};
	}

	@MethodSource("named")
	@ParameterizedTest
	void test(@Nonnull String s) {}
}
// === end ===

// === case: nullness_abstract_method ===
// imports: javax.annotation.Nonnull
interface InputTestCodeAnnotationsNullnessAbstractMethodSliceViolation {
	void use(@Nonnull String s);
}
// === end ===

// === case: nullness_after_receiver_parameter ===
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsNullnessAfterReceiverParameterSliceViolation {
	void use(InputTestCodeAnnotationsNullnessAfterReceiverParameterSliceViolation this, @Nonnull String s) {}
}
// === end ===

// === case: nullness_androidx_family ===
// imports: androidx.annotation.CheckResult
// imports: androidx.annotation.NonNull
class InputTestCodeAnnotationsNullnessAndroidxFamilySliceViolation {
	@CheckResult
	int one() {
		return 1;
	}

	void use(@NonNull String s) {}
}
// === end ===

// === case: nullness_androidx_nullable ===
// imports: androidx.annotation.NonNull
// imports: androidx.annotation.Nullable
class InputTestCodeAnnotationsNullnessAndroidxNullableSliceViolation {
	void use(@NonNull String label, @Nullable String s) {
		if (s == null)
			System.out.println(label);
	}
}
// === end ===

// === case: nullness_array ===
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsNullnessArraySliceViolation {
	void use(@Nonnull int[] values) {}
}
// === end ===

// === case: nullness_compared_with_null ===
// imports: javax.annotation.Nullable
class InputTestCodeAnnotationsNullnessComparedWithNullSliceViolation {
	void use(@Nullable String s) {
		if (s == null)
			System.out.println();
	}
}
// === end ===

// === case: nullness_compared_with_null_parenthesized ===
// imports: javax.annotation.Nullable
class InputTestCodeAnnotationsNullnessComparedWithNullParenthesizedSliceViolation {
	void use(@Nullable String s) {
		if ((s) == null)
			System.out.println();
	}
}
// === end ===

// === case: nullness_compared_with_null_reversed ===
// imports: javax.annotation.Nullable
class InputTestCodeAnnotationsNullnessComparedWithNullReversedSliceViolation {
	void use(@Nullable String s) {
		if (null != s)
			System.out.println();
	}
}
// === end ===

// === case: nullness_compared_with_other_parameter ===
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsNullnessComparedWithOtherParameterSliceViolation {
	void use(@Nonnull String a, @Nonnull String b) {
		if (a == b)
			System.out.println();
	}
}
// === end ===

// === case: nullness_deprecated_only ===
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsNullnessDeprecatedOnlySliceViolation {
	void use(@Deprecated @Nonnull String s) {}
}
// === end ===

// === case: nullness_family_wildcard_beside_jdk_wildcard ===
// imports: androidx.annotation.*
// imports: java.util.*
class InputTestCodeAnnotationsNullnessFamilyWildcardBesideJdkWildcardSliceViolation {
	void use(@NonNull String s) {}
}
// === end ===

// === case: nullness_family_wildcard_beside_unknown_wildcard ===
// skip-reason: cannot add the annotation: its simple name already names another type in the file, through an import from another package or two on-demand imports
// imports: androidx.annotation.*
// imports: lombok.*
class InputTestCodeAnnotationsNullnessFamilyWildcardBesideUnknownWildcardSliceViolation {
	void use(String s) {}
}
// === end ===

// === case: nullness_family_wildcard_import ===
// imports: androidx.annotation.*
class InputTestCodeAnnotationsNullnessFamilyWildcardImportSliceViolation {
	void use(@NonNull String s) {}
}
// === end ===

// === case: nullness_generic_type ===
// imports: java.util.List
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsNullnessGenericTypeSliceViolation {
	void use(@Nonnull List<String> values) {}
}
// === end ===

// === case: nullness_helper_in_test_anonymous_class ===
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsNullnessHelperInTestAnonymousClassSliceViolation {
	@Test
	void test() {
		System.out.println(new Object() {
			void helper(@Nonnull String s) {}
		});
	}
}
// === end ===

// === case: nullness_imported ===
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsNullnessImportedSliceViolation {
	void use(@Nonnull String a, @Nonnull String b) {}
}
// === end ===

// === case: nullness_jetbrains_family ===
// imports: org.jetbrains.annotations.NotNull
class InputTestCodeAnnotationsNullnessJetbrainsFamilySliceViolation {
	void use(@NotNull String a, @NotNull String b) {}
}
// === end ===

// === case: nullness_multi_first_and_last ===
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsNullnessMultiFirstAndLastSliceViolation {
	void use(@Nonnull String a, int b, @Nonnull String c) {}
}
// === end ===

// === case: nullness_multi_line_parameters ===
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsNullnessMultiLineParametersSliceViolation {
	void use(
			@Nonnull String firstParameterWithAVeryLongNameIndeed,
			@Nonnull String secondParameterWithAVeryLongNameIndeed,
			@Nonnull String thirdParameterWithAVeryLongNameIndeed
	) {}
}
// === end ===

// === case: nullness_multi_missing_first ===
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsNullnessMultiMissingFirstSliceViolation {
	void use(@Nonnull String a, @Nullable String b) {}
}
// === end ===

// === case: nullness_name_taken_by_foreign_import ===
// skip-reason: cannot add the annotation: its simple name already names another type in the file, through an import from another package or two on-demand imports
// imports: androidx.annotation.Nullable
// imports: lombok.NonNull
class InputTestCodeAnnotationsNullnessNameTakenByForeignImportSliceViolation {
	void use(@NonNull String a, @Nullable String b, String c) {}
}
// === end ===

// === case: nullness_parameterized_test ===
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsNullnessParameterizedTestSliceViolation {
	@ParameterizedTest
	@ValueSource(strings = "a")
	void test(@Nonnull String s) {}
}
// === end ===

// === case: nullness_parameterized_test_array_and_varargs ===
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsNullnessParameterizedTestArrayAndVarargsSliceViolation {
	@ParameterizedTest
	void test(@Nonnull int[] a, @Nonnull String... b) {}
}
// === end ===

// === case: nullness_parameterized_test_named_by_bare_source ===
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsNullnessParameterizedTestNamedByBareSourceSliceViolation {
	static String[] test() {
		return new String[]{"a"};
	}

	@MethodSource
	@ParameterizedTest
	void test(@Nonnull String s) {}
}
// === end ===

// === case: nullness_primitive_varargs ===
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsNullnessPrimitiveVarargsSliceViolation {
	void use(@Nonnull int... values) {}
}
// === end ===

// === case: nullness_qualified_nested_type ===
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsNullnessQualifiedNestedTypeSliceViolation {
	static class Holder {}

	void use(@Nonnull InputTestCodeAnnotationsNullnessQualifiedNestedTypeSliceViolation.Holder holder) {}
}
// === end ===

// === case: nullness_reference ===
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsNullnessReferenceSliceViolation {
	void use(@Nonnull String s) {}
}
// === end ===

// === case: nullness_suppress_warnings_only ===
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsNullnessSuppressWarningsOnlySliceViolation {
	void use(@Nonnull @SuppressWarnings("unused") String s) {}
}
// === end ===

// === case: nullness_two_family_wildcards_ambiguous ===
// skip-reason: cannot add the annotation: its simple name already names another type in the file, through an import from another package or two on-demand imports
// imports: androidx.annotation.*
// imports: javax.annotation.*
class InputTestCodeAnnotationsNullnessTwoFamilyWildcardsAmbiguousSliceViolation {
	void use(String s) {
		if (s == null)
			System.out.println();
	}
}
// === end ===

// === case: nullness_two_family_wildcards_distinct_name_fixed ===
// imports: androidx.annotation.*
// imports: javax.annotation.*
class InputTestCodeAnnotationsNullnessTwoFamilyWildcardsDistinctNameFixedSliceViolation {
	void use(@NonNull String s) {}
}
// === end ===

// === case: nullness_type_argument_annotation ===
// imports: java.util.List
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsNullnessTypeArgumentAnnotationSliceViolation {
	void use(@Nonnull List<@Nonnull String> values) {}
}
// === end ===

// === case: nullness_type_use_foreign_nullable_on_qualified_type ===
// skip-reason: cannot add the annotation: its simple name already names another type in the file, through an import from another package or two on-demand imports
// imports: org.jspecify.annotations.Nullable
class InputTestCodeAnnotationsNullnessTypeUseForeignNullableOnQualifiedTypeSliceViolation {
	static class Holder {}

	void other(@Nullable String s) {}

	void use(InputTestCodeAnnotationsNullnessTypeUseForeignNullableOnQualifiedTypeSliceViolation.Holder holder) {
		if (holder == null)
			System.out.println();
	}
}
// === end ===

// === case: nullness_type_variable ===
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsNullnessTypeVariableSliceViolation {
	<T> void use(@Nonnull T value) {}
}
// === end ===

// === case: nullness_varargs ===
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsNullnessVarargsSliceViolation {
	void use(@Nonnull String... values) {}
}
// === end ===