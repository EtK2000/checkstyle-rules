package com.etk2000.checkstyle.testhelpers;

import java.util.List;

/** Test helper returning a wildcard-parameterised type. */
public interface ClasspathWildcardListSam {
	List<? extends Number> m();
}