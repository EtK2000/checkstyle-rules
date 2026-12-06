package com.etk2000.checkstyle.testhelpers;

import javax.annotation.CheckReturnValue;

/**
 * Test helper: a classpath interface declaring a member type named {@code String}, which a class or
 * record implementing it inherits (JLS 8.5), so there the name reads as that type, a record's
 * component types included (JLS 6.3).
 */
public interface ClasspathStringMemberInterface {
	class String {
		@CheckReturnValue
		public int length() {
			return 0;
		}
	}
}