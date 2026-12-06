package com.etk2000.checkstyle.inputs.preferspecificapi.siblingshadow;

import org.junit.Assert;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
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