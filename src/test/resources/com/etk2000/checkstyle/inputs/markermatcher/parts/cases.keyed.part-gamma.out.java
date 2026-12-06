package com.etk2000.checkstyle.inputs.markermatcher.parts;

// === case: gamma_objects_is_null ===
// imports: java.util.Objects
// imports: static java.util.Objects.isNull
class InputPartsGammaObjectsIsNullSliceViolation {
	void singleUse(Object x) {
		final var missing = isNull(x);
		System.out.println(missing);
	}
}
// === end ===