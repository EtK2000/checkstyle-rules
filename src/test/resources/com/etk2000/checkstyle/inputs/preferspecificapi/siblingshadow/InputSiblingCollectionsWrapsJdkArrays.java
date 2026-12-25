package com.etk2000.checkstyle.inputs.preferspecificapi.siblingshadow;

import java.util.*;
import java.util.Arrays;

/**
 * The sibling {@code Collections.java} takes the name ahead of {@code java.util.*}, while the
 * single-type import keeps {@code Arrays} the JDK's: the wrapper is not the JDK one, so it is not
 * collapsed, and the {@code Arrays.asList} inside it is handed to a method that may mutate it, so it
 * is not reported either.
 */
class InputSiblingCollectionsWrapsJdkArrays {
	int wrappedNames() {
		return Collections.unmodifiableList(Arrays.asList("a", "b")).size();
	}
}