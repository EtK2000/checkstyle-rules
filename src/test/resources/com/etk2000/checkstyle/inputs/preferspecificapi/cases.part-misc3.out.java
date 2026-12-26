package com.etk2000.checkstyle.inputs.preferspecificapi;

// === case: sort_no_comparator_nested_arg ===
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiCollectionsSortSortNoComparatorNestedArgSliceViolation {
	List<String> getList() {
		return List.of();
	}

	void sortNoComparatorNestedArg() {
		getList().sort(null);
	}
}
// === end ===

// === case: sort_pattern_in_comment_not_anchored ===
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiCollectionsSortSortPatternInCommentNotAnchoredSliceViolation {
	void m(List<String> list) {
		/* Collections.sort( */ list.sort(null);
	}
}
// === end ===

// === case: sort_with_block_comment ===
// imports: java.util.Collections
// imports: java.util.Comparator
// imports: java.util.List
class InputSpecificApiCollectionsSortSortWithBlockCommentSliceViolation {
	void sortWithBlockComment(List<String> list, Comparator<String> cmp) {
		list.sort(cmp /* ) */);
	}
}
// === end ===

// === case: sort_with_comparator ===
// imports: java.util.Collections
// imports: java.util.Comparator
// imports: java.util.List
class InputSpecificApiCollectionsSortSortWithComparatorSliceViolation {
	void sortWithComparator(List<String> list) {
		list.sort(Comparator.naturalOrder());
	}
}
// === end ===

// === case: sort_with_comparator_char_literal ===
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiCollectionsSortSortWithComparatorCharLiteralSliceViolation {
	void sortWithComparatorCharLiteral(List<String> list) {
		list.sort((a, b) -> Character.compare(a.charAt(0), '('));
	}
}
// === end ===

// === case: sort_with_lambda_comparator ===
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiCollectionsSortSortWithLambdaComparatorSliceViolation {
	void sortWithLambdaComparator(List<String> list) {
		list.sort((a, b) -> a.compareTo(b));
	}
}
// === end ===

// === case: sort_with_string_literal_paren ===
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiCollectionsSortSortWithStringLiteralParenSliceViolation {
	void sortWithStringLiteralParen(List<String> list) {
		list.sort((a, b) -> a.replace("(", ")").compareTo(b));
	}
}
// === end ===

// === case: static_init_scope ===
// imports: java.util.Arrays
// imports: java.util.List
class InputSpecificApiArraysAsListStaticInitScopeSliceViolation {
	static {
		final var list = List.of("a");
	}
}
// === end ===

// === case: stream_count ===
// imports: java.util.List
class InputSpecificApiStreamStreamCountSliceViolation {
	void streamCount(List<String> list) {
		final var count = list.size();
	}
}
// === end ===

// === case: stream_count_discarded_comment_rejected ===
// skip-reason: cannot rewrite: unrecognized API pattern
// imports: java.util.List
class InputSpecificApiStreamCountDiscardedCommentRejectedSliceViolation {
	long streamCountDiscardedCommentRejected(List<String> list) {
		return list.stream()/*c*/.count();
	}
}
// === end ===

// === case: stream_count_pattern_in_string_not_anchored ===
// imports: java.util.List
class InputSpecificApiStreamStreamCountPatternInStringNotAnchoredSliceViolation {
	void m(List<String> list) {
		final var c = ".stream().count()" + list.size();
	}
}
// === end ===

// === case: stream_find_first_is_present ===
// imports: java.util.List
class InputSpecificApiStreamStreamFindFirstIsPresentSliceViolation {
	void streamFindFirstIsPresent(List<String> list) {
		if (!list.isEmpty())
			System.out.println("not empty");
	}
}
// === end ===

// === case: stream_find_first_is_present_already_negated ===
// imports: java.util.List
class InputSpecificApiStreamStreamFindFirstIsPresentAlreadyNegatedSliceViolation {
	void streamFindFirstIsPresentAlreadyNegated(List<String> list) {
		if (list.isEmpty())
			System.out.println("empty");
	}
}
// === end ===

// === case: stream_find_first_is_present_dotted_receiver ===
// imports: java.util.List
class InputSpecificApiStreamStreamFindFirstIsPresentDottedReceiverSliceViolation {
	List<String> list;

	void streamFindFirstIsPresentDottedReceiver(InputSpecificApiStreamStreamFindFirstIsPresentDottedReceiverSliceViolation obj) {
		if (!obj.list.isEmpty())
			System.out.println("not empty");
	}
}
// === end ===

// === case: stream_find_first_is_present_method_receiver ===
// imports: java.util.List
class InputSpecificApiStreamFindFirstIsPresentMethodReceiverSliceViolation {
	List<String> getList() {
		return List.of();
	}

	void streamFindFirstIsPresentMethodReceiver() {
		if (!getList().isEmpty())
			return;
	}
}
// === end ===

// === case: stream_find_first_is_present_pattern_in_string_not_anchored ===
// imports: java.util.List
class InputSpecificApiStreamStreamFindFirstIsPresentPatternInStringNotAnchoredSliceViolation {
	void m(List<String> list) {
		if (".stream().findFirst().isPresent()".isEmpty() || !list.isEmpty())
			System.out.println("x");
	}
}
// === end ===

// === case: stream_for_each ===
// imports: java.util.List
class InputSpecificApiStreamStreamForEachSliceViolation {
	void streamForEach(List<String> list) {
		list.forEach(System.out::println);
	}
}
// === end ===

// === case: stream_for_each_pattern_in_comment_not_anchored ===
// imports: java.util.List
class InputSpecificApiStreamStreamForEachPatternInCommentNotAnchoredSliceViolation {
	void m(List<String> list) {
		/* .stream().forEach( */ list.forEach(System.out::println);
	}
}
// === end ===

// === case: super_field_hidden_by_a_nearer_field_not_reported ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathDoc
// imports: com.nonexistent.Label
class InputSpecificApiSuperFieldHiddenByANearerFieldNotReportedSliceViolation {
	interface Named {
		String label = "";
	}

	enum Kind implements Named {
		CONSTANT {
			boolean blank() {
				return super.label.equals("");
			}
		};

		final Label label = null;
	}

	static class Base {
		String label = "";
	}

	static class Leaf extends Middle {
		boolean blank() {
			return super.label.equals("") || super.label.strip().isEmpty() || super.label.replaceAll("x", "y") != null;
		}
	}

	static class Middle extends Base {
		Label label;
	}

	static class Nested<T> {
		class Inner {
		}
	}

	static class ParameterizedLeaf extends ParameterizedMiddle {
		boolean blank() {
			return super.label.equals("");
		}
	}

	static class ParameterizedMiddle extends Base {
		Nested<String>.Inner label;
	}

	static class ResolvableLeaf extends ResolvableMiddle {
		boolean blank() {
			return super.label.equals("");
		}
	}

	static class ResolvableMiddle extends Base {
		ClasspathDoc label;
	}
}
// === end ===

// === case: super_field_not_hidden ===
class InputSpecificApiSuperFieldNotHiddenSliceViolation {
	interface Named {
		String label = "";
	}

	enum Kind implements Named {
		CONSTANT {
			boolean blank() {
				return super.label.isEmpty();
			}
		}
	}

	static class Base {
		String label = "";
	}

	static class Leaf extends Middle {
		boolean blank() {
			return super.label.isEmpty() || super.label.isBlank() || super.label.replace("x", "y") != null;
		}
	}

	static class Middle extends Base {
	}
}
// === end ===

// === case: this_qualified_field_get_zero ===
// imports: java.util.List
// imports: java.util.Map
class InputSpecificApiReflectionThisQualifiedFieldGetZeroSliceViolation {
	private final List<String> items = List.of("a");

	void thisQualifiedFieldGetZero(Map<Integer, String> items) {
		System.out.println(this.items.getFirst());
	}
}
// === end ===

// === case: this_qualified_field_size_zero ===
// imports: java.util.Map
class InputSpecificApiIsEmptyThisQualifiedFieldSizeZeroSliceViolation {
	private final Map<Integer, String> byId = Map.of();

	void thisQualifiedFieldSizeZero(String byId) {
		if (this.byId.isEmpty())
			System.out.println("empty");
	}
}
// === end ===

// === case: to_array_integer ===
// imports: java.util.List
class InputSpecificApiToArrayToArrayIntegerSliceViolation {
	void toArrayInteger(List<Integer> list) {
		final var arr = list.toArray(Integer[]::new);
	}
}
// === end ===

// === case: to_array_method_receiver ===
// imports: java.util.List
class InputSpecificApiToArrayToArrayMethodReceiverSliceViolation {
	List<String> getList() {
		return List.of();
	}

	void toArrayMethodReceiver() {
		final var arr = getList().toArray(String[]::new);
	}
}
// === end ===

// === case: to_array_non_zero_first_rejected ===
// imports: java.util.List
class InputSpecificApiToArrayNonZeroFirstRejectedSliceViolation {
	int m(List<String> a, List<String> b) {
		return a.toArray(new String[5]).length + b.toArray(String[]::new).length;
	}
}
// === end ===

// === case: to_array_pattern_in_string_not_anchored ===
// imports: java.util.List
class InputSpecificApiToArrayToArrayPatternInStringNotAnchoredSliceViolation {
	void m(List<String> list) {
		final var s = ".toArray(new String[0])" + list.toArray(String[]::new);
	}
}
// === end ===

// === case: to_array_qualified ===
// imports: java.util.List
class InputSpecificApiToArrayToArrayQualifiedSliceViolation {
	void toArrayQualified(List<String> list) {
		final var arr = list.toArray(java.lang.String[]::new);
	}
}
// === end ===

// === case: to_array_string ===
// imports: java.util.List
class InputSpecificApiToArrayToArrayStringSliceViolation {
	void toArrayString(List<String> list) {
		final var arr = list.toArray(String[]::new);
	}
}
// === end ===

// === case: trim_length_equals_zero ===
class InputSpecificApiTrimIsBlankTrimLengthEqualsZeroSliceViolation {
	void trimLengthEqualsZero(String s) {
		if (s.trim().isEmpty())
			System.out.println("blank");
	}
}
// === end ===

// === case: trim_length_equals_zero_chained_resolved_receiver ===
class InputSpecificApiTrimLengthEqualsZeroChainedResolvedReceiverSliceViolation {
	boolean m(Object obj) {
		return obj.toString().trim().isEmpty();
	}
}
// === end ===

// === case: trim_length_equals_zero_this_qualified_receiver ===
class InputSpecificApiTrimLengthEqualsZeroThisQualifiedReceiverSliceViolation {
	String name = "";

	boolean m(String name) {
		return this.name.trim().isEmpty();
	}
}
// === end ===

// === case: trim_length_greater_equal_one ===
class InputSpecificApiTrimIsBlankTrimLengthGreaterEqualOneSliceViolation {
	void trimLengthGreaterEqualOne(String s) {
		if (!s.trim().isEmpty())
			System.out.println("not blank");
	}
}
// === end ===

// === case: trim_length_greater_than_zero ===
class InputSpecificApiTrimIsBlankTrimLengthGreaterThanZeroSliceViolation {
	void trimLengthGreaterThanZero(String s) {
		if (!s.trim().isEmpty())
			System.out.println("not blank");
	}
}
// === end ===

// === case: trim_length_in_compound_reversed_condition ===
class InputSpecificApiTrimIsBlankTrimLengthInCompoundReversedConditionSliceViolation {
	void m(String s, int x) {
		if (0 != x && !s.trim().isEmpty())
			System.out.println("not blank");
	}
}
// === end ===

// === case: trim_length_less_equal_zero ===
class InputSpecificApiTrimIsBlankTrimLengthLessEqualZeroSliceViolation {
	void trimLengthLessEqualZero(String s) {
		if (s.trim().isEmpty())
			System.out.println("blank");
	}
}
// === end ===

// === case: trim_length_less_than_one ===
class InputSpecificApiTrimIsBlankTrimLengthLessThanOneSliceViolation {
	void trimLengthLessThanOne(String s) {
		if (s.trim().isEmpty())
			System.out.println("blank");
	}
}
// === end ===

// === case: trim_length_multiple_occurrences_first_rejected ===
class InputSpecificApiTrimLengthMultipleOccurrencesFirstRejectedSliceViolation {
	void trimLengthMultipleOccurrencesFirstRejected(String a, String b) {
		if (a.trim().length() == 0xF || b.trim().isEmpty())
			return;
	}
}
// === end ===

// === case: trim_length_not_equals_zero ===
class InputSpecificApiTrimIsBlankTrimLengthNotEqualsZeroSliceViolation {
	void trimLengthNotEqualsZero(String s) {
		if (!s.trim().isEmpty())
			System.out.println("not blank");
	}
}
// === end ===

// === case: trim_length_not_equals_zero_already_negated ===
class InputSpecificApiTrimLengthNotEqualsZeroAlreadyNegatedSliceViolation {
	boolean m(String s) {
		return !(!s.trim().isEmpty());
	}
}
// === end ===

// === case: trim_length_reversed_first_rejected_second_accepted ===
class InputSpecificApiTrimLengthReversedFirstRejectedSecondAcceptedSliceViolation {
	void trimLengthReversedFirstRejectedSecondAccepted(String s, int idx10) {
		if (idx10 == 0 && s.trim().isEmpty())
			return;
	}
}
// === end ===

// === case: trim_then_strip_length_equals_zero ===
class InputSpecificApiStripLengthTrimThenStripLengthEqualsZeroSliceViolation {
	boolean m(String s) {
		return s.trim().isBlank();
	}
}
// === end ===

// === case: unicode_escape ===
class InputSpecificApiIndexOfCharNonAsciiUnicodeEscapeSliceViolation {
	void unicodeEscape(String s) {
		final var i = s.indexOf('\u00e9');
		System.out.println(i);
	}
}
// === end ===

// === case: unmodifiable_as_list ===
// imports: java.util.Arrays
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiCopyOfUnmodifiableAsListSliceViolation {
	void unmodifiableAsList() {
		final var list = List.of("a", "b");
	}
}
// === end ===

// === case: unmodifiable_as_list_block_comment ===
// imports: java.util.Arrays
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiCopyOfUnmodifiableAsListBlockCommentSliceViolation {
	void unmodifiableAsListBlockComment() {
		final var list = List.of("a" /* ) */, "b");
	}
}
// === end ===

// === case: unmodifiable_as_list_fresh_array_of_three_warns ===
// imports: java.util.Arrays
// imports: java.util.Collections
class InputSpecificApiCopyOfUnmodifiableAsListFreshArrayOfThreeSliceViolation {
	void m() {
		final var list = Collections.unmodifiableList(Arrays.asList(new int[][]{{1}, {2}, {3}}));
	}
}
// === end ===

// === case: unmodifiable_as_list_fresh_array_of_two ===
// imports: java.util.Arrays
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiCopyOfUnmodifiableAsListFreshArrayOfTwoSliceViolation {
	void m() {
		final var list = List.of(new int[][]{{1}, {2}});
	}
}
// === end ===

// === case: unmodifiable_as_list_fresh_string_arrays ===
// imports: java.util.Arrays
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiCopyOfUnmodifiableAsListFreshStringArraysSliceViolation {
	void three() {
		final var list = Collections.unmodifiableList(Arrays.asList(new String[]{"a", "b", "c"}));
	}

	void two() {
		final var list = List.of(new String[]{"a", "b"});
	}
}
// === end ===

// === case: unmodifiable_as_list_nested_call ===
// imports: java.util.Arrays
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiCopyOfUnmodifiableAsListNestedCallSliceViolation {
	void unmodifiableAsListNestedCall() {
		final var list = List.of(String.valueOf(1), String.valueOf(2));
	}
}
// === end ===

// === case: unmodifiable_as_list_paren_in_char ===
// imports: java.util.Arrays
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiCopyOfUnmodifiableAsListParenInCharSliceViolation {
	void unmodifiableAsListParenInChar() {
		final var list = List.of(')', '(');
	}
}
// === end ===

// === case: unmodifiable_as_list_paren_in_string ===
// imports: java.util.Arrays
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiCopyOfUnmodifiableAsListParenInStringSliceViolation {
	void unmodifiableAsListParenInString() {
		final var list = List.of("(", ")");
	}
}
// === end ===

// === case: unmodifiable_as_list_plain_chars ===
// imports: java.util.Arrays
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiCopyOfUnmodifiableAsListPlainCharsSliceViolation {
	void unmodifiableAsListPlainChars() {
		final var list = List.of('a', 'b');
	}
}
// === end ===

// === case: unmodifiable_list ===
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiCopyOfUnmodifiableListSliceViolation {
	void unmodifiableList(List<String> list) {
		final var result = List.copyOf(List.copyOf(list));
	}
}
// === end ===

// === case: unmodifiable_map ===
// imports: java.util.Collections
// imports: java.util.Map
class InputSpecificApiCopyOfUnmodifiableMapSliceViolation {
	void unmodifiableMap(Map<String, String> map) {
		final var result = Map.copyOf(Map.copyOf(map));
	}
}
// === end ===

// === case: unmodifiable_set ===
// imports: java.util.Collections
// imports: java.util.Set
class InputSpecificApiCopyOfUnmodifiableSetSliceViolation {
	void unmodifiableSet(Set<String> set) {
		final var result = Set.copyOf(Set.copyOf(set));
	}
}
// === end ===

// === case: unresolvable_resource_receiver_index_of_not_reported ===
class InputSpecificApiIndexOfUnresolvableResourceReceiverIndexOfNotReportedSliceViolation {
	static class Buffer implements AutoCloseable {
		@Override
		public void close() {
		}

		int indexOf(String text) {
			return text.length();
		}
	}

	static class Left extends Buffer {
	}

	static class Right extends Buffer {
	}

	void unresolvableResourceReceiverIndexOf(boolean flag) {
		try (var buffer = flag ? new Left() : new Right()) {
			if (buffer.indexOf("xy") >= 0)
				System.out.println("found");
		}
	}
}
// === end ===

// === case: values_contains ===
// imports: java.util.Map
class InputSpecificApiMapChainValuesContainsSliceViolation {
	void valuesContains(Map<String, String> map) {
		if (map.containsValue("value"))
			System.out.println("found");
	}
}
// === end ===

// === case: values_contains_pattern_in_string_not_anchored ===
// imports: java.util.Map
class InputSpecificApiMapChainValuesContainsPatternInStringNotAnchoredSliceViolation {
	void m(Map<String, String> map) {
		if (".values().contains(".isEmpty() || map.containsValue("value"))
			System.out.println("x");
	}
}
// === end ===

// === case: var_alias_of_a_list_parameter ===
// imports: java.util.List
class InputSpecificApiVarAliasOfAListParameterSliceViolation {
	int m(List<String> names) {
		final var copy = names;
		if (copy.isEmpty())
			return 0;

		System.out.println(copy.removeFirst());
		return copy.getFirst().length();
	}
}
// === end ===

// === case: var_alias_of_a_pattern_variable ===
class InputSpecificApiVarAliasOfAPatternVariableSliceViolation {
	void m(Object o) {
		if (o instanceof String s) {
			final var copy = s;
			System.out.println(copy.isEmpty());
		}
	}
}
// === end ===

// === case: var_alias_of_a_string_parameter_index_of ===
class InputSpecificApiVarAliasOfAStringParameterIndexOfSliceViolation {
	int m(String text) {
		final var str = text;
		return str.indexOf('x');
	}
}
// === end ===

// === case: var_alias_of_an_enum_constant_not_reported ===
class InputSpecificApiVarAliasOfAnEnumConstantNotReportedSliceViolation {
	enum Palette {
		LIGHT;

		static int shade() {
			final var shade = LIGHT;
			return shade.get(0);
		}

		int get(int index) {
			return index;
		}
	}
}
// === end ===

// === case: var_local_get_size_minus_one_not_reported_on_a_proven_map ===
// imports: java.util.Map
class InputSpecificApiReflectionVarLocalGetSizeMinusOneNotReportedOnAProvenMapSliceViolation {
	void varLocalGetSizeMinusOne() {
		final var map = Map.of(0, "a", 1, "b");
		System.out.println(map.get(map.size() - 1));
	}
}
// === end ===

// === case: var_receiver_get_zero_not_reported_beside_a_file_wide_pattern_of_its_name ===
// imports: java.util.List
// imports: java.util.Map
class InputSpecificApiVarReceiverGetZeroNotReportedBesideAFileWidePatternOfItsNameSliceViolation {
	Object first() {
		final var m = List.of("a");
		return m.get(0);
	}

	Object size(Object o) {
		if (o instanceof Map<?, ?> m)
			return m.size();
		return null;
	}
}
// === end ===

// === case: var_receiver_get_zero_not_reported_on_a_proven_map ===
// imports: java.util.Map
class InputSpecificApiVarReceiverGetZeroNotReportedOnAProvenMapSliceViolation {
	Object first() {
		final var m = Map.of(0, "a");
		return m.get(0);
	}
}
// === end ===

// === case: var_receiver_get_zero_not_reported_on_an_unprovable_initializer ===
// imports: java.util.HashMap
// imports: java.util.TreeMap
class InputSpecificApiVarReceiverGetZeroNotReportedOnAnUnprovableInitializerSliceViolation {
	Object first(boolean flag) {
		final var m = flag ? new HashMap<Integer, String>() : new TreeMap<Integer, String>();
		return m.get(0);
	}
}
// === end ===

// === case: var_receiver_index_of_contains_on_a_proven_list ===
// skip-reason: cannot rewrite: unrecognized API pattern
// imports: java.util.List
class InputSpecificApiVarReceiverIndexOfContainsOnAProvenListSliceViolation {
	boolean has() {
		final var l = List.of("a");
		return l.indexOf("a") >= 0;
	}
}
// === end ===

// === case: var_receiver_index_of_not_reported_on_a_proven_string_builder ===
class InputSpecificApiVarReceiverIndexOfNotReportedOnAProvenStringBuilderSliceViolation {
	boolean has() {
		final var sb = new StringBuilder("ab").append('c');
		return sb.indexOf("a") >= 0;
	}
}
// === end ===

// === case: zero_equals_length ===
class InputSpecificApiIsEmptyZeroEqualsLengthSliceViolation {
	void m(String s) {
		if (s.isEmpty())
			System.out.println("empty");
	}
}
// === end ===

// === case: zero_equals_length_pattern_in_string_not_anchored ===
class InputSpecificApiIsEmptyZeroEqualsLengthPatternInStringNotAnchoredSliceViolation {
	void m(String s) {
		if ("0 == s.length()".isEmpty() || s.isEmpty())
			System.out.println("x");
	}
}
// === end ===

// === case: zero_equals_size ===
// imports: java.util.List
class InputSpecificApiIsEmptyZeroEqualsSizeSliceViolation {
	void m(List<String> list) {
		if (list.isEmpty())
			System.out.println("empty");
	}
}
// === end ===

// === case: zero_equals_strip_length ===
class InputSpecificApiStripIsBlankZeroEqualsStripLengthSliceViolation {
	void zeroEqualsStripLength(String s) {
		if (s.isBlank())
			System.out.println("blank");
	}
}
// === end ===

// === case: zero_equals_strip_length_string_literal_receiver ===
class InputSpecificApiZeroEqualsStripLengthStringLiteralReceiverSliceViolation {
	boolean m() {
		return " x ".isBlank();
	}
}
// === end ===

// === case: zero_equals_trim_length ===
class InputSpecificApiTrimIsBlankZeroEqualsTrimLengthSliceViolation {
	void zeroEqualsTrimLength(String s) {
		if (s.trim().isEmpty())
			System.out.println("blank");
	}
}
// === end ===

// === case: zero_greater_equal_strip_length ===
class InputSpecificApiStripIsBlankZeroGreaterEqualStripLengthSliceViolation {
	void zeroGreaterEqualStripLength(String s) {
		if (s.isBlank())
			System.out.println("blank");
	}
}
// === end ===

// === case: zero_greater_equal_trim_length ===
class InputSpecificApiTrimIsBlankZeroGreaterEqualTrimLengthSliceViolation {
	void zeroGreaterEqualTrimLength(String s) {
		if (s.trim().isEmpty())
			System.out.println("blank");
	}
}
// === end ===

// === case: zero_greater_index_of ===
// skip-reason: cannot rewrite: unrecognized API pattern
class InputSpecificApiIndexOfZeroGreaterIndexOfSliceViolation {
	void zeroGreaterIndexOf(String s) {
		if (0 > s.indexOf("dd"))
			System.out.println("not found");
	}
}
// === end ===

// === case: zero_greater_than_or_equal_length ===
class InputSpecificApiIsEmptyZeroGreaterThanOrEqualLengthSliceViolation {
	void m(String s) {
		if (s.isEmpty())
			System.out.println("empty");
	}
}
// === end ===

// === case: zero_greater_than_or_equal_size ===
// imports: java.util.List
class InputSpecificApiIsEmptyZeroGreaterThanOrEqualSizeSliceViolation {
	void m(List<String> list) {
		if (list.isEmpty())
			System.out.println("empty");
	}
}
// === end ===

// === case: zero_less_equal_index_of ===
// skip-reason: cannot rewrite: unrecognized API pattern
class InputSpecificApiIndexOfZeroLessEqualIndexOfSliceViolation {
	void zeroLessEqualIndexOf(String s) {
		if (0 <= s.indexOf("cc"))
			System.out.println("found");
	}
}
// === end ===

// === case: zero_less_than_length ===
class InputSpecificApiIsEmptyZeroLessThanLengthSliceViolation {
	void m(String s) {
		if (!s.isEmpty())
			System.out.println("not empty");
	}
}
// === end ===

// === case: zero_less_than_size ===
// imports: java.util.List
class InputSpecificApiIsEmptyZeroLessThanSizeSliceViolation {
	void m(List<String> list) {
		if (!list.isEmpty())
			System.out.println("not empty");
	}
}
// === end ===

// === case: zero_less_than_strip_length ===
class InputSpecificApiStripIsBlankZeroLessThanStripLengthSliceViolation {
	void zeroLessThanStripLength(String s) {
		if (!s.isBlank())
			System.out.println("not blank");
	}
}
// === end ===

// === case: zero_less_than_trim_length ===
class InputSpecificApiTrimIsBlankZeroLessThanTrimLengthSliceViolation {
	void zeroLessThanTrimLength(String s) {
		if (!s.trim().isEmpty())
			System.out.println("not blank");
	}
}
// === end ===

// === case: zero_not_equals_length ===
class InputSpecificApiIsEmptyZeroNotEqualsLengthSliceViolation {
	void m(String s) {
		if (!s.isEmpty())
			System.out.println("not empty");
	}
}
// === end ===

// === case: zero_not_equals_size ===
// imports: java.util.List
class InputSpecificApiIsEmptyZeroNotEqualsSizeSliceViolation {
	void m(List<String> list) {
		if (!list.isEmpty())
			System.out.println("not empty");
	}
}
// === end ===

// === case: zero_not_equals_strip_length ===
class InputSpecificApiStripIsBlankZeroNotEqualsStripLengthSliceViolation {
	void zeroNotEqualsStripLength(String s) {
		if (!s.isBlank())
			System.out.println("not blank");
	}
}
// === end ===

// === case: zero_not_equals_trim_length ===
class InputSpecificApiTrimIsBlankZeroNotEqualsTrimLengthSliceViolation {
	void zeroNotEqualsTrimLength(String s) {
		if (!s.trim().isEmpty())
			System.out.println("not blank");
	}
}
// === end ===