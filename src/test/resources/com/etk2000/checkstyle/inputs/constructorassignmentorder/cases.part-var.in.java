package com.etk2000.checkstyle.inputs.constructorassignmentorder;

// === case: fixed_local_still_shadows_field ===
class InputConstructorAssignFixedLocalStillShadowsFieldSliceViolation {
	int alpha, beta;

	InputConstructorAssignFixedLocalStillShadowsFieldSliceViolation(int a) {
		final var alpha = a + 1;
		System.out.println(a);
		this.beta = alpha;
		this.alpha = alpha; // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: fixed_locals_before_try_sort_alphabetically ===
class InputConstructorAssignFixedLocalsBeforeTrySliceViolation {
	int hp, speed;
	String name;

	InputConstructorAssignFixedLocalsBeforeTrySliceViolation(String raw) {
		final var speed = raw.length() * 2;
		final var name = raw.trim();
		final var hp = raw.length();
		try {
			Integer.parseInt(raw);
		}
		catch (NumberFormatException e) {
			throw new IllegalArgumentException(raw, e);
		}
		if (hp < 0)
			throw new IllegalArgumentException(raw);
		this.name = name;
		this.hp = hp; // violation: Assignment 'this.hp' must appear before 'this.name' (alphabetical order).
		this.speed = speed;
	}
}
// === end ===

// === case: inner_creation_reads_local_stays_var ===
class InputConstructorAssignInnerCreationReadsLocalSliceViolation {
	class Inner {
		Inner(int value) {}
	}

	int beta;
	Inner alpha;

	InputConstructorAssignInnerCreationReadsLocalSliceViolation(int x) {
		final var seed = x + 1;
		this.alpha = this.new Inner(seed);
		this.beta = x; // violation (warning): Assignment 'this.beta' must appear before variable-dependent assignments.
	}
}
// === end ===

// === case: instance_init_fixed_local_sorts_alphabetically ===
class InputConstructorAssignInstanceInitFixedLocalSliceViolation {
	int alpha, beta, seed = 3;

	{
		final var second = seed + 2;
		final var first = seed + 1;
		System.out.println(seed);
		this.beta = second;
		this.alpha = first; // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: local_after_statement_movable_beside_fixed ===
class InputConstructorAssignLocalAfterStatementMovableSliceViolation {
	int alpha, beta, zeta;

	InputConstructorAssignLocalAfterStatementMovableSliceViolation(int x) {
		final var base = x + 1;
		System.out.println(x);
		final var derived = base * 2;
		this.zeta = base;
		this.beta = derived;
		this.alpha = base; // violation: Assignment 'this.alpha' must appear before variable-dependent assignments.
	}
}
// === end ===

// === case: locals_blank_line_stay_movable ===
class InputConstructorAssignLocalsBlankLineStayMovableSliceViolation {
	int hp, speed;
	String name;

	InputConstructorAssignLocalsBlankLineStayMovableSliceViolation(String raw) {
		final var speed = raw.length() * 2;
		final var name = raw.trim();
		final var hp = raw.length();

		this.name = name;
		this.hp = hp;
		this.speed = speed; // violation: Assignment 'this.speed' must appear before 'this.hp' (variable declaration order).
	}
}
// === end ===

// === case: multi_declarator_locals_stay_movable ===
// skip-reason: cannot reorder assignments: multiple statements share a line
class InputConstructorAssignMultiDeclaratorLocalsStayMovableSliceViolation {
	int alpha, beta;

	InputConstructorAssignMultiDeclaratorLocalsStayMovableSliceViolation(int x) {
		final int first = x + 1, second = x + 2;
		this.beta = second;
		this.alpha = first; // violation: Assignment 'this.alpha' must appear before 'this.beta' (variable declaration order).
	}
}
// === end ===

// === case: paren_receiver_local_reads_field_returns_skip ===
// skip-reason: cannot reorder assignments: moving a local past a write of the field it reads would change its value
class InputConstructorAssignParenReceiverLocalReadsFieldSliceViolation {
	String beta, zeta;

	InputConstructorAssignParenReceiverLocalReadsFieldSliceViolation(boolean flag, String x) {
		final var snapshot = (flag ? beta : "y").trim();
		this.zeta = snapshot;
		this.beta = x; // violation: Assignment 'this.beta' must appear before variable-dependent assignments.
	}
}
// === end ===

// === case: pinned_var_dep_fixer ===
class InputConstructorAssignPinnedVarDepFixerSliceViolation {
	StringBuilder alpha, beta, delta, gamma;

	InputConstructorAssignPinnedVarDepFixerSliceViolation(String x, String y) {
		final var first = x.trim();
		final var second = y.strip();
		this.delta = new StringBuilder();
		this.beta = new StringBuilder(); // violation: Assignment 'this.beta' must appear before 'this.delta' (alphabetical order).
		this.gamma = new StringBuilder(second);
		this.alpha = new StringBuilder(first);
		alpha.append(1);
	}
}
// === end ===

// === case: pinned_var_dep_locals_swap_warns ===
class InputConstructorAssignPinnedVarDepLocalsSwapSliceViolation {
	StringBuilder alpha, beta, delta, gamma;

	InputConstructorAssignPinnedVarDepLocalsSwapSliceViolation(String x) {
		final var first = x.trim();
		final var second = x.strip();
		this.delta = new StringBuilder();
		this.beta = new StringBuilder(); // violation (warning): Assignment 'this.beta' must appear before 'this.delta' (alphabetical order).
		this.gamma = new StringBuilder(second);
		this.alpha = new StringBuilder(first);
		alpha.append(1);
	}
}
// === end ===

// === case: plain_assignment_fixes_earlier_locals ===
class InputConstructorAssignPlainAssignmentFixesEarlierLocalsSliceViolation {
	int alpha, beta, counter;

	InputConstructorAssignPlainAssignmentFixesEarlierLocalsSliceViolation(int x) {
		final var second = x + 2;
		final var first = x + 1;
		counter = 5;
		this.beta = second;
		this.alpha = first; // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: this_chained_field_read_moves ===
class InputConstructorAssignThisChainedFieldReadSliceViolation {
	static class Counter {
		int value;

		int increment() {
			return ++value;
		}
	}

	final Counter counter = new Counter();
	int alpha, beta;

	InputConstructorAssignThisChainedFieldReadSliceViolation() {
		this.beta = 1;
		this.alpha = this.counter.value; // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: this_chained_field_read_shared_receiver_warns ===
class InputConstructorAssignThisChainedFieldReadSharedReceiverSliceViolation {
	static class Counter {
		int value;

		int increment() {
			return ++value;
		}
	}

	final Counter counter = new Counter();
	int alpha, beta;

	InputConstructorAssignThisChainedFieldReadSharedReceiverSliceViolation() {
		this.beta = counter.increment();
		this.alpha = this.counter.value; // violation (warning): Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: this_field_read_beside_receiver_call_moves ===
class InputConstructorAssignThisFieldReadBesideReceiverCallSliceViolation {
	static class Counter {
		int value;

		int increment() {
			return ++value;
		}
	}

	final Counter counter = new Counter();
	int beta;
	Counter alpha;

	InputConstructorAssignThisFieldReadBesideReceiverCallSliceViolation() {
		this.beta = counter.increment();
		this.alpha = this.counter; // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: this_field_read_moves ===
class InputConstructorAssignThisFieldReadSliceViolation {
	final int gamma = 3;
	int alpha, beta;

	InputConstructorAssignThisFieldReadSliceViolation() {
		this.beta = 1;
		this.alpha = this.gamma; // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: var_alphabetical ===
class InputConstructorAssignVarAlphabetical {
	int alpha, beta;

	InputConstructorAssignVarAlphabetical(int x) {
		final var computed = x * 2;
		this.beta = computed;
		this.alpha = computed + 1; // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: var_before_multi ===
class InputConstructorAssignVarBeforeMulti {
	int beta;
	Object alpha;

	InputConstructorAssignVarBeforeMulti(int x) {
		final var computed = x * 2;
		this.beta = computed;
		this.alpha = new Object() { // violation: Assignment 'this.alpha' must appear before variable-dependent assignments.
			@Override
			public String toString() {
				return "test";
			}
		};
	}
}
// === end ===

// === case: var_before_simple ===
class InputConstructorAssignVarBeforeSimple {
	int alpha, beta;

	InputConstructorAssignVarBeforeSimple(int x) {
		final var computed = x * 2;
		this.alpha = computed;
		this.beta = x; // violation: Assignment 'this.beta' must appear before variable-dependent assignments.
	}
}
// === end ===

// === case: var_chain_three_deep ===
class InputConstructorAssignVarChainThreeDeepSliceViolation {
	int data;
	String name;

	InputConstructorAssignVarChainThreeDeepSliceViolation(int x) {
		final var seed = x;
		final var mid = seed + 1;
		final var derived = mid + 1;
		this.data = derived;
		this.name = "x"; // violation: Assignment 'this.name' must appear before variable-dependent assignments.
	}
}
// === end ===

// === case: var_dependency_violation ===
// skip-reason: cannot reorder assignments: an assignment reads a field written after it, and moving that write up would change the value read
class InputConstructorAssignVarDependencyViolation {
	int alpha, beta;

	InputConstructorAssignVarDependencyViolation(int beta, int x) {
		final var computed = x * 2;
		this.alpha = computed + this.beta; // violation: Assignment 'this.alpha' must appear after 'this.beta' (dependency order).
		this.beta = computed;
	}
}
// === end ===

// === case: var_group_order ===
class InputConstructorAssignVarGroupOrder {
	int alpha, beta;

	InputConstructorAssignVarGroupOrder(int x) {
		final var first = x + 1;
		final var second = x + 2;
		this.beta = second;
		this.alpha = first; // violation: Assignment 'this.alpha' must appear before 'this.beta' (variable declaration order).
	}
}
// === end ===

// === case: var_used_by_var ===
class InputConstructorAssignVarUsedByVarSliceViolation {
	int data;
	String name;

	InputConstructorAssignVarUsedByVarSliceViolation(int x) {
		final var seed = x;
		final var derived = seed + 1;
		this.data = derived;
		this.name = "x"; // violation: Assignment 'this.name' must appear before variable-dependent assignments.
	}
}
// === end ===