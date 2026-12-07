package com.etk2000.checkstyle.testhelpers;

import java.util.List;

import javax.annotation.Nonnull;

/** Test helper returning the raw spelling of {@link ClasspathListArraySam}'s array type. */
public interface ClasspathRawListArraySam {
	@Nonnull
	List[] m();
}