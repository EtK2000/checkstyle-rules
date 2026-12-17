// === case: primitive_array_switch_argument_agreeing_arms_warns ===
// imports: java.util.Objects
class InputPreferVarPrimitiveArraySwitchArgumentAgreeingArmsWarnsSliceViolation {
	void m(int kind, int[] first, int[] second) {
		final int[] values = Objects.requireNonNull(switch (kind) {
			case 1 -> first;
			default -> second;
		});
		System.out.println(values.length);
	}
}
// === end ===

// === case: primitive_with_non_literal_expression ===
class InputPreferVarLiteralMismatchPrimitiveWithNonLiteralExpressionSliceViolation {
	void m(int a, byte b, boolean flag) {
		final float fAdd = a + b;
		final int fCast = (byte) a;
		final long lMul = a * b;
		final long lShift = a << b;
		final long tern = flag ? 1 : 2;
		final var piParen = (5);
		final float pfCast = a;
	}
}
// === end ===

// === case: qualified_constructor_name ===
// imports: java.util.ArrayList
class InputPreferVarDiamondQualifiedConstructorNameSliceViolation {
	void m() {
		final var list = new ArrayList<>();
	}
}
// === end ===

// === case: qualified_new_matching_simple_name ===
class InputPreferVarQualifiedNewMatchingSimpleNameSliceViolation {
	void m() {
		final var o = new Object();
		final var sb = new StringBuilder();
		System.out.println(o);
		System.out.println(sb);
	}
}
// === end ===

// === case: qualified_type ===
// imports: java.util.List
class InputPreferVarQualifiedTypeSliceViolation {
	void m(List<String> x) {
		final var l = x;
	}
}
// === end ===

// === case: qualified_type_argument_nested_not_widening ===
// imports: java.util.List
// imports: java.util.Map
class InputPreferVarQualifiedTypeArgumentNestedNotWideningSliceViolation {
	void m(Map<String, List<String>> src) {
		final var index = src;
		System.out.println(index);
	}
}
// === end ===

// === case: qualified_types_are_reported_at_their_first_token_warns ===
// imports: java.util.Collections
// imports: java.util.List
class InputPreferVarQualifiedTypesAreReportedAtTheirFirstTokenWarnsSliceViolation {
	@interface Marker {
	}

	static class Outer {
		static final class Res<T> implements AutoCloseable {
			@Override
			public void close() {
			}
		}
	}

	<T> T acquire() {
		return null;
	}

	void m(Holder holder, String x, String y) throws Exception {
		try (@Marker AutoCloseable wide = new Outer.Res<String>()) {
			System.out.println(wide);
		}
		try (@Marker AutoCloseable typed = this.<AutoCloseable>acquire()) {
			System.out.println(typed);
		}
		for (String item : holder.items)
			System.out.println(item);
		final List<String> first = List.of(x), second = List.of(y);
		final List<String> empty = Collections.<String>emptyList();
		System.out.println(String.valueOf(first) + second + empty);
	}
}
// === end ===

// === case: reassigned_name_shadowed_by_a_nested_class_converts ===
// imports: java.util.ArrayList
// imports: java.util.LinkedList
// imports: java.util.List
class InputPreferVarReassignedNameShadowedByANestedClassConvertsSliceViolation {
	void m() {
		final var items = new ArrayList<String>();
		final Runnable task = new Runnable() {
			private List<String> items;

			@Override
			public void run() {
				items = new LinkedList<>();
			}
		};
		System.out.println(items);
		System.out.println(task);
	}
}
// === end ===

// === case: reassigned_name_shadowed_by_a_nested_class_over_a_wider_declaration_warns ===
// imports: java.util.ArrayList
// imports: java.util.LinkedList
// imports: java.util.List
class InputPreferVarReassignedNameShadowedByANestedClassOverAWiderDeclarationWarnsSliceViolation {
	void m() {
		final List<String> items = new ArrayList<>();
		final Runnable task = new Runnable() {
			private List<String> items;

			@Override
			public void run() {
				items = new LinkedList<>();
			}
		};
		System.out.println(items);
		System.out.println(task);
	}
}
// === end ===

// === case: simple_int ===
class InputPreferVarSimpleIntSliceViolation {
	void m() {
		final var x = 5;
	}
}
// === end ===

// === case: simple_string ===
class InputPreferVarSimpleStringSliceViolation {
	void m() {
		final var s = "hi";
	}
}
// === end ===

// === case: two_tab_indent ===
class InputPreferVarTwoTabIndentSliceViolation {
	static class Inner {
		void m() {
			final var x = 5;
		}
	}
}
// === end ===

// === case: type_on_own_line ===
// imports: java.util.List
class InputPreferVarTypeOnOwnLineSliceViolation {
	void m(List<String> x) {
		final var
				l = x;
	}
}
// === end ===

// === case: type_on_own_line_with_trailing_comment ===
// imports: java.util.List
class InputPreferVarTypeOnOwnLineWithTrailingCommentSliceViolation {
	void m(List<String> x) {
		final var // note
				l = x;
		System.out.println(l);
	}
}
// === end ===