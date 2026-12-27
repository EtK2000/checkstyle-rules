package com.etk2000.checkstyle.inputs.preferstaticimport;

// === case: objects_is_null_two_uses ===
// imports: java.util.Objects
class InputPreferStaticImportObjectsIsNullTwoUsesSliceViolation {
	void isNullChecks(Object a, Object b) {
		final var nullA = Objects.isNull(a); // violation [javaRelease>=8][minSdk>=24]: Replace 'Objects.isNull' with a static import of 'isNull'.
		final var nullB = Objects.isNull(b); // violation [javaRelease>=8][minSdk>=24]: Replace 'Objects.isNull' with a static import of 'isNull'.
		System.out.println(nullA || nullB);
	}
}
// === end ===

// === case: objects_is_null_two_uses_beside_an_enum_constant_named_objects ===
// imports: java.util.Objects
class InputPreferStaticImportObjectsIsNullTwoUsesBesideAnEnumConstantNamedObjectsSliceViolation {
	enum Mode {
		Objects
	}

	void isNullChecks(Object a, Object b) {
		final var nullA = Objects.isNull(a); // violation [javaRelease>=8][minSdk>=24]: Replace 'Objects.isNull' with a static import of 'isNull'.
		final var nullB = Objects.isNull(b); // violation [javaRelease>=8][minSdk>=24]: Replace 'Objects.isNull' with a static import of 'isNull'.
		System.out.println(nullA || nullB);
	}
}
// === end ===

// === case: objects_is_null_two_uses_classpath_parameterized_inner_supertype ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathGenericOuter
// imports: java.util.Objects
class InputPreferStaticImportObjectsIsNullTwoUsesClasspathParameterizedInnerSupertypeSliceViolation extends ClasspathGenericOuter<Object>.Inner {
	InputPreferStaticImportObjectsIsNullTwoUsesClasspathParameterizedInnerSupertypeSliceViolation(ClasspathGenericOuter<Object> outer) {
		outer.super();
	}

	void isNullChecks(Object a, Object b) {
		final var nullA = Objects.isNull(a); // violation [javaRelease>=8][minSdk>=24]: Replace 'Objects.isNull' with a static import of 'isNull'.
		final var nullB = Objects.isNull(b); // violation [javaRelease>=8][minSdk>=24]: Replace 'Objects.isNull' with a static import of 'isNull'.
		System.out.println(nullA || nullB);
	}
}
// === end ===

// === case: objects_is_null_two_uses_in_a_class_implementing_a_classpath_interface_with_a_static_is_null ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathIsNullInterfaceStatic
// imports: java.util.Objects
class InputPreferStaticImportObjectsIsNullTwoUsesInAClassImplementingAClasspathInterfaceWithAStaticIsNullSliceViolation implements ClasspathIsNullInterfaceStatic {
	void isNullChecks(Object a, Object b) {
		final var nullA = Objects.isNull(a); // violation [javaRelease>=8][minSdk>=24]: Replace 'Objects.isNull' with a static import of 'isNull'.
		final var nullB = Objects.isNull(b); // violation [javaRelease>=8][minSdk>=24]: Replace 'Objects.isNull' with a static import of 'isNull'.
		System.out.println(nullA || nullB);
	}
}
// === end ===

// === case: objects_is_null_two_uses_in_a_class_with_a_readable_supertype_without_the_member ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathPlainField
// imports: java.util.Objects
class InputPreferStaticImportObjectsIsNullTwoUsesInAClassWithAReadableSupertypeWithoutTheMemberSliceViolation extends ClasspathPlainField {
	void isNullChecks(Object a, Object b) {
		final var nullA = Objects.isNull(a); // violation [javaRelease>=8][minSdk>=24]: Replace 'Objects.isNull' with a static import of 'isNull'.
		final var nullB = Objects.isNull(b); // violation [javaRelease>=8][minSdk>=24]: Replace 'Objects.isNull' with a static import of 'isNull'.
		System.out.println(nullA || nullB);
	}
}
// === end ===

// === case: objects_is_null_two_uses_local_objects_class_declared_after_the_calls ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathStaticIsNull
// imports: java.util.Objects
class InputPreferStaticImportObjectsIsNullTwoUsesLocalObjectsClassDeclaredAfterTheCallsSliceViolation {
	void isNullChecks(Object a, Object b) {
		final var nullA = Objects.isNull(a); // violation [javaRelease>=8][minSdk>=24]: Replace 'Objects.isNull' with a static import of 'isNull'.
		final var nullB = Objects.isNull(b); // violation [javaRelease>=8][minSdk>=24]: Replace 'Objects.isNull' with a static import of 'isNull'.
		System.out.println(nullA || nullB);

		class Objects extends ClasspathStaticIsNull {
		}

		System.out.println(new Objects());
	}
}
// === end ===

// === case: objects_is_null_two_uses_local_objects_class_in_another_method ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathStaticIsNull
// imports: java.util.Objects
class InputPreferStaticImportObjectsIsNullTwoUsesLocalObjectsClassInAnotherMethodSliceViolation {
	void declares() {
		class Objects extends ClasspathStaticIsNull {
		}

		System.out.println(new Objects());
	}

	void isNullChecks(Object a, Object b) {
		final var nullA = Objects.isNull(a); // violation [javaRelease>=8][minSdk>=24]: Replace 'Objects.isNull' with a static import of 'isNull'.
		final var nullB = Objects.isNull(b); // violation [javaRelease>=8][minSdk>=24]: Replace 'Objects.isNull' with a static import of 'isNull'.
		System.out.println(nullA || nullB);
	}
}
// === end ===

// === case: objects_is_null_two_uses_not_reported_classpath_supertype_declares_the_member ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathJdkNamedMembers.ObjectsHolder
// imports: java.util.Objects
class InputPreferStaticImportObjectsIsNullTwoUsesNotReportedClasspathSupertypeDeclaresTheMemberSliceViolation extends ObjectsHolder {
	void isNullChecks(Object a, Object b) {
		final var nullA = Objects.isNull(a);
		final var nullB = Objects.isNull(b);
		System.out.println(nullA || nullB);
	}
}
// === end ===

// === case: objects_is_null_two_uses_not_reported_in_a_class_implementing_a_classpath_interface_with_a_default_is_null ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathIsNullDefault
// imports: java.util.Objects
class InputPreferStaticImportObjectsIsNullTwoUsesNotReportedInAClassImplementingAClasspathInterfaceWithADefaultIsNullSliceViolation implements ClasspathIsNullDefault {
	void isNullChecks(Object a, Object b) {
		final var nullA = Objects.isNull(a);
		final var nullB = Objects.isNull(b);
		System.out.println(nullA || nullB);
	}
}
// === end ===

// === case: objects_is_null_two_uses_not_reported_in_a_class_with_an_unreadable_supertype ===
// imports: com.nonexistent.Base
// imports: java.util.Objects
class InputPreferStaticImportObjectsIsNullTwoUsesNotReportedInAClassWithAnUnreadableSupertypeSliceViolation extends Base {
	void isNullChecks(Object a, Object b) {
		final var nullA = Objects.isNull(a);
		final var nullB = Objects.isNull(b);
		System.out.println(nullA || nullB);
	}
}
// === end ===

// === case: objects_is_null_two_uses_not_reported_in_a_nested_class_of_a_class_with_an_unreadable_supertype ===
// imports: com.nonexistent.Base
// imports: java.util.Objects
class InputPreferStaticImportObjectsIsNullTwoUsesNotReportedInANestedClassOfAClassWithAnUnreadableSupertypeSliceViolation extends Base {
	static class Inner {
		void isNullChecks(Object a, Object b) {
			final var nullA = Objects.isNull(a);
			final var nullB = Objects.isNull(b);
			System.out.println(nullA || nullB);
		}
	}
}
// === end ===

// === case: objects_is_null_two_uses_not_reported_in_an_anonymous_class_inside_a_class_with_an_unreadable_supertype ===
// imports: com.nonexistent.Base
// imports: java.util.Objects
class InputPreferStaticImportObjectsIsNullTwoUsesNotReportedInAnAnonymousClassInsideAClassWithAnUnreadableSupertypeSliceViolation extends Base {
	final Object helper = new Object() {
		void isNullChecks(Object a, Object b) {
			final var nullA = Objects.isNull(a);
			final var nullB = Objects.isNull(b);
			System.out.println(nullA || nullB);
		}
	};
}
// === end ===

// === case: objects_is_null_two_uses_not_reported_local_objects_class ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathStaticIsNull
// imports: java.util.Objects
class InputPreferStaticImportObjectsIsNullTwoUsesNotReportedLocalObjectsClassSliceViolation {
	void isNullChecks(Object a, Object b) {
		class Objects extends ClasspathStaticIsNull {
		}

		final var nullA = Objects.isNull(a);
		final var nullB = Objects.isNull(b);
		System.out.println(nullA || nullB);
	}
}
// === end ===

// === case: objects_is_null_two_uses_not_reported_nested_objects_class ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathStaticIsNull
// imports: java.util.Objects
class InputPreferStaticImportObjectsIsNullTwoUsesNotReportedNestedObjectsClassSliceViolation {
	static class Objects extends ClasspathStaticIsNull {
	}

	void isNullChecks(Object a, Object b) {
		final var nullA = Objects.isNull(a);
		final var nullB = Objects.isNull(b);
		System.out.println(nullA || nullB);
	}
}
// === end ===

// === case: objects_is_null_two_uses_objects_declared_in_a_sibling_class ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathStaticIsNull
// imports: java.util.Objects
class InputPreferStaticImportObjectsIsNullTwoUsesObjectsDeclaredInASiblingClassSliceViolation {
	static class Holder {
		void isNullChecks(Object a, Object b) {
			final var nullA = Objects.isNull(a); // violation [javaRelease>=8][minSdk>=24]: Replace 'Objects.isNull' with a static import of 'isNull'.
			final var nullB = Objects.isNull(b); // violation [javaRelease>=8][minSdk>=24]: Replace 'Objects.isNull' with a static import of 'isNull'.
			System.out.println(nullA || nullB);
		}
	}

	static class Other {
		static class Objects extends ClasspathStaticIsNull {
		}
	}
}
// === end ===

// === case: objects_is_null_two_uses_parameterized_inner_supertype_beside_a_type_not_named_objects ===
// imports: java.util.Objects
class InputPreferStaticImportObjectsIsNullTwoUsesParameterizedInnerSupertypeBesideATypeNotNamedObjectsSliceViolation {
	static class Outer<T> {
		class Inner {
			static class Text {
			}
		}
	}

	static class Sub extends Outer<Object>.Inner {
		Sub(Outer<Object> outer) {
			outer.super();
		}

		void isNullChecks(Object a, Object b) {
			final var nullA = Objects.isNull(a); // violation [javaRelease>=8][minSdk>=24]: Replace 'Objects.isNull' with a static import of 'isNull'.
			final var nullB = Objects.isNull(b); // violation [javaRelease>=8][minSdk>=24]: Replace 'Objects.isNull' with a static import of 'isNull'.
			System.out.println(nullA || nullB);
		}
	}
}
// === end ===

// === case: objects_non_null_two_uses ===
// imports: java.util.Objects
class InputPreferStaticImportObjectsNonNullTwoUsesSliceViolation {
	void nonNullChecks(Object a, Object b) {
		final var someA = Objects.nonNull(a); // violation [javaRelease>=8][minSdk>=24]: Replace 'Objects.nonNull' with a static import of 'nonNull'.
		final var someB = Objects.nonNull(b); // violation [javaRelease>=8][minSdk>=24]: Replace 'Objects.nonNull' with a static import of 'nonNull'.
		System.out.println(someA && someB);
	}
}
// === end ===

// === case: objects_require_non_null_else_get_two_uses ===
// imports: java.util.Objects
// imports: java.util.function.Supplier
class InputPreferStaticImportObjectsRequireNonNullElseGetTwoUsesSliceViolation {
	Object requireNonNullElseGetChecks(Object a, Object b, Supplier<Object> fallback) {
		final var x = Objects.requireNonNullElseGet(a, fallback); // violation [javaRelease>=9][minSdk>=30]: Replace 'Objects.requireNonNullElseGet' with a static import of 'requireNonNullElseGet'.
		final var y = Objects.requireNonNullElseGet(b, fallback); // violation [javaRelease>=9][minSdk>=30]: Replace 'Objects.requireNonNullElseGet' with a static import of 'requireNonNullElseGet'.
		return x.toString() + y.toString();
	}
}
// === end ===

// === case: objects_require_non_null_else_two_uses ===
// imports: java.util.Objects
class InputPreferStaticImportObjectsRequireNonNullElseTwoUsesSliceViolation {
	Object requireNonNullElseChecks(Object a, Object b) {
		final var x = Objects.requireNonNullElse(a, "fallback-a"); // violation [javaRelease>=9][minSdk>=30]: Replace 'Objects.requireNonNullElse' with a static import of 'requireNonNullElse'.
		final var y = Objects.requireNonNullElse(b, "fallback-b"); // violation [javaRelease>=9][minSdk>=30]: Replace 'Objects.requireNonNullElse' with a static import of 'requireNonNullElse'.
		return x.toString() + y.toString();
	}
}
// === end ===

// === case: objects_require_non_null_two_uses ===
// imports: java.util.Objects
class InputPreferStaticImportObjectsRequireNonNullTwoUsesSliceViolation {
	void requireNonNullChecks(Object a, Object b) {
		final var x = Objects.requireNonNull(a); // violation [javaRelease>=7][minSdk>=19]: Replace 'Objects.requireNonNull' with a static import of 'requireNonNull'.
		final var y = Objects.requireNonNull(b); // violation [javaRelease>=7][minSdk>=19]: Replace 'Objects.requireNonNull' with a static import of 'requireNonNull'.
		System.out.println(x + ":" + y);
	}
}
// === end ===

// === case: objects_supplementary_before_receiver ===
// imports: java.util.Objects
class InputPreferStaticImportObjectsSupplementaryBeforeReceiverSliceViolation {
	void astralChecks(Object a, Object b) {
		final var markA = "𝐀" + Objects.isNull(a); // violation [javaRelease>=8][minSdk>=24]: Replace 'Objects.isNull' with a static import of 'isNull'.
		final var markB = "𝐀" + Objects.isNull(b); // violation [javaRelease>=8][minSdk>=24]: Replace 'Objects.isNull' with a static import of 'isNull'.
		System.out.println(markA + markB);
	}
}
// === end ===