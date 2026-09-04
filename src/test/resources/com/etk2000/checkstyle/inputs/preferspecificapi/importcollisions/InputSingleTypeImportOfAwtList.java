package com.etk2000.checkstyle.inputs.preferspecificapi.importcollisions;

import java.awt.List;
import java.util.Arrays;
import java.util.Collections;

/**
 * {@code List} names {@code java.awt.List} here, so a rewrite through {@code List.of} or
 * {@code List.copyOf} would add a second single-type import of the name (JLS 7.5.1): no
 * {@code List} replacement is reported, while the {@code Map} one still is.
 */
class InputSingleTypeImportOfAwtList {
	Object empty() {
		return Collections.emptyList();
	}

	Object emptyMap() {
		return Collections.emptyMap();
	}

	Object names() {
		return Arrays.asList("a", "b");
	}

	Object single(String name) {
		return Collections.singletonList(name);
	}

	Object widget() {
		return new List();
	}

	Object wrapped(java.util.List<String> names) {
		return Collections.unmodifiableList(names);
	}

	Object wrappedNames() {
		return Collections.unmodifiableList(Arrays.asList("a", "b"));
	}
}