package com.etk2000.checkstyle.inputs.preferimport;

import static com.etk2000.checkstyle.testhelpers.ClasspathMemberTypes.*;
import static java.awt.geom.Point2D.*;

class InputPreferImportStaticImportMemberTypeOnDemandKindsClean {
	static class Failure extends java.lang.Exception {}

	abstract static class Task implements java.lang.Runnable {}

	com.etk2000.checkstyle.testhelpers.ClasspathScopeBase base;
	java.lang.Integer boxed;

	@java.lang.Deprecated
	Object annotated() {
		return null;
	}
}

class InputPreferImportStaticImportMemberTypeOnDemandClean {
	java.lang.Double field;

	Object classLiteral() {
		return java.lang.Double.class;
	}

	double methodCall() {
		return java.lang.Double.parseDouble("1");
	}
}