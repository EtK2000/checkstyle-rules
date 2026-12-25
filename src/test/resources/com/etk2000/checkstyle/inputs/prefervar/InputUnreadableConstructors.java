package com.etk2000.checkstyle.inputs.prefervar;

import lib.GenericConstructorMissing;

class InputUnreadableConstructors {
	void m() {
		final var unreadable = new GenericConstructorMissing<Object>(4);
		final var bare = new GenericConstructorMissing<Object>();
	}
}