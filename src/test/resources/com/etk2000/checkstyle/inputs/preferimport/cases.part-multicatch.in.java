package com.etk2000.checkstyle.inputs.preferimport;

// === case: multi_catch_annotated_alternatives_strips ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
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
		catch (@Deprecated java.io.UncheckedIOException | java.util.NoSuchElementException e) { // violation: Use an import instead of fully qualified name 'java.io.UncheckedIOException'. // violation: Use an import instead of fully qualified name 'java.util.NoSuchElementException'.
			throw new IllegalStateException(e);
		}
	}

	void beforeLater(Runnable task) {
		try {
			task.run();
		}
		catch (java.io.UncheckedIOException | @Ann Holder.Failure | java.util.NoSuchElementException e) { // violation: Use an import instead of fully qualified name 'java.io.UncheckedIOException'. // violation (warning): Consider importing the nested type 'Failure' instead of qualifying it through 'Holder'. // violation: Use an import instead of fully qualified name 'java.util.NoSuchElementException'.
			throw new IllegalStateException(e);
		}
	}

	void onLastSegments(Runnable task) {
		try {
			task.run();
		}
		catch (java.io.@Ann UncheckedIOException | java.util.@Ann NoSuchElementException e) { // violation: Use an import instead of fully qualified name 'java.io.UncheckedIOException'. // violation (warning): Consider an import instead of fully qualified name 'java.util.NoSuchElementException'; once it is shortened, Checkstyle no longer sees the annotation on it after the '|'.
			throw new IllegalStateException(e);
		}
	}
}
// === end ===

// === case: multi_catch_annotated_later_alternative_warns ===
class InputPreferImportMultiCatchAnnotatedLaterAlternativeWarnsSliceViolation {
	@com.bar.Ann // violation (warning): Consider an import instead of fully qualified name 'com.bar.Ann'; a class this file cannot read may give the short name another meaning.
	String site;

	void enclosingSegmentToo(Runnable task) {
		try {
			task.run();
		}
		catch (IllegalStateException | com.foo.@Ann Outer.@Ann Failure e) { // violation (warning): Consider an import instead of fully qualified name 'com.foo.Outer.Failure'; once it is shortened, Checkstyle no longer sees the annotation on it after the '|'.
			throw new IllegalStateException(e);
		}
	}

	void javaLang(Runnable task) {
		try {
			task.run();
		}
		catch (ArithmeticException | java.lang.@Ann IllegalStateException e) { // violation (warning): Consider an import instead of fully qualified name 'java.lang.IllegalStateException'; once it is shortened, Checkstyle no longer sees the annotation on it after the '|'.
			throw new IllegalStateException(e);
		}
	}

	void last(Runnable task) {
		try {
			task.run();
		}
		catch (IllegalStateException | java.util.@Ann NoSuchElementException e) { // violation (warning): Consider an import instead of fully qualified name 'java.util.NoSuchElementException'; once it is shortened, Checkstyle no longer sees the annotation on it after the '|'.
			throw new IllegalStateException(e);
		}
	}

	void middle(Runnable task) {
		try {
			task.run();
		}
		catch (IllegalStateException | java.time.@Ann DateTimeException | ArithmeticException e) { // violation (warning): Consider an import instead of fully qualified name 'java.time.DateTimeException'; once it is shortened, Checkstyle no longer sees the annotation on it after the '|'.
			throw new IllegalStateException(e);
		}
	}
}
// === end ===

// === case: multi_catch_annotated_middle_segment_skip ===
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
		catch (com.foo.@Ann Outer.Failure // violation: Use an import instead of fully qualified name 'com.foo.Outer.Failure'.
				| java.io.UncheckedIOException e) { // violation: Use an import instead of fully qualified name 'java.io.UncheckedIOException'.
			throw new IllegalStateException(e);
		}
	}

	void refusedLast(Runnable task) {
		try {
			task.run();
		}
		catch (java.io.UncheckedIOException // violation: Use an import instead of fully qualified name 'java.io.UncheckedIOException'.
				| com.foo.@Ann Outer.Failure e) { // violation: Use an import instead of fully qualified name 'com.foo.Outer.Failure'.
			throw new IllegalStateException(e);
		}
	}
}
// === end ===

// === case: multi_catch_comments_and_tight_bars_strips ===
class InputPreferImportMultiCatchCommentsAndTightBarsStripsSliceViolation {
	void insideNames(Runnable task) {
		try {
			task.run();
		}
		catch (java.io./* a */UncheckedIOException | java.util./* b */NoSuchElementException e) { // violation: Use an import instead of fully qualified name 'java.io.UncheckedIOException'. // violation: Use an import instead of fully qualified name 'java.util.NoSuchElementException'.
			throw new IllegalStateException(e);
		}
	}

	void noSpaces(Runnable task) {
		try {
			task.run();
		}
		catch (java.io.UncheckedIOException|java.util.NoSuchElementException e) { // violation: Use an import instead of fully qualified name 'java.io.UncheckedIOException'. // violation: Use an import instead of fully qualified name 'java.util.NoSuchElementException'.
			throw new IllegalStateException(e);
		}
	}

	void noSpacesComment(Runnable task) {
		try {
			task.run();
		}
		catch (IllegalStateException|java.util./* b */NoSuchElementException e) { // violation: Use an import instead of fully qualified name 'java.util.NoSuchElementException'.
			throw new IllegalStateException(e);
		}
	}

	void outsideNames(Runnable task) {
		try {
			task.run();
		}
		catch (java.io.UncheckedIOException /* a */ | /* b */ java.util.NoSuchElementException /* c */ e) { // violation: Use an import instead of fully qualified name 'java.io.UncheckedIOException'. // violation: Use an import instead of fully qualified name 'java.util.NoSuchElementException'.
			throw new IllegalStateException(e);
		}
	}
}
// === end ===

// === case: multi_catch_enclosing_constructs_add_imports ===
// imports: java.io.StringReader
class InputPreferImportMultiCatchEnclosingConstructsAddImportsSliceViolation {
	Runnable guarded = () -> {
		try {
			Thread.yield();
		}
		catch (IllegalStateException | java.io.UncheckedIOException e) { // violation: Use an import instead of fully qualified name 'java.io.UncheckedIOException'.
			throw new IllegalArgumentException(e);
		}
	};

	void nested(Runnable task) {
		try {
			task.run();
		}
		catch (IllegalStateException | java.io.UncheckedIOException outer) { // violation: Use an import instead of fully qualified name 'java.io.UncheckedIOException'.
			try {
				task.run();
			}
			catch (ArithmeticException | java.util.NoSuchElementException inner) { // violation: Use an import instead of fully qualified name 'java.util.NoSuchElementException'.
				throw new IllegalArgumentException(inner);
			}
			throw new IllegalArgumentException(outer);
		}
	}

	int resource(String text) {
		try (var reader = new StringReader(text)) {
			return reader.read();
		}
		catch (IllegalStateException | java.io.IOException e) { // violation: Use an import instead of fully qualified name 'java.io.IOException'.
			throw new IllegalArgumentException(e);
		}
	}

	void twoClauses(Runnable task) {
		try {
			task.run();
		}
		catch (IllegalStateException | java.io.UncheckedIOException e) { // violation: Use an import instead of fully qualified name 'java.io.UncheckedIOException'.
			throw new IllegalArgumentException(e);
		}
		catch (ArithmeticException | java.util.NoSuchElementException e) { // violation: Use an import instead of fully qualified name 'java.util.NoSuchElementException'.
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
		catch (com.foo.Failure | com.bar.Failure e) { // violation: Use an import instead of fully qualified name 'com.foo.Failure'.
			throw new IllegalStateException(e);
		}
	}

	void importedLast(Runnable task) {
		try {
			task.run();
		}
		catch (com.bar.Failure | com.foo.Failure e) { // violation: Use an import instead of fully qualified name 'com.foo.Failure'.
			throw new IllegalStateException(e);
		}
	}
}
// === end ===

// === case: multi_catch_line_comment_open_block_suffix_strips ===
class InputPreferImportMultiCatchLineCommentOpenBlockSuffixStripsSliceViolation {
	void read(Runnable task) {
		try {
			task.run();
		}
		catch (IllegalStateException | java.util. // owner // violation: Use an import instead of fully qualified name 'java.util.NoSuchElementException'.
				NoSuchElementException e) { /* starts
				ends */
			throw new IllegalStateException(e);
		}
	}
}
// === end ===

// === case: multi_catch_mixed_categories_both_orders ===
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
		catch (java.io.UncheckedIOException // violation: Use an import instead of fully qualified name 'java.io.UncheckedIOException'.
				| Holder.Failure // violation (warning): Consider importing the nested type 'Failure' instead of qualifying it through 'Holder'.
				| jdk.jshell.execution.LocalExecutionControl.InternalException // violation (warning): Consider an import of the canonical name of 'jdk.jshell.execution.LocalExecutionControl.InternalException' instead of writing it through a type that inherits it.
				| com.foo.AppFailure // violation (warning): Consider an import instead of fully qualified name 'com.foo.AppFailure'; a class this file cannot read may give the short name another meaning.
				| java.lang.IllegalStateException // violation: Use an import instead of fully qualified name 'java.lang.IllegalStateException'.
				| com.foo.ArithmeticException e) {
			throw new IllegalStateException(e);
		}
	}

	void errorLast(Callable<?> task) throws Exception {
		try {
			task.call();
		}
		catch (com.foo.ArithmeticException
				| java.lang.IllegalStateException // violation: Use an import instead of fully qualified name 'java.lang.IllegalStateException'.
				| com.foo.AppFailure // violation (warning): Consider an import instead of fully qualified name 'com.foo.AppFailure'; a class this file cannot read may give the short name another meaning.
				| jdk.jshell.execution.LocalExecutionControl.InternalException // violation (warning): Consider an import of the canonical name of 'jdk.jshell.execution.LocalExecutionControl.InternalException' instead of writing it through a type that inherits it.
				| Holder.Failure // violation (warning): Consider importing the nested type 'Failure' instead of qualifying it through 'Holder'.
				| java.io.UncheckedIOException e) { // violation: Use an import instead of fully qualified name 'java.io.UncheckedIOException'.
			throw new IllegalStateException(e);
		}
	}
}
// === end ===

// === case: multi_catch_nested_beside_same_simple_name ===
class InputPreferImportMultiCatchNestedBesideSameSimpleNameSliceViolation {
	static class Holder {
		static class Failure extends RuntimeException {}
	}

	void nestedFirst(Runnable task) {
		try {
			task.run();
		}
		catch (Holder.Failure | com.a.Failure e) { // violation (warning): Consider importing the nested type 'Failure' instead of qualifying it through 'Holder'. // violation: Use an import instead of fully qualified name 'com.a.Failure'.
			throw new IllegalStateException(e);
		}
	}

	void nestedLast(Runnable task) {
		try {
			task.run();
		}
		catch (com.a.Failure | Holder.Failure e) { // violation: Use an import instead of fully qualified name 'com.a.Failure'. // violation (warning): Consider importing the nested type 'Failure' instead of qualifying it through 'Holder'.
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
		catch (Holder.Failure | Holder.Other e) { // violation (warning): Consider importing the nested type 'Failure' instead of qualifying it through 'Holder'. // violation (warning): Consider importing the nested type 'Other' instead of qualifying it through 'Holder'.
			throw new IllegalStateException(e);
		}
	}

	void noncanonical(Callable<?> task) throws Exception {
		try {
			task.call();
		}
		catch (jdk.jshell.execution.LocalExecutionControl.InternalException // violation (warning): Consider an import of the canonical name of 'jdk.jshell.execution.LocalExecutionControl.InternalException' instead of writing it through a type that inherits it.
				| jdk.jshell.execution.LocalExecutionControl.EngineTerminationException e) { // violation (warning): Consider an import of the canonical name of 'jdk.jshell.execution.LocalExecutionControl.EngineTerminationException' instead of writing it through a type that inherits it.
			throw new IllegalStateException(e);
		}
	}

	void stripped(Runnable task) {
		try {
			task.run();
		}
		catch (java.lang.IllegalStateException | java.lang.ArithmeticException e) { // violation: Use an import instead of fully qualified name 'java.lang.IllegalStateException'. // violation: Use an import instead of fully qualified name 'java.lang.ArithmeticException'.
			throw new IllegalStateException(e);
		}
	}

	void undecidable(Runnable task) {
		try {
			task.run();
		}
		catch (com.foo.AppFailure | com.foo.DbFailure e) { // violation (warning): Consider an import instead of fully qualified name 'com.foo.AppFailure'; a class this file cannot read may give the short name another meaning. // violation (warning): Consider an import instead of fully qualified name 'com.foo.DbFailure'; a class this file cannot read may give the short name another meaning.
			throw new IllegalStateException(e);
		}
	}
}
// === end ===

// === case: multi_catch_three_alternatives_every_position ===
class InputPreferImportMultiCatchThreeAlternativesEveryPositionSliceViolation {
	void all(Runnable task) {
		try {
			task.run();
		}
		catch (java.io.UncheckedIOException | java.time.DateTimeException | java.util.NoSuchElementException e) { // violation: Use an import instead of fully qualified name 'java.io.UncheckedIOException'. // violation: Use an import instead of fully qualified name 'java.time.DateTimeException'. // violation: Use an import instead of fully qualified name 'java.util.NoSuchElementException'.
			throw new IllegalStateException(e);
		}
	}

	void firstAndLast(Runnable task) {
		try {
			task.run();
		}
		catch (java.io.UncheckedIOException | IllegalStateException | java.util.NoSuchElementException e) { // violation: Use an import instead of fully qualified name 'java.io.UncheckedIOException'. // violation: Use an import instead of fully qualified name 'java.util.NoSuchElementException'.
			throw new IllegalStateException(e);
		}
	}

	void firstOnly(Runnable task) {
		try {
			task.run();
		}
		catch (java.io.UncheckedIOException | IllegalStateException | ArithmeticException e) { // violation: Use an import instead of fully qualified name 'java.io.UncheckedIOException'.
			throw new IllegalStateException(e);
		}
	}

	void firstTwo(Runnable task) {
		try {
			task.run();
		}
		catch (java.io.UncheckedIOException | java.time.DateTimeException | IllegalStateException e) { // violation: Use an import instead of fully qualified name 'java.io.UncheckedIOException'. // violation: Use an import instead of fully qualified name 'java.time.DateTimeException'.
			throw new IllegalStateException(e);
		}
	}

	void lastOnly(Runnable task) {
		try {
			task.run();
		}
		catch (IllegalStateException | ArithmeticException | java.util.NoSuchElementException e) { // violation: Use an import instead of fully qualified name 'java.util.NoSuchElementException'.
			throw new IllegalStateException(e);
		}
	}

	void lastTwo(Runnable task) {
		try {
			task.run();
		}
		catch (IllegalStateException | java.time.DateTimeException | java.util.NoSuchElementException e) { // violation: Use an import instead of fully qualified name 'java.time.DateTimeException'. // violation: Use an import instead of fully qualified name 'java.util.NoSuchElementException'.
			throw new IllegalStateException(e);
		}
	}

	void middleOnly(Runnable task) {
		try {
			task.run();
		}
		catch (IllegalStateException | java.time.DateTimeException | ArithmeticException e) { // violation: Use an import instead of fully qualified name 'java.time.DateTimeException'.
			throw new IllegalStateException(e);
		}
	}
}
// === end ===

// === case: multi_catch_two_alternatives_one_qualified ===
class InputPreferImportMultiCatchTwoAlternativesOneQualifiedSliceViolation {
	void bareFirst(Runnable task) {
		try {
			task.run();
		}
		catch (IllegalStateException | java.io.UncheckedIOException e) { // violation: Use an import instead of fully qualified name 'java.io.UncheckedIOException'.
			throw new IllegalStateException(e);
		}
	}

	void bareLast(Runnable task) {
		try {
			task.run();
		}
		catch (java.io.UncheckedIOException | IllegalStateException e) { // violation: Use an import instead of fully qualified name 'java.io.UncheckedIOException'.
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
			catch (IllegalStateException | java.io.UncheckedIOException e) { // violation (warning): Consider an import instead of fully qualified name 'java.io.UncheckedIOException'; a class this file cannot read may give the short name another meaning.
				throw new IllegalArgumentException(e);
			}
		}
	}
}
// === end ===

// === case: multi_catch_wrapped_alternatives_and_names_strips ===
class InputPreferImportMultiCatchWrappedAlternativesAndNamesStripsSliceViolation {
	void alternativePerLine(Runnable task) {
		try {
			task.run();
		}
		catch (java.io.UncheckedIOException // violation: Use an import instead of fully qualified name 'java.io.UncheckedIOException'.
				| java.time.DateTimeException // violation: Use an import instead of fully qualified name 'java.time.DateTimeException'.
				| java.util.NoSuchElementException e) { // violation: Use an import instead of fully qualified name 'java.util.NoSuchElementException'.
			throw new IllegalStateException(e);
		}
	}

	void bothNamesSplit(Runnable task) {
		try {
			task.run();
		}
		catch (java.io. // violation: Use an import instead of fully qualified name 'java.io.UncheckedIOException'.
				UncheckedIOException | java.util. // violation: Use an import instead of fully qualified name 'java.util.NoSuchElementException'.
				NoSuchElementException e) {
			throw new IllegalStateException(e);
		}
	}

	void bothNamesSplitWithComments(Runnable task) {
		try {
			task.run();
		}
		catch (java.io. // a // violation: Use an import instead of fully qualified name 'java.io.UncheckedIOException'.
				UncheckedIOException | java.util. // b // violation: Use an import instead of fully qualified name 'java.util.NoSuchElementException'.
				NoSuchElementException e) {
			throw new IllegalStateException(e);
		}
	}

	void dotOnNextLine(Runnable task) {
		try {
			task.run();
		}
		catch (IllegalStateException | java.util
				.NoSuchElementException e) { // violation: Use an import instead of fully qualified name 'java.util.NoSuchElementException'.
			throw new IllegalStateException(e);
		}
	}

	void lineCommentInside(Runnable task) {
		try {
			task.run();
		}
		catch (IllegalStateException | java.util. // owner // violation: Use an import instead of fully qualified name 'java.util.NoSuchElementException'.
				NoSuchElementException e) {
			throw new IllegalStateException(e);
		}
	}
}
// === end ===