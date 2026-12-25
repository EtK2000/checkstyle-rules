package com.etk2000.checkstyle.inputs.preferimport;

// === case: split_name_block_directive_glued_after_break_before_dot_keeps_break_strips ===
// imports: java.util.List
class InputPreferImportSplitNameBlockDirectiveGluedAfterBreakBeforeDotKeepsBreakStripsSliceViolation {
	Object value = java.util
			.List/* NOSONAR */.of(); // violation: Use an import instead of fully qualified name 'java.util.List'.
}
// === end ===

// === case: split_name_block_directive_glued_to_name_end_keeps_break_strips ===
// imports: java.util.List
class InputPreferImportSplitNameBlockDirectiveGluedToNameEndKeepsBreakStripsSliceViolation {
	Object value = java.util. // violation: Use an import instead of fully qualified name 'java.util.List'.
			List/* NOSONAR */.of();
}
// === end ===

// === case: split_name_directive_after_last_line_folds_strips ===
// imports: java.util.List
class InputPreferImportSplitNameDirectiveAfterLastLineFoldsStripsSliceViolation {
	Object value = java.util. // violation: Use an import instead of fully qualified name 'java.util.List'.
			List.of("""
					body
					"""); // NOSONAR
}
// === end ===

// === case: split_name_directive_before_last_segment_annotation_strips ===
// imports: com.foo.Outer
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
class InputPreferImportSplitNameDirectiveBeforeLastSegmentAnnotationStripsSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	com.foo./* NOSONAR */@Ann // violation: Use an import instead of fully qualified name 'com.foo.Outer'.
	Outer field;
}
// === end ===

// === case: split_name_directive_block_comment_skip ===
// imports: java.util.List
// skip-reason: cannot shorten the name: a tool directive comment inside the name cannot be moved without changing what it applies to
class InputPreferImportSplitNameDirectiveBlockCommentSkipSliceViolation {
	java.util./* NOSONAR */ // violation: Use an import instead of fully qualified name 'java.util.List'.
			List field;
}
// === end ===

// === case: split_name_directive_line_comment_skip ===
// imports: java.util.List
// skip-reason: cannot shorten the name: a tool directive comment inside the name cannot be moved without changing what it applies to
class InputPreferImportSplitNameDirectiveLineCommentSkipSliceViolation {
	java.util. // NOSONAR // violation: Use an import instead of fully qualified name 'java.util.List'.
			List field;
}
// === end ===

// === case: split_name_directive_region_marker_skip ===
// imports: java.util.List
// skip-reason: cannot shorten the name: a tool directive comment inside the name cannot be moved without changing what it applies to
class InputPreferImportSplitNameDirectiveRegionMarkerSkipSliceViolation {
	java.util. // region Tuning // violation: Use an import instead of fully qualified name 'java.util.List'.
			List field;
}
// === end ===

// === case: split_name_escaped_comment_end_skip ===
// imports: java.util.List
// skip-reason: cannot fix: a Unicode escape in the file ends a comment or a literal early or keeps one open, so javac reads other code there than the fixers do, and no fixer runs on the file
class InputPreferImportSplitNameEscapedCommentEndSkipSliceViolation {
	java.util. /* first // violation: Use an import instead of fully qualified name 'java.util.List'.
			\u002a\u002f concurrent. /* second */
			List field;
}
// === end ===

// === case: split_name_line_comment_open_block_suffix_annotated_declaration_strips ===
// imports: java.util.List
class InputPreferImportSplitNameLineCommentOpenBlockSuffixAnnotatedDeclarationStripsSliceViolation {
	@Deprecated
	java.util. // owner // violation: Use an import instead of fully qualified name 'java.util.List'.
			List field; /* starts
			ends */
}
// === end ===

// === case: split_name_line_comment_open_block_suffix_strips ===
// imports: java.util.List
class InputPreferImportSplitNameLineCommentOpenBlockSuffixStripsSliceViolation {
	java.util. // owner // violation: Use an import instead of fully qualified name 'java.util.List'.
			List field; /* starts
			ends */
}
// === end ===

// === case: split_name_line_comment_open_block_suffix_top_level_annotation_strips ===
@Schema(type = java.lang. // boxed
		Integer.class) /* starts // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
		ends */
record InputPreferImportSplitNameLineCommentOpenBlockSuffixTopLevelAnnotationStripsSliceViolation(int value) {}
// === end ===

// === case: split_name_line_comment_open_block_suffix_top_level_header_strips ===
// imports: java.util.RandomAccess
abstract class InputPreferImportSplitNameLineCommentOpenBlockSuffixTopLevelHeaderStripsSliceViolation implements java.util. // owner // violation: Use an import instead of fully qualified name 'java.util.RandomAccess'.
		RandomAccess { /* starts
		ends */
}
// === end ===

// === case: split_name_line_comment_open_block_suffix_under_block_comment_strips ===
// imports: java.util.List
class InputPreferImportSplitNameLineCommentOpenBlockSuffixUnderBlockCommentStripsSliceViolation {
	/* lead
	 */ java.util. // owner // violation: Use an import instead of fully qualified name 'java.util.List'.
			List field; /* starts
			ends */
}
// === end ===

// === case: split_name_line_comment_open_block_suffix_under_code_trailing_directive_strips ===
// imports: java.util.List
class InputPreferImportSplitNameLineCommentOpenBlockSuffixUnderCodeTrailingDirectiveStripsSliceViolation {
	int alpha; //noinspection unused
	java.util. // owner // violation: Use an import instead of fully qualified name 'java.util.List'.
			List field; /* starts
			ends */
}
// === end ===

// === case: split_name_line_comment_open_block_suffix_under_directive_above_code_strips ===
// imports: java.util.List
class InputPreferImportSplitNameLineCommentOpenBlockSuffixUnderDirectiveAboveCodeStripsSliceViolation {
	//noinspection unused
	int alpha;
	java.util. // owner // violation: Use an import instead of fully qualified name 'java.util.List'.
			List field; /* starts
			ends */
}
// === end ===

// === case: split_name_line_comment_open_block_suffix_under_formatter_off_strips ===
// imports: java.util.List
class InputPreferImportSplitNameLineCommentOpenBlockSuffixUnderFormatterOffStripsSliceViolation {
	// @formatter:off
	java.util. // owner // violation: Use an import instead of fully qualified name 'java.util.List'.
			List field; /* starts
			ends */
	// @formatter:on
}
// === end ===

// === case: split_name_line_comment_open_block_suffix_under_javadoc_strips ===
// imports: java.util.List
class InputPreferImportSplitNameLineCommentOpenBlockSuffixUnderJavadocStripsSliceViolation {
	/** Docs. */
	java.util. // owner // violation: Use an import instead of fully qualified name 'java.util.List'.
			List field; /* starts
			ends */
}
// === end ===

// === case: split_name_line_comment_open_block_suffix_under_noinspection_blank_line_strips ===
// imports: java.util.List
class InputPreferImportSplitNameLineCommentOpenBlockSuffixUnderNoinspectionBlankLineStripsSliceViolation {
	//noinspection unused

	java.util. // owner // violation: Use an import instead of fully qualified name 'java.util.List'.
			List field; /* starts
			ends */
}
// === end ===

// === case: split_name_line_comment_open_block_suffix_under_noinspection_strips ===
// imports: java.util.List
class InputPreferImportSplitNameLineCommentOpenBlockSuffixUnderNoinspectionStripsSliceViolation {
	//noinspection unused
	java.util. // owner // violation: Use an import instead of fully qualified name 'java.util.List'.
			List field; /* starts
			ends */
}
// === end ===

// === case: split_name_line_comment_open_block_suffix_under_plain_comment_strips ===
// imports: java.util.List
class InputPreferImportSplitNameLineCommentOpenBlockSuffixUnderPlainCommentStripsSliceViolation {
	// note
	java.util. // owner // violation: Use an import instead of fully qualified name 'java.util.List'.
			List field; /* starts
			ends */
}
// === end ===

// === case: split_name_line_comment_open_block_suffix_under_three_line_block_comment_strips ===
// imports: java.util.List
class InputPreferImportSplitNameLineCommentOpenBlockSuffixUnderThreeLineBlockCommentStripsSliceViolation {
	/* lead
	 * more
	 */ java.util. // owner // violation: Use an import instead of fully qualified name 'java.util.List'.
			List field; /* starts
			ends */
}
// === end ===

// === case: split_name_line_comment_text_block_suffix_strips ===
// imports: java.util.List
class InputPreferImportSplitNameLineCommentTextBlockSuffixStripsSliceViolation {
	Object text = java.util. // owner // violation: Use an import instead of fully qualified name 'java.util.List'.
			List.of("""
					body
					""");
}
// === end ===

// === case: split_name_line_comment_text_block_suffix_switch_rule_strips ===
// imports: java.util.List
class InputPreferImportSplitNameLineCommentTextBlockSuffixSwitchRuleStripsSliceViolation {
	Object pick(int key) {
		return switch (key) {
			case 1 -> java.util. // owner // violation: Use an import instead of fully qualified name 'java.util.List'.
					List.of("""
							body
							""");
			default -> null;
		};
	}
}
// === end ===

// === case: split_name_line_comment_text_block_suffix_under_language_directive_strips ===
// imports: java.util.List
class InputPreferImportSplitNameLineCommentTextBlockSuffixUnderLanguageDirectiveStripsSliceViolation {
	// language=JSON
	Object text = java.util. // owner // violation: Use an import instead of fully qualified name 'java.util.List'.
			List.of("""
					{}
					""");
}
// === end ===

// === case: split_name_line_comment_text_block_suffix_wrapped_statement_strips ===
// imports: java.util.List
class InputPreferImportSplitNameLineCommentTextBlockSuffixWrappedStatementStripsSliceViolation {
	void m() {
		final Object text =
				java.util. // owner // violation: Use an import instead of fully qualified name 'java.util.List'.
						List.of("""
								body
								""");
		use(text);
	}
}
// === end ===

// === case: split_name_multiline_block_directive_ending_on_first_line_keeps_break_strips ===
// imports: java.util.List
class InputPreferImportSplitNameMultilineBlockDirectiveEndingOnFirstLineKeepsBreakStripsSliceViolation {
	/* NOSONAR
	 */ Object value = java.util. // violation: Use an import instead of fully qualified name 'java.util.List'.
			List.of();
}
// === end ===

// === case: split_name_prefix_block_directive_keeps_break_strips ===
// imports: java.util.List
class InputPreferImportSplitNamePrefixBlockDirectiveKeepsBreakStripsSliceViolation {
	/* NOSONAR */ Object value = java.util. // violation: Use an import instead of fully qualified name 'java.util.List'.
			List.of();
}
// === end ===

// === case: split_name_prefix_block_directive_line_comment_inside_keeps_break_strips ===
// imports: java.util.List
class InputPreferImportSplitNamePrefixBlockDirectiveLineCommentInsideKeepsBreakStripsSliceViolation {
	/* NOSONAR */ Object value = java.util. // owner // violation: Use an import instead of fully qualified name 'java.util.List'.
			List.of();
}
// === end ===

// === case: split_name_trailing_block_directive_keeps_break_strips ===
// imports: java.util.List
class InputPreferImportSplitNameTrailingBlockDirectiveKeepsBreakStripsSliceViolation {
	Object value = java.util. // violation: Use an import instead of fully qualified name 'java.util.List'.
			List.of(); /* NOSONAR */
}
// === end ===

// === case: split_name_trailing_checkstyle_suppress_keeps_break_strips ===
// imports: java.util.List
class InputPreferImportSplitNameTrailingCheckstyleSuppressKeepsBreakStripsSliceViolation {
	Object value = java.util. // violation: Use an import instead of fully qualified name 'java.util.List'.
			List.of(); // CHECKSTYLE.SUPPRESS: MagicNumber
}
// === end ===

// === case: split_name_trailing_directive_annotated_last_segment_keeps_break_strips ===
// imports: com.foo.Outer
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
class InputPreferImportSplitNameTrailingDirectiveAnnotatedLastSegmentKeepsBreakStripsSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	private com.foo. // violation: Use an import instead of fully qualified name 'com.foo.Outer'.
			@Ann Outer field; // NOSONAR
}
// === end ===

// === case: split_name_trailing_directive_blank_prefix_folds_strips ===
// imports: java.util.List
class InputPreferImportSplitNameTrailingDirectiveBlankPrefixFoldsStripsSliceViolation {
	java.util. // violation: Use an import instead of fully qualified name 'java.util.List'.
			List field; // NOSONAR
}
// === end ===

// === case: split_name_trailing_directive_three_lines_keeps_break_strips ===
// imports: java.util.List
class InputPreferImportSplitNameTrailingDirectiveThreeLinesKeepsBreakStripsSliceViolation {
	Object value = java.
			util./* a */ // violation: Use an import instead of fully qualified name 'java.util.List'.
			List.of(); // NOSONAR
}
// === end ===

// === case: split_name_trailing_nopmd_line_comment_inside_keeps_break_strips ===
// imports: java.util.List
class InputPreferImportSplitNameTrailingNopmdLineCommentInsideKeepsBreakStripsSliceViolation {
	Object value = java.util. // owner // violation: Use an import instead of fully qualified name 'java.util.List'.
			List.of(); // NOPMD
}
// === end ===

// === case: split_name_trailing_nosonar_keeps_break_strips ===
// imports: java.util.List
class InputPreferImportSplitNameTrailingNosonarKeepsBreakStripsSliceViolation {
	Object value = java.util. // violation: Use an import instead of fully qualified name 'java.util.List'.
			List.of(); // NOSONAR
}
// === end ===

// === case: split_name_trailing_plain_comment_folds_strips ===
// imports: java.util.List
class InputPreferImportSplitNameTrailingPlainCommentFoldsStripsSliceViolation {
	Object value = java.util. // violation: Use an import instead of fully qualified name 'java.util.List'.
			List.of(); // kept
}
// === end ===

// === case: split_name_trailing_region_marker_folds_strips ===
// imports: java.util.List
class InputPreferImportSplitNameTrailingRegionMarkerFoldsStripsSliceViolation {
	Object value = java.util. // violation: Use an import instead of fully qualified name 'java.util.List'.
			List.of(); // region Tuning
}
// === end ===