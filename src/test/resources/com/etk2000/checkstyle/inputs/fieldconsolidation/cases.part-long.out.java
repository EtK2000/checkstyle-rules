package com.etk2000.checkstyle.inputs.fieldconsolidation;

// === case: long_initializer_anonymous_still_binds_readers ===
class InputFieldConsolidationViolationLongInitializerAnonymousStillBindsReaders {
	final Object holder = new Object() {
		int counter;
	};
	final Object r1 = holder, r2 = holder;
}
// === end ===

// === case: long_initializer_between_blank_lines ===
class InputFieldConsolidationViolationLongInitializerBetweenBlankLines {
	int alpha, gamma;

	int beta = 1_000_000 + 2_000_000 + 3_000_000;
}
// === end ===

// === case: long_initializer_between_pairs_merges_into_one ===
class InputFieldConsolidationViolationLongInitializerBetweenPairsMergesIntoOne {
	int alpha, beta, delta, epsilon;
	int gamma = 1_000_000 + 2_000_000 + 3_000_000;
}
// === end ===

// === case: long_initializer_between_shorts_merges_past ===
class InputFieldConsolidationViolationLongInitializerBetweenShortsMergesPast {
	int alpha, gamma;
	int beta = 1_000_000 + 2_000_000 + 3_000_000;
}
// === end ===

// === case: long_initializer_block_lambda_between ===
class InputFieldConsolidationViolationLongInitializerBlockLambdaBetween {
	Runnable alpha, gamma;
	Runnable beta = () -> {
		System.gc();
	};
}
// === end ===

// === case: long_initializer_every_name_of_declaration_between ===
class InputFieldConsolidationViolationLongInitializerEveryNameOfDeclarationBetween {
	int alpha, delta;
	int beta = 1_000_000 + 2_000_000 + 3_000_000, gamma = 1_000_000 + 2_000_000 + 3_000_000;
}
// === end ===

// === case: long_initializer_final_value_between ===
class InputFieldConsolidationViolationLongInitializerFinalValueBetween {
	final int alpha = 1, gamma = 2;
	final int beta = 1_000_000 + 2_000_000 + 3_000_000;
}
// === end ===

// === case: long_initializer_final_without_value_long_name ===
class InputFieldConsolidationViolationLongInitializerFinalWithoutValueLongName {
	final int alpha, n12345678901234567890123456789012345678;

	InputFieldConsolidationViolationLongInitializerFinalWithoutValueLongName() {
		alpha = 1;
		n12345678901234567890123456789012345678 = 2;
	}
}
// === end ===

// === case: long_initializer_first_name_of_declaration_between ===
class InputFieldConsolidationViolationLongInitializerFirstNameOfDeclarationBetween {
	int alpha, delta;
	int beta = 1_000_000 + 2_000_000 + 3_000_000, gamma;
}
// === end ===

// === case: long_initializer_first_of_stretch ===
class InputFieldConsolidationViolationLongInitializerFirstOfStretch {
	int alpha = 1_000_000 + 2_000_000 + 3_000_000;
	int beta, gamma;
}
// === end ===

// === case: long_initializer_in_anonymous_class_body ===
class InputFieldConsolidationViolationLongInitializerInAnonymousClassBody {
	final Object holder = new Object() {
		int alpha, gamma;
		int beta = 1_000_000 + 2_000_000 + 3_000_000;
	};
}
// === end ===

// === case: long_initializer_in_enum_constant_body ===
enum InputFieldConsolidationViolationLongInitializerInEnumConstantBody {
	ONE {
		int alpha, gamma;
		int beta = 1_000_000 + 2_000_000 + 3_000_000;
	}
}
// === end ===

// === case: long_initializer_in_local_class ===
class InputFieldConsolidationViolationLongInitializerInLocalClass {
	void method() {
		class Local {
			int alpha, gamma;
			int beta = 1_000_000 + 2_000_000 + 3_000_000;
		}
	}
}
// === end ===

// === case: long_initializer_in_record ===
record InputFieldConsolidationViolationLongInitializerInRecord(int x) {
	static int alpha, gamma;
	static int beta = 1_000_000 + 2_000_000 + 3_000_000;
}
// === end ===

// === case: long_initializer_interleaved_runs_fold ===
class InputFieldConsolidationViolationLongInitializerInterleavedRunsFold {
	int alpha, gamma;
	String first, second;
	int beta = 1_000_000 + 2_000_000 + 3_000_000;
}
// === end ===

// === case: long_initializer_last_name_of_declaration_between ===
class InputFieldConsolidationViolationLongInitializerLastNameOfDeclarationBetween {
	int alpha, delta;
	int beta, gamma = 1_000_000 + 2_000_000 + 3_000_000;
}
// === end ===

// === case: long_initializer_last_of_stretch ===
class InputFieldConsolidationViolationLongInitializerLastOfStretch {
	int alpha, beta;
	int gamma = 1_000_000 + 2_000_000 + 3_000_000;
}
// === end ===

// === case: long_initializer_middle_name_of_declaration_between ===
class InputFieldConsolidationViolationLongInitializerMiddleNameOfDeclarationBetween {
	int alpha, delta;
	int beta, gamma = 1_000_000 + 2_000_000 + 3_000_000, epsilon;
}
// === end ===

// === case: long_initializer_on_annotated_fields ===
class InputFieldConsolidationViolationLongInitializerOnAnnotatedFields {
	@Deprecated
	int alpha, gamma;
	@Deprecated
	int beta = 1_000_000 + 2_000_000 + 3_000_000;
}
// === end ===

// === case: long_initializer_reads_run_start ===
class InputFieldConsolidationViolationLongInitializerReadsRunStart {
	int alpha = 1, gamma;
	int beta = alpha + 1_000_000 + 2_000_000;
}
// === end ===

// === case: long_initializer_runs_code_between_inert ===
class InputFieldConsolidationViolationLongInitializerRunsCodeBetweenInert {
	private int base, max;
	private int mid = Integer.parseInt("1234567890");
}
// === end ===

// === case: long_initializer_sorting_suppressed_between_pairs ===
@SuppressWarnings("FieldSorting")
class InputFieldConsolidationViolationLongInitializerSortingSuppressedBetweenPairs {
	int alpha, beta;
	int gamma = 1_000_000 + 2_000_000 + 3_000_000;
	int delta, epsilon;
}
// === end ===

// === case: long_initializer_sorting_suppressed_first ===
@SuppressWarnings("FieldSorting")
class InputFieldConsolidationViolationLongInitializerSortingSuppressedFirst {
	int alpha = 1_000_000 + 2_000_000 + 3_000_000;
	int beta, gamma;
}
// === end ===

// === case: long_initializer_static_between ===
class InputFieldConsolidationViolationLongInitializerStaticBetween {
	static int alpha, gamma;
	static int beta = 1_000_000 + 2_000_000 + 3_000_000;
}
// === end ===

// === case: long_initializer_switch_between ===
class InputFieldConsolidationViolationLongInitializerSwitchBetween {
	int alpha, gamma;
	int beta = switch (alpha) {
		default -> 1;
	};
}
// === end ===

// === case: long_initializer_text_block_between ===
class InputFieldConsolidationViolationLongInitializerTextBlockBetween {
	String alpha, gamma;
	String beta = """
			text
			""";
}
// === end ===

// === case: long_initializer_tool_directive_stays ===
class InputFieldConsolidationViolationLongInitializerToolDirectiveStays {
	int alpha, gamma;
	int beta = 1_000_000 + 2_000_000 + 3_000_000; // NOSONAR
}
// === end ===

// === case: long_initializer_trailing_comment_stays ===
class InputFieldConsolidationViolationLongInitializerTrailingCommentStays {
	// why
	int alpha, gamma;
	int beta = 1_000_000 + 2_000_000 + 3_000_000; // keep
}
// === end ===

// === case: long_initializer_two_between ===
class InputFieldConsolidationViolationLongInitializerTwoBetween {
	int alpha, delta;
	int beta = 1_000_000 + 2_000_000 + 3_000_000;
	int gamma = 1_000_000 + 2_000_000 + 3_000_000;
}
// === end ===

// === case: long_initializer_wrapped_with_comment_between ===
class InputFieldConsolidationViolationLongInitializerWrappedWithCommentBetween {
	int alpha, gamma;
	int beta = 1 // c
			+ 2;
}
// === end ===

// === case: long_primitive ===
class InputFieldConsolidationViolationLong {
	long elapsed, remaining;
}
// === end ===