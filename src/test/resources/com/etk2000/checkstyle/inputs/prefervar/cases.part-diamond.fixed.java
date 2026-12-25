// === case: conditional_diamond_whose_class_cannot_take_the_declared_arguments_warns ===
// imports: java.util.function.Function
class InputPreferVarConditionalDiamondWhoseClassCannotTakeTheDeclaredArgumentsWarnsSliceViolation {
	static class MyFunc<T> implements Function<T, Integer> {
		@Override
		public Integer apply(T value) {
			return 0;
		}
	}

	static class MyPair<A> extends Src<A, Integer> {
	}

	static class Src<A, B> implements AutoCloseable {
		@Override
		public void close() {
		}
	}

	void m(boolean flag, int key) {
		final Function<String, Integer> everyArmTernary = flag ? new MyFunc<>() : new MyFunc<>();
		final Function<String, Integer> everyArmSwitch = switch (key) {
			default -> new MyFunc<>();
		};
		final Src<String, Integer> firstArmCannotTake = flag ? new MyPair<>() : new Src<>();
		final Src<String, Integer> secondArmCannotTake = flag ? new Src<>() : new MyPair<>();
		final Src<String, Integer> switchArmCannotTake = switch (key) {
			case 1 -> new Src<>();
			default -> new MyPair<>();
		};
		final Src<String, Integer> nestedArmCannotTake = flag ? new Src<>() : key == 1 ? new Src<>() : new MyPair<>();
		final Function<String, Integer> qualifiedArmCannotTake = flag ? new MyFunc<>() : new MyFunc<>();
		System.out.println(everyArmTernary);
		System.out.println(everyArmSwitch);
		System.out.println(firstArmCannotTake);
		System.out.println(secondArmCannotTake);
		System.out.println(switchArmCannotTake);
		System.out.println(nestedArmCannotTake);
		System.out.println(qualifiedArmCannotTake);
	}
}
// === end ===

// === case: diamond_annotation_ending_in_var ===
// imports: java.util.ArrayList
class InputPreferVarDiamondAnnotationEndingInVarSliceViolation {
	@interface Autovar {}

	void m() {
		@Autovar
		final var x = new ArrayList<>();
	}
}
// === end ===

// === case: diamond_annotation_equal_sign ===
// imports: java.util.ArrayList
class InputPreferVarDiamondAnnotationEqualSignSliceViolation {
	void m() {
		@SuppressWarnings("unchecked")
		final var x = new ArrayList<>();
	}
}
// === end ===

// === case: diamond_single_object_arg_with_whitespace ===
// imports: java.util.ArrayList
class InputPreferVarDiamondSingleObjectArgWithWhitespaceSliceViolation {
	void m() {
		final var a = new ArrayList<>();
	}
}
// === end ===

// === case: diamond_switch_expression_all_arms ===
// imports: java.util.ArrayList
// imports: java.util.LinkedList
// imports: java.util.List
class InputPreferVarDiamondSwitchExpressionAllArmsSliceViolation {
	void m(int key) {
		final List<String> values = switch (key) {
			case 1 -> new ArrayList<>();
			default -> new LinkedList<>();
		};
		System.out.println(values);
	}
}
// === end ===

// === case: diamond_switch_expression_all_arms_exact ===
// imports: java.util.ArrayList
class InputPreferVarDiamondSwitchExpressionAllArmsExactSliceViolation {
	void m(int key) {
		final var values = switch (key) {
			case 1 -> new ArrayList<String>();
			default -> new ArrayList<String>(16);
		};
		System.out.println(values);
	}
}
// === end ===

// === case: diamond_ternary_arm_is_switch ===
// imports: java.util.ArrayList
// imports: java.util.LinkedList
// imports: java.util.List
class InputPreferVarDiamondTernaryArmIsSwitchSliceViolation {
	void m(boolean flag, int key) {
		final List<String> values = flag ? switch (key) {
			case 1 -> new ArrayList<>();
			default -> new LinkedList<>();
		} : new ArrayList<>();
		System.out.println(values);
	}
}
// === end ===

// === case: diamond_ternary_arm_is_switch_exact ===
// imports: java.util.ArrayList
class InputPreferVarDiamondTernaryArmIsSwitchExactSliceViolation {
	void m(boolean flag, int key) {
		final var values = flag ? switch (key) {
			case 1 -> new ArrayList<String>();
			default -> new ArrayList<String>(16);
		} : new ArrayList<String>();
		System.out.println(values);
	}
}
// === end ===

// === case: diamond_ternary_nested_all_arms_exact ===
// imports: java.util.ArrayList
class InputPreferVarDiamondTernaryNestedAllArmsExactSliceViolation {
	void m(boolean useArray, boolean useLinked) {
		final var values =
				useArray ? new ArrayList<String>() : useLinked ? new ArrayList<String>(16) : new ArrayList<String>();
		System.out.println(values);
	}
}
// === end ===

// === case: diamond_ternary_nested_true_arm_exact ===
// imports: java.util.ArrayList
class InputPreferVarDiamondTernaryNestedTrueArmExactSliceViolation {
	void m(boolean useArray, boolean useLinked) {
		final var values =
				useArray ? useLinked ? new ArrayList<String>(16) : new ArrayList<String>() : new ArrayList<String>();
		System.out.println(values);
	}
}
// === end ===

// === case: diamond_three_object_args ===
class InputPreferVarDiamondThreeObjectArgsSliceViolation {
	static class Triple<A, B, C> {}

	void m() {
		final var t = new Triple<>();
	}
}
// === end ===

// === case: diamond_var_in_variable_name ===
// imports: java.util.ArrayList
class InputPreferVarDiamondVarInVariableNameSliceViolation {
	void m() {
		final var myvar = new ArrayList<>();
	}
}
// === end ===

// === case: qualified_class_and_qualified_object_with_constructor_arguments ===
// imports: java.util.concurrent.ArrayBlockingQueue
class InputPreferVarQualifiedClassAndQualifiedObjectWithConstructorArgumentsSliceViolation {
	void m() {
		final var qualifiedClass = new ArrayBlockingQueue<>(4);
		final var qualifiedObject = new ArrayBlockingQueue<>(4);
	}
}
// === end ===

// === case: qualified_new_resolvable_diamond ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarQualifiedNewResolvableDiamondSliceViolation {
	void m() {
		final List<String> names = new ArrayList<>();
		System.out.println(names);
	}
}
// === end ===

// === case: qualified_new_resolvable_diamond_exact ===
// imports: java.util.ArrayList
class InputPreferVarQualifiedNewResolvableDiamondExactSliceViolation {
	void m() {
		final var names = new ArrayList<String>();
		System.out.println(names);
	}
}
// === end ===