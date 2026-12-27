package com.etk2000.checkstyle;

import static com.etk2000.checkstyle.ScalingAssertions.assertScalesLinearly;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etk2000.checkstyle.work.WorkCounter;
import com.puppycrawl.tools.checkstyle.JavaParser;
import com.puppycrawl.tools.checkstyle.JavaParser.Options;
import com.puppycrawl.tools.checkstyle.api.AbstractCheck;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.FileText;
import com.puppycrawl.tools.checkstyle.api.SeverityLevel;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.Timeout.ThreadMode;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * A chain whose every link reads the one before it twice proves its type in work linear in its
 * length only while {@link ProvenTypes#keyOf} reads each node once; read once per path, the last
 * link costs two to the power of the chain's length. The assertion rule's per-call reads stay
 * linear too, in a class with as many methods as it has calls.
 */
public class ProvenTypesScalingTest {
	private static final int CALLS_LARGEST = 1024, CALLS_SMALLEST = 128, DEADLINE_LINKS = 48, LARGEST = 64,
			NESTED_LARGEST = 256, NESTED_SMALLEST = 32, NESTING_DEPTH = 24, SMALLEST = 8;
	/** The line {@link #assertions} writes its first call on, and how many lines each method after it adds. */
	private static final int FIRST_CALL_LINE = 10, LINES_PER_METHOD = 3;
	private static final String ASSERT_NULL_MESSAGE =
			"Use 'assertNull' instead of 'assertEquals' with a 'null' literal.";
	private static final String ASSERT_TRUE_MESSAGE =
			"Use 'assertTrue' instead of 'assertEquals' with a 'true' literal.";
	private static final String EMPTY_STRING_CONCAT_MESSAGE =
			"Use 'String.valueOf(...)' instead of concatenating with the empty string.";
	private static final String VAR_MESSAGE = "Local variable must use 'var' instead of an explicit type.";

	/** The receiver an assertion call is written with: the imported class, or none through its static import. */
	@Nonnull
	private static Stream<Arguments> assertionReceivers() {
		return Stream.of(Arguments.of("Assertions."), Arguments.of(""));
	}

	/**
	 * A class with a helper {@code a()}, then {@code methods} methods whose body is {@code call}. Past
	 * about two thousand members Checkstyle's own parse of the class body stops being linear, so the
	 * sizes stay below that.
	 */
	@CheckReturnValue
	@Nonnull
	private static String assertions(int methods, @Nonnull String call) {
		final var source = new StringBuilder(
				"import static org.junit.jupiter.api.Assertions.assertEquals;\n\nimport org.junit.jupiter.api.Assertions;\n\nclass P {\nObject a() {\nreturn null;\n}\n"
		);
		for (var i = 0; i < methods; ++i)
			source.append("void m").append(i).append("(Object x) {\n").append(call).append("\n}\n");
		return source.append("}\n").toString();
	}

	/**
	 * A method whose parameter {@code b0} is {@code boolean}, then {@code links} locals each reading
	 * the one before it through {@code link}, where {@code %s} stands for that one, and then
	 * {@code tail}, where {@code %s} stands for the last.
	 */
	@CheckReturnValue
	@Nonnull
	private static String chain(int links, @Nonnull String link, @Nonnull String tail) {
		final var source = new StringBuilder(
				"import static org.junit.jupiter.api.Assertions.assertEquals;\n\nclass P {\nboolean m(boolean b0, int k) {\n"
		);
		for (var i = 1; i <= links; ++i) {
			source.append("final var b").append(i).append(" = ").append(
					link.replace("%s", "b" + (i - 1))
			).append(";\n");
		}
		return source.append(tail.replace("%s", "b" + links)).append("\n}\n}\n").toString();
	}

	/**
	 * A class declaring {@code Marker}, then {@code depth} inner classes each nested in the one before
	 * and each written with {@code supertypes}, the innermost returning {@code "" + x} on line
	 * {@code depth + 4}.
	 */
	@CheckReturnValue
	@Nonnull
	private static String deeplyNested(int depth, @Nonnull String supertypes) {
		final var source = new StringBuilder("class P {\nstatic class Marker {}\n");
		for (var i = 1; i <= depth; ++i)
			source.append("abstract class C").append(i).append(' ').append(supertypes).append(" {\n");
		source.append("Object m(int x) {\nreturn \"\" + x;\n}\n");
		return source.append("}\n".repeat(depth + 1)).toString();
	}

	@CheckReturnValue
	@Nonnull
	private static List<DetailAST> firstReturn(@Nonnull DetailAST node) {
		for (var n = node; n != null; n = n.getNextSibling()) {
			if (n.getType() == TokenTypes.LITERAL_RETURN)
				return List.of(n.findFirstToken(TokenTypes.EXPR));

			final var deeper = n.getFirstChild() == null ? List.<DetailAST>of() : firstReturn(n.getFirstChild());
			if (!deeper.isEmpty())
				return deeper;
		}
		return List.of();
	}

	@Nonnull
	private static Stream<Arguments> nestedSupertypes() {
		return Stream.of(Arguments.of("implements Runnable"), Arguments.of("extends Object implements Runnable"));
	}

	@CheckReturnValue
	@Nonnull
	private static DetailAST parseSource(@Nonnull String source) throws Exception {
		final var sourceFile = File.createTempFile("proven-scaling", ".java");
		try {
			Files.writeString(sourceFile.toPath(), source);
			return JavaParser.parseFileText(
					new FileText(sourceFile, StandardCharsets.UTF_8.name()), Options.WITHOUT_COMMENTS
			);
		}
		finally {
			sourceFile.delete();
		}
	}

	/**
	 * One run of {@link PreferSpecificApiCheck} over {@link #assertions}, which must report each call
	 * on its own line as an error with {@code message}, or none when it is null.
	 */
	private static long reportsCalls(int methods, @Nonnull String call, @Nullable String message) throws Exception {
		final var source = assertions(methods, call);
		final var start = WorkCounter.count();
		final var events = BaseCheckTest.runCheckInline(PreferSpecificApiCheck.class, source);
		final var work = WorkCounter.count() - start;
		final var expected = new ArrayList<String>();
		for (var i = 0; message != null && i < methods; ++i)
			expected.add(FIRST_CALL_LINE + LINES_PER_METHOD * i + ":" + SeverityLevel.ERROR + ":" + message);
		assertEquals(
				expected,
				events.stream().map(event ->
						event.getLine() + ":" + event.getSeverityLevel() + ":" + event.getMessage()
				).toList()
		);
		return work;
	}

	/** One run of {@code check} over a {@link #chain} ending in {@code tail}, which it must report once. */
	private static long reportsTail(
			@Nonnull Class<? extends AbstractCheck> check,
			int links,
			@Nonnull String link,
			@Nonnull String tail,
			@Nonnull String message,
			@Nonnull SeverityLevel severity
	) throws Exception {
		final var source = chain(links, link, tail);
		final var start = WorkCounter.count();
		final var events = BaseCheckTest.runCheckInline(check, source);
		final var work = WorkCounter.count() - start;
		assertEquals(
				List.of(links + 5 + ":" + severity + ":" + message),
				events.stream().map(event ->
						event.getLine() + ":" + event.getSeverityLevel() + ":" + event.getMessage()
				).toList()
		);
		return work;
	}

	@Nonnull
	private static Stream<Arguments> shapes() {
		return Stream.of(
				Arguments.of("%s & %s"),
				Arguments.of("%s | %s"),
				Arguments.of("%s ^ %s"),
				Arguments.of("k > 0 ? %s : %s"),
				Arguments.of("switch (k) { case 0 -> %s; default -> %s; }")
		);
	}

	@MethodSource("shapes")
	@ParameterizedTest
	@Timeout(threadMode = ThreadMode.SEPARATE_THREAD, value = 10)
	public void testAssertionRuleOnADeepChainFinishes(@Nonnull String link) throws Exception {
		reportsTail(
				PreferSpecificApiCheck.class,
				DEADLINE_LINKS,
				link,
				"assertEquals(true, %s);\nreturn true;",
				ASSERT_TRUE_MESSAGE,
				SeverityLevel.ERROR
		);
	}

	@MethodSource("shapes")
	@ParameterizedTest
	@Scaling
	public void testAssertionRuleScalesLinearly(@Nonnull String link) throws Exception {
		assertScalesLinearly(
				SMALLEST,
				LARGEST,
				size -> size,
				(size, links) -> reportsTail(
						PreferSpecificApiCheck.class,
						links,
						link,
						"assertEquals(true, %s);\nreturn true;",
						ASSERT_TRUE_MESSAGE,
						SeverityLevel.ERROR
				)
		);
	}

	@MethodSource("assertionReceivers")
	@ParameterizedTest
	@Scaling
	public void testAssertionRuleScalesLinearlyAcrossLiteralFreeCalls(@Nonnull String receiver) throws Exception {
		assertScalesLinearly(
				CALLS_SMALLEST,
				CALLS_LARGEST,
				size -> size,
				(size, methods) -> reportsCalls(methods, receiver + "assertEquals(a(), x);", null)
		);
	}

	@MethodSource("assertionReceivers")
	@ParameterizedTest
	@Scaling
	public void testAssertionRuleScalesLinearlyAcrossReportedCalls(@Nonnull String receiver) throws Exception {
		assertScalesLinearly(
				CALLS_SMALLEST,
				CALLS_LARGEST,
				size -> size,
				(size, methods) -> reportsCalls(methods, receiver + "assertEquals(null, x);", ASSERT_NULL_MESSAGE)
		);
	}

	@MethodSource("nestedSupertypes")
	@ParameterizedTest
	@Timeout(threadMode = ThreadMode.SEPARATE_THREAD, value = 10)
	public void testJitInefficiencyOnDeeplyNestedClassesFinishes(@Nonnull String supertypes) throws Exception {
		final var events =
				BaseCheckTest.runCheckInline(JitInefficiencyCheck.class, deeplyNested(NESTING_DEPTH, supertypes));
		assertEquals(
				List.of(NESTING_DEPTH + 4 + ":" + SeverityLevel.ERROR + ":" + EMPTY_STRING_CONCAT_MESSAGE),
				events.stream().map(event ->
						event.getLine() + ":" + event.getSeverityLevel() + ":" + event.getMessage()
				).toList()
		);
	}

	@Scaling
	@Test
	public void testKeyOfAnOuterFieldFromTheInnermostOfNestedClassesScalesLinearly() throws Exception {
		assertScalesLinearly(
				NESTED_SMALLEST,
				NESTED_LARGEST,
				size -> parseSource(
						"class P {\nString x;\n" + "class C {\n".repeat(size) + "String m() {\nreturn x;\n}\n"
								+ "}\n".repeat(size + 1)
				),
				(size, root) -> {
					final var returned = firstReturn(root).getFirst();
					ProvenTypes.clearForRoot();
					final var start = WorkCounter.count();
					final var key = ProvenTypes.forRoot(root).keyOf(returned);
					final var work = WorkCounter.count() - start;
					assertEquals("java.lang.String", key);
					return work;
				}
		);
	}

	@MethodSource("shapes")
	@ParameterizedTest
	@Timeout(threadMode = ThreadMode.SEPARATE_THREAD, value = 10)
	public void testKeyOfOnADeepChainFinishes(@Nonnull String link) throws Exception {
		final var root = parseSource(chain(DEADLINE_LINKS, link, "return %s;"));
		assertEquals("boolean", ProvenTypes.forRoot(root).keyOf(firstReturn(root).getFirst()));
	}

	@MethodSource("shapes")
	@ParameterizedTest
	@Scaling
	public void testKeyOfScalesLinearly(@Nonnull String link) throws Exception {
		assertScalesLinearly(
				SMALLEST,
				LARGEST,
				size -> parseSource(chain(size, link, "return %s;")),
				(size, root) -> {
					final var returned = firstReturn(root).getFirst();
					ProvenTypes.clearForRoot();
					final var start = WorkCounter.count();
					final var key = ProvenTypes.freshForRoot(root).keyOf(returned);
					final var work = WorkCounter.count() - start;
					assertEquals("boolean", key);
					return work;
				}
		);
	}

	@MethodSource("shapes")
	@ParameterizedTest
	@Timeout(threadMode = ThreadMode.SEPARATE_THREAD, value = 10)
	public void testPreferVarOnADeepChainFinishes(@Nonnull String link) throws Exception {
		reportsTail(
				PreferVarCheck.class,
				DEADLINE_LINKS,
				link,
				"final boolean last = " + link + ";\nreturn last;",
				VAR_MESSAGE,
				SeverityLevel.ERROR
		);
	}

	@MethodSource("shapes")
	@ParameterizedTest
	@Scaling
	public void testPreferVarScalesLinearly(@Nonnull String link) throws Exception {
		assertScalesLinearly(
				SMALLEST,
				LARGEST,
				size -> size,
				(size, links) -> reportsTail(
						PreferVarCheck.class,
						links,
						link,
						"final boolean last = " + link + ";\nreturn last;",
						VAR_MESSAGE,
						SeverityLevel.ERROR
				)
		);
	}

	/**
	 * Asking for {@code Marker} walks every enclosing body's supertypes out to {@code P}, and asking
	 * for {@code String} walks them and finds nothing, so neither may read an outer body once per path
	 * to it.
	 */
	@MethodSource("nestedSupertypes")
	@ParameterizedTest
	@Timeout(threadMode = ThreadMode.SEPARATE_THREAD, value = 10)
	public void testShadowedAtOnDeeplyNestedClassesFinishes(@Nonnull String supertypes) throws Exception {
		final var plus = firstReturn(parseSource(deeplyNested(NESTING_DEPTH, supertypes))).getFirst().getFirstChild();
		ProvenTypes.clearForRoot();
		assertFalse(ProvenTypes.shadowedAt(plus, "String"));
		ProvenTypes.clearForRoot();
		assertTrue(ProvenTypes.shadowedAt(plus, "Marker"));
		ProvenTypes.clearForRoot();
	}
}