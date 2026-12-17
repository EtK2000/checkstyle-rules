// === case: mixedimports_qualified_assertions_fqn_instanceof_fires ===
// imports: org.junit.jupiter.api.Assertions
class MixedimportsQualifiedAssertionsFqnInstanceofFiresSlice {
	void m(Object o) {
		Assertions.assertInstanceOf(String.class, o);
	}
}
// === end ===