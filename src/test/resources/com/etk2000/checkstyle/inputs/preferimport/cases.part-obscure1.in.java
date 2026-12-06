package com.etk2000.checkstyle.inputs.preferimport;

// === case: obscure_boundary_annotation_of_other_local ===
class InputPreferImportObscureBoundaryAnnotationOfOtherLocalSliceViolation {
	@interface Cap {
		int value();
	}

	void m() {
		@Cap(java.lang.Integer.MAX_VALUE) // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
		final Object other = null;
		final Object Integer = null;
		System.out.println(other);
		System.out.println(Integer);
	}
}
// === end ===

// === case: obscure_boundary_anonymous_field_outside_body ===
class InputPreferImportObscureBoundaryAnonymousFieldOutsideBodySliceViolation {
	int max() {
		final var anon = new Object() {
			Object Integer;
		};
		System.out.println(anon);
		return java.lang.Integer.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
	}
}
// === end ===

// === case: obscure_boundary_arrow_case_block_local_other_case ===
class InputPreferImportObscureBoundaryArrowCaseBlockLocalOtherCaseSliceViolation {
	void m(int k) {
		switch (k) {
			case 1 -> {
				final Object Integer = null;
				System.out.println(Integer);
			}
			default -> System.out.println(java.lang.Integer.MAX_VALUE); // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
		}
	}
}
// === end ===

// === case: obscure_boundary_case_group_local_in_nested_block ===
class InputPreferImportObscureBoundaryCaseGroupLocalInNestedBlockSliceViolation {
	int max(int k) {
		switch (k) {
			case 1: {
				final Object Integer = null;
				System.out.println(Integer);
			}
			case 2:
				return java.lang.Integer.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
			default:
				return 0;
		}
	}
}
// === end ===

// === case: obscure_boundary_catch_param_outside_catch ===
class InputPreferImportObscureBoundaryCatchParamOutsideCatchSliceViolation {
	int max() {
		try {
			System.out.println(java.lang.Integer.MIN_VALUE); // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
		}
		catch (RuntimeException Integer) {
			System.out.println(Integer);
		}
		return java.lang.Integer.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
	}
}
// === end ===

// === case: obscure_boundary_class_annotation_own_field ===
class InputPreferImportObscureBoundaryClassAnnotationOwnFieldSliceViolation {
	@interface Cap {
		int value();
	}

	@Cap(java.lang.Integer.MAX_VALUE) // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
	static class Annotated {
		Object Integer;
	}
}
// === end ===

// === case: obscure_boundary_classpath_supertype_shadowed_by_member_type ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathScopeBase
class InputPreferImportObscureBoundaryClasspathSupertypeShadowedByMemberTypeSliceViolation {
	static class ClasspathScopeBase {}

	static class Sub extends ClasspathScopeBase {
		int max() {
			return java.lang.Integer.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
		}
	}
}
// === end ===

// === case: obscure_boundary_classpath_supertype_unresolvable ===
class InputPreferImportObscureBoundaryClasspathSupertypeUnresolvableSliceViolation {
	static class Sub extends MissingSupertype {
		int max() {
			return java.lang.Integer.MAX_VALUE; // violation (warning): Consider an import instead of fully qualified name 'java.lang.Integer'; a class this file cannot read may give the short name another meaning.
		}
	}
}
// === end ===

// === case: obscure_boundary_enum_constant_outside_enum ===
class InputPreferImportObscureBoundaryEnumConstantOutsideEnumSliceViolation {
	enum Kind {
		Integer
	}

	int max() {
		return java.lang.Integer.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
	}
}
// === end ===

// === case: obscure_boundary_field_nested_class_from_outer ===
class InputPreferImportObscureBoundaryFieldNestedClassFromOuterSliceViolation {
	static class Inner {
		Object Integer;
	}

	int max() {
		return java.lang.Integer.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
	}
}
// === end ===

// === case: obscure_boundary_field_non_enclosing_class ===
class InputPreferImportObscureBoundaryFieldNonEnclosingClassSliceViolation {
	static class Other {
		Object Integer;
	}

	static class User {
		int max() {
			return java.lang.Integer.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
		}
	}
}
// === end ===

// === case: obscure_boundary_field_subclass_from_superclass ===
class InputPreferImportObscureBoundaryFieldSubclassFromSuperclassSliceViolation {
	static class Base {
		int max() {
			return java.lang.Integer.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
		}
	}

	static class Sub extends Base {
		Object Integer;
	}
}
// === end ===

// === case: obscure_boundary_for_each_var_after_loop ===
// imports: java.util.List
class InputPreferImportObscureBoundaryForEachVarAfterLoopSliceViolation {
	int max(List<Object> items) {
		for (Object Integer : items)
			System.out.println(Integer);
		return java.lang.Integer.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
	}
}
// === end ===

// === case: obscure_boundary_for_each_var_in_its_own_iterable ===
class InputPreferImportObscureBoundaryForEachVarInItsOwnIterableSliceViolation {
	void forEachIterable() {
		for (Object Integer : new Object[]{java.lang.Integer.MAX_VALUE}) // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
			System.out.println(Integer);
	}
}
// === end ===

// === case: obscure_boundary_for_init_var_after_loop ===
class InputPreferImportObscureBoundaryForInitVarAfterLoopSliceViolation {
	int max() {
		for (var Integer = 0; Integer < 1; ++Integer)
			System.out.println(Integer);
		return java.lang.Integer.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
	}
}
// === end ===

// === case: obscure_boundary_interface_constant_not_implemented ===
class InputPreferImportObscureBoundaryInterfaceConstantNotImplementedSliceViolation {
	interface Constants {
		Object Integer = null;
	}

	int max() {
		return java.lang.Integer.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
	}
}
// === end ===

// === case: obscure_boundary_label_named_like_type ===
class InputPreferImportObscureBoundaryLabelNamedLikeTypeSliceViolation {
	void m() {
		Integer:
		for (var i = 0; i < java.lang.Integer.MAX_VALUE; ++i) // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
			break Integer;
	}
}
// === end ===

// === case: obscure_boundary_local_declared_after_use ===
class InputPreferImportObscureBoundaryLocalDeclaredAfterUseSliceViolation {
	void m() {
		System.out.println(java.lang.Integer.MAX_VALUE); // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
		final Object Integer = null;
		System.out.println(Integer);
	}
}
// === end ===

// === case: obscure_boundary_local_multi_declarator_binder_after ===
class InputPreferImportObscureBoundaryLocalMultiDeclaratorBinderAfterSliceViolation {
	int max() {
		final int max = java.lang.Integer.MAX_VALUE, Integer = 0; // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
		return max + Integer;
	}
}
// === end ===

// === case: obscure_boundary_local_sibling_block ===
class InputPreferImportObscureBoundaryLocalSiblingBlockSliceViolation {
	int max(boolean flag) {
		if (flag) {
			final Object Integer = null;
			System.out.println(Integer);
		}
		return java.lang.Integer.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
	}
}
// === end ===

// === case: obscure_boundary_lowercase_name ===
// imports: java.nio.charset.Charset
class InputPreferImportObscureBoundaryLowercaseNameSliceViolation {
	Object m() {
		final Object charset = null;
		System.out.println(charset);
		return java.nio.charset.Charset.defaultCharset(); // violation: Use an import instead of fully qualified name 'java.nio.charset.Charset'.
	}
}
// === end ===

// === case: obscure_boundary_method_named_like_type ===
class InputPreferImportObscureBoundaryMethodNamedLikeTypeSliceViolation {
	int Integer() {
		return 0;
	}

	int max() {
		return java.lang.Integer.MAX_VALUE + Integer(); // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
	}
}
// === end ===

// === case: obscure_boundary_non_leading_segment_name ===
// imports: java.util.Map.Entry
class InputPreferImportObscureBoundaryNonLeadingSegmentNameSliceViolation {
	Object entry(Object Map) {
		return java.util.Map.Entry.comparingByKey(); // violation: Use an import instead of fully qualified name 'java.util.Map.Entry'.
	}

	int field(Object MAX_VALUE) {
		return java.lang.Integer.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
	}

	int lang(Object lang) {
		return java.lang.Integer.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
	}

	void out(Object out) {
		java.lang.System.out.println(out); // violation: Use an import instead of fully qualified name 'java.lang.System'.
	}
}
// === end ===

// === case: obscure_boundary_param_other_method ===
class InputPreferImportObscureBoundaryParamOtherMethodSliceViolation {
	void holder(Object Integer) {
		System.out.println(Integer);
	}

	int user() {
		return java.lang.Integer.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
	}
}
// === end ===

// === case: obscure_boundary_pattern_other_member ===
class InputPreferImportObscureBoundaryPatternOtherMemberSliceViolation {
	boolean matches = new Object() instanceof String Integer && Integer.isEmpty();

	int matcher(Object o) {
		if (o instanceof String Integer)
			System.out.println(Integer);
		return 0;
	}

	int max() {
		return java.lang.Integer.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
	}
}
// === end ===

// === case: obscure_boundary_record_component_other_record ===
class InputPreferImportObscureBoundaryRecordComponentOtherRecordSliceViolation {
	record Box(Object Integer) {}

	int max() {
		return java.lang.Integer.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
	}
}
// === end ===

// === case: obscure_boundary_resource_var_in_catch_and_finally ===
// imports: java.io.StringReader
class InputPreferImportObscureBoundaryResourceVarInCatchAndFinallySliceViolation {
	void m() {
		try (var Integer = new StringReader("")) {
			System.out.println(Integer);
		}
		catch (RuntimeException e) {
			System.out.println(java.lang.Integer.MIN_VALUE); // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
		}
		finally {
			System.out.println(java.lang.Integer.MAX_VALUE); // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
		}
	}
}
// === end ===

// === case: obscure_boundary_sibling_lambda_param ===
// imports: java.util.function.IntSupplier
// imports: java.util.function.IntUnaryOperator
class InputPreferImportObscureBoundarySiblingLambdaParamSliceViolation {
	void m() {
		final IntUnaryOperator first = Integer -> Integer;
		final IntSupplier second = () -> java.lang.Integer.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
		System.out.println(first.applyAsInt(second.getAsInt()));
	}
}
// === end ===

// === case: obscure_boundary_static_import_on_demand ===
// imports: static java.lang.Math.*
class InputPreferImportObscureBoundaryStaticImportOnDemandSliceViolation {
	int max() {
		return java.lang.Integer.MAX_VALUE - abs(1); // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
	}
}
// === end ===

// === case: obscure_boundary_static_import_on_demand_unresolvable ===
// imports: static com.unknown.Missing.*
class InputPreferImportObscureBoundaryStaticImportOnDemandUnresolvableSliceViolation {
	int max() {
		return java.lang.Integer.MAX_VALUE; // violation (warning): Consider an import instead of fully qualified name 'java.lang.Integer'; a class this file cannot read may give the short name another meaning.
	}
}
// === end ===

// === case: obscure_boundary_static_import_other_member ===
// imports: java.nio.charset.Charset
// imports: static java.nio.charset.Charset.defaultCharset
class InputPreferImportObscureBoundaryStaticImportOtherMemberSliceViolation {
	Object m() {
		return java.nio.charset.Charset.defaultCharset(); // violation: Use an import instead of fully qualified name 'java.nio.charset.Charset'.
	}
}
// === end ===

// === case: obscure_boundary_type_parameter_is_not_variable ===
// skip-reason: cannot shorten the name: the short name is shadowed by a type declaration or type parameter in this file
class InputPreferImportObscureBoundaryTypeParameterIsNotVariableSliceViolation {
	<Integer> int max() {
		return java.lang.Integer.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
	}
}
// === end ===

// === case: obscure_class_literal_annotation_arg_still_reported ===
class InputPreferImportObscureClassLiteralAnnotationArgStillReportedSliceViolation {
	@interface Type {
		Class<?> value();
	}

	Object String;

	@Type(java.lang.String.class) // violation: Use an import instead of fully qualified name 'java.lang.String'.
	void m() {}
}
// === end ===

// === case: obscure_class_literal_still_reported ===
// imports: java.nio.charset.Charset
class InputPreferImportObscureClassLiteralStillReportedSliceViolation {
	Object name(Object Charset) {
		return java.nio.charset.Charset.class.getName(); // violation: Use an import instead of fully qualified name 'java.nio.charset.Charset'.
	}

	Class<?> type(Object Charset) {
		return java.nio.charset.Charset.class; // violation: Use an import instead of fully qualified name 'java.nio.charset.Charset'.
	}
}
// === end ===

// === case: obscure_classpath_cyclic_hierarchy_terminates ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathScopeConstants
class InputPreferImportObscureClasspathCyclicHierarchyTerminatesSliceViolation {
	static class CycleA extends CycleB implements ClasspathScopeConstants {}

	static class CycleB extends CycleA {
		int max() {
			return java.lang.Integer.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
		}

		String separator() {
			return java.lang.System.lineSeparator();
		}
	}
}
// === end ===

// === case: obscure_classpath_interface_constant ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathScopeConstants
class InputPreferImportObscureClasspathInterfaceConstantSliceViolation {
	interface Extending extends ClasspathScopeConstants {
		default String separator() {
			return java.lang.System.lineSeparator();
		}
	}

	static class Implementor implements ClasspathScopeConstants {
		String separator() {
			return java.lang.System.lineSeparator();
		}
	}

	enum Kind implements ClasspathScopeConstants {
		WithBody {
			@Override
			String separator() {
				return java.lang.System.lineSeparator();
			}
		};

		abstract String separator();

		String twice() {
			return java.lang.System.lineSeparator() + separator();
		}
	}

	record Implementing() implements ClasspathScopeConstants {
		String separator() {
			return java.lang.System.lineSeparator();
		}
	}

	String unobscured() {
		return java.lang.System.lineSeparator(); // violation: Use an import instead of fully qualified name 'java.lang.System'.
	}
}
// === end ===

// === case: obscure_classpath_nested_supertype ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathScopeOuter.Inner
class InputPreferImportObscureClasspathNestedSupertypeSliceViolation {
	static class FullyQualified extends com.etk2000.checkstyle.testhelpers.ClasspathScopeOuter.Inner { // violation: Use an import instead of fully qualified name 'com.etk2000.checkstyle.testhelpers.ClasspathScopeOuter.Inner'.
		Thread current() {
			return java.lang.Thread.currentThread();
		}
	}

	static class Imported extends Inner {
		Thread current() {
			return java.lang.Thread.currentThread();
		}
	}

	Thread unobscured() {
		return java.lang.Thread.currentThread(); // violation: Use an import instead of fully qualified name 'java.lang.Thread'.
	}
}
// === end ===

// === case: obscure_classpath_nested_supertype_through_outer ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathScopeOuter
class InputPreferImportObscureClasspathNestedSupertypeThroughOuterSliceViolation {
	static class ThroughOuter extends ClasspathScopeOuter.Inner { // violation (warning): Consider importing the nested type 'Inner' instead of qualifying it through 'ClasspathScopeOuter'.
		Thread current() {
			return java.lang.Thread.currentThread();
		}
	}
}
// === end ===

// === case: obscure_classpath_supertype_dotted_same_file_head ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathScopeOuter
class InputPreferImportObscureClasspathSupertypeDottedSameFileHeadSliceViolation {
	static class Holder extends ClasspathScopeOuter {}

	static class ThroughHolder extends Holder.Inner { // violation (warning): Consider importing the nested type 'Inner' instead of qualifying it through 'Holder'.
		Thread current() {
			return java.lang.Thread.currentThread();
		}
	}

	static class ThroughUnreadable extends Unreadable.Inner { // violation (warning): Consider importing the nested type 'Inner' instead of qualifying it through 'Unreadable'.
		Thread current() {
			return java.lang.Thread.currentThread(); // violation (warning): Consider an import instead of fully qualified name 'java.lang.Thread'; a class this file cannot read may give the short name another meaning.
		}
	}

	static class Unreadable extends MissingSupertype {}
}
// === end ===

// === case: obscure_classpath_supertype_expression_kinds ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathScopeBase
// imports: java.util.function.IntUnaryOperator
class InputPreferImportObscureClasspathSupertypeExpressionKindsSliceViolation {
	@interface Cap {
		int value();
	}

	@Cap(java.lang.Integer.MAX_VALUE) // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
	static class Sub extends ClasspathScopeBase {
		@Cap(java.lang.Integer.MAX_VALUE)
		void annotationArgument() {}

		Class<?> classLiteral() {
			return java.lang.Integer.class; // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
		}

		IntUnaryOperator methodRef() {
			return java.lang.Integer::reverse;
		}

		int staticCall() {
			return java.lang.Integer.signum(1);
		}

		int staticField() {
			return java.lang.Integer.MAX_VALUE;
		}
	}
}
// === end ===

// === case: obscure_classpath_supertype_frames ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathScopeBase
// imports: com.etk2000.checkstyle.testhelpers.ClasspathScopeGenericBase
// imports: java.util.function.IntSupplier
class InputPreferImportObscureClasspathSupertypeFramesSliceViolation {
	static class Outer {
		static class InnerSub extends ClasspathScopeBase {}

		int unobscured() {
			return java.lang.Integer.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
		}
	}

	static class Sub extends ClasspathScopeBase {
		@interface Limit {
			int max() default java.lang.Integer.MAX_VALUE;
		}

		class Inner {
			int max() {
				return java.lang.Integer.MAX_VALUE;
			}
		}

		static class Nested {
			int max() {
				return java.lang.Integer.MAX_VALUE;
			}
		}

		Object anonymousOfUnrelatedType() {
			return new Object() {
				@Override
				public int hashCode() {
					return java.lang.Integer.MAX_VALUE;
				}
			};
		}

		int lambda() {
			final IntSupplier max = () -> java.lang.Integer.MAX_VALUE;
			return max.getAsInt();
		}

		Object localClass() {
			class Local {
				int max() {
					return java.lang.Integer.MAX_VALUE;
				}
			}

			return new Local();
		}
	}

	Object anonymousDiamond() {
		return new ClasspathScopeGenericBase<>() {
			@Override
			public String toString() {
				return java.lang.String.valueOf(2);
			}
		};
	}

	Object anonymousGeneric() {
		return new ClasspathScopeGenericBase<String>() {
			@Override
			public String toString() {
				return java.lang.String.valueOf(1);
			}
		};
	}

	Object anonymousRaw() {
		return new ClasspathScopeBase() {
			@Override
			public int hashCode() {
				return java.lang.Integer.MAX_VALUE;
			}
		};
	}

	Object[] outsideAnonymousBody() {
		return new Object[]{java.lang.Integer.MAX_VALUE, new ClasspathScopeBase() {}}; // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
	}
}
// === end ===

// === case: obscure_classpath_supertype_inherited_member_type ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathScopeOuter
class InputPreferImportObscureClasspathSupertypeInheritedMemberTypeSliceViolation {
	static class Outer extends ClasspathScopeOuter {
		static class OwnMember extends Inner {
			static class Inner {}

			Thread current() {
				return java.lang.Thread.currentThread();
			}
		}

		static class Sub extends Inner {
			Thread current() {
				return java.lang.Thread.currentThread();
			}
		}

		Object anonymous() {
			return new Inner() {
				Thread current() {
					return java.lang.Thread.currentThread();
				}
			};
		}

		Thread outerOwn() {
			return java.lang.Thread.currentThread(); // violation: Use an import instead of fully qualified name 'java.lang.Thread'.
		}
	}

	static class Shadowed extends ClasspathScopeOuter {
		static class Inner {}

		static class Sub extends Inner {
			Thread current() {
				return java.lang.Thread.currentThread(); // violation: Use an import instead of fully qualified name 'java.lang.Thread'.
			}
		}
	}
}
// === end ===