// === case: overload_selection_ignores_a_this_constructor_of_a_different_arity_still_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarOverloadSelectionIgnoresAThisConstructorOfADifferentAritySliceViolation {
	void m() {
		final List<String> items = new ArrayList<>();
		class Sink {
			Sink() {
				this(items);
			}

			Sink(List<String> values) {
			}

			Sink(List<String> values, int limit) {
			}
		}

		System.out.println(new Sink());
	}
}
// === end ===