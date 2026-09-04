package com.etk2000.checkstyle.inputs.preferliteralsuffix.siblinghomonym;

import java.util.List;

/**
 * A single-type import names the JDK interface outright (JLS 7.5.1), so the sibling
 * {@code List.java} does not take the name and the cast of its {@code int} size is reported.
 */
class InputExplicitImportBeatsSiblingHomonym {
	long scaled(List<String> list) {
		return (long) list.size() * 100;
	}
}