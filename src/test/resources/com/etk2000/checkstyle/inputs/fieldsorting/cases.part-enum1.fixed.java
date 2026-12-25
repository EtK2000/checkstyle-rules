package com.etk2000.checkstyle.inputs.fieldsorting;

// === case: enum_constant_order_unobserved_by_a_maps_values_warns ===
// imports: java.util.Map
enum InputFieldSortingEnumConstantOrderUnobservedByAMapsValuesWarnsSliceViolation {
	ZETA,
	ALPHA;

	static final Object V = Map.of(1, 2).values();
}
// === end ===

// === case: enum_order_kept_enum_map_warns ===
// imports: java.util.EnumMap
enum InputFieldSortingEnumOrderKeptEnumMapWarnsSliceViolation {
	ZETA,
	ALPHA;

	static final Object LABELS =
			new EnumMap<InputFieldSortingEnumOrderKeptEnumMapWarnsSliceViolation, String>(
					InputFieldSortingEnumOrderKeptEnumMapWarnsSliceViolation.class
			);
}
// === end ===

// === case: enum_order_kept_enum_set_complement_warns ===
// imports: java.util.EnumSet
enum InputFieldSortingEnumOrderKeptEnumSetComplementWarnsSliceViolation {
	ZETA,
	ALPHA;

	static final Object REST = EnumSet.complementOf(EnumSet.of(ZETA));
}
// === end ===

// === case: enum_order_kept_enum_set_copy_warns ===
// imports: java.util.EnumSet
// imports: java.util.List
enum InputFieldSortingEnumOrderKeptEnumSetCopyWarnsSliceViolation {
	ZETA,
	ALPHA;

	static final Object SOME = EnumSet.copyOf(List.of(ZETA, ALPHA));
}
// === end ===

// === case: enum_order_kept_enum_set_of_warns ===
// imports: java.util.EnumSet
enum InputFieldSortingEnumOrderKeptEnumSetOfWarnsSliceViolation {
	ZETA,
	ALPHA;

	static final Object SOME = EnumSet.of(ZETA, ALPHA);
}
// === end ===

// === case: enum_order_kept_natural_order_warns ===
// imports: java.util.Comparator
enum InputFieldSortingEnumOrderKeptNaturalOrderWarnsSliceViolation {
	ZETA,
	ALPHA;

	static final Object ORDER = Comparator.naturalOrder();
}
// === end ===

// === case: enum_order_kept_sorted_warns ===
// imports: java.util.stream.Stream
enum InputFieldSortingEnumOrderKeptSortedWarnsSliceViolation {
	ZETA,
	ALPHA;

	static final Object FIRST = Stream.of(ZETA, ALPHA).sorted().findFirst();
}
// === end ===

// === case: enum_order_kept_tree_set_warns ===
// imports: java.util.List
// imports: java.util.TreeSet
enum InputFieldSortingEnumOrderKeptTreeSetWarnsSliceViolation {
	ZETA,
	ALPHA;

	static final Object SET = new TreeSet<>(List.of(ZETA, ALPHA));
}
// === end ===

// === case: enumconstant_annotated_same_line ===
enum InputFieldSortingEnumConstantAnnotatedSameLineSliceViolation {
	@Deprecated
	ZETA,
	ALPHA
}
// === end ===

// === case: enumconstant_annotated_same_line_leading_comment ===
enum InputFieldSortingEnumConstantAnnotatedSameLineLeadingCommentSliceViolation {
	/* keep */ @Deprecated
	ZETA,
	ALPHA
}
// === end ===

// === case: enumconstant_wrong_key_explicit ===
@SuppressWarnings("unused")
enum InputFieldSortingEnumConstantWrongKeyExplicitSliceViolation {
	ZEBRA,
	ALPHA
}
// === end ===