package com.etk2000.checkstyle.inputs.prefervar;

// === case: all_primitive_same_type_literals ===
class InputPreferVarLiteralMismatchAllPrimitiveSameTypeLiteralsSliceViolation {
	void m() {
		final boolean b = true; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final boolean bFalse = false; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final char c = 'a'; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final double d = 5.0; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final float f = 5.0f; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final float fUpper = 5.0F; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final int i = 5; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final long l = 5L; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
	}
}
// === end ===

// === case: exact_switch_same_class_arms_converts ===
// imports: java.util.ArrayList
class InputPreferVarExactSwitchSameClassArmsConvertsSliceViolation {
	void m(int key) {
		final ArrayList<String> items = switch (key) { case 1 -> new ArrayList<>(); default -> new ArrayList<>(16); }; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		System.out.println(items);
	}
}
// === end ===

// === case: exact_ternary_same_class_arms_converts ===
// imports: java.util.ArrayList
class InputPreferVarExactTernarySameClassArmsConvertsSliceViolation {
	void m(boolean flag) {
		final ArrayList<String> items = flag ? new ArrayList<>() : new ArrayList<>(16); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		System.out.println(items);
	}
}
// === end ===

// === case: factory_initializer_reassigned_to_the_constructed_same_file_type ===
class InputPreferVarFactoryInitializerReassignedToTheConstructedSameFileTypeSliceViolation {
	static class Base {
	}

	static class Derived extends Base {
	}

	static Derived makeDerived() {
		return new Derived();
	}

	void m(boolean flag) {
		Base item = makeDerived(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		if (flag)
			item = new Derived();
		System.out.println(item);
	}
}
// === end ===

// === case: final_class_shortcut_raw_generic_same_file_record_warns ===
class InputPreferVarFinalClassShortcutRawGenericSameFileRecordWarnsSliceViolation {
	record Pair<A, B>(A first, B second) {}

	void m() {
		Pair raw = new Pair<>("a", 1); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		raw = new Pair<>(1, "a");
		System.out.println(raw);
	}
}
// === end ===

// === case: final_class_shortcut_same_file_record_warns ===
class InputPreferVarFinalClassShortcutSameFileRecordWarnsSliceViolation {
	record Label(String text) {}

	void m(Holder holder) {
		final Label label = holder.label; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(label.text());
	}
}
// === end ===

// === case: for_each_body_assigns_an_array_on_the_same_line ===
// imports: java.util.List
class InputPreferVarForEachBodyAssignsAnArrayOnTheSameLineSliceViolation {
	static void consume(String[] values) {
		System.out.println(values.length);
	}

	void m(List<String> list, String[] a) {
		for (String s : list) { consume(a = new String[]{"b"}); } // violation [javaRelease>=10]: For-each variable must use 'var' instead of an explicit type.
	}
}
// === end ===

// === case: generic_return_inherited_from_a_same_file_interface_warns ===
interface InputPreferVarGenericReturnInheritedSliceSource {
	default <T> T make() {
		return null;
	}
}

class InputPreferVarGenericReturnInheritedFromASameFileInterfaceSliceViolation implements InputPreferVarGenericReturnInheritedSliceSource {
	void m() {
		final var value = make(); // violation (warning): Consider using an explicit type ('var' with 'make' loses generic type information).
		System.out.println(value);
	}
}
// === end ===

// === case: generic_return_inherited_from_a_same_file_superclass_warns ===
class InputPreferVarGenericReturnInheritedSliceBase {
	static <T> T pick() {
		return null;
	}
}

class InputPreferVarGenericReturnInheritedFromASameFileSuperclassSliceViolation extends InputPreferVarGenericReturnInheritedSliceBase {
	void m() {
		final var value = pick(); // violation (warning): Consider using an explicit type ('var' with 'pick' loses generic type information).
		System.out.println(value);
	}
}
// === end ===

// === case: inner_class_of_a_classpath_generic_class_inherited_by_a_same_file_class_warns ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathGenericOuter
class InputPreferVarInnerClassOfAClasspathGenericClassInheritedByASameFileClassWarnsSliceViolation {
	static class Strings extends ClasspathGenericOuter<String> {
		Inner make() {
			return new Inner();
		}
	}

	void m(Object source, Strings strings) {
		ClasspathGenericOuter.Inner raw = strings.make(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		raw = new ClasspathGenericOuter<Integer>().new Inner();
		final ClasspathGenericOuter.Inner cast = (ClasspathGenericOuter.Inner) source; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(raw);
		System.out.println(cast);
	}
}
// === end ===

// === case: inner_class_of_a_generic_class_created_on_another_instance_of_the_same_type_warns ===
class InputPreferVarInnerClassOfAGenericClassCreatedOnAnotherInstanceOfTheSameTypeWarnsSliceViolation {
	static class Outer<T> {
		final class Inner {
		}

		void m(Outer<T> other) {
			final Inner created = other.new Inner(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
			System.out.println(created);
		}
	}
}
// === end ===

// === case: inner_class_of_a_generic_class_read_through_another_instance_of_the_same_type_converts ===
class InputPreferVarInnerClassOfAGenericClassReadThroughAnotherInstanceOfTheSameTypeConvertsSliceViolation {
	static class Outer<T> {
		final class Inner {
		}

		Inner field = new Inner();

		Inner inner() {
			return new Inner();
		}

		void m(Outer<T> other) {
			final Inner called = other.inner(); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
			final Inner read = other.field; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
			System.out.println(called);
			System.out.println(read);
		}
	}
}
// === end ===

// === case: qualified_new_whose_same_file_class_remaps_its_type_parameters_warns ===
class InputPreferVarQualifiedNewWhoseSameFileClassRemapsItsTypeParametersWarnsSliceViolation {
	static class Pairing<A, B> {
	}

	static class Remap {
		static class Swapped<B, A> extends Pairing<A, B> {
		}
	}

	void m() {
		final Pairing<String, Integer> remapped = new Remap.Swapped<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(remapped);
	}
}
// === end ===

// === case: qualified_new_whose_same_file_class_takes_a_different_arity_warns ===
class InputPreferVarQualifiedNewWhoseSameFileClassTakesADifferentArityWarnsSliceViolation {
	static class Holder {
		static class Slot<A, B> implements InputPreferVarQualifiedNewWhoseSameFileClassTakesADifferentArityWarnsSliceViolation.Slot<String> {
		}
	}

	interface Slot<T> {
	}

	void m() {
		final Slot<String> collided = new Holder.Slot<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		final Slot<String> offFile = new Absent.Slot<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(collided);
		System.out.println(offFile);
	}
}
// === end ===

// === case: reassigned_to_a_same_simple_name_different_package_converts ===
// imports: java.util.ArrayList
class InputPreferVarReassignedToASameSimpleNameDifferentPackageConvertsSliceViolation {
	void m(boolean flag) {
		ArrayList<String> items = new ArrayList<>(); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		if (flag)
			items = new absent.ArrayList<>();
		System.out.println(items);
	}
}
// === end ===

// === case: reassigned_to_a_same_simple_name_different_package_over_a_wider_declaration_warns ===
// imports: java.util.List
class InputPreferVarReassignedToASameSimpleNameDifferentPackageOverAWiderDeclarationWarnsSliceViolation {
	void m(boolean flag) {
		List<String> items = new java.util.ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		if (flag)
			items = new absent.ArrayList<>();
		System.out.println(items);
	}
}
// === end ===

// === case: reassigned_to_the_same_fqcn_different_spelling_converts ===
// imports: java.util.ArrayList
class InputPreferVarReassignedToTheSameFqcnDifferentSpellingConvertsSliceViolation {
	void m(boolean flag) {
		ArrayList<String> items = new ArrayList<>(); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		if (flag)
			items = new java.util.ArrayList<>();
		System.out.println(items);
	}
}
// === end ===

// === case: reassigned_to_the_same_fqcn_different_spelling_over_a_wider_declaration_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarReassignedToTheSameFqcnDifferentSpellingOverAWiderDeclarationWarnsSliceViolation {
	void m(boolean flag) {
		List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		if (flag)
			items = new java.util.ArrayList<>();
		System.out.println(items);
	}
}
// === end ===

// === case: reassigned_to_the_same_type_converts ===
// imports: java.util.ArrayList
class InputPreferVarReassignedToTheSameTypeConvertsSliceViolation {
	void m(boolean flag) {
		ArrayList<String> items = new ArrayList<>(); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		if (flag)
			items = new ArrayList<>();
		System.out.println(items);
	}
}
// === end ===

// === case: reassigned_to_the_same_type_over_a_wider_declaration_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarReassignedToTheSameTypeOverAWiderDeclarationWarnsSliceViolation {
	void m(boolean flag) {
		List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		if (flag)
			items = new ArrayList<>();
		System.out.println(items);
	}
}
// === end ===

// === case: same_file_narrowing_classpath_parameter_not_accepting_warns ===
// imports: java.io.BufferedReader
// imports: java.io.Closeable
class InputPreferVarSameFileNarrowingClasspathParameterNotAcceptingWarnsSliceViolation {
	static class Box<T> implements Closeable {
		@Override
		public void close() {
		}
	}

	static Box<String> create() {
		return new Box<>();
	}

	static String take(BufferedReader value) {
		return "BufferedReader";
	}

	static String take(Closeable value) {
		return "Closeable";
	}

	void m() {
		final Closeable value = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(take(value));
	}
}
// === end ===

// === case: same_file_narrowing_supertype_parameter_accepting_both_warns ===
// imports: java.io.Closeable
class InputPreferVarSameFileNarrowingSupertypeParameterAcceptingBothWarnsSliceViolation {
	static class Box<T> implements Closeable {
		@Override
		public void close() {
		}
	}

	static Box<String> create() {
		return new Box<>();
	}

	static String take(AutoCloseable value) {
		return "AutoCloseable";
	}

	static String take(String value) {
		return "String";
	}

	void m() {
		final Closeable value = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(take(value));
	}
}
// === end ===

// === case: same_file_narrowing_unrelated_same_file_parameter_warns ===
// imports: java.io.Closeable
class InputPreferVarSameFileNarrowingUnrelatedSameFileParameterWarnsSliceViolation {
	interface Shape {
	}

	static class Box<T> implements Closeable {
		@Override
		public void close() {
		}
	}

	static Box<String> create() {
		return new Box<>();
	}

	static String take(Closeable value) {
		return "Closeable";
	}

	static String take(Shape value) {
		return "Shape";
	}

	void m() {
		final Closeable value = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(take(value));
	}
}
// === end ===

// === case: same_file_narrowing_unresolvable_supertype_identity_parameter_warns ===
// imports: java.io.Closeable
class InputPreferVarSameFileNarrowingUnresolvableSupertypeIdentityParameterWarnsSliceViolation {
	static class Weird extends MissingBase implements Closeable {
		@Override
		public void close() {
		}
	}

	static Weird create() {
		return new Weird();
	}

	static String take(Closeable value) {
		return "Closeable";
	}

	static String take(Weird value) {
		return "Weird";
	}

	void m() {
		final Closeable value = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(take(value));
	}
}
// === end ===

// === case: same_file_narrowing_unresolvable_supertype_parameter_warns ===
// imports: java.io.Closeable
class InputPreferVarSameFileNarrowingUnresolvableSupertypeParameterWarnsSliceViolation {
	interface Shape {
	}

	static class Weird extends MissingBase implements Closeable {
		@Override
		public void close() {
		}
	}

	static Weird create() {
		return new Weird();
	}

	static String take(Closeable value) {
		return "Closeable";
	}

	static String take(Shape value) {
		return "Shape";
	}

	void m() {
		final Closeable value = create(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(take(value));
	}
}
// === end ===

// === case: same_file_overloads_disagree_warns ===
class InputPreferVarSameFileOverloadsDisagreeWarnsSliceViolation {
	static class Base {
	}

	static class Derived extends Base {
	}

	static Base make(int value) {
		return new Base();
	}

	static Derived make(String value) {
		return new Derived();
	}

	void m() {
		final Base item = make(1); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(item);
	}
}
// === end ===

// === case: sibling_block_same_name_reassignment ===
// imports: java.util.ArrayList
// imports: java.util.LinkedList
// imports: java.util.List
class InputPreferVarSiblingBlockSameNameReassignmentSliceViolation {
	void m(boolean flag) {
		if (flag) {
			List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
			items = new LinkedList<>();
			System.out.println(items);
		}
		List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(items);
	}
}
// === end ===