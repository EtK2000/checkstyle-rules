package com.etk2000.checkstyle.inputs.preferimport;

// === case: annotated_generic_method_return_adds_import ===
class InputPreferImportAnnotatedGenericMethodReturnAddsImportSliceViolation {
	<T> @Deprecated java.util.List<T> make() { // violation: Use an import instead of fully qualified name 'java.util.List'.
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
		return (@Ann Holder.Inner) value; // violation (warning): Consider importing the nested type 'Inner' instead of qualifying it through 'Holder'.
	}

	Object array(Object value) {
		return (@Ann Holder.Inner[]) value; // violation (warning): Consider importing the nested type 'Inner' instead of qualifying it through 'Holder'.
	}

	Object generic(Object value) {
		return (@Ann Holder.Row<?>) value; // violation (warning): Consider importing the nested type 'Row' instead of qualifying it through 'Holder'.
	}

	Object intersection(Object value) {
		return (@Ann Holder.Inner & Holder.Task) value; // violation (warning): Consider importing the nested type 'Inner' instead of qualifying it through 'Holder'. // violation (warning): Consider importing the nested type 'Task' instead of qualifying it through 'Holder'.
	}

	Object lastSegmentToo(Object value) {
		return (@Ann Holder.@Ann Inner) value; // violation (warning): Consider importing the nested type 'Inner' instead of qualifying it through 'Holder'.
	}

	Object parameterisedQualifier(Object value) {
		return (@Ann Chain.Mid<?>.Leaf) value; // violation (warning): Consider importing the nested type 'Mid' instead of qualifying it through 'Chain'.
	}

	Object plain(Object value) {
		return (Holder.Inner) value; // violation (warning): Consider importing the nested type 'Inner' instead of qualifying it through 'Holder'.
	}

	Object threeSegments(Object value) {
		return (@Ann Deep.Mid.Leaf) value; // violation (warning): Consider importing the nested type 'Leaf' instead of qualifying it through 'Deep.Mid'.
	}

	Object twoAnnotations(Object value) {
		return (@Ann @Mark Holder.Inner) value; // violation (warning): Consider importing the nested type 'Inner' instead of qualifying it through 'Holder'.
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
		class Leaf extends @Ann Holder.Inner {} // violation (warning): Consider importing the nested type 'Inner' instead of qualifying it through 'Holder'.
	}

	void read() throws @Ann Holder.Failure {} // violation (warning): Consider importing the nested type 'Failure' instead of qualifying it through 'Holder'.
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

	<T> @Ann Holder.Inner annotated(T seed) { // violation (warning): Consider importing the nested type 'Inner' instead of qualifying it through 'Holder'.
		return null;
	}

	<T> Holder.Inner plain(T seed) { // violation (warning): Consider importing the nested type 'Inner' instead of qualifying it through 'Holder'.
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
		return value instanceof @Ann Holder.Inner; // violation (warning): Consider importing the nested type 'Inner' instead of qualifying it through 'Holder'.
	}

	boolean array(Object value) {
		return value instanceof @Ann Holder.Inner[]; // violation (warning): Consider importing the nested type 'Inner' instead of qualifying it through 'Holder'.
	}

	boolean generic(Object value) {
		return value instanceof @Ann Holder.Row<?>; // violation (warning): Consider importing the nested type 'Row' instead of qualifying it through 'Holder'.
	}

	boolean lastSegmentToo(Object value) {
		return value instanceof @Ann Holder.@Ann Inner; // violation (warning): Consider importing the nested type 'Inner' instead of qualifying it through 'Holder'.
	}

	boolean parameterisedQualifier(Object value) {
		return value instanceof @Ann Chain.Mid<?>.Leaf; // violation (warning): Consider importing the nested type 'Mid' instead of qualifying it through 'Chain'.
	}

	boolean pattern(Object value) {
		return value instanceof @Ann Holder.Inner inner && inner.hashCode() > 0; // violation (warning): Consider importing the nested type 'Inner' instead of qualifying it through 'Holder'.
	}

	boolean plain(Object value) {
		return value instanceof Holder.Inner; // violation (warning): Consider importing the nested type 'Inner' instead of qualifying it through 'Holder'.
	}

	boolean twoAnnotations(Object value) {
		return value instanceof @Ann @Mark Holder.Inner; // violation (warning): Consider importing the nested type 'Inner' instead of qualifying it through 'Holder'.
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
			return @Ann Holder.Row<String>::new; // violation (warning): Consider importing the nested type 'Row' instead of qualifying it through 'Holder'.
		}

		Supplier<Object> plain() {
			return Holder.Row<String>::new; // violation (warning): Consider importing the nested type 'Row' instead of qualifying it through 'Holder'.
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
			return new @Ann Holder.Inner(); // violation (warning): Consider importing the nested type 'Inner' instead of qualifying it through 'Holder'.
		}

		Object generic() {
			return new @Ann Holder.Row<String>(); // violation (warning): Consider importing the nested type 'Row' instead of qualifying it through 'Holder'.
		}

		Object plain() {
			return new Holder.Inner(); // violation (warning): Consider importing the nested type 'Inner' instead of qualifying it through 'Holder'.
		}
	}

	Object array() {
		return new @Ann Holder.Inner[1]; // violation (warning): Consider importing the nested type 'Inner' instead of qualifying it through 'Holder'.
	}

	Object genericArray() {
		return new @Ann Holder.Row<?>[1]; // violation (warning): Consider importing the nested type 'Row' instead of qualifying it through 'Holder'.
	}

	Object lastSegmentToo() {
		return new @Ann Holder.@Ann Inner[1]; // violation (warning): Consider importing the nested type 'Inner' instead of qualifying it through 'Holder'.
	}

	Object parameterisedQualifier() {
		return new @Ann Chain.Mid<?>.Leaf[1]; // violation (warning): Consider importing the nested type 'Mid' instead of qualifying it through 'Chain'.
	}

	Object plainArray() {
		return new Holder.Inner[1]; // violation (warning): Consider importing the nested type 'Inner' instead of qualifying it through 'Holder'.
	}

	Object twoAnnotations() {
		return new @Ann @Mark Holder.Inner[1]; // violation (warning): Consider importing the nested type 'Inner' instead of qualifying it through 'Holder'.
	}
}
// === end ===

// === case: annotated_qualifier_qualified_annotation_adds_import ===
class InputPreferImportAnnotatedQualifierQualifiedAnnotationAddsImportSliceViolation {
	static class Holder {
		class Inner {}
	}

	Object cast(Object value) {
		return (@com.foo.Ann Holder.Inner) value; // violation: Use an import instead of fully qualified name 'com.foo.Ann'. // violation (warning): Consider importing the nested type 'Inner' instead of qualifying it through 'Holder'.
	}

	Object make() {
		return new @com.foo.Ann Holder.Inner[1]; // violation (warning): Consider importing the nested type 'Inner' instead of qualifying it through 'Holder'. // violation: Use an import instead of fully qualified name 'com.foo.Ann'.
	}
}
// === end ===

// === case: constructor_type_args_new_adds_import ===
class InputPreferImportConstructorTypeArgsNewAddsImportSliceViolation {
	Object made = new <String>java.util.ArrayList<Integer>(); // violation: Use an import instead of fully qualified name 'java.util.ArrayList'.
}
// === end ===

// === case: constructor_type_args_new_both_qualified_adds_imports ===
class InputPreferImportConstructorTypeArgsNewBothQualifiedAddsImportsSliceViolation {
	Object made = new <java.util.List<String>>java.util.ArrayList<Integer>(); // violation: Use an import instead of fully qualified name 'java.util.ArrayList'. // violation: Use an import instead of fully qualified name 'java.util.List'.
}
// === end ===

// === case: repeated_annotation_elsewhere_strips ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
class InputPreferImportRepeatedAnnotationElsewhereStripsSliceViolation {
	@Target({ElementType.FIELD, ElementType.METHOD, ElementType.TYPE_USE})
	@interface Both {}

	@Both
	java.util.Map<String, java.util.@Both List<String>> typeArgument; // violation: Use an import instead of fully qualified name 'java.util.Map'. // violation: Use an import instead of fully qualified name 'java.util.List'.

	@Both
	Object cast(Object value) {
		return (java.util.@Both List<?>) value; // violation: Use an import instead of fully qualified name 'java.util.List'.
	}

	void dimension(java.util.@Both List<String> @Both [] names) {} // violation: Use an import instead of fully qualified name 'java.util.List'.

	@Both
	void thrown() throws java.io.@Both IOException {} // violation: Use an import instead of fully qualified name 'java.io.IOException'.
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

	record Component(@Both java.util.@Both List<String> names) {} // violation: Use an import instead of fully qualified name 'java.util.List'.

	@Both
	java.util.@Both List<String> field; // violation: Use an import instead of fully qualified name 'java.util.List'.
	@Both
	java.util.@com.bar.Both Map<String, String> sameSimpleName; // violation: Use an import instead of fully qualified name 'java.util.Map'.
	@InputPreferImportRepeatedAnnotationInFrontSkipSliceViolation.Both
	java.util.@Other @Both Set<String> spelledOut; // violation: Use an import instead of fully qualified name 'java.util.Set'.

	<T> @Both java.util.@Both List<T> afterTypeParameters() { // violation: Use an import instead of fully qualified name 'java.util.List'.
		return null;
	}

	@Both
	<T> java.util.@Both List<T> beforeTypeParameters() { // violation: Use an import instead of fully qualified name 'java.util.List'.
		return null;
	}

	void caught(Runnable task) {
		try {
			task.run();
		}
		catch (@Both java.io.@Both UncheckedIOException | IllegalStateException e) { // violation: Use an import instead of fully qualified name 'java.io.UncheckedIOException'.
			throw new IllegalArgumentException(e);
		}
	}

	void parameter(@Both java.util.@Both List<String> names) {} // violation: Use an import instead of fully qualified name 'java.util.List'.

	@Both
	com.foo.@Both Outer<String>.Inner prefix() { // violation: Use an import instead of fully qualified name 'com.foo.Outer'.
		return null;
	}

	@Both
	com.foo.@Both Outer<String>.Mid.Inner prefixTwoLevels() { // violation: Use an import instead of fully qualified name 'com.foo.Outer'.
		return null;
	}
}
// === end ===