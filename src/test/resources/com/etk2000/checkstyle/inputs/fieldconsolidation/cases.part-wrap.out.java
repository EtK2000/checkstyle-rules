package com.etk2000.checkstyle.inputs.fieldconsolidation;

// === case: wrap_boundary121_wraps ===
class InputFieldConsolidationViolationWrapBoundary121 {
	int aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa,
			bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
}
// === end ===

// === case: wrap_boundary_exactly120_no_wrap ===
class InputFieldConsolidationViolationWrapBoundary120 {
	int aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
}
// === end ===

// === case: wrap_c_style_arrays ===
class InputFieldConsolidationViolationWrapCStyleArrays {
	int[] aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
}
// === end ===

// === case: wrap_c_style_arrays_wraps ===
class InputFieldConsolidationViolationWrapCStyleArraysWraps {
	int[] aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa,
			bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
}
// === end ===

// === case: wrap_continuation_comment_preserved ===
class InputFieldConsolidationViolationWrapContinuationCommentPreserved {
	// important
	int alpha, beta, prevName;
}
// === end ===

// === case: wrap_continuation_from_previous_wrap ===
class InputFieldConsolidationViolationWrapContinuationFromPreviousWrap {
	int aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb,
			cccccccccccccccccccccccccccccccccccccccc, prevName;
}
// === end ===

// === case: wrap_continuation_multiple_lines ===
class InputFieldConsolidationViolationWrapContinuationMultipleLines {
	int aaaaaaaaaaaaaaaaaaaaaaaaaaaaaa, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbb, cccccccccccccccccccccccccccccc,
			dddddddddddddddddddddddddddddd, prevName;
}
// === end ===

// === case: wrap_deep_indent ===
class InputFieldConsolidationViolationWrapDeepIndent {
	static class Outer {
		int aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa,
				bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
	}
}
// === end ===

// === case: wrap_each_name_own_line ===
class InputFieldConsolidationViolationWrapEachNameOwnLine {
	static class Outer {
		static class Inner {
			int aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa,
					bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb,
					ccccccccccccccccccccccccccccccccccccccccccccccccccc;
		}
	}
}
// === end ===

// === case: wrap_four_fields_two_per_line ===
class InputFieldConsolidationViolationWrapFourFieldsTwoPerLine {
	boolean aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb,
			ccccccccccccccccccccccccccccccccccc, ddddddddddddddddddddddddddddddddddd;
}
// === end ===

// === case: wrap_short_initializers_collapsed_core_exactly_120 ===
class InputFieldConsolidationViolationWrapShortInitializersCollapsedCoreExactly120 {
	private int v01 = 1_000_000_001, v02 = 1_000_000_002, v03 = 1_000_000_003, v04 = 1_000_000_004, v05 = 1_000_000_005,
			v06 = 1_000_000_006;
}
// === end ===

// === case: wrap_short_initializers_collapsed_core_past_120 ===
class InputFieldConsolidationViolationWrapShortInitializersCollapsedCorePast120 {
	private int v01 = 1_000_000_001, v02 = 1_000_000_002, v03 = 1_000_000_003, v04 = 1_000_000_004,
			v05x = 1_000_000_005, v06 = 1_000_000_006;
}
// === end ===

// === case: wrap_short_initializers_continuation_exactly_120 ===
class InputFieldConsolidationViolationWrapShortInitializersContinuationExactly120 {
	private int v01 = 1_000_000_001, v02 = 1_000_000_002, v03 = 1_000_000_003, v04 = 1_000_000_004, v05 = 1_000_000_005,
			v06 = 1_000_000_006, v07 = 1_000_000_007, v08 = 1_000_000_008, v09 = 1_000_000_009, v10 = 1_000_000_010 + 1,
			v11 = 1_000_000_011;
}
// === end ===

// === case: wrap_short_initializers_continuation_past_120 ===
class InputFieldConsolidationViolationWrapShortInitializersContinuationPast120 {
	private int v01 = 1_000_000_001, v02 = 1_000_000_002, v03 = 1_000_000_003, v04 = 1_000_000_004, v05 = 1_000_000_005,
			v06 = 1_000_000_006, v07 = 1_000_000_007, v08 = 1_000_000_008, v09 = 1_000_000_009,
			v10 = 1_000_000_010 + 10, v11 = 1_000_000_011;
}
// === end ===

// === case: wrap_short_initializers_first_line_exactly_120 ===
class InputFieldConsolidationViolationWrapShortInitializersFirstLineExactly120 {
	private int v01 = 1_000_000_001, v02 = 1_000_000_002, v03 = 1_000_000_003, v04 = 1_000_000_004, v05 = 1_000_000_005,
			v06 = 1_000_000_006, v07 = 1_000_000_007;
}
// === end ===

// === case: wrap_short_initializers_first_line_past_120 ===
class InputFieldConsolidationViolationWrapShortInitializersFirstLinePast120 {
	private int v01 = 1_000_000_001, v02 = 1_000_000_002, v03 = 1_000_000_003, v04 = 1_000_000_004,
			v05x = 1_000_000_005, v06 = 1_000_000_006, v07 = 1_000_000_007;
}
// === end ===

// === case: wrap_short_initializers_long_between ===
class InputFieldConsolidationViolationWrapShortInitializersLongBetween {
	private int v01 = 1_000_000_001, v02 = 1_000_000_002, v03 = 1_000_000_003, v04 = 1_000_000_004, v05 = 1_000_000_005,
			v06 = 1_000_000_006;
	private int zz = 1_000_000 + 2_000_000 + 3_000_000;
}
// === end ===

// === case: wrap_three_fields_one_plus_two ===
class InputFieldConsolidationViolationWrapThreeFieldsOnePlusTwo {
	boolean aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa,
			bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb, cccccccccccccccccccccccccccccc;
}
// === end ===

// === case: wrap_three_fields_two_plus_one ===
class InputFieldConsolidationViolationWrapThreeFieldsTwoPlusOne {
	boolean aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb,
			ccccccccccccccccccccccccccccccccccc;
}
// === end ===

// === case: wrap_with_modifiers ===
class InputFieldConsolidationViolationWrapWithModifiers {
	private static int aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa,
			bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
}
// === end ===

// === case: wrap_with_trailing_comment ===
class InputFieldConsolidationViolationWrapWithTrailingComment {
	int aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa,
			bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb; // see init();
}
// === end ===