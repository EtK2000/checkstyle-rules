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
	@NonNull
	String text() {
		return "a";
	}

	void use(@NonNull String s) {}
}
// === end ===

// === case: check_return_value_after_earlier_annotation ===
// imports: javax.annotation.CheckReturnValue
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsCheckReturnValueAfterEarlierAnnotationSliceViolation {
	@AnyThread
	@CheckReturnValue
	@Nonnull
	String text() {
		return "a";
	}
}
// === end ===

// === case: check_return_value_after_javadoc ===
// imports: javax.annotation.CheckReturnValue
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsCheckReturnValueAfterJavadocSliceViolation {
	/** Returns a constant. */
	@CheckReturnValue
	@Nonnull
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
	@Nonnull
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
	@NonNull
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
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsCheckReturnValueArrayCreationSliceViolation {
	@CheckReturnValue
	@Nonnull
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
// skip-reason: cannot add the annotation: no annotation slot of the declaration starts its own line, so it has no line of its own to go on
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
	@NotNull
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
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsCheckReturnValueUnnamedProviderSliceViolation {
	static String[] named() {
		return new String[]{"a"};
	}

	@CheckReturnValue
	@Nonnull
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

// === case: nullness_constructor_after_receiver_parameter ===
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsNullnessConstructorAfterReceiverParameterSliceViolation {
	class Inner {
		Inner(InputTestCodeAnnotationsNullnessConstructorAfterReceiverParameterSliceViolation InputTestCodeAnnotationsNullnessConstructorAfterReceiverParameterSliceViolation.this, @Nonnull String s) {
			System.out.println(s);
		}
	}
}
// === end ===

// === case: nullness_constructor_annotated_constructor ===
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsNullnessConstructorAnnotatedConstructorSliceViolation {
	@Deprecated
	InputTestCodeAnnotationsNullnessConstructorAnnotatedConstructorSliceViolation(@Nonnull String s) {
		System.out.println(s);
	}
}
// === end ===

// === case: nullness_constructor_multi_line_parameters ===
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsNullnessConstructorMultiLineParametersSliceViolation {
	InputTestCodeAnnotationsNullnessConstructorMultiLineParametersSliceViolation(
			@Nonnull String first,
			@Nonnull String second
	) {
		System.out.println(first + second);
	}
}
// === end ===

// === case: nullness_constructor_nested_types ===
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsNullnessConstructorNestedTypesSliceViolation {
	enum Kind {
		A("a");

		Kind(@Nonnull String label) {
			System.out.println(label);
		}
	}

	record Named(@Nonnull String name) {
		Named(@Nonnull String name) {
			this.name = name;
		}
	}

	static class Nested {
		Nested(@Nonnull String s) {
			System.out.println(s);
		}
	}
}
// === end ===

// === case: nullness_constructor_parameter ===
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsNullnessConstructorParameterSliceViolation {
	InputTestCodeAnnotationsNullnessConstructorParameterSliceViolation(@Nonnull String s) {}
}
// === end ===

// === case: nullness_constructor_parameter_compared_with_null ===
// imports: javax.annotation.Nullable
class InputTestCodeAnnotationsNullnessConstructorParameterComparedWithNullSliceViolation {
	InputTestCodeAnnotationsNullnessConstructorParameterComparedWithNullSliceViolation(@Nullable String s) {
		if (s == null)
			System.out.println();
	}
}
// === end ===

// === case: nullness_constructor_parameter_primitive_boundary ===
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsNullnessConstructorParameterPrimitiveBoundarySliceViolation {
	InputTestCodeAnnotationsNullnessConstructorParameterPrimitiveBoundarySliceViolation(
			int count,
			@Nonnull Integer boxed,
			@Nonnull int[] array,
			@Nonnull int... rest
	) {
		System.out.println(count + boxed + array.length + rest.length);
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

// === case: nullness_field_after_earlier_annotation ===
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsNullnessFieldAfterEarlierAnnotationSliceViolation {
	@Deprecated
	@Nonnull
	String text;
}
// === end ===

// === case: nullness_field_after_javadoc ===
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsNullnessFieldAfterJavadocSliceViolation {
	/** The text. */
	@Nonnull
	String text;
}
// === end ===

// === case: nullness_field_assigned_null ===
// imports: javax.annotation.Nullable
class InputTestCodeAnnotationsNullnessFieldAssignedNullSliceViolation {
	@Nullable
	String text;

	void clear() {
		text = null;
	}
}
// === end ===

// === case: nullness_field_before_later_annotation ===
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsNullnessFieldBeforeLaterAnnotationSliceViolation {
	@Nonnull
	@SuppressWarnings("unused")
	String text;
}
// === end ===

// === case: nullness_field_compared_with_null ===
// imports: javax.annotation.Nullable
class InputTestCodeAnnotationsNullnessFieldComparedWithNullSliceViolation {
	@Nullable
	String text;

	void print() {
		if (text == null)
			System.out.println();
	}
}
// === end ===

// === case: nullness_field_compared_with_null_qualified ===
// imports: javax.annotation.Nullable
class InputTestCodeAnnotationsNullnessFieldComparedWithNullQualifiedSliceViolation {
	@Nullable
	String text;

	void print(@Nonnull String text) {
		if (this.text == null)
			System.out.println(text);
	}
}
// === end ===

// === case: nullness_field_compared_with_other_field ===
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsNullnessFieldComparedWithOtherFieldSliceViolation {
	@Nonnull
	String first, second;

	void print() {
		if (first == second)
			System.out.println();
	}
}
// === end ===

// === case: nullness_field_final_set_in_constructor ===
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsNullnessFieldFinalSetInConstructorSliceViolation {
	@Nonnull
	final String text;
	int count;

	InputTestCodeAnnotationsNullnessFieldFinalSetInConstructorSliceViolation(@Nonnull String text) {
		this.text = text;
	}
}
// === end ===

// === case: nullness_field_final_set_in_initializer ===
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsNullnessFieldFinalSetInInitializerSliceViolation {
	@Nonnull
	final String text;

	{
		text = "a";
	}
}
// === end ===

// === case: nullness_field_injected ===
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsNullnessFieldInjectedSliceViolation {
	@Nonnull
	@TempDir
	Path dir;
}
// === end ===

// === case: nullness_field_nested_types ===
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsNullnessFieldNestedTypesSliceViolation {
	enum Kind {
		A;

		@Nonnull
		String label;
	}

	static class Nested {
		@Nonnull
		String text;
	}

	void m() {
		class Local {
			@Nonnull
			String text;
		}

		System.out.println(new Local());
		System.out.println(new Object() {
			@Nonnull
			String text;
		});
	}
}
// === end ===

// === case: nullness_field_non_final ===
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsNullnessFieldNonFinalSliceViolation {
	@Nonnull
	String text;
}
// === end ===

// === case: nullness_field_non_final_initialized ===
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsNullnessFieldNonFinalInitializedSliceViolation {
	@Nonnull
	String text = "a";
}
// === end ===

// === case: nullness_field_parameters_default_does_not_cover ===
// imports: javax.annotation.Nonnull
@ParametersAreNonnullByDefault
class InputTestCodeAnnotationsNullnessFieldParametersDefaultDoesNotCoverSliceViolation {
	@Nonnull
	String text;
}
// === end ===

// === case: nullness_field_primitive_boundary ===
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsNullnessFieldPrimitiveBoundarySliceViolation {
	int count;
	@Nonnull
	int[] counts;
	@Nonnull
	Integer boxed;
}
// === end ===

// === case: nullness_field_record_static ===
// imports: javax.annotation.Nonnull
record InputTestCodeAnnotationsNullnessFieldRecordStaticSliceViolation(int value) {
	@Nonnull
	static String cache;
}
// === end ===

// === case: nullness_field_static ===
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsNullnessFieldStaticSliceViolation {
	@Nonnull
	static String cache;
}
// === end ===

// === case: nullness_field_static_final_set_in_static_initializer ===
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsNullnessFieldStaticFinalSetInStaticInitializerSliceViolation {
	@Nonnull
	static final String TEXT;

	static {
		TEXT = "a";
	}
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

// === case: nullness_jspecify_family ===
// imports: org.jspecify.annotations.NonNull
class InputTestCodeAnnotationsNullnessJspecifyFamilySliceViolation {
	void use(@NonNull String a, @NonNull String b) {}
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

// === case: nullness_record_component ===
// imports: javax.annotation.Nonnull
record InputTestCodeAnnotationsNullnessRecordComponentSliceViolation(@Nonnull String name) {}
// === end ===

// === case: nullness_record_component_after_earlier_annotation ===
// imports: javax.annotation.Nonnull
record InputTestCodeAnnotationsNullnessRecordComponentAfterEarlierAnnotationSliceViolation(@Deprecated @Nonnull String name) {}
// === end ===

// === case: nullness_record_component_compared_with_null ===
// imports: javax.annotation.Nullable
record InputTestCodeAnnotationsNullnessRecordComponentComparedWithNullSliceViolation(@Nullable String name) {
	InputTestCodeAnnotationsNullnessRecordComponentComparedWithNullSliceViolation {
		if (name == null)
			System.out.println();
	}
}
// === end ===

// === case: nullness_record_component_generic ===
// imports: javax.annotation.Nonnull
record InputTestCodeAnnotationsNullnessRecordComponentGenericSliceViolation<T>(@Nonnull T value) {}
// === end ===

// === case: nullness_record_component_nested_types ===
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsNullnessRecordComponentNestedTypesSliceViolation {
	record Nested(@Nonnull String name) {}

	void m() {
		record Local(@Nonnull String name) {}

		System.out.println(new Local("a"));
	}
}
// === end ===

// === case: nullness_record_component_primitive_boundary ===
// imports: javax.annotation.Nonnull
record InputTestCodeAnnotationsNullnessRecordComponentPrimitiveBoundarySliceViolation(
		int count,
		@Nonnull Integer boxed,
		@Nonnull int[] array,
		@Nonnull int... rest
) {}
// === end ===

// === case: nullness_reference ===
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsNullnessReferenceSliceViolation {
	void use(@Nonnull String s) {}
}
// === end ===

// === case: nullness_return_abstract ===
// imports: javax.annotation.Nonnull
interface InputTestCodeAnnotationsNullnessReturnAbstractSliceViolation {
	@Nonnull
	String text();
}
// === end ===

// === case: nullness_return_boxed ===
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsNullnessReturnBoxedSliceViolation {
	@CheckReturnValue
	@Nonnull
	Integer boxed() {
		return 1;
	}
}
// === end ===

// === case: nullness_return_null ===
// imports: javax.annotation.Nullable
class InputTestCodeAnnotationsNullnessReturnNullSliceViolation {
	@CheckReturnValue
	@Nullable
	String text() {
		return null;
	}
}
// === end ===

// === case: nullness_return_null_in_lambda_only ===
// imports: java.util.function.Supplier
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsNullnessReturnNullInLambdaOnlySliceViolation {
	@Nonnull
	Supplier<String> supplier() {
		return () -> {
			System.out.println();
			return null;
		};
	}
}
// === end ===

// === case: nullness_return_null_ternary ===
// imports: javax.annotation.Nullable
class InputTestCodeAnnotationsNullnessReturnNullTernarySliceViolation {
	@CheckReturnValue
	@Nullable
	String text(boolean flag) {
		return flag ? null : "a";
	}
}
// === end ===

// === case: nullness_return_parameters_default_does_not_cover ===
// imports: javax.annotation.Nonnull
@ParametersAreNonnullByDefault
interface InputTestCodeAnnotationsNullnessReturnParametersDefaultDoesNotCoverSliceViolation {
	@Nonnull
	String text();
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
// imports: com.example.foreign.Nullable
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