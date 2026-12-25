package com.etk2000.checkstyle.inputs.preferspecificapi.importcollisions;

import com.etk2000.checkstyle.testhelpers.ClasspathJdkNamedMembers.SetHolder.Set;

import java.util.Collections;

/**
 * {@code Set} names a classpath class other than {@code java.util.Set} here, so no {@code Set}
 * replacement is reported, while the {@code List} one still is.
 */
class InputSingleTypeImportOfAnotherSet {
	int empty() {
		return Collections.emptySet().size();
	}

	int emptyList() {
		return Collections.emptyList().size();
	}

	Object other() {
		return Set.of();
	}

	int single() {
		return Collections.singleton("name").size();
	}

	Object wrapped(java.util.Set<String> names) {
		return Collections.unmodifiableSet(names);
	}
}