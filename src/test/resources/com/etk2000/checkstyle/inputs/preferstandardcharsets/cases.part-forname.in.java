package com.etk2000.checkstyle.inputs.preferstandardcharsets;

// === case: for_name_and_literal_on_one_line ===
// imports: java.nio.charset.Charset
// imports: java.util.List
class InputStandardCharsetsForNameAndLiteralOnOneLineSliceViolation {
	List<Object> m(byte[] data, Charset fallback) throws Exception {
		final var a = List.of(Charset.forName("UTF-8"), new String(data, "US-ASCII")); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of 'Charset.forName("UTF-8")'. // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.US_ASCII' instead of "US-ASCII".
		return List.of(new String(data, "UTF-8"), Charset.forName("US-ASCII"), a, fallback); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of "UTF-8". // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.US_ASCII' instead of 'Charset.forName("US-ASCII")'.
	}
}
// === end ===

// === case: for_name_argument_on_its_own_line ===
// skip-reason: cannot replace the 'Charset.forName' call: it spans more than one line
// imports: java.nio.charset.Charset
class InputStandardCharsetsForNameArgumentOnItsOwnLineSliceViolation {
	Charset m() {
		return Charset.forName(
				"UTF-8" // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of 'Charset.forName("UTF-8")'.
		);
	}
}
// === end ===

// === case: for_name_as_charset_argument ===
// imports: java.nio.charset.Charset
class InputStandardCharsetsForNameAsCharsetArgumentSliceViolation {
	String m(byte[] data, Charset fallback) {
		return new String(data, Charset.forName("UTF-8")); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of 'Charset.forName("UTF-8")'.
	}
}
// === end ===

// === case: for_name_chained ===
// imports: java.nio.charset.Charset
class InputStandardCharsetsForNameChainedSliceViolation {
	Charset m() {
		final var name = Charset.forName("UTF-8").name(); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of 'Charset.forName("UTF-8")'.
		return Charset.forName(name);
	}
}
// === end ===

// === case: for_name_chained_statement ===
// imports: java.nio.charset.Charset
class InputStandardCharsetsForNameChainedStatementSliceViolation {
	void m(Charset fallback) {
		Charset.forName("UTF-8").aliases(); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of 'Charset.forName("UTF-8")'.
	}
}
// === end ===

// === case: for_name_comment_inside_call ===
// skip-reason: cannot replace the 'Charset.forName' call: a comment sits inside it
// imports: java.nio.charset.Charset
class InputStandardCharsetsForNameCommentInsideCallSliceViolation {
	void m(Charset fallback) {
		final var a = Charset.forName(/* c */ "UTF-8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of 'Charset.forName("UTF-8")'.
		final var b = Charset.forName("UTF-8" /* c */); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of 'Charset.forName("UTF-8")'.
		final var c = Charset./* c */forName("UTF-8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of 'Charset.forName("UTF-8")'.
		final var d = Charset /* c */.forName("UTF-8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of 'Charset.forName("UTF-8")'.
		final var e = Charset.forName /* c */("UTF-8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of 'Charset.forName("UTF-8")'.
	}
}
// === end ===

// === case: for_name_comment_like_sibling_literals ===
// imports: java.nio.charset.Charset
// imports: java.util.List
class InputStandardCharsetsForNameCommentLikeSiblingLiteralsSliceViolation {
	List<Object> m(Charset fallback) {
		return List.of("/*", Charset.forName("UTF-8"), "*/", fallback); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of 'Charset.forName("UTF-8")'.
	}
}
// === end ===

// === case: for_name_comments_outside_call ===
// imports: java.nio.charset.Charset
class InputStandardCharsetsForNameCommentsOutsideCallSliceViolation {
	void m(Charset fallback) {
		final var a = /* d */ Charset.forName("UTF-8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of 'Charset.forName("UTF-8")'.
		final var b = Charset.forName("UTF-8") /* c */.name(); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of 'Charset.forName("UTF-8")'.
		final var c = Charset.forName("UTF-8"); /* trailing */ // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of 'Charset.forName("UTF-8")'.
	}
}
// === end ===

// === case: for_name_every_constant_and_alias ===
// imports: java.nio.charset.Charset
class InputStandardCharsetsForNameEveryConstantAndAliasSliceViolation {
	void m(Charset fallback) {
		final var a = Charset.forName("US-ASCII"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.US_ASCII' instead of 'Charset.forName("US-ASCII")'.
		final var b = Charset.forName("ISO-8859-1"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.ISO_8859_1' instead of 'Charset.forName("ISO-8859-1")'.
		final var c = Charset.forName("UTF-8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of 'Charset.forName("UTF-8")'.
		final var d = Charset.forName("UTF-16BE"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_16BE' instead of 'Charset.forName("UTF-16BE")'.
		final var e = Charset.forName("UTF-16LE"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_16LE' instead of 'Charset.forName("UTF-16LE")'.
		final var f = Charset.forName("UTF-16"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_16' instead of 'Charset.forName("UTF-16")'.
		final var g = Charset.forName("latin1"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.ISO_8859_1' instead of 'Charset.forName("latin1")'.
		final var h = Charset.forName("utf8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of 'Charset.forName("utf8")'.
	}
}
// === end ===

// === case: for_name_field_initializer_and_lambda ===
// imports: java.nio.charset.Charset
// imports: java.util.function.Supplier
class InputStandardCharsetsForNameFieldInitializerAndLambdaSliceViolation {
	static final Charset DEFAULT = Charset.forName("UTF-8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of 'Charset.forName("UTF-8")'.

	final Supplier<String> supplier = () -> Charset.forName("US-ASCII").name(); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.US_ASCII' instead of 'Charset.forName("US-ASCII")'.
}
// === end ===

// === case: for_name_field_named_for_name_and_method_named_charset ===
// imports: java.nio.charset.Charset
// imports: static java.nio.charset.Charset.forName
class InputStandardCharsetsForNameFieldNamedForNameAndMethodNamedCharsetSliceViolation {
	final Object forName = "field";

	Charset Charset() {
		return forName("UTF-8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of 'Charset.forName("UTF-8")'.
	}

	Charset m() {
		return Charset.forName("US-ASCII"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.US_ASCII' instead of 'Charset.forName("US-ASCII")'.
	}
}
// === end ===

// === case: for_name_fully_qualified_receiver ===
class InputStandardCharsetsForNameFullyQualifiedReceiverSliceViolation {
	Object m() {
		return java.nio.charset.Charset.forName("UTF-8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of 'Charset.forName("UTF-8")'.
	}
}
// === end ===

// === case: for_name_inside_each_type_kind ===
// imports: java.nio.charset.Charset
class InputStandardCharsetsForNameInsideEachTypeKindSliceViolation {
	enum InEnum {
		A;

		Charset m() {
			return Charset.forName("UTF-8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of 'Charset.forName("UTF-8")'.
		}
	}

	interface InInterface {
		default Charset m() {
			return Charset.forName("UTF-8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of 'Charset.forName("UTF-8")'.
		}
	}

	record InRecord() {
		Charset m() {
			return Charset.forName("UTF-8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of 'Charset.forName("UTF-8")'.
		}
	}

	@interface InAnnotation {
		Charset DEFAULT = Charset.forName("UTF-8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of 'Charset.forName("UTF-8")'.
	}
}
// === end ===

// === case: for_name_local_class_declared_after_call ===
// imports: java.nio.charset.Charset
class InputStandardCharsetsForNameLocalClassDeclaredAfterCallSliceViolation {
	Object m(Charset fallback) {
		final var charset = Charset.forName("UTF-8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of 'Charset.forName("UTF-8")'.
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
class InputStandardCharsetsForNameLocalClassNamedInItsMemberHeaderSliceViolation {
	void m() {
		class Local {
			class Inner extends Local {
				Charset charset() {
					return Charset.forName("UTF-8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of 'Charset.forName("UTF-8")'.
				}
			}
		}
	}
}
// === end ===

// === case: for_name_nested ===
// imports: java.nio.charset.Charset
class InputStandardCharsetsForNameNestedSliceViolation {
	Charset m() {
		return Charset.forName(Charset.forName("UTF-8").name()); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of 'Charset.forName("UTF-8")'.
	}
}
// === end ===

// === case: for_name_paren_char_literals ===
// imports: java.nio.charset.Charset
// imports: java.util.List
class InputStandardCharsetsForNameParenCharLiteralsSliceViolation {
	List<Object> m(Charset fallback) {
		return List.of('(', Charset.forName("UTF-8"), ')', fallback); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of 'Charset.forName("UTF-8")'.
	}
}
// === end ===

// === case: for_name_qualifier_split_across_lines ===
// skip-reason: cannot replace the 'Charset.forName' call: it spans more than one line
class InputStandardCharsetsForNameQualifierSplitAcrossLinesSliceViolation {
	Object m() {
		return java.nio.charset
				.Charset.forName("UTF-8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of 'Charset.forName("UTF-8")'.
	}
}
// === end ===

// === case: for_name_receiver_on_its_own_line ===
// skip-reason: cannot replace the 'Charset.forName' call: it spans more than one line
// imports: java.nio.charset.Charset
class InputStandardCharsetsForNameReceiverOnItsOwnLineSliceViolation {
	Charset m() {
		return Charset
				.forName("UTF-8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of 'Charset.forName("UTF-8")'.
	}
}
// === end ===

// === case: for_name_sibling_member_declares_charset ===
// imports: java.nio.charset.Charset
class InputStandardCharsetsForNameSiblingMemberDeclaresCharsetSliceViolation {
	static class Holder {
		static class Charset {
		}
	}

	Charset m() {
		return Charset.forName("UTF-8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of 'Charset.forName("UTF-8")'.
	}
}
// === end ===

// === case: for_name_statement_positions ===
// skip-reason: cannot replace the 'Charset.forName' call: it stands alone as a statement or lambda body, where a bare constant may not compile
// imports: java.nio.charset.Charset
// imports: java.util.function.Supplier
class InputStandardCharsetsForNameStatementPositionsSliceViolation {
	static {
		Charset.forName("UTF-8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of 'Charset.forName("UTF-8")'.
	}

	final Runnable block = () -> {
		Charset.forName("UTF-8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of 'Charset.forName("UTF-8")'.
	};
	final Runnable runnable = () -> Charset.forName("UTF-8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of 'Charset.forName("UTF-8")'.
	final Supplier<Charset> supplier = () -> Charset.forName("US-ASCII"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.US_ASCII' instead of 'Charset.forName("US-ASCII")'.

	void m(boolean flag, int value) {
		Charset.forName("UTF-8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of 'Charset.forName("UTF-8")'.
		if (flag)
			Charset.forName("UTF-8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of 'Charset.forName("UTF-8")'.
		else
			Charset.forName("US-ASCII"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.US_ASCII' instead of 'Charset.forName("US-ASCII")'.
		while (flag)
			Charset.forName("UTF-8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of 'Charset.forName("UTF-8")'.
		for (Charset.forName("UTF-8"); flag; Charset.forName("US-ASCII")) // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of 'Charset.forName("UTF-8")'. // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.US_ASCII' instead of 'Charset.forName("US-ASCII")'.
			System.out.println(value);
		for (var i = 0; i < value; ++i)
			Charset.forName("UTF-8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of 'Charset.forName("UTF-8")'.
		for (var item : new int[]{value})
			Charset.forName("US-ASCII"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.US_ASCII' instead of 'Charset.forName("US-ASCII")'.
		do Charset.forName("UTF-8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of 'Charset.forName("UTF-8")'.
		while (flag);
		label: Charset.forName("UTF-8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of 'Charset.forName("UTF-8")'.
		switch (value) {
			case 1 -> Charset.forName("UTF-8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of 'Charset.forName("UTF-8")'.
			default -> System.out.println(value);
		}
		switch (value) {
			case 1:
				Charset.forName("UTF-8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of 'Charset.forName("UTF-8")'.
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
// imports: static java.nio.charset.Charset.forName
class InputStandardCharsetsForNameStaticImportSliceViolation {
	Charset m() {
		return forName("UTF-8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of 'Charset.forName("UTF-8")'.
	}
}
// === end ===

// === case: for_name_two_on_one_line ===
// imports: java.nio.charset.Charset
// imports: java.util.List
class InputStandardCharsetsForNameTwoOnOneLineSliceViolation {
	List<Charset> m(Charset fallback) {
		return List.of(Charset.forName("UTF-8"), Charset.forName("US-ASCII"), fallback); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of 'Charset.forName("UTF-8")'. // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.US_ASCII' instead of 'Charset.forName("US-ASCII")'.
	}
}
// === end ===

// === case: for_name_utf_8 ===
// imports: java.nio.charset.Charset
class InputStandardCharsetsForNameUtf8SliceViolation {
	Charset m() {
		return Charset.forName("UTF-8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of 'Charset.forName("UTF-8")'.
	}
}
// === end ===

// === case: for_name_whitespace_inside_call ===
// imports: java.nio.charset.Charset
class InputStandardCharsetsForNameWhitespaceInsideCallSliceViolation {
	void m(Charset fallback) {
		final var a = Charset.forName( "UTF-8" ); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of 'Charset.forName("UTF-8")'.
		final var b = Charset . forName("UTF-8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of 'Charset.forName("UTF-8")'.
		final var c = Charset.forName ("UTF-8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of 'Charset.forName("UTF-8")'.
	}
}
// === end ===