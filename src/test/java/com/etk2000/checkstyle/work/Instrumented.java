package com.etk2000.checkstyle.work;

import java.lang.reflect.InvocationTargetException;
import java.util.Arrays;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * An instrumented copy of a class, whose static methods, told apart by name, can be run and their work
 * counted. Whoever runs one holds the {@link #LOCK} resource, since the count is one for the whole JVM.
 */
public record Instrumented(@Nonnull Class<?> type) {
	public static final String LOCK = "WorkCounter";

	@Nullable
	static Object callIn(@Nonnull Class<?> type, @Nonnull String name, @Nonnull Object... arguments) throws Exception {
		final var method = Arrays.stream(type.getDeclaredMethods())
				.filter(candidate -> candidate.getName().equals(name))
				.findFirst()
				.orElseThrow();
		method.setAccessible(true);
		try {
			return method.invoke(null, arguments);
		}
		catch (InvocationTargetException e) {
			if (e.getCause() instanceof Error error)
				throw error;
			throw (Exception) e.getCause();
		}
	}

	@CheckReturnValue
	@Nonnull
	public static Instrumented of(@Nonnull Class<?> original) throws ClassNotFoundException {
		final var name = original.getName();
		return new Instrumented(Class.forName(name, true, new InstrumentingClassLoader(name)));
	}

	@Nullable
	Object call(@Nonnull String name, @Nonnull Object... arguments) throws Exception {
		return callIn(type, name, arguments);
	}

	@CheckReturnValue
	public long countOf(@Nonnull String name, @Nonnull Object... arguments) throws Exception {
		final var start = WorkCounter.count();
		call(name, arguments);
		return WorkCounter.count() - start;
	}
}