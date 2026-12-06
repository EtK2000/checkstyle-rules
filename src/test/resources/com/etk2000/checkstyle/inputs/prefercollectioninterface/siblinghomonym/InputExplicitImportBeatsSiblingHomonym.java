package com.etk2000.checkstyle.inputs.prefercollectioninterface.siblinghomonym;

import java.util.ArrayList;

/**
 * The sibling {@code ArrayList.java} takes {@code ArrayList} ahead of an on-demand import, but a
 * single-type import names the JDK class outright (JLS 7.5.1), so both method signatures are reported.
 */
class InputExplicitImportBeatsSiblingHomonym {
	private final ArrayList<String> names = new ArrayList<>();

	ArrayList<String> make() {
		final var local = new ArrayList<String>();
		local.add("b");
		return local;
	}

	void take(ArrayList<String> items) {
		items.add("a");
		names.add("c");
	}
}