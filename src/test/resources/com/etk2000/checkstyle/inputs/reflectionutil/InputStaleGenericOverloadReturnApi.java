package com.etk2000.checkstyle;

public class InputStaleGenericOverloadReturnApi {
	public static <U> U pick() {
		return null;
	}

	@SafeVarargs
	public static <U> U pick(String first, U... values) {
		return values[0];
	}
}