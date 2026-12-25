package com.etk2000.checkstyle.inputs.preferdowhile;

// === case: array_assign ===
class InputPreferDoWhileArrayAssignSliceViolation {
	void m(int[] arr, int i) {
		do arr[i] = 0;
		while (i-- > 0);
	}
}
// === end ===

// === case: assign_target_forms ===
class InputPreferDoWhileAssignTargetFormsSliceViolation {
	static class Holder {
		int value;
	}

	void arrayElement(int[] values, int i) {
		do values[0] = 1;
		while (i < 10);
	}

	void qualifiedField(Holder h, int i) {
		do h.value = 1;
		while (i < 10);
	}
}
// === end ===

// === case: assignment_body ===
class InputPreferDoWhileAssignmentBodySliceViolation {
	void m(int i) {
		do
			i = i + 1;
		while (i < 10);
	}
}
// === end ===

// === case: bare_call_no_args ===
class InputPreferDoWhileBareCallNoArgsSliceViolation {
	boolean cond() {
		return false;
	}

	void foo() {
	}

	void m() {
		do foo();
		while (cond());
	}
}
// === end ===

// === case: bare_method_call ===
class InputPreferDoWhileBareMethodCallSliceViolation {
	void m(int i) {
		do System.out.println(i);
		while (--i > 0);
	}
}
// === end ===

// === case: chained_assign_rhs ===
class InputPreferDoWhileChainedAssignRhsSliceViolation {
	void m(int a, int b, int c, int i) {
		do a = b = c;
		while (i < 10);
	}
}
// === end ===

// === case: chained_assignment_body ===
class InputPreferDoWhileChainedAssignmentBodySliceViolation {
	static class Node {
		Node next() {
			return null;
		}
	}

	void m(Node node) {
		do node = node.next();
		while (node != null);
	}
}
// === end ===

// === case: chained_call_body ===
class InputPreferDoWhileChainedCallBodySliceViolation {
	void m(StringBuilder sb, int i) {
		do
			sb.append("a").append("b");
		while (--i > 0);
	}
}
// === end ===

// === case: compound_assign_body ===
class InputPreferDoWhileCompoundAssignBodySliceViolation {
	void m(int i) {
		do i += 2;
		while (i < 100);
	}
}
// === end ===

// === case: compound_assign_operators ===
class InputPreferDoWhileCompoundAssignOperatorsSliceViolation {
	void bitAnd(int n, int i) {
		do n &= 2;
		while (i < 10);
	}

	void bitOr(int n, int i) {
		do n |= 2;
		while (i < 10);
	}

	void bitXor(int n, int i) {
		do n ^= 2;
		while (i < 10);
	}

	void divide(int n, int i) {
		do n /= 2;
		while (i < 10);
	}

	void minus(int n, int i) {
		do n -= 2;
		while (i < 10);
	}

	void modulo(int n, int i) {
		do n %= 2;
		while (i < 10);
	}

	void shiftLeft(int n, int i) {
		do n <<= 2;
		while (i < 10);
	}

	void shiftRight(int n, int i) {
		do n >>= 2;
		while (i < 10);
	}

	void shiftRightUnsigned(int n, int i) {
		do n >>>= 2;
		while (i < 10);
	}

	void times(int n, int i) {
		do n *= 2;
		while (i < 10);
	}
}
// === end ===

// === case: escaped_chars_ending_no_comment_move ===
class InputPreferDoWhileEscapedCharsEndingNoCommentMoveSliceViolation {
	void commentEndInALineComment(int i) {
		do ++i;
		while (i < 3); // why \u002a\u002f done
	}

	void plainChar(int i) {
		do ++i;
		while (i < 3); // why \u0041
	}

	void slashAfterTheOpener(int i) {
		do ++i;
		while (i < 3); // \u002f why
	}
}
// === end ===

// === case: escaped_comment_end_after_multiline_body_skipped ===
// skip-reason: cannot fix: a Unicode escape in the file ends a comment or a literal early or keeps one open, so javac reads other code there than the fixers do, and no fixer runs on the file
class InputPreferDoWhileEscapedCommentEndAfterMultilineBodySkippedSliceViolation {
	void m(StringBuilder sb, String text, int i) {
		sb.insert(0, text);
		while (i < 10) {
			sb.insert(
					0,
					text
			); /* first \u002a\u002f i += 100; /* second */
		}
	}
}
// === end ===

// === case: escaped_comment_end_skipped ===
// skip-reason: cannot fix: a comment the fix moves is a tool directive or holds an escaped line break, which merging it into one line comment would change
class InputPreferDoWhileEscapedCommentEndSkippedSliceViolation {
	void m(int i) {
		++i; /* first \u002a\u002f i += 100; /* second */
		while (i < 3)
			++i;
	}
}
// === end ===

// === case: method_call_body ===
// imports: java.util.List
class InputPreferDoWhileMethodCallBodySliceViolation {
	void m(List<Integer> list) {
		do list.add(1);
		while (list.size() < 10);
	}
}
// === end ===

// === case: new_expression_body ===
class InputPreferDoWhileNewExpressionBodySliceViolation {
	void m(int i) {
		StringBuilder sb;
		do
			sb = new StringBuilder();
		while (--i > 0);
	}
}
// === end ===

// === case: prefix_decrement ===
class InputPreferDoWhilePrefixDecrementSliceViolation {
	void m(int i) {
		do --i;
		while (i > 0);
	}
}
// === end ===

// === case: prefix_inc ===
class InputPreferDoWhilePrefixIncSliceViolation {
	void m(int i, String text) {
		do ++i;
		while (i < text.length() && Character.isLetterOrDigit(text.charAt(i)));
	}
}
// === end ===

// === case: prefix_increment ===
class InputPreferDoWhilePrefixIncrementSliceViolation {
	void m(int i) {
		do ++i;
		while (i < 10);
	}
}
// === end ===

// === case: receiver_shapes ===
class InputPreferDoWhileReceiverShapesSliceViolation {
	void castReceiver(Object o, int i) {
		do ((String) o).length();
		while (i < 10);
	}

	void indexReceiver(String[] parts, int i) {
		do parts[0].length();
		while (i < 10);
	}
}
// === end ===

// === case: tier2_call_with_call_argument ===
class InputPreferDoWhileTier2CallWithCallArgumentSliceViolation {
	void m(StringBuilder sb, String text, int i) {
		do sb.append(text.trim());
		while (i < 10);
	}
}
// === end ===

// === case: tier3_bare_new_statement ===
class InputPreferDoWhileTier3BareNewStatementSliceViolation {
	void m(int i) {
		do
			new StringBuilder();
		while (i < 10);
	}
}
// === end ===

// === case: tier3_compound_assign_binary_rhs ===
class InputPreferDoWhileTier3CompoundAssignBinaryRhsSliceViolation {
	void m(int a, int b, int i) {
		do
			i += a + b;
		while (i < 10);
	}
}
// === end ===

// === case: whitespace_only_difference ===
class InputPreferDoWhileWhitespaceOnlyDifferenceSliceViolation {
	void m(int i) {
		do i += 2;
		while (i < 10);
	}
}
// === end ===