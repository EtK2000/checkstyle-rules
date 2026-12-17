package com.etk2000.checkstyle.inputs.preferimport;

import static com.etk2000.checkstyle.inputs.preferimport.InputPreferImportStaticImportMemberTypeSameFileOwnerSingleClean.PointHolder.Double;

import java.awt.geom.Point2D;

class InputPreferImportStaticImportMemberTypeSameFileOwnerSingleClean {
	abstract static class PointHolder extends Point2D {}

	java.lang.Double field;

	Object point() {
		return new Double();
	}
}