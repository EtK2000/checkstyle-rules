// === case: receiver_same_file_classpath_supertype_same_simple_name_overload_warns ===
// imports: java.sql.Date
// imports: java.util.Timer
// imports: java.util.TimerTask
class InputPreferVarReceiverSameFileClasspathSupertypeSameSimpleNameOverloadWarnsSliceViolation {
	static class SqlTimer extends Timer {
		void schedule(TimerTask task, Date time) {
		}
	}

	static SqlTimer create() {
		return new SqlTimer();
	}

	void m(TimerTask task) {
		final Timer timer = create();
		timer.schedule(task, new Date(0));
	}
}
// === end ===