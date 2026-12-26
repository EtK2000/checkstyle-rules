package com.etk2000.checkstyle.inputs.preferbulkoperation;

// === case: for_each_add_all_dotted_target_type_witness ===
// imports: java.util.HashSet
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllDottedTargetTypeWitnessSliceViolation {
	HashSet<String>target;

	void m(List<String> source) {
		for (var item : source) // violation: Use 'this.target.addAll(source)' instead of a loop that adds elements one at a time.
			this.target.<String>add(item);
	}
}
// === end ===

// === case: for_each_lambda_add_all ===
// imports: java.util.List
class InputPreferBulkOperationForEachLambdaAddAllSliceViolation {
	void m(List<String> list, List<String> other) {
		list.forEach(item -> other.add(item)); // violation (warning): Consider using 'other.addAll(list)' instead of a loop that adds elements one at a time, though addAll may copy 'list' into an array first.
	}
}
// === end ===

// === case: for_each_lambda_add_all_block_body_multi_line ===
// imports: java.util.List
class InputPreferBulkOperationForEachLambdaAddAllBlockBodyMultiLineSliceViolation {
	void m(List<String> list, List<String> other) {
		list.forEach(item -> { // violation (warning): Consider using 'other.addAll(list)' instead of a loop that adds elements one at a time, though addAll may copy 'list' into an array first.
			other.add(item);
		});
	}
}
// === end ===

// === case: for_each_lambda_add_all_both_type_witness ===
// imports: java.util.List
class InputPreferBulkOperationForEachLambdaAddAllBothTypeWitnessSliceViolation {
	void m(List<String> list, List<String> other) {
		list.<String>forEach(item -> other.<String>add(item)); // violation (warning): Consider using 'other.addAll(list)' instead of a loop that adds elements one at a time, though addAll may copy 'list' into an array first.
	}
}
// === end ===

// === case: for_each_lambda_add_all_dotted_target ===
// imports: java.util.HashSet
// imports: java.util.List
class InputPreferBulkOperationForEachLambdaAddAllDottedTargetSliceViolation {
	HashSet<String>other;

	void m(List<String> list) {
		list.forEach(item -> this.other.add(item)); // violation: Use 'this.other.addAll(list)' instead of a loop that adds elements one at a time.
	}
}
// === end ===

// === case: for_each_lambda_add_all_not_reported_cast_target ===
// imports: java.util.List
class InputPreferBulkOperationForEachLambdaAddAllNotReportedCastTargetSliceViolation {
	void m(List<String> list, Object o) {
		list.forEach(item -> ((List) o).add(item));
	}
}
// === end ===

// === case: for_each_lambda_add_all_not_reported_cast_target_generic ===
// imports: java.util.List
class InputPreferBulkOperationForEachLambdaAddAllNotReportedCastTargetGenericSliceViolation {
	void m(List<String> list, Object o) {
		list.forEach(item -> ((List<String>) o).add(item));
	}
}
// === end ===

// === case: for_each_lambda_add_all_not_reported_cast_target_parenthesized_operand ===
// imports: java.util.List
class InputPreferBulkOperationForEachLambdaAddAllNotReportedCastTargetParenthesizedOperandSliceViolation {
	void m(List<String> list, Object o) {
		list.forEach(item -> ((List) (o)).add(item));
	}
}
// === end ===

// === case: for_each_lambda_add_all_not_reported_complex_ternary_target ===
// imports: java.util.List
class InputPreferBulkOperationForEachLambdaAddAllNotReportedComplexTernaryTargetSliceViolation {
	void m(List<String> list, List<String> a, List<String> b, boolean cond) {
		list.forEach(item -> (cond ? a : b).add(item));
	}
}
// === end ===

// === case: for_each_lambda_add_all_not_reported_null_local_target ===
// imports: java.util.List
class InputPreferBulkOperationForEachLambdaAddAllNotReportedNullLocalTargetSliceViolation {
	void m(List<String> extras) {
		final List<String> out = null;
		extras.forEach(item -> out.add(item));
	}
}
// === end ===

// === case: for_each_lambda_add_all_not_reported_side_effecting_call_target ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferBulkOperationForEachLambdaAddAllNotReportedSideEffectingCallTargetSliceViolation {
	private final List<List<String>> buckets = new ArrayList<>();
	private int next;

	void m(List<String> source) {
		source.forEach(item -> nextBucket().add(item));
	}

	private List<String> nextBucket() {
		++next;
		return buckets.get(next % buckets.size());
	}
}
// === end ===

// === case: for_each_lambda_add_all_not_reported_side_effecting_source_field_target ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferBulkOperationForEachLambdaAddAllNotReportedSideEffectingSourceFieldTargetSliceViolation {
	private final List<String> names = new ArrayList<>();
	private int next;

	void m(List<String>[] lists) {
		lists[next++].forEach(item -> names.add(item));
	}
}
// === end ===

// === case: for_each_lambda_add_all_not_reported_target_is_the_source ===
// imports: java.util.List
class InputPreferBulkOperationForEachLambdaAddAllNotReportedTargetIsTheSourceSliceViolation {
	void m(List<String> list) {
		list.forEach(item -> list.add(item));
	}
}
// === end ===

// === case: for_each_lambda_add_all_not_reported_target_reads_the_parameter ===
// imports: java.util.List
class InputPreferBulkOperationForEachLambdaAddAllNotReportedTargetReadsTheParameterSliceViolation {
	void m(List<Integer> indices, List<Integer>[] buckets) {
		indices.forEach(index -> buckets[index].add(index));
	}
}
// === end ===

// === case: for_each_lambda_add_all_parenthesized ===
// imports: java.util.HashSet
// imports: java.util.List
class InputPreferBulkOperationForEachLambdaAddAllParenthesizedSliceViolation {
	void m(List<String> list, HashSet<String> other) {
		list.forEach((item) -> other.add(item)); // violation: Use 'other.addAll(list)' instead of a loop that adds elements one at a time.
	}
}
// === end ===

// === case: for_each_lambda_add_all_set_target ===
// imports: java.util.HashSet
// imports: java.util.List
class InputPreferBulkOperationForEachLambdaAddAllSetTargetSliceViolation {
	void m(List<String> list, HashSet<String> other) {
		list.forEach(item -> other.add(item)); // violation: Use 'other.addAll(list)' instead of a loop that adds elements one at a time.
	}
}
// === end ===

// === case: for_each_lambda_add_all_side_effecting_source_local_target ===
// imports: java.util.List
class InputPreferBulkOperationForEachLambdaAddAllSideEffectingSourceLocalTargetSliceViolation {
	private int next;

	void m(List<String>[] lists, List<String> names) {
		lists[next++].forEach(item -> names.add(item)); // violation (warning): Consider using 'names.addAll(lists[next++])' instead of a loop that adds elements one at a time, though addAll may copy 'lists[next++]' into an array first.
	}
}
// === end ===

// === case: for_each_lambda_add_all_source_type_witness ===
// imports: java.util.List
class InputPreferBulkOperationForEachLambdaAddAllSourceTypeWitnessSliceViolation {
	void m(List<String> list, List<String> other) {
		list.<String>forEach(item -> other.add(item)); // violation (warning): Consider using 'other.addAll(list)' instead of a loop that adds elements one at a time, though addAll may copy 'list' into an array first.
	}
}
// === end ===

// === case: for_each_lambda_add_all_target_element_of_a_parameter ===
// imports: java.util.List
class InputPreferBulkOperationForEachLambdaAddAllTargetElementOfAParameterSliceViolation {
	void m(List<Integer>[] buckets, List<Integer> indices, int row) {
		indices.forEach(index -> buckets[row].add(index)); // violation (warning): Consider using 'buckets[row].addAll(indices)' instead of a loop that adds elements one at a time, though addAll may copy 'indices' into an array first.
	}
}
// === end ===

// === case: for_each_lambda_add_all_target_type_witness ===
// imports: java.util.List
class InputPreferBulkOperationForEachLambdaAddAllTargetTypeWitnessSliceViolation {
	void m(List<String> list, List<String> other) {
		list.forEach(item -> other.<String>add(item)); // violation (warning): Consider using 'other.addAll(list)' instead of a loop that adds elements one at a time, though addAll may copy 'list' into an array first.
	}
}
// === end ===

// === case: for_each_lambda_block_body_multi_line_put_all ===
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaBlockBodyMultiLinePutAllSliceViolation {
	void m(Map<String, String> source, Map<String, String> target) {
		source.forEach((k, v) -> { // violation: Use 'target.putAll(source)' instead of a loop that puts entries one at a time.
			target.put(k, v);
		});
	}
}
// === end ===

// === case: for_each_lambda_block_body_multiple_comment_lines ===
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaBlockBodyMultipleCommentLinesSliceViolation {
	void m(Map<String, String> source, Map<String, String> target) {
		source.forEach((k, v) -> { // violation: Use 'target.putAll(source)' instead of a loop that puts entries one at a time.
			// first comment
			// second comment
			target.put(k, v);
		});
	}
}
// === end ===

// === case: for_each_lambda_block_body_with_block_comment_containing_put ===
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaBlockBodyWithBlockCommentContainingPutSliceViolation {
	void m(Map<String, String> source, Map<String, String> real) {
		source.forEach((k, v) -> { // violation: Use 'real.putAll(source)' instead of a loop that puts entries one at a time.
			/* future cleanup:
			   target.put(k, v);
			*/
			real.put(k, v);
		});
	}
}
// === end ===

// === case: for_each_lambda_block_body_with_block_comment_no_star_prefix ===
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaBlockBodyWithBlockCommentNoStarPrefixSliceViolation {
	void m(Map<String, String> source, Map<String, String> target) {
		source.forEach((k, v) -> { // violation: Use 'target.putAll(source)' instead of a loop that puts entries one at a time.
			/* this is a
			   multi-line comment */
			target.put(k, v);
		});
	}
}
// === end ===

// === case: for_each_lambda_block_body_with_block_comment_star_prefix ===
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaBlockBodyWithBlockCommentStarPrefixSliceViolation {
	void m(Map<String, String> source, Map<String, String> target) {
		source.forEach((k, v) -> { // violation: Use 'target.putAll(source)' instead of a loop that puts entries one at a time.
			/*
			 * multi-line
			 */
			target.put(k, v);
		});
	}
}
// === end ===

// === case: for_each_lambda_block_body_with_line_comment ===
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaBlockBodyWithLineCommentSliceViolation {
	void m(Map<String, String> source, Map<String, String> target) {
		source.forEach((k, v) -> { // violation: Use 'target.putAll(source)' instead of a loop that puts entries one at a time.
			// this key/value mapping is noteworthy
			target.put(k, v);
		});
	}
}
// === end ===

// === case: for_each_lambda_block_body_with_whitespace_lines ===
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaBlockBodyWithWhitespaceLinesSliceViolation {
	void m(Map<String, String> source, Map<String, String> target) {
		source.forEach((k, v) -> { // violation: Use 'target.putAll(source)' instead of a loop that puts entries one at a time.


			target.put(k, v);
		});
	}
}
// === end ===

// === case: for_each_lambda_nested_for_each_inner_warns ===
// imports: java.util.List
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaNestedForEachInnerWarnsSliceViolation {
	void m(Map<String, List<String>> map, List<String> target) {
		map.forEach((k, v) -> v.forEach(item -> target.add(item))); // violation (warning): Consider using 'target.addAll(v)' instead of a loop that adds elements one at a time, though addAll may copy 'v' into an array first.
	}
}
// === end ===

// === case: for_each_lambda_nested_for_each_inner_warns_on_a_qualified_generic_receiver ===
// imports: java.util.ArrayList
// imports: java.util.List
// imports: java.util.StringJoiner
class InputPreferBulkOperationForEachLambdaNestedForEachInnerWarnsOnAQualifiedGenericReceiverSliceViolation {
	static class Outer<Q> {
		class Inner<V> extends ArrayList<V> {
		}
	}

	void m(Outer<StringJoiner>.Inner<List<String>> lists, List<String> target) {
		lists.forEach(list -> list.forEach(item -> target.add(item))); // violation (warning): Consider using 'target.addAll(list)' instead of a loop that adds elements one at a time, though addAll may copy 'list' into an array first.
	}
}
// === end ===

// === case: for_each_lambda_nested_for_each_inner_warns_on_a_raw_value_type ===
// imports: java.util.List
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaNestedForEachInnerWarnsOnARawValueTypeSliceViolation {
	void m(Map<String, List> map, List<Object> target) {
		map.forEach((k, v) -> v.forEach(item -> target.add(item))); // violation (warning): Consider using 'target.addAll(v)' instead of a loop that adds elements one at a time, though addAll may copy 'v' into an array first.
	}
}
// === end ===

// === case: for_each_lambda_preserves_leading_if_statement ===
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaPreservesLeadingIfStatementSliceViolation {
	void m(boolean flag, Map<String, String> source, Map<String, String> target) {
		if (flag) source.forEach((k, v) -> target.put(k, v)); // violation: Use 'target.putAll(source)' instead of a loop that puts entries one at a time.
	}
}
// === end ===

// === case: for_each_lambda_put_all ===
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaPutAllSliceViolation {
	void m(Map<String, String> source, Map<String, String> target) {
		source.forEach((k, v) -> target.put(k, v)); // violation: Use 'target.putAll(source)' instead of a loop that puts entries one at a time.
	}
}
// === end ===

// === case: for_each_lambda_put_all_both_type_witness ===
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaPutAllBothTypeWitnessSliceViolation {
	void m(Map<String, String> source, Map<String, String> target) {
		source.<String>forEach((k, v) -> target.<String, String>put(k, v)); // violation: Use 'target.putAll(source)' instead of a loop that puts entries one at a time.
	}
}
// === end ===

// === case: for_each_lambda_put_all_dotted_target ===
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaPutAllDottedTargetSliceViolation {
	Map<String, String> target;

	void m(Map<String, String> source) {
		source.forEach((k, v) -> this.target.put(k, v)); // violation: Use 'this.target.putAll(source)' instead of a loop that puts entries one at a time.
	}
}
// === end ===

// === case: for_each_lambda_put_all_not_reported_complex_ternary_target ===
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaPutAllNotReportedComplexTernaryTargetSliceViolation {
	void m(Map<String, String> source, Map<String, String> a, Map<String, String> b, boolean cond) {
		source.forEach((k, v) -> (cond ? a : b).put(k, v));
	}
}
// === end ===

// === case: for_each_lambda_put_all_not_reported_null_local_target ===
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaPutAllNotReportedNullLocalTargetSliceViolation {
	void m(Map<String, String> extras) {
		final Map<String, String> out = null;
		extras.forEach((key, value) -> out.put(key, value));
	}
}
// === end ===

// === case: for_each_lambda_put_all_not_reported_side_effecting_call_target ===
// imports: java.util.ArrayList
// imports: java.util.List
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaPutAllNotReportedSideEffectingCallTargetSliceViolation {
	private final List<Map<String, String>> maps = new ArrayList<>();
	private int next;

	void m(Map<String, String> source) {
		source.forEach((key, value) -> nextMap().put(key, value));
	}

	private Map<String, String> nextMap() {
		++next;
		return maps.get(next % maps.size());
	}
}
// === end ===

// === case: for_each_lambda_put_all_not_reported_side_effecting_source_field_target ===
// imports: java.util.HashMap
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaPutAllNotReportedSideEffectingSourceFieldTargetSliceViolation {
	private final Map<String, String> out = new HashMap<>();
	private int next;

	void m(Map<String, String>[] maps) {
		maps[next++].forEach((key, value) -> out.put(key, value));
	}
}
// === end ===

// === case: for_each_lambda_put_all_not_reported_stray_semicolon ===
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaPutAllNotReportedStraySemicolonSliceViolation {
	void m(Map<String, String> source, Map<String, String> target) {
		source.forEach((k, v) -> {
			target.put(k, v);;
		});
	}
}
// === end ===

// === case: for_each_lambda_put_all_not_reported_target_is_the_source ===
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaPutAllNotReportedTargetIsTheSourceSliceViolation {
	void m(Map<String, String> map) {
		map.forEach((key, value) -> map.put(key, value));
	}
}
// === end ===

// === case: for_each_lambda_put_all_not_reported_target_reads_the_key ===
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaPutAllNotReportedTargetReadsTheKeySliceViolation {
	void m(Map<Map<Object, Object>, Object> map) {
		map.forEach((key, value) -> key.put(key, value));
	}
}
// === end ===

// === case: for_each_lambda_put_all_not_reported_target_reads_the_value ===
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaPutAllNotReportedTargetReadsTheValueSliceViolation {
	void m(Map<String, Map<String, Object>> map) {
		map.forEach((key, value) -> value.put(key, value));
	}
}
// === end ===

// === case: for_each_lambda_put_all_preserves_trailing_content ===
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaPutAllPreservesTrailingContentSliceViolation {
	void m(Map<String, String> source, Map<String, String> target) {
		source.forEach((k, v) -> target.put(k, v)); System.out.println(); // violation: Use 'target.putAll(source)' instead of a loop that puts entries one at a time.
	}
}
// === end ===

// === case: for_each_lambda_put_all_source_type_witness ===
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaPutAllSourceTypeWitnessSliceViolation {
	void m(Map<String, String> source, Map<String, String> target) {
		source.<String>forEach((k, v) -> target.put(k, v)); // violation: Use 'target.putAll(source)' instead of a loop that puts entries one at a time.
	}
}
// === end ===

// === case: for_each_lambda_put_all_target_element_of_a_parameter ===
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaPutAllTargetElementOfAParameterSliceViolation {
	void m(Map<String, String>[] targets, Map<String, String> source, int row) {
		source.forEach((key, value) -> targets[row].put(key, value)); // violation: Use 'targets[row].putAll(source)' instead of a loop that puts entries one at a time.
	}
}
// === end ===

// === case: for_each_lambda_put_all_target_type_witness ===
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaPutAllTargetTypeWitnessSliceViolation {
	void m(Map<String, String> source, Map<String, String> target) {
		source.forEach((k, v) -> target.<String, String>put(k, v)); // violation: Use 'target.putAll(source)' instead of a loop that puts entries one at a time.
	}
}
// === end ===

// === case: for_each_lambda_single_line_block_body_put_all ===
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaSingleLineBlockBodyPutAllSliceViolation {
	void m(Map<String, String> source, Map<String, String> target) {
		source.forEach((k, v) -> { target.put(k, v); }); // violation: Use 'target.putAll(source)' instead of a loop that puts entries one at a time.
	}
}
// === end ===

// === case: for_each_method_ref_add ===
// imports: java.util.List
class InputPreferBulkOperationForEachMethodRefAddSliceViolation {
	void m(List<String> list, List<String> other) {
		list.forEach(other::add); // violation (warning): Consider using 'other.addAll(list)' instead of a loop that adds elements one at a time, though addAll may copy 'list' into an array first.
	}
}
// === end ===

// === case: for_each_method_ref_add_block_comment_in_argument_kept ===
// imports: java.util.List
class InputPreferBulkOperationForEachMethodRefAddBlockCommentInArgumentKeptSliceViolation {
	void m(List<String> list, List<String> other) {
		list.forEach(/* each */ other::add); // violation (warning): Consider using 'other.addAll(list)' instead of a loop that adds elements one at a time, though addAll may copy 'list' into an array first.
	}
}
// === end ===

// === case: for_each_method_ref_add_both_type_witness ===
// imports: java.util.List
class InputPreferBulkOperationForEachMethodRefAddBothTypeWitnessSliceViolation {
	void m(List<String> list, List<String> other) {
		list.<String>forEach(other::<String>add); // violation (warning): Consider using 'other.addAll(list)' instead of a loop that adds elements one at a time, though addAll may copy 'list' into an array first.
	}
}
// === end ===

// === case: for_each_method_ref_add_dotted_receiver ===
// imports: java.util.HashSet
// imports: java.util.List
class InputPreferBulkOperationForEachMethodRefAddDottedReceiverSliceViolation {
	HashSet<String>other;

	void m(List<String> list) {
		list.forEach(this.other::add); // violation: Use 'this.other.addAll(list)' instead of a loop that adds elements one at a time.
	}
}
// === end ===

// === case: for_each_method_ref_add_not_reported_parenthesized_target_is_the_source ===
// imports: java.util.List
class InputPreferBulkOperationForEachMethodRefAddNotReportedParenthesizedTargetIsTheSourceSliceViolation {
	void m(List<String> list) {
		list.forEach((list)::add);
	}
}
// === end ===

// === case: for_each_method_ref_add_not_reported_side_effecting_qualifier_field_source ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferBulkOperationForEachMethodRefAddNotReportedSideEffectingQualifierFieldSourceSliceViolation {
	private List<String> items = new ArrayList<>();

	void m() {
		items.forEach(replaceItems()::add);
	}

	private List<String> replaceItems() {
		final var previous = items;
		items = new ArrayList<>();
		return previous;
	}
}
// === end ===

// === case: for_each_method_ref_add_not_reported_side_effecting_source_field_qualifier ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferBulkOperationForEachMethodRefAddNotReportedSideEffectingSourceFieldQualifierSliceViolation {
	private final List<String> names = new ArrayList<>();
	private int next;

	void m(List<String>[] lists) {
		lists[next++].forEach(names::add);
	}
}
// === end ===

// === case: for_each_method_ref_add_not_reported_target_is_the_source ===
// imports: java.util.List
class InputPreferBulkOperationForEachMethodRefAddNotReportedTargetIsTheSourceSliceViolation {
	void m(List<String> list) {
		list.forEach(list::add);
	}
}
// === end ===

// === case: for_each_method_ref_add_null_local_qualifier ===
// imports: java.util.List
class InputPreferBulkOperationForEachMethodRefAddNullLocalQualifierSliceViolation {
	void m(List<String> extras) {
		final List<String> out = null;
		extras.forEach(out::add); // violation (warning): Consider using 'out.addAll(extras)' instead of a loop that adds elements one at a time, though addAll may copy 'extras' into an array first.
	}
}
// === end ===

// === case: for_each_method_ref_add_parenthesized_qualifier ===
// imports: java.util.List
class InputPreferBulkOperationForEachMethodRefAddParenthesizedQualifierSliceViolation {
	void m(List<String> list, List<String> a, List<String> b, boolean cond) {
		list.forEach((cond ? a : b)::add); // violation (warning): Consider using '(cond ? a : b).addAll(list)' instead of a loop that adds elements one at a time, though addAll may copy 'list' into an array first.
	}
}
// === end ===

// === case: for_each_method_ref_add_parenthesized_source_receiver ===
// imports: java.util.HashSet
// imports: java.util.List
class InputPreferBulkOperationForEachMethodRefAddParenthesizedSourceReceiverSliceViolation {
	void hashSet(List<String> source, HashSet<String> target) {
		(source).forEach(target::add); // violation: Use 'target.addAll((source))' instead of a loop that adds elements one at a time.
	}

	void list(List<String> source, List<String> target) {
		(source).forEach(target::add); // violation (warning): Consider using 'target.addAll((source))' instead of a loop that adds elements one at a time, though addAll may copy '(source)' into an array first.
	}
}
// === end ===

// === case: for_each_method_ref_add_set_target ===
// imports: java.util.HashSet
// imports: java.util.List
class InputPreferBulkOperationForEachMethodRefAddSetTargetSliceViolation {
	void m(List<String> list, HashSet<String> other) {
		list.forEach(other::add); // violation: Use 'other.addAll(list)' instead of a loop that adds elements one at a time.
	}
}
// === end ===

// === case: for_each_method_ref_add_side_effecting_call_qualifier ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferBulkOperationForEachMethodRefAddSideEffectingCallQualifierSliceViolation {
	private final List<List<String>> buckets = new ArrayList<>();
	private int next;

	void m(List<String> source) {
		source.forEach(nextBucket()::add); // violation (warning): Consider using 'nextBucket().addAll(source)' instead of a loop that adds elements one at a time, though addAll may copy 'source' into an array first.
	}

	private List<String> nextBucket() {
		++next;
		return buckets.get(next % buckets.size());
	}
}
// === end ===

// === case: for_each_method_ref_add_side_effecting_source_local_qualifier ===
// imports: java.util.List
class InputPreferBulkOperationForEachMethodRefAddSideEffectingSourceLocalQualifierSliceViolation {
	private int next;

	void m(List<String>[] lists, List<String> names) {
		lists[next++].forEach(names::add); // violation (warning): Consider using 'names.addAll(lists[next++])' instead of a loop that adds elements one at a time, though addAll may copy 'lists[next++]' into an array first.
	}
}
// === end ===

// === case: for_each_method_ref_add_source_type_witness ===
// imports: java.util.List
class InputPreferBulkOperationForEachMethodRefAddSourceTypeWitnessSliceViolation {
	void m(List<String> list, List<String> other) {
		list.<String>forEach(other::add); // violation (warning): Consider using 'other.addAll(list)' instead of a loop that adds elements one at a time, though addAll may copy 'list' into an array first.
	}
}
// === end ===

// === case: for_each_method_ref_add_supplementary_qualifier ===
// imports: java.util.List
class InputPreferBulkOperationForEachMethodRefAddSupplementaryQualifierSliceViolation {
	void m(List<String> list, List<String> other𝐀) {
		list.forEach(other𝐀::add); // violation (warning): Consider using 'other𝐀.addAll(list)' instead of a loop that adds elements one at a time, though addAll may copy 'list' into an array first.
	}
}
// === end ===

// === case: for_each_method_ref_add_type_witness ===
// imports: java.util.List
class InputPreferBulkOperationForEachMethodRefAddTypeWitnessSliceViolation {
	void m(List<String> list, List<String> other) {
		list.forEach(other::<String>add); // violation (warning): Consider using 'other.addAll(list)' instead of a loop that adds elements one at a time, though addAll may copy 'list' into an array first.
	}
}
// === end ===

// === case: for_each_method_ref_multi_line ===
// imports: java.util.List
class InputPreferBulkOperationForEachMethodRefMultiLineSliceViolation {
	void m(List<String> list, List<String> other) {
		list.forEach( // violation (warning): Consider using 'other.addAll(list)' instead of a loop that adds elements one at a time, though addAll may copy 'list' into an array first.
			other::add
		);
	}
}
// === end ===

// === case: for_each_method_ref_put ===
// imports: java.util.Map
class InputPreferBulkOperationForEachMethodRefPutSliceViolation {
	void m(Map<String, String> source, Map<String, String> target) {
		source.forEach(target::put); // violation: Use 'target.putAll(source)' instead of a loop that puts entries one at a time.
	}
}
// === end ===

// === case: for_each_method_ref_put_all_stray_semicolon ===
// imports: java.util.Map
class InputPreferBulkOperationForEachMethodRefPutAllStraySemicolonSliceViolation {
	void m(Map<String, String> source, Map<String, String> target) {
		source.forEach(target::put);; // violation: Use 'target.putAll(source)' instead of a loop that puts entries one at a time.
	}
}
// === end ===

// === case: for_each_method_ref_put_block_comment_after_statement ===
// imports: java.util.Map
class InputPreferBulkOperationForEachMethodRefPutBlockCommentAfterStatementSliceViolation {
	void m(Map<String, String> source, Map<String, String> target) {
		source.forEach(target::put); /* copy */ // violation: Use 'target.putAll(source)' instead of a loop that puts entries one at a time.
	}
}
// === end ===

// === case: for_each_method_ref_put_block_comment_before_receiver ===
// imports: java.util.Map
class InputPreferBulkOperationForEachMethodRefPutBlockCommentBeforeReceiverSliceViolation {
	void m(Map<String, String> source, Map<String, String> target) {
		source/* copy */.forEach(target::put); // violation: Use 'target.putAll(source)' instead of a loop that puts entries one at a time.
	}
}
// === end ===

// === case: for_each_method_ref_put_inside_synchronized_block ===
// imports: java.util.Map
class InputPreferBulkOperationForEachMethodRefPutInsideSynchronizedBlockSliceViolation {
	void m(Map<String, String> source, Map<String, String> target, Object lock) {
		synchronized (lock) { source.forEach(target::put); } // violation: Use 'target.putAll(source)' instead of a loop that puts entries one at a time.
	}
}
// === end ===

// === case: for_each_method_ref_put_multi_line_receiver ===
// imports: java.util.Map
class InputPreferBulkOperationForEachMethodRefPutMultiLineReceiverSliceViolation {
	void m(Map<String, String> source, Map<String, String> target) {
		source
				.forEach(target::put); // violation: Use 'target.putAll(source)' instead of a loop that puts entries one at a time.
	}
}
// === end ===

// === case: for_each_method_ref_put_not_reported_parenthesized_target_is_the_source ===
// imports: java.util.Map
class InputPreferBulkOperationForEachMethodRefPutNotReportedParenthesizedTargetIsTheSourceSliceViolation {
	void m(Map<String, String> map) {
		map.forEach((map)::put);
	}
}
// === end ===

// === case: for_each_method_ref_put_source_type_witness ===
// imports: java.util.Map
class InputPreferBulkOperationForEachMethodRefPutSourceTypeWitnessSliceViolation {
	void m(Map<String, String> source, Map<String, String> target) {
		source.<String>forEach(target::put); // violation: Use 'target.putAll(source)' instead of a loop that puts entries one at a time.
	}
}
// === end ===

// === case: for_each_method_ref_put_supplementary_before_call ===
// imports: java.util.Map
class InputPreferBulkOperationForEachMethodRefPutSupplementaryBeforeCallSliceViolation {
	void m(Map<String, String> source, Map<String, String> target, Object lock𝐀) {
		synchronized (lock𝐀) { source.forEach(target::put); } // violation: Use 'target.putAll(source)' instead of a loop that puts entries one at a time.
	}
}
// === end ===

// === case: for_each_method_ref_put_ternary_source ===
// imports: java.util.Map
class InputPreferBulkOperationForEachMethodRefPutTernarySourceSliceViolation {
	void m(Map<String, String> a, Map<String, String> b, boolean cond, Map<String, String> target) {
		(cond ? a : b).forEach(target::put); // violation: Use 'target.putAll((cond ? a : b))' instead of a loop that puts entries one at a time.
	}
}
// === end ===

// === case: for_each_method_ref_put_type_witness ===
// imports: java.util.Map
class InputPreferBulkOperationForEachMethodRefPutTypeWitnessSliceViolation {
	void m(Map<String, String> source, Map<String, String> target) {
		source.forEach(target::<String, String>put); // violation: Use 'target.putAll(source)' instead of a loop that puts entries one at a time.
	}
}
// === end ===