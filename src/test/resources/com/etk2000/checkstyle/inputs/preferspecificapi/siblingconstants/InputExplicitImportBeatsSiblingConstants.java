package com.etk2000.checkstyle.inputs.preferspecificapi.siblingconstants;

import java.util.Arrays;
import java.util.concurrent.TimeUnit;

/**
 * The single-type import names the JDK's {@code TimeUnit} ahead of the sibling
 * {@code TimeUnit.java} (JLS 7.5.1), so its enum constants are proven and the list is reported.
 */
class InputExplicitImportBeatsSiblingConstants {
	int units() {
		return Arrays.asList(TimeUnit.SECONDS, TimeUnit.MINUTES).size();
	}
}