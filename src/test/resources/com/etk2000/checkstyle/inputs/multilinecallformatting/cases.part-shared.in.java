package com.etk2000.checkstyle.inputs.multilinecallformatting;

// === case: shared_and_both ===
class InputMultilineCallSharedLineAndBothSliceViolation {
	void m() {
		method(1, // violation: Multi-line call/signature must not have arguments on the opening paren line.
				2, 3); // violation: Multi-line call/signature must have each argument on its own line. // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}

	void method(int a, int b, int c) {
	}
}
// === end ===

// === case: shared_and_closing ===
class InputMultilineCallSharedLineAndClosingSliceViolation {
	void m() {
		method(
				1,
				2, 3); // violation: Multi-line call/signature must have each argument on its own line. // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}

	void method(int a, int b, int c) {
	}
}
// === end ===

// === case: shared_and_opening ===
class InputMultilineCallSharedLineAndOpeningSliceViolation {
	void m() {
		method(1, 2, // violation: Multi-line call/signature must not have arguments on the opening paren line. // violation: Multi-line call/signature must have each argument on its own line.
				3
		);
	}

	void method(int a, int b, int c) {
	}
}
// === end ===

// === case: shared_anon_class ===
class InputMultilineCallSharedAnonClassSliceViolation {
	void m() {
		method(
				new Runnable() {
					public void run() {
						step1();
					}
				}, other // violation: Multi-line call/signature must have each argument on its own line.
		);
	}

	void method(Runnable a, Object b) {
	}
}
// === end ===

// === case: shared_block_comment ===
class InputMultilineCallSharedLineBlockCommentSliceViolation {
	void m() {
		method(
				/* line1
				line2 */ first, other, // violation: Multi-line call/signature must have each argument on its own line.
				z
		);
	}

	void method(Object a, Object b, Object c) {
	}
}
// === end ===

// === case: shared_block_comment_url_separator_skip ===
// skip-reason: cannot reformat: this multi-line call shape is not supported yet
class InputMultilineCallSharedLineBlockCommentUrlSeparatorSkipSliceViolation {
	Object a, b, c;

	void m() {
		method(
				a,
				/* c1
				http://x */ b, c // violation: Multi-line call/signature must have each argument on its own line.
		);
	}

	void method(Object... args) {
	}
}
// === end ===

// === case: shared_comment_swallow ===
class InputMultilineCallSharedLineCommentSwallowSliceViolation {
	void m() {
		method(
				"a" // note
						+ "b", other, // violation: Multi-line call/signature must have each argument on its own line.
				z
		);
	}

	void method(Object a, Object b, Object c) {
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

// === case: shared_lambda_braceless_body ===
// imports: java.util.function.Consumer
class InputMultilineCallSharedLambdaBracelessBodySliceViolation {
	Object other;

	void a() {
	}

	void b() {
	}

	void m() {
		method(
				x -> {
					if (x)
						a();
					b();
				}, other // violation: Multi-line call/signature must have each argument on its own line.
		);
	}

	void method(Consumer<Boolean> c, Object a) {
	}
}
// === end ===

// === case: shared_last_arg_comment ===
class InputMultilineCallSharedLineLastArgCommentSliceViolation {
	void m() {
		method(
				1, 2, // violation: Multi-line call/signature must have each argument on its own line.
				3 // note
		);
	}

	void method(int a, int b, int c) {
	}
}
// === end ===

// === case: shared_leading_comment_after_comma ===
class InputMultilineCallSharedLeadingCommentAfterCommaSliceViolation {
	void m() {
		method(
				a, // note
				b, c // violation: Multi-line call/signature must have each argument on its own line.
		);
	}

	void method(Object a, Object b, Object c) {
	}
}
// === end ===

// === case: shared_multiline_arg ===
class InputMultilineCallSharedLineMultilineArgSliceViolation {
	void m() {
		method(
				"a"
						+ "b", other, // violation: Multi-line call/signature must have each argument on its own line.
				z
		);
	}

	void method(Object a, Object b, Object c) {
	}
}
// === end ===

// === case: shared_nested_generic_trailing ===
// imports: java.util.Map
class InputMultilineCallSharedLineNestedGenericTrailingSliceViolation {
	void m() {
		method(
				x, Map.of("k", 1), // violation: Multi-line call/signature must have each argument on its own line.
				z
		);
	}

	void method(Object a, Object b, Object c) {
	}
}
// === end ===

// === case: shared_over_120 ===
class InputMultilineCallSharedLineOver120SliceViolation {
	void m() {
		method(
				"xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx", other, // violation: Multi-line call/signature must have each argument on its own line.
				z
		);
	}

	void method(Object a, Object b, Object c) {
	}
}
// === end ===

// === case: shared_string_with_comma ===
class InputMultilineCallSharedLineStringCommaSliceViolation {
	void m() {
		method(
				"a, b", c, // violation: Multi-line call/signature must have each argument on its own line.
				d
		);
	}

	void method(Object a, Object b, Object c) {
	}
}
// === end ===

// === case: shared_text_block ===
class InputMultilineCallSharedLineTextBlockSliceViolation {
	void m() {
		method(
				"""
				txt""", other, // violation: Multi-line call/signature must have each argument on its own line.
				z
		);
	}

	void method(Object a, Object b, Object c) {
	}
}
// === end ===

// === case: shared_text_block_last_arg ===
class InputMultilineCallSharedLineTextBlockLastArgSliceViolation {
	void m() {
		method(
				other, z, // violation: Multi-line call/signature must have each argument on its own line.
				"""
				txt"""
		);
	}

	void method(Object a, Object b, Object c) {
	}
}
// === end ===

// === case: shared_text_block_middle_arg ===
class InputMultilineCallSharedLineTextBlockMiddleArgSliceViolation {
	void m() {
		method(
				other,
				"""
				txt""", z // violation: Multi-line call/signature must have each argument on its own line.
		);
	}

	void method(Object a, Object b, Object c) {
	}
}
// === end ===

// === case: shared_trailing_comment_middle_arg ===
class InputMultilineCallSharedLineTrailingCommentMiddleArgSliceViolation {
	void m() {
		method(
				a, b, // violation: Multi-line call/signature must have each argument on its own line.
				c // note
				, d
		);
	}

	void method(Object a, Object b, Object c, Object d) {
	}
}
// === end ===

// === case: shared_trailing_comment_nonlast_arg ===
class InputMultilineCallSharedLineTrailingCommentNonLastSliceViolation {
	void m() {
		method(
				a // note
				, b, c, // violation: Multi-line call/signature must have each argument on its own line.
				d
		);
	}

	void method(Object a, Object b, Object c, Object d) {
	}
}
// === end ===