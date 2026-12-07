// === case: generic_type ===
// imports: java.util.List
class InputPreferVarGenericTypeSliceViolation {
	void m() {
		final var l = List.of();
	}
}
// === end ===

// === case: nested_generic ===
// imports: java.util.Map
class InputPreferVarNestedGenericSliceViolation {
	void m() {
		final var map = Map.of();
	}
}
// === end ===

// === case: non_generic_call_with_a_switch_argument_of_agreeing_arms_converts ===
class InputPreferVarNonGenericCallWithASwitchArgumentOfAgreeingArmsConvertsSliceViolation {
	void m(int kind, Object first, Object second) {
		final var text = String.valueOf(switch (kind) {
			case 1 -> first;
			default -> second;
		});
		System.out.println(text);
	}
}
// === end ===

// === case: non_generic_call_with_a_switch_argument_of_an_unproven_arm_warns ===
class InputPreferVarNonGenericCallWithASwitchArgumentOfAnUnprovenArmWarnsSliceViolation {
	static <T> T make() {
		return null;
	}

	void m(int kind, Object first) {
		final String text = String.valueOf(switch (kind) {
			case 1 -> first;
			default -> make();
		});
		System.out.println(text);
	}
}
// === end ===

// === case: static_call_generic_var ===
// imports: java.util.Collections
// imports: java.util.List
// imports: java.util.Optional
class InputPreferVarReflectionStaticCallGenericVarSliceViolation {
	void m() {
		final var list = List.of();
		final var opt = Optional.empty();
	}
}
// === end ===

// === case: wildcard_generic ===
// imports: java.util.List
class InputPreferVarWildcardGenericSliceViolation {
	void m() {
		final var l = List.of();
	}
}
// === end ===