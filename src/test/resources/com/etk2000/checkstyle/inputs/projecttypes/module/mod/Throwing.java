package mod;

public final class Throwing {
	static final int VALUE = Integer.parseInt("never initialized by a lookup");

	public static int value() {
		return VALUE;
	}

	private Throwing() {
	}
}