package com.etk2000.checkstyle.inputs.multilinecallformatting;

// === case: text_block_paren_line_cast_sole ===
class InputMultilineCallTextBlockParenLineCastSoleSliceViolation {
	void m() {
		method((CharSequence) """
				text"""); // violation@opener: Multi-line call/signature must not have arguments on the opening paren line. // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}

	void method(Object a) {
	}
}
// === end ===

// === case: text_block_paren_line_closer_off_close_line ===
class InputMultilineCallTextBlockParenLineCloserOffCloseLineSliceViolation {
	void m() {
		method("""
				text""" // violation@opener: Multi-line call/signature must not have arguments on the opening paren line.
		);
	}

	void method(Object a) {
	}
}
// === end ===

// === case: text_block_paren_line_closer_off_close_line_tricky_content ===
class InputMultilineCallTextBlockParenLineCloserOffCloseLineTrickyContentSliceViolation {
	void m() {
		method("""
				don't (stop) http://x, y
				""" // violation@opener: Multi-line call/signature must not have arguments on the opening paren line.
		);
	}

	void method(Object a) {
	}
}
// === end ===

// === case: text_block_paren_line_concat_sole ===
class InputMultilineCallTextBlockParenLineConcatSoleSliceViolation {
	Object x;

	void m() {
		method("""
				text""" + x); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}

	void method(Object a) {
	}
}
// === end ===

// === case: text_block_paren_line_continuation_args_close_only ===
class InputMultilineCallTextBlockParenLineContinuationArgsCloseOnlySliceViolation {
	Object a;

	void m() {
		method(
				a, """
				text"""); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}

	void method(Object... args) {
	}
}
// === end ===

// === case: text_block_paren_line_first_arg_shared_close ===
class InputMultilineCallTextBlockParenLineFirstArgSharedCloseSliceViolation {
	Object b;

	void m() {
		method("""
				text""", b); // violation@opener: Multi-line call/signature must not have arguments on the opening paren line. // violation: Multi-line call/signature must have each argument on its own line. // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}

	void method(Object... args) {
	}
}
// === end ===

// === case: text_block_paren_line_first_arg_then_more ===
class InputMultilineCallTextBlockParenLineFirstArgThenMoreSliceViolation {
	Object b;

	void m() {
		method("""
				text""", // violation@opener: Multi-line call/signature must not have arguments on the opening paren line.
				b); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}

	void method(Object... args) {
	}
}
// === end ===

// === case: text_block_paren_line_formatted_after_arg ===
class InputMultilineCallTextBlockParenLineFormattedAfterArgSliceViolation {
	Object a, x;

	void m() {
		method(a, """
				text %s""".formatted(x)); // violation@opener: Multi-line call/signature must not have arguments on the opening paren line. // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}

	void method(Object... args) {
	}
}
// === end ===

// === case: text_block_paren_line_in_braceless_lambda_arg ===
class InputMultilineCallTextBlockParenLineInBracelessLambdaArgSliceViolation {
	void doThing(String s) {
	}

	void m() {
		method(() -> doThing("""
				text""")); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}

	void method(Runnable r) {
	}
}
// === end ===

// === case: text_block_paren_line_nested_outer_two_args ===
class InputMultilineCallTextBlockParenLineNestedOuterTwoArgsSliceViolation {
	Object a;

	void m() {
		method(a, String.valueOf("""
				text""")); // violation@opener: Multi-line call/signature must not have arguments on the opening paren line. // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}

	void method(Object... args) {
	}
}
// === end ===

// === case: text_block_paren_line_new_owner_closer_off_close_line ===
class InputMultilineCallTextBlockParenLineNewOwnerCloserOffCloseLineSliceViolation {
	Object m() {
		return new StringBuilder("""
				text""" // violation@opener: Multi-line call/signature must not have arguments on the opening paren line.
		);
	}
}
// === end ===

// === case: text_block_paren_line_opener_off_open_line ===
class InputMultilineCallTextBlockParenLineOpenerOffOpenLineSliceViolation {
	void m() {
		method(
				"""
				text"""); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}

	void method(Object a) {
	}
}
// === end ===

// === case: text_block_paren_line_opener_on_shared_continuation ===
class InputMultilineCallTextBlockParenLineOpenerOnSharedContinuationSliceViolation {
	Object a, b;

	void m() {
		method(a, // violation: Multi-line call/signature must not have arguments on the opening paren line.
				b, """
				text"""); // violation@opener: Multi-line call/signature must have each argument on its own line. // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}

	void method(Object... args) {
	}
}
// === end ===

// === case: text_block_paren_line_parenthesized_sole ===
class InputMultilineCallTextBlockParenLineParenthesizedSoleSliceViolation {
	void m() {
		method(("""
				text""")); // violation@opener: Multi-line call/signature must not have arguments on the opening paren line. // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}

	void method(Object a) {
	}
}
// === end ===

// === case: text_block_paren_line_super_owner_closer_off_close_line ===
class InputMultilineCallTextBlockParenLineSuperOwnerCloserOffCloseLineSliceViolation {
	static class Failure extends Exception {
		Failure() {
			super("""
					text""" // violation@opener: Multi-line call/signature must not have arguments on the opening paren line.
			);
		}
	}
}
// === end ===

// === case: text_block_paren_line_trailing_closer_off_close_line ===
class InputMultilineCallTextBlockParenLineTrailingCloserOffCloseLineSliceViolation {
	Object a;

	void m() {
		method(a, """
				text""" // violation@opener: Multi-line call/signature must not have arguments on the opening paren line.
		);
	}

	void method(Object... args) {
	}
}
// === end ===

// === case: text_block_paren_line_two_text_blocks ===
class InputMultilineCallTextBlockParenLineTwoTextBlocksSliceViolation {
	void m() {
		method("""
				a""", // violation@opener: Multi-line call/signature must not have arguments on the opening paren line.
				"""
				b"""); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}

	void method(Object... args) {
	}
}
// === end ===

// === case: text_block_stacked_closer_misaligned_over_120 ===
class InputMultilineCallTextBlockStackedCloserMisalignedOver120SliceViolation {
	void m() {
		stage.addActor(new Dialog(
				"""
					aaa
				bbb
				""",
				"bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb"
			).fadeIn()); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}
}
// === end ===