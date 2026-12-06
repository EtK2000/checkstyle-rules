package com.etk2000.checkstyle.inputs.fieldsorting;

// === case: field_extract_all_names_no_match_fallback ===
class InputFieldSortingFieldExtractAllNamesNoMatchFallbackSliceViolation {
	int zebra
	;
	int alpha = 1; // violation: Field 'alpha' must appear before 'zebra' (alphabetical order, same type).
}
// === end ===

// === case: field_extract_names_initializer_angle_comparison ===
class InputFieldSortingFieldExtractNamesInitializerAngleComparisonSliceViolation {
	int yankee = 5 < 10 ? 1 : 0, zulu = 5;
	int alpha = 7; // violation: Field 'alpha' must appear before 'yankee' (alphabetical order, same type).
}
// === end ===

// === case: field_extract_names_initializer_angle_explicit_type_arg ===
// imports: java.util.List
class InputFieldSortingFieldExtractNamesInitializerAngleExplicitTypeArgSliceViolation {
	int yak = List.<Integer>of().size(), zulu = 5;
	int alpha; // violation: Field 'alpha' must appear before 'yak' (alphabetical order, same type).
}
// === end ===

// === case: field_extract_names_initializer_brace_comma ===
class InputFieldSortingFieldExtractNamesInitializerBraceCommaSliceViolation {
	int[] yankee = {1, 2, 3}, zulu = {4, 5};
	int[] alpha = {6}; // violation: Field 'alpha' must appear before 'yankee' (alphabetical order, same type).
}
// === end ===

// === case: field_extract_names_initializer_char_comma ===
class InputFieldSortingFieldExtractNamesInitializerCharCommaSliceViolation {
	char max = ',';
	char alpha = 'a'; // violation: Field 'alpha' must appear before 'max' (alphabetical order, same type).
}
// === end ===

// === case: field_extract_names_initializer_paren_comma ===
@SuppressWarnings("unused")
class InputFieldSortingFieldExtractNamesInitializerParenCommaSliceViolation {
	int max = Math.max(1, 2);
	int alpha; // violation: Field 'alpha' must appear before 'max' (alphabetical order, same type).
}
// === end ===

// === case: field_extract_names_initializer_string_comma ===
class InputFieldSortingFieldExtractNamesInitializerStringCommaSliceViolation {
	String max = "x,y";
	String alpha = "a"; // violation: Field 'alpha' must appear before 'max' (alphabetical order, same type).
}
// === end ===

// === case: field_first_name_after_multi_name_declaration_reorders ===
class InputFieldSortingFieldFirstNameAfterMultiNameDeclarationReordersSliceViolation {
	long beta, gamma;
	long alpha, zeta; // violation: Field 'alpha' must appear before 'beta' (alphabetical order, same type).
}
// === end ===

// === case: field_first_name_after_single_reorders ===
class InputFieldSortingFieldFirstNameAfterSingleReordersSliceViolation {
	long beta;
	long alpha, zeta; // violation: Field 'alpha' must appear before 'beta' (alphabetical order, same type).
}
// === end ===

// === case: field_inner_class_skipped ===
class InputFieldSortingFieldInnerClassSkippedSliceViolation {
	class Inner {
		int first = 1;
	}

	int beta = 1;
	int alpha = 2; // violation: Field 'alpha' must appear before 'beta' (alphabetical order, same type).
}
// === end ===

// === case: field_inner_interface_skipped ===
class InputFieldSortingFieldInnerInterfaceSkippedSliceViolation {
	interface Inner {
		int FIRST = 1;
	}

	int beta = 1;
	int alpha = 2; // violation: Field 'alpha' must appear before 'beta' (alphabetical order, same type).
}
// === end ===

// === case: field_inner_record_skipped ===
class InputFieldSortingFieldInnerRecordSkippedSliceViolation {
	record Inner(int x) {}

	int beta = 1;
	int alpha = 2; // violation: Field 'alpha' must appear before 'beta' (alphabetical order, same type).
}
// === end ===

// === case: field_instance_initializer_block_skipped ===
class InputFieldSortingFieldInstanceInitializerBlockSkippedSliceViolation {
	int beta = 1;
	int alpha = 2; // violation: Field 'alpha' must appear before 'beta' (alphabetical order, same type).

	{
		Math.random();
	}
}
// === end ===

// === case: field_interleaved_across_instance_initializer_skips ===
// skip-reason: cannot reorder fields: the reorder would change a field, a comment or the code around them
class InputFieldSortingFieldInterleavedAcrossInstanceInitializerSkipsSliceViolation {
	private int retries = 3;

	{
		retries = Integer.getInteger("app.retries", 5);
	}

	private static int instances;
	private int attempts; // violation: Field 'attempts' must appear before 'retries' (alphabetical order, same type).
}
// === end ===

// === case: field_interleaved_across_method_skips ===
// skip-reason: cannot reorder fields: the reorder would change a field, a comment or the code around them
class InputFieldSortingFieldInterleavedAcrossMethodSkipsSliceViolation {
	int zeta;

	void use() {
	}

	static int shared;
	int alpha; // violation: Field 'alpha' must appear before 'zeta' (alphabetical order, same type).
}
// === end ===

// === case: field_interleaved_across_static_initializer_skips ===
// skip-reason: cannot reorder fields: the reorder would change a field, a comment or the code around them
class InputFieldSortingFieldInterleavedAcrossStaticInitializerSkipsSliceViolation {
	static final String ZETA = "z";

	static {
		System.out.println(ZETA);
	}

	int count;
	static final String ALPHA = "a"; // violation: Field 'ALPHA' must appear before 'ZETA' (alphabetical order, same type).
}
// === end ===

// === case: field_interleaved_dependency_bail ===
// skip-reason: cannot reorder fields: an interleaved static or instance field is in the way
class InputFieldSortingFieldInterleavedDependencyBailSliceViolation {
	int zebra = this.alpha + 1; // violation: Field 'zebra' must appear after 'alpha' (dependency order).
	static int s;
	int alpha;
}
// === end ===

// === case: field_interleaved_opposite_static_bail ===
class InputFieldSortingFieldInterleavedOppositeStaticBailSliceViolation {
	int zebra;
	static int x;
	int alpha; // violation: Field 'alpha' must appear before 'zebra' (alphabetical order, same type).
}
// === end ===

// === case: field_interleaved_opposite_static_bail_static_group ===
class InputFieldSortingFieldInterleavedOppositeStaticBailStaticGroupSliceViolation {
	static int zebra;
	int x;
	static int alpha; // violation: Field 'alpha' must appear before 'zebra' (alphabetical order, same type).
}
// === end ===

// === case: field_interleaved_spans_chunks_bail ===
// skip-reason: cannot reorder fields: an interleaved static or instance field is in the way
class InputFieldSortingFieldInterleavedSpansChunksBailSliceViolation {
	int alpha;
	static int s;
	final int zebra = 1; // violation: Field 'zebra' (final with inline value) must appear before non-final fields.
}
// === end ===

// === case: field_javadoc_on_class_header_line_skips ===
// skip-reason: cannot reorder fields: the reorder would change a field, a comment or the code around them
class InputFieldSortingFieldJavadocOnClassHeaderLineSkipsSliceViolation { /** The zeta. */
	int zeta;
	int alpha; // violation: Field 'alpha' must appear before 'zeta' (alphabetical order, same type).
}
// === end ===

// === case: field_javadoc_trailing_line_above_skips ===
// skip-reason: cannot reorder fields: the reorder would change a field, a comment or the code around them
class InputFieldSortingFieldJavadocTrailingLineAboveSkipsSliceViolation {
	private int zeta; /**< the zeta */
	private int alpha; /**< the alpha */ // violation: Field 'alpha' must appear before 'zeta' (alphabetical order, same type).
}
// === end ===

// === case: field_local_in_method_body_not_treated_as_field ===
@SuppressWarnings("unused")
class InputFieldSortingFieldLocalInMethodBodyNotTreatedAsFieldSliceViolation {
	int beta = 1;
	int alpha = 2; // violation: Field 'alpha' must appear before 'beta' (alphabetical order, same type).

	void method() {
		int charlie = 3;
		System.out.println(charlie);
	}
}
// === end ===

// === case: field_lookback_consecutive_javadoc_groups ===
class InputFieldSortingFieldLookbackConsecutiveJavadocGroupsSliceViolation {
	/**
	 * Documentation for beta.
	 * Multiple lines.
	 */
	int beta = 1;
	/**
	 * Documentation for alpha.
	 * Multiple lines.
	 */
	int alpha = 2; // violation: Field 'alpha' must appear before 'beta' (alphabetical order, same type).
}
// === end ===

// === case: field_lookback_does_not_pull_text_block_content ===
@SuppressWarnings("unused")
class InputFieldSortingFieldLookbackDoesNotPullTextBlockContentSliceViolation {
	static final String docs = """
			content line one
			content line two
			""";
	final int zebra = 1;
	final int alpha = 2; // violation: Field 'alpha' must appear before 'zebra' (alphabetical order, same type).
}
// === end ===

// === case: field_lookback_past_non_annotation_parens ===
class InputFieldSortingFieldLookbackPastNonAnnotationParensSliceViolation {
	final int x = Math.max(
			1,
			2
	);
	int beta = 1;
	int alpha = 2; // violation: Field 'alpha' must appear before 'beta' (alphabetical order, same type).
}
// === end ===

// === case: field_member_between_fields ===
// skip-reason: cannot reorder fields: code between them belongs to no field
class InputFieldSortingFieldMemberBetweenFieldsSliceViolation {
	int beta = 1;

	void m() {
	}

	int alpha = 2; // violation: Field 'alpha' must appear before 'beta' (alphabetical order, same type).
}
// === end ===

// === case: field_method_in_class_skipped ===
class InputFieldSortingFieldMethodInClassSkippedSliceViolation {
	int beta = 1;
	int alpha = 2; // violation: Field 'alpha' must appear before 'beta' (alphabetical order, same type).

	void method() {
		Math.random();
	}
}
// === end ===

// === case: field_multiline_generic_type_reorder ===
// imports: java.util.Map
class InputFieldSortingFieldMultilineGenericTypeReorderSliceViolation {
	Map<String,
			Long> beta;
	Map<String, Integer> alpha; // violation: Field 'alpha' must appear before 'beta' (alphabetical order, same type).
}
// === end ===

// === case: field_multiline_inner_class_skipped ===
class InputFieldSortingFieldMultiLineInnerClassSkippedSliceViolation {
	class Inner {
		int first
				= 1;
	}

	int beta = 1;
	int alpha = 2; // violation: Field 'alpha' must appear before 'beta' (alphabetical order, same type).
}
// === end ===

// === case: field_multiline_inner_record_skipped ===
class InputFieldSortingFieldMultiLineInnerRecordSkippedSliceViolation {
	record Inner(
			int x,
			int y
	) {}

	int beta = 1;
	int alpha = 2; // violation: Field 'alpha' must appear before 'beta' (alphabetical order, same type).
}
// === end ===

// === case: field_multiline_method_in_class_skipped ===
class InputFieldSortingFieldMultiLineMethodInClassSkippedSliceViolation {
	int beta = 1;
	int alpha = 2; // violation: Field 'alpha' must appear before 'beta' (alphabetical order, same type).

	void method(
			int x,
			int y
	) {
		System.out.println(x);
		System.out.println(y);
	}
}
// === end ===

// === case: field_multivar_secondary_name_dependency_pinned_reorders ===
@SuppressWarnings("unused")
class InputFieldSortingFieldMultiVarSecondaryNameDependencyPinnedReordersSliceViolation {
	int z = 1;
	int a = this.y + 1; // violation: Field 'a' must appear after 'y' (dependency order).
	int x, y;
}
// === end ===

// === case: field_multivar_secondary_name_dependency_reorders ===
@SuppressWarnings("unused")
class InputFieldSortingFieldMultiVarSecondaryNameDependencyReordersSliceViolation {
	int z;
	int a = this.y + 1; // violation: Field 'a' must appear after 'y' (dependency order). // violation: Field 'a' must appear before 'z' (alphabetical order, same type).
	int x, y;
}
// === end ===

// === case: field_name_order ===
class InputFieldSortingFieldNameOrderSliceViolation {
	static final int Z = 1;
	static final int A = 0; // violation: Field 'A' must appear before 'Z' (alphabetical order, same type).
}
// === end ===

// === case: field_name_order_inside_anonymous_class ===
class InputFieldSortingFieldNameOrderInsideAnonymousClassSliceViolation {
	final Runnable task = new Runnable() {
		String zebra = "z";
		String alpha = "a"; // violation: Field 'alpha' must appear before 'zebra' (alphabetical order, same type).

		@Override
		public void run() {
		}
	};
}
// === end ===

// === case: field_nested_generics_type_reorder ===
// imports: java.util.List
// imports: java.util.Map
class InputFieldSortingFieldNestedGenericsTypeReorderSliceViolation {
	int z;
	Map<String, List<Integer>> map;
	int a; // violation: Field 'a' (type 'int') must appear before 'map' (type 'Map').
}
// === end ===

// === case: field_order_tie_source_order ===
class InputFieldSortingFieldOrderTieSourceOrderSliceViolation {
	int zeta = 3;
	int alpha = 1; // violation: Field 'alpha' must appear before 'zeta' (alphabetical order, same type).
	int aLPHA = 2;
}
// === end ===

// === case: field_order_tie_source_order_reversed ===
class InputFieldSortingFieldOrderTieSourceOrderReversedSliceViolation {
	int zeta = 3;
	int aLPHA = 2; // violation: Field 'aLPHA' must appear before 'zeta' (alphabetical order, same type).
	int alpha = 1;
}
// === end ===

// === case: field_read_field_end_walks_through_char_semicolon ===
class InputFieldSortingFieldReadFieldEndWalksThroughCharSemicolonSliceViolation {
	final char zebra = ';';
	final char alpha = 'a'; // violation: Field 'alpha' must appear before 'zebra' (alphabetical order, same type).
}
// === end ===

// === case: field_read_field_end_walks_through_string_semicolon ===
class InputFieldSortingFieldReadFieldEndWalksThroughStringSemicolonSliceViolation {
	final String zebra = "contains ; semicolon";
	final String alpha = "a"; // violation: Field 'alpha' must appear before 'zebra' (alphabetical order, same type).
}
// === end ===

// === case: field_shared_line_anon_close ===
// skip-reason: cannot reorder fields: a field shares a line with other code
class InputFieldSortingFieldSharedLineAnonCloseSliceViolation {
	final Thread worker = new Thread() { // violation: Field 'worker' with an anonymous class initializer must appear after 'label'.
	}; final String label = "w";
}
// === end ===

// === case: field_shared_line_class_close_brace ===
// skip-reason: cannot reorder fields: a field shares a line with other code
class InputFieldSortingFieldSharedLineClassCloseBraceSliceViolation {
	private int beta;
	private int alpha; } // violation: Field 'alpha' must appear before 'beta' (alphabetical order, same type).
// === end ===

// === case: field_shared_line_comment_above ===
// skip-reason: cannot reorder fields: a field shares a line with other code
class InputFieldSortingFieldSharedLineCommentAboveSliceViolation {
	// counters
	private String name; private int count; // violation: Field 'count' (type 'int') must appear before 'name' (type 'String').
}
// === end ===

// === case: field_shared_line_comment_blank_line_inside_closes_before_field ===
// skip-reason: cannot reorder fields: a field shares a line with other code
class InputFieldSortingFieldSharedLineCommentBlankLineInsideClosesBeforeFieldSliceViolation {
	/* note

	 */ int zebra;
	int alpha; // violation: Field 'alpha' must appear before 'zebra' (alphabetical order, same type).
}
// === end ===

// === case: field_shared_line_comment_closes_before_field ===
// skip-reason: cannot reorder fields: a field shares a line with other code
class InputFieldSortingFieldSharedLineCommentClosesBeforeFieldSliceViolation {
	int zebra; /* note
	   more */ int alpha; // violation: Field 'alpha' must appear before 'zebra' (alphabetical order, same type).
}
// === end ===

// === case: field_shared_line_comment_continues_below ===
// skip-reason: cannot reorder fields: a field shares a line with other code
class InputFieldSortingFieldSharedLineCommentContinuesBelowSliceViolation {
	private String zebra;
	private String alpha; // violation: Field 'alpha' must appear before 'zebra' (alphabetical order, same type).
	private String beta; /* retries,
			capped at 5 */
}
// === end ===

// === case: field_shared_line_comment_opener_on_other_group_field ===
// skip-reason: cannot reorder fields: a field shares a line with other code
class InputFieldSortingFieldSharedLineCommentOpenerOnOtherGroupFieldSliceViolation {
	static int q; /* c
	 */ int zebra;
	int alpha; // violation: Field 'alpha' must appear before 'zebra' (alphabetical order, same type).
}
// === end ===

// === case: field_shared_line_comment_opens_before_other_group_field ===
// skip-reason: cannot reorder fields: a field shares a line with other code
class InputFieldSortingFieldSharedLineCommentOpensBeforeOtherGroupFieldSliceViolation {
	int zeta;
	int alpha; // violation: Field 'alpha' must appear before 'zeta' (alphabetical order, same type).
	int beta; /* c
	 */ static int q;
}
// === end ===

// === case: field_shared_line_different_type ===
// skip-reason: cannot reorder fields: a field shares a line with other code
class InputFieldSortingFieldSharedLineDifferentTypeSliceViolation {
	private String name; private int count; // violation: Field 'count' (type 'int') must appear before 'name' (type 'String').
}
// === end ===

// === case: field_shared_line_elsewhere_in_group ===
// skip-reason: cannot reorder fields: a field shares a line with other code
class InputFieldSortingFieldSharedLineElsewhereInGroupSliceViolation {
	private String name; private String title;
	private int count; // violation: Field 'count' (type 'int') must appear before 'title' (type 'String').
}
// === end ===

// === case: field_shared_line_enum_terminator ===
// skip-reason: cannot reorder fields: a field shares a line with other code
enum InputFieldSortingFieldSharedLineEnumTerminatorSliceViolation {
	ALPHA; static final int ZETA = 1;
	static final int BETA = 2; // violation: Field 'BETA' must appear before 'ZETA' (alphabetical order, same type).
}
// === end ===

// === case: field_shared_line_multi_var_entry_in_group ===
class InputFieldSortingFieldSharedLineMultiVarEntryInGroupSliceViolation {
	private int zeta, alpha; // violation: Field 'alpha' must appear before 'zeta' (alphabetical order, same type).
	private long beta;
}
// === end ===

// === case: field_shared_line_other_group ===
class InputFieldSortingFieldSharedLineOtherGroupSliceViolation {
	static int alpha; static int beta;

	private long zeta;
	private int count; // violation: Field 'count' (type 'int') must appear before 'zeta' (type 'long').
}
// === end ===

// === case: field_shared_line_precedes_static_annotation_skip ===
// skip-reason: cannot reorder fields: a field shares a line with other code
class InputFieldSortingFieldSharedLinePrecedesStaticAnnotationSkipSliceViolation {
	@Deprecated
	static int zeta; static int alpha; // violation: Field 'alpha' (unannotated) must appear before 'zeta' (annotated @Deprecated) (annotation order, same type).
}
// === end ===

// === case: field_shared_line_prefix_closes_earlier_comment ===
class InputFieldSortingFieldSharedLinePrefixClosesEarlierCommentSliceViolation {
	/* note
	 */ String zebra;
	String alpha; // violation: Field 'alpha' must appear before 'zebra' (alphabetical order, same type).
}
// === end ===

// === case: field_shared_line_same_type ===
// skip-reason: cannot reorder fields: a field shares a line with other code
class InputFieldSortingFieldSharedLineSameTypeSliceViolation {
	private int zeta; private int alpha; // violation: Field 'alpha' must appear before 'zeta' (alphabetical order, same type).
}
// === end ===

// === case: field_shared_line_single_entry_other_group ===
// skip-reason: cannot reorder fields: a field shares a line with other code
class InputFieldSortingFieldSharedLineSingleEntryOtherGroupSliceViolation {
	static int count; private int zeta, alpha; // violation: Field 'alpha' must appear before 'zeta' (alphabetical order, same type).
}
// === end ===

// === case: field_shared_line_static_and_instance ===
// skip-reason: cannot reorder fields: a field shares a line with other code
class InputFieldSortingFieldSharedLineStaticAndInstanceSliceViolation {
	private long zeta;
	private static int shared; private int alpha; // violation: Field 'alpha' (type 'int') must appear before 'zeta' (type 'long').
}
// === end ===

// === case: field_shared_line_supplementary_char_before_field ===
// skip-reason: cannot reorder fields: a field shares a line with other code
class InputFieldSortingFieldSharedLineSupplementaryCharBeforeFieldSliceViolation {
	static String s = """
			🎉🎉🎉🎉🎉"""; int zebra;
	int alpha; // violation: Field 'alpha' must appear before 'zebra' (alphabetical order, same type).
}
// === end ===

// === case: field_shared_line_supplementary_char_in_comment ===
class InputFieldSortingFieldSharedLineSupplementaryCharInCommentSliceViolation {
	static final String PARTY = "x" /* 🎉 */;
	static final int BETA = 2; // violation: Field 'BETA' (type 'int') must appear before 'PARTY' (type 'String').
	static final int ALPHA = 1; // violation: Field 'ALPHA' must appear before 'BETA' (alphabetical order, same type).
}
// === end ===

// === case: field_shared_line_supplementary_char_in_literal ===
class InputFieldSortingFieldSharedLineSupplementaryCharInLiteralSliceViolation {
	static final String PARTY = "🎉";
	static final int BETA = 2; // violation: Field 'BETA' (type 'int') must appear before 'PARTY' (type 'String').
	static final int ALPHA = 1; // violation: Field 'ALPHA' must appear before 'BETA' (alphabetical order, same type).
}
// === end ===

// === case: field_shared_line_wrapped_field_end ===
// skip-reason: cannot reorder fields: a field shares a line with other code
class InputFieldSortingFieldSharedLineWrappedFieldEndSliceViolation {
	private String name = """
			x"""; private int count; // violation: Field 'count' (type 'int') must appear before 'name' (type 'String').
}
// === end ===

// === case: field_startidx_rewind_to_pre_annotation_line ===
@SuppressWarnings("unused")
class InputFieldSortingFieldStartIdxRewindToPreAnnotationLineSliceViolation {
	@Deprecated
	String zebra = "z";
	@Deprecated // violation: Field 'alpha' must appear before 'zebra' (alphabetical order, same type).
	String alpha = "a";
}
// === end ===

// === case: field_static_initializer_block_skipped ===
class InputFieldSortingFieldStaticInitializerBlockSkippedSliceViolation {
	static int beta = 1;
	static int alpha = 2; // violation: Field 'alpha' must appear before 'beta' (alphabetical order, same type).

	static {
		Math.random();
	}
}
// === end ===

// === case: field_string_escaped_quote_skips ===
// skip-reason: cannot reorder fields: the reorder would change a field, a comment or the code around them
class InputFieldSortingFieldStringEscapedQuoteSkipsSliceViolation {
	private String zeta = "a\u0022 + \u0022b";
	private String alpha = "c"; // violation: Field 'alpha' must appear before 'zeta' (alphabetical order, same type).
}
// === end ===

// === case: field_string_with_escaped_backslashes ===
class InputFieldSortingFieldStringWithEscapedBackslashesSliceViolation {
	final String zebra = "ends with \\\\";
	final String alpha = "one"; // violation: Field 'alpha' must appear before 'zebra' (alphabetical order, same type).
}
// === end ===

// === case: field_string_with_final_keyword ===
class InputFieldSortingFieldStringWithFinalKeywordSliceViolation {
	String b = "final";
	String a = "hello"; // violation: Field 'a' must appear before 'b' (alphabetical order, same type).
}
// === end ===

// === case: field_text_block_between_fields_in_class_body ===
class InputFieldSortingFieldTextBlockBetweenFieldsInClassBodySliceViolation {
	final String zebra = "z";
	final String alpha = "a"; // violation: Field 'alpha' must appear before 'zebra' (alphabetical order, same type).

	@SuppressWarnings("unused")
	final String docs = """
			line one
			contains } and { fake braces
			line three
			""";
}
// === end ===

// === case: field_text_block_in_initializer_ignores_dep_name ===
class InputFieldSortingFieldTextBlockInInitializerIgnoresDepNameSliceViolation {
	final String docs = """
			some docs
			""";
	final String alpha = """
			mentions docs here
			"""; // violation@opener: Field 'alpha' must appear before 'docs' (alphabetical order, same type).
}
// === end ===

// === case: field_text_block_in_initializer_walks_through ===
class InputFieldSortingFieldTextBlockInInitializerWalksThroughSliceViolation {
	final String zebra = """
			contains ; and { fake terminator
			second line
			""";
	final String alpha = "one"; // violation: Field 'alpha' must appear before 'zebra' (alphabetical order, same type).
}
// === end ===

// === case: field_type_arg_annotation_consolidation ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// imports: java.util.List
@Target(ElementType.TYPE_USE)
@interface Ann {}

class InputFieldSortingFieldTypeArgAnnotationConsolidationSliceViolation {
	List<@Ann String> beta;
	List<@Ann String> alpha; // violation: Field 'alpha' must appear before 'beta' (alphabetical order, same type).
}
// === end ===

// === case: field_type_arg_annotation_order_fqn_generic ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
@Target(ElementType.TYPE_USE)
@interface Ann {}

@Target(ElementType.TYPE_USE)
@interface Bnn {}

class InputFieldSortingFieldTypeArgAnnotationOrderFqnGenericSliceViolation {
	java.util.Set<@Bnn String> bField;
	java.util.Set<@Ann String> aField; // violation: Field 'aField' (type argument annotated @Ann) must appear before 'bField' (type argument annotated @Bnn) (annotation order, same type).
}
// === end ===

// === case: field_type_arg_annotation_raw_vs_parameterized ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// imports: java.util.Map
@Target(ElementType.TYPE_USE)
@interface TAnnA {}

class InputFieldSortingFieldTypeArgAnnotationRawVsParameterizedSliceViolation {
	Map<@TAnnA String, String> annotated;
	Map raw; // violation: Field 'raw' (type argument unannotated) must appear before 'annotated' (type argument annotated @TAnnA) (annotation order, same type).
}
// === end ===

// === case: field_type_order_array_after_case_insensitive_base ===
class InputFieldSortingFieldTypeOrderArrayAfterCaseInsensitiveBaseSliceViolation {
	Foo[] alpha;
	FOO beta; // violation: Field 'beta' (type 'FOO') must appear before 'alpha' (type 'Foo[]').
}
// === end ===

// === case: field_type_order_boxed_after_primitive ===
class InputFieldSortingFieldTypeOrderBoxedAfterPrimitiveSliceViolation {
	Integer boxed;
	int plain; // violation: Field 'plain' (type 'int') must appear before 'boxed' (type 'Integer').
}
// === end ===

// === case: field_type_order_byte_float_short ===
class InputFieldSortingFieldTypeOrderByteFloatShortSliceViolation {
	short code;
	float scale; // violation: Field 'scale' (type 'float') must appear before 'code' (type 'short').
	byte flags; // violation: Field 'flags' (type 'byte') must appear before 'scale' (type 'float').
}
// === end ===

// === case: field_type_order_case_insensitive ===
class InputFieldSortingFieldTypeOrderCaseInsensitiveSliceViolation {
	ABE last;
	abd middle; // violation: Field 'middle' (type 'abd') must appear before 'last' (type 'ABE').
	Abc first; // violation: Field 'first' (type 'Abc') must appear before 'middle' (type 'abd').
}
// === end ===

// === case: field_type_order_generic_by_raw_type ===
class InputFieldSortingFieldTypeOrderGenericByRawTypeSliceViolation {
	Map<Alpha, Alpha> map;
	List<Zeta> zeta; // violation: Field 'zeta' (type 'List') must appear before 'map' (type 'Map').
	List<Alpha> alpha; // violation: Field 'alpha' must appear before 'zeta' (alphabetical order, same type).
}
// === end ===

// === case: field_type_order_initializer_reading_other_object ===
class InputFieldSortingFieldTypeOrderInitializerReadingOtherObjectSliceViolation {
	Beta beta;
	Zoo.Alpha alpha = gamma.alpha(); // violation: Field 'alpha' (type 'Zoo.Alpha') must appear before 'beta' (type 'Beta').
}
// === end ===

// === case: field_type_order_interface_constants_not_merged ===
interface InputFieldSortingFieldTypeOrderInterfaceConstantsNotMergedSliceViolation {
	Beta ONE = null;
	Zoo.Alpha TWO = null; // violation: Field 'TWO' (type 'Zoo.Alpha') must appear before 'ONE' (type 'Beta').
	Zoo.Alpha THREE = null; // violation: Field 'THREE' must appear before 'TWO' (alphabetical order, same type).
}
// === end ===

// === case: field_type_order_nested_by_simple_name ===
class InputFieldSortingFieldTypeOrderNestedBySimpleNameSliceViolation {
	HashMap<String, String> map;
	Map.Entry<String, String> entry; // violation: Field 'entry' (type 'Map.Entry') must appear before 'map' (type 'HashMap').
}
// === end ===

// === case: field_type_order_package_qualified_by_simple_name ===
class InputFieldSortingFieldTypeOrderPackageQualifiedBySimpleNameSliceViolation {
	java.util.Set<String> set;
	Map<String, String> map; // violation: Field 'map' (type 'Map') must appear before 'set' (type 'java.util.Set').
	java.util.List<String> list; // violation: Field 'list' (type 'java.util.List') must appear before 'map' (type 'Map').
}
// === end ===

// === case: field_type_order_primitive_array_before_next_primitive ===
class InputFieldSortingFieldTypeOrderPrimitiveArrayBeforeNextPrimitiveSliceViolation {
	long stamp;
	int[] codes; // violation: Field 'codes' (type 'int[]') must appear before 'stamp' (type 'long').
}
// === end ===

// === case: field_type_order_primitive_array_before_reference ===
class InputFieldSortingFieldTypeOrderPrimitiveArrayBeforeReferenceSliceViolation {
	Integer boxed;
	int[] codes; // violation: Field 'codes' (type 'int[]') must appear before 'boxed' (type 'Integer').
}
// === end ===

// === case: field_type_order_qualified_annotated ===
class InputFieldSortingFieldTypeOrderQualifiedAnnotatedSliceViolation {
	@Deprecated
	Beta beta;
	@Deprecated // violation: Field 'alpha' (type 'Zoo.Alpha') must appear before 'beta' (type 'Beta').
	Zoo.Alpha alpha;
}
// === end ===

// === case: field_type_order_qualified_array_same_simple_name ===
class InputFieldSortingFieldTypeOrderQualifiedArraySameSimpleNameSliceViolation {
	Xoo.Foo[] array;
	Yoo.Foo plain; // violation: Field 'plain' (type 'Yoo.Foo') must appear before 'array' (type 'Xoo.Foo[]').
}
// === end ===

// === case: field_type_order_qualified_generic_type ===
class InputFieldSortingFieldTypeOrderQualifiedGenericTypeSliceViolation {
	static class Outer {
		static class Inner<T> {
		}
	}

	Outer.Inner<String> nested;
	int count; // violation: Field 'count' (type 'int') must appear before 'nested' (type 'Outer.Inner').
}
// === end ===

// === case: field_type_order_qualified_type_use_annotation ===
class InputFieldSortingFieldTypeOrderQualifiedTypeUseAnnotationSliceViolation {
	Beta beta;
	Zoo.@TAnnA Alpha alpha; // violation: Field 'alpha' (type 'Zoo.Alpha') must appear before 'beta' (type 'Beta').
}
// === end ===

// === case: field_type_order_reference_array_after_primitive ===
class InputFieldSortingFieldTypeOrderReferenceArrayAfterPrimitiveSliceViolation {
	String[] names;
	long[] ids; // violation: Field 'ids' (type 'long[]') must appear before 'names' (type 'String[]').
	int code; // violation: Field 'code' (type 'int') must appear before 'ids' (type 'long[]').
}
// === end ===

// === case: field_type_order_reference_array_before_next_type ===
class InputFieldSortingFieldTypeOrderReferenceArrayBeforeNextTypeSliceViolation {
	StringBuilder builder;
	String[] names; // violation: Field 'names' (type 'String[]') must appear before 'builder' (type 'StringBuilder').
}
// === end ===