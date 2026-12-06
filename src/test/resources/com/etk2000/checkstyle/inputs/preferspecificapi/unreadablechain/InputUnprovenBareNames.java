package com.etk2000.checkstyle.inputs.preferspecificapi.unreadablechain;

/**
 * Bare-name receivers beside the unreadable {@code Registry.java}, whose types nothing proves: an
 * implicitly typed lambda parameter, bare or written {@code var}, and an inherited field fail open,
 * while a {@code var} local fails closed.
 */
class InputUnprovenBareNames extends Registry {
	void eachFirst() {
		each(list -> System.out.println(list.get(0)));
	}

	void eachVarFirst() {
		each((var list) -> System.out.println(list.get(0)));
	}

	Object inheritedFirst() {
		return items.get(0);
	}

	Object varCopyFirst() {
		final var copy = items;
		return copy.get(0);
	}

	Object varGridFirst() {
		final var grid = make();
		return grid.get(0);
	}
}