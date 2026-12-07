package com.etk2000.checkstyle.inputs.preferimport;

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

// === case: annotated_first_segment_unimported_fqn_skip ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// skip-reason: cannot shorten the name: no single-type import, same-package type, or java.lang type binds the short name (adding an import is the general PreferImport fixer's job)
class InputPreferImportAnnotatedFirstSegmentUnimportedFqnSkipSliceViolation {
	@Target(ElementType.FIELD)
	@interface Ann {}

	@Ann
	com.foo.Outer.Inner field; // violation: Use an import instead of fully qualified name 'com.foo.Outer.Inner'.
}
// === end ===

// === case: annotated_last_segment_unimported_fqn_skip ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// skip-reason: cannot shorten the name: the qualified name is not contiguous at the violation column (comments, unusual whitespace, or a type annotation split the dotted run)
class InputPreferImportAnnotatedLastSegmentUnimportedFqnSkipSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	com.foo.@Ann Outer field; // violation: Use an import instead of fully qualified name 'com.foo.Outer'.
}
// === end ===

// === case: annotated_middle_segment_imported_fqn_skip ===
// imports: com.foo.Outer.Inner
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// skip-reason: cannot shorten the name: the qualified name is not contiguous at the violation column (comments, unusual whitespace, or a type annotation split the dotted run)
class InputPreferImportAnnotatedMiddleSegmentImportedFqnSkipSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	com.foo.@Ann Outer.Inner field; // violation: Use an import instead of fully qualified name 'com.foo.Outer.Inner'.
}
// === end ===

// === case: annotated_middle_segment_owner_imported_fqn_skip ===
// imports: com.foo.Outer
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// skip-reason: cannot shorten the name: the qualified name is not contiguous at the violation column (comments, unusual whitespace, or a type annotation split the dotted run)
class InputPreferImportAnnotatedMiddleSegmentOwnerImportedFqnSkipSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	com.foo.@Ann Outer.Inner field; // violation: Use an import instead of fully qualified name 'com.foo.Outer.Inner'.
}
// === end ===

// === case: annotated_segment_new_fqn_skip ===
// skip-reason: cannot shorten the name: the qualified name is not contiguous at the violation column (comments, unusual whitespace, or a type annotation split the dotted run)
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
class InputPreferImportAnnotatedSegmentNewFqnSkipSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	Object field = new java.util.@Ann ArrayList<String>(); // violation: Use an import instead of fully qualified name 'java.util.ArrayList'.
}
// === end ===

// === case: annotated_type_arg_fqn_skip ===
// skip-reason: cannot shorten the name: the qualified name is not contiguous at the violation column (comments, unusual whitespace, or a type annotation split the dotted run)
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
// skip-reason: cannot shorten the name: the short name is a java.lang type but a wildcard import in scope could bind the same simple name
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
// skip-reason: cannot shorten the name: no single-type import, same-package type, or java.lang type binds the short name (adding an import is the general PreferImport fixer's job)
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

// === case: collision_different_fqn ===
// imports: java.util.List
// skip-reason: cannot shorten the name: the short name resolves to a different type than the qualified name (a single-type import, same-package type, or dependency type with the same simple name shadows it)
class InputPreferImportCollisionDifferentFqnSliceViolation {
	com.foo.List<String> field; // violation: Use an import instead of fully qualified name 'com.foo.List'.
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

// === case: instanceof_fqn ===
// imports: java.util.List
class InputPreferImportInstanceofSliceViolation {
	void m(Object obj) {
		if (obj instanceof java.util.List) // violation: Use an import instead of fully qualified name 'java.util.List'.
			System.out.println(obj);
	}
}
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
// skip-reason: cannot shorten the name: the short name is a java.lang type but a wildcard import in scope could bind the same simple name
class InputPreferImportMaskNoLeakNextLineWildcardSliceViolation {
	java.lang.Runnable task; // violation: Use an import instead of fully qualified name 'java.lang.Runnable'.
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
// skip-reason: cannot shorten the name: no single-type import, same-package type, or java.lang type binds the short name (adding an import is the general PreferImport fixer's job)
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
// skip-reason: cannot shorten the name: no single-type import, same-package type, or java.lang type binds the short name (adding an import is the general PreferImport fixer's job)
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
// skip-reason: cannot shorten the name: resolution depends on a wildcard import whose contents cannot be confirmed from this file
class InputPreferImportNestedWildcardNoBindSliceViolation {
	Map.Entry<String, Integer> entry; // violation: Use an import instead of fully qualified name 'Map.Entry'.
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
// skip-reason: cannot shorten the name: no single-type import, same-package type, or java.lang type binds the short name (adding an import is the general PreferImport fixer's job)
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
// skip-reason: cannot shorten the name: no single-type import, same-package type, or java.lang type binds the short name (adding an import is the general PreferImport fixer's job)
class InputPreferImportNewExpressionTypeArgOffclasspathSliceViolation {
	void m() {
		new ArrayList<com.foo.Unknown>(); // violation: Use an import instead of fully qualified name 'com.foo.Unknown'.
	}
}
// === end ===

// === case: real_import_collision_unmasked ===
// imports: some.other.PreferImportFixer
// skip-reason: cannot shorten the name: the short name resolves to a different type than the qualified name (a single-type import, same-package type, or dependency type with the same simple name shadows it)
class InputPreferImportRealImportCollisionUnmaskedSliceViolation {
	com.etk2000.checkstyle.gradle.fix.PreferImportFixer fixer; // violation: Use an import instead of fully qualified name 'com.etk2000.checkstyle.gradle.fix.PreferImportFixer'.
}
// === end ===

// === case: real_wildcard_blocks_java_lang ===
// imports: foo.*
// skip-reason: cannot shorten the name: the short name is a java.lang type but a wildcard import in scope could bind the same simple name
class InputPreferImportRealWildcardBlocksJavaLangSliceViolation {
	java.lang.Runnable task; // violation: Use an import instead of fully qualified name 'java.lang.Runnable'.
}
// === end ===

// === case: reflection_dependency_collision ===
// package: com.etk2000.checkstyle.gradle.fix
// skip-reason: cannot shorten the name: the short name resolves to a different type than the qualified name (a single-type import, same-package type, or dependency type with the same simple name shadows it)
class InputPreferImportReflectionDependencyCollisionSliceViolation {
	some.other.PreferImportFixer fixer; // violation: Use an import instead of fully qualified name 'some.other.PreferImportFixer'.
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

// === case: shadow_annotation_type ===
// skip-reason: cannot shorten the name: the short name is shadowed by a type declaration or type parameter in this file
class InputPreferImportShadowAnnotationTypeSliceViolation {
	@interface Map {}

	java.util.Map<String, Integer> field; // violation: Use an import instead of fully qualified name 'java.util.Map'.
}
// === end ===

// === case: shadow_enum_type ===
// skip-reason: cannot shorten the name: the short name is shadowed by a type declaration or type parameter in this file
class InputPreferImportShadowEnumTypeSliceViolation {
	enum Map { A }

	java.util.Map<String, Integer> field; // violation: Use an import instead of fully qualified name 'java.util.Map'.
}
// === end ===

// === case: shadow_interface_type ===
// skip-reason: cannot shorten the name: the short name is shadowed by a type declaration or type parameter in this file
class InputPreferImportShadowInterfaceTypeSliceViolation {
	interface List {}

	java.util.List<String> field; // violation: Use an import instead of fully qualified name 'java.util.List'.
}
// === end ===

// === case: shadow_nested_type ===
// skip-reason: cannot shorten the name: the short name is shadowed by a type declaration or type parameter in this file
class InputPreferImportShadowNestedTypeSliceViolation {
	static final class List {}

	java.util.List<String> field; // violation: Use an import instead of fully qualified name 'java.util.List'.
}
// === end ===

// === case: shadow_record_type ===
// skip-reason: cannot shorten the name: the short name is shadowed by a type declaration or type parameter in this file
class InputPreferImportShadowRecordTypeSliceViolation {
	record List() {}

	java.util.List<String> field; // violation: Use an import instead of fully qualified name 'java.util.List'.
}
// === end ===

// === case: shadow_type_param ===
// skip-reason: cannot shorten the name: the short name is shadowed by a type declaration or type parameter in this file
class InputPreferImportShadowTypeParamSliceViolation<List> {
	java.util.List<String> field; // violation: Use an import instead of fully qualified name 'java.util.List'.
}
// === end ===

// === case: text_block_package_masked ===
// skip-reason: cannot shorten the name: no single-type import, same-package type, or java.lang type binds the short name (adding an import is the general PreferImport fixer's job)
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

// === case: type_arg_two_fqns_one_line ===
// imports: java.util.List
// imports: java.util.Map
// imports: java.util.Set
class InputPreferImportTypeArgTwoFqnsOneLineSliceViolation {
	Map<java.util.List, java.util.Set> field; // violation: Use an import instead of fully qualified name 'java.util.List'. // violation: Use an import instead of fully qualified name 'java.util.Set'.
}
// === end ===

// === case: whitespace_split_qualified_name ===
// skip-reason: cannot shorten the name: the qualified name is not contiguous at the violation column (comments, unusual whitespace, or a type annotation split the dotted run)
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
// skip-reason: cannot shorten the name: resolution depends on a wildcard import whose contents cannot be confirmed from this file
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