package com.etk2000.checkstyle.inputs.fieldsorting;

// === case: anonclass_annotated_instance ===
class InputFieldSortingAnonClassAnnotatedInstanceSliceViolation {
	@Deprecated // violation: Field 'worker' with an anonymous class initializer must appear after 'label'.
	final Thread worker = new Thread() {
	};
	final String label = "w";
}
// === end ===

// === case: anonclass_anon_ctor_arg_reads_later_plain ===
class InputFieldSortingAnonClassAnonCtorArgReadsLaterPlainSliceViolation {
	final Thread worker = new Thread(this.label) { // violation: Field 'worker' must appear after 'label' (dependency order).
	};
	final String label = "w";
}
// === end ===

// === case: anonclass_anon_plain_anon_plain_partial ===
class InputFieldSortingAnonClassAnonPlainAnonPlainPartialSliceViolation {
	final String alpha = "a";
	final Thread first = new Thread() { // violation: Field 'first' with an anonymous class initializer must appear after 'beta'.
	};
	final String beta = "b";
	final Thread second = new Thread() {
	};
}
// === end ===

// === case: anonclass_blank_line_between ===
class InputFieldSortingAnonClassBlankLineBetweenSliceViolation {
	final Thread worker = new Thread() { // violation: Field 'worker' with an anonymous class initializer must appear after 'label'.
	};

	final String label = "w";
}
// === end ===

// === case: anonclass_body_forward_reference_between_anons ===
class InputFieldSortingAnonClassBodyForwardReferenceBetweenAnonsSliceViolation {
	final Runnable alpha = new Runnable() { // violation: Field 'alpha' with an anonymous class initializer must appear after 'count'.
		@Override
		public void run() {
			beta.run();
		}
	};
	final Runnable beta = new Runnable() { // violation: Field 'beta' with an anonymous class initializer must appear after 'count'.
		@Override
		public void run() {
			System.out.println("beta");
		}
	};
	final int count = 0;
}
// === end ===

// === case: anonclass_body_reads_nonfinal_field ===
class InputFieldSortingAnonClassBodyReadsNonfinalFieldSliceViolation {
	final Runnable task = new Runnable() { // violation: Field 'task' with an anonymous class initializer must appear after 'name'.
		@Override
		public void run() {
			++counter;
		}
	};
	final String name = "x";

	int counter;
}
// === end ===

// === case: anonclass_chunk_nonfinal_anon_before_final_plain ===
class InputFieldSortingAnonClassChunkNonfinalAnonBeforeFinalPlainSliceViolation {
	Thread task = new Thread() {
	};
	final String label = "w"; // violation: Field 'label' (final with inline value) must appear before non-final fields.
}
// === end ===

// === case: anonclass_chunk_nonfinal_plain_before_anon ===
class InputFieldSortingAnonClassChunkNonfinalPlainBeforeAnonSliceViolation {
	String label;
	final Thread task = new Thread() { // violation: Field 'task' (final with inline value) must appear before non-final fields.
	};
}
// === end ===

// === case: anonclass_construction_time_read_name_order ===
// skip-reason: cannot reorder fields: a field would move to or above an earlier field whose initializer reads it, which would then see the default value
class InputFieldSortingAnonClassConstructionTimeReadNameOrderSliceViolation {
	final Object alpha = new Object() { // violation: Field 'alpha' must appear after 'beta' (dependency order).
		final String snapshot = String.valueOf(beta);
	};
	final Object beta = new Object() {
	};
}
// === end ===

// === case: anonclass_ctor_arg_literal ===
class InputFieldSortingAnonClassCtorArgLiteralSliceViolation {
	final Thread worker = new Thread("w") { // violation: Field 'worker' with an anonymous class initializer must appear after 'label'.
	};
	final String label = "w";
}
// === end ===

// === case: anonclass_cycle_through_ctor_arg ===
// skip-reason: cannot reorder fields: they have a circular dependency
class InputFieldSortingAnonClassCycleThroughCtorArgSliceViolation {
	final Thread worker = new Thread(this.label) { // violation: Field 'worker' must appear after 'label' (dependency order).
	};
	final String label = worker.getName();

	long count;
	int index; // violation: Field 'index' (type 'int') must appear before 'count' (type 'long').
}
// === end ===

// === case: anonclass_dependency_and_free_plain ===
class InputFieldSortingAnonClassDependencyAndFreePlainSliceViolation {
	final Object holder = new Object() { // violation: Field 'holder' must appear after 'label' (dependency order). // violation: Field 'holder' with an anonymous class initializer must appear after 'name'.
		final String copy = label;
	};
	final String label = "w";
	final String name = "n";
}
// === end ===

// === case: anonclass_double_violation_same_field ===
class InputFieldSortingAnonClassDoubleViolationSameFieldSliceViolation {
	final Thread beta = new Thread() { // violation: Field 'beta' with an anonymous class initializer must appear after 'label'.
	};
	final Thread alpha = new Thread() { // violation: Field 'alpha' with an anonymous class initializer must appear after 'label'.
	};
	final String label = "w";
}
// === end ===

// === case: anonclass_enum_constant_body ===
enum InputFieldSortingAnonClassEnumConstantBodySliceViolation {
	INSTANCE {
		final Thread worker = new Thread() { // violation: Field 'worker' with an anonymous class initializer must appear after 'label'.
		};
		final String label = "w";
	}
}
// === end ===

// === case: anonclass_enum_fields ===
enum InputFieldSortingAnonClassEnumFieldsSliceViolation {
	ALPHA;

	final Thread worker = new Thread() { // violation: Field 'worker' with an anonymous class initializer must appear after 'label'.
	};
	final String label = "w";
}
// === end ===

// === case: anonclass_fields_inside_anon_body ===
class InputFieldSortingAnonClassFieldsInsideAnonBodySliceViolation {
	final Runnable outer = new Runnable() {
		final Thread worker = new Thread() { // violation: Field 'worker' with an anonymous class initializer must appear after 'label'.
		};
		final String label = "w";

		@Override
		public void run() {
		}
	};
}
// === end ===

// === case: anonclass_first_of_three ===
class InputFieldSortingAnonClassFirstOfThreeSliceViolation {
	final Thread worker = new Thread() { // violation: Field 'worker' with an anonymous class initializer must appear after 'alpha'.
	};
	final String alpha = "a";
	final String beta = "b";
}
// === end ===

// === case: anonclass_free_plain_after_chunk_break ===
class InputFieldSortingAnonClassFreePlainAfterChunkBreakSliceViolation {
	final Thread worker = new Thread() { // violation: Field 'worker' with an anonymous class initializer must appear after 'label'.
	};
	String note;
	final String label = "w"; // violation: Field 'label' (final with inline value) must appear before non-final fields.
}
// === end ===

// === case: anonclass_free_plain_after_reader ===
class InputFieldSortingAnonClassFreePlainAfterReaderSliceViolation {
	final Thread worker = new Thread() { // violation: Field 'worker' with an anonymous class initializer must appear after 'name'.
	};
	final String label = worker.getName();
	final String name = "n";
}
// === end ===

// === case: anonclass_in_array_init ===
class InputFieldSortingAnonClassInArrayInitSliceViolation {
	final Thread[] workers = {new Thread() { // violation: Field 'workers' with an anonymous class initializer must appear after 'label'.
	}};
	final String label = "w";
}
// === end ===

// === case: anonclass_in_cast ===
class InputFieldSortingAnonClassInCastSliceViolation {
	final Object worker = (Runnable) new Thread() { // violation: Field 'worker' with an anonymous class initializer must appear after 'label'.
	};
	final String label = "w";
}
// === end ===

// === case: anonclass_in_lambda_body ===
// imports: java.util.function.Supplier
class InputFieldSortingAnonClassInLambdaBodySliceViolation {
	final Supplier<Thread> factory = () -> new Thread() { // violation: Field 'factory' with an anonymous class initializer must appear after 'label'.
	};
	final String label = "w";
}
// === end ===

// === case: anonclass_in_list_of ===
// imports: java.util.List
class InputFieldSortingAnonClassInListOfSliceViolation {
	final List<Runnable> tasks = List.of(new Thread() { // violation: Field 'tasks' with an anonymous class initializer must appear after 'label'.
	});
	final String label = "w";
}
// === end ===

// === case: anonclass_in_ternary ===
class InputFieldSortingAnonClassInTernarySliceViolation {
	final Thread worker = Boolean.getBoolean("x") ? null : new Thread() { // violation: Field 'worker' with an anonymous class initializer must appear after 'label'.
	};
	final String label = "w";
}
// === end ===

// === case: anonclass_inert_plain_reorders_without_merge ===
class InputFieldSortingAnonClassInertPlainReordersWithoutMergeSliceViolation {
	Object first = new Object() { // violation: Field 'first' with an anonymous class initializer must appear after 'plain'.
	};
	Object plain;
}
// === end ===

// === case: anonclass_interface_implicit_modifiers ===
interface InputFieldSortingAnonClassInterfaceImplicitModifiersSliceViolation {
	Thread WORKER = new Thread() { // violation: Field 'WORKER' with an anonymous class initializer must appear after 'LABEL'.
	};
	String LABEL = "w";
}
// === end ===

// === case: anonclass_interleaved_cross_group_reference ===
class InputFieldSortingAnonClassInterleavedCrossGroupReferenceSliceViolation {
	final Object holder = new Object() { // violation: Field 'holder' with an anonymous class initializer must appear after 'label'.
		final int copy = shared;
	};
	static int shared;
	final String label = "w";
}
// === end ===

// === case: anonclass_interleaved_spanning_chunks ===
// skip-reason: cannot reorder fields: an interleaved static or instance field is in the way
class InputFieldSortingAnonClassInterleavedSpanningChunksSliceViolation {
	Thread worker = new Thread() {
	};
	static int shared;
	final String label = "w"; // violation: Field 'label' (final with inline value) must appear before non-final fields.
}
// === end ===

// === case: anonclass_interleaved_static ===
class InputFieldSortingAnonClassInterleavedStaticSliceViolation {
	final Thread worker = new Thread() { // violation: Field 'worker' with an anonymous class initializer must appear after 'label'.
	};
	static int shared;
	final String label = "w";
}
// === end ===

// === case: anonclass_javadoc ===
class InputFieldSortingAnonClassJavadocSliceViolation {
	/** The background worker. */
	final Thread worker = new Thread() { // violation: Field 'worker' with an anonymous class initializer must appear after 'label'.
	};
	final String label = "w";
}
// === end ===

// === case: anonclass_lambda_forward_reference ===
class InputFieldSortingAnonClassLambdaForwardReferenceSliceViolation {
	final Runnable action = () -> System.out.println(this.name); // violation: Field 'action' must appear after 'name' (dependency order).
	final String name = "test";
}
// === end ===

// === case: anonclass_leading_line_comment ===
class InputFieldSortingAnonClassLeadingLineCommentSliceViolation {
	// runs in the background
	final Thread worker = new Thread() { // violation: Field 'worker' with an anonymous class initializer must appear after 'label'.
	};
	final String label = "w";
}
// === end ===

// === case: anonclass_local_class ===
class InputFieldSortingAnonClassLocalClassSliceViolation {
	void build() {
		class Local {
			final Thread worker = new Thread() { // violation: Field 'worker' with an anonymous class initializer must appear after 'label'.
			};
			final String label = "w";
		}
	}
}
// === end ===

// === case: anonclass_local_class_in_lambda ===
// imports: java.util.function.Supplier
class InputFieldSortingAnonClassLocalClassInLambdaSliceViolation {
	final Supplier<Object> factory = () -> { // violation: Field 'factory' must appear after 'label' (dependency order).
		class Local {
			String copy() {
				return label;
			}
		}

		return new Local();
	};
	final String label = "w";
}
// === end ===

// === case: anonclass_middle_of_three ===
class InputFieldSortingAnonClassMiddleOfThreeSliceViolation {
	final String alpha = "a";
	final Thread worker = new Thread() { // violation: Field 'worker' with an anonymous class initializer must appear after 'beta'.
	};
	final String beta = "b";
}
// === end ===

// === case: anonclass_multi_var_all_anon ===
class InputFieldSortingAnonClassMultiVarAllAnonSliceViolation {
	final Thread alpha = new Thread() { // violation: Field 'alpha' with an anonymous class initializer must appear after 'label'. // violation: Field 'beta' with an anonymous class initializer must appear after 'label'.
	}, beta = new Thread() {
	};
	final String label = "w";
}
// === end ===

// === case: anonclass_multi_var_all_anon_secondary_read ===
class InputFieldSortingAnonClassMultiVarAllAnonSecondaryReadSliceViolation {
	final Object a = new Object() { // violation: Field 'a' with an anonymous class initializer must appear after 'name'. // violation: Field 'b' with an anonymous class initializer must appear after 'name'.
	}, b = new Object() {
	};
	final String label = b.toString();
	final String name = "n";
}
// === end ===

// === case: anonclass_multi_var_all_free ===
class InputFieldSortingAnonClassMultiVarAllFreeSliceViolation {
	final Object anon = new Object() { // violation: Field 'anon' with an anonymous class initializer must appear after 'p'.
	};
	final int p = 1, q = 2;
}
// === end ===

// === case: anonclass_multi_var_all_readers_with_free_sibling ===
class InputFieldSortingAnonClassMultiVarAllReadersWithFreeSiblingSliceViolation {
	final Object anon = new Object() { // violation: Field 'anon' with an anonymous class initializer must appear after 'name'.
	};
	final int p = anon.hashCode(), q = anon.hashCode();
	final String name = "n";
}
// === end ===

// === case: anonclass_multi_var_anon_first_with_sibling ===
// skip-reason: cannot reorder fields: a multi-variable declaration mixes anonymous class and plain initializers
class InputFieldSortingAnonClassMultiVarAnonFirstWithSiblingSliceViolation {
	final Object task = new Thread() { // violation: Field 'task' with an anonymous class initializer must appear after 'name'.
	}, label = "w";
	final String name = "n";
}
// === end ===

// === case: anonclass_multi_var_mixed_other_group ===
class InputFieldSortingAnonClassMultiVarMixedOtherGroupSliceViolation {
	static final Object LABEL = "w", TASK = new Thread() {
	};

	final String zebra = "z";
	final String alpha = "a"; // violation: Field 'alpha' must appear before 'zebra' (alphabetical order, same type).
}
// === end ===

// === case: anonclass_multi_var_reader_mixed ===
// skip-reason: cannot reorder fields: a multi-variable declaration mixes names that read an anonymous class field and names that must precede one
class InputFieldSortingAnonClassMultiVarReaderMixedSliceViolation {
	final Object anon = new Object() { // violation: Field 'anon' with an anonymous class initializer must appear after 'p'.
	};
	final int p = 1, q = anon.hashCode();
}
// === end ===

// === case: anonclass_multi_var_reader_mixed_free_last ===
// skip-reason: cannot reorder fields: a multi-variable declaration mixes names that read an anonymous class field and names that must precede one
class InputFieldSortingAnonClassMultiVarReaderMixedFreeLastSliceViolation {
	final Object anon = new Object() { // violation: Field 'anon' with an anonymous class initializer must appear after 'b'.
	};
	final int a = anon.hashCode(), b = 1;
}
// === end ===

// === case: anonclass_multi_var_reader_mixed_free_middle ===
// skip-reason: cannot reorder fields: a multi-variable declaration mixes names that read an anonymous class field and names that must precede one
class InputFieldSortingAnonClassMultiVarReaderMixedFreeMiddleSliceViolation {
	final Object anon = new Object() { // violation: Field 'anon' with an anonymous class initializer must appear after 'b'.
	};
	final int a = anon.hashCode(), b = 1, c = anon.hashCode();
}
// === end ===

// === case: anonclass_multi_var_reader_mixed_reader_middle ===
// skip-reason: cannot reorder fields: a multi-variable declaration mixes names that read an anonymous class field and names that must precede one
class InputFieldSortingAnonClassMultiVarReaderMixedReaderMiddleSliceViolation {
	final Object anon = new Object() { // violation: Field 'anon' with an anonymous class initializer must appear after 'a'.
	};
	final int a = 1, b = anon.hashCode(), c = 2;
}
// === end ===

// === case: anonclass_multi_var_reader_mixed_static ===
// skip-reason: cannot reorder fields: a multi-variable declaration mixes names that read an anonymous class field and names that must precede one
class InputFieldSortingAnonClassMultiVarReaderMixedStaticSliceViolation {
	static final Object ANON = new Object() { // violation: Field 'ANON' with an anonymous class initializer must appear after 'P'.
	};
	static final int P = 1, Q = ANON.hashCode();
}
// === end ===

// === case: anonclass_multi_var_reader_mixed_static_other_group_sorts ===
// skip-reason: cannot reorder fields: a multi-variable declaration mixes names that read an anonymous class field and names that must precede one
class InputFieldSortingAnonClassMultiVarReaderMixedStaticOtherGroupSortsSliceViolation {
	static final Object ANON = new Object() { // violation: Field 'ANON' with an anonymous class initializer must appear after 'P'.
	};
	static final int P = 1, Q = ANON.hashCode();

	final String zebra = "z";
	final String alpha = "a"; // violation: Field 'alpha' must appear before 'zebra' (alphabetical order, same type).
}
// === end ===

// === case: anonclass_multi_var_reader_mixed_transitive_field ===
// skip-reason: cannot reorder fields: a multi-variable declaration mixes names that read an anonymous class field and names that must precede one
class InputFieldSortingAnonClassMultiVarReaderMixedTransitiveFieldSliceViolation {
	final Object anon = new Object() { // violation: Field 'anon' with an anonymous class initializer must appear after 'p'.
	};
	final int base = anon.hashCode();
	final int p = 1, q = base + 1;
}
// === end ===

// === case: anonclass_multi_var_reader_mixed_transitive_sibling ===
// skip-reason: cannot reorder fields: a multi-variable declaration mixes names that read an anonymous class field and names that must precede one
class InputFieldSortingAnonClassMultiVarReaderMixedTransitiveSiblingSliceViolation {
	final Object anon = new Object() { // violation: Field 'anon' with an anonymous class initializer must appear after 'c'.
	};
	final int a = anon.hashCode(), b = a + 1, c = 1;
}
// === end ===

// === case: anonclass_multi_var_reader_other_chunk_no_anon ===
class InputFieldSortingAnonClassMultiVarReaderOtherChunkNoAnonSliceViolation {
	final Object anon = new Object() {
	};

	int zeta;
	int p = 1, q = anon.hashCode(); // violation: Field 'p' must appear before 'zeta' (alphabetical order, same type).
}
// === end ===

// === case: anonclass_multi_var_second_declarator_before_plain ===
// skip-reason: cannot reorder fields: a multi-variable declaration mixes anonymous class and plain initializers
class InputFieldSortingAnonClassMultiVarSecondDeclaratorBeforePlainSliceViolation {
	final Object label = "w", task = new Thread() { // violation: Field 'task' with an anonymous class initializer must appear after 'name'.
	};
	final String name = "n";
}
// === end ===

// === case: anonclass_nested_static_class ===
class InputFieldSortingAnonClassNestedStaticClassSliceViolation {
	static class Inner {
		final Thread worker = new Thread() { // violation: Field 'worker' with an anonymous class initializer must appear after 'label'.
		};
		final String label = "w";
	}
}
// === end ===

// === case: anonclass_new_object_with_body ===
class InputFieldSortingAnonClassNewObjectWithBodySliceViolation {
	final Object lock = new Object() { // violation: Field 'lock' with an anonymous class initializer must appear after 'label'.
	};
	final String label = "w";
}
// === end ===

// === case: anonclass_nonfinal_anon_before_nonfinal_plain ===
class InputFieldSortingAnonClassNonfinalAnonBeforeNonfinalPlainSliceViolation {
	Thread worker = new Thread() { // violation: Field 'worker' with an anonymous class initializer must appear after 'label'.
	};
	String label;
}
// === end ===

// === case: anonclass_order_tie_released_together ===
class InputFieldSortingAnonClassOrderTieReleasedTogetherSliceViolation {
	final Thread aLPHA = new Thread() { // violation: Field 'aLPHA' with an anonymous class initializer must appear after 'label'.
	};
	final Thread alpha = new Thread() { // violation: Field 'alpha' with an anonymous class initializer must appear after 'label'.
	};
	final String label = "w";
}
// === end ===

// === case: anonclass_pair_ctor_arg_dependency_over_type ===
// imports: java.util.TimerTask
// skip-reason: cannot reorder fields: a field would move to or above an earlier field whose initializer reads it, which would then see the default value
class InputFieldSortingAnonClassPairCtorArgDependencyOverTypeSliceViolation {
	final Thread worker = new Thread(this.job) { // violation: Field 'worker' must appear after 'job' (dependency order).
	};
	final TimerTask job = new TimerTask() {
		@Override
		public void run() {
		}
	};
}
// === end ===

// === case: anonclass_pattern_in_string_initializer ===
class InputFieldSortingAnonClassPatternInStringInitializerSliceViolation {
	final String zebra = "new Runnable() {";
	final String alpha = "hello"; // violation: Field 'alpha' must appear before 'zebra' (alphabetical order, same type).
}
// === end ===

// === case: anonclass_pinned_later_declarator_skips ===
// skip-reason: cannot reorder fields: a field would move past a name bound in a multi-variable declaration
class InputFieldSortingAnonClassPinnedLaterDeclaratorSkipsSliceViolation {
	final Object task = new Object() { // violation: Field 'task' with an anonymous class initializer must appear after 'label'.
	};
	final String label = "w", note = String.valueOf(1);
}
// === end ===