// === case: braceless_lambda_over_120 ===
// imports: java.util.function.Consumer
class InputMultilineCallBracelessLambdaOver120SliceViolation {
	void m() {
		method(v ->
				System.out.println(
						"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"
				)
		);
	}

	void method(Consumer<Integer> c) {
	}
}
// === end ===

// === case: chained_constructor_over_120 ===
// imports: org.json.JSONObject
class InputMultilineCallChainedConstructorOver120SliceViolation {
	void m() {
		method(new JSONObject()
				.put(
						"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa",
						"value"
				)
		);
	}

	void method(Object a) {
	}
}
// === end ===

// === case: get_string_fqn_context_param_not_on_opening ===
// imports: android.content.Context
class InputMultilineCallSpecialMethodGetStringFqnContextParamNotOnOpeningSliceViolation {
	void m(Context ctx) {
		method(ctx.getString(
				1
		));
	}

	void method(Object a) {
	}
}
// === end ===

// === case: list_of_fqn_not_on_opening ===
// skip-reason: cannot reformat: this multi-line call shape is not supported yet
// imports: java.util.List
class InputMultilineCallSpecialMethodListOfFqnNotOnOpeningSliceViolation {
	void m() {
		method(List.of(
				1, 2, 3
		));
	}

	void method(Object a) {
	}
}
// === end ===

// === case: list_of_fqn_type_witness_not_on_opening ===
// skip-reason: cannot reformat: this multi-line call shape is not supported yet
// imports: java.util.List
class InputMultilineCallSpecialMethodListOfFqnTypeWitnessNotOnOpeningSliceViolation {
	void m() {
		method(List.<Integer>of(
				1, 2, 3
		));
	}

	void method(Object a) {
	}
}
// === end ===