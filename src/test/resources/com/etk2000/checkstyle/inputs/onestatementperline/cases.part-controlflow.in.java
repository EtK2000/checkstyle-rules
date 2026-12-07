package com.etk2000.checkstyle.inputs.onestatementperline;

// === case: do_while_one_line_terminator ===
class InputOneStatementPerLineDoWhileOneLineTerminatorViolation {
	void m() {
		do a(); while (b()); // violation: Only one statement per line allowed.
	}
}
// === end ===

// === case: if_else_one_line ===
class InputOneStatementPerLineIfElseOneLineViolation {
	void m(boolean flag) {
		if (flag) a(); else b(); // violation: Only one statement per line allowed.
	}
}
// === end ===

// === case: if_one_liner_then_statement ===
class InputOneStatementPerLineIfOneLinerThenStatementViolation {
	void m(boolean flag) {
		if (flag) a(); b(); // violation: Only one statement per line allowed.
	}
}
// === end ===

// === case: statement_then_do_while_one_line ===
class InputOneStatementPerLineStatementThenDoWhileOneLineViolation {
	void m() {
		a(); do b(); while (c()); // violation: Only one statement per line allowed. // violation: Only one statement per line allowed.
	}
}
// === end ===

// === case: statement_then_for_each_one_liner ===
// imports: java.util.List
class InputOneStatementPerLineStatementThenForEachOneLinerViolation {
	void m(List<String> items) {
		a(); for (var item : items) b(item); // violation: Only one statement per line allowed.
	}
}
// === end ===

// === case: statement_then_if_one_liner ===
class InputOneStatementPerLineStatementThenIfOneLinerViolation {
	void m(boolean flag) {
		a(); if (flag) b(); // violation: Only one statement per line allowed.
	}
}
// === end ===