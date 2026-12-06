package com.etk2000.checkstyle;

/**
 * Probe for an interface carrying an abstract bridge, which javac never writes. The test ORs
 * {@code ACC_BRIDGE} onto the first method below, so the two must stay in this order.
 */
public interface InputAbstractBridgeApi {
	Object bridged();

	String real();
}