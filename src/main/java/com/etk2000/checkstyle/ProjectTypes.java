package com.etk2000.checkstyle;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/**
 * The classes a project compiles against, as {@link ReflectionUtil} looks them up, with what it has
 * learned about each name. A checkstyle run {@link #enter enters} its project's classpath
 * ({@link ProjectClasspath}) in a loader of its own, so neither Checkstyle's dependencies nor this
 * plugin's pass for project types, and closes the {@link ProjectTypesScope} when done. What a thread
 * entered last is what its lookups see, as a run enters, looks up and closes on one thread, so runs
 * that overlap in one JVM (two tasks of a build, or modules sharing a worker) each see their own,
 * and a scope entered inside another (a fix run's Checker) hands the outer one back when closed. A
 * loader lives while any scope of its classpath is open: scopes of the same classpath share it, and
 * the last to close closes it with its jars. Until a thread enters one (tests, an IDE, the
 * Checkstyle CLI) its lookups go through the loader this plugin was loaded by.
 */
public final class ProjectTypes {
	private static final Logger LOGGER = System.getLogger(ProjectTypes.class.getName());
	private static final Map<ProjectClasspathFile, ProjectTypes> SHARED = new HashMap<>();
	private static final ProjectTypes PLUGIN =
			new ProjectTypes(new ProjectClasspathFile(List.of(), List.of()), ProjectTypes.class.getClassLoader());
	private static final Set<List<File>> UNREADABLE_BOOT_WARNED = ConcurrentHashMap.newKeySet();
	private static final ThreadLocal<ProjectTypesScope> INSTALLED = new ThreadLocal<>();

	/**
	 * The loader of {@code classpath}, shared with the threads that have it installed already, else
	 * opened outside the lock: when another thread opens the same classpath meanwhile, the one put
	 * first is kept and the other closed.
	 */
	@CheckReturnValue
	@Nonnull
	private static ProjectTypes acquire(@Nonnull ProjectClasspathFile classpath) {
		synchronized (SHARED) {
			final var shared = SHARED.get(classpath);
			if (shared != null) {
				++shared.users;
				return shared;
			}
		}

		final var opened = open(classpath);
		final ProjectTypes kept;
		synchronized (SHARED) {
			kept = SHARED.computeIfAbsent(classpath, key -> opened);
			++kept.users;
		}
		if (kept != opened)
			opened.close();
		return kept;
	}

	@CheckReturnValue
	@Nonnull
	static ProjectTypes current() {
		final var installed = INSTALLED.get();
		return installed == null ? PLUGIN : installed.types;
	}

	/**
	 * Makes the project classpath of {@code classpath} what this thread's lookups see until the
	 * returned scope closes, after its boot classpath: an Android project's {@code android.jar},
	 * which also limits the JDK packages lookups reach to the ones it lists
	 * ({@link SdkPlatformLoader}). Without one, or when none of its entries can be read, the whole
	 * platform loader stays visible, as a Java project compiles against it.
	 */
	@CheckReturnValue
	@Nonnull
	public static ProjectTypesScope enter(@Nonnull ProjectClasspathFile classpath) {
		final var scope = new ProjectTypesScope(acquire(classpath), INSTALLED.get());
		INSTALLED.set(scope);
		return scope;
	}

	/**
	 * Closes {@code scope} and every scope this thread entered inside it and left open, as a
	 * {@link ProjectClasspath} does when its Checker throws before destroying it, then restores what
	 * the thread had before {@code scope}.
	 */
	static void exit(@Nonnull ProjectTypesScope scope) {
		var open = INSTALLED.get();
		while (open != null && open != scope)
			open = open.previous;
		if (open == null)
			throw new IllegalStateException("A project classpath scope must be closed on the thread that entered it");

		for (var inner = INSTALLED.get(); inner != scope; inner = inner.previous)
			release(inner);
		release(scope);
		if (scope.previous == null)
			INSTALLED.remove();
		else
			INSTALLED.set(scope.previous);
	}

	@CheckReturnValue
	@Nonnull
	private static ProjectTypes open(@Nonnull ProjectClasspathFile classpath) {
		final var urls = Stream.of(classpath.bootClasspath(), classpath.moduleClasses(), classpath.projectClasspath())
				.flatMap(List::stream)
				.map(ProjectTypes::toUrl)
				.toArray(URL[]::new);
		final var parent = parentFor(classpath.bootClasspath());
		return new ProjectTypes(
				classpath,
				new FreshClassLoader(urls, parent, classpath.moduleClasses(), classpath.moduleSourceRoots())
		);
	}

	/**
	 * The JDK {@code bootClasspath} leaves visible: all of it without one, else the packages its
	 * readable entries list. When none of its entries lists a package (they are missing, say),
	 * limiting the JDK to that would leave every JDK type unresolved, so all of it stays visible,
	 * with a warning the first time that boot classpath is seen.
	 */
	@CheckReturnValue
	@Nonnull
	private static ClassLoader parentFor(@Nonnull List<File> bootClasspath) {
		if (bootClasspath.isEmpty())
			return ClassLoader.getPlatformClassLoader();
		final var packages = SdkPlatformLoader.packagesOf(bootClasspath);
		if (!packages.isEmpty())
			return new SdkPlatformLoader(packages);
		if (UNREADABLE_BOOT_WARNED.add(bootClasspath)) {
			LOGGER.log(
					Level.WARNING,
					"No boot classpath entry of this Android project can be read, so its classes resolve against the whole JDK: " + bootClasspath
			);
		}
		return ClassLoader.getPlatformClassLoader();
	}

	/** Marks {@code scope} closed and closes its loader once no other open scope uses it. */
	private static void release(@Nonnull ProjectTypesScope scope) {
		scope.closed = true;
		final var types = scope.types;
		synchronized (SHARED) {
			if (--types.users > 0)
				return;
			SHARED.remove(types.classpath);
		}
		types.close();
	}

	@CheckReturnValue
	@Nonnull
	private static URL toUrl(@Nonnull File file) {
		try {
			return file.toURI().toURL();
		}
		catch (MalformedURLException e) {
			throw new IllegalArgumentException("Not a classpath entry: " + file, e);
		}
	}

	/** What each module directory is ({@link AndroidModule}), read once while this is entered. */
	final Map<Path, AndroidModule> androidModules = new ConcurrentHashMap<>();
	/** What each name loads as, empty when it does not. */
	final Map<String, Optional<Class<?>>> cache = new ConcurrentHashMap<>();
	/** The {@link ReflectionUtil#constructorShapes} of each loaded class, empty when they cannot be read. */
	final Map<String, Optional<List<ConstructorShape>>> constructorShapes = new ConcurrentHashMap<>();
	/** What the files of each source root import ({@link SourceRootImports#of}), read once while this is entered. */
	final Map<Path, SourceRootImports> sourceRootImports = new ConcurrentHashMap<>();

	@Nonnull
	final ClassLoader loader;
	/** The classpath this loads from, and the source roots of the sources looking types up in it. */
	@Nonnull
	final ProjectClasspathFile classpath;
	/** How many open scopes, on any thread, have this entered, read and written under {@link #SHARED}'s lock. */
	private int users;

	private ProjectTypes(@Nonnull ProjectClasspathFile classpath, @Nonnull ClassLoader loader) {
		this.classpath = classpath;
		this.loader = loader;
	}

	/** Closes the loader {@link #open} made, which only an entered classpath has. */
	private void close() {
		try {
			((URLClassLoader) loader).close();
		}
		catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}
}