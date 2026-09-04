package com.etk2000.checkstyle.inputs.prefercollectioninterface.siblinglist;

import java.util.ArrayList;

/**
 * {@code ArrayList} is the JDK's, but nothing imports {@code List}, so the sibling
 * {@code List.java} takes that name and nothing is reported.
 */
class InputSingleTypeImportOfArrayListBesideSiblingList {
	ArrayList<String> make() {
		final var local = new ArrayList<String>();
		local.add("b");
		return local;
	}

	void take(ArrayList<String> items) {
		items.add("a");
	}
}