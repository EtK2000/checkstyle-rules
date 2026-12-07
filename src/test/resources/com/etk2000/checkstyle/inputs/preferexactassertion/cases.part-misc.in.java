package com.etk2000.checkstyle.inputs.preferexactassertion;

// === case: annotated_instanceof_type_skipped ===
// skip-reason: cannot rewrite the assertion: the instanceof type is annotated
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class AnnotatedInstanceofTypeSkippedSlice {
	@Target(ElementType.TYPE_USE)
	@interface Tagged {
	}

	void m(Object o) {
		assertTrue(o instanceof @Tagged String); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: block_comment_in_args_fixed ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class BlockCommentInArgsFixedSlice {
	void m(Object o) {
		assertTrue(/* note */ o instanceof String); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: block_comment_unbalanced_bracket_before_instanceof_fixed ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class BlockCommentUnbalancedBracketBeforeInstanceofFixedSlice {
	void m(Object o) {
		assertTrue(o /* [ */ instanceof String); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: block_comment_with_comma_in_args_fixed ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class BlockCommentWithCommaInArgsFixedSlice {
	void m(Object o) {
		assertTrue(/* a, b */ o instanceof String); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: char_with_slash_in_args_fixed ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class CharWithSlashInArgsFixedSlice {
	void m(Object o) {
		assertTrue(o instanceof String, String.valueOf('/')); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: comparison_with_negated_message_skipped ===
// skip-reason: cannot rewrite the assertion: a comparison needs the operand types to rewrite
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class ComparisonWithNegatedMessageSkippedSlice {
	void m(int count, boolean quiet) {
		// the regression case: the old text fixer took the first argument whose stripped text started
		// with `!`, which here is the MESSAGE, and flipped assertTrue to assertFalse around it
		assertTrue(count > 0, !quiet ? "count was " + count : ""); // violation: Use 'assertEquals' against an exact expected value instead of 'assertTrue' with '>'.
	}
}
// === end ===

// === case: complex_lhs_preserved ===
// imports: java.io.IOException
// imports: static org.junit.jupiter.api.Assertions.*
class ComplexLhsPreservedSlice {
	void m(Throwable ex) {
		assertTrue(ex.getCause() instanceof IOException); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: directive_comment_between_bangs_skipped ===
// skip-reason: cannot fix: a comment the fix moves is a tool directive or holds an escaped line break, which merging it into one line comment would change
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class DirectiveCommentBetweenBangsSkippedSlice {
	void m(boolean flag) {
		assertTrue(! /* NOSONAR */ !flag); // violation: Remove the redundant negations from the 'assertTrue' argument.
	}
}
// === end ===

// === case: directive_comment_trailing_multi_line_call_folded_skipped ===
// skip-reason: cannot fix: a comment the fix moves is a tool directive or holds an escaped line break, which merging it into one line comment would change
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class DirectiveCommentTrailingMultiLineCallFoldedSkippedSlice {
	void m(Object o) {
		assertTrue( // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
				o instanceof String
		); // NOSONAR
	}
}
// === end ===

// === case: directive_comment_trailing_negation_kept ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class DirectiveCommentTrailingNegationKeptSlice {
	void m(boolean flag) {
		assertTrue(!flag); // NOSONAR // violation: Use 'assertFalse' instead of 'assertTrue' with a negated argument.
	}
}
// === end ===

// === case: directive_comment_trailing_range_directive_text_block_message_kept ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class DirectiveCommentTrailingRangeDirectiveTextBlockMessageKeptSlice {
	void m(Object o) {
		assertTrue(o instanceof String, """
			should be a string"""); // CHECKSTYLE:OFF // violation@opener: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: directive_comment_trailing_text_block_message_kept ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class DirectiveCommentTrailingTextBlockMessageKeptSlice {
	void m(Object o) {
		assertTrue(o instanceof String, """
			should be a string"""); // NOSONAR // violation@opener: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: directive_comment_with_another_trailing_negation_skipped ===
// skip-reason: cannot fix: a comment the fix moves is a tool directive or holds an escaped line break, which merging it into one line comment would change
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class DirectiveCommentWithAnotherTrailingNegationSkippedSlice {
	void m(boolean flag) {
		assertTrue(!flag); /* why */ // NOSONAR // violation: Use 'assertFalse' instead of 'assertTrue' with a negated argument.
	}
}
// === end ===

// === case: dollar_in_import_fqn_parsed ===
// imports: com.foo.Outer$Inner
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class DollarInImportFqnParsedSlice {
	void m(Object o) {
		assertTrue(o instanceof String); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: effectively_false_instanceof_not_reported ===
// imports: org.junit.jupiter.api.Assertions
// imports: static org.junit.jupiter.api.Assertions.assertFalse
class EffectivelyFalseInstanceofNotReportedSlice {
	void m(Object o) {
		assertFalse(o instanceof Integer);
		assertFalse((o instanceof Integer));
		assertFalse(o instanceof String s);
		Assertions.assertFalse(o instanceof Integer);
	}
}
// === end ===

// === case: effectively_false_negated_instanceof_falls_to_the_negation_rule ===
// imports: static org.junit.jupiter.api.Assertions.assertFalse
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class EffectivelyFalseNegatedInstanceofFallsToTheNegationRuleSlice {
	void m(Object o, boolean flag) {
		assertTrue(flag);
		assertTrue(!(o instanceof String)); // violation: Use 'assertFalse' instead of 'assertTrue' with a negated argument.
		assertTrue(!!!(o instanceof String)); // violation: Use 'assertFalse' instead of 'assertTrue' with a negated argument.
		assertTrue((!(o instanceof String))); // violation: Use 'assertFalse' instead of 'assertTrue' with a negated argument.
		assertTrue(!(o instanceof String s)); // violation: Use 'assertFalse' instead of 'assertTrue' with a negated argument.
		assertFalse(!!(o instanceof Integer)); // violation: Remove the redundant negations from the 'assertFalse' argument.
	}
}
// === end ===

// === case: explicit_type_arg_in_args_fixed ===
// imports: java.util.Map
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class ExplicitTypeArgInArgsFixedSlice {
	void m() {
		assertTrue(Map.<String, Integer>of() instanceof Map); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: field_named_assert_true_does_not_bind ===
// imports: static org.junit.jupiter.api.Assertions.*
class FieldNamedAssertTrueDoesNotBindSlice {
	boolean assertTrue;

	void m(Object o) {
		assertTrue(o instanceof String); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: find_method_call_open_skips_custom_then_matches_real ===
// imports: static org.junit.jupiter.api.Assertions.*
class FindMethodCallOpenSkipsCustomThenMatchesRealSlice {
	void customAssertTrue(Object x) {
	}

	void m(Object o, Object x) {
		customAssertTrue(x); assertTrue(o instanceof String); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: fully_qualified_type_preserved ===
// imports: static org.junit.jupiter.api.Assertions.*
class FullyQualifiedTypePreservedSlice {
	void m(Throwable ex) {
		assertTrue(ex.getCause() instanceof java.io.IOException); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: generic_type_skipped ===
// skip-reason: cannot rewrite the assertion: the instanceof type is generic
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class GenericTypeSkippedSlice {
	void m(Object o) {
		assertTrue(o instanceof java.util.List<?>); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: helper_does_not_bind_qualified_call ===
// imports: org.junit.jupiter.api.Assertions
class HelperDoesNotBindQualifiedCallSlice {
	void assertTrue(boolean condition) {
	}

	void m(Object o) {
		Assertions.assertTrue(o instanceof String); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: helper_in_sibling_class_does_not_bind ===
// imports: static org.junit.jupiter.api.Assertions.*
class HelperInSiblingClassDoesNotBindSlice {
	static class Helper {
		void assertTrue(boolean condition) {
		}
	}

	void m(Object o) {
		assertTrue(o instanceof String); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: helper_of_other_name_does_not_bind ===
// imports: static org.junit.jupiter.api.Assertions.*
class HelperOfOtherNameDoesNotBindSlice {
	void assertFalse(boolean condition) {
	}

	void m(Object o) {
		assertTrue(o instanceof String); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: import_line_commented_out_junit4_import_ignored ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class ImportLineCommentedOutJunit4ImportIgnoredSlice {
	// import static org.junit.Assert.assertFalse;
	void m(boolean flag) {
		assertTrue(!flag); // violation: Use 'assertFalse' instead of 'assertTrue' with a negated argument.
	}
}
// === end ===

// === case: import_line_inside_block_comment_ignored ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
/* temporarily disabled:
import static org.junit.Assert.assertFalse;
*/
class ImportLineInsideBlockCommentIgnoredSlice {
	void m(boolean flag) {
		assertTrue(!flag); // violation: Use 'assertFalse' instead of 'assertTrue' with a negated argument.
	}
}
// === end ===

// === case: import_line_inside_block_comment_not_used_for_class_inference ===
/* replaced:
import static com.example.Assertions.assertTrue;
*/
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class ImportLineInsideBlockCommentNotUsedForClassInferenceSlice {
	void m(Object o) {
		assertTrue(o instanceof String); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: import_line_inside_text_block_ignored ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class ImportLineInsideTextBlockIgnoredSlice {
	void m(boolean flag) {
		assertTrue(!flag, """
			import static org.junit.Assert.assertFalse;
			"""); // violation@opener: Use 'assertFalse' instead of 'assertTrue' with a negated argument.
	}
}
// === end ===

// === case: import_member_not_a_known_assertion_skips ===
// skip-reason: cannot rewrite the assertion: no static import says which class the replacement comes from
// imports: com.etk2000.checkstyle.testhelpers.ClasspathAssertionHelpers
// imports: static org.junit.jupiter.api.Assertions.assertThrowsExactly
class ImportMemberNotAKnownAssertionSkipsSlice extends ClasspathAssertionHelpers {
	void m(Object o) {
		assertTrue(o instanceof String); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: import_member_not_a_known_assertion_skips_negation ===
// skip-reason: cannot rewrite the assertion: no static import says which class the replacement comes from
// imports: com.etk2000.checkstyle.testhelpers.ClasspathAssertionHelpers
// imports: static org.junit.jupiter.api.Assertions.assertThrowsExactly
class ImportMemberNotAKnownAssertionSkipsNegationSlice extends ClasspathAssertionHelpers {
	void m(boolean flag) {
		assertTrue(!flag); // violation: Use 'assertFalse' instead of 'assertTrue' with a negated argument.
	}
}
// === end ===

// === case: instanceof_comment_abutting_keyword_fixed ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class InstanceofCommentAbuttingKeywordFixedSlice {
	void m(Object o) {
		assertTrue(o/* c */instanceof String); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: instanceof_comment_abutting_type_fixed ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class InstanceofCommentAbuttingTypeFixedSlice {
	void m(Object o) {
		assertTrue(o instanceof/* c */String); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: instanceof_comment_abutting_type_no_spaces_fixed ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class InstanceofCommentAbuttingTypeNoSpacesFixedSlice {
	void m(Object o) {
		assertTrue(o instanceof/*c*/String); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: instanceof_inside_parens_in_other_arg_ignored ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathAssertionHelpers
// imports: static org.junit.jupiter.api.Assertions.*
class InstanceofInsideParensInOtherArgIgnoredSlice extends ClasspathAssertionHelpers {
	static class Y {
	}

	void m(Object x) {
		assertTrue("got: " + (x instanceof Y), x instanceof Y); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: instanceof_text_block_abutting_keyword_fixed ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class InstanceofTextBlockAbuttingKeywordFixedSlice {
	void m() {
		assertTrue("""
			some text"""instanceof String); // violation@opener: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: junit4_and_5_mixed_imports_rewrite_qualified ===
// imports: org.junit.jupiter.api.Assertions
// imports: static org.junit.Assert.assertTrue
class Junit4And5MixedImportsRewriteQualifiedSlice {
	void m(Object o) {
		Assertions.assertTrue(o instanceof String); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: junit4_message_first_shape ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathAssertionHelpers
// imports: static org.junit.jupiter.api.Assertions.*
class Junit4MessageFirstShapeSlice extends ClasspathAssertionHelpers {
	void m(Object o) {
		assertTrue("should be a string", o instanceof String); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: junit4_non_static_and_junit5_static_mixed_rewrites_unqualified ===
// imports: org.junit.Assert
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class Junit4NonStaticAndJunit5StaticMixedRewritesUnqualifiedSlice {
	void m(Object o) {
		assertTrue(o instanceof String); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: junit4_package_wildcard_with_junit5_rewrites_unqualified ===
// imports: org.junit.*
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class Junit4PackageWildcardWithJunit5RewritesUnqualifiedSlice {
	void m(Object o) {
		assertTrue(o instanceof String); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: junit5_message_last_shape ===
// imports: static org.junit.jupiter.api.Assertions.*
class Junit5MessageLastShapeSlice {
	void m(Object o) {
		assertTrue(o instanceof String, "should be a string"); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: junit5_wildcard_followed_by_static_assert_import_skips_add ===
// imports: static org.junit.jupiter.api.Assertions.*
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class Junit5WildcardFollowedByStaticAssertImportSkipsAddSlice {
	void m(Object o) {
		assertTrue(o instanceof String); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: lambda_body_assertion_fixed ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class LambdaBodyAssertionFixedSlice {
	void m(Object o) {
		runLater(() -> assertTrue(o instanceof String)); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}

	private void runLater(Runnable task) {
	}
}
// === end ===

// === case: lhs_with_char_comma_preserved ===
// imports: static org.junit.jupiter.api.Assertions.*
class LhsWithCharCommaPreservedSlice {
	static class Foo {
	}

	void m() {
		assertTrue(processChar(',') instanceof Foo); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}

	Object processChar(char c) {
		return null;
	}
}
// === end ===

// === case: lhs_with_nested_call_preserved ===
// imports: static org.junit.jupiter.api.Assertions.*
class LhsWithNestedCallPreservedSlice {
	static class Foo {
	}

	void m(Object a, Object b, Object c) {
		assertTrue(transform(a, b, c) instanceof Foo); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}

	Object transform(Object a, Object b, Object c) {
		return null;
	}
}
// === end ===

// === case: message_with_comma_preserved ===
// imports: static org.junit.jupiter.api.Assertions.*
class MessageWithCommaPreservedSlice {
	void m(Object o) {
		assertTrue(o instanceof String, "foo, bar"); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: multi_target_position_skipped ===
// skip-reason: cannot rewrite the assertion: more than one assertion violation at this position
// imports: com.etk2000.checkstyle.testhelpers.ClasspathAssertMemberType
class MultiTargetPositionSkippedSlice extends ClasspathAssertMemberType {
	void m(boolean flag, int a, int b) {
		Assert.assertTrue(!flag, a == b); // violation: Use 'assertEquals' instead of 'assertTrue' with '=='. // violation: Use 'assertFalse' instead of 'assertTrue' with a negated argument.
	}
}
// === end ===

// === case: nan_comparison_skipped ===
// skip-reason: cannot rewrite the assertion: a comparison needs the operand types to rewrite
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class NanComparisonSkippedSlice {
	void m(double x) {
		// a tripwire: assertEquals(Double.NaN, x) PASSES where this assertion fails, so rewriting
		// a comparison without the operand types inverts the test
		assertTrue(Double.NaN == x); // violation: Use 'assertEquals' instead of 'assertTrue' with '=='.
	}
}
// === end ===

// === case: negated_operand_comparison_skipped ===
// skip-reason: cannot rewrite the assertion: a comparison needs the operand types to rewrite
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class NegatedOperandComparisonSkippedSlice {
	void m(boolean a, boolean b) {
		// reads like a negation but parses as `(!a) == b`, so the comparison rule owns it
		assertTrue(!a == b); // violation: Use 'assertEquals' instead of 'assertTrue' with '=='.
	}
}
// === end ===

// === case: negative_zero_comparison_skipped ===
// skip-reason: cannot rewrite the assertion: a comparison needs the operand types to rewrite
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class NegativeZeroComparisonSkippedSlice {
	void m() {
		// the mirror tripwire: assertEquals(0.0, -0.0) FAILS where this assertion passes
		assertTrue(0.0 == -0.0); // violation: Use 'assertEquals' instead of 'assertTrue' with '=='.
	}
}
// === end ===

// === case: nested_type_name_preserved ===
// imports: static org.junit.jupiter.api.Assertions.*
class NestedTypeNamePreservedSlice {
	void m(Object o) {
		assertTrue(o instanceof java.util.Map.Entry); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: no_static_import_leaves_imports_empty ===
// imports: org.junit.jupiter.api.Assertions
class NoStaticImportLeavesImportsEmptySlice {
	void m(Object o) {
		Assertions.assertTrue(o instanceof String); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: non_assert_static_import_leaves_imports_empty ===
// imports: org.junit.jupiter.api.Assertions
// imports: static java.util.Objects.requireNonNull
class NonAssertStaticImportLeavesImportsEmptySlice {
	void m(Object o) {
		Assertions.assertTrue(o instanceof String); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: parenthesized_comparison_fires ===
// skip-reason: cannot rewrite the assertion: a comparison needs the operand types to rewrite
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class ParenthesizedComparisonFiresSlice {
	void m() {
		assertTrue((1 > 0)); // violation: Use 'assertEquals' against an exact expected value instead of 'assertTrue' with '>'.
	}
}
// === end ===

// === case: parenthesized_instance_of_arg_double_paren_fixed ===
// imports: static org.junit.jupiter.api.Assertions.*
class ParenthesizedInstanceOfArgDoubleParenFixedSlice {
	void m(Object o) {
		assertTrue(((o instanceof String))); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: parenthesized_instance_of_arg_fixed ===
// imports: static org.junit.jupiter.api.Assertions.*
class ParenthesizedInstanceOfArgFixedSlice {
	void m(Object o) {
		assertTrue((o instanceof String)); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: parenthesized_instance_of_arg_with_junit4_message_first ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathAssertionHelpers
// imports: static org.junit.jupiter.api.Assertions.*
class ParenthesizedInstanceOfArgWithJunit4MessageFirstSlice extends ClasspathAssertionHelpers {
	void m(Object o) {
		assertTrue("msg", (o instanceof String)); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: parenthesized_instance_of_arg_with_junit5_message_last ===
// imports: static org.junit.jupiter.api.Assertions.*
class ParenthesizedInstanceOfArgWithJunit5MessageLastSlice {
	void m(Object o) {
		assertTrue((o instanceof String), "msg"); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: parenthesized_instance_of_fires ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class ParenthesizedInstanceOfFiresSlice {
	void m(Object o) {
		assertTrue((o instanceof String)); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: qualified_assert_false_call ===
// skip-reason: cannot rewrite the assertion: a comparison needs the operand types to rewrite
class QualifiedAssertFalseCallSlice {
	void m() {
		org.junit.Assert.assertFalse(1 > 0); // violation: Use 'assertEquals' against an exact expected value instead of 'assertFalse' with '>'.
	}
}
// === end ===

// === case: qualified_assert_negated_instance_of_falls_back_to_negation ===
class QualifiedAssertNegatedInstanceOfFallsBackToNegationSlice {
	void m(Object o) {
		org.junit.Assert.assertTrue(!(o instanceof String)); // violation: Use 'assertFalse' instead of 'assertTrue' with a negated argument.
	}
}
// === end ===

// === case: qualified_assert_true_call ===
// skip-reason: cannot rewrite the assertion: a comparison needs the operand types to rewrite
class QualifiedAssertTrueCallSlice {
	void m() {
		org.junit.Assert.assertTrue(1 > 0); // violation: Use 'assertEquals' against an exact expected value instead of 'assertTrue' with '>'.
	}
}
// === end ===

// === case: qualified_assert_with_space_between_dot_and_method ===
class QualifiedAssertWithSpaceBetweenDotAndMethodSlice {
	void m(Object o) {
		org.junit.Assert. assertTrue(!(o instanceof String)); // violation: Use 'assertFalse' instead of 'assertTrue' with a negated argument.
	}
}
// === end ===

// === case: qualified_junit5_assert_false ===
// skip-reason: cannot rewrite the assertion: a comparison needs the operand types to rewrite
class QualifiedJunit5AssertFalseSlice {
	void m() {
		org.junit.jupiter.api.Assertions.assertFalse(1 > 0); // violation: Use 'assertEquals' against an exact expected value instead of 'assertFalse' with '>'.
	}
}
// === end ===

// === case: qualified_junit5_assert_false_ne ===
// skip-reason: cannot rewrite the assertion: a comparison needs the operand types to rewrite
class QualifiedJunit5AssertFalseNeSlice {
	void m() {
		org.junit.jupiter.api.Assertions.assertFalse(1 != 2); // violation: Use 'assertEquals' instead of 'assertFalse' with '!='.
	}
}
// === end ===

// === case: qualified_junit5_assert_false_negated_instance_of ===
class QualifiedJunit5AssertFalseNegatedInstanceOfSlice {
	void m(Object o) {
		org.junit.jupiter.api.Assertions.assertFalse(!(o instanceof String)); // violation: Use 'assertInstanceOf' instead of 'assertFalse' with 'instanceof'.
	}
}
// === end ===

// === case: qualified_junit5_assert_true ===
// skip-reason: cannot rewrite the assertion: a comparison needs the operand types to rewrite
class QualifiedJunit5AssertTrueSlice {
	void m() {
		org.junit.jupiter.api.Assertions.assertTrue(1 > 0); // violation: Use 'assertEquals' against an exact expected value instead of 'assertTrue' with '>'.
	}
}
// === end ===

// === case: qualified_junit5_assert_true_eq ===
// skip-reason: cannot rewrite the assertion: a comparison needs the operand types to rewrite
class QualifiedJunit5AssertTrueEqSlice {
	void m() {
		org.junit.jupiter.api.Assertions.assertTrue(1 == 1); // violation: Use 'assertEquals' instead of 'assertTrue' with '=='.
	}
}
// === end ===

// === case: qualified_junit5_assert_true_instance_of ===
class QualifiedJunit5AssertTrueInstanceOfSlice {
	void m(Object o) {
		org.junit.jupiter.api.Assertions.assertTrue(o instanceof String); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: qualified_junit5_call_preserves_prefix ===
// imports: org.junit.jupiter.api.Assertions
// imports: static org.junit.jupiter.api.Assertions.*
class QualifiedJunit5CallPreservesPrefixSlice {
	void m(Object o) {
		Assertions.assertTrue(o instanceof String); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: record_pattern_skipped ===
// skip-reason: cannot rewrite the assertion: record pattern with bindings
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class RecordPatternSkippedSlice {
	record Point(int x, int y) {}

	void m(Object o) {
		assertTrue(o instanceof Point(int x, int y)); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: replacement_helper_does_not_bind_qualified_call ===
// imports: org.junit.jupiter.api.Assertions
class ReplacementHelperDoesNotBindQualifiedCallSlice {
	void assertInstanceOf(Class<?> type, Object actual) {
	}

	void m(Object o) {
		Assertions.assertTrue(o instanceof String); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: replacement_helper_in_sibling_class_does_not_bind ===
// imports: static org.junit.jupiter.api.Assertions.*
class ReplacementHelperInSiblingClassDoesNotBindSlice {
	static class Helper {
		void assertInstanceOf(Class<?> type, Object actual) {
		}
	}

	void m(Object o) {
		assertTrue(o instanceof String); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: replacement_helper_of_other_name_does_not_bind ===
// imports: static org.junit.jupiter.api.Assertions.*
class ReplacementHelperOfOtherNameDoesNotBindSlice {
	void assertFalse(boolean condition) {
	}

	void m(boolean flag) {
		assertTrue(!!flag); // violation: Remove the redundant negations from the 'assertTrue' argument.
	}
}
// === end ===

// === case: same_line_earlier_ident_with_matching_name_ignored ===
// imports: org.junit.jupiter.api.Assertions
// imports: static org.junit.jupiter.api.Assertions.*
class SameLineEarlierIdentWithMatchingNameIgnoredSlice {
	void m(Object o, String assertTrue) {
		final var msg = assertTrue + " x"; Assertions.assertTrue(o instanceof String); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: split_leading_stmt_before_dot_space_qualifier ===
class SplitLeadingStmtBeforeDotSpaceQualifierSlice {
	void m(Object o) {
		System.out.println(o); org.junit.Assert. assertTrue(!(o instanceof String)); // violation: Use 'assertFalse' instead of 'assertTrue' with a negated argument.
	}
}
// === end ===

// === case: split_leading_stmt_before_multi_segment_qualifier ===
class SplitLeadingStmtBeforeMultiSegmentQualifierSlice {
	void m(Object o) {
		System.out.println(o); org.junit.jupiter.api.Assertions.assertTrue(o instanceof String); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: string_literal_containing_assert_true_ignored ===
// imports: static org.junit.jupiter.api.Assertions.*
class StringLiteralContainingAssertTrueIgnoredSlice {
	void m(Object o) {
		final var s = "call assertTrue(here)"; assertTrue(o instanceof String); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: string_with_dot_lt_in_args_fixed ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class StringWithDotLtInArgsFixedSlice {
	void m(Object o) {
		assertTrue(o instanceof String, "x.<y>z"); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: string_with_slash_slash_in_args_fixed ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class StringWithSlashSlashInArgsFixedSlice {
	void m(Object o) {
		assertTrue(o instanceof String, "url://x"); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: structural_line_comment_in_args_fixed ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class StructuralLineCommentInArgsFixedSlice {
	void m(boolean flag) {
		assertTrue(!flag // dangerous // violation: Use 'assertFalse' instead of 'assertTrue' with a negated argument.
		);
	}
}
// === end ===

// === case: text_block_comma_in_message_not_split ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class TextBlockCommaInMessageNotSplitSlice {
	void m(Object o) {
		assertTrue(o instanceof String, """
			a, b"""); // violation@opener: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: text_block_instanceof_in_message_ignored ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathAssertionHelpers
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class TextBlockInstanceofInMessageIgnoredSlice extends ClasspathAssertionHelpers {
	void m(Object o) {
		assertTrue("""
			x instanceof Y""", o instanceof String); // violation@opener: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: text_block_message_multi_line_fixed ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class TextBlockMessageMultiLineFixedSlice {
	void m(Object o) {
		assertTrue(o instanceof String, """
			should be a string"""); // violation@opener: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: three_args_skipped ===
// skip-reason: cannot rewrite the assertion: it has more arguments than a condition and a message
// imports: com.etk2000.checkstyle.testhelpers.ClasspathAssertionHelpers
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class ThreeArgsSkippedSlice extends ClasspathAssertionHelpers {
	void m(Object o) {
		assertTrue(o instanceof String, "msg", "extra"); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: trailing_stmt_after_assert_split ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class TrailingStmtAfterAssertSplitSlice {
	void m(Object o) {
		assertTrue(o instanceof String); System.out.println(o); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: trailing_text_block_after_assert_keeps_comment ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class TrailingTextBlockAfterAssertKeepsCommentSlice {
	void m(boolean flag) {
		// the trailing statement moves to its own line, so nothing follows the relocated comment and
		// appending it is safe even though the suffix opens a text block
		assertTrue(/* why */ !flag); log("""
				text
				"""); // violation@opener: Use 'assertFalse' instead of 'assertTrue' with a negated argument.
	}

	private void log(String message) {
	}
}
// === end ===

// === case: two_arg_junit5_assert_false ===
// skip-reason: cannot rewrite the assertion: a comparison needs the operand types to rewrite
// imports: static org.junit.jupiter.api.Assertions.assertFalse
class TwoArgJunit5AssertFalseSlice {
	void m() {
		assertFalse(1 >= 0, "should be negative"); // violation: Use 'assertEquals' against an exact expected value instead of 'assertFalse' with '>='.
	}
}
// === end ===

// === case: two_arg_junit5_assert_true ===
// skip-reason: cannot rewrite the assertion: a comparison needs the operand types to rewrite
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class TwoArgJunit5AssertTrueSlice {
	void m() {
		assertTrue(1 > 0, "should be positive"); // violation: Use 'assertEquals' against an exact expected value instead of 'assertTrue' with '>'.
	}
}
// === end ===

// === case: two_arg_junit5_assert_true_instance_of ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class TwoArgJunit5AssertTrueInstanceOfSlice {
	void m(Object o) {
		assertTrue(o instanceof String, "should be a string"); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: unrelated_wildcard_does_not_block_junit5_scan ===
// imports: static java.util.Arrays.*
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class UnrelatedWildcardDoesNotBlockJunit5ScanSlice {
	void m(Object o) {
		assertTrue(o instanceof String); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: unrelated_wildcard_does_not_block_negation_scan ===
// imports: static java.util.Arrays.*
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class UnrelatedWildcardDoesNotBlockNegationScanSlice {
	void m(boolean flag) {
		assertTrue(!flag); // violation: Use 'assertFalse' instead of 'assertTrue' with a negated argument.
	}
}
// === end ===