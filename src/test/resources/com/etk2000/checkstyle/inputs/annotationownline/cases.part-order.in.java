package com.etk2000.checkstyle.inputs.annotationownline;

@interface A {}
@interface B {}
@interface C {}
@interface V {
	String[] value();
}
@interface Ä {}

// === case: order ===
class InputAnnotationOwnLineOrderViolation {
	@C
	@B // violation: Annotation '@B' must appear before '@C' (alphabetical order).
	@A // violation: Annotation '@A' must appear before '@B' (alphabetical order).
	void reverseOrder() {}
}
// === end ===

// === case: order_annotation_field ===
@interface InputAnnotationOwnLineOrderAnnotationFieldViolation {
	@B
	@A // violation: Annotation '@A' must appear before '@B' (alphabetical order).
	int priority();
}
// === end ===

// === case: order_annotation_type ===
class InputAnnotationOwnLineOrderAnnotationTypeViolation {
	@B
	@A // violation: Annotation '@A' must appear before '@B' (alphabetical order).
	@interface Meta {}
}
// === end ===

// === case: order_argument_bearing ===
class InputAnnotationOwnLineOrderArgumentBearingViolation {
	@interface A {
		String[] value();
	}

	@B
	@A({"x"}) // violation: Annotation '@A' must appear before '@B' (alphabetical order).
	void f() {}
}
// === end ===

// === case: order_case_insensitive ===
class InputAnnotationOwnLineOrderCaseInsensitiveViolation {
	@interface a {}

	@B
	@a // violation: Annotation '@a' must appear before '@B' (alphabetical order).
	void f() {}
}
// === end ===

// === case: order_case_insensitive_lowercase_first_not_reported ===
class InputAnnotationOwnLineOrderCaseInsensitiveLowercaseFirstNotReportedViolation {
	@interface a {}

	@a
	@B
	void f() {}
}
// === end ===

// === case: order_case_insensitive_tie_not_reported ===
class InputAnnotationOwnLineOrderCaseInsensitiveTieNotReportedViolation {
	@interface a {}

	@a
	@A
	void f() {}

	@A
	@a
	void g() {}
}
// === end ===

// === case: order_class ===
class InputAnnotationOwnLineOrderClassViolation {
	@B
	@A // violation: Annotation '@A' must appear before '@B' (alphabetical order).
	static class Inner {}
}
// === end ===

// === case: order_comment_line_between_annotations ===
class InputAnnotationOwnLineOrderCommentLineBetweenAnnotationsViolation {
	@B
	/* why A */
	@A // violation: Annotation '@A' must appear before '@B' (alphabetical order).
	void f() {}
}
// === end ===

// === case: order_compact_ctor ===
record InputAnnotationOwnLineOrderCompactCtorViolation(int value) {
	@B
	@A // violation: Annotation '@A' must appear before '@B' (alphabetical order).
	InputAnnotationOwnLineOrderCompactCtorViolation {}
}
// === end ===

// === case: order_ctor ===
class InputAnnotationOwnLineOrderCtorViolation {
	@B
	@A // violation: Annotation '@A' must appear before '@B' (alphabetical order).
	InputAnnotationOwnLineOrderCtorViolation() {}
}
// === end ===

// === case: order_enum ===
class InputAnnotationOwnLineOrderEnumViolation {
	@B
	@A // violation: Annotation '@A' must appear before '@B' (alphabetical order).
	enum Inner {
		X
	}
}
// === end ===

// === case: order_enum_constant ===
enum InputAnnotationOwnLineOrderEnumConstantViolation {
	@B
	@A // violation: Annotation '@A' must appear before '@B' (alphabetical order).
	RED
}
// === end ===

// === case: order_field ===
class InputAnnotationOwnLineOrderFieldViolation {
	@B
	@A // violation: Annotation '@A' must appear before '@B' (alphabetical order).
	int fieldOrder;
}
// === end ===

// === case: order_interface ===
class InputAnnotationOwnLineOrderInterfaceViolation {
	@B
	@A // violation: Annotation '@A' must appear before '@B' (alphabetical order).
	interface Inner {}
}
// === end ===

// === case: order_local ===
class InputAnnotationOwnLineOrderLocalViolation {
	void f() {
		@B
		@A // violation: Annotation '@A' must appear before '@B' (alphabetical order).
		final var local = 1;
		assert local > 0;
	}
}
// === end ===

// === case: order_method_with_three ===
class InputAnnotationOwnLineOrderMethodWithThreeViolation {
	@C
	@A // violation: Annotation '@A' must appear before '@C' (alphabetical order).
	@B
	void methodOrder() {}
}
// === end ===

// === case: order_multi_declarator ===
class InputAnnotationOwnLineOrderMultiDeclaratorViolation {
	@B
	@A // violation: Annotation '@A' must appear before '@B' (alphabetical order).
	int alpha, beta;
}
// === end ===

// === case: order_multi_line_annotation_with_comment ===
class InputAnnotationOwnLineOrderMultiLineAnnotationWithCommentViolation {
	@V({
			/* why */ "a"})
	@B // violation: Annotation '@B' must appear before '@V' (alphabetical order).
	void f() {}
}
// === end ===

// === case: order_non_ascii_name ===
class InputAnnotationOwnLineOrderNonAsciiNameViolation {
	@Ä
	@B // violation: Annotation '@B' must appear before '@Ä' (alphabetical order).
	void f() {}
}
// === end ===

// === case: order_record ===
class InputAnnotationOwnLineOrderRecordViolation {
	@B
	@A // violation: Annotation '@A' must appear before '@B' (alphabetical order).
	record Inner(int x) {}
}
// === end ===

// === case: order_space_after_at ===
class InputAnnotationOwnLineOrderSpaceAfterAtViolation {
	@B
	@ A // violation: Annotation '@A' must appear before '@B' (alphabetical order).
	void f() {}
}
// === end ===

// === case: order_split_argument ===
class InputAnnotationOwnLineOrderSplitArgumentViolation {
	@interface A {
		String[] value();
	}

	@B
	@A({ // violation: Annotation '@A' must appear before '@B' (alphabetical order).
			"x"})
	void f() {}
}
// === end ===

// === case: order_split_qualified_name ===
class InputAnnotationOwnLineOrderSplitQualifiedNameViolation {
	@java.lang
			.Deprecated
	@B // violation: Annotation '@B' must appear before '@Deprecated' (alphabetical order).
	void f() {}
}
// === end ===

// === case: order_text_block_argument ===
class InputAnnotationOwnLineOrderTextBlockArgumentViolation {
	@V("""
			a""")
	@B // violation: Annotation '@B' must appear before '@V' (alphabetical order).
	void f() {}
}
// === end ===

// === case: order_trailing_line_comment ===
class InputAnnotationOwnLineOrderTrailingLineCommentViolation {
	@B // why B
	@A // violation: Annotation '@A' must appear before '@B' (alphabetical order).
	void f() {}
}
// === end ===