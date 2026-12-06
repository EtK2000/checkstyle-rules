package com.etk2000.checkstyle.inputs.redundantnumericsuffix.siblinghomonym;

import java.awt.geom.*;

/**
 * The sibling {@code Point2D.java} takes {@code Point2D} ahead of {@code java.awt.geom.*}
 * (JLS 6.4.1), and its {@code x} is an {@code Object}, which holds a {@code Long} only while the
 * suffix stays.
 */
class InputRedundantNumericSuffixSiblingHomonymClean {
	void move(Point2D.Double point) {
		point.x = 5L;
	}

	Object origin() {
		return new AffineTransform();
	}
}