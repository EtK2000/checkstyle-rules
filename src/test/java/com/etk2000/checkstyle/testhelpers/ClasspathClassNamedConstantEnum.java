package com.etk2000.checkstyle.testhelpers;

/**
 * Test helper enum whose constant is named {@code String}, so a static import of it brings in a
 * variable that obscures {@code java.lang.String} (JLS 6.5.2), with a fixed-arity {@code format}
 * and a variable-arity {@code join} of its own.
 */
public enum ClasspathClassNamedConstantEnum {
	String;

	public CharSequence format(CharSequence pattern, Object[] args) {
		return pattern;
	}

	public CharSequence join(CharSequence delimiter, CharSequence... parts) {
		return delimiter;
	}
}