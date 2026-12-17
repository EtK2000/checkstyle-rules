// === case: deletes_fqn_usage_does_not_keep_static_import ===
// imports: org.junit.jupiter.api.Assertions
class InputUnusedImportsFqnUsageStaticImport {
	void m(boolean f) { Assertions.assertTrue(f); }
}
// === end ===