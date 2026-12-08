package com.etk2000.checkstyle.testhelpers;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nonnull;

/**
 * Test helper: static fields whose type decides whether a call through them takes a {@code List}
 * argument ({@link ListSink}) or only an {@code ArrayList} ({@link ArrayListSink}). One is public,
 * which {@link ClasspathSinkHolderChild} hides, and one protected, which only a subclass reads.
 */
public class ClasspathSinkHolder {
	/** Takes only an {@code ArrayList}. */
	public static class ArrayListSink {
		public void take(@Nonnull ArrayList<String> values) {
		}
	}

	/** Takes any {@code List}. */
	public static class ListSink {
		public void take(@Nonnull List<String> values) {
		}
	}

	protected static final ListSink GUARDED_SINK = new ListSink();
	public static final ListSink SINK = new ListSink();
}