package com.etk2000.checkstyle.inputs.preferspecificapi.importcollisions;

import com.etk2000.checkstyle.testhelpers.ClasspathJdkNamedMembers.MapHolder.*;
import com.etk2000.checkstyle.testhelpers.ClasspathJdkNamedMembers.SetHolder.*;

import java.util.Collections;

/**
 * The on-demand imports bring in a classpath {@code Map} and {@code Set} other than the JDK's, so
 * neither replacement is reported, while the {@code List} one still is.
 */
class InputOnDemandImportOfAnotherMapAndSet {
	int emptyList() {
		return Collections.emptyList().size();
	}

	int emptyMap() {
		return Collections.emptyMap().size();
	}

	int emptySet() {
		return Collections.emptySet().size();
	}
}