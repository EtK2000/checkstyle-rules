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

// === case: static_import_member_type_on_demand_bound_beside_strip ===
// imports: static java.awt.geom.Point2D.*
class InputPreferImportStaticImportMemberTypeOnDemandBoundBesideStripSliceViolation {
	java.lang.Double bound;
	java.lang.Long stripped; // violation: Use an import instead of fully qualified name 'java.lang.Long'.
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

// === case: static_import_member_type_on_demand_itself_before_unreadable_static_on_demand_warns ===
// imports: static java.util.Map.*
// imports: static org.unreadable.Consts.*
class InputPreferImportStaticImportMemberTypeOnDemandItselfBeforeUnreadableStaticOnDemandWarnsSliceViolation {
	java.util.Map.Entry<String, String> entry; // violation (warning): Consider an import instead of fully qualified name 'java.util.Map.Entry'; a class this file cannot read may give the short name another meaning.
}
// === end ===

// === case: static_import_member_type_on_demand_itself_beside_foreign_type_on_demand_warns ===
// imports: com.other.*
// imports: static java.util.Map.*
class InputPreferImportStaticImportMemberTypeOnDemandItselfBesideForeignTypeOnDemandWarnsSliceViolation {
	java.util.Map.Entry<String, String> entry; // violation (warning): Consider an import instead of fully qualified name 'java.util.Map.Entry'; a class this file cannot read may give the short name another meaning.
	Object order = java.util.Map.Entry.comparingByKey(); // violation (warning): Consider an import instead of fully qualified name 'java.util.Map.Entry'; a class this file cannot read may give the short name another meaning.
}
// === end ===

// === case: static_import_member_type_on_demand_itself_beside_jdk_class_bringing_same_type_strips ===
// imports: java.util.HashMap.*
// imports: static java.util.Map.*
class InputPreferImportStaticImportMemberTypeOnDemandItselfBesideJdkClassBringingSameTypeStripsSliceViolation {
	java.util.Map.Entry<String, String> entry; // violation: Use an import instead of fully qualified name 'java.util.Map.Entry'.
}
// === end ===

// === case: static_import_member_type_on_demand_itself_beside_jdk_class_holding_name_warns ===
// imports: java.security.KeyStore.*
// imports: static java.util.Map.*
class InputPreferImportStaticImportMemberTypeOnDemandItselfBesideJdkClassHoldingNameWarnsSliceViolation {
	java.util.Map.Entry<String, String> entry; // violation (warning): Consider an import instead of fully qualified name 'java.util.Map.Entry'; a class this file cannot read may give the short name another meaning.
	Object order = java.util.Map.Entry.comparingByKey(); // violation (warning): Consider an import instead of fully qualified name 'java.util.Map.Entry'; a class this file cannot read may give the short name another meaning.
}
// === end ===

// === case: static_import_member_type_on_demand_itself_beside_jdk_package_holding_name_warns ===
// imports: java.lang.reflect.*
// imports: static java.net.Proxy.*
class InputPreferImportStaticImportMemberTypeOnDemandItselfBesideJdkPackageHoldingNameWarnsSliceViolation {
	java.net.Proxy.Type type; // violation (warning): Consider an import instead of fully qualified name 'java.net.Proxy.Type'; a class this file cannot read may give the short name another meaning.
}
// === end ===

// === case: static_import_member_type_on_demand_itself_beside_jdk_package_lacking_name_strips ===
// imports: java.io.*
// imports: static java.util.Map.*
class InputPreferImportStaticImportMemberTypeOnDemandItselfBesideJdkPackageLackingNameStripsSliceViolation {
	java.util.Map.Entry<String, String> entry; // violation: Use an import instead of fully qualified name 'java.util.Map.Entry'.
}
// === end ===

// === case: static_import_member_type_on_demand_itself_beside_readable_static_on_demand_lacking_name_strips ===
// imports: static java.lang.Math.*
// imports: static java.util.Map.*
class InputPreferImportStaticImportMemberTypeOnDemandItselfBesideReadableStaticOnDemandLackingNameStripsSliceViolation {
	java.util.Map.Entry<String, String> entry; // violation: Use an import instead of fully qualified name 'java.util.Map.Entry'.
	Object order = java.util.Map.Entry.comparingByKey(); // violation: Use an import instead of fully qualified name 'java.util.Map.Entry'.
}
// === end ===

// === case: static_import_member_type_on_demand_itself_beside_static_on_demand_holding_same_type_strips ===
// imports: static java.util.AbstractMap.*
// imports: static java.util.Map.*
class InputPreferImportStaticImportMemberTypeOnDemandItselfBesideStaticOnDemandHoldingSameTypeStripsSliceViolation {
	java.util.Map.Entry<String, String> entry; // violation: Use an import instead of fully qualified name 'java.util.Map.Entry'.
}
// === end ===

// === case: static_import_member_type_on_demand_itself_beside_unreadable_static_on_demand_warns ===
// imports: static com.unreadable.Consts.*
// imports: static java.util.Map.*
class InputPreferImportStaticImportMemberTypeOnDemandItselfBesideUnreadableStaticOnDemandWarnsSliceViolation {
	java.util.Map.Entry<String, String> entry; // violation (warning): Consider an import instead of fully qualified name 'java.util.Map.Entry'; a class this file cannot read may give the short name another meaning.
	Object order = java.util.Map.Entry.comparingByKey(); // violation (warning): Consider an import instead of fully qualified name 'java.util.Map.Entry'; a class this file cannot read may give the short name another meaning.
	Object type = java.util.Map.Entry.class; // violation (warning): Consider an import instead of fully qualified name 'java.util.Map.Entry'; a class this file cannot read may give the short name another meaning.
}
// === end ===

// === case: static_import_member_type_on_demand_itself_call_strips ===
// imports: static java.util.Map.*
class InputPreferImportStaticImportMemberTypeOnDemandItselfCallStripsSliceViolation {
	Object order = java.util.Map.Entry.comparingByKey(); // violation: Use an import instead of fully qualified name 'java.util.Map.Entry'.
}
// === end ===

// === case: static_import_member_type_on_demand_itself_strips ===
// imports: static java.util.Map.*
class InputPreferImportStaticImportMemberTypeOnDemandItselfStripsSliceViolation {
	java.util.Map.Entry<String, String> entry; // violation: Use an import instead of fully qualified name 'java.util.Map.Entry'.
}
// === end ===

// === case: static_import_member_type_on_demand_unknown_warns ===
// imports: static com.unknown.Missing.*
class InputPreferImportStaticImportMemberTypeOnDemandUnknownWarnsSliceViolation {
	java.lang.Double field; // violation (warning): Consider an import instead of fully qualified name 'java.lang.Double'; a class this file cannot read may give the short name another meaning.

	Object classLiteral() {
		return java.lang.Double.class; // violation (warning): Consider an import instead of fully qualified name 'java.lang.Double'; a class this file cannot read may give the short name another meaning.
	}
}
// === end ===

// === case: static_import_member_type_same_file_owner_single_unknown_warns ===
// package: com.etk2000.checkstyle.inputs.preferimport
// imports: static com.etk2000.checkstyle.inputs.preferimport.InputPreferImportStaticImportMemberTypeSameFileOwnerSingleUnknownWarnsSliceViolation.Holder.Double
class InputPreferImportStaticImportMemberTypeSameFileOwnerSingleUnknownWarnsSliceViolation {
	static class Holder extends MissingSupertype {}

	java.lang.Double field; // violation (warning): Consider an import instead of fully qualified name 'java.lang.Double'; a class this file cannot read may give the short name another meaning.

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

// === case: static_import_member_type_same_file_owner_unknown_warns ===
// package: com.etk2000.checkstyle.inputs.preferimport
// imports: static com.etk2000.checkstyle.inputs.preferimport.InputPreferImportStaticImportMemberTypeSameFileOwnerUnknownWarnsSliceViolation.Holder.*
class InputPreferImportStaticImportMemberTypeSameFileOwnerUnknownWarnsSliceViolation {
	static class Holder extends MissingSupertype {}

	java.lang.Double field; // violation (warning): Consider an import instead of fully qualified name 'java.lang.Double'; a class this file cannot read may give the short name another meaning.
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

// === case: static_import_member_type_same_package_single_unknown_warns ===
// package: com.etk2000.checkstyle.testhelpers
// imports: static com.unknown.Missing.ClasspathScopeBase
class InputPreferImportStaticImportMemberTypeSamePackageSingleUnknownWarnsSliceViolation {
	com.etk2000.checkstyle.testhelpers.ClasspathScopeBase base; // violation (warning): Consider an import instead of fully qualified name 'com.etk2000.checkstyle.testhelpers.ClasspathScopeBase'; a class this file cannot read may give the short name another meaning.

	Object used() {
		return ClasspathScopeBase;
	}
}
// === end ===

// === case: static_import_member_type_single_itself_strips ===
// imports: static java.util.Map.Entry
class InputPreferImportStaticImportMemberTypeSingleItselfStripsSliceViolation {
	java.util.Map.Entry<String, String> entry; // violation: Use an import instead of fully qualified name 'java.util.Map.Entry'.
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

// === case: static_import_member_type_single_unknown_warns ===
// imports: static com.unknown.Shapes.Double
class InputPreferImportStaticImportMemberTypeSingleUnknownWarnsSliceViolation {
	java.lang.Double field; // violation (warning): Consider an import instead of fully qualified name 'java.lang.Double'; a class this file cannot read may give the short name another meaning.

	Object used() {
		return Double;
	}
}
// === end ===