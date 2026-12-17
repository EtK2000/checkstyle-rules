package com.etk2000.checkstyle;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/**
 * The guesses Java naming conventions allow about a dotted name's segment: a package starts
 * lowercase, a type uppercase. javac allows either spelling for either, so these are guesses, and a
 * segment starting with neither ({@code _x}, {@code $X}) is neither.
 */
public final class JavaNaming {
	/** The prefix of the JDK's own {@code java.*} packages, where no class outside the JDK may be declared. */
	static final String JDK_PACKAGE_PREFIX = "java.";

	@CheckReturnValue
	public static boolean looksLikePackage(@Nonnull String segment) {
		return !segment.isEmpty() && Character.isLowerCase(segment.charAt(0));
	}

	@CheckReturnValue
	public static boolean looksLikeType(@Nonnull String segment) {
		return looksLikeType(segment, 0);
	}

	/** Whether the segment of the dotted {@code name} starting at {@code segmentStart} looks like a type. */
	@CheckReturnValue
	public static boolean looksLikeType(@Nonnull String name, int segmentStart) {
		return segmentStart < name.length() && Character.isUpperCase(name.charAt(segmentStart));
	}

	private JavaNaming() {
	}
}