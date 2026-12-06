package com.etk2000.checkstyle.inputs.jitinefficiency;

// === case: type_shadowing_append_concat_beside_a_type_not_named_string_builder ===
class InputJitInefficiencyTypeShadowingAppendConcatBesideATypeNotNamedStringBuilderSliceViolation {
	static class Sink {
	}

	void m(String a, String b) {
		final var out = new StringBuilder();
		out.append(a + b); // violation: Use chained '.append(...)' calls instead of string concatenation inside '.append(...)'.
	}
}
// === end ===

// === case: type_shadowing_append_concat_field_of_a_holder_beside_a_type_not_named_string_builder ===
class InputJitInefficiencyTypeShadowingAppendConcatFieldOfAHolderBesideATypeNotNamedStringBuilderSliceViolation {
	static class Holder {
		static class Sink {
		}

		final StringBuilder sb = new StringBuilder();
	}

	void m(Holder holder, String a, String b) {
		holder.sb.append(a + b); // violation: Use chained '.append(...)' calls instead of string concatenation inside '.append(...)'.
	}
}
// === end ===

// === case: type_shadowing_append_concat_holder_field_read_where_a_nested_string_builder_is_declared ===
class InputJitInefficiencyTypeShadowingAppendConcatHolderFieldReadWhereANestedStringBuilderIsDeclaredSliceViolation {
	static class Holder {
		final StringBuilder sb = new StringBuilder();
	}

	static class User {
		static class StringBuilder {
		}

		void m(Holder holder, String a, String b) {
			holder.sb.append(a + b); // violation: Use chained '.append(...)' calls instead of string concatenation inside '.append(...)'.
		}
	}
}
// === end ===

// === case: type_shadowing_append_concat_in_a_class_with_an_unreadable_supertype ===
// imports: com.nonexistent.Base
class InputJitInefficiencyTypeShadowingAppendConcatInAClassWithAnUnreadableSupertypeSliceViolation extends Base {
	void m(String a, String b) {
		final var out = new StringBuilder();
		out.append(a + b); // violation: Use chained '.append(...)' calls instead of string concatenation inside '.append(...)'.
	}
}
// === end ===

// === case: type_shadowing_append_concat_not_reported_cast_to_nested_string_builder ===
class InputJitInefficiencyTypeShadowingAppendConcatNotReportedCastToNestedStringBuilderSliceViolation {
	static class StringBuilder {
		StringBuilder append(CharSequence text) {
			return this;
		}
	}

	Object m(Object o, String a, String b) {
		return ((StringBuilder) o).append(a + b);
	}
}
// === end ===

// === case: type_shadowing_append_concat_not_reported_field_of_a_holder_declaring_a_nested_string_builder ===
class InputJitInefficiencyTypeShadowingAppendConcatNotReportedFieldOfAHolderDeclaringANestedStringBuilderSliceViolation {
	static class Holder {
		static class StringBuilder {
			void append(CharSequence text) {
			}
		}

		final StringBuilder sb = new StringBuilder();
	}

	void m(Holder holder, String a, String b) {
		holder.sb.append(a + b);
	}
}
// === end ===

// === case: type_shadowing_append_concat_not_reported_holder_field_where_the_holder_and_the_call_share_a_nested_string_builder ===
class InputJitInefficiencyTypeShadowingAppendConcatNotReportedHolderFieldWhereTheHolderAndTheCallShareANestedStringBuilderSliceViolation {
	static class Holder {
		final StringBuilder out = new StringBuilder();
	}

	static class StringBuilder {
		StringBuilder append(CharSequence text) {
			return this;
		}
	}

	void m(Holder holder, String a, String b) {
		holder.out.append(a + b);
	}
}
// === end ===

// === case: type_shadowing_append_concat_not_reported_inherited_field_typed_in_an_outer_class_declaring_string_builder ===
class InputJitInefficiencyTypeShadowingAppendConcatNotReportedInheritedFieldTypedInAnOuterClassDeclaringStringBuilderSliceViolation {
	static class Outer {
		static class Base {
			final StringBuilder sb = new StringBuilder();
		}

		static class StringBuilder {
			void append(CharSequence text) {
			}
		}
	}

	static class Sub extends Outer.Base {
		void m(String a, String b) {
			sb.append(a + b);
		}
	}
}
// === end ===

// === case: type_shadowing_append_concat_not_reported_nested_string_builder_class ===
class InputJitInefficiencyTypeShadowingAppendConcatNotReportedNestedStringBuilderClassSliceViolation {
	static class StringBuilder {
		StringBuilder append(CharSequence text) {
			return this;
		}
	}

	void m(StringBuilder out, String a, String b) {
		out.append(a + b);
	}
}
// === end ===

// === case: type_shadowing_append_concat_not_reported_nested_string_builder_class_var_local ===
class InputJitInefficiencyTypeShadowingAppendConcatNotReportedNestedStringBuilderClassVarLocalSliceViolation {
	static class StringBuilder {
		StringBuilder append(CharSequence text) {
			return this;
		}
	}

	void m(String a, String b) {
		final var out = new StringBuilder();
		out.append(a + b);
	}
}
// === end ===

// === case: type_shadowing_append_concat_not_reported_nested_string_builder_field ===
class InputJitInefficiencyTypeShadowingAppendConcatNotReportedNestedStringBuilderFieldSliceViolation {
	static class StringBuilder {
		StringBuilder append(CharSequence text) {
			return this;
		}
	}

	final StringBuilder out = new StringBuilder();

	void m(String a, String b) {
		out.append(a + b);
	}
}
// === end ===

// === case: type_shadowing_append_concat_not_reported_new_nested_string_builder ===
class InputJitInefficiencyTypeShadowingAppendConcatNotReportedNewNestedStringBuilderSliceViolation {
	static class StringBuilder {
		StringBuilder append(CharSequence text) {
			return this;
		}
	}

	Object m(String a, String b) {
		return new StringBuilder().append(a + b);
	}
}
// === end ===

// === case: type_shadowing_append_concat_not_reported_qualified_this_field_typed_by_an_outer_nested_string_builder ===
class InputJitInefficiencyTypeShadowingAppendConcatNotReportedQualifiedThisFieldTypedByAnOuterNestedStringBuilderSliceViolation {
	static class Outer {
		static class StringBuilder {
			void append(CharSequence text) {
			}
		}

		class Inner {
			void m(Object sb, String a, String b) {
				Outer.this.sb.append(a + b);
			}
		}

		final StringBuilder sb = new StringBuilder();
	}
}
// === end ===

// === case: type_shadowing_append_concat_not_reported_record_component_typed_by_a_nested_string_builder ===
record InputJitInefficiencyTypeShadowingAppendConcatNotReportedRecordComponentTypedByANestedStringBuilderSliceViolation(StringBuilder out) {
	static class StringBuilder {
		void append(CharSequence text) {
		}
	}

	void m(String a, String b) {
		out.append(a + b);
	}
}
// === end ===

// === case: type_shadowing_append_concat_not_reported_super_field_typed_in_an_outer_class_declaring_string_builder ===
class InputJitInefficiencyTypeShadowingAppendConcatNotReportedSuperFieldTypedInAnOuterClassDeclaringStringBuilderSliceViolation {
	static class Outer {
		static class Base {
			final StringBuilder sb = new StringBuilder();
		}

		static class StringBuilder {
			void append(CharSequence text) {
			}
		}
	}

	static class Sub extends Outer.Base {
		void m(Object sb, String a, String b) {
			super.sb.append(a + b);
		}
	}
}
// === end ===

// === case: type_shadowing_append_concat_not_reported_this_field_typed_in_an_outer_class_declaring_string_builder ===
class InputJitInefficiencyTypeShadowingAppendConcatNotReportedThisFieldTypedInAnOuterClassDeclaringStringBuilderSliceViolation {
	static class Outer {
		static class Base {
			final StringBuilder sb = new StringBuilder();
		}

		static class StringBuilder {
			void append(CharSequence text) {
			}
		}
	}

	static class Sub extends Outer.Base {
		void m(Object sb, String a, String b) {
			this.sb.append(a + b);
		}
	}
}
// === end ===

// === case: type_shadowing_append_concat_not_reported_this_record_component_beside_a_parameter ===
record InputJitInefficiencyTypeShadowingAppendConcatNotReportedThisRecordComponentBesideAParameterSliceViolation(StringBuilder out) {
	static class StringBuilder {
		void append(CharSequence text) {
		}
	}

	void m(Object out, String a, String b) {
		this.out.append(a + b);
	}
}
// === end ===

// === case: type_shadowing_append_concat_operand_outer_field_read_in_an_inner_class_declaring_string ===
class InputJitInefficiencyTypeShadowingAppendConcatOperandOuterFieldReadInAnInnerClassDeclaringStringSliceViolation {
	class Inner {
		class String {
		}

		void m(StringBuilder out) {
			out.append(text + 1); // violation: Use chained '.append(...)' calls instead of string concatenation inside '.append(...)'.
		}
	}

	final String text = "t";
}
// === end ===

// === case: type_shadowing_append_concat_outer_field_read_in_an_inner_class_declaring_string_builder ===
class InputJitInefficiencyTypeShadowingAppendConcatOuterFieldReadInAnInnerClassDeclaringStringBuilderSliceViolation {
	class Inner {
		class StringBuilder {
		}

		void m(String a, String b) {
			sb.append(a + b); // violation: Use chained '.append(...)' calls instead of string concatenation inside '.append(...)'.
		}
	}

	final StringBuilder sb = new StringBuilder();
}
// === end ===

// === case: type_shadowing_append_concat_qualified_this_field_read_in_an_inner_class_declaring_string_builder ===
class InputJitInefficiencyTypeShadowingAppendConcatQualifiedThisFieldReadInAnInnerClassDeclaringStringBuilderSliceViolation {
	static class Outer {
		class Inner {
			class StringBuilder {
			}

			void m(Object sb, String a, String b) {
				Outer.this.sb.append(a + b); // violation: Use chained '.append(...)' calls instead of string concatenation inside '.append(...)'.
			}
		}

		final StringBuilder sb = new StringBuilder();
	}
}
// === end ===

// === case: type_shadowing_append_concat_record_component_beside_a_type_not_named_string_builder ===
record InputJitInefficiencyTypeShadowingAppendConcatRecordComponentBesideATypeNotNamedStringBuilderSliceViolation(StringBuilder out) {
	static class Text {
	}

	void m(String a, String b) {
		out.append(a + b); // violation: Use chained '.append(...)' calls instead of string concatenation inside '.append(...)'.
	}
}
// === end ===

// === case: type_shadowing_append_concat_string_builder_declared_in_a_sibling_class ===
class InputJitInefficiencyTypeShadowingAppendConcatStringBuilderDeclaredInASiblingClassSliceViolation {
	static class Holder {
		void m(String a, String b) {
			final var out = new StringBuilder();
			out.append(a + b); // violation: Use chained '.append(...)' calls instead of string concatenation inside '.append(...)'.
		}
	}

	static class Other {
		static class StringBuilder {
		}
	}
}
// === end ===

// === case: type_shadowing_append_concat_super_field_read_in_a_class_declaring_string_builder ===
class InputJitInefficiencyTypeShadowingAppendConcatSuperFieldReadInAClassDeclaringStringBuilderSliceViolation {
	static class Base {
		final StringBuilder sb = new StringBuilder();
	}

	static class Sub extends Base {
		static class StringBuilder {
		}

		void m(Object sb, String a, String b) {
			super.sb.append(a + b); // violation: Use chained '.append(...)' calls instead of string concatenation inside '.append(...)'.
		}
	}
}
// === end ===

// === case: type_shadowing_append_concat_this_field_read_after_a_local_string_builder_class ===
class InputJitInefficiencyTypeShadowingAppendConcatThisFieldReadAfterALocalStringBuilderClassSliceViolation {
	final StringBuilder sb = new StringBuilder();

	void m(Object sb, String a, String b) {
		class StringBuilder {
		}

		this.sb.append(a + b); // violation: Use chained '.append(...)' calls instead of string concatenation inside '.append(...)'.
	}
}
// === end ===

// === case: type_shadowing_boxed_accumulator_beside_a_type_not_named_integer ===
// skip-reason: cannot rewrite the boxed accumulator: this shape is not supported
class InputJitInefficiencyTypeShadowingBoxedAccumulatorBesideATypeNotNamedIntegerSliceViolation {
	static class Counter {
	}

	void m(int n) {
		Integer total = 0; // violation: Use a primitive type for accumulator 'total' instead of 'Integer' (it is autoboxed on every loop iteration).
		for (var i = 0; i < n; ++i)
			total += i;
		System.out.println(total);
	}
}
// === end ===

// === case: type_shadowing_boxed_accumulator_in_a_class_with_an_unreadable_supertype ===
// skip-reason: cannot rewrite the boxed accumulator: this shape is not supported
// imports: com.nonexistent.Base
class InputJitInefficiencyTypeShadowingBoxedAccumulatorInAClassWithAnUnreadableSupertypeSliceViolation extends Base {
	void m(int n) {
		Integer total = 0; // violation: Use a primitive type for accumulator 'total' instead of 'Integer' (it is autoboxed on every loop iteration).
		for (var i = 0; i < n; ++i)
			total += i;
		System.out.println(total);
	}
}
// === end ===

// === case: type_shadowing_boxed_accumulator_integer_declared_in_a_sibling_class ===
// skip-reason: cannot rewrite the boxed accumulator: this shape is not supported
class InputJitInefficiencyTypeShadowingBoxedAccumulatorIntegerDeclaredInASiblingClassSliceViolation {
	static class Holder {
		void m(int n) {
			Integer total = 0; // violation: Use a primitive type for accumulator 'total' instead of 'Integer' (it is autoboxed on every loop iteration).
			for (var i = 0; i < n; ++i)
				total += i;
			System.out.println(total);
		}
	}

	static class Other {
		static class Integer {
		}
	}
}
// === end ===

// === case: type_shadowing_boxed_accumulator_local_integer_class_declared_after_the_loop ===
// skip-reason: cannot rewrite the boxed accumulator: this shape is not supported
class InputJitInefficiencyTypeShadowingBoxedAccumulatorLocalIntegerClassDeclaredAfterTheLoopSliceViolation {
	void m(int n) {
		Integer total = 0; // violation: Use a primitive type for accumulator 'total' instead of 'Integer' (it is autoboxed on every loop iteration).
		for (var i = 0; i < n; ++i)
			total += i;
		class Integer {
		}

		System.out.println(total);
	}
}
// === end ===

// === case: type_shadowing_boxed_accumulator_not_reported_classpath_supertype_declares_the_member ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathJdkNamedMembers
class InputJitInefficiencyTypeShadowingBoxedAccumulatorNotReportedClasspathSupertypeDeclaresTheMemberSliceViolation extends ClasspathJdkNamedMembers.IntegerHolder {
	void m(int n) {
		Integer total = null;
		for (var i = 0; i < n; ++i)
			total = total != null ? total : new Integer(i);
		System.out.println(total);
	}
}
// === end ===

// === case: type_shadowing_boxed_accumulator_not_reported_local_integer_class ===
class InputJitInefficiencyTypeShadowingBoxedAccumulatorNotReportedLocalIntegerClassSliceViolation {
	void m(int n) {
		class Integer {
			Integer(int value) {
			}
		}

		Integer total = null;
		for (var i = 0; i < n; ++i)
			total = total != null ? total : new Integer(i);
		System.out.println(total);
	}
}
// === end ===

// === case: type_shadowing_boxed_accumulator_not_reported_nested_integer_class ===
class InputJitInefficiencyTypeShadowingBoxedAccumulatorNotReportedNestedIntegerClassSliceViolation {
	static class Integer {
		Integer(int value) {
		}
	}

	void m(int n) {
		Integer total = null;
		for (var i = 0; i < n; ++i)
			total = total != null ? total : new Integer(i);
		System.out.println(total);
	}
}
// === end ===

// === case: type_shadowing_boxed_constructor_in_a_class_with_an_unreadable_supertype ===
// imports: com.nonexistent.Base
class InputJitInefficiencyTypeShadowingBoxedConstructorInAClassWithAnUnreadableSupertypeSliceViolation extends Base {
	Object m() {
		return new Integer(42); // violation: Use 'Integer.valueOf(...)' instead of 'new Integer(...)'.
	}
}
// === end ===

// === case: type_shadowing_boxed_constructor_not_reported_nested_integer_class ===
class InputJitInefficiencyTypeShadowingBoxedConstructorNotReportedNestedIntegerClassSliceViolation {
	static class Integer {
		Integer(int value) {
		}
	}

	Object m() {
		return new Integer(42);
	}
}
// === end ===

// === case: type_shadowing_boxed_constructor_not_reported_qualified_beside_a_local_integer_class ===
class InputJitInefficiencyTypeShadowingBoxedConstructorNotReportedQualifiedBesideALocalIntegerClassSliceViolation {
	Object m() {
		class Integer {
		}

		return new java.lang.Integer(42);
	}
}
// === end ===

// === case: type_shadowing_boxed_constructor_not_reported_qualified_beside_a_nested_integer_class ===
class InputJitInefficiencyTypeShadowingBoxedConstructorNotReportedQualifiedBesideANestedIntegerClassSliceViolation {
	static class Integer {
		Integer(int value) {
		}
	}

	Object m() {
		return new java.lang.Integer(42);
	}
}
// === end ===

// === case: type_shadowing_boxed_constructor_not_reported_qualified_boolean_beside_a_nested_boolean_class ===
class InputJitInefficiencyTypeShadowingBoxedConstructorNotReportedQualifiedBooleanBesideANestedBooleanClassSliceViolation {
	static class Boolean {
	}

	Object m() {
		return new java.lang.Boolean(true);
	}
}
// === end ===

// === case: type_shadowing_double_brace_beside_a_type_not_named_hash_map ===
// skip-reason: cannot rewrite the double-brace initialization: this shape is not supported
// imports: java.util.HashMap
class InputJitInefficiencyTypeShadowingDoubleBraceBesideATypeNotNamedHashMapSliceViolation {
	static class Table {
	}

	void m() {
		final var map = new HashMap<String, String>() {{ // violation: Use a constructor or 'List.of(...)'/'Map.of(...)'/'Set.of(...)' instead of double-brace initialization.
			put("k", "v");
		}};
		System.out.println(map);
	}
}
// === end ===

// === case: type_shadowing_double_brace_in_a_class_with_an_unreadable_supertype ===
// skip-reason: cannot rewrite the double-brace initialization: this shape is not supported
// imports: com.nonexistent.Base
// imports: java.util.HashMap
class InputJitInefficiencyTypeShadowingDoubleBraceInAClassWithAnUnreadableSupertypeSliceViolation extends Base {
	void m() {
		final var map = new HashMap<String, String>() {{ // violation: Use a constructor or 'List.of(...)'/'Map.of(...)'/'Set.of(...)' instead of double-brace initialization.
			put("k", "v");
		}};
		System.out.println(map);
	}
}
// === end ===

// === case: type_shadowing_double_brace_not_reported_nested_hash_map_class ===
class InputJitInefficiencyTypeShadowingDoubleBraceNotReportedNestedHashMapClassSliceViolation {
	static class HashMap<K, V> {
		void put(K key, V value) {
		}
	}

	void m() {
		final var map = new HashMap<String, String>() {{
			put("k", "v");
		}};
		System.out.println(map);
	}
}
// === end ===

// === case: type_shadowing_empty_string_concat_in_a_class_with_a_readable_supertype_without_the_member ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathPlainField
class InputJitInefficiencyTypeShadowingEmptyStringConcatInAClassWithAReadableSupertypeWithoutTheMemberSliceViolation extends ClasspathPlainField {
	Object m(int x) {
		return "" + x; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
	}
}
// === end ===

// === case: type_shadowing_empty_string_concat_in_a_class_with_an_unreadable_supertype ===
// imports: com.nonexistent.Base
class InputJitInefficiencyTypeShadowingEmptyStringConcatInAClassWithAnUnreadableSupertypeSliceViolation extends Base {
	Object m(int x) {
		return "" + x; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
	}
}
// === end ===

// === case: type_shadowing_empty_string_concat_in_a_nested_class_of_a_class_with_an_unreadable_supertype ===
// imports: com.nonexistent.Base
class InputJitInefficiencyTypeShadowingEmptyStringConcatInANestedClassOfAClassWithAnUnreadableSupertypeSliceViolation extends Base {
	static class Inner {
		Object m(int x) {
			return "" + x; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
		}
	}
}
// === end ===

// === case: type_shadowing_empty_string_concat_in_an_anonymous_class_inside_a_class_with_an_unreadable_supertype ===
// imports: com.nonexistent.Base
class InputJitInefficiencyTypeShadowingEmptyStringConcatInAnAnonymousClassInsideAClassWithAnUnreadableSupertypeSliceViolation extends Base {
	final Object helper = new Object() {
		Object m(int x) {
			return "" + x; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
		}
	};
}
// === end ===

// === case: type_shadowing_empty_string_concat_in_an_anonymous_class_of_an_unreadable_type ===
// imports: com.nonexistent.Base
class InputJitInefficiencyTypeShadowingEmptyStringConcatInAnAnonymousClassOfAnUnreadableTypeSliceViolation {
	Object make() {
		return new Base() {
			Object m(int x) {
				return "" + x; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
			}
		};
	}
}
// === end ===

// === case: type_shadowing_empty_string_concat_not_reported_classpath_supertype_declares_the_member ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathJdkNamedMembers
class InputJitInefficiencyTypeShadowingEmptyStringConcatNotReportedClasspathSupertypeDeclaresTheMemberSliceViolation extends ClasspathJdkNamedMembers.StringHolder {
	Object m(int x) {
		return "" + x;
	}
}
// === end ===

// === case: type_shadowing_empty_string_concat_not_reported_classpath_supertype_inherits_two_string_members ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathAmbiguousString
class InputJitInefficiencyTypeShadowingEmptyStringConcatNotReportedClasspathSupertypeInheritsTwoStringMembersSliceViolation extends ClasspathAmbiguousString {
	Object m(int x) {
		return "" + x;
	}
}
// === end ===

// === case: type_shadowing_empty_string_concat_not_reported_nested_string_class ===
class InputJitInefficiencyTypeShadowingEmptyStringConcatNotReportedNestedStringClassSliceViolation {
	static class String {
		static String valueOf(Object value) {
			return null;
		}
	}

	Object m(int x) {
		return "" + x;
	}
}
// === end ===

// === case: type_shadowing_empty_string_concat_not_reported_parameterized_inner_supertype_declares_string ===
class InputJitInefficiencyTypeShadowingEmptyStringConcatNotReportedParameterizedInnerSupertypeDeclaresStringSliceViolation {
	static class Outer<T> {
		class Inner {
			static class String {
				static String valueOf(Object value) {
					return null;
				}
			}
		}
	}

	static class Sub extends Outer<Object>.Inner {
		Sub(Outer<Object> outer) {
			outer.super();
		}

		Object m(int x) {
			return "" + x;
		}
	}
}
// === end ===