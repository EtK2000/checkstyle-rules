package com.etk2000.checkstyle.gradle.fix;

import static com.etk2000.checkstyle.gradle.fix.FixerTestUtil.eachEventResults;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.etk2000.checkstyle.BaseCheckTest;
import com.puppycrawl.tools.checkstyle.checks.coding.ExplicitInitializationCheck;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;
import java.util.stream.Stream;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

public class ExplicitInitializationFixerTest {
	private static final SkipResult EARLIER_WRITE = new SkipResult(SkipMessages.EXPLICIT_INIT_SKIP_EARLIER_WRITE);
	private static final String TOPIC = "explicitinitialization";

	private static void reportOn(@Nonnull String declaration) throws Exception {
		final var events =
				BaseCheckTest.runCheckInline(ExplicitInitializationCheck.class, "class T {\n" + declaration + "\n}");
		assertEquals(1, events.size(), "guard: the check reports the declaration once");
		FixContext.setViolation(events.getFirst().getViolation());
	}

	/**
	 * Files whose code above the reported field writes it through a variable named like the nested
	 * class {@code Holder}, which javac resolves to the variable: one per kind of variable, and one
	 * whose two-name qualifier starts with a variable named like the class {@code Outer}.
	 */
	@CheckReturnValue
	@Nonnull
	private static List<List<String>> variablesNamedLikeType() {
		final var holder = List.of("\tstatic class Holder {", "\t\tstatic int count;", "\t}", "");
		final var field = List.of("\tT Holder = this;", "\tint base = Holder.count = 5;", "\tint count = 0;", "}");
		final var lambda = List.of(
				"\tjava.util.function.Consumer<T> reset = Holder -> Holder.count = 5;", "\tint count = 0;", "}"
		);
		final var parameter = List.of(
				"\tint base = bump(this);",
				"\tint count = 0;",
				"",
				"\tprivate static int bump(T Holder) {",
				"\t\treturn Holder.count = 5;",
				"\t}",
				"}"
		);
		final var pattern = List.of(
				"\tObject self = this;",
				"\tboolean primed = self instanceof T Holder && (Holder.count = 5) > 0;",
				"\tint count = 0;",
				"}"
		);
		final var resource = List.of(
				"\tboolean primed = prime();",
				"\tint count = 0;",
				"",
				"\t@Override",
				"\tpublic void close() {",
				"\t}",
				"",
				"\tprivate boolean prime() {",
				"\t\ttry (T Holder = this) {",
				"\t\t\tHolder.count = 5;",
				"\t\t}",
				"\t\treturn true;",
				"\t}",
				"}"
		);
		final var component = List.of(
				"\tstatic final T ROOT = new T(null);",
				"\tstatic int count = 0;",
				"",
				"\tT {",
				"\t\tif (Holder != null)",
				"\t\t\tHolder.count = 5;",
				"\t}",
				"}"
		);
		final var chain = List.of(
				"class T {",
				"\tstatic class Outer {",
				"\t\tstatic class Holder {",
				"\t\t\tstatic int count;",
				"\t\t}",
				"\t}",
				"",
				"\tT Holder = this;",
				"\tT Outer = this;",
				"\tint base = Outer.Holder.count = 5;",
				"\tint count = 0;",
				"}"
		);
		return List.of(
				chain,
				Stream.of(List.of("class T {"), holder, field).flatMap(List::stream).toList(),
				Stream.of(List.of("class T {"), holder, lambda).flatMap(List::stream).toList(),
				Stream.of(List.of("class T {"), holder, parameter).flatMap(List::stream).toList(),
				Stream.of(List.of("class T {"), holder, pattern).flatMap(List::stream).toList(),
				Stream.of(
						List.of("class T implements AutoCloseable {"), holder, resource
				).flatMap(List::stream).toList(),
				Stream.of(List.of("record T(T Holder) {"), holder, component).flatMap(List::stream).toList()
		);
	}

	private final CheckstyleFixer fixer = new ExplicitInitializationFixer();

	private void assertSkipsAsEarlierWrite(@Nonnull String... lines) throws Exception {
		assertEquals(EARLIER_WRITE, fixReported(lines));
	}

	@AfterEach
	public void clearViolation() {
		FixContext.clearViolation();
	}

	@Nonnull
	private FixAttempt fixReported(@Nonnull String... lines) throws Exception {
		final var events = BaseCheckTest.runCheckInline(ExplicitInitializationCheck.class, String.join("\n", lines));
		assertEquals(1, events.size(), "guard: the check reports one violation");
		final var event = events.getFirst();
		FixContext.setViolation(event.getViolation());
		final var lineIndex = event.getLine() - 1;
		return fixer.fix(List.of(lines), lineIndex, CheckstyleFixAction.eventCharIndex(lines[lineIndex], event));
	}

	@Test
	public void testAlreadyRemovedInitializerSkipsAsStale() throws Exception {
		reportOn("\tint x = 0;");
		assertEquals(
				new SkipResult(SkipMessages.EXPLICIT_INIT_SKIP_CONSTRUCT_CHANGED),
				fixer.fix(List.of("class T {", "\tint x;", "}"), 1, 5)
		);
	}

	@Test
	public void testAnnotationMemberNameAtColumnSkipsAsStale() {
		assertEquals(
				new SkipResult(SkipMessages.EXPLICIT_INIT_SKIP_CONSTRUCT_CHANGED),
				fixer.fix(List.of("class T {", "\t@A(x = 0) int y;", "}"), 1, 4)
		);
	}

	@Test
	public void testAnnotationTypeFieldSkipped() {
		assertEquals(
				new SkipResult(SkipMessages.EXPLICIT_INIT_SKIP),
				fixer.fix(List.of("@interface T {", "\tint x = 0;", "}"), 1, 5)
		);
	}

	@Test
	public void testAnonymousClassEarlierInitBlockSkipped() throws Exception {
		assertSkipsAsEarlierWrite(
				"class T {",
				"\tObject holder = new Object() {",
				"\t\t{",
				"\t\t\tx = 5;",
				"\t\t}",
				"",
				"\t\tint x = 0;",
				"\t};",
				"}"
		);
	}

	@Test
	public void testArrayInitializerSkipped() {
		assertEquals(
				new SkipResult(SkipMessages.EXPLICIT_INIT_SKIP),
				fixer.fix(List.of("class T {", "\tint[] a = {};", "}"), 1, 7)
		);
	}

	@Test
	public void testCharColumnPastSupplementaryCharacters() {
		final var wide = new String(Character.toChars(0x1D465)).repeat(3);
		final var line = "\t/* " + wide + " */ Integer a=1,b = null;";
		assertEquals(
				new FixResult(1, 1, List.of("\t/* " + wide + " */ Integer a=1,b;")),
				fixer.fix(List.of("class T {", line, "}"), 1, line.indexOf("b ="))
		);
	}

	@Test
	public void testColumnPastTheNameSkipsAsStale() {
		assertEquals(
				new SkipResult(SkipMessages.EXPLICIT_INIT_SKIP_CONSTRUCT_CHANGED),
				fixer.fix(List.of("class T {", "\tint x = 0;", "}"), 1, 8)
		);
	}

	@Test
	public void testCommaAfterSemicolonEndsAtSemicolon() {
		assertEquals(
				new FixResult(1, 1, List.of("\tint x; int y, z;")),
				fixer.fix(List.of("class T {", "\tint x = 0; int y, z;", "}"), 1, 5)
		);
	}

	@Test
	public void testEarlierAnonymousClassInitializerWritesSkipped() throws Exception {
		assertSkipsAsEarlierWrite(
				"class T {",
				"\tprivate final Object probe = new Object() {",
				"\t\t{",
				"\t\t\tlabel = \"probe\";",
				"\t\t}",
				"\t};",
				"\tprivate String label = null;",
				"}"
		);
	}

	@Test
	public void testEarlierArrayElementWriteFixes() throws Exception {
		assertEquals(
				new FixResult(2, 2, List.of("\tint[] counts;")),
				fixReported("class T {", "\tint first = this.counts[0] = 5;", "\tint[] counts = null;", "}")
		);
	}

	@Test
	public void testEarlierBlockLambdaWritesSkipped() throws Exception {
		assertSkipsAsEarlierWrite(
				"class T {",
				"\tprivate final Runnable resetter = () -> {",
				"\t\tlabel = \"reset\";",
				"\t};",
				"\tprivate String label = null;",
				"}"
		);
	}

	@Test
	public void testEarlierCallAnnotationElementValueFixes() throws Exception {
		assertEquals(
				new FixResult(2, 2, List.of("\tint count;")),
				fixReported(
						"class T {",
						"\tboolean primed = prime();",
						"\tint count = 0;",
						"",
						"\t@SuppressWarnings(value = \"unused\")",
						"\tprivate boolean prime() {",
						"\t\treturn true;",
						"\t}",
						"}"
				)
		);
	}

	@Test
	public void testEarlierCallWriterOverloadFirstSkipped() throws Exception {
		assertSkipsAsEarlierWrite(
				"class T {",
				"\tboolean primed = prime();",
				"\tint count = 0;",
				"",
				"\tprivate boolean prime(int seed) {",
				"\t\tcount = seed;",
				"\t\treturn true;",
				"\t}",
				"",
				"\tprivate boolean prime() {",
				"\t\treturn true;",
				"\t}",
				"}"
		);
	}

	@Test
	public void testEarlierCallWriterOverloadSecondSkipped() throws Exception {
		assertSkipsAsEarlierWrite(
				"class T {",
				"\tboolean primed = prime();",
				"\tint count = 0;",
				"",
				"\tprivate boolean prime() {",
				"\t\treturn true;",
				"\t}",
				"",
				"\tprivate boolean prime(int seed) {",
				"\t\tcount = seed;",
				"\t\treturn true;",
				"\t}",
				"}"
		);
	}

	@ParameterizedTest
	@ValueSource(strings = {
			"count = 5",
			"this.count = 5",
			"T.this.count = 5",
			"this.count += 5",
			"this.count -= 5",
			"this.count *= 5",
			"this.count /= 5",
			"this.count %= 5",
			"this.count &= 5",
			"this.count |= 5",
			"this.count ^= 5",
			"this.count <<= 1",
			"this.count >>= 1",
			"this.count >>>= 1",
			"++this.count",
			"--this.count",
			"this.count++",
			"this.count--",
			"(count) = 5"
	})
	public void testEarlierFieldInitializerWriteSkipped(@Nonnull String write) throws Exception {
		assertEquals(EARLIER_WRITE, fixReported("class T {", "\tint base = " + write + ";", "\tint count = 0;", "}"));
	}

	@Test
	public void testEarlierInitBlockAssignSkipped() throws Exception {
		assertEquals(
				EARLIER_WRITE, fixReported("class T {", "\t{", "\t\tcount = 5;", "\t}", "", "\tint count = 0;", "}")
		);
	}

	@Test
	public void testEarlierInitBlockCallsWriterSkipped() throws Exception {
		assertSkipsAsEarlierWrite(
				"class T {",
				"\t{",
				"\t\treset();",
				"\t}",
				"",
				"\tint count = 0;",
				"",
				"\tprivate void reset() {",
				"\t\tcount = 5;",
				"\t}",
				"}"
		);
	}

	@Test
	public void testEarlierInitBlockCommentedWriteFixes() throws Exception {
		assertEquals(
				new FixResult(5, 5, List.of("\tint count;")),
				fixReported(
						"class T {",
						"\t{",
						"\t\ttotal = 1; // count = 5;",
						"\t}",
						"",
						"\tint count = 0;",
						"\tint total;",
						"}"
				)
		);
	}

	@Test
	public void testEarlierInitBlockConditionalWriteSkipped() throws Exception {
		assertSkipsAsEarlierWrite(
				"class T {",
				"\t{",
				"\t\tif (this.total == 0)",
				"\t\t\tcount = 5;",
				"\t}",
				"",
				"\tint count = 0;",
				"\tint total;",
				"}"
		);
	}

	@Test
	public void testEarlierInitBlockLocalDeclarationOnlyFixes() throws Exception {
		assertEquals(
				new FixResult(6, 6, List.of("\tint count;")),
				fixReported(
						"class T {",
						"\t{",
						"\t\tfinal var count = 1;",
						"\t\ttotal = count;",
						"\t}",
						"",
						"\tint count = 0;",
						"\tint total;",
						"}"
				)
		);
	}

	@Test
	public void testEarlierInitBlockLocalShadowWriteFixes() throws Exception {
		assertEquals(
				new FixResult(7, 7, List.of("\tint count;")),
				fixReported(
						"class T {",
						"\t{",
						"\t\tvar count = 1;",
						"\t\t++count;",
						"\t\ttotal = count;",
						"\t}",
						"",
						"\tint count = 0;",
						"\tint total;",
						"}"
				)
		);
	}

	@Test
	public void testEarlierInitBlockWriteBeforeLocalDeclarationSkipped() throws Exception {
		assertSkipsAsEarlierWrite(
				"class T {",
				"\t{",
				"\t\tcount = 5;",
				"\t\tfinal var count = 1;",
				"\t\ttotal = count;",
				"\t}",
				"",
				"\tint count = 0;",
				"\tint total;",
				"}"
		);
	}

	@Test
	public void testEarlierInitBlockWritesOtherFieldFixes() throws Exception {
		assertEquals(
				new FixResult(5, 5, List.of("\tint count;")),
				fixReported("class T {", "\t{", "\t\ttotal = 5;", "\t}", "", "\tint count = 0;", "\tint total;", "}")
		);
	}

	@Test
	public void testEarlierLambdaWritesSkipped() throws Exception {
		assertSkipsAsEarlierWrite(
				"class T {",
				"\tprivate final Runnable resetter = () -> label = \"reset\";",
				"\tprivate String label = null;",
				"}"
		);
	}

	@Test
	public void testEarlierReadFixes() throws Exception {
		assertEquals(
				new FixResult(2, 2, List.of("\tint count;")),
				fixReported("class T {", "\tint base = this.count + 1;", "\tint count = 0;", "}")
		);
	}

	@Test
	public void testEarlierReferenceToAnnotationConstantWriterSkipped() throws Exception {
		assertSkipsAsEarlierWrite(
				"class T {",
				"\t@interface Config {",
				"\t\tboolean PRIMED = T.prime();",
				"\t}",
				"",
				"\tstatic boolean primed = Config.PRIMED;",
				"\tprivate static int count = 0;",
				"",
				"\tstatic boolean prime() {",
				"\t\tcount = 5;",
				"\t\treturn true;",
				"\t}",
				"}"
		);
	}

	@ParameterizedTest
	@ValueSource(strings = {"count = 5", "T.count = 5", "T.count += 5", "++T.count"})
	public void testEarlierStaticFieldInitializerWriteSkipped(@Nonnull String write) throws Exception {
		assertEquals(
				EARLIER_WRITE,
				fixReported("class T {", "\tstatic int base = " + write + ";", "\tstatic int count = 0;", "}")
		);
	}

	@Test
	public void testEarlierStaticInitBlockAssignSkipped() throws Exception {
		assertEquals(
				EARLIER_WRITE,
				fixReported("class T {", "\tstatic {", "\t\tcount = 5;", "\t}", "", "\tstatic int count = 0;", "}")
		);
	}

	@Test
	public void testEarlierStaticInitBlockCallsWriterSkipped() throws Exception {
		assertSkipsAsEarlierWrite(
				"class T {",
				"\tstatic {",
				"\t\treset();",
				"\t}",
				"",
				"\tstatic int count = 0;",
				"",
				"\tstatic void reset() {",
				"\t\tcount = 5;",
				"\t}",
				"}"
		);
	}

	@Test
	public void testEarlierThisQualifiedCallWriterSkipped() throws Exception {
		assertSkipsAsEarlierWrite(
				"class T {",
				"\tboolean primed = this.prime();",
				"\tint count = 0;",
				"",
				"\tprivate boolean prime() {",
				"\t\tcount = 5;",
				"\t\treturn true;",
				"\t}",
				"}"
		);
	}

	@Test
	public void testEarlierWriteInsideSwitchExpressionSkipped() throws Exception {
		assertSkipsAsEarlierWrite(
				"class T {",
				"\tfinal int seed = 0;",
				"\tint base = switch (seed) {",
				"\t\tcase 0 -> this.count = 5;",
				"\t\tdefault -> 0;",
				"\t};",
				"\tint count = 0;",
				"}"
		);
	}

	@Test
	public void testEarlierWriteInsideTernarySkipped() throws Exception {
		assertSkipsAsEarlierWrite(
				"class T {",
				"\tboolean flag = true;",
				"\tint base = flag ? (this.count = 5) : 0;",
				"\tint count = 0;",
				"}"
		);
	}

	@Test
	public void testEarlierWriteMultiDeclaratorFirstWritten() throws Exception {
		assertEquals(
				List.of(EARLIER_WRITE, new FixResult(4, 4, List.of("\t\t\ttotal;"))),
				eachEventResults(
						new TreeWalkerCheck(ExplicitInitializationCheck.class),
						fixer,
						TOPIC,
						"earlier_write_multi_declarator_first_written"
				)
		);
	}

	@Test
	public void testEarlierWriteMultiDeclaratorMiddleWritten() throws Exception {
		assertEquals(
				List.of(
						new FixResult(3, 3, List.of("\tint count,")),
						EARLIER_WRITE,
						new FixResult(5, 5, List.of("\t\t\ttotal;"))
				),
				eachEventResults(
						new TreeWalkerCheck(ExplicitInitializationCheck.class),
						fixer,
						TOPIC,
						"earlier_write_multi_declarator_middle_written"
				)
		);
	}

	@Test
	public void testEarlierWriteMultiDeclaratorSecondWritten() throws Exception {
		assertEquals(
				List.of(new FixResult(3, 3, List.of("\tint count,")), EARLIER_WRITE),
				eachEventResults(
						new TreeWalkerCheck(ExplicitInitializationCheck.class),
						fixer,
						TOPIC,
						"earlier_write_multi_declarator_second_written"
				)
		);
	}

	@Test
	public void testEarlierWriteSkipsWithoutViolationContext() {
		assertEquals(
				EARLIER_WRITE,
				fixer.fix(List.of("class T {", "\tint base = this.count = 5;", "\tint count = 0;", "}"), 2, 5)
		);
	}

	@Test
	public void testEarlierWriteThroughCallResultSkipped() throws Exception {
		assertSkipsAsEarlierWrite(
				"class T {",
				"\tstatic class Holder {",
				"\t\tint count;",
				"\t}",
				"",
				"\tprivate final Holder holder = new Holder();",
				"\tint base = holder().count = 5;",
				"\tint count = 0;",
				"",
				"\tprivate Holder holder() {",
				"\t\treturn holder;",
				"\t}",
				"}"
		);
	}

	@Test
	public void testEarlierWriteThroughSameNamedOtherTypeSkipped() throws Exception {
		assertSkipsAsEarlierWrite(
				"class Other {",
				"\tstatic class T {",
				"\t\tstatic int count;",
				"\t}",
				"}",
				"",
				"class T {",
				"\tint base = Other.T.count = 5;",
				"\tint count = 0;",
				"}"
		);
	}

	@MethodSource("variablesNamedLikeType")
	@ParameterizedTest
	public void testEarlierWriteThroughVariableNamedLikeTypeSkipped(@Nonnull List<String> lines) throws Exception {
		assertEquals(EARLIER_WRITE, fixReported(lines.toArray(String[]::new)));
	}

	@Test
	public void testEarlierWriteToFalseFieldSkipped() throws Exception {
		assertEquals(
				EARLIER_WRITE,
				fixReported("class T {", "\tboolean armed = ready = true;", "\tboolean ready = false;", "}")
		);
	}

	@Test
	public void testEarlierWriteToNullFieldSkipped() throws Exception {
		assertEquals(
				EARLIER_WRITE,
				fixReported("class T {", "\tString alias = label = \"set\";", "\tString label = null;", "}")
		);
	}

	@Test
	public void testEarlierWriteToOtherFieldFixes() throws Exception {
		assertEquals(
				new FixResult(2, 2, List.of("\tint count;")),
				fixReported("class T {", "\tint base = this.other = 5;", "\tint count = 0;", "\tint other;", "}")
		);
	}

	@Test
	public void testEarlierWriteToOtherNameWithEscapedNameFixes() throws Exception {
		final var escaped = "\tint \\" + "u0074otal";
		assertEquals(
				new FixResult(3, 3, List.of(escaped + ";")),
				fixReported("class T {", "\tint base = this.count = 5;", "\tint count;", escaped + " = 0;", "}")
		);
	}

	@Test
	public void testEarlierWriteToQualifiedSuperFieldFixes() throws Exception {
		assertEquals(
				new FixResult(6, 6, List.of("\tint count;")),
				fixReported(
						"class Base {",
						"\tint count;",
						"}",
						"",
						"class T extends Base {",
						"\tint base = T.super.count = 5;",
						"\tint count = 0;",
						"}"
				)
		);
	}

	@Test
	public void testEarlierWriteToUnicodeEscapedNameSkipped() throws Exception {
		assertEquals(
				EARLIER_WRITE,
				fixReported("class T {", "\tint base = this.count = 5;", "\tint \\" + "u0063ount = 0;", "}")
		);
	}

	@Test
	public void testEnumConstantBodyFieldWithoutWriterFixes() throws Exception {
		assertEquals(
				new FixResult(2, 2, List.of("\t\tint count;")),
				fixReported("enum T {", "\tA {", "\t\tint count = 0;", "\t};", "}")
		);
	}

	@Test
	public void testEnumMethodWritesWithoutConstantBodiesSkipped() throws Exception {
		assertSkipsAsEarlierWrite(
				"enum T {",
				"\tA;",
				"",
				"\tint count = 0;",
				"",
				"\tvoid reset() {",
				"\t\tcount = 5;",
				"\t}",
				"}"
		);
	}

	@Test
	public void testEscapedEarlierWriteBesideLocalNamedLikeEscapeSkipped() throws Exception {
		assertSkipsAsEarlierWrite(
				"class T {", "\t{", "\t\tint u0078 = 0;", "\t\t\\" + "u0078 = 5;", "\t}", "", "\tint x = 0;", "}"
		);
	}

	@Test
	public void testEscapedEarlierWriteTargetSkipped() throws Exception {
		assertEquals(
				EARLIER_WRITE,
				fixReported("class T {", "\tint base = this.\\" + "u0063ount = 5;", "\tint count = 0;", "}")
		);
	}

	@ParameterizedTest
	@ValueSource(strings = {"co\\" + "u0075nt", "\\" + "u0063\\" + "u006Funt"})
	public void testEscapeInsideEarlierWriteNameSkipped(@Nonnull String write) throws Exception {
		assertSkipsAsEarlierWrite(
				"class T {", "\tstatic {", "\t\t" + write + " = 5;", "\t}", "", "\tstatic int count = 0;", "}"
		);
	}

	@Test
	public void testFinalFieldWithEarlierWriteSkipsAsNotReported() {
		final var lines = List.of("class T {", "\tint base = this.count = 5;", "\tfinal int count = 0;", "}");
		assertEquals(new SkipResult(SkipMessages.EXPLICIT_INIT_SKIP), fixer.fix(lines, 2, 11));
	}

	@Test
	public void testForInitSkipped() {
		final var lines = List.of(
				"class T {",
				"\tvoid f() {",
				"\t\tfor (int i = 0, j = 0; i < j; ++i)",
				"\t\t\tSystem.out.println(i);",
				"\t}",
				"}"
		);
		assertEquals(new SkipResult(SkipMessages.EXPLICIT_INIT_SKIP), fixer.fix(lines, 2, 18));
	}

	@Test
	public void testInheritedMethodRefOnThisSkipped() throws Exception {
		assertSkipsAsEarlierWrite(
				"class T extends Thread {",
				"\tprivate final Runnable stopper = this::interrupt;",
				"\tprivate boolean loaded = false;",
				"}"
		);
	}

	@Test
	public void testInstanceCodeBeforeStaticFieldFixes() throws Exception {
		assertEquals(
				new FixResult(5, 5, List.of("\tstatic int count;")),
				fixReported("class T {", "\t{", "\t\t++count;", "\t}", "", "\tstatic int count = 0;", "}")
		);
	}

	@Test
	public void testInstanceFieldInitializerBeforeStaticFieldFixes() throws Exception {
		assertEquals(
				new FixResult(2, 2, List.of("\tstatic int count;")),
				fixReported("class T {", "\tint base = T.count = 5;", "\tstatic int count = 0;", "}")
		);
	}

	@Test
	public void testInterfaceFieldSkipped() {
		assertEquals(
				new SkipResult(SkipMessages.EXPLICIT_INIT_SKIP),
				fixer.fix(List.of("interface T {", "\tint x = 0;", "}"), 1, 5)
		);
	}

	@Test
	public void testLocalClassEarlierInitBlockSkipped() throws Exception {
		assertSkipsAsEarlierWrite(
				"class T {",
				"\tvoid f() {",
				"\t\tclass Local {",
				"\t\t\t{",
				"\t\t\t\tcount = 5;",
				"\t\t\t}",
				"",
				"\t\t\tint count = 0;",
				"\t\t}",
				"",
				"\t\tnew Local();",
				"\t}",
				"}"
		);
	}

	@Test
	public void testNameExtendingReportedNameSkipsAsStale() throws Exception {
		reportOn("\tInteger a = 1, b = null;");
		final var line = "\tInteger a = 1, bb = null;";
		assertEquals(
				new SkipResult(SkipMessages.EXPLICIT_INIT_SKIP_CONSTRUCT_CHANGED),
				fixer.fix(List.of(line), 0, line.indexOf("bb"))
		);
	}

	@Test
	public void testNamePrefixOfReportedNameSkipsAsStale() throws Exception {
		reportOn("\tInteger a = 1, bb = null;");
		final var line = "\tInteger a = 1, b = null;";
		assertEquals(
				new SkipResult(SkipMessages.EXPLICIT_INIT_SKIP_CONSTRUCT_CHANGED),
				fixer.fix(List.of(line), 0, line.indexOf("b ="))
		);
	}

	@Test
	public void testNoNameAtColumnSkipsAsStale() throws Exception {
		reportOn("\tInteger a = 1, b = null;");
		final var line = "\tInteger a = 1, b = null;";
		assertEquals(
				new SkipResult(SkipMessages.EXPLICIT_INIT_SKIP_CONSTRUCT_CHANGED),
				fixer.fix(List.of(line), 0, line.indexOf(" b"))
		);
	}

	@ParameterizedTest
	@ValueSource(strings = {
			"\tboolean x = true;",
			"\tBoolean x = false;",
			"\tchar x = '\\1';",
			"\tchar x = 'a';",
			"\tdouble x = 1.0e1;",
			"\tdouble x = 2.5e-324;",
			"\tfinal int x = 0;",
			"\tfinal int y = 1, x = 0;",
			"\tfinal Object x = null;",
			"\tfloat x = 0x1.0p0f;",
			"\tfloat x = 1.0f;",
			"\tint x = (0);",
			"\tint x = -0;",
			"\tint x = 0b1;",
			"\tint x = 0x0D;",
			"\tint x = 0x1;",
			"\tint x = L;",
			"\tint x = _0;",
			"\tint x = __;",
			"\tInteger x = 0;",
			"\tlong x = 1L;"
	})
	public void testNonReportedInitializerSkipped(@Nonnull String declaration) {
		final var lines = List.of("class T {", declaration, "}");
		assertEquals(
				new SkipResult(SkipMessages.EXPLICIT_INIT_SKIP), fixer.fix(lines, 1, declaration.indexOf(" x ") + 1)
		);
	}

	@Test
	public void testOtherNameAtColumnSkipsAsStale() throws Exception {
		reportOn("\tInteger timeout = null;");
		final var line = "\tInteger retries = 0, timeout = null;";
		assertEquals(
				new SkipResult(SkipMessages.EXPLICIT_INIT_SKIP_CONSTRUCT_CHANGED),
				fixer.fix(List.of(line), 0, line.indexOf("retries"))
		);
	}

	@Test
	public void testParenthesizedNullSkipped() {
		assertEquals(
				new SkipResult(SkipMessages.EXPLICIT_INIT_SKIP),
				fixer.fix(List.of("class T {", "\tObject o = (null);", "}"), 1, 8)
		);
	}

	@Test
	public void testQualifiedGenericNewConstructorWritesSkipped() throws Exception {
		assertSkipsAsEarlierWrite(
				"class T {",
				"\tstatic class Outer {",
				"\t\tstatic class Probe<V> {",
				"\t\t\tProbe() {",
				"\t\t\t\tT.count = 5;",
				"\t\t\t}",
				"\t\t}",
				"\t}",
				"",
				"\tstatic Object probe = new Outer.Probe<String>();",
				"\tprivate static int count = 0;",
				"}"
		);
	}

	@Test
	public void testQualifiedGenericSupertypeOverrideWritesSkipped() throws Exception {
		assertSkipsAsEarlierWrite(
				"class Outer {",
				"\tstatic class Base<V> {",
				"\t\tBase() {",
				"\t\t\tinit();",
				"\t\t}",
				"",
				"\t\tvoid init() {",
				"\t\t\tSystem.out.println(\"base\");",
				"\t\t}",
				"\t}",
				"}",
				"",
				"class T extends Outer.Base<String> {",
				"\tprivate int count = 0;",
				"",
				"\t@Override",
				"\tvoid init() {",
				"\t\tcount = 5;",
				"\t}",
				"}"
		);
	}

	@Test
	public void testQualifiedSupertypeOverrideWritesSkipped() throws Exception {
		assertSkipsAsEarlierWrite(
				"class Outer {",
				"\tstatic class Base {",
				"\t\tBase() {",
				"\t\t\tinit();",
				"\t\t}",
				"",
				"\t\tvoid init() {",
				"\t\t\tSystem.out.println(\"base\");",
				"\t\t}",
				"\t}",
				"}",
				"",
				"class T extends Outer.Base {",
				"\tprivate int count = 0;",
				"",
				"\t@Override",
				"\tvoid init() {",
				"\t\tcount = 5;",
				"\t}",
				"}"
		);
	}

	@Test
	public void testQualifiedThisEscapeSkipped() throws Exception {
		assertSkipsAsEarlierWrite(
				"class T {",
				"\tprivate final String text = String.valueOf(T.this);",
				"\tprivate boolean loaded = false;",
				"}"
		);
	}

	@Test
	public void testReportedNameAtColumnFixes() throws Exception {
		reportOn("\tInteger a = 1, b = null;");
		final var line = "\tInteger a = 1, b = null;";
		assertEquals(
				new FixResult(1, 1, List.of("\tInteger a = 1, b;")),
				fixer.fix(List.of("class T {", line, "}"), 1, line.indexOf("b ="))
		);
	}

	@Test
	public void testReportedSupplementaryNameAtCharColumnFixes() throws Exception {
		final var name = new String(Character.toChars(0x1D465)).repeat(2);
		reportOn("\tInteger " + name + " = null;");
		final var line = "\t/* " + name + " */ Integer a = 1, " + name + " = null;";
		assertEquals(
				new FixResult(1, 1, List.of("\t/* " + name + " */ Integer a = 1, " + name + ";")),
				fixer.fix(List.of("class T {", line, "}"), 1, line.lastIndexOf(name))
		);
	}

	@Test
	public void testSuperQualifiedInheritedCallSkipped() throws Exception {
		assertEquals(
				EARLIER_WRITE,
				fixReported(
						"class T extends Thread {",
						"\tprivate final String label = T.super.getName();",
						"\tprivate boolean loaded = false;",
						"}"
				)
		);
	}

	@Test
	public void testSupplementaryCharacterOnContinuationLine() {
		final var wide = new String(Character.toChars(0x1D465)).repeat(2);
		final var lines = List.of("class T {", "\tint x =", "\t\t\t/* " + wide + " */ 0;", "}");
		assertEquals(new FixResult(1, 2, List.of("\tint x /* " + wide + " */;")), fixer.fix(lines, 1, 5));
	}

	@ParameterizedTest
	@ValueSource(strings = {"this.seed", "T.this.seed"})
	public void testThisMemberSelectWithExternalCallFixes(@Nonnull String member) throws Exception {
		assertEquals(
				new FixResult(3, 3, List.of("\tprivate boolean loaded;")),
				fixReported(
						"class T {",
						"\tprivate final int seed = 1;",
						"\tprivate final String text = String.valueOf(" + member + ");",
						"\tprivate boolean loaded = false;",
						"}"
				)
		);
	}

	@ParameterizedTest
	@ValueSource(strings = {"this.getName()", "T.this.getName()"})
	public void testThisQualifiedInheritedCallSkipped(@Nonnull String call) throws Exception {
		assertEquals(
				EARLIER_WRITE,
				fixReported(
						"class T extends Thread {",
						"\tprivate final String label = " + call + ";",
						"\tprivate boolean loaded = false;",
						"}"
				)
		);
	}

	@Test
	public void testUnicodeEscapeNullCharSkipped() {
		final var line = "\tchar c = '\\" + "u0000';";
		assertEquals(new SkipResult(SkipMessages.EXPLICIT_INIT_SKIP), fixer.fix(List.of("class T {", line, "}"), 1, 6));
	}

	@Test
	public void testWrappedCodeAfterSemicolonKept() {
		final var lines = List.of("class T {", "\tint x =", "\t\t\t0; int y;", "}");
		assertEquals(new FixResult(1, 2, List.of("\tint x; int y;")), fixer.fix(lines, 1, 5));
	}

	@Test
	public void testWrappedCStyleArrayNull() {
		final var lines = List.of("class T {", "\tint a[] =", "\t\t\tnull;", "}");
		assertEquals(new FixResult(1, 2, List.of("\tint a[];")), fixer.fix(lines, 1, 5));
	}

	@Test
	public void testWrappedLineCommentWithCodeAfterSemicolon() {
		final var lines = List.of("class T {", "\tint x = // c", "\t\t\t0; int y;", "}");
		assertEquals(new FixResult(1, 2, List.of("\tint x; int y; // c")), fixer.fix(lines, 1, 5));
	}

	@Test
	public void testWrappedLineCommentWithTextBlockOpenedAfterSemicolonSkipped() {
		final var lines = List.of(
				"class T {", "\tint x = // c", "\t\t\t0; String s = \"\"\"", "\t\t\ttext", "\t\t\t\"\"\";", "}"
		);
		assertEquals(new SkipResult(SkipMessages.EXPLICIT_INIT_SKIP_LINE_COMMENT_NO_HOME), fixer.fix(lines, 1, 5));
	}

	@Test
	public void testWrappedLocalSkipped() {
		final var lines = List.of("class T {", "\tvoid f() {", "\t\tint x =", "\t\t\t\t0;", "\t}", "}");
		assertEquals(new SkipResult(SkipMessages.EXPLICIT_INIT_SKIP), fixer.fix(lines, 2, 6));
	}

	@Test
	public void testWrappedNonDefaultValueSkipped() {
		final var lines = List.of("class T {", "\tint x =", "\t\t\t1;", "}");
		assertEquals(new SkipResult(SkipMessages.EXPLICIT_INIT_SKIP), fixer.fix(lines, 1, 5));
	}

	@Test
	public void testWrappedOtherNameAtColumnSkipsAsStale() throws Exception {
		reportOn("\tInteger timeout =\n\t\t\tnull;");
		final var lines = List.of("class T {", "\tInteger retries =", "\t\t\t0, timeout = null;", "}");
		assertEquals(new SkipResult(SkipMessages.EXPLICIT_INIT_SKIP_CONSTRUCT_CHANGED), fixer.fix(lines, 1, 9));
	}

	@Test
	public void testWrappedTrailingWhitespaceAfterEq() {
		final var lines = List.of("class T {", "\tint x = ", "\t\t\t0;", "}");
		assertEquals(new FixResult(1, 2, List.of("\tint x;")), fixer.fix(lines, 1, 5));
	}
}