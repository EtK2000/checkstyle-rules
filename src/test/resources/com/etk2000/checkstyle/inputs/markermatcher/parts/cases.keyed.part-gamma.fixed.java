package com.etk2000.checkstyle.inputs.markermatcher.parts;

// === case: gamma_objects_is_null ===
// imports: java.util.Objects
class InputPartsGammaObjectsIsNullSliceViolation {
	void singleUse(Object x) {
		final var missing = Objects.isNull(x);
		System.out.println(missing);
	}
}
// === end ===