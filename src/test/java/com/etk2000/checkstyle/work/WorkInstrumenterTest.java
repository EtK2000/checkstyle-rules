package com.etk2000.checkstyle.work;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etk2000.checkstyle.ast.AstResolve;

import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.CodeSource;
import java.security.ProtectionDomain;
import java.security.cert.Certificate;
import java.util.HashSet;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ResourceLock(Instrumented.LOCK)
public class WorkInstrumenterTest {
	private static final String PRODUCTION_CLASS = "com/etk2000/checkstyle/ast/AstResolve";
	private static final String PRODUCTION_URL = "file:/x/build/classes/java/main/";

	@CheckReturnValue
	@Nonnull
	private static byte[] classFileOf(@Nonnull Class<?> type) throws Exception {
		try (var classFile = type.getResourceAsStream(type.getSimpleName() + ".class")) {
			assertNotNull(classFile);
			return classFile.readAllBytes();
		}
	}

	@CheckReturnValue
	@Nonnull
	private static ProtectionDomain domainAt(@Nullable String url) throws Exception {
		final var location = url == null ? null : URI.create(url).toURL();
		return new ProtectionDomain(new CodeSource(location, (Certificate[]) null), null);
	}

	@Test
	public void testEveryProductionClassLoadsInstrumented() throws Exception {
		final var root = Path.of(AstResolve.class.getProtectionDomain().getCodeSource().getLocation().toURI());
		final var loader = new InstrumentingClassLoader("com.etk2000.checkstyle.");
		final var loaded = new HashSet<String>();
		try (var files = Files.walk(root)) {
			for (var file : files.filter(found -> found.toString().endsWith(".class")).sorted().toList()) {
				final var path = root.relativize(file).toString();
				final var name = path.replace(".class", "").replace('/', '.').replace('\\', '.');
				// initializing a class makes the JVM verify it
				assertDoesNotThrow(() -> Class.forName(name, true, loader), name);
				loaded.add(name);
			}
		}
		assertTrue(loaded.contains(AstResolve.class.getName()), () -> "only " + loaded + " under " + root);
	}

	@CsvSource({
			"com/etk2000/checkstyle/ast/AstResolve, /x/build/classes/java/main/, true",
			"com/etk2000/checkstyle/ast/AstResolveTest, /ci/main/checkstyle-rules/build/classes/java/test/, false",
			"com/etk2000/checkstyle/work/WorkCounter, /x/build/classes/java/test/, false",
			"com/etk2000/checkstylez/Other, /x/build/classes/java/main/, false",
			"com/puppycrawl/tools/checkstyle/JavaParser, /x/build/classes/java/main/, false",
			"java/lang/String, , false",
			"com/etk2000/checkstyle/ast/AstResolve, , false",
			", /x/build/classes/java/main/, false"
	})
	@ParameterizedTest
	public void testIsProduction(@Nullable String name, @Nullable String location, boolean expected) {
		assertEquals(expected, WorkInstrumenter.isProduction(name, location));
	}

	@Test
	public void testTransformFailureFailsTheNextCount() throws Exception {
		final var domain = domainAt(PRODUCTION_URL);
		try {
			assertNull(new WorkInstrumenter().transform(null, PRODUCTION_CLASS, null, domain, new byte[0]));
			final var error = assertThrows(IllegalStateException.class, WorkCounter::count);
			final var expected = "Could not instrument " + PRODUCTION_CLASS + ", so its work is not counted: ";
			assertTrue(error.getMessage().startsWith(expected), error::getMessage);
		}
		finally {
			WorkCounter.failWith(null);
		}
	}

	@Test
	public void testTransformOnlyProductionClasses() throws Exception {
		final var classFile = classFileOf(AstResolve.class);
		final var instrumenter = new WorkInstrumenter();
		assertNotNull(instrumenter.transform(null, PRODUCTION_CLASS, null, domainAt(PRODUCTION_URL), classFile));
		final var testDomain = domainAt("file:/x/classes/java/test/");
		assertNull(instrumenter.transform(null, PRODUCTION_CLASS, null, testDomain, classFile));
		assertNull(instrumenter.transform(null, PRODUCTION_CLASS, null, domainAt(null), classFile));
		assertNull(instrumenter.transform(null, PRODUCTION_CLASS, null, new ProtectionDomain(null, null), classFile));
		assertNull(instrumenter.transform(null, PRODUCTION_CLASS, null, null, classFile));
		assertNull(instrumenter.transform(null, null, null, domainAt(PRODUCTION_URL), classFile));
	}
}