// === case: ignored_annotations_empty_reports_literal ===
// imports: com.etk2000.jia.Import
// imports: com.etk2000.jia.Imports
@Import(type = java.util.List.class, as = "L")
class InputPreferImportIgnoredAnnotationsEmptyReportsLiteralSliceViolation {}

@Imports({@Import(type = java.util.Map.class, as = "M"), @Import(type = java.util.Set.class, as = "S")})
class InputPreferImportIgnoredAnnotationsEmptyReportsLiteralArray {}
// === end ===