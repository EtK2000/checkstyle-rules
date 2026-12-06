// === case: receiver_same_file_override_spelled_qualified_warns ===
// imports: java.util.Date
class InputPreferVarReceiverSameFileOverrideSpelledQualifiedWarnsSliceViolation {
	static class Store {
		String put(Date value) {
			return "Store";
		}
	}

	static class TimedStore extends Store {
		@Override
		String put(Date value) {
			return "TimedStore";
		}
	}

	static TimedStore create() {
		return new TimedStore();
	}

	void m() {
		final Store store = create();
		System.out.println(store.put(new Date()));
	}
}
// === end ===