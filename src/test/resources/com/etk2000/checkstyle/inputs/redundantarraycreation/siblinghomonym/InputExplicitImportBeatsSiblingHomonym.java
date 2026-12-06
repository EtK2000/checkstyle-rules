package com.etk2000.checkstyle.inputs.redundantarraycreation.siblinghomonym;

import java.nio.file.Paths;

/**
 * The sibling {@code Paths.java} in this directory takes the name ahead of an on-demand import, but
 * a single-type import names the JDK class outright (JLS 7.5.1), so the varargs call here is the
 * JDK's and is reported. The sibling {@code ProcessBuilder.java} has its counterpart inline in
 * {@code RedundantArrayCreationLocatorTest}: a single-type import of
 * {@code java.lang.ProcessBuilder} is one the project's lint rejects as redundant.
 */
class InputExplicitImportBeatsSiblingHomonym {
	Object path() {
		return Paths.get("a", new String[]{"b"});
	}
}