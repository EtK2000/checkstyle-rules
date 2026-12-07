package com.etk2000.checkstyle.inputs.preferexactassertion;

// === case: assert_false_equal ===
// skip-reason: cannot rewrite the assertion: a comparison needs the operand types to rewrite
// imports: static org.junit.jupiter.api.Assertions.assertFalse
class AssertFalseEqualSlice {
	void m() {
		assertFalse(1 == 2); // violation: Use 'assertNotEquals' instead of 'assertFalse' with '=='.
	}
}
// === end ===

// === case: assert_false_ge ===
// skip-reason: cannot rewrite the assertion: a comparison needs the operand types to rewrite
// imports: static org.junit.jupiter.api.Assertions.assertFalse
class AssertFalseGeSlice {
	void m() {
		assertFalse(1 >= 0); // violation: Use 'assertEquals' against an exact expected value instead of 'assertFalse' with '>='.
	}
}
// === end ===

// === case: assert_false_gt ===
// skip-reason: cannot rewrite the assertion: a comparison needs the operand types to rewrite
// imports: static org.junit.jupiter.api.Assertions.assertFalse
class AssertFalseGtSlice {
	void m() {
		assertFalse(1 > 0); // violation: Use 'assertEquals' against an exact expected value instead of 'assertFalse' with '>'.
	}
}
// === end ===

// === case: assert_false_instance_of_negated ===
// imports: static org.junit.jupiter.api.Assertions.assertFalse
class AssertFalseInstanceOfNegatedSlice {
	void m(Object o) {
		assertFalse(!(o instanceof Integer)); // violation: Use 'assertInstanceOf' instead of 'assertFalse' with 'instanceof'.
	}
}
// === end ===

// === case: assert_false_le ===
// skip-reason: cannot rewrite the assertion: a comparison needs the operand types to rewrite
// imports: static org.junit.jupiter.api.Assertions.assertFalse
class AssertFalseLeSlice {
	void m() {
		assertFalse(0 <= 1); // violation: Use 'assertEquals' against an exact expected value instead of 'assertFalse' with '<='.
	}
}
// === end ===

// === case: assert_false_lt ===
// skip-reason: cannot rewrite the assertion: a comparison needs the operand types to rewrite
// imports: static org.junit.jupiter.api.Assertions.assertFalse
class AssertFalseLtSlice {
	void m() {
		assertFalse(0 < 1); // violation: Use 'assertEquals' against an exact expected value instead of 'assertFalse' with '<'.
	}
}
// === end ===

// === case: assert_false_negated_four_times_identifier ===
// imports: static org.junit.jupiter.api.Assertions.assertFalse
class AssertFalseNegatedFourTimesIdentifierSlice {
	void m(boolean flag) {
		assertFalse(!!!!flag); // violation: Remove the redundant negations from the 'assertFalse' argument.
	}
}
// === end ===

// === case: assert_false_negated_identifier ===
// imports: static org.junit.jupiter.api.Assertions.assertFalse
class AssertFalseNegatedIdentifierSlice {
	void m(boolean flag) {
		assertFalse(!flag); // violation: Use 'assertTrue' instead of 'assertFalse' with a negated argument.
	}
}
// === end ===

// === case: assert_false_negated_method_call_junit4 ===
// imports: static org.junit.Assert.assertFalse
class AssertFalseNegatedMethodCallJunit4Slice {
	void m() {
		assertFalse(!"hello".isEmpty()); // violation: Use 'assertTrue' instead of 'assertFalse' with a negated argument.
	}
}
// === end ===

// === case: assert_false_negated_pattern_instance_of ===
// imports: static org.junit.jupiter.api.Assertions.assertFalse
class AssertFalseNegatedPatternInstanceOfSlice {
	void m(Object o) {
		assertFalse(!(o instanceof String s)); // violation: Use 'assertTrue' instead of 'assertFalse' with a negated argument.
	}
}
// === end ===

// === case: assert_false_negated_qualified_assert_instance_of ===
class AssertFalseNegatedQualifiedAssertInstanceOfSlice {
	void m(Object o) {
		org.junit.Assert.assertFalse(!(o instanceof String)); // violation: Use 'assertTrue' instead of 'assertFalse' with a negated argument.
	}
}
// === end ===

// === case: assert_false_negated_thrice_identifier ===
// imports: static org.junit.jupiter.api.Assertions.assertFalse
class AssertFalseNegatedThriceIdentifierSlice {
	void m(boolean flag) {
		assertFalse(!!!flag); // violation: Use 'assertTrue' instead of 'assertFalse' with a negated argument.
	}
}
// === end ===

// === case: assert_false_negated_twice_identifier ===
// imports: static org.junit.jupiter.api.Assertions.assertFalse
class AssertFalseNegatedTwiceIdentifierSlice {
	void m(boolean flag) {
		assertFalse(!!flag); // violation: Remove the redundant negations from the 'assertFalse' argument.
	}
}
// === end ===

// === case: assert_false_not_equal ===
// skip-reason: cannot rewrite the assertion: a comparison needs the operand types to rewrite
// imports: static org.junit.jupiter.api.Assertions.assertFalse
class AssertFalseNotEqualSlice {
	void m() {
		assertFalse(1 != 1); // violation: Use 'assertEquals' instead of 'assertFalse' with '!='.
	}
}
// === end ===

// === case: assert_true_complex_lhs_instance_of ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class AssertTrueComplexLhsInstanceOfSlice {
	void m(Throwable ex) {
		assertTrue(ex.getCause() instanceof RuntimeException); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: assert_true_equal ===
// skip-reason: cannot rewrite the assertion: a comparison needs the operand types to rewrite
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class AssertTrueEqualSlice {
	void m() {
		assertTrue(1 == 1); // violation: Use 'assertEquals' instead of 'assertTrue' with '=='.
	}
}
// === end ===

// === case: assert_true_equal_in_class_extending_junit_assertions_without_static_import ===
// skip-reason: cannot rewrite the assertion: a comparison needs the operand types to rewrite
// imports: org.junit.jupiter.api.Assertions
class AssertTrueEqualInClassExtendingJunitAssertionsWithoutStaticImportSlice extends Assertions {
	void m(int a, int b) {
		assertTrue(a == b); // violation: Use 'assertEquals' instead of 'assertTrue' with '=='.
	}
}
// === end ===

// === case: assert_true_ge ===
// skip-reason: cannot rewrite the assertion: a comparison needs the operand types to rewrite
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class AssertTrueGeSlice {
	void m() {
		assertTrue(2 >= 1); // violation: Use 'assertEquals' against an exact expected value instead of 'assertTrue' with '>='.
	}
}
// === end ===

// === case: assert_true_gt ===
// skip-reason: cannot rewrite the assertion: a comparison needs the operand types to rewrite
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class AssertTrueGtSlice {
	void m() {
		assertTrue(1 > 0); // violation: Use 'assertEquals' against an exact expected value instead of 'assertTrue' with '>'.
	}
}
// === end ===

// === case: assert_true_instance_of ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class AssertTrueInstanceOfSlice {
	void m(Object o) {
		assertTrue(o instanceof String); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: assert_true_instance_of_fully_qualified ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class AssertTrueInstanceOfFullyQualifiedSlice {
	void m(Object o) {
		assertTrue(o instanceof java.lang.String); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: assert_true_instance_of_in_class_extending_a_classpath_subclass_of_junit_assertions ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathAssertionsChild
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class AssertTrueInstanceOfInClassExtendingAClasspathSubclassOfJunitAssertionsSlice extends ClasspathAssertionsChild {
	void m(Object o) {
		assertTrue(o instanceof String); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: assert_true_instance_of_in_class_extending_a_classpath_subclass_of_junit_assertions_without_static_import ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathAssertionsChild
class AssertTrueInstanceOfInClassExtendingAClasspathSubclassOfJunitAssertionsWithoutStaticImportSlice extends ClasspathAssertionsChild {
	void m(Object o) {
		assertTrue(o instanceof String); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: assert_true_instance_of_in_class_extending_a_same_file_subclass_of_junit_assertions ===
// imports: org.junit.jupiter.api.Assertions
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class AssertTrueInstanceOfInClassExtendingASameFileSubclassOfJunitAssertionsSlice {
	static class Base extends Assertions {
	}

	static class Sub extends Base {
		void m(Object o) {
			assertTrue(o instanceof String); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
		}
	}
}
// === end ===

// === case: assert_true_instance_of_in_class_extending_a_same_file_subclass_of_junit_assertions_hiding_assert_false ===
// imports: org.junit.jupiter.api.Assertions
class AssertTrueInstanceOfInClassExtendingASameFileSubclassOfJunitAssertionsHidingAssertFalseSlice {
	static class Base extends Assertions {
		static void assertFalse(boolean condition) {
		}
	}

	static class Sub extends Base {
		void m(Object o) {
			assertTrue(o instanceof String); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
		}
	}
}
// === end ===

// === case: assert_true_instance_of_in_class_extending_classpath_implementor_of_interface_with_static_assert_true ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathAssertTrueInterfaceStaticImplementor
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class AssertTrueInstanceOfInClassExtendingClasspathImplementorOfInterfaceWithStaticAssertTrueSlice extends ClasspathAssertTrueInterfaceStaticImplementor {
	void m(Object o) {
		assertTrue(o instanceof String); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: assert_true_instance_of_in_class_extending_junit_assertions ===
// imports: org.junit.jupiter.api.Assertions
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class AssertTrueInstanceOfInClassExtendingJunitAssertionsSlice extends Assertions {
	void m(Object o) {
		assertTrue(o instanceof String); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: assert_true_instance_of_in_class_extending_junit_assertions_under_a_junit4_static_import ===
// imports: org.junit.jupiter.api.Assertions
// imports: static org.junit.Assert.assertTrue
class AssertTrueInstanceOfInClassExtendingJunitAssertionsUnderAJunit4StaticImportSlice extends Assertions {
	void m(Object o) {
		assertTrue(o instanceof String, "msg"); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: assert_true_instance_of_in_class_extending_junit_assertions_without_static_import ===
// imports: org.junit.jupiter.api.Assertions
class AssertTrueInstanceOfInClassExtendingJunitAssertionsWithoutStaticImportSlice extends Assertions {
	void m(Object o) {
		assertTrue(o instanceof String); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: assert_true_instance_of_in_class_implementing_interface_with_static_assert_true ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathAssertTrueInterfaceStatic
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class AssertTrueInstanceOfInClassImplementingInterfaceWithStaticAssertTrueSlice implements ClasspathAssertTrueInterfaceStatic {
	void m(Object o) {
		assertTrue(o instanceof String); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: assert_true_instance_of_in_class_implementing_interface_with_static_replacement ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathAssertReplacementInterfaceStatic
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class AssertTrueInstanceOfInClassImplementingInterfaceWithStaticReplacementSlice implements ClasspathAssertReplacementInterfaceStatic {
	void m(Object o) {
		assertTrue(o instanceof String); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: assert_true_instance_of_in_class_implementing_same_file_interface_with_static_assert_true ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class AssertTrueInstanceOfInClassImplementingSameFileInterfaceWithStaticAssertTrueSlice {
	interface Helper {
		static void assertTrue(boolean condition) {
		}
	}

	static class Implementor implements Helper {
		void m(Object o) {
			assertTrue(o instanceof String); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
		}
	}
}
// === end ===

// === case: assert_true_instance_of_in_class_implementing_same_file_subinterface_of_interface_with_static_assert_true ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathAssertTrueInterfaceStatic
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class AssertTrueInstanceOfInClassImplementingSameFileSubinterfaceOfInterfaceWithStaticAssertTrueSlice {
	interface Helper extends ClasspathAssertTrueInterfaceStatic {
	}

	static class Implementor implements Helper {
		void m(Object o) {
			assertTrue(o instanceof String); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
		}
	}
}
// === end ===

// === case: assert_true_instance_of_negated_twice ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class AssertTrueInstanceOfNegatedTwiceSlice {
	void m(Object o) {
		assertTrue(!!(o instanceof String)); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: assert_true_instance_of_nested ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class AssertTrueInstanceOfNestedSlice {
	void m(Object o) {
		assertTrue(o instanceof java.util.Map.Entry); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: assert_true_instance_of_qualified_in_inherited_helper_class ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathAssertionHelpers
class AssertTrueInstanceOfQualifiedInInheritedHelperClassSlice extends ClasspathAssertionHelpers {
	void m(Object o) {
		org.junit.jupiter.api.Assertions.assertTrue(o instanceof String); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: assert_true_instance_of_readable_base_without_assertion ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathScopeMiddle
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class AssertTrueInstanceOfReadableBaseWithoutAssertionSlice extends ClasspathScopeMiddle {
	void m(Object o) {
		assertTrue(o instanceof String); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: assert_true_instance_of_unicode_escape_in_block_comment ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class AssertTrueInstanceOfUnicodeEscapeInBlockCommentSlice {
	void m(Object o) {
		assertTrue(o instanceof String /* \u002F\u002F */); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: assert_true_instance_of_unicode_escape_in_message ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class AssertTrueInstanceOfUnicodeEscapeInMessageSlice {
	void m(Object o) {
		assertTrue(o instanceof String, "prefix \u002F\u002F suffix"); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: assert_true_le ===
// skip-reason: cannot rewrite the assertion: a comparison needs the operand types to rewrite
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class AssertTrueLeSlice {
	void m() {
		assertTrue(0 <= 1); // violation: Use 'assertEquals' against an exact expected value instead of 'assertTrue' with '<='.
	}
}
// === end ===

// === case: assert_true_lt ===
// skip-reason: cannot rewrite the assertion: a comparison needs the operand types to rewrite
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class AssertTrueLtSlice {
	void m() {
		assertTrue(0 < 1); // violation: Use 'assertEquals' against an exact expected value instead of 'assertTrue' with '<'.
	}
}
// === end ===

// === case: assert_true_negated_assertfalse_already_imported ===
// imports: static org.junit.jupiter.api.Assertions.assertFalse
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class AssertTrueNegatedAssertfalseAlreadyImportedSlice {
	void m(boolean flag) {
		assertTrue(!flag); // violation: Use 'assertFalse' instead of 'assertTrue' with a negated argument.
	}
}
// === end ===

// === case: assert_true_negated_assertions_wildcard ===
// imports: static org.junit.jupiter.api.Assertions.*
class AssertTrueNegatedAssertionsWildcardSlice {
	void m(boolean flag) {
		assertTrue(!flag); // violation: Use 'assertFalse' instead of 'assertTrue' with a negated argument.
	}
}
// === end ===

// === case: assert_true_negated_four_times_identifier ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class AssertTrueNegatedFourTimesIdentifierSlice {
	void m(boolean flag) {
		assertTrue(!!!!flag); // violation: Remove the redundant negations from the 'assertTrue' argument.
	}
}
// === end ===

// === case: assert_true_negated_identifier ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class AssertTrueNegatedIdentifierSlice {
	void m(boolean flag) {
		assertTrue(!flag); // violation: Use 'assertFalse' instead of 'assertTrue' with a negated argument.
	}
}
// === end ===

// === case: assert_true_negated_in_class_extending_a_same_file_subclass_of_junit_assertions_without_static_import ===
// imports: org.junit.jupiter.api.Assertions
class AssertTrueNegatedInClassExtendingASameFileSubclassOfJunitAssertionsWithoutStaticImportSlice {
	static class Base extends Assertions {
	}

	static class Sub extends Base {
		void m(boolean flag) {
			assertTrue(!flag); // violation: Use 'assertFalse' instead of 'assertTrue' with a negated argument.
		}
	}
}
// === end ===

// === case: assert_true_negated_in_class_extending_junit4_assert ===
// imports: org.junit.Assert
// imports: static org.junit.Assert.assertTrue
class AssertTrueNegatedInClassExtendingJunit4AssertSlice extends Assert {
	void m(boolean flag) {
		assertTrue(!flag); // violation: Use 'assertFalse' instead of 'assertTrue' with a negated argument.
	}
}
// === end ===

// === case: assert_true_negated_in_class_extending_junit_assertions ===
// imports: org.junit.jupiter.api.Assertions
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class AssertTrueNegatedInClassExtendingJunitAssertionsSlice extends Assertions {
	void m(boolean flag) {
		assertTrue(!flag); // violation: Use 'assertFalse' instead of 'assertTrue' with a negated argument.
	}
}
// === end ===

// === case: assert_true_negated_in_class_extending_junit_assertions_under_a_junit4_static_import ===
// imports: org.junit.jupiter.api.Assertions
// imports: static org.junit.Assert.assertTrue
class AssertTrueNegatedInClassExtendingJunitAssertionsUnderAJunit4StaticImportSlice extends Assertions {
	void m(boolean flag) {
		assertTrue(!flag); // violation: Use 'assertFalse' instead of 'assertTrue' with a negated argument.
	}
}
// === end ===

// === case: assert_true_negated_in_class_extending_junit_assertions_without_static_import ===
// imports: org.junit.jupiter.api.Assertions
class AssertTrueNegatedInClassExtendingJunitAssertionsWithoutStaticImportSlice extends Assertions {
	void m(boolean flag) {
		assertTrue(!flag); // violation: Use 'assertFalse' instead of 'assertTrue' with a negated argument.
	}
}
// === end ===

// === case: assert_true_negated_in_class_implementing_interface_with_static_replacement ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathAssertReplacementInterfaceStatic
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class AssertTrueNegatedInClassImplementingInterfaceWithStaticReplacementSlice implements ClasspathAssertReplacementInterfaceStatic {
	void m(boolean flag) {
		assertTrue(!flag); // violation: Use 'assertFalse' instead of 'assertTrue' with a negated argument.
	}
}
// === end ===

// === case: assert_true_negated_in_class_nested_in_a_class_extending_junit_assertions ===
// imports: org.junit.jupiter.api.Assertions
class AssertTrueNegatedInClassNestedInAClassExtendingJunitAssertionsSlice extends Assertions {
	static class Nested {
		void m(boolean flag) {
			assertTrue(!flag); // violation: Use 'assertFalse' instead of 'assertTrue' with a negated argument.
		}
	}
}
// === end ===

// === case: assert_true_negated_logical_and ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class AssertTrueNegatedLogicalAndSlice {
	void m(boolean a, boolean b) {
		assertTrue(!(a && b)); // violation: Use 'assertFalse' instead of 'assertTrue' with a negated argument.
	}
}
// === end ===

// === case: assert_true_negated_message_first_junit4 ===
// imports: static org.junit.Assert.assertTrue
class AssertTrueNegatedMessageFirstJunit4Slice {
	void m(boolean flag) {
		assertTrue("msg", !flag); // violation: Use 'assertFalse' instead of 'assertTrue' with a negated argument.
	}
}
// === end ===

// === case: assert_true_negated_method_call ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class AssertTrueNegatedMethodCallSlice {
	void m(java.util.List<String> list) {
		assertTrue(!list.isEmpty()); // violation: Use 'assertFalse' instead of 'assertTrue' with a negated argument.
	}
}
// === end ===

// === case: assert_true_negated_method_call_junit4 ===
// imports: static org.junit.Assert.assertTrue
class AssertTrueNegatedMethodCallJunit4Slice {
	void m(Object o) {
		assertTrue(!o.toString().isEmpty()); // violation: Use 'assertFalse' instead of 'assertTrue' with a negated argument.
	}
}
// === end ===

// === case: assert_true_negated_outer_parens ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class AssertTrueNegatedOuterParensSlice {
	void m(boolean flag) {
		assertTrue((!flag)); // violation: Use 'assertFalse' instead of 'assertTrue' with a negated argument.
	}
}
// === end ===

// === case: assert_true_negated_qualified_junit4 ===
class AssertTrueNegatedQualifiedJunit4Slice {
	void m(boolean flag) {
		org.junit.Assert.assertTrue(!flag); // violation: Use 'assertFalse' instead of 'assertTrue' with a negated argument.
	}
}
// === end ===

// === case: assert_true_negated_qualified_junit5 ===
class AssertTrueNegatedQualifiedJunit5Slice {
	void m(boolean flag) {
		org.junit.jupiter.api.Assertions.assertTrue(!flag); // violation: Use 'assertFalse' instead of 'assertTrue' with a negated argument.
	}
}
// === end ===

// === case: assert_true_negated_thrice_identifier ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class AssertTrueNegatedThriceIdentifierSlice {
	void m(boolean flag) {
		assertTrue(!!!flag); // violation: Use 'assertFalse' instead of 'assertTrue' with a negated argument.
	}
}
// === end ===

// === case: assert_true_negated_twice_identifier ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class AssertTrueNegatedTwiceIdentifierSlice {
	void m(boolean flag) {
		assertTrue(!!flag); // violation: Remove the redundant negations from the 'assertTrue' argument.
	}
}
// === end ===

// === case: assert_true_negated_with_message_last ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class AssertTrueNegatedWithMessageLastSlice {
	void m(boolean flag) {
		assertTrue(!flag, "msg"); // violation: Use 'assertFalse' instead of 'assertTrue' with a negated argument.
	}
}
// === end ===

// === case: assert_true_not_equal ===
// skip-reason: cannot rewrite the assertion: a comparison needs the operand types to rewrite
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class AssertTrueNotEqualSlice {
	void m() {
		assertTrue(1 != 2); // violation: Use 'assertNotEquals' instead of 'assertTrue' with '!='.
	}
}
// === end ===

// === case: assertj_static_import_not_mistaken_for_junit ===
// imports: static org.assertj.core.api.Assertions.assertThat
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class AssertjStaticImportNotMistakenForJunitSlice {
	void m(Object o) {
		assertTrue(o instanceof String); // violation: Use 'assertInstanceOf' instead of 'assertTrue' with 'instanceof'.
	}
}
// === end ===

// === case: assertj_static_import_not_mistaken_for_junit_negation ===
// imports: static org.assertj.core.api.Assertions.assertThat
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class AssertjStaticImportNotMistakenForJunitNegationSlice {
	void m(boolean flag) {
		assertTrue(!flag); // violation: Use 'assertFalse' instead of 'assertTrue' with a negated argument.
	}
}
// === end ===