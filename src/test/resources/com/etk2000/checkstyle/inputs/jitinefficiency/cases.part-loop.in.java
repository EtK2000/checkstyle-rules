package com.etk2000.checkstyle.inputs.jitinefficiency;

// === case: loop_boxed_accumulator_anonymous_class_field_not_reported ===
class InputJitInefficiencyLoopBoxedAccumulatorAnonymousClassFieldNotReportedSliceViolation {
	void m(int n) {
		final var holder = new Object() {
			Integer total = 0;
		};
		var total = 0;
		for (var i = 0; i < n; ++i)
			total += i;
		System.out.println(holder);
		System.out.println(total);
	}
}
// === end ===

// === case: loop_boxed_accumulator_anonymous_class_multi_var_field_not_reported ===
class InputJitInefficiencyLoopBoxedAccumulatorAnonymousClassMultiVarFieldNotReportedSliceViolation {
	void m(int n) {
		final var holder = new Object() {
			Integer count = 0, total = 0;
		};
		var total = 0;
		for (var i = 0; i < n; ++i)
			total += i;
		System.out.println(holder);
		System.out.println(total);
	}
}
// === end ===

// === case: loop_boxed_accumulator_byte ===
// skip-reason: cannot rewrite the boxed accumulator: this shape is not supported
class InputJitInefficiencyLoopBoxedAccumulatorByteSliceViolation {
	void m(int n) {
		Byte total = Byte.valueOf((byte) 0); // violation: Use a primitive type for accumulator 'total' instead of 'Byte' (it is autoboxed on every loop iteration).
		for (var i = 0; i < n; ++i)
			total += 1;
		System.out.println(total);
	}
}
// === end ===

// === case: loop_boxed_accumulator_classic_for ===
// skip-reason: cannot rewrite the boxed accumulator: this shape is not supported
class InputJitInefficiencyLoopBoxedAccumulatorClassicForSliceViolation {
	void m(int n) {
		Double total = 0.0; // violation: Use a primitive type for accumulator 'total' instead of 'Double' (it is autoboxed on every loop iteration).
		for (var i = 0; i < n; ++i)
			total += i;
		System.out.println(total);
	}
}
// === end ===

// === case: loop_boxed_accumulator_div_assign ===
// skip-reason: cannot rewrite the boxed accumulator: this shape is not supported
class InputJitInefficiencyLoopBoxedAccumulatorDivAssignSliceViolation {
	void m() {
		Long n = 1024L; // violation: Use a primitive type for accumulator 'n' instead of 'Long' (it is autoboxed on every loop iteration).
		while (n > 1)
			n /= 2;
		System.out.println(n);
	}
}
// === end ===

// === case: loop_boxed_accumulator_do_while ===
// skip-reason: cannot rewrite the boxed accumulator: this shape is not supported
class InputJitInefficiencyLoopBoxedAccumulatorDoWhileSliceViolation {
	void m() {
		Float fSum = 0f; // violation: Use a primitive type for accumulator 'fSum' instead of 'Float' (it is autoboxed on every loop iteration).
		do fSum += 1f;
		while (fSum < 10f);
		System.out.println(fSum);
	}
}
// === end ===

// === case: loop_boxed_accumulator_for ===
// skip-reason: cannot rewrite the boxed accumulator: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyLoopBoxedAccumulatorForSliceViolation {
	void m(List<Long> nums) {
		Long sum = 0L; // violation: Use a primitive type for accumulator 'sum' instead of 'Long' (it is autoboxed on every loop iteration).
		for (var v : nums)
			sum += v;
		System.out.println(sum);
	}
}
// === end ===

// === case: loop_boxed_accumulator_for_each_variable_not_reported ===
// imports: java.util.List
class InputJitInefficiencyLoopBoxedAccumulatorForEachVariableNotReportedSliceViolation {
	void m(List<Integer> values) {
		for (Integer total : values) {
			total += 1;
			System.out.println(total);
		}
	}
}
// === end ===

// === case: loop_boxed_accumulator_local_class_field_not_reported ===
class InputJitInefficiencyLoopBoxedAccumulatorLocalClassFieldNotReportedSliceViolation {
	void m(int n) {
		class Local {
			Integer total = 0;
		}

		var total = 0;
		for (var i = 0; i < n; ++i)
			total += i;
		System.out.println(new Local());
		System.out.println(total);
	}
}
// === end ===

// === case: loop_boxed_accumulator_minus_assign ===
// skip-reason: cannot rewrite the boxed accumulator: this shape is not supported
class InputJitInefficiencyLoopBoxedAccumulatorMinusAssignSliceViolation {
	void m() {
		Long count = 100L; // violation: Use a primitive type for accumulator 'count' instead of 'Long' (it is autoboxed on every loop iteration).
		for (var i = 0; i < 10; ++i)
			count -= 1;
		System.out.println(count);
	}
}
// === end ===

// === case: loop_boxed_accumulator_mod_assign ===
// skip-reason: cannot rewrite the boxed accumulator: this shape is not supported
class InputJitInefficiencyLoopBoxedAccumulatorModAssignSliceViolation {
	void m() {
		Long m = 1000L; // violation: Use a primitive type for accumulator 'm' instead of 'Long' (it is autoboxed on every loop iteration).
		for (var i = 0; i < 5; ++i)
			m %= 7;
		System.out.println(m);
	}
}
// === end ===

// === case: loop_boxed_accumulator_self_read ===
// skip-reason: cannot rewrite the boxed accumulator: this shape is not supported
class InputJitInefficiencyLoopBoxedAccumulatorSelfReadSliceViolation {
	void m(int n) {
		Integer count = 0; // violation: Use a primitive type for accumulator 'count' instead of 'Integer' (it is autoboxed on every loop iteration).
		for (var i = 0; i < n; ++i)
			count = count + 1;
		System.out.println(count);
	}
}
// === end ===

// === case: loop_boxed_accumulator_short ===
// skip-reason: cannot rewrite the boxed accumulator: this shape is not supported
class InputJitInefficiencyLoopBoxedAccumulatorShortSliceViolation {
	void m(int n) {
		Short total = Short.valueOf((short) 0); // violation: Use a primitive type for accumulator 'total' instead of 'Short' (it is autoboxed on every loop iteration).
		for (var i = 0; i < n; ++i)
			total += 1;
		System.out.println(total);
	}
}
// === end ===

// === case: loop_boxed_accumulator_star_assign ===
// skip-reason: cannot rewrite the boxed accumulator: this shape is not supported
class InputJitInefficiencyLoopBoxedAccumulatorStarAssignSliceViolation {
	void m() {
		Integer prod = 1; // violation: Use a primitive type for accumulator 'prod' instead of 'Integer' (it is autoboxed on every loop iteration).
		while (prod < 1000)
			prod *= 2;
		System.out.println(prod);
	}
}
// === end ===

// === case: loop_boxed_accumulator_while ===
// skip-reason: cannot rewrite the boxed accumulator: this shape is not supported
class InputJitInefficiencyLoopBoxedAccumulatorWhileSliceViolation {
	void m(boolean cond) {
		Integer count = 0; // violation: Use a primitive type for accumulator 'count' instead of 'Integer' (it is autoboxed on every loop iteration).
		while (cond) {
			count += 1;
			cond = count < 10;
		}
		System.out.println(count);
	}
}
// === end ===

// === case: loop_boxed_fqn_constructor ===
class InputJitInefficiencyLoopBoxedFqnConstructorSliceViolation {
	void m() {
		final var x = new java.lang.Integer(42); // violation: Use 'Integer.valueOf(...)' instead of 'new Integer(...)'.
		System.out.println(x);
	}
}
// === end ===

// === case: loop_boxed_fqn_constructor_boolean_true ===
class InputJitInefficiencyLoopBoxedFqnConstructorBooleanTrueSliceViolation {
	void m() {
		final var b = new java.lang.Boolean(true); // violation: Use 'Boolean.valueOf(...)' instead of 'new Boolean(...)'.
		System.out.println(b);
	}
}
// === end ===

// === case: loop_enum_values_do_while ===
// skip-reason: cannot hoist the 'Enum.values()' call out of the loop: this shape is not supported
class InputJitInefficiencyLoopEnumValuesDoWhileSliceViolation {
	enum Color {
		BLUE,
		GREEN,
		RED
	}

	void m() {
		var i = 0;
		do {
			final var arr = Color.values(); // violation: Cache 'Color.values()' in a static final field outside the loop (it allocates a new array on every call).
			i += arr.length;
		}
		while (i < 10);
	}
}
// === end ===

// === case: loop_enum_values_in_for_each ===
// skip-reason: cannot hoist the 'Enum.values()' call out of the loop: this shape is not supported
class InputJitInefficiencyLoopEnumValuesInForEachSliceViolation {
	enum Color {
		BLUE,
		GREEN,
		RED
	}

	void m() {
		for (var i = 0; i < 100; ++i) {
			for (var c : Color.values()) // violation: Cache 'Color.values()' in a static final field outside the loop (it allocates a new array on every call).
				System.out.println(c);
		}
	}
}
// === end ===

// === case: loop_enum_values_in_while ===
// skip-reason: cannot hoist the 'Enum.values()' call out of the loop: this shape is not supported
class InputJitInefficiencyLoopEnumValuesInWhileSliceViolation {
	enum Color {
		BLUE,
		GREEN,
		RED
	}

	void m(boolean cond) {
		while (cond) {
			final var arr = Color.values(); // violation: Cache 'Color.values()' in a static final field outside the loop (it allocates a new array on every call).
			cond = arr.length > 0;
		}
	}
}
// === end ===

// === case: loop_enum_values_second_top_level_type ===
// skip-reason: cannot hoist the 'Enum.values()' call out of the loop: this shape is not supported
class InputJitInefficiencyLoopEnumValuesSecondTopLevelTypeFirstSlice {
}

class InputJitInefficiencyLoopEnumValuesSecondTopLevelTypeSliceViolation {
	enum Color {
		BLUE,
		GREEN,
		RED
	}

	void m() {
		var i = 0;
		do {
			final var arr = Color.values(); // violation: Cache 'Color.values()' in a static final field outside the loop (it allocates a new array on every call).
			i += arr.length;
		}
		while (i < 10);
	}
}
// === end ===

// === case: loop_iterator_while_no_remove ===
// skip-reason: cannot convert the explicit 'Iterator' loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyLoopIteratorWhileNoRemoveSliceViolation {
	void m(List<String> list) {
		final var it = list.iterator();
		while (it.hasNext()) { // violation: Use an enhanced for loop instead of an explicit 'hasNext()'/'next()' loop.
			final var x = it.next();
			System.out.println(x);
		}
	}
}
// === end ===

// === case: loop_map_key_set_get ===
// skip-reason: cannot convert the 'keySet()' + 'get(key)' loop: this shape is not supported
// imports: java.util.Map
class InputJitInefficiencyLoopMapKeySetGetSliceViolation {
	void m(Map<String, Integer> map) {
		for (var key : map.keySet()) { // violation: Iterate '.entrySet()' instead of '.keySet()' + '.get(...)' (avoids a double lookup).
			final var value = map.get(key);
			System.out.println(key + value);
		}
	}
}
// === end ===

// === case: loop_matches_in_do_while ===
// skip-reason: cannot hoist the regex method out of the loop: this shape is not supported
class InputJitInefficiencyLoopMatchesInDoWhileSliceViolation {
	void m(String s) {
		var i = 0;
		do {
			if (s.matches("\\d+")) // violation: Hoist a 'Pattern.compile(...)' outside the loop instead of calling '.matches(...)' (it compiles the regex on every call).
				++i;
		}
		while (i < 5);
	}
}
// === end ===

// === case: loop_regex_in_for_condition ===
// skip-reason: cannot hoist the regex method out of the loop: this shape is not supported
class InputJitInefficiencyLoopRegexInForConditionSliceViolation {
	void m(String s) {
		for (var i = 0; s.matches("\\d+"); ++i) // violation: Hoist a 'Pattern.compile(...)' outside the loop instead of calling '.matches(...)' (it compiles the regex on every call).
			System.out.println(i);
	}
}
// === end ===

// === case: loop_regex_in_for_iterator ===
// skip-reason: cannot hoist the regex method out of the loop: this shape is not supported
class InputJitInefficiencyLoopRegexInForIteratorSliceViolation {
	void m(String s) {
		for (var i = 0; i < 10; s = s.replaceAll("a", "b")) // violation: Hoist a 'Pattern.compile(...)' outside the loop instead of calling '.replaceAll(...)' (it compiles the regex on every call).
			System.out.println(i);
	}
}
// === end ===

// === case: loop_regex_lambda_parameter_receivers ===
// skip-reason: cannot hoist the regex method out of the loop: this shape is not supported
// imports: java.util.List
// imports: java.util.function.Consumer
class InputJitInefficiencyLoopRegexLambdaParameterReceiversSliceViolation {
	void m(List<String> rows, int n) {
		final Consumer<String> printer = text -> {
			for (var i = 0; i < n; ++i)
				System.out.println(text.matches("a+")); // violation: Hoist a 'Pattern.compile(...)' outside the loop instead of calling '.matches(...)' (it compiles the regex on every call).
		};
		rows.forEach(printer);
		rows.forEach(row -> {
			for (var i = 0; i < n; ++i)
				System.out.println(row.matches("a+")); // violation: Hoist a 'Pattern.compile(...)' outside the loop instead of calling '.matches(...)' (it compiles the regex on every call).
		});
	}
}
// === end ===

// === case: loop_regex_local_string_hiding_a_pattern_field ===
// skip-reason: cannot hoist the regex method out of the loop: this shape is not supported
// imports: java.util.regex.Pattern
class InputJitInefficiencyLoopRegexLocalStringHidingAPatternFieldSliceViolation {
	private final Pattern text = Pattern.compile("a+");

	void m(String line, int n) {
		final var text = line.trim();
		for (var i = 0; i < n; ++i)
			System.out.println(text.matches("a+")); // violation: Hoist a 'Pattern.compile(...)' outside the loop instead of calling '.matches(...)' (it compiles the regex on every call).
	}
}
// === end ===

// === case: loop_regex_matches_comma_literal ===
// skip-reason: cannot hoist the regex method out of the loop: this shape is not supported
class InputJitInefficiencyLoopRegexMatchesCommaLiteralSliceViolation {
	void m(String s) {
		for (var i = 0; i < 10; ++i)
			System.out.println(s.matches(",")); // violation: Hoist a 'Pattern.compile(...)' outside the loop instead of calling '.matches(...)' (it compiles the regex on every call).
	}
}
// === end ===

// === case: loop_regex_matches_in_for_each ===
// skip-reason: cannot hoist the regex method out of the loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyLoopRegexMatchesInForEachSliceViolation {
	void m(List<String> lines) {
		for (var line : lines) {
			if (line.matches("\\d+")) // violation: Hoist a 'Pattern.compile(...)' outside the loop instead of calling '.matches(...)' (it compiles the regex on every call).
				System.out.println(line);
		}
	}
}
// === end ===

// === case: loop_regex_not_reported_local_hiding_a_string_field ===
// imports: java.util.List
// imports: java.util.regex.Pattern
class InputJitInefficiencyLoopRegexNotReportedLocalHidingAStringFieldSliceViolation {
	private final String pattern = "a";

	void m(List<String> rows, String separator) {
		final var pattern = Pattern.compile(separator);
		for (var row : rows)
			System.out.println(pattern.split(row).length);
	}
}
// === end ===

// === case: loop_regex_not_reported_pattern_compile_receiver_under_an_unreadable_supertype ===
// imports: com.nonexistent.Base
// imports: java.util.List
// imports: java.util.regex.Pattern
class InputJitInefficiencyLoopRegexNotReportedPatternCompileReceiverUnderAnUnreadableSupertypeSliceViolation extends Base {
	void m(List<String> rows, String separator) {
		final var pattern = Pattern.compile(separator);
		final var copy = pattern;
		final var parenthesized = (Pattern.compile(separator));
		for (var row : rows) {
			System.out.println(pattern.split(row).length);
			System.out.println(copy.split(row).length);
			System.out.println(parenthesized.split(row).length);
		}
	}
}
// === end ===

// === case: loop_regex_pattern_variable_string_receivers ===
// skip-reason: cannot hoist the regex method out of the loop: this shape is not supported
class InputJitInefficiencyLoopRegexPatternVariableStringReceiversSliceViolation {
	record Rule(String label, int count) {}

	void m(Object o, int n) {
		if (o instanceof String text) {
			for (var i = 0; i < n; ++i)
				System.out.println(text.matches("a+")); // violation: Hoist a 'Pattern.compile(...)' outside the loop instead of calling '.matches(...)' (it compiles the regex on every call).
		}
		if (o instanceof Rule(var label, var count)) {
			for (var i = 0; i < count; ++i)
				System.out.println(label.matches("a+")); // violation: Hoist a 'Pattern.compile(...)' outside the loop instead of calling '.matches(...)' (it compiles the regex on every call).
		}
	}
}
// === end ===

// === case: loop_regex_replace_all_comma_literal ===
// skip-reason: cannot hoist the regex method out of the loop: this shape is not supported
class InputJitInefficiencyLoopRegexReplaceAllCommaLiteralSliceViolation {
	void m(String s) {
		for (var i = 0; i < 10; ++i)
			System.out.println(s.replaceAll(",", ";")); // violation: Hoist a 'Pattern.compile(...)' outside the loop instead of calling '.replaceAll(...)' (it compiles the regex on every call).
	}
}
// === end ===

// === case: loop_regex_replace_all_in_for ===
// skip-reason: cannot hoist the regex method out of the loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyLoopRegexReplaceAllInForSliceViolation {
	void m(List<String> lines) {
		for (var i = 0; i < lines.size(); ++i) {
			final var s = lines.get(i);
			final var t = s.replaceAll("foo.*", "bar"); // violation: Hoist a 'Pattern.compile(...)' outside the loop instead of calling '.replaceAll(...)' (it compiles the regex on every call).
			System.out.println(t);
		}
	}
}
// === end ===

// === case: loop_regex_split_concatenated_literal_arg ===
// skip-reason: cannot hoist the regex method out of the loop: this shape is not supported
class InputJitInefficiencyLoopRegexSplitConcatenatedLiteralArgSliceViolation {
	void m(String s) {
		for (var i = 0; i < 10; ++i)
			System.out.println(s.split("\\" + ".").length); // violation: Hoist a 'Pattern.compile(...)' outside the loop instead of calling '.split(...)' (it compiles the regex on every call).
	}
}
// === end ===

// === case: loop_regex_split_constant_arg ===
// skip-reason: cannot hoist the regex method out of the loop: this shape is not supported
class InputJitInefficiencyLoopRegexSplitConstantArgSliceViolation {
	private static final String SEPARATOR = ",";

	void m(String s) {
		for (var i = 0; i < 10; ++i)
			System.out.println(s.split(SEPARATOR).length); // violation: Hoist a 'Pattern.compile(...)' outside the loop instead of calling '.split(...)' (it compiles the regex on every call).
	}
}
// === end ===

// === case: loop_regex_split_empty_literal ===
// skip-reason: cannot hoist the regex method out of the loop: this shape is not supported
class InputJitInefficiencyLoopRegexSplitEmptyLiteralSliceViolation {
	void m(String s) {
		for (var i = 0; i < 10; ++i)
			System.out.println(s.split("").length); // violation: Hoist a 'Pattern.compile(...)' outside the loop instead of calling '.split(...)' (it compiles the regex on every call).
	}
}
// === end ===

// === case: loop_regex_split_escaped_comma ===
// skip-reason: cannot hoist the regex method out of the loop: this shape is not supported
class InputJitInefficiencyLoopRegexSplitEscapedCommaSliceViolation {
	void m(String s) {
		for (var i = 0; i < 10; ++i)
			System.out.println(s.split("\\,").length); // violation: Hoist a 'Pattern.compile(...)' outside the loop instead of calling '.split(...)' (it compiles the regex on every call).
	}
}
// === end ===

// === case: loop_regex_split_escaped_hyphen ===
// skip-reason: cannot hoist the regex method out of the loop: this shape is not supported
class InputJitInefficiencyLoopRegexSplitEscapedHyphenSliceViolation {
	void m(String s) {
		for (var i = 0; i < 10; ++i)
			System.out.println(s.split("\\-").length); // violation: Hoist a 'Pattern.compile(...)' outside the loop instead of calling '.split(...)' (it compiles the regex on every call).
	}
}
// === end ===

// === case: loop_regex_split_escaped_letter ===
// skip-reason: cannot hoist the regex method out of the loop: this shape is not supported
class InputJitInefficiencyLoopRegexSplitEscapedLetterSliceViolation {
	void m(String s) {
		for (var i = 0; i < 10; ++i)
			System.out.println(s.split("\\d").length); // violation: Hoist a 'Pattern.compile(...)' outside the loop instead of calling '.split(...)' (it compiles the regex on every call).
	}
}
// === end ===

// === case: loop_regex_split_escaped_space ===
// skip-reason: cannot hoist the regex method out of the loop: this shape is not supported
class InputJitInefficiencyLoopRegexSplitEscapedSpaceSliceViolation {
	void m(String s) {
		for (var i = 0; i < 10; ++i)
			System.out.println(s.split("\\ ").length); // violation: Hoist a 'Pattern.compile(...)' outside the loop instead of calling '.split(...)' (it compiles the regex on every call).
	}
}
// === end ===

// === case: loop_regex_split_escaped_t_not_tab ===
// skip-reason: cannot hoist the regex method out of the loop: this shape is not supported
class InputJitInefficiencyLoopRegexSplitEscapedTNotTabSliceViolation {
	void m(String s) {
		for (var i = 0; i < 10; ++i)
			System.out.println(s.split("\\t").length); // violation: Hoist a 'Pattern.compile(...)' outside the loop instead of calling '.split(...)' (it compiles the regex on every call).
	}
}
// === end ===

// === case: loop_regex_split_in_do_while ===
// skip-reason: cannot hoist the regex method out of the loop: this shape is not supported
class InputJitInefficiencyLoopRegexSplitInDoWhileSliceViolation {
	void m(String s) {
		var i = 0;
		do {
			System.out.println(s.split("\\s+").length); // violation: Hoist a 'Pattern.compile(...)' outside the loop instead of calling '.split(...)' (it compiles the regex on every call).
			++i;
		}
		while (i < 5);
	}
}
// === end ===

// === case: loop_regex_split_in_for_condition ===
// skip-reason: cannot hoist the regex method out of the loop: this shape is not supported
class InputJitInefficiencyLoopRegexSplitInForConditionSliceViolation {
	void m(String s) {
		for (var i = 0; s.split("\\s+").length > i; ++i) // violation: Hoist a 'Pattern.compile(...)' outside the loop instead of calling '.split(...)' (it compiles the regex on every call).
			System.out.println(i);
	}
}
// === end ===

// === case: loop_regex_split_in_for_each_body ===
// skip-reason: cannot hoist the regex method out of the loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyLoopRegexSplitInForEachBodySliceViolation {
	void m(List<String> lines) {
		for (var line : lines)
			System.out.println(line.split("\\s+").length); // violation: Hoist a 'Pattern.compile(...)' outside the loop instead of calling '.split(...)' (it compiles the regex on every call).
	}
}
// === end ===

// === case: loop_regex_split_in_for_iterator ===
// skip-reason: cannot hoist the regex method out of the loop: this shape is not supported
class InputJitInefficiencyLoopRegexSplitInForIteratorSliceViolation {
	void m(String s) {
		for (var i = 0; i < 10; s = s.split("\\s+")[0]) // violation: Hoist a 'Pattern.compile(...)' outside the loop instead of calling '.split(...)' (it compiles the regex on every call).
			System.out.println(i);
	}
}
// === end ===

// === case: loop_regex_split_in_loop_inside_lambda ===
// skip-reason: cannot hoist the regex method out of the loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyLoopRegexSplitInLoopInsideLambdaSliceViolation {
	void m(List<String> lines) {
		final Runnable r = () -> {
			for (var line : lines)
				System.out.println(line.split("\\s+").length); // violation: Hoist a 'Pattern.compile(...)' outside the loop instead of calling '.split(...)' (it compiles the regex on every call).
		};
		r.run();
	}
}
// === end ===

// === case: loop_regex_split_in_while_fast_path_only_iterator_reported ===
// skip-reason: cannot convert the explicit 'Iterator' loop: this shape is not supported
// imports: java.util.Iterator
class InputJitInefficiencyLoopRegexSplitInWhileFastPathOnlyIteratorReportedSliceViolation {
	void m(Iterator<String> it) {
		while (it.hasNext()) { // violation: Use an enhanced for loop instead of an explicit 'hasNext()'/'next()' loop.
			final var line = it.next();
			final var parts = line.split(",");
			System.out.println(parts.length);
		}
	}
}
// === end ===

// === case: loop_regex_split_in_while_slow_regex ===
// skip-reason: cannot hoist the regex method out of the loop: this shape is not supported
class InputJitInefficiencyLoopRegexSplitInWhileSlowRegexSliceViolation {
	void m(String s, int n) {
		var i = 0;
		while (i < n) {
			System.out.println(s.split("\\s+").length); // violation: Hoist a 'Pattern.compile(...)' outside the loop instead of calling '.split(...)' (it compiles the regex on every call).
			++i;
		}
	}
}
// === end ===

// === case: loop_regex_split_lone_backslash ===
// skip-reason: cannot hoist the regex method out of the loop: this shape is not supported
class InputJitInefficiencyLoopRegexSplitLoneBackslashSliceViolation {
	void m(String s) {
		for (var i = 0; i < 10; ++i)
			System.out.println(s.split("\\").length); // violation: Hoist a 'Pattern.compile(...)' outside the loop instead of calling '.split(...)' (it compiles the regex on every call).
	}
}
// === end ===

// === case: loop_regex_split_metachar_close_brace ===
// skip-reason: cannot hoist the regex method out of the loop: this shape is not supported
class InputJitInefficiencyLoopRegexSplitMetacharCloseBraceSliceViolation {
	void m(String s) {
		for (var i = 0; i < 10; ++i)
			System.out.println(s.split("}").length); // violation: Hoist a 'Pattern.compile(...)' outside the loop instead of calling '.split(...)' (it compiles the regex on every call).
	}
}
// === end ===

// === case: loop_regex_split_metachar_close_bracket ===
// skip-reason: cannot hoist the regex method out of the loop: this shape is not supported
class InputJitInefficiencyLoopRegexSplitMetacharCloseBracketSliceViolation {
	void m(String s) {
		for (var i = 0; i < 10; ++i)
			System.out.println(s.split("]").length); // violation: Hoist a 'Pattern.compile(...)' outside the loop instead of calling '.split(...)' (it compiles the regex on every call).
	}
}
// === end ===

// === case: loop_regex_split_metachar_pipe ===
// skip-reason: cannot hoist the regex method out of the loop: this shape is not supported
class InputJitInefficiencyLoopRegexSplitMetacharPipeSliceViolation {
	void m(String s) {
		for (var i = 0; i < 10; ++i)
			System.out.println(s.split("|").length); // violation: Hoist a 'Pattern.compile(...)' outside the loop instead of calling '.split(...)' (it compiles the regex on every call).
	}
}
// === end ===

// === case: loop_regex_split_method_call_arg ===
// skip-reason: cannot hoist the regex method out of the loop: this shape is not supported
class InputJitInefficiencyLoopRegexSplitMethodCallArgSliceViolation {
	void m(String s, String separator) {
		for (var i = 0; i < 10; ++i)
			System.out.println(s.split(separator.strip()).length); // violation: Hoist a 'Pattern.compile(...)' outside the loop instead of calling '.split(...)' (it compiles the regex on every call).
	}
}
// === end ===

// === case: loop_regex_split_octal_escape_pipe ===
// skip-reason: cannot hoist the regex method out of the loop: this shape is not supported
class InputJitInefficiencyLoopRegexSplitOctalEscapePipeSliceViolation {
	void m(String s) {
		for (var i = 0; i < 10; ++i)
			System.out.println(s.split("\174").length); // violation: Hoist a 'Pattern.compile(...)' outside the loop instead of calling '.split(...)' (it compiles the regex on every call).
	}
}
// === end ===

// === case: loop_regex_split_parenthesized_literal_arg ===
// skip-reason: cannot hoist the regex method out of the loop: this shape is not supported
class InputJitInefficiencyLoopRegexSplitParenthesizedLiteralArgSliceViolation {
	void m(String s) {
		for (var i = 0; i < 10; ++i)
			System.out.println(s.split((",")).length); // violation: Hoist a 'Pattern.compile(...)' outside the loop instead of calling '.split(...)' (it compiles the regex on every call).
	}
}
// === end ===

// === case: loop_regex_split_slow_regex_with_limit ===
// skip-reason: cannot hoist the regex method out of the loop: this shape is not supported
class InputJitInefficiencyLoopRegexSplitSlowRegexWithLimitSliceViolation {
	void m(String s) {
		for (var i = 0; i < 10; ++i)
			System.out.println(s.split("\\s+", 2).length); // violation: Hoist a 'Pattern.compile(...)' outside the loop instead of calling '.split(...)' (it compiles the regex on every call).
	}
}
// === end ===

// === case: loop_regex_split_string_literal_receiver ===
// skip-reason: cannot hoist the regex method out of the loop: this shape is not supported
class InputJitInefficiencyLoopRegexSplitStringLiteralReceiverSliceViolation {
	void m(int n) {
		for (var i = 0; i < n; ++i)
			System.out.println("a b".split("\\s+").length); // violation: Hoist a 'Pattern.compile(...)' outside the loop instead of calling '.split(...)' (it compiles the regex on every call).
	}
}
// === end ===

// === case: loop_regex_split_supplementary_char ===
// skip-reason: cannot hoist the regex method out of the loop: this shape is not supported
class InputJitInefficiencyLoopRegexSplitSupplementaryCharSliceViolation {
	void m(String s) {
		for (var i = 0; i < 10; ++i)
			System.out.println(s.split("𝒜").length); // violation: Hoist a 'Pattern.compile(...)' outside the loop instead of calling '.split(...)' (it compiles the regex on every call).
	}
}
// === end ===

// === case: loop_regex_split_ternary_arg ===
// skip-reason: cannot hoist the regex method out of the loop: this shape is not supported
class InputJitInefficiencyLoopRegexSplitTernaryArgSliceViolation {
	void m(String s, boolean flag) {
		for (var i = 0; i < 10; ++i)
			System.out.println(s.split(flag ? "," : ";").length); // violation: Hoist a 'Pattern.compile(...)' outside the loop instead of calling '.split(...)' (it compiles the regex on every call).
	}
}
// === end ===

// === case: loop_regex_split_text_block_arg ===
// skip-reason: cannot hoist the regex method out of the loop: this shape is not supported
class InputJitInefficiencyLoopRegexSplitTextBlockArgSliceViolation {
	void m(String s) {
		for (var i = 0; i < 10; ++i) {
			final var parts = s.split("""
					,"""); // violation@opener: Hoist a 'Pattern.compile(...)' outside the loop instead of calling '.split(...)' (it compiles the regex on every call).
			System.out.println(parts.length);
		}
	}
}
// === end ===

// === case: loop_regex_split_two_plain_chars ===
// skip-reason: cannot hoist the regex method out of the loop: this shape is not supported
class InputJitInefficiencyLoopRegexSplitTwoPlainCharsSliceViolation {
	void m(String s) {
		for (var i = 0; i < 10; ++i)
			System.out.println(s.split("ab").length); // violation: Hoist a 'Pattern.compile(...)' outside the loop instead of calling '.split(...)' (it compiles the regex on every call).
	}
}
// === end ===

// === case: loop_regex_split_variable_arg ===
// skip-reason: cannot hoist the regex method out of the loop: this shape is not supported
class InputJitInefficiencyLoopRegexSplitVariableArgSliceViolation {
	void m(String s, String separator) {
		for (var i = 0; i < 10; ++i)
			System.out.println(s.split(separator).length); // violation: Hoist a 'Pattern.compile(...)' outside the loop instead of calling '.split(...)' (it compiles the regex on every call).
	}
}
// === end ===

// === case: loop_regex_string_literal_receiver ===
// skip-reason: cannot hoist the regex method out of the loop: this shape is not supported
class InputJitInefficiencyLoopRegexStringLiteralReceiverSliceViolation {
	void m(int n) {
		for (var i = 0; i < n; ++i)
			System.out.println("abc".matches("\\d+")); // violation: Hoist a 'Pattern.compile(...)' outside the loop instead of calling '.matches(...)' (it compiles the regex on every call).
	}
}
// === end ===

// === case: loop_regex_type_variable_receiver ===
// skip-reason: cannot hoist the regex method out of the loop: this shape is not supported
// imports: java.util.List
class InputJitInefficiencyLoopRegexTypeVariableReceiverSliceViolation {
	<T extends String> void m(List<T> rows) {
		for (var row : rows)
			System.out.println(row.split("\\s+").length); // violation: Hoist a 'Pattern.compile(...)' outside the loop instead of calling '.split(...)' (it compiles the regex on every call).
	}
}
// === end ===

// === case: loop_regex_unproven_field_read_receiver ===
// skip-reason: cannot hoist the regex method out of the loop: this shape is not supported
// imports: com.nonexistent.Config
class InputJitInefficiencyLoopRegexUnprovenFieldReadReceiverSliceViolation {
	void m(Config config, int n) {
		final var text = config.label;
		for (var i = 0; i < n; ++i)
			System.out.println(text.matches("a+")); // violation: Hoist a 'Pattern.compile(...)' outside the loop instead of calling '.matches(...)' (it compiles the regex on every call).
	}
}
// === end ===

// === case: loop_regex_unproven_receivers ===
// skip-reason: cannot hoist the regex method out of the loop: this shape is not supported
// imports: com.nonexistent.Rows
// imports: java.util.List
// imports: java.util.Objects
class InputJitInefficiencyLoopRegexUnprovenReceiversSliceViolation {
	void m(String line, List<? extends String> texts, Rows rows, int n) {
		final var text = Objects.requireNonNull(line);
		for (var i = 0; i < n; ++i) {
			System.out.println(text.replaceAll("a+", "b")); // violation: Hoist a 'Pattern.compile(...)' outside the loop instead of calling '.replaceAll(...)' (it compiles the regex on every call).
			System.out.println(text.split("\\s+").length); // violation: Hoist a 'Pattern.compile(...)' outside the loop instead of calling '.split(...)' (it compiles the regex on every call).
		}
		for (var element : texts)
			System.out.println(element.split("\\s+").length); // violation: Hoist a 'Pattern.compile(...)' outside the loop instead of calling '.split(...)' (it compiles the regex on every call).
		for (var row : rows)
			System.out.println(row.split("\\s+").length); // violation: Hoist a 'Pattern.compile(...)' outside the loop instead of calling '.split(...)' (it compiles the regex on every call).
		rows.each(cell -> {
			for (var i = 0; i < n; ++i)
				System.out.println(cell.split("\\s+").length); // violation: Hoist a 'Pattern.compile(...)' outside the loop instead of calling '.split(...)' (it compiles the regex on every call).
		});
	}
}
// === end ===

// === case: loop_regex_unreadable_supertype_other_factory_receiver ===
// skip-reason: cannot hoist the regex method out of the loop: this shape is not supported
// imports: com.nonexistent.Base
// imports: java.nio.file.FileSystems
// imports: java.nio.file.Path
// imports: java.util.List
class InputJitInefficiencyLoopRegexUnreadableSupertypeOtherFactoryReceiverSliceViolation extends Base {
	void m(List<Path> paths) {
		final var matcher = FileSystems.getDefault().getPathMatcher("glob:*.java");
		for (var path : paths)
			System.out.println(matcher.matches(path)); // violation: Hoist a 'Pattern.compile(...)' outside the loop instead of calling '.matches(...)' (it compiles the regex on every call).
	}
}
// === end ===

// === case: loop_regex_unreadable_supertype_pattern_quote_receiver ===
// skip-reason: cannot hoist the regex method out of the loop: this shape is not supported
// imports: com.nonexistent.Base
// imports: java.util.regex.Pattern
class InputJitInefficiencyLoopRegexUnreadableSupertypePatternQuoteReceiverSliceViolation extends Base {
	void m(String label, int n) {
		final var text = Pattern.quote(label);
		for (var i = 0; i < n; ++i)
			System.out.println(text.matches("a+")); // violation: Hoist a 'Pattern.compile(...)' outside the loop instead of calling '.matches(...)' (it compiles the regex on every call).
	}
}
// === end ===

// === case: loop_regex_unresolvable_resource_receiver ===
// skip-reason: cannot hoist the regex method out of the loop: this shape is not supported
class InputJitInefficiencyLoopRegexUnresolvableResourceReceiverSliceViolation {
	void m() throws Exception {
		try (var tokenizer = InputJitInefficiencyTokenizerFactory.make()) {
			for (var i = 0; i < 3; ++i)
				tokenizer.split("\\s+"); // violation: Hoist a 'Pattern.compile(...)' outside the loop instead of calling '.split(...)' (it compiles the regex on every call).
		}
	}
}
// === end ===

// === case: loop_regex_var_string_receivers ===
// skip-reason: cannot hoist the regex method out of the loop: this shape is not supported
class InputJitInefficiencyLoopRegexVarStringReceiversSliceViolation {
	String label() {
		return "a";
	}

	void m(String line, int n) {
		final var concatenated = line + n;
		final var converted = String.valueOf(n);
		final var literal = "a b";
		final var returned = label();
		final var trimmed = line.trim();
		final var copy = trimmed;
		for (var i = 0; i < n; ++i) {
			System.out.println(concatenated.matches("a+")); // violation: Hoist a 'Pattern.compile(...)' outside the loop instead of calling '.matches(...)' (it compiles the regex on every call).
			System.out.println(converted.replaceAll("a+", "b")); // violation: Hoist a 'Pattern.compile(...)' outside the loop instead of calling '.replaceAll(...)' (it compiles the regex on every call).
			System.out.println(literal.split("\\s+").length); // violation: Hoist a 'Pattern.compile(...)' outside the loop instead of calling '.split(...)' (it compiles the regex on every call).
			System.out.println(returned.matches("a+")); // violation: Hoist a 'Pattern.compile(...)' outside the loop instead of calling '.matches(...)' (it compiles the regex on every call).
			System.out.println(trimmed.matches("a+")); // violation: Hoist a 'Pattern.compile(...)' outside the loop instead of calling '.matches(...)' (it compiles the regex on every call).
			System.out.println(copy.matches("a+")); // violation: Hoist a 'Pattern.compile(...)' outside the loop instead of calling '.matches(...)' (it compiles the regex on every call).
		}
	}
}
// === end ===

// === case: loop_split_in_classic_for ===
// skip-reason: cannot hoist the regex method out of the loop: this shape is not supported
class InputJitInefficiencyLoopSplitInClassicForSliceViolation {
	void m(String s) {
		for (var i = 0; i < 10; ++i) {
			final var parts = s.split("\\s+"); // violation: Hoist a 'Pattern.compile(...)' outside the loop instead of calling '.split(...)' (it compiles the regex on every call).
			System.out.println(parts.length);
		}
	}
}
// === end ===

// === case: loop_string_concat_in_classic_for ===
class InputJitInefficiencyLoopStringConcatInClassicForSliceViolation {
	void m(int n) {
		String result = "";
		for (var i = 0; i < n; ++i)
			result += i; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		System.out.println(result);
	}
}
// === end ===

// === case: loop_string_concat_in_do_while ===
class InputJitInefficiencyLoopStringConcatInDoWhileSliceViolation {
	void m() {
		String s = "";
		do s += "x"; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		while (s.length() < 5);
		System.out.println(s);
	}
}
// === end ===

// === case: loop_string_concat_in_for_each ===
// imports: java.util.List
class InputJitInefficiencyLoopStringConcatInForEachSliceViolation {
	void m(List<String> list) {
		String result = "";
		for (var x : list)
			result += x; // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
		System.out.println(result);
	}
}
// === end ===

// === case: loop_string_concat_in_while ===
class InputJitInefficiencyLoopStringConcatInWhileSliceViolation {
	void m(boolean cond) {
		String result = "";
		while (cond) {
			result += getNext(); // violation: Use a 'StringBuilder' instead of string concatenation inside a loop (it allocates a new String on every iteration).
			cond = result.length() < 5;
		}
		System.out.println(result);
	}

	private String getNext() {
		return "x";
	}
}
// === end ===