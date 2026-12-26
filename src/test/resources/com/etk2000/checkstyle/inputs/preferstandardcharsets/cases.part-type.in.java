package com.etk2000.checkstyle.inputs.preferstandardcharsets;

// === case: type_shadowing_get_bytes_in_a_class_with_an_unreadable_supertype ===
// imports: com.nonexistent.Base
class InputStandardCharsetsTypeShadowingGetBytesInAClassWithAnUnreadableSupertypeSliceViolation extends Base {
	byte[] m(String text) throws Exception {
		return text.getBytes("UTF-8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of "UTF-8".
	}
}
// === end ===

// === case: type_shadowing_get_bytes_on_a_literal_beside_a_nested_string_class ===
class InputStandardCharsetsTypeShadowingGetBytesOnALiteralBesideANestedStringClassSliceViolation {
	static class String {
	}

	byte[] m() throws Exception {
		return "x".getBytes("UTF-8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of "UTF-8".
	}
}
// === end ===

// === case: type_shadowing_get_bytes_on_a_nested_string_class_warns ===
class InputStandardCharsetsTypeShadowingGetBytesOnANestedStringClassWarnsSliceViolation {
	static class String {
		byte[] getBytes(CharSequence charset) {
			return null;
		}
	}

	Object m(String text) {
		return text.getBytes("UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
	}
}
// === end ===

// === case: type_shadowing_get_bytes_on_a_new_nested_string_warns ===
class InputStandardCharsetsTypeShadowingGetBytesOnANewNestedStringWarnsSliceViolation {
	static class String {
		String(char[] chars) {
		}

		byte[] getBytes(CharSequence charset) {
			return null;
		}
	}

	Object m(char[] chars) {
		return new String(chars).getBytes("UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
	}
}
// === end ===

// === case: type_shadowing_get_bytes_on_a_new_string_beside_a_type_not_named_string ===
class InputStandardCharsetsTypeShadowingGetBytesOnANewStringBesideATypeNotNamedStringSliceViolation {
	static class Text {
	}

	Object m(char[] chars) throws Exception {
		return new String(chars).getBytes("UTF-8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of "UTF-8".
	}
}
// === end ===

// === case: type_shadowing_get_bytes_on_a_parameter_in_a_parameterized_inner_supertype_subclass_beside_a_type_not_named_string ===
class InputStandardCharsetsTypeShadowingGetBytesOnAParameterInAParameterizedInnerSupertypeSubclassBesideATypeNotNamedStringSliceViolation {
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

		byte[] m(String text) throws Exception {
			return text.getBytes("UTF-8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of "UTF-8".
		}
	}
}
// === end ===

// === case: type_shadowing_get_bytes_on_a_parameter_in_a_parameterized_inner_supertype_subclass_declaring_string_warns ===
class InputStandardCharsetsTypeShadowingGetBytesOnAParameterInAParameterizedInnerSupertypeSubclassDeclaringStringWarnsSliceViolation {
	static class Outer<T> {
		class Inner {
			static class String {
				byte[] getBytes(CharSequence charset) {
					return null;
				}
			}
		}
	}

	static class Sub extends Outer<Object>.Inner {
		Sub(Outer<Object> outer) {
			outer.super();
		}

		Object m(String text) {
			return text.getBytes("UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
		}
	}
}
// === end ===

// === case: type_shadowing_get_bytes_on_a_record_component_beside_a_type_not_named_string ===
record InputStandardCharsetsTypeShadowingGetBytesOnARecordComponentBesideATypeNotNamedStringSliceViolation(String text) {
	static class Text {
	}

	byte[] m() throws Exception {
		return text.getBytes("UTF-8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of "UTF-8".
	}
}
// === end ===

// === case: type_shadowing_get_bytes_on_a_record_component_typed_by_a_nested_string_warns ===
record InputStandardCharsetsTypeShadowingGetBytesOnARecordComponentTypedByANestedStringWarnsSliceViolation(String text) {
	static class String {
		byte[] getBytes(CharSequence charset) {
			return null;
		}
	}

	Object m() {
		return text.getBytes("UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
	}
}
// === end ===

// === case: type_shadowing_get_bytes_on_a_this_field_read_after_a_local_string_class ===
class InputStandardCharsetsTypeShadowingGetBytesOnAThisFieldReadAfterALocalStringClassSliceViolation {
	final String text = "t";

	byte[] m(Object text) throws Exception {
		class String {
		}

		return this.text.getBytes("UTF-8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of "UTF-8".
	}
}
// === end ===

// === case: type_shadowing_get_bytes_on_an_inherited_field_typed_in_an_outer_class_declaring_string_warns ===
class InputStandardCharsetsTypeShadowingGetBytesOnAnInheritedFieldTypedInAnOuterClassDeclaringStringWarnsSliceViolation {
	static class Outer {
		static class Base {
			final String text = new String();
		}

		static class String {
			byte[] getBytes(CharSequence charset) {
				return null;
			}
		}
	}

	static class Sub extends Outer.Base {
		Object m() {
			return text.getBytes("UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
		}
	}
}
// === end ===

// === case: type_shadowing_get_bytes_on_an_outer_field_read_in_an_inner_class_declaring_string ===
class InputStandardCharsetsTypeShadowingGetBytesOnAnOuterFieldReadInAnInnerClassDeclaringStringSliceViolation {
	class Inner {
		class String {
		}

		byte[] bytes() throws Exception {
			return text.getBytes("UTF-8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of "UTF-8".
		}
	}

	final String text = "t";
}
// === end ===

// === case: type_shadowing_new_print_stream_in_a_class_with_an_unreadable_supertype ===
// imports: com.nonexistent.Base
// imports: java.io.OutputStream
// imports: java.io.PrintStream
class InputStandardCharsetsTypeShadowingNewPrintStreamInAClassWithAnUnreadableSupertypeSliceViolation extends Base {
	Object m(OutputStream out) throws Exception {
		return new PrintStream(out, true, "UTF-8"); // violation [javaRelease>=10][minSdk>=33]: Use 'StandardCharsets.UTF_8' instead of "UTF-8".
	}
}
// === end ===

// === case: type_shadowing_new_string_beside_a_type_not_named_string ===
class InputStandardCharsetsTypeShadowingNewStringBesideATypeNotNamedStringSliceViolation {
	static class Text {
	}

	Object m(byte[] data) throws Exception {
		return new String(data, "UTF-8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of "UTF-8".
	}
}
// === end ===

// === case: type_shadowing_new_string_in_a_class_with_a_readable_supertype_without_the_member ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathPlainField
class InputStandardCharsetsTypeShadowingNewStringInAClassWithAReadableSupertypeWithoutTheMemberSliceViolation extends ClasspathPlainField {
	Object m(byte[] data) throws Exception {
		return new String(data, "UTF-8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of "UTF-8".
	}
}
// === end ===

// === case: type_shadowing_new_string_in_a_class_with_an_unreadable_supertype ===
// imports: com.nonexistent.Base
class InputStandardCharsetsTypeShadowingNewStringInAClassWithAnUnreadableSupertypeSliceViolation extends Base {
	Object m(byte[] data) throws Exception {
		return new String(data, "UTF-8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of "UTF-8".
	}
}
// === end ===

// === case: type_shadowing_new_string_in_a_nested_class_of_a_class_with_an_unreadable_supertype ===
// imports: com.nonexistent.Base
class InputStandardCharsetsTypeShadowingNewStringInANestedClassOfAClassWithAnUnreadableSupertypeSliceViolation extends Base {
	static class Inner {
		Object m(byte[] data) throws Exception {
			return new String(data, "UTF-8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of "UTF-8".
		}
	}
}
// === end ===

// === case: type_shadowing_new_string_in_an_anonymous_class_inside_a_class_with_an_unreadable_supertype ===
// imports: com.nonexistent.Base
class InputStandardCharsetsTypeShadowingNewStringInAnAnonymousClassInsideAClassWithAnUnreadableSupertypeSliceViolation extends Base {
	final Object helper = new Object() {
		Object m(byte[] data) throws Exception {
			return new String(data, "UTF-8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of "UTF-8".
		}
	};
}
// === end ===

// === case: type_shadowing_new_string_local_string_class_declared_after_the_call ===
class InputStandardCharsetsTypeShadowingNewStringLocalStringClassDeclaredAfterTheCallSliceViolation {
	Object m(byte[] data) throws Exception {
		final var text = new String(data, "UTF-8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of "UTF-8".
		class String {
		}

		return text;
	}
}
// === end ===

// === case: type_shadowing_new_string_of_a_classpath_supertype_member_warns ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathJdkNamedMembers.StringHolder
class InputStandardCharsetsTypeShadowingNewStringOfAClasspathSupertypeMemberWarnsSliceViolation extends StringHolder {
	Object m(byte[] data) {
		return new String(data, "UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
	}
}
// === end ===

// === case: type_shadowing_new_string_of_a_local_string_class_warns ===
class InputStandardCharsetsTypeShadowingNewStringOfALocalStringClassWarnsSliceViolation {
	Object m(byte[] data) {
		class String {
			String(byte[] bytes, CharSequence charset) {
			}
		}

		return new String(data, "UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
	}
}
// === end ===

// === case: type_shadowing_new_string_of_a_nested_string_class_warns ===
class InputStandardCharsetsTypeShadowingNewStringOfANestedStringClassWarnsSliceViolation {
	static class String {
		String(byte[] data, CharSequence charset) {
		}
	}

	Object m(byte[] data) {
		return new String(data, "UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
	}
}
// === end ===

// === case: type_shadowing_new_string_string_declared_in_a_sibling_class ===
class InputStandardCharsetsTypeShadowingNewStringStringDeclaredInASiblingClassSliceViolation {
	static class Holder {
		Object m(byte[] data) throws Exception {
			return new String(data, "UTF-8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of "UTF-8".
		}
	}

	static class Other {
		static class String {
		}
	}
}
// === end ===

// === case: type_shadowing_string_variable_get_bytes_in_a_class_with_an_unreadable_supertype ===
// skip-reason: cannot replace the charset name: the violation names a String variable, not a charset literal
// imports: com.nonexistent.Base
class InputStandardCharsetsTypeShadowingStringVariableGetBytesInAClassWithAnUnreadableSupertypeSliceViolation extends Base {
	byte[] m(String text, String charsetName) throws Exception {
		return text.getBytes(charsetName); // violation [javaRelease>=7][minSdk>=19]: Use a 'StandardCharsets' constant instead of String variable 'charsetName'.
	}
}
// === end ===

// === case: type_shadowing_string_variable_new_string_in_a_class_with_an_unreadable_supertype ===
// skip-reason: cannot replace the charset name: the violation names a String variable, not a charset literal
// imports: com.nonexistent.Base
class InputStandardCharsetsTypeShadowingStringVariableNewStringInAClassWithAnUnreadableSupertypeSliceViolation extends Base {
	String m(byte[] data, String charsetName) throws Exception {
		return new String(data, charsetName); // violation [javaRelease>=7][minSdk>=19]: Use a 'StandardCharsets' constant instead of String variable 'charsetName'.
	}
}
// === end ===