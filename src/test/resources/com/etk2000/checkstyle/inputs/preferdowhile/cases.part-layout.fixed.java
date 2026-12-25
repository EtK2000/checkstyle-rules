// === case: multiline_body_braced_loop_while_line_over_limit ===
class InputPreferDoWhileMultilineBodyBracedLoopWhileLineOverLimitSliceViolation {
	void m(int firstLimitValue, int fourthLimitValue, int i, int margin, int secondLimitValue, StringBuilder sb, String text) {
		do {
			sb.insert(
					0,
					text
			);
		} while (i < firstLimitValue && i < secondLimitValue && i < fourthLimitValue && i < margin
				&& i < firstLimitValue + 1);
	}
}
// === end ===