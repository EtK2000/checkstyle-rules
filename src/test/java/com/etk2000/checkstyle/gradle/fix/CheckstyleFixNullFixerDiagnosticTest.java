package com.etk2000.checkstyle.gradle.fix;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etk2000.checkstyle.gradle.fix.CheckstyleFixAction.ApplyFixesResult;
import com.puppycrawl.tools.checkstyle.api.AuditEvent;
import com.puppycrawl.tools.checkstyle.api.SeverityLevel;
import com.puppycrawl.tools.checkstyle.api.Violation;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Isolated;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * The diagnostic a fixer that breaks its contract by returning null leaves on standard error. It
 * replaces {@code System.err}, which every other test shares, so it runs alone.
 */
@Isolated
public class CheckstyleFixNullFixerDiagnosticTest {
	@Test
	public void nullFixerReturnNamesTheSiteAndTheBrokenContract() {
		final var violation = new Violation(2, 1, "", "", null, SeverityLevel.ERROR, null, Object.class, "test");
		final var events = new ArrayList<>(List.of(new AuditEvent(new Object(), "Test.java", violation)));
		final CheckstyleFixer nullFixer = (l, i, c) -> null;
		final var origErr = System.err;
		final var captured = new ByteArrayOutputStream();
		System.setErr(new PrintStream(captured, true, StandardCharsets.UTF_8));
		final ApplyFixesResult result;
		try {
			result = CheckstyleFixAction.applyFixes(
					new ArrayList<>(List.of("a", "b")), events, Map.of("java.lang.Object", nullFixer), Map.of()
			);
		}
		finally {
			System.setErr(origErr);
		}
		assertEquals(Map.of("Object", List.of(SkipMessages.FIX_ERROR)), result.skippedReasons());
		final var diagnostic = captured.toString(StandardCharsets.UTF_8);
		assertTrue(diagnostic.startsWith("Object fixer failed at Test.java:2" + System.lineSeparator()), diagnostic);
		assertTrue(diagnostic.contains("java.lang.NullPointerException: fix returned null"), diagnostic);
	}
}