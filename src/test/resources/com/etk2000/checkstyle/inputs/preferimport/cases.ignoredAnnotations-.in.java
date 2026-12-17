package com.etk2000.checkstyle.inputs.preferimport;

// === case: ignored_annotations_empty_reports_literal ===
// imports: com.etk2000.jia.Import
// imports: com.etk2000.jia.Imports
@Import(type = java.util.List.class, as = "L") // violation: Use an import instead of fully qualified name 'java.util.List'.
class InputPreferImportIgnoredAnnotationsEmptyReportsLiteralSliceViolation {}

@Imports({@Import(type = java.util.Map.class, as = "M"), @Import(type = java.util.Set.class, as = "S")}) // violation: Use an import instead of fully qualified name 'java.util.Map'. // violation: Use an import instead of fully qualified name 'java.util.Set'.
class InputPreferImportIgnoredAnnotationsEmptyReportsLiteralArray {}
// === end ===