package com.etk2000.checkstyle.inputs.fieldsorting;

// === case: anonclass_pinned_plain_stays_after_anon_reorders ===
class InputFieldSortingAnonClassPinnedPlainStaysAfterAnonReordersSliceViolation {
	final String label = "w";
	final Thread worker = new Thread() {
	};
	final Object note = "n";
}
// === end ===

// === case: anonclass_plain_reads_later_anon ===
// skip-reason: cannot reorder fields: a field would move to or above an earlier field whose initializer reads it, which would then see the default value
class InputFieldSortingAnonClassPlainReadsLaterAnonSliceViolation {
	final String label = String.valueOf(this.task);
	final Thread task = new Thread() {
	};
}
// === end ===

// === case: anonclass_qualified_type ===
class InputFieldSortingAnonClassQualifiedTypeSliceViolation {
	final String label = "w";
	final Thread worker = new java.lang.Thread() {
	};
}
// === end ===

// === case: anonclass_record_static ===
record InputFieldSortingAnonClassRecordStaticSliceViolation(int x) {
	static final String LABEL = "w";
	static final Thread WORKER = new Thread() {
	};
}
// === end ===

// === case: anonclass_reference_through_anon_method ===
class InputFieldSortingAnonClassReferenceThroughAnonMethodSliceViolation {
	final String label = "w";
	final Object holder = new Object() {
		final String copy = read();

		String read() {
			return label;
		}
	};
}
// === end ===

// === case: anonclass_self_reference ===
class InputFieldSortingAnonClassSelfReferenceSliceViolation {
	final String label = "w";
	final Object holder = new Object() {
		final Object self = holder;
	};
}
// === end ===

// === case: anonclass_shadow_bare_this_member ===
class InputFieldSortingAnonClassShadowBareThisMemberSliceViolation {
	final String label = "w";
	final Object holder = new Object() {
		final String label = "inner";
		final String copy = this.label;
	};
}
// === end ===

// === case: anonclass_shadow_ctor_arg_unaffected ===
class InputFieldSortingAnonClassShadowCtorArgUnaffectedSliceViolation {
	final String label = "w";
	final Thread worker = new Thread(this.label) {
		final String label = "inner";
	};
}
// === end ===

// === case: anonclass_shadow_init_block_assigns_member ===
class InputFieldSortingAnonClassShadowInitBlockAssignsMemberSliceViolation {
	final String label = "w";
	final Object holder = new Object() {
		String label;

		{
			label = "x";
		}
	};
}
// === end ===

// === case: anonclass_shadow_init_block_local_not_a_dependency ===
class InputFieldSortingAnonClassShadowInitBlockLocalNotADependencySliceViolation {
	final String label = "w";
	final Object holder = new Object() {
		final int seed = 1;

		{
			final var label = "local";
			System.out.println(label);
		}
	};
}
// === end ===

// === case: anonclass_shadow_interface_implicit_static ===
interface InputFieldSortingAnonClassShadowInterfaceImplicitStaticSliceViolation {
	String LABEL = "w";
	Object HOLDER = new Object() {
		static final String LABEL = "inner";
		static final String COPY = LABEL;
	};
}
// === end ===

// === case: anonclass_shadow_lambda_param_not_a_dependency ===
// imports: java.util.function.Function
class InputFieldSortingAnonClassShadowLambdaParamNotADependencySliceViolation {
	final String label = "w";
	final Object holder = new Object() {
		final Function<String, String> copy = label -> label;
	};
}
// === end ===

// === case: anonclass_shadow_method_name_not_a_dependency ===
class InputFieldSortingAnonClassShadowMethodNameNotADependencySliceViolation {
	final String label = "w";
	final Object holder = new Object() {
		final String copy = label();

		String label() {
			return "x";
		}
	};
}
// === end ===

// === case: anonclass_shadow_multi_var_member_first ===
class InputFieldSortingAnonClassShadowMultiVarMemberFirstSliceViolation {
	final String label = "w";
	final Object holder = new Object() {
		final String label = "inner", copy = label;
	};
}
// === end ===

// === case: anonclass_shadow_multi_var_member_last ===
class InputFieldSortingAnonClassShadowMultiVarMemberLastSliceViolation {
	final String label = "w";
	final Object holder = new Object() {
		final String alpha = "x", label = "inner";
		final String copy = label;
	};
}
// === end ===

// === case: anonclass_shadow_multi_var_member_middle ===
class InputFieldSortingAnonClassShadowMultiVarMemberMiddleSliceViolation {
	final String label = "w";
	final Object holder = new Object() {
		final String alpha = "x", label = "inner", omega = label;
	};
}
// === end ===

// === case: anonclass_shadow_nested_ctor_arg ===
class InputFieldSortingAnonClassShadowNestedCtorArgSliceViolation {
	final String label = "w";
	final Object holder = new Object() {
		final String label = "inner";
		final Thread inner = new Thread(label) {
		};
	};
}
// === end ===

// === case: anonclass_shadow_nested_member_scoped_to_nested ===
class InputFieldSortingAnonClassShadowNestedMemberScopedToNestedSliceViolation {
	final String label = "w";
	final Object holder = new Object() {
		final String copy = label;
		final Object inner = new Object() {
			final String label = "inner";
		};
	};
}
// === end ===

// === case: anonclass_shadow_nested_own_read ===
class InputFieldSortingAnonClassShadowNestedOwnReadSliceViolation {
	final String label = "w";
	final Object holder = new Object() {
		final Object inner = new Object() {
			final String label = "inner";
			final String copy = label;
		};
	};
}
// === end ===

// === case: anonclass_shadow_other_name_still_dependency ===
class InputFieldSortingAnonClassShadowOtherNameStillDependencySliceViolation {
	final String label = "w", name = "n";
	final Object holder = new Object() {
		final String label = "inner";
		final String copy = label + name;
	};
}
// === end ===

// === case: anonclass_shadow_outer_member_in_nested ===
class InputFieldSortingAnonClassShadowOuterMemberInNestedSliceViolation {
	final String label = "w";
	final Object holder = new Object() {
		final String label = "inner";
		final Object inner = new Object() {
			final String copy = label;
		};
	};
}
// === end ===

// === case: anonclass_shadow_outer_multi_var_secondary ===
class InputFieldSortingAnonClassShadowOuterMultiVarSecondarySliceViolation {
	final String alpha = "a", label = "w";
	final Object holder = new Object() {
		final String label = "inner";
		final String copy = label;
	};
}
// === end ===

// === case: anonclass_shadow_qualified_outer_this ===
class InputFieldSortingAnonClassShadowQualifiedOuterThisSliceViolation {
	final String label = "w";
	final Object holder = new Object() {
		final String copy = InputFieldSortingAnonClassShadowQualifiedOuterThisSliceViolation.this.label;
		final String label = "inner";
	};
}
// === end ===

// === case: anonclass_shadow_qualified_outer_this_init_block ===
class InputFieldSortingAnonClassShadowQualifiedOuterThisInitBlockSliceViolation {
	final String label = "w";
	final Object holder = new Object() {
		String label;

		{
			System.out.println(InputFieldSortingAnonClassShadowQualifiedOuterThisInitBlockSliceViolation.this.label);
		}
	};
}
// === end ===

// === case: anonclass_shadow_qualified_outer_this_nested ===
class InputFieldSortingAnonClassShadowQualifiedOuterThisNestedSliceViolation {
	final String label = "w";
	final Object holder = new Object() {
		final String label = "inner";
		final Object inner = new Object() {
			final String copy = InputFieldSortingAnonClassShadowQualifiedOuterThisNestedSliceViolation.this.label;
		};
	};
}
// === end ===

// === case: anonclass_shadow_static_member_instance_read ===
class InputFieldSortingAnonClassShadowStaticMemberInstanceReadSliceViolation {
	static final String LABEL = "w";
	static final Object HOLDER = new Object() {
		static final String LABEL = "inner";

		final String copy = LABEL;
	};
}
// === end ===

// === case: anonclass_shadow_static_member_static_init ===
class InputFieldSortingAnonClassShadowStaticMemberStaticInitSliceViolation {
	static final String LABEL = "w";
	static final Object HOLDER = new Object() {
		static final String LABEL = "inner";

		static {
			System.out.println(LABEL);
		}
	};
}
// === end ===

// === case: anonclass_shadowed_member_name ===
class InputFieldSortingAnonClassShadowedMemberNameSliceViolation {
	final String label = "w";
	final Object holder = new Object() {
		final String label = "inner";
		final String copy = label;
	};
}
// === end ===

// === case: anonclass_skip_method_body ===
class InputFieldSortingAnonClassSkipMethodBodySliceViolation {
	final String label = "w";
	final Object holder = new Object() {
		String copy() {
			return label;
		}
	};
}
// === end ===

// === case: anonclass_skip_nested_anon_method_body ===
class InputFieldSortingAnonClassSkipNestedAnonMethodBodySliceViolation {
	final String label = "w";
	final Object holder = new Object() {
		final Object inner = new Object() {
			String copy() {
				return label;
			}
		};
	};
}
// === end ===

// === case: anonclass_skip_nested_class ===
class InputFieldSortingAnonClassSkipNestedClassSliceViolation {
	static final String LABEL = "w";
	static final Object HOLDER = new Object() {
		class Inner {
			final String copy = LABEL;
		}
	};
}
// === end ===

// === case: anonclass_skip_nested_enum ===
class InputFieldSortingAnonClassSkipNestedEnumSliceViolation {
	static final String LABEL = "w";
	static final Object HOLDER = new Object() {
		enum Inner {
			A;

			static final String COPY = LABEL;
		}
	};
}
// === end ===

// === case: anonclass_skip_nested_interface ===
class InputFieldSortingAnonClassSkipNestedInterfaceSliceViolation {
	static final String LABEL = "w";
	static final Object HOLDER = new Object() {
		interface Inner {
			String COPY = LABEL;
		}
	};
}
// === end ===

// === case: anonclass_skip_nested_record ===
class InputFieldSortingAnonClassSkipNestedRecordSliceViolation {
	static final String LABEL = "w";
	static final Object HOLDER = new Object() {
		record Inner() {
			static final String COPY = LABEL;
		}
	};
}
// === end ===

// === case: anonclass_skip_static_method_body ===
class InputFieldSortingAnonClassSkipStaticMethodBodySliceViolation {
	static final String LABEL = "w";
	static final Object HOLDER = new Object() {
		static String copy() {
			return LABEL;
		}
	};
}
// === end ===

// === case: anonclass_static_annotated ===
// skip-reason: cannot reorder fields: a static field carries annotations
class InputFieldSortingAnonClassStaticAnnotatedSliceViolation {
	@Deprecated
	static final Thread WORKER = new Thread() {
	};
	static final String LABEL = "w";
}
// === end ===

// === case: anonclass_static_anon_before_plain ===
class InputFieldSortingAnonClassStaticAnonBeforePlainSliceViolation {
	static final String LABEL = "w";
	static final Thread WORKER = new Thread() {
	};
}
// === end ===

// === case: anonclass_text_block_in_body ===
class InputFieldSortingAnonClassTextBlockInBodySliceViolation {
	final String label = "w";
	final Object holder = new Object() {
		final String text = """
				};
				""";
	};
}
// === end ===

// === case: anonclass_trailing_comment_on_close ===
class InputFieldSortingAnonClassTrailingCommentOnCloseSliceViolation {
	final String label = "w";
	final Thread worker = new Thread() {
	}; // background worker
}
// === end ===

// === case: anonclass_transitive_dependency_on_later_plain ===
// skip-reason: cannot reorder fields: a field would move to or above an earlier field whose initializer reads it, which would then see the default value
class InputFieldSortingAnonClassTransitiveDependencyOnLaterPlainSliceViolation {
	final Object holder = new Object() {
		final String copy = String.valueOf(source);
	};
	final Object source = new Object() {
		final String copy = label;
	};
	final String label = "w";
}
// === end ===

// === case: anonclass_two_anon_interleaved ===
class InputFieldSortingAnonClassTwoAnonInterleavedSliceViolation {
	final String alpha = "a", beta = "b";
	final Thread first = new Thread() {
	};
	final Thread second = new Thread() {
	};
}
// === end ===

// === case: anonclass_unshadowed_member_name ===
class InputFieldSortingAnonClassUnshadowedMemberNameSliceViolation {
	final String label = "w";
	final Object holder = new Object() {
		final String own = "inner";
		final String copy = own;
	};
}
// === end ===

// === case: anonclass_volatile_nonfinal ===
class InputFieldSortingAnonClassVolatileNonfinalSliceViolation {
	String label;
	volatile Thread worker = new Thread() {
	};
}
// === end ===

// === case: anonclass_walk_instance_field_init ===
class InputFieldSortingAnonClassWalkInstanceFieldInitSliceViolation {
	final String label = "w";
	final Object holder = new Object() {
		final String copy = label;
	};
}
// === end ===

// === case: anonclass_walk_instance_init ===
class InputFieldSortingAnonClassWalkInstanceInitSliceViolation {
	final String label = "w";
	final Object holder = new Object() {
		final int seed = 1;

		{
			System.out.println(label);
		}
	};
}
// === end ===

// === case: anonclass_walk_lambda_in_field_init ===
// imports: java.util.function.Supplier
class InputFieldSortingAnonClassWalkLambdaInFieldInitSliceViolation {
	final String label = "w";
	final Object holder = new Object() {
		final Supplier<String> copy = () -> label;
	};
}
// === end ===

// === case: anonclass_walk_multi_declarator_member ===
class InputFieldSortingAnonClassWalkMultiDeclaratorMemberSliceViolation {
	final String label = "w";
	final Object holder = new Object() {
		final String alpha = "x", copy = label;
	};
}
// === end ===

// === case: anonclass_walk_nested_anon_field_init ===
class InputFieldSortingAnonClassWalkNestedAnonFieldInitSliceViolation {
	final String label = "w";
	final Object holder = new Object() {
		final Object inner = new Object() {
			final String copy = label;
		};
	};
}
// === end ===

// === case: anonclass_walk_static_field_init ===
class InputFieldSortingAnonClassWalkStaticFieldInitSliceViolation {
	static final String LABEL = "w";
	static final Object HOLDER = new Object() {
		static final String COPY = LABEL;
	};
}
// === end ===

// === case: anonclass_walk_static_init ===
class InputFieldSortingAnonClassWalkStaticInitSliceViolation {
	static final String LABEL = "w";
	static final Object HOLDER = new Object() {
		static {
			System.out.println(LABEL);
		}
	};
}
// === end ===

// === case: anonclass_walk_uninitialized_member ===
class InputFieldSortingAnonClassWalkUninitializedMemberSliceViolation {
	final String label = "w";
	final Object holder = new Object() {
		String label;
	};
}
// === end ===

// === case: anonclass_wrapped_initializer ===
class InputFieldSortingAnonClassWrappedInitializerSliceViolation {
	final String label = "w";
	final Thread worker =
			new Thread() {
			};
}
// === end ===