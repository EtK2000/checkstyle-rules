package com.etk2000.checkstyle.inputs.redundantarraycreation;

// === case: type_shadowing_beside_a_type_not_named_string ===
class InputRedundantArrayCreationTypeShadowingBesideATypeNotNamedStringSliceViolation {
	static class Joiner {
	}

	Object m() {
		return String.join(",", new CharSequence[] {"a", "b"}); // violation: Remove the redundant array creation for the varargs parameter of 'join'.
	}
}
// === end ===

// === case: type_shadowing_class_named_receiver_beside_a_static_on_demand_import_of_an_unloadable_class ===
// imports: static com.nonexistent.Helpers.*
class InputRedundantArrayCreationTypeShadowingClassNamedReceiverBesideAStaticOnDemandImportOfAnUnloadableClassSliceViolation {
	Object m() {
		return String.join(",", new CharSequence[] {"a", "b"}); // violation: Remove the redundant array creation for the varargs parameter of 'join'.
	}
}
// === end ===

// === case: type_shadowing_class_named_receiver_beside_an_outside_supertype_without_a_static_import ===
class InputRedundantArrayCreationTypeShadowingClassNamedReceiverBesideAnOutsideSupertypeWithoutAStaticImportSliceViolation implements Cloneable {
	Object m() {
		return String.format("%s", new Object[] {"x"}); // violation: Remove the redundant array creation for the varargs parameter of 'format'.
	}
}
// === end ===

// === case: type_shadowing_constructor_beside_a_type_not_named_process_builder ===
class InputRedundantArrayCreationTypeShadowingConstructorBesideATypeNotNamedProcessBuilderSliceViolation {
	static class Launcher {
	}

	Object m() {
		return new ProcessBuilder(new String[] {"cmd", "arg"}); // violation: Remove the redundant array creation for the varargs parameter of 'ProcessBuilder'.
	}
}
// === end ===

// === case: type_shadowing_constructor_in_a_class_with_an_unreadable_supertype ===
// imports: com.nonexistent.Base
class InputRedundantArrayCreationTypeShadowingConstructorInAClassWithAnUnreadableSupertypeSliceViolation extends Base {
	Object m() {
		return new ProcessBuilder(new String[] {"cmd", "arg"}); // violation: Remove the redundant array creation for the varargs parameter of 'ProcessBuilder'.
	}
}
// === end ===

// === case: type_shadowing_constructor_local_process_builder_class_declared_after_the_call ===
class InputRedundantArrayCreationTypeShadowingConstructorLocalProcessBuilderClassDeclaredAfterTheCallSliceViolation {
	Object m() {
		final var builder = new ProcessBuilder(new String[] {"cmd", "arg"}); // violation: Remove the redundant array creation for the varargs parameter of 'ProcessBuilder'.
		class ProcessBuilder {
		}

		return builder;
	}
}
// === end ===

// === case: type_shadowing_constructor_not_reported_classpath_supertype_declares_the_member ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathJdkNamedMembers.ProcessBuilderHolder
class InputRedundantArrayCreationTypeShadowingConstructorNotReportedClasspathSupertypeDeclaresTheMemberSliceViolation extends ProcessBuilderHolder {
	Object m() {
		return new ProcessBuilder(new String[] {"cmd", "arg"});
	}
}
// === end ===

// === case: type_shadowing_constructor_not_reported_local_process_builder_class ===
class InputRedundantArrayCreationTypeShadowingConstructorNotReportedLocalProcessBuilderClassSliceViolation {
	Object m() {
		class ProcessBuilder {
			ProcessBuilder(String[] command) {
			}
		}

		return new ProcessBuilder(new String[] {"cmd", "arg"});
	}
}
// === end ===

// === case: type_shadowing_constructor_not_reported_nested_process_builder_class ===
class InputRedundantArrayCreationTypeShadowingConstructorNotReportedNestedProcessBuilderClassSliceViolation {
	static class ProcessBuilder {
		ProcessBuilder(String[] command) {
		}
	}

	Object m() {
		return new ProcessBuilder(new String[] {"cmd", "arg"});
	}
}
// === end ===

// === case: type_shadowing_constructor_process_builder_declared_in_a_sibling_class ===
class InputRedundantArrayCreationTypeShadowingConstructorProcessBuilderDeclaredInASiblingClassSliceViolation {
	static class Holder {
		Object m() {
			return new ProcessBuilder(new String[] {"cmd", "arg"}); // violation: Remove the redundant array creation for the varargs parameter of 'ProcessBuilder'.
		}
	}

	static class Other {
		static class ProcessBuilder {
		}
	}
}
// === end ===

// === case: type_shadowing_in_a_class_with_a_readable_supertype_without_the_member ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathPlainField
class InputRedundantArrayCreationTypeShadowingInAClassWithAReadableSupertypeWithoutTheMemberSliceViolation extends ClasspathPlainField {
	Object m() {
		return String.join(",", new CharSequence[] {"a", "b"}); // violation: Remove the redundant array creation for the varargs parameter of 'join'.
	}
}
// === end ===

// === case: type_shadowing_in_a_class_with_an_unreadable_supertype ===
// imports: com.nonexistent.Base
class InputRedundantArrayCreationTypeShadowingInAClassWithAnUnreadableSupertypeSliceViolation extends Base {
	Object m() {
		return String.join(",", new CharSequence[] {"a", "b"}); // violation: Remove the redundant array creation for the varargs parameter of 'join'.
	}
}
// === end ===

// === case: type_shadowing_in_a_nested_class_of_a_class_with_an_unreadable_supertype ===
// imports: com.nonexistent.Base
class InputRedundantArrayCreationTypeShadowingInANestedClassOfAClassWithAnUnreadableSupertypeSliceViolation extends Base {
	static class Inner {
		Object m() {
			return String.join(",", new CharSequence[] {"a", "b"}); // violation: Remove the redundant array creation for the varargs parameter of 'join'.
		}
	}
}
// === end ===

// === case: type_shadowing_in_an_anonymous_class_inside_a_class_with_an_unreadable_supertype ===
// imports: com.nonexistent.Base
class InputRedundantArrayCreationTypeShadowingInAnAnonymousClassInsideAClassWithAnUnreadableSupertypeSliceViolation extends Base {
	final Object helper = new Object() {
		Object m() {
			return String.join(",", new CharSequence[] {"a", "b"}); // violation: Remove the redundant array creation for the varargs parameter of 'join'.
		}
	};
}
// === end ===

// === case: type_shadowing_not_reported_inherited_field_typed_in_an_outer_class_declaring_process_builder ===
// imports: com.etk2000.checkstyle.inputs.redundantarraycreation.InputRedundantArrayCreationTypeShadowingNotReportedInheritedFieldTypedInAnOuterClassDeclaringProcessBuilderSliceViolation.Outer.BuilderOwner
class InputRedundantArrayCreationTypeShadowingNotReportedInheritedFieldTypedInAnOuterClassDeclaringProcessBuilderSliceViolation {
	static class Outer {
		static class BuilderOwner {
			final ProcessBuilder builder = new ProcessBuilder();
		}

		static class ProcessBuilder {
			ProcessBuilder command(String[] parts) {
				return this;
			}
		}
	}

	static class Sub extends BuilderOwner {
		Object m() {
			return builder.command(new String[] {"a", "b"});
		}
	}
}
// === end ===

// === case: type_shadowing_not_reported_nested_string_class ===
class InputRedundantArrayCreationTypeShadowingNotReportedNestedStringClassSliceViolation {
	static class String {
		static CharSequence join(CharSequence delimiter, CharSequence[] parts) {
			return delimiter;
		}
	}

	Object m() {
		return String.join(",", new CharSequence[] {"a", "b"});
	}
}
// === end ===

// === case: type_shadowing_not_reported_parameterized_inner_supertype_declares_string ===
class InputRedundantArrayCreationTypeShadowingNotReportedParameterizedInnerSupertypeDeclaresStringSliceViolation {
	static class Outer<T> {
		class Inner {
			static class String {
				static CharSequence join(CharSequence delimiter, CharSequence[] parts) {
					return delimiter;
				}
			}
		}
	}

	static class Sub extends Outer<Object>.Inner {
		Sub(Outer<Object> outer) {
			outer.super();
		}

		Object m() {
			return String.join(",", new CharSequence[] {"a", "b"});
		}
	}
}
// === end ===

// === case: type_shadowing_not_reported_record_component_typed_by_a_nested_process_builder ===
record InputRedundantArrayCreationTypeShadowingNotReportedRecordComponentTypedByANestedProcessBuilderSliceViolation(ProcessBuilder builder) {
	static class ProcessBuilder {
		ProcessBuilder command(String[] parts) {
			return this;
		}
	}

	Object m() {
		return builder.command(new String[] {"a", "b"});
	}
}
// === end ===

// === case: type_shadowing_not_reported_single_static_import_of_a_classpath_field_named_objects ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathStaticImportBindings.Objects
// imports: java.util.Objects
class InputRedundantArrayCreationTypeShadowingNotReportedSingleStaticImportOfAClasspathFieldNamedObjectsSliceViolation {
	int m() {
		return Objects.hash(new Object[] {"a", "b"});
	}
}
// === end ===

// === case: type_shadowing_not_reported_single_static_import_of_an_unloadable_class_named_receiver ===
// imports: static com.nonexistent.Constants.String
class InputRedundantArrayCreationTypeShadowingNotReportedSingleStaticImportOfAnUnloadableClassNamedReceiverSliceViolation {
	Object m() {
		return String.join(",", new CharSequence[] {"a", "b"});
	}
}
// === end ===

// === case: type_shadowing_not_reported_static_imported_class_named_constant_with_a_fixed_arity_method_beside_an_outside_supertype ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathClassNamedConstantEnum.String
class InputRedundantArrayCreationTypeShadowingNotReportedStaticImportedClassNamedConstantWithAFixedArityMethodBesideAnOutsideSupertypeSliceViolation implements Cloneable {
	Object m() {
		return String.format("%s", new Object[] {"x"});
	}
}
// === end ===

// === case: type_shadowing_not_reported_static_imported_class_named_constant_with_a_varargs_method_beside_an_outside_supertype ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathClassNamedConstantEnum.String
class InputRedundantArrayCreationTypeShadowingNotReportedStaticImportedClassNamedConstantWithAVarargsMethodBesideAnOutsideSupertypeSliceViolation implements Cloneable {
	Object m() {
		return String.join(",", new CharSequence[] {"a", "b"});
	}
}
// === end ===

// === case: type_shadowing_not_reported_static_on_demand_import_of_a_classpath_class_with_a_field_named_objects ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathStaticImportBindings.*
// imports: java.util.Objects
class InputRedundantArrayCreationTypeShadowingNotReportedStaticOnDemandImportOfAClasspathClassWithAFieldNamedObjectsSliceViolation {
	int m() {
		return Objects.hash(new Object[] {"a", "b"});
	}
}
// === end ===

// === case: type_shadowing_outer_field_read_in_an_inner_class_declaring_process_builder ===
class InputRedundantArrayCreationTypeShadowingOuterFieldReadInAnInnerClassDeclaringProcessBuilderSliceViolation {
	class Inner {
		class ProcessBuilder {
		}

		Object m() {
			return builder.command(new String[] {"a", "b"}); // violation: Remove the redundant array creation for the varargs parameter of 'command'.
		}
	}

	final ProcessBuilder builder = new ProcessBuilder();
}
// === end ===

// === case: type_shadowing_parameterized_inner_supertype_beside_a_type_not_named_string ===
class InputRedundantArrayCreationTypeShadowingParameterizedInnerSupertypeBesideATypeNotNamedStringSliceViolation {
	static class Outer<T> {
		class Inner {
			static class Joiner {
			}
		}
	}

	static class Sub extends Outer<Object>.Inner {
		Sub(Outer<Object> outer) {
			outer.super();
		}

		Object m() {
			return String.join(",", new CharSequence[] {"a", "b"}); // violation: Remove the redundant array creation for the varargs parameter of 'join'.
		}
	}
}
// === end ===

// === case: type_shadowing_record_component_beside_a_type_not_named_process_builder ===
record InputRedundantArrayCreationTypeShadowingRecordComponentBesideATypeNotNamedProcessBuilderSliceViolation(ProcessBuilder builder) {
	static class Launcher {
	}

	Object m() {
		return builder.command(new String[] {"a", "b"}); // violation: Remove the redundant array creation for the varargs parameter of 'command'.
	}
}
// === end ===

// === case: type_shadowing_single_static_import_of_a_classpath_method_named_paths ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathStaticImportBindings.Paths
// imports: java.nio.file.Paths
class InputRedundantArrayCreationTypeShadowingSingleStaticImportOfAClasspathMethodNamedPathsSliceViolation {
	Object m() {
		System.out.println(Paths());

		return Paths.get("a", new String[] {"b", "c"}); // violation: Remove the redundant array creation for the varargs parameter of 'get'.
	}
}
// === end ===

// === case: type_shadowing_static_imported_class_named_constant_without_an_outside_supertype ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathClassNamedConstantEnum.String
class InputRedundantArrayCreationTypeShadowingStaticImportedClassNamedConstantWithoutAnOutsideSupertypeSliceViolation {
	Object m() {
		return String.join(",", new CharSequence[] {"a", "b"}); // violation: Remove the redundant array creation for the varargs parameter of 'join'.
	}
}
// === end ===

// === case: type_shadowing_static_on_demand_import_of_a_class_without_a_field_named_objects ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathPrivateCollectorsField.*
// imports: java.util.Objects
class InputRedundantArrayCreationTypeShadowingStaticOnDemandImportOfAClassWithoutAFieldNamedObjectsSliceViolation {
	int m() {
		return Objects.hash(new Object[] {"a", "b"}); // violation: Remove the redundant array creation for the varargs parameter of 'hash'.
	}
}
// === end ===

// === case: type_shadowing_string_declared_in_a_sibling_class ===
class InputRedundantArrayCreationTypeShadowingStringDeclaredInASiblingClassSliceViolation {
	static class Holder {
		Object m() {
			return String.join(",", new CharSequence[] {"a", "b"}); // violation: Remove the redundant array creation for the varargs parameter of 'join'.
		}
	}

	static class Other {
		static class String {
		}
	}
}
// === end ===

// === case: type_shadowing_this_field_read_after_a_local_process_builder_class ===
class InputRedundantArrayCreationTypeShadowingThisFieldReadAfterALocalProcessBuilderClassSliceViolation {
	final ProcessBuilder builder = new ProcessBuilder();

	Object m(Object builder) {
		class ProcessBuilder {
		}

		return this.builder.command(new String[] {"a", "b"}); // violation: Remove the redundant array creation for the varargs parameter of 'command'.
	}
}
// === end ===

// === case: type_witness_on_owner_call ===
// imports: java.util.Collections
// imports: java.util.List
@SuppressWarnings("unused")
class InputRedundantArrayCreationTypeWitnessOnOwnerCallSliceViolation {
	void m(List<String> list) {
		Collections.<String>addAll(list, new String[]{"a"}); // violation: Remove the redundant array creation for the varargs parameter of 'addAll'.
	}
}
// === end ===