package com.etk2000.checkstyle.inputs.jitinefficiency;

// === case: type_shadowing_empty_string_concat_not_reported_string_inherited_two_levels_out_from_a_same_file_supertype ===
class InputJitInefficiencyTypeShadowingEmptyStringConcatNotReportedStringInheritedTwoLevelsOutFromASameFileSupertypeSliceViolation {
	static class Base {
		static class String {
		}
	}

	static class Sub extends Base {
		class Middle {
			class Leaf {
				Object m(int x) {
					return "" + x;
				}
			}
		}
	}
}
// === end ===

// === case: type_shadowing_empty_string_concat_parameterized_inner_supertype_beside_a_type_not_named_string ===
class InputJitInefficiencyTypeShadowingEmptyStringConcatParameterizedInnerSupertypeBesideATypeNotNamedStringSliceViolation {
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

		Object m(int x) {
			return "" + x; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
		}
	}
}
// === end ===

// === case: type_shadowing_empty_string_concat_string_declared_in_a_sibling_class ===
class InputJitInefficiencyTypeShadowingEmptyStringConcatStringDeclaredInASiblingClassSliceViolation {
	static class Holder {
		Object m(int x) {
			return "" + x; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
		}
	}

	static class Other {
		static class String {
		}
	}
}
// === end ===

// === case: type_shadowing_new_string_beside_a_type_not_named_string ===
class InputJitInefficiencyTypeShadowingNewStringBesideATypeNotNamedStringSliceViolation {
	static class Text {
		Text(CharSequence text) {
		}
	}

	Object m() {
		return new String("x"); // violation: Use the string literal directly instead of wrapping it in 'new String(...)'.
	}
}
// === end ===

// === case: type_shadowing_new_string_in_a_class_with_an_unreadable_supertype ===
// imports: com.nonexistent.Base
class InputJitInefficiencyTypeShadowingNewStringInAClassWithAnUnreadableSupertypeSliceViolation extends Base {
	Object m() {
		return new String("x"); // violation: Use the string literal directly instead of wrapping it in 'new String(...)'.
	}
}
// === end ===

// === case: type_shadowing_new_string_local_string_class_declared_after_the_call ===
class InputJitInefficiencyTypeShadowingNewStringLocalStringClassDeclaredAfterTheCallSliceViolation {
	Object m() {
		final var copy = new String("x"); // violation: Use the string literal directly instead of wrapping it in 'new String(...)'.
		class String {
		}

		return copy;
	}
}
// === end ===

// === case: type_shadowing_new_string_not_reported_local_string_class ===
class InputJitInefficiencyTypeShadowingNewStringNotReportedLocalStringClassSliceViolation {
	Object m() {
		class String {
			String(CharSequence text) {
			}
		}

		return new String("x");
	}
}
// === end ===

// === case: type_shadowing_new_string_not_reported_nested_string_class ===
class InputJitInefficiencyTypeShadowingNewStringNotReportedNestedStringClassSliceViolation {
	static class String {
		String(CharSequence text) {
		}
	}

	Object m() {
		return new String("x");
	}
}
// === end ===

// === case: type_shadowing_new_string_not_reported_outer_field_read_in_an_inner_class_declaring_string ===
class InputJitInefficiencyTypeShadowingNewStringNotReportedOuterFieldReadInAnInnerClassDeclaringStringSliceViolation {
	class Inner {
		class String {
		}

		Object copy() {
			return new java.lang.String(text);
		}
	}

	final String text = "t";
}
// === end ===

// === case: type_shadowing_new_string_not_reported_qualified_beside_a_nested_string_class ===
class InputJitInefficiencyTypeShadowingNewStringNotReportedQualifiedBesideANestedStringClassSliceViolation {
	static class String {
		String(CharSequence text) {
		}
	}

	Object m() {
		return new java.lang.String("x");
	}
}
// === end ===

// === case: type_shadowing_new_string_string_declared_in_a_sibling_class ===
class InputJitInefficiencyTypeShadowingNewStringStringDeclaredInASiblingClassSliceViolation {
	static class Holder {
		Object m() {
			return new String("x"); // violation: Use the string literal directly instead of wrapping it in 'new String(...)'.
		}
	}

	static class Other {
		static class String {
		}
	}
}
// === end ===

// === case: type_shadowing_regex_in_loop_beside_a_type_not_named_string ===
// skip-reason: cannot hoist the regex method out of the loop: this shape is not supported
class InputJitInefficiencyTypeShadowingRegexInLoopBesideATypeNotNamedStringSliceViolation {
	static class Text {
		boolean matches(CharSequence regex) {
			return false;
		}
	}

	int count(String text, int n) {
		var total = 0;
		for (var i = 0; i < n; ++i)
			total += text.matches("a+") ? 1 : 0; // violation: Hoist a 'Pattern.compile(...)' outside the loop instead of calling '.matches(...)' (it compiles the regex on every call).
		return total;
	}
}
// === end ===

// === case: type_shadowing_regex_in_loop_in_a_class_with_an_unreadable_supertype ===
// skip-reason: cannot hoist the regex method out of the loop: this shape is not supported
// imports: com.nonexistent.Base
class InputJitInefficiencyTypeShadowingRegexInLoopInAClassWithAnUnreadableSupertypeSliceViolation extends Base {
	int count(String text, int n) {
		var total = 0;
		for (var i = 0; i < n; ++i)
			total += text.matches("a+") ? 1 : 0; // violation: Hoist a 'Pattern.compile(...)' outside the loop instead of calling '.matches(...)' (it compiles the regex on every call).
		return total;
	}
}
// === end ===

// === case: type_shadowing_regex_in_loop_not_reported_inherited_field_typed_in_an_outer_class_declaring_string ===
class InputJitInefficiencyTypeShadowingRegexInLoopNotReportedInheritedFieldTypedInAnOuterClassDeclaringStringSliceViolation {
	static class Outer {
		static class Base {
			final String text = new String();
		}

		static class String {
			boolean matches(CharSequence regex) {
				return false;
			}
		}
	}

	static class Sub extends Outer.Base {
		int count(int n) {
			var total = 0;
			for (var i = 0; i < n; ++i)
				total += text.matches("a+") ? 1 : 0;
			return total;
		}
	}
}
// === end ===

// === case: type_shadowing_regex_in_loop_not_reported_nested_string_class ===
class InputJitInefficiencyTypeShadowingRegexInLoopNotReportedNestedStringClassSliceViolation {
	static class String {
		boolean matches(CharSequence regex) {
			return false;
		}
	}

	int count(String text, int n) {
		var total = 0;
		for (var i = 0; i < n; ++i)
			total += text.matches("a+") ? 1 : 0;
		return total;
	}
}
// === end ===

// === case: type_shadowing_regex_in_loop_not_reported_record_component_typed_by_a_nested_string ===
record InputJitInefficiencyTypeShadowingRegexInLoopNotReportedRecordComponentTypedByANestedStringSliceViolation(String text) {
	static class String {
		boolean matches(CharSequence regex) {
			return false;
		}
	}

	int count(int n) {
		var total = 0;
		for (var i = 0; i < n; ++i)
			total += text.matches("a+") ? 1 : 0;
		return total;
	}
}
// === end ===

// === case: type_shadowing_regex_in_loop_outer_field_read_in_an_inner_class_declaring_string ===
// skip-reason: cannot hoist the regex method out of the loop: this shape is not supported
class InputJitInefficiencyTypeShadowingRegexInLoopOuterFieldReadInAnInnerClassDeclaringStringSliceViolation {
	class Inner {
		class String {
		}

		int count(int n) {
			var total = 0;
			for (var i = 0; i < n; ++i)
				total += text.matches("a+") ? 1 : 0; // violation: Hoist a 'Pattern.compile(...)' outside the loop instead of calling '.matches(...)' (it compiles the regex on every call).
			return total;
		}
	}

	final String text = "t";
}
// === end ===

// === case: type_shadowing_regex_in_loop_record_component_beside_a_type_not_named_string ===
// skip-reason: cannot hoist the regex method out of the loop: this shape is not supported
record InputJitInefficiencyTypeShadowingRegexInLoopRecordComponentBesideATypeNotNamedStringSliceViolation(String text) {
	static class Text {
		boolean matches(CharSequence regex) {
			return false;
		}
	}

	int count(int n) {
		var total = 0;
		for (var i = 0; i < n; ++i)
			total += text.matches("a+") ? 1 : 0; // violation: Hoist a 'Pattern.compile(...)' outside the loop instead of calling '.matches(...)' (it compiles the regex on every call).
		return total;
	}
}
// === end ===

// === case: type_shadowing_regex_in_loop_string_declared_in_a_sibling_class ===
// skip-reason: cannot hoist the regex method out of the loop: this shape is not supported
class InputJitInefficiencyTypeShadowingRegexInLoopStringDeclaredInASiblingClassSliceViolation {
	static class Holder {
		int count(String text, int n) {
			var total = 0;
			for (var i = 0; i < n; ++i)
				total += text.matches("a+") ? 1 : 0; // violation: Hoist a 'Pattern.compile(...)' outside the loop instead of calling '.matches(...)' (it compiles the regex on every call).
			return total;
		}
	}

	static class Other {
		static class String {
		}
	}
}
// === end ===

// === case: type_shadowing_reusable_factory_beside_a_type_not_named_date_time_formatter ===
// skip-reason: cannot hoist the reusable object creation: this shape is not supported
// imports: java.time.format.DateTimeFormatter
class InputJitInefficiencyTypeShadowingReusableFactoryBesideATypeNotNamedDateTimeFormatterSliceViolation {
	static class Format {
	}

	Object m() {
		return DateTimeFormatter.ofPattern("yyyy-MM-dd"); // violation: Hoist 'DateTimeFormatter.ofPattern(...)' to a static final field (it creates a reusable object on every call).
	}
}
// === end ===

// === case: type_shadowing_reusable_factory_beside_a_type_not_named_pattern ===
// skip-reason: cannot hoist the reusable object creation: this shape is not supported
// imports: java.util.regex.Pattern
class InputJitInefficiencyTypeShadowingReusableFactoryBesideATypeNotNamedPatternSliceViolation {
	static class Regex {
	}

	Object m() {
		return Pattern.compile("a+"); // violation: Hoist 'Pattern.compile(...)' to a static final field (it creates a reusable object on every call).
	}
}
// === end ===

// === case: type_shadowing_reusable_factory_in_a_class_with_an_unreadable_supertype ===
// skip-reason: cannot hoist the reusable object creation: this shape is not supported
// imports: com.nonexistent.Base
// imports: java.util.regex.Pattern
class InputJitInefficiencyTypeShadowingReusableFactoryInAClassWithAnUnreadableSupertypeSliceViolation extends Base {
	Object m() {
		return Pattern.compile("a+"); // violation: Hoist 'Pattern.compile(...)' to a static final field (it creates a reusable object on every call).
	}
}
// === end ===

// === case: type_shadowing_reusable_factory_local_pattern_class_declared_after_the_call ===
// skip-reason: cannot hoist the reusable object creation: this shape is not supported
// imports: java.util.regex.Pattern
class InputJitInefficiencyTypeShadowingReusableFactoryLocalPatternClassDeclaredAfterTheCallSliceViolation {
	Object m() {
		final var compiled = Pattern.compile("a+"); // violation: Hoist 'Pattern.compile(...)' to a static final field (it creates a reusable object on every call).
		class Pattern {
		}

		return compiled;
	}
}
// === end ===

// === case: type_shadowing_reusable_factory_not_reported_classpath_supertype_declares_the_member ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathJdkNamedMembers
class InputJitInefficiencyTypeShadowingReusableFactoryNotReportedClasspathSupertypeDeclaresTheMemberSliceViolation extends ClasspathJdkNamedMembers.PatternHolder {
	Object m() {
		return Pattern.compile("a+");
	}
}
// === end ===

// === case: type_shadowing_reusable_factory_not_reported_local_pattern_class ===
class InputJitInefficiencyTypeShadowingReusableFactoryNotReportedLocalPatternClassSliceViolation {
	Object m() {
		class Pattern {
			static Object compile(CharSequence regex) {
				return regex;
			}
		}

		return Pattern.compile("a+");
	}
}
// === end ===

// === case: type_shadowing_reusable_factory_not_reported_nested_date_time_formatter_class ===
class InputJitInefficiencyTypeShadowingReusableFactoryNotReportedNestedDateTimeFormatterClassSliceViolation {
	static class DateTimeFormatter {
		static Object ofPattern(CharSequence pattern) {
			return pattern;
		}
	}

	Object m() {
		return DateTimeFormatter.ofPattern("yyyy-MM-dd");
	}
}
// === end ===

// === case: type_shadowing_reusable_factory_not_reported_nested_pattern_class ===
class InputJitInefficiencyTypeShadowingReusableFactoryNotReportedNestedPatternClassSliceViolation {
	static class Pattern {
		static Object compile(CharSequence regex) {
			return regex;
		}
	}

	Object m() {
		return Pattern.compile("a+");
	}
}
// === end ===

// === case: type_shadowing_reusable_factory_not_reported_parameterized_inner_supertype_declares_pattern ===
class InputJitInefficiencyTypeShadowingReusableFactoryNotReportedParameterizedInnerSupertypeDeclaresPatternSliceViolation {
	static class Outer<T> {
		class Inner {
			static class Pattern {
				static Object compile(CharSequence regex) {
					return regex;
				}
			}
		}
	}

	static class Sub extends Outer<Object>.Inner {
		Sub(Outer<Object> outer) {
			outer.super();
		}

		Object m() {
			return Pattern.compile("a+");
		}
	}
}
// === end ===

// === case: type_shadowing_reusable_factory_parameterized_inner_supertype_beside_a_type_not_named_pattern ===
// skip-reason: cannot hoist the reusable object creation: this shape is not supported
// imports: java.util.regex.Pattern
class InputJitInefficiencyTypeShadowingReusableFactoryParameterizedInnerSupertypeBesideATypeNotNamedPatternSliceViolation {
	static class Outer<T> {
		class Inner {
			static class Regex {
			}
		}
	}

	static class Sub extends Outer<Object>.Inner {
		Sub(Outer<Object> outer) {
			outer.super();
		}

		Object m() {
			return Pattern.compile("a+"); // violation: Hoist 'Pattern.compile(...)' to a static final field (it creates a reusable object on every call).
		}
	}
}
// === end ===

// === case: type_shadowing_reusable_factory_pattern_declared_in_a_sibling_class ===
// skip-reason: cannot hoist the reusable object creation: this shape is not supported
// imports: java.util.regex.Pattern
class InputJitInefficiencyTypeShadowingReusableFactoryPatternDeclaredInASiblingClassSliceViolation {
	static class Holder {
		Object m() {
			return Pattern.compile("a+"); // violation: Hoist 'Pattern.compile(...)' to a static final field (it creates a reusable object on every call).
		}
	}

	static class Other {
		static class Pattern {
		}
	}
}
// === end ===

// === case: type_shadowing_reusable_object_beside_a_type_not_named_simple_date_format ===
// skip-reason: cannot hoist the reusable object creation: this shape is not supported
// imports: java.text.SimpleDateFormat
// imports: java.util.Date
class InputJitInefficiencyTypeShadowingReusableObjectBesideATypeNotNamedSimpleDateFormatSliceViolation {
	static class Format {
	}

	void m(Date d) {
		final var fmt = new SimpleDateFormat("yyyy-MM-dd"); // violation: Hoist 'new SimpleDateFormat(...)' to a static final field (it creates a reusable object on every call).
		System.out.println(fmt.format(d));
	}
}
// === end ===

// === case: type_shadowing_reusable_object_in_a_class_with_an_unreadable_supertype ===
// skip-reason: cannot hoist the reusable object creation: this shape is not supported
// imports: com.nonexistent.Base
// imports: java.text.SimpleDateFormat
// imports: java.util.Date
class InputJitInefficiencyTypeShadowingReusableObjectInAClassWithAnUnreadableSupertypeSliceViolation extends Base {
	void m(Date d) {
		final var fmt = new SimpleDateFormat("yyyy-MM-dd"); // violation: Hoist 'new SimpleDateFormat(...)' to a static final field (it creates a reusable object on every call).
		System.out.println(fmt.format(d));
	}
}
// === end ===

// === case: type_shadowing_reusable_object_not_reported_nested_simple_date_format_class ===
class InputJitInefficiencyTypeShadowingReusableObjectNotReportedNestedSimpleDateFormatClassSliceViolation {
	static class SimpleDateFormat {
		SimpleDateFormat(CharSequence pattern) {
		}
	}

	void m() {
		final var fmt = new SimpleDateFormat("yyyy-MM-dd");
		System.out.println(fmt);
	}
}
// === end ===

// === case: type_shadowing_string_buffer_in_a_class_with_an_unreadable_supertype ===
// imports: com.nonexistent.Base
class InputJitInefficiencyTypeShadowingStringBufferInAClassWithAnUnreadableSupertypeSliceViolation extends Base {
	void m() {
		final var sb = new StringBuffer(); // violation: Use 'StringBuilder' instead of 'StringBuffer' for non-shared local builders.
		sb.append("x");
		System.out.println(sb);
	}
}
// === end ===

// === case: type_shadowing_string_buffer_not_reported_nested_string_buffer_class ===
class InputJitInefficiencyTypeShadowingStringBufferNotReportedNestedStringBufferClassSliceViolation {
	static class StringBuffer {
	}

	void m() {
		final var buffer = new StringBuffer();
		System.out.println(buffer);
	}
}
// === end ===

// === case: type_shadowing_string_buffer_not_reported_qualified_beside_a_nested_string_buffer_class ===
class InputJitInefficiencyTypeShadowingStringBufferNotReportedQualifiedBesideANestedStringBufferClassSliceViolation {
	static class StringBuffer {
	}

	void m() {
		final var buffer = new java.lang.StringBuffer();
		System.out.println(buffer);
	}
}
// === end ===

// === case: type_shadowing_string_concat_in_loop_array_element_parameter_read_in_a_block_declaring_string ===
// skip-reason: cannot rewrite the string concatenation in a loop: it may never run, but the rewrite reads the target up front, which can throw or turn null into "null"
class InputJitInefficiencyTypeShadowingStringConcatInLoopArrayElementParameterReadInABlockDeclaringStringSliceViolation {
	void m(String[] parts, int n) {
		if (n > 0) {
			class String {
			}

			for (var i = 0; i < n; ++i)
				parts[0] = parts[0] + "x"; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		}
	}
}
// === end ===

// === case: type_shadowing_string_concat_in_loop_assign_local_read_in_a_block_declaring_string ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
class InputJitInefficiencyTypeShadowingStringConcatInLoopAssignLocalReadInABlockDeclaringStringSliceViolation {
	void m(int n) {
		String text = "";
		if (n > 0) {
			class String {
			}

			for (var i = 0; i < n; ++i)
				text = text + "x"; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		}
		System.out.println(text);
	}
}
// === end ===

// === case: type_shadowing_string_concat_in_loop_in_a_class_with_an_unreadable_supertype ===
// imports: com.nonexistent.Base
class InputJitInefficiencyTypeShadowingStringConcatInLoopInAClassWithAnUnreadableSupertypeSliceViolation extends Base {
	void m(boolean cond) {
		String s = "";
		while (cond)
			s += getNext(); // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		System.out.println(s);
	}

	private String getNext() {
		return "x";
	}
}
// === end ===

// === case: type_shadowing_string_concat_in_loop_plus_assign_local_read_in_a_block_declaring_string ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
class InputJitInefficiencyTypeShadowingStringConcatInLoopPlusAssignLocalReadInABlockDeclaringStringSliceViolation {
	void m(int n) {
		String text = "";
		if (n > 0) {
			class String {
			}

			for (var i = 0; i < n; ++i)
				text += "x"; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		}
		System.out.println(text);
	}
}
// === end ===

// === case: type_shadowing_two_names_in_one_body_string_builder_first ===
class InputJitInefficiencyTypeShadowingTwoNamesInOneBodyStringBuilderFirstSliceViolation {
	static class Base {
		static class String {
		}
	}

	static class Sub extends Base {
		Object m(int x) {
			final var out = new StringBuilder();
			out.append("a" + x); // violation: Use chained '.append(...)' calls instead of string concatenation inside '.append(...)'.
			return "" + x;
		}
	}
}
// === end ===

// === case: type_shadowing_two_names_in_one_body_string_first ===
class InputJitInefficiencyTypeShadowingTwoNamesInOneBodyStringFirstSliceViolation {
	static class Base {
		static class String {
		}
	}

	static class Sub extends Base {
		Object m(int x) {
			final var label = "" + x;
			final var out = new StringBuilder();
			out.append("a" + x); // violation: Use chained '.append(...)' calls instead of string concatenation inside '.append(...)'.
			return label + out;
		}
	}
}
// === end ===