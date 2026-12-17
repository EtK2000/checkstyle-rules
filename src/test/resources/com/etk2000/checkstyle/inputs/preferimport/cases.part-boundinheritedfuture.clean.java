package com.etk2000.checkstyle.inputs.preferimport;

import com.etk2000.checkstyle.testhelpers.ClasspathHidingFuture;

import java.util.concurrent.Future.State;

class InputPreferImportInheritedMemberTypeHidingOtherClean {
	abstract static class Hiding extends ClasspathHidingFuture {
		java.util.concurrent.Future.State state;
	}

	State used() {
		return null;
	}
}