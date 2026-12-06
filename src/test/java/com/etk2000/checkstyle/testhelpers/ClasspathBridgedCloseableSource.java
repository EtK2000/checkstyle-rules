package com.etk2000.checkstyle.testhelpers;

/**
 * Test helper whose generic {@code read} overloads each carry a javac bridge, {@code Object read()}
 * and {@code Object read(Object[])}, with no Signature.
 */
public class ClasspathBridgedCloseableSource implements ClasspathBoundReadSource<AutoCloseable> {
	@Override
	public <T extends AutoCloseable> T read() {
		return null;
	}

	@Override
	public <T extends AutoCloseable> T read(AutoCloseable... keys) {
		return null;
	}
}