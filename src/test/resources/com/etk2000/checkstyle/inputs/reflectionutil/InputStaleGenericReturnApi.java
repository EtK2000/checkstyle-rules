package com.etk2000.checkstyle;

public class InputStaleGenericReturnApi {
	public static <U> U pick(U first) {
		return first;
	}
}