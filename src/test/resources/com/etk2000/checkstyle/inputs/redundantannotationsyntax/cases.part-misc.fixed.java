// === case: empty_parens_among_modifiers_embedded ===
class InputRedundantAnnotationSyntaxEmptyParensAmongModifiersEmbeddedSliceViolation {
	@B
	public static int field;
}
// === end ===

// === case: empty_parens_before_declaration ===
class InputRedundantAnnotationSyntaxEmptyParensBeforeDeclarationSliceViolation {
	@Override
	void f() {}
}
// === end ===

// === case: empty_parens_fold_already_over_limit ===
class InputRedundantAnnotationSyntaxEmptyParensFoldAlreadyOverLimitSliceViolation {
	/* a comment this long already takes the opening line past the limit before any fold aaaaaaaaaaaaaaaaaaaaaaaaaaaaaa */
	@B
	int field;
}
// === end ===

// === case: empty_parens_fold_at_limit ===
class InputRedundantAnnotationSyntaxEmptyParensFoldAtLimitSliceViolation {
	@B
	/* a comment this long is what makes the folded line cross the limit aaaaaaaaaaaaaaaaaaaaaaaaaaaaaa */ int field;
}
// === end ===

// === case: empty_parens_fold_one_over_limit ===
class InputRedundantAnnotationSyntaxEmptyParensFoldOneOverLimitSliceViolation {
	@B
	/* a comment this long is what makes the folded line cross the limit aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa */ int field;
}
// === end ===

// === case: empty_parens_fold_over_limit ===
class InputRedundantAnnotationSyntaxEmptyParensFoldOverLimitSliceViolation {
	/* a comment this long is what makes the folded line cross the limit aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa */
	@B
	int field;
}
// === end ===

// === case: empty_parens_fold_over_limit_only_after_tab_expansion ===
class InputRedundantAnnotationSyntaxEmptyParensFoldOverLimitOnlyAfterTabExpansionSliceViolation {
	class Middle {
		class Inner {
			class Deepest {
				/* a comment this long is what makes the folded line cross the limit aaaaaaaaaaaaaaaaaaaaaaaa */
				@B
				int field;
			}
		}
	}
}
// === end ===

// === case: empty_parens_fold_over_limit_with_directive_comment ===
class InputRedundantAnnotationSyntaxEmptyParensFoldOverLimitWithDirectiveCommentSliceViolation {
	@B
	/* a comment this long is what makes the folded line cross the limit aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa */ int field; // NOSONAR
}
// === end ===

// === case: empty_parens_fold_wider_than_every_line ===
class InputRedundantAnnotationSyntaxEmptyParensFoldWiderThanEveryLineSliceViolation {
	@B
	/* this comment keeps each line under eighty columns until the fold */ int field;
}
// === end ===

// === case: empty_parens_on_enum_and_constant ===
@B
enum InputRedundantAnnotationSyntaxEmptyParensOnEnumAndConstantSliceViolation {
	@B
	ALPHA
}
// === end ===

// === case: empty_parens_on_lambda_param ===
// imports: java.util.function.IntUnaryOperator
class InputRedundantAnnotationSyntaxEmptyParensOnLambdaParamSliceViolation {
	IntUnaryOperator op = (@B var x) -> x;
}
// === end ===

// === case: empty_parens_on_try_resource ===
// imports: java.io.Closeable
// imports: java.io.IOException
class InputRedundantAnnotationSyntaxEmptyParensOnTryResourceSliceViolation {
	void m(Closeable open) throws IOException {
		try (@B var in = open) {
			in.hashCode();
		}
	}
}
// === end ===

// === case: empty_parens_tail_block_comment ===
class InputRedundantAnnotationSyntaxEmptyParensTailBlockCommentSliceViolation {
	@B
	/* c */int field;
}
// === end ===

// === case: empty_parens_type_use_nested_generic ===
// imports: java.util.List
// imports: java.util.Map
class InputRedundantAnnotationSyntaxEmptyParensTypeUseNestedGenericSliceViolation {
	Map<String, List<@B Integer>> field;
}
// === end ===

// === case: empty_parens_type_use_type_arg ===
// imports: java.util.List
class InputRedundantAnnotationSyntaxEmptyParensTypeUseTypeArgSliceViolation {
	List<@B String> field;
}
// === end ===

// === case: empty_parens_type_use_wildcard_bound ===
// imports: java.util.List
class InputRedundantAnnotationSyntaxEmptyParensTypeUseWildcardBoundSliceViolation {
	List<? extends @B Number> field;
}
// === end ===

// === case: explicit_value_char_literal_decoys ===
class InputRedundantAnnotationSyntaxExplicitValueCharLiteralDecoysSliceViolation {
	@C('"')
	int quote;
	@C('(')
	int open;
	@C('/')
	int slash;
	@C('\'')
	int tick;
}
// === end ===

// === case: explicit_value_numeric_edge_values ===
class InputRedundantAnnotationSyntaxExplicitValueNumericEdgeValuesSliceViolation {
	@C(-1)
	int unaryMinus;
	@C(Integer.MIN_VALUE)
	int smallestInt;
	@Dbl(-0.0)
	int negativeZero;
	@Dbl(Double.NaN)
	int notANumber;
}
// === end ===

// === case: explicit_value_numeric_literal_forms ===
class InputRedundantAnnotationSyntaxExplicitValueNumericLiteralFormsSliceViolation {
	@C(0b1010)
	int binary;
	@C(0xFF)
	int hex;
	@C(1_000)
	int grouped;
}
// === end ===

// === case: explicit_value_type_use_type_arg ===
// imports: java.util.List
class InputRedundantAnnotationSyntaxExplicitValueTypeUseTypeArgSliceViolation {
	List<@C(1) String> field;
}
// === end ===

// === case: multi_line_empty_parens_code_after_close ===
class InputRedundantAnnotationSyntaxMultiLineEmptyParensCodeAfterCloseSliceViolation {
	@B
	int field;
}
// === end ===