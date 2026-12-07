// === case: forward_in_braced_parent_leaves_unnecessary_braces ===
class InputPreferDirectBooleanReturnForwardInBracedParentLeavesUnnecessaryBracesSliceViolation {
	static class Inner {
		boolean m(boolean flag, boolean other) {
			if (other)
				return flag;
			return other;
		}
	}
}
// === end ===