// === case: allowed_method_type_args_resource ===
// imports: java.io.BufferedReader
class InputPreferVarAllowedMethodTypeArgsResourceSliceViolation {
	static <T> T genericMethod(int id) {
		return null;
	}

	void m() throws Exception {
		try (BufferedReader reader = InputPreferVarAllowedMethodTypeArgsResourceSliceViolation.<BufferedReader>genericMethod(
				1
		)) {
			System.out.println(reader.readLine());
		}
	}
}
// === end ===