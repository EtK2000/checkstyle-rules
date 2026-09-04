// === case: assert_import_beside_bare_statement_refused ===
// target: line=2 col=2
import static org . junit . Assert . assertEquals ;

		assertEquals(false, result);
// === end ===

// === case: assert_j4_null_in_message_slot_stale_target_refused ===
// target: line=4 col=14
import static org.junit.Assert.assertEquals;
class T {
	void m(Object result) {
		assertEquals("msg", null, result);
		assertEquals(null, "foo", result);
	}
}
// === end ===

// === case: assert_non_junit_holder_stale_target_refused ===
// target: line=4 col=14
import static com.example.Helper.assertEquals;
class T {
	void m(Object x) {
		org.junit.Assert.assertSame(null, x);
		assertEquals(null, x);
	}
}
// === end ===

// === case: assert_true_object_operand_stale_target_refused ===
// target: line=4 col=14
import static org.junit.Assert.assertEquals;
class T {
	void m(boolean flag, Object value) {
		assertEquals(true, flag);
		assertEquals(true, value);
	}
}
// === end ===

// === case: index_of_char_refuses_invalid_escape ===
// target: col=16
		final var i = s.indexOf("\z");
// === end ===

// === case: index_of_char_refuses_invalid_unicode_escape ===
// target: col=16
		final var i = s.indexOf("\uABCG");
// === end ===

// === case: unmodifiable_as_list_unbalanced ===
// target: col=0
		List<String> result = Collections.unmodifiableList(Arrays.asList(list);
// === end ===