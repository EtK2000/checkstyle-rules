package com.etk2000.checkstyle.inputs.preferimport;

// === case: split_fold_inherited_member_type_unknown_warns ===
// imports: java.lang.Thread.State
class InputPreferImportSplitFoldInheritedMemberTypeUnknownWarnsSliceViolation {
	static class Sub extends MissingSupertype {
		java.lang.
				Thread.State state;
	}
}
// === end ===

// === case: split_fold_java_lang_foreign_wildcard_warns ===
// imports: foo.*
class InputPreferImportSplitFoldJavaLangForeignWildcardWarnsSliceViolation {
	java.lang.
			Runnable task;
}
// === end ===

// === case: split_fold_member_type_strips ===
// package: com.etk2000.checkstyle.inputs.preferimport
class InputPreferImportSplitFoldMemberTypeStripsSliceViolation {
	static class Leaf {}

	Leaf leaf;
}
// === end ===

// === case: split_fold_static_import_unknown_warns ===
// imports: static com.unknown.Missing.*
class InputPreferImportSplitFoldStaticImportUnknownWarnsSliceViolation {
	java.lang.
			Runnable task;
}
// === end ===

// === case: split_fold_wildcard_strips ===
// imports: java.util.*
class InputPreferImportSplitFoldWildcardStripsSliceViolation {
	Map<String, Integer> field;
}
// === end ===