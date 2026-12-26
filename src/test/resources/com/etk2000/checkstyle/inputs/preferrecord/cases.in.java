package com.etk2000.checkstyle.inputs.preferrecord;

// === case: annotated_array_field ===
// imports: javax.annotation.Nonnull
class InputPreferRecordAnnotatedArrayFieldSliceViolation { // violation [javaRelease>=16]: Class 'InputPreferRecordAnnotatedArrayFieldSliceViolation' must be a record (all instance fields are final with no inline initializers).
	@Nonnull
	final int[] values;

	InputPreferRecordAnnotatedArrayFieldSliceViolation(@Nonnull int[] values) {
		this.values = values;
	}
}
// === end ===

// === case: annotated_field_only ===
// imports: javax.annotation.Nonnull
class InputPreferRecordAnnotatedFieldOnlySliceViolation { // violation [javaRelease>=16]: Class 'InputPreferRecordAnnotatedFieldOnlySliceViolation' must be a record (all instance fields are final with no inline initializers).
	@Nonnull
	final String value;

	InputPreferRecordAnnotatedFieldOnlySliceViolation(String value) {
		this.value = value;
	}
}
// === end ===

// === case: annotated_fields ===
// imports: javax.annotation.Nonnull
class InputPreferRecordAnnotatedFieldsSliceViolation { // violation [javaRelease>=16]: Class 'InputPreferRecordAnnotatedFieldsSliceViolation' must be a record (all instance fields are final with no inline initializers).
	final int value;
	@Nonnull
	final String name;

	InputPreferRecordAnnotatedFieldsSliceViolation(@Nonnull String name, int value) {
		this.name = name;
		this.value = value;
	}
}
// === end ===

// === case: annotated_param_only ===
// imports: javax.annotation.Nonnull
class InputPreferRecordAnnotatedParamOnlySliceViolation { // violation [javaRelease>=16]: Class 'InputPreferRecordAnnotatedParamOnlySliceViolation' must be a record (all instance fields are final with no inline initializers).
	final String value;

	InputPreferRecordAnnotatedParamOnlySliceViolation(@Nonnull String value) {
		this.value = value;
	}
}
// === end ===

// === case: array_field ===
class InputPreferRecordArrayFieldSliceViolation { // violation [javaRelease>=16]: Class 'InputPreferRecordArrayFieldSliceViolation' must be a record (all instance fields are final with no inline initializers).
	final int[] values;

	InputPreferRecordArrayFieldSliceViolation(int[] values) {
		this.values = values;
	}
}
// === end ===

// === case: constructor_bare_assignment ===
class InputPreferRecordConstructorBareAssignmentSliceViolation { // violation [javaRelease>=16]: Class 'InputPreferRecordConstructorBareAssignmentSliceViolation' must be a record (all instance fields are final with no inline initializers).
	final int value;

	InputPreferRecordConstructorBareAssignmentSliceViolation(int value) {
		value = value;
		this.value = value;
	}
}
// === end ===

// === case: empty_constructor ===
class InputPreferRecordEmptyConstructorSliceViolation { // violation [javaRelease>=16]: Class 'InputPreferRecordEmptyConstructorSliceViolation' must be a record (all instance fields are final with no inline initializers).
	final int value;

	InputPreferRecordEmptyConstructorSliceViolation(int value) {
		this.value = value;
	}
}
// === end ===

// === case: final_class ===
final class InputPreferRecordFinalClassSliceViolation { // violation [javaRelease>=16]: Class 'InputPreferRecordFinalClassSliceViolation' must be a record (all instance fields are final with no inline initializers).
	final int value;

	InputPreferRecordFinalClassSliceViolation(int value) {
		this.value = value;
	}
}
// === end ===

// === case: generic_annotated_type_arg ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// imports: java.util.List
class InputPreferRecordGenericAnnotatedTypeArgSliceViolation { // violation [javaRelease>=16]: Class 'InputPreferRecordGenericAnnotatedTypeArgSliceViolation' must be a record (all instance fields are final with no inline initializers).
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	final List<@Ann String> items;

	InputPreferRecordGenericAnnotatedTypeArgSliceViolation(List<@Ann String> items) {
		this.items = items;
	}
}
// === end ===

// === case: generic_class ===
class InputPreferRecordGenericClassSliceViolation<T> { // violation [javaRelease>=16]: Class 'InputPreferRecordGenericClassSliceViolation' must be a record (all instance fields are final with no inline initializers).
	final T data;

	InputPreferRecordGenericClassSliceViolation(T data) {
		this.data = data;
	}
}
// === end ===

// === case: generic_class_annotated ===
// imports: java.util.List
// imports: javax.annotation.Nonnull
class InputPreferRecordGenericClassAnnotatedSliceViolation { // violation [javaRelease>=16]: Class 'InputPreferRecordGenericClassAnnotatedSliceViolation' must be a record (all instance fields are final with no inline initializers).
	@Nonnull
	final List<String> items;

	InputPreferRecordGenericClassAnnotatedSliceViolation(@Nonnull List<String> items) {
		this.items = items;
	}
}
// === end ===

// === case: generic_class_concrete ===
// imports: java.util.List
class InputPreferRecordGenericClassConcreteSliceViolation { // violation [javaRelease>=16]: Class 'InputPreferRecordGenericClassConcreteSliceViolation' must be a record (all instance fields are final with no inline initializers).
	final List<String> items;

	InputPreferRecordGenericClassConcreteSliceViolation(List<String> items) {
		this.items = items;
	}
}
// === end ===

// === case: has_side_effects ===
class InputPreferRecordHasSideEffectsSliceViolation { // violation [javaRelease>=16]: Class 'InputPreferRecordHasSideEffectsSliceViolation' must be a record (all instance fields are final with no inline initializers).
	final int id;

	InputPreferRecordHasSideEffectsSliceViolation(int id) {
		this.id = id;
		System.out.println(id);
	}
}
// === end ===

// === case: has_static_and_instance_fields ===
class InputPreferRecordHasStaticAndInstanceFieldsSliceViolation { // violation [javaRelease>=16]: Class 'InputPreferRecordHasStaticAndInstanceFieldsSliceViolation' must be a record (all instance fields are final with no inline initializers).
	static final int CONSTANT = 42;
	final String data;

	InputPreferRecordHasStaticAndInstanceFieldsSliceViolation(String data) {
		this.data = data;
	}
}
// === end ===

// === case: has_validation ===
class InputPreferRecordHasValidationSliceViolation { // violation [javaRelease>=16]: Class 'InputPreferRecordHasValidationSliceViolation' must be a record (all instance fields are final with no inline initializers).
	final int value;

	InputPreferRecordHasValidationSliceViolation(int value) {
		if (value < 0)
			throw new IllegalArgumentException();
		this.value = value;
	}
}
// === end ===

// === case: input_prefer_record_violation ===
class InputPreferRecordViolation { // violation [javaRelease>=16]: Class 'InputPreferRecordViolation' must be a record (all instance fields are final with no inline initializers).
	final int x;
	final int y;

	InputPreferRecordViolation(int x, int y) {
		this.x = x;
		this.y = y;
	}
}
// === end ===

// === case: methods_present ===
class InputPreferRecordMethodsPresentSliceViolation { // violation [javaRelease>=16]: Class 'InputPreferRecordMethodsPresentSliceViolation' must be a record (all instance fields are final with no inline initializers).
	final int value;

	InputPreferRecordMethodsPresentSliceViolation(int value) {
		this.value = value;
	}

	int doubleValue() {
		return value * 2;
	}
}
// === end ===

// === case: multiple_constructors ===
class InputPreferRecordMultipleConstructorsSliceViolation { // violation [javaRelease>=16]: Class 'InputPreferRecordMultipleConstructorsSliceViolation' must be a record (all instance fields are final with no inline initializers).
	final int value;

	InputPreferRecordMultipleConstructorsSliceViolation() {
		this.value = 0;
		System.out.println("created");
	}

	InputPreferRecordMultipleConstructorsSliceViolation(int value) {
		this.value = value;
	}
}
// === end ===

// === case: multiple_field_types ===
class InputPreferRecordMultipleFieldTypesSliceViolation { // violation [javaRelease>=16]: Class 'InputPreferRecordMultipleFieldTypesSliceViolation' must be a record (all instance fields are final with no inline initializers).
	final int value;
	final String name;

	InputPreferRecordMultipleFieldTypesSliceViolation(String name, int value) {
		this.name = name;
		this.value = value;
	}
}
// === end ===

// === case: nested_violation ===
class InputPreferRecordNestedViolationSliceOuter {
	static class InputPreferRecordNestedViolationSliceViolation { // violation [javaRelease>=16]: Class 'InputPreferRecordNestedViolationSliceViolation' must be a record (all instance fields are final with no inline initializers).
		final int value;

		InputPreferRecordNestedViolationSliceViolation(int value) {
			this.value = value;
		}
	}
}
// === end ===

// === case: non_override_equals ===
class InputPreferRecordNonOverrideEqualsSliceViolation { // violation [javaRelease>=16]: Class 'InputPreferRecordNonOverrideEqualsSliceViolation' must be a record (all instance fields are final with no inline initializers).
	final int id;

	InputPreferRecordNonOverrideEqualsSliceViolation(int id) {
		this.id = id;
	}

	public boolean equals(int other) {
		return id == other;
	}
}
// === end ===

// === case: override_non_record_method ===
class InputPreferRecordOverrideNonRecordMethodSliceViolation { // violation [javaRelease>=16]: Class 'InputPreferRecordOverrideNonRecordMethodSliceViolation' must be a record (all instance fields are final with no inline initializers).
	final int value;

	InputPreferRecordOverrideNonRecordMethodSliceViolation(int value) {
		this.value = value;
	}

	@Override
	protected Object clone() {
		return new InputPreferRecordOverrideNonRecordMethodSliceViolation(value);
	}
}
// === end ===

// === case: same_line_fields ===
class InputPreferRecordSameLineFieldsSliceViolation { // violation [javaRelease>=16]: Class 'InputPreferRecordSameLineFieldsSliceViolation' must be a record (all instance fields are final with no inline initializers).
	final int x, y;

	InputPreferRecordSameLineFieldsSliceViolation(int x, int y) {
		this.x = x;
		this.y = y;
	}
}
// === end ===

// === case: single_field ===
class InputPreferRecordSingleFieldSliceViolation { // violation [javaRelease>=16]: Class 'InputPreferRecordSingleFieldSliceViolation' must be a record (all instance fields are final with no inline initializers).
	final long timestamp;

	InputPreferRecordSingleFieldSliceViolation(long timestamp) {
		this.timestamp = timestamp;
	}
}
// === end ===

// === case: suppressed_wrong_key ===
@SuppressWarnings("unused") // violation [javaRelease>=16]: Class 'InputPreferRecordSuppressedWrongKeySliceViolation' must be a record (all instance fields are final with no inline initializers).
class InputPreferRecordSuppressedWrongKeySliceViolation {
	final int value;

	InputPreferRecordSuppressedWrongKeySliceViolation(int value) {
		this.value = value;
	}
}
// === end ===

// === case: suppressed_wrong_key_explicit ===
@SuppressWarnings(value = "unused") // violation [javaRelease>=16]: Class 'InputPreferRecordSuppressedWrongKeyExplicitSliceViolation' must be a record (all instance fields are final with no inline initializers).
class InputPreferRecordSuppressedWrongKeyExplicitSliceViolation {
	final int value;

	InputPreferRecordSuppressedWrongKeyExplicitSliceViolation(int value) {
		this.value = value;
	}
}
// === end ===

// === case: with_generic_implements ===
class InputPreferRecordWithGenericImplementsSliceViolation implements Comparable<InputPreferRecordWithGenericImplementsSliceViolation> { // violation (warning) [javaRelease>=16]: Class 'InputPreferRecordWithGenericImplementsSliceViolation' should be a record (all instance fields are final with no inline initializers).
	final int value;

	InputPreferRecordWithGenericImplementsSliceViolation(int value) {
		this.value = value;
	}

	@Override
	public int compareTo(InputPreferRecordWithGenericImplementsSliceViolation o) {
		return Integer.compare(value, o.value);
	}
}
// === end ===

// === case: with_implements ===
class InputPreferRecordWithImplementsSliceViolation implements Cloneable { // violation (warning) [javaRelease>=16]: Class 'InputPreferRecordWithImplementsSliceViolation' should be a record (all instance fields are final with no inline initializers).
	final int value;

	InputPreferRecordWithImplementsSliceViolation(int value) {
		this.value = value;
	}
}
// === end ===

// === case: with_implements_suppressed_wrong_key ===
@SuppressWarnings("unused") // violation (warning) [javaRelease>=16]: Class 'InputPreferRecordWithImplementsSuppressedWrongKeySliceViolation' should be a record (all instance fields are final with no inline initializers).
class InputPreferRecordWithImplementsSuppressedWrongKeySliceViolation implements Cloneable {
	final int value;

	InputPreferRecordWithImplementsSuppressedWrongKeySliceViolation(int value) {
		this.value = value;
	}
}

@SuppressWarnings("PreferRecord")
class InputPreferRecordWithImplementsSuppressedWrongKeySliceSibling {
	final int value;

	InputPreferRecordWithImplementsSuppressedWrongKeySliceSibling(int value) {
		this.value = value;
	}
}
// === end ===

// === case: with_multiple_implements ===
class InputPreferRecordWithMultipleImplementsSliceViolation implements Cloneable, Comparable<InputPreferRecordWithMultipleImplementsSliceViolation> { // violation (warning) [javaRelease>=16]: Class 'InputPreferRecordWithMultipleImplementsSliceViolation' should be a record (all instance fields are final with no inline initializers).
	final int value;

	InputPreferRecordWithMultipleImplementsSliceViolation(int value) {
		this.value = value;
	}

	@Override
	public int compareTo(InputPreferRecordWithMultipleImplementsSliceViolation o) {
		return Integer.compare(value, o.value);
	}
}
// === end ===