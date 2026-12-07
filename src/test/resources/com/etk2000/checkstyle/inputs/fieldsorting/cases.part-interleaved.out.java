package com.etk2000.checkstyle.inputs.fieldsorting;

// === case: field_interleaved_across_instance_initializer_annotated_moves ===
class InputFieldSortingFieldInterleavedAcrossInstanceInitializerAnnotatedMovesSliceViolation {
	@Deprecated
	int alpha;
	@Deprecated
	int beta;

	{
		System.out.println("init");
	}
}
// === end ===

// === case: field_interleaved_across_instance_initializer_constant_moves ===
class InputFieldSortingFieldInterleavedAcrossInstanceInitializerConstantMovesSliceViolation {
	final int alpha = 5;
	final int zeta = 9;

	{
		show();
	}

	void show() {
		System.out.println(alpha);
	}
}
// === end ===

// === case: field_interleaved_across_instance_initializer_moves ===
class InputFieldSortingFieldInterleavedAcrossInstanceInitializerMovesSliceViolation {
	private int attempts;
	private int retries = 3;

	{
		retries = Integer.getInteger("app.retries", 5);
	}

	private static int instances;
}
// === end ===

// === case: field_interleaved_across_instance_initializer_reads_literal_skips ===
// skip-reason: cannot reorder fields: a field with a value would move above an initializer block, which could then see or overwrite that value
class InputFieldSortingFieldInterleavedAcrossInstanceInitializerReadsLiteralSkipsSliceViolation {
	int zeta;

	{
		show();
	}

	int alpha = 5;

	void show() {
		System.out.println(alpha);
	}
}
// === end ===

// === case: field_interleaved_across_instance_initializer_static_field_with_value_moves ===
class InputFieldSortingFieldInterleavedAcrossInstanceInitializerStaticFieldWithValueMovesSliceViolation {
	static int alpha = 2;
	static int zeta = 1;

	{
		System.out.println("init");
	}
}
// === end ===

// === case: field_interleaved_across_method_moves ===
class InputFieldSortingFieldInterleavedAcrossMethodMovesSliceViolation {
	int alpha;
	int zeta;

	void use() {
	}

	static int shared;
}
// === end ===

// === case: field_interleaved_across_static_initializer_annotated_static_skips ===
// skip-reason: cannot reorder fields: a static field carries annotations
class InputFieldSortingFieldInterleavedAcrossStaticInitializerAnnotatedStaticSkipsSliceViolation {
	@Deprecated
	static int beta;

	static {
		System.out.println("init");
	}

	@Deprecated
	static int alpha;
}
// === end ===

// === case: field_interleaved_across_static_initializer_before_and_after_moves ===
class InputFieldSortingFieldInterleavedAcrossStaticInitializerBeforeAndAfterMovesSliceViolation {
	static int alpha;
	static int beta, zeta;

	static {
		System.out.println("init");
	}
}
// === end ===

// === case: field_interleaved_across_static_initializer_blank_final_moves ===
class InputFieldSortingFieldInterleavedAcrossStaticInitializerBlankFinalMovesSliceViolation {
	static final int ALPHA;
	static final int ZETA;

	static {
		ALPHA = 1;
		ZETA = 2;
	}
}
// === end ===

// === case: field_interleaved_across_static_initializer_block_comment_above_moves ===
class InputFieldSortingFieldInterleavedAcrossStaticInitializerBlockCommentAboveMovesSliceViolation {
	/* the first */
	static int alpha;
	static int zeta;

	static {
		System.out.println("init");
	}
}
// === end ===

// === case: field_interleaved_across_static_initializer_comment_above_moves ===
class InputFieldSortingFieldInterleavedAcrossStaticInitializerCommentAboveMovesSliceViolation {
	// the first
	static int alpha;
	static int zeta;

	static {
		System.out.println("init");
	}
}
// === end ===

// === case: field_interleaved_across_static_initializer_comment_in_block_moves ===
class InputFieldSortingFieldInterleavedAcrossStaticInitializerCommentInBlockMovesSliceViolation {
	static int alpha;
	static int zeta;

	// setup
	static {
		// warm up
		System.out.println("init");
	}
}
// === end ===

// === case: field_interleaved_across_static_initializer_instance_field_with_value_moves ===
class InputFieldSortingFieldInterleavedAcrossStaticInitializerInstanceFieldWithValueMovesSliceViolation {
	int alpha = 2;
	int zeta = 1;

	static {
		System.out.println("init");
	}
}
// === end ===

// === case: field_interleaved_across_static_initializer_moves ===
class InputFieldSortingFieldInterleavedAcrossStaticInitializerMovesSliceViolation {
	static final String ALPHA = "a";
	static final String ZETA = "z";

	static {
		System.out.println(ZETA);
	}

	int count;
}
// === end ===

// === case: field_interleaved_across_static_initializer_reads_literal_skips ===
// skip-reason: cannot reorder fields: a field with a value would move above an initializer block, which could then see or overwrite that value
class InputFieldSortingFieldInterleavedAcrossStaticInitializerReadsLiteralSkipsSliceViolation {
	static int zeta;

	static {
		show();
	}

	static int alpha = 5;

	static void show() {
		System.out.println(alpha);
	}
}
// === end ===

// === case: field_interleaved_across_static_initializer_untouched_moves ===
class InputFieldSortingFieldInterleavedAcrossStaticInitializerUntouchedMovesSliceViolation {
	static int alpha;
	static int zeta;

	static {
		System.out.println("init");
	}
}
// === end ===

// === case: field_interleaved_across_static_initializer_writes_no_init_moves ===
class InputFieldSortingFieldInterleavedAcrossStaticInitializerWritesNoInitMovesSliceViolation {
	static int alpha;
	static int zeta;

	static {
		alpha = 5;
	}
}
// === end ===

// === case: field_interleaved_across_static_initializer_writes_runs_code_skips ===
// skip-reason: cannot reorder fields: a field with a value would move above an initializer block, which could then see or overwrite that value
class InputFieldSortingFieldInterleavedAcrossStaticInitializerWritesRunsCodeSkipsSliceViolation {
	static int zeta;

	static {
		alpha = 5;
	}

	static int alpha = Integer.getInteger("a", 3);
}
// === end ===

// === case: field_interleaved_across_two_static_initializers_literal_skips ===
// skip-reason: cannot reorder fields: a field with a value would move above an initializer block, which could then see or overwrite that value
class InputFieldSortingFieldInterleavedAcrossTwoStaticInitializersLiteralSkipsSliceViolation {
	static int zeta;

	static {
		System.out.println("one");
	}

	static int beta = 1;

	static {
		System.out.println("two");
	}

	static int alpha;
}
// === end ===

// === case: field_interleaved_across_two_static_initializers_moves ===
class InputFieldSortingFieldInterleavedAcrossTwoStaticInitializersMovesSliceViolation {
	static int alpha;
	static int beta;
	static int zeta;

	static {
		System.out.println("one");
	}

	static {
		System.out.println("two");
	}
}
// === end ===