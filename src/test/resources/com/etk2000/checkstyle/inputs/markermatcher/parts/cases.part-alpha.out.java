package com.etk2000.checkstyle.inputs.markermatcher.parts;

// === case: alpha_objects_require_non_null ===
// imports: java.util.Objects
// imports: static java.util.Objects.requireNonNull
class InputPartsAlphaObjectsRequireNonNullSliceViolation {
	void singleUse(Object x) {
		final var checked = requireNonNull(x);
		System.out.println(checked);
	}
}
// === end ===