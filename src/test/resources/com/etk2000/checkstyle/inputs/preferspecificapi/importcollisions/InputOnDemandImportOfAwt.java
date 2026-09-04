package com.etk2000.checkstyle.inputs.preferspecificapi.importcollisions;

import java.awt.*;
import java.util.Collections;

/**
 * {@code java.awt.*} brings in {@code java.awt.List}, which an inserted single-type import of
 * {@code java.util.List} would shadow for every other use of the name: no {@code List} replacement
 * is reported, while the {@code Map} one still is.
 */
class InputOnDemandImportOfAwt {
	Object empty() {
		return Collections.emptyList();
	}

	Object emptyMap() {
		return Collections.emptyMap();
	}

	Object frame() {
		return new Frame();
	}
}