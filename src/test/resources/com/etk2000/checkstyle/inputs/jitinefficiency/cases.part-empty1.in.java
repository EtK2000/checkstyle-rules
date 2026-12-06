package com.etk2000.checkstyle.inputs.jitinefficiency;

// === case: empty_string_concat_anon_declared_method_char_array_bails ===
// skip-reason: cannot simplify the empty-string concatenation: this shape is not supported
class InputJitInefficiencyEmptyStringConcatAnonDeclaredMethodCharArrayBailsSliceViolation {
	Object m() {
		// the frame is the class body, so a method the anonymous body declares hides the
		// same-named one on the class around it
		return new Object() {
			String dump() {
				return "" + pick(); // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
			}

			char[] pick() {
				return new char[] { 'h', 'i' };
			}
		};
	}

	String pick() {
		return "shadowed";
	}
}
// === end ===

// === case: empty_string_concat_anon_inherited_char_array_bails ===
// skip-reason: cannot simplify the empty-string concatenation: this shape is not supported
class InputJitInefficiencyEmptyStringConcatAnonInheritedCharArrayBailsSliceViolationBase {
	char[] chars = { 'h', 'i' };
}

class InputJitInefficiencyEmptyStringConcatAnonInheritedCharArrayBailsSliceViolation {
	String chars = "shadowed";

	Object m() {
		// an anonymous body hangs off a LITERAL_NEW carrying no extends clause, so what it
		// inherits is the type the new names rather than the class it sits in
		return new InputJitInefficiencyEmptyStringConcatAnonInheritedCharArrayBailsSliceViolationBase() {
			String dump() {
				return "" + chars; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
			}
		};
	}
}
// === end ===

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
				return "" + this.pick(); // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
			}
		};
	}

	char[] pick() {
		return new char[] { 'h', 'i' };
	}
}
// === end ===

// === case: empty_string_concat_anon_outer_method_char_array_bails ===
// skip-reason: cannot simplify the empty-string concatenation: this shape is not supported
class InputJitInefficiencyEmptyStringConcatAnonOuterMethodCharArrayBailsSliceViolation {
	Object m() {
		// the anonymous body declares no pick(), so cutting the walk short here would answer
		// unknown and rewrite the one shape that must not be rewritten
		return new Object() {
			String dump() {
				return "" + pick(); // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
			}
		};
	}

	char[] pick() {
		return new char[] { 'h', 'i' };
	}
}
// === end ===

// === case: empty_string_concat_anon_outer_method_fallthrough ===
class InputJitInefficiencyEmptyStringConcatAnonOuterMethodFallthroughSliceViolation {
	Object m() {
		// the anonymous body declares no pick(), so the walk continues to the class around it
		return new Object() {
			String dump() {
				return "" + pick(); // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
			}
		};
	}

	String pick() {
		return "hi";
	}
}
// === end ===

// === case: empty_string_concat_call_receiver ===
class InputJitInefficiencyEmptyStringConcatCallReceiverSliceViolation {
	void m() {
		final var s = f() + ""; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
		System.out.println(s);
	}

	private Object f() {
		return "x";
	}
}
// === end ===

// === case: empty_string_concat_carried_block_comment_bails ===
// skip-reason: cannot hoist the reusable object creation: this shape is not supported
// imports: java.util.regex.Pattern
class InputJitInefficiencyEmptyStringConcatCarriedBlockCommentBailsSliceViolation {
	void m() {
		/* note
		   "" + tag */ final var p = Pattern.compile("a"); // violation: Hoist 'Pattern.compile(...)' to a static final field (it creates a reusable object on every call).
		System.out.println(p);
	}
}
// === end ===

// === case: empty_string_concat_char_array_cast_operand_bails ===
// skip-reason: cannot simplify the empty-string concatenation: this shape is not supported
class InputJitInefficiencyEmptyStringConcatCharArrayCastOperandBailsSliceViolation {
	void m(Object o) {
		// an array cast spells its brackets beside the element type, not inside it
		final var s = "" + (char[]) o; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
		System.out.println(s);
	}
}
// === end ===

// === case: empty_string_concat_char_array_field_bails ===
// skip-reason: cannot simplify the empty-string concatenation: this shape is not supported
class InputJitInefficiencyEmptyStringConcatCharArrayFieldBailsSliceViolation {
	private char[] buf;

	String dump() {
		// the same divergence reached through a field access rather than a bare name
		return "" + this.buf; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
	}
}
// === end ===

// === case: empty_string_concat_char_array_operand_bails ===
// skip-reason: cannot simplify the empty-string concatenation: this shape is not supported
class InputJitInefficiencyEmptyStringConcatCharArrayOperandBailsSliceViolation {
	void m(char[] chars) {
		// `"" + chars` is the array's toString, while String.valueOf(char[]) returns its contents
		final var s = "" + chars; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
		System.out.println(s);
	}
}
// === end ===

// === case: empty_string_concat_char_cast_operand ===
class InputJitInefficiencyEmptyStringConcatCharCastOperandSliceViolation {
	void m(int c) {
		// a scalar char cast, which valueOf renders exactly as the concatenation does
		final var s = "" + (char) c; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
		System.out.println(s);
	}
}
// === end ===

// === case: empty_string_concat_char_matrix_cast_operand ===
class InputJitInefficiencyEmptyStringConcatCharMatrixCastOperandSliceViolation {
	void m(Object o) {
		// valueOf has no char[][] overload, so both forms reach valueOf(Object)
		final var s = "" + (char[][]) o; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
		System.out.println(s);
	}
}
// === end ===

// === case: empty_string_concat_comment_abutting_plus ===
class InputJitInefficiencyEmptyStringConcatCommentAbuttingPlusSliceViolation {
	void m(int x) {
		final var s = "" +/*c*/x; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
		System.out.println(s);
	}
}
// === end ===

// === case: empty_string_concat_deep_inherited_char_array_bails ===
// skip-reason: cannot simplify the empty-string concatenation: this shape is not supported
class InputJitInefficiencyEmptyStringConcatDeepInheritedCharArrayBailsSliceViolationTop {
	char[] chars = { 'h', 'i' };
}

class InputJitInefficiencyEmptyStringConcatDeepInheritedCharArrayBailsSliceViolationMid
		extends InputJitInefficiencyEmptyStringConcatDeepInheritedCharArrayBailsSliceViolationTop {
}

class InputJitInefficiencyEmptyStringConcatDeepInheritedCharArrayBailsSliceViolation
		extends InputJitInefficiencyEmptyStringConcatDeepInheritedCharArrayBailsSliceViolationMid {
	String dump() {
		// two links up, so a walk that only reads direct supertypes answers unknown and rewrites
		return "" + chars; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
	}
}
// === end ===

// === case: empty_string_concat_deep_inherited_method_char_array_bails ===
// skip-reason: cannot simplify the empty-string concatenation: this shape is not supported
class InputJitInefficiencyEmptyStringConcatDeepInheritedMethodCharArrayBailsSliceViolationTop {
	char[] pick() {
		return new char[] { 'h', 'i' };
	}
}

class InputJitInefficiencyEmptyStringConcatDeepInheritedMethodCharArrayBailsSliceViolationMid
		extends InputJitInefficiencyEmptyStringConcatDeepInheritedMethodCharArrayBailsSliceViolationTop {
}

class InputJitInefficiencyEmptyStringConcatDeepInheritedMethodCharArrayBailsSliceViolation
		extends InputJitInefficiencyEmptyStringConcatDeepInheritedMethodCharArrayBailsSliceViolationMid {
	String dump() {
		// two links up, the same depth the field walk is pinned at
		return "" + pick(); // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
	}
}
// === end ===

// === case: empty_string_concat_diamond_operand ===
// imports: java.util.ArrayList
class InputJitInefficiencyEmptyStringConcatDiamondOperandSliceViolation {
	void m() {
		final String s = "" + new ArrayList<>(); // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
		System.out.println(s);
	}
}
// === end ===

// === case: empty_string_concat_dotted_array_receiver ===
class InputJitInefficiencyEmptyStringConcatDottedArrayReceiverSliceViolation {
	String name;

	void m(InputJitInefficiencyEmptyStringConcatDottedArrayReceiverSliceViolation[] items, int i) {
		final var s = items[i].name + ""; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
		System.out.println(s);
	}
}
// === end ===

// === case: empty_string_concat_dotted_call_receiver ===
class InputJitInefficiencyEmptyStringConcatDottedCallReceiverSliceViolation {
	String name;

	InputJitInefficiencyEmptyStringConcatDottedCallReceiverSliceViolation get() {
		return this;
	}

	void m() {
		final var s = get().name + ""; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
		System.out.println(s);
	}
}
// === end ===

// === case: empty_string_concat_enum_constant_declared_method_char_array_bails ===
// skip-reason: cannot simplify the empty-string concatenation: this shape is not supported
enum InputJitInefficiencyEmptyStringConcatEnumConstantDeclaredMethodCharArrayBailsSliceViolation {
	A {
		char[] pick() {
			return new char[] { 'h', 'i' };
		}

		@Override
		String render() {
			// a constant's body is a frame of its own, so the method it declares hides the enum's
			return "" + pick(); // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
		}
	};

	String pick() {
		return "shadowed";
	}

	abstract String render();
}
// === end ===

// === case: empty_string_concat_enum_constant_super_char_array_call_bails ===
// skip-reason: cannot simplify the empty-string concatenation: this shape is not supported
enum InputJitInefficiencyEmptyStringConcatEnumConstantSuperCharArrayCallBailsSliceViolation {
	A {
		@Override
		String render() {
			// a constant's body subclasses the enum, so `super.` names the enum's own method
			return "" + super.pick(); // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
		}
	};

	char[] pick() {
		return new char[] { 'h', 'i' };
	}

	abstract String render();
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
			return "" + this.chars; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
		}
	};

	char[] chars = { 'h', 'i' };

	abstract String render();
}
// === end ===

// === case: empty_string_concat_for_each_var_char_array_bails ===
// skip-reason: cannot simplify the empty-string concatenation: this shape is not supported
class InputJitInefficiencyEmptyStringConcatForEachVarCharArrayBailsSliceViolation {
	private char[][] grid;

	void m() {
		// the binding's own declaration says `var`; the element type comes from the iterable
		for (var row : grid)
			System.out.println("" + row); // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
	}
}
// === end ===

// === case: empty_string_concat_index_op_char_array_operand_bails ===
// skip-reason: cannot simplify the empty-string concatenation: this shape is not supported
class InputJitInefficiencyEmptyStringConcatIndexOpCharArrayOperandBailsSliceViolation {
	private char[][] grid;

	String dump() {
		return "" + grid[0]; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
	}
}
// === end ===

// === case: empty_string_concat_index_op_char_element_operand ===
class InputJitInefficiencyEmptyStringConcatIndexOpCharElementOperandSliceViolation {
	private char[][] grid;

	String dump() {
		// two indexes reach a char, which has no divergent overload
		return "" + grid[0][0]; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
	}
}
// === end ===

// === case: empty_string_concat_index_op_string_element_operand ===
class InputJitInefficiencyEmptyStringConcatIndexOpStringElementOperandSliceViolation {
	private String[] names;

	String dump() {
		return "" + names[0]; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
	}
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
		return "" + this.chars; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
	}
}
// === end ===

// === case: empty_string_concat_inherited_method_char_array_bails ===
// skip-reason: cannot simplify the empty-string concatenation: this shape is not supported
class InputJitInefficiencyEmptyStringConcatInheritedMethodCharArrayBailsSliceViolationBase {
	char[] pick() {
		return new char[] { 'h', 'i' };
	}
}

class InputJitInefficiencyEmptyStringConcatInheritedMethodCharArrayBailsSliceViolation {
	static class Inner
			extends InputJitInefficiencyEmptyStringConcatInheritedMethodCharArrayBailsSliceViolationBase {
		String dump() {
			// an inherited member hides one declared further out, so this is the base's char[]
			return "" + pick(); // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
		}
	}

	String pick() {
		return "s";
	}
}
// === end ===

// === case: empty_string_concat_new_array_argument ===
class InputJitInefficiencyEmptyStringConcatNewArrayArgumentSliceViolation {
	void m(int id, String[] actual) {
		compare(new String[]{"" + id}, actual); // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
	}

	void compare(String[] a, String[] b) {
	}
}
// === end ===

// === case: empty_string_concat_null_literal_operand_bails ===
// skip-reason: cannot simplify the empty-string concatenation: this shape is not supported
class InputJitInefficiencyEmptyStringConcatNullLiteralOperandBailsSliceViolation {
	void m() {
		// `"" + null` is the text "null", while String.valueOf(null) binds to valueOf(char[]) and throws
		final var s = "" + null; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
		System.out.println(s);
	}
}
// === end ===

// === case: empty_string_concat_object_operand ===
class InputJitInefficiencyEmptyStringConcatObjectOperandSliceViolation {
	void m(Object o) {
		// the control for the char[] and null-literal gates: an Object operand they must not suppress
		final var s = "" + o; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
		System.out.println(s);
	}
}
// === end ===

// === case: empty_string_concat_obscuring_variable_char_array_bails ===
// skip-reason: cannot simplify the empty-string concatenation: this shape is not supported
class InputJitInefficiencyObscuredData {
	String v = "s";
}

class InputJitInefficiencyObscuringHolder {
	char[] v = { 'h', 'i' };
}

class InputJitInefficiencyEmptyStringConcatObscuringVariableCharArrayBailsSliceViolation {
	String dump(InputJitInefficiencyObscuringHolder InputJitInefficiencyObscuredData) {
		// JLS 6.4.2: the parameter obscures the type of the same name, so this reads the holder's
		// char[] rather than the obscured type's String
		return "" + InputJitInefficiencyObscuredData.v; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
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
			return "" + this.chars; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
		}
	}

	String chars = "outer";
}
// === end ===

// === case: empty_string_concat_parenthesized_empty_literal_bails ===
// skip-reason: cannot simplify the empty-string concatenation: this shape is not supported
class InputJitInefficiencyEmptyStringConcatParenthesizedEmptyLiteralBailsSliceViolation {
	void m(int value) {
		// the `(` takes the first-child slot the side test reads, so the check hands back the
		// empty literal as the surviving operand and slicing the far side would delete `value`
		final var s = ("") + value; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
		System.out.println(s);
	}
}
// === end ===

// === case: empty_string_concat_pattern_variable_bitwise_and_bails ===
// skip-reason: cannot simplify the empty-string concatenation: this shape is not supported
class InputJitInefficiencyEmptyStringConcatPatternVariableBitwiseAndBailsSliceViolation {
	char[] chars = { 'h', 'i' };

	String m(Object o, boolean flag) {
		// a single & does not bind the pattern the way && does, so this is the field
		if (flag & o instanceof String chars)
			return "" + chars; // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
		return "";
	}
}
// === end ===