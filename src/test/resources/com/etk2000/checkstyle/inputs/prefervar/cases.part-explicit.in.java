package com.etk2000.checkstyle.inputs.prefervar;

// === case: explicit_array_init_annotated_creation_type ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// skip-reason: cannot rewrite the declaration: a comment, parenthesis, annotation or spacing in the array declaration would be lost or misread
class InputPreferVarExplicitArrayInitAnnotatedCreationTypeSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Ann {
	}

	void m() {
		final String[] element = new @Ann String[]{"a"}; // violation: Use an implicit array initializer ('Type[] x = {...}') instead of 'new Type[]{...}'.
		final String[] dimension = new String @Ann []{"b"}; // violation: Use an implicit array initializer ('Type[] x = {...}') instead of 'new Type[]{...}'.
		System.out.println(element.length + dimension.length);
	}
}
// === end ===

// === case: explicit_array_init_annotated_declared_dimension ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
class InputPreferVarExplicitArrayInitAnnotatedDeclaredDimensionSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Ann {
	}

	void m() {
		final String @Ann [] declared = new String[]{"d"}; // violation: Use an implicit array initializer ('Type[] x = {...}') instead of 'new Type[]{...}'.
		System.out.println(declared.length);
	}
}
// === end ===

// === case: explicit_array_init_annotated_declared_dimension_with_an_argument ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
class InputPreferVarExplicitArrayInitAnnotatedDeclaredDimensionWithAnArgumentSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Ann {
		String value();
	}

	void m() {
		final String @Ann(value = "x") [] declared = new String[]{"d"}; // violation: Use an implicit array initializer ('Type[] x = {...}') instead of 'new Type[]{...}'.
		System.out.println(declared.length);
	}
}
// === end ===

// === case: explicit_array_init_annotation_equal_sign ===
class InputPreferVarExplicitArrayInitAnnotationEqualSignSliceViolation {
	void m() {
		@SuppressWarnings(value = "x") String[] arr = new String[]{"a"}; // violation: Use an implicit array initializer ('Type[] x = {...}') instead of 'new Type[]{...}'.
	}
}
// === end ===

// === case: explicit_array_init_annotation_equal_sign_var ===
class InputPreferVarExplicitArrayInitAnnotationEqualSignVarSliceViolation {
	void m() {
		@SuppressWarnings(value = "x") var arr = new String[]{"a"}; // violation: Use an implicit array initializer ('Type[] x = {...}') instead of 'new Type[]{...}'.
	}
}
// === end ===

// === case: explicit_array_init_annotation_nested_equal_sign ===
class InputPreferVarExplicitArrayInitAnnotationNestedEqualSignSliceViolation {
	@interface Anno {
		String a();
		Inner b();
	}

	@interface Inner {
		String c();
	}

	void m() {
		@Anno(a = "x", b = @Inner(c = "y")) String[] arr = new String[]{"a"}; // violation: Use an implicit array initializer ('Type[] x = {...}') instead of 'new Type[]{...}'.
	}
}
// === end ===

// === case: explicit_array_init_annotation_nested_equal_sign_var ===
class InputPreferVarExplicitArrayInitAnnotationNestedEqualSignVarSliceViolation {
	@interface Anno {
		String a();
		Inner b();
	}

	@interface Inner {
		String c();
	}

	void m() {
		@Anno(a = "x", b = @Inner(c = "y")) var arr = new String[]{"a"}; // violation: Use an implicit array initializer ('Type[] x = {...}') instead of 'new Type[]{...}'.
	}
}
// === end ===

// === case: explicit_array_init_annotation_on_previous_line ===
// imports: javax.annotation.Nonnull
class InputPreferVarExplicitArrayAnnotationOnPreviousLineSliceViolation {
	void m() {
		@Nonnull
		final String[] names = new String[]{"a", "b"}; // violation: Use an implicit array initializer ('Type[] x = {...}') instead of 'new Type[]{...}'.
	}
}
// === end ===

// === case: explicit_array_init_annotation_paren_in_string ===
class InputPreferVarExplicitArrayInitAnnotationParenInStringSliceViolation {
	void m() {
		@SuppressWarnings("(") String[] arr = new String[]{"a"}; // violation: Use an implicit array initializer ('Type[] x = {...}') instead of 'new Type[]{...}'.
	}
}
// === end ===

// === case: explicit_array_init_boxed_typed_matching ===
class InputPreferVarExplicitArrayInitBoxedTypedMatchingSliceViolation {
	void m() {
		final Integer[] boxed = new Integer[]{1}; // violation: Use an implicit array initializer ('Type[] x = {...}') instead of 'new Type[]{...}'.
		System.out.println(boxed.length);
	}
}
// === end ===

// === case: explicit_array_init_brace_in_comment ===
// skip-reason: cannot rewrite the declaration: a comment, parenthesis, annotation or spacing in the array declaration would be lost or misread
class InputPreferVarExplicitArrayInitBraceInCommentSliceViolation {
	void m() {
		final var values = new String[] /* {"z"} */ {"a"}; // violation: Use an implicit array initializer ('Type[] x = {...}') instead of 'new Type[]{...}'.
		System.out.println(values.length);
	}
}
// === end ===

// === case: explicit_array_init_c_style_name_spelled_var ===
class InputPreferVarExplicitArrayInitCStyleNameSpelledVarSliceViolation {
	void m() {
		String var[] = new String[]{"a"}; // violation: Use an implicit array initializer ('Type[] x = {...}') instead of 'new Type[]{...}'.
		System.out.println(var.length);
	}
}
// === end ===

// === case: explicit_array_init_c_style_typed_matching ===
class InputPreferVarExplicitArrayInitCStyleTypedMatchingSliceViolation {
	void m() {
		final String values[] = new String[]{"a"}; // violation: Use an implicit array initializer ('Type[] x = {...}') instead of 'new Type[]{...}'.
		final int[] grid[] = new int[][]{{1}}; // violation: Use an implicit array initializer ('Type[] x = {...}') instead of 'new Type[]{...}'.
		System.out.println(values.length + grid.length);
	}
}
// === end ===

// === case: explicit_array_init_comment_before_name_explicit_type ===
class InputPreferVarExplicitArrayInitCommentBeforeNameExplicitTypeSliceViolation {
	void m() {
		final String[] /* keep */ arr = new String[]{"a"}; // violation: Use an implicit array initializer ('Type[] x = {...}') instead of 'new Type[]{...}'.
		System.out.println(arr.length);
	}
}
// === end ===

// === case: explicit_array_init_comment_before_name_var ===
class InputPreferVarExplicitArrayInitCommentBeforeNameVarSliceViolation {
	void m() {
		final var /* keep */ arr = new String[]{"a"}; // violation: Use an implicit array initializer ('Type[] x = {...}') instead of 'new Type[]{...}'.
		System.out.println(arr.length);
	}
}
// === end ===

// === case: explicit_array_init_comment_between_equals_and_new ===
// skip-reason: cannot rewrite the declaration: a comment, parenthesis, annotation or spacing in the array declaration would be lost or misread
class InputPreferVarExplicitArrayInitCommentBetweenEqualsAndNewSliceViolation {
	void m() {
		final int[] values = /* keep */ new int[]{1}; // violation: Use an implicit array initializer ('Type[] x = {...}') instead of 'new Type[]{...}'.
		System.out.println(values.length);
	}
}
// === end ===

// === case: explicit_array_init_comment_equals_before_assignment ===
class InputPreferVarExplicitArrayInitCommentEqualsBeforeAssignmentSliceViolation {
	void m() {
		String[] /* = */ arr = new String[]{"a"}; // violation: Use an implicit array initializer ('Type[] x = {...}') instead of 'new Type[]{...}'.
	}
}
// === end ===

// === case: explicit_array_init_comment_inside_declared_brackets ===
// skip-reason: cannot rewrite the declaration: a comment, parenthesis, annotation or spacing in the array declaration would be lost or misread
class InputPreferVarExplicitArrayInitCommentInsideDeclaredBracketsSliceViolation {
	void m() {
		final String[/* c */] names = new String[]{"a"}; // violation: Use an implicit array initializer ('Type[] x = {...}') instead of 'new Type[]{...}'.
		System.out.println(names.length);
	}
}
// === end ===

// === case: explicit_array_init_creation_type_on_a_later_line ===
// skip-reason: cannot rewrite the declaration: the explicit array initializer does not resolve on the reported line
class InputPreferVarExplicitArrayInitCreationTypeOnALaterLineSliceViolation {
	void m() {
		final int[] values = new // violation: Use an implicit array initializer ('Type[] x = {...}') instead of 'new Type[]{...}'.
				int[]{1};
		System.out.println(values.length);
	}
}
// === end ===

// === case: explicit_array_init_dimensions_on_a_later_line ===
// skip-reason: cannot rewrite the declaration: the explicit array initializer does not resolve on the reported line
class InputPreferVarExplicitArrayInitDimensionsOnALaterLineSliceViolation {
	void m() {
		final int[] values = new int // violation: Use an implicit array initializer ('Type[] x = {...}') instead of 'new Type[]{...}'.
				[]{1};
		System.out.println(values.length);
	}
}
// === end ===

// === case: explicit_array_init_empty_typed ===
class InputPreferVarExplicitArrayInitEmptyTypedSliceViolation {
	void m() {
		final String[] a = new String[]{}; // violation: Use an implicit array initializer ('Type[] x = {...}') instead of 'new Type[]{...}'.
	}
}
// === end ===

// === case: explicit_array_init_empty_var ===
class InputPreferVarExplicitArrayInitEmptyVarSliceViolation {
	void m() {
		final var a = new String[]{}; // violation: Use an implicit array initializer ('Type[] x = {...}') instead of 'new Type[]{...}'.
	}
}
// === end ===

// === case: explicit_array_init_for_init_single_declarator ===
class InputPreferVarExplicitArrayInitForInitSingleDeclaratorSliceViolation {
	void m() {
		for (int[] counter = new int[]{0}; counter[0] < 3; ++counter[0]) // violation: Use an implicit array initializer ('Type[] x = {...}') instead of 'new Type[]{...}'.
			System.out.println(counter[0]);
		for (var limit = new int[]{3}; limit[0] > 0; --limit[0]) // violation: Use an implicit array initializer ('Type[] x = {...}') instead of 'new Type[]{...}'.
			System.out.println(limit[0]);
	}
}
// === end ===

// === case: explicit_array_init_generic_type ===
// imports: java.util.List
class InputPreferVarExplicitArrayInitGenericTypeSliceViolation {
	void m(List<String> list) {
		final var a = new List<?>[]{list}; // violation: Use an implicit array initializer ('Type[] x = {...}') instead of 'new Type[]{...}'.
		System.out.println(a.length);
	}
}
// === end ===

// === case: explicit_array_init_generic_type_with_two_wildcards ===
// imports: java.util.Map
class InputPreferVarExplicitArrayInitGenericTypeWithTwoWildcardsSliceViolation {
	void m(Map<String, Integer> map) {
		final var maps = new Map<?, ?>[]{map}; // violation: Use an implicit array initializer ('Type[] x = {...}') instead of 'new Type[]{...}'.
		System.out.println(maps.length);
	}
}
// === end ===

// === case: explicit_array_init_list_of ===
// imports: java.util.List
class InputPreferVarExplicitArrayInitListOfSliceViolation {
	void m() {
		final Object[] a = List.of(new Object[]{"a"}).toArray(); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
	}
}
// === end ===

// === case: explicit_array_init_method_call_arg ===
class InputPreferVarExplicitArrayInitMethodCallArgSliceViolation {
	void m() {
		final String result = String.join(",", new String[]{"a", "b"}); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
	}
}
// === end ===

// === case: explicit_array_init_method_call_arg_non_final_local ===
class InputPreferVarExplicitArrayInitMethodCallArgNonFinalLocalSliceViolation {
	void m() {
		String result = String.join(",", new String[]{"a", "b"}); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
	}
}
// === end ===

// === case: explicit_array_init_multi_arg_method_call ===
// imports: java.util.List
class InputPreferVarExplicitArrayInitMultiArgMethodCallSliceViolation {
	void m() {
		final Object[] a = List.of(new int[]{1}, new int[]{2}).toArray(); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
	}
}
// === end ===

// === case: explicit_array_init_multi_dim ===
class InputPreferVarExplicitArrayInitMultiDimSliceViolation {
	void m() {
		final int[][] m = new int[][]{{1}}; // violation: Use an implicit array initializer ('Type[] x = {...}') instead of 'new Type[]{...}'.
	}
}
// === end ===

// === case: explicit_array_init_multi_space ===
class InputPreferVarExplicitArrayInitMultiSpaceSliceViolation {
	void m() {
		final String[] a =   new String[]{"a"}; // violation: Use an implicit array initializer ('Type[] x = {...}') instead of 'new Type[]{...}'.
	}
}
// === end ===

// === case: explicit_array_init_multi_var_warns ===
class InputPreferVarExplicitArrayInitMultiVarWarnsSliceViolation {
	void m() {
		final int[] same = new int[]{1}, other = new int[]{2}; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		final Object[] wide = new String[]{"a"}, boxes = new Integer[]{1}; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		for (int[] a = new int[]{1}, b = new int[]{2}; a.length < b.length; ++a[0]) // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
			System.out.println(a[0]);
		System.out.println(same.length + other.length + wide.length + boxes.length);
	}
}
// === end ===

// === case: explicit_array_init_name_on_a_later_line ===
// skip-reason: cannot rewrite the declaration: the explicit array initializer does not resolve on the reported line
class InputPreferVarExplicitArrayInitNameOnALaterLineSliceViolation {
	void m() {
		final String[] // violation: Use an implicit array initializer ('Type[] x = {...}') instead of 'new Type[]{...}'.
				names = new String[]{"a"};
		System.out.println(names.length);
	}
}
// === end ===

// === case: explicit_array_init_nested_creation_element ===
class InputPreferVarExplicitArrayInitNestedCreationElementSliceViolation {
	void m() {
		final Object[] nested = new Object[]{new int[]{1}}; // violation: Use an implicit array initializer ('Type[] x = {...}') instead of 'new Type[]{...}'.
		System.out.println(nested.length);
	}
}
// === end ===

// === case: explicit_array_init_new_on_a_later_line ===
// skip-reason: cannot rewrite the declaration: the explicit array initializer does not resolve on the reported line
class InputPreferVarExplicitArrayInitNewOnALaterLineSliceViolation {
	void m() {
		final String[] names = // violation: Use an implicit array initializer ('Type[] x = {...}') instead of 'new Type[]{...}'.
				new String[]{"a"};
		System.out.println(names.length);
	}
}
// === end ===

// === case: explicit_array_init_non_final_typed_matching ===
class InputPreferVarExplicitArrayInitNonFinalTypedMatchingSliceViolation {
	void m() {
		String[] names = new String[]{"a"}; // violation: Use an implicit array initializer ('Type[] x = {...}') instead of 'new Type[]{...}'.
		names = new String[]{"b"};
		System.out.println(names.length);
	}
}
// === end ===

// === case: explicit_array_init_object_typed_matching ===
class InputPreferVarExplicitArrayInitObjectTypedMatchingSliceViolation {
	void m() {
		final Object[] values = new Object[]{"a", 1}; // violation: Use an implicit array initializer ('Type[] x = {...}') instead of 'new Type[]{...}'.
		final Object[][] rows = new Object[][]{{1}}; // violation: Use an implicit array initializer ('Type[] x = {...}') instead of 'new Type[]{...}'.
		System.out.println(values.length + rows.length);
	}
}
// === end ===

// === case: explicit_array_init_parenthesized_typed ===
// skip-reason: cannot rewrite the declaration: a comment, parenthesis, annotation or spacing in the array declaration would be lost or misread
class InputPreferVarExplicitArrayInitParenthesizedTypedSliceViolation {
	void m() {
		final int[] wrapped = (new int[]{1}); // violation: Use an implicit array initializer ('Type[] x = {...}') instead of 'new Type[]{...}'.
		System.out.println(wrapped.length);
	}
}
// === end ===

// === case: explicit_array_init_primitive_element_into_a_supertype_warns ===
class InputPreferVarExplicitArrayInitPrimitiveElementIntoASupertypeWarnsSliceViolation {
	void m() {
		final Object[] rows = new int[][]{{1}}; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		final Object cStyleRows[] = new int[][]{{1}}; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		final Cloneable cloneable = new int[]{1}; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(rows.length + cStyleRows.length + cloneable.hashCode());
	}
}
// === end ===

// === case: explicit_array_init_primitive_typed_matching ===
class InputPreferVarExplicitArrayInitPrimitiveTypedMatchingSliceViolation {
	void m() {
		final int[] plain = new int[]{1, 2}; // violation: Use an implicit array initializer ('Type[] x = {...}') instead of 'new Type[]{...}'.
		final int[] commented = new int[]{1, 2} /* c */; // violation: Use an implicit array initializer ('Type[] x = {...}') instead of 'new Type[]{...}'.
		final int[] spanning = new int[]{ // violation: Use an implicit array initializer ('Type[] x = {...}') instead of 'new Type[]{...}'.
			1, 2
		};
		System.out.println(plain.length + commented.length + spanning.length);
	}
}
// === end ===

// === case: explicit_array_init_qualified_declared_and_new_type ===
class InputPreferVarExplicitArrayInitQualifiedDeclaredAndNewTypeSliceViolation {
	void m() {
		final java.lang.String[] both = new java.lang.String[]{"b"}; // violation: Use an implicit array initializer ('Type[] x = {...}') instead of 'new Type[]{...}'.
		final java.lang.String cStyle[] = new java.lang.String[]{"c"}; // violation: Use an implicit array initializer ('Type[] x = {...}') instead of 'new Type[]{...}'.
		final java.util.Date[] dates = new java.util.Date[]{new java.util.Date()}; // violation: Use an implicit array initializer ('Type[] x = {...}') instead of 'new Type[]{...}'.
		System.out.println(both.length + cStyle.length + dates.length);
	}
}
// === end ===

// === case: explicit_array_init_qualified_declared_type ===
class InputPreferVarExplicitArrayInitQualifiedDeclaredTypeSliceViolation {
	void m() {
		final java.lang.String[] qualified = new String[]{"a"}; // violation: Use an implicit array initializer ('Type[] x = {...}') instead of 'new Type[]{...}'.
		final String[] simple = new java.lang.String[]{"b"}; // violation: Use an implicit array initializer ('Type[] x = {...}') instead of 'new Type[]{...}'.
		System.out.println(qualified.length + simple.length);
	}
}
// === end ===

// === case: explicit_array_init_qualified_new_type ===
class InputPreferVarExplicitArrayInitQualifiedNewTypeSliceViolation {
	void m() {
		final var a = new java.lang.String[]{"a"}; // violation: Use an implicit array initializer ('Type[] x = {...}') instead of 'new Type[]{...}'.
	}
}
// === end ===

// === case: explicit_array_init_raw_declared_type ===
// imports: java.util.List
class InputPreferVarExplicitArrayInitRawDeclaredTypeSliceViolation {
	void m(List<String> list) {
		final List[] raws = new List[]{list}; // violation: Use an implicit array initializer ('Type[] x = {...}') instead of 'new Type[]{...}'.
		System.out.println(raws.length);
	}
}
// === end ===

// === case: explicit_array_init_space_before_brace ===
class InputPreferVarExplicitArrayInitSpaceBeforeBraceSliceViolation {
	void m() {
		final String[] values = new String[] {"a"}; // violation: Use an implicit array initializer ('Type[] x = {...}') instead of 'new Type[]{...}'.
		System.out.println(values.length);
	}
}
// === end ===

// === case: explicit_array_init_spacing_inside_the_creation ===
// skip-reason: cannot rewrite the declaration: a comment, parenthesis, annotation or spacing in the array declaration would be lost or misread
class InputPreferVarExplicitArrayInitSpacingInsideTheCreationSliceViolation {
	void m() {
		final String[] spaced = new String [] {"a"}; // violation: Use an implicit array initializer ('Type[] x = {...}') instead of 'new Type[]{...}'.
		final int[] tabbed = new	int[]{1}; // violation: Use an implicit array initializer ('Type[] x = {...}') instead of 'new Type[]{...}'.
		System.out.println(spaced.length + tabbed.length);
	}
}
// === end ===

// === case: explicit_array_init_split_across_lines ===
// skip-reason: cannot rewrite the declaration: the explicit array initializer does not resolve on the reported line
class InputPreferVarExplicitArrayInitSplitAcrossLinesSliceViolation {
	void m() {
		final int[] values = new int[] // violation: Use an implicit array initializer ('Type[] x = {...}') instead of 'new Type[]{...}'.
				{1, 2, 3};
		System.out.println(values.length);
	}
}
// === end ===

// === case: explicit_array_init_supertype_element_with_more_dimensions_warns ===
class InputPreferVarExplicitArrayInitSupertypeElementWithMoreDimensionsWarnsSliceViolation {
	void m() {
		final Object[] rows = new Object[][]{{1}}; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		final Object cStyleRows[] = new Object[][]{{1}}; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(rows.length + cStyleRows.length);
	}
}
// === end ===

// === case: explicit_array_init_supplementary_type_name ===
class InputPreferVarExplicitArrayInitSupplementaryTypeNameSliceViolation {
	static class Fo𝛼o {}

	void m() {
		final var a = new Fo𝛼o[]{new Fo𝛼o()}; // violation: Use an implicit array initializer ('Type[] x = {...}') instead of 'new Type[]{...}'.
		System.out.println(a.length);
	}
}
// === end ===

// === case: explicit_array_init_supplementary_var_name ===
class InputPreferVarExplicitArrayInitSupplementaryVarNameSliceViolation {
	void m() {
		final var 𝛼a = new String[]{"x"}; // violation: Use an implicit array initializer ('Type[] x = {...}') instead of 'new Type[]{...}'.
		System.out.println(𝛼a.length);
	}
}
// === end ===

// === case: explicit_array_init_ternary ===
class InputPreferVarExplicitArrayInitTernarySliceViolation {
	void m(boolean cond) {
		final int[] a = cond ? new int[]{1} : new int[]{2}; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
	}
}
// === end ===

// === case: explicit_array_init_type_arguments_on_a_later_line ===
// imports: java.util.List
// skip-reason: cannot rewrite the declaration: the explicit array initializer does not resolve on the reported line
class InputPreferVarExplicitArrayInitTypeArgumentsOnALaterLineSliceViolation {
	void m(List<String> list) {
		final var lists = new List< // violation: Use an implicit array initializer ('Type[] x = {...}') instead of 'new Type[]{...}'.
				?>[]{list};
		System.out.println(lists.length);
	}
}
// === end ===

// === case: explicit_array_init_typed_matching ===
class InputPreferVarExplicitArrayInitTypedMatchingSliceViolation {
	void m() {
		final String[] a = new String[]{"a"}; // violation: Use an implicit array initializer ('Type[] x = {...}') instead of 'new Type[]{...}'.
	}
}
// === end ===

// === case: explicit_array_init_var_multi_dim ===
class InputPreferVarExplicitArrayInitVarMultiDimSliceViolation {
	void m() {
		final var rows = new int[][]{{1}}; // violation: Use an implicit array initializer ('Type[] x = {...}') instead of 'new Type[]{...}'.
		System.out.println(rows.length);
	}
}
// === end ===

// === case: explicit_array_init_var_separated_by_a_comment ===
class InputPreferVarExplicitArrayInitVarSeparatedByACommentSliceViolation {
	void m() {
		final var/* keep */arr = new String[]{"a"}; // violation: Use an implicit array initializer ('Type[] x = {...}') instead of 'new Type[]{...}'.
		System.out.println(arr.length);
	}
}
// === end ===

// === case: explicit_array_init_var_to_primitive ===
class InputPreferVarExplicitArrayInitVarToPrimitiveSliceViolation {
	void m() {
		final var a = new int[]{1, 2}; // violation: Use an implicit array initializer ('Type[] x = {...}') instead of 'new Type[]{...}'.
	}
}
// === end ===

// === case: explicit_array_init_var_to_string ===
class InputPreferVarExplicitArrayInitVarToStringSliceViolation {
	void m() {
		final var a = new String[]{"a"}; // violation: Use an implicit array initializer ('Type[] x = {...}') instead of 'new Type[]{...}'.
	}
}
// === end ===

// === case: explicit_type_arguments_in_initializer ===
// imports: java.util.HashMap
// imports: java.util.Map
class InputPreferVarExplicitTypeArgumentsInInitializerSliceViolation {
	void m() {
		final Map<String, Integer> counts = new HashMap<String, Integer>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(counts);
	}
}
// === end ===

// === case: explicit_type_arguments_in_initializer_exact ===
// imports: java.util.HashMap
class InputPreferVarExplicitTypeArgumentsInInitializerExactSliceViolation {
	void m() {
		final HashMap<String, Integer> counts = new HashMap<String, Integer>(); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		System.out.println(counts);
	}
}
// === end ===