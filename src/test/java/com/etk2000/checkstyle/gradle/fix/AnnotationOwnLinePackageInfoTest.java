package com.etk2000.checkstyle.gradle.fix;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etk2000.checkstyle.AnnotationOwnLineCheck;
import com.etk2000.checkstyle.BaseCheckTest;
import com.puppycrawl.tools.checkstyle.api.SeverityLevel;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/**
 * A package annotation compiles only in a {@code package-info.java}, which no slice can be, so these
 * whole-file fixtures are driven directly: the annotation sharing the {@code package} line, and the
 * fixed file, which doubles as the clean one.
 */
public class AnnotationOwnLinePackageInfoTest {
	private static final int MAX_FIX_PASSES = 10;
	private static final String FIXED = "annotationownline/packageannotationfixed/package-info.java";
	private static final String TOPIC = "annotationownline";
	private static final String VIOLATION = "annotationownline/packageannotation/package-info.java";

	@CheckReturnValue
	@Nonnull
	private static String read(@Nonnull String fixture) throws Exception {
		final var url = AnnotationOwnLinePackageInfoTest.class.getResource("/com/etk2000/checkstyle/inputs/" + fixture);
		return Files.readString(Path.of(url.toURI()));
	}

	@Test
	public void testFixedFileIsClean() throws Exception {
		assertTrue(BaseCheckTest.runCheck(AnnotationOwnLineCheck.class, FIXED).isEmpty());
		StandardFixerCases.assertCleanFixerFixedPoint(
				new TreeWalkerCheck(AnnotationOwnLineCheck.class),
				Map.of(),
				TOPIC,
				"packageannotationfixed/package-info.java"
		);
	}

	@Test
	public void testPackageAnnotationMovesToItsOwnLine() throws Exception {
		final var fixers = Map.of(
				AnnotationOwnLineCheck.class.getName(),
				CheckstyleFixAction.FIXERS.get(AnnotationOwnLineCheck.class.getName())
		);
		final var lines = new ArrayList<>(List.of(read(VIOLATION).split("\n", -1)));
		for (var pass = 0; pass < MAX_FIX_PASSES; ++pass) {
			final var violations = BaseCheckTest.runCheckInline(AnnotationOwnLineCheck.class, String.join("\n", lines));
			final var result = CheckstyleFixAction.applyFixes(lines, violations, fixers);
			if (result.fixCount() == 0 && !result.needsAnotherPass())
				break;
		}
		assertEquals(read(FIXED), String.join("\n", lines));
	}

	@Test
	public void testPackageAnnotationOnThePackageLineIsReported() throws Exception {
		final var events = BaseCheckTest.runCheck(AnnotationOwnLineCheck.class, VIOLATION);
		assertEquals(1, events.size());
		assertEquals(1, events.getFirst().getLine());
		assertEquals(SeverityLevel.ERROR, events.getFirst().getSeverityLevel());
		assertEquals("Annotation '@Deprecated' must be on its own line.", events.getFirst().getMessage());
	}
}