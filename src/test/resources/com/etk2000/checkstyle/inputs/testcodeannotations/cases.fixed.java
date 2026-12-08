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

// === case: nullness_constructor_after_receiver_parameter ===
class InputTestCodeAnnotationsNullnessConstructorAfterReceiverParameterSliceViolation {
	class Inner {
		Inner(InputTestCodeAnnotationsNullnessConstructorAfterReceiverParameterSliceViolation InputTestCodeAnnotationsNullnessConstructorAfterReceiverParameterSliceViolation.this, String s) {
			System.out.println(s);
		}
	}
}
// === end ===

// === case: nullness_constructor_annotated_constructor ===
class InputTestCodeAnnotationsNullnessConstructorAnnotatedConstructorSliceViolation {
	@Deprecated
	InputTestCodeAnnotationsNullnessConstructorAnnotatedConstructorSliceViolation(String s) {
		System.out.println(s);
	}
}
// === end ===

// === case: nullness_constructor_multi_line_parameters ===
class InputTestCodeAnnotationsNullnessConstructorMultiLineParametersSliceViolation {
	InputTestCodeAnnotationsNullnessConstructorMultiLineParametersSliceViolation(
			String first,
			String second
	) {
		System.out.println(first + second);
	}
}
// === end ===

// === case: nullness_constructor_nested_types ===
class InputTestCodeAnnotationsNullnessConstructorNestedTypesSliceViolation {
	enum Kind {
		A("a");

		Kind(String label) {
			System.out.println(label);
		}
	}

	record Named(@Nonnull String name) {
		Named(String name) {
			this.name = name;
		}
	}

	static class Nested {
		Nested(String s) {
			System.out.println(s);
		}
	}
}
// === end ===

// === case: nullness_constructor_parameter ===
class InputTestCodeAnnotationsNullnessConstructorParameterSliceViolation {
	InputTestCodeAnnotationsNullnessConstructorParameterSliceViolation(String s) {}
}
// === end ===

// === case: nullness_constructor_parameter_compared_with_null ===
class InputTestCodeAnnotationsNullnessConstructorParameterComparedWithNullSliceViolation {
	InputTestCodeAnnotationsNullnessConstructorParameterComparedWithNullSliceViolation(String s) {
		if (s == null)
			System.out.println();
	}
}
// === end ===

// === case: nullness_constructor_parameter_primitive_boundary ===
class InputTestCodeAnnotationsNullnessConstructorParameterPrimitiveBoundarySliceViolation {
	InputTestCodeAnnotationsNullnessConstructorParameterPrimitiveBoundarySliceViolation(
			int count,
			Integer boxed,
			int[] array,
			int... rest
	) {
		System.out.println(count + boxed + array.length + rest.length);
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

// === case: nullness_field_after_earlier_annotation ===
class InputTestCodeAnnotationsNullnessFieldAfterEarlierAnnotationSliceViolation {
	@Deprecated
	String text;
}
// === end ===

// === case: nullness_field_after_javadoc ===
class InputTestCodeAnnotationsNullnessFieldAfterJavadocSliceViolation {
	/** The text. */
	String text;
}
// === end ===

// === case: nullness_field_assigned_null ===
class InputTestCodeAnnotationsNullnessFieldAssignedNullSliceViolation {
	String text;

	void clear() {
		text = null;
	}
}
// === end ===

// === case: nullness_field_before_later_annotation ===
class InputTestCodeAnnotationsNullnessFieldBeforeLaterAnnotationSliceViolation {
	@SuppressWarnings("unused")
	String text;
}
// === end ===

// === case: nullness_field_compared_with_null ===
class InputTestCodeAnnotationsNullnessFieldComparedWithNullSliceViolation {
	String text;

	void print() {
		if (text == null)
			System.out.println();
	}
}
// === end ===

// === case: nullness_field_compared_with_null_qualified ===
class InputTestCodeAnnotationsNullnessFieldComparedWithNullQualifiedSliceViolation {
	String text;

	void print(@Nonnull String text) {
		if (this.text == null)
			System.out.println(text);
	}
}
// === end ===

// === case: nullness_field_compared_with_other_field ===
class InputTestCodeAnnotationsNullnessFieldComparedWithOtherFieldSliceViolation {
	String first, second;

	void print() {
		if (first == second)
			System.out.println();
	}
}
// === end ===

// === case: nullness_field_final_set_in_constructor ===
class InputTestCodeAnnotationsNullnessFieldFinalSetInConstructorSliceViolation {
	final String text;
	int count;

	InputTestCodeAnnotationsNullnessFieldFinalSetInConstructorSliceViolation(@Nonnull String text) {
		this.text = text;
	}
}
// === end ===

// === case: nullness_field_final_set_in_initializer ===
class InputTestCodeAnnotationsNullnessFieldFinalSetInInitializerSliceViolation {
	final String text;

	{
		text = "a";
	}
}
// === end ===

// === case: nullness_field_injected ===
class InputTestCodeAnnotationsNullnessFieldInjectedSliceViolation {
	@TempDir
	Path dir;
}
// === end ===

// === case: nullness_field_nested_types ===
class InputTestCodeAnnotationsNullnessFieldNestedTypesSliceViolation {
	enum Kind {
		A;

		String label;
	}

	static class Nested {
		String text;
	}

	void m() {
		class Local {
			String text;
		}

		System.out.println(new Local());
		System.out.println(new Object() {
			String text;
		});
	}
}
// === end ===

// === case: nullness_field_non_final ===
class InputTestCodeAnnotationsNullnessFieldNonFinalSliceViolation {
	String text;
}
// === end ===

// === case: nullness_field_non_final_initialized ===
class InputTestCodeAnnotationsNullnessFieldNonFinalInitializedSliceViolation {
	String text = "a";
}
// === end ===

// === case: nullness_field_parameters_default_does_not_cover ===
@ParametersAreNonnullByDefault
class InputTestCodeAnnotationsNullnessFieldParametersDefaultDoesNotCoverSliceViolation {
	String text;
}
// === end ===

// === case: nullness_field_primitive_boundary ===
class InputTestCodeAnnotationsNullnessFieldPrimitiveBoundarySliceViolation {
	int count;
	int[] counts;
	Integer boxed;
}
// === end ===

// === case: nullness_field_record_static ===
record InputTestCodeAnnotationsNullnessFieldRecordStaticSliceViolation(int value) {
	static String cache;
}
// === end ===

// === case: nullness_field_static ===
class InputTestCodeAnnotationsNullnessFieldStaticSliceViolation {
	static String cache;
}
// === end ===

// === case: nullness_field_static_final_set_in_static_initializer ===
class InputTestCodeAnnotationsNullnessFieldStaticFinalSetInStaticInitializerSliceViolation {
	static final String TEXT;

	static {
		TEXT = "a";
	}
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

// === case: nullness_jspecify_family ===
// imports: org.jspecify.annotations.NonNull
class InputTestCodeAnnotationsNullnessJspecifyFamilySliceViolation {
	void use(@NonNull String a, String b) {}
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

// === case: nullness_record_component ===
record InputTestCodeAnnotationsNullnessRecordComponentSliceViolation(String name) {}
// === end ===

// === case: nullness_record_component_after_earlier_annotation ===
record InputTestCodeAnnotationsNullnessRecordComponentAfterEarlierAnnotationSliceViolation(@Deprecated String name) {}
// === end ===

// === case: nullness_record_component_compared_with_null ===
record InputTestCodeAnnotationsNullnessRecordComponentComparedWithNullSliceViolation(String name) {
	InputTestCodeAnnotationsNullnessRecordComponentComparedWithNullSliceViolation {
		if (name == null)
			System.out.println();
	}
}
// === end ===

// === case: nullness_record_component_generic ===
record InputTestCodeAnnotationsNullnessRecordComponentGenericSliceViolation<T>(T value) {}
// === end ===

// === case: nullness_record_component_nested_types ===
class InputTestCodeAnnotationsNullnessRecordComponentNestedTypesSliceViolation {
	record Nested(String name) {}

	void m() {
		record Local(String name) {}

		System.out.println(new Local("a"));
	}
}
// === end ===

// === case: nullness_record_component_primitive_boundary ===
record InputTestCodeAnnotationsNullnessRecordComponentPrimitiveBoundarySliceViolation(
		int count,
		Integer boxed,
		int[] array,
		int... rest
) {}
// === end ===

// === case: nullness_reference ===
class InputTestCodeAnnotationsNullnessReferenceSliceViolation {
	void use(String s) {}
}
// === end ===

// === case: nullness_return_abstract ===
interface InputTestCodeAnnotationsNullnessReturnAbstractSliceViolation {
	String text();
}
// === end ===

// === case: nullness_return_boxed ===
class InputTestCodeAnnotationsNullnessReturnBoxedSliceViolation {
	@CheckReturnValue
	Integer boxed() {
		return 1;
	}
}
// === end ===

// === case: nullness_return_null ===
class InputTestCodeAnnotationsNullnessReturnNullSliceViolation {
	@CheckReturnValue
	String text() {
		return null;
	}
}
// === end ===

// === case: nullness_return_null_in_lambda_only ===
// imports: java.util.function.Supplier
class InputTestCodeAnnotationsNullnessReturnNullInLambdaOnlySliceViolation {
	Supplier<String> supplier() {
		return () -> {
			System.out.println();
			return null;
		};
	}
}
// === end ===

// === case: nullness_return_null_ternary ===
class InputTestCodeAnnotationsNullnessReturnNullTernarySliceViolation {
	@CheckReturnValue
	String text(boolean flag) {
		return flag ? null : "a";
	}
}
// === end ===

// === case: nullness_return_parameters_default_does_not_cover ===
@ParametersAreNonnullByDefault
interface InputTestCodeAnnotationsNullnessReturnParametersDefaultDoesNotCoverSliceViolation {
	String text();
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