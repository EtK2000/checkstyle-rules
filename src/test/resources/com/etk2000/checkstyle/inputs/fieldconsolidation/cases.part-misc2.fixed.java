// === case: fqn_annotation ===
class InputFieldConsolidationViolationFqnAnnotation {
	@Deprecated
	int alpha, beta;
}
// === end ===

// === case: fqn_type ===
// imports: java.util.List
class InputFieldConsolidationViolationFqnType {
	List<String> alpha, beta;
}
// === end ===

// === case: fqn_type_no_generics ===
class InputFieldConsolidationViolationFqnTypeNoGenerics {
	Object alpha, beta;
}
// === end ===

// === case: later_reader_of_moved_declaration_merges ===
class InputFieldConsolidationViolationLaterReaderOfMovedDeclarationMerges {
	int alpha, beta = 2;
	long copy = beta;
	String label;
}
// === end ===

// === case: named_nested_annotation ===
@interface Container {
	Inner value();
}

@interface Inner {}

class InputFieldConsolidationViolationNamedNestedAnnotation {
	@Container(@Inner)
	int alpha, beta;
}
// === end ===

// === case: nested_qualified_annotation_match ===
// imports: first.Inner
class InputFieldConsolidationViolationNestedQualifiedAnnotationMatch {
	@Container(@Inner)
	int alpha, beta;
}
// === end ===