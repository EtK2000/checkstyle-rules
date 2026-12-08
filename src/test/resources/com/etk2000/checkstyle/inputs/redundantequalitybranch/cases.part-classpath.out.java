package com.etk2000.checkstyle.inputs.redundantequalitybranch;

// === case: classpath_dropped_constant_of_protected_constant ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathFieldStability
class InputRedundantEqualityClasspathDroppedConstantOfProtectedConstantSliceViolation extends ClasspathFieldStability {
	static final int NEAR = GUARDED_CONSTANT - 1;

	int m(int b) {
		return b;
	}
}
// === end ===

// === case: classpath_dropped_constant_of_static_import_constant ===
// imports: static java.lang.Integer.MAX_VALUE
class InputRedundantEqualityClasspathDroppedConstantOfStaticImportConstantSliceViolation {
	static class Holder {
		static final int NEAR_MAX = MAX_VALUE - 1;
	}

	int m(int b) {
		return b;
	}
}
// === end ===

// === case: classpath_dropped_inherited_constant ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathFieldStability
class InputRedundantEqualityClasspathDroppedInheritedConstantSliceViolation extends ClasspathFieldStability {
	int m(int b) {
		return b;
	}
}
// === end ===

// === case: classpath_dropped_inherited_field ===
// imports: java.awt.Point
class InputRedundantEqualityClasspathDroppedInheritedFieldSliceViolation extends Point {
	int m(int b) {
		return b;
	}
}
// === end ===

// === case: classpath_dropped_inherited_protected_constant ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathFieldStability
class InputRedundantEqualityClasspathDroppedInheritedProtectedConstantSliceViolation extends ClasspathFieldStability {
	int m(int b) {
		return b;
	}
}
// === end ===

// === case: classpath_dropped_inherited_protected_field ===
// imports: java.io.ByteArrayOutputStream
class InputRedundantEqualityClasspathDroppedInheritedProtectedFieldSliceViolation extends ByteArrayOutputStream {
	int m(int b) {
		return b;
	}
}
// === end ===

// === case: classpath_dropped_multi_catch_parameter ===
class InputRedundantEqualityClasspathDroppedMultiCatchParameterSliceViolation {
	Object m(Object t) {
		try {
			return t.toString();
		}
		catch (IllegalArgumentException | IllegalStateException e) {
			return t;
		}
	}
}
// === end ===

// === case: classpath_dropped_outer_field_over_other_package_field ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathFieldStability
class InputRedundantEqualityClasspathDroppedOuterFieldOverOtherPackageFieldSliceViolation {
	class Inner extends ClasspathFieldStability {
		int m(int b) {
			return b;
		}
	}

	int packaged;
}
// === end ===

// === case: classpath_dropped_outer_field_over_private ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathFieldStability
class InputRedundantEqualityClasspathDroppedOuterFieldOverPrivateSliceViolation {
	class Inner extends ClasspathFieldStability {
		int m(int b) {
			return b;
		}
	}

	int hidden;
}
// === end ===

// === case: classpath_dropped_qualified_constant ===
class InputRedundantEqualityClasspathDroppedQualifiedConstantSliceViolation {
	int m(int b) {
		return b;
	}
}
// === end ===

// === case: classpath_dropped_same_package_field ===
// package: com.etk2000.checkstyle.testhelpers
class InputRedundantEqualityClasspathDroppedSamePackageFieldSliceViolation extends ClasspathFieldStability {
	int m(int b) {
		return b;
	}
}
// === end ===

// === case: classpath_dropped_static_import_constant ===
// imports: static java.lang.Integer.MAX_VALUE
class InputRedundantEqualityClasspathDroppedStaticImportConstantSliceViolation {
	int m(int b) {
		return b;
	}
}
// === end ===

// === case: classpath_dropped_static_import_on_demand_constant ===
// imports: static java.lang.Short.*
class InputRedundantEqualityClasspathDroppedStaticImportOnDemandConstantSliceViolation {
	short m(short b) {
		return b;
	}
}
// === end ===

// === case: classpath_dropped_super_field ===
// imports: java.awt.Point
class InputRedundantEqualityClasspathDroppedSuperFieldSliceViolation extends Point {
	int x;

	int m() {
		return x;
	}
}
// === end ===

// === case: classpath_dropped_super_field_through_superclass_interface ===
// package: com.etk2000.checkstyle.testhelpers
class InputRedundantEqualityClasspathDroppedSuperFieldThroughSuperclassInterfaceSliceBase implements ClasspathIntConstantInterface {
}

class InputRedundantEqualityClasspathDroppedSuperFieldThroughSuperclassInterfaceSliceViolation
		extends InputRedundantEqualityClasspathDroppedSuperFieldThroughSuperclassInterfaceSliceBase {
	int m(int x) {
		return x;
	}
}
// === end ===

// === case: classpath_dropped_super_protected_field ===
// imports: java.io.ByteArrayOutputStream
class InputRedundantEqualityClasspathDroppedSuperProtectedFieldSliceViolation extends ByteArrayOutputStream {
	int count;

	int m() {
		return count;
	}
}
// === end ===

// === case: classpath_dropped_this_field ===
// imports: java.awt.Point
class InputRedundantEqualityClasspathDroppedThisFieldSliceViolation extends Point {
	int m(int y) {
		return y;
	}
}
// === end ===

// === case: classpath_dropped_this_protected_field ===
// imports: java.io.ByteArrayOutputStream
class InputRedundantEqualityClasspathDroppedThisProtectedFieldSliceViolation extends ByteArrayOutputStream {
	int m(int count) {
		return count;
	}
}
// === end ===

// === case: classpath_qualified_hiding_constant ===
// package: com.etk2000.checkstyle.testhelpers
class InputRedundantEqualityClasspathQualifiedHidingConstantSliceViolation {
	Object m(int i) {
		if (ClasspathHidingConstantChild.X == i)
			return ClasspathHidingConstantChild.X;
		return i;
	}
}
// === end ===

// === case: classpath_qualified_super_field_skips_interface ===
// package: com.etk2000.checkstyle.testhelpers
class InputRedundantEqualityClasspathQualifiedSuperFieldSkipsInterfaceSliceBase extends ClasspathBoxedField {
}

class InputRedundantEqualityClasspathQualifiedSuperFieldSkipsInterfaceSliceViolation
		extends InputRedundantEqualityClasspathQualifiedSuperFieldSkipsInterfaceSliceBase implements ClasspathIntConstantInterface {
	class Inner {
		int m(int x) {
			if (InputRedundantEqualityClasspathQualifiedSuperFieldSkipsInterfaceSliceViolation.super.f == x)
				return InputRedundantEqualityClasspathQualifiedSuperFieldSkipsInterfaceSliceViolation.super.f;
			return x;
		}
	}
}
// === end ===

// === case: classpath_static_import_hiding_constant ===
// package: com.etk2000.checkstyle.testhelpers
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathHidingConstantChild.X
class InputRedundantEqualityClasspathStaticImportHidingConstantSliceViolation {
	Object m(int i) {
		if (X == i)
			return X;
		return i;
	}
}
// === end ===

// === case: classpath_super_field_skips_interface ===
// package: com.etk2000.checkstyle.testhelpers
class InputRedundantEqualityClasspathSuperFieldSkipsInterfaceSliceBase extends ClasspathBoxedField {
}

class InputRedundantEqualityClasspathSuperFieldSkipsInterfaceSliceViolation
		extends InputRedundantEqualityClasspathSuperFieldSkipsInterfaceSliceBase implements ClasspathIntConstantInterface {
	int m(int x) {
		if (super.f == x)
			return super.f;
		return x;
	}
}
// === end ===

// === case: classpath_super_volatile_field_skips_interface ===
// package: com.etk2000.checkstyle.testhelpers
class InputRedundantEqualityClasspathSuperVolatileFieldSkipsInterfaceSliceBase extends ClasspathFieldStability {
}

class InputRedundantEqualityClasspathSuperVolatileFieldSkipsInterfaceSliceViolation
		extends InputRedundantEqualityClasspathSuperVolatileFieldSkipsInterfaceSliceBase implements ClasspathIntConstantInterface {
	int m(int x) {
		if (super.flag == x)
			return super.flag;
		return x;
	}
}
// === end ===

// === case: classpath_surviving_inherited_field ===
// imports: java.awt.Point
class InputRedundantEqualityClasspathSurvivingInheritedFieldSliceViolation extends Point {
	int m(int b) {
		return y;
	}
}
// === end ===

// === case: classpath_surviving_inherited_protected_field ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathFieldStability
class InputRedundantEqualityClasspathSurvivingInheritedProtectedFieldSliceViolation extends ClasspathFieldStability {
	int m(int b) {
		return guarded;
	}
}
// === end ===

// === case: classpath_surviving_static_import_constant ===
// imports: static java.lang.Integer.MAX_VALUE
class InputRedundantEqualityClasspathSurvivingStaticImportConstantSliceViolation {
	int m(int a) {
		return MAX_VALUE;
	}
}
// === end ===