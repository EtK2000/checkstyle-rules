package com.etk2000.checkstyle.inputs.redundantequalitybranch;

// === case: classpath_dropped_constant_of_protected_constant ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathFieldStability
class InputRedundantEqualityClasspathDroppedConstantOfProtectedConstantSliceViolation extends ClasspathFieldStability {
	static final int NEAR = GUARDED_CONSTANT - 1;

	int m(int b) {
		if (NEAR == b) // violation: Use 'b' directly instead of the redundant equality if-else.
			return NEAR;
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
		if (Holder.NEAR_MAX == b) // violation: Use 'b' directly instead of the redundant equality if-else.
			return Holder.NEAR_MAX;
		return b;
	}
}
// === end ===

// === case: classpath_dropped_inherited_constant ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathFieldStability
class InputRedundantEqualityClasspathDroppedInheritedConstantSliceViolation extends ClasspathFieldStability {
	int m(int b) {
		if (CONSTANT == b) // violation: Use 'b' directly instead of the redundant equality if-else.
			return CONSTANT;
		return b;
	}
}
// === end ===

// === case: classpath_dropped_inherited_field ===
// imports: java.awt.Point
class InputRedundantEqualityClasspathDroppedInheritedFieldSliceViolation extends Point {
	int m(int b) {
		if (y == b) // violation: Use 'b' directly instead of the redundant equality if-else.
			return y;
		return b;
	}
}
// === end ===

// === case: classpath_dropped_inherited_protected_constant ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathFieldStability
class InputRedundantEqualityClasspathDroppedInheritedProtectedConstantSliceViolation extends ClasspathFieldStability {
	int m(int b) {
		if (GUARDED_CONSTANT == b) // violation: Use 'b' directly instead of the redundant equality if-else.
			return GUARDED_CONSTANT;
		return b;
	}
}
// === end ===

// === case: classpath_dropped_inherited_protected_field ===
// imports: java.io.ByteArrayOutputStream
class InputRedundantEqualityClasspathDroppedInheritedProtectedFieldSliceViolation extends ByteArrayOutputStream {
	int m(int b) {
		if (count == b) // violation: Use 'b' directly instead of the redundant equality if-else.
			return count;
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
			if (e == t) // violation: Use 't' directly instead of the redundant equality if-else.
				return e;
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
			if (packaged == b) // violation: Use 'b' directly instead of the redundant equality if-else.
				return packaged;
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
			if (hidden == b) // violation: Use 'b' directly instead of the redundant equality if-else.
				return hidden;
			return b;
		}
	}

	int hidden;
}
// === end ===

// === case: classpath_dropped_qualified_constant ===
class InputRedundantEqualityClasspathDroppedQualifiedConstantSliceViolation {
	int m(int b) {
		if (Integer.MAX_VALUE == b) // violation: Use 'b' directly instead of the redundant equality if-else.
			return Integer.MAX_VALUE;
		return b;
	}
}
// === end ===

// === case: classpath_dropped_same_package_field ===
// package: com.etk2000.checkstyle.testhelpers
class InputRedundantEqualityClasspathDroppedSamePackageFieldSliceViolation extends ClasspathFieldStability {
	int m(int b) {
		if (packaged == b) // violation: Use 'b' directly instead of the redundant equality if-else.
			return packaged;
		return b;
	}
}
// === end ===

// === case: classpath_dropped_static_import_constant ===
// imports: static java.lang.Integer.MAX_VALUE
class InputRedundantEqualityClasspathDroppedStaticImportConstantSliceViolation {
	int m(int b) {
		if (MAX_VALUE == b) // violation: Use 'b' directly instead of the redundant equality if-else.
			return MAX_VALUE;
		return b;
	}
}
// === end ===

// === case: classpath_dropped_static_import_on_demand_constant ===
// imports: static java.lang.Short.*
class InputRedundantEqualityClasspathDroppedStaticImportOnDemandConstantSliceViolation {
	short m(short b) {
		if (MIN_VALUE == b) // violation: Use 'b' directly instead of the redundant equality if-else.
			return MIN_VALUE;
		return b;
	}
}
// === end ===

// === case: classpath_dropped_super_field ===
// imports: java.awt.Point
class InputRedundantEqualityClasspathDroppedSuperFieldSliceViolation extends Point {
	int x;

	int m() {
		if (super.x == x) // violation: Use 'x' directly instead of the redundant equality if-else.
			return super.x;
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
		if (super.f == x) // violation: Use 'x' directly instead of the redundant equality if-else.
			return super.f;
		return x;
	}
}
// === end ===

// === case: classpath_dropped_super_protected_field ===
// imports: java.io.ByteArrayOutputStream
class InputRedundantEqualityClasspathDroppedSuperProtectedFieldSliceViolation extends ByteArrayOutputStream {
	int count;

	int m() {
		if (super.count == count) // violation: Use 'count' directly instead of the redundant equality if-else.
			return super.count;
		return count;
	}
}
// === end ===

// === case: classpath_dropped_this_field ===
// imports: java.awt.Point
class InputRedundantEqualityClasspathDroppedThisFieldSliceViolation extends Point {
	int m(int y) {
		if (this.y == y) // violation: Use 'y' directly instead of the redundant equality if-else.
			return this.y;
		return y;
	}
}
// === end ===

// === case: classpath_dropped_this_protected_field ===
// imports: java.io.ByteArrayOutputStream
class InputRedundantEqualityClasspathDroppedThisProtectedFieldSliceViolation extends ByteArrayOutputStream {
	int m(int count) {
		if (this.count == count) // violation: Use 'count' directly instead of the redundant equality if-else.
			return this.count;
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
		if (b == y) // violation: Use 'y' directly instead of the redundant equality if-else.
			return b;
		return y;
	}
}
// === end ===

// === case: classpath_surviving_inherited_protected_field ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathFieldStability
class InputRedundantEqualityClasspathSurvivingInheritedProtectedFieldSliceViolation extends ClasspathFieldStability {
	int m(int b) {
		if (b == guarded) // violation: Use 'guarded' directly instead of the redundant equality if-else.
			return b;
		return guarded;
	}
}
// === end ===

// === case: classpath_surviving_static_import_constant ===
// imports: static java.lang.Integer.MAX_VALUE
class InputRedundantEqualityClasspathSurvivingStaticImportConstantSliceViolation {
	int m(int a) {
		if (a == MAX_VALUE) // violation: Use 'MAX_VALUE' directly instead of the redundant equality if-else.
			return a;
		return MAX_VALUE;
	}
}
// === end ===