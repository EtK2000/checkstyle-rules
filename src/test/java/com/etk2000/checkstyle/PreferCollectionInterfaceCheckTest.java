package com.etk2000.checkstyle;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/**
 * The sibling-file tests live outside the topic's slices: a sibling source file takes its name in
 * every file of its directory, and a slice with an {@code // imports:} directive is checked from a
 * copy in another one.
 */
public class PreferCollectionInterfaceCheckTest {
	@CheckReturnValue
	@Nonnull
	private static List<String> eventsOf(@Nonnull String file) throws Exception {
		return BaseCheckTest.runCheck(PreferCollectionInterfaceCheck.class, file).stream()
				.map(event -> event.getLine() + ":" + event.getSeverityLevel() + ":" + event.getMessage())
				.toList();
	}

	/**
	 * A single-type import names the JDK class outright (JLS 7.5.1), so a sibling homonym of the
	 * concrete class or of the interface the rewrite would import takes neither name.
	 */
	@ParameterizedTest
	@ValueSource(strings = {"siblinghomonym", "siblinglist"})
	public void explicitImportBeatsSiblingHomonym(@Nonnull String directory) throws Exception {
		final var expectedLines = "siblinghomonym".equals(directory) ? List.of(12, 18) : List.of(11, 17);
		assertEquals(
				expectedLines.stream().map(line ->
						line + ":warning:Consider using 'List' instead of 'ArrayList'."
				).toList(),
				eventsOf("prefercollectioninterface/" + directory + "/InputExplicitImportBeatsSiblingHomonym.java")
		);
	}

	/** The sibling {@code ArrayList.java} takes the name ahead of {@code java.util.*} (JLS 6.4.1). */
	@Test
	public void siblingConcreteTypeHomonymIsNotACollection() throws Exception {
		assertEquals(List.of(), eventsOf("prefercollectioninterface/siblinghomonym/cases.clean.java"));
	}

	/**
	 * The sibling {@code List.java} takes the interface's name, through an on-demand import of
	 * {@code java.util} and through no import of it at all, so the rewrite's
	 * {@code import java.util.List} would rebind it.
	 */
	@ParameterizedTest
	@ValueSource(strings = {"cases.clean.java", "InputSingleTypeImportOfArrayListBesideSiblingList.java"})
	public void siblingInterfaceHomonymBlocksTheRewrite(@Nonnull String file) throws Exception {
		assertEquals(List.of(), eventsOf("prefercollectioninterface/siblinglist/" + file));
	}
}