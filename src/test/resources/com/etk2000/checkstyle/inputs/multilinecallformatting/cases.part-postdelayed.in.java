package com.etk2000.checkstyle.inputs.multilinecallformatting;

// === case: postdelayed_anon_class_body_on_brace_line ===
class InputMultilineCallPostDelayedAnonClassBodyOnBraceLineSliceViolation {
	void m() {
		handler.postDelayed( // violation: Inline block argument must start on the opening paren line.
				new Runnable() { public void run() { a(); } },
				1000); // violation: Inline block argument's closing brace/paren must be on the closing paren line.
	}
}
// === end ===

// === case: postdelayed_anon_class_method_on_open_brace_line ===
class InputMultilineCallPostDelayedAnonClassMethodOnOpenBraceLineSliceViolation {
	void m() {
		handler.postDelayed( // violation: Inline block argument must start on the opening paren line.
				new Runnable() { public void run() {
					a();
				} },
				1000); // violation: Inline block argument's closing brace/paren must be on the closing paren line.
	}
}
// === end ===

// === case: postdelayed_anon_class_not_on_opening ===
class InputMultilineCallPostDelayedAnonClassNotOnOpeningSliceViolation {
	void m() {
		handler.postDelayed( // violation: Inline block argument must start on the opening paren line.
				new Runnable() {
					public void run() {
						doThing();
					}
				},
				1000
		); // violation: Inline block argument's closing brace/paren must be on the closing paren line.
	}
}
// === end ===

// === case: postdelayed_anon_class_with_field ===
class InputMultilineCallPostDelayedAnonClassWithFieldSliceViolation {
	void m() {
		handler.postDelayed( // violation: Inline block argument must start on the opening paren line.
				new Runnable() {
					int count;

					public void run() {
						++count;
					}
				},
				1000
		); // violation: Inline block argument's closing brace/paren must be on the closing paren line.
	}
}
// === end ===

// === case: postdelayed_anon_class_with_method ===
class InputMultilineCallPostDelayedAnonClassWithMethodSliceViolation {
	void m() {
		handler.postDelayed( // violation: Inline block argument must start on the opening paren line.
				new Runnable() {
					public void run() {
						stop();
					}

					void stop() {
					}
				},
				1000
		); // violation: Inline block argument's closing brace/paren must be on the closing paren line.
	}
}
// === end ===

// === case: postdelayed_block_comment_before_semicolon ===
class InputMultilineCallPostDelayedBlockCommentBeforeSemicolonSliceViolation {
	void m() {
		handler.postDelayed(() -> { // violation: 'Handler.postDelayed(...)' with a single-statement lambda that fits must be on one line.
			doThing() /* note */;
		}, 1000);
	}
}
// === end ===

// === case: postdelayed_block_comment_before_statement ===
class InputMultilineCallPostDelayedBlockCommentBeforeStatementSliceViolation {
	void m() {
		handler.postDelayed(() -> { // violation: 'Handler.postDelayed(...)' with a single-statement lambda that fits must be on one line.
			/* note */ doThing();
		}, 1000);
	}
}
// === end ===

// === case: postdelayed_braced_lambda_fits_one_line ===
class InputMultilineCallPostDelayedBracedLambdaFitsOneLineSliceViolation {
	void m() {
		handler.postDelayed(() -> { // violation: 'Handler.postDelayed(...)' with a single-statement lambda that fits must be on one line.
			System.out.println("delayed");
		}, 1000);
	}
}
// === end ===

// === case: postdelayed_braced_lambda_fits_one_line_exactly_120 ===
class InputMultilineCallPostDelayedBracedLambdaFitsOneLineExactly120SliceViolation {
	void m() {
		handler.postDelayed(() -> { // violation [maxLineLength>=120]:'Handler.postDelayed(...)' with a single-statement lambda that fits must be on one line.
			System.out.println("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa");
		}, 1000);
	}
}
// === end ===

// === case: postdelayed_comment_join ===
// skip-reason: cannot pull the argument onto the opening paren line: a comment on a joined line would swallow the rest
class InputMultilineCallPostDelayedCommentJoinSliceViolation {
	void m() {
		handler.postDelayed(() -> { // violation: 'Handler.postDelayed(...)' with a single-statement lambda that fits must be on one line.
			doThing(); // note
		}, 1000);
	}
}
// === end ===

// === case: postdelayed_delay_own_line_fits_one_line ===
class InputMultilineCallPostDelayedDelayOwnLineFitsOneLineSliceViolation {
	void m() {
		handler.postDelayed(() -> { // violation: 'Handler.postDelayed(...)' with a single-statement lambda that fits must be on one line.
			System.out.println("delayed");
		},
				1000
		);
	}
}
// === end ===

// === case: postdelayed_lambda_code_after_open_brace ===
class InputMultilineCallPostDelayedLambdaCodeAfterOpenBraceSliceViolation {
	void m() {
		handler.postDelayed( // violation: Inline block argument must start on the opening paren line.
				() -> { a();
					b();
				}, 1000);
	}
}
// === end ===

// === case: postdelayed_lambda_code_before_close_brace ===
class InputMultilineCallPostDelayedLambdaCodeBeforeCloseBraceSliceViolation {
	void m() {
		handler.postDelayed(() -> {
			a();
			b(); },
				1000); // violation: Inline block argument's closing brace/paren must be on the closing paren line.
	}
}
// === end ===

// === case: postdelayed_lambda_not_on_opening_but_delay_on_closing ===
class InputMultilineCallPostDelayedLambdaNotOnOpeningButDelayOnClosingSliceViolation {
	void m() {
		handler.postDelayed( // violation: 'Handler.postDelayed(...)' with a single-statement lambda that fits must be on one line.
				() -> {
					System.out.println("delayed");
				}, 1000);
	}
}
// === end ===

// === case: postdelayed_lambda_not_on_opening_line ===
class InputMultilineCallPostDelayedLambdaNotOnOpeningLineSliceViolation {
	void m() {
		handler.postDelayed( // violation: 'Handler.postDelayed(...)' with a single-statement lambda that fits must be on one line.
				() -> {
					System.out.println("delayed");
				},
				1000
		);
	}
}
// === end ===

// === case: postdelayed_multi_statement_block_comment_between_chain_links ===
class InputMultilineCallPostDelayedMultiStatementBlockCommentBetweenChainLinksSliceViolation {
	void m() {
		handler.postDelayed(() -> {
			foo
					.bar()
					/* c */
					.baz();
			System.out.println("b");
		},
				1000
		); // violation: Inline block argument's closing brace/paren must be on the closing paren line.
	}
}
// === end ===

// === case: postdelayed_multi_statement_braceless_if_body ===
class InputMultilineCallPostDelayedMultiStatementBracelessIfBodySliceViolation {
	boolean ready;

	void m() {
		handler.postDelayed(() -> {
			if (ready)
				run();
			System.out.println("b");
		},
				1000
		); // violation: Inline block argument's closing brace/paren must be on the closing paren line.
	}

	void run() {
	}
}
// === end ===

// === case: postdelayed_multi_statement_chain_after_mid_line_paren_close ===
class InputMultilineCallPostDelayedMultiStatementChainAfterMidLineParenCloseSliceViolation {
	void m(String s, String t) {
		handler.postDelayed(() -> {
			final var x = (s
					+ t)
					.trim();
			System.out.println(x);
		},
				1000
		); // violation: Inline block argument's closing brace/paren must be on the closing paren line.
	}
}
// === end ===

// === case: postdelayed_multi_statement_fallback ===
class InputMultilineCallPostDelayedMultiStatementFallbackSliceViolation {
	void m() {
		handler.postDelayed(() -> {
			System.out.println("a");
			System.out.println("b");
		},
				1000
		); // violation: Inline block argument's closing brace/paren must be on the closing paren line.
	}
}
// === end ===

// === case: postdelayed_opening_line_inside_block_comment ===
class InputMultilineCallPostDelayedOpeningLineInsideBlockCommentSliceViolation {
	void m() {
		/* disabled
		   it was flaky */ handler.postDelayed(() -> {
			System.out.println("a");
			System.out.println("b");
		},
				1000
		); // violation: Inline block argument's closing brace/paren must be on the closing paren line.
	}
}
// === end ===

// === case: postdelayed_over_120_fallback ===
class InputMultilineCallPostDelayedOver120FallbackSliceViolation {
	void m() {
		handler.postDelayed(() -> {
			System.out.println("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa");
		},
				1000
		); // violation: Inline block argument's closing brace/paren must be on the closing paren line.
	}
}
// === end ===

// === case: postdelayed_return_body_fallback ===
class InputMultilineCallPostDelayedReturnBodyFallbackSliceViolation {
	void m() {
		handler.postDelayed(() -> {
			return;
		},
				1000
		); // violation: Inline block argument's closing brace/paren must be on the closing paren line.
	}
}
// === end ===

// === case: postdelayed_text_block_body_skip ===
// skip-reason: cannot reformat: this multi-line call shape is not supported yet
class InputMultilineCallPostDelayedTextBlockBodySkipSliceViolation {
	void m() {
		handler.postDelayed(() -> {
			doThing("""
					text
					""");
		},
				1000
		); // violation: Inline block argument's closing brace/paren must be on the closing paren line.
	}
}
// === end ===

// === case: postdelayed_trailing_block_comment_in_body ===
class InputMultilineCallPostDelayedTrailingBlockCommentInBodySliceViolation {
	void m() {
		handler.postDelayed(() -> { // violation: 'Handler.postDelayed(...)' with a single-statement lambda that fits must be on one line.
			doThing(); /* note */
		}, 1000);
	}
}
// === end ===