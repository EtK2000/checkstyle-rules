package com.etk2000.checkstyle.inputs.preferspecificapi;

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

// === case: assert_donor_holder_wildcard_beside_interface_static_wildcard_with_bare_call ===
// skip-reason: cannot rewrite the assertion: a static import of its replacement would clash with one from another class
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathAssertNullInterfaceStatic.*
// imports: static org.junit.Assert.*
class InputSpecificApiAssertDonorHolderWildcardBesideInterfaceStaticWildcardWithBareCallSliceViolation {
	void m(Object value) {
		assertNull(1, 2);
		assertEquals(null, value);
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

// === case: assert_donor_implemented_interface_static_replacement ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathAssertNullInterfaceStatic
// imports: static org.junit.Assert.assertEquals
// imports: static org.junit.Assert.assertNull
class InputSpecificApiAssertDonorImplementedInterfaceStaticReplacementSliceViolation implements ClasspathAssertNullInterfaceStatic {
	void m(Object value) {
		assertNull(value);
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

// === case: assert_donor_j5_then_j4_three_sites ===
// skip-reason: cannot rewrite the assertion: a static import of its replacement would clash with one from another class
// imports: static org.junit.jupiter.api.Assertions.assertEquals
// imports: static org.junit.Assert.assertNotEquals
class InputSpecificApiAssertDonorJ5ThenJ4ThreeSitesSliceViolation {
	void assertDonorJ5ThenJ4ThreeSites(boolean flag, Object value) {
		assertEquals(true, flag);
		assertEquals(value, null);
		assertNotEquals("msg", false, flag);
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

// === case: assert_donor_scan_ignores_block_comment ===
// imports: static org.junit.Assert.*
/*
import static com.evil.Fake.assertEquals;
*/
class InputSpecificApiAssertDonorScanIgnoresBlockCommentSliceViolation {
	void assertDonorScanIgnoresBlockComment(Object x) {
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