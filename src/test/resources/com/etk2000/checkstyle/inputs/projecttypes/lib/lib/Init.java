package lib;

public class Init {
	public static int count;

	static {
		System.setProperty("com.etk2000.checkstyle.ProjectTypesTest.initRan", "true");
	}

	public static int value() {
		return count;
	}
}