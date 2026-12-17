package com.etk2000.checkstyle;

public class InputLinkageProbeFieldNamedLikeMember {
	public static class Member {
		public static int length() {
			return -1;
		}
	}

	public static InputLinkageProbeMissing missing;
}