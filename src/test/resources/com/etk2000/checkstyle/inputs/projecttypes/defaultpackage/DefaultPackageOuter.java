public class DefaultPackageOuter {
	public static class Inner {
		public static Inner make() {
			return new Inner();
		}
	}

	public static class Mid {
		public static class Leaf {}
	}
}