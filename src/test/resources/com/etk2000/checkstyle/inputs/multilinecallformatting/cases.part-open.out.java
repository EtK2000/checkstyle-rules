package com.etk2000.checkstyle.inputs.multilinecallformatting;

// === case: open_close_android_resource_id_first_arg ===
class InputMultilineCallOpenCloseAndroidResourceIdFirstArgSliceViolation {
	Object arg;

	void m() {
		method(android.R.string.ok, other(arg));
	}

	void method(Object a, Object b) {
	}

	Object other(Object... args) {
		return args[0];
	}
}
// === end ===

// === case: open_close_annotated_param ===
class InputMultilineCallOpenCloseAnnotatedParamSliceViolation {
	void m(@SuppressWarnings("unused") int a, int b) {
	}
}
// === end ===

// === case: open_close_anon_class_last_arg ===
class InputMultilineCallOpenCloseAnonClassLastArgSliceViolation {
	void m() {
		method(
				"k",
				new Runnable() {
					@Override
					public void run() {
						step();
					}
				}
		);
	}

	void method(Object a, Runnable b) {
	}

	void step() {
	}
}
// === end ===

// === case: open_close_anon_class_override_braceless_body ===
class InputMultilineCallOpenCloseAnonClassOverrideBracelessBodySliceViolation {
	boolean ready;

	void m() {
		method(
				"k",
				new Runnable() {
					@Override
					public void run() {
						if (ready)
							step();
					}
				}
		);
	}

	void method(Object a, Runnable b) {
	}

	void step() {
	}
}
// === end ===

// === case: open_close_anon_class_owner_ctor_args ===
class InputMultilineCallOpenCloseAnonClassOwnerCtorArgsSliceViolation {
	abstract static class Base {
		Base(int a, int b) {
		}

		abstract void run();
	}

	Base m() {
		return new Base(1, 2) {
			@Override
			void run() {
			}
		};
	}
}
// === end ===

// === case: open_close_array_initializer_last_arg ===
class InputMultilineCallOpenCloseArrayInitializerLastArgSliceViolation {
	Object a;

	void m() {
		method(a, new int[] { 1, 2 });
	}

	void method(Object a, int[] b) {
	}
}
// === end ===

// === case: open_close_block_comment_last_arg ===
class InputMultilineCallOpenCloseBlockCommentLastArgSliceViolation {
	Object a, b;

	void m() {
		method(
				a,
				/* c1
				c2 */ b
		);
	}

	void method(Object a, Object b) {
	}
}
// === end ===

// === case: open_close_block_comment_middle_arg ===
class InputMultilineCallOpenCloseBlockCommentMiddleArgSliceViolation {
	Object a, b, c;

	void m() {
		method(
				a,
				/* c1
				c2 */ b,
				c
		);
	}

	void method(Object... args) {
	}
}
// === end ===

// === case: open_close_block_comment_url_separator_skip ===
// skip-reason: cannot re-lay-out the argument list: a text block or block comment hides where an argument's separator goes
class InputMultilineCallOpenCloseBlockCommentUrlSeparatorSkipSliceViolation {
	Object a, b, c;

	void m() {
		method(a,
				/* c1
				http://x */ b,
				c);
	}

	void method(Object... args) {
	}
}
// === end ===

// === case: open_close_block_comment_with_parens_collapse ===
class InputMultilineCallOpenCloseBlockCommentWithParensCollapseSliceViolation {
	Object a, b;

	void m() {
		method(a, /* (x, y) */ b);
	}

	void method(Object a, Object b) {
	}
}
// === end ===

// === case: open_close_boundary_leading_operator_closing_only ===
class InputMultilineCallOpenCloseBoundaryLeadingOperatorClosingOnlySliceViolation {
	int a, b;

	void m() {
		method(a + b);
	}

	void method(int a) {
	}
}
// === end ===

// === case: open_close_chain_after_close_collapse ===
class InputMultilineCallOpenCloseChainAfterCloseCollapseSliceViolation {
	void bar() {
	}

	InputMultilineCallOpenCloseChainAfterCloseCollapseSliceViolation foo(int a, int b) {
		return this;
	}

	void m() {
		foo(1, 2).bar();
	}
}
// === end ===

// === case: open_close_chain_after_close_multiline ===
// imports: java.util.function.Consumer
class InputMultilineCallOpenCloseChainAfterCloseMultilineSliceViolation {
	void m() {
		store(
				"k",
				x -> {
					System.out.println(x);
				}
		).run();
	}

	Runnable store(Object a, Consumer<Integer> c) {
		return null;
	}
}
// === end ===

// === case: open_close_chained_receiver ===
class InputMultilineCallOpenCloseChainedReceiverSliceViolation {
	InputMultilineCallOpenCloseChainedReceiverSliceViolation builder() {
		return this;
	}

	void m() {
		builder().with(1, 2);
	}

	void with(int a, int b) {
	}
}
// === end ===

// === case: open_close_char_literal_and_string_on_close_line ===
class InputMultilineCallOpenCloseCharLiteralAndStringOnCloseLineSliceViolation {
	void m() {
		method(',', "x) // y");
	}

	void method(char a, String b) {
	}
}
// === end ===

// === case: open_close_comment_after_head_comma ===
class InputMultilineCallOpenCloseCommentAfterHeadCommaSliceViolation {
	Object a, b;

	void m() {
		method(
				a, // see f(x, y)
				b
		);
	}

	void method(Object a, Object b) {
	}
}
// === end ===

// === case: open_close_comment_mid_final_arg ===
class InputMultilineCallOpenCloseCommentMidFinalArgSliceViolation {
	Object a;

	void m() {
		method(
				a,
				"x" // note
				+ "y"
		);
	}

	void method(Object a, String b) {
	}
}
// === end ===

// === case: open_close_comment_mid_nonfinal_arg ===
class InputMultilineCallOpenCloseCommentMidNonfinalArgSliceViolation {
	Object a, c;

	void m() {
		method(
				a,
				"x" // note
				+ "y",
				c
		);
	}

	void method(Object... args) {
	}
}
// === end ===

// === case: open_close_comment_on_close_line_collapse ===
class InputMultilineCallOpenCloseCommentOnCloseLineCollapseSliceViolation {
	Object a, b;

	void m() {
		method(a, b); // note
	}

	void method(Object a, Object b) {
	}
}
// === end ===

// === case: open_close_comment_on_close_line_multiline ===
class InputMultilineCallOpenCloseCommentOnCloseLineMultilineSliceViolation {
	Object a, b;

	void m() {
		method(
				a, // see f(x, y)
				b
		); // tail
	}

	void method(Object a, Object b) {
	}
}
// === end ===

// === case: open_close_comment_own_line_before_braced_lambda ===
// imports: java.util.function.Consumer
class InputMultilineCallOpenCloseCommentOwnLineBeforeBracedLambdaSliceViolation {
	Object a;

	void m() {
		store(
				a, // note
				x -> {
					System.out.println(x);
				}
		);
	}

	void store(Object a, Consumer<Integer> c) {
	}
}
// === end ===

// === case: open_close_constructor ===
class InputMultilineCallOpenCloseConstructorSliceViolation {
	static class Foo {
		Foo(int a, int b) {
		}
	}

	Object m() {
		return new Foo(1, 2);
	}
}
// === end ===

// === case: open_close_ctor_def ===
class InputMultilineCallOpenCloseCtorDefSliceViolation {
	InputMultilineCallOpenCloseCtorDefSliceViolation(int a, int b) {
	}
}
// === end ===

// === case: open_close_exactly_120 ===
class InputMultilineCallOpenCloseExactly120SliceViolation {
	void m() {
		method("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", 2);
	}

	void method(Object a, int b) {
	}
}
// === end ===

// === case: open_close_formatted_text_block_receiver_and_argument ===
class InputMultilineCallOpenCloseFormattedTextBlockReceiverAndArgumentSliceViolation {
	String m(String table) {
		return """
				SELECT %s
				""".formatted(
						table,
						"""
				SELECT *
					FROM t
				"""
				);
	}
}
// === end ===

// === case: open_close_lambda_body_braceless_and_continuations ===
// imports: java.util.List
// imports: java.util.function.Supplier
class InputMultilineCallOpenCloseLambdaBodyBracelessAndContinuationsSliceViolation {
	boolean p, q, x, y;
	int first, second;
	List<Integer> l;

	void a() {
	}

	void b() {
	}

	void c(int i) {
	}

	void d() {
	}

	void foo(String s, int n, Supplier<Boolean> supplier) {
	}

	void m() {
		foo(
				"aaa",
				1,
				() -> {
					if (x)
						a();
					else
						b();
					for (var i : l)
						c(i);
					while (y)
						d();
					final var z = x
							? 1
							: 2;
					final var w = first
							+ second;
					use(z, w);
					return p
							&& q;
				}
		);
	}

	void use(int z, int w) {
	}
}
// === end ===

// === case: open_close_lambda_body_colon_switch ===
class InputMultilineCallOpenCloseLambdaBodyColonSwitchSliceViolation {
	int k;

	void a() {
	}

	void b() {
	}

	void c() {
	}

	void d() {
	}

	void m() {
		store(
				"k",
				() -> {
					switch (k) {
						case 1:
							a();
						case 2:
							b();
							break;

						default:
							c();
							d();
					}
				}
		);
	}

	void store(Object a, Runnable r) {
	}
}
// === end ===

// === case: open_close_lambda_body_do_while_tiers ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputMultilineCallOpenCloseLambdaBodyDoWhileTiersSliceViolation {
	final List<Object> list = new ArrayList<>();
	int n;

	void m() {
		store(
				"k",
				() -> {
					do --n;
					while (n > 0);
					do
						list.subList(0, 1).clear();
					while (list.size() > n);
				}
		);
	}

	void store(Object a, Runnable r) {
	}
}
// === end ===

// === case: open_close_lambda_body_text_block_then_statement ===
class InputMultilineCallOpenCloseLambdaBodyTextBlockThenStatementSliceViolation {
	void m() {
		store(
				"k",
				() -> {
					final var s = """
					if (y)
					""";
					use(s);
				}
		);
	}

	void store(Object a, Runnable r) {
	}

	void use(String s) {
	}
}
// === end ===

// === case: open_close_method_def ===
class InputMultilineCallOpenCloseMethodDefSliceViolation {
	void m(int a, int b) {
	}
}
// === end ===

// === case: open_close_method_def_generic_param ===
// imports: java.util.Map
class InputMultilineCallOpenCloseMethodDefGenericParamSliceViolation {
	void m(Map<String, Integer> a, int b) {
	}
}
// === end ===

// === case: open_close_method_def_over_120 ===
class InputMultilineCallOpenCloseMethodDefOver120SliceViolation {
	void mmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmm(
			int a,
			int b
	) {
	}
}
// === end ===

// === case: open_close_nested_both_owners_collapse ===
class InputMultilineCallOpenCloseNestedBothOwnersCollapseSliceViolation {
	Object a, b, x;

	void m() {
		method(x, other(a, b));
	}

	void method(Object a, Object b) {
	}

	Object other(Object a, Object b) {
		return a;
	}
}
// === end ===

// === case: open_close_nested_both_owners_over_120 ===
class InputMultilineCallOpenCloseNestedBothOwnersOver120SliceViolation {
	Object a, b;

	void m() {
		method(
				"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa",
				other(a, b)
		);
	}

	void method(Object a, Object b) {
	}

	Object other(Object a, Object b) {
		return a;
	}
}
// === end ===

// === case: open_close_nested_inner_braced_lambda ===
// imports: java.util.function.Consumer
class InputMultilineCallOpenCloseNestedInnerBracedLambdaSliceViolation {
	Object a, x;

	void m() {
		method(
				x,
				other(
						a,
						y -> {
							System.out.println(y);
						}
				)
		);
	}

	void method(Object a, Object b) {
	}

	Object other(Object a, Consumer<Integer> c) {
		return a;
	}
}
// === end ===

// === case: open_close_nested_inner_closing_only ===
class InputMultilineCallOpenCloseNestedInnerClosingOnlySliceViolation {
	Object a, b;

	void m() {
		method(a, other(b));
	}

	void method(Object a, Object b) {
	}

	Object other(Object a) {
		return a;
	}
}
// === end ===

// === case: open_close_nested_inner_outer_clean ===
class InputMultilineCallOpenCloseNestedInnerOuterCleanSliceViolation {
	Object a, b;

	Object foo(Object a, Object b) {
		return a;
	}

	void m() {
		outer(foo(a, b));
	}

	void outer(Object a) {
	}
}
// === end ===

// === case: open_close_nested_inner_outer_shared ===
class InputMultilineCallOpenCloseNestedInnerOuterSharedSliceViolation {
	Object a, b, c;

	void m() {
		method(other(a, b), c);
	}

	void method(Object a, Object b) {
	}

	Object other(Object a, Object b) {
		return a;
	}
}
// === end ===

// === case: open_close_nested_inner_shared_line ===
class InputMultilineCallOpenCloseNestedInnerSharedLineSliceViolation {
	Object a, b, c, d;

	void m() {
		method(a, other(b, c, d));
	}

	void method(Object a, Object b) {
	}

	Object other(Object... args) {
		return args[0];
	}
}
// === end ===

// === case: open_close_nested_inside_lambda_body ===
// imports: java.util.function.Consumer
class InputMultilineCallOpenCloseNestedInsideLambdaBodySliceViolation {
	Object a, b;

	void foo(Object a, Object b) {
	}

	void m() {
		store(
				"k",
				x -> {
					foo(a, b);
				}
		);
	}

	void store(Object a, Consumer<Integer> c) {
	}
}
// === end ===

// === case: open_close_nested_lambda_braced_for_braceless_if ===
// imports: java.util.List
// imports: java.util.concurrent.atomic.AtomicReference
class InputMultilineCallOpenCloseNestedLambdaBracedForBracelessIfSliceViolation {
	final AtomicReference<Object> consentTask = new AtomicReference<>();
	List<List<Object>> listeners;

	void m() {
		store(
				"k",
				() -> {
					listeners.forEach(listener -> {
						for (var activity : listener) {
							if (activity instanceof String)
								consentTask.set(activity);
						}
					});
				}
		);
	}

	void store(Object a, Runnable r) {
	}
}
// === end ===

// === case: open_close_one_line_braced_lambda_collapses ===
// imports: java.util.function.Consumer
class InputMultilineCallOpenCloseOneLineBracedLambdaCollapsesSliceViolation {
	void m() {
		store(x -> { use(x); }, "k");
	}

	void store(Consumer<Integer> c, Object a) {
	}

	void use(Object a) {
	}
}
// === end ===

// === case: open_close_over_120 ===
class InputMultilineCallOpenCloseOver120SliceViolation {
	void m() {
		method(
				"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa",
				2
		);
	}

	void method(Object a, int b) {
	}
}
// === end ===

// === case: open_close_receiver_on_continuation_line ===
class InputMultilineCallOpenCloseReceiverOnContinuationLineSliceViolation {
	InputMultilineCallOpenCloseReceiverOnContinuationLineSliceViolation builder() {
		return this;
	}

	void m() {
		builder()
				.with(1, 2);
	}

	void with(int a, int b) {
	}
}
// === end ===

// === case: open_close_single_arg_cast ===
class InputMultilineCallOpenCloseSingleArgCastSliceViolation {
	long big;

	void m() {
		method((int) big);
	}

	void method(int a) {
	}
}
// === end ===

// === case: open_close_single_arg_negation ===
class InputMultilineCallOpenCloseSingleArgNegationSliceViolation {
	int a, b;

	void m() {
		method(!(a > b));
	}

	void method(boolean a) {
	}
}
// === end ===

// === case: open_close_single_arg_parenthesized ===
class InputMultilineCallOpenCloseSingleArgParenthesizedSliceViolation {
	int a, b;

	void m() {
		method((a + b));
	}

	void method(int a) {
	}
}
// === end ===

// === case: open_close_single_arg_trailing_operator ===
class InputMultilineCallOpenCloseSingleArgTrailingOperatorSliceViolation {
	int a, b;

	void m() {
		method(a + b);
	}

	void method(int a) {
	}
}
// === end ===

// === case: open_close_string_literal_structural_chars ===
class InputMultilineCallOpenCloseStringLiteralStructuralCharsSliceViolation {
	void m() {
		method("a(b,c)//d/*e", ')');
	}

	void method(String a, char b) {
	}
}
// === end ===

// === case: open_close_super_ctor ===
class InputMultilineCallOpenCloseSuperCtorSliceViolation {
	static class Base {
		Base(int a, int b, int c) {
		}
	}

	static class Inner extends Base {
		Inner() {
			super(1, 2, 3);
		}
	}
}
// === end ===

// === case: open_close_switch_expression_colon_fall_through_last_arg ===
class InputMultilineCallOpenCloseSwitchExpressionColonFallThroughLastArgSliceViolation {
	int k;
	Object a;

	void log() {
	}

	void m() {
		method(
				a,
				switch (k) {
					case 1:
						log();
					case 2:
						yield "x";
					default:
						yield "y";
				}
		);
	}

	void method(Object a, String b) {
	}
}
// === end ===

// === case: open_close_switch_expression_last_arg ===
class InputMultilineCallOpenCloseSwitchExpressionLastArgSliceViolation {
	int k;
	Object a;

	void m() {
		method(
				a,
				switch (k) {
					case 1 -> "x";
					default -> "y";
				}
		);
	}

	void method(Object a, String b) {
	}
}
// === end ===

// === case: open_close_ternary_multiline_last_arg ===
class InputMultilineCallOpenCloseTernaryMultilineLastArgSliceViolation {
	boolean flag;
	Object a;

	void m() {
		method(a, flag ? "x" : "y");
	}

	void method(Object a, String b) {
	}
}
// === end ===

// === case: open_close_text_block_delimiter_comment_skip ===
// skip-reason: cannot re-lay-out the argument list: a text block or block comment hides where an argument's separator goes
class InputMultilineCallOpenCloseTextBlockDelimiterCommentSkipSliceViolation {
	Object a, b;

	void m() {
		method(a,
				"""
				text""" // note
				, b);
	}

	void method(Object... args) {
	}
}
// === end ===

// === case: open_close_text_block_last_arg ===
class InputMultilineCallOpenCloseTextBlockLastArgSliceViolation {
	Object a;

	void m() {
		method(
				a,
				"""
				hello
				"""
		);
	}

	void method(Object a, String b) {
	}
}
// === end ===

// === case: open_close_text_block_middle_arg ===
class InputMultilineCallOpenCloseTextBlockMiddleArgSliceViolation {
	Object a, b;

	void m() {
		method(
				a,
				"""
				text""",
				b
		);
	}

	void method(Object... args) {
	}
}
// === end ===

// === case: open_close_two_args_collapse ===
class InputMultilineCallOpenCloseTwoArgsCollapseSliceViolation {
	void m() {
		method(1, 2);
	}

	void method(int a, int b) {
	}
}
// === end ===

// === case: open_close_two_owners_in_chain ===
class InputMultilineCallOpenCloseTwoOwnersInChainSliceViolation {
	void bar(int a, int b) {
	}

	InputMultilineCallOpenCloseTwoOwnersInChainSliceViolation foo(int a, int b) {
		return this;
	}

	void m() {
		foo(1, 2).bar(3, 4);
	}
}
// === end ===