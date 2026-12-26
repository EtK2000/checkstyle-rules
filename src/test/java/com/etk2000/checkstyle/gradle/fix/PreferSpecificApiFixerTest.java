package com.etk2000.checkstyle.gradle.fix;

import static java.util.Objects.requireNonNull;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.etk2000.checkstyle.BaseCheckTest;
import com.etk2000.checkstyle.PreferSpecificApiCheck;
import com.etk2000.checkstyle.TestResources;
import com.puppycrawl.tools.checkstyle.api.AuditEvent;
import com.puppycrawl.tools.checkstyle.api.SeverityLevel;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

public class PreferSpecificApiFixerTest {
	private static final String TOPIC = "preferspecificapi";

	@CheckReturnValue
	@Nonnull
	private static List<String> described(@Nonnull List<AuditEvent> events) {
		return events.stream()
				.map(event -> event.getLine() + ":" + event.getSeverityLevel() + ":" + event.getMessage())
				.toList();
	}

	@Nonnull
	private static Stream<Arguments> runtimeUnsafeCollectionRewrites() {
		return Stream.of(
				Arguments.of(
						"import java.util.Arrays;\nimport java.util.List;\n\nclass P {\n\tList<String> m() {\n\t\treturn Arrays.asList(\"a\", \"b\");\n\t}\n}",
						"asList"
				),
				Arguments.of(
						"import java.util.List;\nimport java.util.stream.Collectors;\n\nclass P {\n\tList<String> m(List<String> names) {\n\t\treturn names.stream().collect(Collectors.toUnmodifiableList());\n\t}\n}",
						"collect"
				),
				Arguments.of(
						"import java.util.Collections;\n\nclass P {\n\tvoid m() {\n\t\tSystem.out.println(Collections.emptyMap().get(null));\n\t}\n}",
						"emptyMap"
				),
				Arguments.of(
						"import java.util.Collections;\nimport java.util.List;\n\nclass P {\n\tList<String> m(List<String> names) {\n\t\treturn Collections.unmodifiableList(names);\n\t}\n}",
						"unmodifiableList"
				),
				Arguments.of(
						"import java.util.Arrays;\nimport java.util.Collections;\nimport java.util.List;\n\nclass P {\n\tList<String> m() {\n\t\treturn Collections.unmodifiableList(Arrays.asList(\"a\", \"b\"));\n\t}\n}",
						"unmodifiableList"
				)
		);
	}

	private final CheckstyleFixer fixer = new PreferSpecificApiFixer();

	/**
	 * The rewrite drops the literal with what separates it from the argument beside it, and only on
	 * the call's own line, so an assertion whose other argument sits on the next line is refused. No
	 * slice can carry it: MultilineCallFormatting rejects an argument on the opening paren line.
	 */
	@ParameterizedTest
	@ValueSource(strings = {"null,\n\t\t\t\tvalue", "value,\n\t\t\t\tnull"})
	public void testAssertionWithAnArgumentOnTheNextLineSkips(@Nonnull String arguments) throws Exception {
		final var source =
				"import static org.junit.Assert.assertEquals;\n\nclass P {\n\tvoid m(Object value) {\n\t\tassertEquals("
						+ arguments + ");\n\t}\n}";
		final var lines = List.of(source.split("\n"));
		final var events = BaseCheckTest.runCheckInline(PreferSpecificApiCheck.class, source);
		assertEquals(
				List.of("5:error:Use 'assertNull' instead of 'assertEquals' with a 'null' literal."), described(events)
		);
		final var lineIndex = events.getFirst().getLine() - 1;
		final var column = CheckstyleFixAction.eventCharIndex(lines.get(lineIndex), events.getFirst());
		assertEquals(new SkipResult(SkipMessages.PREFER_API_SKIP), fixer.fix(lines, lineIndex, column));
	}

	/**
	 * The fixer refuses a rewrite the check only warns about, as the pipeline never hands it one:
	 * the {@code List.of} it would write copies what the replaced call views. The error beside it
	 * in each slice, two array elements or ten literal ones, is rewritten.
	 */
	@ParameterizedTest
	@ValueSource(
			strings = {
					"as_list_fresh_string_arrays",
					"runtime_as_list_ten_and_eleven_elements",
					"unmodifiable_as_list_fresh_string_arrays"
			}
	)
	public void testCopyingCollectionRewriteWarningSkips(@Nonnull String caseName) throws Exception {
		final var source = FullPipelineRunner.stripViolationComments(
				String.join("\n", TestResources.loadCaseSlice(TOPIC, caseName).inputLines())
		);
		final var lines = List.of(source.split("\n"));
		final var outcomes = new ArrayList<>();
		for (var event : BaseCheckTest.runCheckInline(PreferSpecificApiCheck.class, source, "minSdk", "35")) {
			final var lineIndex = event.getLine() - 1;
			final var attempt = fixer.fix(lines, lineIndex, CheckstyleFixAction.eventCharIndex(lines.get(lineIndex), event));
			outcomes.add(List.of(event.getSeverityLevel(), attempt instanceof FixResult ? FixResult.class : attempt));
		}
		assertEquals(
				List.of(
						List.of(SeverityLevel.WARNING, new SkipResult(SkipMessages.PREFER_API_SKIP_COPY)),
						List.of(SeverityLevel.ERROR, FixResult.class)
				),
				outcomes
		);
	}

	@Test
	public void testRuntimeGateReadsTheBufferNotTheCheckedText() throws Exception {
		final var checked =
				"import java.util.Arrays;\n\nclass P {\n\tvoid m() {\n\t\tfinal var names = Arrays.asList(\"a\", \"b\");\n\t\tSystem.out.println(names.size());\n\t}\n}";
		final var events = BaseCheckTest.runCheckInline(PreferSpecificApiCheck.class, checked, "minSdk", "35");
		assertEquals(List.of("5:error:Use 'List.of(...)' instead of 'Arrays.asList(...)'."), described(events));
		final var buffer =
				List.of(checked.replace("System.out.println(names.size());", "names.set(0, \"c\");").split("\n"));
		final var lineIndex = events.getFirst().getLine() - 1;
		final var column = CheckstyleFixAction.eventCharIndex(buffer.get(lineIndex), events.getFirst());
		assertEquals(new SkipResult(SkipMessages.FIX_NO_TARGET), fixer.fix(buffer, lineIndex, column));
	}

	@MethodSource("runtimeUnsafeCollectionRewrites")
	@ParameterizedTest
	public void testRuntimeUnsafeCollectionRewriteHasNoTarget(
			@Nonnull String source, @Nonnull String called
	) throws Exception {
		final var lines = List.of(source.split("\n"));
		assertEquals(List.of(), BaseCheckTest.runCheckInline(PreferSpecificApiCheck.class, source, "minSdk", "35"));
		var lineIndex = 0;
		while (!lines.get(lineIndex).contains(called + "("))
			++lineIndex;
		final var column = lines.get(lineIndex).indexOf(called + "(") + called.length();
		assertEquals(new SkipResult(SkipMessages.FIX_NO_TARGET), fixer.fix(lines, lineIndex, column));
	}

	/**
	 * The sibling {@code Collections.java} takes the wrapper's name, so the wrapper is no JDK one and
	 * the {@code Arrays.asList} it is handed may be mutated by it. Without the file's path the sibling
	 * is not seen, and the wrapper reads as the JDK's and collapses.
	 */
	@Test
	public void testSiblingCollectionsWrapperLeavesItsCallsUnrewritten() throws Exception {
		final var resource = "preferspecificapi/siblingshadow/InputSiblingCollectionsWrapsJdkArrays.java";
		final var file = Path.of(
				requireNonNull(
						PreferSpecificApiFixerTest.class.getResource("/com/etk2000/checkstyle/inputs/" + resource)
				).toURI()
		);
		final var lines = Files.readAllLines(file, StandardCharsets.UTF_8);
		assertEquals(List.of(), BaseCheckTest.runCheck(PreferSpecificApiCheck.class, resource, "minSdk", "35"));
		final var lineIndex =
				lines.indexOf("\t\treturn Collections.unmodifiableList(Arrays.asList(\"a\", \"b\")).size();");
		final var wrapper = lines.get(lineIndex).indexOf("unmodifiableList(") + "unmodifiableList".length();
		final var asList = lines.get(lineIndex).indexOf("asList(") + "asList".length();
		assertEquals(
				new FixResult(
						lineIndex,
						lineIndex,
						List.of("\t\treturn List.of(\"a\", \"b\").size();"),
						Set.of("java.util.List")
				),
				fixer.fix(lines, lineIndex, wrapper)
		);
		FixContext.setFilePath(file.toString());
		try {
			assertEquals(new SkipResult(SkipMessages.FIX_NO_TARGET), fixer.fix(lines, lineIndex, wrapper));
			assertEquals(new SkipResult(SkipMessages.FIX_NO_TARGET), fixer.fix(lines, lineIndex, asList));
		}
		finally {
			FixContext.clearFilePath();
		}
	}

	/** Without the file's path the sibling {@code TimeUnit.java} is not seen, and its constants read as the JDK enum's. */
	@Test
	public void testSiblingConstantsHaveNoTarget() throws Exception {
		final var file = Path.of(requireNonNull(
				PreferSpecificApiFixerTest.class.getResource(
						"/com/etk2000/checkstyle/inputs/" + TOPIC
								+ "/siblingconstants/InputSiblingConstantsNotProven.java"
				)
		).toURI());
		final var lines = Files.readAllLines(file, StandardCharsets.UTF_8);
		final var lineIndex = lines.indexOf("\t\treturn Arrays.asList(TimeUnit.SECONDS, TimeUnit.MINUTES).size();");
		final var column = lines.get(lineIndex).indexOf("asList(") + "asList".length();
		assertEquals(
				new FixResult(
						lineIndex,
						lineIndex,
						List.of("\t\treturn List.of(TimeUnit.SECONDS, TimeUnit.MINUTES).size();"),
						Set.of("java.util.List")
				),
				fixer.fix(lines, lineIndex, column)
		);
		FixContext.setFilePath(file.toString());
		try {
			assertEquals(new SkipResult(SkipMessages.FIX_NO_TARGET), fixer.fix(lines, lineIndex, column));
		}
		finally {
			FixContext.clearFilePath();
		}
	}

	@Test
	public void testSiblingHomonymMapYieldsToTheSingleTypeImport() throws Exception {
		final var file = Path.of(requireNonNull(
				PreferSpecificApiFixerTest.class.getResource(
						"/com/etk2000/checkstyle/inputs/" + TOPIC
								+ "/siblinghomonym/InputExplicitImportBeatsSiblingHomonym.java"
				)
		).toURI());
		final var lines = Files.readAllLines(file, StandardCharsets.UTF_8);
		final var lineIndex = lines.indexOf("\t\treturn Collections.emptyMap().equals(other);");
		final var column = lines.get(lineIndex).indexOf("emptyMap()") + "emptyMap".length();
		FixContext.setFilePath(file.toString());
		try {
			assertEquals(
					new FixResult(
							lineIndex, lineIndex, List.of("\t\treturn Map.of().equals(other);"), Set.of("java.util.Map")
					),
					fixer.fix(lines, lineIndex, column)
			);
		}
		finally {
			FixContext.clearFilePath();
		}
	}
}