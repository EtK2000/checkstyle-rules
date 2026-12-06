package com.etk2000.checkstyle.inputs.preferdirectbooleanreturn;

// === case: combine_and ===
class InputPreferDirectBooleanReturnCombineAndSliceViolation {
	boolean m(boolean a, String s) {
		return a && s.isEmpty();
	}
}
// === end ===

// === case: combine_and_assign_wraps ===
class InputPreferDirectBooleanReturnCombineAndAssignWrapsSliceViolation {
	boolean m(boolean x, String s) {
		return (x = s.isEmpty()) && s.isBlank();
	}
}
// === end ===

// === case: combine_and_comment ===
class InputPreferDirectBooleanReturnCombineAndCommentSliceViolation {
	boolean m(boolean a, boolean b, String s) {
		return a && b && s.isEmpty(); // note
	}
}
// === end ===

// === case: combine_and_multiline_cond ===
class InputPreferDirectBooleanReturnCombineAndMultilineCondSliceViolation {
	boolean m(boolean a, boolean b, String s) {
		return a && b && s.isEmpty();
	}
}
// === end ===

// === case: combine_and_ternary_wraps ===
class InputPreferDirectBooleanReturnCombineAndTernaryWrapsSliceViolation {
	boolean m(boolean a, boolean b, boolean c, boolean d) {
		return a && (b ? c : d);
	}
}
// === end ===

// === case: combine_grid_braced_else_unbraced ===
class InputPreferDirectBooleanReturnCombineGridBracedElseUnbracedSliceViolation {
	boolean m(boolean flag, String s) {
		return flag && s.isEmpty();
	}
}
// === end ===

// === case: combine_grid_braced_trailing ===
class InputPreferDirectBooleanReturnCombineGridBracedTrailingSliceViolation {
	boolean m(boolean flag, String s) {
		return flag && s.isEmpty();
	}
}
// === end ===

// === case: combine_grid_inline_else_braced ===
class InputPreferDirectBooleanReturnCombineGridInlineElseBracedSliceViolation {
	boolean m(boolean flag, String s) {
		return flag && s.isEmpty();
	}
}
// === end ===

// === case: combine_grid_inline_else_unbraced ===
class InputPreferDirectBooleanReturnCombineGridInlineElseUnbracedSliceViolation {
	boolean m(boolean flag, String s) {
		return flag && s.isEmpty();
	}
}
// === end ===

// === case: combine_grid_next_line_else_braced ===
class InputPreferDirectBooleanReturnCombineGridNextLineElseBracedSliceViolation {
	boolean m(boolean flag, String s) {
		return flag && s.isEmpty();
	}
}
// === end ===

// === case: combine_grid_next_line_else_unbraced ===
class InputPreferDirectBooleanReturnCombineGridNextLineElseUnbracedSliceViolation {
	boolean m(boolean flag, String s) {
		return flag && s.isEmpty();
	}
}
// === end ===

// === case: combine_grid_next_line_trailing ===
class InputPreferDirectBooleanReturnCombineGridNextLineTrailingSliceViolation {
	boolean m(boolean flag, String s) {
		return flag && s.isEmpty();
	}
}
// === end ===

// === case: combine_grid_parent_if_then_unbraced ===
class InputPreferDirectBooleanReturnCombineGridParentIfThenUnbracedSliceViolation {
	boolean m(boolean flag, boolean other, String s) {
		if (flag)
			return other || s.isEmpty();
		throw new IllegalStateException();
	}
}
// === end ===

// === case: combine_length_exactly_max ===
class InputPreferDirectBooleanReturnCombineLengthExactlyMaxSliceViolation {
	boolean m(
			boolean conditionFlagWithAVeryLongDescriptiveParameterName,
			boolean valueFlagWithAnEquallyLongDescriptiveParameterName
	) {
		return conditionFlagWithAVeryLongDescriptiveParameterName && valueFlagWithAnEquallyLongDescriptiveParameterName;
	}
}
// === end ===

// === case: combine_or_negated ===
class InputPreferDirectBooleanReturnCombineOrNegatedSliceViolation {
	boolean m(boolean a, String s) {
		return !a || s.isEmpty();
	}
}
// === end ===

// === case: combine_return_type_boolean_supplier_lambda_reported ===
// imports: java.util.function.BooleanSupplier
class InputPreferDirectBooleanReturnCombineReturnTypeBooleanSupplierLambdaReportedSliceViolation {
	BooleanSupplier m(boolean a, String s) {
		return () -> {
			return a && s.isEmpty();
		};
	}
}
// === end ===

// === case: combine_return_type_boxed_boolean_method_not_reported ===
class InputPreferDirectBooleanReturnCombineReturnTypeBoxedBooleanMethodNotReportedSliceViolation {
	Boolean m(boolean a, Boolean b) {
		if (a)
			return b;
		return false;
	}
}
// === end ===

// === case: combine_return_type_comparable_method_not_reported ===
class InputPreferDirectBooleanReturnCombineReturnTypeComparableMethodNotReportedSliceViolation {
	Comparable<Boolean> m(boolean a, Comparable<Boolean> b) {
		if (a)
			return b;
		return false;
	}
}
// === end ===

// === case: combine_return_type_object_method_not_reported ===
class InputPreferDirectBooleanReturnCombineReturnTypeObjectMethodNotReportedSliceViolation {
	Object m(boolean a) {
		if (a)
			return true;
		return "x";
	}
}
// === end ===

// === case: combine_return_type_predicate_lambda_reported ===
// imports: java.util.function.Predicate
class InputPreferDirectBooleanReturnCombineReturnTypePredicateLambdaReportedSliceViolation {
	Predicate<String> m(boolean a) {
		final Predicate<String> check = s -> {
			return a && s.isEmpty();
		};
		return check;
	}
}
// === end ===

// === case: combine_return_type_primitive_method_reported ===
class InputPreferDirectBooleanReturnCombineReturnTypePrimitiveMethodReportedSliceViolation {
	boolean m(boolean a, boolean b) {
		return a && b;
	}
}
// === end ===

// === case: combine_return_type_supplier_lambda_inside_boolean_method_not_reported ===
// imports: java.util.function.Supplier
class InputPreferDirectBooleanReturnCombineReturnTypeSupplierLambdaInsideBooleanMethodNotReportedSliceViolation {
	boolean m(boolean a, String s) {
		final Supplier<Boolean> check = () -> {
			if (a)
				return s.isEmpty();
			return false;
		};
		return check.get();
	}
}
// === end ===

// === case: combine_return_type_supplier_lambda_not_reported ===
// imports: java.util.function.Supplier
class InputPreferDirectBooleanReturnCombineReturnTypeSupplierLambdaNotReportedSliceViolation {
	Supplier<Boolean> m(boolean a, String s) {
		return () -> {
			if (a)
				return s.isEmpty();
			return false;
		};
	}
}
// === end ===

// === case: combine_return_type_unresolved_lambda_target_not_reported ===
class InputPreferDirectBooleanReturnCombineReturnTypeUnresolvedLambdaTargetNotReportedSliceViolation {
	void m(boolean a, String s) {
		run(() -> {
			if (a)
				return s.isEmpty();
			return false;
		});
	}
}
// === end ===