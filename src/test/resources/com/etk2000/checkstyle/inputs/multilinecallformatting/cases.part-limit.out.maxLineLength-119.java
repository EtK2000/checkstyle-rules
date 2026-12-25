package com.etk2000.checkstyle.inputs.multilinecallformatting;

// === case: closing_collapse_exactly_120 ===
class InputMultilineCallClosingCollapseExactly120SliceViolation {
	void m() {
		method(
				"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa",
				2
		);
	}

	void method(Object a, int b) {
	}
}
// === end ===

// === case: open_close_exactly_120 ===
class InputMultilineCallOpenCloseExactly120SliceViolation {
	void m() {
		method(
				"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa",
				2
		);
	}

	void method(Object a, int b) {
	}
}
// === end ===

// === case: open_close_exactly_120_supplementary ===
class InputMultilineCallOpenCloseExactly120SupplementarySliceViolation {
	void m() {
		method(
				"𐐀aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa",
				2
		);
	}

	void method(Object a, int b) {
	}
}
// === end ===

// === case: opening_collapse_exactly_120 ===
class InputMultilineCallOpeningCollapseExactly120SliceViolation {
	void m() {
		method(
				"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa",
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
		}, 1000);
	}
}
// === end ===

// === case: put_split_statement_joins_exactly_120 ===
// imports: org.json.JSONObject
class InputMultilineCallPutSplitStatementJoinsExactly120SliceViolation {
	void m() {
		new JSONObject()
				.put("kkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkk", 1);
	}
}
// === end ===

// === case: shared_exactly_120 ===
class InputMultilineCallSharedLineExactly120SliceViolation {
	void m() {
		method(
				"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa",
				b,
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
		cache.put(
				"kkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkk",
				new JSONObject().put("k", 1)
		);
	}
}
// === end ===

// === case: ternary_single_line_collapse_exactly_120 ===
class InputMultilineCallTernarySingleLineCollapseExactly120SliceViolation {
	void m() {
		method(1 > 0
				? "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"
				: "b"
		);
	}

	void method(Object a) {
	}
}
// === end ===