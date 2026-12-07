package com.etk2000.checkstyle.inputs.preferexactassertion;

// === case: assert_false_equal ===
// skip-reason: cannot rewrite the assertion: a comparison needs the operand types to rewrite
// imports: static org.junit.jupiter.api.Assertions.assertFalse
class AssertFalseEqualSlice {
	void m() {
		assertFalse(1 == 2);
	}
}
// === end ===

// === case: assert_false_ge ===
// skip-reason: cannot rewrite the assertion: a comparison needs the operand types to rewrite
// imports: static org.junit.jupiter.api.Assertions.assertFalse
class AssertFalseGeSlice {
	void m() {
		assertFalse(1 >= 0);
	}
}
// === end ===

// === case: assert_false_gt ===
// skip-reason: cannot rewrite the assertion: a comparison needs the operand types to rewrite
// imports: static org.junit.jupiter.api.Assertions.assertFalse
class AssertFalseGtSlice {
	void m() {
		assertFalse(1 > 0);
	}
}
// === end ===

// === case: assert_false_instance_of_negated ===
// imports: static org.junit.jupiter.api.Assertions.assertFalse
// imports: static org.junit.jupiter.api.Assertions.assertInstanceOf
class AssertFalseInstanceOfNegatedSlice {
	void m(Object o) {
		assertInstanceOf(Integer.class, o);
	}
}
// === end ===

// === case: assert_false_le ===
// skip-reason: cannot rewrite the assertion: a comparison needs the operand types to rewrite
// imports: static org.junit.jupiter.api.Assertions.assertFalse
class AssertFalseLeSlice {
	void m() {
		assertFalse(0 <= 1);
	}
}
// === end ===

// === case: assert_false_lt ===
// skip-reason: cannot rewrite the assertion: a comparison needs the operand types to rewrite
// imports: static org.junit.jupiter.api.Assertions.assertFalse
class AssertFalseLtSlice {
	void m() {
		assertFalse(0 < 1);
	}
}
// === end ===

// === case: assert_false_negated_four_times_identifier ===
// imports: static org.junit.jupiter.api.Assertions.assertFalse
class AssertFalseNegatedFourTimesIdentifierSlice {
	void m(boolean flag) {
		assertFalse(flag);
	}
}
// === end ===

// === case: assert_false_negated_identifier ===
// imports: static org.junit.jupiter.api.Assertions.assertFalse
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class AssertFalseNegatedIdentifierSlice {
	void m(boolean flag) {
		assertTrue(flag);
	}
}
// === end ===

// === case: assert_false_negated_method_call_junit4 ===
// imports: static org.junit.Assert.assertFalse
// imports: static org.junit.Assert.assertTrue
class AssertFalseNegatedMethodCallJunit4Slice {
	void m() {
		assertTrue("hello".isEmpty());
	}
}
// === end ===

// === case: assert_false_negated_pattern_instance_of ===
// imports: static org.junit.jupiter.api.Assertions.assertFalse
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class AssertFalseNegatedPatternInstanceOfSlice {
	void m(Object o) {
		assertTrue(o instanceof String s);
	}
}
// === end ===

// === case: assert_false_negated_qualified_assert_instance_of ===
class AssertFalseNegatedQualifiedAssertInstanceOfSlice {
	void m(Object o) {
		org.junit.Assert.assertTrue(o instanceof String);
	}
}
// === end ===

// === case: assert_false_negated_thrice_identifier ===
// imports: static org.junit.jupiter.api.Assertions.assertFalse
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class AssertFalseNegatedThriceIdentifierSlice {
	void m(boolean flag) {
		assertTrue(flag);
	}
}
// === end ===

// === case: assert_false_negated_twice_identifier ===
// imports: static org.junit.jupiter.api.Assertions.assertFalse
class AssertFalseNegatedTwiceIdentifierSlice {
	void m(boolean flag) {
		assertFalse(flag);
	}
}
// === end ===

// === case: assert_false_not_equal ===
// skip-reason: cannot rewrite the assertion: a comparison needs the operand types to rewrite
// imports: static org.junit.jupiter.api.Assertions.assertFalse
class AssertFalseNotEqualSlice {
	void m() {
		assertFalse(1 != 1);
	}
}
// === end ===

// === case: assert_true_complex_lhs_instance_of ===
// imports: static org.junit.jupiter.api.Assertions.assertInstanceOf
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class AssertTrueComplexLhsInstanceOfSlice {
	void m(Throwable ex) {
		assertInstanceOf(RuntimeException.class, ex.getCause());
	}
}
// === end ===

// === case: assert_true_equal ===
// skip-reason: cannot rewrite the assertion: a comparison needs the operand types to rewrite
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class AssertTrueEqualSlice {
	void m() {
		assertTrue(1 == 1);
	}
}
// === end ===

// === case: assert_true_ge ===
// skip-reason: cannot rewrite the assertion: a comparison needs the operand types to rewrite
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class AssertTrueGeSlice {
	void m() {
		assertTrue(2 >= 1);
	}
}
// === end ===

// === case: assert_true_gt ===
// skip-reason: cannot rewrite the assertion: a comparison needs the operand types to rewrite
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class AssertTrueGtSlice {
	void m() {
		assertTrue(1 > 0);
	}
}
// === end ===

// === case: assert_true_instance_of ===
// imports: static org.junit.jupiter.api.Assertions.assertInstanceOf
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class AssertTrueInstanceOfSlice {
	void m(Object o) {
		assertInstanceOf(String.class, o);
	}
}
// === end ===

// === case: assert_true_instance_of_fully_qualified ===
// imports: static org.junit.jupiter.api.Assertions.assertInstanceOf
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class AssertTrueInstanceOfFullyQualifiedSlice {
	void m(Object o) {
		assertInstanceOf(java.lang.String.class, o);
	}
}
// === end ===

// === case: assert_true_instance_of_negated_twice ===
// imports: static org.junit.jupiter.api.Assertions.assertInstanceOf
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class AssertTrueInstanceOfNegatedTwiceSlice {
	void m(Object o) {
		assertInstanceOf(String.class, o);
	}
}
// === end ===

// === case: assert_true_instance_of_nested ===
// imports: static org.junit.jupiter.api.Assertions.assertInstanceOf
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class AssertTrueInstanceOfNestedSlice {
	void m(Object o) {
		assertInstanceOf(java.util.Map.Entry.class, o);
	}
}
// === end ===

// === case: assert_true_instance_of_unicode_escape_in_block_comment ===
// imports: static org.junit.jupiter.api.Assertions.assertInstanceOf
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class AssertTrueInstanceOfUnicodeEscapeInBlockCommentSlice {
	void m(Object o) {
		assertInstanceOf(String.class, o); // \u002F\u002F
	}
}
// === end ===

// === case: assert_true_instance_of_unicode_escape_in_message ===
// imports: static org.junit.jupiter.api.Assertions.assertInstanceOf
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class AssertTrueInstanceOfUnicodeEscapeInMessageSlice {
	void m(Object o) {
		assertInstanceOf(String.class, o, "prefix \u002F\u002F suffix");
	}
}
// === end ===

// === case: assert_true_le ===
// skip-reason: cannot rewrite the assertion: a comparison needs the operand types to rewrite
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class AssertTrueLeSlice {
	void m() {
		assertTrue(0 <= 1);
	}
}
// === end ===

// === case: assert_true_lt ===
// skip-reason: cannot rewrite the assertion: a comparison needs the operand types to rewrite
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class AssertTrueLtSlice {
	void m() {
		assertTrue(0 < 1);
	}
}
// === end ===

// === case: assert_true_negated_assertfalse_already_imported ===
// imports: static org.junit.jupiter.api.Assertions.assertFalse
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class AssertTrueNegatedAssertfalseAlreadyImportedSlice {
	void m(boolean flag) {
		assertFalse(flag);
	}
}
// === end ===

// === case: assert_true_negated_assertions_wildcard ===
// imports: static org.junit.jupiter.api.Assertions.*
class AssertTrueNegatedAssertionsWildcardSlice {
	void m(boolean flag) {
		assertFalse(flag);
	}
}
// === end ===

// === case: assert_true_negated_four_times_identifier ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class AssertTrueNegatedFourTimesIdentifierSlice {
	void m(boolean flag) {
		assertTrue(flag);
	}
}
// === end ===

// === case: assert_true_negated_identifier ===
// imports: static org.junit.jupiter.api.Assertions.assertFalse
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class AssertTrueNegatedIdentifierSlice {
	void m(boolean flag) {
		assertFalse(flag);
	}
}
// === end ===

// === case: assert_true_negated_logical_and ===
// imports: static org.junit.jupiter.api.Assertions.assertFalse
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class AssertTrueNegatedLogicalAndSlice {
	void m(boolean a, boolean b) {
		assertFalse(a && b);
	}
}
// === end ===

// === case: assert_true_negated_message_first_junit4 ===
// imports: static org.junit.Assert.assertFalse
// imports: static org.junit.Assert.assertTrue
class AssertTrueNegatedMessageFirstJunit4Slice {
	void m(boolean flag) {
		assertFalse("msg", flag);
	}
}
// === end ===

// === case: assert_true_negated_method_call ===
// imports: static org.junit.jupiter.api.Assertions.assertFalse
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class AssertTrueNegatedMethodCallSlice {
	void m(java.util.List<String> list) {
		assertFalse(list.isEmpty());
	}
}
// === end ===

// === case: assert_true_negated_method_call_junit4 ===
// imports: static org.junit.Assert.assertFalse
// imports: static org.junit.Assert.assertTrue
class AssertTrueNegatedMethodCallJunit4Slice {
	void m(Object o) {
		assertFalse(o.toString().isEmpty());
	}
}
// === end ===

// === case: assert_true_negated_outer_parens ===
// imports: static org.junit.jupiter.api.Assertions.assertFalse
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class AssertTrueNegatedOuterParensSlice {
	void m(boolean flag) {
		assertFalse(flag);
	}
}
// === end ===

// === case: assert_true_negated_qualified_junit4 ===
class AssertTrueNegatedQualifiedJunit4Slice {
	void m(boolean flag) {
		org.junit.Assert.assertFalse(flag);
	}
}
// === end ===

// === case: assert_true_negated_qualified_junit5 ===
class AssertTrueNegatedQualifiedJunit5Slice {
	void m(boolean flag) {
		org.junit.jupiter.api.Assertions.assertFalse(flag);
	}
}
// === end ===

// === case: assert_true_negated_thrice_identifier ===
// imports: static org.junit.jupiter.api.Assertions.assertFalse
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class AssertTrueNegatedThriceIdentifierSlice {
	void m(boolean flag) {
		assertFalse(flag);
	}
}
// === end ===

// === case: assert_true_negated_twice_identifier ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class AssertTrueNegatedTwiceIdentifierSlice {
	void m(boolean flag) {
		assertTrue(flag);
	}
}
// === end ===

// === case: assert_true_negated_with_message_last ===
// imports: static org.junit.jupiter.api.Assertions.assertFalse
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class AssertTrueNegatedWithMessageLastSlice {
	void m(boolean flag) {
		assertFalse(flag, "msg");
	}
}
// === end ===

// === case: assert_true_not_equal ===
// skip-reason: cannot rewrite the assertion: a comparison needs the operand types to rewrite
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class AssertTrueNotEqualSlice {
	void m() {
		assertTrue(1 != 2);
	}
}
// === end ===

// === case: assertj_static_import_not_mistaken_for_junit ===
// imports: static org.assertj.core.api.Assertions.assertThat
// imports: static org.junit.jupiter.api.Assertions.assertInstanceOf
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class AssertjStaticImportNotMistakenForJunitSlice {
	void m(Object o) {
		assertInstanceOf(String.class, o);
	}
}
// === end ===

// === case: assertj_static_import_not_mistaken_for_junit_negation ===
// imports: static org.assertj.core.api.Assertions.assertThat
// imports: static org.junit.jupiter.api.Assertions.assertFalse
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class AssertjStaticImportNotMistakenForJunitNegationSlice {
	void m(boolean flag) {
		assertFalse(flag);
	}
}
// === end ===