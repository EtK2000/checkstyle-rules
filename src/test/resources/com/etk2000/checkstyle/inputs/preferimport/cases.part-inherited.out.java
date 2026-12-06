package com.etk2000.checkstyle.inputs.preferimport;

// === case: inherited_member_type_access_skip ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathMemberTypes
// skip-reason: cannot shorten the name: a supertype declared outside this file passes down a member type of the same name
class InputPreferImportInheritedMemberTypeAccessSkipSliceViolation {
	static class Sub extends ClasspathMemberTypes {
		java.lang.Short protectedMember;
	}
}
// === end ===

// === case: inherited_member_type_access_strips ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathMemberTypes
class InputPreferImportInheritedMemberTypeAccessStripsSliceViolation {
	static class Sub extends ClasspathMemberTypes {
		Byte packagePrivate;
		Character privateMember;

		byte max() {
			return Byte.MAX_VALUE;
		}
	}
}
// === end ===

// === case: inherited_member_type_ambiguous_skip ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathThreadFuture
// imports: com.etk2000.checkstyle.testhelpers.ClasspathThreadRunnableFuture
// imports: java.lang.Thread.State
// imports: java.util.List
// imports: java.util.function.Function
// skip-reason: cannot shorten the name: a supertype declared outside this file passes down a member type of the same name
class InputPreferImportInheritedMemberTypeAmbiguousSkipSliceViolation {
	abstract static class DifferentDepth extends ClasspathThreadRunnableFuture {
		java.lang.Thread.State state;
	}

	abstract static class SameDepth extends ClasspathThreadFuture {
		abstract static class NestedHeader implements Comparable<java.lang.Thread.State> {}

		java.lang.Thread.State state;

		Object array() {
			return new java.lang.Thread.State[0];
		}

		Object cast(Object value) {
			return (java.lang.Thread.State) value;
		}

		Object classLiteral() {
			return java.lang.Thread.State.class;
		}

		Object constant() {
			return java.lang.Thread.State.NEW;
		}

		Object local() {
			class Local {
				java.lang.Thread.State state;
			}

			return new Local();
		}

		Function<String, Object> methodReference() {
			return java.lang.Thread.State::valueOf;
		}

		List<java.lang.Thread.State> typeArgument() {
			return null;
		}
	}

	State used() {
		return null;
	}
}
// === end ===

// === case: inherited_member_type_boundaries_strip ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathThreadFuture
// imports: java.lang.Thread.State
// imports: java.util.ArrayList
// imports: java.util.concurrent.Future
class InputPreferImportInheritedMemberTypeBoundariesStripSliceViolation {
	abstract static class AmbiguousHeader extends ClasspathThreadFuture implements Comparable<State> {}

	abstract static class Header implements Future<State> {}

	static class NoMemberType extends ArrayList<String> {
		State state;
	}

	State plain;
}
// === end ===

// === case: inherited_member_type_diamond_itself_strips ===
// imports: java.util.concurrent.Future.State
// imports: java.util.concurrent.RunnableScheduledFuture
class InputPreferImportInheritedMemberTypeDiamondItselfStripsSliceViolation {
	abstract static class Diamond implements RunnableScheduledFuture<String> {
		State state;
	}
}
// === end ===

// === case: inherited_member_type_hiding_itself_strips ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathHidingFuture
// imports: com.etk2000.checkstyle.testhelpers.ClasspathHidingFuture.State
class InputPreferImportInheritedMemberTypeHidingItselfStripsSliceViolation {
	abstract static class Hiding extends ClasspathHidingFuture {
		State state;
	}
}
// === end ===

// === case: inherited_member_type_hiding_other_skip ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathHidingFuture
// imports: java.util.concurrent.Future.State
// skip-reason: cannot shorten the name: a supertype declared outside this file passes down a member type of the same name
class InputPreferImportInheritedMemberTypeHidingOtherSkipSliceViolation {
	abstract static class Hiding extends ClasspathHidingFuture {
		java.util.concurrent.Future.State state;
	}

	State used() {
		return null;
	}
}
// === end ===

// === case: inherited_member_type_in_file_shadow_wins ===
// imports: java.lang.Thread.State
// imports: java.util.concurrent.Future
// skip-reason: cannot shorten the name: the short name is shadowed by a type declaration or type parameter in this file
class InputPreferImportInheritedMemberTypeInFileShadowWinsSliceViolation {
	enum State {
		A
	}

	abstract static class Task implements Future<String> {
		java.lang.Thread.State state;
	}
}
// === end ===

// === case: inherited_member_type_inaccessible_hider_other_path_skip ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathLinkedEntryMap
// imports: java.security.KeyStore.Entry
// imports: java.util.HashMap
// skip-reason: cannot shorten the name: a supertype declared outside this file passes down a member type of the same name
class InputPreferImportInheritedMemberTypeInaccessibleHiderOtherPathSkipSliceViolation {
	static class Linked extends ClasspathLinkedEntryMap<String, String> {
		java.security.KeyStore.Entry entry;
	}

	static class Plain extends HashMap<String, String> {
		java.security.KeyStore.Entry entry;
	}

	Entry used() {
		return null;
	}
}
// === end ===

// === case: inherited_member_type_inaccessible_hider_strips ===
// imports: java.security.KeyStore.Entry
// imports: java.util.LinkedHashMap
// imports: java.util.Properties
// imports: java.util.WeakHashMap
class InputPreferImportInheritedMemberTypeInaccessibleHiderStripsSliceViolation {
	static class Linked extends LinkedHashMap<String, String> {
		Entry entry;

		Object attributes() {
			return entry.getAttributes();
		}
	}

	static class Props extends Properties {
		Entry entry;

		Object attributes() {
			return entry.getAttributes();
		}
	}

	static class Weak extends WeakHashMap<String, String> {
		Entry entry;

		Object attributes() {
			return entry.getAttributes();
		}
	}

	Entry used() {
		return null;
	}
}
// === end ===

// === case: inherited_member_type_nearer_itself_strips ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathThreadFuture
// imports: java.lang.Thread.State
// imports: java.util.concurrent.Future
class InputPreferImportInheritedMemberTypeNearerItselfStripsSliceViolation {
	abstract static class OuterAmbiguous extends ClasspathThreadFuture {
		static class Worker extends Thread {
			State state;
		}
	}

	abstract static class Task implements Future<String> {
		static class InnerThread extends Thread {
			State state;
		}
	}

	State used() {
		return null;
	}
}
// === end ===

// === case: inherited_member_type_same_class ===
// imports: java.lang.Thread.State
class InputPreferImportInheritedMemberTypeSameClassSliceViolation {
	static class Worker extends Thread {
		State state;
	}
}
// === end ===

// === case: inherited_member_type_same_file_diamond_itself_strips ===
// imports: java.util.concurrent.Future
// imports: java.util.concurrent.Future.State
class InputPreferImportInheritedMemberTypeSameFileDiamondItselfStripsSliceViolation {
	abstract static class Diamond implements Left, Right {
		State state;
	}

	interface Left extends Future<String> {}

	interface Right extends Future<String> {}
}
// === end ===

// === case: inherited_member_type_same_package_skip ===
// package: com.etk2000.checkstyle.testhelpers
// skip-reason: cannot shorten the name: a supertype declared outside this file passes down a member type of the same name
class InputPreferImportInheritedMemberTypeSamePackageSkipSliceViolation {
	static class Sub extends ClasspathMemberTypes {
		java.lang.Byte typed;

		byte max() {
			return java.lang.Byte.MAX_VALUE;
		}
	}
}
// === end ===

// === case: inherited_member_type_same_package_strips ===
// package: com.etk2000.checkstyle.testhelpers
class InputPreferImportInheritedMemberTypeSamePackageStripsSliceViolation {
	static class Sub extends ClasspathMemberTypes {
		Character privateMember;
	}
}
// === end ===

// === case: inherited_member_type_skip_expression_positions ===
// imports: java.lang.Thread.State
// imports: java.util.concurrent.Future
// imports: java.util.function.Function
// skip-reason: cannot shorten the name: a supertype declared outside this file passes down a member type of the same name
class InputPreferImportInheritedMemberTypeSkipExpressionPositionsSliceViolation {
	abstract static class Task implements Future<String> {
		Object classLiteral() {
			return java.lang.Thread.State.class;
		}

		Object field() {
			return java.lang.Thread.State.NEW;
		}

		Object methodCall() {
			return java.lang.Thread.State.valueOf("NEW");
		}

		Function<String, ?> methodRef() {
			return java.lang.Thread.State::valueOf;
		}
	}

	State used() {
		return null;
	}
}
// === end ===

// === case: inherited_member_type_skip_type_positions ===
// imports: java.lang.Thread.State
// imports: java.util.List
// imports: java.util.concurrent.Future
// imports: java.util.concurrent.FutureTask
// skip-reason: cannot shorten the name: a supertype declared outside this file passes down a member type of the same name
class InputPreferImportInheritedMemberTypeSkipTypePositionsSliceViolation {
	abstract static class Implements implements Future<String> {
		java.lang.Thread.State state;

		Object array() {
			return new java.lang.Thread.State[0];
		}

		Object cast(Object value) {
			return (java.lang.Thread.State) value;
		}

		List<java.lang.Thread.State> typeArgument() {
			return null;
		}
	}

	static class Leaf extends Middle {
		java.lang.Thread.State state;
	}

	static class Middle extends FutureTask<String> {
		Middle() {
			super(() -> "");
		}
	}

	abstract static class Task implements Future<String> {
		abstract static class Header implements Comparable<java.lang.Thread.State> {}

		static class Nested {
			java.lang.Thread.State state;
		}
	}

	abstract static class Worker extends Thread implements Future<String> {
		java.lang.Thread.State state;
	}

	Object anonymous() {
		return new FutureTask<String>(() -> "") {
			java.lang.Thread.State state;
		};
	}

	State used() {
		return null;
	}
}
// === end ===

// === case: inherited_member_type_static_imported_supertype_skip ===
// imports: static java.awt.geom.Point2D.Double
// skip-reason: cannot shorten the name: a supertype declared outside this file passes down a member type of the same name
class InputPreferImportInheritedMemberTypeStaticImportedSupertypeSkipSliceViolation {
	static class Shape extends Double {
		java.lang.Float value;

		float max() {
			return java.lang.Float.MAX_VALUE;
		}
	}
}
// === end ===

// === case: inherited_member_type_unknown_skip ===
// imports: com.unknown.Missing
// imports: java.lang.Thread.State
// skip-reason: cannot shorten the name: a supertype that cannot be read may pass down a member type of the same name
class InputPreferImportInheritedMemberTypeUnknownSkipSliceViolation {
	static class Sub extends MissingSupertype {
		java.lang.Thread.State state;

		Object classLiteral() {
			return java.lang.Thread.State.class;
		}
	}

	static class Unloadable extends Missing {
		java.lang.Thread.State state;
	}

	State used() {
		return null;
	}
}
// === end ===