package com.etk2000.checkstyle.inputs.preferexactassertion;

// === case: multi_line_call_block_comment_containing_name_ignored ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class MultiLineCallBlockCommentContainingNameIgnoredSlice {
	void m(Object o) {
		/* assertTrue(stale) */ assertTrue(o instanceof String); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: multi_line_call_fixed ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class MultiLineCallFixedSlice {
	void m(Object o) {
		assertTrue( // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
				o instanceof String
		);
	}
}
// === end ===

// === case: multi_line_call_junit5_message_last_fixed ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class MultiLineCallJunit5MessageLastFixedSlice {
	void m(Object o) {
		assertTrue( // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
				o instanceof String,
				"msg"
		);
	}
}
// === end ===

// === case: multi_line_call_open_paren_on_own_line_fixed ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class MultiLineCallOpenParenOnOwnLineFixedSlice {
	void m(Object o) {
		assertTrue
		( // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
				o instanceof String
		);
	}
}
// === end ===

// === case: multi_line_call_semi_on_own_line_fixed ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class MultiLineCallSemiOnOwnLineFixedSlice {
	void m(Object o) {
		assertTrue( // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
				o instanceof String
		)
		;
	}
}
// === end ===

// === case: multi_line_call_space_before_open_paren_fixed ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class MultiLineCallSpaceBeforeOpenParenFixedSlice {
	void m(Object o) {
		assertTrue (o instanceof String); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: multi_line_call_string_literal_containing_name_ignored ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class MultiLineCallStringLiteralContainingNameIgnoredSlice {
	void m(Object o) {
		final var s = "earlier: assertTrue";
		assertTrue
		( // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
			o instanceof String
		);
	}
}
// === end ===

// === case: multi_line_call_with_block_comment_before_open_paren_fixed ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class MultiLineCallWithBlockCommentBeforeOpenParenFixedSlice {
	void m(Object o) {
		assertTrue /* note */ (o instanceof String); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: multi_line_call_with_comment_between_close_and_semi_fixed ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class MultiLineCallWithCommentBetweenCloseAndSemiFixedSlice {
	void m(Object o) {
		assertTrue(o instanceof String) /* note */ ; // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: multi_line_call_with_line_comment_before_open_paren_fixed ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class MultiLineCallWithLineCommentBeforeOpenParenFixedSlice {
	void m(Object o) {
		assertTrue // note
		(o instanceof String); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: multi_line_call_with_line_comment_between_close_and_semi_fixed ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class MultiLineCallWithLineCommentBetweenCloseAndSemiFixedSlice {
	void m(Object o) {
		assertTrue(o instanceof String) // note // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
		;
	}
}
// === end ===

// === case: multi_line_negated_instance_of_fixed ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class MultiLineNegatedInstanceOfFixedSlice {
	void m(Object o) {
		assertTrue(!( // violation: Use 'assertFalse' instead of 'assertTrue' with a negated argument.
				o instanceof String
		));
	}
}
// === end ===

// === case: multi_line_outer_paren_arg_fixed ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class MultiLineOuterParenArgFixedSlice {
	void m(Object o) {
		assertTrue(( // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
				o instanceof String
		));
	}
}
// === end ===

// === case: multi_line_qualified_assert_negated_instance_of ===
class MultiLineQualifiedAssertNegatedInstanceOfSlice {
	void m(Object o) {
		org.junit.Assert
				.assertTrue(!(o instanceof String)); // violation: Use 'assertFalse' instead of 'assertTrue' with a negated argument.
	}
}
// === end ===

// === case: multi_line_qualified_assertions_instance_of ===
class MultiLineQualifiedAssertionsInstanceOfSlice {
	void m(Object o) {
		org.junit.jupiter.api.Assertions
				.assertTrue(o instanceof String); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: multi_line_qualified_chain_falls_back_to_negation ===
// imports: org.junit.Assert
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class MultiLineQualifiedChainFallsBackToNegationSlice {
	void m(Object o) {
		Assert
				.assertTrue(!(o instanceof String)); // violation: Use 'assertFalse' instead of 'assertTrue' with a negated argument.
	}
}
// === end ===

// === case: multi_line_qualified_chain_falls_back_to_negation_assert_false ===
// imports: org.junit.Assert
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class MultiLineQualifiedChainFallsBackToNegationAssertFalseSlice {
	void m(Object o) {
		Assert
				.assertFalse(!(o instanceof String)); // violation: Use 'assertTrue' instead of 'assertFalse' with a negated argument.
	}
}
// === end ===