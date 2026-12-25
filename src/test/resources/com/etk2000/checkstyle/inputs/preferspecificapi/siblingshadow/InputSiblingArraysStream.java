package com.etk2000.checkstyle.inputs.preferspecificapi.siblingshadow;

import java.util.*;
import java.util.stream.Collectors;

/**
 * The collector and the filter are the JDK's, but the sibling {@code Arrays.java} takes its name
 * ahead of {@code java.util.*}, so what its {@code stream} answers is no proven JDK stream.
 */
class InputSiblingArraysStream {
	int filtered(String[] values) {
		return Arrays.stream(values).filter(Objects::nonNull).collect(Collectors.toUnmodifiableList()).size();
	}
}