package com.etk2000.checkstyle.inputs.preferspecificapi;

// === case: strip_is_blank_array_element_receiver ===
class InputSpecificApiStripIsBlankArrayElementReceiverSliceViolation {
	boolean m(String[] names) {
		return names[0].strip().isEmpty(); // violation [javaRelease>=11][minSdk>=33]: Use '.isBlank()' instead of '.strip().isEmpty()'.
	}
}
// === end ===

// === case: strip_is_blank_bare_call_beside_a_classpath_overload_of_another_arity ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathDocSource
class InputSpecificApiStripIsBlankBareCallBesideAClasspathOverloadOfAnotherAritySliceViolation extends ClasspathDocSource {
	boolean m() {
		return text("a", "b").strip().isEmpty(); // violation [javaRelease>=11][minSdk>=33]: Use '.isBlank()' instead of '.strip().isEmpty()'.
	}

	String text(String first, String second) {
		return first + second;
	}
}
// === end ===

// === case: strip_is_blank_bare_call_inherited_from_a_classpath_supertype_returning_a_type_variable ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathValueSource
class InputSpecificApiStripIsBlankBareCallInheritedFromAClasspathSupertypeReturningATypeVariableSliceViolation extends ClasspathValueSource<String> {
	boolean m() {
		return value().strip().isEmpty(); // violation [javaRelease>=11][minSdk>=33]: Use '.isBlank()' instead of '.strip().isEmpty()'.
	}
}
// === end ===

// === case: strip_is_blank_bare_call_inherited_from_a_classpath_supertype_returning_string ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathDocSource
class InputSpecificApiStripIsBlankBareCallInheritedFromAClasspathSupertypeReturningStringSliceViolation extends ClasspathDocSource {
	boolean m() {
		return label().strip().isEmpty(); // violation [javaRelease>=11][minSdk>=33]: Use '.isBlank()' instead of '.strip().isEmpty()'.
	}
}
// === end ===

// === case: strip_is_blank_bare_call_inherited_from_a_jdk_supertype_returning_its_string_type_argument ===
// imports: java.util.ArrayList
class InputSpecificApiStripIsBlankBareCallInheritedFromAJdkSupertypeReturningItsStringTypeArgumentSliceViolation extends ArrayList<String> {
	boolean m() {
		return get(0).strip().isEmpty(); // violation [javaRelease>=11][minSdk>=33]: Use '.isBlank()' instead of '.strip().isEmpty()'.
	}
}
// === end ===

// === case: strip_is_blank_bare_call_inherited_from_a_jdk_supertype_returning_string ===
class InputSpecificApiStripIsBlankBareCallInheritedFromAJdkSupertypeReturningStringSliceViolation extends Thread {
	boolean m() {
		return getName().strip().isEmpty(); // violation [javaRelease>=11][minSdk>=33]: Use '.isBlank()' instead of '.strip().isEmpty()'.
	}
}
// === end ===

// === case: strip_is_blank_bare_call_on_a_classpath_override_narrowed_to_string ===
class InputSpecificApiStripIsBlankBareCallOnAClasspathOverrideNarrowedToStringSliceViolation {
	abstract static class Narrowed implements CharSequence {
		boolean m() {
			return subSequence(0, 1).strip().isEmpty(); // violation [javaRelease>=11][minSdk>=33]: Use '.isBlank()' instead of '.strip().isEmpty()'.
		}

		@Override
		public String subSequence(int start, int end) {
			return "";
		}
	}
}
// === end ===

// === case: strip_is_blank_cast_receiver ===
class InputSpecificApiStripIsBlankCastReceiverSliceViolation {
	boolean m(Object value) {
		return ((String) value).strip().isEmpty(); // violation [javaRelease>=11][minSdk>=33]: Use '.isBlank()' instead of '.strip().isEmpty()'.
	}
}
// === end ===

// === case: strip_is_blank_concatenation_receiver ===
// skip-reason: cannot rewrite: unrecognized API pattern
class InputSpecificApiStripIsBlankConcatenationReceiverSliceViolation {
	boolean m(String a, String b) {
		return (a + b).strip().length() == 0; // violation [javaRelease>=11][minSdk>=33]: Use '.isBlank()' instead of '.strip().length() == 0'.
	}
}
// === end ===

// === case: strip_is_blank_field_read_through_a_same_file_variable ===
class InputSpecificApiStripIsBlankFieldReadThroughASameFileVariableSliceViolation {
	static class Holder {
		String name;
	}

	boolean m(Holder holder) {
		return holder.name.strip().isEmpty(); // violation [javaRelease>=11][minSdk>=33]: Use '.isBlank()' instead of '.strip().isEmpty()'.
	}
}
// === end ===

// === case: strip_is_blank_inherited_same_file_call_returning_string ===
class InputSpecificApiStripIsBlankInheritedSameFileCallReturningStringSliceViolation {
	static class Base {
		String source() {
			return "";
		}
	}

	static class Derived extends Base {
		boolean m() {
			return source().strip().isEmpty(); // violation [javaRelease>=11][minSdk>=33]: Use '.isBlank()' instead of '.strip().isEmpty()'.
		}
	}
}
// === end ===

// === case: strip_is_blank_method_receiver ===
class InputSpecificApiStripIsBlankMethodReceiverSliceViolation {
	String getText() {
		return "";
	}

	void stripIsBlankMethodReceiver() {
		if (getText().strip().isEmpty()) // violation [javaRelease>=11][minSdk>=33]: Use '.isBlank()' instead of '.strip().isEmpty()'.
			return;
	}
}
// === end ===

// === case: strip_is_blank_new_string_receiver ===
class InputSpecificApiStripIsBlankNewStringReceiverSliceViolation {
	boolean m(char[] chars) {
		return new String(chars).strip().isEmpty(); // violation [javaRelease>=11][minSdk>=33]: Use '.isBlank()' instead of '.strip().isEmpty()'.
	}
}
// === end ===

// === case: strip_is_blank_outer_field_read_in_a_classpath_subclass_of_another_field ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathDocField
class InputSpecificApiStripIsBlankOuterFieldReadInAClasspathSubclassOfAnotherFieldSliceViolation {
	class Inner extends ClasspathDocField {
		boolean blank() {
			return label.strip().isEmpty(); // violation [javaRelease>=11][minSdk>=33]: Use '.isBlank()' instead of '.strip().isEmpty()'.
		}
	}

	String label = "";
}
// === end ===

// === case: strip_is_blank_pattern_variable_receiver ===
class InputSpecificApiStripIsBlankPatternVariableReceiverSliceViolation {
	boolean m(Object value) {
		return value instanceof String text && text.strip().isEmpty(); // violation [javaRelease>=11][minSdk>=33]: Use '.isBlank()' instead of '.strip().isEmpty()'.
	}
}
// === end ===

// === case: strip_is_blank_qualified_string_parameter ===
class InputSpecificApiStripIsBlankQualifiedStringParameterSliceViolation {
	boolean m(java.lang.String s) {
		return s.strip().isEmpty(); // violation [javaRelease>=11][minSdk>=33]: Use '.isBlank()' instead of '.strip().isEmpty()'.
	}
}
// === end ===

// === case: strip_is_blank_record_component_accessor_returning_string ===
class InputSpecificApiStripIsBlankRecordComponentAccessorReturningStringSliceViolation {
	record Named(String name) {
		boolean m() {
			return name().strip().isEmpty(); // violation [javaRelease>=11][minSdk>=33]: Use '.isBlank()' instead of '.strip().isEmpty()'.
		}
	}
}
// === end ===

// === case: strip_is_blank_same_file_call_beside_an_overload_of_another_arity ===
class InputSpecificApiStripIsBlankSameFileCallBesideAnOverloadOfAnotherAritySliceViolation {
	static class Text {
		boolean isEmpty() {
			return true;
		}

		Text strip() {
			return this;
		}
	}

	boolean m() {
		return source().strip().isEmpty(); // violation [javaRelease>=11][minSdk>=33]: Use '.isBlank()' instead of '.strip().isEmpty()'.
	}

	String source() {
		return "";
	}

	Text source(int index) {
		return new Text();
	}
}
// === end ===

// === case: strip_is_blank_same_file_call_on_a_covariant_no_argument_override_beside_a_classpath_supertype_returning_string ===
class InputSpecificApiStripIsBlankSameFileCallOnACovariantNoArgumentOverrideBesideAClasspathSupertypeReturningStringSliceViolation {
	static class Base {
		CharSequence source() {
			return "";
		}
	}

	static class Derived extends Base implements Runnable {
		boolean m() {
			return source().strip().isEmpty(); // violation [javaRelease>=11][minSdk>=33]: Use '.isBlank()' instead of '.strip().isEmpty()'.
		}

		@Override
		public void run() {
		}

		@Override
		String source() {
			return "";
		}
	}
}
// === end ===

// === case: strip_is_blank_same_file_call_on_a_covariant_override_beside_a_classpath_interface_returning_string ===
class InputSpecificApiStripIsBlankSameFileCallOnACovariantOverrideBesideAClasspathInterfaceReturningStringSliceViolation {
	static class Base {
		CharSequence source(String key) {
			return key;
		}
	}

	static class Derived extends Base implements Runnable {
		boolean m() {
			return source("k").strip().isEmpty(); // violation [javaRelease>=11][minSdk>=33]: Use '.isBlank()' instead of '.strip().isEmpty()'.
		}

		@Override
		public void run() {
		}

		@Override
		String source(String key) {
			return key;
		}
	}
}
// === end ===

// === case: strip_is_blank_same_file_call_on_a_covariant_override_in_an_anonymous_same_file_subclass_returning_string ===
class InputSpecificApiStripIsBlankSameFileCallOnACovariantOverrideInAnAnonymousSameFileSubclassReturningStringSliceViolation {
	static class Base {
		CharSequence source(String key) {
			return key;
		}
	}

	Base derived() {
		return new Base() {
			boolean m() {
				return source("k").strip().isEmpty(); // violation [javaRelease>=11][minSdk>=33]: Use '.isBlank()' instead of '.strip().isEmpty()'.
			}

			@Override
			String source(String key) {
				return key;
			}
		};
	}
}
// === end ===

// === case: strip_is_blank_same_file_call_on_a_covariant_override_of_a_primitive_beside_a_classpath_supertype_returning_string ===
class InputSpecificApiStripIsBlankSameFileCallOnACovariantOverrideOfAPrimitiveBesideAClasspathSupertypeReturningStringSliceViolation {
	static class Base {
		CharSequence source(int key) {
			return "";
		}
	}

	static class Derived extends Base implements Runnable {
		boolean m() {
			return source(1).strip().isEmpty(); // violation [javaRelease>=11][minSdk>=33]: Use '.isBlank()' instead of '.strip().isEmpty()'.
		}

		@Override
		public void run() {
		}

		@Override
		String source(int key) {
			return "";
		}
	}
}
// === end ===

// === case: strip_is_blank_same_file_call_on_a_covariant_override_of_a_same_file_parameter_type_returning_string ===
class InputSpecificApiStripIsBlankSameFileCallOnACovariantOverrideOfASameFileParameterTypeReturningStringSliceViolation {
	static class Base {
		CharSequence source(Key key) {
			return "";
		}
	}

	static class Derived extends Base {
		@Override
		String source(Key key) {
			return "";
		}
	}

	static class Key {
	}

	static class Leaf extends Derived {
		boolean m(Key key) {
			return source(key).strip().isEmpty(); // violation [javaRelease>=11][minSdk>=33]: Use '.isBlank()' instead of '.strip().isEmpty()'.
		}
	}
}
// === end ===

// === case: strip_is_blank_same_file_call_on_a_covariant_override_of_an_enclosing_type_variable_returning_string ===
class InputSpecificApiStripIsBlankSameFileCallOnACovariantOverrideOfAnEnclosingTypeVariableReturningStringSliceViolation<T> {
	class Base {
		CharSequence source(T key) {
			return "";
		}
	}

	class Derived extends Base {
		@Override
		String source(T key) {
			return "";
		}
	}

	class Leaf extends Derived {
		boolean m(T key) {
			return source(key).strip().isEmpty(); // violation [javaRelease>=11][minSdk>=33]: Use '.isBlank()' instead of '.strip().isEmpty()'.
		}
	}
}
// === end ===

// === case: strip_is_blank_same_file_call_on_a_covariant_override_returning_string ===
class InputSpecificApiStripIsBlankSameFileCallOnACovariantOverrideReturningStringSliceViolation {
	static class Base {
		CharSequence source(String key) {
			return key;
		}
	}

	static class Derived extends Base {
		@Override
		String source(String key) {
			return key;
		}
	}

	static class Leaf extends Derived {
		boolean m() {
			return source("k").strip().isEmpty(); // violation [javaRelease>=11][minSdk>=33]: Use '.isBlank()' instead of '.strip().isEmpty()'.
		}
	}
}
// === end ===

// === case: strip_is_blank_same_file_call_on_an_override_of_a_class_type_variable_returning_string ===
class InputSpecificApiStripIsBlankSameFileCallOnAnOverrideOfAClassTypeVariableReturningStringSliceViolation {
	static class Base<T> {
		CharSequence source(T key) {
			return "";
		}
	}

	static class Derived<T> extends Base<T> {
		boolean m(T key) {
			return source(key).strip().isEmpty(); // violation [javaRelease>=11][minSdk>=33]: Use '.isBlank()' instead of '.strip().isEmpty()'.
		}

		@Override
		String source(T key) {
			return "";
		}
	}
}
// === end ===

// === case: strip_is_blank_same_file_call_returning_string ===
class InputSpecificApiStripIsBlankSameFileCallReturningStringSliceViolation {
	boolean m() {
		return source().strip().isEmpty(); // violation [javaRelease>=11][minSdk>=33]: Use '.isBlank()' instead of '.strip().isEmpty()'.
	}

	String source() {
		return "";
	}
}
// === end ===

// === case: strip_is_blank_same_file_overloads_all_returning_string ===
class InputSpecificApiStripIsBlankSameFileOverloadsAllReturningStringSliceViolation {
	boolean m() {
		return text(1).strip().isEmpty(); // violation [javaRelease>=11][minSdk>=33]: Use '.isBlank()' instead of '.strip().isEmpty()'.
	}

	String text(int index) {
		return "";
	}

	String text(String value) {
		return value;
	}
}
// === end ===

// === case: strip_is_blank_same_file_receiver_parameter_call_returning_string ===
class InputSpecificApiStripIsBlankSameFileReceiverParameterCallReturningStringSliceViolation {
	static class Row {
		boolean m() {
			return source().strip().isEmpty(); // violation [javaRelease>=11][minSdk>=33]: Use '.isBlank()' instead of '.strip().isEmpty()'.
		}

		String source(Row this) {
			return "";
		}
	}
}
// === end ===

// === case: strip_is_blank_same_file_varargs_call_returning_string ===
class InputSpecificApiStripIsBlankSameFileVarargsCallReturningStringSliceViolation {
	String join(String... parts) {
		return String.join("", parts);
	}

	void m() {
		System.out.println(join().strip().isEmpty()); // violation [javaRelease>=11][minSdk>=33]: Use '.isBlank()' instead of '.strip().isEmpty()'.
		System.out.println(join("a").strip().isEmpty()); // violation [javaRelease>=11][minSdk>=33]: Use '.isBlank()' instead of '.strip().isEmpty()'.
		System.out.println(join("a", "b").strip().isEmpty()); // violation [javaRelease>=11][minSdk>=33]: Use '.isBlank()' instead of '.strip().isEmpty()'.
	}
}
// === end ===

// === case: strip_is_blank_static_factory_chain_receiver ===
class InputSpecificApiStripIsBlankStaticFactoryChainReceiverSliceViolation {
	boolean m(int value) {
		return String.valueOf(value).strip().isEmpty(); // violation [javaRelease>=11][minSdk>=33]: Use '.isBlank()' instead of '.strip().isEmpty()'.
	}
}
// === end ===

// === case: strip_is_blank_string_literal_receiver ===
class InputSpecificApiStripIsBlankStringLiteralReceiverSliceViolation {
	boolean m() {
		return "  ".strip().isEmpty(); // violation [javaRelease>=11][minSdk>=33]: Use '.isBlank()' instead of '.strip().isEmpty()'.
	}
}
// === end ===

// === case: strip_is_blank_super_call_on_a_classpath_supertype ===
class InputSpecificApiStripIsBlankSuperCallOnAClasspathSupertypeSliceViolation extends Thread {
	boolean m() {
		return super.getName().strip().isEmpty(); // violation [javaRelease>=11][minSdk>=33]: Use '.isBlank()' instead of '.strip().isEmpty()'.
	}
}
// === end ===

// === case: strip_is_blank_super_call_on_a_covariant_override_returning_string ===
class InputSpecificApiStripIsBlankSuperCallOnACovariantOverrideReturningStringSliceViolation {
	static class Base {
		CharSequence source(String key) {
			return key;
		}
	}

	static class Derived extends Base {
		@Override
		String source(String key) {
			return key;
		}
	}

	static class Leaf extends Derived {
		boolean m() {
			return super.source("k").strip().isEmpty(); // violation [javaRelease>=11][minSdk>=33]: Use '.isBlank()' instead of '.strip().isEmpty()'.
		}
	}
}
// === end ===

// === case: strip_is_blank_super_call_returning_string ===
class InputSpecificApiStripIsBlankSuperCallReturningStringSliceViolation {
	static class Base {
		String source() {
			return "";
		}
	}

	static class Derived extends Base {
		boolean m() {
			return super.source().strip().isEmpty(); // violation [javaRelease>=11][minSdk>=33]: Use '.isBlank()' instead of '.strip().isEmpty()'.
		}
	}
}
// === end ===

// === case: strip_is_blank_super_call_without_a_same_file_declaration ===
class InputSpecificApiStripIsBlankSuperCallWithoutASameFileDeclarationSliceViolation {
	boolean m() {
		return super.toString().strip().isEmpty(); // violation [javaRelease>=11][minSdk>=33]: Use '.isBlank()' instead of '.strip().isEmpty()'.
	}
}
// === end ===

// === case: strip_is_blank_this_qualified_same_file_call_returning_string ===
class InputSpecificApiStripIsBlankThisQualifiedSameFileCallReturningStringSliceViolation {
	boolean m(String source) {
		return this.source().strip().isEmpty(); // violation [javaRelease>=11][minSdk>=33]: Use '.isBlank()' instead of '.strip().isEmpty()'.
	}

	String source() {
		return "";
	}
}
// === end ===

// === case: strip_is_blank_this_qualified_string_field ===
class InputSpecificApiStripIsBlankThisQualifiedStringFieldSliceViolation {
	String name = "";

	boolean m(String name) {
		return this.name.strip().isEmpty(); // violation [javaRelease>=11][minSdk>=33]: Use '.isBlank()' instead of '.strip().isEmpty()'.
	}
}
// === end ===

// === case: strip_is_blank_var_for_each_variable ===
// imports: java.util.List
class InputSpecificApiStripIsBlankVarForEachVariableSliceViolation {
	void stripIsEmptyOnAVarForEachVariable(List<String> names) {
		for (var name : names)
			System.out.println(name.strip().isEmpty()); // violation [javaRelease>=11][minSdk>=33]: Use '.isBlank()' instead of '.strip().isEmpty()'.
	}
}
// === end ===

// === case: strip_is_blank_var_local_receiver ===
class InputSpecificApiStripIsBlankVarLocalReceiverSliceViolation {
	boolean m() {
		final var text = source();
		return text.strip().isEmpty(); // violation [javaRelease>=11][minSdk>=33]: Use '.isBlank()' instead of '.strip().isEmpty()'.
	}

	String source() {
		return "";
	}
}
// === end ===

// === case: strip_is_blank_var_local_with_a_literal_initializer ===
class InputSpecificApiStripIsBlankVarLocalWithALiteralInitializerSliceViolation {
	boolean m() {
		final var text = "  ";
		return text.strip().isEmpty(); // violation [javaRelease>=11][minSdk>=33]: Use '.isBlank()' instead of '.strip().isEmpty()'.
	}
}
// === end ===

// === case: strip_is_blank_var_local_with_a_proven_call_initializer ===
class InputSpecificApiStripIsBlankVarLocalWithAProvenCallInitializerSliceViolation {
	boolean m(int value) {
		final var text = String.valueOf(value);
		return text.strip().isEmpty(); // violation [javaRelease>=11][minSdk>=33]: Use '.isBlank()' instead of '.strip().isEmpty()'.
	}
}
// === end ===

// === case: strip_is_empty ===
class InputSpecificApiStripIsBlankStripIsEmptySliceViolation {
	void stripIsEmpty(String s) {
		if (s.strip().isEmpty()) // violation [javaRelease>=11][minSdk>=33]: Use '.isBlank()' instead of '.strip().isEmpty()'.
			System.out.println("blank");
	}
}
// === end ===

// === case: strip_is_empty_already_negated ===
class InputSpecificApiStripIsEmptyAlreadyNegatedSliceViolation {
	boolean m(String s) {
		return !s.strip().isEmpty(); // violation [javaRelease>=11][minSdk>=33]: Use '.isBlank()' instead of '.strip().isEmpty()'.
	}
}
// === end ===

// === case: strip_is_empty_pattern_in_string_not_anchored ===
class InputSpecificApiStripIsBlankStripIsEmptyPatternInStringNotAnchoredSliceViolation {
	void m(String s) {
		if (".strip().isEmpty()".isEmpty() || s.strip().isEmpty()) // violation [javaRelease>=11][minSdk>=33]: Use '.isBlank()' instead of '.strip().isEmpty()'.
			System.out.println("x");
	}
}
// === end ===

// === case: strip_length_equals_zero ===
class InputSpecificApiStripIsBlankStripLengthEqualsZeroSliceViolation {
	void stripLengthEqualsZero(String s) {
		if (s.strip().length() == 0) // violation [javaRelease>=11][minSdk>=33]: Use '.isBlank()' instead of '.strip().length() == 0'.
			System.out.println("blank");
	}
}
// === end ===

// === case: strip_length_greater_equal_one ===
class InputSpecificApiStripIsBlankStripLengthGreaterEqualOneSliceViolation {
	void stripLengthGreaterEqualOne(String s) {
		if (s.strip().length() >= 1) // violation [javaRelease>=11][minSdk>=33]: Use '!.isBlank()' instead of '.strip().length() >= 1'.
			System.out.println("not blank");
	}
}
// === end ===

// === case: strip_length_greater_than_zero ===
class InputSpecificApiStripIsBlankStripLengthGreaterThanZeroSliceViolation {
	void stripLengthGreaterThanZero(String s) {
		if (s.strip().length() > 0) // violation [javaRelease>=11][minSdk>=33]: Use '!.isBlank()' instead of '.strip().length() > 0'.
			System.out.println("not blank");
	}
}
// === end ===

// === case: strip_length_greater_than_zero_method_receiver ===
class InputSpecificApiStripLengthGreaterThanZeroMethodReceiverSliceViolation {
	String getText() {
		return "";
	}

	void stripLengthGreaterThanZeroMethodReceiver() {
		if (getText().strip().length() > 0) // violation [javaRelease>=11][minSdk>=33]: Use '!.isBlank()' instead of '.strip().length() > 0'.
			return;
	}
}
// === end ===

// === case: strip_length_greater_than_zero_on_a_field_read_through_a_same_file_variable ===
class InputSpecificApiStripLengthGreaterThanZeroOnAFieldReadThroughASameFileVariableSliceViolation {
	static class Holder {
		String name;
	}

	boolean m(Holder holder) {
		return holder.name.strip().length() > 0; // violation [javaRelease>=11][minSdk>=33]: Use '!.isBlank()' instead of '.strip().length() > 0'.
	}
}
// === end ===

// === case: strip_length_in_compound_reversed_condition ===
class InputSpecificApiStripIsBlankStripLengthInCompoundReversedConditionSliceViolation {
	void m(String s, int x) {
		if (0 != x && 0 != s.strip().length()) // violation [javaRelease>=11][minSdk>=33]: Use '!.isBlank()' instead of '0 != .strip().length()'.
			System.out.println("not blank");
	}
}
// === end ===

// === case: strip_length_less_equal_zero ===
class InputSpecificApiStripIsBlankStripLengthLessEqualZeroSliceViolation {
	void stripLengthLessEqualZero(String s) {
		if (s.strip().length() <= 0) // violation [javaRelease>=11][minSdk>=33]: Use '.isBlank()' instead of '.strip().length() <= 0'.
			System.out.println("blank");
	}
}
// === end ===

// === case: strip_length_less_than_one ===
class InputSpecificApiStripIsBlankStripLengthLessThanOneSliceViolation {
	void stripLengthLessThanOne(String s) {
		if (s.strip().length() < 1) // violation [javaRelease>=11][minSdk>=33]: Use '.isBlank()' instead of '.strip().length() < 1'.
			System.out.println("blank");
	}
}
// === end ===

// === case: strip_length_multiple_occurrences_first_rejected ===
class InputSpecificApiStripLengthMultipleOccurrencesFirstRejectedSliceViolation {
	void stripLengthMultipleOccurrencesFirstRejected(String a, String b) {
		if (a.strip().length() == 0xF || b.strip().length() == 0) // violation [javaRelease>=11][minSdk>=33]: Use '.isBlank()' instead of '.strip().length() == 0'.
			return;
	}
}
// === end ===

// === case: strip_length_not_equals_zero ===
class InputSpecificApiStripIsBlankStripLengthNotEqualsZeroSliceViolation {
	void stripLengthNotEqualsZero(String s) {
		if (s.strip().length() != 0) // violation [javaRelease>=11][minSdk>=33]: Use '!.isBlank()' instead of '.strip().length() != 0'.
			System.out.println("not blank");
	}
}
// === end ===

// === case: strip_length_reversed_first_rejected_second_accepted ===
class InputSpecificApiStripLengthReversedFirstRejectedSecondAcceptedSliceViolation {
	void stripLengthReversedFirstRejectedSecondAccepted(String s, int idx10) {
		if (idx10 == 0 && 0 == s.strip().length()) // violation [javaRelease>=11][minSdk>=33]: Use '.isBlank()' instead of '0 == .strip().length()'.
			return;
	}
}
// === end ===

// === case: strip_length_reversed_method_receiver ===
class InputSpecificApiStripLengthReversedMethodReceiverSliceViolation {
	String getText() {
		return "";
	}

	void stripLengthReversedMethodReceiver() {
		if (0 == getText().strip().length()) // violation [javaRelease>=11][minSdk>=33]: Use '.isBlank()' instead of '0 == .strip().length()'.
			return;
	}
}
// === end ===

// === case: strip_then_trim_length_equals_zero ===
class InputSpecificApiTrimLengthStripThenTrimLengthEqualsZeroSliceViolation {
	boolean m(String s) {
		return s.strip().trim().length() == 0; // violation: Use '.isEmpty()' instead of '.length() == 0'.
	}
}
// === end ===