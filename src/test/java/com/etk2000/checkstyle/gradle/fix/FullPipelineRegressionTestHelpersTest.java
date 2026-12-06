package com.etk2000.checkstyle.gradle.fix;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DynamicContainer;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Nonnull;

/**
 * Direct unit tests for the package-private helpers of
 * {@link FullPipelineRegressionTest}: {@code findEndMarker},
 * {@code findExactLine}, {@code isComparedOutFile}, {@code stripImportsDirectives},
 * and {@code topicContainers} on the synthetic split topic {@code markermatcher/parts}.
 */
public class FullPipelineRegressionTestHelpersTest {
	@Test
	public void findEndMarker_leadingWhitespaceMatches() {
		final var lines = List.of(
				"// === case: foo ===",
				"body",
				"\t  // === end ==="
		);
		assertEquals(2, FullPipelineRegressionTest.findEndMarker(lines, 1));
	}

	@Test
	public void findEndMarker_noTerminator_returnsMinusOne() {
		final var lines = List.of(
				"// === case: foo ===",
				"first body line",
				"second body line"
		);
		assertEquals(-1, FullPipelineRegressionTest.findEndMarker(lines, 1));
	}

	@Test
	public void findEndMarker_returnsIndexOfTerminator() {
		final var lines = List.of(
				"// === case: foo ===",
				"body",
				"// === end ===",
				"// extra trailing content"
		);
		assertEquals(2, FullPipelineRegressionTest.findEndMarker(lines, 1));
	}

	@Test
	public void findExactLine_leadingWhitespaceLineMatches() {
		final var lines = List.of(
				"line 0",
				"\t  // === case: foo ===",
				"line 2"
		);
		assertEquals(1, FullPipelineRegressionTest.findExactLine(lines, "// === case: foo ==="));
	}

	@Test
	public void findExactLine_returnsIndexOfExactMatch() {
		final var lines = List.of(
				"line 0",
				"// === case: foo ===",
				"line 2"
		);
		assertEquals(1, FullPipelineRegressionTest.findExactLine(lines, "// === case: foo ==="));
	}

	@Test
	public void findExactLine_substringOnly_returnsMinusOne() {
		final var lines = List.of(
				"line 0",
				"// reference: // === case: foo === inside a comment",
				"line 2"
		);
		assertEquals(-1, FullPipelineRegressionTest.findExactLine(lines, "// === case: foo ==="));
	}

	@CsvSource({
			"cases.keyed.out.java, false",
			"cases.keyed.part-loop.out.java, false",
			"cases.out.fieldsorting.events, false",
			"cases.out.java, true",
			"cases.out.minSdk-18.java, true",
			"cases.part-.out.java, false",
			"cases.part-loop.fixed.java, false",
			"cases.part-loop.in.java, false",
			"cases.part-loop.out.java, true",
			"cases.part-loop.out.minSdk-34.java, true"
	})
	@ParameterizedTest
	public void isComparedOutFile_coversTheBaseAndEveryPart(@Nonnull String fileName, boolean expected) {
		assertEquals(expected, FullPipelineRegressionTest.isComparedOutFile(fileName));
	}

	@Test
	public void stripImportsDirectives_dropsMatchingLines() {
		final var content = String.join(
				"\n",
				"line 0",
				"",
				"// imports: a.b.C",
				"line 3"
		);
		final var expected = String.join("\n", "line 0", "", "line 3");
		assertEquals(expected, FullPipelineRegressionTest.stripImportsDirectives(content));
	}

	@Test
	public void stripImportsDirectives_emptyContentReturnsEmpty() {
		assertEquals("", FullPipelineRegressionTest.stripImportsDirectives(""));
	}

	@Test
	public void stripImportsDirectives_leadingWhitespaceMatches() {
		final var content = String.join(
				"\n",
				"line 0",
				"\t  // imports: a.b.C",
				"line 2"
		);
		final var expected = String.join("\n", "line 0", "line 2");
		assertEquals(expected, FullPipelineRegressionTest.stripImportsDirectives(content));
	}

	@Test
	public void stripImportsDirectives_noDirectivesReturnsIdentical() {
		final var content = String.join(
				"\n",
				"line 0",
				"line 1",
				"",
				"line 3"
		);
		assertEquals(content, FullPipelineRegressionTest.stripImportsDirectives(content));
	}

	@Test
	public void stripImportsDirectives_preservesAdjacentBlankLines() {
		final var content = String.join(
				"\n",
				"line 0",
				"",
				"// imports: a.b.C",
				"",
				"line 4"
		);
		final var expected = String.join("\n", "line 0", "", "", "line 4");
		assertEquals(expected, FullPipelineRegressionTest.stripImportsDirectives(content));
	}

	@Test
	public void stripImportsDirectives_substringOnlyKept() {
		final var content = String.join(
				"\n",
				"trailing text containing // imports: foo not at column 0",
				"// reference to // imports: bar inside another comment",
				"line 2"
		);
		assertEquals(content, FullPipelineRegressionTest.stripImportsDirectives(content));
	}

	/**
	 * Every part's {@code .out} adds the static import its own {@code .fixed} leaves out (the pipeline keeps the
	 * default {@code minOccurrences}), so a slice passes only when its part's {@code .fixed} overrides the expected.
	 */
	@Test
	public void topicContainers_runEachPartAgainstItsOwnFixedOverride(@TempDir Path tempDir) throws Throwable {
		final var regression = new FullPipelineRegressionTest();
		regression.tempDir = tempDir;
		final var slicesByContainer = new LinkedHashMap<String, List<String>>();
		for (var node : regression.topicContainers("markermatcher/parts")) {
			final var tests = ((DynamicContainer) node).getChildren().map(DynamicTest.class::cast).toList();
			for (var test : tests)
				test.getExecutable().execute();
			slicesByContainer.put(node.getDisplayName(), tests.stream().map(DynamicTest::getDisplayName).toList());
		}
		assertEquals(
				Map.of(
						"markermatcher/parts.keyed.part-gamma", List.of("gamma_objects_is_null"),
						"markermatcher/parts.part-alpha", List.of("alpha_objects_require_non_null"),
						"markermatcher/parts.part-beta", List.of("beta_predicate_not")
				),
				slicesByContainer
		);
	}
}