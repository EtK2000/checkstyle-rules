package com.etk2000.checkstyle.testhelpers;

import static com.etk2000.checkstyle.testhelpers.ClasspathMemberTypes.ClasspathScopeBase;
import static com.etk2000.checkstyle.testhelpers.ClasspathMemberTypes.Integer;
import static com.etk2000.checkstyle.testhelpers.InputPreferImportStaticImportMemberTypeSingleTwoImportsClean.Holder.Integer;

class InputPreferImportSamePackageOutranksJavaLangClean {
	java.lang.Process process;
}

class InputPreferImportStaticImportMemberTypeSamePackageSingleClean {
	com.etk2000.checkstyle.testhelpers.ClasspathScopeBase base;

	Object used() {
		return new ClasspathScopeBase();
	}
}

class InputPreferImportStaticImportMemberTypeSingleTwoImportsClean {
	static class Holder {
		static int Integer;
	}

	java.lang.Integer typed;

	Object record() {
		return new Integer();
	}
}

class InputPreferImportInheritedMemberTypeSamePackageClean {
	static class Sub extends ClasspathMemberTypes {
		java.lang.Byte typed;
	}
}