package com.etk2000.checkstyle.inputs.redundantnumericsuffix.siblinghomonym;

import java.awt.geom.Point2D;

/**
 * A single-type import names the JDK class outright (JLS 7.5.1), so the sibling
 * {@code Point2D.java} does not take the name and the suffix on a {@code double} field's value is
 * reported.
 */
class InputExplicitImportBeatsSiblingHomonym {
	void move(Point2D.Double point) {
		point.x = 5L;
	}
}