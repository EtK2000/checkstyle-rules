package com.etk2000.checkstyle.inputs.preferspecificapi.siblingtypes;

import java.time.*;
import java.util.*;
import java.util.stream.*;

/**
 * The sibling {@code Objects.java}, {@code Period.java} and {@code Stream.java} take their names
 * ahead of the on-demand imports, wherever the file writes them: as a qualifier, or only as the type
 * of a parameter, a field or a method. What they answer may be null, so nothing here is reported.
 */
class InputSiblingTypesNotProven {
	private final Period field = new Period();

	int fieldType() {
		return Arrays.asList(field.getDays(), 7).size();
	}

	int filtered(List<String> names) {
		return names.stream().filter(Objects::nonNull).collect(Collectors.toUnmodifiableList()).size();
	}

	int parameterType(Period period) {
		return Arrays.asList(period.getDays(), 7).size();
	}

	Period period() {
		return field;
	}

	int returnType() {
		return Arrays.asList(period().getDays(), 7).size();
	}

	int streamed() {
		return Stream.of("a").collect(Collectors.toUnmodifiableList()).size();
	}
}