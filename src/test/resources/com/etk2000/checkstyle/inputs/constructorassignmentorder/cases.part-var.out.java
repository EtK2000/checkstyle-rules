package com.etk2000.checkstyle.inputs.constructorassignmentorder;

// === case: var_alphabetical ===
class InputConstructorAssignVarAlphabetical {
	int alpha, beta;

	InputConstructorAssignVarAlphabetical(int x) {
		final var computed = x * 2;
		this.alpha = computed + 1;
		this.beta = computed;
	}
}
// === end ===

// === case: var_before_multi ===
class InputConstructorAssignVarBeforeMulti {
	int beta;
	Object alpha;

	InputConstructorAssignVarBeforeMulti(int x) {
		this.alpha = new Object() {
			@Override
			public String toString() {
				return "test";
			}
		};

		final var computed = x * 2;
		this.beta = computed;
	}
}
// === end ===

// === case: var_before_simple ===
class InputConstructorAssignVarBeforeSimple {
	int alpha, beta;

	InputConstructorAssignVarBeforeSimple(int x) {
		this.beta = x;

		final var computed = x * 2;
		this.alpha = computed;
	}
}
// === end ===

// === case: var_chain_three_deep ===
class InputConstructorAssignVarChainThreeDeepSliceViolation {
	int data;
	String name;

	InputConstructorAssignVarChainThreeDeepSliceViolation(int x) {
		this.name = "x";

		final var seed = x;
		final var mid = seed + 1;
		final var derived = mid + 1;
		this.data = derived;
	}
}
// === end ===

// === case: var_dependency_violation ===
// skip-reason: cannot reorder assignments: an assignment reads a field written after it, and moving that write up would change the value read
class InputConstructorAssignVarDependencyViolation {
	int alpha, beta;

	InputConstructorAssignVarDependencyViolation(int beta, int x) {
		final var computed = x * 2;
		this.alpha = computed + this.beta;
		this.beta = computed;
	}
}
// === end ===

// === case: var_group_order ===
class InputConstructorAssignVarGroupOrder {
	int alpha, beta;

	InputConstructorAssignVarGroupOrder(int x) {
		final var first = x + 1;
		this.alpha = first;

		final var second = x + 2;
		this.beta = second;
	}
}
// === end ===

// === case: var_used_by_var ===
class InputConstructorAssignVarUsedByVarSliceViolation {
	int data;
	String name;

	InputConstructorAssignVarUsedByVarSliceViolation(int x) {
		this.name = "x";

		final var seed = x;
		final var derived = seed + 1;
		this.data = derived;
	}
}
// === end ===