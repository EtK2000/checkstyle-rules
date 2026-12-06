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
		assertTrue(o instanceof @Tagged String);
	}
}
// === end ===

// === case: block_comment_in_args_fixed ===
// imports: static org.junit.jupiter.api.Assertions.assertInstanceOf
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class BlockCommentInArgsFixedSlice {
	void m(Object o) {
		assertInstanceOf(String.class, /* note */ o);
	}
}
// === end ===

// === case: block_comment_unbalanced_bracket_before_instanceof_fixed ===
// imports: static org.junit.jupiter.api.Assertions.assertInstanceOf
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class BlockCommentUnbalancedBracketBeforeInstanceofFixedSlice {
	void m(Object o) {
		assertInstanceOf(String.class, o /* [ */);
	}
}
// === end ===

// === case: block_comment_with_comma_in_args_fixed ===
// imports: static org.junit.jupiter.api.Assertions.assertInstanceOf
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class BlockCommentWithCommaInArgsFixedSlice {
	void m(Object o) {
		assertInstanceOf(String.class, /* a, b */ o);
	}
}
// === end ===

// === case: char_with_slash_in_args_fixed ===
// imports: static org.junit.jupiter.api.Assertions.assertInstanceOf
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class CharWithSlashInArgsFixedSlice {
	void m(Object o) {
		assertInstanceOf(String.class, o, String.valueOf('/'));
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
		assertTrue(count > 0, !quiet ? "count was " + count : "");
	}
}
// === end ===

// === case: complex_lhs_preserved ===
// imports: java.io.IOException
// imports: static org.junit.jupiter.api.Assertions.*
class ComplexLhsPreservedSlice {
	void m(Throwable ex) {
		assertInstanceOf(IOException.class, ex.getCause());
	}
}
// === end ===

// === case: directive_comment_between_bangs_skipped ===
// skip-reason: cannot fix: a comment the fix moves is a tool directive or holds an escaped line break, which merging it into one line comment would change
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class DirectiveCommentBetweenBangsSkippedSlice {
	void m(boolean flag) {
		assertTrue(! /* NOSONAR */ !flag);
	}
}
// === end ===

// === case: directive_comment_trailing_multi_line_call_folded_skipped ===
// skip-reason: cannot fix: a comment the fix moves is a tool directive or holds an escaped line break, which merging it into one line comment would change
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class DirectiveCommentTrailingMultiLineCallFoldedSkippedSlice {
	void m(Object o) {
		assertTrue(
				o instanceof String
		); // NOSONAR
	}
}
// === end ===

// === case: directive_comment_trailing_negation_kept ===
// imports: static org.junit.jupiter.api.Assertions.assertFalse
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class DirectiveCommentTrailingNegationKeptSlice {
	void m(boolean flag) {
		assertFalse(flag); // NOSONAR
	}
}
// === end ===

// === case: directive_comment_trailing_range_directive_text_block_message_kept ===
// imports: static org.junit.jupiter.api.Assertions.assertInstanceOf
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class DirectiveCommentTrailingRangeDirectiveTextBlockMessageKeptSlice {
	void m(Object o) {
		assertInstanceOf(String.class, o, """
			should be a string"""); // CHECKSTYLE:OFF
	}
}
// === end ===

// === case: directive_comment_trailing_text_block_message_kept ===
// imports: static org.junit.jupiter.api.Assertions.assertInstanceOf
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class DirectiveCommentTrailingTextBlockMessageKeptSlice {
	void m(Object o) {
		assertInstanceOf(String.class, o, """
			should be a string"""); // NOSONAR
	}
}
// === end ===

// === case: directive_comment_with_another_trailing_negation_skipped ===
// skip-reason: cannot fix: a comment the fix moves is a tool directive or holds an escaped line break, which merging it into one line comment would change
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class DirectiveCommentWithAnotherTrailingNegationSkippedSlice {
	void m(boolean flag) {
		assertTrue(!flag); /* why */ // NOSONAR
	}
}
// === end ===

// === case: dollar_in_import_fqn_parsed ===
// imports: com.foo.Outer$Inner
// imports: static org.junit.jupiter.api.Assertions.assertInstanceOf
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class DollarInImportFqnParsedSlice {
	void m(Object o) {
		assertInstanceOf(String.class, o);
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
		assertFalse(o instanceof String);
		assertFalse(o instanceof String);
		assertFalse(o instanceof String);
		assertFalse(o instanceof String s);
		assertFalse(o instanceof Integer);
	}
}
// === end ===

// === case: explicit_type_arg_in_args_fixed ===
// imports: java.util.Map
// imports: static org.junit.jupiter.api.Assertions.assertInstanceOf
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class ExplicitTypeArgInArgsFixedSlice {
	void m() {
		assertInstanceOf(Map.class, Map.<String, Integer>of());
	}
}
// === end ===

// === case: field_named_assert_true_does_not_bind ===
// imports: static org.junit.jupiter.api.Assertions.*
class FieldNamedAssertTrueDoesNotBindSlice {
	boolean assertTrue;

	void m(Object o) {
		assertInstanceOf(String.class, o);
	}
}
// === end ===

// === case: find_method_call_open_skips_custom_then_matches_real ===
// imports: static org.junit.jupiter.api.Assertions.*
class FindMethodCallOpenSkipsCustomThenMatchesRealSlice {
	void customAssertTrue(Object x) {
	}

	void m(Object o, Object x) {
		customAssertTrue(x);
		assertInstanceOf(String.class, o);
	}
}
// === end ===

// === case: fully_qualified_type_preserved ===
// imports: static org.junit.jupiter.api.Assertions.*
class FullyQualifiedTypePreservedSlice {
	void m(Throwable ex) {
		assertInstanceOf(java.io.IOException.class, ex.getCause());
	}
}
// === end ===

// === case: generic_type_skipped ===
// skip-reason: cannot rewrite the assertion: the instanceof type is generic
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class GenericTypeSkippedSlice {
	void m(Object o) {
		assertTrue(o instanceof java.util.List<?>);
	}
}
// === end ===

// === case: helper_does_not_bind_qualified_call ===
// imports: org.junit.jupiter.api.Assertions
class HelperDoesNotBindQualifiedCallSlice {
	void assertTrue(boolean condition) {
	}

	void m(Object o) {
		Assertions.assertInstanceOf(String.class, o);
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
		assertInstanceOf(String.class, o);
	}
}
// === end ===

// === case: helper_of_other_name_does_not_bind ===
// imports: static org.junit.jupiter.api.Assertions.*
class HelperOfOtherNameDoesNotBindSlice {
	void assertFalse(boolean condition) {
	}

	void m(Object o) {
		assertInstanceOf(String.class, o);
	}
}
// === end ===

// === case: import_line_commented_out_junit4_import_ignored ===
// imports: static org.junit.jupiter.api.Assertions.assertFalse
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class ImportLineCommentedOutJunit4ImportIgnoredSlice {
	// import static org.junit.Assert.assertFalse;
	void m(boolean flag) {
		assertFalse(flag);
	}
}
// === end ===

// === case: import_line_inside_block_comment_ignored ===
// imports: static org.junit.jupiter.api.Assertions.assertFalse
// imports: static org.junit.jupiter.api.Assertions.assertTrue
/* temporarily disabled:
import static org.junit.Assert.assertFalse;
*/
class ImportLineInsideBlockCommentIgnoredSlice {
	void m(boolean flag) {
		assertFalse(flag);
	}
}
// === end ===

// === case: import_line_inside_block_comment_not_used_for_class_inference ===
/* replaced:
import static com.example.Assertions.assertTrue;
*/
// imports: static org.junit.jupiter.api.Assertions.assertInstanceOf
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class ImportLineInsideBlockCommentNotUsedForClassInferenceSlice {
	void m(Object o) {
		assertInstanceOf(String.class, o);
	}
}
// === end ===

// === case: import_line_inside_text_block_ignored ===
// imports: static org.junit.jupiter.api.Assertions.assertFalse
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class ImportLineInsideTextBlockIgnoredSlice {
	void m(boolean flag) {
		assertFalse(flag, """
			import static org.junit.Assert.assertFalse;
			""");
	}
}
// === end ===

// === case: import_member_not_a_known_assertion_skips ===
// skip-reason: cannot rewrite the assertion: no static import says which class the replacement comes from
// imports: com.etk2000.checkstyle.testhelpers.ClasspathAssertionHelpers
// imports: static org.junit.jupiter.api.Assertions.assertThrowsExactly
class ImportMemberNotAKnownAssertionSkipsSlice extends ClasspathAssertionHelpers {
	void m(Object o) {
		assertTrue(o instanceof String);
	}
}
// === end ===

// === case: import_member_not_a_known_assertion_skips_negation ===
// skip-reason: cannot rewrite the assertion: no static import says which class the replacement comes from
// imports: com.etk2000.checkstyle.testhelpers.ClasspathAssertionHelpers
// imports: static org.junit.jupiter.api.Assertions.assertThrowsExactly
class ImportMemberNotAKnownAssertionSkipsNegationSlice extends ClasspathAssertionHelpers {
	void m(boolean flag) {
		assertTrue(!flag);
	}
}
// === end ===

// === case: instanceof_comment_abutting_keyword_fixed ===
// imports: static org.junit.jupiter.api.Assertions.assertInstanceOf
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class InstanceofCommentAbuttingKeywordFixedSlice {
	void m(Object o) {
		assertInstanceOf(String.class, o/* c */);
	}
}
// === end ===

// === case: instanceof_comment_abutting_type_fixed ===
// imports: static org.junit.jupiter.api.Assertions.assertInstanceOf
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class InstanceofCommentAbuttingTypeFixedSlice {
	void m(Object o) {
		assertInstanceOf(/* c */String.class, o);
	}
}
// === end ===

// === case: instanceof_comment_abutting_type_no_spaces_fixed ===
// imports: static org.junit.jupiter.api.Assertions.assertInstanceOf
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class InstanceofCommentAbuttingTypeNoSpacesFixedSlice {
	void m(Object o) {
		assertInstanceOf(/*c*/String.class, o);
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
		assertInstanceOf(Y.class, x, "got: " + (x instanceof Y));
	}
}
// === end ===

// === case: instanceof_text_block_abutting_keyword_fixed ===
// imports: static org.junit.jupiter.api.Assertions.assertInstanceOf
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class InstanceofTextBlockAbuttingKeywordFixedSlice {
	void m() {
		assertInstanceOf(String.class, """
			some text""");
	}
}
// === end ===

// === case: junit4_and_5_mixed_imports_rewrite_qualified ===
// imports: org.junit.jupiter.api.Assertions
// imports: static org.junit.Assert.assertTrue
class Junit4And5MixedImportsRewriteQualifiedSlice {
	void m(Object o) {
		Assertions.assertInstanceOf(String.class, o);
	}
}
// === end ===

// === case: junit4_message_first_shape ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathAssertionHelpers
// imports: static org.junit.jupiter.api.Assertions.*
class Junit4MessageFirstShapeSlice extends ClasspathAssertionHelpers {
	void m(Object o) {
		assertInstanceOf(String.class, o, "should be a string");
	}
}
// === end ===

// === case: junit4_non_static_and_junit5_static_mixed_rewrites_unqualified ===
// imports: org.junit.Assert
// imports: static org.junit.jupiter.api.Assertions.assertInstanceOf
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class Junit4NonStaticAndJunit5StaticMixedRewritesUnqualifiedSlice {
	void m(Object o) {
		assertInstanceOf(String.class, o);
	}
}
// === end ===

// === case: junit4_package_wildcard_with_junit5_rewrites_unqualified ===
// imports: org.junit.*
// imports: static org.junit.jupiter.api.Assertions.assertInstanceOf
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class Junit4PackageWildcardWithJunit5RewritesUnqualifiedSlice {
	void m(Object o) {
		assertInstanceOf(String.class, o);
	}
}
// === end ===

// === case: junit5_message_last_shape ===
// imports: static org.junit.jupiter.api.Assertions.*
class Junit5MessageLastShapeSlice {
	void m(Object o) {
		assertInstanceOf(String.class, o, "should be a string");
	}
}
// === end ===

// === case: junit5_wildcard_followed_by_static_assert_import_skips_add ===
// imports: static org.junit.jupiter.api.Assertions.*
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class Junit5WildcardFollowedByStaticAssertImportSkipsAddSlice {
	void m(Object o) {
		assertInstanceOf(String.class, o);
	}
}
// === end ===

// === case: lambda_body_assertion_fixed ===
// imports: static org.junit.jupiter.api.Assertions.assertInstanceOf
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class LambdaBodyAssertionFixedSlice {
	void m(Object o) {
		runLater(() -> assertInstanceOf(String.class, o));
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
		assertInstanceOf(Foo.class, processChar(','));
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
		assertInstanceOf(Foo.class, transform(a, b, c));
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
		assertInstanceOf(String.class, o, "foo, bar");
	}
}
// === end ===

// === case: multi_target_position_skipped ===
// skip-reason: cannot rewrite the assertion: more than one assertion violation at this position
// imports: com.etk2000.checkstyle.testhelpers.ClasspathAssertMemberType
class MultiTargetPositionSkippedSlice extends ClasspathAssertMemberType {
	void m(boolean flag, int a, int b) {
		Assert.assertTrue(!flag, a == b);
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
		assertTrue(Double.NaN == x);
	}
}
// === end ===

// === case: negated_operand_comparison_skipped ===
// skip-reason: cannot rewrite the assertion: a comparison needs the operand types to rewrite
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class NegatedOperandComparisonSkippedSlice {
	void m(boolean a, boolean b) {
		// reads like a negation but parses as `(!a) == b`, so the comparison rule owns it
		assertTrue(!a == b);
	}
}
// === end ===

// === case: negative_zero_comparison_skipped ===
// skip-reason: cannot rewrite the assertion: a comparison needs the operand types to rewrite
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class NegativeZeroComparisonSkippedSlice {
	void m() {
		// the mirror tripwire: assertEquals(0.0, -0.0) FAILS where this assertion passes
		assertTrue(0.0 == -0.0);
	}
}
// === end ===

// === case: nested_type_name_preserved ===
// imports: static org.junit.jupiter.api.Assertions.*
class NestedTypeNamePreservedSlice {
	void m(Object o) {
		assertInstanceOf(java.util.Map.Entry.class, o);
	}
}
// === end ===

// === case: no_static_import_leaves_imports_empty ===
// imports: org.junit.jupiter.api.Assertions
class NoStaticImportLeavesImportsEmptySlice {
	void m(Object o) {
		Assertions.assertInstanceOf(String.class, o);
	}
}
// === end ===

// === case: non_assert_static_import_leaves_imports_empty ===
// imports: org.junit.jupiter.api.Assertions
// imports: static java.util.Objects.requireNonNull
class NonAssertStaticImportLeavesImportsEmptySlice {
	void m(Object o) {
		Assertions.assertInstanceOf(String.class, o);
	}
}
// === end ===

// === case: parenthesized_comparison_fires ===
// skip-reason: cannot rewrite the assertion: a comparison needs the operand types to rewrite
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class ParenthesizedComparisonFiresSlice {
	void m() {
		assertTrue((1 > 0));
	}
}
// === end ===

// === case: parenthesized_instance_of_arg_double_paren_fixed ===
// imports: static org.junit.jupiter.api.Assertions.*
class ParenthesizedInstanceOfArgDoubleParenFixedSlice {
	void m(Object o) {
		assertInstanceOf(String.class, o);
	}
}
// === end ===

// === case: parenthesized_instance_of_arg_fixed ===
// imports: static org.junit.jupiter.api.Assertions.*
class ParenthesizedInstanceOfArgFixedSlice {
	void m(Object o) {
		assertInstanceOf(String.class, o);
	}
}
// === end ===

// === case: parenthesized_instance_of_arg_with_junit4_message_first ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathAssertionHelpers
// imports: static org.junit.jupiter.api.Assertions.*
class ParenthesizedInstanceOfArgWithJunit4MessageFirstSlice extends ClasspathAssertionHelpers {
	void m(Object o) {
		assertInstanceOf(String.class, o, "msg");
	}
}
// === end ===

// === case: parenthesized_instance_of_arg_with_junit5_message_last ===
// imports: static org.junit.jupiter.api.Assertions.*
class ParenthesizedInstanceOfArgWithJunit5MessageLastSlice {
	void m(Object o) {
		assertInstanceOf(String.class, o, "msg");
	}
}
// === end ===

// === case: parenthesized_instance_of_fires ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
// imports: static org.junit.jupiter.api.Assertions.assertInstanceOf
class ParenthesizedInstanceOfFiresSlice {
	void m(Object o) {
		assertInstanceOf(String.class, o);
	}
}
// === end ===

// === case: qualified_assert_false_call ===
// skip-reason: cannot rewrite the assertion: a comparison needs the operand types to rewrite
// imports: static org.junit.jupiter.api.Assertions.assertFalse
class QualifiedAssertFalseCallSlice {
	void m() {
		org.junit.Assert.assertFalse(1 > 0);
	}
}
// === end ===

// === case: qualified_assert_negated_instance_of_falls_back_to_negation ===
class QualifiedAssertNegatedInstanceOfFallsBackToNegationSlice {
	void m(Object o) {
		org.junit.Assert.assertFalse(o instanceof String);
	}
}
// === end ===

// === case: qualified_assert_true_call ===
// skip-reason: cannot rewrite the assertion: a comparison needs the operand types to rewrite
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class QualifiedAssertTrueCallSlice {
	void m() {
		org.junit.Assert.assertTrue(1 > 0);
	}
}
// === end ===

// === case: qualified_assert_with_space_between_dot_and_method ===
class QualifiedAssertWithSpaceBetweenDotAndMethodSlice {
	void m(Object o) {
		org.junit.Assert.assertFalse(o instanceof String);
	}
}
// === end ===

// === case: qualified_junit5_assert_false ===
// skip-reason: cannot rewrite the assertion: a comparison needs the operand types to rewrite
// imports: static org.junit.jupiter.api.Assertions.assertFalse
class QualifiedJunit5AssertFalseSlice {
	void m() {
		org.junit.jupiter.api.Assertions.assertFalse(1 > 0);
	}
}
// === end ===

// === case: qualified_junit5_assert_false_ne ===
// skip-reason: cannot rewrite the assertion: a comparison needs the operand types to rewrite
// imports: static org.junit.jupiter.api.Assertions.assertFalse
class QualifiedJunit5AssertFalseNeSlice {
	void m() {
		org.junit.jupiter.api.Assertions.assertFalse(1 != 2);
	}
}
// === end ===

// === case: qualified_junit5_assert_false_negated_instance_of ===
class QualifiedJunit5AssertFalseNegatedInstanceOfSlice {
	void m(Object o) {
		org.junit.jupiter.api.Assertions.assertInstanceOf(String.class, o);
	}
}
// === end ===

// === case: qualified_junit5_assert_true ===
// skip-reason: cannot rewrite the assertion: a comparison needs the operand types to rewrite
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class QualifiedJunit5AssertTrueSlice {
	void m() {
		org.junit.jupiter.api.Assertions.assertTrue(1 > 0);
	}
}
// === end ===

// === case: qualified_junit5_assert_true_eq ===
// skip-reason: cannot rewrite the assertion: a comparison needs the operand types to rewrite
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class QualifiedJunit5AssertTrueEqSlice {
	void m() {
		org.junit.jupiter.api.Assertions.assertTrue(1 == 1);
	}
}
// === end ===

// === case: qualified_junit5_assert_true_instance_of ===
class QualifiedJunit5AssertTrueInstanceOfSlice {
	void m(Object o) {
		org.junit.jupiter.api.Assertions.assertInstanceOf(String.class, o);
	}
}
// === end ===

// === case: qualified_junit5_call_preserves_prefix ===
// imports: org.junit.jupiter.api.Assertions
// imports: static org.junit.jupiter.api.Assertions.*
class QualifiedJunit5CallPreservesPrefixSlice {
	void m(Object o) {
		Assertions.assertInstanceOf(String.class, o);
	}
}
// === end ===

// === case: record_pattern_skipped ===
// skip-reason: cannot rewrite the assertion: record pattern with bindings
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class RecordPatternSkippedSlice {
	record Point(int x, int y) {}

	void m(Object o) {
		assertTrue(o instanceof Point(int x, int y));
	}
}
// === end ===

// === case: replacement_helper_does_not_bind_qualified_call ===
// imports: org.junit.jupiter.api.Assertions
class ReplacementHelperDoesNotBindQualifiedCallSlice {
	void assertInstanceOf(Class<?> type, Object actual) {
	}

	void m(Object o) {
		Assertions.assertInstanceOf(String.class, o);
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
		assertInstanceOf(String.class, o);
	}
}
// === end ===

// === case: replacement_helper_of_other_name_does_not_bind ===
// imports: static org.junit.jupiter.api.Assertions.*
class ReplacementHelperOfOtherNameDoesNotBindSlice {
	void assertFalse(boolean condition) {
	}

	void m(boolean flag) {
		assertTrue(flag);
	}
}
// === end ===

// === case: same_line_earlier_ident_with_matching_name_ignored ===
// imports: org.junit.jupiter.api.Assertions
// imports: static org.junit.jupiter.api.Assertions.*
class SameLineEarlierIdentWithMatchingNameIgnoredSlice {
	void m(Object o, String assertTrue) {
		final var msg = assertTrue + " x";
		Assertions.assertInstanceOf(String.class, o);
	}
}
// === end ===

// === case: split_leading_stmt_before_dot_space_qualifier ===
class SplitLeadingStmtBeforeDotSpaceQualifierSlice {
	void m(Object o) {
		System.out.println(o);
		org.junit.Assert.assertFalse(o instanceof String);
	}
}
// === end ===

// === case: split_leading_stmt_before_multi_segment_qualifier ===
class SplitLeadingStmtBeforeMultiSegmentQualifierSlice {
	void m(Object o) {
		System.out.println(o);
		org.junit.jupiter.api.Assertions.assertInstanceOf(String.class, o);
	}
}
// === end ===

// === case: string_literal_containing_assert_true_ignored ===
// imports: static org.junit.jupiter.api.Assertions.*
class StringLiteralContainingAssertTrueIgnoredSlice {
	void m(Object o) {
		final var s = "call assertTrue(here)";
		assertInstanceOf(String.class, o);
	}
}
// === end ===

// === case: string_with_dot_lt_in_args_fixed ===
// imports: static org.junit.jupiter.api.Assertions.assertInstanceOf
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class StringWithDotLtInArgsFixedSlice {
	void m(Object o) {
		assertInstanceOf(String.class, o, "x.<y>z");
	}
}
// === end ===

// === case: string_with_slash_slash_in_args_fixed ===
// imports: static org.junit.jupiter.api.Assertions.assertInstanceOf
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class StringWithSlashSlashInArgsFixedSlice {
	void m(Object o) {
		assertInstanceOf(String.class, o, "url://x");
	}
}
// === end ===

// === case: structural_line_comment_in_args_fixed ===
// imports: static org.junit.jupiter.api.Assertions.assertFalse
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class StructuralLineCommentInArgsFixedSlice {
	void m(boolean flag) {
		assertFalse(flag); // dangerous
	}
}
// === end ===

// === case: text_block_comma_in_message_not_split ===
// imports: static org.junit.jupiter.api.Assertions.assertInstanceOf
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class TextBlockCommaInMessageNotSplitSlice {
	void m(Object o) {
		assertInstanceOf(String.class, o, """
			a, b""");
	}
}
// === end ===

// === case: text_block_instanceof_in_message_ignored ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathAssertionHelpers
// imports: static org.junit.jupiter.api.Assertions.assertInstanceOf
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class TextBlockInstanceofInMessageIgnoredSlice extends ClasspathAssertionHelpers {
	void m(Object o) {
		assertInstanceOf(String.class, o, """
			x instanceof Y""");
	}
}
// === end ===

// === case: text_block_message_multi_line_fixed ===
// imports: static org.junit.jupiter.api.Assertions.assertInstanceOf
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class TextBlockMessageMultiLineFixedSlice {
	void m(Object o) {
		assertInstanceOf(String.class, o, """
			should be a string""");
	}
}
// === end ===

// === case: three_args_skipped ===
// skip-reason: cannot rewrite the assertion: it has more arguments than a condition and a message
// imports: com.etk2000.checkstyle.testhelpers.ClasspathAssertionHelpers
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class ThreeArgsSkippedSlice extends ClasspathAssertionHelpers {
	void m(Object o) {
		assertTrue(o instanceof String, "msg", "extra");
	}
}
// === end ===

// === case: trailing_stmt_after_assert_split ===
// imports: static org.junit.jupiter.api.Assertions.assertInstanceOf
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class TrailingStmtAfterAssertSplitSlice {
	void m(Object o) {
		assertInstanceOf(String.class, o);
		System.out.println(o);
	}
}
// === end ===

// === case: trailing_text_block_after_assert_keeps_comment ===
// imports: static org.junit.jupiter.api.Assertions.assertFalse
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class TrailingTextBlockAfterAssertKeepsCommentSlice {
	void m(boolean flag) {
		// the trailing statement moves to its own line, so nothing follows the relocated comment and
		// appending it is safe even though the suffix opens a text block
		assertFalse(flag); // why
		log("""
				text
				""");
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
		assertFalse(1 >= 0, "should be negative");
	}
}
// === end ===

// === case: two_arg_junit5_assert_true ===
// skip-reason: cannot rewrite the assertion: a comparison needs the operand types to rewrite
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class TwoArgJunit5AssertTrueSlice {
	void m() {
		assertTrue(1 > 0, "should be positive");
	}
}
// === end ===

// === case: two_arg_junit5_assert_true_instance_of ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
// imports: static org.junit.jupiter.api.Assertions.assertInstanceOf
class TwoArgJunit5AssertTrueInstanceOfSlice {
	void m(Object o) {
		assertInstanceOf(String.class, o, "should be a string");
	}
}
// === end ===

// === case: unrelated_wildcard_does_not_block_junit5_scan ===
// imports: static java.util.Arrays.*
// imports: static org.junit.jupiter.api.Assertions.assertInstanceOf
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class UnrelatedWildcardDoesNotBlockJunit5ScanSlice {
	void m(Object o) {
		assertInstanceOf(String.class, o);
	}
}
// === end ===

// === case: unrelated_wildcard_does_not_block_negation_scan ===
// imports: static java.util.Arrays.*
// imports: static org.junit.jupiter.api.Assertions.assertFalse
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class UnrelatedWildcardDoesNotBlockNegationScanSlice {
	void m(boolean flag) {
		assertFalse(flag);
	}
}
// === end ===