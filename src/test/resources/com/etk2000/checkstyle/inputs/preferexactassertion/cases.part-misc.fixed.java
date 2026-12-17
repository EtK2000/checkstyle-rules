// === case: fully_qualified_type_preserved ===
// imports: static org.junit.jupiter.api.Assertions.*
// imports: java.io.IOException
class FullyQualifiedTypePreservedSlice {
	void m(Throwable ex) {
		assertInstanceOf(IOException.class, ex.getCause());
	}
}
// === end ===

// === case: generic_type_skipped ===
// imports: static org.junit.jupiter.api.Assertions.assertTrue
// imports: java.util.List
// skip-reason: cannot rewrite the assertion: the instanceof type is generic
class GenericTypeSkippedSlice {
	void m(Object o) {
		assertTrue(o instanceof List<?>);
	}
}
// === end ===

// === case: nested_type_name_preserved ===
// imports: static org.junit.jupiter.api.Assertions.*
// imports: java.util.Map.Entry
class NestedTypeNamePreservedSlice {
	void m(Object o) {
		assertInstanceOf(Entry.class, o);
	}
}
// === end ===

// === case: qualified_junit5_assert_false ===
// imports: org.junit.jupiter.api.Assertions
// skip-reason: cannot rewrite the assertion: a comparison needs the operand types to rewrite
class QualifiedJunit5AssertFalseSlice {
	void m() {
		Assertions.assertFalse(1 > 0);
	}
}
// === end ===

// === case: qualified_junit5_assert_false_ne ===
// imports: org.junit.jupiter.api.Assertions
// skip-reason: cannot rewrite the assertion: a comparison needs the operand types to rewrite
class QualifiedJunit5AssertFalseNeSlice {
	void m() {
		Assertions.assertFalse(1 != 2);
	}
}
// === end ===

// === case: qualified_junit5_assert_false_negated_instance_of ===
// imports: org.junit.jupiter.api.Assertions
class QualifiedJunit5AssertFalseNegatedInstanceOfSlice {
	void m(Object o) {
		Assertions.assertInstanceOf(String.class, o);
	}
}
// === end ===

// === case: qualified_junit5_assert_true ===
// imports: org.junit.jupiter.api.Assertions
// skip-reason: cannot rewrite the assertion: a comparison needs the operand types to rewrite
class QualifiedJunit5AssertTrueSlice {
	void m() {
		Assertions.assertTrue(1 > 0);
	}
}
// === end ===

// === case: qualified_junit5_assert_true_eq ===
// imports: org.junit.jupiter.api.Assertions
// skip-reason: cannot rewrite the assertion: a comparison needs the operand types to rewrite
class QualifiedJunit5AssertTrueEqSlice {
	void m() {
		Assertions.assertTrue(1 == 1);
	}
}
// === end ===

// === case: qualified_junit5_assert_true_instance_of ===
// imports: org.junit.jupiter.api.Assertions
class QualifiedJunit5AssertTrueInstanceOfSlice {
	void m(Object o) {
		Assertions.assertInstanceOf(String.class, o);
	}
}
// === end ===

// === case: split_leading_stmt_before_multi_segment_qualifier ===
// imports: org.junit.jupiter.api.Assertions
class SplitLeadingStmtBeforeMultiSegmentQualifierSlice {
	void m(Object o) {
		System.out.println(o);
		Assertions.assertInstanceOf(String.class, o);
	}
}
// === end ===