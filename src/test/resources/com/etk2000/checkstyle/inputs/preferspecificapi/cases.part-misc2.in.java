package com.etk2000.checkstyle.inputs.preferspecificapi;

// === case: index_of_char_not_reported_static_imported_classpath_enum_constant_beside_a_classpath_field ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathSearchableEnum.plain
// imports: com.etk2000.checkstyle.testhelpers.ClasspathPlainField
class InputSpecificApiIndexOfCharNotReportedStaticImportedClasspathEnumConstantBesideAClasspathFieldSliceViolation extends ClasspathPlainField {
	int m() {
		return plain.indexOf("x");
	}
}
// === end ===

// === case: index_of_char_not_reported_static_imported_classpath_enum_constant_beside_an_unreadable_supertype ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathSearchableEnum.plain
// imports: com.nonexistent.Base
class InputSpecificApiIndexOfCharNotReportedStaticImportedClasspathEnumConstantBesideAnUnreadableSupertypeSliceViolation extends Base {
	int m() {
		return plain.indexOf("x");
	}
}
// === end ===

// === case: index_of_char_not_reported_static_imported_classpath_enum_constant_in_a_nested_class_of_a_class_with_an_outside_supertype ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathSearchableEnum.plain
class InputSpecificApiIndexOfCharNotReportedStaticImportedClasspathEnumConstantInANestedClassOfAClassWithAnOutsideSupertypeSliceViolation implements Cloneable {
	class Inner {
		int m() {
			return plain.indexOf("x");
		}
	}
}
// === end ===

// === case: index_of_char_not_reported_static_imported_classpath_enum_constant_in_a_subclass_of_a_same_file_class_beside_a_classpath_field ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathSearchableEnum.plain
// imports: com.etk2000.checkstyle.testhelpers.ClasspathPlainField
class InputSpecificApiIndexOfCharNotReportedStaticImportedClasspathEnumConstantInASubclassOfASameFileClassBesideAClasspathFieldSliceViolation {
	static class Leaf extends Middle {
		int m() {
			return plain.indexOf("x");
		}
	}

	static class Middle extends ClasspathPlainField {
	}
}
// === end ===

// === case: index_of_char_not_reported_static_imported_classpath_enum_constant_in_an_anonymous_class_of_an_outside_type ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathSearchableEnum.plain
// imports: com.etk2000.checkstyle.testhelpers.ClasspathPlainField
class InputSpecificApiIndexOfCharNotReportedStaticImportedClasspathEnumConstantInAnAnonymousClassOfAnOutsideTypeSliceViolation {
	Object m() {
		return new ClasspathPlainField() {
			final int found = plain.indexOf("x");
		};
	}
}
// === end ===

// === case: index_of_char_octal_apostrophe ===
class InputSpecificApiIndexOfCharOctalApostropheSliceViolation {
	void octalApostrophe(String s) {
		final var i = s.indexOf("\47"); // violation: Use 'indexOf('\47')' instead of 'indexOf("\47")'.
		System.out.println(i);
	}
}
// === end ===

// === case: index_of_char_refuses_unicode_apostrophe ===
class InputSpecificApiIndexOfCharRefusesUnicodeApostropheSliceViolation {
	void refusesUnicodeApostrophe(String s) {
		final var i = s.indexOf("\u0027");
		System.out.println(i);
	}
}
// === end ===

// === case: index_of_char_static_imported_classpath_enum_constant ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathSearchableEnum.plain
class InputSpecificApiIndexOfCharStaticImportedClasspathEnumConstantSliceViolation {
	int m() {
		return plain.indexOf("x"); // violation: Use 'indexOf('x')' instead of 'indexOf("x")'.
	}
}
// === end ===

// === case: index_of_char_static_imported_classpath_enum_constant_in_a_class_with_a_diamond_of_same_file_interfaces ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathSearchableEnum.plain
class InputSpecificApiIndexOfCharStaticImportedClasspathEnumConstantInAClassWithADiamondOfSameFileInterfacesSliceViolation {
	interface Left extends Named {
	}

	interface Named {
	}

	interface Right extends Named {
	}

	static class Leaf implements Left, Right {
		int m() {
			return plain.indexOf("x"); // violation: Use 'indexOf('x')' instead of 'indexOf("x")'.
		}
	}
}
// === end ===

// === case: index_of_char_static_imported_classpath_enum_constant_in_a_class_with_same_file_supertypes ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathSearchableEnum.plain
class InputSpecificApiIndexOfCharStaticImportedClasspathEnumConstantInAClassWithSameFileSupertypesSliceViolation {
	static class Base {
	}

	interface Named {
	}

	interface Sized {
	}

	static class Leaf extends Base implements Named, Sized {
		int m() {
			return plain.indexOf("x"); // violation: Use 'indexOf('x')' instead of 'indexOf("x")'.
		}
	}
}
// === end ===

// === case: index_of_char_static_imported_classpath_enum_constant_in_an_anonymous_class_of_a_same_file_type ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathSearchableEnum.plain
class InputSpecificApiIndexOfCharStaticImportedClasspathEnumConstantInAnAnonymousClassOfASameFileTypeSliceViolation {
	static class Base {
	}

	Object m() {
		return new Base() {
			final int found = plain.indexOf("x"); // violation: Use 'indexOf('x')' instead of 'indexOf("x")'.
		};
	}
}
// === end ===

// === case: index_of_char_unicode_escape ===
class InputSpecificApiIndexOfCharUnicodeEscapeSliceViolation {
	void unicodeEscape(String s) {
		final var i = s.indexOf("\u0041"); // violation: Use 'indexOf('\u0041')' instead of 'indexOf("\u0041")'.
		System.out.println(i);
	}
}
// === end ===

// === case: index_of_contains_not_reported_static_imported_classpath_enum_constant_without_contains ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathIndexOnlyEnum.bare
class InputSpecificApiIndexOfContainsNotReportedStaticImportedClasspathEnumConstantWithoutContainsSliceViolation {
	boolean m() {
		return bare.indexOf("xy") != -1;
	}
}
// === end ===

// === case: index_of_contains_static_imported_classpath_enum_constant ===
// skip-reason: cannot rewrite: unrecognized API pattern
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathSearchableEnum.plain
class InputSpecificApiIndexOfContainsStaticImportedClasspathEnumConstantSliceViolation {
	boolean m() {
		return plain.indexOf("xy") != -1; // violation: Use '.contains(...)' instead of '.indexOf(...) != -1'.
	}
}
// === end ===

// === case: index_of_equal_neg_one ===
// skip-reason: cannot rewrite: unrecognized API pattern
class InputSpecificApiIndexOfIndexOfEqualNegOneSliceViolation {
	void indexOfEqualNegOne(String s) {
		if (s.indexOf("baz") == -1) // violation: Use '!.contains(...)' instead of '.indexOf(...) == -1'.
			System.out.println("not found");
	}
}
// === end ===

// === case: index_of_from_index ===
class InputSpecificApiIndexOfCharIndexOfFromIndexSliceViolation {
	void indexOfFromIndex(String s) {
		final var i = s.indexOf("x", 5); // violation: Use 'indexOf('x')' instead of 'indexOf("x")'.
		System.out.println(i);
	}
}
// === end ===

// === case: index_of_greater_equal_zero ===
// skip-reason: cannot rewrite: unrecognized API pattern
class InputSpecificApiIndexOfIndexOfGreaterEqualZeroSliceViolation {
	void indexOfGreaterEqualZero(String s) {
		if (s.indexOf("bar") >= 0) // violation: Use '.contains(...)' instead of '.indexOf(...) >= 0'.
			System.out.println("found");
	}
}
// === end ===

// === case: index_of_greater_neg_one ===
// skip-reason: cannot rewrite: unrecognized API pattern
class InputSpecificApiIndexOfIndexOfGreaterNegOneSliceViolation {
	void indexOfGreaterNegOne(String s) {
		if (s.indexOf("ee") > -1) // violation: Use '.contains(...)' instead of '.indexOf(...) > -1'.
			System.out.println("found");
	}
}
// === end ===

// === case: index_of_less_equal_neg_one ===
// skip-reason: cannot rewrite: unrecognized API pattern
class InputSpecificApiIndexOfIndexOfLessEqualNegOneSliceViolation {
	void indexOfLessEqualNegOne(String s) {
		if (s.indexOf("ff") <= -1) // violation: Use '!.contains(...)' instead of '.indexOf(...) <= -1'.
			System.out.println("not found");
	}
}
// === end ===

// === case: index_of_less_than_zero ===
// skip-reason: cannot rewrite: unrecognized API pattern
class InputSpecificApiIndexOfIndexOfLessThanZeroSliceViolation {
	void indexOfLessThanZero(String s) {
		if (s.indexOf("qux") < 0) // violation: Use '!.contains(...)' instead of '.indexOf(...) < 0'.
			System.out.println("not found");
	}
}
// === end ===

// === case: index_of_not_equal_neg_one ===
// skip-reason: cannot rewrite: unrecognized API pattern
class InputSpecificApiIndexOfIndexOfNotEqualNegOneSliceViolation {
	void indexOfNotEqualNegOne(String s) {
		if (s.indexOf("foo") != -1) // violation: Use '.contains(...)' instead of '.indexOf(...) != -1'.
			System.out.println("found");
	}
}
// === end ===

// === case: index_of_single_char ===
class InputSpecificApiIndexOfCharIndexOfSingleCharSliceViolation {
	void indexOfSingleChar(String s) {
		final var i = s.indexOf("x"); // violation: Use 'indexOf('x')' instead of 'indexOf("x")'.
		System.out.println(i);
	}
}
// === end ===

// === case: inherited_list_field_get_zero ===
// imports: java.util.List
class InputSpecificApiReflectionInheritedListFieldGetZeroSliceViolation extends InputSpecificApiInheritedListBase {
	void inheritedListFieldGetZero() {
		System.out.println(inheritedList.get(0)); // violation [javaRelease>=21][minSdk>=35]: Use '.getFirst()' instead of '.get(0)'.
	}
}

class InputSpecificApiInheritedListBase {
	List<String> inheritedList = List.of("a");
}
// === end ===

// === case: instance_init_scope ===
class InputSpecificApiIsEmptyInstanceInitScopeSliceViolation {
	private final String value = "x";

	{
		if (value.equals("")) // violation: Use '.isEmpty()' instead of '.equals("")'.
			throw new IllegalArgumentException();
	}
}
// === end ===

// === case: key_set_contains ===
// imports: java.util.Map
class InputSpecificApiMapChainKeySetContainsSliceViolation {
	void keySetContains(Map<String, String> map) {
		if (map.keySet().contains("key")) // violation: Use '.containsKey(...)' instead of '.keySet().contains(...)'.
			System.out.println("found");
	}
}
// === end ===

// === case: key_set_contains_pattern_in_string_not_anchored ===
// imports: java.util.Map
class InputSpecificApiMapChainKeySetContainsPatternInStringNotAnchoredSliceViolation {
	void m(Map<String, String> map) {
		if (".keySet().contains(".isEmpty() || map.keySet().contains("key")) // violation: Use '.containsKey(...)' instead of '.keySet().contains(...)'.
			System.out.println("x");
	}
}
// === end ===

// === case: lambda_parameter_get_zero_not_reported_on_a_proven_map ===
// imports: java.util.Map
// imports: java.util.function.Function
class InputSpecificApiLambdaParameterGetZeroNotReportedOnAProvenMapSliceViolation {
	Object first() {
		final Function<Map<Integer, String>, String> f = m -> m.get(0);
		return f;
	}
}
// === end ===

// === case: lambda_parameter_get_zero_on_a_proven_list ===
// imports: java.util.List
// imports: java.util.function.Function
class InputSpecificApiLambdaParameterGetZeroOnAProvenListSliceViolation {
	Object first() {
		final Function<List<String>, String> f = l -> l.get(0); // violation [javaRelease>=21][minSdk>=35]: Use '.getFirst()' instead of '.get(0)'.
		return f;
	}
}
// === end ===

// === case: lambda_parameter_not_typed_by_a_type_variable_of_a_raw_or_wildcard_target ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathArrayBoxSam
class InputSpecificApiLambdaParameterNotTypedByATypeVariableOfARawOrWildcardTargetSliceViolation {
	interface Sam<T> {
		Object m(String text, T value);
	}

	void raw() {
		final Sam replaced = (text, value) -> text.replaceAll("x", "y"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
		final ClasspathArrayBoxSam head = parts -> parts[0].replaceAll("x", "y"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
		System.out.println(replaced);
		System.out.println(head);
	}

	void wildcard() {
		final Sam<? extends String> bounded = (text, value) -> value.replaceAll("x", "y");
		final Sam<?> replaced = (text, value) -> text.replaceAll("x", "y"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
		final ClasspathArrayBoxSam<?> head = parts -> parts[0].replaceAll("x", "y"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
		System.out.println(bounded);
		System.out.println(replaced);
		System.out.println(head);
	}
}
// === end ===

// === case: lambda_parameter_replace_all ===
// imports: java.util.List
class InputSpecificApiLambdaParameterReplaceAllSliceViolation {
	void replaceAllOnALambdaParameter(List<String> names) {
		names.replaceAll(name -> name.replaceAll("x", "y")); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
	}
}
// === end ===

// === case: last_index_of_single_char ===
class InputSpecificApiIndexOfCharLastIndexOfSingleCharSliceViolation {
	void lastIndexOfSingleChar(String s) {
		final var i = s.lastIndexOf("/"); // violation: Use 'lastIndexOf('/')' instead of 'lastIndexOf("/")'.
		System.out.println(i);
	}
}
// === end ===

// === case: length_equals_zero ===
class InputSpecificApiIsEmptyLengthEqualsZeroSliceViolation {
	void m(String s) {
		if (s.length() == 0) // violation: Use '.isEmpty()' instead of '.length() == 0'.
			System.out.println("empty");
	}
}
// === end ===

// === case: length_equals_zero_foreign_receiver_rejected ===
// imports: java.io.File
// imports: java.util.List
class InputSpecificApiIsEmptyLengthForeignReceiverRejectedSliceViolation {
	boolean m(File file, List<String> list) {
		return file.length() == 0 || list.size() == 0; // violation: Use '.isEmpty()' instead of '.size() == 0'.
	}
}
// === end ===

// === case: length_greater_than_or_equal_one ===
class InputSpecificApiIsEmptyLengthGreaterThanOrEqualOneSliceViolation {
	void m(String s) {
		if (s.length() >= 1) // violation: Use '!.isEmpty()' instead of '.length() >= 1'.
			System.out.println("not empty");
	}
}
// === end ===

// === case: length_greater_than_zero ===
class InputSpecificApiIsEmptyLengthGreaterThanZeroSliceViolation {
	void m(String s) {
		if (s.length() > 0) // violation: Use '!.isEmpty()' instead of '.length() > 0'.
			System.out.println("not empty");
	}
}
// === end ===

// === case: length_in_compound_reversed_condition ===
class InputSpecificApiIsEmptyLengthInCompoundReversedConditionSliceViolation {
	void m(String s, int x) {
		if (0 != x && 0 != s.length()) // violation: Use '!.isEmpty()' instead of '0 != .length()'.
			System.out.println("not empty");
	}
}
// === end ===

// === case: length_is_empty_multiple_occurrences_first_rejected ===
class InputSpecificApiLengthIsEmptyMultipleOccurrencesFirstRejectedSliceViolation {
	void lengthIsEmptyMultipleOccurrencesFirstRejected(String a, String b) {
		if (a.length() == 0xF || b.length() == 0) // violation: Use '.isEmpty()' instead of '.length() == 0'.
			return;
	}
}
// === end ===

// === case: length_less_than_one ===
class InputSpecificApiIsEmptyLengthLessThanOneSliceViolation {
	void m(String s) {
		if (s.length() < 1) // violation: Use '.isEmpty()' instead of '.length() < 1'.
			System.out.println("empty");
	}
}
// === end ===

// === case: length_less_than_or_equal_zero ===
class InputSpecificApiIsEmptyLengthLessThanOrEqualZeroSliceViolation {
	void m(String s) {
		if (s.length() <= 0) // violation: Use '.isEmpty()' instead of '.length() <= 0'.
			System.out.println("empty");
	}
}
// === end ===

// === case: length_not_equals_zero ===
class InputSpecificApiIsEmptyLengthNotEqualsZeroSliceViolation {
	void m(String s) {
		if (s.length() != 0) // violation: Use '!.isEmpty()' instead of '.length() != 0'.
			System.out.println("not empty");
	}
}
// === end ===

// === case: length_not_equals_zero_already_negated ===
class InputSpecificApiIsEmptyLengthNotEqualsZeroAlreadyNegatedSliceViolation {
	boolean m(String s) {
		return !(s.length() != 0); // violation: Use '!.isEmpty()' instead of '.length() != 0'.
	}
}
// === end ===

// === case: length_pattern_in_string_not_anchored ===
class InputSpecificApiIsEmptyLengthPatternInStringNotAnchoredSliceViolation {
	void m(String s) {
		if (".length() == 0".isEmpty() || s.length() == 0) // violation: Use '.isEmpty()' instead of '.length() == 0'.
			System.out.println("x");
	}
}
// === end ===

// === case: length_reversed_first_rejected_second_accepted ===
class InputSpecificApiIsEmptyLengthReversedFirstRejectedSecondAcceptedSliceViolation {
	void m(String s, int idx10) {
		if (idx10 == 0 && 0 == s.length()) // violation: Use '.isEmpty()' instead of '0 == .length()'.
			System.out.println("empty");
	}
}
// === end ===

// === case: list_local_get_zero ===
// imports: java.util.List
class InputSpecificApiReflectionListLocalGetZeroSliceViolation {
	void listLocalGetZero() {
		final var list = List.of("a");
		System.out.println(list.get(0)); // violation [javaRelease>=21][minSdk>=35]: Use '.getFirst()' instead of '.get(0)'.
	}
}
// === end ===

// === case: neg_one_equal_index_of ===
// skip-reason: cannot rewrite: unrecognized API pattern
class InputSpecificApiIndexOfNegOneEqualIndexOfSliceViolation {
	void negOneEqualIndexOf(String s) {
		if (-1 == s.indexOf("bb")) // violation: Use '!.contains(...)' instead of '-1 == .indexOf(...)'.
			System.out.println("not found");
	}
}
// === end ===

// === case: neg_one_greater_equal_index_of ===
// skip-reason: cannot rewrite: unrecognized API pattern
class InputSpecificApiIndexOfNegOneGreaterEqualIndexOfSliceViolation {
	void negOneGreaterEqualIndexOf(String s) {
		if (-1 >= s.indexOf("hh")) // violation: Use '!.contains(...)' instead of '-1 >= .indexOf(...)'.
			System.out.println("not found");
	}
}
// === end ===

// === case: neg_one_less_than_index_of ===
// skip-reason: cannot rewrite: unrecognized API pattern
class InputSpecificApiIndexOfNegOneLessThanIndexOfSliceViolation {
	void negOneLessThanIndexOf(String s) {
		if (-1 < s.indexOf("gg")) // violation: Use '.contains(...)' instead of '-1 < .indexOf(...)'.
			System.out.println("found");
	}
}
// === end ===

// === case: neg_one_not_equal_index_of ===
// skip-reason: cannot rewrite: unrecognized API pattern
class InputSpecificApiIndexOfNegOneNotEqualIndexOfSliceViolation {
	void negOneNotEqualIndexOf(String s) {
		if (-1 != s.indexOf("aa")) // violation: Use '.contains(...)' instead of '-1 != .indexOf(...)'.
			System.out.println("found");
	}
}
// === end ===

// === case: octal_escape ===
class InputSpecificApiIndexOfCharOctalEscapeSliceViolation {
	void octalEscape(String s) {
		final var i = s.indexOf("\077"); // violation: Use 'indexOf('\077')' instead of 'indexOf("\077")'.
		System.out.println(i);
	}
}
// === end ===

// === case: one_greater_than_length ===
class InputSpecificApiIsEmptyOneGreaterThanLengthSliceViolation {
	void m(String s) {
		if (1 > s.length()) // violation: Use '.isEmpty()' instead of '1 > .length()'.
			System.out.println("empty");
	}
}
// === end ===

// === case: one_greater_than_size ===
// imports: java.util.List
class InputSpecificApiIsEmptyOneGreaterThanSizeSliceViolation {
	void m(List<String> list) {
		if (1 > list.size()) // violation: Use '.isEmpty()' instead of '1 > .size()'.
			System.out.println("empty");
	}
}
// === end ===

// === case: one_greater_than_strip_length ===
class InputSpecificApiStripIsBlankOneGreaterThanStripLengthSliceViolation {
	void oneGreaterThanStripLength(String s) {
		if (1 > s.strip().length()) // violation [javaRelease>=11][minSdk>=33]: Use '.isBlank()' instead of '1 > .strip().length()'.
			System.out.println("blank");
	}
}
// === end ===

// === case: one_greater_than_trim_length ===
class InputSpecificApiTrimIsBlankOneGreaterThanTrimLengthSliceViolation {
	void oneGreaterThanTrimLength(String s) {
		if (1 > s.trim().length()) // violation: Use '.isEmpty()' instead of '1 > .length()'.
			System.out.println("blank");
	}
}
// === end ===

// === case: one_less_equal_strip_length ===
class InputSpecificApiStripIsBlankOneLessEqualStripLengthSliceViolation {
	void oneLessEqualStripLength(String s) {
		if (1 <= s.strip().length()) // violation [javaRelease>=11][minSdk>=33]: Use '!.isBlank()' instead of '1 <= .strip().length()'.
			System.out.println("not blank");
	}
}
// === end ===

// === case: one_less_equal_trim_length ===
class InputSpecificApiTrimIsBlankOneLessEqualTrimLengthSliceViolation {
	void oneLessEqualTrimLength(String s) {
		if (1 <= s.trim().length()) // violation: Use '!.isEmpty()' instead of '1 <= .length()'.
			System.out.println("not blank");
	}
}
// === end ===

// === case: one_less_than_or_equal_length ===
class InputSpecificApiIsEmptyOneLessThanOrEqualLengthSliceViolation {
	void m(String s) {
		if (1 <= s.length()) // violation: Use '!.isEmpty()' instead of '1 <= .length()'.
			System.out.println("not empty");
	}
}
// === end ===

// === case: one_less_than_or_equal_size ===
// imports: java.util.List
class InputSpecificApiIsEmptyOneLessThanOrEqualSizeSliceViolation {
	void m(List<String> list) {
		if (1 <= list.size()) // violation: Use '!.isEmpty()' instead of '1 <= .size()'.
			System.out.println("not empty");
	}
}
// === end ===

// === case: paren_receiver_stream_find_first_rejected ===
// skip-reason: cannot rewrite: unrecognized API pattern
// imports: java.util.List
class InputSpecificApiParenReceiverStreamFindFirstRejectedSliceViolation {
	boolean parenReceiverStreamFindFirstRejected(Object o) {
		return ((List<?>) o).stream().findFirst().isPresent(); // violation: Use '!.isEmpty()' instead of '.stream().findFirst().isPresent()'.
	}
}
// === end ===

// === case: qualified_assert_equals ===
class InputSpecificApiAssertQualifiedAssertEqualsSliceViolation {
	void qualifiedAssertEquals() {
		org.junit.Assert.assertEquals(true, 1 == 1); // violation: Use 'assertTrue' instead of 'assertEquals' with a 'true' literal.
	}
}
// === end ===

// === case: qualified_assert_equals_literal_last ===
class InputSpecificApiAssertQualifiedAssertEqualsLiteralLastSliceViolation {
	void qualifiedAssertEqualsLiteralLast() {
		org.junit.Assert.assertEquals(1 == 1, true); // violation: Use 'assertTrue' instead of 'assertEquals' with a 'true' literal.
	}
}
// === end ===

// === case: qualified_assert_equals_literal_last_with_message ===
class InputSpecificApiAssertQualifiedAssertEqualsLiteralLastWithMessageSliceViolation {
	void m(Object value) {
		org.junit.Assert.assertEquals("msg", value, null); // violation: Use 'assertNull' instead of 'assertEquals' with a 'null' literal.
	}
}
// === end ===

// === case: qualified_assert_equals_literal_middle ===
class InputSpecificApiAssertQualifiedAssertEqualsLiteralMiddleSliceViolation {
	void qualifiedAssertEqualsLiteralMiddle() {
		org.junit.Assert.assertEquals("msg", null, new Object()); // violation: Use 'assertNull' instead of 'assertEquals' with a 'null' literal.
	}
}
// === end ===

// === case: qualified_assertions_assert_equals ===
// imports: org.junit.jupiter.api.Assertions
class InputSpecificApiAssertQualifiedAssertionsAssertEqualsSliceViolation {
	void qualifiedAssertionsAssertEquals() {
		Assertions.assertEquals(true, 1 == 1); // violation: Use 'assertTrue' instead of 'assertEquals' with a 'true' literal.
	}
}
// === end ===

// === case: remove_first ===
// imports: java.util.List
class InputSpecificApiRemoveRemoveFirstSliceViolation {
	void removeFirst(List<String> list) {
		list.remove(0); // violation [javaRelease>=21][minSdk>=35]: Use '.removeFirst()' instead of '.remove(0)'.
	}
}
// === end ===

// === case: remove_first_field_shadowed_by_later_local ===
// imports: java.awt.Container
// imports: java.util.ArrayList
class InputSpecificApiRemoveRemoveFirstFieldShadowedByLaterLocalSliceViolation {
	private final Container items = new Container();

	void removeFirstFieldShadowedByLaterLocal() {
		items.remove(0);
		final var items = new ArrayList<String>();
		System.out.println(items);
	}
}
// === end ===

// === case: remove_first_later_local_does_not_hide_list_field ===
// imports: java.awt.Container
// imports: java.util.ArrayList
// imports: java.util.List
class InputSpecificApiRemoveRemoveFirstLaterLocalDoesNotHideListFieldSliceViolation {
	private final List<String> items = new ArrayList<>();

	void removeFirstLaterLocalDoesNotHideListField() {
		items.remove(0); // violation [javaRelease>=21][minSdk>=35]: Use '.removeFirst()' instead of '.remove(0)'.
		final var items = new Container();
		System.out.println(items);
	}
}
// === end ===

// === case: remove_first_not_reported_assert_throws_index_out_of_bounds ===
// imports: java.util.List
// imports: static org.junit.jupiter.api.Assertions.assertThrows
class InputSpecificApiRemoveFirstNotReportedAssertThrowsIndexOutOfBoundsSliceViolation {
	void m(List<String> list) {
		assertThrows(IndexOutOfBoundsException.class, () -> list.remove(0));
	}
}
// === end ===

// === case: remove_first_not_reported_index_out_of_bounds_caught ===
// imports: java.util.List
class InputSpecificApiRemoveFirstNotReportedIndexOutOfBoundsCaughtSliceViolation {
	String m(List<String> list) {
		try {
			return list.remove(0);
		}
		catch (IndexOutOfBoundsException e) {
			return null;
		}
	}
}
// === end ===

// === case: remove_first_pattern_in_string_not_anchored ===
// imports: java.util.List
class InputSpecificApiRemoveRemoveFirstPatternInStringNotAnchoredSliceViolation {
	void m(List<String> list) {
		final var s = ".remove(0)" + list.remove(0); // violation [javaRelease>=21][minSdk>=35]: Use '.removeFirst()' instead of '.remove(0)'.
	}
}
// === end ===

// === case: remove_first_uppercase_container_parameter ===
// imports: java.awt.Container
// imports: java.util.List
class InputSpecificApiRemoveRemoveFirstUppercaseContainerParameterSliceViolation {
	void removeFirstUppercaseContainerParameter(Container List) {
		List.remove(0);
	}

	int size(List<String> list) {
		return list.size();
	}
}
// === end ===

// === case: remove_first_uppercase_list_parameter ===
// imports: java.util.List
class InputSpecificApiRemoveRemoveFirstUppercaseListParameterSliceViolation {
	void removeFirstUppercaseListParameter(List<String> List) {
		List.remove(0); // violation [javaRelease>=21][minSdk>=35]: Use '.removeFirst()' instead of '.remove(0)'.
	}
}
// === end ===

// === case: remove_first_uppercase_pattern_variable ===
// imports: java.awt.Container
// imports: java.util.List
class InputSpecificApiRemoveRemoveFirstUppercasePatternVariableSliceViolation {
	void removeFirstUppercasePatternVariable(Object o) {
		if (o instanceof Container List)
			List.remove(0);
	}

	int size(List<String> list) {
		return list.size();
	}
}
// === end ===

// === case: remove_last ===
// imports: java.util.List
class InputSpecificApiRemoveRemoveLastSliceViolation {
	void removeLast(List<String> list) {
		list.remove(list.size() - 1); // violation [javaRelease>=21][minSdk>=35]: Use '.removeLast()' instead of '.remove(size() - 1)'.
	}
}
// === end ===

// === case: remove_last_not_reported_assert_throws_index_out_of_bounds ===
// imports: java.util.List
// imports: static org.junit.jupiter.api.Assertions.assertThrows
class InputSpecificApiRemoveLastNotReportedAssertThrowsIndexOutOfBoundsSliceViolation {
	void m(List<String> list) {
		assertThrows(IndexOutOfBoundsException.class, () -> list.remove(list.size() - 1));
	}
}
// === end ===

// === case: remove_last_not_reported_index_out_of_bounds_caught ===
// imports: java.util.List
class InputSpecificApiRemoveLastNotReportedIndexOutOfBoundsCaughtSliceViolation {
	String m(List<String> list) {
		try {
			return list.remove(list.size() - 1);
		}
		catch (IndexOutOfBoundsException e) {
			return null;
		}
	}
}
// === end ===

// === case: remove_last_pattern_in_string_not_anchored ===
// imports: java.util.List
class InputSpecificApiRemoveRemoveLastPatternInStringNotAnchoredSliceViolation {
	void m(List<String> list) {
		final var s = "list.remove(list.size() - 1)" + list.remove(list.size() - 1); // violation [javaRelease>=21][minSdk>=35]: Use '.removeLast()' instead of '.remove(size() - 1)'.
	}
}
// === end ===

// === case: shadowing_inverse_get_zero ===
// imports: java.util.List
// imports: java.util.Map
class InputSpecificApiReflectionShadowingInverseGetZeroSliceViolation {
	private final Map<Integer, String> shared = Map.of();

	void shadowingInverseGetZero(List<List<String>> lists) {
		lists.forEach((List<String> shared) -> System.out.println(shared.get(0))); // violation [javaRelease>=21][minSdk>=35]: Use '.getFirst()' instead of '.get(0)'.
	}
}
// === end ===

// === case: single_quote ===
class InputSpecificApiIndexOfCharSingleQuoteSliceViolation {
	void singleQuote(String s) {
		final var i = s.indexOf("'"); // violation: Use 'indexOf('\'')' instead of 'indexOf("'")'.
		System.out.println(i);
	}
}
// === end ===

// === case: singleton ===
// imports: java.util.Collections
class InputSpecificApiCollectionsEmptySingletonSliceViolation {
	void singleton() {
		final var set = Collections.singleton("a"); // violation [javaRelease>=9][minSdk>=30]: Use 'Set.of(...)' instead of 'Collections.singleton(...)'.
	}
}
// === end ===

// === case: singleton_list ===
// imports: java.util.Collections
class InputSpecificApiCollectionsEmptySingletonListSliceViolation {
	void singletonList() {
		final var list = Collections.singletonList("a"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Collections.singletonList(...)'.
	}
}
// === end ===

// === case: singleton_map ===
// imports: java.util.Collections
class InputSpecificApiCollectionsEmptySingletonMapSliceViolation {
	void singletonMap() {
		final var map = Collections.singletonMap("k", "v"); // violation [javaRelease>=9][minSdk>=30]: Use 'Map.of(...)' instead of 'Collections.singletonMap(...)'.
	}
}
// === end ===

// === case: size_equals_zero ===
// imports: java.util.List
class InputSpecificApiIsEmptySizeEqualsZeroSliceViolation {
	void m(List<String> list) {
		if (list.size() == 0) // violation: Use '.isEmpty()' instead of '.size() == 0'.
			System.out.println("empty");
	}
}
// === end ===

// === case: size_greater_than_or_equal_one ===
// imports: java.util.List
class InputSpecificApiIsEmptySizeGreaterThanOrEqualOneSliceViolation {
	void m(List<String> list) {
		if (list.size() >= 1) // violation: Use '!.isEmpty()' instead of '.size() >= 1'.
			System.out.println("not empty");
	}
}
// === end ===

// === case: size_greater_than_zero ===
// imports: java.util.List
class InputSpecificApiIsEmptySizeGreaterThanZeroSliceViolation {
	void m(List<String> list) {
		if (list.size() > 0) // violation: Use '!.isEmpty()' instead of '.size() > 0'.
			System.out.println("not empty");
	}
}
// === end ===

// === case: size_less_than_one ===
// imports: java.util.List
class InputSpecificApiIsEmptySizeLessThanOneSliceViolation {
	void m(List<String> list) {
		if (list.size() < 1) // violation: Use '.isEmpty()' instead of '.size() < 1'.
			System.out.println("empty");
	}
}
// === end ===

// === case: size_less_than_or_equal_zero ===
// imports: java.util.List
class InputSpecificApiIsEmptySizeLessThanOrEqualZeroSliceViolation {
	void m(List<String> list) {
		if (list.size() <= 0) // violation: Use '.isEmpty()' instead of '.size() <= 0'.
			System.out.println("empty");
	}
}
// === end ===

// === case: size_not_equals_zero ===
// imports: java.util.List
class InputSpecificApiIsEmptySizeNotEqualsZeroSliceViolation {
	void m(List<String> list) {
		if (list.size() != 0) // violation: Use '!.isEmpty()' instead of '.size() != 0'.
			System.out.println("not empty");
	}
}
// === end ===

// === case: size_zero_space_before_dot ===
// imports: java.util.List
class InputSpecificApiSizeZeroSpaceBeforeDotSliceViolation {
	boolean sizeZeroSpaceBeforeDot(List<String> list) {
		return list .size() == 0; // violation: Use '.isEmpty()' instead of '.size() == 0'.
	}
}
// === end ===

// === case: sort_beside_a_surviving_collections_call ===
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiSortBesideASurvivingCollectionsCallSliceViolation {
	void sortBesideASurvivingCollectionsCall(List<String> list) {
		Collections.sort(list); // violation [javaRelease>=8][minSdk>=24]: Use '.sort(...)' instead of 'Collections.sort(...)'.
		Collections.reverse(list);
	}
}
// === end ===

// === case: sort_cast_argument_parenthesized ===
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiSortCastArgumentParenthesizedSliceViolation {
	void sortCastArgumentParenthesized(Object o) {
		Collections.sort((List<String>) o); // violation [javaRelease>=8][minSdk>=24]: Use '.sort(...)' instead of 'Collections.sort(...)'.
	}
}
// === end ===

// === case: sort_no_comparator ===
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiCollectionsSortSortNoComparatorSliceViolation {
	void sortNoComparator(List<String> list) {
		Collections.sort(list); // violation [javaRelease>=8][minSdk>=24]: Use '.sort(...)' instead of 'Collections.sort(...)'.
	}
}
// === end ===