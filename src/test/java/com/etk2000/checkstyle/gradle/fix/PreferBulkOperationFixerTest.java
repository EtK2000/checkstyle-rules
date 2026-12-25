package com.etk2000.checkstyle.gradle.fix;

import static java.util.Objects.requireNonNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class PreferBulkOperationFixerTest {
	private static final String TOPIC = "preferbulkoperation";

	private final CheckstyleFixer fixer = new PreferBulkOperationFixer();

	/**
	 * The positive partner of {@link #testSiblingHomonymsLeaveNothingToRewrite}: a single-type import
	 * names the JDK class outright (JLS 7.5.1), so the fixer handed the file's path still rewrites
	 * every loop beside the sibling homonyms.
	 */
	@Test
	public void testExplicitImportBeatsSiblingHomonym() throws Exception {
		final var resource = "/com/etk2000/checkstyle/inputs/" + TOPIC
				+ "/siblinghomonym/InputExplicitImportBeatsSiblingHomonym.java";
		final var file = Path.of(requireNonNull(PreferBulkOperationFixerTest.class.getResource(resource)).toURI());
		final var lines = Files.readAllLines(file, StandardCharsets.UTF_8);
		final var imports = new ArrayList<Set<String>>();
		FixContext.setFilePath(file.toString());
		try {
			for (var line = 0; line < lines.size(); ++line) {
				final var column = lines.get(line).indexOf("for (");
				if (column < 0)
					continue;
				imports.add(
						assertInstanceOf(
								FixResult.class, fixer.fix(lines, line, column), lines.get(line)
						).importsToAdd()
				);
			}
		}
		finally {
			FixContext.clearFilePath();
		}
		assertEquals(4, imports.size(), "the fixture lost its loops, the assertion would be vacuous");
		assertEquals(
				List.of(Set.of(), Set.of("java.util.Collections"), Set.of(), Set.of("java.util.Arrays")),
				imports,
				"one entry per loop in file order: addAll, addArray, addFrom, fill"
		);
	}

	/**
	 * The sibling {@code ArrayList.java}, {@code Arrays.java}, {@code Collections.java} and
	 * {@code System.java} take those names beside the file, so the fixer, handed the file's path as
	 * the pipeline hands it, finds no loop to rewrite. Without a path it rewrites each one.
	 */
	@Test
	public void testSiblingHomonymsLeaveNothingToRewrite() throws Exception {
		final var resource = "/com/etk2000/checkstyle/inputs/" + TOPIC + "/siblinghomonym/cases.clean.java";
		final var file = Path.of(requireNonNull(PreferBulkOperationFixerTest.class.getResource(resource)).toURI());
		final var lines = Files.readAllLines(file, StandardCharsets.UTF_8);
		for (var line = 0; line < lines.size(); ++line) {
			final var column = lines.get(line).indexOf("for (");
			if (column < 0)
				continue;
			assertInstanceOf(FixResult.class, fixer.fix(lines, line, column), lines.get(line));
			FixContext.setFilePath(file.toString());
			try {
				assertEquals(
						new SkipResult(SkipMessages.FIX_NO_TARGET), fixer.fix(lines, line, column), lines.get(line)
				);
			}
			finally {
				FixContext.clearFilePath();
			}
		}
	}
}