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
		this.alpha = counter.value;
		this.beta = 1;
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
		this.alpha = counter.value;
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
		this.alpha = counter;
		this.beta = counter.increment();
	}
}
// === end ===

// === case: this_field_read_moves ===
class InputConstructorAssignThisFieldReadSliceViolation {
	final int gamma = 3;
	int alpha, beta;

	InputConstructorAssignThisFieldReadSliceViolation() {
		this.alpha = gamma;
		this.beta = 1;
	}
}
// === end ===