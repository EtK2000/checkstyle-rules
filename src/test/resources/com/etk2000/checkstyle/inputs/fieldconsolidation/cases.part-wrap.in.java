package com.etk2000.checkstyle.inputs.fieldconsolidation;

// === case: wrap_boundary121_wraps ===
class InputFieldConsolidationViolationWrapBoundary121 {
	int aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa;
	int bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb; // violation: Fields 'bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb' and 'aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa' (type 'int') must be declared on one line.
}
// === end ===

// === case: wrap_boundary_exactly120_no_wrap ===
class InputFieldConsolidationViolationWrapBoundary120 {
	int aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa;
	int bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb; // violation: Fields 'bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb' and 'aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa' (type 'int') must be declared on one line.
}
// === end ===

// === case: wrap_c_style_arrays ===
class InputFieldConsolidationViolationWrapCStyleArrays {
	int aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa[];
	int bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb[]; // violation: Fields 'bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb' and 'aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa' (type 'int[]') must be declared on one line.
}
// === end ===

// === case: wrap_c_style_arrays_wraps ===
class InputFieldConsolidationViolationWrapCStyleArraysWraps {
	int aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa[];
	int bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb[]; // violation: Fields 'bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb' and 'aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa' (type 'int[]') must be declared on one line.
}
// === end ===

// === case: wrap_continuation_comment_preserved ===
class InputFieldConsolidationViolationWrapContinuationCommentPreserved {
	int prevName;
	int alpha, // violation: Fields 'alpha' and 'prevName' (type 'int') must be declared on one line.
			beta; // important
}
// === end ===

// === case: wrap_continuation_from_previous_wrap ===
class InputFieldConsolidationViolationWrapContinuationFromPreviousWrap {
	int prevName;
	int aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb, // violation: Fields 'aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa' and 'prevName' (type 'int') must be declared on one line.
			cccccccccccccccccccccccccccccccccccccccc;
}
// === end ===

// === case: wrap_continuation_multiple_lines ===
class InputFieldConsolidationViolationWrapContinuationMultipleLines {
	int prevName;
	int aaaaaaaaaaaaaaaaaaaaaaaaaaaaaa, // violation: Fields 'aaaaaaaaaaaaaaaaaaaaaaaaaaaaaa' and 'prevName' (type 'int') must be declared on one line.
			bbbbbbbbbbbbbbbbbbbbbbbbbbbbbb,
			cccccccccccccccccccccccccccccc,
			dddddddddddddddddddddddddddddd;
}
// === end ===

// === case: wrap_deep_indent ===
class InputFieldConsolidationViolationWrapDeepIndent {
	static class Outer {
		int aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa;
		int bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb; // violation: Fields 'bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb' and 'aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa' (type 'int') must be declared on one line.
	}
}
// === end ===

// === case: wrap_each_name_own_line ===
class InputFieldConsolidationViolationWrapEachNameOwnLine {
	static class Outer {
		static class Inner {
			int aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa;
			int bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb, ccccccccccccccccccccccccccccccccccccccccccccccccccc; // violation: Fields 'bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb' and 'aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa' (type 'int') must be declared on one line.
		}
	}
}
// === end ===

// === case: wrap_four_fields_two_per_line ===
class InputFieldConsolidationViolationWrapFourFieldsTwoPerLine {
	boolean aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa;
	boolean bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb, ccccccccccccccccccccccccccccccccccc, ddddddddddddddddddddddddddddddddddd; // violation: Fields 'bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb' and 'aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa' (type 'boolean') must be declared on one line.
}
// === end ===

// === case: wrap_short_initializers_collapsed_core_exactly_120 ===
class InputFieldConsolidationViolationWrapShortInitializersCollapsedCoreExactly120 {
	private int v01 = 1_000_000_001;
	private int v02 = 1_000_000_002; // violation: Fields 'v02' and 'v01' (type 'int') must be declared on one line.
	private int v03 = 1_000_000_003; // violation: Fields 'v03' and 'v02' (type 'int') must be declared on one line.
	private int v04 = 1_000_000_004; // violation: Fields 'v04' and 'v03' (type 'int') must be declared on one line.
	private int v05 = // violation: Fields 'v05' and 'v04' (type 'int') must be declared on one line.
			1_000_000_005;
	private int v06 = 1_000_000_006; // violation: Fields 'v06' and 'v05' (type 'int') must be declared on one line.
}
// === end ===

// === case: wrap_short_initializers_collapsed_core_past_120 ===
class InputFieldConsolidationViolationWrapShortInitializersCollapsedCorePast120 {
	private int v01 = 1_000_000_001;
	private int v02 = 1_000_000_002; // violation: Fields 'v02' and 'v01' (type 'int') must be declared on one line.
	private int v03 = 1_000_000_003; // violation: Fields 'v03' and 'v02' (type 'int') must be declared on one line.
	private int v04 = 1_000_000_004; // violation: Fields 'v04' and 'v03' (type 'int') must be declared on one line.
	private int v05x = // violation: Fields 'v05x' and 'v04' (type 'int') must be declared on one line.
			1_000_000_005;
	private int v06 = 1_000_000_006; // violation: Fields 'v06' and 'v05x' (type 'int') must be declared on one line.
}
// === end ===

// === case: wrap_short_initializers_continuation_exactly_120 ===
class InputFieldConsolidationViolationWrapShortInitializersContinuationExactly120 {
	private int v01 = 1_000_000_001;
	private int v02 = 1_000_000_002; // violation: Fields 'v02' and 'v01' (type 'int') must be declared on one line.
	private int v03 = 1_000_000_003; // violation: Fields 'v03' and 'v02' (type 'int') must be declared on one line.
	private int v04 = 1_000_000_004; // violation: Fields 'v04' and 'v03' (type 'int') must be declared on one line.
	private int v05 = 1_000_000_005; // violation: Fields 'v05' and 'v04' (type 'int') must be declared on one line.
	private int v06 = 1_000_000_006; // violation: Fields 'v06' and 'v05' (type 'int') must be declared on one line.
	private int v07 = 1_000_000_007; // violation: Fields 'v07' and 'v06' (type 'int') must be declared on one line.
	private int v08 = 1_000_000_008; // violation: Fields 'v08' and 'v07' (type 'int') must be declared on one line.
	private int v09 = 1_000_000_009; // violation: Fields 'v09' and 'v08' (type 'int') must be declared on one line.
	private int v10 = 1_000_000_010 + 1; // violation: Fields 'v10' and 'v09' (type 'int') must be declared on one line.
	private int v11 = 1_000_000_011; // violation: Fields 'v11' and 'v10' (type 'int') must be declared on one line.
}
// === end ===

// === case: wrap_short_initializers_continuation_past_120 ===
class InputFieldConsolidationViolationWrapShortInitializersContinuationPast120 {
	private int v01 = 1_000_000_001;
	private int v02 = 1_000_000_002; // violation: Fields 'v02' and 'v01' (type 'int') must be declared on one line.
	private int v03 = 1_000_000_003; // violation: Fields 'v03' and 'v02' (type 'int') must be declared on one line.
	private int v04 = 1_000_000_004; // violation: Fields 'v04' and 'v03' (type 'int') must be declared on one line.
	private int v05 = 1_000_000_005; // violation: Fields 'v05' and 'v04' (type 'int') must be declared on one line.
	private int v06 = 1_000_000_006; // violation: Fields 'v06' and 'v05' (type 'int') must be declared on one line.
	private int v07 = 1_000_000_007; // violation: Fields 'v07' and 'v06' (type 'int') must be declared on one line.
	private int v08 = 1_000_000_008; // violation: Fields 'v08' and 'v07' (type 'int') must be declared on one line.
	private int v09 = 1_000_000_009; // violation: Fields 'v09' and 'v08' (type 'int') must be declared on one line.
	private int v10 = 1_000_000_010 + 10; // violation: Fields 'v10' and 'v09' (type 'int') must be declared on one line.
	private int v11 = 1_000_000_011; // violation: Fields 'v11' and 'v10' (type 'int') must be declared on one line.
}
// === end ===

// === case: wrap_short_initializers_first_line_exactly_120 ===
class InputFieldConsolidationViolationWrapShortInitializersFirstLineExactly120 {
	private int v01 = 1_000_000_001;
	private int v02 = 1_000_000_002; // violation: Fields 'v02' and 'v01' (type 'int') must be declared on one line.
	private int v03 = 1_000_000_003; // violation: Fields 'v03' and 'v02' (type 'int') must be declared on one line.
	private int v04 = 1_000_000_004; // violation: Fields 'v04' and 'v03' (type 'int') must be declared on one line.
	private int v05 = 1_000_000_005; // violation: Fields 'v05' and 'v04' (type 'int') must be declared on one line.
	private int v06 = 1_000_000_006; // violation: Fields 'v06' and 'v05' (type 'int') must be declared on one line.
	private int v07 = 1_000_000_007; // violation: Fields 'v07' and 'v06' (type 'int') must be declared on one line.
}
// === end ===

// === case: wrap_short_initializers_first_line_past_120 ===
class InputFieldConsolidationViolationWrapShortInitializersFirstLinePast120 {
	private int v01 = 1_000_000_001;
	private int v02 = 1_000_000_002; // violation: Fields 'v02' and 'v01' (type 'int') must be declared on one line.
	private int v03 = 1_000_000_003; // violation: Fields 'v03' and 'v02' (type 'int') must be declared on one line.
	private int v04 = 1_000_000_004; // violation: Fields 'v04' and 'v03' (type 'int') must be declared on one line.
	private int v05x = 1_000_000_005; // violation: Fields 'v05x' and 'v04' (type 'int') must be declared on one line.
	private int v06 = 1_000_000_006; // violation: Fields 'v06' and 'v05x' (type 'int') must be declared on one line.
	private int v07 = 1_000_000_007; // violation: Fields 'v07' and 'v06' (type 'int') must be declared on one line.
}
// === end ===

// === case: wrap_short_initializers_long_between ===
class InputFieldConsolidationViolationWrapShortInitializersLongBetween {
	private int v01 = 1_000_000_001;
	private int v02 = 1_000_000_002; // violation: Fields 'v02' and 'v01' (type 'int') must be declared on one line.
	private int v03 = 1_000_000_003; // violation: Fields 'v03' and 'v02' (type 'int') must be declared on one line.
	private int zz = 1_000_000 + 2_000_000 + 3_000_000;
	private int v04 = 1_000_000_004; // violation: Fields 'v04' and 'v03' (type 'int') must be declared on one line.
	private int v05 = 1_000_000_005; // violation: Fields 'v05' and 'v04' (type 'int') must be declared on one line.
	private int v06 = 1_000_000_006; // violation: Fields 'v06' and 'v05' (type 'int') must be declared on one line.
}
// === end ===

// === case: wrap_three_fields_one_plus_two ===
class InputFieldConsolidationViolationWrapThreeFieldsOnePlusTwo {
	boolean aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa;
	boolean bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb, cccccccccccccccccccccccccccccc; // violation: Fields 'bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb' and 'aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa' (type 'boolean') must be declared on one line.
}
// === end ===

// === case: wrap_three_fields_two_plus_one ===
class InputFieldConsolidationViolationWrapThreeFieldsTwoPlusOne {
	boolean aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa;
	boolean bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb, ccccccccccccccccccccccccccccccccccc; // violation: Fields 'bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb' and 'aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa' (type 'boolean') must be declared on one line.
}
// === end ===

// === case: wrap_with_modifiers ===
class InputFieldConsolidationViolationWrapWithModifiers {
	private static int aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa;
	private static int bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb; // violation: Fields 'bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb' and 'aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa' (type 'int') must be declared on one line.
}
// === end ===

// === case: wrap_with_trailing_comment ===
class InputFieldConsolidationViolationWrapWithTrailingComment {
	int aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa; // see init();
	int bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb; // violation: Fields 'bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb' and 'aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa' (type 'int') must be declared on one line.
}
// === end ===