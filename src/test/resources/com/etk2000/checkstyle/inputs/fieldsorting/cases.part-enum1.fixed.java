package com.etk2000.checkstyle.inputs.fieldsorting;

// === case: enumconstant_annotated_same_line ===
enum InputFieldSortingEnumConstantAnnotatedSameLineSliceViolation {
	@Deprecated
	ZETA,
	ALPHA
}
// === end ===

// === case: enumconstant_annotated_same_line_leading_comment ===
enum InputFieldSortingEnumConstantAnnotatedSameLineLeadingCommentSliceViolation {
	/* keep */ @Deprecated
	ZETA,
	ALPHA
}
// === end ===

// === case: enumconstant_wrong_key_explicit ===
@SuppressWarnings("unused")
enum InputFieldSortingEnumConstantWrongKeyExplicitSliceViolation {
	ZEBRA,
	ALPHA
}
// === end ===