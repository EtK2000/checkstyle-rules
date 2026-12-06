package com.etk2000.checkstyle.inputs.fieldconsolidation;

// === case: long_initializer_anonymous_still_binds_readers ===
class InputFieldConsolidationViolationLongInitializerAnonymousStillBindsReaders {
	final Object holder = new Object() {
		int counter;
	};
	final Object r1 = holder;
	final Object r2 = holder; // violation: Fields 'r2' and 'r1' (type 'Object') must be declared on one line.
}
// === end ===

// === case: long_initializer_between_blank_lines ===
class InputFieldConsolidationViolationLongInitializerBetweenBlankLines {
	int alpha;

	int beta = 1_000_000 + 2_000_000 + 3_000_000;

	int gamma; // violation: Fields 'gamma' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: long_initializer_between_pairs_merges_into_one ===
class InputFieldConsolidationViolationLongInitializerBetweenPairsMergesIntoOne {
	int alpha;
	int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
	int gamma = 1_000_000 + 2_000_000 + 3_000_000;
	int delta; // violation: Fields 'delta' and 'beta' (type 'int') must be declared on one line.
	int epsilon; // violation: Fields 'epsilon' and 'delta' (type 'int') must be declared on one line.
}
// === end ===

// === case: long_initializer_between_shorts_merges_past ===
class InputFieldConsolidationViolationLongInitializerBetweenShortsMergesPast {
	int alpha;
	int beta = 1_000_000 + 2_000_000 + 3_000_000;
	int gamma; // violation: Fields 'gamma' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: long_initializer_block_lambda_between ===
class InputFieldConsolidationViolationLongInitializerBlockLambdaBetween {
	Runnable alpha;
	Runnable beta = () -> {
		System.gc();
	};
	Runnable gamma; // violation: Fields 'gamma' and 'alpha' (type 'Runnable') must be declared on one line.
}
// === end ===

// === case: long_initializer_every_name_of_declaration_between ===
class InputFieldConsolidationViolationLongInitializerEveryNameOfDeclarationBetween {
	int alpha;
	int beta = 1_000_000 + 2_000_000 + 3_000_000, gamma = 1_000_000 + 2_000_000 + 3_000_000;
	int delta; // violation: Fields 'delta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: long_initializer_final_value_between ===
class InputFieldConsolidationViolationLongInitializerFinalValueBetween {
	final int alpha = 1;
	final int beta = 1_000_000 + 2_000_000 + 3_000_000;
	final int gamma = 2; // violation: Fields 'gamma' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: long_initializer_final_without_value_long_name ===
class InputFieldConsolidationViolationLongInitializerFinalWithoutValueLongName {
	final int alpha;
	final int n12345678901234567890123456789012345678; // violation: Fields 'n12345678901234567890123456789012345678' and 'alpha' (type 'int') must be declared on one line.

	InputFieldConsolidationViolationLongInitializerFinalWithoutValueLongName() {
		alpha = 1;
		n12345678901234567890123456789012345678 = 2;
	}
}
// === end ===

// === case: long_initializer_first_name_of_declaration_between ===
class InputFieldConsolidationViolationLongInitializerFirstNameOfDeclarationBetween {
	int alpha;
	int beta = 1_000_000 + 2_000_000 + 3_000_000, gamma;
	int delta; // violation: Fields 'delta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: long_initializer_first_of_stretch ===
class InputFieldConsolidationViolationLongInitializerFirstOfStretch {
	int alpha = 1_000_000 + 2_000_000 + 3_000_000;
	int beta;
	int gamma; // violation: Fields 'gamma' and 'beta' (type 'int') must be declared on one line.
}
// === end ===

// === case: long_initializer_in_anonymous_class_body ===
class InputFieldConsolidationViolationLongInitializerInAnonymousClassBody {
	final Object holder = new Object() {
		int alpha;
		int beta = 1_000_000 + 2_000_000 + 3_000_000;
		int gamma; // violation: Fields 'gamma' and 'alpha' (type 'int') must be declared on one line.
	};
}
// === end ===

// === case: long_initializer_in_enum_constant_body ===
enum InputFieldConsolidationViolationLongInitializerInEnumConstantBody {
	ONE {
		int alpha;
		int beta = 1_000_000 + 2_000_000 + 3_000_000;
		int gamma; // violation: Fields 'gamma' and 'alpha' (type 'int') must be declared on one line.
	}
}
// === end ===

// === case: long_initializer_in_local_class ===
class InputFieldConsolidationViolationLongInitializerInLocalClass {
	void method() {
		class Local {
			int alpha;
			int beta = 1_000_000 + 2_000_000 + 3_000_000;
			int gamma; // violation: Fields 'gamma' and 'alpha' (type 'int') must be declared on one line.
		}
	}
}
// === end ===

// === case: long_initializer_in_record ===
record InputFieldConsolidationViolationLongInitializerInRecord(int x) {
	static int alpha;
	static int beta = 1_000_000 + 2_000_000 + 3_000_000;
	static int gamma; // violation: Fields 'gamma' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: long_initializer_interleaved_runs_fold ===
class InputFieldConsolidationViolationLongInitializerInterleavedRunsFold {
	int alpha;
	String first;
	int beta = 1_000_000 + 2_000_000 + 3_000_000;
	int gamma; // violation: Fields 'gamma' and 'alpha' (type 'int') must be declared on one line.
	String second; // violation: Fields 'second' and 'first' (type 'String') must be declared on one line.
}
// === end ===

// === case: long_initializer_last_name_of_declaration_between ===
class InputFieldConsolidationViolationLongInitializerLastNameOfDeclarationBetween {
	int alpha;
	int beta, gamma = 1_000_000 + 2_000_000 + 3_000_000;
	int delta; // violation: Fields 'delta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: long_initializer_last_of_stretch ===
class InputFieldConsolidationViolationLongInitializerLastOfStretch {
	int alpha;
	int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
	int gamma = 1_000_000 + 2_000_000 + 3_000_000;
}
// === end ===

// === case: long_initializer_middle_name_of_declaration_between ===
class InputFieldConsolidationViolationLongInitializerMiddleNameOfDeclarationBetween {
	int alpha;
	int beta, gamma = 1_000_000 + 2_000_000 + 3_000_000, epsilon;
	int delta; // violation: Fields 'delta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: long_initializer_on_annotated_fields ===
class InputFieldConsolidationViolationLongInitializerOnAnnotatedFields {
	@Deprecated
	int alpha;
	@Deprecated
	int beta = 1_000_000 + 2_000_000 + 3_000_000;
	@Deprecated
	int gamma; // violation: Fields 'gamma' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: long_initializer_reads_run_start ===
class InputFieldConsolidationViolationLongInitializerReadsRunStart {
	int alpha = 1;
	int beta = alpha + 1_000_000 + 2_000_000;
	int gamma; // violation: Fields 'gamma' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: long_initializer_runs_code_between_inert ===
class InputFieldConsolidationViolationLongInitializerRunsCodeBetweenInert {
	private int base;
	private int mid = Integer.parseInt("1234567890");
	private int max; // violation: Fields 'max' and 'base' (type 'int') must be declared on one line.
}
// === end ===

// === case: long_initializer_sorting_suppressed_between_pairs ===
@SuppressWarnings("FieldSorting")
class InputFieldConsolidationViolationLongInitializerSortingSuppressedBetweenPairs {
	int alpha;
	int beta; // violation: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.
	int gamma = 1_000_000 + 2_000_000 + 3_000_000;
	int delta;
	int epsilon; // violation: Fields 'epsilon' and 'delta' (type 'int') must be declared on one line.
}
// === end ===

// === case: long_initializer_sorting_suppressed_first ===
@SuppressWarnings("FieldSorting")
class InputFieldConsolidationViolationLongInitializerSortingSuppressedFirst {
	int alpha = 1_000_000 + 2_000_000 + 3_000_000;
	int beta;
	int gamma; // violation: Fields 'gamma' and 'beta' (type 'int') must be declared on one line.
}
// === end ===

// === case: long_initializer_static_between ===
class InputFieldConsolidationViolationLongInitializerStaticBetween {
	static int alpha;
	static int beta = 1_000_000 + 2_000_000 + 3_000_000;
	static int gamma; // violation: Fields 'gamma' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: long_initializer_switch_between ===
class InputFieldConsolidationViolationLongInitializerSwitchBetween {
	int alpha;
	int beta = switch (alpha) {
		default -> 1;
	};
	int gamma; // violation: Fields 'gamma' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: long_initializer_text_block_between ===
class InputFieldConsolidationViolationLongInitializerTextBlockBetween {
	String alpha;
	String beta = """
			text
			""";
	String gamma; // violation: Fields 'gamma' and 'alpha' (type 'String') must be declared on one line.
}
// === end ===

// === case: long_initializer_tool_directive_stays ===
class InputFieldConsolidationViolationLongInitializerToolDirectiveStays {
	int alpha;
	int beta = 1_000_000 + 2_000_000 + 3_000_000; // NOSONAR
	int gamma; // violation: Fields 'gamma' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: long_initializer_trailing_comment_stays ===
class InputFieldConsolidationViolationLongInitializerTrailingCommentStays {
	int alpha;
	int beta = 1_000_000 + 2_000_000 + 3_000_000; // keep
	int gamma; // why // violation: Fields 'gamma' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: long_initializer_two_between ===
class InputFieldConsolidationViolationLongInitializerTwoBetween {
	int alpha;
	int beta = 1_000_000 + 2_000_000 + 3_000_000;
	int gamma = 1_000_000 + 2_000_000 + 3_000_000;
	int delta; // violation: Fields 'delta' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: long_initializer_wrapped_with_comment_between ===
class InputFieldConsolidationViolationLongInitializerWrappedWithCommentBetween {
	int alpha;
	int beta = 1 // c
			+ 2;
	int gamma; // violation: Fields 'gamma' and 'alpha' (type 'int') must be declared on one line.
}
// === end ===

// === case: long_primitive ===
class InputFieldConsolidationViolationLong {
	long elapsed;
	long remaining; // violation: Fields 'remaining' and 'elapsed' (type 'long') must be declared on one line.
}
// === end ===