// === case: prev_line_annotation_with_semicolon_in_string ===
class InputFieldConsolidationViolationPrevLineAnnotationSemicolonInString {
	@SuppressWarnings("a;b")
	int alpha, beta;
}
// === end ===

// === case: prev_line_char_literal_with_escaped_backslash ===
@interface Ann {
	char value();
}

class InputFieldConsolidationViolationPrevLineCharEscapedBackslash {
	@Ann('\\')
	int alpha, beta;
}
// === end ===

// === case: prev_line_char_literal_with_escaped_quote ===
@interface Ann {
	char value();
}

class InputFieldConsolidationViolationPrevLineCharEscapedQuote {
	@Ann('\'')
	int alpha, beta;
}
// === end ===

// === case: prev_line_char_literal_with_semicolon ===
@interface Ann {
	char value();
}

class InputFieldConsolidationViolationPrevLineCharSemicolon {
	@Ann(';')
	int alpha, beta;
}
// === end ===

// === case: violation_line_block_comment_inside_char_literal_proceeds ===
@interface Ann {
	char value();
}

class InputFieldConsolidationViolationBlockCommentInsideCharLiteral {
	@Ann('/')
	int alpha, beta;
}
// === end ===

// === case: violation_line_block_comment_inside_escaped_string_proceeds ===
class InputFieldConsolidationViolationBlockCommentInsideEscapedString {
	@SuppressWarnings("a\"/*b")
	int alpha, beta;
}
// === end ===

// === case: violation_line_block_comment_inside_string_proceeds ===
class InputFieldConsolidationViolationBlockCommentInsideString {
	@SuppressWarnings("a/*b")
	int alpha, beta;
}
// === end ===

// === case: with_escaped_quote_in_annotation_string ===
class InputFieldConsolidationViolationWithEscapedQuoteInAnn {
	@SuppressWarnings("a\"b")
	int alpha, beta;
}
// === end ===

// === case: wrapped_annotation_array_closes_on_violation_line_merges ===
class InputFieldConsolidationViolationWrappedAnnotationArrayClosesOnViolationLineMerges {
	@SuppressWarnings({"a", "b"})
	int alpha, beta;
}
// === end ===

// === case: wrapped_annotation_closes_on_stacked_line_merges ===
@interface Element {
	int value();
}

@interface Outer {
	Element[] value();
}

class InputFieldConsolidationViolationWrappedAnnotationClosesOnStackedLineMerges {
	@Outer({@Element(1), @Element(2), @Element(3)})
	int alpha, beta;
}
// === end ===

// === case: wrapped_annotation_closes_on_violation_line_merges ===
@interface Size {
	int max();

	String message() default "";

	int min();
}

class InputFieldConsolidationViolationWrappedAnnotationClosesOnViolationLineMerges {
	@Size(min = 1, max = 10, message = "m")
	String alpha, beta;
}
// === end ===

// === case: wrapped_annotation_two_lines_merges ===
@interface Size {
	int max();

	String message() default "";

	int min();
}

class InputFieldConsolidationViolationWrappedAnnotationTwoLinesMerges {
	@Size(min = 1, max = 10)
	String alpha, beta;
}
// === end ===