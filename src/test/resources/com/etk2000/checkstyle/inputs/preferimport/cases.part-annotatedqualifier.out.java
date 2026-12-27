package com.etk2000.checkstyle.inputs.preferimport;

// === case: annotated_generic_method_return_adds_import ===
// imports: java.util.List
class InputPreferImportAnnotatedGenericMethodReturnAddsImportSliceViolation {
	<T> @Deprecated List<T> make() {
		return null;
	}
}
// === end ===

// === case: annotated_qualifier_cast_warns ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
class InputPreferImportAnnotatedQualifierCastWarnsSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	@Target(ElementType.TYPE_USE)
	@interface Mark {}

	static class Chain {
		class Mid<B> {
			class Leaf {}
		}
	}

	static class Deep {
		class Mid {
			class Leaf {}
		}
	}

	static class Holder {
		class Inner {}

		class Row<B> {}

		interface Task {}
	}

	Object annotated(Object value) {
		return (@Ann Holder.Inner) value;
	}

	Object array(Object value) {
		return (@Ann Holder.Inner[]) value;
	}

	Object generic(Object value) {
		return (@Ann Holder.Row<?>) value;
	}

	Object intersection(Object value) {
		return (@Ann Holder.Inner & Holder.Task) value;
	}

	Object lastSegmentToo(Object value) {
		return (@Ann Holder.@Ann Inner) value;
	}

	Object parameterisedQualifier(Object value) {
		return (@Ann Chain.Mid<?>.Leaf) value;
	}

	Object plain(Object value) {
		return (Holder.Inner) value;
	}

	Object threeSegments(Object value) {
		return (@Ann Deep.Mid.Leaf) value;
	}

	Object twoAnnotations(Object value) {
		return (@Ann @Mark Holder.Inner) value;
	}
}
// === end ===

// === case: annotated_qualifier_clauses_warn ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
class InputPreferImportAnnotatedQualifierClausesWarnSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	static class Holder {
		class Failure extends RuntimeException {}

		class Inner {}
	}

	static class Sub extends Holder {
		class Leaf extends @Ann Holder.Inner {}
	}

	void read() throws @Ann Holder.Failure {}
}
// === end ===

// === case: annotated_qualifier_generic_method_return_warns ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
class InputPreferImportAnnotatedQualifierGenericMethodReturnWarnsSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	static class Holder {
		class Inner {}
	}

	<T> @Ann Holder.Inner annotated(T seed) {
		return null;
	}

	<T> Holder.Inner plain(T seed) {
		return null;
	}
}
// === end ===

// === case: annotated_qualifier_instanceof_warns ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
class InputPreferImportAnnotatedQualifierInstanceofWarnsSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	@Target(ElementType.TYPE_USE)
	@interface Mark {}

	static class Chain {
		class Mid<B> {
			class Leaf {}
		}
	}

	static class Holder {
		class Inner {}

		class Row<B> {}
	}

	boolean annotated(Object value) {
		return value instanceof @Ann Holder.Inner;
	}

	boolean array(Object value) {
		return value instanceof @Ann Holder.Inner[];
	}

	boolean generic(Object value) {
		return value instanceof @Ann Holder.Row<?>;
	}

	boolean lastSegmentToo(Object value) {
		return value instanceof @Ann Holder.@Ann Inner;
	}

	boolean parameterisedQualifier(Object value) {
		return value instanceof @Ann Chain.Mid<?>.Leaf;
	}

	boolean pattern(Object value) {
		return value instanceof @Ann Holder.Inner inner && inner.hashCode() > 0;
	}

	boolean plain(Object value) {
		return value instanceof Holder.Inner;
	}

	boolean twoAnnotations(Object value) {
		return value instanceof @Ann @Mark Holder.Inner;
	}
}
// === end ===

// === case: annotated_qualifier_method_ref_warns ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// imports: java.util.function.Supplier
class InputPreferImportAnnotatedQualifierMethodRefWarnsSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	static class Holder {
		class Row<B> {}
	}

	static class Sub extends Holder {
		Supplier<Object> annotated() {
			return @Ann Holder.Row<String>::new;
		}

		Supplier<Object> plain() {
			return Holder.Row<String>::new;
		}
	}
}
// === end ===

// === case: annotated_qualifier_new_warns ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
class InputPreferImportAnnotatedQualifierNewWarnsSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	@Target(ElementType.TYPE_USE)
	@interface Mark {}

	static class Chain {
		class Mid<B> {
			class Leaf {}
		}
	}

	static class Holder {
		class Inner {}

		class Row<B> {}
	}

	static class Sub extends Holder {
		Object annotated() {
			return new @Ann Holder.Inner();
		}

		Object generic() {
			return new @Ann Holder.Row<String>();
		}

		Object plain() {
			return new Holder.Inner();
		}
	}

	Object array() {
		return new @Ann Holder.Inner[1];
	}

	Object genericArray() {
		return new @Ann Holder.Row<?>[1];
	}

	Object lastSegmentToo() {
		return new @Ann Holder.@Ann Inner[1];
	}

	Object parameterisedQualifier() {
		return new @Ann Chain.Mid<?>.Leaf[1];
	}

	Object plainArray() {
		return new Holder.Inner[1];
	}

	Object twoAnnotations() {
		return new @Ann @Mark Holder.Inner[1];
	}
}
// === end ===

// === case: annotated_qualifier_qualified_annotation_adds_import ===
// imports: com.foo.Ann
class InputPreferImportAnnotatedQualifierQualifiedAnnotationAddsImportSliceViolation {
	static class Holder {
		class Inner {}
	}

	Object cast(Object value) {
		return (@Ann Holder.Inner) value;
	}

	Object make() {
		return new @Ann Holder.Inner[1];
	}
}
// === end ===

// === case: constructor_type_args_new_adds_import ===
// imports: java.util.ArrayList
class InputPreferImportConstructorTypeArgsNewAddsImportSliceViolation {
	Object made = new <String>ArrayList<Integer>();
}
// === end ===

// === case: constructor_type_args_new_both_qualified_adds_imports ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferImportConstructorTypeArgsNewBothQualifiedAddsImportsSliceViolation {
	Object made = new <List<String>>ArrayList<Integer>();
}
// === end ===

// === case: repeated_annotation_elsewhere_strips ===
// imports: java.io.IOException
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// imports: java.util.List
// imports: java.util.Map
class InputPreferImportRepeatedAnnotationElsewhereStripsSliceViolation {
	@Target({ElementType.FIELD, ElementType.METHOD, ElementType.TYPE_USE})
	@interface Both {}

	@Both
	Map<String, @Both List<String>> typeArgument;

	@Both
	Object cast(Object value) {
		return (@Both List<?>) value;
	}

	void dimension(@Both List<String> @Both [] names) {}

	@Both
	void thrown() throws @Both IOException {}
}
// === end ===

// === case: repeated_annotation_in_front_skip ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// skip-reason: cannot shorten the name: an annotation on its last segment is also written in front of it, and the two would end up on the same type
class InputPreferImportRepeatedAnnotationInFrontSkipSliceViolation {
	@Target({ElementType.FIELD, ElementType.METHOD, ElementType.PARAMETER, ElementType.TYPE_USE})
	@interface Both {}

	@Target(ElementType.TYPE_USE)
	@interface Other {}

	record Component(@Both java.util.@Both List<String> names) {}

	@Both
	java.util.@Both List<String> field;
	@Both
	java.util.@com.bar.Both Map<String, String> sameSimpleName;
	@InputPreferImportRepeatedAnnotationInFrontSkipSliceViolation.Both
	java.util.@Other @Both Set<String> spelledOut;

	<T> @Both java.util.@Both List<T> afterTypeParameters() {
		return null;
	}

	@Both
	<T> java.util.@Both List<T> beforeTypeParameters() {
		return null;
	}

	void caught(Runnable task) {
		try {
			task.run();
		}
		catch (@Both java.io.@Both UncheckedIOException | IllegalStateException e) {
			throw new IllegalArgumentException(e);
		}
	}

	void parameter(@Both java.util.@Both List<String> names) {}

	@Both
	com.foo.@Both Outer<String>.Inner prefix() {
		return null;
	}

	@Both
	com.foo.@Both Outer<String>.Mid.Inner prefixTwoLevels() {
		return null;
	}
}
// === end ===