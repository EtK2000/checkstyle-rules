package com.etk2000.checkstyle.inputs.preferimport;

// === case: enum_desc_bare_use_in_enum_adds_import ===
// imports: com.example.EnumDesc
class InputPreferImportEnumDescBareUseInEnumAddsImportSliceViolation {
	enum Color {
		RED;

		EnumDesc<Color> bare;
	}

	EnumDesc site;
}
// === end ===

// === case: enum_desc_own_fqn_in_enum_strips ===
enum InputPreferImportEnumDescOwnFqnInEnumStripsSliceViolation {
	RED;

	EnumDesc<InputPreferImportEnumDescOwnFqnInEnumStripsSliceViolation> desc;
}
// === end ===

// === case: enum_desc_plain_class_adds_import ===
// imports: com.example.EnumDesc
class InputPreferImportEnumDescPlainClassAddsImportSliceViolation {
	EnumDesc desc;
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

// === case: inherited_member_type_itself_beside_other_import_strips ===
// imports: com.foo.State
class InputPreferImportInheritedMemberTypeItselfBesideOtherImportStripsSliceViolation {
	static class Worker extends Thread {
		State state;
	}

	State other() {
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

// === case: inherited_member_type_same_package_strips ===
// package: com.etk2000.checkstyle.testhelpers
class InputPreferImportInheritedMemberTypeSamePackageStripsSliceViolation {
	static class Sub extends ClasspathMemberTypes {
		Character privateMember;
	}
}
// === end ===

// === case: inherited_member_type_unknown_warns ===
// imports: com.unknown.Missing
// imports: java.lang.Thread.State
class InputPreferImportInheritedMemberTypeUnknownWarnsSliceViolation {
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