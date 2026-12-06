package com.etk2000.checkstyle.inputs.redundantarraycreation.siblinghomonym;

class Paths {
	static Paths get(String first) {
		return new Paths();
	}

	static Object get(String first, String[] more) {
		return null;
	}

	Paths getFileSystem() {
		return this;
	}

	Object getPath(String first, String[] more) {
		return null;
	}
}