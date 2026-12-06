package com.etk2000.checkstyle.inputs.prefercollectioninterface.siblinglist;

import java.util.*;

/**
 * The sibling {@code List.java} takes {@code List} ahead of the on-demand import, so the rewrite's
 * {@code import java.util.List} would rebind every use of the name and nothing is reported, even
 * where {@code ArrayList} is written fully qualified.
 */
class InputPreferCollectionInterfaceSiblingListClean {
	ArrayList<String> make() {
		final var local = new ArrayList<String>();
		local.add("b");
		return local;
	}

	java.util.ArrayList<String> qualifiedMake() {
		final var local = new java.util.ArrayList<String>();
		local.add("c");
		return local;
	}

	void qualifiedTake(java.util.ArrayList<String> items) {
		items.add("d");
	}

	void take(ArrayList<String> items) {
		items.add("a");
	}
}