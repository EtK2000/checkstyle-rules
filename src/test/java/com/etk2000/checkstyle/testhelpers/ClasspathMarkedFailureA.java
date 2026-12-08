package com.etk2000.checkstyle.testhelpers;

/** Test helper: with {@link ClasspathMarkedFailureB}, a multi-catch whose least upper bound is an intersection. */
public class ClasspathMarkedFailureA extends RuntimeException implements ClasspathFailureMarker {}