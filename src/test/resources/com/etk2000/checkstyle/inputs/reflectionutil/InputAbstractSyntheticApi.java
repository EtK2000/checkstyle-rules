package com.etk2000.checkstyle;

/**
 * Probe for an interface carrying an abstract synthetic method that is not a bridge, the shape r8
 * writes and javac does not. A separate class from {@link InputAbstractBridgeApi} because a name can
 * only be defined once per JVM. The test ORs {@code ACC_SYNTHETIC} onto the first method below.
 */
public interface InputAbstractSyntheticApi {
	Object bridged();

	String real();
}