package mod;

public class Outer {
	public static class Inner {
		public static class Deep {
		}
	}

	static final Object ANONYMOUS = new Object() {
	};

	static Object local() {
		class Local {
		}

		return new Local();
	}
}