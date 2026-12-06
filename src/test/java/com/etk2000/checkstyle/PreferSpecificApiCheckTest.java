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
	/** Each event of the check over {@code file}, as {@code line:severity:message}. */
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
				Arguments.of("InputOnDemandImportOfAwt.java", List.of("17:error:Use 'Map.of()' instead of 'Collections.emptyMap()'.")),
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
				Arguments.of("InputSingleTypeImportOfAwtList.java", List.of("18:error:Use 'Map.of()' instead of 'Collections.emptyMap()'.")),
				Arguments.of("InputStaticImportBesidePatternOfItsName.java", List.of()),
				Arguments.of(
						"InputStaticImportOfAFieldNamedList.java",
						List.of("18:error:Use 'Map.of()' instead of 'Collections.emptyMap()'.")
				)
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
		assertTrue(events.stream().allMatch(event -> event.getFileName().endsWith("cases.junit5.in.java")), events::toString);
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
						"18:error:Use 'assertNull' instead of 'assertEquals' with a 'null' literal.",
						"22:error:Use '.toList()' instead of '.collect(Collectors.toUnmodifiableList())'.",
						"26:error:Use 'List.of()' instead of 'Collections.emptyList()'.",
						"30:error:Use 'List.of(...)' instead of 'Arrays.asList(...)'.",
						"34:error:Use '.sort(...)' instead of 'Collections.sort(...)'.",
						"38:error:Use 'List.copyOf(...)' instead of 'Collections.unmodifiableList(...)'.",
						"42:error:Use 'List.of(...)' instead of 'Collections.unmodifiableList(...)'."
				),
				eventsOf("preferspecificapi/siblingshadow/InputExplicitImportBeatsSibling.java")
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
	public void importCollisionsTakeTheReplacementName(@Nonnull String file, @Nonnull List<String> expected) throws Exception {
		assertEquals(expected, eventsOf("preferspecificapi/importcollisions/" + file));
	}

	@Test
	public void inheritedMethodWalkDoesNotOverflow() throws Exception {
		final var lines = SupertypeChain.build("prefervar/InputSupertypeChainInheritedText.java", SupertypeChain.DEEP, "String", "String");
		final var content = String.join("\n", lines);
		final var events = SupertypeChain.onSmallStack(() -> BaseCheckTest.runCheckInline(PreferSpecificApiCheck.class, content, "minSdk", "35"));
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
				events.stream().map(event -> event.getLine() + ":" + event.getSeverityLevel() + ":" + event.getMessage()).toList()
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

	@Test
	public void siblingCollectionsWrapperReportsJdkArraysInside() throws Exception {
		assertEquals(
				List.of("13:error:Use 'List.of(...)' instead of 'Arrays.asList(...)'."),
				eventsOf("preferspecificapi/siblingshadow/InputSiblingCollectionsWrapsJdkArrays.java")
		);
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
				List.of("InputOnDemandLinkedListAfterSiblingHomonym.java:8:error:Use '.getFirst()' instead of '.get(0)'."),
				events.stream()
						.map(event -> Path.of(event.getFileName()).getFileName() + ":" + event.getLine() + ":" + event.getSeverityLevel() + ":" + event.getMessage())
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