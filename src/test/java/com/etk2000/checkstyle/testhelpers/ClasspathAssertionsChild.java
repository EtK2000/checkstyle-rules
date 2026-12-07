package com.etk2000.checkstyle.testhelpers;

import org.junit.jupiter.api.Assertions;

/** Test helper: a classpath class declaring nothing, between a subclass and JUnit's {@link Assertions}. */
public class ClasspathAssertionsChild extends Assertions {}