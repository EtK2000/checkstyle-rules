package com.etk2000.checkstyle.gradle.fix;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etk2000.checkstyle.BaseCheckTest;
import com.etk2000.checkstyle.gradle.FixableCheckNames;
import com.puppycrawl.tools.checkstyle.api.AuditEvent;
import com.puppycrawl.tools.checkstyle.api.SeverityLevel;
import com.puppycrawl.tools.checkstyle.checks.UpperEllCheck;

import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.List;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

public class RegexRuleTest {
	private static final RegexRule TRAILING_WHITESPACE = new RegexRule("NoTrailingWhitespace", "trailingwhitespace");

	@CheckReturnValue
	@Nonnull
	private static List<String> summaries(@Nonnull List<AuditEvent> events) {
		return events.stream().map(event ->
				event.getLine() + ":" + event.getColumn() + " " + event.getSeverityLevel() + " " + event.getMessage()
		).toList();
	}

	@Test
	public void testEveryModuleIdFixerHasItsRule() throws Exception {
		for (var id : CheckstyleFixAction.MODULE_ID_FIXERS.keySet())
			assertEquals(1, new RegexRule(id, "topic").checkerConfig().getChildren().length, id);
	}

	@Test
	public void testPropertiesAreRejected() {
		final var ex = assertThrows(
				IllegalArgumentException.class, () -> TRAILING_WHITESPACE.runInline("first", "minSdk", "1")
		);
		assertTrue(ex.getMessage().contains("NoTrailingWhitespace"), ex.getMessage());
	}

	@Test
	public void testRuleReportsWhatThePipelineReports() throws Exception {
		final var events = TRAILING_WHITESPACE.runInline("\tsecond ");
		assertEquals(
				List.of("1:0 " + SeverityLevel.ERROR + " " + FixableCheckNames.TRAILING_WHITESPACE_MESSAGE),
				summaries(events)
		);
	}

	@Test
	public void testRuleStaysQuietOnCleanInput() throws Exception {
		assertEquals(List.of(), TRAILING_WHITESPACE.runInline("\tsecond"));
	}

	@Test
	public void testTreeWalkerCheckRunsAsBaseCheckTestDoes() throws Exception {
		final var fixture = "upperell/cases.in.java";
		final var url = RegexRuleTest.class.getResource("/com/etk2000/checkstyle/inputs/" + fixture);
		assertNotNull(url);
		final var events = new TreeWalkerCheck(UpperEllCheck.class).run(new File(url.toURI()));
		assertFalse(events.isEmpty());
		assertEquals(summaries(BaseCheckTest.runCheck(UpperEllCheck.class, fixture)), summaries(events));
	}

	@Test
	public void testUnknownIdIsRejected() {
		final var ex = assertThrows(
				IllegalStateException.class, () -> new RegexRule("NoSuchRule", "topic").runInline("first")
		);
		assertTrue(ex.getMessage().contains("'NoSuchRule'"), ex.getMessage());
	}
}