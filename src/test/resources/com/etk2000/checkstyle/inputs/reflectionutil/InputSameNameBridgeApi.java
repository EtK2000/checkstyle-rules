package com.etk2000.checkstyle;

/**
 * Probe for an abstract bridge sharing the kept method's name. The test ORs {@code ACC_BRIDGE} onto
 * the first method below and renames it {@code m}, so the two must stay in this order.
 */
public interface InputSameNameBridgeApi {
	Object bridgedM();

	String m();
}