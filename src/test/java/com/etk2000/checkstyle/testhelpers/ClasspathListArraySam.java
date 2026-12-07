package com.etk2000.checkstyle.testhelpers;

import java.util.List;

import javax.annotation.Nonnull;

/** Test helper returning a generic array type. */
public interface ClasspathListArraySam {
	@Nonnull
	List<String>[] m();
}