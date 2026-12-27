package com.etk2000.checkstyle.inputs.preferimport;

// === case: multi_catch_annotated_alternatives_strips ===
// imports: java.io.UncheckedIOException
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// imports: java.util.NoSuchElementException
class InputPreferImportMultiCatchAnnotatedAlternativesStripsSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	static class Holder {
		class Failure extends RuntimeException {}
	}

	void beforeFirst(Runnable task) {
		try {
			task.run();
		}
		catch (@Deprecated UncheckedIOException | NoSuchElementException e) {
			throw new IllegalStateException(e);
		}
	}

	void beforeLater(Runnable task) {
		try {
			task.run();
		}
		catch (UncheckedIOException | @Ann Holder.Failure | NoSuchElementException e) {
			throw new IllegalStateException(e);
		}
	}

	void onLastSegments(Runnable task) {
		try {
			task.run();
		}
		catch (@Ann UncheckedIOException | java.util.@Ann NoSuchElementException e) {
			throw new IllegalStateException(e);
		}
	}
}
// === end ===

// === case: multi_catch_annotated_later_alternative_warns ===
class InputPreferImportMultiCatchAnnotatedLaterAlternativeWarnsSliceViolation {
	@com.bar.Ann
	String site;

	void enclosingSegmentToo(Runnable task) {
		try {
			task.run();
		}
		catch (IllegalStateException | com.foo.@Ann Outer.@Ann Failure e) {
			throw new IllegalStateException(e);
		}
	}

	void javaLang(Runnable task) {
		try {
			task.run();
		}
		catch (ArithmeticException | java.lang.@Ann IllegalStateException e) {
			throw new IllegalStateException(e);
		}
	}

	void last(Runnable task) {
		try {
			task.run();
		}
		catch (IllegalStateException | java.util.@Ann NoSuchElementException e) {
			throw new IllegalStateException(e);
		}
	}

	void middle(Runnable task) {
		try {
			task.run();
		}
		catch (IllegalStateException | java.time.@Ann DateTimeException | ArithmeticException e) {
			throw new IllegalStateException(e);
		}
	}
}
// === end ===

// === case: multi_catch_annotated_middle_segment_skip ===
// imports: java.io.UncheckedIOException
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// skip-reason: cannot shorten the name: a type annotation sits on an enclosing segment, which the short name would drop
class InputPreferImportMultiCatchAnnotatedMiddleSegmentSkipSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	void refusedFirst(Runnable task) {
		try {
			task.run();
		}
		catch (com.foo.@Ann Outer.Failure
				| UncheckedIOException e) {
			throw new IllegalStateException(e);
		}
	}

	void refusedLast(Runnable task) {
		try {
			task.run();
		}
		catch (UncheckedIOException
				| com.foo.@Ann Outer.Failure e) {
			throw new IllegalStateException(e);
		}
	}
}
// === end ===

// === case: multi_catch_comments_and_tight_bars_strips ===
// imports: java.io.UncheckedIOException
// imports: java.util.NoSuchElementException
class InputPreferImportMultiCatchCommentsAndTightBarsStripsSliceViolation {
	void insideNames(Runnable task) {
		try {
			task.run();
		}
		catch (/* a */ UncheckedIOException | /* b */ NoSuchElementException e) {
			throw new IllegalStateException(e);
		}
	}

	void noSpaces(Runnable task) {
		try {
			task.run();
		}
		catch (UncheckedIOException|NoSuchElementException e) {
			throw new IllegalStateException(e);
		}
	}

	void noSpacesComment(Runnable task) {
		try {
			task.run();
		}
		catch (IllegalStateException|/* b */ NoSuchElementException e) {
			throw new IllegalStateException(e);
		}
	}

	void outsideNames(Runnable task) {
		try {
			task.run();
		}
		catch (UncheckedIOException /* a */ | /* b */ NoSuchElementException /* c */ e) {
			throw new IllegalStateException(e);
		}
	}
}
// === end ===

// === case: multi_catch_enclosing_constructs_add_imports ===
// imports: java.io.IOException
// imports: java.io.StringReader
// imports: java.io.UncheckedIOException
// imports: java.util.NoSuchElementException
class InputPreferImportMultiCatchEnclosingConstructsAddImportsSliceViolation {
	Runnable guarded = () -> {
		try {
			Thread.yield();
		}
		catch (IllegalStateException | UncheckedIOException e) {
			throw new IllegalArgumentException(e);
		}
	};

	void nested(Runnable task) {
		try {
			task.run();
		}
		catch (IllegalStateException | UncheckedIOException outer) {
			try {
				task.run();
			}
			catch (ArithmeticException | NoSuchElementException inner) {
				throw new IllegalArgumentException(inner);
			}
			throw new IllegalArgumentException(outer);
		}
	}

	int resource(String text) {
		try (var reader = new StringReader(text)) {
			return reader.read();
		}
		catch (IllegalStateException | IOException e) {
			throw new IllegalArgumentException(e);
		}
	}

	void twoClauses(Runnable task) {
		try {
			task.run();
		}
		catch (IllegalStateException | UncheckedIOException e) {
			throw new IllegalArgumentException(e);
		}
		catch (ArithmeticException | NoSuchElementException e) {
			throw new IllegalArgumentException(e);
		}
	}
}
// === end ===

// === case: multi_catch_imported_alternative_beside_bound_homonym_strips ===
// imports: com.foo.Failure
class InputPreferImportMultiCatchImportedAlternativeBesideBoundHomonymStripsSliceViolation {
	void importedFirst(Runnable task) {
		try {
			task.run();
		}
		catch (Failure | com.bar.Failure e) {
			throw new IllegalStateException(e);
		}
	}

	void importedLast(Runnable task) {
		try {
			task.run();
		}
		catch (com.bar.Failure | Failure e) {
			throw new IllegalStateException(e);
		}
	}
}
// === end ===

// === case: multi_catch_line_comment_open_block_suffix_strips ===
// imports: java.util.NoSuchElementException
class InputPreferImportMultiCatchLineCommentOpenBlockSuffixStripsSliceViolation {
	void read(Runnable task) {
		// owner
		try {
			task.run();
		}
		catch (IllegalStateException | NoSuchElementException e) { /* starts
				ends */
			throw new IllegalStateException(e);
		}
	}
}
// === end ===

// === case: multi_catch_mixed_categories_both_orders ===
// imports: java.io.UncheckedIOException
// imports: java.util.concurrent.Callable
class InputPreferImportMultiCatchMixedCategoriesBothOrdersSliceViolation {
	static class Holder {
		static class Failure extends RuntimeException {}
	}

	AppFailure last;

	void errorFirst(Callable<?> task) throws Exception {
		try {
			task.call();
		}
		catch (UncheckedIOException
				| Holder.Failure
				| jdk.jshell.execution.LocalExecutionControl.InternalException
				| com.foo.AppFailure
				| IllegalStateException
				| com.foo.ArithmeticException e) {
			throw new IllegalStateException(e);
		}
	}

	void errorLast(Callable<?> task) throws Exception {
		try {
			task.call();
		}
		catch (com.foo.ArithmeticException
				| IllegalStateException
				| com.foo.AppFailure
				| jdk.jshell.execution.LocalExecutionControl.InternalException
				| Holder.Failure
				| UncheckedIOException e) {
			throw new IllegalStateException(e);
		}
	}
}
// === end ===

// === case: multi_catch_nested_beside_same_simple_name ===
// imports: com.a.Failure
class InputPreferImportMultiCatchNestedBesideSameSimpleNameSliceViolation {
	static class Holder {
		static class Failure extends RuntimeException {}
	}

	void nestedFirst(Runnable task) {
		try {
			task.run();
		}
		catch (Holder.Failure | Failure e) {
			throw new IllegalStateException(e);
		}
	}

	void nestedLast(Runnable task) {
		try {
			task.run();
		}
		catch (Failure | Holder.Failure e) {
			throw new IllegalStateException(e);
		}
	}
}
// === end ===

// === case: multi_catch_same_category_pairs ===
// imports: java.util.concurrent.Callable
class InputPreferImportMultiCatchSameCategoryPairsSliceViolation {
	static class Holder {
		static class Failure extends RuntimeException {}

		static class Other extends RuntimeException {}
	}

	AppFailure app;
	DbFailure db;

	void nested(Runnable task) {
		try {
			task.run();
		}
		catch (Holder.Failure | Holder.Other e) {
			throw new IllegalStateException(e);
		}
	}

	void noncanonical(Callable<?> task) throws Exception {
		try {
			task.call();
		}
		catch (jdk.jshell.execution.LocalExecutionControl.InternalException
				| jdk.jshell.execution.LocalExecutionControl.EngineTerminationException e) {
			throw new IllegalStateException(e);
		}
	}

	void stripped(Runnable task) {
		try {
			task.run();
		}
		catch (IllegalStateException | ArithmeticException e) {
			throw new IllegalStateException(e);
		}
	}

	void undecidable(Runnable task) {
		try {
			task.run();
		}
		catch (com.foo.AppFailure | com.foo.DbFailure e) {
			throw new IllegalStateException(e);
		}
	}
}
// === end ===

// === case: multi_catch_three_alternatives_every_position ===
// imports: java.io.UncheckedIOException
// imports: java.time.DateTimeException
// imports: java.util.NoSuchElementException
class InputPreferImportMultiCatchThreeAlternativesEveryPositionSliceViolation {
	void all(Runnable task) {
		try {
			task.run();
		}
		catch (UncheckedIOException | DateTimeException | NoSuchElementException e) {
			throw new IllegalStateException(e);
		}
	}

	void firstAndLast(Runnable task) {
		try {
			task.run();
		}
		catch (UncheckedIOException | IllegalStateException | NoSuchElementException e) {
			throw new IllegalStateException(e);
		}
	}

	void firstOnly(Runnable task) {
		try {
			task.run();
		}
		catch (UncheckedIOException | IllegalStateException | ArithmeticException e) {
			throw new IllegalStateException(e);
		}
	}

	void firstTwo(Runnable task) {
		try {
			task.run();
		}
		catch (UncheckedIOException | DateTimeException | IllegalStateException e) {
			throw new IllegalStateException(e);
		}
	}

	void lastOnly(Runnable task) {
		try {
			task.run();
		}
		catch (IllegalStateException | ArithmeticException | NoSuchElementException e) {
			throw new IllegalStateException(e);
		}
	}

	void lastTwo(Runnable task) {
		try {
			task.run();
		}
		catch (IllegalStateException | DateTimeException | NoSuchElementException e) {
			throw new IllegalStateException(e);
		}
	}

	void middleOnly(Runnable task) {
		try {
			task.run();
		}
		catch (IllegalStateException | DateTimeException | ArithmeticException e) {
			throw new IllegalStateException(e);
		}
	}
}
// === end ===

// === case: multi_catch_two_alternatives_one_qualified ===
// imports: java.io.UncheckedIOException
class InputPreferImportMultiCatchTwoAlternativesOneQualifiedSliceViolation {
	void bareFirst(Runnable task) {
		try {
			task.run();
		}
		catch (IllegalStateException | UncheckedIOException e) {
			throw new IllegalStateException(e);
		}
	}

	void bareLast(Runnable task) {
		try {
			task.run();
		}
		catch (UncheckedIOException | IllegalStateException e) {
			throw new IllegalStateException(e);
		}
	}
}
// === end ===

// === case: multi_catch_unreadable_supertype_warns ===
class InputPreferImportMultiCatchUnreadableSupertypeWarnsSliceViolation {
	static class Sub extends MissingSupertype {
		void read(Runnable task) {
			try {
				task.run();
			}
			catch (IllegalStateException | java.io.UncheckedIOException e) {
				throw new IllegalArgumentException(e);
			}
		}
	}
}
// === end ===

// === case: multi_catch_wrapped_alternatives_and_names_strips ===
// imports: java.io.UncheckedIOException
// imports: java.time.DateTimeException
// imports: java.util.NoSuchElementException
class InputPreferImportMultiCatchWrappedAlternativesAndNamesStripsSliceViolation {
	void alternativePerLine(Runnable task) {
		try {
			task.run();
		}
		catch (UncheckedIOException
				| DateTimeException
				| NoSuchElementException e) {
			throw new IllegalStateException(e);
		}
	}

	void bothNamesSplit(Runnable task) {
		try {
			task.run();
		}
		catch (UncheckedIOException | NoSuchElementException e) {
			throw new IllegalStateException(e);
		}
	}

	void bothNamesSplitWithComments(Runnable task) {
		try {
			task.run();
		}
		catch (UncheckedIOException | NoSuchElementException e) { // b // a
			throw new IllegalStateException(e);
		}
	}

	void dotOnNextLine(Runnable task) {
		try {
			task.run();
		}
		catch (IllegalStateException | NoSuchElementException e) {
			throw new IllegalStateException(e);
		}
	}

	void lineCommentInside(Runnable task) {
		try {
			task.run();
		}
		catch (IllegalStateException | NoSuchElementException e) { // owner
			throw new IllegalStateException(e);
		}
	}
}
// === end ===