package com.etk2000.checkstyle.inputs.prefervar.siblinghomonym;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * The sibling {@code Files.java} in this directory takes the name ahead of an on-demand import, but
 * a single-type import names the JDK class outright (JLS 7.5.1), so the call returns a {@code long}.
 * The sibling {@code Math.java} has its counterpart inline in {@code PreferVarCheckTest}: a
 * single-type import of {@code java.lang.Math} is one the project's lint rejects as redundant.
 */
class InputExplicitImportBeatsSiblingHomonym {
	long scaled(Path path) throws Exception {
		long size = Files.size(path);
		return size << 40;
	}
}