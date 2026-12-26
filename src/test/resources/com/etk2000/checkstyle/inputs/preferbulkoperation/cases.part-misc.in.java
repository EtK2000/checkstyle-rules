package com.etk2000.checkstyle.inputs.preferbulkoperation;

// === case: add_all_indexed ===
// imports: java.util.List
class InputPreferBulkOperationAddAllIndexedSliceViolation {
	void m(List<String> target, List<String> source) {
		for (var i = 0; i < source.size(); ++i) // violation (warning): Consider using 'target.addAll(source)' instead of a loop that adds elements one at a time, though addAll may copy 'source' into an array first.
			target.add(source.get(i));
	}
}
// === end ===

// === case: add_all_indexed_both_type_witness ===
// imports: java.util.List
class InputPreferBulkOperationAddAllIndexedBothTypeWitnessSliceViolation {
	void m(List<String> target, List<String> source) {
		for (var i = 0; i < source.size(); ++i) // violation (warning): Consider using 'target.addAll(source)' instead of a loop that adds elements one at a time, though addAll may copy 'source' into an array first.
			target.<String>add(source.<String>get(i));
	}
}
// === end ===

// === case: add_all_indexed_get_type_witness ===
// imports: java.util.List
class InputPreferBulkOperationAddAllIndexedGetTypeWitnessSliceViolation {
	void m(List<String> target, List<String> source) {
		for (var i = 0; i < source.size(); ++i) // violation (warning): Consider using 'target.addAll(source)' instead of a loop that adds elements one at a time, though addAll may copy 'source' into an array first.
			target.add(source.<String>get(i));
	}
}
// === end ===

// === case: add_all_indexed_not_reported_null_local_target ===
// imports: java.util.List
class InputPreferBulkOperationAddAllIndexedNotReportedNullLocalTargetSliceViolation {
	void m(List<String> extras) {
		final List<String> out = null;
		for (var i = 0; i < extras.size(); ++i)
			out.add(extras.get(i));
	}
}
// === end ===

// === case: add_all_indexed_not_reported_side_effecting_call_source ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferBulkOperationAddAllIndexedNotReportedSideEffectingCallSourceSliceViolation {
	private final List<List<String>> buckets = new ArrayList<>();
	private int next;

	void m(List<String> target) {
		for (var i = 0; i < nextBucket().size(); ++i)
			target.add(nextBucket().get(i));
	}

	private List<String> nextBucket() {
		++next;
		return buckets.get(next % buckets.size());
	}
}
// === end ===

// === case: add_all_indexed_not_reported_side_effecting_call_target ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferBulkOperationAddAllIndexedNotReportedSideEffectingCallTargetSliceViolation {
	private final List<List<String>> buckets = new ArrayList<>();
	private int next;

	void m(List<String> source) {
		for (var i = 0; i < source.size(); ++i)
			nextBucket().add(source.get(i));
	}

	private List<String> nextBucket() {
		++next;
		return buckets.get(next % buckets.size());
	}
}
// === end ===

// === case: add_all_indexed_not_reported_source_reads_the_loop_variable ===
// imports: java.util.List
class InputPreferBulkOperationAddAllIndexedNotReportedSourceReadsTheLoopVariableSliceViolation {
	void m(List<String> target, List<String>[] sources) {
		for (var i = 0; i < sources[i].size(); ++i)
			target.add(sources[i].get(i));
	}
}
// === end ===

// === case: add_all_indexed_not_reported_target_is_the_source ===
// imports: java.util.List
class InputPreferBulkOperationAddAllIndexedNotReportedTargetIsTheSourceSliceViolation {
	void m(List<String> list) {
		for (var i = 0; i < list.size(); ++i)
			list.add(list.get(i));
	}
}
// === end ===

// === case: add_all_indexed_not_reported_target_reads_the_loop_variable ===
// imports: java.util.List
class InputPreferBulkOperationAddAllIndexedNotReportedTargetReadsTheLoopVariableSliceViolation {
	void m(List<String>[] buckets, List<String> source) {
		for (var i = 0; i < source.size(); ++i)
			buckets[i].add(source.get(i));
	}
}
// === end ===

// === case: add_all_indexed_post_inc ===
// imports: java.util.HashSet
// imports: java.util.List
class InputPreferBulkOperationAddAllIndexedPostIncSliceViolation {
	void m(HashSet<String> target, List<String> source) {
		for (var i = 0; i < source.size(); i++) // violation: Use 'target.addAll(source)' instead of a loop that adds elements one at a time.
			target.add(source.get(i));
	}
}
// === end ===

// === case: add_all_indexed_set_target ===
// imports: java.util.HashSet
// imports: java.util.List
class InputPreferBulkOperationAddAllIndexedSetTargetSliceViolation {
	void m(HashSet<String> target, List<String> source) {
		for (var i = 0; i < source.size(); ++i) // violation: Use 'target.addAll(source)' instead of a loop that adds elements one at a time.
			target.add(source.get(i));
	}
}
// === end ===

// === case: add_all_indexed_source_element_of_a_parameter ===
// imports: java.util.List
class InputPreferBulkOperationAddAllIndexedSourceElementOfAParameterSliceViolation {
	void m(List<String> target, List<String>[] sources, int row) {
		for (var i = 0; i < sources[row].size(); ++i) // violation (warning): Consider using 'target.addAll(sources[row])' instead of a loop that adds elements one at a time, though addAll may copy 'sources[row]' into an array first.
			target.add(sources[row].get(i));
	}
}
// === end ===

// === case: add_all_indexed_target_element_of_a_parameter ===
// imports: java.util.List
class InputPreferBulkOperationAddAllIndexedTargetElementOfAParameterSliceViolation {
	void m(List<String>[] buckets, List<String> source, int row) {
		for (var i = 0; i < source.size(); ++i) // violation (warning): Consider using 'buckets[row].addAll(source)' instead of a loop that adds elements one at a time, though addAll may copy 'source' into an array first.
			buckets[row].add(source.get(i));
	}
}
// === end ===

// === case: add_all_indexed_target_type_witness ===
// imports: java.util.List
class InputPreferBulkOperationAddAllIndexedTargetTypeWitnessSliceViolation {
	void m(List<String> target, List<String> source) {
		for (var i = 0; i < source.size(); ++i) // violation (warning): Consider using 'target.addAll(source)' instead of a loop that adds elements one at a time, though addAll may copy 'source' into an array first.
			target.<String>add(source.get(i));
	}
}
// === end ===

// === case: collections_add_all_import_present ===
// imports: java.util.Collections
// imports: java.util.List
class InputPreferBulkOperationCollectionsAddAllImportPresentSliceViolation {
	void m(List<String> target, String[] source) {
		for (var item : source) // violation: Use 'Collections.addAll(target, source)' instead of a loop that adds elements one at a time.
			target.add(item);
	}
}
// === end ===

// === case: collections_add_all_method_call_array_source ===
// imports: java.util.List
class InputPreferBulkOperationCollectionsAddAllMethodCallArraySourceSliceViolation {
	void m(List<String> target, String csv) {
		for (var item : csv.split(",")) // violation: Use 'Collections.addAll(target, csv.split(","))' instead of a loop that adds elements one at a time.
			target.add(item);
	}
}
// === end ===

// === case: collections_add_all_nested_loop_var_element ===
// imports: java.util.List
class InputPreferBulkOperationCollectionsAddAllNestedLoopVarElementSliceViolation {
	void m(List<String> target, String[][] grid) {
		for (var row : grid) {
			for (var cell : row) // violation: Use 'Collections.addAll(target, row)' instead of a loop that adds elements one at a time.
				target.add(cell);
		}
	}
}
// === end ===

// === case: collections_add_all_not_reported_var_local_named_like_a_record ===
// imports: java.util.List
// imports: java.util.function.Supplier
class InputPreferBulkOperationCollectionsAddAllNotReportedVarLocalNamedLikeARecordSliceViolation {
	record Circle(String[] r) {}

	static class Shape {
		int[] r = {1};
	}

	void m(Supplier<Shape> source, List<Integer> target) {
		final var Circle = source.get();
		for (var value : Circle.r)
			target.add(value);
	}
}
// === end ===

// === case: collections_add_all_object_array ===
// imports: java.util.List
class InputPreferBulkOperationCollectionsAddAllObjectArraySliceViolation {
	void m(List<String> target, String[] source) {
		for (var item : source) // violation: Use 'Collections.addAll(target, source)' instead of a loop that adds elements one at a time.
			target.add(item);
	}
}
// === end ===

// === case: collections_add_all_paren_source ===
// imports: java.util.List
class InputPreferBulkOperationCollectionsAddAllParenSourceSliceViolation {
	void m(List<String> target, String[] source) {
		for (var item : (source)) // violation: Use 'Collections.addAll(target, source)' instead of a loop that adds elements one at a time.
			target.add(item);
	}
}
// === end ===

// === case: collections_add_all_pattern_variable_after_a_labeled_negated_early_return ===
// imports: java.util.List
class InputPreferBulkOperationCollectionsAddAllPatternVariableAfterALabeledNegatedEarlyReturnSliceViolation {
	void m(List<String> target, Object o) {
		check: if (!(o instanceof String[] arr))
			return;
		for (var item : arr) // violation: Use 'Collections.addAll(target, arr)' instead of a loop that adds elements one at a time.
			target.add(item);
	}
}
// === end ===

// === case: collections_add_all_pattern_variable_after_a_negated_early_return ===
// imports: java.util.List
class InputPreferBulkOperationCollectionsAddAllPatternVariableAfterANegatedEarlyReturnSliceViolation {
	void m(List<String> target, Object o) {
		if (!(o instanceof String[] arr))
			return;
		for (var item : arr) // violation: Use 'Collections.addAll(target, arr)' instead of a loop that adds elements one at a time.
			target.add(item);
	}
}
// === end ===

// === case: collections_add_all_pattern_variable_after_a_while_loop ===
// imports: java.util.Iterator
// imports: java.util.List
class InputPreferBulkOperationCollectionsAddAllPatternVariableAfterAWhileLoopSliceViolation {
	void m(List<String> target, Iterator<Object> it) {
		var current = it.next();
		while (!(current instanceof String[] arr))
			current = it.next();
		for (var item : arr) // violation: Use 'Collections.addAll(target, arr)' instead of a loop that adds elements one at a time.
			target.add(item);
	}
}
// === end ===

// === case: collections_add_all_pattern_variable_after_a_while_loop_with_an_inner_labeled_break ===
// imports: java.util.Iterator
// imports: java.util.List
class InputPreferBulkOperationCollectionsAddAllPatternVariableAfterAWhileLoopWithAnInnerLabeledBreakSliceViolation {
	void m(List<String> target, Iterator<Object> it) {
		var current = it.next();
		while (!(current instanceof String[] arr)) {
			inner: {
				if (!it.hasNext())
					break inner;
				current = it.next();
			}
		}
		for (var item : arr) // violation: Use 'Collections.addAll(target, arr)' instead of a loop that adds elements one at a time.
			target.add(item);
	}
}
// === end ===

// === case: collections_add_all_pattern_variable_in_a_case ===
// imports: java.util.List
class InputPreferBulkOperationCollectionsAddAllPatternVariableInACaseSliceViolation {
	void m(List<String> target, Object o) {
		switch (o) {
			case String[] arr -> {
				for (var item : arr) // violation: Use 'Collections.addAll(target, arr)' instead of a loop that adds elements one at a time.
					target.add(item);
				System.out.println(arr.length);
			}
			default -> System.out.println(o);
		}
	}
}
// === end ===

// === case: collections_add_all_pattern_variable_in_a_for_body ===
// imports: java.util.Iterator
// imports: java.util.List
class InputPreferBulkOperationCollectionsAddAllPatternVariableInAForBodySliceViolation {
	void m(List<String> target, Iterator<Object> it) {
		for (var current = it.next(); current instanceof String[] arr; current = it.next()) {
			for (var item : arr) // violation: Use 'Collections.addAll(target, arr)' instead of a loop that adds elements one at a time.
				target.add(item);
			System.out.println(arr.length);
		}
	}
}
// === end ===

// === case: collections_add_all_pattern_variable_in_a_negated_else ===
// imports: java.util.List
class InputPreferBulkOperationCollectionsAddAllPatternVariableInANegatedElseSliceViolation {
	void m(List<String> target, Object o) {
		if (!(o instanceof String[] arr))
			System.out.println(o);
		else {
			for (var item : arr) // violation: Use 'Collections.addAll(target, arr)' instead of a loop that adds elements one at a time.
				target.add(item);
			System.out.println(arr.length);
		}
	}
}
// === end ===

// === case: collections_add_all_pattern_variable_in_a_record_component ===
// imports: java.util.List
class InputPreferBulkOperationCollectionsAddAllPatternVariableInARecordComponentSliceViolation {
	record Holder(String[] values) {}

	void m(List<String> target, Object o) {
		if (o instanceof Holder(String[] arr)) {
			for (var item : arr) // violation: Use 'Collections.addAll(target, arr)' instead of a loop that adds elements one at a time.
				target.add(item);
			System.out.println(arr.length);
		}
	}
}
// === end ===

// === case: collections_add_all_pattern_variable_in_a_while_body ===
// imports: java.util.List
class InputPreferBulkOperationCollectionsAddAllPatternVariableInAWhileBodySliceViolation {
	void m(List<String> target, Object o) {
		var current = o;
		while (current instanceof String[] arr) {
			for (var item : arr) // violation: Use 'Collections.addAll(target, arr)' instead of a loop that adds elements one at a time.
				target.add(item);
			current = null;
		}
	}
}
// === end ===

// === case: collections_add_all_pattern_variable_in_scope ===
// imports: java.util.List
class InputPreferBulkOperationCollectionsAddAllPatternVariableInScopeSliceViolation {
	void m(List<String> target, Object o) {
		if (o instanceof String[] arr) {
			for (var item : arr) // violation: Use 'Collections.addAll(target, arr)' instead of a loop that adds elements one at a time.
				target.add(item);
		}
	}
}
// === end ===

// === case: collections_add_all_two_dim_object_array ===
// imports: java.util.List
class InputPreferBulkOperationCollectionsAddAllTwoDimObjectArraySliceViolation {
	void m(List<String[]> target, String[][] source) {
		for (var item : source) // violation: Use 'Collections.addAll(target, source)' instead of a loop that adds elements one at a time.
			target.add(item);
	}
}
// === end ===

// === case: collections_add_all_type_named_static_array_field ===
// imports: java.util.List
class InputPreferBulkOperationCollectionsAddAllTypeNamedStaticArrayFieldSliceViolation {
	static class Square {
		static String[] r;
	}

	void m(List<String> target) {
		for (var value : Square.r) // violation: Use 'Collections.addAll(target, Square.r)' instead of a loop that adds elements one at a time.
			target.add(value);
	}
}
// === end ===

// === case: collections_add_all_var_local_from_dotted_call ===
// imports: java.util.List
class InputPreferBulkOperationCollectionsAddAllVarLocalFromDottedCallSliceViolation {
	void m(List<String> target, String csv) {
		final var parts = csv.split(",");
		for (var item : parts) // violation: Use 'Collections.addAll(target, parts)' instead of a loop that adds elements one at a time.
			target.add(item);
	}
}
// === end ===

// === case: collections_add_all_varargs ===
// imports: java.util.List
class InputPreferBulkOperationCollectionsAddAllVarargsSliceViolation {
	void m(List<String> target, String... source) {
		for (var item : source) // violation: Use 'Collections.addAll(target, source)' instead of a loop that adds elements one at a time.
			target.add(item);
	}
}
// === end ===

// === case: collections_add_all_varargs_array_element ===
// imports: java.util.List
class InputPreferBulkOperationCollectionsAddAllVarargsArrayElementSliceViolation {
	void m(List<String[]> target, String[]... source) {
		for (var item : source) // violation: Use 'Collections.addAll(target, source)' instead of a loop that adds elements one at a time.
			target.add(item);
	}
}
// === end ===

// === case: collections_add_all_varargs_primitive_array_element ===
// imports: java.util.List
class InputPreferBulkOperationCollectionsAddAllVarargsPrimitiveArrayElementSliceViolation {
	void m(List<int[]> target, int[]... source) {
		for (var item : source) // violation: Use 'Collections.addAll(target, source)' instead of a loop that adds elements one at a time.
			target.add(item);
	}
}
// === end ===

// === case: collections_add_all_varargs_record_component ===
// imports: java.util.List
record InputPreferBulkOperationCollectionsAddAllVarargsRecordComponentSliceViolation(String... source) {
	void m(List<String> target) {
		for (var item : source) // violation: Use 'Collections.addAll(target, source)' instead of a loop that adds elements one at a time.
			target.add(item);
	}
}
// === end ===

// === case: collections_add_all_varargs_record_component_array_element ===
// imports: java.util.List
record InputPreferBulkOperationCollectionsAddAllVarargsRecordComponentArrayElementSliceViolation(String[]... source) {
	void m(List<String[]> target) {
		for (var item : source) // violation: Use 'Collections.addAll(target, source)' instead of a loop that adds elements one at a time.
			target.add(item);
	}
}
// === end ===

// === case: collections_add_all_varargs_var_alias ===
// imports: java.util.List
class InputPreferBulkOperationCollectionsAddAllVarargsVarAliasSliceViolation {
	void m(List<String> target, String... parts) {
		final var source = parts;
		for (var item : source) // violation: Use 'Collections.addAll(target, source)' instead of a loop that adds elements one at a time.
			target.add(item);
	}
}
// === end ===

// === case: indexed_add_all_braced ===
// imports: java.util.HashSet
// imports: java.util.List
class InputPreferBulkOperationIndexedAddAllBracedSliceViolation {
	void m(HashSet<String> target, List<String> source) {
		for (var i = 0; i < source.size(); ++i) { // violation: Use 'target.addAll(source)' instead of a loop that adds elements one at a time.
			target.add(source.get(i));
		}
	}
}
// === end ===

// === case: indexed_add_all_paren_source ===
// imports: java.util.List
class InputPreferBulkOperationIndexedAddAllParenSourceSliceViolation {
	void m(List<String> target, List<String> source) {
		for (var i = 0; i < (source).size(); ++i) // violation (warning): Consider using 'target.addAll(source)' instead of a loop that adds elements one at a time, though addAll may copy 'source' into an array first.
			target.add((source).get(i));
	}
}
// === end ===

// === case: put_all_entry_set ===
// imports: java.util.Map
class InputPreferBulkOperationPutAllEntrySetSliceViolation {
	void m(Map<String, String> target, Map<String, String> source) {
		for (var entry : source.entrySet()) // violation: Use 'target.putAll(source)' instead of a loop that puts entries one at a time.
			target.put(entry.getKey(), entry.getValue());
	}
}
// === end ===

// === case: put_all_entry_set_block_comment_with_fake_brace ===
// imports: java.util.Map
class InputPreferBulkOperationPutAllEntrySetBlockCommentWithFakeBraceSliceViolation {
	void m(Map<String, String> target, Map<String, String> source) {
		for (var entry : source.entrySet()) { // violation: Use 'target.putAll(source)' instead of a loop that puts entries one at a time.
			/* fake } brace
			   inside comment */
			target.put(entry.getKey(), entry.getValue());
		}
	}
}
// === end ===

// === case: put_all_entry_set_both_type_witness ===
// imports: java.util.Map
class InputPreferBulkOperationPutAllEntrySetBothTypeWitnessSliceViolation {
	void m(Map<String, String> target, Map<String, String> source) {
		for (var entry : source.<String>entrySet()) // violation: Use 'target.putAll(source)' instead of a loop that puts entries one at a time.
			target.<String, String>put(entry.getKey(), entry.getValue());
	}
}
// === end ===

// === case: put_all_entry_set_braced ===
// imports: java.util.Map
class InputPreferBulkOperationPutAllEntrySetBracedSliceViolation {
	void m(Map<String, String> target, Map<String, String> source) {
		for (var entry : source.entrySet()) { // violation: Use 'target.putAll(source)' instead of a loop that puts entries one at a time.
			target.put(entry.getKey(), entry.getValue());
		}
	}
}
// === end ===

// === case: put_all_entry_set_not_reported_null_local_target ===
// imports: java.util.Map
class InputPreferBulkOperationPutAllEntrySetNotReportedNullLocalTargetSliceViolation {
	void m(Map<String, String> extras) {
		final Map<String, String> out = null;
		for (var entry : extras.entrySet())
			out.put(entry.getKey(), entry.getValue());
	}
}
// === end ===

// === case: put_all_entry_set_not_reported_side_effecting_call_target ===
// imports: java.util.ArrayList
// imports: java.util.List
// imports: java.util.Map
class InputPreferBulkOperationPutAllEntrySetNotReportedSideEffectingCallTargetSliceViolation {
	private final List<Map<String, String>> maps = new ArrayList<>();
	private int next;

	void m(Map<String, String> source) {
		for (var entry : source.entrySet())
			nextMap().put(entry.getKey(), entry.getValue());
	}

	private Map<String, String> nextMap() {
		++next;
		return maps.get(next % maps.size());
	}
}
// === end ===

// === case: put_all_entry_set_not_reported_side_effecting_source_field_target ===
// imports: java.util.HashMap
// imports: java.util.Map
class InputPreferBulkOperationPutAllEntrySetNotReportedSideEffectingSourceFieldTargetSliceViolation {
	private final Map<String, String> out = new HashMap<>();
	private int next;

	void m(Map<String, String>[] maps) {
		for (var entry : maps[next++].entrySet())
			out.put(entry.getKey(), entry.getValue());
	}
}
// === end ===

// === case: put_all_entry_set_not_reported_target_is_the_source ===
// imports: java.util.Map
class InputPreferBulkOperationPutAllEntrySetNotReportedTargetIsTheSourceSliceViolation {
	void m(Map<String, String> map) {
		for (var entry : map.entrySet())
			map.put(entry.getKey(), entry.getValue());
	}
}
// === end ===

// === case: put_all_entry_set_not_reported_target_reads_the_entry ===
// imports: java.util.Map
class InputPreferBulkOperationPutAllEntrySetNotReportedTargetReadsTheEntrySliceViolation {
	void m(Map<String, Map<String, String>> targets, Map<String, String> source) {
		for (var entry : source.entrySet())
			targets.get(entry.getKey()).put(entry.getKey(), entry.getValue());
	}
}
// === end ===

// === case: put_all_entry_set_paren_source ===
// imports: java.util.Map
class InputPreferBulkOperationPutAllEntrySetParenSourceSliceViolation {
	void m(Map<String, String> target, Map<String, String> source) {
		for (var entry : (source).entrySet()) // violation: Use 'target.putAll(source)' instead of a loop that puts entries one at a time.
			target.put(entry.getKey(), entry.getValue());
	}
}
// === end ===

// === case: put_all_entry_set_paren_whole_call ===
// imports: java.util.Map
class InputPreferBulkOperationPutAllEntrySetParenWholeCallSliceViolation {
	void m(Map<String, String> target, Map<String, String> source) {
		for (var entry : (source.entrySet())) // violation: Use 'target.putAll(source)' instead of a loop that puts entries one at a time.
			target.put(entry.getKey(), entry.getValue());
	}
}
// === end ===

// === case: put_all_entry_set_side_effecting_source_local_target ===
// imports: java.util.Map
class InputPreferBulkOperationPutAllEntrySetSideEffectingSourceLocalTargetSliceViolation {
	private int next;

	void m(Map<String, String>[] maps, Map<String, String> out) {
		for (var entry : maps[next++].entrySet()) // violation: Use 'out.putAll(maps[next++])' instead of a loop that puts entries one at a time.
			out.put(entry.getKey(), entry.getValue());
	}
}
// === end ===

// === case: put_all_entry_set_source_type_witness ===
// imports: java.util.Map
class InputPreferBulkOperationPutAllEntrySetSourceTypeWitnessSliceViolation {
	void m(Map<String, String> target, Map<String, String> source) {
		for (var entry : source.<String>entrySet()) // violation: Use 'target.putAll(source)' instead of a loop that puts entries one at a time.
			target.put(entry.getKey(), entry.getValue());
	}
}
// === end ===

// === case: put_all_entry_set_target_element_of_a_parameter ===
// imports: java.util.Map
class InputPreferBulkOperationPutAllEntrySetTargetElementOfAParameterSliceViolation {
	void m(Map<String, String>[] targets, Map<String, String> source, int row) {
		for (var entry : source.entrySet()) // violation: Use 'targets[row].putAll(source)' instead of a loop that puts entries one at a time.
			targets[row].put(entry.getKey(), entry.getValue());
	}
}
// === end ===

// === case: put_all_entry_set_target_type_witness ===
// imports: java.util.Map
class InputPreferBulkOperationPutAllEntrySetTargetTypeWitnessSliceViolation {
	void m(Map<String, String> target, Map<String, String> source) {
		for (var entry : source.entrySet()) // violation: Use 'target.putAll(source)' instead of a loop that puts entries one at a time.
			target.<String, String>put(entry.getKey(), entry.getValue());
	}
}
// === end ===

// === case: type_shadowing_add_all_array_list_declared_in_a_sibling_class ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferBulkOperationTypeShadowingAddAllArrayListDeclaredInASiblingClassSliceViolation {
	static class Holder {
		void m(ArrayList<String> target, List<String> source) {
			for (var item : source) // violation (warning): Consider using 'target.addAll(source)' instead of a loop that adds elements one at a time, though addAll may copy 'source' into an array first.
				target.add(item);
		}
	}

	static class Other {
		static class ArrayList<E> {
		}
	}
}
// === end ===

// === case: type_shadowing_add_all_beside_a_type_not_named_array_list ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferBulkOperationTypeShadowingAddAllBesideATypeNotNamedArrayListSliceViolation {
	static class Bag<E> {
		void add(E element) {
		}
	}

	void m(ArrayList<String> target, List<String> source) {
		for (var item : source) // violation (warning): Consider using 'target.addAll(source)' instead of a loop that adds elements one at a time, though addAll may copy 'source' into an array first.
			target.add(item);
	}
}
// === end ===

// === case: type_shadowing_add_all_not_reported_nested_array_list_class ===
// imports: java.util.List
class InputPreferBulkOperationTypeShadowingAddAllNotReportedNestedArrayListClassSliceViolation {
	static class ArrayList<E> {
		void add(E element) {
		}
	}

	void m(ArrayList<String> target, List<String> source) {
		for (var item : source)
			target.add(item);
	}
}
// === end ===

// === case: type_shadowing_array_copy_not_reported_local_named_system ===
class InputPreferBulkOperationTypeShadowingArrayCopyNotReportedLocalNamedSystemSliceViolation {
	void m(int[] dst, int[] src) {
		final Object System = dst;
		for (var i = 0; i < src.length; ++i)
			dst[i] = src[i];
		java.lang.System.out.println(System);
	}
}
// === end ===

// === case: type_shadowing_array_copy_not_reported_on_demand_import_of_another_system ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathJdkNamedMembers.SystemHolder.*
class InputPreferBulkOperationTypeShadowingArrayCopyNotReportedOnDemandImportOfAnotherSystemSliceViolation {
	void m(int[] dst, int[] src) {
		for (var i = 0; i < src.length; ++i)
			dst[i] = src[i];
	}
}
// === end ===

// === case: type_shadowing_array_copy_not_reported_parameter_named_system ===
class InputPreferBulkOperationTypeShadowingArrayCopyNotReportedParameterNamedSystemSliceViolation {
	void m(int[] dst, int[] src, Object System) {
		for (var i = 0; i < src.length; ++i)
			dst[i] = src[i];
		java.lang.System.out.println(System);
	}
}
// === end ===

// === case: type_shadowing_array_copy_not_reported_single_type_import_of_another_system ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathJdkNamedMembers.SystemHolder.System
class InputPreferBulkOperationTypeShadowingArrayCopyNotReportedSingleTypeImportOfAnotherSystemSliceViolation {
	void m(int[] dst, int[] src) {
		for (var i = 0; i < src.length; ++i)
			dst[i] = src[i];
	}

	Object type() {
		return System.class;
	}
}
// === end ===

// === case: type_shadowing_collections_add_all_not_reported_on_demand_import_of_another_collections ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathJdkNamedMembers.CollectionsHolder.*
// imports: java.util.List
class InputPreferBulkOperationTypeShadowingCollectionsAddAllNotReportedOnDemandImportOfAnotherCollectionsSliceViolation {
	void m(List<String> target, String[] source) {
		for (var item : source)
			target.add(item);
	}
}
// === end ===

// === case: type_shadowing_collections_add_all_not_reported_parameter_named_collections ===
// imports: java.util.List
class InputPreferBulkOperationTypeShadowingCollectionsAddAllNotReportedParameterNamedCollectionsSliceViolation {
	void m(List<String> target, String[] source, Object Collections) {
		for (var item : source)
			target.add(item);
		System.out.println(Collections);
	}
}
// === end ===

// === case: type_shadowing_collections_add_all_not_reported_single_type_import_of_another_collections ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathJdkNamedMembers.CollectionsHolder.Collections
// imports: java.util.List
class InputPreferBulkOperationTypeShadowingCollectionsAddAllNotReportedSingleTypeImportOfAnotherCollectionsSliceViolation {
	void m(List<String> target, String[] source) {
		for (var item : source)
			target.add(item);
	}

	Object type() {
		return Collections.class;
	}
}
// === end ===

// === case: type_shadowing_collections_add_all_not_reported_static_imported_field_named_collections ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathStaticImportBindings.Collections
// imports: java.util.List
class InputPreferBulkOperationTypeShadowingCollectionsAddAllNotReportedStaticImportedFieldNamedCollectionsSliceViolation {
	Object m(List<String> target, String[] source) {
		for (var item : source)
			target.add(item);
		return Collections;
	}
}
// === end ===

// === case: type_shadowing_collections_add_all_not_reported_static_imported_member_type_named_collections ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathJdkNamedMembers.CollectionsHolder.Collections
// imports: java.util.List
class InputPreferBulkOperationTypeShadowingCollectionsAddAllNotReportedStaticImportedMemberTypeNamedCollectionsSliceViolation {
	List<String> m(List<String> target, String[] source) {
		for (var item : source)
			target.add(item);
		return Collections.emptyList();
	}
}
// === end ===

// === case: type_shadowing_fill_not_reported_nested_class_named_arrays ===
class InputPreferBulkOperationTypeShadowingFillNotReportedNestedClassNamedArraysSliceViolation {
	static class Arrays {
	}

	void m(int[] arr) {
		for (var i = 0; i < arr.length; ++i)
			arr[i] = 0;
	}
}
// === end ===

// === case: type_shadowing_fill_not_reported_on_demand_import_of_another_arrays ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathJdkNamedMembers.ArraysHolder.*
class InputPreferBulkOperationTypeShadowingFillNotReportedOnDemandImportOfAnotherArraysSliceViolation {
	void m(int[] key) {
		for (var i = 0; i < key.length; ++i)
			key[i] = 0;
	}
}
// === end ===

// === case: type_shadowing_fill_not_reported_parameter_named_arrays ===
class InputPreferBulkOperationTypeShadowingFillNotReportedParameterNamedArraysSliceViolation {
	void m(int[] arr, Object Arrays) {
		for (var i = 0; i < arr.length; ++i)
			arr[i] = 0;
		System.out.println(Arrays);
	}
}
// === end ===

// === case: type_shadowing_fill_not_reported_single_type_import_of_another_arrays ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathJdkNamedMembers.ArraysHolder.Arrays
class InputPreferBulkOperationTypeShadowingFillNotReportedSingleTypeImportOfAnotherArraysSliceViolation {
	void m(int[] key) {
		for (var i = 0; i < key.length; ++i)
			key[i] = 0;
	}

	Object type() {
		return Arrays.class;
	}
}
// === end ===