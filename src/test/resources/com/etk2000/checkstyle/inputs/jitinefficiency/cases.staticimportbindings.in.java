package com.etk2000.checkstyle.inputs.jitinefficiency;

// === case: empty_string_concat_character_to_chars ===
// skip-reason: cannot simplify the empty-string concatenation: this shape is not supported
class InputJitInefficiencyEmptyStringConcatCharacterToCharsSliceViolation {
	Object m() {
		return "" + Character.toChars(65); // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
	}
}
// === end ===

// === case: type_shadowing_empty_string_concat_not_reported_static_imported_member_type_named_string ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathJdkNamedMembers.StringHolder.String
class InputJitInefficiencyTypeShadowingEmptyStringConcatNotReportedStaticImportedMemberTypeNamedStringSliceViolation {
	Object m(Object value, String label) {
		return "" + value;
	}
}
// === end ===

// === case: type_shadowing_empty_string_concat_static_imported_field_receiver_named_character ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathStaticImportBindings.Character
class InputJitInefficiencyTypeShadowingEmptyStringConcatStaticImportedFieldReceiverNamedCharacterSliceViolation {
	Object m() {
		return "" + Character.toChars(65); // violation: Use 'String.valueOf(...)' instead of concatenating with the empty string.
	}
}
// === end ===