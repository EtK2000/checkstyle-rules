package com.etk2000.checkstyle.inputs.preferstandardcharsets;

// === case: literal_cast_and_ternary_receivers ===
// imports: java.io.ByteArrayOutputStream
class InputStandardCharsetsLiteralCastAndTernaryReceiversSliceViolation {
	void m(Object stream, boolean flag, String first, String second) throws Exception {
		final var a = ((ByteArrayOutputStream) stream).toString("UTF-8"); // violation [javaRelease>=10][minSdk>=33]: Use 'StandardCharsets.UTF_8' instead of "UTF-8".
		final var b = (flag ? first : second).getBytes("UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
	}
}
// === end ===

// === case: literal_charset_overload_widens_checked_exceptions ===
// imports: java.io.File
// imports: java.io.FileNotFoundException
// imports: java.io.PrintStream
// imports: java.io.PrintWriter
// imports: java.io.UnsupportedEncodingException
// imports: java.util.Formatter
// imports: java.util.Locale
// imports: java.util.Scanner
class InputStandardCharsetsLiteralCharsetOverloadWidensCheckedExceptionsSliceViolation {
	Object fileFormatter(File file) throws FileNotFoundException, UnsupportedEncodingException {
		return new Formatter(file, "UTF-8", Locale.ROOT); // violation (warning) [javaRelease>=10][minSdk>=34]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
	}

	Object filePrintStream(File file) throws FileNotFoundException, UnsupportedEncodingException {
		return new PrintStream(file, "UTF-8"); // violation (warning) [javaRelease>=10][minSdk>=33]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
	}

	Object filePrintWriter(File file) throws FileNotFoundException, UnsupportedEncodingException {
		return new PrintWriter(file, "UTF-8"); // violation (warning) [javaRelease>=10][minSdk>=33]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
	}

	Object fileScanner(File file) {
		try {
			return new Scanner(file, "UTF-8"); // violation (warning) [javaRelease>=10][minSdk>=34]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
		}
		catch (FileNotFoundException e) {
			return null;
		}
	}

	Object nameFormatter() throws FileNotFoundException, UnsupportedEncodingException {
		return new Formatter("out.txt", "UTF-8", Locale.ROOT); // violation (warning) [javaRelease>=10][minSdk>=34]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
	}

	Object namePrintStream() throws FileNotFoundException, UnsupportedEncodingException {
		return new PrintStream("out.txt", "UTF-8"); // violation (warning) [javaRelease>=10][minSdk>=33]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
	}

	Object namePrintWriter() throws FileNotFoundException, UnsupportedEncodingException {
		return new PrintWriter("out.txt", "UTF-8"); // violation (warning) [javaRelease>=10][minSdk>=33]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
	}
}
// === end ===

// === case: literal_classpath_class_named_formatter_skips_name_gate ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathGatedNames
// imports: com.etk2000.checkstyle.testhelpers.ClasspathGatedNames.Formatter
// imports: java.io.File
class InputStandardCharsetsLiteralClasspathClassNamedFormatterSkipsNameGateSliceViolation {
	void m(File file) {
		final var a = new Formatter(file, "UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
		final var b = ClasspathGatedNames.encode("UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
	}
}
// === end ===

// === case: literal_for_name_charset_classpath_supertype_not_reported ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathCharsetHolder
// imports: java.nio.charset.Charset
class InputStandardCharsetsLiteralForNameCharsetClasspathSupertypeNotReportedSliceViolation {
	static class Sub extends ClasspathCharsetHolder {
		Object lookup() {
			return Charset.forName("UTF-8");
		}
	}
}
// === end ===

// === case: literal_for_name_charset_enum_constant_not_reported ===
// imports: java.nio.charset.Charset
class InputStandardCharsetsLiteralForNameCharsetEnumConstantNotReportedSliceViolation {
	enum Lookup {
		Charset;

		Object forName(String name) {
			return name;
		}

		Object lookup() {
			return Charset.forName("UTF-8");
		}
	}
}
// === end ===

// === case: literal_for_name_charset_pattern_flow_scope_not_reported ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathForName
// imports: java.nio.charset.Charset
class InputStandardCharsetsLiteralForNameCharsetPatternFlowScopeNotReportedSliceViolation {
	Object lookup(Object o) {
		if (!(o instanceof ClasspathForName Charset))
			return null;
		return Charset.forName("UTF-8");
	}
}
// === end ===

// === case: literal_for_name_inherited_from_same_file_superclass ===
// imports: java.nio.charset.Charset
// imports: static java.nio.charset.Charset.forName
class InputStandardCharsetsLiteralForNameInheritedFromSameFileSuperclassSliceViolation {
	static class Base {
		static class Charset {
			static Object forName(String name) {
				return name;
			}
		}

		static class StandardCharsets {
			static final Object UTF_8 = "shim";
		}

		static Object forName(String name) {
			return name;
		}
	}

	static class Middle extends Base {
	}

	static class Derived extends Middle {
		Object bareForName() {
			return forName("UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
		}

		Object memberType() {
			return Charset.forName("UTF-8");
		}

		byte[] standardCharsetsMember(String s) throws Exception {
			return s.getBytes("UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
		}
	}
}
// === end ===

// === case: literal_for_name_near_misses ===
// imports: java.nio.charset.Charset
// imports: java.nio.charset.StandardCharsets
class InputStandardCharsetsLiteralForNameNearMissesSliceViolation {
	void m(Charset fallback) {
		final var a = Charset.forName("UTF-8", StandardCharsets.US_ASCII); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
		final var b = fallback.forName("UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
		final var c = Charset.<String>forName("UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
	}
}
// === end ===

// === case: literal_for_name_qualified_by_enclosing_class ===
// imports: java.nio.charset.Charset
class InputStandardCharsetsLiteralForNameQualifiedByEnclosingClassSliceViolation {
	static class Charset {
		static Object forName(String name) {
			return name;
		}
	}

	Object m() {
		return InputStandardCharsetsLiteralForNameQualifiedByEnclosingClassSliceViolation.Charset.forName("UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
	}

	Object n() {
		return java.nio.charset.Charset.defaultCharset().forName("UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
	}
}
// === end ===

// === case: literal_for_name_shadowed_by_local_class_in_outer_block_not_reported ===
// imports: java.nio.charset.Charset
class InputStandardCharsetsLiteralForNameShadowedByLocalClassInOuterBlockNotReportedSliceViolation {
	Object m(boolean flag) {
		class Charset {
			static Object forName(String name) {
				return name;
			}
		}

		if (flag) {
			System.out.println(flag);
			return Charset.forName("UTF-8");
		}
		return new Charset();
	}
}
// === end ===

// === case: literal_for_name_shadowed_by_local_class_not_reported ===
// imports: java.nio.charset.Charset
class InputStandardCharsetsLiteralForNameShadowedByLocalClassNotReportedSliceViolation {
	Object declaredBefore() {
		class Charset {
			static Object forName(String name) {
				return name;
			}
		}

		return Charset.forName("UTF-8");
	}

	Object insideIt() {
		class Charset {
			static Object forName(String name) {
				return name;
			}

			Object get() {
				return Charset.forName("UTF-8");
			}
		}

		return new Charset().get();
	}
}
// === end ===

// === case: literal_for_name_shadowed_by_member_type_kinds_not_reported ===
// imports: java.nio.charset.Charset
class InputStandardCharsetsLiteralForNameShadowedByMemberTypeKindsNotReportedSliceViolation {
	static class EnumMember {
		enum Charset {
			A;

			static Object forName(String name) {
				return name;
			}
		}

		Object m() {
			return Charset.forName("UTF-8");
		}
	}

	static class InterfaceMember {
		interface Charset {
			static Object forName(String name) {
				return name;
			}
		}

		Object m() {
			return Charset.forName("UTF-8");
		}
	}

	static class RecordMember {
		record Charset() {
			static Object forName(String name) {
				return name;
			}
		}

		Object m() {
			return Charset.forName("UTF-8");
		}
	}
}
// === end ===

// === case: literal_for_name_shadowed_from_outer_class_not_reported ===
// imports: java.nio.charset.Charset
class InputStandardCharsetsLiteralForNameShadowedFromOuterClassNotReportedSliceViolation {
	static class Charset {
		static Object forName(String name) {
			return name;
		}
	}

	static class Inner {
		Object m() {
			return Charset.forName("UTF-8");
		}
	}
}
// === end ===

// === case: literal_for_name_shadowed_in_anonymous_class_body ===
// imports: java.nio.charset.Charset
// imports: static java.nio.charset.Charset.forName
class InputStandardCharsetsLiteralForNameShadowedInAnonymousClassBodySliceViolation {
	final Runnable runnable = new Runnable() {
		Charset forName(String name) {
			return Charset.defaultCharset();
		}

		@Override
		public void run() {
			System.out.println(forName("UTF-8")); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
		}
	};
}
// === end ===

// === case: literal_for_name_shadowed_in_enum_constant_body_not_reported ===
// imports: java.nio.charset.Charset
enum InputStandardCharsetsLiteralForNameShadowedInEnumConstantBodyNotReportedSliceViolation {
	A {
		static class Charset {
			static Object forName(String name) {
				return name;
			}
		}

		@Override
		Object charset() {
			return Charset.forName("UTF-8");
		}
	};

	abstract Object charset();
}
// === end ===

// === case: literal_for_name_static_import_shadowed_by_method ===
// imports: java.nio.charset.Charset
// imports: static java.nio.charset.Charset.forName
class InputStandardCharsetsLiteralForNameStaticImportShadowedByMethodSliceViolation {
	static Charset forName(String name) {
		return Charset.defaultCharset();
	}

	Charset m() {
		return forName("UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
	}
}
// === end ===

// === case: literal_for_name_user_charset_class_not_reported ===
// imports: java.nio.charset.Charset
class InputStandardCharsetsLiteralForNameUserCharsetClassNotReportedSliceViolation {
	static class Charset {
		static Charset forName(String name) {
			return new Charset();
		}
	}

	Charset m() {
		return Charset.forName("UTF-8");
	}
}
// === end ===

// === case: literal_for_name_variable_named_charset_not_reported ===
// imports: java.nio.charset.Charset
class InputStandardCharsetsLiteralForNameVariableNamedCharsetNotReportedSliceViolation {
	Charset m(Charset Charset) {
		return Charset.forName("UTF-8");
	}
}
// === end ===

// === case: literal_formatter_shadowed_by_member_class_keeps_name_gate ===
// imports: java.io.File
class InputStandardCharsetsLiteralFormatterShadowedByMemberClassKeepsNameGateSliceViolation {
	static class Formatter {
		Formatter(File file, String name) {
		}
	}

	void m(File file) {
		final var a = new Formatter(file, "UTF-8"); // violation (warning) [javaRelease>=10][minSdk>=34]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
	}
}
// === end ===

// === case: literal_names_taken_by_fields_and_locals ===
// imports: java.nio.charset.Charset
// imports: java.util.List
class InputStandardCharsetsLiteralNamesTakenByFieldsAndLocalsSliceViolation {
	static class CharsetField {
		Charset Charset;

		Object m() {
			return Charset.forName("UTF-8");
		}
	}

	static class StandardCharsetsField {
		final Object StandardCharsets = "field";

		byte[] m(String s) throws Exception {
			return s.getBytes("UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
		}
	}

	Object charsetVarLocal(List<Charset> charsets) {
		final var Charset = charsets.getLast();
		return Charset.forName("UTF-8");
	}

	byte[] standardCharsetsLocal(String s) throws Exception {
		final Object StandardCharsets = "local";
		return s.getBytes("UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
	}

	byte[] standardCharsetsVarLocal(String s, List<Object> values) throws Exception {
		final var StandardCharsets = values.getLast();
		return s.getBytes("UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
	}
}
// === end ===

// === case: literal_package_name_shadowed_by_a_variable ===
class InputStandardCharsetsLiteralPackageNameShadowedByAVariableSliceViolation {
	static class Encoder {
		String encode(String s, String charset) {
			return s;
		}
	}

	static class FieldHolder {
		Root java;

		void m() {
			final var a = java.net.URLEncoder.encode("x", "UTF-8"); // violation (warning) [javaRelease>=10][minSdk>=33]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
		}
	}

	static class Net {
		Encoder URLEncoder;
	}

	static class ParameterHolder {
		void m(Root java) {
			final var a = java.net.URLEncoder.encode("x", "UTF-8"); // violation (warning) [javaRelease>=10][minSdk>=33]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
		}
	}

	static class Root {
		Net net;
	}
}
// === end ===

// === case: literal_plain_string_parameters ===
// imports: java.io.File
// imports: java.nio.charset.Charset
// imports: java.util.Formatter
class InputStandardCharsetsLiteralPlainStringParametersSliceViolation {
	void consume(String name) {
	}

	void m(File file, String name) throws Exception {
		final var a = Charset.isSupported("UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
		final var b = new IllegalArgumentException("UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
		consume("UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
		System.out.println("UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
		final var c = name.equals("UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
		final var d = new Formatter(file, "UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
		final var e = name.startsWith("UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
		final var f = Charset.isSupported("latin1"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.ISO_8859_1' instead of the charset name "latin1" where a 'Charset' overload accepts it.
		final var g = new <String>StringBuilder("UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
	}
}
// === end ===

// === case: literal_resolved_class_without_charset_overload_skips_name_gate ===
// imports: java.io.ByteArrayOutputStream
// imports: java.io.PrintStream
// imports: java.io.PrintWriter
// imports: java.net.URLDecoder
// imports: java.net.URLEncoder
// imports: java.util.Objects
// imports: java.util.Properties
// imports: java.util.Scanner
class InputStandardCharsetsLiteralResolvedClassWithoutCharsetOverloadSkipsNameGateSliceViolation {
	void m(Object value, Properties properties) throws Exception {
		final var a = new PrintStream("UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
		final var b = new PrintWriter("UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
		final var c = new Scanner("UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
		final var d = URLEncoder.encode("UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
		final var e = URLDecoder.decode("UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
		final var f = Objects.toString(value, "UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
		properties.storeToXML(new ByteArrayOutputStream(), "UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
	}
}
// === end ===

// === case: literal_standard_charsets_classpath_supertype ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathStandardCharsetsHolder
class InputStandardCharsetsLiteralStandardCharsetsClasspathSupertypeSliceViolation {
	static class Leaf extends Middle {
		byte[] encode(String s) throws Exception {
			return s.getBytes("UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
		}
	}

	static class Middle extends ClasspathStandardCharsetsHolder {}

	static class Sub extends ClasspathStandardCharsetsHolder {
		class Inner {
			byte[] encode(String s) throws Exception {
				return s.getBytes("UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
			}
		}

		byte[] encode(String s) throws Exception {
			return s.getBytes("UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
		}
	}

	Object anonymous() {
		return new ClasspathStandardCharsetsHolder() {
			byte[] encode(String s) throws Exception {
				return s.getBytes("UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
			}
		};
	}
}
// === end ===

// === case: literal_standard_charsets_enum_constant ===
class InputStandardCharsetsLiteralStandardCharsetsEnumConstantSliceViolation {
	enum Names {
		StandardCharsets,
		WithBody {
			@Override
			byte[] encode(String s) throws Exception {
				return s.getBytes("UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
			}
		};

		byte[] encode(String s) throws Exception {
			return s.getBytes("UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
		}
	}
}
// === end ===

// === case: literal_standard_charsets_member_annotation ===
class InputStandardCharsetsLiteralStandardCharsetsMemberAnnotationSliceViolation {
	@interface StandardCharsets {}

	byte[] m(String s) throws Exception {
		return s.getBytes("UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
	}
}
// === end ===

// === case: literal_standard_charsets_name_taken ===
// imports: java.nio.charset.Charset
class InputStandardCharsetsLiteralStandardCharsetsNameTakenSliceViolation {
	static final class StandardCharsets {
		static final Charset UTF_8 = Charset.forName("UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
	}

	byte[] m(String s) throws Exception {
		return s.getBytes("UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
	}
}
// === end ===

// === case: literal_standard_charsets_patterns ===
class InputStandardCharsetsLiteralStandardCharsetsPatternsSliceViolation {
	record Box(Object value) {}

	byte[] conservativeElseOfPositive(Object o, String s) throws Exception {
		if (o instanceof String StandardCharsets)
			System.out.println(StandardCharsets);
		else
			return s.getBytes("UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
		return new byte[0];
	}

	byte[] conservativeOtherCase(Object o, String s) throws Exception {
		return switch (o) {
			case String StandardCharsets -> new byte[0];
			default -> s.getBytes("UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
		};
	}

	byte[] flowScope(Object o, String s) throws Exception {
		if (!(o instanceof String StandardCharsets))
			return new byte[0];
		return s.getBytes("UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
	}

	byte[] recordPatternInIf(Object o, String s) throws Exception {
		if (o instanceof Box(Object StandardCharsets))
			return s.getBytes("UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
		return new byte[0];
	}

	byte[] switchGuard(Object o, String s) throws Exception {
		return switch (o) {
			case String StandardCharsets when s.isEmpty() -> s.getBytes("UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
			default -> new byte[0];
		};
	}

	byte[] switchRecordPattern(Object o, String s) throws Exception {
		return switch (o) {
			case Box(Object StandardCharsets) -> s.getBytes("UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
			default -> new byte[0];
		};
	}

	byte[] switchTypePattern(Object o, String s) throws Exception {
		return switch (o) {
			case String StandardCharsets -> s.getBytes("UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
			default -> new byte[0];
		};
	}

	byte[] ternary(Object o, String s) throws Exception {
		return o instanceof String StandardCharsets ? s.getBytes("UTF-8") : new byte[0]; // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
	}
}
// === end ===

// === case: literal_standard_charsets_qualified_classpath_supertype ===
class InputStandardCharsetsLiteralStandardCharsetsQualifiedClasspathSupertypeSliceViolation {
	static class Qualified extends com.etk2000.checkstyle.testhelpers.ClasspathStandardCharsetsHolder {
		byte[] encode(String s) throws Exception {
			return s.getBytes("UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
		}
	}
}
// === end ===

// === case: literal_standard_charsets_supertype_through_wildcard_import ===
// imports: com.etk2000.checkstyle.testhelpers.*
class InputStandardCharsetsLiteralStandardCharsetsSupertypeThroughWildcardImportSliceViolation {
	static class Sub extends ClasspathStandardCharsetsHolder {
		byte[] encode(String s) throws Exception {
			return s.getBytes("UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
		}
	}
}
// === end ===

// === case: literal_standard_charsets_type_parameter ===
class InputStandardCharsetsLiteralStandardCharsetsTypeParameterSliceViolation {
	static class Generic<StandardCharsets> {
		byte[] m(String s) throws Exception {
			return s.getBytes("UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
		}
	}

	<StandardCharsets> byte[] m(String s) throws Exception {
		return s.getBytes("UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
	}
}
// === end ===

// === case: literal_standard_charsets_variable_in_scope ===
class InputStandardCharsetsLiteralStandardCharsetsVariableInScopeSliceViolation {
	byte[] m(String s, Object StandardCharsets) throws Exception {
		return s.getBytes("UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
	}
}
// === end ===

// === case: literal_unresolvable_receivers ===
// imports: java.io.ByteArrayOutputStream
// imports: java.util.Properties
// imports: static java.net.URLEncoder.encode
class InputStandardCharsetsLiteralUnresolvableReceiversSliceViolation {
	static class MyProperties extends Properties {
	}

	void m(UnknownType unknown) throws Exception {
		final var a = encode("x", "UTF-8"); // violation (warning) [javaRelease>=10][minSdk>=33]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
		new MyProperties().storeToXML(new ByteArrayOutputStream(), null, "UTF-8"); // violation (warning) [javaRelease>=10][minSdk>=35]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
		final var b = new Thread("UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
		unknown.call("UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
	}
}
// === end ===

// === case: literal_unresolvable_receivers_newer_overloads ===
// imports: java.util.Formatter
// imports: java.util.Locale
// imports: java.util.Scanner
class InputStandardCharsetsLiteralUnresolvableReceiversNewerOverloadsSliceViolation {
	void m(UnknownType unknown) throws Exception {
		final var a = unknown.toString("UTF-8"); // violation (warning) [javaRelease>=10][minSdk>=33]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
		final var b = new Scanner(unknown, "UTF-8"); // violation (warning) [javaRelease>=10][minSdk>=34]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
		final var c = new Formatter(unknown, "UTF-8", Locale.ROOT); // violation (warning) [javaRelease>=10][minSdk>=34]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
	}
}
// === end ===

// === case: literal_unresolved_constructor_keeps_name_gate ===
// imports: com.nonexistent.Formatter
// imports: com.nonexistent.PrintStream
// imports: com.nonexistent.Scanner
// imports: java.io.File
class InputStandardCharsetsLiteralUnresolvedConstructorKeepsNameGateSliceViolation {
	void m(File file) {
		final var a = new Formatter(file, "UTF-8"); // violation (warning) [javaRelease>=10][minSdk>=34]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
		final var b = new PrintStream("UTF-8"); // violation (warning) [javaRelease>=10][minSdk>=33]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
		final var c = new Scanner("UTF-8"); // violation (warning) [javaRelease>=10][minSdk>=34]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
	}
}
// === end ===