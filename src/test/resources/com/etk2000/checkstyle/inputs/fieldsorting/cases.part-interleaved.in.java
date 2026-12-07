package com.etk2000.checkstyle.inputs.fieldsorting;

// === case: field_interleaved_across_instance_initializer_annotated_moves ===
class InputFieldSortingFieldInterleavedAcrossInstanceInitializerAnnotatedMovesSliceViolation {
	@Deprecated
	int beta;

	{
		System.out.println("init");
	}

	@Deprecated // violation: Field 'alpha' must appear before 'beta' (alphabetical order, same type).
	int alpha;
}
// === end ===

// === case: field_interleaved_across_instance_initializer_constant_moves ===
class InputFieldSortingFieldInterleavedAcrossInstanceInitializerConstantMovesSliceViolation {
	final int zeta = 9;

	{
		show();
	}

	final int alpha = 5; // violation: Field 'alpha' must appear before 'zeta' (alphabetical order, same type).

	void show() {
		System.out.println(alpha);
	}
}
// === end ===

// === case: field_interleaved_across_instance_initializer_moves ===
class InputFieldSortingFieldInterleavedAcrossInstanceInitializerMovesSliceViolation {
	private int retries = 3;

	{
		retries = Integer.getInteger("app.retries", 5);
	}

	private static int instances;
	private int attempts; // violation: Field 'attempts' must appear before 'retries' (alphabetical order, same type).
}
// === end ===

// === case: field_interleaved_across_instance_initializer_reads_literal_skips ===
// skip-reason: cannot reorder fields: a field with a value would move above an initializer block, which could then see or overwrite that value
class InputFieldSortingFieldInterleavedAcrossInstanceInitializerReadsLiteralSkipsSliceViolation {
	int zeta;

	{
		show();
	}

	int alpha = 5; // violation: Field 'alpha' must appear before 'zeta' (alphabetical order, same type).

	void show() {
		System.out.println(alpha);
	}
}
// === end ===

// === case: field_interleaved_across_instance_initializer_static_field_with_value_moves ===
class InputFieldSortingFieldInterleavedAcrossInstanceInitializerStaticFieldWithValueMovesSliceViolation {
	static int zeta = 1;

	{
		System.out.println("init");
	}

	static int alpha = 2; // violation: Field 'alpha' must appear before 'zeta' (alphabetical order, same type).
}
// === end ===

// === case: field_interleaved_across_method_moves ===
class InputFieldSortingFieldInterleavedAcrossMethodMovesSliceViolation {
	int zeta;

	void use() {
	}

	static int shared;
	int alpha; // violation: Field 'alpha' must appear before 'zeta' (alphabetical order, same type).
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

	@Deprecated // violation: Field 'alpha' must appear before 'beta' (alphabetical order, same type).
	static int alpha;
}
// === end ===

// === case: field_interleaved_across_static_initializer_before_and_after_moves ===
class InputFieldSortingFieldInterleavedAcrossStaticInitializerBeforeAndAfterMovesSliceViolation {
	static int zeta;
	static int beta; // violation: Field 'beta' must appear before 'zeta' (alphabetical order, same type).

	static {
		System.out.println("init");
	}

	static int alpha; // violation: Field 'alpha' must appear before 'beta' (alphabetical order, same type).
}
// === end ===

// === case: field_interleaved_across_static_initializer_blank_final_moves ===
class InputFieldSortingFieldInterleavedAcrossStaticInitializerBlankFinalMovesSliceViolation {
	static final int ZETA;

	static {
		ALPHA = 1;
		ZETA = 2;
	}

	static final int ALPHA; // violation: Field 'ALPHA' must appear before 'ZETA' (alphabetical order, same type).
}
// === end ===

// === case: field_interleaved_across_static_initializer_block_comment_above_moves ===
class InputFieldSortingFieldInterleavedAcrossStaticInitializerBlockCommentAboveMovesSliceViolation {
	static int zeta;

	static {
		System.out.println("init");
	}

	/* the first */
	static int alpha; // violation: Field 'alpha' must appear before 'zeta' (alphabetical order, same type).
}
// === end ===

// === case: field_interleaved_across_static_initializer_comment_above_moves ===
class InputFieldSortingFieldInterleavedAcrossStaticInitializerCommentAboveMovesSliceViolation {
	static int zeta;

	static {
		System.out.println("init");
	}

	// the first
	static int alpha; // violation: Field 'alpha' must appear before 'zeta' (alphabetical order, same type).
}
// === end ===

// === case: field_interleaved_across_static_initializer_comment_in_block_moves ===
class InputFieldSortingFieldInterleavedAcrossStaticInitializerCommentInBlockMovesSliceViolation {
	static int zeta;

	// setup
	static {
		// warm up
		System.out.println("init");
	}

	static int alpha; // violation: Field 'alpha' must appear before 'zeta' (alphabetical order, same type).
}
// === end ===

// === case: field_interleaved_across_static_initializer_instance_field_with_value_moves ===
class InputFieldSortingFieldInterleavedAcrossStaticInitializerInstanceFieldWithValueMovesSliceViolation {
	int zeta = 1;

	static {
		System.out.println("init");
	}

	int alpha = 2; // violation: Field 'alpha' must appear before 'zeta' (alphabetical order, same type).
}
// === end ===

// === case: field_interleaved_across_static_initializer_moves ===
class InputFieldSortingFieldInterleavedAcrossStaticInitializerMovesSliceViolation {
	static final String ZETA = "z";

	static {
		System.out.println(ZETA);
	}

	int count;
	static final String ALPHA = "a"; // violation: Field 'ALPHA' must appear before 'ZETA' (alphabetical order, same type).
}
// === end ===

// === case: field_interleaved_across_static_initializer_reads_literal_skips ===
// skip-reason: cannot reorder fields: a field with a value would move above an initializer block, which could then see or overwrite that value
class InputFieldSortingFieldInterleavedAcrossStaticInitializerReadsLiteralSkipsSliceViolation {
	static int zeta;

	static {
		show();
	}

	static int alpha = 5; // violation: Field 'alpha' must appear before 'zeta' (alphabetical order, same type).

	static void show() {
		System.out.println(alpha);
	}
}
// === end ===

// === case: field_interleaved_across_static_initializer_untouched_moves ===
class InputFieldSortingFieldInterleavedAcrossStaticInitializerUntouchedMovesSliceViolation {
	static int zeta;

	static {
		System.out.println("init");
	}

	static int alpha; // violation: Field 'alpha' must appear before 'zeta' (alphabetical order, same type).
}
// === end ===

// === case: field_interleaved_across_static_initializer_writes_no_init_moves ===
class InputFieldSortingFieldInterleavedAcrossStaticInitializerWritesNoInitMovesSliceViolation {
	static int zeta;

	static {
		alpha = 5;
	}

	static int alpha; // violation: Field 'alpha' must appear before 'zeta' (alphabetical order, same type).
}
// === end ===

// === case: field_interleaved_across_static_initializer_writes_runs_code_skips ===
// skip-reason: cannot reorder fields: a field with a value would move above an initializer block, which could then see or overwrite that value
class InputFieldSortingFieldInterleavedAcrossStaticInitializerWritesRunsCodeSkipsSliceViolation {
	static int zeta;

	static {
		alpha = 5;
	}

	static int alpha = Integer.getInteger("a", 3); // violation: Field 'alpha' must appear before 'zeta' (alphabetical order, same type).
}
// === end ===

// === case: field_interleaved_across_two_static_initializers_literal_skips ===
// skip-reason: cannot reorder fields: a field with a value would move above an initializer block, which could then see or overwrite that value
class InputFieldSortingFieldInterleavedAcrossTwoStaticInitializersLiteralSkipsSliceViolation {
	static int zeta;

	static {
		System.out.println("one");
	}

	static int beta = 1; // violation: Field 'beta' must appear before 'zeta' (alphabetical order, same type).

	static {
		System.out.println("two");
	}

	static int alpha; // violation: Field 'alpha' must appear before 'beta' (alphabetical order, same type).
}
// === end ===

// === case: field_interleaved_across_two_static_initializers_moves ===
class InputFieldSortingFieldInterleavedAcrossTwoStaticInitializersMovesSliceViolation {
	static int zeta;

	static {
		System.out.println("one");
	}

	static int beta; // violation: Field 'beta' must appear before 'zeta' (alphabetical order, same type).

	static {
		System.out.println("two");
	}

	static int alpha; // violation: Field 'alpha' must appear before 'beta' (alphabetical order, same type).
}
// === end ===