package com.etk2000.checkstyle.inputs.preferbulkoperation;

// === case: for_each_add_all_annotated_type_witness ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllAnnotatedTypeWitnessSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface A {
	}

	void m(List<String> target, List<String> source) {
		for (var item : source) // violation (warning): Consider using 'target.addAll(source)' instead of a loop that adds elements one at a time, though addAll may copy 'source' into an array first.
			target.<@A String>add(item);
	}
}
// === end ===

// === case: for_each_add_all_anon_inherited_target ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllAnonInheritedTargetSliceViolation {
	static class Base {
		final List<String> target = new ArrayList<>();
	}

	Base holder = new Base() {
		void run(List<String> source) {
			for (var item : source) // violation (warning): Consider using 'target.addAll(source)' instead of a loop that adds elements one at a time, though addAll may copy 'source' into an array first.
				target.add(item);
		}
	};
}
// === end ===

// === case: for_each_add_all_braced ===
// imports: java.util.HashSet
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllBracedSliceViolation {
	void m(HashSet<String> target, List<String> source) {
		for (var item : source) { // violation: Use 'target.addAll(source)' instead of a loop that adds elements one at a time.
			target.add(item);
		}
	}
}
// === end ===

// === case: for_each_add_all_braceless ===
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllBracelessSliceViolation {
	void m(List<String> target, List<String> source) {
		for (var item : source) // violation (warning): Consider using 'target.addAll(source)' instead of a loop that adds elements one at a time, though addAll may copy 'source' into an array first.
			target.add(item);
	}
}
// === end ===

// === case: for_each_add_all_braceless_with_trailing_comment ===
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllBracelessWithTrailingCommentSliceViolation {
	void m(List<String> target, List<String> source) {
		for (var item : source) // some message // violation (warning): Consider using 'target.addAll(source)' instead of a loop that adds elements one at a time, though addAll may copy 'source' into an array first.
			target.add(item);
	}
}
// === end ===

// === case: for_each_add_all_double_paren_source ===
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllDoubleParenSourceSliceViolation {
	void m(List<String> target, List<String> source) {
		for (var item : ((source))) // violation (warning): Consider using 'target.addAll(source)' instead of a loop that adds elements one at a time, though addAll may copy 'source' into an array first.
			target.add(item);
	}
}
// === end ===

// === case: for_each_add_all_enum_constant_target ===
// imports: java.util.ArrayList
// imports: java.util.List
enum InputPreferBulkOperationForEachAddAllEnumConstantTargetSliceViolation {
	A {
		@Override
		void go(List<String> source) {
			for (var item : source) // violation (warning): Consider using 'target.addAll(source)' instead of a loop that adds elements one at a time, though addAll may copy 'source' into an array first.
				target.add(item);
		}
	};

	final List<String> target = new ArrayList<>();

	void go(List<String> source) {
	}
}
// === end ===

// === case: for_each_add_all_generic_call_source ===
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllGenericCallSourceSliceViolation {
	void m(List<String> target, List<String> source) {
		for (var item : List.<String>copyOf(source)) // violation (warning): Consider using 'target.addAll(List.<String>copyOf(source))' instead of a loop that adds elements one at a time, though addAll may copy 'List.<String>copyOf(source)' into an array first.
			target.add(item);
	}
}
// === end ===

// === case: for_each_add_all_generic_call_source_target_type_witness ===
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllGenericCallSourceTargetTypeWitnessSliceViolation {
	void m(List<String> target, List<String> source) {
		for (var item : List.<String>copyOf(source)) // violation (warning): Consider using 'target.addAll(List.<String>copyOf(source))' instead of a loop that adds elements one at a time, though addAll may copy 'List.<String>copyOf(source)' into an array first.
			target.<String>add(item);
	}
}
// === end ===

// === case: for_each_add_all_list_typed_targets_warns ===
// imports: java.util.ArrayList
// imports: java.util.Collection
// imports: java.util.LinkedList
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllListTypedTargetsSliceViolation {
	void arrayList(ArrayList<String> target, List<String> source) {
		for (var item : source) // violation (warning): Consider using 'target.addAll(source)' instead of a loop that adds elements one at a time, though addAll may copy 'source' into an array first.
			target.add(item);
	}

	void collection(Collection<String> target, List<String> source) {
		for (var item : source) // violation (warning): Consider using 'target.addAll(source)' instead of a loop that adds elements one at a time, though addAll may copy 'source' into an array first.
			target.add(item);
	}

	void linkedList(LinkedList<String> target, List<String> source) {
		for (var item : source) // violation (warning): Consider using 'target.addAll(source)' instead of a loop that adds elements one at a time, though addAll may copy 'source' into an array first.
			target.add(item);
	}
}
// === end ===

// === case: for_each_add_all_method_call_source ===
// imports: java.util.List
// imports: java.util.Map
class InputPreferBulkOperationForEachAddAllMethodCallSourceSliceViolation {
	void m(List<String> target, Map<String, String> map) {
		for (var item : map.values()) // violation (warning): Consider using 'target.addAll(map.values())' instead of a loop that adds elements one at a time, though addAll may copy 'map.values()' into an array first.
			target.add(item);
	}
}
// === end ===

// === case: for_each_add_all_multi_line_dotted_source ===
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllMultiLineDottedSourceSliceViolation {
	void m(List<String> target, List<String> src) {
		for (var item : src // violation (warning): Consider using 'target.addAll(src.subList(0, 1))' instead of a loop that adds elements one at a time, though addAll may copy 'src.subList(0, 1)' into an array first.
				.subList(0, 1))
			target.add(item);
	}
}
// === end ===

// === case: for_each_add_all_multi_line_paren_source ===
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllMultiLineParenSourceSliceViolation {
	List<String> getList(int a, int b) {
		return List.of();
	}

	void m(List<String> target, int a, int b) {
		for (var item : getList( // violation (warning): Consider using 'target.addAll(getList(a, b))' instead of a loop that adds elements one at a time, though addAll may copy 'getList(a, b)' into an array first.
				a,
				b
		))
			target.add(item);
	}
}
// === end ===

// === case: for_each_add_all_multi_line_string_literal_mid_span ===
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllMultiLineStringLiteralMidSpanSliceViolation {
	void m(List<String> target, List<String> src) {
		for (var item : src.subList( // violation (warning): Consider using 'target.addAll(src.subList("a".length(), 2))' instead of a loop that adds elements one at a time, though addAll may copy 'src.subList("a".length(), 2)' into an array first.
				"a".length(),
				2
		))
			target.add(item);
	}
}
// === end ===

// === case: for_each_add_all_multi_line_supplementary_end_line ===
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllMultiLineSupplementaryEndLineSliceViolation {
	void m(List<String> target, List<String> src) {
		for (var item : src // violation (warning): Consider using 'target.addAll(src.subList(0, "𝐀".length()))' instead of a loop that adds elements one at a time, though addAll may copy 'src.subList(0, "𝐀".length())' into an array first.
				.subList(0, "𝐀".length()))
			target.add(item);
	}
}
// === end ===

// === case: for_each_add_all_nested_generic_type_witness ===
// imports: java.util.List
// imports: java.util.Map
class InputPreferBulkOperationForEachAddAllNestedGenericTypeWitnessSliceViolation {
	void m(List<Map<String, Integer>> target, List<Map<String, Integer>> source) {
		for (var item : source) // violation (warning): Consider using 'target.addAll(source)' instead of a loop that adds elements one at a time, though addAll may copy 'source' into an array first.
			target.<Map<String, Integer>>add(item);
	}
}
// === end ===

// === case: for_each_add_all_nested_paren_source ===
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllNestedParenSourceSliceViolation {
	List<String> getList(int a, int b) {
		return List.of();
	}

	void m(List<String> target, int a, int b) {
		for (var item : getList(a, b)) // violation (warning): Consider using 'target.addAll(getList(a, b))' instead of a loop that adds elements one at a time, though addAll may copy 'getList(a, b)' into an array first.
			target.add(item);
	}
}
// === end ===

// === case: for_each_add_all_non_list_targets ===
// imports: java.util.ArrayDeque
// imports: java.util.Deque
// imports: java.util.EnumSet
// imports: java.util.HashSet
// imports: java.util.LinkedHashSet
// imports: java.util.List
// imports: java.util.PriorityQueue
// imports: java.util.Queue
// imports: java.util.Set
// imports: java.util.TreeSet
// imports: java.util.concurrent.CopyOnWriteArraySet
// imports: java.util.concurrent.TimeUnit
// imports: javax.print.attribute.standard.JobStateReason
// imports: javax.print.attribute.standard.JobStateReasons
class InputPreferBulkOperationForEachAddAllNonListTargetsSliceViolation {
	void arrayDeque(ArrayDeque<String> target, List<String> source) {
		for (var item : source) // violation: Use 'target.addAll(source)' instead of a loop that adds elements one at a time.
			target.add(item);
	}

	void copyOnWriteArraySet(CopyOnWriteArraySet<String> target, List<String> source) {
		for (var item : source) // violation (warning): Consider using 'target.addAll(source)' instead of a loop that adds elements one at a time, though addAll may copy 'source' into an array first.
			target.add(item);
	}

	void deque(Deque<String> target, List<String> source) {
		for (var item : source) // violation (warning): Consider using 'target.addAll(source)' instead of a loop that adds elements one at a time, though addAll may copy 'source' into an array first.
			target.add(item);
	}

	void enumSet(EnumSet<TimeUnit> target, List<TimeUnit> source) {
		for (var item : source) // violation: Use 'target.addAll(source)' instead of a loop that adds elements one at a time.
			target.add(item);
	}

	void hashSet(HashSet<String> target, List<String> source) {
		for (var item : source) // violation: Use 'target.addAll(source)' instead of a loop that adds elements one at a time.
			target.add(item);
	}

	void jobStateReasons(JobStateReasons target, List<JobStateReason> source) {
		for (var item : source) // violation (warning): Consider using 'target.addAll(source)' instead of a loop that adds elements one at a time, though addAll may copy 'source' into an array first.
			target.add(item);
	}

	void linkedHashSet(LinkedHashSet<String> target, List<String> source) {
		for (var item : source) // violation: Use 'target.addAll(source)' instead of a loop that adds elements one at a time.
			target.add(item);
	}

	void priorityQueue(PriorityQueue<String> target, List<String> source) {
		for (var item : source) // violation: Use 'target.addAll(source)' instead of a loop that adds elements one at a time.
			target.add(item);
	}

	void queue(Queue<String> target, List<String> source) {
		for (var item : source) // violation (warning): Consider using 'target.addAll(source)' instead of a loop that adds elements one at a time, though addAll may copy 'source' into an array first.
			target.add(item);
	}

	void set(Set<String> target, List<String> source) {
		for (var item : source) // violation (warning): Consider using 'target.addAll(source)' instead of a loop that adds elements one at a time, though addAll may copy 'source' into an array first.
			target.add(item);
	}

	void treeSet(TreeSet<String> target, List<String> source) {
		for (var item : source) // violation: Use 'target.addAll(source)' instead of a loop that adds elements one at a time.
			target.add(item);
	}
}
// === end ===

// === case: for_each_add_all_not_reported_cast_target_type_witness ===
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllNotReportedCastTargetTypeWitnessSliceViolation {
	void m(List<String> source, Object o) {
		for (var item : source)
			((List) o).<String>add(item);
	}
}
// === end ===

// === case: for_each_add_all_not_reported_enum_constant_super_method_target ===
// imports: java.util.ArrayList
// imports: java.util.List
enum InputPreferBulkOperationForEachAddAllNotReportedEnumConstantSuperMethodTargetSliceViolation {
	A {
		@Override
		void go(List<String> source) {
			for (var item : source)
				super.target().add(item);
		}
	};

	final List<String> items = new ArrayList<>();

	void go(List<String> source) {
	}

	List<String> target() {
		return items;
	}
}
// === end ===

// === case: for_each_add_all_not_reported_null_assigned_for_each_variable_target ===
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllNotReportedNullAssignedForEachVariableTargetSliceViolation {
	void m(List<List<String>> lists, List<String> extras) {
		for (var out : lists) {
			out = null;
			for (var item : extras)
				out.add(item);
		}
	}
}
// === end ===

// === case: for_each_add_all_not_reported_null_assigned_for_init_variable_target ===
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllNotReportedNullAssignedForInitVariableTargetSliceViolation {
	void m(List<String> extras, List<String> seed) {
		for (var out = seed; out != null; out = null) {
			out = null;
			for (var item : extras)
				out.add(item);
		}
	}
}
// === end ===

// === case: for_each_add_all_not_reported_null_assigned_local_target ===
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllNotReportedNullAssignedLocalTargetSliceViolation {
	void m(List<String> extras) {
		final List<String> out;
		out = null;
		for (var item : extras)
			out.add(item);
	}
}
// === end ===

// === case: for_each_add_all_not_reported_null_local_target ===
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllNotReportedNullLocalTargetSliceViolation {
	void m(List<String> extras) {
		final List<String> out = null;
		for (var item : extras)
			out.add(item);
	}
}
// === end ===

// === case: for_each_add_all_not_reported_null_local_target_replaced_before_the_loop ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllNotReportedNullLocalTargetReplacedBeforeTheLoopSliceViolation {
	List<String> m(List<String> extras) {
		List<String> out = null;
		out = new ArrayList<>();
		for (var item : extras)
			out.add(item);
		return out;
	}
}
// === end ===

// === case: for_each_add_all_not_reported_parenthesized_null_local_target ===
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllNotReportedParenthesizedNullLocalTargetSliceViolation {
	void m(List<String> extras) {
		final List<String> out = (null);
		for (var item : extras)
			out.add(item);
	}
}
// === end ===

// === case: for_each_add_all_not_reported_same_file_subclass_target ===
// imports: java.util.HashSet
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllNotReportedSameFileSubclassTargetSliceViolation {
	static class Names extends HashSet<String> {
	}

	void m(List<String> source, Names target) {
		for (var item : source)
			target.add(item);
	}
}
// === end ===

// === case: for_each_add_all_not_reported_side_effecting_call_target ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllNotReportedSideEffectingCallTargetSliceViolation {
	private final List<List<String>> buckets = new ArrayList<>();
	private int next;

	void m(List<String> source) {
		for (var item : source)
			nextBucket().add(item);
	}

	private List<String> nextBucket() {
		++next;
		return buckets.get(next % buckets.size());
	}
}
// === end ===

// === case: for_each_add_all_not_reported_side_effecting_source_field_target ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllNotReportedSideEffectingSourceFieldTargetSliceViolation {
	private List<String> names = new ArrayList<>();

	void reset() {
		for (var name : seeded())
			names.add(name);
	}

	private List<String> seeded() {
		names = new ArrayList<>();
		return List.of("a", "b");
	}
}
// === end ===

// === case: for_each_add_all_not_reported_source_assigns_the_target ===
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllNotReportedSourceAssignsTheTargetSliceViolation {
	void m(List<String>[] lists, List<String> other, List<String> out) {
		for (var item : lists[(out = other).size() - 1])
			out.add(item);
	}
}
// === end ===

// === case: for_each_add_all_not_reported_target_is_the_source ===
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllNotReportedTargetIsTheSourceSliceViolation {
	void m(List<String> list) {
		for (var item : list)
			list.add(item);
	}
}
// === end ===

// === case: for_each_add_all_not_reported_target_reads_the_element ===
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllNotReportedTargetReadsTheElementSliceViolation {
	void m(List<Integer> indices, List<Integer>[] buckets) {
		for (var index : indices)
			buckets[index].add(index);
	}
}
// === end ===

// === case: for_each_add_all_not_reported_target_selects_a_field_named_like_the_element ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllNotReportedTargetSelectsAFieldNamedLikeTheElementSliceViolation {
	private final List<Integer> index = new ArrayList<>();

	void m(List<Integer> indices) {
		for (var index : indices)
			this.index.add(index);
	}
}
// === end ===

// === case: for_each_add_all_one_liner ===
// imports: java.util.HashSet
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllOneLinerSliceViolation {
	void m(HashSet<String> target, List<String> source) {
		for (var item : source) target.add(item); // violation: Use 'target.addAll(source)' instead of a loop that adds elements one at a time.
	}
}
// === end ===

// === case: for_each_add_all_paren_source ===
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllParenSourceSliceViolation {
	void m(List<String> target, List<String> source) {
		for (var item : (source)) // violation (warning): Consider using 'target.addAll(source)' instead of a loop that adds elements one at a time, though addAll may copy 'source' into an array first.
			target.add(item);
	}
}
// === end ===

// === case: for_each_add_all_parenthesized_target ===
// imports: java.util.HashSet
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllParenthesizedTargetSliceViolation {
	void hashSet(List<String> source, HashSet<String> target) {
		for (var item : source) // violation: Use '(target).addAll(source)' instead of a loop that adds elements one at a time.
			(target).add(item);
	}

	void list(List<String> source, List<String> target) {
		for (var item : source) // violation (warning): Consider using '(target).addAll(source)' instead of a loop that adds elements one at a time, though addAll may copy 'source' into an array first.
			(target).add(item);
	}
}
// === end ===

// === case: for_each_add_all_qualified_target_type_witness ===
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllQualifiedTargetTypeWitnessSliceViolation {
	static class Holder {
		static List<String> list;
	}

	void m(List<String> source) {
		for (var item : source) // violation (warning): Consider using 'Holder.list.addAll(source)' instead of a loop that adds elements one at a time, though addAll may copy 'source' into an array first.
			Holder.list.<String>add(item);
	}
}
// === end ===

// === case: for_each_add_all_qualified_type_witness ===
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllQualifiedTypeWitnessSliceViolation {
	static class Box {
		static class Item {
		}
	}

	void m(List<Box.Item> target, List<Box.Item> source) {
		for (var item : source) // violation (warning): Consider using 'target.addAll(source)' instead of a loop that adds elements one at a time, though addAll may copy 'source' into an array first.
			target.<Box.Item>add(item);
	}
}
// === end ===

// === case: for_each_add_all_side_effecting_source_local_target ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllSideEffectingSourceLocalTargetSliceViolation {
	private List<String> names = new ArrayList<>();

	List<String> reset() {
		final List<String> copy = new ArrayList<>();
		for (var name : seeded()) // violation (warning): Consider using 'copy.addAll(seeded())' instead of a loop that adds elements one at a time, though addAll may copy 'seeded()' into an array first.
			copy.add(name);
		return copy;
	}

	private List<String> seeded() {
		names = new ArrayList<>();
		return List.of("a", "b");
	}
}
// === end ===

// === case: for_each_add_all_spaced_type_witness ===
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllSpacedTypeWitnessSliceViolation {
	void m(List<String> target, List<String> source) {
		for (var item : source) // violation (warning): Consider using 'target.addAll(source)' instead of a loop that adds elements one at a time, though addAll may copy 'source' into an array first.
			target. <String> add(item);
	}
}
// === end ===

// === case: for_each_add_all_supplementary_before_stray_semicolon ===
// imports: java.util.HashSet
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllSupplementaryBeforeStraySemicolonSliceViolation {
	void m(HashSet<String> target𝐀, List<String> source) {
		for (var item : source) // violation: Use 'target𝐀.addAll(source)' instead of a loop that adds elements one at a time.
			target𝐀.add(item);;
	}
}
// === end ===

// === case: for_each_add_all_supplementary_before_target ===
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllSupplementaryBeforeTargetSliceViolation {
	void m(List<String> target𝐀, List<String> source) {
		for (var item : source) // violation (warning): Consider using 'target𝐀.addAll(source)' instead of a loop that adds elements one at a time, though addAll may copy 'source' into an array first.
			target𝐀.add(item);
	}
}
// === end ===

// === case: for_each_add_all_supplementary_inside_source ===
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllSupplementaryInsideSourceSliceViolation {
	void m(List<String> target) {
		for (var item : List.of("𝐀", "x")) // violation (warning): Consider using 'target.addAll(List.of("𝐀", "x"))' instead of a loop that adds elements one at a time, though addAll may copy 'List.of("𝐀", "x")' into an array first.
			target.add(item);
	}
}
// === end ===

// === case: for_each_add_all_supplementary_trailing_only ===
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllSupplementaryTrailingOnlySliceViolation {
	void m(List<String> target, List<String> source) {
		for (var item : source) // violation (warning): Consider using 'target.addAll(source)' instead of a loop that adds elements one at a time, though addAll may copy 'source' into an array first.
			target.add(item); // 𝐀
	}
}
// === end ===

// === case: for_each_add_all_target_element_of_a_parameter ===
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllTargetElementOfAParameterSliceViolation {
	void m(List<Integer>[] buckets, List<Integer> indices, int row) {
		for (var index : indices) // violation (warning): Consider using 'buckets[row].addAll(indices)' instead of a loop that adds elements one at a time, though addAll may copy 'indices' into an array first.
			buckets[row].add(index);
	}
}
// === end ===

// === case: for_each_add_all_target_type_witness ===
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllTargetTypeWitnessSliceViolation {
	void m(List<String> target, List<String> source) {
		for (var item : source) // violation (warning): Consider using 'target.addAll(source)' instead of a loop that adds elements one at a time, though addAll may copy 'source' into an array first.
			target.<String>add(item);
	}
}
// === end ===

// === case: for_each_add_all_warning_beside_collections_add_all ===
// imports: java.util.List
class InputPreferBulkOperationForEachAddAllWarningBesideCollectionsAddAllSliceViolation {
	void m(List<String> target, List<String> source, String[] names) {
		for (var item : source) // violation (warning): Consider using 'target.addAll(source)' instead of a loop that adds elements one at a time, though addAll may copy 'source' into an array first.
			target.add(item);
		for (var name : names) // violation: Use 'Collections.addAll(target, names)' instead of a loop that adds elements one at a time.
			target.add(name);
	}
}
// === end ===