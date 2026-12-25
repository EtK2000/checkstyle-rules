package com.etk2000.checkstyle.inputs.braceownline;

// === case: annotation_type ===
class InputBraceOwnLineAnnotationTypeSliceViolation {
	@interface A // violation: Opening brace must be on the same line as its header.
	{
		int value();
	}
}
// === end ===

// === case: anonymous_class ===
class InputBraceOwnLineAnonymousClassSliceViolation {
	void m() {
		final Object o = new Object() // violation: Opening brace must be on the same line as its header.
		{
			@Override
			public String toString() {
				return "";
			}
		};
		System.out.println(o);
	}
}
// === end ===

// === case: anonymous_class_call_argument ===
class InputBraceOwnLineAnonymousClassCallArgumentSliceViolation {
	void m() {
		System.out.println(new Object() // violation: Opening brace must be on the same line as its header.
		{
			@Override
			public String toString() {
				return "";
			}
		});
	}
}
// === end ===

// === case: anonymous_class_ctor_args ===
class InputBraceOwnLineAnonymousClassCtorArgsSliceViolation {
	void m() {
		final Thread t = new Thread("t") // violation: Opening brace must be on the same line as its header.
		{
			@Override
			public void run() {
				System.out.println(getName());
			}
		};
		t.start();
	}
}
// === end ===

// === case: anonymous_class_empty ===
class InputBraceOwnLineAnonymousClassEmptySliceViolation {
	void m() {
		final var o = new Object() // violation: Opening brace must be on the same line as its header.
		{};
		System.out.println(o);
	}
}
// === end ===

// === case: anonymous_class_generic_double_brace ===
class InputBraceOwnLineAnonymousClassGenericDoubleBraceSliceViolation {
	void m() {
		final var local = new ThreadLocal<String>() // violation: Opening brace must be on the same line as its header.
		{
			{
				set("a");
			}
		};
		System.out.println(local);
	}
}
// === end ===

// === case: between_comment_and_brace_line_comment ===
class InputBraceOwnLineBetweenCommentAndBraceLineCommentSliceViolation {
	void m(int x) {
		if (x > 0) // violation: Opening brace must be on the same line as its header.
			// m
		{ // b
			--x;
			++x;
		}
	}
}
// === end ===

// === case: between_comment_and_brace_line_opens_block_comment ===
class InputBraceOwnLineBetweenCommentAndBraceLineOpensBlockCommentSliceViolation {
	void m(int x) {
		if (x > 0) // violation: Opening brace must be on the same line as its header.
		/* m */
		{ /* a
			b */
			--x;
			++x;
		}
	}
}
// === end ===

// === case: between_comment_and_one_line_block ===
class InputBraceOwnLineBetweenCommentAndOneLineBlockSliceViolation {
	void m(int x) {
		if (x > 0) // violation: Opening brace must be on the same line as its header.
			// m
		{ --x; ++x; }
	}
}
// === end ===

// === case: between_comment_continuation_not_indented ===
class InputBraceOwnLineBetweenCommentContinuationNotIndentedSliceViolation {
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

// === case: between_line_comment_and_brace_line_opens_block_comment ===
class InputBraceOwnLineBetweenLineCommentAndBraceLineOpensBlockCommentSliceViolation {
	void m(int x) {
		if (x > 0) // violation: Opening brace must be on the same line as its header.
			// m
		{ /* a
			b */
			--x;
			++x;
		}
	}
}
// === end ===

// === case: blank_line_between ===
class InputBraceOwnLineBlankLineBetweenSliceViolation {
	void m(int x) {
		if (x > 0) // violation: Opening brace must be on the same line as its header.

		{
			--x;
			++x;
		}
	}
}
// === end ===

// === case: block_comment_line_between ===
class InputBraceOwnLineBlockCommentLineBetweenSliceViolation {
	void m(int x) {
		if (x > 0) // violation: Opening brace must be on the same line as its header.
		/* why */
		{
			--x;
			++x;
		}
	}
}
// === end ===

// === case: both_line_comments ===
class InputBraceOwnLineBothLineCommentsSliceViolation {
	void m(int x) {
		if (x > 0) // a // violation: Opening brace must be on the same line as its header.
		{ // b
			--x;
			++x;
		}
	}
}
// === end ===

// === case: brace_line_block_comment ===
class InputBraceOwnLineBraceLineBlockCommentSliceViolation {
	void m(int x) {
		if (x > 0) // violation: Opening brace must be on the same line as its header.
		{ /* why */
			--x;
			++x;
		}
	}
}
// === end ===

// === case: brace_line_comment ===
class InputBraceOwnLineBraceLineCommentSliceViolation {
	void m(int x) {
		if (x > 0) // violation: Opening brace must be on the same line as its header.
		{ // why
			--x;
			++x;
		}
	}
}
// === end ===

// === case: brace_line_directive ===
class InputBraceOwnLineBraceLineDirectiveSliceViolation {
	void m(int x) {
		if (check(x)) // violation: Opening brace must be on the same line as its header.
		{ // NOSONAR
			--x;
			++x;
		}
		if (check(x)) // violation: Opening brace must be on the same line as its header.
		{ // region Tuning
			--x;
			++x;
		}
		if (check(x)) // violation: Opening brace must be on the same line as its header.
		{ /* NOSONAR */ --x;
			++x;
		}
	}
}
// === end ===

// === case: brace_line_directive_every_construct ===
class InputBraceOwnLineBraceLineDirectiveEveryConstructSliceViolation {
	class Inner // violation: Opening brace must be on the same line as its header.
	{ // NOSONAR
		private int count;
	}

	void m(int x) // violation: Opening brace must be on the same line as its header.
	{ // NOSONAR
		switch (x) // violation: Opening brace must be on the same line as its header.
		{ // NOSONAR
			case 1 -> --x;
			default -> ++x;
		}
		try // violation: Opening brace must be on the same line as its header.
		{ // NOSONAR
			--x;
		}
		finally {
			++x;
		}
	}
}
// === end ===

// === case: catch_annotated_param ===
class InputBraceOwnLineCatchAnnotatedParamSliceViolation {
	void m() {
		try {
			System.out.println("a");
		}
		catch (@SuppressWarnings("unused") RuntimeException e) // violation: Opening brace must be on the same line as its header.
		{
			System.out.println("b");
		}
	}
}
// === end ===

// === case: catch_single_statement ===
class InputBraceOwnLineCatchSingleStatementSliceViolation {
	void m() {
		try {
			Thread.sleep(1);
		}
		catch (InterruptedException e) // violation: Opening brace must be on the same line as its header.
		{
			System.out.println(e);
		}
	}
}
// === end ===

// === case: class_extends_implements_multiline ===
class InputBraceOwnLineClassExtendsImplementsMultilineSliceViolation {
	abstract static class A // violation: Opening brace must be on the same line as its header.
			extends Object
			implements Runnable
	{
		int a;
	}
}
// === end ===

// === case: comment_between_and_statement_on_brace_line ===
class InputBraceOwnLineCommentBetweenAndStatementOnBraceLineSliceViolation {
	void m(int x) {
		if (x > 0) // violation: Opening brace must be on the same line as its header.
			// m
		{ --x;
			++x;
		}
	}
}
// === end ===

// === case: comment_line_between ===
class InputBraceOwnLineCommentLineBetweenSliceViolation {
	void m(int x) {
		if (x > 0) // violation: Opening brace must be on the same line as its header.
			// why
		{
			--x;
			++x;
		}
	}
}
// === end ===

// === case: compact_constructor ===
class InputBraceOwnLineCompactConstructorSliceViolation {
	record R(int a) {
		R // violation: Opening brace must be on the same line as its header.
		{
			if (a < 0)
				throw new IllegalArgumentException();
		}
	}
}
// === end ===

// === case: constructor ===
class InputBraceOwnLineConstructorSliceViolation {
	private int a;

	InputBraceOwnLineConstructorSliceViolation(int a) // violation: Opening brace must be on the same line as its header.
	{
		this.a = a;
	}
}
// === end ===

// === case: cuddled_else_multi_statement ===
class InputBraceOwnLineCuddledElseMultiStatementSliceViolation {
	void m(int x) {
		if (x > 0) {
			--x;
			++x;
		} else // violation: Opening brace must be on the same line as its header.
		{
			++x;
			--x;
		}
	}
}
// === end ===

// === case: declaration_body ===
class InputBraceOwnLineDeclarationBodySliceViolation {
	void m(int x) {
		if (x > 0) // violation: Opening brace must be on the same line as its header.
		{
			final var ownLineBrace = x + 1;
		}
	}
}
// === end ===

// === case: do_cuddled_while ===
class InputBraceOwnLineDoCuddledWhileSliceViolation {
	void m(int x, int y) {
		do // violation: Opening brace must be on the same line as its header.
		{
			--x;
			++y;
		} while (x > 0);
	}
}
// === end ===

// === case: do_multi_statement ===
class InputBraceOwnLineDoMultiStatementSliceViolation {
	void m(int x, int y) {
		do // violation: Opening brace must be on the same line as its header.
		{
			--x;
			++y;
		}
		while (x > 0);
	}
}
// === end ===

// === case: double_nested_class ===
class InputBraceOwnLineDoubleNestedClassSliceViolation {
	static class Outer // violation: Opening brace must be on the same line as its header.
	{
		static class Inner // violation: Opening brace must be on the same line as its header.
		{
			int a;
		}
	}
}
// === end ===

// === case: else_if_multi_statement ===
class InputBraceOwnLineElseIfMultiStatementSliceViolation {
	void m(int x) {
		if (x > 0) {
			--x;
			++x;
		}
		else if (x < 0) // violation: Opening brace must be on the same line as its header.
		{
			++x;
			--x;
		}
	}
}
// === end ===

// === case: else_multi_statement ===
class InputBraceOwnLineElseMultiStatementSliceViolation {
	void m(int x) {
		if (x > 0) {
			--x;
			++x;
		}
		else // violation: Opening brace must be on the same line as its header.
		{
			++x;
			--x;
		}
	}
}
// === end ===

// === case: enum_decl ===
class InputBraceOwnLineEnumDeclSliceViolation {
	enum E // violation: Opening brace must be on the same line as its header.
	{
		A,
		B
	}
}
// === end ===

// === case: enum_implements ===
class InputBraceOwnLineEnumImplementsSliceViolation {
	enum E implements Runnable // violation: Opening brace must be on the same line as its header.
	{
		A;

		@Override
		public void run() {
			System.out.println(this);
		}
	}
}
// === end ===

// === case: finally_single_statement ===
class InputBraceOwnLineFinallySingleStatementSliceViolation {
	void m() {
		try {
			System.out.println("a");
		}
		finally // violation: Opening brace must be on the same line as its header.
		{
			System.out.println("done");
		}
	}
}
// === end ===

// === case: for_each_multi_statement ===
// imports: java.util.List
class InputBraceOwnLineForEachMultiStatementSliceViolation {
	void m(List<String> list) {
		for (var item : list) // violation: Opening brace must be on the same line as its header.
		{
			System.out.println(item);
			System.out.println(list);
		}
	}
}
// === end ===

// === case: for_multi_statement ===
class InputBraceOwnLineForMultiStatementSliceViolation {
	void m(int x) {
		for (var i = 0; i < x; ++i) // violation: Opening brace must be on the same line as its header.
		{
			System.out.println(i);
			System.out.println(x);
		}
	}
}
// === end ===

// === case: generic_method ===
// imports: java.util.List
class InputBraceOwnLineGenericMethodSliceViolation {
	<T> T first(List<T> list) // violation: Opening brace must be on the same line as its header.
	{
		return list.getFirst();
	}
}
// === end ===

// === case: gnu_indent ===
class InputBraceOwnLineGnuIndentSliceViolation {
	void m(int x) {
		if (x > 0) // violation: Opening brace must be on the same line as its header.
			{
				--x;
				++x;
			}
	}
}
// === end ===

// === case: gnu_indent_blank_line_in_body ===
class InputBraceOwnLineGnuIndentBlankLineInBodySliceViolation {
	void m(int x) {
		if (x > 0) // violation: Opening brace must be on the same line as its header.
			{
				--x;

				++x;
			}
	}
}
// === end ===

// === case: gnu_indent_line_without_brace_indent ===
class InputBraceOwnLineGnuIndentLineWithoutBraceIndentSliceViolation {
	void m(int x) {
		if (x > 0) // violation: Opening brace must be on the same line as its header.
			{
				--x;
// note
				++x;
			}
	}
}
// === end ===

// === case: gnu_indent_one_line_block ===
class InputBraceOwnLineGnuIndentOneLineBlockSliceViolation {
	void m(int x) {
		if (x > 0) // violation: Opening brace must be on the same line as its header.
			{ --x; ++x; }
	}
}
// === end ===

// === case: gnu_indent_text_block_body ===
class InputBraceOwnLineGnuIndentTextBlockBodySliceViolation {
	void m(int x) {
		if (x > 0) // violation: Opening brace must be on the same line as its header.
			{
				final var s = """
						text
						""";
				System.out.println(s + x);
			}
	}
}
// === end ===

// === case: gnu_indent_text_block_content_unshiftable ===
// skip-reason: cannot re-indent the block: a text block's value would change
class InputBraceOwnLineGnuIndentTextBlockContentUnshiftableSliceViolation {
	void m(int x) {
		if (x > 0) // violation: Opening brace must be on the same line as its header.
			{
				final var s = """
text
						""";
				System.out.println(s + x);
			}
	}
}
// === end ===

// === case: if_comment_only_block ===
class InputBraceOwnLineIfCommentOnlyBlockSliceViolation {
	void m(int x) {
		if (x > 0) // violation: Opening brace must be on the same line as its header.
		{
			// todo
		}
	}
}
// === end ===

// === case: if_empty_block ===
class InputBraceOwnLineIfEmptyBlockSliceViolation {
	void m(int x) {
		if (x > 0) // violation: Opening brace must be on the same line as its header.
		{
		}
	}
}
// === end ===

// === case: if_multi_statement ===
class InputBraceOwnLineIfMultiStatementSliceViolation {
	void m(int x) {
		if (x > 0) // violation: Opening brace must be on the same line as its header.
		{
			--x;
			++x;
		}
	}
}
// === end ===

// === case: infinite_for ===
class InputBraceOwnLineInfiniteForSliceViolation {
	void m(int x) {
		for (;;) // violation: Opening brace must be on the same line as its header.
		{
			--x;
			if (x < 0)
				break;
		}
	}
}
// === end ===

// === case: inner_class ===
class InputBraceOwnLineInnerClassSliceViolation {
	class Inner // violation: Opening brace must be on the same line as its header.
	{
		int a;
	}
}
// === end ===

// === case: instance_initializer_not_reported ===
class InputBraceOwnLineInstanceInitializerNotReportedSlice {
	int field;

	{
		field = 1;
	}
}
// === end ===

// === case: interface_decl ===
class InputBraceOwnLineInterfaceDeclSliceViolation {
	interface I // violation: Opening brace must be on the same line as its header.
	{
		void run();
	}
}
// === end ===

// === case: interface_default_method ===
class InputBraceOwnLineInterfaceDefaultMethodSliceViolation {
	interface I {
		default void d() // violation: Opening brace must be on the same line as its header.
		{
			System.out.println("d");
		}
	}
}
// === end ===

// === case: interface_private_method ===
class InputBraceOwnLineInterfacePrivateMethodSliceViolation {
	interface I {
		private void p() // violation: Opening brace must be on the same line as its header.
		{
			System.out.println("p");
		}
	}
}
// === end ===

// === case: javadoc_between_header_and_brace ===
class InputBraceOwnLineJavadocBetweenHeaderAndBraceSliceViolation {
	void m() // violation: Opening brace must be on the same line as its header.
	/** why */
	{
		System.out.println("m");
	}
}
// === end ===

// === case: labeled_bare_block ===
class InputBraceOwnLineLabeledBareBlockSliceViolation {
	void m(int x) {
		check: // violation: Opening brace must be on the same line as its header.
		{
			if (x > 0)
				break check;
			--x;
		}
	}
}
// === end ===

// === case: labeled_for ===
class InputBraceOwnLineLabeledForSliceViolation {
	void m(int x) {
		outer:
		for (var i = 0; i < x; ++i) // violation: Opening brace must be on the same line as its header.
		{
			System.out.println(i);
			break outer;
		}
	}
}
// === end ===

// === case: labeled_for_same_line ===
class InputBraceOwnLineLabeledForSameLineSliceViolation {
	void m(int x) {
		outer: for (var i = 0; i < x; ++i) // violation: Opening brace must be on the same line as its header.
		{
			System.out.println(i);
			break outer;
		}
	}
}
// === end ===