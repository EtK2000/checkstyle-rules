package com.etk2000.checkstyle.testhelpers;

import java.util.List;

import javax.annotation.Nonnull;

/**
 * Test helper: a generic functional interface whose method writes a parameterised type that does
 * not name its type variable, which a raw use erases all the same (JLS 9.9): a lambda typed by a raw
 * {@code ClasspathRawErasureSam} takes a raw {@code List}.
 */
public interface ClasspathRawErasureSam<T> {
	@Nonnull
	Object m(@Nonnull List<String> names, @Nonnull T value);
}