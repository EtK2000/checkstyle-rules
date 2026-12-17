package com.etk2000.checkstyle.inputs.preferimport;

// === case: obscure_nearer_member_type_same_file_chain_mid ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathGenericOuter
// imports: com.etk2000.checkstyle.testhelpers.ClasspathScopeBase
// imports: com.etk2000.checkstyle.testhelpers.ClasspathScopeOuter
class InputPreferImportObscureNearerMemberTypeSameFileChainMidSliceViolation {
	static class Base extends ClasspathScopeOuter {}

	static class DeclaredOuter {
		static class Inner extends ClasspathScopeBase {}

		static class Mid extends Base {
			static class Sub extends Inner {
				Thread current() {
					return java.lang.Thread.currentThread();
				}

				long max() {
					return java.lang.Long.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Long'.
				}
			}
		}
	}

	static class InheritedOuter extends SameFileBase {
		static class Mid extends Base {
			static class Sub extends Inner {
				Thread current() {
					return java.lang.Thread.currentThread();
				}

				long max() {
					return java.lang.Long.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Long'.
				}
			}
		}
	}

	static class ReverseClasspathOuter extends ClasspathScopeOuter {
		static class GenericBase extends ClasspathGenericOuter<String> {}

		static class Mid extends GenericBase {
			class Sub extends Inner {
				Thread current() {
					return java.lang.Thread.currentThread(); // violation: Use an import instead of fully qualified name 'java.lang.Thread'.
				}
			}
		}
	}

	static class SameFileBase {
		static class Inner extends ClasspathScopeBase {}
	}
}
// === end ===

// === case: obscure_nearer_member_type_same_file_mid ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathScopeBase
// imports: com.etk2000.checkstyle.testhelpers.ClasspathScopeConstants
// imports: com.etk2000.checkstyle.testhelpers.ClasspathScopeOuter
class InputPreferImportObscureNearerMemberTypeSameFileMidSliceViolation {
	interface BridgeI {
		class Inner implements ClasspathScopeConstants {}
	}

	static class ClasspathOuter extends ClasspathScopeOuter {
		static class Mid extends MidBase {
			static class Sub extends Inner {
				Thread current() {
					return java.lang.Thread.currentThread(); // violation: Use an import instead of fully qualified name 'java.lang.Thread'.
				}

				String separator() {
					return java.lang.System.lineSeparator();
				}
			}
		}
	}

	enum E implements BridgeI {
		A;

		static class Sub extends Inner {
			long max() {
				return java.lang.Long.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Long'.
			}

			String separator() {
				return java.lang.System.lineSeparator();
			}
		}
	}

	static class InheritedOuter extends OuterBase {
		static class Mid extends MidBase {
			static class Sub extends Inner {
				long max() {
					return java.lang.Long.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Long'.
				}

				String separator() {
					return java.lang.System.lineSeparator();
				}
			}
		}
	}

	static class Inner extends ClasspathScopeBase {}

	static class MidBase {
		static class Inner implements ClasspathScopeConstants {}
	}

	static class MidClass extends MidBase {
		static class Sub extends Inner {
			long max() {
				return java.lang.Long.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Long'.
			}

			String separator() {
				return java.lang.System.lineSeparator();
			}
		}
	}

	interface MidI extends BridgeI {
		class Sub extends Inner {
			long max() {
				return java.lang.Long.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Long'.
			}

			String separator() {
				return java.lang.System.lineSeparator();
			}
		}
	}

	static class OuterBase {
		static class Inner extends ClasspathScopeBase {}
	}

	record R() implements BridgeI {
		static class Sub extends Inner {
			long max() {
				return java.lang.Long.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Long'.
			}

			String separator() {
				return java.lang.System.lineSeparator();
			}
		}
	}
}
// === end ===

// === case: obscure_nearer_member_type_unknown_level_warns ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathScopeOuter
class InputPreferImportObscureNearerMemberTypeUnknownLevelWarnsSliceViolation {
	static class Outer extends ClasspathScopeOuter {
		static class Mid extends MissingSupertype {
			static class Sub extends Inner {
				Thread current() {
					return java.lang.Thread.currentThread(); // violation (warning): Consider an import instead of fully qualified name 'java.lang.Thread'; a class this file cannot read may give the short name another meaning.
				}
			}
		}
	}
}
// === end ===

// === case: obscure_same_line_different_names ===
class InputPreferImportObscureSameLineDifferentNamesSliceViolation {
	long obscuredFirst(Object Integer) {
		return java.lang.Integer.MAX_VALUE + java.lang.Long.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Long'.
	}

	long obscuredLast(Object Integer) {
		return java.lang.Long.MAX_VALUE + java.lang.Integer.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Long'.
	}
}
// === end ===

// === case: obscure_same_line_lambda_and_sibling_arg ===
// imports: java.util.function.IntUnaryOperator
class InputPreferImportObscureSameLineLambdaAndSiblingArgSliceViolation {
	void first(int value, IntUnaryOperator op) {}

	void last(IntUnaryOperator op, int value) {}

	void m() {
		first(java.lang.Integer.MIN_VALUE, Integer -> java.lang.Integer.MAX_VALUE); // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
		last(Integer -> java.lang.Integer.MAX_VALUE, java.lang.Integer.MIN_VALUE); // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
	}
}
// === end ===

// === case: obscure_static_import_method_only_does_not_obscure ===
// package: com.etk2000.checkstyle.inputs.preferimport
// imports: static com.etk2000.checkstyle.inputs.preferimport.InputPreferImportObscureStaticImportMethodOnlyDoesNotObscureSliceViolation.Holder.Integer
class InputPreferImportObscureStaticImportMethodOnlyDoesNotObscureSliceViolation {
	static class Holder {
		static int Integer() {
			return 0;
		}
	}

	int obscured() {
		return java.lang.Integer.MAX_VALUE + Integer(); // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
	}

	long unobscured() {
		return java.lang.Long.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Long'.
	}
}
// === end ===

// === case: obscure_static_import_nested_type_conservative ===
// imports: static java.util.Map.Entry
class InputPreferImportObscureStaticImportNestedTypeConservativeSliceViolation {
	Entry<String, String> entry() {
		return null;
	}

	Object obscured() {
		return java.util.Map.Entry.comparingByKey();
	}

	long unobscured() {
		return java.lang.Long.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Long'.
	}
}
// === end ===

// === case: obscure_static_import_on_demand_inherited_static ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathScopeMiddle.*
class InputPreferImportObscureStaticImportOnDemandInheritedStaticSliceViolation {
	long protectedStatic() {
		return java.lang.Long.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Long'.
	}

	Boolean publicStatic() {
		return java.lang.Boolean.TRUE;
	}
}
// === end ===

// === case: obscure_static_import_on_demand_jdk_field ===
// imports: java.util.function.ToIntFunction
// imports: javax.swing.text.TabSet
// imports: static javax.swing.text.StyleConstants.*
class InputPreferImportObscureStaticImportOnDemandJdkFieldSliceViolation {
	ToIntFunction<TabSet> obscured() {
		return javax.swing.text.TabSet::getTabCount;
	}

	long unobscured() {
		return java.lang.Long.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Long'.
	}
}
// === end ===

// === case: obscure_static_import_on_demand_nested_owner_and_interface ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathScopeConstants.*
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathScopeOuter.Inner.*
class InputPreferImportObscureStaticImportOnDemandNestedOwnerAndInterfaceSliceViolation {
	Thread instanceFieldIsNotImported() {
		return java.lang.Thread.currentThread(); // violation: Use an import instead of fully qualified name 'java.lang.Thread'.
	}

	String interfaceConstant() {
		return java.lang.System.lineSeparator();
	}

	Runtime nestedOwnerStatic() {
		return java.lang.Runtime.getRuntime();
	}
}
// === end ===

// === case: obscure_static_import_on_demand_same_file_enum_constants ===
// package: com.etk2000.checkstyle.inputs.preferimport
// imports: static com.etk2000.checkstyle.inputs.preferimport.InputPreferImportObscureStaticImportOnDemandSameFileEnumConstantsSliceViolation.Kind.*
class InputPreferImportObscureStaticImportOnDemandSameFileEnumConstantsSliceViolation {
	enum Kind {
		Integer,
		NAME
	}

	long constantOfAnotherName() {
		return java.lang.Long.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Long'.
	}

	int constantOfTheName() {
		return java.lang.Integer.MAX_VALUE;
	}
}
// === end ===

// === case: obscure_static_import_on_demand_same_file_owner ===
// package: com.etk2000.checkstyle.inputs.preferimport
// imports: static com.etk2000.checkstyle.inputs.preferimport.InputPreferImportObscureStaticImportOnDemandSameFileOwnerSliceViolation.Holder.*
class InputPreferImportObscureStaticImportOnDemandSameFileOwnerSliceViolation {
	static class Holder {
		static Object Integer;
	}

	int obscured() {
		return java.lang.Integer.MAX_VALUE;
	}

	long unobscured() {
		return java.lang.Long.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Long'.
	}
}
// === end ===

// === case: obscure_static_import_on_demand_same_file_owner_classpath_supertype ===
// package: com.etk2000.checkstyle.inputs.preferimport
// imports: com.etk2000.checkstyle.testhelpers.ClasspathScopeBase
// imports: com.etk2000.checkstyle.testhelpers.ClasspathScopeConstants
// imports: com.etk2000.checkstyle.testhelpers.ClasspathScopeOuter.Inner
// imports: static com.etk2000.checkstyle.inputs.preferimport.InputPreferImportObscureStaticImportOnDemandSameFileOwnerClasspathSupertypeSliceViolation.ChainHolder.*
// imports: static com.etk2000.checkstyle.inputs.preferimport.InputPreferImportObscureStaticImportOnDemandSameFileOwnerClasspathSupertypeSliceViolation.ClassHolder.*
// imports: static com.etk2000.checkstyle.inputs.preferimport.InputPreferImportObscureStaticImportOnDemandSameFileOwnerClasspathSupertypeSliceViolation.InterfaceHolder.*
class InputPreferImportObscureStaticImportOnDemandSameFileOwnerClasspathSupertypeSliceViolation {
	static class ChainBase extends Inner {
		static Object Short;
	}

	static class ChainHolder extends ChainBase {}

	static class ClassHolder extends ClasspathScopeBase {}

	static class InterfaceHolder implements ClasspathScopeConstants {}

	Thread chainInstance() {
		return java.lang.Thread.currentThread(); // violation: Use an import instead of fully qualified name 'java.lang.Thread'.
	}

	Runtime chainStatic() {
		return java.lang.Runtime.getRuntime();
	}

	String interfaceConstant() {
		return java.lang.System.lineSeparator();
	}

	byte packagePrivateStatic() {
		return java.lang.Byte.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Byte'.
	}

	char privateStatic() {
		return java.lang.Character.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Character'.
	}

	long protectedStatic() {
		return java.lang.Long.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Long'.
	}

	float publicInstance() {
		return java.lang.Float.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Float'.
	}

	Boolean publicStatic() {
		return java.lang.Boolean.TRUE;
	}

	short sameFileStatic() {
		return java.lang.Short.MAX_VALUE;
	}
}
// === end ===

// === case: obscure_static_import_on_demand_same_file_owner_nearer_member_type ===
// package: com.etk2000.checkstyle.inputs.preferimport
// imports: com.etk2000.checkstyle.testhelpers.ClasspathScopeBase
// imports: com.etk2000.checkstyle.testhelpers.ClasspathScopeOuter
// imports: static com.etk2000.checkstyle.inputs.preferimport.InputPreferImportObscureStaticImportOnDemandSameFileOwnerNearerMemberTypeSliceViolation.Mid.Holder.*
class InputPreferImportObscureStaticImportOnDemandSameFileOwnerNearerMemberTypeSliceViolation {
	static class Inner extends ClasspathScopeBase {}

	static class Mid extends ClasspathScopeOuter {
		static class Holder extends Inner {}
	}

	boolean flag() {
		return java.lang.Boolean.TRUE; // violation: Use an import instead of fully qualified name 'java.lang.Boolean'.
	}

	Object runtime() {
		return java.lang.Runtime.getRuntime();
	}
}
// === end ===

// === case: obscure_static_import_on_demand_same_file_owner_unknown_supertype ===
// package: com.etk2000.checkstyle.inputs.preferimport
// imports: static com.etk2000.checkstyle.inputs.preferimport.InputPreferImportObscureStaticImportOnDemandSameFileOwnerUnknownSupertypeSliceViolation.Holder.*
class InputPreferImportObscureStaticImportOnDemandSameFileOwnerUnknownSupertypeSliceViolation {
	static class Holder extends MissingSupertype {
		static Object Integer;
	}

	int declared() {
		return java.lang.Integer.MAX_VALUE;
	}

	long unknown() {
		return java.lang.Long.MAX_VALUE; // violation (warning): Consider an import instead of fully qualified name 'java.lang.Long'; a class this file cannot read may give the short name another meaning.
	}
}
// === end ===

// === case: obscure_static_import_on_demand_visibility ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathScopeBase
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathScopeBase.*
class InputPreferImportObscureStaticImportOnDemandVisibilitySliceViolation {
	static class Sub extends ClasspathScopeBase {
		long protectedStaticInherited() {
			return java.lang.Long.MAX_VALUE;
		}
	}

	short packagePrivateInstance() {
		return java.lang.Short.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Short'.
	}

	byte packagePrivateStatic() {
		return java.lang.Byte.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Byte'.
	}

	double privateInstance() {
		return java.lang.Double.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Double'.
	}

	char privateStatic() {
		return java.lang.Character.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Character'.
	}

	int protectedInstance() {
		return java.lang.Integer.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
	}

	long protectedStatic() {
		return java.lang.Long.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Long'.
	}

	float publicInstance() {
		return java.lang.Float.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Float'.
	}

	Boolean publicStatic() {
		return java.lang.Boolean.TRUE;
	}
}
// === end ===

// === case: obscure_static_import_on_demand_visibility_same_package ===
// package: com.etk2000.checkstyle.testhelpers
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathScopeBase.*
class InputPreferImportObscureStaticImportOnDemandVisibilitySamePackageSliceViolation {
	short packagePrivateInstance() {
		return java.lang.Short.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Short'.
	}

	byte packagePrivateStatic() {
		return java.lang.Byte.MAX_VALUE;
	}

	char privateStatic() {
		return java.lang.Character.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Character'.
	}

	long protectedStatic() {
		return java.lang.Long.MAX_VALUE;
	}
}
// === end ===

// === case: obscure_static_import_single_field ===
// package: com.etk2000.checkstyle.inputs.preferimport
// imports: static com.etk2000.checkstyle.inputs.preferimport.InputPreferImportObscureStaticImportSingleFieldSliceViolation.Holder.Integer
class InputPreferImportObscureStaticImportSingleFieldSliceViolation {
	static class Holder {
		static Object Integer;
	}

	int obscured() {
		return java.lang.Integer.MAX_VALUE;
	}

	long unobscured() {
		return java.lang.Long.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Long'.
	}

	void use() {
		System.out.println(Integer);
	}
}
// === end ===

// === case: obscure_type_positions_still_reported ===
// imports: java.util.Collections
// imports: java.util.List
class InputPreferImportObscureTypePositionsStillReportedSliceViolation {
	static class Sub extends java.lang.Thread {} // violation: Use an import instead of fully qualified name 'java.lang.Thread'.

	static class Task implements java.lang.Runnable { // violation: Use an import instead of fully qualified name 'java.lang.Runnable'.
		@Override
		public void run() {}
	}

	Object Deprecated, Exception, Integer, Runnable, StringBuilder, Thread;

	Object arrayCreation() {
		return new java.lang.Integer[0]; // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
	}

	Object cast(Object value) {
		return (java.lang.Integer) value; // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
	}

	@java.lang.Deprecated // violation: Use an import instead of fully qualified name 'java.lang.Deprecated'.
	void deprecated() {}

	boolean instanceOf(Object value) {
		return value instanceof java.lang.Integer; // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
	}

	Object localType() {
		final java.lang.Integer boxed = null; // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
		return boxed;
	}

	Object newExpression() {
		return new java.lang.StringBuilder(); // violation: Use an import instead of fully qualified name 'java.lang.StringBuilder'.
	}

	Object ownDeclaredType() {
		final java.lang.Integer Integer = null; // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
		return Integer;
	}

	void paramType(java.lang.Integer value) {} // violation: Use an import instead of fully qualified name 'java.lang.Integer'.

	java.lang.Integer returnType() { // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
		return null;
	}

	void throwsClause() throws java.lang.Exception {} // violation: Use an import instead of fully qualified name 'java.lang.Exception'.

	List<java.lang.Integer> typeArgument() { // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
		return null;
	}

	Object witness() {
		return Collections.<java.lang.Integer>emptyList(); // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
	}
}
// === end ===

// === case: obscure_unknown_supertype_owner_kinds ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
class InputPreferImportObscureUnknownSupertypeOwnerKindsSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	static class Annotated extends @Ann MissingSupertype {
		int max() {
			return java.lang.Integer.MAX_VALUE; // violation (warning): Consider an import instead of fully qualified name 'java.lang.Integer'; a class this file cannot read may give the short name another meaning.
		}
	}

	static class ClassImplements implements MissingInterface {
		int max() {
			return java.lang.Integer.MAX_VALUE; // violation (warning): Consider an import instead of fully qualified name 'java.lang.Integer'; a class this file cannot read may give the short name another meaning.
		}
	}

	enum EnumImplements implements MissingInterface {
		A;

		int max() {
			return java.lang.Integer.MAX_VALUE; // violation (warning): Consider an import instead of fully qualified name 'java.lang.Integer'; a class this file cannot read may give the short name another meaning.
		}
	}

	static class Generic extends MissingGeneric<String> {
		int max() {
			return java.lang.Integer.MAX_VALUE; // violation (warning): Consider an import instead of fully qualified name 'java.lang.Integer'; a class this file cannot read may give the short name another meaning.
		}
	}

	class InnerNonStatic extends MissingSupertype {
		int max() {
			return java.lang.Integer.MAX_VALUE; // violation (warning): Consider an import instead of fully qualified name 'java.lang.Integer'; a class this file cannot read may give the short name another meaning.
		}
	}

	interface InterfaceExtends extends MissingInterface {
		default int max() {
			return java.lang.Integer.MAX_VALUE; // violation (warning): Consider an import instead of fully qualified name 'java.lang.Integer'; a class this file cannot read may give the short name another meaning.
		}
	}

	static class Leaf extends Middle {
		int max() {
			return java.lang.Integer.MAX_VALUE; // violation (warning): Consider an import instead of fully qualified name 'java.lang.Integer'; a class this file cannot read may give the short name another meaning.
		}
	}

	static class Middle extends MissingSupertype {}

	static class OfSubclass extends MissingSupertype {
		static class Member {
			int max() {
				return java.lang.Integer.MAX_VALUE; // violation (warning): Consider an import instead of fully qualified name 'java.lang.Integer'; a class this file cannot read may give the short name another meaning.
			}
		}
	}

	record RecordImplements() implements MissingInterface {
		int max() {
			return java.lang.Integer.MAX_VALUE; // violation (warning): Consider an import instead of fully qualified name 'java.lang.Integer'; a class this file cannot read may give the short name another meaning.
		}
	}

	Object anonymous() {
		return new MissingSupertype() {
			@Override
			public int hashCode() {
				return java.lang.Integer.MAX_VALUE; // violation (warning): Consider an import instead of fully qualified name 'java.lang.Integer'; a class this file cannot read may give the short name another meaning.
			}
		};
	}

	Object anonymousGeneric() {
		return new MissingGeneric<String>() {
			@Override
			public int hashCode() {
				return java.lang.Integer.MAX_VALUE; // violation (warning): Consider an import instead of fully qualified name 'java.lang.Integer'; a class this file cannot read may give the short name another meaning.
			}
		};
	}

	Object local() {
		class Local extends MissingSupertype {
			int max() {
				return java.lang.Integer.MAX_VALUE; // violation (warning): Consider an import instead of fully qualified name 'java.lang.Integer'; a class this file cannot read may give the short name another meaning.
			}
		}

		return new Local();
	}

	int unobscured() {
		return java.lang.Integer.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
	}
}
// === end ===

// === case: obscure_unknown_supertype_proven_binder_wins ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathScopeBase
// imports: com.etk2000.checkstyle.testhelpers.ClasspathScopeConstants
class InputPreferImportObscureUnknownSupertypeProvenBinderWinsSliceViolation {
	static class ClasspathInsideUnknown extends MissingSupertype {
		static class Sub extends ClasspathScopeBase {
			Boolean flag() {
				return java.lang.Boolean.TRUE; // violation (warning): Consider an import instead of fully qualified name 'java.lang.Boolean'; a class this file cannot read may give the short name another meaning.
			}

			Thread thread() {
				return java.lang.Thread.currentThread(); // violation (warning): Consider an import instead of fully qualified name 'java.lang.Thread'; a class this file cannot read may give the short name another meaning.
			}
		}
	}

	static class LocalBinder extends MissingSupertype {
		int parameter(Object Integer) {
			return java.lang.Integer.MAX_VALUE;
		}
	}

	static class UnknownFirst implements MissingInterface, ClasspathScopeConstants {
		String separator() {
			return java.lang.System.lineSeparator();
		}
	}

	static class UnknownInsideClasspath extends ClasspathScopeBase {
		static class Sub extends MissingSupertype {
			Boolean flag() {
				return java.lang.Boolean.TRUE;
			}
		}
	}

	static class UnknownLast implements ClasspathScopeConstants, MissingInterface {
		String separator() {
			return java.lang.System.lineSeparator();
		}
	}
}
// === end ===

// === case: obscure_unknown_supertype_unloadable_import ===
// imports: com.unknown.Missing
class InputPreferImportObscureUnknownSupertypeUnloadableImportSliceViolation {
	static class Sub extends Missing {
		int max() {
			return java.lang.Integer.MAX_VALUE; // violation (warning): Consider an import instead of fully qualified name 'java.lang.Integer'; a class this file cannot read may give the short name another meaning.
		}
	}

	long unobscured() {
		return java.lang.Long.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Long'.
	}
}
// === end ===