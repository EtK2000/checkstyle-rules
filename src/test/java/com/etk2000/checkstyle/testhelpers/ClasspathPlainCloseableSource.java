package com.etk2000.checkstyle.testhelpers;

/** Test helper with the same generic {@code read} overloads as {@link ClasspathBridgedCloseableSource}, and no bridges. */
public class ClasspathPlainCloseableSource {
	public <T extends AutoCloseable> T read() {
		return null;
	}

	public <T extends AutoCloseable> T read(AutoCloseable... keys) {
		return null;
	}
}