package com.etk2000.checkstyle.testhelpers;

/**
 * {@link ClasspathVarargsArrayDiamond}'s supertypes in the other order, so the varargs answer is not
 * whichever {@code getMethods()} happens to list second.
 */
@FunctionalInterface
public interface ClasspathArrayArrayDiamond extends ClasspathArrayParamSam, ClasspathVarargsParamSam {}