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

// === case: earlier_anonymous_class_no_write ===
class InputExplicitInitEarlierAnonymousClassNoWriteSliceViolation {
	private final Object probe = new Object() {
		@Override
		public String toString() {
			return "probe";
		}
	};
	private String label = null; // violation: Variable 'label' explicitly initialized to 'null' (default value for its type).
}
// === end ===

// === case: earlier_call_final_class_non_writer ===
final class InputExplicitInitEarlierCallFinalClassNonWriterSliceViolation {
	boolean primed = prime();
	int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	boolean prime() {
		return true;
	}
}
// === end ===

// === case: earlier_call_final_method_non_writer ===
class InputExplicitInitEarlierCallFinalMethodNonWriterSliceViolation {
	boolean primed = prime();
	int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	final boolean prime() {
		return true;
	}
}
// === end ===

// === case: earlier_call_interface_default_non_writer ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
interface InputExplicitInitEarlierCallInterfaceDefaultNonWriterSliceSource {
	default boolean prime() {
		return true;
	}
}

class InputExplicitInitEarlierCallInterfaceDefaultNonWriterSliceViolation implements InputExplicitInitEarlierCallInterfaceDefaultNonWriterSliceSource {
	boolean primed = prime();
	int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: earlier_call_local_shadow ===
class InputExplicitInitEarlierCallLocalShadowSliceViolation {
	boolean primed = prime();
	int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	private boolean prime() {
		var count = 1;
		++count;
		return count > 1;
	}
}
// === end ===

// === case: earlier_call_overridable_non_writer_package_field ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitEarlierCallOverridableNonWriterPackageFieldSliceViolation {
	boolean primed = prime();
	int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	boolean prime() {
		return true;
	}
}
// === end ===

// === case: earlier_call_overridable_non_writer_private_field ===
class InputExplicitInitEarlierCallOverridableNonWriterPrivateFieldSliceViolation {
	boolean primed = prime();
	private int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	boolean prime() {
		return true;
	}
}
// === end ===

// === case: earlier_call_overridable_non_writer_protected_field ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitEarlierCallOverridableNonWriterProtectedFieldSliceViolation {
	boolean primed = prime();
	protected int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	boolean prime() {
		return true;
	}
}
// === end ===

// === case: earlier_call_param_shadow ===
class InputExplicitInitEarlierCallParamShadowSliceViolation {
	boolean primed = prime(1);
	int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	private boolean prime(int count) {
		++count;
		return count > 1;
	}
}
// === end ===

// === case: earlier_call_private_non_writer ===
class InputExplicitInitEarlierCallPrivateNonWriterSliceViolation {
	boolean primed = prime();
	int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	private boolean prime() {
		return true;
	}
}
// === end ===

// === case: earlier_call_reads_into_local ===
class InputExplicitInitEarlierCallReadsIntoLocalSliceViolation {
	boolean primed = prime();
	int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	private boolean prime() {
		final var copy = count;
		return copy > 0;
	}
}
// === end ===

// === case: earlier_call_resource_reads_field ===
class InputExplicitInitEarlierCallResourceReadsFieldSliceViolation {
	boolean primed = prime();
	private AutoCloseable resource = null; // violation: Variable 'resource' explicitly initialized to 'null' (default value for its type).

	private boolean prime() {
		try (var copy = resource) {
			return copy == null;
		}
		catch (Exception e) {
			return false;
		}
	}
}
// === end ===

// === case: earlier_call_transitive_writer ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitEarlierCallTransitiveWriterSliceViolation {
	boolean primed = prime();
	int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	private boolean prime() {
		reset();
		return true;
	}

	private void reset() {
		count = 5;
	}
}
// === end ===

// === case: earlier_call_writer ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitEarlierCallWriterSliceViolation {
	boolean primed = prime();
	int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	private boolean prime() {
		count = 5;
		return true;
	}
}
// === end ===

// === case: earlier_call_writer_annotated_field ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitEarlierCallWriterAnnotatedFieldSliceViolation {
	boolean primed = prime();
	@Deprecated
	int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	private boolean prime() {
		count = 5;
		return true;
	}
}
// === end ===

// === case: earlier_call_writer_inside_loop ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitEarlierCallWriterInsideLoopSliceViolation {
	boolean primed = prime();
	int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	private boolean prime() {
		for (var i = 0; i < 1; ++i)
			count = 5;
		return true;
	}
}
// === end ===

// === case: earlier_call_writer_nested_in_expression ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitEarlierCallWriterNestedInExpressionSliceViolation {
	int base = 1 + bump();
	int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	private int bump() {
		count = 5;
		return 1;
	}
}
// === end ===

// === case: earlier_call_writer_type_name_split ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitEarlierCallWriterTypeNameSplitSliceViolation {
	boolean primed = prime();
	int
			count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	private boolean prime() {
		count = 5;
		return true;
	}
}
// === end ===

// === case: earlier_call_writer_wrapped_value ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitEarlierCallWriterWrappedValueSliceViolation {
	boolean primed = prime();
	int count = // violation: Variable 'count' explicitly initialized to '0' (default value for its type).
			0;

	private boolean prime() {
		count = 5;
		return true;
	}
}
// === end ===

// === case: earlier_commented_write ===
class InputExplicitInitEarlierCommentedWriteSliceViolation {
	int base = /* this.count = 5 */ 1;
	int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: earlier_constructor_ref_external ===
// imports: java.util.function.Supplier
class InputExplicitInitEarlierConstructorRefExternalSliceViolation {
	private final Supplier<StringBuilder> factory = StringBuilder::new;
	private String label = null; // violation: Variable 'label' explicitly initialized to 'null' (default value for its type).
}
// === end ===

// === case: earlier_constructor_ref_writes ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
// imports: java.util.function.Supplier
class InputExplicitInitEarlierConstructorRefWritesSliceViolation {
	class Probe {
		Probe() {
			label = "probe";
		}
	}

	private final Supplier<Probe> factory = Probe::new;
	private String label = null; // violation: Variable 'label' explicitly initialized to 'null' (default value for its type).
}
// === end ===

// === case: earlier_declarator_calls_writer ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitEarlierDeclaratorCallsWriterSliceViolation {
	int bumped = bump(), count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	private int bump() {
		count = 5;
		return 1;
	}
}
// === end ===

// === case: earlier_external_call_named_like_writer ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitEarlierExternalCallNamedLikeWriterSliceViolation {
	private final StringBuilder log = new StringBuilder();
	private final StringBuilder copy = log.append('x');
	private int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	private void append() {
		count = 5;
	}
}
// === end ===

// === case: earlier_external_call_nested_public_method_writes_private_static ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitEarlierExternalCallNestedPublicMethodWritesPrivateStaticSliceViolation {
	static class Registry {
		public static void reset() {
			count = 5;
		}
	}

	static final Object HOOK = Hooks.install();
	private static int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: earlier_external_call_passes_this ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitEarlierExternalCallPassesThisSliceViolation {
	private final String text = String.valueOf(this);
	private boolean loaded = false; // violation: Variable 'loaded' explicitly initialized to 'false' (default value for its type).
}
// === end ===

// === case: earlier_external_call_passes_this_named_like_file_method ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitEarlierExternalCallPassesThisNamedLikeFileMethodSliceViolation {
	private final boolean tracked = Tracker.track(this);
	private boolean active = false; // violation: Variable 'active' explicitly initialized to 'false' (default value for its type).

	public void setActive(boolean value) {
		active = value;
	}

	boolean track() {
		return true;
	}
}
// === end ===

// === case: earlier_external_constructor_no_this ===
class InputExplicitInitEarlierExternalConstructorNoThisSliceViolation {
	private final StringBuilder log = new StringBuilder();
	private boolean loaded = false; // violation: Variable 'loaded' explicitly initialized to 'false' (default value for its type).
}
// === end ===

// === case: earlier_external_constructor_package_field ===
class InputExplicitInitEarlierExternalConstructorPackageFieldSliceViolation {
	private final StringBuilder log = new StringBuilder();
	boolean loaded = false; // violation: Variable 'loaded' explicitly initialized to 'false' (default value for its type).
}
// === end ===

// === case: earlier_external_factory_constructor_writes_private_static ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitEarlierExternalFactoryConstructorWritesPrivateStaticSliceViolation {
	static final InputExplicitInitEarlierExternalFactoryConstructorWritesPrivateStaticSliceViolation DEFAULT = WidgetFactory.create();
	private static int created = 0; // violation: Variable 'created' explicitly initialized to '0' (default value for its type).

	InputExplicitInitEarlierExternalFactoryConstructorWritesPrivateStaticSliceViolation() {
		++created;
	}
}
// === end ===

// === case: earlier_for_each_over_this_iterator_writes ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
// imports: java.util.Collections
// imports: java.util.Iterator
class InputExplicitInitEarlierForEachOverThisIteratorWritesSliceViolation implements Iterable<Object> {
	private final Runnable primer = () -> {
		var seen = 0;
		for (var element : this)
			++seen;
	};
	private int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	@Override
	public Iterator<Object> iterator() {
		count = 5;
		return Collections.emptyIterator();
	}
}
// === end ===

// === case: earlier_inherited_call ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitEarlierInheritedCallSliceViolation extends Thread {
	private final String label = getName();
	private boolean loaded = false; // violation: Variable 'loaded' explicitly initialized to 'false' (default value for its type).
}
// === end ===

// === case: earlier_inherited_call_named_like_file_method ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitEarlierInheritedCallNamedLikeFileMethodSliceViolation extends Thread {
	private final String label = getName();
	private boolean loaded = false; // violation: Variable 'loaded' explicitly initialized to 'false' (default value for its type).

	int getName(int index) {
		return index;
	}
}
// === end ===

// === case: earlier_inherited_super_call ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitEarlierInheritedSuperCallSliceViolation extends Thread {
	private final String label = super.getName();
	private boolean loaded = false; // violation: Variable 'loaded' explicitly initialized to 'false' (default value for its type).
}
// === end ===

// === case: earlier_inherited_super_call_named_like_file_method ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitEarlierInheritedSuperCallNamedLikeFileMethodSliceViolation extends Thread {
	private final String label = super.getName();
	private boolean loaded = false; // violation: Variable 'loaded' explicitly initialized to 'false' (default value for its type).

	int getName(int index) {
		return index;
	}
}
// === end ===

// === case: earlier_inner_class_constructor_writes ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitEarlierInnerClassConstructorWritesSliceViolation {
	class Probe {
		Probe() {
			label = "probe";
		}
	}

	Object probe = new Probe();
	String label = null; // violation: Variable 'label' explicitly initialized to 'null' (default value for its type).
}
// === end ===

// === case: earlier_inner_class_external_superclass ===
class InputExplicitInitEarlierInnerClassExternalSuperclassSliceViolation {
	class Probe extends Thread {
		int depth;
	}

	private final Object probe = new Probe();
	private String label = null; // violation: Variable 'label' explicitly initialized to 'null' (default value for its type).
}
// === end ===

// === case: earlier_inner_class_method_writes ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitEarlierInnerClassMethodWritesSliceViolation {
	class Probe {
		void reset() {
			label = "probe";
		}
	}

	private final Object probe = new Probe();
	private String label = null; // violation: Variable 'label' explicitly initialized to 'null' (default value for its type).
}
// === end ===

// === case: earlier_inner_class_superclass_constructor_writes ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitEarlierInnerClassSuperclassConstructorWritesSliceViolation {
	class Probe extends ProbeBase {
		int depth;
	}

	class ProbeBase {
		ProbeBase() {
			label = "base";
		}
	}

	Object probe = new Probe();
	String label = null; // violation: Variable 'label' explicitly initialized to 'null' (default value for its type).
}
// === end ===

// === case: earlier_lambda_no_write ===
class InputExplicitInitEarlierLambdaNoWriteSliceViolation {
	private final Comparable<String> same = other -> 0;
	private String label = null; // violation: Variable 'label' explicitly initialized to 'null' (default value for its type).
}
// === end ===

// === case: earlier_method_ref_external ===
class InputExplicitInitEarlierMethodRefExternalSliceViolation {
	private final Runnable pause = Thread::yield;
	private String label = null; // violation: Variable 'label' explicitly initialized to 'null' (default value for its type).
}
// === end ===

// === case: earlier_method_ref_on_this_non_writer ===
class InputExplicitInitEarlierMethodRefOnThisNonWriterSliceViolation {
	private final Runnable task = this::tick;
	private final StringBuilder log = new StringBuilder();
	private boolean loaded = false; // violation: Variable 'loaded' explicitly initialized to 'false' (default value for its type).

	private void tick() {
		log.append('t');
	}
}
// === end ===

// === case: earlier_method_ref_writer ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitEarlierMethodRefWriterSliceViolation {
	private final Runnable resetter = this::reset;
	private String label = null; // violation: Variable 'label' explicitly initialized to 'null' (default value for its type).

	void reset() {
		label = "reset";
	}
}
// === end ===

// === case: earlier_new_annotated_type_constructor_writes ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
class InputExplicitInitEarlierNewAnnotatedTypeConstructorWritesSliceViolation {
	static class Probe {
		Probe() {
			count = 5;
		}
	}

	@Target(ElementType.TYPE_USE)
	@interface Use {
	}

	static Object probe = new @Use Probe();
	private static int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: earlier_new_subclass_superclass_static_init_writes ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitEarlierNewSubclassSuperclassStaticInitWritesSliceViolation {
	static class Probe extends ProbeBase {
		int depth;
	}

	static class ProbeBase {
		static {
			InputExplicitInitEarlierNewSubclassSuperclassStaticInitWritesSliceViolation.count = 5;
		}
	}

	static Object probe = new Probe();
	private static int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: earlier_new_with_type_arguments_constructor_writes ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitEarlierNewWithTypeArgumentsConstructorWritesSliceViolation {
	static class Probe {
		<T> Probe() {
			count = 5;
		}
	}

	static Object probe = new <String>Probe();
	private static int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: earlier_overridable_call_private_setter_writes_private_field ===
abstract class InputExplicitInitEarlierOverridableCallPrivateSetterWritesPrivateFieldSliceViolation {
	private final boolean configured = configure();
	private int retries = 0; // violation: Variable 'retries' explicitly initialized to '0' (default value for its type).

	protected abstract boolean configure();

	private void setRetries(int value) {
		retries = value;
	}
}
// === end ===

// === case: earlier_overridable_call_protected_setter_writes_private_field ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
abstract class InputExplicitInitEarlierOverridableCallProtectedSetterWritesPrivateFieldSliceViolation {
	private final boolean configured = configure();
	private int retries = 0; // violation: Variable 'retries' explicitly initialized to '0' (default value for its type).

	protected abstract boolean configure();

	protected void setRetries(int value) {
		retries = value;
	}
}
// === end ===

// === case: earlier_own_class_reference_later_static_init_writes ===
class InputExplicitInitEarlierOwnClassReferenceLaterStaticInitWritesSliceViolation {
	static boolean primed = InputExplicitInitEarlierOwnClassReferenceLaterStaticInitWritesSliceViolation.prime();
	static int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	static {
		count = 5;
	}

	private static boolean prime() {
		return true;
	}
}
// === end ===

// === case: earlier_reference_to_class_superinterface_constant_initializer_writes ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitEarlierReferenceToClassSuperinterfaceConstantInitializerWritesSliceViolation {
	interface Base {
		boolean PRIMED = InputExplicitInitEarlierReferenceToClassSuperinterfaceConstantInitializerWritesSliceViolation.prime();
	}

	static class Probe implements Base {
		static int seed;
	}

	static int base = Probe.seed;
	private static int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	static boolean prime() {
		count = 5;
		return true;
	}
}
// === end ===

// === case: earlier_reference_to_enum_constructor_writes ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitEarlierReferenceToEnumConstructorWritesSliceViolation {
	enum Other {
		A;

		Other() {
			InputExplicitInitEarlierReferenceToEnumConstructorWritesSliceViolation.count = 5;
		}
	}

	static Other first = Other.A;
	private static int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: earlier_reference_to_enum_no_write ===
class InputExplicitInitEarlierReferenceToEnumNoWriteSliceViolation {
	enum Other {
		A
	}

	static boolean known = Other.A != null;
	private static int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: earlier_reference_to_interface_constant_initializer_writes ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitEarlierReferenceToInterfaceConstantInitializerWritesSliceViolation {
	interface Config {
		boolean PRIMED = InputExplicitInitEarlierReferenceToInterfaceConstantInitializerWritesSliceViolation.prime();
	}

	static boolean primed = Config.PRIMED;
	private static int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	static boolean prime() {
		count = 5;
		return true;
	}
}
// === end ===

// === case: earlier_reference_to_nested_class_instance_field_initializer ===
class InputExplicitInitEarlierReferenceToNestedClassInstanceFieldInitializerSliceViolation {
	static class Holder {
		static int seed;
		int copy = InputExplicitInitEarlierReferenceToNestedClassInstanceFieldInitializerSliceViolation.count = 5;
	}

	static int base = Holder.seed;
	private static int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: earlier_reference_to_nested_class_static_field_initializer_writes ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitEarlierReferenceToNestedClassStaticFieldInitializerWritesSliceViolation {
	static class Holder {
		static int seed = InputExplicitInitEarlierReferenceToNestedClassStaticFieldInitializerWritesSliceViolation.count = 5;
	}

	static int base = Holder.seed;
	private static int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: earlier_reference_to_nested_class_static_init_writes ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitEarlierReferenceToNestedClassStaticInitWritesSliceViolation {
	static class Holder {
		static int seed;

		static {
			InputExplicitInitEarlierReferenceToNestedClassStaticInitWritesSliceViolation.count = 5;
		}
	}

	static int base = Holder.seed;
	private static int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: earlier_reference_to_subclass_superclass_static_init_writes ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitEarlierReferenceToSubclassSuperclassStaticInitWritesSliceViolation {
	static class Base {
		static {
			count = 5;
		}
	}

	static class Probe extends Base {
		static int seed;
	}

	static int base = Probe.seed;
	private static int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: earlier_resource_this_close_writes ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitEarlierResourceThisCloseWritesSliceViolation implements AutoCloseable {
	private final Runnable primer = () -> {
		var uses = 0;
		try (var self = this) {
			++uses;
		}
	};
	private int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	@Override
	public void close() {
		count = 5;
	}
}
// === end ===

// === case: earlier_static_array_creation_package_field ===
class InputExplicitInitEarlierStaticArrayCreationPackageFieldSliceViolation {
	static int[] slots = new int[4];
	static long count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: earlier_static_call_nested_class_writer ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitEarlierStaticCallNestedClassWriterSliceViolation {
	static class Holder {
		static boolean prime() {
			InputExplicitInitEarlierStaticCallNestedClassWriterSliceViolation.count = 5;
			return true;
		}
	}

	static boolean primed = Holder.prime();
	static int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: earlier_static_call_non_writer ===
class InputExplicitInitEarlierStaticCallNonWriterSliceViolation {
	static boolean primed = prime();
	static int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	static boolean prime() {
		return true;
	}
}
// === end ===

// === case: earlier_static_call_writer ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitEarlierStaticCallWriterSliceViolation {
	static boolean primed = prime();
	static int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	static boolean prime() {
		count = 5;
		return true;
	}
}
// === end ===

// === case: earlier_static_declarator_calls_writer ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitEarlierStaticDeclaratorCallsWriterSliceViolation {
	static int bumped = bump(), count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	static int bump() {
		count = 5;
		return 1;
	}
}
// === end ===

// === case: earlier_static_external_call_named_like_file_method ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitEarlierStaticExternalCallNamedLikeFileMethodSliceViolation {
	static boolean registered = Plugins.register();
	static int active = 0; // violation: Variable 'active' explicitly initialized to '0' (default value for its type).

	static boolean register() {
		return true;
	}
}
// === end ===

// === case: earlier_static_external_call_package_field ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitEarlierStaticExternalCallPackageFieldSliceViolation {
	static boolean headless = Boolean.getBoolean("x");
	static int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: earlier_static_external_call_private_field ===
class InputExplicitInitEarlierStaticExternalCallPrivateFieldSliceViolation {
	static boolean headless = Boolean.getBoolean("x");
	private static int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: earlier_static_external_call_private_field_public_reader ===
// imports: java.util.logging.Logger
class InputExplicitInitEarlierStaticExternalCallPrivateFieldPublicReaderSliceViolation {
	private static final Logger LOG = Logger.getLogger("x");
	private static int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	public int count() {
		return count;
	}
}
// === end ===

// === case: earlier_static_external_call_private_writer_private_field ===
class InputExplicitInitEarlierStaticExternalCallPrivateWriterPrivateFieldSliceViolation {
	static final Object HOOK = Hooks.install();
	private static int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	private static void reset() {
		count = 5;
	}
}
// === end ===

// === case: earlier_static_external_field_read_package_field ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitEarlierStaticExternalFieldReadPackageFieldSliceViolation {
	static final int LIMIT = Config.limit;
	static int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: earlier_static_external_method_ref_named_like_file_method ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitEarlierStaticExternalMethodRefNamedLikeFileMethodSliceViolation {
	static final Runnable HOOK = Plugins::register;
	static int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	static void register() {
	}
}
// === end ===

// === case: earlier_static_import_named_like_nested_method ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
// imports: static java.lang.Boolean.getBoolean
class InputExplicitInitEarlierStaticImportNamedLikeNestedMethodSliceViolation {
	static class Other {
		static boolean getBoolean(String key) {
			return key == null;
		}
	}

	static boolean headless = getBoolean("x");
	static int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: earlier_static_new_object_package_field ===
class InputExplicitInitEarlierStaticNewObjectPackageFieldSliceViolation {
	static Object lock = new Object();
	static String label = null; // violation: Variable 'label' explicitly initialized to 'null' (default value for its type).
}
// === end ===

// === case: earlier_static_variable_member_read_package_field ===
class InputExplicitInitEarlierStaticVariableMemberReadPackageFieldSliceViolation {
	static final int[] SIZES = {1};
	static final int FIRST = SIZES.length;
	static int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: earlier_static_variable_receiver_call_package_field ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitEarlierStaticVariableReceiverCallPackageFieldSliceViolation {
	static final class Helper {
		boolean ready() {
			return true;
		}
	}

	static final Helper HELPER = new Helper();
	static boolean ready = HELPER.ready();
	static int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: earlier_string_concat_this_to_string_writes ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitEarlierStringConcatThisToStringWritesSliceViolation {
	private final String label = "x" + this;
	private int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	@Override
	public String toString() {
		count = 5;
		return "x";
	}
}
// === end ===

// === case: earlier_super_call_same_file_superclass_non_writer ===
class InputExplicitInitEarlierSuperCallSameFileSuperclassNonWriterSliceBase {
	boolean ready() {
		return true;
	}
}

class InputExplicitInitEarlierSuperCallSameFileSuperclassNonWriterSliceViolation extends InputExplicitInitEarlierSuperCallSameFileSuperclassNonWriterSliceBase {
	private final boolean primed = super.ready();
	private boolean loaded = false; // violation: Variable 'loaded' explicitly initialized to 'false' (default value for its type).
}
// === end ===

// === case: earlier_this_alias_without_call ===
class InputExplicitInitEarlierThisAliasWithoutCallSliceViolation {
	private final InputExplicitInitEarlierThisAliasWithoutCallSliceViolation self = this;
	private boolean loaded = false; // violation: Variable 'loaded' explicitly initialized to 'false' (default value for its type).
}
// === end ===

// === case: earlier_write_and_line_comment_no_home ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitEarlierWriteAndLineCommentNoHomeSliceViolation {
	boolean primed = prime();
	int count = // c // violation: Variable 'count' explicitly initialized to '0' (default value for its type).
			0; /* d
			e */

	private boolean prime() {
		count = 5;
		return true;
	}
}
// === end ===

// === case: earlier_write_multi_declarator_both_written ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
// multi-fix-expected
class InputExplicitInitEarlierWriteMultiDeclaratorBothWrittenSliceViolation {
	boolean primed = prime();
	int count = 0, // violation: Variable 'count' explicitly initialized to '0' (default value for its type).
			total = 0; // violation: Variable 'total' explicitly initialized to '0' (default value for its type).

	private boolean prime() {
		count = 5;
		total = 5;
		return true;
	}
}
// === end ===

// === case: earlier_write_multi_declarator_first_written ===
class InputExplicitInitEarlierWriteMultiDeclaratorFirstWrittenSliceViolation {
	boolean primed = prime();
	int count = 0, // violation: Variable 'count' explicitly initialized to '0' (default value for its type).
			total = 0; // violation: Variable 'total' explicitly initialized to '0' (default value for its type).

	private boolean prime() {
		count = 5;
		return true;
	}
}
// === end ===

// === case: earlier_write_multi_declarator_middle_written ===
class InputExplicitInitEarlierWriteMultiDeclaratorMiddleWrittenSliceViolation {
	boolean primed = prime();
	int count = 0, // violation: Variable 'count' explicitly initialized to '0' (default value for its type).
			limit = 0, // violation: Variable 'limit' explicitly initialized to '0' (default value for its type).
			total = 0; // violation: Variable 'total' explicitly initialized to '0' (default value for its type).

	private boolean prime() {
		limit = 5;
		return true;
	}
}
// === end ===

// === case: earlier_write_multi_declarator_second_written ===
class InputExplicitInitEarlierWriteMultiDeclaratorSecondWrittenSliceViolation {
	boolean primed = prime();
	int count = 0, // violation: Variable 'count' explicitly initialized to '0' (default value for its type).
			total = 0; // violation: Variable 'total' explicitly initialized to '0' (default value for its type).

	private boolean prime() {
		total = 5;
		return true;
	}
}
// === end ===

// === case: earlier_write_other_class_same_name ===
class InputExplicitInitEarlierWriteOtherClassSameNameSliceViolation {
	static class Holder {
		static int count;
	}

	int base = Holder.count = 5;
	int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: earlier_write_other_nested_class_qualified ===
class InputExplicitInitEarlierWriteOtherNestedClassQualifiedSliceViolation {
	static class Outer {
		static class Holder {
			static int count;
		}
	}

	int base = Outer.Holder.count = 5;
	int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: earlier_write_through_alias ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitEarlierWriteThroughAliasSliceViolation {
	private final InputExplicitInitEarlierWriteThroughAliasSliceViolation self = this;
	int base = self.count = 5;
	int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: earlier_write_through_subclass_name ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitEarlierWriteThroughSubclassNameSliceViolation {
	static class Holder extends InputExplicitInitEarlierWriteThroughSubclassNameSliceViolation {
		int depth;
	}

	static int base = Holder.count = 5;
	static int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).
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

// === case: remove_binary_zero ===
class InputExplicitInitRemoveBinaryZeroSliceViolation {
	int x = 0b0; // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: remove_binary_zero_uppercase_prefix ===
class InputExplicitInitRemoveBinaryZeroUppercasePrefixSliceViolation {
	int x = 0B0; // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: remove_boolean_comment_between_name_and_eq ===
class InputExplicitInitRemoveBooleanCommentBetweenNameAndEqSliceViolation {
	boolean b /* x = y */ = false; // violation: Variable 'b' explicitly initialized to 'false' (default value for its type).
}
// === end ===

// === case: remove_boolean_false ===
class InputExplicitInitRemoveBooleanFalseSliceViolation {
	boolean b = false; // violation: Variable 'b' explicitly initialized to 'false' (default value for its type).
}
// === end ===

// === case: remove_byte_zero ===
class InputExplicitInitRemoveByteZeroSliceViolation {
	byte b = 0; // violation: Variable 'b' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: remove_char_int_zero ===
class InputExplicitInitRemoveCharIntZeroSliceViolation {
	char c = 0; // violation: Variable 'c' explicitly initialized to '\0' (default value for its type).
}
// === end ===

// === case: remove_char_null ===
class InputExplicitInitRemoveCharNullSliceViolation {
	char c = '\0'; // violation: Variable 'c' explicitly initialized to '\0' (default value for its type).
}
// === end ===

// === case: remove_char_null_comment_after_value ===
class InputExplicitInitRemoveCharNullCommentAfterValueSliceViolation {
	char c = '\0' /* z */; // violation: Variable 'c' explicitly initialized to '\0' (default value for its type).
}
// === end ===

// === case: remove_char_null_comment_both_sides ===
class InputExplicitInitRemoveCharNullCommentBothSidesSliceViolation {
	char c = /* a */ '\0' /* b */; // violation: Variable 'c' explicitly initialized to '\0' (default value for its type).
}
// === end ===

// === case: remove_double_underflow_threshold ===
class InputExplicitInitRemoveDoubleUnderflowThresholdSliceViolation {
	double d = 2.4e-324; // violation: Variable 'd' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: remove_double_underflow_to_zero ===
class InputExplicitInitRemoveDoubleUnderflowToZeroSliceViolation {
	double d = 1.0e-999; // violation: Variable 'd' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: remove_double_zero ===
class InputExplicitInitRemoveDoubleZeroSliceViolation {
	double d = 0.0; // violation: Variable 'd' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: remove_double_zero_exponent ===
class InputExplicitInitRemoveDoubleZeroExponentSliceViolation {
	double d = 0.0e0; // violation: Variable 'd' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: remove_double_zero_exponent_underscore ===
class InputExplicitInitRemoveDoubleZeroExponentUnderscoreSliceViolation {
	double d = 0.0e1_0; // violation: Variable 'd' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: remove_double_zero_exponent_with_minus_sign ===
class InputExplicitInitRemoveDoubleZeroExponentMinusSliceViolation {
	double d = 0.0e-0; // violation: Variable 'd' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: remove_double_zero_exponent_with_plus_sign ===
class InputExplicitInitRemoveDoubleZeroExponentPlusSliceViolation {
	double d = 0.0e+0; // violation: Variable 'd' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: remove_double_zero_leading_dot ===
class InputExplicitInitRemoveDoubleZeroLeadingDotSliceViolation {
	double d = .0; // violation: Variable 'd' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: remove_double_zero_multi_digit_exponent ===
class InputExplicitInitRemoveDoubleZeroMultiDigitExponentSliceViolation {
	double d = 0.0e12; // violation: Variable 'd' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: remove_double_zero_multiple_decimals ===
class InputExplicitInitRemoveDoubleZeroMultipleDecimalsSliceViolation {
	double d = 0.000; // violation: Variable 'd' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: remove_double_zero_nonzero_exponent ===
class InputExplicitInitRemoveDoubleZeroNonzeroExponentSliceViolation {
	double d = 0.0e1; // violation: Variable 'd' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: remove_double_zero_nonzero_exponent_with_minus_sign ===
class InputExplicitInitRemoveDoubleZeroNonzeroExponentMinusSliceViolation {
	double d = 0.0e-1; // violation: Variable 'd' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: remove_double_zero_nonzero_exponent_with_plus_sign ===
class InputExplicitInitRemoveDoubleZeroNonzeroExponentPlusSliceViolation {
	double d = 0.0e+1; // violation: Variable 'd' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: remove_double_zero_nonzero_uppercase_exponent ===
class InputExplicitInitRemoveDoubleZeroNonzeroUppercaseExponentSliceViolation {
	double d = 0.0E1; // violation: Variable 'd' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: remove_double_zero_nonzero_uppercase_exponent_with_minus_sign ===
class InputExplicitInitRemoveDoubleZeroNonzeroUppercaseExponentMinusSliceViolation {
	double d = 0.0E-1; // violation: Variable 'd' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: remove_double_zero_nonzero_uppercase_exponent_with_plus_sign ===
class InputExplicitInitRemoveDoubleZeroNonzeroUppercaseExponentPlusSliceViolation {
	double d = 0.0E+1; // violation: Variable 'd' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: remove_double_zero_trailing_dot ===
class InputExplicitInitRemoveDoubleZeroTrailingDotSliceViolation {
	double d = 0.; // violation: Variable 'd' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: remove_double_zero_uppercase_exponent ===
class InputExplicitInitRemoveDoubleZeroUppercaseExponentSliceViolation {
	double d = 0.0E0; // violation: Variable 'd' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: remove_double_zero_uppercase_suffix ===
class InputExplicitInitRemoveDoubleZeroUppercaseSuffixSliceViolation {
	double d = 0.0D; // violation: Variable 'd' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: remove_double_zero_with_suffix ===
class InputExplicitInitRemoveDoubleZeroWithSuffixSliceViolation {
	double d = 0.0d; // violation: Variable 'd' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: remove_float_zero ===
class InputExplicitInitRemoveFloatZeroSliceViolation {
	float f = 0.0f; // violation: Variable 'f' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: remove_float_zero_trailing_dot ===
class InputExplicitInitRemoveFloatZeroTrailingDotSliceViolation {
	float f = 0.f; // violation: Variable 'f' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: remove_float_zero_with_underscores ===
class InputExplicitInitRemoveFloatZeroWithUnderscoresSliceViolation {
	float f = 0_0.0_0f; // violation: Variable 'f' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: remove_float_zero_without_decimal ===
class InputExplicitInitRemoveFloatZeroWithoutDecimalSliceViolation {
	float f = 0F; // violation: Variable 'f' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: remove_hex_zero ===
class InputExplicitInitRemoveHexZeroSliceViolation {
	int x = 0x0; // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: remove_hex_zero_double_p_exponent ===
class InputExplicitInitRemoveHexZeroDoublePExponentSliceViolation {
	double d = 0x0.0p0; // violation: Variable 'd' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: remove_hex_zero_nonzero_uppercase_p_exponent ===
class InputExplicitInitRemoveHexZeroNonzeroUppercasePExponentSliceViolation {
	float f = 0x0.0P1f; // violation: Variable 'f' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: remove_hex_zero_p_exponent_with_double_suffix ===
class InputExplicitInitRemoveHexZeroPExponentDoubleSuffixSliceViolation {
	double d = 0x0.0p0d; // violation: Variable 'd' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: remove_hex_zero_p_exponent_with_minus_sign ===
class InputExplicitInitRemoveHexZeroPExponentMinusSliceViolation {
	float f = 0x0.0p-1f; // violation: Variable 'f' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: remove_hex_zero_p_exponent_with_plus_sign ===
class InputExplicitInitRemoveHexZeroPExponentPlusSliceViolation {
	float f = 0x0.0p+1f; // violation: Variable 'f' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: remove_hex_zero_uppercase_prefix ===
class InputExplicitInitRemoveHexZeroUppercasePrefixSliceViolation {
	int x = 0X0; // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: remove_hex_zero_with_long_suffix ===
class InputExplicitInitRemoveHexZeroWithLongSuffixSliceViolation {
	long x = 0x0L; // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: remove_hex_zero_with_long_suffix_comment_after ===
class InputExplicitInitRemoveHexZeroWithLongSuffixCommentAfterSliceViolation {
	long x = 0x0L /* hex */; // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: remove_hex_zero_with_nonzero_p_exponent ===
class InputExplicitInitRemoveHexZeroWithNonzeroPExponentSliceViolation {
	float f = 0x0.0p1f; // violation: Variable 'f' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: remove_hex_zero_with_p_exponent ===
class InputExplicitInitRemoveHexZeroWithPExponentSliceViolation {
	float f = 0x0.0p0f; // violation: Variable 'f' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: remove_hex_zero_with_uppercase_p_exponent ===
class InputExplicitInitRemoveHexZeroWithUppercasePExponentSliceViolation {
	float f = 0x0.0P0f; // violation: Variable 'f' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: remove_int_zero ===
class InputExplicitInitRemoveIntZeroSliceViolation {
	int x = 0; // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: remove_int_zero_comment_adjacent_no_space ===
class InputExplicitInitRemoveIntZeroCommentAdjacentNoSpaceSliceViolation {
	int x =/* c */0/* d */; // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: remove_int_zero_comment_after_value ===
class InputExplicitInitRemoveIntZeroCommentAfterValueSliceViolation {
	int x = 0 /* c */; // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: remove_int_zero_comment_before_value ===
class InputExplicitInitRemoveIntZeroCommentBeforeValueSliceViolation {
	int x = /* c */ 0; // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: remove_int_zero_comment_both_sides ===
class InputExplicitInitRemoveIntZeroCommentBothSidesSliceViolation {
	int x = /* a */ 0 /* b */; // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: remove_int_zero_comment_default_text ===
class InputExplicitInitRemoveIntZeroCommentDefaultTextSliceViolation {
	int x = 0 /* 0 */; // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: remove_int_zero_comment_multiple_same_side ===
class InputExplicitInitRemoveIntZeroCommentMultipleSameSideSliceViolation {
	int x = 0 /* a */ /* b */; // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: remove_int_zero_comment_opening_with_slash ===
class InputExplicitInitRemoveIntZeroCommentOpeningWithSlashSliceViolation {
	int x = /*/ c */ 0; // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: remove_int_zero_comment_with_stray_quote ===
class InputExplicitInitRemoveIntZeroCommentWithStrayQuoteSliceViolation {
	int x = 0 /* he said " */; // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: remove_int_zero_comment_with_structural_chars ===
class InputExplicitInitRemoveIntZeroCommentWithStructuralCharsSliceViolation {
	int x = 0 /* a;b,c=d */; // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: remove_int_zero_doc_comment_before_value ===
class InputExplicitInitRemoveIntZeroDocCommentBeforeValueSliceViolation {
	int x = /** d */ 0; // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: remove_int_zero_interface_nested_class_field ===
interface InputExplicitInitRemoveIntZeroInterfaceNestedClassFieldSliceViolation {
	class Holder {
		int x = 0; // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
	}
}
// === end ===

// === case: remove_int_zero_local_class_field ===
class InputExplicitInitRemoveIntZeroLocalClassFieldSliceViolation {
	void f() {
		class Local {
			int x = 0; // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
		}

		new Local();
	}
}
// === end ===

// === case: remove_int_zero_tab_between_eq_and_value ===
class InputExplicitInitRemoveIntZeroTabBetweenEqAndValueSliceViolation {
	int x =	0; // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: remove_int_zero_trailing_line_comment ===
class InputExplicitInitRemoveIntZeroTrailingLineCommentSliceViolation {
	int x = 0; // keep me // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: remove_long_zero ===
class InputExplicitInitRemoveLongZeroSliceViolation {
	long x = 0L; // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: remove_long_zero_lowercase_suffix ===
class InputExplicitInitRemoveLongZeroLowercaseSuffixSliceViolation {
	long x = 0l; // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: remove_null ===
class InputExplicitInitRemoveNullSliceViolation {
	Object o = null; // violation: Variable 'o' explicitly initialized to 'null' (default value for its type).
}
// === end ===

// === case: remove_null_array_type ===
class InputExplicitInitRemoveNullArrayTypeSliceViolation {
	int[] a = null; // violation: Variable 'a' explicitly initialized to 'null' (default value for its type).
}
// === end ===

// === case: remove_null_generic_type ===
// imports: java.util.Map
class InputExplicitInitRemoveNullGenericTypeSliceViolation {
	Map<String, Integer> m = null; // violation: Variable 'm' explicitly initialized to 'null' (default value for its type).
}
// === end ===

// === case: remove_octal_zero ===
class InputExplicitInitRemoveOctalZeroSliceViolation {
	int x = 00; // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: remove_short_zero ===
class InputExplicitInitRemoveShortZeroSliceViolation {
	short s = 0; // violation: Variable 's' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: static_code_before_instance_field ===
class InputExplicitInitStaticCodeBeforeInstanceFieldSliceViolation {
	static boolean primed = prime();

	static boolean prime() {
		new InputExplicitInitStaticCodeBeforeInstanceFieldSliceViolation().count = 5;
		return true;
	}

	int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: static_field_superclass_override_writes ===
class InputExplicitInitStaticFieldSuperclassOverrideWritesSliceBase {
	InputExplicitInitStaticFieldSuperclassOverrideWritesSliceBase() {
		init();
	}

	void init() {
		System.out.println("base");
	}
}

class InputExplicitInitStaticFieldSuperclassOverrideWritesSliceViolation extends InputExplicitInitStaticFieldSuperclassOverrideWritesSliceBase {
	static int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	@Override
	void init() {
		++count;
	}
}
// === end ===

// === case: static_init_before_instance_field ===
class InputExplicitInitStaticInitBeforeInstanceFieldSliceViolation {
	static {
		new InputExplicitInitStaticInitBeforeInstanceFieldSliceViolation().count = 5;
	}

	int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: static_nested_class_super_constructor_override_writes ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitStaticNestedClassSuperConstructorOverrideWritesSliceBase {
	InputExplicitInitStaticNestedClassSuperConstructorOverrideWritesSliceBase() {
		init();
	}

	void init() {
		System.out.println("base");
	}
}

class InputExplicitInitStaticNestedClassSuperConstructorOverrideWritesSliceViolation {
	static class Nested extends InputExplicitInitStaticNestedClassSuperConstructorOverrideWritesSliceBase {
		int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

		@Override
		void init() {
			count = 5;
		}
	}
}
// === end ===

// === case: static_singleton_constructor_writes ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitStaticSingletonConstructorWritesSliceViolation {
	static final InputExplicitInitStaticSingletonConstructorWritesSliceViolation INSTANCE = new InputExplicitInitStaticSingletonConstructorWritesSliceViolation();
	static int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	InputExplicitInitStaticSingletonConstructorWritesSliceViolation() {
		++count;
	}
}
// === end ===

// === case: static_singleton_external_superclass ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitStaticSingletonExternalSuperclassSliceViolation extends Thread {
	static final InputExplicitInitStaticSingletonExternalSuperclassSliceViolation INSTANCE = new InputExplicitInitStaticSingletonExternalSuperclassSliceViolation();
	private static int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: static_singleton_instance_field_initializer_writes ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitStaticSingletonInstanceFieldInitializerWritesSliceViolation {
	static final InputExplicitInitStaticSingletonInstanceFieldInitializerWritesSliceViolation INSTANCE = new InputExplicitInitStaticSingletonInstanceFieldInitializerWritesSliceViolation();
	static int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	final int id = ++count;
}
// === end ===

// === case: static_singleton_instance_initializer_writes ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitStaticSingletonInstanceInitializerWritesSliceViolation {
	static final InputExplicitInitStaticSingletonInstanceInitializerWritesSliceViolation INSTANCE = new InputExplicitInitStaticSingletonInstanceInitializerWritesSliceViolation();
	static int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	{
		++count;
	}
}
// === end ===

// === case: static_singleton_later_static_field_writes ===
class InputExplicitInitStaticSingletonLaterStaticFieldWritesSliceViolation {
	static final InputExplicitInitStaticSingletonLaterStaticFieldWritesSliceViolation INSTANCE = new InputExplicitInitStaticSingletonLaterStaticFieldWritesSliceViolation();
	static int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).
	static int seed = ++count;
}
// === end ===

// === case: static_singleton_no_write ===
class InputExplicitInitStaticSingletonNoWriteSliceViolation {
	static final InputExplicitInitStaticSingletonNoWriteSliceViolation INSTANCE = new InputExplicitInitStaticSingletonNoWriteSliceViolation();
	static int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: static_singleton_subclass_qualified_super_write ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitStaticSingletonSubclassQualifiedSuperWriteSliceViolation {
	static final InputExplicitInitStaticSingletonSubclassQualifiedSuperWriteSliceViolation DEFAULT = new InputExplicitInitStaticSingletonSubclassQualifiedSuperWriteSliceSub();
	static int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).
}

class InputExplicitInitStaticSingletonSubclassQualifiedSuperWriteSliceSub extends InputExplicitInitStaticSingletonSubclassQualifiedSuperWriteSliceViolation {
	class Inner {
		Inner() {
			InputExplicitInitStaticSingletonSubclassQualifiedSuperWriteSliceSub.super.count = 5;
		}
	}

	InputExplicitInitStaticSingletonSubclassQualifiedSuperWriteSliceSub() {
		new Inner();
	}
}
// === end ===

// === case: static_singleton_subclass_super_write ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitStaticSingletonSubclassSuperWriteSliceViolation {
	static final InputExplicitInitStaticSingletonSubclassSuperWriteSliceViolation DEFAULT = new InputExplicitInitStaticSingletonSubclassSuperWriteSliceSub();
	static int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).
}

class InputExplicitInitStaticSingletonSubclassSuperWriteSliceSub extends InputExplicitInitStaticSingletonSubclassSuperWriteSliceViolation {
	InputExplicitInitStaticSingletonSubclassSuperWriteSliceSub() {
		super.count = 5;
	}
}
// === end ===

// === case: static_singleton_uncalled_static_writer ===
class InputExplicitInitStaticSingletonUncalledStaticWriterSliceViolation {
	static final InputExplicitInitStaticSingletonUncalledStaticWriterSliceViolation INSTANCE = new InputExplicitInitStaticSingletonUncalledStaticWriterSliceViolation();
	static int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	static void reset() {
		count = 5;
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

// === case: wrapped_after_eq ===
class InputExplicitInitWrappedAfterEqSliceViolation {
	int x = // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
			0;
}
// === end ===

// === case: wrapped_after_eq_annotated_javadoc_field ===
class InputExplicitInitWrappedAfterEqAnnotatedJavadocFieldSliceViolation {
	/** Doc. */
	@Deprecated
	int x = // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
			0;
}
// === end ===

// === case: wrapped_after_eq_anonymous_class_field ===
class InputExplicitInitWrappedAfterEqAnonymousClassFieldSliceViolation {
	Object holder = new Object() {
		int x = // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
				0;
	};
}
// === end ===

// === case: wrapped_after_eq_array_null ===
class InputExplicitInitWrappedAfterEqArrayNullSliceViolation {
	String[][] names = // violation: Variable 'names' explicitly initialized to 'null' (default value for its type).
			null;
}
// === end ===

// === case: wrapped_after_eq_blank_line ===
class InputExplicitInitWrappedAfterEqBlankLineSliceViolation {
	int x = // violation: Variable 'x' explicitly initialized to '0' (default value for its type).

			0;
}
// === end ===

// === case: wrapped_after_eq_boolean_false ===
class InputExplicitInitWrappedAfterEqBooleanFalseSliceViolation {
	boolean b = // violation: Variable 'b' explicitly initialized to 'false' (default value for its type).
			false;
}
// === end ===

// === case: wrapped_after_eq_char_int_zero ===
class InputExplicitInitWrappedAfterEqCharIntZeroSliceViolation {
	char c = // violation: Variable 'c' explicitly initialized to '\0' (default value for its type).
			0;
}
// === end ===

// === case: wrapped_after_eq_char_null ===
class InputExplicitInitWrappedAfterEqCharNullSliceViolation {
	char c = // violation: Variable 'c' explicitly initialized to '\0' (default value for its type).
			'\0';
}
// === end ===

// === case: wrapped_after_eq_char_sibling_with_semicolon ===
class InputExplicitInitWrappedAfterEqCharSiblingWithSemicolonSliceViolation {
	char c = // violation: Variable 'c' explicitly initialized to '\0' (default value for its type).
			'\0', d = ';';
}
// === end ===

// === case: wrapped_after_eq_double_signed_exponent ===
class InputExplicitInitWrappedAfterEqDoubleSignedExponentSliceViolation {
	double d = // violation: Variable 'd' explicitly initialized to '0' (default value for its type).
			1.0e-999;
}
// === end ===

// === case: wrapped_after_eq_double_zero_suffix ===
class InputExplicitInitWrappedAfterEqDoubleZeroSuffixSliceViolation {
	double d = // violation: Variable 'd' explicitly initialized to '0' (default value for its type).
			0.0d;
}
// === end ===

// === case: wrapped_after_eq_entry_state_block_comment ===
class InputExplicitInitWrappedAfterEqEntryStateBlockCommentSliceViolation {
	/* open
	stray " */ int x = // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
			0;
}
// === end ===

// === case: wrapped_after_eq_enum_field ===
enum InputExplicitInitWrappedAfterEqEnumFieldSliceViolation {
	A;

	int x = // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
			0;
}
// === end ===

// === case: wrapped_after_eq_float_zero ===
class InputExplicitInitWrappedAfterEqFloatZeroSliceViolation {
	float f = // violation: Variable 'f' explicitly initialized to '0' (default value for its type).
			0.0f;
}
// === end ===

// === case: wrapped_after_eq_line_comment ===
class InputExplicitInitWrappedAfterEqLineCommentSliceViolation {
	int x = // c // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
			0;
}
// === end ===

// === case: wrapped_after_eq_long_zero ===
class InputExplicitInitWrappedAfterEqLongZeroSliceViolation {
	long x = // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
			0L;
}
// === end ===

// === case: wrapped_after_eq_nested_class_field ===
class InputExplicitInitWrappedAfterEqNestedClassFieldSliceViolation {
	static class Inner {
		int x = // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
				0;
	}
}
// === end ===

// === case: wrapped_after_eq_null ===
class InputExplicitInitWrappedAfterEqNullSliceViolation {
	Object o = // violation: Variable 'o' explicitly initialized to 'null' (default value for its type).
			null;
}
// === end ===

// === case: wrapped_after_eq_record_static_field ===
record InputExplicitInitWrappedAfterEqRecordStaticFieldSliceViolation() {
	static int x = // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
			0;
}
// === end ===

// === case: wrapped_after_eq_static_field ===
class InputExplicitInitWrappedAfterEqStaticFieldSliceViolation {
	private static int x = // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
			0;
}
// === end ===

// === case: wrapped_after_eq_string_sibling_with_semicolon ===
class InputExplicitInitWrappedAfterEqStringSiblingWithSemicolonSliceViolation {
	String s = // violation: Variable 's' explicitly initialized to 'null' (default value for its type).
			null, t = "a;b";
}
// === end ===

// === case: wrapped_before_eq ===
class InputExplicitInitWrappedBeforeEqSliceViolation {
	int x // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
			= 0;
}
// === end ===

// === case: wrapped_before_eq_array_null ===
class InputExplicitInitWrappedBeforeEqArrayNullSliceViolation {
	int[] a // violation: Variable 'a' explicitly initialized to 'null' (default value for its type).
			= null;
}
// === end ===

// === case: wrapped_before_eq_nested_generic_null ===
// imports: java.util.List
// imports: java.util.Map
class InputExplicitInitWrappedBeforeEqNestedGenericNullSliceViolation {
	Map<String, List<Integer>> m // violation: Variable 'm' explicitly initialized to 'null' (default value for its type).
			= null;
}
// === end ===

// === case: wrapped_before_semicolon ===
class InputExplicitInitWrappedBeforeSemicolonSliceViolation {
	int x = 0 // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
			;
}
// === end ===

// === case: wrapped_block_comment_after_value ===
class InputExplicitInitWrappedBlockCommentAfterValueSliceViolation {
	int x = 0 /* a // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
			b */;
}
// === end ===

// === case: wrapped_comment_block_before_break ===
class InputExplicitInitWrappedCommentBlockBeforeBreakSliceViolation {
	int x = /* c */ // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
			0;
}
// === end ===

// === case: wrapped_comment_block_before_wrapped_eq ===
class InputExplicitInitWrappedCommentBlockBeforeWrappedEqSliceViolation {
	int x /* c */ // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
			= 0;
}
// === end ===

// === case: wrapped_comment_block_before_wrapped_semicolon ===
class InputExplicitInitWrappedCommentBlockBeforeWrappedSemicolonSliceViolation {
	int x = 0 /* c */ // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
			;
}
// === end ===

// === case: wrapped_comment_block_on_value_line ===
class InputExplicitInitWrappedCommentBlockOnValueLineSliceViolation {
	int x = // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
			/* c */ 0;
}
// === end ===

// === case: wrapped_comment_block_own_line_before_eq ===
class InputExplicitInitWrappedCommentBlockOwnLineBeforeEqSliceViolation {
	int x // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
			/* c */
			= 0;
}
// === end ===

// === case: wrapped_comment_both_sides ===
class InputExplicitInitWrappedCommentBothSidesSliceViolation {
	int x = /* a */ // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
			0 /* b */;
}
// === end ===

// === case: wrapped_comment_line_before_wrapped_eq ===
class InputExplicitInitWrappedCommentLineBeforeWrappedEqSliceViolation {
	int x // c // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
			= 0;
}
// === end ===

// === case: wrapped_comment_line_before_wrapped_semicolon ===
class InputExplicitInitWrappedCommentLineBeforeWrappedSemicolonSliceViolation {
	int x = 0 // c // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
			;
}
// === end ===

// === case: wrapped_comment_line_own_line ===
class InputExplicitInitWrappedCommentLineOwnLineSliceViolation {
	int x = // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
			// c
			0;
}
// === end ===

// === case: wrapped_comment_multiline_block_before_eq ===
class InputExplicitInitWrappedCommentMultilineBlockBeforeEqSliceViolation {
	int x /* a // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
			b */ = 0;
}
// === end ===

// === case: wrapped_comment_multiline_block_before_value ===
class InputExplicitInitWrappedCommentMultilineBlockBeforeValueSliceViolation {
	int x = /* a // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
			b */ 0;
}
// === end ===

// === case: wrapped_every_token ===
class InputExplicitInitWrappedEveryTokenSliceViolation {
	int x // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
			=
			0
			;
}
// === end ===

// === case: wrapped_line_comment_and_trailing_block_comment ===
class InputExplicitInitWrappedLineCommentAndTrailingBlockCommentSliceViolation {
	int x = // c // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
			0; /* d */
}
// === end ===

// === case: wrapped_line_comment_and_trailing_line_comment ===
class InputExplicitInitWrappedLineCommentAndTrailingLineCommentSliceViolation {
	int x = // c // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
			0; // d
}
// === end ===

// === case: wrapped_line_comment_sibling_string_with_slashes ===
class InputExplicitInitWrappedLineCommentSiblingStringWithSlashesSliceViolation {
	String s = // c // violation: Variable 's' explicitly initialized to 'null' (default value for its type).
			null, t = "a//b";
}
// === end ===

// === case: wrapped_line_comment_structural_chars ===
class InputExplicitInitWrappedLineCommentStructuralCharsSliceViolation {
	int x = // a;b,c=d // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
			0;
}
// === end ===

// === case: wrapped_line_comment_tail_opens_block_comment ===
// skip-reason: cannot remove the initializer: a line comment inside it has nowhere to go, since the line it would move to ends inside a comment or text block
class InputExplicitInitWrappedLineCommentTailOpensBlockCommentSliceViolation {
	int x = // c // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
			0; /* d
			e */
}
// === end ===

// === case: wrapped_line_comment_terminator_line_inside_block_comment ===
class InputExplicitInitWrappedLineCommentTerminatorLineInsideBlockCommentSliceViolation {
	int x = // c // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
			0 /* a
			b // e */; // d
}
// === end ===

// === case: wrapped_multiline_block_then_line_comment ===
class InputExplicitInitWrappedMultilineBlockThenLineCommentSliceViolation {
	int x = /* a // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
			b */ // c
			0;
}
// === end ===

// === case: wrapped_semicolon_line_trailing_comment ===
class InputExplicitInitWrappedSemicolonLineTrailingCommentSliceViolation {
	int x = 0 // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
			; // d
}
// === end ===

// === case: wrapped_trailing_block_comment_after_semicolon ===
class InputExplicitInitWrappedTrailingBlockCommentAfterSemicolonSliceViolation {
	int x = // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
			0; /* d */
}
// === end ===

// === case: wrapped_trailing_line_comment_after_semicolon ===
class InputExplicitInitWrappedTrailingLineCommentAfterSemicolonSliceViolation {
	int x = // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
			0; // d
}
// === end ===

// === case: wrapped_two_line_comments ===
class InputExplicitInitWrappedTwoLineCommentsSliceViolation {
	int x = // a // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
			0 // b
			;
}
// === end ===

// === case: wrapped_type_before_name ===
class InputExplicitInitWrappedTypeBeforeNameSliceViolation {
	int
			x = 0; // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
}
// === end ===

// === case: wrapped_type_before_name_and_after_eq ===
class InputExplicitInitWrappedTypeBeforeNameAndAfterEqSliceViolation {
	int
			x = // violation: Variable 'x' explicitly initialized to '0' (default value for its type).
			0;
}
// === end ===