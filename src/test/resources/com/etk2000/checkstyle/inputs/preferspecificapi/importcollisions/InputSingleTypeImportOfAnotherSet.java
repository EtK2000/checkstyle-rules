package com.etk2000.checkstyle.inputs.preferspecificapi.importcollisions;

import com.etk2000.checkstyle.testhelpers.ClasspathJdkNamedMembers.SetHolder.Set;

import java.util.Collections;

/**
 * {@code Set} names a classpath class other than {@code java.util.Set} here, so no {@code Set}
 * replacement is reported, while the {@code List} one still is.
 */
class InputSingleTypeImportOfAnotherSet {
	Object empty() {
		return Collections.emptySet();
	}

	Object emptyList() {
		return Collections.emptyList();
	}

	Object other() {
		return Set.of();
	}

	Object single(String name) {
		return Collections.singleton(name);
	}

	Object wrapped(java.util.Set<String> names) {
		return Collections.unmodifiableSet(names);
	}
}