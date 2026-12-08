package com.etk2000.checkstyle;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * A classpath a thread {@linkplain ProjectTypes#enter entered}, which closing takes it back to
 * what it had before, along with any scope entered inside this one and left open.
 */
public final class ProjectTypesScope implements AutoCloseable {
	@Nonnull
	final ProjectTypes types;
	/** What the thread had installed when this was entered, {@code null} for the plugin's own loader. */
	@Nullable
	final ProjectTypesScope previous;
	/** Read and written only by the thread that entered this. */
	boolean closed;

	ProjectTypesScope(@Nonnull ProjectTypes types, @Nullable ProjectTypesScope previous) {
		this.previous = previous;
		this.types = types;
	}

	/**
	 * Restores what the thread had installed before this was entered. Closing it again does
	 * nothing, and it must be closed on the thread that entered it.
	 */
	@Override
	public void close() {
		if (!closed)
			ProjectTypes.exit(this);
	}
}