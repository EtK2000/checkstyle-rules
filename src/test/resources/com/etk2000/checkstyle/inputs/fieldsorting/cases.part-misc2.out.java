package com.etk2000.checkstyle.inputs.fieldsorting;

// === case: null_kept_a_reference_sorts ===
class InputFieldSortingNullKeptAReferenceSortsSliceViolation {
	static String alpha = "a" + null, zeta = 1 > 0 ? "z" : null;
}
// === end ===

// === case: own_line_directive_led_base_reorders_without_merge ===
class InputFieldSortingOwnLineDirectiveLedBaseReordersWithoutMergeSliceViolation {
	// language=SQL
	int alpha;
	int beta, zeta;
}
// === end ===

// === case: own_line_directive_near_miss_capitalised_merges ===
class InputFieldSortingOwnLineDirectiveNearMissCapitalisedMergesSliceViolation {
	// Language=SQL
	int alpha, beta, zeta;
}
// === end ===

// === case: parenthesized_literal_initializer_sorts ===
class InputFieldSortingParenthesizedLiteralInitializerSortsSliceViolation {
	private static int clockWidth = ((120));
	private static Object widgets = "none";
}
// === end ===

// === case: pin_chunk_order_inert_reorders ===
class InputFieldSortingPinChunkOrderInertReordersSliceViolation {
	final String label = "w";

	int zeta = Integer.parseInt("1");
}
// === end ===

// === case: pin_chunk_order_skips ===
// skip-reason: cannot reorder fields: a field would move past another field whose initializer runs code or reads it, which could change the value read or written
class InputFieldSortingPinChunkOrderSkipsSliceViolation {
	int zeta = Integer.parseInt("1");
	final String label = String.valueOf(2);
}
// === end ===

// === case: pin_free_field_moves_past_pinned_pair_reorders ===
class InputFieldSortingPinFreeFieldMovesPastPinnedPairReordersSliceViolation {
	int alpha, zeta = Integer.parseInt("1"), beta = 2;
}
// === end ===

// === case: pin_inert_runs_reorders ===
class InputFieldSortingPinInertRunsReordersSliceViolation {
	int alpha = Integer.parseInt("1"), zeta;
}
// === end ===

// === case: pin_literal_runs_kept_reorders ===
class InputFieldSortingPinLiteralRunsKeptReordersSliceViolation {
	int alpha, zeta = 2, beta = Integer.parseInt("1");
}
// === end ===

// === case: pin_runs_inert_reorders ===
class InputFieldSortingPinRunsInertReordersSliceViolation {
	int alpha, zeta = Integer.parseInt("1");
}
// === end ===

// === case: pin_runs_runs_reorders ===
class InputFieldSortingPinRunsRunsReordersSliceViolation {
	int alpha, zeta = Integer.parseInt("1"), beta = Integer.parseInt("2");
}
// === end ===

// === case: pin_within_declaration_among_fields_reorders ===
class InputFieldSortingPinWithinDeclarationAmongFieldsReordersSliceViolation {
	int alpha, zeta = Integer.parseInt("1"), beta = 2;
}
// === end ===

// === case: pin_within_single_declaration_reorders ===
class InputFieldSortingPinWithinSingleDeclarationReordersSliceViolation {
	int alpha, zeta = Integer.parseInt("1"), beta = 2;
}
// === end ===

// === case: range_directive_above_enum_warns ===
// @formatter:off
enum InputFieldSortingRangeDirectiveAboveEnumWarnsSliceViolation {
	ZETA,
	ALPHA
}
// === end ===

// === case: range_directive_before_span_skips ===
// skip-reason: cannot reorder fields: a tool directive set apart from the field it leads would then lead another field
class InputFieldSortingRangeDirectiveBeforeSpanSkipsSliceViolation {
	// @formatter:off

	int zeta;
	int alpha;
}
// === end ===

// === case: range_directive_block_comment_skips ===
// skip-reason: cannot reorder fields: a comment around them switches a tool off or on for the lines after it or counts lines
class InputFieldSortingRangeDirectiveBlockCommentSkipsSliceViolation {
	/* @formatter:off */
	int zeta;
	int alpha;
}
// === end ===

// === case: range_directive_checkstyle_colon_on_alone_skips ===
// skip-reason: cannot reorder fields: a comment around them switches a tool off or on for the lines after it or counts lines
class InputFieldSortingRangeDirectiveCheckstyleColonOnAloneSkipsSliceViolation {
	int zeta;
	// CHECKSTYLE:ON
	int alpha;
}
// === end ===

// === case: range_directive_checkstyle_colon_skips ===
// skip-reason: cannot reorder fields: a comment around them switches a tool off or on for the lines after it or counts lines
class InputFieldSortingRangeDirectiveCheckstyleColonSkipsSliceViolation {
	// CHECKSTYLE:OFF
	int zeta;
	// CHECKSTYLE:ON
	int alpha;
}
// === end ===

// === case: range_directive_checkstyle_dot_on_alone_skips ===
// skip-reason: cannot reorder fields: a comment around them switches a tool off or on for the lines after it or counts lines
class InputFieldSortingRangeDirectiveCheckstyleDotOnAloneSkipsSliceViolation {
	int zeta;
	// CHECKSTYLE.ON: MagicNumber
	int alpha;
}
// === end ===

// === case: range_directive_checkstyle_dot_skips ===
// skip-reason: cannot reorder fields: a comment around them switches a tool off or on for the lines after it or counts lines
class InputFieldSortingRangeDirectiveCheckstyleDotSkipsSliceViolation {
	// CHECKSTYLE.OFF: MagicNumber
	int zeta;
	// CHECKSTYLE.ON: MagicNumber
	int alpha;
}
// === end ===

// === case: range_directive_enum_header_line_warns ===
enum InputFieldSortingRangeDirectiveEnumHeaderLineWarnsSliceViolation { // @formatter:off
	ZETA,
	ALPHA
}
// === end ===

// === case: range_directive_enum_warns ===
enum InputFieldSortingRangeDirectiveEnumWarnsSliceViolation {
	// @formatter:off
	ZETA,
	// @formatter:on
	ALPHA
}
// === end ===

// === case: range_directive_formatter_on_alone_skips ===
// skip-reason: cannot reorder fields: a comment around them switches a tool off or on for the lines after it or counts lines
class InputFieldSortingRangeDirectiveFormatterOnAloneSkipsSliceViolation {
	int zeta;
	// @formatter:on
	int alpha;
}
// === end ===

// === case: range_directive_formatter_skips ===
// skip-reason: cannot reorder fields: a comment around them switches a tool off or on for the lines after it or counts lines
class InputFieldSortingRangeDirectiveFormatterSkipsSliceViolation {
	// @formatter:off
	int zeta;
	// @formatter:on
	int alpha;
}
// === end ===

// === case: range_directive_near_miss_lowercase_reorders ===
class InputFieldSortingRangeDirectiveNearMissLowercaseReordersSliceViolation {
	// checkstyle:on
	int alpha;
	// checkstyle:off
	int zeta;
}
// === end ===

// === case: range_directive_nosonar_rides_reorders ===
class InputFieldSortingRangeDirectiveNosonarRidesReordersSliceViolation {
	int alpha;
	// NOSONAR
	int zeta;
}
// === end ===

// === case: range_directive_off_alone_skips ===
// skip-reason: cannot reorder fields: a comment around them switches a tool off or on for the lines after it or counts lines
class InputFieldSortingRangeDirectiveOffAloneSkipsSliceViolation {
	// @formatter:off
	int zeta;
	int alpha;
}
// === end ===

// === case: range_directive_other_group_interleaved_skips ===
// skip-reason: cannot reorder fields: a comment around them switches a tool off or on for the lines after it or counts lines
class InputFieldSortingRangeDirectiveOtherGroupInterleavedSkipsSliceViolation {
	int zeta;
	static int beta; // @formatter:off
	int alpha;
}
// === end ===

// === case: range_directive_outside_span_reorders ===
class InputFieldSortingRangeDirectiveOutsideSpanReordersSliceViolation {
	int alpha, zeta;

	// @formatter:off
	void m() {
	}
	// @formatter:on
}
// === end ===

// === case: range_directive_single_declaration_reorders ===
class InputFieldSortingRangeDirectiveSingleDeclarationReordersSliceViolation {
	// @formatter:off
	int alpha, zeta;
}
// === end ===

// === case: range_directive_spotless_on_alone_skips ===
// skip-reason: cannot reorder fields: a comment around them switches a tool off or on for the lines after it or counts lines
class InputFieldSortingRangeDirectiveSpotlessOnAloneSkipsSliceViolation {
	int zeta;
	// spotless:on
	int alpha;
}
// === end ===

// === case: range_directive_spotless_skips ===
// skip-reason: cannot reorder fields: a comment around them switches a tool off or on for the lines after it or counts lines
class InputFieldSortingRangeDirectiveSpotlessSkipsSliceViolation {
	// spotless:off
	int zeta;
	// spotless:on
	int alpha;
}
// === end ===

// === case: range_directive_trailing_skips ===
// skip-reason: cannot reorder fields: a comment around them switches a tool off or on for the lines after it or counts lines
class InputFieldSortingRangeDirectiveTrailingSkipsSliceViolation {
	int zeta; // @formatter:off
	int alpha; // @formatter:on
}
// === end ===

// === case: record_static_field_name_order ===
record InputFieldSortingRecordStaticFieldNameOrderSliceViolation() {
	static int a = 1, b = 2;
}
// === end ===

// === case: region_marker_blank_line_layout_skips ===
// skip-reason: cannot reorder fields: a comment between them belongs to no field
class InputFieldSortingRegionMarkerBlankLineLayoutSkipsSliceViolation {
	//region Tuning
	private int zeta;
	//endregion

	private int alpha;
}
// === end ===

// === case: region_marker_block_comment_skips ===
// skip-reason: cannot reorder fields: a comment around them switches a tool off or on for the lines after it or counts lines
class InputFieldSortingRegionMarkerBlockCommentSkipsSliceViolation {
	/* region Tuning */
	private int zeta;
	/* endregion */
	private int alpha;
}
// === end ===

// === case: region_marker_compact_skips ===
// skip-reason: cannot reorder fields: a comment around them switches a tool off or on for the lines after it or counts lines
class InputFieldSortingRegionMarkerCompactSkipsSliceViolation {
	//region Tuning
	private int zeta;
	//endregion
	private int alpha;
}
// === end ===

// === case: region_marker_editor_fold_close_alone_skips ===
// skip-reason: cannot reorder fields: a comment around them switches a tool off or on for the lines after it or counts lines
class InputFieldSortingRegionMarkerEditorFoldCloseAloneSkipsSliceViolation {
	private int zeta;
	// </editor-fold>
	private int alpha;
}
// === end ===

// === case: region_marker_editor_fold_skips ===
// skip-reason: cannot reorder fields: a comment around them switches a tool off or on for the lines after it or counts lines
class InputFieldSortingRegionMarkerEditorFoldSkipsSliceViolation {
	// <editor-fold desc="Tuning">
	private int zeta;
	// </editor-fold>
	private int alpha;
}
// === end ===

// === case: region_marker_end_alone_skips ===
// skip-reason: cannot reorder fields: a comment around them switches a tool off or on for the lines after it or counts lines
class InputFieldSortingRegionMarkerEndAloneSkipsSliceViolation {
	private int zeta;
	// endregion
	private int alpha;
}
// === end ===

// === case: region_marker_hash_end_alone_skips ===
// skip-reason: cannot reorder fields: a comment around them switches a tool off or on for the lines after it or counts lines
class InputFieldSortingRegionMarkerHashEndAloneSkipsSliceViolation {
	private int zeta;
	// #endregion
	private int alpha;
}
// === end ===

// === case: region_marker_hash_near_miss_reorders ===
class InputFieldSortingRegionMarkerHashNearMissReordersSliceViolation {
	private int alpha;
	// #regional default
	private int zeta;
}
// === end ===

// === case: region_marker_hash_skips ===
// skip-reason: cannot reorder fields: a comment around them switches a tool off or on for the lines after it or counts lines
class InputFieldSortingRegionMarkerHashSkipsSliceViolation {
	//#region Tuning
	private int zeta;
	//#endregion
	private int alpha;
}
// === end ===

// === case: region_marker_near_miss_prose_reorders ===
class InputFieldSortingRegionMarkerNearMissProseReordersSliceViolation {
	// the region it ends
	private int alpha;
	// regional default
	private int zeta;
}
// === end ===

// === case: region_marker_spaced_skips ===
// skip-reason: cannot reorder fields: a comment around them switches a tool off or on for the lines after it or counts lines
class InputFieldSortingRegionMarkerSpacedSkipsSliceViolation {
	// region
	private int zeta;
	// endregion
	private int alpha;
}
// === end ===

// === case: reorder_constant_named_like_token_warns ===
enum InputFieldSortingReorderConstantNamedLikeTokenSliceViolation {
	NUMBER,
	IDENT
}
// === end ===

// === case: reorder_two_constants_warns ===
enum InputFieldSortingReorderTwoConstantsSliceViolation {
	BETA,
	ALPHA
}
// === end ===

// === case: reorder_with_annotation_block_comment_parens_warns ===
enum InputFieldSortingReorderWithAnnotationBlockCommentParensSliceViolation {
	@SuppressWarnings(/* ( */ "x")
	BETA,
	ALPHA
}
// === end ===

// === case: reorder_with_annotation_char_literal_parens_warns ===
@interface TAnnParam {
	int value() default 0;
}

enum InputFieldSortingReorderWithAnnotationCharLiteralParensSliceViolation {
	@TAnnParam('(')
	BETA,
	ALPHA
}
// === end ===

// === case: reorder_with_annotation_comment_parens_warns ===
enum InputFieldSortingReorderWithAnnotationCommentParensSliceViolation {
	@Deprecated // has ( here
	BETA,
	ALPHA
}
// === end ===

// === case: reorder_with_annotation_multi_line_deep_warns ===
enum InputFieldSortingReorderWithAnnotationMultiLineDeepSliceViolation {
	@SuppressWarnings(
			{
					"unchecked",
					"unused"
			}
	)
	BETA,
	ALPHA
}
// === end ===

// === case: reorder_with_annotation_multi_line_warns ===
enum InputFieldSortingReorderWithAnnotationMultiLineSliceViolation {
	@SuppressWarnings(
			"unchecked"
	)
	BETA,
	ALPHA
}
// === end ===

// === case: reorder_with_annotation_string_parens_warns ===
enum InputFieldSortingReorderWithAnnotationStringParensSliceViolation {
	@SuppressWarnings("(((")
	BETA,
	ALPHA
}
// === end ===

// === case: reorder_with_annotations_warns ===
enum InputFieldSortingReorderWithAnnotationsSliceViolation {
	@Deprecated
	BETA,
	ALPHA
}
// === end ===

// === case: reorder_with_arguments_warns ===
enum InputFieldSortingReorderWithArgumentsSliceViolation {
	CHERRY("red"),
	APPLE("green")
}
// === end ===

// === case: reorder_with_block_comment_warns ===
enum InputFieldSortingReorderWithBlockCommentSliceViolation {
	/*
	 * ZEBRA docs
	 */
	ZEBRA,
	ALPHA
}
// === end ===

// === case: reorder_with_bodies_warns ===
enum InputFieldSortingReorderWithBodiesSliceViolation {
	SUBTRACT {
		@Override
		int apply(int a, int b) {
			return a - b;
		}
	},
	ADD {
		@Override
		int apply(int a, int b) {
			return a + b;
		}
	};
	abstract int apply(int a, int b);
}
// === end ===

// === case: reorder_with_comments_warns ===
enum InputFieldSortingReorderWithCommentsSliceViolation {
	// z
	ZEBRA,
	// a
	ALPHA
}
// === end ===

// === case: reorder_with_javadoc_warns ===
enum InputFieldSortingReorderWithJavadocSliceViolation {
	/** ZEBRA constant. */
	ZEBRA,
	/** ALPHA constant. */
	ALPHA
}
// === end ===

// === case: reorder_with_semicolon_and_trailing_comments_warns ===
enum InputFieldSortingReorderWithSemicolonAndTrailingCommentsSliceViolation {
	BETA, // b
	ALPHA; // a
	int x;
}
// === end ===

// === case: reorder_with_semicolon_on_last_warns ===
enum InputFieldSortingReorderWithSemicolonOnLastSliceViolation {
	BETA,
	ALPHA;
	int x;
}
// === end ===

// === case: reorder_with_trailing_comment_escaped_quote_warns ===
enum InputFieldSortingReorderWithTrailingCommentEscapedQuoteSliceViolation {
	B("test\\"), // note
	A("x")
}
// === end ===

// === case: reorder_with_trailing_comments_warns ===
enum InputFieldSortingReorderWithTrailingCommentsSliceViolation {
	CHERRY, // fruit
	APPLE, // fruit
	BANANA // fruit
}
// === end ===

// === case: reorder_with_url_in_string_arg_warns ===
enum InputFieldSortingReorderWithUrlInStringArgSliceViolation {
	B("http://example.com"),
	A("y")
}
// === end ===

// === case: same_line_and_reorder_warns ===
enum InputFieldSortingSameLineAndReorderSliceViolation {
	ZEBRA,
	ALPHA
}
// === end ===

// === case: same_line_tab_separated ===
enum InputFieldSortingSameLineTabSeparatedSliceViolation {
	BETA,
	ALPHA
}
// === end ===

// === case: same_line_three_constants ===
enum InputFieldSortingSameLineThreeConstantsSliceViolation {
	ALPHA,
	BETA,
	GAMMA
}
// === end ===

// === case: same_line_two_constants ===
enum InputFieldSortingSameLineTwoConstantsSliceViolation {
	ALPHA,
	BETA
}
// === end ===

// === case: same_line_two_with_args ===
enum InputFieldSortingSameLineTwoWithArgsSliceViolation {
	APPLE("red"),
	BANANA("yellow")
}
// === end ===

// === case: same_line_two_with_comma_in_args ===
enum InputFieldSortingSameLineTwoWithCommaInArgsSliceViolation {
	B(1, 2),
	A(3)
}
// === end ===

// === case: same_line_two_with_comma_in_char ===
enum InputFieldSortingSameLineTwoWithCommaInCharSliceViolation {
	B(','),
	A('.')
}
// === end ===

// === case: same_line_two_with_comma_in_string ===
enum InputFieldSortingSameLineTwoWithCommaInStringSliceViolation {
	B("x, y"),
	A("z")
}
// === end ===

// === case: same_line_with_semicolon ===
enum InputFieldSortingSameLineWithSemicolonSliceViolation {
	ALPHA,
	BETA;
	int x;
}
// === end ===

// === case: statement_directive_led_base_reorders_without_merge ===
class InputFieldSortingStatementDirectiveLedBaseReordersWithoutMergeSliceViolation {
	//noinspection unused
	int alpha;
	int beta, zeta;
}
// === end ===

// === case: statement_directive_led_later_reorders_without_merge ===
class InputFieldSortingStatementDirectiveLedLaterReordersWithoutMergeSliceViolation {
	int alpha;
	//noinspection unused
	int zeta;
}
// === end ===

// === case: statement_directive_near_miss_capitalised_merges ===
class InputFieldSortingStatementDirectiveNearMissCapitalisedMergesSliceViolation {
	// NoInspection unused
	int alpha, beta, zeta;
}
// === end ===

// === case: statement_directive_on_annotation_line_reorders_without_merge ===
class InputFieldSortingStatementDirectiveOnAnnotationLineReordersWithoutMergeSliceViolation {
	@Deprecated //noinspection unused
	int alpha;
	@Deprecated
	int beta, zeta;
}
// === end ===

// === case: string_constant_initializer_sorts ===
final class InputFieldSortingStringConstantInitializerSortsSliceViolation {
	private final String tag = "session:" + "x";
	private final String user = System.getProperty("user.name");

	@Override
	public String toString() {
		return user;
	}
}
// === end ===

// === case: type_enum_constant_body ===
enum InputFieldSortingTypeEnumConstantBodySliceViolation {
	INSTANCE {
		int count;
		String name;
	}
}
// === end ===

// === case: type_enum_constant_body_comment_on_opener ===
enum InputFieldSortingTypeEnumConstantBodyCommentOnOpenerSliceViolation {
	INSTANCE { // enum constant body opener
		int count;
		String name;
	}
}
// === end ===

// === case: type_enum_constant_body_single_letter_name ===
enum InputFieldSortingTypeEnumConstantBodySingleLetterNameSliceViolation {
	A {
		int count;
		String name;
	}
}
// === end ===

// === case: type_enum_constant_body_with_args ===
enum InputFieldSortingTypeEnumConstantBodyWithArgsSliceViolation {
	INSTANCE("arg") {
		int count;
		String name;
	};

	final String label;

	InputFieldSortingTypeEnumConstantBodyWithArgsSliceViolation(String label) {
		this.label = label;
	}
}
// === end ===

// === case: type_int_after_string ===
class InputFieldSortingTypeIntAfterStringSliceViolation {
	final int count = 0;
	final String name = "x";
}
// === end ===

// === case: type_names_differing_in_case_sort_by_name ===
class InputFieldSortingTypeNamesDifferingInCaseSortByNameSliceViolation {
	Foo a;
	foo b;
}
// === end ===

// === case: typeargannotation_annotated_before_unannotated ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// imports: java.util.List
@Target(ElementType.TYPE_USE)
@interface TAnnA {}

class InputFieldSortingTypeArgAnnotationAnnotatedBeforeUnannotatedSliceViolation {
	List<String> plain;
	List<@TAnnA String> annotated;
}
// === end ===

// === case: typeargannotation_empty_parens ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// imports: java.util.List
@Target(ElementType.TYPE_USE)
@interface TAnnA {}

@Target(ElementType.TYPE_USE)
@interface TAnnB {}

class InputFieldSortingTypeArgAnnotationEmptyParensSliceViolation {
	List<@TAnnA() String> aField;
	List<@TAnnB() String> bField;
}
// === end ===

// === case: typeargannotation_explicit_value_keyword ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// imports: java.util.List
@Target(ElementType.TYPE_USE)
@interface TAnnParam {
	int value() default 0;
}

class InputFieldSortingTypeArgAnnotationExplicitValueKeywordSliceViolation {
	List<@TAnnParam(value = 1) String> lower;
	List<@TAnnParam(value = 2) String> higher;
}
// === end ===

// === case: typeargannotation_lower_bound ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// imports: java.util.List
@Target(ElementType.TYPE_USE)
@interface TAnnA {}

@Target(ElementType.TYPE_USE)
@interface TAnnB {}

class InputFieldSortingTypeArgAnnotationLowerBoundSliceViolation {
	List<? super @TAnnA Number> aField;
	List<? super @TAnnB Number> bField;
}
// === end ===

// === case: typeargannotation_more_before_fewer ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// imports: java.util.List
@Target(ElementType.TYPE_USE)
@interface TAnnA {}

@Target(ElementType.TYPE_USE)
@interface TAnnB {}

class InputFieldSortingTypeArgAnnotationMoreBeforeFewerSliceViolation {
	List<@TAnnA String> oneAnn;
	List<@TAnnA @TAnnB String> twoAnns;
}
// === end ===

// === case: typeargannotation_negated_value_orders_by_key ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// imports: java.util.List
@Target(ElementType.TYPE_USE)
@interface TAnnParam {
	int value() default 0;
}

class InputFieldSortingTypeArgAnnotationNegatedValueOrdersByKeySliceViolation {
	List<@TAnnParam(-1) String> alpha;
	List<@TAnnParam(1) String> beta;
}
// === end ===

// === case: typeargannotation_parameterized ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// imports: java.util.List
@Target(ElementType.TYPE_USE)
@interface TAnnParam {
	int value() default 0;
}

class InputFieldSortingTypeArgAnnotationParameterizedSliceViolation {
	List<@TAnnParam(1) String> lower;
	List<@TAnnParam(2) String> higher;
}
// === end ===

// === case: typeargannotation_position_aware ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// imports: java.util.Map
@Target(ElementType.TYPE_USE)
@interface TAnnA {}

class InputFieldSortingTypeArgAnnotationPositionAwareSliceViolation {
	Map<String, @TAnnA String> firstArgUnannotated;
	Map<@TAnnA String, String> firstArgAnnotated;
}
// === end ===

// === case: typeargannotation_qualified ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
@Target(ElementType.TYPE_USE)
@interface TAnnA {}

@SuppressWarnings("PreferImport")
class InputFieldSortingTypeArgAnnotationQualifiedSliceViolation {
	java.util.Set<String> plain;
	java.util.Set<@TAnnA String> annotated;
}
// === end ===

// === case: typeargannotation_same_annotations_falls_to_name ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// imports: java.util.List
@Target(ElementType.TYPE_USE)
@interface TAnnA {}

class InputFieldSortingTypeArgAnnotationSameAnnotationsFallsToNameSliceViolation {
	@Deprecated
	final List<@TAnnA String> alpha = null, zebra = null;
}
// === end ===

// === case: typeargannotation_second_arg_annotated ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// imports: java.util.Map
@Target(ElementType.TYPE_USE)
@interface TAnnA {}

class InputFieldSortingTypeArgAnnotationSecondArgAnnotatedSliceViolation {
	Map<String, Integer> plain;
	Map<String, @TAnnA Integer> annotated;
}
// === end ===

// === case: typeargannotation_wildcard ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// imports: java.util.List
@Target(ElementType.TYPE_USE)
@interface TAnnA {}

@Target(ElementType.TYPE_USE)
@interface TAnnB {}

class InputFieldSortingTypeArgAnnotationWildcardSliceViolation {
	List<@TAnnA ? extends Number> aField;
	List<@TAnnB ? extends Number> bField;
}
// === end ===

// === case: typeargannotation_wildcard_bound ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// imports: java.util.List
@Target(ElementType.TYPE_USE)
@interface TAnnA {}

@Target(ElementType.TYPE_USE)
@interface TAnnB {}

class InputFieldSortingTypeArgAnnotationWildcardBoundSliceViolation {
	List<? extends @TAnnA Number> aField;
	List<? extends @TAnnB Number> bField;
}
// === end ===

// === case: typeargannotation_wrong_order ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// imports: java.util.List
@Target(ElementType.TYPE_USE)
@interface TAnnA {}

@Target(ElementType.TYPE_USE)
@interface TAnnB {}

class InputFieldSortingTypeArgAnnotationWrongOrderSliceViolation {
	List<@TAnnA String> aField;
	List<@TAnnB String> bField;
}
// === end ===