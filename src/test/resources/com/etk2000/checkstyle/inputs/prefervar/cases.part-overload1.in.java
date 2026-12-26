package com.etk2000.checkstyle.inputs.prefervar;

// === case: overload_selection_changes_from_an_enclosing_class_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarOverloadSelectionChangesFromAnEnclosingClassSliceViolation {
	static class Inner {
		void m() {
			final List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
			take(items);
		}
	}

	static void take(ArrayList<String> values) {
		System.out.println(values);
	}

	static void take(List<String> values) {
		System.out.println(values);
	}
}
// === end ===

// === case: overload_selection_changes_in_a_nested_anonymous_class_body_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
interface InputPreferVarOverloadSelectionNestedAnonymousSource {
	void run();

	default void take(ArrayList<String> values) {
		System.out.println(values);
	}

	default void take(List<String> values) {
		System.out.println(values);
	}
}

class InputPreferVarOverloadSelectionChangesInANestedAnonymousClassBodyWarnsSliceViolation {
	void m() {
		new InputPreferVarOverloadSelectionNestedAnonymousSource() {
			@Override
			public void run() {
				new Object() {
					void inner() {
						final List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
						take(items);
					}
				}.inner();
			}
		}.run();
	}
}
// === end ===

// === case: overload_selection_changes_in_an_anonymous_class_body_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
abstract class InputPreferVarOverloadSelectionAnonymousSink {
	abstract void run();

	void take(ArrayList<String> values) {
		System.out.println(values);
	}

	void take(Object value) {
		System.out.println(value);
	}
}

class InputPreferVarOverloadSelectionChangesInAnAnonymousClassBodyWarnsSliceViolation {
	void m() {
		new InputPreferVarOverloadSelectionAnonymousSink() {
			@Override
			void run() {
				final List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
				take(items);
			}
		}.run();
	}
}
// === end ===

// === case: overload_selection_changes_in_an_enum_constant_body_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
interface InputPreferVarOverloadSelectionEnumConstantSource {
	default void take(ArrayList<String> values) {
		System.out.println(values);
	}

	default void take(List<String> values) {
		System.out.println(values);
	}
}

enum InputPreferVarOverloadSelectionChangesInAnEnumConstantBodyWarnsSliceViolation implements InputPreferVarOverloadSelectionEnumConstantSource {
	FIRST {
		@Override
		void run() {
			final List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
			take(items);
		}
	};

	abstract void run();
}
// === end ===

// === case: overload_selection_changes_on_a_classpath_array_warns ===
// imports: java.io.BufferedReader
// imports: java.io.Closeable
class InputPreferVarOverloadSelectionChangesOnAClasspathArrayWarnsSliceViolation {
	static BufferedReader[] create() {
		return new BufferedReader[0];
	}

	static String take(BufferedReader[] value) {
		return "BufferedReaders";
	}

	static String take(Closeable[] value) {
		return "Closeables";
	}

	void m() {
		final Closeable[] value = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(take(value));
	}
}
// === end ===

// === case: overload_selection_changes_on_a_compact_canonical_constructor_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarOverloadSelectionChangesOnACompactCanonicalConstructorWarnsSliceViolation {
	record Sink(ArrayList<String> values) {
		Sink {
			System.out.println(values);
		}

		Sink(List<String> values) {
			this(new ArrayList<>(values));
		}
	}

	void m() {
		final List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(new Sink(items));
	}
}
// === end ===

// === case: overload_selection_changes_on_a_constructor_argument_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarOverloadSelectionChangesOnAConstructorArgumentSliceViolation {
	static class Sink {
		Sink(ArrayList<String> values) {
		}

		Sink(List<String> values) {
		}
	}

	void m() {
		final List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(new Sink(items));
	}
}
// === end ===

// === case: overload_selection_changes_on_a_constructor_type_variable_bound_warns ===
class InputPreferVarOverloadSelectionChangesOnAConstructorTypeVariableBoundWarnsSliceViolation {
	static class Shape {
	}

	static class Circle extends Shape {
	}

	static class Sink {
		Sink(Shape value) {
		}

		<T extends Circle> Sink(T value) {
		}
	}

	static Circle create() {
		return new Circle();
	}

	void m() {
		final Shape value = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(new Sink(value));
	}
}
// === end ===

// === case: overload_selection_changes_on_a_local_class_constructor_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarOverloadSelectionChangesOnALocalClassConstructorWarnsSliceViolation {
	void m(boolean flag) {
		class LocalSink {
			LocalSink(ArrayList<String> values) {
			}

			LocalSink(List<String> values) {
			}
		}

		final List<String> value = flag ? new ArrayList<>() : new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(new LocalSink(value));
	}
}
// === end ===

// === case: overload_selection_changes_on_a_method_type_variable_bound_warns ===
class InputPreferVarOverloadSelectionChangesOnAMethodTypeVariableBoundWarnsSliceViolation {
	static class Shape {
	}

	static class Circle extends Shape {
	}

	static Circle create() {
		return new Circle();
	}

	static String take(Shape value) {
		return "Shape";
	}

	static <T extends Circle> String take(T value) {
		return "T";
	}

	void m() {
		final Shape value = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(take(value));
	}
}
// === end ===

// === case: overload_selection_changes_on_a_parameter_of_fewer_dimensions_warns ===
// imports: java.io.Closeable
class InputPreferVarOverloadSelectionChangesOnAParameterOfFewerDimensionsWarnsSliceViolation {
	static class FooStream implements Closeable {
		@Override
		public void close() {
		}
	}

	static FooStream[][] create() {
		return new FooStream[0][];
	}

	static String take(Closeable[][] value) {
		return "Closeabless";
	}

	static String take(Object[] value) {
		return "Objects";
	}

	void m() {
		final Object[] value = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(take(value));
	}
}
// === end ===

// === case: overload_selection_changes_on_a_qualified_constructor_name_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarOverloadSelectionChangesOnAQualifiedConstructorNameWarnsSliceViolation {
	static class Outer {
		static class Sink {
			Sink(ArrayList<String> values) {
			}

			Sink(List<String> values) {
			}
		}
	}

	void m() {
		final List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(new Outer.Sink(items));
	}
}
// === end ===

// === case: overload_selection_changes_on_a_qualified_super_constructor_call_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarOverloadSelectionChangesOnAQualifiedSuperConstructorCallWarnsSliceViolation {
	static class Outer {
		static class Base {
			Base(ArrayList<String> values) {
			}

			Base(List<String> values) {
			}
		}
	}

	void m() {
		final List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		class Sink extends Outer.Base {
			Sink() {
				super(items);
			}
		}

		System.out.println(new Sink());
	}
}
// === end ===

// === case: overload_selection_changes_on_a_qualified_this_call_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarOverloadSelectionChangesOnAQualifiedThisCallWarnsSliceViolation {
	static class Outer {
		class Inner {
			void m() {
				final List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
				Outer.this.take(items);
			}
		}

		void take(ArrayList<String> values) {
			System.out.println(values);
		}

		void take(List<String> values) {
			System.out.println(values);
		}
	}
}
// === end ===

// === case: overload_selection_changes_on_a_record_canonical_constructor_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarOverloadSelectionChangesOnARecordCanonicalConstructorWarnsSliceViolation {
	record Sink(ArrayList<String> values) {
		Sink(List<String> values) {
			this(new ArrayList<>(values));
		}
	}

	void m() {
		final List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(new Sink(items));
	}
}
// === end ===

// === case: overload_selection_changes_on_a_super_constructor_call_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarOverloadSelectionChangesOnASuperConstructorCallWarnsSliceViolation {
	static class Base {
		Base(ArrayList<String> values) {
		}

		Base(List<String> values) {
		}
	}

	void m() {
		final List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		class Sink extends Base {
			Sink() {
				super(items);
			}
		}

		System.out.println(new Sink());
	}
}
// === end ===

// === case: overload_selection_changes_on_a_super_qualified_call_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarOverloadSelectionSuperQualifiedBase {
	void take(ArrayList<String> values) {
		System.out.println(values);
	}

	void take(List<String> values) {
		System.out.println(values);
	}
}

class InputPreferVarOverloadSelectionChangesOnASuperQualifiedCallSliceViolation extends InputPreferVarOverloadSelectionSuperQualifiedBase {
	void m() {
		final List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		super.take(items);
	}
}
// === end ===

// === case: overload_selection_changes_on_a_this_constructor_call_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarOverloadSelectionChangesOnAThisConstructorCallWarnsSliceViolation {
	void m() {
		final List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		class Sink {
			Sink() {
				this(items);
			}

			Sink(ArrayList<String> values) {
			}

			Sink(List<String> values) {
			}
		}

		System.out.println(new Sink());
	}
}
// === end ===

// === case: overload_selection_changes_on_an_enclosing_type_qualified_call_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarOverloadSelectionChangesOnAnEnclosingTypeQualifiedCallWarnsSliceViolation {
	static class Outer {
		static class Inner {
			void m() {
				final List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
				Outer.take(items);
			}
		}

		static void take(ArrayList<String> values) {
			System.out.println(values);
		}

		static void take(List<String> values) {
			System.out.println(values);
		}
	}
}
// === end ===

// === case: overload_selection_changes_on_an_interface_super_call_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
interface InputPreferVarOverloadSelectionInterfaceSuperSource {
	default void take(ArrayList<String> values) {
		System.out.println(values);
	}

	default void take(List<String> values) {
		System.out.println(values);
	}
}

class InputPreferVarOverloadSelectionChangesOnAnInterfaceSuperCallWarnsSliceViolation implements InputPreferVarOverloadSelectionInterfaceSuperSource {
	void m() {
		final List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		InputPreferVarOverloadSelectionInterfaceSuperSource.super.take(items);
	}
}
// === end ===

// === case: overload_selection_changes_under_var_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarOverloadSelectionChangesUnderVarSliceViolation {
	static void take(ArrayList<String> values) {
		System.out.println(values);
	}

	static void take(List<String> values) {
		System.out.println(values);
	}

	void m() {
		final List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		take(items);
	}
}
// === end ===

// === case: overload_selection_changes_via_an_inherited_overload_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarOverloadInheritedBase {
	static void take(ArrayList<String> values) {
		System.out.println(values);
	}
}

class InputPreferVarOverloadSelectionChangesViaAnInheritedOverloadSliceViolation extends InputPreferVarOverloadInheritedBase {
	static void take(List<String> values) {
		System.out.println(values);
	}

	void m() {
		final List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		take(items);
	}
}
// === end ===

// === case: overload_selection_changes_with_qualified_types_warns ===
class InputPreferVarOverloadSelectionChangesWithQualifiedTypesSliceViolation {
	static void take(java.util.ArrayList<String> values) {
		System.out.println(values);
	}

	static void take(java.util.List<String> values) {
		System.out.println(values);
	}

	void m() {
		final java.util.List<String> items = new java.util.ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		take(items);
	}
}
// === end ===

// === case: overload_selection_differs_at_a_later_argument_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarOverloadSelectionDiffersAtALaterArgumentSliceViolation {
	static void take(int count, ArrayList<String> values) {
		System.out.println(count + values.size());
	}

	static void take(int count, List<String> values) {
		System.out.println(count + values.size());
	}

	void m() {
		final List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		take(1, items);
	}
}
// === end ===

// === case: overload_selection_does_not_climb_a_lambda_body_still_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
// imports: java.util.function.Supplier
class InputPreferVarOverloadSelectionDoesNotClimbALambdaBodySliceViolation {
	static void supply(Supplier<List<String>> source) {
		source.get();
	}

	void m() {
		final List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		supply(() -> items);
	}
}
// === end ===

// === case: overload_selection_does_not_climb_a_switch_expression_arm_still_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarOverloadSelectionDoesNotClimbASwitchExpressionArmSliceViolation {
	static void take(ArrayList<String> values) {
	}

	static void take(List<String> values) {
	}

	void m(int key) {
		final List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		take(switch (key) {
			case 1 -> items;
			default -> null;
		});
	}
}
// === end ===

// === case: overload_selection_ignores_a_classpath_super_constructor_still_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarOverloadSelectionIgnoresAClasspathSuperConstructorSliceViolation {
	void m() {
		final List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		class Sink extends ArrayList<String> {
			Sink() {
				super(items);
			}
		}

		System.out.println(new Sink());
	}
}
// === end ===

// === case: overload_selection_ignores_a_different_arity_still_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarOverloadSelectionIgnoresADifferentAritySliceViolation {
	static void take(List<String> values) {
		System.out.println(values);
	}

	static void take(ArrayList<String> values, int count) {
		System.out.println(count + values.size());
	}

	void m() {
		final List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		take(items);
	}
}
// === end ===

// === case: overload_selection_ignores_a_nested_parameter_of_the_same_name_still_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarNestedParameterShadowSliceViolation {
	static void take(ArrayList<String> values) {
		System.out.println(values);
	}

	static void take(List<String> values) {
		System.out.println(values);
	}

	void m() {
		final List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		final Object nested = new Object() {
			void consume(List<String> items) {
				take(items);
			}
		};
		System.out.println(items);
		System.out.println(nested);
	}
}
// === end ===

// === case: overload_selection_ignores_a_record_canonical_constructor_of_a_different_arity_still_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarOverloadSelectionIgnoresARecordCanonicalConstructorOfADifferentAritySliceViolation {
	record Sink(ArrayList<String> values, int size) {
		Sink(List<String> values) {
			this(new ArrayList<>(values), values.size());
		}
	}

	void m() {
		final List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(new Sink(items));
	}
}
// === end ===

// === case: overload_selection_ignores_a_sibling_block_use_still_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarOverloadSelectionIgnoresASiblingBlockUseSliceViolation {
	static void take(ArrayList<String> values) {
		System.out.println(values);
	}

	static void take(List<String> values) {
		System.out.println(values);
	}

	void m(boolean flag) {
		if (flag) {
			final List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
			take(items);
		}
		final List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(items);
	}
}
// === end ===

// === case: overload_selection_ignores_a_ternary_condition_still_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarOverloadSelectionIgnoresATernaryConditionSliceViolation {
	static boolean isReady(List<String> values) {
		return values.isEmpty();
	}

	static void take(ArrayList<String> values) {
	}

	static void take(List<String> values) {
	}

	void m(List<String> fallback) {
		final List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		take(isReady(items) ? fallback : fallback);
	}
}
// === end ===

// === case: overload_selection_ignores_a_this_constructor_of_a_different_arity_still_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarOverloadSelectionIgnoresAThisConstructorOfADifferentAritySliceViolation {
	void m() {
		final List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		class Sink {
			Sink() {
				this(items);
			}

			Sink(List<String> values) {
			}

			Sink(ArrayList<String> values, int limit) {
			}
		}

		System.out.println(new Sink());
	}
}
// === end ===