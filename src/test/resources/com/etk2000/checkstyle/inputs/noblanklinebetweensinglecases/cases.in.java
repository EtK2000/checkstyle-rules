package com.etk2000.checkstyle.inputs.noblanklinebetweensinglecases;

// === case: arrow_blank_after_braced_case ===
class InputArrowBlankAfterBracedCaseSliceViolation {
	int method(int x) {
		return switch (x) {
			case 1 -> {
				final var y = x + 1;
				yield y;
			}

			case 2 -> 2; // violation: Remove the blank line after the braced case (the closing brace provides separation).
			default -> 0;
		};
	}
}
// === end ===

// === case: arrow_blank_between_single_cases ===
class InputArrowBlankBetweenSingleCasesSliceViolation {
	int method(int x) {
		return switch (x) {
			case 1 -> 1;

			case 2 -> 2; // violation: Remove the blank line between single-line switch cases.
			default -> 0;
		};
	}
}
// === end ===

// === case: arrow_blank_outside_and_inside_block_comment ===
class InputArrowBlankOutsideAndInsideBlockCommentSliceViolation {
	int method(int x) {
		return switch (x) {
			case 1 -> 1;

			/* note

			more */
			case 2 -> 2; // violation: Remove the blank line between single-line switch cases.
			default -> 0;
		};
	}
}
// === end ===

// === case: arrow_block_comment_opened_on_previous_case_line ===
class InputArrowBlockCommentOpenedOnPreviousCaseLineSliceViolation {
	int method(int x) {
		return switch (x) {
			case 1 -> 1; /* note

			more */

			case 2 -> 2; // violation: Remove the blank line between single-line switch cases.
			default -> 0;
		};
	}
}
// === end ===

// === case: arrow_braced_case_blank_outside_and_inside_block_comment ===
class InputArrowBracedCaseBlankOutsideAndInsideBlockCommentSliceViolation {
	int method(int x) {
		return switch (x) {
			case 1 -> {
				final var y = x + 1;
				yield y;
			}

			/* note

			more */
			case 2 -> 2; // violation: Remove the blank line after the braced case (the closing brace provides separation).
			default -> 0;
		};
	}
}
// === end ===

// === case: blank_after_block_comment_with_inner_blank ===
class InputBlankAfterBlockCommentWithInnerBlankSliceViolation {
	int method(int x) {
		switch (x) {
			case 1:
				return 1;
			/* note

			more */

			case 2: // violation: Remove the blank line between single-line switch cases.
				return 2;
			default:
				return 0;
		}
	}
}
// === end ===

// === case: blank_and_comment_between_cases ===
class InputBlankAndCommentBetweenCasesSliceViolation {
	int method(int x) {
		switch (x) {
			case 1:
				return 1;

			// a note about case 2
			case 2: // violation: Remove the blank line between single-line switch cases.
				return 2;
			default:
				return 0;
		}
	}
}
// === end ===

// === case: blank_between_two_block_comments_with_inner_blanks ===
class InputBlankBetweenTwoBlockCommentsWithInnerBlanksSliceViolation {
	int method(int x) {
		switch (x) {
			case 1:
				return 1;
			/* first

			first */

			/* second

			second */
			case 2: // violation: Remove the blank line between single-line switch cases.
				return 2;
			default:
				return 0;
		}
	}
}
// === end ===

// === case: blank_outside_and_inside_block_comment ===
class InputBlankOutsideAndInsideBlockCommentSliceViolation {
	int method(int x) {
		switch (x) {
			case 1:
				return 1;

			/* note

			more */
			case 2: // violation: Remove the blank line between single-line switch cases.
				return 2;
			default:
				return 0;
		}
	}
}
// === end ===

// === case: block_comment_closed_by_line_comment_lookalike ===
class InputBlockCommentClosedByLineCommentLookalikeSliceViolation {
	int method(int x) {
		switch (x) {
			case 1:
				return 1;
			/* note
			// still the comment */

			case 2: // violation: Remove the blank line between single-line switch cases.
				return 2;
			default:
				return 0;
		}
	}
}
// === end ===

// === case: block_comment_closed_on_case_line ===
class InputBlockCommentClosedOnCaseLineSliceViolation {
	int method(int x) {
		switch (x) {
			case 1:
				return 1;

			/* note

			more */ case 2: // violation: Remove the blank line between single-line switch cases.
				return 2;
			default:
				return 0;
		}
	}
}
// === end ===

// === case: block_comment_opened_on_previous_statement_line ===
class InputBlockCommentOpenedOnPreviousStatementLineSliceViolation {
	int method(int x) {
		switch (x) {
			case 1:
				return 1; /* note

			more */

			case 2: // violation: Remove the blank line between single-line switch cases.
				return 2;
			default:
				return 0;
		}
	}
}
// === end ===

// === case: braced_case_blank_outside_and_inside_block_comment ===
class InputBracedCaseBlankOutsideAndInsideBlockCommentSliceViolation {
	int method(int x) {
		switch (x) {
			case 1: {
				return x + 1;
			}

			/* note

			more */
			case 2: { // violation: Remove the blank line after the braced case (the closing brace provides separation).
				return x + 2;
			}
		}
		return 0;
	}
}
// === end ===

// === case: braced_case_block_comment_opened_on_closer ===
class InputBracedCaseBlockCommentOpenedOnCloserSliceViolation {
	int method(int x) {
		switch (x) {
			case 1: {
				return x + 1;
			} /* note

			more */

			case 2: { // violation: Remove the blank line after the braced case (the closing brace provides separation).
				return x + 2;
			}
		}
		return 0;
	}
}
// === end ===

// === case: bracedcaseblankline_case ===
class InputBracedCaseBlankLineCaseSliceViolation {
	int method(int x) {
		switch (x) {
			case 1: {
				return x + 1;
			}

			case 2: { // violation: Remove the blank line after the braced case (the closing brace provides separation).
				return x + 2;
			}
		}
		return 0;
	}
}
// === end ===

// === case: bracedcaseblankline_default ===
class InputBracedCaseBlankLineDefaultSliceViolation {
	int method(int x) {
		switch (x) {
			case 1: {
				return x + 1;
			}

			default: // violation: Remove the blank line after the braced case (the closing brace provides separation).
				return 0;
		}
	}
}
// === end ===

// === case: default_after_blank_outside_and_inside_block_comment ===
class InputDefaultAfterBlankOutsideAndInsideBlockCommentSliceViolation {
	int method(int x) {
		switch (x) {
			case 1:
				return 1;

			/* note

			more */
			default: // violation: Remove the blank line between single-line switch cases.
				return 0;
		}
	}
}
// === end ===

// === case: empty_block_comment_before_blank ===
class InputEmptyBlockCommentBeforeBlankSliceViolation {
	int method(int x) {
		switch (x) {
			case 1:
				return 1; /**/

			case 2: // violation: Remove the blank line between single-line switch cases.
				return 2;
			default:
				return 0;
		}
	}
}
// === end ===

// === case: javadoc_comment_with_inner_and_outer_blank ===
class InputJavadocCommentWithInnerAndOuterBlankSliceViolation {
	int method(int x) {
		switch (x) {
			case 1:
				return 1;

			/**
			 * note

			 * more
			 */
			case 2: // violation: Remove the blank line between single-line switch cases.
				return 2;
			default:
				return 0;
		}
	}
}
// === end ===

// === case: line_comment_then_block_comment_with_inner_blank ===
class InputLineCommentThenBlockCommentWithInnerBlankSliceViolation {
	int method(int x) {
		switch (x) {
			case 1:
				return 1;
			// first

			/* second

			second */
			case 2: // violation: Remove the blank line between single-line switch cases.
				return 2;
			default:
				return 0;
		}
	}
}
// === end ===

// === case: line_comment_with_comment_opener_before_blank ===
class InputLineCommentWithCommentOpenerBeforeBlankSliceViolation {
	int method(int x) {
		switch (x) {
			case 1:
				return 1; // see /* here

			case 2: // violation: Remove the blank line between single-line switch cases.
				return 2;
			default:
				return 0;
		}
	}
}
// === end ===

// === case: quotes_inside_closed_block_comment_before_blank ===
class InputQuotesInsideClosedBlockCommentBeforeBlankSliceViolation {
	int method(int x) {
		switch (x) {
			case 1:
				return 1;
			/* don't say "hi */

			case 2: // violation: Remove the blank line between single-line switch cases.
				return 2;
			default:
				return 0;
		}
	}
}
// === end ===

// === case: remove_single_blank_line ===
class InputRemoveSingleBlankLineViolation {
	int method(String s) {
		switch (s) {
			case "a":
				return 1;
			case "b":
				return 2;

			case "c": // violation: Remove the blank line between single-line switch cases.
				return 3;
			default:
				return 0;
		}
	}
}
// === end ===

// === case: singlecase ===
class InputSingleCaseViolation {
	int method(int x) {
		switch (x) {
			case 1:
				return 1;

			case 2: // violation: Remove the blank line between single-line switch cases.
				return 2;
			default:
				return 0;
		}
	}
}
// === end ===

// === case: singlecasethrow ===
class InputSingleCaseThrowViolation {
	void method(int x) {
		switch (x) {
			case 1:
				throw new RuntimeException("one");

			case 2: // violation: Remove the blank line between single-line switch cases.
				throw new RuntimeException("two");
			default:
				throw new RuntimeException("default");
		}
	}
}
// === end ===

// === case: singlecaseyield ===
class InputSingleCaseYieldViolation {
	int method(int x) {
		return switch (x) {
			case 1:
				yield 1;

			case 2: // violation: Remove the blank line between single-line switch cases.
				yield 2;
			default:
				yield 0;
		};
	}
}
// === end ===

// === case: string_with_comment_opener_before_blank ===
class InputStringWithCommentOpenerBeforeBlankSliceViolation {
	String method(int x) {
		return switch (x) {
			case 1 -> "/*";

			case 2 -> "*/"; // violation: Remove the blank line between single-line switch cases.
			default -> "";
		};
	}
}
// === end ===

// === case: text_block_with_comment_opener_in_braced_case ===
class InputTextBlockWithCommentOpenerInBracedCaseSliceViolation {
	int method(int x) {
		return switch (x) {
			case 1 -> {
				final var text = """
						/* not a comment
						""";
				yield text.length();
			}

			case 2 -> 2; // violation: Remove the blank line after the braced case (the closing brace provides separation).
			default -> 0;
		};
	}
}
// === end ===

// === case: two_gaps_with_inner_and_outer_blanks ===
// multi-fix-expected
class InputTwoGapsWithInnerAndOuterBlanksSliceViolation {
	int method(int x) {
		switch (x) {
			case 1:
				return 1;

			/* note

			more */
			case 2: // violation: Remove the blank line between single-line switch cases.
				return 2;

			case 3: // violation: Remove the blank line between single-line switch cases.
				return 3;
			default:
				return 0;
		}
	}
}
// === end ===