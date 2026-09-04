package com.etk2000.checkstyle.inputs.preferliteralsuffix.siblinghomonym;

import java.util.*;

/**
 * The sibling {@code List.java} takes {@code List} ahead of {@code java.util.*} (JLS 6.4.1), and its
 * {@code size()} is a {@code double}, so the cast truncates where a suffix would not.
 */
class InputPreferLiteralSuffixSiblingHomonymClean {
	int count(Collection<String> names) {
		return names.size();
	}

	long scaled(List list) {
		return (long) list.size() * 100;
	}
}