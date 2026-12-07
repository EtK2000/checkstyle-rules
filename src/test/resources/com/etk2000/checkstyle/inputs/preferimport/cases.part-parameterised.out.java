package com.etk2000.checkstyle.inputs.preferimport;

// === case: parameterised_first_of_two_fqn_skip ===
// skip-reason: cannot shorten the name: no single-type import, same-package type, or java.lang type binds the short name (adding an import is the general PreferImport fixer's job)
class InputPreferImportParameterisedFirstOfTwoFqnSkipSliceViolation {
	com.foo.A.B<String>.C<Integer>.D x;
}
// === end ===

// === case: parameterised_first_only_fqn_skip ===
// skip-reason: cannot shorten the name: no single-type import, same-package type, or java.lang type binds the short name (adding an import is the general PreferImport fixer's job)
class InputPreferImportParameterisedFirstOnlyFqnSkipSliceViolation {
	com.foo.A.B<String>.C.D x;
}
// === end ===

// === case: parameterised_middle_annotated_arg_warns ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
class InputPreferImportParameterisedMiddleAnnotatedArgSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	static class Chain {
		static class Mid<B> {
			class Leaf {}
		}
	}

	Chain.Mid<@Ann String>.Leaf annotated;
}
// === end ===

// === case: parameterised_middle_annotated_prefix_segment_warns ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
class InputPreferImportParameterisedMiddleAnnotatedPrefixSegmentSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	static class Chain {
		static class Mid<B> {
			class Leaf {}
		}
	}

	Chain.@Ann Mid<String>.Leaf annotated;
}
// === end ===

// === case: parameterised_middle_imported_root_warns ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathGenericOuter
class InputPreferImportParameterisedMiddleImportedRootSliceViolation {
	ClasspathGenericOuter.Mid<String>.Leaf leaf;
}
// === end ===

// === case: parameterised_middle_in_file_warns ===
class InputPreferImportParameterisedMiddleInFileSliceViolation {
	static class Chain {
		static class Mid<B> {
			class Leaf {}
		}
	}

	static class Chain2 {
		static class Mid<B> {
			class Leaf<C> {}
		}
	}

	static class Quad {
		static class A<X> {
			class B<Y> {
				class C {}
			}
		}
	}

	static class Quad2 {
		static class A<X> {
			class B {
				class C {}
			}
		}
	}

	static class Quad3 {
		static class A {
			static class B<Y> {
				class C {}
			}
		}
	}

	Quad.A<String>.B<Integer>.C firstOfTwo() {
		return null;
	}

	Quad2.A<String>.B.C firstOnly() {
		return null;
	}

	Chain.Mid<String>.Leaf middle() {
		return null;
	}

	Chain2.Mid<String>.Leaf<Integer> middleLast() {
		return null;
	}

	Chain.Mid.Leaf raw() {
		return null;
	}

	Quad3.A.B<Integer>.C secondOnly() {
		return null;
	}
}
// === end ===

// === case: parameterised_middle_java_lang_root_warns ===
class InputPreferImportParameterisedMiddleJavaLangRootSliceViolation {
	Thread.State<String>.Member member;
}
// === end ===

// === case: parameterised_middle_offclasspath_fqn_exact_import_strips ===
// imports: com.foo.Outer.Mid
class InputPreferImportParameterisedMiddleOffclasspathFqnExactImportStripsSliceViolation {
	Mid<String>.Leaf middle;
}
// === end ===

// === case: parameterised_middle_offclasspath_fqn_owner_import_skip ===
// imports: com.foo.Outer
// skip-reason: cannot shorten the name: no single-type import, same-package type, or java.lang type binds the short name (adding an import is the general PreferImport fixer's job)
class InputPreferImportParameterisedMiddleOffclasspathFqnOwnerImportSkipSliceViolation {
	com.foo.Outer.Mid<String>.Leaf middle;
}
// === end ===

// === case: parameterised_middle_offclasspath_fqn_skip ===
// skip-reason: cannot shorten the name: no single-type import, same-package type, or java.lang type binds the short name (adding an import is the general PreferImport fixer's job)
class InputPreferImportParameterisedMiddleOffclasspathFqnSkipSliceViolation {
	com.foo.Outer.Mid<String>.Leaf middle;
}
// === end ===

// === case: parameterised_middle_unresolved_root_skip ===
// skip-reason: cannot shorten the name: no single-type import, same-package type, or java.lang type binds the short name (adding an import is the general PreferImport fixer's job)
class InputPreferImportParameterisedMiddleUnresolvedRootSkipSliceViolation {
	MissingOwner.Mid<String>.Inner unresolved;
}
// === end ===

// === case: parameterised_middle_wildcard_import_warns ===
// imports: com.etk2000.checkstyle.testhelpers.*
class InputPreferImportParameterisedMiddleWildcardImportSliceViolation {
	ClasspathGenericOuter.Mid<String>.Leaf leaf;
}
// === end ===

// === case: parameterised_middle_wildcard_no_bind ===
// imports: java.io.*
// skip-reason: cannot shorten the name: resolution depends on a wildcard import whose contents cannot be confirmed from this file
class InputPreferImportParameterisedMiddleWildcardNoBindSliceViolation {
	Map.Entry<String, Integer>.Member member;
}
// === end ===

// === case: parameterised_owner_and_last_fqn_imported_strips ===
// imports: com.foo.Outer
class InputPreferImportParameterisedOwnerAndLastFqnImportedStripsSliceViolation {
	Outer<String>.Inner<Integer> both;
}
// === end ===

// === case: parameterised_owner_annotated_arg_fqn_strips ===
// imports: com.foo.Outer
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
class InputPreferImportParameterisedOwnerAnnotatedArgFqnStripsSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	Outer<@Ann String>.Inner annotated;
}
// === end ===

// === case: parameterised_owner_annotated_member_fqn_strips ===
// imports: com.foo.Outer
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
class InputPreferImportParameterisedOwnerAnnotatedMemberFqnStripsSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	Outer<String>.@Ann Inner annotated;
}
// === end ===

// === case: parameterised_owner_annotated_prefix_segment_fqn ===
// imports: com.foo.Outer
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// skip-reason: cannot shorten the name: the qualified name is not contiguous at the violation column (comments, unusual whitespace, or a type annotation split the dotted run)
class InputPreferImportParameterisedOwnerAnnotatedPrefixSegmentFqnSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	com.foo.@Ann Outer<String>.Inner annotated;
}
// === end ===

// === case: parameterised_owner_cast_fqn_strips ===
// imports: com.foo.Outer
class InputPreferImportParameterisedOwnerCastFqnStripsSliceViolation {
	Outer<String>.Inner cast(Object obj) {
		return (Outer<String>.Inner) obj;
	}
}
// === end ===

// === case: parameterised_owner_classpath_fqn_imported_strips ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathGenericOuter
class InputPreferImportParameterisedOwnerClasspathFqnImportedStripsSliceViolation {
	interface Sink {
		void accept(ClasspathGenericOuter<String>.Inner item);
	}
}
// === end ===

// === case: parameterised_owner_classpath_fqn_member_import_only_skip ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathGenericOuter.Inner
// skip-reason: cannot shorten the name: no single-type import, same-package type, or java.lang type binds the short name (adding an import is the general PreferImport fixer's job)
class InputPreferImportParameterisedOwnerClasspathFqnMemberImportOnlySkipSliceViolation {
	com.etk2000.checkstyle.testhelpers.ClasspathGenericOuter<String>.Inner qualified;
}
// === end ===

// === case: parameterised_owner_classpath_fqn_skip ===
// skip-reason: cannot shorten the name: no single-type import, same-package type, or java.lang type binds the short name (adding an import is the general PreferImport fixer's job)
class InputPreferImportParameterisedOwnerClasspathFqnSkipSliceViolation {
	com.etk2000.checkstyle.testhelpers.ClasspathGenericOuter<String>.Inner qualified;
}
// === end ===

// === case: parameterised_owner_commented_fqn ===
// imports: com.foo.Outer
// skip-reason: cannot shorten the name: the qualified name is not contiguous at the violation column (comments, unusual whitespace, or a type annotation split the dotted run)
class InputPreferImportParameterisedOwnerCommentedFqnSliceViolation {
	com.foo/* c */.Outer<String>.Inner commented;
}
// === end ===

// === case: parameterised_owner_extends_fqn_strips ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathGenericOuter
class InputPreferImportParameterisedOwnerExtendsFqnStripsSliceViolation {
	static class Sub extends ClasspathGenericOuter<String>.Inner {
		Sub(ClasspathGenericOuter<String> outer) {
			outer.super();
		}
	}
}
// === end ===

// === case: parameterised_owner_fqn_with_fqn_arg_strips ===
// imports: com.foo.Outer
// imports: java.util.List
class InputPreferImportParameterisedOwnerFqnWithFqnArgStripsSliceViolation {
	Outer<List<String>>.Inner both;
}
// === end ===

// === case: parameterised_owner_implements_fqn_strips ===
// imports: com.foo.Outer
class InputPreferImportParameterisedOwnerImplementsFqnStripsSliceViolation {
	static class Impl implements Outer<String>.Iface {}
}
// === end ===

// === case: parameterised_owner_instanceof_fqn_skip ===
// skip-reason: cannot shorten the name: no single-type import, same-package type, or java.lang type binds the short name (adding an import is the general PreferImport fixer's job)
class InputPreferImportParameterisedOwnerInstanceofFqnSkipSliceViolation {
	boolean isInner(Object obj) {
		return obj instanceof com.foo.Outer<?>.Inner;
	}
}
// === end ===

// === case: parameterised_owner_method_ref_fqn ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathGenericOuter
// imports: java.util.function.Function
class InputPreferImportParameterisedOwnerMethodRefFqnSliceViolation {
	Function<ClasspathGenericOuter<String>.Inner, Object> reference = ClasspathGenericOuter<String>.Inner::value;
}
// === end ===

// === case: parameterised_owner_method_ref_split_comment_fqn ===
// imports: com.foo.Outer
// skip-reason: cannot shorten the name: the qualified name is not contiguous at the violation column (comments, unusual whitespace, or a type annotation split the dotted run)
class InputPreferImportParameterisedOwnerMethodRefSplitCommentFqnSliceViolation {
	Object reference = com.foo/* c */.Outer<String>.Inner::value; /* was java.lang.Runnable */
}
// === end ===

// === case: parameterised_owner_method_ref_unreadable_supertype ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathGenericOuter
// imports: java.util.function.Function
// skip-reason: cannot shorten the name: a supertype that cannot be read may pass down a member type of the same name
class InputPreferImportParameterisedOwnerMethodRefUnreadableSupertypeSliceViolation {
	static class Sub extends MissingSupertype {
		Function<ClasspathGenericOuter<String>.Inner, Object> reference = com.etk2000.checkstyle.testhelpers.ClasspathGenericOuter<String>.Inner::value;
	}
}
// === end ===

// === case: parameterised_owner_multi_declarator_fqn_strips ===
// imports: com.foo.Outer
class InputPreferImportParameterisedOwnerMultiDeclaratorFqnStripsSliceViolation {
	Outer<String>.Inner first, second;
}
// === end ===

// === case: parameterised_owner_new_diamond_fqn ===
// skip-reason: cannot shorten the name: no single-type import, same-package type, or java.lang type binds the short name (adding an import is the general PreferImport fixer's job)
class InputPreferImportParameterisedOwnerNewDiamondFqnSliceViolation {
	Object create() {
		return new com.foo.Outer<>.Inner();
	}
}
// === end ===

// === case: parameterised_owner_new_fqn_strips ===
// imports: com.foo.Outer
class InputPreferImportParameterisedOwnerNewFqnStripsSliceViolation {
	Object create() {
		return new Outer<String>.Inner();
	}

	Object createAnonymous() {
		return new Outer<String>.Inner() {};
	}
}
// === end ===

// === case: parameterised_owner_offclasspath_fqn_imported_strips ===
// imports: com.foo.Outer
class InputPreferImportParameterisedOwnerOffclasspathFqnImportedStripsSliceViolation {
	Outer<String>.Inner owner;
}
// === end ===

// === case: parameterised_owner_offclasspath_fqn_skip ===
// skip-reason: cannot shorten the name: no single-type import, same-package type, or java.lang type binds the short name (adding an import is the general PreferImport fixer's job)
class InputPreferImportParameterisedOwnerOffclasspathFqnSkipSliceViolation {
	com.foo.Outer<String>.Inner owner;
}
// === end ===

// === case: parameterised_owner_record_component_fqn_skip ===
// skip-reason: cannot shorten the name: no single-type import, same-package type, or java.lang type binds the short name (adding an import is the general PreferImport fixer's job)
class InputPreferImportParameterisedOwnerRecordComponentFqnSkipSliceViolation {
	record Holder(com.foo.Outer<String>.Inner inner) {}
}
// === end ===

// === case: parameterised_owner_type_arg_beside_string_fqn ===
// imports: com.foo.Outer
// imports: java.util.List
class InputPreferImportParameterisedOwnerTypeArgBesideStringFqnSliceViolation {
	List<Outer<String>.Inner> items = List.of("java.lang.Runnable");
}
// === end ===

// === case: parameterised_owner_type_arg_fqn_strips ===
// imports: com.foo.Outer
// imports: java.util.List
class InputPreferImportParameterisedOwnerTypeArgFqnStripsSliceViolation {
	List<? extends Outer<String>.Inner> bounded() {
		return null;
	}

	List<Outer<String>.Inner> items() {
		return null;
	}

	<T> T pick() {
		return null;
	}

	Object witness() {
		return this.<Outer<String>.Inner>pick();
	}
}
// === end ===

// === case: parameterised_owner_wildcard_arg_fqn_skip ===
// skip-reason: cannot shorten the name: no single-type import, same-package type, or java.lang type binds the short name (adding an import is the general PreferImport fixer's job)
class InputPreferImportParameterisedOwnerWildcardArgFqnSkipSliceViolation {
	com.foo.Outer<?>.Inner wild;
}
// === end ===

// === case: parameterised_owner_wrapped_before_owner_fqn ===
// imports: com.foo.Outer
// skip-reason: cannot shorten the name: the qualified name is not contiguous at the violation column (comments, unusual whitespace, or a type annotation split the dotted run)
class InputPreferImportParameterisedOwnerWrappedBeforeOwnerFqnSliceViolation {
	com.foo
		.Outer<String> /* was java.lang.Runnable */
		.Inner wrapped;
}
// === end ===

// === case: parameterised_owner_wrapped_fqn_strips ===
// imports: com.foo.Outer
class InputPreferImportParameterisedOwnerWrappedFqnStripsSliceViolation {
	Outer<String>
		.Inner wrapped;
}
// === end ===

// === case: parameterised_qualifier_annotation_fqn_in_owner_args ===
// imports: javax.annotation.Nonnull
class InputPreferImportParameterisedQualifierAnnotationFqnInOwnerArgsSliceViolation {
	static class Box<V> {
		class Item {}
	}

	Box<@Nonnull String>.Item field;
}
// === end ===

// === case: parameterised_qualifier_annotation_fqn_on_segment ===
// imports: javax.annotation.Nonnull
class InputPreferImportParameterisedQualifierAnnotationFqnOnSegmentSliceViolation {
	static class Box<V> {
		class Item {}
	}

	Box<String>.@Nonnull Item field;
}
// === end ===

// === case: parameterised_qualifier_between_two_fqns_one_line ===
// imports: java.util.List
// imports: java.util.Map
class InputPreferImportParameterisedQualifierBetweenTwoFqnsOneLineSliceViolation {
	static class Box<V> {
		class Item {}
	}

	Map<Box<String>.Item, List<String>> map;
}
// === end ===

// === case: parameterised_qualifier_classpath_imported_owner_raw_warns ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathGenericOuter
class InputPreferImportParameterisedQualifierClasspathImportedOwnerRawSliceViolation {
	ClasspathGenericOuter.Inner raw;
}
// === end ===

// === case: parameterised_qualifier_classpath_raw_fqn ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathGenericOuter.Inner
class InputPreferImportParameterisedQualifierClasspathRawFqnSliceViolation {
	Inner raw;
}
// === end ===

// === case: parameterised_qualifier_last_segment_inner_warns ===
class InputPreferImportParameterisedQualifierLastSegmentInnerSliceViolation {
	static class Plain {
		class Item<V> {}
	}

	Plain.Item<String> last;
}
// === end ===

// === case: parameterised_qualifier_method_ref_last_args_beside_variable_fqn ===
// imports: java.util.List
// imports: java.util.function.ToIntFunction
class InputPreferImportParameterisedQualifierMethodRefLastArgsBesideVariableFqnSliceViolation {
	ToIntFunction<List<String>> size(Object List) {
		return List<String>::size;
	}
}
// === end ===

// === case: parameterised_qualifier_method_ref_last_args_fqn ===
// imports: java.util.List
// imports: java.util.function.ToIntFunction
class InputPreferImportParameterisedQualifierMethodRefLastArgsFqnSliceViolation {
	ToIntFunction<List<String>> size = List<String>::size;
}
// === end ===

// === case: parameterised_qualifier_method_ref_raw_classpath_fqn ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathGenericOuter.Inner
// imports: java.util.function.Function
class InputPreferImportParameterisedQualifierMethodRefRawClasspathFqnSliceViolation {
	Function<Inner, Object> reference = Inner::value;
}
// === end ===

// === case: parameterised_qualifier_method_ref_raw_unreadable_supertype_warns ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathGenericOuter.Inner
// imports: java.util.function.Function
class InputPreferImportParameterisedQualifierMethodRefRawUnreadableSupertypeSliceViolation {
	static class Sub extends MissingSupertype {
		Function<Inner, Object> reference = com.etk2000.checkstyle.testhelpers.ClasspathGenericOuter.Inner::value;
	}
}
// === end ===

// === case: parameterised_qualifier_new_outer_instance_diamond_fqn ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathGenericOuter
class InputPreferImportParameterisedQualifierNewOuterInstanceDiamondFqnSliceViolation {
	Object create() {
		return new ClasspathGenericOuter<>().new Inner();
	}
}
// === end ===

// === case: parameterised_qualifier_new_outer_instance_fqn ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathGenericOuter
class InputPreferImportParameterisedQualifierNewOuterInstanceFqnSliceViolation {
	Object create() {
		return new ClasspathGenericOuter<String>().new Inner();
	}
}
// === end ===

// === case: parameterised_qualifier_offclasspath_last_args_fqn ===
// skip-reason: cannot shorten the name: no single-type import, same-package type, or java.lang type binds the short name (adding an import is the general PreferImport fixer's job)
class InputPreferImportParameterisedQualifierOffclasspathLastArgsFqnSliceViolation {
	com.foo.Outer.Inner<String> last;
}
// === end ===

// === case: parameterised_qualifier_offclasspath_raw_fqn ===
// skip-reason: cannot shorten the name: no single-type import, same-package type, or java.lang type binds the short name (adding an import is the general PreferImport fixer's job)
class InputPreferImportParameterisedQualifierOffclasspathRawFqnSliceViolation {
	com.foo.Outer.Inner raw;
}
// === end ===

// === case: parameterised_qualifier_offclasspath_three_segment_last_args_fqn ===
// skip-reason: cannot shorten the name: no single-type import, same-package type, or java.lang type binds the short name (adding an import is the general PreferImport fixer's job)
class InputPreferImportParameterisedQualifierOffclasspathThreeSegmentLastArgsFqnSliceViolation {
	com.foo.Outer.Mid.Leaf<String> last;
}
// === end ===

// === case: parameterised_qualifier_owner_type_arg_fqn ===
// imports: java.util.List
class InputPreferImportParameterisedQualifierOwnerTypeArgFqnSliceViolation {
	static class Box<V> {
		class Item {}
	}

	Box<List<String>>.Item field;
}
// === end ===

// === case: parameterised_qualifier_owner_type_arg_nested_warns ===
// imports: java.util.Map
class InputPreferImportParameterisedQualifierOwnerTypeArgNestedSliceViolation {
	static class Box<V> {
		class Item {}
	}

	Box<Map.Entry<String, Integer>>.Item field;
}
// === end ===

// === case: parameterised_qualifier_raw_annotated_fqn_segment ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// skip-reason: cannot shorten the name: the qualified name is not contiguous at the violation column (comments, unusual whitespace, or a type annotation split the dotted run)
class InputPreferImportParameterisedQualifierRawAnnotatedFqnSegmentSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	com.foo.@Ann Outer.Inner raw;
}
// === end ===

// === case: parameterised_qualifier_raw_annotated_segment_warns ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
class InputPreferImportParameterisedQualifierRawAnnotatedSegmentSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	static class Box<V> {
		class Item {}
	}

	Box.@Ann Item raw;
}
// === end ===

// === case: parameterised_qualifier_raw_inner_owner_warns ===
class InputPreferImportParameterisedQualifierRawInnerOwnerSliceViolation {
	static class Box<V> {
		class Item {}
	}

	Box.Item raw;
}
// === end ===

// === case: parameterised_qualifier_three_segment_last_warns ===
class InputPreferImportParameterisedQualifierThreeSegmentLastSliceViolation {
	static class Outer {
		static class Mid {
			class Leaf<V> {}
		}
	}

	Outer.Mid.Leaf<String> last;
}
// === end ===

// === case: parameterised_qualifier_type_arg_beside_fqn ===
// imports: java.util.List
class InputPreferImportParameterisedQualifierTypeArgBesideFqnSliceViolation {
	static class Box<V> {
		class Item {}
	}

	List<Box<String>.Item> items;
}
// === end ===

// === case: parameterised_qualifier_unresolved_root_raw_fqn ===
// skip-reason: cannot shorten the name: no single-type import, same-package type, or java.lang type binds the short name (adding an import is the general PreferImport fixer's job)
class InputPreferImportParameterisedQualifierUnresolvedRootRawFqnSliceViolation {
	MissingOwner.Inner raw;
}
// === end ===

// === case: parameterised_second_only_fqn_skip ===
// skip-reason: cannot shorten the name: no single-type import, same-package type, or java.lang type binds the short name (adding an import is the general PreferImport fixer's job)
class InputPreferImportParameterisedSecondOnlyFqnSkipSliceViolation {
	com.foo.A.B.C<Integer>.D x;
}
// === end ===