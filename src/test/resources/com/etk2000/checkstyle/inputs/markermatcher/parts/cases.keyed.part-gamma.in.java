package com.etk2000.checkstyle.inputs.markermatcher.parts;

// === case: gamma_objects_is_null ===
// imports: java.util.Objects
class InputPartsGammaObjectsIsNullSliceViolation {
	void singleUse(Object x) {
		final var missing = Objects.isNull(x); // violation [minOccurrences==1]: Replace 'Objects.isNull' with a static import of 'isNull'.
		System.out.println(missing);
	}
}
// === end ===