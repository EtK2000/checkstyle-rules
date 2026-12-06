package com.etk2000.checkstyle.inputs.explicitinitialization;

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
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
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
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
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
// skip-reason: cannot remove the initializer: code that runs before it can write the field, so the initializer resets that value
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