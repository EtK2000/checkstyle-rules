package com.etk2000.checkstyle.inputs.fieldsorting;

// === case: anonclass_annotated_instance ===
class InputFieldSortingAnonClassAnnotatedInstanceSliceViolation {
	final String label = "w";
	@Deprecated
	final Thread worker = new Thread() {
	};
}
// === end ===

// === case: anonclass_anon_ctor_arg_reads_later_plain ===
class InputFieldSortingAnonClassAnonCtorArgReadsLaterPlainSliceViolation {
	final String label = "w";
	final Thread worker = new Thread(this.label) {
	};
}
// === end ===

// === case: anonclass_anon_plain_anon_plain_partial ===
class InputFieldSortingAnonClassAnonPlainAnonPlainPartialSliceViolation {
	final String alpha = "a", beta = "b";
	final Thread first = new Thread() {
	};
	final Thread second = new Thread() {
	};
}
// === end ===

// === case: anonclass_blank_line_between ===
class InputFieldSortingAnonClassBlankLineBetweenSliceViolation {
	final String label = "w";
	final Thread worker = new Thread() {
	};
}
// === end ===

// === case: anonclass_body_forward_reference_between_anons ===
class InputFieldSortingAnonClassBodyForwardReferenceBetweenAnonsSliceViolation {
	final int count = 0;
	final Runnable alpha = new Runnable() {
		@Override
		public void run() {
			beta.run();
		}
	};
	final Runnable beta = new Runnable() {
		@Override
		public void run() {
			System.out.println("beta");
		}
	};
}
// === end ===

// === case: anonclass_body_reads_nonfinal_field ===
class InputFieldSortingAnonClassBodyReadsNonfinalFieldSliceViolation {
	final String name = "x";
	final Runnable task = new Runnable() {
		@Override
		public void run() {
			++counter;
		}
	};

	int counter;
}
// === end ===

// === case: anonclass_chunk_nonfinal_anon_before_final_plain ===
class InputFieldSortingAnonClassChunkNonfinalAnonBeforeFinalPlainSliceViolation {
	final String label = "w";

	Thread task = new Thread() {
	};
}
// === end ===

// === case: anonclass_chunk_nonfinal_plain_before_anon ===
class InputFieldSortingAnonClassChunkNonfinalPlainBeforeAnonSliceViolation {
	final Thread task = new Thread() {
	};

	String label;
}
// === end ===

// === case: anonclass_construction_time_read_name_order ===
// skip-reason: cannot reorder fields: a field would move to or above an earlier field whose initializer reads it, which would then see the default value
class InputFieldSortingAnonClassConstructionTimeReadNameOrderSliceViolation {
	final Object alpha = new Object() {
		final String snapshot = String.valueOf(beta);
	};
	final Object beta = new Object() {
	};
}
// === end ===

// === case: anonclass_ctor_arg_literal ===
class InputFieldSortingAnonClassCtorArgLiteralSliceViolation {
	final String label = "w";
	final Thread worker = new Thread("w") {
	};
}
// === end ===

// === case: anonclass_cycle_through_ctor_arg ===
// skip-reason: cannot reorder fields: they have a circular dependency
class InputFieldSortingAnonClassCycleThroughCtorArgSliceViolation {
	final Thread worker = new Thread(this.label) {
	};
	final String label = worker.getName();

	long count;
	int index;
}
// === end ===

// === case: anonclass_dependency_and_free_plain ===
class InputFieldSortingAnonClassDependencyAndFreePlainSliceViolation {
	final String label = "w", name = "n";
	final Object holder = new Object() {
		final String copy = label;
	};
}
// === end ===

// === case: anonclass_double_violation_same_field ===
class InputFieldSortingAnonClassDoubleViolationSameFieldSliceViolation {
	final String label = "w";
	final Thread beta = new Thread() {
	};
	final Thread alpha = new Thread() {
	};
}
// === end ===

// === case: anonclass_enum_constant_body ===
enum InputFieldSortingAnonClassEnumConstantBodySliceViolation {
	INSTANCE {
		final String label = "w";
		final Thread worker = new Thread() {
		};
	}
}
// === end ===

// === case: anonclass_enum_fields ===
enum InputFieldSortingAnonClassEnumFieldsSliceViolation {
	ALPHA;

	final String label = "w";
	final Thread worker = new Thread() {
	};
}
// === end ===

// === case: anonclass_fields_inside_anon_body ===
class InputFieldSortingAnonClassFieldsInsideAnonBodySliceViolation {
	final Runnable outer = new Runnable() {
		final String label = "w";
		final Thread worker = new Thread() {
		};

		@Override
		public void run() {
		}
	};
}
// === end ===

// === case: anonclass_first_of_three ===
class InputFieldSortingAnonClassFirstOfThreeSliceViolation {
	final String alpha = "a", beta = "b";
	final Thread worker = new Thread() {
	};
}
// === end ===

// === case: anonclass_free_plain_after_chunk_break ===
class InputFieldSortingAnonClassFreePlainAfterChunkBreakSliceViolation {
	final String label = "w";
	final Thread worker = new Thread() {
	};

	String note;
}
// === end ===

// === case: anonclass_free_plain_after_reader ===
class InputFieldSortingAnonClassFreePlainAfterReaderSliceViolation {
	final String name = "n";
	final Thread worker = new Thread() {
	};
	final String label = worker.getName();
}
// === end ===

// === case: anonclass_in_array_init ===
class InputFieldSortingAnonClassInArrayInitSliceViolation {
	final String label = "w";
	final Thread[] workers = {new Thread() {
	}};
}
// === end ===

// === case: anonclass_in_cast ===
class InputFieldSortingAnonClassInCastSliceViolation {
	final String label = "w";
	final Object worker = (Runnable) new Thread() {
	};
}
// === end ===

// === case: anonclass_in_lambda_body ===
// imports: java.util.function.Supplier
class InputFieldSortingAnonClassInLambdaBodySliceViolation {
	final String label = "w";
	final Supplier<Thread> factory = () -> new Thread() {
	};
}
// === end ===

// === case: anonclass_in_list_of ===
// imports: java.util.List
class InputFieldSortingAnonClassInListOfSliceViolation {
	final String label = "w";
	final List<Runnable> tasks = List.of(new Thread() {
	});
}
// === end ===

// === case: anonclass_in_ternary ===
class InputFieldSortingAnonClassInTernarySliceViolation {
	final String label = "w";
	final Thread worker = Boolean.getBoolean("x") ? null : new Thread() {
	};
}
// === end ===

// === case: anonclass_inert_plain_reorders_without_merge ===
class InputFieldSortingAnonClassInertPlainReordersWithoutMergeSliceViolation {
	Object plain;
	Object first = new Object() {
	};
}
// === end ===

// === case: anonclass_interface_implicit_modifiers ===
interface InputFieldSortingAnonClassInterfaceImplicitModifiersSliceViolation {
	String LABEL = "w";
	Thread WORKER = new Thread() {
	};
}
// === end ===

// === case: anonclass_interleaved_cross_group_reference ===
class InputFieldSortingAnonClassInterleavedCrossGroupReferenceSliceViolation {
	final String label = "w";
	static int shared;
	final Object holder = new Object() {
		final int copy = shared;
	};
}
// === end ===

// === case: anonclass_interleaved_spanning_chunks ===
// skip-reason: cannot reorder fields: an interleaved static or instance field is in the way
class InputFieldSortingAnonClassInterleavedSpanningChunksSliceViolation {
	Thread worker = new Thread() {
	};
	static int shared;
	final String label = "w";
}
// === end ===

// === case: anonclass_interleaved_static ===
class InputFieldSortingAnonClassInterleavedStaticSliceViolation {
	final String label = "w";
	static int shared;
	final Thread worker = new Thread() {
	};
}
// === end ===

// === case: anonclass_javadoc ===
class InputFieldSortingAnonClassJavadocSliceViolation {
	final String label = "w";
	/** The background worker. */
	final Thread worker = new Thread() {
	};
}
// === end ===

// === case: anonclass_lambda_forward_reference ===
class InputFieldSortingAnonClassLambdaForwardReferenceSliceViolation {
	final String name = "test";
	final Runnable action = () -> System.out.println(this.name);
}
// === end ===

// === case: anonclass_leading_line_comment ===
class InputFieldSortingAnonClassLeadingLineCommentSliceViolation {
	final String label = "w";
	// runs in the background
	final Thread worker = new Thread() {
	};
}
// === end ===

// === case: anonclass_local_class ===
class InputFieldSortingAnonClassLocalClassSliceViolation {
	void build() {
		class Local {
			final String label = "w";
			final Thread worker = new Thread() {
			};
		}
	}
}
// === end ===

// === case: anonclass_local_class_in_lambda ===
// imports: java.util.function.Supplier
class InputFieldSortingAnonClassLocalClassInLambdaSliceViolation {
	final String label = "w";
	final Supplier<Object> factory = () -> {
		class Local {
			String copy() {
				return label;
			}
		}

		return new Local();
	};
}
// === end ===

// === case: anonclass_middle_of_three ===
class InputFieldSortingAnonClassMiddleOfThreeSliceViolation {
	final String alpha = "a", beta = "b";
	final Thread worker = new Thread() {
	};
}
// === end ===

// === case: anonclass_multi_var_all_anon ===
class InputFieldSortingAnonClassMultiVarAllAnonSliceViolation {
	final String label = "w";
	final Thread alpha = new Thread() {
	}, beta = new Thread() {
	};
}
// === end ===

// === case: anonclass_multi_var_all_anon_secondary_read ===
class InputFieldSortingAnonClassMultiVarAllAnonSecondaryReadSliceViolation {
	final String name = "n";
	final Object a = new Object() {
	}, b = new Object() {
	};
	final String label = b.toString();
}
// === end ===

// === case: anonclass_multi_var_all_free ===
class InputFieldSortingAnonClassMultiVarAllFreeSliceViolation {
	final int p = 1, q = 2;
	final Object anon = new Object() {
	};
}
// === end ===

// === case: anonclass_multi_var_all_readers_with_free_sibling ===
class InputFieldSortingAnonClassMultiVarAllReadersWithFreeSiblingSliceViolation {
	final String name = "n";
	final Object anon = new Object() {
	};
	final int p = anon.hashCode(), q = anon.hashCode();
}
// === end ===

// === case: anonclass_multi_var_anon_first_with_sibling ===
// skip-reason: cannot reorder fields: a multi-variable declaration mixes anonymous class and plain initializers
class InputFieldSortingAnonClassMultiVarAnonFirstWithSiblingSliceViolation {
	final Object task = new Thread() {
	}, label = "w";
	final String name = "n";
}
// === end ===

// === case: anonclass_multi_var_mixed_other_group ===
class InputFieldSortingAnonClassMultiVarMixedOtherGroupSliceViolation {
	static final Object LABEL = "w", TASK = new Thread() {
	};

	final String alpha = "a", zebra = "z";
}
// === end ===

// === case: anonclass_multi_var_reader_mixed ===
// skip-reason: cannot reorder fields: a multi-variable declaration mixes names that read an anonymous class field and names that must precede one
class InputFieldSortingAnonClassMultiVarReaderMixedSliceViolation {
	final Object anon = new Object() {
	};
	final int p = 1, q = anon.hashCode();
}
// === end ===

// === case: anonclass_multi_var_reader_mixed_free_last ===
// skip-reason: cannot reorder fields: a multi-variable declaration mixes names that read an anonymous class field and names that must precede one
class InputFieldSortingAnonClassMultiVarReaderMixedFreeLastSliceViolation {
	final Object anon = new Object() {
	};
	final int a = anon.hashCode(), b = 1;
}
// === end ===

// === case: anonclass_multi_var_reader_mixed_free_middle ===
// skip-reason: cannot reorder fields: a multi-variable declaration mixes names that read an anonymous class field and names that must precede one
class InputFieldSortingAnonClassMultiVarReaderMixedFreeMiddleSliceViolation {
	final Object anon = new Object() {
	};
	final int a = anon.hashCode(), b = 1, c = anon.hashCode();
}
// === end ===

// === case: anonclass_multi_var_reader_mixed_reader_middle ===
// skip-reason: cannot reorder fields: a multi-variable declaration mixes names that read an anonymous class field and names that must precede one
class InputFieldSortingAnonClassMultiVarReaderMixedReaderMiddleSliceViolation {
	final Object anon = new Object() {
	};
	final int a = 1, b = anon.hashCode(), c = 2;
}
// === end ===

// === case: anonclass_multi_var_reader_mixed_static ===
// skip-reason: cannot reorder fields: a multi-variable declaration mixes names that read an anonymous class field and names that must precede one
class InputFieldSortingAnonClassMultiVarReaderMixedStaticSliceViolation {
	static final Object ANON = new Object() {
	};
	static final int P = 1, Q = ANON.hashCode();
}
// === end ===

// === case: anonclass_multi_var_reader_mixed_static_other_group_sorts ===
// skip-reason: cannot reorder fields: a multi-variable declaration mixes names that read an anonymous class field and names that must precede one
class InputFieldSortingAnonClassMultiVarReaderMixedStaticOtherGroupSortsSliceViolation {
	static final Object ANON = new Object() {
	};
	static final int P = 1, Q = ANON.hashCode();

	final String alpha = "a", zebra = "z";
}
// === end ===

// === case: anonclass_multi_var_reader_mixed_transitive_field ===
// skip-reason: cannot reorder fields: a multi-variable declaration mixes names that read an anonymous class field and names that must precede one
class InputFieldSortingAnonClassMultiVarReaderMixedTransitiveFieldSliceViolation {
	final Object anon = new Object() {
	};
	final int base = anon.hashCode();
	final int p = 1, q = base + 1;
}
// === end ===

// === case: anonclass_multi_var_reader_mixed_transitive_sibling ===
// skip-reason: cannot reorder fields: a multi-variable declaration mixes names that read an anonymous class field and names that must precede one
class InputFieldSortingAnonClassMultiVarReaderMixedTransitiveSiblingSliceViolation {
	final Object anon = new Object() {
	};
	final int a = anon.hashCode(), b = a + 1, c = 1;
}
// === end ===

// === case: anonclass_multi_var_reader_other_chunk_no_anon ===
class InputFieldSortingAnonClassMultiVarReaderOtherChunkNoAnonSliceViolation {
	final Object anon = new Object() {
	};

	int p = 1, q = anon.hashCode();
	int zeta;
}
// === end ===

// === case: anonclass_multi_var_second_declarator_before_plain ===
// skip-reason: cannot reorder fields: a multi-variable declaration mixes anonymous class and plain initializers
class InputFieldSortingAnonClassMultiVarSecondDeclaratorBeforePlainSliceViolation {
	final Object label = "w", task = new Thread() {
	};
	final String name = "n";
}
// === end ===

// === case: anonclass_nested_static_class ===
class InputFieldSortingAnonClassNestedStaticClassSliceViolation {
	static class Inner {
		final String label = "w";
		final Thread worker = new Thread() {
		};
	}
}
// === end ===

// === case: anonclass_new_object_with_body ===
class InputFieldSortingAnonClassNewObjectWithBodySliceViolation {
	final String label = "w";
	final Object lock = new Object() {
	};
}
// === end ===

// === case: anonclass_nonfinal_anon_before_nonfinal_plain ===
class InputFieldSortingAnonClassNonfinalAnonBeforeNonfinalPlainSliceViolation {
	String label;
	Thread worker = new Thread() {
	};
}
// === end ===

// === case: anonclass_order_tie_released_together ===
class InputFieldSortingAnonClassOrderTieReleasedTogetherSliceViolation {
	final String label = "w";
	final Thread aLPHA = new Thread() {
	};
	final Thread alpha = new Thread() {
	};
}
// === end ===

// === case: anonclass_pair_ctor_arg_dependency_over_type ===
// imports: java.util.TimerTask
// skip-reason: cannot reorder fields: a field would move to or above an earlier field whose initializer reads it, which would then see the default value
class InputFieldSortingAnonClassPairCtorArgDependencyOverTypeSliceViolation {
	final Thread worker = new Thread(this.job) {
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
	final String alpha = "hello", zebra = "new Runnable() {";
}
// === end ===

// === case: anonclass_pinned_later_declarator_skips ===
// skip-reason: cannot reorder fields: a field would move past a name bound in a multi-variable declaration
class InputFieldSortingAnonClassPinnedLaterDeclaratorSkipsSliceViolation {
	final Object task = new Object() {
	};
	final String label = "w", note = String.valueOf(1);
}
// === end ===