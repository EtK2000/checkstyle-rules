package com.etk2000.checkstyle;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.puppycrawl.tools.checkstyle.api.AbstractCheck;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/** The project's own checks, as the shipped {@code checkstyle.xml} registers them. */
final class RegisteredChecks {
	private static final Pattern CUSTOM_MODULE =
			Pattern.compile("<module name=\"(com\\.etk2000\\.checkstyle\\.\\w+)\"");

	/**
	 * Every {@link AbstractCheck} module of this project that {@code checkstyle.xml} registers, in
	 * file order. A future check is covered the moment it is registered, rather than whenever
	 * someone remembers a hand-written list.
	 */
	@CheckReturnValue
	@Nonnull
	static List<Class<? extends AbstractCheck>> all() throws Exception {
		final String xml;
		try (var in = RegisteredChecks.class.getResourceAsStream("/com/etk2000/checkstyle/checkstyle.xml")) {
			assertNotNull(in, "checkstyle.xml is not on the test classpath");
			xml = new String(in.readAllBytes(), StandardCharsets.UTF_8);
		}

		final var found = new ArrayList<Class<? extends AbstractCheck>>();
		final var matcher = CUSTOM_MODULE.matcher(xml);
		while (matcher.find()) {
			final var type = Class.forName(matcher.group(1));
			if (AbstractCheck.class.isAssignableFrom(type))
				found.add(type.asSubclass(AbstractCheck.class));
		}

		// pins the extraction itself: a broken regex would otherwise yield an empty roster and pass
		// every parameterized case built on it vacuously
		assertTrue(
				found.containsAll(List.of(EmptyBodyCheck.class, FieldSortingCheck.class, PreferVarCheck.class)),
				"module regex did not match the known checks; matched " + found
		);
		return List.copyOf(found);
	}

	private RegisteredChecks() {
	}
}