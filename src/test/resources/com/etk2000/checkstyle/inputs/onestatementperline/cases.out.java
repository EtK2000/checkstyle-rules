package com.etk2000.checkstyle.inputs.onestatementperline;

// === case: anonymous_class_in_later_declarator ===
class InputOneStatementPerLineAnonymousClassInLaterDeclaratorViolation {
	Object alpha = new Object() {}, beta = new Object() {
		int c;
	};
}
// === end ===

// === case: anonymous_class_one_line ===
class InputOneStatementPerLineAnonymousClassOneLineViolation {
	Object m() {
		final var o = new Object() {
			int f;
		};
		return o;
	}
}
// === end ===

// === case: block_comment_between ===
class InputOneStatementPerLineBlockCommentBetweenViolation {
	void m() {
		a(); /* note */
		b();
	}
}
// === end ===

// === case: break_after_statement ===
class InputOneStatementPerLineBreakAfterStatementViolation {
	void m(boolean flag) {
		while (flag) {
			a();
			break;
		}
	}
}
// === end ===

// === case: char_semicolon_first ===
class InputOneStatementPerLineCharSemicolonFirstViolation {
	void m() {
		a(';');
		b();
	}
}
// === end ===

// === case: colon_case_statement_then_break ===
class InputOneStatementPerLineColonCaseStatementThenBreakViolation {
	void m(int x) {
		switch (x) {
			case 1:
				a();
				b();
			case 2:
				c();
				break;

			default:
				d();
		}
	}
}
// === end ===

// === case: continuation_line_then_statement ===
class InputOneStatementPerLineContinuationLineThenStatementViolation {
	int m(int y) {
		final var z = a(y)
				+ b(y);
		c(z);
		return z;
	}
}
// === end ===

// === case: do_while_body_line_holds_terminator ===
class InputOneStatementPerLineDoWhileBodyLineHoldsTerminatorViolation {
	void m(int x, int y) {
		do {
			a(x);
			b(y);
		} while (x > y);
	}
}
// === end ===

// === case: enum_terminator_then_field ===
enum InputOneStatementPerLineEnumTerminatorThenFieldViolation {
	ALPHA;
	static final int VAL = 1;
}
// === end ===

// === case: lambda_block_two_statements ===
class InputOneStatementPerLineLambdaBlockTwoStatementsViolation {
	void m() {
		run(() -> {
			a();
			b();
		});
	}
}
// === end ===

// === case: line_begins_inside_block_comment ===
class InputOneStatementPerLineLineBeginsInsideBlockCommentViolation {
	void m() {
		/* start
		   end */ a();
		b();
	}
}
// === end ===

// === case: local_declaration_second ===
class InputOneStatementPerLineLocalDeclarationSecondViolation {
	int m() {
		a();
		final var y = b();
		return y;
	}
}
// === end ===

// === case: method_body_one_line ===
class InputOneStatementPerLineMethodBodyOneLineViolation {
	void m() {
		a();
		b();
	}
}
// === end ===

// === case: multi_declarator_then_statement ===
class InputOneStatementPerLineMultiDeclaratorThenStatementViolation {
	void m() {
		final int y = a(), z = b();
		c(y, z);
	}
}
// === end ===

// === case: no_space_between_statements ===
class InputOneStatementPerLineNoSpaceBetweenStatementsViolation {
	void m() {
		a();
		b();
	}
}
// === end ===

// === case: return_value_after_statement ===
class InputOneStatementPerLineReturnValueAfterStatementViolation {
	int m(int y) {
		a();
		return y;
	}
}
// === end ===

// === case: second_spans_lines_root_on_first ===
class InputOneStatementPerLineSecondSpansLinesRootOnFirstViolation {
	int m(int y) {
		a();
		final var z = b(y)
				+ c(y);
		return z;
	}
}
// === end ===

// === case: string_with_semicolon_first ===
class InputOneStatementPerLineStringWithSemicolonFirstViolation {
	void m() {
		a("x; y();");
		b();
	}
}
// === end ===

// === case: switch_expression_one_line ===
class InputOneStatementPerLineSwitchExpressionOneLineViolation {
	int m(int x) {
		final var v = switch (x) {
			case 1 -> 1;
			default -> 2;
		};
		return v;
	}
}
// === end ===

// === case: tab_between_statements ===
class InputOneStatementPerLineTabBetweenStatementsViolation {
	void m() {
		a();
		b();
	}
}
// === end ===

// === case: text_block_closing_line_then_statement ===
class InputOneStatementPerLineTextBlockClosingLineThenStatementViolation {
	void m() {
		final var s = """
				text; more
				""";
		b(s);
	}
}
// === end ===

// === case: three_statements ===
class InputOneStatementPerLineThreeStatementsViolation {
	void m() {
		a();
		b();
		c();
	}
}
// === end ===

// === case: trailing_line_comment ===
class InputOneStatementPerLineTrailingLineCommentViolation {
	void m() {
		a();
		b(); // note
	}
}
// === end ===

// === case: try_resource_trailing_semicolon_block_one_line ===
class InputOneStatementPerLineTryResourceTrailingSemicolonBlockOneLineViolation {
	void m() throws Exception {
		try (var in = open();) {
			a(in);
		}
	}
}
// === end ===

// === case: try_resources_trailing_semicolon_block_one_line ===
class InputOneStatementPerLineTryResourcesTrailingSemicolonBlockOneLineViolation {
	void m() throws Exception {
		try (var in = open(); var out = open();) {
			a(in, out);
		}
	}
}
// === end ===

// === case: try_resources_two_block_one_line ===
class InputOneStatementPerLineTryResourcesTwoBlockOneLineViolation {
	void m() throws Exception {
		try (var in = open(); var out = open()) {
			a(in, out);
		}
	}
}
// === end ===

// === case: two_expression_statements ===
class InputOneStatementPerLineTwoExpressionStatementsViolation {
	void m() {
		a();
		b();
	}
}
// === end ===

// === case: two_fields ===
class InputOneStatementPerLineTwoFieldsViolation {
	int count;
	String name;
}
// === end ===

// === case: two_fields_block_comment_above ===
class InputOneStatementPerLineTwoFieldsBlockCommentAboveViolation {
	/* counters */
	int count;
	String name;
}
// === end ===

// === case: two_fields_comment_above ===
class InputOneStatementPerLineTwoFieldsCommentAboveViolation {
	// counters
	int count;
	String name;
}
// === end ===