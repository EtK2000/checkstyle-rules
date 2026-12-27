package com.etk2000.checkstyle.work;

import java.lang.instrument.ClassFileTransformer;
import java.lang.instrument.Instrumentation;
import java.security.ProtectionDomain;
import java.util.Set;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

/**
 * The java agent of the {@code scalingTest} task: makes the production classes count their work in
 * {@link WorkCounter} as they load.
 */
public final class WorkInstrumenter implements ClassFileTransformer {
	private static final String AST = "com/puppycrawl/tools/checkstyle/api/DetailAST";
	/**
	 * The library calls that hide a loop, as {@code owner.name(descriptor)}. The {@link WorkCounter} method
	 * of the same name stands in for each.
	 */
	static final Set<String> CHARGED = Set.of(
			AST + ".findFirstToken(I)L" + AST + ";",
			AST + ".getChildCount(I)I",
			AST + ".getLastChild()L" + AST + ";",
			"java/lang/String.codePointCount(II)I",
			"java/lang/String.contains(Ljava/lang/CharSequence;)Z",
			"java/lang/String.indexOf(I)I",
			"java/lang/String.indexOf(II)I",
			"java/lang/String.indexOf(Ljava/lang/String;)I",
			"java/lang/String.indexOf(Ljava/lang/String;I)I",
			"java/lang/String.isBlank()Z",
			"java/lang/String.lastIndexOf(I)I",
			"java/lang/String.lastIndexOf(II)I",
			"java/lang/String.offsetByCodePoints(II)I",
			"java/lang/String.strip()Ljava/lang/String;",
			"java/lang/String.substring(I)Ljava/lang/String;",
			"java/lang/String.substring(II)Ljava/lang/String;",
			"java/lang/String.trim()Ljava/lang/String;",
			"java/lang/StringBuilder.toString()Ljava/lang/String;",
			"java/util/ArrayList.add(ILjava/lang/Object;)V",
			"java/util/ArrayList.addFirst(Ljava/lang/Object;)V",
			"java/util/ArrayList.contains(Ljava/lang/Object;)Z",
			"java/util/ArrayList.indexOf(Ljava/lang/Object;)I",
			"java/util/ArrayList.remove(I)Ljava/lang/Object;",
			"java/util/ArrayList.removeFirst()Ljava/lang/Object;",
			"java/util/List.add(ILjava/lang/Object;)V",
			"java/util/List.addFirst(Ljava/lang/Object;)V",
			"java/util/List.contains(Ljava/lang/Object;)Z",
			"java/util/List.copyOf(Ljava/util/Collection;)Ljava/util/List;",
			"java/util/List.indexOf(Ljava/lang/Object;)I",
			"java/util/List.remove(I)Ljava/lang/Object;",
			"java/util/List.removeFirst()Ljava/lang/Object;",
			"java/util/regex/Pattern.matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;"
	);

	@CheckReturnValue
	@Nonnull
	static byte[] instrument(@Nonnull byte[] classFile) {
		final var writer = new ClassWriter(ClassWriter.COMPUTE_MAXS);
		new ClassReader(classFile).accept(
				new ClassVisitor(Opcodes.ASM9, writer) {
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
						return new CountingMethodVisitor(
								super.visitMethod(access, name, descriptor, signature, exceptions)
						);
					}
				},
				0
		);
		return writer.toByteArray();
	}

	@CheckReturnValue
	static boolean isProduction(@Nullable String name, @Nullable String location) {
		return name != null && name.startsWith("com/etk2000/checkstyle/")
				&& location != null && location.endsWith("/classes/java/main/");
	}

	@CheckReturnValue
	@Nullable
	private static String locationOf(@Nullable ProtectionDomain domain) {
		final var source = domain == null ? null : domain.getCodeSource();
		final var location = source == null ? null : source.getLocation();
		return location == null ? null : location.getPath();
	}

	public static void premain(@Nullable String arguments, @Nonnull Instrumentation instrumentation) {
		instrumentation.addTransformer(new WorkInstrumenter());
	}

	@CheckReturnValue
	@Nullable
	@Override
	public byte[] transform(
			@Nullable ClassLoader loader,
			@Nullable String className,
			@Nullable Class<?> classBeingRedefined,
			@Nullable ProtectionDomain protectionDomain,
			@Nonnull byte[] classfileBuffer
	) {
		if (!isProduction(className, locationOf(protectionDomain)))
			return null;

		try {
			return instrument(classfileBuffer);
		}
		catch (RuntimeException e) {
			// the JVM swallows what a transformer throws and loads the class as it was
			WorkCounter.failWith("Could not instrument " + className + ", so its work is not counted: " + e);
			return null;
		}
	}
}