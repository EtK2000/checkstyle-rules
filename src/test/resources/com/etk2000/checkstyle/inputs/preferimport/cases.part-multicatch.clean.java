package com.etk2000.checkstyle.inputs.preferimport;

import com.foo.EmptyStackException;

class InputPreferImportMultiCatchAllBareClean {
	void three(Runnable task) {
		try {
			task.run();
		}
		catch (IllegalStateException | ArithmeticException | ClassCastException e) {
			throw new IllegalStateException(e);
		}
	}

	void two(Runnable task) {
		try {
			task.run();
		}
		catch (IllegalStateException | ArithmeticException e) {
			throw new IllegalStateException(e);
		}
	}
}

class InputPreferImportMultiCatchBoundByImportClean {
	void boundFirst(Runnable task) {
		try {
			task.run();
		}
		catch (java.util.EmptyStackException | EmptyStackException e) {
			throw new IllegalStateException(e);
		}
	}

	void boundLast(Runnable task) {
		try {
			task.run();
		}
		catch (EmptyStackException | java.util.EmptyStackException e) {
			throw new IllegalStateException(e);
		}
	}
}

class InputPreferImportMultiCatchBoundByJavaLangClean {
	void both(Runnable task) {
		try {
			task.run();
		}
		catch (com.foo.ArithmeticException | com.foo.ClassCastException e) {
			throw new IllegalStateException(e);
		}
	}

	void last(Runnable task) {
		try {
			task.run();
		}
		catch (IllegalStateException | com.foo.ArithmeticException e) {
			throw new IllegalStateException(e);
		}
	}
}

class InputPreferImportMultiCatchEnclosingTypeClean {
	static class Boom extends RuntimeException {}

	void read(Runnable task) {
		try {
			task.run();
		}
		catch (IllegalStateException | InputPreferImportMultiCatchEnclosingTypeClean.Boom e) {
			throw new IllegalStateException(e);
		}
	}
}

class InputPreferImportMultiCatchHomonymAnnotatedClean {
	com.b.Blackout blackout;

	void read(Runnable task) {
		try {
			task.run();
		}
		catch (IllegalStateException | com.a.@Ann Blackout e) {
			throw new IllegalStateException(e);
		}
	}
}

class InputPreferImportMultiCatchHomonymClean {
	void adjacent(Runnable task) {
		try {
			task.run();
		}
		catch (com.a.Outage | com.b.Outage e) {
			throw new IllegalStateException(e);
		}
	}

	void apart(Runnable task) {
		try {
			task.run();
		}
		catch (com.a.Crash | IllegalStateException | com.b.Crash e) {
			throw new IllegalStateException(e);
		}
	}
}

class InputPreferImportMultiCatchHomonymFieldClean {
	com.b.Glitch glitch;

	void read(Runnable task) {
		try {
			task.run();
		}
		catch (IllegalStateException | com.a.Glitch e) {
			throw new IllegalStateException(e);
		}
	}
}