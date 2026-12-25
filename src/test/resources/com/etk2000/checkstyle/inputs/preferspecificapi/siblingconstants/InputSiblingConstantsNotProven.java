package com.etk2000.checkstyle.inputs.preferspecificapi.siblingconstants;

import java.util.Arrays;
import java.util.concurrent.*;

/**
 * The sibling {@code Integer.java} takes the name ahead of {@code java.lang}, and the sibling
 * {@code TimeUnit.java} ahead of {@code java.util.concurrent.*}. Their constants are null, so
 * neither list's elements are proven and neither {@code asList} is reported.
 */
class InputSiblingConstantsNotProven {
	int boxed() {
		return Arrays.asList(Integer.valueOf(1), 2).size();
	}

	int integers() {
		return Arrays.asList(Integer.MAX_VALUE, 2).size();
	}

	int units() {
		return Arrays.asList(TimeUnit.SECONDS, TimeUnit.MINUTES).size();
	}
}