package com.etk2000.checkstyle.inputs.preferimport;

// === case: obscure_classpath_supertype_package_beats_static_on_demand ===
// package: com.etk2000.checkstyle.testhelpers
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathMemberTypes.*
class InputPreferImportObscureClasspathSupertypePackageBeatsStaticOnDemandSliceViolation {
	static class Sub extends ClasspathScopeBase {
		long max() {
			return java.lang.Long.MAX_VALUE;
		}
	}

	long outside() {
		return java.lang.Long.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Long'.
	}
}
// === end ===

// === case: obscure_classpath_supertype_qualified ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathScopeBase
class InputPreferImportObscureClasspathSupertypeQualifiedSliceViolation {
	static class Sub extends com.etk2000.checkstyle.testhelpers.ClasspathScopeBase { // violation: Use an import instead of fully qualified name 'com.etk2000.checkstyle.testhelpers.ClasspathScopeBase'.
		int max() {
			return java.lang.Integer.MAX_VALUE;
		}
	}

	Object anonymous() {
		return new com.etk2000.checkstyle.testhelpers.ClasspathScopeBase() { // violation: Use an import instead of fully qualified name 'com.etk2000.checkstyle.testhelpers.ClasspathScopeBase'.
			@Override
			public int hashCode() {
				return java.lang.Integer.MAX_VALUE;
			}
		};
	}

	int unobscured() {
		return java.lang.Integer.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
	}
}
// === end ===

// === case: obscure_classpath_supertype_same_file_single_static_import ===
// package: com.etk2000.checkstyle.inputs.preferimport
// imports: com.etk2000.checkstyle.testhelpers.ClasspathScopeBase
// imports: com.etk2000.checkstyle.testhelpers.ClasspathScopeConstants
// imports: static com.etk2000.checkstyle.inputs.preferimport.InputPreferImportObscureClasspathSupertypeSameFileSingleStaticImportSliceViolation.Holder.Base
// imports: static com.etk2000.checkstyle.inputs.preferimport.InputPreferImportObscureClasspathSupertypeSameFileSingleStaticImportSliceViolation.Holder.Shape
// imports: static com.etk2000.checkstyle.inputs.preferimport.InputPreferImportObscureClasspathSupertypeSameFileSingleStaticImportSliceViolation.Holder.Thread
// imports: static com.etk2000.checkstyle.inputs.preferimport.InputPreferImportObscureClasspathSupertypeSameFileSingleStaticImportSliceViolation.Lost.Base2
// imports: static com.etk2000.checkstyle.inputs.preferimport.InputPreferImportObscureClasspathSupertypeSameFileSingleStaticImportSliceViolation.Shapes.Inner
class InputPreferImportObscureClasspathSupertypeSameFileSingleStaticImportSliceViolation {
	static class Holder {
		static class Base extends ClasspathScopeBase {}

		interface Shape extends ClasspathScopeConstants {}

		class Thread {}

		static final Object Thread = null;
	}

	static class Lost extends MissingSupertype {}

	interface Shapes {
		class Inner extends ClasspathScopeBase {}
	}

	static class SubBase extends Base {
		long max() {
			return java.lang.Long.MAX_VALUE;
		}
	}

	static class SubBase2 extends Base2 {
		long max() {
			return java.lang.Long.MAX_VALUE; // violation (warning): Consider an import instead of fully qualified name 'java.lang.Long'; a class this file cannot read may give the short name another meaning.
		}
	}

	static class SubInner extends Inner {
		long max() {
			return java.lang.Long.MAX_VALUE;
		}
	}

	static class SubShape implements Shape {
		String separator() {
			return java.lang.System.lineSeparator();
		}
	}

	static class SubThread extends Thread {
		int max() {
			return java.lang.Integer.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
		}
	}
}
// === end ===

// === case: obscure_classpath_supertype_shapes ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathScopeBase
// imports: com.etk2000.checkstyle.testhelpers.ClasspathScopeGenericBase
// imports: java.util.ArrayList
class InputPreferImportObscureClasspathSupertypeShapesSliceViolation {
	static class Generic extends ClasspathScopeGenericBase<String> {
		String text() {
			return java.lang.String.valueOf(1);
		}
	}

	static class LeafOfMiddle extends Middle {
		int max() {
			return java.lang.Integer.MAX_VALUE;
		}
	}

	static class LeafOfQualifiedMiddle extends InputPreferImportObscureClasspathSupertypeShapesSliceViolation.Middle {
		int max() {
			return java.lang.Integer.MAX_VALUE;
		}
	}

	static class Middle extends ClasspathScopeBase {}

	static class WithoutTheField extends ArrayList<String> {
		int max() {
			return java.lang.Integer.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
		}
	}
}
// === end ===

// === case: obscure_classpath_supertype_static_import_outranks_java_lang ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathStaticImportShadows.Thread
class InputPreferImportObscureClasspathSupertypeStaticImportOutranksJavaLangSliceViolation {
	static class Deep extends Thread.Nested { // violation (warning): Consider importing the nested type 'Nested' instead of qualifying it through 'Thread'.
		long max() {
			return java.lang.Long.MAX_VALUE;
		}
	}

	static class Sub extends Thread {
		int max() {
			return java.lang.Integer.MAX_VALUE;
		}
	}

	int unobscured() {
		return java.lang.Integer.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
	}
}
// === end ===

// === case: obscure_classpath_supertype_static_on_demand_ambiguous_warns ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathStaticImportShadows.*
class InputPreferImportObscureClasspathSupertypeStaticOnDemandAmbiguousWarnsSliceViolation {
	static class Sub extends Thread {
		long max() {
			return java.lang.Long.MAX_VALUE; // violation (warning): Consider an import instead of fully qualified name 'java.lang.Long'; a class this file cannot read may give the short name another meaning.
		}
	}
}
// === end ===

// === case: obscure_classpath_supertype_static_on_demand_interface ===
// imports: static java.util.Map.*
class InputPreferImportObscureClasspathSupertypeStaticOnDemandInterfaceSliceViolation {
	abstract static class Pair implements Entry<String, String> {
		int max() {
			return java.lang.Integer.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
		}
	}
}
// === end ===

// === case: obscure_classpath_supertype_static_on_demand_member_type ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathMemberTypes.*
class InputPreferImportObscureClasspathSupertypeStaticOnDemandMemberTypeSliceViolation {
	static class Sub extends ClasspathScopeBase {
		long max() {
			return java.lang.Long.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Long'.
		}
	}
}
// === end ===

// === case: obscure_classpath_supertype_through_single_static_import ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathScopeOuter.Inner
class InputPreferImportObscureClasspathSupertypeThroughSingleStaticImportSliceViolation {
	static class Sub extends Inner {
		Thread current() {
			return java.lang.Thread.currentThread();
		}
	}

	static class Unmatched extends InnerMissing {
		Thread current() {
			return java.lang.Thread.currentThread(); // violation (warning): Consider an import instead of fully qualified name 'java.lang.Thread'; a class this file cannot read may give the short name another meaning.
		}
	}

	Object anonymous() {
		return new Inner() {
			Thread current() {
				return java.lang.Thread.currentThread();
			}
		};
	}
}
// === end ===

// === case: obscure_classpath_supertype_through_wildcard_import ===
// imports: com.etk2000.checkstyle.testhelpers.*
// skip-reason: cannot shorten the name: the short name is a java.lang type but a wildcard import in scope could bind the same simple name
class InputPreferImportObscureClasspathSupertypeThroughWildcardImportSliceViolation {
	static class Sub extends ClasspathScopeBase {
		int max() {
			return java.lang.Integer.MAX_VALUE;
		}
	}

	int unobscured() {
		return java.lang.Integer.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
	}
}
// === end ===

// === case: obscure_classpath_supertype_visibility ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathScopeBase
// imports: com.etk2000.checkstyle.testhelpers.ClasspathScopeMiddle
class InputPreferImportObscureClasspathSupertypeVisibilitySliceViolation {
	static class Sub extends ClasspathScopeBase {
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
			return java.lang.Integer.MAX_VALUE;
		}

		long protectedStatic() {
			return java.lang.Long.MAX_VALUE;
		}

		float publicInstance() {
			return java.lang.Float.MAX_VALUE;
		}

		Boolean publicStatic() {
			return java.lang.Boolean.TRUE;
		}
	}

	static class SubOfMiddle extends ClasspathScopeMiddle {
		short grandparentPackagePrivate() {
			return java.lang.Short.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Short'.
		}

		int grandparentProtected() {
			return java.lang.Integer.MAX_VALUE;
		}
	}
}
// === end ===

// === case: obscure_classpath_supertype_visibility_same_package ===
// package: com.etk2000.checkstyle.testhelpers
class InputPreferImportObscureClasspathSupertypeVisibilitySamePackageSliceViolation {
	static class Sub extends ClasspathScopeBase {
		short packagePrivateInstance() {
			return java.lang.Short.MAX_VALUE;
		}

		byte packagePrivateStatic() {
			return java.lang.Byte.MAX_VALUE;
		}

		double privateInstance() {
			return java.lang.Double.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Double'.
		}

		char privateStatic() {
			return java.lang.Character.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Character'.
		}
	}

	static class SubOfMiddle extends ClasspathScopeMiddle {
		short grandparentPackagePrivate() {
			return java.lang.Short.MAX_VALUE;
		}
	}
}
// === end ===

// === case: obscure_ctor_ref_still_reported ===
// imports: java.util.function.Supplier
class InputPreferImportObscureCtorRefStillReportedSliceViolation {
	Supplier<Object> make(Object StringBuilder) {
		return java.lang.StringBuilder::new; // violation: Use an import instead of fully qualified name 'java.lang.StringBuilder'.
	}
}
// === end ===

// === case: obscure_enum_constant_argument_pattern ===
class InputPreferImportObscureEnumConstantArgumentPatternSliceViolation {
	enum Mode {
		A(new Object() instanceof String Integer ? java.lang.Integer.MAX_VALUE : 0),
		B(new Object() instanceof String Text ? java.lang.Integer.MAX_VALUE : 0), // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
		C(java.lang.Integer.MAX_VALUE), // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
		D(0) {
			@Override
			int max(Object value) {
				return value instanceof String Integer ? 0 : java.lang.Integer.MAX_VALUE;
			}
		},
		E(java.lang.Integer.MAX_VALUE) { // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
			@Override
			int max(Object value) {
				return value instanceof String Integer ? 1 : 0;
			}
		};

		Mode(int value) {
			System.out.println(value);
		}

		int max(Object value) {
			return 0;
		}
	}
}
// === end ===

// === case: obscure_mixed_java_lang ===
class InputPreferImportObscureMixedJavaLangSliceViolation {
	int obscured(Object Integer) {
		return java.lang.Integer.MAX_VALUE;
	}

	int unobscured() {
		return java.lang.Integer.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
	}
}
// === end ===

// === case: obscure_mixed_nested_type_import ===
// imports: java.util.Map.Entry
class InputPreferImportObscureMixedNestedTypeImportSliceViolation {
	Object obscured(Object Entry) {
		return java.util.Map.Entry.comparingByKey();
	}

	Object unobscured() {
		return java.util.Map.Entry.comparingByKey(); // violation: Use an import instead of fully qualified name 'java.util.Map.Entry'.
	}
}
// === end ===

// === case: obscure_mixed_same_package ===
// package: com.etk2000.checkstyle.gradle.fix
class InputPreferImportObscureMixedSamePackageSliceViolation {
	Object obscured(Object SkipMessages) {
		return com.etk2000.checkstyle.gradle.fix.SkipMessages.FIX_BOUNDS;
	}

	Object unobscured() {
		return com.etk2000.checkstyle.gradle.fix.SkipMessages.FIX_BOUNDS; // violation: Use an import instead of fully qualified name 'com.etk2000.checkstyle.gradle.fix.SkipMessages'.
	}
}
// === end ===

// === case: obscure_mixed_single_type_import ===
// imports: java.nio.charset.Charset
class InputPreferImportObscureMixedSingleTypeImportSliceViolation {
	Object obscured(Object Charset) {
		return java.nio.charset.Charset.defaultCharset();
	}

	Object unobscured() {
		return java.nio.charset.Charset.defaultCharset(); // violation: Use an import instead of fully qualified name 'java.nio.charset.Charset'.
	}
}
// === end ===

// === case: obscure_mixed_wildcard_skip ===
// imports: java.util.*
// skip-reason: cannot shorten the name: resolution depends on a wildcard import whose contents cannot be confirmed from this file
class InputPreferImportObscureMixedWildcardSkipSliceViolation {
	Object obscured(Object List) {
		return java.util.List.of();
	}

	Object unobscured() {
		return java.util.List.of(); // violation: Use an import instead of fully qualified name 'java.util.List'.
	}
}
// === end ===

// === case: obscure_nearer_member_type_classpath_mid ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathGenericOuter
// imports: com.etk2000.checkstyle.testhelpers.ClasspathScopeBase
// imports: com.etk2000.checkstyle.testhelpers.ClasspathScopeOuter
class InputPreferImportObscureNearerMemberTypeClasspathMidSliceViolation {
	static class ClasspathOuter extends ClasspathGenericOuter<String> {
		static class Mid extends ClasspathScopeOuter {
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

	static class DeclaredOuter {
		static class Inner extends ClasspathScopeBase {}

		static class Mid extends ClasspathScopeOuter {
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
		static class Mid extends ClasspathScopeOuter {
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

	static class SameFileBase {
		static class Inner extends ClasspathScopeBase {}
	}
}
// === end ===

// === case: obscure_nearer_member_type_hiding ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathScopeBase
// imports: com.etk2000.checkstyle.testhelpers.ClasspathScopeOuter
class InputPreferImportObscureNearerMemberTypeHidingSliceViolation {
	static class Hidden extends HidingBase {
		static class Sub extends Inner {
			Thread current() {
				return java.lang.Thread.currentThread(); // violation: Use an import instead of fully qualified name 'java.lang.Thread'.
			}

			long max() {
				return java.lang.Long.MAX_VALUE;
			}
		}
	}

	static class HidingBase extends ClasspathScopeOuter {
		static class Inner extends ClasspathScopeBase {}
	}

	static class Inner extends ClasspathScopeBase {}

	static class OwnPrivate extends ClasspathScopeOuter {
		private static class Inner extends ClasspathScopeBase {}

		static class Sub extends Inner {
			Thread current() {
				return java.lang.Thread.currentThread(); // violation: Use an import instead of fully qualified name 'java.lang.Thread'.
			}

			long max() {
				return java.lang.Long.MAX_VALUE;
			}
		}
	}

	static class PrivateInBase extends ClasspathScopeOuter {
		private static class Inner {}
	}

	static class SkipsPrivate extends PrivateInBase {
		static class Sub extends Inner {
			Thread current() {
				return java.lang.Thread.currentThread(); // violation: Use an import instead of fully qualified name 'java.lang.Thread'.
			}

			long max() {
				return java.lang.Long.MAX_VALUE;
			}
		}
	}
}
// === end ===

// === case: obscure_nearer_member_type_local_class ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathScopeBase
// imports: com.etk2000.checkstyle.testhelpers.ClasspathScopeConstants
// imports: com.etk2000.checkstyle.testhelpers.ClasspathScopeOuter
class InputPreferImportObscureNearerMemberTypeLocalClassSliceViolation {
	static class Outer extends ClasspathScopeOuter {
		Object anonymous() {
			class Inner extends ClasspathScopeBase {}

			return new Inner() {
				long max() {
					return java.lang.Long.MAX_VALUE;
				}
			};
		}

		Object declaredAfter() {
			class Sub extends Inner {
				Thread current() {
					return java.lang.Thread.currentThread();
				}
			}

			class Inner extends ClasspathScopeBase {}

			return new Sub();
		}

		Object declaredBefore() {
			class Inner extends ClasspathScopeBase {}

			class Sub extends Inner {
				Thread current() {
					return java.lang.Thread.currentThread(); // violation: Use an import instead of fully qualified name 'java.lang.Thread'.
				}

				long max() {
					return java.lang.Long.MAX_VALUE;
				}
			}

			return new Sub();
		}

		Runnable lambdaBody() {
			return () -> {
				class Inner extends ClasspathScopeBase {}

				class Sub extends Inner {
					long max() {
						return java.lang.Long.MAX_VALUE;
					}
				}

				new Sub().max();
			};
		}

		Object localInterface() {
			interface Inner extends ClasspathScopeConstants {}

			class Sub implements Inner {
				String separator() {
					return java.lang.System.lineSeparator();
				}
			}

			return new Sub();
		}
	}
}
// === end ===

// === case: obscure_nearer_member_type_repro_declared_outer ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathScopeOuter
class InputPreferImportObscureNearerMemberTypeReproDeclaredOuterSliceViolation {
	static class Inner {}

	static class Mid extends ClasspathScopeOuter {
		static class Sub extends Inner {
			Thread current() {
				return java.lang.Thread.currentThread();
			}
		}

		Thread midOwn() {
			return java.lang.Thread.currentThread(); // violation: Use an import instead of fully qualified name 'java.lang.Thread'.
		}
	}
}
// === end ===

// === case: obscure_nearer_member_type_repro_generic_outer ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathGenericOuter
// imports: com.etk2000.checkstyle.testhelpers.ClasspathScopeOuter
class InputPreferImportObscureNearerMemberTypeReproGenericOuterSliceViolation extends ClasspathGenericOuter<String> {
	static class Base extends ClasspathScopeOuter {}

	static class Mid extends Base {
		static class Sub extends Inner {
			Thread current() {
				return java.lang.Thread.currentThread();
			}
		}

		Thread midOwn() {
			return java.lang.Thread.currentThread(); // violation: Use an import instead of fully qualified name 'java.lang.Thread'.
		}
	}
}
// === end ===