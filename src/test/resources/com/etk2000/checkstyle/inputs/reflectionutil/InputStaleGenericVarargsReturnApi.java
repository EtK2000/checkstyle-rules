package com.etk2000.checkstyle;

public class InputStaleGenericVarargsReturnApi {
	@SafeVarargs
	public static <U> U pick(U... values) {
		return values[0];
	}
}