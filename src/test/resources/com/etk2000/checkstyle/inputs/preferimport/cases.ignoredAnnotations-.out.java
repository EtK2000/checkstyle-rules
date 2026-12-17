package com.etk2000.checkstyle.inputs.preferimport;

// === case: ignored_annotations_empty_reports_literal ===
// imports: com.etk2000.jia.Import
// imports: com.etk2000.jia.Imports
// imports: java.util.List
// imports: java.util.Map
// imports: java.util.Set
@Import(type = List.class, as = "L")
class InputPreferImportIgnoredAnnotationsEmptyReportsLiteralSliceViolation {}

@Imports({@Import(type = Map.class, as = "M"), @Import(type = Set.class, as = "S")})
class InputPreferImportIgnoredAnnotationsEmptyReportsLiteralArray {}
// === end ===