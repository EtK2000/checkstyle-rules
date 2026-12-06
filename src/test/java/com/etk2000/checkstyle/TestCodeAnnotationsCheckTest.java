package com.etk2000.checkstyle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etk2000.checkstyle.TestCodeAnnotationsCheck.AnnotationChoice;
import com.etk2000.checkstyle.TestCodeAnnotationsCheck.Refusal;
import com.etk2000.checkstyle.ast.AstQuery;
import com.etk2000.checkstyle.gradle.fix.FullPipelineRunner;
import com.puppycrawl.tools.checkstyle.JavaParser;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.FileText;
import com.puppycrawl.tools.checkstyle.api.SeverityLevel;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * What the standard fixtures cannot reach: they run from paths outside any {@code src/test/}
 * directory, so the default path gate, the full fix pipeline under it, and a file whose
 * {@code @MethodSource} value cannot be read are asserted here on copies placed under real
 * source-set paths.
 */
public class TestCodeAnnotationsCheckTest {
	private static final String MIN_SDK = String.valueOf(Integer.MAX_VALUE);
	private static final String NON_LITERAL = "InputTestCodeAnnotationsNonLiteralSource.java";
	private static final String PIPELINE = "InputTestCodeAnnotationsPipeline.java";
	private static final String RESOURCES = "/com/etk2000/checkstyle/inputs/testcodeannotations/";

	@Nonnull
	private static File copy(@Nonnull Path dir, @Nonnull String resource) throws Exception {
		Files.createDirectories(dir);
		final var target = dir.resolve(resource);
		Files.copy(Path.of(TestCodeAnnotationsCheckTest.class.getResource(RESOURCES + resource).toURI()), target);
		return target.toFile();
	}

	@CheckReturnValue
	@Nonnull
	private static DetailAST methodOf(@Nonnull DetailAST root, @Nonnull String method) {
		for (var def : AstQuery.collectMatching(root, ast -> ast.getType() == TokenTypes.METHOD_DEF)) {
			if (method.equals(def.findFirstToken(TokenTypes.IDENT).getText()))
				return def;
		}
		throw new IllegalArgumentException("no method " + method);
	}

	@CheckReturnValue
	@Nonnull
	private static DetailAST parameterOf(@Nonnull DetailAST root, @Nonnull String method) {
		return methodOf(root, method).findFirstToken(TokenTypes.PARAMETERS).findFirstToken(TokenTypes.PARAMETER_DEF);
	}

	@Nonnull
	private static DetailAST parse(@Nonnull String resource) throws Exception {
		return JavaParser.parseFile(
				new File(TestCodeAnnotationsCheckTest.class.getResource(RESOURCES + resource).toURI()),
				JavaParser.Options.WITHOUT_COMMENTS
		);
	}

	/**
	 * What the check reports on {@code source} as test code, each as {@code line:column message}.
	 * Inline because every shape it is used for fails the fixture lint: an annotation argument
	 * written as {@code value = ...} (RedundantAnnotationSyntax), and a qualified type or annotation
	 * name (PreferImport).
	 */
	@CheckReturnValue
	@Nonnull
	private static List<String> reported(@Nonnull String source) throws Exception {
		return BaseCheckTest.runCheckInline(TestCodeAnnotationsCheck.class, source, "testPathPattern", "java").stream()
				.map(v -> v.getLine() + ":" + v.getColumn() + " " + v.getMessage())
				.toList();
	}

	/** {@code @MethodSource} written as {@code value = sources}, beside its providers and a helper none names. */
	@CheckReturnValue
	@Nonnull
	private static String sourcedBy(@Nonnull String sources) {
		return """
				class A {
					static String[] first() {
						return new String[]{"a"};
					}

					static String[] second() {
						return new String[]{"a"};
					}

					static String[] unlisted() {
						return new String[]{"a"};
					}

					@MethodSource(value = %s)
					@ParameterizedTest
					void test(@Nonnull String s) {}
				}""".formatted(sources);
	}

	@Test
	public void testDefaultPatternReportsUnderSrcTest(@Nonnull @TempDir Path dir) throws Exception {
		final var violations = BaseCheckTest.runCheckOnDiskFile(TestCodeAnnotationsCheck.class, copy(dir.resolve("src/test/java"), PIPELINE));
		final var reported = violations.stream().map(v -> v.getLine() + ":" + v.getColumn() + " " + v.getMessage()).toList();
		assertEquals(
				List.of(
						"6:5 Method 'unnamed' returns a value without side effects, so it must be annotated with '@CheckReturnValue' or '@CheckResult'.",
						"11:15 Parameter 'values' of method 'count' must be annotated as non-null or nullable.",
						"15:5 Method 'orDefault' returns a value without side effects, so it must be annotated with '@CheckReturnValue' or '@CheckResult'.",
						"15:22 Parameter 'value' of method 'orDefault' must be annotated as non-null or nullable.",
						"15:36 Parameter 'fallback' of method 'orDefault' must be annotated as non-null or nullable.",
						"22:15 Parameter 's' of method 'test' must be annotated as non-null or nullable.",
						"24:5 Method 'twice' returns a value without side effects, so it must be annotated with '@CheckReturnValue' or '@CheckResult'."
				),
				reported
		);
		assertTrue(violations.stream().allMatch(v -> v.getSeverityLevel() == SeverityLevel.ERROR));
	}

	@Test
	public void testDefaultPatternSilentUnderSrcMain(@Nonnull @TempDir Path dir) throws Exception {
		assertEquals(List.of(), BaseCheckTest.runCheckOnDiskFile(TestCodeAnnotationsCheck.class, copy(dir.resolve("src/main/java"), PIPELINE)));
	}

	@Test
	public void testDefaultPatternSilentUnderTestFixtures(@Nonnull @TempDir Path dir) throws Exception {
		assertEquals(List.of(), BaseCheckTest.runCheckOnDiskFile(TestCodeAnnotationsCheck.class, copy(dir.resolve("src/testFixtures/java"), PIPELINE)));
	}

	@Test
	public void testFullPipelineFixesUnderSrcTest(@Nonnull @TempDir Path dir) throws Exception {
		final var fixed = FullPipelineRunner.runFixToFixedPoint(copy(dir.resolve("src/test/java"), PIPELINE), MIN_SDK);
		final var expected = Files.readString(Path.of(TestCodeAnnotationsCheckTest.class.getResource(RESOURCES + "InputTestCodeAnnotationsPipelineFixed.java").toURI()));
		assertEquals(expected, fixed);
	}

	@Test
	public void testFullPipelineLeavesSrcMainUnchanged(@Nonnull @TempDir Path dir) throws Exception {
		final var file = copy(dir.resolve("src/main/java"), PIPELINE);
		final var original = Files.readString(file.toPath());
		assertEquals(original, FullPipelineRunner.runFixToFixedPoint(file, MIN_SDK));
	}

	@CsvSource({
			"/project/src/test/java/A.java, true",
			"C:\\project\\src\\test\\java\\A.java, true",
			"/project/src/main/java/A.java, false",
			"/project/src/testFixtures/java/A.java, false",
			"/project/mysrc/test/java/A.java, false",
			"/home/u/src/test/app/src/main/java/A.java, false",
			"C:\\home\\u\\src\\test\\app\\src\\main\\java\\A.java, false",
			"/home/u/src/test/app/src/test/java/A.java, true",
			"C:\\home\\u\\src\\test\\app\\src\\test\\java\\A.java, true"
	})
	@ParameterizedTest
	public void testIsTestPath(@Nonnull String path, boolean expected) {
		assertEquals(expected, TestCodeAnnotationsCheck.isTestPath(path));
	}

	/**
	 * {@code org.jetbrains.annotations.CheckReturnValue} arrived in version 25, so a classpath whose
	 * jetbrains annotations load without it is an older one, where javax stands in when it loads.
	 */
	@CsvSource({
			"'', org.jetbrains.annotations.CheckReturnValue, ",
			"org.jetbrains.annotations.NotNull org.jetbrains.annotations.CheckReturnValue, org.jetbrains.annotations.CheckReturnValue, ",
			"org.jetbrains.annotations.NotNull javax.annotation.CheckReturnValue, javax.annotation.CheckReturnValue, ",
			"org.jetbrains.annotations.NotNull, , UNAVAILABLE"
	})
	@ParameterizedTest
	public void testJetbrainsCheckReturnValueFollowsTheClasspath(
			@Nonnull String loadable,
			@Nullable String importToAdd,
			@Nullable Refusal refusal
	) throws Exception {
		final var lines = TestResources.translateDirectives(
				TestResources.loadCaseSlice("testcodeannotations", "check_return_value_jetbrains_family").inputLines()
		);
		final var root = JavaParser.parseFileText(new FileText(new File("A.java"), lines), JavaParser.Options.WITHOUT_COMMENTS);
		final var facts = TestCodeAnnotationsCheck.factsOf(root, Set.of(loadable.split(" "))::contains);
		assertEquals(
				new AnnotationChoice("CheckReturnValue", importToAdd, refusal),
				TestCodeAnnotationsCheck.missingCheckReturnValue(methodOf(root, "echo"), facts).annotation()
		);
	}

	@Test
	public void testLocatorFindsParameterWhenSourcesAreLiteral() throws Exception {
		final var root = parse(PIPELINE);
		final var parameter = parameterOf(root, "count");
		assertNotNull(TestCodeAnnotationsCheck.missingAt(root, AstQuery.firstLine(parameter) - 1, AstQuery.firstColumn(parameter)));
	}

	@Test
	public void testLocatorSilentWhenASourceIsNotLiteral() throws Exception {
		final var root = parse(NON_LITERAL);
		final var parameter = parameterOf(root, "use");
		assertNull(TestCodeAnnotationsCheck.missingAt(root, AstQuery.firstLine(parameter) - 1, AstQuery.firstColumn(parameter)));
	}

	@Test
	public void testMethodSourceValuePairNamesItsProvider() throws Exception {
		assertEquals(
				List.of(
						"6:5 Method 'second' returns a value without side effects, so it must be annotated with '@CheckReturnValue' or '@CheckResult'.",
						"10:5 Method 'unlisted' returns a value without side effects, so it must be annotated with '@CheckReturnValue' or '@CheckResult'."
				),
				reported(sourcedBy("\"first\""))
		);
	}

	@Test
	public void testMethodSourceValuePairNamesItsProviders() throws Exception {
		assertEquals(
				List.of("10:5 Method 'unlisted' returns a value without side effects, so it must be annotated with '@CheckReturnValue' or '@CheckResult'."),
				reported(sourcedBy("{\"first\", \"second\"}"))
		);
	}

	@Test
	public void testMethodSourceValuePairNotLiteralSilencesFile() throws Exception {
		assertEquals(List.of(), reported(sourcedBy("PROVIDER")));
	}

	@Test
	public void testNonLiteralMethodSourceSilencesFile(@Nonnull @TempDir Path dir) throws Exception {
		assertEquals(List.of(), BaseCheckTest.runCheckOnDiskFile(TestCodeAnnotationsCheck.class, copy(dir.resolve("src/test/java"), NON_LITERAL)));
	}

	/** A nullness annotation spelled on a qualified type or by its own qualified name still counts, and so does a qualified {@code @Test}. */
	@Test
	public void testQualifiedSpellingsCount() throws Exception {
		assertEquals(
				List.of("6:22 Parameter 's' of method 'unannotated' must be annotated as non-null or nullable."),
				reported("""
						class A {
							void qualifiedAnnotation(@javax.annotation.Nonnull String s) {}

							void qualifiedType(java.lang.@Nonnull String s) {}

							void unannotated(String s) {}

							@org.junit.jupiter.api.Test
							int test(String s) {
								return 1;
							}
						}""")
		);
	}
}