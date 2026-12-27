package com.etk2000.checkstyle.inputs.preferimport;

import java.lang.annotation.ElementType;
import java.lang.annotation.Target;
import java.util.*;
import java.util.function.Supplier;

class InputPreferImportBareUseAnnotatedConstructorRefClean {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	com.foo.Vector other;

	Supplier<Object> make() {
		return @Ann Vector::new;
	}
}

class InputPreferImportBareUseAnnotatedMethodRefBesideVariableClean {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	com.foo.Set other;

	Object size(Object Set) {
		return Optional.of(System.getenv().keySet()).map(@Ann Set::size);
	}
}

class InputPreferImportBareUseAnnotatedMethodRefClean {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	com.foo.Properties other;

	Object size() {
		return Optional.of(System.getProperties()).map(@Ann Properties::size);
	}
}

class InputPreferImportBareUseArrayMethodRefBesideVariableClean {
	com.foo.UUID other;

	Object order(Object UUID) {
		return Comparator.comparing(UUID[]::hashCode);
	}
}

class InputPreferImportBareUseConstructorRefBesideVariableClean {
	com.foo.TreeSet other;

	Supplier<Object> make(Object TreeSet) {
		return TreeSet::new;
	}
}

class InputPreferImportBareUseDottedConstructorRefClean {
	com.foo.Locale other;

	Supplier<Object> make() {
		return Locale.Builder::new;
	}
}

class InputPreferImportBareUseParameterisedMethodRefBesideVariableClean {
	com.foo.Enumeration other;

	Object hasMore(Object Enumeration) {
		return Optional.of(Collections.<String>emptyEnumeration()).map(Enumeration<String>::hasMoreElements);
	}
}

class InputPreferImportBareUseParameterisedMethodRefSplitBesideVariableClean {
	com.foo.Iterator other;

	Object hasNext(Object Iterator) {
		return Optional.of(System.getenv().keySet().iterator())
				.map(
						Iterator<String>
								::hasNext
				);
	}
}