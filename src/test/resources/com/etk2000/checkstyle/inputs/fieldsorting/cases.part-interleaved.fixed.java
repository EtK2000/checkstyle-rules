package com.etk2000.checkstyle.inputs.fieldsorting;

// === case: field_interleaved_across_instance_initializer_annotated_moves ===
class InputFieldSortingFieldInterleavedAcrossInstanceInitializerAnnotatedMovesSliceViolation {
	@Deprecated
	int alpha, beta;

	{
		System.out.println("init");
	}
}
// === end ===

// === case: field_interleaved_across_instance_initializer_constant_moves ===
class InputFieldSortingFieldInterleavedAcrossInstanceInitializerConstantMovesSliceViolation {
	final int alpha = 5, zeta = 9;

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
	private int attempts, retries = 3;

	{
		retries = Integer.getInteger("app.retries", 5);
	}

	private static int instances;
}
// === end ===

// === case: field_interleaved_across_instance_initializer_static_field_with_value_moves ===
class InputFieldSortingFieldInterleavedAcrossInstanceInitializerStaticFieldWithValueMovesSliceViolation {
	static int alpha = 2, zeta = 1;

	{
		System.out.println("init");
	}
}
// === end ===

// === case: field_interleaved_across_method_moves ===
class InputFieldSortingFieldInterleavedAcrossMethodMovesSliceViolation {
	int alpha, zeta;

	void use() {
	}

	static int shared;
}
// === end ===

// === case: field_interleaved_across_static_initializer_before_and_after_moves ===
class InputFieldSortingFieldInterleavedAcrossStaticInitializerBeforeAndAfterMovesSliceViolation {
	static int alpha, beta, zeta;

	static {
		System.out.println("init");
	}
}
// === end ===

// === case: field_interleaved_across_static_initializer_blank_final_moves ===
class InputFieldSortingFieldInterleavedAcrossStaticInitializerBlankFinalMovesSliceViolation {
	static final int ALPHA, ZETA;

	static {
		ALPHA = 1;
		ZETA = 2;
	}
}
// === end ===

// === case: field_interleaved_across_static_initializer_block_comment_above_moves ===
class InputFieldSortingFieldInterleavedAcrossStaticInitializerBlockCommentAboveMovesSliceViolation {
	/* the first */
	static int alpha, zeta;

	static {
		System.out.println("init");
	}
}
// === end ===

// === case: field_interleaved_across_static_initializer_comment_above_moves ===
class InputFieldSortingFieldInterleavedAcrossStaticInitializerCommentAboveMovesSliceViolation {
	// the first
	static int alpha, zeta;

	static {
		System.out.println("init");
	}
}
// === end ===

// === case: field_interleaved_across_static_initializer_comment_in_block_moves ===
class InputFieldSortingFieldInterleavedAcrossStaticInitializerCommentInBlockMovesSliceViolation {
	static int alpha, zeta;

	// setup
	static {
		// warm up
		System.out.println("init");
	}
}
// === end ===

// === case: field_interleaved_across_static_initializer_instance_field_with_value_moves ===
class InputFieldSortingFieldInterleavedAcrossStaticInitializerInstanceFieldWithValueMovesSliceViolation {
	int alpha = 2, zeta = 1;

	static {
		System.out.println("init");
	}
}
// === end ===

// === case: field_interleaved_across_static_initializer_untouched_moves ===
class InputFieldSortingFieldInterleavedAcrossStaticInitializerUntouchedMovesSliceViolation {
	static int alpha, zeta;

	static {
		System.out.println("init");
	}
}
// === end ===

// === case: field_interleaved_across_static_initializer_writes_no_init_moves ===
class InputFieldSortingFieldInterleavedAcrossStaticInitializerWritesNoInitMovesSliceViolation {
	static int alpha, zeta;

	static {
		alpha = 5;
	}
}
// === end ===

// === case: field_interleaved_across_two_static_initializers_moves ===
class InputFieldSortingFieldInterleavedAcrossTwoStaticInitializersMovesSliceViolation {
	static int alpha, beta, zeta;

	static {
		System.out.println("one");
	}

	static {
		System.out.println("two");
	}
}
// === end ===