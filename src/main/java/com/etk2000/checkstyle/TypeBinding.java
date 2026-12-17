package com.etk2000.checkstyle;

/**
 * What a simple type name reads as where it is written ({@link VariableScope#lookupType}): the
 * qualified type asked about, another type, nothing, or no answer because a class the answer depends
 * on cannot be read.
 */
public enum TypeBinding {
	ITSELF,
	NONE,
	OTHER,
	UNKNOWN
}