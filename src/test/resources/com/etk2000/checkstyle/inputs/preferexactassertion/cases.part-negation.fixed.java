// === case: negation_chain_fqn_odd ===
// imports: org.junit.jupiter.api.Assertions
class NegationChainFqnOddSlice {
	void m(boolean flag) {
		Assertions.assertFalse(flag);
	}
}
// === end ===

// === case: negation_chain_method_call ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
// imports: java.util.List
class NegationChainMethodCallSlice {
	void m(List<String> list) {
		assertTrue(list.isEmpty());
	}
}
// === end ===

// === case: negation_chain_multi_line_operand_kept ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
// imports: java.util.List
class NegationChainMultiLineOperandKeptSlice {
	void m(List<String> list) {
		assertTrue(list
						.isEmpty());
	}
}
// === end ===

// === case: negation_chain_parenthesized_receiver_kept ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
// imports: java.util.List
class NegationChainParenthesizedReceiverKeptSlice {
	void m(List<String> list) {
		assertTrue((list).isEmpty());
	}
}
// === end ===

// === case: negation_parenthesized_receiver_kept ===
// imports: static org.junit.jupiter.api.Assertions.assertFalse
// imports: java.util.List
class NegationParenthesizedReceiverKeptSlice {
	void m(List<String> list) {
		assertFalse((list).isEmpty());
	}
}
// === end ===