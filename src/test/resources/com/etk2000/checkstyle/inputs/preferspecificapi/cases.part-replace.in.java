package com.etk2000.checkstyle.inputs.preferspecificapi;

// === case: replace_all_bare_call_beside_a_classpath_overload_of_another_arity ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathDocSource
class InputSpecificApiReplaceAllBareCallBesideAClasspathOverloadOfAnotherAritySliceViolation extends ClasspathDocSource {
	String m() {
		return text("a", "b").replaceAll("x", "y"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
	}

	String text(String first, String second) {
		return first + second;
	}
}
// === end ===

// === case: replace_all_bare_call_inherited_from_a_classpath_supertype_returning_a_type_variable ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathValueSource
class InputSpecificApiReplaceAllBareCallInheritedFromAClasspathSupertypeReturningATypeVariableSliceViolation extends ClasspathValueSource<String> {
	String m() {
		return value().replaceAll("x", "y"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
	}
}
// === end ===

// === case: replace_all_bare_call_inherited_from_a_classpath_supertype_returning_string ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathDocSource
class InputSpecificApiReplaceAllBareCallInheritedFromAClasspathSupertypeReturningStringSliceViolation extends ClasspathDocSource {
	String m() {
		return label().replaceAll("x", "y"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
	}
}
// === end ===

// === case: replace_all_bare_call_inherited_from_a_jdk_supertype_returning_its_annotated_string_type_argument ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// imports: java.util.ArrayList
class InputSpecificApiReplaceAllBareCallInheritedFromAJdkSupertypeReturningItsAnnotatedStringTypeArgumentSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Mark {}

	static class Names extends ArrayList<@Mark String> {
		String m() {
			return get(0).replaceAll("x", "y"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
		}
	}
}
// === end ===

// === case: replace_all_bare_call_inherited_from_a_jdk_supertype_returning_its_second_string_type_argument ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathDoc
// imports: java.util.HashMap
class InputSpecificApiReplaceAllBareCallInheritedFromAJdkSupertypeReturningItsSecondStringTypeArgumentSliceViolation extends HashMap<ClasspathDoc, String> {
	String m(ClasspathDoc key) {
		return get(key).replaceAll("x", "y"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
	}
}
// === end ===

// === case: replace_all_bare_call_inherited_from_a_jdk_supertype_returning_its_string_type_argument ===
// imports: java.util.ArrayList
class InputSpecificApiReplaceAllBareCallInheritedFromAJdkSupertypeReturningItsStringTypeArgumentSliceViolation extends ArrayList<String> {
	String m() {
		return get(0).replaceAll("x", "y"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
	}
}
// === end ===

// === case: replace_all_bare_call_inherited_from_a_qualified_jdk_supertype_returning_its_string_type_argument ===
class InputSpecificApiReplaceAllBareCallInheritedFromAQualifiedJdkSupertypeReturningItsStringTypeArgumentSliceViolation extends java.util.ArrayList<String> {
	String m() {
		return get(0).replaceAll("x", "y"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
	}
}
// === end ===

// === case: replace_all_bare_call_inherited_from_a_static_method_of_a_same_file_superclass_returning_string ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathDoc
class InputSpecificApiReplaceAllBareCallInheritedFromAStaticMethodOfASameFileSuperclassReturningStringSliceViolation {
	static class Base {
		static String make() {
			return "";
		}
	}

	class Inner extends Base {
		String use() {
			return make().replaceAll("x", "y"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
		}
	}

	ClasspathDoc make() {
		return new ClasspathDoc();
	}
}
// === end ===

// === case: replace_all_bare_call_inherited_from_an_anonymous_jdk_supertype_returning_its_string_type_argument ===
// imports: java.util.ArrayList
class InputSpecificApiReplaceAllBareCallInheritedFromAnAnonymousJdkSupertypeReturningItsStringTypeArgumentSliceViolation {
	Object m() {
		return new ArrayList<String>() {
			String first() {
				return get(0).replaceAll("x", "y"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
			}
		};
	}
}
// === end ===

// === case: replace_all_bare_call_inherited_from_an_anonymous_qualified_jdk_supertype_returning_its_string_type_argument ===
class InputSpecificApiReplaceAllBareCallInheritedFromAnAnonymousQualifiedJdkSupertypeReturningItsStringTypeArgumentSliceViolation {
	Object m() {
		return new java.util.ArrayList<String>() {
			String first() {
				return get(0).replaceAll("x", "y"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
			}
		};
	}
}
// === end ===

// === case: replace_all_bare_call_inherited_through_a_same_file_supertype_binding_a_jdk_type_argument_to_string ===
// imports: java.util.ArrayList
class InputSpecificApiReplaceAllBareCallInheritedThroughASameFileSupertypeBindingAJdkTypeArgumentToStringSliceViolation {
	static class Base<T> extends ArrayList<T> {
	}

	static class Derived extends Base<String> {
		String m() {
			return get(0).replaceAll("x", "y"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
		}
	}
}
// === end ===

// === case: replace_all_bare_call_on_a_classpath_override_narrowed_to_string ===
class InputSpecificApiReplaceAllBareCallOnAClasspathOverrideNarrowedToStringSliceViolation {
	abstract static class Narrowed implements CharSequence {
		String m() {
			return subSequence(0, 1).replaceAll("x", "y"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
		}

		@Override
		public String subSequence(int start, int end) {
			return "";
		}
	}
}
// === end ===

// === case: replace_all_bare_call_past_a_private_method_of_a_same_file_superclass_to_an_enclosing_method_returning_string ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathDoc
class InputSpecificApiReplaceAllBareCallPastAPrivateMethodOfASameFileSuperclassToAnEnclosingMethodReturningStringSliceViolation {
	static class Base {
		private ClasspathDoc make() {
			return new ClasspathDoc();
		}
	}

	class Inner extends Base {
		String use() {
			return make().replaceAll("x", "y"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
		}
	}

	String make() {
		return "";
	}
}
// === end ===

// === case: replace_all_bare_call_past_a_static_method_of_a_same_file_superinterface_to_an_enclosing_method_returning_string ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathDoc
class InputSpecificApiReplaceAllBareCallPastAStaticMethodOfASameFileSuperinterfaceToAnEnclosingMethodReturningStringSliceViolation {
	class Inner implements Maker {
		String use() {
			return make().replaceAll("x", "y"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
		}
	}

	interface Maker {
		static ClasspathDoc make() {
			return new ClasspathDoc();
		}
	}

	String make() {
		return "";
	}
}
// === end ===

// === case: replace_all_bare_call_static_imported_from_a_classpath_interface_returning_string ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathStringLabelInterface.label
class InputSpecificApiReplaceAllBareCallStaticImportedFromAClasspathInterfaceReturningStringSliceViolation {
	String m() {
		return label().replaceAll("x", "y"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
	}
}
// === end ===

// === case: replace_all_bare_call_static_imported_returning_string ===
// imports: static java.lang.String.valueOf
class InputSpecificApiReplaceAllBareCallStaticImportedReturningStringSliceViolation {
	String m(int value) {
		return valueOf(value).replaceAll("x", "y"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
	}
}
// === end ===

// === case: replace_all_bare_call_to_a_same_file_method_shadowing_a_static_import ===
// imports: static java.util.Objects.requireNonNull
class InputSpecificApiReplaceAllBareCallToASameFileMethodShadowingAStaticImportSliceViolation {
	String m(Object value) {
		return requireNonNull(value).replaceAll("x", "y"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
	}

	String requireNonNull(Object value) {
		return String.valueOf(value);
	}
}
// === end ===

// === case: replace_all_bare_call_to_an_own_private_method_returning_string ===
class InputSpecificApiReplaceAllBareCallToAnOwnPrivateMethodReturningStringSliceViolation {
	private String make() {
		return "";
	}

	String use() {
		return make().replaceAll("x", "y"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
	}
}
// === end ===

// === case: replace_all_bare_call_to_an_own_static_interface_method_returning_string ===
interface InputSpecificApiReplaceAllBareCallToAnOwnStaticInterfaceMethodReturningStringSliceViolation {
	static String make() {
		return "";
	}

	default String use() {
		return make().replaceAll("x", "y"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
	}
}
// === end ===

// === case: replace_all_keeps_comment_in_arguments ===
class InputSpecificApiReplaceAllKeepsCommentInArgumentsSliceViolation {
	String replaceAllKeepsCommentInArguments(String s) {
		return s.replaceAll(/*c*/"x", "y"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
	}
}
// === end ===

// === case: replace_all_literal ===
class InputSpecificApiStringMethodReplaceAllLiteralSliceViolation {
	void replaceAllLiteral(String s) {
		final var result = s.replaceAll("foo", "bar"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
	}
}
// === end ===

// === case: replace_all_non_literal_first_rejected ===
class InputSpecificApiStringMethodReplaceAllNonLiteralFirstRejectedSliceViolation {
	String m(String a, String b, String p) {
		return a.replaceAll(p, b) + b.replaceAll("y", "z"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
	}
}
// === end ===

// === case: replace_all_pattern_in_string_not_anchored ===
class InputSpecificApiStringMethodReplaceAllPatternInStringNotAnchoredSliceViolation {
	void m(String s) {
		final var r = ".replaceAll(" + s.replaceAll("foo", "bar"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
	}
}
// === end ===

// === case: replace_all_qualified_static_call_of_a_classpath_interface_returning_string ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathStringLabelInterface
class InputSpecificApiReplaceAllQualifiedStaticCallOfAClasspathInterfaceReturningStringSliceViolation {
	String m() {
		return ClasspathStringLabelInterface.label().replaceAll("x", "y"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
	}
}
// === end ===

// === case: replace_all_record_accessor_beside_a_varargs_overload_returning_string ===
class InputSpecificApiReplaceAllRecordAccessorBesideAVarargsOverloadReturningStringSliceViolation {
	record Named(String text) {
		String m() {
			return text().replaceAll("x", "y"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
		}

		String text(String... parts) {
			return "";
		}
	}
}
// === end ===

// === case: replace_all_replacement_comment_before_respelled_literal ===
class InputSpecificApiStringMethodReplaceAllReplacementCommentBeforeRespelledLiteralSliceViolation {
	String m(String s) {
		return s.replaceAll("x", /* c */ "a\\\\b"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
	}
}
// === end ===

// === case: replace_all_replacement_concatenation_plain ===
class InputSpecificApiStringMethodReplaceAllReplacementConcatenationPlainSliceViolation {
	String m(String s) {
		return s.replaceAll("x", "a" + "b"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
	}
}
// === end ===

// === case: replace_all_replacement_empty ===
class InputSpecificApiStringMethodReplaceAllReplacementEmptySliceViolation {
	String m(String s) {
		return s.replaceAll("x", ""); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
	}
}
// === end ===

// === case: replace_all_replacement_escaped_backslash ===
class InputSpecificApiStringMethodReplaceAllReplacementEscapedBackslashSliceViolation {
	String m(String s) {
		return s.replaceAll("x", "a\\\\b"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
	}
}
// === end ===

// === case: replace_all_replacement_escaped_dollar ===
class InputSpecificApiStringMethodReplaceAllReplacementEscapedDollarSliceViolation {
	String m(String s) {
		return s.replaceAll("x", "\\$"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
	}
}
// === end ===

// === case: replace_all_replacement_escaped_dollar_digit ===
class InputSpecificApiStringMethodReplaceAllReplacementEscapedDollarDigitSliceViolation {
	String m(String s) {
		return s.replaceAll("x", "\\$1"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
	}
}
// === end ===

// === case: replace_all_replacement_escaped_letter ===
class InputSpecificApiStringMethodReplaceAllReplacementEscapedLetterSliceViolation {
	String m(String s) {
		return s.replaceAll("x", "a\\b"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
	}
}
// === end ===

// === case: replace_all_replacement_escaped_n ===
class InputSpecificApiStringMethodReplaceAllReplacementEscapedNSliceViolation {
	String m(String s) {
		return s.replaceAll("x", "\\n"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
	}
}
// === end ===

// === case: replace_all_replacement_escaped_quote ===
class InputSpecificApiStringMethodReplaceAllReplacementEscapedQuoteSliceViolation {
	String m(String s) {
		return s.replaceAll("x", "\\\""); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
	}
}
// === end ===

// === case: replace_all_replacement_escaped_u_text ===
class InputSpecificApiStringMethodReplaceAllReplacementEscapedUTextSliceViolation {
	String m(String s) {
		return s.replaceAll("x", "\\u0024"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
	}
}
// === end ===

// === case: replace_all_replacement_java_escape_only ===
class InputSpecificApiStringMethodReplaceAllReplacementJavaEscapeOnlySliceViolation {
	String m(String s) {
		return s.replaceAll("x", "a\nb"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
	}
}
// === end ===

// === case: replace_all_replacement_literal_text_elsewhere_on_line ===
class InputSpecificApiStringMethodReplaceAllReplacementLiteralTextElsewhereOnLineSliceViolation {
	String m(String s) {
		return "a\\\\b" + s.replaceAll("x", "a\\\\b"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
	}
}
// === end ===

// === case: replace_all_replacement_mixed_escapes ===
class InputSpecificApiStringMethodReplaceAllReplacementMixedEscapesSliceViolation {
	String m(String s) {
		return s.replaceAll("foo", "\\\\$0\\$"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
	}
}
// === end ===

// === case: replace_all_replacement_octal_dollar_zero ===
class InputSpecificApiStringMethodReplaceAllReplacementOctalDollarZeroSliceViolation {
	String m(String s) {
		return s.replaceAll("foo", "\440"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
	}
}
// === end ===

// === case: replace_all_replacement_octal_escaped_backslash ===
class InputSpecificApiStringMethodReplaceAllReplacementOctalEscapedBackslashSliceViolation {
	String m(String s) {
		return s.replaceAll("x", "\134\134"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
	}
}
// === end ===

// === case: replace_all_replacement_on_continuation_line ===
class InputSpecificApiStringMethodReplaceAllReplacementOnContinuationLineSliceViolation {
	String m(String s) {
		return s.replaceAll( // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
				"x",
				"a\\\\b"
		);
	}
}
// === end ===

// === case: replace_all_replacement_text_block_plain ===
class InputSpecificApiStringMethodReplaceAllReplacementTextBlockPlainSliceViolation {
	String m(String s) {
		return s.replaceAll( // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
				"x",
				"""
				y"""
		);
	}
}
// === end ===

// === case: replace_all_replacement_unicode_dollar_zero ===
class InputSpecificApiStringMethodReplaceAllReplacementUnicodeDollarZeroSliceViolation {
	String m(String s) {
		return s.replaceAll("foo", "\u00240"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
	}
}
// === end ===

// === case: replace_all_replacement_unicode_escaped_backslash_pair ===
class InputSpecificApiStringMethodReplaceAllReplacementUnicodeEscapedBackslashPairSliceViolation {
	String m(String s) {
		return s.replaceAll("x", "\u005c\u005c\u005c\u005c"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
	}
}
// === end ===

// === case: replace_all_replacement_unicode_escaped_newline ===
class InputSpecificApiStringMethodReplaceAllReplacementUnicodeEscapedNewlineSliceViolation {
	String m(String s) {
		return s.replaceAll("x", "\u005cn"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
	}
}
// === end ===

// === case: replace_all_replacement_whole_match_double_zero ===
class InputSpecificApiStringMethodReplaceAllReplacementWholeMatchDoubleZeroSliceViolation {
	String m(String s) {
		return s.replaceAll("foo", "$00"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
	}
}
// === end ===

// === case: replace_all_replacement_whole_match_empty_pattern ===
class InputSpecificApiStringMethodReplaceAllReplacementWholeMatchEmptyPatternSliceViolation {
	String m(String s) {
		return s.replaceAll("", "[$0]"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
	}
}
// === end ===

// === case: replace_all_replacement_whole_match_mid ===
class InputSpecificApiStringMethodReplaceAllReplacementWholeMatchMidSliceViolation {
	String m(String s) {
		return s.replaceAll("foo", "[$0]"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
	}
}
// === end ===

// === case: replace_all_replacement_whole_match_only ===
class InputSpecificApiStringMethodReplaceAllReplacementWholeMatchOnlySliceViolation {
	String m(String s) {
		return s.replaceAll("foo", "$0"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
	}
}
// === end ===

// === case: replace_all_replacement_whole_match_repeated ===
class InputSpecificApiStringMethodReplaceAllReplacementWholeMatchRepeatedSliceViolation {
	String m(String s) {
		return s.replaceAll("foo", "$0$0"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
	}
}
// === end ===

// === case: replace_all_replacement_whole_match_then_digit ===
class InputSpecificApiStringMethodReplaceAllReplacementWholeMatchThenDigitSliceViolation {
	String m(String s) {
		return s.replaceAll("foo", "$01"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
	}
}
// === end ===

// === case: replace_all_same_file_call_on_a_covariant_no_argument_override_beside_a_classpath_supertype_returning_string ===
class InputSpecificApiReplaceAllSameFileCallOnACovariantNoArgumentOverrideBesideAClasspathSupertypeReturningStringSliceViolation {
	static class Base {
		CharSequence source() {
			return "";
		}
	}

	static class Derived extends Base implements Runnable {
		String m() {
			return source().replaceAll("x", "y"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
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

// === case: replace_all_same_file_call_on_a_covariant_override_beside_a_classpath_interface_returning_string ===
class InputSpecificApiReplaceAllSameFileCallOnACovariantOverrideBesideAClasspathInterfaceReturningStringSliceViolation {
	static class Base {
		CharSequence source(String key) {
			return key;
		}
	}

	static class Derived extends Base implements Runnable {
		String m() {
			return source("k").replaceAll("x", "y"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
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

// === case: replace_all_same_file_call_on_a_covariant_override_in_an_anonymous_same_file_subclass_returning_string ===
class InputSpecificApiReplaceAllSameFileCallOnACovariantOverrideInAnAnonymousSameFileSubclassReturningStringSliceViolation {
	static class Base {
		CharSequence source(String key) {
			return key;
		}
	}

	Base derived() {
		return new Base() {
			String m() {
				return source("k").replaceAll("x", "y"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
			}

			@Override
			String source(String key) {
				return key;
			}
		};
	}
}
// === end ===

// === case: replace_all_same_file_call_on_a_covariant_override_of_a_primitive_beside_a_classpath_supertype_returning_string ===
class InputSpecificApiReplaceAllSameFileCallOnACovariantOverrideOfAPrimitiveBesideAClasspathSupertypeReturningStringSliceViolation {
	static class Base {
		CharSequence source(int key) {
			return "";
		}
	}

	static class Derived extends Base implements Runnable {
		String m() {
			return source(1).replaceAll("x", "y"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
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

// === case: replace_all_same_file_call_on_a_covariant_override_of_a_same_file_parameter_type_returning_string ===
class InputSpecificApiReplaceAllSameFileCallOnACovariantOverrideOfASameFileParameterTypeReturningStringSliceViolation {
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
		String m(Key key) {
			return source(key).replaceAll("x", "y"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
		}
	}
}
// === end ===

// === case: replace_all_same_file_call_on_a_covariant_override_of_an_enclosing_type_variable_returning_string ===
class InputSpecificApiReplaceAllSameFileCallOnACovariantOverrideOfAnEnclosingTypeVariableReturningStringSliceViolation<T> {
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
		String m(T key) {
			return source(key).replaceAll("x", "y"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
		}
	}
}
// === end ===

// === case: replace_all_same_file_call_on_a_covariant_override_returning_string ===
class InputSpecificApiReplaceAllSameFileCallOnACovariantOverrideReturningStringSliceViolation {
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
		String m() {
			return source("k").replaceAll("x", "y"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
		}
	}
}
// === end ===

// === case: replace_all_same_file_call_on_an_override_of_a_class_type_variable_returning_string ===
class InputSpecificApiReplaceAllSameFileCallOnAnOverrideOfAClassTypeVariableReturningStringSliceViolation {
	static class Base<T> {
		CharSequence source(T key) {
			return "";
		}
	}

	static class Derived<T> extends Base<T> {
		String m(T key) {
			return source(key).replaceAll("x", "y"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
		}

		@Override
		String source(T key) {
			return "";
		}
	}
}
// === end ===

// === case: replace_all_same_file_call_returning_string ===
class InputSpecificApiReplaceAllSameFileCallReturningStringSliceViolation {
	String m() {
		return source().replaceAll("x", "y"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
	}

	String source() {
		return "";
	}
}
// === end ===

// === case: replace_all_same_file_call_with_every_level_returning_string ===
class InputSpecificApiReplaceAllSameFileCallWithEveryLevelReturningStringSliceViolation {
	static class Base {
		String source(String key) {
			return key;
		}
	}

	static class Derived extends Base {
		String source(int index) {
			return "";
		}
	}

	static class Leaf extends Derived {
		String m() {
			return source("k").replaceAll("x", "y"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
		}
	}
}
// === end ===

// === case: replace_all_same_file_receiver_parameter_call_returning_string ===
class InputSpecificApiReplaceAllSameFileReceiverParameterCallReturningStringSliceViolation {
	static class Row {
		String m() {
			return source().replaceAll("x", "y"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
		}

		String source(Row this) {
			return "";
		}
	}
}
// === end ===

// === case: replace_all_same_file_varargs_call_returning_string ===
class InputSpecificApiReplaceAllSameFileVarargsCallReturningStringSliceViolation {
	String join(String... parts) {
		return String.join("", parts);
	}

	void m() {
		System.out.println(join().replaceAll("x", "y")); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
		System.out.println(join("a").replaceAll("x", "y")); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
		System.out.println(join("a", "b").replaceAll("x", "y")); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
	}
}
// === end ===

// === case: replace_all_string_literal_receiver ===
class InputSpecificApiStringMethodReplaceAllStringLiteralReceiverSliceViolation {
	String m() {
		return "abc".replaceAll("b", "x"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
	}
}
// === end ===

// === case: replace_all_super_call_inherited_from_a_jdk_supertype_returning_its_string_type_argument ===
// imports: java.util.ArrayList
class InputSpecificApiReplaceAllSuperCallInheritedFromAJdkSupertypeReturningItsStringTypeArgumentSliceViolation extends ArrayList<String> {
	String m() {
		return super.get(0).replaceAll("x", "y"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
	}
}
// === end ===

// === case: replace_all_super_call_on_a_covariant_override_returning_string ===
class InputSpecificApiReplaceAllSuperCallOnACovariantOverrideReturningStringSliceViolation {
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
		String m() {
			return super.source("k").replaceAll("x", "y"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
		}
	}
}
// === end ===

// === case: replace_all_super_call_returning_string ===
class InputSpecificApiReplaceAllSuperCallReturningStringSliceViolation {
	static class Base {
		String source() {
			return "";
		}
	}

	static class Derived extends Base {
		String m() {
			return super.source().replaceAll("x", "y"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
		}
	}
}
// === end ===

// === case: replace_all_super_call_without_a_same_file_declaration ===
class InputSpecificApiReplaceAllSuperCallWithoutASameFileDeclarationSliceViolation {
	String m() {
		return super.toString().replaceAll("x", "y"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
	}
}
// === end ===

// === case: replace_all_two_respelled_calls_on_one_line ===
class InputSpecificApiStringMethodReplaceAllTwoRespelledCallsOnOneLineSliceViolation {
	String m(String s) {
		return s.replaceAll("x", "\\$").replaceAll("y", "[$0]"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'. // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
	}
}
// === end ===

// === case: replace_all_var_local_with_a_literal_initializer ===
class InputSpecificApiReplaceAllVarLocalWithALiteralInitializerSliceViolation {
	String m() {
		final var text = "  ";
		return text.replaceAll("x", "y"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
	}
}
// === end ===

// === case: replace_all_var_local_with_a_proven_call_initializer ===
class InputSpecificApiReplaceAllVarLocalWithAProvenCallInitializerSliceViolation {
	String m(int value) {
		final var text = String.valueOf(value);
		return text.replaceAll("x", "y"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
	}
}
// === end ===