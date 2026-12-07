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
			return new String(data, CHARSET_NAME);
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
			return new String(data, name);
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
// imports: java.nio.charset.StandardCharsets
// imports: java.util.Scanner
class InputStandardCharsetsBuiltinFunctionsSliceViolation {
	void m(byte[] data, File file) throws Exception {
		final var a = "hello".getBytes(StandardCharsets.UTF_8);
		final var b = new String(data, StandardCharsets.UTF_8);
		final var c = new String(data, 0, 1, StandardCharsets.UTF_8);
		final var d = new InputStreamReader(new ByteArrayInputStream(data), StandardCharsets.UTF_8);
		final var e = new OutputStreamWriter(new ByteArrayOutputStream(), StandardCharsets.UTF_8);
		final var f = StandardCharsets.UTF_8;
		final var g = URLEncoder.encode("hello", StandardCharsets.UTF_8);
		final var h = URLDecoder.decode("hello", StandardCharsets.UTF_8);
		final var i = new ByteArrayOutputStream().toString(StandardCharsets.UTF_8);
		final var j = new PrintStream(file, "UTF-8");
		final var k = new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8);
		final var l = new PrintWriter(file, "UTF-8");
		final var m = new Scanner(new ByteArrayInputStream(data), StandardCharsets.UTF_8);
		final var n = new <String>String(data, StandardCharsets.UTF_8);
		final var o = new <String>ByteArrayOutputStream().toString(StandardCharsets.UTF_8);
	}
}
// === end ===

// === case: charset_api_33_file_name_and_channel_shapes ===
// imports: java.io.PrintStream
// imports: java.io.PrintWriter
// imports: java.nio.channels.Channels
// imports: java.nio.channels.ReadableByteChannel
// imports: java.nio.channels.WritableByteChannel
// imports: java.nio.charset.StandardCharsets
class InputStandardCharsetsCharsetApi33FileNameAndChannelShapesSliceViolation {
	void m(ReadableByteChannel in, WritableByteChannel out) throws Exception {
		final var a = new PrintStream("out.txt", "UTF-8");
		final var b = new PrintWriter("out.txt", "UTF-8");
		final var c = Channels.newReader(in, StandardCharsets.UTF_8);
		final var d = Channels.newWriter(out, StandardCharsets.UTF_8);
	}
}
// === end ===

// === case: charset_api_34_formatter_and_scanner_shapes ===
// imports: java.io.ByteArrayOutputStream
// imports: java.io.File
// imports: java.nio.channels.ReadableByteChannel
// imports: java.nio.charset.StandardCharsets
// imports: java.nio.file.Path
// imports: java.util.Formatter
// imports: java.util.Locale
// imports: java.util.Scanner
class InputStandardCharsetsCharsetApi34FormatterAndScannerShapesSliceViolation {
	void m(File file, ReadableByteChannel channel, Path path) throws Exception {
		final var a = new Formatter(file, "UTF-8", Locale.ROOT);
		final var b = new Formatter(new ByteArrayOutputStream(), StandardCharsets.UTF_8, Locale.ROOT);
		final var c = new Formatter("out.txt", "UTF-8", Locale.ROOT);
		final var d = new Scanner(file, "UTF-8");
		final var e = new Scanner(channel, StandardCharsets.UTF_8);
		final var f = new Scanner(path, StandardCharsets.UTF_8);
	}
}
// === end ===

// === case: charset_api_35_store_to_xml ===
// imports: java.io.ByteArrayOutputStream
// imports: java.nio.charset.StandardCharsets
// imports: java.security.AuthProvider
// imports: java.security.Provider
// imports: java.util.Properties
class InputStandardCharsetsCharsetApi35StoreToXmlSliceViolation {
	void m(Properties props, java.util.Properties qualified, Provider provider, AuthProvider authProvider) throws Exception {
		final var out = new ByteArrayOutputStream();
		props.storeToXML(out, null, StandardCharsets.UTF_8);
		qualified.storeToXML(out, null, StandardCharsets.UTF_8);
		provider.storeToXML(out, null, StandardCharsets.UTF_8);
		authProvider.storeToXML(out, null, StandardCharsets.UTF_8);
		new Properties().storeToXML(out, null, StandardCharsets.UTF_8);
	}
}
// === end ===

// === case: charset_api_35_store_to_xml_output_stream_parameter ===
// imports: java.io.OutputStream
// imports: java.nio.charset.StandardCharsets
// imports: java.util.Properties
class InputStandardCharsetsCharsetApi35StoreToXmlOutputStreamParameterSliceViolation {
	void m(Properties props, OutputStream out) throws Exception {
		props.storeToXML(out, null, StandardCharsets.UTF_8);
	}
}
// === end ===

// === case: charset_api_gated_qualified_and_type_argument_calls ===
// imports: java.io.ByteArrayInputStream
// imports: java.io.File
// imports: java.io.PrintStream
// imports: java.nio.charset.StandardCharsets
class InputStandardCharsetsCharsetApiGatedQualifiedAndTypeArgumentCallsSliceViolation {
	void m(byte[] data, File file) throws Exception {
		final var a = new <String>PrintStream(file, "UTF-8");
		final var b = new java.util.Scanner(new ByteArrayInputStream(data), StandardCharsets.UTF_8);
		final var c = java.net.URLEncoder.encode("x", StandardCharsets.UTF_8);
		final var d = new java.io.InputStreamReader(new ByteArrayInputStream(data), StandardCharsets.UTF_8);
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
			return new String(data, charsetName);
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
		final var a = "hello".getBytes(encoding);
		final var b = new String(data, encoding);
		final var c = URLEncoder.encode("hello", encoding);
	}
}
// === end ===

// === case: fq_string_parameter ===
// skip-reason: cannot replace the charset name: the violation names a String variable, not a charset literal
// imports: java.net.URLDecoder
class InputStandardCharsetsFqStringParameterSliceViolation {
	void m(byte[] data, java.lang.String encoding) throws Exception {
		final var a = "hello".getBytes(encoding);
		final var b = new String(data, encoding);
		final var c = URLDecoder.decode("hello", encoding);
	}
}
// === end ===

// === case: iso_8859_1 ===
// imports: java.nio.charset.StandardCharsets
class InputStandardCharsetsIso88591SliceViolation {
	void m(String s) throws Exception {
		final var bytes = s.getBytes(StandardCharsets.ISO_8859_1);
	}
}
// === end ===

// === case: iso_8859_1_latin1 ===
// imports: java.nio.charset.StandardCharsets
class InputStandardCharsetsIso88591Latin1SliceViolation {
	void m(String s) throws Exception {
		final var bytes = s.getBytes(StandardCharsets.ISO_8859_1);
	}
}
// === end ===

// === case: other_charsets ===
// imports: java.nio.charset.StandardCharsets
class InputStandardCharsetsOtherCharsetsSliceViolation {
	void m() throws Exception {
		final var a = "test".getBytes(StandardCharsets.ISO_8859_1);
		final var b = "test".getBytes(StandardCharsets.ISO_8859_1);
		final var c = "test".getBytes(StandardCharsets.US_ASCII);
		final var d = "test".getBytes(StandardCharsets.US_ASCII);
		final var e = "test".getBytes(StandardCharsets.UTF_16);
		final var f = "test".getBytes(StandardCharsets.UTF_16BE);
		final var g = "test".getBytes(StandardCharsets.UTF_16LE);
	}
}
// === end ===

// === case: reflected_call_other_args_scanned ===
// imports: java.io.PrintStream
// imports: java.net.URLEncoder
// imports: java.nio.charset.StandardCharsets
class InputStandardCharsetsReflectedCallOtherArgsScannedSliceViolation {
	void m(String encoding) throws Exception {
		final var a = URLEncoder.encode("UTF-8", StandardCharsets.UTF_8);
		final var b = new PrintStream("UTF-8", "UTF-8");
		final var c = URLEncoder.encode(encoding, StandardCharsets.UTF_8);
	}
}
// === end ===

// === case: resource_receiver_charset_literal ===
// imports: java.io.ByteArrayOutputStream
// imports: java.nio.charset.StandardCharsets
class InputStandardCharsetsResourceReceiverCharsetLiteralSliceViolation {
	void m() throws Exception {
		try (var out = new ByteArrayOutputStream()) {
			final var s = out.toString(StandardCharsets.UTF_8);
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
			final var s = out.toString(encoding);
		}
	}
}
// === end ===

// === case: specific_boxed_argument_of_a_widening_overload_warns ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathCharsetCountOverloads
// imports: java.io.UnsupportedEncodingException
class InputStandardCharsetsSpecificBoxedArgumentOfAWideningOverloadWarnsSliceViolation {
	void boxed(Integer count) throws UnsupportedEncodingException {
		ClasspathCharsetCountOverloads.write(count, "UTF-8");
	}

	void primitive(int count) throws UnsupportedEncodingException {
		ClasspathCharsetCountOverloads.write(count, "UTF-8");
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
			return new String(data, "UTF-8");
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
				return new String(data, "UTF-8");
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
				System.out.println(new String(data, "UTF-8"));
			}
			return null;
		}
		catch (UnsupportedEncodingException e) {
			return null;
		}
	}

	Object ioException(InputStream in) {
		try {
			return new InputStreamReader(in, "UTF-8");
		}
		catch (IOException e) {
			return null;
		}
	}

	Object multiCatch(byte[] data) {
		try {
			return new String(data, "UTF-8");
		}
		catch (IllegalStateException | UnsupportedEncodingException e) {
			return null;
		}
	}

	Object multiCatchFirst(byte[] data) {
		try {
			return new String(data, "UTF-8");
		}
		catch (UnsupportedEncodingException | IllegalStateException e) {
			return null;
		}
	}

	Object multiCatchOfThree(byte[] data) {
		try {
			return new String(data, "UTF-8");
		}
		catch (UnsupportedEncodingException | IllegalStateException | IllegalArgumentException e) {
			return null;
		}
	}

	Object multiCatchQualified(byte[] data) {
		try {
			return new String(data, "UTF-8");
		}
		catch (IllegalStateException | java.io.UnsupportedEncodingException e) {
			return null;
		}
	}

	Object nestedTry(byte[] data) {
		try {
			try {
				return new String(data, "UTF-8");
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
		try (var reader = new InputStreamReader(in, "UTF-8")) {
			return reader.read();
		}
		catch (IOException e) {
			return null;
		}
	}

	Object secondCatch(byte[] data) {
		try {
			return new String(data, "UTF-8");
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
			return new String(data, "UTF-8");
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
// imports: java.nio.charset.StandardCharsets
class InputStandardCharsetsSpecificLiteralOnContinuationLineSliceViolation {
	void m(byte[] payloadBytesReadFromTheIncomingConnection) throws Exception {
		final var reader = new InputStreamReader(
				new ByteArrayInputStream(payloadBytesReadFromTheIncomingConnection, 0, payloadBytesReadFromTheIncomingConnection.length),
				StandardCharsets.UTF_8
		);
	}
}
// === end ===

// === case: specific_not_caught_by_an_encoding_catch ===
// imports: java.io.UnsupportedEncodingException
// imports: java.nio.charset.StandardCharsets
class InputStandardCharsetsSpecificNotCaughtByAnEncodingCatchSliceViolation {
	Object broadCatch(byte[] data) {
		try {
			return new String(data, StandardCharsets.UTF_8);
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
			return new String(data, StandardCharsets.UTF_8);
		}
	}
}
// === end ===

// === case: specific_quote_in_trailing_comment ===
// imports: java.nio.charset.StandardCharsets
class InputStandardCharsetsSpecificQuoteInTrailingCommentSliceViolation {
	byte[] m(String s) throws Exception {
		return s.getBytes(StandardCharsets.UTF_8 /* "US-ASCII" */);
	}
}
// === end ===

// === case: specific_scanner_path_keeps_io_exception ===
// imports: java.io.IOException
// imports: java.nio.charset.StandardCharsets
// imports: java.nio.file.Path
// imports: java.util.Scanner
class InputStandardCharsetsSpecificScannerPathKeepsIoExceptionSliceViolation {
	Object m(Path path) throws IOException {
		return new Scanner(path, StandardCharsets.UTF_8);
	}
}
// === end ===

// === case: specific_two_on_one_line_and_chained ===
// imports: java.nio.charset.StandardCharsets
class InputStandardCharsetsSpecificTwoOnOneLineAndChainedSliceViolation {
	int m(byte[] data) throws Exception {
		final var a = new String(data, StandardCharsets.UTF_8).getBytes(StandardCharsets.US_ASCII);
		return "a".getBytes(StandardCharsets.UTF_8).length + "b".getBytes(StandardCharsets.US_ASCII).length + a.length;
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
		final var a = "hello".getBytes(CHARSET_NAME);
		final var b = new String(data, CHARSET_NAME);
		final var c = new String(data, 0, 1, CHARSET_NAME);
		final var d = new InputStreamReader(new ByteArrayInputStream(data), CHARSET_NAME);
		final var e = new OutputStreamWriter(new ByteArrayOutputStream(), CHARSET_NAME);
		final var f = URLEncoder.encode("hello", CHARSET_NAME);
		final var g = URLDecoder.decode("hello", CHARSET_NAME);
		final var h = new ByteArrayOutputStream().toString(CHARSET_NAME);
		final var i = new PrintStream(file, CHARSET_NAME);
		final var j = new PrintStream(new ByteArrayOutputStream(), true, CHARSET_NAME);
		final var k = new PrintWriter(file, CHARSET_NAME);
		final var l = new Scanner(new ByteArrayInputStream(data), CHARSET_NAME);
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
		final var a = "hello".getBytes(encoding);
		final var b = new String(data, encoding);
		final var c = new String(data, 0, 1, encoding);
		final var d = new InputStreamReader(new ByteArrayInputStream(data), encoding);
		final var e = new OutputStreamWriter(new ByteArrayOutputStream(), encoding);
		final var f = URLEncoder.encode("hello", encoding);
		final var g = URLDecoder.decode("hello", encoding);
		final var h = new ByteArrayOutputStream().toString(encoding);
		final var i = new PrintStream(file, encoding);
		final var j = new PrintStream(new ByteArrayOutputStream(), true, encoding);
		final var k = new PrintWriter(file, encoding);
		final var l = new Scanner(new ByteArrayInputStream(data), encoding);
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
		final var a = "hello".getBytes(encoding);
		final var b = new String(data, encoding);
		final var c = new String(data, 0, 1, encoding);
		final var d = new InputStreamReader(new ByteArrayInputStream(data), encoding);
		final var e = new OutputStreamWriter(new ByteArrayOutputStream(), encoding);
		final var f = URLEncoder.encode("hello", encoding);
		final var g = URLDecoder.decode("hello", encoding);
		final var h = new ByteArrayOutputStream().toString(encoding);
		final var i = new PrintStream(file, encoding);
		final var j = new PrintStream(new ByteArrayOutputStream(), true, encoding);
		final var k = new PrintWriter(file, encoding);
		final var l = new Scanner(new ByteArrayInputStream(data), encoding);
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
		final var a = new PrintStream("out.txt", encoding);
		final var b = Channels.newReader(in, encoding);
		final var c = new Formatter(file, encoding, Locale.ROOT);
		final var d = new Scanner(path, encoding);
		props.storeToXML(new ByteArrayOutputStream(), null, encoding);
	}
}
// === end ===

// === case: string_variable_var_alias ===
// skip-reason: cannot replace the charset name: the violation names a String variable, not a charset literal
class InputStandardCharsetsStringVariableVarAliasSliceViolation {
	String m(byte[] data, String charsetName) throws Exception {
		final var name = charsetName;
		return new String(data, name);
	}
}
// === end ===

// === case: supplementary_char_before_literal ===
class InputStandardCharsetsSupplementaryCharBeforeLiteralSliceViolation {
	void m(String s) throws Exception {
		final var bytes = ("𠀀" + s).getBytes("UTF-8");
	}
}
// === end ===

// === case: supplementary_char_in_string_receiver ===
// imports: java.nio.charset.StandardCharsets
class InputStandardCharsetsSupplementaryCharInStringReceiverSliceViolation {
	byte[] m() throws Exception {
		return "𠀀".getBytes(StandardCharsets.UTF_8);
	}
}
// === end ===

// === case: us_ascii ===
// imports: java.nio.charset.StandardCharsets
class InputStandardCharsetsUsAsciiSliceViolation {
	void m(String s) throws Exception {
		final var bytes = s.getBytes(StandardCharsets.US_ASCII);
	}
}
// === end ===

// === case: us_ascii_short ===
// imports: java.nio.charset.StandardCharsets
class InputStandardCharsetsUsAsciiShortSliceViolation {
	void m(String s) throws Exception {
		final var bytes = s.getBytes(StandardCharsets.US_ASCII);
	}
}
// === end ===

// === case: utf8_alias_canonical ===
// imports: java.nio.charset.StandardCharsets
class InputStandardCharsetsUtf8CanonicalSliceViolation {
	void m() throws Exception {
		final var a = "hello".getBytes(StandardCharsets.UTF_8);
	}
}
// === end ===

// === case: utf8_alias_capitalized ===
// imports: java.nio.charset.StandardCharsets
class InputStandardCharsetsUtf8CapitalizedSliceViolation {
	void m(byte[] data) throws Exception {
		final var a = new String(data, StandardCharsets.UTF_8);
	}
}
// === end ===

// === case: utf8_alias_lowercase_hyphen ===
// imports: java.nio.charset.StandardCharsets
class InputStandardCharsetsUtf8LowercaseHyphenSliceViolation {
	void m(byte[] data) throws Exception {
		final var a = new String(data, StandardCharsets.UTF_8);
	}
}
// === end ===

// === case: utf8_alias_lowercase_no_hyphen ===
// imports: java.nio.charset.StandardCharsets
class InputStandardCharsetsUtf8LowercaseNoHyphenSliceViolation {
	void m(byte[] data) throws Exception {
		final var a = new String(data, StandardCharsets.UTF_8);
	}
}
// === end ===

// === case: utf8_alias_uppercase_no_hyphen ===
// imports: java.nio.charset.StandardCharsets
class InputStandardCharsetsUtf8UppercaseNoHyphenSliceViolation {
	void m() throws Exception {
		final var a = "test".getBytes(StandardCharsets.UTF_8);
	}
}
// === end ===

// === case: utf_16 ===
// imports: java.nio.charset.StandardCharsets
class InputStandardCharsetsUtf16SliceViolation {
	void m(String s) throws Exception {
		final var bytes = s.getBytes(StandardCharsets.UTF_16);
	}
}
// === end ===

// === case: utf_16_be ===
// imports: java.nio.charset.StandardCharsets
class InputStandardCharsetsUtf16BeSliceViolation {
	void m(String s) throws Exception {
		final var bytes = s.getBytes(StandardCharsets.UTF_16BE);
	}
}
// === end ===

// === case: utf_16_le ===
// imports: java.nio.charset.StandardCharsets
class InputStandardCharsetsUtf16LeSliceViolation {
	void m(String s) throws Exception {
		final var bytes = s.getBytes(StandardCharsets.UTF_16LE);
	}
}
// === end ===

// === case: utf_8 ===
// imports: java.nio.charset.StandardCharsets
class InputStandardCharsetsUtf8SliceViolation {
	void m(String s) throws Exception {
		final var bytes = s.getBytes(StandardCharsets.UTF_8);
	}
}
// === end ===

// === case: utf_8_alt ===
// imports: java.nio.charset.StandardCharsets
class InputStandardCharsetsUtf8AltSliceViolation {
	void m(String s) throws Exception {
		final var bytes = s.getBytes(StandardCharsets.UTF_8);
	}
}
// === end ===

// === case: utf_8_alt_lc ===
// imports: java.nio.charset.StandardCharsets
class InputStandardCharsetsUtf8AltLcSliceViolation {
	void m(String s) throws Exception {
		final var bytes = s.getBytes(StandardCharsets.UTF_8);
	}
}
// === end ===

// === case: utf_8_cap ===
// imports: java.nio.charset.StandardCharsets
class InputStandardCharsetsUtf8CapSliceViolation {
	void m(String s) throws Exception {
		final var bytes = s.getBytes(StandardCharsets.UTF_8);
	}
}
// === end ===

// === case: utf_8_lc ===
// imports: java.nio.charset.StandardCharsets
class InputStandardCharsetsUtf8LcSliceViolation {
	void m(String s) throws Exception {
		final var bytes = s.getBytes(StandardCharsets.UTF_8);
	}
}
// === end ===