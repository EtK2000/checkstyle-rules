package com.etk2000.checkstyle.inputs.prefercollectioninterface.siblinghomonym;

import java.util.*;

/**
 * The sibling {@code ArrayList.java} takes {@code ArrayList} ahead of the on-demand import, so
 * every {@code ArrayList} here is that class rather than a collection and nothing is reported.
 */
class InputPreferCollectionInterfaceSiblingHomonymClean {
	private final ArrayList<String> names = new ArrayList<>();

	List<String> copy(List<String> source) {
		return source;
	}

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