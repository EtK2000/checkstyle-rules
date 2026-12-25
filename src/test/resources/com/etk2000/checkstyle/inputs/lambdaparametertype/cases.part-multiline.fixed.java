package com.etk2000.checkstyle.inputs.lambdaparametertype;

// === case: multiline_budget_relaxation_arm ===
// imports: java.util.Comparator
class InputLambdaParamMultilineBudgetRelaxationArmSliceViolation {
	void m() {
		final Comparator<String> c =
				(firstParameterWithAnExtremelyLongDescriptiveNameHere, secondParameterWithALongName) -> 0;
	}
}
// === end ===

// === case: multiline_budget_relaxation_at_equality ===
// imports: java.util.Comparator
class InputLambdaParamMultilineBudgetRelaxationAtEqualitySliceViolation {
	void m() {
		final Comparator<String> c = (firstParameterPaddedTo37CharactersAbc, secondParameterPaddedTo37CharsAbcdefg) -> 0
				+ 1234;
	}
}
// === end ===

// === case: multiline_budget_widest_interior_line_at_equality ===
// imports: java.util.Comparator
// imports: java.util.Map
class InputLambdaParamMultilineBudgetWidestInteriorLineAtEqualitySliceViolation {
	void m() {
		final Comparator<Map<Integer, Integer>> c =
				(firstParameterPaddedTo37CharactersAbc, secondParameterPaddedTo37CharsAbcdefg) -> 0;
	}
}
// === end ===

// === case: multiline_budget_widest_last_line_at_equality ===
// imports: java.util.Comparator
// imports: java.util.Set
class InputLambdaParamMultilineBudgetWidestLastLineAtEqualitySliceViolation {
	void m() {
		final Comparator<Set<Character>> c =
				(firstParameterPaddedTo37CharactersAbc, secondParameterPaddedTo37CharsAbcdefg) -> 0;
	}
}
// === end ===

// === case: multiline_budget_widest_last_line_at_equality_annotated ===
// imports: java.util.Comparator
// imports: java.util.Map
class InputLambdaParamMultilineBudgetWidestLastLineAtEqualityAnnotatedSliceViolation {
	@interface A {}

	@interface B {}

	void m() {
		final Comparator<Map<Character, String>> c =
				(@A var firstParameterPaddedTo37CharactersAbc, @B var secondParameterPaddedTo37CharsAbcdefg) -> 0;
	}
}
// === end ===