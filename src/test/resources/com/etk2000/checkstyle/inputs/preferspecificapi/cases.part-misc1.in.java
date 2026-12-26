package com.etk2000.checkstyle.inputs.preferspecificapi;

// === case: as_list_fresh_string_arrays ===
// imports: java.util.Arrays
class InputSpecificApiArraysAsListFreshStringArraysSliceViolation {
	void three() {
		final var list = Arrays.asList(new String[]{"a", "b", "c"}); // violation (warning) [javaRelease>=9][minSdk>=30]: Consider using 'List.of(...)' instead of 'Arrays.asList(...)'.
	}

	void two() {
		final var list = Arrays.asList(new String[]{"a", "b"}); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}
}
// === end ===

// === case: as_list_multiple_args ===
// imports: java.util.Arrays
class InputSpecificApiArraysAsListAsListMultipleArgsSliceViolation {
	void asListMultipleArgs() {
		final var list = Arrays.asList("a", "b", "c"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}
}
// === end ===

// === case: as_list_no_args ===
// imports: java.util.Arrays
class InputSpecificApiArraysAsListAsListNoArgsSliceViolation {
	void asListNoArgs() {
		final var list = Arrays.asList(); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of()' instead of 'Arrays.asList()'.
	}
}
// === end ===

// === case: as_list_pattern_in_string_not_anchored ===
// imports: java.util.Arrays
class InputSpecificApiArraysAsListAsListPatternInStringNotAnchoredSliceViolation {
	void m() {
		final var list = "Arrays.asList(" + Arrays.asList("s"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}
}
// === end ===

// === case: as_list_single_arg ===
// imports: java.util.Arrays
class InputSpecificApiArraysAsListAsListSingleArgSliceViolation {
	void asListSingleArg() {
		final var list = Arrays.asList("s"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}
}
// === end ===

// === case: as_list_text_block_continuation ===
// imports: java.util.Arrays
class InputSpecificApiArraysAsListAsListTextBlockContinuationSliceViolation {
	String m() {
		return """
				""" + Arrays.asList("a").toString(); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}
}
// === end ===

// === case: chained_call_get_zero ===
// imports: java.util.List
class InputSpecificApiReflectionChainedCallGetZeroSliceViolation {
	void chainedCallGetZero() {
		System.out.println(getList().get(0)); // violation [javaRelease>=21][minSdk>=35]: Use '.getFirst()' instead of '.get(0)'.
	}

	List<String> getList() {
		return List.of("a");
	}
}
// === end ===

// === case: chained_call_index_of_contains ===
// skip-reason: cannot rewrite: unrecognized API pattern
class InputSpecificApiIndexOfChainedCallIndexOfContainsSliceViolation {
	void chainedCallIndexOfContains() {
		if (getName().indexOf("foo") != -1) // violation: Use '.contains(...)' instead of '.indexOf(...) != -1'.
			System.out.println("found");
	}

	String getName() {
		return "food";
	}
}
// === end ===

// === case: chained_call_resolved_get_zero ===
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiReflectionChainedCallResolvedGetZeroSliceViolation {
	void chainedCallResolvedGetZero(List<String> list) {
		System.out.println(Collections.synchronizedList(list).get(0)); // violation [javaRelease>=21][minSdk>=35]: Use '.getFirst()' instead of '.get(0)'.
	}
}
// === end ===

// === case: chained_call_resolved_index_of_char ===
class InputSpecificApiIndexOfCharChainedCallResolvedIndexOfCharSliceViolation {
	void chainedCallResolvedIndexOfChar(Object obj) {
		final var i = obj.toString().indexOf("x"); // violation: Use 'indexOf('x')' instead of 'indexOf("x")'.
		System.out.println(i);
	}
}
// === end ===

// === case: chained_call_resolved_remove_first ===
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiReflectionChainedCallResolvedRemoveFirstSliceViolation {
	void chainedCallResolvedRemoveFirst(List<String> list) {
		Collections.synchronizedList(list).remove(0); // violation [javaRelease>=21][minSdk>=35]: Use '.removeFirst()' instead of '.remove(0)'.
	}
}
// === end ===

// === case: char_sequence_length_equals_zero ===
class InputSpecificApiIsEmptyCharSequenceLengthEqualsZeroSliceViolation {
	void m(CharSequence cs) {
		if (cs.length() == 0) // violation [javaRelease>=15][minSdk>=35]: Use '.isEmpty()' instead of '.length() == 0'.
			System.out.println("empty");
	}
}
// === end ===

// === case: clean_char_arg ===
class InputSpecificApiIndexOfCharCleanCharArgSliceViolation {
	void cleanCharArg(String s) {
		final var i = s.indexOf('x');
		System.out.println(i);
	}
}
// === end ===

// === case: clean_empty_string ===
class InputSpecificApiIndexOfCharCleanEmptyStringSliceViolation {
	void cleanEmptyString(String s) {
		// empty string has no char-literal equivalent
		final var i = s.indexOf("");
		System.out.println(i);
	}
}
// === end ===

// === case: clean_multi_char_string ===
class InputSpecificApiIndexOfCharCleanMultiCharStringSliceViolation {
	void cleanMultiCharString(String s) {
		final var i = s.indexOf("xy");
		System.out.println(i);
	}
}
// === end ===

// === case: clean_variable_arg ===
class InputSpecificApiIndexOfCharCleanVariableArgSliceViolation {
	void cleanVariableArg(String s, String needle) {
		final var i = s.indexOf(needle);
		System.out.println(i);
	}
}
// === end ===

// === case: collect_pattern_in_string_not_anchored ===
// imports: java.util.stream.Collectors
// imports: java.util.stream.Stream
class InputSpecificApiToListCollectPatternInStringNotAnchoredSliceViolation {
	void m() {
		final var result = ".collect(Collectors.toUnmodifiableList())" + Stream.of("a").collect(Collectors.toUnmodifiableList()); // violation [javaRelease>=16][minSdk>=34]: Use '.toList()' instead of '.collect(Collectors.toUnmodifiableList())'.
	}
}
// === end ===

// === case: collect_to_list_not_reported ===
// imports: java.util.List
// imports: java.util.stream.Collectors
class InputSpecificApiToListCollectToListNotReportedSliceViolation {
	void collectToList(List<String> list) {
		final var result = list.stream()
				.filter(s -> !s.isEmpty())
				.collect(Collectors.toList());
	}
}
// === end ===

// === case: collect_to_unmodifiable_list ===
// imports: java.util.List
// imports: java.util.Objects
// imports: java.util.stream.Collectors
class InputSpecificApiToListCollectToUnmodifiableListSliceViolation {
	void collectToUnmodifiableList(List<String> list) {
		final var result = list.stream()
				.filter(Objects::nonNull)
				.collect(Collectors.toUnmodifiableList()); // violation [javaRelease>=16][minSdk>=34]: Use '.toList()' instead of '.collect(Collectors.toUnmodifiableList())'.
	}
}
// === end ===

// === case: compact_constructor_scope ===
// skip-reason: cannot rewrite: unrecognized API pattern
record InputSpecificApiIndexOfCompactConstructorScopeSliceViolation(String value) {
	InputSpecificApiIndexOfCompactConstructorScopeSliceViolation {
		if (value.indexOf("foo") != -1) // violation: Use '.contains(...)' instead of '.indexOf(...) != -1'.
			throw new IllegalArgumentException();
	}
}
// === end ===

// === case: constructor_scope ===
class InputSpecificApiIsEmptyConstructorScopeSliceViolation {
	InputSpecificApiIsEmptyConstructorScopeSliceViolation(String value) {
		if (value.equals("")) // violation: Use '.isEmpty()' instead of '.equals("")'.
			throw new IllegalArgumentException();
	}
}
// === end ===

// === case: double_quote_escape ===
class InputSpecificApiIndexOfCharDoubleQuoteEscapeSliceViolation {
	void doubleQuoteEscape(String s) {
		final var i = s.indexOf("\""); // violation: Use 'indexOf('"')' instead of 'indexOf("\"")'.
		System.out.println(i);
	}
}
// === end ===

// === case: empty_list ===
// imports: java.util.Collections
class InputSpecificApiCollectionsEmptyEmptyListSliceViolation {
	void emptyList() {
		final var list = Collections.emptyList(); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of()' instead of 'Collections.emptyList()'.
	}
}
// === end ===

// === case: empty_list_pattern_in_string_not_anchored ===
// imports: java.util.Collections
class InputSpecificApiCollectionsEmptyEmptyListPatternInStringNotAnchoredSliceViolation {
	void m() {
		final var x = "Collections.emptyList()" + Collections.emptyList(); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of()' instead of 'Collections.emptyList()'.
	}
}
// === end ===

// === case: empty_map ===
// imports: java.util.Collections
class InputSpecificApiCollectionsEmptyEmptyMapSliceViolation {
	void emptyMap() {
		final var map = Collections.emptyMap(); // violation [javaRelease>=9][minSdk>=30]: Use 'Map.of()' instead of 'Collections.emptyMap()'.
	}
}
// === end ===

// === case: empty_set ===
// imports: java.util.Collections
class InputSpecificApiCollectionsEmptyEmptySetSliceViolation {
	void emptySet() {
		final var set = Collections.emptySet(); // violation [javaRelease>=9][minSdk>=30]: Use 'Set.of()' instead of 'Collections.emptySet()'.
	}
}
// === end ===

// === case: enum_constant_receiver_chained_call_returning_a_list ===
// imports: java.util.List
class InputSpecificApiEnumConstantReceiverChainedCallReturningAListSliceViolation {
	enum Palette {
		LIGHT;

		int first() {
			return LIGHT.items().get(0).length(); // violation [javaRelease>=21][minSdk>=35]: Use '.getFirst()' instead of '.get(0)'.
		}

		List<String> items() {
			return List.of("a");
		}
	}
}
// === end ===

// === case: enum_constant_receiver_not_reported_annotated_constant ===
class InputSpecificApiEnumConstantReceiverNotReportedAnnotatedConstantSliceViolation {
	enum Palette {
		@Deprecated
		LIGHT;

		int first() {
			return LIGHT.get(0);
		}

		int get(int index) {
			return index;
		}
	}
}
// === end ===

// === case: enum_constant_receiver_not_reported_fail_closed_rules ===
class InputSpecificApiEnumConstantReceiverNotReportedFailClosedRulesSliceViolation {
	enum Palette {
		LIGHT;

		boolean empty() {
			return LIGHT.size() == 0;
		}

		int first() {
			return LIGHT.remove(0) + LIGHT.indexOf("x");
		}

		int indexOf(String text) {
			return -1;
		}

		int remove(int index) {
			return index;
		}

		int size() {
			return 1;
		}
	}
}
// === end ===

// === case: enum_constant_receiver_not_reported_in_a_constant_body ===
class InputSpecificApiEnumConstantReceiverNotReportedInAConstantBodySliceViolation {
	enum Palette {
		LIGHT {
			@Override
			int pick() {
				return DARK.get(0) + DARK.get(DARK.size() - 1) + (DARK.indexOf("xy") != -1 ? 1 : 0);
			}
		},
		DARK;

		int get(int index) {
			return index;
		}

		int indexOf(String text) {
			return -1;
		}

		int pick() {
			return 0;
		}

		int size() {
			return 1;
		}
	}
}
// === end ===

// === case: enum_constant_receiver_not_reported_in_a_lambda ===
// imports: java.util.function.IntSupplier
class InputSpecificApiEnumConstantReceiverNotReportedInALambdaSliceViolation {
	enum Palette {
		LIGHT;

		IntSupplier first() {
			return () -> LIGHT.get(0);
		}

		int get(int index) {
			return index;
		}
	}
}
// === end ===

// === case: enum_constant_receiver_not_reported_in_a_local_enum ===
class InputSpecificApiEnumConstantReceiverNotReportedInALocalEnumSliceViolation {
	int m() {
		enum Local {
			A;

			int first() {
				return A.get(0);
			}

			int get(int index) {
				return index;
			}
		}

		return Local.A.first();
	}
}
// === end ===

// === case: enum_constant_receiver_not_reported_in_an_anonymous_class ===
class InputSpecificApiEnumConstantReceiverNotReportedInAnAnonymousClassSliceViolation {
	enum Palette {
		LIGHT;

		Object first() {
			return new Object() {
				@Override
				public String toString() {
					return String.valueOf(LIGHT.get(0));
				}
			};
		}

		int get(int index) {
			return index;
		}
	}
}
// === end ===

// === case: enum_constant_receiver_not_reported_in_enum_method ===
class InputSpecificApiEnumConstantReceiverNotReportedInEnumMethodSliceViolation {
	enum Palette {
		LIGHT;

		int get(int index) {
			return index;
		}

		int indexOf(String text) {
			return -1;
		}

		int pick() {
			return LIGHT.get(0) + LIGHT.get(LIGHT.size() - 1) + (LIGHT.indexOf("xy") != -1 ? 1 : 0);
		}

		int size() {
			return 1;
		}
	}
}
// === end ===

// === case: enum_constant_receiver_not_reported_in_nested_class ===
class InputSpecificApiEnumConstantReceiverNotReportedInNestedClassSliceViolation {
	enum Palette {
		LIGHT;

		static class Reader {
			int pick() {
				return LIGHT.get(0) + LIGHT.get(LIGHT.size() - 1) + (LIGHT.indexOf("xy") != -1 ? 1 : 0);
			}
		}

		int get(int index) {
			return index;
		}

		int indexOf(String text) {
			return -1;
		}

		int size() {
			return 1;
		}
	}
}
// === end ===

// === case: enum_constant_receiver_not_reported_in_static_method ===
class InputSpecificApiEnumConstantReceiverNotReportedInStaticMethodSliceViolation {
	enum Palette {
		LIGHT;

		static int pick() {
			return LIGHT.get(0) + LIGHT.get(LIGHT.size() - 1) + (LIGHT.indexOf("xy") != -1 ? 1 : 0);
		}

		int get(int index) {
			return index;
		}

		int indexOf(String text) {
			return -1;
		}

		int size() {
			return 1;
		}
	}
}
// === end ===

// === case: enum_constant_receiver_not_reported_qualified ===
class InputSpecificApiEnumConstantReceiverNotReportedQualifiedSliceViolation {
	enum Palette {
		LIGHT;

		int get(int index) {
			return index;
		}
	}

	int first() {
		return Palette.LIGHT.get(0);
	}
}
// === end ===

// === case: enum_constant_receiver_var_local_partner ===
// imports: java.util.List
class InputSpecificApiEnumConstantReceiverVarLocalPartnerSliceViolation {
	enum Palette {
		LIGHT;

		static int ends(List<String> source) {
			final var names = List.copyOf(source);
			return names.get(0).length() + names.get(names.size() - 1).length(); // violation [javaRelease>=21][minSdk>=35]: Use '.getFirst()' instead of '.get(0)'. // violation [javaRelease>=21][minSdk>=35]: Use '.getLast()' instead of '.get(size() - 1)'.
		}
	}
}
// === end ===

// === case: enum_constant_string_builder_field_not_reported ===
class InputSpecificApiEnumConstantStringBuilderFieldNotReportedSliceViolation {
	enum Palette {
		LIGHT;

		static boolean blank() {
			return LIGHT.text.equals("");
		}

		final StringBuilder text = new StringBuilder();
	}
}
// === end ===

// === case: enum_constant_string_reads ===
class InputSpecificApiEnumConstantStringReadsSliceViolation {
	enum Palette {
		LIGHT;

		static boolean blank() {
			return LIGHT.text.equals("") || LIGHT.name().strip().isEmpty(); // violation: Use '.isEmpty()' instead of '.equals("")'. // violation [javaRelease>=11][minSdk>=33]: Use '.isBlank()' instead of '.strip().isEmpty()'.
		}

		final String text = "";
	}

	String spaced() {
		return Palette.LIGHT.text.replaceAll("x", "y"); // violation: Use '.replace(...)' instead of '.replaceAll(...)'.
	}
}
// === end ===

// === case: equals_empty ===
class InputSpecificApiStringMethodEqualsEmptySliceViolation {
	void equalsEmpty(String s) {
		if (s.equals("")) // violation: Use '.isEmpty()' instead of '.equals("")'.
			System.out.println("empty");
	}
}
// === end ===

// === case: equals_empty_beside_a_class_type_parameter_not_named_string ===
class InputSpecificApiEqualsEmptyBesideAClassTypeParameterNotNamedStringSliceViolation {
	static class Box<T> {
		boolean m(String s) {
			return s.equals(""); // violation: Use '.isEmpty()' instead of '.equals("")'.
		}
	}
}
// === end ===

// === case: equals_empty_beside_an_annotation_type_not_named_string ===
class InputSpecificApiEqualsEmptyBesideAnAnnotationTypeNotNamedStringSliceViolation {
	@interface Strings {
	}

	boolean m(String s) {
		return s.equals(""); // violation: Use '.isEmpty()' instead of '.equals("")'.
	}
}
// === end ===

// === case: equals_empty_field_read_through_a_same_file_variable ===
class InputSpecificApiStringMethodEqualsEmptyFieldReadThroughASameFileVariableSliceViolation {
	String name = "";

	void m(InputSpecificApiStringMethodEqualsEmptyFieldReadThroughASameFileVariableSliceViolation other) {
		System.out.println(other.name.equals("")); // violation: Use '.isEmpty()' instead of '.equals("")'.
	}
}
// === end ===

// === case: equals_empty_for_each_var_over_a_parameterized_iterable ===
// imports: java.util.Iterator
// imports: java.util.List
class InputSpecificApiStringMethodEqualsEmptyForEachVarOverAParameterizedIterableSliceViolation {
	static class Rows implements Iterable<String> {
		@Override
		public Iterator<String> iterator() {
			return List.of("a").iterator();
		}
	}

	boolean anyEmpty(Rows rows) {
		for (var row : rows) {
			if (row.equals("")) // violation: Use '.isEmpty()' instead of '.equals("")'.
				return true;
		}
		return false;
	}
}
// === end ===

// === case: equals_empty_foreign_receiver_rejected ===
class InputSpecificApiStringMethodEqualsEmptyForeignReceiverRejectedSliceViolation {
	void m(Object o, String s) {
		if (o.equals("") || s.equals("")) // violation: Use '.isEmpty()' instead of '.equals("")'.
			System.out.println("empty");
	}
}
// === end ===

// === case: equals_empty_not_reported_annotation_type_named_string ===
class InputSpecificApiEqualsEmptyNotReportedAnnotationTypeNamedStringSliceViolation {
	@interface String {
	}

	boolean m(String s) {
		return s.equals("");
	}
}
// === end ===

// === case: equals_empty_not_reported_class_type_parameter_named_string ===
class InputSpecificApiEqualsEmptyNotReportedClassTypeParameterNamedStringSliceViolation {
	static class Box<String> {
		boolean m(String s) {
			return s.equals("");
		}
	}
}
// === end ===

// === case: equals_empty_not_reported_for_each_var_over_a_raw_iterable ===
// imports: java.util.Iterator
// imports: java.util.List
class InputSpecificApiStringMethodEqualsEmptyNotReportedForEachVarOverARawIterableSliceViolation {
	static class Rows implements Iterable {
		@Override
		public Iterator<String> iterator() {
			return List.of("a").iterator();
		}
	}

	boolean anyEmpty(Rows rows) {
		for (var row : rows) {
			if (row.equals(""))
				return true;
		}
		return false;
	}
}
// === end ===

// === case: equals_empty_package_private_member_string_other_package ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathPackagePrivateString
class InputSpecificApiStringMethodEqualsEmptyPackagePrivateMemberStringOtherPackageSliceViolation extends ClasspathPackagePrivateString {
	boolean empty(String s) {
		return s.equals(""); // violation: Use '.isEmpty()' instead of '.equals("")'.
	}
}
// === end ===

// === case: equals_empty_package_private_member_string_same_package ===
// package: com.etk2000.checkstyle.testhelpers
class InputSpecificApiStringMethodEqualsEmptyPackagePrivateMemberStringSamePackageSliceViolation extends ClasspathPackagePrivateString {
	boolean empty(String s) {
		return s.equals("");
	}

	boolean emptyOf(Object o) {
		return o.toString().equals(""); // violation: Use '.isEmpty()' instead of '.equals("")'.
	}
}
// === end ===

// === case: equals_empty_pattern_in_comment_not_anchored ===
class InputSpecificApiStringMethodEqualsEmptyPatternInCommentNotAnchoredSliceViolation {
	void m(String s) {
		if (/* .equals("") */ s.equals("")) // violation: Use '.isEmpty()' instead of '.equals("")'.
			System.out.println("x");
	}
}
// === end ===

// === case: equals_empty_qualified_string_parameter ===
class InputSpecificApiStringMethodEqualsEmptyQualifiedStringParameterSliceViolation {
	void m(java.lang.String s) {
		if (s.equals("")) // violation: Use '.isEmpty()' instead of '.equals("")'.
			System.out.println("empty");
	}
}
// === end ===

// === case: equals_empty_same_file_call_returning_string ===
class InputSpecificApiStringMethodEqualsEmptySameFileCallReturningStringSliceViolation {
	String getName() {
		return "";
	}

	void m() {
		System.out.println(getName().equals("")); // violation: Use '.isEmpty()' instead of '.equals("")'.
	}
}
// === end ===

// === case: equals_empty_string_builder_to_string ===
class InputSpecificApiStringMethodEqualsEmptyStringBuilderToStringSliceViolation {
	void m(StringBuilder sb) {
		if (sb.toString().equals("")) // violation: Use '.isEmpty()' instead of '.equals("")'.
			System.out.println("empty");
	}
}
// === end ===

// === case: equals_empty_this_qualified_string_field ===
class InputSpecificApiStringMethodEqualsEmptyThisQualifiedStringFieldSliceViolation {
	String name = "";

	void m(String name) {
		if (this.name.equals("")) // violation: Use '.isEmpty()' instead of '.equals("")'.
			System.out.println("empty");
	}
}
// === end ===

// === case: escape_backslash ===
class InputSpecificApiIndexOfCharEscapeBackslashSliceViolation {
	void escapeBackslash(String s) {
		final var i = s.indexOf("\\"); // violation: Use 'indexOf('\\')' instead of 'indexOf("\\")'.
		System.out.println(i);
	}
}
// === end ===

// === case: escape_newline ===
class InputSpecificApiIndexOfCharEscapeNewlineSliceViolation {
	void escapeNewline(String s) {
		final var i = s.indexOf("\n"); // violation: Use 'indexOf('\n')' instead of 'indexOf("\n")'.
		System.out.println(i);
	}
}
// === end ===

// === case: for_each_var_receiver_get_zero_list_element ===
// imports: java.util.List
class InputSpecificApiForEachVarReceiverGetZeroListElementSliceViolation {
	void first(List<List<String>> rows) {
		for (var row : rows)
			System.out.println(row.get(0)); // violation [javaRelease>=21][minSdk>=35]: Use '.getFirst()' instead of '.get(0)'.
	}
}
// === end ===

// === case: for_each_var_receiver_get_zero_not_reported_map_element ===
// imports: java.util.List
// imports: java.util.Map
class InputSpecificApiForEachVarReceiverGetZeroNotReportedMapElementSliceViolation {
	void first(List<Map<Integer, String>> rows) {
		for (var row : rows)
			System.out.println(row.get(0));
	}
}
// === end ===

// === case: for_each_var_receiver_get_zero_not_reported_unproven_iterable ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputSpecificApiForEachVarReceiverGetZeroNotReportedUnprovenIterableSliceViolation {
	void first(boolean flag, List<List<String>> a, ArrayList<List<String>> b) {
		for (var row : flag ? a : b)
			System.out.println(row.get(0));
	}
}
// === end ===

// === case: format_block_comment ===
class InputSpecificApiStringFormatFormatBlockCommentSliceViolation {
	void formatBlockComment(String name) {
		final var s = String.format("Hi %s", name /* ) */); // violation [javaRelease>=15][minSdk>=34]: Use '.formatted(...)' instead of 'String.format(...)'.
	}
}
// === end ===

// === case: format_char_literal_in_args ===
class InputSpecificApiStringFormatFormatCharLiteralInArgsSliceViolation {
	void formatCharLiteralInArgs() {
		final var s = String.format("%c", ')'); // violation [javaRelease>=15][minSdk>=34]: Use '.formatted(...)' instead of 'String.format(...)'.
	}
}
// === end ===

// === case: format_escaped_quotes ===
class InputSpecificApiStringFormatFormatEscapedQuotesSliceViolation {
	void formatEscapedQuotes(String name) {
		final var s = String.format("Say \"hi\"", name); // violation [javaRelease>=15][minSdk>=34]: Use '.formatted(...)' instead of 'String.format(...)'.
	}
}
// === end ===

// === case: format_nested_parens ===
class InputSpecificApiStringFormatFormatNestedParensSliceViolation {
	void formatNestedParens() {
		final var s = String.format("Hello %s", getName()); // violation [javaRelease>=15][minSdk>=34]: Use '.formatted(...)' instead of 'String.format(...)'.
	}

	String getName() {
		return "x";
	}
}
// === end ===

// === case: format_non_literal_first_rejected ===
class InputSpecificApiStringFormatNonLiteralFirstRejectedSliceViolation {
	void m(String fmt, String a) {
		final var s = String.format(fmt, a) + String.format("%s", a); // violation [javaRelease>=15][minSdk>=34]: Use '.formatted(...)' instead of 'String.format(...)'.
	}
}
// === end ===

// === case: format_one_arg ===
class InputSpecificApiStringFormatFormatOneArgSliceViolation {
	void formatOneArg(String name) {
		final var s = String.format("Hello %s", name); // violation [javaRelease>=15][minSdk>=34]: Use '.formatted(...)' instead of 'String.format(...)'.
	}
}
// === end ===

// === case: format_pattern_in_string_not_anchored ===
class InputSpecificApiStringFormatFormatPatternInStringNotAnchoredSliceViolation {
	void m(int n) {
		final var s = "String.format(" + String.format("%d", n); // violation [javaRelease>=15][minSdk>=34]: Use '.formatted(...)' instead of 'String.format(...)'.
	}
}
// === end ===

// === case: format_single_literal ===
class InputSpecificApiStringFormatFormatSingleLiteralSliceViolation {
	void formatSingleLiteral() {
		final var s = String.format("literal"); // violation [javaRelease>=15][minSdk>=34]: Use 'the value directly' instead of 'String.format(value)'.
	}
}
// === end ===

// === case: format_string_literal_paren ===
class InputSpecificApiStringFormatFormatStringLiteralParenSliceViolation {
	void formatStringLiteralParen(String name) {
		final var s = String.format("Result (%s)", name); // violation [javaRelease>=15][minSdk>=34]: Use '.formatted(...)' instead of 'String.format(...)'.
	}
}
// === end ===

// === case: format_strip_empty_literal ===
class InputSpecificApiStringFormatFormatStripEmptyLiteralSliceViolation {
	void formatStripEmptyLiteral() {
		final var s = String.format(""); // violation [javaRelease>=15][minSdk>=34]: Use 'the value directly' instead of 'String.format(value)'.
	}
}
// === end ===

// === case: format_strip_escape_backslash ===
class InputSpecificApiStringFormatFormatStripEscapeBackslashSliceViolation {
	void formatStripEscapeBackslash() {
		final var s = String.format("dir\\"); // violation [javaRelease>=15][minSdk>=34]: Use 'the value directly' instead of 'String.format(value)'.
	}
}
// === end ===

// === case: format_strip_escape_newline ===
class InputSpecificApiStringFormatFormatStripEscapeNewlineSliceViolation {
	void formatStripEscapeNewline() {
		final var s = String.format("a\nb"); // violation [javaRelease>=15][minSdk>=34]: Use 'the value directly' instead of 'String.format(value)'.
	}
}
// === end ===

// === case: format_strip_escape_space ===
class InputSpecificApiStringFormatFormatStripEscapeSpaceSliceViolation {
	void formatStripEscapeSpace() {
		final var s = String.format("\s"); // violation [javaRelease>=15][minSdk>=34]: Use 'the value directly' instead of 'String.format(value)'.
	}
}
// === end ===

// === case: format_strip_escaped_apostrophe ===
class InputSpecificApiStringFormatFormatStripEscapedApostropheSliceViolation {
	void formatStripEscapedApostrophe() {
		final var s = String.format("it\'s"); // violation [javaRelease>=15][minSdk>=34]: Use 'the value directly' instead of 'String.format(value)'.
	}
}
// === end ===

// === case: format_strip_escaped_quotes ===
class InputSpecificApiStringFormatFormatStripEscapedQuotesSliceViolation {
	void formatStripEscapedQuotes() {
		final var s = String.format("say \"hi\""); // violation [javaRelease>=15][minSdk>=34]: Use 'the value directly' instead of 'String.format(value)'.
	}
}
// === end ===

// === case: format_strip_octal_dollar ===
class InputSpecificApiStringFormatFormatStripOctalDollarSliceViolation {
	void formatStripOctalDollar() {
		final var s = String.format("\044"); // violation [javaRelease>=15][minSdk>=34]: Use 'the value directly' instead of 'String.format(value)'.
	}
}
// === end ===

// === case: format_strip_unicode_dollar ===
class InputSpecificApiStringFormatFormatStripUnicodeDollarSliceViolation {
	void formatStripUnicodeDollar() {
		final var s = String.format("\u0024"); // violation [javaRelease>=15][minSdk>=34]: Use 'the value directly' instead of 'String.format(value)'.
	}
}
// === end ===

// === case: format_strip_unicode_escaped_backslash_newline ===
class InputSpecificApiStringFormatFormatStripUnicodeEscapedBackslashNewlineSliceViolation {
	void m() {
		final var s = String.format("\u005cn"); // violation [javaRelease>=15][minSdk>=34]: Use 'the value directly' instead of 'String.format(value)'.
	}
}
// === end ===

// === case: format_trailing_backslash_in_literal ===
class InputSpecificApiStringFormatFormatTrailingBackslashInLiteralSliceViolation {
	void formatTrailingBackslashInLiteral(String path) {
		final var s = String.format("dir\\", path); // violation [javaRelease>=15][minSdk>=34]: Use '.formatted(...)' instead of 'String.format(...)'.
	}
}
// === end ===

// === case: format_two_args ===
class InputSpecificApiStringFormatFormatTwoArgsSliceViolation {
	void formatTwoArgs(String name, int age) {
		final var s = String.format("Hello %s, age %d", name, age); // violation [javaRelease>=15][minSdk>=34]: Use '.formatted(...)' instead of 'String.format(...)'.
	}
}
// === end ===