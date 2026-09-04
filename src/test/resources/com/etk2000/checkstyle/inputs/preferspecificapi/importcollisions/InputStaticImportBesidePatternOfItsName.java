package com.etk2000.checkstyle.inputs.preferspecificapi.importcollisions;

import static com.etk2000.checkstyle.testhelpers.ClasspathStaticImportBindings.List;

import java.util.Map;

/**
 * {@code List} in {@link #first} reads the statically imported field, whose type has no
 * {@code getFirst()}. A pattern of the same name elsewhere in the file must not make it read as an
 * unwritten receiver type.
 */
class InputStaticImportBesidePatternOfItsName {
	Object first() {
		return List.get(0);
	}

	Object size(Object o) {
		if (o instanceof Map<?, ?> List)
			return List.size();
		return null;
	}
}