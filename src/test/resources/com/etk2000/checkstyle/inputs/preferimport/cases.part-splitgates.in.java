package com.etk2000.checkstyle.inputs.preferimport;

// === case: split_fold_inherited_member_type_unknown_warns ===
// imports: java.lang.Thread.State
class InputPreferImportSplitFoldInheritedMemberTypeUnknownWarnsSliceViolation {
	static class Sub extends MissingSupertype {
		java.lang.
				Thread.State state; // violation (warning): Consider an import instead of fully qualified name 'java.lang.Thread.State'; a class this file cannot read may give the short name another meaning.
	}
}
// === end ===

// === case: split_fold_java_lang_foreign_wildcard_warns ===
// imports: foo.*
class InputPreferImportSplitFoldJavaLangForeignWildcardWarnsSliceViolation {
	java.lang. // violation (warning): Consider an import instead of fully qualified name 'java.lang.Runnable'; a class this file cannot read may give the short name another meaning.
			Runnable task;
}
// === end ===

// === case: split_fold_member_type_strips ===
// package: com.etk2000.checkstyle.inputs.preferimport
class InputPreferImportSplitFoldMemberTypeStripsSliceViolation {
	static class Leaf {}

	com.etk2000.checkstyle.inputs.preferimport.InputPreferImportSplitFoldMemberTypeStripsSliceViolation. // violation: Use an import instead of fully qualified name 'com.etk2000.checkstyle.inputs.preferimport.InputPreferImportSplitFoldMemberTypeStripsSliceViolation.Leaf'.
			Leaf leaf;
}
// === end ===

// === case: split_fold_static_import_unknown_warns ===
// imports: static com.unknown.Missing.*
class InputPreferImportSplitFoldStaticImportUnknownWarnsSliceViolation {
	java.lang. // violation (warning): Consider an import instead of fully qualified name 'java.lang.Runnable'; a class this file cannot read may give the short name another meaning.
			Runnable task;
}
// === end ===

// === case: split_fold_wildcard_strips ===
// imports: java.util.*
class InputPreferImportSplitFoldWildcardStripsSliceViolation {
	java.util. // violation: Use an import instead of fully qualified name 'java.util.Map'.
			Map<String, Integer> field;
}
// === end ===