// === case: receiver_method_reference_cast_warns ===
// imports: java.util.ArrayList
// imports: java.util.Collection
// imports: java.util.function.IntFunction
class InputPreferVarReceiverMethodReferenceCastWarnsSliceViolation {
	void m() {
		final Collection<Integer> ids = new ArrayList<>();
		final IntFunction<Object> remover = ids::remove;
		System.out.println(remover.apply(1));
	}
}
// === end ===