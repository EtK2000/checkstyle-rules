package com.etk2000.checkstyle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.TreeMap;
import java.util.TreeSet;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

public class CaseSliceOrderingTest {
	private static final Path INPUTS_ROOT = Path.of("src/test/resources/com/etk2000/checkstyle/inputs");

	/**
	 * Fragment files carry the same {@code // === case: ===} markers as case slices
	 * and are loaded by name, so they need the same ordering and uniqueness
	 * guarantees. They were outside this guard until a duplicate name in one of them
	 * made two tests load the same body.
	 */
	@CheckReturnValue
	private static boolean isCaseSliceFile(@Nonnull String filename) {
		return (filename.startsWith("cases.") || filename.startsWith("fragments.")) && filename.endsWith(".java");
	}

	/**
	 * Each case name of {@code topicDir} that more than one of its {@code cases.*.in.java} files (base, key or
	 * part) declares, with those files. {@code loadCaseSlice} reads the first file holding a name, so a name
	 * in two of them silently tests only one body.
	 */
	@CheckReturnValue
	@Nonnull
	private static List<String> namesInSeveralInputFiles(@Nonnull Path topicDir) throws IOException {
		final var filesByName = new TreeMap<String, List<String>>();
		try (var paths = Files.list(topicDir)) {
			for (var path : paths.filter(TestResources::isViolationFile).sorted().toList()) {
				for (var name : new TreeSet<>(TestResources.caseNamesIn(Files.readAllLines(path))))
					filesByName.computeIfAbsent(name, k -> new ArrayList<>()).add(path.getFileName().toString());
			}
		}
		final var shared = new ArrayList<String>();
		filesByName.forEach((name, files) -> {
			if (files.size() > 1)
				shared.add(name + " in " + String.join(", ", files));
		});
		return shared;
	}

	static void writeSlices(@Nonnull Path topicDir, @Nonnull String fileName, @Nonnull String... caseNames) throws IOException {
		final var lines = new ArrayList<String>();
		for (var caseName : caseNames) {
			lines.add("// === case: " + caseName + " ===");
			lines.add("// === end ===");
		}
		Files.writeString(topicDir.resolve(fileName), String.join("\n", lines));
	}

	@Test
	public void allCaseSliceFiles_haveAlphabeticallyOrderedCases() throws IOException {
		final var violations = new ArrayList<String>();
		try (var paths = Files.walk(INPUTS_ROOT)) {
			for (var path : paths.filter(p -> isCaseSliceFile(p.getFileName().toString())).sorted().toList()) {
				final var names = TestResources.caseNamesIn(Files.readAllLines(path));
				for (var i = 1; i < names.size(); ++i) {
					if (names.get(i).compareTo(names.get(i - 1)) < 0)
						violations.add(path + ": case '" + names.get(i) + "' must come before '" + names.get(i - 1) + "'");
				}
			}
		}
		if (!violations.isEmpty())
			fail("Case slices must be alphabetically ordered:\n  " + String.join("\n  ", violations));
	}

	@Test
	public void allCaseSliceFiles_haveUniqueCaseNames() throws IOException {
		final var violations = new ArrayList<String>();
		try (var paths = Files.walk(INPUTS_ROOT)) {
			for (var path : paths.filter(p -> isCaseSliceFile(p.getFileName().toString())).sorted().toList()) {
				final var seen = new HashSet<String>();
				for (var name : TestResources.caseNamesIn(Files.readAllLines(path))) {
					if (!seen.add(name))
						violations.add(path + ": duplicate case '" + name + "' (only one body is ever loaded, so the other is never tested)");
				}
			}
		}
		if (!violations.isEmpty())
			fail("Case slice names must be unique within a file:\n  " + String.join("\n  ", violations));
	}

	@Test
	public void allTopics_haveCaseNamesUniqueAcrossInputFiles() throws IOException {
		final var violations = new ArrayList<String>();
		try (var paths = Files.walk(INPUTS_ROOT)) {
			for (var topicDir : paths.filter(Files::isDirectory).sorted().toList()) {
				for (var shared : namesInSeveralInputFiles(topicDir))
					violations.add(INPUTS_ROOT.relativize(topicDir) + ": " + shared);
			}
		}
		if (!violations.isEmpty())
			fail("Case slice names must be unique across a topic's cases.*.in.java files:\n  " + String.join("\n  ", violations));
	}

	@ParameterizedTest
	@ValueSource(strings = {
			"cases.keyed.part-loop.in.java",
			"cases.part-loop.clean.java",
			"cases.part-loop.fixed.java",
			"cases.part-loop.in.java",
			"cases.part-loop.out.java",
			"cases.part-loop.out.minSdk-34.java"
	})
	public void isCaseSliceFile_acceptsPartNames(@Nonnull String fileName) {
		assertTrue(isCaseSliceFile(fileName));
	}

	@Test
	public void namesInSeveralInputFiles_acceptsTheSyntheticSplitTopic() throws IOException {
		assertEquals(List.of(), namesInSeveralInputFiles(INPUTS_ROOT.resolve("markermatcher/parts")));
	}

	@Test
	public void namesInSeveralInputFiles_flagsANameTheBaseAndAKeyShare(@TempDir Path topicDir) throws IOException {
		writeSlices(topicDir, "cases.in.java", "a", "b");
		writeSlices(topicDir, "cases.keyed.in.java", "b");
		assertEquals(List.of("b in cases.in.java, cases.keyed.in.java"), namesInSeveralInputFiles(topicDir));
	}

	@Test
	public void namesInSeveralInputFiles_flagsANameTwoPartsShare(@TempDir Path topicDir) throws IOException {
		writeSlices(topicDir, "cases.part-alpha.in.java", "a", "shared");
		writeSlices(topicDir, "cases.part-beta.in.java", "b", "shared");
		assertEquals(List.of("shared in cases.part-alpha.in.java, cases.part-beta.in.java"), namesInSeveralInputFiles(topicDir));
	}

	@Test
	public void namesInSeveralInputFiles_ignoresTheOutputAndCleanFiles(@TempDir Path topicDir) throws IOException {
		writeSlices(topicDir, "cases.part-alpha.in.java", "a");
		writeSlices(topicDir, "cases.part-alpha.out.java", "a");
		writeSlices(topicDir, "cases.part-alpha.fixed.java", "a");
		writeSlices(topicDir, "cases.part-beta.clean.java", "a");
		assertEquals(List.of(), namesInSeveralInputFiles(topicDir));
	}
}