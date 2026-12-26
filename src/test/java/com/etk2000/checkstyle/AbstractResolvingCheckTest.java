package com.etk2000.checkstyle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.puppycrawl.tools.checkstyle.DetailAstImpl;
import com.puppycrawl.tools.checkstyle.api.AbstractCheck;
import com.puppycrawl.tools.checkstyle.api.AuditEvent;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class AbstractResolvingCheckTest {
	private static final class ScopeProbe extends AbstractResolvingCheck {
		private final List<Integer> scopedTokens = new ArrayList<>();

		@Nonnull
		private final int[] tokens;

		private int beginFileCalls;
		@Nullable
		private String resolvedInBeginFile, resolvedInFinishFile;

		private ScopeProbe(@Nonnull int... tokens) {
			this.tokens = tokens;
		}

		@Override
		protected void beginFile(@Nullable DetailAST rootAST) {
			++beginFileCalls;
			resolvedInBeginFile = resolve("List");
		}

		@Override
		protected void finishFile(@Nullable DetailAST rootAST) {
			resolvedInFinishFile = resolve("List");
		}

		@Nonnull
		@Override
		public int[] getDefaultTokens() {
			return tokens;
		}

		@Override
		protected void visitScopedToken(@Nonnull DetailAST ast) {
			scopedTokens.add(ast.getType());
		}
	}

	private static final int[] SCOPE_PROBE_TOKENS = {
			TokenTypes.IMPORT, TokenTypes.PACKAGE_DEF, TokenTypes.STATIC_IMPORT
	};

	@CheckReturnValue
	@Nonnull
	private static List<String> descriptors(@Nonnull List<AuditEvent> events) {
		final var out = new ArrayList<String>(events.size());
		for (var event : events) {
			out.add(
					event.getLine() + ":" + event.getColumn() + ":" + event.getSeverityLevel() + ":"
							+ event.getMessage()
			);
		}
		return out;
	}

	/**
	 * The left-leaning {@code DOT} tree checkstyle builds for a qualified name, so
	 * {@code FullIdent} reads it back as {@code fqcn}.
	 */
	@CheckReturnValue
	@Nonnull
	private static DetailAstImpl dotted(@Nonnull String fqcn) {
		final var parts = fqcn.split("\\.");
		var left = node(TokenTypes.IDENT, parts[0]);
		for (var i = 1; i < parts.length; ++i) {
			final var dot = node(TokenTypes.DOT, ".");
			dot.addChild(left);
			dot.addChild(node(TokenTypes.IDENT, parts[i]));
			left = dot;
		}
		return left;
	}

	@CheckReturnValue
	@Nonnull
	private static DetailAstImpl importNode(@Nonnull String fqcn) {
		final var imported = node(TokenTypes.IMPORT, "import");
		imported.addChild(dotted(fqcn));
		return imported;
	}

	@CheckReturnValue
	@Nonnull
	private static DetailAstImpl node(int type, @Nonnull String text) {
		final var built = new DetailAstImpl();
		built.setType(type);
		built.setText(text);
		return built;
	}

	@CheckReturnValue
	@Nonnull
	private static DetailAstImpl packageNode(@Nonnull String name) {
		final var declaration = node(TokenTypes.PACKAGE_DEF, "package");
		declaration.addChild(dotted(name));
		return declaration;
	}

	@CheckReturnValue
	@Nonnull
	private static Stream<Class<? extends AbstractCheck>> pureResolvingChecks() {
		return Stream.of(
				PreferBulkOperationCheck.class,
				PreferCollectionInterfaceCheck.class,
				PreferLambdaCheck.class,
				PreferLiteralSuffixCheck.class,
				PreferVarCheck.class,
				RedundantArrayCreationCheck.class,
				RedundantNumericSuffixCheck.class
		);
	}

	@CheckReturnValue
	@Nonnull
	private static Stream<Class<? extends AbstractCheck>> registeredResolvingChecks() throws Exception {
		final var found =
				RegisteredChecks.all().stream().filter(AbstractResolvingCheck.class::isAssignableFrom).toList();
		assertTrue(
				found.containsAll(List.of(
						PreferCollectionInterfaceCheck.class,
						PreferLambdaCheck.class,
						PreferSpecificApiCheck.class,
						PreferStandardCharsetsCheck.class,
						PreferVarCheck.class,
						RedundantArrayCreationCheck.class
				)),
				"module regex did not match the known resolving checks; matched " + found
		);
		return found.stream();
	}

	@CheckReturnValue
	@Nonnull
	private static DetailAstImpl unit(@Nonnull DetailAstImpl... children) {
		final var root = node(TokenTypes.COMPILATION_UNIT, "COMPILATION_UNIT");
		for (var child : children)
			root.addChild(child);
		return root;
	}

	@Test
	public void beginFileRunsForEveryTreeIncludingNullRoot() {
		final var probe = new ScopeProbe(SCOPE_PROBE_TOKENS);
		probe.beginTree(unit());
		probe.beginTree(null);
		assertEquals(2, probe.beginFileCalls);
	}

	@Test
	public void childlessImportDoesNotBreakResolution() {
		final var probe = new ScopeProbe(SCOPE_PROBE_TOKENS);
		probe.beginTree(unit(node(TokenTypes.IMPORT, "import")));
		assertNull(probe.resolve("List"));
	}

	@Test
	public void defaultPackageCompilationUnitResolvesThroughImports() throws Exception {
		final var events = BaseCheckTest.runCheck(PreferVarCheck.class, "prefervar/InputDefaultPackageResolution.java");
		assertEquals(
				List.of("6:15:warning:Local variable should use 'var' instead of an explicit type."),
				descriptors(events)
		);
	}

	@MethodSource("registeredResolvingChecks")
	@ParameterizedTest
	public void defaultPackageCompilationUnitYieldsNoViolations(
			@Nonnull Class<? extends AbstractCheck> checkClass
	) throws Exception {
		final var events = BaseCheckTest.runCheck(checkClass, "resolvingscope/InputDefaultPackage.java");
		assertEquals(List.of(), descriptors(events));
	}

	@Test
	public void everyVisitedTokenIsForwarded() {
		final var probe = new ScopeProbe(SCOPE_PROBE_TOKENS);
		probe.beginTree(unit());

		probe.visitToken(importNode("java.util.List"));
		probe.visitToken(packageNode("java.util"));
		probe.visitToken(node(TokenTypes.STATIC_IMPORT, "import"));

		assertEquals(
				List.of(TokenTypes.IMPORT, TokenTypes.PACKAGE_DEF, TokenTypes.STATIC_IMPORT),
				probe.scopedTokens
		);
	}

	@Test
	public void finishFileCanStillResolve() {
		final var probe = new ScopeProbe(SCOPE_PROBE_TOKENS);
		probe.beginTree(unit(importNode("java.util.List")));
		probe.finishTree(null);
		assertEquals("java.util.List", probe.resolvedInFinishFile);
	}

	@Test
	public void importScopeDoesNotLeakBetweenFiles() {
		final var probe = new ScopeProbe(SCOPE_PROBE_TOKENS);
		probe.beginTree(unit(importNode("java.util.List")));
		assertEquals("java.util.List", probe.resolve("List"));

		probe.beginTree(unit());
		assertNull(probe.resolve("List"));
	}

	@Test
	public void importShapesPopulateScope() {
		final var probe = new ScopeProbe(SCOPE_PROBE_TOKENS);
		probe.beginTree(unit(
				importNode("java.util.List"),
				importNode("java.util.concurrent.*")
		));

		assertEquals("java.util.List", probe.resolve("List"));
		assertEquals("java.util.concurrent.Callable", probe.resolve("Callable"));
	}

	@Test
	public void memoizedResolutionMatchesUncached() {
		final var probe = new ScopeProbe(SCOPE_PROBE_TOKENS);
		probe.beginTree(unit(importNode("java.util.List")));

		final var imports = Set.of("java.util.List");
		for (var name : List.of("List", "T")) {
			final var expected = ReflectionUtil.resolveClassName(name, null, imports);
			assertEquals(expected, probe.resolve(name), name);
			assertEquals(expected, probe.resolve(name), name + " on the memoized second call");
		}
	}

	@MethodSource("pureResolvingChecks")
	@ParameterizedTest
	public void minSdkIsInertOnPureResolvingCheck(
			@Nonnull Class<? extends AbstractCheck> checkClass
	) throws Exception {
		final var topic = BaseCheckTest.deriveTopic(checkClass);
		final var fixtures = TestResources.fixtureGroup(topic, "cases", "in");
		assertFalse(fixtures.isEmpty(), "no cases.in.java or cases.part-<concern>.in.java for " + topic);
		for (var fixture : fixtures) {
			final var low = BaseCheckTest.runCheck(checkClass, topic + "/" + fixture, "minSdk", "1");
			final var high = BaseCheckTest.runCheck(checkClass, topic + "/" + fixture, "minSdk", "99");
			assertFalse(low.isEmpty(), fixture + " must report violations for this comparison to mean anything");
			assertEquals(descriptors(low), descriptors(high), fixture);
		}
	}

	@Test
	public void nonScopeChildDoesNotStopTheScan() {
		final var probe = new ScopeProbe(SCOPE_PROBE_TOKENS);
		probe.beginTree(unit(node(TokenTypes.CLASS_DEF, "CLASS_DEF"), importNode("java.util.List")));
		assertEquals("java.util.List", probe.resolve("List"));
	}

	@MethodSource("registeredResolvingChecks")
	@ParameterizedTest
	public void packageOnlyCompilationUnitYieldsNoViolations(
			@Nonnull Class<? extends AbstractCheck> checkClass
	) throws Exception {
		final var events = BaseCheckTest.runCheck(checkClass, "resolvingscope/InputPackageOnly.java");
		assertEquals(List.of(), descriptors(events));
	}

	@Test
	public void packageScopeDoesNotLeakBetweenFiles() {
		final var probe = new ScopeProbe(SCOPE_PROBE_TOKENS);
		probe.beginTree(unit(packageNode("com.etk2000.checkstyle")));
		assertEquals("com.etk2000.checkstyle.ReflectionUtil", probe.resolve("ReflectionUtil"));

		probe.beginTree(unit());
		assertNull(probe.resolve("ReflectionUtil"));
	}

	@MethodSource("registeredResolvingChecks")
	@ParameterizedTest
	public void registeredResolvingChecksDoNotRequestScopeTokens(
			@Nonnull Class<? extends AbstractCheck> checkClass
	) throws Exception {
		final var tokens = checkClass.getDeclaredConstructor().newInstance().getDefaultTokens();
		final var requested = IntStream.of(tokens).boxed().toList();
		final var name = checkClass.getSimpleName();

		assertFalse(
				requested.contains(TokenTypes.IMPORT),
				name + " still registers IMPORT, which the base no longer consumes"
		);
		assertFalse(
				requested.contains(TokenTypes.PACKAGE_DEF),
				name + " still registers PACKAGE_DEF, which the base no longer consumes"
		);
	}

	@Test
	public void resolutionMemoDoesNotLeakBetweenFiles() {
		final var probe = new ScopeProbe(SCOPE_PROBE_TOKENS);
		probe.beginTree(unit(importNode("java.util.List")));
		assertEquals("java.util.List", probe.resolve("List"));

		probe.beginTree(unit(importNode("java.awt.List")));
		assertEquals("java.awt.List", probe.resolve("List"));
	}

	@Test
	public void resolutionWorksWithoutRegisteringScopeTokens() {
		final var probe = new ScopeProbe(TokenTypes.METHOD_CALL);
		probe.beginTree(unit(importNode("java.util.List")));
		assertEquals("java.util.List", probe.resolve("List"));
	}

	/**
	 * A source file of the name beside the checked one takes a simple name ahead of an on-demand
	 * import and {@code java.lang}, but not ahead of a single-type import. A qualified name is looked
	 * up by its first segment, which is what the source file beside it would declare. A name with no
	 * source file beside it, and a file with no path to look beside resolve as reflection resolves
	 * them. A file in the default package has the same siblings: a class of the unnamed package takes
	 * the name just as one of a named package does. A class of the file's own package that the
	 * classpath holds (the module's own classes) is the class that source file declares, so it keeps
	 * the name, while a qualified name's first segment is still not looked up there.
	 */
	@CsvSource(delimiter = '|', nullValues = "null", value = {
			"Process         | com.etk2000.checkstyle.testhelpers | | true | com.etk2000.checkstyle.testhelpers.Process",
			"Process.Inner   | com.etk2000.checkstyle.testhelpers | | true | null",
			"LinkedList      | p    | java.util.*          | true  | null",
			"LinkedList      | p    | java.util.LinkedList | true  | java.util.LinkedList",
			"String          | p    |                      | true  | null",
			"Map.Entry       | p    | java.util.*          | true  | null",
			"Map.Entry       | p    | java.util.Map        | true  | Map.Entry",
			"Map.Entry       | p    | java.util.*          | false | Map.Entry",
			"Map.Entry.Deep  | p    | java.util.*          | true  | null",
			"LinkedList.Node | null | java.util.*          | true  | null",
			"ArrayList.Itr   | p    | java.util.*          | true  | ArrayList.Itr",
			"java.util.Map   | p    | java.util.*          | true  | java.util.Map",
			"ArrayList       | p    | java.util.*          | true  | java.util.ArrayList",
			"LinkedList      | p    | java.util.*          | false | java.util.LinkedList",
			"Missing         | p    | java.util.*          | true  | null",
			"LinkedList      | null | java.util.*          | true  | null",
			"LinkedList      | null | java.util.LinkedList | true  | java.util.LinkedList",
			"ArrayList       | null | java.util.*          | true  | java.util.ArrayList"
	})
	@ParameterizedTest
	public void resolveBesideYieldsToASiblingSourceFile(
			@Nonnull String name,
			@Nullable String packageName,
			@Nullable String imported,
			boolean withPath,
			@Nullable String expected,
			@Nonnull @TempDir Path dir
	) throws Exception {
		for (var sibling : List.of("LinkedList.java", "Map.java", "Missing.java", "Process.java", "String.java"))
			Files.writeString(dir.resolve(sibling), "");
		final var imports = imported == null ? Set.<String>of() : Set.of(imported);
		final var filePath = withPath ? dir.resolve("Main.java").toString() : null;
		assertEquals(expected, AbstractResolvingCheck.resolveBeside(name, packageName, imports, filePath));
	}

	@Test
	public void resolveWorksFromBeginFile() {
		final var probe = new ScopeProbe(SCOPE_PROBE_TOKENS);
		probe.beginTree(unit(importNode("java.util.List")));
		assertEquals("java.util.List", probe.resolvedInBeginFile);
	}

	@Test
	public void rostersPartitionTheRegisteredResolvingChecks() throws Exception {
		// pureResolvingChecks is hand-written while registeredResolvingChecks is derived, so
		// without this a new resolving check silently escapes the minSdk-inertness assertion
		final var gating = new HashSet<Class<? extends AbstractCheck>>(registeredResolvingChecks().toList());
		gating.removeAll(pureResolvingChecks().toList());

		assertEquals(
				Set.of(PreferSpecificApiCheck.class, PreferStandardCharsetsCheck.class),
				gating,
				"a registered resolving check is in neither roster; classify it as gating or pure"
		);
	}

	@Test
	public void scopeIsReleasedAfterFinishTree() {
		final var probe = new ScopeProbe(SCOPE_PROBE_TOKENS);
		probe.beginTree(unit(importNode("java.util.List")));
		probe.finishTree(unit());
		assertNull(probe.resolve("List"));
	}

	@Test
	public void scopeIsReleasedAfterNullFinishTree() {
		final var probe = new ScopeProbe(SCOPE_PROBE_TOKENS);
		probe.beginTree(unit(importNode("java.util.List")));
		probe.finishTree(null);
		assertNull(probe.resolve("List"));
	}
}