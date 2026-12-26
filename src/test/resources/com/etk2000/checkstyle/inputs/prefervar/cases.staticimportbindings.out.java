package com.etk2000.checkstyle.inputs.prefervar;

// === case: jdk_receiver_returning_the_declared_primitive_converts ===
// imports: java.util.Objects
class InputPreferVarJdkReceiverReturningTheDeclaredPrimitiveConvertsSliceViolation {
	int code() {
		final var code = Objects.hash(new Object[] {"a"});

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
		final var text = pkgInherited("x");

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