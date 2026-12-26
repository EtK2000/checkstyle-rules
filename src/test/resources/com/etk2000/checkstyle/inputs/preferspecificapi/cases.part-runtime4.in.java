package com.etk2000.checkstyle.inputs.preferspecificapi;

// === case: runtime_as_list_concat_of_two_calls ===
// imports: java.util.Arrays
class InputSpecificApiRuntimeAsListConcatOfTwoCallsSliceViolation {
	void m(String s) {
		System.out.println("x" + Arrays.asList("a") + Arrays.asList(s)); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}
}
// === end ===

// === case: runtime_as_list_local_compound_assigned_not_reported ===
// imports: java.util.Arrays
class InputSpecificApiRuntimeAsListLocalCompoundAssignedNotReportedSliceViolation {
	void m() {
		var text = "a";
		text += "b";
		System.out.println(Arrays.asList(text, "c").size());
	}
}
// === end ===

// === case: runtime_as_list_local_inherited_field_not_reported ===
// imports: java.io.FilterInputStream
// imports: java.io.InputStream
// imports: java.util.Arrays
class InputSpecificApiRuntimeAsListLocalInheritedFieldNotReportedSliceViolation {
	void m(InputStream stream) {
		final var in = "x";
		final var wrapped = new FilterInputStream(stream) {
			@Override
			public int read() {
				System.out.println(Arrays.asList(in, "b").size());
				return 0;
			}
		};
	}
}
// === end ===

// === case: runtime_as_list_local_mutated_in_class_bodies_not_reported ===
// imports: java.util.Arrays
class InputSpecificApiRuntimeAsListLocalMutatedInClassBodiesNotReportedSliceViolation {
	Object anonymousClass() {
		final var names = Arrays.asList("a", "b");
		return new Object() {
			@Override
			public String toString() {
				names.set(0, "c");
				return "";
			}
		};
	}

	void localClass() {
		final var names = Arrays.asList("a", "b");
		class Printer {
			void print() {
				names.set(0, "c");
			}
		}
	}
}
// === end ===

// === case: runtime_as_list_local_read_by_another_initializer ===
// imports: java.util.Arrays
class InputSpecificApiRuntimeAsListLocalReadByAnotherInitializerSliceViolation {
	void m() {
		final var local = "x";
		final var copy = local;
		System.out.println(copy);
		final var one = Arrays.asList(local, "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}
}
// === end ===

// === case: runtime_as_list_local_read_in_class_bodies ===
// imports: java.util.Arrays
class InputSpecificApiRuntimeAsListLocalReadInClassBodiesSliceViolation {
	Object anonymousClass() {
		final var names = Arrays.asList("a", "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
		return new Object() {
			@Override
			public String toString() {
				return "n: " + names.size();
			}
		};
	}

	void localClass() {
		final var names = Arrays.asList("a", "b"); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
		class Printer {
			void print() {
				System.out.println(names.size());
			}
		}
	}
}
// === end ===

// === case: runtime_as_list_name_a_pattern_binds_elsewhere_not_reported ===
// imports: java.util.Arrays
class InputSpecificApiRuntimeAsListNameAPatternBindsElsewhereNotReportedSliceViolation {
	void m(Object o) {
		if (o instanceof Integer text)
			System.out.println(text);
		final var text = "x";
		System.out.println(Arrays.asList(text, "b").size());
	}
}
// === end ===

// === case: runtime_collect_boxed_and_filtered_streams ===
// imports: java.util.stream.Collectors
// imports: java.util.stream.DoubleStream
// imports: java.util.stream.LongStream
// imports: java.util.stream.Stream
class InputSpecificApiRuntimeCollectBoxedAndFilteredStreamsSliceViolation {
	void doubles() {
		final var kept = DoubleStream.of(1.5).boxed().collect(Collectors.toUnmodifiableList()); // violation [javaRelease>=16][minSdk>=34]: Use '.toList()' instead of '.collect(Collectors.toUnmodifiableList())'.
	}

	void filterLambda() {
		final var kept = Stream.of("a", "b").filter(s -> !s.isEmpty()).collect(Collectors.toUnmodifiableList()); // violation [javaRelease>=16][minSdk>=34]: Use '.toList()' instead of '.collect(Collectors.toUnmodifiableList())'.
	}

	void longs() {
		final var kept = LongStream.range(0, 3).boxed().collect(Collectors.toUnmodifiableList()); // violation [javaRelease>=16][minSdk>=34]: Use '.toList()' instead of '.collect(Collectors.toUnmodifiableList())'.
	}
}
// === end ===

// === case: runtime_collect_unproven_stream_element_not_reported ===
// imports: java.util.stream.Collectors
// imports: java.util.stream.Stream
class InputSpecificApiRuntimeCollectUnprovenStreamElementNotReportedSliceViolation {
	void m(String s) {
		final var kept = Stream.of("a", s).collect(Collectors.toUnmodifiableList());
	}
}
// === end ===

// === case: runtime_enum_constant_read_inside_and_outside_its_enum ===
// imports: java.util.Arrays
class InputSpecificApiRuntimeEnumConstantReadInsideAndOutsideItsEnumSliceViolation {
	enum Mode {
		A,
		B;

		static int count() {
			return Arrays.asList(A, B).size();
		}

		static int qualified() {
			return Arrays.asList(Mode.A, Mode.B).size();
		}

		private final int peers;

		Mode() {
			peers = count();
		}

		void bareConstant() {
			final var one = Arrays.asList(A, "b");
		}
	}

	int outside() {
		return Arrays.asList(Mode.A, Mode.B).size(); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}
}
// === end ===

// === case: runtime_get_caught_apart_from_array_index_not_reported ===
// imports: java.util.Arrays
class InputSpecificApiRuntimeGetCaughtApartFromArrayIndexNotReportedSliceViolation {
	void arrayIndexBeforeIndex() {
		try {
			final var names = Arrays.asList("a", "b");
			System.out.println(names.get(5));
		}
		catch (ArrayIndexOutOfBoundsException e) {
			System.out.println("array");
		}
		catch (IndexOutOfBoundsException e) {
			System.out.println("index");
		}
	}

	void arrayIndexOnly() {
		try {
			System.out.println(Arrays.asList("a", "b").get(5));
		}
		catch (ArrayIndexOutOfBoundsException e) {
			System.out.println("array");
		}
	}
}
// === end ===

// === case: runtime_get_caught_as_index_out_of_bounds ===
// imports: java.util.Arrays
class InputSpecificApiRuntimeGetCaughtAsIndexOutOfBoundsSliceViolation {
	void m() {
		try {
			System.out.println(Arrays.asList("a", "b").get(5)); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
		}
		catch (IndexOutOfBoundsException e) {
			System.out.println("index");
		}
	}
}
// === end ===

// === case: runtime_junit_other_spellings ===
// imports: static org.junit.Assert.assertEquals
// imports: org.junit.jupiter.api.Assertions
// imports: java.util.Arrays
// imports: java.util.List
class InputSpecificApiRuntimeJunitOtherSpellingsSliceViolation {
	void junit4StaticImport(List<String> names) {
		assertEquals(Arrays.asList("a", "b"), names); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}

	void jupiterQualified(List<String> names) {
		Assertions.assertEquals(Arrays.asList("a", "b"), names); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}
}
// === end ===

// === case: runtime_map_locals_read ===
// imports: java.util.Collections
// imports: java.util.Map
class InputSpecificApiRuntimeMapLocalsReadSliceViolation {
	void emptyContainsKey() {
		final Map<String, String> none = Collections.emptyMap(); // violation [javaRelease>=9][minSdk>=30]: Use 'Map.of()' instead of 'Collections.emptyMap()'.
		System.out.println(none.containsKey("k"));
	}

	void singletonGet() {
		final Map<String, String> one = Collections.singletonMap("k", "v"); // violation [javaRelease>=9][minSdk>=30]: Use 'Map.of(...)' instead of 'Collections.singletonMap(...)'.
		System.out.println(one.get("k"));
	}
}
// === end ===

// === case: runtime_record_pattern_components_not_reported ===
// imports: java.util.Arrays
// imports: java.util.Collections
class InputSpecificApiRuntimeRecordPatternComponentsNotReportedSliceViolation {
	record Box(String value) {}

	record Pair(Box first, Object second) {}

	void explicitType(Object o) {
		if (o instanceof Box(String value))
			System.out.println(Arrays.asList("label", value).size());
	}

	void nested(Object o) {
		if (o instanceof Pair(Box(var v), var w))
			System.out.println(Arrays.asList(v, w).size());
	}

	int switchCase(Object o) {
		return switch (o) {
			case Box(var v) -> Collections.singletonList(v).size();
			default -> 0;
		};
	}

	void varComponent(Object o) {
		if (o instanceof Box(var value))
			System.out.println(Arrays.asList("label", value).size());
	}
}
// === end ===