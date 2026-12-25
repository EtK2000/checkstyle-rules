package com.etk2000.checkstyle.inputs.preferdowhile;

// === case: braced_body ===
class InputPreferDoWhileBracedBodySliceViolation {
	void m(int i) {
		++i;
		while (i < 10) { // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			++i;
		}
	}
}
// === end ===

// === case: braced_closing_shallow_indent ===
class InputPreferDoWhileBracedClosingShallowIndentSliceViolation {
	void m(int i) {
		++i;
		while (i < 10) { // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			++i;
	}
	}
}
// === end ===

// === case: braced_closing_trailing_comment ===
class InputPreferDoWhileBracedClosingTrailingCommentSliceViolation {
	void m(int i) {
		++i;
		while (i < 10) { // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			++i;
		} // done
	}
}
// === end ===

// === case: case_label_shares_pre_line ===
class InputPreferDoWhileCaseLabelSharesPreLineSliceViolation {
	void m(int x, int i) {
		switch (x) {
			case 1:
				System.out.println(i);
				// falls through
			case 2: ++i;
				while (i < 10) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
					++i;
				break;

			default:
				System.out.println(i);
		}
	}
}
// === end ===

// === case: emitted_body_line_at_line_budget ===
class InputPreferDoWhileEmittedBodyLineAtLineBudgetSliceViolation {
	void m(int accumulatorValue, int firstOperandValue, int secondOperandValue, int thirdOperandValue) {
		accumulatorValue += firstOperandValue + secondOperandValue + thirdOperandValue + firstOperandValue + 100000;
		while (accumulatorValue < firstOperandValue) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
		accumulatorValue += firstOperandValue + secondOperandValue + thirdOperandValue + firstOperandValue + 100000;
	}
}
// === end ===

// === case: emitted_body_line_equals_its_source_line_stays_long ===
class InputPreferDoWhileEmittedBodyLineEqualsItsSourceLineStaysLongSliceViolation {
	void m(int accumulatorValue, int firstOperandValue, int secondOperandValue, int thirdOperandValue) {
		accumulatorValue += firstOperandValue + secondOperandValue + thirdOperandValue + firstOperandValue + secondOperandValue;
		while (accumulatorValue < firstOperandValue) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			accumulatorValue += firstOperandValue + secondOperandValue + thirdOperandValue + firstOperandValue + secondOperandValue;
	}
}
// === end ===

// === case: emitted_body_line_one_over_line_budget ===
class InputPreferDoWhileEmittedBodyLineOneOverLineBudgetSliceViolation {
	void m(int accumulatorValue, int firstOperandValue, int secondOperandValue, int thirdOperandValue) {
		accumulatorValue += firstOperandValue + secondOperandValue + thirdOperandValue + firstOperandValue + 1000000;
		while (accumulatorValue < firstOperandValue) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
		accumulatorValue += firstOperandValue + secondOperandValue + thirdOperandValue + firstOperandValue + 1000000;
	}
}
// === end ===

// === case: emitted_body_line_over_budget_only_after_tab_expansion ===
class InputPreferDoWhileEmittedBodyLineOverBudgetOnlyAfterTabExpansionSliceViolation {
	void m(int accumulatorValue, int firstOperandValue, int secondOperandValue, int thirdOperandValue) {
		synchronized (this) {
			synchronized (this) {
				accumulatorValue += firstOperandValue + secondOperandValue + thirdOperandValue + firstOperandValue + 100000;
				while (accumulatorValue < firstOperandValue) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
				accumulatorValue += firstOperandValue + secondOperandValue + thirdOperandValue + firstOperandValue + 100000;
			}
		}
	}
}
// === end ===

// === case: emitted_body_line_wider_than_an_already_over_line ===
class InputPreferDoWhileEmittedBodyLineWiderThanAnAlreadyOverLineSliceViolation {
	void m(int accumulatorValue, int firstOperandValue, int secondOperandValue, int thirdOperandValue) {
		accumulatorValue += firstOperandValue + secondOperandValue + thirdOperandValue + secondOperandValue + 1000000000;
		while (accumulatorValue < firstOperandValue) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
		accumulatorValue += firstOperandValue + secondOperandValue + thirdOperandValue + secondOperandValue + 1000000000;
	}
}
// === end ===

// === case: emitted_do_line_narrower_than_an_already_over_line ===
class InputPreferDoWhileEmittedDoLineNarrowerThanAnAlreadyOverLineSliceViolation {
	void m(int accumulatorValue, int incrementWhoseNameIsLongEnoughToTakeTheEmittedDoLinePastTheLimitWhileThePreStatementFitsIn) {
		accumulatorValue += incrementWhoseNameIsLongEnoughToTakeTheEmittedDoLinePastTheLimitWhileThePreStatementFitsIn;
		while (accumulatorValue < 10) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			accumulatorValue += incrementWhoseNameIsLongEnoughToTakeTheEmittedDoLinePastTheLimitWhileThePreStatementFitsIn;
	}
}
// === end ===

// === case: emitted_while_line_over_budget ===
class InputPreferDoWhileEmittedWhileLineOverBudgetSliceViolation {
	void m(int firstLimitValue, int fourthLimitValue, int i, int margin, int secondLimitValue, int thirdLimitValue) {
		++i;
		while (i < firstLimitValue && i < secondLimitValue && i < thirdLimitValue && i < fourthLimitValue && i < margin) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			++i;
	}
}
// === end ===

// === case: fallthrough_case_group ===
class InputPreferDoWhileFallthroughCaseGroupSliceViolation {
	void m(int x, int i) {
		switch (x) {
			case 1:
				++i;
				// falls through
			case 2:
				++i;
				while (i < 10) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
					++i;
				break;

			default:
				System.out.println(i);
		}
	}
}
// === end ===

// === case: line_budget_exceeded ===
class InputPreferDoWhileLineBudgetExceededSliceViolation {
	void m(int accumulatorValue, int firstOperandValue, int secondOperandValue, int thirdOperandValue) {
		accumulatorValue += firstOperandValue + secondOperandValue + thirdOperandValue + firstOperandValue + secondOperandValue + thirdOperandValue;
		while (accumulatorValue < firstOperandValue) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
		accumulatorValue += firstOperandValue + secondOperandValue + thirdOperandValue + firstOperandValue + secondOperandValue + thirdOperandValue;
	}
}
// === end ===

// === case: main ===
class InputPreferDoWhileViolation {
	void bracedBody(int i) {
		++i;
		while (i < 10) { // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			++i;
		}
	}

	void commentBetween(int i) {
		++i;
		// walking forward
		while (i < 10) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			++i;
	}
}
// === end ===

// === case: multiline_body_after_multiline_condition ===
class InputPreferDoWhileMultilineBodyAfterMultilineConditionSliceViolation {
	void m(boolean cancelled, boolean ready, StringBuilder sb, String text) {
		sb.insert(0, text);
		while (ready // violation: Replace the pre-loop statement and 'while' with 'do-while'.
				&& !cancelled) sb.insert(
				0,
				text
		);
	}
}
// === end ===

// === case: multiline_body_after_multiline_condition_over_indented_while ===
class InputPreferDoWhileMultilineBodyAfterMultilineConditionOverIndentedWhileSliceViolation {
	void m(boolean cancelled, boolean ready, StringBuilder sb, String text) {
		sb.insert(0, text);
			while (ready // violation: Replace the pre-loop statement and 'while' with 'do-while'.
					&& !cancelled) sb.insert(
					0,
					text
			);
	}
}
// === end ===

// === case: multiline_body_after_shared_line_while ===
class InputPreferDoWhileMultilineBodyAfterSharedLineWhileSliceViolation {
	void m(int first, int i, int second, int total) {
		total = first
				+ second; while (i < 10) total = first // violation: Replace the pre-loop statement and 'while' with 'do-while'.
				+ second;
	}
}
// === end ===

// === case: multiline_body_anonymous_class ===
// imports: java.util.List
class InputPreferDoWhileMultilineBodyAnonymousClassSliceViolation {
	void m(List<Thread> tasks, int limit, int a, int b) {
		tasks.add(new Thread() {
			@Override
			public void run() {
				process(a, b);
			}
		});
		while (tasks.size() < limit) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			tasks.add(new Thread() {
				@Override
				public void run() {
					process(a, b);
				}
			});
	}
}
// === end ===

// === case: multiline_body_blank_line_inside ===
// imports: java.util.List
class InputPreferDoWhileMultilineBodyBlankLineInsideSliceViolation {
	void m(List<Thread> tasks, int limit) {
		tasks.add(new Thread() {
			@Override
			public void interrupt() {
				stop();
			}

			@Override
			public void run() {
				process();
			}
		});
		while (tasks.size() < limit) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
		tasks.add(new Thread() {
			@Override
			public void interrupt() {
				stop();
			}

			@Override
			public void run() {
				process();
			}
		});
	}
}
// === end ===

// === case: multiline_body_block_comment_inside ===
// imports: java.util.List
class InputPreferDoWhileMultilineBodyBlockCommentInsideSliceViolation {
	void m(List<Thread> tasks, int limit) {
		tasks.add(new Thread() {
			@Override
			public void run() {
				process();
			}
		});
		while (tasks.size() < limit) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			tasks.add(new Thread() {
				/*
				 * runs once
				 */
				@Override
				public void run() {
					process();
				}
			});
	}
}
// === end ===

// === case: multiline_body_case_label_shares_pre_line ===
class InputPreferDoWhileMultilineBodyCaseLabelSharesPreLineSliceViolation {
	void m(int x, StringBuilder sb, String text, int i) {
		switch (x) {
			case 1:
				System.out.println(i);
				// falls through
			case 2: sb.insert(0, text);
				while (i < 10) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
					sb.insert(
							0,
							text
					);
				break;

			default:
				System.out.println(i);
		}
	}
}
// === end ===

// === case: multiline_body_continuation_shallower_than_first_line ===
class InputPreferDoWhileMultilineBodyContinuationShallowerThanFirstLineSliceViolation {
	void m(int x, int a, int b, int i) {
		x = a + b;
		while (i < 10) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
				x = a
+ b;
	}
}
// === end ===

// === case: multiline_body_continuation_space_aligned ===
class InputPreferDoWhileMultilineBodyContinuationSpaceAlignedSliceViolation {
	void m(int x, int a, int b, int i) {
		x = a + b;
		while (i < 10) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			x = a
			     + b;
	}
}
// === end ===

// === case: multiline_body_directive_after_last_line ===
class InputPreferDoWhileMultilineBodyDirectiveAfterLastLineSliceViolation {
	void m(StringBuilder sb, String text, int i) {
		sb.insert(0, text);
		while (i < 10) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			sb.insert(
					0,
					text
			); // NOSONAR
	}
}
// === end ===

// === case: multiline_body_directive_after_trailing_statement ===
class InputPreferDoWhileMultilineBodyDirectiveAfterTrailingStatementSliceViolation {
	void m(StringBuilder sb, String text, int i) {
		sb.insert(0, text);
		while (i < 10) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			sb.insert(
					0,
					text
			); System.out.println(i); // NOSONAR
	}
}
// === end ===

// === case: multiline_body_directive_comment_kept ===
// imports: java.util.List
class InputPreferDoWhileMultilineBodyDirectiveCommentKeptSliceViolation {
	void m(List<Thread> tasks, int limit) {
		tasks.add(new Thread() {
			@Override
			public void run() {
				process();
			}
		});
		while (tasks.size() < limit) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			tasks.add(new Thread() {
				@Override
				public void run() {
					process(); // NOSONAR
				}
			});
	}
}
// === end ===

// === case: multiline_body_in_lambda ===
// imports: java.util.List
class InputPreferDoWhileMultilineBodyInLambdaSliceViolation {
	void m(List<String> names, StringBuilder sb, String text, int i) {
		names.forEach(v -> {
			sb.insert(0, text);
			while (i < 10) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
				sb.insert(
						0,
						text
				);
		});
	}
}
// === end ===

// === case: multiline_body_kept_line_over_limit_stays_long ===
// imports: java.util.List
class InputPreferDoWhileMultilineBodyKeptLineOverLimitStaysLongSliceViolation {
	void m(List<Thread> tasks, int limit) {
		tasks.add(new Thread() {
			@Override
			public void run() {
				process(firstArgumentValue, secondArgumentValue, thirdArgumentValue, fourthArgumentValue, fifthValue);
			}
		});
		while (tasks.size() < limit) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			tasks.add(new Thread() {
				@Override
				public void run() {
					process(firstArgumentValue, secondArgumentValue, thirdArgumentValue, fourthArgumentValue, fifthValue);
				}
			});
	}
}
// === end ===

// === case: multiline_body_line_comment_inside ===
class InputPreferDoWhileMultilineBodyLineCommentInsideSliceViolation {
	void m(StringBuilder sb, String text, int i) {
		sb.insert(
				0, // first
				text
		);
		while (i < 10) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			sb.insert(
					0, // position
					text
			);
	}
}
// === end ===

// === case: multiline_body_mixed_indent ===
class InputPreferDoWhileMultilineBodyMixedIndentSliceViolation {
	void m(int x, int a, int b, int i) {
		x = a + b;
		while (i < 10) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
		 	x = a
				+ b;
	}
}
// === end ===

// === case: multiline_body_nested_prefer_do_while ===
// imports: java.util.List
class InputPreferDoWhileMultilineBodyNestedPreferDoWhileSliceViolation {
	private int count;

	void m(List<Thread> tasks, int limit) {
		tasks.add(new Thread() {
			@Override
			public void run() {
				++count;
				while (count < 10) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
					++count;
			}
		});
		while (tasks.size() < limit) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			tasks.add(new Thread() {
				@Override
				public void run() {
					++count;
					while (count < 10) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
						++count;
				}
			});
	}
}
// === end ===

// === case: multiline_body_over_indented ===
class InputPreferDoWhileMultilineBodyOverIndentedSliceViolation {
	void m(StringBuilder sb, String text, int i) {
		sb.insert(0, text);
		while (i < 10) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
				sb.insert(
						0,
						text
				);
	}
}
// === end ===

// === case: multiline_body_pre_line_over_limit ===
class InputPreferDoWhileMultilineBodyPreLineOverLimitSliceViolation {
	void m(int accumulatorValue, int firstOperandValue, int secondOperandValue, int thirdOperandValue) {
		accumulatorValue += firstOperandValue + secondOperandValue + thirdOperandValue + secondOperandValue + 1000000000;
		while (accumulatorValue < firstOperandValue) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			accumulatorValue += firstOperandValue + secondOperandValue + thirdOperandValue
					+ secondOperandValue + 1000000000;
	}
}
// === end ===

// === case: multiline_body_semicolon_on_next_line ===
class InputPreferDoWhileMultilineBodySemicolonOnNextLineSliceViolation {
	void m(int i) {
		++i;
		while (i < 10) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			++i
			;
	}
}
// === end ===

// === case: multiline_body_shapes ===
// imports: java.util.List
class InputPreferDoWhileMultilineBodyShapesSliceViolation {
	void arguments(StringBuilder sb, String text, int i) {
		sb.insert(0, text);
		while (i < 10) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			sb.insert(
					0,
					text
			);
	}

	void chain(StringBuilder sb, int i) {
		sb.append("a").append("b");
		while (i < 10) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			sb.append("a")
					.append("b");
	}

	void concatenation(String s, String prefix, String suffix, int i) {
		s = prefix + "a" + suffix;
		while (i < 10) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			s = prefix
					+ "a"
					+ suffix;
	}

	void lambda(List<String> names, int i) {
		names.forEach(v -> {
			use(v);
			use(v);
		});
		while (i < 10) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			names.forEach(v -> {
				use(v);
				use(v);
			});
	}

	void newExpression(StringBuilder sb, int i) {
		sb = new StringBuilder(16);
		while (i < 10) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			sb = new StringBuilder(
					16
			);
	}

	void switchExpression(int x, int k, int i) {
		x = switch (k) {
			case 1 -> 2;
			default -> 3;
		};
		while (i < 10) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			x = switch (k) {
				case 1 -> 2;
				default -> 3;
			};
	}

	void ternary(int x, int a, int b, boolean flag, int i) {
		x = flag ? a : b;
		while (i < 10) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			x = flag
					? a
					: b;
	}
}
// === end ===

// === case: multiline_body_shared_line_pre_and_while ===
class InputPreferDoWhileMultilineBodySharedLinePreAndWhileSliceViolation {
	void m(StringBuilder sb, String text, int i) {
		sb.insert(0, text); while (i < 10) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			sb.insert(
					0,
					text
			);
	}
}
// === end ===

// === case: multiline_body_shifted_line_over_limit_rewrapped ===
// imports: java.util.List
class InputPreferDoWhileMultilineBodyShiftedLineOverLimitRewrappedSliceViolation {
	void m(List<Thread> tasks, int limit) {
		tasks.add(new Thread() {
			@Override
			public void run() {
				process(firstArgumentValue, secondArgumentValue, thirdArgumentValue, fourthArgumentValue, fifthValue);
			}
		});
		while (tasks.size() < limit) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
		tasks.add(new Thread() {
			@Override
			public void run() {
				process(firstArgumentValue, secondArgumentValue, thirdArgumentValue, fourthArgumentValue, fifthValue);
			}
		});
	}
}
// === end ===

// === case: multiline_body_starts_on_brace_line ===
class InputPreferDoWhileMultilineBodyStartsOnBraceLineSliceViolation {
	void m(StringBuilder sb, String text, int i) {
		sb.insert(0, text);
		while (i < 10) { sb.insert( // violation: Replace the pre-loop statement and 'while' with 'do-while'.
				0,
				text
		); }
	}
}
// === end ===

// === case: multiline_body_starts_on_while_line ===
class InputPreferDoWhileMultilineBodyStartsOnWhileLineSliceViolation {
	void m(StringBuilder sb, String text, int i) {
		sb.insert(0, text);
		while (i < 10) sb.insert( // violation: Replace the pre-loop statement and 'while' with 'do-while'.
				0,
				text
		);
	}
}
// === end ===

// === case: multiline_body_statement ===
class InputPreferDoWhileMultilineBodyStatementSliceViolation {
	void m(int x, int a, int b, int i) {
		x = a + b;
		while (i < 10) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			x = a
				+ b;
	}
}
// === end ===

// === case: multiline_body_text_block_comment_lookalike ===
class InputPreferDoWhileMultilineBodyTextBlockCommentLookalikeSliceViolation {
	void m(StringBuilder sb, int i) {
		sb.append("""
				// not a comment
				""");
		while (i < 10) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			sb.append("""
				// not a comment
				""");
	}
}
// === end ===

// === case: multiline_body_text_block_content_at_column_0 ===
class InputPreferDoWhileMultilineBodyTextBlockContentAtColumn0SliceViolation {
	void m(StringBuilder sb, int i) {
		sb.append("""
line
""");
		while (i < 10) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
				sb.append("""
line
""");
	}
}
// === end ===

// === case: multiline_body_text_block_under_indented ===
class InputPreferDoWhileMultilineBodyTextBlockUnderIndentedSliceViolation {
	void m(StringBuilder sb, int i) {
		sb.append("""
				abc

				def
				""");
		while (i < 10) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
		sb.append("""
				abc

				def
				""");
	}
}
// === end ===

// === case: multiline_body_tier2_compound_assign ===
class InputPreferDoWhileMultilineBodyTier2CompoundAssignSliceViolation {
	void m(int x, int step, int limit) {
		x += step;
		while (x < limit) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			x +=
					step;
	}
}
// === end ===

// === case: multiline_body_tier3_same_layout_as_pre ===
class InputPreferDoWhileMultilineBodyTier3SameLayoutAsPreSliceViolation {
	void m(int accumulatorValue, int firstOperandValue, int secondOperandValue, int thirdOperandValue) {
		accumulatorValue += firstOperandValue + secondOperandValue + thirdOperandValue
				+ firstOperandValue + secondOperandValue + thirdOperandValue;
		while (accumulatorValue < firstOperandValue) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			accumulatorValue += firstOperandValue + secondOperandValue + thirdOperandValue
					+ firstOperandValue + secondOperandValue + thirdOperandValue;
	}
}
// === end ===

// === case: multiline_body_trailing_comment_after_last_line ===
// imports: java.util.List
class InputPreferDoWhileMultilineBodyTrailingCommentAfterLastLineSliceViolation {
	void m(List<Thread> tasks, int limit) {
		tasks.add(new Thread() {
			@Override
			public void run() {
				process();
			}
		});
		while (tasks.size() < limit) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			tasks.add(new Thread() {
				@Override
				public void run() {
					process();
				}
			}); // done
	}
}
// === end ===

// === case: multiline_body_trailing_statement_after_while ===
class InputPreferDoWhileMultilineBodyTrailingStatementAfterWhileSliceViolation {
	void m(StringBuilder sb, String text, int i) {
		sb.insert(0, text);
		while (i < 10) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			sb.insert(
					0,
					text
			); System.out.println(i);
	}
}
// === end ===

// === case: multiline_body_under_indented ===
// imports: java.util.List
class InputPreferDoWhileMultilineBodyUnderIndentedSliceViolation {
	void m(List<Thread> tasks, int limit) {
		tasks.add(new Thread() {
			@Override
			public void run() {
				process();
			}
		});
		while (tasks.size() < limit) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
		tasks.add(new Thread() {
			/*
			 * runs once
			 */
			@Override
			public void run() {
				process();
			}
		});
	}
}
// === end ===

// === case: multiline_body_while_line_over_limit ===
class InputPreferDoWhileMultilineBodyWhileLineOverLimitSliceViolation {
	void m(int firstLimitValue, int fourthLimitValue, int i, int margin, int secondLimitValue, StringBuilder sb, String text) {
		sb.insert(0, text);
		while (i < firstLimitValue && i < secondLimitValue && i < fourthLimitValue && i < margin && i < firstLimitValue + 1) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			sb.insert(
					0,
					text
			);
	}
}
// === end ===

// === case: multiline_condition_and_body ===
class InputPreferDoWhileMultilineConditionAndBodySliceViolation {
	void m(StringBuilder sb, String text, int i, int j) {
		sb.insert(0, text);
		while (i < 10 && // violation: Replace the pre-loop statement and 'while' with 'do-while'.
				j > 0)
			sb.insert(
					0,
					text
			);
	}
}
// === end ===

// === case: multiline_pre_and_body_different_layout ===
class InputPreferDoWhileMultilinePreAndBodyDifferentLayoutSliceViolation {
	void m(StringBuilder sb, String text, int i) {
		sb.insert(
				0, text
		);
		while (i < 10) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			sb.insert(
					0,
					text
			);
	}
}
// === end ===

// === case: multiline_pre_statement ===
class InputPreferDoWhileMultilinePreStatementSliceViolation {
	void m(StringBuilder sb, String text, int i) {
		sb.append(
				text
		);
		while (i < 10) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			sb.append(text);
	}
}
// === end ===

// === case: multiline_pre_statement_directive_comment_skipped ===
// skip-reason: cannot fix: a comment the fix moves is a tool directive or holds an escaped line break, which merging it into one line comment would change
// imports: java.util.List
class InputPreferDoWhileMultilinePreStatementDirectiveCommentSkippedSliceViolation {
	void m(List<Thread> tasks, int limit) {
		tasks.add(new Thread() {
			@Override
			public void run() {
				process(); // NOSONAR
			}
		});
		while (tasks.size() < limit) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			tasks.add(new Thread() {
				@Override
				public void run() {
					process();
				}
			});
	}
}
// === end ===

// === case: nested_in_for_body ===
class InputPreferDoWhileNestedInForBodySliceViolation {
	void m(int n) {
		for (var k = 0; k < n; ++k) {
			var i = 0;
			++i;
			while (i < n) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
				++i;
		}
	}
}
// === end ===

// === case: over_budget_line_shares_pre_statement ===
class InputPreferDoWhileOverBudgetLineSharesPreStatementSliceViolation {
	void m(StringBuilder destinationBuilder, String firstAppendedValue, String secondAppendedValue, int i) {
		destinationBuilder.append(firstAppendedValue).append(secondAppendedValue).append(firstAppendedValue).append(secondAppendedValue); ++i;
		while (i < 10) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			++i;
	}
}
// === end ===

// === case: shared_line_pre_and_while ===
class InputPreferDoWhileSharedLinePreAndWhileSliceViolation {
	void m(int i) {
		++i; while (i < 10) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			++i;
	}
}
// === end ===

// === case: text_block_body_kept ===
class InputPreferDoWhileTextBlockBodyKeptSliceViolation {
	void m(StringBuilder sb, int i) {
		sb.append("""
				line
				""");
		while (i < 10) { // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			sb.append("""
				line
				""");
		}
	}
}
// === end ===

// === case: text_block_in_condition_skipped ===
// skip-reason: cannot convert to do-while: a text block or comment inside the loop condition cannot survive the collapse
class InputPreferDoWhileTextBlockInConditionSkippedSliceViolation {
	void m(StringBuilder sb, String text, int i) {
		sb.append(text);
		while (i < 10 // violation: Replace the pre-loop statement and 'while' with 'do-while'.
				&& text.equals("""
						x"""))
			sb.append(text);
	}
}
// === end ===

// === case: text_block_opened_after_loop ===
class InputPreferDoWhileTextBlockOpenedAfterLoopSliceViolation {
	void kept(int i) {
		++i;
		while (i < 10) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			++i; final var text = """
				abc
				""";
		System.out.println(text);
	}

	void moved(int i) {
		++i; // advance
		while (i < 10) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			++i; final var text = """
				abc
				""";
		System.out.println(text);
	}
}
// === end ===

// === case: tier2_braced_one_liner ===
class InputPreferDoWhileTier2BracedOneLinerSliceViolation {
	void m(int i) {
		++i;
		while (i < 10) { ++i; } // violation: Replace the pre-loop statement and 'while' with 'do-while'.
	}
}
// === end ===

// === case: tier2_unbraced_one_liner ===
class InputPreferDoWhileTier2UnbracedOneLinerSliceViolation {
	void m(int i) {
		++i;
		while (i < 10) ++i; // violation: Replace the pre-loop statement and 'while' with 'do-while'.
	}
}
// === end ===

// === case: tier3_braced_body ===
class InputPreferDoWhileTier3BracedBodySliceViolation {
	void m(int x, int a, int b, int i) {
		x = a + b;
		while (i < 10) { // violation: Replace the pre-loop statement and 'while' with 'do-while'.
			x = a + b;
		}
	}
}
// === end ===

// === case: tier3_braced_one_liner ===
class InputPreferDoWhileTier3BracedOneLinerSliceViolation {
	void m(int x, int a, int b, int i) {
		x = a + b;
		while (i < 10) { x = a + b; } // violation: Replace the pre-loop statement and 'while' with 'do-while'.
	}
}
// === end ===

// === case: tier3_unbraced_one_liner ===
class InputPreferDoWhileTier3UnbracedOneLinerSliceViolation {
	void m(int x, int a, int b, int i) {
		x = a + b;
		while (i < 10) x = a + b; // violation: Replace the pre-loop statement and 'while' with 'do-while'.
	}
}
// === end ===

// === case: trailing_statement_after_while ===
class InputPreferDoWhileTrailingStatementAfterWhileSliceViolation {
	void m(int i) {
		++i;
		while (i < 10) ++i; System.out.println(i); // violation: Replace the pre-loop statement and 'while' with 'do-while'.
	}
}
// === end ===

// === case: while_in_lambda_body ===
// imports: java.util.List
class InputPreferDoWhileWhileInLambdaBodySliceViolation {
	private int counter;

	void m(List<String> names) {
		names.forEach(v -> {
			++counter;
			while (counter < 10) // violation: Replace the pre-loop statement and 'while' with 'do-while'.
				++counter;
		});
	}
}
// === end ===