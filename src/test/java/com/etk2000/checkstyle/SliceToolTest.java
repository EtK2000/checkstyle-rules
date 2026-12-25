package com.etk2000.checkstyle;

import static com.etk2000.checkstyle.CaseSliceOrderingTest.writeSlices;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/** {@code tools/slice list <topic>} reads a topic's slices as the union of its base input and its parts. */
public class SliceToolTest {
	private static final long TIMEOUT_SECONDS = 30;

	@CheckReturnValue
	@Nonnull
	private static String listing(@Nonnull Path file, @Nonnull String... caseNames) {
		final var out = new StringBuilder("\n").append(file).append('\n');
		for (var i = 0; i < caseNames.length; ++i)
			out.append("  ").append(2 * i + 1).append("  ").append(caseNames[i]).append('\n');
		return out.toString();
	}

	@Nonnull
	@TempDir
	Path topicDir;

	@CheckReturnValue
	@Nonnull
	private String list() throws Exception {
		final var process = new ProcessBuilder(
				"bash", "tools/slice", "list", topicDir.toString()
		).redirectErrorStream(true).start();
		if (!process.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
			process.destroyForcibly();
			fail("tools/slice list did not finish in " + TIMEOUT_SECONDS + "s");
		}
		final var output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
		assertEquals(0, process.exitValue(), output);
		return output;
	}

	@Test
	public void listOfABaseOnlyTopicReadsTheBase() throws Exception {
		writeSlices(topicDir, "cases.in.java", "a", "b");
		writeSlices(topicDir, "cases.out.java", "a", "b");
		assertEquals(listing(topicDir.resolve("cases.in.java"), "a", "b"), list());
	}

	@Test
	public void listOfASplitTopicReadsEveryPart() throws Exception {
		writeSlices(topicDir, "cases.part-alpha.in.java", "a");
		writeSlices(topicDir, "cases.part-beta.in.java", "b", "c");
		assertEquals(
				listing(topicDir.resolve("cases.part-alpha.in.java"), "a")
						+ listing(topicDir.resolve("cases.part-beta.in.java"), "b", "c"),
				list()
		);
	}

	@Test
	public void listReadsTheBaseThenItsPartsAndNoOtherFile() throws Exception {
		writeSlices(topicDir, "cases.in.java", "a");
		writeSlices(topicDir, "cases.keyed.part-gamma.in.java", "d");
		writeSlices(topicDir, "cases.part-Upper.in.java", "u");
		writeSlices(topicDir, "cases.part-beta.in.java", "b");
		writeSlices(topicDir, "cases.part-beta.out.java", "b");
		assertEquals(
				listing(topicDir.resolve("cases.in.java"), "a")
						+ listing(topicDir.resolve("cases.part-beta.in.java"), "b"),
				list()
		);
	}
}