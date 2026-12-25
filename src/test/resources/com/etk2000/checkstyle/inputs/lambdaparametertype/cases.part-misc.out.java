package com.etk2000.checkstyle.inputs.lambdaparametertype;

// === case: annotation_arg_char_close_paren ===
class InputLambdaParamAnnotationArgCharCloseParenSliceViolation {
	@interface A {
		char value();
	}

	interface F {
		void accept(int a, int y);
	}

	void m() {
		final F c = (@A(')') var a, var y) -> {};
	}
}
// === end ===

// === case: annotation_arg_close_paren ===
// imports: java.util.function.BiConsumer
class InputLambdaParamAnnotationArgCloseParenSliceViolation {
	@interface A {
		String value();
	}

	void m() {
		final BiConsumer<String, String> c = (@A(")") var x, var y) -> {};
	}
}
// === end ===

// === case: annotation_arg_comma_string ===
// imports: java.util.function.BiConsumer
class InputLambdaParamAnnotationArgCommaStringSliceViolation {
	@interface A {
		String value();
	}

	void m() {
		final BiConsumer<String, String> c = (@A("a,b") var x, var y) -> {};
	}
}
// === end ===

// === case: annotation_arg_open_paren ===
// imports: java.util.function.BiConsumer
class InputLambdaParamAnnotationArgOpenParenSliceViolation {
	@interface A {
		String value();
	}

	void m() {
		final BiConsumer<String, String> c = (@A("(") var x, var y) -> {};
	}
}
// === end ===

// === case: annotation_arg_string_arrow ===
// imports: java.util.function.ObjIntConsumer
class InputLambdaParamAnnotationArgStringArrowSliceViolation {
	@interface A {
		String value();
	}

	void m() {
		final ObjIntConsumer<String> c = (@A(") ->") var x, var y) -> {};
	}
}
// === end ===

// === case: block_comment_before_annotation ===
// imports: java.util.List
class InputLambdaParamBlockCommentBeforeAnnotationSliceViolation {
	@interface A {}

	void m(List<String> list) {
		list.forEach((/* c */ @A var x) -> System.out.println(x));
	}
}
// === end ===

// === case: block_comment_before_arrow ===
// imports: java.util.List
class InputLambdaParamBlockCommentBeforeArrowSliceViolation {
	void m(List<String> list) {
		list.forEach(x /* ) -> */ -> System.out.println(x));
	}
}
// === end ===

// === case: block_comment_single_character_line ===
// imports: java.util.function.BiFunction
class InputLambdaParamBlockCommentSingleCharacterLineSliceViolation {
	void m() {
		final BiFunction<String, String, String> f = (a, b) -> a + b; // }
	}
}
// === end ===

// === case: block_comment_trailing_name ===
// imports: java.util.List
class InputLambdaParamBlockCommentTrailingNameSliceViolation {
	void m(List<String> list) {
		list.forEach(x /* c */ -> System.out.println(x));
	}
}
// === end ===

// === case: block_comment_trailing_name_annotated ===
// imports: java.util.List
class InputLambdaParamBlockCommentTrailingNameAnnotatedSliceViolation {
	@interface A {}

	void m(List<String> list) {
		list.forEach((@A var x) /* c */ -> System.out.println(x));
	}
}
// === end ===

// === case: block_comment_trailing_name_second_param ===
// imports: java.util.List
class InputLambdaParamBlockCommentTrailingNameSecondParamSliceViolation {
	void m(List<String> list) {
		list.sort((x, y) /* c */ -> x.compareTo(y));
	}
}
// === end ===

// === case: escaped_comment_end_not_reported ===
// imports: java.util.Comparator
class InputLambdaParamEscapedCommentEndNotReportedSliceViolation {
	void acrossLines() {
		final Comparator<String> c = (String a, /* first \u002a\u002f String c, /* second */
				String b) -> a.compareTo(b);
	}

	void onOneLine() {
		final Comparator<String> c = (String a, /* first \u002a\u002f String c, /* second */ String b) -> a.compareTo(b);
	}
}
// === end ===

// === case: implicit_array_type ===
// imports: java.util.function.Consumer
class InputLambdaParamImplicitArrayTypeSliceViolation {
	void m() {
		final Consumer<String[]> c = x -> System.out.println(x.length);
	}
}
// === end ===

// === case: implicit_primitive_type ===
// imports: java.util.function.IntConsumer
class InputLambdaParamImplicitPrimitiveTypeSliceViolation {
	void m() {
		final IntConsumer c = x -> System.out.println(x);
	}
}
// === end ===

// === case: nested_lambda_inner_annotation_arg_paren ===
// imports: java.util.List
class InputLambdaParamNestedInnerAnnotationArgParenSliceViolation {
	@interface A {
		String value();
	}

	void m(List<List<String>> lists) {
		lists.forEach(inner -> inner.forEach((@A(")") var y) -> System.out.println(y)));
	}
}
// === end ===

// === case: no_space_before_arrow ===
class InputLambdaParamNoSpaceBeforeArrowSliceViolation {
	interface F {
		int apply(String[] s);
	}

	void m() {
		final F f = s-> s.length;
	}
}
// === end ===

// === case: one_line_directive_comment ===
// imports: java.util.List
class InputLambdaParamOneLineDirectiveCommentSliceViolation {
	void m(List<String> list) {
		list.forEach(x /* NOSONAR */ -> System.out.println(x));
	}
}
// === end ===

// === case: parens_braced_body ===
// imports: java.util.List
class InputLambdaParamParensBracedBodySliceViolation {
	void m(List<String> list) {
		list.forEach(x -> {
			System.out.println(x);
		});
	}
}
// === end ===

// === case: parens_expression_body ===
// imports: java.util.List
class InputLambdaParamParensExpressionBodySliceViolation {
	void m(List<String> list) {
		list.forEach(x -> System.out.println(x));
	}
}
// === end ===

// === case: replace_type_with_var_all_primitive_types ===
class InputLambdaParamReplaceTypeWithVarAllPrimitiveTypesSliceViolation {
	@interface A {}

	interface F {
		int apply(boolean a, byte b, char c, double d, float e, long g, short h);
	}

	void m() {
		final F f = (@A var a, var b, var c, var d, var e, var g, var h) -> 0;
	}
}
// === end ===

// === case: replace_type_with_var_annotated ===
// imports: java.util.List
class InputLambdaParamReplaceVarAnnotatedSliceViolation {
	@interface A {}

	void m(List<String> list) {
		list.forEach((@A var x) -> System.out.println(x));
	}
}
// === end ===

// === case: replace_type_with_var_annotation_with_args ===
// imports: java.util.function.BiConsumer
class InputLambdaParamReplaceVarAnnotationWithArgsSliceViolation {
	@interface A {
		String value();
	}

	void m() {
		final BiConsumer<String, String> c = (@A("v") var x, var y) -> {};
	}
}
// === end ===

// === case: replace_type_with_var_annotation_with_comma_args ===
// imports: java.util.Map
class InputLambdaParamReplaceVarAnnotationWithCommaArgsSliceViolation {
	@interface A {
		int x();

		int y();
	}

	interface F {
		int apply(Map<String, Integer> m, Integer x);
	}

	void m() {
		final F c = (@A(x = 1, y = 2) var m, var x) -> 0;
	}
}
// === end ===

// === case: replace_type_with_var_both_params_annotated ===
// imports: java.util.List
class InputLambdaParamReplaceVarBothParamsAnnotatedSliceViolation {
	@interface A {}

	@interface B {}

	void m(List<String> list) {
		list.sort((@A var x, @B var y) -> x.compareTo(y));
	}
}
// === end ===

// === case: replace_type_with_var_c_style_annotated ===
// imports: java.util.function.BiConsumer
class InputLambdaParamReplaceVarCStyleAnnotatedSliceViolation {
	@interface A {}

	void m() {
		final BiConsumer<int[], String> c = (@A var a, var y) -> {};
	}
}
// === end ===

// === case: replace_type_with_var_c_style_both ===
// imports: java.util.function.BiConsumer
class InputLambdaParamReplaceVarCStyleBothSliceViolation {
	@interface A {}

	void m() {
		final BiConsumer<int[], int[]> c = (@A var a, var b) -> {};
	}
}
// === end ===

// === case: replace_type_with_var_c_style_multidim ===
// imports: java.util.function.BiConsumer
class InputLambdaParamReplaceVarCStyleMultidimSliceViolation {
	@interface A {}

	void m() {
		final BiConsumer<int[][], String> c = (@A var a, var y) -> {};
	}
}
// === end ===

// === case: replace_type_with_var_c_style_non_annotated ===
// imports: java.util.function.BiConsumer
class InputLambdaParamReplaceVarCStyleNonAnnotatedSliceViolation {
	@interface A {}

	void m() {
		final BiConsumer<String, int[]> c = (@A var x, var b) -> {};
	}
}
// === end ===

// === case: replace_type_with_var_c_style_non_annotated_multidim ===
// imports: java.util.function.BiConsumer
class InputLambdaParamReplaceVarCStyleNonAnnotatedMultidimSliceViolation {
	@interface A {}

	void m() {
		final BiConsumer<String, int[][]> c = (@A var x, var b) -> {};
	}
}
// === end ===

// === case: replace_type_with_var_first_param_annotated_multi ===
// imports: java.util.List
class InputLambdaParamReplaceVarFirstParamAnnotatedMultiSliceViolation {
	@interface A {}

	void m(List<String> list) {
		list.sort((@A var x, var y) -> x.compareTo(y));
	}
}
// === end ===

// === case: replace_type_with_var_java_style_annotated ===
// imports: java.util.function.BiConsumer
class InputLambdaParamReplaceVarJavaStyleAnnotatedSliceViolation {
	@interface A {}

	void m() {
		final BiConsumer<int[], String> c = (@A var a, var y) -> {};
	}
}
// === end ===

// === case: replace_type_with_var_java_style_non_annotated ===
// imports: java.util.function.BiConsumer
class InputLambdaParamReplaceVarJavaStyleNonAnnotatedSliceViolation {
	@interface A {}

	void m() {
		final BiConsumer<String, int[]> c = (@A var x, var b) -> {};
	}
}
// === end ===

// === case: replace_type_with_var_multi_annotation ===
// imports: java.util.List
class InputLambdaParamReplaceVarMultiAnnotationSliceViolation {
	@interface A {}

	@interface B {}

	void m(List<String> list) {
		list.forEach((@A @B var x) -> System.out.println(x));
	}
}
// === end ===

// === case: replace_type_with_var_qualified_type ===
class InputLambdaParamReplaceTypeWithVarQualifiedTypeSliceViolation {
	@interface A {}

	interface F {
		int apply(Outer.Inner o);
	}

	class Outer {
		class Inner {}

		void m() {
			final F f = (@A var o) -> 0;
		}
	}
}
// === end ===

// === case: replace_type_with_var_qualified_type_in_group ===
class InputLambdaParamReplaceTypeWithVarQualifiedTypeInGroupSliceViolation {
	@interface A {}

	interface F {
		int apply(Outer.Mid o, Outer.Mid.Leaf p);
	}

	class Outer {
		class Mid {
			class Leaf {}
		}

		void m() {
			final F f = (@A var o, var p) -> 0;
		}
	}
}
// === end ===

// === case: replace_type_with_var_second_param_annotated_multi ===
// imports: java.util.List
class InputLambdaParamReplaceVarSecondParamAnnotatedMultiSliceViolation {
	@interface A {}

	void m(List<String> list) {
		list.sort((var x, @A var y) -> x.compareTo(y));
	}
}
// === end ===

// === case: replace_type_with_var_three_params_last_annotated ===
class InputLambdaParamReplaceVarThreeParamsLastSliceViolation {
	@interface A {}

	interface F {
		String apply(String a, String b, String c);
	}

	void m() {
		final F f = (var a, var b, @A var c) -> a + b + c;
	}
}
// === end ===

// === case: replace_type_with_var_three_params_middle_annotated ===
class InputLambdaParamReplaceVarThreeParamsMiddleSliceViolation {
	@interface A {}

	interface F {
		String apply(String a, String b, String c);
	}

	void m() {
		final F f = (var a, @A var b, var c) -> a + b + c;
	}
}
// === end ===

// === case: replace_type_with_var_varargs_annotated ===
class InputLambdaParamReplaceVarVarargsSliceViolation {
	@interface A {}

	interface F {
		int apply(String... parts);
	}

	void m() {
		final F f = (@A var parts) -> parts.length;
	}
}
// === end ===

// === case: string_arrow_after_arrow_unchanged ===
// imports: java.util.List
class InputLambdaParamStringArrowAfterArrowSliceViolation {
	void m(List<String> list) {
		list.forEach(x -> System.out.println("a->b"));
	}
}
// === end ===

// === case: string_paren_after_arrow_unchanged ===
// imports: java.util.List
class InputLambdaParamStringParenAfterArrowSliceViolation {
	void m(List<String> list) {
		list.forEach(x -> System.out.println(")"));
	}
}
// === end ===

// === case: two_arrows_on_one_line ===
class InputLambdaParamTwoArrowsOnOneLineSliceViolation {
	interface F {
		Runnable apply(String a);
	}

	void m() {
		final F f = a -> () -> System.out.println(a);
	}
}
// === end ===

// === case: type_use_annotation_on_array_dimension ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// imports: java.util.function.Consumer
class InputLambdaParamTypeUseAnnotationOnArrayDimensionSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface A {}

	void m() {
		final Consumer<String[]> c = (String @A [] s) -> {};
	}
}
// === end ===

// === case: type_use_annotation_on_first_of_two_params ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// imports: java.util.function.BiConsumer
class InputLambdaParamTypeUseAnnotationOnFirstOfTwoParamsSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface A {}

	void m() {
		final BiConsumer<String[], Integer> c = (String @A [] s, Integer y) -> {};
	}
}
// === end ===

// === case: type_use_annotation_on_last_of_two_params ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// imports: java.util.function.BiConsumer
class InputLambdaParamTypeUseAnnotationOnLastOfTwoParamsSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface A {}

	void m() {
		final BiConsumer<Integer, String[]> c = (Integer y, String @A [] s) -> {};
	}
}
// === end ===

// === case: type_use_annotation_on_middle_of_three_params ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// imports: java.util.List
class InputLambdaParamTypeUseAnnotationOnMiddleOfThreeParamsSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface A {}

	interface F {
		int apply(Integer x, List<String> l, Integer y);
	}

	void m() {
		final F f = (Integer x, List<@A String> l, Integer y) -> 0;
	}
}
// === end ===

// === case: type_use_annotation_on_middle_segment ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
class InputLambdaParamTypeUseAnnotationOnMiddleSegmentSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface A {}

	interface F {
		int apply(Outer.Mid.Leaf o);
	}

	class Outer {
		class Mid {
			class Leaf {}
		}

		void m() {
			final F f = (Outer.@A Mid.Leaf o) -> 0;
		}
	}
}
// === end ===

// === case: type_use_annotation_on_qualified_type ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// imports: java.util.function.Consumer
class InputLambdaParamTypeUseAnnotationOnQualifiedTypeSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface A {}

	class Inner {}

	void m() {
		final Consumer<Inner> c = (InputLambdaParamTypeUseAnnotationOnQualifiedTypeSliceViolation.@A Inner o) -> {};
	}
}
// === end ===

// === case: type_use_annotation_on_type_argument ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// imports: java.util.List
// imports: java.util.function.Consumer
class InputLambdaParamTypeUseAnnotationOnTypeArgumentSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface A {}

	void m() {
		final Consumer<List<String>> c = (List<@A String> l) -> {};
	}
}
// === end ===

// === case: type_use_annotation_on_varargs ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
class InputLambdaParamTypeUseAnnotationOnVarargsSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface A {}

	interface F {
		int apply(String... parts);
	}

	void m() {
		final F f = (String @A ... parts) -> parts.length;
	}
}
// === end ===

// === case: type_use_annotation_stacked_on_qualified_type ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
class InputLambdaParamTypeUseAnnotationStackedOnQualifiedTypeSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface A {}

	@Target(ElementType.TYPE_USE)
	@interface B {}

	interface F {
		int apply(Outer.Inner o);
	}

	class Outer {
		class Inner {}

		void m() {
			final F f = (Outer.@A @B Inner o) -> 0;
		}
	}
}
// === end ===

// === case: type_use_annotation_with_args_on_qualified_type ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
class InputLambdaParamTypeUseAnnotationWithArgsOnQualifiedTypeSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface A {
		String name();
	}

	interface F {
		int apply(Outer.Inner o);
	}

	class Outer {
		class Inner {}

		void m() {
			final F f = (Outer.@A(name = "v") Inner o) -> 0;
		}
	}
}
// === end ===

// === case: type_use_annotation_with_declaration_annotation_not_reported ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
class InputLambdaParamTypeUseAnnotationWithDeclarationAnnotationNotReportedSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface A {}

	@interface B {}

	interface F {
		int apply(Outer.Inner o);
	}

	class Outer {
		class Inner {}

		void m() {
			final F f = (@B Outer.@A Inner o) -> 0;
		}
	}
}
// === end ===

// === case: var_multi_param ===
// imports: java.util.List
class InputLambdaParamVarMultiSliceViolation {
	void m(List<String> list) {
		list.sort((x, y) -> x.compareTo(y));
	}
}
// === end ===

// === case: var_single_param ===
// imports: java.util.List
class InputLambdaParamVarSingleSliceViolation {
	void m(List<String> list) {
		list.forEach(x -> System.out.println(x));
	}
}
// === end ===