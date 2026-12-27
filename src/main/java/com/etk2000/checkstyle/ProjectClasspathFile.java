package com.etk2000.checkstyle;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/**
 * The classpath the Gradle plugin hands a checkstyle run ({@link ProjectClasspath}): the module's
 * own classes directories ({@code moduleClasses}, nearest first, the main ones as well for a test
 * run), then what it compiles against ({@code projectClasspath}), with the source roots of the
 * sources it checks and those of every source the module's own classes were compiled from
 * ({@code moduleSourceRoots}), which tell an own class to trust ({@link FreshClassLoader}): one
 * entry per line, {@value #BOOT}, {@value #MODULE_CLASSES}, {@value #PROJECT}, {@value #SOURCE} or
 * {@value #MODULE_SOURCE}, a tab, then its path. A file is what crosses into the Checkstyle worker,
 * as a config property can only carry a string known while the build is configured, before any
 * classpath resolves.
 */
public record ProjectClasspathFile(
		@Nonnull List<File> bootClasspath,
		@Nonnull List<File> moduleClasses,
		@Nonnull List<File> projectClasspath,
		@Nonnull List<File> sourceRoots,
		@Nonnull List<File> moduleSourceRoots
) {
	private static final char SEPARATOR = '\t';
	static final String BOOT = "boot";
	static final String MODULE_CLASSES = "classes";
	static final String MODULE_SOURCE = "module";
	static final String PROJECT = "project";
	static final String SOURCE = "source";

	private static void append(@Nonnull StringBuilder text, @Nonnull String kind, @Nonnull List<File> entries) {
		for (var entry : entries)
			text.append(kind).append(SEPARATOR).append(entry.getAbsolutePath()).append('\n');
	}

	/** The classpath {@code file} lists, a line that is not one entry left out. */
	@CheckReturnValue
	@Nonnull
	public static ProjectClasspathFile read(@Nonnull Path file) throws IOException {
		final var boot = new ArrayList<File>();
		final var classes = new ArrayList<File>();
		final var modules = new ArrayList<File>();
		final var project = new ArrayList<File>();
		final var sources = new ArrayList<File>();
		for (var line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
			final var separator = line.indexOf(SEPARATOR);
			if (separator < 0)
				continue;

			final var entry = new File(line.substring(separator + 1));
			switch (line.substring(0, separator)) {
				case BOOT -> boot.add(entry);
				case MODULE_CLASSES -> classes.add(entry);
				case MODULE_SOURCE -> modules.add(entry);
				case PROJECT -> project.add(entry);
				case SOURCE -> sources.add(entry);
				default -> {
				}
			}
		}
		return new ProjectClasspathFile(boot, classes, project, sources, modules);
	}

	/** Copies every list, so a classpath can key the loaders {@link ProjectTypes} shares. */
	public ProjectClasspathFile {
		bootClasspath = List.copyOf(bootClasspath);
		moduleClasses = List.copyOf(moduleClasses);
		moduleSourceRoots = List.copyOf(moduleSourceRoots);
		projectClasspath = List.copyOf(projectClasspath);
		sourceRoots = List.copyOf(sourceRoots);
	}

	/** A classpath whose sources' roots are unknown, so a file's root is told from its path. */
	public ProjectClasspathFile(@Nonnull List<File> bootClasspath, @Nonnull List<File> projectClasspath) {
		this(bootClasspath, projectClasspath, List.of());
	}

	/** A classpath whose classes are never told stale, their sources unknown. */
	public ProjectClasspathFile(
			@Nonnull List<File> bootClasspath, @Nonnull List<File> projectClasspath, @Nonnull List<File> sourceRoots
	) {
		this(bootClasspath, projectClasspath, sourceRoots, List.of());
	}

	/** A classpath without classes of the module's own, every entry read as it stands. */
	public ProjectClasspathFile(
			@Nonnull List<File> bootClasspath,
			@Nonnull List<File> projectClasspath,
			@Nonnull List<File> sourceRoots,
			@Nonnull List<File> moduleSourceRoots
	) {
		this(bootClasspath, List.of(), projectClasspath, sourceRoots, moduleSourceRoots);
	}

	@CheckReturnValue
	@Nonnull
	public String format() {
		final var text = new StringBuilder();
		append(text, BOOT, bootClasspath);
		append(text, MODULE_CLASSES, moduleClasses);
		append(text, PROJECT, projectClasspath);
		append(text, SOURCE, sourceRoots);
		append(text, MODULE_SOURCE, moduleSourceRoots);
		return text.toString();
	}

	/** Writes {@link #format} to {@code file}, creating its directory. */
	public void write(@Nonnull Path file) throws IOException {
		Files.createDirectories(file.getParent());
		Files.writeString(file, format());
	}
}