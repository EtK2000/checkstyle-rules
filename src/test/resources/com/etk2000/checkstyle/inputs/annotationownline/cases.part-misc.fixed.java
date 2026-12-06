// === case: embedded_annotation_with_deep_nested_annotation ===
class InputAnnotationOwnLineEmbeddedAnnotationWithDeepNestedAnnotationViolation {
	@interface A {
		B value();
	}

	@interface B {
		String value();
	}

	void m() {
		@A(@B("test"))
		final var x = 1;
	}
}
// === end ===