// === case: cast_in_for_condition ===
class InputPreferLiteralSuffixCastInForConditionSliceViolation {
	long m(long total) {
		for (var i = 1; i < 100L; ++i)
			total += i;
		return total;
	}
}
// === end ===