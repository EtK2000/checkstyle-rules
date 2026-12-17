// === case: junit4_qualified_junit5_assertions_instanceof_still_fires_under_j4_imports ===
// imports: org.junit.jupiter.api.Assertions
class Junit4QualifiedJunit5AssertionsInstanceofStillFiresUnderJ4ImportsSlice {
	void m(Object o) {
		Assertions.assertInstanceOf(String.class, o);
	}
}
// === end ===