package com.etk2000.checkstyle;

/**
 * An exact type key ({@link ReflectionUtil#exactMethods}) grew past
 * {@link ProvenTypes#MAX_KEY_LENGTH}. Stackless and shared, as it is thrown on a hot path and never
 * logged.
 */
final class OversizedKeyException extends RuntimeException {
	static final OversizedKeyException INSTANCE = new OversizedKeyException();

	private OversizedKeyException() {
		super(null, null, false, false);
	}
}