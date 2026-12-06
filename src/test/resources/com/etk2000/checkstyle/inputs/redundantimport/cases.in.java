package com.etk2000.checkstyle.inputs.redundantimport;

// === case: delete_first_line ===
// imports: import java.lang.String; // violation: Redundant import from the java.lang package - java.lang.String.
class InputDeleteFirstLine {}
// === end ===

// === case: duplicate_on_the_same_line ===
// imports: import java.util.List; import java.util.List; // violation: Duplicate import to line 1 - java.util.List.
class InputDuplicateOnTheSameLine {
	List<String> names;
}
// === end ===

// === case: trailing_line_comment_goes_with_the_import ===
// imports: import java.lang.String; // note // violation: Redundant import from the java.lang package - java.lang.String.
class InputTrailingLineCommentGoesWithTheImport {
	String name;
}
// === end ===

// === case: two_imports_on_a_line_delete_only_the_reported_one ===
// imports: import java.util.List; import java.lang.String; // violation: Redundant import from the java.lang package - java.lang.String.
class InputTwoImportsOnALineDeleteOnlyTheReportedOne {
	List<String> names;
}
// === end ===