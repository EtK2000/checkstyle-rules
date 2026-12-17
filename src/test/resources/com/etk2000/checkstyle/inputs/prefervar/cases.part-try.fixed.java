// === case: try_resource_qualified_classpath_call_converts ===
// imports: java.io.IOException
// imports: java.nio.file.Files
// imports: java.nio.file.Path
class InputPreferVarTryResourceQualifiedClasspathCallConvertsSliceViolation {
	static Path path;

	void m() throws IOException {
		try (var in = Files.newInputStream(path)) {
			System.out.println(in.read());
		}
	}
}
// === end ===

// === case: try_resource_qualified_type_warns ===
// imports: java.io.BufferedReader
// imports: java.io.Closeable
// imports: java.io.IOException
// imports: java.io.StringReader
class InputPreferVarTryResourceQualifiedTypeWarnsSliceViolation {
	static BufferedReader openReader() {
		return new BufferedReader(new StringReader(""));
	}

	static String use(BufferedReader reader) {
		return "reader";
	}

	static String use(Closeable closeable) {
		return "closeable";
	}

	void m() throws IOException {
		try (Closeable c = openReader()) {
			System.out.println(use(c));
		}
	}
}
// === end ===

// === case: try_with_resources_qualified_type ===
// imports: java.io.ByteArrayInputStream
class InputPreferVarTryWithResourcesQualifiedTypeSliceViolation {
	void m() throws Exception {
		try (var s = new ByteArrayInputStream(new byte[0])) {
			s.read();
		}
	}
}
// === end ===