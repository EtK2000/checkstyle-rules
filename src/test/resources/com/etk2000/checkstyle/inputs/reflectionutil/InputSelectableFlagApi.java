package com.etk2000.checkstyle;

/**
 * Probe for a flag javac never writes on its own on a callable overload. The test ORs
 * {@code ACC_BRIDGE} or {@code ACC_SYNTHETIC} onto the first method below, so the two must stay in
 * this order.
 */
public interface InputSelectableFlagApi {
	Object m(Integer value);

	String m(String value);
}