package com.etk2000.checkstyle.inputs.jitinefficiency;

// === case: type_shadowing_regex_in_loop_inherited_string_field_hiding_an_outer_pattern ===
// skip-reason: cannot hoist the regex method out of the loop: this shape is not supported
// imports: java.io.Reader
// imports: java.io.StreamTokenizer
// imports: java.util.regex.Pattern
class InputJitInefficiencyTypeShadowingRegexInLoopInheritedStringFieldHidingAnOuterPatternSliceViolation {
	void inferred(Reader reader, String separator, int n) {
		final var sval = Pattern.compile(separator);
		System.out.println(sval);
		new StreamTokenizer(reader) {
			void go() {
				final var copy = sval;
				for (var i = 0; i < n; ++i) {
					System.out.println(copy.matches("a+"));
					System.out.println(sval.matches("a+"));
				}
			}
		}.go();
	}

	void written(Pattern sval, Reader reader, int n) {
		System.out.println(sval);
		new StreamTokenizer(reader) {
			void go() {
				final var copy = sval;
				for (var i = 0; i < n; ++i) {
					System.out.println(copy.matches("a+"));
					System.out.println(sval.matches("a+"));
				}
			}
		}.go();
	}
}
// === end ===

// === case: type_shadowing_string_concat_in_loop_assign_local_read_in_a_block_declaring_string ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
class InputJitInefficiencyTypeShadowingStringConcatInLoopAssignLocalReadInABlockDeclaringStringSliceViolation {
	void m(int n) {
		var text = "";
		if (n > 0) {
			class String {
			}

			for (var i = 0; i < n; ++i)
				text = text + "x";
		}
		System.out.println(text);
	}
}
// === end ===

// === case: type_shadowing_string_concat_in_loop_plus_assign_local_read_in_a_block_declaring_string ===
// skip-reason: cannot rewrite the string concatenation in a loop: this shape is not supported
class InputJitInefficiencyTypeShadowingStringConcatInLoopPlusAssignLocalReadInABlockDeclaringStringSliceViolation {
	void m(int n) {
		var text = "";
		if (n > 0) {
			class String {
			}

			for (var i = 0; i < n; ++i)
				text += "x";
		}
		System.out.println(text);
	}
}
// === end ===