package com.etk2000.checkstyle.inputs.preferstaticimportconstant;

// === case: leading_noinspection_comment_above_with_blank_following_deletes_comment ===
class InputPreferStaticImportConstantLeadingNoinspectionCommentAboveWithBlankFollowingDeletesCommentSliceViolation {
	private static final int Y = 5;
}
// === end ===

// === case: leading_private_field_before_package_private_alias_on_same_line_returns_visibility_skip ===
// skip-reason: cannot replace the alias: it is not private and may be referenced from outside the class
// imports: foo.Foo
class InputPreferStaticImportConstantLeadingPrivateFieldBeforePackagePrivateAliasOnSameLineReturnsVisibilitySkipSliceViolation {
	private int z;
	static final int X = Foo.X;
}
// === end ===