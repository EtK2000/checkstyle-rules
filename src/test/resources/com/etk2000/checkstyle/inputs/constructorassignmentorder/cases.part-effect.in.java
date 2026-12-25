package com.etk2000.checkstyle.inputs.constructorassignmentorder;

// === case: effect_anonymous_field_initializer_moves ===
class InputConstructorAssignEffectAnonymousFieldInitializerSliceViolation {
	int beta;
	Object gamma;

	InputConstructorAssignEffectAnonymousFieldInitializerSliceViolation() {
		this.gamma = new Object() {
			final int count = 1;

			@Override
			public String toString() {
				return String.valueOf(count);
			}
		};
		this.beta = 2; // violation: Simple assignment 'this.beta' must appear before multi-line assignments.
	}
}
// === end ===

// === case: effect_call_passing_this_returns_skip ===
// skip-reason: cannot reorder assignments: swapping two assignments that call methods on the same object, or that increment, decrement or assign, could change their results
class InputConstructorAssignEffectCallPassingThisSliceViolation {
	int alpha, beta;

	InputConstructorAssignEffectCallPassingThisSliceViolation() {
		this.beta = 1;
		this.alpha = compute(this); // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_chained_assignment_returns_skip ===
// skip-reason: cannot reorder assignments: swapping two assignments that call methods on the same object, or that increment, decrement or assign, could change their results
class InputConstructorAssignEffectChainedAssignmentSliceViolation {
	int count, delta, zeta;

	InputConstructorAssignEffectChainedAssignmentSliceViolation() {
		this.zeta = count = 5;
		this.delta = count * 2; // violation: Assignment 'this.delta' must appear before 'this.zeta' (alphabetical order).
	}
}
// === end ===

// === case: effect_compound_assignment_returns_skip ===
// skip-reason: cannot reorder assignments: swapping two assignments that call methods on the same object, or that increment, decrement or assign, could change their results
class InputConstructorAssignEffectCompoundAssignmentSliceViolation {
	int alpha, count, zeta;

	InputConstructorAssignEffectCompoundAssignmentSliceViolation() {
		this.zeta = count += 2;
		this.alpha = count; // violation: Assignment 'this.alpha' must appear before 'this.zeta' (alphabetical order).
	}
}
// === end ===

// === case: effect_different_receivers_move ===
// imports: java.util.Scanner
class InputConstructorAssignEffectDifferentReceiversSliceViolation {
	String alpha, beta;

	InputConstructorAssignEffectDifferentReceiversSliceViolation(Scanner first, Scanner second) {
		this.beta = first.next();
		this.alpha = second.next(); // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_implicit_this_call_returns_skip ===
// skip-reason: cannot reorder assignments: swapping two assignments that call methods on the same object, or that increment, decrement or assign, could change their results
class InputConstructorAssignEffectImplicitThisCallSliceViolation {
	int alpha, beta;

	InputConstructorAssignEffectImplicitThisCallSliceViolation() {
		this.beta = 1;
		this.alpha = compute(); // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_new_expressions_move ===
class InputConstructorAssignEffectNewExpressionsSliceViolation {
	Object alpha;
	StringBuilder beta;

	InputConstructorAssignEffectNewExpressionsSliceViolation() {
		this.beta = new StringBuilder();
		this.alpha = new Object(); // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_post_increment_returns_skip ===
// skip-reason: cannot reorder assignments: swapping two assignments that call methods on the same object, or that increment, decrement or assign, could change their results
class InputConstructorAssignEffectPostIncrementSliceViolation {
	int alpha, count, zeta;

	InputConstructorAssignEffectPostIncrementSliceViolation() {
		this.zeta = count++;
		this.alpha = count; // violation: Assignment 'this.alpha' must appear before 'this.zeta' (alphabetical order).
	}
}
// === end ===

// === case: effect_pre_decrement_returns_skip ===
// skip-reason: cannot reorder assignments: swapping two assignments that call methods on the same object, or that increment, decrement or assign, could change their results
class InputConstructorAssignEffectPreDecrementSliceViolation {
	int alpha, count, zeta;

	InputConstructorAssignEffectPreDecrementSliceViolation() {
		this.zeta = count;
		this.alpha = --count; // violation: Assignment 'this.alpha' must appear before 'this.zeta' (alphabetical order).
	}
}
// === end ===

// === case: effect_same_chain_root_returns_skip ===
// skip-reason: cannot reorder assignments: swapping two assignments that call methods on the same object, or that increment, decrement or assign, could change their results
class InputConstructorAssignEffectSameChainRootSliceViolation {
	boolean alpha;
	int beta;

	InputConstructorAssignEffectSameChainRootSliceViolation(String text) {
		this.beta = text.trim().length();
		this.alpha = text.isEmpty(); // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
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
		this.gamma = in.nextLine();
		this.beta = 1; // violation: Assignment 'this.beta' must appear before 'this.gamma' (alphabetical order).
	}
}
// === end ===

// === case: effect_same_receiver_returns_skip ===
// skip-reason: cannot reorder assignments: swapping two assignments that call methods on the same object, or that increment, decrement or assign, could change their results
// imports: java.util.Scanner
class InputConstructorAssignEffectSameReceiverSliceViolation {
	int age;
	String name;

	InputConstructorAssignEffectSameReceiverSliceViolation(Scanner in) {
		this.name = in.next();
		this.age = in.nextInt(); // violation: Assignment 'this.age' must appear before 'this.name' (alphabetical order).
	}
}
// === end ===

// === case: effect_same_static_class_returns_skip ===
// skip-reason: cannot reorder assignments: swapping two assignments that call methods on the same object, or that increment, decrement or assign, could change their results
class InputConstructorAssignEffectSameStaticClassSliceViolation {
	long alpha, beta;

	InputConstructorAssignEffectSameStaticClassSliceViolation() {
		this.beta = System.nanoTime();
		this.alpha = System.currentTimeMillis(); // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_super_call_returns_skip ===
// skip-reason: cannot reorder assignments: swapping two assignments that call methods on the same object, or that increment, decrement or assign, could change their results
class InputConstructorAssignEffectSuperCallSliceViolation {
	int alpha, beta;

	InputConstructorAssignEffectSuperCallSliceViolation() {
		this.beta = 1;
		this.alpha = super.hashCode(); // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_this_argument_returns_skip ===
// skip-reason: cannot reorder assignments: swapping two assignments that call methods on the same object, or that increment, decrement or assign, could change their results
class InputConstructorAssignEffectThisArgumentSliceViolation {
	int beta;
	String alpha;

	InputConstructorAssignEffectThisArgumentSliceViolation() {
		this.beta = 1;
		this.alpha = String.valueOf(this); // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===