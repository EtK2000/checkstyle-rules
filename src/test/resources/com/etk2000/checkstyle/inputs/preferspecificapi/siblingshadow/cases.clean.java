package com.etk2000.checkstyle.inputs.preferspecificapi.siblingshadow;

import org.junit.*;

import java.util.*;
import java.util.stream.*;

class InputPreferSpecificApiSiblingShadowClean {
	void check(Object value) {
		Assert.assertEquals(null, value);
	}

	int copy(List<String> names) {
		return names.stream().filter(Objects::nonNull).collect(Collectors.toUnmodifiableList()).size();
	}

	int empty() {
		return Collections.emptyList().size();
	}

	int names() {
		return Arrays.asList("a", "b").size();
	}

	void order(List<String> names) {
		Collections.sort(names);
	}

	int wrapped() {
		return Collections.unmodifiableList(List.of("a", "b")).size();
	}

	int wrappedNames() {
		return Collections.unmodifiableList(Arrays.asList("a", "b")).size();
	}
}