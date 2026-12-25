package com.etk2000.checkstyle.inputs.preferstaticimport;

// === case: comments_grow_single_line_past_budget ===
// imports: static java.util.Objects.isNull

class InputPreferStaticImportSpansCommentsGrowSingleLinePastBudgetSliceViolation {
	boolean first(Object someParameterName, boolean anotherFlagIsSet) {
		/**/
		/**/
		/**/
		/**/
		/**/
		/**/
		/**/
		/**/
		/**/
		/**/
		/**/
		/**/
		return isNull(someParameterName) && anotherFlagIsSet;
	}

	boolean second(Object someParameterName, boolean anotherFlagIsSet) {
		/**/
		/**/
		/**/
		/**/
		/**/
		/**/
		/**/
		/**/
		/**/
		/**/
		/**/
		/**/
		return isNull(someParameterName) && anotherFlagIsSet;
	}
}
// === end ===

// === case: comments_grow_single_line_to_budget ===
// imports: static java.util.Objects.isNull

class InputPreferStaticImportSpansCommentsGrowSingleLineToBudgetSliceViolation {
	boolean first(Object someParameterName, boolean theOtherFlagSet) {
		return /**/ /**/ /**/ /**/ /**/ /**/ /**/ /**/ /**/ /**/ /**/ /**/ isNull(someParameterName) && theOtherFlagSet;
	}

	boolean second(Object someParameterName, boolean theOtherFlagSet) {
		return /**/ /**/ /**/ /**/ /**/ /**/ /**/ /**/ /**/ /**/ /**/ /**/ isNull(someParameterName) && theOtherFlagSet;
	}
}
// === end ===

// === case: dot_at_end_of_line_over_the_line_budget ===
// imports: static java.util.Objects.requireNonNull

class InputPreferStaticImportSpansDotAtEndOfLineOverTheLineBudgetSliceViolation {
	Object first(Object someReasonablyLongParameterName, Object anotherFairlyLongName) {
		return someReasonablyLongParameterName.toString() + anotherFairlyLongName
				+ requireNonNull(someReasonablyLongParameterName);
	}

	Object second(Object someReasonablyLongParameterName, Object anotherFairlyLongName) {
		return anotherFairlyLongName.toString() + someReasonablyLongParameterName
				+ requireNonNull(anotherFairlyLongName);
	}
}
// === end ===

// === case: dot_at_end_of_line_over_the_line_budget_only_after_tab_expansion ===
// imports: static java.util.Objects.requireNonNull

class InputPreferStaticImportSpansDotAtEndOfLineOverTheLineBudgetOnlyAfterTabExpansionSliceViolation {
	Object first(Object someReasonablyLongName, Object anotherFairlyLongName) {
		synchronized (this) {
			synchronized (this) {
				return someReasonablyLongName.toString() + anotherFairlyLongName
						+ requireNonNull(someReasonablyLongName);
			}
		}
	}

	Object second(Object someReasonablyLongName, Object anotherFairlyLongName) {
		synchronized (this) {
			synchronized (this) {
				return anotherFairlyLongName.toString() + someReasonablyLongName
						+ requireNonNull(anotherFairlyLongName);
			}
		}
	}
}
// === end ===

// === case: dot_at_end_of_line_over_the_line_budget_with_directive_comment ===
// imports: static java.util.Objects.requireNonNull

class InputPreferStaticImportSpansDotAtEndOfLineOverTheLineBudgetWithDirectiveCommentSliceViolation {
	Object first(Object someReasonablyLongParameterName, Object anotherFairlyLongName) {
		return someReasonablyLongParameterName.toString() + anotherFairlyLongName + requireNonNull(someReasonablyLongParameterName); // NOSONAR
	}

	Object second(Object someReasonablyLongParameterName, Object anotherFairlyLongName) {
		return anotherFairlyLongName.toString() + someReasonablyLongParameterName + requireNonNull(anotherFairlyLongName); // NOSONAR
	}
}
// === end ===