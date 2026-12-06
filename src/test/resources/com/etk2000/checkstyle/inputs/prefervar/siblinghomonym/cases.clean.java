package com.etk2000.checkstyle.inputs.prefervar.siblinghomonym;

import java.nio.file.*;

class InputPreferVarSiblingHomonymClean {
	long magnitude(long input) {
		long value = Math.abs(input);
		return value << 40;
	}

	long scaled(Path path) throws Exception {
		long size = Files.size(path);
		return size << 40;
	}
}