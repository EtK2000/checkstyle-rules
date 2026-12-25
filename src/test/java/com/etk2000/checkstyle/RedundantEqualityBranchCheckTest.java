package com.etk2000.checkstyle;

import static java.util.Objects.requireNonNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.etk2000.checkstyle.RedundantEqualityBranchCheck.Redundancy;
import com.puppycrawl.tools.checkstyle.JavaParser;
import com.puppycrawl.tools.checkstyle.api.FileContents;
import com.puppycrawl.tools.checkstyle.api.FileText;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.io.File;
import java.util.List;

import javax.annotation.Nonnull;

/**
 * Shapes no fixture can hold. StringLiteralEquality bars {@code == "x"} and SimplifyBooleanExpression
 * bars {@code == true} and {@code == false} from every one, the lint bars an unbraced case-group local,
 * and a violation marker cannot sit inside the span of the target it reports.
 */
public class RedundantEqualityBranchCheckTest {
	private static final String CLEAN_FIXTURE =
			"/com/etk2000/checkstyle/inputs/redundantequalitybranch/cases.clean.java";

	/** Classifies the {@code if} written on the 0-based line {@code ifLine} of {@code source}, which must fire. */
	@Nonnull
	private static Redundancy classifyIf(int ifLine, @Nonnull String source) throws Exception {
		final var lines = source.lines().toList();
		final var root = JavaParser.parse(new FileContents(new FileText(new File("A.java"), lines)));
		try {
			return requireNonNull(
					RedundantEqualityBranchCheck.classifyAt(root, lines, ifLine, lines.get(ifLine).indexOf("if ("))
			);
		}
		finally {
			ProvenTypes.clearForRoot();
		}
	}

	/**
	 * A declaration straight in an old-style {@code case} group shares its scope with the later
	 * cases, so only the if-else collapses. The fixture lint bars an unbraced case-group local.
	 */
	@Test
	public void testCaseGroupDeclarationBareCollapses() throws Exception {
		final var redundancy = classifyIf(5, """
				class A {
					int m(int x, int a, int b) {
						switch (x) {
							case 1:
								int r;
								if (a == b)
									r = a;
								else
									r = b;
								return r;
							default:
								return 0;
						}
					}
				}""");
		assertEquals(-1, redundancy.declLine());
		assertEquals("r", redundancy.target());
		assertEquals(5, redundancy.startLine());
		assertEquals(8, redundancy.endLine());
	}

	@Test
	public void testClassifyRefusesANonIfNode() throws Exception {
		final var lines = List.of("class A {", "}");
		final var root = JavaParser.parse(new FileContents(new FileText(new File("A.java"), lines)));
		assertNull(RedundantEqualityBranchCheck.classify(root, lines));
	}

	@Test
	public void testDroppedFalseLiteralFires() throws Exception {
		BaseCheckTest.assertCheckMatchesMarkersInline(RedundantEqualityBranchCheck.class, """
				class A {
					boolean m(boolean p) {
						if (p == false) // violation: Use 'p' directly instead of the redundant equality if-else.
							return false;
						return p;
					}
				}""");
	}

	@Test
	public void testDroppedStringLiteralFires() throws Exception {
		BaseCheckTest.assertCheckMatchesMarkersInline(RedundantEqualityBranchCheck.class, """
				class A {
					String m(String s) {
						if (s == "x") // violation: Use 's' directly instead of the redundant equality if-else.
							return "x";
						return s;
					}
				}""");
	}

	@Test
	public void testDroppedTrueLiteralFires() throws Exception {
		BaseCheckTest.assertCheckMatchesMarkersInline(RedundantEqualityBranchCheck.class, """
				class A {
					boolean m(boolean p) {
						if (p == true) // violation: Use 'p' directly instead of the redundant equality if-else.
							return true;
						return p;
					}
				}""");
	}

	@Test
	public void testDroppedUnaryPlusParameterFires() throws Exception {
		BaseCheckTest.assertCheckMatchesMarkersInline(RedundantEqualityBranchCheck.class, """
				class A {
					int m(int a, int b) {
						if (+a == b) // violation: Use 'b' directly instead of the redundant equality if-else.
							return +a;
						return b;
					}
				}""");
	}

	/** {@link RedundantEqualityBranchCheck#classify} builds a resolver holding the file's whole tree on this thread. */
	@ParameterizedTest
	@ValueSource(booleans = {false, true})
	public void testFinishTreeReleasesTheProvenTypesRoot(boolean nullRoot) throws Exception {
		final var url = requireNonNull(RedundantEqualityBranchCheckTest.class.getResource(CLEAN_FIXTURE));
		final var root = JavaParser.parseFile(new File(url.toURI()), JavaParser.Options.WITHOUT_COMMENTS);
		final var during = ProvenTypes.forRoot(root);
		assertSame(during, ProvenTypes.forRoot(root), "the probe must see the held root");
		new RedundantEqualityBranchCheck().finishTree(nullRoot ? null : root);
		assertNotSame(during, ProvenTypes.forRoot(root));
	}

	/** The clean file is left out: its {@code nonEqualityCondition} is a max on purpose. */
	@Test
	public void testPreferMathMethodDoesNotFireOnRedundantEqualityResources() throws Exception {
		BaseCheckTest.assertNoViolations(
				PreferMathMethodCheck.class,
				"redundantequalitybranch/cases.in.java",
				"redundantequalitybranch/cases.part-assigntarget.in.java",
				"redundantequalitybranch/cases.part-classpath.clean.java",
				"redundantequalitybranch/cases.part-classpath.in.java",
				"redundantequalitybranch/cases.part-cstyle.in.java",
				"redundantequalitybranch/cases.part-decltype.in.java",
				"redundantequalitybranch/cases.part-operand.in.java",
				"redundantequalitybranch/cases.part-parentarget.in.java"
		);
	}

	@Test
	public void testRedundantEqualityBranchDoesNotFireOnPreferMathMethodResources() throws Exception {
		BaseCheckTest.assertNoViolations(
				RedundantEqualityBranchCheck.class,
				"prefermathmethod/cases.part-if1.in.java",
				"prefermathmethod/cases.part-if2.in.java",
				"prefermathmethod/cases.part-misc.clean.java",
				"prefermathmethod/cases.part-misc.in.java"
		);
	}

	/**
	 * A multi-line target whose first line is a text block's closing line, past the {@code """}. No
	 * slice can hold it: the {@code // violation:} marker would sit inside the target's span, whose
	 * comment refuses the slice.
	 */
	@Test
	public void testTextBlockCloserLeadsMultilineTarget() throws Exception {
		final var redundancy = classifyIf(7, """
				class A {
					int[] arr;
					String s;

					void m(int i, int a, int b) {
						s = \"""
							x
							\"""; if (a == b) arr[i
								+ 1] = a;
						else arr[i
								+ 1] = b;
					}
				}""");
		assertEquals("arr[i + 1]", redundancy.target());
		assertEquals("b", redundancy.hint());
	}
}