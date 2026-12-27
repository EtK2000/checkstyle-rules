package com.etk2000.checkstyle.inputs.preferimport;

// === case: annotated_last_segment_annotation_element_method_target_strips ===
// imports: com.foo.Outer
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
class InputPreferImportAnnotatedLastSegmentAnnotationElementMethodTargetStripsSliceViolation {
	@Target({ElementType.METHOD, ElementType.TYPE_USE})
	@interface Ann {}

	@interface Spec {
		@Ann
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

	@Ann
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
		return (@Ann List<?>) obj;
	}
}
// === end ===

// === case: annotated_last_segment_classpath_type_use_target_strips ===
// imports: com.foo.Outer
// imports: org.jspecify.annotations.Nullable
class InputPreferImportAnnotatedLastSegmentClasspathTypeUseTargetStripsSliceViolation {
	@Nullable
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

	void m(@Ann("/* x */") Outer outer) {}
}
// === end ===

// === case: annotated_last_segment_extends_strips ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// imports: java.util.ArrayList
class InputPreferImportAnnotatedLastSegmentExtendsStripsSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	static class Rows extends @Ann ArrayList<String> {}
}
// === end ===

// === case: annotated_last_segment_imported_strips ===
// imports: com.foo.Outer
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
class InputPreferImportAnnotatedLastSegmentImportedStripsSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	@Ann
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
		return obj instanceof @Ann List<?>;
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

	@Ann // note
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

	Object field = new @Ann ArrayList<String>();
}
// === end ===

// === case: annotated_last_segment_of_nested_name_strips ===
// imports: com.foo.Outer.Inner
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
class InputPreferImportAnnotatedLastSegmentOfNestedNameStripsSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	@Ann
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

	void m(@Ann Outer outer) {}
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
		return obj instanceof @Ann Outer outer && outer.isReady();
	}
}
// === end ===

// === case: annotated_last_segment_qualified_classpath_annotation_strips ===
// imports: com.foo.Outer
// imports: org.jspecify.annotations.Nullable
class InputPreferImportAnnotatedLastSegmentQualifiedClasspathAnnotationStripsSliceViolation {
	@Nullable
	Outer field;
}
// === end ===

// === case: annotated_last_segment_qualified_unreadable_annotation_strips ===
// imports: com.foo.Outer
// imports: com.bar.Ann
class InputPreferImportAnnotatedLastSegmentQualifiedUnreadableAnnotationStripsSliceViolation {
	@Ann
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

	record Row(@Ann Outer outer) {}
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
		try (@Ann Outer outer = open()) {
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

	@Ann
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

	static class Rows implements Cloneable, @Ann RandomAccess {}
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

	List<@Ann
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

	void m(@First @Second Outer outer) {}
}
// === end ===

// === case: annotated_last_segment_throws_strips ===
// imports: java.io.IOException
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
class InputPreferImportAnnotatedLastSegmentThrowsStripsSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	void m() throws @Ann IOException {}
}
// === end ===

// === case: annotated_last_segment_with_comments_strips ===
// imports: com.foo.Outer
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
class InputPreferImportAnnotatedLastSegmentWithCommentsStripsSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	void m(/* a */ @Ann /* b */Outer outer) {}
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

	com.foo.@Ann Outer.@Ann Inner field;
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

	com.foo.@Ann Outer.Mid.Inner field;
}
// === end ===

// === case: block_comment_before_break_strips ===
// imports: java.util.Map.Entry
class InputPreferImportBlockCommentBeforeBreakStripsSliceViolation {
	/* owner */ Entry<String, String> entry;
}
// === end ===

// === case: block_comment_own_line_between_segments_strips ===
// imports: java.util.Map.Entry
class InputPreferImportBlockCommentOwnLineBetweenSegmentsStripsSliceViolation {
	/* owner */ Entry<String, String> entry;
}
// === end ===

// === case: block_comment_spanning_lines_inside_name_strips ===
// imports: java.util.List
class InputPreferImportBlockCommentSpanningLinesInsideNameStripsSliceViolation {
	/* first second */ List field;
}
// === end ===

// === case: block_comment_unicode_line_escape_split_name_strips ===
// imports: java.util.List
class InputPreferImportBlockCommentUnicodeLineEscapeSplitNameStripsSliceViolation {
	/* \u000A */ List field;
}
// === end ===

// === case: comment_before_first_segment_strips ===
// imports: java.util.List
class InputPreferImportCommentBeforeFirstSegmentStripsSliceViolation {
	/* c */List field;
}
// === end ===

// === case: comment_inside_after_dot_nested_import_strips ===
// imports: java.util.Map.Entry
class InputPreferImportCommentInsideAfterDotNestedImportStripsSliceViolation {
	/* owner */ Entry<String, String> entry;
}
// === end ===

// === case: comment_inside_after_slash_ending_prefix_spaced_strips ===
class InputPreferImportCommentInsideAfterSlashEndingPrefixSpacedStripsSliceViolation {
	int m(int total) {
		return total / /**/ /* c */ Integer.MAX_VALUE;
	}
}
// === end ===

// === case: comment_inside_after_supplementary_literal_strips ===
// imports: java.util.List
class InputPreferImportCommentInsideAfterSupplementaryLiteralStripsSliceViolation {
	boolean m() {
		return "𠀀".isEmpty() || /* c */ List.of().isEmpty();
	}
}
// === end ===

// === case: comment_inside_after_tight_division_spaced_strips ===
class InputPreferImportCommentInsideAfterTightDivisionSpacedStripsSliceViolation {
	int m(int total) {
		return total / /* c */ Integer.MAX_VALUE;
	}
}
// === end ===

// === case: comment_inside_annotation_type_strips ===
class InputPreferImportCommentInsideAnnotationTypeStripsSliceViolation {
	@/* c */ Deprecated
	void m() {}
}
// === end ===

// === case: comment_inside_annotation_value_strips ===
class InputPreferImportCommentInsideAnnotationValueStripsSliceViolation {
	@interface Cap {
		int value();
	}

	@Cap(/* c */ Integer.MAX_VALUE)
	void m() {}
}
// === end ===

// === case: comment_inside_before_dot_strips ===
// imports: java.util.List
class InputPreferImportCommentInsideBeforeDotStripsSliceViolation {
	/* a */ List field;
}
// === end ===

// === case: comment_inside_cast_strips ===
// imports: java.util.List
class InputPreferImportCommentInsideCastStripsSliceViolation {
	Object m(Object obj) {
		return (/* c */ List<?>) obj;
	}
}
// === end ===

// === case: comment_inside_class_literal_strips ===
// imports: java.util.List
class InputPreferImportCommentInsideClassLiteralStripsSliceViolation {
	Object m() {
		return /* c */ List.class;
	}
}
// === end ===

// === case: comment_inside_column_directive_one_line_skip ===
// imports: java.util.List
// skip-reason: cannot shorten the name: a tool directive comment inside the name cannot be moved without changing what it applies to
class InputPreferImportCommentInsideColumnDirectiveOneLineSkipSliceViolation {
	java.util./* CHECKSTYLE:OFF */List field; /* CHECKSTYLE:ON */
}
// === end ===

// === case: comment_inside_constructor_ref_strips ===
// imports: java.util.function.Supplier
class InputPreferImportCommentInsideConstructorRefStripsSliceViolation {
	Supplier<Object> make = /* c */ StringBuilder::new;
}
// === end ===

// === case: comment_inside_directive_one_line_strips ===
// imports: java.util.List
class InputPreferImportCommentInsideDirectiveOneLineStripsSliceViolation {
	/* NOSONAR */ List field;
}
// === end ===

// === case: comment_inside_every_gap_strips ===
// imports: java.util.List
class InputPreferImportCommentInsideEveryGapStripsSliceViolation {
	/* a */ /* b */ /* c */ /* d */ List field;
}
// === end ===

// === case: comment_inside_field_access_strips ===
class InputPreferImportCommentInsideFieldAccessStripsSliceViolation {
	int m() {
		return /* c */ Integer.MAX_VALUE;
	}
}
// === end ===

// === case: comment_inside_holding_line_comment_marker_strips ===
// imports: java.util.List
class InputPreferImportCommentInsideHoldingLineCommentMarkerStripsSliceViolation {
	/* see // here */ List field;
}
// === end ===

// === case: comment_inside_instanceof_strips ===
// imports: java.util.List
class InputPreferImportCommentInsideInstanceofStripsSliceViolation {
	boolean m(Object obj) {
		return obj instanceof /* c */ List<?>;
	}
}
// === end ===

// === case: comment_inside_java_lang_strips ===
class InputPreferImportCommentInsideJavaLangStripsSliceViolation {
	/* c */ Runnable task;
}
// === end ===

// === case: comment_inside_javadoc_after_modifier_stays_in_front_strips ===
// imports: java.util.List
// imports: java.util.Set
class InputPreferImportCommentInsideJavadocAfterModifierStaysInFrontStripsSliceViolation {
	private /** x */ List a;
	@Deprecated
	/** y */ Set b;
}
// === end ===

// === case: comment_inside_javadoc_and_empty_block_strips ===
// imports: java.util.List
class InputPreferImportCommentInsideJavadocAndEmptyBlockStripsSliceViolation {
	List /** doc */ a;
	/**/ Runnable b;
}
// === end ===

// === case: comment_inside_javadoc_annotated_last_segment_moves_after_name_strips ===
// imports: com.foo.Outer
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
class InputPreferImportCommentInsideJavadocAnnotatedLastSegmentMovesAfterNameStripsSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	@Ann
	Outer /** doc */ field;
}
// === end ===

// === case: comment_inside_javadoc_annotation_on_next_line_moves_after_name_strips ===
// imports: com.foo.Outer
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
class InputPreferImportCommentInsideJavadocAnnotationOnNextLineMovesAfterNameStripsSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	@Ann
	Outer /** doc */ field;
}
// === end ===

// === case: comment_inside_javadoc_expression_statement_stays_in_front_strips ===
// imports: java.util.Collections
// imports: java.util.List
class InputPreferImportCommentInsideJavadocExpressionStatementStaysInFrontStripsSliceViolation {
	void shuffle(List<String> names) {
		/** doc */ Collections.shuffle(names);
	}
}
// === end ===

// === case: comment_inside_javadoc_return_type_moves_after_name_strips ===
// imports: java.util.List
interface InputPreferImportCommentInsideJavadocReturnTypeMovesAfterNameStripsSliceViolation {
	List /* plain */ /** doc */ items();
}
// === end ===

// === case: comment_inside_method_ref_strips ===
class InputPreferImportCommentInsideMethodRefStripsSliceViolation {
	Runnable task = /* c */ Thread::yield;
}
// === end ===

// === case: comment_inside_multi_catch_strips ===
// imports: java.io.IOException
class InputPreferImportCommentInsideMultiCatchStripsSliceViolation {
	void m() {
		try {
			run();
		}
		catch (/* a */ IOException | RuntimeException e) {
			log(e);
		}
	}
}
// === end ===

// === case: comment_inside_new_strips ===
// imports: java.util.ArrayList
class InputPreferImportCommentInsideNewStripsSliceViolation {
	Object field = new /* c */ ArrayList<String>();
}
// === end ===

// === case: comment_inside_record_component_strips ===
// imports: java.util.List
class InputPreferImportCommentInsideRecordComponentStripsSliceViolation {
	record Row(/* c */ List<String> items) {}
}
// === end ===

// === case: comment_inside_static_call_receiver_strips ===
// imports: java.util.List
class InputPreferImportCommentInsideStaticCallReceiverStripsSliceViolation {
	Object m() {
		return /* c */ List.of("a");
	}
}
// === end ===

// === case: comment_inside_throws_strips ===
// imports: java.io.IOException
class InputPreferImportCommentInsideThrowsStripsSliceViolation {
	void m() throws /* c */ IOException {}
}
// === end ===

// === case: comment_inside_two_type_args_one_line_strips ===
// imports: java.util.List
// imports: java.util.Map
// imports: java.util.Set
class InputPreferImportCommentInsideTwoTypeArgsOneLineStripsSliceViolation {
	Map</* a */ List, /* b */ Set> field;
}
// === end ===

// === case: comment_inside_type_witness_receiver_strips ===
// imports: java.util.Collections
class InputPreferImportCommentInsideTypeWitnessReceiverStripsSliceViolation {
	Object m() {
		return /* c */ Collections.<String>emptyList();
	}
}
// === end ===

// === case: comment_inside_varargs_strips ===
class InputPreferImportCommentInsideVarargsStripsSliceViolation {
	void m(/* c */ String... names) {}
}
// === end ===

// === case: comment_inside_wildcard_bound_strips ===
// imports: java.util.List
class InputPreferImportCommentInsideWildcardBoundStripsSliceViolation {
	List<? extends /* c */ Number> field;
}
// === end ===

// === case: comment_outside_after_last_segment_strips ===
// imports: java.util.Map.Entry
class InputPreferImportCommentOutsideAfterLastSegmentStripsSliceViolation {
	Entry/* c */<String, String> entry;
}
// === end ===

// === case: fold_joined_line_exactly_at_budget_strips ===
// imports: java.util.List
class InputPreferImportFoldJoinedLineExactlyAtBudgetStripsSliceViolation {
	Object aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa = List.of("bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb");
}
// === end ===

// === case: line_break_after_dot_nested_import_strips ===
// imports: java.util.Map.Entry
class InputPreferImportLineBreakAfterDotNestedImportStripsSliceViolation {
	Entry<String, String> entry;
}
// === end ===

// === case: line_break_after_modifier_prefix_strips ===
// imports: java.util.List
class InputPreferImportLineBreakAfterModifierPrefixStripsSliceViolation {
	transient List<String> names;
}
// === end ===

// === case: line_break_annotation_at_and_name_split_strips ===
class InputPreferImportLineBreakAnnotationAtAndNameSplitStripsSliceViolation {
	@
	Deprecated
	void m() {}
}
// === end ===

// === case: line_break_before_dot_nested_import_strips ===
// imports: java.util.Map.Entry
class InputPreferImportLineBreakBeforeDotNestedImportStripsSliceViolation {
	Entry<String, String> entry;
}
// === end ===

// === case: line_break_blank_line_inside_strips ===
// imports: java.util.List
class InputPreferImportLineBreakBlankLineInsideStripsSliceViolation {
	List field;
}
// === end ===

// === case: line_break_class_literal_strips ===
// imports: java.util.List
class InputPreferImportLineBreakClassLiteralStripsSliceViolation {
	Object m() {
		return List.class;
	}
}
// === end ===

// === case: line_break_field_access_qualifier_strips ===
class InputPreferImportLineBreakFieldAccessQualifierStripsSliceViolation {
	int m() {
		return Integer.MAX_VALUE;
	}
}
// === end ===

// === case: line_break_java_lang_strips ===
class InputPreferImportLineBreakJavaLangStripsSliceViolation {
	Runnable task;
}
// === end ===

// === case: line_break_last_line_trailing_comment_kept_strips ===
// imports: java.util.List
class InputPreferImportLineBreakLastLineTrailingCommentKeptStripsSliceViolation {
	List field; // kept
}
// === end ===

// === case: line_break_method_ref_strips ===
class InputPreferImportLineBreakMethodRefStripsSliceViolation {
	Runnable task = Thread::yield;
}
// === end ===

// === case: line_break_new_keyword_and_name_split_strips ===
// imports: java.util.ArrayList
class InputPreferImportLineBreakNewKeywordAndNameSplitStripsSliceViolation {
	Object field = new
			ArrayList<String>();
}
// === end ===

// === case: line_break_reflection_dependency_strips ===
// package: com.etk2000.checkstyle.gradle.fix
class InputPreferImportLineBreakReflectionDependencyStripsSliceViolation {
	PreferImportFixer fixer;
}
// === end ===

// === case: line_break_reported_on_continuation_strips ===
// imports: java.util.Map.Entry
class InputPreferImportLineBreakReportedOnContinuationStripsSliceViolation {
	Entry<String, String> entry;
}
// === end ===

// === case: line_break_reported_part_before_dot_strips ===
// imports: com.foo.Outer
class InputPreferImportLineBreakReportedPartBeforeDotStripsSliceViolation {
	Outer<String>.Inner wrapped;
}
// === end ===

// === case: line_break_static_call_receiver_strips ===
// imports: java.util.List
class InputPreferImportLineBreakStaticCallReceiverStripsSliceViolation {
	Object m() {
		return List.of("a");
	}
}
// === end ===

// === case: line_break_suffix_opens_text_block_strips ===
// imports: java.util.List
class InputPreferImportLineBreakSuffixOpensTextBlockStripsSliceViolation {
	Object text = List.of("""
					body
					""");
}
// === end ===

// === case: line_break_supplementary_prefix_continuation_event_strips ===
// imports: java.util.Map.Entry
class InputPreferImportLineBreakSupplementaryPrefixContinuationEventStripsSliceViolation {
	Object m() {
		return "𠀀".isEmpty() ? null : Entry.class;
	}
}
// === end ===

// === case: line_break_three_lines_strips ===
// imports: java.util.List
class InputPreferImportLineBreakThreeLinesStripsSliceViolation {
	List field;
}
// === end ===

// === case: line_break_two_names_bottom_in_place_first_strips ===
// imports: java.util.List
// imports: java.util.Map
// imports: java.util.Set
class InputPreferImportLineBreakTwoNamesBottomInPlaceFirstStripsSliceViolation {
	Map<List, Set> field;
}
// === end ===

// === case: line_break_two_names_fold_first_strips ===
// imports: java.util.List
// imports: java.util.Map
// imports: java.util.Set
class InputPreferImportLineBreakTwoNamesFoldFirstStripsSliceViolation {
	Map<Set, List> field;
}
// === end ===

// === case: line_break_type_witness_receiver_strips ===
// imports: java.util.Collections
class InputPreferImportLineBreakTypeWitnessReceiverStripsSliceViolation {
	Object m() {
		return Collections.<String>emptyList();
	}
}
// === end ===

// === case: line_comment_after_dot_existing_trailing_strips ===
// imports: java.util.Map.Entry
class InputPreferImportLineCommentAfterDotExistingTrailingStripsSliceViolation {
	Entry<String, String> entry; // kept // owner
}
// === end ===

// === case: line_comment_after_dot_merged_trailing_strips ===
// imports: java.util.Map.Entry
class InputPreferImportLineCommentAfterDotMergedTrailingStripsSliceViolation {
	Entry<String, String> entry; // owner
}
// === end ===

// === case: line_comment_inside_reported_part_strips ===
// imports: com.foo.Outer
class InputPreferImportLineCommentInsideReportedPartStripsSliceViolation {
	Outer<String>.Inner wrapped; // pkg
}
// === end ===

// === case: line_comment_own_line_between_segments_strips ===
// imports: java.util.Map.Entry
class InputPreferImportLineCommentOwnLineBetweenSegmentsStripsSliceViolation {
	Entry<String, String> entry; // owner
}
// === end ===

// === case: line_comment_with_closed_block_suffix_strips ===
// imports: java.util.List
class InputPreferImportLineCommentWithClosedBlockSuffixStripsSliceViolation {
	List field; /* closed */ // owner
}
// === end ===

// === case: mixed_comments_split_name_strips ===
// imports: java.util.Map.Entry
class InputPreferImportMixedCommentsSplitNameStripsSliceViolation {
	/* a */ Entry<String, String> entry; // b
}
// === end ===

// === case: split_name_line_comment_unicode_line_escape_skip ===
// imports: java.util.List
// skip-reason: cannot fix: a comment the fix moves is a tool directive or holds an escaped line break, which merging it into one line comment would change
class InputPreferImportSplitNameLineCommentUnicodeLineEscapeSkipSliceViolation {
	java.util. // owner \u000A
			List field;
}
// === end ===

// === case: two_line_comments_three_line_name_strips ===
// imports: java.util.List
class InputPreferImportTwoLineCommentsThreeLineNameStripsSliceViolation {
	List field; // a b
}
// === end ===

// === case: whitespace_one_side_of_dot_strips ===
// imports: java.util.List
// imports: java.util.Set
class InputPreferImportWhitespaceOneSideOfDotStripsSliceViolation {
	List a;
	Set b;
}
// === end ===

// === case: whitespace_split_imported_strips ===
// imports: java.util.List
class InputPreferImportWhitespaceSplitImportedStripsSliceViolation {
	List field;
}
// === end ===

// === case: whitespace_tab_inside_strips ===
// imports: java.util.List
class InputPreferImportWhitespaceTabInsideStripsSliceViolation {
	List field;
}
// === end ===