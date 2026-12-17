package com.etk2000.checkstyle.inputs.preferimport;

// === case: ignored_annotations_custom_reports_jia_literal ===
// imports: com.etk2000.jia.Import
@Import(type = java.util.List.class, as = "L") // violation: Use an import instead of fully qualified name 'java.util.List'.
class InputPreferImportIgnoredAnnotationsCustomReportsJiaLiteralSliceViolation {}
// === end ===