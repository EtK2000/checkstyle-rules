package com.etk2000.checkstyle.inputs.preferspecificapi;

// === case: type_shadowing_index_of_contains_not_reported_nested_string_class ===
class InputSpecificApiTypeShadowingIndexOfContainsNotReportedNestedStringClassSliceViolation {
	static class String {
		int indexOf(CharSequence text) {
			return text.length();
		}
	}

	boolean has(String text) {
		return text.indexOf("xy") != -1;
	}
}
// === end ===

// === case: type_shadowing_index_of_contains_string_declared_in_a_sibling_class ===
// skip-reason: cannot rewrite: unrecognized API pattern
class InputSpecificApiTypeShadowingIndexOfContainsStringDeclaredInASiblingClassSliceViolation {
	static class Holder {
		boolean has(String text) {
			return text.indexOf("xy") != -1; // violation: Use '.contains(...)' instead of '.indexOf(...) != -1'.
		}
	}

	static class Other {
		static class String {
		}
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_beside_a_type_not_named_string ===
class InputSpecificApiTypeShadowingLengthEqualsZeroBesideATypeNotNamedStringSliceViolation {
	static class Text {
		int length() {
			return 0;
		}
	}

	boolean empty(String text) {
		return text.length() == 0; // violation: Use '.isEmpty()' instead of '.length() == 0'.
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_in_a_class_extending_a_parameterized_inner_of_an_unreadable_class ===
// imports: com.nonexistent.Outer
class InputSpecificApiTypeShadowingLengthEqualsZeroInAClassExtendingAParameterizedInnerOfAnUnreadableClassSliceViolation extends Outer<Object>.Inner {
	InputSpecificApiTypeShadowingLengthEqualsZeroInAClassExtendingAParameterizedInnerOfAnUnreadableClassSliceViolation(Outer<Object> outer) {
		outer.super();
	}

	boolean empty(String text) {
		return text.length() == 0; // violation: Use '.isEmpty()' instead of '.length() == 0'.
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_in_a_class_with_a_readable_supertype_without_the_member ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathPlainField
class InputSpecificApiTypeShadowingLengthEqualsZeroInAClassWithAReadableSupertypeWithoutTheMemberSliceViolation extends ClasspathPlainField {
	boolean empty(String text) {
		return text.length() == 0; // violation: Use '.isEmpty()' instead of '.length() == 0'.
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_in_a_class_with_an_unreadable_supertype ===
// imports: com.nonexistent.Base
class InputSpecificApiTypeShadowingLengthEqualsZeroInAClassWithAnUnreadableSupertypeSliceViolation extends Base {
	boolean empty(String text) {
		return text.length() == 0; // violation: Use '.isEmpty()' instead of '.length() == 0'.
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_in_a_nested_class_of_a_class_with_an_unreadable_supertype ===
// imports: com.nonexistent.Base
class InputSpecificApiTypeShadowingLengthEqualsZeroInANestedClassOfAClassWithAnUnreadableSupertypeSliceViolation extends Base {
	static class Inner {
		boolean empty(String text) {
			return text.length() == 0; // violation: Use '.isEmpty()' instead of '.length() == 0'.
		}
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_in_an_anonymous_class_inside_a_class_with_an_unreadable_supertype ===
// imports: com.nonexistent.Base
class InputSpecificApiTypeShadowingLengthEqualsZeroInAnAnonymousClassInsideAClassWithAnUnreadableSupertypeSliceViolation extends Base {
	final Object helper = new Object() {
		boolean empty(String text) {
			return text.length() == 0; // violation: Use '.isEmpty()' instead of '.length() == 0'.
		}
	};
}
// === end ===

// === case: type_shadowing_length_equals_zero_in_an_anonymous_class_of_an_unreadable_type ===
// imports: com.nonexistent.Base
class InputSpecificApiTypeShadowingLengthEqualsZeroInAnAnonymousClassOfAnUnreadableTypeSliceViolation {
	Object make() {
		return new Base() {
			boolean empty(String text) {
				return text.length() == 0; // violation: Use '.isEmpty()' instead of '.length() == 0'.
			}
		};
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_not_reported_annotated_record_component_typed_by_a_nested_string ===
record InputSpecificApiTypeShadowingLengthEqualsZeroNotReportedAnnotatedRecordComponentTypedByANestedStringSliceViolation(@Deprecated String text) {
	static class String {
		int length() {
			return 0;
		}
	}

	boolean empty() {
		return text.length() == 0;
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_not_reported_classpath_parameterized_inner_supertype_declares_string ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathGenericInnerMembers
class InputSpecificApiTypeShadowingLengthEqualsZeroNotReportedClasspathParameterizedInnerSupertypeDeclaresStringSliceViolation extends ClasspathGenericInnerMembers<Object>.StringInner {
	InputSpecificApiTypeShadowingLengthEqualsZeroNotReportedClasspathParameterizedInnerSupertypeDeclaresStringSliceViolation(ClasspathGenericInnerMembers<Object> outer) {
		outer.super();
	}

	boolean empty(String text) {
		return text.length() == 0;
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_not_reported_classpath_supertype_declares_the_member ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathJdkNamedMembers
class InputSpecificApiTypeShadowingLengthEqualsZeroNotReportedClasspathSupertypeDeclaresTheMemberSliceViolation extends ClasspathJdkNamedMembers.StringHolder {
	boolean empty(String text) {
		return text.length() == 0;
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_not_reported_component_of_a_generic_record_typed_by_a_nested_string ===
record InputSpecificApiTypeShadowingLengthEqualsZeroNotReportedComponentOfAGenericRecordTypedByANestedStringSliceViolation<T>(String text, T extra) {
	static class String {
		int length() {
			return 0;
		}
	}

	boolean empty() {
		return text.length() == 0;
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_not_reported_component_of_a_local_record_typed_by_its_nested_string ===
class InputSpecificApiTypeShadowingLengthEqualsZeroNotReportedComponentOfALocalRecordTypedByItsNestedStringSliceViolation {
	boolean m() {
		record Entry(String text) {
			static class String {
				int length() {
					return 0;
				}
			}

			boolean empty() {
				return text.length() == 0;
			}
		}

		return new Entry(null).empty();
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_not_reported_component_of_a_nested_record_typed_by_its_nested_string ===
class InputSpecificApiTypeShadowingLengthEqualsZeroNotReportedComponentOfANestedRecordTypedByItsNestedStringSliceViolation {
	record Entry(String text) {
		static class String {
			int length() {
				return 0;
			}
		}

		boolean empty() {
			return text.length() == 0;
		}
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_not_reported_field_typed_by_a_private_member_of_a_same_file_supertype ===
class InputSpecificApiTypeShadowingLengthEqualsZeroNotReportedFieldTypedByAPrivateMemberOfASameFileSupertypeSliceViolation {
	static class Base {
		private static class String {
			int length() {
				return 0;
			}
		}

		final String text = new String();
	}

	static class Sub extends Base {
		boolean empty() {
			return text.length() == 0;
		}
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_not_reported_inherited_field_typed_in_an_outer_class_declaring_string ===
class InputSpecificApiTypeShadowingLengthEqualsZeroNotReportedInheritedFieldTypedInAnOuterClassDeclaringStringSliceViolation {
	static class Outer {
		static class Base {
			final String text = new String();
		}

		static class String {
			int length() {
				return 0;
			}
		}
	}

	static class Sub extends Outer.Base {
		boolean empty() {
			return text.length() == 0;
		}
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_not_reported_inner_of_a_parameterized_static_member_declares_string ===
class InputSpecificApiTypeShadowingLengthEqualsZeroNotReportedInnerOfAParameterizedStaticMemberDeclaresStringSliceViolation {
	static class Outer {
		static class Mid<B> {
			class Inner {
				static class String {
					int length() {
						return 0;
					}
				}
			}
		}
	}

	static class Sub extends Outer.Mid<Object>.Inner {
		Sub(Outer.Mid<Object> mid) {
			mid.super();
		}

		boolean empty(String text) {
			return text.length() == 0;
		}
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_not_reported_inner_supertype_named_simply_in_a_subclass_of_the_generic_class ===
class InputSpecificApiTypeShadowingLengthEqualsZeroNotReportedInnerSupertypeNamedSimplyInASubclassOfTheGenericClassSliceViolation {
	static class Host extends Outer<Object> {
		class Sub extends Inner {
			boolean empty(String text) {
				return text.length() == 0;
			}
		}
	}

	static class Outer<T> {
		class Inner {
			static class String {
				int length() {
					return 0;
				}
			}
		}
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_not_reported_nested_string_class ===
class InputSpecificApiTypeShadowingLengthEqualsZeroNotReportedNestedStringClassSliceViolation {
	static class String {
		int length() {
			return 0;
		}
	}

	boolean empty(String text) {
		return text.length() == 0;
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_not_reported_parameterized_inner_supertype_declares_string ===
class InputSpecificApiTypeShadowingLengthEqualsZeroNotReportedParameterizedInnerSupertypeDeclaresStringSliceViolation {
	static class Outer<T> {
		class Inner {
			static class String {
				int length() {
					return 0;
				}
			}
		}
	}

	static class Sub extends Outer<Object>.Inner {
		Sub(Outer<Object> outer) {
			outer.super();
		}

		boolean empty(String text) {
			return text.length() == 0;
		}
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_not_reported_parameterized_inner_two_levels_deep_declares_string ===
class InputSpecificApiTypeShadowingLengthEqualsZeroNotReportedParameterizedInnerTwoLevelsDeepDeclaresStringSliceViolation {
	static class Outer<A> {
		class Mid<B> {
			class Inner {
				static class String {
					int length() {
						return 0;
					}
				}
			}
		}
	}

	static class Sub extends Outer<Object>.Mid<Object>.Inner {
		Sub(Outer<Object>.Mid<Object> mid) {
			mid.super();
		}

		boolean empty(String text) {
			return text.length() == 0;
		}
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_not_reported_raw_inner_supertype_of_a_generic_class_declares_string ===
class InputSpecificApiTypeShadowingLengthEqualsZeroNotReportedRawInnerSupertypeOfAGenericClassDeclaresStringSliceViolation {
	static class Outer<T> {
		class Inner {
			static class String {
				int length() {
					return 0;
				}
			}
		}
	}

	static class Sub extends Outer.Inner {
		Sub(Outer<?> outer) {
			outer.super();
		}

		boolean empty(String text) {
			return text.length() == 0;
		}
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_not_reported_record_component_read_in_a_compact_constructor ===
record InputSpecificApiTypeShadowingLengthEqualsZeroNotReportedRecordComponentReadInACompactConstructorSliceViolation(String text) {
	static class String {
		int length() {
			return 0;
		}
	}

	InputSpecificApiTypeShadowingLengthEqualsZeroNotReportedRecordComponentReadInACompactConstructorSliceViolation {
		if (text.length() == 0)
			throw new IllegalArgumentException();
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_not_reported_record_component_typed_by_a_nested_string ===
record InputSpecificApiTypeShadowingLengthEqualsZeroNotReportedRecordComponentTypedByANestedStringSliceViolation(String text) {
	static class String {
		int length() {
			return 0;
		}
	}

	boolean empty() {
		return text.length() == 0;
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_not_reported_record_component_typed_by_a_string_a_classpath_interface_declares ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathStringMemberInterface
record InputSpecificApiTypeShadowingLengthEqualsZeroNotReportedRecordComponentTypedByAStringAClasspathInterfaceDeclaresSliceViolation(String text) implements ClasspathStringMemberInterface {
	boolean empty() {
		return text.length() == 0;
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_not_reported_record_component_typed_by_a_string_a_same_file_interface_declares ===
class InputSpecificApiTypeShadowingLengthEqualsZeroNotReportedRecordComponentTypedByAStringASameFileInterfaceDeclaresSliceViolation {
	interface Named {
		class String {
			int length() {
				return 0;
			}
		}
	}

	record Entry(String text) implements Named {
		boolean empty() {
			return text.length() == 0;
		}
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_not_reported_second_record_component_typed_by_a_nested_string ===
record InputSpecificApiTypeShadowingLengthEqualsZeroNotReportedSecondRecordComponentTypedByANestedStringSliceViolation(int count, String text) {
	static class String {
		int length() {
			return 0;
		}
	}

	boolean empty() {
		return text.length() == 0;
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_not_reported_this_inherited_field_typed_in_an_outer_class_declaring_string ===
class InputSpecificApiTypeShadowingLengthEqualsZeroNotReportedThisInheritedFieldTypedInAnOuterClassDeclaringStringSliceViolation {
	static class Outer {
		static class Base {
			final String text = new String();
		}

		static class String {
			int length() {
				return 0;
			}
		}
	}

	static class Sub extends Outer.Base {
		boolean empty(Object text) {
			return this.text.length() == 0;
		}
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_not_reported_this_record_component_read_beside_a_parameter ===
record InputSpecificApiTypeShadowingLengthEqualsZeroNotReportedThisRecordComponentReadBesideAParameterSliceViolation(String text) {
	static class String {
		int length() {
			return 0;
		}
	}

	boolean empty(Object text) {
		return this.text.length() == 0;
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_not_reported_type_parameter_named_string ===
class InputSpecificApiTypeShadowingLengthEqualsZeroNotReportedTypeParameterNamedStringSliceViolation {
	<String extends CharSequence> boolean empty(String text) {
		return text.length() == 0;
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_not_reported_var_copy_of_a_record_component_typed_by_a_nested_string ===
record InputSpecificApiTypeShadowingLengthEqualsZeroNotReportedVarCopyOfARecordComponentTypedByANestedStringSliceViolation(String text) {
	static class String {
		int length() {
			return 0;
		}
	}

	boolean empty() {
		final var copy = text;
		return copy.length() == 0;
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_not_reported_var_copy_of_an_inherited_field_typed_in_an_outer_class_declaring_string ===
class InputSpecificApiTypeShadowingLengthEqualsZeroNotReportedVarCopyOfAnInheritedFieldTypedInAnOuterClassDeclaringStringSliceViolation {
	static class Outer {
		static class Base {
			final String text = new String();
		}

		static class String {
			int length() {
				return 0;
			}
		}
	}

	static class Sub extends Outer.Base {
		boolean empty() {
			final var copy = text;
			return copy.length() == 0;
		}
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_outer_field_read_in_an_inner_class_declaring_string ===
class InputSpecificApiTypeShadowingLengthEqualsZeroOuterFieldReadInAnInnerClassDeclaringStringSliceViolation {
	class Inner {
		class String {
		}

		boolean empty() {
			return text.length() == 0; // violation: Use '.isEmpty()' instead of '.length() == 0'.
		}
	}

	final String text = "t";
}
// === end ===

// === case: type_shadowing_length_equals_zero_parameterized_inner_supertype_beside_a_type_not_named_string ===
class InputSpecificApiTypeShadowingLengthEqualsZeroParameterizedInnerSupertypeBesideATypeNotNamedStringSliceViolation {
	static class Outer<T> {
		class Inner {
			static class Text {
			}
		}
	}

	static class Sub extends Outer<Object>.Inner {
		Sub(Outer<Object> outer) {
			outer.super();
		}

		boolean empty(String text) {
			return text.length() == 0; // violation: Use '.isEmpty()' instead of '.length() == 0'.
		}
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_parameterized_inner_supertype_whose_outer_class_declares_string ===
class InputSpecificApiTypeShadowingLengthEqualsZeroParameterizedInnerSupertypeWhoseOuterClassDeclaresStringSliceViolation {
	static class Outer<T> {
		class Inner {
		}

		static class String {
			int length() {
				return 0;
			}
		}
	}

	static class Sub extends Outer<Object>.Inner {
		Sub(Outer<Object> outer) {
			outer.super();
		}

		boolean empty(String text) {
			return text.length() == 0; // violation: Use '.isEmpty()' instead of '.length() == 0'.
		}
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_record_component_beside_a_type_not_named_string ===
record InputSpecificApiTypeShadowingLengthEqualsZeroRecordComponentBesideATypeNotNamedStringSliceViolation(String text) {
	static class Text {
	}

	boolean empty() {
		return text.length() == 0; // violation: Use '.isEmpty()' instead of '.length() == 0'.
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_record_component_implementing_an_interface_without_the_member ===
class InputSpecificApiTypeShadowingLengthEqualsZeroRecordComponentImplementingAnInterfaceWithoutTheMemberSliceViolation {
	interface Named {
	}

	record Entry(String text) implements Named {
		boolean empty() {
			return text.length() == 0; // violation: Use '.isEmpty()' instead of '.length() == 0'.
		}
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_record_component_local_string_class_in_a_method ===
record InputSpecificApiTypeShadowingLengthEqualsZeroRecordComponentLocalStringClassInAMethodSliceViolation(String text) {
	boolean empty() {
		class String {
		}

		return text.length() == 0; // violation: Use '.isEmpty()' instead of '.length() == 0'.
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_record_component_of_a_record_implementing_an_unreadable_interface ===
// imports: com.nonexistent.Named
record InputSpecificApiTypeShadowingLengthEqualsZeroRecordComponentOfARecordImplementingAnUnreadableInterfaceSliceViolation(String text) implements Named {
	boolean empty() {
		return text.length() == 0; // violation: Use '.isEmpty()' instead of '.length() == 0'.
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_record_component_string_declared_in_a_member_of_the_record ===
record InputSpecificApiTypeShadowingLengthEqualsZeroRecordComponentStringDeclaredInAMemberOfTheRecordSliceViolation(String text) {
	static class Holder {
		static class String {
		}
	}

	boolean empty() {
		return text.length() == 0; // violation: Use '.isEmpty()' instead of '.length() == 0'.
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_record_component_written_qualified_beside_a_nested_string ===
record InputSpecificApiTypeShadowingLengthEqualsZeroRecordComponentWrittenQualifiedBesideANestedStringSliceViolation(java.lang.String text) {
	static class String {
		int length() {
			return 0;
		}
	}

	boolean empty() {
		return text.length() == 0; // violation: Use '.isEmpty()' instead of '.length() == 0'.
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_second_var_copy_of_an_outer_field_read_in_an_inner_class_declaring_string ===
class InputSpecificApiTypeShadowingLengthEqualsZeroSecondVarCopyOfAnOuterFieldReadInAnInnerClassDeclaringStringSliceViolation {
	class Inner {
		class String {
		}

		boolean empty() {
			final var first = text;
			final var second = first;
			return second.length() == 0; // violation: Use '.isEmpty()' instead of '.length() == 0'.
		}
	}

	final String text = "t";
}
// === end ===

// === case: type_shadowing_length_equals_zero_string_declared_in_a_sibling_class ===
class InputSpecificApiTypeShadowingLengthEqualsZeroStringDeclaredInASiblingClassSliceViolation {
	static class Holder {
		boolean empty(String text) {
			return text.length() == 0; // violation: Use '.isEmpty()' instead of '.length() == 0'.
		}
	}

	static class Other {
		static class String {
		}
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_this_field_read_after_a_local_string_class ===
class InputSpecificApiTypeShadowingLengthEqualsZeroThisFieldReadAfterALocalStringClassSliceViolation {
	final String text = "t";

	boolean empty(Object text) {
		class String {
		}

		return this.text.length() == 0; // violation: Use '.isEmpty()' instead of '.length() == 0'.
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_var_copy_of_a_pattern_variable_read_after_a_local_string_class ===
class InputSpecificApiTypeShadowingLengthEqualsZeroVarCopyOfAPatternVariableReadAfterALocalStringClassSliceViolation {
	boolean empty(Object value) {
		if (value instanceof String text) {
			class String {
			}

			final var copy = text;
			return copy.length() == 0; // violation: Use '.isEmpty()' instead of '.length() == 0'.
		}
		return false;
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_var_copy_of_an_outer_field_read_in_an_inner_class_declaring_string ===
class InputSpecificApiTypeShadowingLengthEqualsZeroVarCopyOfAnOuterFieldReadInAnInnerClassDeclaringStringSliceViolation {
	class Inner {
		class String {
		}

		boolean empty() {
			final var copy = text;
			return copy.length() == 0; // violation: Use '.isEmpty()' instead of '.length() == 0'.
		}
	}

	final String text = "t";
}
// === end ===

// === case: type_shadowing_remove_zero_beside_a_type_not_named_list ===
// imports: java.util.List
class InputSpecificApiTypeShadowingRemoveZeroBesideATypeNotNamedListSliceViolation {
	static class Grid {
		int remove(int index) {
			return index;
		}
	}

	void drop(List<String> items) {
		items.remove(0); // violation [javaRelease>=21][minSdk>=35]: Use '.removeFirst()' instead of '.remove(0)'.
	}
}
// === end ===

// === case: type_shadowing_remove_zero_not_reported_nested_list_class ===
class InputSpecificApiTypeShadowingRemoveZeroNotReportedNestedListClassSliceViolation {
	static class List {
		int remove(int index) {
			return index;
		}
	}

	void drop(List items) {
		items.remove(0);
	}
}
// === end ===

// === case: type_shadowing_string_format_beside_a_type_not_named_string ===
class InputSpecificApiTypeShadowingStringFormatBesideATypeNotNamedStringSliceViolation {
	static class Text {
		static CharSequence format(CharSequence pattern, Object... args) {
			return pattern;
		}
	}

	Object text(Object value) {
		return String.format("a %s", value); // violation [javaRelease>=15][minSdk>=34]: Use '.formatted(...)' instead of 'String.format(...)'.
	}
}
// === end ===

// === case: type_shadowing_string_format_in_a_class_with_an_unreadable_supertype ===
// imports: com.nonexistent.Base
class InputSpecificApiTypeShadowingStringFormatInAClassWithAnUnreadableSupertypeSliceViolation extends Base {
	Object text(Object value) {
		return String.format("a %s", value); // violation [javaRelease>=15][minSdk>=34]: Use '.formatted(...)' instead of 'String.format(...)'.
	}
}
// === end ===

// === case: type_shadowing_string_format_local_string_class_declared_after_the_call ===
class InputSpecificApiTypeShadowingStringFormatLocalStringClassDeclaredAfterTheCallSliceViolation {
	Object text(Object value) {
		final var text = String.format("a %s", value); // violation [javaRelease>=15][minSdk>=34]: Use '.formatted(...)' instead of 'String.format(...)'.
		class String {
		}

		return text;
	}
}
// === end ===

// === case: type_shadowing_string_format_local_string_class_in_another_method ===
class InputSpecificApiTypeShadowingStringFormatLocalStringClassInAnotherMethodSliceViolation {
	void other() {
		class String {
		}
	}

	Object text(Object value) {
		return String.format("a %s", value); // violation [javaRelease>=15][minSdk>=34]: Use '.formatted(...)' instead of 'String.format(...)'.
	}
}
// === end ===

// === case: type_shadowing_string_format_not_reported_local_string_class ===
class InputSpecificApiTypeShadowingStringFormatNotReportedLocalStringClassSliceViolation {
	Object text(Object value) {
		class String {
			static CharSequence format(CharSequence pattern, Object... args) {
				return pattern;
			}
		}

		return String.format("a %s", value);
	}
}
// === end ===

// === case: type_shadowing_string_format_not_reported_nested_string_class ===
class InputSpecificApiTypeShadowingStringFormatNotReportedNestedStringClassSliceViolation {
	static class String {
		static CharSequence format(CharSequence pattern, Object... args) {
			return pattern;
		}
	}

	Object text(Object value) {
		return String.format("a %s", value);
	}
}
// === end ===

// === case: type_shadowing_string_format_not_reported_variable_named_string ===
class InputSpecificApiTypeShadowingStringFormatNotReportedVariableNamedStringSliceViolation {
	static class Helper {
		CharSequence format(CharSequence pattern, Object... args) {
			return pattern;
		}
	}

	Object text(Helper String, Object value) {
		return String.format("a %s", value);
	}
}
// === end ===

// === case: type_shadowing_string_format_string_declared_in_a_sibling_class ===
class InputSpecificApiTypeShadowingStringFormatStringDeclaredInASiblingClassSliceViolation {
	static class Holder {
		Object text(Object value) {
			return String.format("a %s", value); // violation [javaRelease>=15][minSdk>=34]: Use '.formatted(...)' instead of 'String.format(...)'.
		}
	}

	static class Other {
		static class String {
		}
	}
}
// === end ===