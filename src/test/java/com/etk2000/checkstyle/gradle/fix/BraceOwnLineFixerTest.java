package com.etk2000.checkstyle.gradle.fix;

import static org.junit.jupiter.api.Assertions.assertNull;

import com.etk2000.checkstyle.BaseCheckTest;
import com.etk2000.checkstyle.BraceOwnLineCheck;

import org.junit.jupiter.api.Test;

public class BraceOwnLineFixerTest {
	@Test
	public void testCheckReleasesFixerCachesAfterAFile() throws Exception {
		FixerAst.clearCache();
		BaseCheckTest.runCheck(BraceOwnLineCheck.class, "braceownline/cases.part-misc1.clean.java");
		final var cachedMask = FixerAst.class.getDeclaredField("CACHED_MASK");
		cachedMask.setAccessible(true);
		assertNull(((ThreadLocal<?>) cachedMask.get(null)).get());
	}
}