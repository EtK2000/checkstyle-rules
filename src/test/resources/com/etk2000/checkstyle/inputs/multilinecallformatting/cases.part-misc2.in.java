package com.etk2000.checkstyle.inputs.multilinecallformatting;

// === case: method_chain_after_closing ===
class InputMultilineCallMethodChainAfterClosingSliceViolation {
	void bar() {
	}

	InputMultilineCallMethodChainAfterClosingSliceViolation foo(int a, int b) {
		return this;
	}

	void m() {
		foo(
				1, 2).bar(); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}
}
// === end ===

// === case: method_first_arg_on_opening ===
class InputMultilineCallOpeningMethodFirstArgOnOpeningSliceViolation {
	void m() {
		method(1, // violation: Multi-line call/signature must not have arguments on the opening paren line.
				2
		);
	}

	void method(int a, int b) {
	}
}
// === end ===

// === case: method_three_on_one_line ===
class InputMultilineCallSharedLineThreeOnOneLineSliceViolation {
	void m() {
		method(
				1, 2, 3, // violation: Multi-line call/signature must have each argument on its own line. // violation: Multi-line call/signature must have each argument on its own line.
				4
		);
	}

	void method(int a, int b, int c, int d) {
	}
}
// === end ===

// === case: method_two_args_on_closing ===
class InputMultilineCallClosingMethodTwoArgsOnClosingSliceViolation {
	void m() {
		method(
				1, 2); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}

	void method(int a, int b) {
	}
}
// === end ===

// === case: nested_stack_multiline_over_120 ===
class InputMultilineCallNestedStackMultilineOver120SliceViolation {
	Object arg;

	void m() {
		method(
				"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa",
				other(
						arg
		)); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}

	void method(Object a, Object b) {
	}

	Object other(Object... args) {
		return args[0];
	}
}
// === end ===

// === case: nested_stack_over_120 ===
class InputMultilineCallNestedStackOver120SliceViolation {
	Object arg;

	void m() {
		method(
				"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa",
				other(arg)); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}

	void method(Object a, Object b) {
	}

	Object other(Object... args) {
		return args[0];
	}
}
// === end ===

// === case: new_foo_first_two_sharing ===
class InputMultilineCallSharedLineNewFooSliceViolation {
	static class Foo {
		Foo(int a, int b, int c) {
		}
	}

	void m() {
		new Foo(
				1, 2, // violation: Multi-line call/signature must have each argument on its own line.
				3
		);
	}
}
// === end ===

// === case: non_special_two_arg_inline_lambda ===
// imports: java.util.function.Consumer
class InputMultilineCallNonSpecialTwoArgInlineLambdaSliceViolation {
	void m() {
		store("k", x -> { // violation: Multi-line call/signature must not have arguments on the opening paren line.
			System.out.println(x);
		}); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}

	void store(Object a, Consumer<Integer> c) {
	}
}
// === end ===

// === case: nonspecial_receiver_of_sharing ===
class InputMultilineCallSharedLineNonSpecialOfSliceViolation {
	Object obj;

	void m() {
		obj.of(
				1, 2, // violation: Multi-line call/signature must have each argument on its own line.
				3
		);
	}
}
// === end ===

// === case: open_close_over_120_supplementary ===
class InputMultilineCallOpenCloseOver120SupplementarySliceViolation {
	void m() {
		method("𐐀aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", // violation: Multi-line call/signature must not have arguments on the opening paren line.
				2); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}

	void method(Object a, int b) {
	}
}
// === end ===

// === case: opening_collapse_comment_fallback ===
class InputMultilineCallOpeningCollapseCommentFallbackSliceViolation {
	void m() {
		method(1, // violation: Multi-line call/signature must not have arguments on the opening paren line.
				2 // trailing note
		);
	}

	void method(int a, int b) {
	}
}
// === end ===

// === case: opening_collapse_over_120 ===
class InputMultilineCallOpeningCollapseOver120SliceViolation {
	void m() {
		method("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", // violation: Multi-line call/signature must not have arguments on the opening paren line.
				2
		);
	}

	void method(Object a, int b) {
	}
}
// === end ===

// === case: opening_collapse_textblock_fallback ===
class InputMultilineCallOpeningCollapseTextblockFallbackSliceViolation {
	void m() {
		method(1, // violation: Multi-line call/signature must not have arguments on the opening paren line.
				"""
				hello
				"""
		);
	}

	void method(int a, Object b) {
	}
}
// === end ===

// === case: opening_line_after_block_comment_stacked_closer_over_120 ===
class InputMultilineCallOpeningLineAfterBlockCommentStackedCloserOver120SliceViolation {
	void m() {
		/* note
	 */ foo(new Dialog(
				"aaa",
				"bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb"
	).fadeIn()); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}
}
// === end ===

// === case: operator_after_stacked_closer ===
class InputMultilineCallOperatorAfterStackedCloserSliceViolation {
	void m() {
		check(map.get(
				key
		) != null); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}
}
// === end ===

// === case: println_first_arg_on_opening ===
class InputMultilineCallOpeningPrintlnFirstArgOnOpeningSliceViolation {
	void m() {
		System.out.println(1, // violation: Multi-line call/signature must not have arguments on the opening paren line.
				2,
				3
		);
	}
}
// === end ===

// === case: println_three_args_on_closing ===
class InputMultilineCallClosingPrintlnThreeArgsOnClosingSliceViolation {
	void m() {
		System.out.println(
				1,
				2,
				3); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}
}
// === end ===

// === case: resource_id_braceless_lambda_on_body_line ===
// imports: java.util.function.Consumer
class InputMultilineCallResourceIdBracelessLambdaOnBodyLineSliceViolation {
	void m() {
		method(R.string.ok, v ->
				System.out.println(v)); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}

	void method(Object a, Consumer<Integer> c) {
	}
}
// === end ===

// === case: resource_id_braceless_lambda_stacked_closer_misaligned ===
class InputMultilineCallResourceIdBracelessLambdaStackedCloserMisalignedSliceViolation {
	void m() {
		method(R.id.button, v -> consume(
				v,
				v
			)); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}
}
// === end ===

// === case: resource_id_constructor_stacked_closer_misaligned ===
class InputMultilineCallResourceIdConstructorStackedCloserMisalignedSliceViolation {
	void m() {
		method(R.id.button, new Dialog(
				"aaa",
				"bbb"
			)); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}
}
// === end ===

// === case: resource_id_lambda_not_on_closing ===
// imports: java.util.function.Consumer
class InputMultilineCallResourceIdLambdaNotOnClosingSliceViolation {
	void m() {
		method(R.string.ok, x -> {
			System.out.println(x);
		}
		); // violation: Inline block argument's closing brace/paren must be on the closing paren line.
	}

	void method(Object a, Consumer<Integer> c) {
	}
}
// === end ===

// === case: resource_id_lambda_not_on_opening ===
// imports: java.util.function.Consumer
class InputMultilineCallResourceIdLambdaNotOnOpeningSliceViolation {
	void m() {
		method( // violation: Inline block argument must start on the opening paren line.
				R.string.ok, x -> {
					System.out.println(x);
				}
		); // violation: Inline block argument's closing brace/paren must be on the closing paren line.
	}

	void method(Object a, Consumer<Integer> c) {
	}
}
// === end ===

// === case: resource_id_stacked_closing_not_stacked ===
class InputMultilineCallMethodCallResourceIdStackedClosingNotStackedSliceViolation {
	Object arg;

	void m() {
		method(R.string.ok, other(
						arg
				)
		); // violation: Inline block argument's closing brace/paren must be on the closing paren line.
	}

	void method(Object a, Object b) {
	}

	Object other(Object... args) {
		return args[0];
	}
}
// === end ===

// === case: resource_id_standard_closing_stacked ===
class InputMultilineCallMethodCallResourceIdStandardClosingStackedSliceViolation {
	Object arg;

	void m() {
		method(
				R.string.ok,
				other(
						arg
		)); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}

	void method(Object a, Object b) {
	}

	Object other(Object... args) {
		return args[0];
	}
}
// === end ===

// === case: resource_id_unstacked_closing_not_stacked ===
class InputMultilineCallMethodCallResourceIdUnstackedClosingNotStackedSliceViolation {
	Object arg;

	void m() {
		method(R.string.ok, // violation: Multi-line call/signature must not have arguments on the opening paren line.
				other(
						arg
				)
		);
	}

	void method(Object a, Object b) {
	}

	Object other(Object... args) {
		return args[0];
	}
}
// === end ===

// === case: resource_id_unstacked_closing_stacked ===
class InputMultilineCallMethodCallResourceIdUnstackedClosingStackedSliceViolation {
	Object arg;

	void m() {
		method(R.string.ok, // violation: Multi-line call/signature must not have arguments on the opening paren line.
				other(
						arg
				)); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}

	void method(Object a, Object b) {
	}

	Object other(Object... args) {
		return args[0];
	}
}
// === end ===

// === case: stacked_calls_closing_not_stacked ===
class InputMultilineCallMethodCallStackedCallsClosingNotStackedSliceViolation {
	Object arg;

	void m() {
		method(other(
						arg
				)
		); // violation: Inline block argument's closing brace/paren must be on the closing paren line.
	}

	void method(Object a) {
	}

	Object other(Object... args) {
		return args[0];
	}
}
// === end ===

// === case: stacked_closer_misaligned_over_120_trailing_comment ===
class InputMultilineCallStackedCloserMisalignedOver120TrailingCommentSliceViolation {
	void m() {
		stage.addActor(new Dialog(
				"aaa",
				"bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb"
			).fadeIn()); // note // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}
}
// === end ===

// === case: stream_constructor_stacked_closer_at_statement_indent ===
class InputMultilineCallStreamConstructorStackedCloserAtStatementIndentSliceViolation {
	Object m(Group root) {
		return root.getChildren().stream()
				.flatMap(new Wrapper(
						root,
						root
		)); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}
}
// === end ===

// === case: super_closing ===
class InputMultilineCallSuperClosingSliceViolation {
	static class Base {
		Base(int a, int b, int c) {}
	}

	static class Inner extends Base {
		Inner() {
			super(
					1,
					2,
					3); // violation: Multi-line call/signature must not have arguments on the closing paren line.
		}
	}
}
// === end ===

// === case: super_opening ===
class InputMultilineCallSuperOpeningSliceViolation {
	static class Base {
		Base(int a, int b, int c) {}
	}

	static class Inner extends Base {
		Inner() {
			super(1, // violation: Multi-line call/signature must not have arguments on the opening paren line.
					2,
					3
			);
		}
	}
}
// === end ===

// === case: super_over_120 ===
class InputMultilineCallSuperOver120SliceViolation {
	static class Base {
		Base(Object a, int b, int c) {}
	}

	static class Inner extends Base {
		Inner() {
			super("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", // violation: Multi-line call/signature must not have arguments on the opening paren line.
					2,
					3
			);
		}
	}
}
// === end ===

// === case: super_parenthesized_outer_open_close ===
class InputMultilineCallSuperParenthesizedOuterOpenCloseSliceViolation {
	class Base {
		Base(int a, int b) {}
	}

	static class Inner extends Base {
		Inner(InputMultilineCallSuperParenthesizedOuterOpenCloseSliceViolation outer) {
			(outer).super(1, // violation: Multi-line call/signature must not have arguments on the opening paren line.
					2); // violation: Multi-line call/signature must not have arguments on the closing paren line.
		}
	}
}
// === end ===

// === case: super_parenthesized_outer_shared_line ===
class InputMultilineCallSuperParenthesizedOuterSharedLineSliceViolation {
	class Base {
		Base(int a, int b, int c) {}
	}

	static class Inner extends Base {
		Inner(InputMultilineCallSuperParenthesizedOuterSharedLineSliceViolation outer) {
			(outer).super(
					1, 2, // violation: Multi-line call/signature must have each argument on its own line.
					3
			);
		}
	}
}
// === end ===

// === case: super_parenthesized_outer_ternary_not_on_opening ===
class InputMultilineCallSuperParenthesizedOuterTernaryNotOnOpeningSliceViolation {
	class Base {
		Base(int a) {}
	}

	static class Inner extends Base {
		Inner(InputMultilineCallSuperParenthesizedOuterTernaryNotOnOpeningSliceViolation outer, boolean flag) {
			(outer).super( // violation: Ternary argument's condition must be on the opening paren line.
					flag
							? 1
							: 2
			);
		}
	}
}
// === end ===

// === case: super_shared_line ===
class InputMultilineCallSuperSharedLineSliceViolation {
	static class Base {
		Base(int a, int b, int c) {}
	}

	static class Inner extends Base {
		Inner() {
			super(
					1, 2, // violation: Multi-line call/signature must have each argument on its own line.
					3
			);
		}
	}
}
// === end ===

// === case: this_braceless_lambda_on_body_line ===
// imports: java.util.function.Consumer
class InputMultilineCallThisBracelessLambdaOnBodyLineSliceViolation {
	void m() {
		method(this, v ->
				System.out.println(v)); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}

	void method(Object a, Consumer<Integer> c) {
	}
}
// === end ===

// === case: this_chained_constructor_stacked_closer_misaligned ===
class InputMultilineCallThisChainedConstructorStackedCloserMisalignedSliceViolation {
	void m() {
		method(this, new Dialog(
				"aaa",
				"bbb"
			).fadeIn()); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}
}
// === end ===

// === case: this_chained_constructor_stacked_closer_misaligned_over_120 ===
class InputMultilineCallThisChainedConstructorStackedCloserMisalignedOver120SliceViolation {
	void m() {
		method(this, new Dialog(
				"aaa",
				"bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb"
			).fadeIn()); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}
}
// === end ===

// === case: this_constructor_stacked_closer_misaligned ===
class InputMultilineCallThisConstructorStackedCloserMisalignedSliceViolation {
	void m() {
		method(this, new Dialog(
				"aaa",
				"bbb"
			)); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}
}
// === end ===

// === case: this_lambda_not_on_closing ===
// imports: java.util.function.Consumer
class InputMultilineCallThisLambdaNotOnClosingSliceViolation {
	void m() {
		method(this, x -> {
			System.out.println(x);
		}
		); // violation: Inline block argument's closing brace/paren must be on the closing paren line.
	}

	void method(Object a, Consumer<Integer> c) {
	}
}
// === end ===

// === case: this_lambda_not_on_opening ===
// imports: java.util.function.Consumer
class InputMultilineCallThisLambdaNotOnOpeningSliceViolation {
	void m() {
		method( // violation: Inline block argument must start on the opening paren line.
				this, x -> {
					System.out.println(x);
				}
		); // violation: Inline block argument's closing brace/paren must be on the closing paren line.
	}

	void method(Object a, Consumer<Integer> c) {
	}
}
// === end ===

// === case: this_stacked_calls_closing_not_stacked ===
class InputMultilineCallMethodCallThisStackedCallsClosingNotStackedSliceViolation {
	Object arg;

	void m() {
		method(this, other(
						arg
				)
		); // violation: Inline block argument's closing brace/paren must be on the closing paren line.
	}

	void method(Object a, Object b) {
	}

	Object other(Object... args) {
		return args[0];
	}
}
// === end ===

// === case: this_standard_closing_stacked ===
class InputMultilineCallMethodCallThisStandardClosingStackedSliceViolation {
	Object arg;

	void m() {
		method(
				this,
				other(
						arg
		)); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}

	void method(Object a, Object b) {
	}

	Object other(Object... args) {
		return args[0];
	}
}
// === end ===

// === case: this_unstacked_calls_closing_not_stacked ===
class InputMultilineCallMethodCallThisUnstackedCallsClosingNotStackedSliceViolation {
	Object arg;

	void m() {
		method(this, // violation: Multi-line call/signature must not have arguments on the opening paren line.
				other(
						arg
				)
		);
	}

	void method(Object a, Object b) {
	}

	Object other(Object... args) {
		return args[0];
	}
}
// === end ===

// === case: this_unstacked_calls_closing_stacked ===
class InputMultilineCallMethodCallThisUnstackedCallsClosingStackedSliceViolation {
	Object arg;

	void m() {
		method(this, // violation: Multi-line call/signature must not have arguments on the opening paren line.
				other(
						arg
				)); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}

	void method(Object a, Object b) {
	}

	Object other(Object... args) {
		return args[0];
	}
}
// === end ===

// === case: triple_stacked_closer_constructor_misaligned ===
// imports: java.util.ArrayList
class InputMultilineCallTripleStackedCloserConstructorMisalignedSliceViolation {
	void m() {
		method(new ArrayList<>(wrap(
				1, 2, 3
			))); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}
}
// === end ===

// === case: unstacked_calls_closing_stacked ===
class InputMultilineCallMethodCallUnstackedCallsClosingStackedSliceViolation {
	Object arg;

	void m() {
		method(
				other(
						arg
				)); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}

	void method(Object a) {
	}

	Object other(Object... args) {
		return args[0];
	}
}
// === end ===