package com.etk2000.checkstyle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Isolated;

/**
 * The {@link ReflectionUtilTest} cases that clear the JVM-wide class cache or reset
 * {@code ReflectionUtil.classForNameCallCount}, which every other class calling into
 * {@link ReflectionUtil} shares, so they run alone.
 */
@Isolated
public class ReflectionUtilCacheTest {
	@Test
	public void testClearCacheDoesNotResetCounter() {
		ReflectionUtil.clearCache();
		ReflectionUtil.classForNameCallCount.set(0);
		assertTrue(ReflectionUtil.hasMethod("java.util.List", "size"));
		final var afterCall = ReflectionUtil.classForNameCallCount.get();
		assertNotEquals(0, afterCall);
		ReflectionUtil.clearCache();
		assertEquals(afterCall, ReflectionUtil.classForNameCallCount.get());
	}

	@Test
	public void testHasMethodCountInnerClassResolvesInOneCall() {
		ReflectionUtil.clearCache();
		ReflectionUtil.classForNameCallCount.set(0);
		assertTrue(ReflectionUtil.hasMethod("java.util.Map.Entry", "getKey"));
		assertEquals(1, ReflectionUtil.classForNameCallCount.get());
	}

	@Test
	public void testHasMethodCountMitigationFallsBackToSlowPath() {
		ReflectionUtil.clearCache();
		ReflectionUtil.classForNameCallCount.set(0);
		assertFalse(ReflectionUtil.hasMethod("pkg.Outer.lower.Inner", "x"));
		assertEquals(2, ReflectionUtil.classForNameCallCount.get());
	}

	@Test
	public void testHasMethodCountTopLevelClassResolvesInOneCall() {
		ReflectionUtil.clearCache();
		ReflectionUtil.classForNameCallCount.set(0);
		assertTrue(ReflectionUtil.hasMethod("java.util.List", "size"));
		assertEquals(1, ReflectionUtil.classForNameCallCount.get());
	}

	@Test
	public void testHasMethodCountTwoLevelInnerResolvesInOneCall() {
		ReflectionUtil.clearCache();
		ReflectionUtil.classForNameCallCount.set(0);
		assertTrue(ReflectionUtil.hasMethod(
				"com.etk2000.checkstyle.ReflectionUtilTest.TwoLevelOuter.TwoLevelMid.TwoLevelLeaf",
				"getValue"
		));
		assertEquals(1, ReflectionUtil.classForNameCallCount.get());
	}

	@Test
	public void testHasMethodCountUnresolvableCachedSecondCallZero() {
		ReflectionUtil.clearCache();
		assertFalse(ReflectionUtil.hasMethod("Bareword", "method"));
		ReflectionUtil.classForNameCallCount.set(0);
		assertFalse(ReflectionUtil.hasMethod("Bareword", "method"));
		assertEquals(0, ReflectionUtil.classForNameCallCount.get());
	}

	@Test
	public void testHasMethodCountUnresolvableTopLevelOneCall() {
		ReflectionUtil.clearCache();
		ReflectionUtil.classForNameCallCount.set(0);
		assertFalse(ReflectionUtil.hasMethod("Bareword", "method"));
		assertEquals(1, ReflectionUtil.classForNameCallCount.get());
	}

	/**
	 * The sibling class warms the class-loading path up at full stack, so the dive only cuts the
	 * lookup itself short.
	 */
	@Test
	public void testLoadClassOverflowLeavesNoCacheEntry() {
		ReflectionUtil.clearCache();
		assertEquals(
				"javax.swing.text.html.parser.Element",
				ReflectionUtil.binaryName("javax.swing.text.html.parser.Element")
		);

		final var name = "javax.swing.text.html.parser.DTD";
		final var outcomes = new int[2];
		ReflectionUtilTest.loadOnTheWayBack(name, outcomes);
		assertEquals(name, ReflectionUtil.binaryName(name));
	}
}