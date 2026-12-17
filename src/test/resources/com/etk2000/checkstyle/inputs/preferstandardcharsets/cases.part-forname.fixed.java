// === case: for_name_qualifier_split_across_lines ===
// imports: java.nio.charset.StandardCharsets
// skip-reason: cannot replace the 'Charset.forName' call: it spans more than one line
class InputStandardCharsetsForNameQualifierSplitAcrossLinesSliceViolation {
	Object m() {
		return StandardCharsets.UTF_8;
	}
}
// === end ===