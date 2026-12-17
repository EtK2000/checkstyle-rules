package com.etk2000.checkstyle.inputs.preferimport;

import static java.awt.geom.Point2D.Double;

class InputPreferImportStaticImportMemberTypeSingleClean {
	java.lang.Double field;

	Object classLiteral() {
		return java.lang.Double.class;
	}

	double fieldAccess() {
		return java.lang.Double.MAX_VALUE;
	}

	Object point() {
		return new Double(1, 2);
	}
}