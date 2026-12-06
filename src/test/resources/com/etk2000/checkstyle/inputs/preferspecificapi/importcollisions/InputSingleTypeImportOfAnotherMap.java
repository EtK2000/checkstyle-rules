package com.etk2000.checkstyle.inputs.preferspecificapi.importcollisions;

import com.etk2000.checkstyle.testhelpers.ClasspathJdkNamedMembers.MapHolder.Map;

import java.util.Collections;

/**
 * {@code Map} names a classpath class other than {@code java.util.Map} here, so no {@code Map}
 * replacement is reported, while the {@code List} one still is.
 */
class InputSingleTypeImportOfAnotherMap {
	Object empty() {
		return Collections.emptyMap();
	}

	Object emptyList() {
		return Collections.emptyList();
	}

	Object other() {
		return Map.of();
	}

	Object single(String key, String value) {
		return Collections.singletonMap(key, value);
	}

	Object wrapped(java.util.Map<String, String> names) {
		return Collections.unmodifiableMap(names);
	}
}