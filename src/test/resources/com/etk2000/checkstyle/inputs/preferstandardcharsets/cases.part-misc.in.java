package com.etk2000.checkstyle.inputs.preferstandardcharsets;

// === case: anon_inherited_string_field ===
// skip-reason: cannot replace the charset name: the violation names a String variable, not a charset literal
// imports: java.io.UnsupportedEncodingException
class InputStandardCharsetsAnonInheritedStringFieldSliceViolation {
	static class Base {
		static final String CHARSET_NAME = "UTF-8";
	}

	Base holder = new Base() {
		String decode(byte[] data) throws UnsupportedEncodingException {
			return new String(data, CHARSET_NAME); // violation [javaRelease>=7][minSdk>=19]: Use a 'StandardCharsets' constant instead of String variable 'CHARSET_NAME'.
		}
	};
}
// === end ===

// === case: anon_var_from_inherited_method ===
// skip-reason: cannot replace the charset name: the violation names a String variable, not a charset literal
// imports: java.io.UnsupportedEncodingException
class InputStandardCharsetsAnonVarFromInheritedMethodSliceViolation {
	static class Base {
		String charsetName() {
			return "UTF-8";
		}
	}

	Base holder = new Base() {
		String decode(byte[] data) throws UnsupportedEncodingException {
			final var name = charsetName();
			return new String(data, name); // violation [javaRelease>=7][minSdk>=19]: Use a 'StandardCharsets' constant instead of String variable 'name'.
		}
	};
}
// === end ===

// === case: builtin_functions ===
// imports: java.io.ByteArrayInputStream
// imports: java.io.ByteArrayOutputStream
// imports: java.io.File
// imports: java.io.InputStreamReader
// imports: java.io.OutputStreamWriter
// imports: java.io.PrintStream
// imports: java.io.PrintWriter
// imports: java.net.URLDecoder
// imports: java.net.URLEncoder
// imports: java.nio.charset.Charset
// imports: java.util.Scanner
class InputStandardCharsetsBuiltinFunctionsSliceViolation {
	void m(byte[] data, File file) throws Exception {
		final var a = "hello".getBytes("UTF-8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of "UTF-8".
		final var b = new String(data, "UTF-8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of "UTF-8".
		final var c = new String(data, 0, 1, "UTF-8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of "UTF-8".
		final var d = new InputStreamReader(new ByteArrayInputStream(data), "UTF-8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of "UTF-8".
		final var e = new OutputStreamWriter(new ByteArrayOutputStream(), "UTF-8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of "UTF-8".
		final var f = Charset.forName("UTF-8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of 'Charset.forName("UTF-8")'.
		final var g = URLEncoder.encode("hello", "UTF-8"); // violation [javaRelease>=10][minSdk>=33]: Use 'StandardCharsets.UTF_8' instead of "UTF-8".
		final var h = URLDecoder.decode("hello", "UTF-8"); // violation [javaRelease>=10][minSdk>=33]: Use 'StandardCharsets.UTF_8' instead of "UTF-8".
		final var i = new ByteArrayOutputStream().toString("UTF-8"); // violation [javaRelease>=10][minSdk>=33]: Use 'StandardCharsets.UTF_8' instead of "UTF-8".
		final var j = new PrintStream(file, "UTF-8"); // violation (warning) [javaRelease>=10][minSdk>=33]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
		final var k = new PrintStream(new ByteArrayOutputStream(), true, "UTF-8"); // violation [javaRelease>=10][minSdk>=33]: Use 'StandardCharsets.UTF_8' instead of "UTF-8".
		final var l = new PrintWriter(file, "UTF-8"); // violation (warning) [javaRelease>=10][minSdk>=33]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
		final var m = new Scanner(new ByteArrayInputStream(data), "UTF-8"); // violation [javaRelease>=10][minSdk>=34]: Use 'StandardCharsets.UTF_8' instead of "UTF-8".
		final var n = new <String>String(data, "UTF-8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of "UTF-8".
		final var o = new <String>ByteArrayOutputStream().toString("UTF-8"); // violation [javaRelease>=10][minSdk>=33]: Use 'StandardCharsets.UTF_8' instead of "UTF-8".
	}
}
// === end ===

// === case: charset_api_33_file_name_and_channel_shapes ===
// imports: java.io.PrintStream
// imports: java.io.PrintWriter
// imports: java.nio.channels.Channels
// imports: java.nio.channels.ReadableByteChannel
// imports: java.nio.channels.WritableByteChannel
class InputStandardCharsetsCharsetApi33FileNameAndChannelShapesSliceViolation {
	void m(ReadableByteChannel in, WritableByteChannel out) throws Exception {
		final var a = new PrintStream("out.txt", "UTF-8"); // violation (warning) [javaRelease>=10][minSdk>=33]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
		final var b = new PrintWriter("out.txt", "UTF-8"); // violation (warning) [javaRelease>=10][minSdk>=33]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
		final var c = Channels.newReader(in, "UTF-8"); // violation [javaRelease>=11][minSdk>=33]: Use 'StandardCharsets.UTF_8' instead of "UTF-8".
		final var d = Channels.newWriter(out, "UTF-8"); // violation [javaRelease>=11][minSdk>=33]: Use 'StandardCharsets.UTF_8' instead of "UTF-8".
	}
}
// === end ===

// === case: charset_api_34_formatter_and_scanner_shapes ===
// imports: java.io.ByteArrayOutputStream
// imports: java.io.File
// imports: java.nio.channels.ReadableByteChannel
// imports: java.nio.file.Path
// imports: java.util.Formatter
// imports: java.util.Locale
// imports: java.util.Scanner
class InputStandardCharsetsCharsetApi34FormatterAndScannerShapesSliceViolation {
	void m(File file, ReadableByteChannel channel, Path path) throws Exception {
		final var a = new Formatter(file, "UTF-8", Locale.ROOT); // violation (warning) [javaRelease>=10][minSdk>=34]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
		final var b = new Formatter(new ByteArrayOutputStream(), "UTF-8", Locale.ROOT); // violation [javaRelease>=10][minSdk>=34]: Use 'StandardCharsets.UTF_8' instead of "UTF-8".
		final var c = new Formatter("out.txt", "UTF-8", Locale.ROOT); // violation (warning) [javaRelease>=10][minSdk>=34]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
		final var d = new Scanner(file, "UTF-8"); // violation (warning) [javaRelease>=10][minSdk>=34]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
		final var e = new Scanner(channel, "UTF-8"); // violation [javaRelease>=10][minSdk>=34]: Use 'StandardCharsets.UTF_8' instead of "UTF-8".
		final var f = new Scanner(path, "UTF-8"); // violation [javaRelease>=10][minSdk>=34]: Use 'StandardCharsets.UTF_8' instead of "UTF-8".
	}
}
// === end ===

// === case: charset_api_35_store_to_xml ===
// imports: java.io.ByteArrayOutputStream
// imports: java.security.AuthProvider
// imports: java.security.Provider
// imports: java.util.Properties
class InputStandardCharsetsCharsetApi35StoreToXmlSliceViolation {
	void m(Properties props, java.util.Properties qualified, Provider provider, AuthProvider authProvider) throws Exception {
		final var out = new ByteArrayOutputStream();
		props.storeToXML(out, null, "UTF-8"); // violation [javaRelease>=10][minSdk>=35]: Use 'StandardCharsets.UTF_8' instead of "UTF-8".
		qualified.storeToXML(out, null, "UTF-8"); // violation [javaRelease>=10][minSdk>=35]: Use 'StandardCharsets.UTF_8' instead of "UTF-8".
		provider.storeToXML(out, null, "UTF-8"); // violation [javaRelease>=10][minSdk>=35]: Use 'StandardCharsets.UTF_8' instead of "UTF-8".
		authProvider.storeToXML(out, null, "UTF-8"); // violation [javaRelease>=10][minSdk>=35]: Use 'StandardCharsets.UTF_8' instead of "UTF-8".
		new Properties().storeToXML(out, null, "UTF-8"); // violation [javaRelease>=10][minSdk>=35]: Use 'StandardCharsets.UTF_8' instead of "UTF-8".
	}
}
// === end ===

// === case: charset_api_35_store_to_xml_output_stream_parameter ===
// imports: java.io.OutputStream
// imports: java.util.Properties
class InputStandardCharsetsCharsetApi35StoreToXmlOutputStreamParameterSliceViolation {
	void m(Properties props, OutputStream out) throws Exception {
		props.storeToXML(out, null, "UTF-8"); // violation [javaRelease>=10][minSdk>=35]: Use 'StandardCharsets.UTF_8' instead of "UTF-8".
	}
}
// === end ===

// === case: charset_api_gated_qualified_and_type_argument_calls ===
// multi-fix-expected
// imports: java.io.ByteArrayInputStream
// imports: java.io.File
// imports: java.io.PrintStream
class InputStandardCharsetsCharsetApiGatedQualifiedAndTypeArgumentCallsSliceViolation {
	void m(byte[] data, File file) throws Exception {
		final var a = new <String>PrintStream(file, "UTF-8"); // violation (warning) [javaRelease>=10][minSdk>=33]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
		final var b = new java.util.Scanner(new ByteArrayInputStream(data), "UTF-8"); // violation [javaRelease>=10][minSdk>=34]: Use 'StandardCharsets.UTF_8' instead of "UTF-8".
		final var c = java.net.URLEncoder.encode("x", "UTF-8"); // violation [javaRelease>=10][minSdk>=33]: Use 'StandardCharsets.UTF_8' instead of "UTF-8".
		final var d = new java.io.InputStreamReader(new ByteArrayInputStream(data), "UTF-8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of "UTF-8".
	}
}
// === end ===

// === case: enum_constant_string_field ===
// skip-reason: cannot replace the charset name: the violation names a String variable, not a charset literal
// imports: java.io.UnsupportedEncodingException
enum InputStandardCharsetsEnumConstantStringFieldSliceViolation {
	A {
		@Override
		String decode(byte[] data) throws UnsupportedEncodingException {
			return new String(data, charsetName); // violation [javaRelease>=7][minSdk>=19]: Use a 'StandardCharsets' constant instead of String variable 'charsetName'.
		}
	};

	final String charsetName = "UTF-8";

	String decode(byte[] data) throws UnsupportedEncodingException {
		return null;
	}
}
// === end ===

// === case: fq_string_local ===
// skip-reason: cannot replace the charset name: the violation names a String variable, not a charset literal
// imports: java.net.URLEncoder
class InputStandardCharsetsFqStringLocalSliceViolation {
	void m(byte[] data) throws Exception {
		final java.lang.String encoding = "UTF-8";
		final var a = "hello".getBytes(encoding); // violation [javaRelease>=7][minSdk>=19]: Use a 'StandardCharsets' constant instead of String variable 'encoding'.
		final var b = new String(data, encoding); // violation [javaRelease>=7][minSdk>=19]: Use a 'StandardCharsets' constant instead of String variable 'encoding'.
		final var c = URLEncoder.encode("hello", encoding); // violation [javaRelease>=10][minSdk>=33]: Use a 'StandardCharsets' constant instead of String variable 'encoding'.
	}
}
// === end ===

// === case: fq_string_parameter ===
// skip-reason: cannot replace the charset name: the violation names a String variable, not a charset literal
// imports: java.net.URLDecoder
class InputStandardCharsetsFqStringParameterSliceViolation {
	void m(byte[] data, java.lang.String encoding) throws Exception {
		final var a = "hello".getBytes(encoding); // violation [javaRelease>=7][minSdk>=19]: Use a 'StandardCharsets' constant instead of String variable 'encoding'.
		final var b = new String(data, encoding); // violation [javaRelease>=7][minSdk>=19]: Use a 'StandardCharsets' constant instead of String variable 'encoding'.
		final var c = URLDecoder.decode("hello", encoding); // violation [javaRelease>=10][minSdk>=33]: Use a 'StandardCharsets' constant instead of String variable 'encoding'.
	}
}
// === end ===

// === case: iso_8859_1 ===
class InputStandardCharsetsIso88591SliceViolation {
	void m(String s) throws Exception {
		final var bytes = s.getBytes("ISO-8859-1"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.ISO_8859_1' instead of "ISO-8859-1".
	}
}
// === end ===

// === case: iso_8859_1_latin1 ===
class InputStandardCharsetsIso88591Latin1SliceViolation {
	void m(String s) throws Exception {
		final var bytes = s.getBytes("latin1"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.ISO_8859_1' instead of "latin1".
	}
}
// === end ===

// === case: other_charsets ===
class InputStandardCharsetsOtherCharsetsSliceViolation {
	void m() throws Exception {
		final var a = "test".getBytes("ISO-8859-1"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.ISO_8859_1' instead of "ISO-8859-1".
		final var b = "test".getBytes("latin1"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.ISO_8859_1' instead of "latin1".
		final var c = "test".getBytes("US-ASCII"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.US_ASCII' instead of "US-ASCII".
		final var d = "test".getBytes("ASCII"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.US_ASCII' instead of "ASCII".
		final var e = "test".getBytes("UTF-16"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_16' instead of "UTF-16".
		final var f = "test".getBytes("UTF-16BE"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_16BE' instead of "UTF-16BE".
		final var g = "test".getBytes("UTF-16LE"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_16LE' instead of "UTF-16LE".
	}
}
// === end ===

// === case: reflected_call_other_args_scanned ===
// imports: java.io.PrintStream
// imports: java.net.URLEncoder
class InputStandardCharsetsReflectedCallOtherArgsScannedSliceViolation {
	void m(String encoding) throws Exception {
		final var a = URLEncoder.encode("UTF-8", "UTF-8"); // violation (warning) [javaRelease>=10][minSdk>=33]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it. // violation [javaRelease>=10][minSdk>=33]: Use 'StandardCharsets.UTF_8' instead of "UTF-8".
		final var b = new PrintStream("UTF-8", "UTF-8"); // violation (warning) [javaRelease>=10][minSdk>=33]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it. // violation (warning) [javaRelease>=10][minSdk>=33]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
		final var c = URLEncoder.encode(encoding, "UTF-8"); // violation [javaRelease>=10][minSdk>=33]: Use 'StandardCharsets.UTF_8' instead of "UTF-8".
	}
}
// === end ===

// === case: resource_receiver_charset_literal ===
// imports: java.io.ByteArrayOutputStream
class InputStandardCharsetsResourceReceiverCharsetLiteralSliceViolation {
	void m() throws Exception {
		try (var out = new ByteArrayOutputStream()) {
			final var s = out.toString("UTF-8"); // violation [javaRelease>=10][minSdk>=33]: Use 'StandardCharsets.UTF_8' instead of "UTF-8".
		}
	}
}
// === end ===

// === case: resource_receiver_string_charset ===
// skip-reason: cannot replace the charset name: the violation names a String variable, not a charset literal
// imports: java.io.ByteArrayOutputStream
class InputStandardCharsetsResourceReceiverStringCharsetSliceViolation {
	void m(String encoding) throws Exception {
		try (var out = new ByteArrayOutputStream()) {
			final var s = out.toString(encoding); // violation [javaRelease>=10][minSdk>=33]: Use a 'StandardCharsets' constant instead of String variable 'encoding'.
		}
	}
}
// === end ===

// === case: specific_boxed_argument_of_a_widening_overload_warns ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathCharsetCountOverloads
// imports: java.io.UnsupportedEncodingException
class InputStandardCharsetsSpecificBoxedArgumentOfAWideningOverloadWarnsSliceViolation {
	void boxed(Integer count) throws UnsupportedEncodingException {
		ClasspathCharsetCountOverloads.write(count, "UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
	}

	void primitive(int count) throws UnsupportedEncodingException {
		ClasspathCharsetCountOverloads.write(count, "UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
	}
}
// === end ===

// === case: specific_caught_by_an_encoding_catch ===
// imports: java.io.IOException
// imports: java.io.InputStream
// imports: java.io.InputStreamReader
// imports: java.io.UnsupportedEncodingException
class InputStandardCharsetsSpecificCaughtByAnEncodingCatchSliceViolation {
	Object fullyQualified(byte[] data) {
		try {
			return new String(data, "UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
		}
		catch (java.io.UnsupportedEncodingException e) {
			return null;
		}
	}

	Object innerCatchBody(byte[] data) {
		try {
			try {
				return data.clone();
			}
			catch (IllegalStateException e) {
				return new String(data, "UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
			}
		}
		catch (UnsupportedEncodingException e) {
			return null;
		}
	}

	Object innerFinallyBody(byte[] data) {
		try {
			try {
				System.out.println(data.length);
			}
			finally {
				System.out.println(new String(data, "UTF-8")); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
			}
			return null;
		}
		catch (UnsupportedEncodingException e) {
			return null;
		}
	}

	Object ioException(InputStream in) {
		try {
			return new InputStreamReader(in, "UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
		}
		catch (IOException e) {
			return null;
		}
	}

	Object multiCatch(byte[] data) {
		try {
			return new String(data, "UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
		}
		catch (IllegalStateException | UnsupportedEncodingException e) {
			return null;
		}
	}

	Object multiCatchFirst(byte[] data) {
		try {
			return new String(data, "UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
		}
		catch (UnsupportedEncodingException | IllegalStateException e) {
			return null;
		}
	}

	Object multiCatchOfThree(byte[] data) {
		try {
			return new String(data, "UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
		}
		catch (UnsupportedEncodingException | IllegalStateException | IllegalArgumentException e) {
			return null;
		}
	}

	Object multiCatchQualified(byte[] data) {
		try {
			return new String(data, "UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
		}
		catch (IllegalStateException | java.io.UnsupportedEncodingException e) {
			return null;
		}
	}

	Object nestedTry(byte[] data) {
		try {
			try {
				return new String(data, "UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
			}
			finally {
				System.out.println(data.length);
			}
		}
		catch (UnsupportedEncodingException e) {
			return null;
		}
	}

	Object resource(InputStream in) {
		try (var reader = new InputStreamReader(in, "UTF-8")) { // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
			return reader.read();
		}
		catch (IOException e) {
			return null;
		}
	}

	Object secondCatch(byte[] data) {
		try {
			return new String(data, "UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
		}
		catch (IllegalStateException e) {
			return null;
		}
		catch (UnsupportedEncodingException e) {
			return data;
		}
	}

	Object simple(byte[] data) {
		try {
			return new String(data, "UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
		}
		catch (UnsupportedEncodingException e) {
			return null;
		}
	}
}
// === end ===

// === case: specific_literal_on_continuation_line ===
// imports: java.io.ByteArrayInputStream
// imports: java.io.InputStreamReader
class InputStandardCharsetsSpecificLiteralOnContinuationLineSliceViolation {
	void m(byte[] payloadBytesReadFromTheIncomingConnection) throws Exception {
		final var reader = new InputStreamReader(
				new ByteArrayInputStream(payloadBytesReadFromTheIncomingConnection, 0, payloadBytesReadFromTheIncomingConnection.length),
				"UTF-8" // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of "UTF-8".
		);
	}
}
// === end ===

// === case: specific_not_caught_by_an_encoding_catch ===
// imports: java.io.UnsupportedEncodingException
class InputStandardCharsetsSpecificNotCaughtByAnEncodingCatchSliceViolation {
	Object broadCatch(byte[] data) {
		try {
			return new String(data, "UTF-8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of "UTF-8".
		}
		catch (Exception e) {
			return null;
		}
	}

	Object decode(byte[] data) throws UnsupportedEncodingException {
		return data.clone();
	}

	Object inCatchBody(byte[] data) throws Exception {
		try {
			return decode(data);
		}
		catch (UnsupportedEncodingException e) {
			return new String(data, "UTF-8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of "UTF-8".
		}
	}
}
// === end ===

// === case: specific_quote_in_trailing_comment ===
class InputStandardCharsetsSpecificQuoteInTrailingCommentSliceViolation {
	byte[] m(String s) throws Exception {
		return s.getBytes("UTF-8" /* "US-ASCII" */); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of "UTF-8".
	}
}
// === end ===

// === case: specific_scanner_path_keeps_io_exception ===
// imports: java.io.IOException
// imports: java.nio.file.Path
// imports: java.util.Scanner
class InputStandardCharsetsSpecificScannerPathKeepsIoExceptionSliceViolation {
	Object m(Path path) throws IOException {
		return new Scanner(path, "UTF-8"); // violation [javaRelease>=10][minSdk>=34]: Use 'StandardCharsets.UTF_8' instead of "UTF-8".
	}
}
// === end ===

// === case: specific_two_on_one_line_and_chained ===
class InputStandardCharsetsSpecificTwoOnOneLineAndChainedSliceViolation {
	int m(byte[] data) throws Exception {
		final var a = new String(data, "UTF-8").getBytes("US-ASCII"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of "UTF-8". // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.US_ASCII' instead of "US-ASCII".
		return "a".getBytes("UTF-8").length + "b".getBytes("US-ASCII").length + a.length; // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of "UTF-8". // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.US_ASCII' instead of "US-ASCII".
	}
}
// === end ===

// === case: string_field ===
// skip-reason: cannot replace the charset name: the violation names a String variable, not a charset literal
// imports: java.io.ByteArrayInputStream
// imports: java.io.ByteArrayOutputStream
// imports: java.io.File
// imports: java.io.InputStreamReader
// imports: java.io.OutputStreamWriter
// imports: java.io.PrintStream
// imports: java.io.PrintWriter
// imports: java.net.URLDecoder
// imports: java.net.URLEncoder
// imports: java.util.Scanner
class InputStandardCharsetsStringFieldSliceViolation {
	static final String CHARSET_NAME = "UTF-8";

	void m(byte[] data, File file) throws Exception {
		final var a = "hello".getBytes(CHARSET_NAME); // violation [javaRelease>=7][minSdk>=19]: Use a 'StandardCharsets' constant instead of String variable 'CHARSET_NAME'.
		final var b = new String(data, CHARSET_NAME); // violation [javaRelease>=7][minSdk>=19]: Use a 'StandardCharsets' constant instead of String variable 'CHARSET_NAME'.
		final var c = new String(data, 0, 1, CHARSET_NAME); // violation [javaRelease>=7][minSdk>=19]: Use a 'StandardCharsets' constant instead of String variable 'CHARSET_NAME'.
		final var d = new InputStreamReader(new ByteArrayInputStream(data), CHARSET_NAME); // violation [javaRelease>=7][minSdk>=19]: Use a 'StandardCharsets' constant instead of String variable 'CHARSET_NAME'.
		final var e = new OutputStreamWriter(new ByteArrayOutputStream(), CHARSET_NAME); // violation [javaRelease>=7][minSdk>=19]: Use a 'StandardCharsets' constant instead of String variable 'CHARSET_NAME'.
		final var f = URLEncoder.encode("hello", CHARSET_NAME); // violation [javaRelease>=10][minSdk>=33]: Use a 'StandardCharsets' constant instead of String variable 'CHARSET_NAME'.
		final var g = URLDecoder.decode("hello", CHARSET_NAME); // violation [javaRelease>=10][minSdk>=33]: Use a 'StandardCharsets' constant instead of String variable 'CHARSET_NAME'.
		final var h = new ByteArrayOutputStream().toString(CHARSET_NAME); // violation [javaRelease>=10][minSdk>=33]: Use a 'StandardCharsets' constant instead of String variable 'CHARSET_NAME'.
		final var i = new PrintStream(file, CHARSET_NAME); // violation [javaRelease>=10][minSdk>=33]: Use a 'StandardCharsets' constant instead of String variable 'CHARSET_NAME'.
		final var j = new PrintStream(new ByteArrayOutputStream(), true, CHARSET_NAME); // violation [javaRelease>=10][minSdk>=33]: Use a 'StandardCharsets' constant instead of String variable 'CHARSET_NAME'.
		final var k = new PrintWriter(file, CHARSET_NAME); // violation [javaRelease>=10][minSdk>=33]: Use a 'StandardCharsets' constant instead of String variable 'CHARSET_NAME'.
		final var l = new Scanner(new ByteArrayInputStream(data), CHARSET_NAME); // violation [javaRelease>=10][minSdk>=34]: Use a 'StandardCharsets' constant instead of String variable 'CHARSET_NAME'.
	}
}
// === end ===

// === case: string_local ===
// skip-reason: cannot replace the charset name: the violation names a String variable, not a charset literal
// imports: java.io.ByteArrayInputStream
// imports: java.io.ByteArrayOutputStream
// imports: java.io.File
// imports: java.io.InputStreamReader
// imports: java.io.OutputStreamWriter
// imports: java.io.PrintStream
// imports: java.io.PrintWriter
// imports: java.net.URLDecoder
// imports: java.net.URLEncoder
// imports: java.util.Scanner
class InputStandardCharsetsStringLocalSliceViolation {
	void m(byte[] data, File file) throws Exception {
		final String encoding = "UTF-8";
		final var a = "hello".getBytes(encoding); // violation [javaRelease>=7][minSdk>=19]: Use a 'StandardCharsets' constant instead of String variable 'encoding'.
		final var b = new String(data, encoding); // violation [javaRelease>=7][minSdk>=19]: Use a 'StandardCharsets' constant instead of String variable 'encoding'.
		final var c = new String(data, 0, 1, encoding); // violation [javaRelease>=7][minSdk>=19]: Use a 'StandardCharsets' constant instead of String variable 'encoding'.
		final var d = new InputStreamReader(new ByteArrayInputStream(data), encoding); // violation [javaRelease>=7][minSdk>=19]: Use a 'StandardCharsets' constant instead of String variable 'encoding'.
		final var e = new OutputStreamWriter(new ByteArrayOutputStream(), encoding); // violation [javaRelease>=7][minSdk>=19]: Use a 'StandardCharsets' constant instead of String variable 'encoding'.
		final var f = URLEncoder.encode("hello", encoding); // violation [javaRelease>=10][minSdk>=33]: Use a 'StandardCharsets' constant instead of String variable 'encoding'.
		final var g = URLDecoder.decode("hello", encoding); // violation [javaRelease>=10][minSdk>=33]: Use a 'StandardCharsets' constant instead of String variable 'encoding'.
		final var h = new ByteArrayOutputStream().toString(encoding); // violation [javaRelease>=10][minSdk>=33]: Use a 'StandardCharsets' constant instead of String variable 'encoding'.
		final var i = new PrintStream(file, encoding); // violation [javaRelease>=10][minSdk>=33]: Use a 'StandardCharsets' constant instead of String variable 'encoding'.
		final var j = new PrintStream(new ByteArrayOutputStream(), true, encoding); // violation [javaRelease>=10][minSdk>=33]: Use a 'StandardCharsets' constant instead of String variable 'encoding'.
		final var k = new PrintWriter(file, encoding); // violation [javaRelease>=10][minSdk>=33]: Use a 'StandardCharsets' constant instead of String variable 'encoding'.
		final var l = new Scanner(new ByteArrayInputStream(data), encoding); // violation [javaRelease>=10][minSdk>=34]: Use a 'StandardCharsets' constant instead of String variable 'encoding'.
	}
}
// === end ===

// === case: string_parameter ===
// skip-reason: cannot replace the charset name: the violation names a String variable, not a charset literal
// imports: java.io.ByteArrayInputStream
// imports: java.io.ByteArrayOutputStream
// imports: java.io.File
// imports: java.io.InputStreamReader
// imports: java.io.OutputStreamWriter
// imports: java.io.PrintStream
// imports: java.io.PrintWriter
// imports: java.net.URLDecoder
// imports: java.net.URLEncoder
// imports: java.util.Scanner
class InputStandardCharsetsStringParameterSliceViolation {
	void m(byte[] data, String encoding, File file) throws Exception {
		final var a = "hello".getBytes(encoding); // violation [javaRelease>=7][minSdk>=19]: Use a 'StandardCharsets' constant instead of String variable 'encoding'.
		final var b = new String(data, encoding); // violation [javaRelease>=7][minSdk>=19]: Use a 'StandardCharsets' constant instead of String variable 'encoding'.
		final var c = new String(data, 0, 1, encoding); // violation [javaRelease>=7][minSdk>=19]: Use a 'StandardCharsets' constant instead of String variable 'encoding'.
		final var d = new InputStreamReader(new ByteArrayInputStream(data), encoding); // violation [javaRelease>=7][minSdk>=19]: Use a 'StandardCharsets' constant instead of String variable 'encoding'.
		final var e = new OutputStreamWriter(new ByteArrayOutputStream(), encoding); // violation [javaRelease>=7][minSdk>=19]: Use a 'StandardCharsets' constant instead of String variable 'encoding'.
		final var f = URLEncoder.encode("hello", encoding); // violation [javaRelease>=10][minSdk>=33]: Use a 'StandardCharsets' constant instead of String variable 'encoding'.
		final var g = URLDecoder.decode("hello", encoding); // violation [javaRelease>=10][minSdk>=33]: Use a 'StandardCharsets' constant instead of String variable 'encoding'.
		final var h = new ByteArrayOutputStream().toString(encoding); // violation [javaRelease>=10][minSdk>=33]: Use a 'StandardCharsets' constant instead of String variable 'encoding'.
		final var i = new PrintStream(file, encoding); // violation [javaRelease>=10][minSdk>=33]: Use a 'StandardCharsets' constant instead of String variable 'encoding'.
		final var j = new PrintStream(new ByteArrayOutputStream(), true, encoding); // violation [javaRelease>=10][minSdk>=33]: Use a 'StandardCharsets' constant instead of String variable 'encoding'.
		final var k = new PrintWriter(file, encoding); // violation [javaRelease>=10][minSdk>=33]: Use a 'StandardCharsets' constant instead of String variable 'encoding'.
		final var l = new Scanner(new ByteArrayInputStream(data), encoding); // violation [javaRelease>=10][minSdk>=34]: Use a 'StandardCharsets' constant instead of String variable 'encoding'.
	}
}
// === end ===

// === case: string_variable_new_api_shapes ===
// skip-reason: cannot replace the charset name: the violation names a String variable, not a charset literal
// imports: java.io.ByteArrayOutputStream
// imports: java.io.File
// imports: java.io.PrintStream
// imports: java.nio.channels.Channels
// imports: java.nio.channels.ReadableByteChannel
// imports: java.nio.file.Path
// imports: java.util.Formatter
// imports: java.util.Locale
// imports: java.util.Properties
// imports: java.util.Scanner
class InputStandardCharsetsStringVariableNewApiShapesSliceViolation {
	void m(String encoding, File file, ReadableByteChannel in, Path path, Properties props) throws Exception {
		final var a = new PrintStream("out.txt", encoding); // violation [javaRelease>=10][minSdk>=33]: Use a 'StandardCharsets' constant instead of String variable 'encoding'.
		final var b = Channels.newReader(in, encoding); // violation [javaRelease>=11][minSdk>=33]: Use a 'StandardCharsets' constant instead of String variable 'encoding'.
		final var c = new Formatter(file, encoding, Locale.ROOT); // violation [javaRelease>=10][minSdk>=34]: Use a 'StandardCharsets' constant instead of String variable 'encoding'.
		final var d = new Scanner(path, encoding); // violation [javaRelease>=10][minSdk>=34]: Use a 'StandardCharsets' constant instead of String variable 'encoding'.
		props.storeToXML(new ByteArrayOutputStream(), null, encoding); // violation [javaRelease>=10][minSdk>=35]: Use a 'StandardCharsets' constant instead of String variable 'encoding'.
	}
}
// === end ===

// === case: string_variable_var_alias ===
// skip-reason: cannot replace the charset name: the violation names a String variable, not a charset literal
class InputStandardCharsetsStringVariableVarAliasSliceViolation {
	String m(byte[] data, String charsetName) throws Exception {
		final var name = charsetName;
		return new String(data, name); // violation [javaRelease>=7][minSdk>=19]: Use a 'StandardCharsets' constant instead of String variable 'name'.
	}
}
// === end ===

// === case: supplementary_char_before_literal ===
class InputStandardCharsetsSupplementaryCharBeforeLiteralSliceViolation {
	void m(String s) throws Exception {
		final var bytes = ("𠀀" + s).getBytes("UTF-8"); // violation (warning) [javaRelease>=7][minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
	}
}
// === end ===

// === case: supplementary_char_in_string_receiver ===
class InputStandardCharsetsSupplementaryCharInStringReceiverSliceViolation {
	byte[] m() throws Exception {
		return "𠀀".getBytes("UTF-8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of "UTF-8".
	}
}
// === end ===

// === case: us_ascii ===
class InputStandardCharsetsUsAsciiSliceViolation {
	void m(String s) throws Exception {
		final var bytes = s.getBytes("US-ASCII"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.US_ASCII' instead of "US-ASCII".
	}
}
// === end ===

// === case: us_ascii_short ===
class InputStandardCharsetsUsAsciiShortSliceViolation {
	void m(String s) throws Exception {
		final var bytes = s.getBytes("ASCII"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.US_ASCII' instead of "ASCII".
	}
}
// === end ===

// === case: utf8_alias_canonical ===
class InputStandardCharsetsUtf8CanonicalSliceViolation {
	void m() throws Exception {
		final var a = "hello".getBytes("UTF-8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of "UTF-8".
	}
}
// === end ===

// === case: utf8_alias_capitalized ===
class InputStandardCharsetsUtf8CapitalizedSliceViolation {
	void m(byte[] data) throws Exception {
		final var a = new String(data, "Utf-8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of "Utf-8".
	}
}
// === end ===

// === case: utf8_alias_lowercase_hyphen ===
class InputStandardCharsetsUtf8LowercaseHyphenSliceViolation {
	void m(byte[] data) throws Exception {
		final var a = new String(data, "utf-8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of "utf-8".
	}
}
// === end ===

// === case: utf8_alias_lowercase_no_hyphen ===
class InputStandardCharsetsUtf8LowercaseNoHyphenSliceViolation {
	void m(byte[] data) throws Exception {
		final var a = new String(data, "utf8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of "utf8".
	}
}
// === end ===

// === case: utf8_alias_uppercase_no_hyphen ===
class InputStandardCharsetsUtf8UppercaseNoHyphenSliceViolation {
	void m() throws Exception {
		final var a = "test".getBytes("UTF8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of "UTF8".
	}
}
// === end ===

// === case: utf_16 ===
class InputStandardCharsetsUtf16SliceViolation {
	void m(String s) throws Exception {
		final var bytes = s.getBytes("UTF-16"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_16' instead of "UTF-16".
	}
}
// === end ===

// === case: utf_16_be ===
class InputStandardCharsetsUtf16BeSliceViolation {
	void m(String s) throws Exception {
		final var bytes = s.getBytes("UTF-16BE"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_16BE' instead of "UTF-16BE".
	}
}
// === end ===

// === case: utf_16_le ===
class InputStandardCharsetsUtf16LeSliceViolation {
	void m(String s) throws Exception {
		final var bytes = s.getBytes("UTF-16LE"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_16LE' instead of "UTF-16LE".
	}
}
// === end ===

// === case: utf_8 ===
class InputStandardCharsetsUtf8SliceViolation {
	void m(String s) throws Exception {
		final var bytes = s.getBytes("UTF-8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of "UTF-8".
	}
}
// === end ===

// === case: utf_8_alt ===
class InputStandardCharsetsUtf8AltSliceViolation {
	void m(String s) throws Exception {
		final var bytes = s.getBytes("UTF8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of "UTF8".
	}
}
// === end ===

// === case: utf_8_alt_lc ===
class InputStandardCharsetsUtf8AltLcSliceViolation {
	void m(String s) throws Exception {
		final var bytes = s.getBytes("utf8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of "utf8".
	}
}
// === end ===

// === case: utf_8_cap ===
class InputStandardCharsetsUtf8CapSliceViolation {
	void m(String s) throws Exception {
		final var bytes = s.getBytes("Utf-8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of "Utf-8".
	}
}
// === end ===

// === case: utf_8_lc ===
class InputStandardCharsetsUtf8LcSliceViolation {
	void m(String s) throws Exception {
		final var bytes = s.getBytes("utf-8"); // violation [javaRelease>=7][minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of "utf-8".
	}
}
// === end ===