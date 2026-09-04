// === case: annotated_base_dimension_lambda_param ===
// skip-reason: cannot move the brackets: a type-use annotation precedes them
// imports: java.util.function.BiConsumer
@SuppressWarnings("unused")
class InputArrayTypeStyleAnnotatedBaseDimensionLambdaParamSliceViolation {
	@interface A {}

	BiConsumer<int[][], Integer> b = (a, y) -> {};
}
// === end ===

// === case: annotated_base_dimension_multi_line_method_return ===
// skip-reason: cannot move the brackets: a type-use annotation precedes them
@SuppressWarnings("unused")
class InputArrayTypeStyleAnnotatedBaseDimensionMultiLineMethodReturnSliceViolation {
	@interface A {}

	int @A [] method()
			[] { return null; }
}
// === end ===

// === case: declaration_continues_for_each ===
@SuppressWarnings("unused")
class InputArrayTypeStyleDeclarationContinuesForEachSliceViolation {
	void m(int[][] grid) {
		for (var row
				: grid)
			row[0] = 1;
	}
}
// === end ===

// === case: declaration_continues_method_brace_next_line ===
@SuppressWarnings("unused")
class InputArrayTypeStyleDeclarationContinuesMethodBraceNextLineSliceViolation {
	int[] method() {
		return null;
	}
}
// === end ===

// === case: for_each_c_style ===
@SuppressWarnings("unused")
class InputArrayTypeStyleForEachCStyleSliceViolation {
	void m(int[][] grid) {
		for (var row : grid)
			row[0] = 1;
	}
}
// === end ===

// === case: for_each_compound ===
@SuppressWarnings("unused")
class InputArrayTypeStyleForEachCompoundSliceViolation {
	void m(int[][][] cube) {
		for (var plane : cube)
			plane[0][0] = 1;
	}
}
// === end ===

// === case: for_each_mixed_java_and_c_style ===
@SuppressWarnings("unused")
class InputArrayTypeStyleForEachMixedJavaAndCStyleSliceViolation {
	void m(int[][][] cube) {
		for (var plane : cube)
			plane[0][0] = 1;
	}
}
// === end ===

// === case: for_loop_single_var_fixed ===
@SuppressWarnings("unused")
class InputArrayTypeStyleForLoopSingleVarFixedSliceViolation {
	void m(int[] a, int step) {
		for (var x = a; x.length < 10; step += 1)
			break;
	}
}
// === end ===

// === case: generic_method_multi_param_lambda ===
@SuppressWarnings("unused")
class InputArrayTypeStyleGenericMethodMultiParamLambdaSliceViolation {
	BiConsumer<X, Y> b = (a, y) -> {};
}
// === end ===

// === case: generic_method_multi_param_lambda_c_style_on_last ===
@SuppressWarnings("unused")
class InputArrayTypeStyleGenericMethodMultiParamLambdaCStyleOnLastSliceViolation {
	BiConsumer<X, Y> b = (a, y) -> {};
}
// === end ===

// === case: generic_method_multi_param_lambda_c_style_on_middle ===
@SuppressWarnings("unused")
class InputArrayTypeStyleGenericMethodMultiParamLambdaCStyleOnMiddleSliceViolation {
	TriConsumer<X, Y, Z> t = (a, b, c) -> {};
}
// === end ===

// === case: name_on_earlier_line_multi_line_method_return ===
@SuppressWarnings("unused")
class InputArrayTypeStyleNameOnEarlierLineMultiLineMethodReturnSliceViolation {
	int[] method
			() {
		return null;
	}
}
// === end ===

// === case: params_span_lines_multi_line_method_return ===
@SuppressWarnings("unused")
class InputArrayTypeStyleParamsSpanLinesMultiLineMethodReturnSliceViolation {
	int[] method(
			int a
	) {
		return new int[a];
	}
}
// === end ===

// === case: type_on_earlier_line_for_each ===
@SuppressWarnings("unused")
class InputArrayTypeStyleTypeOnEarlierLineForEachSliceViolation {
	void m(int[][] grid) {
		for (var
				row : grid)
			row[0] = 1;
	}
}
// === end ===

// === case: type_on_earlier_line_multi_line_method_return ===
@SuppressWarnings("unused")
class InputArrayTypeStyleTypeOnEarlierLineMultiLineMethodReturnSliceViolation {
	int[]
			method() {
		return null;
	}
}
// === end ===