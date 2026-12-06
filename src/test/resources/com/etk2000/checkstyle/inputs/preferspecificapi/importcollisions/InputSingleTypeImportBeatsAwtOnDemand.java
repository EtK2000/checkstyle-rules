package com.etk2000.checkstyle.inputs.preferspecificapi.importcollisions;

import java.awt.*;
import java.util.Collections;
import java.util.List;

/**
 * The single-type import makes {@code List} the JDK's ahead of {@code java.awt.*} (JLS 6.4.1), so
 * the {@code List} replacement is reported.
 */
class InputSingleTypeImportBeatsAwtOnDemand {
	List<String> empty() {
		return Collections.emptyList();
	}

	Object frame() {
		return new Frame();
	}
}