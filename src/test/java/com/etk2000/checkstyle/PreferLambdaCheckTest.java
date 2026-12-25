package com.etk2000.checkstyle;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.puppycrawl.tools.checkstyle.DetailAstImpl;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

public class PreferLambdaCheckTest {
	private static final int NESTING_DEPTH = 100_000;

	@CheckReturnValue
	@Nonnull
	private static DetailAstImpl node(int type, @Nonnull String text) {
		final var built = new DetailAstImpl();
		built.setType(type);
		built.setText(text);
		return built;
	}

	@Test
	public void deeplyNestedAnonymousBodyDoesNotOverflow() {
		var deepest = node(TokenTypes.IDENT, "x");
		for (var i = 0; i < NESTING_DEPTH; ++i) {
			final var wrapper = node(TokenTypes.LNOT, "!");
			wrapper.addChild(deepest);
			deepest = wrapper;
		}

		final var method = node(TokenTypes.METHOD_DEF, "METHOD_DEF");
		method.addChild(deepest);

		final var objBlock = node(TokenTypes.OBJBLOCK, "OBJBLOCK");
		objBlock.addChild(node(TokenTypes.LCURLY, "{"));
		objBlock.addChild(method);
		objBlock.addChild(node(TokenTypes.RCURLY, "}"));

		final var literalNew = node(TokenTypes.LITERAL_NEW, "new");
		literalNew.addChild(node(TokenTypes.IDENT, "NoSuchFunctionalInterfaceXyz"));
		literalNew.addChild(objBlock);

		final var check = new PreferLambdaCheck();
		check.beginTree(null);
		assertDoesNotThrow(() -> check.visitToken(literalNew));
	}

	/**
	 * A single-type import names the JDK interface outright (JLS 7.5.1), so the sibling
	 * {@code Supplier.java} beside the file does not take the name.
	 */
	@Test
	public void explicitImportBeatsSiblingHomonym() throws Exception {
		final var events = BaseCheckTest.runCheck(
				PreferLambdaCheck.class, "preferlambda/siblinghomonym/InputExplicitImportBeatsSiblingHomonym.java"
		);
		assertEquals(
				List.of("14:error:Use a lambda expression instead of anonymous 'Supplier'."),
				events.stream().map(event ->
						event.getLine() + ":" + event.getSeverityLevel() + ":" + event.getMessage()
				).toList()
		);
	}

	/**
	 * The {@code java.lang} row of {@link #explicitImportBeatsSiblingHomonym}, written inline because
	 * the project's lint rejects a single-type import of a {@code java.lang} class in a resource as
	 * redundant. Under {@code java.lang} alone the sibling {@code Runnable.java}, an abstract class,
	 * takes the name (JLS 6.4.1) and nothing is reported; {@code import java.lang.Runnable;} names the
	 * JDK interface outright (JLS 7.5.1), so the anonymous class implements a functional interface.
	 */
	@Test
	public void explicitJavaLangImportBeatsSiblingHomonym(@TempDir Path dir) throws Exception {
		final var sibling = """
				package p;

				abstract class Runnable {
					abstract void run();
				}
				""";
		final var source = """
				package p;

				import java.lang.Runnable;

				class Main {
					Object task() {
						return new Runnable() {
							@Override
							public void run() {
							}
						};
					}
				}
				""";
		final var unimported = BaseCheckTest.writeBesideSibling(
				dir, "Runnable.java", sibling, source.replace("import java.lang.Runnable;\n\n", "")
		);
		assertEquals(List.of(), BaseCheckTest.runCheckOnDiskFile(PreferLambdaCheck.class, unimported));

		final var file = BaseCheckTest.writeBesideSibling(dir, "Runnable.java", sibling, source);
		assertEquals(
				List.of("7:error:Use a lambda expression instead of anonymous 'Runnable'."),
				BaseCheckTest.runCheckOnDiskFile(PreferLambdaCheck.class, file).stream()
						.map(event -> event.getLine() + ":" + event.getSeverityLevel() + ":" + event.getMessage())
						.toList()
		);
	}

	/**
	 * The sibling {@code Runnable.java} takes the name ahead of {@code java.lang}, and the sibling
	 * {@code Supplier.java} ahead of {@code java.util.function.*} (JLS 6.4.1); the classes they
	 * declare are no functional interfaces.
	 */
	@Test
	public void siblingHomonymTakesTheName() throws Exception {
		assertEquals(
				List.of(),
				BaseCheckTest.runCheck(PreferLambdaCheck.class, "preferlambda/siblinghomonym/cases.clean.java")
		);
	}
}