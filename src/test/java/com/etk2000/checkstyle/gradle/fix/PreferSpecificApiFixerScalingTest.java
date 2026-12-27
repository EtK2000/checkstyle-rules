package com.etk2000.checkstyle.gradle.fix;

import static com.etk2000.checkstyle.ScalingAssertions.assertScalesLinearly;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.etk2000.checkstyle.BaseCheckTest;
import com.etk2000.checkstyle.PreferSpecificApiCheck;
import com.etk2000.checkstyle.Scaling;
import com.etk2000.checkstyle.work.WorkCounter;
import com.puppycrawl.tools.checkstyle.api.AuditEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * The fixer answers every assertion event of a file in work linear in the events: each answer
 * reads the file's declared names once per file, never once per event. A bare call also asks
 * whether its import can be added; one qualified through {@code Assertions} only locates.
 */
public class PreferSpecificApiFixerScalingTest {
	private static final int LARGEST = 1024, SMALLEST = 128;
	private static final String ASSERT_TRUE_IMPORT = "static org.junit.jupiter.api.Assertions.assertTrue";
	private static final String HEADER =
			"import static org.junit.jupiter.api.Assertions.assertEquals;\n\nimport org.junit.jupiter.api.Assertions;\n\nclass P {";

	/** The file {@code body} makes, its lines with the check's events on them, worked out uncounted. */
	@CheckReturnValue
	@Nonnull
	private static Entry<List<String>, List<AuditEvent>> eventsOf(@Nonnull List<String> body) throws Exception {
		final var lines = new ArrayList<>(List.of(HEADER.split("\n", -1)));
		lines.addAll(body);
		lines.add("}");
		return Map.entry(lines, BaseCheckTest.runCheckInline(PreferSpecificApiCheck.class, String.join("\n", lines)));
	}

	private final CheckstyleFixer fixer = new PreferSpecificApiFixer();

	@ParameterizedTest
	@Scaling
	@ValueSource(strings = {"", "Assertions."})
	public void testFixerPathScalesLinearlyAcrossCallsInOneMethod(@Nonnull String receiver) throws Exception {
		assertScalesLinearly(
				SMALLEST,
				LARGEST,
				size -> {
					final var body = new ArrayList<String>();
					body.add("void m(boolean flag) {");
					for (var i = 0; i < size; ++i)
						body.add(receiver + "assertEquals(true, flag);");
					body.add("}");
					return eventsOf(body);
				},
				(size, input) -> workOfEveryEvent(size, input, receiver)
		);
	}

	@ParameterizedTest
	@Scaling
	@ValueSource(strings = {"", "Assertions."})
	public void testFixerPathScalesLinearlyAcrossMethods(@Nonnull String receiver) throws Exception {
		assertScalesLinearly(
				SMALLEST,
				LARGEST,
				size -> {
					final var body = new ArrayList<String>();
					for (var i = 0; i < size; ++i) {
						body.add("void m" + i + "(boolean flag) {");
						body.add(receiver + "assertEquals(true, flag);");
						body.add("}");
					}
					return eventsOf(body);
				},
				(size, input) -> workOfEveryEvent(size, input, receiver)
		);
	}

	/**
	 * Answers every event of {@code input}, counting the answers alone. The parse is made anew
	 * beforehand, which drops the memos of any earlier run with the tree they belong to. The buffer
	 * version is set as {@code applyFixes} sets it, without which every answer compares the whole buffer
	 * to the parsed one.
	 */
	private long workOfEveryEvent(
			int size, @Nonnull Entry<List<String>, List<AuditEvent>> input, @Nonnull String receiver
	) {
		final var lines = input.getKey();
		final var events = input.getValue();
		assertEquals(size, events.size());
		FixerAst.clearCache();
		assertNotNull(FixerAst.parseOrNull(lines));
		FixContext.setBufferVersion(0);
		try {
			final var start = WorkCounter.count();
			for (var event : events) {
				final var lineIndex = event.getLine() - 1;
				final var expected = receiver.isEmpty()
						? new FixResult(lineIndex, lineIndex, List.of("assertTrue(flag);"), Set.of(ASSERT_TRUE_IMPORT))
						: new FixResult(lineIndex, lineIndex, List.of(receiver + "assertTrue(flag);"));
				assertEquals(
						expected,
						fixer.fix(lines, lineIndex, CheckstyleFixAction.eventCharIndex(lines.get(lineIndex), event))
				);
			}
			return WorkCounter.count() - start;
		}
		finally {
			FixContext.clearBufferVersion();
		}
	}
}