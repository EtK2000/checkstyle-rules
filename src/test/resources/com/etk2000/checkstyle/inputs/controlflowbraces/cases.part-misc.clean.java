package com.etk2000.checkstyle.inputs.controlflowbraces;

import java.util.List;

class InputControlFlowClean {
	void blockWithStatementOnBraceLine(int x) {
		if (x > 0) { --x;
			++x;
		}

		if (x > 0)
		{ --x;
			++x;
		}
	}

	void bodyBelowMultiLineHeader(boolean a, boolean b, int x) {
		if (a
				&& b)
			--x;
	}

	void bracedBodyWithCommentLines(int x) {
		if (x > 0) {
			/* g */
			--x;
		}
		if (x > 1) { /* a
				b */
			--x;
		}
		if (x > 2) {
			--x;
			// d
		}
		if (x > 3) {
			--x;
			/* a
			   b */ }
		if (x > 4) {
			--x; /* a

				b */ }
	}

	void bracedBodyWithOwnMultiLineBraces(int[] arr) {
		if (arr != null) {
			arr = new int[] {
			};
		}

		if (arr != null)
		{
			arr = new int[] {
			};
		}
	}

	void bracedCommentOnlyBody(int x) {
		if (x > 0) {
			// nothing to do yet
		}
		System.out.println(x);
	}

	void bracedDeclarationBody(int x) {
		if (x > 0) {
			final var trace = x + 1;
		}

		if (x > 0) {
			final int a, b;
		}

		if (x > 0)
		{
			final var ownLineBrace = x + 1;
		}

		for (var i = 0; i < x; ++i) {
			class Local {}
		}

		while (x > 0) {
			record Point(int a, int b) {}
		}

		do {
			interface Marker {}
		} while (x > 0);

		if (x > 0) {
			enum Kind { A }
		}

		if (x > 0) {
			@SuppressWarnings("unused")
			final int annotated = x;
		}
	}

	void bracedEmptyBody(int x) {
		do {
		} while (x > 0);
	}

	void bracedEmptyBodyWithBlankLine(int x) {
		do {

		} while (x > 0);
	}

	void bracedMultiLineBody(int x) {
		if (x > 0) {
			for (int i = 0; i < x; ++i)
				System.out.println(i);
		}
	}

	void closeBraceCuddledAfterMultiStatementDoWhile(boolean b, int x) {
		if (b) {
			do {
				--x;
				x -= 2;
			} while (x > 0); }
	}

	void doWhileEmptyBody(int x) {
		do; while (x > 0);
	}

	void doWhileNested(int x) {
		do {
			do --x;
			while (x > 5);
			++x;
		} while (x > 0);
	}

	void doWhileNestedInFor(int x) {
		for (int i = 0; i < x; ++i) {
			do --x;
			while (x > 5);
			System.out.println(i);
		}
	}

	void doWhileTier2CompoundAssign(long accumulated, boolean flag) {
		do accumulated += 3000000000L;
		while (flag);
	}

	void doWhileTier2CompoundWhile(int x) {
		do --x;
		while (x > 0 && x < 100);

		do ++x;
		while (x > 0 || x < 100);

		do System.out.println(x);
		while (x > 0 && x < 100);
	}

	void doWhileTier2DottedBody(int x) {
		do System.out.println(x);
		while (x > 0);

		final var list = List.of("a");
		do list.add("b");
		while (list.size() < 10);
	}

	void doWhileTier2DottedRhs(int x) {
		final var list = List.of("a");
		do x = list.size();
		while (x > 0);
	}

	void doWhileTier2FieldAccessRhs(int x) {
		do x = System.out.hashCode();
		while (x > 0);
	}

	void doWhileTier2SimpleBody(int x) {
		do --x;
		while (x > 0);

		do ++x;
		while (x < 10);

		do x += 5;
		while (x < 100);

		do x -= 1;
		while (x > 0);

		do x *= 2;
		while (x < 100);

		do x /= 2;
		while (x > 1);

		do x %= 3;
		while (x > 0);

		do x &= 0xFF;
		while (x > 0);

		do x |= 1;
		while (x == 0);

		do x ^= 1;
		while (x > 0);

		do x <<= 1;
		while (x < 100);

		do x >>= 1;
		while (x > 0);

		do x >>>= 1;
		while (x > 0);

		do x = 0;
		while (x > 0);

		do next(x);
		while (x > 0);
	}

	void doWhileTier2WithComments(int x, boolean cond) {
		do --x; // pending
		while (x > 0);

		do /* pre */ x = 5; /* post */
		while (x > 0);

		do ++x; /* note */
		while (cond);
	}

	void doWhileTier3Braced(int x) {
		do {
			System.out.println(x);
			--x;
		} while (x > 0);
	}

	void doWhileTier3ComplexRhsAssign(int x, int y) {
		do
			x = x + y;
		while (x < 100);
	}

	void doWhileTier3ComplexRhsCompound(int x, int y) {
		do
			x += 5 * y;
		while (x < 100);
	}

	void doWhileTier3NonSimple(int x) {
		final var list = List.of("a");
		do
			list.subList(0, 1).clear();
		while (!list.isEmpty());

		do
			new Object();
		while (x > 0);
	}

	void elseBodyIfPrefixedCall(boolean a, Runnable ifReady) {
		if (a)
			System.out.println(a);
		else
			ifReady.run();
	}

	void elseBracedIfThenStatement(boolean a, boolean b) {
		if (a)
			System.out.println(a);
		else {
			if (b)
				System.out.println(b);
			System.out.println(a);
		}
	}

	void elseBracedSoleIf(boolean a, boolean b) {
		if (a)
			System.out.println(a);
		else {
			if (b) {
				System.out.println(a);
				System.out.println(b);
			}
		}
	}

	void elseIfChain(int x) {
		if (x > 0)
			System.out.println("positive");
		else if (x < 0)
			System.out.println("negative");
		else
			System.out.println("zero");
	}

	void elseInCommentFollowedByIf(boolean a, boolean b) {
		if (a)
			System.out.println(a);
		// else
		if (b)
			System.out.println(b);
	}

	void elseInlineCommentBeforeIf(boolean a, boolean b) {
		if (a)
			System.out.println(a);
		else /* otherwise */ if (b)
			System.out.println(b);
	}

	void emptyStatement(int x) {
		for (; x > 0; --x)
			;
	}

	void emptyStatementOnKeywordLine(int x) {
		if (x > 0) ;
		else ;
		while (x < 0) ;
		for (var i = 0; i < x; ++i) ;
	}

	void forWithSemicolons() {
		for (int i = 0; i < 10; ++i)
			System.out.println(i);
	}

	void multiLineBodiesWithBraces(int x) {
		if (x > 0) {
			System.out.println("positive");
			++x;
		}

		while (x > 0) {
			System.out.println(x);
			--x;
		}

		for (int i = 0; i < x; ++i) {
			System.out.println(i);
			System.out.println(i + 1);
		}

		final var list = List.of("a", "b");
		for (var item : list) {
			System.out.println(item);
			System.out.println(item.length());
		}
	}

	void multiLineExpression(int x) {
		if (x > 0) {
			System.out.println(
					"hello"
			);
		}
	}

	void multiLineHeaderBodies(int[] values, boolean a, boolean b, boolean c, int x) {
		if (a
				&& b) {
			--x;
			++x;
		}

		if (a
				&& b) {
			final var trace = x + 1;
		}

		if (a)
			--x;
		else if (b
				&& c) {
			if (x > 0 && c);
		}
		else
			++x;

		if (a
				&& b) { --x; }

		while (a
				&& x > 0) ;

		for (var i = 0;
				i < x; ++i)
			System.out.println(i);

		for (var value
				: values)
			System.out.println(value);
	}

	void nestedIndependent(int x) {
		for (int i = 0; i < x; ++i) {
			if (i > 0)
				System.out.println(i);
		}
	}

	private int next(int x) {
		return x - 1;
	}

	void singleLineBodies(int x) {
		if (x > 0)
			System.out.println("positive");

		while (x > 0)
			--x;

		for (int i = 0; i < x; ++i)
			System.out.println(i);

		final var list = List.of("a", "b");
		for (var item : list)
			System.out.println(item);
	}

	void singleLineBracedBody(int x) {
		if (x > 0) { --x; }

		while (x > 0) { --x; }

		do { --x; } while (x > 0);
	}

	void statementOnClosingBraceLine(int x) {
		if (x > 0) {
			--x; }
	}

	void textBlockContainingElseIf() {
		final var s = """
				if (a)
					x();
				else
					if (b)
						y();
				""";
		System.out.println(s);
	}

	void twoStatementsOnBodyLine(int x) {
		if (x > 0) {
			--x; ++x;
		}
	}
}