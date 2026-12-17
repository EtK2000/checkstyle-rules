// === case: literal_standard_charsets_qualified_classpath_supertype ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathStandardCharsetsHolder
class InputStandardCharsetsLiteralStandardCharsetsQualifiedClasspathSupertypeSliceViolation {
	static class Qualified extends ClasspathStandardCharsetsHolder {
		byte[] encode(String s) throws Exception {
			return s.getBytes("UTF-8");
		}
	}
}
// === end ===