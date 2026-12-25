package com.etk2000.checkstyle.gradle.fix;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

public class FqnResolverTest {
	@CheckReturnValue
	@Nonnull
	private static Stream<Arguments> malformedImportProvider() {
		return Stream.of(
				Arguments.of(List.of("import .Foo;", "import foo.;", "import wild.*;"), "wild.Foo"),
				Arguments.of(List.of("import .*;", "import foo.*;"), "foo.Foo"),
				Arguments.of(List.of("import foo..*;", "import good.*;"), "good.Foo"),
				Arguments.of(List.of("import ..foo.*;", "import good.*;"), "good.Foo")
		);
	}

	@Test
	public void testConflictScanIgnoresMalformedStaticImport() {
		final var lines = List.of("package x;", "import foo.Foo;", "import static .X;", "import static foo.X.;");
		assertFalse(
				PreferStaticImportConstantFixer.conflictsWithExistingStaticImport(
						lines, new boolean[lines.size()], "foo.Foo", "X"
				)
		);
	}

	@MethodSource("malformedImportProvider")
	@ParameterizedTest
	public void testMalformedImportsAreIgnoredDuringResolution(
			@Nonnull List<String> imports, @Nonnull String expected
	) {
		final var lines = new ArrayList<String>();
		lines.add("package x;");
		lines.addAll(imports);
		assertEquals(expected, FqnResolver.resolveFqcn(lines, new boolean[lines.size()], "Foo", null));
	}

	@Test
	public void testResolveParentlessFilePathFallsThroughToNone() {
		final var result = FqnResolver.resolve(List.of(), new boolean[0], "Helper", "Helper.java");
		assertEquals(FqnResolver.ResolutionSource.NONE, result.source());
		assertNull(result.fqn());
	}

	@Test
	public void testResolveUnparseableFilePathIsCaughtAndFallsThroughToNone() {
		// a NUL character (built at runtime to keep it out of the source) is not a legal
		// path element, so Path.of rejects it with InvalidPathException; resolve must catch
		// it rather than let it propagate
		final var invalidPath = "x" + (char) 0 + "y.java";
		final var result = FqnResolver.resolve(List.of(), new boolean[0], "Helper", invalidPath);
		assertEquals(FqnResolver.ResolutionSource.NONE, result.source());
		assertNull(result.fqn());
	}
}