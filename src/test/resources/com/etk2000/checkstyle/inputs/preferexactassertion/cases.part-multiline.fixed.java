// === case: multi_line_qualified_assertions_instance_of ===
// imports: org.junit.jupiter.api.Assertions
class MultiLineQualifiedAssertionsInstanceOfSlice {
	void m(Object o) {
		Assertions
				.assertInstanceOf(String.class, o);
	}
}
// === end ===