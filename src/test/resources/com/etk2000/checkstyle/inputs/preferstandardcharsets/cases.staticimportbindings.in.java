package com.etk2000.checkstyle.inputs.preferstandardcharsets;

// === case: type_shadowing_charset_for_name_single_static_import_of_a_classpath_field_named_charset_not_reported ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathCharsetHolder.Charset
class InputStandardCharsetsTypeShadowingCharsetForNameSingleStaticImportOfAClasspathFieldNamedCharsetNotReportedSliceViolation {
	Object m() {
		return Charset.forName("UTF-8");
	}
}
// === end ===

// === case: type_shadowing_charset_for_name_single_static_import_of_a_classpath_method_named_charset ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathStaticImportBindings.Charset
// imports: java.nio.charset.Charset
class InputStandardCharsetsTypeShadowingCharsetForNameSingleStaticImportOfAClasspathMethodNamedCharsetSliceViolation {
	Object m() {
		System.out.println(Charset());

		return Charset.forName("UTF-8"); // violation [minSdk>=19]: Use 'StandardCharsets.UTF_8' instead of 'Charset.forName("UTF-8")'.
	}
}
// === end ===

// === case: type_shadowing_charset_for_name_single_static_import_of_an_unreadable_class_warns ===
// imports: static com.nonexistent.Holder.Charset
class InputStandardCharsetsTypeShadowingCharsetForNameSingleStaticImportOfAnUnreadableClassWarnsSliceViolation {
	Object m() {
		return Charset.forName("UTF-8"); // violation (warning) [minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
	}
}
// === end ===

// === case: type_shadowing_standard_charsets_single_static_import_of_an_unreadable_class_warns ===
// imports: static com.nonexistent.Holder.StandardCharsets
class InputStandardCharsetsTypeShadowingStandardCharsetsSingleStaticImportOfAnUnreadableClassWarnsSliceViolation {
	byte[] m(String text) throws Exception {
		return text.getBytes("UTF-8"); // violation (warning) [minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
	}

	Object used() {
		return StandardCharsets;
	}
}
// === end ===

// === case: type_shadowing_standard_charsets_static_on_demand_import_of_an_unreadable_class_warns ===
// imports: static com.nonexistent.Statics.*
class InputStandardCharsetsTypeShadowingStandardCharsetsStaticOnDemandImportOfAnUnreadableClassWarnsSliceViolation {
	byte[] m(String text) throws Exception {
		return text.getBytes("UTF-8"); // violation (warning) [minSdk>=19]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
	}
}
// === end ===

// === case: type_shadowing_url_encoder_single_static_import_of_a_classpath_field_named_url_encoder_warns ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathStaticImportBindings.URLEncoder
// imports: java.net.URLEncoder
class InputStandardCharsetsTypeShadowingUrlEncoderSingleStaticImportOfAClasspathFieldNamedUrlEncoderWarnsSliceViolation {
	Object m() {
		return URLEncoder.encode("hello", "UTF-8"); // violation (warning) [minSdk>=33]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
	}
}
// === end ===

// === case: type_shadowing_url_encoder_static_on_demand_import_of_a_classpath_class_with_a_field_named_url_encoder_warns ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathStaticImportBindings.*
// imports: java.net.URLEncoder
class InputStandardCharsetsTypeShadowingUrlEncoderStaticOnDemandImportOfAClasspathClassWithAFieldNamedUrlEncoderWarnsSliceViolation {
	Object m() {
		return URLEncoder.encode("hello", "UTF-8"); // violation (warning) [minSdk>=33]: Consider 'StandardCharsets.UTF_8' instead of the charset name "UTF-8" where a 'Charset' overload accepts it.
	}
}
// === end ===