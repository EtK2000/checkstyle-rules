package com.etk2000.checkstyle.inputs.preferbulkoperation;

// === case: for_each_add_all_dotted_target_type_witness ===
// imports: java.util.HashSet
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllDottedTargetTypeWitnessSliceViolation {
	HashSet<String>target;

	void m(List<String> source) {
		this.target.addAll(source);
	}
}
// === end ===

// === case: for_each_lambda_add_all ===
// imports: java.util.List
class InputPreferBulkOperationForEachLambdaAddAllSliceViolation {
	void m(List<String> list, List<String> other) {
		list.forEach(item -> other.add(item));
	}
}
// === end ===

// === case: for_each_lambda_add_all_block_body_multi_line ===
// imports: java.util.List
class InputPreferBulkOperationForEachLambdaAddAllBlockBodyMultiLineSliceViolation {
	void m(List<String> list, List<String> other) {
		list.forEach(item -> {
			other.add(item);
		});
	}
}
// === end ===

// === case: for_each_lambda_add_all_both_type_witness ===
// imports: java.util.List
class InputPreferBulkOperationForEachLambdaAddAllBothTypeWitnessSliceViolation {
	void m(List<String> list, List<String> other) {
		list.<String>forEach(item -> other.<String>add(item));
	}
}
// === end ===

// === case: for_each_lambda_add_all_dotted_target ===
// imports: java.util.HashSet
// imports: java.util.List
class InputPreferBulkOperationForEachLambdaAddAllDottedTargetSliceViolation {
	HashSet<String>other;

	void m(List<String> list) {
		this.other.addAll(list);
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
		other.addAll(list);
	}
}
// === end ===

// === case: for_each_lambda_add_all_set_target ===
// imports: java.util.HashSet
// imports: java.util.List
class InputPreferBulkOperationForEachLambdaAddAllSetTargetSliceViolation {
	void m(List<String> list, HashSet<String> other) {
		other.addAll(list);
	}
}
// === end ===

// === case: for_each_lambda_add_all_side_effecting_source_local_target ===
// imports: java.util.List
class InputPreferBulkOperationForEachLambdaAddAllSideEffectingSourceLocalTargetSliceViolation {
	private int next;

	void m(List<String>[] lists, List<String> names) {
		lists[next++].forEach(item -> names.add(item));
	}
}
// === end ===

// === case: for_each_lambda_add_all_source_type_witness ===
// imports: java.util.List
class InputPreferBulkOperationForEachLambdaAddAllSourceTypeWitnessSliceViolation {
	void m(List<String> list, List<String> other) {
		list.<String>forEach(item -> other.add(item));
	}
}
// === end ===

// === case: for_each_lambda_add_all_target_element_of_a_parameter ===
// imports: java.util.List
class InputPreferBulkOperationForEachLambdaAddAllTargetElementOfAParameterSliceViolation {
	void m(List<Integer>[] buckets, List<Integer> indices, int row) {
		indices.forEach(index -> buckets[row].add(index));
	}
}
// === end ===

// === case: for_each_lambda_add_all_target_type_witness ===
// imports: java.util.List
class InputPreferBulkOperationForEachLambdaAddAllTargetTypeWitnessSliceViolation {
	void m(List<String> list, List<String> other) {
		list.forEach(item -> other.<String>add(item));
	}
}
// === end ===

// === case: for_each_lambda_block_body_multi_line_put_all ===
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaBlockBodyMultiLinePutAllSliceViolation {
	void m(Map<String, String> source, Map<String, String> target) {
		target.putAll(source);
	}
}
// === end ===

// === case: for_each_lambda_block_body_multiple_comment_lines ===
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaBlockBodyMultipleCommentLinesSliceViolation {
	void m(Map<String, String> source, Map<String, String> target) {
		target.putAll(source); // first comment second comment
	}
}
// === end ===

// === case: for_each_lambda_block_body_with_block_comment_containing_put ===
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaBlockBodyWithBlockCommentContainingPutSliceViolation {
	void m(Map<String, String> source, Map<String, String> real) {
		real.putAll(source); // future cleanup: target.put(k, v);
	}
}
// === end ===

// === case: for_each_lambda_block_body_with_block_comment_no_star_prefix ===
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaBlockBodyWithBlockCommentNoStarPrefixSliceViolation {
	void m(Map<String, String> source, Map<String, String> target) {
		target.putAll(source); // this is a multi-line comment
	}
}
// === end ===

// === case: for_each_lambda_block_body_with_block_comment_star_prefix ===
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaBlockBodyWithBlockCommentStarPrefixSliceViolation {
	void m(Map<String, String> source, Map<String, String> target) {
		target.putAll(source); // multi-line
	}
}
// === end ===

// === case: for_each_lambda_block_body_with_line_comment ===
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaBlockBodyWithLineCommentSliceViolation {
	void m(Map<String, String> source, Map<String, String> target) {
		target.putAll(source); // this key/value mapping is noteworthy
	}
}
// === end ===

// === case: for_each_lambda_block_body_with_whitespace_lines ===
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaBlockBodyWithWhitespaceLinesSliceViolation {
	void m(Map<String, String> source, Map<String, String> target) {
		target.putAll(source);
	}
}
// === end ===

// === case: for_each_lambda_nested_for_each_inner_warns ===
// imports: java.util.List
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaNestedForEachInnerWarnsSliceViolation {
	void m(Map<String, List<String>> map, List<String> target) {
		map.forEach((k, v) -> v.forEach(item -> target.add(item)));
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
		lists.forEach(list -> list.forEach(item -> target.add(item)));
	}
}
// === end ===

// === case: for_each_lambda_nested_for_each_inner_warns_on_a_raw_value_type ===
// imports: java.util.List
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaNestedForEachInnerWarnsOnARawValueTypeSliceViolation {
	void m(Map<String, List> map, List<Object> target) {
		map.forEach((k, v) -> v.forEach(item -> target.add(item)));
	}
}
// === end ===

// === case: for_each_lambda_preserves_leading_if_statement ===
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaPreservesLeadingIfStatementSliceViolation {
	void m(boolean flag, Map<String, String> source, Map<String, String> target) {
		if (flag) target.putAll(source);
	}
}
// === end ===

// === case: for_each_lambda_put_all ===
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaPutAllSliceViolation {
	void m(Map<String, String> source, Map<String, String> target) {
		target.putAll(source);
	}
}
// === end ===

// === case: for_each_lambda_put_all_both_type_witness ===
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaPutAllBothTypeWitnessSliceViolation {
	void m(Map<String, String> source, Map<String, String> target) {
		target.putAll(source);
	}
}
// === end ===

// === case: for_each_lambda_put_all_dotted_target ===
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaPutAllDottedTargetSliceViolation {
	Map<String, String> target;

	void m(Map<String, String> source) {
		this.target.putAll(source);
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
		target.putAll(source); System.out.println();
	}
}
// === end ===

// === case: for_each_lambda_put_all_source_type_witness ===
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaPutAllSourceTypeWitnessSliceViolation {
	void m(Map<String, String> source, Map<String, String> target) {
		target.putAll(source);
	}
}
// === end ===

// === case: for_each_lambda_put_all_target_element_of_a_parameter ===
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaPutAllTargetElementOfAParameterSliceViolation {
	void m(Map<String, String>[] targets, Map<String, String> source, int row) {
		targets[row].putAll(source);
	}
}
// === end ===

// === case: for_each_lambda_put_all_target_type_witness ===
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaPutAllTargetTypeWitnessSliceViolation {
	void m(Map<String, String> source, Map<String, String> target) {
		target.putAll(source);
	}
}
// === end ===

// === case: for_each_lambda_single_line_block_body_put_all ===
// imports: java.util.Map
class InputPreferBulkOperationForEachLambdaSingleLineBlockBodyPutAllSliceViolation {
	void m(Map<String, String> source, Map<String, String> target) {
		target.putAll(source);
	}
}
// === end ===

// === case: for_each_method_ref_add ===
// imports: java.util.List
class InputPreferBulkOperationForEachMethodRefAddSliceViolation {
	void m(List<String> list, List<String> other) {
		list.forEach(other::add);
	}
}
// === end ===

// === case: for_each_method_ref_add_block_comment_in_argument_kept ===
// imports: java.util.List
class InputPreferBulkOperationForEachMethodRefAddBlockCommentInArgumentKeptSliceViolation {
	void m(List<String> list, List<String> other) {
		list.forEach(/* each */ other::add);
	}
}
// === end ===

// === case: for_each_method_ref_add_both_type_witness ===
// imports: java.util.List
class InputPreferBulkOperationForEachMethodRefAddBothTypeWitnessSliceViolation {
	void m(List<String> list, List<String> other) {
		list.<String>forEach(other::<String>add);
	}
}
// === end ===

// === case: for_each_method_ref_add_dotted_receiver ===
// imports: java.util.HashSet
// imports: java.util.List
class InputPreferBulkOperationForEachMethodRefAddDottedReceiverSliceViolation {
	HashSet<String>other;

	void m(List<String> list) {
		this.other.addAll(list);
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
		extras.forEach(out::add);
	}
}
// === end ===

// === case: for_each_method_ref_add_parenthesized_qualifier ===
// imports: java.util.List
class InputPreferBulkOperationForEachMethodRefAddParenthesizedQualifierSliceViolation {
	void m(List<String> list, List<String> a, List<String> b, boolean cond) {
		list.forEach((cond ? a : b)::add);
	}
}
// === end ===

// === case: for_each_method_ref_add_parenthesized_source_receiver ===
// imports: java.util.HashSet
// imports: java.util.List
class InputPreferBulkOperationForEachMethodRefAddParenthesizedSourceReceiverSliceViolation {
	void hashSet(List<String> source, HashSet<String> target) {
		target.addAll((source));
	}

	void list(List<String> source, List<String> target) {
		(source).forEach(target::add);
	}
}
// === end ===

// === case: for_each_method_ref_add_set_target ===
// imports: java.util.HashSet
// imports: java.util.List
class InputPreferBulkOperationForEachMethodRefAddSetTargetSliceViolation {
	void m(List<String> list, HashSet<String> other) {
		other.addAll(list);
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
		source.forEach(nextBucket()::add);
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
		lists[next++].forEach(names::add);
	}
}
// === end ===

// === case: for_each_method_ref_add_source_type_witness ===
// imports: java.util.List
class InputPreferBulkOperationForEachMethodRefAddSourceTypeWitnessSliceViolation {
	void m(List<String> list, List<String> other) {
		list.<String>forEach(other::add);
	}
}
// === end ===

// === case: for_each_method_ref_add_supplementary_qualifier ===
// imports: java.util.List
class InputPreferBulkOperationForEachMethodRefAddSupplementaryQualifierSliceViolation {
	void m(List<String> list, List<String> other𝐀) {
		list.forEach(other𝐀::add);
	}
}
// === end ===

// === case: for_each_method_ref_add_type_witness ===
// imports: java.util.List
class InputPreferBulkOperationForEachMethodRefAddTypeWitnessSliceViolation {
	void m(List<String> list, List<String> other) {
		list.forEach(other::<String>add);
	}
}
// === end ===

// === case: for_each_method_ref_multi_line ===
// imports: java.util.List
class InputPreferBulkOperationForEachMethodRefMultiLineSliceViolation {
	void m(List<String> list, List<String> other) {
		list.forEach(
			other::add
		);
	}
}
// === end ===

// === case: for_each_method_ref_put ===
// imports: java.util.Map
class InputPreferBulkOperationForEachMethodRefPutSliceViolation {
	void m(Map<String, String> source, Map<String, String> target) {
		target.putAll(source);
	}
}
// === end ===

// === case: for_each_method_ref_put_all_stray_semicolon ===
// imports: java.util.Map
class InputPreferBulkOperationForEachMethodRefPutAllStraySemicolonSliceViolation {
	void m(Map<String, String> source, Map<String, String> target) {
		target.putAll(source);;
	}
}
// === end ===

// === case: for_each_method_ref_put_block_comment_after_statement ===
// imports: java.util.Map
class InputPreferBulkOperationForEachMethodRefPutBlockCommentAfterStatementSliceViolation {
	void m(Map<String, String> source, Map<String, String> target) {
		target.putAll(source); /* copy */
	}
}
// === end ===

// === case: for_each_method_ref_put_block_comment_before_receiver ===
// imports: java.util.Map
class InputPreferBulkOperationForEachMethodRefPutBlockCommentBeforeReceiverSliceViolation {
	void m(Map<String, String> source, Map<String, String> target) {
		target.putAll(source) /* copy */;
	}
}
// === end ===

// === case: for_each_method_ref_put_inside_synchronized_block ===
// imports: java.util.Map
class InputPreferBulkOperationForEachMethodRefPutInsideSynchronizedBlockSliceViolation {
	void m(Map<String, String> source, Map<String, String> target, Object lock) {
		synchronized (lock) { target.putAll(source); }
	}
}
// === end ===

// === case: for_each_method_ref_put_multi_line_receiver ===
// imports: java.util.Map
class InputPreferBulkOperationForEachMethodRefPutMultiLineReceiverSliceViolation {
	void m(Map<String, String> source, Map<String, String> target) {
		target.putAll(source);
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
		target.putAll(source);
	}
}
// === end ===

// === case: for_each_method_ref_put_supplementary_before_call ===
// imports: java.util.Map
class InputPreferBulkOperationForEachMethodRefPutSupplementaryBeforeCallSliceViolation {
	void m(Map<String, String> source, Map<String, String> target, Object lock𝐀) {
		synchronized (lock𝐀) { target.putAll(source); }
	}
}
// === end ===

// === case: for_each_method_ref_put_ternary_source ===
// imports: java.util.Map
class InputPreferBulkOperationForEachMethodRefPutTernarySourceSliceViolation {
	void m(Map<String, String> a, Map<String, String> b, boolean cond, Map<String, String> target) {
		target.putAll((cond ? a : b));
	}
}
// === end ===

// === case: for_each_method_ref_put_type_witness ===
// imports: java.util.Map
class InputPreferBulkOperationForEachMethodRefPutTypeWitnessSliceViolation {
	void m(Map<String, String> source, Map<String, String> target) {
		target.putAll(source);
	}
}
// === end ===