package com.etk2000.checkstyle.inputs.preferspecificapi.unreadablechain;

import static com.etk2000.checkstyle.inputs.preferspecificapi.unreadablechain.Registry.make;

import java.util.List;
import java.util.Map;
import java.util.Objects;

class InputPreferSpecificApiUnreadableChainClean extends Registry {
	static class Box {
		Object get(int index) {
			return null;
		}
	}

	Box box() {
		return new Box();
	}

	boolean contains(Registry registry) {
		return registry.grid().indexOf("key") >= 0;
	}

	Object deep(Registry registry) {
		return registry.self().self().grid().get(0);
	}

	Object erasedGeneric(Map<String, List<String>> map) {
		return map.get("key").get(0);
	}

	Object first(Registry registry) {
		return registry.grid().get(0);
	}

	Object inherited() {
		return grid().get(0);
	}

	Object last(Registry registry) {
		return registry.grid().get(registry.grid().size() - 1);
	}

	Object memberType() {
		return box().get(0);
	}

	boolean notFound(Registry registry) {
		return registry.grid().indexOf("key") != -1;
	}

	Object ownFirst() {
		return ownGrid().get(0);
	}

	Grid ownGrid() {
		return grid();
	}

	Object staticImported() {
		return make().get(0);
	}

	Object typeVariableReturn(List<String> list) {
		return Objects.requireNonNull(list).get(0);
	}
}