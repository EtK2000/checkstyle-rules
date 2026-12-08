package com.etk2000.checkstyle.testhelpers;

/**
 * Test helper whose fields differ only in whether reading one can be dropped: a constant
 * ({@code CONSTANT}, {@code GUARDED_CONSTANT}), a {@code static final} that is no constant
 * ({@code COMPUTED}), a mutable static ({@code counter}, {@code guardedCounter}), a {@code volatile}
 * instance field ({@code flag}, {@code guardedFlag}) and a plain one ({@code plain}, {@code guarded},
 * {@code packaged}), each public, protected or package-private, and a private one ({@code hidden})
 * that no subclass inherits.
 */
public class ClasspathFieldStability {
	public static final int COMPUTED = Integer.parseInt("4");
	public static final int CONSTANT = 4;
	protected static final int GUARDED_CONSTANT = 4;
	public static int counter;
	protected static int guardedCounter;

	public volatile int flag;
	protected int guarded;
	protected volatile int guardedFlag;
	private int hidden;
	int packaged;
	public int plain;
}