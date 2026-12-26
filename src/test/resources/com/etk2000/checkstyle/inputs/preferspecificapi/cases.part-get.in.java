package com.etk2000.checkstyle.inputs.preferspecificapi;

// === case: get_first_assert_throws_runtime_exception ===
// imports: java.util.List
// imports: static org.junit.jupiter.api.Assertions.assertThrows
class InputSpecificApiGetFirstAssertThrowsRuntimeExceptionSliceViolation {
	void m(List<String> list) {
		assertThrows(RuntimeException.class, () -> list.get(0)); // violation [javaRelease>=21][minSdk>=35]: Use '.getFirst()' instead of '.get(0)'.
	}
}
// === end ===

// === case: get_first_expected_runtime_exception_annotation ===
// imports: java.util.List
// imports: org.junit.Test
class InputSpecificApiGetFirstExpectedRuntimeExceptionAnnotationSliceViolation {
	private List<String> items;

	@Test(expected = RuntimeException.class)
	public void m() {
		System.out.println(items.get(0)); // violation [javaRelease>=21][minSdk>=35]: Use '.getFirst()' instead of '.get(0)'.
	}

	@Test(timeout = 100)
	public void timed() {
		System.out.println(items.get(0)); // violation [javaRelease>=21][minSdk>=35]: Use '.getFirst()' instead of '.get(0)'.
	}
}
// === end ===

// === case: get_first_finally_without_catch ===
// imports: java.util.List
class InputSpecificApiGetFirstFinallyWithoutCatchSliceViolation {
	String m(List<String> list) {
		try {
			return list.get(0); // violation [javaRelease>=21][minSdk>=35]: Use '.getFirst()' instead of '.get(0)'.
		}
		finally {
			list.clear();
		}
	}
}
// === end ===

// === case: get_first_in_the_catch_of_an_index_out_of_bounds_try ===
// imports: java.util.List
class InputSpecificApiGetFirstInTheCatchOfAnIndexOutOfBoundsTrySliceViolation {
	String m(List<String> list) {
		try {
			return list.toString();
		}
		catch (IndexOutOfBoundsException e) {
			return list.get(0); // violation [javaRelease>=21][minSdk>=35]: Use '.getFirst()' instead of '.get(0)'.
		}
	}
}
// === end ===

// === case: get_first_index_out_of_bounds_and_no_such_element_caught ===
// imports: java.util.List
// imports: java.util.NoSuchElementException
class InputSpecificApiGetFirstIndexOutOfBoundsAndNoSuchElementCaughtSliceViolation {
	String m(List<String> list) {
		try {
			return list.get(0); // violation [javaRelease>=21][minSdk>=35]: Use '.getFirst()' instead of '.get(0)'.
		}
		catch (IndexOutOfBoundsException | NoSuchElementException e) {
			return null;
		}
	}
}
// === end ===

// === case: get_first_inner_runtime_exception_caught_inside_an_index_out_of_bounds_try ===
// imports: java.util.List
class InputSpecificApiGetFirstInnerRuntimeExceptionCaughtInsideAnIndexOutOfBoundsTrySliceViolation {
	String m(List<String> list) {
		try {
			try {
				return list.get(0); // violation [javaRelease>=21][minSdk>=35]: Use '.getFirst()' instead of '.get(0)'.
			}
			catch (RuntimeException e) {
				return null;
			}
		}
		catch (IndexOutOfBoundsException e) {
			return "";
		}
	}
}
// === end ===

// === case: get_first_lambda_beside_a_non_exception_class_literal ===
// imports: java.util.List
// imports: java.util.function.Supplier
class InputSpecificApiGetFirstLambdaBesideANonExceptionClassLiteralSliceViolation {
	<T> T m(Class<T> type, Supplier<T> supplier) {
		return type.cast(supplier.get());
	}

	String n(List<String> list) {
		return m(String.class, () -> list.get(0)); // violation [javaRelease>=21][minSdk>=35]: Use '.getFirst()' instead of '.get(0)'.
	}
}
// === end ===

// === case: get_first_lambda_in_a_try_catching_runtime_exception ===
// imports: java.util.List
class InputSpecificApiGetFirstLambdaInATryCatchingRuntimeExceptionSliceViolation {
	List<String> m(List<String> lines, List<String> header) {
		try {
			return lines.stream().map(line -> header.get(0) + line).toList(); // violation [javaRelease>=21][minSdk>=35]: Use '.getFirst()' instead of '.get(0)'.
		}
		catch (RuntimeException e) {
			return List.of();
		}
	}
}
// === end ===

// === case: get_first_not_reported_anonymous_class_in_an_index_out_of_bounds_try ===
// imports: java.util.List
class InputSpecificApiGetFirstNotReportedAnonymousClassInAnIndexOutOfBoundsTrySliceViolation {
	void m(List<String> list) {
		try {
			new Thread() {
				@Override
				public void run() {
					System.out.println(list.get(0));
				}
			}.run();
		}
		catch (IndexOutOfBoundsException e) {
			System.out.println(e);
		}
	}
}
// === end ===

// === case: get_first_not_reported_array_index_out_of_bounds_caught ===
// imports: java.util.List
class InputSpecificApiGetFirstNotReportedArrayIndexOutOfBoundsCaughtSliceViolation {
	String m(List<String> list) {
		try {
			return list.get(0);
		}
		catch (ArrayIndexOutOfBoundsException e) {
			return null;
		}
	}
}
// === end ===

// === case: get_first_not_reported_array_index_out_of_bounds_in_an_assert_throws_anonymous_class ===
// imports: java.util.List
// imports: org.junit.jupiter.api.function.Executable
// imports: static org.junit.jupiter.api.Assertions.assertThrows
class InputSpecificApiGetFirstNotReportedArrayIndexOutOfBoundsInAnAssertThrowsAnonymousClassSliceViolation {
	void m(List<String> list) {
		assertThrows(
				ArrayIndexOutOfBoundsException.class,
				new Executable() {
					private final String prefix = "";

					@Override
					public void execute() {
						System.out.println(prefix + list.get(0));
					}
				}
		);
	}
}
// === end ===

// === case: get_first_not_reported_assert_throws_exactly_index_out_of_bounds ===
// imports: java.util.List
// imports: static org.junit.jupiter.api.Assertions.assertThrowsExactly
class InputSpecificApiGetFirstNotReportedAssertThrowsExactlyIndexOutOfBoundsSliceViolation {
	void m(List<String> list) {
		assertThrowsExactly(IndexOutOfBoundsException.class, () -> list.get(0));
		assertThrowsExactly(RuntimeException.class, () -> list.get(0));
	}
}
// === end ===

// === case: get_first_not_reported_assert_throws_index_out_of_bounds ===
// imports: java.util.List
// imports: static org.junit.jupiter.api.Assertions.assertThrows
class InputSpecificApiGetFirstNotReportedAssertThrowsIndexOutOfBoundsSliceViolation {
	void m(List<String> list) {
		assertThrows(IndexOutOfBoundsException.class, () -> list.get(0));
	}
}
// === end ===

// === case: get_first_not_reported_assert_throws_no_such_element ===
// imports: java.util.List
// imports: java.util.NoSuchElementException
// imports: static org.junit.jupiter.api.Assertions.assertThrows
class InputSpecificApiGetFirstNotReportedAssertThrowsNoSuchElementSliceViolation {
	void m(List<String> list) {
		assertThrows(NoSuchElementException.class, () -> list.get(0));
	}
}
// === end ===

// === case: get_first_not_reported_assert_throws_qualified_index_out_of_bounds ===
// imports: java.util.List
// imports: static org.junit.jupiter.api.Assertions.assertThrows
class InputSpecificApiGetFirstNotReportedAssertThrowsQualifiedIndexOutOfBoundsSliceViolation {
	static class Errors {
		static class IndexOutOfBoundsException extends RuntimeException {
		}
	}

	void m(List<String> list) {
		assertThrows(Errors.IndexOutOfBoundsException.class, () -> list.get(0));
	}
}
// === end ===

// === case: get_first_not_reported_expected_exceptions_annotation ===
// imports: java.util.List
// imports: org.testng.annotations.Test
class InputSpecificApiGetFirstNotReportedExpectedExceptionsAnnotationSliceViolation {
	private List<String> items;

	@Test(expectedExceptions = {IllegalStateException.class, IndexOutOfBoundsException.class})
	public void several() {
		System.out.println(items.get(0));
	}

	@Test(expectedExceptions = IndexOutOfBoundsException.class)
	public void sole() {
		System.out.println(items.get(0));
	}
}
// === end ===

// === case: get_first_not_reported_expected_index_out_of_bounds_annotation ===
// imports: java.util.List
// imports: java.util.NoSuchElementException
// imports: org.junit.Test
class InputSpecificApiGetFirstNotReportedExpectedIndexOutOfBoundsAnnotationSliceViolation {
	private List<String> items;

	@Test(expected = IndexOutOfBoundsException.class)
	public void index() {
		System.out.println(items.get(0));
	}

	@Test(expected = NoSuchElementException.class)
	public void noSuchElement() {
		System.out.println(items.get(0));
	}
}
// === end ===

// === case: get_first_not_reported_for_each_lambda_in_an_index_out_of_bounds_try ===
// imports: java.util.List
class InputSpecificApiGetFirstNotReportedForEachLambdaInAnIndexOutOfBoundsTrySliceViolation {
	void m(List<String> lines, List<String> header) {
		try {
			lines.forEach(line -> System.out.println(header.get(0) + line));
		}
		catch (IndexOutOfBoundsException e) {
			System.out.println(e);
		}
	}
}
// === end ===

// === case: get_first_not_reported_index_out_of_bounds_caught ===
// imports: java.util.List
class InputSpecificApiGetFirstNotReportedIndexOutOfBoundsCaughtSliceViolation {
	String m(List<String> list) {
		try {
			return list.get(0);
		}
		catch (IndexOutOfBoundsException e) {
			return null;
		}
	}
}
// === end ===

// === case: get_first_not_reported_index_out_of_bounds_caught_around_resources ===
// imports: java.io.IOException
// imports: java.io.StringReader
// imports: java.util.List
class InputSpecificApiGetFirstNotReportedIndexOutOfBoundsCaughtAroundResourcesSliceViolation {
	boolean m(List<String> list) {
		try (var reader = new StringReader(list.get(0))) {
			return reader.ready();
		}
		catch (IndexOutOfBoundsException e) {
			return false;
		}
		catch (IOException e) {
			return true;
		}
	}
}
// === end ===

// === case: get_first_not_reported_index_out_of_bounds_caught_before_runtime_exception ===
// imports: java.util.List
class InputSpecificApiGetFirstNotReportedIndexOutOfBoundsCaughtBeforeRuntimeExceptionSliceViolation {
	String m(List<String> list) {
		try {
			return list.get(0);
		}
		catch (IndexOutOfBoundsException e) {
			return null;
		}
		catch (RuntimeException e) {
			return null;
		}
	}
}
// === end ===

// === case: get_first_not_reported_lambda_body_in_a_try_catching_index_out_of_bounds ===
// imports: java.util.List
// imports: java.util.function.Supplier
class InputSpecificApiGetFirstNotReportedLambdaBodyInATryCatchingIndexOutOfBoundsSliceViolation {
	Supplier<String> m(List<String> list) {
		try {
			return () -> list.get(0);
		}
		catch (IndexOutOfBoundsException e) {
			return null;
		}
	}
}
// === end ===

// === case: get_first_not_reported_local_class_in_an_index_out_of_bounds_try ===
// imports: java.util.List
class InputSpecificApiGetFirstNotReportedLocalClassInAnIndexOutOfBoundsTrySliceViolation {
	void m(List<String> list) {
		try {
			class Printer {
				void print() {
					System.out.println(list.get(0));
				}
			}

			new Printer().print();
		}
		catch (IndexOutOfBoundsException e) {
			System.out.println(e);
		}
	}
}
// === end ===

// === case: get_first_not_reported_local_record_in_an_index_out_of_bounds_try ===
// imports: java.util.List
class InputSpecificApiGetFirstNotReportedLocalRecordInAnIndexOutOfBoundsTrySliceViolation {
	void m(List<String> list) {
		try {
			record Printer(List<String> items) {
				void print() {
					System.out.println(items.get(0));
				}
			}

			new Printer(list).print();
		}
		catch (IndexOutOfBoundsException e) {
			System.out.println(e);
		}
	}
}
// === end ===

// === case: get_first_not_reported_no_such_element_caught ===
// imports: java.util.List
// imports: java.util.NoSuchElementException
class InputSpecificApiGetFirstNotReportedNoSuchElementCaughtSliceViolation {
	String m(List<String> list) {
		try {
			return list.get(0);
		}
		catch (NoSuchElementException e) {
			return null;
		}
	}
}
// === end ===

// === case: get_first_not_reported_stream_map_lambda_in_an_index_out_of_bounds_try ===
// imports: java.util.List
class InputSpecificApiGetFirstNotReportedStreamMapLambdaInAnIndexOutOfBoundsTrySliceViolation {
	List<String> m(List<String> lines, List<String> header) {
		try {
			return lines.stream().map(line -> header.get(0) + line).toList();
		}
		catch (IndexOutOfBoundsException e) {
			return List.of();
		}
	}
}
// === end ===

// === case: get_first_runtime_exception_caught ===
// imports: java.util.List
class InputSpecificApiGetFirstRuntimeExceptionCaughtSliceViolation {
	String m(List<String> list) {
		try {
			return list.get(0); // violation [javaRelease>=21][minSdk>=35]: Use '.getFirst()' instead of '.get(0)'.
		}
		catch (RuntimeException e) {
			return null;
		}
	}
}
// === end ===

// === case: get_last_foreign_receiver_rejected ===
// imports: java.util.List
// imports: java.util.Map
class InputSpecificApiGetLastForeignReceiverRejectedSliceViolation {
	Map<Integer, String> map;

	boolean getLastForeignReceiverRejected(List<String> list) {
		return map.get(map.size() - 1) == list.get(list.size() - 1); // violation [javaRelease>=21][minSdk>=35]: Use '.getLast()' instead of '.get(size() - 1)'.
	}
}
// === end ===

// === case: get_last_not_reported_index_out_of_bounds_caught ===
// imports: java.util.List
class InputSpecificApiGetLastNotReportedIndexOutOfBoundsCaughtSliceViolation {
	String m(List<String> list) {
		try {
			return list.get(list.size() - 1);
		}
		catch (IndexOutOfBoundsException e) {
			return null;
		}
	}
}
// === end ===

// === case: get_last_not_reported_lambda_in_an_index_out_of_bounds_try ===
// imports: java.util.List
class InputSpecificApiGetLastNotReportedLambdaInAnIndexOutOfBoundsTrySliceViolation {
	List<String> m(List<String> lines, List<String> header) {
		try {
			return lines.stream().map(line -> line + header.get(header.size() - 1)).toList();
		}
		catch (IndexOutOfBoundsException e) {
			return List.of();
		}
	}
}
// === end ===

// === case: get_last_side_effect_receiver ===
// imports: java.util.List
// skip-reason: cannot rewrite: unrecognized API pattern
class InputSpecificApiGetLastSideEffectReceiverSliceViolation {
	String getLastSideEffectReceiver() {
		return getList().get(getList().size() - 1); // violation [javaRelease>=21][minSdk>=35]: Use '.getLast()' instead of '.get(size() - 1)'.
	}

	List<String> getList() {
		return List.of("a");
	}
}
// === end ===

// === case: get_size_minus_one ===
// imports: java.util.List
class InputSpecificApiGetSizeMinusOneSliceViolation {
	void getSizeMinusOne(List<String> list) {
		System.out.println(list.get(list.size() - 1)); // violation [javaRelease>=21][minSdk>=35]: Use '.getLast()' instead of '.get(size() - 1)'.
	}
}
// === end ===

// === case: get_size_minus_one_pattern_in_string_not_anchored ===
// imports: java.util.List
class InputSpecificApiGetSizeMinusOnePatternInStringNotAnchoredSliceViolation {
	void m(List<String> list) {
		final var s = "list.get(list.size() - 1)" + list.get(list.size() - 1); // violation [javaRelease>=21][minSdk>=35]: Use '.getLast()' instead of '.get(size() - 1)'.
	}
}
// === end ===

// === case: get_zero ===
// imports: java.util.List
class InputSpecificApiGetZeroSliceViolation {
	void getZero(List<String> list) {
		System.out.println(list.get(0)); // violation [javaRelease>=21][minSdk>=35]: Use '.getFirst()' instead of '.get(0)'.
	}
}
// === end ===

// === case: get_zero_foreign_receiver_rejected ===
// imports: java.util.List
// imports: java.util.Map
class InputSpecificApiGetZeroForeignReceiverRejectedSliceViolation {
	String m(List<String> list, Map<Integer, String> map) {
		return map.get(0) + list.get(0); // violation [javaRelease>=21][minSdk>=35]: Use '.getFirst()' instead of '.get(0)'.
	}
}
// === end ===

// === case: get_zero_local_shadowing_a_static_imported_enum_constant ===
// package: com.etk2000.checkstyle.inputs.preferspecificapi
// imports: static com.etk2000.checkstyle.inputs.preferspecificapi.InputSpecificApiGetZeroLocalShadowingAStaticImportedEnumConstantSliceViolation.Palette.warm
// imports: java.util.List
class InputSpecificApiGetZeroLocalShadowingAStaticImportedEnumConstantSliceViolation {
	enum Palette {
		warm;

		int get(int index) {
			return index;
		}
	}

	int m(List<String> names) {
		final var warm = names;
		return warm.get(0).length(); // violation [javaRelease>=21][minSdk>=35]: Use '.getFirst()' instead of '.get(0)'.
	}
}
// === end ===

// === case: get_zero_not_reported_static_imported_enum_constant_beside_an_unreadable_supertype ===
// package: com.etk2000.checkstyle.inputs.preferspecificapi
// imports: static com.etk2000.checkstyle.inputs.preferspecificapi.InputSpecificApiGetZeroNotReportedStaticImportedEnumConstantBesideAnUnreadableSupertypeSliceViolation.Palette.dim
// imports: com.nonexistent.Base
class InputSpecificApiGetZeroNotReportedStaticImportedEnumConstantBesideAnUnreadableSupertypeSliceViolation extends Base {
	enum Palette {
		dim;

		int get(int index) {
			return index;
		}
	}

	int m() {
		return dim.get(0);
	}
}
// === end ===

// === case: get_zero_not_reported_static_imported_lowercase_same_file_enum_constant ===
// package: com.etk2000.checkstyle.inputs.preferspecificapi
// imports: static com.etk2000.checkstyle.inputs.preferspecificapi.InputSpecificApiGetZeroNotReportedStaticImportedLowercaseSameFileEnumConstantSliceViolation.Palette.light
class InputSpecificApiGetZeroNotReportedStaticImportedLowercaseSameFileEnumConstantSliceViolation {
	enum Palette {
		light;

		int get(int index) {
			return index;
		}
	}

	int m() {
		return light.get(0);
	}
}
// === end ===

// === case: get_zero_not_reported_static_imported_uppercase_same_file_enum_constant ===
// package: com.etk2000.checkstyle.inputs.preferspecificapi
// imports: static com.etk2000.checkstyle.inputs.preferspecificapi.InputSpecificApiGetZeroNotReportedStaticImportedUppercaseSameFileEnumConstantSliceViolation.Shade.DARK
class InputSpecificApiGetZeroNotReportedStaticImportedUppercaseSameFileEnumConstantSliceViolation {
	enum Shade {
		DARK;

		int get(int index) {
			return index;
		}
	}

	int m() {
		return DARK.get(0);
	}
}
// === end ===

// === case: get_zero_not_reported_static_on_demand_imported_same_file_enum_constant ===
// package: com.etk2000.checkstyle.inputs.preferspecificapi
// imports: static com.etk2000.checkstyle.inputs.preferspecificapi.InputSpecificApiGetZeroNotReportedStaticOnDemandImportedSameFileEnumConstantSliceViolation.Tone.*
class InputSpecificApiGetZeroNotReportedStaticOnDemandImportedSameFileEnumConstantSliceViolation {
	enum Tone {
		soft;

		int get(int index) {
			return index;
		}
	}

	int m() {
		return soft.get(0);
	}
}
// === end ===

// === case: get_zero_pattern_in_string_not_anchored ===
// imports: java.util.List
class InputSpecificApiGetZeroPatternInStringNotAnchoredSliceViolation {
	void m(List<String> list) {
		final var s = ".get(0)" + list.get(0); // violation [javaRelease>=21][minSdk>=35]: Use '.getFirst()' instead of '.get(0)'.
	}
}
// === end ===