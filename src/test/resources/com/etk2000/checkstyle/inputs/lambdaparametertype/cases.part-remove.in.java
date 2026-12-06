package com.etk2000.checkstyle.inputs.lambdaparametertype;

// === case: remove_type_all_primitive_types ===
class InputLambdaParamRemoveTypeAllPrimitiveTypesSliceViolation {
	interface F {
		int apply(boolean a, byte b, char c, double d, float e, long g, short h);
	}

	void m() {
		final F f = (boolean a, byte b, char c, double d, float e, long g, short h) -> 0; // violation: Lambda parameter must use an implicit type instead of 'boolean'. // violation: Lambda parameter must use an implicit type instead of 'byte'. // violation: Lambda parameter must use an implicit type instead of 'char'. // violation: Lambda parameter must use an implicit type instead of 'double'. // violation: Lambda parameter must use an implicit type instead of 'float'. // violation: Lambda parameter must use an implicit type instead of 'long'. // violation: Lambda parameter must use an implicit type instead of 'short'.
	}
}
// === end ===

// === case: remove_type_c_style_array_interior_space ===
// imports: java.util.function.ObjIntConsumer
class InputLambdaParamRemoveTypeCStyleArrayInteriorSpaceSliceViolation {
	void m() {
		final ObjIntConsumer<int[]> c = (int a[ ], int y) -> {}; // violation: Lambda parameter must use an implicit type instead of 'int[]'. // violation: Lambda parameter must use an implicit type instead of 'int'.
	}
}
// === end ===

// === case: remove_type_c_style_array_last ===
class InputLambdaParamRemoveTypeCStyleArrayLastSliceViolation {
	interface F {
		void accept(int a, int[] y);
	}

	void m() {
		final F c = (int a, int y[]) -> {}; // violation: Lambda parameter must use an implicit type instead of 'int'. // violation: Lambda parameter must use an implicit type instead of 'int[]'.
	}
}
// === end ===

// === case: remove_type_c_style_array_middle ===
class InputLambdaParamRemoveTypeCStyleArrayMiddleSliceViolation {
	interface F {
		void accept(int a, int[] b, int c);
	}

	void m() {
		final F t = (int a, int b[], int c) -> {}; // violation: Lambda parameter must use an implicit type instead of 'int'. // violation: Lambda parameter must use an implicit type instead of 'int[]'. // violation: Lambda parameter must use an implicit type instead of 'int'.
	}
}
// === end ===

// === case: remove_type_c_style_array_multi ===
// imports: java.util.function.ObjIntConsumer
class InputLambdaParamRemoveTypeCStyleArrayMultiSliceViolation {
	void m() {
		final ObjIntConsumer<int[]> c = (int a[], int y) -> {}; // violation: Lambda parameter must use an implicit type instead of 'int[]'. // violation: Lambda parameter must use an implicit type instead of 'int'.
	}
}
// === end ===

// === case: remove_type_c_style_array_multidim ===
// imports: java.util.function.ObjIntConsumer
class InputLambdaParamRemoveTypeCStyleArrayMultidimSliceViolation {
	void m() {
		final ObjIntConsumer<int[][]> c = (int a[][], int y) -> {}; // violation: Lambda parameter must use an implicit type instead of 'int[][]'. // violation: Lambda parameter must use an implicit type instead of 'int'.
	}
}
// === end ===

// === case: remove_type_c_style_array_single ===
// imports: java.util.function.Consumer
class InputLambdaParamRemoveTypeCStyleArraySingleSliceViolation {
	void m() {
		final Consumer<int[]> c = (int a[]) -> {}; // violation: Lambda parameter must use an implicit type instead of 'int[]'.
	}
}
// === end ===

// === case: remove_type_c_style_array_space_before_bracket ===
// imports: java.util.function.ObjIntConsumer
class InputLambdaParamRemoveTypeCStyleArraySpaceBeforeBracketSliceViolation {
	void m() {
		final ObjIntConsumer<int[]> c = (int a [], int y) -> {}; // violation: Lambda parameter must use an implicit type instead of 'int[]'. // violation: Lambda parameter must use an implicit type instead of 'int'.
	}
}
// === end ===

// === case: remove_type_c_style_array_tab_before_name ===
// imports: java.util.function.ObjIntConsumer
class InputLambdaParamRemoveTypeCStyleArrayTabBeforeNameSliceViolation {
	void m() {
		final ObjIntConsumer<int[]> c = (int	a[], int y) -> {}; // violation: Lambda parameter must use an implicit type instead of 'int[]'. // violation: Lambda parameter must use an implicit type instead of 'int'.
	}
}
// === end ===

// === case: remove_type_c_style_array_with_java_style_type ===
// imports: java.util.function.ObjIntConsumer
class InputLambdaParamRemoveTypeCStyleArrayWithJavaStyleTypeSliceViolation {
	void m() {
		final ObjIntConsumer<int[][]> c = (int[] a[], int y) -> {}; // violation: Lambda parameter must use an implicit type instead of 'int[][]'. // violation: Lambda parameter must use an implicit type instead of 'int'.
	}
}
// === end ===

// === case: remove_type_c_style_array_with_java_style_type_spaced ===
// imports: java.util.function.ObjIntConsumer
class InputLambdaParamRemoveTypeCStyleArrayWithJavaStyleTypeSpacedSliceViolation {
	void m() {
		final ObjIntConsumer<int[][]> c = (int [ ] a [ ], int y) -> {}; // violation: Lambda parameter must use an implicit type instead of 'int[][]'. // violation: Lambda parameter must use an implicit type instead of 'int'.
	}
}
// === end ===

// === case: remove_type_c_style_mixed_with_java_style ===
// imports: java.util.function.BiConsumer
class InputLambdaParamRemoveTypeCStyleMixedWithJavaStyleSliceViolation {
	void m() {
		final BiConsumer<int[], int[]> c = (int a[], int[] b) -> {}; // violation: Lambda parameter must use an implicit type instead of 'int[]'. // violation: Lambda parameter must use an implicit type instead of 'int[]'.
	}
}
// === end ===

// === case: remove_type_c_style_object_array ===
// imports: java.util.function.BiConsumer
class InputLambdaParamRemoveTypeCStyleObjectArraySliceViolation {
	void m() {
		final BiConsumer<String[], String> c = (String a[], String y) -> {}; // violation: Lambda parameter must use an implicit type instead of 'String[]'. // violation: Lambda parameter must use an implicit type instead of 'String'.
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
		final F c = (Map<String, Integer> m, Integer x[]) -> 0; // violation: Lambda parameter must use an implicit type instead of 'Map<String, Integer>'. // violation: Lambda parameter must use an implicit type instead of 'Integer[]'.
	}
}
// === end ===

// === case: remove_type_generic_factory_argument_with_a_target ===
// imports: java.util.Comparator
class InputLambdaParamRemoveTypeGenericFactoryArgumentWithATargetSliceViolation {
	void m() {
		final Comparator<String> c = Comparator.comparing((String s) -> s.length()); // violation: Lambda parameter must use an implicit type instead of 'String'.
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
		final F c = (Map<String, Integer> m, Integer x) -> m.size() + x; // violation: Lambda parameter must use an implicit type instead of 'Map<String, Integer>'. // violation: Lambda parameter must use an implicit type instead of 'Integer'.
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
		final F c = (Map<String, Integer> m) -> m.size(); // violation: Lambda parameter must use an implicit type instead of 'Map<String, Integer>'.
	}
}
// === end ===

// === case: remove_type_java_style_array ===
// imports: java.util.function.ObjIntConsumer
class InputLambdaParamRemoveTypeJavaStyleArraySliceViolation {
	void m() {
		final ObjIntConsumer<int[]> c = (int[] a, int y) -> {}; // violation: Lambda parameter must use an implicit type instead of 'int[]'. // violation: Lambda parameter must use an implicit type instead of 'int'.
	}
}
// === end ===

// === case: remove_type_multi_param ===
// imports: java.util.List
class InputLambdaParamRemoveTypeMultiSliceViolation {
	void m(List<String> list) {
		list.sort((String x, String y) -> x.compareTo(y)); // violation: Lambda parameter must use an implicit type instead of 'String'. // violation: Lambda parameter must use an implicit type instead of 'String'.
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
		final F c = (Map<String, List<Integer>> m, Map<Integer, String> n) -> {}; // violation: Lambda parameter must use an implicit type instead of 'Map<String, List<Integer>>'. // violation: Lambda parameter must use an implicit type instead of 'Map<Integer, String>'.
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
			final F f = (List<Outer.Inner> l) -> 0; // violation: Lambda parameter must use an implicit type instead of 'List<Outer.Inner>'.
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
			final F f = (Outer.Inner[] a) -> 0; // violation: Lambda parameter must use an implicit type instead of 'Outer.Inner[]'.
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
			final F f = (Outer.Inner a[]) -> 0; // violation: Lambda parameter must use an implicit type instead of 'Outer.Inner[]'.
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
			final F f = (Outer.Mid.Leaf o) -> 0; // violation: Lambda parameter must use an implicit type instead of 'Outer.Mid.Leaf'.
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
			final F f = (Outer.Inner o) -> 0; // violation: Lambda parameter must use an implicit type instead of 'Outer.Inner'.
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
			final F f = (Outer<String>.Inner<Integer> o) -> 0; // violation: Lambda parameter must use an implicit type instead of 'Outer<String>.Inner<Integer>'.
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
			final F f = (Outer.Inner<Integer> o) -> 0; // violation: Lambda parameter must use an implicit type instead of 'Outer.Inner<Integer>'.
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
			final F f = (Outer<String>.Inner o) -> 0; // violation: Lambda parameter must use an implicit type instead of 'Outer<String>.Inner'.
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
			final F f = (Outer.Inner... a) -> 0; // violation: Lambda parameter must use an implicit type instead of 'Outer.Inner...'.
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
			final F f = (Outer<? extends Number>.Inner<? super Integer> o) -> 0; // violation: Lambda parameter must use an implicit type instead of 'Outer<? extends Number>.Inner<? super Integer>'.
		}
	}
}
// === end ===

// === case: remove_type_single_param ===
// imports: java.util.List
class InputLambdaParamRemoveTypeSingleSliceViolation {
	void m(List<String> list) {
		list.forEach((String x) -> System.out.println(x)); // violation: Lambda parameter must use an implicit type instead of 'String'.
	}
}
// === end ===

// === case: remove_type_tab_between_type_and_name ===
// imports: java.util.List
class InputLambdaParamRemoveTypeTabSliceViolation {
	void m(List<String> list) {
		list.forEach((String	x) -> System.out.println(x)); // violation: Lambda parameter must use an implicit type instead of 'String'.
	}
}
// === end ===

// === case: remove_type_trailing_space_in_list ===
class InputLambdaParamRemoveTypeTrailingSpaceSliceViolation {
	interface F {
		String apply(String a, String b, String c);
	}

	void m() {
		final F f = (String a , String b , String c ) -> a + b + c; // violation: Lambda parameter must use an implicit type instead of 'String'. // violation: Lambda parameter must use an implicit type instead of 'String'. // violation: Lambda parameter must use an implicit type instead of 'String'.
	}
}
// === end ===

// === case: remove_type_varargs_primitive ===
class InputLambdaParamRemoveTypeVarargsPrimitiveSliceViolation {
	interface F {
		int apply(int... xs);
	}

	void m() {
		final F f = (int... xs) -> xs.length; // violation: Lambda parameter must use an implicit type instead of 'int...'.
	}
}
// === end ===

// === case: remove_type_varargs_reference ===
class InputLambdaParamRemoveTypeVarargsReferenceSliceViolation {
	interface F {
		int apply(String... parts);
	}

	void m() {
		final F f = (String... parts) -> parts.length; // violation: Lambda parameter must use an implicit type instead of 'String...'.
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
		final F f = (List<?> n) -> n.size(); // violation: Lambda parameter must use an implicit type instead of 'List<?>'.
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
		final F f = (List<? super Integer> n) -> n.size(); // violation: Lambda parameter must use an implicit type instead of 'List<? super Integer>'.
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
		final F f = (List<? extends Number> n) -> n.size(); // violation: Lambda parameter must use an implicit type instead of 'List<? extends Number>'.
	}
}
// === end ===