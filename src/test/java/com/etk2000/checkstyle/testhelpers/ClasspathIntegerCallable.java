package com.etk2000.checkstyle.testhelpers;

import java.util.concurrent.Callable;

/**
 * Test helper reproducing the shape the collapse was written for, which
 * {@code org.codehaus.plexus.util.cli.CommandLineCallable} carries on a real classpath: an abstract
 * method narrowing an inherited {@code V call()} to the type argument the subinterface binds. Here
 * the declared return and the substituted one agree, so the answer must stay {@code Integer}.
 */
@FunctionalInterface
public interface ClasspathIntegerCallable extends Callable<Integer> {
	@Override
	Integer call();
}