package com.etk2000.checkstyle.inputs.arraytypestyle;

// === case: annotated_base_dimension_field ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// skip-reason: cannot move the brackets: a type-use annotation precedes them
@SuppressWarnings("unused")
class InputArrayTypeStyleAnnotatedBaseDimensionFieldSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface A {}

	int @A [] x[]; // violation: Array brackets must be on the type, not after 'x'.
}
// === end ===

// === case: annotated_base_dimension_for_init ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// skip-reason: cannot move the brackets: a type-use annotation precedes them
@SuppressWarnings("unused")
class InputArrayTypeStyleAnnotatedBaseDimensionForInitSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface A {}

	void m(int[][] grid, int step) {
		for (int @A [] x[] = grid; x.length < 10; step += 1) // violation: Array brackets must be on the type, not after 'x'.
			break;
	}
}
// === end ===

// === case: annotated_base_dimension_lambda_param ===
// skip-reason: cannot move the brackets: a type-use annotation precedes them
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// imports: java.util.function.BiConsumer
@SuppressWarnings("unused")
class InputArrayTypeStyleAnnotatedBaseDimensionLambdaParamSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface A {}

	BiConsumer<int[][], Integer> b = (int @A [] a[], Integer y) -> {}; // violation: Array brackets must be on the type, not after 'a'.
}
// === end ===

// === case: annotated_base_dimension_local ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// skip-reason: cannot move the brackets: a type-use annotation precedes them
@SuppressWarnings("unused")
class InputArrayTypeStyleAnnotatedBaseDimensionLocalSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface A {}

	void m() {
		final int @A [] lb[] = {{1}}; // violation: Array brackets must be on the type, not after 'lb'.
		lb[0][0] = 1;
	}
}
// === end ===

// === case: annotated_base_dimension_method_return ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// skip-reason: cannot move the brackets: a type-use annotation precedes them
@SuppressWarnings("unused")
class InputArrayTypeStyleAnnotatedBaseDimensionMethodReturnSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface A {}

	int @A [] method()[] { // violation: Array brackets must be on the type, not after 'method'.
		return null;
	}
}
// === end ===

// === case: annotated_base_dimension_mixed_depth_in_call_argument_lambda ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// skip-reason: cannot move the brackets: a type-use annotation precedes them
@SuppressWarnings("unused")
class InputArrayTypeStyleAnnotatedBaseDimensionMixedDepthInCallArgumentLambdaSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface A {}

	void m() {
		run(() -> { final int @A [] alpha[], beta; }); // violation: Array brackets must be on the type, not after 'alpha'.
	}

	void run(Runnable task) {
		task.run();
	}
}
// === end ===

// === case: annotated_base_dimension_multi_line_method_return ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// skip-reason: cannot move the brackets: a type-use annotation precedes them
@SuppressWarnings("unused")
class InputArrayTypeStyleAnnotatedBaseDimensionMultiLineMethodReturnSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface A {}

	int @A [] method()
			[] // violation: Array brackets must be on the type, not after 'method'.
			{ return null; }
}
// === end ===

// === case: annotated_base_dimension_multi_line_var ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// skip-reason: cannot move the brackets: a type-use annotation precedes them
@SuppressWarnings("unused")
class InputArrayTypeStyleAnnotatedBaseDimensionMultiLineVarSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface A {}

	int @A [] x
			[]; // violation: Array brackets must be on the type, not after 'x'.
}
// === end ===

// === case: annotated_base_dimension_param ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// skip-reason: cannot move the brackets: a type-use annotation precedes them
@SuppressWarnings("unused")
class InputArrayTypeStyleAnnotatedBaseDimensionParamSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface A {}

	void m(int @A [] x[]) {} // violation: Array brackets must be on the type, not after 'x'.
}
// === end ===

// === case: annotated_base_dimension_second_of_two ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// skip-reason: cannot move the brackets: a type-use annotation precedes them
@SuppressWarnings("unused")
class InputArrayTypeStyleAnnotatedBaseDimensionSecondOfTwoSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface A {}

	int[] @A [] x[]; // violation: Array brackets must be on the type, not after 'x'.
}
// === end ===

// === case: annotated_field ===
class InputArrayTypeStyleAnnotatedFieldSliceViolation {
	@Deprecated
	int annotatedField[]; // violation: Array brackets must be on the type, not after 'annotatedField'.
}
// === end ===

// === case: annotated_param ===
@SuppressWarnings("unused")
class InputArrayTypeStyleAnnotatedParamSliceViolation {
	void annotatedParam(@Deprecated int p[]) { // violation: Array brackets must be on the type, not after 'p'.
		p[0] = 1;
	}
}
// === end ===

// === case: annotation_argument_parens_not_treated_as_method_parens ===
// skip-reason: cannot move the brackets: multi-variable declaration
@SuppressWarnings("unused")
class InputArrayTypeStyleAnnotationArgumentParensNotTreatedAsMethodParensSliceViolation {
	@interface Ann {
		String value();
	}

	void m(int[] a, boolean cond) {
		for (@Ann("x") int x[] = a, y = 1; cond; ++y) // violation: Array brackets must be on the type, not after 'x'.
			break;
	}
}
// === end ===

// === case: annotation_between_dimensions ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// skip-reason: cannot move the brackets: a type-use annotation precedes them
@SuppressWarnings("unused")
class InputArrayTypeStyleAnnotationBetweenDimensionsSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface A {}

	int x[] @A []; // violation: Array brackets must be on the type, not after 'x'.
}
// === end ===

// === case: annotation_between_method_return_dimensions ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// skip-reason: cannot move the brackets: a type-use annotation precedes them
@SuppressWarnings("unused")
class InputArrayTypeStyleAnnotationBetweenMethodReturnDimensionsSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface A {}

	int method()[] @A [] { // violation: Array brackets must be on the type, not after 'method'.
		return null;
	}
}
// === end ===

// === case: annotation_with_arguments_between_name_and_brackets ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// skip-reason: cannot move the brackets: a type-use annotation precedes them
@SuppressWarnings("unused")
class InputArrayTypeStyleAnnotationWithArgumentsBetweenNameAndBracketsSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface A {
		int value();
	}

	int x @A(1) []; // violation: Array brackets must be on the type, not after 'x'.
}
// === end ===

// === case: annotation_with_arguments_on_line_above_brackets ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// skip-reason: cannot move the brackets: a type-use annotation precedes them
@SuppressWarnings("unused")
class InputArrayTypeStyleAnnotationWithArgumentsOnLineAboveBracketsSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface A {
		int value();
	}

	int x @A(1)
			[]; // violation: Array brackets must be on the type, not after 'x'.
}
// === end ===