package com.etk2000.checkstyle.inputs.preferspecificapi.siblingshadow;

import org.junit.*;

import java.util.*;
import java.util.stream.*;

class InputPreferSpecificApiSiblingShadowClean {
	void check(Object value) {
		Assert.assertEquals(null, value);
	}

	List<String> copy(List<String> names) {
		return names.stream().collect(Collectors.toUnmodifiableList());
	}

	List<String> empty() {
		return Collections.emptyList();
	}

	List<String> names() {
		return Arrays.asList("a", "b");
	}

	void order(List<String> names) {
		Collections.sort(names);
	}

	List<String> wrapped(List<String> names) {
		return Collections.unmodifiableList(names);
	}

	List<String> wrappedNames() {
		return Collections.unmodifiableList(Arrays.asList("a", "b"));
	}
}