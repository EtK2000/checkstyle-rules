package com.etk2000.checkstyle.work;

import java.io.IOException;
import java.io.UncheckedIOException;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/**
 * Loads the classes whose name starts with {@code prefix} instrumented, whatever JVM it runs in, and shares
 * the rest and {@link WorkCounter}, whose stand-ins would otherwise call themselves.
 */
final class InstrumentingClassLoader extends ClassLoader {
	@Nonnull
	private final String prefix;

	InstrumentingClassLoader(@Nonnull String prefix) {
		super(InstrumentingClassLoader.class.getClassLoader());
		this.prefix = prefix;
	}

	@CheckReturnValue
	@Nonnull
	@Override
	protected Class<?> loadClass(@Nonnull String name, boolean resolve) throws ClassNotFoundException {
		if (!name.startsWith(prefix) || name.equals(WorkCounter.class.getName()))
			return super.loadClass(name, resolve);

		synchronized (getClassLoadingLock(name)) {
			final var loaded = findLoadedClass(name);
			if (loaded != null)
				return loaded;

			try (var classFile = getResourceAsStream(name.replace('.', '/') + ".class")) {
				if (classFile == null)
					throw new ClassNotFoundException(name);

				final var instrumented = WorkInstrumenter.instrument(classFile.readAllBytes());
				return defineClass(name, instrumented, 0, instrumented.length);
			}
			catch (IOException e) {
				throw new UncheckedIOException(e);
			}
		}
	}
}