package com.etk2000.checkstyle.testhelpers;

/**
 * Test helper leaving exactly one abstract method while being sealed. javac refuses a lambda for a
 * sealed interface however few it leaves, so reporting one would name a fix that does not compile.
 */
public sealed interface ClasspathSealedDiamond extends ClasspathObjectSam, ClasspathStringSam
		permits ClasspathSealedDiamond.Only {
	/** The one permitted implementation, so the sealed declaration is well formed. */
	final class Only implements ClasspathSealedDiamond {
		@Override
		public String m() {
			return "";
		}
	}
}