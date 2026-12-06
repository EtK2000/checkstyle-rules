package com.etk2000.checkstyle.inputs.redundantimport;

// === case: delete_first_line ===
class InputDeleteFirstLine {}
// === end ===

// === case: duplicate_on_the_same_line ===
// imports: java.util.List
class InputDuplicateOnTheSameLine {
	List<String> names;
}
// === end ===

// === case: trailing_line_comment_goes_with_the_import ===
class InputTrailingLineCommentGoesWithTheImport {
	String name;
}
// === end ===

// === case: two_imports_on_a_line_delete_only_the_reported_one ===
// imports: java.util.List
class InputTwoImportsOnALineDeleteOnlyTheReportedOne {
	List<String> names;
}
// === end ===