package com.etk2000.checkstyle.inputs.multilinecallformatting;

// === case: closing_collapse_exactly_120 ===
class InputMultilineCallClosingCollapseExactly120SliceViolation {
	void m() {
		method(
				"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa",
				2); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}

	void method(Object a, int b) {
	}
}
// === end ===

// === case: open_close_exactly_120 ===
class InputMultilineCallOpenCloseExactly120SliceViolation {
	void m() {
		method("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", // violation: Multi-line call/signature must not have arguments on the opening paren line.
				2); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}

	void method(Object a, int b) {
	}
}
// === end ===

// === case: open_close_exactly_120_supplementary ===
class InputMultilineCallOpenCloseExactly120SupplementarySliceViolation {
	void m() {
		method("𐐀aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", // violation: Multi-line call/signature must not have arguments on the opening paren line.
				2); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}

	void method(Object a, int b) {
	}
}
// === end ===

// === case: opening_collapse_exactly_120 ===
class InputMultilineCallOpeningCollapseExactly120SliceViolation {
	void m() {
		method("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", // violation: Multi-line call/signature must not have arguments on the opening paren line.
				2
		);
	}

	void method(Object a, int b) {
	}
}
// === end ===

// === case: postdelayed_unwraps_exactly_120 ===
class InputMultilineCallPostDelayedUnwrapsExactly120SliceViolation {
	void m() {
		handler.postDelayed(() -> {
			System.out.println("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa");
		},
				1000
		); // violation: Inline block argument's closing brace/paren must be on the closing paren line.
	}
}
// === end ===

// === case: put_split_statement_joins_exactly_120 ===
// imports: org.json.JSONObject
class InputMultilineCallPutSplitStatementJoinsExactly120SliceViolation {
	void m() {
		new JSONObject()
				.put("kkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkk", // violation [maxLineLength<120]: Multi-line call/signature must not have arguments on the opening paren line. // violation [maxLineLength>=120]: Simple 'new JSONObject().put(...)' that fits must be on one line.
						1
				);
	}
}
// === end ===

// === case: shared_exactly_120 ===
class InputMultilineCallSharedLineExactly120SliceViolation {
	void m() {
		method(
				"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", b, // violation: Multi-line call/signature must have each argument on its own line.
				c
		);
	}

	void method(Object a, Object b, Object c) {
	}
}
// === end ===

// === case: special_arg_closing_collapse_exactly_120 ===
// imports: java.util.Map
// imports: org.json.JSONObject
class InputMultilineCallSpecialArgClosingCollapseExactly120SliceViolation {
	Map<String, String> cache;

	void m() {
		cache.put( // violation [maxLineLength>=120]: Inline block argument must start on the opening paren line.
				"kkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkk",
				new JSONObject().put("k", 1)); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}
}
// === end ===

// === case: ternary_single_line_collapse_exactly_120 ===
class InputMultilineCallTernarySingleLineCollapseExactly120SliceViolation {
	void m() {
		method( // violation: Ternary argument's condition must be on the opening paren line.
				1 > 0 ? "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa" : "b");
	}

	void method(Object a) {
	}
}
// === end ===