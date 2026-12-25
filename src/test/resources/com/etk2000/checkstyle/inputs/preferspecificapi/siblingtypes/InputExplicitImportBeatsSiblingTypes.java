package com.etk2000.checkstyle.inputs.preferspecificapi.siblingtypes;

import java.time.Period;
import java.util.Arrays;

/**
 * The single-type import names the JDK's {@code Period} ahead of the sibling {@code Period.java}
 * (JLS 7.5.1), whose {@code getDays()} is an {@code int}, so the list is reported.
 */
class InputExplicitImportBeatsSiblingTypes {
	int parameterType(Period period) {
		return Arrays.asList(period.getDays(), 7).size();
	}
}