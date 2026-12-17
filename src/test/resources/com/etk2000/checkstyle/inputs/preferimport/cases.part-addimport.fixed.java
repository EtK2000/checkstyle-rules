// === case: add_import_for_each_element ===
// imports: java.time.Instant
// imports: java.util.List
class InputPreferImportAddImportForEachElementSliceViolation {
	void each(List<Instant> instants) {
		for (var instant : instants)
			use(instant);
	}
}
// === end ===

// === case: line_count_prefer_import_refused ===
class InputPreferImportLineCountPreferImportRefusedSliceViolation {
	// CHECKSTYLE IGNORE MagicNumber FOR NEXT 1 LINES
	int alpha = 1;
	java.util.List<String> names;
}
// === end ===