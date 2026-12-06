package com.etk2000.checkstyle.inputs.multilinecallformatting;

class InputMultilineCallContextLeakB {
	void b(String ctx) {
		method(
				ctx.getString(
						1
				)
		);
	}

	void method(Object a) {
	}
}