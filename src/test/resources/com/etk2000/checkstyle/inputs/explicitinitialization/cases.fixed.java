package com.etk2000.checkstyle.inputs.explicitinitialization;

// === case: earlier_call_writer_nested_in_expression ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitEarlierCallWriterNestedInExpressionSliceViolation {
	int base = 1 + bump(), count = 0;

	private int bump() {
		count = 5;
		return 1;
	}
}
// === end ===

// === case: earlier_commented_write ===
class InputExplicitInitEarlierCommentedWriteSliceViolation {
	int base = /* this.count = 5 */ 1, count;
}
// === end ===

// === case: earlier_external_call_named_like_writer ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitEarlierExternalCallNamedLikeWriterSliceViolation {
	private final StringBuilder log = new StringBuilder(), copy = log.append('x');
	private int count = 0;

	private void append() {
		count = 5;
	}
}
// === end ===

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

// === case: static_singleton_later_static_field_writes ===
class InputExplicitInitStaticSingletonLaterStaticFieldWritesSliceViolation {
	static final InputExplicitInitStaticSingletonLaterStaticFieldWritesSliceViolation INSTANCE = new InputExplicitInitStaticSingletonLaterStaticFieldWritesSliceViolation();
	static int count, seed = ++count;
}
// === end ===