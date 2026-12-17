package com.etk2000.checkstyle.inputs.preferimport;

// === case: enum_desc_bare_use_in_enum_adds_import ===
class InputPreferImportEnumDescBareUseInEnumAddsImportSliceViolation {
	enum Color {
		RED;

		EnumDesc<Color> bare;
	}

	com.example.EnumDesc site; // violation: Use an import instead of fully qualified name 'com.example.EnumDesc'.
}
// === end ===

// === case: enum_desc_own_fqn_in_enum_strips ===
enum InputPreferImportEnumDescOwnFqnInEnumStripsSliceViolation {
	RED;

	java.lang.Enum.EnumDesc<InputPreferImportEnumDescOwnFqnInEnumStripsSliceViolation> desc; // violation: Use an import instead of fully qualified name 'java.lang.Enum.EnumDesc'.
}
// === end ===

// === case: enum_desc_plain_class_adds_import ===
class InputPreferImportEnumDescPlainClassAddsImportSliceViolation {
	com.example.EnumDesc desc; // violation: Use an import instead of fully qualified name 'com.example.EnumDesc'.
}
// === end ===

// === case: inherited_member_type_access_strips ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathMemberTypes
class InputPreferImportInheritedMemberTypeAccessStripsSliceViolation {
	static class Sub extends ClasspathMemberTypes {
		java.lang.Byte packagePrivate; // violation: Use an import instead of fully qualified name 'java.lang.Byte'.
		java.lang.Character privateMember; // violation: Use an import instead of fully qualified name 'java.lang.Character'.

		byte max() {
			return java.lang.Byte.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Byte'.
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
	abstract static class AmbiguousHeader extends ClasspathThreadFuture implements Comparable<java.lang.Thread.State> {} // violation: Use an import instead of fully qualified name 'java.lang.Thread.State'.

	abstract static class Header implements Future<java.lang.Thread.State> {} // violation: Use an import instead of fully qualified name 'java.lang.Thread.State'.

	static class NoMemberType extends ArrayList<String> {
		java.lang.Thread.State state; // violation: Use an import instead of fully qualified name 'java.lang.Thread.State'.
	}

	java.lang.Thread.State plain; // violation: Use an import instead of fully qualified name 'java.lang.Thread.State'.
}
// === end ===

// === case: inherited_member_type_diamond_itself_strips ===
// imports: java.util.concurrent.Future.State
// imports: java.util.concurrent.RunnableScheduledFuture
class InputPreferImportInheritedMemberTypeDiamondItselfStripsSliceViolation {
	abstract static class Diamond implements RunnableScheduledFuture<String> {
		java.util.concurrent.Future.State state; // violation: Use an import instead of fully qualified name 'java.util.concurrent.Future.State'.
	}
}
// === end ===

// === case: inherited_member_type_hiding_itself_strips ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathHidingFuture
// imports: com.etk2000.checkstyle.testhelpers.ClasspathHidingFuture.State
class InputPreferImportInheritedMemberTypeHidingItselfStripsSliceViolation {
	abstract static class Hiding extends ClasspathHidingFuture {
		com.etk2000.checkstyle.testhelpers.ClasspathHidingFuture.State state; // violation: Use an import instead of fully qualified name 'com.etk2000.checkstyle.testhelpers.ClasspathHidingFuture.State'.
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
		java.security.KeyStore.Entry entry; // violation: Use an import instead of fully qualified name 'java.security.KeyStore.Entry'.

		Object attributes() {
			return entry.getAttributes();
		}
	}

	static class Props extends Properties {
		java.security.KeyStore.Entry entry; // violation: Use an import instead of fully qualified name 'java.security.KeyStore.Entry'.

		Object attributes() {
			return entry.getAttributes();
		}
	}

	static class Weak extends WeakHashMap<String, String> {
		java.security.KeyStore.Entry entry; // violation: Use an import instead of fully qualified name 'java.security.KeyStore.Entry'.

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
		java.lang.Thread.State state; // violation: Use an import instead of fully qualified name 'java.lang.Thread.State'.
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
			java.lang.Thread.State state; // violation: Use an import instead of fully qualified name 'java.lang.Thread.State'.
		}
	}

	abstract static class Task implements Future<String> {
		static class InnerThread extends Thread {
			java.lang.Thread.State state; // violation: Use an import instead of fully qualified name 'java.lang.Thread.State'.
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
		java.lang.Thread.State state; // violation: Use an import instead of fully qualified name 'java.lang.Thread.State'.
	}
}
// === end ===

// === case: inherited_member_type_same_file_diamond_itself_strips ===
// imports: java.util.concurrent.Future
// imports: java.util.concurrent.Future.State
class InputPreferImportInheritedMemberTypeSameFileDiamondItselfStripsSliceViolation {
	abstract static class Diamond implements Left, Right {
		java.util.concurrent.Future.State state; // violation: Use an import instead of fully qualified name 'java.util.concurrent.Future.State'.
	}

	interface Left extends Future<String> {}

	interface Right extends Future<String> {}
}
// === end ===

// === case: inherited_member_type_same_package_strips ===
// package: com.etk2000.checkstyle.testhelpers
class InputPreferImportInheritedMemberTypeSamePackageStripsSliceViolation {
	static class Sub extends ClasspathMemberTypes {
		java.lang.Character privateMember; // violation: Use an import instead of fully qualified name 'java.lang.Character'.
	}
}
// === end ===

// === case: inherited_member_type_unknown_warns ===
// imports: com.unknown.Missing
// imports: java.lang.Thread.State
class InputPreferImportInheritedMemberTypeUnknownWarnsSliceViolation {
	static class Sub extends MissingSupertype {
		java.lang.Thread.State state; // violation (warning): Consider an import instead of fully qualified name 'java.lang.Thread.State'; a class this file cannot read may give the short name another meaning.

		Object classLiteral() {
			return java.lang.Thread.State.class; // violation (warning): Consider an import instead of fully qualified name 'java.lang.Thread.State'; a class this file cannot read may give the short name another meaning.
		}
	}

	static class Unloadable extends Missing {
		java.lang.Thread.State state; // violation (warning): Consider an import instead of fully qualified name 'java.lang.Thread.State'; a class this file cannot read may give the short name another meaning.
	}

	State used() {
		return null;
	}
}
// === end ===