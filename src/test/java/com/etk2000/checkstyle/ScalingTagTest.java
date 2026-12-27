package com.etk2000.checkstyle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etk2000.checkstyle.ast.AstResolveScalingTest;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import org.junit.jupiter.api.Test;
import org.objectweb.asm.AnnotationVisitor;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.Handle;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;

/**
 * Holds {@link Scaling} to the tests that need it: one that asserts scaling without it would run where
 * nothing counts, and one that has it without asserting scaling would leave the {@code test} task for
 * nothing. A test may reach the assertion through helpers of its own class.
 */
public class ScalingTagTest {
	private record TestClass(
			@Nonnull Map<String, Set<String>> calls,
			@Nonnull Set<String> scaling,
			@Nonnull Set<String> tests
	) {
		@CheckReturnValue
		private boolean assertsScaling(@Nonnull String method) {
			final var pending = new ArrayDeque<>(Set.of(method));
			final var seen = new HashSet<String>();
			while (!pending.isEmpty()) {
				final var current = pending.pop();
				if (current.startsWith(ASSERTION))
					return true;
				if (seen.add(current))
					pending.addAll(calls.getOrDefault(current, Set.of()));
			}
			return false;
		}
	}

	private static final Set<String> EXEMPT = Set.of("ScalingAgentTest", "ScalingAssertionsTest");
	private static final String ASSERTION = Type.getInternalName(ScalingAssertions.class) + ".assertScalesLinearly(";
	private static final String KNOWN_TEST =
			Type.getInternalName(AstResolveScalingTest.class) + ".testVarAliasChainScalesLinearly()V";
	private static final String SCALING = Type.getDescriptor(Scaling.class);

	@CheckReturnValue
	@Nonnull
	private static TestClass read(@Nonnull Path classFile) throws IOException {
		final var read = new TestClass(new HashMap<>(), new TreeSet<>(), new TreeSet<>());
		final var reader = new ClassReader(Files.readAllBytes(classFile));
		final var visitor = new ClassVisitor(Opcodes.ASM9) {
			@CheckReturnValue
			@Nonnull
			@Override
			public MethodVisitor visitMethod(
					int access,
					@Nonnull String name,
					@Nonnull String descriptor,
					@Nullable String signature,
					@Nullable String[] exceptions
			) {
				final var method = reader.getClassName() + "." + name + descriptor;
				final var calls = read.calls().computeIfAbsent(method, ignored -> new HashSet<>());
				return new MethodVisitor(Opcodes.ASM9) {
					@Nullable
					@Override
					public AnnotationVisitor visitAnnotation(@Nonnull String annotation, boolean visible) {
						if (annotation.equals(SCALING))
							read.scaling().add(method);
						if (annotation.startsWith("Lorg/junit/jupiter/") && annotation.endsWith("Test;"))
							read.tests().add(method);
						return null;
					}

					@Override
					public void visitInvokeDynamicInsn(
							@Nonnull String lambda,
							@Nonnull String type,
							@Nonnull Handle bootstrap,
							@Nonnull Object... arguments
					) {
						for (var argument : arguments) {
							if (argument instanceof Handle handle)
								calls.add(handle.getOwner() + "." + handle.getName() + handle.getDesc());
						}
					}

					@Override
					public void visitMethodInsn(
							int opcode,
							@Nonnull String owner,
							@Nonnull String called,
							@Nonnull String type,
							boolean isInterface
					) {
						calls.add(owner + "." + called + type);
					}
				};
			}
		};
		reader.accept(visitor, ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
		return read;
	}

	@Test
	public void testExactlyTheTestsAssertingScalingAreMarked() throws Exception {
		final var root = Path.of(ScalingTagTest.class.getProtectionDomain().getCodeSource().getLocation().toURI());
		final var asserting = new TreeSet<String>();
		final var marked = new TreeSet<String>();
		try (var files = Files.walk(root)) {
			for (var file : files.filter(path -> path.toString().endsWith("Test.class")).toList()) {
				if (EXEMPT.contains(file.getFileName().toString().replace(".class", "")))
					continue;

				final var read = read(file);
				marked.addAll(read.scaling());
				read.tests().stream().filter(read::assertsScaling).forEach(asserting::add);
			}
		}
		assertTrue(asserting.contains(KNOWN_TEST), () -> "found only " + asserting);
		assertEquals(asserting, marked);
	}
}