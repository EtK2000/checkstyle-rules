package com.etk2000.checkstyle.inputs.preferspecificapi.unreadablechain;

import java.util.List;
import java.util.function.Consumer;

class Registry {
	static Grid make() {
		return new Grid();
	}

	final List<String> items = List.of("a");

	void each(Consumer<List<String>> action) {
		action.accept(items);
	}

	Grid grid() {
		return new Grid();
	}

	Registry self() {
		return this;
	}
}