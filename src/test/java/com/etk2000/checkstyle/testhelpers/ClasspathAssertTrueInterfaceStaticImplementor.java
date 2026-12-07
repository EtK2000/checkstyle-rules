package com.etk2000.checkstyle.testhelpers;

/**
 * Test helper: a classpath class declaring nothing that implements
 * {@link ClasspathAssertTrueInterfaceStatic}, whose static {@code assertTrue} neither it nor a
 * subclass inherits (JLS 8.4.8).
 */
public class ClasspathAssertTrueInterfaceStaticImplementor implements ClasspathAssertTrueInterfaceStatic {}