package com.etk2000.checkstyle.inputs.preferimport;

// === case: add_import_for_each_header ===
// imports: java.util.Map
class InputPreferImportAddImportForEachHeaderSliceViolation {
	void each(Map<String, String> map) {
		for (java.util.Map.Entry<String, String> entry : map.entrySet()) // violation: Use an import instead of fully qualified name 'java.util.Map.Entry'.
			use(entry);
	}
}
// === end ===

// === case: annotated_first_segment_fqn_strips ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// imports: java.util.Map
class InputPreferImportAnnotatedFirstSegmentFqnStripsSliceViolation {
	@Target(ElementType.FIELD)
	@interface Ann {}

	@Ann
	java.util.Map field; // violation: Use an import instead of fully qualified name 'java.util.Map'.
}
// === end ===

// === case: annotated_first_segment_unimported_fqn_adds_import ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
class InputPreferImportAnnotatedFirstSegmentUnimportedFqnAddsImportSliceViolation {
	@Target(ElementType.FIELD)
	@interface Ann {}

	@Ann
	com.foo.Outer.Inner field; // violation: Use an import instead of fully qualified name 'com.foo.Outer.Inner'.
}
// === end ===

// === case: annotated_last_segment_unimported_fqn_adds_import ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
class InputPreferImportAnnotatedLastSegmentUnimportedFqnAddsImportSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	void accept(com.foo.@Ann Outer field) {} // violation: Use an import instead of fully qualified name 'com.foo.Outer'.
}
// === end ===

// === case: annotated_middle_segment_imported_fqn_skip ===
// imports: com.foo.Outer.Inner
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// skip-reason: cannot shorten the name: a type annotation sits on an enclosing segment, which the short name would drop
class InputPreferImportAnnotatedMiddleSegmentImportedFqnSkipSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	com.foo.@Ann Outer.Inner field; // violation: Use an import instead of fully qualified name 'com.foo.Outer.Inner'.

	Inner unwrap() {
		return field;
	}
}
// === end ===

// === case: annotated_middle_segment_owner_imported_fqn_skip ===
// imports: com.foo.Outer
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// skip-reason: cannot shorten the name: a type annotation sits on an enclosing segment, which the short name would drop
class InputPreferImportAnnotatedMiddleSegmentOwnerImportedFqnSkipSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	com.foo.@Ann Outer.Inner field; // violation: Use an import instead of fully qualified name 'com.foo.Outer.Inner'.
}
// === end ===

// === case: annotated_segment_new_fqn_adds_import ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
class InputPreferImportAnnotatedSegmentNewFqnAddsImportSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	Object field = new java.util.@Ann ArrayList<String>(); // violation: Use an import instead of fully qualified name 'java.util.ArrayList'.
}
// === end ===

// === case: annotated_type_arg_fqn_strips ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// imports: java.util.List
// imports: java.util.Map
class InputPreferImportAnnotatedTypeArgFqnSkipSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	List<java.util.@Ann Map> field; // violation: Use an import instead of fully qualified name 'java.util.Map'.
}
// === end ===

// === case: annotation_arg_fqn ===
class InputPreferImportAnnotationArgFqnSliceViolation {
	@interface Cap {
		int value();
	}

	@Cap(java.lang.Integer.MAX_VALUE) // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
	void m() {}
}
// === end ===

// === case: annotation_at_wrapped_before_name_strips ===
class InputPreferImportAnnotationAtWrappedBeforeNameSliceViolation {
	@ // violation: Use an import instead of fully qualified name 'java.lang.Deprecated'.
	java.lang.Deprecated
	void m() {}
}
// === end ===

// === case: annotation_comment_naming_type_kept ===
class InputPreferImportAnnotationCommentNamingTypeKeptSliceViolation {
	@/* see java.lang.Override */ java.lang.Deprecated // violation: Use an import instead of fully qualified name 'java.lang.Deprecated'.
	void m() {}
}
// === end ===

// === case: annotation_fqn ===
@java.lang.SuppressWarnings("unused") // violation: Use an import instead of fully qualified name 'java.lang.SuppressWarnings'.
class InputPreferImportAnnotationFqnSliceViolation {}
// === end ===

// === case: annotation_fqn_wildcard ===
// imports: java.util.*
@java.lang.SuppressWarnings("unused") // violation: Use an import instead of fully qualified name 'java.lang.SuppressWarnings'.
class InputPreferImportAnnotationFqnWildcardSliceViolation {}
// === end ===

// === case: array_of_generic_type_arg ===
// imports: java.util.List
// imports: java.util.Map
class InputPreferImportArrayOfGenericTypeArgSliceViolation {
	List<java.util.Map>[] field; // violation: Use an import instead of fully qualified name 'java.util.Map'.
}
// === end ===

// === case: block_comment_package_masked ===
class InputPreferImportBlockCommentPackageMaskedSliceViolation {
	/*
package com.etk2000.checkstyle.gradle.fix;
	*/
	com.etk2000.checkstyle.gradle.fix.PreferImportFixer fixer; // violation: Use an import instead of fully qualified name 'com.etk2000.checkstyle.gradle.fix.PreferImportFixer'.
}
// === end ===

// === case: block_comment_wildcard_java_lang_strips ===
class InputPreferImportBlockCommentWildcardJavaLangStripsSliceViolation {
	/*
import foo.*;
	*/
	java.lang.Runnable task; // violation: Use an import instead of fully qualified name 'java.lang.Runnable'.
}
// === end ===

// === case: cast ===
// imports: java.util.List
class InputPreferImportCastSliceViolation {
	void m(Object obj) {
		System.out.println((java.util.List<?>) obj); // violation: Use an import instead of fully qualified name 'java.util.List'.
	}
}
// === end ===

// === case: cast_type_arg ===
// imports: java.util.List
// imports: java.util.Map
class InputPreferImportCastTypeArgSliceViolation {
	void m(Object obj) {
		System.out.println((java.util.List<java.util.Map>) obj); // violation: Use an import instead of fully qualified name 'java.util.List'. // violation: Use an import instead of fully qualified name 'java.util.Map'.
	}
}
// === end ===

// === case: class_literal_fqn ===
// imports: java.util.List
class InputPreferImportClassLiteralFqnSliceViolation {
	Class<?> type() {
		return java.util.List.class; // violation: Use an import instead of fully qualified name 'java.util.List'.
	}
}
// === end ===

// === case: comment_after_dot_same_line_outer_only_import_adds_import ===
// imports: java.util.Map
class InputPreferImportCommentAfterDotSameLineSliceViolation {
	java.util.Map./* owner */Entry<String, String> entry; // violation: Use an import instead of fully qualified name 'java.util.Map.Entry'.
	Map<String, String> map;
}
// === end ===

// === case: extends_fqn ===
// imports: java.util.ArrayList
class InputPreferImportExtendsFqnSliceViolation
		extends java.util.ArrayList<String> {} // violation: Use an import instead of fully qualified name 'java.util.ArrayList'.
// === end ===

// === case: field_type ===
// imports: java.util.Map
class InputPreferImportFieldTypeSliceViolation {
	java.util.Map<String, Integer> field; // violation: Use an import instead of fully qualified name 'java.util.Map'.
}
// === end ===

// === case: generic_type_arg ===
// imports: java.util.List
// imports: java.util.Map
class InputPreferImportGenericTypeArgSliceViolation {
	List<java.util.Map<String, Integer>> field; // violation: Use an import instead of fully qualified name 'java.util.Map'.
}
// === end ===

// === case: implements_fqn ===
// imports: java.io.Serializable
class InputPreferImportImplementsFqnSliceViolation
		implements java.io.Serializable {} // violation: Use an import instead of fully qualified name 'java.io.Serializable'.
// === end ===

// === case: implements_two_fqns_one_clause ===
// imports: java.io.Serializable
abstract class InputPreferImportImplementsTwoFqnsOneClauseSliceViolation implements java.io.Serializable, java.lang.Runnable {} // violation: Use an import instead of fully qualified name 'java.io.Serializable'. // violation: Use an import instead of fully qualified name 'java.lang.Runnable'.
// === end ===

// === case: instanceof_fqn ===
// imports: java.util.List
class InputPreferImportInstanceofSliceViolation {
	void m(Object obj) {
		if (obj instanceof java.util.List) // violation: Use an import instead of fully qualified name 'java.util.List'.
			System.out.println(obj);
	}
}
// === end ===

// === case: interface_extends_two_fqns ===
// imports: java.io.Serializable
interface InputPreferImportInterfaceExtendsTwoFqnsSliceViolation extends java.io.Serializable, java.lang.Runnable {} // violation: Use an import instead of fully qualified name 'java.io.Serializable'. // violation: Use an import instead of fully qualified name 'java.lang.Runnable'.
// === end ===

// === case: java_lang_subpackage_imported_strips ===
// imports: java.lang.invoke.MethodHandle
class InputPreferImportJavaLangSubpackageImportedStripsSliceViolation {
	java.lang.invoke.MethodHandle handle; // violation: Use an import instead of fully qualified name 'java.lang.invoke.MethodHandle'.
}
// === end ===

// === case: java_lang_type ===
class InputPreferImportJavaLangTypeSliceViolation {
	java.lang.Runnable task; // violation: Use an import instead of fully qualified name 'java.lang.Runnable'.
}
// === end ===

// === case: leading_comment_line_java_lang_strips ===
// leading comment before any declaration
class InputPreferImportLeadingCommentLineJavaLangStripsSliceViolation {
	java.lang.Runnable task; // violation: Use an import instead of fully qualified name 'java.lang.Runnable'.
}
// === end ===

// === case: local_var_type ===
// imports: java.util.List
class InputPreferImportLocalVarTypeSliceViolation {
	void m() {
		final java.util.List<String> local = null; // violation: Use an import instead of fully qualified name 'java.util.List'.
		System.out.println(local);
	}
}
// === end ===

// === case: mask_no_leak_next_line_wildcard ===
/*
comment
*/
// imports: foo.*
class InputPreferImportMaskNoLeakNextLineWildcardSliceViolation {
	java.lang.Runnable task; // violation (warning): Consider an import instead of fully qualified name 'java.lang.Runnable'; a class this file cannot read may give the short name another meaning.
}
// === end ===

// === case: method_call_witness_type_arg ===
// imports: java.util.Map
class InputPreferImportMethodCallWitnessTypeArgSliceViolation {
	<T> T pick() {
		return null;
	}

	void useWitness() {
		this.<java.util.Map>pick(); // violation: Use an import instead of fully qualified name 'java.util.Map'.
	}
}
// === end ===

// === case: method_param_type ===
// imports: java.util.Set
class InputPreferImportMethodParamTypeSliceViolation {
	void m(java.util.Set<Integer> param) { // violation: Use an import instead of fully qualified name 'java.util.Set'.
		System.out.println(param);
	}
}
// === end ===

// === case: method_ref_fqn ===
class InputPreferImportMethodRefFqnSliceViolation {
	Runnable r = java.lang.Thread::yield; // violation: Use an import instead of fully qualified name 'java.lang.Thread'.
}
// === end ===

// === case: method_ref_witness_type_arg ===
// imports: java.util.ArrayList
// imports: java.util.Map
// imports: java.util.function.Supplier
class InputPreferImportMethodRefWitnessTypeArgSliceViolation {
	Supplier<ArrayList<Map>> ref = ArrayList::<java.util.Map>new; // violation: Use an import instead of fully qualified name 'java.util.Map'.
}
// === end ===

// === case: method_return_type ===
// imports: java.util.List
class InputPreferImportMethodReturnTypeSliceViolation {
	java.util.List<String> m() { // violation: Use an import instead of fully qualified name 'java.util.List'.
		return null;
	}
}
// === end ===

// === case: mixed_fqn_and_nested ===
// imports: java.util.Map
class InputPreferImportMixedFqnAndNestedSliceViolation {
	Map.Entry nestedFirst() { // violation (warning): Consider importing the nested type 'Entry' instead of qualifying it through 'Map'.
		return null;
	}

	java.util.List<String> qualifiedSecond() { // violation: Use an import instead of fully qualified name 'java.util.List'.
		return null;
	}
}
// === end ===

// === case: nested_annotation_warns ===
// imports: java.util.Map
@Map.Entry // violation (warning): Consider importing the nested type 'Entry' instead of qualifying it through 'Map'.
class InputPreferImportNestedAnnotationSliceViolation {}
// === end ===

// === case: nested_extends_warns ===
// imports: java.util.Map
class InputPreferImportNestedExtendsSliceViolation
		extends Map.Entry {} // violation (warning): Consider importing the nested type 'Entry' instead of qualifying it through 'Map'.
// === end ===

// === case: nested_generic ===
// imports: java.util.List
// imports: java.util.Map
class InputPreferImportNestedGenericSliceViolation {
	java.util.List<java.util.Map<String, Integer>> nested() { // violation: Use an import instead of fully qualified name 'java.util.List'. // violation: Use an import instead of fully qualified name 'java.util.Map'.
		return null;
	}
}
// === end ===

// === case: nested_implements_warns ===
// imports: java.util.Map
class InputPreferImportNestedImplementsSliceViolation
		implements Map.Entry {} // violation (warning): Consider importing the nested type 'Entry' instead of qualifying it through 'Map'.
// === end ===

// === case: nested_java_lang_warns ===
class InputPreferImportNestedJavaLangSliceViolation {
	Thread.State state; // violation (warning): Consider importing the nested type 'State' instead of qualifying it through 'Thread'.
}
// === end ===

// === case: nested_new_warns ===
// imports: java.util.Map
class InputPreferImportNestedNewSliceViolation {
	void m() {
		final var e = new Map.Entry(); // violation (warning): Consider importing the nested type 'Entry' instead of qualifying it through 'Map'.
		System.out.println(e);
	}
}
// === end ===

// === case: nested_same_file_decl_kinds ===
@interface NdkAnnRoot {
	class N {}
}

class NdkClassRoot {
	class N {}
}

enum NdkEnumRoot {
	VALUE;

	class N {}
}

interface NdkIfaceRoot {
	class N {}
}

record NdkRecRoot() {
	class N {}
}

class InputPreferImportNestedSameFileDeclKindsSliceViolation {
	NdkAnnRoot.N annotationRoot; // violation (warning): Consider importing the nested type 'N' instead of qualifying it through 'NdkAnnRoot'.
	NdkClassRoot.N classRoot; // violation (warning): Consider importing the nested type 'N' instead of qualifying it through 'NdkClassRoot'.
	NdkEnumRoot.N enumRoot; // violation (warning): Consider importing the nested type 'N' instead of qualifying it through 'NdkEnumRoot'.
	NdkIfaceRoot.N interfaceRoot; // violation (warning): Consider importing the nested type 'N' instead of qualifying it through 'NdkIfaceRoot'.
	NdkRecRoot.N recordRoot; // violation (warning): Consider importing the nested type 'N' instead of qualifying it through 'NdkRecRoot'.
}
// === end ===

// === case: nested_single_import_warns ===
// imports: java.util.Map
class InputPreferImportNestedSingleImportSliceViolation {
	Map.Entry<String, Integer> entry; // violation (warning): Consider importing the nested type 'Entry' instead of qualifying it through 'Map'.
}
// === end ===

// === case: nested_three_segment_warns ===
class InputPreferImportNestedThreeSegmentOuter {
	static class Mid {
		static class Leaf {}
	}
}

class InputPreferImportNestedThreeSegmentSliceViolation {
	InputPreferImportNestedThreeSegmentOuter.Mid.Leaf field; // violation (warning): Consider importing the nested type 'Leaf' instead of qualifying it through 'InputPreferImportNestedThreeSegmentOuter.Mid'.
}
// === end ===

// === case: nested_throws_warns ===
// imports: java.util.Map
class InputPreferImportNestedThrowsSliceViolation {
	void m() throws Map.Entry {} // violation (warning): Consider importing the nested type 'Entry' instead of qualifying it through 'Map'.
}
// === end ===

// === case: nested_type_arg_warns ===
// imports: java.util.List
// imports: java.util.Map
class InputPreferImportNestedTypeArgSliceViolation {
	List<Map.Entry> field; // violation (warning): Consider importing the nested type 'Entry' instead of qualifying it through 'Map'.
}
// === end ===

// === case: nested_type_exact ===
// imports: java.util.Map
// imports: java.util.Map.Entry
class InputPreferImportNestedTypeExactSliceViolation {
	java.util.Map.Entry<String, Integer> entry; // violation: Use an import instead of fully qualified name 'java.util.Map.Entry'.
}
// === end ===

// === case: nested_type_prefix ===
// imports: java.util.Map
class InputPreferImportNestedTypePrefixSliceViolation {
	java.util.Map.Entry<String, Integer> entry; // violation: Use an import instead of fully qualified name 'java.util.Map.Entry'.
}
// === end ===

// === case: nested_wildcard_bound_warns ===
// imports: java.util.List
// imports: java.util.Map
class InputPreferImportNestedWildcardBoundSliceViolation {
	List<? extends Map.Entry> field; // violation (warning): Consider importing the nested type 'Entry' instead of qualifying it through 'Map'.
}
// === end ===

// === case: nested_wildcard_import_warns ===
// imports: java.util.*
class InputPreferImportNestedWildcardImportSliceViolation {
	Map.Entry<String, Integer> entry; // violation (warning): Consider importing the nested type 'Entry' instead of qualifying it through 'Map'.
}
// === end ===

// === case: nested_wildcard_no_bind ===
// imports: java.io.*
class InputPreferImportNestedWildcardNoBindSliceViolation {
	Map.Entry<String, Integer> entry; // violation (warning): Consider an import instead of fully qualified name 'Map.Entry'; a class this file cannot read may give the short name another meaning.
}
// === end ===

// === case: new_comment_naming_imported_type_kept ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferImportNewCommentNamingImportedTypeKeptSliceViolation {
	void m(List<String> other) {
		final var list = new /* was java.util.List */ java.util.ArrayList<String>(); // violation: Use an import instead of fully qualified name 'java.util.ArrayList'.
		System.out.println(list.equals(other));
	}
}
// === end ===

// === case: new_expression ===
// imports: java.util.ArrayList
class InputPreferImportNewExpressionSliceViolation {
	void m() {
		final var list = new java.util.ArrayList<String>(); // violation: Use an import instead of fully qualified name 'java.util.ArrayList'.
		System.out.println(list);
	}
}
// === end ===

// === case: new_expression_nested_type_arg ===
// imports: java.util.ArrayList
// imports: java.util.Map
class InputPreferImportNewExpressionNestedTypeArgSliceViolation {
	void m() {
		new ArrayList<java.util.Map.Entry>(); // violation: Use an import instead of fully qualified name 'java.util.Map.Entry'.
	}
}
// === end ===

// === case: new_expression_type_arg ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferImportNewExpressionTypeArgSliceViolation {
	void m() {
		new ArrayList<java.util.List>(); // violation: Use an import instead of fully qualified name 'java.util.List'.
	}
}
// === end ===

// === case: new_expression_type_arg_offclasspath ===
// imports: java.util.ArrayList
class InputPreferImportNewExpressionTypeArgOffclasspathSliceViolation {
	void m() {
		new ArrayList<com.foo.Unknown>(); // violation: Use an import instead of fully qualified name 'com.foo.Unknown'.
	}
}
// === end ===

// === case: new_keyword_wrapped_before_name_strips ===
// imports: java.util.ArrayList
class InputPreferImportNewKeywordWrappedBeforeNameSliceViolation {
	void m() {
		final var list = new // violation: Use an import instead of fully qualified name 'java.util.ArrayList'.
			java.util.ArrayList<String>();
		System.out.println(list);
	}
}
// === end ===

// === case: real_wildcard_blocks_java_lang ===
// imports: foo.*
class InputPreferImportRealWildcardBlocksJavaLangSliceViolation {
	java.lang.Runnable task; // violation (warning): Consider an import instead of fully qualified name 'java.lang.Runnable'; a class this file cannot read may give the short name another meaning.
}
// === end ===

// === case: reflection_dependency_strip ===
// package: com.etk2000.checkstyle.gradle.fix
class InputPreferImportReflectionDependencyStripSliceViolation {
	com.etk2000.checkstyle.gradle.fix.PreferImportFixer fixer; // violation: Use an import instead of fully qualified name 'com.etk2000.checkstyle.gradle.fix.PreferImportFixer'.
}
// === end ===

// === case: reflection_dependency_strip_block_comment ===
// package: com.etk2000.checkstyle.gradle.fix
class InputPreferImportReflectionDependencyStripBlockCommentSliceViolation {
	/*
import some.other.PreferImportFixer;
	*/
	com.etk2000.checkstyle.gradle.fix.PreferImportFixer fixer; // violation: Use an import instead of fully qualified name 'com.etk2000.checkstyle.gradle.fix.PreferImportFixer'.
}
// === end ===

// === case: reflection_dependency_strip_text_block ===
// package: com.etk2000.checkstyle.gradle.fix
class InputPreferImportReflectionDependencyStripTextBlockSliceViolation {
	com.etk2000.checkstyle.gradle.fix.PreferImportFixer fixer; // violation: Use an import instead of fully qualified name 'com.etk2000.checkstyle.gradle.fix.PreferImportFixer'.
	String doc = """
import some.other.PreferImportFixer;
""";
}
// === end ===

// === case: static_field_two_member_segments_strips ===
// imports: java.util.concurrent.TimeUnit
class InputPreferImportStaticFieldTwoMemberSegmentsStripsSliceViolation {
	Object unit = java.util.concurrent.TimeUnit.SECONDS.MINUTES; // violation: Use an import instead of fully qualified name 'java.util.concurrent.TimeUnit'.
}
// === end ===

// === case: supplementary_char_before_name_strips ===
// imports: java.util.ArrayList
class InputPreferImportSupplementaryCharBeforeNameStripsSliceViolation {
	Object m(boolean flag) {
		return flag ? "𠀀-as-literal-char" : new java.util.ArrayList<String>(); // violation: Use an import instead of fully qualified name 'java.util.ArrayList'.
	}
}
// === end ===

// === case: text_block_package_masked ===
class InputPreferImportTextBlockPackageMaskedSliceViolation {
	com.etk2000.checkstyle.gradle.fix.PreferImportFixer fixer; // violation: Use an import instead of fully qualified name 'com.etk2000.checkstyle.gradle.fix.PreferImportFixer'.
	String s = """
package com.etk2000.checkstyle.gradle.fix;
""";
}
// === end ===

// === case: text_block_wildcard_java_lang_strips ===
class InputPreferImportTextBlockWildcardJavaLangStripsSliceViolation {
	java.lang.Runnable task; // violation: Use an import instead of fully qualified name 'java.lang.Runnable'.
	String s = """
import foo.*;
""";
}
// === end ===

// === case: throws_fqn ===
// imports: java.io.IOException
class InputPreferImportThrowsSliceViolation {
	void m() throws java.io.IOException {} // violation: Use an import instead of fully qualified name 'java.io.IOException'.
}
// === end ===

// === case: throws_two_fqns_one_clause ===
// imports: java.io.IOException
class InputPreferImportThrowsTwoFqnsOneClauseSliceViolation {
	void m() throws java.io.IOException, java.lang.InterruptedException {} // violation: Use an import instead of fully qualified name 'java.io.IOException'. // violation: Use an import instead of fully qualified name 'java.lang.InterruptedException'.
}
// === end ===

// === case: trailing_dot_wrap_comment_after_dot_outer_only_import_adds_import ===
// imports: java.util.Map
class InputPreferImportTrailingDotWrapCommentAfterDotSliceViolation {
	java.util.Map. // owner // violation: Use an import instead of fully qualified name 'java.util.Map.Entry'.
		Entry<String, String> entry;
}
// === end ===

// === case: trailing_dot_wrap_field_access_strips ===
class InputPreferImportTrailingDotWrapFieldAccessSliceViolation {
	int max() {
		return java.lang.Integer. // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
			MAX_VALUE;
	}
}
// === end ===

// === case: trailing_dot_wrap_outer_only_import_adds_import ===
// imports: java.util.Map
class InputPreferImportTrailingDotWrapImportedNestedSliceViolation {
	java.util.Map. // violation: Use an import instead of fully qualified name 'java.util.Map.Entry'.
		Entry<String, String> entry;
	Map<String, String> map;
}
// === end ===

// === case: trailing_dot_wrap_reported_on_continuation_adds_import ===
class InputPreferImportTrailingDotWrapReportedOnContinuationSliceViolation {
	com.foo.
		java.lang.Strang text; // violation: Use an import instead of fully qualified name 'com.foo.java.lang.Strang'.
}
// === end ===

// === case: trailing_dot_wrap_type_witness_strips ===
// imports: java.util.Collections
class InputPreferImportTrailingDotWrapTypeWitnessSliceViolation {
	Object empty() {
		return java.util.Collections. // violation: Use an import instead of fully qualified name 'java.util.Collections'.
			<String>emptyList();
	}
}
// === end ===

// === case: type_arg_two_fqns_one_line ===
// imports: java.util.List
// imports: java.util.Map
// imports: java.util.Set
class InputPreferImportTypeArgTwoFqnsOneLineSliceViolation {
	Map<java.util.List, java.util.Set> field; // violation: Use an import instead of fully qualified name 'java.util.List'. // violation: Use an import instead of fully qualified name 'java.util.Set'.
}
// === end ===

// === case: whitespace_split_unimported_adds_import ===
class InputPreferImportWhitespaceSplitSliceViolation {
	java . util . List field; // violation: Use an import instead of fully qualified name 'java.util.List'.
}
// === end ===

// === case: wildcard_lower_bound_type_arg ===
// imports: java.util.List
// imports: java.util.Set
class InputPreferImportWildcardLowerBoundTypeArgSliceViolation {
	List<? super java.util.Set> field; // violation: Use an import instead of fully qualified name 'java.util.Set'.
}
// === end ===

// === case: wildcard_only ===
// imports: java.util.*
class InputPreferImportWildcardOnlySliceViolation {
	java.util.Map<String, Integer> field; // violation: Use an import instead of fully qualified name 'java.util.Map'.
}
// === end ===

// === case: wildcard_upper_bound_type_arg ===
// imports: java.util.List
// imports: java.util.Map
class InputPreferImportWildcardUpperBoundTypeArgSliceViolation {
	List<? extends java.util.Map> field; // violation: Use an import instead of fully qualified name 'java.util.Map'.
}
// === end ===