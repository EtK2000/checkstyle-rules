// === case: add_import_for_each_header ===
// imports: java.util.Map
class InputPreferImportAddImportForEachHeaderSliceViolation {
	void each(Map<String, String> map) {
		for (var entry : map.entrySet())
			use(entry);
	}
}
// === end ===