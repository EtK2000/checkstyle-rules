package com.etk2000.checkstyle.inputs.constructorassignmentorder;

// === case: effect_anonymous_field_initializer_moves ===
class InputConstructorAssignEffectAnonymousFieldInitializerSliceViolation {
	int beta;
	Object gamma;

	InputConstructorAssignEffectAnonymousFieldInitializerSliceViolation() {
		this.beta = 2;

		this.gamma = new Object() {
			final int count = 1;

			@Override
			public String toString() {
				return String.valueOf(count);
			}
		};
	}
}
// === end ===

// === case: effect_anonymous_subclass_warns ===
class InputConstructorAssignEffectAnonymousSubclassSliceViolation {
	int beta;
	Thread gamma;

	InputConstructorAssignEffectAnonymousSubclassSliceViolation() {
		this.gamma = new Thread() {
			@Override
			public String toString() {
				return "worker";
			}
		};
		this.beta = 2;
	}
}
// === end ===

// === case: effect_argument_root_shared_warns ===
// imports: java.util.List
class InputConstructorAssignEffectArgumentRootSharedSliceViolation {
	boolean alpha;
	List<String> beta;

	InputConstructorAssignEffectArgumentRootSharedSliceViolation(List<String> items) {
		this.beta = List.copyOf(items);
		this.alpha = items.add("x");
	}
}
// === end ===

// === case: effect_argument_roots_disjoint_move ===
// imports: java.util.List
class InputConstructorAssignEffectArgumentRootsDisjointSliceViolation {
	boolean alpha;
	List<String> beta;

	InputConstructorAssignEffectArgumentRootsDisjointSliceViolation(List<String> first, List<String> second) {
		this.alpha = second.add("x");
		this.beta = List.copyOf(first);
	}
}
// === end ===

// === case: effect_call_passing_this_warns ===
class InputConstructorAssignEffectCallPassingThisSliceViolation {
	int alpha, beta;

	InputConstructorAssignEffectCallPassingThisSliceViolation() {
		this.beta = 1;
		this.alpha = compute(this);
	}
}
// === end ===

// === case: effect_chained_assignment_warns ===
class InputConstructorAssignEffectChainedAssignmentSliceViolation {
	int count, delta, zeta;

	InputConstructorAssignEffectChainedAssignmentSliceViolation() {
		this.zeta = count = 5;
		this.delta = count * 2;
	}
}
// === end ===

// === case: effect_compound_assignment_warns ===
class InputConstructorAssignEffectCompoundAssignmentSliceViolation {
	int alpha, count, zeta;

	InputConstructorAssignEffectCompoundAssignmentSliceViolation() {
		this.zeta = count += 2;
		this.alpha = count;
	}
}
// === end ===

// === case: effect_constructor_argument_shared_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputConstructorAssignEffectConstructorArgumentSharedSliceViolation {
	boolean alpha;
	List<String> beta;

	InputConstructorAssignEffectConstructorArgumentSharedSliceViolation(List<String> items) {
		this.beta = new ArrayList<>(items);
		this.alpha = items.add("x");
	}
}
// === end ===

// === case: effect_constructor_passing_this_warns ===
class InputConstructorAssignEffectConstructorPassingThisSliceViolation {
	int alpha;
	Object beta;

	InputConstructorAssignEffectConstructorPassingThisSliceViolation() {
		this.beta = new Helper(this);
		this.alpha = 1;
	}
}
// === end ===

// === case: effect_different_receivers_move ===
// imports: java.util.Scanner
class InputConstructorAssignEffectDifferentReceiversSliceViolation {
	String alpha, beta;

	InputConstructorAssignEffectDifferentReceiversSliceViolation(Scanner first, Scanner second) {
		this.alpha = second.next();
		this.beta = first.next();
	}
}
// === end ===

// === case: effect_implicit_this_call_warns ===
class InputConstructorAssignEffectImplicitThisCallSliceViolation {
	int alpha, beta;

	InputConstructorAssignEffectImplicitThisCallSliceViolation() {
		this.beta = 1;
		this.alpha = compute();
	}
}
// === end ===

// === case: effect_inner_class_creation_warns ===
class InputConstructorAssignEffectInnerClassCreationSliceViolation {
	class Inner {}

	int alpha;
	Inner beta;

	InputConstructorAssignEffectInnerClassCreationSliceViolation() {
		this.beta = new Inner();
		this.alpha = 1;
	}
}
// === end ===

// === case: effect_interface_member_class_creation_moves ===
class InputConstructorAssignEffectInterfaceMemberClassCreationSliceViolation {
	interface Holder {
		class Box {}
	}

	static class Impl implements Holder {
		int alpha;
		Box beta;

		Impl() {
			this.alpha = 1;
			this.beta = new Box();
		}
	}
}
// === end ===

// === case: effect_local_above_comment_stays_moves ===
// imports: java.util.List
class InputConstructorAssignEffectLocalAboveCommentStaysSliceViolation {
	int alpha, beta;

	InputConstructorAssignEffectLocalAboveCommentStaysSliceViolation(List<String> items) {
		final var size = items.size();
		// sized before any lookup
		this.beta = items.indexOf("x");

		this.alpha = size;
	}
}
// === end ===

// === case: effect_local_class_creation_warns ===
class InputConstructorAssignEffectLocalClassCreationSliceViolation {
	int alpha;
	Object beta;

	InputConstructorAssignEffectLocalClassCreationSliceViolation() {
		class Local {}

		this.beta = new Local();
		this.alpha = 1;
	}
}
// === end ===

// === case: effect_local_initializer_disjoint_receiver_moves ===
// imports: java.util.List
class InputConstructorAssignEffectLocalInitializerDisjointReceiverSliceViolation {
	int beta, gamma;
	String alpha;

	InputConstructorAssignEffectLocalInitializerDisjointReceiverSliceViolation(List<String> first, List<String> second) {
		this.beta = 1;
		this.gamma = second.size();

		final var head = first.removeFirst();
		this.alpha = head;
	}
}
// === end ===

// === case: effect_local_initializer_shared_receiver_warns ===
// imports: java.util.List
class InputConstructorAssignEffectLocalInitializerSharedReceiverSliceViolation {
	int beta, gamma;
	String alpha;

	InputConstructorAssignEffectLocalInitializerSharedReceiverSliceViolation(List<String> items) {
		final var head = items.removeFirst();
		this.gamma = items.size();
		this.beta = 1;
		this.alpha = head;
	}
}
// === end ===

// === case: effect_local_on_brace_line_stays_moves ===
// imports: java.util.List
class InputConstructorAssignEffectLocalOnBraceLineStaysSliceViolation {
	int alpha, beta;

	InputConstructorAssignEffectLocalOnBraceLineStaysSliceViolation(List<String> items) { final var size = items.size();
		this.beta = items.indexOf("x");

		this.alpha = size;
	}
}
// === end ===

// === case: effect_new_expressions_move ===
class InputConstructorAssignEffectNewExpressionsSliceViolation {
	Object alpha;
	StringBuilder beta;

	InputConstructorAssignEffectNewExpressionsSliceViolation() {
		this.alpha = new Object();
		this.beta = new StringBuilder();
	}
}
// === end ===

// === case: effect_post_increment_warns ===
class InputConstructorAssignEffectPostIncrementSliceViolation {
	int alpha, count, zeta;

	InputConstructorAssignEffectPostIncrementSliceViolation() {
		this.zeta = count++;
		this.alpha = count;
	}
}
// === end ===

// === case: effect_pre_decrement_warns ===
class InputConstructorAssignEffectPreDecrementSliceViolation {
	int alpha, count, zeta;

	InputConstructorAssignEffectPreDecrementSliceViolation() {
		this.zeta = count;
		this.alpha = --count;
	}
}
// === end ===

// === case: effect_qualified_inner_class_creation_warns ===
class InputConstructorAssignEffectQualifiedInnerClassCreationSliceViolation {
	class Inner {}

	int alpha;
	Inner beta;

	InputConstructorAssignEffectQualifiedInnerClassCreationSliceViolation() {
		this.beta = new InputConstructorAssignEffectQualifiedInnerClassCreationSliceViolation.Inner();
		this.alpha = 1;
	}
}
// === end ===

// === case: effect_qualified_this_argument_warns ===
class InputConstructorAssignEffectQualifiedThisArgumentSliceViolation {
	class Inner {
		int alpha;
		String beta;

		Inner() {
			this.beta = String.valueOf(InputConstructorAssignEffectQualifiedThisArgumentSliceViolation.this);
			this.alpha = 1;
		}
	}
}
// === end ===

// === case: effect_same_chain_root_warns ===
class InputConstructorAssignEffectSameChainRootSliceViolation {
	boolean alpha;
	int beta;

	InputConstructorAssignEffectSameChainRootSliceViolation(String text) {
		this.beta = text.trim().length();
		this.alpha = text.isEmpty();
	}
}
// === end ===

// === case: effect_same_receiver_not_swapped_moves ===
// imports: java.util.Scanner
class InputConstructorAssignEffectSameReceiverNotSwappedSliceViolation {
	int beta;
	String alpha, gamma;

	InputConstructorAssignEffectSameReceiverNotSwappedSliceViolation(Scanner in) {
		this.alpha = in.next();
		this.beta = 1;
		this.gamma = in.nextLine();
	}
}
// === end ===

// === case: effect_same_receiver_warns ===
// imports: java.util.Scanner
class InputConstructorAssignEffectSameReceiverSliceViolation {
	int age;
	String name;

	InputConstructorAssignEffectSameReceiverSliceViolation(Scanner in) {
		this.name = in.next();
		this.age = in.nextInt();
	}
}
// === end ===

// === case: effect_same_static_class_warns ===
class InputConstructorAssignEffectSameStaticClassSliceViolation {
	long alpha, beta;

	InputConstructorAssignEffectSameStaticClassSliceViolation() {
		this.beta = System.nanoTime();
		this.alpha = System.currentTimeMillis();
	}
}
// === end ===

// === case: effect_static_method_ref_moves ===
// imports: java.util.Optional
class InputConstructorAssignEffectStaticMethodRefSliceViolation {
	int alpha;
	Optional<String> beta;

	InputConstructorAssignEffectStaticMethodRefSliceViolation() {
		this.alpha = 1;
		this.beta = Optional.of(1).map(String::valueOf);
	}
}
// === end ===

// === case: effect_static_nested_creation_moves ===
class InputConstructorAssignEffectStaticNestedCreationSliceViolation {
	static class Nested {}

	int alpha;
	Nested beta;

	InputConstructorAssignEffectStaticNestedCreationSliceViolation() {
		this.alpha = 1;
		this.beta = new Nested();
	}
}
// === end ===

// === case: effect_super_call_warns ===
class InputConstructorAssignEffectSuperCallSliceViolation {
	int alpha, beta;

	InputConstructorAssignEffectSuperCallSliceViolation() {
		this.beta = 1;
		this.alpha = super.hashCode();
	}
}
// === end ===

// === case: effect_super_method_ref_warns ===
// imports: java.util.Optional
class InputConstructorAssignEffectSuperMethodRefSliceViolation {
	int alpha;
	Optional<Boolean> beta;

	InputConstructorAssignEffectSuperMethodRefSliceViolation() {
		this.beta = Optional.of(1).map(super::equals);
		this.alpha = 1;
	}
}
// === end ===

// === case: effect_this_argument_warns ===
class InputConstructorAssignEffectThisArgumentSliceViolation {
	int beta;
	String alpha;

	InputConstructorAssignEffectThisArgumentSliceViolation() {
		this.beta = 1;
		this.alpha = String.valueOf(this);
	}
}
// === end ===

// === case: effect_this_method_ref_warns ===
// imports: java.util.Optional
class InputConstructorAssignEffectThisMethodRefSliceViolation {
	int alpha;
	Optional<String> beta;

	InputConstructorAssignEffectThisMethodRefSliceViolation() {
		this.beta = Optional.of(1).map(this::convert);
		this.alpha = 1;
	}
}
// === end ===