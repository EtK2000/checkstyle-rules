package com.etk2000.checkstyle.inputs.explicitinitialization;

// === case: static_code_before_instance_field ===
class InputExplicitInitStaticCodeBeforeInstanceFieldSliceViolation {
	static boolean primed = prime();

	static boolean prime() {
		new InputExplicitInitStaticCodeBeforeInstanceFieldSliceViolation().count = 5;
		return true;
	}

	int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: static_field_superclass_override_writes ===
class InputExplicitInitStaticFieldSuperclassOverrideWritesSliceBase {
	InputExplicitInitStaticFieldSuperclassOverrideWritesSliceBase() {
		init();
	}

	void init() {
		System.out.println("base");
	}
}

class InputExplicitInitStaticFieldSuperclassOverrideWritesSliceViolation extends InputExplicitInitStaticFieldSuperclassOverrideWritesSliceBase {
	static int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	@Override
	void init() {
		++count;
	}
}
// === end ===

// === case: static_init_before_instance_field ===
class InputExplicitInitStaticInitBeforeInstanceFieldSliceViolation {
	static {
		new InputExplicitInitStaticInitBeforeInstanceFieldSliceViolation().count = 5;
	}

	int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: static_nested_class_super_constructor_override_writes ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitStaticNestedClassSuperConstructorOverrideWritesSliceBase {
	InputExplicitInitStaticNestedClassSuperConstructorOverrideWritesSliceBase() {
		init();
	}

	void init() {
		System.out.println("base");
	}
}

class InputExplicitInitStaticNestedClassSuperConstructorOverrideWritesSliceViolation {
	static class Nested extends InputExplicitInitStaticNestedClassSuperConstructorOverrideWritesSliceBase {
		int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

		@Override
		void init() {
			count = 5;
		}
	}
}
// === end ===

// === case: static_singleton_constructor_writes ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitStaticSingletonConstructorWritesSliceViolation {
	static final InputExplicitInitStaticSingletonConstructorWritesSliceViolation INSTANCE = new InputExplicitInitStaticSingletonConstructorWritesSliceViolation();
	static int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	InputExplicitInitStaticSingletonConstructorWritesSliceViolation() {
		++count;
	}
}
// === end ===

// === case: static_singleton_external_superclass ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitStaticSingletonExternalSuperclassSliceViolation extends Thread {
	static final InputExplicitInitStaticSingletonExternalSuperclassSliceViolation INSTANCE = new InputExplicitInitStaticSingletonExternalSuperclassSliceViolation();
	private static int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: static_singleton_instance_field_initializer_writes ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitStaticSingletonInstanceFieldInitializerWritesSliceViolation {
	static final InputExplicitInitStaticSingletonInstanceFieldInitializerWritesSliceViolation INSTANCE = new InputExplicitInitStaticSingletonInstanceFieldInitializerWritesSliceViolation();
	static int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	final int id = ++count;
}
// === end ===

// === case: static_singleton_instance_initializer_writes ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitStaticSingletonInstanceInitializerWritesSliceViolation {
	static final InputExplicitInitStaticSingletonInstanceInitializerWritesSliceViolation INSTANCE = new InputExplicitInitStaticSingletonInstanceInitializerWritesSliceViolation();
	static int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	{
		++count;
	}
}
// === end ===

// === case: static_singleton_later_static_field_writes ===
class InputExplicitInitStaticSingletonLaterStaticFieldWritesSliceViolation {
	static final InputExplicitInitStaticSingletonLaterStaticFieldWritesSliceViolation INSTANCE = new InputExplicitInitStaticSingletonLaterStaticFieldWritesSliceViolation();
	static int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).
	static int seed = ++count;
}
// === end ===

// === case: static_singleton_no_write ===
class InputExplicitInitStaticSingletonNoWriteSliceViolation {
	static final InputExplicitInitStaticSingletonNoWriteSliceViolation INSTANCE = new InputExplicitInitStaticSingletonNoWriteSliceViolation();
	static int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: static_singleton_subclass_qualified_super_write ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitStaticSingletonSubclassQualifiedSuperWriteSliceViolation {
	static final InputExplicitInitStaticSingletonSubclassQualifiedSuperWriteSliceViolation DEFAULT = new InputExplicitInitStaticSingletonSubclassQualifiedSuperWriteSliceSub();
	static int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).
}

class InputExplicitInitStaticSingletonSubclassQualifiedSuperWriteSliceSub extends InputExplicitInitStaticSingletonSubclassQualifiedSuperWriteSliceViolation {
	class Inner {
		Inner() {
			InputExplicitInitStaticSingletonSubclassQualifiedSuperWriteSliceSub.super.count = 5;
		}
	}

	InputExplicitInitStaticSingletonSubclassQualifiedSuperWriteSliceSub() {
		new Inner();
	}
}
// === end ===

// === case: static_singleton_subclass_super_write ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitStaticSingletonSubclassSuperWriteSliceViolation {
	static final InputExplicitInitStaticSingletonSubclassSuperWriteSliceViolation DEFAULT = new InputExplicitInitStaticSingletonSubclassSuperWriteSliceSub();
	static int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).
}

class InputExplicitInitStaticSingletonSubclassSuperWriteSliceSub extends InputExplicitInitStaticSingletonSubclassSuperWriteSliceViolation {
	InputExplicitInitStaticSingletonSubclassSuperWriteSliceSub() {
		super.count = 5;
	}
}
// === end ===

// === case: static_singleton_uncalled_static_writer ===
class InputExplicitInitStaticSingletonUncalledStaticWriterSliceViolation {
	static final InputExplicitInitStaticSingletonUncalledStaticWriterSliceViolation INSTANCE = new InputExplicitInitStaticSingletonUncalledStaticWriterSliceViolation();
	static int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	static void reset() {
		count = 5;
	}
}
// === end ===