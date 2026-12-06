package com.etk2000.checkstyle.inputs.markermatcher.parts;

// === case: alpha_objects_require_non_null ===
// imports: java.util.Objects
class InputPartsAlphaObjectsRequireNonNullSliceViolation {
	void singleUse(Object x) {
		final var checked = Objects.requireNonNull(x); // violation [minOccurrences==1]: Replace 'Objects.requireNonNull' with a static import of 'requireNonNull'.
		System.out.println(checked);
	}
}
// === end ===