package com.etk2000.checkstyle.inputs.prefervar;

// === case: jdk_receiver_returning_the_declared_primitive_warns ===
// imports: java.util.Objects
class InputPreferVarJdkReceiverReturningTheDeclaredPrimitiveWarnsSliceViolation {
	int code() {
		final int code = Objects.hash(new Object[] {"a"}); // violation (warning): Local variable should use 'var' instead of an explicit type.

		return code;
	}
}
// === end ===

// === case: same_package_single_static_import_of_an_inherited_package_private_method_hides_the_on_demand_one ===
// package: com.etk2000.checkstyle.testhelpers
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathStaticImportOverloads.OnDemand.*
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathStaticImportOverloads.Single.pkgInherited
class InputPreferVarSamePackageSingleStaticImportOfAnInheritedPackagePrivateMethodHidesTheOnDemandOneSliceViolation {
	StringBuilder text() {
		final StringBuilder text = pkgInherited("x"); // violation: Local variable must use 'var' instead of an explicit type.

		return text;
	}
}
// === end ===

// === case: static_imported_field_receiver_named_like_a_jdk_class ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathStaticImportBindings.Objects
// imports: java.util.Objects
class InputPreferVarStaticImportedFieldReceiverNamedLikeAJdkClassSliceViolation {
	int code() {
		final int code = Objects.hash(new Object[] {"a"});

		return code;
	}
}
// === end ===