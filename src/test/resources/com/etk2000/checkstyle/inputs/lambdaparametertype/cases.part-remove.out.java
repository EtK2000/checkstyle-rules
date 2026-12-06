package com.etk2000.checkstyle.inputs.lambdaparametertype;

// === case: remove_type_all_primitive_types ===
class InputLambdaParamRemoveTypeAllPrimitiveTypesSliceViolation {
	interface F {
		int apply(boolean a, byte b, char c, double d, float e, long g, short h);
	}

	void m() {
		final F f = (a, b, c, d, e, g, h) -> 0;
	}
}
// === end ===

// === case: remove_type_c_style_array_interior_space ===
// imports: java.util.function.ObjIntConsumer
class InputLambdaParamRemoveTypeCStyleArrayInteriorSpaceSliceViolation {
	void m() {
		final ObjIntConsumer<int[]> c = (a, y) -> {};
	}
}
// === end ===

// === case: remove_type_c_style_array_last ===
class InputLambdaParamRemoveTypeCStyleArrayLastSliceViolation {
	interface F {
		void accept(int a, int[] y);
	}

	void m() {
		final F c = (a, y) -> {};
	}
}
// === end ===

// === case: remove_type_c_style_array_middle ===
class InputLambdaParamRemoveTypeCStyleArrayMiddleSliceViolation {
	interface F {
		void accept(int a, int[] b, int c);
	}

	void m() {
		final F t = (a, b, c) -> {};
	}
}
// === end ===

// === case: remove_type_c_style_array_multi ===
// imports: java.util.function.ObjIntConsumer
class InputLambdaParamRemoveTypeCStyleArrayMultiSliceViolation {
	void m() {
		final ObjIntConsumer<int[]> c = (a, y) -> {};
	}
}
// === end ===

// === case: remove_type_c_style_array_multidim ===
// imports: java.util.function.ObjIntConsumer
class InputLambdaParamRemoveTypeCStyleArrayMultidimSliceViolation {
	void m() {
		final ObjIntConsumer<int[][]> c = (a, y) -> {};
	}
}
// === end ===

// === case: remove_type_c_style_array_single ===
// imports: java.util.function.Consumer
class InputLambdaParamRemoveTypeCStyleArraySingleSliceViolation {
	void m() {
		final Consumer<int[]> c = a -> {};
	}
}
// === end ===

// === case: remove_type_c_style_array_space_before_bracket ===
// imports: java.util.function.ObjIntConsumer
class InputLambdaParamRemoveTypeCStyleArraySpaceBeforeBracketSliceViolation {
	void m() {
		final ObjIntConsumer<int[]> c = (a, y) -> {};
	}
}
// === end ===

// === case: remove_type_c_style_array_tab_before_name ===
// imports: java.util.function.ObjIntConsumer
class InputLambdaParamRemoveTypeCStyleArrayTabBeforeNameSliceViolation {
	void m() {
		final ObjIntConsumer<int[]> c = (a, y) -> {};
	}
}
// === end ===

// === case: remove_type_c_style_array_with_java_style_type ===
// imports: java.util.function.ObjIntConsumer
class InputLambdaParamRemoveTypeCStyleArrayWithJavaStyleTypeSliceViolation {
	void m() {
		final ObjIntConsumer<int[][]> c = (a, y) -> {};
	}
}
// === end ===

// === case: remove_type_c_style_array_with_java_style_type_spaced ===
// imports: java.util.function.ObjIntConsumer
class InputLambdaParamRemoveTypeCStyleArrayWithJavaStyleTypeSpacedSliceViolation {
	void m() {
		final ObjIntConsumer<int[][]> c = (a, y) -> {};
	}
}
// === end ===

// === case: remove_type_c_style_mixed_with_java_style ===
// imports: java.util.function.BiConsumer
class InputLambdaParamRemoveTypeCStyleMixedWithJavaStyleSliceViolation {
	void m() {
		final BiConsumer<int[], int[]> c = (a, b) -> {};
	}
}
// === end ===

// === case: remove_type_c_style_object_array ===
// imports: java.util.function.BiConsumer
class InputLambdaParamRemoveTypeCStyleObjectArraySliceViolation {
	void m() {
		final BiConsumer<String[], String> c = (a, y) -> {};
	}
}
// === end ===

// === case: remove_type_generic_array_param ===
// imports: java.util.Map
class InputLambdaParamRemoveTypeGenericArrayParamSliceViolation {
	interface F {
		int apply(Map<String, Integer> m, Integer[] x);
	}

	void m() {
		final F c = (m, x) -> 0;
	}
}
// === end ===

// === case: remove_type_generic_factory_argument_with_a_target ===
// imports: java.util.Comparator
class InputLambdaParamRemoveTypeGenericFactoryArgumentWithATargetSliceViolation {
	void m() {
		final Comparator<String> c = Comparator.comparing(s -> s.length());
	}
}
// === end ===

// === case: remove_type_generic_param_with_comma ===
// imports: java.util.Map
class InputLambdaParamRemoveTypeGenericParamWithCommaSliceViolation {
	interface F {
		int apply(Map<String, Integer> m, Integer x);
	}

	void m() {
		final F c = (m, x) -> m.size() + x;
	}
}
// === end ===

// === case: remove_type_generic_single_param ===
// imports: java.util.Map
class InputLambdaParamRemoveTypeGenericSingleParamSliceViolation {
	interface F {
		int apply(Map<String, Integer> m);
	}

	void m() {
		final F c = m -> m.size();
	}
}
// === end ===

// === case: remove_type_java_style_array ===
// imports: java.util.function.ObjIntConsumer
class InputLambdaParamRemoveTypeJavaStyleArraySliceViolation {
	void m() {
		final ObjIntConsumer<int[]> c = (a, y) -> {};
	}
}
// === end ===

// === case: remove_type_multi_param ===
// imports: java.util.List
class InputLambdaParamRemoveTypeMultiSliceViolation {
	void m(List<String> list) {
		list.sort((x, y) -> x.compareTo(y));
	}
}
// === end ===

// === case: remove_type_nested_generics_param ===
// imports: java.util.List
// imports: java.util.Map
class InputLambdaParamRemoveTypeNestedGenericsParamSliceViolation {
	interface F {
		void accept(Map<String, List<Integer>> m, Map<Integer, String> n);
	}

	void m() {
		final F c = (m, n) -> {};
	}
}
// === end ===

// === case: remove_type_qualified_arg_inside_type_args ===
// imports: java.util.List
class InputLambdaParamRemoveTypeQualifiedArgInsideTypeArgsSliceViolation {
	interface F {
		int apply(List<Outer.Inner> l);
	}

	class Outer {
		class Inner {}

		void m() {
			final F f = l -> 0;
		}
	}
}
// === end ===

// === case: remove_type_qualified_array ===
class InputLambdaParamRemoveTypeQualifiedArraySliceViolation {
	interface F {
		int apply(Outer.Inner[] a);
	}

	class Outer {
		class Inner {}

		void m() {
			final F f = a -> 0;
		}
	}
}
// === end ===

// === case: remove_type_qualified_c_style_array ===
class InputLambdaParamRemoveTypeQualifiedCStyleArraySliceViolation {
	interface F {
		int apply(Outer.Inner[] a);
	}

	class Outer {
		class Inner {}

		void m() {
			final F f = a -> 0;
		}
	}
}
// === end ===

// === case: remove_type_qualified_three_segments ===
class InputLambdaParamRemoveTypeQualifiedThreeSegmentsSliceViolation {
	interface F {
		int apply(Outer.Mid.Leaf o);
	}

	class Outer {
		class Mid {
			class Leaf {}
		}

		void m() {
			final F f = o -> 0;
		}
	}
}
// === end ===

// === case: remove_type_qualified_two_segments ===
class InputLambdaParamRemoveTypeQualifiedTwoSegmentsSliceViolation {
	interface F {
		int apply(Outer.Inner o);
	}

	class Outer {
		class Inner {}

		void m() {
			final F f = o -> 0;
		}
	}
}
// === end ===

// === case: remove_type_qualified_type_args_both ===
class InputLambdaParamRemoveTypeQualifiedTypeArgsBothSliceViolation {
	interface F {
		int apply(Outer<String>.Inner<Integer> o);
	}

	class Outer<T> {
		class Inner<U> {}

		void m() {
			final F f = o -> 0;
		}
	}
}
// === end ===

// === case: remove_type_qualified_type_args_inner ===
class InputLambdaParamRemoveTypeQualifiedTypeArgsInnerSliceViolation {
	interface F {
		int apply(Outer.Inner<Integer> o);
	}

	class Outer {
		class Inner<U> {}

		void m() {
			final F f = o -> 0;
		}
	}
}
// === end ===

// === case: remove_type_qualified_type_args_outer ===
class InputLambdaParamRemoveTypeQualifiedTypeArgsOuterSliceViolation {
	interface F {
		int apply(Outer<String>.Inner o);
	}

	class Outer<T> {
		class Inner {}

		void m() {
			final F f = o -> 0;
		}
	}
}
// === end ===

// === case: remove_type_qualified_varargs ===
class InputLambdaParamRemoveTypeQualifiedVarargsSliceViolation {
	interface F {
		int apply(Outer.Inner... a);
	}

	class Outer {
		class Inner {}

		void m() {
			final F f = a -> 0;
		}
	}
}
// === end ===

// === case: remove_type_qualified_wildcard_args ===
class InputLambdaParamRemoveTypeQualifiedWildcardArgsSliceViolation {
	interface F {
		int apply(Outer<? extends Number>.Inner<? super Integer> o);
	}

	class Outer<T> {
		class Inner<U> {}

		void m() {
			final F f = o -> 0;
		}
	}
}
// === end ===

// === case: remove_type_single_param ===
// imports: java.util.List
class InputLambdaParamRemoveTypeSingleSliceViolation {
	void m(List<String> list) {
		list.forEach(x -> System.out.println(x));
	}
}
// === end ===

// === case: remove_type_tab_between_type_and_name ===
// imports: java.util.List
class InputLambdaParamRemoveTypeTabSliceViolation {
	void m(List<String> list) {
		list.forEach(x -> System.out.println(x));
	}
}
// === end ===

// === case: remove_type_trailing_space_in_list ===
class InputLambdaParamRemoveTypeTrailingSpaceSliceViolation {
	interface F {
		String apply(String a, String b, String c);
	}

	void m() {
		final F f = (a, b, c) -> a + b + c;
	}
}
// === end ===

// === case: remove_type_varargs_primitive ===
class InputLambdaParamRemoveTypeVarargsPrimitiveSliceViolation {
	interface F {
		int apply(int... xs);
	}

	void m() {
		final F f = xs -> xs.length;
	}
}
// === end ===

// === case: remove_type_varargs_reference ===
class InputLambdaParamRemoveTypeVarargsReferenceSliceViolation {
	interface F {
		int apply(String... parts);
	}

	void m() {
		final F f = parts -> parts.length;
	}
}
// === end ===

// === case: remove_type_wildcard_bare ===
// imports: java.util.List
class InputLambdaParamRemoveTypeWildcardBareSliceViolation {
	interface F {
		int apply(List<?> n);
	}

	void m() {
		final F f = n -> n.size();
	}
}
// === end ===

// === case: remove_type_wildcard_lower ===
// imports: java.util.List
class InputLambdaParamRemoveTypeWildcardLowerSliceViolation {
	interface F {
		int apply(List<? super Integer> n);
	}

	void m() {
		final F f = n -> n.size();
	}
}
// === end ===

// === case: remove_type_wildcard_upper ===
// imports: java.util.List
class InputLambdaParamRemoveTypeWildcardUpperSliceViolation {
	interface F {
		int apply(List<? extends Number> n);
	}

	void m() {
		final F f = n -> n.size();
	}
}
// === end ===