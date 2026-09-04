package com.etk2000.checkstyle.testhelpers;

/**
 * Test helper inheriting {@code String m()} beside {@code Object m()}, the plain covariant diamond.
 * {@code ReflectionUtilTest.DiamondSam} is the same shape and carries the unit-level rows; this one
 * exists because a check fixture can only name a type that is on the classpath, and a
 * fixture-declared interface never resolves reflectively.
 */
@FunctionalInterface
public interface ClasspathObjectStringDiamond extends ClasspathObjectSam, ClasspathStringSam {}