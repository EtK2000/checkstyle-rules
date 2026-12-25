package com.etk2000.checkstyle.inputs.preferspecificapi.siblingtypes;

class Stream {
	static java.util.stream.Stream<String> of(String value) {
		return java.util.stream.Stream.of(value, null);
	}
}