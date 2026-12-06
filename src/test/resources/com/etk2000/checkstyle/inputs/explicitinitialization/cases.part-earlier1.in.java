package com.etk2000.checkstyle.inputs.explicitinitialization;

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

// === case: earlier_compound_concat_literal_no_to_string ===
class InputExplicitInitEarlierCompoundConcatLiteralNoToStringSliceViolation {
	private String text = "", label = text += "y";
	private String value = null; // violation: Variable 'value' explicitly initialized to 'null' (default value for its type).

	@Override
	public String toString() {
		value = "z";
		return "x";
	}
}
// === end ===

// === case: earlier_compound_concat_this_to_string_writes ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitEarlierCompoundConcatThisToStringWritesSliceViolation {
	private String text = "", label = text += this;
	private String value = null; // violation: Variable 'value' explicitly initialized to 'null' (default value for its type).

	@Override
	public String toString() {
		value = "z";
		return "x";
	}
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

// === case: earlier_literal_free_concat_this_to_string_writes ===
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
class InputExplicitInitEarlierLiteralFreeConcatThisToStringWritesSliceViolation {
	private static final String PREFIX = "a";

	private final String label = PREFIX + this;
	private int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	@Override
	public String toString() {
		count = 5;
		return "x";
	}
}
// === end ===

// === case: earlier_literal_only_addition_no_to_string ===
class InputExplicitInitEarlierLiteralOnlyAdditionNoToStringSliceViolation {
	private final int alpha = 1 + 2;
	private int count = 0; // violation: Variable 'count' explicitly initialized to '0' (default value for its type).

	@Override
	public String toString() {
		count = 5;
		return "x";
	}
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