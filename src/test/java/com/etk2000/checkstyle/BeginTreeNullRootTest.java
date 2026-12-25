package com.etk2000.checkstyle;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.puppycrawl.tools.checkstyle.DetailAstImpl;
import com.puppycrawl.tools.checkstyle.JavaParser;
import com.puppycrawl.tools.checkstyle.api.AbstractCheck;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.FileContents;
import com.puppycrawl.tools.checkstyle.api.FileText;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/**
 * Proves every registered check tolerates the null root checkstyle hands it for a
 * comments-only or empty file (which has no compilation unit) end-to-end through
 * the checker, and every one whose {@code beginTree} runs per-file setup, its own
 * or the one inherited from {@link AbstractResolvingCheck}, via a direct
 * {@code beginTree(null)} call too. {@code PreferStaticImportCheck} and
 * {@code PreferStaticImportConstantCheck} dereference the root, so they also get
 * a guard-regression test asserting their {@code collectImports} throws on a
 * null root, proving the {@code beginTree} guard is load-bearing rather than
 * decorative.
 */
public class BeginTreeNullRootTest {
	private static final String COMMENTS_ONLY = "// just a comment";

	/** The end-to-end roster: every registered check, since checkstyle hands each of them the null root. */
	@CheckReturnValue
	@Nonnull
	private static Stream<Class<? extends AbstractCheck>> beginTreeCheckerDrivenChecks() throws Exception {
		return RegisteredChecks.all().stream();
	}

	/** The registered checks whose {@code beginTree} is not {@link AbstractCheck}'s no-op, their own or an inherited one. */
	@CheckReturnValue
	@Nonnull
	private static Stream<Class<? extends AbstractCheck>> beginTreeChecks() throws Exception {
		final var checks = new ArrayList<Class<? extends AbstractCheck>>();
		for (var check : RegisteredChecks.all()) {
			if (check.getMethod("beginTree", DetailAST.class).getDeclaringClass() != AbstractCheck.class)
				checks.add(check);
		}
		assertTrue(
				checks.containsAll(List.of(
						MultilineCallFormattingCheck.class, PreferStaticImportCheck.class, PreferVarCheck.class
				)),
				"the override test missed checks known to set up per file; derived " + checks
		);
		return checks.stream();
	}

	/**
	 * The instance gets the comments-only file's contents, as the checker sets them, since a
	 * {@code beginTree} that reads the contents would otherwise fail for a reason that has nothing to
	 * do with the root.
	 */
	@MethodSource("beginTreeChecks")
	@ParameterizedTest
	public void beginTreeNullRootDoesNotThrow(@Nonnull Class<? extends AbstractCheck> checkClass) throws Exception {
		final var check = checkClass.getDeclaredConstructor().newInstance();
		check.setFileContents(new FileContents(new FileText(new File("T.java"), List.of(COMMENTS_ONLY))));
		assertDoesNotThrow(() -> check.beginTree(null));
	}

	@Test
	public void commentsOnlyContentHasNullRoot() throws Exception {
		// pins the premise of commentsOnlyFileYieldsNoViolations: checkstyle hands beginTree a
		// null root for comments-only content, so that test exercises the guard rather than a
		// vacuous empty-root path
		final var tempFile = File.createTempFile("begintree-null-root", ".java");
		try {
			Files.writeString(tempFile.toPath(), COMMENTS_ONLY);
			assertNull(JavaParser.parseFile(tempFile, JavaParser.Options.WITHOUT_COMMENTS));
		}
		finally {
			tempFile.delete();
		}
	}

	@MethodSource("beginTreeCheckerDrivenChecks")
	@ParameterizedTest
	public void commentsOnlyFileYieldsNoViolations(
			@Nonnull Class<? extends AbstractCheck> checkClass
	) throws Exception {
		assertEquals(List.of(), BaseCheckTest.runCheckInline(checkClass, COMMENTS_ONLY));
	}

	@Test
	public void preferStaticImportCollectImportsSkipsChildlessStaticImport() {
		// checkstyle never emits a childless STATIC_IMPORT, but the guard must hold if one is built
		final var root = new DetailAstImpl();
		final var staticImport = new DetailAstImpl();
		staticImport.setType(TokenTypes.STATIC_IMPORT);
		root.addChild(staticImport);
		assertDoesNotThrow(() -> new PreferStaticImportCheck().collectImports(root));
	}

	@Test
	public void preferStaticImportCollectImportsSkipsPathlessStaticImport() {
		final var root = new DetailAstImpl();
		final var staticImport = new DetailAstImpl();
		staticImport.setType(TokenTypes.STATIC_IMPORT);
		final var literalStatic = new DetailAstImpl();
		literalStatic.setType(TokenTypes.LITERAL_STATIC);
		staticImport.addChild(literalStatic);
		root.addChild(staticImport);
		assertDoesNotThrow(() -> new PreferStaticImportCheck().collectImports(root));
	}

	@Test
	public void preferStaticImportCollectImportsThrowsOnNullRoot() {
		assertThrows(NullPointerException.class, () -> new PreferStaticImportCheck().collectImports(null));
	}

	@Test
	public void preferStaticImportConstantCollectImportsThrowsOnNullRoot() {
		assertThrows(NullPointerException.class, () -> new PreferStaticImportConstantCheck().collectImports(null));
	}
}