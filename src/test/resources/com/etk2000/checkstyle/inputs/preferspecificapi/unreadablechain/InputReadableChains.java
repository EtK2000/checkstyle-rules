package com.etk2000.checkstyle.inputs.preferspecificapi.unreadablechain;

import static java.util.Collections.synchronizedList;

import java.util.List;

/**
 * Chains whose every link is a type the check reads, beside the unreadable {@code Registry.java} and
 * {@code Grid.java}: the JDK return types through reflection, a method this file declares and a
 * statically imported JDK method through the type each is proven to return.
 */
class InputReadableChains {
	boolean contains(String text) {
		return text.strip().indexOf("key") >= 0;
	}

	Object multiLink(List<String> list) {
		return list.subList(0, 2).subList(0, 1).get(0);
	}

	List<String> names() {
		return List.of("a");
	}

	Object ownFirst() {
		return names().get(0);
	}

	Object ownLast() {
		return names().get(names().size() - 1);
	}

	boolean ownNotFound() {
		return names().indexOf("key") != -1;
	}

	Object staticImported(List<String> list) {
		return synchronizedList(list).get(0);
	}
}