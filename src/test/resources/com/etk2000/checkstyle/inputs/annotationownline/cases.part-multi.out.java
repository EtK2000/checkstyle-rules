package com.etk2000.checkstyle.inputs.annotationownline;

@interface A {}
@interface B {}
@interface C {}
@interface V {
	String[] value();
}
@interface Ä {}

// === case: multi_line_closing_on_declaration_line_after_own_line_annotation ===
class InputAnnotationOwnLineMultiLineClosingOnDeclarationLineAfterOwnLineAnnotationViolation {
	@A
	@V({
		"a"
	}) void f() {}
}
// === end ===

// === case: multi_line_closing_on_declaration_line_class ===
class InputAnnotationOwnLineMultiLineClosingOnDeclarationLineClassViolation {
	@V({
		"a"
	}) class Inner {}
}
// === end ===

// === case: multi_line_closing_on_declaration_line_enum_constant ===
enum InputAnnotationOwnLineMultiLineClosingOnDeclarationLineEnumConstantViolation {
	@V({
		"a"
	}) FIRST
}
// === end ===

// === case: multi_line_closing_on_declaration_line_field ===
class InputAnnotationOwnLineMultiLineClosingOnDeclarationLineFieldViolation {
	@V({
		"a"
	}) int field;
}
// === end ===

// === case: multi_line_closing_on_declaration_line_modifier ===
class InputAnnotationOwnLineMultiLineClosingOnDeclarationLineModifierViolation {
	@V({
		"a"
	}) public void f() {}
}
// === end ===

// === case: multi_line_closing_on_declaration_line_with_same_line_annotation ===
class InputAnnotationOwnLineMultiLineClosingOnDeclarationLineWithSameLineAnnotationViolation {
	@interface Z {}

	@V({ "a" })
	@Z
	void f() {}
}
// === end ===

// === case: multiple_blank_lines_below ===
class InputAnnotationOwnLineMultipleBlankLinesBelowViolation {
	@A
	@B
	void f() {}
}
// === end ===

// === case: multiple_blank_lines_below_then_blank_after_target ===
class InputAnnotationOwnLineMultipleBlankLinesBelowThenBlankAfterTargetViolation {
	@A
	int x;

	void f() {}
}
// === end ===

// === case: multiple_leading_and_embedded_annotations ===
class InputAnnotationOwnLineMultipleLeadingAndEmbeddedAnnotationsViolation {
	@interface D {}

	void m() {
		@A
		@B
		@C
		@D
		final var x = 1;
	}
}
// === end ===

// === case: multiple_positions_all_three ===
class InputAnnotationOwnLineMultiplePositionsAllThreeViolation {
	@A
	@B
	@C
	static final int v = 0;
}
// === end ===

// === case: multiple_positions_between_and_after ===
class InputAnnotationOwnLineMultiplePositionsBetweenAndAfterViolation {
	@A
	@B
	static final int v = 0;
}
// === end ===

// === case: multiple_positions_between_only ===
class InputAnnotationOwnLineMultiplePositionsBetweenOnlyViolation {
	@A
	static final int v = 0;
}
// === end ===

// === case: multiple_positions_leading_and_after ===
class InputAnnotationOwnLineMultiplePositionsLeadingAndAfterViolation {
	@A
	@B
	static final int v = 0;
}
// === end ===

// === case: multiple_positions_leading_and_between ===
class InputAnnotationOwnLineMultiplePositionsLeadingAndBetweenViolation {
	@A
	@B
	static final int v = 0;
}
// === end ===

// === case: multiple_spaces_between_annotations ===
class InputAnnotationOwnLineMultipleSpacesBetweenAnnotationsViolation {
	@A
	@B
	void f() {}
}
// === end ===