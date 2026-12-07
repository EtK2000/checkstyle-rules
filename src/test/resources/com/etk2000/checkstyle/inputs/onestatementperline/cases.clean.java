package com.etk2000.checkstyle.inputs.onestatementperline;

class InputOneStatementPerLineClean {
	int count;
	String name;

	void arrowRulesOnOneLine(int x) {
		switch (x) {
			case 1 -> a(); case 2 -> b();
			default -> c();
		}
	}

	void blockAfterStatement() {
		a(); {
			b();
			c();
		}
	}

	void commentHoldingSemicolons() {
		a(); // b(); c();
	}

	void expressionLambdaAfterStatement() {
		a(); run(() -> b());
	}

	void forHeader() {
		for (int i = 0, j = 9; i < j; ++i, --j) {
			a(i);
			b(j);
		}
	}

	void ifBlockAfterStatement(boolean flag) {
		a(); if (flag) {
			b();
			c();
		}
	}

	void lambdaBlockFirstStatement() {
		a(); run(() -> { b(); });
	}

	void multiDeclarator() {
		final int y = a(), z = b();
		c(y, z);
	}

	void multiLineCommentBetween() {
		a(); /* x
		*/ b();
	}

	void onePerLine() {
		a();
		b();
	}

	void stringHoldingSemicolons() {
		a("x; y();");
	}

	void tryWithResources() throws Exception {
		try (var in = open(); var out = open()) {
			a(in, out);
		}
	}
}