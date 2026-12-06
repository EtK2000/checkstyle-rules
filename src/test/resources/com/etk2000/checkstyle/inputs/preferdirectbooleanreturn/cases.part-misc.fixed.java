// === case: anonymous_class_in_cond_unbraced_parent ===
// skip-reason: cannot collapse the if: it would fold a class body onto one line
class InputPreferDirectBooleanReturnAnonymousClassInCondUnbracedParentSliceViolation {
	boolean m(boolean flag, Object o) {
		if (flag) {
			if (new Object() {
				@Override
				public String toString() {
					return "x";
				}
			}.equals(o))
				return true;
			else
				return true;
		}
		return false;
	}
}
// === end ===