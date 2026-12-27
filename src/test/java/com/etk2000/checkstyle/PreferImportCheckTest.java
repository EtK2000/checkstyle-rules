package com.etk2000.checkstyle;

import static com.etk2000.checkstyle.ScalingAssertions.assertScalesLinearly;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etk2000.checkstyle.ast.AstQuery;
import com.etk2000.checkstyle.work.WorkCounter;
import com.puppycrawl.tools.checkstyle.JavaParser;
import com.puppycrawl.tools.checkstyle.api.AuditEvent;
import com.puppycrawl.tools.checkstyle.api.FileContents;
import com.puppycrawl.tools.checkstyle.api.FileText;
import com.puppycrawl.tools.checkstyle.api.SeverityLevel;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.parallel.Isolated;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.File;
import java.lang.invoke.MethodHandles;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.tools.ToolProvider;

/**
 * Edge-case coverage for {@link PreferImportCheck} that cannot live in the
 * data-driven {@code StandardCheckTests} slices.
 */
@Isolated
public class PreferImportCheckTest {
	private static final Path LINKAGE_PROBE_SOURCES =
			Path.of("src", "test", "resources", "com", "etk2000", "checkstyle", "inputs", "reflectionutil");
	/**
	 * Writes a loadable stand-in {@code R} at an expression position on line 4, in a file of its own:
	 * beside {@link #R_SOURCE}'s {@code android.R} in one file, each would be the other's homonym.
	 */
	private static final String LIBRARY_R_SOURCE = """
			package com.example;

			class Library {
				int content = com.etk2000.checkstyle.testhelpers.res.R.CONTENT;
			}
			""";
	private static final String MSG_R_WARNING_PREFIX = "Consider an import instead of fully qualified name '";
	private static final String MSG_R_WARNING_SUFFIX =
			"'; no file in this project imports it, the usual Android way to keep it apart from the app's R.";
	private static final String MSG_UNREADABLE_PREFIX = "Consider an import instead of fully qualified name '";
	private static final String MSG_UNREADABLE_SUFFIX =
			"'; a class this file cannot read may give the short name another meaning.";
	/** Writes {@code android.R} at a type position on line 4. */
	private static final String R_SOURCE = """
			package com.example;

			class Foo {
				android.R r;
			}
			""";
	private static boolean linkageProbesDefined;

	private static void assertReportedUnlessObscured(
			@Nonnull String source, int line, @Nonnull String qualified, boolean obscured
	) throws Exception {
		final var violations = BaseCheckTest.runCheckInline(PreferImportCheck.class, source);
		if (obscured) {
			assertEquals(0, violations.size());
			return;
		}
		assertEquals(1, violations.size());
		assertEquals(line, violations.getFirst().getLine());
		assertEquals(SeverityLevel.ERROR, violations.getFirst().getSeverityLevel());
		assertEquals(
				"Use an import instead of fully qualified name '" + qualified + "'.", violations.getFirst().getMessage()
		);
	}

	/** The one event {@code source} reports is the unreadable-class warning for {@code qualified}, on the line holding {@code site}. */
	private static void assertSingleWarning(
			@Nonnull String source, @Nonnull String site, @Nonnull String qualified
	) throws Exception {
		final var violations = BaseCheckTest.runCheckInline(PreferImportCheck.class, source);
		assertEquals(1, violations.size());
		assertEquals(source.substring(0, source.indexOf(site)).split("\n", -1).length, violations.getFirst().getLine());
		assertEquals(SeverityLevel.WARNING, violations.getFirst().getSeverityLevel());
		assertEquals(MSG_UNREADABLE_PREFIX + qualified + MSG_UNREADABLE_SUFFIX, violations.getFirst().getMessage());
	}

	/**
	 * What {@code source} reports for {@code qualified}, written on the line holding {@code site}:
	 * nothing when {@code outcome} is {@code silent}, else the {@code error} or the unreadable-class
	 * {@code warning}. Events naming other types are left out.
	 */
	private static void assertSiteOutcome(
			@Nonnull String source, @Nonnull String qualified, @Nonnull String outcome
	) throws Exception {
		final var line = source.substring(0, source.indexOf("site")).split("\n", -1).length;
		final var expected = switch (outcome) {
			case "error" -> List.of(line + " error Use an import instead of fully qualified name '" + qualified + "'.");
			case "silent" -> List.<String>of();
			case "warning" -> List.of(line + " warning " + MSG_UNREADABLE_PREFIX + qualified + MSG_UNREADABLE_SUFFIX);
			default -> throw new IllegalArgumentException(outcome);
		};
		final var actual = lines(BaseCheckTest.runCheckInline(PreferImportCheck.class, source)).stream()
				.filter(event -> event.contains("'" + qualified + "'"))
				.toList();
		assertEquals(expected, actual);
	}

	/**
	 * Compiles the probe classes into {@code dir} and defines the ones whose field or member types
	 * are then missing, once per JVM: defining a class a second time fails.
	 */
	private static synchronized void defineLinkageProbes(@Nonnull Path dir) throws Exception {
		if (linkageProbesDefined)
			return;
		final var compiled = ToolProvider.getSystemJavaCompiler().run(
				null,
				null,
				null,
				"-d",
				dir.toString(),
				LINKAGE_PROBE_SOURCES.resolve("InputLinkageProbeMissing.java").toString(),
				LINKAGE_PROBE_SOURCES.resolve("InputLinkageProbeFieldNamedLikeMember.java").toString(),
				LINKAGE_PROBE_SOURCES.resolve("InputLinkageProbeImportScope.java").toString(),
				LINKAGE_PROBE_SOURCES.resolve("InputLinkageProbeImportScopeOuter.java").toString()
		);
		assertEquals(0, compiled);
		final var lookup = MethodHandles.lookup();
		lookup.defineClass(
				Files.readAllBytes(dir.resolve("com/etk2000/checkstyle/InputLinkageProbeFieldNamedLikeMember.class"))
		);
		lookup.defineClass(
				Files.readAllBytes(
						dir.resolve("com/etk2000/checkstyle/InputLinkageProbeFieldNamedLikeMember$Member.class")
				)
		);
		lookup.defineClass(
				Files.readAllBytes(dir.resolve("com/etk2000/checkstyle/InputLinkageProbeImportScope.class"))
		);
		lookup.defineClass(
				Files.readAllBytes(dir.resolve("com/etk2000/checkstyle/InputLinkageProbeImportScopeOuter.class"))
		);
		linkageProbesDefined = true;
	}

	/** Each event as {@code <line> <severity> <message>}, in order. */
	@Nonnull
	private static List<String> lines(@Nonnull List<AuditEvent> events) {
		final var lines = new ArrayList<String>();
		for (var event : events)
			lines.add(event.getLine() + " " + event.getSeverityLevel().getName() + " " + event.getMessage());
		return lines;
	}

	/** The event for {@code qualified} on {@code line}: the error, or the Android {@code R} warning. */
	@CheckReturnValue
	@Nonnull
	private static String rEvent(int line, @Nonnull String qualified, boolean warning) {
		return warning
				? line + " warning " + MSG_R_WARNING_PREFIX + qualified + MSG_R_WARNING_SUFFIX
				: line + " error Use an import instead of fully qualified name '" + qualified + "'.";
	}

	/** The events of one run over {@code foo} and a {@link #LIBRARY_R_SOURCE} file written beside it, as {@link #lines} gives them, {@code foo}'s first. */
	@Nonnull
	private static List<String> rLines(@Nonnull File foo) throws Exception {
		final var library = write(foo.toPath().resolveSibling("Library.java"), LIBRARY_R_SOURCE);
		return lines(BaseCheckTest.runCheckOnFiles(PreferImportCheck.class, List.of(foo, library)));
	}

	/** Writes {@code content} to {@code file}, creating its directories. */
	@Nonnull
	private static File write(@Nonnull Path file, @Nonnull String content) throws Exception {
		Files.createDirectories(file.getParent());
		Files.writeString(file, content);
		return file.toFile();
	}

	/**
	 * A bare {@code R} no single-type import binds is the app's own, generated in the file's package
	 * and usually not on the classpath, so an import of another {@code R} would shadow it: silent in an
	 * Android module even where the module imports {@code android.R}. Only the name {@code R} counts,
	 * only where it names a type or heads a dotted name, only where no type parameter or type of the
	 * file binds it, and only in an Android module. Anywhere else such a bare name, which binds nothing
	 * the check can see, makes the qualified name a warning, as any bare use of an invisible type does.
	 */
	@CsvSource(delimiterString = " => ", nullValues = "none", value = {
			"true => none => android.R r; => int main = R.layout.main; => none",
			"true => none => android.R r; => int main = 0; => 4 error Use an import instead of fully qualified name 'android.R'.",
			"true => none => android.R r; => R main; => none",
			"true => none => android.R r; => int R = 0; => 4 error Use an import instead of fully qualified name 'android.R'.",
			"true => none => android.R r; => int main = Rs.layout.main; => 4 error Use an import instead of fully qualified name 'android.R'.",
			"true => none => com.lib.Rs rs; => int main = Rs.layout.main; => 4 warning Consider an import instead of fully qualified name 'com.lib.Rs'; a class this file cannot read may give the short name another meaning.",
			"true => import com.example.app.R; => android.R r; => int main = R.layout.main; => none",
			"true => import android.R; => android.R r; => int main = R.layout.main; => 6 error Use an import instead of fully qualified name 'android.R'.",
			"true => import java.util.List; => android.R r; => <R> R first(List<R> list) { return list.getFirst(); } => 6 error Use an import instead of fully qualified name 'android.R'.",
			"true => import R.util.Foo; => android.R r; => Foo foo; => 6 error Use an import instead of fully qualified name 'android.R'.",
			"true => none => android.R r; => static class Box<R> { R value; } => 4 error Use an import instead of fully qualified name 'android.R'.",
			"true => none => android.R r; => static class Holder { static class R {} R x; } => 4 error Use an import instead of fully qualified name 'android.R'.",
			"true => none => android.R r; => static class Base { static class R {} } static class Sub extends Base { R x; } => 4 error Use an import instead of fully qualified name 'android.R'.",
			"true => none => android.R r; => void m() { class R {} R local = null; } => 4 error Use an import instead of fully qualified name 'android.R'.",
			"true => none => android.R r; => <R> R first(R value) { return value; } int main = R.layout.main; => none",
			"false => none => android.R r; => int main = R.layout.main; => 4 warning Consider an import instead of fully qualified name 'android.R'; a class this file cannot read may give the short name another meaning."
	})
	@ParameterizedTest
	public void testAndroidRBareAppRTakesTheName(
			boolean manifest,
			@Nullable String imports,
			@Nonnull String field,
			@Nonnull String bareUse,
			@Nullable String expected,
			@Nonnull @TempDir Path dir
	) throws Exception {
		if (manifest)
			write(dir.resolve("src/main/AndroidManifest.xml"), "<manifest/>\n");
		write(
				dir.resolve("src/main/java/com/example/app/Other.java"),
				"package com.example.app;\n\nimport android.R;\n\nclass Other {\n}\n"
		);
		final var foo = write(
				dir.resolve("src/main/java/com/example/app/Foo.java"),
				"package com.example.app;\n\n" + (imports == null ? "" : imports + "\n\n") + "class Foo {\n\t" + field
						+ "\n\t" + bareUse + "\n}\n"
		);
		assertEquals(
				expected == null ? List.of() : List.of(expected),
				lines(BaseCheckTest.runCheckOnDiskFile(PreferImportCheck.class, foo))
		);
	}

	/**
	 * In an Android module, a class named {@code R} no file of the module imports keeps its warning
	 * beside another class named {@code R} in one file, and holds no other name back: the homonym rule
	 * leaves it alone. One a file imports is the usual error, an ordinary name, so two of those are
	 * homonyms. The other {@code R} is a type-position {@code com.lib.R}, which needs no class to load.
	 * The module is an Android one by {@code manifest} or by {@code android.R} loading
	 * ({@code classpath}); {@code imports} is another file's import block, none for no other file;
	 * {@code fields} are further fields, none for none, each of which goes unreported. {@code android}
	 * and {@code library} are each {@code R}'s outcome: a warning, an error, or none.
	 */
	@CsvSource(delimiterString = " => ", nullValues = "none", value = {
			"true => false => none => none => warning => warning",
			"false => true => none => none => warning => warning",
			"true => false => import com.lib.R; => none => warning => error",
			"true => false => import android.R;|import com.lib.R.id; => none => none => none",
			"true => false => import com.lib.R;|import com.other.R.id; => com.other.R other; => warning => none",
			"true => false => none => com.a.Widget a;|com.b.Widget b; => warning => warning"
	})
	@ParameterizedTest
	public void testAndroidRHomonymsKeepTheirWarnings(
			boolean manifest,
			boolean classpath,
			@Nullable String imports,
			@Nullable String fields,
			@Nullable String android,
			@Nullable String library,
			@Nonnull @TempDir Path dir
	) throws Exception {
		final var androidR = TestJars.jar(dir, "androidr");
		if (manifest)
			write(dir.resolve("src/main/AndroidManifest.xml"), "<manifest/>\n");
		if (imports != null) {
			write(
					dir.resolve("src/main/java/com/example/Other.java"),
					"package com.example;\n\n" + imports.replace('|', '\n') + "\n\nclass Other {\n}\n"
			);
		}
		final var foo = write(
				dir.resolve("src/main/java/com/example/Foo.java"),
				R_SOURCE.replace(
						"\tandroid.R r;\n",
						"\tandroid.R r;\n\tcom.lib.R lib;\n"
								+ (fields == null ? "" : "\t" + fields.replace("|", "\n\t") + "\n")
				)
		);
		final var expected = new ArrayList<String>();
		if (android != null)
			expected.add(rEvent(4, "android.R", android.equals("warning")));
		if (library != null)
			expected.add(rEvent(5, "com.lib.R", library.equals("warning")));
		try (var scope = classpath ? ProjectTypes.enter(new ProjectClasspathFile(List.of(), List.of(androidR))) : null) {
			assertEquals(expected, lines(BaseCheckTest.runCheckOnDiskFile(PreferImportCheck.class, foo)));
		}
	}

	@Test
	public void testAndroidRHomonymsNotReportedOutsideAndroid(@Nonnull @TempDir Path dir) throws Exception {
		final var foo = write(
				dir.resolve("src/main/java/com/example/Foo.java"),
				R_SOURCE.replace(
						"\tandroid.R r;\n",
						"\tandroid.R r;\n\tint content = com.etk2000.checkstyle.testhelpers.res.R.CONTENT;\n"
				)
		);
		assertEquals(List.of(), lines(BaseCheckTest.runCheckOnDiskFile(PreferImportCheck.class, foo)));
	}

	/** The checked file's own {@code import android.R.id;} binds {@code id}, not {@code R}, but still counts as the project importing it. */
	@Test
	public void testAndroidRImportedByCheckedFileIsAnError(@Nonnull @TempDir Path dir) throws Exception {
		write(dir.resolve("src/main/AndroidManifest.xml"), "<manifest/>\n");
		final var foo = write(
				dir.resolve("src/main/java/com/example/Foo.java"),
				R_SOURCE.replace("\n\nclass", "\n\nimport android.R.id;\n\nclass")
		);
		assertEquals(
				List.of(
						rEvent(6, "android.R", false),
						"4 warning Consider an import instead of fully qualified name 'com.etk2000.checkstyle.testhelpers.res.R'; no file in this project imports it, the usual Android way to keep it apart from the app's R."
				),
				rLines(foo)
		);
	}

	@CsvSource({
			"IllegalStateException | com.lib.R, true",
			"com.lib.R | IllegalStateException, true",
			"IllegalStateException | com.lib.R, false",
			"com.lib.R | IllegalStateException, false"
	})
	@ParameterizedTest
	public void testAndroidRInMultiCatch(
			@Nonnull String alternatives, boolean manifest, @Nonnull @TempDir Path dir
	) throws Exception {
		if (manifest)
			write(dir.resolve("src/main/AndroidManifest.xml"), "<manifest/>\n");
		final var foo = write(
				dir.resolve("src/main/java/com/example/Foo.java"),
				"package com.example;\n\nclass Foo {\n\tvoid m() {\n\t\ttry {\n\t\t\trun();\n\t\t}\n\t\tcatch ("
						+ alternatives + " e) {\n\t\t\tlog(e);\n\t\t}\n\t}\n}\n"
		);
		assertEquals(
				List.of(rEvent(8, "com.lib.R", manifest)),
				lines(BaseCheckTest.runCheckOnDiskFile(PreferImportCheck.class, foo))
		);
	}

	/**
	 * With no manifest, {@code android.R} loading from the classpath makes the module an Android one,
	 * at a type position and an expression position alike, until a file of another root imports it.
	 * Only a file in a {@code src/<set>/java} root belongs to a module. {@code other} is that other
	 * file, none for no other file.
	 */
	@CsvSource(delimiterString = " => ", nullValues = "none", value = {
			"none => src/main/java/com/example/Foo.java => true",
			"src/test/java/com/example/Other.java => src/main/java/com/example/Foo.java => false",
			"none => Foo.java => false"
	})
	@ParameterizedTest
	public void testAndroidRLoadingMakesTheModuleAndroid(
			@Nullable String other, @Nonnull String file, boolean warns, @Nonnull @TempDir Path dir
	) throws Exception {
		final var androidR = TestJars.jar(dir, "androidr");
		if (other != null)
			write(dir.resolve(other), "package com.example;\n\nimport android.R;\n\nclass Other {\n}\n");
		final var foo = write(
				dir.resolve(file),
				"package com.example;\n\nclass Foo {\n\tandroid.R r;\n\tint content = android.R.id.content;\n}\n"
		);
		try (var scope = ProjectTypes.enter(new ProjectClasspathFile(List.of(), List.of(androidR)))) {
			assertEquals(
					List.of(rEvent(4, "android.R", warns), rEvent(5, "android.R", warns)),
					lines(BaseCheckTest.runCheckOnDiskFile(PreferImportCheck.class, foo))
			);
		}
	}

	@ParameterizedTest
	@ValueSource(booleans = {false, true})
	public void testAndroidRModuleDoesNotLeakBetweenModules(
			boolean androidFirst, @Nonnull @TempDir Path dir
	) throws Exception {
		write(dir.resolve("app/src/main/AndroidManifest.xml"), "<manifest/>\n");
		final var android = List.of(
				write(dir.resolve("app/src/main/java/com/example/Foo.java"), R_SOURCE),
				write(dir.resolve("app/src/main/java/com/example/Library.java"), LIBRARY_R_SOURCE)
		);
		final var plain = List.of(
				write(dir.resolve("lib/src/main/java/com/example/Foo.java"), R_SOURCE),
				write(dir.resolve("lib/src/main/java/com/example/Library.java"), LIBRARY_R_SOURCE)
		);
		final var files = new ArrayList<>(androidFirst ? android : plain);
		files.addAll(androidFirst ? plain : android);
		final var androidEvents = new ArrayList<AuditEvent>();
		final var plainEvents = new ArrayList<AuditEvent>();
		for (var event : BaseCheckTest.runCheckOnFiles(PreferImportCheck.class, files))
			(event.getFileName().startsWith(dir.resolve("app").toString()) ? androidEvents : plainEvents).add(event);
		assertEquals(
				List.of(rEvent(4, "android.R", true), rEvent(4, "com.etk2000.checkstyle.testhelpers.res.R", true)),
				lines(androidEvents)
		);
		assertEquals(
				List.of(rEvent(4, "android.R", false), rEvent(4, "com.etk2000.checkstyle.testhelpers.res.R", false)),
				lines(plainEvents)
		);
	}

	@Test
	public void testAndroidRModuleIsCachedUntilCleared(@Nonnull @TempDir Path dir) throws Exception {
		write(dir.resolve("src/main/AndroidManifest.xml"), "<manifest/>\n");
		final var foo = write(dir.resolve("src/main/java/com/example/Foo.java"), R_SOURCE);
		final var unimported =
				List.of(rEvent(4, "android.R", true), rEvent(4, "com.etk2000.checkstyle.testhelpers.res.R", true));
		assertEquals(unimported, rLines(foo));

		write(
				dir.resolve("src/main/java/com/example/Other.java"),
				"package com.example;\n\nimport android.R;\n\nclass Other {\n}\n"
		);
		assertEquals(unimported, rLines(foo));

		SourceRootImports.clearCache();
		assertEquals(
				List.of(rEvent(4, "android.R", false), rEvent(4, "com.etk2000.checkstyle.testhelpers.res.R", true)),
				rLines(foo)
		);
	}

	/**
	 * Only a manifest under {@code src/main} makes the module an Android one, and only a file in a
	 * {@code src/<set>/java} root belongs to a module.
	 */
	@CsvSource({
			"src/debug/AndroidManifest.xml, src/main/java/com/example/Foo.java",
			"AndroidManifest.xml, src/main/java/com/example/Foo.java",
			"src/main/AndroidManifest.xml, Foo.java"
	})
	@ParameterizedTest
	public void testAndroidRNotAnAndroidModuleIsAnError(
			@Nonnull String manifest, @Nonnull String file, @Nonnull @TempDir Path dir
	) throws Exception {
		write(dir.resolve(manifest), "<manifest/>\n");
		final var foo = write(dir.resolve(file), R_SOURCE);
		assertEquals(
				List.of(rEvent(4, "android.R", false), rEvent(4, "com.etk2000.checkstyle.testhelpers.res.R", false)),
				rLines(foo)
		);
	}

	/** Names near {@code R} stay errors in an Android module, and an {@code R} the file imports binds the name, so its FQN is silent. */
	@Test
	public void testAndroidROnlyAClassNamedRWarns(@Nonnull @TempDir Path dir) throws Exception {
		write(dir.resolve("src/main/AndroidManifest.xml"), "<manifest/>\n");
		final var foo = write(dir.resolve("src/main/java/com/example/Foo.java"), """
				package com.example;

				import com.example.app.R;

				class Foo {
					android.R r;
					com.lib.Rs rs;
					com.lib.r lower;
					com.lib.R.Inner inner;
					java.util.List<String> list;
				}
				""");
		assertEquals(
				List.of(
						"7 error Use an import instead of fully qualified name 'com.lib.Rs'.",
						"8 error Use an import instead of fully qualified name 'com.lib.r'.",
						"9 error Use an import instead of fully qualified name 'com.lib.R.Inner'.",
						"10 error Use an import instead of fully qualified name 'java.util.List'."
				),
				lines(BaseCheckTest.runCheckOnDiskFile(PreferImportCheck.class, foo))
		);
	}

	/**
	 * A class named {@code R} is a warning in an Android module (a {@code src/main/AndroidManifest.xml})
	 * until a file of the module, in any source root, imports it or one of its member types; a static
	 * import of its members does not count. Elsewhere it is the usual error. {@code imports} is another file's import block, none for no other file.
	 */
	@CsvSource(delimiterString = " => ", nullValues = "none", value = {
			"true => none => true => true",
			"true => import android.R; => false => true",
			"true => import android.R.id; => false => true",
			"true => import android.R.*; => false => true",
			"true => import static android.R.id.content; => true => true",
			"true => import static android.R.*; => true => true",
			"true => import com.etk2000.checkstyle.testhelpers.res.R; => true => false",
			"true => import com.example.app.R; => true => true",
			"true => import android.Rx; => true => true",
			"true => import android.R2.id; => true => true",
			"true => // import android.R; => true => true",
			"true => import android.R;|import com.etk2000.checkstyle.testhelpers.res.R.*; => false => false",
			"false => none => false => false",
			"false => import android.R; => false => false"
	})
	@ParameterizedTest
	public void testAndroidRSeverityFollowsModuleImports(
			boolean manifest,
			@Nullable String imports,
			boolean androidWarns,
			boolean libraryWarns,
			@Nonnull @TempDir Path dir
	) throws Exception {
		if (manifest)
			write(dir.resolve("src/main/AndroidManifest.xml"), "<manifest/>\n");
		if (imports != null) {
			write(
					dir.resolve("src/main/java/com/example/Other.java"),
					"package com.example;\n\n" + imports.replace('|', '\n') + "\n\nclass Other {\n}\n"
			);
		}
		final var foo = write(dir.resolve("src/test/java/com/example/Foo.java"), R_SOURCE);
		assertEquals(
				List.of(
						rEvent(4, "android.R", androidWarns),
						rEvent(4, "com.etk2000.checkstyle.testhelpers.res.R", libraryWarns)
				),
				rLines(foo)
		);
	}

	/** The one report of {@code expression}, where {@code /} is a line break, sits at the character after its {@code ^}. */
	@CsvSource(delimiterString = " => ", value = {
			"(@Ann Holder^.Inner) value => Holder => Inner",
			"(Holder^.Inner) value => Holder => Inner",
			"(@Ann/Holder^.Inner) value => Holder => Inner",
			"value instanceof @Ann Holder^.Inner => Holder => Inner",
			"(@Ann Chain^.Mid<?>.Leaf) value => Chain => Mid",
			"new @Ann Chain^.Mid<?>.Leaf[1] => Chain => Mid",
			"^new @Ann Holder.Inner[1] => Holder => Inner",
			"^new Holder.Inner[1] => Holder => Inner",
			"^new @Ann/Holder.Inner[1] => Holder => Inner"
	})
	@ParameterizedTest
	public void testAnnotatedQualifierAnchor(
			@Nonnull String expression, @Nonnull String owner, @Nonnull String nested
	) throws Exception {
		final var marked = """
				class T {
				@interface Ann {}
				static class Chain { class Mid<B> { class Leaf {} } }
				static class Holder { class Inner {} }
				Object m(Object value) {
				return %s;
				}
				}
				""".formatted(expression.replace('/', '\n'));
		final var beforeAnchor = marked.substring(0, marked.indexOf('^'));
		final var events = BaseCheckTest.runCheckInline(PreferImportCheck.class, marked.replace("^", ""));
		assertEquals(
				List.of(
						beforeAnchor.lines().count() + " warning Consider importing the nested type '" + nested
								+ "' instead of qualifying it through '" + owner + "'."
				),
				lines(events)
		);
		assertEquals(beforeAnchor.length() - beforeAnchor.lastIndexOf('\n'), events.getFirst().getColumn());
	}

	@Test
	public void testAppRUseDoesNotLeakBetweenFiles(@Nonnull @TempDir Path dir) throws Exception {
		write(dir.resolve("src/main/AndroidManifest.xml"), "<manifest/>\n");
		write(
				dir.resolve("src/main/java/com/example/app/Other.java"),
				"package com.example.app;\n\nimport android.R;\n\nclass Other {\n}\n"
		);
		final var first = write(
				dir.resolve("src/main/java/com/example/app/First.java"),
				"package com.example.app;\n\nclass First {\n\tandroid.R r;\n\tint main = R.layout.main;\n}\n"
		);
		final var second = write(
				dir.resolve("src/main/java/com/example/app/Second.java"),
				"package com.example.app;\n\nclass Second {\n\tandroid.R r;\n}\n"
		);
		final var violations = BaseCheckTest.runCheckOnFiles(PreferImportCheck.class, List.of(first, second));
		assertEquals(1, violations.size());
		assertEquals(second.getPath(), violations.getFirst().getFileName());
		assertEquals(List.of(rEvent(4, "android.R", false)), lines(violations));
	}

	@Test
	public void testBareUseCensusDoesNotLeakBetweenFiles() throws Exception {
		final var violations = BaseCheckTest.runCheckOnFiles(
				PreferImportCheck.class,
				"preferimport/InputPreferImportBareUseLeakDonor.java",
				"preferimport/InputPreferImportBareUseLeakRecipient.java"
		);
		assertEquals(1, violations.size());
		assertTrue(violations.getFirst().getFileName().endsWith("InputPreferImportBareUseLeakRecipient.java"));
		assertEquals(4, violations.getFirst().getLine());
		assertEquals(SeverityLevel.ERROR, violations.getFirst().getSeverityLevel());
		assertEquals(
				"Use an import instead of fully qualified name 'java.util.List'.", violations.getFirst().getMessage()
		);
	}

	@Test
	public void testBindingDoesNotLeakBetweenFiles() throws Exception {
		final var violations = BaseCheckTest.runCheckOnFiles(
				PreferImportCheck.class,
				"preferimport/InputPreferImportBindingLeakDonor.java",
				"preferimport/InputPreferImportBindingLeakRecipient.java"
		);
		assertEquals(1, violations.size());
		assertTrue(violations.getFirst().getFileName().endsWith("InputPreferImportBindingLeakRecipient.java"));
		assertEquals(4, violations.getFirst().getLine());
		assertEquals(SeverityLevel.ERROR, violations.getFirst().getSeverityLevel());
		assertEquals(
				"Use an import instead of fully qualified name 'java.util.List'.", violations.getFirst().getMessage()
		);
	}

	@Test
	public void testCaseGroupLocalDoesNotReachEarlierGroup() throws Exception {
		final var source = """
				class T {
					int m(int k) {
						switch (k) {
							case 1:
								System.out.println(java.lang.Integer.MAX_VALUE);
							case 2:
								final Object Integer = null;
								System.out.println(Integer);
								return 1;
							default:
								return 0;
						}
					}
				}
				""";
		final var violations = BaseCheckTest.runCheckInline(PreferImportCheck.class, source);
		assertEquals(1, violations.size());
		assertEquals(5, violations.getFirst().getLine());
		assertEquals(SeverityLevel.ERROR, violations.getFirst().getSeverityLevel());
		assertEquals(
				"Use an import instead of fully qualified name 'java.lang.Integer'.", violations.getFirst().getMessage()
		);
	}

	/**
	 * A local an unbraced case group declares stays in scope for the later groups, which the
	 * project's own {@code NoCaseBraces} keeps out of every linted fixture.
	 */
	@ParameterizedTest
	@ValueSource(strings = {
			"""
			class T {
				int m(int k) {
					switch (k) {
						case 1:
							final Object Integer = null;
							System.out.println(Integer);
						case 2:
							return java.lang.Integer.MAX_VALUE;
						default:
							return 0;
					}
				}
			}
			""",
			"""
			class T {
				int m(int k, int j) {
					switch (k) {
						case 1:
							final Object Integer = null;
							System.out.println(Integer);
						case 2:
							switch (j) {
								case 3 -> {
									return java.lang.Integer.MAX_VALUE;
								}
								default -> {
									return 1;
								}
							}
						default:
							return 0;
					}
				}
			}
			"""
	})
	public void testCaseGroupLocalObscuresLaterGroup(@Nonnull String source) throws Exception {
		assertEquals(0, BaseCheckTest.runCheckInline(PreferImportCheck.class, source).size());
	}

	@Test
	public void testCaseGroupLocalOfOtherNameDoesNotObscure() throws Exception {
		final var source = """
				class T {
					int m(int k) {
						switch (k) {
							case 1:
								final Object other = null;
								System.out.println(other);
							case 2:
								return java.lang.Integer.MAX_VALUE;
							default:
								return 0;
						}
					}
				}
				""";
		final var violations = BaseCheckTest.runCheckInline(PreferImportCheck.class, source);
		assertEquals(1, violations.size());
		assertEquals(8, violations.getFirst().getLine());
		assertEquals(SeverityLevel.ERROR, violations.getFirst().getSeverityLevel());
		assertEquals(
				"Use an import instead of fully qualified name 'java.lang.Integer'.", violations.getFirst().getMessage()
		);
	}

	@Test
	public void testCompletesOnDeeplyNestedName() throws Exception {
		final var chain = new StringBuilder("a0");
		for (var i = 1; i < 2000; ++i)
			chain.append(".a").append(i);
		final var source = "class T {\n\t" + chain + " field;\n}\n";
		final var violations = BaseCheckTest.runCheckInline(PreferImportCheck.class, source);
		assertEquals(1, violations.size());
		assertEquals(2, violations.getFirst().getLine());
		assertEquals(SeverityLevel.ERROR, violations.getFirst().getSeverityLevel());
		assertEquals(
				"Use an import instead of fully qualified name '" + chain + "'.", violations.getFirst().getMessage()
		);
	}

	@Test
	public void testDeepSelfQualifiedNameSuppressedWithoutReflection() throws Exception {
		final var name = new StringBuilder("a");
		for (var i = 0; i < 20; ++i)
			name.append(".x").append(i);
		final var source = "class a {\n\t" + name + " f;\n}\n";
		ReflectionUtil.clearCache();
		ReflectionUtil.classForNameCallCount.set(0);
		final var violations = BaseCheckTest.runCheckInline(PreferImportCheck.class, source);
		assertEquals(0, violations.size());
		assertEquals(0, ReflectionUtil.classForNameCallCount.get());
	}

	/**
	 * No import can name a member type of a class in the unnamed package (JLS 7.5), so a file of that
	 * package writing one through that class on the classpath is not flagged at any position, while the
	 * other names on its line still are. Off the classpath that class cannot be resolved: a type
	 * written through it is a warning and an expression through it is not flagged. A name through a
	 * class of a named package is an error as anywhere else.
	 */
	@CsvSource(delimiterString = " => ", nullValues = "none", value = {
			"true => DefaultPackageOuter.Inner site; => none => none",
			"true => Object site = DefaultPackageOuter.Inner.class; => none => none",
			"true => Object site = new DefaultPackageOuter.Inner(); => none => none",
			"true => Object site = DefaultPackageOuter.Inner.make(); => none => none",
			"true => DefaultPackageOuter.Mid.Leaf site; => none => none",
			"true => Comparable<DefaultPackageOuter.Inner> site; => none => none",
			"true => abstract static class Site extends DefaultPackageOuter.Inner {} => none => none",
			"true => java.util.function.Supplier<Object> site = DefaultPackageOuter.Inner::new; => java.util.function.Supplier => error",
			"true => java.util.Map.Entry<String, String> site; => java.util.Map.Entry => error",
			"true => Object site = java.util.Map.Entry.comparingByKey(); => java.util.Map.Entry => error",
			"true => lib.Thing site; => lib.Thing => error",
			"false => DefaultPackageOuter.Inner site; => DefaultPackageOuter.Inner => warning",
			"false => Object site = DefaultPackageOuter.Inner.make(); => none => none"
	})
	@ParameterizedTest
	public void testDefaultPackageClasspathMemberType(
			boolean classpath,
			@Nonnull String member,
			@Nullable String qualified,
			@Nullable String severity,
			@Nonnull @TempDir Path dir
	) throws Exception {
		final var jars = List.of(TestJars.jar(dir, "defaultpackage"), TestJars.jar(dir, "lib"));
		final var expected = new ArrayList<String>();
		if ("error".equals(severity))
			expected.add("2 error Use an import instead of fully qualified name '" + qualified + "'.");
		else if ("warning".equals(severity))
			expected.add("2 warning " + MSG_UNREADABLE_PREFIX + qualified + MSG_UNREADABLE_SUFFIX);
		try (var scope = classpath ? ProjectTypes.enter(new ProjectClasspathFile(List.of(), jars)) : null) {
			assertEquals(
					expected,
					lines(BaseCheckTest.runCheckInline(PreferImportCheck.class, "class T {\n\t" + member + "\n}\n"))
			);
		}
	}

	/**
	 * A file without a package sees the public and protected fields of a classpath supertype in
	 * another package, never its package-private or private ones.
	 */
	@CsvSource({
			"Boolean, TRUE, true",
			"Byte, MAX_VALUE, false",
			"Character, MAX_VALUE, false",
			"Double, MAX_VALUE, false",
			"Float, MAX_VALUE, true",
			"Integer, MAX_VALUE, true",
			"Long, MAX_VALUE, true",
			"Short, MAX_VALUE, false"
	})
	@ParameterizedTest
	public void testDefaultPackageInheritedFieldVisibility(
			@Nonnull String field, @Nonnull String member, boolean obscured
	) throws Exception {
		final var source = """
				import com.etk2000.checkstyle.testhelpers.ClasspathScopeBase;

				class T extends ClasspathScopeBase {
					Object m() {
						return java.lang.%s.%s;
					}
				}
				""".formatted(field, member);
		assertReportedUnlessObscured(source, 5, "java.lang." + field, obscured);
	}

	@Test
	public void testDefaultPackageSiblingCollisionNotReported(@TempDir Path dir) throws Exception {
		TestResources.writeScenario("preferimport", "default_package_sibling_collision", dir);
		assertEquals(
				List.of(), BaseCheckTest.runCheckOnDiskFile(PreferImportCheck.class, dir.resolve("Main.java").toFile())
		);
	}

	/** A file without a package sees, through a static on-demand import, only the public static fields. */
	@CsvSource({
			"Boolean, TRUE, true",
			"Byte, MAX_VALUE, false",
			"Character, MAX_VALUE, false",
			"Double, MAX_VALUE, false",
			"Float, MAX_VALUE, false",
			"Integer, MAX_VALUE, false",
			"Long, MAX_VALUE, false",
			"Short, MAX_VALUE, false"
	})
	@ParameterizedTest
	public void testDefaultPackageStaticImportOnDemandVisibility(
			@Nonnull String field, @Nonnull String member, boolean obscured
	) throws Exception {
		final var source = """
				import static com.etk2000.checkstyle.testhelpers.ClasspathScopeBase.*;

				class T {
					Object m() {
						return java.lang.%s.%s;
					}
				}
				""".formatted(field, member);
		assertReportedUnlessObscured(source, 5, "java.lang." + field, obscured);
	}

	/** A file declared in this project's own package sees its classes, so {@code PreferImportFixer} takes the name. */
	@Test
	public void testDependencyPackageCleanFile() throws Exception {
		assertEquals(
				List.of(),
				BaseCheckTest.runCheck(PreferImportCheck.class, "preferimport/dependencypackage/cases.clean.java")
		);
	}

	@Test
	public void testDepthCapWithTypeRootForcesOldMessage() throws Exception {
		final var name = new StringBuilder("Map");
		for (var i = 1; i <= 17; ++i)
			name.append(".a").append(i);
		final var source = "import java.util.Map;\nclass T {\n\t" + name + " f;\n}\n";
		final var violations = BaseCheckTest.runCheckInline(PreferImportCheck.class, source);
		assertEquals(1, violations.size());
		assertEquals(3, violations.getFirst().getLine());
		assertEquals(SeverityLevel.WARNING, violations.getFirst().getSeverityLevel());
		assertEquals(
				"Consider an import instead of fully qualified name '" + name
						+ "'; a class this file cannot read may give the short name another meaning.",
				violations.getFirst().getMessage()
		);
	}

	@Test
	public void testEnclosingSelfQualAtCeilingSuppressesWithoutReflection() throws Exception {
		final var name = new StringBuilder("a");
		for (var i = 1; i <= 16; ++i)
			name.append(".x").append(i);
		final var source = "class a {\n\t" + name + " f;\n}\n";
		ReflectionUtil.clearCache();
		ReflectionUtil.classForNameCallCount.set(0);
		final var violations = BaseCheckTest.runCheckInline(PreferImportCheck.class, source);
		assertEquals(0, violations.size());
		assertEquals(0, ReflectionUtil.classForNameCallCount.get());
	}

	@Test
	public void testEnclosingSelfQualOverCeilingSuppressesWithoutReflection() throws Exception {
		final var name = new StringBuilder("a");
		for (var i = 1; i <= 17; ++i)
			name.append(".x").append(i);
		final var source = "class a {\n\t" + name + " f;\n}\n";
		ReflectionUtil.clearCache();
		ReflectionUtil.classForNameCallCount.set(0);
		final var violations = BaseCheckTest.runCheckInline(PreferImportCheck.class, source);
		assertEquals(0, violations.size());
		assertEquals(0, ReflectionUtil.classForNameCallCount.get());
	}

	@Test
	public void testGenericOuterNestedTypeReportsOwnerPrefix() throws Exception {
		final var source = "class T {\n\tjava.util.Map<String, Integer>.Entry e;\n}\n";
		final var violations = BaseCheckTest.runCheckInline(PreferImportCheck.class, source);
		assertEquals(1, violations.size());
		assertEquals(2, violations.getFirst().getLine());
		assertEquals(SeverityLevel.ERROR, violations.getFirst().getSeverityLevel());
		assertEquals(
				"Use an import instead of fully qualified name 'java.util.Map'.", violations.getFirst().getMessage()
		);
	}

	/** Slices run from a temporary copy, which has no same-package sibling next to it. */
	@Test
	public void testGenericSiblingRootReportsParameterisedMiddleAsNested() throws Exception {
		final var expected = List.of(
				"4 WARNING Consider importing the nested type 'Leaf' instead of qualifying it through 'InputPreferImportGenericSibling.Mid'.",
				"8 WARNING Consider importing the nested type 'Mid' instead of qualifying it through 'InputPreferImportGenericSibling'."
		);
		final var actual = new ArrayList<String>();
		for (var event : BaseCheckTest.runCheckOnFiles(PreferImportCheck.class, "preferimport/InputPreferImportGenericSiblingUser.java"))
			actual.add(event.getLine() + " " + event.getSeverityLevel().name() + " " + event.getMessage());
		assertEquals(expected, actual);
	}

	/**
	 * A class literal inside a listed annotation is not reported where the annotation is matched
	 * through a star import, which the full lint bars from fixtures, or through an explicit
	 * {@code value =}, which RedundantAnnotationSyntax bars.
	 */
	@ParameterizedTest
	@ValueSource(strings = {
			"""
			import com.etk2000.jia.*;

			@Import(type = java.util.Random.class, as = "R")
			class T {}
			""",
			"""
			import com.etk2000.jia.*;

			@Imports({@Import(type = java.util.Set.class, as = "A"), @Import(type = java.util.Map.class, as = "B")})
			class T {}
			""",
			"""
			import com.etk2000.jia.Import;
			import com.etk2000.jia.Imports;

			@Imports(value = {@Import(type = java.util.Queue.class, as = "Q")})
			class T {}
			"""
	})
	public void testIgnoredAnnotationLiteralNotReported(@Nonnull String source) throws Exception {
		assertEquals(List.of(), BaseCheckTest.runCheckInline(PreferImportCheck.class, source));
	}

	@Test
	public void testIgnoredAnnotationSamePackageCleanFile() throws Exception {
		assertEquals(
				List.of(), BaseCheckTest.runCheck(PreferImportCheck.class, "preferimport/jiapackage/cases.clean.java")
		);
	}

	/**
	 * A star import matches only the listed annotation's own package, and a single-type import of
	 * another {@code Import} outranks it.
	 */
	@ParameterizedTest
	@ValueSource(strings = {
			"""
			import com.other.*;

			@Import(type = java.util.Random.class, as = "R")
			class T {}
			""",
			"""
			import com.etk2000.jia.*;
			import com.other.Import;

			@Import(type = java.util.Random.class, as = "R")
			class T {}
			"""
	})
	public void testIgnoredAnnotationStarImportLiteralReported(@Nonnull String source) throws Exception {
		final var violations = BaseCheckTest.runCheckInline(PreferImportCheck.class, source);
		assertEquals(1, violations.size());
		assertEquals(
				source.substring(0, source.indexOf("@Import")).split("\n", -1).length, violations.getFirst().getLine()
		);
		assertEquals(SeverityLevel.ERROR, violations.getFirst().getSeverityLevel());
		assertEquals(
				"Use an import instead of fully qualified name 'java.util.Random'.", violations.getFirst().getMessage()
		);
	}

	/**
	 * Only the nearest enclosing body that has a member type of the name decides: one that passes
	 * down the qualified type itself is reported even inside a body passing down another, an
	 * unreadable one warns even when a body further out reads. Two different member types of the
	 * name reach the body as a find.
	 */
	@CsvSource(delimiterString = " => ", value = {
			"abstract class T implements java.util.concurrent.Future<String> { static class Worker extends Thread { java.lang.Thread.State site; } } => error",
			"abstract class T implements java.util.concurrent.Future<String> { static class Sub extends Missing { java.lang.Thread.State site; } } => warning",
			"class T extends Missing { abstract static class Task implements java.util.concurrent.Future<String> { java.lang.Thread.State site; } } => silent",
			"abstract class T implements java.util.concurrent.Future<String> { static class Nested { java.lang.Thread.State site; } } => silent",
			"abstract class T extends com.etk2000.checkstyle.testhelpers.ClasspathThreadFuture { java.lang.Thread.State site; } => silent",
			"abstract class T extends Thread implements java.util.concurrent.Future<String> { java.lang.Thread.State site; } => silent"
	})
	@ParameterizedTest
	public void testInheritedMemberTypeAtNearestBody(@Nonnull String source, @Nonnull String outcome) throws Exception {
		assertSiteOutcome(source, "java.lang.Thread.State", outcome);
	}

	@Test
	public void testInheritedMemberTypeOutranksSingleTypeImport() throws Exception {
		final var source = """
				import com.etk2000.checkstyle.testhelpers.ClasspathGenericOuter.Inner;
				import com.etk2000.checkstyle.testhelpers.ClasspathScopeOuter;

				class T extends ClasspathScopeOuter {
					static class Sub extends Inner {
						Thread current() {
							return java.lang.Thread.currentThread();
						}
					}
				}
				""";
		assertEquals(0, BaseCheckTest.runCheckInline(PreferImportCheck.class, source).size());
	}

	/**
	 * A supertype's simple name reads as a single-type import, then a static member type a single
	 * static import brings in, then the package, on-demand imports and {@code java.lang}.
	 * {@code imports} holds the file's import lines separated by {@code |}.
	 */
	@CsvSource({
			"import static java.awt.geom.Point2D.Double;, Double, java.lang.Float, silent",
			"import static java.awt.geom.Point2D.Double;, Double, java.awt.geom.Point2D.Float, error",
			"import static com.etk2000.checkstyle.testhelpers.ClasspathStaticImportShadows.Exception;, Exception, java.lang.Thread.State, error",
			"import static com.etk2000.checkstyle.testhelpers.ClasspathStaticImportShadows.Number;, Number, java.lang.Thread.State, error",
			"import java.lang.Exception;|import static com.etk2000.checkstyle.testhelpers.ClasspathStaticImportShadows.Exception;, Exception, java.lang.Thread.State, error",
			"import java.lang.Thread;|import static com.unknown.Missing.Thread;, Thread, java.util.concurrent.Future.State, silent",
			"import static com.unknown.Missing.Thread;, Thread, java.util.concurrent.Future.State, warning",
			"import static com.etk2000.checkstyle.testhelpers.ClasspathThreadFuture.State;, State, java.lang.Thread.State, warning",
			"import static java.awt.geom.Point2D.Float;, Thread, java.util.concurrent.Future.State, silent",
			"import static com.etk2000.checkstyle.testhelpers.ClasspathStaticImportShadows.Double;|import static java.awt.geom.Point2D.Double;, Double, java.lang.Float, silent",
			"import static java.awt.geom.Point2D.Double;|import static com.etk2000.checkstyle.testhelpers.ClasspathStaticImportShadows.Double;, Double, java.lang.Float, silent",
			"import java.awt.geom.Point2D.Double;|import static com.unknown.Missing.Double;, Double, java.lang.Float, silent",
			"import java.awt.geom.Point2D.*;|import static com.unknown.Missing.Double;, Double, java.lang.Float, warning",
			"import static com.etk2000.checkstyle.testhelpers.ClasspathStaticImportShadows.Thread;, Thread, java.util.concurrent.Future.State, error",
			"import static com.unknown.Missing.Double;|import static java.awt.geom.Point2D.Double;, Double, java.lang.Float, silent",
			"import static java.awt.geom.Point2D.Double;|import static com.unknown.Missing.Double;, Double, java.lang.Float, silent"
	})
	@ParameterizedTest
	public void testInheritedMemberTypeThroughStaticImportedSupertype(
			@Nonnull String imports, @Nonnull String supertype, @Nonnull String qualifiedName, @Nonnull String outcome
	) throws Exception {
		assertSiteOutcome(
				imports.replace('|', '\n') + "\nclass T extends " + supertype + " {\n\t" + qualifiedName
						+ " site;\n}\n",
				qualifiedName,
				outcome
		);
	}

	@Test
	public void testJustUnderDepthCapWithTypeRootIsNested() throws Exception {
		final var name = new StringBuilder("Map");
		for (var i = 1; i <= 16; ++i)
			name.append(".a").append(i);
		final var full = name.toString();
		final var source = "import java.util.Map;\nclass T {\n\t" + full + " f;\n}\n";
		final var violations = BaseCheckTest.runCheckInline(PreferImportCheck.class, source);
		assertEquals(1, violations.size());
		assertEquals(3, violations.getFirst().getLine());
		assertEquals(SeverityLevel.WARNING, violations.getFirst().getSeverityLevel());
		final var qualifier = full.substring(0, full.lastIndexOf('.'));
		assertEquals(
				"Consider importing the nested type 'a16' instead of qualifying it through '" + qualifier + "'.",
				violations.getFirst().getMessage()
		);
	}

	@Test
	public void testLastSegmentArgsOverDotCeilingReportsWholeName() throws Exception {
		final var name = new StringBuilder("a");
		for (var i = 1; i <= 17; ++i)
			name.append(".x").append(i);
		name.append(".Outer.Inner");
		final var source = "class T {\n\t" + name + "<String> f;\n}\n";
		final var violations = BaseCheckTest.runCheckInline(PreferImportCheck.class, source);
		assertEquals(1, violations.size());
		assertEquals(2, violations.getFirst().getLine());
		assertEquals(SeverityLevel.ERROR, violations.getFirst().getSeverityLevel());
		assertEquals(
				"Use an import instead of fully qualified name '" + name + "'.", violations.getFirst().getMessage()
		);
	}

	/** NoFinalParameters bars a {@code final} parameter from the fixtures. */
	@Test
	public void testMultiCatchFinalParameterReportsEveryAlternative() throws Exception {
		assertEquals(
				List.of(
						"6 error Use an import instead of fully qualified name 'java.io.UncheckedIOException'.",
						"6 error Use an import instead of fully qualified name 'java.util.NoSuchElementException'."
				),
				lines(BaseCheckTest.runCheckInline(PreferImportCheck.class, """
						class T {
							void m() {
								try {
									run();
								}
								catch (final java.io.UncheckedIOException | java.util.NoSuchElementException e) {
									log(e);
								}
							}
						}
						"""))
		);
	}

	@Test
	public void testMultiFqnCensusDoesNotLeakBetweenFiles() throws Exception {
		final var violations = BaseCheckTest.runCheckOnFiles(
				PreferImportCheck.class,
				"preferimport/InputPreferImportMultiFqnLeakDonor.java",
				"preferimport/InputPreferImportMultiFqnLeakRecipient.java"
		);
		assertEquals(2, violations.size());
		assertTrue(violations.getFirst().getFileName().endsWith("InputPreferImportMultiFqnLeakDonor.java"));
		assertEquals(4, violations.getFirst().getLine());
		assertEquals(SeverityLevel.ERROR, violations.getFirst().getSeverityLevel());
		assertEquals(
				"Use an import instead of fully qualified name 'com.a.Widget'.", violations.getFirst().getMessage()
		);
		assertTrue(violations.get(1).getFileName().endsWith("InputPreferImportMultiFqnLeakRecipient.java"));
		assertEquals(4, violations.get(1).getLine());
		assertEquals(SeverityLevel.ERROR, violations.get(1).getSeverityLevel());
		assertEquals("Use an import instead of fully qualified name 'com.b.Widget'.", violations.get(1).getMessage());
	}

	/**
	 * The homonym census groups a file's reports by simple name in one pass, so a file of {@code size}
	 * homonyms, each silencing the others, takes work linear in {@code size}. They share one simple
	 * name, so the scope lookup answers each from the one memoized member type lookup, and only the
	 * census grows.
	 */
	@Scaling
	@Test
	public void testMultiFqnCensusScalesLinearly() throws Exception {
		final var tokens =
				Arrays.stream(new PreferImportCheck().getDefaultTokens()).boxed().collect(Collectors.toSet());
		assertScalesLinearly(
				128,
				1024,
				size -> {
					final var source = new StringBuilder("class P {\n");
					for (var i = 0; i < size; ++i)
						source.append("\tcom.p%d.Widget w%d;\n".formatted(i, i));
					final var text =
							new FileText(new File("P.java"), List.of(source.append('}').toString().split("\n")));
					return Map.entry(text, JavaParser.parseFileText(text, JavaParser.Options.WITHOUT_COMMENTS));
				},
				(size, input) -> {
					final var check = new PreferImportCheck();
					check.setFileContents(new FileContents(input.getKey()));
					ReflectionUtil.clearCache();
					final var start = WorkCounter.count();
					check.beginTree(input.getValue());
					for (var node : AstQuery.collectMatching(input.getValue(), node -> tokens.contains(node.getType())))
						check.visitToken(node);
					check.finishTree(input.getValue());
					final var work = WorkCounter.count() - start;
					assertEquals(Set.of(), check.getViolations());
					return work;
				}
		);
	}

	/**
	 * A member type a nearer body inherits, from a classpath supertype, through a same-file one, or
	 * from a same-file one, outranks a top-level type of the file. Every line marked {@code flagged}
	 * reports its {@code java.lang} qualifier as the error, and nothing else reports.
	 */
	@ParameterizedTest
	@ValueSource(strings = {
			"""
			import com.etk2000.checkstyle.testhelpers.ClasspathScopeBase;
			import com.etk2000.checkstyle.testhelpers.ClasspathScopeOuter;
			class T {
				static class Mid extends ClasspathScopeOuter {
					static class Sub extends Inner {
						Thread current() {
							return java.lang.Thread.currentThread();
						}
						long max() {
							return java.lang.Long.MAX_VALUE; // flagged
						}
					}
				}
			}
			class Inner extends ClasspathScopeBase {}
			""",
			"""
			import com.etk2000.checkstyle.testhelpers.ClasspathScopeBase;
			import com.etk2000.checkstyle.testhelpers.ClasspathScopeOuter;
			class T {
				static class Base extends ClasspathScopeOuter {}
				static class Mid extends Base {
					static class Sub extends Inner {
						Thread current() {
							return java.lang.Thread.currentThread();
						}
						long max() {
							return java.lang.Long.MAX_VALUE; // flagged
						}
					}
				}
			}
			class Inner extends ClasspathScopeBase {}
			""",
			"""
			import com.etk2000.checkstyle.testhelpers.ClasspathScopeBase;
			import com.etk2000.checkstyle.testhelpers.ClasspathScopeConstants;
			class T {
				static class Mid extends MidBase {
					static class Sub extends Inner {
						Thread current() {
							return java.lang.Thread.currentThread(); // flagged
						}
						long max() {
							return java.lang.Long.MAX_VALUE; // flagged
						}
						String separator() {
							return java.lang.System.lineSeparator();
						}
					}
				}
				static class MidBase {
					static class Inner implements ClasspathScopeConstants {}
				}
			}
			class Inner extends ClasspathScopeBase {}
			"""
	})
	public void testNearerInheritedMemberTypeOutranksTopLevelType(@Nonnull String source) throws Exception {
		final var lines = source.split("\n", -1);
		final var expected = new ArrayList<String>();
		for (var i = 0; i < lines.length; ++i) {
			if (lines[i].endsWith("// flagged")) {
				final var qualified = lines[i].substring(
						lines[i].indexOf("java.lang."),
						lines[i].indexOf('.', lines[i].indexOf("java.lang.") + "java.lang.".length())
				);
				expected.add((i + 1) + " ERROR Use an import instead of fully qualified name '" + qualified + "'.");
			}
		}
		final var actual = new ArrayList<String>();
		for (var event : BaseCheckTest.runCheckInline(PreferImportCheck.class, source))
			actual.add(event.getLine() + " " + event.getSeverityLevel().name() + " " + event.getMessage());
		assertEquals(expected, actual);
	}

	@Test
	public void testParameterisedOwnerThroughWildcardImportNotReported() throws Exception {
		final var source = "import java.util.*;\nclass T {\n\tMap<String, Integer>.Entry e;\n}\n";
		assertEquals(0, BaseCheckTest.runCheckInline(PreferImportCheck.class, source).size());
	}

	@Test
	public void testParameterisedPrefixOverCeilingSelfQualWithoutReflection() throws Exception {
		final var prefix = new StringBuilder("a");
		for (var i = 1; i <= 17; ++i)
			prefix.append(".x").append(i);
		final var source = "class a {\n\t" + prefix + ".Outer<String>.Inner f;\n}\n";
		ReflectionUtil.clearCache();
		ReflectionUtil.classForNameCallCount.set(0);
		final var violations = BaseCheckTest.runCheckInline(PreferImportCheck.class, source);
		assertEquals(0, violations.size());
		assertEquals(0, ReflectionUtil.classForNameCallCount.get());
	}

	@Test
	public void testParameterisedPrefixOverDotCeilingReportsPrefix() throws Exception {
		final var prefix = new StringBuilder("a");
		for (var i = 1; i <= 17; ++i)
			prefix.append(".x").append(i);
		prefix.append(".Outer");
		final var source = "class T {\n\t" + prefix + "<String>.Inner f;\n}\n";
		final var violations = BaseCheckTest.runCheckInline(PreferImportCheck.class, source);
		assertEquals(1, violations.size());
		assertEquals(2, violations.getFirst().getLine());
		assertEquals(SeverityLevel.ERROR, violations.getFirst().getSeverityLevel());
		assertEquals(
				"Use an import instead of fully qualified name '" + prefix + "'.", violations.getFirst().getMessage()
		);
	}

	/**
	 * Declarations other checks bar from fixtures: a typed lambda parameter (LambdaParameterType), and a
	 * local, a for-each variable and a resource whose type {@code var} could replace (PreferVar).
	 */
	@CsvSource(delimiter = '|', value = {
			"Consumer<Object> lambda = (%1$s item) -> {};|Box<String>.Item|false",
			"Consumer<Object> lambda = (%1$s item) -> {};|com.foo.Outer<String>.Inner|true",
			"void local() { final %1$s copy = null; }|Box<String>.Item|false",
			"void local() { final %1$s copy = null; }|com.foo.Outer<String>.Inner|true",
			"void loop(Iterable<?> items) { for (%1$s item : items) {} }|Box<String>.Item|false",
			"void loop(Iterable<?> items) { for (%1$s item : items) {} }|com.foo.Outer<String>.Inner|true",
			"void resource() throws Exception { try (%1$s r = null) {} }|Box<String>.Item|false",
			"void resource() throws Exception { try (%1$s r = null) {} }|com.foo.Outer<String>.Inner|true"
	})
	@ParameterizedTest
	public void testParameterisedQualifierInPositionsFixturesBar(
			@Nonnull String declaration, @Nonnull String type, boolean reported
	) throws Exception {
		final var source = "import java.util.function.Consumer;\nclass T {\n\tstatic class Box<V> {\n\t\tclass Item {}\n\t}\n\t"
				+ declaration.formatted(type) + "\n}\n";
		final var actual = new ArrayList<String>();
		for (var event : BaseCheckTest.runCheckInline(PreferImportCheck.class, source))
			actual.add(event.getLine() + " " + event.getSeverityLevel().name() + " " + event.getMessage());
		assertEquals(
				reported
						? List.of("6 ERROR Use an import instead of fully qualified name 'com.foo.Outer'.")
						: List.of(),
				actual
		);
	}

	/**
	 * A static import of a class this file declares brings in the static member types it declares or
	 * inherits; a non-static one it declares hides the static member type of its supertype, so the
	 * name is left to {@code java.lang}.
	 */
	@CsvSource({
			"class Double {}, error",
			"static class Double {}, silent"
	})
	@ParameterizedTest
	public void testSameFileStaticImportOwnerOwnMemberType(
			@Nonnull String member, @Nonnull String outcome
	) throws Exception {
		assertSiteOutcome(
				"package p;\nimport static p.T.Holder.*;\nimport java.awt.geom.Point2D;\nclass T {\n\tjava.lang.Double site;\n\n\tabstract static class Holder extends Point2D {\n\t\t" + member + "\n\t}\n}\n",
				"java.lang.Double",
				outcome
		);
	}

	@Test
	public void testSamePackageClasspathRootIsNested() throws Exception {
		final var source = "package com.etk2000.checkstyle;\nclass T {\n\tLineText.Foo f;\n}\n";
		final var violations = BaseCheckTest.runCheckInline(PreferImportCheck.class, source);
		assertEquals(1, violations.size());
		assertEquals(3, violations.getFirst().getLine());
		assertEquals(SeverityLevel.WARNING, violations.getFirst().getSeverityLevel());
		assertEquals(
				"Consider importing the nested type 'Foo' instead of qualifying it through 'LineText'.",
				violations.getFirst().getMessage()
		);
	}

	@Test
	public void testSamePackageSiblingCollisionNotReported(@TempDir Path dir) throws Exception {
		TestResources.writeScenario("preferimport", "same_package_sibling_collision", dir);
		assertEquals(
				List.of(), BaseCheckTest.runCheckOnDiskFile(PreferImportCheck.class, dir.resolve("Main.java").toFile())
		);
	}

	@Test
	public void testScopeDoesNotLeakBetweenFiles() throws Exception {
		final var violations = BaseCheckTest.runCheckOnFiles(
				PreferImportCheck.class,
				"preferimport/InputPreferImportScopeLeakDonor.java",
				"preferimport/InputPreferImportScopeLeakRecipient.java"
		);
		assertEquals(1, violations.size());
		assertTrue(violations.getFirst().getFileName().endsWith("InputPreferImportScopeLeakRecipient.java"));
		assertEquals(5, violations.getFirst().getLine());
		assertEquals(SeverityLevel.ERROR, violations.getFirst().getSeverityLevel());
		assertEquals(
				"Use an import instead of fully qualified name 'java.lang.Boolean'.", violations.getFirst().getMessage()
		);
	}

	@Test
	public void testShortParameterisedPrefixInLongNameUsesReflection() throws Exception {
		final var name = new StringBuilder("a.x1.x2.Outer<String>");
		for (var i = 3; i <= 17; ++i)
			name.append(".x").append(i);
		final var source = "class b {\n\tstatic class a {}\n\n\t" + name + ".Inner f;\n}\n";
		ReflectionUtil.clearCache();
		ReflectionUtil.classForNameCallCount.set(0);
		final var violations = BaseCheckTest.runCheckInline(PreferImportCheck.class, source);
		assertNotEquals(0, ReflectionUtil.classForNameCallCount.get());
		assertEquals(1, violations.size());
		assertEquals(4, violations.getFirst().getLine());
		assertEquals(SeverityLevel.WARNING, violations.getFirst().getSeverityLevel());
		assertEquals(
				"Consider importing the nested type 'Outer' instead of qualifying it through 'a.x1.x2'.",
				violations.getFirst().getMessage()
		);
	}

	@Test
	public void testSiblingSourceFileLowercaseRootSkipsProbe() throws Exception {
		final var dir = Files.createTempDirectory("preferimport-sibling-lower");
		try {
			Files.writeString(dir.resolve("foo.java"), "class foo {\n\tstatic class Nested {}\n}\n");
			final var main = dir.resolve("Main.java");
			Files.writeString(main, "class Main {\n\tfoo.Nested field;\n}\n");
			final var violations = BaseCheckTest.runCheckOnDiskFile(PreferImportCheck.class, main.toFile());
			assertEquals(1, violations.size());
			assertEquals(2, violations.getFirst().getLine());
			assertEquals(SeverityLevel.ERROR, violations.getFirst().getSeverityLevel());
			assertEquals(
					"Use an import instead of fully qualified name 'foo.Nested'.", violations.getFirst().getMessage()
			);
		}
		finally {
			Files.deleteIfExists(dir.resolve("foo.java"));
			Files.deleteIfExists(dir.resolve("Main.java"));
			Files.deleteIfExists(dir);
		}
	}

	@Test
	public void testSiblingSourceFileRootIsNested() throws Exception {
		final var dir = Files.createTempDirectory("preferimport-sibling");
		try {
			Files.writeString(dir.resolve("Sibling.java"), "class Sibling {\n\tstatic class Nested {}\n}\n");
			final var main = dir.resolve("Main.java");
			Files.writeString(main, "class Main {\n\tSibling.Nested field;\n}\n");
			final var violations = BaseCheckTest.runCheckOnDiskFile(PreferImportCheck.class, main.toFile());
			assertEquals(1, violations.size());
			assertEquals(2, violations.getFirst().getLine());
			assertEquals(SeverityLevel.WARNING, violations.getFirst().getSeverityLevel());
			assertEquals(
					"Consider importing the nested type 'Nested' instead of qualifying it through 'Sibling'.",
					violations.getFirst().getMessage()
			);
		}
		finally {
			Files.deleteIfExists(dir.resolve("Sibling.java"));
			Files.deleteIfExists(dir.resolve("Main.java"));
			Files.deleteIfExists(dir);
		}
	}

	@Test
	public void testSiblingSourceMemoDoesNotLeakBetweenFiles(@TempDir Path dir) throws Exception {
		final var shadowed = Files.createDirectory(dir.resolve("shadowed"));
		final var plain = Files.createDirectory(dir.resolve("plain"));
		Files.writeString(shadowed.resolve("Stack.java"), "class Stack {\n}\n");
		final var source = "class Main {\n\tjava.util.Stack<String> stack;\n}\n";
		Files.writeString(shadowed.resolve("Main.java"), source);
		Files.writeString(plain.resolve("Main.java"), source);
		final var violations = BaseCheckTest.runCheckOnFiles(
				PreferImportCheck.class,
				List.of(shadowed.resolve("Main.java").toFile(), plain.resolve("Main.java").toFile())
		);
		assertEquals(1, violations.size());
		assertEquals(plain.resolve("Main.java").toString(), violations.getFirst().getFileName());
		assertEquals(2, violations.getFirst().getLine());
		assertEquals(SeverityLevel.ERROR, violations.getFirst().getSeverityLevel());
		assertEquals(
				"Use an import instead of fully qualified name 'java.util.Stack'.", violations.getFirst().getMessage()
		);
	}

	/** The checked file {@code Stack.java} declares no {@code Stack}, so its own name proves no same-package type. */
	@Test
	public void testSiblingSourceProbeIgnoresCheckedFile(@TempDir Path dir) throws Exception {
		final var file = dir.resolve("Stack.java");
		Files.writeString(file, "class Holder {\n\tjava.util.Stack<String> stack;\n}\n");
		final var violations = BaseCheckTest.runCheckOnDiskFile(PreferImportCheck.class, file.toFile());
		assertEquals(1, violations.size());
		assertEquals(2, violations.getFirst().getLine());
		assertEquals(SeverityLevel.ERROR, violations.getFirst().getSeverityLevel());
		assertEquals(
				"Use an import instead of fully qualified name 'java.util.Stack'.", violations.getFirst().getMessage()
		);
	}

	/** The checked file {@code Thread.java} declares no {@code Thread}, so a {@code java.lang.Thread} qualifying a call is still reported. */
	@Test
	public void testSiblingSourceProbeIgnoresCheckedFileForExpressionQualifier(@TempDir Path dir) throws Exception {
		final var file = dir.resolve("Thread.java");
		Files.writeString(file, "class Holder {\n\tObject current = java.lang.Thread.currentThread();\n}\n");
		final var violations = BaseCheckTest.runCheckOnDiskFile(PreferImportCheck.class, file.toFile());
		assertEquals(1, violations.size());
		assertEquals(2, violations.getFirst().getLine());
		assertEquals(SeverityLevel.ERROR, violations.getFirst().getSeverityLevel());
		assertEquals(
				"Use an import instead of fully qualified name 'java.lang.Thread'.", violations.getFirst().getMessage()
		);
	}

	/** {@code imports} holds the file's import lines separated by {@code |}. */
	@CsvSource({
			"import static java.awt.geom.Point2D.*;|import static java.lang.Math.*;, java.lang.Double, silent",
			"import static java.lang.Math.*;|import static java.awt.geom.Point2D.*;, java.lang.Double, silent",
			"import static com.unknown.Missing.*;|import static java.awt.geom.Point2D.*;, java.lang.Double, silent",
			"import static java.awt.geom.Point2D.*;|import static com.unknown.Missing.*;, java.lang.Double, silent",
			"import static java.lang.Math.*;|import static com.unknown.Missing.*;, java.lang.Double, warning",
			"import static com.unknown.Missing.*;|import static java.lang.Math.*;, java.lang.Double, warning",
			"import static com.etk2000.checkstyle.testhelpers.ClasspathScopeBase.Boolean;, java.lang.Boolean, error",
			"import static java.lang.Thread.State;, java.lang.Thread.State, error",
			"import static java.lang.Thread.*;, java.lang.Thread.State, error",
			"import static java.lang.Thread.*;, java.util.concurrent.Future.State, silent",
			"import static java.awt.geom.Point2D.Double.*;, java.lang.Float, silent",
			"import static com.etk2000.checkstyle.testhelpers.ClasspathThreadFuture.*;, java.lang.Thread.State, silent"
	})
	@ParameterizedTest
	public void testStaticImportedMemberType(
			@Nonnull String imports, @Nonnull String qualifiedName, @Nonnull String outcome
	) throws Exception {
		assertSiteOutcome(
				imports.replace('|', '\n') + "\nclass T {\n\t" + qualifiedName + " site;\n}\n", qualifiedName, outcome
		);
	}

	/**
	 * A subclass inherits the non-static {@code Double} a static import does not bring in, whichever
	 * site is judged first.
	 */
	@ParameterizedTest
	@ValueSource(strings = {
			"class T extends ClasspathMemberTypes { java.lang.Double inherited; }|class U { java.lang.Double site; }",
			"class U { java.lang.Double site; }|class T extends ClasspathMemberTypes { java.lang.Double inherited; }"
	})
	public void testStaticOnlyAndInheritedMemberTypeProbesDoNotShareAnswers(@Nonnull String classes) throws Exception {
		final var source = """
				import static com.etk2000.checkstyle.testhelpers.ClasspathMemberTypes.*;

				import com.etk2000.checkstyle.testhelpers.ClasspathMemberTypes;

				""" + classes.replace('|', '\n') + "\n";
		assertSiteOutcome(source, "java.lang.Double", "error");
	}

	/** A supertype named through a member type of a class that inherits back from it, which only invalid code has, reads as unknown. */
	@Test
	public void testSupertypeCycleThroughMemberTypeTerminates() throws Exception {
		final var source = """
				class T {
					static class A extends B.Inner {
						int max() {
							return java.lang.Integer.MAX_VALUE;
						}
					}
					static class B extends A {}
				}
				""";
		final var actual = new ArrayList<String>();
		for (var event : BaseCheckTest.runCheckInline(PreferImportCheck.class, source))
			actual.add(event.getLine() + " " + event.getSeverityLevel().name() + " " + event.getMessage());
		assertEquals(
				List.of(
						"2 WARNING Consider importing the nested type 'Inner' instead of qualifying it through 'B'.",
						"4 WARNING " + MSG_UNREADABLE_PREFIX + "java.lang.Integer" + MSG_UNREADABLE_SUFFIX
				),
				actual
		);
	}

	/** Only invalid code names a supertype through an ambiguous inherited member type; the walk then cannot read it. */
	@Test
	public void testSupertypeNamedThroughAnAmbiguousInheritedMemberTypeWarns() throws Exception {
		final var source = """
				import com.etk2000.checkstyle.testhelpers.ClasspathThreadFuture;

				abstract class T extends ClasspathThreadFuture {
					static class Inner extends State {
						int max() {
							return java.lang.Integer.MAX_VALUE;
						}
					}
				}
				""";
		assertSingleWarning(source, "java.lang.Integer", "java.lang.Integer");
	}

	@Test
	public void testSupertypeNamedThroughAnInheritedMemberTypeIsRead() throws Exception {
		final var source = """
				abstract class T extends Thread {
					static class Inner extends State {
						int max() {
							return java.lang.Integer.MAX_VALUE;
						}
					}
				}
				""";
		assertReportedUnlessObscured(source, 4, "java.lang.Integer", false);
	}

	@Test
	public void testSupertypeWalkToAClasspathFieldDoesNotOverflow() throws Exception {
		final var lines = SupertypeChain.build(
				"preferimport/InputSupertypeChainClasspathField.java", SupertypeChain.DEEP, "", ""
		);
		final var violations = SupertypeChain.onSmallStack(() ->
				BaseCheckTest.runCheckInline(PreferImportCheck.class, String.join("\n", lines))
		);
		assertEquals(1, violations.size());
		assertEquals(SupertypeChain.lineContaining(lines, "java.lang.Thread") + 1, violations.getFirst().getLine());
		assertEquals(SeverityLevel.ERROR, violations.getFirst().getSeverityLevel());
		assertEquals(
				"Use an import instead of fully qualified name 'java.lang.Thread'.", violations.getFirst().getMessage()
		);
	}

	@Test
	public void testSupertypeWalkToAnUnknownRootDoesNotOverflow() throws Exception {
		final var lines =
				SupertypeChain.build("preferimport/InputSupertypeChainUnknownRoot.java", SupertypeChain.DEEP, "", "");
		final var violations = SupertypeChain.onSmallStack(() ->
				BaseCheckTest.runCheckInline(PreferImportCheck.class, String.join("\n", lines))
		);
		assertEquals(2, violations.size());
		assertEquals(SupertypeChain.lineContaining(lines, "java.lang.Thread.State") + 1, violations.get(0).getLine());
		assertEquals(SeverityLevel.WARNING, violations.get(0).getSeverityLevel());
		assertEquals(
				MSG_UNREADABLE_PREFIX + "java.lang.Thread.State" + MSG_UNREADABLE_SUFFIX, violations.get(0).getMessage()
		);
		assertEquals(SupertypeChain.lineContaining(lines, "java.lang.Integer") + 1, violations.get(1).getLine());
		assertEquals(SeverityLevel.WARNING, violations.get(1).getSeverityLevel());
		assertEquals(
				MSG_UNREADABLE_PREFIX + "java.lang.Integer" + MSG_UNREADABLE_SUFFIX, violations.get(1).getMessage()
		);
	}

	/** A static on-demand import brings in a package-private member type only to a file of the owner's package. */
	@Test
	public void testTestHelpersOnDemandStaticImportCleanFile() throws Exception {
		assertEquals(
				List.of(),
				BaseCheckTest.runCheck(PreferImportCheck.class, "preferimport/testhelpersondemand/cases.clean.java")
		);
	}

	/**
	 * A file declared in the test helpers' package sees their {@code Process}, which outranks
	 * {@code java.lang.Process}, and the package-private member types a static import or a
	 * supertype of theirs brings in.
	 */
	@Test
	public void testTestHelpersPackageCleanFile() throws Exception {
		assertEquals(
				List.of(),
				BaseCheckTest.runCheck(PreferImportCheck.class, "preferimport/testhelperspackage/cases.clean.java")
		);
	}

	/** A static on-demand import of a class this file declares passes down its supertype's package-private member type. */
	@Test
	public void testTestHelpersSameFileStaticOwnerCleanFile() throws Exception {
		assertEquals(
				List.of(),
				BaseCheckTest.runCheck(PreferImportCheck.class, "preferimport/testhelperssamefile/cases.clean.java")
		);
	}

	/** A single static import of a package-private member type binds its name in a file of the owner's package. */
	@Test
	public void testTestHelpersSingleStaticImportCleanFile() throws Exception {
		assertEquals(
				List.of(),
				BaseCheckTest.runCheck(PreferImportCheck.class, "preferimport/testhelperssingle/cases.clean.java")
		);
	}

	@ParameterizedTest
	@ValueSource(strings = {
			"""
			import static com.etk2000.checkstyle.testhelpers.ClasspathScopeBase.*;
			import static com.unknown.Missing.*;
			class T {
				Boolean flag() {
					return java.lang.Boolean.TRUE;
				}
				Thread thread() {
					return java.lang.Thread.currentThread();
				}
			}
			""",
			"""
			import static com.unknown.Missing.*;
			import static com.etk2000.checkstyle.testhelpers.ClasspathScopeBase.*;
			class T {
				Boolean flag() {
					return java.lang.Boolean.TRUE;
				}
				Thread thread() {
					return java.lang.Thread.currentThread();
				}
			}
			"""
	})
	public void testUnknownOnDemandOwnerKeepsAProvenOne(@Nonnull String source) throws Exception {
		assertSingleWarning(source, "currentThread", "java.lang.Thread");
	}

	@Test
	public void testUnloadableDottedSupertypeWarns() throws Exception {
		final var source = """
				class T {
					static class Qualified extends com.unknown.Missing {
						int max() {
							return java.lang.Integer.MAX_VALUE;
						}
					}
				}
				""";
		final var violations = BaseCheckTest.runCheckInline(PreferImportCheck.class, source);
		assertEquals(2, violations.size());
		assertEquals(2, violations.get(0).getLine());
		assertEquals(SeverityLevel.ERROR, violations.get(0).getSeverityLevel());
		assertEquals(
				"Use an import instead of fully qualified name 'com.unknown.Missing'.", violations.get(0).getMessage()
		);
		assertEquals(4, violations.get(1).getLine());
		assertEquals(SeverityLevel.WARNING, violations.get(1).getSeverityLevel());
		assertEquals(
				MSG_UNREADABLE_PREFIX + "java.lang.Integer" + MSG_UNREADABLE_SUFFIX, violations.get(1).getMessage()
		);
	}

	@Test
	public void testUnloadableNestedSupertypeThroughImportedOuterWarns() throws Exception {
		final var source = """
				import com.etk2000.checkstyle.testhelpers.ClasspathScopeOuter;

				class T {
					static class ThroughOuter extends ClasspathScopeOuter.Missing {
						int max() {
							return java.lang.Integer.MAX_VALUE;
						}
					}
				}
				""";
		final var violations = BaseCheckTest.runCheckInline(PreferImportCheck.class, source);
		assertEquals(2, violations.size());
		assertEquals(4, violations.get(0).getLine());
		assertEquals(SeverityLevel.WARNING, violations.get(0).getSeverityLevel());
		assertEquals(
				"Consider importing the nested type 'Missing' instead of qualifying it through 'ClasspathScopeOuter'.",
				violations.get(0).getMessage()
		);
		assertEquals(6, violations.get(1).getLine());
		assertEquals(SeverityLevel.WARNING, violations.get(1).getSeverityLevel());
		assertEquals(
				MSG_UNREADABLE_PREFIX + "java.lang.Integer" + MSG_UNREADABLE_SUFFIX, violations.get(1).getMessage()
		);
	}

	/** An owner whose fields cannot be read may hold a field named like its member type, which would take the name in an expression, so the owner is only warned about. */
	@Test
	public void testUnreadableFieldNamedLikeMemberWarns(@TempDir Path dir) throws Exception {
		defineLinkageProbes(dir);
		final var source = """
				class T {
					int length = com.etk2000.checkstyle.InputLinkageProbeFieldNamedLikeMember.Member.length();
				}
				""";
		assertSingleWarning(source, "length()", "com.etk2000.checkstyle.InputLinkageProbeFieldNamedLikeMember");
	}

	/**
	 * A supertype whose fields cannot be read leaves a name an import of its own type binds a
	 * warning, while an import of another type of the name binds it, so nothing is reported.
	 * {@code expected} is the one warning's qualified name, or null for none.
	 */
	@CsvSource(delimiterString = " => ", nullValues = "none", value = {
			"import java.util.UUID; => java.util.UUID",
			"import com.foo.UUID; => none"
	})
	@ParameterizedTest
	public void testUnreadableFieldTypeWarningAgainstBindings(
			@Nonnull String importLine, @Nullable String expected, @Nonnull @TempDir Path dir
	) throws Exception {
		defineLinkageProbes(dir);
		final var source = """
				import com.etk2000.checkstyle.InputLinkageProbeImportScope;
				%s
				class T extends InputLinkageProbeImportScope {
					Object id() {
						return java.util.UUID.randomUUID();
					}
					UUID used() {
						return null;
					}
				}
				""".formatted(importLine);
		if (expected != null)
			assertSingleWarning(source, "randomUUID", expected);
		else
			assertEquals(List.of(), BaseCheckTest.runCheckInline(PreferImportCheck.class, source));
	}

	/**
	 * The warning a supertype whose fields cannot be read leaves on {@code java.util.UUID} counts as a
	 * reported name, so it and {@code com.foo.UUID} are each other's homonym and neither is reported.
	 */
	@Test
	public void testUnreadableFieldTypeWarningBesideAHomonymNotReported(@Nonnull @TempDir Path dir) throws Exception {
		defineLinkageProbes(dir);
		final var source = """
				import com.etk2000.checkstyle.InputLinkageProbeImportScope;
				class T extends InputLinkageProbeImportScope {
					com.foo.UUID other;
					Object id() {
						return java.util.UUID.randomUUID();
					}
				}
				""";
		assertEquals(List.of(), BaseCheckTest.runCheckInline(PreferImportCheck.class, source));
	}

	/**
	 * A class that loads but whose field types are missing, defined at test time: a field inherited
	 * from it, the same field through a static on-demand import of it, and through a same-file
	 * on-demand owner extending it. Its public field still reads, so {@code Integer} is bound.
	 */
	@ParameterizedTest
	@ValueSource(strings = {
			"""
			import com.etk2000.checkstyle.InputLinkageProbeImportScope;
			class T extends InputLinkageProbeImportScope {
				Object id() {
					return java.util.UUID.randomUUID();
				}
				int max() {
					return java.lang.Integer.MAX_VALUE;
				}
			}
			""",
			"""
			import static com.etk2000.checkstyle.InputLinkageProbeImportScope.*;
			class T {
				Object id() {
					return java.util.UUID.randomUUID();
				}
				int max() {
					return java.lang.Integer.MAX_VALUE;
				}
			}
			""",
			"""
			package com.etk2000.checkstyle;
			import static com.etk2000.checkstyle.T.Holder.*;
			class T {
				static class Holder extends InputLinkageProbeImportScope {}
				Object id() {
					return java.util.UUID.randomUUID();
				}
				int max() {
					return java.lang.Integer.MAX_VALUE;
				}
			}
			"""
	})
	public void testUnreadableFieldTypeWarns(@Nonnull String source, @Nonnull @TempDir Path dir) throws Exception {
		defineLinkageProbes(dir);
		assertSingleWarning(source, "randomUUID", "java.util.UUID");
	}

	@CsvSource(delimiterString = " => ", value = {
			"lib.UsesMissing.Inner => warning",
			"lib.UsesMissing => error"
	})
	@ParameterizedTest
	public void testUnreadableHierarchyMemberTypeWarns(
			@Nonnull String qualified, @Nonnull String severity, @Nonnull @TempDir Path dir
	) throws Exception {
		final var jar = TestJars.jar(dir, "missingdeps", List.of("lib/"));
		final var expected = "error".equals(severity)
				? "2 error Use an import instead of fully qualified name '" + qualified + "'."
				: "2 warning " + MSG_UNREADABLE_PREFIX + qualified + MSG_UNREADABLE_SUFFIX;
		try (var scope = ProjectTypes.enter(new ProjectClasspathFile(List.of(), List.of(jar)))) {
			assertEquals(
					List.of(expected),
					lines(BaseCheckTest.runCheckInline(
							PreferImportCheck.class, "class T {\n\t" + qualified + " site;\n}\n"
					))
			);
		}
	}

	@Test
	public void testUnreadableMemberTypeWarns(@TempDir Path dir) throws Exception {
		defineLinkageProbes(dir);
		final var source = """
				import com.etk2000.checkstyle.InputLinkageProbeImportScopeOuter;
				class T extends InputLinkageProbeImportScopeOuter {
					static class Sub extends Inner {
						Thread current() {
							return java.lang.Thread.currentThread();
						}
					}
				}
				""";
		assertSingleWarning(source, "currentThread", "java.lang.Thread");
	}
}