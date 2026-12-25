package com.etk2000.checkstyle.inputs.prefervar;

// === case: exact_for_init_diamond_converts ===
// imports: java.util.ArrayList
class InputPreferVarExactForInitDiamondConvertsSliceViolation {
	void m(boolean flag) {
		for (var items = new ArrayList<String>(); flag; flag = false)
			System.out.println(items);
	}
}
// === end ===

// === case: for_each ===
// imports: java.util.List
class InputPreferVarForEachSliceViolation {
	void m(List<String> list) {
		for (var item : list)
			System.out.println(item);
	}
}
// === end ===

// === case: for_each_annotated ===
// imports: java.util.List
// imports: javax.annotation.Nonnull
class InputPreferVarForEachAnnotatedSliceViolation {
	void m(List<String> list) {
		for (@Nonnull var item : list)
			System.out.println(item);
	}
}
// === end ===

// === case: for_each_annotation_and_final_on_prev_line ===
// imports: java.util.List
// imports: javax.annotation.Nonnull
class InputPreferVarForEachAnnotationAndFinalOnPrevLineSliceViolation {
	void m(List<String> list) {
		for (@Nonnull final var item : list)
			System.out.println(item);
	}
}
// === end ===

// === case: for_each_annotation_and_final_on_var_line ===
// imports: java.util.List
// imports: javax.annotation.Nonnull
class InputPreferVarForEachAnnotationAndFinalOnVarLineSliceViolation {
	void m(List<String> list) {
		for (@Nonnull final var item : list)
			System.out.println(item);
	}
}
// === end ===

// === case: for_each_annotation_on_previous_line ===
// imports: java.util.List
// imports: javax.annotation.Nonnull
class InputPreferVarForEachAnnotationOnPreviousLineSliceViolation {
	void m(List<String> list) {
		for (@Nonnull var item : list)
			System.out.println(item);
	}
}
// === end ===

// === case: for_each_blank_between_paren_and_decl ===
// imports: java.util.List
class InputPreferVarForEachBlankBetweenParenAndDeclSliceViolation {
	void m(List<String> list) {
		for (var item : list)
			System.out.println(item);
	}
}
// === end ===

// === case: for_each_boxed_element_type_over_a_matching_array ===
class InputPreferVarForEachBoxedElementTypeOverAMatchingArraySliceViolation {
	void m(Integer[] counts) {
		for (var count : counts)
			System.out.println(count);
	}
}
// === end ===

// === case: for_each_closeable_over_input_streams_warns ===
// imports: java.io.Closeable
// imports: java.io.InputStream
// imports: java.util.List
class InputPreferVarForEachCloseableOverInputStreamsWarnsSliceViolation {
	void m(List<InputStream> streams) {
		for (Closeable stream : streams)
			System.out.println(stream);
	}
}
// === end ===

// === case: for_each_collection_over_lists_warns ===
// imports: java.util.Collection
// imports: java.util.List
class InputPreferVarForEachCollectionOverListsWarnsSliceViolation {
	void m(List<List<String>> lists) {
		for (Collection<String> values : lists)
			System.out.println(values);
	}
}
// === end ===

// === case: for_each_element_of_a_generic_call_warns ===
// imports: java.util.List
class InputPreferVarForEachElementOfAGenericCallWarnsSliceViolation {
	void m() {
		for (String item : List.of("a", "b"))
			System.out.println(item);
	}
}
// === end ===

// === case: for_each_final ===
// imports: java.util.List
class InputPreferVarForEachFinalSliceViolation {
	void m(List<String> l) {
		for (final var i : l)
			System.out.println(i);
	}
}
// === end ===

// === case: for_each_final_only_prev_line ===
// imports: java.util.List
class InputPreferVarForEachFinalOnlyPrevLineSliceViolation {
	void m(List<String> list) {
		for (final var item : list)
			System.out.println(item);
	}
}
// === end ===

// === case: for_each_final_qualified_generic_element_type_converts ===
// imports: java.util.List
// imports: java.util.Map
class InputPreferVarForEachFinalQualifiedGenericElementTypeConvertsSliceViolation {
	void m(List<Map.Entry<String, Integer>> entries) {
		for (final var entry : entries)
			System.out.println(entry);
	}
}
// === end ===

// === case: for_each_generic_type ===
// imports: java.util.Map
// imports: java.util.Map.Entry
class InputPreferVarForEachGenericTypeSliceViolation {
	void m(Map<String, Integer> map) {
		for (var entry : map.entrySet())
			System.out.println(entry);
	}
}
// === end ===

// === case: for_each_input_stream_over_input_streams_converts ===
// imports: java.io.InputStream
// imports: java.util.List
class InputPreferVarForEachInputStreamOverInputStreamsConvertsSliceViolation {
	void m(List<InputStream> streams) {
		for (var stream : streams)
			System.out.println(stream);
	}
}
// === end ===

// === case: for_each_iterable_reading_a_field_its_variable_shadows_warns ===
// imports: java.util.List
class InputPreferVarForEachIterableReadingAFieldItsVariableShadowsWarnsSliceViolation {
	static class Item {
		List<Item> children() {
			return List.of();
		}
	}

	static class Node {
		List<Sub> children() {
			return List.of();
		}
	}

	static class Sub extends Item {
	}

	Node item;

	void m() {
		for (Item item : item.children())
			System.out.println(item);
	}
}
// === end ===

// === case: for_each_iterable_reading_a_field_of_its_variable_type_converts ===
// imports: java.util.List
class InputPreferVarForEachIterableReadingAFieldOfItsVariableTypeConvertsSliceViolation {
	static class Item {
		List<Item> children() {
			return List.of();
		}
	}

	Item item;

	void m() {
		for (var item : item.children())
			System.out.println(item);
	}
}
// === end ===

// === case: for_each_join_exactly_at_line_budget ===
// imports: java.util.List
class InputPreferVarForEachJoinExactlyAtLineBudgetSliceViolation {
	List<String> itemsHeldInAFieldWhoseNameIsLongEnoughToFillTheJoinedForEachHeaderExactlyUpToTheLineBudgetLimit;

	void m() {
		for (var item : itemsHeldInAFieldWhoseNameIsLongEnoughToFillTheJoinedForEachHeaderExactlyUpToTheLineBudgetLimit)
			System.out.println(item);
	}
}
// === end ===

// === case: for_each_join_over_line_budget_falls_back ===
// imports: java.util.List
class InputPreferVarForEachJoinOverLineBudgetFallsBackSliceViolation {
	List<String> itemsHeldInAFieldWhoseNameIsLongEnoughToFillTheJoinedForEachHeaderExactlyUpToTheLineBudgetLimits;

	void m() {
		for (
				var item : itemsHeldInAFieldWhoseNameIsLongEnoughToFillTheJoinedForEachHeaderExactlyUpToTheLineBudgetLimits)
			System.out.println(item);
	}
}
// === end ===

// === case: for_each_open_paren_prev_line ===
// imports: java.util.List
class InputPreferVarForEachOpenParenPrevLineSliceViolation {
	void m(List<String> list) {
		for (var item : list)
			System.out.println(item);
	}
}
// === end ===

// === case: for_each_open_paren_with_trailing_comment ===
// imports: java.util.List
class InputPreferVarForEachOpenParenWithTrailingCommentSliceViolation {
	void m(List<String> list) {
		for ( // header
				var item : list)
			System.out.println(item);
	}
}
// === end ===

// === case: for_each_primitive_array_element_type ===
// imports: java.util.List
class InputPreferVarForEachPrimitiveArrayElementTypeSliceViolation {
	void m(List<int[]> intRows) {
		for (var row : intRows)
			System.out.println(row.length);
	}
}
// === end ===

// === case: for_each_primitive_element_type_over_an_array ===
class InputPreferVarForEachPrimitiveElementTypeOverAnArraySliceViolation {
	void m(int[] sizes) {
		for (var size : sizes)
			System.out.println(size);
	}
}
// === end ===

// === case: for_each_qualified_element_type_converts ===
// imports: java.util.List
class InputPreferVarForEachQualifiedElementTypeConvertsSliceViolation {
	void m(String[] names, List<String[]> rows) {
		for (var name : names)
			System.out.println(name);
		for (var row : rows)
			System.out.println(row.length);
	}
}
// === end ===

// === case: for_each_reference_array_element_type ===
// imports: java.util.List
class InputPreferVarForEachReferenceArrayElementTypeSliceViolation {
	void m(List<String[]> rows) {
		for (var row : rows)
			System.out.println(row.length);
	}
}
// === end ===

// === case: for_each_two_annotations_prev_lines ===
// imports: java.util.List
// imports: javax.annotation.Nonnull
class InputPreferVarForEachTwoAnnotationsPrevLinesSliceViolation {
	void m(List<String> list) {
		for (@Nonnull @SuppressWarnings("unused") var item : list)
			System.out.println(item);
	}
}
// === end ===

// === case: for_each_var_element_copy_converts ===
// imports: java.util.List
class InputPreferVarForEachVarElementCopyConvertsSliceViolation {
	void m(List<List<String>> rows) {
		for (var row : rows) {
			final var copy = row;
			System.out.println(copy);
		}
	}
}
// === end ===

// === case: for_each_var_wildcard_element_copy_warns ===
// imports: java.util.List
class InputPreferVarForEachVarWildcardElementCopyWarnsSliceViolation {
	void m(List<? extends List<String>> rows) {
		for (var row : rows) {
			final List<String> copy = row;
			System.out.println(copy);
		}
	}
}
// === end ===

// === case: for_each_wildcard_element_warns ===
// imports: java.io.InputStream
// imports: java.util.List
class InputPreferVarForEachWildcardElementWarnsSliceViolation {
	void m(List<? extends InputStream> streams) {
		for (InputStream stream : streams)
			System.out.println(stream);
	}
}
// === end ===

// === case: for_init_reassigned_beyond_the_constructed_type_warns ===
// imports: java.util.ArrayList
// imports: java.util.LinkedList
// imports: java.util.List
class InputPreferVarForInitReassignedBeyondTheConstructedTypeSliceViolation {
	void m(boolean flag) {
		for (List<String> items = new ArrayList<>(); flag; flag = false) {
			items = new LinkedList<>();
			System.out.println(items);
		}
	}
}
// === end ===

// === case: for_init_reassigned_to_the_constructed_type ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarForInitReassignedToTheConstructedTypeSliceViolation {
	void m(boolean flag) {
		for (List<String> items = new ArrayList<>(); flag; flag = false) {
			items = new ArrayList<>();
			System.out.println(items);
		}
	}
}
// === end ===

// === case: for_loop_init ===
class InputPreferVarForLoopInitSliceViolation {
	void m() {
		for (var i = 0; i < 10; ++i)
			System.out.println(i);
	}
}
// === end ===

// === case: narrowing_for_init_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarNarrowingForInitWarnsSliceViolation {
	void m(boolean flag) {
		for (List<String> items = new ArrayList<>(); flag; flag = false)
			System.out.println(items);
	}
}
// === end ===

// === case: super_field_for_each ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarSuperFieldForEachBase {
	List<String> names = new ArrayList<>();
}

class InputPreferVarSuperFieldForEachSliceViolation extends InputPreferVarSuperFieldForEachBase {
	void m() {
		for (var name : super.names)
			System.out.println(name);
	}
}
// === end ===