package com.etk2000.checkstyle.inputs.jitinefficiency;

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