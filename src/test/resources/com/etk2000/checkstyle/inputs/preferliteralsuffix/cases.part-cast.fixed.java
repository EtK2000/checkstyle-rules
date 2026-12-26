// === case: cast_in_for_condition ===
class InputPreferLiteralSuffixCastInForConditionSliceViolation {
	long m(long total) {
		for (var i = 1; i < 100L; ++i)
			total += i;
		return total;
	}
}
// === end ===

// === case: cast_inside_block_lambda ===
class InputPreferLiteralSuffixCastInsideBlockLambdaSliceViolation {
	interface Calc {
		long value();
	}

	Calc m(int x) {
		return () -> {
			final var base = x * 100L;
			return base + 1;
		};
	}
}
// === end ===