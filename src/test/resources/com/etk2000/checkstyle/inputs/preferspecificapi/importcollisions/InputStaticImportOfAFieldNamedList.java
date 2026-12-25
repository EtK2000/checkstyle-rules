package com.etk2000.checkstyle.inputs.preferspecificapi.importcollisions;

import static com.etk2000.checkstyle.testhelpers.ClasspathStaticImportBindings.List;

import java.util.Collections;

/**
 * The static import brings in a field named {@code List}, which obscures any type of the name
 * (JLS 6.4.2), so {@code List.of()} would read as a member of that field: no {@code List}
 * replacement is reported, while the {@code Map} one still is.
 */
class InputStaticImportOfAFieldNamedList {
	int empty() {
		return Collections.emptyList().size();
	}

	int emptyMap() {
		return Collections.emptyMap().size();
	}

	Object indexed() {
		return List;
	}
}