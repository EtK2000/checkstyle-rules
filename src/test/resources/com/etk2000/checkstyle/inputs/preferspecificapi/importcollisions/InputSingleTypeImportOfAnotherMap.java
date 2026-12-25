package com.etk2000.checkstyle.inputs.preferspecificapi.importcollisions;

import com.etk2000.checkstyle.testhelpers.ClasspathJdkNamedMembers.MapHolder.Map;

import java.util.Collections;

/**
 * {@code Map} names a classpath class other than {@code java.util.Map} here, so no {@code Map}
 * replacement is reported, while the {@code List} one still is.
 */
class InputSingleTypeImportOfAnotherMap {
	int empty() {
		return Collections.emptyMap().size();
	}

	int emptyList() {
		return Collections.emptyList().size();
	}

	Object other() {
		return Map.of();
	}

	int single() {
		return Collections.singletonMap("key", "value").size();
	}

	Object wrapped(java.util.Map<String, String> names) {
		return Collections.unmodifiableMap(names);
	}
}