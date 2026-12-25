// === case: braced_closing_trailing_comment ===
class InputPreferDoWhileBracedClosingTrailingCommentSliceViolation {
	void m(int i) {
		do ++i;
		while (i < 10);
		// done
	}
}
// === end ===

// === case: emitted_body_line_one_over_line_budget ===
class InputPreferDoWhileEmittedBodyLineOneOverLineBudgetSliceViolation {
	void m(int accumulatorValue, int firstOperandValue, int secondOperandValue, int thirdOperandValue) {
		do {
			accumulatorValue += firstOperandValue + secondOperandValue + thirdOperandValue + firstOperandValue
					+ 1000000;
		} while (accumulatorValue < firstOperandValue);
	}
}
// === end ===

// === case: emitted_body_line_over_budget_only_after_tab_expansion ===
class InputPreferDoWhileEmittedBodyLineOverBudgetOnlyAfterTabExpansionSliceViolation {
	void m(int accumulatorValue, int firstOperandValue, int secondOperandValue, int thirdOperandValue) {
		synchronized (this) {
			synchronized (this) {
				do {
					accumulatorValue += firstOperandValue + secondOperandValue + thirdOperandValue + firstOperandValue
							+ 100000;
				} while (accumulatorValue < firstOperandValue);
			}
		}
	}
}
// === end ===

// === case: emitted_body_line_wider_than_an_already_over_line ===
class InputPreferDoWhileEmittedBodyLineWiderThanAnAlreadyOverLineSliceViolation {
	void m(int accumulatorValue, int firstOperandValue, int secondOperandValue, int thirdOperandValue) {
		do {
			accumulatorValue += firstOperandValue + secondOperandValue + thirdOperandValue + secondOperandValue
					+ 1000000000;
		} while (accumulatorValue < firstOperandValue);
	}
}
// === end ===

// === case: emitted_do_line_narrower_than_an_already_over_line ===
class InputPreferDoWhileEmittedDoLineNarrowerThanAnAlreadyOverLineSliceViolation {
	void m(int accumulatorValue, int incrementWhoseNameIsLongEnoughToTakeTheEmittedDoLinePastTheLimitWhileThePreStatementFitsIn) {
		do {
			accumulatorValue +=
					incrementWhoseNameIsLongEnoughToTakeTheEmittedDoLinePastTheLimitWhileThePreStatementFitsIn;
		} while (accumulatorValue < 10);
	}
}
// === end ===

// === case: emitted_while_line_over_budget ===
class InputPreferDoWhileEmittedWhileLineOverBudgetSliceViolation {
	void m(int firstLimitValue, int fourthLimitValue, int i, int margin, int secondLimitValue, int thirdLimitValue) {
		do ++i;
		while (i < firstLimitValue && i < secondLimitValue && i < thirdLimitValue && i < fourthLimitValue
				&& i < margin);
	}
}
// === end ===

// === case: line_budget_exceeded ===
class InputPreferDoWhileLineBudgetExceededSliceViolation {
	void m(int accumulatorValue, int firstOperandValue, int secondOperandValue, int thirdOperandValue) {
		do {
			accumulatorValue += firstOperandValue + secondOperandValue + thirdOperandValue + firstOperandValue
					+ secondOperandValue + thirdOperandValue;
		} while (accumulatorValue < firstOperandValue);
	}
}
// === end ===

// === case: multiline_body_directive_after_trailing_statement ===
class InputPreferDoWhileMultilineBodyDirectiveAfterTrailingStatementSliceViolation {
	void m(StringBuilder sb, String text, int i) {
		do {
			sb.insert(
					0,
					text
			);
		} while (i < 10);
		System.out.println(i); // NOSONAR
	}
}
// === end ===

// === case: multiline_body_shifted_line_over_limit_rewrapped ===
// imports: java.util.List
class InputPreferDoWhileMultilineBodyShiftedLineOverLimitRewrappedSliceViolation {
	void m(List<Thread> tasks, int limit) {
		do {
			tasks.add(new Thread() {
				@Override
				public void run() {
					process(
							firstArgumentValue, secondArgumentValue, thirdArgumentValue, fourthArgumentValue, fifthValue
					);
				}
			});
		} while (tasks.size() < limit);
	}
}
// === end ===

// === case: multiline_body_trailing_statement_after_while ===
class InputPreferDoWhileMultilineBodyTrailingStatementAfterWhileSliceViolation {
	void m(StringBuilder sb, String text, int i) {
		do {
			sb.insert(
					0,
					text
			);
		} while (i < 10);
		System.out.println(i);
	}
}
// === end ===

// === case: multiline_body_while_line_over_limit ===
class InputPreferDoWhileMultilineBodyWhileLineOverLimitSliceViolation {
	void m(int firstLimitValue, int fourthLimitValue, int i, int margin, int secondLimitValue, StringBuilder sb, String text) {
		do {
			sb.insert(
					0,
					text
			);
		} while (i < firstLimitValue && i < secondLimitValue && i < fourthLimitValue && i < margin
				&& i < firstLimitValue + 1);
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
		while (tasks.size() < limit) {
			tasks.add(new Thread() {
				@Override
				public void run() {
					process();
				}
			});
		}
	}
}
// === end ===

// === case: over_budget_line_shares_pre_statement ===
class InputPreferDoWhileOverBudgetLineSharesPreStatementSliceViolation {
	void m(StringBuilder destinationBuilder, String firstAppendedValue, String secondAppendedValue, int i) {
		destinationBuilder.append(firstAppendedValue).append(secondAppendedValue).append(firstAppendedValue).append(
				secondAppendedValue
		);
		do ++i;
		while (i < 10);
	}
}
// === end ===

// === case: text_block_opened_after_loop ===
class InputPreferDoWhileTextBlockOpenedAfterLoopSliceViolation {
	void kept(int i) {
		do ++i;
		while (i < 10);
		final var text = """
				abc
				""";
		System.out.println(text);
	}

	void moved(int i) {
		// advance
		do ++i;
		while (i < 10);
		final var text = """
				abc
				""";
		System.out.println(text);
	}
}
// === end ===

// === case: trailing_statement_after_while ===
class InputPreferDoWhileTrailingStatementAfterWhileSliceViolation {
	void m(int i) {
		do ++i;
		while (i < 10);
		System.out.println(i);
	}
}
// === end ===