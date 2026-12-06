package com.etk2000.checkstyle.inputs.explicitinitialization;

// === case: annotated_supertype_override_writes ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
@Target(ElementType.TYPE_USE)
@interface InputExplicitInitAnnotatedSupertypeOverrideWritesSliceUse {
}

class InputExplicitInitAnnotatedSupertypeOverrideWritesSliceBase {
	InputExplicitInitAnnotatedSupertypeOverrideWritesSliceBase() {
		init();
	}

	void init() {
		System.out.println("base");
	}
}

class InputExplicitInitAnnotatedSupertypeOverrideWritesSliceViolation extends @InputExplicitInitAnnotatedSupertypeOverrideWritesSliceUse InputExplicitInitAnnotatedSupertypeOverrideWritesSliceBase {
	private int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	@Override
	void init() {
		count = 5;
	}
}
// === end ===

// === case: anonymous_class_earlier_call_non_writer ===
class InputExplicitInitAnonymousClassEarlierCallNonWriterSliceViolation {
	Object holder = new Object() {
		boolean primed = prime();
		int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

		boolean prime() {
			return true;
		}
	};
}
// === end ===

// === case: anonymous_class_supertype_override_writes ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitAnonymousClassSupertypeOverrideWritesSliceBase {
	InputExplicitInitAnonymousClassSupertypeOverrideWritesSliceBase() {
		init();
	}

	void init() {
		System.out.println("base");
	}
}

class InputExplicitInitAnonymousClassSupertypeOverrideWritesSliceViolation {
	Object holder = new InputExplicitInitAnonymousClassSupertypeOverrideWritesSliceBase() {
		int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

		@Override
		void init() {
			count = 5;
		}
	};
}
// === end ===

// === case: anonymous_interface_method_writes ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitAnonymousInterfaceMethodWritesSliceViolation {
	Runnable task = new Runnable() {
		int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

		@Override
		public void run() {
			count = 5;
		}
	};
}
// === end ===

// === case: constructor_writes ===
class InputExplicitInitConstructorWritesSliceViolation {
	int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	InputExplicitInitConstructorWritesSliceViolation() {
		count = 5;
	}
}
// === end ===

// === case: constructor_writes_static_without_earlier_instance ===
class InputExplicitInitConstructorWritesStaticWithoutEarlierInstanceSliceViolation {
	static int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	InputExplicitInitConstructorWritesStaticWithoutEarlierInstanceSliceViolation() {
		++count;
	}
}
// === end ===

// === case: delegating_constructor_writes ===
class InputExplicitInitDelegatingConstructorWritesSliceViolation {
	int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	InputExplicitInitDelegatingConstructorWritesSliceViolation() {
		this(5);
	}

	InputExplicitInitDelegatingConstructorWritesSliceViolation(int seed) {
		count = seed;
	}
}
// === end ===

// === case: double_nested_class_earlier_call_writer ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitDoubleNestedClassEarlierCallWriterSliceViolation {
	static class Mid {
		static class Leaf {
			boolean primed = prime();
			int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

			private boolean prime() {
				count = 5;
				return true;
			}
		}
	}
}
// === end ===

// === case: entry_state_block_comment_stray_quote ===
class InputExplicitInitEntryStateBlockCommentStrayQuoteSliceViolation {
	/* open
	stray " */ int x = 0; // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: enum_constant_body_field_override_writes ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
enum InputExplicitInitEnumConstantBodyFieldOverrideWritesSliceViolation {
	A {
		int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

		@Override
		void init() {
			count = 5;
		}
	};

	InputExplicitInitEnumConstantBodyFieldOverrideWritesSliceViolation() {
		init();
	}

	void init() {
		System.out.println(name());
	}
}
// === end ===

// === case: enum_instance_constructor_writes ===
enum InputExplicitInitEnumInstanceConstructorWritesSliceViolation {
	A;

	int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	InputExplicitInitEnumInstanceConstructorWritesSliceViolation() {
		count = 5;
	}
}
// === end ===

// === case: enum_instance_earlier_call_non_writer ===
enum InputExplicitInitEnumInstanceEarlierCallNonWriterSliceViolation {
	A;

	boolean primed = prime();
	int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	boolean prime() {
		return true;
	}
}
// === end ===

// === case: enum_instance_earlier_call_overridable_non_writer ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
enum InputExplicitInitEnumInstanceEarlierCallOverridableNonWriterSliceViolation {
	A {
		@Override
		boolean prime() {
			return false;
		}
	};

	boolean primed = prime();
	int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	boolean prime() {
		return true;
	}
}
// === end ===

// === case: enum_instance_earlier_call_writer ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
enum InputExplicitInitEnumInstanceEarlierCallWriterSliceViolation {
	A;

	boolean primed = prime();
	int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	boolean prime() {
		count = 5;
		return true;
	}
}
// === end ===

// === case: enum_instance_field_constant_body_override_writes ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
enum InputExplicitInitEnumInstanceFieldConstantBodyOverrideWritesSliceViolation {
	A {
		@Override
		void init() {
			count = 5;
		}
	};

	int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	InputExplicitInitEnumInstanceFieldConstantBodyOverrideWritesSliceViolation() {
		init();
	}

	void init() {
		System.out.println(name());
	}
}
// === end ===

// === case: enum_static_constant_args_call_writer ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
enum InputExplicitInitEnumStaticConstantArgsCallWriterSliceViolation {
	A(bump());

	static int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	static int bump() {
		return ++count;
	}

	private final int seed;

	InputExplicitInitEnumStaticConstantArgsCallWriterSliceViolation(int seed) {
		this.seed = seed;
	}
}
// === end ===

// === case: enum_static_constant_body_writes ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
enum InputExplicitInitEnumStaticConstantBodyWritesSliceViolation {
	A {
		{
			bump();
		}
	};

	static int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	static void bump() {
		++count;
	}
}
// === end ===

// === case: enum_static_constructor_calls_writer ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
enum InputExplicitInitEnumStaticConstructorCallsWriterSliceViolation {
	A,
	B;

	static int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	static void bump() {
		++count;
	}

	InputExplicitInitEnumStaticConstructorCallsWriterSliceViolation() {
		bump();
	}
}
// === end ===

// === case: enum_static_no_constants ===
enum InputExplicitInitEnumStaticNoConstantsSliceViolation {
	;

	static int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: enum_static_plain_constants ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
enum InputExplicitInitEnumStaticPlainConstantsSliceViolation {
	A,
	B;

	static int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: enum_static_plain_constants_private_field ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
enum InputExplicitInitEnumStaticPlainConstantsPrivateFieldSliceViolation {
	A,
	B;

	private static int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: explicit_extends_object_method_writes ===
class InputExplicitInitExplicitExtendsObjectMethodWritesSliceViolation extends Object {
	int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	void reset() {
		count = 5;
	}
}
// === end ===

// === case: final_class_super_constructor_override_writes ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitFinalClassSuperConstructorOverrideWritesSliceBase {
	InputExplicitInitFinalClassSuperConstructorOverrideWritesSliceBase() {
		init();
	}

	void init() {
		System.out.println("base");
	}
}

final class InputExplicitInitFinalClassSuperConstructorOverrideWritesSliceViolation extends InputExplicitInitFinalClassSuperConstructorOverrideWritesSliceBase {
	private int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	@Override
	void init() {
		count = 5;
	}
}
// === end ===

// === case: generic_supertype_override_writes ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitGenericSupertypeOverrideWritesSliceBase<T> {
	InputExplicitInitGenericSupertypeOverrideWritesSliceBase() {
		init();
	}

	void init() {
		System.out.println("base");
	}
}

class InputExplicitInitGenericSupertypeOverrideWritesSliceViolation extends InputExplicitInitGenericSupertypeOverrideWritesSliceBase<String> {
	private int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	@Override
	void init() {
		count = 5;
	}
}
// === end ===

// === case: hidden_superclass_field_write ===
class InputExplicitInitHiddenSuperclassFieldWriteSliceBase {
	int count;
}

class InputExplicitInitHiddenSuperclassFieldWriteSliceViolation extends InputExplicitInitHiddenSuperclassFieldWriteSliceBase {
	int base = super.count = 5;
	int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: implements_only_method_writes ===
class InputExplicitInitImplementsOnlyMethodWritesSliceViolation implements Runnable {
	int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	@Override
	public void run() {
		count = 5;
	}
}
// === end ===

// === case: inner_class_super_constructor_override_writes ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitInnerClassSuperConstructorOverrideWritesSliceBase {
	InputExplicitInitInnerClassSuperConstructorOverrideWritesSliceBase() {
		init();
	}

	void init() {
		System.out.println("base");
	}
}

class InputExplicitInitInnerClassSuperConstructorOverrideWritesSliceViolation {
	class Inner extends InputExplicitInitInnerClassSuperConstructorOverrideWritesSliceBase {
		int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

		@Override
		void init() {
			count = 5;
		}
	}
}
// === end ===

// === case: interface_nested_class_static_earlier_call_writer ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
interface InputExplicitInitInterfaceNestedClassStaticEarlierCallWriterSliceViolation {
	class Holder {
		static boolean primed = prime();
		static int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

		static boolean prime() {
			count = 5;
			return true;
		}
	}
}
// === end ===

// === case: later_call_writer ===
class InputExplicitInitLaterCallWriterSliceViolation {
	int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).
	long stamp = stamp();

	long stamp() {
		count = 5;
		return 1L;
	}
}
// === end ===

// === case: later_declarator_calls_writer ===
class InputExplicitInitLaterDeclaratorCallsWriterSliceViolation {
	int count = 0, tally = bump(); // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	int bump() {
		count = 5;
		return 1;
	}
}
// === end ===

// === case: later_init_block_assign ===
class InputExplicitInitLaterInitBlockAssignSliceViolation {
	int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	{
		count = 5;
	}
}
// === end ===

// === case: later_static_init_writes ===
class InputExplicitInitLaterStaticInitWritesSliceViolation {
	static int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	static {
		count = 5;
	}
}
// === end ===

// === case: later_static_singleton_constructor_writes ===
class InputExplicitInitLaterStaticSingletonConstructorWritesSliceViolation {
	static int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).
	static InputExplicitInitLaterStaticSingletonConstructorWritesSliceViolation instance = new InputExplicitInitLaterStaticSingletonConstructorWritesSliceViolation();

	InputExplicitInitLaterStaticSingletonConstructorWritesSliceViolation() {
		++count;
	}
}
// === end ===

// === case: later_write_field_initializer ===
class InputExplicitInitLaterWriteFieldInitializerSliceViolation {
	int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).
	int total = this.count = 5;
}
// === end ===

// === case: local_class_super_constructor_override_writes ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitLocalClassSuperConstructorOverrideWritesSliceBase {
	InputExplicitInitLocalClassSuperConstructorOverrideWritesSliceBase() {
		init();
	}

	void init() {
		System.out.println("base");
	}
}

class InputExplicitInitLocalClassSuperConstructorOverrideWritesSliceViolation {
	void f() {
		class Local extends InputExplicitInitLocalClassSuperConstructorOverrideWritesSliceBase {
			int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

			@Override
			void init() {
				count = 5;
			}
		}

		new Local();
	}
}
// === end ===

// === case: multi_declaration_both_default ===
class InputExplicitInitMultiDeclarationBothDefaultSliceViolation {
	int x = 0, y = 0; // violation: Variable 'x' explicitly initialized to '0' (default value for its type). // violation: Variable 'y' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: multi_declaration_both_wrapped ===
class InputExplicitInitMultiDeclarationBothWrappedSliceViolation {
	int x = // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
			0, y = // violation: Variable 'y' explicitly initialized to '0' (default value for its type).
			0;
}
// === end ===

// === case: multi_declaration_first_var ===
class InputExplicitInitMultiDeclarationFirstVarSliceViolation {
	int x = 0, y; // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: multi_declaration_first_var_comma_in_comment ===
class InputExplicitInitMultiDeclarationFirstVarCommaInCommentSliceViolation {
	int x = 0 /* , */, y; // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: multi_declaration_first_var_line_comment ===
class InputExplicitInitMultiDeclarationFirstVarLineCommentSliceViolation {
	int x = // c // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
			0, y;
}
// === end ===

// === case: multi_declaration_first_var_line_comment_wrapped_comma ===
class InputExplicitInitMultiDeclarationFirstVarLineCommentWrappedCommaSliceViolation {
	int x = // c // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
			0,
			y;
}
// === end ===

// === case: multi_declaration_first_var_second_non_default ===
class InputExplicitInitMultiDeclarationFirstVarSecondNonDefaultSliceViolation {
	int x = 0, y = 1; // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: multi_declaration_first_var_wrapped ===
class InputExplicitInitMultiDeclarationFirstVarWrappedSliceViolation {
	int x = 0, // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
			y;
}
// === end ===

// === case: multi_declaration_first_var_wrapped_after_eq ===
class InputExplicitInitMultiDeclarationFirstVarWrappedAfterEqSliceViolation {
	int x = // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
			0, y = 1;
}
// === end ===

// === case: multi_declaration_first_var_wrapped_after_eq_and_comma ===
class InputExplicitInitMultiDeclarationFirstVarWrappedAfterEqAndCommaSliceViolation {
	int x = // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
			0,
			y;
}
// === end ===

// === case: multi_declaration_first_var_wrapped_before_comma ===
class InputExplicitInitMultiDeclarationFirstVarWrappedBeforeCommaSliceViolation {
	int x = 0 // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
			, y;
}
// === end ===

// === case: multi_declaration_middle_var_wrapped ===
class InputExplicitInitMultiDeclarationMiddleVarWrappedSliceViolation {
	int x, y = // violation: Variable 'y' explicitly initialized to '0' (default value for its type).
			0, z;
}
// === end ===

// === case: multi_declaration_second_var ===
class InputExplicitInitMultiDeclarationSecondVarSliceViolation {
	int x, y = 0; // violation: Variable 'y' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: multi_declaration_second_var_on_continuation_line ===
class InputExplicitInitMultiDeclarationSecondVarOnContinuationLineSliceViolation {
	int x = 1,
			y = 0; // violation: Variable 'y' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: multi_declaration_second_var_wrapped_after_eq ===
class InputExplicitInitMultiDeclarationSecondVarWrappedAfterEqSliceViolation {
	int x, y = // violation: Variable 'y' explicitly initialized to '0' (default value for its type).
			0;
}
// === end ===

// === case: multi_declaration_second_var_wrapped_before_eq ===
class InputExplicitInitMultiDeclarationSecondVarWrappedBeforeEqSliceViolation {
	int x = 1, y // violation: Variable 'y' explicitly initialized to '0' (default value for its type).
			= 0;
}
// === end ===

// === case: nested_class_static_init_writes_outer_field ===
class InputExplicitInitNestedClassStaticInitWritesOuterFieldSliceViolation {
	static class Holder {
		static {
			InputExplicitInitNestedClassStaticInitWritesOuterFieldSliceViolation.count = 5;
		}
	}

	static int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: no_supertype_method_writes ===
class InputExplicitInitNoSupertypeMethodWritesSliceViolation {
	int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	void reset() {
		count = 5;
	}
}
// === end ===

// === case: outer_earlier_call_does_not_affect_nested_field ===
class InputExplicitInitOuterEarlierCallDoesNotAffectNestedFieldSliceViolation {
	static class Holder {
		int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).
	}

	boolean primed = prime();

	boolean prime() {
		new Holder().count = 5;
		return true;
	}
}
// === end ===

// === case: record_static_singleton_compact_constructor_writes ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
record InputExplicitInitRecordStaticSingletonCompactConstructorWritesSliceViolation(int value) {
	static final InputExplicitInitRecordStaticSingletonCompactConstructorWritesSliceViolation ZERO = new InputExplicitInitRecordStaticSingletonCompactConstructorWritesSliceViolation(0);
	static int created = 0; // violation: Variable 'created' explicitly initialized to '0' (default value for its type).

	InputExplicitInitRecordStaticSingletonCompactConstructorWritesSliceViolation {
		++created;
	}
}
// === end ===

// === case: record_static_singleton_instance_method_call_non_writer ===
record InputExplicitInitRecordStaticSingletonInstanceMethodCallNonWriterSliceViolation(int value) {
	static final InputExplicitInitRecordStaticSingletonInstanceMethodCallNonWriterSliceViolation ZERO = new InputExplicitInitRecordStaticSingletonInstanceMethodCallNonWriterSliceViolation(0);
	static int created = 0; // violation: Variable 'created' explicitly initialized to '0' (default value for its type).

	InputExplicitInitRecordStaticSingletonInstanceMethodCallNonWriterSliceViolation {
		check();
	}

	void check() {
	}
}
// === end ===

// === case: super_constructor_final_override_writes ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitSuperConstructorFinalOverrideWritesSliceBase {
	InputExplicitInitSuperConstructorFinalOverrideWritesSliceBase() {
		init();
	}

	void init() {
		System.out.println("base");
	}
}

class InputExplicitInitSuperConstructorFinalOverrideWritesSliceViolation extends InputExplicitInitSuperConstructorFinalOverrideWritesSliceBase {
	private int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	@Override
	final void init() {
		count = 5;
	}
}
// === end ===

// === case: super_constructor_override_no_write ===
class InputExplicitInitSuperConstructorOverrideNoWriteSliceBase {
	InputExplicitInitSuperConstructorOverrideNoWriteSliceBase() {
		init();
	}

	void init() {
		System.out.println("base");
	}
}

class InputExplicitInitSuperConstructorOverrideNoWriteSliceViolation extends InputExplicitInitSuperConstructorOverrideNoWriteSliceBase {
	private int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	@Override
	void init() {
		System.out.println("child");
	}
}
// === end ===

// === case: super_constructor_override_transitive_writer ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitSuperConstructorOverrideTransitiveWriterSliceBase {
	InputExplicitInitSuperConstructorOverrideTransitiveWriterSliceBase() {
		init();
	}

	void init() {
		System.out.println("base");
	}
}

class InputExplicitInitSuperConstructorOverrideTransitiveWriterSliceViolation extends InputExplicitInitSuperConstructorOverrideTransitiveWriterSliceBase {
	private int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	@Override
	void init() {
		reset();
	}

	private void reset() {
		count = 5;
	}
}
// === end ===

// === case: super_constructor_override_without_annotation_writes ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitSuperConstructorOverrideWithoutAnnotationWritesSliceBase {
	InputExplicitInitSuperConstructorOverrideWithoutAnnotationWritesSliceBase() {
		init();
	}

	void init() {
		System.out.println("base");
	}
}

class InputExplicitInitSuperConstructorOverrideWithoutAnnotationWritesSliceViolation extends InputExplicitInitSuperConstructorOverrideWithoutAnnotationWritesSliceBase {
	private int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	void init() {
		count = 5;
	}
}
// === end ===

// === case: super_constructor_override_writes ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitSuperConstructorOverrideWritesSliceBase {
	InputExplicitInitSuperConstructorOverrideWritesSliceBase() {
		init();
	}

	void init() {
		System.out.println("base");
	}
}

class InputExplicitInitSuperConstructorOverrideWritesSliceViolation extends InputExplicitInitSuperConstructorOverrideWritesSliceBase {
	private int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	@Override
	void init() {
		count = 5;
	}
}
// === end ===

// === case: superclass_constructor_cast_write ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitSuperclassConstructorCastWriteSliceBase {
	InputExplicitInitSuperclassConstructorCastWriteSliceBase() {
		((InputExplicitInitSuperclassConstructorCastWriteSliceViolation) this).count = 5;
	}
}

class InputExplicitInitSuperclassConstructorCastWriteSliceViolation extends InputExplicitInitSuperclassConstructorCastWriteSliceBase {
	int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: superclass_constructor_pattern_write ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitSuperclassConstructorPatternWriteSliceBase {
	InputExplicitInitSuperclassConstructorPatternWriteSliceBase() {
		if (this instanceof InputExplicitInitSuperclassConstructorPatternWriteSliceViolation child)
			child.count = 5;
	}
}

class InputExplicitInitSuperclassConstructorPatternWriteSliceViolation extends InputExplicitInitSuperclassConstructorPatternWriteSliceBase {
	int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: superclass_static_init_writes_static_field ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitSuperclassStaticInitWritesStaticFieldSliceBase {
	static {
		InputExplicitInitSuperclassStaticInitWritesStaticFieldSliceViolation.count = 5;
	}
}

class InputExplicitInitSuperclassStaticInitWritesStaticFieldSliceViolation extends InputExplicitInitSuperclassStaticInitWritesStaticFieldSliceBase {
	static int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: supertype_no_methods ===
class InputExplicitInitSupertypeNoMethodsSliceBase {
	InputExplicitInitSupertypeNoMethodsSliceBase() {
		System.out.println("base");
	}
}

class InputExplicitInitSupertypeNoMethodsSliceViolation extends InputExplicitInitSupertypeNoMethodsSliceBase {
	int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: supertype_private_method_writes ===
class InputExplicitInitSupertypePrivateMethodWritesSliceBase {
	InputExplicitInitSupertypePrivateMethodWritesSliceBase() {
		System.out.println("base");
	}
}

class InputExplicitInitSupertypePrivateMethodWritesSliceViolation extends InputExplicitInitSupertypePrivateMethodWritesSliceBase {
	int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	private void reset() {
		count = 5;
	}
}
// === end ===

// === case: supertype_static_method_writes ===
class InputExplicitInitSupertypeStaticMethodWritesSliceBase {
	InputExplicitInitSupertypeStaticMethodWritesSliceBase() {
		System.out.println("base");
	}
}

class InputExplicitInitSupertypeStaticMethodWritesSliceViolation extends InputExplicitInitSupertypeStaticMethodWritesSliceBase {
	static void reset(InputExplicitInitSupertypeStaticMethodWritesSliceViolation target) {
		target.count = 5;
	}

	int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).
}
// === end ===