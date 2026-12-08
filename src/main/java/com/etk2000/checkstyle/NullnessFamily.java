package com.etk2000.checkstyle;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * The annotations a fix writes from, by fully qualified name: a non-null one, a nullable one, and
 * the family's own {@code @CheckReturnValue}, null when it has none.
 */
public record NullnessFamily(@Nonnull String nonNull, @Nonnull String nullable, @Nullable String checkReturnValue) {
	/** The package of {@code fqcn}, empty for one in the unnamed package. */
	@CheckReturnValue
	@Nonnull
	static String packageOf(@Nonnull String fqcn) {
		final var dot = fqcn.lastIndexOf('.');
		return dot < 0 ? "" : fqcn.substring(0, dot);
	}

	/** The package of its non-null annotation. */
	@CheckReturnValue
	@Nonnull
	String packageName() {
		return packageOf(nonNull);
	}

	/** Each annotation it has, non-null, nullable, then its {@code @CheckReturnValue}. */
	@CheckReturnValue
	@Nonnull
	List<String> roles() {
		final var roles = new ArrayList<>(List.of(nonNull, nullable));
		if (checkReturnValue != null)
			roles.add(checkReturnValue);
		return roles;
	}
}