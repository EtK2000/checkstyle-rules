package com.etk2000.checkstyle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etk2000.checkstyle.TestCodeAnnotationsCheck.AnnotationChoice;
import com.etk2000.checkstyle.TestCodeAnnotationsCheck.Refusal;
import com.etk2000.checkstyle.ast.AstQuery;
import com.etk2000.checkstyle.ast.AstText;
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
import java.util.HashMap;
import java.util.List;
import java.util.Set;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * What the standard fixtures cannot reach: they run from paths outside any {@code src/test/}
 * directory, so the default path gate, the full fix pipeline under it, and a file whose
 * {@code @MethodSource} value is a constant are asserted here on copies placed under real
 * source-set paths.
 */
public class TestCodeAnnotationsCheckTest {
	private static final String ALL_FAMILIES = "android.support.annotation.NonNull androidx.annotation.NonNull javax.annotation.Nonnull "
			+ "org.jetbrains.annotations.CheckReturnValue org.jetbrains.annotations.NotNull";
	private static final String CONSTANT_SOURCE = "InputTestCodeAnnotationsNonLiteralSource.java";
	private static final String MIN_SDK = String.valueOf(Integer.MAX_VALUE);
	private static final String PIPELINE = "InputTestCodeAnnotationsPipeline.java";
	private static final String RESOURCES = "/com/etk2000/checkstyle/inputs/testcodeannotations/";
	/** A field beside a {@code @MethodSource} whose constant the file does not declare, which may name {@code other}. */
	private static final String UNREAD_SOURCE = """
			class A {
				static String[] other() {
					return new String[]{"a"};
				}

				String text;

				@MethodSource(UNDECLARED)
				@ParameterizedTest
				void test(@Nonnull String s) {}
			}""";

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

	/** The {@code testcodeannotations} input slice {@code name}, its directives applied, parsed. */
	@CheckReturnValue
	@Nonnull
	private static DetailAST parseSlice(@Nonnull String name) throws Exception {
		final var lines = TestResources.translateDirectives(TestResources.loadCaseSlice("testcodeannotations", name).inputLines());
		return JavaParser.parseFileText(new FileText(new File("A.java"), lines), JavaParser.Options.WITHOUT_COMMENTS);
	}

	@CheckReturnValue
	@Nonnull
	private static DetailAST parseText(@Nonnull String source) throws Exception {
		return JavaParser.parseFileText(new FileText(new File("A.java"), List.of(source.split("\n"))), JavaParser.Options.WITHOUT_COMMENTS);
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

	/** {@link #usageOf(String, IdeNullnessDefaults)} without IDE defaults. */
	@CheckReturnValue
	@Nonnull
	private static SourceRootImports usageOf(@Nonnull String pairs) {
		return usageOf(pairs, null);
	}

	/**
	 * What a source root imports as {@code pairs} lists it, space-separated, none when blank:
	 * {@code package.Name=count} for that many single-type imports, {@code package=count} for that
	 * many on-demand ones, which count toward a family as its role imports do.
	 */
	@CheckReturnValue
	@Nonnull
	private static SourceRootImports usageOf(@Nonnull String pairs, @Nullable IdeNullnessDefaults ide) {
		final var imports = new HashMap<String, Integer>();
		for (var pair : pairs.split(" ")) {
			if (pair.isEmpty())
				continue;

			final var name = pair.substring(0, pair.indexOf('='));
			final var count = Integer.parseInt(pair.substring(pair.indexOf('=') + 1));
			imports.put(Character.isUpperCase(AstText.simpleName(name).charAt(0)) ? name : name + ".*", count);
		}
		return new SourceRootImports(imports, ide);
	}

	@Test
	public void testConstantMethodSourceResolvesUnderSrcTest(@Nonnull @TempDir Path dir) throws Exception {
		final var violations = BaseCheckTest.runCheckOnDiskFile(TestCodeAnnotationsCheck.class, copy(dir.resolve("src/test/java"), CONSTANT_SOURCE));
		assertEquals(
				List.of(
						"12:15 Parameter 's' of method 'test' must be annotated as non-null or nullable.",
						"14:14 Parameter 's' of method 'use' must be annotated as non-null or nullable."
				),
				violations.stream().map(v -> v.getLine() + ":" + v.getColumn() + " " + v.getMessage()).toList()
		);
	}

	/**
	 * Constants reading each other in a cycle, which javac rejects only where an annotation uses
	 * them, so an edited file can hold one: the value is unread, never a stack overflow.
	 */
	@Test
	public void testCyclicConstantsLeaveTheSourceUnread() throws Exception {
		assertEquals(
				List.of("13:14 Parameter 's' of method 'use' must be annotated as non-null or nullable."),
				reported("""
						class A {
							static class B {
								static final String Y = X;
							}

							static final String X = B.Y;

							static String[] other() {
								return new String[]{"a"};
							}

							@MethodSource(X)
							void use(String s) {}
						}""")
		);
	}

	/**
	 * A file importing no family writes from the family its source root imports most among those
	 * whose non-null annotation loads, the first of androidx, android.support, javax, jetbrains,
	 * jspecify and the Checker Framework, then those the root's imports name whose non-null and
	 * {@code Nullable} annotations both load, by package, on a tie or when the root imports none.
	 * {@code usage} is as {@link #usageOf(String, IdeNullnessDefaults)} reads it.
	 */
	@CsvSource({
			"javax.annotation.Nonnull javax.annotation.CheckReturnValue, '', Nonnull, javax.annotation.Nonnull, , CheckReturnValue, javax.annotation.CheckReturnValue, ",
			"androidx.annotation.NonNull androidx.annotation.CheckResult, '', NonNull, androidx.annotation.NonNull, , CheckResult, androidx.annotation.CheckResult, ",
			"android.support.annotation.NonNull android.support.annotation.CheckResult, '', NonNull, android.support.annotation.NonNull, , CheckResult, android.support.annotation.CheckResult, ",
			"org.jetbrains.annotations.NotNull org.jetbrains.annotations.CheckReturnValue, '', NotNull, org.jetbrains.annotations.NotNull, , CheckReturnValue, org.jetbrains.annotations.CheckReturnValue, ",
			"org.jetbrains.annotations.NotNull, '', NotNull, org.jetbrains.annotations.NotNull, , CheckReturnValue, , UNAVAILABLE",
			"androidx.annotation.NonNull androidx.annotation.CheckResult javax.annotation.Nonnull, '', NonNull, androidx.annotation.NonNull, , CheckResult, androidx.annotation.CheckResult, ",
			"android.support.annotation.NonNull androidx.annotation.NonNull androidx.annotation.CheckResult, '', NonNull, androidx.annotation.NonNull, , CheckResult, androidx.annotation.CheckResult, ",
			"android.support.annotation.NonNull android.support.annotation.CheckResult javax.annotation.Nonnull, '', NonNull, android.support.annotation.NonNull, , CheckResult, android.support.annotation.CheckResult, ",
			"org.jetbrains.annotations.NotNull javax.annotation.Nonnull javax.annotation.CheckReturnValue, '', Nonnull, javax.annotation.Nonnull, , CheckReturnValue, javax.annotation.CheckReturnValue, ",
			"org.jetbrains.annotations.NotNull android.support.annotation.NonNull android.support.annotation.CheckResult, '', NonNull, android.support.annotation.NonNull, , CheckResult, android.support.annotation.CheckResult, ",
			"org.jetbrains.annotations.NotNull android.support.annotation.NonNull androidx.annotation.NonNull androidx.annotation.CheckResult javax.annotation.Nonnull, '', NonNull, androidx.annotation.NonNull, , CheckResult, androidx.annotation.CheckResult, ",
			"org.jetbrains.annotations.NotNull android.support.annotation.NonNull androidx.annotation.NonNull androidx.annotation.CheckResult javax.annotation.Nonnull, androidx.annotation=3, NonNull, androidx.annotation.NonNull, , CheckResult, androidx.annotation.CheckResult, ",
			"org.jetbrains.annotations.NotNull android.support.annotation.NonNull android.support.annotation.CheckResult androidx.annotation.NonNull javax.annotation.Nonnull, android.support.annotation=2, NonNull, android.support.annotation.NonNull, , CheckResult, android.support.annotation.CheckResult, ",
			"org.jetbrains.annotations.NotNull android.support.annotation.NonNull androidx.annotation.NonNull javax.annotation.Nonnull javax.annotation.CheckReturnValue, javax.annotation=1, Nonnull, javax.annotation.Nonnull, , CheckReturnValue, javax.annotation.CheckReturnValue, ",
			"org.jetbrains.annotations.NotNull org.jetbrains.annotations.CheckReturnValue android.support.annotation.NonNull androidx.annotation.NonNull javax.annotation.Nonnull, org.jetbrains.annotations=5, NotNull, org.jetbrains.annotations.NotNull, , CheckReturnValue, org.jetbrains.annotations.CheckReturnValue, ",
			"androidx.annotation.NonNull androidx.annotation.CheckResult javax.annotation.Nonnull, javax.annotation=2 androidx.annotation=5, NonNull, androidx.annotation.NonNull, , CheckResult, androidx.annotation.CheckResult, ",
			"androidx.annotation.NonNull javax.annotation.Nonnull javax.annotation.CheckReturnValue, androidx.annotation=2 javax.annotation=5, Nonnull, javax.annotation.Nonnull, , CheckReturnValue, javax.annotation.CheckReturnValue, ",
			"androidx.annotation.NonNull androidx.annotation.CheckResult javax.annotation.Nonnull, javax.annotation=3 androidx.annotation=3, NonNull, androidx.annotation.NonNull, , CheckResult, androidx.annotation.CheckResult, ",
			"androidx.annotation.NonNull javax.annotation.Nonnull javax.annotation.CheckReturnValue, javax.annotation=4 androidx.annotation=3, Nonnull, javax.annotation.Nonnull, , CheckReturnValue, javax.annotation.CheckReturnValue, ",
			"android.support.annotation.NonNull androidx.annotation.NonNull androidx.annotation.CheckResult, android.support.annotation=3 androidx.annotation=3, NonNull, androidx.annotation.NonNull, , CheckResult, androidx.annotation.CheckResult, ",
			"org.jetbrains.annotations.NotNull javax.annotation.Nonnull javax.annotation.CheckReturnValue, org.jetbrains.annotations=3 javax.annotation=3, Nonnull, javax.annotation.Nonnull, , CheckReturnValue, javax.annotation.CheckReturnValue, ",
			"org.jetbrains.annotations.NotNull android.support.annotation.NonNull android.support.annotation.CheckResult, org.jetbrains.annotations=3 android.support.annotation=3, NonNull, android.support.annotation.NonNull, , CheckResult, android.support.annotation.CheckResult, ",
			"javax.annotation.Nonnull javax.annotation.CheckReturnValue, androidx.annotation=547, Nonnull, javax.annotation.Nonnull, , CheckReturnValue, javax.annotation.CheckReturnValue, ",
			"org.jetbrains.annotations.NotNull org.jetbrains.annotations.CheckReturnValue javax.annotation.Nonnull, androidx.annotation=5 org.jetbrains.annotations=1, NotNull, org.jetbrains.annotations.NotNull, , CheckReturnValue, org.jetbrains.annotations.CheckReturnValue, ",
			"androidx.annotation.NonNull androidx.annotation.CheckResult javax.annotation.Nonnull, androidx.annotation=5, NonNull, androidx.annotation.NonNull, , CheckResult, androidx.annotation.CheckResult, ",
			"org.jetbrains.annotations.NotNull javax.annotation.CheckReturnValue, org.jetbrains.annotations=2, NotNull, org.jetbrains.annotations.NotNull, , CheckReturnValue, javax.annotation.CheckReturnValue, ",
			"org.jetbrains.annotations.NotNull, org.jetbrains.annotations=2, NotNull, org.jetbrains.annotations.NotNull, , CheckReturnValue, , UNAVAILABLE",
			"org.jetbrains.annotations.NotNull javax.annotation.Nonnull, org.jetbrains.annotations=2, NotNull, org.jetbrains.annotations.NotNull, , CheckReturnValue, , UNAVAILABLE",
			"org.jspecify.annotations.NonNull, '', NonNull, org.jspecify.annotations.NonNull, , CheckReturnValue, , UNAVAILABLE",
			"org.jspecify.annotations.NonNull javax.annotation.CheckReturnValue, '', NonNull, org.jspecify.annotations.NonNull, , CheckReturnValue, javax.annotation.CheckReturnValue, ",
			"org.checkerframework.checker.nullness.qual.NonNull, '', NonNull, org.checkerframework.checker.nullness.qual.NonNull, , CheckReturnValue, , UNAVAILABLE",
			"org.checkerframework.checker.nullness.qual.NonNull javax.annotation.CheckReturnValue, '', NonNull, org.checkerframework.checker.nullness.qual.NonNull, , CheckReturnValue, javax.annotation.CheckReturnValue, ",
			"org.jspecify.annotations.NonNull org.checkerframework.checker.nullness.qual.NonNull, '', NonNull, org.jspecify.annotations.NonNull, , CheckReturnValue, , UNAVAILABLE",
			"org.jspecify.annotations.NonNull org.checkerframework.checker.nullness.qual.NonNull, org.checkerframework.checker.nullness.qual=2, NonNull, org.checkerframework.checker.nullness.qual.NonNull, , CheckReturnValue, , UNAVAILABLE",
			"androidx.annotation.NonNull org.jspecify.annotations.NonNull, org.jspecify.annotations.Nullable=1, NonNull, org.jspecify.annotations.NonNull, , CheckReturnValue, , UNAVAILABLE",
			"androidx.annotation.NonNull androidx.annotation.CheckResult org.jspecify.annotations.NonNull, '', NonNull, androidx.annotation.NonNull, , CheckResult, androidx.annotation.CheckResult, ",
			"com.example.nullness.NonNull com.example.nullness.Nullable com.example.nullness.CheckReturnValue androidx.annotation.NonNull, com.example.nullness.NonNull=2 androidx.annotation=1, NonNull, com.example.nullness.NonNull, , CheckReturnValue, com.example.nullness.CheckReturnValue, ",
			"com.example.nullness.NonNull com.example.nullness.CheckReturnValue androidx.annotation.NonNull androidx.annotation.CheckResult, com.example.nullness.NonNull=2 androidx.annotation=1, NonNull, androidx.annotation.NonNull, , CheckResult, androidx.annotation.CheckResult, ",
			"com.example.nullness.NonNull com.example.nullness.Nullable androidx.annotation.NonNull, com.example.nullness=2 androidx.annotation=1, NonNull, com.example.nullness.NonNull, , CheckReturnValue, , UNAVAILABLE",
			"com.example.nullness.NonNull com.example.nullness.Nullable javax.annotation.CheckReturnValue, com.example.nullness.Nullable=1, NonNull, com.example.nullness.NonNull, , CheckReturnValue, javax.annotation.CheckReturnValue, ",
			"com.example.nullness.NotNull com.example.nullness.Nullable com.example.nullness.CheckResult, com.example.nullness.Nullable=1, NotNull, com.example.nullness.NotNull, , CheckResult, com.example.nullness.CheckResult, ",
			"com.example.nullness.Nonnull com.example.nullness.Nullable, com.example.nullness.Nullable=1, Nonnull, com.example.nullness.Nonnull, , CheckReturnValue, , UNAVAILABLE",
			"com.example.nullness.NonNull com.example.nullness.Nonnull com.example.nullness.Nullable, com.example.nullness.Nullable=1, NonNull, com.example.nullness.NonNull, , CheckReturnValue, , UNAVAILABLE",
			"com.example.nullness.NonNull com.example.nullness.Nullable javax.annotation.Nonnull javax.annotation.CheckReturnValue, com.example.nullness.NonNull=1 javax.annotation.Nonnull=1, Nonnull, javax.annotation.Nonnull, , CheckReturnValue, javax.annotation.CheckReturnValue, ",
			"com.example.nullness.NonNull com.example.nullness.Nullable javax.annotation.Nonnull, com.example.nullness.NonNull=2 javax.annotation.Nonnull=1, NonNull, com.example.nullness.NonNull, , CheckReturnValue, , UNAVAILABLE",
			"a.b.NonNull a.b.Nullable c.d.NonNull c.d.Nullable, c.d.NonNull=1 a.b.NonNull=1, NonNull, a.b.NonNull, , CheckReturnValue, , UNAVAILABLE",
			"a.b.NonNull a.b.Nullable c.d.NonNull c.d.Nullable, c.d.NonNull=2 a.b.NonNull=1, NonNull, c.d.NonNull, , CheckReturnValue, , UNAVAILABLE"
	})
	@ParameterizedTest
	public void testDefaultFamilyFollowsUsageAndTheClasspath(
			@Nonnull String loadable,
			@Nonnull String usage,
			@Nonnull String nullnessName,
			@Nullable String nullnessImport,
			@Nullable Refusal nullnessRefusal,
			@Nonnull String checkReturnValueName,
			@Nullable String checkReturnValueImport,
			@Nullable Refusal checkReturnValueRefusal
	) throws Exception {
		final var root = parseSlice("check_return_value_and_nullness_generic");
		final var facts = TestCodeAnnotationsCheck.factsOf(root, Set.of(loadable.split(" "))::contains, usageOf(usage));
		final var method = methodOf(root, "id");
		assertEquals(
				new AnnotationChoice(nullnessName, nullnessImport, nullnessRefusal),
				TestCodeAnnotationsCheck.missingNullness(method, parameterOf(root, "id"), facts).annotation()
		);
		assertEquals(
				new AnnotationChoice(checkReturnValueName, checkReturnValueImport, checkReturnValueRefusal),
				TestCodeAnnotationsCheck.missingCheckReturnValue(method, facts).annotation()
		);
	}

	/** The family the file imports wins over the one its source root uses most, whether or not it loads. */
	@CsvSource({
			"nullness_androidx_family, use, " + ALL_FAMILIES + ", javax.annotation=99, NonNull, androidx.annotation.NonNull",
			"nullness_androidx_family, use, javax.annotation.Nonnull, javax.annotation=99, NonNull, androidx.annotation.NonNull",
			"android_support_family, nul, " + ALL_FAMILIES + ", androidx.annotation=99, Nullable, android.support.annotation.Nullable",
			"nullness_imported, use, " + ALL_FAMILIES + ", androidx.annotation=99, Nonnull, ",
			"nullness_jetbrains_family, use, " + ALL_FAMILIES + ", androidx.annotation=99, NotNull, ",
			"nullness_jspecify_family, use, " + ALL_FAMILIES + ", androidx.annotation=99, NonNull, "
	})
	@ParameterizedTest
	public void testDefaultFamilyYieldsToTheImportedFamily(
			@Nonnull String slice,
			@Nonnull String method,
			@Nonnull String loadable,
			@Nonnull String usage,
			@Nonnull String name,
			@Nullable String importToAdd
	) throws Exception {
		final var root = parseSlice(slice);
		final var facts = TestCodeAnnotationsCheck.factsOf(root, Set.of(loadable.split(" "))::contains, usageOf(usage));
		final var owner = methodOf(root, method);
		assertEquals(
				new AnnotationChoice(name, importToAdd, null),
				TestCodeAnnotationsCheck.missingNullness(owner, owner.findFirstToken(TokenTypes.PARAMETERS).getLastChild(), facts).annotation()
		);
	}

	@Test
	public void testDefaultPatternReportsUnderSrcTest(@Nonnull @TempDir Path dir) throws Exception {
		final var violations = BaseCheckTest.runCheckOnDiskFile(TestCodeAnnotationsCheck.class, copy(dir.resolve("src/test/java"), PIPELINE));
		final var reported = violations.stream().map(v -> v.getLine() + ":" + v.getColumn() + " " + v.getMessage()).toList();
		assertEquals(
				List.of(
						"6:18 Record component 'label' of record 'Point' must be annotated as non-null or nullable.",
						"8:5 Method 'unnamed' returns a value without side effects, so it must be annotated with '@CheckReturnValue' or '@CheckResult'.",
						"9:21 Return type of method 'unnamed' must be annotated as non-null or nullable.",
						"13:12 Field 'name' must be annotated as non-null or nullable.",
						"15:38 Parameter 'name' of constructor 'InputTestCodeAnnotationsPipeline' must be annotated as non-null or nullable.",
						"19:15 Parameter 'values' of method 'count' must be annotated as non-null or nullable.",
						"23:5 Method 'orDefault' returns a value without side effects, so it must be annotated with '@CheckReturnValue' or '@CheckResult'.",
						"23:12 Return type of method 'orDefault' must be annotated as non-null or nullable.",
						"23:22 Parameter 'value' of method 'orDefault' must be annotated as non-null or nullable.",
						"23:36 Parameter 'fallback' of method 'orDefault' must be annotated as non-null or nullable.",
						"30:15 Parameter 's' of method 'test' must be annotated as non-null or nullable.",
						"32:5 Method 'twice' returns a value without side effects, so it must be annotated with '@CheckReturnValue' or '@CheckResult'."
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

	/** Inline because {@code String text = null;} fails the fixture lint (ExplicitInitialization). */
	/** A found family's on-demand import spells its names, so another family's on-demand import beside it leaves them ambiguous. */
	@Test
	public void testDiscoveredFamilyOnDemandBesideAnotherIsAmbiguous() throws Exception {
		final var root = parseText("import com.example.nullness.*;\nimport androidx.annotation.*;\n\nclass A {\n\tvoid use(String a) {}\n}");
		final var loadable = Set.of("com.example.nullness.NonNull", "com.example.nullness.Nullable", "androidx.annotation.NonNull");
		final var facts = TestCodeAnnotationsCheck.factsOf(root, loadable::contains, usageOf("com.example.nullness=1"));
		assertEquals(
				new AnnotationChoice("NonNull", null, Refusal.NAME_TAKEN),
				TestCodeAnnotationsCheck.missingNullness(methodOf(root, "use"), parameterOf(root, "use"), facts).annotation()
		);
	}

	@Test
	public void testFieldInitializedToNullIsNullable() throws Exception {
		final var root = JavaParser.parseFileText(
				new FileText(new File("A.java"), List.of("class A {", "\tString text = null;", "}")),
				JavaParser.Options.WITHOUT_COMMENTS
		);
		final var field = AstQuery.collectMatching(root, ast -> ast.getType() == TokenTypes.VARIABLE_DEF).getFirst();
		assertEquals(
				new AnnotationChoice("Nullable", "javax.annotation.Nullable", null),
				TestCodeAnnotationsCheck.missingFieldNullness(field, TestCodeAnnotationsCheck.factsOf(root, null)).annotation()
		);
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

	/**
	 * A file importing no family writes from the one its source root uses most among those that
	 * load; when the root uses none of them, from the one the IDE is set to write, when both its
	 * annotations load as nullness annotations the check reads (a family the check does not know or
	 * one mixing two packages included), over the fixed order. Committed code outweighs one machine's
	 * setting.
	 */
	@CsvSource({
			ALL_FAMILIES + " javax.annotation.Nullable javax.annotation.CheckReturnValue, '', javax.annotation.Nonnull, javax.annotation.Nullable, Nonnull, javax.annotation.Nonnull, CheckReturnValue, javax.annotation.CheckReturnValue",
			ALL_FAMILIES + " androidx.annotation.CheckResult, '', javax.annotation.Nonnull, javax.annotation.Nullable, NonNull, androidx.annotation.NonNull, CheckResult, androidx.annotation.CheckResult",
			"javax.annotation.Nonnull com.example.ide.NonNull com.example.ide.Nullable com.example.ide.CheckResult, '', com.example.ide.NonNull, com.example.ide.Nullable, NonNull, com.example.ide.NonNull, CheckResult, com.example.ide.CheckResult",
			ALL_FAMILIES + " javax.annotation.Nullable, '', org.jetbrains.annotations.NotNull, javax.annotation.Nullable, NotNull, org.jetbrains.annotations.NotNull, CheckReturnValue, org.jetbrains.annotations.CheckReturnValue",
			"javax.annotation.Nonnull javax.annotation.CheckReturnValue com.example.ide.NonNullDecl com.example.ide.Nullable, '', com.example.ide.NonNullDecl, com.example.ide.Nullable, Nonnull, javax.annotation.Nonnull, CheckReturnValue, javax.annotation.CheckReturnValue",
			ALL_FAMILIES + " androidx.annotation.Nullable javax.annotation.CheckReturnValue, javax.annotation=1, androidx.annotation.NonNull, androidx.annotation.Nullable, Nonnull, javax.annotation.Nonnull, CheckReturnValue, javax.annotation.CheckReturnValue",
			ALL_FAMILIES + " javax.annotation.Nullable javax.annotation.CheckReturnValue, com.example.unloaded.NonNull=3, javax.annotation.Nonnull, javax.annotation.Nullable, Nonnull, javax.annotation.Nonnull, CheckReturnValue, javax.annotation.CheckReturnValue",
			ALL_FAMILIES + " org.jetbrains.annotations.Nullable androidx.annotation.CheckResult, androidx.annotation=2 javax.annotation=2,org.jetbrains.annotations.NotNull, org.jetbrains.annotations.Nullable, NonNull, androidx.annotation.NonNull, CheckResult, androidx.annotation.CheckResult",
			ALL_FAMILIES + " androidx.annotation.Nullable com.example.nullness.NonNull com.example.nullness.Nullable javax.annotation.CheckReturnValue, com.example.nullness.NonNull=2, androidx.annotation.NonNull, androidx.annotation.Nullable, NonNull, com.example.nullness.NonNull, CheckReturnValue, javax.annotation.CheckReturnValue"
	})
	@ParameterizedTest
	public void testIdeFamilyOnlyWhenTheRootUsesNone(
			@Nonnull String loadable,
			@Nonnull String usage,
			@Nonnull String ideNotNull,
			@Nonnull String ideNullable,
			@Nonnull String nullnessName,
			@Nonnull String nullnessImport,
			@Nonnull String checkReturnValueName,
			@Nonnull String checkReturnValueImport
	) throws Exception {
		final var root = parseSlice("check_return_value_and_nullness_generic");
		final var facts = TestCodeAnnotationsCheck.factsOf(
				root,
				Set.of(loadable.split(" "))::contains,
				usageOf(usage, new IdeNullnessDefaults(ideNotNull, ideNullable))
		);
		final var method = methodOf(root, "id");
		assertEquals(new AnnotationChoice(nullnessName, nullnessImport, null), TestCodeAnnotationsCheck.missingNullness(method, parameterOf(root, "id"), facts).annotation());
		assertEquals(new AnnotationChoice(checkReturnValueName, checkReturnValueImport, null), TestCodeAnnotationsCheck.missingCheckReturnValue(method, facts).annotation());
	}

	@Test
	public void testIdeFamilyYieldsToTheImportedFamily() throws Exception {
		final var root = parseText("import javax.annotation.Nonnull;\n\nclass A {\n\tvoid use(@Nonnull String a, String b) {}\n}");
		final var facts = TestCodeAnnotationsCheck.factsOf(
				root,
				Set.of((ALL_FAMILIES + " androidx.annotation.Nullable").split(" "))::contains,
				usageOf("", new IdeNullnessDefaults("androidx.annotation.NonNull", "androidx.annotation.Nullable"))
		);
		final var use = methodOf(root, "use");
		assertEquals(
				new AnnotationChoice("Nonnull", null, null),
				TestCodeAnnotationsCheck.missingNullness(use, use.findFirstToken(TokenTypes.PARAMETERS).getLastChild(), facts).annotation()
		);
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
		final var root = parseSlice("check_return_value_jetbrains_family");
		final var facts = TestCodeAnnotationsCheck.factsOf(root, Set.of(loadable.split(" "))::contains, SourceRootImports.NONE);
		assertEquals(
				new AnnotationChoice("CheckReturnValue", importToAdd, refusal),
				TestCodeAnnotationsCheck.missingCheckReturnValue(methodOf(root, "echo"), facts).annotation()
		);
	}

	@Test
	public void testLocatorFindsParameterWhenSourcesAreLiteral() throws Exception {
		final var root = parse(PIPELINE);
		final var parameter = parameterOf(root, "count");
		assertNotNull(TestCodeAnnotationsCheck.missingAt(root, AstQuery.firstLine(parameter) - 1, AstQuery.firstColumn(parameter), null));
	}

	@Test
	public void testLocatorFindsParameterWhenTheSourceIsAConstant() throws Exception {
		final var root = parse(CONSTANT_SOURCE);
		final var parameter = parameterOf(root, "use");
		assertNotNull(TestCodeAnnotationsCheck.missingAt(root, AstQuery.firstLine(parameter) - 1, AstQuery.firstColumn(parameter), null));
	}

	@Test
	public void testLocatorReportsFieldBesideAnUnreadSource() throws Exception {
		final var root = parseText(UNREAD_SOURCE);
		final var field = AstQuery.collectMatching(root, ast -> ast.getType() == TokenTypes.VARIABLE_DEF).getFirst();
		final var name = field.findFirstToken(TokenTypes.IDENT);
		assertNotNull(TestCodeAnnotationsCheck.missingAt(root, name.getLineNo() - 1, name.getColumnNo(), null));
	}

	@Test
	public void testLocatorSilentOnAnUnreadSourceCandidate() throws Exception {
		final var root = parseText(UNREAD_SOURCE);
		final var method = methodOf(root, "other");
		final var name = method.findFirstToken(TokenTypes.IDENT);
		assertNull(TestCodeAnnotationsCheck.missingAt(root, AstQuery.firstLine(method) - 1, AstQuery.firstColumn(method), null));
		assertNull(TestCodeAnnotationsCheck.missingAt(root, name.getLineNo() - 1, name.getColumnNo(), null));
	}

	/**
	 * Lombok's {@code NonNull} has no {@code Nullable} beside it, so it is never a family, however
	 * much the root imports it; a file importing it cannot spell another family's {@code NonNull}.
	 */
	@Test
	public void testLombokIsNeverAFamily() throws Exception {
		final var loadable = Set.of("lombok.NonNull", "androidx.annotation.NonNull", "androidx.annotation.Nullable");
		final var usage = usageOf("lombok.NonNull=5");
		final var generic = parseSlice("check_return_value_and_nullness_generic");
		assertEquals(
				new AnnotationChoice("NonNull", "androidx.annotation.NonNull", null),
				TestCodeAnnotationsCheck.missingNullness(methodOf(generic, "id"), parameterOf(generic, "id"), TestCodeAnnotationsCheck.factsOf(generic, loadable::contains, usage)).annotation()
		);
		final var lombok = parseText("import lombok.NonNull;\n\nclass A {\n\tvoid use(String a) {}\n}");
		assertEquals(
				new AnnotationChoice("NonNull", null, Refusal.NAME_TAKEN),
				TestCodeAnnotationsCheck.missingNullness(methodOf(lombok, "use"), parameterOf(lombok, "use"), TestCodeAnnotationsCheck.factsOf(lombok, loadable::contains, usage)).annotation()
		);
	}

	@Test
	public void testMethodSourceValuePairConcatenationNamesItsProvider() throws Exception {
		assertEquals(
				List.of(
						"6:5 Method 'second' returns a value without side effects, so it must be annotated with '@CheckReturnValue' or '@CheckResult'.",
						"6:21 Return type of method 'second' must be annotated as non-null or nullable.",
						"10:5 Method 'unlisted' returns a value without side effects, so it must be annotated with '@CheckReturnValue' or '@CheckResult'.",
						"10:21 Return type of method 'unlisted' must be annotated as non-null or nullable."
				),
				reported(sourcedBy("\"fir\" + \"st\""))
		);
	}

	/** {@code "\163econd"} is {@code "second"}, but the check does not decode escapes, so it reads nothing. */
	@Test
	public void testMethodSourceValuePairEscapedLiteralIsUnread() throws Exception {
		assertEquals(List.of(), reported(sourcedBy("\"\\163econd\"")));
	}

	@Test
	public void testMethodSourceValuePairNamesItsProvider() throws Exception {
		assertEquals(
				List.of(
						"6:5 Method 'second' returns a value without side effects, so it must be annotated with '@CheckReturnValue' or '@CheckResult'.",
						"6:21 Return type of method 'second' must be annotated as non-null or nullable.",
						"10:5 Method 'unlisted' returns a value without side effects, so it must be annotated with '@CheckReturnValue' or '@CheckResult'.",
						"10:21 Return type of method 'unlisted' must be annotated as non-null or nullable."
				),
				reported(sourcedBy("\"first\""))
		);
	}

	@Test
	public void testMethodSourceValuePairNamesItsProviders() throws Exception {
		assertEquals(
				List.of(
						"10:5 Method 'unlisted' returns a value without side effects, so it must be annotated with '@CheckReturnValue' or '@CheckResult'.",
						"10:21 Return type of method 'unlisted' must be annotated as non-null or nullable."
				),
				reported(sourcedBy("{\"first\", \"second\"}"))
		);
	}

	/** Every helper {@code sourcedBy} declares returns a value, so an unread source may name any of them. */
	@Test
	public void testMethodSourceValuePairUnreadSilencesItsCandidates() throws Exception {
		assertEquals(List.of(), reported(sourcedBy("PROVIDER")));
	}

	/**
	 * A file importing no family with none loading has nothing to write from, so nothing is reported,
	 * whatever its source root imports, and a family's other role loading does not count.
	 */
	@CsvSource({
			"'', ''",
			"'', androidx.annotation=3",
			"androidx.annotation.Nullable, ''",
			"'', com.example.nullness.NonNull=3",
			"com.example.nullness.NonNull, com.example.nullness.NonNull=3",
			"com.example.nullness.Nullable, com.example.nullness=3"
	})
	@ParameterizedTest
	public void testNoLoadingFamilyLeavesTheFileQuiet(@Nonnull String loadable, @Nonnull String usage) throws Exception {
		final var root = parseSlice("check_return_value_and_nullness_generic");
		assertNull(TestCodeAnnotationsCheck.factsOf(root, Set.of(loadable.split(" "))::contains, usageOf(usage)));
	}

	/** A nullness annotation spelled on a qualified type or by its own qualified name still counts, and so does a qualified {@code @Test}. */
	@Test
	public void testQualifiedSpellingsCount() throws Exception {
		assertEquals(
				List.of(
						"6:22 Parameter 's' of method 'unannotated' must be annotated as non-null or nullable.",
						"17:12 Field 'unannotatedField' must be annotated as non-null or nullable."
				),
				reported("""
						class A {
							void qualifiedAnnotation(@javax.annotation.Nonnull String s) {}

							void qualifiedType(java.lang.@Nonnull String s) {}

							void unannotated(String s) {}

							@org.junit.jupiter.api.Test
							int test(String s) {
								return 1;
							}

							@javax.annotation.Nonnull
							String qualifiedAnnotationField;

							java.lang.@Nonnull String qualifiedTypeField;
							String unannotatedField;

							@javax.annotation.Nonnull
							abstract String qualifiedAnnotationReturn();

							abstract java.lang.@Nonnull String qualifiedTypeReturn();
						}""")
		);
	}

	/** Inline because an accessor without {@code @Override} fails the fixture lint (MissingOverrideOnRecordAccessor). */
	@Test
	public void testRecordAccessorWithoutOverrideReportsItsReturn() throws Exception {
		assertEquals(
				List.of("3:19 Return type of method 'name' must be annotated as non-null or nullable."),
				reported("""
						record R(@Nonnull String name) {
							@CheckReturnValue
							public String name() {
								return name;
							}
						}""")
		);
	}
}