package com.etk2000.checkstyle.inputs.preferspecificapi.siblinghomonym;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

/**
 * The sibling {@code LinkedList.java}, {@code List.java}, {@code Map.java}, {@code Properties.java}
 * and {@code Set.java} in this directory take those names ahead of an on-demand import, but a single-type import names the JDK
 * class outright (JLS 7.5.1), so every receiver here is the JDK's and every call is reported.
 */
class InputExplicitImportBeatsSiblingHomonym {
	boolean blank(Properties properties) {
		return properties.getProperty("key").length() == 0;
	}

	boolean chainedContains(Properties properties) {
		return properties.getProperty("key").indexOf("value") >= 0;
	}

	boolean empty(LinkedList<String> list) {
		return list.size() == 0;
	}

	boolean emptyList(List<String> other) {
		return Collections.emptyList().equals(other);
	}

	boolean emptyMap(Map<String, String> other) {
		return Collections.emptyMap().equals(other);
	}

	boolean emptySet(Set<String> other) {
		return Collections.emptySet().equals(other);
	}

	Object first(LinkedList<String> list) {
		return list.get(0);
	}

	Object last(LinkedList<String> list) {
		return list.get(list.size() - 1);
	}

	Object removeFirst(LinkedList<String> list) {
		return list.remove(0);
	}

	Object removeLast(LinkedList<String> list) {
		return list.remove(list.size() - 1);
	}
}