package com.etk2000.checkstyle.gradle.fix;

import static com.etk2000.checkstyle.ScalingAssertions.assertScalesLinearly;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.etk2000.checkstyle.Scaling;
import com.etk2000.checkstyle.work.WorkCounter;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import javax.annotation.Nonnull;

import org.junit.jupiter.api.Test;

/**
 * Inserting an import into a file whose imports share one line takes work linear in their number:
 * the line is split into one import per line in a single pass, not re-masked after every split.
 */
public class InsertMissingImportsScalingTest {
	private static final int LARGEST = 4096, SMALLEST = 256;

	@Nonnull
	private static List<String> packed(int size) {
		final var imports = new StringBuilder();
		for (var i = 0; i < size; ++i)
			imports.append("import a.A").append(i).append("; ");
		return List.of("package p;", "", imports.toString().stripTrailing(), "", "class C {}");
	}

	@Scaling
	@Test
	public void testPackedImportsSplitInLinearWork() throws Exception {
		assertScalesLinearly(
				SMALLEST,
				LARGEST,
				InsertMissingImportsScalingTest::packed,
				(size, input) -> {
					final var lines = new ArrayList<>(input);
					final var start = WorkCounter.count();
					final var added = CheckstyleFixAction.insertMissingImports(lines, Set.of("z.Z"));
					final var work = WorkCounter.count() - start;
					assertEquals(1, added);
					assertEquals(size + 6, lines.size());
					return work;
				}
		);
	}
}