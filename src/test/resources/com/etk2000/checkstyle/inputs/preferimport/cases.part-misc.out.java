package com.etk2000.checkstyle.inputs.preferimport;

// === case: add_import_for_each_header ===
// imports: java.util.Map
// imports: java.util.Map.Entry
class InputPreferImportAddImportForEachHeaderSliceViolation {
	void each(Map<String, String> map) {
		for (Entry<String, String> entry : map.entrySet())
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
	Map field;
}
// === end ===

// === case: annotated_first_segment_unimported_fqn_adds_import ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// imports: com.foo.Outer.Inner
class InputPreferImportAnnotatedFirstSegmentUnimportedFqnAddsImportSliceViolation {
	@Target(ElementType.FIELD)
	@interface Ann {}

	@Ann
	Inner field;
}
// === end ===

// === case: annotated_last_segment_unimported_fqn_adds_import ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// imports: com.foo.Outer
class InputPreferImportAnnotatedLastSegmentUnimportedFqnAddsImportSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	void accept(@Ann Outer field) {}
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

	com.foo.@Ann Outer.Inner field;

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

	com.foo.@Ann Outer.Inner field;
}
// === end ===

// === case: annotated_segment_new_fqn_adds_import ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// imports: java.util.ArrayList
class InputPreferImportAnnotatedSegmentNewFqnAddsImportSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	Object field = new @Ann ArrayList<String>();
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

	List<@Ann Map> field;
}
// === end ===

// === case: annotation_arg_fqn ===
class InputPreferImportAnnotationArgFqnSliceViolation {
	@interface Cap {
		int value();
	}

	@Cap(Integer.MAX_VALUE)
	void m() {}
}
// === end ===

// === case: annotation_at_wrapped_before_name_strips ===
class InputPreferImportAnnotationAtWrappedBeforeNameSliceViolation {
	@
	Deprecated
	void m() {}
}
// === end ===

// === case: annotation_comment_naming_type_kept ===
class InputPreferImportAnnotationCommentNamingTypeKeptSliceViolation {
	@/* see java.lang.Override */ Deprecated
	void m() {}
}
// === end ===

// === case: annotation_fqn ===
@SuppressWarnings("unused")
class InputPreferImportAnnotationFqnSliceViolation {}
// === end ===

// === case: annotation_fqn_wildcard ===
// imports: java.util.*
@SuppressWarnings("unused")
class InputPreferImportAnnotationFqnWildcardSliceViolation {}
// === end ===

// === case: array_of_generic_type_arg ===
// imports: java.util.List
// imports: java.util.Map
class InputPreferImportArrayOfGenericTypeArgSliceViolation {
	List<Map>[] field;
}
// === end ===

// === case: block_comment_package_masked ===
// imports: com.etk2000.checkstyle.gradle.fix.PreferImportFixer
class InputPreferImportBlockCommentPackageMaskedSliceViolation {
	/*
package com.etk2000.checkstyle.gradle.fix;
	*/
	PreferImportFixer fixer;
}
// === end ===

// === case: block_comment_wildcard_java_lang_strips ===
class InputPreferImportBlockCommentWildcardJavaLangStripsSliceViolation {
	/*
import foo.*;
	*/
	Runnable task;
}
// === end ===

// === case: cast ===
// imports: java.util.List
class InputPreferImportCastSliceViolation {
	void m(Object obj) {
		System.out.println((List<?>) obj);
	}
}
// === end ===

// === case: cast_type_arg ===
// imports: java.util.List
// imports: java.util.Map
class InputPreferImportCastTypeArgSliceViolation {
	void m(Object obj) {
		System.out.println((List<Map>) obj);
	}
}
// === end ===

// === case: class_literal_fqn ===
// imports: java.util.List
class InputPreferImportClassLiteralFqnSliceViolation {
	Class<?> type() {
		return List.class;
	}
}
// === end ===

// === case: comment_after_dot_same_line_outer_only_import_adds_import ===
// imports: java.util.Map
// imports: java.util.Map.Entry
class InputPreferImportCommentAfterDotSameLineSliceViolation {
	/* owner */ Entry<String, String> entry;
	Map<String, String> map;
}
// === end ===

// === case: extends_fqn ===
// imports: java.util.ArrayList
class InputPreferImportExtendsFqnSliceViolation
		extends ArrayList<String> {}
// === end ===

// === case: field_type ===
// imports: java.util.Map
class InputPreferImportFieldTypeSliceViolation {
	Map<String, Integer> field;
}
// === end ===

// === case: generic_type_arg ===
// imports: java.util.List
// imports: java.util.Map
class InputPreferImportGenericTypeArgSliceViolation {
	List<Map<String, Integer>> field;
}
// === end ===

// === case: implements_fqn ===
// imports: java.io.Serializable
class InputPreferImportImplementsFqnSliceViolation
		implements Serializable {}
// === end ===

// === case: implements_two_fqns_one_clause ===
// imports: java.io.Serializable
abstract class InputPreferImportImplementsTwoFqnsOneClauseSliceViolation implements Serializable, Runnable {}
// === end ===

// === case: instanceof_fqn ===
// imports: java.util.List
class InputPreferImportInstanceofSliceViolation {
	void m(Object obj) {
		if (obj instanceof List)
			System.out.println(obj);
	}
}
// === end ===

// === case: interface_extends_two_fqns ===
// imports: java.io.Serializable
interface InputPreferImportInterfaceExtendsTwoFqnsSliceViolation extends Serializable, Runnable {}
// === end ===

// === case: java_lang_subpackage_imported_strips ===
// imports: java.lang.invoke.MethodHandle
class InputPreferImportJavaLangSubpackageImportedStripsSliceViolation {
	MethodHandle handle;
}
// === end ===

// === case: java_lang_type ===
class InputPreferImportJavaLangTypeSliceViolation {
	Runnable task;
}
// === end ===

// === case: leading_comment_line_java_lang_strips ===
// leading comment before any declaration
class InputPreferImportLeadingCommentLineJavaLangStripsSliceViolation {
	Runnable task;
}
// === end ===

// === case: local_var_type ===
// imports: java.util.List
class InputPreferImportLocalVarTypeSliceViolation {
	void m() {
		final List<String> local = null;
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
	java.lang.Runnable task;
}
// === end ===

// === case: method_call_witness_type_arg ===
// imports: java.util.Map
class InputPreferImportMethodCallWitnessTypeArgSliceViolation {
	<T> T pick() {
		return null;
	}

	void useWitness() {
		this.<Map>pick();
	}
}
// === end ===

// === case: method_param_type ===
// imports: java.util.Set
class InputPreferImportMethodParamTypeSliceViolation {
	void m(Set<Integer> param) {
		System.out.println(param);
	}
}
// === end ===

// === case: method_ref_fqn ===
class InputPreferImportMethodRefFqnSliceViolation {
	Runnable r = Thread::yield;
}
// === end ===

// === case: method_ref_witness_type_arg ===
// imports: java.util.ArrayList
// imports: java.util.Map
// imports: java.util.function.Supplier
class InputPreferImportMethodRefWitnessTypeArgSliceViolation {
	Supplier<ArrayList<Map>> ref = ArrayList::<Map>new;
}
// === end ===

// === case: method_return_type ===
// imports: java.util.List
class InputPreferImportMethodReturnTypeSliceViolation {
	List<String> m() {
		return null;
	}
}
// === end ===

// === case: mixed_fqn_and_nested ===
// imports: java.util.List
// imports: java.util.Map
class InputPreferImportMixedFqnAndNestedSliceViolation {
	Map.Entry nestedFirst() {
		return null;
	}

	List<String> qualifiedSecond() {
		return null;
	}
}
// === end ===

// === case: nested_annotation_warns ===
// imports: java.util.Map
@Map.Entry
class InputPreferImportNestedAnnotationSliceViolation {}
// === end ===

// === case: nested_extends_warns ===
// imports: java.util.Map
class InputPreferImportNestedExtendsSliceViolation
		extends Map.Entry {}
// === end ===

// === case: nested_generic ===
// imports: java.util.List
// imports: java.util.Map
class InputPreferImportNestedGenericSliceViolation {
	List<Map<String, Integer>> nested() {
		return null;
	}
}
// === end ===

// === case: nested_implements_warns ===
// imports: java.util.Map
class InputPreferImportNestedImplementsSliceViolation
		implements Map.Entry {}
// === end ===

// === case: nested_java_lang_warns ===
class InputPreferImportNestedJavaLangSliceViolation {
	Thread.State state;
}
// === end ===

// === case: nested_new_warns ===
// imports: java.util.Map
class InputPreferImportNestedNewSliceViolation {
	void m() {
		final var e = new Map.Entry();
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
	NdkAnnRoot.N annotationRoot;
	NdkClassRoot.N classRoot;
	NdkEnumRoot.N enumRoot;
	NdkIfaceRoot.N interfaceRoot;
	NdkRecRoot.N recordRoot;
}
// === end ===

// === case: nested_single_import_warns ===
// imports: java.util.Map
class InputPreferImportNestedSingleImportSliceViolation {
	Map.Entry<String, Integer> entry;
}
// === end ===

// === case: nested_three_segment_warns ===
class InputPreferImportNestedThreeSegmentOuter {
	static class Mid {
		static class Leaf {}
	}
}

class InputPreferImportNestedThreeSegmentSliceViolation {
	InputPreferImportNestedThreeSegmentOuter.Mid.Leaf field;
}
// === end ===

// === case: nested_throws_warns ===
// imports: java.util.Map
class InputPreferImportNestedThrowsSliceViolation {
	void m() throws Map.Entry {}
}
// === end ===

// === case: nested_type_arg_warns ===
// imports: java.util.List
// imports: java.util.Map
class InputPreferImportNestedTypeArgSliceViolation {
	List<Map.Entry> field;
}
// === end ===

// === case: nested_type_exact ===
// imports: java.util.Map
// imports: java.util.Map.Entry
class InputPreferImportNestedTypeExactSliceViolation {
	Entry<String, Integer> entry;
}
// === end ===

// === case: nested_type_prefix ===
// imports: java.util.Map
// imports: java.util.Map.Entry
class InputPreferImportNestedTypePrefixSliceViolation {
	Entry<String, Integer> entry;
}
// === end ===

// === case: nested_wildcard_bound_warns ===
// imports: java.util.List
// imports: java.util.Map
class InputPreferImportNestedWildcardBoundSliceViolation {
	List<? extends Map.Entry> field;
}
// === end ===

// === case: nested_wildcard_import_warns ===
// imports: java.util.*
class InputPreferImportNestedWildcardImportSliceViolation {
	Map.Entry<String, Integer> entry;
}
// === end ===

// === case: nested_wildcard_no_bind ===
// imports: java.io.*
class InputPreferImportNestedWildcardNoBindSliceViolation {
	Map.Entry<String, Integer> entry;
}
// === end ===

// === case: new_comment_naming_imported_type_kept ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferImportNewCommentNamingImportedTypeKeptSliceViolation {
	void m(List<String> other) {
		final var list = new /* was java.util.List */ ArrayList<String>();
		System.out.println(list.equals(other));
	}
}
// === end ===

// === case: new_expression ===
// imports: java.util.ArrayList
class InputPreferImportNewExpressionSliceViolation {
	void m() {
		final var list = new ArrayList<String>();
		System.out.println(list);
	}
}
// === end ===

// === case: new_expression_nested_type_arg ===
// imports: java.util.ArrayList
// imports: java.util.Map
// imports: java.util.Map.Entry
class InputPreferImportNewExpressionNestedTypeArgSliceViolation {
	void m() {
		new ArrayList<Entry>();
	}
}
// === end ===

// === case: new_expression_type_arg ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferImportNewExpressionTypeArgSliceViolation {
	void m() {
		new ArrayList<List>();
	}
}
// === end ===

// === case: new_expression_type_arg_offclasspath ===
// imports: java.util.ArrayList
// imports: com.foo.Unknown
class InputPreferImportNewExpressionTypeArgOffclasspathSliceViolation {
	void m() {
		new ArrayList<Unknown>();
	}
}
// === end ===

// === case: new_keyword_wrapped_before_name_strips ===
// imports: java.util.ArrayList
class InputPreferImportNewKeywordWrappedBeforeNameSliceViolation {
	void m() {
		final var list = new
			ArrayList<String>();
		System.out.println(list);
	}
}
// === end ===

// === case: real_wildcard_blocks_java_lang ===
// imports: foo.*
class InputPreferImportRealWildcardBlocksJavaLangSliceViolation {
	java.lang.Runnable task;
}
// === end ===

// === case: reflection_dependency_strip ===
// package: com.etk2000.checkstyle.gradle.fix
class InputPreferImportReflectionDependencyStripSliceViolation {
	PreferImportFixer fixer;
}
// === end ===

// === case: reflection_dependency_strip_block_comment ===
// package: com.etk2000.checkstyle.gradle.fix
class InputPreferImportReflectionDependencyStripBlockCommentSliceViolation {
	/*
import some.other.PreferImportFixer;
	*/
	PreferImportFixer fixer;
}
// === end ===

// === case: reflection_dependency_strip_text_block ===
// package: com.etk2000.checkstyle.gradle.fix
class InputPreferImportReflectionDependencyStripTextBlockSliceViolation {
	PreferImportFixer fixer;
	String doc = """
import some.other.PreferImportFixer;
""";
}
// === end ===

// === case: static_field_two_member_segments_strips ===
// imports: java.util.concurrent.TimeUnit
class InputPreferImportStaticFieldTwoMemberSegmentsStripsSliceViolation {
	Object unit = TimeUnit.SECONDS.MINUTES;
}
// === end ===

// === case: supplementary_char_before_name_strips ===
// imports: java.util.ArrayList
class InputPreferImportSupplementaryCharBeforeNameStripsSliceViolation {
	Object m(boolean flag) {
		return flag ? "𠀀-as-literal-char" : new ArrayList<String>();
	}
}
// === end ===

// === case: text_block_package_masked ===
// imports: com.etk2000.checkstyle.gradle.fix.PreferImportFixer
class InputPreferImportTextBlockPackageMaskedSliceViolation {
	PreferImportFixer fixer;
	String s = """
package com.etk2000.checkstyle.gradle.fix;
""";
}
// === end ===

// === case: text_block_wildcard_java_lang_strips ===
class InputPreferImportTextBlockWildcardJavaLangStripsSliceViolation {
	Runnable task;
	String s = """
import foo.*;
""";
}
// === end ===

// === case: throws_fqn ===
// imports: java.io.IOException
class InputPreferImportThrowsSliceViolation {
	void m() throws IOException {}
}
// === end ===

// === case: throws_two_fqns_one_clause ===
// imports: java.io.IOException
class InputPreferImportThrowsTwoFqnsOneClauseSliceViolation {
	void m() throws IOException, InterruptedException {}
}
// === end ===

// === case: trailing_dot_wrap_comment_after_dot_outer_only_import_adds_import ===
// imports: java.util.Map
// imports: java.util.Map.Entry
class InputPreferImportTrailingDotWrapCommentAfterDotSliceViolation {
	Entry<String, String> entry; // owner
}
// === end ===

// === case: trailing_dot_wrap_field_access_strips ===
class InputPreferImportTrailingDotWrapFieldAccessSliceViolation {
	int max() {
		return Integer.
			MAX_VALUE;
	}
}
// === end ===

// === case: trailing_dot_wrap_outer_only_import_adds_import ===
// imports: java.util.Map
// imports: java.util.Map.Entry
class InputPreferImportTrailingDotWrapImportedNestedSliceViolation {
	Entry<String, String> entry;
	Map<String, String> map;
}
// === end ===

// === case: trailing_dot_wrap_reported_on_continuation_adds_import ===
// imports: com.foo.java.lang.Strang
class InputPreferImportTrailingDotWrapReportedOnContinuationSliceViolation {
	Strang text;
}
// === end ===

// === case: trailing_dot_wrap_type_witness_strips ===
// imports: java.util.Collections
class InputPreferImportTrailingDotWrapTypeWitnessSliceViolation {
	Object empty() {
		return Collections.
			<String>emptyList();
	}
}
// === end ===

// === case: type_arg_two_fqns_one_line ===
// imports: java.util.List
// imports: java.util.Map
// imports: java.util.Set
class InputPreferImportTypeArgTwoFqnsOneLineSliceViolation {
	Map<List, Set> field;
}
// === end ===

// === case: whitespace_split_unimported_adds_import ===
// imports: java.util.List
class InputPreferImportWhitespaceSplitSliceViolation {
	List field;
}
// === end ===

// === case: wildcard_lower_bound_type_arg ===
// imports: java.util.List
// imports: java.util.Set
class InputPreferImportWildcardLowerBoundTypeArgSliceViolation {
	List<? super Set> field;
}
// === end ===

// === case: wildcard_only ===
// imports: java.util.*
class InputPreferImportWildcardOnlySliceViolation {
	Map<String, Integer> field;
}
// === end ===

// === case: wildcard_upper_bound_type_arg ===
// imports: java.util.List
// imports: java.util.Map
class InputPreferImportWildcardUpperBoundTypeArgSliceViolation {
	List<? extends Map> field;
}
// === end ===