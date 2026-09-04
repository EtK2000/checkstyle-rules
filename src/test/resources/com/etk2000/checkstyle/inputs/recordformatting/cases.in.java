package com.etk2000.checkstyle.inputs.recordformatting;

interface Foo {}

// === case: braces_brace_next_line_body ===
class InputRecordFormattingBracesBraceNextLineBodySliceViolation {
	record BraceNextLineBody(int a)
	{ // violation: Record opening brace must be on the same line as the closing paren (or implements clause).
		void m() {}
	}
}
// === end ===

// === case: braces_brace_next_line_empty ===
class InputRecordFormattingBracesBraceNextLineEmptySliceViolation {
	record BraceNextLineEmpty(int a)
	{} // violation: Record opening brace must be on the same line as the closing paren (or implements clause).
}
// === end ===

// === case: braces_empty_body_split ===
class InputRecordFormattingBracesEmptyBodySplitSliceViolation {
	record EmptyBodySplit(int a) {
	} // violation: Empty record body must be '{}' on one line.
}
// === end ===

// === case: braces_implements_brace_next_line ===
class InputRecordFormattingBracesImplementsBraceNextLineSliceViolation {
	record ImplementsBraceNextLine(int a) implements Foo
	{} // violation: Record opening brace must be on the same line as the closing paren (or implements clause).
}
// === end ===

// === case: braces_implements_multi_line ===
class InputRecordFormattingBracesImplementsMultiLineSliceViolation {
	record ImplementsMultiLine(int a) implements
			Foo
	{} // violation: Record opening brace must be on the same line as the closing paren (or implements clause).
}
// === end ===

// === case: braces_implements_no_space ===
class InputRecordFormattingBracesImplementsNoSpaceSliceViolation {
	record ImplementsNoSpace(int a) implements Foo{} // violation: Record opening brace must have exactly one space before it.
}
// === end ===

// === case: braces_no_space_body ===
class InputRecordFormattingBracesNoSpaceBodySliceViolation {
	record NoSpaceBody(int a){ // violation: Record opening brace must have exactly one space before it.
		void m() {}
	}
}
// === end ===

// === case: braces_no_space_empty ===
class InputRecordFormattingBracesNoSpaceEmptySliceViolation {
	record NoSpaceEmpty(int a){} // violation: Record opening brace must have exactly one space before it.
}
// === end ===

// === case: braces_non_empty_body_same_line ===
class InputRecordFormattingBracesNonEmptyBodySameLineSliceViolation {
	record NonEmptyBodySameLine(int a) { void m() {} } // violation: Non-empty record body must place '}' on its own line.
}
// === end ===

// === case: braces_tab_between_empty ===
class InputRecordFormattingBracesTabBetweenEmptySliceViolation {
	record TabBetweenEmpty(int a)	{} // violation: Record opening brace must have exactly one space before it.
}
// === end ===

// === case: braces_two_spaces_empty ===
class InputRecordFormattingBracesTwoSpacesEmptySliceViolation {
	record TwoSpacesEmpty(int a)  {} // violation: Record opening brace must have exactly one space before it.
}
// === end ===

// === case: components ===
// multi-fix-expected
class InputRecordFormattingComponentsViolation {
	record Mixed2(int a, // violation: First record component must not share the line with the opening paren.
			int b) {} // violation: Last record component must not share the line with the closing paren.

	record MixedGeneric<T>(T a, // violation: First record component must not share the line with the opening paren.
			T b) {} // violation: Last record component must not share the line with the closing paren.
}
// === end ===

// === case: components_all_on_one_line ===
class InputRecordFormattingComponentsAllOnOneLineSliceViolation {
	record AllOnMiddleLine(
			int a, int b, int c // violation: Each record component must be on its own line. // violation: Each record component must be on its own line.
	) {}
}
// === end ===

// === case: components_closing_shared_3 ===
class InputRecordFormattingComponentsClosingShared3SliceViolation {
	record ClosingShared3(
			int a,
			int b,
			int c) {} // violation: Last record component must not share the line with the closing paren.
}
// === end ===

// === case: components_multi_per_line_middle ===
class InputRecordFormattingComponentsMultiPerLineMiddleSliceViolation {
	record MultiPerLineMiddle(
			int a,
			int b, int c, // violation: Each record component must be on its own line.
			int d
	) {}
}
// === end ===

// === case: components_opening_shared_3 ===
class InputRecordFormattingComponentsOpeningShared3SliceViolation {
	record OpeningShared3(int a, // violation: First record component must not share the line with the opening paren.
			int b,
			int c
	) {}
}
// === end ===

// === case: fix_brace_blank_line_before_open_brace ===
class InputRecordFormattingFixBraceBlankLineBeforeOpenBraceSliceViolation {
	record R(int a)

	{} // violation: Record opening brace must be on the same line as the closing paren (or implements clause).
}
// === end ===

// === case: fix_brace_newline_empty ===
record InputRecordFormattingBracesNewlineEmptySliceViolation(int a)
{} // violation: Record opening brace must be on the same line as the closing paren (or implements clause).
// === end ===

// === case: fix_brace_newline_with_body ===
class InputRecordFormattingFixBraceNewlineWithBodySliceViolation {
	record R(int a)
	{ // violation: Record opening brace must be on the same line as the closing paren (or implements clause).
		void m() {}
	}
}
// === end ===

// === case: fix_brace_open_next_line_and_empty_split ===
// multi-fix-expected
class InputRecordFormattingFixBraceOpenNextLineAndEmptySplitSliceViolation {
	record R(int a)
	{ // violation: Record opening brace must be on the same line as the closing paren (or implements clause).
	} // violation: Empty record body must be '{}' on one line.
}
// === end ===

// === case: fix_brace_open_next_line_and_non_empty_same_line ===
class InputRecordFormattingFixBraceOpenNextLineAndNonEmptySameLineSliceViolation {
	record R(int a)
	{ void m() {} } // violation: Record opening brace must be on the same line as the closing paren (or implements clause). // violation: Non-empty record body must place '}' on its own line.
}
// === end ===

// === case: fix_brace_style_b_header_brace_next_line ===
class InputRecordFormattingFixBraceStyleBHeaderBraceNextLineSliceViolation {
	record R(
			int a,
			int b
	)
	{} // violation: Record opening brace must be on the same line as the closing paren (or implements clause).
}
// === end ===

// === case: fix_brace_style_b_header_no_space ===
class InputRecordFormattingFixBraceStyleBHeaderNoSpaceSliceViolation {
	record R(
			int a,
			int b
	){} // violation: Record opening brace must have exactly one space before it.
}
// === end ===

// === case: fix_comment_before_brace_no_space ===
class InputRecordFormattingFixCommentBeforeBraceNoSpaceSliceViolation {
	record R(int a) /* c */{} // violation: Record opening brace must have exactly one space before it.
}
// === end ===

// === case: fix_comment_before_brace_two_spaces ===
class InputRecordFormattingFixCommentBeforeBraceTwoSpacesSliceViolation {
	record R(int a) /* c */  {} // violation: Record opening brace must have exactly one space before it.
}
// === end ===

// === case: fix_comment_only_body_same_line ===
class InputRecordFormattingFixCommentOnlyBodySameLineSliceViolation {
	record R(int a) { /* note */ } // violation: Non-empty record body must place '}' on its own line.
}
// === end ===

// === case: fix_comment_only_body_same_line_javadoc ===
class InputRecordFormattingFixCommentOnlyBodySameLineJavadocSliceViolation {
	record R(int a) { /** note */ } // violation: Non-empty record body must place '}' on its own line.
}
// === end ===

// === case: fix_comment_only_body_same_line_trailing_content ===
class InputRecordFormattingFixCommentOnlyBodySameLineTrailingContentSliceViolation {
	record R(int a) { /* note */ } // trailing // violation: Non-empty record body must place '}' on its own line.
}
// === end ===

// === case: fix_component_and_non_empty_body_on_rparen_line ===
// multi-fix-expected
class InputRecordFormattingFixComponentAndNonEmptyBodyOnRparenLineSliceViolation {
	record R(int a, // violation: First record component must not share the line with the opening paren.
			int b) { void m() {} } // violation: Last record component must not share the line with the closing paren. // violation: Non-empty record body must place '}' on its own line.
}
// === end ===

// === case: fix_component_annotation_args_wrapped_across_lines ===
// multi-fix-expected
class InputRecordFormattingFixComponentAnnotationArgsWrappedAcrossLinesSliceViolation {
	@interface A { int value(); }

	record R(@A( // violation: First record component must not share the line with the opening paren.
					1) int a,
			int b) {} // violation: Last record component must not share the line with the closing paren.
}
// === end ===

// === case: fix_component_annotation_array_value ===
// multi-fix-expected
class InputRecordFormattingFixComponentAnnotationArrayValueSliceViolation {
	@interface A { int[] value(); }

	record R(@A({1, 2}) int a, // violation: First record component must not share the line with the opening paren.
			int b) {} // violation: Last record component must not share the line with the closing paren.
}
// === end ===

// === case: fix_component_annotation_element_named_record ===
// multi-fix-expected
class InputRecordFormattingFixComponentAnnotationElementNamedRecordSliceViolation {
	@interface A { int record() default 0; }

	@interface B {
		int b() default 0;

		int c() default 0;
	}

	record R(int a, // violation: First record component must not share the line with the opening paren.
			@A(record = 1) @B(b = 1,c = 2) int b) {} // violation: Last record component must not share the line with the closing paren.
}
// === end ===

// === case: fix_component_bitshift_in_annotation ===
// multi-fix-expected
class InputRecordFormattingFixComponentBitshiftInAnnotationSliceViolation {
	@interface A { int value(); }

	record R(@A(1 << 4) int a, // violation: First record component must not share the line with the opening paren.
		int b) {} // violation: Last record component must not share the line with the closing paren.
}
// === end ===

// === case: fix_component_block_comment_after_lparen ===
// multi-fix-expected
class InputRecordFormattingFixComponentBlockCommentAfterLparenSliceViolation {
	record R(/* c */ int a, // violation: First record component must not share the line with the opening paren.
			int b) {} // violation: Last record component must not share the line with the closing paren.
}
// === end ===

// === case: fix_component_block_comment_before_comma ===
// multi-fix-expected
class InputRecordFormattingFixComponentBlockCommentBeforeCommaSliceViolation {
	record R(int a /* c */, // violation: First record component must not share the line with the opening paren.
			int b) {} // violation: Last record component must not share the line with the closing paren.
}
// === end ===

// === case: fix_component_block_comment_before_rparen ===
// multi-fix-expected
class InputRecordFormattingFixComponentBlockCommentBeforeRparenSliceViolation {
	record R(int a, // violation: First record component must not share the line with the opening paren.
			int b /* c */) {} // violation: Last record component must not share the line with the closing paren.
}
// === end ===

// === case: fix_component_block_comment_interior_holds_record_header_skipped ===
// skip-reason: cannot reformat the record header: it spans a multi-line comment or text block
class InputRecordFormattingFixComponentBlockCommentInteriorHoldsRecordHeaderSkippedSliceViolation {
	record R(
			int a, /* record X(1,2)
			*/
			int b) {} // violation: Last record component must not share the line with the closing paren.
}
// === end ===

// === case: fix_component_block_comment_with_comma_in_annotation ===
// multi-fix-expected
class InputRecordFormattingFixComponentBlockCommentWithCommaInAnnotationSliceViolation {
	@interface A { int value(); }

	record R(@A(/* a, b */ 1) int a, // violation: First record component must not share the line with the opening paren.
		int b) {} // violation: Last record component must not share the line with the closing paren.
}
// === end ===

// === case: fix_component_boundary_collapse_at_max ===
class InputRecordFormattingFixComponentBoundaryCollapseAtMaxSliceViolation {
	record Boundary120(int aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa // violation: First record component must not share the line with the opening paren.
	) {}
}
// === end ===

// === case: fix_component_boundary_expand_over_max ===
class InputRecordFormattingFixComponentBoundaryExpandOverMaxSliceViolation {
	record Boundary121(int aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa // violation: First record component must not share the line with the opening paren.
	) {}
}
// === end ===

// === case: fix_component_closing_shared_expand_over_max ===
class InputRecordFormattingFixComponentClosingSharedExpandOverMaxSliceViolation {
	record R(
			int aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa,
			int bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb) {} // violation: Last record component must not share the line with the closing paren.
}
// === end ===

// === case: fix_component_collapse_mixed_to_single_line ===
// multi-fix-expected
class InputRecordFormattingFixComponentCollapseMixedToSingleLineSliceViolation {
	record R(int a, // violation: First record component must not share the line with the opening paren.
		int b) {} // violation: Last record component must not share the line with the closing paren.
}
// === end ===

// === case: fix_component_comma_in_annotation_parens ===
// multi-fix-expected
class InputRecordFormattingFixComponentCommaInAnnotationParensSliceViolation {
	@interface A {
		int b() default 0;

		int c() default 0;
	}

	record R(@A(b = 1, c = 2) int a, // violation: First record component must not share the line with the opening paren.
		int b) {} // violation: Last record component must not share the line with the closing paren.
}
// === end ===

// === case: fix_component_compact_constructor_body ===
// multi-fix-expected
class InputRecordFormattingFixComponentCompactConstructorBodySliceViolation {
	record R(int a, // violation: First record component must not share the line with the opening paren.
			int b) { // violation: Last record component must not share the line with the closing paren.
		R {
			if (a > b)
				throw new IllegalArgumentException();
		}
	}
}
// === end ===

// === case: fix_component_expand_wide_line_to_style_b ===
// multi-fix-expected
class InputRecordFormattingFixComponentExpandWideLineToStyleBSliceViolation {
	record WideRecord(int aaaaaaaa, // violation: First record component must not share the line with the opening paren.
			int bbbbbbbb, int cccccccc, int dddddddd, int eeeeeeee, int ffffffff, int gggggggg) {} // violation: Each record component must be on its own line. // violation: Each record component must be on its own line. // violation: Each record component must be on its own line. // violation: Each record component must be on its own line. // violation: Each record component must be on its own line. // violation: Last record component must not share the line with the closing paren.
}
// === end ===

// === case: fix_component_greater_equal_in_annotation ===
// multi-fix-expected
class InputRecordFormattingFixComponentGreaterEqualInAnnotationSliceViolation {
	@interface A {
		int value();
	}

	record R(@A(X >= 1) int a, // violation: First record component must not share the line with the opening paren.
		int b) {} // violation: Last record component must not share the line with the closing paren.

	static final int X = 0;
}
// === end ===

// === case: fix_component_greater_than_in_annotation_inside_generics ===
// multi-fix-expected
class InputRecordFormattingFixComponentGreaterThanInAnnotationInsideGenericsSliceViolation {
	@interface A { int value(); }

	record R(java.util.List<@A(5 > 0) Integer> m, // violation: First record component must not share the line with the opening paren.
		int b) {} // violation: Last record component must not share the line with the closing paren.
}
// === end ===

// === case: fix_component_implements_suffix_on_rparen_line ===
// multi-fix-expected
class InputRecordFormattingFixComponentImplementsSuffixOnRparenLineSliceViolation {
	record R(int a, // violation: First record component must not share the line with the opening paren.
			int b) implements // violation: Last record component must not share the line with the closing paren.
				Foo {}
}
// === end ===

// === case: fix_component_intersection_bound ===
// multi-fix-expected
class InputRecordFormattingFixComponentIntersectionBoundSliceViolation {
	record R<T extends Number & Comparable<T>>(T a, // violation: First record component must not share the line with the opening paren.
			T b) {} // violation: Last record component must not share the line with the closing paren.
}
// === end ===

// === case: fix_component_keyword_on_own_line ===
// multi-fix-expected
class InputRecordFormattingFixComponentKeywordOnOwnLineSliceViolation {
	record
	R(int a, // violation: First record component must not share the line with the opening paren.
			int b) {} // violation: Last record component must not share the line with the closing paren.
}
// === end ===

// === case: fix_component_keyword_on_own_line_expand_over_max ===
// multi-fix-expected
class InputRecordFormattingFixComponentKeywordOnOwnLineExpandOverMaxSliceViolation {
	record
	Wide(int aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa, // violation: First record component must not share the line with the opening paren.
			int bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb) {} // violation: Last record component must not share the line with the closing paren.
}
// === end ===

// === case: fix_component_less_than_in_annotation ===
// multi-fix-expected
class InputRecordFormattingFixComponentLessThanInAnnotationSliceViolation {
	@interface A { int value(); }

	record R(@A(1 < 5) int a, // violation: First record component must not share the line with the opening paren.
		int b) {} // violation: Last record component must not share the line with the closing paren.
}
// === end ===

// === case: fix_component_line_comment_after_rparen ===
// multi-fix-expected
class InputRecordFormattingFixComponentLineCommentAfterRparenSliceViolation {
	record R(int a, // violation: First record component must not share the line with the opening paren.
			int b) {} // note // violation: Last record component must not share the line with the closing paren.
}
// === end ===

// === case: fix_component_line_comment_before_lparen ===
// multi-fix-expected
class InputRecordFormattingFixComponentLineCommentBeforeLparenSliceViolation {
	record R // note
			(int a, // violation: First record component must not share the line with the opening paren.
			int b) {} // violation: Last record component must not share the line with the closing paren.
}
// === end ===

// === case: fix_component_local_record ===
// multi-fix-expected
class InputRecordFormattingFixComponentLocalRecordSliceViolation {
	void m() {
		record L(int a, // violation: First record component must not share the line with the opening paren.
				int b) {} // violation: Last record component must not share the line with the closing paren.
	}
}
// === end ===

// === case: fix_component_lparen_on_own_line ===
// multi-fix-expected
class InputRecordFormattingFixComponentLparenOnOwnLineSliceViolation {
	record R
			(int a, // violation: First record component must not share the line with the opening paren.
			int b) {} // violation: Last record component must not share the line with the closing paren.
}
// === end ===

// === case: fix_component_middle_line_comment_in_header_skipped ===
// skip-reason: cannot reformat the record header: it contains a line comment
class InputRecordFormattingFixComponentMiddleLineCommentInHeaderSliceViolation {
	record R(
		int a, // note
		int b) {} // violation: Last record component must not share the line with the closing paren.
}
// === end ===

// === case: fix_component_multi_per_line_collapses ===
class InputRecordFormattingFixComponentMultiPerLineCollapsesSliceViolation {
	record R(
			int a, int b, // violation: Each record component must be on its own line.
			int c
	) {}
}
// === end ===

// === case: fix_component_multi_per_line_expand_over_max ===
class InputRecordFormattingFixComponentMultiPerLineExpandOverMaxSliceViolation {
	record R(
			int aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa, int bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb, // violation: Each record component must be on its own line.
			int cccccccccccccccccccccccccccccccccccccccc
	) {}
}
// === end ===

// === case: fix_component_named_record_before_annotation_with_args ===
// multi-fix-expected
class InputRecordFormattingFixComponentNamedRecordBeforeAnnotationWithArgsSliceViolation {
	@interface A {
		int b() default 0;

		int c() default 0;
	}

	record R(int a, // violation: First record component must not share the line with the opening paren.
			int record , @A(b = 1,c = 2) int b) {} // violation: Each record component must be on its own line. // violation: Last record component must not share the line with the closing paren.
}
// === end ===

// === case: fix_component_named_record_multi_per_line ===
class InputRecordFormattingFixComponentNamedRecordMultiPerLineSliceViolation {
	record R(
			int a, int record // violation: Each record component must be on its own line.
	) {}
}
// === end ===

// === case: fix_component_named_record_no_space_before_comma ===
// multi-fix-expected
class InputRecordFormattingFixComponentNamedRecordNoSpaceBeforeCommaSliceViolation {
	@interface A {
		int b() default 0;

		int c() default 0;
	}

	record R(int a, // violation: First record component must not share the line with the opening paren.
			int record, @A(b = 1,c = 2) int b) {} // violation: Each record component must be on its own line. // violation: Last record component must not share the line with the closing paren.
}
// === end ===

// === case: fix_component_nested_generics ===
// multi-fix-expected
class InputRecordFormattingFixComponentNestedGenericsSliceViolation {
	record R(java.util.Map<String, java.util.List<Integer>> m, // violation: First record component must not share the line with the opening paren.
		int x) {} // violation: Last record component must not share the line with the closing paren.
}
// === end ===

// === case: fix_component_nested_record_on_rparen_line ===
class InputRecordFormattingFixComponentNestedRecordOnRparenLineSliceViolation {
	record R(
			int a,
			int b) { record S(int c, int d) {} // violation: Last record component must not share the line with the closing paren.
	}
}
// === end ===

// === case: fix_component_nested_records_both_violating ===
// multi-fix-expected
class InputRecordFormattingFixComponentNestedRecordsBothViolatingSliceViolation {
	record Outer(int a, // violation: First record component must not share the line with the opening paren.
			int b) { // violation: Last record component must not share the line with the closing paren.
		record Inner(int c, // violation: First record component must not share the line with the opening paren.
				int d) {} // violation: Last record component must not share the line with the closing paren.
	}
}
// === end ===

// === case: fix_component_opening_line_comment_in_header_skipped ===
// skip-reason: cannot reformat the record header: it contains a line comment
class InputRecordFormattingFixComponentOpeningLineCommentInHeaderSliceViolation {
	record R( // note
		int a,
		int b) {} // violation: Last record component must not share the line with the closing paren.
}
// === end ===

// === case: fix_component_right_shift_in_annotation ===
// multi-fix-expected
class InputRecordFormattingFixComponentRightShiftInAnnotationSliceViolation {
	@interface A { int value(); }

	record R(@A(64 >> 2) int a, // violation: First record component must not share the line with the opening paren.
		int b) {} // violation: Last record component must not share the line with the closing paren.
}
// === end ===

// === case: fix_component_single_line_comment_holding_record_header ===
// multi-fix-expected
class InputRecordFormattingFixComponentSingleLineCommentHoldingRecordHeaderSliceViolation {
	record R(int a, /* record X(1,2) */ // violation: First record component must not share the line with the opening paren.
			int b) {} // violation: Last record component must not share the line with the closing paren.
}
// === end ===

// === case: fix_component_string_with_paren_and_comma_in_annotation ===
// multi-fix-expected
class InputRecordFormattingFixComponentStringWithParenAndCommaInAnnotationSliceViolation {
	@interface A { String value(); }

	record R(@A(")a, (b") int a, // violation: First record component must not share the line with the opening paren.
			int b) {} // violation: Last record component must not share the line with the closing paren.
}
// === end ===

// === case: fix_component_text_block_in_annotation_spans_lines_skipped ===
// skip-reason: cannot reformat the record header: it spans a multi-line comment or text block
class InputRecordFormattingFixComponentTextBlockInAnnotationSliceViolation {
	@interface A { String value(); }

	record R(
		@A("""
			x""") int a,
		int b) {} // violation: Last record component must not share the line with the closing paren.
}
// === end ===

// === case: fix_component_text_block_interior_holds_record_header_skipped ===
// skip-reason: cannot reformat the record header: it spans a multi-line comment or text block
class InputRecordFormattingFixComponentTextBlockInteriorHoldsRecordHeaderSkippedSliceViolation {
	@interface A { String value(); }

	record R(
			@A("""
				record X(1,2)
				""") int a,
			int b) {} // violation: Last record component must not share the line with the closing paren.
}
// === end ===

// === case: fix_component_triple_closing_generics ===
// multi-fix-expected
class InputRecordFormattingFixComponentTripleClosingGenericsSliceViolation {
	record R(java.util.Map<String, java.util.Map<String, java.util.List<Integer>>> m, // violation: First record component must not share the line with the opening paren.
			int x) {} // violation: Last record component must not share the line with the closing paren.
}
// === end ===

// === case: fix_component_type_parameters_wrap ===
// multi-fix-expected
class InputRecordFormattingFixComponentTypeParametersWrapSliceViolation {
	record R<A,
			B>(A a, // violation: First record component must not share the line with the opening paren.
			B b) {} // violation: Last record component must not share the line with the closing paren.
}
// === end ===

// === case: fix_component_type_wrapped_after_dot ===
// multi-fix-expected
class InputRecordFormattingFixComponentTypeWrappedAfterDotSliceViolation {
	record R(int a, // violation: First record component must not share the line with the opening paren.
			java.
					util.List<String> b) {} // violation: Last record component must not share the line with the closing paren.
}
// === end ===

// === case: fix_component_type_wrapped_before_dot ===
// multi-fix-expected
class InputRecordFormattingFixComponentTypeWrappedBeforeDotSliceViolation {
	record R(int a, // violation: First record component must not share the line with the opening paren.
			java
					.util.List<String> b) {} // violation: Last record component must not share the line with the closing paren.
}
// === end ===

// === case: fix_component_varargs ===
// multi-fix-expected
class InputRecordFormattingFixComponentVarargsSliceViolation {
	record R(int a, // violation: First record component must not share the line with the opening paren.
			int... rest) {} // violation: Last record component must not share the line with the closing paren.
}
// === end ===

// === case: fix_component_varargs_wrapped_after_ellipsis ===
// multi-fix-expected
class InputRecordFormattingFixComponentVarargsWrappedAfterEllipsisSliceViolation {
	record R(int a, // violation: First record component must not share the line with the opening paren.
			int... // violation: Last record component must not share the line with the closing paren.
					rest) {}
}
// === end ===

// === case: fix_component_with_annotation_comparison_in_generic_bound ===
// multi-fix-expected
class InputRecordFormattingFixComponentWithAnnotationComparisonInGenericBoundSliceViolation {
	@interface A { int value(); }

	record R<T extends @A(1 < 2) Object>(T a, // violation: First record component must not share the line with the opening paren.
		T b) {} // violation: Last record component must not share the line with the closing paren.
}
// === end ===

// === case: fix_component_with_annotation_greater_than_in_generic_bound ===
// multi-fix-expected
class InputRecordFormattingFixComponentWithAnnotationGreaterThanInGenericBoundSliceViolation {
	@interface A { int value(); }

	record R<T extends @A(5 > 0) Object>(T a, // violation: First record component must not share the line with the opening paren.
		T b) {} // violation: Last record component must not share the line with the closing paren.
}
// === end ===

// === case: fix_component_with_block_comment_in_header ===
// multi-fix-expected
class InputRecordFormattingFixComponentWithBlockCommentInHeaderSliceViolation {
	record R(int a, // violation: First record component must not share the line with the opening paren.
	/* note */
		int b) {} // violation: Last record component must not share the line with the closing paren.
}
// === end ===

// === case: fix_component_with_bounded_generic ===
// multi-fix-expected
class InputRecordFormattingFixComponentWithBoundedGenericSliceViolation {
	record R<T extends java.util.Map<K, V>>(T a, // violation: First record component must not share the line with the opening paren.
		T b) {} // violation: Last record component must not share the line with the closing paren.
}
// === end ===

// === case: fix_component_with_generic_type_arg ===
// multi-fix-expected
class InputRecordFormattingFixComponentWithGenericTypeArgSliceViolation {
	record R(java.util.Map<String, Integer> m, // violation: First record component must not share the line with the opening paren.
		int x) {} // violation: Last record component must not share the line with the closing paren.
}
// === end ===

// === case: fix_component_with_string_containing_record_on_prior_line ===
// multi-fix-expected
class InputRecordFormattingFixComponentWithStringContainingRecordOnPriorLineSliceViolation {
	String s = "record FAKE(int x)";

	record Real(int a, // violation: First record component must not share the line with the opening paren.
		int b) {} // violation: Last record component must not share the line with the closing paren.
}
// === end ===

// A column counts code points, so the fixer's brace dispatch converts before indexing the line.
// Without that a supplementary character earlier on the line shifts the index onto the cuddled
// inner brace, and the static block gets split instead of the record's own body. This pair is the
// ASCII control; the astral twin is fix_supplementary_cuddled_inner_brace.
// === case: fix_cuddled_inner_brace ===
class InputRecordFormattingFixCuddledInnerBraceSliceViolation {
	record R(int a) { static { init("x");}} // violation: Non-empty record body must place '}' on its own line.
}
// === end ===

// === case: fix_empty_body_braces_split ===
class InputRecordFormattingFixEmptyBodyBracesSplitSliceViolation {
	record R(int a) {
	} // violation: Empty record body must be '{}' on one line.
}
// === end ===

// === case: fix_empty_body_braces_split_open_line_has_block_comment ===
class InputRecordFormattingFixEmptyBodyBracesSplitOpenLineHasBlockCommentSliceViolation {
	record R(int a) /* { */ {
	} // violation: Empty record body must be '{}' on one line.
}
// === end ===

// === case: fix_empty_body_braces_split_trailing_content ===
// skip-reason: cannot collapse the empty record body: content around its braces would be lost
class InputRecordFormattingFixEmptyBodyBracesSplitTrailingContentSliceViolation {
	record R(int a) {
	} // note // violation: Empty record body must be '{}' on one line.
}
// === end ===

// === case: fix_implements_multi_line ===
interface InputRecordFormattingFixImplementsMultiLineFoo {}

class InputRecordFormattingFixImplementsMultiLineSliceViolation {
	record R(int a) implements
			InputRecordFormattingFixImplementsMultiLineFoo
	{} // violation: Record opening brace must be on the same line as the closing paren (or implements clause).
}
// === end ===

// === case: fix_implements_no_space ===
interface InputRecordFormattingFixImplementsNoSpaceFoo {}

class InputRecordFormattingFixImplementsNoSpaceSliceViolation {
	record R(int a) implements InputRecordFormattingFixImplementsNoSpaceFoo{} // violation: Record opening brace must have exactly one space before it.
}
// === end ===

// === case: fix_no_space_before_brace ===
class InputRecordFormattingFixNoSpaceBeforeBraceSliceViolation {
	record R(int a){} // violation: Record opening brace must have exactly one space before it.
}
// === end ===

// === case: fix_non_empty_body_block_comment_containing_brace ===
class InputRecordFormattingFixNonEmptyBodyBlockCommentContainingBraceSliceViolation {
	record R(int a) { /* } { */ int x = 1; } // violation: Non-empty record body must place '}' on its own line.
}
// === end ===

// === case: fix_non_empty_body_char_literal_containing_brace ===
class InputRecordFormattingFixNonEmptyBodyCharLiteralContainingBraceSliceViolation {
	record R(int a) { char c = '}'; } // violation: Non-empty record body must place '}' on its own line.
}
// === end ===

// === case: fix_non_empty_body_same_line ===
class InputRecordFormattingFixNonEmptyBodySameLineSliceViolation {
	record R(int a) { void m() {} } // violation: Non-empty record body must place '}' on its own line.
}
// === end ===

// === case: fix_non_empty_body_string_containing_brace ===
class InputRecordFormattingFixNonEmptyBodyStringContainingBraceSliceViolation {
	record R(int a) { String s = "{"; } // violation: Non-empty record body must place '}' on its own line.
}
// === end ===

// === case: fix_open_brace_after_line_comment ===
// skip-reason: cannot move the opening brace: its anchor line ends in a comment or an unterminated literal
class InputRecordFormattingFixOpenBraceAfterLineCommentSliceViolation {
	record R(int a) // note
	{} // violation: Record opening brace must be on the same line as the closing paren (or implements clause).
}
// === end ===

// === case: fix_open_brace_after_terminated_block_comment ===
class InputRecordFormattingFixOpenBraceAfterTerminatedBlockCommentSliceViolation {
	record R(int a) /* note */
	{} // violation: Record opening brace must be on the same line as the closing paren (or implements clause).
}
// === end ===

// The check's spacing read converts the column too, so these fire for the real reason (zero and
// two spaces) rather than because the astral character shifted the index. Their clean partners are
// SupplementaryCommentBeforeBraceA and friends in cases.clean.java.
// === case: fix_open_brace_comment_on_both_lines ===
class InputRecordFormattingFixOpenBraceCommentOnBothLinesSliceViolation {
	record R(int a) /* c */
	/* d */ {} // violation: Record opening brace must be on the same line as the closing paren (or implements clause).
}
// === end ===

// === case: fix_open_brace_comment_on_brace_line ===
class InputRecordFormattingFixOpenBraceCommentOnBraceLineSliceViolation {
	record R(int a)
	/* c */ {} // violation: Record opening brace must be on the same line as the closing paren (or implements clause).
}
// === end ===

// === case: fix_open_brace_comment_on_brace_line_implements ===
class InputRecordFormattingFixOpenBraceCommentOnBraceLineImplementsSliceViolation {
	record R(int a) implements Foo
	/* c */ {} // violation: Record opening brace must be on the same line as the closing paren (or implements clause).
}
// === end ===

// === case: fix_open_brace_comment_on_brace_line_no_space ===
class InputRecordFormattingFixOpenBraceCommentOnBraceLineNoSpaceSliceViolation {
	record R(int a)
	/* c */{} // violation: Record opening brace must be on the same line as the closing paren (or implements clause).
}
// === end ===

// === case: fix_open_brace_comment_on_brace_line_with_body ===
class InputRecordFormattingFixOpenBraceCommentOnBraceLineWithBodySliceViolation {
	record R(int a)
	/* c */ { // violation: Record opening brace must be on the same line as the closing paren (or implements clause).
		void m() {}
	}
}
// === end ===

// === case: fix_open_brace_comment_own_line ===
class InputRecordFormattingFixOpenBraceCommentOwnLineSliceViolation {
	record R(int a)
	/* c */
	{} // violation: Record opening brace must be on the same line as the closing paren (or implements clause).
}
// === end ===

// === case: fix_open_brace_line_comment_own_line_skipped ===
// skip-reason: cannot move the opening brace: its anchor line ends in a comment or an unterminated literal
class InputRecordFormattingFixOpenBraceLineCommentOwnLineSkippedSliceViolation {
	record R(int a)
	// c
	{} // violation: Record opening brace must be on the same line as the closing paren (or implements clause).
}
// === end ===

// === case: fix_open_brace_multiline_comment_between_skipped ===
// skip-reason: cannot move the opening brace: a block comment spanning lines sits between the record header and the brace
class InputRecordFormattingFixOpenBraceMultilineCommentBetweenSkippedSliceViolation {
	record R(int a)
	/* c
		d */
	{} // violation: Record opening brace must be on the same line as the closing paren (or implements clause).
}
// === end ===

// === case: fix_open_brace_multiline_comment_ending_on_brace_line_skipped ===
// skip-reason: cannot move the opening brace: a block comment spanning lines sits between the record header and the brace
class InputRecordFormattingFixOpenBraceMultilineCommentEndingOnBraceLineSkippedSliceViolation {
	record R(int a) /* c
		d */ {} // violation: Record opening brace must be on the same line as the closing paren (or implements clause).
}
// === end ===

// === case: fix_open_brace_two_comments_own_line ===
class InputRecordFormattingFixOpenBraceTwoCommentsOwnLineSliceViolation {
	record R(int a)
	/* c */
	/* d */
	{} // violation: Record opening brace must be on the same line as the closing paren (or implements clause).
}
// === end ===

// === case: fix_supplementary_comment_no_space ===
class InputRecordFormattingFixSupplementaryCommentNoSpaceSliceViolation {
	record R(int a) /* 𝐀 */{} // violation: Record opening brace must have exactly one space before it.
}
// === end ===

// === case: fix_supplementary_comment_two_spaces ===
class InputRecordFormattingFixSupplementaryCommentTwoSpacesSliceViolation {
	record R(int a) /* 𝐀 */  {} // violation: Record opening brace must have exactly one space before it.
}
// === end ===

// === case: fix_supplementary_cuddled_inner_brace ===
class InputRecordFormattingFixSupplementaryCuddledInnerBraceSliceViolation {
	record R(int a) { static { init("𝐀");}} // violation: Non-empty record body must place '}' on its own line.
}
// === end ===

// === case: fix_tab_before_brace ===
class InputRecordFormattingFixTabBeforeBraceSliceViolation {
	record R(int a)	{} // violation: Record opening brace must have exactly one space before it.
}
// === end ===

// === case: fix_two_spaces_before_brace ===
class InputRecordFormattingFixTwoSpacesBeforeBraceSliceViolation {
	record R(int a)  {} // violation: Record opening brace must have exactly one space before it.
}
// === end ===