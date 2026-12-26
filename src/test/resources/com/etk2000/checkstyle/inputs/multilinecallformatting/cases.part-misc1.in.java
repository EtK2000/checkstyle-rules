package com.etk2000.checkstyle.inputs.multilinecallformatting;

// === case: android_resource_id_lambda_not_on_opening ===
// imports: java.util.function.Consumer
class InputMultilineCallResourceIdAndroidLambdaNotOnOpeningSliceViolation {
	void m() {
		method( // violation: Inline block argument must start on the opening paren line.
				android.R.string.ok, x -> {
					System.out.println(x);
				}
		); // violation: Inline block argument's closing brace/paren must be on the closing paren line.
	}

	void method(Object a, Consumer<Integer> c) {
	}
}
// === end ===

// === case: anon_class_closing_not_on_closing ===
class InputMultilineCallAnonClassClosingNotOnClosingSliceViolation {
	void m() {
		method(new Runnable() {
			public void run() {
			}
		}
		); // violation: Inline block argument's closing brace/paren must be on the closing paren line.
	}

	void method(Runnable r) {
	}
}
// === end ===

// === case: anon_class_not_on_opening ===
class InputMultilineCallAnonClassNotOnOpeningSliceViolation {
	void m() {
		method( // violation: Inline block argument must start on the opening paren line.
				new Runnable() {
					public void run() {
					}
				}
		); // violation: Inline block argument's closing brace/paren must be on the closing paren line.
	}

	void method(Runnable r) {
	}
}
// === end ===

// === case: braceless_lambda_body_call_stacked_closer_one_tab_deeper ===
class InputMultilineCallBracelessLambdaBodyCallStackedCloserOneTabDeeperSliceViolation {
	void m() {
		run(v -> consume(
				v,
				v
			)); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}
}
// === end ===

// === case: braceless_lambda_body_call_stacked_closer_one_tab_shallower ===
class InputMultilineCallBracelessLambdaBodyCallStackedCloserOneTabShallowerSliceViolation {
	void m() {
		run(v -> consume(
				v,
				v
	)); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}
}
// === end ===

// === case: braceless_lambda_closing_on_body_line ===
// imports: java.util.function.Consumer
class InputMultilineCallLambdaBracelessClosingOnBodyLineSliceViolation {
	void m() {
		method(v ->
				System.out.println(v)); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}

	void method(Consumer<Integer> c) {
	}
}
// === end ===

// === case: braceless_lambda_not_on_opening ===
// imports: java.util.function.Consumer
class InputMultilineCallLambdaBracelessNotOnOpeningSliceViolation {
	void m() {
		method( // violation: Inline block argument must start on the opening paren line.
				v ->
						System.out.println(v)
		);
	}

	void method(Consumer<Integer> c) {
	}
}
// === end ===

// === case: braceless_lambda_over_120 ===
// imports: java.util.function.Consumer
class InputMultilineCallBracelessLambdaOver120SliceViolation {
	void m() {
		method(v ->
				System.out.println("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}

	void method(Consumer<Integer> c) {
	}
}
// === end ===

// === case: braceless_lambda_stacked_closer_at_statement_indent ===
class InputMultilineCallBracelessLambdaStackedCloserAtStatementIndentSliceViolation {
	Object m(Group root) {
		return root.getChildren().stream()
				.flatMap(child -> Stream.concat(
						Stream.of(child),
						child instanceof Group group ? getAllDescendants(group) : Stream.empty()
		)); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}
}
// === end ===

// === case: braceless_lambda_stacked_closer_misaligned_over_120 ===
class InputMultilineCallBracelessLambdaStackedCloserMisalignedOver120SliceViolation {
	void m() {
		run(v -> consume(
				v,
				"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"
			)); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}
}
// === end ===

// === case: braceless_lambda_stacked_closer_opener_on_later_line ===
class InputMultilineCallBracelessLambdaStackedCloserOpenerOnLaterLineSliceViolation {
	void m() {
		run(v ->
				consume(
						v
		)); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}
}
// === end ===

// === case: call_nested_generic_comma_sharing ===
// imports: java.util.Map
class InputMultilineCallSharedLineNestedGenericCommaSliceViolation {
	void m() {
		method(
				Map.of("k", 1), other, // violation: Multi-line call/signature must have each argument on its own line.
				z
		);
	}

	void method(Object a, Object b, Object c) {
	}
}
// === end ===

// === case: chained_constructor_closing_on_chain_line ===
// imports: org.json.JSONObject
class InputMultilineCallChainedConstructorClosingOnChainLineSliceViolation {
	void m() {
		method(new JSONObject()
				.put("key", "value")
				.put("key2", "value2")); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}

	void method(Object a) {
	}
}
// === end ===

// === case: chained_constructor_not_on_opening_line ===
// imports: org.json.JSONObject
class InputMultilineCallChainedConstructorNotOnOpeningLineSliceViolation {
	void m() {
		method( // violation: Inline block argument must start on the opening paren line.
				new JSONObject()
						.put("key", "value")
						.put("key2", "value2")
		);
	}

	void method(Object a) {
	}
}
// === end ===

// === case: chained_constructor_over_120 ===
// imports: org.json.JSONObject
class InputMultilineCallChainedConstructorOver120SliceViolation {
	void m() {
		method(new JSONObject()
				.put("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "value")); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}

	void method(Object a) {
	}
}
// === end ===

// === case: chained_constructor_stacked_closer_misaligned_over_120 ===
class InputMultilineCallChainedConstructorStackedCloserMisalignedOver120SliceViolation {
	void m() {
		stage.addActor(new Dialog(
				"aaa",
				"bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb"
			).fadeIn()); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}
}
// === end ===

// === case: chained_constructor_stacked_closer_one_tab_deeper ===
class InputMultilineCallChainedConstructorStackedCloserOneTabDeeperSliceViolation {
	void m() {
		stage.addActor(new Dialog(
				"aaa",
				"bbb"
			).fadeIn()); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}
}
// === end ===

// === case: chained_constructor_stacked_closer_one_tab_shallower ===
class InputMultilineCallChainedConstructorStackedCloserOneTabShallowerSliceViolation {
	void m() {
		stage.addActor(new Dialog(
				"aaa",
				"bbb"
	).fadeIn()); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}
}
// === end ===

// === case: chained_constructor_stacked_closer_opener_on_later_line ===
class InputMultilineCallChainedConstructorStackedCloserOpenerOnLaterLineSliceViolation {
	void m() {
		stage.addActor(new Dialog()
				.with(
						"aaa"
		).fadeIn()); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}
}
// === end ===

// === case: chained_constructor_stacked_closer_outer_chain_misaligned ===
class InputMultilineCallChainedConstructorStackedCloserOuterChainMisalignedSliceViolation {
	Object arg;

	void m() {
		method(new Foo(
				arg
			).bar()).baz(); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}
}
// === end ===

// === case: closing_collapse_comment_fallback ===
class InputMultilineCallClosingCollapseCommentFallbackSliceViolation {
	void m() {
		method(
				1, // inner note
				2); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}

	void method(int a, int b) {
	}
}
// === end ===

// === case: closing_collapse_over_120 ===
class InputMultilineCallClosingCollapseOver120SliceViolation {
	void m() {
		method(
				"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa",
				2); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}

	void method(Object a, int b) {
	}
}
// === end ===

// === case: closing_collapse_textblock_fallback ===
class InputMultilineCallClosingCollapseTextblockFallbackSliceViolation {
	void m() {
		method(
				"""
				hello
				""",
				2); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}

	void method(Object a, int b) {
	}
}
// === end ===

// === case: constructor_first_arg_on_opening ===
class InputMultilineCallConstructorFirstArgOnOpeningSliceViolation {
	static class Foo {
		Foo(int a, int b) {
		}
	}

	void m() {
		new Foo(1, // violation: Multi-line call/signature must not have arguments on the opening paren line.
				2
		);
	}
}
// === end ===

// === case: constructor_infeasible_pull_up_closing_on_arg_line ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputMultilineCallConstructorInfeasiblePullUpClosingOnArgLineSliceViolation {
	void m(List<Object> list) {
		list.add(
				new ArrayList<>(List.of("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb", "c"))); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}
}
// === end ===

// === case: constructor_infeasible_pull_up_generic_rules ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputMultilineCallConstructorInfeasiblePullUpGenericRulesSliceViolation {
	void m(List<Object> list) {
		list.add(
				new ArrayList<>(List.of("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb", "c"))
		);
	}
}
// === end ===

// === case: constructor_not_on_closing_line ===
// imports: java.util.ArrayList
// imports: java.util.Collections
// imports: java.util.List
class InputMultilineCallConstructorNotOnClosingLineSliceViolation {
	void m() {
		method(new ArrayList<>(
				Collections.nCopies(3, 1)
		)
		); // violation: Inline block argument's closing brace/paren must be on the closing paren line.
	}

	void method(List<Integer> list) {
	}
}
// === end ===

// === case: constructor_not_on_opening_line ===
// imports: java.util.ArrayList
// imports: java.util.Collections
// imports: java.util.List
class InputMultilineCallConstructorNotOnOpeningLineSliceViolation {
	void m() {
		method( // violation: Inline block argument must start on the opening paren line.
				new ArrayList<>(
						Collections.nCopies(3, 1)
				)
		); // violation: Inline block argument's closing brace/paren must be on the closing paren line.
	}

	void method(List<Integer> list) {
	}
}
// === end ===

// === case: constructor_own_rparen_closing ===
class InputMultilineCallConstructorOwnRparenClosingSliceViolation {
	static class Foo {
		Foo(int a, int b) {
		}
	}

	void m() {
		new Foo(
				1, 2); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}
}
// === end ===

// === case: constructor_pull_up_feasible_exactly_120 ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputMultilineCallConstructorPullUpFeasibleExactly120SliceViolation {
	void m(List<Object> list) {
		list.add( // violation [maxLineLength>=120]: Inline block argument must start on the opening paren line.
				new ArrayList<>(List.of("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb", "c"))
		); // violation [maxLineLength>=120]: Inline block argument's closing brace/paren must be on the closing paren line.
	}
}
// === end ===

// === case: constructor_stacked_closer_misaligned_over_120 ===
class InputMultilineCallConstructorStackedCloserMisalignedOver120SliceViolation {
	void m() {
		method(new Dialog(
				"aaa",
				"bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb"
			)); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}
}
// === end ===

// === case: constructor_stacked_closer_one_tab_deeper ===
class InputMultilineCallConstructorStackedCloserOneTabDeeperSliceViolation {
	void m() {
		method(new Dialog(
				"aaa",
				"bbb"
			)); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}
}
// === end ===

// === case: constructor_stacked_closer_one_tab_shallower ===
class InputMultilineCallConstructorStackedCloserOneTabShallowerSliceViolation {
	void m() {
		method(new Dialog(
				"aaa",
				"bbb"
	)); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}
}
// === end ===

// === case: constructor_stacked_closing_not_stacked ===
// imports: java.util.ArrayList
class InputMultilineCallMethodCallConstructorStackedClosingNotStackedSliceViolation {
	Object arg;

	void m() {
		method(new ArrayList<>(other(
				arg
		)
		)); // violation: Inline block argument's closing brace/paren must be on the closing paren line.
	}

	void method(Object a) {
	}

	Object other(Object... args) {
		return args[0];
	}
}
// === end ===

// === case: constructor_unstacked_closing_stacked ===
// imports: java.util.ArrayList
class InputMultilineCallMethodCallConstructorUnstackedClosingStackedSliceViolation {
	Object arg;

	void m() {
		method(new ArrayList<>(
				other(
						arg
				))); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}

	void method(Object a) {
	}

	Object other(Object... args) {
		return args[0];
	}
}
// === end ===

// === case: ctordef_first_two_sharing ===
class InputMultilineCallSharedLineCtorDefSliceViolation {
	InputMultilineCallSharedLineCtorDefSliceViolation(
			int a, int b, // violation: Multi-line call/signature must have each argument on its own line.
			int c
	) {
	}
}
// === end ===

// === case: def_annotated_sharing ===
class InputMultilineCallSharedLineDefAnnotatedSliceViolation {
	void m(
			int a,
			@Deprecated String b, int c // violation: Multi-line call/signature must have each argument on its own line.
	) {
	}
}
// === end ===

// === case: def_first_two_sharing ===
class InputMultilineCallSharedLineDefFirstTwoSharingSliceViolation {
	void m(
			int a, int b, // violation: Multi-line call/signature must have each argument on its own line.
			int c
	) {
	}
}
// === end ===

// === case: def_generic_comma_sharing ===
// imports: java.util.Map
class InputMultilineCallSharedLineDefGenericCommaSliceViolation {
	void m(
			Map<String, Integer> a, int b, // violation: Multi-line call/signature must have each argument on its own line.
			int c
	) {
	}
}
// === end ===

// === case: def_last_two_sharing ===
class InputMultilineCallSharedLineDefLastTwoSharingSliceViolation {
	void m(
			int a,
			int b, int c // violation: Multi-line call/signature must have each argument on its own line.
	) {
	}
}
// === end ===

// === case: def_varargs_sharing ===
class InputMultilineCallSharedLineDefVarargsSliceViolation {
	void m(
			int a,
			String b, int... xs // violation: Multi-line call/signature must have each argument on its own line.
	) {
	}
}
// === end ===

// === case: definition_constructor_closing ===
class InputMultilineCallDefinitionConstructorClosingSliceViolation {
	InputMultilineCallDefinitionConstructorClosingSliceViolation(
			int a,
			int b) { // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}
}
// === end ===

// === case: definition_constructor_opening ===
class InputMultilineCallDefinitionConstructorOpeningSliceViolation {
	InputMultilineCallDefinitionConstructorOpeningSliceViolation(int a, // violation: Multi-line call/signature must not have arguments on the opening paren line.
			int b
	) {
	}
}
// === end ===

// === case: definition_method_closing ===
class InputMultilineCallDefinitionMethodClosingSliceViolation {
	void m(
			int a,
			int b) { // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}
}
// === end ===

// === case: definition_method_closing_nested ===
class InputMultilineCallDefinitionMethodClosingNestedSliceViolation {
	static class Inner {
		void m(
				int a,
				int b) { // violation: Multi-line call/signature must not have arguments on the closing paren line.
		}
	}
}
// === end ===

// === case: definition_method_opening ===
class InputMultilineCallDefinitionMethodOpeningSliceViolation {
	void m(int a, // violation: Multi-line call/signature must not have arguments on the opening paren line.
			int b
	) {
	}
}
// === end ===

// === case: definition_method_over_120 ===
class InputMultilineCallDefinitionMethodOver120SliceViolation {
	void mmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmm(int a, // violation: Multi-line call/signature must not have arguments on the opening paren line.
			int b
	) {
	}
}
// === end ===

// === case: first_two_sharing ===
class InputMultilineCallSharedLineFirstTwoSharingSliceViolation {
	void m() {
		method(
				1, 2, // violation: Multi-line call/signature must have each argument on its own line.
				3
		);
	}

	void method(int a, int b, int c) {
	}
}
// === end ===

// === case: get_quantity_string_context_param_not_on_opening ===
class InputMultilineCallSpecialMethodGetQuantityStringContextParamNotOnOpeningSliceViolation {
	void m(Context ctx) {
		method( // violation: Inline block argument must start on the opening paren line.
				ctx.getResources().getQuantityString(
						1,
						2
				));
	}

	void method(Object a) {
	}
}
// === end ===

// === case: get_string_context_field_declared_after_use ===
class InputMultilineCallSpecialMethodGetStringContextFieldDeclaredAfterUseSliceViolation {
	class Holder {
		void m() {
			method( // violation: Inline block argument must start on the opening paren line.
					ctx.getString(
							1
					));
		}

		void method(Object a) {
		}
	}

	private final Context ctx = getContext();
}
// === end ===

// === case: get_string_context_param_not_on_opening ===
class InputMultilineCallSpecialMethodGetStringContextParamNotOnOpeningSliceViolation {
	void m(Context ctx) {
		method( // violation: Inline block argument must start on the opening paren line.
				ctx.getString(
						1
				));
	}

	void method(Object a) {
	}
}
// === end ===

// === case: get_string_fqn_context_param_not_on_opening ===
class InputMultilineCallSpecialMethodGetStringFqnContextParamNotOnOpeningSliceViolation {
	void m(android.content.Context ctx) {
		method( // violation: Inline block argument must start on the opening paren line.
				ctx.getString(
						1
				));
	}

	void method(Object a) {
	}
}
// === end ===

// === case: get_string_non_context_field_declared_after_use ===
class InputMultilineCallSpecialMethodGetStringNonContextFieldDeclaredAfterUseSliceViolation {
	class Holder {
		void m() {
			method(
					ctx.getString(
							1
					)); // violation: Multi-line call/signature must not have arguments on the closing paren line.
		}

		void method(Object a) {
		}
	}

	private final String ctx = getName();
}
// === end ===

// === case: get_string_not_on_closing ===
class InputMultilineCallSpecialMethodGetStringNotOnClosingSliceViolation {
	void m() {
		method(requireContext().getString(
				1
		)
		); // violation: Inline block argument's closing brace/paren must be on the closing paren line.
	}

	void method(Object a) {
	}

	Object requireContext() {
		return null;
	}
}
// === end ===

// === case: get_string_tracked_var_not_on_opening ===
class InputMultilineCallSpecialMethodGetStringTrackedVarNotOnOpeningSliceViolation {
	void m() {
		final var ctx = requireContext();
		method( // violation: Inline block argument must start on the opening paren line.
				ctx.getString(
						1
				));
	}

	void method(Object a) {
	}

	Object requireContext() {
		return null;
	}
}
// === end ===

// === case: get_string_tracked_var_single_line_not_on_closing ===
class InputMultilineCallSpecialMethodGetStringTrackedVarSingleLineNotOnClosingSliceViolation {
	void m() {
		final var ctx = requireContext();
		method(ctx.getString(1)
		); // violation: Inline block argument's closing brace/paren must be on the closing paren line.
	}

	void method(Object a) {
	}

	Object requireContext() {
		return null;
	}
}
// === end ===

// === case: get_string_tracked_var_type_witness_not_on_closing ===
class InputMultilineCallSpecialMethodGetStringTrackedVarTypeWitnessNotOnClosingSliceViolation {
	Object thing;

	void m() {
		final var ctx = thing.<Object>getContext();
		method(ctx.getString(
				1
		)
		); // violation: Inline block argument's closing brace/paren must be on the closing paren line.
	}

	void method(Object a) {
	}
}
// === end ===

// === case: get_string_type_witness_not_on_closing ===
class InputMultilineCallSpecialMethodGetStringTypeWitnessNotOnClosingSliceViolation {
	void m() {
		method(fragment.<Object>getContext().getString(
				1
		)
		); // violation: Inline block argument's closing brace/paren must be on the closing paren line.
	}

	void method(Object a) {
	}
}
// === end ===

// === case: lambda_not_on_closing_line ===
// imports: java.util.function.Consumer
class InputMultilineCallLambdaNotOnClosingLineSliceViolation {
	void m() {
		method(x -> {
			System.out.println(x);
		}
		); // violation: Inline block argument's closing brace/paren must be on the closing paren line.
	}

	void method(Consumer<Integer> c) {
	}
}
// === end ===

// === case: lambda_not_on_closing_line_braceless_body ===
// imports: java.util.function.Consumer
class InputMultilineCallLambdaNotOnClosingLineBracelessBodySliceViolation {
	void m() {
		method(x -> {
			if (x > 0)
				System.out.println(x);
			final var y = x
					+ 1;
			System.out.println(y);
		}
		); // violation: Inline block argument's closing brace/paren must be on the closing paren line.
	}

	void method(Consumer<Integer> c) {
	}
}
// === end ===

// === case: lambda_not_on_closing_line_trailing_comment_skip ===
// skip-reason: cannot join the lines: a '//' comment on a joined line would swallow the code after it
class InputMultilineCallLambdaNotOnClosingLineTrailingCommentSkipSliceViolation {
	void m() {
		foo(x -> {
			bar(x);
		} // note
		); // violation: Inline block argument's closing brace/paren must be on the closing paren line.
	}
}
// === end ===

// === case: lambda_not_on_opening_line ===
// imports: java.util.function.Consumer
class InputMultilineCallLambdaNotOnOpeningLineSliceViolation {
	void m() {
		method( // violation: Inline block argument must start on the opening paren line.
				x -> {
					System.out.println(x);
				}
		); // violation: Inline block argument's closing brace/paren must be on the closing paren line.
	}

	void method(Consumer<Integer> c) {
	}
}
// === end ===

// === case: lambda_not_on_opening_line_braceless_body ===
// imports: java.util.function.Consumer
class InputMultilineCallLambdaNotOnOpeningLineBracelessBodySliceViolation {
	void m() {
		method( // violation: Inline block argument must start on the opening paren line.
				x -> {
					if (x > 0)
						System.out.println(x);
					else
						System.err.println(x);
				}
		); // violation: Inline block argument's closing brace/paren must be on the closing paren line.
	}

	void method(Consumer<Integer> c) {
	}
}
// === end ===

// === case: lambda_not_on_opening_line_trailing_comment_skip ===
// skip-reason: cannot pull the argument onto the opening paren line: a comment on a joined line would swallow the rest
class InputMultilineCallLambdaNotOnOpeningLineTrailingCommentSkipSliceViolation {
	void m() {
		foo( // violation: Inline block argument must start on the opening paren line.
				x -> {
					bar(x);
				} // note
		); // violation: Inline block argument's closing brace/paren must be on the closing paren line.
	}
}
// === end ===

// === case: last_two_sharing ===
class InputMultilineCallSharedLineLastTwoSharingSliceViolation {
	void m() {
		method(
				1,
				2, 3 // violation: Multi-line call/signature must have each argument on its own line.
		);
	}

	void method(int a, int b, int c) {
	}
}
// === end ===

// === case: list_of_fqn_not_on_opening ===
// skip-reason: cannot reformat: this multi-line call shape is not supported yet
// imports: java.util.List
class InputMultilineCallSpecialMethodListOfFqnNotOnOpeningSliceViolation {
	void m() {
		method( // violation: Inline block argument must start on the opening paren line.
				java.util.List.of(
						1, 2, 3
				)
		); // violation: Inline block argument's closing brace/paren must be on the closing paren line.
	}

	void method(Object a) {
	}
}
// === end ===

// === case: list_of_fqn_type_witness_not_on_opening ===
// skip-reason: cannot reformat: this multi-line call shape is not supported yet
// imports: java.util.List
class InputMultilineCallSpecialMethodListOfFqnTypeWitnessNotOnOpeningSliceViolation {
	void m() {
		method( // violation: Inline block argument must start on the opening paren line.
				java.util.List.<Integer>of(
						1, 2, 3
				)
		); // violation: Inline block argument's closing brace/paren must be on the closing paren line.
	}

	void method(Object a) {
	}
}
// === end ===

// === case: list_of_not_on_opening ===
// imports: java.util.List
class InputMultilineCallSpecialMethodListOfNotOnOpeningSliceViolation {
	void m() {
		method( // violation: Inline block argument must start on the opening paren line.
				List.of(
						1, 2, 3
				)
		); // violation: Inline block argument's closing brace/paren must be on the closing paren line.
	}

	void method(Object a) {
	}
}
// === end ===

// === case: list_of_type_witness_not_on_opening ===
// imports: java.util.List
class InputMultilineCallSpecialMethodListOfTypeWitnessNotOnOpeningSliceViolation {
	void m() {
		method( // violation: Inline block argument must start on the opening paren line.
				List.<Integer>of(
						1, 2, 3
				)
		); // violation: Inline block argument's closing brace/paren must be on the closing paren line.
	}

	void method(Object a) {
	}
}
// === end ===