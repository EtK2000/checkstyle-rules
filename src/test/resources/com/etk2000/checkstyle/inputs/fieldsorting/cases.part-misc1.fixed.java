package com.etk2000.checkstyle.inputs.fieldsorting;

// === case: annotation_explicit_value_keyword_normalization ===
class InputFieldSortingAnnotationExplicitValueKeywordNormalizationSliceViolation {
	@SuppressWarnings("unused")
	int alpha = 2, beta = 1;
}
// === end ===

// === case: annotation_qualified ===
class InputFieldSortingAnnotationQualifiedSliceViolation {
	@Deprecated
	int alpha;
	@SuppressWarnings("unused")
	int beta;
}
// === end ===

// === case: array_c_style_mixed_style_reorders ===
class InputFieldSortingArrayCStyleMixedStyleReordersSliceViolation {
	int[] alpha, zebra;
}
// === end ===

// === case: array_c_style_plain_sibling_reorders ===
class InputFieldSortingArrayCStylePlainSiblingReordersSliceViolation {
	int codes;
	int[] elements;
}
// === end ===

// === case: array_c_style_reorders ===
class InputFieldSortingArrayCStyleReordersSliceViolation {
	int[] alpha, zebra;
}
// === end ===

// === case: array_c_style_two_dimensional_reorders ===
class InputFieldSortingArrayCStyleTwoDimensionalReordersSliceViolation {
	int[][] alpha, zebra;
}
// === end ===

// === case: array_c_style_whitespace_inside_brackets ===
class InputFieldSortingArrayCStyleWhitespaceInsideBracketsSliceViolation {
	int alpha;
	int[ ] zebra;
}
// === end ===

// === case: array_c_style_with_string_group_consolidation ===
class InputFieldSortingArrayCStyleWithStringGroupConsolidationSliceViolation {
	int[] elements;
	String alpha, zebra;
}
// === end ===

// === case: array_mixed_bracket_style_single_declarator ===
class InputFieldSortingArrayMixedBracketStyleSingleDeclaratorSliceViolation {
	String[][] alpha, zebra;
}
// === end ===

// === case: dependency_multi_var_releases_two_dependents ===
class InputFieldSortingDependencyMultiVarReleasesTwoDependentsSliceViolation {
	int alpha, beta, gamma = alpha + beta, delta = beta + alpha;
}
// === end ===

// === case: dependency_multi_var_two_dependents_pinned_skips ===
// skip-reason: cannot reorder fields: a field would move to or above an earlier field whose initializer reads it, which would then see the default value
class InputFieldSortingDependencyMultiVarTwoDependentsPinnedSkipsSliceViolation {
	int gamma = this.alpha, delta = this.beta;
	int alpha = 1, beta = 2;
}
// === end ===

// === case: dependency_non_adjacent_anon_pair ===
// skip-reason: cannot reorder fields: a field would move to or above an earlier field whose initializer reads it, which would then see the default value
class InputFieldSortingDependencyNonAdjacentAnonPairSliceViolation {
	final Object alpha = new Object() {
		final String snapshot = String.valueOf(gamma);
	};
	final Object beta = new Object() {}, gamma = new Object() {};
}
// === end ===

// === case: dependency_non_adjacent_plain ===
class InputFieldSortingDependencyNonAdjacentPlainSliceViolation {
	final String beta = "b", label = "w", alpha = label + "!";
}
// === end ===

// === case: dependency_non_adjacent_two_between ===
class InputFieldSortingDependencyNonAdjacentTwoBetweenSliceViolation {
	final String label = "w";
	final Object holder = new Object() {
		final String copy = label;
	};
	final String alpha = String.valueOf(holder), beta = String.valueOf(holder);
}
// === end ===

// === case: dependency_null_order_cross_chunk_anon_wait ===
// skip-reason: cannot reorder fields: a field would have to follow a dependency in a later chunk
class InputFieldSortingDependencyNullOrderCrossChunkAnonWaitSliceViolation {
	Object a2 = new Object() {
	};
	final Object a0 = new Object() {}, p0 = a2;
	Object p2 = a0;
}
// === end ===

// === case: init_backward_qualified_read_reorders ===
class InputFieldSortingInitBackwardQualifiedReadReordersSliceViolation {
	int alpha;
	private long count = 3;
	long total = count * 2L;
}
// === end ===

// === case: init_block_this_read_of_later_constant_moves ===
class InputFieldSortingInitBlockThisReadOfLaterConstantMovesSliceViolation {
	final int alpha = 5, zeta = 9;

	{
		System.out.println(alpha);
	}
}
// === end ===

// === case: init_forward_read_constant_target_reorders ===
class InputFieldSortingInitForwardReadConstantTargetReordersSliceViolation {
	private final int count = 3, total = count * 2;
}
// === end ===

// === case: init_forward_read_qualified_string_constant_reorders ===
class InputFieldSortingInitForwardReadQualifiedStringConstantReordersSliceViolation {
	private final String label = "w";
	private final int total = label.length();
}
// === end ===

// === case: init_forward_read_secondary_name_skips ===
// skip-reason: cannot reorder fields: a field would move to or above an earlier field whose initializer reads it, which would then see the default value
class InputFieldSortingInitForwardReadSecondaryNameSkipsSliceViolation {
	private int alpha, total = this.count * 2;
	private int beta, count = 3;
}
// === end ===

// === case: init_forward_read_this_constant_target_reorders ===
class InputFieldSortingInitForwardReadThisConstantTargetReordersSliceViolation {
	final int count = 3;

	int total = count * 2;
}
// === end ===

// === case: init_forward_read_uninitialized_target_reorders ===
class InputFieldSortingInitForwardReadUninitializedTargetReordersSliceViolation {
	private int count, total = count * 2;
}
// === end ===

// === case: init_this_forward_read_of_inert_reorders ===
class InputFieldSortingInitThisForwardReadOfInertReordersSliceViolation {
	int count;
	int total = count + Integer.parseInt("1");
}
// === end ===

// === case: init_written_lambda_local_named_like_later_field_reorders ===
// imports: java.util.function.Supplier
class InputFieldSortingInitWrittenLambdaLocalNamedLikeLaterFieldReordersSliceViolation {
	int alpha;
	Supplier<Object> supplier = () -> {
		final int rate;
		rate = 2;
		return rate;
	};
	int rate = Integer.parseInt("1");
}
// === end ===