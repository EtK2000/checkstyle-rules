// === case: opposite_prefix_length_exactly_max ===
class InputPreferDirectBooleanReturnOppositePrefixLengthExactlyMaxSliceViolation {
	boolean m(boolean flag, String s) {
		if (flag)
			return s.equals("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa");
		throw new IllegalStateException();
	}
}
// === end ===