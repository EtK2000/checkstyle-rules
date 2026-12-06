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
	@A
	@B
	@C
	void reverseOrder() {}
}
// === end ===

// === case: order_annotation_field ===
@interface InputAnnotationOwnLineOrderAnnotationFieldViolation {
	@A
	@B
	int priority();
}
// === end ===

// === case: order_annotation_type ===
class InputAnnotationOwnLineOrderAnnotationTypeViolation {
	@A
	@B
	@interface Meta {}
}
// === end ===

// === case: order_argument_bearing ===
class InputAnnotationOwnLineOrderArgumentBearingViolation {
	@interface A {
		String[] value();
	}

	@A({"x"})
	@B
	void f() {}
}
// === end ===

// === case: order_case_insensitive ===
class InputAnnotationOwnLineOrderCaseInsensitiveViolation {
	@interface a {}

	@a
	@B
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
	@A
	@B
	static class Inner {}
}
// === end ===

// === case: order_comment_line_between_annotations ===
class InputAnnotationOwnLineOrderCommentLineBetweenAnnotationsViolation {
	/* why A */
	@A
	@B
	void f() {}
}
// === end ===

// === case: order_compact_ctor ===
record InputAnnotationOwnLineOrderCompactCtorViolation(int value) {
	@A
	@B
	InputAnnotationOwnLineOrderCompactCtorViolation {}
}
// === end ===

// === case: order_ctor ===
class InputAnnotationOwnLineOrderCtorViolation {
	@A
	@B
	InputAnnotationOwnLineOrderCtorViolation() {}
}
// === end ===

// === case: order_enum ===
class InputAnnotationOwnLineOrderEnumViolation {
	@A
	@B
	enum Inner {
		X
	}
}
// === end ===

// === case: order_enum_constant ===
enum InputAnnotationOwnLineOrderEnumConstantViolation {
	@A
	@B
	RED
}
// === end ===

// === case: order_field ===
class InputAnnotationOwnLineOrderFieldViolation {
	@A
	@B
	int fieldOrder;
}
// === end ===

// === case: order_interface ===
class InputAnnotationOwnLineOrderInterfaceViolation {
	@A
	@B
	interface Inner {}
}
// === end ===

// === case: order_local ===
class InputAnnotationOwnLineOrderLocalViolation {
	void f() {
		@A
		@B
		final var local = 1;
		assert local > 0;
	}
}
// === end ===

// === case: order_method_with_three ===
class InputAnnotationOwnLineOrderMethodWithThreeViolation {
	@A
	@B
	@C
	void methodOrder() {}
}
// === end ===

// === case: order_multi_declarator ===
class InputAnnotationOwnLineOrderMultiDeclaratorViolation {
	@A
	@B
	int alpha, beta;
}
// === end ===

// === case: order_multi_line_annotation_with_comment ===
class InputAnnotationOwnLineOrderMultiLineAnnotationWithCommentViolation {
	@B
	@V({
			/* why */ "a"})
	void f() {}
}
// === end ===

// === case: order_non_ascii_name ===
class InputAnnotationOwnLineOrderNonAsciiNameViolation {
	@B
	@Ä
	void f() {}
}
// === end ===

// === case: order_record ===
class InputAnnotationOwnLineOrderRecordViolation {
	@A
	@B
	record Inner(int x) {}
}
// === end ===

// === case: order_space_after_at ===
class InputAnnotationOwnLineOrderSpaceAfterAtViolation {
	@ A
	@B
	void f() {}
}
// === end ===

// === case: order_split_argument ===
class InputAnnotationOwnLineOrderSplitArgumentViolation {
	@interface A {
		String[] value();
	}

	@A({ "x"})
	@B
	void f() {}
}
// === end ===

// === case: order_split_qualified_name ===
class InputAnnotationOwnLineOrderSplitQualifiedNameViolation {
	@B
	@java.lang.Deprecated
	void f() {}
}
// === end ===

// === case: order_text_block_argument ===
class InputAnnotationOwnLineOrderTextBlockArgumentViolation {
	@B
	@V("""
			a""")
	void f() {}
}
// === end ===

// === case: order_trailing_line_comment ===
class InputAnnotationOwnLineOrderTrailingLineCommentViolation {
	@A
	@B // why B
	void f() {}
}
// === end ===