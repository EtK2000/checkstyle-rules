package com.etk2000.checkstyle.gradle.fix;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Set;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

public class PassGateTest {
	@CheckReturnValue
	@Nonnull
	private static Set<String> split(@Nonnull String names) {
		return names.isEmpty() ? Set.of() : Set.of(names.split(","));
	}

	@CsvSource(delimiter = '|', value = {
			"''|java.util.List|false",
			"java.util.List|''|false",
			"java.util.List|java.util.List|false",
			"java.util.List|java.util.Map|false",
			"java.util.List|java.awt.List|true",
			"java.util.Map,java.util.List|java.util.Set,java.awt.List|true",
			"java.util.List|java.util.Lists|false",
			"java.util.List|com.foo.list|false",
			"java.util.List|static java.awt.List|false",
			"static java.util.List|java.awt.List|false",
			"static java.util.Map.of|static java.util.List.of|false",
			"java.util.Map.Entry|com.foo.Entry|true",
			"java.util.Map.Entry|java.util.Map|false"
	})
	@ParameterizedTest
	public void holdsBackImports(@Nonnull String queued, @Nonnull String asked, boolean expected) {
		final var gate = new PassGate();
		assertEquals(expected, gate.holdsBackImports(split(queued), split(asked)));
		assertEquals(expected, gate.deferred());
	}
}