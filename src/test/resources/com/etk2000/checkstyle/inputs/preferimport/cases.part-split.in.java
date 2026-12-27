package com.etk2000.checkstyle.inputs.preferimport;

// === case: annotated_last_segment_annotation_element_method_target_strips ===
// imports: com.foo.Outer
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
class InputPreferImportAnnotatedLastSegmentAnnotationElementMethodTargetStripsSliceViolation {
	@Target({ElementType.METHOD, ElementType.TYPE_USE})
	@interface Ann {}

	@interface Spec {
		com.foo.@Ann // violation: Use an import instead of fully qualified name 'com.foo.Outer'.
		Outer value();
	}
}
// === end ===

// === case: annotated_last_segment_array_java_lang_strips ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
class InputPreferImportAnnotatedLastSegmentArrayJavaLangStripsSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	java.lang.@Ann // violation: Use an import instead of fully qualified name 'java.lang.String'.
	String[] names;
}
// === end ===

// === case: annotated_last_segment_cast_strips ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// imports: java.util.List
class InputPreferImportAnnotatedLastSegmentCastStripsSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	Object m(Object obj) {
		return (java.util.@Ann List<?>) obj; // violation: Use an import instead of fully qualified name 'java.util.List'.
	}
}
// === end ===

// === case: annotated_last_segment_classpath_type_use_target_strips ===
// imports: com.foo.Outer
// imports: org.jspecify.annotations.Nullable
class InputPreferImportAnnotatedLastSegmentClasspathTypeUseTargetStripsSliceViolation {
	com.foo.@Nullable // violation: Use an import instead of fully qualified name 'com.foo.Outer'.
	Outer field;
}
// === end ===

// === case: annotated_last_segment_comment_like_arg_strips ===
// imports: com.foo.Outer
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
class InputPreferImportAnnotatedLastSegmentCommentLikeArgStripsSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Ann {
		String value();
	}

	void m(com.foo.@Ann("/* x */") Outer outer) {} // violation: Use an import instead of fully qualified name 'com.foo.Outer'.
}
// === end ===

// === case: annotated_last_segment_extends_strips ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// imports: java.util.ArrayList
class InputPreferImportAnnotatedLastSegmentExtendsStripsSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	static class Rows extends java.util.@Ann ArrayList<String> {} // violation: Use an import instead of fully qualified name 'java.util.ArrayList'.
}
// === end ===

// === case: annotated_last_segment_imported_strips ===
// imports: com.foo.Outer
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
class InputPreferImportAnnotatedLastSegmentImportedStripsSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	com.foo.@Ann // violation: Use an import instead of fully qualified name 'com.foo.Outer'.
	Outer field;
}
// === end ===

// === case: annotated_last_segment_instanceof_strips ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// imports: java.util.List
class InputPreferImportAnnotatedLastSegmentInstanceofStripsSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	boolean m(Object obj) {
		return obj instanceof java.util.@Ann List<?>; // violation: Use an import instead of fully qualified name 'java.util.List'.
	}
}
// === end ===

// === case: annotated_last_segment_line_comment_after_annotation_strips ===
// imports: com.foo.Outer
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
class InputPreferImportAnnotatedLastSegmentLineCommentAfterAnnotationStripsSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	com.foo.@Ann // note // violation: Use an import instead of fully qualified name 'com.foo.Outer'.
	Outer field;
}
// === end ===

// === case: annotated_last_segment_new_imported_strips ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// imports: java.util.ArrayList
class InputPreferImportAnnotatedLastSegmentNewImportedStripsSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	Object field = new java.util.@Ann ArrayList<String>(); // violation: Use an import instead of fully qualified name 'java.util.ArrayList'.
}
// === end ===

// === case: annotated_last_segment_of_nested_name_strips ===
// imports: com.foo.Outer.Inner
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
class InputPreferImportAnnotatedLastSegmentOfNestedNameStripsSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	com.foo.Outer.@Ann // violation: Use an import instead of fully qualified name 'com.foo.Outer.Inner'.
	Inner field;
}
// === end ===

// === case: annotated_last_segment_parameter_strips ===
// imports: com.foo.Outer
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
class InputPreferImportAnnotatedLastSegmentParameterStripsSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	void m(com.foo.@Ann Outer outer) {} // violation: Use an import instead of fully qualified name 'com.foo.Outer'.
}
// === end ===

// === case: annotated_last_segment_pattern_variable_target_strips ===
// imports: com.foo.Outer
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
class InputPreferImportAnnotatedLastSegmentPatternVariableTargetStripsSliceViolation {
	@Target({ElementType.LOCAL_VARIABLE, ElementType.TYPE_USE})
	@interface Ann {}

	boolean m(Object obj) {
		return obj instanceof com.foo.@Ann Outer outer && outer.isReady(); // violation: Use an import instead of fully qualified name 'com.foo.Outer'.
	}
}
// === end ===

// === case: annotated_last_segment_qualified_classpath_annotation_strips ===
// imports: com.foo.Outer
// imports: org.jspecify.annotations.Nullable
class InputPreferImportAnnotatedLastSegmentQualifiedClasspathAnnotationStripsSliceViolation {
	com.foo.@org.jspecify.annotations.Nullable // violation: Use an import instead of fully qualified name 'com.foo.Outer'. // violation: Use an import instead of fully qualified name 'org.jspecify.annotations.Nullable'.
	Outer field;
}
// === end ===

// === case: annotated_last_segment_qualified_unreadable_annotation_strips ===
// imports: com.foo.Outer
class InputPreferImportAnnotatedLastSegmentQualifiedUnreadableAnnotationStripsSliceViolation {
	com.foo. // violation: Use an import instead of fully qualified name 'com.foo.Outer'.
			@com.bar.Ann // violation: Use an import instead of fully qualified name 'com.bar.Ann'.
	Outer field;
}
// === end ===

// === case: annotated_last_segment_record_component_field_target_strips ===
// imports: com.foo.Outer
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
class InputPreferImportAnnotatedLastSegmentRecordComponentFieldTargetStripsSliceViolation {
	@Target({ElementType.FIELD, ElementType.TYPE_USE})
	@interface Ann {}

	record Row(com.foo.@Ann Outer outer) {} // violation: Use an import instead of fully qualified name 'com.foo.Outer'.
}
// === end ===

// === case: annotated_last_segment_resource_target_strips ===
// imports: com.foo.Outer
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
class InputPreferImportAnnotatedLastSegmentResourceTargetStripsSliceViolation {
	@Target({ElementType.LOCAL_VARIABLE, ElementType.TYPE_USE})
	@interface Ann {}

	void m() throws Exception {
		try (com.foo.@Ann Outer outer = open()) { // violation: Use an import instead of fully qualified name 'com.foo.Outer'.
			outer.run();
		}
	}
}
// === end ===

// === case: annotated_last_segment_return_type_strips ===
// imports: com.foo.Outer
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
class InputPreferImportAnnotatedLastSegmentReturnTypeStripsSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	com.foo.@Ann // violation: Use an import instead of fully qualified name 'com.foo.Outer'.
	Outer make() {
		return null;
	}
}
// === end ===

// === case: annotated_last_segment_second_implements_strips ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// imports: java.util.RandomAccess
class InputPreferImportAnnotatedLastSegmentSecondImplementsStripsSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	static class Rows implements Cloneable, java.util.@Ann RandomAccess {} // violation: Use an import instead of fully qualified name 'java.util.RandomAccess'.
}
// === end ===

// === case: annotated_last_segment_split_from_name_strips ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// imports: java.util.List
// imports: java.util.Map
class InputPreferImportAnnotatedLastSegmentSplitFromNameStripsSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	List<java.util.@Ann // violation: Use an import instead of fully qualified name 'java.util.Map'.
			Map> field;
}
// === end ===

// === case: annotated_last_segment_stacked_strips ===
// imports: com.foo.Outer
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
class InputPreferImportAnnotatedLastSegmentStackedStripsSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface First {}

	@Target(ElementType.TYPE_USE)
	@interface Second {}

	void m(com.foo.@First @Second Outer outer) {} // violation: Use an import instead of fully qualified name 'com.foo.Outer'.
}
// === end ===

// === case: annotated_last_segment_throws_strips ===
// imports: java.io.IOException
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
class InputPreferImportAnnotatedLastSegmentThrowsStripsSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	void m() throws java.io.@Ann IOException {} // violation: Use an import instead of fully qualified name 'java.io.IOException'.
}
// === end ===

// === case: annotated_last_segment_with_comments_strips ===
// imports: com.foo.Outer
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
class InputPreferImportAnnotatedLastSegmentWithCommentsStripsSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	void m(com.foo./* a */@Ann /* b */Outer outer) {} // violation: Use an import instead of fully qualified name 'com.foo.Outer'.
}
// === end ===

// === case: annotated_middle_and_last_segments_skip ===
// imports: com.foo.Outer.Inner
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// skip-reason: cannot shorten the name: a type annotation sits on an enclosing segment, which the short name would drop
class InputPreferImportAnnotatedMiddleAndLastSegmentsSkipSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	com.foo.@Ann Outer.@Ann Inner field; // violation: Use an import instead of fully qualified name 'com.foo.Outer.Inner'.
}
// === end ===

// === case: annotated_qualifier_two_segments_up_skip ===
// imports: com.foo.Outer.Mid.Inner
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// skip-reason: cannot shorten the name: a type annotation sits on an enclosing segment, which the short name would drop
class InputPreferImportAnnotatedQualifierTwoSegmentsUpSkipSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	com.foo.@Ann Outer.Mid.Inner field; // violation: Use an import instead of fully qualified name 'com.foo.Outer.Mid.Inner'.
}
// === end ===

// === case: block_comment_before_break_strips ===
// imports: java.util.Map.Entry
class InputPreferImportBlockCommentBeforeBreakStripsSliceViolation {
	java.util.Map./* owner */ // violation: Use an import instead of fully qualified name 'java.util.Map.Entry'.
			Entry<String, String> entry;
}
// === end ===

// === case: block_comment_own_line_between_segments_strips ===
// imports: java.util.Map.Entry
class InputPreferImportBlockCommentOwnLineBetweenSegmentsStripsSliceViolation {
	java.util.
			/* owner */
			Map.Entry<String, String> entry; // violation: Use an import instead of fully qualified name 'java.util.Map.Entry'.
}
// === end ===

// === case: block_comment_spanning_lines_inside_name_strips ===
// imports: java.util.List
class InputPreferImportBlockCommentSpanningLinesInsideNameStripsSliceViolation {
	java.util./* first // violation: Use an import instead of fully qualified name 'java.util.List'.
			second */List field;
}
// === end ===

// === case: block_comment_unicode_line_escape_split_name_strips ===
// imports: java.util.List
class InputPreferImportBlockCommentUnicodeLineEscapeSplitNameStripsSliceViolation {
	java.util./* \u000A */ // violation: Use an import instead of fully qualified name 'java.util.List'.
			List field;
}
// === end ===

// === case: comment_before_first_segment_strips ===
// imports: java.util.List
class InputPreferImportCommentBeforeFirstSegmentStripsSliceViolation {
	/* c */java.util.List field; // violation: Use an import instead of fully qualified name 'java.util.List'.
}
// === end ===

// === case: comment_inside_after_dot_nested_import_strips ===
// imports: java.util.Map.Entry
class InputPreferImportCommentInsideAfterDotNestedImportStripsSliceViolation {
	java.util.Map./* owner */Entry<String, String> entry; // violation: Use an import instead of fully qualified name 'java.util.Map.Entry'.
}
// === end ===

// === case: comment_inside_after_slash_ending_prefix_spaced_strips ===
class InputPreferImportCommentInsideAfterSlashEndingPrefixSpacedStripsSliceViolation {
	int m(int total) {
		return total / /**/java.lang./* c */Integer.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
	}
}
// === end ===

// === case: comment_inside_after_supplementary_literal_strips ===
// imports: java.util.List
class InputPreferImportCommentInsideAfterSupplementaryLiteralStripsSliceViolation {
	boolean m() {
		return "𠀀".isEmpty() || java.util./* c */List.of().isEmpty(); // violation: Use an import instead of fully qualified name 'java.util.List'.
	}
}
// === end ===

// === case: comment_inside_after_tight_division_spaced_strips ===
class InputPreferImportCommentInsideAfterTightDivisionSpacedStripsSliceViolation {
	int m(int total) {
		return total /java.lang./* c */Integer.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
	}
}
// === end ===

// === case: comment_inside_annotation_type_strips ===
class InputPreferImportCommentInsideAnnotationTypeStripsSliceViolation {
	@java.lang./* c */Deprecated // violation: Use an import instead of fully qualified name 'java.lang.Deprecated'.
	void m() {}
}
// === end ===

// === case: comment_inside_annotation_value_strips ===
class InputPreferImportCommentInsideAnnotationValueStripsSliceViolation {
	@interface Cap {
		int value();
	}

	@Cap(java.lang./* c */Integer.MAX_VALUE) // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
	void m() {}
}
// === end ===

// === case: comment_inside_before_dot_strips ===
// imports: java.util.List
class InputPreferImportCommentInsideBeforeDotStripsSliceViolation {
	java/* a */.util.List field; // violation: Use an import instead of fully qualified name 'java.util.List'.
}
// === end ===

// === case: comment_inside_cast_strips ===
// imports: java.util.List
class InputPreferImportCommentInsideCastStripsSliceViolation {
	Object m(Object obj) {
		return (java.util./* c */List<?>) obj; // violation: Use an import instead of fully qualified name 'java.util.List'.
	}
}
// === end ===

// === case: comment_inside_class_literal_strips ===
// imports: java.util.List
class InputPreferImportCommentInsideClassLiteralStripsSliceViolation {
	Object m() {
		return java.util./* c */List.class; // violation: Use an import instead of fully qualified name 'java.util.List'.
	}
}
// === end ===

// === case: comment_inside_column_directive_one_line_skip ===
// imports: java.util.List
// skip-reason: cannot shorten the name: a tool directive comment inside the name cannot be moved without changing what it applies to
class InputPreferImportCommentInsideColumnDirectiveOneLineSkipSliceViolation {
	java.util./* CHECKSTYLE:OFF */List field; /* CHECKSTYLE:ON */ // violation: Use an import instead of fully qualified name 'java.util.List'.
}
// === end ===

// === case: comment_inside_constructor_ref_strips ===
// imports: java.util.function.Supplier
class InputPreferImportCommentInsideConstructorRefStripsSliceViolation {
	Supplier<Object> make = java.lang./* c */StringBuilder::new; // violation: Use an import instead of fully qualified name 'java.lang.StringBuilder'.
}
// === end ===

// === case: comment_inside_directive_one_line_strips ===
// imports: java.util.List
class InputPreferImportCommentInsideDirectiveOneLineStripsSliceViolation {
	java.util./* NOSONAR */List field; // violation: Use an import instead of fully qualified name 'java.util.List'.
}
// === end ===

// === case: comment_inside_every_gap_strips ===
// imports: java.util.List
class InputPreferImportCommentInsideEveryGapStripsSliceViolation {
	java/* a */./* b */util/* c */./* d */List field; // violation: Use an import instead of fully qualified name 'java.util.List'.
}
// === end ===

// === case: comment_inside_field_access_strips ===
class InputPreferImportCommentInsideFieldAccessStripsSliceViolation {
	int m() {
		return java.lang./* c */Integer.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
	}
}
// === end ===

// === case: comment_inside_holding_line_comment_marker_strips ===
// imports: java.util.List
class InputPreferImportCommentInsideHoldingLineCommentMarkerStripsSliceViolation {
	java.util./* see // here */List field; // violation: Use an import instead of fully qualified name 'java.util.List'.
}
// === end ===

// === case: comment_inside_instanceof_strips ===
// imports: java.util.List
class InputPreferImportCommentInsideInstanceofStripsSliceViolation {
	boolean m(Object obj) {
		return obj instanceof java.util./* c */List<?>; // violation: Use an import instead of fully qualified name 'java.util.List'.
	}
}
// === end ===

// === case: comment_inside_java_lang_strips ===
class InputPreferImportCommentInsideJavaLangStripsSliceViolation {
	java.lang./* c */Runnable task; // violation: Use an import instead of fully qualified name 'java.lang.Runnable'.
}
// === end ===

// === case: comment_inside_javadoc_after_modifier_stays_in_front_strips ===
// imports: java.util.List
// imports: java.util.Set
class InputPreferImportCommentInsideJavadocAfterModifierStaysInFrontStripsSliceViolation {
	private java.util./** x */List a; // violation: Use an import instead of fully qualified name 'java.util.List'.
	@Deprecated
	java.util./** y */Set b; // violation: Use an import instead of fully qualified name 'java.util.Set'.
}
// === end ===

// === case: comment_inside_javadoc_and_empty_block_strips ===
// imports: java.util.List
class InputPreferImportCommentInsideJavadocAndEmptyBlockStripsSliceViolation {
	java.util./** doc */List a; // violation: Use an import instead of fully qualified name 'java.util.List'.
	java.lang./**/Runnable b; // violation: Use an import instead of fully qualified name 'java.lang.Runnable'.
}
// === end ===

// === case: comment_inside_javadoc_annotated_last_segment_moves_after_name_strips ===
// imports: com.foo.Outer
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
class InputPreferImportCommentInsideJavadocAnnotatedLastSegmentMovesAfterNameStripsSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	com.foo./** doc */@Ann // violation: Use an import instead of fully qualified name 'com.foo.Outer'.
	Outer field;
}
// === end ===

// === case: comment_inside_javadoc_annotation_on_next_line_moves_after_name_strips ===
// imports: com.foo.Outer
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
class InputPreferImportCommentInsideJavadocAnnotationOnNextLineMovesAfterNameStripsSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	com.foo./** doc */ // violation: Use an import instead of fully qualified name 'com.foo.Outer'.
	@Ann
	Outer field;
}
// === end ===

// === case: comment_inside_javadoc_expression_statement_stays_in_front_strips ===
// imports: java.util.Collections
// imports: java.util.List
class InputPreferImportCommentInsideJavadocExpressionStatementStaysInFrontStripsSliceViolation {
	void shuffle(List<String> names) {
		java.util./** doc */Collections.shuffle(names); // violation: Use an import instead of fully qualified name 'java.util.Collections'.
	}
}
// === end ===

// === case: comment_inside_javadoc_return_type_moves_after_name_strips ===
// imports: java.util.List
interface InputPreferImportCommentInsideJavadocReturnTypeMovesAfterNameStripsSliceViolation {
	java./* plain */util./** doc */List items(); // violation: Use an import instead of fully qualified name 'java.util.List'.
}
// === end ===

// === case: comment_inside_method_ref_strips ===
class InputPreferImportCommentInsideMethodRefStripsSliceViolation {
	Runnable task = java.lang./* c */Thread::yield; // violation: Use an import instead of fully qualified name 'java.lang.Thread'.
}
// === end ===

// === case: comment_inside_multi_catch_strips ===
// imports: java.io.IOException
class InputPreferImportCommentInsideMultiCatchStripsSliceViolation {
	void m() {
		try {
			run();
		}
		catch (java.io./* a */IOException | RuntimeException e) { // violation: Use an import instead of fully qualified name 'java.io.IOException'.
			log(e);
		}
	}
}
// === end ===

// === case: comment_inside_new_strips ===
// imports: java.util.ArrayList
class InputPreferImportCommentInsideNewStripsSliceViolation {
	Object field = new java.util./* c */ArrayList<String>(); // violation: Use an import instead of fully qualified name 'java.util.ArrayList'.
}
// === end ===

// === case: comment_inside_record_component_strips ===
// imports: java.util.List
class InputPreferImportCommentInsideRecordComponentStripsSliceViolation {
	record Row(java.util./* c */List<String> items) {} // violation: Use an import instead of fully qualified name 'java.util.List'.
}
// === end ===

// === case: comment_inside_static_call_receiver_strips ===
// imports: java.util.List
class InputPreferImportCommentInsideStaticCallReceiverStripsSliceViolation {
	Object m() {
		return java.util./* c */List.of("a"); // violation: Use an import instead of fully qualified name 'java.util.List'.
	}
}
// === end ===

// === case: comment_inside_throws_strips ===
// imports: java.io.IOException
class InputPreferImportCommentInsideThrowsStripsSliceViolation {
	void m() throws java.io./* c */IOException {} // violation: Use an import instead of fully qualified name 'java.io.IOException'.
}
// === end ===

// === case: comment_inside_two_type_args_one_line_strips ===
// imports: java.util.List
// imports: java.util.Map
// imports: java.util.Set
class InputPreferImportCommentInsideTwoTypeArgsOneLineStripsSliceViolation {
	Map<java.util./* a */List, java.util./* b */Set> field; // violation: Use an import instead of fully qualified name 'java.util.List'. // violation: Use an import instead of fully qualified name 'java.util.Set'.
}
// === end ===

// === case: comment_inside_type_witness_receiver_strips ===
// imports: java.util.Collections
class InputPreferImportCommentInsideTypeWitnessReceiverStripsSliceViolation {
	Object m() {
		return java.util./* c */Collections.<String>emptyList(); // violation: Use an import instead of fully qualified name 'java.util.Collections'.
	}
}
// === end ===

// === case: comment_inside_varargs_strips ===
class InputPreferImportCommentInsideVarargsStripsSliceViolation {
	void m(java.lang./* c */String... names) {} // violation: Use an import instead of fully qualified name 'java.lang.String'.
}
// === end ===

// === case: comment_inside_wildcard_bound_strips ===
// imports: java.util.List
class InputPreferImportCommentInsideWildcardBoundStripsSliceViolation {
	List<? extends java.lang./* c */Number> field; // violation: Use an import instead of fully qualified name 'java.lang.Number'.
}
// === end ===

// === case: comment_outside_after_last_segment_strips ===
// imports: java.util.Map.Entry
class InputPreferImportCommentOutsideAfterLastSegmentStripsSliceViolation {
	java.util.Map.Entry/* c */<String, String> entry; // violation: Use an import instead of fully qualified name 'java.util.Map.Entry'.
}
// === end ===

// === case: fold_joined_line_exactly_at_budget_strips ===
// imports: java.util.List
class InputPreferImportFoldJoinedLineExactlyAtBudgetStripsSliceViolation {
	Object aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa = java.util. // violation: Use an import instead of fully qualified name 'java.util.List'.
			List.of("bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb");
}
// === end ===

// === case: line_break_after_dot_nested_import_strips ===
// imports: java.util.Map.Entry
class InputPreferImportLineBreakAfterDotNestedImportStripsSliceViolation {
	java.util.Map. // violation: Use an import instead of fully qualified name 'java.util.Map.Entry'.
			Entry<String, String> entry;
}
// === end ===

// === case: line_break_after_modifier_prefix_strips ===
// imports: java.util.List
class InputPreferImportLineBreakAfterModifierPrefixStripsSliceViolation {
	transient java.util. // violation: Use an import instead of fully qualified name 'java.util.List'.
			List<String> names;
}
// === end ===

// === case: line_break_annotation_at_and_name_split_strips ===
class InputPreferImportLineBreakAnnotationAtAndNameSplitStripsSliceViolation {
	@ // violation: Use an import instead of fully qualified name 'java.lang.Deprecated'.
	java.lang.
	Deprecated
	void m() {}
}
// === end ===

// === case: line_break_before_dot_nested_import_strips ===
// imports: java.util.Map.Entry
class InputPreferImportLineBreakBeforeDotNestedImportStripsSliceViolation {
	java.util.Map
			.Entry<String, String> entry; // violation: Use an import instead of fully qualified name 'java.util.Map.Entry'.
}
// === end ===

// === case: line_break_blank_line_inside_strips ===
// imports: java.util.List
class InputPreferImportLineBreakBlankLineInsideStripsSliceViolation {
	java.util. // violation: Use an import instead of fully qualified name 'java.util.List'.

			List field;
}
// === end ===

// === case: line_break_class_literal_strips ===
// imports: java.util.List
class InputPreferImportLineBreakClassLiteralStripsSliceViolation {
	Object m() {
		return java.util.
				List.class; // violation: Use an import instead of fully qualified name 'java.util.List'.
	}
}
// === end ===

// === case: line_break_field_access_qualifier_strips ===
class InputPreferImportLineBreakFieldAccessQualifierStripsSliceViolation {
	int m() {
		return java.lang.
				Integer.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
	}
}
// === end ===

// === case: line_break_java_lang_strips ===
class InputPreferImportLineBreakJavaLangStripsSliceViolation {
	java.lang. // violation: Use an import instead of fully qualified name 'java.lang.Runnable'.
			Runnable task;
}
// === end ===

// === case: line_break_last_line_trailing_comment_kept_strips ===
// imports: java.util.List
class InputPreferImportLineBreakLastLineTrailingCommentKeptStripsSliceViolation {
	java.util. // violation: Use an import instead of fully qualified name 'java.util.List'.
			List field; // kept
}
// === end ===

// === case: line_break_method_ref_strips ===
class InputPreferImportLineBreakMethodRefStripsSliceViolation {
	Runnable task = java.lang
			.Thread::yield; // violation: Use an import instead of fully qualified name 'java.lang.Thread'.
}
// === end ===

// === case: line_break_new_keyword_and_name_split_strips ===
// imports: java.util.ArrayList
class InputPreferImportLineBreakNewKeywordAndNameSplitStripsSliceViolation {
	Object field = new // violation: Use an import instead of fully qualified name 'java.util.ArrayList'.
			java.util.
			ArrayList<String>();
}
// === end ===

// === case: line_break_reflection_dependency_strips ===
// package: com.etk2000.checkstyle.gradle.fix
class InputPreferImportLineBreakReflectionDependencyStripsSliceViolation {
	com.etk2000.checkstyle.gradle.fix. // violation: Use an import instead of fully qualified name 'com.etk2000.checkstyle.gradle.fix.PreferImportFixer'.
			PreferImportFixer fixer;
}
// === end ===

// === case: line_break_reported_on_continuation_strips ===
// imports: java.util.Map.Entry
class InputPreferImportLineBreakReportedOnContinuationStripsSliceViolation {
	java.util.
			Map.Entry<String, String> entry; // violation: Use an import instead of fully qualified name 'java.util.Map.Entry'.
}
// === end ===

// === case: line_break_reported_part_before_dot_strips ===
// imports: com.foo.Outer
class InputPreferImportLineBreakReportedPartBeforeDotStripsSliceViolation {
	com.foo
			.Outer<String>.Inner wrapped; // violation: Use an import instead of fully qualified name 'com.foo.Outer'.
}
// === end ===

// === case: line_break_static_call_receiver_strips ===
// imports: java.util.List
class InputPreferImportLineBreakStaticCallReceiverStripsSliceViolation {
	Object m() {
		return java.util
				.List.of("a"); // violation: Use an import instead of fully qualified name 'java.util.List'.
	}
}
// === end ===

// === case: line_break_suffix_opens_text_block_strips ===
// imports: java.util.List
class InputPreferImportLineBreakSuffixOpensTextBlockStripsSliceViolation {
	Object text = java.util. // violation: Use an import instead of fully qualified name 'java.util.List'.
			List.of("""
					body
					""");
}
// === end ===

// === case: line_break_supplementary_prefix_continuation_event_strips ===
// imports: java.util.Map.Entry
class InputPreferImportLineBreakSupplementaryPrefixContinuationEventStripsSliceViolation {
	Object m() {
		return "𠀀".isEmpty() ? null : java.util.
				Map.Entry.class; // violation: Use an import instead of fully qualified name 'java.util.Map.Entry'.
	}
}
// === end ===

// === case: line_break_three_lines_strips ===
// imports: java.util.List
class InputPreferImportLineBreakThreeLinesStripsSliceViolation {
	java.
			util. // violation: Use an import instead of fully qualified name 'java.util.List'.
			List field;
}
// === end ===

// === case: line_break_two_names_bottom_in_place_first_strips ===
// imports: java.util.List
// imports: java.util.Map
// imports: java.util.Set
class InputPreferImportLineBreakTwoNamesBottomInPlaceFirstStripsSliceViolation {
	Map<java.util. // violation: Use an import instead of fully qualified name 'java.util.List'.
			List, java.util.Set> field; // violation: Use an import instead of fully qualified name 'java.util.Set'.
}
// === end ===

// === case: line_break_two_names_fold_first_strips ===
// imports: java.util.List
// imports: java.util.Map
// imports: java.util.Set
class InputPreferImportLineBreakTwoNamesFoldFirstStripsSliceViolation {
	Map<java.util.Set, java.util. // violation: Use an import instead of fully qualified name 'java.util.Set'. // violation: Use an import instead of fully qualified name 'java.util.List'.
			List> field;
}
// === end ===

// === case: line_break_type_witness_receiver_strips ===
// imports: java.util.Collections
class InputPreferImportLineBreakTypeWitnessReceiverStripsSliceViolation {
	Object m() {
		return java.util. // violation: Use an import instead of fully qualified name 'java.util.Collections'.
				Collections.<String>emptyList();
	}
}
// === end ===

// === case: line_comment_after_dot_existing_trailing_strips ===
// imports: java.util.Map.Entry
class InputPreferImportLineCommentAfterDotExistingTrailingStripsSliceViolation {
	java.util.Map. // owner // violation: Use an import instead of fully qualified name 'java.util.Map.Entry'.
			Entry<String, String> entry; // kept
}
// === end ===

// === case: line_comment_after_dot_merged_trailing_strips ===
// imports: java.util.Map.Entry
class InputPreferImportLineCommentAfterDotMergedTrailingStripsSliceViolation {
	java.util.Map. // owner // violation: Use an import instead of fully qualified name 'java.util.Map.Entry'.
			Entry<String, String> entry;
}
// === end ===

// === case: line_comment_inside_reported_part_strips ===
// imports: com.foo.Outer
class InputPreferImportLineCommentInsideReportedPartStripsSliceViolation {
	com.foo. // pkg // violation: Use an import instead of fully qualified name 'com.foo.Outer'.
			Outer<String>.Inner wrapped;
}
// === end ===

// === case: line_comment_own_line_between_segments_strips ===
// imports: java.util.Map.Entry
class InputPreferImportLineCommentOwnLineBetweenSegmentsStripsSliceViolation {
	java.util.
			// owner
			Map.Entry<String, String> entry; // violation: Use an import instead of fully qualified name 'java.util.Map.Entry'.
}
// === end ===

// === case: line_comment_with_closed_block_suffix_strips ===
// imports: java.util.List
class InputPreferImportLineCommentWithClosedBlockSuffixStripsSliceViolation {
	java.util. // owner // violation: Use an import instead of fully qualified name 'java.util.List'.
			List field; /* closed */
}
// === end ===

// === case: mixed_comments_split_name_strips ===
// imports: java.util.Map.Entry
class InputPreferImportMixedCommentsSplitNameStripsSliceViolation {
	java./* a */util. // b
			Map.Entry<String, String> entry; // violation: Use an import instead of fully qualified name 'java.util.Map.Entry'.
}
// === end ===

// === case: split_name_line_comment_unicode_line_escape_skip ===
// imports: java.util.List
// skip-reason: cannot fix: a comment the fix moves is a tool directive or holds an escaped line break, which merging it into one line comment would change
class InputPreferImportSplitNameLineCommentUnicodeLineEscapeSkipSliceViolation {
	java.util. // owner \u000A // violation: Use an import instead of fully qualified name 'java.util.List'.
			List field;
}
// === end ===

// === case: two_line_comments_three_line_name_strips ===
// imports: java.util.List
class InputPreferImportTwoLineCommentsThreeLineNameStripsSliceViolation {
	java. // a
			util. // b // violation: Use an import instead of fully qualified name 'java.util.List'.
			List field;
}
// === end ===

// === case: whitespace_one_side_of_dot_strips ===
// imports: java.util.List
// imports: java.util.Set
class InputPreferImportWhitespaceOneSideOfDotStripsSliceViolation {
	java.util .List a; // violation: Use an import instead of fully qualified name 'java.util.List'.
	java. util.Set b; // violation: Use an import instead of fully qualified name 'java.util.Set'.
}
// === end ===

// === case: whitespace_split_imported_strips ===
// imports: java.util.List
class InputPreferImportWhitespaceSplitImportedStripsSliceViolation {
	java . util . List field; // violation: Use an import instead of fully qualified name 'java.util.List'.
}
// === end ===

// === case: whitespace_tab_inside_strips ===
// imports: java.util.List
class InputPreferImportWhitespaceTabInsideStripsSliceViolation {
	java.	util.List field; // violation: Use an import instead of fully qualified name 'java.util.List'.
}
// === end ===