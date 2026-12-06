package com.etk2000.checkstyle.gradle.fix;

import static com.etk2000.checkstyle.ScalingAssertions.assertScalesLinearly;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import javax.annotation.Nonnull;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.Timeout.ThreadMode;
import org.junit.jupiter.api.parallel.Isolated;

/**
 * Inserting an import into a file whose imports share one line takes time linear in their number:
 * the line is split into one import per line in a single pass, not re-masked after every split.
 */
@Isolated
public class InsertMissingImportsScalingTest {
	private static final int LARGEST = 4096, SMALLEST = 256;
	/** ScalingAssertions stops after a minute, but only between runs. */
	private static final long SCALING_TIMEOUT_SECONDS = 120;

	@Nonnull
	private static List<String> packed(int size) {
		final var imports = new StringBuilder();
		for (var i = 0; i < size; ++i)
			imports.append("import a.A").append(i).append("; ");
		return List.of("package p;", "", imports.toString().stripTrailing(), "", "class C {}");
	}

	@Test
	@Timeout(threadMode = ThreadMode.SEPARATE_THREAD, value = SCALING_TIMEOUT_SECONDS)
	public void testPackedImportsSplitInLinearTime() throws Exception {
		assertScalesLinearly(
				SMALLEST,
				LARGEST,
				InsertMissingImportsScalingTest::packed,
				(size, input) -> {
					final var lines = new ArrayList<>(input);
					final var start = System.nanoTime();
					final var added = CheckstyleFixAction.insertMissingImports(lines, Set.of("z.Z"));
					final var elapsed = System.nanoTime() - start;
					assertEquals(1, added);
					assertEquals(size + 6, lines.size());
					return elapsed;
				}
		);
	}
}