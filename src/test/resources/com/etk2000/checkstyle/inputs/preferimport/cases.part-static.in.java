package com.etk2000.checkstyle.inputs.preferimport;

// === case: static_call_fqn ===
// imports: java.util.List
class InputPreferImportStaticCallFqnSliceViolation {
	void m() {
		java.util.List.of(1, 2); // violation: Use an import instead of fully qualified name 'java.util.List'.
	}
}
// === end ===

// === case: static_call_type_witness ===
// imports: java.util.List
class InputPreferImportStaticCallTypeWitnessSliceViolation {
	void m() {
		java.util.List.<Integer>of(1); // violation: Use an import instead of fully qualified name 'java.util.List'.
	}
}
// === end ===

// === case: static_call_witness_fqn ===
// imports: java.util.List
// imports: java.util.Map
class InputPreferImportStaticCallWitnessFqnSliceViolation {
	void m() {
		java.util.List.<java.util.Map>of(); // violation: Use an import instead of fully qualified name 'java.util.List'. // violation: Use an import instead of fully qualified name 'java.util.Map'.
	}
}
// === end ===

// === case: static_field_fqn ===
class InputPreferImportStaticFieldFqnSliceViolation {
	int max() {
		return java.lang.Integer.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
	}
}
// === end ===

// === case: static_import_member_type_explicit_import_wins_strips ===
// imports: java.lang.Thread.State
// imports: static com.unknown.Missing.*
// imports: static java.util.concurrent.Future.*
class InputPreferImportStaticImportMemberTypeExplicitImportWinsStripsSliceViolation {
	java.lang.Thread.State state; // violation: Use an import instead of fully qualified name 'java.lang.Thread.State'.
}
// === end ===

// === case: static_import_member_type_inherited_reason_wins_skip ===
// imports: java.awt.geom.Point2D
// imports: static java.awt.geom.Point2D.*
// skip-reason: cannot shorten the name: a supertype declared outside this file passes down a member type of the same name
class InputPreferImportStaticImportMemberTypeInheritedReasonWinsSkipSliceViolation {
	abstract static class Shape extends Point2D {
		java.lang.Double value; // violation: Use an import instead of fully qualified name 'java.lang.Double'.
	}
}
// === end ===

// === case: static_import_member_type_on_demand_boundaries_strip ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathMemberTypes.*
class InputPreferImportStaticImportMemberTypeOnDemandBoundariesStripSliceViolation {
	java.lang.Byte packagePrivate; // violation: Use an import instead of fully qualified name 'java.lang.Byte'.
	java.lang.Character privateMember; // violation: Use an import instead of fully qualified name 'java.lang.Character'.
	java.lang.Double nonStatic; // violation: Use an import instead of fully qualified name 'java.lang.Double'.
	java.lang.Short protectedMember; // violation: Use an import instead of fully qualified name 'java.lang.Short'.
}
// === end ===

// === case: static_import_member_type_on_demand_hidden_by_inner_class_strips ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathInnerDoublePoint.*
class InputPreferImportStaticImportMemberTypeOnDemandHiddenByInnerClassStripsSliceViolation {
	java.lang.Double field; // violation: Use an import instead of fully qualified name 'java.lang.Double'.
}
// === end ===

// === case: static_import_member_type_on_demand_kinds_skip ===
// imports: java.util.function.Supplier
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathMemberTypes.*
// skip-reason: cannot shorten the name: a static import brings in a member type of the same name
class InputPreferImportStaticImportMemberTypeOnDemandKindsSkipSliceViolation {
	static class Failure extends java.lang.Exception {} // violation: Use an import instead of fully qualified name 'java.lang.Exception'.

	abstract static class Task implements java.lang.Runnable {} // violation: Use an import instead of fully qualified name 'java.lang.Runnable'.

	java.lang.Integer boxed; // violation: Use an import instead of fully qualified name 'java.lang.Integer'.

	@java.lang.Deprecated // violation: Use an import instead of fully qualified name 'java.lang.Deprecated'.
	Object annotated() {
		return null;
	}

	Object caught() {
		try {
			fail();
		}
		catch (java.lang.Exception e) { // violation: Use an import instead of fully qualified name 'java.lang.Exception'.
			return e;
		}
		return null;
	}

	Supplier<Object> constructorReference() {
		return java.lang.Exception::new; // violation: Use an import instead of fully qualified name 'java.lang.Exception'.
	}

	void fail() throws java.lang.Exception { // violation: Use an import instead of fully qualified name 'java.lang.Exception'.
		throw new Failure();
	}
}
// === end ===

// === case: static_import_member_type_on_demand_skip ===
// imports: java.util.List
// imports: java.util.function.Function
// imports: static java.awt.geom.Point2D.*
// skip-reason: cannot shorten the name: a static import brings in a member type of the same name
class InputPreferImportStaticImportMemberTypeOnDemandSkipSliceViolation {
	record Box(java.lang.Double value) {} // violation: Use an import instead of fully qualified name 'java.lang.Double'.

	java.lang.Double field; // violation: Use an import instead of fully qualified name 'java.lang.Double'.
	java.lang.Float second; // violation: Use an import instead of fully qualified name 'java.lang.Float'.

	Object array() {
		return new java.lang.Double[0]; // violation: Use an import instead of fully qualified name 'java.lang.Double'.
	}

	Object cast(Object value) {
		return (java.lang.Double) value; // violation: Use an import instead of fully qualified name 'java.lang.Double'.
	}

	Object classLiteral() {
		return java.lang.Double.class; // violation: Use an import instead of fully qualified name 'java.lang.Double'.
	}

	double fieldAccess() {
		return java.lang.Double.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Double'.
	}

	boolean instanceOf(Object value) {
		return value instanceof java.lang.Double; // violation: Use an import instead of fully qualified name 'java.lang.Double'.
	}

	double methodCall() {
		return java.lang.Double.parseDouble("1"); // violation: Use an import instead of fully qualified name 'java.lang.Double'.
	}

	Function<String, Object> methodReference() {
		return java.lang.Double::parseDouble; // violation: Use an import instead of fully qualified name 'java.lang.Double'.
	}

	java.lang.Double returned() { // violation: Use an import instead of fully qualified name 'java.lang.Double'.
		return null;
	}

	List<java.lang.Double> typeArgument() { // violation: Use an import instead of fully qualified name 'java.lang.Double'.
		return null;
	}

	Object varargs(java.lang.Double... values) { // violation: Use an import instead of fully qualified name 'java.lang.Double'.
		return values;
	}

	List<? extends java.lang.Double> wildcardBound() { // violation: Use an import instead of fully qualified name 'java.lang.Double'.
		return null;
	}
}
// === end ===

// === case: static_import_member_type_on_demand_skip_beside_strip ===
// imports: static java.awt.geom.Point2D.*
// skip-reason: cannot shorten the name: a static import brings in a member type of the same name
class InputPreferImportStaticImportMemberTypeOnDemandSkipBesideStripSliceViolation {
	java.lang.Double skipped; // violation: Use an import instead of fully qualified name 'java.lang.Double'.
	java.lang.Long stripped; // violation: Use an import instead of fully qualified name 'java.lang.Long'.
}
// === end ===

// === case: static_import_member_type_on_demand_unknown_skip ===
// imports: static com.unknown.Missing.*
// skip-reason: cannot shorten the name: a class this file statically imports from cannot be read and may bring in a member type of the same name
class InputPreferImportStaticImportMemberTypeOnDemandUnknownSkipSliceViolation {
	java.lang.Double field; // violation: Use an import instead of fully qualified name 'java.lang.Double'.

	Object classLiteral() {
		return java.lang.Double.class; // violation: Use an import instead of fully qualified name 'java.lang.Double'.
	}
}
// === end ===

// === case: static_import_member_type_same_file_owner_chain_skip ===
// package: com.etk2000.checkstyle.inputs.preferimport
// imports: java.awt.geom.Point2D
// imports: static com.etk2000.checkstyle.inputs.preferimport.InputPreferImportStaticImportMemberTypeSameFileOwnerChainSkipSliceViolation.ChainHolder.*
// skip-reason: cannot shorten the name: a static import brings in a member type of the same name
class InputPreferImportStaticImportMemberTypeSameFileOwnerChainSkipSliceViolation {
	abstract static class ChainHolder extends PointHolder {}

	abstract static class PointHolder extends Point2D {}

	java.lang.Double field; // violation: Use an import instead of fully qualified name 'java.lang.Double'.
}
// === end ===

// === case: static_import_member_type_same_file_owner_single_skip ===
// package: com.etk2000.checkstyle.inputs.preferimport
// imports: java.awt.geom.Point2D
// imports: static com.etk2000.checkstyle.inputs.preferimport.InputPreferImportStaticImportMemberTypeSameFileOwnerSingleSkipSliceViolation.PointHolder.Double
// skip-reason: cannot shorten the name: a static import brings in a member type of the same name
class InputPreferImportStaticImportMemberTypeSameFileOwnerSingleSkipSliceViolation {
	abstract static class PointHolder extends Point2D {}

	java.lang.Double field; // violation: Use an import instead of fully qualified name 'java.lang.Double'.

	Object point() {
		return new Double();
	}
}
// === end ===

// === case: static_import_member_type_same_file_owner_single_unknown_skip ===
// package: com.etk2000.checkstyle.inputs.preferimport
// imports: static com.etk2000.checkstyle.inputs.preferimport.InputPreferImportStaticImportMemberTypeSameFileOwnerSingleUnknownSkipSliceViolation.Holder.Double
// skip-reason: cannot shorten the name: a class this file statically imports from cannot be read and may bring in a member type of the same name
class InputPreferImportStaticImportMemberTypeSameFileOwnerSingleUnknownSkipSliceViolation {
	static class Holder extends MissingSupertype {}

	java.lang.Double field; // violation: Use an import instead of fully qualified name 'java.lang.Double'.

	Object used() {
		return Double;
	}
}
// === end ===

// === case: static_import_member_type_same_file_owner_strips ===
// package: com.etk2000.checkstyle.inputs.preferimport
// imports: com.etk2000.checkstyle.testhelpers.ClasspathMemberTypes
// imports: static com.etk2000.checkstyle.inputs.preferimport.InputPreferImportStaticImportMemberTypeSameFileOwnerStripsSliceViolation.Holder.*
// imports: static com.etk2000.checkstyle.inputs.preferimport.InputPreferImportStaticImportMemberTypeSameFileOwnerStripsSliceViolation.Plain.*
class InputPreferImportStaticImportMemberTypeSameFileOwnerStripsSliceViolation {
	static class Holder extends ClasspathMemberTypes {}

	static class Plain {}

	java.lang.Double field; // violation: Use an import instead of fully qualified name 'java.lang.Double'.
	java.lang.Short protectedMember; // violation: Use an import instead of fully qualified name 'java.lang.Short'.

	short value() {
		return protectedMember.shortValue();
	}
}
// === end ===

// === case: static_import_member_type_same_file_owner_unknown_skip ===
// package: com.etk2000.checkstyle.inputs.preferimport
// imports: static com.etk2000.checkstyle.inputs.preferimport.InputPreferImportStaticImportMemberTypeSameFileOwnerUnknownSkipSliceViolation.Holder.*
// skip-reason: cannot shorten the name: a class this file statically imports from cannot be read and may bring in a member type of the same name
class InputPreferImportStaticImportMemberTypeSameFileOwnerUnknownSkipSliceViolation {
	static class Holder extends MissingSupertype {}

	java.lang.Double field; // violation: Use an import instead of fully qualified name 'java.lang.Double'.
}
// === end ===

// === case: static_import_member_type_same_package_on_demand_skip ===
// package: com.etk2000.checkstyle.testhelpers
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathMemberTypes.*
// skip-reason: cannot shorten the name: a static import brings in a member type of the same name
class InputPreferImportStaticImportMemberTypeSamePackageOnDemandSkipSliceViolation {
	java.lang.Byte packagePrivate; // violation: Use an import instead of fully qualified name 'java.lang.Byte'.
	java.lang.Short protectedMember; // violation: Use an import instead of fully qualified name 'java.lang.Short'.

	byte max() {
		return java.lang.Byte.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Byte'.
	}
}
// === end ===

// === case: static_import_member_type_same_package_on_demand_strips ===
// package: com.etk2000.checkstyle.testhelpers
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathMemberTypes.*
class InputPreferImportStaticImportMemberTypeSamePackageOnDemandStripsSliceViolation {
	com.etk2000.checkstyle.testhelpers.ClasspathScopeBase base; // violation: Use an import instead of fully qualified name 'com.etk2000.checkstyle.testhelpers.ClasspathScopeBase'.

	java.lang.Character privateMember() { // violation: Use an import instead of fully qualified name 'java.lang.Character'.
		return null;
	}
}
// === end ===

// === case: static_import_member_type_same_package_on_demand_unknown_strips ===
// package: com.etk2000.checkstyle.testhelpers
// imports: static com.unknown.Missing.*
class InputPreferImportStaticImportMemberTypeSamePackageOnDemandUnknownStripsSliceViolation {
	com.etk2000.checkstyle.testhelpers.ClasspathScopeBase base; // violation: Use an import instead of fully qualified name 'com.etk2000.checkstyle.testhelpers.ClasspathScopeBase'.
}
// === end ===

// === case: static_import_member_type_same_package_same_file_owner_skip ===
// package: com.etk2000.checkstyle.testhelpers
// imports: static com.etk2000.checkstyle.testhelpers.InputPreferImportStaticImportMemberTypeSamePackageSameFileOwnerSkipSliceViolation.Holder.*
// skip-reason: cannot shorten the name: a static import brings in a member type of the same name
class InputPreferImportStaticImportMemberTypeSamePackageSameFileOwnerSkipSliceViolation {
	static class Holder extends ClasspathMemberTypes {}

	java.lang.Byte packagePrivate; // violation: Use an import instead of fully qualified name 'java.lang.Byte'.
}
// === end ===

// === case: static_import_member_type_same_package_single_package_private_skip ===
// package: com.etk2000.checkstyle.testhelpers
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathMemberTypes.Byte
// skip-reason: cannot shorten the name: a static import brings in a member type of the same name
class InputPreferImportStaticImportMemberTypeSamePackageSinglePackagePrivateSkipSliceViolation {
	java.lang.Byte typed; // violation: Use an import instead of fully qualified name 'java.lang.Byte'.

	Object used() {
		return new Byte();
	}
}
// === end ===

// === case: static_import_member_type_same_package_single_skip ===
// package: com.etk2000.checkstyle.testhelpers
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathMemberTypes.ClasspathScopeBase
// skip-reason: cannot shorten the name: a static import brings in a member type of the same name
class InputPreferImportStaticImportMemberTypeSamePackageSingleSkipSliceViolation {
	com.etk2000.checkstyle.testhelpers.ClasspathScopeBase base; // violation: Use an import instead of fully qualified name 'com.etk2000.checkstyle.testhelpers.ClasspathScopeBase'.

	Object used() {
		return new ClasspathScopeBase();
	}
}
// === end ===

// === case: static_import_member_type_same_package_single_unknown_skip ===
// package: com.etk2000.checkstyle.testhelpers
// imports: static com.unknown.Missing.ClasspathScopeBase
// skip-reason: cannot shorten the name: a class this file statically imports from cannot be read and may bring in a member type of the same name
class InputPreferImportStaticImportMemberTypeSamePackageSingleUnknownSkipSliceViolation {
	com.etk2000.checkstyle.testhelpers.ClasspathScopeBase base; // violation: Use an import instead of fully qualified name 'com.etk2000.checkstyle.testhelpers.ClasspathScopeBase'.

	Object used() {
		return ClasspathScopeBase;
	}
}
// === end ===

// === case: static_import_member_type_single_other_name_strips ===
// imports: static java.awt.geom.Point2D.Float
class InputPreferImportStaticImportMemberTypeSingleOtherNameStripsSliceViolation {
	java.lang.Double field; // violation: Use an import instead of fully qualified name 'java.lang.Double'.

	Object point() {
		return new Float(1, 2);
	}
}
// === end ===

// === case: static_import_member_type_single_skip ===
// imports: java.util.List
// imports: static java.awt.geom.Point2D.Double
// skip-reason: cannot shorten the name: a static import brings in a member type of the same name
class InputPreferImportStaticImportMemberTypeSingleSkipSliceViolation {
	java.lang.Double field; // violation: Use an import instead of fully qualified name 'java.lang.Double'.

	Object array() {
		return new java.lang.Double[0]; // violation: Use an import instead of fully qualified name 'java.lang.Double'.
	}

	Object cast(Object value) {
		return (java.lang.Double) value; // violation: Use an import instead of fully qualified name 'java.lang.Double'.
	}

	Object classLiteral() {
		return java.lang.Double.class; // violation: Use an import instead of fully qualified name 'java.lang.Double'.
	}

	double fieldAccess() {
		return java.lang.Double.MAX_VALUE;
	}

	Object point() {
		return new Double(1, 2);
	}

	List<java.lang.Double> typeArgument() { // violation: Use an import instead of fully qualified name 'java.lang.Double'.
		return null;
	}
}
// === end ===

// === case: static_import_member_type_single_two_imports_skip ===
// package: com.etk2000.checkstyle.testhelpers
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathMemberTypes.Integer
// imports: static com.etk2000.checkstyle.testhelpers.InputPreferImportStaticImportMemberTypeSingleTwoImportsSkipSliceViolation.Holder.Integer
// skip-reason: cannot shorten the name: a static import brings in a member type of the same name
class InputPreferImportStaticImportMemberTypeSingleTwoImportsSkipSliceViolation {
	static class Holder {
		static int Integer;
	}

	java.lang.Integer typed; // violation: Use an import instead of fully qualified name 'java.lang.Integer'.

	Object record() {
		return new Integer();
	}
}
// === end ===

// === case: static_import_member_type_single_unknown_skip ===
// imports: static com.unknown.Shapes.Double
// skip-reason: cannot shorten the name: a class this file statically imports from cannot be read and may bring in a member type of the same name
class InputPreferImportStaticImportMemberTypeSingleUnknownSkipSliceViolation {
	java.lang.Double field; // violation: Use an import instead of fully qualified name 'java.lang.Double'.

	Object used() {
		return Double;
	}
}
// === end ===

// === case: static_import_member_type_wildcard_reason_wins_skip ===
// imports: java.util.*
// imports: static java.awt.geom.Point2D.*
// skip-reason: cannot shorten the name: the short name is a java.lang type but a wildcard import in scope could bind the same simple name
class InputPreferImportStaticImportMemberTypeWildcardReasonWinsSkipSliceViolation {
	java.lang.Double field; // violation: Use an import instead of fully qualified name 'java.lang.Double'.

	List<String> list() {
		return null;
	}
}
// === end ===