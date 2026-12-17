package com.etk2000.checkstyle.testhelpers;

import static com.etk2000.checkstyle.testhelpers.ClasspathMemberTypes.Byte;

class InputPreferImportStaticImportMemberTypeSamePackageSinglePackagePrivateClean {
	java.lang.Byte typed;

	Object used() {
		return new Byte();
	}
}