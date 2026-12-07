package com.etk2000.checkstyle.inputs.braceownline;

// === case: lambda_block ===
class InputBraceOwnLineLambdaBlockSliceViolation {
	void m() {
		final Runnable r = () -> // violation: Opening brace must be on the same line as its header.
		{
			System.out.println("a");
			System.out.println("b");
		};
		r.run();
	}
}
// === end ===

// === case: lambda_multi_params ===
// imports: java.util.Map
class InputBraceOwnLineLambdaMultiParamsSliceViolation {
	void m(Map<String, String> map) {
		map.forEach((k, v) -> // violation: Opening brace must be on the same line as its header.
		{
			System.out.println(k);
			System.out.println(v);
		});
	}
}
// === end ===

// === case: lambda_nested ===
// imports: java.util.function.Function
class InputBraceOwnLineLambdaNestedSliceViolation {
	void m() {
		final Function<Integer, Function<Integer, Integer>> f = x -> // violation: Opening brace must be on the same line as its header.
		{
			System.out.println(x);
			return y -> // violation: Opening brace must be on the same line as its header.
			{
				System.out.println(y);
				return x + y;
			};
		};
		System.out.println(f);
	}
}
// === end ===

// === case: lambda_single_param ===
// imports: java.util.List
class InputBraceOwnLineLambdaSingleParamSliceViolation {
	void m(List<String> list, int x) {
		list.forEach(item -> // violation: Opening brace must be on the same line as its header.
		{
			System.out.println(item);
			System.out.println(x);
		});
	}
}
// === end ===

// === case: lambda_var_params ===
// imports: java.util.Map
class InputBraceOwnLineLambdaVarParamsSliceViolation {
	void m(Map<String, String> map) {
		map.forEach((var k, var v) -> // violation: Opening brace must be on the same line as its header.
		{
			System.out.println(k);
			System.out.println(v);
		});
	}
}
// === end ===

// === case: local_class ===
class InputBraceOwnLineLocalClassSliceViolation {
	void m() {
		class Local // violation: Opening brace must be on the same line as its header.
		{
			int a;
		}

		System.out.println(new Local().a);
	}
}
// === end ===

// === case: local_class_annotated ===
class InputBraceOwnLineLocalClassAnnotatedSliceViolation {
	void m() {
		@SuppressWarnings("unused")
		class Local // violation: Opening brace must be on the same line as its header.
		{
			int a;
		}

		System.out.println(new Local().a);
	}
}
// === end ===

// === case: local_enum ===
class InputBraceOwnLineLocalEnumSliceViolation {
	void m() {
		enum Local // violation: Opening brace must be on the same line as its header.
		{
			A
		}

		System.out.println(Local.A);
	}
}
// === end ===

// === case: method ===
class InputBraceOwnLineMethodSliceViolation {
	void allman(int x) // violation: Opening brace must be on the same line as its header.
	{
		--x;
	}
}
// === end ===

// === case: method_annotated ===
class InputBraceOwnLineMethodAnnotatedSliceViolation {
	@Override
	public String toString() // violation: Opening brace must be on the same line as its header.
	{
		return "";
	}
}
// === end ===

// === case: method_empty_body ===
class InputBraceOwnLineMethodEmptyBodySliceViolation {
	void noop() // violation: Opening brace must be on the same line as its header.
	{
	}
}
// === end ===

// === case: method_empty_braces ===
class InputBraceOwnLineMethodEmptyBracesSliceViolation {
	void noop() // violation: Opening brace must be on the same line as its header.
	{}
}
// === end ===

// === case: method_multiline_params ===
class InputBraceOwnLineMethodMultilineParamsSliceViolation {
	void m( // violation: Opening brace must be on the same line as its header.
			int a,
			int b
	)
	{
		System.out.println(a + b);
	}
}
// === end ===

// === case: method_throws_next_line ===
// imports: java.io.IOException
class InputBraceOwnLineMethodThrowsNextLineSliceViolation {
	void read() // violation: Opening brace must be on the same line as its header.
			throws IOException
	{
		throw new IOException();
	}
}
// === end ===

// === case: method_with_allman_if ===
class InputBraceOwnLineMethodWithAllmanIfSliceViolation {
	void m(int x) // violation: Opening brace must be on the same line as its header.
	{
		if (x > 0) // violation: Opening brace must be on the same line as its header.
		{
			--x;
			++x;
		}
	}
}
// === end ===

// === case: mixed_tab_space_indent ===
class InputBraceOwnLineMixedTabSpaceIndentSliceViolation {
	void m(int x) {
		if (x > 0) // violation: Opening brace must be on the same line as its header.
	        {
	        	--x;
	        	++x;
	        }
	}
}
// === end ===

// === case: multi_catch ===
class InputBraceOwnLineMultiCatchSliceViolation {
	void m() {
		try {
			System.out.println("a");
		}
		catch (IllegalStateException | IllegalArgumentException e) // violation: Opening brace must be on the same line as its header.
		{
			System.out.println(e);
		}
	}
}
// === end ===

// === case: multiline_block_comment_between ===
class InputBraceOwnLineMultilineBlockCommentBetweenSliceViolation {
	void m(int x) {
		if (x > 0) // violation: Opening brace must be on the same line as its header.
		/* a
			b */
		{
			--x;
			++x;
		}
	}
}
// === end ===

// === case: multiline_header ===
class InputBraceOwnLineMultilineHeaderSliceViolation {
	void m(boolean a, boolean b, int x) {
		if (a // violation: Opening brace must be on the same line as its header.
				&& b)
		{
			--x;
			++x;
		}
	}
}
// === end ===

// === case: multiline_header_trailing_comment ===
class InputBraceOwnLineMultilineHeaderTrailingCommentSliceViolation {
	void m(boolean a, boolean b, int x) {
		if (a // violation: Opening brace must be on the same line as its header.
				&& b) // why
		{
			--x;
			++x;
		}
	}
}
// === end ===

// === case: nested_class ===
class InputBraceOwnLineNestedClassSliceViolation {
	static class Inner<T extends Comparable<T>> // violation: Opening brace must be on the same line as its header.
	{
		T a;
	}
}
// === end ===

// === case: nested_try ===
class InputBraceOwnLineNestedTrySliceViolation {
	void m() {
		try // violation: Opening brace must be on the same line as its header.
		{
			try // violation: Opening brace must be on the same line as its header.
			{
				Thread.sleep(1);
			}
			finally {
				System.out.println("inner");
			}
		}
		catch (InterruptedException e) {
			System.out.println(e);
		}
	}
}
// === end ===

// === case: nested_two_sites ===
class InputBraceOwnLineNestedTwoSitesSliceViolation {
	void m(int x) {
		for (var i = 0; i < x; ++i) // violation: Opening brace must be on the same line as its header.
		{
			if (i > 1) // violation: Opening brace must be on the same line as its header.
			{
				System.out.println(i);
				System.out.println(x);
			}
		}
	}
}
// === end ===

// === case: one_line_block ===
class InputBraceOwnLineOneLineBlockSliceViolation {
	void m(int x) {
		if (x > 0) // violation: Opening brace must be on the same line as its header.
		{ --x; ++x; }
	}
}
// === end ===

// === case: one_line_block_single_statement ===
class InputBraceOwnLineOneLineBlockSingleStatementSliceViolation {
	void m(int x) {
		if (x > 0) // violation: Opening brace must be on the same line as its header.
		{ --x; }
	}
}
// === end ===

// === case: receiver_parameter ===
class InputBraceOwnLineReceiverParameterSliceViolation {
	void m(InputBraceOwnLineReceiverParameterSliceViolation this) // violation: Opening brace must be on the same line as its header.
	{
		System.out.println(this);
	}
}
// === end ===

// === case: record_method ===
class InputBraceOwnLineRecordMethodSliceViolation {
	record R(int a) {
		int twice() // violation: Opening brace must be on the same line as its header.
		{
			return a * 2;
		}
	}
}
// === end ===

// === case: sealed_class_permits_multiline ===
class InputBraceOwnLineSealedClassPermitsMultilineSliceViolation {
	abstract static sealed class S // violation: Opening brace must be on the same line as its header.
			permits P
	{
		int a;
	}

	static final class P extends S {}
}
// === end ===

// === case: shallower_indent ===
class InputBraceOwnLineShallowerIndentSliceViolation {
	void m(int x) {
		if (x > 0) // violation: Opening brace must be on the same line as its header.
	{
		--x;
		++x;
	}
	}
}
// === end ===

// === case: single_statement_spanning_lines ===
class InputBraceOwnLineSingleStatementSpanningLinesSliceViolation {
	void m(int[] arr) {
		if (arr != null) // violation: Opening brace must be on the same line as its header.
		{
			arr = new int[] {
			};
		}
	}
}
// === end ===

// === case: statement_on_brace_line_multi ===
class InputBraceOwnLineStatementOnBraceLineMultiSliceViolation {
	void m(int x) {
		if (x > 0) // violation: Opening brace must be on the same line as its header.
		{ --x;
			++x;
		}
	}
}
// === end ===

// === case: static_initializer ===
class InputBraceOwnLineStaticInitializerSliceViolation {
	static int count;

	static // violation: Opening brace must be on the same line as its header.
	{
		count = 1;
	}
}
// === end ===

// === case: switch_empty ===
class InputBraceOwnLineSwitchEmptySliceViolation {
	void m(int x) {
		switch (x) // violation: Opening brace must be on the same line as its header.
		{
		}
	}
}
// === end ===

// === case: switch_expression ===
class InputBraceOwnLineSwitchExpressionSliceViolation {
	void m(int x) {
		final var y = switch (x) // violation: Opening brace must be on the same line as its header.
		{
			case 1 -> 2;
			default -> 3;
		};
		System.out.println(y);
	}
}
// === end ===

// === case: switch_rule_block ===
class InputBraceOwnLineSwitchRuleBlockSliceViolation {
	void m(int x, int y) {
		switch (x) {
			case 1 -> // violation: Opening brace must be on the same line as its header.
			{
				--x;
				++y;
			}
			default -> ++x;
		}
	}
}
// === end ===

// === case: switch_rule_block_default ===
class InputBraceOwnLineSwitchRuleBlockDefaultSliceViolation {
	void m(int x, int y) {
		switch (x) {
			case 1 -> ++x;
			default -> // violation: Opening brace must be on the same line as its header.
			{
				--x;
				++y;
			}
		}
	}
}
// === end ===

// === case: switch_statement_arrow ===
class InputBraceOwnLineSwitchStatementArrowSliceViolation {
	void m(int x) {
		switch (x) // violation: Opening brace must be on the same line as its header.
		{
			case 1 -> --x;
			default -> ++x;
		}
	}
}
// === end ===

// === case: switch_statement_colon ===
class InputBraceOwnLineSwitchStatementColonSliceViolation {
	void m(int x, int y) {
		switch (x) // violation: Opening brace must be on the same line as its header.
		{
			case 1:
				--x;
			case 2:
				++y;
				break;

			default:
				++x;
		}
	}
}
// === end ===

// === case: synchronized_method ===
class InputBraceOwnLineSynchronizedMethodSliceViolation {
	synchronized void m() // violation: Opening brace must be on the same line as its header.
	{
		System.out.println("m");
	}
}
// === end ===

// === case: synchronized_single_statement ===
class InputBraceOwnLineSynchronizedSingleStatementSliceViolation {
	void m(int x) {
		synchronized (this) // violation: Opening brace must be on the same line as its header.
		{
			--x;
		}
	}
}
// === end ===

// === case: top_level_class ===
class InputBraceOwnLineTopLevelClassSliceViolation // violation: Opening brace must be on the same line as its header.
{
	int a;
}
// === end ===

// === case: try_catch_finally ===
class InputBraceOwnLineTryCatchFinallySliceViolation {
	void m() {
		try // violation: Opening brace must be on the same line as its header.
		{
			Thread.sleep(1);
		}
		catch (InterruptedException e) // violation: Opening brace must be on the same line as its header.
		{
			System.out.println(e);
		}
		finally // violation: Opening brace must be on the same line as its header.
		{
			System.out.println("done");
		}
	}
}
// === end ===

// === case: try_single_statement ===
class InputBraceOwnLineTrySingleStatementSliceViolation {
	void m() {
		try // violation: Opening brace must be on the same line as its header.
		{
			Thread.sleep(1);
		}
		catch (InterruptedException e) {
			System.out.println(e);
		}
	}
}
// === end ===

// === case: try_with_existing_resource ===
// imports: java.io.IOException
// imports: java.io.InputStream
class InputBraceOwnLineTryWithExistingResourceSliceViolation {
	void m(InputStream in) throws IOException {
		try (in) // violation: Opening brace must be on the same line as its header.
		{
			System.out.println(in.read());
		}
	}
}
// === end ===

// === case: try_with_resources ===
// imports: java.io.IOException
// imports: java.io.InputStream
class InputBraceOwnLineTryWithResourcesSliceViolation {
	void m() throws IOException {
		try (var in = open()) // violation: Opening brace must be on the same line as its header.
		{
			System.out.println(in.read());
		}
	}

	InputStream open() {
		return InputStream.nullInputStream();
	}
}
// === end ===

// === case: try_with_resources_multiline_header ===
// imports: java.io.IOException
// imports: java.io.InputStream
class InputBraceOwnLineTryWithResourcesMultilineHeaderSliceViolation {
	void m() throws IOException {
		try (var a = open(); // violation: Opening brace must be on the same line as its header.
				var b = open())
		{
			System.out.println(a.read() + b.read());
		}
	}

	InputStream open() {
		return InputStream.nullInputStream();
	}
}
// === end ===

// === case: while_empty_block ===
class InputBraceOwnLineWhileEmptyBlockSliceViolation {
	void m(int x) {
		while (x > 0) // violation: Opening brace must be on the same line as its header.
		{
		}
	}
}
// === end ===

// === case: while_multi_statement ===
class InputBraceOwnLineWhileMultiStatementSliceViolation {
	void m(int x) {
		while (x > 0) // violation: Opening brace must be on the same line as its header.
		{
			--x;
			System.out.println(x);
		}
	}
}
// === end ===