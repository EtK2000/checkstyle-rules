package com.etk2000.checkstyle.inputs.preferspecificapi.siblinghomonym;

import java.util.*;

class InputPreferSpecificApiSiblingHomonymClean {
	boolean blank(Properties properties) {
		return properties.getProperty("key").length() == 0;
	}

	boolean chainedContains(Properties properties) {
		return properties.getProperty("key").indexOf("value") >= 0;
	}

	Object chainedFirst(Properties properties) {
		return properties.getProperty("key").get(0);
	}

	boolean empty(LinkedList list) {
		return list.size() == 0;
	}

	Object emptyList() {
		return Collections.emptyList();
	}

	Object emptyMap() {
		return Collections.emptyMap();
	}

	Object emptySet() {
		return Collections.emptySet();
	}

	Object first(LinkedList list) {
		return list.get(0);
	}

	Object last(LinkedList list) {
		return list.get(list.size() - 1);
	}

	Object removeFirst(LinkedList list) {
		return list.remove(0);
	}

	Object removeLast(LinkedList list) {
		return list.remove(list.size() - 1);
	}
}