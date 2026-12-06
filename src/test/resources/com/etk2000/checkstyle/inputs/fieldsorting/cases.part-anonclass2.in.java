package com.etk2000.checkstyle.inputs.fieldsorting;

// === case: anonclass_pinned_plain_stays_after_anon_reorders ===
class InputFieldSortingAnonClassPinnedPlainStaysAfterAnonReordersSliceViolation {
	final Thread worker = new Thread() { // violation: Field 'worker' with an anonymous class initializer must appear after 'label'.
	};
	final Object note = "n";
	final String label = "w";
}
// === end ===

// === case: anonclass_plain_reads_later_anon ===
// skip-reason: cannot reorder fields: a field would move to or above an earlier field whose initializer reads it, which would then see the default value
class InputFieldSortingAnonClassPlainReadsLaterAnonSliceViolation {
	final String label = String.valueOf(this.task); // violation: Field 'label' must appear after 'task' (dependency order).
	final Thread task = new Thread() {
	};
}
// === end ===

// === case: anonclass_qualified_type ===
class InputFieldSortingAnonClassQualifiedTypeSliceViolation {
	final Thread worker = new java.lang.Thread() { // violation: Field 'worker' with an anonymous class initializer must appear after 'label'.
	};
	final String label = "w";
}
// === end ===

// === case: anonclass_record_static ===
record InputFieldSortingAnonClassRecordStaticSliceViolation(int x) {
	static final Thread WORKER = new Thread() { // violation: Field 'WORKER' with an anonymous class initializer must appear after 'LABEL'.
	};
	static final String LABEL = "w";
}
// === end ===

// === case: anonclass_reference_through_anon_method ===
class InputFieldSortingAnonClassReferenceThroughAnonMethodSliceViolation {
	final Object holder = new Object() { // violation: Field 'holder' with an anonymous class initializer must appear after 'label'.
		final String copy = read();

		String read() {
			return label;
		}
	};
	final String label = "w";
}
// === end ===

// === case: anonclass_self_reference ===
class InputFieldSortingAnonClassSelfReferenceSliceViolation {
	final Object holder = new Object() { // violation: Field 'holder' with an anonymous class initializer must appear after 'label'.
		final Object self = holder;
	};
	final String label = "w";
}
// === end ===

// === case: anonclass_shadow_bare_this_member ===
class InputFieldSortingAnonClassShadowBareThisMemberSliceViolation {
	final Object holder = new Object() { // violation: Field 'holder' with an anonymous class initializer must appear after 'label'.
		final String label = "inner";
		final String copy = this.label;
	};
	final String label = "w";
}
// === end ===

// === case: anonclass_shadow_ctor_arg_unaffected ===
class InputFieldSortingAnonClassShadowCtorArgUnaffectedSliceViolation {
	final Thread worker = new Thread(this.label) { // violation: Field 'worker' must appear after 'label' (dependency order).
		final String label = "inner";
	};
	final String label = "w";
}
// === end ===

// === case: anonclass_shadow_init_block_assigns_member ===
class InputFieldSortingAnonClassShadowInitBlockAssignsMemberSliceViolation {
	final Object holder = new Object() { // violation: Field 'holder' with an anonymous class initializer must appear after 'label'.
		String label;

		{
			label = "x";
		}
	};
	final String label = "w";
}
// === end ===

// === case: anonclass_shadow_init_block_local_not_a_dependency ===
class InputFieldSortingAnonClassShadowInitBlockLocalNotADependencySliceViolation {
	final Object holder = new Object() { // violation: Field 'holder' with an anonymous class initializer must appear after 'label'.
		final int seed = 1;

		{
			final var label = "local";
			System.out.println(label);
		}
	};
	final String label = "w";
}
// === end ===

// === case: anonclass_shadow_interface_implicit_static ===
interface InputFieldSortingAnonClassShadowInterfaceImplicitStaticSliceViolation {
	Object HOLDER = new Object() { // violation: Field 'HOLDER' with an anonymous class initializer must appear after 'LABEL'.
		static final String LABEL = "inner";
		static final String COPY = LABEL;
	};
	String LABEL = "w";
}
// === end ===

// === case: anonclass_shadow_lambda_param_not_a_dependency ===
// imports: java.util.function.Function
class InputFieldSortingAnonClassShadowLambdaParamNotADependencySliceViolation {
	final Object holder = new Object() { // violation: Field 'holder' with an anonymous class initializer must appear after 'label'.
		final Function<String, String> copy = label -> label;
	};
	final String label = "w";
}
// === end ===

// === case: anonclass_shadow_method_name_not_a_dependency ===
class InputFieldSortingAnonClassShadowMethodNameNotADependencySliceViolation {
	final Object holder = new Object() { // violation: Field 'holder' with an anonymous class initializer must appear after 'label'.
		final String copy = label();

		String label() {
			return "x";
		}
	};
	final String label = "w";
}
// === end ===

// === case: anonclass_shadow_multi_var_member_first ===
class InputFieldSortingAnonClassShadowMultiVarMemberFirstSliceViolation {
	final Object holder = new Object() { // violation: Field 'holder' with an anonymous class initializer must appear after 'label'.
		final String label = "inner", copy = label;
	};
	final String label = "w";
}
// === end ===

// === case: anonclass_shadow_multi_var_member_last ===
class InputFieldSortingAnonClassShadowMultiVarMemberLastSliceViolation {
	final Object holder = new Object() { // violation: Field 'holder' with an anonymous class initializer must appear after 'label'.
		final String alpha = "x", label = "inner";
		final String copy = label;
	};
	final String label = "w";
}
// === end ===

// === case: anonclass_shadow_multi_var_member_middle ===
class InputFieldSortingAnonClassShadowMultiVarMemberMiddleSliceViolation {
	final Object holder = new Object() { // violation: Field 'holder' with an anonymous class initializer must appear after 'label'.
		final String alpha = "x", label = "inner", omega = label;
	};
	final String label = "w";
}
// === end ===

// === case: anonclass_shadow_nested_ctor_arg ===
class InputFieldSortingAnonClassShadowNestedCtorArgSliceViolation {
	final Object holder = new Object() { // violation: Field 'holder' with an anonymous class initializer must appear after 'label'.
		final String label = "inner";
		final Thread inner = new Thread(label) {
		};
	};
	final String label = "w";
}
// === end ===

// === case: anonclass_shadow_nested_member_scoped_to_nested ===
class InputFieldSortingAnonClassShadowNestedMemberScopedToNestedSliceViolation {
	final Object holder = new Object() { // violation: Field 'holder' must appear after 'label' (dependency order).
		final String copy = label;
		final Object inner = new Object() {
			final String label = "inner";
		};
	};
	final String label = "w";
}
// === end ===

// === case: anonclass_shadow_nested_own_read ===
class InputFieldSortingAnonClassShadowNestedOwnReadSliceViolation {
	final Object holder = new Object() { // violation: Field 'holder' with an anonymous class initializer must appear after 'label'.
		final Object inner = new Object() {
			final String label = "inner";
			final String copy = label;
		};
	};
	final String label = "w";
}
// === end ===

// === case: anonclass_shadow_other_name_still_dependency ===
class InputFieldSortingAnonClassShadowOtherNameStillDependencySliceViolation {
	final Object holder = new Object() { // violation: Field 'holder' must appear after 'name' (dependency order). // violation: Field 'holder' with an anonymous class initializer must appear after 'label'.
		final String label = "inner";
		final String copy = label + name;
	};
	final String label = "w";
	final String name = "n";
}
// === end ===

// === case: anonclass_shadow_outer_member_in_nested ===
class InputFieldSortingAnonClassShadowOuterMemberInNestedSliceViolation {
	final Object holder = new Object() { // violation: Field 'holder' with an anonymous class initializer must appear after 'label'.
		final String label = "inner";
		final Object inner = new Object() {
			final String copy = label;
		};
	};
	final String label = "w";
}
// === end ===

// === case: anonclass_shadow_outer_multi_var_secondary ===
class InputFieldSortingAnonClassShadowOuterMultiVarSecondarySliceViolation {
	final Object holder = new Object() { // violation: Field 'holder' with an anonymous class initializer must appear after 'alpha'.
		final String label = "inner";
		final String copy = label;
	};
	final String alpha = "a", label = "w";
}
// === end ===

// === case: anonclass_shadow_qualified_outer_this ===
class InputFieldSortingAnonClassShadowQualifiedOuterThisSliceViolation {
	final Object holder = new Object() { // violation: Field 'holder' must appear after 'label' (dependency order).
		final String label = "inner";
		final String copy = InputFieldSortingAnonClassShadowQualifiedOuterThisSliceViolation.this.label; // violation: Field 'copy' must appear before 'label' (alphabetical order, same type).
	};
	final String label = "w";
}
// === end ===

// === case: anonclass_shadow_qualified_outer_this_init_block ===
class InputFieldSortingAnonClassShadowQualifiedOuterThisInitBlockSliceViolation {
	final Object holder = new Object() { // violation: Field 'holder' must appear after 'label' (dependency order).
		String label;

		{
			System.out.println(InputFieldSortingAnonClassShadowQualifiedOuterThisInitBlockSliceViolation.this.label);
		}
	};
	final String label = "w";
}
// === end ===

// === case: anonclass_shadow_qualified_outer_this_nested ===
class InputFieldSortingAnonClassShadowQualifiedOuterThisNestedSliceViolation {
	final Object holder = new Object() { // violation: Field 'holder' must appear after 'label' (dependency order).
		final String label = "inner";
		final Object inner = new Object() {
			final String copy = InputFieldSortingAnonClassShadowQualifiedOuterThisNestedSliceViolation.this.label;
		};
	};
	final String label = "w";
}
// === end ===

// === case: anonclass_shadow_static_member_instance_read ===
class InputFieldSortingAnonClassShadowStaticMemberInstanceReadSliceViolation {
	static final Object HOLDER = new Object() { // violation: Field 'HOLDER' with an anonymous class initializer must appear after 'LABEL'.
		static final String LABEL = "inner";

		final String copy = LABEL;
	};
	static final String LABEL = "w";
}
// === end ===

// === case: anonclass_shadow_static_member_static_init ===
class InputFieldSortingAnonClassShadowStaticMemberStaticInitSliceViolation {
	static final Object HOLDER = new Object() { // violation: Field 'HOLDER' with an anonymous class initializer must appear after 'LABEL'.
		static final String LABEL = "inner";

		static {
			System.out.println(LABEL);
		}
	};
	static final String LABEL = "w";
}
// === end ===

// === case: anonclass_shadowed_member_name ===
class InputFieldSortingAnonClassShadowedMemberNameSliceViolation {
	final Object holder = new Object() { // violation: Field 'holder' with an anonymous class initializer must appear after 'label'.
		final String label = "inner";
		final String copy = label;
	};
	final String label = "w";
}
// === end ===

// === case: anonclass_skip_method_body ===
class InputFieldSortingAnonClassSkipMethodBodySliceViolation {
	final Object holder = new Object() { // violation: Field 'holder' with an anonymous class initializer must appear after 'label'.
		String copy() {
			return label;
		}
	};
	final String label = "w";
}
// === end ===

// === case: anonclass_skip_nested_anon_method_body ===
class InputFieldSortingAnonClassSkipNestedAnonMethodBodySliceViolation {
	final Object holder = new Object() { // violation: Field 'holder' with an anonymous class initializer must appear after 'label'.
		final Object inner = new Object() {
			String copy() {
				return label;
			}
		};
	};
	final String label = "w";
}
// === end ===

// === case: anonclass_skip_nested_class ===
class InputFieldSortingAnonClassSkipNestedClassSliceViolation {
	static final Object HOLDER = new Object() { // violation: Field 'HOLDER' with an anonymous class initializer must appear after 'LABEL'.
		class Inner {
			final String copy = LABEL;
		}
	};
	static final String LABEL = "w";
}
// === end ===

// === case: anonclass_skip_nested_enum ===
class InputFieldSortingAnonClassSkipNestedEnumSliceViolation {
	static final Object HOLDER = new Object() { // violation: Field 'HOLDER' with an anonymous class initializer must appear after 'LABEL'.
		enum Inner {
			A;

			static final String COPY = LABEL;
		}
	};
	static final String LABEL = "w";
}
// === end ===

// === case: anonclass_skip_nested_interface ===
class InputFieldSortingAnonClassSkipNestedInterfaceSliceViolation {
	static final Object HOLDER = new Object() { // violation: Field 'HOLDER' with an anonymous class initializer must appear after 'LABEL'.
		interface Inner {
			String COPY = LABEL;
		}
	};
	static final String LABEL = "w";
}
// === end ===

// === case: anonclass_skip_nested_record ===
class InputFieldSortingAnonClassSkipNestedRecordSliceViolation {
	static final Object HOLDER = new Object() { // violation: Field 'HOLDER' with an anonymous class initializer must appear after 'LABEL'.
		record Inner() {
			static final String COPY = LABEL;
		}
	};
	static final String LABEL = "w";
}
// === end ===

// === case: anonclass_skip_static_method_body ===
class InputFieldSortingAnonClassSkipStaticMethodBodySliceViolation {
	static final Object HOLDER = new Object() { // violation: Field 'HOLDER' with an anonymous class initializer must appear after 'LABEL'.
		static String copy() {
			return LABEL;
		}
	};
	static final String LABEL = "w";
}
// === end ===

// === case: anonclass_static_annotated ===
// skip-reason: cannot reorder fields: a static field carries annotations
class InputFieldSortingAnonClassStaticAnnotatedSliceViolation {
	@Deprecated // violation: Field 'WORKER' with an anonymous class initializer must appear after 'LABEL'.
	static final Thread WORKER = new Thread() {
	};
	static final String LABEL = "w";
}
// === end ===

// === case: anonclass_static_anon_before_plain ===
class InputFieldSortingAnonClassStaticAnonBeforePlainSliceViolation {
	static final Thread WORKER = new Thread() { // violation: Field 'WORKER' with an anonymous class initializer must appear after 'LABEL'.
	};
	static final String LABEL = "w";
}
// === end ===

// === case: anonclass_text_block_in_body ===
class InputFieldSortingAnonClassTextBlockInBodySliceViolation {
	final Object holder = new Object() { // violation: Field 'holder' with an anonymous class initializer must appear after 'label'.
		final String text = """
				};
				""";
	};
	final String label = "w";
}
// === end ===

// === case: anonclass_trailing_comment_on_close ===
class InputFieldSortingAnonClassTrailingCommentOnCloseSliceViolation {
	final Thread worker = new Thread() { // violation: Field 'worker' with an anonymous class initializer must appear after 'label'.
	}; // background worker
	final String label = "w";
}
// === end ===

// === case: anonclass_transitive_dependency_on_later_plain ===
// skip-reason: cannot reorder fields: a field would move to or above an earlier field whose initializer reads it, which would then see the default value
class InputFieldSortingAnonClassTransitiveDependencyOnLaterPlainSliceViolation {
	final Object holder = new Object() { // violation: Field 'holder' must appear after 'source' (dependency order).
		final String copy = String.valueOf(source);
	};
	final Object source = new Object() { // violation: Field 'source' must appear after 'label' (dependency order).
		final String copy = label;
	};
	final String label = "w";
}
// === end ===

// === case: anonclass_two_anon_interleaved ===
class InputFieldSortingAnonClassTwoAnonInterleavedSliceViolation {
	final Thread first = new Thread() { // violation: Field 'first' with an anonymous class initializer must appear after 'alpha'.
	};
	final String alpha = "a";
	final Thread second = new Thread() { // violation: Field 'second' with an anonymous class initializer must appear after 'beta'.
	};
	final String beta = "b";
}
// === end ===

// === case: anonclass_unshadowed_member_name ===
class InputFieldSortingAnonClassUnshadowedMemberNameSliceViolation {
	final Object holder = new Object() { // violation: Field 'holder' with an anonymous class initializer must appear after 'label'.
		final String own = "inner";
		final String copy = own;
	};
	final String label = "w";
}
// === end ===

// === case: anonclass_volatile_nonfinal ===
class InputFieldSortingAnonClassVolatileNonfinalSliceViolation {
	volatile Thread worker = new Thread() { // violation: Field 'worker' with an anonymous class initializer must appear after 'label'.
	};
	String label;
}
// === end ===

// === case: anonclass_walk_instance_field_init ===
class InputFieldSortingAnonClassWalkInstanceFieldInitSliceViolation {
	final Object holder = new Object() { // violation: Field 'holder' must appear after 'label' (dependency order).
		final String copy = label;
	};
	final String label = "w";
}
// === end ===

// === case: anonclass_walk_instance_init ===
class InputFieldSortingAnonClassWalkInstanceInitSliceViolation {
	final Object holder = new Object() { // violation: Field 'holder' must appear after 'label' (dependency order).
		final int seed = 1;

		{
			System.out.println(label);
		}
	};
	final String label = "w";
}
// === end ===

// === case: anonclass_walk_lambda_in_field_init ===
// imports: java.util.function.Supplier
class InputFieldSortingAnonClassWalkLambdaInFieldInitSliceViolation {
	final Object holder = new Object() { // violation: Field 'holder' must appear after 'label' (dependency order).
		final Supplier<String> copy = () -> label;
	};
	final String label = "w";
}
// === end ===

// === case: anonclass_walk_multi_declarator_member ===
class InputFieldSortingAnonClassWalkMultiDeclaratorMemberSliceViolation {
	final Object holder = new Object() { // violation: Field 'holder' must appear after 'label' (dependency order).
		final String alpha = "x", copy = label;
	};
	final String label = "w";
}
// === end ===

// === case: anonclass_walk_nested_anon_field_init ===
class InputFieldSortingAnonClassWalkNestedAnonFieldInitSliceViolation {
	final Object holder = new Object() { // violation: Field 'holder' must appear after 'label' (dependency order).
		final Object inner = new Object() {
			final String copy = label;
		};
	};
	final String label = "w";
}
// === end ===

// === case: anonclass_walk_static_field_init ===
class InputFieldSortingAnonClassWalkStaticFieldInitSliceViolation {
	static final Object HOLDER = new Object() { // violation: Field 'HOLDER' must appear after 'LABEL' (dependency order).
		static final String COPY = LABEL;
	};
	static final String LABEL = "w";
}
// === end ===

// === case: anonclass_walk_static_init ===
class InputFieldSortingAnonClassWalkStaticInitSliceViolation {
	static final Object HOLDER = new Object() { // violation: Field 'HOLDER' must appear after 'LABEL' (dependency order).
		static {
			System.out.println(LABEL);
		}
	};
	static final String LABEL = "w";
}
// === end ===

// === case: anonclass_walk_uninitialized_member ===
class InputFieldSortingAnonClassWalkUninitializedMemberSliceViolation {
	final Object holder = new Object() { // violation: Field 'holder' with an anonymous class initializer must appear after 'label'.
		String label;
	};
	final String label = "w";
}
// === end ===

// === case: anonclass_wrapped_initializer ===
class InputFieldSortingAnonClassWrappedInitializerSliceViolation {
	final Thread worker = // violation: Field 'worker' with an anonymous class initializer must appear after 'label'.
			new Thread() {
			};
	final String label = "w";
}
// === end ===