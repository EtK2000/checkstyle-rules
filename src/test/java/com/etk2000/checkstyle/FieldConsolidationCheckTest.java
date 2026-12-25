package com.etk2000.checkstyle;

import static com.etk2000.checkstyle.ScalingAssertions.assertScalesLinearly;
import static java.util.Objects.requireNonNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etk2000.checkstyle.FieldInitializers.Kind;
import com.etk2000.checkstyle.ast.AstText;
import com.etk2000.checkstyle.ast.DocComments;
import com.puppycrawl.tools.checkstyle.JavaParser;
import com.puppycrawl.tools.checkstyle.api.AbstractCheck;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.FileText;
import com.puppycrawl.tools.checkstyle.api.SeverityLevel;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Isolated;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.stream.Stream;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

@Isolated
public class FieldConsolidationCheckTest {
	record Field(boolean isStatic, @Nonnull Kind kind) {}

	private static final List<String> SPLIT_DECLARATOR = List.of(
			"class InputFieldConsolidationSplitDeclarator {",
			"\tint beta",
			"\t\t\t=",
			"\t\t\t5;",
			"}"
	);
	/** The sibling check each topic's fixtures are cross-checked with, the two partitioning the same fields. */
	private static final Map<String, Class<? extends AbstractCheck>> CROSS_CHECKS = Map.of(
			"fieldconsolidation", FieldSortingCheck.class,
			"fieldsorting", FieldConsolidationCheck.class
	);
	private static final Map<Kind, String> INITIALIZERS =
			Map.of(Kind.INERT, "", Kind.LITERAL, " = 1", Kind.RUNS_CODE, " = g()");
	private static final Path INPUTS_ROOT = Path.of("src/test/resources/com/etk2000/checkstyle/inputs");
	private static final String SNAPSHOT_EXTENSION = ".events";

	/**
	 * A chain of {@code depth} nested annotations, {@code @W(@W(...@W))}. Built here because a
	 * self-typed annotation element is cyclic in javac, so the only compiling form of the chain needs
	 * {@code depth} distinct annotation types.
	 */
	@CheckReturnValue
	@Nonnull
	public static String annotationChain(int depth) {
		return "@W(".repeat(depth - 1) + "@W" + ")".repeat(depth - 1);
	}

	/** Every fixture of each {@link #CROSS_CHECKS} topic, with the sibling check that runs on it. */
	@Nonnull
	private static Stream<Arguments> crossCheckFixtures() throws Exception {
		final var fixtures = new ArrayList<Arguments>();
		for (var topic : new TreeSet<>(CROSS_CHECKS.keySet())) {
			for (var fixture : TestResources.topicFixtures(topic))
				fixtures.add(Arguments.of(fixture, CROSS_CHECKS.get(topic)));
		}
		return fixtures.stream();
	}

	/**
	 * True when a field of {@code end}'s group sits between the first of {@code run} and
	 * {@code end}, outside the run, and is {@linkplain FieldInitializers#pinned pinned} to it.
	 */
	@CheckReturnValue
	private static boolean crossesPin(@Nonnull List<Field> fields, @Nonnull List<Integer> run, int end) {
		for (var between = run.getFirst() + 1; between < end; ++between) {
			final var other = fields.get(between);
			if (!run.contains(between) && other.isStatic() == fields.get(end).isStatic()
					&& FieldInitializers.pinned(fields.get(end).kind(), other.kind()))
				return true;
		}
		return false;
	}

	/** Every sequence of three or four fields, each static or not and of every {@link Kind}. */
	@Nonnull
	private static Stream<List<Field>> fieldSequences() {
		final var choices = new ArrayList<Field>();
		final var kinds = Kind.values();
		for (var isStatic : List.of(false, true)) {
			for (var kind : kinds)
				choices.add(new Field(isStatic, kind));
		}
		var sequences = List.of(List.<Field>of());
		final var lengthsThreeAndFour = new ArrayList<List<Field>>();
		for (var length = 1; length <= 4; ++length) {
			final var longer = new ArrayList<List<Field>>();
			for (var sequence : sequences) {
				for (var choice : choices) {
					final var next = new ArrayList<>(sequence);
					next.add(choice);
					longer.add(next);
				}
			}
			sequences = longer;
			if (length >= 3)
				lengthsThreeAndFour.addAll(sequences);
		}
		return lengthsThreeAndFour.stream();
	}

	@CheckReturnValue
	@Nonnull
	private static DetailAST firstField(@Nonnull List<String> source) throws Exception {
		final var root = JavaParser.parseFileText(
				new FileText(new File("InputFieldConsolidationDeclarator.java"), source),
				JavaParser.Options.WITHOUT_COMMENTS
		);
		return requireNonNull(
				root.findFirstToken(TokenTypes.CLASS_DEF).findFirstToken(TokenTypes.OBJBLOCK).findFirstToken(
						TokenTypes.VARIABLE_DEF
				)
		);
	}

	/**
	 * The runs, by the indexes of their fields, that {@link FieldConsolidationCheck#runs} finds among
	 * {@code fields} by the pairwise rule: a field joins the run open for its group unless that
	 * would move it past a field it is {@linkplain #crossesPin pinned} to.
	 */
	@CheckReturnValue
	@Nonnull
	private static List<List<Integer>> pairwiseRuns(@Nonnull List<Field> fields) {
		final var open = new HashMap<Boolean, List<Integer>>();
		final var runs = new ArrayList<List<Integer>>();
		for (var end = 0; end < fields.size(); ++end) {
			final var run = open.get(fields.get(end).isStatic());
			if (run == null || crossesPin(fields, run, end)) {
				final var started = new ArrayList<>(List.of(end));
				open.put(fields.get(end).isStatic(), started);
				runs.add(started);
			}
			else
				run.add(end);
		}
		runs.removeIf(run -> run.size() < 2);
		return runs;
	}

	/** Where the events {@code check} reports on {@code fixture} are recorded: beside it, named after both. */
	@CheckReturnValue
	@Nonnull
	private static Path snapshotOf(@Nonnull String fixture, @Nonnull Class<? extends AbstractCheck> check) {
		final var base = fixture.substring(0, fixture.length() - ".java".length());
		return INPUTS_ROOT.resolve(base + "." + BaseCheckTest.deriveTopic(check) + SNAPSHOT_EXTENSION);
	}

	@Test
	public void testCommentsDoNotLeakBetweenFiles() throws Exception {
		// the first file's directive ends where the second file's plain comment does, right above its
		// first field, and the first file's two fields make the check read its comments, so the second
		// file's pair is only reported when each file reads its own
		final var events = BaseCheckTest.runCheckOnFiles(
				FieldConsolidationCheck.class,
				"fieldconsolidation/InputFieldConsolidationCommentsResetA.java",
				"fieldconsolidation/InputFieldConsolidationCommentsResetB.java"
		);
		assertEquals(1, events.size(), "expected only the second file's violation, got " + events);
		final var event = events.getFirst();
		assertTrue(event.getFileName().endsWith("InputFieldConsolidationCommentsResetB.java"), event.getFileName());
		assertEquals(6, event.getLine());
		assertEquals(SeverityLevel.ERROR, event.getSeverityLevel());
		assertEquals("Fields 'beta' and 'alpha' (type 'int') must be declared on one line.", event.getMessage());
	}

	/**
	 * The sibling check's exact events on each fixture, compared with the snapshot recorded beside it.
	 * The two topics' lint suppresses each check on the other's fixtures, so only this sees a leak.
	 * {@code ./gradlew test --tests FieldConsolidationCheckTest -PupdateSnapshots} rewrites the
	 * snapshots instead, for a change that is meant to move them.
	 */
	@MethodSource("crossCheckFixtures")
	@ParameterizedTest(name = "{0}")
	public void testCrossCheckMatchesTheSnapshot(
			@Nonnull String fixture, @Nonnull Class<? extends AbstractCheck> check
	) throws Exception {
		final var actual = BaseCheckTest.eventSummaries(BaseCheckTest.runCheck(check, fixture));
		final var snapshot = snapshotOf(fixture, check);
		if (Boolean.getBoolean("updateSnapshots")) {
			Files.writeString(snapshot, String.join("\n", actual));
			return;
		}
		assertTrue(Files.exists(snapshot), "no snapshot at " + snapshot + "; record it with -PupdateSnapshots");
		assertEquals(Files.readString(snapshot), String.join("\n", actual));
	}

	@Test
	public void testCrossCheckSnapshotsAllHaveAFixture() throws Exception {
		for (var topic : CROSS_CHECKS.keySet()) {
			try (var files = Files.list(INPUTS_ROOT.resolve(topic))) {
				final var orphans = files.map(Path::toString)
						.filter(name -> name.endsWith(SNAPSHOT_EXTENSION))
						.filter(name ->
								!Files.exists(
										Path.of(
												name.substring(
														0,
														name.lastIndexOf(
																'.', name.length() - SNAPSHOT_EXTENSION.length() - 1
														)
												) + ".java"
										)
								)
						)
						.toList();
				assertEquals(List.of(), orphans);
			}
		}
	}

	@Test
	public void testDocCommentsDoNotLeakBetweenFiles() throws Exception {
		// the first file's class Javadoc sits where the second file's first field starts its line, and
		// the first file's two fields make the check read its doc comments, so the second file's pair
		// is only reported when each file reads its own
		final var events = BaseCheckTest.runCheckOnFiles(
				FieldConsolidationCheck.class,
				"fieldconsolidation/InputFieldConsolidationDocResetA.java",
				"fieldconsolidation/InputFieldConsolidationDocResetB.java"
		);
		assertEquals(1, events.size(), "expected only the second file's violation, got " + events);
		final var event = events.getFirst();
		assertTrue(event.getFileName().endsWith("InputFieldConsolidationDocResetB.java"), event.getFileName());
		assertEquals(5, event.getLine());
		assertEquals(SeverityLevel.ERROR, event.getSeverityLevel());
		assertEquals("Fields 'beta' and 'alpha' (type 'int') must be declared on one line.", event.getMessage());
	}

	@Test
	public void testFileLinesDoNotLeakBetweenFiles() throws Exception {
		// the second file's initializer sits past the first file's last line, so it only reads as
		// short when each file's lines are read afresh
		final var events = BaseCheckTest.runCheckOnFiles(
				FieldConsolidationCheck.class,
				"fieldconsolidation/InputFieldConsolidationLinesResetA.java",
				"fieldconsolidation/InputFieldConsolidationLinesResetB.java"
		);
		assertEquals(1, events.size(), "expected only the second file's violation, got " + events);
		final var event = events.getFirst();
		assertTrue(event.getFileName().endsWith("InputFieldConsolidationLinesResetB.java"), event.getFileName());
		assertEquals(6, event.getLine());
		assertEquals(SeverityLevel.ERROR, event.getSeverityLevel());
		assertEquals("Fields 'beta' and 'alpha' (type 'int') must be declared on one line.", event.getMessage());
	}

	@Test
	public void testInterfaceImplicitAndExplicitModifiersNotMerged() throws Exception {
		// inline because RedundantModifier rejects the explicit modifiers in a lint-checked slice
		final var source = """
				interface InputFieldConsolidationCleanImplicitModifiers {
					int ALPHA = 1;
					public static final int BETA = 2;
				}
				""";
		assertEquals(List.of(), BaseCheckTest.runCheckInline(FieldConsolidationCheck.class, source));
	}

	/**
	 * A modifier annotation chain {@link AstText#MAX_ANNOTATION_DEPTH} deep still tells two
	 * declarations apart, so they merge; one level deeper it does not, so nothing is reported.
	 */
	@CsvSource({"0, true", "1, false"})
	@ParameterizedTest
	public void testModifierAnnotationChainAtTheDepthCap(int pastCap, boolean reported) throws Exception {
		final var chain = annotationChain(AstText.MAX_ANNOTATION_DEPTH + pastCap);
		final var source = String.join(
				"\n",
				"class InputFieldConsolidationDepthCap {",
				"\t" + chain,
				"\tint alpha;",
				"\t" + chain,
				"\tint beta;",
				"}"
		);
		final var expected = reported
				? List.of("5: Fields 'beta' and 'alpha' (type 'int') must be declared on one line.")
				: List.<String>of();
		assertEquals(
				expected,
				BaseCheckTest.runCheckInline(FieldConsolidationCheck.class, source).stream().map(event ->
						event.getLine() + ": " + event.getMessage()
				).toList()
		);
	}

	@Test
	public void testOneLineInitializerOnOneLineWithLinesOutOfStep() throws Exception {
		final var source = List.of("class InputFieldConsolidationDeclarator {", "\tint beta = 5;", "}");
		final var declarator = firstField(source);
		assertEquals("5", FieldConsolidationCheck.oneLineInitializer(new LineColumns(source), declarator));
		assertNull(
				FieldConsolidationCheck.oneLineInitializer(
						new LineColumns(List.of(source.getFirst(), "\tint beta = ", source.getLast())), declarator
				)
		);
	}

	/**
	 * Lines out of step with the parse (here one of them shorter than the column of the name, of
	 * the {@code =} or of the {@code ;} on it) leave that token at no position, which reads as no
	 * one-line initializer rather than one sliced from the line's start ({@code x 5}).
	 */
	@CsvSource(value = {
			"-1, , 5",
			"1, abc, NULL",
			"2, x, NULL",
			"3, x, NULL"
	}, nullValues = "NULL")
	@ParameterizedTest
	public void testOneLineInitializerWithLinesOutOfStep(
			int replaced, @Nonnull String replacement, @Nonnull String expected
	) throws Exception {
		final var declarator = firstField(SPLIT_DECLARATOR);
		final var lines = new ArrayList<>(SPLIT_DECLARATOR);
		if (replaced >= 0)
			lines.set(replaced, replacement);
		assertEquals(expected, FieldConsolidationCheck.oneLineInitializer(new LineColumns(lines), declarator));
	}

	/** Only the runs are timed: checkstyle's own parse of so long a class grows about four times per doubling. */
	@Test
	public void testRunHoldingARunnerScalesLinearly() throws Exception {
		assertScalesLinearly(
				500,
				4000,
				size -> {
					final var lines = new ArrayList<>(List.of("class T {", "\tint f0 = 0;", "\tint f1 = g();"));
					for (var i = 2; i < size; ++i)
						lines.add("\tint f" + i + " = " + i + ";");
					lines.add("}");
					return Map.entry(
							lines,
							JavaParser.parseFileText(
									new FileText(new File("T.java"), lines), JavaParser.Options.WITHOUT_COMMENTS
							)
					);
				},
				(size, parsed) -> {
					final var root = parsed.getValue();
					final var docs = new DocComments(DocComments.tokenPositions(root), new TreeSet<>());
					final var objBlock = root.findFirstToken(TokenTypes.CLASS_DEF).findFirstToken(TokenTypes.OBJBLOCK);
					final var start = System.nanoTime();
					assertEquals(
							size,
							FieldConsolidationCheck.runs(
									objBlock, new LineColumns(parsed.getKey()), () -> docs, List::of
							).getFirst().size()
					);
					return System.nanoTime() - start;
				}
		);
	}

	@MethodSource("fieldSequences")
	@ParameterizedTest
	public void testRunsMatchThePairwisePins(@Nonnull List<Field> fields) throws Exception {
		final var lines = new ArrayList<>(List.of("class T {"));
		for (var i = 0; i < fields.size(); ++i) {
			lines.add(
					"\t" + (fields.get(i).isStatic() ? "static " : "") + "int x" + i
							+ INITIALIZERS.get(fields.get(i).kind()) + ";"
			);
		}
		lines.add("}");
		final var root =
				JavaParser.parseFileText(new FileText(new File("T.java"), lines), JavaParser.Options.WITHOUT_COMMENTS);
		final var docs = new DocComments(DocComments.tokenPositions(root), new TreeSet<>());
		final var objBlock = root.findFirstToken(TokenTypes.CLASS_DEF).findFirstToken(TokenTypes.OBJBLOCK);
		final var runs = new ArrayList<List<Integer>>();
		for (var run : FieldConsolidationCheck.runs(objBlock, new LineColumns(lines), () -> docs, List::of)) {
			final var indexes = new ArrayList<Integer>();
			for (var declaration : run) {
				indexes.add(
						Integer.parseInt(declaration.getFirst().findFirstToken(TokenTypes.IDENT).getText().substring(1))
				);
			}
			runs.add(indexes);
		}
		assertEquals(pairwiseRuns(fields), runs);
	}

	/** The type-use form of {@link #testModifierAnnotationChainAtTheDepthCap}: the chain sits in the type's argument. */
	@CsvSource({"0, true", "1, false"})
	@ParameterizedTest
	public void testTypeUseAnnotationChainAtTheDepthCap(int pastCap, boolean reported) throws Exception {
		final var depth = AstText.MAX_ANNOTATION_DEPTH + pastCap;
		final var chain = annotationChain(depth);
		final var source = String.join(
				"\n",
				"class InputFieldConsolidationDepthCap {",
				"\tList<" + chain + " String> alpha;",
				"\tList<" + chain + " String> beta;",
				"}"
		);
		final var type = "List<" + "@W(value=".repeat(depth - 1) + "@W" + ")".repeat(depth - 1) + " String>";
		final var expected = reported
				? List.of("3: Fields 'beta' and 'alpha' (type '" + type + "') must be declared on one line.")
				: List.<String>of();
		assertEquals(
				expected,
				BaseCheckTest.runCheckInline(FieldConsolidationCheck.class, source).stream().map(event ->
						event.getLine() + ": " + event.getMessage()
				).toList()
		);
	}
}