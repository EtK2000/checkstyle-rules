package com.etk2000.checkstyle.inputs.explicitinitialization;

// === case: hidden_superclass_field_write ===
class InputExplicitInitHiddenSuperclassFieldWriteSliceBase {
	int count;
}

class InputExplicitInitHiddenSuperclassFieldWriteSliceViolation extends InputExplicitInitHiddenSuperclassFieldWriteSliceBase {
	int base = super.count = 5, count;
}
// === end ===

// === case: later_call_writer ===
class InputExplicitInitLaterCallWriterSliceViolation {
	int count;
	long stamp = stamp();

	long stamp() {
		count = 5;
		return 1;
	}
}
// === end ===

// === case: later_write_field_initializer ===
class InputExplicitInitLaterWriteFieldInitializerSliceViolation {
	int count, total = this.count = 5;
}
// === end ===