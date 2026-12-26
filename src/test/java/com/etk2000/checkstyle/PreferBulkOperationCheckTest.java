package com.etk2000.checkstyle;

import static java.util.Objects.requireNonNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.puppycrawl.tools.checkstyle.JavaParser;
import com.puppycrawl.tools.checkstyle.api.FileText;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/**
 * The sibling-file tests live outside the topic's slices: a sibling source file takes its name in
 * every file of its directory, and a slice with an {@code // imports:} directive is checked from a
 * copy in another one.
 */
public class PreferBulkOperationCheckTest {
	private static final String SIBLING_DIRECTORY = "preferbulkoperation/siblinghomonym/";

	/** {@code name} in the directory whose sibling sources take {@code ArrayList}, {@code Arrays}, {@code Collections} and {@code System}. */
	@CheckReturnValue
	@Nonnull
	private static File siblingFixture(@Nonnull String name) throws Exception {
		final var path = SIBLING_DIRECTORY + name;
		return new File(requireNonNull(
				PreferBulkOperationCheckTest.class.getResource("/com/etk2000/checkstyle/inputs/" + path),
				"Test input file not found: " + path
		).toURI());
	}

	/**
	 * A check configured with {@code severity="ignore"} keeps its warnings ignored: the warning
	 * severity only lowers an error, it never raises an ignored violation.
	 */
	@Test
	public void configuredIgnoreSeverityKeepsAWarningIgnored() throws Exception {
		final var source = String.join(
				"\n", TestResources.loadCaseSlice("preferbulkoperation", "for_each_add_all_parenthesized_target").inputLines()
		);
		assertEquals(
				List.of("error", "warning"),
				BaseCheckTest.runCheckInline(PreferBulkOperationCheck.class, source).stream()
						.map(event -> event.getSeverityLevel().getName())
						.toList()
		);
		assertEquals(
				List.of("ignore", "ignore"),
				BaseCheckTest.runCheckInline(PreferBulkOperationCheck.class, source, "severity", "ignore").stream()
						.map(event -> event.getSeverityLevel().getName())
						.toList()
		);
	}

	/**
	 * A single-type import names the JDK class outright (JLS 7.5.1), so the sibling homonyms beside
	 * the file do not take the names and every loop is reported.
	 */
	@Test
	public void explicitImportBeatsSiblingHomonym() throws Exception {
		final var events = BaseCheckTest.runCheckOnDiskFile(
				PreferBulkOperationCheck.class,
				siblingFixture("InputExplicitImportBeatsSiblingHomonym.java")
		);
		assertEquals(
				List.of(
						"11:warning:Consider using 'target.addAll(source)' instead of a loop that adds elements one at a time, though addAll may copy 'source' into an array first.",
						"16:error:Use 'Collections.addAll(target, source)' instead of a loop that adds elements one at a time.",
						"21:warning:Consider using 'target.addAll(source)' instead of a loop that adds elements one at a time, though addAll may copy 'source' into an array first.",
						"26:error:Use 'Arrays.fill(arr, 0)' instead of a loop that assigns a constant."
				),
				events.stream().map(event ->
						event.getLine() + ":" + event.getSeverityLevel() + ":" + event.getMessage()
				).toList()
		);
	}

	/**
	 * The {@code java.lang} row of {@link #explicitImportBeatsSiblingHomonym}, written inline because
	 * the project's lint rejects a single-type import of a {@code java.lang} class in a resource as
	 * redundant. Under {@code java.lang} alone the sibling {@code System.java} takes the name
	 * (JLS 6.4.1), so a {@code System.arraycopy} rewrite would call it and nothing is reported;
	 * {@code import java.lang.System;} names the JDK class outright (JLS 7.5.1), so the check reports
	 * the copy loop and the classifier finds it when handed the file's path.
	 */
	@Test
	public void explicitJavaLangImportBeatsSiblingHomonym(@TempDir Path dir) throws Exception {
		final var sibling = """
				package p;

				class System {
					static void arraycopy(Object src, int srcPos, Object dest, int destPos, int length) {
					}
				}
				""";
		final var source = """
				package p;

				import java.lang.System;

				class Main {
					void copy(int[] src, int[] dst) {
						for (var i = 0; i < src.length; ++i)
							dst[i] = src[i];
					}
				}
				""";
		final var unimported = BaseCheckTest.writeBesideSibling(
				dir, "System.java", sibling, source.replace("import java.lang.System;\n\n", "")
		);
		assertEquals(List.of(), BaseCheckTest.runCheckOnDiskFile(PreferBulkOperationCheck.class, unimported));

		final var file = BaseCheckTest.writeBesideSibling(dir, "System.java", sibling, source);
		assertEquals(
				List.of(
						"7:error:Use 'System.arraycopy(src, 0, dst, 0, src.length)' instead of a loop that copies elements one at a time."
				),
				BaseCheckTest.runCheckOnDiskFile(PreferBulkOperationCheck.class, file).stream()
						.map(event -> event.getLine() + ":" + event.getSeverityLevel() + ":" + event.getMessage())
						.toList()
		);

		final var root = JavaParser.parseFileText(
				new FileText(file, StandardCharsets.UTF_8.name()), JavaParser.Options.WITHOUT_COMMENTS
		);
		final var lines = Files.readAllLines(file.toPath(), StandardCharsets.UTF_8);
		final var line = lines.indexOf("\t\tfor (var i = 0; i < src.length; ++i)");
		assertNotNull(
				PreferBulkOperationCheck.classifyAt(root, lines, line, lines.get(line).indexOf("for ("), file.getPath())
		);
	}

	/**
	 * The sibling sources take {@code ArrayList}, {@code Arrays}, {@code Collections} and
	 * {@code System} ahead of {@code java.util.*} and {@code java.lang} (JLS 6.4.1): a target or a
	 * source written {@code ArrayList} is not the JDK's, and each rewrite would call the sibling class. The check
	 * reports nothing, and the classifier finds nothing when handed the file's path, as the fixer
	 * hands it. Without a path it cannot look beside the file and classifies each loop.
	 */
	@Test
	public void siblingHomonymsFindNothingBesideTheFile() throws Exception {
		final var file = siblingFixture("cases.clean.java");
		assertEquals(List.of(), BaseCheckTest.runCheckOnDiskFile(PreferBulkOperationCheck.class, file));

		final var root = JavaParser.parseFileText(
				new FileText(file, StandardCharsets.UTF_8.name()), JavaParser.Options.WITHOUT_COMMENTS
		);
		final var lines = Files.readAllLines(file.toPath(), StandardCharsets.UTF_8);
		for (var line = 0; line < lines.size(); ++line) {
			final var column = lines.get(line).indexOf("for (");
			if (column < 0)
				continue;
			assertNull(PreferBulkOperationCheck.classifyAt(root, lines, line, column, file.getPath()), lines.get(line));
			assertNotNull(PreferBulkOperationCheck.classifyAt(root, lines, line, column, null), lines.get(line));
		}
	}

	/**
	 * A local declared in one switch group stays in scope in every later group (JLS 6.3), so a
	 * {@code null} assigned there refuses the rewrite as any other {@code null} assignment does.
	 * Written inline because the project's lint rejects an unbraced group that declares a variable,
	 * and braces would end the variable's scope.
	 */
	@Test
	public void switchGroupLocalNullAssignedInALaterGroupIsNotReported() throws Exception {
		final var source = """
				import java.util.List;

				class Main {
					void m(int kind, List<String> extras, List<String> seed) {
						switch (kind) {
							case 1:
								List<String> out = seed;
								break;

							default:
								out = null;
								for (var item : extras)
									out.add(item);
						}
					}
				}
				""";
		assertEquals(List.of(), BaseCheckTest.runCheckInline(PreferBulkOperationCheck.class, source));
		assertEquals(
				List.of(
						"12:warning:Consider using 'out.addAll(extras)' instead of a loop that adds elements one at a time, though addAll may copy 'extras' into an array first."
				),
				BaseCheckTest.runCheckInline(
						PreferBulkOperationCheck.class, source.replace("out = null;", "out = seed;")
				).stream()
						.map(event -> event.getLine() + ":" + event.getSeverityLevel() + ":" + event.getMessage())
						.toList()
		);
	}
}