// === case: assert_true_instance_of_fully_qualified ===
// imports: static org.junit.jupiter.api.Assertions.assertInstanceOf
class AssertTrueInstanceOfFullyQualifiedSlice {
	void m(Object o) {
		assertInstanceOf(String.class, o);
	}
}
// === end ===

// === case: assert_true_instance_of_nested ===
// imports: static org.junit.jupiter.api.Assertions.assertInstanceOf
// imports: java.util.Map.Entry
class AssertTrueInstanceOfNestedSlice {
	void m(Object o) {
		assertInstanceOf(Entry.class, o);
	}
}
// === end ===

// === case: assert_true_instance_of_qualified_in_inherited_helper_class ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathAssertionHelpers
// imports: org.junit.jupiter.api.Assertions
class AssertTrueInstanceOfQualifiedInInheritedHelperClassSlice extends ClasspathAssertionHelpers {
	void m(Object o) {
		Assertions.assertInstanceOf(String.class, o);
	}
}
// === end ===

// === case: assert_true_negated_method_call ===
// imports: static org.junit.jupiter.api.Assertions.assertFalse
// imports: java.util.List
class AssertTrueNegatedMethodCallSlice {
	void m(List<String> list) {
		assertFalse(list.isEmpty());
	}
}
// === end ===

// === case: assert_true_negated_qualified_junit5 ===
// imports: org.junit.jupiter.api.Assertions
class AssertTrueNegatedQualifiedJunit5Slice {
	void m(boolean flag) {
		Assertions.assertFalse(flag);
	}
}
// === end ===