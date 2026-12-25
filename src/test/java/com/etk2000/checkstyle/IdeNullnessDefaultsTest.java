package com.etk2000.checkstyle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.nio.file.Files;
import java.nio.file.Path;

import javax.annotation.Nonnull;

public class IdeNullnessDefaultsTest {
	private static final IdeNullnessDefaults ANDROIDX =
			new IdeNullnessDefaults("androidx.annotation.NonNull", "androidx.annotation.Nullable");
	private static final String MANAGER = """
			<?xml version="1.0" encoding="UTF-8"?>
			<project version="4">
				<component name="NullableNotNullManager">
					<option name="myDefaultNullable" value="androidx.annotation.Nullable" />
					<option name="myDefaultNotNull" value="androidx.annotation.NonNull" />
				</component>
			</project>
			""";

	@Nonnull
	private static Path write(@Nonnull Path project, @Nonnull String misc) throws Exception {
		final var idea = Files.createDirectories(project.resolve(".idea"));
		return Files.writeString(idea.resolve("misc.xml"), misc);
	}

	/** An XML file IntelliJ would not write, or one without both defaults, says nothing. */
	@ParameterizedTest
	@ValueSource(strings = {
			"",
			"<project version=\"4\"><component name=\"ProjectRootManager\" /></project>",
			"<project><component name=\"NullableNotNullManager\"><option name=\"myDefaultNotNull\" value=\"androidx.annotation.NonNull\" /></component></project>",
			"<project><component name=\"NullableNotNullManager\"><option name=\"myDefaultNullable\" value=\"androidx.annotation.Nullable\" /></component></project>",
			"<project><component name=\"Other\"><option name=\"myDefaultNullable\" value=\"a.Nullable\" /><option name=\"myDefaultNotNull\" value=\"a.NonNull\" /></component></project>",
			"<project><component name=\"NullableNotNullManager\">",
			"<!DOCTYPE project [<!ENTITY x \"androidx.annotation.NonNull\">]><project><component name=\"NullableNotNullManager\">"
					+ "<option name=\"myDefaultNullable\" value=\"androidx.annotation.Nullable\" /><option name=\"myDefaultNotNull\" value=\"&x;\" /></component></project>"
	})
	public void testIncompleteOrUnreadableFileSaysNothing(
			@Nonnull String misc, @Nonnull @TempDir Path dir
	) throws Exception {
		assertNull(IdeNullnessDefaults.read(write(dir, misc)));
	}

	@Test
	public void testMissingFileSaysNothing(@Nonnull @TempDir Path dir) {
		assertNull(IdeNullnessDefaults.read(dir.resolve(".idea/misc.xml")));
	}

	@Test
	public void testNearestIdeaDirectoryWins(@Nonnull @TempDir Path dir) throws Exception {
		write(dir, MANAGER.replace("androidx", "outer"));
		final var module = dir.resolve("app");
		write(module, MANAGER);
		assertEquals(ANDROIDX, IdeNullnessDefaults.find(Files.createDirectories(module.resolve("src/test/java"))));
	}

	/** An {@code .idea} directory without the setting ends the search, as it is the project's. */
	@Test
	public void testNearestIdeaDirectoryWithoutTheSettingStops(@Nonnull @TempDir Path dir) throws Exception {
		write(dir, MANAGER);
		final var module = dir.resolve("app");
		write(module, "<project version=\"4\" />");
		assertNull(IdeNullnessDefaults.find(Files.createDirectories(module.resolve("src/test/java"))));
	}

	@Test
	public void testNoIdeaDirectorySaysNothing(@Nonnull @TempDir Path dir) throws Exception {
		assertNull(IdeNullnessDefaults.find(Files.createDirectories(dir.resolve("app/src/test/java"))));
	}

	@Test
	public void testReadsBothDefaults(@Nonnull @TempDir Path dir) throws Exception {
		assertEquals(ANDROIDX, IdeNullnessDefaults.read(write(dir, MANAGER)));
	}
}