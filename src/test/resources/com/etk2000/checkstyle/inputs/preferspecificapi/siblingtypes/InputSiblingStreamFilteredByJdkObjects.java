package com.etk2000.checkstyle.inputs.preferspecificapi.siblingtypes;

import java.util.Objects;
import java.util.stream.*;

/**
 * The filter is the JDK's {@code Objects::nonNull}, but the sibling {@code Stream.java} takes the
 * name of what it filters ahead of {@code java.util.stream.*}, so no JDK stream is proven.
 */
class InputSiblingStreamFilteredByJdkObjects {
	int filtered() {
		return Stream.of("a").filter(Objects::nonNull).collect(Collectors.toUnmodifiableList()).size();
	}
}