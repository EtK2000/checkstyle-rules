package com.etk2000.checkstyle.inputs.preferimport;

import com.foo.AbstractList;
import com.foo.Arrays;
import com.foo.AtomicReference;
import com.foo.BigInteger;
import com.foo.BitSet;
import com.foo.Calendar;
import com.foo.Currency;
import com.foo.Date;
import com.foo.Documented;
import com.foo.IOException;
import com.foo.Locale;
import com.foo.Objects;
import com.foo.Process;
import com.foo.Properties;
import com.foo.Random;
import com.foo.Serializable;
import com.foo.StringJoiner;
import com.foo.Timer;
import com.foo.UUID;

import java.lang.annotation.ElementType;
import java.lang.annotation.Target;
import java.security.KeyStore.Entry;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

import some.other.PreferImportFixer;

class InputPreferImportBoundImportCollisionDifferentFqnClean {
	com.foo.List<String> field;
	List<String> imported;
}

class InputPreferImportBoundImportRealImportCollisionUnmaskedClean {
	com.etk2000.checkstyle.gradle.fix.PreferImportFixer fixer;
	PreferImportFixer imported;
}

class InputPreferImportBoundImportNestedImportClean {
	Entry imported;
	java.util.Map.Entry<String, String> pair;
}

@Documented
class InputPreferImportBoundImportAnnotationNameClean {
	@java.lang.annotation.Documented
	@interface Meta {}
}

abstract class InputPreferImportBoundImportExtendsClean extends java.util.AbstractList<String> {
	AbstractList imported;
}

class InputPreferImportBoundImportImplementsClean implements java.io.Serializable {
	Serializable imported;
}

class InputPreferImportBoundImportThrowsClean {
	IOException imported;

	void read() throws java.io.IOException {}
}

class InputPreferImportBoundImportNewClean {
	Object made = new java.util.StringJoiner(",");
	StringJoiner imported;
}

class InputPreferImportBoundImportTypeArgumentClean {
	List<java.util.UUID> ids;
	UUID imported;
}

class InputPreferImportBoundImportWildcardBoundClean {
	Date imported;
	List<? extends java.util.Date> dates;
}

class InputPreferImportBoundImportCastClean {
	Random imported;

	Object cast(Object obj) {
		return (java.util.Random) obj;
	}
}

class InputPreferImportBoundImportPatternClean {
	Locale imported;

	boolean isLocale(Object obj) {
		return obj instanceof java.util.Locale locale && locale.hashCode() > 0;
	}

	int switched(Object obj) {
		return switch (obj) {
			case java.util.Locale locale -> locale.hashCode();
			default -> 0;
		};
	}
}

class InputPreferImportBoundImportTypeAnnotatedSegmentClean {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	java.util.@Ann Currency annotated;
	Currency imported;
}

class InputPreferImportBoundImportCallTypeWitnessClean {
	BitSet imported;

	Object witness() {
		return Collections.<java.util.BitSet>emptyList();
	}
}

class InputPreferImportBoundImportBeatsJavaLangClean {
	Process imported;
	java.lang.Process jdk;
}

class InputPreferImportBoundImportCallReceiverClean {
	Objects imported;

	int receiver(Object obj) {
		return java.util.Objects.hashCode(obj);
	}
}

class InputPreferImportBoundImportMethodReferenceClean {
	Arrays imported;
	Consumer<int[]> sorter = java.util.Arrays::sort;
}

class InputPreferImportBoundImportFieldAccessClean {
	BigInteger imported;
	Object one = java.math.BigInteger.ONE;
}

class InputPreferImportBoundImportClassLiteralClean {
	Object type = java.util.Timer.class;
	Timer imported;
}

class InputPreferImportBoundImportConstructorReferenceClean {
	Properties imported;
	Supplier<Object> factory = java.util.Properties::new;
}

class InputPreferImportBoundImportParameterisedConstructorReferenceClean {
	AtomicReference imported;
	Supplier<Object> factory = java.util.concurrent.atomic.AtomicReference<String>::new;
}

class InputPreferImportBoundImportAnnotationArgumentClean {
	@interface Limit {
		int value();
	}

	Calendar imported;

	@Limit(java.util.Calendar.YEAR)
	void annotated() {}
}