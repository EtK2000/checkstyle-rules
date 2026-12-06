package com.etk2000.checkstyle.inputs.prefercollectioninterface.siblinglist;

import java.util.ArrayList;
import java.util.List;

/**
 * A single-type import of {@code java.util.List} names the JDK interface outright (JLS 7.5.1), so
 * the sibling {@code List.java} does not take the name and both concrete signatures are reported.
 */
class InputExplicitImportBeatsSiblingHomonym {
	ArrayList<String> make() {
		final var local = new ArrayList<String>();
		local.add("b");
		return local;
	}

	void take(ArrayList<String> items) {
		items.add("a");
	}

	List<String> view(List<String> items) {
		return items;
	}
}