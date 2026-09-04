package com.etk2000.checkstyle.gradle.fix;

import static com.etk2000.checkstyle.gradle.fix.FixerTestUtil.assertSkipResult;
import static java.util.Objects.requireNonNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class RedundantArrayCreationFixerTest {
	private static final String TOPIC = "redundantarraycreation";

	private final CheckstyleFixer fixer = new RedundantArrayCreationFixer();

	/**
	 * The positive partner of {@link #testSiblingHomonymsLeaveNothingToRewrite}: a single-type import
	 * names the JDK class outright (JLS 7.5.1), so the fixer handed the file's path still unwraps
	 * the array beside the sibling homonym.
	 */
	@Test
	public void testExplicitImportBeatsSiblingHomonym() throws Exception {
		final var resource = "/com/etk2000/checkstyle/inputs/" + TOPIC + "/siblinghomonym/InputExplicitImportBeatsSiblingHomonym.java";
		final var file = Path.of(requireNonNull(RedundantArrayCreationFixerTest.class.getResource(resource)).toURI());
		final var lines = Files.readAllLines(file, StandardCharsets.UTF_8);
		var arrays = 0;
		FixContext.setFilePath(file.toString());
		try {
			for (var line = 0; line < lines.size(); ++line) {
				final var column = lines.get(line).indexOf("new String[]");
				if (column < 0)
					continue;
				assertInstanceOf(FixResult.class, fixer.fix(lines, line, column), lines.get(line));
				++arrays;
			}
		}
		finally {
			FixContext.clearFilePath();
		}
		assertEquals(1, arrays, "the fixture lost its array, the assertion would be vacuous");
	}

	/**
	 * The sibling {@code Paths.java} and {@code ProcessBuilder.java} take those names beside the
	 * file, so the fixer, handed the file's path as the pipeline hands it, finds no array to unwrap.
	 * Without a path it unwraps each one.
	 */
	@Test
	public void testSiblingHomonymsLeaveNothingToRewrite() throws Exception {
		final var resource = "/com/etk2000/checkstyle/inputs/" + TOPIC + "/siblinghomonym/cases.clean.java";
		final var file = Path.of(requireNonNull(RedundantArrayCreationFixerTest.class.getResource(resource)).toURI());
		final var lines = Files.readAllLines(file, StandardCharsets.UTF_8);
		var arrays = 0;
		for (var line = 0; line < lines.size(); ++line) {
			final var column = lines.get(line).indexOf("new String[]");
			if (column < 0)
				continue;
			assertInstanceOf(FixResult.class, fixer.fix(lines, line, column), lines.get(line));
			FixContext.setFilePath(file.toString());
			try {
				assertEquals(new SkipResult(SkipMessages.FIX_NO_TARGET), fixer.fix(lines, line, column), lines.get(line));
			}
			finally {
				FixContext.clearFilePath();
			}
			++arrays;
		}
		assertEquals(3, arrays, "the fixture lost an array, the assertion would be vacuous");
	}

	@Test
	public void testUnparseableBuffer() throws Exception {
		assertSkipResult(fixer, TOPIC, "unparseable_buffer", SkipMessages.FIX_UNPARSEABLE);
	}
}