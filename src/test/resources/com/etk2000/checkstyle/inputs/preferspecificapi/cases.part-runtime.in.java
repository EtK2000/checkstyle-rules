package com.etk2000.checkstyle.inputs.preferspecificapi;

// === case: runtime_as_list_concat_operand ===
// imports: java.util.Arrays
class InputSpecificApiRuntimeAsListConcatOperandSliceViolation {
	void m() {
		final var text = "n: " + Arrays.asList("a", "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}
}
// === end ===

// === case: runtime_as_list_copy_into_anonymous_subclass_not_reported ===
// imports: java.util.ArrayList
// imports: java.util.Arrays
class InputSpecificApiRuntimeAsListCopyIntoAnonymousSubclassNotReportedSliceViolation {
	void m() {
		final var copy = new ArrayList<>(Arrays.asList("a", "b")) {
			@Override
			public String toString() {
				return "copy";
			}
		};
	}
}
// === end ===

// === case: runtime_as_list_copy_into_jdk_collections ===
// imports: java.util.ArrayDeque
// imports: java.util.ArrayList
// imports: java.util.Arrays
// imports: java.util.HashSet
// imports: java.util.LinkedHashSet
// imports: java.util.LinkedList
// imports: java.util.TreeSet
class InputSpecificApiRuntimeAsListCopyIntoJdkCollectionsSliceViolation {
	void arrayDeque() {
		final var copy = new ArrayDeque<>(Arrays.asList("a", "b")); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}

	void arrayList() {
		final var copy = new ArrayList<>(Arrays.asList("a", "b")); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}

	void hashSet() {
		final var copy = new HashSet<>(Arrays.asList("a", "b")); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}

	void linkedHashSet() {
		final var copy = new LinkedHashSet<>(Arrays.asList("a", "b")); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}

	void linkedList() {
		final var copy = new LinkedList<>(Arrays.asList("a", "b")); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}

	void treeSet() {
		final var copy = new TreeSet<>(Arrays.asList("a", "b")); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}
}
// === end ===

// === case: runtime_as_list_copy_into_nested_array_list_not_reported ===
// imports: java.util.ArrayList
// imports: java.util.Arrays
// imports: java.util.List
class InputSpecificApiRuntimeAsListCopyIntoNestedArrayListNotReportedSliceViolation {
	record ArrayList<E>(List<E> source) {}

	void m() {
		final var copy = new ArrayList<>(Arrays.asList("a", "b"));
	}
}
// === end ===

// === case: runtime_as_list_copy_into_on_demand_imported_class_not_reported ===
// imports: java.util.*
class InputSpecificApiRuntimeAsListCopyIntoOnDemandImportedClassNotReportedSliceViolation {
	void m() {
		final var copy = new ArrayList<>(Arrays.asList("a", "b"));
	}
}
// === end ===

// === case: runtime_as_list_discarded_statement ===
// imports: java.util.Arrays
class InputSpecificApiRuntimeAsListDiscardedStatementSliceViolation {
	void m() {
		Arrays.asList("a", "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}
}
// === end ===

// === case: runtime_as_list_element_comment_kept ===
// imports: java.util.Arrays
class InputSpecificApiRuntimeAsListElementCommentKeptSliceViolation {
	void m() {
		System.out.println(Arrays.asList("a" /* note */, "b").size()); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}
}
// === end ===

// === case: runtime_as_list_empty_for_each ===
// imports: java.util.Arrays
class InputSpecificApiRuntimeAsListEmptyForEachSliceViolation {
	void m() {
		for (var name : Arrays.asList()) // violation [javaRelease>=9][minSdk>=30]: Use 'List.of()' instead of 'Arrays.asList()'.
			System.out.println(name);
	}
}
// === end ===

// === case: runtime_as_list_empty_hazards_not_reported ===
// imports: java.util.Arrays
class InputSpecificApiRuntimeAsListEmptyHazardsNotReportedSliceViolation {
	boolean identity(Object other) {
		final var none = Arrays.asList();
		return none == other;
	}

	void sorted() {
		final var none = Arrays.asList();
		none.sort(null);
	}
}
// === end ===

// === case: runtime_as_list_for_each_iterable ===
// imports: java.util.Arrays
class InputSpecificApiRuntimeAsListForEachIterableSliceViolation {
	void m() {
		for (var name : Arrays.asList("a", "b")) // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
			System.out.println(name);
	}
}
// === end ===

// === case: runtime_as_list_fresh_parenthesized_reference_array_warns ===
// imports: java.util.Arrays
class InputSpecificApiRuntimeAsListFreshParenthesizedReferenceArraySliceViolation {
	void m() {
		final var list = Arrays.asList((new String[]{"a", "b", "c"})); // violation (warning) [javaRelease>=9][minSdk>=30]: Consider using 'List.of(...)' instead of 'Arrays.asList(...)'.
	}
}
// === end ===

// === case: runtime_as_list_fresh_primitive_array_of_three ===
// imports: java.util.Arrays
class InputSpecificApiRuntimeAsListFreshPrimitiveArrayOfThreeSliceViolation {
	void m() {
		final var one = Arrays.asList(new int[]{1, 2, 3}); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}
}
// === end ===

// === case: runtime_as_list_fresh_primitive_arrays ===
// imports: java.util.Arrays
class InputSpecificApiRuntimeAsListFreshPrimitiveArraysSliceViolation {
	void initialized() {
		final var one = Arrays.asList(new int[]{1, 2}); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}

	void sized() {
		final var one = Arrays.asList(new int[3]); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}
}
// === end ===

// === case: runtime_as_list_fresh_reference_array_of_three_warns ===
// imports: java.util.Arrays
class InputSpecificApiRuntimeAsListFreshReferenceArrayOfThreeSliceViolation {
	void m() {
		final var one = Arrays.asList(new int[][]{{1}, {2}, {3}}); // violation (warning) [javaRelease>=9][minSdk>=30]: Consider using 'List.of(...)' instead of 'Arrays.asList(...)'.
	}
}
// === end ===

// === case: runtime_as_list_fresh_reference_array_of_two ===
// imports: java.util.Arrays
class InputSpecificApiRuntimeAsListFreshReferenceArrayOfTwoSliceViolation {
	void m() {
		final var one = Arrays.asList(new int[][]{{1}, {2}}); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}
}
// === end ===

// === case: runtime_as_list_lambda_parameter_named_like_an_enum_constant_not_reported ===
// package: com.etk2000.checkstyle.inputs.preferspecificapi
// imports: static com.etk2000.checkstyle.inputs.preferspecificapi.InputSpecificApiRuntimeAsListLambdaParameterNamedLikeAnEnumConstantNotReportedSliceViolation.Mode.*
// imports: java.util.Arrays
// imports: java.util.function.Consumer
class InputSpecificApiRuntimeAsListLambdaParameterNamedLikeAnEnumConstantNotReportedSliceViolation {
	enum Mode {
		A
	}

	Consumer<String> m() {
		return A -> System.out.println(Arrays.asList(A, "b").size());
	}
}
// === end ===

// === case: runtime_as_list_local_escapes_not_reported ===
// imports: java.util.Arrays
// imports: java.util.List
// imports: java.util.function.IntSupplier
class InputSpecificApiRuntimeAsListLocalEscapesNotReportedSliceViolation {
	List<String> kept;

	void aliased() {
		final var names = Arrays.asList("a");
		final var other = names;
	}

	void fieldAssigned() {
		final var names = Arrays.asList("a");
		kept = names;
	}

	boolean identity(Object other) {
		final var names = Arrays.asList("a");
		return names == other;
	}

	void methodReference() {
		final var names = Arrays.asList("a");
		final IntSupplier size = names::size;
	}

	void passed() {
		final var names = Arrays.asList("a");
		use(names);
	}

	List<String> returned() {
		final var names = Arrays.asList("a");
		return names;
	}

	void synchronizedOn() {
		final var names = Arrays.asList("a");
		synchronized (names) {
			System.out.println("locked");
		}
	}

	void unsafeInLambda() {
		final var names = Arrays.asList("a");
		final Runnable reset = () -> names.set(0, "c");
	}
}
// === end ===

// === case: runtime_as_list_local_in_compact_constructor ===
// imports: java.util.Arrays
record InputSpecificApiRuntimeAsListLocalInCompactConstructorSliceViolation(String value) {
	InputSpecificApiRuntimeAsListLocalInCompactConstructorSliceViolation {
		final var names = Arrays.asList("a", "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
		System.out.println(names.size());
	}
}
// === end ===

// === case: runtime_as_list_local_in_constructor_and_initializer ===
// imports: java.util.Arrays
class InputSpecificApiRuntimeAsListLocalInConstructorAndInitializerSliceViolation {
	{
		final var names = Arrays.asList("a", "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
		System.out.println(names.size());
	}

	InputSpecificApiRuntimeAsListLocalInConstructorAndInitializerSliceViolation() {
		final var names = Arrays.asList("c", "d"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
		System.out.println(names.size());
	}
}
// === end ===

// === case: runtime_as_list_local_in_lambda_and_anonymous_class ===
// imports: java.util.Arrays
class InputSpecificApiRuntimeAsListLocalInLambdaAndAnonymousClassSliceViolation {
	Object anonymous() {
		return new Object() {
			@Override
			public String toString() {
				final var names = Arrays.asList("a", "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
				return "n: " + names.size();
			}
		};
	}

	Runnable lambda() {
		return () -> {
			final var names = Arrays.asList("a", "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
			System.out.println(names.size());
		};
	}
}
// === end ===

// === case: runtime_as_list_local_mutated_not_reported ===
// imports: java.util.Arrays
// imports: java.util.List
class InputSpecificApiRuntimeAsListLocalMutatedNotReportedSliceViolation {
	void add() {
		final var names = Arrays.asList("a");
		names.add("b");
	}

	void addAll() {
		final var names = Arrays.asList("a");
		names.addAll(List.of("b"));
	}

	void clear() {
		final var names = Arrays.asList("a");
		names.clear();
	}

	void remove() {
		final var names = Arrays.asList("a");
		names.remove("b");
	}

	void removeAll() {
		final var names = Arrays.asList("a");
		names.removeAll(List.of("b"));
	}

	void removeIf() {
		final var names = Arrays.asList("a");
		names.removeIf(String::isEmpty);
	}

	void replaceAll() {
		final var names = Arrays.asList("a");
		names.replaceAll(String::trim);
	}

	void retainAll() {
		final var names = Arrays.asList("a");
		names.retainAll(List.of("a"));
	}

	void set() {
		final var names = Arrays.asList("a");
		names.set(0, "c");
	}

	void sort() {
		final var names = Arrays.asList("b", "a");
		names.sort(null);
	}
}
// === end ===

// === case: runtime_as_list_local_name_not_read ===
// imports: java.util.ArrayList
// imports: java.util.Arrays
// imports: java.util.List
// imports: java.util.function.Supplier
class InputSpecificApiRuntimeAsListLocalNameNotReadSliceViolation {
	static class Holder {
		final List<String> items = new ArrayList<>();

		List<String> items() {
			return items;
		}
	}

	List<String> items() {
		return new ArrayList<>();
	}

	void m(Holder holder) {
		final var items = Arrays.asList("a", "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
		holder.items.clear();
		items().clear();
		final Supplier<List<String>> getter = holder::items;
		System.out.println(items.size());
	}
}
// === end ===

// === case: runtime_as_list_local_null_query_not_reported ===
// imports: java.util.Arrays
// imports: java.util.List
class InputSpecificApiRuntimeAsListLocalNullQueryNotReportedSliceViolation {
	boolean containsAll(List<String> other) {
		final var names = Arrays.asList("a");
		return names.containsAll(other);
	}

	boolean containsNull() {
		final var names = Arrays.asList("a");
		return names.contains(null);
	}

	boolean containsParameter(String s) {
		final var names = Arrays.asList("a");
		return names.contains(s);
	}

	int indexOfNull() {
		final var names = Arrays.asList("a");
		return names.indexOf(null);
	}

	int indexOfParameter(String s) {
		final var names = Arrays.asList("a");
		return names.indexOf(s);
	}

	int lastIndexOfParameter(String s) {
		final var names = Arrays.asList("a");
		return names.lastIndexOf(s);
	}
}
// === end ===

// === case: runtime_as_list_local_read_get_zero ===
// imports: java.util.Arrays
class InputSpecificApiRuntimeAsListLocalReadGetZeroSliceViolation {
	void m() {
		final var names = Arrays.asList("a", "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
		System.out.println(names.get(0)); // violation [javaRelease>=21][minSdk>=35]: Use '.getFirst()' instead of '.get(0)'.
	}
}
// === end ===

// === case: runtime_as_list_local_read_in_switch_rule ===
// imports: java.util.Arrays
class InputSpecificApiRuntimeAsListLocalReadInSwitchRuleSliceViolation {
	void m(int code) {
		final var names = Arrays.asList("a", "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
		switch (code) {
			case 1 -> System.out.println(names.size());
			default -> System.out.println(names.isEmpty());
		}
	}
}
// === end ===

// === case: runtime_as_list_local_reads ===
// imports: java.util.Arrays
// imports: java.util.List
class InputSpecificApiRuntimeAsListLocalReadsSliceViolation {
	void readContains() {
		final var names = Arrays.asList("a", "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
		System.out.println(names.contains("zz"));
	}

	void readEquals() {
		final var names = Arrays.asList("a", "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
		System.out.println(names.equals(List.of("a")));
	}

	void readForEachLoop() {
		final var names = Arrays.asList("a", "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
		for (var name : names)
			System.out.println(name);
	}

	void readForEachMethod() {
		final var names = Arrays.asList("a", "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
		names.forEach(System.out::println);
	}

	void readGet() {
		final var names = Arrays.asList("a", "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
		System.out.println(names.get(1));
	}

	void readGetFirst() {
		final var names = Arrays.asList("a", "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
		System.out.println(names.getFirst());
	}

	void readGetLast() {
		final var names = Arrays.asList("a", "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
		System.out.println(names.getLast());
	}

	void readHashCode() {
		final var names = Arrays.asList("a", "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
		System.out.println(names.hashCode());
	}

	void readIndexOf() {
		final var names = Arrays.asList("a", "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
		System.out.println(names.indexOf("zz"));
	}

	void readIsEmpty() {
		final var names = Arrays.asList("a", "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
		System.out.println(names.isEmpty());
	}

	void readLastIndexOf() {
		final var names = Arrays.asList("a", "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
		System.out.println(names.lastIndexOf("zz"));
	}

	void readSize() {
		final var names = Arrays.asList("a", "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
		System.out.println(names.size());
	}

	void readStream() {
		final var names = Arrays.asList("a", "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
		System.out.println(names.stream().findAny());
	}

	void readToArray() {
		final var names = Arrays.asList("a", "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
		System.out.println(names.toArray(String[]::new).length);
	}

	void readToString() {
		final var names = Arrays.asList("a", "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
		final var text = names.toString();
	}
}
// === end ===

// === case: runtime_as_list_local_reassigned_not_reported ===
// imports: java.util.Arrays
// imports: java.util.List
class InputSpecificApiRuntimeAsListLocalReassignedNotReportedSliceViolation {
	void m() {
		var names = Arrays.asList("a");
		names = List.of("b");
	}
}
// === end ===

// === case: runtime_as_list_local_safe_in_lambda ===
// imports: java.util.Arrays
class InputSpecificApiRuntimeAsListLocalSafeInLambdaSliceViolation {
	void m() {
		final var names = Arrays.asList("a", "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
		final Runnable printer = () -> System.out.println(names.size());
	}
}
// === end ===

// === case: runtime_as_list_local_shadowed_by_local_record ===
// imports: java.util.Arrays
// imports: java.util.List
class InputSpecificApiRuntimeAsListLocalShadowedByLocalRecordSliceViolation {
	void m() {
		final var names = Arrays.asList("a", "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
		record Holder(List<String> names) {
			void reset() {
				names.clear();
			}
		}

		System.out.println(names.size());
	}
}
// === end ===

// === case: runtime_as_list_local_shadowed_by_nested_field ===
// imports: java.util.ArrayList
// imports: java.util.Arrays
// imports: java.util.List
class InputSpecificApiRuntimeAsListLocalShadowedByNestedFieldSliceViolation {
	Object m() {
		final var names = Arrays.asList("a", "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
		System.out.println(names.size());
		return new Object() {
			final List<String> names = new ArrayList<>();

			@Override
			public String toString() {
				names.clear();
				return "cleared";
			}
		};
	}
}
// === end ===

// === case: runtime_as_list_ten_and_eleven_elements ===
// imports: java.util.Arrays
class InputSpecificApiRuntimeAsListTenAndElevenElementsSliceViolation {
	void eleven() {
		final var list = Arrays.asList("a", "b", "c", "d", "e", "f", "g", "h", "i", "j", "k"); // violation (warning) [javaRelease>=9][minSdk>=30]: Consider using 'List.of(...)' instead of 'Arrays.asList(...)'.
	}

	void ten() {
		final var list = Arrays.asList("a", "b", "c", "d", "e", "f", "g", "h", "i", "j"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}
}
// === end ===

// === case: runtime_unmodifiable_as_list_fresh_primitive_array_of_three ===
// imports: java.util.Arrays
// imports: java.util.Collections
class InputSpecificApiRuntimeUnmodifiableAsListFreshPrimitiveArrayOfThreeSliceViolation {
	void m() {
		final var list = Collections.unmodifiableList(Arrays.asList(new int[]{1, 2, 3})); // violation [javaRelease>=10][minSdk>=31]: Use 'List.of(...)' instead of 'Collections.unmodifiableList(...)'.
	}
}
// === end ===

// === case: runtime_unmodifiable_as_list_ten_and_eleven_elements ===
// imports: java.util.Arrays
// imports: java.util.Collections
class InputSpecificApiRuntimeUnmodifiableAsListTenAndElevenElementsSliceViolation {
	void eleven() {
		final var list = Collections.unmodifiableList(Arrays.asList("a", "b", "c", "d", "e", "f", "g", "h", "i", "j", "k")); // violation (warning) [javaRelease>=10][minSdk>=31]: Consider using 'List.of(...)' instead of 'Collections.unmodifiableList(...)'.
	}

	void ten() {
		final var list = Collections.unmodifiableList(Arrays.asList("a", "b", "c", "d", "e", "f", "g", "h", "i", "j")); // violation [javaRelease>=10][minSdk>=31]: Use 'List.of(...)' instead of 'Collections.unmodifiableList(...)'.
	}
}
// === end ===