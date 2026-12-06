package com.etk2000.checkstyle.inputs.redundantarraycreation.siblinghomonym;

import java.nio.file.*;

class InputRedundantArrayCreationSiblingHomonymClean {
	Object builder() {
		return new ProcessBuilder(new String[]{"a"});
	}

	Object chainedPath() {
		return Paths.get("a").getFileSystem().getPath("x", new String[]{"y"});
	}

	Object path() {
		return Paths.get("a", new String[]{"b"});
	}
}