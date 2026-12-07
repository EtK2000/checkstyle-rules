package com.etk2000.checkstyle.inputs.fieldsorting;

@interface AnnV {}

@interface BnnV {}

@interface Min {
	int value();
}

// === case: annotation_annotated_before_unannotated ===
class InputFieldSortingAnnotationAnnotatedBeforeUnannotatedSliceViolation {
	String plain;
	@Deprecated
	String annotated;
}
// === end ===

// === case: annotation_array_value_close_brace_own_line ===
class InputFieldSortingAnnotationArrayValueCloseBraceOwnLineSliceViolation {
	int alpha;
	@SuppressWarnings({
			"unused",
			"rawtypes"
	})
	int zebra;
}
// === end ===

// === case: annotation_explicit_value_keyword_normalization ===
class InputFieldSortingAnnotationExplicitValueKeywordNormalizationSliceViolation {
	@SuppressWarnings(value = "unused")
	int alpha = 2, beta = 1;
}
// === end ===

// === case: annotation_multi_annotation ===
class InputFieldSortingAnnotationMultiAnnotationSliceViolation {
	@AnnV
	@BnnV
	String abField;
	@BnnV
	String bField;
}
// === end ===

// === case: annotation_multi_line_close_trailing_constants ===
enum InputFieldSortingAnnotationMultiLineCloseTrailingConstantsSliceViolation {
	@SuppressWarnings(
		"unchecked"
	)
	BETA,
	ALPHA
}
// === end ===

// === case: annotation_negated_value_orders_by_key ===
class InputFieldSortingAnnotationNegatedValueOrdersByKeySliceViolation {
	@Min(-1)
	private int alpha;
	@Min(1)
	private int beta;
}
// === end ===

// === case: annotation_qualified ===
class InputFieldSortingAnnotationQualifiedSliceViolation {
	@java.lang.Deprecated
	int alpha;
	@java.lang.SuppressWarnings("unused")
	int beta;
}
// === end ===

// === case: annotation_same_annotation_name ===
class InputFieldSortingAnnotationSameAnnotationNameSliceViolation {
	@Deprecated
	String alpha, zebra;
}
// === end ===

// === case: annotation_same_line_trailing_constants ===
enum InputFieldSortingAnnotationSameLineTrailingConstantsSliceViolation {
	@Deprecated
	BETA,
	ALPHA
}
// === end ===

// === case: annotation_static ===
// skip-reason: cannot reorder fields: a static field carries annotations
class InputFieldSortingAnnotationStaticSliceViolation {
	@SuppressWarnings("unused")
	static String beta;
	@Deprecated
	static String alpha;
}
// === end ===

// === case: annotation_wrong_annotation_order ===
class InputFieldSortingAnnotationWrongAnnotationOrderSliceViolation {
	@Deprecated
	int alpha;
	@SuppressWarnings("unused")
	int beta;
}
// === end ===

// === case: array_c_style_mixed_style_reorders ===
class InputFieldSortingArrayCStyleMixedStyleReordersSliceViolation {
	int alpha[];
	int[] zebra;
}
// === end ===

// === case: array_c_style_plain_sibling_reorders ===
class InputFieldSortingArrayCStylePlainSiblingReordersSliceViolation {
	int codes;
	int elements[];
}
// === end ===

// === case: array_c_style_reorders ===
class InputFieldSortingArrayCStyleReordersSliceViolation {
	int alpha[];
	int zebra[];
}
// === end ===

// === case: array_c_style_secondary_bracket_self_rebuild ===
class InputFieldSortingArrayCStyleSecondaryBracketSelfRebuildSliceViolation {
	int alpha, zebra[];
	String beta;
}
// === end ===

// === case: array_c_style_two_dimensional_reorders ===
class InputFieldSortingArrayCStyleTwoDimensionalReordersSliceViolation {
	int alpha[][];
	int zebra[][];
}
// === end ===

// === case: array_c_style_whitespace_inside_brackets ===
class InputFieldSortingArrayCStyleWhitespaceInsideBracketsSliceViolation {
	int alpha;
	int zebra[ ];
}
// === end ===

// === case: array_c_style_with_string_group_consolidation ===
class InputFieldSortingArrayCStyleWithStringGroupConsolidationSliceViolation {
	int elements[];
	String alpha, zebra;
}
// === end ===

// === case: array_dimension_at_the_cap_sorts ===
class InputFieldSortingArrayDimensionAtTheCapSortsSliceViolation {
	static int[] sizes = new int[65536];
	static Object registry = "r";
}
// === end ===

// === case: array_distinct_element_types ===
class InputFieldSortingArrayDistinctElementTypesSliceViolation {
	int[] codes;
	String[] names;
}
// === end ===

// === case: array_int_after_string ===
class InputFieldSortingArrayIntAfterStringSliceViolation {
	int plain;
	int[] arr;
	String name;
}
// === end ===

// === case: array_mixed_bracket_style_multi_var_skips ===
// skip-reason: cannot reorder fields: a declarator carries its own C-style array brackets
class InputFieldSortingArrayMixedBracketStyleMultiVarSkipsSliceViolation {
	private String[] y[], x;
}
// === end ===

// === case: array_mixed_bracket_style_single_declarator ===
class InputFieldSortingArrayMixedBracketStyleSingleDeclaratorSliceViolation {
	String[] alpha[];
	String[] zebra[];
}
// === end ===

// === case: array_multi_var_reorders ===
class InputFieldSortingArrayMultiVarReordersSliceViolation {
	int[] alpha, zebra;
}
// === end ===

// === case: array_multidim_and_scalar ===
class InputFieldSortingArrayMultidimAndScalarSliceViolation {
	int scalar;
	int[] vector;
	int[][] matrix;
}
// === end ===

// === case: array_primitive_after_array ===
class InputFieldSortingArrayPrimitiveAfterArraySliceViolation {
	char letter;
	double[] values;
}
// === end ===

// === case: case_insensitive_sort ===
enum InputFieldSortingCaseInsensitiveSortSliceViolation {
	beta,
	Alpha
}
// === end ===

// === case: chunk_mixed_chunks ===
class InputFieldSortingChunkMixedChunksSliceViolation {
	final int finalWithValue = 1;

	final int finalNoValue;

	int nonFinal;

	InputFieldSortingChunkMixedChunksSliceViolation(int value) {
		this.finalNoValue = value;
	}
}
// === end ===

// === case: constants_annotation_type_name_order ===
@interface InputFieldSortingConstantsAnnotationTypeNameOrderSliceViolation {
	int FIRST = 1;
	int SECOND = 2;
}
// === end ===

// === case: constants_enum_name_order ===
enum InputFieldSortingConstantsEnumNameOrderSliceViolation {
	ONE;

	static final int MAX = 10;
	static final int MIN = 1;
}
// === end ===

// === case: constants_record_name_order ===
record InputFieldSortingConstantsRecordNameOrderSliceViolation(int x) {
	static final int A = 1;
	static final int B = 2;
}
// === end ===

// === case: constants_sorted_not_merged_with_non_constants ===
class InputFieldSortingConstantsSortedNotMergedWithNonConstantsSliceViolation {
	static final int ALPHA = 1;
	static final int ZETA = 2;

	static int alpha, gamma;
}
// === end ===

// === case: dependency_alpha_after_dep_chain ===
class InputFieldSortingDependencyAlphaAfterDepChainSliceViolation {
	static final int ALPHA = 5;
	static final int BASE = 10;
	static final int DERIVED = BASE + 1;
}
// === end ===

// === case: dependency_forward_ref ===
// skip-reason: cannot reorder fields: a field would move to or above an earlier field whose initializer reads it, which would then see the default value
class InputFieldSortingDependencyForwardRefSliceViolation {
	int beta = this.alpha + 1;
	int alpha = 10;
}
// === end ===

// === case: dependency_later_chunk_anon_field_init ===
// skip-reason: cannot reorder fields: a field would have to follow a dependency in a later chunk
class InputFieldSortingDependencyLaterChunkAnonFieldInitSliceViolation {
	final Object holder = new Object() {
		final long seed = counter;
	};

	long counter;
}
// === end ===

// === case: dependency_later_chunk_method_body_boundary ===
class InputFieldSortingDependencyLaterChunkMethodBodyBoundarySliceViolation {
	final Object holder = new Object() {
		long seed() {
			return counter;
		}
	};

	long counter;
}
// === end ===

// === case: dependency_later_chunk_plain ===
// skip-reason: cannot reorder fields: a field would have to follow a dependency in a later chunk
class InputFieldSortingDependencyLaterChunkPlainSliceViolation {
	final long seed = this.counter + 1;

	long counter;
}
// === end ===

// === case: dependency_later_chunk_plain_backward ===
// skip-reason: cannot reorder fields: a field would have to follow a dependency in a later chunk
class InputFieldSortingDependencyLaterChunkPlainBackwardSliceViolation {
	long counter = 5;

	final long seed = counter + 1;
}
// === end ===

// === case: dependency_later_chunk_with_chunk_violation ===
// skip-reason: cannot reorder fields: a field would have to follow a dependency in a later chunk
class InputFieldSortingDependencyLaterChunkWithChunkViolationSliceViolation {
	long counter;

	final Object holder = new Object() {
		final long seed = counter;
	};
}
// === end ===

// === case: dependency_multi_var_releases_two_dependents ===
class InputFieldSortingDependencyMultiVarReleasesTwoDependentsSliceViolation {
	int alpha, beta;
	int gamma = this.alpha + this.beta;
	int delta = this.beta + this.alpha;
}
// === end ===

// === case: dependency_multi_var_two_dependents_pinned_skips ===
// skip-reason: cannot reorder fields: a field would move to or above an earlier field whose initializer reads it, which would then see the default value
class InputFieldSortingDependencyMultiVarTwoDependentsPinnedSkipsSliceViolation {
	int gamma = this.alpha;
	int delta = this.beta;
	int alpha = 1, beta = 2;
}
// === end ===

// === case: dependency_non_adjacent_anon_pair ===
// skip-reason: cannot reorder fields: a field would move to or above an earlier field whose initializer reads it, which would then see the default value
class InputFieldSortingDependencyNonAdjacentAnonPairSliceViolation {
	final Object alpha = new Object() {
		final String snapshot = String.valueOf(gamma);
	};
	final Object beta = new Object() {
	};
	final Object gamma = new Object() {
	};
}
// === end ===

// === case: dependency_non_adjacent_one_between ===
class InputFieldSortingDependencyNonAdjacentOneBetweenSliceViolation {
	final String label = "w";
	final Object holder = new Object() {
		final String copy = label;
	};
	final String alpha = String.valueOf(holder);
}
// === end ===

// === case: dependency_non_adjacent_plain ===
class InputFieldSortingDependencyNonAdjacentPlainSliceViolation {
	final String beta = "b", label = "w";
	final String alpha = this.label + "!";
}
// === end ===

// === case: dependency_non_adjacent_two_between ===
class InputFieldSortingDependencyNonAdjacentTwoBetweenSliceViolation {
	final String label = "w";
	final Object holder = new Object() {
		final String copy = label;
	};
	final String alpha = String.valueOf(holder);
	final String beta = String.valueOf(holder);
}
// === end ===

// === case: dependency_non_adjacent_two_targets ===
class InputFieldSortingDependencyNonAdjacentTwoTargetsSliceViolation {
	final String label = "w", name = "n";
	final Object holder = new Object() {
		final String copy = name + label;
	};
	final String alpha = String.valueOf(holder);
}
// === end ===

// === case: dependency_null_order_cross_chunk_anon_wait ===
// skip-reason: cannot reorder fields: a field would have to follow a dependency in a later chunk
class InputFieldSortingDependencyNullOrderCrossChunkAnonWaitSliceViolation {
	Object a2 = new Object() {
	};
	final Object a0 = new Object() {
	};
	final Object p0 = a2;
	Object p2 = a0;
}
// === end ===

// === case: dependency_null_order_cycle_beats_later_chunk ===
// skip-reason: cannot reorder fields: they have a circular dependency
class InputFieldSortingDependencyNullOrderCycleBeatsLaterChunkSliceViolation {
	final long seed = this.counter + 1;

	long counter = seed;
}
// === end ===

// === case: dependency_null_order_cycle_beats_multi_var ===
// skip-reason: cannot reorder fields: they have a circular dependency
class InputFieldSortingDependencyNullOrderCycleBeatsMultiVarSliceViolation {
	int a = 1, c = this.d;
	int d = c;
}
// === end ===

// === case: dependency_null_order_earlier_chunk_dep_multi_var ===
// skip-reason: cannot reorder fields: a dependency is bound in a multi-variable declaration
class InputFieldSortingDependencyNullOrderEarlierChunkDepMultiVarSliceViolation {
	final int k = 0;

	int a = 1, c = this.b + k;
	int b = a;
}
// === end ===

// === case: dependency_null_order_later_chunk_beats_multi_var ===
// skip-reason: cannot reorder fields: a field would have to follow a dependency in a later chunk
class InputFieldSortingDependencyNullOrderLaterChunkBeatsMultiVarSliceViolation {
	final Object a = new Object() {
	}, c = new Object() {
		final Object x = b;
	};
	final Object b = a;
	final Object k = this.counter;

	Object counter;
}
// === end ===

// === case: dependency_null_order_multi_var_anon_cycle ===
// skip-reason: cannot reorder fields: a dependency is bound in a multi-variable declaration
class InputFieldSortingDependencyNullOrderMultiVarAnonCycleSliceViolation {
	final Object a = new Object() {
	}, c = new Object() {
		final Object x = b;
	};
	final Object b = a;
}
// === end ===

// === case: dependency_null_order_multi_var_plain_cycle ===
// skip-reason: cannot reorder fields: a dependency is bound in a multi-variable declaration
class InputFieldSortingDependencyNullOrderMultiVarPlainCycleSliceViolation {
	int a = 1, c = this.b;
	int b = a;
}
// === end ===

// === case: dependency_two_names_of_one_multi_var ===
// skip-reason: cannot reorder fields: a field would move to or above an earlier field whose initializer reads it, which would then see the default value
class InputFieldSortingDependencyTwoNamesOfOneMultiVarSliceViolation {
	int sum = this.alpha + this.beta;
	int alpha = 1, beta = 2;
}
// === end ===

// === case: detached_directive_above_blank_line_skips ===
// skip-reason: cannot reorder fields: a tool directive set apart from the field it leads would then lead another field
class InputFieldSortingDetachedDirectiveAboveBlankLineSkipsSliceViolation {
	//noinspection unused

	int zeta;
	int alpha;
}
// === end ===

// === case: detached_directive_leading_entry_kept_reorders ===
class InputFieldSortingDetachedDirectiveLeadingEntryKeptReordersSliceViolation {
	//noinspection unused

	int alpha;
	int beta, zeta;
}
// === end ===

// === case: detached_directive_trailing_entry_kept_reorders ===
class InputFieldSortingDetachedDirectiveTrailingEntryKeptReordersSliceViolation {
	int alpha; //noinspection unused
	int beta;
	int gamma, zeta;
}
// === end ===

// === case: detached_directive_trailing_line_above_skips ===
// skip-reason: cannot reorder fields: a tool directive set apart from the field it leads would then lead another field
class InputFieldSortingDetachedDirectiveTrailingLineAboveSkipsSliceViolation {
	final int limit = 1; //noinspection unused
	int zeta;
	int alpha;
}
// === end ===

// === case: division_by_a_nonzero_literal_sorts ===
class InputFieldSortingDivisionByANonzeroLiteralSortsSliceViolation {
	static final int HALF = 1 / 2;
	static final Object REGISTRY = System.getProperty("registry");
}
// === end ===

// === case: init_backward_qualified_read_reorders ===
class InputFieldSortingInitBackwardQualifiedReadReordersSliceViolation {
	int alpha;
	private long count = 3;
	long total = this.count * 2L;
}
// === end ===

// === case: init_block_this_read_of_later_constant_moves ===
class InputFieldSortingInitBlockThisReadOfLaterConstantMovesSliceViolation {
	final int alpha = 5;
	final int zeta = 9;

	{
		System.out.println(this.alpha);
	}
}
// === end ===

// === case: init_forward_read_anonymous_field_initializer_skips ===
// skip-reason: cannot reorder fields: a field would move to or above an earlier field whose initializer reads it, which would then see the default value
class InputFieldSortingInitForwardReadAnonymousFieldInitializerSkipsSliceViolation {
	private Object total = new Object() {
		final int seen = InputFieldSortingInitForwardReadAnonymousFieldInitializerSkipsSliceViolation.this.count;
	};
	private int count = 3;
}
// === end ===

// === case: init_forward_read_anonymous_init_block_skips ===
// skip-reason: cannot reorder fields: a field would move to or above an earlier field whose initializer reads it, which would then see the default value
class InputFieldSortingInitForwardReadAnonymousInitBlockSkipsSliceViolation {
	private Object total = new Object() {
		{
			System.out.println(InputFieldSortingInitForwardReadAnonymousInitBlockSkipsSliceViolation.this.count);
		}
	};
	private int count = 3;
}
// === end ===

// === case: init_forward_read_anonymous_nested_skips ===
// skip-reason: cannot reorder fields: a field would move to or above an earlier field whose initializer reads it, which would then see the default value
class InputFieldSortingInitForwardReadAnonymousNestedSkipsSliceViolation {
	private Object total = new Object() {
		final Object inner = new Object() {
			final int seen = InputFieldSortingInitForwardReadAnonymousNestedSkipsSliceViolation.this.count;
		};
	};
	private int count = 3;
}
// === end ===

// === case: init_forward_read_anonymous_static_init_skips ===
// skip-reason: cannot reorder fields: a field would move to or above an earlier field whose initializer reads it, which would then see the default value
class InputFieldSortingInitForwardReadAnonymousStaticInitSkipsSliceViolation {
	private static Object total = new Object() {
		static {
			System.out.println(InputFieldSortingInitForwardReadAnonymousStaticInitSkipsSliceViolation.label);
		}
	};
	private static String label = String.valueOf("w");
}
// === end ===

// === case: init_forward_read_class_literal_concat_target_skips ===
// skip-reason: cannot reorder fields: a field would move to or above an earlier field whose initializer reads it, which would then see the default value
class InputFieldSortingInitForwardReadClassLiteralConcatTargetSkipsSliceViolation {
	private final int total = this.label.length();
	private final String label = "a" + int.class;
}
// === end ===

// === case: init_forward_read_computed_final_target_skips ===
// skip-reason: cannot reorder fields: a field would move to or above an earlier field whose initializer reads it, which would then see the default value
class InputFieldSortingInitForwardReadComputedFinalTargetSkipsSliceViolation {
	private final int total = this.count * 2;
	private final int count = Integer.parseInt("3");
}
// === end ===

// === case: init_forward_read_constant_target_reorders ===
class InputFieldSortingInitForwardReadConstantTargetReordersSliceViolation {
	private final int count = 3;
	private final int total = this.count * 2;
}
// === end ===

// === case: init_forward_read_created_array_concat_target_skips ===
// skip-reason: cannot reorder fields: a field would move to or above an earlier field whose initializer reads it, which would then see the default value
class InputFieldSortingInitForwardReadCreatedArrayConcatTargetSkipsSliceViolation {
	private final int total = this.label.length();
	private final String label = "a" + new int[0];
}
// === end ===

// === case: init_forward_read_division_by_zero_target_skips ===
// skip-reason: cannot reorder fields: a field would move to or above an earlier field whose initializer reads it, which would then see the default value
class InputFieldSortingInitForwardReadDivisionByZeroTargetSkipsSliceViolation {
	private final long total = this.ratio * 2L;
	private final int ratio = 1 / 0;
}
// === end ===

// === case: init_forward_read_final_array_target_skips ===
// skip-reason: cannot reorder fields: a field would move to or above an earlier field whose initializer reads it, which would then see the default value
class InputFieldSortingInitForwardReadFinalArrayTargetSkipsSliceViolation {
	private final int total = this.counts.length;
	private final int[] counts = {1, 2};
}
// === end ===

// === case: init_forward_read_in_lambda_skips ===
// skip-reason: cannot reorder fields: a field would move to or above an earlier field whose initializer reads it, which would then see the default value
class InputFieldSortingInitForwardReadInLambdaSkipsSliceViolation {
	private Runnable total = () -> System.out.println(this.count);
	private int count = 3;
}
// === end ===

// === case: init_forward_read_null_concat_target_skips ===
// skip-reason: cannot reorder fields: a field would move to or above an earlier field whose initializer reads it, which would then see the default value
class InputFieldSortingInitForwardReadNullConcatTargetSkipsSliceViolation {
	private final int total = this.label.length();
	private final String label = "a" + null;
}
// === end ===

// === case: init_forward_read_of_later_static_reorders ===
class InputFieldSortingInitForwardReadOfLaterStaticReordersSliceViolation {
	static class Q {
		private int alpha, total = Q.count * 2;
		private static int count = 3;
	}
}
// === end ===

// === case: init_forward_read_qualified_string_constant_reorders ===
class InputFieldSortingInitForwardReadQualifiedStringConstantReordersSliceViolation {
	private final java.lang.String label = "w";
	private final int total = this.label.length();
}
// === end ===

// === case: init_forward_read_qualified_type_name_skips ===
// package: com.etk2000.checkstyle.inputs.fieldsorting
// skip-reason: cannot reorder fields: a field would move to or above an earlier field whose initializer reads it, which would then see the default value
class InputFieldSortingInitForwardReadQualifiedTypeNameSkipsSliceViolation {
	private static int total = com.etk2000.checkstyle.inputs.fieldsorting.InputFieldSortingInitForwardReadQualifiedTypeNameSkipsSliceViolation.count * 2;
	private static int count = 3;
}
// === end ===

// === case: init_forward_read_same_declaration_skips ===
// skip-reason: cannot reorder fields: a field would move to or above an earlier field whose initializer reads it, which would then see the default value
class InputFieldSortingInitForwardReadSameDeclarationSkipsSliceViolation {
	private int total = this.count * 2, count = 3;
}
// === end ===

// === case: init_forward_read_secondary_name_skips ===
// skip-reason: cannot reorder fields: a field would move to or above an earlier field whose initializer reads it, which would then see the default value
class InputFieldSortingInitForwardReadSecondaryNameSkipsSliceViolation {
	private int alpha, total = this.count * 2;
	private int count = 3;
	private int beta;
}
// === end ===

// === case: init_forward_read_static_qualified_skips ===
// skip-reason: cannot reorder fields: a field would move to or above an earlier field whose initializer reads it, which would then see the default value
class InputFieldSortingInitForwardReadStaticQualifiedSkipsSliceViolation {
	private static int total = InputFieldSortingInitForwardReadStaticQualifiedSkipsSliceViolation.count * 2;
	private static int count = 3;
}
// === end ===

// === case: init_forward_read_switch_target_skips ===
// skip-reason: cannot reorder fields: a field would move to or above an earlier field whose initializer reads it, which would then see the default value
class InputFieldSortingInitForwardReadSwitchTargetSkipsSliceViolation {
	private final int total = this.count * 2;
	private final int count = switch (1) {
		case 1 -> 3;
		default -> 4;
	};
}
// === end ===

// === case: init_forward_read_this_concat_target_skips ===
// skip-reason: cannot reorder fields: a field would move to or above an earlier field whose initializer reads it, which would then see the default value
class InputFieldSortingInitForwardReadThisConcatTargetSkipsSliceViolation {
	private final int total = this.label.length();
	private final String label = "a" + this;
}
// === end ===

// === case: init_forward_read_this_constant_target_reorders ===
class InputFieldSortingInitForwardReadThisConstantTargetReordersSliceViolation {
	final int count = 3;

	int total = this.count * 2;
}
// === end ===

// === case: init_forward_read_this_skips ===
// skip-reason: cannot reorder fields: a field would move to or above an earlier field whose initializer reads it, which would then see the default value
class InputFieldSortingInitForwardReadThisSkipsSliceViolation {
	private int total = this.count * 2;
	private int count = 3;
}
// === end ===

// === case: init_forward_read_this_skips_other_group_sorts ===
// skip-reason: cannot reorder fields: a field would move to or above an earlier field whose initializer reads it, which would then see the default value
class InputFieldSortingInitForwardReadThisSkipsOtherGroupSortsSliceViolation {
	private static final int ALPHA = 2;
	private static final int ZETA = 1;
	private int total = this.count * 2;
	private int count = 3;
}
// === end ===

// === case: init_forward_read_uninitialized_target_reorders ===
class InputFieldSortingInitForwardReadUninitializedTargetReordersSliceViolation {
	private int count;
	private int total = this.count * 2;
}
// === end ===

// === case: init_forward_write_skips ===
// skip-reason: cannot reorder fields: a field would move to or above an earlier field whose initializer reads it, which would then see the default value
class InputFieldSortingInitForwardWriteSkipsSliceViolation {
	int alpha = (beta = 5) + 1;
	int beta = 2;
}
// === end ===

// === case: init_local_class_in_lambda_reads_later_field_skips ===
// imports: java.util.function.IntSupplier
// skip-reason: cannot reorder fields: a field would move past another field whose initializer runs code or reads it, which could change the value read or written
class InputFieldSortingInitLocalClassInLambdaReadsLaterFieldSkipsSliceViolation {
	static int alpha = compute(() -> {
		class Reader {
			int read() {
				return zeta;
			}
		}

		return new Reader().read();
	});
	static int zeta = 5;

	static int compute(IntSupplier supplier) {
		return supplier.getAsInt();
	}
}
// === end ===

// === case: init_pattern_variable_of_earlier_statement_reads_later_field_reorders ===
// imports: java.util.function.Function
class InputFieldSortingInitPatternVariableOfEarlierStatementReadsLaterFieldReordersSliceViolation {
	static InputFieldSortingInitPatternVariableOfEarlierStatementReadsLaterFieldReordersSliceViolation handler;
	static Function<Object, String> describe = o -> {
		if (o instanceof InputFieldSortingInitPatternVariableOfEarlierStatementReadsLaterFieldReordersSliceViolation handler)
			return handler.toString();
		return InputFieldSortingInitPatternVariableOfEarlierStatementReadsLaterFieldReordersSliceViolation.handler.toString();
	};
}
// === end ===

// === case: init_self_qualified_read_reorders ===
class InputFieldSortingInitSelfQualifiedReadReordersSliceViolation {
	private int count = this.count + 1;
	private String label;
}
// === end ===

// === case: init_this_forward_read_of_inert_reorders ===
class InputFieldSortingInitThisForwardReadOfInertReordersSliceViolation {
	int count;
	int total = this.count + Integer.parseInt("1");
}
// === end ===

// === case: init_written_lambda_local_named_like_later_field_reorders ===
// imports: java.util.function.Supplier
class InputFieldSortingInitWrittenLambdaLocalNamedLikeLaterFieldReordersSliceViolation {
	int alpha;
	Supplier<Object> supplier = () -> {
		int rate;
		rate = 2;
		return rate;
	};
	int rate = Integer.parseInt("1");
}
// === end ===

// === case: inner_enum ===
class InputFieldSortingInnerEnumSliceViolation {
	enum Inner {
		BETA,
		ALPHA
	}
}
// === end ===

// === case: interface_field_name_order ===
interface InputFieldSortingInterfaceFieldNameOrderSliceViolation {
	int FIRST = 1;
	int SECOND = 2;
}
// === end ===

// === case: lambda_parameter_named_like_later_field_not_a_dependency ===
// imports: java.util.function.DoubleUnaryOperator
class InputFieldSortingLambdaParameterNamedLikeLaterFieldNotADependencySliceViolation {
	private final double rate = 1.5;
	private final DoubleUnaryOperator discount = rate -> rate * 0.9;
}
// === end ===

// === case: leading_block_comment_no_star_continuation ===
class InputFieldSortingLeadingBlockCommentNoStarContinuationSliceViolation {
	int alpha;
	/* block
	continuing line without a star
	*/
	String zebra;
}
// === end ===

// === case: leading_block_comment_opener_on_code_line ===
// skip-reason: cannot reorder fields: a field shares a line with other code
class InputFieldSortingLeadingBlockCommentOpenerOnCodeLineSliceViolation {
	int zebra; /* start
	// middle
	*/
	int alpha;
}
// === end ===

// === case: leading_comment_separated_by_blank ===
// skip-reason: cannot reorder fields: a comment between them belongs to no field
class InputFieldSortingLeadingCommentSeparatedByBlankSliceViolation {
	int zebra;
	// a note about nothing in particular

	int alpha;
}
// === end ===

// === case: lexer_string_with_block_comment_marker ===
class InputFieldSortingLexerStringWithBlockCommentMarkerSliceViolation {
	final String alpha = "one", zebra = "a /* fake block */ b";
}
// === end ===

// === case: line_count_directive_above_first_field_skips ===
// skip-reason: cannot reorder fields: a comment around them switches a tool off or on for the lines after it or counts lines
class InputFieldSortingLineCountDirectiveAboveFirstFieldSkipsSliceViolation {
	// CHECKSTYLE IGNORE MagicNumber FOR NEXT 2 LINES
	private int zeta = 42;
	private int alpha;

	int days() {
		return 365;
	}
}
// === end ===

// === case: line_count_directive_multiline_block_on_name_line_skips ===
// skip-reason: cannot reorder fields: a comment around them switches a tool off or on for the lines after it or counts lines
class InputFieldSortingLineCountDirectiveMultilineBlockOnNameLineSkipsSliceViolation {
	/* CHECKSTYLE IGNORE MagicNumber FOR NEXT 1 LINES
	 */ private int zeta = 7;
	private int alpha;
}
// === end ===

// === case: line_count_directive_one_line_skips ===
// skip-reason: cannot reorder fields: a comment around them switches a tool off or on for the lines after it or counts lines
class InputFieldSortingLineCountDirectiveOneLineSkipsSliceViolation {
	// CHECKSTYLE IGNORE MagicNumber FOR NEXT 1 LINES
	private int zeta = 42;
	private int alpha;
}
// === end ===

// === case: line_count_directive_trailing_line_above_skips ===
// skip-reason: cannot reorder fields: a comment around them switches a tool off or on for the lines after it or counts lines
class InputFieldSortingLineCountDirectiveTrailingLineAboveSkipsSliceViolation {
	static int other; // CHECKSTYLE IGNORE MagicNumber FOR NEXT 2 LINES
	int zeta = 42;
	int alpha;
}
// === end ===

// === case: line_count_directive_window_ends_above_span_reorders ===
class InputFieldSortingLineCountDirectiveWindowEndsAboveSpanReordersSliceViolation {
	static int other; // CHECKSTYLE IGNORE MagicNumber FOR NEXT 1 LINES

	int alpha, zeta = 42;
}
// === end ===

// === case: line_count_directive_window_from_below_skips ===
// skip-reason: cannot reorder fields: a comment around them switches a tool off or on for the lines after it or counts lines
class InputFieldSortingLineCountDirectiveWindowFromBelowSkipsSliceViolation {
	int zeta = 42;
	int alpha;
	static int other; // CHECKSTYLE IGNORE MagicNumber FOR -1 LINES
}
// === end ===

// === case: line_count_directive_zero_count_on_span_skips ===
// skip-reason: cannot reorder fields: a comment around them switches a tool off or on for the lines after it or counts lines
class InputFieldSortingLineCountDirectiveZeroCountOnSpanSkipsSliceViolation {
	int zeta; // CHECKSTYLE IGNORE MagicNumber FOR NEXT 0 LINES
	int alpha;
}
// === end ===

// === case: nested_parens_in_args ===
enum InputFieldSortingNestedParensInArgsSliceViolation {
	B((new int[] {1, 2})),
	A(new int[] {3})
}
// === end ===

// === case: nested_type_constant_initializer_sorts ===
// imports: java.util.ArrayList
// imports: java.util.List
final class InputFieldSortingNestedTypeConstantInitializerSortsSliceViolation {
	static final class Registry {
		static final int RATE = 10;
		static final List<String> NAMES = new ArrayList<>();
	}

	static int sampleRate = 10;

	static {
		Registry.NAMES.add("default");
	}
}
// === end ===