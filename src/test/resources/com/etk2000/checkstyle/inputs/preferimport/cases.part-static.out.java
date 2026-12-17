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

// === case: static_import_member_type_on_demand_bound_beside_strip ===
// imports: static java.awt.geom.Point2D.*
class InputPreferImportStaticImportMemberTypeOnDemandBoundBesideStripSliceViolation {
	java.lang.Double bound;
	Long stripped;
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

// === case: static_import_member_type_on_demand_itself_before_unreadable_static_on_demand_warns ===
// imports: static java.util.Map.*
// imports: static org.unreadable.Consts.*
class InputPreferImportStaticImportMemberTypeOnDemandItselfBeforeUnreadableStaticOnDemandWarnsSliceViolation {
	java.util.Map.Entry<String, String> entry;
}
// === end ===

// === case: static_import_member_type_on_demand_itself_beside_foreign_type_on_demand_warns ===
// imports: com.other.*
// imports: static java.util.Map.*
class InputPreferImportStaticImportMemberTypeOnDemandItselfBesideForeignTypeOnDemandWarnsSliceViolation {
	java.util.Map.Entry<String, String> entry;
	Object order = java.util.Map.Entry.comparingByKey();
}
// === end ===

// === case: static_import_member_type_on_demand_itself_beside_jdk_class_bringing_same_type_strips ===
// imports: java.util.HashMap.*
// imports: static java.util.Map.*
class InputPreferImportStaticImportMemberTypeOnDemandItselfBesideJdkClassBringingSameTypeStripsSliceViolation {
	Entry<String, String> entry;
}
// === end ===

// === case: static_import_member_type_on_demand_itself_beside_jdk_class_holding_name_warns ===
// imports: java.security.KeyStore.*
// imports: static java.util.Map.*
class InputPreferImportStaticImportMemberTypeOnDemandItselfBesideJdkClassHoldingNameWarnsSliceViolation {
	java.util.Map.Entry<String, String> entry;
	Object order = java.util.Map.Entry.comparingByKey();
}
// === end ===

// === case: static_import_member_type_on_demand_itself_beside_jdk_package_holding_name_warns ===
// imports: java.lang.reflect.*
// imports: static java.net.Proxy.*
class InputPreferImportStaticImportMemberTypeOnDemandItselfBesideJdkPackageHoldingNameWarnsSliceViolation {
	java.net.Proxy.Type type;
}
// === end ===

// === case: static_import_member_type_on_demand_itself_beside_jdk_package_lacking_name_strips ===
// imports: java.io.*
// imports: static java.util.Map.*
class InputPreferImportStaticImportMemberTypeOnDemandItselfBesideJdkPackageLackingNameStripsSliceViolation {
	Entry<String, String> entry;
}
// === end ===

// === case: static_import_member_type_on_demand_itself_beside_readable_static_on_demand_lacking_name_strips ===
// imports: static java.lang.Math.*
// imports: static java.util.Map.*
class InputPreferImportStaticImportMemberTypeOnDemandItselfBesideReadableStaticOnDemandLackingNameStripsSliceViolation {
	Entry<String, String> entry;
	Object order = Entry.comparingByKey();
}
// === end ===

// === case: static_import_member_type_on_demand_itself_beside_static_on_demand_holding_same_type_strips ===
// imports: static java.util.AbstractMap.*
// imports: static java.util.Map.*
class InputPreferImportStaticImportMemberTypeOnDemandItselfBesideStaticOnDemandHoldingSameTypeStripsSliceViolation {
	Entry<String, String> entry;
}
// === end ===

// === case: static_import_member_type_on_demand_itself_beside_unreadable_static_on_demand_warns ===
// imports: static com.unreadable.Consts.*
// imports: static java.util.Map.*
class InputPreferImportStaticImportMemberTypeOnDemandItselfBesideUnreadableStaticOnDemandWarnsSliceViolation {
	java.util.Map.Entry<String, String> entry;
	Object order = java.util.Map.Entry.comparingByKey();
	Object type = java.util.Map.Entry.class;
}
// === end ===

// === case: static_import_member_type_on_demand_itself_call_strips ===
// imports: static java.util.Map.*
class InputPreferImportStaticImportMemberTypeOnDemandItselfCallStripsSliceViolation {
	Object order = Entry.comparingByKey();
}
// === end ===

// === case: static_import_member_type_on_demand_itself_strips ===
// imports: static java.util.Map.*
class InputPreferImportStaticImportMemberTypeOnDemandItselfStripsSliceViolation {
	Entry<String, String> entry;
}
// === end ===

// === case: static_import_member_type_on_demand_unknown_warns ===
// imports: static com.unknown.Missing.*
class InputPreferImportStaticImportMemberTypeOnDemandUnknownWarnsSliceViolation {
	java.lang.Double field;

	Object classLiteral() {
		return java.lang.Double.class;
	}
}
// === end ===

// === case: static_import_member_type_same_file_owner_single_unknown_warns ===
// package: com.etk2000.checkstyle.inputs.preferimport
// imports: static com.etk2000.checkstyle.inputs.preferimport.InputPreferImportStaticImportMemberTypeSameFileOwnerSingleUnknownWarnsSliceViolation.Holder.Double
class InputPreferImportStaticImportMemberTypeSameFileOwnerSingleUnknownWarnsSliceViolation {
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

// === case: static_import_member_type_same_file_owner_unknown_warns ===
// package: com.etk2000.checkstyle.inputs.preferimport
// imports: static com.etk2000.checkstyle.inputs.preferimport.InputPreferImportStaticImportMemberTypeSameFileOwnerUnknownWarnsSliceViolation.Holder.*
class InputPreferImportStaticImportMemberTypeSameFileOwnerUnknownWarnsSliceViolation {
	static class Holder extends MissingSupertype {}

	java.lang.Double field;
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

// === case: static_import_member_type_same_package_single_unknown_warns ===
// package: com.etk2000.checkstyle.testhelpers
// imports: static com.unknown.Missing.ClasspathScopeBase
class InputPreferImportStaticImportMemberTypeSamePackageSingleUnknownWarnsSliceViolation {
	com.etk2000.checkstyle.testhelpers.ClasspathScopeBase base;

	Object used() {
		return ClasspathScopeBase;
	}
}
// === end ===

// === case: static_import_member_type_single_itself_strips ===
// imports: static java.util.Map.Entry
class InputPreferImportStaticImportMemberTypeSingleItselfStripsSliceViolation {
	Entry<String, String> entry;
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

// === case: static_import_member_type_single_unknown_warns ===
// imports: static com.unknown.Shapes.Double
class InputPreferImportStaticImportMemberTypeSingleUnknownWarnsSliceViolation {
	java.lang.Double field;

	Object used() {
		return Double;
	}
}
// === end ===