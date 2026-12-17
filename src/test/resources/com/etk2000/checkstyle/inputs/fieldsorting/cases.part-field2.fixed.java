package com.etk2000.checkstyle.inputs.fieldsorting;

// === case: field_extract_all_names_no_match_fallback ===
class InputFieldSortingFieldExtractAllNamesNoMatchFallbackSliceViolation {
	int alpha = 1, zebra;
}
// === end ===

// === case: field_interleaved_dependency_bail ===
// skip-reason: cannot reorder fields: an interleaved static or instance field is in the way
class InputFieldSortingFieldInterleavedDependencyBailSliceViolation {
	int alpha, zebra = alpha + 1;
	static int s;
}
// === end ===

// === case: field_interleaved_opposite_static_swaps ===
class InputFieldSortingFieldInterleavedOppositeStaticSwapsSliceViolation {
	int alpha, zebra;
	static int x;
}
// === end ===

// === case: field_interleaved_opposite_static_swaps_static_group ===
class InputFieldSortingFieldInterleavedOppositeStaticSwapsStaticGroupSliceViolation {
	static int alpha, zebra;
	int x;
}
// === end ===

// === case: field_local_in_method_body_not_treated_as_field ===
@SuppressWarnings("unused")
class InputFieldSortingFieldLocalInMethodBodyNotTreatedAsFieldSliceViolation {
	int alpha = 2, beta = 1;

	void method() {
		final var charlie = 3;
		System.out.println(charlie);
	}
}
// === end ===

// === case: field_lookback_past_non_annotation_parens ===
class InputFieldSortingFieldLookbackPastNonAnnotationParensSliceViolation {
	final int x = Math.max(
			1,
			2
	);
	int alpha = 2, beta = 1;
}
// === end ===

// === case: field_member_between_fields ===
class InputFieldSortingFieldMemberBetweenFieldsSliceViolation {
	int alpha = 2, beta = 1;

	void m() {
	}
}
// === end ===

// === case: field_multivar_secondary_name_dependency_pinned_reorders ===
@SuppressWarnings("unused")
class InputFieldSortingFieldMultiVarSecondaryNameDependencyPinnedReordersSliceViolation {
	int x, y, z = 1, a = y + 1;
}
// === end ===

// === case: field_multivar_secondary_name_dependency_reorders ===
@SuppressWarnings("unused")
class InputFieldSortingFieldMultiVarSecondaryNameDependencyReordersSliceViolation {
	int x, y, a = y + 1, z;
}
// === end ===

// === case: field_shared_line_across_initializer_skips ===
// skip-reason: cannot reorder fields: a field shares a line with other code
class InputFieldSortingFieldSharedLineAcrossInitializerSkipsSliceViolation {
	static int alpha, beta, zeta;

	static {
		System.out.println("init");
	}
}
// === end ===

// === case: field_shared_line_anon_close ===
// skip-reason: cannot reorder fields: a field shares a line with other code
class InputFieldSortingFieldSharedLineAnonCloseSliceViolation {
	final String label = "w";
	final Thread worker = new Thread() {
	};
}
// === end ===

// === case: field_shared_line_block_comment_above_three_fields ===
class InputFieldSortingFieldSharedLineBlockCommentAboveThreeFieldsSliceViolation {
	/* counters */
	private int count;
	private String name, title;
}
// === end ===

// === case: field_shared_line_comment_above_three_fields ===
class InputFieldSortingFieldSharedLineCommentAboveThreeFieldsSliceViolation {
	// counters
	private int count;
	private String name, title;
}
// === end ===

// === case: field_shared_line_comment_blank_line_inside_closes_before_field ===
// skip-reason: cannot reorder fields: a field shares a line with other code
class InputFieldSortingFieldSharedLineCommentBlankLineInsideClosesBeforeFieldSliceViolation {
	/* note

	 */ int alpha, zebra;
}
// === end ===

// === case: field_shared_line_comment_opener_on_other_group_field ===
// skip-reason: cannot reorder fields: a field shares a line with other code
class InputFieldSortingFieldSharedLineCommentOpenerOnOtherGroupFieldSliceViolation {
	static int q; /* c
	 */ int alpha, zebra;
}
// === end ===

// === case: field_shared_line_elsewhere_in_group ===
class InputFieldSortingFieldSharedLineElsewhereInGroupSliceViolation {
	private int count;
	private String name, title;
}
// === end ===

// === case: field_shared_line_enum_terminator ===
// skip-reason: cannot reorder fields: a field shares a line with other code
enum InputFieldSortingFieldSharedLineEnumTerminatorSliceViolation {
	ALPHA;
	static final int BETA = 2;
	static final int ZETA = 1;
}
// === end ===

// === case: field_shared_line_other_group ===
class InputFieldSortingFieldSharedLineOtherGroupSliceViolation {
	static int alpha, beta;

	private int count;
	private long zeta;
}
// === end ===

// === case: field_shared_line_precedes_static_annotation_skip ===
// skip-reason: cannot reorder fields: a field shares a line with other code
class InputFieldSortingFieldSharedLinePrecedesStaticAnnotationSkipSliceViolation {
	@Deprecated
	static int zeta;
	static int alpha;
}
// === end ===

// === case: field_shared_line_prefix_closes_earlier_comment ===
class InputFieldSortingFieldSharedLinePrefixClosesEarlierCommentSliceViolation {
	/* note
	 */ String alpha, zebra;
}
// === end ===

// === case: field_shared_line_same_type ===
class InputFieldSortingFieldSharedLineSameTypeSliceViolation {
	private int alpha, zeta;
}
// === end ===

// === case: field_shared_line_single_entry_other_group ===
// skip-reason: cannot reorder fields: a field shares a line with other code
class InputFieldSortingFieldSharedLineSingleEntryOtherGroupSliceViolation {
	static int count;
	private int alpha, zeta;
}
// === end ===

// === case: field_shared_line_static_and_instance ===
// skip-reason: cannot reorder fields: a field shares a line with other code
class InputFieldSortingFieldSharedLineStaticAndInstanceSliceViolation {
	private int alpha;
	private static int shared;
	private long zeta;
}
// === end ===

// === case: field_shared_line_supplementary_char_before_field ===
// skip-reason: cannot reorder fields: a field shares a line with other code
class InputFieldSortingFieldSharedLineSupplementaryCharBeforeFieldSliceViolation {
	static String s = """
			🎉🎉🎉🎉🎉""";
	int alpha, zebra;
}
// === end ===

// === case: field_shared_line_wrapped_field_end ===
// skip-reason: cannot reorder fields: a field shares a line with other code
class InputFieldSortingFieldSharedLineWrappedFieldEndSliceViolation {
	private int count;
	private String name = """
			x""";
}
// === end ===

// === case: field_text_block_between_fields_in_class_body ===
class InputFieldSortingFieldTextBlockBetweenFieldsInClassBodySliceViolation {
	final String alpha = "a", zebra = "z";

	@SuppressWarnings("unused")
	final String docs = """
			line one
			contains } and { fake braces
			line three
			""";
}
// === end ===

// === case: field_type_arg_annotation_order_fqn_generic ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// imports: java.util.Set
@Target(ElementType.TYPE_USE)
@interface Ann {}

@Target(ElementType.TYPE_USE)
@interface Bnn {}

class InputFieldSortingFieldTypeArgAnnotationOrderFqnGenericSliceViolation {
	Set<@Ann String> aField;
	Set<@Bnn String> bField;
}
// === end ===

// === case: field_type_order_package_qualified_by_simple_name ===
// imports: java.util.List
// imports: java.util.Set
class InputFieldSortingFieldTypeOrderPackageQualifiedBySimpleNameSliceViolation {
	List<String> list;
	Map<String, String> map;
	Set<String> set;
}
// === end ===