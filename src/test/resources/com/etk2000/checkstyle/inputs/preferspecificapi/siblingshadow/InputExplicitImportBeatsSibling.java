package com.etk2000.checkstyle.inputs.preferspecificapi.siblingshadow;

import org.junit.Assert;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * The sibling {@code Arrays.java}, {@code Collections.java}, {@code Collectors.java} and
 * {@code Assert.java} in this directory take those names ahead of an on-demand import, but a
 * single-type import names the class outright (JLS 7.5.1), so every call here is the JDK's or
 * JUnit's and is reported.
 */
class InputExplicitImportBeatsSibling {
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