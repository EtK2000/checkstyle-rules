package com.etk2000.checkstyle.inputs.preferimport;

import static com.etk2000.checkstyle.inputs.preferimport.InputPreferImportStaticImportMemberTypeSameFileOwnerChainClean.ChainHolder.*;

import java.awt.geom.Point2D;

class InputPreferImportStaticImportMemberTypeSameFileOwnerChainClean {
	abstract static class ChainHolder extends PointHolder {}

	abstract static class PointHolder extends Point2D {}

	java.lang.Double field;
}