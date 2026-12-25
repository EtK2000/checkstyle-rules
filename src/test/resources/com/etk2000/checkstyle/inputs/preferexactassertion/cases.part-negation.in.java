package com.etk2000.checkstyle.inputs.preferexactassertion;

// === case: negation_cast_operand_parens_kept ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class NegationCastOperandParensKeptSlice {
	void m(Object o) {
		assertTrue(!(Boolean) o); // violation: Use 'assertFalse' instead of 'assertTrue' with a negated argument.
	}
}
// === end ===

// === case: negation_chain_array_element ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class NegationChainArrayElementSlice {
	void m(boolean[] flags) {
		assertTrue(!!flags[0]); // violation: Remove the redundant negations from the 'assertTrue' argument.
	}
}
// === end ===

// === case: negation_chain_budget_even_at_limit ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class NegationChainBudgetEvenAtLimitSlice {
	interface Provider {
		boolean hasCurrentValue();
	}

	interface Section {
		Provider resolveDefaultValueProviderInstance();
	}

	interface Settings {
		Section getNestedConfigurationSection();
	}

	void m(Settings appSettings) {
		assertTrue( // violation [maxLineLength>=120]: Remove the redundant negations from the 'assertTrue' argument.
				!!appSettings.getNestedConfigurationSection().resolveDefaultValueProviderInstance().hasCurrentValue()
		);
	}
}
// === end ===

// === case: negation_chain_budget_odd_at_limit ===
// imports: static org.junit.jupiter.api.Assertions.assertFalse
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class NegationChainBudgetOddAtLimitSlice {
	interface Provider {
		boolean hasCurrentValue();
	}

	interface Section {
		Provider resolveDefaultValueProviderInstance();
	}

	interface Settings {
		Section getNestedConfigurationSection();
	}

	void m(Settings appSettings) {
		assertFalse( // violation [maxLineLength>=120]: Use 'assertTrue' instead of 'assertFalse' with a negated argument.
				!!!appSettings.getNestedConfigurationSection().resolveDefaultValueProviderInstance().hasCurrentValue()
		);
	}
}
// === end ===

// === case: negation_chain_cast_parens_kept ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class NegationChainCastParensKeptSlice {
	void m(Object o) {
		assertTrue(!!(Boolean) o); // violation: Remove the redundant negations from the 'assertTrue' argument.
	}
}
// === end ===

// === case: negation_chain_comment_after_operand_kept ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class NegationChainCommentAfterOperandKeptSlice {
	void m(boolean flag) {
		assertTrue(!!(flag /* why */)); // violation: Remove the redundant negations from the 'assertTrue' argument.
	}
}
// === end ===

// === case: negation_chain_comment_between_bangs ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class NegationChainCommentBetweenBangsSlice {
	void m(boolean flag) {
		assertTrue(! /* why */ !flag); // violation: Remove the redundant negations from the 'assertTrue' argument.
	}
}
// === end ===

// === case: negation_chain_comment_between_closing_parens ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class NegationChainCommentBetweenClosingParensSlice {
	void m(boolean flag) {
		assertTrue(!(!(flag) /* why */)); // violation: Remove the redundant negations from the 'assertTrue' argument.
	}
}
// === end ===

// === case: negation_chain_comment_inside_innermost_parens_kept ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class NegationChainCommentInsideInnermostParensKeptSlice {
	void m(boolean flag) {
		assertTrue(!!(/* why */ flag)); // violation: Remove the redundant negations from the 'assertTrue' argument.
	}
}
// === end ===

// === case: negation_chain_comment_inside_level_parens ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class NegationChainCommentInsideLevelParensSlice {
	void m(boolean flag) {
		assertTrue(!(/* why */ !flag)); // violation: Remove the redundant negations from the 'assertTrue' argument.
	}
}
// === end ===

// === case: negation_chain_comments_merged ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class NegationChainCommentsMergedSlice {
	void m(boolean flag) {
		assertTrue(/* a */ ! /* b */ !flag); // violation: Remove the redundant negations from the 'assertTrue' argument.
	}
}
// === end ===

// === case: negation_chain_compound_inner_parens_dropped ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class NegationChainCompoundInnerParensDroppedSlice {
	void m(boolean a, boolean b) {
		assertTrue(!!(a && b)); // violation: Remove the redundant negations from the 'assertTrue' argument.
	}
}
// === end ===

// === case: negation_chain_double_parens_between_bangs ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class NegationChainDoubleParensBetweenBangsSlice {
	void m(boolean flag) {
		assertTrue(!((!flag))); // violation: Remove the redundant negations from the 'assertTrue' argument.
	}
}
// === end ===

// === case: negation_chain_field_access ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class NegationChainFieldAccessSlice {
	static class State {
		boolean ready;
	}

	void m(State state) {
		assertTrue(!!state.ready); // violation: Remove the redundant negations from the 'assertTrue' argument.
	}
}
// === end ===

// === case: negation_chain_fqn_odd ===
class NegationChainFqnOddSlice {
	void m(boolean flag) {
		org.junit.jupiter.api.Assertions.assertTrue(!!!flag); // violation: Use 'assertFalse' instead of 'assertTrue' with a negated argument.
	}
}
// === end ===

// === case: negation_chain_inherited_replacement_helper_even_fixed ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathAssertReplacementHelpers
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class NegationChainInheritedReplacementHelperEvenFixedSlice extends ClasspathAssertReplacementHelpers {
	void m(boolean flag) {
		assertTrue(!!flag); // violation: Remove the redundant negations from the 'assertTrue' argument.
	}
}
// === end ===

// === case: negation_chain_junit4_message_first_even ===
// imports: static org.junit.Assert.assertTrue
class NegationChainJunit4MessageFirstEvenSlice {
	void m(boolean flag) {
		assertTrue("msg", !!flag); // violation: Remove the redundant negations from the 'assertTrue' argument.
	}
}
// === end ===

// === case: negation_chain_junit4_message_first_odd ===
// imports: static org.junit.Assert.assertTrue
class NegationChainJunit4MessageFirstOddSlice {
	void m(boolean flag) {
		assertTrue("msg", !!!flag); // violation: Use 'assertFalse' instead of 'assertTrue' with a negated argument.
	}
}
// === end ===

// === case: negation_chain_junit4_qualified_instance_of_even ===
class NegationChainJunit4QualifiedInstanceOfEvenSlice {
	void m(Object o) {
		org.junit.Assert.assertTrue(!!(o instanceof String)); // violation: Remove the redundant negations from the 'assertTrue' argument.
	}
}
// === end ===

// === case: negation_chain_junit4_qualified_instance_of_odd ===
class NegationChainJunit4QualifiedInstanceOfOddSlice {
	void m(Object o) {
		org.junit.Assert.assertFalse(!!!(o instanceof String)); // violation: Use 'assertTrue' instead of 'assertFalse' with a negated argument.
	}
}
// === end ===

// === case: negation_chain_line_comment_between_bangs ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class NegationChainLineCommentBetweenBangsSlice {
	void m(boolean flag) {
		assertTrue( // violation: Remove the redundant negations from the 'assertTrue' argument.
				! // why
				!flag
		);
	}
}
// === end ===

// === case: negation_chain_message_last_even ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class NegationChainMessageLastEvenSlice {
	void m(boolean flag) {
		assertTrue(!!flag, "msg"); // violation: Remove the redundant negations from the 'assertTrue' argument.
	}
}
// === end ===

// === case: negation_chain_message_last_odd ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class NegationChainMessageLastOddSlice {
	void m(boolean flag) {
		assertTrue(!!!flag, "msg"); // violation: Use 'assertFalse' instead of 'assertTrue' with a negated argument.
	}
}
// === end ===

// === case: negation_chain_method_call ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class NegationChainMethodCallSlice {
	void m(java.util.List<String> list) {
		assertTrue(!!list.isEmpty()); // violation: Remove the redundant negations from the 'assertTrue' argument.
	}
}
// === end ===

// === case: negation_chain_multi_line_arg_own_line ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class NegationChainMultiLineArgOwnLineSlice {
	void m(boolean flag) {
		assertTrue( // violation: Remove the redundant negations from the 'assertTrue' argument.
				!!flag
		);
	}
}
// === end ===

// === case: negation_chain_multi_line_bang_per_line ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class NegationChainMultiLineBangPerLineSlice {
	void m(boolean flag) {
		assertTrue( // violation: Remove the redundant negations from the 'assertTrue' argument.
				!
				!flag
		);
	}
}
// === end ===

// === case: negation_chain_multi_line_innermost_parens ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class NegationChainMultiLineInnermostParensSlice {
	void m(boolean flag) {
		assertTrue( // violation: Remove the redundant negations from the 'assertTrue' argument.
				!!(
						flag
				)
		);
	}
}
// === end ===

// === case: negation_chain_multi_line_operand_kept ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class NegationChainMultiLineOperandKeptSlice {
	void m(java.util.List<String> list) {
		assertTrue( // violation: Remove the redundant negations from the 'assertTrue' argument.
				!!list
						.isEmpty()
		);
	}
}
// === end ===

// === case: negation_chain_multi_target_skipped ===
// skip-reason: cannot rewrite the assertion: more than one assertion violation at this position
// imports: com.etk2000.checkstyle.testhelpers.ClasspathAssertMemberType
class NegationChainMultiTargetSkippedSlice extends ClasspathAssertMemberType {
	void m(boolean flag, int a, int b) {
		Assert.assertTrue(!!flag, a == b); // violation: Remove the redundant negations from the 'assertTrue' argument. // violation: Use 'assertEquals' instead of 'assertTrue' with '=='.
	}
}
// === end ===

// === case: negation_chain_odd_parens_assert_false ===
// imports: static org.junit.jupiter.api.Assertions.assertFalse
class NegationChainOddParensAssertFalseSlice {
	void m(boolean flag) {
		assertFalse(!(!(!flag))); // violation: Use 'assertTrue' instead of 'assertFalse' with a negated argument.
	}
}
// === end ===

// === case: negation_chain_outer_parens ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class NegationChainOuterParensSlice {
	void m(boolean flag) {
		assertTrue((!!flag)); // violation: Remove the redundant negations from the 'assertTrue' argument.
	}
}
// === end ===

// === case: negation_chain_parens_around_each_level ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class NegationChainParensAroundEachLevelSlice {
	void m(boolean flag) {
		assertTrue(!(!(flag))); // violation: Remove the redundant negations from the 'assertTrue' argument.
	}
}
// === end ===

// === case: negation_chain_parens_between_bangs ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class NegationChainParensBetweenBangsSlice {
	void m(boolean flag) {
		assertTrue(!(!flag)); // violation: Remove the redundant negations from the 'assertTrue' argument.
	}
}
// === end ===

// === case: negation_chain_parenthesized_receiver_kept ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class NegationChainParenthesizedReceiverKeptSlice {
	void m(java.util.List<String> list) {
		assertTrue(!!(list).isEmpty()); // violation: Remove the redundant negations from the 'assertTrue' argument.
	}
}
// === end ===

// === case: negation_chain_parity_six_sites ===
// imports: static org.junit.jupiter.api.Assertions.assertFalse
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class NegationChainParitySixSitesSlice {
	void m(boolean flag) {
		assertFalse(!!flag); // violation: Remove the redundant negations from the 'assertFalse' argument.
		assertFalse(!!!flag); // violation: Use 'assertTrue' instead of 'assertFalse' with a negated argument.
		assertFalse(!!!!flag); // violation: Remove the redundant negations from the 'assertFalse' argument.
		assertTrue(!!flag); // violation: Remove the redundant negations from the 'assertTrue' argument.
		assertTrue(!!!flag); // violation: Use 'assertFalse' instead of 'assertTrue' with a negated argument.
		assertTrue(!!!!flag); // violation: Remove the redundant negations from the 'assertTrue' argument.
	}
}
// === end ===

// === case: negation_chain_pattern_binding_assert_false ===
// imports: static org.junit.jupiter.api.Assertions.assertFalse
class NegationChainPatternBindingAssertFalseSlice {
	void m(Object o) {
		assertFalse(!!!(o instanceof String s)); // violation: Use 'assertTrue' instead of 'assertFalse' with a negated argument.
	}
}
// === end ===

// === case: negation_chain_pattern_binding_assert_true ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class NegationChainPatternBindingAssertTrueSlice {
	void m(Object o) {
		assertTrue(!!(o instanceof String s)); // violation: Remove the redundant negations from the 'assertTrue' argument.
	}
}
// === end ===

// === case: negation_chain_qualified_junit5 ===
// imports: org.junit.jupiter.api.Assertions
class NegationChainQualifiedJunit5Slice {
	void m(boolean flag) {
		Assertions.assertTrue(!!flag); // violation: Remove the redundant negations from the 'assertTrue' argument.
	}
}
// === end ===

// === case: negation_chain_stops_at_compound ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class NegationChainStopsAtCompoundSlice {
	void m(boolean a, boolean b) {
		assertTrue(!(!a && b)); // violation: Use 'assertFalse' instead of 'assertTrue' with a negated argument.
	}
}
// === end ===

// === case: negation_chain_ternary_operand ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class NegationChainTernaryOperandSlice {
	void m(boolean ready, boolean a, boolean b) {
		assertTrue(!!(ready ? a : b)); // violation: Remove the redundant negations from the 'assertTrue' argument.
	}
}
// === end ===

// === case: negation_chain_three_args_arity_skipped ===
// skip-reason: cannot rewrite the assertion: it has more arguments than a condition and a message
// imports: com.example.AssertionHelpers
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class NegationChainThreeArgsAritySkippedSlice extends AssertionHelpers {
	void m(boolean flag) {
		assertTrue(!!flag, "msg", "extra"); // violation: Remove the redundant negations from the 'assertTrue' argument.
	}
}
// === end ===

// === case: negation_chain_unknown_member_even_fixed ===
// imports: com.example.AssertionHelpers
// imports: static org.junit.jupiter.api.Assertions.assertThrowsExactly
class NegationChainUnknownMemberEvenFixedSlice extends AssertionHelpers {
	void m(boolean flag) {
		assertTrue(!!flag); // violation: Remove the redundant negations from the 'assertTrue' argument.
	}
}
// === end ===

// === case: negation_chain_unknown_member_odd_skipped ===
// skip-reason: cannot rewrite the assertion: no static import says which class the replacement comes from
// imports: com.example.AssertionHelpers
// imports: static org.junit.jupiter.api.Assertions.assertThrowsExactly
class NegationChainUnknownMemberOddSkippedSlice extends AssertionHelpers {
	void m(boolean flag) {
		assertTrue(!!!flag); // violation: Use 'assertFalse' instead of 'assertTrue' with a negated argument.
	}
}
// === end ===

// === case: negation_chain_whitespace_between_bangs ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class NegationChainWhitespaceBetweenBangsSlice {
	void m(boolean flag) {
		assertTrue(! ! flag); // violation: Remove the redundant negations from the 'assertTrue' argument.
	}
}
// === end ===

// === case: negation_escaped_comment_end_skipped ===
// skip-reason: cannot fix: a comment the fix moves is a tool directive or holds an escaped line break, which merging it into one line comment would change
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class NegationEscapedCommentEndSkippedSlice {
	void m(boolean flag, boolean other) {
		assertTrue(! /* first \u002a\u002f other || ! /* second */ !flag); // violation: Remove the redundant negations from the 'assertTrue' argument.
	}
}
// === end ===

// === case: negation_instance_of_junit4_fallback ===
// imports: static org.junit.Assert.assertTrue
class NegationInstanceOfJunit4FallbackSlice {
	void m(Object o) {
		assertTrue(!(o instanceof String)); // violation: Use 'assertFalse' instead of 'assertTrue' with a negated argument.
	}
}
// === end ===

// === case: negation_parenthesized_receiver_kept ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class NegationParenthesizedReceiverKeptSlice {
	void m(java.util.List<String> list) {
		assertTrue(!(list).isEmpty()); // violation: Use 'assertFalse' instead of 'assertTrue' with a negated argument.
	}
}
// === end ===