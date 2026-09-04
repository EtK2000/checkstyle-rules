package com.etk2000.checkstyle.inputs.preferbulkoperation.siblinghomonym;

import java.util.Iterator;
import java.util.List;

class ArrayList implements Iterable<String> {
	void add(String item) {
	}

	@Override
	public Iterator<String> iterator() {
		return List.of("a").iterator();
	}
}