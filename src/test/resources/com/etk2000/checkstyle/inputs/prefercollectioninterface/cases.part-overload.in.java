package com.etk2000.checkstyle.inputs.prefercollectioninterface;

// === case: overload_collapse_across_a_generic_supertype_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputCollectionInterfaceGenericSupertypeBase<T> {
	void dump(List<String> values) {
		System.out.println(values);
	}
}

class InputCollectionInterfaceGenericSupertypeSliceViolation extends InputCollectionInterfaceGenericSupertypeBase<String> {
	ArrayList<String> dump(ArrayList<String> values) { // violation (warning): Consider using 'List' instead of 'ArrayList'.
		return values;
	}
}
// === end ===

// === case: overload_collapse_across_a_local_subclass ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputCollectionInterfaceLocalSubclassSliceViolation {
	void m() {
		class LocalDumpBase {
			void dump(List<String> values) {
				System.out.println(values);
			}
		}

		class LocalDumpSub extends LocalDumpBase {
			ArrayList<String> dump(ArrayList<String> values) { // violation: Use 'List' instead of 'ArrayList'.
				return values;
			}
		}

		System.out.println(new LocalDumpSub());
	}
}
// === end ===

// === case: overload_collapse_across_a_local_subclass_with_a_duplicate_name ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputCollectionInterfaceDuplicateLocalNameSliceViolation {
	void one() {
		class DuplicateDumpBase {
			void dump(List<String> values) {
				System.out.println(values);
			}
		}

		class DuplicateDumpSub extends DuplicateDumpBase {
			ArrayList<String> dump(ArrayList<String> values) { // violation: Use 'List' instead of 'ArrayList'.
				return values;
			}
		}

		System.out.println(new DuplicateDumpSub());
	}

	void two() {
		class DuplicateDumpBase {
			void other() {}
		}

		System.out.println(new DuplicateDumpBase());
	}
}
// === end ===

// === case: overload_collapse_across_a_local_subclass_with_an_anonymous_sibling ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputCollectionInterfaceAnonymousSiblingSliceViolation {
	void m() {
		class AnonymousSiblingBase {
			void dump(List<String> values) {
				System.out.println(values);
			}
		}

		final Object held = new AnonymousSiblingBase() {};

		class AnonymousSiblingSub extends AnonymousSiblingBase {
			ArrayList<String> dump(ArrayList<String> values) { // violation: Use 'List' instead of 'ArrayList'.
				return values;
			}
		}

		System.out.println(held);
		System.out.println(new AnonymousSiblingSub());
	}
}
// === end ===

// === case: overload_collapse_across_a_nested_supertype_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputCollectionInterfaceNestedSupertypeSliceViolation {
	static class NestedDumpBase {
		void dump(List<String> values) {
			System.out.println(values);
		}
	}

	static class NestedDumpSub extends NestedDumpBase {
		ArrayList<String> dump(ArrayList<String> values) { // violation (warning): Consider using 'List' instead of 'ArrayList'.
			return values;
		}
	}
}
// === end ===

// === case: overload_collapse_across_a_record_implemented_interface_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
interface InputCollectionInterfaceRecordIface {
	default void dump(List<String> values) {
		System.out.println(values);
	}
}

record InputCollectionInterfaceRecordSliceViolation(int count) implements InputCollectionInterfaceRecordIface {
	ArrayList<String> dump(ArrayList<String> values) { // violation (warning): Consider using 'List' instead of 'ArrayList'.
		return values;
	}
}
// === end ===

// === case: overload_collapse_across_a_second_implemented_interface_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
interface InputCollectionInterfaceSecondIfaceFirst {}

interface InputCollectionInterfaceSecondIfaceSecond {
	default void dump(List<String> values) {
		System.out.println(values);
	}
}

class InputCollectionInterfaceSecondIfaceSliceViolation implements InputCollectionInterfaceSecondIfaceFirst, InputCollectionInterfaceSecondIfaceSecond {
	ArrayList<String> dump(ArrayList<String> values) { // violation (warning): Consider using 'List' instead of 'ArrayList'.
		return values;
	}
}
// === end ===

// === case: overload_collapse_across_a_subtype_overload_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputCollectionInterfaceSubtypeCollapseBase {
	static void dump(List<String> values) {
		System.out.println(values);
	}
}

class InputCollectionInterfaceSubtypeCollapseSliceViolation extends InputCollectionInterfaceSubtypeCollapseBase {
	static ArrayList<String> dump(ArrayList<String> values) { // violation (warning): Consider using 'List' instead of 'ArrayList'.
		return values;
	}
}
// === end ===

// === case: overload_collapse_across_a_subtypes_other_supertype_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputCollectionInterfaceOtherSupertypeSliceViolation {
	ArrayList<String> dump(ArrayList<String> values) { // violation (warning): Consider using 'List' instead of 'ArrayList'.
		return values;
	}
}

interface InputCollectionInterfaceOtherSupertypeIface {
	default void dump(List<String> values) {
		System.out.println(values);
	}
}

class InputCollectionInterfaceOtherSupertypeSub extends InputCollectionInterfaceOtherSupertypeSliceViolation
		implements InputCollectionInterfaceOtherSupertypeIface {}
// === end ===

// === case: overload_collapse_across_a_transitive_supertype_from_the_leaf_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputCollectionInterfaceLeafRoot {
	void dump(List<String> values) {
		System.out.println(values);
	}
}

class InputCollectionInterfaceLeafMiddle extends InputCollectionInterfaceLeafRoot {}

class InputCollectionInterfaceLeafSliceViolation extends InputCollectionInterfaceLeafMiddle {
	ArrayList<String> dump(ArrayList<String> values) { // violation (warning): Consider using 'List' instead of 'ArrayList'.
		return values;
	}
}
// === end ===

// === case: overload_collapse_across_a_transitive_supertype_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputCollectionInterfaceTransitiveCollapseRoot {
	static ArrayList<String> dump(ArrayList<String> values) { // violation (warning): Consider using 'List' instead of 'ArrayList'.
		return values;
	}
}

class InputCollectionInterfaceTransitiveCollapseMiddle extends InputCollectionInterfaceTransitiveCollapseRoot {}

class InputCollectionInterfaceTransitiveCollapseSliceViolation extends InputCollectionInterfaceTransitiveCollapseMiddle {
	static void dump(List<String> values) {
		System.out.println(values);
	}
}
// === end ===

// === case: overload_collapse_across_an_anonymous_subclass_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputCollectionInterfaceAnonymousBase {
	ArrayList<String> dump(ArrayList<String> values) { // violation (warning): Consider using 'List' instead of 'ArrayList'.
		return values;
	}
}

class InputCollectionInterfaceAnonymousSliceViolation {
	final InputCollectionInterfaceAnonymousBase held = new InputCollectionInterfaceAnonymousBase() {
		void dump(List<String> values) {
			System.out.println(values);
		}
	};
}
// === end ===

// === case: overload_collapse_across_an_enum_constant_body ===
// imports: java.util.ArrayList
// imports: java.util.List
enum InputCollectionInterfaceEnumConstantSliceViolation {
	ONE {
		ArrayList<String> dump(ArrayList<String> values) { // violation: Use 'List' instead of 'ArrayList'.
			return values;
		}
	};

	void dump(List<String> values) {
		System.out.println(values);
	}
}
// === end ===

// === case: overload_collapse_across_an_implemented_interface_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
interface InputCollectionInterfaceImplementedCollapseIface {
	default void dump(List<String> values) {
		System.out.println(values);
	}
}

class InputCollectionInterfaceImplementedCollapseSliceViolation implements InputCollectionInterfaceImplementedCollapseIface {
	ArrayList<String> dump(ArrayList<String> values) { // violation (warning): Consider using 'List' instead of 'ArrayList'.
		return values;
	}
}
// === end ===

// === case: overload_collapse_across_an_inherited_overload_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputCollectionInterfaceInheritedCollapseBase {
	static ArrayList<String> dump(ArrayList<String> values) { // violation (warning): Consider using 'List' instead of 'ArrayList'.
		return values;
	}
}

class InputCollectionInterfaceInheritedCollapseSliceViolation extends InputCollectionInterfaceInheritedCollapseBase {
	static void dump(List<String> values) {
		System.out.println(values);
	}
}
// === end ===

// === case: overload_collapse_ignores_a_foreign_anonymous_base ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputCollectionInterfaceForeignAnonymousSliceViolation {
	final Thread held = new Thread() {
		ArrayList<String> dump(ArrayList<String> values) { // violation: Use 'List' instead of 'ArrayList'. // violation: Use 'List' instead of 'ArrayList'.
			return new ArrayList<>(values);
		}
	};
}
// === end ===

// === case: overload_collapse_ignores_a_private_supertype_method_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputCollectionInterfacePrivateSuperCollapseBase {
	private static void dump(List<String> values) {
		System.out.println(values);
	}
}

class InputCollectionInterfacePrivateSuperCollapseSliceViolation extends InputCollectionInterfacePrivateSuperCollapseBase {
	static void dump(ArrayList<String> values) { // violation (warning): Consider using 'List' instead of 'ArrayList'.
		System.out.println(values);
	}
}
// === end ===

// === case: overload_collapse_ignores_a_sibling_subclass_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputCollectionInterfaceSiblingCollapseBase {}

class InputCollectionInterfaceSiblingCollapseOther extends InputCollectionInterfaceSiblingCollapseBase {
	static void dump(List<String> values) {
		System.out.println(values);
	}
}

class InputCollectionInterfaceSiblingCollapseSliceViolation extends InputCollectionInterfaceSiblingCollapseBase {
	static void dump(ArrayList<String> values) { // violation (warning): Consider using 'List' instead of 'ArrayList'.
		System.out.println(values);
	}
}
// === end ===

// === case: overload_collapse_ignores_a_static_interface_method_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
interface InputCollectionInterfaceStaticIfaceMethod {
	static void dump(List<String> values) {
		System.out.println(values);
	}
}

class InputCollectionInterfaceStaticIfaceSliceViolation implements InputCollectionInterfaceStaticIfaceMethod {
	void dump(ArrayList<String> values) { // violation (warning): Consider using 'List' instead of 'ArrayList'.
		System.out.println(values);
	}
}
// === end ===

// === case: overload_collapse_prefers_a_shadowing_local_supertype ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputCollectionInterfaceShadowedTopLevelBase {
	void dump(List<String> values) {
		System.out.println(values);
	}
}

class InputCollectionInterfaceShadowingLocalSliceViolation {
	void m() {
		class InputCollectionInterfaceShadowedTopLevelBase {
			void unrelated() {}
		}

		class ShadowingLocalSub extends InputCollectionInterfaceShadowedTopLevelBase {
			ArrayList<String> dump(ArrayList<String> values) { // violation: Use 'List' instead of 'ArrayList'. // violation: Use 'List' instead of 'ArrayList'.
				return values;
			}
		}

		System.out.println(new ShadowingLocalSub());
	}
}
// === end ===

// === case: overload_collapse_still_flags_the_return_type_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputCollectionInterfaceOverloadCollapseReturnTypeSliceViolation {
	static ArrayList<String> dump(ArrayList<String> values) { // violation (warning): Consider using 'List' instead of 'ArrayList'.
		return values;
	}

	static ArrayList<String> dump(List<String> values) { // violation (warning): Consider using 'List' instead of 'ArrayList'.
		return null;
	}
}
// === end ===

// === case: overload_of_a_different_arity_still_flags_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputCollectionInterfaceOverloadOfADifferentArityStillFlagsSliceViolation {
	static void dump(ArrayList<String> values) { // violation (warning): Consider using 'List' instead of 'ArrayList'.
		System.out.println(values);
	}

	static void dump(List<String> values, int limit) {
		System.out.println(values.size() + limit);
	}
}
// === end ===

// === case: overload_of_a_varargs_arity_still_flags_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputCollectionInterfaceVarargsArityBase {
	void dump(List<String> values) {
		System.out.println(values);
	}
}

class InputCollectionInterfaceVarargsAritySliceViolation extends InputCollectionInterfaceVarargsArityBase {
	void dump(ArrayList<String>... values) { // violation (warning): Consider using 'List' instead of 'ArrayList'.
		System.out.println(values.length);
	}
}
// === end ===

// === case: overload_rebind_ignores_a_private_supertype_overload ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputCollectionInterfacePrivateSuperRebindBase {
	private static void dump(List<String> values) {
		System.out.println(values);
	}
}

final class InputCollectionInterfacePrivateSuperRebindSliceViolation extends InputCollectionInterfacePrivateSuperRebindBase {
	static void dump(ArrayList<String> values) { // violation: Use 'List' instead of 'ArrayList'.
		System.out.println(values);
	}
}
// === end ===

// === case: overload_rebind_ignores_a_static_interface_overload ===
// imports: java.util.ArrayList
// imports: java.util.List
interface InputCollectionInterfaceStaticIfaceRebindMethod {
	static void dump(List<String> values) {
		System.out.println(values);
	}
}

final class InputCollectionInterfaceStaticIfaceRebindSliceViolation implements InputCollectionInterfaceStaticIfaceRebindMethod {
	void dump(ArrayList<String> values) { // violation: Use 'List' instead of 'ArrayList'.
		System.out.println(values);
	}
}
// === end ===