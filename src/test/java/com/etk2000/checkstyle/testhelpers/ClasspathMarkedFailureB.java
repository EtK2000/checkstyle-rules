package com.etk2000.checkstyle.testhelpers;

/** Test helper: with {@link ClasspathMarkedFailureA}, a multi-catch whose least upper bound is an intersection. */
public class ClasspathMarkedFailureB extends RuntimeException implements ClasspathFailureMarker {}