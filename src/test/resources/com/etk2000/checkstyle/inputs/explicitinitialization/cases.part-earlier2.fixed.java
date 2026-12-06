package com.etk2000.checkstyle.inputs.explicitinitialization;

// === case: earlier_write_other_class_same_name ===
class InputExplicitInitEarlierWriteOtherClassSameNameSliceViolation {
	static class Holder {
		static int count;
	}

	int base = Holder.count = 5, count;
}
// === end ===

// === case: earlier_write_other_nested_class_qualified ===
class InputExplicitInitEarlierWriteOtherNestedClassQualifiedSliceViolation {
	static class Outer {
		static class Holder {
			static int count;
		}
	}

	int base = Outer.Holder.count = 5, count;
}
// === end ===

// === case: earlier_write_through_alias ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitEarlierWriteThroughAliasSliceViolation {
	private final InputExplicitInitEarlierWriteThroughAliasSliceViolation self = this;
	int base = self.count = 5, count = 0;
}
// === end ===

// === case: earlier_write_through_subclass_name ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitEarlierWriteThroughSubclassNameSliceViolation {
	static class Holder extends InputExplicitInitEarlierWriteThroughSubclassNameSliceViolation {
		int depth;
	}

	static int base = Holder.count = 5, count = 0;
}
// === end ===