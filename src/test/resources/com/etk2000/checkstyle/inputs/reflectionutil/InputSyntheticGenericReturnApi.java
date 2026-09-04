package com.etk2000.checkstyle;

/**
 * Probe for a synthetic flag javac never writes on a callable method. The test ORs a flag onto
 * {@code alone} and onto the first {@code fetch} and {@code pick} below, so each pair of overloads
 * must stay in this order, and breaks the first {@code pick}'s Signature.
 */
public interface InputSyntheticGenericReturnApi {
	<T> T alone();

	Object fetch(Integer value);

	<T> T fetch(String value);

	<T> T pick(Integer value);

	<T> T pick(String value);
}