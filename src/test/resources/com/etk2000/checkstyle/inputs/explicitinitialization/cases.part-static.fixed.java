package com.etk2000.checkstyle.inputs.explicitinitialization;

// === case: static_singleton_later_static_field_writes ===
class InputExplicitInitStaticSingletonLaterStaticFieldWritesSliceViolation {
	static final InputExplicitInitStaticSingletonLaterStaticFieldWritesSliceViolation INSTANCE = new InputExplicitInitStaticSingletonLaterStaticFieldWritesSliceViolation();
	static int count, seed = ++count;
}
// === end ===