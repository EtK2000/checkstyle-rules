package com.etk2000.checkstyle;

import org.junit.jupiter.api.Test;

/**
 * Fully qualified static calls ({@code java.util.Objects.requireNonNull(x)}), inline because
 * PreferImport bars a fully qualified name from every fixture.
 */
public class ConstructorAssignmentOrderCheckTest {
	@Test
	public void testFullyQualifiedDistinctClassesMove() throws Exception {
		BaseCheckTest.assertCheckMatchesMarkersInline(ConstructorAssignmentOrderCheck.class, """
				class A {
					long alpha, beta;

					A(long x) {
						this.beta = java.lang.System.nanoTime();
						this.alpha = java.lang.Math.abs(x); // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
					}
				}""");
	}

	@Test
	public void testFullyQualifiedObjectsMoves() throws Exception {
		BaseCheckTest.assertCheckMatchesMarkersInline(ConstructorAssignmentOrderCheck.class, """
				class A {
					String alpha, beta;

					A(String alpha, String beta) {
						this.beta = java.util.Objects.requireNonNull(beta);
						this.alpha = java.util.Objects.requireNonNullElse(alpha, ""); // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
					}
				}""");
	}

	@Test
	public void testFullyQualifiedStatefulClassMatchesItsStaticImport() throws Exception {
		BaseCheckTest.assertCheckMatchesMarkersInline(ConstructorAssignmentOrderCheck.class, """
				import static java.lang.System.nanoTime;

				class A {
					long alpha, beta;

					A() {
						this.beta = nanoTime();
						this.alpha = java.lang.System.currentTimeMillis(); // violation (warning): Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
					}
				}""");
	}
}