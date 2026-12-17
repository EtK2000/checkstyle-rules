// === case: array_type_c_style_prev_qualified_type_annotation_merges ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
@Target(ElementType.TYPE_USE)
@interface ViolationTypeAnn {}

class InputFieldConsolidationViolationArrayTypeCStylePrevQualifiedTypeAnnotation {
	@ViolationTypeAnn
	String[] alpha, beta;
}
// === end ===

// === case: array_type_c_style_prev_with_modifier_annotation_type_dims_merges ===
class InputFieldConsolidationViolationArrayTypeCStylePrevWithModifierAnnotationTypeDims {
	@Deprecated
	int[][] alpha, beta;
}
// === end ===

// === case: collapse_anonymous_class_one_line_body ===
class InputFieldConsolidationViolationCollapseAnonymousClassOneLineBody {
	Object alpha = new Object() {}, beta = new Object() {
		int c;
	};
}
// === end ===

// === case: comma_merge_through_explicit_value_array ===
@interface ArrayParam {
	int[] value();
}

class InputFieldConsolidationViolationExplicitValueArray {
	@ArrayParam({1, 2})
	int alpha, beta;
}
// === end ===

// === case: constant_between_blank_lines_merges_past ===
class InputFieldConsolidationViolationConstantBetweenBlankLinesMergesPast {
	static final int LIMIT = 5;

	static int alpha, gamma;
}
// === end ===

// === case: constant_between_blank_static_finals_merges_past ===
class InputFieldConsolidationViolationConstantBetweenBlankStaticFinalsMergesPast {
	static final int LIMIT = 5;

	static final int ALPHA, GAMMA;

	static {
		ALPHA = 1;
		GAMMA = 2;
	}
}
// === end ===

// === case: constant_between_statics_merges_past ===
class InputFieldConsolidationViolationConstantBetweenStaticsMergesPast {
	static final int LIMIT = 5;

	static int alpha, gamma;
}
// === end ===

// === case: constant_interleaved_with_run_stays_apart ===
class InputFieldConsolidationViolationConstantInterleavedWithRunStaysApart {
	static final int A = 1;
	static final int B = 2;

	static int alpha, beta;
}
// === end ===

// === case: constant_split_between_statics_merges_past ===
class InputFieldConsolidationViolationConstantSplitBetweenStaticsMergesPast {
	static final int LIMIT =
			5;

	static int alpha, gamma;
}
// === end ===

// === case: constant_with_trailing_directive_between_merges_past ===
class InputFieldConsolidationViolationConstantWithTrailingDirectiveBetweenMergesPast {
	static final int LIMIT = 5; // NOSONAR

	static int alpha, gamma;
}
// === end ===

// === case: continuation_with_multi_line_javadoc_skips ===
// skip-reason: cannot consolidate: a comment that spans several lines and has to move above the merged declaration, but is a doc comment, trails the first declaration or ends on a line that stays
class InputFieldConsolidationViolationContinuationWithMultiLineJavadocSkips {
	int alpha,
			/**
			 * Javadoc for beta
			 */
			beta, prevName;
}
// === end ===

// === case: enum_trailing_comma_before_fields ===
enum InputFieldConsolidationViolationEnumTrailingComma {
	A,
	B;

	int alpha, beta;
}
// === end ===