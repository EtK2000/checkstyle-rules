package com.etk2000.checkstyle.gradle;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.List;
import java.util.Set;

import javax.annotation.Nonnull;

public class ModuleClassesPresentTest {
	@Nonnull
	@TempDir
	Path dir;

	@Test
	public void testClassFileInALaterDirectory() throws Exception {
		final var classes = Files.createDirectories(dir.resolve("classes/demo/deep"));
		Files.writeString(classes.resolve("Holder.class"), "");
		final var directories = List.of(
				dir.resolve("missing").toFile(),
				Files.createDirectories(dir.resolve("empty")).toFile(),
				dir.resolve("classes").toFile()
		);
		assertTrue(ModuleClassesPresent.anyClass(directories));
	}

	@Test
	public void testDirectoryNamedLikeAClassIsNoClass() throws Exception {
		Files.createDirectories(dir.resolve("classes/demo/Holder.class"));
		assertFalse(ModuleClassesPresent.anyClass(List.of(dir.resolve("classes").toFile())));
	}

	/** A result read from classes that could not all be seen is never reused. */
	@Test
	public void testUnreadableDirectoryCountsAsHoldingAClass() throws Exception {
		final var locked = Files.createDirectories(dir.resolve("classes/demo"));
		Files.setPosixFilePermissions(locked, Set.of());
		try {
			assertTrue(ModuleClassesPresent.anyClass(List.of(dir.resolve("classes").toFile())));
		}
		finally {
			Files.setPosixFilePermissions(locked, PosixFilePermissions.fromString("rwx------"));
		}
	}
}