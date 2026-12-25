package com.etk2000.checkstyle;

import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import com.puppycrawl.tools.checkstyle.api.AbstractCheck;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.Duration;
import java.util.stream.Stream;

import javax.annotation.Nonnull;

/**
 * The supertype walks stop on a cyclic class hierarchy. javac rejects every such hierarchy, so no
 * fixture can hold one, but a half-edited file can, and a check must not hang on it. Each source
 * is checked against its violation markers within a deadline.
 */
public class CyclicInheritanceTerminationTest {
	private static final Duration DEADLINE = Duration.ofSeconds(30);

	@Nonnull
	private static Stream<Arguments> cyclicSources() {
		return Stream.of(
				Arguments.of("prefercollectioninterface overload collapse across a cycle", PreferCollectionInterfaceCheck.class, """
						import java.util.ArrayList;
						import java.util.List;

						class CollapseCycleFirst extends CollapseCycleSecond {
							static void dump(ArrayList<String> values) {
								System.out.println(values);
							}
						}

						class CollapseCycleSecond extends CollapseCycleFirst {
							static void dump(List<String> values) {
								System.out.println(values);
							}
						}
						"""),
				Arguments.of("prefercollectioninterface nested class inside a cycle", PreferCollectionInterfaceCheck.class, """
						import java.util.ArrayList;

						class NestedCycleOuter extends NestedCyclePartner {
							static class Inner extends UnknownNestedBase {
								void f(ArrayList<String> values) { // violation (warning): Consider using 'List' instead of 'ArrayList'.
									System.out.println(values);
								}
							}
						}

						class NestedCyclePartner extends NestedCycleOuter {}
						"""),
				Arguments.of("prefervar bare call through a cycle", PreferVarCheck.class, """
						import java.util.List;

						class CycleBareCall extends CycleBareCallPartner {
							void m() {
								final List<String> items = build(); // violation: Local variable must use 'var' instead of an explicit type.
								System.out.println(items);
							}
						}

						class CycleBareCallPartner extends CycleBareCall {
							List<String> build() {
								return List.of();
							}
						}
						"""),
				Arguments.of("prefervar two-class cycle", PreferVarCheck.class, """
						class CycleFirst extends CycleSecond {
						}

						class CycleSecond extends CycleFirst {
							void m() {
								final String text = "  x  ".trim(); // violation: Local variable must use 'var' instead of an explicit type.
								System.out.println(text);
							}
						}
						"""),
				Arguments.of("prefervar inner class of a generic class in a cyclic nested hierarchy", PreferVarCheck.class, """
						class CycleNested {
							static class Outer<T> {
								class Inner {
								}

								class Sub extends Outer<T> implements Sub.Named {
									interface Named extends Inner {
									}

									void m() {
										final Inner value = new Inner(); // violation (warning): Local variable should use 'var' instead of an explicit type.
										System.out.println(value);
									}
								}
							}
						}
						"""),
				Arguments.of("prefervar inner class of a generic class written inside a cycle", PreferVarCheck.class, """
						class CycleSameFile {
							static class Outer<T> {
								final class Inner {
								}

								class CycA extends CycB {
									void use(Inner given) {
										final Inner copy = given; // violation: Local variable must use 'var' instead of an explicit type.
										System.out.println(copy);
									}
								}

								class CycB extends CycA {
								}
							}
						}
						"""),
				Arguments.of("prefervar overload selection through a cycle", PreferVarCheck.class, """
						import java.util.ArrayList;
						import java.util.List;

						class CycleOverload extends CycleOverloadPartner {
							void m() {
								final List<String> items = new ArrayList<>(); // violation (warning): Local variable should use 'var' instead of an explicit type.
								take(items);
							}

							void take(List<String> values) {
								System.out.println(values);
							}
						}

						class CycleOverloadPartner extends CycleOverload {
							void take(ArrayList<String> values) {
								System.out.println(values);
							}
						}
						"""),
				Arguments.of("prefervar same-file cycle under an overloaded parameter", PreferVarCheck.class, """
						import java.io.Closeable;

						class CycleSameFileOverload {
							interface Shape {
							}

							static class CycA extends CycB implements Closeable {
								@Override
								public void close() {
								}
							}

							static class CycB extends CycA {
							}

							static CycA create() {
								return new CycA();
							}

							static String take(Closeable value) {
								return "Closeable";
							}

							static String take(Shape value) {
								return "Shape";
							}

							void m() {
								final Closeable value = create(); // violation (warning): Local variable should use 'var' instead of an explicit type.
								System.out.println(take(value));
							}
						}
						""")
		);
	}

	@MethodSource("cyclicSources")
	@ParameterizedTest(name = "{0}")
	public void reportsTheMarkersWithinTheDeadline(
			@Nonnull String description,
			@Nonnull Class<? extends AbstractCheck> checkClass,
			@Nonnull String source
	) {
		assertTimeoutPreemptively(
				DEADLINE, () -> BaseCheckTest.assertCheckMatchesMarkersInline(checkClass, source), description
		);
	}
}