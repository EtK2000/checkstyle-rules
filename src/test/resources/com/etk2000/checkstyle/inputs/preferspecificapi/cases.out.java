package com.etk2000.checkstyle.inputs.preferspecificapi;

// === case: as_list_multiple_args ===
// imports: java.util.Arrays
// imports: java.util.List
class InputSpecificApiArraysAsListAsListMultipleArgsSliceViolation {
	void asListMultipleArgs() {
		final var list = List.of("a", "b", "c");
	}
}
// === end ===

// === case: as_list_no_args ===
// imports: java.util.Arrays
// imports: java.util.List
class InputSpecificApiArraysAsListAsListNoArgsSliceViolation {
	void asListNoArgs() {
		final var list = List.of();
	}
}
// === end ===

// === case: as_list_pattern_in_string_not_anchored ===
// imports: java.util.Arrays
// imports: java.util.List
class InputSpecificApiArraysAsListAsListPatternInStringNotAnchoredSliceViolation {
	void m(String s) {
		final var list = "Arrays.asList(" + List.of(s);
	}
}
// === end ===

// === case: as_list_single_arg ===
// imports: java.util.Arrays
// imports: java.util.List
class InputSpecificApiArraysAsListAsListSingleArgSliceViolation {
	void asListSingleArg(String s) {
		final var list = List.of(s);
	}
}
// === end ===

// === case: as_list_text_block_continuation ===
// imports: java.util.Arrays
// imports: java.util.List
class InputSpecificApiArraysAsListAsListTextBlockContinuationSliceViolation {
	String m() {
		return """
				""" + List.of("a").toString();
	}
}
// === end ===

// === case: assert_bare_assert_receiver_before_a_local_class_declared_later_in_the_method ===
// imports: org.junit.Assert
class InputSpecificApiAssertBareAssertReceiverBeforeALocalClassDeclaredLaterInTheMethodSliceViolation {
	void m(Object value) {
		Assert.assertNull(value);

		class Assert {
		}

		System.out.println(new Assert());
	}
}
// === end ===

// === case: assert_bare_assert_receiver_beside_field_of_a_non_enclosing_class ===
// imports: org.junit.Assert
class InputSpecificApiAssertBareAssertReceiverBesideFieldOfANonEnclosingClassSliceViolation {
	static class Helper {
		void assertEquals(Object expected, Object actual) {
		}
	}

	static class Sibling {
		Helper Assert = new Helper();
	}

	void m(Object value) {
		Assert.assertNull(value);
	}
}
// === end ===

// === case: assert_bare_assert_receiver_beside_pattern_in_another_method ===
// imports: org.junit.Assert
class InputSpecificApiAssertBareAssertReceiverBesidePatternInAnotherMethodSliceViolation {
	static class Helper {
		void assertEquals(Object expected, Object actual) {
		}
	}

	void m(Object value) {
		Assert.assertNull(value);
	}

	void other(Object candidate) {
		if (candidate instanceof Helper Assert)
			System.out.println(Assert);
	}
}
// === end ===

// === case: assert_bare_assert_receiver_beside_record_pattern_not_named_assert ===
// imports: org.junit.Assert
class InputSpecificApiAssertBareAssertReceiverBesideRecordPatternNotNamedAssertSliceViolation {
	record Box(Object inner) {}

	void m(Object candidate) {
		if (candidate instanceof Box(Object inner))
			Assert.assertNull(inner);
	}
}
// === end ===

// === case: assert_bare_assert_receiver_beside_switch_record_pattern_not_named_assert ===
// imports: org.junit.Assert
class InputSpecificApiAssertBareAssertReceiverBesideSwitchRecordPatternNotNamedAssertSliceViolation {
	record Box(Object inner) {}

	void m(Object candidate) {
		switch (candidate) {
			case Box(Object inner) -> Assert.assertNull(inner);
			default -> System.out.println(candidate);
		}
	}
}
// === end ===

// === case: assert_bare_assert_receiver_beside_unrelated_local_class ===
// imports: org.junit.Assert
class InputSpecificApiAssertBareAssertReceiverBesideUnrelatedLocalClassSliceViolation {
	void declares() {
		class Assert {
		}
	}

	void m(Object value) {
		Assert.assertNull(value);
	}
}
// === end ===

// === case: assert_bare_assert_receiver_in_for_each_over_a_variable_not_named_assert ===
// imports: java.util.List
// imports: org.junit.Assert
class InputSpecificApiAssertBareAssertReceiverInForEachOverAVariableNotNamedAssertSliceViolation {
	void m(List<Object> helpers) {
		for (var helper : helpers)
			Assert.assertNull(helper);
	}
}
// === end ===

// === case: assert_bare_assert_receiver_in_multi_parameter_lambda_not_named_assert ===
// imports: java.util.function.BiConsumer
// imports: org.junit.Assert
class InputSpecificApiAssertBareAssertReceiverInMultiParameterLambdaNotNamedAssertSliceViolation {
	BiConsumer<Object, Object> m() {
		return (helper, value) -> Assert.assertNull(value);
	}
}
// === end ===

// === case: assert_bare_assert_receiver_in_subclass_of_a_classpath_class_without_the_field ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathDocField
// imports: org.junit.Assert
class InputSpecificApiAssertBareAssertReceiverInSubclassOfAClasspathClassWithoutTheFieldSliceViolation extends ClasspathDocField {
	void m(Object value) {
		Assert.assertNull(value);
	}
}
// === end ===

// === case: assert_bare_assert_receiver_in_subclass_of_a_classpath_class_without_the_member_type ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathMemberTypes
// imports: org.junit.Assert
class InputSpecificApiAssertBareAssertReceiverInSubclassOfAClasspathClassWithoutTheMemberTypeSliceViolation extends ClasspathMemberTypes {
	void m(Object value) {
		Assert.assertNull(value);
	}
}
// === end ===

// === case: assert_bare_assert_receiver_in_subclass_of_a_same_file_class_without_the_field ===
// imports: org.junit.Assert
class InputSpecificApiAssertBareAssertReceiverInSubclassOfASameFileClassWithoutTheFieldSliceViolation {
	static class Base {
		Object other;
	}

	static class Sub extends Base {
		void m(Object value) {
			Assert.assertNull(value);
		}
	}
}
// === end ===

// === case: assert_bare_assert_receiver_null ===
// imports: org.junit.Assert
class InputSpecificApiAssertBareAssertReceiverNullSliceViolation {
	void m(Object value) {
		Assert.assertNull(value);
	}
}
// === end ===

// === case: assert_bare_assert_receiver_with_message_null ===
// imports: org.junit.Assert
class InputSpecificApiAssertBareAssertReceiverWithMessageNullSliceViolation {
	void m(Object value) {
		Assert.assertNull("msg", value);
	}
}
// === end ===

// === case: assert_bare_assert_receiver_with_message_null_reversed ===
// imports: org.junit.Assert
class InputSpecificApiAssertBareAssertReceiverWithMessageNullReversedSliceViolation {
	void m(Object value) {
		Assert.assertNull("msg", value);
	}
}
// === end ===

// === case: assert_bare_call_in_a_parameterized_inner_supertype_subclass ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertNull
class InputSpecificApiAssertBareCallInAParameterizedInnerSupertypeSubclassSliceViolation {
	static class Outer<T> {
		class Inner {
		}
	}

	static class Sub extends Outer<Object>.Inner {
		Sub(Outer<Object> outer) {
			outer.super();
		}

		void m(Object value) {
			assertNull(value);
		}
	}
}
// === end ===

// === case: assert_bare_call_parameterized_inner_supertype_declares_assert_null ===
// skip-reason: cannot rewrite the assertion: an enclosing class has a method named like its replacement
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertBareCallParameterizedInnerSupertypeDeclaresAssertNullSliceViolation {
	static class Outer<T> {
		class Inner {
			void assertNull(Object actual) {
			}
		}
	}

	static class Sub extends Outer<Object>.Inner {
		Sub(Outer<Object> outer) {
			outer.super();
		}

		void m(Object value) {
			assertEquals(null, value);
		}
	}
}
// === end ===

// === case: assert_bare_receiver_in_a_parameterized_inner_supertype_subclass ===
// imports: org.junit.Assert
class InputSpecificApiAssertBareReceiverInAParameterizedInnerSupertypeSubclassSliceViolation {
	static class Outer<T> {
		class Inner {
		}
	}

	static class Sub extends Outer<Object>.Inner {
		Sub(Outer<Object> outer) {
			outer.super();
		}

		void m(Object value) {
			Assert.assertNull(value);
		}
	}
}
// === end ===

// === case: assert_comment_before_kept_argument_rejected ===
// skip-reason: cannot rewrite: unrecognized API pattern
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertCommentBeforeKeptArgumentRejectedSliceViolation {
	void assertCommentBeforeKeptArgumentRejected(Object x) {
		assertEquals(null, /* note */x);
	}
}
// === end ===

// === case: assert_comment_before_lparen_rejected ===
// skip-reason: cannot rewrite: unrecognized API pattern
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertCommentBeforeLparenRejectedSliceViolation {
	void assertCommentBeforeLparenRejected(Object x) {
		assertEquals/* note */(null, x);
	}
}
// === end ===

// === case: assert_comment_inside_qualified_receiver ===
class InputSpecificApiAssertCommentInsideQualifiedReceiverSliceViolation {
	void assertCommentInsideQualifiedReceiver(Object x) {
		org.junit./* note */Assert.assertNull(x);
	}
}
// === end ===

// === case: assert_donor_after_unrelated_wildcard ===
// imports: static java.util.Map.*
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertNull
class InputSpecificApiAssertDonorAfterUnrelatedWildcardSliceViolation {
	void assertDonorAfterUnrelatedWildcard(Object value) {
		assertNull(value);
	}
}
// === end ===

// === case: assert_donor_assertj_wildcard_then_j5 ===
// imports: static org.assertj.core.api.Assertions.*
// imports: static org.junit.jupiter.api.Assertions.assertEquals
// imports: static org.junit.jupiter.api.Assertions.assertNull
class InputSpecificApiAssertDonorAssertjWildcardThenJ5SliceViolation {
	void assertDonorAssertjWildcardThenJ5(Object a, Object b, Object x) {
		assertNull(x);
	}
}
// === end ===

// === case: assert_donor_enclosing_class_declares_replacement ===
// skip-reason: cannot rewrite the assertion: an enclosing class has a method named like its replacement
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertDonorEnclosingClassDeclaresReplacementSliceViolation {
	static void assertNull(int code) {
	}

	void m(Object value) {
		assertEquals(null, value);
	}
}
// === end ===

// === case: assert_donor_enclosing_superclass_declares_replacement ===
// skip-reason: cannot rewrite the assertion: an enclosing class has a method named like its replacement
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertDonorEnclosingSuperclassDeclaresReplacementSliceViolation {
	static class Base {
		static void assertNull(int code) {
		}
	}

	static class Sub extends Base {
		void m(Object value) {
			assertEquals(null, value);
		}
	}
}
// === end ===

// === case: assert_donor_example_assert_then_j4 ===
// imports: static com.example.Assert.assertSame
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertNull
class InputSpecificApiAssertDonorExampleAssertThenJ4SliceViolation {
	void assertDonorExampleAssertThenJ4(Object a, Object b, Object x) {
		assertSame(a, b);
		assertNull(x);
	}
}
// === end ===

// === case: assert_donor_example_assertions_then_j5 ===
// imports: static com.example.Assertions.assertSame
// imports: static org.junit.jupiter.api.Assertions.assertEquals
// imports: static org.junit.jupiter.api.Assertions.assertNull
class InputSpecificApiAssertDonorExampleAssertionsThenJ5SliceViolation {
	void assertDonorExampleAssertionsThenJ5(Object a, Object b, Object x) {
		assertSame(a, b);
		assertNull(x);
	}
}
// === end ===

// === case: assert_donor_holder_wildcard_beside_shadowing_wildcard ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathAssertNullHolder.*
// imports: static org.junit.Assert.*
// imports: static org.junit.Assert.assertNull
class InputSpecificApiAssertDonorHolderWildcardBesideShadowingWildcardSliceViolation {
	void m(Object value) {
		assertNull(value);
	}
}
// === end ===

// === case: assert_donor_holder_wildcard_beside_shadowing_wildcard_with_bare_call ===
// skip-reason: cannot rewrite the assertion: a static import of its replacement would clash with one from another class
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathAssertNullHolder.*
// imports: static org.junit.Assert.*
class InputSpecificApiAssertDonorHolderWildcardBesideShadowingWildcardWithBareCallSliceViolation {
	void m(Object value) {
		assertNull(1, 2);
		assertEquals(null, value);
	}
}
// === end ===

// === case: assert_donor_holder_wildcard_beside_shadowing_wildcard_with_qualified_call ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathAssertNullHolder
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathAssertNullHolder.*
// imports: static org.junit.Assert.*
// imports: static org.junit.Assert.assertNull
class InputSpecificApiAssertDonorHolderWildcardBesideShadowingWildcardWithQualifiedCallSliceViolation {
	void m(Object value) {
		ClasspathAssertNullHolder.assertNull(1, 2);
		assertNull(value);
	}
}
// === end ===

// === case: assert_donor_ignores_foreign_assertion_import ===
// imports: static org.assertj.core.api.Assertions.assertThat
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertNull
class InputSpecificApiAssertDonorIgnoresForeignAssertionImportSliceViolation {
	void assertDonorIgnoresForeignAssertionImport(Object result) {
		assertThat(result);
		assertNull(result);
	}
}
// === end ===

// === case: assert_donor_j4_single_and_wildcard_beside_j5_wildcard ===
// skip-reason: cannot rewrite the assertion: a static import of its replacement would clash with one from another class
// imports: static org.junit.Assert.*
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.jupiter.api.Assertions.*
class InputSpecificApiAssertDonorJ4SingleAndWildcardBesideJ5WildcardSliceViolation {
	void m(Object value) {
		assertEquals(null, value);
	}
}
// === end ===

// === case: assert_donor_j4_then_j4 ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertNotEquals
// imports: static org.junit.Assert.assertNull
class InputSpecificApiAssertDonorJ4ThenJ4SliceViolation {
	void assertDonorJ4ThenJ4(Object a, Object b, Object x) {
		assertNotEquals(a, b);
		assertNull(x);
	}
}
// === end ===

// === case: assert_donor_j4_then_j5 ===
// skip-reason: cannot rewrite the assertion: a static import of its replacement would clash with one from another class
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.jupiter.api.Assertions.assertNotEquals
class InputSpecificApiAssertDonorJ4ThenJ5SliceViolation {
	void assertDonorJ4ThenJ5(Object a, Object b, Object x) {
		assertNotEquals(a, b);
		assertEquals(null, x);
	}
}
// === end ===

// === case: assert_donor_j4_then_j5_wildcard ===
// skip-reason: cannot rewrite the assertion: a static import of its replacement would clash with one from another class
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.jupiter.api.Assertions.*
class InputSpecificApiAssertDonorJ4ThenJ5WildcardSliceViolation {
	void assertDonorJ4ThenJ5Wildcard(Object a, Object b, Object x) {
		assertEquals(null, x);
	}
}
// === end ===

// === case: assert_donor_j4_then_lookalike ===
// imports: static org.junit.Assert.assertEquals
// imports: static uk.example.Helper.assertSame
// imports: static org.junit.Assert.assertNull
class InputSpecificApiAssertDonorJ4ThenLookalikeSliceViolation {
	void assertDonorJ4ThenLookalike(Object a, Object b, Object x) {
		assertSame(a, b);
		assertNull(x);
	}
}
// === end ===

// === case: assert_donor_j4_then_lookalike_wildcard ===
// imports: static org.junit.Assert.assertEquals
// imports: static uk.example.Helper.*
// imports: static org.junit.Assert.assertNull
class InputSpecificApiAssertDonorJ4ThenLookalikeWildcardSliceViolation {
	void assertDonorJ4ThenLookalikeWildcard(Object a, Object b, Object x) {
		assertNull(x);
	}
}
// === end ===

// === case: assert_donor_j4_wildcard_then_j5 ===
// imports: static org.junit.Assert.*
// imports: static org.junit.jupiter.api.Assertions.assertNotEquals
class InputSpecificApiAssertDonorJ4WildcardThenJ5SliceViolation {
	void assertDonorJ4WildcardThenJ5(Object a, Object b, Object x) {
		assertNotEquals(a, b);
		assertNull(x);
	}
}
// === end ===

// === case: assert_donor_j4_wildcard_then_lookalike ===
// imports: static org.junit.Assert.*
// imports: static uk.example.Helper.assertSame
class InputSpecificApiAssertDonorJ4WildcardThenLookalikeSliceViolation {
	void assertDonorJ4WildcardThenLookalike(Object a, Object b, Object x) {
		assertSame(a, b);
		assertNull(x);
	}
}
// === end ===

// === case: assert_donor_j5_then_j4 ===
// skip-reason: cannot rewrite the assertion: a static import of its replacement would clash with one from another class
// imports: static org.junit.jupiter.api.Assertions.assertEquals
// imports: static org.junit.Assert.assertNotEquals
class InputSpecificApiAssertDonorJ5ThenJ4SliceViolation {
	void assertDonorJ5ThenJ4(Object a, Object b, Object x) {
		assertNotEquals(a, b);
		assertEquals(null, x);
	}
}
// === end ===

// === case: assert_donor_j5_then_j4_wildcard ===
// skip-reason: cannot rewrite the assertion: a static import of its replacement would clash with one from another class
// imports: static org.junit.jupiter.api.Assertions.assertEquals
// imports: static org.junit.Assert.*
class InputSpecificApiAssertDonorJ5ThenJ4WildcardSliceViolation {
	void assertDonorJ5ThenJ4Wildcard(Object a, Object b, Object x) {
		assertEquals(null, x);
	}
}
// === end ===

// === case: assert_donor_j5_then_j5 ===
// imports: static org.junit.jupiter.api.Assertions.assertEquals
// imports: static org.junit.jupiter.api.Assertions.assertNotEquals
// imports: static org.junit.jupiter.api.Assertions.assertNull
class InputSpecificApiAssertDonorJ5ThenJ5SliceViolation {
	void assertDonorJ5ThenJ5(Object a, Object b, Object x) {
		assertNotEquals(a, b);
		assertNull(x);
	}
}
// === end ===

// === case: assert_donor_j5_then_lookalike ===
// imports: static org.junit.jupiter.api.Assertions.assertEquals
// imports: static uk.example.Helper.assertSame
// imports: static org.junit.jupiter.api.Assertions.assertNull
class InputSpecificApiAssertDonorJ5ThenLookalikeSliceViolation {
	void assertDonorJ5ThenLookalike(Object a, Object b, Object x) {
		assertSame(a, b);
		assertNull(x);
	}
}
// === end ===

// === case: assert_donor_j5_then_lookalike_wildcard ===
// imports: static org.junit.jupiter.api.Assertions.assertEquals
// imports: static uk.example.Helper.*
// imports: static org.junit.jupiter.api.Assertions.assertNull
class InputSpecificApiAssertDonorJ5ThenLookalikeWildcardSliceViolation {
	void assertDonorJ5ThenLookalikeWildcard(Object a, Object b, Object x) {
		assertNull(x);
	}
}
// === end ===

// === case: assert_donor_j5_wildcard_then_lookalike ===
// imports: static org.junit.jupiter.api.Assertions.*
// imports: static uk.example.Helper.assertSame
class InputSpecificApiAssertDonorJ5WildcardThenLookalikeSliceViolation {
	void assertDonorJ5WildcardThenLookalike(Object a, Object b, Object x) {
		assertSame(a, b);
		assertNull(x);
	}
}
// === end ===

// === case: assert_donor_junit_assertions_extra_then_j5 ===
// imports: static org.junit.jupiter.api.AssertionsExtra.assertSame
// imports: static org.junit.jupiter.api.Assertions.assertEquals
// imports: static org.junit.jupiter.api.Assertions.assertNull
class InputSpecificApiAssertDonorJunitAssertionsExtraThenJ5SliceViolation {
	void assertDonorJunitAssertionsExtraThenJ5(Object a, Object b, Object x) {
		assertSame(a, b);
		assertNull(x);
	}
}
// === end ===

// === case: assert_donor_lookalike_then_j4 ===
// imports: static com.example.Helper.assertSame
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertNull
class InputSpecificApiAssertDonorLookalikeThenJ4SliceViolation {
	void assertDonorLookalikeThenJ4(Object a, Object b, Object x) {
		assertSame(a, b);
		assertNull(x);
	}
}
// === end ===

// === case: assert_donor_lookalike_then_j4_wildcard ===
// imports: static com.example.Helper.assertSame
// imports: static org.junit.Assert.*
class InputSpecificApiAssertDonorLookalikeThenJ4WildcardSliceViolation {
	void assertDonorLookalikeThenJ4Wildcard(Object a, Object b, Object x) {
		assertSame(a, b);
		assertNull(x);
	}
}
// === end ===

// === case: assert_donor_lookalike_wildcard_then_j4 ===
// imports: static com.example.Helper.*
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertNull
class InputSpecificApiAssertDonorLookalikeWildcardThenJ4SliceViolation {
	void assertDonorLookalikeWildcardThenJ4(Object a, Object b, Object x) {
		assertNull(x);
	}
}
// === end ===

// === case: assert_donor_other_class_single_import_of_replacement ===
// skip-reason: cannot rewrite the assertion: a static import of its replacement would clash with one from another class
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathAssertNullHolder.assertNull
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertDonorOtherClassSingleImportOfReplacementSliceViolation {
	void m(Object value) {
		assertNull(1, 2);
		assertEquals(null, value);
	}
}
// === end ===

// === case: assert_donor_outer_class_declares_replacement ===
// skip-reason: cannot rewrite the assertion: an enclosing class has a method named like its replacement
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertDonorOuterClassDeclaresReplacementSliceViolation {
	static class Inner {
		void m(Object value) {
			assertEquals(null, value);
		}
	}

	static void assertNull(int code) {
	}
}
// === end ===

// === case: assert_donor_replacement_already_imported ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertNull
class InputSpecificApiAssertDonorReplacementAlreadyImportedSliceViolation {
	void assertDonorReplacementAlreadyImported(Object a, Object b, Object x) {
		assertNull(a);
		assertNull(x);
	}
}
// === end ===

// === case: assert_donor_scan_ignores_text_block ===
// imports: static org.junit.Assert.*
class InputSpecificApiAssertDonorScanIgnoresTextBlockSliceViolation {
	static final String SNIPPET = """
			import static com.evil.Fake.assertEquals;
			""";

	void assertDonorScanIgnoresTextBlock(Object x) {
		assertNull(x);
	}
}
// === end ===

// === case: assert_donor_unrelated_wildcard_then_j4_wildcard ===
// imports: static java.util.Map.*
// imports: static org.junit.Assert.*
class InputSpecificApiAssertDonorUnrelatedWildcardThenJ4WildcardSliceViolation {
	void m(Object value) {
		assertNull(value);
	}
}
// === end ===

// === case: assert_equals_false ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertFalse
class InputSpecificApiAssertAssertEqualsFalseSliceViolation {
	void assertEqualsFalse() {
		assertFalse(1 == 2);
	}
}
// === end ===

// === case: assert_equals_false_parenthesized_literal_last ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertFalse
class InputSpecificApiAssertEqualsFalseParenthesizedLiteralLastSliceViolation {
	void m(boolean flag) {
		assertFalse(flag);
	}
}
// === end ===

// === case: assert_equals_false_reversed ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertFalse
class InputSpecificApiAssertAssertEqualsFalseReversedSliceViolation {
	void assertEqualsFalseReversed() {
		assertFalse(1 == 2);
	}
}
// === end ===

// === case: assert_equals_false_wildcard_import ===
// imports: static org.junit.Assert.*
class InputSpecificApiAssertAssertEqualsFalseWildcardImportSliceViolation {
	void assertEqualsFalseWildcardImport(boolean result) {
		assertFalse(result);
	}
}
// === end ===

// === case: assert_equals_null ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertNull
class InputSpecificApiAssertAssertEqualsNullSliceViolation {
	void assertEqualsNull() {
		assertNull(new Object());
	}
}
// === end ===

// === case: assert_equals_null_message_true_literal_last ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertEqualsNullMessageTrueLiteralLastSliceViolation {
	void m(boolean flag) {
		assertTrue(null, flag);
	}
}
// === end ===

// === case: assert_equals_null_reversed ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertNull
class InputSpecificApiAssertAssertEqualsNullReversedSliceViolation {
	void assertEqualsNullReversed() {
		assertNull(new Object());
	}
}
// === end ===

// === case: assert_equals_parenthesized_null_literal ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertNull
class InputSpecificApiAssertEqualsParenthesizedNullLiteralSliceViolation {
	void m(Object value) {
		assertNull(value);
	}
}
// === end ===

// === case: assert_equals_true ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertAssertEqualsTrueSliceViolation {
	void assertEqualsTrue() {
		assertTrue(1 == 1);
	}
}
// === end ===

// === case: assert_equals_true_bitwise_and_boolean_operands ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertEqualsTrueBitwiseAndBooleanOperandsSliceViolation {
	void m(boolean p, boolean q) {
		assertTrue(p & q);
	}
}
// === end ===

// === case: assert_equals_true_bitwise_and_boxed_operand ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertEqualsTrueBitwiseAndBoxedOperandSliceViolation {
	void m(boolean p, Boolean boxed) {
		assertTrue(p & boxed);
	}
}
// === end ===

// === case: assert_equals_true_bitwise_and_parenthesized_left ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertEqualsTrueBitwiseAndParenthesizedLeftSliceViolation {
	void m(boolean flag, Boolean boxed) {
		assertTrue((flag) & boxed);
	}
}
// === end ===

// === case: assert_equals_true_bitwise_or_boolean_operands ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertEqualsTrueBitwiseOrBooleanOperandsSliceViolation {
	void m(boolean p, boolean q) {
		assertTrue(p | q);
	}
}
// === end ===

// === case: assert_equals_true_bitwise_or_boxed_operands ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertEqualsTrueBitwiseOrBoxedOperandsSliceViolation {
	void m(Boolean boxed, Boolean other) {
		assertTrue(boxed | other);
	}
}
// === end ===

// === case: assert_equals_true_bitwise_xor_boolean_operands ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertEqualsTrueBitwiseXorBooleanOperandsSliceViolation {
	void m(boolean p, boolean q) {
		assertTrue(p ^ q);
	}
}
// === end ===

// === case: assert_equals_true_boolean_cast ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertEqualsTrueBooleanCastSliceViolation {
	void m(Object value) {
		assertTrue((boolean) value);
	}
}
// === end ===

// === case: assert_equals_true_boolean_field ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertEqualsTrueBooleanFieldSliceViolation {
	private boolean enabled;

	void m() {
		assertTrue(enabled);
	}
}
// === end ===

// === case: assert_equals_true_boolean_parameter ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertEqualsTrueBooleanParameterSliceViolation {
	void m(boolean flag) {
		assertTrue(flag);
	}
}
// === end ===

// === case: assert_equals_true_boolean_ternary ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertEqualsTrueBooleanTernarySliceViolation {
	void m(boolean pick, boolean first, boolean second) {
		assertTrue(pick ? first : second);
	}
}
// === end ===

// === case: assert_equals_true_both_literals ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertEqualsTrueBothLiteralsSliceViolation {
	void m() {
		assertTrue(false);
	}
}
// === end ===

// === case: assert_equals_true_classpath_boolean_call ===
// imports: java.util.List
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertEqualsTrueClasspathBooleanCallSliceViolation {
	void m(List<String> list) {
		assertTrue(list.isEmpty());
	}
}
// === end ===

// === case: assert_equals_true_enum_constant_boolean_reads ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertEqualsTrueEnumConstantBooleanReadsSliceViolation {
	enum Palette {
		LIGHT;

		static void inside() {
			assertTrue(LIGHT.enabled);
			assertTrue(LIGHT.isOn());
		}

		boolean enabled = true;

		boolean isOn() {
			return enabled;
		}
	}

	void outside() {
		assertTrue(Palette.LIGHT.enabled);
	}
}
// === end ===

// === case: assert_equals_true_greater_equal_operand ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertEqualsTrueGreaterEqualOperandSliceViolation {
	void m(int a, int b) {
		assertTrue(a >= b);
	}
}
// === end ===

// === case: assert_equals_true_greater_than_operand ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertEqualsTrueGreaterThanOperandSliceViolation {
	void m(int a, int b) {
		assertTrue(a > b);
	}
}
// === end ===

// === case: assert_equals_true_instanceof_operand ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertEqualsTrueInstanceofOperandSliceViolation {
	void m(Object o) {
		assertTrue(o instanceof String);
	}
}
// === end ===

// === case: assert_equals_true_instanceof_pattern_operand ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertEqualsTrueInstanceofPatternOperandSliceViolation {
	void m(Object o) {
		assertTrue(o instanceof String text);
	}
}
// === end ===

// === case: assert_equals_true_less_equal_operand ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertEqualsTrueLessEqualOperandSliceViolation {
	void m(int a, int b) {
		assertTrue(a <= b);
	}
}
// === end ===

// === case: assert_equals_true_less_than_operand ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertEqualsTrueLessThanOperandSliceViolation {
	void m(int a, int b) {
		assertTrue(a < b);
	}
}
// === end ===

// === case: assert_equals_true_less_than_operand_reversed ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertEqualsTrueLessThanOperandReversedSliceViolation {
	void m(int a, int b) {
		assertTrue(a < b);
	}
}
// === end ===

// === case: assert_equals_true_logical_and_operand ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertEqualsTrueLogicalAndOperandSliceViolation {
	void m(boolean p, boolean q) {
		assertTrue(p && q);
	}
}
// === end ===

// === case: assert_equals_true_logical_not_operand ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertEqualsTrueLogicalNotOperandSliceViolation {
	void m(boolean flag) {
		assertTrue(!flag);
	}
}
// === end ===

// === case: assert_equals_true_logical_or_operand ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertEqualsTrueLogicalOrOperandSliceViolation {
	void m(boolean p, boolean q) {
		assertTrue(p || q);
	}
}
// === end ===

// === case: assert_equals_true_mixed_ternary ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertEqualsTrueMixedTernarySliceViolation {
	void m(boolean pick, boolean flag, Boolean boxed) {
		assertTrue(pick ? flag : boxed);
	}
}
// === end ===

// === case: assert_equals_true_multiline_switch_operand ===
// skip-reason: cannot rewrite: unrecognized API pattern
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertEqualsTrueMultilineSwitchOperandSliceViolation {
	void m(int k, int a, int b) {
		assertEquals(
				true,
				switch (k) {
					case 1 -> a < b;
					default -> a > b;
				}
		);
	}
}
// === end ===

// === case: assert_equals_true_negated_logical_and_operand ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertEqualsTrueNegatedLogicalAndOperandSliceViolation {
	void m(boolean p, boolean q) {
		assertTrue(!(p && q));
	}
}
// === end ===

// === case: assert_equals_true_not_equal_operand ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertEqualsTrueNotEqualOperandSliceViolation {
	void m(int a, int b) {
		assertTrue(a != b);
	}
}
// === end ===

// === case: assert_equals_true_parenthesized_comparison_operand ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertEqualsTrueParenthesizedComparisonOperandSliceViolation {
	void m(int a, int b) {
		assertTrue(((a < b)));
	}
}
// === end ===

// === case: assert_equals_true_parenthesized_literal ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertEqualsTrueParenthesizedLiteralSliceViolation {
	void m(boolean flag) {
		assertTrue(flag);
	}
}
// === end ===

// === case: assert_equals_true_reversed ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertAssertEqualsTrueReversedSliceViolation {
	void assertEqualsTrueReversed() {
		assertTrue(1 == 1);
	}
}
// === end ===

// === case: assert_equals_true_same_file_boolean_method ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertEqualsTrueSameFileBooleanMethodSliceViolation {
	void m() {
		assertTrue(ready());
	}

	boolean ready() {
		return hashCode() > 0;
	}
}
// === end ===

// === case: assert_equals_true_static_boolean_call ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertEqualsTrueStaticBooleanCallSliceViolation {
	void m(String text) {
		assertTrue(Boolean.parseBoolean(text));
	}
}
// === end ===

// === case: assert_equals_true_switch_comparison_arms ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertEqualsTrueSwitchComparisonArmsSliceViolation {
	void m(int k, int a, int b) {
		final var picked = switch (k) {
			case 1 -> a < b;
			default -> a > b;
		};
		assertTrue(picked);
	}
}
// === end ===

// === case: assert_equals_true_ternary_comparison_arms ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertEqualsTrueTernaryComparisonArmsSliceViolation {
	void m(boolean pick, int a, int b) {
		assertTrue(pick ? a < b : a > b);
	}
}
// === end ===

// === case: assert_equals_true_var_local_from_boolean_call ===
// imports: java.util.List
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertEqualsTrueVarLocalFromBooleanCallSliceViolation {
	void m(List<String> list) {
		final var done = list.isEmpty();
		assertTrue(done);
	}
}
// === end ===

// === case: assert_equals_true_var_local_from_comparison ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertEqualsTrueVarLocalFromComparisonSliceViolation {
	void m(int a, int b) {
		final var same = a == b;
		assertTrue(same);
	}
}
// === end ===

// === case: assert_equals_wildcard_with_message_null ===
// imports: static org.junit.Assert.*
class InputSpecificApiAssertEqualsWildcardWithMessageNullSliceViolation {
	void m(Object value) {
		assertNull("msg", value);
	}
}
// === end ===

// === case: assert_equals_wildcard_with_message_null_reversed ===
// imports: static org.junit.Assert.*
class InputSpecificApiAssertEqualsWildcardWithMessageNullReversedSliceViolation {
	void m(Object value) {
		assertNull("msg", value);
	}
}
// === end ===

// === case: assert_equals_with_message_false ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertFalse
class InputSpecificApiAssertAssertEqualsWithMessageFalseSliceViolation {
	void assertEqualsWithMessageFalse() {
		assertFalse("msg", 1 == 2);
	}
}
// === end ===

// === case: assert_equals_with_message_false_reversed ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertFalse
class InputSpecificApiAssertAssertEqualsWithMessageFalseReversedSliceViolation {
	void assertEqualsWithMessageFalseReversed() {
		assertFalse("msg", 1 == 2);
	}
}
// === end ===

// === case: assert_equals_with_message_null ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertNull
class InputSpecificApiAssertAssertEqualsWithMessageNullSliceViolation {
	void assertEqualsWithMessageNull() {
		assertNull("msg", new Object());
	}
}
// === end ===

// === case: assert_equals_with_message_null_reversed ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertNull
class InputSpecificApiAssertAssertEqualsWithMessageNullReversedSliceViolation {
	void assertEqualsWithMessageNullReversed() {
		assertNull("msg", new Object());
	}
}
// === end ===

// === case: assert_equals_with_message_true ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertAssertEqualsWithMessageTrueSliceViolation {
	void assertEqualsWithMessageTrue() {
		assertTrue("msg", 1 == 1);
	}
}
// === end ===

// === case: assert_equals_with_message_true_boolean_parameter ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertEqualsWithMessageTrueBooleanParameterSliceViolation {
	void m(boolean flag) {
		assertTrue("msg", flag);
	}
}
// === end ===

// === case: assert_equals_with_message_true_reversed ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertAssertEqualsWithMessageTrueReversedSliceViolation {
	void assertEqualsWithMessageTrueReversed() {
		assertTrue("msg", 1 == 1);
	}
}
// === end ===

// === case: assert_extends_unrelated_classpath_class ===
// imports: java.util.ArrayList
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertNull
class InputSpecificApiAssertExtendsUnrelatedClasspathClassSliceViolation extends ArrayList<String> {
	void m(Object value) {
		assertNull(value);
	}
}
// === end ===

// === case: assert_in_anonymous_class_method ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertNull
class InputSpecificApiAssertInAnonymousClassMethodSliceViolation {
	void m(Object value) {
		final var probe = new Object() {
			void run() {
				assertNull(value);
			}
		};
		probe.run();
	}
}
// === end ===

// === case: assert_literal_first_pattern_in_comment_not_anchored ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertAssertLiteralFirstPatternInCommentNotAnchoredSliceViolation {
	void m() {
		/* assertEquals(true, x) */ assertTrue(1 == 1);
	}
}
// === end ===

// === case: assert_literal_last_pattern_in_comment_not_anchored ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertAssertLiteralLastPatternInCommentNotAnchoredSliceViolation {
	void m(boolean b) {
		/* assertEquals(x, true) */ assertTrue(b);
	}
}
// === end ===

// === case: assert_literal_middle_pattern_in_comment_not_anchored ===
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertNull
class InputSpecificApiAssertAssertLiteralMiddlePatternInCommentNotAnchoredSliceViolation {
	void m() {
		/* assertEquals(a, null, b) */ assertNull("msg", new Object());
	}
}
// === end ===

// === case: assert_not_equals_false ===
// imports: static org.junit.Assert.assertNotEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertAssertNotEqualsFalseSliceViolation {
	void assertNotEqualsFalse() {
		assertTrue(1 == 1);
	}
}
// === end ===

// === case: assert_not_equals_false_reversed ===
// imports: static org.junit.Assert.assertNotEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertAssertNotEqualsFalseReversedSliceViolation {
	void assertNotEqualsFalseReversed() {
		assertTrue(1 == 1);
	}
}
// === end ===

// === case: assert_not_equals_null ===
// imports: static org.junit.Assert.assertNotEquals
// imports: static org.junit.Assert.assertNotNull
class InputSpecificApiAssertAssertNotEqualsNullSliceViolation {
	void assertNotEqualsNull() {
		assertNotNull(new Object());
	}
}
// === end ===

// === case: assert_not_equals_null_boxed_boolean ===
// imports: static org.junit.Assert.assertNotEquals
// imports: static org.junit.Assert.assertNotNull
class InputSpecificApiAssertNotEqualsNullBoxedBooleanSliceViolation {
	void m(Boolean boxed) {
		assertNotNull(boxed);
	}
}
// === end ===

// === case: assert_not_equals_null_reversed ===
// imports: static org.junit.Assert.assertNotEquals
// imports: static org.junit.Assert.assertNotNull
class InputSpecificApiAssertAssertNotEqualsNullReversedSliceViolation {
	void assertNotEqualsNullReversed() {
		assertNotNull(new Object());
	}
}
// === end ===

// === case: assert_not_equals_true ===
// imports: static org.junit.Assert.assertNotEquals
// imports: static org.junit.Assert.assertFalse
class InputSpecificApiAssertAssertNotEqualsTrueSliceViolation {
	void assertNotEqualsTrue() {
		assertFalse(1 == 2);
	}
}
// === end ===

// === case: assert_not_equals_true_reversed ===
// imports: static org.junit.Assert.assertNotEquals
// imports: static org.junit.Assert.assertFalse
class InputSpecificApiAssertAssertNotEqualsTrueReversedSliceViolation {
	void assertNotEqualsTrueReversed() {
		assertFalse(1 == 2);
	}
}
// === end ===

// === case: assert_not_equals_with_message_false ===
// imports: static org.junit.Assert.assertNotEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertAssertNotEqualsWithMessageFalseSliceViolation {
	void assertNotEqualsWithMessageFalse() {
		assertTrue("msg", 1 == 1);
	}
}
// === end ===

// === case: assert_not_equals_with_message_false_reversed ===
// imports: static org.junit.Assert.assertNotEquals
// imports: static org.junit.Assert.assertTrue
class InputSpecificApiAssertAssertNotEqualsWithMessageFalseReversedSliceViolation {
	void assertNotEqualsWithMessageFalseReversed() {
		assertTrue("msg", 1 == 1);
	}
}
// === end ===

// === case: assert_not_equals_with_message_null ===
// imports: static org.junit.Assert.assertNotEquals
// imports: static org.junit.Assert.assertNotNull
class InputSpecificApiAssertAssertNotEqualsWithMessageNullSliceViolation {
	void assertNotEqualsWithMessageNull() {
		assertNotNull("msg", new Object());
	}
}
// === end ===

// === case: assert_not_equals_with_message_null_reversed ===
// imports: static org.junit.Assert.assertNotEquals
// imports: static org.junit.Assert.assertNotNull
class InputSpecificApiAssertAssertNotEqualsWithMessageNullReversedSliceViolation {
	void assertNotEqualsWithMessageNullReversed() {
		assertNotNull("msg", new Object());
	}
}
// === end ===

// === case: assert_not_equals_with_message_true ===
// imports: static org.junit.Assert.assertNotEquals
// imports: static org.junit.Assert.assertFalse
class InputSpecificApiAssertAssertNotEqualsWithMessageTrueSliceViolation {
	void assertNotEqualsWithMessageTrue() {
		assertFalse("msg", 1 == 2);
	}
}
// === end ===

// === case: assert_not_equals_with_message_true_reversed ===
// imports: static org.junit.Assert.assertNotEquals
// imports: static org.junit.Assert.assertFalse
class InputSpecificApiAssertAssertNotEqualsWithMessageTrueReversedSliceViolation {
	void assertNotEqualsWithMessageTrueReversed() {
		assertFalse("msg", 1 == 2);
	}
}
// === end ===

// === case: assert_not_reported_bare_assert_null_in_message_slot ===
// imports: org.junit.Assert
class InputSpecificApiAssertNotReportedBareAssertNullInMessageSlotSliceViolation {
	void m(Object result) {
		Assert.assertEquals(null, "foo", result);
	}
}
// === end ===

// === case: assert_not_reported_bare_assert_receiver_on_demand_import ===
// imports: org.junit.*
class InputSpecificApiAssertNotReportedBareAssertReceiverOnDemandImportSliceViolation {
	void m(Object value) {
		Assert.assertEquals(null, value);
	}
}
// === end ===

// === case: assert_not_reported_bare_receiver_in_a_class_with_an_unreadable_supertype ===
// imports: com.nonexistent.Base
// imports: org.junit.Assert
class InputSpecificApiAssertNotReportedBareReceiverInAClassWithAnUnreadableSupertypeSliceViolation extends Base {
	void m(Object value) {
		Assert.assertEquals(null, value);
	}
}
// === end ===

// === case: assert_not_reported_bare_receiver_inherited_member_type ===
// imports: org.junit.Assert
class InputSpecificApiAssertNotReportedBareReceiverInheritedMemberTypeSliceViolation {
	static class Base {
		static class Assert {
			static void assertEquals(Object expected, Object actual) {
			}
		}
	}

	static class Sub extends Base {
		void m(Object value) {
			Assert.assertEquals(null, value);
		}
	}
}
// === end ===

// === case: assert_not_reported_bare_receiver_local_class_beside_junit_import ===
// imports: org.junit.Assert
class InputSpecificApiAssertNotReportedBareReceiverLocalClassBesideJunitImportSliceViolation {
	Class<?> holder() {
		return Assert.class;
	}

	void m(Object value) {
		class Assert {
			static void assertEquals(Object expected, Object actual) {
			}
		}

		Assert.assertEquals(null, value);
	}
}
// === end ===

// === case: assert_not_reported_bare_receiver_same_file_class ===
class InputSpecificApiAssertNotReportedBareReceiverSameFileClassSliceViolation {
	static class Assert {
		static void assertEquals(Object expected, Object actual) {
		}
	}

	void m(Object value) {
		Assert.assertEquals(null, value);
	}
}
// === end ===

// === case: assert_not_reported_bare_receiver_same_file_class_beside_junit_import ===
// imports: org.junit.Assert
class InputSpecificApiAssertNotReportedBareReceiverSameFileClassBesideJunitImportSliceViolation {
	static class Assert {
		static void assertEquals(Object expected, Object actual) {
		}
	}

	void m(Object value) {
		Assert.assertEquals(null, value);
	}
}
// === end ===

// === case: assert_not_reported_bare_receiver_same_file_enum_beside_junit_import ===
// imports: org.junit.Assert
class InputSpecificApiAssertNotReportedBareReceiverSameFileEnumBesideJunitImportSliceViolation {
	enum Assert {
		INSTANCE;

		static void assertEquals(Object expected, Object actual) {
		}
	}

	void m(Object value) {
		Assert.assertEquals(null, value);
	}
}
// === end ===

// === case: assert_not_reported_bare_receiver_same_file_interface_beside_junit_import ===
// imports: org.junit.Assert
class InputSpecificApiAssertNotReportedBareReceiverSameFileInterfaceBesideJunitImportSliceViolation {
	interface Assert {
		static void assertEquals(Object expected, Object actual) {
		}
	}

	void m(Object value) {
		Assert.assertEquals(null, value);
	}
}
// === end ===

// === case: assert_not_reported_bare_receiver_same_file_record_beside_junit_import ===
// imports: org.junit.Assert
class InputSpecificApiAssertNotReportedBareReceiverSameFileRecordBesideJunitImportSliceViolation {
	record Assert() {
		static void assertEquals(Object expected, Object actual) {
		}
	}

	void m(Object value) {
		Assert.assertEquals(null, value);
	}
}
// === end ===

// === case: assert_not_reported_bare_receiver_single_static_import_of_a_field_named_assert ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathTypeNamedFields.Assert
// imports: org.junit.Assert
class InputSpecificApiAssertNotReportedBareReceiverSingleStaticImportOfAFieldNamedAssertSliceViolation {
	void m(Object value) {
		Assert.assertEquals(null, value);
	}
}
// === end ===

// === case: assert_not_reported_bare_receiver_static_on_demand_import_of_an_unreadable_class ===
// imports: static com.nonexistent.Holder.*
// imports: org.junit.Assert
class InputSpecificApiAssertNotReportedBareReceiverStaticOnDemandImportOfAnUnreadableClassSliceViolation {
	void m(Object value) {
		Assert.assertEquals(null, value);
	}
}
// === end ===

// === case: assert_not_reported_bare_testng_assert_receiver ===
// imports: org.testng.Assert
class InputSpecificApiAssertNotReportedBareTestngAssertReceiverSliceViolation {
	void m(Object value) {
		Assert.assertEquals(null, value);
	}
}
// === end ===

// === case: assert_not_reported_both_junit_wildcards ===
// imports: static org.junit.Assert.*
// imports: static org.junit.jupiter.api.Assertions.*
class InputSpecificApiAssertNotReportedBothJunitWildcardsSliceViolation {
	void m(Object value) {
		assertEquals("msg", null, value);
	}
}
// === end ===

// === case: assert_not_reported_catch_parameter_obscures_imported_assert ===
// imports: org.junit.Assert
class InputSpecificApiAssertNotReportedCatchParameterObscuresImportedAssertSliceViolation {
	static class HelperException extends RuntimeException {
		void assertEquals(Object expected, Object actual) {
		}
	}

	Class<?> holder() {
		return Assert.class;
	}

	void m(Runnable action, Object value) {
		try {
			action.run();
		}
		catch (HelperException Assert) {
			Assert.assertEquals(null, value);
		}
	}
}
// === end ===

// === case: assert_not_reported_classpath_field_obscures_imported_assert ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathAssertField
// imports: org.junit.Assert
class InputSpecificApiAssertNotReportedClasspathFieldObscuresImportedAssertSliceViolation extends ClasspathAssertField {
	Class<?> holder() {
		return Assert.class;
	}

	void m(Object value) {
		Assert.assertEquals(null, value);
	}
}
// === end ===

// === case: assert_not_reported_classpath_inherited_member_type_shadows_imported_assert ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathAssertMemberType
// imports: org.junit.Assert
class InputSpecificApiAssertNotReportedClasspathInheritedMemberTypeShadowsImportedAssertSliceViolation extends ClasspathAssertMemberType {
	void m(Object value) {
		Assert.assertEquals(null, value);
	}
}
// === end ===

// === case: assert_not_reported_enum_constant_obscures_imported_assert ===
// imports: org.junit.Assert
class InputSpecificApiAssertNotReportedEnumConstantObscuresImportedAssertSliceViolation {
	enum Helper {
		Assert;

		void assertEquals(Object expected, Object actual) {
		}

		void m(Object value) {
			Assert.assertEquals(null, value);
		}
	}

	Class<?> holder() {
		return Assert.class;
	}
}
// === end ===

// === case: assert_not_reported_equals_false_boxed_boolean ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedEqualsFalseBoxedBooleanSliceViolation {
	void m(Boolean boxed) {
		assertEquals(false, boxed);
	}
}
// === end ===

// === case: assert_not_reported_equals_true_boxed_boolean ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedEqualsTrueBoxedBooleanSliceViolation {
	void m(Boolean boxed) {
		assertEquals(true, boxed);
	}
}
// === end ===

// === case: assert_not_reported_equals_true_enum_constant_boxed_field ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedEqualsTrueEnumConstantBoxedFieldSliceViolation {
	enum Palette {
		LIGHT;

		static void inside() {
			assertEquals(true, LIGHT.enabled);
		}

		Boolean enabled = true;
	}
}
// === end ===

// === case: assert_not_reported_equals_with_trailing_message_null ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedEqualsWithTrailingMessageNullSliceViolation {
	void m() {
		assertEquals(null, new Object(), "msg");
	}
}
// === end ===

// === case: assert_not_reported_extends_assert ===
// imports: org.junit.Assert
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedExtendsAssertSliceViolation extends Assert {
	void m(Object value) {
		assertEquals(null, value);
	}
}
// === end ===

// === case: assert_not_reported_extends_assert_without_static_import ===
// imports: org.junit.Assert
class InputSpecificApiAssertNotReportedExtendsAssertWithoutStaticImportSliceViolation extends Assert {
	void assertNotReportedExtendsAssertWithoutStaticImport(Object x) {
		assertEquals(null, x);
	}
}
// === end ===

// === case: assert_not_reported_extends_assertions ===
// imports: org.junit.jupiter.api.Assertions
// imports: static org.junit.jupiter.api.Assertions.assertEquals
class InputSpecificApiAssertNotReportedExtendsAssertionsSliceViolation extends Assertions {
	void m(Object value) {
		assertEquals(null, value);
	}
}
// === end ===

// === case: assert_not_reported_field_obscures_imported_assert ===
// imports: org.junit.Assert
class InputSpecificApiAssertNotReportedFieldObscuresImportedAssertSliceViolation {
	static class Helper {
		void assertEquals(Object expected, Object actual) {
		}
	}

	Helper Assert = new Helper();

	Class<?> holder() {
		return Assert.class;
	}

	void m(Object value) {
		Assert.assertEquals(null, value);
	}
}
// === end ===

// === case: assert_not_reported_for_each_variable_obscures_imported_assert ===
// imports: java.util.List
// imports: org.junit.Assert
class InputSpecificApiAssertNotReportedForEachVariableObscuresImportedAssertSliceViolation {
	static class Helper {
		void assertEquals(Object expected, Object actual) {
		}
	}

	Class<?> holder() {
		return Assert.class;
	}

	void m(List<Helper> helpers, Object value) {
		for (var Assert : helpers)
			Assert.assertEquals(null, value);
	}
}
// === end ===

// === case: assert_not_reported_helper_in_a_parameterized_inner_supertype ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedHelperInAParameterizedInnerSupertypeSliceViolation {
	static class Outer<T> {
		class Inner {
			void assertEquals(Object expected, Object actual) {
			}
		}
	}

	static class Sub extends Outer<Object>.Inner {
		Sub(Outer<Object> outer) {
			outer.super();
		}

		void m(Object value) {
			assertEquals(null, value);
		}
	}
}
// === end ===

// === case: assert_not_reported_helper_in_enclosing_superclass ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedHelperInEnclosingSuperclassSliceViolation {
	static class Base {
		static void assertEquals(Object expected, Object actual) {
		}
	}

	static class Sub extends Base {
		void m(Object value) {
			assertEquals(null, value);
		}
	}
}
// === end ===

// === case: assert_not_reported_helper_in_outer_class ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedHelperInOuterClassSliceViolation {
	static class Inner {
		void m(Object value) {
			assertEquals(null, value);
		}
	}

	static void assertEquals(Object expected, Object actual) {
	}
}
// === end ===

// === case: assert_not_reported_in_anonymous_subclass_of_a_helper ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedInAnonymousSubclassOfAHelperSliceViolation {
	static class Helper {
		void assertEquals(Object expected, Object actual) {
		}
	}

	Object m(Object value) {
		return new Helper() {
			void run() {
				assertEquals(null, value);
			}
		};
	}
}
// === end ===

// === case: assert_not_reported_inherited_field_obscures_imported_assert ===
// imports: org.junit.Assert
class InputSpecificApiAssertNotReportedInheritedFieldObscuresImportedAssertSliceViolation {
	static class Helper {
		void assertEquals(Object expected, Object actual) {
		}
	}

	static class Base {
		Helper Assert = new Helper();
	}

	static class Sub extends Base {
		void m(Object value) {
			Assert.assertEquals(null, value);
		}
	}

	Class<?> holder() {
		return Assert.class;
	}
}
// === end ===

// === case: assert_not_reported_junit3_only ===
// imports: static junit.framework.Assert.assertEquals
class InputSpecificApiAssertNotReportedJunit3OnlySliceViolation {
	void assertNotReportedJunit3Only(Object x) {
		assertEquals(null, x);
	}
}
// === end ===

// === case: assert_not_reported_junit_and_other_class_single_imports ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathAssertEqualsHolder.assertEquals
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedJunitAndOtherClassSingleImportsSliceViolation {
	void m(Object value) {
		assertEquals(null, value);
	}
}
// === end ===

// === case: assert_not_reported_junit_import_in_block_comment ===
/*
import static org.junit.Assert.assertEquals;
*/
class InputSpecificApiAssertNotReportedJunitImportInBlockCommentSliceViolation {
	void assertNotReportedJunitImportInBlockComment(Object x) {
		assertEquals(null, x);
	}
}
// === end ===

// === case: assert_not_reported_junit_import_in_text_block ===
class InputSpecificApiAssertNotReportedJunitImportInTextBlockSliceViolation {
	static final String SNIPPET = """
			import static org.junit.Assert.assertEquals;
			""";

	void assertNotReportedJunitImportInTextBlock(Object x) {
		assertEquals(null, x);
	}
}
// === end ===

// === case: assert_not_reported_junit_static_import_of_other_member ===
// imports: org.junit.Assert
// imports: static org.junit.Assert.assertNotEquals
class InputSpecificApiAssertNotReportedJunitStaticImportOfOtherMemberSliceViolation extends Assert {
	void assertNotReportedJunitStaticImportOfOtherMember(Object a, Object b, Object x) {
		assertNotEquals(a, b);
		assertEquals(null, x);
	}
}
// === end ===

// === case: assert_not_reported_junit_wildcard_beside_declaring_wildcard ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathAssertEqualsHolder.*
// imports: static org.junit.Assert.*
class InputSpecificApiAssertNotReportedJunitWildcardBesideDeclaringWildcardSliceViolation {
	void m(Object value) {
		assertEquals(null, value);
	}
}
// === end ===

// === case: assert_not_reported_lambda_parameter_obscures_imported_assert ===
// imports: java.util.function.Consumer
// imports: org.junit.Assert
class InputSpecificApiAssertNotReportedLambdaParameterObscuresImportedAssertSliceViolation {
	static class Helper {
		void assertEquals(Object expected, Object actual) {
		}
	}

	Class<?> holder() {
		return Assert.class;
	}

	Consumer<Helper> m(Object value) {
		return Assert -> Assert.assertEquals(null, value);
	}
}
// === end ===

// === case: assert_not_reported_lookalike_import ===
// imports: static com.example.Helper.assertEquals
class InputSpecificApiAssertNotReportedLookalikeImportSliceViolation {
	void assertNotReportedLookalikeImport(Object x) {
		assertEquals(null, x);
	}
}
// === end ===

// === case: assert_not_reported_lookalike_imports_only ===
// imports: static com.example.Helper.assertEquals
// imports: static uk.example.Helper.assertSame
class InputSpecificApiAssertNotReportedLookalikeImportsOnlySliceViolation {
	void assertNotReportedLookalikeImportsOnly(Object a, Object b, Object x) {
		assertSame(a, b);
		assertEquals(null, x);
	}
}
// === end ===

// === case: assert_not_reported_lookalike_wildcard ===
// imports: static com.example.Helper.*
class InputSpecificApiAssertNotReportedLookalikeWildcardSliceViolation {
	void assertNotReportedLookalikeWildcard(Object x) {
		assertEquals(null, x);
	}
}
// === end ===

// === case: assert_not_reported_lookalike_wildcard_then_j4_wildcard ===
// imports: static com.example.Helper.*
// imports: static org.junit.Assert.*
class InputSpecificApiAssertNotReportedLookalikeWildcardThenJ4WildcardSliceViolation {
	void assertNotReportedLookalikeWildcardThenJ4Wildcard(Object x) {
		assertEquals(null, x);
	}
}
// === end ===

// === case: assert_not_reported_message_true_object_operand ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedMessageTrueObjectOperandSliceViolation {
	void m(Object value) {
		assertEquals("msg", true, value);
	}
}
// === end ===

// === case: assert_not_reported_multi_parameter_lambda_first_obscures_imported_assert ===
// imports: java.util.function.BiConsumer
// imports: org.junit.Assert
class InputSpecificApiAssertNotReportedMultiParameterLambdaFirstObscuresImportedAssertSliceViolation {
	static class Helper {
		void assertEquals(Object expected, Object actual) {
		}
	}

	Class<?> holder() {
		return Assert.class;
	}

	BiConsumer<Helper, Object> m() {
		return (Assert, value) -> Assert.assertEquals(null, value);
	}
}
// === end ===

// === case: assert_not_reported_multi_parameter_lambda_second_obscures_imported_assert ===
// imports: java.util.function.BiConsumer
// imports: org.junit.Assert
class InputSpecificApiAssertNotReportedMultiParameterLambdaSecondObscuresImportedAssertSliceViolation {
	static class Helper {
		void assertEquals(Object expected, Object actual) {
		}
	}

	Class<?> holder() {
		return Assert.class;
	}

	BiConsumer<Object, Helper> m() {
		return (value, Assert) -> Assert.assertEquals(null, value);
	}
}
// === end ===

// === case: assert_not_reported_negated_pattern_obscures_imported_assert ===
// imports: org.junit.Assert
class InputSpecificApiAssertNotReportedNegatedPatternObscuresImportedAssertSliceViolation {
	static class Helper {
		void assertEquals(Object expected, Object actual) {
		}
	}

	Class<?> holder() {
		return Assert.class;
	}

	void m(Object candidate, Object value) {
		if (!(candidate instanceof Helper Assert))
			return;

		Assert.assertEquals(null, value);
	}
}
// === end ===

// === case: assert_not_reported_non_static_junit_wildcard ===
// imports: org.junit.*
class InputSpecificApiAssertNotReportedNonStaticJunitWildcardSliceViolation extends Assert {
	void assertNotReportedNonStaticJunitWildcard(Object x) {
		assertEquals(null, x);
	}
}
// === end ===

// === case: assert_not_reported_not_equals_false_boxed_boolean ===
// imports: static org.junit.Assert.assertNotEquals
class InputSpecificApiAssertNotReportedNotEqualsFalseBoxedBooleanSliceViolation {
	void m(Boolean boxed) {
		assertNotEquals(false, boxed);
	}
}
// === end ===

// === case: assert_not_reported_not_equals_true_boxed_boolean ===
// imports: static org.junit.Assert.assertNotEquals
class InputSpecificApiAssertNotReportedNotEqualsTrueBoxedBooleanSliceViolation {
	void m(Boolean boxed) {
		assertNotEquals(true, boxed);
	}
}
// === end ===

// === case: assert_not_reported_not_equals_true_boxed_var_local ===
// imports: static org.junit.Assert.assertNotEquals
class InputSpecificApiAssertNotReportedNotEqualsTrueBoxedVarLocalSliceViolation {
	void m(String text) {
		final var boxed = Boolean.valueOf(text);
		assertNotEquals(true, boxed);
	}
}
// === end ===

// === case: assert_not_reported_not_equals_with_trailing_message_null ===
// imports: static org.junit.Assert.assertNotEquals
class InputSpecificApiAssertNotReportedNotEqualsWithTrailingMessageNullSliceViolation {
	void m() {
		assertNotEquals(null, new Object(), "msg");
	}
}
// === end ===

// === case: assert_not_reported_not_same_with_trailing_message ===
// imports: static org.junit.Assert.assertNotSame
class InputSpecificApiAssertNotReportedNotSameWithTrailingMessageSliceViolation {
	void m() {
		assertNotSame(null, new Object(), "msg");
	}
}
// === end ===

// === case: assert_not_reported_null_in_message_slot ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedNullInMessageSlotSliceViolation {
	void m(Object result) {
		assertEquals(null, "foo", result);
	}
}
// === end ===

// === case: assert_not_reported_null_message_object_operand_true ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedNullMessageObjectOperandTrueSliceViolation {
	void m(Object result) {
		assertEquals(null, result, true);
	}
}
// === end ===

// === case: assert_not_reported_parameter_obscures_imported_assert ===
// imports: org.junit.Assert
class InputSpecificApiAssertNotReportedParameterObscuresImportedAssertSliceViolation {
	static class Helper {
		void assertEquals(Object expected, Object actual) {
		}
	}

	Class<?> holder() {
		return Assert.class;
	}

	void m(Helper Assert, Object value) {
		Assert.assertEquals(null, value);
	}
}
// === end ===

// === case: assert_not_reported_pattern_obscures_imported_assert ===
// imports: org.junit.Assert
class InputSpecificApiAssertNotReportedPatternObscuresImportedAssertSliceViolation {
	static class Helper {
		void assertEquals(Object expected, Object actual) {
		}
	}

	Class<?> holder() {
		return Assert.class;
	}

	void m(Object candidate, Object value) {
		if (candidate instanceof Helper Assert)
			Assert.assertEquals(null, value);
	}
}
// === end ===

// === case: assert_not_reported_qualified_null_in_message_slot ===
class InputSpecificApiAssertNotReportedQualifiedNullInMessageSlotSliceViolation {
	void m(Object result) {
		org.junit.Assert.assertEquals(null, "foo", result);
	}
}
// === end ===

// === case: assert_not_reported_record_component_obscures_imported_assert ===
// imports: org.junit.Assert
class InputSpecificApiAssertNotReportedRecordComponentObscuresImportedAssertSliceViolation {
	static class Helper {
		void assertEquals(Object expected, Object actual) {
		}
	}

	record Wrapper(Helper Assert) {
		void m(Object value) {
			Assert.assertEquals(null, value);
		}
	}

	Class<?> holder() {
		return Assert.class;
	}
}
// === end ===

// === case: assert_not_reported_record_pattern_component_obscures_imported_assert ===
// imports: org.junit.Assert
class InputSpecificApiAssertNotReportedRecordPatternComponentObscuresImportedAssertSliceViolation {
	static class Helper {
		void assertEquals(Object expected, Object actual) {
		}
	}

	record Box(Helper inner) {}

	Class<?> holder() {
		return Assert.class;
	}

	void m(Object candidate, Object value) {
		if (candidate instanceof Box(Helper Assert))
			Assert.assertEquals(null, value);
	}
}
// === end ===

// === case: assert_not_reported_resource_obscures_imported_assert ===
// imports: org.junit.Assert
class InputSpecificApiAssertNotReportedResourceObscuresImportedAssertSliceViolation {
	static class Helper implements AutoCloseable {
		void assertEquals(Object expected, Object actual) {
		}

		@Override
		public void close() {
		}
	}

	Class<?> holder() {
		return Assert.class;
	}

	void m(Object value) {
		try (var Assert = new Helper()) {
			Assert.assertEquals(null, value);
		}
	}
}
// === end ===

// === case: assert_not_reported_same_file_helper ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedSameFileHelperSliceViolation {
	static void assertEquals(Object expected, Object actual) {
	}

	void m(Object value) {
		assertEquals(null, value);
	}
}
// === end ===

// === case: assert_not_reported_same_with_trailing_message ===
// imports: static org.junit.Assert.assertSame
class InputSpecificApiAssertNotReportedSameWithTrailingMessageSliceViolation {
	void m() {
		assertSame(null, new Object(), "msg");
	}
}
// === end ===

// === case: assert_not_reported_switch_record_pattern_component_obscures_imported_assert ===
// imports: org.junit.Assert
class InputSpecificApiAssertNotReportedSwitchRecordPatternComponentObscuresImportedAssertSliceViolation {
	static class Helper {
		void assertEquals(Object expected, Object actual) {
		}
	}

	record Box(Helper inner) {}

	Class<?> holder() {
		return Assert.class;
	}

	void m(Object candidate, Object value) {
		switch (candidate) {
			case Box(Helper Assert) -> Assert.assertEquals(null, value);
			default -> System.out.println(value);
		}
	}
}
// === end ===

// === case: assert_not_reported_testng_single_then_j4_wildcard ===
// imports: static org.testng.Assert.assertEquals
// imports: static org.junit.Assert.*
class InputSpecificApiAssertNotReportedTestngSingleThenJ4WildcardSliceViolation {
	void m(Object value) {
		assertEquals(null, value);
	}
}
// === end ===

// === case: assert_not_reported_true_bitwise_and_int_operands ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedTrueBitwiseAndIntOperandsSliceViolation {
	void m(int a, int b) {
		assertEquals(true, a & b);
	}
}
// === end ===

// === case: assert_not_reported_true_bitwise_and_parenthesized_left_unproven_right ===
// imports: java.util.Objects
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedTrueBitwiseAndParenthesizedLeftUnprovenRightSliceViolation {
	void m(boolean flag, Boolean boxed) {
		assertEquals(true, (flag) & Objects.requireNonNull(boxed));
	}
}
// === end ===

// === case: assert_not_reported_true_bitwise_not_operand ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedTrueBitwiseNotOperandSliceViolation {
	void m(int count) {
		assertEquals(true, ~count);
	}
}
// === end ===

// === case: assert_not_reported_true_bitwise_or_int_operands ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedTrueBitwiseOrIntOperandsSliceViolation {
	void m(int a, int b) {
		assertEquals(true, a | b);
	}
}
// === end ===

// === case: assert_not_reported_true_bitwise_xor_int_operands ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedTrueBitwiseXorIntOperandsSliceViolation {
	void m(int a, int b) {
		assertEquals(true, a ^ b);
	}
}
// === end ===

// === case: assert_not_reported_true_boolean_value_of ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedTrueBooleanValueOfSliceViolation {
	void m(String text) {
		assertEquals(true, Boolean.valueOf(text));
	}
}
// === end ===

// === case: assert_not_reported_true_boxed_cast ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedTrueBoxedCastSliceViolation {
	void m(Object value) {
		assertEquals(true, (Boolean) value);
	}
}
// === end ===

// === case: assert_not_reported_true_boxed_cast_literal ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedTrueBoxedCastLiteralSliceViolation {
	void m(boolean flag) {
		assertEquals((Boolean) true, flag);
	}
}
// === end ===

// === case: assert_not_reported_true_generic_operand ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedTrueGenericOperandSliceViolation {
	<T> void m(T value) {
		assertEquals(true, value);
	}
}
// === end ===

// === case: assert_not_reported_true_int_operand ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedTrueIntOperandSliceViolation {
	void m(int count) {
		assertEquals(true, count);
	}
}
// === end ===

// === case: assert_not_reported_true_map_boolean_value ===
// imports: java.util.Map
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedTrueMapBooleanValueSliceViolation {
	void m(Map<String, Boolean> flags) {
		assertEquals(true, flags.get("enabled"));
	}
}
// === end ===

// === case: assert_not_reported_true_map_object_value ===
// imports: java.util.Map
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedTrueMapObjectValueSliceViolation {
	void m(Map<String, Object> json) {
		assertEquals(true, json.get("enabled"));
	}
}
// === end ===

// === case: assert_not_reported_true_object_parameter ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedTrueObjectParameterSliceViolation {
	void m(Object value) {
		assertEquals(true, value);
	}
}
// === end ===

// === case: assert_not_reported_true_object_parameter_literal_last ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedTrueObjectParameterLiteralLastSliceViolation {
	void m(Object value) {
		assertEquals(value, true);
	}
}
// === end ===

// === case: assert_not_reported_true_string_operand ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedTrueStringOperandSliceViolation {
	void m(String text) {
		assertEquals(true, text);
	}
}
// === end ===

// === case: assert_not_reported_true_switch_boolean_and_boxed_arms ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedTrueSwitchBooleanAndBoxedArmsSliceViolation {
	void m(int k, boolean flag, Boolean boxed) {
		assertEquals(
				true,
				switch (k) {
					case 1 -> flag;
					default -> boxed;
				}
		);
	}
}
// === end ===

// === case: assert_not_reported_true_ternary_boxed_arms ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedTrueTernaryBoxedArmsSliceViolation {
	void m(boolean pick, Boolean boxed, Boolean other) {
		assertEquals(true, pick ? boxed : other);
	}
}
// === end ===

// === case: assert_not_reported_true_ternary_parenthesized_arm ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedTrueTernaryParenthesizedArmSliceViolation {
	void m(boolean pick, boolean flag, Boolean other) {
		assertEquals(true, pick ? (flag) : other);
	}
}
// === end ===

// === case: assert_not_reported_true_ternary_parenthesized_condition ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedTrueTernaryParenthesizedConditionSliceViolation {
	void m(boolean pick, boolean flag, Boolean other) {
		assertEquals(true, (pick) ? flag : other);
	}
}
// === end ===

// === case: assert_not_reported_true_unresolvable_call ===
// imports: com.nonexistent.Settings
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedTrueUnresolvableCallSliceViolation {
	void m(Settings settings) {
		assertEquals(true, settings.enabled());
	}
}
// === end ===

// === case: assert_not_reported_true_unresolvable_field ===
// imports: com.nonexistent.Settings
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertNotReportedTrueUnresolvableFieldSliceViolation {
	void m(Settings settings) {
		assertEquals(true, settings.enabled);
	}
}
// === end ===

// === case: assert_not_reported_variable_obscures_imported_assert ===
// imports: org.junit.Assert
class InputSpecificApiAssertNotReportedVariableObscuresImportedAssertSliceViolation {
	static class Helper {
		void assertEquals(Object expected, Object actual) {
		}
	}

	Class<?> holder() {
		return Assert.class;
	}

	void m(Object value) {
		final var Assert = new Helper();
		Assert.assertEquals(null, value);
	}
}
// === end ===

// === case: assert_not_reported_wildcard_null_in_message_slot ===
// imports: static org.junit.Assert.*
class InputSpecificApiAssertNotReportedWildcardNullInMessageSlotSliceViolation {
	void m(Object result) {
		assertEquals(null, "foo", result);
	}
}
// === end ===

// === case: assert_not_same_null ===
// imports: static org.junit.Assert.assertNotSame
// imports: static org.junit.Assert.assertNotNull
class InputSpecificApiAssertAssertNotSameNullSliceViolation {
	void assertNotSameNull() {
		assertNotNull(new Object());
	}
}
// === end ===

// === case: assert_not_same_null_reversed ===
// imports: static org.junit.Assert.assertNotSame
// imports: static org.junit.Assert.assertNotNull
class InputSpecificApiAssertAssertNotSameNullReversedSliceViolation {
	void assertNotSameNullReversed() {
		assertNotNull(new Object());
	}
}
// === end ===

// === case: assert_not_same_with_message ===
// imports: static org.junit.Assert.assertNotSame
// imports: static org.junit.Assert.assertNotNull
class InputSpecificApiAssertAssertNotSameWithMessageSliceViolation {
	void assertNotSameWithMessage() {
		assertNotNull("msg", new Object());
	}
}
// === end ===

// === case: assert_not_same_with_message_reversed ===
// imports: static org.junit.Assert.assertNotSame
// imports: static org.junit.Assert.assertNotNull
class InputSpecificApiAssertAssertNotSameWithMessageReversedSliceViolation {
	void assertNotSameWithMessageReversed() {
		assertNotNull("msg", new Object());
	}
}
// === end ===

// === case: assert_qualified_beside_same_file_helper ===
// imports: org.junit.Assert
class InputSpecificApiAssertQualifiedBesideSameFileHelperSliceViolation {
	static void assertEquals(Object expected, Object actual) {
	}

	void m(Object value) {
		Assert.assertNull(value);
	}
}
// === end ===

// === case: assert_qualified_beside_static_donor ===
// imports: static org.junit.Assert.assertEquals
class InputSpecificApiAssertQualifiedBesideStaticDonorSliceViolation {
	void assertQualifiedBesideStaticDonor(Object a, Object b, Object x) {
		assertEquals(a, b);
		org.junit.Assert.assertNull(x);
	}
}
// === end ===

// === case: assert_same_null ===
// imports: static org.junit.Assert.assertSame
// imports: static org.junit.Assert.assertNull
class InputSpecificApiAssertAssertSameNullSliceViolation {
	void assertSameNull() {
		assertNull(new Object());
	}
}
// === end ===

// === case: assert_same_null_reversed ===
// imports: static org.junit.Assert.assertSame
// imports: static org.junit.Assert.assertNull
class InputSpecificApiAssertAssertSameNullReversedSliceViolation {
	void assertSameNullReversed() {
		assertNull(new Object());
	}
}
// === end ===

// === case: assert_same_with_message ===
// imports: static org.junit.Assert.assertSame
// imports: static org.junit.Assert.assertNull
class InputSpecificApiAssertAssertSameWithMessageSliceViolation {
	void assertSameWithMessage() {
		assertNull("msg", new Object());
	}
}
// === end ===

// === case: assert_same_with_message_reversed ===
// imports: static org.junit.Assert.assertSame
// imports: static org.junit.Assert.assertNull
class InputSpecificApiAssertAssertSameWithMessageReversedSliceViolation {
	void assertSameWithMessageReversed() {
		assertNull("msg", new Object());
	}
}
// === end ===

// === case: assert_two_calls_in_lambdas ===
// imports: static org.junit.jupiter.api.Assertions.assertAll
// imports: static org.junit.jupiter.api.Assertions.assertEquals
// imports: static org.junit.jupiter.api.Assertions.assertNull
class InputSpecificApiAssertTwoCallsInLambdasSliceViolation {
	void assertTwoCallsInLambdas(Object a, Object b, Object c) {
		assertAll(() -> assertEquals(a, b), () -> assertNull(c));
	}
}
// === end ===

// === case: chained_call_get_zero ===
// imports: java.util.List
class InputSpecificApiReflectionChainedCallGetZeroSliceViolation {
	void chainedCallGetZero() {
		System.out.println(getList().getFirst());
	}

	List<String> getList() {
		return List.of("a");
	}
}
// === end ===

// === case: chained_call_index_of_contains ===
// skip-reason: cannot rewrite: unrecognized API pattern
class InputSpecificApiIndexOfChainedCallIndexOfContainsSliceViolation {
	void chainedCallIndexOfContains() {
		if (getName().indexOf("foo") != -1)
			System.out.println("found");
	}

	String getName() {
		return "food";
	}
}
// === end ===

// === case: chained_call_resolved_get_zero ===
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiReflectionChainedCallResolvedGetZeroSliceViolation {
	void chainedCallResolvedGetZero(List<String> list) {
		System.out.println(Collections.synchronizedList(list).getFirst());
	}
}
// === end ===

// === case: chained_call_resolved_index_of_char ===
class InputSpecificApiIndexOfCharChainedCallResolvedIndexOfCharSliceViolation {
	void chainedCallResolvedIndexOfChar(Object obj) {
		final var i = obj.toString().indexOf('x');
		System.out.println(i);
	}
}
// === end ===

// === case: chained_call_resolved_remove_first ===
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiReflectionChainedCallResolvedRemoveFirstSliceViolation {
	void chainedCallResolvedRemoveFirst(List<String> list) {
		Collections.synchronizedList(list).removeFirst();
	}
}
// === end ===

// === case: char_sequence_length_equals_zero ===
class InputSpecificApiIsEmptyCharSequenceLengthEqualsZeroSliceViolation {
	void m(CharSequence cs) {
		if (cs.isEmpty())
			System.out.println("empty");
	}
}
// === end ===

// === case: clean_char_arg ===
class InputSpecificApiIndexOfCharCleanCharArgSliceViolation {
	void cleanCharArg(String s) {
		final var i = s.indexOf('x');
		System.out.println(i);
	}
}
// === end ===

// === case: clean_empty_string ===
class InputSpecificApiIndexOfCharCleanEmptyStringSliceViolation {
	void cleanEmptyString(String s) {
		// empty string has no char-literal equivalent
		final var i = s.indexOf("");
		System.out.println(i);
	}
}
// === end ===

// === case: clean_multi_char_string ===
class InputSpecificApiIndexOfCharCleanMultiCharStringSliceViolation {
	void cleanMultiCharString(String s) {
		final var i = s.indexOf("xy");
		System.out.println(i);
	}
}
// === end ===

// === case: clean_variable_arg ===
class InputSpecificApiIndexOfCharCleanVariableArgSliceViolation {
	void cleanVariableArg(String s, String needle) {
		final var i = s.indexOf(needle);
		System.out.println(i);
	}
}
// === end ===

// === case: collect_pattern_in_string_not_anchored ===
// imports: java.util.List
// imports: java.util.stream.Collectors
class InputSpecificApiToListCollectPatternInStringNotAnchoredSliceViolation {
	void m(List<String> list) {
		final var result = ".collect(Collectors.toList())" + list.stream().toList();
	}
}
// === end ===

// === case: collect_to_list ===
// imports: java.util.List
// imports: java.util.stream.Collectors
class InputSpecificApiToListCollectToListSliceViolation {
	void collectToList(List<String> list) {
		final var result = list.stream()
				.filter(s -> !s.isEmpty())
				.toList();
	}
}
// === end ===

// === case: collect_to_unmodifiable_list ===
// imports: java.util.List
// imports: java.util.stream.Collectors
class InputSpecificApiToListCollectToUnmodifiableListSliceViolation {
	void collectToUnmodifiableList(List<String> list) {
		final var result = list.stream()
				.filter(s -> !s.isEmpty())
				.toList();
	}
}
// === end ===

// === case: compact_constructor_scope ===
// skip-reason: cannot rewrite: unrecognized API pattern
record InputSpecificApiIndexOfCompactConstructorScopeSliceViolation(String value) {
	InputSpecificApiIndexOfCompactConstructorScopeSliceViolation {
		if (value.indexOf("foo") != -1)
			throw new IllegalArgumentException();
	}
}
// === end ===

// === case: constructor_scope ===
class InputSpecificApiIsEmptyConstructorScopeSliceViolation {
	InputSpecificApiIsEmptyConstructorScopeSliceViolation(String value) {
		if (value.isEmpty())
			throw new IllegalArgumentException();
	}
}
// === end ===

// === case: double_quote_escape ===
class InputSpecificApiIndexOfCharDoubleQuoteEscapeSliceViolation {
	void doubleQuoteEscape(String s) {
		final var i = s.indexOf('"');
		System.out.println(i);
	}
}
// === end ===

// === case: empty_list ===
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiCollectionsEmptyEmptyListSliceViolation {
	void emptyList() {
		final var list = List.of();
	}
}
// === end ===

// === case: empty_list_pattern_in_string_not_anchored ===
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiCollectionsEmptyEmptyListPatternInStringNotAnchoredSliceViolation {
	void m() {
		final var x = "Collections.emptyList()" + List.of();
	}
}
// === end ===

// === case: empty_map ===
// imports: java.util.Collections
// imports: java.util.Map
class InputSpecificApiCollectionsEmptyEmptyMapSliceViolation {
	void emptyMap() {
		final var map = Map.of();
	}
}
// === end ===

// === case: empty_set ===
// imports: java.util.Collections
// imports: java.util.Set
class InputSpecificApiCollectionsEmptyEmptySetSliceViolation {
	void emptySet() {
		final var set = Set.of();
	}
}
// === end ===

// === case: enum_constant_receiver_chained_call_returning_a_list ===
// imports: java.util.List
class InputSpecificApiEnumConstantReceiverChainedCallReturningAListSliceViolation {
	enum Palette {
		LIGHT;

		int first() {
			return LIGHT.items().getFirst().length();
		}

		List<String> items() {
			return List.of("a");
		}
	}
}
// === end ===

// === case: enum_constant_receiver_not_reported_annotated_constant ===
class InputSpecificApiEnumConstantReceiverNotReportedAnnotatedConstantSliceViolation {
	enum Palette {
		@Deprecated
		LIGHT;

		int first() {
			return LIGHT.get(0);
		}

		int get(int index) {
			return index;
		}
	}
}
// === end ===

// === case: enum_constant_receiver_not_reported_fail_closed_rules ===
class InputSpecificApiEnumConstantReceiverNotReportedFailClosedRulesSliceViolation {
	enum Palette {
		LIGHT;

		boolean empty() {
			return LIGHT.size() == 0;
		}

		int first() {
			return LIGHT.remove(0) + LIGHT.indexOf("x");
		}

		int indexOf(String text) {
			return -1;
		}

		int remove(int index) {
			return index;
		}

		int size() {
			return 1;
		}
	}
}
// === end ===

// === case: enum_constant_receiver_not_reported_in_a_constant_body ===
class InputSpecificApiEnumConstantReceiverNotReportedInAConstantBodySliceViolation {
	enum Palette {
		LIGHT {
			@Override
			int pick() {
				return DARK.get(0) + DARK.get(DARK.size() - 1) + (DARK.indexOf("xy") != -1 ? 1 : 0);
			}
		},
		DARK;

		int get(int index) {
			return index;
		}

		int indexOf(String text) {
			return -1;
		}

		int pick() {
			return 0;
		}

		int size() {
			return 1;
		}
	}
}
// === end ===

// === case: enum_constant_receiver_not_reported_in_a_lambda ===
// imports: java.util.function.IntSupplier
class InputSpecificApiEnumConstantReceiverNotReportedInALambdaSliceViolation {
	enum Palette {
		LIGHT;

		IntSupplier first() {
			return () -> LIGHT.get(0);
		}

		int get(int index) {
			return index;
		}
	}
}
// === end ===

// === case: enum_constant_receiver_not_reported_in_a_local_enum ===
class InputSpecificApiEnumConstantReceiverNotReportedInALocalEnumSliceViolation {
	int m() {
		enum Local {
			A;

			int first() {
				return A.get(0);
			}

			int get(int index) {
				return index;
			}
		}

		return Local.A.first();
	}
}
// === end ===

// === case: enum_constant_receiver_not_reported_in_an_anonymous_class ===
class InputSpecificApiEnumConstantReceiverNotReportedInAnAnonymousClassSliceViolation {
	enum Palette {
		LIGHT;

		Object first() {
			return new Object() {
				@Override
				public String toString() {
					return String.valueOf(LIGHT.get(0));
				}
			};
		}

		int get(int index) {
			return index;
		}
	}
}
// === end ===

// === case: enum_constant_receiver_not_reported_in_enum_method ===
class InputSpecificApiEnumConstantReceiverNotReportedInEnumMethodSliceViolation {
	enum Palette {
		LIGHT;

		int get(int index) {
			return index;
		}

		int indexOf(String text) {
			return -1;
		}

		int pick() {
			return LIGHT.get(0) + LIGHT.get(LIGHT.size() - 1) + (LIGHT.indexOf("xy") != -1 ? 1 : 0);
		}

		int size() {
			return 1;
		}
	}
}
// === end ===

// === case: enum_constant_receiver_not_reported_in_nested_class ===
class InputSpecificApiEnumConstantReceiverNotReportedInNestedClassSliceViolation {
	enum Palette {
		LIGHT;

		static class Reader {
			int pick() {
				return LIGHT.get(0) + LIGHT.get(LIGHT.size() - 1) + (LIGHT.indexOf("xy") != -1 ? 1 : 0);
			}
		}

		int get(int index) {
			return index;
		}

		int indexOf(String text) {
			return -1;
		}

		int size() {
			return 1;
		}
	}
}
// === end ===

// === case: enum_constant_receiver_not_reported_in_static_method ===
class InputSpecificApiEnumConstantReceiverNotReportedInStaticMethodSliceViolation {
	enum Palette {
		LIGHT;

		static int pick() {
			return LIGHT.get(0) + LIGHT.get(LIGHT.size() - 1) + (LIGHT.indexOf("xy") != -1 ? 1 : 0);
		}

		int get(int index) {
			return index;
		}

		int indexOf(String text) {
			return -1;
		}

		int size() {
			return 1;
		}
	}
}
// === end ===

// === case: enum_constant_receiver_not_reported_qualified ===
class InputSpecificApiEnumConstantReceiverNotReportedQualifiedSliceViolation {
	enum Palette {
		LIGHT;

		int get(int index) {
			return index;
		}
	}

	int first() {
		return Palette.LIGHT.get(0);
	}
}
// === end ===

// === case: enum_constant_receiver_var_local_partner ===
// imports: java.util.List
class InputSpecificApiEnumConstantReceiverVarLocalPartnerSliceViolation {
	enum Palette {
		LIGHT;

		static int ends(List<String> source) {
			final var names = List.copyOf(source);
			return names.getFirst().length() + names.getLast().length();
		}
	}
}
// === end ===

// === case: enum_constant_string_builder_field_not_reported ===
class InputSpecificApiEnumConstantStringBuilderFieldNotReportedSliceViolation {
	enum Palette {
		LIGHT;

		static boolean blank() {
			return LIGHT.text.equals("");
		}

		final StringBuilder text = new StringBuilder();
	}
}
// === end ===

// === case: enum_constant_string_reads ===
class InputSpecificApiEnumConstantStringReadsSliceViolation {
	enum Palette {
		LIGHT;

		static boolean blank() {
			return LIGHT.text.isEmpty() || LIGHT.name().isBlank();
		}

		final String text = "";
	}

	String spaced() {
		return Palette.LIGHT.text.replace("x", "y");
	}
}
// === end ===

// === case: equals_empty ===
class InputSpecificApiStringMethodEqualsEmptySliceViolation {
	void equalsEmpty(String s) {
		if (s.isEmpty())
			System.out.println("empty");
	}
}
// === end ===

// === case: equals_empty_beside_a_class_type_parameter_not_named_string ===
class InputSpecificApiEqualsEmptyBesideAClassTypeParameterNotNamedStringSliceViolation {
	static class Box<T> {
		boolean m(String s) {
			return s.isEmpty();
		}
	}
}
// === end ===

// === case: equals_empty_beside_an_annotation_type_not_named_string ===
class InputSpecificApiEqualsEmptyBesideAnAnnotationTypeNotNamedStringSliceViolation {
	@interface Strings {
	}

	boolean m(String s) {
		return s.isEmpty();
	}
}
// === end ===

// === case: equals_empty_field_read_through_a_same_file_variable ===
class InputSpecificApiStringMethodEqualsEmptyFieldReadThroughASameFileVariableSliceViolation {
	String name = "";

	void m(InputSpecificApiStringMethodEqualsEmptyFieldReadThroughASameFileVariableSliceViolation other) {
		System.out.println(other.name.isEmpty());
	}
}
// === end ===

// === case: equals_empty_for_each_var_over_a_parameterized_iterable ===
// imports: java.util.Iterator
// imports: java.util.List
class InputSpecificApiStringMethodEqualsEmptyForEachVarOverAParameterizedIterableSliceViolation {
	static class Rows implements Iterable<String> {
		@Override
		public Iterator<String> iterator() {
			return List.of("a").iterator();
		}
	}

	boolean anyEmpty(Rows rows) {
		for (var row : rows) {
			if (row.isEmpty())
				return true;
		}
		return false;
	}
}
// === end ===

// === case: equals_empty_foreign_receiver_rejected ===
class InputSpecificApiStringMethodEqualsEmptyForeignReceiverRejectedSliceViolation {
	void m(Object o, String s) {
		if (o.equals("") || s.isEmpty())
			System.out.println("empty");
	}
}
// === end ===

// === case: equals_empty_not_reported_annotation_type_named_string ===
class InputSpecificApiEqualsEmptyNotReportedAnnotationTypeNamedStringSliceViolation {
	@interface String {
	}

	boolean m(String s) {
		return s.equals("");
	}
}
// === end ===

// === case: equals_empty_not_reported_class_type_parameter_named_string ===
class InputSpecificApiEqualsEmptyNotReportedClassTypeParameterNamedStringSliceViolation {
	static class Box<String> {
		boolean m(String s) {
			return s.equals("");
		}
	}
}
// === end ===

// === case: equals_empty_not_reported_for_each_var_over_a_raw_iterable ===
// imports: java.util.Iterator
// imports: java.util.List
class InputSpecificApiStringMethodEqualsEmptyNotReportedForEachVarOverARawIterableSliceViolation {
	static class Rows implements Iterable {
		@Override
		public Iterator<String> iterator() {
			return List.of("a").iterator();
		}
	}

	boolean anyEmpty(Rows rows) {
		for (var row : rows) {
			if (row.equals(""))
				return true;
		}
		return false;
	}
}
// === end ===

// === case: equals_empty_package_private_member_string_other_package ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathPackagePrivateString
class InputSpecificApiStringMethodEqualsEmptyPackagePrivateMemberStringOtherPackageSliceViolation extends ClasspathPackagePrivateString {
	boolean empty(String s) {
		return s.isEmpty();
	}
}
// === end ===

// === case: equals_empty_package_private_member_string_same_package ===
// package: com.etk2000.checkstyle.testhelpers
class InputSpecificApiStringMethodEqualsEmptyPackagePrivateMemberStringSamePackageSliceViolation extends ClasspathPackagePrivateString {
	boolean empty(String s) {
		return s.equals("");
	}

	boolean emptyOf(Object o) {
		return o.toString().isEmpty();
	}
}
// === end ===

// === case: equals_empty_pattern_in_comment_not_anchored ===
class InputSpecificApiStringMethodEqualsEmptyPatternInCommentNotAnchoredSliceViolation {
	void m(String s) {
		if (/* .equals("") */ s.isEmpty())
			System.out.println("x");
	}
}
// === end ===

// === case: equals_empty_qualified_string_parameter ===
class InputSpecificApiStringMethodEqualsEmptyQualifiedStringParameterSliceViolation {
	void m(java.lang.String s) {
		if (s.isEmpty())
			System.out.println("empty");
	}
}
// === end ===

// === case: equals_empty_same_file_call_returning_string ===
class InputSpecificApiStringMethodEqualsEmptySameFileCallReturningStringSliceViolation {
	String getName() {
		return "";
	}

	void m() {
		System.out.println(getName().isEmpty());
	}
}
// === end ===

// === case: equals_empty_string_builder_to_string ===
class InputSpecificApiStringMethodEqualsEmptyStringBuilderToStringSliceViolation {
	void m(StringBuilder sb) {
		if (sb.toString().isEmpty())
			System.out.println("empty");
	}
}
// === end ===

// === case: equals_empty_this_qualified_string_field ===
class InputSpecificApiStringMethodEqualsEmptyThisQualifiedStringFieldSliceViolation {
	String name = "";

	void m(String name) {
		if (this.name.isEmpty())
			System.out.println("empty");
	}
}
// === end ===

// === case: escape_backslash ===
class InputSpecificApiIndexOfCharEscapeBackslashSliceViolation {
	void escapeBackslash(String s) {
		final var i = s.indexOf('\\');
		System.out.println(i);
	}
}
// === end ===

// === case: escape_newline ===
class InputSpecificApiIndexOfCharEscapeNewlineSliceViolation {
	void escapeNewline(String s) {
		final var i = s.indexOf('\n');
		System.out.println(i);
	}
}
// === end ===

// === case: for_each_var_receiver_get_zero_list_element ===
// imports: java.util.List
class InputSpecificApiForEachVarReceiverGetZeroListElementSliceViolation {
	void first(List<List<String>> rows) {
		for (var row : rows)
			System.out.println(row.getFirst());
	}
}
// === end ===

// === case: for_each_var_receiver_get_zero_not_reported_map_element ===
// imports: java.util.List
// imports: java.util.Map
class InputSpecificApiForEachVarReceiverGetZeroNotReportedMapElementSliceViolation {
	void first(List<Map<Integer, String>> rows) {
		for (var row : rows)
			System.out.println(row.get(0));
	}
}
// === end ===

// === case: for_each_var_receiver_get_zero_not_reported_unproven_iterable ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputSpecificApiForEachVarReceiverGetZeroNotReportedUnprovenIterableSliceViolation {
	void first(boolean flag, List<List<String>> a, ArrayList<List<String>> b) {
		for (var row : flag ? a : b)
			System.out.println(row.get(0));
	}
}
// === end ===

// === case: format_block_comment ===
class InputSpecificApiStringFormatFormatBlockCommentSliceViolation {
	void formatBlockComment(String name) {
		final var s = "Hi %s".formatted(name /* ) */);
	}
}
// === end ===

// === case: format_char_literal_in_args ===
class InputSpecificApiStringFormatFormatCharLiteralInArgsSliceViolation {
	void formatCharLiteralInArgs() {
		final var s = "%c".formatted(')');
	}
}
// === end ===

// === case: format_escaped_quotes ===
class InputSpecificApiStringFormatFormatEscapedQuotesSliceViolation {
	void formatEscapedQuotes(String name) {
		final var s = "Say \"hi\"".formatted(name);
	}
}
// === end ===

// === case: format_nested_parens ===
class InputSpecificApiStringFormatFormatNestedParensSliceViolation {
	void formatNestedParens() {
		final var s = "Hello %s".formatted(getName());
	}

	String getName() {
		return "x";
	}
}
// === end ===

// === case: format_non_literal_first_rejected ===
class InputSpecificApiStringFormatNonLiteralFirstRejectedSliceViolation {
	void m(String fmt, String a) {
		final var s = String.format(fmt, a) + "%s".formatted(a);
	}
}
// === end ===

// === case: format_one_arg ===
class InputSpecificApiStringFormatFormatOneArgSliceViolation {
	void formatOneArg(String name) {
		final var s = "Hello %s".formatted(name);
	}
}
// === end ===

// === case: format_pattern_in_string_not_anchored ===
class InputSpecificApiStringFormatFormatPatternInStringNotAnchoredSliceViolation {
	void m(int n) {
		final var s = "String.format(" + "%d".formatted(n);
	}
}
// === end ===

// === case: format_single_literal ===
class InputSpecificApiStringFormatFormatSingleLiteralSliceViolation {
	void formatSingleLiteral() {
		final var s = "literal";
	}
}
// === end ===

// === case: format_string_literal_paren ===
class InputSpecificApiStringFormatFormatStringLiteralParenSliceViolation {
	void formatStringLiteralParen(String name) {
		final var s = "Result (%s)".formatted(name);
	}
}
// === end ===

// === case: format_strip_empty_literal ===
class InputSpecificApiStringFormatFormatStripEmptyLiteralSliceViolation {
	void formatStripEmptyLiteral() {
		final var s = "";
	}
}
// === end ===

// === case: format_strip_escape_backslash ===
class InputSpecificApiStringFormatFormatStripEscapeBackslashSliceViolation {
	void formatStripEscapeBackslash() {
		final var s = "dir\\";
	}
}
// === end ===

// === case: format_strip_escape_newline ===
class InputSpecificApiStringFormatFormatStripEscapeNewlineSliceViolation {
	void formatStripEscapeNewline() {
		final var s = "a\nb";
	}
}
// === end ===

// === case: format_strip_escape_space ===
class InputSpecificApiStringFormatFormatStripEscapeSpaceSliceViolation {
	void formatStripEscapeSpace() {
		final var s = "\s";
	}
}
// === end ===

// === case: format_strip_escaped_apostrophe ===
class InputSpecificApiStringFormatFormatStripEscapedApostropheSliceViolation {
	void formatStripEscapedApostrophe() {
		final var s = "it\'s";
	}
}
// === end ===

// === case: format_strip_escaped_quotes ===
class InputSpecificApiStringFormatFormatStripEscapedQuotesSliceViolation {
	void formatStripEscapedQuotes() {
		final var s = "say \"hi\"";
	}
}
// === end ===

// === case: format_strip_octal_dollar ===
class InputSpecificApiStringFormatFormatStripOctalDollarSliceViolation {
	void formatStripOctalDollar() {
		final var s = "\044";
	}
}
// === end ===

// === case: format_strip_unicode_dollar ===
class InputSpecificApiStringFormatFormatStripUnicodeDollarSliceViolation {
	void formatStripUnicodeDollar() {
		final var s = "\u0024";
	}
}
// === end ===

// === case: format_strip_unicode_escaped_backslash_newline ===
class InputSpecificApiStringFormatFormatStripUnicodeEscapedBackslashNewlineSliceViolation {
	void m() {
		final var s = "\u005cn";
	}
}
// === end ===

// === case: format_trailing_backslash_in_literal ===
class InputSpecificApiStringFormatFormatTrailingBackslashInLiteralSliceViolation {
	void formatTrailingBackslashInLiteral(String path) {
		final var s = "dir\\".formatted(path);
	}
}
// === end ===

// === case: format_two_args ===
class InputSpecificApiStringFormatFormatTwoArgsSliceViolation {
	void formatTwoArgs(String name, int age) {
		final var s = "Hello %s, age %d".formatted(name, age);
	}
}
// === end ===

// === case: get_first_assert_throws_runtime_exception ===
// imports: java.util.List
// imports: static org.junit.jupiter.api.Assertions.assertThrows
class InputSpecificApiGetFirstAssertThrowsRuntimeExceptionSliceViolation {
	void m(List<String> list) {
		assertThrows(RuntimeException.class, () -> list.getFirst());
	}
}
// === end ===

// === case: get_first_finally_without_catch ===
// imports: java.util.List
class InputSpecificApiGetFirstFinallyWithoutCatchSliceViolation {
	String m(List<String> list) {
		try {
			return list.getFirst();
		}
		finally {
			list.clear();
		}
	}
}
// === end ===

// === case: get_first_in_the_catch_of_an_index_out_of_bounds_try ===
// imports: java.util.List
class InputSpecificApiGetFirstInTheCatchOfAnIndexOutOfBoundsTrySliceViolation {
	String m(List<String> list) {
		try {
			return list.toString();
		}
		catch (IndexOutOfBoundsException e) {
			return list.getFirst();
		}
	}
}
// === end ===

// === case: get_first_index_out_of_bounds_and_no_such_element_caught ===
// imports: java.util.List
// imports: java.util.NoSuchElementException
class InputSpecificApiGetFirstIndexOutOfBoundsAndNoSuchElementCaughtSliceViolation {
	String m(List<String> list) {
		try {
			return list.getFirst();
		}
		catch (IndexOutOfBoundsException | NoSuchElementException e) {
			return null;
		}
	}
}
// === end ===

// === case: get_first_inner_runtime_exception_caught_inside_an_index_out_of_bounds_try ===
// imports: java.util.List
class InputSpecificApiGetFirstInnerRuntimeExceptionCaughtInsideAnIndexOutOfBoundsTrySliceViolation {
	String m(List<String> list) {
		try {
			try {
				return list.getFirst();
			}
			catch (RuntimeException e) {
				return null;
			}
		}
		catch (IndexOutOfBoundsException e) {
			return "";
		}
	}
}
// === end ===

// === case: get_first_lambda_beside_a_non_exception_class_literal ===
// imports: java.util.List
// imports: java.util.function.Supplier
class InputSpecificApiGetFirstLambdaBesideANonExceptionClassLiteralSliceViolation {
	<T> T m(Class<T> type, Supplier<T> supplier) {
		return type.cast(supplier.get());
	}

	String n(List<String> list) {
		return m(String.class, () -> list.getFirst());
	}
}
// === end ===

// === case: get_first_lambda_in_a_try_catching_runtime_exception ===
// imports: java.util.List
class InputSpecificApiGetFirstLambdaInATryCatchingRuntimeExceptionSliceViolation {
	List<String> m(List<String> lines, List<String> header) {
		try {
			return lines.stream().map(line -> header.getFirst() + line).toList();
		}
		catch (RuntimeException e) {
			return List.of();
		}
	}
}
// === end ===

// === case: get_first_local_class_in_an_index_out_of_bounds_try ===
// imports: java.util.List
class InputSpecificApiGetFirstLocalClassInAnIndexOutOfBoundsTrySliceViolation {
	void m(List<String> list) {
		try {
			class Printer {
				void print() {
					System.out.println(list.getFirst());
				}
			}

			new Printer().print();
		}
		catch (IndexOutOfBoundsException e) {
			System.out.println(e);
		}
	}
}
// === end ===

// === case: get_first_not_reported_anonymous_class_in_an_index_out_of_bounds_try ===
// imports: java.util.List
class InputSpecificApiGetFirstNotReportedAnonymousClassInAnIndexOutOfBoundsTrySliceViolation {
	void m(List<String> list) {
		try {
			new Thread() {
				@Override
				public void run() {
					System.out.println(list.get(0));
				}
			}.run();
		}
		catch (IndexOutOfBoundsException e) {
			System.out.println(e);
		}
	}
}
// === end ===

// === case: get_first_not_reported_array_index_out_of_bounds_caught ===
// imports: java.util.List
class InputSpecificApiGetFirstNotReportedArrayIndexOutOfBoundsCaughtSliceViolation {
	String m(List<String> list) {
		try {
			return list.get(0);
		}
		catch (ArrayIndexOutOfBoundsException e) {
			return null;
		}
	}
}
// === end ===

// === case: get_first_not_reported_array_index_out_of_bounds_in_an_assert_throws_anonymous_class ===
// imports: java.util.List
// imports: org.junit.jupiter.api.function.Executable
// imports: static org.junit.jupiter.api.Assertions.assertThrows
class InputSpecificApiGetFirstNotReportedArrayIndexOutOfBoundsInAnAssertThrowsAnonymousClassSliceViolation {
	void m(List<String> list) {
		assertThrows(
				ArrayIndexOutOfBoundsException.class,
				new Executable() {
					private final String prefix = "";

					@Override
					public void execute() {
						System.out.println(prefix + list.get(0));
					}
				}
		);
	}
}
// === end ===

// === case: get_first_not_reported_assert_throws_index_out_of_bounds ===
// imports: java.util.List
// imports: static org.junit.jupiter.api.Assertions.assertThrows
class InputSpecificApiGetFirstNotReportedAssertThrowsIndexOutOfBoundsSliceViolation {
	void m(List<String> list) {
		assertThrows(IndexOutOfBoundsException.class, () -> list.get(0));
	}
}
// === end ===

// === case: get_first_not_reported_assert_throws_no_such_element ===
// imports: java.util.List
// imports: java.util.NoSuchElementException
// imports: static org.junit.jupiter.api.Assertions.assertThrows
class InputSpecificApiGetFirstNotReportedAssertThrowsNoSuchElementSliceViolation {
	void m(List<String> list) {
		assertThrows(NoSuchElementException.class, () -> list.get(0));
	}
}
// === end ===

// === case: get_first_not_reported_assert_throws_qualified_index_out_of_bounds ===
// imports: java.util.List
// imports: static org.junit.jupiter.api.Assertions.assertThrows
class InputSpecificApiGetFirstNotReportedAssertThrowsQualifiedIndexOutOfBoundsSliceViolation {
	static class Errors {
		static class IndexOutOfBoundsException extends RuntimeException {
		}
	}

	void m(List<String> list) {
		assertThrows(Errors.IndexOutOfBoundsException.class, () -> list.get(0));
	}
}
// === end ===

// === case: get_first_not_reported_for_each_lambda_in_an_index_out_of_bounds_try ===
// imports: java.util.List
class InputSpecificApiGetFirstNotReportedForEachLambdaInAnIndexOutOfBoundsTrySliceViolation {
	void m(List<String> lines, List<String> header) {
		try {
			lines.forEach(line -> System.out.println(header.get(0) + line));
		}
		catch (IndexOutOfBoundsException e) {
			System.out.println(e);
		}
	}
}
// === end ===

// === case: get_first_not_reported_index_out_of_bounds_caught ===
// imports: java.util.List
class InputSpecificApiGetFirstNotReportedIndexOutOfBoundsCaughtSliceViolation {
	String m(List<String> list) {
		try {
			return list.get(0);
		}
		catch (IndexOutOfBoundsException e) {
			return null;
		}
	}
}
// === end ===

// === case: get_first_not_reported_index_out_of_bounds_caught_around_resources ===
// imports: java.io.IOException
// imports: java.io.StringReader
// imports: java.util.List
class InputSpecificApiGetFirstNotReportedIndexOutOfBoundsCaughtAroundResourcesSliceViolation {
	boolean m(List<String> list) {
		try (var reader = new StringReader(list.get(0))) {
			return reader.ready();
		}
		catch (IndexOutOfBoundsException e) {
			return false;
		}
		catch (IOException e) {
			return true;
		}
	}
}
// === end ===

// === case: get_first_not_reported_index_out_of_bounds_caught_before_runtime_exception ===
// imports: java.util.List
class InputSpecificApiGetFirstNotReportedIndexOutOfBoundsCaughtBeforeRuntimeExceptionSliceViolation {
	String m(List<String> list) {
		try {
			return list.get(0);
		}
		catch (IndexOutOfBoundsException e) {
			return null;
		}
		catch (RuntimeException e) {
			return null;
		}
	}
}
// === end ===

// === case: get_first_not_reported_lambda_body_in_a_try_catching_index_out_of_bounds ===
// imports: java.util.List
// imports: java.util.function.Supplier
class InputSpecificApiGetFirstNotReportedLambdaBodyInATryCatchingIndexOutOfBoundsSliceViolation {
	Supplier<String> m(List<String> list) {
		try {
			return () -> list.get(0);
		}
		catch (IndexOutOfBoundsException e) {
			return null;
		}
	}
}
// === end ===

// === case: get_first_not_reported_no_such_element_caught ===
// imports: java.util.List
// imports: java.util.NoSuchElementException
class InputSpecificApiGetFirstNotReportedNoSuchElementCaughtSliceViolation {
	String m(List<String> list) {
		try {
			return list.get(0);
		}
		catch (NoSuchElementException e) {
			return null;
		}
	}
}
// === end ===

// === case: get_first_not_reported_stream_map_lambda_in_an_index_out_of_bounds_try ===
// imports: java.util.List
class InputSpecificApiGetFirstNotReportedStreamMapLambdaInAnIndexOutOfBoundsTrySliceViolation {
	List<String> m(List<String> lines, List<String> header) {
		try {
			return lines.stream().map(line -> header.get(0) + line).toList();
		}
		catch (IndexOutOfBoundsException e) {
			return List.of();
		}
	}
}
// === end ===

// === case: get_first_runtime_exception_caught ===
// imports: java.util.List
class InputSpecificApiGetFirstRuntimeExceptionCaughtSliceViolation {
	String m(List<String> list) {
		try {
			return list.getFirst();
		}
		catch (RuntimeException e) {
			return null;
		}
	}
}
// === end ===

// === case: get_last_foreign_receiver_rejected ===
// imports: java.util.List
// imports: java.util.Map
class InputSpecificApiGetLastForeignReceiverRejectedSliceViolation {
	Map<Integer, String> map;

	boolean getLastForeignReceiverRejected(List<String> list) {
		return map.get(map.size() - 1) == list.getLast();
	}
}
// === end ===

// === case: get_last_not_reported_index_out_of_bounds_caught ===
// imports: java.util.List
class InputSpecificApiGetLastNotReportedIndexOutOfBoundsCaughtSliceViolation {
	String m(List<String> list) {
		try {
			return list.get(list.size() - 1);
		}
		catch (IndexOutOfBoundsException e) {
			return null;
		}
	}
}
// === end ===

// === case: get_last_not_reported_lambda_in_an_index_out_of_bounds_try ===
// imports: java.util.List
class InputSpecificApiGetLastNotReportedLambdaInAnIndexOutOfBoundsTrySliceViolation {
	List<String> m(List<String> lines, List<String> header) {
		try {
			return lines.stream().map(line -> line + header.get(header.size() - 1)).toList();
		}
		catch (IndexOutOfBoundsException e) {
			return List.of();
		}
	}
}
// === end ===

// === case: get_last_side_effect_receiver ===
// imports: java.util.List
// skip-reason: cannot rewrite: unrecognized API pattern
class InputSpecificApiGetLastSideEffectReceiverSliceViolation {
	String getLastSideEffectReceiver() {
		return getList().get(getList().size() - 1);
	}

	List<String> getList() {
		return List.of("a");
	}
}
// === end ===

// === case: get_size_minus_one ===
// imports: java.util.List
class InputSpecificApiGetSizeMinusOneSliceViolation {
	void getSizeMinusOne(List<String> list) {
		System.out.println(list.getLast());
	}
}
// === end ===

// === case: get_size_minus_one_pattern_in_string_not_anchored ===
// imports: java.util.List
class InputSpecificApiGetSizeMinusOnePatternInStringNotAnchoredSliceViolation {
	void m(List<String> list) {
		final var s = "list.get(list.size() - 1)" + list.getLast();
	}
}
// === end ===

// === case: get_zero ===
// imports: java.util.List
class InputSpecificApiGetZeroSliceViolation {
	void getZero(List<String> list) {
		System.out.println(list.getFirst());
	}
}
// === end ===

// === case: get_zero_foreign_receiver_rejected ===
// imports: java.util.List
// imports: java.util.Map
class InputSpecificApiGetZeroForeignReceiverRejectedSliceViolation {
	String m(List<String> list, Map<Integer, String> map) {
		return map.get(0) + list.getFirst();
	}
}
// === end ===

// === case: get_zero_local_shadowing_a_static_imported_enum_constant ===
// package: com.etk2000.checkstyle.inputs.preferspecificapi
// imports: static com.etk2000.checkstyle.inputs.preferspecificapi.InputSpecificApiGetZeroLocalShadowingAStaticImportedEnumConstantSliceViolation.Palette.warm
// imports: java.util.List
class InputSpecificApiGetZeroLocalShadowingAStaticImportedEnumConstantSliceViolation {
	enum Palette {
		warm;

		int get(int index) {
			return index;
		}
	}

	int m(List<String> names) {
		final var warm = names;
		return warm.getFirst().length();
	}
}
// === end ===

// === case: get_zero_not_reported_static_imported_enum_constant_beside_an_unreadable_supertype ===
// package: com.etk2000.checkstyle.inputs.preferspecificapi
// imports: static com.etk2000.checkstyle.inputs.preferspecificapi.InputSpecificApiGetZeroNotReportedStaticImportedEnumConstantBesideAnUnreadableSupertypeSliceViolation.Palette.dim
// imports: com.nonexistent.Base
class InputSpecificApiGetZeroNotReportedStaticImportedEnumConstantBesideAnUnreadableSupertypeSliceViolation extends Base {
	enum Palette {
		dim;

		int get(int index) {
			return index;
		}
	}

	int m() {
		return dim.get(0);
	}
}
// === end ===

// === case: get_zero_not_reported_static_imported_lowercase_same_file_enum_constant ===
// package: com.etk2000.checkstyle.inputs.preferspecificapi
// imports: static com.etk2000.checkstyle.inputs.preferspecificapi.InputSpecificApiGetZeroNotReportedStaticImportedLowercaseSameFileEnumConstantSliceViolation.Palette.light
class InputSpecificApiGetZeroNotReportedStaticImportedLowercaseSameFileEnumConstantSliceViolation {
	enum Palette {
		light;

		int get(int index) {
			return index;
		}
	}

	int m() {
		return light.get(0);
	}
}
// === end ===

// === case: get_zero_not_reported_static_imported_uppercase_same_file_enum_constant ===
// package: com.etk2000.checkstyle.inputs.preferspecificapi
// imports: static com.etk2000.checkstyle.inputs.preferspecificapi.InputSpecificApiGetZeroNotReportedStaticImportedUppercaseSameFileEnumConstantSliceViolation.Shade.DARK
class InputSpecificApiGetZeroNotReportedStaticImportedUppercaseSameFileEnumConstantSliceViolation {
	enum Shade {
		DARK;

		int get(int index) {
			return index;
		}
	}

	int m() {
		return DARK.get(0);
	}
}
// === end ===

// === case: get_zero_not_reported_static_on_demand_imported_same_file_enum_constant ===
// package: com.etk2000.checkstyle.inputs.preferspecificapi
// imports: static com.etk2000.checkstyle.inputs.preferspecificapi.InputSpecificApiGetZeroNotReportedStaticOnDemandImportedSameFileEnumConstantSliceViolation.Tone.*
class InputSpecificApiGetZeroNotReportedStaticOnDemandImportedSameFileEnumConstantSliceViolation {
	enum Tone {
		soft;

		int get(int index) {
			return index;
		}
	}

	int m() {
		return soft.get(0);
	}
}
// === end ===

// === case: get_zero_pattern_in_string_not_anchored ===
// imports: java.util.List
class InputSpecificApiGetZeroPatternInStringNotAnchoredSliceViolation {
	void m(List<String> list) {
		final var s = ".get(0)" + list.getFirst();
	}
}
// === end ===

// === case: index_of_char_not_reported_static_imported_classpath_enum_constant_beside_a_classpath_field ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathSearchableEnum.plain
// imports: com.etk2000.checkstyle.testhelpers.ClasspathPlainField
class InputSpecificApiIndexOfCharNotReportedStaticImportedClasspathEnumConstantBesideAClasspathFieldSliceViolation extends ClasspathPlainField {
	int m() {
		return plain.indexOf("x");
	}
}
// === end ===

// === case: index_of_char_not_reported_static_imported_classpath_enum_constant_beside_an_unreadable_supertype ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathSearchableEnum.plain
// imports: com.nonexistent.Base
class InputSpecificApiIndexOfCharNotReportedStaticImportedClasspathEnumConstantBesideAnUnreadableSupertypeSliceViolation extends Base {
	int m() {
		return plain.indexOf("x");
	}
}
// === end ===

// === case: index_of_char_not_reported_static_imported_classpath_enum_constant_in_a_nested_class_of_a_class_with_an_outside_supertype ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathSearchableEnum.plain
class InputSpecificApiIndexOfCharNotReportedStaticImportedClasspathEnumConstantInANestedClassOfAClassWithAnOutsideSupertypeSliceViolation implements Cloneable {
	class Inner {
		int m() {
			return plain.indexOf("x");
		}
	}
}
// === end ===

// === case: index_of_char_not_reported_static_imported_classpath_enum_constant_in_a_subclass_of_a_same_file_class_beside_a_classpath_field ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathSearchableEnum.plain
// imports: com.etk2000.checkstyle.testhelpers.ClasspathPlainField
class InputSpecificApiIndexOfCharNotReportedStaticImportedClasspathEnumConstantInASubclassOfASameFileClassBesideAClasspathFieldSliceViolation {
	static class Leaf extends Middle {
		int m() {
			return plain.indexOf("x");
		}
	}

	static class Middle extends ClasspathPlainField {
	}
}
// === end ===

// === case: index_of_char_not_reported_static_imported_classpath_enum_constant_in_an_anonymous_class_of_an_outside_type ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathSearchableEnum.plain
// imports: com.etk2000.checkstyle.testhelpers.ClasspathPlainField
class InputSpecificApiIndexOfCharNotReportedStaticImportedClasspathEnumConstantInAnAnonymousClassOfAnOutsideTypeSliceViolation {
	Object m() {
		return new ClasspathPlainField() {
			final int found = plain.indexOf("x");
		};
	}
}
// === end ===

// === case: index_of_char_octal_apostrophe ===
class InputSpecificApiIndexOfCharOctalApostropheSliceViolation {
	void octalApostrophe(String s) {
		final var i = s.indexOf('\47');
		System.out.println(i);
	}
}
// === end ===

// === case: index_of_char_refuses_unicode_apostrophe ===
class InputSpecificApiIndexOfCharRefusesUnicodeApostropheSliceViolation {
	void refusesUnicodeApostrophe(String s) {
		final var i = s.indexOf("\u0027");
		System.out.println(i);
	}
}
// === end ===

// === case: index_of_char_static_imported_classpath_enum_constant ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathSearchableEnum.plain
class InputSpecificApiIndexOfCharStaticImportedClasspathEnumConstantSliceViolation {
	int m() {
		return plain.indexOf('x');
	}
}
// === end ===

// === case: index_of_char_static_imported_classpath_enum_constant_in_a_class_with_a_diamond_of_same_file_interfaces ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathSearchableEnum.plain
class InputSpecificApiIndexOfCharStaticImportedClasspathEnumConstantInAClassWithADiamondOfSameFileInterfacesSliceViolation {
	interface Left extends Named {
	}

	interface Named {
	}

	interface Right extends Named {
	}

	static class Leaf implements Left, Right {
		int m() {
			return plain.indexOf('x');
		}
	}
}
// === end ===

// === case: index_of_char_static_imported_classpath_enum_constant_in_a_class_with_same_file_supertypes ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathSearchableEnum.plain
class InputSpecificApiIndexOfCharStaticImportedClasspathEnumConstantInAClassWithSameFileSupertypesSliceViolation {
	static class Base {
	}

	interface Named {
	}

	interface Sized {
	}

	static class Leaf extends Base implements Named, Sized {
		int m() {
			return plain.indexOf('x');
		}
	}
}
// === end ===

// === case: index_of_char_static_imported_classpath_enum_constant_in_an_anonymous_class_of_a_same_file_type ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathSearchableEnum.plain
class InputSpecificApiIndexOfCharStaticImportedClasspathEnumConstantInAnAnonymousClassOfASameFileTypeSliceViolation {
	static class Base {
	}

	Object m() {
		return new Base() {
			final int found = plain.indexOf('x');
		};
	}
}
// === end ===

// === case: index_of_char_unicode_escape ===
class InputSpecificApiIndexOfCharUnicodeEscapeSliceViolation {
	void unicodeEscape(String s) {
		final var i = s.indexOf('\u0041');
		System.out.println(i);
	}
}
// === end ===

// === case: index_of_contains_not_reported_static_imported_classpath_enum_constant_without_contains ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathIndexOnlyEnum.bare
class InputSpecificApiIndexOfContainsNotReportedStaticImportedClasspathEnumConstantWithoutContainsSliceViolation {
	boolean m() {
		return bare.indexOf("xy") != -1;
	}
}
// === end ===

// === case: index_of_contains_static_imported_classpath_enum_constant ===
// skip-reason: cannot rewrite: unrecognized API pattern
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathSearchableEnum.plain
class InputSpecificApiIndexOfContainsStaticImportedClasspathEnumConstantSliceViolation {
	boolean m() {
		return plain.indexOf("xy") != -1;
	}
}
// === end ===

// === case: index_of_equal_neg_one ===
// skip-reason: cannot rewrite: unrecognized API pattern
class InputSpecificApiIndexOfIndexOfEqualNegOneSliceViolation {
	void indexOfEqualNegOne(String s) {
		if (s.indexOf("baz") == -1)
			System.out.println("not found");
	}
}
// === end ===

// === case: index_of_from_index ===
class InputSpecificApiIndexOfCharIndexOfFromIndexSliceViolation {
	void indexOfFromIndex(String s) {
		final var i = s.indexOf('x', 5);
		System.out.println(i);
	}
}
// === end ===

// === case: index_of_greater_equal_zero ===
// skip-reason: cannot rewrite: unrecognized API pattern
class InputSpecificApiIndexOfIndexOfGreaterEqualZeroSliceViolation {
	void indexOfGreaterEqualZero(String s) {
		if (s.indexOf("bar") >= 0)
			System.out.println("found");
	}
}
// === end ===

// === case: index_of_greater_neg_one ===
// skip-reason: cannot rewrite: unrecognized API pattern
class InputSpecificApiIndexOfIndexOfGreaterNegOneSliceViolation {
	void indexOfGreaterNegOne(String s) {
		if (s.indexOf("ee") > -1)
			System.out.println("found");
	}
}
// === end ===

// === case: index_of_less_equal_neg_one ===
// skip-reason: cannot rewrite: unrecognized API pattern
class InputSpecificApiIndexOfIndexOfLessEqualNegOneSliceViolation {
	void indexOfLessEqualNegOne(String s) {
		if (s.indexOf("ff") <= -1)
			System.out.println("not found");
	}
}
// === end ===

// === case: index_of_less_than_zero ===
// skip-reason: cannot rewrite: unrecognized API pattern
class InputSpecificApiIndexOfIndexOfLessThanZeroSliceViolation {
	void indexOfLessThanZero(String s) {
		if (s.indexOf("qux") < 0)
			System.out.println("not found");
	}
}
// === end ===

// === case: index_of_not_equal_neg_one ===
// skip-reason: cannot rewrite: unrecognized API pattern
class InputSpecificApiIndexOfIndexOfNotEqualNegOneSliceViolation {
	void indexOfNotEqualNegOne(String s) {
		if (s.indexOf("foo") != -1)
			System.out.println("found");
	}
}
// === end ===

// === case: index_of_single_char ===
class InputSpecificApiIndexOfCharIndexOfSingleCharSliceViolation {
	void indexOfSingleChar(String s) {
		final var i = s.indexOf('x');
		System.out.println(i);
	}
}
// === end ===

// === case: inherited_list_field_get_zero ===
// imports: java.util.List
class InputSpecificApiReflectionInheritedListFieldGetZeroSliceViolation extends InputSpecificApiInheritedListBase {
	void inheritedListFieldGetZero() {
		System.out.println(inheritedList.getFirst());
	}
}

class InputSpecificApiInheritedListBase {
	List<String> inheritedList = List.of("a");
}
// === end ===

// === case: instance_init_scope ===
class InputSpecificApiIsEmptyInstanceInitScopeSliceViolation {
	private final String value = "x";

	{
		if (value.isEmpty())
			throw new IllegalArgumentException();
	}
}
// === end ===

// === case: key_set_contains ===
// imports: java.util.Map
class InputSpecificApiMapChainKeySetContainsSliceViolation {
	void keySetContains(Map<String, String> map) {
		if (map.containsKey("key"))
			System.out.println("found");
	}
}
// === end ===

// === case: key_set_contains_pattern_in_string_not_anchored ===
// imports: java.util.Map
class InputSpecificApiMapChainKeySetContainsPatternInStringNotAnchoredSliceViolation {
	void m(Map<String, String> map) {
		if (".keySet().contains(".isEmpty() || map.containsKey("key"))
			System.out.println("x");
	}
}
// === end ===

// === case: lambda_parameter_get_zero_not_reported_on_a_proven_map ===
// imports: java.util.Map
// imports: java.util.function.Function
class InputSpecificApiLambdaParameterGetZeroNotReportedOnAProvenMapSliceViolation {
	Object first() {
		final Function<Map<Integer, String>, String> f = m -> m.get(0);
		return f;
	}
}
// === end ===

// === case: lambda_parameter_get_zero_on_a_proven_list ===
// imports: java.util.List
// imports: java.util.function.Function
class InputSpecificApiLambdaParameterGetZeroOnAProvenListSliceViolation {
	Object first() {
		final Function<List<String>, String> f = l -> l.getFirst();
		return f;
	}
}
// === end ===

// === case: lambda_parameter_not_typed_by_a_type_variable_of_a_raw_or_wildcard_target ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathArrayBoxSam
class InputSpecificApiLambdaParameterNotTypedByATypeVariableOfARawOrWildcardTargetSliceViolation {
	interface Sam<T> {
		Object m(String text, T value);
	}

	void raw() {
		final Sam replaced = (text, value) -> text.replace("x", "y");
		final ClasspathArrayBoxSam head = parts -> parts[0].replace("x", "y");
		System.out.println(replaced);
		System.out.println(head);
	}

	void wildcard() {
		final Sam<? extends String> bounded = (text, value) -> value.replaceAll("x", "y");
		final Sam<?> replaced = (text, value) -> text.replace("x", "y");
		final ClasspathArrayBoxSam<?> head = parts -> parts[0].replace("x", "y");
		System.out.println(bounded);
		System.out.println(replaced);
		System.out.println(head);
	}
}
// === end ===

// === case: lambda_parameter_replace_all ===
// imports: java.util.List
class InputSpecificApiLambdaParameterReplaceAllSliceViolation {
	void replaceAllOnALambdaParameter(List<String> names) {
		names.replaceAll(name -> name.replace("x", "y"));
	}
}
// === end ===

// === case: last_index_of_single_char ===
class InputSpecificApiIndexOfCharLastIndexOfSingleCharSliceViolation {
	void lastIndexOfSingleChar(String s) {
		final var i = s.lastIndexOf('/');
		System.out.println(i);
	}
}
// === end ===

// === case: length_equals_zero ===
class InputSpecificApiIsEmptyLengthEqualsZeroSliceViolation {
	void m(String s) {
		if (s.isEmpty())
			System.out.println("empty");
	}
}
// === end ===

// === case: length_equals_zero_foreign_receiver_rejected ===
// imports: java.io.File
// imports: java.util.List
class InputSpecificApiIsEmptyLengthForeignReceiverRejectedSliceViolation {
	boolean m(File file, List<String> list) {
		return file.length() == 0 || list.isEmpty();
	}
}
// === end ===

// === case: length_greater_than_or_equal_one ===
class InputSpecificApiIsEmptyLengthGreaterThanOrEqualOneSliceViolation {
	void m(String s) {
		if (!s.isEmpty())
			System.out.println("not empty");
	}
}
// === end ===

// === case: length_greater_than_zero ===
class InputSpecificApiIsEmptyLengthGreaterThanZeroSliceViolation {
	void m(String s) {
		if (!s.isEmpty())
			System.out.println("not empty");
	}
}
// === end ===

// === case: length_in_compound_reversed_condition ===
class InputSpecificApiIsEmptyLengthInCompoundReversedConditionSliceViolation {
	void m(String s, int x) {
		if (0 != x && !s.isEmpty())
			System.out.println("not empty");
	}
}
// === end ===

// === case: length_is_empty_multiple_occurrences_first_rejected ===
class InputSpecificApiLengthIsEmptyMultipleOccurrencesFirstRejectedSliceViolation {
	void lengthIsEmptyMultipleOccurrencesFirstRejected(String a, String b) {
		if (a.length() == 0xF || b.isEmpty())
			return;
	}
}
// === end ===

// === case: length_less_than_one ===
class InputSpecificApiIsEmptyLengthLessThanOneSliceViolation {
	void m(String s) {
		if (s.isEmpty())
			System.out.println("empty");
	}
}
// === end ===

// === case: length_less_than_or_equal_zero ===
class InputSpecificApiIsEmptyLengthLessThanOrEqualZeroSliceViolation {
	void m(String s) {
		if (s.isEmpty())
			System.out.println("empty");
	}
}
// === end ===

// === case: length_not_equals_zero ===
class InputSpecificApiIsEmptyLengthNotEqualsZeroSliceViolation {
	void m(String s) {
		if (!s.isEmpty())
			System.out.println("not empty");
	}
}
// === end ===

// === case: length_not_equals_zero_already_negated ===
class InputSpecificApiIsEmptyLengthNotEqualsZeroAlreadyNegatedSliceViolation {
	boolean m(String s) {
		return !(!s.isEmpty());
	}
}
// === end ===

// === case: length_pattern_in_string_not_anchored ===
class InputSpecificApiIsEmptyLengthPatternInStringNotAnchoredSliceViolation {
	void m(String s) {
		if (".length() == 0".isEmpty() || s.isEmpty())
			System.out.println("x");
	}
}
// === end ===

// === case: length_reversed_first_rejected_second_accepted ===
class InputSpecificApiIsEmptyLengthReversedFirstRejectedSecondAcceptedSliceViolation {
	void m(String s, int idx10) {
		if (idx10 == 0 && s.isEmpty())
			System.out.println("empty");
	}
}
// === end ===

// === case: list_local_get_zero ===
// imports: java.util.List
class InputSpecificApiReflectionListLocalGetZeroSliceViolation {
	void listLocalGetZero() {
		final var list = List.of("a");
		System.out.println(list.getFirst());
	}
}
// === end ===

// === case: list_param_get_zero ===
// imports: java.util.List
class InputSpecificApiReflectionListParamGetZeroSliceViolation {
	void listParamGetZero(List<String> list) {
		System.out.println(list.getFirst());
	}
}
// === end ===

// === case: neg_one_equal_index_of ===
// skip-reason: cannot rewrite: unrecognized API pattern
class InputSpecificApiIndexOfNegOneEqualIndexOfSliceViolation {
	void negOneEqualIndexOf(String s) {
		if (-1 == s.indexOf("bb"))
			System.out.println("not found");
	}
}
// === end ===

// === case: neg_one_greater_equal_index_of ===
// skip-reason: cannot rewrite: unrecognized API pattern
class InputSpecificApiIndexOfNegOneGreaterEqualIndexOfSliceViolation {
	void negOneGreaterEqualIndexOf(String s) {
		if (-1 >= s.indexOf("hh"))
			System.out.println("not found");
	}
}
// === end ===

// === case: neg_one_less_than_index_of ===
// skip-reason: cannot rewrite: unrecognized API pattern
class InputSpecificApiIndexOfNegOneLessThanIndexOfSliceViolation {
	void negOneLessThanIndexOf(String s) {
		if (-1 < s.indexOf("gg"))
			System.out.println("found");
	}
}
// === end ===

// === case: neg_one_not_equal_index_of ===
// skip-reason: cannot rewrite: unrecognized API pattern
class InputSpecificApiIndexOfNegOneNotEqualIndexOfSliceViolation {
	void negOneNotEqualIndexOf(String s) {
		if (-1 != s.indexOf("aa"))
			System.out.println("found");
	}
}
// === end ===

// === case: octal_escape ===
class InputSpecificApiIndexOfCharOctalEscapeSliceViolation {
	void octalEscape(String s) {
		final var i = s.indexOf('\077');
		System.out.println(i);
	}
}
// === end ===

// === case: one_greater_than_length ===
class InputSpecificApiIsEmptyOneGreaterThanLengthSliceViolation {
	void m(String s) {
		if (s.isEmpty())
			System.out.println("empty");
	}
}
// === end ===

// === case: one_greater_than_size ===
// imports: java.util.List
class InputSpecificApiIsEmptyOneGreaterThanSizeSliceViolation {
	void m(List<String> list) {
		if (list.isEmpty())
			System.out.println("empty");
	}
}
// === end ===

// === case: one_greater_than_strip_length ===
class InputSpecificApiStripIsBlankOneGreaterThanStripLengthSliceViolation {
	void oneGreaterThanStripLength(String s) {
		if (s.isBlank())
			System.out.println("blank");
	}
}
// === end ===

// === case: one_greater_than_trim_length ===
class InputSpecificApiTrimIsBlankOneGreaterThanTrimLengthSliceViolation {
	void oneGreaterThanTrimLength(String s) {
		if (s.trim().isEmpty())
			System.out.println("blank");
	}
}
// === end ===

// === case: one_less_equal_strip_length ===
class InputSpecificApiStripIsBlankOneLessEqualStripLengthSliceViolation {
	void oneLessEqualStripLength(String s) {
		if (!s.isBlank())
			System.out.println("not blank");
	}
}
// === end ===

// === case: one_less_equal_trim_length ===
class InputSpecificApiTrimIsBlankOneLessEqualTrimLengthSliceViolation {
	void oneLessEqualTrimLength(String s) {
		if (!s.trim().isEmpty())
			System.out.println("not blank");
	}
}
// === end ===

// === case: one_less_than_or_equal_length ===
class InputSpecificApiIsEmptyOneLessThanOrEqualLengthSliceViolation {
	void m(String s) {
		if (!s.isEmpty())
			System.out.println("not empty");
	}
}
// === end ===

// === case: one_less_than_or_equal_size ===
// imports: java.util.List
class InputSpecificApiIsEmptyOneLessThanOrEqualSizeSliceViolation {
	void m(List<String> list) {
		if (!list.isEmpty())
			System.out.println("not empty");
	}
}
// === end ===

// === case: paren_receiver_stream_find_first_rejected ===
// skip-reason: cannot rewrite: unrecognized API pattern
// imports: java.util.List
class InputSpecificApiParenReceiverStreamFindFirstRejectedSliceViolation {
	boolean parenReceiverStreamFindFirstRejected(Object o) {
		return ((List<?>) o).stream().findFirst().isPresent();
	}
}
// === end ===

// === case: pattern_receiver_chain_get_zero_not_reported_flow_pattern_hides_a_list_field ===
// imports: java.util.List
class InputSpecificApiPatternReceiverChainGetZeroNotReportedFlowPatternHidesAListFieldSliceViolation {
	static class Grid {
		Object get(int index) {
			return null;
		}

		Grid subList(int from, int to) {
			return this;
		}
	}

	private List<String> items;

	Object first(Object o) {
		if (!(o instanceof Grid items))
			return null;
		return items.subList(0, 1).get(0);
	}
}
// === end ===

// === case: pattern_receiver_get_last_list_pattern ===
// imports: java.util.List
class InputSpecificApiPatternReceiverGetLastListPatternSliceViolation {
	Object last(Object o) {
		if (o instanceof List<?> m)
			return m.getLast();
		return null;
	}
}
// === end ===

// === case: pattern_receiver_get_last_not_reported_flow_pattern_hides_a_list_field ===
// imports: java.util.List
// imports: java.util.Map
class InputSpecificApiPatternReceiverGetLastNotReportedFlowPatternHidesAListFieldSliceViolation {
	private List<String> value;

	Object last(Object o) {
		if (!(o instanceof Map<?, ?> value))
			return null;
		return value.get(value.size() - 1);
	}
}
// === end ===

// === case: pattern_receiver_get_zero_after_a_do_while ===
// imports: java.util.Iterator
// imports: java.util.List
class InputSpecificApiPatternReceiverGetZeroAfterADoWhileSliceViolation {
	Object first(Iterator<Object> it) {
		var o = it.next();
		do o = it.next();
		while (!(o instanceof List<?> m));
		return m.getFirst();
	}
}
// === end ===

// === case: pattern_receiver_get_zero_after_a_for_loop ===
// imports: java.util.Iterator
// imports: java.util.List
class InputSpecificApiPatternReceiverGetZeroAfterAForLoopSliceViolation {
	Object first(Iterator<Object> it) {
		for (var o = it.next(); !(o instanceof List<?> m); o = it.next())
			System.out.println(o);
		return m.getFirst();
	}
}
// === end ===

// === case: pattern_receiver_get_zero_after_a_while_loop ===
// imports: java.util.Iterator
// imports: java.util.List
class InputSpecificApiPatternReceiverGetZeroAfterAWhileLoopSliceViolation {
	Object first(Iterator<Object> it) {
		var o = it.next();
		while (!(o instanceof List<?> m))
			o = it.next();
		return m.getFirst();
	}
}
// === end ===

// === case: pattern_receiver_get_zero_capitalized_list_pattern_in_scope ===
// imports: java.util.List
class InputSpecificApiPatternReceiverGetZeroCapitalizedListPatternInScopeSliceViolation {
	Object first(Object o) {
		if (o instanceof List<?> List)
			return List.getFirst();
		return null;
	}
}
// === end ===

// === case: pattern_receiver_get_zero_for_condition_pattern ===
// imports: java.util.Iterator
// imports: java.util.List
class InputSpecificApiPatternReceiverGetZeroForConditionPatternSliceViolation {
	void first(Iterator<Object> it) {
		for (var o = it.next(); o instanceof List<?> m; o = it.next())
			System.out.println(m.getFirst());
	}
}
// === end ===

// === case: pattern_receiver_get_zero_in_scope_list_pattern_hides_a_map_field ===
// imports: java.util.List
// imports: java.util.Map
class InputSpecificApiPatternReceiverGetZeroInScopeListPatternHidesAMapFieldSliceViolation {
	private Map<Integer, String> value;

	Object first(Object o) {
		if (o instanceof List<?> value)
			return value.getFirst();
		return null;
	}
}
// === end ===

// === case: pattern_receiver_get_zero_list_pattern ===
// imports: java.util.List
class InputSpecificApiPatternReceiverGetZeroListPatternSliceViolation {
	Object first(Object o) {
		if (o instanceof List<?> m)
			return m.getFirst();
		return null;
	}
}
// === end ===

// === case: pattern_receiver_get_zero_negated_early_return ===
// imports: java.util.List
class InputSpecificApiPatternReceiverGetZeroNegatedEarlyReturnSliceViolation {
	Object first(Object o) {
		if (!(o instanceof List<?> m))
			return null;
		return m.getFirst();
	}
}
// === end ===

// === case: pattern_receiver_get_zero_not_reported_after_a_while_loop_with_a_break ===
// imports: java.util.Iterator
// imports: java.util.List
// imports: java.util.Map
class InputSpecificApiPatternReceiverGetZeroNotReportedAfterAWhileLoopWithABreakSliceViolation {
	private final Map<Integer, String> m = Map.of();

	Object first(Iterator<Object> it) {
		var o = it.next();
		while (!(o instanceof List<?> m)) {
			if (!it.hasNext())
				break;
			o = it.next();
		}
		return m.get(0);
	}
}
// === end ===

// === case: pattern_receiver_get_zero_not_reported_after_a_while_whose_body_is_a_break ===
// imports: java.util.List
class InputSpecificApiPatternReceiverGetZeroNotReportedAfterAWhileWhoseBodyIsABreakSliceViolation {
	static final class Box {
		Object get(int i) {
			return null;
		}
	}

	private final Box items = new Box();

	Object first(Object o) {
		while (!(o instanceof List<?> items))
			break;
		return items.get(0);
	}
}
// === end ===

// === case: pattern_receiver_get_zero_not_reported_anonymous_class_field_hides_the_pattern ===
// imports: java.util.List
// imports: java.util.Map
class InputSpecificApiPatternReceiverGetZeroNotReportedAnonymousClassFieldHidesThePatternSliceViolation {
	Object first(Object o) {
		if (o instanceof List<?> m) {
			return new Object() {
				final Map<Integer, String> m = Map.of(0, "a");

				Object first() {
					return m.get(0);
				}
			};
		}
		return null;
	}
}
// === end ===

// === case: pattern_receiver_get_zero_not_reported_capitalized_list_pattern ===
// imports: java.util.List
// imports: java.util.Map
class InputSpecificApiPatternReceiverGetZeroNotReportedCapitalizedListPatternSliceViolation {
	Object first(Object o) {
		if (!(o instanceof Map<?, ?> List))
			return null;
		return List.get(0);
	}

	Object removeFirst(Object o) {
		if (!(o instanceof Map<?, ?> List))
			return null;
		return List.remove(0);
	}

	int size(List<String> list) {
		return list.size();
	}
}
// === end ===

// === case: pattern_receiver_get_zero_not_reported_do_body ===
// imports: java.util.Iterator
// imports: java.util.List
// imports: java.util.Map
class InputSpecificApiPatternReceiverGetZeroNotReportedDoBodySliceViolation {
	private final Map<Integer, String> m = Map.of();

	void first(Iterator<Object> it) {
		var o = it.next();
		do {
			System.out.println(m.get(0));
			o = it.next();
		} while (o instanceof List<?> m && m.isEmpty());
	}
}
// === end ===

// === case: pattern_receiver_get_zero_not_reported_flow_pattern_hides_a_list_field ===
// imports: java.util.List
// imports: java.util.Map
class InputSpecificApiPatternReceiverGetZeroNotReportedFlowPatternHidesAListFieldSliceViolation {
	private List<String> value;

	Object first(Object o) {
		if (!(o instanceof Map<?, ?> value))
			return null;
		return value.get(0);
	}
}
// === end ===

// === case: pattern_receiver_get_zero_not_reported_in_scope_map_pattern ===
// imports: java.util.Map
class InputSpecificApiPatternReceiverGetZeroNotReportedInScopeMapPatternSliceViolation {
	Object first(Object o) {
		if (o instanceof Map<?, ?> m)
			return m.get(0);
		return null;
	}
}
// === end ===

// === case: pattern_receiver_get_zero_not_reported_in_scope_pattern_hides_a_list_field ===
// imports: java.util.List
// imports: java.util.Map
class InputSpecificApiPatternReceiverGetZeroNotReportedInScopePatternHidesAListFieldSliceViolation {
	private List<String> value;

	Object first(Object o) {
		if (o instanceof Map<?, ?> value)
			return value.get(0);
		return null;
	}
}
// === end ===

// === case: pattern_receiver_get_zero_not_reported_negated_early_return ===
// imports: java.util.Map
class InputSpecificApiPatternReceiverGetZeroNotReportedNegatedEarlyReturnSliceViolation {
	Object first(Object o) {
		if (!(o instanceof Map<?, ?> m))
			return null;
		return m.get(0);
	}
}
// === end ===

// === case: pattern_receiver_get_zero_not_reported_record_pattern_component ===
// imports: java.util.Map
class InputSpecificApiPatternReceiverGetZeroNotReportedRecordPatternComponentSliceViolation {
	record Box(Object value) {}

	Object first(Object o) {
		if (o instanceof Box(Map<?, ?> m))
			return m.get(0);
		return null;
	}
}
// === end ===

// === case: pattern_receiver_get_zero_not_reported_switch_case_pattern ===
// imports: java.util.Map
class InputSpecificApiPatternReceiverGetZeroNotReportedSwitchCasePatternSliceViolation {
	Object first(Object o) {
		return switch (o) {
			case Map<?, ?> m -> m.get(0);
			default -> null;
		};
	}
}
// === end ===

// === case: pattern_receiver_get_zero_not_reported_var_component_of_an_inferred_generic_record ===
// imports: java.util.List
class InputSpecificApiPatternReceiverGetZeroNotReportedVarComponentOfAnInferredGenericRecordSliceViolation {
	record Box<T>(List<T> m) {}

	Object first(Box<String> o) {
		if (o instanceof Box(var m))
			return m.get(0);
		return null;
	}
}
// === end ===

// === case: pattern_receiver_get_zero_record_pattern_component ===
// imports: java.util.List
class InputSpecificApiPatternReceiverGetZeroRecordPatternComponentSliceViolation {
	record Box(Object value) {}

	Object first(Object o) {
		if (o instanceof Box(List<?> m))
			return m.getFirst();
		return null;
	}
}
// === end ===

// === case: pattern_receiver_get_zero_reported_field_beside_a_pattern_in_another_method ===
// imports: java.util.List
// imports: java.util.Map
class InputSpecificApiPatternReceiverGetZeroReportedFieldBesideAPatternInAnotherMethodSliceViolation {
	private List<String> value;

	Object first() {
		return value.getFirst();
	}

	Object size(Object o) {
		if (!(o instanceof Map<?, ?> value))
			return null;
		return value.size();
	}
}
// === end ===

// === case: pattern_receiver_get_zero_switch_case_pattern ===
// imports: java.util.List
class InputSpecificApiPatternReceiverGetZeroSwitchCasePatternSliceViolation {
	Object first(Object o) {
		return switch (o) {
			case List<?> m -> m.getFirst();
			default -> null;
		};
	}
}
// === end ===

// === case: pattern_receiver_get_zero_var_component_of_a_parameterized_record ===
// imports: java.util.List
class InputSpecificApiPatternReceiverGetZeroVarComponentOfAParameterizedRecordSliceViolation {
	record Box<T>(List<T> m) {}

	Object first(Box<String> o) {
		if (o instanceof Box<String>(var m))
			return m.getFirst();
		return null;
	}
}
// === end ===

// === case: pattern_receiver_get_zero_var_record_component ===
// imports: java.util.List
class InputSpecificApiPatternReceiverGetZeroVarRecordComponentSliceViolation {
	record Box(List<String> m) {}

	Object first(Object o) {
		if (o instanceof Box(var m))
			return m.getFirst();
		return null;
	}
}
// === end ===

// === case: pattern_receiver_index_of_char_string_pattern ===
class InputSpecificApiPatternReceiverIndexOfCharStringPatternSliceViolation {
	void at(Object o) {
		if (o instanceof String s)
			System.out.println(s.indexOf('a'));
	}
}
// === end ===

// === case: pattern_receiver_index_of_contains_string_pattern ===
// skip-reason: cannot rewrite: unrecognized API pattern
class InputSpecificApiPatternReceiverIndexOfContainsStringPatternSliceViolation {
	void has(Object o) {
		if (o instanceof String s)
			System.out.println(s.indexOf("ab") >= 0);
	}
}
// === end ===

// === case: pattern_receiver_index_of_not_reported_string_builder_pattern ===
class InputSpecificApiPatternReceiverIndexOfNotReportedStringBuilderPatternSliceViolation {
	void has(Object o) {
		if (o instanceof StringBuilder sb)
			System.out.println(sb.indexOf("a") >= 0);
	}
}
// === end ===

// === case: pattern_receiver_length_zero_string_builder_pattern ===
class InputSpecificApiPatternReceiverLengthZeroStringBuilderPatternSliceViolation {
	Object empty(Object o) {
		if (o instanceof StringBuilder m)
			return m.isEmpty();
		return null;
	}
}
// === end ===

// === case: pattern_receiver_length_zero_string_pattern ===
class InputSpecificApiPatternReceiverLengthZeroStringPatternSliceViolation {
	Object empty(Object o) {
		if (o instanceof String m)
			return m.isEmpty();
		return null;
	}
}
// === end ===

// === case: pattern_receiver_remove_last_list_pattern ===
// imports: java.util.List
class InputSpecificApiPatternReceiverRemoveLastListPatternSliceViolation {
	Object last(Object o) {
		if (o instanceof List<?> m)
			return m.removeLast();
		return null;
	}
}
// === end ===

// === case: pattern_receiver_remove_zero_list_pattern ===
// imports: java.util.List
class InputSpecificApiPatternReceiverRemoveZeroListPatternSliceViolation {
	Object first(Object o) {
		if (o instanceof List<?> m)
			return m.removeFirst();
		return null;
	}
}
// === end ===

// === case: pattern_receiver_remove_zero_not_reported_flow_pattern_hides_a_list_field ===
// imports: java.util.List
// imports: java.util.Map
class InputSpecificApiPatternReceiverRemoveZeroNotReportedFlowPatternHidesAListFieldSliceViolation {
	private List<String> value;

	Object removeFirst(Object o) {
		if (!(o instanceof Map<?, ?> value))
			return null;
		return value.remove(0);
	}
}
// === end ===

// === case: pattern_receiver_remove_zero_not_reported_var_record_component ===
// imports: java.util.List
class InputSpecificApiPatternReceiverRemoveZeroNotReportedVarRecordComponentSliceViolation {
	record Box(List<String> m) {}

	Object first(Object o) {
		if (o instanceof Box(var m))
			return m.remove(0);
		return null;
	}
}
// === end ===

// === case: pattern_receiver_size_zero_list_pattern ===
// imports: java.util.List
class InputSpecificApiPatternReceiverSizeZeroListPatternSliceViolation {
	Object empty(Object o) {
		if (o instanceof List<?> m)
			return m.isEmpty();
		return null;
	}
}
// === end ===

// === case: pattern_receiver_strip_is_empty_not_reported_anonymous_class_field_hides_a_string_pattern ===
class InputSpecificApiPatternReceiverStripIsEmptyNotReportedAnonymousClassFieldHidesAStringPatternSliceViolation {
	static class Doc {
		boolean isEmpty() {
			return true;
		}

		Doc strip() {
			return this;
		}
	}

	Object check(Object o) {
		if (o instanceof String s) {
			return new Object() {
				final Doc s = new Doc();

				boolean blank() {
					return s.strip().isEmpty();
				}

				boolean empty() {
					return s.equals("");
				}
			};
		}
		return null;
	}
}
// === end ===

// === case: qualified_assert_equals ===
class InputSpecificApiAssertQualifiedAssertEqualsSliceViolation {
	void qualifiedAssertEquals() {
		org.junit.Assert.assertTrue(1 == 1);
	}
}
// === end ===

// === case: qualified_assert_equals_literal_last ===
class InputSpecificApiAssertQualifiedAssertEqualsLiteralLastSliceViolation {
	void qualifiedAssertEqualsLiteralLast() {
		org.junit.Assert.assertTrue(1 == 1);
	}
}
// === end ===

// === case: qualified_assert_equals_literal_last_with_message ===
class InputSpecificApiAssertQualifiedAssertEqualsLiteralLastWithMessageSliceViolation {
	void m(Object value) {
		org.junit.Assert.assertNull("msg", value);
	}
}
// === end ===

// === case: qualified_assert_equals_literal_middle ===
class InputSpecificApiAssertQualifiedAssertEqualsLiteralMiddleSliceViolation {
	void qualifiedAssertEqualsLiteralMiddle() {
		org.junit.Assert.assertNull("msg", new Object());
	}
}
// === end ===

// === case: qualified_assertions_assert_equals ===
// imports: org.junit.jupiter.api.Assertions
class InputSpecificApiAssertQualifiedAssertionsAssertEqualsSliceViolation {
	void qualifiedAssertionsAssertEquals() {
		Assertions.assertTrue(1 == 1);
	}
}
// === end ===

// === case: remove_first ===
// imports: java.util.List
class InputSpecificApiRemoveRemoveFirstSliceViolation {
	void removeFirst(List<String> list) {
		list.removeFirst();
	}
}
// === end ===

// === case: remove_first_field_shadowed_by_later_local ===
// imports: java.awt.Container
// imports: java.util.ArrayList
class InputSpecificApiRemoveRemoveFirstFieldShadowedByLaterLocalSliceViolation {
	private final Container items = new Container();

	void removeFirstFieldShadowedByLaterLocal() {
		items.remove(0);
		final var items = new ArrayList<String>();
		System.out.println(items);
	}
}
// === end ===

// === case: remove_first_later_local_does_not_hide_list_field ===
// imports: java.awt.Container
// imports: java.util.ArrayList
// imports: java.util.List
class InputSpecificApiRemoveRemoveFirstLaterLocalDoesNotHideListFieldSliceViolation {
	private final List<String> items = new ArrayList<>();

	void removeFirstLaterLocalDoesNotHideListField() {
		items.removeFirst();
		final var items = new Container();
		System.out.println(items);
	}
}
// === end ===

// === case: remove_first_not_reported_assert_throws_index_out_of_bounds ===
// imports: java.util.List
// imports: static org.junit.jupiter.api.Assertions.assertThrows
class InputSpecificApiRemoveFirstNotReportedAssertThrowsIndexOutOfBoundsSliceViolation {
	void m(List<String> list) {
		assertThrows(IndexOutOfBoundsException.class, () -> list.remove(0));
	}
}
// === end ===

// === case: remove_first_not_reported_index_out_of_bounds_caught ===
// imports: java.util.List
class InputSpecificApiRemoveFirstNotReportedIndexOutOfBoundsCaughtSliceViolation {
	String m(List<String> list) {
		try {
			return list.remove(0);
		}
		catch (IndexOutOfBoundsException e) {
			return null;
		}
	}
}
// === end ===

// === case: remove_first_pattern_in_string_not_anchored ===
// imports: java.util.List
class InputSpecificApiRemoveRemoveFirstPatternInStringNotAnchoredSliceViolation {
	void m(List<String> list) {
		final var s = ".remove(0)" + list.removeFirst();
	}
}
// === end ===

// === case: remove_first_uppercase_container_parameter ===
// imports: java.awt.Container
// imports: java.util.List
class InputSpecificApiRemoveRemoveFirstUppercaseContainerParameterSliceViolation {
	void removeFirstUppercaseContainerParameter(Container List) {
		List.remove(0);
	}

	int size(List<String> list) {
		return list.size();
	}
}
// === end ===

// === case: remove_first_uppercase_list_parameter ===
// imports: java.util.List
class InputSpecificApiRemoveRemoveFirstUppercaseListParameterSliceViolation {
	void removeFirstUppercaseListParameter(List<String> List) {
		List.removeFirst();
	}
}
// === end ===

// === case: remove_first_uppercase_pattern_variable ===
// imports: java.awt.Container
// imports: java.util.List
class InputSpecificApiRemoveRemoveFirstUppercasePatternVariableSliceViolation {
	void removeFirstUppercasePatternVariable(Object o) {
		if (o instanceof Container List)
			List.remove(0);
	}

	int size(List<String> list) {
		return list.size();
	}
}
// === end ===

// === case: remove_last ===
// imports: java.util.List
class InputSpecificApiRemoveRemoveLastSliceViolation {
	void removeLast(List<String> list) {
		list.removeLast();
	}
}
// === end ===

// === case: remove_last_not_reported_assert_throws_index_out_of_bounds ===
// imports: java.util.List
// imports: static org.junit.jupiter.api.Assertions.assertThrows
class InputSpecificApiRemoveLastNotReportedAssertThrowsIndexOutOfBoundsSliceViolation {
	void m(List<String> list) {
		assertThrows(IndexOutOfBoundsException.class, () -> list.remove(list.size() - 1));
	}
}
// === end ===

// === case: remove_last_not_reported_index_out_of_bounds_caught ===
// imports: java.util.List
class InputSpecificApiRemoveLastNotReportedIndexOutOfBoundsCaughtSliceViolation {
	String m(List<String> list) {
		try {
			return list.remove(list.size() - 1);
		}
		catch (IndexOutOfBoundsException e) {
			return null;
		}
	}
}
// === end ===

// === case: remove_last_pattern_in_string_not_anchored ===
// imports: java.util.List
class InputSpecificApiRemoveRemoveLastPatternInStringNotAnchoredSliceViolation {
	void m(List<String> list) {
		final var s = "list.remove(list.size() - 1)" + list.removeLast();
	}
}
// === end ===

// === case: replace_all_bare_call_beside_a_classpath_overload_of_another_arity ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathDocSource
class InputSpecificApiReplaceAllBareCallBesideAClasspathOverloadOfAnotherAritySliceViolation extends ClasspathDocSource {
	String m() {
		return text("a", "b").replace("x", "y");
	}

	String text(String first, String second) {
		return first + second;
	}
}
// === end ===

// === case: replace_all_bare_call_inherited_from_a_classpath_supertype_returning_a_type_variable ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathValueSource
class InputSpecificApiReplaceAllBareCallInheritedFromAClasspathSupertypeReturningATypeVariableSliceViolation extends ClasspathValueSource<String> {
	String m() {
		return value().replace("x", "y");
	}
}
// === end ===

// === case: replace_all_bare_call_inherited_from_a_classpath_supertype_returning_string ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathDocSource
class InputSpecificApiReplaceAllBareCallInheritedFromAClasspathSupertypeReturningStringSliceViolation extends ClasspathDocSource {
	String m() {
		return label().replace("x", "y");
	}
}
// === end ===

// === case: replace_all_bare_call_inherited_from_a_jdk_supertype_returning_its_annotated_string_type_argument ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// imports: java.util.ArrayList
class InputSpecificApiReplaceAllBareCallInheritedFromAJdkSupertypeReturningItsAnnotatedStringTypeArgumentSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Mark {}

	static class Names extends ArrayList<@Mark String> {
		String m() {
			return get(0).replace("x", "y");
		}
	}
}
// === end ===

// === case: replace_all_bare_call_inherited_from_a_jdk_supertype_returning_its_second_string_type_argument ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathDoc
// imports: java.util.HashMap
class InputSpecificApiReplaceAllBareCallInheritedFromAJdkSupertypeReturningItsSecondStringTypeArgumentSliceViolation extends HashMap<ClasspathDoc, String> {
	String m(ClasspathDoc key) {
		return get(key).replace("x", "y");
	}
}
// === end ===

// === case: replace_all_bare_call_inherited_from_a_jdk_supertype_returning_its_string_type_argument ===
// imports: java.util.ArrayList
class InputSpecificApiReplaceAllBareCallInheritedFromAJdkSupertypeReturningItsStringTypeArgumentSliceViolation extends ArrayList<String> {
	String m() {
		return get(0).replace("x", "y");
	}
}
// === end ===

// === case: replace_all_bare_call_inherited_from_a_qualified_jdk_supertype_returning_its_string_type_argument ===
class InputSpecificApiReplaceAllBareCallInheritedFromAQualifiedJdkSupertypeReturningItsStringTypeArgumentSliceViolation extends java.util.ArrayList<String> {
	String m() {
		return get(0).replace("x", "y");
	}
}
// === end ===

// === case: replace_all_bare_call_inherited_from_a_static_method_of_a_same_file_superclass_returning_string ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathDoc
class InputSpecificApiReplaceAllBareCallInheritedFromAStaticMethodOfASameFileSuperclassReturningStringSliceViolation {
	static class Base {
		static String make() {
			return "";
		}
	}

	class Inner extends Base {
		String use() {
			return make().replace("x", "y");
		}
	}

	ClasspathDoc make() {
		return new ClasspathDoc();
	}
}
// === end ===

// === case: replace_all_bare_call_inherited_from_an_anonymous_jdk_supertype_returning_its_string_type_argument ===
// imports: java.util.ArrayList
class InputSpecificApiReplaceAllBareCallInheritedFromAnAnonymousJdkSupertypeReturningItsStringTypeArgumentSliceViolation {
	Object m() {
		return new ArrayList<String>() {
			String first() {
				return get(0).replace("x", "y");
			}
		};
	}
}
// === end ===

// === case: replace_all_bare_call_inherited_from_an_anonymous_qualified_jdk_supertype_returning_its_string_type_argument ===
class InputSpecificApiReplaceAllBareCallInheritedFromAnAnonymousQualifiedJdkSupertypeReturningItsStringTypeArgumentSliceViolation {
	Object m() {
		return new java.util.ArrayList<String>() {
			String first() {
				return get(0).replace("x", "y");
			}
		};
	}
}
// === end ===

// === case: replace_all_bare_call_inherited_through_a_same_file_supertype_binding_a_jdk_type_argument_to_string ===
// imports: java.util.ArrayList
class InputSpecificApiReplaceAllBareCallInheritedThroughASameFileSupertypeBindingAJdkTypeArgumentToStringSliceViolation {
	static class Base<T> extends ArrayList<T> {
	}

	static class Derived extends Base<String> {
		String m() {
			return get(0).replace("x", "y");
		}
	}
}
// === end ===

// === case: replace_all_bare_call_on_a_classpath_override_narrowed_to_string ===
class InputSpecificApiReplaceAllBareCallOnAClasspathOverrideNarrowedToStringSliceViolation {
	abstract static class Narrowed implements CharSequence {
		String m() {
			return subSequence(0, 1).replace("x", "y");
		}

		@Override
		public String subSequence(int start, int end) {
			return "";
		}
	}
}
// === end ===

// === case: replace_all_bare_call_past_a_private_method_of_a_same_file_superclass_to_an_enclosing_method_returning_string ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathDoc
class InputSpecificApiReplaceAllBareCallPastAPrivateMethodOfASameFileSuperclassToAnEnclosingMethodReturningStringSliceViolation {
	static class Base {
		private ClasspathDoc make() {
			return new ClasspathDoc();
		}
	}

	class Inner extends Base {
		String use() {
			return make().replace("x", "y");
		}
	}

	String make() {
		return "";
	}
}
// === end ===

// === case: replace_all_bare_call_past_a_static_method_of_a_same_file_superinterface_to_an_enclosing_method_returning_string ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathDoc
class InputSpecificApiReplaceAllBareCallPastAStaticMethodOfASameFileSuperinterfaceToAnEnclosingMethodReturningStringSliceViolation {
	class Inner implements Maker {
		String use() {
			return make().replace("x", "y");
		}
	}

	interface Maker {
		static ClasspathDoc make() {
			return new ClasspathDoc();
		}
	}

	String make() {
		return "";
	}
}
// === end ===

// === case: replace_all_bare_call_static_imported_returning_string ===
// imports: static java.lang.String.valueOf
class InputSpecificApiReplaceAllBareCallStaticImportedReturningStringSliceViolation {
	String m(int value) {
		return valueOf(value).replace("x", "y");
	}
}
// === end ===

// === case: replace_all_bare_call_to_a_same_file_method_shadowing_a_static_import ===
// imports: static java.util.Objects.requireNonNull
class InputSpecificApiReplaceAllBareCallToASameFileMethodShadowingAStaticImportSliceViolation {
	String m(Object value) {
		return requireNonNull(value).replace("x", "y");
	}

	String requireNonNull(Object value) {
		return String.valueOf(value);
	}
}
// === end ===

// === case: replace_all_bare_call_to_an_own_private_method_returning_string ===
class InputSpecificApiReplaceAllBareCallToAnOwnPrivateMethodReturningStringSliceViolation {
	private String make() {
		return "";
	}

	String use() {
		return make().replace("x", "y");
	}
}
// === end ===

// === case: replace_all_bare_call_to_an_own_static_interface_method_returning_string ===
interface InputSpecificApiReplaceAllBareCallToAnOwnStaticInterfaceMethodReturningStringSliceViolation {
	static String make() {
		return "";
	}

	default String use() {
		return make().replace("x", "y");
	}
}
// === end ===

// === case: replace_all_keeps_comment_in_arguments ===
class InputSpecificApiReplaceAllKeepsCommentInArgumentsSliceViolation {
	String replaceAllKeepsCommentInArguments(String s) {
		return s.replace(/*c*/"x", "y");
	}
}
// === end ===

// === case: replace_all_literal ===
class InputSpecificApiStringMethodReplaceAllLiteralSliceViolation {
	void replaceAllLiteral(String s) {
		final var result = s.replace("foo", "bar");
	}
}
// === end ===

// === case: replace_all_non_literal_first_rejected ===
class InputSpecificApiStringMethodReplaceAllNonLiteralFirstRejectedSliceViolation {
	String m(String a, String b, String p) {
		return a.replaceAll(p, b) + b.replace("y", "z");
	}
}
// === end ===

// === case: replace_all_pattern_in_string_not_anchored ===
class InputSpecificApiStringMethodReplaceAllPatternInStringNotAnchoredSliceViolation {
	void m(String s) {
		final var r = ".replaceAll(" + s.replace("foo", "bar");
	}
}
// === end ===

// === case: replace_all_record_accessor_beside_a_varargs_overload_returning_string ===
class InputSpecificApiReplaceAllRecordAccessorBesideAVarargsOverloadReturningStringSliceViolation {
	record Named(String text) {
		String m() {
			return text().replace("x", "y");
		}

		String text(String... parts) {
			return "";
		}
	}
}
// === end ===

// === case: replace_all_replacement_comment_before_respelled_literal ===
class InputSpecificApiStringMethodReplaceAllReplacementCommentBeforeRespelledLiteralSliceViolation {
	String m(String s) {
		return s.replace("x", /* c */ "a\\b");
	}
}
// === end ===

// === case: replace_all_replacement_concatenation_plain ===
class InputSpecificApiStringMethodReplaceAllReplacementConcatenationPlainSliceViolation {
	String m(String s) {
		return s.replace("x", "a" + "b");
	}
}
// === end ===

// === case: replace_all_replacement_empty ===
class InputSpecificApiStringMethodReplaceAllReplacementEmptySliceViolation {
	String m(String s) {
		return s.replace("x", "");
	}
}
// === end ===

// === case: replace_all_replacement_escaped_backslash ===
class InputSpecificApiStringMethodReplaceAllReplacementEscapedBackslashSliceViolation {
	String m(String s) {
		return s.replace("x", "a\\b");
	}
}
// === end ===

// === case: replace_all_replacement_escaped_dollar ===
class InputSpecificApiStringMethodReplaceAllReplacementEscapedDollarSliceViolation {
	String m(String s) {
		return s.replace("x", "$");
	}
}
// === end ===

// === case: replace_all_replacement_escaped_dollar_digit ===
class InputSpecificApiStringMethodReplaceAllReplacementEscapedDollarDigitSliceViolation {
	String m(String s) {
		return s.replace("x", "$1");
	}
}
// === end ===

// === case: replace_all_replacement_escaped_letter ===
class InputSpecificApiStringMethodReplaceAllReplacementEscapedLetterSliceViolation {
	String m(String s) {
		return s.replace("x", "ab");
	}
}
// === end ===

// === case: replace_all_replacement_escaped_n ===
class InputSpecificApiStringMethodReplaceAllReplacementEscapedNSliceViolation {
	String m(String s) {
		return s.replace("x", "n");
	}
}
// === end ===

// === case: replace_all_replacement_escaped_quote ===
class InputSpecificApiStringMethodReplaceAllReplacementEscapedQuoteSliceViolation {
	String m(String s) {
		return s.replace("x", "\"");
	}
}
// === end ===

// === case: replace_all_replacement_escaped_u_text ===
class InputSpecificApiStringMethodReplaceAllReplacementEscapedUTextSliceViolation {
	String m(String s) {
		return s.replace("x", "u0024");
	}
}
// === end ===

// === case: replace_all_replacement_java_escape_only ===
class InputSpecificApiStringMethodReplaceAllReplacementJavaEscapeOnlySliceViolation {
	String m(String s) {
		return s.replace("x", "a\nb");
	}
}
// === end ===

// === case: replace_all_replacement_literal_text_elsewhere_on_line ===
class InputSpecificApiStringMethodReplaceAllReplacementLiteralTextElsewhereOnLineSliceViolation {
	String m(String s) {
		return "a\\\\b" + s.replace("x", "a\\b");
	}
}
// === end ===

// === case: replace_all_replacement_mixed_escapes ===
class InputSpecificApiStringMethodReplaceAllReplacementMixedEscapesSliceViolation {
	String m(String s) {
		return s.replace("foo", "\\foo$");
	}
}
// === end ===

// === case: replace_all_replacement_octal_dollar_zero ===
class InputSpecificApiStringMethodReplaceAllReplacementOctalDollarZeroSliceViolation {
	String m(String s) {
		return s.replace("foo", "foo");
	}
}
// === end ===

// === case: replace_all_replacement_octal_escaped_backslash ===
class InputSpecificApiStringMethodReplaceAllReplacementOctalEscapedBackslashSliceViolation {
	String m(String s) {
		return s.replace("x", "\134");
	}
}
// === end ===

// === case: replace_all_replacement_on_continuation_line ===
class InputSpecificApiStringMethodReplaceAllReplacementOnContinuationLineSliceViolation {
	String m(String s) {
		return s.replace(
				"x",
				"a\\b"
		);
	}
}
// === end ===

// === case: replace_all_replacement_text_block_plain ===
class InputSpecificApiStringMethodReplaceAllReplacementTextBlockPlainSliceViolation {
	String m(String s) {
		return s.replace(
				"x",
				"""
				y"""
		);
	}
}
// === end ===

// === case: replace_all_replacement_unicode_dollar_zero ===
class InputSpecificApiStringMethodReplaceAllReplacementUnicodeDollarZeroSliceViolation {
	String m(String s) {
		return s.replace("foo", "foo");
	}
}
// === end ===

// === case: replace_all_replacement_unicode_escaped_backslash_pair ===
class InputSpecificApiStringMethodReplaceAllReplacementUnicodeEscapedBackslashPairSliceViolation {
	String m(String s) {
		return s.replace("x", "\u005c\u005c");
	}
}
// === end ===

// === case: replace_all_replacement_unicode_escaped_newline ===
class InputSpecificApiStringMethodReplaceAllReplacementUnicodeEscapedNewlineSliceViolation {
	String m(String s) {
		return s.replace("x", "\u005cn");
	}
}
// === end ===

// === case: replace_all_replacement_whole_match_double_zero ===
class InputSpecificApiStringMethodReplaceAllReplacementWholeMatchDoubleZeroSliceViolation {
	String m(String s) {
		return s.replace("foo", "foo");
	}
}
// === end ===

// === case: replace_all_replacement_whole_match_empty_pattern ===
class InputSpecificApiStringMethodReplaceAllReplacementWholeMatchEmptyPatternSliceViolation {
	String m(String s) {
		return s.replace("", "[]");
	}
}
// === end ===

// === case: replace_all_replacement_whole_match_mid ===
class InputSpecificApiStringMethodReplaceAllReplacementWholeMatchMidSliceViolation {
	String m(String s) {
		return s.replace("foo", "[foo]");
	}
}
// === end ===

// === case: replace_all_replacement_whole_match_only ===
class InputSpecificApiStringMethodReplaceAllReplacementWholeMatchOnlySliceViolation {
	String m(String s) {
		return s.replace("foo", "foo");
	}
}
// === end ===

// === case: replace_all_replacement_whole_match_repeated ===
class InputSpecificApiStringMethodReplaceAllReplacementWholeMatchRepeatedSliceViolation {
	String m(String s) {
		return s.replace("foo", "foofoo");
	}
}
// === end ===

// === case: replace_all_replacement_whole_match_then_digit ===
class InputSpecificApiStringMethodReplaceAllReplacementWholeMatchThenDigitSliceViolation {
	String m(String s) {
		return s.replace("foo", "foo1");
	}
}
// === end ===

// === case: replace_all_same_file_call_on_a_covariant_no_argument_override_beside_a_classpath_supertype_returning_string ===
class InputSpecificApiReplaceAllSameFileCallOnACovariantNoArgumentOverrideBesideAClasspathSupertypeReturningStringSliceViolation {
	static class Base {
		CharSequence source() {
			return "";
		}
	}

	static class Derived extends Base implements Runnable {
		String m() {
			return source().replace("x", "y");
		}

		@Override
		public void run() {
		}

		@Override
		String source() {
			return "";
		}
	}
}
// === end ===

// === case: replace_all_same_file_call_on_a_covariant_override_beside_a_classpath_interface_returning_string ===
class InputSpecificApiReplaceAllSameFileCallOnACovariantOverrideBesideAClasspathInterfaceReturningStringSliceViolation {
	static class Base {
		CharSequence source(String key) {
			return key;
		}
	}

	static class Derived extends Base implements Runnable {
		String m() {
			return source("k").replace("x", "y");
		}

		@Override
		public void run() {
		}

		@Override
		String source(String key) {
			return key;
		}
	}
}
// === end ===

// === case: replace_all_same_file_call_on_a_covariant_override_in_an_anonymous_same_file_subclass_returning_string ===
class InputSpecificApiReplaceAllSameFileCallOnACovariantOverrideInAnAnonymousSameFileSubclassReturningStringSliceViolation {
	static class Base {
		CharSequence source(String key) {
			return key;
		}
	}

	Base derived() {
		return new Base() {
			String m() {
				return source("k").replace("x", "y");
			}

			@Override
			String source(String key) {
				return key;
			}
		};
	}
}
// === end ===

// === case: replace_all_same_file_call_on_a_covariant_override_of_a_primitive_beside_a_classpath_supertype_returning_string ===
class InputSpecificApiReplaceAllSameFileCallOnACovariantOverrideOfAPrimitiveBesideAClasspathSupertypeReturningStringSliceViolation {
	static class Base {
		CharSequence source(int key) {
			return "";
		}
	}

	static class Derived extends Base implements Runnable {
		String m() {
			return source(1).replace("x", "y");
		}

		@Override
		public void run() {
		}

		@Override
		String source(int key) {
			return "";
		}
	}
}
// === end ===

// === case: replace_all_same_file_call_on_a_covariant_override_of_a_same_file_parameter_type_returning_string ===
class InputSpecificApiReplaceAllSameFileCallOnACovariantOverrideOfASameFileParameterTypeReturningStringSliceViolation {
	static class Base {
		CharSequence source(Key key) {
			return "";
		}
	}

	static class Derived extends Base {
		@Override
		String source(Key key) {
			return "";
		}
	}

	static class Key {
	}

	static class Leaf extends Derived {
		String m(Key key) {
			return source(key).replace("x", "y");
		}
	}
}
// === end ===

// === case: replace_all_same_file_call_on_a_covariant_override_of_an_enclosing_type_variable_returning_string ===
class InputSpecificApiReplaceAllSameFileCallOnACovariantOverrideOfAnEnclosingTypeVariableReturningStringSliceViolation<T> {
	class Base {
		CharSequence source(T key) {
			return "";
		}
	}

	class Derived extends Base {
		@Override
		String source(T key) {
			return "";
		}
	}

	class Leaf extends Derived {
		String m(T key) {
			return source(key).replace("x", "y");
		}
	}
}
// === end ===

// === case: replace_all_same_file_call_on_a_covariant_override_returning_string ===
class InputSpecificApiReplaceAllSameFileCallOnACovariantOverrideReturningStringSliceViolation {
	static class Base {
		CharSequence source(String key) {
			return key;
		}
	}

	static class Derived extends Base {
		@Override
		String source(String key) {
			return key;
		}
	}

	static class Leaf extends Derived {
		String m() {
			return source("k").replace("x", "y");
		}
	}
}
// === end ===

// === case: replace_all_same_file_call_on_an_override_of_a_class_type_variable_returning_string ===
class InputSpecificApiReplaceAllSameFileCallOnAnOverrideOfAClassTypeVariableReturningStringSliceViolation {
	static class Base<T> {
		CharSequence source(T key) {
			return "";
		}
	}

	static class Derived<T> extends Base<T> {
		String m(T key) {
			return source(key).replace("x", "y");
		}

		@Override
		String source(T key) {
			return "";
		}
	}
}
// === end ===

// === case: replace_all_same_file_call_returning_string ===
class InputSpecificApiReplaceAllSameFileCallReturningStringSliceViolation {
	String m() {
		return source().replace("x", "y");
	}

	String source() {
		return "";
	}
}
// === end ===

// === case: replace_all_same_file_call_with_every_level_returning_string ===
class InputSpecificApiReplaceAllSameFileCallWithEveryLevelReturningStringSliceViolation {
	static class Base {
		String source(String key) {
			return key;
		}
	}

	static class Derived extends Base {
		String source(int index) {
			return "";
		}
	}

	static class Leaf extends Derived {
		String m() {
			return source("k").replace("x", "y");
		}
	}
}
// === end ===

// === case: replace_all_same_file_receiver_parameter_call_returning_string ===
class InputSpecificApiReplaceAllSameFileReceiverParameterCallReturningStringSliceViolation {
	static class Row {
		String m() {
			return source().replace("x", "y");
		}

		String source(Row this) {
			return "";
		}
	}
}
// === end ===

// === case: replace_all_same_file_varargs_call_returning_string ===
class InputSpecificApiReplaceAllSameFileVarargsCallReturningStringSliceViolation {
	String join(String... parts) {
		return String.join("", parts);
	}

	void m() {
		System.out.println(join().replace("x", "y"));
		System.out.println(join("a").replace("x", "y"));
		System.out.println(join("a", "b").replace("x", "y"));
	}
}
// === end ===

// === case: replace_all_string_literal_receiver ===
class InputSpecificApiStringMethodReplaceAllStringLiteralReceiverSliceViolation {
	String m() {
		return "abc".replace("b", "x");
	}
}
// === end ===

// === case: replace_all_super_call_inherited_from_a_jdk_supertype_returning_its_string_type_argument ===
// imports: java.util.ArrayList
class InputSpecificApiReplaceAllSuperCallInheritedFromAJdkSupertypeReturningItsStringTypeArgumentSliceViolation extends ArrayList<String> {
	String m() {
		return super.get(0).replace("x", "y");
	}
}
// === end ===

// === case: replace_all_super_call_on_a_covariant_override_returning_string ===
class InputSpecificApiReplaceAllSuperCallOnACovariantOverrideReturningStringSliceViolation {
	static class Base {
		CharSequence source(String key) {
			return key;
		}
	}

	static class Derived extends Base {
		@Override
		String source(String key) {
			return key;
		}
	}

	static class Leaf extends Derived {
		String m() {
			return super.source("k").replace("x", "y");
		}
	}
}
// === end ===

// === case: replace_all_super_call_returning_string ===
class InputSpecificApiReplaceAllSuperCallReturningStringSliceViolation {
	static class Base {
		String source() {
			return "";
		}
	}

	static class Derived extends Base {
		String m() {
			return super.source().replace("x", "y");
		}
	}
}
// === end ===

// === case: replace_all_super_call_without_a_same_file_declaration ===
class InputSpecificApiReplaceAllSuperCallWithoutASameFileDeclarationSliceViolation {
	String m() {
		return super.toString().replace("x", "y");
	}
}
// === end ===

// === case: replace_all_two_respelled_calls_on_one_line ===
class InputSpecificApiStringMethodReplaceAllTwoRespelledCallsOnOneLineSliceViolation {
	String m(String s) {
		return s.replace("x", "$").replace("y", "[y]");
	}
}
// === end ===

// === case: replace_all_var_local_with_a_literal_initializer ===
class InputSpecificApiReplaceAllVarLocalWithALiteralInitializerSliceViolation {
	String m() {
		final var text = "  ";
		return text.replace("x", "y");
	}
}
// === end ===

// === case: replace_all_var_local_with_a_proven_call_initializer ===
class InputSpecificApiReplaceAllVarLocalWithAProvenCallInitializerSliceViolation {
	String m(int value) {
		final var text = String.valueOf(value);
		return text.replace("x", "y");
	}
}
// === end ===

// === case: shadowing_inverse_get_zero ===
// imports: java.util.List
// imports: java.util.Map
class InputSpecificApiReflectionShadowingInverseGetZeroSliceViolation {
	private final Map<Integer, String> shared = Map.of();

	void shadowingInverseGetZero(List<List<String>> lists) {
		lists.forEach((List<String> shared) -> System.out.println(shared.getFirst()));
	}
}
// === end ===

// === case: single_quote ===
class InputSpecificApiIndexOfCharSingleQuoteSliceViolation {
	void singleQuote(String s) {
		final var i = s.indexOf('\'');
		System.out.println(i);
	}
}
// === end ===

// === case: singleton ===
// imports: java.util.Collections
// imports: java.util.Set
class InputSpecificApiCollectionsEmptySingletonSliceViolation {
	void singleton() {
		final var set = Set.of("a");
	}
}
// === end ===

// === case: singleton_list ===
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiCollectionsEmptySingletonListSliceViolation {
	void singletonList() {
		final var list = List.of("a");
	}
}
// === end ===

// === case: singleton_map ===
// imports: java.util.Collections
// imports: java.util.Map
class InputSpecificApiCollectionsEmptySingletonMapSliceViolation {
	void singletonMap() {
		final var map = Map.of("k", "v");
	}
}
// === end ===

// === case: size_equals_zero ===
// imports: java.util.List
class InputSpecificApiIsEmptySizeEqualsZeroSliceViolation {
	void m(List<String> list) {
		if (list.isEmpty())
			System.out.println("empty");
	}
}
// === end ===

// === case: size_greater_than_or_equal_one ===
// imports: java.util.List
class InputSpecificApiIsEmptySizeGreaterThanOrEqualOneSliceViolation {
	void m(List<String> list) {
		if (!list.isEmpty())
			System.out.println("not empty");
	}
}
// === end ===

// === case: size_greater_than_zero ===
// imports: java.util.List
class InputSpecificApiIsEmptySizeGreaterThanZeroSliceViolation {
	void m(List<String> list) {
		if (!list.isEmpty())
			System.out.println("not empty");
	}
}
// === end ===

// === case: size_less_than_one ===
// imports: java.util.List
class InputSpecificApiIsEmptySizeLessThanOneSliceViolation {
	void m(List<String> list) {
		if (list.isEmpty())
			System.out.println("empty");
	}
}
// === end ===

// === case: size_less_than_or_equal_zero ===
// imports: java.util.List
class InputSpecificApiIsEmptySizeLessThanOrEqualZeroSliceViolation {
	void m(List<String> list) {
		if (list.isEmpty())
			System.out.println("empty");
	}
}
// === end ===

// === case: size_not_equals_zero ===
// imports: java.util.List
class InputSpecificApiIsEmptySizeNotEqualsZeroSliceViolation {
	void m(List<String> list) {
		if (!list.isEmpty())
			System.out.println("not empty");
	}
}
// === end ===

// === case: size_zero_space_before_dot ===
// imports: java.util.List
class InputSpecificApiSizeZeroSpaceBeforeDotSliceViolation {
	boolean sizeZeroSpaceBeforeDot(List<String> list) {
		return list.isEmpty();
	}
}
// === end ===

// === case: sort_cast_argument_parenthesized ===
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiSortCastArgumentParenthesizedSliceViolation {
	void sortCastArgumentParenthesized(Object o) {
		((List<String>) o).sort(null);
	}
}
// === end ===

// === case: sort_no_comparator ===
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiCollectionsSortSortNoComparatorSliceViolation {
	void sortNoComparator(List<String> list) {
		list.sort(null);
	}
}
// === end ===

// === case: sort_no_comparator_nested_arg ===
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiCollectionsSortSortNoComparatorNestedArgSliceViolation {
	List<String> getList() {
		return List.of();
	}

	void sortNoComparatorNestedArg() {
		getList().sort(null);
	}
}
// === end ===

// === case: sort_pattern_in_comment_not_anchored ===
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiCollectionsSortSortPatternInCommentNotAnchoredSliceViolation {
	void m(List<String> list) {
		/* Collections.sort( */ list.sort(null);
	}
}
// === end ===

// === case: sort_with_block_comment ===
// imports: java.util.Collections
// imports: java.util.Comparator
// imports: java.util.List
class InputSpecificApiCollectionsSortSortWithBlockCommentSliceViolation {
	void sortWithBlockComment(List<String> list, Comparator<String> cmp) {
		list.sort(cmp /* ) */);
	}
}
// === end ===

// === case: sort_with_comparator ===
// imports: java.util.Collections
// imports: java.util.Comparator
// imports: java.util.List
class InputSpecificApiCollectionsSortSortWithComparatorSliceViolation {
	void sortWithComparator(List<String> list) {
		list.sort(Comparator.naturalOrder());
	}
}
// === end ===

// === case: sort_with_comparator_char_literal ===
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiCollectionsSortSortWithComparatorCharLiteralSliceViolation {
	void sortWithComparatorCharLiteral(List<String> list) {
		list.sort((a, b) -> Character.compare(a.charAt(0), '('));
	}
}
// === end ===

// === case: sort_with_lambda_comparator ===
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiCollectionsSortSortWithLambdaComparatorSliceViolation {
	void sortWithLambdaComparator(List<String> list) {
		list.sort((a, b) -> a.compareTo(b));
	}
}
// === end ===

// === case: sort_with_string_literal_paren ===
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiCollectionsSortSortWithStringLiteralParenSliceViolation {
	void sortWithStringLiteralParen(List<String> list) {
		list.sort((a, b) -> a.replace("(", ")").compareTo(b));
	}
}
// === end ===

// === case: static_init_scope ===
// imports: java.util.Arrays
// imports: java.util.List
class InputSpecificApiArraysAsListStaticInitScopeSliceViolation {
	static {
		final var list = List.of("a");
	}
}
// === end ===

// === case: stream_count ===
// imports: java.util.List
class InputSpecificApiStreamStreamCountSliceViolation {
	void streamCount(List<String> list) {
		final var count = list.size();
	}
}
// === end ===

// === case: stream_count_discarded_comment_rejected ===
// skip-reason: cannot rewrite: unrecognized API pattern
// imports: java.util.List
class InputSpecificApiStreamCountDiscardedCommentRejectedSliceViolation {
	long streamCountDiscardedCommentRejected(List<String> list) {
		return list.stream()/*c*/.count();
	}
}
// === end ===

// === case: stream_count_pattern_in_string_not_anchored ===
// imports: java.util.List
class InputSpecificApiStreamStreamCountPatternInStringNotAnchoredSliceViolation {
	void m(List<String> list) {
		final var c = ".stream().count()" + list.size();
	}
}
// === end ===

// === case: stream_find_first_is_present ===
// imports: java.util.List
class InputSpecificApiStreamStreamFindFirstIsPresentSliceViolation {
	void streamFindFirstIsPresent(List<String> list) {
		if (!list.isEmpty())
			System.out.println("not empty");
	}
}
// === end ===

// === case: stream_find_first_is_present_already_negated ===
// imports: java.util.List
class InputSpecificApiStreamStreamFindFirstIsPresentAlreadyNegatedSliceViolation {
	void streamFindFirstIsPresentAlreadyNegated(List<String> list) {
		if (list.isEmpty())
			System.out.println("empty");
	}
}
// === end ===

// === case: stream_find_first_is_present_dotted_receiver ===
// imports: java.util.List
class InputSpecificApiStreamStreamFindFirstIsPresentDottedReceiverSliceViolation {
	List<String> list;

	void streamFindFirstIsPresentDottedReceiver(InputSpecificApiStreamStreamFindFirstIsPresentDottedReceiverSliceViolation obj) {
		if (!obj.list.isEmpty())
			System.out.println("not empty");
	}
}
// === end ===

// === case: stream_find_first_is_present_method_receiver ===
// imports: java.util.List
class InputSpecificApiStreamFindFirstIsPresentMethodReceiverSliceViolation {
	List<String> getList() {
		return List.of();
	}

	void streamFindFirstIsPresentMethodReceiver() {
		if (!getList().isEmpty())
			return;
	}
}
// === end ===

// === case: stream_find_first_is_present_pattern_in_string_not_anchored ===
// imports: java.util.List
class InputSpecificApiStreamStreamFindFirstIsPresentPatternInStringNotAnchoredSliceViolation {
	void m(List<String> list) {
		if (".stream().findFirst().isPresent()".isEmpty() || !list.isEmpty())
			System.out.println("x");
	}
}
// === end ===

// === case: stream_for_each ===
// imports: java.util.List
class InputSpecificApiStreamStreamForEachSliceViolation {
	void streamForEach(List<String> list) {
		list.forEach(System.out::println);
	}
}
// === end ===

// === case: stream_for_each_pattern_in_comment_not_anchored ===
// imports: java.util.List
class InputSpecificApiStreamStreamForEachPatternInCommentNotAnchoredSliceViolation {
	void m(List<String> list) {
		/* .stream().forEach( */ list.forEach(System.out::println);
	}
}
// === end ===

// === case: strip_is_blank_array_element_receiver ===
class InputSpecificApiStripIsBlankArrayElementReceiverSliceViolation {
	boolean m(String[] names) {
		return names[0].isBlank();
	}
}
// === end ===

// === case: strip_is_blank_bare_call_beside_a_classpath_overload_of_another_arity ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathDocSource
class InputSpecificApiStripIsBlankBareCallBesideAClasspathOverloadOfAnotherAritySliceViolation extends ClasspathDocSource {
	boolean m() {
		return text("a", "b").isBlank();
	}

	String text(String first, String second) {
		return first + second;
	}
}
// === end ===

// === case: strip_is_blank_bare_call_inherited_from_a_classpath_supertype_returning_a_type_variable ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathValueSource
class InputSpecificApiStripIsBlankBareCallInheritedFromAClasspathSupertypeReturningATypeVariableSliceViolation extends ClasspathValueSource<String> {
	boolean m() {
		return value().isBlank();
	}
}
// === end ===

// === case: strip_is_blank_bare_call_inherited_from_a_classpath_supertype_returning_string ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathDocSource
class InputSpecificApiStripIsBlankBareCallInheritedFromAClasspathSupertypeReturningStringSliceViolation extends ClasspathDocSource {
	boolean m() {
		return label().isBlank();
	}
}
// === end ===

// === case: strip_is_blank_bare_call_inherited_from_a_jdk_supertype_returning_its_string_type_argument ===
// imports: java.util.ArrayList
class InputSpecificApiStripIsBlankBareCallInheritedFromAJdkSupertypeReturningItsStringTypeArgumentSliceViolation extends ArrayList<String> {
	boolean m() {
		return get(0).isBlank();
	}
}
// === end ===

// === case: strip_is_blank_bare_call_inherited_from_a_jdk_supertype_returning_string ===
class InputSpecificApiStripIsBlankBareCallInheritedFromAJdkSupertypeReturningStringSliceViolation extends Thread {
	boolean m() {
		return getName().isBlank();
	}
}
// === end ===

// === case: strip_is_blank_bare_call_on_a_classpath_override_narrowed_to_string ===
class InputSpecificApiStripIsBlankBareCallOnAClasspathOverrideNarrowedToStringSliceViolation {
	abstract static class Narrowed implements CharSequence {
		boolean m() {
			return subSequence(0, 1).isBlank();
		}

		@Override
		public String subSequence(int start, int end) {
			return "";
		}
	}
}
// === end ===

// === case: strip_is_blank_cast_receiver ===
class InputSpecificApiStripIsBlankCastReceiverSliceViolation {
	boolean m(Object value) {
		return ((String) value).isBlank();
	}
}
// === end ===

// === case: strip_is_blank_field_read_through_a_same_file_variable ===
class InputSpecificApiStripIsBlankFieldReadThroughASameFileVariableSliceViolation {
	static class Holder {
		String name;
	}

	boolean m(Holder holder) {
		return holder.name.isBlank();
	}
}
// === end ===

// === case: strip_is_blank_inherited_same_file_call_returning_string ===
class InputSpecificApiStripIsBlankInheritedSameFileCallReturningStringSliceViolation {
	static class Base {
		String source() {
			return "";
		}
	}

	static class Derived extends Base {
		boolean m() {
			return source().isBlank();
		}
	}
}
// === end ===

// === case: strip_is_blank_method_receiver ===
class InputSpecificApiStripIsBlankMethodReceiverSliceViolation {
	String getText() {
		return "";
	}

	void stripIsBlankMethodReceiver() {
		if (getText().isBlank())
			return;
	}
}
// === end ===

// === case: strip_is_blank_new_string_receiver ===
class InputSpecificApiStripIsBlankNewStringReceiverSliceViolation {
	boolean m(char[] chars) {
		return new String(chars).isBlank();
	}
}
// === end ===

// === case: strip_is_blank_outer_field_read_in_a_classpath_subclass_of_another_field ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathDocField
class InputSpecificApiStripIsBlankOuterFieldReadInAClasspathSubclassOfAnotherFieldSliceViolation {
	class Inner extends ClasspathDocField {
		boolean blank() {
			return label.isBlank();
		}
	}

	String label = "";
}
// === end ===

// === case: strip_is_blank_pattern_variable_receiver ===
class InputSpecificApiStripIsBlankPatternVariableReceiverSliceViolation {
	boolean m(Object value) {
		return value instanceof String text && text.isBlank();
	}
}
// === end ===

// === case: strip_is_blank_qualified_string_parameter ===
class InputSpecificApiStripIsBlankQualifiedStringParameterSliceViolation {
	boolean m(java.lang.String s) {
		return s.isBlank();
	}
}
// === end ===

// === case: strip_is_blank_record_component_accessor_returning_string ===
class InputSpecificApiStripIsBlankRecordComponentAccessorReturningStringSliceViolation {
	record Named(String name) {
		boolean m() {
			return name().isBlank();
		}
	}
}
// === end ===

// === case: strip_is_blank_same_file_call_beside_an_overload_of_another_arity ===
class InputSpecificApiStripIsBlankSameFileCallBesideAnOverloadOfAnotherAritySliceViolation {
	static class Text {
		boolean isEmpty() {
			return true;
		}

		Text strip() {
			return this;
		}
	}

	boolean m() {
		return source().isBlank();
	}

	String source() {
		return "";
	}

	Text source(int index) {
		return new Text();
	}
}
// === end ===

// === case: strip_is_blank_same_file_call_on_a_covariant_no_argument_override_beside_a_classpath_supertype_returning_string ===
class InputSpecificApiStripIsBlankSameFileCallOnACovariantNoArgumentOverrideBesideAClasspathSupertypeReturningStringSliceViolation {
	static class Base {
		CharSequence source() {
			return "";
		}
	}

	static class Derived extends Base implements Runnable {
		boolean m() {
			return source().isBlank();
		}

		@Override
		public void run() {
		}

		@Override
		String source() {
			return "";
		}
	}
}
// === end ===

// === case: strip_is_blank_same_file_call_on_a_covariant_override_beside_a_classpath_interface_returning_string ===
class InputSpecificApiStripIsBlankSameFileCallOnACovariantOverrideBesideAClasspathInterfaceReturningStringSliceViolation {
	static class Base {
		CharSequence source(String key) {
			return key;
		}
	}

	static class Derived extends Base implements Runnable {
		boolean m() {
			return source("k").isBlank();
		}

		@Override
		public void run() {
		}

		@Override
		String source(String key) {
			return key;
		}
	}
}
// === end ===

// === case: strip_is_blank_same_file_call_on_a_covariant_override_in_an_anonymous_same_file_subclass_returning_string ===
class InputSpecificApiStripIsBlankSameFileCallOnACovariantOverrideInAnAnonymousSameFileSubclassReturningStringSliceViolation {
	static class Base {
		CharSequence source(String key) {
			return key;
		}
	}

	Base derived() {
		return new Base() {
			boolean m() {
				return source("k").isBlank();
			}

			@Override
			String source(String key) {
				return key;
			}
		};
	}
}
// === end ===

// === case: strip_is_blank_same_file_call_on_a_covariant_override_of_a_primitive_beside_a_classpath_supertype_returning_string ===
class InputSpecificApiStripIsBlankSameFileCallOnACovariantOverrideOfAPrimitiveBesideAClasspathSupertypeReturningStringSliceViolation {
	static class Base {
		CharSequence source(int key) {
			return "";
		}
	}

	static class Derived extends Base implements Runnable {
		boolean m() {
			return source(1).isBlank();
		}

		@Override
		public void run() {
		}

		@Override
		String source(int key) {
			return "";
		}
	}
}
// === end ===

// === case: strip_is_blank_same_file_call_on_a_covariant_override_of_a_same_file_parameter_type_returning_string ===
class InputSpecificApiStripIsBlankSameFileCallOnACovariantOverrideOfASameFileParameterTypeReturningStringSliceViolation {
	static class Base {
		CharSequence source(Key key) {
			return "";
		}
	}

	static class Derived extends Base {
		@Override
		String source(Key key) {
			return "";
		}
	}

	static class Key {
	}

	static class Leaf extends Derived {
		boolean m(Key key) {
			return source(key).isBlank();
		}
	}
}
// === end ===

// === case: strip_is_blank_same_file_call_on_a_covariant_override_of_an_enclosing_type_variable_returning_string ===
class InputSpecificApiStripIsBlankSameFileCallOnACovariantOverrideOfAnEnclosingTypeVariableReturningStringSliceViolation<T> {
	class Base {
		CharSequence source(T key) {
			return "";
		}
	}

	class Derived extends Base {
		@Override
		String source(T key) {
			return "";
		}
	}

	class Leaf extends Derived {
		boolean m(T key) {
			return source(key).isBlank();
		}
	}
}
// === end ===

// === case: strip_is_blank_same_file_call_on_a_covariant_override_returning_string ===
class InputSpecificApiStripIsBlankSameFileCallOnACovariantOverrideReturningStringSliceViolation {
	static class Base {
		CharSequence source(String key) {
			return key;
		}
	}

	static class Derived extends Base {
		@Override
		String source(String key) {
			return key;
		}
	}

	static class Leaf extends Derived {
		boolean m() {
			return source("k").isBlank();
		}
	}
}
// === end ===

// === case: strip_is_blank_same_file_call_on_an_override_of_a_class_type_variable_returning_string ===
class InputSpecificApiStripIsBlankSameFileCallOnAnOverrideOfAClassTypeVariableReturningStringSliceViolation {
	static class Base<T> {
		CharSequence source(T key) {
			return "";
		}
	}

	static class Derived<T> extends Base<T> {
		boolean m(T key) {
			return source(key).isBlank();
		}

		@Override
		String source(T key) {
			return "";
		}
	}
}
// === end ===

// === case: strip_is_blank_same_file_call_returning_string ===
class InputSpecificApiStripIsBlankSameFileCallReturningStringSliceViolation {
	boolean m() {
		return source().isBlank();
	}

	String source() {
		return "";
	}
}
// === end ===

// === case: strip_is_blank_same_file_overloads_all_returning_string ===
class InputSpecificApiStripIsBlankSameFileOverloadsAllReturningStringSliceViolation {
	boolean m() {
		return text(1).isBlank();
	}

	String text(int index) {
		return "";
	}

	String text(String value) {
		return value;
	}
}
// === end ===

// === case: strip_is_blank_same_file_receiver_parameter_call_returning_string ===
class InputSpecificApiStripIsBlankSameFileReceiverParameterCallReturningStringSliceViolation {
	static class Row {
		boolean m() {
			return source().isBlank();
		}

		String source(Row this) {
			return "";
		}
	}
}
// === end ===

// === case: strip_is_blank_same_file_varargs_call_returning_string ===
class InputSpecificApiStripIsBlankSameFileVarargsCallReturningStringSliceViolation {
	String join(String... parts) {
		return String.join("", parts);
	}

	void m() {
		System.out.println(join().isBlank());
		System.out.println(join("a").isBlank());
		System.out.println(join("a", "b").isBlank());
	}
}
// === end ===

// === case: strip_is_blank_static_factory_chain_receiver ===
class InputSpecificApiStripIsBlankStaticFactoryChainReceiverSliceViolation {
	boolean m(int value) {
		return String.valueOf(value).isBlank();
	}
}
// === end ===

// === case: strip_is_blank_string_literal_receiver ===
class InputSpecificApiStripIsBlankStringLiteralReceiverSliceViolation {
	boolean m() {
		return "  ".isBlank();
	}
}
// === end ===

// === case: strip_is_blank_super_call_on_a_classpath_supertype ===
class InputSpecificApiStripIsBlankSuperCallOnAClasspathSupertypeSliceViolation extends Thread {
	boolean m() {
		return super.getName().isBlank();
	}
}
// === end ===

// === case: strip_is_blank_super_call_on_a_covariant_override_returning_string ===
class InputSpecificApiStripIsBlankSuperCallOnACovariantOverrideReturningStringSliceViolation {
	static class Base {
		CharSequence source(String key) {
			return key;
		}
	}

	static class Derived extends Base {
		@Override
		String source(String key) {
			return key;
		}
	}

	static class Leaf extends Derived {
		boolean m() {
			return super.source("k").isBlank();
		}
	}
}
// === end ===

// === case: strip_is_blank_super_call_returning_string ===
class InputSpecificApiStripIsBlankSuperCallReturningStringSliceViolation {
	static class Base {
		String source() {
			return "";
		}
	}

	static class Derived extends Base {
		boolean m() {
			return super.source().isBlank();
		}
	}
}
// === end ===

// === case: strip_is_blank_super_call_without_a_same_file_declaration ===
class InputSpecificApiStripIsBlankSuperCallWithoutASameFileDeclarationSliceViolation {
	boolean m() {
		return super.toString().isBlank();
	}
}
// === end ===

// === case: strip_is_blank_this_qualified_same_file_call_returning_string ===
class InputSpecificApiStripIsBlankThisQualifiedSameFileCallReturningStringSliceViolation {
	boolean m(String source) {
		return this.source().isBlank();
	}

	String source() {
		return "";
	}
}
// === end ===

// === case: strip_is_blank_this_qualified_string_field ===
class InputSpecificApiStripIsBlankThisQualifiedStringFieldSliceViolation {
	String name = "";

	boolean m(String name) {
		return this.name.isBlank();
	}
}
// === end ===

// === case: strip_is_blank_var_for_each_variable ===
// imports: java.util.List
class InputSpecificApiStripIsBlankVarForEachVariableSliceViolation {
	void stripIsEmptyOnAVarForEachVariable(List<String> names) {
		for (var name : names)
			System.out.println(name.isBlank());
	}
}
// === end ===

// === case: strip_is_blank_var_local_receiver ===
class InputSpecificApiStripIsBlankVarLocalReceiverSliceViolation {
	boolean m() {
		final var text = source();
		return text.isBlank();
	}

	String source() {
		return "";
	}
}
// === end ===

// === case: strip_is_blank_var_local_with_a_literal_initializer ===
class InputSpecificApiStripIsBlankVarLocalWithALiteralInitializerSliceViolation {
	boolean m() {
		final var text = "  ";
		return text.isBlank();
	}
}
// === end ===

// === case: strip_is_blank_var_local_with_a_proven_call_initializer ===
class InputSpecificApiStripIsBlankVarLocalWithAProvenCallInitializerSliceViolation {
	boolean m(int value) {
		final var text = String.valueOf(value);
		return text.isBlank();
	}
}
// === end ===

// === case: strip_is_empty ===
class InputSpecificApiStripIsBlankStripIsEmptySliceViolation {
	void stripIsEmpty(String s) {
		if (s.isBlank())
			System.out.println("blank");
	}
}
// === end ===

// === case: strip_is_empty_already_negated ===
class InputSpecificApiStripIsEmptyAlreadyNegatedSliceViolation {
	boolean m(String s) {
		return !s.isBlank();
	}
}
// === end ===

// === case: strip_is_empty_pattern_in_string_not_anchored ===
class InputSpecificApiStripIsBlankStripIsEmptyPatternInStringNotAnchoredSliceViolation {
	void m(String s) {
		if (".strip().isEmpty()".isEmpty() || s.isBlank())
			System.out.println("x");
	}
}
// === end ===

// === case: strip_length_equals_zero ===
class InputSpecificApiStripIsBlankStripLengthEqualsZeroSliceViolation {
	void stripLengthEqualsZero(String s) {
		if (s.isBlank())
			System.out.println("blank");
	}
}
// === end ===

// === case: strip_length_greater_equal_one ===
class InputSpecificApiStripIsBlankStripLengthGreaterEqualOneSliceViolation {
	void stripLengthGreaterEqualOne(String s) {
		if (!s.isBlank())
			System.out.println("not blank");
	}
}
// === end ===

// === case: strip_length_greater_than_zero ===
class InputSpecificApiStripIsBlankStripLengthGreaterThanZeroSliceViolation {
	void stripLengthGreaterThanZero(String s) {
		if (!s.isBlank())
			System.out.println("not blank");
	}
}
// === end ===

// === case: strip_length_greater_than_zero_method_receiver ===
class InputSpecificApiStripLengthGreaterThanZeroMethodReceiverSliceViolation {
	String getText() {
		return "";
	}

	void stripLengthGreaterThanZeroMethodReceiver() {
		if (!getText().isBlank())
			return;
	}
}
// === end ===

// === case: strip_length_greater_than_zero_on_a_field_read_through_a_same_file_variable ===
class InputSpecificApiStripLengthGreaterThanZeroOnAFieldReadThroughASameFileVariableSliceViolation {
	static class Holder {
		String name;
	}

	boolean m(Holder holder) {
		return !holder.name.isBlank();
	}
}
// === end ===

// === case: strip_length_in_compound_reversed_condition ===
class InputSpecificApiStripIsBlankStripLengthInCompoundReversedConditionSliceViolation {
	void m(String s, int x) {
		if (0 != x && !s.isBlank())
			System.out.println("not blank");
	}
}
// === end ===

// === case: strip_length_less_equal_zero ===
class InputSpecificApiStripIsBlankStripLengthLessEqualZeroSliceViolation {
	void stripLengthLessEqualZero(String s) {
		if (s.isBlank())
			System.out.println("blank");
	}
}
// === end ===

// === case: strip_length_less_than_one ===
class InputSpecificApiStripIsBlankStripLengthLessThanOneSliceViolation {
	void stripLengthLessThanOne(String s) {
		if (s.isBlank())
			System.out.println("blank");
	}
}
// === end ===

// === case: strip_length_multiple_occurrences_first_rejected ===
class InputSpecificApiStripLengthMultipleOccurrencesFirstRejectedSliceViolation {
	void stripLengthMultipleOccurrencesFirstRejected(String a, String b) {
		if (a.strip().length() == 0xF || b.isBlank())
			return;
	}
}
// === end ===

// === case: strip_length_not_equals_zero ===
class InputSpecificApiStripIsBlankStripLengthNotEqualsZeroSliceViolation {
	void stripLengthNotEqualsZero(String s) {
		if (!s.isBlank())
			System.out.println("not blank");
	}
}
// === end ===

// === case: strip_length_reversed_first_rejected_second_accepted ===
class InputSpecificApiStripLengthReversedFirstRejectedSecondAcceptedSliceViolation {
	void stripLengthReversedFirstRejectedSecondAccepted(String s, int idx10) {
		if (idx10 == 0 && s.isBlank())
			return;
	}
}
// === end ===

// === case: strip_length_reversed_method_receiver ===
class InputSpecificApiStripLengthReversedMethodReceiverSliceViolation {
	String getText() {
		return "";
	}

	void stripLengthReversedMethodReceiver() {
		if (getText().isBlank())
			return;
	}
}
// === end ===

// === case: strip_then_trim_length_equals_zero ===
class InputSpecificApiTrimLengthStripThenTrimLengthEqualsZeroSliceViolation {
	boolean m(String s) {
		return s.strip().trim().isEmpty();
	}
}
// === end ===

// === case: super_field_hidden_by_a_nearer_field_not_reported ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathDoc
// imports: com.nonexistent.Label
class InputSpecificApiSuperFieldHiddenByANearerFieldNotReportedSliceViolation {
	interface Named {
		String label = "";
	}

	enum Kind implements Named {
		CONSTANT {
			boolean blank() {
				return super.label.equals("");
			}
		};

		final Label label = null;
	}

	static class Base {
		String label = "";
	}

	static class Leaf extends Middle {
		boolean blank() {
			return super.label.equals("") || super.label.strip().isEmpty() || super.label.replaceAll("x", "y") != null;
		}
	}

	static class Middle extends Base {
		Label label;
	}

	static class Nested<T> {
		class Inner {
		}
	}

	static class ParameterizedLeaf extends ParameterizedMiddle {
		boolean blank() {
			return super.label.equals("");
		}
	}

	static class ParameterizedMiddle extends Base {
		Nested<String>.Inner label;
	}

	static class ResolvableLeaf extends ResolvableMiddle {
		boolean blank() {
			return super.label.equals("");
		}
	}

	static class ResolvableMiddle extends Base {
		ClasspathDoc label;
	}
}
// === end ===

// === case: super_field_not_hidden ===
class InputSpecificApiSuperFieldNotHiddenSliceViolation {
	interface Named {
		String label = "";
	}

	enum Kind implements Named {
		CONSTANT {
			boolean blank() {
				return super.label.isEmpty();
			}
		}
	}

	static class Base {
		String label = "";
	}

	static class Leaf extends Middle {
		boolean blank() {
			return super.label.isEmpty() || super.label.isBlank() || super.label.replace("x", "y") != null;
		}
	}

	static class Middle extends Base {
	}
}
// === end ===

// === case: this_qualified_field_get_zero ===
// imports: java.util.List
// imports: java.util.Map
class InputSpecificApiReflectionThisQualifiedFieldGetZeroSliceViolation {
	private final List<String> items = List.of("a");

	void thisQualifiedFieldGetZero(Map<Integer, String> items) {
		System.out.println(this.items.getFirst());
	}
}
// === end ===

// === case: this_qualified_field_size_zero ===
// imports: java.util.Map
class InputSpecificApiIsEmptyThisQualifiedFieldSizeZeroSliceViolation {
	private final Map<Integer, String> byId = Map.of();

	void thisQualifiedFieldSizeZero(String byId) {
		if (this.byId.isEmpty())
			System.out.println("empty");
	}
}
// === end ===

// === case: to_array_integer ===
// imports: java.util.List
class InputSpecificApiToArrayToArrayIntegerSliceViolation {
	void toArrayInteger(List<Integer> list) {
		final var arr = list.toArray(Integer[]::new);
	}
}
// === end ===

// === case: to_array_method_receiver ===
class InputSpecificApiToArrayToArrayMethodReceiverSliceViolation {
	void toArrayMethodReceiver() {
		final var arr = getList().toArray(String[]::new);
	}
}
// === end ===

// === case: to_array_non_zero_first_rejected ===
// imports: java.util.List
class InputSpecificApiToArrayNonZeroFirstRejectedSliceViolation {
	int m(List<String> a, List<String> b) {
		return a.toArray(new String[5]).length + b.toArray(String[]::new).length;
	}
}
// === end ===

// === case: to_array_pattern_in_string_not_anchored ===
// imports: java.util.List
class InputSpecificApiToArrayToArrayPatternInStringNotAnchoredSliceViolation {
	void m(List<String> list) {
		final var s = ".toArray(new String[0])" + list.toArray(String[]::new);
	}
}
// === end ===

// === case: to_array_qualified ===
// imports: java.util.List
class InputSpecificApiToArrayToArrayQualifiedSliceViolation {
	void toArrayQualified(List<String> list) {
		final var arr = list.toArray(java.lang.String[]::new);
	}
}
// === end ===

// === case: to_array_string ===
// imports: java.util.List
class InputSpecificApiToArrayToArrayStringSliceViolation {
	void toArrayString(List<String> list) {
		final var arr = list.toArray(String[]::new);
	}
}
// === end ===

// === case: trim_length_equals_zero ===
class InputSpecificApiTrimIsBlankTrimLengthEqualsZeroSliceViolation {
	void trimLengthEqualsZero(String s) {
		if (s.trim().isEmpty())
			System.out.println("blank");
	}
}
// === end ===

// === case: trim_length_equals_zero_chained_resolved_receiver ===
class InputSpecificApiTrimLengthEqualsZeroChainedResolvedReceiverSliceViolation {
	boolean m(Object obj) {
		return obj.toString().trim().isEmpty();
	}
}
// === end ===

// === case: trim_length_equals_zero_this_qualified_receiver ===
class InputSpecificApiTrimLengthEqualsZeroThisQualifiedReceiverSliceViolation {
	String name = "";

	boolean m(String name) {
		return this.name.trim().isEmpty();
	}
}
// === end ===

// === case: trim_length_greater_equal_one ===
class InputSpecificApiTrimIsBlankTrimLengthGreaterEqualOneSliceViolation {
	void trimLengthGreaterEqualOne(String s) {
		if (!s.trim().isEmpty())
			System.out.println("not blank");
	}
}
// === end ===

// === case: trim_length_greater_than_zero ===
class InputSpecificApiTrimIsBlankTrimLengthGreaterThanZeroSliceViolation {
	void trimLengthGreaterThanZero(String s) {
		if (!s.trim().isEmpty())
			System.out.println("not blank");
	}
}
// === end ===

// === case: trim_length_in_compound_reversed_condition ===
class InputSpecificApiTrimIsBlankTrimLengthInCompoundReversedConditionSliceViolation {
	void m(String s, int x) {
		if (0 != x && !s.trim().isEmpty())
			System.out.println("not blank");
	}
}
// === end ===

// === case: trim_length_less_equal_zero ===
class InputSpecificApiTrimIsBlankTrimLengthLessEqualZeroSliceViolation {
	void trimLengthLessEqualZero(String s) {
		if (s.trim().isEmpty())
			System.out.println("blank");
	}
}
// === end ===

// === case: trim_length_less_than_one ===
class InputSpecificApiTrimIsBlankTrimLengthLessThanOneSliceViolation {
	void trimLengthLessThanOne(String s) {
		if (s.trim().isEmpty())
			System.out.println("blank");
	}
}
// === end ===

// === case: trim_length_multiple_occurrences_first_rejected ===
class InputSpecificApiTrimLengthMultipleOccurrencesFirstRejectedSliceViolation {
	void trimLengthMultipleOccurrencesFirstRejected(String a, String b) {
		if (a.trim().length() == 0xF || b.trim().isEmpty())
			return;
	}
}
// === end ===

// === case: trim_length_not_equals_zero ===
class InputSpecificApiTrimIsBlankTrimLengthNotEqualsZeroSliceViolation {
	void trimLengthNotEqualsZero(String s) {
		if (!s.trim().isEmpty())
			System.out.println("not blank");
	}
}
// === end ===

// === case: trim_length_not_equals_zero_already_negated ===
class InputSpecificApiTrimLengthNotEqualsZeroAlreadyNegatedSliceViolation {
	boolean m(String s) {
		return !(!s.trim().isEmpty());
	}
}
// === end ===

// === case: trim_length_reversed_first_rejected_second_accepted ===
class InputSpecificApiTrimLengthReversedFirstRejectedSecondAcceptedSliceViolation {
	void trimLengthReversedFirstRejectedSecondAccepted(String s, int idx10) {
		if (idx10 == 0 && s.trim().isEmpty())
			return;
	}
}
// === end ===

// === case: trim_then_strip_length_equals_zero ===
class InputSpecificApiStripLengthTrimThenStripLengthEqualsZeroSliceViolation {
	boolean m(String s) {
		return s.trim().isBlank();
	}
}
// === end ===

// === case: type_shadowing_arrays_as_list_arrays_declared_in_a_sibling_class ===
// imports: java.util.Arrays
// imports: java.util.List
class InputSpecificApiTypeShadowingArraysAsListArraysDeclaredInASiblingClassSliceViolation {
	static class Holder {
		List<String> names() {
			return List.of("a", "b");
		}
	}

	static class Other {
		static class Arrays {
		}
	}
}
// === end ===

// === case: type_shadowing_arrays_as_list_beside_a_type_not_named_arrays ===
// imports: java.util.Arrays
// imports: java.util.List
class InputSpecificApiTypeShadowingArraysAsListBesideATypeNotNamedArraysSliceViolation {
	static class Lister {
		static List<String> asList(String... items) {
			return null;
		}
	}

	List<String> names() {
		return List.of("a", "b");
	}
}
// === end ===

// === case: type_shadowing_arrays_as_list_classpath_parameterized_inner_supertype_without_the_field ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathGenericOuter
// imports: java.util.Arrays
// imports: java.util.List
class InputSpecificApiTypeShadowingArraysAsListClasspathParameterizedInnerSupertypeWithoutTheFieldSliceViolation extends ClasspathGenericOuter<Object>.Inner {
	InputSpecificApiTypeShadowingArraysAsListClasspathParameterizedInnerSupertypeWithoutTheFieldSliceViolation(ClasspathGenericOuter<Object> outer) {
		outer.super();
	}

	List<String> names() {
		return List.of("a", "b");
	}
}
// === end ===

// === case: type_shadowing_arrays_as_list_in_a_class_with_a_readable_supertype_without_the_member ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathPlainField
// imports: java.util.Arrays
// imports: java.util.List
class InputSpecificApiTypeShadowingArraysAsListInAClassWithAReadableSupertypeWithoutTheMemberSliceViolation extends ClasspathPlainField {
	List<String> names() {
		return List.of("a", "b");
	}
}
// === end ===

// === case: type_shadowing_arrays_as_list_in_a_class_with_an_unreadable_supertype ===
// imports: com.nonexistent.Base
// imports: java.util.Arrays
// imports: java.util.List
class InputSpecificApiTypeShadowingArraysAsListInAClassWithAnUnreadableSupertypeSliceViolation extends Base {
	List<String> names() {
		return List.of("a", "b");
	}
}
// === end ===

// === case: type_shadowing_arrays_as_list_not_reported_classpath_parameterized_inner_supertype_declares_a_field_named_arrays ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathGenericInnerMembers
// imports: java.util.Arrays
// imports: java.util.List
class InputSpecificApiTypeShadowingArraysAsListNotReportedClasspathParameterizedInnerSupertypeDeclaresAFieldNamedArraysSliceViolation extends ClasspathGenericInnerMembers<Object>.ArraysInner {
	InputSpecificApiTypeShadowingArraysAsListNotReportedClasspathParameterizedInnerSupertypeDeclaresAFieldNamedArraysSliceViolation(ClasspathGenericInnerMembers<Object> outer) {
		outer.super();
	}

	List<String> names() {
		return Arrays.asList("a", "b");
	}
}
// === end ===

// === case: type_shadowing_arrays_as_list_not_reported_classpath_supertype_declares_the_member ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathJdkNamedMembers
// imports: java.util.Arrays
// imports: java.util.List
class InputSpecificApiTypeShadowingArraysAsListNotReportedClasspathSupertypeDeclaresTheMemberSliceViolation extends ClasspathJdkNamedMembers.ArraysHolder {
	List<CharSequence> names() {
		return Arrays.asList("a", "b");
	}
}
// === end ===

// === case: type_shadowing_arrays_as_list_not_reported_nested_arrays_class ===
// imports: java.util.Arrays
// imports: java.util.List
class InputSpecificApiTypeShadowingArraysAsListNotReportedNestedArraysClassSliceViolation {
	static class Arrays {
		static List<String> asList(String... items) {
			return null;
		}
	}

	List<String> names() {
		return Arrays.asList("a", "b");
	}
}
// === end ===

// === case: type_shadowing_arrays_as_list_not_reported_variable_named_arrays ===
// imports: java.util.Arrays
// imports: java.util.List
class InputSpecificApiTypeShadowingArraysAsListNotReportedVariableNamedArraysSliceViolation {
	static class Helper {
		List<String> asList(String... items) {
			return null;
		}
	}

	List<String> names(Helper Arrays) {
		return Arrays.asList("a", "b");
	}
}
// === end ===

// === case: type_shadowing_arrays_as_list_single_static_import_of_another_field_of_the_owner ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathTypeNamedFields.Assert
// imports: java.util.Arrays
// imports: java.util.List
class InputSpecificApiTypeShadowingArraysAsListSingleStaticImportOfAnotherFieldOfTheOwnerSliceViolation {
	Object holder() {
		return Assert;
	}

	List<String> names() {
		return List.of("a", "b");
	}
}
// === end ===

// === case: type_shadowing_arrays_as_list_static_on_demand_import_of_a_class_without_a_field_named_arrays ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathScopeConstants.*
// imports: java.util.Arrays
// imports: java.util.List
class InputSpecificApiTypeShadowingArraysAsListStaticOnDemandImportOfAClassWithoutAFieldNamedArraysSliceViolation {
	List<String> names() {
		return List.of("a", "b");
	}
}
// === end ===

// === case: type_shadowing_arrays_as_list_static_on_demand_import_of_a_same_file_class_without_a_field_named_arrays ===
// package: com.etk2000.checkstyle.inputs.preferspecificapi
// imports: static com.etk2000.checkstyle.inputs.preferspecificapi.InputSpecificApiTypeShadowingArraysAsListStaticOnDemandImportOfASameFileClassWithoutAFieldNamedArraysSliceViolation.Holder.*
// imports: java.util.Arrays
// imports: java.util.List
class InputSpecificApiTypeShadowingArraysAsListStaticOnDemandImportOfASameFileClassWithoutAFieldNamedArraysSliceViolation {
	static class Holder {
		static final Lister Items = new Lister();
	}

	static class Lister {
		List<String> asList(String... items) {
			return null;
		}
	}

	List<String> names() {
		return List.of("a", "b");
	}
}
// === end ===

// === case: type_shadowing_arrays_as_list_static_on_demand_import_of_an_unreadable_class ===
// imports: static com.nonexistent.Holder.*
// imports: java.util.Arrays
// imports: java.util.List
class InputSpecificApiTypeShadowingArraysAsListStaticOnDemandImportOfAnUnreadableClassSliceViolation {
	List<String> names() {
		return List.of("a", "b");
	}
}
// === end ===

// === case: type_shadowing_collect_to_list_beside_a_type_not_named_collectors ===
// imports: java.util.List
// imports: java.util.stream.Collector
// imports: java.util.stream.Collectors
class InputSpecificApiTypeShadowingCollectToListBesideATypeNotNamedCollectorsSliceViolation {
	static class Gatherers {
		static <T> Collector<T, ?, List<T>> toList() {
			return null;
		}
	}

	List<String> copy(List<String> names) {
		return names.stream().toList();
	}
}
// === end ===

// === case: type_shadowing_collect_to_list_collectors_declared_in_a_sibling_class ===
// imports: java.util.List
// imports: java.util.stream.Collectors
class InputSpecificApiTypeShadowingCollectToListCollectorsDeclaredInASiblingClassSliceViolation {
	static class Holder {
		List<String> copy(List<String> names) {
			return names.stream().toList();
		}
	}

	static class Other {
		static class Collectors {
		}
	}
}
// === end ===

// === case: type_shadowing_collect_to_list_in_a_class_with_an_unreadable_supertype ===
// imports: com.nonexistent.Base
// imports: java.util.List
// imports: java.util.stream.Collectors
class InputSpecificApiTypeShadowingCollectToListInAClassWithAnUnreadableSupertypeSliceViolation extends Base {
	List<String> copy(List<String> names) {
		return names.stream().toList();
	}
}
// === end ===

// === case: type_shadowing_collect_to_list_not_reported_nested_collectors_class ===
// imports: java.util.List
// imports: java.util.stream.Collector
// imports: java.util.stream.Collectors
class InputSpecificApiTypeShadowingCollectToListNotReportedNestedCollectorsClassSliceViolation {
	static class Collectors {
		static <T> Collector<T, ?, List<T>> toList() {
			return null;
		}
	}

	List<String> copy(List<String> names) {
		return names.stream().collect(Collectors.toList());
	}
}
// === end ===

// === case: type_shadowing_collect_to_list_not_reported_variable_named_collectors ===
// imports: java.util.List
// imports: java.util.stream.Collector
// imports: java.util.stream.Collectors
class InputSpecificApiTypeShadowingCollectToListNotReportedVariableNamedCollectorsSliceViolation {
	static class Helper {
		<T> Collector<T, ?, List<T>> toList() {
			return null;
		}
	}

	List<String> copy(List<String> names, Helper Collectors) {
		return names.stream().collect(Collectors.toList());
	}
}
// === end ===

// === case: type_shadowing_collect_to_list_single_static_import_of_a_method_named_collectors ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathTypeNamedFields.Collectors
// imports: java.util.List
// imports: java.util.stream.Collectors
class InputSpecificApiTypeShadowingCollectToListSingleStaticImportOfAMethodNamedCollectorsSliceViolation {
	List<String> copy(List<String> names) {
		System.out.println(Collectors());
		return names.stream().toList();
	}
}
// === end ===

// === case: type_shadowing_collections_empty_list_beside_a_type_not_named_collections ===
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiTypeShadowingCollectionsEmptyListBesideATypeNotNamedCollectionsSliceViolation {
	static class Lists {
		static <T> List<T> emptyList() {
			return null;
		}
	}

	List<String> names() {
		return List.of();
	}
}
// === end ===

// === case: type_shadowing_collections_empty_list_collections_declared_in_a_sibling_class ===
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiTypeShadowingCollectionsEmptyListCollectionsDeclaredInASiblingClassSliceViolation {
	static class Holder {
		List<String> names() {
			return List.of();
		}
	}

	static class Other {
		static class Collections {
		}
	}
}
// === end ===

// === case: type_shadowing_collections_empty_list_in_a_class_with_an_unreadable_supertype ===
// imports: com.nonexistent.Base
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiTypeShadowingCollectionsEmptyListInAClassWithAnUnreadableSupertypeSliceViolation extends Base {
	List<String> names() {
		return List.of();
	}
}
// === end ===

// === case: type_shadowing_collections_empty_list_not_reported_nested_collections_class ===
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiTypeShadowingCollectionsEmptyListNotReportedNestedCollectionsClassSliceViolation {
	static class Collections {
		static <T> List<T> emptyList() {
			return null;
		}
	}

	List<String> names() {
		return Collections.emptyList();
	}
}
// === end ===

// === case: type_shadowing_collections_empty_list_not_reported_nested_list_class ===
// imports: java.util.Collections
class InputSpecificApiTypeShadowingCollectionsEmptyListNotReportedNestedListClassSliceViolation {
	static class List {
	}

	Object empty() {
		return Collections.emptyList();
	}
}
// === end ===

// === case: type_shadowing_collections_empty_list_not_reported_parameter_named_list ===
// imports: java.util.Collections
class InputSpecificApiTypeShadowingCollectionsEmptyListNotReportedParameterNamedListSliceViolation {
	Object empty(Object List) {
		return Collections.emptyList();
	}
}
// === end ===

// === case: type_shadowing_collections_empty_list_not_reported_type_parameter_named_list ===
// imports: java.util.Collections
class InputSpecificApiTypeShadowingCollectionsEmptyListNotReportedTypeParameterNamedListSliceViolation {
	<List> Object empty() {
		return Collections.emptyList();
	}
}
// === end ===

// === case: type_shadowing_collections_empty_list_not_reported_variable_named_collections ===
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiTypeShadowingCollectionsEmptyListNotReportedVariableNamedCollectionsSliceViolation {
	static class Helper {
		List<String> emptyList() {
			return null;
		}
	}

	List<String> names(Helper Collections) {
		return Collections.emptyList();
	}
}
// === end ===

// === case: type_shadowing_collections_empty_map_not_reported_nested_map_class ===
// imports: java.util.Collections
class InputSpecificApiTypeShadowingCollectionsEmptyMapNotReportedNestedMapClassSliceViolation {
	static class Map {
	}

	Object empty() {
		return Collections.emptyMap();
	}
}
// === end ===

// === case: type_shadowing_collections_empty_map_not_reported_parameter_named_map ===
// imports: java.util.Collections
class InputSpecificApiTypeShadowingCollectionsEmptyMapNotReportedParameterNamedMapSliceViolation {
	Object empty(Object Map) {
		return Collections.emptyMap();
	}
}
// === end ===

// === case: type_shadowing_collections_empty_map_not_reported_type_parameter_named_map ===
// imports: java.util.Collections
class InputSpecificApiTypeShadowingCollectionsEmptyMapNotReportedTypeParameterNamedMapSliceViolation {
	<Map> Object empty() {
		return Collections.emptyMap();
	}
}
// === end ===

// === case: type_shadowing_collections_empty_set_not_reported_nested_set_class ===
// imports: java.util.Collections
class InputSpecificApiTypeShadowingCollectionsEmptySetNotReportedNestedSetClassSliceViolation {
	static class Set {
	}

	Object empty() {
		return Collections.emptySet();
	}
}
// === end ===

// === case: type_shadowing_collections_empty_set_not_reported_parameter_named_set ===
// imports: java.util.Collections
class InputSpecificApiTypeShadowingCollectionsEmptySetNotReportedParameterNamedSetSliceViolation {
	Object empty(Object Set) {
		return Collections.emptySet();
	}
}
// === end ===

// === case: type_shadowing_collections_empty_set_not_reported_type_parameter_named_set ===
// imports: java.util.Collections
class InputSpecificApiTypeShadowingCollectionsEmptySetNotReportedTypeParameterNamedSetSliceViolation {
	<Set> Object empty() {
		return Collections.emptySet();
	}
}
// === end ===

// === case: type_shadowing_collections_sort_beside_a_type_not_named_collections ===
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiTypeShadowingCollectionsSortBesideATypeNotNamedCollectionsSliceViolation {
	static class Sorter {
		static void sort(List<String> list) {
		}
	}

	void order(List<String> names) {
		names.sort(null);
	}
}
// === end ===

// === case: type_shadowing_collections_sort_collections_declared_in_a_sibling_class ===
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiTypeShadowingCollectionsSortCollectionsDeclaredInASiblingClassSliceViolation {
	static class Holder {
		void order(List<String> names) {
			names.sort(null);
		}
	}

	static class Other {
		static class Collections {
		}
	}
}
// === end ===

// === case: type_shadowing_collections_sort_in_a_class_with_an_unreadable_supertype ===
// imports: com.nonexistent.Base
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiTypeShadowingCollectionsSortInAClassWithAnUnreadableSupertypeSliceViolation extends Base {
	void order(List<String> names) {
		names.sort(null);
	}
}
// === end ===

// === case: type_shadowing_collections_sort_not_reported_nested_collections_class ===
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiTypeShadowingCollectionsSortNotReportedNestedCollectionsClassSliceViolation {
	static class Collections {
		static void sort(List<String> list) {
		}
	}

	void order(List<String> names) {
		Collections.sort(names);
	}
}
// === end ===

// === case: type_shadowing_collections_unmodifiable_list_beside_a_type_not_named_collections ===
// imports: java.util.Arrays
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiTypeShadowingCollectionsUnmodifiableListBesideATypeNotNamedCollectionsSliceViolation {
	static class Wrapper {
		static <T> List<T> unmodifiableList(List<T> list) {
			return list;
		}
	}

	List<String> names() {
		return List.of("a", "b");
	}
}
// === end ===

// === case: type_shadowing_collections_unmodifiable_list_collections_declared_in_a_sibling_class ===
// imports: java.util.Arrays
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiTypeShadowingCollectionsUnmodifiableListCollectionsDeclaredInASiblingClassSliceViolation {
	static class Holder {
		List<String> names() {
			return List.of("a", "b");
		}
	}

	static class Other {
		static class Collections {
		}
	}
}
// === end ===

// === case: type_shadowing_collections_unmodifiable_list_in_a_class_with_an_unreadable_supertype ===
// imports: com.nonexistent.Base
// imports: java.util.Arrays
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiTypeShadowingCollectionsUnmodifiableListInAClassWithAnUnreadableSupertypeSliceViolation extends Base {
	List<String> names() {
		return List.of("a", "b");
	}
}
// === end ===

// === case: type_shadowing_collections_unmodifiable_list_nested_arrays_class ===
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiTypeShadowingCollectionsUnmodifiableListNestedArraysClassSliceViolation {
	static class Arrays {
		static List<String> asList(String... items) {
			return null;
		}
	}

	List<String> names() {
		return List.copyOf(Arrays.asList("a", "b"));
	}
}
// === end ===

// === case: type_shadowing_collections_unmodifiable_list_nested_collections_class ===
// imports: java.util.Arrays
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiTypeShadowingCollectionsUnmodifiableListNestedCollectionsClassSliceViolation {
	static class Collections {
		static <T> List<T> unmodifiableList(List<T> list) {
			return list;
		}
	}

	List<String> names() {
		return Collections.unmodifiableList(List.of("a", "b"));
	}
}
// === end ===

// === case: type_shadowing_equals_empty_local_class_named_string_in_another_method ===
class InputPreferSpecificApiTypeShadowingEqualsEmptyLocalClassNamedStringInAnotherMethodSliceViolation {
	void declares() {
		class String {
		}

		System.out.println(new String());
	}

	boolean m(String s) {
		return s.isEmpty();
	}
}
// === end ===

// === case: type_shadowing_equals_empty_not_reported_local_class_named_string ===
class InputPreferSpecificApiTypeShadowingEqualsEmptyNotReportedLocalClassNamedStringSliceViolation {
	boolean m() {
		class String {
		}

		final var s = new String();
		return s.equals("");
	}
}
// === end ===

// === case: type_shadowing_equals_empty_string_inherited_method_of_a_parameterized_inner_supertype ===
class InputSpecificApiTypeShadowingEqualsEmptyStringInheritedMethodOfAParameterizedInnerSupertypeSliceViolation {
	static class Outer<T> {
		class Inner {
			String name() {
				return "n";
			}
		}
	}

	static class Sub extends Outer<Object>.Inner {
		Sub(Outer<Object> outer) {
			outer.super();
		}

		boolean empty() {
			return name().isEmpty();
		}
	}
}
// === end ===

// === case: type_shadowing_equals_empty_string_not_reported_record_accessor_typed_by_a_nested_string ===
class InputSpecificApiTypeShadowingEqualsEmptyStringNotReportedRecordAccessorTypedByANestedStringSliceViolation {
	record Entry(String text) {
		static class String {
		}
	}

	boolean empty(Entry entry) {
		return entry.text().equals("");
	}
}
// === end ===

// === case: type_shadowing_equals_empty_string_not_reported_record_component_of_a_record_implementing_an_unreadable_interface ===
// imports: com.nonexistent.Named
record InputSpecificApiTypeShadowingEqualsEmptyStringNotReportedRecordComponentOfARecordImplementingAnUnreadableInterfaceSliceViolation(String text) implements Named {
	boolean empty() {
		return text.equals("");
	}
}
// === end ===

// === case: type_shadowing_equals_empty_string_not_reported_record_component_typed_by_a_nested_string ===
record InputSpecificApiTypeShadowingEqualsEmptyStringNotReportedRecordComponentTypedByANestedStringSliceViolation(String text) {
	static class String {
	}

	boolean empty() {
		return text.equals("");
	}
}
// === end ===

// === case: type_shadowing_equals_empty_string_not_reported_type_variable_return_of_a_classpath_parameterized_inner_supertype ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathGenericOuter
class InputSpecificApiTypeShadowingEqualsEmptyStringNotReportedTypeVariableReturnOfAClasspathParameterizedInnerSupertypeSliceViolation extends ClasspathGenericOuter<String>.Inner {
	InputSpecificApiTypeShadowingEqualsEmptyStringNotReportedTypeVariableReturnOfAClasspathParameterizedInnerSupertypeSliceViolation(ClasspathGenericOuter<String> outer) {
		outer.super();
	}

	boolean empty() {
		return value().equals("");
	}
}
// === end ===

// === case: type_shadowing_equals_empty_string_not_reported_type_variable_return_of_a_parameterized_inner_supertype ===
class InputSpecificApiTypeShadowingEqualsEmptyStringNotReportedTypeVariableReturnOfAParameterizedInnerSupertypeSliceViolation {
	static class Outer<T> {
		class Inner {
			T value() {
				return null;
			}
		}
	}

	static class Sub extends Outer<String>.Inner {
		Sub(Outer<String> outer) {
			outer.super();
		}

		boolean empty() {
			return value().equals("");
		}
	}
}
// === end ===

// === case: type_shadowing_equals_empty_string_outer_field_read_in_a_parameterized_inner_supertype_subclass ===
class InputSpecificApiTypeShadowingEqualsEmptyStringOuterFieldReadInAParameterizedInnerSupertypeSubclassSliceViolation {
	static class Outer<T> {
		class Inner {
		}
	}

	class Sub extends Outer<Object>.Inner {
		Sub(Outer<Object> outer) {
			outer.super();
		}

		boolean empty() {
			return text.isEmpty();
		}
	}

	final String text = "t";
}
// === end ===

// === case: type_shadowing_equals_empty_string_record_accessor_beside_a_type_not_named_string ===
class InputSpecificApiTypeShadowingEqualsEmptyStringRecordAccessorBesideATypeNotNamedStringSliceViolation {
	record Entry(String text) {
		static class Text {
		}
	}

	boolean empty(Entry entry) {
		return entry.text().isEmpty();
	}
}
// === end ===

// === case: type_shadowing_equals_empty_string_record_component_beside_a_type_not_named_string ===
record InputSpecificApiTypeShadowingEqualsEmptyStringRecordComponentBesideATypeNotNamedStringSliceViolation(String text) {
	static class Text {
	}

	boolean empty() {
		return text.isEmpty();
	}
}
// === end ===

// === case: type_shadowing_get_zero_beside_a_type_not_named_list ===
// imports: java.util.List
class InputSpecificApiTypeShadowingGetZeroBesideATypeNotNamedListSliceViolation {
	static class Grid {
		int get(int index) {
			return index;
		}
	}

	String first(List<String> items) {
		return items.getFirst();
	}
}
// === end ===

// === case: type_shadowing_get_zero_in_a_class_with_an_unreadable_supertype ===
// imports: com.nonexistent.Base
// imports: java.util.List
class InputSpecificApiTypeShadowingGetZeroInAClassWithAnUnreadableSupertypeSliceViolation extends Base {
	String first(List<String> items) {
		return items.getFirst();
	}
}
// === end ===

// === case: type_shadowing_get_zero_list_declared_in_a_sibling_class ===
// imports: java.util.List
class InputSpecificApiTypeShadowingGetZeroListDeclaredInASiblingClassSliceViolation {
	static class Holder {
		String first(List<String> items) {
			return items.getFirst();
		}
	}

	static class Other {
		static class List {
		}
	}
}
// === end ===

// === case: type_shadowing_get_zero_local_list_class_declared_after_the_call ===
// imports: java.util.List
class InputSpecificApiTypeShadowingGetZeroLocalListClassDeclaredAfterTheCallSliceViolation {
	String first(List<String> items) {
		final var head = items.getFirst();
		class List {
		}

		return head;
	}
}
// === end ===

// === case: type_shadowing_get_zero_not_reported_local_list_class ===
// imports: java.util.List
class InputSpecificApiTypeShadowingGetZeroNotReportedLocalListClassSliceViolation {
	int first() {
		class List {
			int get(int index) {
				return index;
			}
		}

		final var items = new List();
		return items.get(0);
	}
}
// === end ===

// === case: type_shadowing_get_zero_not_reported_nested_list_class ===
// imports: java.util.List
class InputSpecificApiTypeShadowingGetZeroNotReportedNestedListClassSliceViolation {
	static class List {
		int get(int index) {
			return index;
		}
	}

	int first(List items) {
		return items.get(0);
	}
}
// === end ===

// === case: type_shadowing_get_zero_not_reported_type_parameter_named_list ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputSpecificApiTypeShadowingGetZeroNotReportedTypeParameterNamedListSliceViolation {
	<List extends ArrayList<String>> String first(List items) {
		return items.get(0);
	}
}
// === end ===

// === case: type_shadowing_index_of_char_beside_a_type_not_named_string ===
class InputSpecificApiTypeShadowingIndexOfCharBesideATypeNotNamedStringSliceViolation {
	static class Text {
		int indexOf(CharSequence text) {
			return 0;
		}
	}

	int find(String text) {
		return text.indexOf('x');
	}
}
// === end ===

// === case: type_shadowing_index_of_char_not_reported_nested_string_class ===
class InputSpecificApiTypeShadowingIndexOfCharNotReportedNestedStringClassSliceViolation {
	static class String {
		int indexOf(CharSequence text) {
			return 0;
		}
	}

	int find(String text) {
		return text.indexOf("x");
	}
}
// === end ===

// === case: type_shadowing_index_of_contains_beside_a_type_not_named_string ===
// skip-reason: cannot rewrite: unrecognized API pattern
class InputSpecificApiTypeShadowingIndexOfContainsBesideATypeNotNamedStringSliceViolation {
	static class Text {
		int indexOf(CharSequence text) {
			return text.length();
		}
	}

	boolean has(String text) {
		return text.indexOf("xy") != -1;
	}
}
// === end ===

// === case: type_shadowing_index_of_contains_not_reported_nested_string_class ===
class InputSpecificApiTypeShadowingIndexOfContainsNotReportedNestedStringClassSliceViolation {
	static class String {
		int indexOf(CharSequence text) {
			return text.length();
		}
	}

	boolean has(String text) {
		return text.indexOf("xy") != -1;
	}
}
// === end ===

// === case: type_shadowing_index_of_contains_string_declared_in_a_sibling_class ===
// skip-reason: cannot rewrite: unrecognized API pattern
class InputSpecificApiTypeShadowingIndexOfContainsStringDeclaredInASiblingClassSliceViolation {
	static class Holder {
		boolean has(String text) {
			return text.indexOf("xy") != -1;
		}
	}

	static class Other {
		static class String {
		}
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_beside_a_type_not_named_string ===
class InputSpecificApiTypeShadowingLengthEqualsZeroBesideATypeNotNamedStringSliceViolation {
	static class Text {
		int length() {
			return 0;
		}
	}

	boolean empty(String text) {
		return text.isEmpty();
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_in_a_class_extending_a_parameterized_inner_of_an_unreadable_class ===
// imports: com.nonexistent.Outer
class InputSpecificApiTypeShadowingLengthEqualsZeroInAClassExtendingAParameterizedInnerOfAnUnreadableClassSliceViolation extends Outer<Object>.Inner {
	InputSpecificApiTypeShadowingLengthEqualsZeroInAClassExtendingAParameterizedInnerOfAnUnreadableClassSliceViolation(Outer<Object> outer) {
		outer.super();
	}

	boolean empty(String text) {
		return text.isEmpty();
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_in_a_class_with_a_readable_supertype_without_the_member ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathPlainField
class InputSpecificApiTypeShadowingLengthEqualsZeroInAClassWithAReadableSupertypeWithoutTheMemberSliceViolation extends ClasspathPlainField {
	boolean empty(String text) {
		return text.isEmpty();
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_in_a_class_with_an_unreadable_supertype ===
// imports: com.nonexistent.Base
class InputSpecificApiTypeShadowingLengthEqualsZeroInAClassWithAnUnreadableSupertypeSliceViolation extends Base {
	boolean empty(String text) {
		return text.isEmpty();
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_in_a_nested_class_of_a_class_with_an_unreadable_supertype ===
// imports: com.nonexistent.Base
class InputSpecificApiTypeShadowingLengthEqualsZeroInANestedClassOfAClassWithAnUnreadableSupertypeSliceViolation extends Base {
	static class Inner {
		boolean empty(String text) {
			return text.isEmpty();
		}
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_in_an_anonymous_class_inside_a_class_with_an_unreadable_supertype ===
// imports: com.nonexistent.Base
class InputSpecificApiTypeShadowingLengthEqualsZeroInAnAnonymousClassInsideAClassWithAnUnreadableSupertypeSliceViolation extends Base {
	final Object helper = new Object() {
		boolean empty(String text) {
			return text.isEmpty();
		}
	};
}
// === end ===

// === case: type_shadowing_length_equals_zero_in_an_anonymous_class_of_an_unreadable_type ===
// imports: com.nonexistent.Base
class InputSpecificApiTypeShadowingLengthEqualsZeroInAnAnonymousClassOfAnUnreadableTypeSliceViolation {
	Object make() {
		return new Base() {
			boolean empty(String text) {
				return text.isEmpty();
			}
		};
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_not_reported_annotated_record_component_typed_by_a_nested_string ===
record InputSpecificApiTypeShadowingLengthEqualsZeroNotReportedAnnotatedRecordComponentTypedByANestedStringSliceViolation(@Deprecated String text) {
	static class String {
		int length() {
			return 0;
		}
	}

	boolean empty() {
		return text.length() == 0;
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_not_reported_classpath_parameterized_inner_supertype_declares_string ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathGenericInnerMembers
class InputSpecificApiTypeShadowingLengthEqualsZeroNotReportedClasspathParameterizedInnerSupertypeDeclaresStringSliceViolation extends ClasspathGenericInnerMembers<Object>.StringInner {
	InputSpecificApiTypeShadowingLengthEqualsZeroNotReportedClasspathParameterizedInnerSupertypeDeclaresStringSliceViolation(ClasspathGenericInnerMembers<Object> outer) {
		outer.super();
	}

	boolean empty(String text) {
		return text.length() == 0;
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_not_reported_classpath_supertype_declares_the_member ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathJdkNamedMembers
class InputSpecificApiTypeShadowingLengthEqualsZeroNotReportedClasspathSupertypeDeclaresTheMemberSliceViolation extends ClasspathJdkNamedMembers.StringHolder {
	boolean empty(String text) {
		return text.length() == 0;
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_not_reported_component_of_a_generic_record_typed_by_a_nested_string ===
record InputSpecificApiTypeShadowingLengthEqualsZeroNotReportedComponentOfAGenericRecordTypedByANestedStringSliceViolation<T>(String text, T extra) {
	static class String {
		int length() {
			return 0;
		}
	}

	boolean empty() {
		return text.length() == 0;
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_not_reported_component_of_a_local_record_typed_by_its_nested_string ===
class InputSpecificApiTypeShadowingLengthEqualsZeroNotReportedComponentOfALocalRecordTypedByItsNestedStringSliceViolation {
	boolean m() {
		record Entry(String text) {
			static class String {
				int length() {
					return 0;
				}
			}

			boolean empty() {
				return text.length() == 0;
			}
		}

		return new Entry(null).empty();
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_not_reported_component_of_a_nested_record_typed_by_its_nested_string ===
class InputSpecificApiTypeShadowingLengthEqualsZeroNotReportedComponentOfANestedRecordTypedByItsNestedStringSliceViolation {
	record Entry(String text) {
		static class String {
			int length() {
				return 0;
			}
		}

		boolean empty() {
			return text.length() == 0;
		}
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_not_reported_field_typed_by_a_private_member_of_a_same_file_supertype ===
class InputSpecificApiTypeShadowingLengthEqualsZeroNotReportedFieldTypedByAPrivateMemberOfASameFileSupertypeSliceViolation {
	static class Base {
		private static class String {
			int length() {
				return 0;
			}
		}

		final String text = new String();
	}

	static class Sub extends Base {
		boolean empty() {
			return text.length() == 0;
		}
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_not_reported_inherited_field_typed_in_an_outer_class_declaring_string ===
class InputSpecificApiTypeShadowingLengthEqualsZeroNotReportedInheritedFieldTypedInAnOuterClassDeclaringStringSliceViolation {
	static class Outer {
		static class Base {
			final String text = new String();
		}

		static class String {
			int length() {
				return 0;
			}
		}
	}

	static class Sub extends Outer.Base {
		boolean empty() {
			return text.length() == 0;
		}
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_not_reported_inner_of_a_parameterized_static_member_declares_string ===
class InputSpecificApiTypeShadowingLengthEqualsZeroNotReportedInnerOfAParameterizedStaticMemberDeclaresStringSliceViolation {
	static class Outer {
		static class Mid<B> {
			class Inner {
				static class String {
					int length() {
						return 0;
					}
				}
			}
		}
	}

	static class Sub extends Outer.Mid<Object>.Inner {
		Sub(Outer.Mid<Object> mid) {
			mid.super();
		}

		boolean empty(String text) {
			return text.length() == 0;
		}
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_not_reported_inner_supertype_named_simply_in_a_subclass_of_the_generic_class ===
class InputSpecificApiTypeShadowingLengthEqualsZeroNotReportedInnerSupertypeNamedSimplyInASubclassOfTheGenericClassSliceViolation {
	static class Host extends Outer<Object> {
		class Sub extends Inner {
			boolean empty(String text) {
				return text.length() == 0;
			}
		}
	}

	static class Outer<T> {
		class Inner {
			static class String {
				int length() {
					return 0;
				}
			}
		}
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_not_reported_nested_string_class ===
class InputSpecificApiTypeShadowingLengthEqualsZeroNotReportedNestedStringClassSliceViolation {
	static class String {
		int length() {
			return 0;
		}
	}

	boolean empty(String text) {
		return text.length() == 0;
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_not_reported_parameterized_inner_supertype_declares_string ===
class InputSpecificApiTypeShadowingLengthEqualsZeroNotReportedParameterizedInnerSupertypeDeclaresStringSliceViolation {
	static class Outer<T> {
		class Inner {
			static class String {
				int length() {
					return 0;
				}
			}
		}
	}

	static class Sub extends Outer<Object>.Inner {
		Sub(Outer<Object> outer) {
			outer.super();
		}

		boolean empty(String text) {
			return text.length() == 0;
		}
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_not_reported_parameterized_inner_two_levels_deep_declares_string ===
class InputSpecificApiTypeShadowingLengthEqualsZeroNotReportedParameterizedInnerTwoLevelsDeepDeclaresStringSliceViolation {
	static class Outer<A> {
		class Mid<B> {
			class Inner {
				static class String {
					int length() {
						return 0;
					}
				}
			}
		}
	}

	static class Sub extends Outer<Object>.Mid<Object>.Inner {
		Sub(Outer<Object>.Mid<Object> mid) {
			mid.super();
		}

		boolean empty(String text) {
			return text.length() == 0;
		}
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_not_reported_raw_inner_supertype_of_a_generic_class_declares_string ===
class InputSpecificApiTypeShadowingLengthEqualsZeroNotReportedRawInnerSupertypeOfAGenericClassDeclaresStringSliceViolation {
	static class Outer<T> {
		class Inner {
			static class String {
				int length() {
					return 0;
				}
			}
		}
	}

	static class Sub extends Outer.Inner {
		Sub(Outer<?> outer) {
			outer.super();
		}

		boolean empty(String text) {
			return text.length() == 0;
		}
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_not_reported_record_component_read_in_a_compact_constructor ===
record InputSpecificApiTypeShadowingLengthEqualsZeroNotReportedRecordComponentReadInACompactConstructorSliceViolation(String text) {
	static class String {
		int length() {
			return 0;
		}
	}

	InputSpecificApiTypeShadowingLengthEqualsZeroNotReportedRecordComponentReadInACompactConstructorSliceViolation {
		if (text.length() == 0)
			throw new IllegalArgumentException();
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_not_reported_record_component_typed_by_a_nested_string ===
record InputSpecificApiTypeShadowingLengthEqualsZeroNotReportedRecordComponentTypedByANestedStringSliceViolation(String text) {
	static class String {
		int length() {
			return 0;
		}
	}

	boolean empty() {
		return text.length() == 0;
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_not_reported_record_component_typed_by_a_string_a_classpath_interface_declares ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathStringMemberInterface
record InputSpecificApiTypeShadowingLengthEqualsZeroNotReportedRecordComponentTypedByAStringAClasspathInterfaceDeclaresSliceViolation(String text) implements ClasspathStringMemberInterface {
	boolean empty() {
		return text.length() == 0;
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_not_reported_record_component_typed_by_a_string_a_same_file_interface_declares ===
class InputSpecificApiTypeShadowingLengthEqualsZeroNotReportedRecordComponentTypedByAStringASameFileInterfaceDeclaresSliceViolation {
	interface Named {
		class String {
			int length() {
				return 0;
			}
		}
	}

	record Entry(String text) implements Named {
		boolean empty() {
			return text.length() == 0;
		}
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_not_reported_second_record_component_typed_by_a_nested_string ===
record InputSpecificApiTypeShadowingLengthEqualsZeroNotReportedSecondRecordComponentTypedByANestedStringSliceViolation(int count, String text) {
	static class String {
		int length() {
			return 0;
		}
	}

	boolean empty() {
		return text.length() == 0;
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_not_reported_this_inherited_field_typed_in_an_outer_class_declaring_string ===
class InputSpecificApiTypeShadowingLengthEqualsZeroNotReportedThisInheritedFieldTypedInAnOuterClassDeclaringStringSliceViolation {
	static class Outer {
		static class Base {
			final String text = new String();
		}

		static class String {
			int length() {
				return 0;
			}
		}
	}

	static class Sub extends Outer.Base {
		boolean empty(Object text) {
			return this.text.length() == 0;
		}
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_not_reported_this_record_component_read_beside_a_parameter ===
record InputSpecificApiTypeShadowingLengthEqualsZeroNotReportedThisRecordComponentReadBesideAParameterSliceViolation(String text) {
	static class String {
		int length() {
			return 0;
		}
	}

	boolean empty(Object text) {
		return this.text.length() == 0;
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_not_reported_type_parameter_named_string ===
class InputSpecificApiTypeShadowingLengthEqualsZeroNotReportedTypeParameterNamedStringSliceViolation {
	<String extends CharSequence> boolean empty(String text) {
		return text.length() == 0;
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_not_reported_var_copy_of_a_record_component_typed_by_a_nested_string ===
record InputSpecificApiTypeShadowingLengthEqualsZeroNotReportedVarCopyOfARecordComponentTypedByANestedStringSliceViolation(String text) {
	static class String {
		int length() {
			return 0;
		}
	}

	boolean empty() {
		final var copy = text;
		return copy.length() == 0;
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_not_reported_var_copy_of_an_inherited_field_typed_in_an_outer_class_declaring_string ===
class InputSpecificApiTypeShadowingLengthEqualsZeroNotReportedVarCopyOfAnInheritedFieldTypedInAnOuterClassDeclaringStringSliceViolation {
	static class Outer {
		static class Base {
			final String text = new String();
		}

		static class String {
			int length() {
				return 0;
			}
		}
	}

	static class Sub extends Outer.Base {
		boolean empty() {
			final var copy = text;
			return copy.length() == 0;
		}
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_outer_field_read_in_an_inner_class_declaring_string ===
class InputSpecificApiTypeShadowingLengthEqualsZeroOuterFieldReadInAnInnerClassDeclaringStringSliceViolation {
	class Inner {
		class String {
		}

		boolean empty() {
			return text.isEmpty();
		}
	}

	final String text = "t";
}
// === end ===

// === case: type_shadowing_length_equals_zero_parameterized_inner_supertype_beside_a_type_not_named_string ===
class InputSpecificApiTypeShadowingLengthEqualsZeroParameterizedInnerSupertypeBesideATypeNotNamedStringSliceViolation {
	static class Outer<T> {
		class Inner {
			static class Text {
			}
		}
	}

	static class Sub extends Outer<Object>.Inner {
		Sub(Outer<Object> outer) {
			outer.super();
		}

		boolean empty(String text) {
			return text.isEmpty();
		}
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_parameterized_inner_supertype_whose_outer_class_declares_string ===
class InputSpecificApiTypeShadowingLengthEqualsZeroParameterizedInnerSupertypeWhoseOuterClassDeclaresStringSliceViolation {
	static class Outer<T> {
		class Inner {
		}

		static class String {
			int length() {
				return 0;
			}
		}
	}

	static class Sub extends Outer<Object>.Inner {
		Sub(Outer<Object> outer) {
			outer.super();
		}

		boolean empty(String text) {
			return text.isEmpty();
		}
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_record_component_beside_a_type_not_named_string ===
record InputSpecificApiTypeShadowingLengthEqualsZeroRecordComponentBesideATypeNotNamedStringSliceViolation(String text) {
	static class Text {
	}

	boolean empty() {
		return text.isEmpty();
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_record_component_implementing_an_interface_without_the_member ===
class InputSpecificApiTypeShadowingLengthEqualsZeroRecordComponentImplementingAnInterfaceWithoutTheMemberSliceViolation {
	interface Named {
	}

	record Entry(String text) implements Named {
		boolean empty() {
			return text.isEmpty();
		}
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_record_component_local_string_class_in_a_method ===
record InputSpecificApiTypeShadowingLengthEqualsZeroRecordComponentLocalStringClassInAMethodSliceViolation(String text) {
	boolean empty() {
		class String {
		}

		return text.isEmpty();
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_record_component_of_a_record_implementing_an_unreadable_interface ===
// imports: com.nonexistent.Named
record InputSpecificApiTypeShadowingLengthEqualsZeroRecordComponentOfARecordImplementingAnUnreadableInterfaceSliceViolation(String text) implements Named {
	boolean empty() {
		return text.isEmpty();
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_record_component_string_declared_in_a_member_of_the_record ===
record InputSpecificApiTypeShadowingLengthEqualsZeroRecordComponentStringDeclaredInAMemberOfTheRecordSliceViolation(String text) {
	static class Holder {
		static class String {
		}
	}

	boolean empty() {
		return text.isEmpty();
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_record_component_written_qualified_beside_a_nested_string ===
record InputSpecificApiTypeShadowingLengthEqualsZeroRecordComponentWrittenQualifiedBesideANestedStringSliceViolation(java.lang.String text) {
	static class String {
		int length() {
			return 0;
		}
	}

	boolean empty() {
		return text.isEmpty();
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_second_var_copy_of_an_outer_field_read_in_an_inner_class_declaring_string ===
class InputSpecificApiTypeShadowingLengthEqualsZeroSecondVarCopyOfAnOuterFieldReadInAnInnerClassDeclaringStringSliceViolation {
	class Inner {
		class String {
		}

		boolean empty() {
			final var first = text;
			final var second = first;
			return second.isEmpty();
		}
	}

	final String text = "t";
}
// === end ===

// === case: type_shadowing_length_equals_zero_string_declared_in_a_sibling_class ===
class InputSpecificApiTypeShadowingLengthEqualsZeroStringDeclaredInASiblingClassSliceViolation {
	static class Holder {
		boolean empty(String text) {
			return text.isEmpty();
		}
	}

	static class Other {
		static class String {
		}
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_this_field_read_after_a_local_string_class ===
class InputSpecificApiTypeShadowingLengthEqualsZeroThisFieldReadAfterALocalStringClassSliceViolation {
	final String text = "t";

	boolean empty(Object text) {
		class String {
		}

		return this.text.isEmpty();
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_var_copy_of_a_pattern_variable_read_after_a_local_string_class ===
class InputSpecificApiTypeShadowingLengthEqualsZeroVarCopyOfAPatternVariableReadAfterALocalStringClassSliceViolation {
	boolean empty(Object value) {
		if (value instanceof String text) {
			class String {
			}

			final var copy = text;
			return copy.isEmpty();
		}
		return false;
	}
}
// === end ===

// === case: type_shadowing_length_equals_zero_var_copy_of_an_outer_field_read_in_an_inner_class_declaring_string ===
class InputSpecificApiTypeShadowingLengthEqualsZeroVarCopyOfAnOuterFieldReadInAnInnerClassDeclaringStringSliceViolation {
	class Inner {
		class String {
		}

		boolean empty() {
			final var copy = text;
			return copy.isEmpty();
		}
	}

	final String text = "t";
}
// === end ===

// === case: type_shadowing_remove_zero_beside_a_type_not_named_list ===
// imports: java.util.List
class InputSpecificApiTypeShadowingRemoveZeroBesideATypeNotNamedListSliceViolation {
	static class Grid {
		int remove(int index) {
			return index;
		}
	}

	void drop(List<String> items) {
		items.removeFirst();
	}
}
// === end ===

// === case: type_shadowing_remove_zero_not_reported_nested_list_class ===
class InputSpecificApiTypeShadowingRemoveZeroNotReportedNestedListClassSliceViolation {
	static class List {
		int remove(int index) {
			return index;
		}
	}

	void drop(List items) {
		items.remove(0);
	}
}
// === end ===

// === case: type_shadowing_string_format_beside_a_type_not_named_string ===
class InputSpecificApiTypeShadowingStringFormatBesideATypeNotNamedStringSliceViolation {
	static class Text {
		static CharSequence format(CharSequence pattern, Object... args) {
			return pattern;
		}
	}

	Object text(Object value) {
		return "a %s".formatted(value);
	}
}
// === end ===

// === case: type_shadowing_string_format_in_a_class_with_an_unreadable_supertype ===
// imports: com.nonexistent.Base
class InputSpecificApiTypeShadowingStringFormatInAClassWithAnUnreadableSupertypeSliceViolation extends Base {
	Object text(Object value) {
		return "a %s".formatted(value);
	}
}
// === end ===

// === case: type_shadowing_string_format_local_string_class_declared_after_the_call ===
class InputSpecificApiTypeShadowingStringFormatLocalStringClassDeclaredAfterTheCallSliceViolation {
	Object text(Object value) {
		final var text = "a %s".formatted(value);
		class String {
		}

		return text;
	}
}
// === end ===

// === case: type_shadowing_string_format_local_string_class_in_another_method ===
class InputSpecificApiTypeShadowingStringFormatLocalStringClassInAnotherMethodSliceViolation {
	void other() {
		class String {
		}
	}

	Object text(Object value) {
		return "a %s".formatted(value);
	}
}
// === end ===

// === case: type_shadowing_string_format_not_reported_local_string_class ===
class InputSpecificApiTypeShadowingStringFormatNotReportedLocalStringClassSliceViolation {
	Object text(Object value) {
		class String {
			static CharSequence format(CharSequence pattern, Object... args) {
				return pattern;
			}
		}

		return String.format("a %s", value);
	}
}
// === end ===

// === case: type_shadowing_string_format_not_reported_nested_string_class ===
class InputSpecificApiTypeShadowingStringFormatNotReportedNestedStringClassSliceViolation {
	static class String {
		static CharSequence format(CharSequence pattern, Object... args) {
			return pattern;
		}
	}

	Object text(Object value) {
		return String.format("a %s", value);
	}
}
// === end ===

// === case: type_shadowing_string_format_not_reported_variable_named_string ===
class InputSpecificApiTypeShadowingStringFormatNotReportedVariableNamedStringSliceViolation {
	static class Helper {
		CharSequence format(CharSequence pattern, Object... args) {
			return pattern;
		}
	}

	Object text(Helper String, Object value) {
		return String.format("a %s", value);
	}
}
// === end ===

// === case: type_shadowing_string_format_string_declared_in_a_sibling_class ===
class InputSpecificApiTypeShadowingStringFormatStringDeclaredInASiblingClassSliceViolation {
	static class Holder {
		Object text(Object value) {
			return "a %s".formatted(value);
		}
	}

	static class Other {
		static class String {
		}
	}
}
// === end ===

// === case: unicode_escape ===
class InputSpecificApiIndexOfCharUnicodeEscapeSliceViolation {
	void unicodeEscape(String s) {
		final var i = s.indexOf('é');
		System.out.println(i);
	}
}
// === end ===

// === case: unmodifiable_as_list ===
// imports: java.util.Arrays
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiCopyOfUnmodifiableAsListSliceViolation {
	void unmodifiableAsList() {
		final var list = List.of("a", "b");
	}
}
// === end ===

// === case: unmodifiable_as_list_block_comment ===
// imports: java.util.Arrays
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiCopyOfUnmodifiableAsListBlockCommentSliceViolation {
	void unmodifiableAsListBlockComment() {
		final var list = List.of("a" /* ) */, "b");
	}
}
// === end ===

// === case: unmodifiable_as_list_nested_call ===
// imports: java.util.Arrays
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiCopyOfUnmodifiableAsListNestedCallSliceViolation {
	void unmodifiableAsListNestedCall() {
		final var list = List.of(String.valueOf(1), String.valueOf(2));
	}
}
// === end ===

// === case: unmodifiable_as_list_paren_in_char ===
// imports: java.util.Arrays
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiCopyOfUnmodifiableAsListParenInCharSliceViolation {
	void unmodifiableAsListParenInChar() {
		final var list = List.of(')', '(');
	}
}
// === end ===

// === case: unmodifiable_as_list_paren_in_string ===
// imports: java.util.Arrays
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiCopyOfUnmodifiableAsListParenInStringSliceViolation {
	void unmodifiableAsListParenInString() {
		final var list = List.of("(", ")");
	}
}
// === end ===

// === case: unmodifiable_as_list_plain_chars ===
// imports: java.util.Arrays
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiCopyOfUnmodifiableAsListPlainCharsSliceViolation {
	void unmodifiableAsListPlainChars() {
		final var list = List.of('a', 'b');
	}
}
// === end ===

// === case: unmodifiable_list ===
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiCopyOfUnmodifiableListSliceViolation {
	void unmodifiableList(List<String> list) {
		final var result = List.copyOf(list);
	}
}
// === end ===

// === case: unmodifiable_map ===
// imports: java.util.Collections
// imports: java.util.Map
class InputSpecificApiCopyOfUnmodifiableMapSliceViolation {
	void unmodifiableMap(Map<String, String> map) {
		final var result = Map.copyOf(map);
	}
}
// === end ===

// === case: unmodifiable_set ===
// imports: java.util.Collections
// imports: java.util.Set
class InputSpecificApiCopyOfUnmodifiableSetSliceViolation {
	void unmodifiableSet(Set<String> set) {
		final var result = Set.copyOf(set);
	}
}
// === end ===

// === case: unresolvable_resource_receiver_index_of_not_reported ===
class InputSpecificApiIndexOfUnresolvableResourceReceiverIndexOfNotReportedSliceViolation {
	static class Buffer implements AutoCloseable {
		@Override
		public void close() {
		}

		int indexOf(String text) {
			return text.length();
		}
	}

	static class Left extends Buffer {
	}

	static class Right extends Buffer {
	}

	void unresolvableResourceReceiverIndexOf(boolean flag) {
		try (var buffer = flag ? new Left() : new Right()) {
			if (buffer.indexOf("xy") >= 0)
				System.out.println("found");
		}
	}
}
// === end ===

// === case: values_contains ===
// imports: java.util.Map
class InputSpecificApiMapChainValuesContainsSliceViolation {
	void valuesContains(Map<String, String> map) {
		if (map.containsValue("value"))
			System.out.println("found");
	}
}
// === end ===

// === case: values_contains_pattern_in_string_not_anchored ===
// imports: java.util.Map
class InputSpecificApiMapChainValuesContainsPatternInStringNotAnchoredSliceViolation {
	void m(Map<String, String> map) {
		if (".values().contains(".isEmpty() || map.containsValue("value"))
			System.out.println("x");
	}
}
// === end ===

// === case: var_alias_of_a_list_parameter ===
// imports: java.util.List
class InputSpecificApiVarAliasOfAListParameterSliceViolation {
	int m(List<String> names) {
		final var copy = names;
		if (copy.isEmpty())
			return 0;

		System.out.println(copy.removeFirst());
		return copy.getFirst().length();
	}
}
// === end ===

// === case: var_alias_of_a_pattern_variable ===
class InputSpecificApiVarAliasOfAPatternVariableSliceViolation {
	void m(Object o) {
		if (o instanceof String s) {
			final var copy = s;
			System.out.println(copy.isEmpty());
		}
	}
}
// === end ===

// === case: var_alias_of_a_string_parameter_index_of ===
class InputSpecificApiVarAliasOfAStringParameterIndexOfSliceViolation {
	int m(String text) {
		final var str = text;
		return str.indexOf('x');
	}
}
// === end ===

// === case: var_alias_of_an_enum_constant_not_reported ===
class InputSpecificApiVarAliasOfAnEnumConstantNotReportedSliceViolation {
	enum Palette {
		LIGHT;

		static int shade() {
			final var shade = LIGHT;
			return shade.get(0);
		}

		int get(int index) {
			return index;
		}
	}
}
// === end ===

// === case: var_local_get_size_minus_one_not_reported_on_a_proven_map ===
// imports: java.util.Map
class InputSpecificApiReflectionVarLocalGetSizeMinusOneNotReportedOnAProvenMapSliceViolation {
	void varLocalGetSizeMinusOne() {
		final var map = Map.of(0, "a", 1, "b");
		System.out.println(map.get(map.size() - 1));
	}
}
// === end ===

// === case: var_receiver_get_zero_not_reported_beside_a_file_wide_pattern_of_its_name ===
// imports: java.util.List
// imports: java.util.Map
class InputSpecificApiVarReceiverGetZeroNotReportedBesideAFileWidePatternOfItsNameSliceViolation {
	Object first() {
		final var m = List.of("a");
		return m.get(0);
	}

	Object size(Object o) {
		if (o instanceof Map<?, ?> m)
			return m.size();
		return null;
	}
}
// === end ===

// === case: var_receiver_get_zero_not_reported_on_a_proven_map ===
// imports: java.util.Map
class InputSpecificApiVarReceiverGetZeroNotReportedOnAProvenMapSliceViolation {
	Object first() {
		final var m = Map.of(0, "a");
		return m.get(0);
	}
}
// === end ===

// === case: var_receiver_get_zero_not_reported_on_an_unprovable_initializer ===
// imports: java.util.HashMap
// imports: java.util.TreeMap
class InputSpecificApiVarReceiverGetZeroNotReportedOnAnUnprovableInitializerSliceViolation {
	Object first(boolean flag) {
		final var m = flag ? new HashMap<Integer, String>() : new TreeMap<Integer, String>();
		return m.get(0);
	}
}
// === end ===

// === case: var_receiver_index_of_contains_on_a_proven_list ===
// skip-reason: cannot rewrite: unrecognized API pattern
// imports: java.util.List
class InputSpecificApiVarReceiverIndexOfContainsOnAProvenListSliceViolation {
	boolean has() {
		final var l = List.of("a");
		return l.indexOf("a") >= 0;
	}
}
// === end ===

// === case: var_receiver_index_of_not_reported_on_a_proven_string_builder ===
class InputSpecificApiVarReceiverIndexOfNotReportedOnAProvenStringBuilderSliceViolation {
	boolean has() {
		final var sb = new StringBuilder("ab").append('c');
		return sb.indexOf("a") >= 0;
	}
}
// === end ===

// === case: zero_equals_length ===
class InputSpecificApiIsEmptyZeroEqualsLengthSliceViolation {
	void m(String s) {
		if (s.isEmpty())
			System.out.println("empty");
	}
}
// === end ===

// === case: zero_equals_length_pattern_in_string_not_anchored ===
class InputSpecificApiIsEmptyZeroEqualsLengthPatternInStringNotAnchoredSliceViolation {
	void m(String s) {
		if ("0 == s.length()".isEmpty() || s.isEmpty())
			System.out.println("x");
	}
}
// === end ===

// === case: zero_equals_size ===
// imports: java.util.List
class InputSpecificApiIsEmptyZeroEqualsSizeSliceViolation {
	void m(List<String> list) {
		if (list.isEmpty())
			System.out.println("empty");
	}
}
// === end ===

// === case: zero_equals_strip_length ===
class InputSpecificApiStripIsBlankZeroEqualsStripLengthSliceViolation {
	void zeroEqualsStripLength(String s) {
		if (s.isBlank())
			System.out.println("blank");
	}
}
// === end ===

// === case: zero_equals_strip_length_string_literal_receiver ===
class InputSpecificApiZeroEqualsStripLengthStringLiteralReceiverSliceViolation {
	boolean m() {
		return " x ".isBlank();
	}
}
// === end ===

// === case: zero_equals_trim_length ===
class InputSpecificApiTrimIsBlankZeroEqualsTrimLengthSliceViolation {
	void zeroEqualsTrimLength(String s) {
		if (s.trim().isEmpty())
			System.out.println("blank");
	}
}
// === end ===

// === case: zero_greater_equal_strip_length ===
class InputSpecificApiStripIsBlankZeroGreaterEqualStripLengthSliceViolation {
	void zeroGreaterEqualStripLength(String s) {
		if (s.isBlank())
			System.out.println("blank");
	}
}
// === end ===

// === case: zero_greater_equal_trim_length ===
class InputSpecificApiTrimIsBlankZeroGreaterEqualTrimLengthSliceViolation {
	void zeroGreaterEqualTrimLength(String s) {
		if (s.trim().isEmpty())
			System.out.println("blank");
	}
}
// === end ===

// === case: zero_greater_index_of ===
// skip-reason: cannot rewrite: unrecognized API pattern
class InputSpecificApiIndexOfZeroGreaterIndexOfSliceViolation {
	void zeroGreaterIndexOf(String s) {
		if (0 > s.indexOf("dd"))
			System.out.println("not found");
	}
}
// === end ===

// === case: zero_greater_than_or_equal_length ===
class InputSpecificApiIsEmptyZeroGreaterThanOrEqualLengthSliceViolation {
	void m(String s) {
		if (s.isEmpty())
			System.out.println("empty");
	}
}
// === end ===

// === case: zero_greater_than_or_equal_size ===
// imports: java.util.List
class InputSpecificApiIsEmptyZeroGreaterThanOrEqualSizeSliceViolation {
	void m(List<String> list) {
		if (list.isEmpty())
			System.out.println("empty");
	}
}
// === end ===

// === case: zero_less_equal_index_of ===
// skip-reason: cannot rewrite: unrecognized API pattern
class InputSpecificApiIndexOfZeroLessEqualIndexOfSliceViolation {
	void zeroLessEqualIndexOf(String s) {
		if (0 <= s.indexOf("cc"))
			System.out.println("found");
	}
}
// === end ===

// === case: zero_less_than_length ===
class InputSpecificApiIsEmptyZeroLessThanLengthSliceViolation {
	void m(String s) {
		if (!s.isEmpty())
			System.out.println("not empty");
	}
}
// === end ===

// === case: zero_less_than_size ===
// imports: java.util.List
class InputSpecificApiIsEmptyZeroLessThanSizeSliceViolation {
	void m(List<String> list) {
		if (!list.isEmpty())
			System.out.println("not empty");
	}
}
// === end ===

// === case: zero_less_than_strip_length ===
class InputSpecificApiStripIsBlankZeroLessThanStripLengthSliceViolation {
	void zeroLessThanStripLength(String s) {
		if (!s.isBlank())
			System.out.println("not blank");
	}
}
// === end ===

// === case: zero_less_than_trim_length ===
class InputSpecificApiTrimIsBlankZeroLessThanTrimLengthSliceViolation {
	void zeroLessThanTrimLength(String s) {
		if (!s.trim().isEmpty())
			System.out.println("not blank");
	}
}
// === end ===

// === case: zero_not_equals_length ===
class InputSpecificApiIsEmptyZeroNotEqualsLengthSliceViolation {
	void m(String s) {
		if (!s.isEmpty())
			System.out.println("not empty");
	}
}
// === end ===

// === case: zero_not_equals_size ===
// imports: java.util.List
class InputSpecificApiIsEmptyZeroNotEqualsSizeSliceViolation {
	void m(List<String> list) {
		if (!list.isEmpty())
			System.out.println("not empty");
	}
}
// === end ===

// === case: zero_not_equals_strip_length ===
class InputSpecificApiStripIsBlankZeroNotEqualsStripLengthSliceViolation {
	void zeroNotEqualsStripLength(String s) {
		if (!s.isBlank())
			System.out.println("not blank");
	}
}
// === end ===

// === case: zero_not_equals_trim_length ===
class InputSpecificApiTrimIsBlankZeroNotEqualsTrimLengthSliceViolation {
	void zeroNotEqualsTrimLength(String s) {
		if (!s.trim().isEmpty())
			System.out.println("not blank");
	}
}
// === end ===