package com.etk2000.checkstyle.gradle.fix;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Stream;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Every registered fixer declares {@code fix} {@link Nonnull}, the contract {@code applyFixes}
 * enforces at run time by reporting a null as {@link SkipMessages#FIX_ERROR}. Read through
 * reflection, which works because {@code javax.annotation.Nonnull} has runtime retention.
 */
public class FixerContractTest {
	private static final class BothAnnotationsFixer implements CheckstyleFixer {
		@Nonnull
		@Nullable
		@Override
		public FixAttempt fix(@Nonnull List<String> lines, int lineIndex, int column) {
			return new SkipResult("stub");
		}
	}

	private static final class NonnullFixer implements CheckstyleFixer {
		@Nonnull
		@Override
		public FixAttempt fix(@Nonnull List<String> lines, int lineIndex, int column) {
			return new SkipResult("stub");
		}
	}

	private static final class NullableFixer implements CheckstyleFixer {
		@Nullable
		@Override
		public FixAttempt fix(@Nonnull List<String> lines, int lineIndex, int column) {
			return null;
		}
	}

	private static final class UnannotatedFixer implements CheckstyleFixer {
		@Override
		public FixAttempt fix(@Nonnull List<String> lines, int lineIndex, int column) {
			return new SkipResult("stub");
		}
	}

	@CheckReturnValue
	private static boolean declaresNonNullFix(
			@Nonnull Class<? extends CheckstyleFixer> fixerClass
	) throws NoSuchMethodException {
		final var fix = fixerClass.getMethod("fix", List.class, int.class, int.class);
		return fix.isAnnotationPresent(Nonnull.class) && !fix.isAnnotationPresent(Nullable.class);
	}

	@CheckReturnValue
	@Nonnull
	private static Stream<Arguments> registeredFixers() {
		return Stream.concat(
				CheckstyleFixAction.FIXERS.entrySet().stream(), CheckstyleFixAction.MODULE_ID_FIXERS.entrySet().stream()
		)
				.map(entry -> Arguments.of(entry.getKey(), entry.getValue()));
	}

	@Test
	public void testBothAnnotationsBreakTheContract() throws Exception {
		assertFalse(declaresNonNullFix(BothAnnotationsFixer.class));
	}

	@Test
	public void testNonnullKeepsTheContract() throws Exception {
		assertTrue(declaresNonNullFix(NonnullFixer.class));
	}

	@Test
	public void testNullableBreaksTheContract() throws Exception {
		assertFalse(declaresNonNullFix(NullableFixer.class));
	}

	@MethodSource("registeredFixers")
	@ParameterizedTest
	public void testRegisteredFixerDeclaresANonNullFix(
			@Nonnull String checkName, @Nonnull CheckstyleFixer fixer
	) throws Exception {
		assertTrue(declaresNonNullFix(fixer.getClass()), checkName);
	}

	@Test
	public void testUnannotatedBreaksTheContract() throws Exception {
		assertFalse(declaresNonNullFix(UnannotatedFixer.class));
	}
}