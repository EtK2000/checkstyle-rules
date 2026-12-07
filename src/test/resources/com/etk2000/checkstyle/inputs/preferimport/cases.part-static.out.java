package com.etk2000.checkstyle.inputs.preferimport;

// === case: static_call_fqn ===
// imports: java.util.List
class InputPreferImportStaticCallFqnSliceViolation {
	void m() {
		List.of(1, 2);
	}
}
// === end ===

// === case: static_call_type_witness ===
// imports: java.util.List
class InputPreferImportStaticCallTypeWitnessSliceViolation {
	void m() {
		List.<Integer>of(1);
	}
}
// === end ===

// === case: static_call_witness_fqn ===
// imports: java.util.List
// imports: java.util.Map
class InputPreferImportStaticCallWitnessFqnSliceViolation {
	void m() {
		List.<Map>of();
	}
}
// === end ===

// === case: static_field_fqn ===
class InputPreferImportStaticFieldFqnSliceViolation {
	int max() {
		return Integer.MAX_VALUE;
	}
}
// === end ===

// === case: static_import_member_type_explicit_import_wins_strips ===
// imports: java.lang.Thread.State
// imports: static com.unknown.Missing.*
// imports: static java.util.concurrent.Future.*
class InputPreferImportStaticImportMemberTypeExplicitImportWinsStripsSliceViolation {
	State state;
}
// === end ===

// === case: static_import_member_type_inherited_reason_wins_skip ===
// imports: java.awt.geom.Point2D
// imports: static java.awt.geom.Point2D.*
// skip-reason: cannot shorten the name: a supertype declared outside this file passes down a member type of the same name
class InputPreferImportStaticImportMemberTypeInheritedReasonWinsSkipSliceViolation {
	abstract static class Shape extends Point2D {
		java.lang.Double value;
	}
}
// === end ===

// === case: static_import_member_type_on_demand_boundaries_strip ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathMemberTypes.*
class InputPreferImportStaticImportMemberTypeOnDemandBoundariesStripSliceViolation {
	Byte packagePrivate;
	Character privateMember;
	Double nonStatic;
	Short protectedMember;
}
// === end ===

// === case: static_import_member_type_on_demand_hidden_by_inner_class_strips ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathInnerDoublePoint.*
class InputPreferImportStaticImportMemberTypeOnDemandHiddenByInnerClassStripsSliceViolation {
	Double field;
}
// === end ===

// === case: static_import_member_type_on_demand_kinds_skip ===
// imports: java.util.function.Supplier
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathMemberTypes.*
// skip-reason: cannot shorten the name: a static import brings in a member type of the same name
class InputPreferImportStaticImportMemberTypeOnDemandKindsSkipSliceViolation {
	static class Failure extends java.lang.Exception {}

	abstract static class Task implements java.lang.Runnable {}

	java.lang.Integer boxed;

	@java.lang.Deprecated
	Object annotated() {
		return null;
	}

	Object caught() {
		try {
			fail();
		}
		catch (java.lang.Exception e) {
			return e;
		}
		return null;
	}

	Supplier<Object> constructorReference() {
		return java.lang.Exception::new;
	}

	void fail() throws java.lang.Exception {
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
	record Box(java.lang.Double value) {}

	java.lang.Double field;
	java.lang.Float second;

	Object array() {
		return new java.lang.Double[0];
	}

	Object cast(Object value) {
		return (java.lang.Double) value;
	}

	Object classLiteral() {
		return java.lang.Double.class;
	}

	double fieldAccess() {
		return java.lang.Double.MAX_VALUE;
	}

	boolean instanceOf(Object value) {
		return value instanceof java.lang.Double;
	}

	double methodCall() {
		return java.lang.Double.parseDouble("1");
	}

	Function<String, Object> methodReference() {
		return java.lang.Double::parseDouble;
	}

	java.lang.Double returned() {
		return null;
	}

	List<java.lang.Double> typeArgument() {
		return null;
	}

	Object varargs(java.lang.Double... values) {
		return values;
	}

	List<? extends java.lang.Double> wildcardBound() {
		return null;
	}
}
// === end ===

// === case: static_import_member_type_on_demand_skip_beside_strip ===
// imports: static java.awt.geom.Point2D.*
// skip-reason: cannot shorten the name: a static import brings in a member type of the same name
class InputPreferImportStaticImportMemberTypeOnDemandSkipBesideStripSliceViolation {
	java.lang.Double skipped;
	Long stripped;
}
// === end ===

// === case: static_import_member_type_on_demand_unknown_skip ===
// imports: static com.unknown.Missing.*
// skip-reason: cannot shorten the name: a class this file statically imports from cannot be read and may bring in a member type of the same name
class InputPreferImportStaticImportMemberTypeOnDemandUnknownSkipSliceViolation {
	java.lang.Double field;

	Object classLiteral() {
		return java.lang.Double.class;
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

	java.lang.Double field;
}
// === end ===

// === case: static_import_member_type_same_file_owner_single_skip ===
// package: com.etk2000.checkstyle.inputs.preferimport
// imports: java.awt.geom.Point2D
// imports: static com.etk2000.checkstyle.inputs.preferimport.InputPreferImportStaticImportMemberTypeSameFileOwnerSingleSkipSliceViolation.PointHolder.Double
// skip-reason: cannot shorten the name: a static import brings in a member type of the same name
class InputPreferImportStaticImportMemberTypeSameFileOwnerSingleSkipSliceViolation {
	abstract static class PointHolder extends Point2D {}

	java.lang.Double field;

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

	java.lang.Double field;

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

	Double field;
	Short protectedMember;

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

	java.lang.Double field;
}
// === end ===

// === case: static_import_member_type_same_package_on_demand_skip ===
// package: com.etk2000.checkstyle.testhelpers
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathMemberTypes.*
// skip-reason: cannot shorten the name: a static import brings in a member type of the same name
class InputPreferImportStaticImportMemberTypeSamePackageOnDemandSkipSliceViolation {
	java.lang.Byte packagePrivate;
	java.lang.Short protectedMember;

	byte max() {
		return java.lang.Byte.MAX_VALUE;
	}
}
// === end ===

// === case: static_import_member_type_same_package_on_demand_strips ===
// package: com.etk2000.checkstyle.testhelpers
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathMemberTypes.*
class InputPreferImportStaticImportMemberTypeSamePackageOnDemandStripsSliceViolation {
	ClasspathScopeBase base;

	Character privateMember() {
		return null;
	}
}
// === end ===

// === case: static_import_member_type_same_package_on_demand_unknown_strips ===
// package: com.etk2000.checkstyle.testhelpers
// imports: static com.unknown.Missing.*
class InputPreferImportStaticImportMemberTypeSamePackageOnDemandUnknownStripsSliceViolation {
	ClasspathScopeBase base;
}
// === end ===

// === case: static_import_member_type_same_package_same_file_owner_skip ===
// package: com.etk2000.checkstyle.testhelpers
// imports: static com.etk2000.checkstyle.testhelpers.InputPreferImportStaticImportMemberTypeSamePackageSameFileOwnerSkipSliceViolation.Holder.*
// skip-reason: cannot shorten the name: a static import brings in a member type of the same name
class InputPreferImportStaticImportMemberTypeSamePackageSameFileOwnerSkipSliceViolation {
	static class Holder extends ClasspathMemberTypes {}

	java.lang.Byte packagePrivate;
}
// === end ===

// === case: static_import_member_type_same_package_single_package_private_skip ===
// package: com.etk2000.checkstyle.testhelpers
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathMemberTypes.Byte
// skip-reason: cannot shorten the name: a static import brings in a member type of the same name
class InputPreferImportStaticImportMemberTypeSamePackageSinglePackagePrivateSkipSliceViolation {
	java.lang.Byte typed;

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
	com.etk2000.checkstyle.testhelpers.ClasspathScopeBase base;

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
	com.etk2000.checkstyle.testhelpers.ClasspathScopeBase base;

	Object used() {
		return ClasspathScopeBase;
	}
}
// === end ===

// === case: static_import_member_type_single_other_name_strips ===
// imports: static java.awt.geom.Point2D.Float
class InputPreferImportStaticImportMemberTypeSingleOtherNameStripsSliceViolation {
	Double field;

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
	java.lang.Double field;

	Object array() {
		return new java.lang.Double[0];
	}

	Object cast(Object value) {
		return (java.lang.Double) value;
	}

	Object classLiteral() {
		return java.lang.Double.class;
	}

	double fieldAccess() {
		return java.lang.Double.MAX_VALUE;
	}

	Object point() {
		return new Double(1, 2);
	}

	List<java.lang.Double> typeArgument() {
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

	java.lang.Integer typed;

	Object record() {
		return new Integer();
	}
}
// === end ===

// === case: static_import_member_type_single_unknown_skip ===
// imports: static com.unknown.Shapes.Double
// skip-reason: cannot shorten the name: a class this file statically imports from cannot be read and may bring in a member type of the same name
class InputPreferImportStaticImportMemberTypeSingleUnknownSkipSliceViolation {
	java.lang.Double field;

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
	java.lang.Double field;

	List<String> list() {
		return null;
	}
}
// === end ===