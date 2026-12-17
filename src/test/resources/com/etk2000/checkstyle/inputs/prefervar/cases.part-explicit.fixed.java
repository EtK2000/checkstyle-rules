// === case: explicit_array_init_annotated_declared_dimension_with_an_argument ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
class InputPreferVarExplicitArrayInitAnnotatedDeclaredDimensionWithAnArgumentSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Ann {
		String value();
	}

	void m() {
		final String @Ann("x") [] declared = {"d"};
		System.out.println(declared.length);
	}
}
// === end ===

// === case: explicit_array_init_annotation_equal_sign ===
class InputPreferVarExplicitArrayInitAnnotationEqualSignSliceViolation {
	void m() {
		@SuppressWarnings("x")
		final String[] arr = {"a"};
	}
}
// === end ===

// === case: explicit_array_init_annotation_equal_sign_var ===
class InputPreferVarExplicitArrayInitAnnotationEqualSignVarSliceViolation {
	void m() {
		@SuppressWarnings("x")
		final String[] arr = {"a"};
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
		@Anno(a = "x", b = @Inner(c = "y"))
		final String[] arr = {"a"};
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
		@Anno(a = "x", b = @Inner(c = "y"))
		final String[] arr = {"a"};
	}
}
// === end ===

// === case: explicit_array_init_annotation_paren_in_string ===
class InputPreferVarExplicitArrayInitAnnotationParenInStringSliceViolation {
	void m() {
		@SuppressWarnings("(")
		final String[] arr = {"a"};
	}
}
// === end ===

// === case: explicit_array_init_c_style_name_spelled_var ===
class InputPreferVarExplicitArrayInitCStyleNameSpelledVarSliceViolation {
	void m() {
		final String[] var = {"a"};
		System.out.println(var.length);
	}
}
// === end ===

// === case: explicit_array_init_c_style_typed_matching ===
class InputPreferVarExplicitArrayInitCStyleTypedMatchingSliceViolation {
	void m() {
		final String[] values = {"a"};
		final int[][] grid = {{1}};
		System.out.println(values.length + grid.length);
	}
}
// === end ===

// === case: explicit_array_init_comment_equals_before_assignment ===
class InputPreferVarExplicitArrayInitCommentEqualsBeforeAssignmentSliceViolation {
	void m() {
		final String[] /* = */ arr = {"a"};
	}
}
// === end ===

// === case: explicit_array_init_method_call_arg ===
class InputPreferVarExplicitArrayInitMethodCallArgSliceViolation {
	void m() {
		final var result = String.join(",", "a", "b");
	}
}
// === end ===

// === case: explicit_array_init_method_call_arg_non_final_local ===
class InputPreferVarExplicitArrayInitMethodCallArgNonFinalLocalSliceViolation {
	void m() {
		final var result = String.join(",", "a", "b");
	}
}
// === end ===

// === case: explicit_array_init_primitive_element_into_a_supertype_warns ===
class InputPreferVarExplicitArrayInitPrimitiveElementIntoASupertypeWarnsSliceViolation {
	void m() {
		final Object[] rows = new int[][]{{1}};
		final Object[] cStyleRows = new int[][]{{1}};
		final Cloneable cloneable = new int[]{1};
		System.out.println(rows.length + cStyleRows.length + cloneable.hashCode());
	}
}
// === end ===

// === case: explicit_array_init_qualified_declared_and_new_type ===
// imports: java.util.Date
class InputPreferVarExplicitArrayInitQualifiedDeclaredAndNewTypeSliceViolation {
	void m() {
		final String[] both = {"b"};
		final String[] cStyle = {"c"};
		final Date[] dates = {new Date()};
		System.out.println(both.length + cStyle.length + dates.length);
	}
}
// === end ===

// === case: explicit_array_init_qualified_declared_type ===
class InputPreferVarExplicitArrayInitQualifiedDeclaredTypeSliceViolation {
	void m() {
		final String[] qualified = {"a"};
		final String[] simple = {"b"};
		System.out.println(qualified.length + simple.length);
	}
}
// === end ===

// === case: explicit_array_init_qualified_new_type ===
class InputPreferVarExplicitArrayInitQualifiedNewTypeSliceViolation {
	void m() {
		final String[] a = {"a"};
	}
}
// === end ===

// === case: explicit_array_init_supertype_element_with_more_dimensions_warns ===
class InputPreferVarExplicitArrayInitSupertypeElementWithMoreDimensionsWarnsSliceViolation {
	void m() {
		final Object[] rows = new Object[][]{{1}};
		final Object[] cStyleRows = new Object[][]{{1}};
		System.out.println(rows.length + cStyleRows.length);
	}
}
// === end ===