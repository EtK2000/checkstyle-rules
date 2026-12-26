package com.etk2000.checkstyle.inputs.prefervar;

// === case: auto_detected_generic_var_warns ===
class InputPreferVarGenericReturnAutoDetectedGenericVarSliceViolation {
	static <T> T cast(Object obj) {
		return (T) obj;
	}

	void m() {
		final var s = cast("hello"); // violation (warning): Consider using an explicit type ('var' with 'cast' loses generic type information).
	}
}
// === end ===

// === case: bridged_generic_return_warns ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathBridgedCloseableSource
class InputPreferVarBridgedGenericReturnSliceViolation {
	void explicitType(ClasspathBridgedCloseableSource source) {
		final AutoCloseable value = source.read();
	}

	void explicitTypeArguments(ClasspathBridgedCloseableSource source) {
		final AutoCloseable value = source.<AutoCloseable>read(); // violation (warning): Consider using an explicit type instead of type arguments on 'read'.
	}

	void inferred(ClasspathBridgedCloseableSource source) {
		final var value = source.read(); // violation (warning): Consider using an explicit type ('var' with 'read' loses generic type information).
	}

	void resource(ClasspathBridgedCloseableSource source) throws Exception {
		try (AutoCloseable value = source.<AutoCloseable>read()) { // violation (warning): Consider using an explicit type instead of type arguments on 'read'.
			System.out.println(value);
		}
	}

	void resourceWithoutTypeArguments(ClasspathBridgedCloseableSource source) throws Exception {
		try (AutoCloseable value = source.read()) {
			System.out.println(value);
		}
	}

	void typeArguments(ClasspathBridgedCloseableSource source) {
		final var value = source.<AutoCloseable>read(); // violation (warning): Consider using an explicit type instead of type arguments on 'read'.
	}
}
// === end ===

// === case: call_on_an_inherited_non_generic_method ===
class InputPreferVarCallOnAnInheritedNonGenericMethodSliceBase {
	static String base() {
		return "";
	}
}

class InputPreferVarCallOnAnInheritedNonGenericMethodSliceViolation extends InputPreferVarCallOnAnInheritedNonGenericMethodSliceBase {
	void m() {
		final String value = base(); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		System.out.println(value);
	}
}
// === end ===

// === case: chained_generic_return_warns ===
// imports: com.etk2000.checkstyle.testhelpers.GenericReturnHelper
class InputPreferVarChainViolation {
	void chainedGenericReturnExplicitType() {
		final String s = GenericReturnHelper.create().find(1);
	}

	void chainedGenericReturnVar() {
		final var s = GenericReturnHelper.create().find(1); // violation (warning): Consider using an explicit type ('var' with 'find' loses generic type information).
	}
}
// === end ===

// === case: final_class_shortcut_raw_generic_classpath_class_warns ===
// imports: java.util.Optional
class InputPreferVarFinalClassShortcutRawGenericClasspathClassWarnsSliceViolation {
	void m() {
		Optional raw = Optional.of("a"); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		raw = Optional.of(1);
		System.out.println(raw);
	}
}
// === end ===

// === case: generic_return_declared_on_an_enclosing_class_warns ===
class InputPreferVarGenericReturnDeclaredOnAnEnclosingClassSliceViolation {
	static <T> T make() {
		return null;
	}

	void m() {
		final Runnable task = new Runnable() {
			@Override
			public void run() {
				final var value = make(); // violation (warning): Consider using an explicit type ('var' with 'make' loses generic type information).
				System.out.println(value);
			}
		};
		System.out.println(task);
	}
}
// === end ===

// === case: generic_return_inferable_from_a_parameter_warns ===
// imports: java.util.List
// imports: java.util.Map
class InputPreferVarGenericReturnInferableFromAParameterWarnsSliceViolation {
	static <K, V> Map<K, V> pair(K key, V value) {
		return Map.of(key, value);
	}

	static <T> List<T> wrap(T value) {
		return List.of(value);
	}

	void m() {
		final List<String> names = wrap("a"); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		final Map<String, Integer> counts = pair("a", 1); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(names.getFirst().length() + counts.get("a"));
	}
}
// === end ===

// === case: generic_return_inherited_by_an_anonymous_class_warns ===
abstract class InputPreferVarGenericReturnAnonymousSliceBase {
	<T> T lookup(String key) {
		return null;
	}

	abstract void run();
}

class InputPreferVarGenericReturnInheritedByAnAnonymousClassSliceViolation {
	void m() {
		new InputPreferVarGenericReturnAnonymousSliceBase() {
			@Override
			void run() {
				final String name = lookup("k");
				final var any = lookup("j"); // violation (warning): Consider using an explicit type ('var' with 'lookup' loses generic type information).
				System.out.println(name.length() + any.hashCode());
			}
		}.run();
	}
}
// === end ===

// === case: generic_return_mentioned_by_two_type_variables_warns ===
// imports: java.util.HashMap
// imports: java.util.Map
class InputPreferVarGenericReturnMentionedByTwoTypeVariablesSliceViolation {
	static <K, V> Map<K, V> keyed(K key) {
		return new HashMap<>();
	}

	static <K, V> Map<K, V> newMap() {
		return new HashMap<>();
	}

	void m() {
		final Map<String, Integer> counts = newMap();
		final Map<String, Integer> byKey = keyed("a");
		final var all = newMap(); // violation (warning): Consider using an explicit type ('var' with 'newMap' loses generic type information).
		final var some = keyed("b"); // violation (warning): Consider using an explicit type ('var' with 'keyed' loses generic type information).
		System.out.println(counts.get("a") + byKey.get("a") + all.size() + some.size());
	}
}
// === end ===

// === case: generic_return_mentioned_in_a_qualified_type_warns ===
// imports: java.util.ArrayList
class InputPreferVarGenericReturnMentionedInAQualifiedTypeSliceViolation {
	static <T> java.util.List<T> empty() {
		return new ArrayList<>();
	}

	void m() {
		final java.util.List<String> names = empty();
		final var all = empty(); // violation (warning): Consider using an explicit type ('var' with 'empty' loses generic type information).
		System.out.println(names.getFirst().length() + all.size());
	}
}
// === end ===

// === case: generic_return_mentioned_in_a_type_argument_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
// imports: java.util.Optional
class InputPreferVarGenericReturnMentionedInATypeArgumentSliceViolation {
	static <T> List<T> empty() {
		return new ArrayList<>();
	}

	static <T> Optional<T> find() {
		return Optional.empty();
	}

	void m() {
		final List<String> names = empty();
		final Optional<String> found = find();
		final var all = empty(); // violation (warning): Consider using an explicit type ('var' with 'empty' loses generic type information).
		final var any = find(); // violation (warning): Consider using an explicit type ('var' with 'find' loses generic type information).
		System.out.println(names.getFirst().length() + found.map(String::length).orElse(0) + all.size() + any.hashCode());
	}
}
// === end ===

// === case: generic_return_mentioned_in_a_wildcard_bound_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarGenericReturnMentionedInAWildcardBoundSliceViolation {
	static <T> List<? extends T> items() {
		return new ArrayList<>();
	}

	void m() {
		final List<? extends CharSequence> texts = items();
		final var all = items(); // violation (warning): Consider using an explicit type ('var' with 'items' loses generic type information).
		System.out.println(texts.getFirst().length() + all.size());
	}
}
// === end ===

// === case: generic_return_mentioned_in_an_array_element_warns ===
// imports: java.util.List
class InputPreferVarGenericReturnMentionedInAnArrayElementSliceViolation {
	static <T> List<T>[] buckets() {
		return null;
	}

	void m() {
		final List<String>[] names = buckets();
		final var all = buckets(); // violation (warning): Consider using an explicit type ('var' with 'buckets' loses generic type information).
		System.out.println(names[0].getFirst().length() + all.length);
	}
}
// === end ===

// === case: generic_return_no_parameters_warns ===
class InputPreferVarGenericReturnNoParametersSliceViolation {
	static <T> T make() {
		return null;
	}

	void m() {
		final var value = make(); // violation (warning): Consider using an explicit type ('var' with 'make' loses generic type information).
		System.out.println(value);
	}
}
// === end ===

// === case: generic_return_not_mentioning_its_type_variable_converts ===
// imports: java.util.List
class InputPreferVarGenericReturnNotMentioningItsTypeVariableConvertsSliceViolation {
	static <T> List<String> labels() {
		return List.of("a");
	}

	void m() {
		final List<String> names = labels(); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		System.out.println(names.getFirst().length());
	}
}
// === end ===

// === case: generic_return_on_a_qualified_this_call_warns ===
class InputPreferVarGenericReturnOnAQualifiedThisCallSliceViolation {
	static class Outer {
		class Inner {
			void m() {
				final String name = Outer.this.find("k");
				final var any = Outer.this.find("j"); // violation (warning): Consider using an explicit type ('var' with 'find' loses generic type information).
				final String label = Outer.this.label(); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
				System.out.println(name.length() + label.length() + any.hashCode());
			}
		}

		<T> T find(String key) {
			return null;
		}

		String label() {
			return "";
		}
	}
}
// === end ===

// === case: generic_return_on_a_super_qualified_call_warns ===
class InputPreferVarGenericReturnSuperQualifiedSliceBase {
	<T> T lookup(String key) {
		return null;
	}
}

class InputPreferVarGenericReturnOnASuperQualifiedCallSliceViolation extends InputPreferVarGenericReturnSuperQualifiedSliceBase {
	void m() {
		final String name = super.lookup("k");
		final var any = super.lookup("j"); // violation (warning): Consider using an explicit type ('var' with 'lookup' loses generic type information).
		System.out.println(name.length() + any.hashCode());
	}
}
// === end ===

// === case: generic_return_on_a_this_qualified_call_with_type_arguments_warns ===
class InputPreferVarGenericReturnOnAThisQualifiedCallWithTypeArgumentsSliceViolation {
	<T> T lookup(String key) {
		return null;
	}

	void m() {
		final String name = this.<String>lookup("k"); // violation (warning): Consider using an explicit type instead of type arguments on 'lookup'.
		final var any = this.<String>lookup("j"); // violation (warning): Consider using an explicit type instead of type arguments on 'lookup'.
		System.out.println(name.length() + any.length());
	}
}
// === end ===

// === case: generic_return_on_an_enclosing_type_qualified_call_warns ===
class InputPreferVarGenericReturnOnAnEnclosingTypeQualifiedCallSliceViolation {
	static class Outer {
		static class Inner {
			void m() {
				final String name = Outer.make();
				final String qualified = InputPreferVarGenericReturnOnAnEnclosingTypeQualifiedCallSliceViolation.Outer.make();
				final var any = Outer.make(); // violation (warning): Consider using an explicit type ('var' with 'make' loses generic type information).
				final String typed = Outer.<String>make(); // violation (warning): Consider using an explicit type instead of type arguments on 'make'.
				final String label = Outer.label(); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
				System.out.println(name + qualified + any + typed + label);
			}
		}

		static String label() {
			return "";
		}

		static <T> T make() {
			return null;
		}
	}
}
// === end ===

// === case: generic_return_on_an_interface_super_call_warns ===
interface InputPreferVarGenericReturnInterfaceSuperSliceSource {
	default <T> T pick() {
		return null;
	}

	default String plain() {
		return "";
	}
}

class InputPreferVarGenericReturnOnAnInterfaceSuperCallSliceViolation implements InputPreferVarGenericReturnInterfaceSuperSliceSource {
	void m() {
		final String name = InputPreferVarGenericReturnInterfaceSuperSliceSource.super.pick();
		final var any = InputPreferVarGenericReturnInterfaceSuperSliceSource.super.pick(); // violation (warning): Consider using an explicit type ('var' with 'pick' loses generic type information).
		final String label = InputPreferVarGenericReturnInterfaceSuperSliceSource.super.plain(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(name.length() + label.length() + any.hashCode());
	}
}
// === end ===

// === case: generic_return_second_type_parameter_warns ===
class InputPreferVarGenericReturnSecondTypeParameterSliceViolation {
	static <K, V> V get(K key) {
		return null;
	}

	void m() {
		final var value = get("a"); // violation (warning): Consider using an explicit type ('var' with 'get' loses generic type information).
		System.out.println(value);
	}
}
// === end ===

// === case: generic_var_with_non_object_new_warns ===
// imports: java.util.ArrayList
class InputPreferVarGenericVarWithNonObjectNewSliceViolation {
	static <T> T cast(Object obj) {
		return null;
	}

	void m() {
		final var value = cast(new ArrayList<String>()); // violation (warning): Consider using an explicit type ('var' with 'cast' loses generic type information).
		System.out.println(value);
	}
}
// === end ===

// === case: inherited_non_generic_call_converts ===
class InputPreferVarInheritedNonGenericCallSliceBase {
	static String base() {
		return "";
	}
}

class InputPreferVarInheritedNonGenericCallConvertsSliceViolation extends InputPreferVarInheritedNonGenericCallSliceBase {
	void m() {
		final String value = base(); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		System.out.println(value);
	}
}
// === end ===

// === case: local_class_inside_a_generic_class_converts ===
class InputPreferVarLocalClassInsideAGenericClassConvertsSliceViolation {
	static class Outer<T> {
		void m() {
			class Local {
			}

			final Local local = new Local(); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
			System.out.println(local);
		}
	}
}
// === end ===

// === case: non_generic_call_with_a_conditional_argument_of_agreeing_arms_converts ===
class InputPreferVarNonGenericCallWithAConditionalArgumentOfAgreeingArmsConvertsSliceViolation {
	void m(boolean flag, Object first, Object second) {
		final String text = String.valueOf(flag ? first : second); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		System.out.println(text);
	}
}
// === end ===

// === case: non_generic_call_with_a_conditional_argument_of_an_unproven_arm_warns ===
class InputPreferVarNonGenericCallWithAConditionalArgumentOfAnUnprovenArmWarnsSliceViolation {
	static <T> T make() {
		return null;
	}

	void m(boolean flag, Object first) {
		final String text = String.valueOf(flag ? first : make()); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(text);
	}
}
// === end ===

// === case: non_generic_call_with_a_conditional_argument_of_disagreeing_arms_warns ===
class InputPreferVarNonGenericCallWithAConditionalArgumentOfDisagreeingArmsWarnsSliceViolation {
	void m(boolean flag, char[] chars, String text) {
		final String joined = String.valueOf(flag ? chars : text); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(joined);
	}
}
// === end ===

// === case: non_generic_call_with_a_switch_argument_of_agreeing_arms_converts ===
class InputPreferVarNonGenericCallWithASwitchArgumentOfAgreeingArmsConvertsSliceViolation {
	void m(int kind, Object first, Object second) {
		final String text = String.valueOf(switch (kind) { case 1 -> first; default -> second; }); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		System.out.println(text);
	}
}
// === end ===

// === case: non_generic_call_with_a_switch_argument_of_an_unproven_arm_warns ===
class InputPreferVarNonGenericCallWithASwitchArgumentOfAnUnprovenArmWarnsSliceViolation {
	static <T> T make() {
		return null;
	}

	void m(int kind, Object first) {
		final String text = String.valueOf(switch (kind) { case 1 -> first; default -> make(); }); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(text);
	}
}
// === end ===

// === case: non_generic_method ===
class InputPreferVarGenericReturnNonGenericMethodSliceViolation {
	static String nonGeneric() {
		return "";
	}

	void m() {
		final String s = nonGeneric(); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
	}
}
// === end ===

// === case: paren_wrapped_generic_method_warns ===
class InputPreferVarGenericReturnParenWrappedGenericMethodSliceViolation {
	static <T> T cast(Object obj) {
		return (T) obj;
	}

	void m() {
		final var s = (cast("hello")); // violation (warning): Consider using an explicit type ('var' with 'cast' loses generic type information).
	}
}
// === end ===

// === case: qualified_static_call_generic_var_warns ===
class InputPreferVarQualifiedStaticCallGenericVarSliceViolation {
	void m() {
		final var values = java.util.Collections.emptyList(); // violation (warning): Consider using an explicit type ('var' with 'emptyList' loses generic type information).
		System.out.println(values);
	}
}
// === end ===

// === case: static_call_generic_var ===
// imports: java.util.Collections
// imports: java.util.Optional
class InputPreferVarReflectionStaticCallGenericVarSliceViolation {
	void m() {
		final var list = Collections.emptyList(); // violation (warning): Consider using an explicit type ('var' with 'emptyList' loses generic type information).
		final var opt = Optional.empty(); // violation (warning): Consider using an explicit type ('var' with 'empty' loses generic type information).
	}
}
// === end ===

// === case: static_call_non_generic ===
class InputPreferVarReflectionStaticCallNonGenericSliceViolation {
	void m() {
		final String s = String.valueOf(42); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
	}
}
// === end ===

// === case: static_import_generic_return_var_warns ===
// imports: static java.util.Collections.emptyList
class InputPreferVarStaticImportGenericReturnVarSliceViolation {
	void m() {
		final var values = emptyList(); // violation (warning): Consider using an explicit type ('var' with 'emptyList' loses generic type information).
		System.out.println(values);
	}
}
// === end ===

// === case: static_import_non_generic_call ===
// imports: static java.util.Arrays.asList
// imports: java.util.List
class InputPreferVarStaticImportNonGenericCallSliceViolation {
	void m() {
		final List<String> names = asList("a", "b"); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(names);
	}
}
// === end ===

// === case: static_member_types_of_a_generic_class_written_qualified_convert ===
class InputPreferVarStaticMemberTypesOfAGenericClassWrittenQualifiedConvertSliceViolation {
	interface Api<T> {
		class Member {
		}

		Member member();
	}

	static class Outer<T> {
		enum Mode {
			ON
		}

		static final class Nested {
		}

		Mode mode() {
			return Mode.ON;
		}

		Nested nested() {
			return new Nested();
		}
	}

	void m(Api<String> api, Outer<String> strings) {
		final Api.Member member = api.member(); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final Outer.Mode mode = strings.mode(); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final Outer.Nested nested = strings.nested(); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		System.out.println(member);
		System.out.println(mode);
		System.out.println(nested);
	}
}
// === end ===

// === case: type_args_on_reflection_generic_warns ===
// imports: java.util.Collections
class InputPreferVarReflectionTypeArgsOnReflectionGenericSliceViolation {
	void m() {
		final var list = Collections.<String>emptyList(); // violation (warning): Consider using an explicit type instead of type arguments on 'emptyList'.
	}
}
// === end ===

// === case: wrapped_generic_type_does_not_close_on_line ===
// skip-reason: cannot rewrite the declaration: the declared type arguments do not close on the reported line
// imports: java.util.Map
class InputPreferVarWrappedGenericTypeDoesNotCloseOnLineSliceViolation {
	void m(Map<String, Integer> src) {
		final Map<String, // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
				Integer> lookup = src;
		System.out.println(lookup);
	}
}
// === end ===