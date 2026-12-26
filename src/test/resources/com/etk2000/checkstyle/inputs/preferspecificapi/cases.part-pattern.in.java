package com.etk2000.checkstyle.inputs.preferspecificapi;

// === case: pattern_receiver_chain_get_zero_not_reported_flow_pattern_hides_a_list_field ===
// imports: java.util.List
class InputSpecificApiPatternReceiverChainGetZeroNotReportedFlowPatternHidesAListFieldSliceViolation {
	static class Grid {
		Object get(int index) {
			return null;
		}

		Grid subList(int from, int to) {
			return this;
		}
	}

	private List<String> items;

	Object first(Object o) {
		if (!(o instanceof Grid items))
			return null;
		return items.subList(0, 1).get(0);
	}
}
// === end ===

// === case: pattern_receiver_get_last_list_pattern ===
// imports: java.util.List
class InputSpecificApiPatternReceiverGetLastListPatternSliceViolation {
	Object last(Object o) {
		if (o instanceof List<?> m)
			return m.get(m.size() - 1); // violation [javaRelease>=21][minSdk>=35]: Use '.getLast()' instead of '.get(size() - 1)'.
		return null;
	}
}
// === end ===

// === case: pattern_receiver_get_last_not_reported_flow_pattern_hides_a_list_field ===
// imports: java.util.List
// imports: java.util.Map
class InputSpecificApiPatternReceiverGetLastNotReportedFlowPatternHidesAListFieldSliceViolation {
	private List<String> value;

	Object last(Object o) {
		if (!(o instanceof Map<?, ?> value))
			return null;
		return value.get(value.size() - 1);
	}
}
// === end ===

// === case: pattern_receiver_get_zero_after_a_do_while ===
// imports: java.util.Iterator
// imports: java.util.List
class InputSpecificApiPatternReceiverGetZeroAfterADoWhileSliceViolation {
	Object first(Iterator<Object> it) {
		var o = it.next();
		do o = it.next();
		while (!(o instanceof List<?> m));
		return m.get(0); // violation [javaRelease>=21][minSdk>=35]: Use '.getFirst()' instead of '.get(0)'.
	}
}
// === end ===

// === case: pattern_receiver_get_zero_after_a_for_loop ===
// imports: java.util.Iterator
// imports: java.util.List
class InputSpecificApiPatternReceiverGetZeroAfterAForLoopSliceViolation {
	Object first(Iterator<Object> it) {
		for (var o = it.next(); !(o instanceof List<?> m); o = it.next())
			System.out.println(o);
		return m.get(0); // violation [javaRelease>=21][minSdk>=35]: Use '.getFirst()' instead of '.get(0)'.
	}
}
// === end ===

// === case: pattern_receiver_get_zero_after_a_labeled_negated_early_return ===
// imports: java.util.List
// imports: java.util.Map
class InputSpecificApiPatternReceiverGetZeroAfterALabeledNegatedEarlyReturnSliceViolation {
	private final Map<Integer, String> m = Map.of();

	Object first(Object o) {
		check: if (!(o instanceof List<?> m))
			return null;
		return m.get(0); // violation [javaRelease>=21][minSdk>=35]: Use '.getFirst()' instead of '.get(0)'.
	}
}
// === end ===

// === case: pattern_receiver_get_zero_after_a_while_loop ===
// imports: java.util.Iterator
// imports: java.util.List
class InputSpecificApiPatternReceiverGetZeroAfterAWhileLoopSliceViolation {
	Object first(Iterator<Object> it) {
		var o = it.next();
		while (!(o instanceof List<?> m))
			o = it.next();
		return m.get(0); // violation [javaRelease>=21][minSdk>=35]: Use '.getFirst()' instead of '.get(0)'.
	}
}
// === end ===

// === case: pattern_receiver_get_zero_after_a_while_loop_with_an_inner_labeled_break ===
// imports: java.util.Iterator
// imports: java.util.List
// imports: java.util.Map
class InputSpecificApiPatternReceiverGetZeroAfterAWhileLoopWithAnInnerLabeledBreakSliceViolation {
	private final Map<Integer, String> m = Map.of();

	Object first(Iterator<Object> it) {
		var o = it.next();
		while (!(o instanceof List<?> m)) {
			inner: {
				if (!it.hasNext())
					break inner;
				o = it.next();
			}
		}
		return m.get(0); // violation [javaRelease>=21][minSdk>=35]: Use '.getFirst()' instead of '.get(0)'.
	}
}
// === end ===

// === case: pattern_receiver_get_zero_capitalized_list_pattern_in_scope ===
// imports: java.util.List
class InputSpecificApiPatternReceiverGetZeroCapitalizedListPatternInScopeSliceViolation {
	Object first(Object o) {
		if (o instanceof List<?> List)
			return List.get(0); // violation [javaRelease>=21][minSdk>=35]: Use '.getFirst()' instead of '.get(0)'.
		return null;
	}
}
// === end ===

// === case: pattern_receiver_get_zero_for_condition_pattern ===
// imports: java.util.Iterator
// imports: java.util.List
class InputSpecificApiPatternReceiverGetZeroForConditionPatternSliceViolation {
	void first(Iterator<Object> it) {
		for (var o = it.next(); o instanceof List<?> m; o = it.next())
			System.out.println(m.get(0)); // violation [javaRelease>=21][minSdk>=35]: Use '.getFirst()' instead of '.get(0)'.
	}
}
// === end ===

// === case: pattern_receiver_get_zero_in_scope_list_pattern_hides_a_map_field ===
// imports: java.util.List
// imports: java.util.Map
class InputSpecificApiPatternReceiverGetZeroInScopeListPatternHidesAMapFieldSliceViolation {
	private Map<Integer, String> value;

	Object first(Object o) {
		if (o instanceof List<?> value)
			return value.get(0); // violation [javaRelease>=21][minSdk>=35]: Use '.getFirst()' instead of '.get(0)'.
		return null;
	}
}
// === end ===

// === case: pattern_receiver_get_zero_list_pattern ===
// imports: java.util.List
class InputSpecificApiPatternReceiverGetZeroListPatternSliceViolation {
	Object first(Object o) {
		if (o instanceof List<?> m)
			return m.get(0); // violation [javaRelease>=21][minSdk>=35]: Use '.getFirst()' instead of '.get(0)'.
		return null;
	}
}
// === end ===

// === case: pattern_receiver_get_zero_negated_early_return ===
// imports: java.util.List
class InputSpecificApiPatternReceiverGetZeroNegatedEarlyReturnSliceViolation {
	Object first(Object o) {
		if (!(o instanceof List<?> m))
			return null;
		return m.get(0); // violation [javaRelease>=21][minSdk>=35]: Use '.getFirst()' instead of '.get(0)'.
	}
}
// === end ===

// === case: pattern_receiver_get_zero_not_reported_after_a_while_loop_with_a_break ===
// imports: java.util.Iterator
// imports: java.util.List
// imports: java.util.Map
class InputSpecificApiPatternReceiverGetZeroNotReportedAfterAWhileLoopWithABreakSliceViolation {
	private final Map<Integer, String> m = Map.of();

	Object first(Iterator<Object> it) {
		var o = it.next();
		while (!(o instanceof List<?> m)) {
			if (!it.hasNext())
				break;
			o = it.next();
		}
		return m.get(0);
	}
}
// === end ===

// === case: pattern_receiver_get_zero_not_reported_after_a_while_loop_with_a_break_of_its_label ===
// imports: java.util.Iterator
// imports: java.util.List
// imports: java.util.Map
class InputSpecificApiPatternReceiverGetZeroNotReportedAfterAWhileLoopWithABreakOfItsLabelSliceViolation {
	private final Map<Integer, String> m = Map.of();

	Object first(Iterator<Object> it) {
		var o = it.next();
		loop: while (!(o instanceof List<?> m)) {
			if (!it.hasNext())
				break loop;
			o = it.next();
		}
		return m.get(0);
	}
}
// === end ===

// === case: pattern_receiver_get_zero_not_reported_after_a_while_whose_body_is_a_break ===
// imports: java.util.List
class InputSpecificApiPatternReceiverGetZeroNotReportedAfterAWhileWhoseBodyIsABreakSliceViolation {
	static final class Box {
		Object get(int i) {
			return null;
		}
	}

	private final Box items = new Box();

	Object first(Object o) {
		while (!(o instanceof List<?> items))
			break;
		return items.get(0);
	}
}
// === end ===

// === case: pattern_receiver_get_zero_not_reported_anonymous_class_field_hides_the_pattern ===
// imports: java.util.List
// imports: java.util.Map
class InputSpecificApiPatternReceiverGetZeroNotReportedAnonymousClassFieldHidesThePatternSliceViolation {
	Object first(Object o) {
		if (o instanceof List<?> m) {
			return new Object() {
				final Map<Integer, String> m = Map.of(0, "a");

				Object first() {
					return m.get(0);
				}
			};
		}
		return null;
	}
}
// === end ===

// === case: pattern_receiver_get_zero_not_reported_capitalized_list_pattern ===
// imports: java.util.List
// imports: java.util.Map
class InputSpecificApiPatternReceiverGetZeroNotReportedCapitalizedListPatternSliceViolation {
	Object first(Object o) {
		if (!(o instanceof Map<?, ?> List))
			return null;
		return List.get(0);
	}

	Object removeFirst(Object o) {
		if (!(o instanceof Map<?, ?> List))
			return null;
		return List.remove(0);
	}

	int size(List<String> list) {
		return list.size();
	}
}
// === end ===

// === case: pattern_receiver_get_zero_not_reported_do_body ===
// imports: java.util.Iterator
// imports: java.util.List
// imports: java.util.Map
class InputSpecificApiPatternReceiverGetZeroNotReportedDoBodySliceViolation {
	private final Map<Integer, String> m = Map.of();

	void first(Iterator<Object> it) {
		var o = it.next();
		do {
			System.out.println(m.get(0));
			o = it.next();
		} while (o instanceof List<?> m && m.isEmpty());
	}
}
// === end ===

// === case: pattern_receiver_get_zero_not_reported_flow_pattern_hides_a_list_field ===
// imports: java.util.List
// imports: java.util.Map
class InputSpecificApiPatternReceiverGetZeroNotReportedFlowPatternHidesAListFieldSliceViolation {
	private List<String> value;

	Object first(Object o) {
		if (!(o instanceof Map<?, ?> value))
			return null;
		return value.get(0);
	}
}
// === end ===

// === case: pattern_receiver_get_zero_not_reported_in_scope_map_pattern ===
// imports: java.util.Map
class InputSpecificApiPatternReceiverGetZeroNotReportedInScopeMapPatternSliceViolation {
	Object first(Object o) {
		if (o instanceof Map<?, ?> m)
			return m.get(0);
		return null;
	}
}
// === end ===

// === case: pattern_receiver_get_zero_not_reported_in_scope_pattern_hides_a_list_field ===
// imports: java.util.List
// imports: java.util.Map
class InputSpecificApiPatternReceiverGetZeroNotReportedInScopePatternHidesAListFieldSliceViolation {
	private List<String> value;

	Object first(Object o) {
		if (o instanceof Map<?, ?> value)
			return value.get(0);
		return null;
	}
}
// === end ===

// === case: pattern_receiver_get_zero_not_reported_negated_early_return ===
// imports: java.util.Map
class InputSpecificApiPatternReceiverGetZeroNotReportedNegatedEarlyReturnSliceViolation {
	Object first(Object o) {
		if (!(o instanceof Map<?, ?> m))
			return null;
		return m.get(0);
	}
}
// === end ===

// === case: pattern_receiver_get_zero_not_reported_record_pattern_component ===
// imports: java.util.Map
class InputSpecificApiPatternReceiverGetZeroNotReportedRecordPatternComponentSliceViolation {
	record Box(Object value) {}

	Object first(Object o) {
		if (o instanceof Box(Map<?, ?> m))
			return m.get(0);
		return null;
	}
}
// === end ===

// === case: pattern_receiver_get_zero_not_reported_switch_case_pattern ===
// imports: java.util.Map
class InputSpecificApiPatternReceiverGetZeroNotReportedSwitchCasePatternSliceViolation {
	Object first(Object o) {
		return switch (o) {
			case Map<?, ?> m -> m.get(0);
			default -> null;
		};
	}
}
// === end ===

// === case: pattern_receiver_get_zero_not_reported_var_component_of_an_inferred_generic_record ===
// imports: java.util.List
class InputSpecificApiPatternReceiverGetZeroNotReportedVarComponentOfAnInferredGenericRecordSliceViolation {
	record Box<T>(List<T> m) {}

	Object first(Box<String> o) {
		if (o instanceof Box(var m))
			return m.get(0);
		return null;
	}
}
// === end ===

// === case: pattern_receiver_get_zero_record_pattern_component ===
// imports: java.util.List
class InputSpecificApiPatternReceiverGetZeroRecordPatternComponentSliceViolation {
	record Box(Object value) {}

	Object first(Object o) {
		if (o instanceof Box(List<?> m))
			return m.get(0); // violation [javaRelease>=21][minSdk>=35]: Use '.getFirst()' instead of '.get(0)'.
		return null;
	}
}
// === end ===

// === case: pattern_receiver_get_zero_reported_field_beside_a_pattern_in_another_method ===
// imports: java.util.List
// imports: java.util.Map
class InputSpecificApiPatternReceiverGetZeroReportedFieldBesideAPatternInAnotherMethodSliceViolation {
	private List<String> value;

	Object first() {
		return value.get(0); // violation [javaRelease>=21][minSdk>=35]: Use '.getFirst()' instead of '.get(0)'.
	}

	Object size(Object o) {
		if (!(o instanceof Map<?, ?> value))
			return null;
		return value.size();
	}
}
// === end ===

// === case: pattern_receiver_get_zero_switch_case_pattern ===
// imports: java.util.List
class InputSpecificApiPatternReceiverGetZeroSwitchCasePatternSliceViolation {
	Object first(Object o) {
		return switch (o) {
			case List<?> m -> m.get(0); // violation [javaRelease>=21][minSdk>=35]: Use '.getFirst()' instead of '.get(0)'.
			default -> null;
		};
	}
}
// === end ===

// === case: pattern_receiver_get_zero_var_component_of_a_parameterized_record ===
// imports: java.util.List
class InputSpecificApiPatternReceiverGetZeroVarComponentOfAParameterizedRecordSliceViolation {
	record Box<T>(List<T> m) {}

	Object first(Box<String> o) {
		if (o instanceof Box<String>(var m))
			return m.get(0); // violation [javaRelease>=21][minSdk>=35]: Use '.getFirst()' instead of '.get(0)'.
		return null;
	}
}
// === end ===

// === case: pattern_receiver_get_zero_var_record_component ===
// imports: java.util.List
class InputSpecificApiPatternReceiverGetZeroVarRecordComponentSliceViolation {
	record Box(List<String> m) {}

	Object first(Object o) {
		if (o instanceof Box(var m))
			return m.get(0); // violation [javaRelease>=21][minSdk>=35]: Use '.getFirst()' instead of '.get(0)'.
		return null;
	}
}
// === end ===

// === case: pattern_receiver_index_of_char_string_pattern ===
class InputSpecificApiPatternReceiverIndexOfCharStringPatternSliceViolation {
	void at(Object o) {
		if (o instanceof String s)
			System.out.println(s.indexOf("a")); // violation: Use 'indexOf('a')' instead of 'indexOf("a")'.
	}
}
// === end ===

// === case: pattern_receiver_index_of_contains_string_pattern ===
// skip-reason: cannot rewrite: unrecognized API pattern
class InputSpecificApiPatternReceiverIndexOfContainsStringPatternSliceViolation {
	void has(Object o) {
		if (o instanceof String s)
			System.out.println(s.indexOf("ab") >= 0); // violation: Use '.contains(...)' instead of '.indexOf(...) >= 0'.
	}
}
// === end ===

// === case: pattern_receiver_index_of_not_reported_string_builder_pattern ===
class InputSpecificApiPatternReceiverIndexOfNotReportedStringBuilderPatternSliceViolation {
	void has(Object o) {
		if (o instanceof StringBuilder sb)
			System.out.println(sb.indexOf("a") >= 0);
	}
}
// === end ===

// === case: pattern_receiver_length_zero_string_builder_pattern ===
class InputSpecificApiPatternReceiverLengthZeroStringBuilderPatternSliceViolation {
	Object empty(Object o) {
		if (o instanceof StringBuilder m)
			return m.length() == 0; // violation [javaRelease>=15][minSdk>=35]: Use '.isEmpty()' instead of '.length() == 0'.
		return null;
	}
}
// === end ===

// === case: pattern_receiver_length_zero_string_pattern ===
class InputSpecificApiPatternReceiverLengthZeroStringPatternSliceViolation {
	Object empty(Object o) {
		if (o instanceof String m)
			return m.length() == 0; // violation: Use '.isEmpty()' instead of '.length() == 0'.
		return null;
	}
}
// === end ===

// === case: pattern_receiver_remove_last_list_pattern ===
// imports: java.util.List
class InputSpecificApiPatternReceiverRemoveLastListPatternSliceViolation {
	Object last(Object o) {
		if (o instanceof List<?> m)
			return m.remove(m.size() - 1); // violation [javaRelease>=21][minSdk>=35]: Use '.removeLast()' instead of '.remove(size() - 1)'.
		return null;
	}
}
// === end ===

// === case: pattern_receiver_remove_zero_list_pattern ===
// imports: java.util.List
class InputSpecificApiPatternReceiverRemoveZeroListPatternSliceViolation {
	Object first(Object o) {
		if (o instanceof List<?> m)
			return m.remove(0); // violation [javaRelease>=21][minSdk>=35]: Use '.removeFirst()' instead of '.remove(0)'.
		return null;
	}
}
// === end ===

// === case: pattern_receiver_remove_zero_not_reported_flow_pattern_hides_a_list_field ===
// imports: java.util.List
// imports: java.util.Map
class InputSpecificApiPatternReceiverRemoveZeroNotReportedFlowPatternHidesAListFieldSliceViolation {
	private List<String> value;

	Object removeFirst(Object o) {
		if (!(o instanceof Map<?, ?> value))
			return null;
		return value.remove(0);
	}
}
// === end ===

// === case: pattern_receiver_remove_zero_not_reported_var_record_component ===
// imports: java.util.List
class InputSpecificApiPatternReceiverRemoveZeroNotReportedVarRecordComponentSliceViolation {
	record Box(List<String> m) {}

	Object first(Object o) {
		if (o instanceof Box(var m))
			return m.remove(0);
		return null;
	}
}
// === end ===

// === case: pattern_receiver_size_zero_list_pattern ===
// imports: java.util.List
class InputSpecificApiPatternReceiverSizeZeroListPatternSliceViolation {
	Object empty(Object o) {
		if (o instanceof List<?> m)
			return m.size() == 0; // violation: Use '.isEmpty()' instead of '.size() == 0'.
		return null;
	}
}
// === end ===

// === case: pattern_receiver_strip_is_empty_not_reported_anonymous_class_field_hides_a_string_pattern ===
class InputSpecificApiPatternReceiverStripIsEmptyNotReportedAnonymousClassFieldHidesAStringPatternSliceViolation {
	static class Doc {
		boolean isEmpty() {
			return true;
		}

		Doc strip() {
			return this;
		}
	}

	Object check(Object o) {
		if (o instanceof String s) {
			return new Object() {
				final Doc s = new Doc();

				boolean blank() {
					return s.strip().isEmpty();
				}

				boolean empty() {
					return s.equals("");
				}
			};
		}
		return null;
	}
}
// === end ===