package com.etk2000.checkstyle.inputs.redundantequalitybranch;

// === case: decl_array_type_differs_bare_collapses ===
class InputRedundantEqualityDeclArrayTypeDiffersSliceViolation {
	Object m(Object[] a, Object[] b) {
		final Object[] r;
		r = b;
		return r;
	}
}
// === end ===

// === case: decl_array_type_matches_return_collapses ===
class InputRedundantEqualityDeclArrayTypeMatchesReturnSliceViolation {
	int[] m(int[] a, int[] b) {
		return b;
	}
}
// === end ===

// === case: decl_generic_type_args_differ_bare_collapses ===
class InputRedundantEqualityDeclGenericTypeArgsDifferSliceViolation {
	Comparable<? extends Number> m(Comparable<Integer> a, Comparable<Integer> b) {
		final Comparable<Integer> r;
		r = b;
		return r;
	}
}
// === end ===

// === case: decl_generic_type_matches_return_collapses ===
class InputRedundantEqualityDeclGenericTypeMatchesReturnSliceViolation {
	Comparable<String> m(Comparable<String> a, Comparable<String> b) {
		return b;
	}
}
// === end ===

// === case: decl_nested_wildcard_matches_collapses ===
class InputRedundantEqualityDeclNestedWildcardMatchesSliceViolation {
	Comparable<Comparable<? super Integer>> m(Comparable<Comparable<? super Integer>> a, Comparable<Comparable<? super Integer>> b) {
		return b;
	}
}
// === end ===

// === case: decl_qualified_type_dots_collision_bare_collapses ===
class InputRedundantEqualityDeclQualifiedTypeDotsCollisionSliceViolation {
	static class A {
		static class BC extends AB.C {
		}
	}

	static class AB {
		static class C {
		}
	}

	AB.C m(A.BC a, A.BC b) {
		final A.BC r;
		r = b;
		return r;
	}
}
// === end ===

// === case: decl_qualified_type_matches_return_collapses ===
class InputRedundantEqualityDeclQualifiedTypeMatchesReturnSliceViolation {
	static class Outer {
		static class Inner {
		}
	}

	Outer.Inner m(Outer.Inner a, Outer.Inner b) {
		return b;
	}
}
// === end ===

// === case: decl_simple_reference_type_matches_collapses ===
class InputRedundantEqualityDeclSimpleReferenceTypeMatchesSliceViolation {
	Object m(Object a, Object b) {
		return b;
	}
}
// === end ===

// === case: decl_type_annotated_matches_collapses ===
class InputRedundantEqualityDeclTypeAnnotatedMatchesSliceViolation {
	Comparable<@A String> m(Comparable<@A String> a, Comparable<@A String> b) {
		return b;
	}
}
// === end ===

// === case: decl_type_annotation_differs_bare_collapses ===
class InputRedundantEqualityDeclTypeAnnotationDiffersSliceViolation {
	Comparable<String> m(Comparable<@A String> a, Comparable<@A String> b) {
		final Comparable<@A String> r;
		r = b;
		return r;
	}
}
// === end ===

// === case: decl_wildcard_bound_differs_bare_collapses ===
class InputRedundantEqualityDeclWildcardBoundDiffersSliceViolation {
	Comparable<?> m(Comparable<? extends Number> a, Comparable<? extends Number> b) {
		final Comparable<? extends Number> r;
		r = b;
		return r;
	}
}
// === end ===