package com.etk2000.checkstyle.inputs.markermatcher.parts;

class InputPartsBetaClean {
	void unrelatedQualifiedCall(int value) {
		final var text = String.valueOf(value);
		System.out.println(text);
	}
}