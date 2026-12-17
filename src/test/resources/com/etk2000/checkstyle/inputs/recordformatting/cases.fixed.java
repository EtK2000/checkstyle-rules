// === case: fix_component_greater_than_in_annotation_inside_generics ===
// imports: java.util.List
class InputRecordFormattingFixComponentGreaterThanInAnnotationInsideGenericsSliceViolation {
	@interface A { int value(); }

	record R(List<@A(5 > 0) Integer> m, int b) {}
}
// === end ===

// === case: fix_component_nested_generics ===
// imports: java.util.List
// imports: java.util.Map
class InputRecordFormattingFixComponentNestedGenericsSliceViolation {
	record R(Map<String, List<Integer>> m, int x) {}
}
// === end ===

// === case: fix_component_triple_closing_generics ===
// imports: java.util.List
// imports: java.util.Map
class InputRecordFormattingFixComponentTripleClosingGenericsSliceViolation {
	record R(Map<String, Map<String, List<Integer>>> m, int x) {}
}
// === end ===

// === case: fix_component_type_wrapped_after_dot ===
// imports: java.util.List
class InputRecordFormattingFixComponentTypeWrappedAfterDotSliceViolation {
	record R(int a, List<String> b) {}
}
// === end ===

// === case: fix_component_type_wrapped_before_dot ===
// imports: java.util.List
class InputRecordFormattingFixComponentTypeWrappedBeforeDotSliceViolation {
	record R(int a, List<String> b) {}
}
// === end ===

// === case: fix_component_with_generic_type_arg ===
// imports: java.util.Map
class InputRecordFormattingFixComponentWithGenericTypeArgSliceViolation {
	record R(Map<String, Integer> m, int x) {}
}
// === end ===