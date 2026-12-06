package com.etk2000.checkstyle.inputs.annotationownline;

@interface A {}
@interface B {}
@interface C {}
@interface V {
	String[] value();
}
@interface Ä {}

// === case: annotation_with_char_literal ===
class InputAnnotationOwnLineAnnotationWithCharLiteralViolation {
	@interface A {
		char value();
	}

	@A('x')
	@B
	void f() {}
}
// === end ===

// === case: annotation_with_nested_annotation ===
class InputAnnotationOwnLineAnnotationWithNestedAnnotationViolation {
	@interface A {
		B value();
	}

	@A(@B)
	@C
	void f() {}
}
// === end ===

// === case: annotation_with_nested_parens ===
class InputAnnotationOwnLineAnnotationWithNestedParensViolation {
	@interface A {
		int v();
	}

	@A(v = (1 + 2))
	@B
	void f() {}
}
// === end ===

// === case: annotation_with_string_params ===
abstract class InputAnnotationOwnLineAnnotationWithStringParamsBase {
	abstract void f();
}

class InputAnnotationOwnLineAnnotationWithStringParamsViolation extends InputAnnotationOwnLineAnnotationWithStringParamsBase {
	@Override
	@SuppressWarnings("unchecked")
	void f() {}
}
// === end ===

// === case: blank_after_column_past_last_line_end ===
class InputAnnotationOwnLineBlankAfterColumnPastLastLineEndViolation {
				@V(
"a")
	void f() {}
}
// === end ===

// === case: blank_after_nested_annotation_decoy ===
class InputAnnotationOwnLineBlankAfterNestedAnnotationDecoyViolation {
	@interface V {
		A value();
	}

	@V(
	@A)
	void f() {}
}
// === end ===

// === case: blank_line_after_block_comment_below ===
class InputAnnotationOwnLineBlankLineAfterBlockCommentBelowViolation {
	@A
	/* block */
	void f() {}
}
// === end ===

// === case: blank_line_after_closed_block_comment_on_the_annotation_line ===
class InputAnnotationOwnLineBlankLineAfterClosedBlockCommentOnTheAnnotationLineViolation {
	@A /* note */
	void f() {}
}
// === end ===

// === case: blank_line_after_javadoc_below ===
class InputAnnotationOwnLineBlankLineAfterJavadocBelowViolation {
	@A
	/** Javadoc. */
	void f() {}
}
// === end ===

// === case: blank_line_after_line_comment_below ===
class InputAnnotationOwnLineBlankLineAfterLineCommentBelowViolation {
	@A
	// comment
	void f() {}
}
// === end ===

// === case: blank_line_after_multi_line_block_comment_below ===
class InputAnnotationOwnLineBlankLineAfterMultiLineBlockCommentBelowViolation {
	@A
	/*
	 * comment
	 */
	void f() {}
}
// === end ===

// === case: blank_line_after_multi_line_block_comment_with_internal_blank_below ===
class InputAnnotationOwnLineBlankLineAfterMultiLineBlockCommentWithInternalBlankBelowViolation {
	@A
	/*
	 * comment
	 *
	 * more
	 */
	void f() {}
}
// === end ===

// === case: blank_line_after_trailing_line_comment_on_the_annotation_line ===
class InputAnnotationOwnLineBlankLineAfterTrailingLineCommentOnTheAnnotationLineViolation {
	@A // note /*
	void f() {}
}
// === end ===

// === case: blank_line_before_block_comment_below ===
class InputAnnotationOwnLineBlankLineBeforeBlockCommentBelowViolation {
	@A
	/* block */
	void f() {}
}
// === end ===

// === case: blank_line_before_javadoc_below ===
class InputAnnotationOwnLineBlankLineBeforeJavadocBelowViolation {
	@A
	/** Javadoc. */
	void f() {}
}
// === end ===

// === case: blank_line_before_line_comment_below ===
class InputAnnotationOwnLineBlankLineBeforeLineCommentBelowViolation {
	@A
	// comment
	void f() {}
}
// === end ===

// === case: blank_line_before_multi_line_block_comment_below ===
class InputAnnotationOwnLineBlankLineBeforeMultiLineBlockCommentBelowViolation {
	@A
	/*
	 * comment
	 */
	void f() {}
}
// === end ===

// === case: blank_line_below ===
class InputAnnotationOwnLineBlankLineBelowViolation {
	@A
	@B
	void f() {}
}
// === end ===

// === case: blank_line_below_multi_line_annotation ===
class InputAnnotationOwnLineBlankLineBelowMultiLineAnnotationViolation {
	@V({
		"a"
	})
	void f() {}
}
// === end ===

// === case: blank_line_inside_annotation ===
class InputAnnotationOwnLineBlankLineInsideAnnotationSliceViolation {
	@V({
		"a"
	})
	void f() {}
}
// === end ===

// === case: blank_line_inside_block_comment_no_blank_after ===
class InputAnnotationOwnLineBlankLineInsideBlockCommentNoBlankAfterViolation {
	@A
	@B
	/*

	 */
	void f() {}
}
// === end ===

// === case: blank_line_inside_block_comment_opened_on_the_annotation_line_not_reported ===
class InputAnnotationOwnLineBlankLineInsideBlockCommentOpenedOnTheAnnotationLineNotReportedViolation {
	@A /* first

	   second */
	void f() {}
}
// === end ===

// === case: blankline_blank_before_annotation_field ===
@interface InputAnnotationOwnLineBlanklineBlankBeforeAnnotationFieldViolation {
	@A
	int priority();
}
// === end ===

// === case: blankline_blank_before_annotation_type ===
class InputAnnotationOwnLineBlanklineBlankBeforeAnnotationTypeViolation {
	@A
	@interface Meta {}
}
// === end ===

// === case: blankline_blank_before_class ===
class InputAnnotationOwnLineBlanklineBlankBeforeClassViolation {
	@A
	static class Inner {}
}
// === end ===

// === case: blankline_blank_before_compact_ctor ===
record InputAnnotationOwnLineBlanklineBlankBeforeCompactCtorViolation(int value) {
	@A
	InputAnnotationOwnLineBlanklineBlankBeforeCompactCtorViolation {}
}
// === end ===

// === case: blankline_blank_before_ctor ===
class InputAnnotationOwnLineBlanklineBlankBeforeCtorViolation {
	@A
	InputAnnotationOwnLineBlanklineBlankBeforeCtorViolation() {}
}
// === end ===

// === case: blankline_blank_before_enum ===
class InputAnnotationOwnLineBlanklineBlankBeforeEnumViolation {
	@A
	enum Inner {
		X
	}
}
// === end ===

// === case: blankline_blank_before_enum_constant ===
enum InputAnnotationOwnLineBlanklineBlankBeforeEnumConstantViolation {
	@A
	RED
}
// === end ===

// === case: blankline_blank_before_field ===
class InputAnnotationOwnLineBlanklineBlankBeforeFieldViolation {
	@A
	int f;
}
// === end ===

// === case: blankline_blank_before_interface ===
class InputAnnotationOwnLineBlanklineBlankBeforeInterfaceViolation {
	@A
	interface Inner {}
}
// === end ===

// === case: blankline_blank_before_local ===
class InputAnnotationOwnLineBlanklineBlankBeforeLocalViolation {
	void f() {
		@A
		final var local = 1;
		assert local > 0;
	}
}
// === end ===

// === case: blankline_blank_before_method ===
class InputAnnotationOwnLineBlanklineBlankBeforeMethodViolation {
	@A
	void m() {}
}
// === end ===

// === case: blankline_blank_before_record ===
class InputAnnotationOwnLineBlanklineBlankBeforeRecordViolation {
	@A
	record Inner(int x) {}
}
// === end ===

// === case: blankline_blank_between_annotations ===
class InputAnnotationOwnLineBlanklineBlankBetweenAnnotationsViolation {
	@A
	@B
	int f;
}
// === end ===

// === case: blankline_multi_line_blank_before_method ===
class InputAnnotationOwnLineBlanklineMultiLineBlankBeforeMethodViolation {
	@V({
		"a"
	})
	void m() {}
}
// === end ===

// === case: blankline_multi_line_blank_between_annotations ===
class InputAnnotationOwnLineBlanklineMultiLineBlankBetweenAnnotationsViolation {
	@A
	@V({
		"b"
	})
	void m() {}
}
// === end ===

// === case: embedded_annotation_after_multiple_modifiers ===
class InputAnnotationOwnLineEmbeddedAnnotationAfterMultipleModifiersViolation {
	@A
	private final String field = "";
}
// === end ===

// === case: embedded_annotation_after_static_final ===
class InputAnnotationOwnLineEmbeddedAnnotationAfterStaticFinalViolation {
	@A
	static final int CONST = 1;
}
// === end ===

// === case: embedded_annotation_between_modifiers ===
class InputAnnotationOwnLineEmbeddedAnnotationBetweenModifiersViolation {
	@A
	private final int x = 1;
}
// === end ===

// === case: embedded_annotation_with_array_of_annotations ===
class InputAnnotationOwnLineEmbeddedAnnotationWithArrayOfAnnotationsViolation {
	@interface A {
		B[] value();
	}

	void m() {
		@A({@B, @B})
		final var x = 1;
	}
}
// === end ===

// === case: embedded_annotation_with_at_in_block_comment ===
class InputAnnotationOwnLineEmbeddedAnnotationWithAtInBlockCommentViolation {
	void m() {
		@A
		final var x = /* @ignore */ 1;
	}
}
// === end ===

// === case: embedded_annotation_with_at_in_char ===
class InputAnnotationOwnLineEmbeddedAnnotationWithAtInCharViolation {
	void m() {
		@A
		final var x = '@';
	}
}
// === end ===

// === case: embedded_annotation_with_at_in_line_comment ===
class InputAnnotationOwnLineEmbeddedAnnotationWithAtInLineCommentViolation {
	void m() {
		@A
		final var x = 1; // @ignore
	}
}
// === end ===

// === case: embedded_annotation_with_at_in_string ===
class InputAnnotationOwnLineEmbeddedAnnotationWithAtInStringViolation {
	void m() {
		@A
		final var x = "@email";
	}
}
// === end ===

// === case: embedded_annotation_with_deep_nested_annotation ===
class InputAnnotationOwnLineEmbeddedAnnotationWithDeepNestedAnnotationViolation {
	@interface A {
		B value();
	}

	@interface B {
		String value();
	}

	void m() {
		@A(value = @B("test"))
		final var x = 1;
	}
}
// === end ===

// === case: embedded_annotation_with_escaped_quotes ===
class InputAnnotationOwnLineEmbeddedAnnotationWithEscapedQuotesViolation {
	@interface A {
		String value();
	}

	void m() {
		@A("he said \"hi\"")
		final var x = 1;
	}
}
// === end ===

// === case: embedded_annotation_with_nested_annotation ===
class InputAnnotationOwnLineEmbeddedAnnotationWithNestedAnnotationViolation {
	@interface A {
		B value();
	}

	void m() {
		@A(@B)
		final var x = 1;
	}
}
// === end ===

// === case: embedded_annotation_with_nested_parens ===
class InputAnnotationOwnLineEmbeddedAnnotationWithNestedParensViolation {
	@interface A {
		int v();
	}

	void m() {
		@A(v = (1 + 2))
		final var x = 1;
	}
}
// === end ===

// === case: embedded_annotation_with_tab_separator ===
class InputAnnotationOwnLineEmbeddedAnnotationWithTabSeparatorViolation {
	void m() {
		@A
		final var x = 1;
	}
}
// === end ===

// === case: embedded_annotation_with_value ===
class InputAnnotationOwnLineEmbeddedAnnotationWithValueViolation {
	void m() {
		@SuppressWarnings("unused")
		final var x = 1;
	}
}
// === end ===

// === case: embedded_multiple_annotations_after_final ===
class InputAnnotationOwnLineEmbeddedMultipleAnnotationsAfterFinalViolation {
	void m() {
		@A
		@B
		final var x = 1;
	}
}
// === end ===

// === case: embedded_qualified_annotation ===
class InputAnnotationOwnLineEmbeddedQualifiedAnnotationViolation {
	void m() {
		@javax.annotation.Nonnull
		final var x = "";
	}
}
// === end ===

// === case: embedded_single_annotation_after_final ===
class InputAnnotationOwnLineEmbeddedSingleAnnotationAfterFinalViolation {
	void m() {
		@A
		final var x = 1;
	}
}
// === end ===

// === case: escaped_quote_in_string_param ===
class InputAnnotationOwnLineEscapedQuoteInStringParamViolation {
	@interface A {
		String value();
	}

	@A("he said \"hi\"")
	@B
	void f() {}
}
// === end ===

// === case: internal_blank_after_closed_block_comment ===
class InputAnnotationOwnLineInternalBlankAfterClosedBlockCommentViolation {
	@V({ /* x */
			"a"
	})
	void f() {}
}
// === end ===

// === case: internal_blank_annotation_field ===
@interface InputAnnotationOwnLineInternalBlankAnnotationFieldViolation {
	@V({
		"a"
	})
	int priority();
}
// === end ===

// === case: internal_blank_annotation_type ===
class InputAnnotationOwnLineInternalBlankAnnotationTypeViolation {
	@V({
		"a"
	})
	@interface Meta {}
}
// === end ===

// === case: internal_blank_before_text_block ===
class InputAnnotationOwnLineInternalBlankBeforeTextBlockViolation {
	@V(
			"""
			a""")
	void f() {}
}
// === end ===

// === case: internal_blank_class ===
class InputAnnotationOwnLineInternalBlankClassViolation {
	@V({
		"a"
	})
	static class Inner {}
}
// === end ===

// === case: internal_blank_compact_ctor ===
record InputAnnotationOwnLineInternalBlankCompactCtorViolation(int value) {
	@V({
		"a"
	})
	InputAnnotationOwnLineInternalBlankCompactCtorViolation {}
}
// === end ===

// === case: internal_blank_ctor ===
class InputAnnotationOwnLineInternalBlankCtorViolation {
	@V({
		"a"
	})
	InputAnnotationOwnLineInternalBlankCtorViolation() {}
}
// === end ===

// === case: internal_blank_enum ===
class InputAnnotationOwnLineInternalBlankEnumViolation {
	@V({
		"a"
	})
	enum Inner {
		X
	}
}
// === end ===

// === case: internal_blank_enum_constant ===
enum InputAnnotationOwnLineInternalBlankEnumConstantViolation {
	@V({
		"a"
	})
	RED
}
// === end ===

// === case: internal_blank_field ===
class InputAnnotationOwnLineInternalBlankFieldViolation {
	@V({
		"a"
	})
	int field;
}
// === end ===

// === case: internal_blank_inside_block_comment ===
class InputAnnotationOwnLineInternalBlankInsideBlockCommentViolation {
	@V({ /* x

			y */ "a"
	})
	void f() {}
}
// === end ===

// === case: internal_blank_interface ===
class InputAnnotationOwnLineInternalBlankInterfaceViolation {
	@V({
		"a"
	})
	interface Inner {}
}
// === end ===

// === case: internal_blank_local ===
class InputAnnotationOwnLineInternalBlankLocalViolation {
	void f() {
		@V({
			"a"
		})
		final var local = 1;
		assert local > 0;
	}
}
// === end ===

// === case: internal_blank_record ===
class InputAnnotationOwnLineInternalBlankRecordViolation {
	@V({
		"a"
	})
	record Inner(int x) {}
}
// === end ===

// === case: leading_and_embedded_annotations ===
class InputAnnotationOwnLineLeadingAndEmbeddedAnnotationsViolation {
	void m() {
		@A
		@C
		final var x = 1;
	}
}
// === end ===

// === case: leading_and_embedded_annotations_with_multiple_modifiers ===
class InputAnnotationOwnLineLeadingAndEmbeddedAnnotationsWithMultipleModifiersViolation {
	@A
	@B
	private final String x = "";
}
// === end ===

// === case: own_line_and_order_split_argument ===
class InputAnnotationOwnLineOwnLineAndOrderSplitArgumentViolation {
	@interface A {
		String[] value();
	}

	@A({ "x"})
	@C
	void f() {}
}
// === end ===

// === case: own_line_multi_declarator ===
class InputAnnotationOwnLineOwnLineMultiDeclaratorViolation {
	@A
	@B
	int alpha, beta;
}
// === end ===

// === case: own_line_split_qualified_name ===
class InputAnnotationOwnLineOwnLineSplitQualifiedNameViolation {
	@A
	java.util
			.List<String> field;
}
// === end ===

// === case: qualified_annotation ===
abstract class InputAnnotationOwnLineQualifiedAnnotationBase {
	abstract void f();
}

class InputAnnotationOwnLineQualifiedAnnotationViolation extends InputAnnotationOwnLineQualifiedAnnotationBase {
	@javax.annotation.Nonnull
	@Override
	void f() {}
}
// === end ===

// === case: reorder_block ===
class InputAnnotationOwnLineReorderBlockViolation {
	@A
	@B
	void f() {}
}
// === end ===

// === case: reorder_block_comment_below_no_blank ===
class InputAnnotationOwnLineReorderBlockCommentBelowNoBlankViolation {
	@A
	@B
	// comment
	void f() {}
}
// === end ===

// === case: sameline_compact_constructor ===
class InputAnnotationOwnLineSamelineCompactConstructorViolation {
	record InlineCompact(int v) {
		@A
		InlineCompact {}
	}
}
// === end ===

// === case: sameline_embedded_field_after_final ===
class InputAnnotationOwnLineSamelineEmbeddedFieldAfterFinalViolation {
	@A
	static final int embeddedField = 1;
}
// === end ===

// === case: sameline_enum_constant ===
class InputAnnotationOwnLineSamelineEnumConstantViolation {
	enum Status {
		@A
		ACTIVE
	}
}
// === end ===

// === case: sameline_enum_constant_two_annotations ===
class InputAnnotationOwnLineSamelineEnumConstantTwoAnnotationsViolation {
	enum Status {
		@A
		@B
		INACTIVE
	}
}
// === end ===

// === case: sameline_group_after_block_comment_tail ===
class InputAnnotationOwnLineSamelineGroupAfterBlockCommentTailViolation {
	/* note
	can't */
	@A
	@B
	void f() {}
}
// === end ===

// === case: sameline_inline_constructor ===
class InputAnnotationOwnLineSamelineInlineConstructorViolation {
	@A
	InputAnnotationOwnLineSamelineInlineConstructorViolation() {}
}
// === end ===

// === case: sameline_inline_enum ===
class InputAnnotationOwnLineSamelineInlineEnumViolation {
	@A
	enum InlineEnum {}
}
// === end ===

// === case: sameline_inline_field ===
class InputAnnotationOwnLineSamelineInlineFieldViolation {
	@A
	int inlineField;
}
// === end ===

// === case: sameline_inline_inner_annotation_method ===
class InputAnnotationOwnLineSamelineInlineInnerAnnotationMethodViolation {
	@interface InlineMeta {
		@A
		String value();
	}
}
// === end ===

// === case: sameline_inline_inner_annotation_type ===
class InputAnnotationOwnLineSamelineInlineInnerAnnotationTypeViolation {
	@A
	@interface InlineMeta {}
}
// === end ===

// === case: sameline_inline_inner_interface ===
class InputAnnotationOwnLineSamelineInlineInnerInterfaceViolation {
	@A
	interface InlineInner {}
}
// === end ===

// === case: sameline_inline_method ===
class InputAnnotationOwnLineSamelineInlineMethodViolation {
	@A
	void inlineMethod() {}
}
// === end ===

// === case: sameline_inline_record ===
class InputAnnotationOwnLineSamelineInlineRecordViolation {
	@A
	@B
	record InlineRec(int x) {}
}
// === end ===

// === case: sameline_interior_opener_closed_before_declaration ===
class InputAnnotationOwnLineSamelineInteriorOpenerClosedBeforeDeclarationViolation {
	@B
	/* TODO: make this
	package-private */
	public void f() {}
}
// === end ===

// === case: sameline_interior_opener_closed_before_modifier ===
class InputAnnotationOwnLineSamelineInteriorOpenerClosedBeforeModifierViolation {
	@B
	/* note
	*/
	public static void f() {}
}
// === end ===

// === case: sameline_line_comment_on_modifier ===
class InputAnnotationOwnLineSamelineLineCommentOnModifierViolation {
	@A
	@B
	// TODO: narrow
	public static void f() {}
}
// === end ===

// === case: sameline_local ===
class InputAnnotationOwnLineSamelineLocalViolation {
	void locals() {
		@A
		final var x = "test";
	}
}
// === end ===

// === case: sameline_local_two_annotations ===
class InputAnnotationOwnLineSamelineLocalTwoAnnotationsViolation {
	void locals() {
		@A
		@B
		final var y = 42;
	}
}
// === end ===

// === case: sameline_opened_gap_leading_fragment ===
class InputAnnotationOwnLineSamelineOpenedGapLeadingFragmentViolation {
	@A
	@B
	/* TODO: fix
	this later */
	void f() {}
}
// === end ===

// === case: sameline_three_annotation_field ===
class InputAnnotationOwnLineSamelineThreeAnnotationFieldViolation {
	@A
	@B
	@C
	int allInOne;
}
// === end ===

// === case: sameline_three_annotation_method ===
class InputAnnotationOwnLineSamelineThreeAnnotationMethodViolation {
	@A
	@B
	@C
	void threeAnnotationsMethod() {}
}
// === end ===

// === case: sameline_top_level_class ===
@A
@B
class InputAnnotationOwnLineSamelineTopLevelClassViolation {}
// === end ===

// === case: sameline_trailing_block_comment_opener ===
class InputAnnotationOwnLineSamelineTrailingBlockCommentOpenerViolation {
	@A
	@B
	/* TODO: fix
	this later */
	void f() {}
}
// === end ===

// === case: sameline_two_annotation_field ===
class InputAnnotationOwnLineSamelineTwoAnnotationFieldViolation {
	@A
	@B
	int twoAnnotationsField;
}
// === end ===

// === case: sameline_two_annotation_method ===
class InputAnnotationOwnLineSamelineTwoAnnotationMethodViolation {
	@A
	@B
	void twoAnnotationsMethod() {}
}
// === end ===

// === case: sorts_alphabetically ===
class InputAnnotationOwnLineSortsAlphabeticallyViolation {
	@A
	@B
	@C
	void f() {}
}
// === end ===

// === case: split_annotation_and_declaration ===
class InputAnnotationOwnLineSplitSliceViolation {
	@interface A {}

	@A
	void foo() {}
}
// === end ===

// === case: split_multiple_annotations_and_declaration ===
class InputAnnotationOwnLineSplitMultipleAnnotationsAndDeclarationViolation {
	@A
	@B
	void foo() {}
}
// === end ===

// === case: tab_between_leading_annotations ===
class InputAnnotationOwnLineTabBetweenLeadingAnnotationsViolation {
	@A
	@B
	void f() {}
}
// === end ===