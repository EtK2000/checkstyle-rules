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
	@V({ // violation (warning): Annotation '@V' must be on its own line.
		"a"
	}) void f() {}
}
// === end ===

// === case: multi_line_closing_on_declaration_line_class ===
class InputAnnotationOwnLineMultiLineClosingOnDeclarationLineClassViolation {
	@V({ // violation (warning): Annotation '@V' must be on its own line.
		"a"
	}) class Inner {}
}
// === end ===

// === case: multi_line_closing_on_declaration_line_enum_constant ===
enum InputAnnotationOwnLineMultiLineClosingOnDeclarationLineEnumConstantViolation {
	@V({ // violation (warning): Annotation '@V' must be on its own line.
		"a"
	}) FIRST
}
// === end ===

// === case: multi_line_closing_on_declaration_line_field ===
class InputAnnotationOwnLineMultiLineClosingOnDeclarationLineFieldViolation {
	@V({ // violation (warning): Annotation '@V' must be on its own line.
		"a"
	}) int field;
}
// === end ===

// === case: multi_line_closing_on_declaration_line_modifier ===
class InputAnnotationOwnLineMultiLineClosingOnDeclarationLineModifierViolation {
	@V({ // violation (warning): Annotation '@V' must be on its own line.
		"a"
	}) public void f() {}
}
// === end ===

// === case: multi_line_closing_on_declaration_line_with_same_line_annotation ===
class InputAnnotationOwnLineMultiLineClosingOnDeclarationLineWithSameLineAnnotationViolation {
	@interface Z {}

	@V({ // violation (warning): Annotation '@V' must be on its own line.
		"a"
	}) @Z void f() {} // violation: Annotation '@Z' must be on its own line.
}
// === end ===

// === case: multiple_blank_lines_below ===
class InputAnnotationOwnLineMultipleBlankLinesBelowViolation {
	@A // violation: Annotation '@A' must not be followed by a blank line.


	@B
	void f() {}
}
// === end ===

// === case: multiple_blank_lines_below_then_blank_after_target ===
class InputAnnotationOwnLineMultipleBlankLinesBelowThenBlankAfterTargetViolation {
	@A // violation: Annotation '@A' must not be followed by a blank line.


	int x;

	void f() {}
}
// === end ===

// === case: multiple_leading_and_embedded_annotations ===
class InputAnnotationOwnLineMultipleLeadingAndEmbeddedAnnotationsViolation {
	@interface D {}

	void m() {
		@D @C final @B @A var x = 1; // violation: Annotation '@D' must be on its own line. // violation: Annotation '@C' must appear before '@D' (alphabetical order). // violation: Annotation '@B' must appear before '@C' (alphabetical order). // violation: Annotation '@A' must appear before '@B' (alphabetical order).
	}
}
// === end ===

// === case: multiple_positions_all_three ===
class InputAnnotationOwnLineMultiplePositionsAllThreeViolation {
	@A static @B final @C int v = 0; // violation: Annotation '@A' must be on its own line.
}
// === end ===

// === case: multiple_positions_between_and_after ===
class InputAnnotationOwnLineMultiplePositionsBetweenAndAfterViolation {
	static @A final @B int v = 0; // violation: Annotation '@A' must be on its own line.
}
// === end ===

// === case: multiple_positions_between_only ===
class InputAnnotationOwnLineMultiplePositionsBetweenOnlyViolation {
	static @A final int v = 0; // violation: Annotation '@A' must be on its own line.
}
// === end ===

// === case: multiple_positions_leading_and_after ===
class InputAnnotationOwnLineMultiplePositionsLeadingAndAfterViolation {
	@A static final @B int v = 0; // violation: Annotation '@A' must be on its own line.
}
// === end ===

// === case: multiple_positions_leading_and_between ===
class InputAnnotationOwnLineMultiplePositionsLeadingAndBetweenViolation {
	@A static @B final int v = 0; // violation: Annotation '@A' must be on its own line.
}
// === end ===

// === case: multiple_spaces_between_annotations ===
class InputAnnotationOwnLineMultipleSpacesBetweenAnnotationsViolation {
	@A    @B void f() {} // violation: Annotation '@A' must be on its own line.
}
// === end ===