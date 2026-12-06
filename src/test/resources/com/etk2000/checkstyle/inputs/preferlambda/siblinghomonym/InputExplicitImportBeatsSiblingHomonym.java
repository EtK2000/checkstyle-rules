package com.etk2000.checkstyle.inputs.preferlambda.siblinghomonym;

import java.util.function.Supplier;

/**
 * The sibling {@code Supplier.java} in this directory takes the name ahead of an on-demand import,
 * but a single-type import names the JDK interface outright (JLS 7.5.1), so the anonymous class
 * here implements a functional interface and is reported. The sibling {@code Runnable.java} has its
 * counterpart inline in {@code PreferLambdaCheckTest}: a single-type import of
 * {@code java.lang.Runnable} is one the project's lint rejects as redundant.
 */
class InputExplicitImportBeatsSiblingHomonym {
	Object supplier() {
		return new Supplier<String>() {
			@Override
			public String get() {
				return "a";
			}
		};
	}
}