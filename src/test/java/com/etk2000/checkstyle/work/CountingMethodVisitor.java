package com.etk2000.checkstyle.work;

import java.util.HashSet;
import java.util.Set;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;

/**
 * Makes a method add one to {@link WorkCounter#count} when entered and at every backward jump it reaches,
 * which is once per loop iteration, and calls the {@link WorkCounter} stand-in for each library call in
 * {@link WorkInstrumenter#CHARGED}.
 */
final class CountingMethodVisitor extends MethodVisitor {
	private static final String COUNTER = Type.getInternalName(WorkCounter.class);

	@CheckReturnValue
	@Nonnull
	private static String withReceiver(@Nonnull String owner, @Nonnull String descriptor) {
		final var receiver = owner.equals("java/util/ArrayList") ? "java/util/List" : owner;
		return "(L" + receiver + ";" + descriptor.substring(1);
	}

	private final Set<Label> visited = new HashSet<>();

	CountingMethodVisitor(@Nonnull MethodVisitor delegate) {
		super(Opcodes.ASM9, delegate);
	}

	private void countOne() {
		super.visitFieldInsn(Opcodes.GETSTATIC, COUNTER, "count", "J");
		super.visitInsn(Opcodes.LCONST_1);
		super.visitInsn(Opcodes.LADD);
		super.visitFieldInsn(Opcodes.PUTSTATIC, COUNTER, "count", "J");
	}

	@Override
	public void visitCode() {
		super.visitCode();
		countOne();
	}

	@Override
	public void visitJumpInsn(int opcode, @Nonnull Label label) {
		if (visited.contains(label))
			countOne();
		super.visitJumpInsn(opcode, label);
	}

	@Override
	public void visitLabel(@Nonnull Label label) {
		visited.add(label);
		super.visitLabel(label);
	}

	@Override
	public void visitMethodInsn(
			int opcode,
			@Nonnull String owner,
			@Nonnull String name,
			@Nonnull String descriptor,
			boolean isInterface
	) {
		// a constructor has no stand-in to call instead, so its arguments are copied for the charge
		if (owner.equals("java/math/BigInteger") && name.equals("<init>")
				&& descriptor.equals("(Ljava/lang/String;I)V")) {
			super.visitInsn(Opcodes.DUP2);
			super.visitMethodInsn(Opcodes.INVOKESTATIC, COUNTER, "parsing", "(Ljava/lang/String;I)V", false);
		}

		// a super call has to stay one
		if (opcode == Opcodes.INVOKESPECIAL || !WorkInstrumenter.CHARGED.contains(owner + "." + name + descriptor)) {
			super.visitMethodInsn(opcode, owner, name, descriptor, isInterface);
			return;
		}

		final var standIn = opcode == Opcodes.INVOKESTATIC ? descriptor : withReceiver(owner, descriptor);
		super.visitMethodInsn(Opcodes.INVOKESTATIC, COUNTER, name, standIn, false);
	}
}