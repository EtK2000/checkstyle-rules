package com.etk2000.checkstyle.gradle.fix;

import static com.etk2000.checkstyle.gradle.fix.FullPipelineRunner.MIN_SDK;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.parallel.Isolated;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/**
 * A file Checkstyle can check but the fixer cannot read: its {@code #} is replaced by a byte that is
 * not UTF-8, which Checkstyle decodes to a replacement character while still reporting the
 * initializer, and the fixer's strict read fails on. Such a file does not compile, so it cannot be a
 * resource fixture.
 */
@Isolated
public class CheckstyleFixUnreadableFileTest {
	private static final String SOURCE = "class Unreadable {\n\t// #\n\tint x = 0;\n}";

	@Nonnull
	@TempDir
	Path tempDir;

	@Test
	public void doExecuteCountsAnUnreadableFileAsUnprocessable() throws Exception {
		final var file = tempDir.resolve("Unreadable.java").toFile();
		final var bytes = unreadableSource();
		Files.write(file.toPath(), bytes);
		final var changed = new ArrayList<File>();
		final var origErr = System.err;
		final var captured = new ByteArrayOutputStream();
		System.setErr(new PrintStream(captured));
		final int[] result;
		try {
			final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK);
			result = CheckstyleFixAction.doExecute(config, false, List.of(file), changed, CheckstyleFixAction.FIXERS, CheckstyleFixAction.MODULE_ID_FIXERS);
		}
		finally {
			System.setErr(origErr);
		}
		assertEquals(1, result[2]);
		assertArrayEquals(bytes, Files.readAllBytes(file.toPath()));
		assertEquals(List.of(), changed);
		assertEquals(
				"Skipping " + file + ": java.nio.charset.MalformedInputException: Input length = 1" + System.lineSeparator()
						+ "Could not process: [" + file + "]" + System.lineSeparator(),
				captured.toString()
		);
	}

	@Test
	public void fixUntilSettledThrowsOnAnUnreadableFile() throws Exception {
		final var file = tempDir.resolve("Unreadable.java").toFile();
		final var bytes = unreadableSource();
		Files.write(file.toPath(), bytes);
		final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK);
		final var origErr = System.err;
		System.setErr(new PrintStream(new ByteArrayOutputStream()));
		final IOException error;
		try {
			error = assertThrows(
					IOException.class,
					() -> CheckstyleFixAction.fixUntilSettled(config, List.of(file), CheckstyleFixAction.MAX_FIX_PASSES, CheckstyleFixAction.FIXERS, CheckstyleFixAction.MODULE_ID_FIXERS)
			);
		}
		finally {
			System.setErr(origErr);
		}
		assertEquals("Fixed and wrote every readable file; could not process 1 of them, listed above", error.getMessage());
		assertArrayEquals(bytes, Files.readAllBytes(file.toPath()));
	}

	@CheckReturnValue
	@Nonnull
	private byte[] unreadableSource() {
		final var bytes = SOURCE.getBytes(StandardCharsets.UTF_8);
		bytes[SOURCE.indexOf('#')] = (byte) 0xFF;
		return bytes;
	}
}