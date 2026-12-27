package com.etk2000.checkstyle.inputs.constructorassignmentorder;

// === case: effect_annotated_cast_receiver_warns ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// imports: java.util.Deque
// imports: java.util.List
class InputConstructorAssignEffectAnnotatedCastReceiverSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	int alpha;
	String beta;

	InputConstructorAssignEffectAnnotatedCastReceiverSliceViolation(List<String> items) {
		this.beta = ((@Ann Deque<String>) items).pop();
		this.alpha = items.size(); // violation (warning): Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_assigned_method_ref_moves ===
// imports: java.util.List
// imports: java.util.function.Predicate
class InputConstructorAssignEffectAssignedMethodRefSliceViolation {
	int beta;
	Predicate<String> alpha;

	InputConstructorAssignEffectAssignedMethodRefSliceViolation(List<String> items) {
		this.beta = items.size();
		this.alpha = items::add; // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_binary_argument_moves ===
class InputConstructorAssignEffectBinaryArgumentSliceViolation {
	String alpha, beta;

	InputConstructorAssignEffectBinaryArgumentSliceViolation(int count, String text) {
		this.beta = String.valueOf(count + 1);
		this.alpha = text.trim(); // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_binary_logical_and_argument_moves ===
class InputConstructorAssignEffectBinaryLogicalAndArgumentSliceViolation {
	String alpha, beta;

	InputConstructorAssignEffectBinaryLogicalAndArgumentSliceViolation(boolean done, boolean ready) {
		this.beta = String.valueOf(ready && done);
		this.alpha = String.valueOf(ready); // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_binary_multiply_argument_moves ===
class InputConstructorAssignEffectBinaryMultiplyArgumentSliceViolation {
	String alpha, beta;

	InputConstructorAssignEffectBinaryMultiplyArgumentSliceViolation(int count) {
		this.beta = String.valueOf(count * 2);
		this.alpha = String.valueOf(count); // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_cast_argument_shared_warns ===
// imports: java.util.Collection
// imports: java.util.List
class InputConstructorAssignEffectCastArgumentSharedSliceViolation {
	boolean alpha;
	List<String> beta;

	InputConstructorAssignEffectCastArgumentSharedSliceViolation(Object source) {
		this.beta = List.copyOf((Collection<String>) source);
		this.alpha = source.equals("x"); // violation (warning): Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_cast_array_receiver_warns ===
class InputConstructorAssignEffectCastArrayReceiverSliceViolation {
	static class Sink {
		int touch(Object target) {
			return target.hashCode();
		}
	}

	int alpha, beta;

	InputConstructorAssignEffectCastArrayReceiverSliceViolation(Sink sink, Object data) {
		this.beta = sink.touch(data);
		this.alpha = ((int[]) data)[0]; // violation (warning): Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_cast_field_read_warns ===
class InputConstructorAssignEffectCastFieldReadSliceViolation {
	static class Counter {
		int value;
	}

	static class Sink {
		int touch(Object target) {
			return target.hashCode();
		}
	}

	int alpha, beta;

	InputConstructorAssignEffectCastFieldReadSliceViolation(Sink sink, Object source) {
		this.beta = sink.touch(source);
		this.alpha = ((Counter) source).value; // violation (warning): Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_cast_method_ref_argument_warns ===
// imports: java.util.Deque
// imports: java.util.List
// imports: java.util.Optional
class InputConstructorAssignEffectCastMethodRefArgumentSliceViolation {
	int alpha;
	Optional<Boolean> beta;

	InputConstructorAssignEffectCastMethodRefArgumentSliceViolation(List<String> items) {
		this.beta = Optional.of("x").map(((Deque<String>) items)::offerFirst);
		this.alpha = items.size(); // violation (warning): Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_cast_of_parenthesized_receiver_warns ===
// imports: java.util.Deque
// imports: java.util.List
class InputConstructorAssignEffectCastOfParenthesizedReceiverSliceViolation {
	int alpha;
	String beta;

	InputConstructorAssignEffectCastOfParenthesizedReceiverSliceViolation(List<String> items) {
		this.beta = ((Deque<String>) (items)).pop();
		this.alpha = items.size(); // violation (warning): Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_cast_receiver_disjoint_moves ===
// imports: java.util.Deque
// imports: java.util.List
class InputConstructorAssignEffectCastReceiverDisjointSliceViolation {
	int alpha;
	String beta;

	InputConstructorAssignEffectCastReceiverDisjointSliceViolation(List<String> first, List<String> second) {
		this.beta = ((Deque<String>) first).pop();
		this.alpha = second.size(); // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_cast_receiver_shared_warns ===
// imports: java.util.Deque
// imports: java.util.List
class InputConstructorAssignEffectCastReceiverSharedSliceViolation {
	int alpha;
	String beta;

	InputConstructorAssignEffectCastReceiverSharedSliceViolation(List<String> items) {
		this.beta = ((Deque<String>) items).pop();
		this.alpha = items.size(); // violation (warning): Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_double_cast_receiver_warns ===
// imports: java.util.Deque
// imports: java.util.Queue
class InputConstructorAssignEffectDoubleCastReceiverSliceViolation {
	int alpha;
	String beta;

	InputConstructorAssignEffectDoubleCastReceiverSliceViolation(Object source) {
		this.beta = ((Deque<String>) (Queue<String>) source).pop();
		this.alpha = source.hashCode(); // violation (warning): Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_double_paren_receiver_warns ===
// imports: java.util.List
class InputConstructorAssignEffectDoubleParenReceiverSliceViolation {
	int alpha;
	String beta;

	InputConstructorAssignEffectDoubleParenReceiverSliceViolation(List<String> items) {
		this.beta = ((items)).remove(0);
		this.alpha = items.size(); // violation (warning): Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_intersection_cast_receiver_warns ===
// imports: java.io.Serializable
// imports: java.util.Deque
// imports: java.util.List
class InputConstructorAssignEffectIntersectionCastReceiverSliceViolation {
	int alpha;
	String beta;

	InputConstructorAssignEffectIntersectionCastReceiverSliceViolation(List<String> items) {
		this.beta = ((Deque<String> & Serializable) items).pop();
		this.alpha = items.size(); // violation (warning): Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_lambda_argument_moves ===
// imports: java.util.List
// imports: java.util.Optional
class InputConstructorAssignEffectLambdaArgumentSliceViolation {
	int alpha;
	Optional<String> beta;

	InputConstructorAssignEffectLambdaArgumentSliceViolation(List<String> second) {
		this.beta = Optional.of("x").map(v -> v.repeat(2));
		this.alpha = second.size(); // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_method_ref_argument_disjoint_moves ===
// imports: java.util.List
// imports: java.util.Optional
class InputConstructorAssignEffectMethodRefArgumentDisjointSliceViolation {
	int alpha;
	Optional<Boolean> beta;

	InputConstructorAssignEffectMethodRefArgumentDisjointSliceViolation(List<String> first, List<String> second) {
		this.beta = Optional.of("x").map(first::add);
		this.alpha = second.size(); // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_method_ref_argument_shared_warns ===
// imports: java.util.List
// imports: java.util.Optional
class InputConstructorAssignEffectMethodRefArgumentSharedSliceViolation {
	int alpha;
	Optional<Boolean> beta;

	InputConstructorAssignEffectMethodRefArgumentSharedSliceViolation(List<String> items) {
		this.beta = Optional.of("x").map(items::add);
		this.alpha = items.size(); // violation (warning): Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_nested_ternary_false_arm_receiver_warns ===
// imports: java.util.List
class InputConstructorAssignEffectNestedTernaryFalseArmReceiverSliceViolation {
	int alpha;
	String beta;

	InputConstructorAssignEffectNestedTernaryFalseArmReceiverSliceViolation(
			boolean outer,
			boolean inner,
			List<String> first,
			List<String> second,
			List<String> third
	) {
		this.beta = (outer ? first : inner ? second : third).remove(0);
		this.alpha = third.size(); // violation (warning): Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_nested_ternary_true_arm_receiver_warns ===
// imports: java.util.List
class InputConstructorAssignEffectNestedTernaryTrueArmReceiverSliceViolation {
	int alpha;
	String beta;

	InputConstructorAssignEffectNestedTernaryTrueArmReceiverSliceViolation(
			boolean outer,
			boolean inner,
			List<String> first,
			List<String> second,
			List<String> third
	) {
		this.beta = (outer ? (inner ? first : second) : third).remove(0);
		this.alpha = second.size(); // violation (warning): Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_new_receiver_moves ===
class InputConstructorAssignEffectNewReceiverSliceViolation {
	String alpha, beta;

	InputConstructorAssignEffectNewReceiverSliceViolation(String first, String second) {
		this.beta = new StringBuilder(first).reverse().toString();
		this.alpha = second.trim(); // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_paren_argument_shared_warns ===
// imports: java.util.List
class InputConstructorAssignEffectParenArgumentSharedSliceViolation {
	boolean alpha;
	List<String> beta;

	InputConstructorAssignEffectParenArgumentSharedSliceViolation(List<String> items) {
		this.beta = List.copyOf((items));
		this.alpha = items.add("x"); // violation (warning): Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_paren_array_receiver_warns ===
class InputConstructorAssignEffectParenArrayReceiverSliceViolation {
	static class Sink {
		int fill(int[] target) {
			target[0] = 1;
			return 1;
		}
	}

	int alpha, beta;

	InputConstructorAssignEffectParenArrayReceiverSliceViolation(Sink sink, int[] counts) {
		this.beta = sink.fill(counts);
		this.alpha = (counts)[0]; // violation (warning): Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_paren_receiver_shared_warns ===
// imports: java.util.List
class InputConstructorAssignEffectParenReceiverSharedSliceViolation {
	int alpha;
	String beta;

	InputConstructorAssignEffectParenReceiverSharedSliceViolation(List<String> items) {
		this.beta = (items).remove(0);
		this.alpha = items.size(); // violation (warning): Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_string_literal_receiver_moves ===
class InputConstructorAssignEffectStringLiteralReceiverSliceViolation {
	String alpha, beta;

	InputConstructorAssignEffectStringLiteralReceiverSliceViolation(int count, String text) {
		this.beta = "x".repeat(count);
		this.alpha = text.trim(); // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_switch_expression_parenthesized_arm_warns ===
// imports: java.util.List
class InputConstructorAssignEffectSwitchExpressionParenthesizedArmSliceViolation {
	int beta;
	String gamma;

	InputConstructorAssignEffectSwitchExpressionParenthesizedArmSliceViolation(
			int mode,
			List<String> first,
			List<String> second,
			List<String> third
	) {
		this.gamma = (switch (mode) {
			case 0 -> (first);
			default -> second;
		}).remove(0);
		this.beta = third.size(); // violation (warning): Simple assignment 'this.beta' must appear before multi-line assignments.
	}
}
// === end ===

// === case: effect_switch_expression_receiver_arm_shared_warns ===
// imports: java.util.List
class InputConstructorAssignEffectSwitchExpressionReceiverArmSharedSliceViolation {
	int beta;
	String gamma;

	InputConstructorAssignEffectSwitchExpressionReceiverArmSharedSliceViolation(
			int mode,
			List<String> first,
			List<String> second
	) {
		this.gamma = (switch (mode) {
			case 0 -> first;
			default -> second;
		}).remove(0);
		this.beta = first.size(); // violation (warning): Simple assignment 'this.beta' must appear before multi-line assignments.
	}
}
// === end ===

// === case: effect_switch_expression_receiver_moves ===
// imports: java.util.List
class InputConstructorAssignEffectSwitchExpressionReceiverSliceViolation {
	int beta;
	String gamma;

	InputConstructorAssignEffectSwitchExpressionReceiverSliceViolation(
			int mode,
			List<String> first,
			List<String> second,
			List<String> third
	) {
		this.gamma = (switch (mode) {
			case 0 -> first;
			default -> second;
		}).remove(0);
		this.beta = third.size(); // violation: Simple assignment 'this.beta' must appear before multi-line assignments.
	}
}
// === end ===

// === case: effect_switch_expression_throw_arm_moves ===
// imports: java.util.List
class InputConstructorAssignEffectSwitchExpressionThrowArmSliceViolation {
	int beta;
	String gamma;

	InputConstructorAssignEffectSwitchExpressionThrowArmSliceViolation(
			int mode,
			List<String> first,
			List<String> second
	) {
		this.gamma = (switch (mode) {
			case 0 -> first;
			default -> throw new IllegalStateException();
		}).remove(0);
		this.beta = second.size(); // violation: Simple assignment 'this.beta' must appear before multi-line assignments.
	}
}
// === end ===

// === case: effect_ternary_argument_disjoint_moves ===
// imports: java.util.List
class InputConstructorAssignEffectTernaryArgumentDisjointSliceViolation {
	boolean alpha;
	List<String> beta;

	InputConstructorAssignEffectTernaryArgumentDisjointSliceViolation(
			boolean flag,
			List<String> first,
			List<String> second,
			List<String> third
	) {
		this.beta = List.copyOf(flag ? first : second);
		this.alpha = third.add("x"); // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_ternary_argument_shared_warns ===
// imports: java.util.List
class InputConstructorAssignEffectTernaryArgumentSharedSliceViolation {
	boolean alpha;
	List<String> beta;

	InputConstructorAssignEffectTernaryArgumentSharedSliceViolation(boolean flag, List<String> first, List<String> second) {
		this.beta = List.copyOf(flag ? first : second);
		this.alpha = second.add("x"); // violation (warning): Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_ternary_field_read_warns ===
class InputConstructorAssignEffectTernaryFieldReadSliceViolation {
	static class Counter {
		int value;

		int increment() {
			return ++value;
		}
	}

	int alpha, beta;

	InputConstructorAssignEffectTernaryFieldReadSliceViolation(boolean flag, Counter first, Counter second) {
		this.beta = first.increment();
		this.alpha = (flag ? first : second).value; // violation (warning): Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_ternary_method_ref_argument_warns ===
// imports: java.util.List
// imports: java.util.Optional
class InputConstructorAssignEffectTernaryMethodRefArgumentSliceViolation {
	int alpha;
	Optional<Boolean> beta;

	InputConstructorAssignEffectTernaryMethodRefArgumentSliceViolation(boolean flag, List<String> first, List<String> second) {
		this.beta = Optional.of("x").map((flag ? first : second)::add);
		this.alpha = second.size(); // violation (warning): Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_ternary_receiver_arms_disjoint_moves ===
// imports: java.util.List
class InputConstructorAssignEffectTernaryReceiverArmsDisjointSliceViolation {
	int alpha;
	String beta;

	InputConstructorAssignEffectTernaryReceiverArmsDisjointSliceViolation(
			boolean flag,
			List<String> first,
			List<String> second,
			List<String> third
	) {
		this.beta = (flag ? first : second).remove(0);
		this.alpha = third.size(); // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_ternary_receiver_cast_arm_warns ===
// imports: java.util.List
class InputConstructorAssignEffectTernaryReceiverCastArmSliceViolation {
	int alpha;
	String beta;

	InputConstructorAssignEffectTernaryReceiverCastArmSliceViolation(boolean flag, Object source, List<String> first) {
		this.beta = (flag ? (List<String>) source : first).remove(0);
		this.alpha = source.hashCode(); // violation (warning): Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_ternary_receiver_false_arm_shared_warns ===
// imports: java.util.List
class InputConstructorAssignEffectTernaryReceiverFalseArmSharedSliceViolation {
	int alpha;
	String beta;

	InputConstructorAssignEffectTernaryReceiverFalseArmSharedSliceViolation(boolean flag, List<String> first, List<String> second) {
		this.beta = (flag ? first : second).remove(0);
		this.alpha = second.size(); // violation (warning): Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_ternary_receiver_new_arm_moves ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputConstructorAssignEffectTernaryReceiverNewArmSliceViolation {
	int alpha;
	Object beta;

	InputConstructorAssignEffectTernaryReceiverNewArmSliceViolation(boolean flag, List<String> first, List<String> second) {
		this.beta = (flag ? first : new ArrayList<>()).remove(0);
		this.alpha = second.size(); // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_ternary_receiver_this_arm_warns ===
class InputConstructorAssignEffectTernaryReceiverThisArmSliceViolation {
	int alpha, beta;

	InputConstructorAssignEffectTernaryReceiverThisArmSliceViolation(boolean flag, Object other) {
		this.beta = 1;
		this.alpha = (flag ? this : other).hashCode(); // violation (warning): Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_ternary_receiver_true_arm_shared_warns ===
// imports: java.util.List
class InputConstructorAssignEffectTernaryReceiverTrueArmSharedSliceViolation {
	int alpha;
	String beta;

	InputConstructorAssignEffectTernaryReceiverTrueArmSharedSliceViolation(boolean flag, List<String> first, List<String> second) {
		this.beta = (flag ? first : second).remove(0);
		this.alpha = first.size(); // violation (warning): Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_text_block_receiver_moves ===
class InputConstructorAssignEffectTextBlockReceiverSliceViolation {
	String beta, gamma;

	InputConstructorAssignEffectTextBlockReceiverSliceViolation(String first, String second) {
		this.gamma = """
				text
				""".concat(first);
		this.beta = second.trim(); // violation: Simple assignment 'this.beta' must appear before multi-line assignments.
	}
}
// === end ===