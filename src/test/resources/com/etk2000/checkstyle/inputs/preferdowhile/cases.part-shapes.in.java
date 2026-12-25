package com.etk2000.checkstyle.inputs.preferdowhile;

// === case: array_assign ===
class InputPreferDoWhileArrayAssignSliceViolation {
	void m(int[] arr, int i) {
		arr[i] = 0;
		while (i-- > 0) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			arr[i] = 0;
	}
}
// === end ===

// === case: assign_target_forms ===
class InputPreferDoWhileAssignTargetFormsSliceViolation {
	static class Holder {
		int value;
	}

	void arrayElement(int[] values, int i) {
		values[0] = 1;
		while (i < 10) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			values[0] = 1;
	}

	void qualifiedField(Holder h, int i) {
		h.value = 1;
		while (i < 10) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			h.value = 1;
	}
}
// === end ===

// === case: assignment_body ===
class InputPreferDoWhileAssignmentBodySliceViolation {
	void m(int i) {
		i = i + 1;
		while (i < 10) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			i = i + 1;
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
		foo();
		while (cond()) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			foo();
	}
}
// === end ===

// === case: bare_method_call ===
class InputPreferDoWhileBareMethodCallSliceViolation {
	void m(int i) {
		System.out.println(i);
		while (--i > 0) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			System.out.println(i);
	}
}
// === end ===

// === case: chained_assign_rhs ===
class InputPreferDoWhileChainedAssignRhsSliceViolation {
	void m(int a, int b, int c, int i) {
		a = b = c;
		while (i < 10) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			a = b = c;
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
		node = node.next();
		while (node != null) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			node = node.next();
	}
}
// === end ===

// === case: chained_call_body ===
class InputPreferDoWhileChainedCallBodySliceViolation {
	void m(StringBuilder sb, int i) {
		sb.append("a").append("b");
		while (--i > 0) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			sb.append("a").append("b");
	}
}
// === end ===

// === case: compound_assign_body ===
class InputPreferDoWhileCompoundAssignBodySliceViolation {
	void m(int i) {
		i += 2;
		while (i < 100) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			i += 2;
	}
}
// === end ===

// === case: compound_assign_operators ===
class InputPreferDoWhileCompoundAssignOperatorsSliceViolation {
	void bitAnd(int n, int i) {
		n &= 2;
		while (i < 10) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			n &= 2;
	}

	void bitOr(int n, int i) {
		n |= 2;
		while (i < 10) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			n |= 2;
	}

	void bitXor(int n, int i) {
		n ^= 2;
		while (i < 10) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			n ^= 2;
	}

	void divide(int n, int i) {
		n /= 2;
		while (i < 10) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			n /= 2;
	}

	void minus(int n, int i) {
		n -= 2;
		while (i < 10) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			n -= 2;
	}

	void modulo(int n, int i) {
		n %= 2;
		while (i < 10) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			n %= 2;
	}

	void shiftLeft(int n, int i) {
		n <<= 2;
		while (i < 10) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			n <<= 2;
	}

	void shiftRight(int n, int i) {
		n >>= 2;
		while (i < 10) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			n >>= 2;
	}

	void shiftRightUnsigned(int n, int i) {
		n >>>= 2;
		while (i < 10) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			n >>>= 2;
	}

	void times(int n, int i) {
		n *= 2;
		while (i < 10) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			n *= 2;
	}
}
// === end ===

// === case: escaped_chars_ending_no_comment_move ===
class InputPreferDoWhileEscapedCharsEndingNoCommentMoveSliceViolation {
	void commentEndInALineComment(int i) {
		++i; // why \u002a\u002f done
		while (i < 3) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			++i;
	}

	void plainChar(int i) {
		++i; /* why \u0041 */
		while (i < 3) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			++i;
	}

	void slashAfterTheOpener(int i) {
		++i; /*\u002f why */
		while (i < 3) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			++i;
	}
}
// === end ===

// === case: escaped_comment_end_after_multiline_body_skipped ===
// skip-reason: cannot fix: a Unicode escape in the file ends a comment or a literal early or keeps one open, so javac reads other code there than the fixers do, and no fixer runs on the file
class InputPreferDoWhileEscapedCommentEndAfterMultilineBodySkippedSliceViolation {
	void m(StringBuilder sb, String text, int i) {
		sb.insert(0, text);
		while (i < 10) { // violation: Replace the pre-loop statement and 'while' with 'do-while'.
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
		while (i < 3) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			++i;
	}
}
// === end ===

// === case: method_call_body ===
// imports: java.util.List
class InputPreferDoWhileMethodCallBodySliceViolation {
	void m(List<Integer> list) {
		list.add(1);
		while (list.size() < 10) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			list.add(1);
	}
}
// === end ===

// === case: new_expression_body ===
class InputPreferDoWhileNewExpressionBodySliceViolation {
	void m(int i) {
		StringBuilder sb;
		sb = new StringBuilder();
		while (--i > 0) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			sb = new StringBuilder();
	}
}
// === end ===

// === case: prefix_decrement ===
class InputPreferDoWhilePrefixDecrementSliceViolation {
	void m(int i) {
		--i;
		while (i > 0) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			--i;
	}
}
// === end ===

// === case: prefix_inc ===
class InputPreferDoWhilePrefixIncSliceViolation {
	void m(int i, String text) {
		++i;
		while (i < text.length() && Character.isLetterOrDigit(text.charAt(i))) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			++i;
	}
}
// === end ===

// === case: prefix_increment ===
class InputPreferDoWhilePrefixIncrementSliceViolation {
	void m(int i) {
		++i;
		while (i < 10) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			++i;
	}
}
// === end ===

// === case: receiver_shapes ===
class InputPreferDoWhileReceiverShapesSliceViolation {
	void castReceiver(Object o, int i) {
		((String) o).length();
		while (i < 10) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			((String) o).length();
	}

	void indexReceiver(String[] parts, int i) {
		parts[0].length();
		while (i < 10) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			parts[0].length();
	}
}
// === end ===

// === case: tier2_call_with_call_argument ===
class InputPreferDoWhileTier2CallWithCallArgumentSliceViolation {
	void m(StringBuilder sb, String text, int i) {
		sb.append(text.trim());
		while (i < 10) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			sb.append(text.trim());
	}
}
// === end ===

// === case: tier3_bare_new_statement ===
class InputPreferDoWhileTier3BareNewStatementSliceViolation {
	void m(int i) {
		new StringBuilder();
		while (i < 10) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			new StringBuilder();
	}
}
// === end ===

// === case: tier3_compound_assign_binary_rhs ===
class InputPreferDoWhileTier3CompoundAssignBinaryRhsSliceViolation {
	void m(int a, int b, int i) {
		i += a + b;
		while (i < 10) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			i += a + b;
	}
}
// === end ===

// === case: whitespace_only_difference ===
class InputPreferDoWhileWhitespaceOnlyDifferenceSliceViolation {
	void m(int i) {
		i +=2;
		while (i < 10) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			i += 2;
	}
}
// === end ===