package com.etk2000.checkstyle.testhelpers;

import com.etk2000.checkstyle.testhelpers.chain.ClasspathChainMiddle;

/** Test helper: back in {@link ClasspathChainBase}'s package, but past a superclass that inherits none of its package-private methods. */
public class ClasspathChainSub extends ClasspathChainMiddle {}