package com.etk2000.checkstyle.inputs.prefervar;

// === case: overload_selection_ignores_a_varargs_overload_still_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarOverloadSelectionIgnoresAVarargsOverloadSliceViolation {
	static void take(List<String> values) {
		System.out.println(values);
	}

	static void take(ArrayList<String> values, Object... rest) {
		System.out.println(values.size() + rest.length);
	}

	void m() {
		final List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		take(items);
	}
}
// === end ===

// === case: overload_selection_ignores_an_unrelated_same_file_parameter_type_still_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarOverloadSelectionIgnoresAnUnrelatedSameFileParameterTypeSliceViolation {
	static class Bag {
	}

	static void take(Bag values) {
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

// === case: overload_selection_on_a_type_variable_parameter_warns ===
// imports: java.io.Closeable
class InputPreferVarOverloadSelectionOnATypeVariableParameterWarnsSliceViolation {
	static class Box<T> implements Closeable {
		@Override
		public void close() {
		}
	}

	static Box<String> create() {
		return new Box<>();
	}

	static String take(String value) {
		return "String";
	}

	static <T extends Closeable> String take(T value) {
		return "T";
	}

	void m() {
		final Closeable value = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(take(value));
	}
}
// === end ===

// === case: overload_selection_on_an_array_accepting_both_warns ===
// imports: java.io.Closeable
class InputPreferVarOverloadSelectionOnAnArrayAcceptingBothWarnsSliceViolation {
	static class FooStream implements Closeable {
		@Override
		public void close() {
		}
	}

	static FooStream[] create() {
		return new FooStream[0];
	}

	static String take(Closeable[] value) {
		return "Closeables";
	}

	static String take(Object value) {
		return "Object";
	}

	void m() {
		final Closeable[] value = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(take(value));
	}
}
// === end ===

// === case: overload_selection_on_an_unbounded_method_type_variable_warns ===
class InputPreferVarOverloadSelectionOnAnUnboundedMethodTypeVariableWarnsSliceViolation {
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

	static <T> String take(T value) {
		return "T";
	}

	void m() {
		final Shape value = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(take(value));
	}
}
// === end ===

// === case: overload_selection_sees_a_captured_use_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarOverloadSelectionSeesACapturedUseSliceViolation {
	static void take(ArrayList<String> values) {
		System.out.println(values);
	}

	static void take(List<String> values) {
		System.out.println(values);
	}

	void m() {
		final List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		final Runnable task = new Runnable() {
			@Override
			public void run() {
				take(items);
			}
		};
		System.out.println(task);
	}
}
// === end ===

// === case: overload_selection_skips_a_genuinely_unresolvable_parameter_type_still_warns ===
// imports: java.io.Closeable
class InputPreferVarOverloadSelectionSkipsAGenuinelyUnresolvableParameterTypeSliceViolation {
	static class Box<T> implements Closeable {
		@Override
		public void close() {
		}
	}

	static Box<String> create() {
		return new Box<>();
	}

	static String take(Closeable value) {
		return "Closeable";
	}

	static String take(MissingType value) {
		return "MissingType";
	}

	void m() {
		final Closeable value = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(take(value));
	}
}
// === end ===

// === case: overload_selection_through_a_cast_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarOverloadSelectionThroughACastWarnsSliceViolation {
	static void take(ArrayList<String> values) {
	}

	static void take(List<String> values) {
	}

	void m() {
		final List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		take((List<String>) items);
	}
}
// === end ===

// === case: overload_selection_through_a_generic_identity_call_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarOverloadSelectionThroughAGenericIdentityCallWarnsSliceViolation {
	static <T> T same(T value) {
		return value;
	}

	static void take(ArrayList<String> values) {
	}

	static void take(List<String> values) {
	}

	void m() {
		final List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		take(same(items));
	}
}
// === end ===

// === case: overload_selection_through_a_nested_ternary_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarOverloadSelectionThroughANestedTernaryWarnsSliceViolation {
	static void take(ArrayList<String> values) {
	}

	static void take(List<String> values) {
	}

	void m(boolean first, boolean second) {
		final List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		take(first ? null : second ? null : items);
	}
}
// === end ===

// === case: overload_selection_through_a_non_generic_wrapper_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarOverloadSelectionThroughANonGenericWrapperWarnsSliceViolation {
	static void take(ArrayList<String> values) {
	}

	static void take(List<String> values) {
	}

	static List<String> wrap(List<String> values) {
		return values;
	}

	void m() {
		final List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		take(wrap(items));
	}
}
// === end ===

// === case: overload_selection_through_a_parenthesized_argument_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarOverloadSelectionThroughAParenthesizedArgumentWarnsSliceViolation {
	static void take(ArrayList<String> values) {
	}

	static void take(List<String> values) {
	}

	void m() {
		final List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		take((items));
	}
}
// === end ===

// === case: overload_selection_through_a_parenthesized_nested_ternary_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarOverloadSelectionThroughAParenthesizedNestedTernaryWarnsSliceViolation {
	static void take(ArrayList<String> values) {
	}

	static void take(List<String> values) {
	}

	void m(boolean first, boolean second) {
		final List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		take(first ? (second ? items : null) : null);
	}
}
// === end ===

// === case: overload_selection_through_a_parenthesized_ternary_arm_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarOverloadSelectionThroughAParenthesizedTernaryArmWarnsSliceViolation {
	static void take(ArrayList<String> values) {
	}

	static void take(List<String> values) {
	}

	void m(boolean flag) {
		final List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		take(flag ? (items) : null);
	}
}
// === end ===

// === case: overload_selection_through_a_parenthesized_ternary_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarOverloadSelectionThroughAParenthesizedTernaryWarnsSliceViolation {
	static void take(ArrayList<String> values) {
	}

	static void take(List<String> values) {
	}

	void m(boolean flag) {
		final List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		take((flag ? items : null));
	}
}
// === end ===

// === case: overload_selection_through_a_ternary_false_arm_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarOverloadSelectionThroughATernaryFalseArmWarnsSliceViolation {
	static void take(ArrayList<String> values) {
	}

	static void take(List<String> values) {
	}

	void m(boolean flag) {
		final List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		take(flag ? null : items);
	}
}
// === end ===

// === case: overload_selection_through_a_ternary_in_a_lambda_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarOverloadSelectionThroughATernaryInALambdaWarnsSliceViolation {
	static void take(ArrayList<String> values) {
	}

	static void take(List<String> values) {
	}

	void m(boolean flag) {
		final List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		final Runnable task = () -> take(flag ? items : null);
		task.run();
	}
}
// === end ===

// === case: overload_selection_through_a_ternary_in_a_wrapper_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarOverloadSelectionThroughATernaryInAWrapperWarnsSliceViolation {
	static <T> T same(T value) {
		return value;
	}

	static void take(ArrayList<String> values) {
	}

	static void take(List<String> values) {
	}

	void m(boolean flag) {
		final List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		take(same(flag ? items : null));
	}
}
// === end ===

// === case: overload_selection_through_a_ternary_on_a_super_qualified_call_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarOverloadSelectionThroughATernaryOnASuperQualifiedCallWarnsSliceViolation {
	static class Base {
		void take(ArrayList<String> values) {
		}

		void take(List<String> values) {
		}
	}

	static class Child extends Base {
		void m(boolean flag) {
			final List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
			super.take(flag ? items : null);
		}
	}
}
// === end ===

// === case: overload_selection_through_a_ternary_on_a_this_constructor_call_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarOverloadSelectionThroughATernaryOnAThisConstructorCallWarnsSliceViolation {
	void m(boolean flag) {
		final List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		class Sink {
			Sink() {
				this(flag ? items : null);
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

// === case: overload_selection_through_a_ternary_true_arm_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarOverloadSelectionThroughATernaryTrueArmWarnsSliceViolation {
	static void take(ArrayList<String> values) {
	}

	static void take(List<String> values) {
	}

	void m(boolean flag) {
		final List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		take(flag ? items : null);
	}
}
// === end ===

// === case: overload_selection_through_a_ternary_with_a_declared_type_arm_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarOverloadSelectionThroughATernaryWithADeclaredTypeArmWarnsSliceViolation {
	static void take(ArrayList<String> values) {
	}

	static void take(List<String> values) {
	}

	void m(boolean flag, List<String> other) {
		final List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		take(flag ? items : other);
	}
}
// === end ===

// === case: overload_selection_through_a_ternary_with_a_parenthesized_condition_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarOverloadSelectionThroughATernaryWithAParenthesizedConditionWarnsSliceViolation {
	static void take(ArrayList<String> values) {
	}

	static void take(List<String> values) {
	}

	void m(boolean flag) {
		final List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		take((flag) ? items : null);
	}
}
// === end ===

// === case: overload_selection_through_a_wrapper_at_a_later_argument_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarOverloadSelectionThroughAWrapperAtALaterArgumentWarnsSliceViolation {
	static <T> T same(T value) {
		return value;
	}

	static void take(int limit, ArrayList<String> values) {
	}

	static void take(int limit, List<String> values) {
	}

	void m() {
		final List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		take(1, same(items));
	}
}
// === end ===

// === case: overload_selection_through_a_wrapper_in_a_ternary_arm_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarOverloadSelectionThroughAWrapperInATernaryArmWarnsSliceViolation {
	static <T> T same(T value) {
		return value;
	}

	static void take(ArrayList<String> values) {
	}

	static void take(List<String> values) {
	}

	void m(boolean flag) {
		final List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		take(flag ? same(items) : null);
	}
}
// === end ===

// === case: overload_selection_through_a_wrapper_on_a_super_constructor_call_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarOverloadSelectionThroughAWrapperOnASuperConstructorCallWarnsSliceViolation {
	static class Base {
		Base(ArrayList<String> values) {
		}

		Base(List<String> values) {
		}
	}

	static <T> T same(T value) {
		return value;
	}

	void m() {
		final List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		class Sink extends Base {
			Sink() {
				super(same(items));
			}
		}

		System.out.println(new Sink());
	}
}
// === end ===

// === case: overload_selection_through_require_non_null_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
// imports: java.util.Objects
class InputPreferVarOverloadSelectionThroughRequireNonNullWarnsSliceViolation {
	static void take(ArrayList<String> values) {
	}

	static void take(List<String> values) {
	}

	void m() {
		final List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		take(Objects.requireNonNull(items));
	}
}
// === end ===

// === case: overload_selection_through_two_wrappers_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarOverloadSelectionThroughTwoWrappersWarnsSliceViolation {
	static <T> T same(T value) {
		return value;
	}

	static void take(ArrayList<String> values) {
	}

	static void take(List<String> values) {
	}

	void m() {
		final List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		take(same(same(items)));
	}
}
// === end ===

// === case: overload_selection_unchanged_on_a_constructor_argument_still_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarOverloadSelectionUnchangedOnAConstructorArgumentSliceViolation {
	static class Sink {
		Sink(List<String> values) {
		}

		Sink(String value) {
		}
	}

	void m() {
		final List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(new Sink(items));
	}
}
// === end ===

// === case: overload_selection_unchanged_on_a_record_canonical_constructor_still_warns ===
// imports: java.util.ArrayList
// imports: java.util.Collection
// imports: java.util.List
class InputPreferVarOverloadSelectionUnchangedOnARecordCanonicalConstructorSliceViolation {
	record Sink(List<String> values) {
		Sink(Collection<String> values) {
			this(new ArrayList<>(values));
		}
	}

	void m() {
		final List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(new Sink(items));
	}
}
// === end ===

// === case: overload_selection_unchanged_on_a_super_constructor_call_still_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarOverloadSelectionUnchangedOnASuperConstructorCallSliceViolation {
	static class Base {
		Base(List<String> values) {
		}

		Base(String value) {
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

// === case: overload_selection_unchanged_on_a_this_constructor_call_still_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarOverloadSelectionUnchangedOnAThisConstructorCallSliceViolation {
	void m() {
		final List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		class Sink {
			Sink() {
				this(items);
			}

			Sink(List<String> values) {
			}

			Sink(String value) {
			}
		}

		System.out.println(new Sink());
	}
}
// === end ===

// === case: overload_selection_unchanged_through_a_ternary_still_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarOverloadSelectionUnchangedThroughATernarySliceViolation {
	static void take(List<String> values) {
	}

	static void take(String value) {
	}

	void m(boolean flag) {
		final List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		take(flag ? items : null);
	}
}
// === end ===

// === case: overload_selection_unchanged_through_a_wrapper_still_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarOverloadSelectionUnchangedThroughAWrapperSliceViolation {
	static <T> T same(T value) {
		return value;
	}

	static void take(List<String> values) {
	}

	static void take(String value) {
	}

	void m() {
		final List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		take(same(items));
	}
}
// === end ===