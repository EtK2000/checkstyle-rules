package com.etk2000.checkstyle.inputs.markermatcher.parts;

class InputPartsAlphaClean {
	void unrelatedQualifiedCall(String s) {
		final var parsed = Integer.parseInt(s);
		System.out.println(parsed);
	}
}