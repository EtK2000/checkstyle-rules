package com.etk2000.checkstyle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.DynamicTest.dynamicTest;

import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/**
 * Runs {@link DocLint} over every linted doc, and pins each rule with the pairs it accepts and
 * reports. The rules and their scope are described in the {@code writing-docs} skill.
 */
public class DocLintTest {
	private static final char EN_DASH = 0x2013;
	private static final Path COVERAGE_DOC = Path.of("docs", "coverage", "sample.md");
	private static final Path DOCS = Path.of("docs");
	private static final Path INDEX = Path.of("docs", "auto-fix-coverage.md");
	private static final Path README = Path.of("README.md");
	private static final Path ROOT_DOC = Path.of("docs", "sample.md");
	private static final Path TEST_DOC = Path.of("docs", "testing", "sample.md");
	private static final Path TEST_ROOT = Path.of("src", "test");
	private static final Pattern FIXTURE_DECLARATION =
			Pattern.compile("\\b(?:class|interface|enum|record)\\s+((?:Classpath|Input)[A-Z]\\w*)");
	private static final Pattern FIXTURE_NAMES = fixtureNamePattern();
	private static final Pattern TOKEN_NAMES = tokenNamePattern();
	private static final Set<Path> SAMPLE_TRACKED = Set.of(
			Path.of("docs", "auto-fix-coverage.md"),
			Path.of("docs", "coverage", "redundantcast.md"),
			Path.of("docs", "testing.md")
	);
	private static final Set<Path> TRACKED = trackedFiles();

	@CheckReturnValue
	@Nonnull
	private static Pattern alternation(@Nonnull Set<String> names, @Nonnull String before, @Nonnull String after) {
		final var sorted = names.stream()
				.sorted(Comparator.comparingInt(String::length).reversed().thenComparing(Comparator.naturalOrder()))
				.collect(Collectors.joining("|"));
		return Pattern.compile(before + "(?:" + sorted + ")" + after);
	}

	private static void assertDocFollowsTheRules(@Nonnull Path doc) throws IOException {
		final var text = Files.readString(doc, StandardCharsets.UTF_8);
		assertEquals(List.of(), DocLint.lint(doc, text, TRACKED, TOKEN_NAMES, FIXTURE_NAMES));
	}

	@CheckReturnValue
	@Nonnull
	private static Stream<Arguments> astTokenProvider() {
		return Stream.of(
				Arguments.of("`Class.IDENT`", List.of()),
				Arguments.of("TokenTypes.IDENT", List.of()),
				Arguments.of("IDENTITY", List.of()),
				Arguments.of("ident", List.of()),
				Arguments.of(
						"`SUPER_CTOR_CALL`", List.of(new DocProblem(1, "ast-token", "AST token name: SUPER_CTOR_CALL"))
				),
				Arguments.of(
						"read off `MODIFIERS` and MODIFIERS",
						List.of(
								new DocProblem(1, "ast-token", "AST token name: MODIFIERS"),
								new DocProblem(1, "ast-token", "AST token name: MODIFIERS")
						)
				)
		);
	}

	@CheckReturnValue
	@Nonnull
	private static Stream<Arguments> coverageIndexProvider() {
		final var heading = DocLint.COVERAGE_HEADING + " (`docs/coverage/`)";
		return Stream.of(
				Arguments.of(List.of(heading, "", "Prose about the list.", "", "a, b"), Set.of("a", "b"), List.of()),
				Arguments.of(List.of(heading, "a, b,", "c"), Set.of("a", "b", "c"), List.of()),
				Arguments.of(List.of(heading, "a", "## Other", "b"), Set.of("a"), List.of()),
				Arguments.of(
						List.of(heading, "a"),
						Set.of("a", "b"),
						List.of(new DocProblem(1, "coverage-index", "docs/coverage/b.md is not listed"))
				),
				Arguments.of(
						List.of(heading, "a, c"),
						Set.of("a"),
						List.of(new DocProblem(2, "coverage-index", "no docs/coverage/c.md for listed topic: c"))
				),
				Arguments.of(
						List.of(heading, "a, a"),
						Set.of("a"),
						List.of(new DocProblem(2, "coverage-index", "listed twice: a"))
				),
				Arguments.of(
						List.of("# Docs index"),
						Set.of("a"),
						List.of(new DocProblem(1, "coverage-index", "no '" + DocLint.COVERAGE_HEADING + "' section"))
				)
		);
	}

	/** Every linted doc: README.md, and the markdown in docs/, docs/coverage/ and docs/testing/ apart from TODO-*.md. */
	@CheckReturnValue
	@Nonnull
	private static List<Path> docs() throws IOException {
		final var docs = new ArrayList<Path>();
		docs.add(Path.of("README.md"));
		for (var dir : List.of(DOCS, DOCS.resolve("coverage"), DOCS.resolve("testing"))) {
			try (var files = Files.list(dir)) {
				files.filter(file -> file.getFileName().toString().endsWith(".md"))
						.filter(file -> !file.getFileName().toString().startsWith("TODO-"))
						.sorted()
						.forEach(docs::add);
			}
		}
		return docs;
	}

	@CheckReturnValue
	@Nonnull
	private static Stream<Arguments> emdashProvider() {
		return Stream.of(
				Arguments.of("a - b", List.of()),
				Arguments.of("a " + EN_DASH + " b", List.of()),
				Arguments.of("a, b", List.of()),
				Arguments.of(
						"a " + DocLint.EMDASH + " b " + DocLint.EMDASH + " c",
						List.of(
								new DocProblem(1, "emdash", "emdash at column 3"),
								new DocProblem(1, "emdash", "emdash at column 7")
						)
				),
				Arguments.of("a\n" + DocLint.EMDASH, List.of(new DocProblem(2, "emdash", "emdash at column 1")))
		);
	}

	@CheckReturnValue
	@Nonnull
	private static Stream<Arguments> endOfFileProvider() {
		return Stream.of(
				Arguments.of("a", List.of()),
				Arguments.of("a\nb", List.of()),
				Arguments.of("a\n", List.of(new DocProblem(1, "trailing-newline", "file ends with a newline"))),
				Arguments.of("a\nb\n", List.of(new DocProblem(2, "trailing-newline", "file ends with a newline"))),
				Arguments.of("a\r\nb", List.of(new DocProblem(1, "line-ending", "CR line ending; use LF"))),
				Arguments.of("", List.of(new DocProblem(1, "empty-file", "file is empty")))
		);
	}

	/** Each {@code Classpath*} or {@code Input*} type the test tree declares, by declaration or by file name. */
	@CheckReturnValue
	@Nonnull
	private static Pattern fixtureNamePattern() {
		final var names = new HashSet<String>();
		try (var files = Files.walk(TEST_ROOT)) {
			for (var file : files.filter(path -> path.toString().endsWith(".java")).toList()) {
				final var fileName = file.getFileName().toString().replace(".java", "");
				if (fileName.startsWith("Classpath") || fileName.startsWith("Input"))
					names.add(fileName);
				final var declaration =
						FIXTURE_DECLARATION.matcher(Files.readString(file, StandardCharsets.ISO_8859_1));
				while (declaration.find())
					names.add(declaration.group(1));
			}
		}
		catch (IOException e) {
			throw new UncheckedIOException(e);
		}
		return alternation(names, "\\b", "\\b");
	}

	@CheckReturnValue
	@Nonnull
	private static Stream<Arguments> fixtureNameProvider() {
		return Stream.of(
				Arguments.of("InputStream", List.of()),
				Arguments.of("the Classpath", List.of()),
				Arguments.of("`com.example.Statics`", List.of()),
				Arguments.of(
						"`import static ...ClasspathStaticImportBindings.Objects;`",
						List.of(new DocProblem(
								1, "fixture-name", "test-fixture type name: ClasspathStaticImportBindings"
						))
				),
				Arguments.of(
						"`InputPreferLambdaViolation.this`",
						List.of(new DocProblem(1, "fixture-name", "test-fixture type name: InputPreferLambdaViolation"))
				)
		);
	}

	@CheckReturnValue
	@Nonnull
	private static Stream<Arguments> footerProvider() {
		return Stream.of(
				Arguments.of(List.of("# T", "", DocLint.FOOTER), List.of()),
				Arguments.of(
						List.of("# T"), List.of(new DocProblem(1, "footer", "last line must be: " + DocLint.FOOTER))
				),
				Arguments.of(
						List.of(DocLint.FOOTER, "more"),
						List.of(new DocProblem(2, "footer", "last line must be: " + DocLint.FOOTER))
				),
				Arguments.of(
						List.of("Part of [auto-fix coverage](auto-fix-coverage.md)."),
						List.of(new DocProblem(1, "footer", "last line must be: " + DocLint.FOOTER))
				)
		);
	}

	@CheckReturnValue
	@Nonnull
	private static Stream<Arguments> lineLengthProvider() {
		final var supplementary = Character.toString(0x1D400);
		return Stream.of(
				Arguments.of("a".repeat(110), List.of()),
				Arguments.of("a".repeat(111), List.of(longLine(1, 111))),
				Arguments.of("a".repeat(100) + supplementary.repeat(10), List.of()),
				Arguments.of("a".repeat(101) + supplementary.repeat(10), List.of(longLine(1, 111))),
				Arguments.of(supplementary.repeat(56), List.of()),
				Arguments.of("\t" + "a".repeat(109), List.of()),
				Arguments.of("a".repeat(110) + " ", List.of(longLine(1, 111))),
				Arguments.of("# " + "a".repeat(109), List.of(longLine(1, 111))),
				Arguments.of("- " + "a".repeat(109), List.of(longLine(1, 111))),
				Arguments.of("|" + "a".repeat(200), List.of()),
				Arguments.of(" |" + "a".repeat(109), List.of(longLine(1, 111))),
				Arguments.of("```\n" + "a".repeat(200) + "\n```", List.of()),
				Arguments.of("~~~\n" + "a".repeat(200) + "\n~~~", List.of()),
				Arguments.of("```\n```\n" + "a".repeat(111), List.of(longLine(3, 111))),
				Arguments.of("```\n" + "a".repeat(200), List.of()),
				Arguments.of(
						"a".repeat(111) + "\n" + "a".repeat(110) + "\n" + "a".repeat(120),
						List.of(longLine(1, 111), longLine(3, 120))
				),
				Arguments.of("```" + "a".repeat(120), List.of()),
				Arguments.of("[x](https://example.com/" + "a".repeat(86) + ")", List.of(longLine(1, 111))),
				Arguments.of("a".repeat(110) + "\r", List.of()),
				Arguments.of("", List.of())
		);
	}

	@CheckReturnValue
	@Nonnull
	private static Stream<Arguments> linkProvider() {
		return Stream.of(
				Arguments.of(ROOT_DOC, "[x](testing.md)", List.of()),
				Arguments.of(ROOT_DOC, "[x](testing.md#anchor)", List.of()),
				Arguments.of(ROOT_DOC, "[x](#anchor)", List.of()),
				Arguments.of(ROOT_DOC, "[x](https://example.com/missing.md)", List.of()),
				Arguments.of(ROOT_DOC, "`[A](docs/coverage/<check>.md)`", List.of()),
				Arguments.of(ROOT_DOC, "```\n[x](missing.md)\n```", List.of()),
				Arguments.of(ROOT_DOC, "[x]: testing.md", List.of()),
				Arguments.of(ROOT_DOC, "[`testing.md`](testing.md)", List.of()),
				Arguments.of(ROOT_DOC, "[c](coverage/)", List.of()),
				Arguments.of(
						ROOT_DOC,
						"[x](missing.md)",
						List.of(new DocProblem(1, "broken-link", "broken link: missing.md"))
				),
				Arguments.of(
						ROOT_DOC,
						"[x](missing.md#a)",
						List.of(new DocProblem(1, "broken-link", "broken link: missing.md#a"))
				),
				Arguments.of(
						ROOT_DOC,
						"![img](missing.png)",
						List.of(new DocProblem(1, "broken-link", "broken link: missing.png"))
				),
				Arguments.of(
						ROOT_DOC,
						"[x](coverage/<check>.md)",
						List.of(new DocProblem(1, "broken-link", "broken link: coverage/<check>.md"))
				),
				Arguments.of(
						ROOT_DOC,
						"[x](ast-structure.md)",
						List.of(new DocProblem(1, "untracked-link", "untracked link: ast-structure.md"))
				),
				Arguments.of(
						ROOT_DOC,
						"[x](todo/a.md)",
						List.of(new DocProblem(1, "planning-link", "planning link: todo/a.md"))
				),
				Arguments.of(
						ROOT_DOC,
						"[x](gaps/a.md)",
						List.of(new DocProblem(1, "planning-link", "planning link: gaps/a.md"))
				),
				Arguments.of(
						ROOT_DOC,
						"[x](TODO-a.md)",
						List.of(new DocProblem(1, "planning-link", "planning link: TODO-a.md"))
				),
				Arguments.of(
						Path.of("docs", "testing", "sample.md"),
						"[x](../todolist.md)",
						List.of(new DocProblem(1, "broken-link", "broken link: ../todolist.md"))
				),
				Arguments.of(
						ROOT_DOC,
						"| a | [x](missing.md) |",
						List.of(new DocProblem(1, "broken-link", "broken link: missing.md"))
				),
				Arguments.of(
						ROOT_DOC,
						"[a](missing.md) and [b](gone.md)",
						List.of(
								new DocProblem(1, "broken-link", "broken link: missing.md"),
								new DocProblem(1, "broken-link", "broken link: gone.md")
						)
				),
				Arguments.of(
						ROOT_DOC,
						"a ` b [x](missing.md)",
						List.of(new DocProblem(1, "broken-link", "broken link: missing.md"))
				),
				Arguments.of(
						ROOT_DOC,
						"[x]: missing.md",
						List.of(new DocProblem(1, "broken-link", "broken link: missing.md"))
				),
				Arguments.of(
						ROOT_DOC,
						"ok\n[x](missing.md)",
						List.of(new DocProblem(2, "broken-link", "broken link: missing.md"))
				)
		);
	}

	@CheckReturnValue
	@Nonnull
	private static Stream<Arguments> lintScopeProvider() {
		final var title = "# SampleCheck auto-fix coverage\n";
		final var coverage = title + "\n" + DocLint.FOOTER;
		final var knownLimitations = new DocProblem(
				2,
				"section-heading",
				"'## Known limitations' is not a coverage heading; use " + DocLint.FALSE_NEGATIVES
		);
		final var supportedNo = "## Supported (auto-fixable)\n| a | b |\n| --- | --- |\n| x | No |";
		final var supportedOutcome = problems("supported-outcome", DocLint.SUPPORTED_OUTCOME_MESSAGE, 5);
		final var tableHeading = problems("table-heading", DocLint.TABLE_HEADING_MESSAGE, 2);
		return Stream.of(
				Arguments.of(COVERAGE_DOC, coverage, List.of()),
				Arguments.of(
						COVERAGE_DOC,
						"x",
						List.of(
								new DocProblem(1, "footer", "last line must be: " + DocLint.FOOTER),
								new DocProblem(1, "title", DocLint.TITLE_MESSAGE)
						)
				),
				Arguments.of(ROOT_DOC, "MODIFIERS ClasspathStaticImportBindings", List.of()),
				Arguments.of(
						Path.of("README.md"),
						"MODIFIERS ClasspathStaticImportBindings",
						List.of(new DocProblem(
								1, "fixture-name", "test-fixture type name: ClasspathStaticImportBindings"
						))
				),
				Arguments.of(
						Path.of("docs", "auto-fix-coverage.md"),
						"MODIFIERS ClasspathStaticImportBindings",
						List.of(
								new DocProblem(1, "ast-token", "AST token name: MODIFIERS"),
								new DocProblem(
										1, "fixture-name", "test-fixture type name: ClasspathStaticImportBindings"
								)
						)
				),
				Arguments.of(
						ROOT_DOC, "a\n", List.of(new DocProblem(1, "trailing-newline", "file ends with a newline"))
				),
				Arguments.of(COVERAGE_DOC, title + "| a |\n## A\n" + DocLint.FOOTER, tableHeading),
				Arguments.of(ROOT_DOC, "| a |\n## A", List.of()),
				Arguments.of(README, "| a |\n## A", List.of()),
				Arguments.of(TEST_DOC, "| a |\n## A", List.of()),
				Arguments.of(INDEX, "| a |\n## A", List.of()),
				Arguments.of(COVERAGE_DOC, title + supportedNo + "\n" + DocLint.FOOTER, supportedOutcome),
				Arguments.of(ROOT_DOC, supportedNo, List.of()),
				Arguments.of(README, supportedNo, List.of()),
				Arguments.of(TEST_DOC, supportedNo, List.of()),
				Arguments.of(COVERAGE_DOC, title + "a".repeat(111) + "\n" + DocLint.FOOTER, List.of(longLine(2, 111))),
				Arguments.of(ROOT_DOC, "a".repeat(111), List.of(longLine(1, 111))),
				Arguments.of(README, "a".repeat(111), List.of(longLine(1, 111))),
				Arguments.of(TEST_DOC, "a".repeat(111), List.of(longLine(1, 111))),
				Arguments.of(INDEX, "a".repeat(111), List.of(longLine(1, 111))),
				Arguments.of(
						COVERAGE_DOC, title + "## Known limitations\n" + DocLint.FOOTER, List.of(knownLimitations)
				),
				Arguments.of(ROOT_DOC, "## Known limitations", List.of()),
				Arguments.of(README, "## Known limitations", List.of()),
				Arguments.of(TEST_DOC, "## Known limitations", List.of()),
				Arguments.of(INDEX, "## Known limitations", List.of()),
				Arguments.of(
						COVERAGE_DOC,
						title + "| a |\n" + "a".repeat(111) + "\n## Known limitations\n" + supportedNo + "\n"
								+ DocLint.FOOTER,
						List.of(
								longLine(3, 111),
								new DocProblem(4, "section-heading", knownLimitations.message()),
								new DocProblem(8, "supported-outcome", DocLint.SUPPORTED_OUTCOME_MESSAGE),
								new DocProblem(2, "table-heading", DocLint.TABLE_HEADING_MESSAGE)
						)
				)
		);
	}

	@CheckReturnValue
	@Nonnull
	private static DocProblem longLine(int line, int length) {
		return new DocProblem(
				line, "line-length", "line is " + length + " code points, over " + DocLint.MAX_LINE_LENGTH
		);
	}

	@CheckReturnValue
	@Nonnull
	private static List<DocProblem> problems(@Nonnull String rule, @Nonnull String message, @Nonnull int... lines) {
		return IntStream.of(lines).mapToObj(line -> new DocProblem(line, rule, message)).toList();
	}

	@CheckReturnValue
	@Nonnull
	private static Stream<Arguments> sectionHeadingProvider() {
		final var rule = "section-heading";
		final var fixerSkips =
				problems(rule, "'## Fixer-side skips' is not a coverage heading; use '## Not supported'", 1);
		final var knownLimitations =
				problems(rule, "'## Known limitations' is not a coverage heading; use " + DocLint.FALSE_NEGATIVES, 1);
		final var missedByCheck =
				problems(rule, "'## Missed by check' is not a coverage heading; use " + DocLint.FALSE_NEGATIVES, 1);
		final var notFlagged = problems(rule, DocLint.NOT_FLAGGED_MESSAGE, 1);
		final var notSupported = problems(rule, DocLint.NOT_SUPPORTED_MESSAGE, 1);
		final var patterns = problems(
				rule,
				"'## Patterns deliberately not flagged' is not a coverage heading; use '## Not flagged by check (<qualifier>)'",
				1
		);
		final var reported =
				problems(rule, "'## Reported but not fixed' is not a coverage heading; use '## Not supported'", 1);
		final var supported = problems(rule, DocLint.SUPPORTED_MESSAGE, 1);
		return Stream.of(
				Arguments.of("## Supported (auto-fixable)", List.of()),
				Arguments.of("## Not supported", List.of()),
				Arguments.of("## Not supported (fixer)", List.of()),
				Arguments.of("## Not flagged by check (correct behavior, not a limitation)", List.of()),
				Arguments.of("## Not flagged by check (single-argument `String.format`)", List.of()),
				Arguments.of("## API 33+", List.of()),
				Arguments.of("## Known unsound", List.of()),
				Arguments.of("## Reported", List.of()),
				Arguments.of("## Proving a `String` receiver", List.of()),
				Arguments.of("## Known limitation", List.of()),
				Arguments.of("## Unsupported", List.of()),
				Arguments.of("## Reported but", List.of()),
				Arguments.of("## Fixer side skips", List.of()),
				Arguments.of("## Missed", List.of()),
				Arguments.of("## Patterns", List.of()),
				Arguments.of("### Supported", List.of()),
				Arguments.of("### Known limitations", List.of()),
				Arguments.of("# Supported", List.of()),
				Arguments.of("##Supported", List.of()),
				Arguments.of("  ## Supported", List.of()),
				Arguments.of("## ", List.of()),
				Arguments.of("```\n## Known limitations\n```", List.of()),
				Arguments.of("~~~\n## Supported\n~~~", List.of()),
				Arguments.of("##  Supported", supported),
				Arguments.of("## Supported", supported),
				Arguments.of("## supported (auto-fixable)", supported),
				Arguments.of("## SUPPORTED (AUTO-FIXABLE)", supported),
				Arguments.of("## Supported (Auto-fixable)", supported),
				Arguments.of("## Supported (auto-fixable) ", supported),
				Arguments.of("## Supported (auto-fixable)\t", supported),
				Arguments.of("## Supported (x)", supported),
				Arguments.of("## Supported ()", supported),
				Arguments.of("## Supported(auto-fixable)", supported),
				Arguments.of("## Supportedness", supported),
				Arguments.of("## Supported (auto-fixable), partly", supported),
				Arguments.of("## Not supported ()", notSupported),
				Arguments.of("## Not supported ( )", notSupported),
				Arguments.of("## not supported", notSupported),
				Arguments.of("## NOT SUPPORTED", notSupported),
				Arguments.of("## Not supported ", notSupported),
				Arguments.of("## Not supported (fixer) ", notSupported),
				Arguments.of("## Not supported(fixer)", notSupported),
				Arguments.of("## Not supported  (fixer)", notSupported),
				Arguments.of("## Not supported (fixer", notSupported),
				Arguments.of("## Not supported (fixer) extra", notSupported),
				Arguments.of("## Not supported by fixer", notSupported),
				Arguments.of("## Not supportedly", notSupported),
				Arguments.of("## Not supported (a (b))", List.of()),
				Arguments.of("## Not flagged by check", notFlagged),
				Arguments.of("## Not flagged by check ()", notFlagged),
				Arguments.of("## Not flagged (assertions)", notFlagged),
				Arguments.of("## Not flagged, though shortening would compile", notFlagged),
				Arguments.of("## not flagged by check (x)", notFlagged),
				Arguments.of("## Not Flagged By Check (x)", notFlagged),
				Arguments.of("## Not flagged by check (x) ", notFlagged),
				Arguments.of("## Not flagged by check(x)", notFlagged),
				Arguments.of("## Not flagged by checks (x)", notFlagged),
				Arguments.of("## Reported but not fixed", reported),
				Arguments.of("## reported BUT not fixed", reported),
				Arguments.of("## Reported but not fixed (API 35)", reported),
				Arguments.of("## Known limitations", knownLimitations),
				Arguments.of("## KNOWN LIMITATIONS", knownLimitations),
				Arguments.of("## Known limitations of the fixer", knownLimitations),
				Arguments.of("## Missed by check (unintended)", missedByCheck),
				Arguments.of("## missed by check", missedByCheck),
				Arguments.of("## Missed by checks", missedByCheck),
				Arguments.of("## Fixer-side skips", fixerSkips),
				Arguments.of("## fixer-side SKIPS (x)", fixerSkips),
				Arguments.of("## Patterns deliberately not flagged", patterns),
				Arguments.of("## Patterns Deliberately Not Flagged by check", patterns),
				Arguments.of(
						"# T\n## Supported (auto-fixable)\n## Known limitations\n### Supported\n## Not supported ()",
						List.of(
								new DocProblem(3, rule, knownLimitations.getFirst().message()),
								new DocProblem(5, rule, DocLint.NOT_SUPPORTED_MESSAGE)
						)
				),
				Arguments.of("```\n~~~\n## Supported\n```", problems(rule, DocLint.SUPPORTED_MESSAGE, 3))
		);
	}

	@CheckReturnValue
	@Nonnull
	private static Stream<Arguments> supportedOutcomeProvider() {
		final var header = "## Supported (auto-fixable)\n| Pattern | Fixed |\n| --- | --- |\n";
		final var rule = "supported-outcome";
		final var message = DocLint.SUPPORTED_OUTCOME_MESSAGE;
		final var row4 = problems(rule, message, 4);
		final var table = "| a | b |\n| --- | --- |\n";
		return Stream.of(
				Arguments.of(header + "| x | Yes |", List.of()),
				Arguments.of(header + "| x | No |", row4),
				Arguments.of(header + "| x | n/a |", row4),
				Arguments.of(header + "| x | No, the check does not flag it |", row4),
				Arguments.of(header + "| x | No space before brace |", List.of()),
				Arguments.of(header + "| x | No import needed |", List.of()),
				Arguments.of(header + "| x | n/a. |", List.of()),
				Arguments.of(header + "| x | N/A |", List.of()),
				Arguments.of(header + "| x | no |", List.of()),
				Arguments.of(header + "| x | NO |", List.of()),
				Arguments.of(header + "| x | No. |", List.of()),
				Arguments.of(header + "| x | No , y |", List.of()),
				Arguments.of(header + "| x | No, |", row4),
				Arguments.of(header + "| x | Nope |", List.of()),
				Arguments.of(header + "| x |   No   |", row4),
				Arguments.of(header + "|x|No|", row4),
				Arguments.of(header + "| x |\tn/a\t|", row4),
				Arguments.of(header + "| x | No", row4),
				Arguments.of(header + "| x \\| No |", List.of()),
				Arguments.of(header + "| No \\| x | y |", List.of()),
				Arguments.of(header + "| No, a \\| b | y |", row4),
				Arguments.of(header + "| n/a | No |", row4),
				Arguments.of(header + "| No | x |", row4),
				Arguments.of(header + "| a | Yes |\n| b | No |\n| c | n/a |", problems(rule, message, 5, 6)),
				Arguments.of("## Supported (auto-fixable)\n| No | n/a |\n| --- | --- |\n| x | y |", List.of()),
				Arguments.of("## Supported (auto-fixable)\n| a | b |\n|:---|---:|\n| x | No |", row4),
				Arguments.of(header + "| x | y |\n\n| No | b |\n| --- | --- |\n| z | No |", problems(rule, message, 8)),
				Arguments.of(header + "| x | y |\ntext\n| No | b |\n| --- | --- |", List.of()),
				Arguments.of("## Not supported\n" + table + "| x | No |", List.of()),
				Arguments.of(table + "| x | No |", List.of()),
				Arguments.of(header + "| x | Yes |\n## Not supported\n" + table + "| x | No |", List.of()),
				Arguments.of(header + "| x | Yes |\n### Sub\n" + table + "| y | No |", problems(rule, message, 8)),
				Arguments.of(
						"## Not supported\n" + table + "| x | No |\n## Supported (auto-fixable)\n" + table
								+ "| y | n/a |",
						problems(rule, message, 8)
				),
				Arguments.of("## Supported\n" + table + "| x | No |", row4),
				Arguments.of("## Supported (x)\n" + table + "| x | No |", row4),
				Arguments.of("## supported (auto-fixable)\n" + table + "| x | No |", row4),
				Arguments.of("### Supported (auto-fixable)\n" + table + "| x | No |", List.of()),
				Arguments.of("## Supported (auto-fixable)\n```\n" + table + "| x | No |\n```", List.of()),
				Arguments.of(
						"## Supported (auto-fixable)\n```\n## Other\n```\n" + table + "| x | No |",
						problems(rule, message, 7)
				),
				Arguments.of("```\n## Supported (auto-fixable)\n```\n" + table + "| x | No |", List.of()),
				Arguments.of(header + " | x | No |", List.of()),
				Arguments.of("## Supported (auto-fixable)\n| a | b |\n| x | No |", List.of()),
				Arguments.of(header + "| x | Skipped |", row4),
				Arguments.of(header + "| x | Skipped: a comment is in the way |", row4),
				Arguments.of(header + "| x | Skipped, see below |", row4),
				Arguments.of(header + "| x | Skipped over |", List.of()),
				Arguments.of(header + "| x | Deferred |", row4),
				Arguments.of(header + "| x | Deferred to the next pass |", List.of()),
				Arguments.of(header + "| x | Not reported |", row4),
				Arguments.of(header + "| x | Not reported yet |", List.of()),
				Arguments.of(header + "| x | Not flagged |", row4),
				Arguments.of(header + "| x | Not flagged: the check suppresses it |", row4),
				Arguments.of(header + "| x | No (warning) |", row4),
				Arguments.of(header + "| x | No; manual |", row4),
				Arguments.of(header + "| x | No(warning) |", List.of())
		);
	}

	@CheckReturnValue
	@Nonnull
	private static Stream<Arguments> tableHeadingProvider() {
		final var rule = "table-heading";
		final var message = DocLint.TABLE_HEADING_MESSAGE;
		return Stream.of(
				Arguments.of("## A\n| a |", List.of()),
				Arguments.of("# T\n\n## A\n| a | b |\n| --- | --- |", List.of()),
				Arguments.of("| a |\n## A", problems(rule, message, 1)),
				Arguments.of("# T\n| a | b |\n| --- | --- |\n| x | y |\n## A", problems(rule, message, 2)),
				Arguments.of("# T\n| a |\n\n| b |\n## A", problems(rule, message, 2, 4)),
				Arguments.of("# T\n| a |\ntext\n| b |\n## A", problems(rule, message, 2, 4)),
				Arguments.of("# T\n| a |", problems(rule, message, 2)),
				Arguments.of("# T\n### Sub\n| a |\n## A", problems(rule, message, 3)),
				Arguments.of("# T\n##A\n| a |\n## B", problems(rule, message, 3)),
				Arguments.of("```\n## A\n```\n| a |\n## B", problems(rule, message, 4)),
				Arguments.of("~~~\n## A\n~~~\n| a |", problems(rule, message, 4)),
				Arguments.of("```\n| a |\n```\n## A", List.of()),
				Arguments.of("~~~\n| a |\n~~~\n## A", List.of()),
				Arguments.of("```\n| a |", List.of()),
				Arguments.of("```\n```\n| a |\n## A", problems(rule, message, 3)),
				Arguments.of("  ```\n| a |\n  ```\n## A", List.of()),
				Arguments.of("```\n~~~\n| a |\n```\n## A", problems(rule, message, 3)),
				Arguments.of(" | a |\n## A", List.of()),
				Arguments.of("## A\n| a |\n## B\n| b |", List.of()),
				Arguments.of("a | b\n## A", List.of()),
				Arguments.of("| a |\n| b |\n## A\n| c |", problems(rule, message, 1))
		);
	}

	@CheckReturnValue
	@Nonnull
	private static Stream<Arguments> titleProvider() {
		final var problem = List.of(new DocProblem(1, "title", DocLint.TITLE_MESSAGE));
		return Stream.of(
				Arguments.of("# FooCheck auto-fix coverage", List.of()),
				Arguments.of("# FooCheck coverage", List.of()),
				Arguments.of("# FooFixer auto-fix coverage", List.of()),
				Arguments.of("# Foo auto-fix coverage", problem),
				Arguments.of("# Foo coverage", problem),
				Arguments.of("# FooCheck auto-fix", problem),
				Arguments.of("## FooCheck coverage", problem)
		);
	}

	@CheckReturnValue
	@Nonnull
	private static Pattern tokenNamePattern() {
		final var names = new HashSet<String>();
		for (var field : TokenTypes.class.getFields()) {
			if (Modifier.isStatic(field.getModifiers()) && field.getType() == int.class)
				names.add(field.getName());
		}
		return alternation(names, "(?<![.\\w])", "(?!\\w)");
	}

	/** The files git tracks, staged ones included; a link to anything else would break in a fresh clone. */
	@CheckReturnValue
	@Nonnull
	private static Set<Path> trackedFiles() {
		try {
			final var git = new ProcessBuilder("git", "ls-files", "-z").redirectErrorStream(true).start();
			final var output = new String(git.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
			if (git.waitFor() != 0)
				throw new IllegalStateException("git ls-files failed: " + output);
			final var tracked = new HashSet<Path>();
			for (var name : output.split("\0")) {
				if (!name.isEmpty())
					tracked.add(Path.of(name).normalize());
			}
			return tracked;
		}
		catch (IOException e) {
			throw new UncheckedIOException(e);
		}
		catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			throw new IllegalStateException(e);
		}
	}

	@MethodSource("astTokenProvider")
	@ParameterizedTest
	public void testAstTokens(@Nonnull String text, @Nonnull List<DocProblem> expected) {
		assertEquals(expected, DocLint.astTokens(DocLint.splitLines(text), TOKEN_NAMES));
	}

	@MethodSource("coverageIndexProvider")
	@ParameterizedTest
	public void testCoverageIndex(
			@Nonnull List<String> indexLines, @Nonnull Set<String> topics, @Nonnull List<DocProblem> expected
	) {
		assertEquals(expected, DocLint.coverageIndex(indexLines, topics));
	}

	@Test
	public void testCoverageIndexMatchesCoverageDocs() throws IOException {
		final var topics = new HashSet<String>();
		try (var files = Files.list(DOCS.resolve("coverage"))) {
			files.map(file -> file.getFileName().toString())
					.filter(name -> name.endsWith(".md"))
					.forEach(name -> topics.add(name.substring(0, name.length() - ".md".length())));
		}
		final var index = DocLint.splitLines(Files.readString(DOCS.resolve("README.md"), StandardCharsets.UTF_8));
		assertEquals(List.of(), DocLint.coverageIndex(index, topics));
	}

	@Nonnull
	@TestFactory
	public Stream<DynamicTest> testDocsFollowTheRules() throws IOException {
		return docs().stream().map(doc -> dynamicTest(doc.toString(), () -> assertDocFollowsTheRules(doc)));
	}

	@MethodSource("emdashProvider")
	@ParameterizedTest
	public void testEmdashes(@Nonnull String text, @Nonnull List<DocProblem> expected) {
		assertEquals(expected, DocLint.emdashes(DocLint.splitLines(text)));
	}

	@MethodSource("endOfFileProvider")
	@ParameterizedTest
	public void testEndOfFile(@Nonnull String text, @Nonnull List<DocProblem> expected) {
		assertEquals(expected, DocLint.endOfFile(text));
	}

	@MethodSource("fixtureNameProvider")
	@ParameterizedTest
	public void testFixtureNames(@Nonnull String text, @Nonnull List<DocProblem> expected) {
		assertEquals(expected, DocLint.fixtureNames(DocLint.splitLines(text), FIXTURE_NAMES));
	}

	@Test
	public void testFixtureNameSetComesFromTheTestTree() {
		assertTrue(FIXTURE_NAMES.matcher("ClasspathStaticImportBindings").matches(), "a testhelpers file name");
		assertTrue(
				FIXTURE_NAMES.matcher("InputPreferLambdaViolation").matches(),
				"a class declared inside a resource fixture"
		);
		assertFalse(FIXTURE_NAMES.matcher("InputStream").matches());
	}

	@MethodSource("footerProvider")
	@ParameterizedTest
	public void testFooter(@Nonnull List<String> lines, @Nonnull List<DocProblem> expected) {
		assertEquals(expected, DocLint.footer(lines));
	}

	@MethodSource("lineLengthProvider")
	@ParameterizedTest
	public void testLineLength(@Nonnull String text, @Nonnull List<DocProblem> expected) {
		assertEquals(expected, DocLint.lineLength(DocLint.splitLines(text)));
	}

	@MethodSource("linkProvider")
	@ParameterizedTest
	public void testLinks(@Nonnull Path doc, @Nonnull String text, @Nonnull List<DocProblem> expected) {
		assertEquals(expected, DocLint.links(doc, DocLint.splitLines(text), SAMPLE_TRACKED));
	}

	@MethodSource("lintScopeProvider")
	@ParameterizedTest
	public void testLintScope(@Nonnull Path doc, @Nonnull String text, @Nonnull List<DocProblem> expected) {
		assertEquals(expected, DocLint.lint(doc, text, SAMPLE_TRACKED, TOKEN_NAMES, FIXTURE_NAMES));
	}

	@MethodSource("sectionHeadingProvider")
	@ParameterizedTest
	public void testSectionHeadings(@Nonnull String text, @Nonnull List<DocProblem> expected) {
		assertEquals(expected, DocLint.sectionHeadings(DocLint.splitLines(text)));
	}

	@MethodSource("supportedOutcomeProvider")
	@ParameterizedTest
	public void testSupportedOutcome(@Nonnull String text, @Nonnull List<DocProblem> expected) {
		assertEquals(expected, DocLint.supportedOutcome(DocLint.splitLines(text)));
	}

	@MethodSource("tableHeadingProvider")
	@ParameterizedTest
	public void testTableHeading(@Nonnull String text, @Nonnull List<DocProblem> expected) {
		assertEquals(expected, DocLint.tableHeading(DocLint.splitLines(text)));
	}

	@MethodSource("titleProvider")
	@ParameterizedTest
	public void testTitle(@Nonnull String firstLine, @Nonnull List<DocProblem> expected) {
		assertEquals(expected, DocLint.title(List.of(firstLine)));
	}
}