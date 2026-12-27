package com.etk2000.checkstyle.inputs.preferimport;

import java.lang.annotation.ElementType;
import java.lang.annotation.Target;
import java.util.function.Supplier;

class InputPreferImportAnnotatedBareNameClean {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	Object array() {
		return new @Ann String[1];
	}

	Object cast(Object value) {
		return (@Ann String) value;
	}

	Object intersection(Object value) {
		return (@Ann Comparable<?> & Runnable) value;
	}

	boolean isText(Object value) {
		return value instanceof @Ann String;
	}

	Object make() {
		return new @Ann Object();
	}
}

class InputPreferImportAnnotatedParameterisedOwnerClean {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	static class Box<V> {
		class Item {}
	}

	boolean isItem(Object value) {
		return value instanceof @Ann Box<?>.Item;
	}

	Object items() {
		return new @Ann Box<?>.Item[1];
	}
}

class InputPreferImportAnnotatedQualifierEnclosingClean {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	static class Holder {
		class Inner {}

		Object cast(Object value) {
			return (@Ann Holder.Inner) value;
		}

		<T> @Ann Holder.Inner generic(T seed) {
			return null;
		}

		boolean isInner(Object value) {
			return value instanceof @Ann Holder.Inner;
		}

		Object make() {
			return new @Ann Holder.Inner();
		}
	}
}

class InputPreferImportAnnotatedQualifierMethodRefClean {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	static class Holder {
		class Inner {}
	}

	static class Sub extends Holder {
		Supplier<Object> annotated() {
			return @Ann Holder.Inner::new;
		}

		Supplier<Object> bare() {
			return @Ann Holder::new;
		}

		Supplier<Object> plain() {
			return Holder.Inner::new;
		}
	}
}