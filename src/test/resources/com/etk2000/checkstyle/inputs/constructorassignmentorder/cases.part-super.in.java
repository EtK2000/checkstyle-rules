package com.etk2000.checkstyle.inputs.constructorassignmentorder;

// === case: local_named_like_super_field_not_var_dependent ===
class InputConstructorAssignLocalNamedLikeSuperFieldNotVarDependentSliceViolation {
	static class Base {
		int gamma;
	}

	static class Sub extends Base {
		int alpha, beta, delta;

		Sub(int x) {
			final var gamma = x + 1;
			this.beta = super.gamma;
			this.alpha = x; // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
			this.delta = gamma;
		}
	}
}
// === end ===

// === case: pinned_by_super_read_sorts_rest ===
class InputConstructorAssignPinnedBySuperReadSortsRestSliceViolation {
	static class Base {
		StringBuilder alpha;
	}

	static class Sub extends Base {
		StringBuilder beta, gamma;

		Sub() {
			this.gamma = new StringBuilder();
			this.beta = new StringBuilder(); // violation: Assignment 'this.beta' must appear before 'this.gamma' (alphabetical order).
			this.alpha = new StringBuilder("x");
			super.alpha.append(1);
		}
	}
}
// === end ===

// === case: qualified_outer_super_read_not_dependency ===
class InputConstructorAssignQualifiedOuterSuperReadNotDependencySliceViolation {
	static class Base {
		int alpha;
	}

	static class Outer extends Base {
		class Inner extends Base {
			int beta;

			Inner() {
				this.beta = Outer.super.alpha + 1;
				this.alpha = 5; // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
			}
		}
	}
}
// === end ===

// === case: qualified_own_super_read_dependency_returns_skip ===
// skip-reason: cannot reorder assignments: an assignment reads a field written after it, and moving that write up would change the value read
class InputConstructorAssignQualifiedOwnSuperReadDependencyReturnsSkipSliceViolation {
	static class Base {
		int alpha;
	}

	static class Sub extends Base {
		int beta;

		Sub() {
			this.beta = Sub.super.alpha + 1; // violation: Assignment 'this.beta' must appear after 'this.alpha' (dependency order).
			this.alpha = 5;
		}
	}
}
// === end ===

// === case: super_chained_call_dependency_warns ===
class InputConstructorAssignSuperChainedCallDependencySliceViolation {
	static class Base {
		String alpha;
	}

	static class Sub extends Base {
		int beta;

		Sub() {
			this.beta = super.alpha.length(); // violation (warning): Assignment 'this.beta' must appear after 'this.alpha' (dependency order).
			this.alpha = "x";
		}
	}
}
// === end ===

// === case: super_read_dependency_returns_skip ===
// skip-reason: cannot reorder assignments: an assignment reads a field written after it, and moving that write up would change the value read
class InputConstructorAssignSuperReadDependencyReturnsSkipSliceViolation {
	static class Base {
		int alpha;
	}

	static class Sub extends Base {
		int beta;

		Sub() {
			this.beta = super.alpha + 1; // violation: Assignment 'this.beta' must appear after 'this.alpha' (dependency order).
			this.alpha = 5;
		}
	}
}
// === end ===

// === case: super_read_hidden_field_alphabetical ===
class InputConstructorAssignSuperReadHiddenFieldAlphabeticalSliceViolation {
	static class Base {
		int alpha;
	}

	static class Sub extends Base {
		int alpha, beta;

		Sub() {
			this.beta = super.alpha + 1;
			this.alpha = 5; // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
		}
	}
}
// === end ===

// === case: super_read_in_lambda_dependency_returns_skip ===
// imports: java.util.function.IntSupplier
// skip-reason: cannot reorder assignments: an assignment reads a field written after it, and moving that write up would change the value read
class InputConstructorAssignSuperReadInLambdaDependencyReturnsSkipSliceViolation {
	static class Base {
		int alpha;
	}

	static class Sub extends Base {
		IntSupplier beta;

		Sub() {
			this.beta = () -> super.alpha; // violation: Assignment 'this.beta' must appear after 'this.alpha' (dependency order).
			this.alpha = 5;
		}
	}
}
// === end ===

// === case: super_read_of_field_written_earlier_reorders_rest ===
class InputConstructorAssignSuperReadOfFieldWrittenEarlierReordersRestSliceViolation {
	static class Base {
		int zeta;
	}

	static class Sub extends Base {
		int alpha, beta;

		Sub(int x) {
			this.zeta = x;
			this.beta = super.zeta;
			this.alpha = x; // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
		}
	}
}
// === end ===

// === case: super_read_unassigned_field_alphabetical ===
class InputConstructorAssignSuperReadUnassignedFieldAlphabeticalSliceViolation {
	static class Base {
		int gamma;
	}

	static class Sub extends Base {
		int alpha, beta;

		Sub() {
			this.beta = super.gamma;
			this.alpha = 1; // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
		}
	}
}
// === end ===

// === case: tail_local_reads_super_field_returns_skip ===
// skip-reason: cannot reorder assignments: moving a local past a write of the field it reads would change its value
class InputConstructorAssignTailLocalReadsSuperFieldSliceViolation {
	static class Base {
		int beta;
	}

	static class Sub extends Base {
		int alpha;

		Sub(int x) {
			final var snapshot = super.beta;
			this.beta = x;
			this.alpha = x; // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
		}
	}
}
// === end ===