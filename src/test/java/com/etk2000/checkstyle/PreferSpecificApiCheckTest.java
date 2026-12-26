package com.etk2000.checkstyle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.puppycrawl.tools.checkstyle.api.SeverityLevel;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import javax.annotation.Nonnull;

public class PreferSpecificApiCheckTest {
	@Nonnull
	private static List<String> constantOperandEvents(@Nonnull String operand) throws Exception {
		return inlineEventsOf("""
				import java.util.Arrays;

				class P {
					static final int N = 1;
					static int notFinal = 1;
					static final String C = "a" + %s;

					int m() {
						return Arrays.asList(C, "c").size();
					}
				}""".formatted(operand));
	}

	@Nonnull
	private static List<String> eventsOf(@Nonnull String file) throws Exception {
		return BaseCheckTest.runCheck(PreferSpecificApiCheck.class, file, "minSdk", "35").stream()
				.map(event -> event.getLine() + ":" + event.getSeverityLevel() + ":" + event.getMessage())
				.toList();
	}

	@Nonnull
	private static Stream<Arguments> importCollisionCases() {
		return Stream.of(
				Arguments.of(
						"InputOnDemandImportOfAnotherMapAndSet.java",
						List.of("14:error:Use 'List.of()' instead of 'Collections.emptyList()'.")
				),
				Arguments.of(
						"InputOnDemandImportOfAwt.java",
						List.of("17:error:Use 'Map.of()' instead of 'Collections.emptyMap()'.")
				),
				Arguments.of(
						"InputSingleTypeImportBeatsAwtOnDemand.java",
						List.of("13:error:Use 'List.of()' instead of 'Collections.emptyList()'.")
				),
				Arguments.of(
						"InputSingleTypeImportOfAnotherMap.java",
						List.of("17:error:Use 'List.of()' instead of 'Collections.emptyList()'.")
				),
				Arguments.of(
						"InputSingleTypeImportOfAnotherSet.java",
						List.of("17:error:Use 'List.of()' instead of 'Collections.emptyList()'.")
				),
				Arguments.of(
						"InputSingleTypeImportOfAwtList.java",
						List.of("18:error:Use 'Map.of()' instead of 'Collections.emptyMap()'.")
				),
				Arguments.of("InputStaticImportBesidePatternOfItsName.java", List.of()),
				Arguments.of(
						"InputStaticImportOfAFieldNamedList.java",
						List.of("18:error:Use 'Map.of()' instead of 'Collections.emptyMap()'.")
				)
		);
	}

	@Nonnull
	private static List<String> inlineEventsOf(@Nonnull String source) throws Exception {
		return BaseCheckTest.runCheckInline(PreferSpecificApiCheck.class, source, "minSdk", "35").stream()
				.map(event -> event.getLine() + ":" + event.getSeverityLevel() + ":" + event.getMessage())
				.toList();
	}

	/** A list of the last of {@code length} locals, the first holding a literal and each other the one before it. */
	@Nonnull
	private static String localChain(int length) {
		final var source =
				new StringBuilder("import java.util.Arrays;\n\nclass P {\n\tint m() {\n\t\tfinal var v1 = \"x\";\n");
		for (var i = 2; i <= length; ++i)
			source.append("\t\tfinal var v").append(i).append(" = v").append(i - 1).append(";\n");
		return source.append("\t\treturn Arrays.asList(v").append(length).append(", \"b\").size();\n\t}\n}").toString();
	}

	@Nonnull
	private static Stream<Arguments> runtimeGateShapes() {
		final var asList = "Use 'List.of(...)' instead of 'Arrays.asList(...)'.";
		final var toList = "Use '.toList()' instead of '.collect(Collectors.toUnmodifiableList())'.";
		final var steps = """
				import java.util.stream.Collectors;
				import java.util.stream.Stream;

				class P {
					void m() {
						final var kept = Stream.of("a")%s.collect(Collectors.toUnmodifiableList());
					}
				}""";
		final var casts = """
				import java.util.Arrays;

				class P {
					int m() {
						return Arrays.asList(%s"a", "b").size();
					}
				}""";
		final var constantSum = """
				import java.util.Arrays;

				class P {
					static final String C = "a"%s;

					int m() {
						return Arrays.asList(C, "c").size();
					}
				}""";
		final var maps = """
				import java.util.List;
				import java.util.Objects;
				import java.util.stream.Collectors;

				class P {
					int m(List<String> names) {
						// a lambda leaves each step's own type unproven
						return names.stream()%s.filter(Objects::nonNull).collect(Collectors.toUnmodifiableList()).size();
					}
				}""";
		final var postfix = """
				import java.util.Arrays;

				class P {
					int m() {
						Integer count = 1;
						count%s;
						return Arrays.asList(count, "b").size();
					}
				}""";
		final var conditionals = """
				import java.util.Arrays;

				class P {
					int m(boolean flag) {
						return Arrays.asList(%s"a", "c").size();
					}
				}""";
		final var constantChoice = """
				import java.util.Arrays;

				class P {
					static final String C = %s"a";

					int m() {
						return Arrays.asList(C, "c").size();
					}
				}""";
		return Stream.of(
				Arguments.of("post-increment element", List.of("6:error:" + asList), """
						import java.util.Arrays;

						class P {
							void m() {
								var i = 1;
								final var one = Arrays.asList(i++, "b");
							}
						}"""),
				Arguments.of("pattern variable assigned again", List.of(), """
						import java.util.Arrays;

						class P {
							void m(Object o) {
								if (o instanceof String text) {
									text = null;
									final var one = Arrays.asList(text, "b");
								}
							}
						}"""),
				Arguments.of("cast of the result", List.of(), """
						import java.util.Arrays;

						class P {
							void m() {
								final Object boxed = (Object) Arrays.asList("a");
							}
						}"""),
				Arguments.of("fully qualified Arrays", List.of(), """
						class P {
							void m() {
								System.out.println(java.util.Arrays.asList("a").size());
							}
						}"""),
				Arguments.of("fully qualified copy constructor", List.of(), """
						import java.util.Arrays;

						class P {
							void m() {
								final var copy = new java.util.ArrayList<>(Arrays.asList("a"));
							}
						}"""),
				Arguments.of("fresh object array of proven elements", List.of("5:error:" + asList), """
						import java.util.Arrays;

						class P {
							void m() {
								System.out.println(Arrays.asList(new Object[]{"a", "b"}).size());
							}
						}"""),
				Arguments.of("fresh object array holding a null", List.of(), """
						import java.util.Arrays;

						class P {
							void m() {
								System.out.println(Arrays.asList(new Object[]{"a", null}).size());
							}
						}"""),
				Arguments.of("case group local read in its own group", List.of("7:error:" + asList), """
						import java.util.Arrays;

						class P {
							void m(int code) {
								switch (code) {
									case 1:
										var names = Arrays.asList("a");
										System.out.println(names.size());
										break;

									default:
										break;
								}
							}
						}"""),
				Arguments.of("case group local assigned in a later group", List.of(), """
						import java.util.Arrays;
						import java.util.List;

						class P {
							void m(int code) {
								switch (code) {
									case 1:
										var names = Arrays.asList("a");
										System.out.println(names.size());
										break;

									default:
										names = List.of("b");
										break;
								}
							}
						}"""),
				Arguments.of("for loop local", List.of(), """
						import java.util.Arrays;

						class P {
							void m() {
								for (var names = Arrays.asList("a"); names.isEmpty();)
									System.out.println(names.size());
							}
						}"""),
				Arguments.of("constant initialized to itself", List.of(), """
						import java.util.Arrays;

						class P {
							static final String A = B;
							static final String B = A;

							void m() {
								final var one = Arrays.asList(A, "b");
							}
						}"""),
				Arguments.of("constant cast to String", List.of("7:error:" + asList), """
						import java.util.Arrays;

						class P {
							static final String CAST = (String) "c";

							void m() {
								final var one = Arrays.asList(CAST, "b");
							}
						}"""),
				Arguments.of("constant cast through Object", List.of(), """
						import java.util.Arrays;

						class P {
							static final String CAST = (String) (Object) "c";

							void m() {
								final var one = Arrays.asList(CAST, "b");
							}
						}"""),
				Arguments.of("for loop local element", List.of(), """
						import java.util.Arrays;

						class P {
							void m() {
								for (var s = "a"; !s.isEmpty(); s = "")
									System.out.println(Arrays.asList(s, "b").size());
							}
						}"""),
				Arguments.of("local initialized to itself", List.of(), """
						import java.util.Arrays;

						class P {
							void m() {
								final var local = local;
								final var one = Arrays.asList(local, "b");
							}
						}"""),
				Arguments.of("local without an initializer", List.of(), """
						import java.util.Arrays;

						class P {
							void m() {
								final String local;
								final var one = Arrays.asList(local, "b");
							}
						}"""),
				Arguments.of("field access on the local", List.of(), """
						import java.util.Arrays;

						class P {
							void m() {
								final var names = Arrays.asList("a");
								System.out.println(names.size);
							}
						}"""),
				Arguments.of("filter without an argument", List.of(), """
						import java.util.List;
						import java.util.stream.Collectors;

						class P {
							void m(List<String> names) {
								final var kept = names.stream().filter().collect(Collectors.toUnmodifiableList());
							}
						}"""),
				Arguments.of(
						"limit and skip over Stream.of",
						List.of("6:error:" + toList),
						steps.formatted(".limit(1).skip(0)")
				),
				Arguments.of(
						"sixteen steps over Stream.of",
						List.of("6:error:" + toList),
						steps.formatted(".sorted()".repeat(16))
				),
				Arguments.of("seventeen steps over Stream.of", List.of(), steps.formatted(".sorted()".repeat(17))),
				Arguments.of(
						"sixteen nested conditionals as an element",
						List.of("5:error:" + asList),
						conditionals.formatted("flag ? \"a\" : ".repeat(16))
				),
				Arguments.of(
						"seventeen nested conditionals as an element",
						List.of(),
						conditionals.formatted("flag ? \"a\" : ".repeat(17))
				),
				Arguments.of(
						"fourteen nested conditionals in a constant",
						List.of("7:error:" + asList),
						constantChoice.formatted("1 > 0 ? \"a\" : ".repeat(14))
				),
				Arguments.of(
						"fifteen nested conditionals in a constant",
						List.of(),
						constantChoice.formatted("1 > 0 ? \"a\" : ".repeat(15))
				),
				Arguments.of(
						"seventeen maps before a non-null filter",
						List.of("8:error:" + toList),
						maps.formatted(".map(x -> x)".repeat(17))
				),
				Arguments.of(
						"eighteen maps before a non-null filter", List.of(), maps.formatted(".map(x -> x)".repeat(18))
				),
				Arguments.of("switch expression of case groups as an element", List.of(), """
						import java.util.Arrays;

						class P {
							int m(int code) {
								return Arrays.asList(switch (code) {
									case 1:
										yield "a";
									default:
										yield "b";
								}, "c").size();
							}
						}"""),
				Arguments.of("chain of sixteen locals", List.of("21:error:" + asList), localChain(16)),
				Arguments.of("chain of seventeen locals", List.of(), localChain(17)),
				Arguments.of(
						"sixteen casts over an element",
						List.of("5:error:" + asList),
						casts.formatted("(Object) ".repeat(16))
				),
				Arguments.of("seventeen casts over an element", List.of(), casts.formatted("(Object) ".repeat(17))),
				Arguments.of(
						"constant of sixteen concatenated parts",
						List.of("7:error:" + asList),
						constantSum.formatted(" + \"a\"".repeat(15))
				),
				Arguments.of(
						"constant of seventeen concatenated parts",
						List.of(),
						constantSum.formatted(" + \"a\"".repeat(16))
				),
				Arguments.of("post-decremented local element", List.of("7:error:" + asList), postfix.formatted("--")),
				Arguments.of("post-incremented local element", List.of("7:error:" + asList), postfix.formatted("++")),
				Arguments.of("parenthesized local assigned null", List.of(), """
						import java.util.Arrays;

						class P {
							void m() {
								var local = "x";
								(local) = null;
								final var one = Arrays.asList(local, "b");
							}
						}"""),
				Arguments.of("doubly parenthesized local assigned null", List.of(), """
						import java.util.Arrays;

						class P {
							void m() {
								var local = "x";
								((local)) = null;
								final var one = Arrays.asList(local, "b");
							}
						}"""),
				Arguments.of("parenthesized pattern variable assigned null", List.of(), """
						import java.util.Arrays;

						class P {
							void m(Object o) {
								if (o instanceof String text) {
									(text) = null;
									final var one = Arrays.asList(text, "b");
								}
							}
						}"""),
				Arguments.of("effectively final local element", List.of("6:error:" + asList), """
						import java.util.Arrays;

						class P {
							void m() {
								var local = "x";
								final var one = Arrays.asList(local, "b");
							}
						}"""),
				Arguments.of("unmodifiable wrapper of a static method that is no factory", List.of(), """
						import java.util.Collections;
						import java.util.Map;

						class P {
							void m() {
								System.out.println(Collections.unmodifiableMap(Map.entry("k", "v")).size());
							}
						}"""),
				Arguments.of("static imported enum constant read from another class", List.of("15:error:" + asList), """
						package p;

						import static p.P.Mode.*;

						import java.util.Arrays;

						class P {
							enum Mode {
								A, B
							}
						}

						class Q {
							int m() {
								return Arrays.asList(A, "b").size();
							}
						}"""),
				Arguments.of("static imported enum constant an inherited classpath field hides", List.of(), """
						package p;

						import static p.P.Source.in;

						import java.io.FilterInputStream;
						import java.io.InputStream;
						import java.util.Arrays;

						class P {
							enum Source {
								in
							}

							void m(InputStream stream) {
								final var wrapped = new FilterInputStream(stream) {
									@Override
									public int read() {
										System.out.println(Arrays.asList(in, "b").size());
										return 0;
									}
								};
							}
						}"""),
				Arguments.of("conditional boxing a null", List.of(), """
						import java.util.Arrays;

						class P {
							int m(boolean flag) {
								return Arrays.asList(flag ? 1 : null, 2).size();
							}
						}"""),
				Arguments.of("false literal element", List.of("5:error:" + asList), """
						import java.util.Arrays;

						class P {
							int m() {
								return Arrays.asList(false, "b").size();
							}
						}"""),
				Arguments.of("fresh two-dimensional primitive array", List.of("5:error:" + asList), """
						import java.util.Arrays;

						class P {
							int m() {
								return Arrays.asList(new int[][]{{1}, {2}}).size();
							}
						}"""),
				Arguments.of("fresh empty object array", List.of("5:error:" + asList), """
						import java.util.Arrays;

						class P {
							int m() {
								return Arrays.asList(new String[]{}).size();
							}
						}"""),
				Arguments.of("case group local assigned null in a later group", List.of(), """
						import java.util.Arrays;

						class P {
							void m(int code) {
								switch (code) {
									case 1:
										var s = "x";
										System.out.println(Arrays.asList(s, "b").size());
										break;

									default:
										s = null;
										break;
								}
							}
						}"""),
				Arguments.of("cast of a parenthesized literal", List.of("5:error:" + asList), """
						import java.util.Arrays;

						class P {
							int m() {
								return Arrays.asList((Object) ("a"), "b").size();
							}
						}"""),
				Arguments.of("conditional with a parenthesized condition", List.of("5:error:" + asList), """
						import java.util.Arrays;

						class P {
							int m(boolean flag) {
								return Arrays.asList((flag) ? "a" : "b", "c").size();
							}
						}"""),
				Arguments.of("parenthesized local receiver read", List.of("5:error:" + asList), """
						import java.util.Arrays;

						class P {
							void m() {
								final var names = Arrays.asList("a", "b");
								System.out.println((names).size());
							}
						}"""),
				Arguments.of("parenthesized local receiver mutated", List.of(), """
						import java.util.Arrays;

						class P {
							void m() {
								final var names = Arrays.asList("a", "b");
								(names).set(0, "c");
							}
						}"""),
				Arguments.of("parenthesized stream receiver", List.of("6:error:" + toList), """
						import java.util.stream.Collectors;
						import java.util.stream.Stream;

						class P {
							void m() {
								System.out.println((Stream.of("a", "b")).collect(Collectors.toUnmodifiableList()).size());
							}
						}"""),
				Arguments.of("factories as constructor and enum constant arguments", List.of(), """
						import java.util.Arrays;
						import java.util.List;

						class P {
							enum Mode {
								A(Arrays.asList("a"));

								Mode(List<String> names) {
								}
							}

							static class Q extends P {
								Q() {
									super(Arrays.asList("a"));
								}
							}

							P(List<String> names) {
							}

							P() {
								this(Arrays.asList("a"));
							}
						}"""),
				Arguments.of("interface constant without an explicit final", List.of("9:error:" + asList), """
						import java.util.Arrays;

						class P {
							interface Names {
								String FIRST = "f";
							}

							int m() {
								return Arrays.asList(Names.FIRST, "b").size();
							}
						}"""),
				Arguments.of("sole qualified this", List.of(), """
						import java.util.Arrays;

						class P {
							int m() {
								return Arrays.asList(P.this).size();
							}
						}"""),
				Arguments.of("sole conditional of a String and an int", List.of(), """
						import java.util.Arrays;

						class P {
							int m(boolean flag) {
								return Arrays.asList(flag ? "a" : 1).size();
							}
						}""")
		);
	}

	/**
	 * The unicode escapes whose char literal javac destroys before it reads it, in the
	 * one-or-more-{@code u} spelling JLS 3.3 allows and in both hex cases.
	 *
	 * <p>Only the apostrophe's escape is reachable from a fixture. A string literal holding
	 * nothing but the backslash's own unicode escape is unterminated once JLS 3.3 has run, so
	 * javac rejects the input before any of this applies and no compilable slice can carry it;
	 * this seam is where those rows are driven from.
	 */
	@ParameterizedTest
	@ValueSource(strings = {"\\u0027", "\\u005C", "\\u005c", "\\uu0027", "\\uuuu005C"})
	public void breakingUnicodeEscapesAreRefused(@Nonnull String content) {
		assertTrue(PreferSpecificApiCheck.unicodeEscapeBreaksCharLiteral(content));
	}

	/**
	 * Each operand keeps {@code C} a constant expression (JLS 15.29), which javac inlines, so even a
	 * read before {@code C}'s initializer runs sees its value.
	 */
	@ParameterizedTest
	@ValueSource(strings = {
			"'c'", "true", "false", "1L", "1.5F", "1.5", "1.5d", "(1 - 2)", "(1 << 2)", "N", "\"\"\"\n\tb\"\"\"",
			"(1 & 2)", "~1", "(1 | 2)", "(8 >>> 1)", "(1 ^ 2)", "(4 / 2)", "(1 == 2)", "(1 >= 2)", "(1 > 2)",
			"(true && false)", "(1 <= 2)", "!true", "(true || false)", "(1 < 2)", "(5 % 2)", "(1 != 2)", "(8 >> 1)",
			"(2 * 3)", "-1", "+1", "(boolean) true", "(byte) 1", "(char) 98", "(double) 1", "(float) 1", "(int) 1.5",
			"(long) 1", "(short) 1"
	})
	public void constantOperandsProveAConstantElement(@Nonnull String operand) throws Exception {
		final var line = 9 + (int) operand.chars().filter(character -> character == '\n').count();
		assertEquals(
				List.of(line + ":error:Use 'List.of(...)' instead of 'Arrays.asList(...)'."),
				constantOperandEvents(operand)
		);
	}

	/**
	 * The index of the names a file declares is that file's own: one that declares no
	 * {@code Assertions} must not answer for the obscuring file checked beside it, in either order.
	 */
	@ParameterizedTest
	@ValueSource(booleans = {false, true})
	public void declaredNamesDoNotLeakBetweenFiles(boolean obscuringFirst) throws Exception {
		final var reporting = "preferspecificapi/cases.junit5.in.java";
		final var obscuring = "preferspecificapi/InputDeclaredNamesObscuredAssertions.java";
		final var expected = new ArrayList<String>();
		final var lines = TestResources.readResourceLines("/com/etk2000/checkstyle/inputs/" + reporting);
		// the fixture's markers are written for the minSdk its topic runs it at; the assertion rule has no floor
		for (var marker : BaseCheckTest.parseViolationMarkers(lines, Map.of("minSdk", "35")))
			expected.add(marker.line() + ":" + marker.message());
		assertFalse(expected.isEmpty(), "the reporting file lost its markers, the assertion would be vacuous");

		final var events = obscuringFirst
				? BaseCheckTest.runCheckOnFiles(PreferSpecificApiCheck.class, obscuring, reporting)
				: BaseCheckTest.runCheckOnFiles(PreferSpecificApiCheck.class, reporting, obscuring);
		assertTrue(
				events.stream().allMatch(event -> event.getFileName().endsWith("cases.junit5.in.java")),
				events::toString
		);
		assertEquals(expected, events.stream().map(event -> event.getLine() + ":" + event.getMessage()).toList());
	}

	/**
	 * This lives outside the topic's own fixtures because the project style forbids an
	 * explicitly typed for-each variable.
	 */
	@Test
	public void explicitForEachStringReceiverIsProven() throws Exception {
		final var events = BaseCheckTest.runCheck(
				PreferSpecificApiCheck.class,
				"prefervar/InputForEachStringReceiver.java",
				"minSdk",
				"35"
		);
		assertEquals(1, events.size(), "expected only the for-each receiver, got " + events);
		final var event = events.getFirst();
		assertEquals(8, event.getLine());
		assertEquals(SeverityLevel.ERROR, event.getSeverityLevel());
		assertEquals("Use '.isBlank()' instead of '.strip().isEmpty()'.", event.getMessage());
	}

	@Test
	public void explicitImportBeatsSiblingConstants() throws Exception {
		assertEquals(
				List.of("12:error:Use 'List.of(...)' instead of 'Arrays.asList(...)'."),
				eventsOf("preferspecificapi/siblingconstants/InputExplicitImportBeatsSiblingConstants.java")
		);
	}

	/**
	 * The sibling-file tests live outside the topic's slices: a sibling source file takes its name in
	 * every file of its directory, and a slice with an {@code // imports:} directive is checked from a
	 * copy in another one.
	 */
	@Test
	public void explicitImportBeatsSiblingHomonym() throws Exception {
		assertEquals(
				List.of(
						"17:error:Use '.isEmpty()' instead of '.length() == 0'.",
						"21:error:Use '.contains(...)' instead of '.indexOf(...) >= 0'.",
						"25:error:Use '.isEmpty()' instead of '.size() == 0'.",
						"29:error:Use 'List.of()' instead of 'Collections.emptyList()'.",
						"33:error:Use 'Map.of()' instead of 'Collections.emptyMap()'.",
						"37:error:Use 'Set.of()' instead of 'Collections.emptySet()'.",
						"41:error:Use '.getFirst()' instead of '.get(0)'.",
						"45:error:Use '.getLast()' instead of '.get(size() - 1)'.",
						"49:error:Use '.removeFirst()' instead of '.remove(0)'.",
						"53:error:Use '.removeLast()' instead of '.remove(size() - 1)'."
				),
				eventsOf("preferspecificapi/siblinghomonym/InputExplicitImportBeatsSiblingHomonym.java")
		);
	}

	@Test
	public void explicitImportBeatsSiblingShadow() throws Exception {
		assertEquals(
				List.of(
						"19:error:Use 'assertNull' instead of 'assertEquals' with a 'null' literal.",
						"23:error:Use '.toList()' instead of '.collect(Collectors.toUnmodifiableList())'.",
						"27:error:Use 'List.of()' instead of 'Collections.emptyList()'.",
						"31:error:Use 'List.of(...)' instead of 'Arrays.asList(...)'.",
						"35:error:Use '.sort(...)' instead of 'Collections.sort(...)'.",
						"39:error:Use 'List.copyOf(...)' instead of 'Collections.unmodifiableList(...)'.",
						"43:error:Use 'List.of(...)' instead of 'Collections.unmodifiableList(...)'."
				),
				eventsOf("preferspecificapi/siblingshadow/InputExplicitImportBeatsSibling.java")
		);
	}

	@Test
	public void explicitImportBeatsSiblingTypes() throws Exception {
		assertEquals(
				List.of("12:error:Use 'List.of(...)' instead of 'Arrays.asList(...)'."),
				eventsOf("preferspecificapi/siblingtypes/InputExplicitImportBeatsSiblingTypes.java")
		);
	}

	/** A sized array of any primitive type is one element of either list, so its zeros are no nulls. */
	@ParameterizedTest
	@ValueSource(strings = {"boolean", "byte", "char", "double", "float", "int", "long", "short"})
	public void freshSizedPrimitiveArrayIsOneElement(@Nonnull String type) throws Exception {
		assertEquals(
				List.of("5:error:Use 'List.of(...)' instead of 'Arrays.asList(...)'."),
				inlineEventsOf("""
						import java.util.Arrays;

						class P {
							int m() {
								return Arrays.asList(new %s[2]).size();
							}
						}""".formatted(type))
		);
	}

	/**
	 * A file whose imports take a replacement's {@code List}, {@code Map} or {@code Set}: the
	 * rewrite's inserted import would collide with or shadow them, so only the replacement through
	 * a name still free is reported. Each file needs imports no slice of the topic's whole-file run
	 * may share.
	 */
	@MethodSource("importCollisionCases")
	@ParameterizedTest
	public void importCollisionsTakeTheReplacementName(
			@Nonnull String file, @Nonnull List<String> expected
	) throws Exception {
		assertEquals(expected, eventsOf("preferspecificapi/importcollisions/" + file));
	}

	@Test
	public void inheritedMethodWalkDoesNotOverflow() throws Exception {
		final var lines = SupertypeChain.build(
				"prefervar/InputSupertypeChainInheritedText.java", SupertypeChain.DEEP, "String", "String"
		);
		final var content = String.join("\n", lines);
		final var events = SupertypeChain.onSmallStack(() ->
				BaseCheckTest.runCheckInline(PreferSpecificApiCheck.class, content, "minSdk", "35")
		);
		assertEquals(1, events.size(), "expected only the replaceAll call, got " + events);
		final var event = events.getFirst();
		assertEquals(SupertypeChain.lineContaining(lines, ".replaceAll(") + 1, event.getLine());
		assertEquals(SeverityLevel.ERROR, event.getSeverityLevel());
		assertEquals("Use '.replace(...)' instead of '.replaceAll(...)'.", event.getMessage());
	}

	/**
	 * A local an unbraced case group declares stays in scope in the later groups, where it hides the
	 * {@code List} field of its name, so {@code names.get(0)} there is the local's {@code Box.get}. The
	 * field read in another method is the partner. The project's own {@code NoCaseBraces} keeps an
	 * unbraced case-group local out of every linted fixture.
	 */
	@Test
	public void localOfAnEarlierCaseGroupHidesAListField() throws Exception {
		final var source = """
				import java.util.ArrayList;
				import java.util.List;

				class T {
					static final class Box {
						Object get(int i) {
							return null;
						}
					}

					private final List<String> names = new ArrayList<>();

					Object first(int kind) {
						switch (kind) {
							case 1:
								Box names = new Box();
								break;

							case 2:
								names = new Box();
								return names.get(0);

							default:
								break;
						}
						return null;
					}

					Object field() {
						return names.get(0);
					}
				}
				""";
		final var events = BaseCheckTest.runCheckInline(PreferSpecificApiCheck.class, source, "minSdk", "35");
		assertEquals(
				List.of("30:error:Use '.getFirst()' instead of '.get(0)'."),
				events.stream().map(event ->
						event.getLine() + ":" + event.getSeverityLevel() + ":" + event.getMessage()
				).toList()
		);
	}

	/**
	 * This lives outside the topic's own fixtures because the project style forbids an
	 * explicitly typed for-each variable.
	 */
	@Test
	public void loopVariableReceiverTypeIsResolved() throws Exception {
		final var events = BaseCheckTest.runCheck(
				PreferSpecificApiCheck.class,
				"prefervar/InputForEachReceiverScope.java",
				"minSdk",
				"35"
		);
		assertEquals(List.of(), events.stream().map(event -> event.getLine() + ":" + event.getMessage()).toList());
	}

	/**
	 * The boundary partners: a unicode escape for anything else, the octal escapes for the same two
	 * characters (decoded with the token, not ahead of it, so they survive), the characters written
	 * plainly, and the shapes that are not a unicode escape at all.
	 */
	@ParameterizedTest
	@ValueSource(strings = {
			"\\u0041", "\\u0022", "\\u0026", "\\u0028", "\\u005B", "\\u005D",
			"\\47", "\\134", "\\\\", "\\'", "\\n", "a", "", "\\", "\\u", "\\u002",
			"\\u00270", "u0027", "\\0027"
	})
	public void nonBreakingEscapesAreAccepted(@Nonnull String content) {
		assertFalse(PreferSpecificApiCheck.unicodeEscapeBreaksCharLiteral(content));
	}

	/**
	 * A method call, a variable that is not {@code final} or a cast to a boxed type leaves {@code C}
	 * a variable read in the order the classes initialize, which may still be null.
	 */
	@ParameterizedTest
	@ValueSource(strings = {"String.valueOf(1)", "notFinal", "(Integer) 1"})
	public void nonConstantOperandsLeaveAConstantUnproven(@Nonnull String operand) throws Exception {
		assertEquals(List.of(), constantOperandEvents(operand));
	}

	/**
	 * Each operator answers a primitive or a concatenated String, whatever its operands are, so an
	 * element it gives is proven even where the operand's type is not.
	 */
	@ParameterizedTest
	@ValueSource(strings = {
			"unknown() & 1", "field &= 1", "~unknown()", "unknown() | 1", "field |= 1", "unknown() >>> 1", "field >>>= 1",
			"unknown() ^ 1", "field ^= 1", "--field", "unknown() / 1", "field /= 1", "unknown() == 1", "unknown() >= 1",
			"unknown() > 1", "++field", "unknown() && other()", "unknown() <= 1", "unknown() instanceof String", "!unknown()",
			"unknown() || other()", "unknown() < 1", "unknown() - 1", "field -= 1", "unknown() % 1", "field %= 1",
			"unknown() != 1", "unknown() + 1", "field += 1", "field--", "field++", "unknown() << 1", "field <<= 1",
			"unknown() >> 1", "field >>= 1", "unknown() * 1", "field *= 1", "-unknown()", "+unknown()"
	})
	public void nonNullOperatorsProveAnElementOfUnknownType(@Nonnull String element) throws Exception {
		assertEquals(
				List.of("5:error:Use 'List.of(...)' instead of 'Arrays.asList(...)'."),
				inlineEventsOf("""
						import java.util.Arrays;

						class P {
							int m() {
								return Arrays.asList(%s, "c").size();
							}
						}""".formatted(element))
		);
	}

	/**
	 * The positive partner of {@link #unreadableChainLinksAreNotReported}: every link's return type
	 * is read, by reflection or as {@link ProvenTypes} proves it, so each call is reported.
	 */
	@Test
	public void readableChainLinksAreReported() throws Exception {
		assertEquals(
				List.of(
						"14:error:Use '.contains(...)' instead of '.indexOf(...) >= 0'.",
						"18:error:Use '.getFirst()' instead of '.get(0)'.",
						"26:error:Use '.getFirst()' instead of '.get(0)'.",
						"30:error:Use '.getLast()' instead of '.get(size() - 1)'.",
						"34:error:Use '.contains(...)' instead of '.indexOf(...) != -1'.",
						"38:error:Use '.getFirst()' instead of '.get(0)'."
				),
				eventsOf("preferspecificapi/unreadablechain/InputReadableChains.java")
		);
	}

	/**
	 * Shapes the runtime gate decides that no slice can hold: the fixture lint rejects a post
	 * increment, a reassigned pattern variable, a parenthesized name or operand, a local that could
	 * be {@code final}, a cast the lint calls redundant, a fully qualified name, an array creation a
	 * varargs call takes, an unbraced case group local, a static import of a type the file declares,
	 * and code that does not compile, which must still neither crash the check nor be reported. The
	 * pairs of generated nesting are the proof depth's boundaries, and that nesting is why they live
	 * here.
	 */
	@MethodSource("runtimeGateShapes")
	@ParameterizedTest(name = "{0}")
	public void runtimeGateOnShapesNoSliceCanHold(
			@Nonnull String shape, @Nonnull List<String> expected, @Nonnull String source
	) throws Exception {
		assertEquals(expected, inlineEventsOf(source), shape);
	}

	@ParameterizedTest
	@ValueSource(
			strings = {"siblingshadow/InputSiblingArraysStream.java", "siblingtypes/InputSiblingStreamFilteredByJdkObjects.java"}
	)
	public void siblingClassesProveNoStream(@Nonnull String file) throws Exception {
		assertEquals(List.of(), eventsOf("preferspecificapi/" + file));
	}

	/**
	 * The sibling wrapper is no JDK one, so it does not collapse, and the JDK {@code Arrays.asList}
	 * it is handed may be mutated by it. Read as the JDK's, the wrapper would collapse.
	 */
	@Test
	public void siblingCollectionsWrapperAndTheJdkArraysInsideAreNotReported() throws Exception {
		assertEquals(List.of(), eventsOf("preferspecificapi/siblingshadow/InputSiblingCollectionsWrapsJdkArrays.java"));
	}

	@Test
	public void siblingConstantsAreNotProven() throws Exception {
		assertEquals(List.of(), eventsOf("preferspecificapi/siblingconstants/InputSiblingConstantsNotProven.java"));
	}

	/**
	 * The sibling {@code LinkedList.java} takes the receiver type's name ahead of {@code java.util.*}
	 * (JLS 6.4.1), the sibling {@code Properties.java} the name a call chain's receiver type is
	 * read through, and the sibling {@code List.java}, {@code Map.java} and {@code Set.java} the
	 * names an inserted {@code java.util} import would shadow, so nothing here is the JDK's.
	 */
	@Test
	public void siblingHomonymCleanViaWildcard() throws Exception {
		assertEquals(List.of(), eventsOf("preferspecificapi/siblinghomonym/cases.clean.java"));
	}

	/**
	 * The sibling homonyms are looked for beside each file in turn: one checker run over the
	 * sibling directory and then a file elsewhere must read that file's {@code LinkedList} as the
	 * JDK's, not as the previous file's sibling.
	 */
	@Test
	public void siblingHomonymsDoNotSurviveIntoTheNextFile() throws Exception {
		final var events = BaseCheckTest.runCheckOnFiles(
				PreferSpecificApiCheck.class,
				"preferspecificapi/siblinghomonym/cases.clean.java",
				"preferspecificapi/InputOnDemandLinkedListAfterSiblingHomonym.java"
		);
		assertEquals(
				List.of(
						"InputOnDemandLinkedListAfterSiblingHomonym.java:8:error:Use '.getFirst()' instead of '.get(0)'."
				),
				events.stream()
						.map(event ->
								Path.of(event.getFileName()).getFileName() + ":" + event.getLine() + ":"
										+ event.getSeverityLevel() + ":" + event.getMessage()
						)
						.toList()
		);
	}

	@Test
	public void siblingShadowCleanViaWildcard() throws Exception {
		assertEquals(List.of(), eventsOf("preferspecificapi/siblingshadow/cases.clean.java"));
	}

	@Test
	public void siblingStringShadowsJavaLang() throws Exception {
		assertEquals(List.of(), eventsOf("preferspecificapi/siblingstring/cases.clean.java"));
	}

	@Test
	public void siblingTypesAreNotProven() throws Exception {
		assertEquals(List.of(), eventsOf("preferspecificapi/siblingtypes/InputSiblingTypesNotProven.java"));
	}

	/**
	 * A trailing comma adds no element to a fresh array, so two elements and a comma stay an error
	 * while three warn. No slice can hold one: NoArrayTrailingComma rejects it in a fixture.
	 */
	@Test
	public void trailingCommaIsNoElement() throws Exception {
		assertEquals(
				List.of(
						"5:error:Use 'List.of(...)' instead of 'Arrays.asList(...)'.",
						"6:warning:Consider using 'List.of(...)' instead of 'Arrays.asList(...)'."
				),
				inlineEventsOf("""
						import java.util.Arrays;

						class P {
							void m() {
								final var two = Arrays.asList(new String[]{"a", "b",});
								final var three = Arrays.asList(new String[]{"a", "b", "c",});
							}
						}""")
		);
	}

	/**
	 * A bare-name receiver whose type nothing proves fails open as an implicitly typed lambda
	 * parameter, bare or written {@code var}, or an inherited field, and closed as a {@code var}
	 * local, whose initializer may be of any type.
	 */
	@Test
	public void unprovenBareNamesFailOpenOnlyOffAVarLocal() throws Exception {
		assertEquals(
				List.of(
						"10:error:Use '.getFirst()' instead of '.get(0)'.",
						"14:error:Use '.getFirst()' instead of '.get(0)'.",
						"18:error:Use '.getFirst()' instead of '.get(0)'."
				),
				eventsOf("preferspecificapi/unreadablechain/InputUnprovenBareNames.java")
		);
	}

	/**
	 * A call whose return type is a class beside the file, which is never on the checkstyle
	 * classpath, a member type this file declares, or a type variable, read at its erasure
	 * {@code Object}, carries no type the rewrite can rest on, so a {@code get(0)} or
	 * {@code indexOf} on it is not reported.
	 */
	@Test
	public void unreadableChainLinksAreNotReported() throws Exception {
		assertEquals(List.of(), eventsOf("preferspecificapi/unreadablechain/cases.clean.java"));
	}
}