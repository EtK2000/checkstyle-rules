package com.etk2000.checkstyle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.parallel.Isolated;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.MalformedParameterizedTypeException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Every entry point of {@link ReflectionUtil} against project classes whose signatures name types
 * missing from the classpath, which the classes Checkstyle's own dependencies once supplied now
 * are: no answer may escape as a {@link LinkageError} or another missing-type error, since an Error
 * escaping a check aborts the whole run. Installs its own {@link ProjectTypes}, so it runs alone.
 */
@Isolated
public class ReflectionUtilMissingDependencyTest {
	private static final List<String> CLASSES = List.of(
			"lib.ExtendsMissing",
			"lib.GenericMissing",
			"lib.ImplementsMissing",
			"lib.MissingSam",
			"lib.UsesMissing",
			"lib.UsesMissing.Inner",
			"lib.UsesMissing.Sam"
	);
	private static final List<String> MEMBERS = List.of(
			"apply",
			"field",
			"generic",
			"get",
			"Inner",
			"lib",
			"list",
			"missing.Dep",
			"run",
			"sget",
			"size",
			"take",
			"thrower",
			"varargs"
	);

	@Nonnull
	@TempDir
	static Path dir;
	@Nonnull
	private static ProjectTypesScope scope;

	@CheckReturnValue
	@Nullable
	private static Object[] argumentsFor(
			@Nonnull Method method, @Nonnull String clazz, @Nonnull String member, boolean flag
	) throws Exception {
		final var types = method.getParameterTypes();
		final var arguments = new Object[types.length];
		var firstString = true;
		for (var i = 0; i < types.length; ++i) {
			final var type = types[i];
			if (type == String.class) {
				arguments[i] = firstString ? clazz : member;
				firstString = false;
			}
			else if (type == int.class)
				arguments[i] = 1;
			else if (type == boolean.class)
				arguments[i] = flag;
			else if (type == List.class)
				arguments[i] = List.of(clazz, member);
			else if (type == Set.class)
				arguments[i] = Set.copyOf(List.of(clazz, member));
			else if (type == Class.class) {
				try {
					arguments[i] = Class.forName(
							clazz.replace(".UsesMissing.", ".UsesMissing$"), false, ProjectTypes.current().loader
					);
				}
				catch (LinkageError e) {
					return null;
				}
			}
			else
				return null;
		}
		return arguments;
	}

	@BeforeAll
	static void installClassesWithMissingDependencies() throws Exception {
		scope = ProjectTypes.enter(new ProjectClasspathFile(
				List.of(), List.of(TestJars.jar(dir, "missingdeps", List.of("lib/")))
		));
	}

	@CheckReturnValue
	private static boolean isMissingTypeError(@Nonnull Throwable thrown) {
		for (var cause = thrown; cause != null; cause = cause.getCause()) {
			if (cause instanceof LinkageError || cause instanceof SecurityException
					|| cause instanceof TypeNotPresentException
					|| cause instanceof MalformedParameterizedTypeException)
				return true;
		}
		return false;
	}

	@AfterAll
	static void restorePluginLoader() {
		scope.close();
	}

	/** Calls {@code method} with every argument shape its parameters take, failing on a missing-type error. */
	private static void sweep(@Nonnull Method method) throws Exception {
		method.setAccessible(true);
		var invocations = 0;
		for (var clazz : CLASSES) {
			for (var member : Stream.concat(MEMBERS.stream(), CLASSES.stream()).toList()) {
				for (var flag : new boolean[]{false, true}) {
					final var arguments = argumentsFor(method, clazz, member, flag);
					if (arguments == null)
						continue;

					++invocations;
					try {
						method.invoke(null, arguments);
					}
					catch (InvocationTargetException e) {
						if (isMissingTypeError(e.getCause())) {
							fail(
									method.getName() + Arrays.toString(arguments) + " threw " + e.getCause(),
									e.getCause()
							);
						}
					}
				}
			}
		}
		assertNotEquals(0, invocations, "no argument shape fits " + method);
	}

	@Test
	public void testConstructorNamingAMissingTypeReadsAsUnreadable() {
		assertNull(ReflectionUtil.constructorShapes("lib.GenericConstructorMissing"));
		assertNull(ReflectionUtil.constructorShapes("lib.UsesMissing"));
	}

	/**
	 * Constructors that cannot be read leave the explicit {@code <Object>} in place, even where the
	 * arguments select one without type variables, beside the argument-free boundary, whose diamond
	 * infers {@code Object} whatever the constructors are.
	 */
	@Test
	public void testDiamondOfAClassWithUnreadableConstructorsKeepsItsObjectTypeArguments() throws Exception {
		assertEquals(
				List.of("8:Use the diamond operator '<>' instead of explicit '<Object>' with 'var'."),
				BaseCheckTest.runCheck(PreferVarCheck.class, "prefervar/InputUnreadableConstructors.java").stream()
						.map(event -> event.getLine() + ":" + event.getMessage())
						.toList()
		);
	}

	@TestFactory
	public Stream<DynamicTest> testEntryPointSurvivesMissingDependency() {
		return Arrays.stream(ReflectionUtil.class.getDeclaredMethods())
				.filter(method ->
						Modifier.isStatic(method.getModifiers()) && !Modifier.isPrivate(method.getModifiers())
								&& !method.isSynthetic()
				)
				.sorted(Comparator.comparing(Method::toGenericString))
				.map(method -> DynamicTest.dynamicTest(method.toGenericString(), () -> sweep(method)));
	}

	@Test
	public void testMissingSuperclassReadsAsUnresolvable() {
		assertFalse(ReflectionUtil.isResolvableClass("lib.ExtendsMissing"));
		assertTrue(ReflectionUtil.isResolvableClass("lib.UsesMissing"));
	}
}