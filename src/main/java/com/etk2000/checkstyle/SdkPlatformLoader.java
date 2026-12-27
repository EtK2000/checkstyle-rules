package com.etk2000.checkstyle;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.jar.JarFile;
import java.util.zip.ZipEntry;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/**
 * The JDK an Android project sees: the platform loader, limited to the packages its boot classpath
 * lists. {@code android.jar}'s own {@code java.*} classes can never be defined outside the JDK, so
 * the JDK's copies stand in for them, but a package Android lacks ({@code java.awt},
 * {@code java.lang.management}) stays out of reach. A class in a listed package is visible whatever
 * API level added it: {@code android.jar} is the compileSdk level, and the minSdk checks gate what
 * an older device lacks.
 */
final class SdkPlatformLoader extends ClassLoader {
	/** {@link #packagesOf} by each entry's path and modification time, so an SDK updated in place is listed again. */
	private static final Map<List<String>, Set<String>> PACKAGES = new ConcurrentHashMap<>();

	@CheckReturnValue
	@Nonnull
	private static Set<String> list(@Nonnull List<File> bootClasspath) {
		final var packages = new HashSet<String>();
		for (var entry : bootClasspath) {
			if (!entry.isFile())
				continue;

			try (var jar = new JarFile(entry)) {
				jar.stream()
						.map(ZipEntry::getName)
						.filter(name -> name.endsWith(JavaFiles.CLASS_SUFFIX) && name.lastIndexOf('/') > 0)
						.forEach(name -> packages.add(name.substring(0, name.lastIndexOf('/')).replace('/', '.')));
			}
			catch (IOException e) {
				throw new UncheckedIOException("Cannot read boot classpath entry " + entry, e);
			}
		}
		return Set.copyOf(packages);
	}

	/** The packages the readable entries of {@code bootClasspath} list classes in, listed once per boot classpath. */
	@CheckReturnValue
	@Nonnull
	static Set<String> packagesOf(@Nonnull List<File> bootClasspath) {
		final var key =
				bootClasspath.stream().map(entry -> entry.getAbsolutePath() + '@' + entry.lastModified()).toList();
		final var cached = PACKAGES.get(key);
		if (cached != null)
			return cached;

		final var listed = list(bootClasspath);
		final var raced = PACKAGES.putIfAbsent(key, listed);
		return raced == null ? listed : raced;
	}

	@Nonnull
	private final Set<String> packages;

	SdkPlatformLoader(@Nonnull Set<String> packages) {
		super(ClassLoader.getPlatformClassLoader());
		this.packages = packages;
	}

	@CheckReturnValue
	@Nonnull
	@Override
	protected Class<?> loadClass(@Nonnull String name, boolean resolve) throws ClassNotFoundException {
		final var lastDot = name.lastIndexOf('.');
		if (lastDot < 0 || !packages.contains(name.substring(0, lastDot)))
			throw new ClassNotFoundException(name);
		return super.loadClass(name, resolve);
	}
}