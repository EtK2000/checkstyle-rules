package com.etk2000.checkstyle.inputs.redundantequalitybranch;

// === case: array_assign_index_target_assign ===
class InputRedundantEqualityArrayAssignIndexTargetAssignSliceViolation {
	void m(int[] arr, int a, int b) {
		if (a == b)
			arr[b = 0] = a;
		else
			arr[b = 0] = b;
	}
}
// === end ===

// === case: array_compound_assign_index_target_assign ===
class InputRedundantEqualityArrayCompoundAssignIndexTargetAssignSliceViolation {
	void m(int[] arr, int a, int b) {
		if (a == b)
			arr[a += 1] = a;
		else
			arr[a += 1] = b;
	}
}
// === end ===

// === case: array_decrement_index_target_assign ===
class InputRedundantEqualityArrayDecrementIndexTargetAssignSliceViolation {
	void m(int[] arr, int a, int b) {
		if (a == b)
			arr[--b] = a;
		else
			arr[--b] = b;
	}
}
// === end ===

// === case: array_element_increment_index_target_assign ===
class InputRedundantEqualityArrayElementIncrementIndexTargetAssignSliceViolation {
	void m(int[] arr, int[] idx, int a, int b) {
		if (a == b)
			arr[idx[0]++] = a;
		else
			arr[idx[0]++] = b;
	}
}
// === end ===

// === case: array_field_increment_index_target_assign ===
class InputRedundantEqualityArrayFieldIncrementIndexTargetAssignSliceViolation {
	int count;

	void m(int[] arr, int b) {
		if (count == b)
			arr[this.count++] = count;
		else
			arr[this.count++] = b;
	}
}
// === end ===

// === case: array_field_increment_other_index_target_assign ===
class InputRedundantEqualityArrayFieldIncrementOtherIndexTargetAssignSliceViolation {
	int i;

	void m(int[] arr, int a, int b) {
		if (a == b) // violation: Use 'b' directly instead of the redundant equality if-else.
			arr[this.i++] = a;
		else
			arr[this.i++] = b;
	}
}
// === end ===

// === case: array_increment_index_target_assign ===
class InputRedundantEqualityArrayIncrementIndexTargetAssignSliceViolation {
	void m(int[] arr, int a, int b) {
		if (a == b)
			arr[a++] = a;
		else
			arr[a++] = b;
	}
}
// === end ===

// === case: array_increment_other_index_target_assign ===
class InputRedundantEqualityArrayIncrementOtherIndexTargetAssignSliceViolation {
	void m(int[] arr, int i, int a, int b) {
		if (a == b) // violation: Use 'b' directly instead of the redundant equality if-else.
			arr[i++] = a;
		else
			arr[i++] = b;
	}
}
// === end ===

// === case: array_target_field_value_assign ===
class InputRedundantEqualityArrayTargetFieldValueAssignSliceViolation {
	int count;

	void m(int[] arr, int i, int b) {
		if (b == count) // violation: Use 'count' directly instead of the redundant equality if-else.
			arr[i] = b;
		else
			arr[i] = count;
	}
}
// === end ===

// === case: call_index_array_value_target_assign ===
// imports: java.util.List
class InputRedundantEqualityCallIndexArrayValueTargetAssignSliceViolation {
	void m(int[] arr, List<String> h, int[] vals, int b) {
		if (b == vals[0])
			arr[h.size()] = b;
		else
			arr[h.size()] = vals[0];
	}
}
// === end ===

// === case: call_index_field_value_target_assign ===
// imports: java.util.List
class InputRedundantEqualityCallIndexFieldValueTargetAssignSliceViolation {
	int count;

	void m(int[] arr, List<String> h, int b) {
		if (b == count)
			arr[h.size()] = b;
		else
			arr[h.size()] = count;
	}
}
// === end ===

// === case: call_index_lambda_parameter_value_target_assign ===
// imports: java.util.List
// imports: java.util.function.IntConsumer
class InputRedundantEqualityCallIndexLambdaParameterValueTargetAssignSliceViolation {
	IntConsumer m(int[] arr, List<String> h, int b) {
		return a -> {
			if (a == b) // violation: Use 'b' directly instead of the redundant equality if-else.
				arr[h.size()] = a;
			else
				arr[h.size()] = b;
		};
	}
}
// === end ===

// === case: call_index_literal_value_target_assign ===
// imports: java.util.List
class InputRedundantEqualityCallIndexLiteralValueTargetAssignSliceViolation {
	void m(int[] arr, List<String> h, int b) {
		if (1 == b) // violation: Use 'b' directly instead of the redundant equality if-else.
			arr[h.size()] = 1;
		else
			arr[h.size()] = b;
	}
}
// === end ===

// === case: call_index_local_value_target_assign ===
// imports: java.util.List
class InputRedundantEqualityCallIndexLocalValueTargetAssignSliceViolation {
	void m(int[] arr, List<String> h, int a, int b) {
		final var c = b + 1;
		if (a == c) // violation: Use 'c' directly instead of the redundant equality if-else.
			arr[h.size()] = a;
		else
			arr[h.size()] = c;
	}
}
// === end ===

// === case: call_index_pattern_value_target_assign ===
// imports: java.util.List
class InputRedundantEqualityCallIndexPatternValueTargetAssignSliceViolation {
	void m(Object o, Integer t, Object[] out, List<String> h) {
		switch (o) {
			case Integer i -> {
				if (i == t) // violation: Use 't' directly instead of the redundant equality if-else.
					out[h.size()] = i;
				else
					out[h.size()] = t;
				out[1] = i;
			}
			default -> out[0] = o;
		}
	}
}
// === end ===

// === case: call_index_qualified_field_value_target_assign ===
// imports: java.util.List
class InputRedundantEqualityCallIndexQualifiedFieldValueTargetAssignSliceViolation {
	static class Box {
		int count;
	}

	void m(int[] arr, List<String> h, Box box, int b) {
		if (b == box.count)
			arr[h.size()] = b;
		else
			arr[h.size()] = box.count;
	}
}
// === end ===

// === case: call_index_record_component_value_target_assign ===
// imports: java.util.List
record InputRedundantEqualityCallIndexRecordComponentValueTargetAssignSliceViolation(int count) {
	void m(int[] arr, List<String> h, int b) {
		if (b == count)
			arr[h.size()] = b;
		else
			arr[h.size()] = count;
	}
}
// === end ===

// === case: new_target_field_value_assign ===
class InputRedundantEqualityNewTargetFieldValueAssignSliceViolation {
	static class Cell {
		int x;
	}

	int count;

	void m(int b) {
		if (b == count)
			new Cell().x = b;
		else
			new Cell().x = count;
	}
}
// === end ===

// === case: paren_new_array_increment_index_target_assign ===
class InputRedundantEqualityParenNewArrayIncrementIndexTargetAssignSliceViolation {
	int count;

	void m(int i, int b) {
		if (b == count) // violation: Use 'count' directly instead of the redundant equality if-else.
			(new int[2])[i++] = b;
		else
			(new int[2])[i++] = count;
	}
}
// === end ===