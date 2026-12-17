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

// === case: embedded_qualified_annotation ===
// imports: javax.annotation.Nonnull
class InputAnnotationOwnLineEmbeddedQualifiedAnnotationViolation {
	void m() {
		@Nonnull
		final var x = "";
	}
}
// === end ===

// === case: own_line_split_qualified_name ===
// imports: java.util.List
class InputAnnotationOwnLineOwnLineSplitQualifiedNameViolation {
	@A
	List<String> field;
}
// === end ===

// === case: qualified_annotation ===
// imports: javax.annotation.Nonnull
abstract class InputAnnotationOwnLineQualifiedAnnotationBase {
	abstract void f();
}

class InputAnnotationOwnLineQualifiedAnnotationViolation extends InputAnnotationOwnLineQualifiedAnnotationBase {
	@Nonnull
	@Override
	void f() {}
}
// === end ===