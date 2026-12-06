// === case: assert_true_instance_of_fully_qualified ===
// imports: static org.junit.jupiter.api.Assertions.assertInstanceOf
class AssertTrueInstanceOfFullyQualifiedSlice {
	void m(Object o) {
		assertInstanceOf(String.class, o);
	}
}
// === end ===