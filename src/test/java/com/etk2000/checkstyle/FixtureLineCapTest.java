package com.etk2000.checkstyle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/**
 * Caps every {@code cases.*} fixture file at {@link #MAX_LINES} lines, counted like {@code wc -l} (newline
 * bytes, so a last line without a trailing newline is not counted). A topic that outgrows the cap splits
 * into {@code cases.part-<concern>.*} files. Case-name uniqueness across a topic's parts is guarded by
 * {@link CaseSliceOrderingTest}.
 */
public class FixtureLineCapTest {
	private static final int MAX_LINES = 1_000;
	private static final Path RESOURCES_ROOT = Path.of("src/test/resources");

	@CheckReturnValue
	private static int newlineCount(@Nonnull byte[] content) {
		var count = 0;
		for (var b : content) {
			if (b == '\n')
				++count;
		}
		return count;
	}

	@CheckReturnValue
	@Nonnull
	private static List<String> overCap(@Nonnull Path root) throws IOException {
		final var violations = new ArrayList<String>();
		try (var paths = Files.walk(root)) {
			for (var path : paths.filter(p -> Files.isRegularFile(p) && p.getFileName().toString().startsWith("cases.")).sorted().toList()) {
				final var lines = newlineCount(Files.readAllBytes(path));
				if (lines > MAX_LINES)
					violations.add(root.relativize(path) + ": " + lines + " lines");
			}
		}
		return violations;
	}

	private static void writeLines(@Nonnull Path file, int newlines) throws IOException {
		Files.createDirectories(file.getParent());
		Files.writeString(file, "x\n".repeat(newlines) + "last");
	}

	@Test
	public void allCasesFiles_haveAtMostMaxLines() throws IOException {
		final var violations = overCap(RESOURCES_ROOT);
		if (!violations.isEmpty())
			fail("Fixture files must have at most " + MAX_LINES + " lines; split the topic into cases.part-<concern>.* files:\n  " + String.join("\n  ", violations));
	}

	@Test
	public void newlineCount_countsNewlineBytesLikeWc() {
		assertEquals(0, newlineCount(new byte[0]));
		assertEquals(0, newlineCount("a".getBytes(StandardCharsets.UTF_8)));
		assertEquals(1, newlineCount("a\n".getBytes(StandardCharsets.UTF_8)));
		assertEquals(2, newlineCount("a\r\nb\nc".getBytes(StandardCharsets.UTF_8)));
	}

	@Test
	public void overCap_acceptsAFileAtTheCap(@TempDir Path root) throws IOException {
		writeLines(root.resolve("topic/cases.in.java"), MAX_LINES);
		assertEquals(List.of(), overCap(root));
	}

	@Test
	public void overCap_flagsAFileOneLinePastTheCap(@TempDir Path root) throws IOException {
		writeLines(root.resolve("topic/cases.part-alpha.in.fieldconsolidation.events"), MAX_LINES + 1);
		assertEquals(
				List.of(
						Path.of("topic/cases.part-alpha.in.fieldconsolidation.events") + ": " + (MAX_LINES + 1)
								+ " lines"
				),
				overCap(root)
		);
	}

	@Test
	public void overCap_ignoresANonCasesFile(@TempDir Path root) throws IOException {
		writeLines(root.resolve("topic/fragments.in.java"), MAX_LINES + 1);
		assertEquals(List.of(), overCap(root));
	}
}