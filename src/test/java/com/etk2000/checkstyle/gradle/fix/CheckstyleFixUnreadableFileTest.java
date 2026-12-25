package com.etk2000.checkstyle.gradle.fix;

import static com.etk2000.checkstyle.gradle.fix.FullPipelineRunner.MIN_SDK;
import static com.etk2000.checkstyle.gradle.fix.FullPipelineRunner.PIPELINE_TOPIC;
import static com.etk2000.checkstyle.gradle.fix.FullPipelineRunner.pipelineSource;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etk2000.checkstyle.NoArrayTrailingCommaCheck;
import com.etk2000.checkstyle.TestResources;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.parallel.Isolated;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AccessDeniedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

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
		final var unprocessed = new HashSet<File>();
		final var origErr = System.err;
		final var captured = new ByteArrayOutputStream();
		System.setErr(new PrintStream(captured));
		final int[] result;
		try {
			final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK);
			result = CheckstyleFixAction.doExecute(config, false, List.of(file), changed, new HashMap<>(), unprocessed, CheckstyleFixAction.FIXERS, CheckstyleFixAction.MODULE_ID_FIXERS);
		}
		finally {
			System.setErr(origErr);
		}
		assertEquals(1, result[2]);
		assertEquals(Set.of(file), unprocessed);
		assertArrayEquals(bytes, Files.readAllBytes(file.toPath()));
		assertEquals(List.of(), changed);
		assertEquals(
				"Skipping " + file + ": java.nio.charset.MalformedInputException: Input length = 1" + System.lineSeparator()
						+ "Could not process: [" + file + "]" + System.lineSeparator(),
				captured.toString()
		);
	}

	/**
	 * A file a fix wrote that turns unreadable before the next pass reads it again is counted once,
	 * though the pass's own read and the wrapping of the long lines both fail on it.
	 */
	@Test
	public void fixUntilSettledCountsAFileTurnedUnreadableBetweenPassesOnce() throws Exception {
		final var unreadable = tempDir.resolve("A.java").toFile();
		final var breaker = tempDir.resolve("B.java").toFile();
		final var source = pipelineSource("do_execute_dry_run_does_not_modify_file");
		Files.writeString(unreadable.toPath(), source);
		Files.writeString(breaker.toPath(), source.replace("class T", "class U"));
		final var bytes = unreadableSource();
		final var unreadableFixed = new AtomicBoolean();
		// the files' order can change between passes, so the file is changed once more: a pass that reads
		// it before the breaker's fix corrupts it writes it again, and the pass after fails to read it
		final CheckstyleFixer breaksTheOtherFile = (lines, lineIndex, column) -> {
			final var line = lines.get(lineIndex);
			if (lines.contains("class T {")) {
				unreadableFixed.set(true);
				final var fixed = line.contains("{1, 2,}") ? line.replace("{1, 2,}", "{1, 2, 3,}") : line.replace("{1, 2, 3,}", "{1, 2, 3, 4,}");
				return new FixResult(lineIndex, lineIndex, List.of(fixed));
			}
			try {
				if (unreadableFixed.get() && !Arrays.equals(bytes, Files.readAllBytes(unreadable.toPath())))
					Files.write(unreadable.toPath(), bytes);
			}
			catch (IOException e) {
				throw new UncheckedIOException(e);
			}
			if (line.contains("{1, 2,}"))
				return new FixResult(lineIndex, lineIndex, List.of(line.replace("{1, 2,}", "{1, 2, 3,}")));
			throw new IllegalStateException("left the file as is");
		};
		final var fixers = new HashMap<>(CheckstyleFixAction.FIXERS);
		fixers.put(NoArrayTrailingCommaCheck.class.getName(), breaksTheOtherFile);
		final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK);
		final var origErr = System.err;
		final var origOut = System.out;
		final var captured = new ByteArrayOutputStream();
		System.setErr(new PrintStream(captured));
		System.setOut(new PrintStream(new ByteArrayOutputStream()));
		final IOException error;
		try {
			error = assertThrows(
					IOException.class,
					() -> CheckstyleFixAction.fixUntilSettled(config, List.of(unreadable, breaker), CheckstyleFixAction.MAX_FIX_PASSES, fixers, CheckstyleFixAction.MODULE_ID_FIXERS)
			);
		}
		finally {
			System.setErr(origErr);
			System.setOut(origOut);
		}
		assertEquals("Fixed and wrote every readable file; could not process 1 of them, listed above", error.getMessage());
		assertArrayEquals(bytes, Files.readAllBytes(unreadable.toPath()));
		final var skipped = "Skipping " + unreadable.getAbsolutePath() + ": java.nio.charset.MalformedInputException: Input length = 1";
		assertEquals(List.of(skipped), captured.toString().lines().filter(line -> line.startsWith("Skipping ")).toList(), captured::toString);
	}

	/**
	 * A file a fix wrote that turns unreadable before the long lines are wrapped is reported once,
	 * though the files settle twice, and counted as unprocessed, while the other file is still wrapped.
	 */
	@Test
	public void fixUntilSettledKeepsRewrappingPastAnUnreadableFile() throws Exception {
		final var unreadable = tempDir.resolve("A.java").toFile();
		final var wrapped = tempDir.resolve("B.java").toFile();
		Files.writeString(unreadable.toPath(), pipelineSource("do_execute_dry_run_does_not_modify_file"));
		final var slice = TestResources.loadCaseSlice(PIPELINE_TOPIC, "rewrap_assign_field_one_over");
		Files.writeString(wrapped.toPath(), String.join("\n", slice.inputLines()));
		final var bytes = unreadableSource();
		final var calls = new AtomicInteger();
		final CheckstyleFixer breaksTheFileOnPassTwo = (lines, lineIndex, column) -> {
			if (calls.incrementAndGet() == 1)
				return new FixResult(lineIndex, lineIndex, List.of(lines.get(lineIndex).replace("{1, 2,}", "{1, 2, 3,}")));
			try {
				Files.write(unreadable.toPath(), bytes);
			}
			catch (IOException e) {
				throw new UncheckedIOException(e);
			}
			throw new IllegalStateException("broke the file");
		};
		final var fixers = new HashMap<>(CheckstyleFixAction.FIXERS);
		fixers.put(NoArrayTrailingCommaCheck.class.getName(), breaksTheFileOnPassTwo);
		final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK);
		final var origErr = System.err;
		final var origOut = System.out;
		final var captured = new ByteArrayOutputStream();
		final var capturedOut = new ByteArrayOutputStream();
		System.setErr(new PrintStream(captured));
		System.setOut(new PrintStream(capturedOut));
		final IOException error;
		try {
			error = assertThrows(
					IOException.class,
					() -> CheckstyleFixAction.fixUntilSettled(config, List.of(unreadable, wrapped), CheckstyleFixAction.MAX_FIX_PASSES, fixers, CheckstyleFixAction.MODULE_ID_FIXERS)
			);
		}
		finally {
			System.setErr(origErr);
			System.setOut(origOut);
		}
		assertEquals(2, calls.get());
		assertEquals("Fixed and wrote every readable file; could not process 1 of them, listed above", error.getMessage());
		assertArrayEquals(bytes, Files.readAllBytes(unreadable.toPath()));
		assertEquals(String.join("\n", slice.fixedLines()), Files.readString(wrapped.toPath()));
		assertEquals(
				List.of("Could not rewrap " + unreadable.getAbsoluteFile() + ": java.nio.charset.MalformedInputException: Input length = 1"),
				captured.toString().lines().filter(line -> line.startsWith("Could not rewrap ")).toList()
		);
		assertEquals(
				List.of("Rewrapped 1 long lines in 1 files"),
				capturedOut.toString().lines().filter(line -> line.startsWith("Rewrapped ")).toList()
		);
	}

	/**
	 * A file a fix wrote that turns read-only before its long line is wrapped keeps the fixed text, is
	 * reported once and counted as unprocessed, and stays out of the summary, while another file is
	 * still wrapped.
	 */
	@Test
	public void fixUntilSettledKeepsRewrappingPastAnUnwritableFile() throws Exception {
		final var host = tempDir.resolve("A.java").toFile();
		final var unwritable = tempDir.resolve("B.java").toFile();
		final var wrapped = tempDir.resolve("C.java").toFile();
		Files.writeString(host.toPath(), pipelineSource("do_execute_dry_run_does_not_modify_file"));
		final var slice = TestResources.loadCaseSlice(PIPELINE_TOPIC, "rewrap_assign_field_one_over");
		final var source = String.join("\n", slice.inputLines());
		Files.writeString(unwritable.toPath(), source);
		Files.writeString(wrapped.toPath(), source);
		final var calls = new AtomicInteger();
		final CheckstyleFixer locksTheFileOnPassTwo = (lines, lineIndex, column) -> {
			if (calls.incrementAndGet() == 1)
				return new FixResult(lineIndex, lineIndex, List.of(lines.get(lineIndex).replace("{1, 2,}", "{1, 2, 3,}")));
			assertTrue(unwritable.setWritable(false));
			throw new IllegalStateException("locked the file");
		};
		final var fixers = new HashMap<>(CheckstyleFixAction.FIXERS);
		fixers.put(NoArrayTrailingCommaCheck.class.getName(), locksTheFileOnPassTwo);
		final var config = CheckstyleFixAction.createCheckerConfig(MIN_SDK);
		final var origErr = System.err;
		final var origOut = System.out;
		final var capturedErr = new ByteArrayOutputStream();
		final var capturedOut = new ByteArrayOutputStream();
		System.setErr(new PrintStream(capturedErr));
		System.setOut(new PrintStream(capturedOut));
		final IOException error;
		try {
			error = assertThrows(
					IOException.class,
					() -> CheckstyleFixAction.fixUntilSettled(config, List.of(host, unwritable, wrapped), CheckstyleFixAction.MAX_FIX_PASSES, fixers, CheckstyleFixAction.MODULE_ID_FIXERS)
			);
		}
		finally {
			unwritable.setWritable(true);
			System.setErr(origErr);
			System.setOut(origOut);
		}
		assertEquals(2, calls.get());
		assertEquals("Fixed and wrote every readable file; could not process 1 of them, listed above", error.getMessage());
		assertEquals(source.replace("3000000000l", "3000000000L"), Files.readString(unwritable.toPath()));
		assertEquals(String.join("\n", slice.fixedLines()), Files.readString(wrapped.toPath()));
		final var rewrapErrors = capturedErr.toString().lines().filter(line -> line.startsWith("Could not rewrap ")).toList();
		assertEquals(1, rewrapErrors.size(), capturedErr::toString);
		assertTrue(rewrapErrors.getFirst().startsWith("Could not rewrap " + unwritable.getAbsoluteFile() + ": " + AccessDeniedException.class.getName()), rewrapErrors::getFirst);
		assertEquals(
				List.of("Rewrapped 1 long lines in 1 files"),
				capturedOut.toString().lines().filter(line -> line.startsWith("Rewrapped ")).toList()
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