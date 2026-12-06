package com.etk2000.checkstyle.testhelpers;

import com.etk2000.checkstyle.testhelpers.ClasspathJdkNamedMembers.StringHolder;

/**
 * Test helper inheriting two different member types named {@code String}, one from its superclass
 * and one from its interface. The class compiles while nothing in it writes the name, but in it and
 * in a subclass a written {@code String} is ambiguous (JLS 8.5), so neither the member types nor
 * {@code java.lang.String} can be named there.
 */
public class ClasspathAmbiguousString extends StringHolder implements ClasspathStringMemberInterface {}