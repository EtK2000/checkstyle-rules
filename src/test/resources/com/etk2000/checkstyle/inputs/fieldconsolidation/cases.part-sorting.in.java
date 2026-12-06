package com.etk2000.checkstyle.inputs.fieldconsolidation;

// === case: sorting_not_suppressed_annotation_on_field ===
class InputFieldConsolidationViolationSortingNotSuppressedAnnotationOnField {
	@SuppressWarnings("FieldSorting")
	int beta;
	@SuppressWarnings("FieldSorting")
	int alpha; // violation: Fields 'alpha' and 'beta' (type 'int') must be declared on one line.
}
// === end ===

// === case: sorting_not_suppressed_anonymous_body ===
@SuppressWarnings("FieldSorting")
class InputFieldConsolidationViolationSortingNotSuppressedAnonymousBody {
	final Object holder = new Object() {
		int beta;
		int alpha; // violation: Fields 'alpha' and 'beta' (type 'int') must be declared on one line.
	};
}
// === end ===

// === case: sorting_not_suppressed_lowercase_value ===
@SuppressWarnings("fieldsorting")
class InputFieldConsolidationViolationSortingNotSuppressedLowercaseValue {
	int beta;
	int alpha; // violation: Fields 'alpha' and 'beta' (type 'int') must be declared on one line.
}
// === end ===

// === case: sorting_not_suppressed_other_value ===
@SuppressWarnings("unused")
class InputFieldConsolidationViolationSortingNotSuppressedOtherValue {
	int beta;
	int alpha; // violation: Fields 'alpha' and 'beta' (type 'int') must be declared on one line.
}
// === end ===

// === case: sorting_not_suppressed_prefixed_value ===
@SuppressWarnings("checkstyle:FieldSorting")
class InputFieldConsolidationViolationSortingNotSuppressedPrefixedValue {
	int beta;
	int alpha; // violation: Fields 'alpha' and 'beta' (type 'int') must be declared on one line.
}
// === end ===

// === case: sorting_suppressed_adjacent_unsorted_keeps_source_order ===
@SuppressWarnings("FieldSorting")
class InputFieldConsolidationViolationSortingSuppressedAdjacentUnsortedKeepsSourceOrder {
	int beta;
	int alpha; // violation: Fields 'alpha' and 'beta' (type 'int') must be declared on one line.
}
// === end ===

// === case: sorting_suppressed_array_value_first ===
@SuppressWarnings({"FieldSorting", "x"})
class InputFieldConsolidationViolationSortingSuppressedArrayValueFirst {
	int beta;
	int alpha; // violation: Fields 'alpha' and 'beta' (type 'int') must be declared on one line.
}
// === end ===

// === case: sorting_suppressed_array_value_second ===
@SuppressWarnings({"unused", "FieldSorting"})
class InputFieldConsolidationViolationSortingSuppressedArrayValueSecond {
	int beta;
	int alpha; // violation: Fields 'alpha' and 'beta' (type 'int') must be declared on one line.
}
// === end ===

// === case: sorting_suppressed_blank_line_between_adjacent ===
@SuppressWarnings("FieldSorting")
class InputFieldConsolidationViolationSortingSuppressedBlankLineBetweenAdjacent {
	int beta;

	int alpha; // violation: Fields 'alpha' and 'beta' (type 'int') must be declared on one line.
}
// === end ===

// === case: sorting_suppressed_c_style_rebuilt_in_source_order ===
@SuppressWarnings("FieldSorting")
class InputFieldConsolidationViolationSortingSuppressedCStyleRebuiltInSourceOrder {
	int beta[];
	int alpha[]; // violation: Fields 'alpha' and 'beta' (type 'int[]') must be declared on one line.
}
// === end ===

// === case: sorting_suppressed_chain_broken_by_other_type ===
@SuppressWarnings("FieldSorting")
class InputFieldConsolidationViolationSortingSuppressedChainBrokenByOtherType {
	int a;
	int b; // violation: Fields 'b' and 'a' (type 'int') must be declared on one line.
	String s;
	int c;
	int d; // violation: Fields 'd' and 'c' (type 'int') must be declared on one line.
}
// === end ===

// === case: sorting_suppressed_collapse_source_order ===
@SuppressWarnings("FieldSorting")
class InputFieldConsolidationViolationSortingSuppressedCollapseSourceOrder {
	int zeta =
			1;
	int alpha; // violation: Fields 'alpha' and 'zeta' (type 'int') must be declared on one line.
}
// === end ===

// === case: sorting_suppressed_enclosing_only_nested_sorted ===
@SuppressWarnings("FieldSorting")
class InputFieldConsolidationViolationSortingSuppressedEnclosingOnlyNestedSorted {
	class Inner {
		int beta;
		String label;
		int alpha; // violation: Fields 'alpha' and 'beta' (type 'int') must be declared on one line.
	}
}
// === end ===

// === case: sorting_suppressed_enum_constant_body ===
enum InputFieldConsolidationViolationSortingSuppressedEnumConstantBody {
	@SuppressWarnings("FieldSorting")
	INSTANCE {
		int beta;
		int alpha; // violation: Fields 'alpha' and 'beta' (type 'int') must be declared on one line.
	}
}
// === end ===

// === case: sorting_suppressed_enum_fields ===
@SuppressWarnings("FieldSorting")
enum InputFieldConsolidationViolationSortingSuppressedEnumFields {
	ALPHA;

	int beta;
	int alpha; // violation: Fields 'alpha' and 'beta' (type 'int') must be declared on one line.
}
// === end ===

// === case: sorting_suppressed_explicit_value ===
@SuppressWarnings(value = "FieldSorting")
class InputFieldConsolidationViolationSortingSuppressedExplicitValue {
	int beta;
	int alpha; // violation: Fields 'alpha' and 'beta' (type 'int') must be declared on one line.
}
// === end ===

// === case: sorting_suppressed_explicit_value_array ===
@SuppressWarnings(value = {"FieldSorting"})
class InputFieldConsolidationViolationSortingSuppressedExplicitValueArray {
	int beta;
	int alpha; // violation: Fields 'alpha' and 'beta' (type 'int') must be declared on one line.
}
// === end ===

// === case: sorting_suppressed_first_trailing_comment_stays ===
@SuppressWarnings("FieldSorting")
class InputFieldConsolidationViolationSortingSuppressedFirstTrailingCommentStays {
	int beta; // b
	int alpha; // violation: Fields 'alpha' and 'beta' (type 'int') must be declared on one line.
}
// === end ===

// === case: sorting_suppressed_local_class ===
class InputFieldConsolidationViolationSortingSuppressedLocalClass {
	void m() {
		@SuppressWarnings("FieldSorting")
		class Local {
			int beta;
			int alpha; // violation: Fields 'alpha' and 'beta' (type 'int') must be declared on one line.
		}

		new Local();
	}
}
// === end ===

// === case: sorting_suppressed_moved_comment_hoists ===
@SuppressWarnings("FieldSorting")
class InputFieldConsolidationViolationSortingSuppressedMovedCommentHoists {
	int beta;
	int alpha; // px // violation: Fields 'alpha' and 'beta' (type 'int') must be declared on one line.
}
// === end ===

// === case: sorting_suppressed_multi_declarator_previous ===
@SuppressWarnings("FieldSorting")
class InputFieldConsolidationViolationSortingSuppressedMultiDeclaratorPrevious {
	int beta, zeta;
	int alpha; // violation: Fields 'alpha' and 'zeta' (type 'int') must be declared on one line.
}
// === end ===

// === case: sorting_suppressed_nested_only_outer_sorted ===
class InputFieldConsolidationViolationSortingSuppressedNestedOnlyOuterSorted {
	int beta;
	String label;
	int alpha; // violation: Fields 'alpha' and 'beta' (type 'int') must be declared on one line.

	@SuppressWarnings("FieldSorting")
	class Inner {
		int beta;
		int alpha; // violation: Fields 'alpha' and 'beta' (type 'int') must be declared on one line.
	}
}
// === end ===

// === case: sorting_suppressed_qualified_annotation ===
@java.lang.SuppressWarnings("FieldSorting")
class InputFieldConsolidationViolationSortingSuppressedQualifiedAnnotation {
	int beta;
	int alpha; // violation: Fields 'alpha' and 'beta' (type 'int') must be declared on one line.
}
// === end ===

// === case: sorting_suppressed_record_static_fields ===
@SuppressWarnings("FieldSorting")
record InputFieldConsolidationViolationSortingSuppressedRecordStaticFields(int x) {
	static int beta;
	static int alpha; // violation: Fields 'alpha' and 'beta' (type 'int') must be declared on one line.
}
// === end ===

// === case: sorting_suppressed_three_adjacent_chain ===
@SuppressWarnings("FieldSorting")
class InputFieldConsolidationViolationSortingSuppressedThreeAdjacentChain {
	int c;
	int a; // violation: Fields 'a' and 'c' (type 'int') must be declared on one line.
	int b; // violation: Fields 'b' and 'a' (type 'int') must be declared on one line.
}
// === end ===

// === case: sorting_suppressed_wrap_source_order ===
@SuppressWarnings("FieldSorting")
class InputFieldConsolidationViolationSortingSuppressedWrapSourceOrder {
	int zetaZetaZetaZetaZetaZetaZetaZetaZetaZetaZetaZetaZetaZetaZetaZeta;
	int alphaAlphaAlphaAlphaAlphaAlphaAlphaAlphaAlphaAlphaAlphaAlpha; // violation: Fields 'alphaAlphaAlphaAlphaAlphaAlphaAlphaAlphaAlphaAlphaAlphaAlpha' and 'zetaZetaZetaZetaZetaZetaZetaZetaZetaZetaZetaZetaZetaZetaZetaZeta' (type 'int') must be declared on one line.
}
// === end ===