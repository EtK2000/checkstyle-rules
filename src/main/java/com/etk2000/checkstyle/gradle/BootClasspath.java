package com.etk2000.checkstyle.gradle;

import java.io.File;
import java.util.List;

import javax.annotation.Nonnull;

/**
 * A module's boot classpath ({@link ProjectClasspaths#bootClasspath}). {@code unavailable} when AGP
 * could not give it, so the checks reading it ran without Android types: their result is then
 * neither cached nor taken as up to date, and the build is kept out of the configuration cache, so
 * the next build asks AGP again.
 */
record BootClasspath(@Nonnull List<File> files, boolean unavailable) {
	static final BootClasspath NONE = new BootClasspath(List.of(), false);

	BootClasspath {
		files = List.copyOf(files);
	}
}