package com.etk2000.checkstyle.inputs.preferstandardcharsets;

// === case: for_name_and_literal_on_one_line ===
// imports: java.nio.charset.Charset
// imports: java.nio.charset.StandardCharsets
// imports: java.util.List
class InputStandardCharsetsForNameAndLiteralOnOneLineSliceViolation {
	List<Object> m(byte[] data, Charset fallback) throws Exception {
		final var a = List.of(StandardCharsets.UTF_8, new String(data, StandardCharsets.US_ASCII));
		return List.of(new String(data, StandardCharsets.UTF_8), StandardCharsets.US_ASCII, a, fallback);
	}
}
// === end ===

// === case: for_name_argument_on_its_own_line ===
// skip-reason: cannot replace the 'Charset.forName' call: it spans more than one line
// imports: java.nio.charset.Charset
class InputStandardCharsetsForNameArgumentOnItsOwnLineSliceViolation {
	Charset m() {
		return Charset.forName(
				"UTF-8"
		);
	}
}
// === end ===

// === case: for_name_as_charset_argument ===
// imports: java.nio.charset.Charset
// imports: java.nio.charset.StandardCharsets
class InputStandardCharsetsForNameAsCharsetArgumentSliceViolation {
	String m(byte[] data, Charset fallback) {
		return new String(data, StandardCharsets.UTF_8);
	}
}
// === end ===

// === case: for_name_chained ===
// imports: java.nio.charset.Charset
// imports: java.nio.charset.StandardCharsets
class InputStandardCharsetsForNameChainedSliceViolation {
	Charset m() {
		final var name = StandardCharsets.UTF_8.name();
		return Charset.forName(name);
	}
}
// === end ===

// === case: for_name_chained_statement ===
// imports: java.nio.charset.Charset
// imports: java.nio.charset.StandardCharsets
class InputStandardCharsetsForNameChainedStatementSliceViolation {
	void m(Charset fallback) {
		StandardCharsets.UTF_8.aliases();
	}
}
// === end ===

// === case: for_name_comment_inside_call ===
// skip-reason: cannot replace the 'Charset.forName' call: a comment sits inside it
// imports: java.nio.charset.Charset
class InputStandardCharsetsForNameCommentInsideCallSliceViolation {
	void m(Charset fallback) {
		final var a = Charset.forName(/* c */ "UTF-8");
		final var b = Charset.forName("UTF-8" /* c */);
		final var c = Charset./* c */forName("UTF-8");
		final var d = Charset /* c */.forName("UTF-8");
		final var e = Charset.forName /* c */("UTF-8");
	}
}
// === end ===

// === case: for_name_comment_like_sibling_literals ===
// imports: java.nio.charset.Charset
// imports: java.nio.charset.StandardCharsets
// imports: java.util.List
class InputStandardCharsetsForNameCommentLikeSiblingLiteralsSliceViolation {
	List<Object> m(Charset fallback) {
		return List.of("/*", StandardCharsets.UTF_8, "*/", fallback);
	}
}
// === end ===

// === case: for_name_comments_outside_call ===
// imports: java.nio.charset.Charset
// imports: java.nio.charset.StandardCharsets
class InputStandardCharsetsForNameCommentsOutsideCallSliceViolation {
	void m(Charset fallback) {
		final var a = /* d */ StandardCharsets.UTF_8;
		final var b = StandardCharsets.UTF_8 /* c */.name();
		final var c = StandardCharsets.UTF_8; /* trailing */
	}
}
// === end ===

// === case: for_name_every_constant_and_alias ===
// imports: java.nio.charset.Charset
// imports: java.nio.charset.StandardCharsets
class InputStandardCharsetsForNameEveryConstantAndAliasSliceViolation {
	void m(Charset fallback) {
		final var a = StandardCharsets.US_ASCII;
		final var b = StandardCharsets.ISO_8859_1;
		final var c = StandardCharsets.UTF_8;
		final var d = StandardCharsets.UTF_16BE;
		final var e = StandardCharsets.UTF_16LE;
		final var f = StandardCharsets.UTF_16;
		final var g = StandardCharsets.ISO_8859_1;
		final var h = StandardCharsets.UTF_8;
	}
}
// === end ===

// === case: for_name_field_initializer_and_lambda ===
// imports: java.nio.charset.Charset
// imports: java.nio.charset.StandardCharsets
// imports: java.util.function.Supplier
class InputStandardCharsetsForNameFieldInitializerAndLambdaSliceViolation {
	static final Charset DEFAULT = StandardCharsets.UTF_8;

	final Supplier<String> supplier = () -> StandardCharsets.US_ASCII.name();
}
// === end ===

// === case: for_name_field_named_for_name_and_method_named_charset ===
// imports: java.nio.charset.Charset
// imports: java.nio.charset.StandardCharsets
// imports: static java.nio.charset.Charset.forName
class InputStandardCharsetsForNameFieldNamedForNameAndMethodNamedCharsetSliceViolation {
	final Object forName = "field";

	Charset Charset() {
		return StandardCharsets.UTF_8;
	}

	Charset m() {
		return StandardCharsets.US_ASCII;
	}
}
// === end ===

// === case: for_name_fully_qualified_receiver ===
// imports: java.nio.charset.StandardCharsets
class InputStandardCharsetsForNameFullyQualifiedReceiverSliceViolation {
	Object m() {
		return StandardCharsets.UTF_8;
	}
}
// === end ===

// === case: for_name_inside_each_type_kind ===
// imports: java.nio.charset.Charset
// imports: java.nio.charset.StandardCharsets
class InputStandardCharsetsForNameInsideEachTypeKindSliceViolation {
	enum InEnum {
		A;

		Charset m() {
			return StandardCharsets.UTF_8;
		}
	}

	interface InInterface {
		default Charset m() {
			return StandardCharsets.UTF_8;
		}
	}

	record InRecord() {
		Charset m() {
			return StandardCharsets.UTF_8;
		}
	}

	@interface InAnnotation {
		Charset DEFAULT = StandardCharsets.UTF_8;
	}
}
// === end ===

// === case: for_name_local_class_declared_after_call ===
// imports: java.nio.charset.Charset
// imports: java.nio.charset.StandardCharsets
class InputStandardCharsetsForNameLocalClassDeclaredAfterCallSliceViolation {
	Object m(Charset fallback) {
		final var charset = StandardCharsets.UTF_8;
		class Charset {
			Object name() {
				return "local";
			}
		}

		return charset.equals(fallback) ? charset : new Charset().name();
	}
}
// === end ===

// === case: for_name_local_class_named_in_its_member_header ===
// imports: java.nio.charset.Charset
// imports: java.nio.charset.StandardCharsets
class InputStandardCharsetsForNameLocalClassNamedInItsMemberHeaderSliceViolation {
	void m() {
		class Local {
			class Inner extends Local {
				Charset charset() {
					return StandardCharsets.UTF_8;
				}
			}
		}
	}
}
// === end ===

// === case: for_name_nested ===
// imports: java.nio.charset.Charset
// imports: java.nio.charset.StandardCharsets
class InputStandardCharsetsForNameNestedSliceViolation {
	Charset m() {
		return Charset.forName(StandardCharsets.UTF_8.name());
	}
}
// === end ===

// === case: for_name_paren_char_literals ===
// imports: java.nio.charset.Charset
// imports: java.nio.charset.StandardCharsets
// imports: java.util.List
class InputStandardCharsetsForNameParenCharLiteralsSliceViolation {
	List<Object> m(Charset fallback) {
		return List.of('(', StandardCharsets.UTF_8, ')', fallback);
	}
}
// === end ===

// === case: for_name_qualifier_split_across_lines ===
// skip-reason: cannot replace the 'Charset.forName' call: it spans more than one line
class InputStandardCharsetsForNameQualifierSplitAcrossLinesSliceViolation {
	Object m() {
		return java.nio.charset
				.Charset.forName("UTF-8");
	}
}
// === end ===

// === case: for_name_receiver_on_its_own_line ===
// skip-reason: cannot replace the 'Charset.forName' call: it spans more than one line
// imports: java.nio.charset.Charset
class InputStandardCharsetsForNameReceiverOnItsOwnLineSliceViolation {
	Charset m() {
		return Charset
				.forName("UTF-8");
	}
}
// === end ===

// === case: for_name_sibling_member_declares_charset ===
// imports: java.nio.charset.Charset
// imports: java.nio.charset.StandardCharsets
class InputStandardCharsetsForNameSiblingMemberDeclaresCharsetSliceViolation {
	static class Holder {
		static class Charset {
		}
	}

	Charset m() {
		return StandardCharsets.UTF_8;
	}
}
// === end ===

// === case: for_name_statement_positions ===
// skip-reason: cannot replace the 'Charset.forName' call: it stands alone as a statement or lambda body, where a bare constant may not compile
// imports: java.nio.charset.Charset
// imports: java.util.function.Supplier
class InputStandardCharsetsForNameStatementPositionsSliceViolation {
	static {
		Charset.forName("UTF-8");
	}

	final Runnable block = () -> {
		Charset.forName("UTF-8");
	};
	final Runnable runnable = () -> Charset.forName("UTF-8");
	final Supplier<Charset> supplier = () -> Charset.forName("US-ASCII");

	void m(boolean flag, int value) {
		Charset.forName("UTF-8");
		if (flag)
			Charset.forName("UTF-8");
		else
			Charset.forName("US-ASCII");
		while (flag)
			Charset.forName("UTF-8");
		for (Charset.forName("UTF-8"); flag; Charset.forName("US-ASCII"))
			System.out.println(value);
		for (var i = 0; i < value; ++i)
			Charset.forName("UTF-8");
		for (var item : new int[]{value})
			Charset.forName("US-ASCII");
		do Charset.forName("UTF-8");
		while (flag);
		label: Charset.forName("UTF-8");
		switch (value) {
			case 1 -> Charset.forName("UTF-8");
			default -> System.out.println(value);
		}
		switch (value) {
			case 1:
				Charset.forName("UTF-8");
			case 2:
				System.out.println(value);
				break;

			default:
				System.out.println(value);
		}
	}
}
// === end ===

// === case: for_name_static_import ===
// imports: java.nio.charset.Charset
// imports: java.nio.charset.StandardCharsets
// imports: static java.nio.charset.Charset.forName
class InputStandardCharsetsForNameStaticImportSliceViolation {
	Charset m() {
		return StandardCharsets.UTF_8;
	}
}
// === end ===

// === case: for_name_two_on_one_line ===
// imports: java.nio.charset.Charset
// imports: java.nio.charset.StandardCharsets
// imports: java.util.List
class InputStandardCharsetsForNameTwoOnOneLineSliceViolation {
	List<Charset> m(Charset fallback) {
		return List.of(StandardCharsets.UTF_8, StandardCharsets.US_ASCII, fallback);
	}
}
// === end ===

// === case: for_name_utf_8 ===
// imports: java.nio.charset.Charset
// imports: java.nio.charset.StandardCharsets
class InputStandardCharsetsForNameUtf8SliceViolation {
	Charset m() {
		return StandardCharsets.UTF_8;
	}
}
// === end ===

// === case: for_name_whitespace_inside_call ===
// imports: java.nio.charset.Charset
// imports: java.nio.charset.StandardCharsets
class InputStandardCharsetsForNameWhitespaceInsideCallSliceViolation {
	void m(Charset fallback) {
		final var a = StandardCharsets.UTF_8;
		final var b = StandardCharsets.UTF_8;
		final var c = StandardCharsets.UTF_8;
	}
}
// === end ===