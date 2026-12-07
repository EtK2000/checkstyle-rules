package com.etk2000.checkstyle.inputs.onestatementperline;

// === case: if_else_one_line ===
class InputOneStatementPerLineIfElseOneLineViolation {
	void m(boolean flag) {
		if (flag)
			a();
		else
			b();
	}
}
// === end ===

// === case: if_one_liner_then_statement ===
class InputOneStatementPerLineIfOneLinerThenStatementViolation {
	void m(boolean flag) {
		if (flag)
			a();
		b();
	}
}
// === end ===

// === case: statement_then_for_each_one_liner ===
// imports: java.util.List
class InputOneStatementPerLineStatementThenForEachOneLinerViolation {
	void m(List<String> items) {
		a();
		for (var item : items)
			b(item);
	}
}
// === end ===

// === case: statement_then_if_one_liner ===
class InputOneStatementPerLineStatementThenIfOneLinerViolation {
	void m(boolean flag) {
		a();
		if (flag)
			b();
	}
}
// === end ===