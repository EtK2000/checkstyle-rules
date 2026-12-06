package com.etk2000.checkstyle.inputs.explicitinitialization;

// === case: wrapped_after_eq ===
class InputExplicitInitWrappedAfterEqSliceViolation {
	int x;
}
// === end ===

// === case: wrapped_after_eq_annotated_javadoc_field ===
class InputExplicitInitWrappedAfterEqAnnotatedJavadocFieldSliceViolation {
	/** Doc. */
	@Deprecated
	int x;
}
// === end ===

// === case: wrapped_after_eq_anonymous_class_field ===
class InputExplicitInitWrappedAfterEqAnonymousClassFieldSliceViolation {
	Object holder = new Object() {
		int x;
	};
}
// === end ===

// === case: wrapped_after_eq_array_null ===
class InputExplicitInitWrappedAfterEqArrayNullSliceViolation {
	String[][] names;
}
// === end ===

// === case: wrapped_after_eq_blank_line ===
class InputExplicitInitWrappedAfterEqBlankLineSliceViolation {
	int x;
}
// === end ===

// === case: wrapped_after_eq_boolean_false ===
class InputExplicitInitWrappedAfterEqBooleanFalseSliceViolation {
	boolean b;
}
// === end ===

// === case: wrapped_after_eq_char_int_zero ===
class InputExplicitInitWrappedAfterEqCharIntZeroSliceViolation {
	char c;
}
// === end ===

// === case: wrapped_after_eq_char_null ===
class InputExplicitInitWrappedAfterEqCharNullSliceViolation {
	char c;
}
// === end ===

// === case: wrapped_after_eq_char_sibling_with_semicolon ===
class InputExplicitInitWrappedAfterEqCharSiblingWithSemicolonSliceViolation {
	char c, d = ';';
}
// === end ===

// === case: wrapped_after_eq_double_signed_exponent ===
class InputExplicitInitWrappedAfterEqDoubleSignedExponentSliceViolation {
	double d;
}
// === end ===

// === case: wrapped_after_eq_double_zero_suffix ===
class InputExplicitInitWrappedAfterEqDoubleZeroSuffixSliceViolation {
	double d;
}
// === end ===

// === case: wrapped_after_eq_entry_state_block_comment ===
class InputExplicitInitWrappedAfterEqEntryStateBlockCommentSliceViolation {
	/* open
	stray " */ int x;
}
// === end ===

// === case: wrapped_after_eq_enum_field ===
enum InputExplicitInitWrappedAfterEqEnumFieldSliceViolation {
	A;

	int x;
}
// === end ===

// === case: wrapped_after_eq_float_zero ===
class InputExplicitInitWrappedAfterEqFloatZeroSliceViolation {
	float f;
}
// === end ===

// === case: wrapped_after_eq_line_comment ===
class InputExplicitInitWrappedAfterEqLineCommentSliceViolation {
	int x; // c
}
// === end ===

// === case: wrapped_after_eq_long_zero ===
class InputExplicitInitWrappedAfterEqLongZeroSliceViolation {
	long x;
}
// === end ===

// === case: wrapped_after_eq_nested_class_field ===
class InputExplicitInitWrappedAfterEqNestedClassFieldSliceViolation {
	static class Inner {
		int x;
	}
}
// === end ===

// === case: wrapped_after_eq_null ===
class InputExplicitInitWrappedAfterEqNullSliceViolation {
	Object o;
}
// === end ===

// === case: wrapped_after_eq_record_static_field ===
record InputExplicitInitWrappedAfterEqRecordStaticFieldSliceViolation() {
	static int x;
}
// === end ===

// === case: wrapped_after_eq_static_field ===
class InputExplicitInitWrappedAfterEqStaticFieldSliceViolation {
	private static int x;
}
// === end ===

// === case: wrapped_after_eq_string_sibling_with_semicolon ===
class InputExplicitInitWrappedAfterEqStringSiblingWithSemicolonSliceViolation {
	String s, t = "a;b";
}
// === end ===

// === case: wrapped_before_eq ===
class InputExplicitInitWrappedBeforeEqSliceViolation {
	int x;
}
// === end ===

// === case: wrapped_before_eq_array_null ===
class InputExplicitInitWrappedBeforeEqArrayNullSliceViolation {
	int[] a;
}
// === end ===

// === case: wrapped_before_eq_nested_generic_null ===
// imports: java.util.List
// imports: java.util.Map
class InputExplicitInitWrappedBeforeEqNestedGenericNullSliceViolation {
	Map<String, List<Integer>> m;
}
// === end ===

// === case: wrapped_before_semicolon ===
class InputExplicitInitWrappedBeforeSemicolonSliceViolation {
	int x;
}
// === end ===

// === case: wrapped_block_comment_after_value ===
class InputExplicitInitWrappedBlockCommentAfterValueSliceViolation {
	int x /* a
			b */;
}
// === end ===

// === case: wrapped_comment_block_before_break ===
class InputExplicitInitWrappedCommentBlockBeforeBreakSliceViolation {
	int x /* c */;
}
// === end ===

// === case: wrapped_comment_block_before_wrapped_eq ===
class InputExplicitInitWrappedCommentBlockBeforeWrappedEqSliceViolation {
	int x /* c */;
}
// === end ===

// === case: wrapped_comment_block_before_wrapped_semicolon ===
class InputExplicitInitWrappedCommentBlockBeforeWrappedSemicolonSliceViolation {
	int x /* c */;
}
// === end ===

// === case: wrapped_comment_block_on_value_line ===
class InputExplicitInitWrappedCommentBlockOnValueLineSliceViolation {
	int x /* c */;
}
// === end ===

// === case: wrapped_comment_block_own_line_before_eq ===
class InputExplicitInitWrappedCommentBlockOwnLineBeforeEqSliceViolation {
	int x /* c */;
}
// === end ===

// === case: wrapped_comment_both_sides ===
class InputExplicitInitWrappedCommentBothSidesSliceViolation {
	int x /* a */ /* b */;
}
// === end ===

// === case: wrapped_comment_line_before_wrapped_eq ===
class InputExplicitInitWrappedCommentLineBeforeWrappedEqSliceViolation {
	int x; // c
}
// === end ===

// === case: wrapped_comment_line_before_wrapped_semicolon ===
class InputExplicitInitWrappedCommentLineBeforeWrappedSemicolonSliceViolation {
	int x; // c
}
// === end ===

// === case: wrapped_comment_line_own_line ===
class InputExplicitInitWrappedCommentLineOwnLineSliceViolation {
	int x; // c
}
// === end ===

// === case: wrapped_comment_multiline_block_before_eq ===
class InputExplicitInitWrappedCommentMultilineBlockBeforeEqSliceViolation {
	int x /* a
			b */;
}
// === end ===

// === case: wrapped_comment_multiline_block_before_value ===
class InputExplicitInitWrappedCommentMultilineBlockBeforeValueSliceViolation {
	int x /* a
			b */;
}
// === end ===

// === case: wrapped_every_token ===
class InputExplicitInitWrappedEveryTokenSliceViolation {
	int x;
}
// === end ===

// === case: wrapped_line_comment_and_trailing_block_comment ===
class InputExplicitInitWrappedLineCommentAndTrailingBlockCommentSliceViolation {
	int x; /* d */ // c
}
// === end ===

// === case: wrapped_line_comment_and_trailing_line_comment ===
class InputExplicitInitWrappedLineCommentAndTrailingLineCommentSliceViolation {
	int x; // c // d
}
// === end ===

// === case: wrapped_line_comment_sibling_string_with_slashes ===
class InputExplicitInitWrappedLineCommentSiblingStringWithSlashesSliceViolation {
	String s, t = "a//b"; // c
}
// === end ===

// === case: wrapped_line_comment_structural_chars ===
class InputExplicitInitWrappedLineCommentStructuralCharsSliceViolation {
	int x; // a;b,c=d
}
// === end ===

// === case: wrapped_line_comment_tail_opens_block_comment ===
// skip-reason: cannot remove the initializer: a line comment inside it has nowhere to go, since the line it would move to ends inside a comment or text block
class InputExplicitInitWrappedLineCommentTailOpensBlockCommentSliceViolation {
	int x = // c
			0; /* d
			e */
}
// === end ===

// === case: wrapped_line_comment_terminator_line_inside_block_comment ===
class InputExplicitInitWrappedLineCommentTerminatorLineInsideBlockCommentSliceViolation {
	int x /* a
			b // e */; // c // d
}
// === end ===

// === case: wrapped_multiline_block_then_line_comment ===
class InputExplicitInitWrappedMultilineBlockThenLineCommentSliceViolation {
	int x /* a
			b */; // c
}
// === end ===

// === case: wrapped_semicolon_line_trailing_comment ===
class InputExplicitInitWrappedSemicolonLineTrailingCommentSliceViolation {
	int x; // d
}
// === end ===

// === case: wrapped_trailing_block_comment_after_semicolon ===
class InputExplicitInitWrappedTrailingBlockCommentAfterSemicolonSliceViolation {
	int x; /* d */
}
// === end ===

// === case: wrapped_trailing_line_comment_after_semicolon ===
class InputExplicitInitWrappedTrailingLineCommentAfterSemicolonSliceViolation {
	int x; // d
}
// === end ===

// === case: wrapped_two_line_comments ===
class InputExplicitInitWrappedTwoLineCommentsSliceViolation {
	int x; // a // b
}
// === end ===

// === case: wrapped_type_before_name ===
class InputExplicitInitWrappedTypeBeforeNameSliceViolation {
	int
			x;
}
// === end ===

// === case: wrapped_type_before_name_and_after_eq ===
class InputExplicitInitWrappedTypeBeforeNameAndAfterEqSliceViolation {
	int
			x;
}
// === end ===