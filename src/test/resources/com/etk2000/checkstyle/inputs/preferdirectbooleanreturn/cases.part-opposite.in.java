package com.etk2000.checkstyle.inputs.preferdirectbooleanreturn;

// === case: opposite_grid_inline_else_unbraced ===
class InputPreferDirectBooleanReturnOppositeGridInlineElseUnbracedSliceViolation {
	boolean m(boolean flag) {
		if (flag) return true; // violation: Return the condition directly instead of an if returning boolean literals.
		else
			return false;
	}
}
// === end ===

// === case: opposite_grid_parent_if_then_unbraced ===
class InputPreferDirectBooleanReturnOppositeGridParentIfThenUnbracedSliceViolation {
	boolean m(boolean flag, boolean other) {
		if (flag)
			if (other) // violation: Return the condition directly instead of an if returning boolean literals.
				return true;
			else
				return false;
		throw new IllegalStateException();
	}
}
// === end ===

// === case: opposite_lambda_boxed_condition_bails ===
// imports: java.util.function.Supplier
// skip-reason: cannot return the condition directly: it may be a null 'Boolean', which the 'if' throws on but a direct return would hand back
class InputPreferDirectBooleanReturnOppositeLambdaBoxedConditionBailsSliceViolation {
	Supplier<Boolean> m(Boolean flag) {
		return () -> {
			if (flag) // violation: Return the condition directly instead of an if returning boolean literals.
				return true;
			return false;
		};
	}
}
// === end ===

// === case: opposite_length_exactly_max ===
class InputPreferDirectBooleanReturnOppositeLengthExactlyMaxSliceViolation {
	boolean m(
			boolean conditionFlagWithAVeryLongDescriptiveParameterName,
			boolean valueFlagWithAnEquallyLongDescriptiveParameterName
	) {
		if (conditionFlagWithAVeryLongDescriptiveParameterName && valueFlagWithAnEquallyLongDescriptiveParameterName) // violation [maxLineLength>=120]: Return the condition directly instead of an if returning boolean literals.
			return true;
		return false;
	}
}
// === end ===

// === case: opposite_masked_atomic_length_exactly_max ===
class InputPreferDirectBooleanReturnOppositeMaskedAtomicLengthExactlyMaxSliceViolation {
	boolean m(String s) {
		if (s.equals("(aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")) return false; // violation [maxLineLength>=120]: Return the condition directly instead of an if returning boolean literals.
		return true;
	}
}
// === end ===

// === case: opposite_nested_collapse_two_passes ===
// multi-fix-expected
class InputPreferDirectBooleanReturnOppositeNestedCollapseTwoPassesSliceViolation {
	boolean m(boolean a, boolean b) {
		if (a) {
			if (b) // violation: Return the condition directly instead of an if returning boolean literals.
				return true;
			return false;
		}
		return false;
	}
}
// === end ===

// === case: opposite_paren_literal ===
class InputPreferDirectBooleanReturnOppositeParenLiteralSliceViolation {
	boolean m(boolean flag) {
		if (flag) return (true); // violation: Return the condition directly instead of an if returning boolean literals.
		return false;
	}
}
// === end ===

// === case: opposite_prefix_length_exactly_max ===
class InputPreferDirectBooleanReturnOppositePrefixLengthExactlyMaxSliceViolation {
	boolean m(boolean flag, String s) {
		if (flag) if (s.equals("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")) return true; // violation [maxLineLength>=120]: Return the condition directly instead of an if returning boolean literals.
		else return false;
		throw new IllegalStateException();
	}
}
// === end ===

// === case: opposite_return_type_boxed_boolean_condition_bails ===
// skip-reason: cannot return the condition directly: it may be a null 'Boolean', which the 'if' throws on but a direct return would hand back
class InputPreferDirectBooleanReturnOppositeReturnTypeBoxedBooleanConditionBailsSliceViolation {
	Boolean m(Boolean a) {
		if (a) // violation: Return the condition directly instead of an if returning boolean literals.
			return true;
		return false;
	}
}
// === end ===

// === case: opposite_return_type_boxed_boolean_condition_negated_emits_not ===
class InputPreferDirectBooleanReturnOppositeReturnTypeBoxedBooleanConditionNegatedEmitsNotSliceViolation {
	Boolean m(Boolean a) {
		if (a) // violation: Return the condition directly instead of an if returning boolean literals.
			return false;
		return true;
	}
}
// === end ===

// === case: opposite_return_type_boxed_boolean_method_reported ===
class InputPreferDirectBooleanReturnOppositeReturnTypeBoxedBooleanMethodReportedSliceViolation {
	Boolean m(boolean a) {
		if (a) return true; // violation: Return the condition directly instead of an if returning boolean literals.
		return false;
	}
}
// === end ===

// === case: opposite_return_type_boxed_boolean_negated_condition_bails ===
// skip-reason: cannot return the condition directly: it may be a null 'Boolean', which the 'if' throws on but a direct return would hand back
class InputPreferDirectBooleanReturnOppositeReturnTypeBoxedBooleanNegatedConditionBailsSliceViolation {
	Boolean m(Boolean a) {
		if (!a) // violation: Return the condition directly instead of an if returning boolean literals.
			return false;
		return true;
	}
}
// === end ===

// === case: opposite_return_type_object_boxed_condition_bails ===
// skip-reason: cannot return the condition directly: it may be a null 'Boolean', which the 'if' throws on but a direct return would hand back
class InputPreferDirectBooleanReturnOppositeReturnTypeObjectBoxedConditionBailsSliceViolation {
	Object m(Boolean a) {
		if (a) // violation: Return the condition directly instead of an if returning boolean literals.
			return true;
		return false;
	}
}
// === end ===

// === case: opposite_return_type_primitive_boxed_condition_reported ===
class InputPreferDirectBooleanReturnOppositeReturnTypePrimitiveBoxedConditionReportedSliceViolation {
	boolean m(Boolean a) {
		if (a) // violation: Return the condition directly instead of an if returning boolean literals.
			return true;
		return false;
	}
}
// === end ===

// === case: opposite_suffix_length_exactly_max ===
class InputPreferDirectBooleanReturnOppositeSuffixLengthExactlyMaxSliceViolation {
	boolean m(boolean flag, String s) {
		if (flag) {
			if (s.equals("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")) // violation [maxLineLength>=120]: Return the condition directly instead of an if returning boolean literals.
				return true;
			else
				return false; }
		throw new IllegalStateException();
	}
}
// === end ===