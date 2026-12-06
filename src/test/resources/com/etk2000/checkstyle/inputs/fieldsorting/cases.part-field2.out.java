package com.etk2000.checkstyle.inputs.fieldsorting;

// === case: field_extract_all_names_no_match_fallback ===
class InputFieldSortingFieldExtractAllNamesNoMatchFallbackSliceViolation {
	int alpha = 1;
	int zebra
	;
}
// === end ===

// === case: field_extract_names_initializer_angle_comparison ===
class InputFieldSortingFieldExtractNamesInitializerAngleComparisonSliceViolation {
	int alpha = 7, yankee = 5 < 10 ? 1 : 0, zulu = 5;
}
// === end ===

// === case: field_extract_names_initializer_angle_explicit_type_arg ===
// imports: java.util.List
class InputFieldSortingFieldExtractNamesInitializerAngleExplicitTypeArgSliceViolation {
	int alpha, yak = List.<Integer>of().size(), zulu = 5;
}
// === end ===

// === case: field_extract_names_initializer_brace_comma ===
class InputFieldSortingFieldExtractNamesInitializerBraceCommaSliceViolation {
	int[] alpha = {6}, yankee = {1, 2, 3}, zulu = {4, 5};
}
// === end ===

// === case: field_extract_names_initializer_char_comma ===
class InputFieldSortingFieldExtractNamesInitializerCharCommaSliceViolation {
	char alpha = 'a', max = ',';
}
// === end ===

// === case: field_extract_names_initializer_paren_comma ===
@SuppressWarnings("unused")
class InputFieldSortingFieldExtractNamesInitializerParenCommaSliceViolation {
	int alpha, max = Math.max(1, 2);
}
// === end ===

// === case: field_extract_names_initializer_string_comma ===
class InputFieldSortingFieldExtractNamesInitializerStringCommaSliceViolation {
	String alpha = "a", max = "x,y";
}
// === end ===

// === case: field_first_name_after_multi_name_declaration_reorders ===
class InputFieldSortingFieldFirstNameAfterMultiNameDeclarationReordersSliceViolation {
	long alpha, beta, gamma, zeta;
}
// === end ===

// === case: field_first_name_after_single_reorders ===
class InputFieldSortingFieldFirstNameAfterSingleReordersSliceViolation {
	long alpha, beta, zeta;
}
// === end ===

// === case: field_inner_class_skipped ===
class InputFieldSortingFieldInnerClassSkippedSliceViolation {
	class Inner {
		int first = 1;
	}

	int alpha = 2, beta = 1;
}
// === end ===

// === case: field_inner_interface_skipped ===
class InputFieldSortingFieldInnerInterfaceSkippedSliceViolation {
	interface Inner {
		int FIRST = 1;
	}

	int alpha = 2, beta = 1;
}
// === end ===

// === case: field_inner_record_skipped ===
class InputFieldSortingFieldInnerRecordSkippedSliceViolation {
	record Inner(int x) {}

	int alpha = 2, beta = 1;
}
// === end ===

// === case: field_instance_initializer_block_skipped ===
class InputFieldSortingFieldInstanceInitializerBlockSkippedSliceViolation {
	int alpha = 2, beta = 1;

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
	private int attempts;
}
// === end ===

// === case: field_interleaved_across_method_skips ===
// skip-reason: cannot reorder fields: the reorder would change a field, a comment or the code around them
class InputFieldSortingFieldInterleavedAcrossMethodSkipsSliceViolation {
	int zeta;

	void use() {
	}

	static int shared;
	int alpha;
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
	static final String ALPHA = "a";
}
// === end ===

// === case: field_interleaved_dependency_bail ===
// skip-reason: cannot reorder fields: an interleaved static or instance field is in the way
class InputFieldSortingFieldInterleavedDependencyBailSliceViolation {
	int zebra = this.alpha + 1;
	static int s;
	int alpha;
}
// === end ===

// === case: field_interleaved_opposite_static_bail ===
class InputFieldSortingFieldInterleavedOppositeStaticBailSliceViolation {
	int alpha;
	static int x;
	int zebra;
}
// === end ===

// === case: field_interleaved_opposite_static_bail_static_group ===
class InputFieldSortingFieldInterleavedOppositeStaticBailStaticGroupSliceViolation {
	static int alpha;
	int x;
	static int zebra;
}
// === end ===

// === case: field_interleaved_spans_chunks_bail ===
// skip-reason: cannot reorder fields: an interleaved static or instance field is in the way
class InputFieldSortingFieldInterleavedSpansChunksBailSliceViolation {
	int alpha;
	static int s;
	final int zebra = 1;
}
// === end ===

// === case: field_javadoc_on_class_header_line_skips ===
// skip-reason: cannot reorder fields: the reorder would change a field, a comment or the code around them
class InputFieldSortingFieldJavadocOnClassHeaderLineSkipsSliceViolation { /** The zeta. */
	int zeta;
	int alpha;
}
// === end ===

// === case: field_javadoc_trailing_line_above_skips ===
// skip-reason: cannot reorder fields: the reorder would change a field, a comment or the code around them
class InputFieldSortingFieldJavadocTrailingLineAboveSkipsSliceViolation {
	private int zeta; /**< the zeta */
	private int alpha; /**< the alpha */
}
// === end ===

// === case: field_local_in_method_body_not_treated_as_field ===
@SuppressWarnings("unused")
class InputFieldSortingFieldLocalInMethodBodyNotTreatedAsFieldSliceViolation {
	int alpha = 2, beta = 1;

	void method() {
		int charlie = 3;
		System.out.println(charlie);
	}
}
// === end ===

// === case: field_lookback_consecutive_javadoc_groups ===
class InputFieldSortingFieldLookbackConsecutiveJavadocGroupsSliceViolation {
	/**
	 * Documentation for alpha.
	 * Multiple lines.
	 */
	int alpha = 2;
	/**
	 * Documentation for beta.
	 * Multiple lines.
	 */
	int beta = 1;
}
// === end ===

// === case: field_lookback_does_not_pull_text_block_content ===
@SuppressWarnings("unused")
class InputFieldSortingFieldLookbackDoesNotPullTextBlockContentSliceViolation {
	static final String docs = """
			content line one
			content line two
			""";
	final int alpha = 2, zebra = 1;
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
// skip-reason: cannot reorder fields: code between them belongs to no field
class InputFieldSortingFieldMemberBetweenFieldsSliceViolation {
	int beta = 1;

	void m() {
	}

	int alpha = 2;
}
// === end ===

// === case: field_method_in_class_skipped ===
class InputFieldSortingFieldMethodInClassSkippedSliceViolation {
	int alpha = 2, beta = 1;

	void method() {
		Math.random();
	}
}
// === end ===

// === case: field_multiline_generic_type_reorder ===
// imports: java.util.Map
class InputFieldSortingFieldMultilineGenericTypeReorderSliceViolation {
	Map<String, Integer> alpha;
	Map<String,
			Long> beta;
}
// === end ===

// === case: field_multiline_inner_class_skipped ===
class InputFieldSortingFieldMultiLineInnerClassSkippedSliceViolation {
	class Inner {
		int first
				= 1;
	}

	int alpha = 2, beta = 1;
}
// === end ===

// === case: field_multiline_inner_record_skipped ===
class InputFieldSortingFieldMultiLineInnerRecordSkippedSliceViolation {
	record Inner(
			int x,
			int y
	) {}

	int alpha = 2, beta = 1;
}
// === end ===

// === case: field_multiline_method_in_class_skipped ===
class InputFieldSortingFieldMultiLineMethodInClassSkippedSliceViolation {
	int alpha = 2, beta = 1;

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
	int x, y, z = 1;
	int a = this.y + 1;
}
// === end ===

// === case: field_multivar_secondary_name_dependency_reorders ===
@SuppressWarnings("unused")
class InputFieldSortingFieldMultiVarSecondaryNameDependencyReordersSliceViolation {
	int x, y;
	int a = this.y + 1;
	int z;
}
// === end ===

// === case: field_name_order ===
class InputFieldSortingFieldNameOrderSliceViolation {
	static final int A = 0;
	static final int Z = 1;
}
// === end ===

// === case: field_name_order_inside_anonymous_class ===
class InputFieldSortingFieldNameOrderInsideAnonymousClassSliceViolation {
	final Runnable task = new Runnable() {
		String alpha = "a", zebra = "z";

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
	int a, z;
	Map<String, List<Integer>> map;
}
// === end ===

// === case: field_order_tie_source_order ===
class InputFieldSortingFieldOrderTieSourceOrderSliceViolation {
	int alpha = 1, aLPHA = 2, zeta = 3;
}
// === end ===

// === case: field_order_tie_source_order_reversed ===
class InputFieldSortingFieldOrderTieSourceOrderReversedSliceViolation {
	int aLPHA = 2, alpha = 1, zeta = 3;
}
// === end ===

// === case: field_read_field_end_walks_through_char_semicolon ===
class InputFieldSortingFieldReadFieldEndWalksThroughCharSemicolonSliceViolation {
	final char alpha = 'a', zebra = ';';
}
// === end ===

// === case: field_read_field_end_walks_through_string_semicolon ===
class InputFieldSortingFieldReadFieldEndWalksThroughStringSemicolonSliceViolation {
	final String alpha = "a", zebra = "contains ; semicolon";
}
// === end ===

// === case: field_shared_line_anon_close ===
// skip-reason: cannot reorder fields: a field shares a line with other code
class InputFieldSortingFieldSharedLineAnonCloseSliceViolation {
	final Thread worker = new Thread() {
	}; final String label = "w";
}
// === end ===

// === case: field_shared_line_class_close_brace ===
// skip-reason: cannot reorder fields: a field shares a line with other code
class InputFieldSortingFieldSharedLineClassCloseBraceSliceViolation {
	private int beta;
	private int alpha; }
// === end ===

// === case: field_shared_line_comment_above ===
// skip-reason: cannot reorder fields: a field shares a line with other code
class InputFieldSortingFieldSharedLineCommentAboveSliceViolation {
	// counters
	private String name; private int count;
}
// === end ===

// === case: field_shared_line_comment_blank_line_inside_closes_before_field ===
// skip-reason: cannot reorder fields: a field shares a line with other code
class InputFieldSortingFieldSharedLineCommentBlankLineInsideClosesBeforeFieldSliceViolation {
	/* note

	 */ int zebra;
	int alpha;
}
// === end ===

// === case: field_shared_line_comment_closes_before_field ===
// skip-reason: cannot reorder fields: a field shares a line with other code
class InputFieldSortingFieldSharedLineCommentClosesBeforeFieldSliceViolation {
	int zebra; /* note
	   more */ int alpha;
}
// === end ===

// === case: field_shared_line_comment_continues_below ===
// skip-reason: cannot reorder fields: a field shares a line with other code
class InputFieldSortingFieldSharedLineCommentContinuesBelowSliceViolation {
	private String zebra;
	private String alpha;
	private String beta; /* retries,
			capped at 5 */
}
// === end ===

// === case: field_shared_line_comment_opener_on_other_group_field ===
// skip-reason: cannot reorder fields: a field shares a line with other code
class InputFieldSortingFieldSharedLineCommentOpenerOnOtherGroupFieldSliceViolation {
	static int q; /* c
	 */ int zebra;
	int alpha;
}
// === end ===

// === case: field_shared_line_comment_opens_before_other_group_field ===
// skip-reason: cannot reorder fields: a field shares a line with other code
class InputFieldSortingFieldSharedLineCommentOpensBeforeOtherGroupFieldSliceViolation {
	int zeta;
	int alpha;
	int beta; /* c
	 */ static int q;
}
// === end ===

// === case: field_shared_line_different_type ===
// skip-reason: cannot reorder fields: a field shares a line with other code
class InputFieldSortingFieldSharedLineDifferentTypeSliceViolation {
	private String name; private int count;
}
// === end ===

// === case: field_shared_line_elsewhere_in_group ===
// skip-reason: cannot reorder fields: a field shares a line with other code
class InputFieldSortingFieldSharedLineElsewhereInGroupSliceViolation {
	private String name; private String title;
	private int count;
}
// === end ===

// === case: field_shared_line_enum_terminator ===
// skip-reason: cannot reorder fields: a field shares a line with other code
enum InputFieldSortingFieldSharedLineEnumTerminatorSliceViolation {
	ALPHA; static final int ZETA = 1;
	static final int BETA = 2;
}
// === end ===

// === case: field_shared_line_multi_var_entry_in_group ===
class InputFieldSortingFieldSharedLineMultiVarEntryInGroupSliceViolation {
	private int alpha, zeta;
	private long beta;
}
// === end ===

// === case: field_shared_line_other_group ===
class InputFieldSortingFieldSharedLineOtherGroupSliceViolation {
	static int alpha; static int beta;

	private int count;
	private long zeta;
}
// === end ===

// === case: field_shared_line_precedes_static_annotation_skip ===
// skip-reason: cannot reorder fields: a field shares a line with other code
class InputFieldSortingFieldSharedLinePrecedesStaticAnnotationSkipSliceViolation {
	@Deprecated
	static int zeta; static int alpha;
}
// === end ===

// === case: field_shared_line_prefix_closes_earlier_comment ===
class InputFieldSortingFieldSharedLinePrefixClosesEarlierCommentSliceViolation {
	String alpha;
	/* note
	 */ String zebra;
}
// === end ===

// === case: field_shared_line_same_type ===
// skip-reason: cannot reorder fields: a field shares a line with other code
class InputFieldSortingFieldSharedLineSameTypeSliceViolation {
	private int zeta; private int alpha;
}
// === end ===

// === case: field_shared_line_single_entry_other_group ===
// skip-reason: cannot reorder fields: a field shares a line with other code
class InputFieldSortingFieldSharedLineSingleEntryOtherGroupSliceViolation {
	static int count; private int zeta, alpha;
}
// === end ===

// === case: field_shared_line_static_and_instance ===
// skip-reason: cannot reorder fields: a field shares a line with other code
class InputFieldSortingFieldSharedLineStaticAndInstanceSliceViolation {
	private long zeta;
	private static int shared; private int alpha;
}
// === end ===

// === case: field_shared_line_supplementary_char_before_field ===
// skip-reason: cannot reorder fields: a field shares a line with other code
class InputFieldSortingFieldSharedLineSupplementaryCharBeforeFieldSliceViolation {
	static String s = """
			🎉🎉🎉🎉🎉"""; int zebra;
	int alpha;
}
// === end ===

// === case: field_shared_line_supplementary_char_in_comment ===
class InputFieldSortingFieldSharedLineSupplementaryCharInCommentSliceViolation {
	static final int ALPHA = 1;
	static final int BETA = 2;
	static final String PARTY = "x" /* 🎉 */;
}
// === end ===

// === case: field_shared_line_supplementary_char_in_literal ===
class InputFieldSortingFieldSharedLineSupplementaryCharInLiteralSliceViolation {
	static final int ALPHA = 1;
	static final int BETA = 2;
	static final String PARTY = "🎉";
}
// === end ===

// === case: field_shared_line_wrapped_field_end ===
// skip-reason: cannot reorder fields: a field shares a line with other code
class InputFieldSortingFieldSharedLineWrappedFieldEndSliceViolation {
	private String name = """
			x"""; private int count;
}
// === end ===

// === case: field_startidx_rewind_to_pre_annotation_line ===
@SuppressWarnings("unused")
class InputFieldSortingFieldStartIdxRewindToPreAnnotationLineSliceViolation {
	@Deprecated
	String alpha = "a", zebra = "z";
}
// === end ===

// === case: field_static_initializer_block_skipped ===
class InputFieldSortingFieldStaticInitializerBlockSkippedSliceViolation {
	static int alpha = 2, beta = 1;

	static {
		Math.random();
	}
}
// === end ===

// === case: field_string_escaped_quote_skips ===
// skip-reason: cannot reorder fields: the reorder would change a field, a comment or the code around them
class InputFieldSortingFieldStringEscapedQuoteSkipsSliceViolation {
	private String zeta = "a\u0022 + \u0022b";
	private String alpha = "c";
}
// === end ===

// === case: field_string_with_escaped_backslashes ===
class InputFieldSortingFieldStringWithEscapedBackslashesSliceViolation {
	final String alpha = "one", zebra = "ends with \\\\";
}
// === end ===

// === case: field_string_with_final_keyword ===
class InputFieldSortingFieldStringWithFinalKeywordSliceViolation {
	String a = "hello", b = "final";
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

// === case: field_text_block_in_initializer_ignores_dep_name ===
class InputFieldSortingFieldTextBlockInInitializerIgnoresDepNameSliceViolation {
	final String alpha = """
			mentions docs here
			""";
	final String docs = """
			some docs
			""";
}
// === end ===

// === case: field_text_block_in_initializer_walks_through ===
class InputFieldSortingFieldTextBlockInInitializerWalksThroughSliceViolation {
	final String alpha = "one";
	final String zebra = """
			contains ; and { fake terminator
			second line
			""";
}
// === end ===

// === case: field_type_arg_annotation_consolidation ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// imports: java.util.List
@Target(ElementType.TYPE_USE)
@interface Ann {}

class InputFieldSortingFieldTypeArgAnnotationConsolidationSliceViolation {
	List<@Ann String> alpha, beta;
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
	java.util.Set<@Ann String> aField;
	java.util.Set<@Bnn String> bField;
}
// === end ===

// === case: field_type_arg_annotation_raw_vs_parameterized ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// imports: java.util.Map
@Target(ElementType.TYPE_USE)
@interface TAnnA {}

class InputFieldSortingFieldTypeArgAnnotationRawVsParameterizedSliceViolation {
	Map raw;
	Map<@TAnnA String, String> annotated;
}
// === end ===

// === case: field_type_order_array_after_case_insensitive_base ===
class InputFieldSortingFieldTypeOrderArrayAfterCaseInsensitiveBaseSliceViolation {
	FOO beta;
	Foo[] alpha;
}
// === end ===

// === case: field_type_order_boxed_after_primitive ===
class InputFieldSortingFieldTypeOrderBoxedAfterPrimitiveSliceViolation {
	int plain;
	Integer boxed;
}
// === end ===

// === case: field_type_order_byte_float_short ===
class InputFieldSortingFieldTypeOrderByteFloatShortSliceViolation {
	byte flags;
	float scale;
	short code;
}
// === end ===

// === case: field_type_order_case_insensitive ===
class InputFieldSortingFieldTypeOrderCaseInsensitiveSliceViolation {
	Abc first;
	abd middle;
	ABE last;
}
// === end ===

// === case: field_type_order_generic_by_raw_type ===
class InputFieldSortingFieldTypeOrderGenericByRawTypeSliceViolation {
	List<Alpha> alpha;
	List<Zeta> zeta;
	Map<Alpha, Alpha> map;
}
// === end ===

// === case: field_type_order_initializer_reading_other_object ===
class InputFieldSortingFieldTypeOrderInitializerReadingOtherObjectSliceViolation {
	Zoo.Alpha alpha = gamma.alpha();
	Beta beta;
}
// === end ===

// === case: field_type_order_interface_constants_not_merged ===
interface InputFieldSortingFieldTypeOrderInterfaceConstantsNotMergedSliceViolation {
	Zoo.Alpha THREE = null;
	Zoo.Alpha TWO = null;
	Beta ONE = null;
}
// === end ===

// === case: field_type_order_nested_by_simple_name ===
class InputFieldSortingFieldTypeOrderNestedBySimpleNameSliceViolation {
	Map.Entry<String, String> entry;
	HashMap<String, String> map;
}
// === end ===

// === case: field_type_order_package_qualified_by_simple_name ===
class InputFieldSortingFieldTypeOrderPackageQualifiedBySimpleNameSliceViolation {
	java.util.List<String> list;
	Map<String, String> map;
	java.util.Set<String> set;
}
// === end ===

// === case: field_type_order_primitive_array_before_next_primitive ===
class InputFieldSortingFieldTypeOrderPrimitiveArrayBeforeNextPrimitiveSliceViolation {
	int[] codes;
	long stamp;
}
// === end ===

// === case: field_type_order_primitive_array_before_reference ===
class InputFieldSortingFieldTypeOrderPrimitiveArrayBeforeReferenceSliceViolation {
	int[] codes;
	Integer boxed;
}
// === end ===

// === case: field_type_order_qualified_annotated ===
class InputFieldSortingFieldTypeOrderQualifiedAnnotatedSliceViolation {
	@Deprecated
	Zoo.Alpha alpha;
	@Deprecated
	Beta beta;
}
// === end ===

// === case: field_type_order_qualified_array_same_simple_name ===
class InputFieldSortingFieldTypeOrderQualifiedArraySameSimpleNameSliceViolation {
	Yoo.Foo plain;
	Xoo.Foo[] array;
}
// === end ===

// === case: field_type_order_qualified_generic_type ===
class InputFieldSortingFieldTypeOrderQualifiedGenericTypeSliceViolation {
	static class Outer {
		static class Inner<T> {
		}
	}

	int count;
	Outer.Inner<String> nested;
}
// === end ===

// === case: field_type_order_qualified_type_use_annotation ===
class InputFieldSortingFieldTypeOrderQualifiedTypeUseAnnotationSliceViolation {
	Zoo.@TAnnA Alpha alpha;
	Beta beta;
}
// === end ===

// === case: field_type_order_reference_array_after_primitive ===
class InputFieldSortingFieldTypeOrderReferenceArrayAfterPrimitiveSliceViolation {
	int code;
	long[] ids;
	String[] names;
}
// === end ===

// === case: field_type_order_reference_array_before_next_type ===
class InputFieldSortingFieldTypeOrderReferenceArrayBeforeNextTypeSliceViolation {
	String[] names;
	StringBuilder builder;
}
// === end ===