// === case: generic_return_mentioned_in_a_qualified_type_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarGenericReturnMentionedInAQualifiedTypeSliceViolation {
	static <T> List<T> empty() {
		return new ArrayList<>();
	}

	void m() {
		final List<String> names = empty();
		final var all = empty();
		System.out.println(names.getFirst().length() + all.size());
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

// === case: qualified_static_call_generic_var_warns ===
// imports: java.util.Collections
class InputPreferVarQualifiedStaticCallGenericVarSliceViolation {
	void m() {
		final var values = Collections.emptyList();
		System.out.println(values);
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