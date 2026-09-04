// === case: annotated_base_dimension_unparseable_skips ===
// target: col=24
run(() -> { int @A [] ab[]; int cd; }
// === end ===

// === case: call_argument_lambda_initialized_multi_var_unparseable_skips ===
// target: col=18
run(() -> { int ab[] = {f(1, 2)}, cd = 3; }
// === end ===

// === case: call_argument_lambda_initializer_closes_block_unparseable_skips ===
// target: col=18
run(() -> { int ab[] = x }
// === end ===

// === case: call_argument_lambda_multi_var_unparseable_skips ===
// target: col=18
run(() -> { int ab[], cd; }
// === end ===

// === case: call_argument_lambda_same_depth_unparseable_skips ===
// target: col=18
run(() -> { int ab[], cd[]; }
// === end ===

// === case: call_argument_lambda_single_var_unparseable_skips ===
// target: col=18
run(() -> { int ab[]; int cd; }
// === end ===

// === case: call_argument_lambda_three_declarators_unparseable_skips ===
// target: col=18
run(() -> { int ab[], cd, ef; }
// === end ===

// === case: cast_unparseable_skips ===
// target: col=28
run(() -> { Byte b[] = (Byte[]) o; }
// === end ===

// === case: catch_keyword_not_treated_as_param_list ===
// target: col=12
catch (int x[] = a, b) {}
// === end ===

// === case: do_keyword_not_treated_as_param_list ===
// target: col=9
do (int x[] = a, b);
// === end ===

// === case: escaped_backslash_at_eol_in_string_skips ===
// target: line=2 col=5
String s = "abc\
more";
int x[];
// === end ===

// === case: field_init_call_ends_in_paren_multi_var_skips ===
// target: line=1 col=0
int x = compute()
[], y = 1;
// === end ===

// === case: generic_record_multi_component_skips ===
// target: col=17
record R<T>(int x[], String s) {}
// === end ===

// === case: generic_record_multi_type_param_skips ===
// target: col=20
record R<K, V>(int x[], V v) {}
// === end ===

// === case: generic_record_nested_type_bounds_skips ===
// target: col=38
record R<T extends List<String>>(int x[], int y) {}
// === end ===

// === case: if_keyword_not_treated_as_param_list ===
// target: col=9
if (int x[] = a, b) {}
// === end ===

// === case: method_return_with_type_use_annotation_skips ===
// target: col=11
int m() @A []
// === end ===

// === case: multi_line_decl_ending_at_closing_brace_unparseable_skips ===
// target: line=1 col=2
int x
		[]
}
// === end ===

// === case: multi_line_eof_without_terminator_skips ===
// target: line=1 col=2
int x
		[]
// === end ===

// === case: multi_line_first_line_unparseable_skips ===
// target: col=2
		[];
// === end ===

// === case: multi_line_text_block_on_bracket_line_skips ===
// target: line=1 col=2
String x
		[] = """
// === end ===

// === case: multi_line_text_block_on_later_line_skips ===
// target: line=1 col=2
int x
		[] = a
"""
// === end ===

// === case: multi_line_unterminated_string_does_not_eat_comma_on_next_line ===
// target: line=1 col=2
int x
		[] = "abc
, y = 0;
// === end ===

// === case: multi_var_same_depth_unparseable_skips ===
// target: col=9
int alpha[], beta[]
// === end ===

// === case: no_suffix_unparseable_skips ===
// target: col=5
int x[]
// === end ===

// === case: open_paren_at_line_start_unparseable_skips ===
// target: col=6
(int x[])
// === end ===

// === case: orphan_close_paren_unparseable_skips ===
// target: col=7
) int x[];
// === end ===

// === case: param_list_unparseable_annotated_next_param_skips ===
// target: col=13
void m(int ab[], @A int cd) {
// === end ===

// === case: param_list_unparseable_comma_at_line_end_skips ===
// target: col=13
void m(int ab[],
// === end ===

// === case: switch_keyword_not_treated_as_param_list ===
// target: col=13
switch (int x[] = a, b) {}
// === end ===

// === case: synchronized_keyword_not_treated_as_param_list ===
// target: col=19
synchronized (int x[] = a, b) {}
// === end ===

// === case: text_block_after_bracket_same_line ===
// target: col=5
int x[] = """
// === end ===

// === case: text_block_opener_after_brackets ===
// target: col=5
int x[]
= """
// === end ===

// === case: try_keyword_not_treated_as_param_list ===
// target: col=10
try (int x[] = a, b) {}
// === end ===

// === case: type_use_annotation_in_parameter_skips ===
// target: col=16
void m(int x @A [])
// === end ===

// === case: type_use_annotation_in_record_skips ===
// target: col=18
record R(int x @A [])
// === end ===

// === case: while_keyword_not_treated_as_param_list ===
// target: col=12
while (int x[] = a, b) {}
// === end ===