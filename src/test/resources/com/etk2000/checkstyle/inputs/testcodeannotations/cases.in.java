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

	String text() { // violation: Method 'text' returns a value without side effects, so it must be annotated with '@CheckReturnValue' or '@CheckResult'. // violation: Return type of method 'text' must be annotated as non-null or nullable.
		return "a";
	}

	void use(String s) {} // violation: Parameter 's' of method 'use' must be annotated as non-null or nullable.
}
// === end ===

// === case: check_return_value_after_earlier_annotation ===
class InputTestCodeAnnotationsCheckReturnValueAfterEarlierAnnotationSliceViolation {
	@AnyThread // violation: Method 'text' returns a value without side effects, so it must be annotated with '@CheckReturnValue' or '@CheckResult'.
	String text() { // violation: Return type of method 'text' must be annotated as non-null or nullable.
		return "a";
	}
}
// === end ===

// === case: check_return_value_after_javadoc ===
class InputTestCodeAnnotationsCheckReturnValueAfterJavadocSliceViolation {
	/** Returns a constant. */
	String text() { // violation: Method 'text' returns a value without side effects, so it must be annotated with '@CheckReturnValue' or '@CheckResult'. // violation: Return type of method 'text' must be annotated as non-null or nullable.
		return "a";
	}
}
// === end ===

// === case: check_return_value_and_nullness_generic ===
class InputTestCodeAnnotationsCheckReturnValueAndNullnessGenericSliceViolation {
	<T> T id(T value) { // violation: Method 'id' returns a value without side effects, so it must be annotated with '@CheckReturnValue' or '@CheckResult'. // violation: Return type of method 'id' must be annotated as non-null or nullable. // violation: Parameter 'value' of method 'id' must be annotated as non-null or nullable.
		return value;
	}
}
// === end ===

// === case: check_return_value_androidx_family ===
// imports: androidx.annotation.NonNull
class InputTestCodeAnnotationsCheckReturnValueAndroidxFamilySliceViolation {
	String echo(@NonNull String s) { // violation: Method 'echo' returns a value without side effects, so it must be annotated with '@CheckReturnValue' or '@CheckResult'. // violation: Return type of method 'echo' must be annotated as non-null or nullable.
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
	int[] values() { // violation: Method 'values' returns a value without side effects, so it must be annotated with '@CheckReturnValue' or '@CheckResult'. // violation: Return type of method 'values' must be annotated as non-null or nullable.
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
// skip-reason: cannot add the annotation: no annotation slot of the declaration starts its own line, so it has no line of its own to go on
class InputTestCodeAnnotationsCheckReturnValueBlockCommentBeforeMethodSliceViolation {
	/* c */ String text() { // violation: Method 'text' returns a value without side effects, so it must be annotated with '@CheckReturnValue' or '@CheckResult'. // violation: Return type of method 'text' must be annotated as non-null or nullable.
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
	String echo(@NotNull String s) { // violation: Method 'echo' returns a value without side effects, so it must be annotated with '@CheckReturnValue' or '@CheckResult'. // violation: Return type of method 'echo' must be annotated as non-null or nullable.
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

	static String[] unnamed() { // violation: Method 'unnamed' returns a value without side effects, so it must be annotated with '@CheckReturnValue' or '@CheckResult'. // violation: Return type of method 'unnamed' must be annotated as non-null or nullable.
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

// === case: nullness_constructor_after_receiver_parameter ===
class InputTestCodeAnnotationsNullnessConstructorAfterReceiverParameterSliceViolation {
	class Inner {
		Inner(InputTestCodeAnnotationsNullnessConstructorAfterReceiverParameterSliceViolation InputTestCodeAnnotationsNullnessConstructorAfterReceiverParameterSliceViolation.this, String s) { // violation: Parameter 's' of constructor 'Inner' must be annotated as non-null or nullable.
			System.out.println(s);
		}
	}
}
// === end ===

// === case: nullness_constructor_annotated_constructor ===
class InputTestCodeAnnotationsNullnessConstructorAnnotatedConstructorSliceViolation {
	@Deprecated
	InputTestCodeAnnotationsNullnessConstructorAnnotatedConstructorSliceViolation(String s) { // violation: Parameter 's' of constructor 'InputTestCodeAnnotationsNullnessConstructorAnnotatedConstructorSliceViolation' must be annotated as non-null or nullable.
		System.out.println(s);
	}
}
// === end ===

// === case: nullness_constructor_multi_line_parameters ===
class InputTestCodeAnnotationsNullnessConstructorMultiLineParametersSliceViolation {
	InputTestCodeAnnotationsNullnessConstructorMultiLineParametersSliceViolation(
			String first, // violation: Parameter 'first' of constructor 'InputTestCodeAnnotationsNullnessConstructorMultiLineParametersSliceViolation' must be annotated as non-null or nullable.
			String second // violation: Parameter 'second' of constructor 'InputTestCodeAnnotationsNullnessConstructorMultiLineParametersSliceViolation' must be annotated as non-null or nullable.
	) {
		System.out.println(first + second);
	}
}
// === end ===

// === case: nullness_constructor_nested_types ===
class InputTestCodeAnnotationsNullnessConstructorNestedTypesSliceViolation {
	enum Kind {
		A("a");

		Kind(String label) { // violation: Parameter 'label' of constructor 'Kind' must be annotated as non-null or nullable.
			System.out.println(label);
		}
	}

	record Named(@Nonnull String name) {
		Named(String name) { // violation: Parameter 'name' of constructor 'Named' must be annotated as non-null or nullable.
			this.name = name;
		}
	}

	static class Nested {
		Nested(String s) { // violation: Parameter 's' of constructor 'Nested' must be annotated as non-null or nullable.
			System.out.println(s);
		}
	}
}
// === end ===

// === case: nullness_constructor_parameter ===
class InputTestCodeAnnotationsNullnessConstructorParameterSliceViolation {
	InputTestCodeAnnotationsNullnessConstructorParameterSliceViolation(String s) {} // violation: Parameter 's' of constructor 'InputTestCodeAnnotationsNullnessConstructorParameterSliceViolation' must be annotated as non-null or nullable.
}
// === end ===

// === case: nullness_constructor_parameter_compared_with_null ===
class InputTestCodeAnnotationsNullnessConstructorParameterComparedWithNullSliceViolation {
	InputTestCodeAnnotationsNullnessConstructorParameterComparedWithNullSliceViolation(String s) { // violation: Parameter 's' of constructor 'InputTestCodeAnnotationsNullnessConstructorParameterComparedWithNullSliceViolation' must be annotated as non-null or nullable.
		if (s == null)
			System.out.println();
	}
}
// === end ===

// === case: nullness_constructor_parameter_primitive_boundary ===
class InputTestCodeAnnotationsNullnessConstructorParameterPrimitiveBoundarySliceViolation {
	InputTestCodeAnnotationsNullnessConstructorParameterPrimitiveBoundarySliceViolation(
			int count,
			Integer boxed, // violation: Parameter 'boxed' of constructor 'InputTestCodeAnnotationsNullnessConstructorParameterPrimitiveBoundarySliceViolation' must be annotated as non-null or nullable.
			int[] array, // violation: Parameter 'array' of constructor 'InputTestCodeAnnotationsNullnessConstructorParameterPrimitiveBoundarySliceViolation' must be annotated as non-null or nullable.
			int... rest // violation: Parameter 'rest' of constructor 'InputTestCodeAnnotationsNullnessConstructorParameterPrimitiveBoundarySliceViolation' must be annotated as non-null or nullable.
	) {
		System.out.println(count + boxed + array.length + rest.length);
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

// === case: nullness_field_after_earlier_annotation ===
class InputTestCodeAnnotationsNullnessFieldAfterEarlierAnnotationSliceViolation {
	@Deprecated
	String text; // violation: Field 'text' must be annotated as non-null or nullable.
}
// === end ===

// === case: nullness_field_after_javadoc ===
class InputTestCodeAnnotationsNullnessFieldAfterJavadocSliceViolation {
	/** The text. */
	String text; // violation: Field 'text' must be annotated as non-null or nullable.
}
// === end ===

// === case: nullness_field_assigned_null ===
class InputTestCodeAnnotationsNullnessFieldAssignedNullSliceViolation {
	String text; // violation: Field 'text' must be annotated as non-null or nullable.

	void clear() {
		text = null;
	}
}
// === end ===

// === case: nullness_field_before_later_annotation ===
class InputTestCodeAnnotationsNullnessFieldBeforeLaterAnnotationSliceViolation {
	@SuppressWarnings("unused")
	String text; // violation: Field 'text' must be annotated as non-null or nullable.
}
// === end ===

// === case: nullness_field_compared_with_null ===
class InputTestCodeAnnotationsNullnessFieldComparedWithNullSliceViolation {
	String text; // violation: Field 'text' must be annotated as non-null or nullable.

	void print() {
		if (text == null)
			System.out.println();
	}
}
// === end ===

// === case: nullness_field_compared_with_null_qualified ===
class InputTestCodeAnnotationsNullnessFieldComparedWithNullQualifiedSliceViolation {
	String text; // violation: Field 'text' must be annotated as non-null or nullable.

	void print(@Nonnull String text) {
		if (this.text == null)
			System.out.println(text);
	}
}
// === end ===

// === case: nullness_field_compared_with_other_field ===
class InputTestCodeAnnotationsNullnessFieldComparedWithOtherFieldSliceViolation {
	String first, second; // violation: Field 'first' must be annotated as non-null or nullable. // violation: Field 'second' must be annotated as non-null or nullable.

	void print() {
		if (first == second)
			System.out.println();
	}
}
// === end ===

// === case: nullness_field_final_set_in_constructor ===
class InputTestCodeAnnotationsNullnessFieldFinalSetInConstructorSliceViolation {
	final String text; // violation: Field 'text' must be annotated as non-null or nullable.
	int count;

	InputTestCodeAnnotationsNullnessFieldFinalSetInConstructorSliceViolation(@Nonnull String text) {
		this.text = text;
	}
}
// === end ===

// === case: nullness_field_final_set_in_initializer ===
class InputTestCodeAnnotationsNullnessFieldFinalSetInInitializerSliceViolation {
	final String text; // violation: Field 'text' must be annotated as non-null or nullable.

	{
		text = "a";
	}
}
// === end ===

// === case: nullness_field_injected ===
class InputTestCodeAnnotationsNullnessFieldInjectedSliceViolation {
	@TempDir
	Path dir; // violation: Field 'dir' must be annotated as non-null or nullable.
}
// === end ===

// === case: nullness_field_nested_types ===
class InputTestCodeAnnotationsNullnessFieldNestedTypesSliceViolation {
	enum Kind {
		A;

		String label; // violation: Field 'label' must be annotated as non-null or nullable.
	}

	static class Nested {
		String text; // violation: Field 'text' must be annotated as non-null or nullable.
	}

	void m() {
		class Local {
			String text; // violation: Field 'text' must be annotated as non-null or nullable.
		}

		System.out.println(new Local());
		System.out.println(new Object() {
			String text; // violation: Field 'text' must be annotated as non-null or nullable.
		});
	}
}
// === end ===

// === case: nullness_field_non_final ===
class InputTestCodeAnnotationsNullnessFieldNonFinalSliceViolation {
	String text; // violation: Field 'text' must be annotated as non-null or nullable.
}
// === end ===

// === case: nullness_field_non_final_initialized ===
class InputTestCodeAnnotationsNullnessFieldNonFinalInitializedSliceViolation {
	String text = "a"; // violation: Field 'text' must be annotated as non-null or nullable.
}
// === end ===

// === case: nullness_field_parameters_default_does_not_cover ===
@ParametersAreNonnullByDefault
class InputTestCodeAnnotationsNullnessFieldParametersDefaultDoesNotCoverSliceViolation {
	String text; // violation: Field 'text' must be annotated as non-null or nullable.
}
// === end ===

// === case: nullness_field_primitive_boundary ===
class InputTestCodeAnnotationsNullnessFieldPrimitiveBoundarySliceViolation {
	int count;
	int[] counts; // violation: Field 'counts' must be annotated as non-null or nullable.
	Integer boxed; // violation: Field 'boxed' must be annotated as non-null or nullable.
}
// === end ===

// === case: nullness_field_record_static ===
record InputTestCodeAnnotationsNullnessFieldRecordStaticSliceViolation(int value) {
	static String cache; // violation: Field 'cache' must be annotated as non-null or nullable.
}
// === end ===

// === case: nullness_field_static ===
class InputTestCodeAnnotationsNullnessFieldStaticSliceViolation {
	static String cache; // violation: Field 'cache' must be annotated as non-null or nullable.
}
// === end ===

// === case: nullness_field_static_final_set_in_static_initializer ===
class InputTestCodeAnnotationsNullnessFieldStaticFinalSetInStaticInitializerSliceViolation {
	static final String TEXT; // violation: Field 'TEXT' must be annotated as non-null or nullable.

	static {
		TEXT = "a";
	}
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

// === case: nullness_jspecify_family ===
// imports: org.jspecify.annotations.NonNull
class InputTestCodeAnnotationsNullnessJspecifyFamilySliceViolation {
	void use(@NonNull String a, String b) {} // violation: Parameter 'b' of method 'use' must be annotated as non-null or nullable.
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

// === case: nullness_record_component ===
record InputTestCodeAnnotationsNullnessRecordComponentSliceViolation(String name) {} // violation: Record component 'name' of record 'InputTestCodeAnnotationsNullnessRecordComponentSliceViolation' must be annotated as non-null or nullable.
// === end ===

// === case: nullness_record_component_after_earlier_annotation ===
record InputTestCodeAnnotationsNullnessRecordComponentAfterEarlierAnnotationSliceViolation(@Deprecated String name) {} // violation: Record component 'name' of record 'InputTestCodeAnnotationsNullnessRecordComponentAfterEarlierAnnotationSliceViolation' must be annotated as non-null or nullable.
// === end ===

// === case: nullness_record_component_compared_with_null ===
record InputTestCodeAnnotationsNullnessRecordComponentComparedWithNullSliceViolation(String name) { // violation: Record component 'name' of record 'InputTestCodeAnnotationsNullnessRecordComponentComparedWithNullSliceViolation' must be annotated as non-null or nullable.
	InputTestCodeAnnotationsNullnessRecordComponentComparedWithNullSliceViolation {
		if (name == null)
			System.out.println();
	}
}
// === end ===

// === case: nullness_record_component_generic ===
record InputTestCodeAnnotationsNullnessRecordComponentGenericSliceViolation<T>(T value) {} // violation: Record component 'value' of record 'InputTestCodeAnnotationsNullnessRecordComponentGenericSliceViolation' must be annotated as non-null or nullable.
// === end ===

// === case: nullness_record_component_nested_types ===
class InputTestCodeAnnotationsNullnessRecordComponentNestedTypesSliceViolation {
	record Nested(String name) {} // violation: Record component 'name' of record 'Nested' must be annotated as non-null or nullable.

	void m() {
		record Local(String name) {} // violation: Record component 'name' of record 'Local' must be annotated as non-null or nullable.

		System.out.println(new Local("a"));
	}
}
// === end ===

// === case: nullness_record_component_primitive_boundary ===
record InputTestCodeAnnotationsNullnessRecordComponentPrimitiveBoundarySliceViolation(
		int count,
		Integer boxed, // violation: Record component 'boxed' of record 'InputTestCodeAnnotationsNullnessRecordComponentPrimitiveBoundarySliceViolation' must be annotated as non-null or nullable.
		int[] array, // violation: Record component 'array' of record 'InputTestCodeAnnotationsNullnessRecordComponentPrimitiveBoundarySliceViolation' must be annotated as non-null or nullable.
		int... rest // violation: Record component 'rest' of record 'InputTestCodeAnnotationsNullnessRecordComponentPrimitiveBoundarySliceViolation' must be annotated as non-null or nullable.
) {}
// === end ===

// === case: nullness_reference ===
class InputTestCodeAnnotationsNullnessReferenceSliceViolation {
	void use(String s) {} // violation: Parameter 's' of method 'use' must be annotated as non-null or nullable.
}
// === end ===

// === case: nullness_return_abstract ===
interface InputTestCodeAnnotationsNullnessReturnAbstractSliceViolation {
	String text(); // violation: Return type of method 'text' must be annotated as non-null or nullable.
}
// === end ===

// === case: nullness_return_boxed ===
class InputTestCodeAnnotationsNullnessReturnBoxedSliceViolation {
	@CheckReturnValue
	Integer boxed() { // violation: Return type of method 'boxed' must be annotated as non-null or nullable.
		return 1;
	}
}
// === end ===

// === case: nullness_return_null ===
class InputTestCodeAnnotationsNullnessReturnNullSliceViolation {
	@CheckReturnValue
	String text() { // violation: Return type of method 'text' must be annotated as non-null or nullable.
		return null;
	}
}
// === end ===

// === case: nullness_return_null_in_lambda_only ===
// imports: java.util.function.Supplier
class InputTestCodeAnnotationsNullnessReturnNullInLambdaOnlySliceViolation {
	Supplier<String> supplier() { // violation: Return type of method 'supplier' must be annotated as non-null or nullable.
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
	String text(boolean flag) { // violation: Return type of method 'text' must be annotated as non-null or nullable.
		return flag ? null : "a";
	}
}
// === end ===

// === case: nullness_return_parameters_default_does_not_cover ===
@ParametersAreNonnullByDefault
interface InputTestCodeAnnotationsNullnessReturnParametersDefaultDoesNotCoverSliceViolation {
	String text(); // violation: Return type of method 'text' must be annotated as non-null or nullable.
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
// imports: com.example.foreign.Nullable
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