package com.etk2000.checkstyle.inputs.prefervar;

// === case: auto_detected_generic_var_warns ===
class InputPreferVarGenericReturnAutoDetectedGenericVarSliceViolation {
	static <T> T cast(Object obj) {
		return (T) obj;
	}

	void m() {
		final var s = cast("hello");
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
		final AutoCloseable value = source.<AutoCloseable>read();
	}

	void inferred(ClasspathBridgedCloseableSource source) {
		final var value = source.read();
	}

	void resource(ClasspathBridgedCloseableSource source) throws Exception {
		try (AutoCloseable value = source.<AutoCloseable>read()) {
			System.out.println(value);
		}
	}

	void resourceWithoutTypeArguments(ClasspathBridgedCloseableSource source) throws Exception {
		try (AutoCloseable value = source.read()) {
			System.out.println(value);
		}
	}

	void typeArguments(ClasspathBridgedCloseableSource source) {
		final var value = source.<AutoCloseable>read();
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
		final var value = base();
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
		final var s = GenericReturnHelper.create().find(1);
	}
}
// === end ===

// === case: final_class_shortcut_raw_generic_classpath_class_warns ===
// imports: java.util.Optional
class InputPreferVarFinalClassShortcutRawGenericClasspathClassWarnsSliceViolation {
	void m() {
		Optional raw = Optional.of("a");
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
				final var value = make();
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
		final List<String> names = wrap("a");
		final Map<String, Integer> counts = pair("a", 1);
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
				final var any = lookup("j");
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
		final var all = newMap();
		final var some = keyed("b");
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
		final var all = empty();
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
		final var all = empty();
		final var any = find();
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
		final var all = items();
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
		final var all = buckets();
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
		final var value = make();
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
		final var names = labels();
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
				final var any = Outer.this.find("j");
				final var label = Outer.this.label();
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
		final var any = super.lookup("j");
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
		final String name = this.<String>lookup("k");
		final var any = this.<String>lookup("j");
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
				final var any = Outer.make();
				final String typed = Outer.<String>make();
				final var label = Outer.label();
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
		final var any = InputPreferVarGenericReturnInterfaceSuperSliceSource.super.pick();
		final String label = InputPreferVarGenericReturnInterfaceSuperSliceSource.super.plain();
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
		final var value = get("a");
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
		final var value = cast(new ArrayList<String>());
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
		final var value = base();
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

			final var local = new Local();
			System.out.println(local);
		}
	}
}
// === end ===

// === case: non_generic_call_with_a_conditional_argument_of_agreeing_arms_converts ===
class InputPreferVarNonGenericCallWithAConditionalArgumentOfAgreeingArmsConvertsSliceViolation {
	void m(boolean flag, Object first, Object second) {
		final var text = String.valueOf(flag ? first : second);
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
		final String text = String.valueOf(flag ? first : make());
		System.out.println(text);
	}
}
// === end ===

// === case: non_generic_call_with_a_conditional_argument_of_disagreeing_arms_warns ===
class InputPreferVarNonGenericCallWithAConditionalArgumentOfDisagreeingArmsWarnsSliceViolation {
	void m(boolean flag, char[] chars, String text) {
		final String joined = String.valueOf(flag ? chars : text);
		System.out.println(joined);
	}
}
// === end ===

// === case: non_generic_call_with_a_switch_argument_of_agreeing_arms_converts ===
class InputPreferVarNonGenericCallWithASwitchArgumentOfAgreeingArmsConvertsSliceViolation {
	void m(int kind, Object first, Object second) {
		final var text = String.valueOf(switch (kind) { case 1 -> first; default -> second; });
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
		final String text = String.valueOf(switch (kind) { case 1 -> first; default -> make(); });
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
		final var s = nonGeneric();
	}
}
// === end ===

// === case: paren_wrapped_generic_method_warns ===
class InputPreferVarGenericReturnParenWrappedGenericMethodSliceViolation {
	static <T> T cast(Object obj) {
		return (T) obj;
	}

	void m() {
		final var s = (cast("hello"));
	}
}
// === end ===

// === case: qualified_static_call_generic_var_warns ===
class InputPreferVarQualifiedStaticCallGenericVarSliceViolation {
	void m() {
		final var values = java.util.Collections.emptyList();
		System.out.println(values);
	}
}
// === end ===

// === case: static_call_generic_var ===
// imports: java.util.Collections
// imports: java.util.Optional
class InputPreferVarReflectionStaticCallGenericVarSliceViolation {
	void m() {
		final var list = Collections.emptyList();
		final var opt = Optional.empty();
	}
}
// === end ===

// === case: static_call_non_generic ===
class InputPreferVarReflectionStaticCallNonGenericSliceViolation {
	void m() {
		final var s = String.valueOf(42);
	}
}
// === end ===

// === case: static_import_generic_return_var_warns ===
// imports: static java.util.Collections.emptyList
class InputPreferVarStaticImportGenericReturnVarSliceViolation {
	void m() {
		final var values = emptyList();
		System.out.println(values);
	}
}
// === end ===

// === case: static_import_non_generic_call ===
// imports: static java.util.Arrays.asList
// imports: java.util.List
class InputPreferVarStaticImportNonGenericCallSliceViolation {
	void m() {
		final List<String> names = asList("a", "b");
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
		final var member = api.member();
		final var mode = strings.mode();
		final var nested = strings.nested();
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
		final var list = Collections.<String>emptyList();
	}
}
// === end ===

// === case: wrapped_generic_type_does_not_close_on_line ===
// skip-reason: cannot rewrite the declaration: the declared type arguments do not close on the reported line
// imports: java.util.Map
class InputPreferVarWrappedGenericTypeDoesNotCloseOnLineSliceViolation {
	void m(Map<String, Integer> src) {
		final Map<String,
				Integer> lookup = src;
		System.out.println(lookup);
	}
}
// === end ===