package com.etk2000.checkstyle.inputs.prefervar;

// === case: call_on_a_bounded_class_type_variable_receiver ===
class InputPreferVarCallOnABoundedClassTypeVariableReceiverSliceViolation<C extends CharSequence> {
	void m(C sequence) {
		final var text = sequence.toString();
		System.out.println(text);
	}
}
// === end ===

// === case: call_on_a_cast_receiver ===
class InputPreferVarCallOnACastReceiverSliceViolation {
	void m(Object value) {
		final var text = ((CharSequence) value).toString();
		System.out.println(text);
	}
}
// === end ===

// === case: call_on_a_for_each_variable_receiver_is_not_resolvable ===
// imports: java.util.List
class InputPreferVarCallOnAForEachVariableReceiverIsNotResolvableSliceViolation {
	void m(List<String> names) {
		for (var name : names) {
			final String trimmed = name.trim();
			System.out.println(trimmed);
		}
	}
}
// === end ===

// === case: call_on_a_lambda_parameter_receiver_is_not_resolvable ===
// imports: java.util.List
class InputPreferVarCallOnALambdaParameterReceiverIsNotResolvableSliceViolation {
	void m(List<String> names) {
		names.forEach(name -> {
			final String upper = name.toUpperCase();
			System.out.println(upper);
		});
	}
}
// === end ===

// === case: call_on_a_lambda_parameter_receiver_of_a_parameterized_target_is_not_resolvable ===
// imports: java.util.function.UnaryOperator
class InputPreferVarCallOnALambdaParameterReceiverOfAParameterizedTargetIsNotResolvableSliceViolation {
	void m() {
		final UnaryOperator<String> trim = text -> {
			final String trimmed = text.trim();
			return trimmed;
		};
		System.out.println(trim);
	}
}
// === end ===

// === case: call_on_a_multi_catch_parameter_receiver_warns ===
class InputPreferVarCallOnAMultiCatchParameterReceiverWarnsSliceViolation {
	void m() {
		try {
			m();
		}
		catch (IllegalStateException | IllegalArgumentException e) {
			final String message = e.getMessage();
			System.out.println(message);
		}
	}
}
// === end ===

// === case: call_on_a_new_receiver ===
class InputPreferVarCallOnANewReceiverSliceViolation {
	void m() {
		final var text = new StringBuilder().toString();
		System.out.println(text);
	}
}
// === end ===

// === case: call_on_a_primitive_array_receiver ===
class InputPreferVarCallOnAPrimitiveArrayReceiverSliceViolation {
	void m(int[] values) {
		final var copy = values.clone();
		System.out.println(copy.length);
	}
}
// === end ===

// === case: call_on_a_receiver_typed_with_a_same_file_class ===
class InputPreferVarCallOnAReceiverTypedWithASameFileClassSliceViolation {
	static class Holder {
	}

	void m(Holder holder) {
		final var text = holder.toString();
		System.out.println(text);
	}
}
// === end ===

// === case: call_on_a_super_receiver ===
class InputPreferVarCallOnASuperReceiverSliceViolation {
	void m() {
		final var text = super.toString();
		System.out.println(text);
	}
}
// === end ===

// === case: call_on_a_text_block_receiver ===
class InputPreferVarCallOnATextBlockReceiverSliceViolation {
	void m() {
		final var text = """
				hello""".trim();
		System.out.println(text);
	}
}
// === end ===

// === case: call_on_a_type_variable_receiver ===
class InputPreferVarCallOnATypeVariableReceiverSliceViolation {
	<T> void m(T value) {
		final var text = value.toString();
		System.out.println(text);
	}
}
// === end ===

// === case: call_on_an_enum_constant_receiver ===
class InputPreferVarCallOnAnEnumConstantReceiverSliceViolation {
	enum Palette {
		LIGHT;

		static void m() {
			final var label = LIGHT.name();
			System.out.println(label);
		}
	}
}
// === end ===

// === case: call_on_an_indexed_receiver ===
class InputPreferVarCallOnAnIndexedReceiverSliceViolation {
	void m(String[] rows) {
		final var first = rows[0].trim();
		System.out.println(first);
	}
}
// === end ===

// === case: call_on_an_unresolvable_receiver_ignores_a_same_file_homonym ===
class InputPreferVarCallOnAnUnresolvableReceiverIgnoresASameFileHomonymSliceViolation {
	String lookup(String key) {
		return key;
	}

	void m() {
		final String foreign = Registry.lookup("k");
		final var own = lookup("k");
		System.out.println(foreign + own);
	}
}
// === end ===

// === case: call_on_an_unresolvable_receiver_ignores_a_static_import_homonym ===
// imports: static java.lang.String.valueOf
class InputPreferVarCallOnAnUnresolvableReceiverIgnoresAStaticImportHomonymSliceViolation {
	void m() {
		final String foreign = Registry.valueOf(1);
		final var imported = valueOf(2);
		System.out.println(foreign + imported);
	}
}
// === end ===

// === case: diamond_on_chain_receiver ===
// imports: java.util.List
class InputPreferVarDiamondOnChainReceiverSliceViolation {
	static class Holder<T extends Number> {
		List<String> names() {
			return List.of();
		}
	}

	void m() {
		final var values = new Holder<>().names();
		System.out.println(values);
	}
}
// === end ===

// === case: exact_call_on_a_cast_receiver_converts ===
// imports: java.util.List
class InputPreferVarExactCallOnACastReceiverConvertsSliceViolation {
	static class Holder {
		List<String> names() {
			return List.of();
		}
	}

	void m(Object source) {
		final var names = ((Holder) source).names();
		System.out.println(names);
	}
}
// === end ===

// === case: exact_call_on_a_written_type_receiver_converts ===
// imports: java.util.List
class InputPreferVarExactCallOnAWrittenTypeReceiverConvertsSliceViolation {
	static class Holder {
		List<String> names() {
			return List.of();
		}
	}

	void m(Holder holder) {
		final var names = holder.names();
		System.out.println(names);
	}
}
// === end ===

// === case: explicit_array_creation_used_as_a_receiver_converts ===
class InputPreferVarExplicitArrayCreationUsedAsAReceiverConvertsSliceViolation {
	void m() {
		final var copy = new int[]{1, 2}.clone();
		final var row = new int[][]{{1}}[0];
		final var names = new String[]{"a"}.clone();
		System.out.println(copy.length + row.length + names.length);
	}
}
// === end ===

// === case: explicit_array_creation_used_as_a_receiver_on_a_later_line_converts ===
class InputPreferVarExplicitArrayCreationUsedAsAReceiverOnALaterLineConvertsSliceViolation {
	void m() {
		final var split = new int[]{1, 2}
				.clone();
		final var wrapped = new int[]{
			1, 2
		}.clone();
		System.out.println(split.length + wrapped.length);
	}
}
// === end ===

// === case: for_loop_init_reference_type_on_a_typed_receiver ===
// imports: java.util.Iterator
// imports: java.util.List
class InputPreferVarForLoopInitReferenceTypeOnATypedReceiverSliceViolation {
	void m(List<String> list) {
		for (var it = list.iterator(); it.hasNext(); )
			System.out.println(it.next());
	}
}
// === end ===

// === case: for_loop_init_reference_type_on_a_var_receiver_is_not_resolvable ===
// imports: java.util.Iterator
// imports: java.util.List
class InputPreferVarForLoopInitReferenceTypeOnAVarReceiverIsNotResolvableSliceViolation {
	void m() {
		final var list = List.of("a", "b");
		for (Iterator<String> it = list.iterator(); it.hasNext(); )
			System.out.println(it.next());
	}
}
// === end ===

// === case: inner_class_of_a_generic_class_read_through_a_raw_receiver_warns ===
class InputPreferVarInnerClassOfAGenericClassReadThroughARawReceiverWarnsSliceViolation {
	static class Outer<T> {
		final class Inner {
			T value() {
				return null;
			}
		}

		Inner field = new Inner();

		Inner inner() {
			return new Inner();
		}

		void m(Outer raw) {
			final Inner called = raw.inner();
			final Inner read = raw.field;
			final Inner created = raw.new Inner();
			System.out.println(called.value());
			System.out.println(read.value());
			System.out.println(created.value());
		}
	}
}
// === end ===

// === case: overload_selection_changes_on_a_method_with_a_receiver_parameter_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarOverloadSelectionChangesOnAMethodWithAReceiverParameterWarnsSliceViolation {
	static class Taker {
		void m() {
			final List<String> items = new ArrayList<>();
			System.out.println(take(items));
		}

		String take(List<String> values) {
			return "List";
		}

		String take(Taker this, ArrayList<String> values) {
			return "ArrayList";
		}
	}
}
// === end ===

// === case: overload_selection_climbs_a_receiver_chain_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarOverloadSelectionClimbsAReceiverChainWarnsSliceViolation {
	static void take(ArrayList<String> values) {
	}

	static void take(List<String> values) {
	}

	void m() {
		final List<String> items = new ArrayList<>();
		take(items.subList(0, 1));
	}
}
// === end ===

// === case: overload_selection_climbs_a_wrapper_used_as_receiver_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarOverloadSelectionClimbsAWrapperUsedAsReceiverWarnsSliceViolation {
	static <T> T same(T value) {
		return value;
	}

	static void take(ArrayList<String> values) {
	}

	static void take(List<String> values) {
	}

	void m() {
		final List<String> items = new ArrayList<>();
		take(same(items).subList(0, 1));
	}
}
// === end ===

// === case: overload_selection_ignores_a_foreign_receiver_after_a_ternary_still_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarOverloadSelectionIgnoresAForeignReceiverAfterATernarySliceViolation {
	static class Sink {
		void take(ArrayList<String> values) {
		}

		void take(List<String> values) {
		}
	}

	final Sink sink = new Sink();

	void m(boolean flag) {
		final List<String> items = new ArrayList<>();
		sink.take(flag ? items : null);
	}
}
// === end ===

// === case: overload_selection_ignores_a_foreign_receiver_still_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
// imports: java.util.Map
class InputPreferVarOverloadSelectionIgnoresAForeignReceiverSliceViolation {
	static void take(ArrayList<String> values) {
		System.out.println(values);
	}

	static void take(List<String> values) {
		System.out.println(values);
	}

	void m(Map<String, String> other) {
		final List<String> items = new ArrayList<>();
		System.out.println(other.getOrDefault("k", "v") + items.size());
	}
}
// === end ===

// === case: overload_selection_ignores_a_same_file_homonym_of_a_foreign_receiver_call ===
// imports: java.util.ArrayList
// imports: java.util.List
// imports: java.util.Map
class InputPreferVarOverloadSelectionIgnoresASameFileHomonymOfAForeignReceiverCallSliceViolation {
	static ArrayList<String> get(String key) {
		return new ArrayList<>();
	}

	static void take(ArrayList<String> values) {
		System.out.println(values);
	}

	static void take(List<String> values) {
		System.out.println(values);
	}

	void m(Map<String, List<String>> other) {
		final var values = other.get("k");
		take(values);
		final List<String> own = get("k");
		take(own);
	}
}
// === end ===

// === case: overload_selection_through_a_covariant_receiver_chain_warns ===
class InputPreferVarOverloadSelectionThroughACovariantReceiverChainWarnsSliceViolation {
	static class Base {
		Base self() {
			return this;
		}
	}

	static class Derived extends Base {
		@Override
		Derived self() {
			return this;
		}
	}

	static Derived create() {
		return new Derived();
	}

	static String pass(Base value) {
		return "Base";
	}

	static String pass(Derived value) {
		return "Derived";
	}

	void m() {
		final Base item = create();
		System.out.println(pass(item.self()));
	}
}
// === end ===

// === case: overload_selection_through_a_foreign_receiver_wrapper_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarOverloadSelectionThroughAForeignReceiverWrapperWarnsSliceViolation {
	static class Holder {
		<T> T same(T value) {
			return value;
		}
	}

	static final Holder HOLDER = new Holder();

	static void take(ArrayList<String> values) {
	}

	static void take(List<String> values) {
	}

	void m() {
		final List<String> items = new ArrayList<>();
		take(HOLDER.same(items));
	}
}
// === end ===

// === case: primitive_array_field_of_an_unresolvable_receiver_warns ===
class InputPreferVarPrimitiveArrayFieldOfAnUnresolvableReceiverWarnsSliceViolation {
	void m(Holder holder) {
		final int[] values = holder.values;
		System.out.println(values.length);
	}
}
// === end ===

// === case: raw_receiver_member_reads_its_erasure_warns ===
// imports: java.util.List
class InputPreferVarRawReceiverMemberReadsItsErasureWarnsSliceViolation {
	static class Base<T> {
		List<String> field;

		String name() {
			return "";
		}

		List<String> names() {
			return null;
		}

		<U> List<String> wrap(U value) {
			System.out.println(value);
			return null;
		}
	}

	void parameterized(Base<Integer> base) {
		final var names = base.names();
		final var field = base.field;
		final var wrapped = base.wrap(1);
		System.out.println(names);
		System.out.println(field);
		System.out.println(wrapped);
	}

	void raw(Base base) {
		final List<String> names = base.names();
		final List<String> field = base.field;
		final List<String> wrapped = base.wrap(1);
		final var name = base.name();
		System.out.println(names);
		System.out.println(field);
		System.out.println(wrapped);
		System.out.println(name);
	}

	void wildcard(Base<?> base) {
		final var names = base.names();
		final var field = base.field;
		System.out.println(names);
		System.out.println(field);
	}
}
// === end ===

// === case: receiver_and_argument_warn_once ===
// imports: java.util.ArrayList
// imports: java.util.Collection
class InputPreferVarReceiverAndArgumentWarnOnceSliceViolation {
	static void take(ArrayList<Integer> values) {
	}

	static void take(Collection<Integer> values) {
	}

	void m() {
		final Collection<Integer> ids = new ArrayList<>();
		System.out.println(ids.remove(1));
		take(ids);
	}
}
// === end ===

// === case: receiver_call_beside_a_same_named_field_warns ===
class InputPreferVarReceiverCallBesideASameNamedFieldWarnsSliceViolation {
	static class Base {
		String label() {
			return "base";
		}
	}

	static class Derived extends Base {
		String label = "derived";
	}

	static Derived create() {
		return new Derived();
	}

	void m() {
		final Base item = create();
		System.out.println(item.label());
	}
}
// === end ===

// === case: receiver_call_on_a_field_read_through_it_warns ===
class InputPreferVarReceiverCallOnAFieldReadThroughItWarnsSliceViolation {
	static class Base {
		Base next;

		String use(Object value) {
			return "Object";
		}
	}

	static class Derived extends Base {
		String use(String value) {
			return "String";
		}
	}

	static Derived create() {
		return new Derived();
	}

	void m() {
		final Base item = create();
		System.out.println(item.next.use("x"));
	}
}
// === end ===

// === case: receiver_cast_warns ===
// imports: java.util.ArrayList
// imports: java.util.Collection
class InputPreferVarReceiverCastWarnsSliceViolation {
	void m() {
		final Collection<Integer> ids = new ArrayList<>();
		System.out.println(((Collection<Integer>) ids).remove(1));
	}
}
// === end ===

// === case: receiver_chained_call_on_a_covariant_override_warns ===
class InputPreferVarReceiverChainedCallOnACovariantOverrideWarnsSliceViolation {
	static class Base {
		Base self() {
			return this;
		}

		String take(Object value) {
			return "Object";
		}
	}

	static class Derived extends Base {
		@Override
		Derived self() {
			return this;
		}

		String take(String value) {
			return "String";
		}
	}

	static Derived create() {
		return new Derived();
	}

	void m() {
		final Base item = create();
		System.out.println(item.self().take("x"));
	}
}
// === end ===

// === case: receiver_chained_call_through_a_wrapper_warns ===
// imports: java.util.ArrayList
// imports: java.util.Collection
// imports: java.util.Optional
class InputPreferVarReceiverChainedCallThroughAWrapperWarnsSliceViolation {
	void m() {
		final Collection<Integer> ids = new ArrayList<>();
		System.out.println(Optional.of(ids).get().remove(1));
	}
}
// === end ===

// === case: receiver_chained_call_without_a_new_overload_warns ===
class InputPreferVarReceiverChainedCallWithoutANewOverloadWarnsSliceViolation {
	static class Base {
		Base self() {
			return this;
		}

		String use(Object value) {
			return "Base";
		}
	}

	static class Derived extends Base {
		@Override
		Derived self() {
			return this;
		}

		@Override
		String use(Object value) {
			return "Derived";
		}
	}

	static Derived create() {
		return new Derived();
	}

	void m() {
		final Base item = create();
		System.out.println(item.self().use("x"));
	}
}
// === end ===

// === case: receiver_classpath_class_new_overload_warns ===
// imports: java.sql.Timestamp
// imports: java.util.Date
class InputPreferVarReceiverClasspathClassNewOverloadWarnsSliceViolation {
	static Timestamp create() {
		return new Timestamp(0);
	}

	void m(Timestamp other) {
		final Date stamp = create();
		System.out.println(stamp.compareTo(other));
	}
}
// === end ===

// === case: receiver_classpath_class_override_warns ===
// imports: java.sql.Timestamp
// imports: java.util.Date
class InputPreferVarReceiverClasspathClassOverrideWarnsSliceViolation {
	static Timestamp create() {
		return new Timestamp(0);
	}

	void m() {
		final Date stamp = create();
		System.out.println(stamp.getTime());
	}
}
// === end ===

// === case: receiver_collection_add_warns ===
// imports: java.util.ArrayList
// imports: java.util.Collection
class InputPreferVarReceiverCollectionAddWarnsSliceViolation {
	void m() {
		final Collection<Integer> ids = new ArrayList<>();
		System.out.println(ids.add(1));
	}
}
// === end ===

// === case: receiver_collection_remove_int_warns ===
// imports: java.util.ArrayList
// imports: java.util.Collection
class InputPreferVarReceiverCollectionRemoveIntWarnsSliceViolation {
	void m() {
		final Collection<Integer> ids = new ArrayList<>();
		System.out.println(ids.remove(1));
	}
}
// === end ===

// === case: receiver_declared_type_with_an_unresolvable_supertype_warns ===
class InputPreferVarReceiverDeclaredTypeWithAnUnresolvableSupertypeWarnsSliceViolation {
	static class Base extends MissingBase {
		String use(Object value) {
			return "Object";
		}
	}

	static class Derived extends Base {
		String use(String value) {
			return "String";
		}
	}

	static Derived create() {
		return new Derived();
	}

	void m() {
		final Base item = create();
		System.out.println(item.use("x"));
	}
}
// === end ===

// === case: receiver_default_method_override_warns ===
// imports: java.util.ArrayList
// imports: java.util.Collection
class InputPreferVarReceiverDefaultMethodOverrideWarnsSliceViolation {
	void m() {
		final Collection<Integer> ids = new ArrayList<>();
		System.out.println(ids.removeIf(id -> id > 1));
	}
}
// === end ===

// === case: receiver_deque_remove_int_warns ===
// imports: java.util.Deque
// imports: java.util.LinkedList
class InputPreferVarReceiverDequeRemoveIntWarnsSliceViolation {
	void m() {
		final Deque<Integer> pending = new LinkedList<>();
		System.out.println(pending.remove(1));
	}
}
// === end ===

// === case: receiver_deque_remove_without_arguments_warns ===
// imports: java.util.Deque
// imports: java.util.LinkedList
class InputPreferVarReceiverDequeRemoveWithoutArgumentsWarnsSliceViolation {
	void m() {
		final Deque<Integer> pending = new LinkedList<>();
		System.out.println(pending.remove());
	}
}
// === end ===

// === case: receiver_every_chained_call_counts_warns ===
class InputPreferVarReceiverEveryChainedCallCountsWarnsSliceViolation {
	static class Base {
		Base self() {
			return this;
		}

		String use(Object value) {
			return "Object";
		}
	}

	static class Derived extends Base {
		String use(String value) {
			return "String";
		}
	}

	static Derived create() {
		return new Derived();
	}

	void m() {
		final Base item = create();
		System.out.println(item.self().use("x"));
	}
}
// === end ===

// === case: receiver_field_hiding_on_write_warns ===
class InputPreferVarReceiverFieldHidingOnWriteWarnsSliceViolation {
	static class Base {
		String name = "base";
	}

	static class Derived extends Base {
		String name = "derived";
	}

	static Derived create() {
		return new Derived();
	}

	void m() {
		final Base item = create();
		item.name = "x";
	}
}
// === end ===