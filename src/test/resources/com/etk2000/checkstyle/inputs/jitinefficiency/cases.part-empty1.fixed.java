package com.etk2000.checkstyle.inputs.jitinefficiency;

// === case: empty_string_concat_anon_inherited_string_method ===
class InputJitInefficiencyEmptyStringConcatAnonInheritedStringMethodSliceViolationBase {
	String pick() {
		return "hi";
	}
}

class InputJitInefficiencyEmptyStringConcatAnonInheritedStringMethodSliceViolation {
	Object m() {
		// `this` names the anonymous body, so it reads the base's String pick() rather than the
		// char[] one on the class around it
		return new InputJitInefficiencyEmptyStringConcatAnonInheritedStringMethodSliceViolationBase() {
			String dump() {
				return String.valueOf(pick());
			}
		};
	}

	char[] pick() {
		return new char[] { 'h', 'i' };
	}
}
// === end ===

// === case: empty_string_concat_char_array_field_bails ===
// skip-reason: cannot simplify the empty-string concatenation: this shape is not supported
class InputJitInefficiencyEmptyStringConcatCharArrayFieldBailsSliceViolation {
	private char[] buf;

	String dump() {
		// the same divergence reached through a field access rather than a bare name
		return "" + buf;
	}
}
// === end ===

// === case: empty_string_concat_enum_constant_this_field_bails ===
// skip-reason: cannot simplify the empty-string concatenation: this shape is not supported
enum InputJitInefficiencyEmptyStringConcatEnumConstantThisFieldBailsSliceViolation {
	A {
		@Override
		String render() {
			// an enum constant's body subclasses the enum, so `this.chars` names the enum's own
			// field through inheritance; stopping the member scan at the constant's own body
			// leaves the type unresolved and the char[] gate fails open
			return "" + chars;
		}
	};

	char[] chars = { 'h', 'i' };

	abstract String render();
}
// === end ===

// === case: empty_string_concat_inherited_char_array_this_bails ===
// skip-reason: cannot simplify the empty-string concatenation: this shape is not supported
class InputJitInefficiencyEmptyStringConcatInheritedCharArrayThisBailsSliceViolationBase {
	char[] chars = { 'h', 'i' };
}

class InputJitInefficiencyEmptyStringConcatInheritedCharArrayThisBailsSliceViolation
		extends InputJitInefficiencyEmptyStringConcatInheritedCharArrayThisBailsSliceViolationBase {
	String dump() {
		// the qualified spelling must reach the same field the bare one does
		return "" + chars;
	}
}
// === end ===

// === case: empty_string_concat_outer_vs_inherited_char_array_bails ===
// skip-reason: cannot simplify the empty-string concatenation: this shape is not supported
class InputJitInefficiencyEmptyStringConcatOuterVsInheritedCharArrayBailsSliceViolationBase {
	char[] chars = { 'h', 'i' };
}

class InputJitInefficiencyEmptyStringConcatOuterVsInheritedCharArrayBailsSliceViolation {
	class Inner
			extends InputJitInefficiencyEmptyStringConcatOuterVsInheritedCharArrayBailsSliceViolationBase {
		String dump() {
			// an inherited field hides an enclosing one, so this is the base's char[], not the
			// outer class's String
			return "" + chars;
		}
	}

	String chars = "outer";
}
// === end ===