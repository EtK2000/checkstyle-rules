package com.etk2000.checkstyle.inputs.preferlambda;

// === case: main ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathListArrayDiamond
// imports: com.etk2000.checkstyle.testhelpers.ClasspathObjectStringDiamond
// imports: com.etk2000.checkstyle.testhelpers.ClasspathParamSubstitutedDiamond
// imports: com.etk2000.checkstyle.testhelpers.ClasspathRawListArrayDiamond
// imports: com.etk2000.checkstyle.testhelpers.ClasspathSharedBoxDiamond
// imports: com.etk2000.checkstyle.testhelpers.ClasspathWildcardListDiamond
// imports: java.util.List
// imports: java.util.function.Supplier
class InputPreferLambdaViolation {
	void constructorTypeArgs() {
		final Runnable r = new <String>Runnable() { // violation: Use a lambda expression instead of anonymous 'Runnable'.
			@Override
			public void run() {
				System.out.println("constructor type args");
			}
		};
	}

	void constructorTypeArgsBothLevels() {
		final Supplier<String> s = new <String>Supplier<String>() { // violation: Use a lambda expression instead of anonymous 'Supplier'.
			@Override
			public String get() {
				return "both levels";
			}
		};
	}

	void covariantDiamond() {
		final ClasspathObjectStringDiamond d = new ClasspathObjectStringDiamond() { // violation: Use a lambda expression instead of anonymous 'ClasspathObjectStringDiamond'.
			@Override
			public String m() {
				return "covariant";
			}
		};
	}

	void genericArrayDiamond() {
		final ClasspathListArrayDiamond d = new ClasspathListArrayDiamond() { // violation: Use a lambda expression instead of anonymous 'ClasspathListArrayDiamond'.
			@Override
			public List<String>[] m() {
				return null;
			}
		};
	}

	void lambdaCandidates() {
		final Runnable r = new Runnable() { // violation: Use a lambda expression instead of anonymous 'Runnable'.
			@Override
			public void run() {
				System.out.println("hello");
			}
		};
		final Supplier<String> s = new Supplier<>() { // violation: Use a lambda expression instead of anonymous 'Supplier'.
			@Override
			public String get() {
				return "world";
			}
		};
		final var t = new Thread(new Runnable() { // violation: Use a lambda expression instead of anonymous 'Runnable'.
			@Override
			public void run() {
				System.out.println("argument");
			}
		});
	}

	void paramSubstitutedDiamond() {
		final ClasspathParamSubstitutedDiamond d = new ClasspathParamSubstitutedDiamond() { // violation: Use a lambda expression instead of anonymous 'ClasspathParamSubstitutedDiamond'.
			@Override
			public void m(String value) {
				System.out.println(value);
			}
		};
	}

	void qualifiedAnonymousClass() {
		final Runnable r = new java.lang.Runnable() { // violation: Use a lambda expression instead of anonymous 'java.lang.Runnable'.
			@Override
			public void run() {
				System.out.println("qualified");
			}
		};
	}

	void qualifiedThis() {
		final Runnable r = new Runnable() { // violation: Use a lambda expression instead of anonymous 'Runnable'.
			@Override
			public void run() {
				System.out.println(InputPreferLambdaViolation.this.toString());
			}
		};
	}

	void rawArrayDiamond() {
		final ClasspathRawListArrayDiamond d = new ClasspathRawListArrayDiamond() { // violation: Use a lambda expression instead of anonymous 'ClasspathRawListArrayDiamond'.
			@Override
			public List<String>[] m() {
				return null;
			}
		};
	}

	void sharedTypeVariableDiamond() {
		final ClasspathSharedBoxDiamond<String> s = new ClasspathSharedBoxDiamond<>() { // violation: Use a lambda expression instead of anonymous 'ClasspathSharedBoxDiamond'.
			@Override
			public String m() {
				return "shared";
			}
		};
	}

	void wildcardArgumentDiamond() {
		final ClasspathWildcardListDiamond d = new ClasspathWildcardListDiamond() { // violation: Use a lambda expression instead of anonymous 'ClasspathWildcardListDiamond'.
			@Override
			public List<Integer> m() {
				return null;
			}
		};
	}
}
// === end ===

// === case: type_shadowing_beside_a_type_not_named_runnable ===
class InputPreferLambdaTypeShadowingBesideATypeNotNamedRunnableSliceViolation {
	abstract static class Task {
		abstract void run();
	}

	Runnable m() {
		return new Runnable() { // violation: Use a lambda expression instead of anonymous 'Runnable'.
			@Override
			public void run() {
				System.out.println("x");
			}
		};
	}
}
// === end ===

// === case: type_shadowing_in_a_class_with_a_readable_supertype_without_the_member ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathPlainField
class InputPreferLambdaTypeShadowingInAClassWithAReadableSupertypeWithoutTheMemberSliceViolation extends ClasspathPlainField {
	static void execute(Runnable task) {
		task.run();
	}

	void m() {
		execute(new Runnable() { // violation: Use a lambda expression instead of anonymous 'Runnable'.
			@Override
			public void run() {
				System.out.println("x");
			}
		});
	}
}
// === end ===

// === case: type_shadowing_in_a_class_with_an_unreadable_supertype ===
// imports: com.nonexistent.Base
class InputPreferLambdaTypeShadowingInAClassWithAnUnreadableSupertypeSliceViolation extends Base {
	static void execute(Runnable task) {
		task.run();
	}

	void m() {
		execute(new Runnable() { // violation: Use a lambda expression instead of anonymous 'Runnable'.
			@Override
			public void run() {
				System.out.println("x");
			}
		});
	}
}
// === end ===

// === case: type_shadowing_in_a_nested_class_of_a_class_with_an_unreadable_supertype ===
// imports: com.nonexistent.Base
class InputPreferLambdaTypeShadowingInANestedClassOfAClassWithAnUnreadableSupertypeSliceViolation extends Base {
	static class Inner {
		static void execute(Runnable task) {
			task.run();
		}

		void m() {
			execute(new Runnable() { // violation: Use a lambda expression instead of anonymous 'Runnable'.
				@Override
				public void run() {
					System.out.println("x");
				}
			});
		}
	}
}
// === end ===

// === case: type_shadowing_in_an_anonymous_class_inside_a_class_with_an_unreadable_supertype ===
// imports: com.nonexistent.Base
class InputPreferLambdaTypeShadowingInAnAnonymousClassInsideAClassWithAnUnreadableSupertypeSliceViolation extends Base {
	static void execute(Runnable task) {
		task.run();
	}

	final Object helper = new Object() {
		void m() {
			execute(new Runnable() { // violation: Use a lambda expression instead of anonymous 'Runnable'.
				@Override
				public void run() {
					System.out.println("x");
				}
			});
		}
	};
}
// === end ===

// === case: type_shadowing_local_runnable_class_declared_after_the_call ===
class InputPreferLambdaTypeShadowingLocalRunnableClassDeclaredAfterTheCallSliceViolation {
	static void execute(Runnable task) {
		task.run();
	}

	void m() {
		execute(new Runnable() { // violation: Use a lambda expression instead of anonymous 'Runnable'.
			@Override
			public void run() {
				System.out.println("x");
			}
		});
		abstract class Runnable {
			abstract void run();
		}
	}
}
// === end ===

// === case: type_shadowing_not_reported_classpath_supertype_declares_the_member ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathJdkNamedMembers.RunnableHolder
class InputPreferLambdaTypeShadowingNotReportedClasspathSupertypeDeclaresTheMemberSliceViolation extends RunnableHolder {
	static void execute(Runnable task) {
		task.run();
	}

	void m() {
		execute(new Runnable() {
			@Override
			public void run() {
				System.out.println("x");
			}
		});
	}
}
// === end ===

// === case: type_shadowing_not_reported_local_runnable_class ===
class InputPreferLambdaTypeShadowingNotReportedLocalRunnableClassSliceViolation {
	Object m() {
		abstract class Runnable {
			abstract void run();
		}

		return new Runnable() {
			@Override
			void run() {
				System.out.println("x");
			}
		};
	}
}
// === end ===

// === case: type_shadowing_not_reported_nested_runnable_class ===
class InputPreferLambdaTypeShadowingNotReportedNestedRunnableClassSliceViolation {
	abstract static class Runnable {
		abstract void run();
	}

	Object m() {
		return new Runnable() {
			@Override
			void run() {
				System.out.println("x");
			}
		};
	}
}
// === end ===

// === case: type_shadowing_not_reported_parameterized_inner_supertype_declares_runnable ===
class InputPreferLambdaTypeShadowingNotReportedParameterizedInnerSupertypeDeclaresRunnableSliceViolation {
	static class Outer<T> {
		class Inner {
			abstract static class Runnable {
				abstract void run();
			}
		}
	}

	static class Sub extends Outer<Object>.Inner {
		Sub(Outer<Object> outer) {
			outer.super();
		}

		Object m() {
			return new Runnable() {
				@Override
				void run() {
					System.out.println("x");
				}
			};
		}
	}
}
// === end ===

// === case: type_shadowing_parameterized_inner_supertype_beside_a_type_not_named_runnable ===
class InputPreferLambdaTypeShadowingParameterizedInnerSupertypeBesideATypeNotNamedRunnableSliceViolation {
	static class Outer<T> {
		class Inner {
			abstract static class Task {
				abstract void run();
			}
		}
	}

	static class Sub extends Outer<Object>.Inner {
		Sub(Outer<Object> outer) {
			outer.super();
		}

		Runnable m() {
			return new Runnable() { // violation: Use a lambda expression instead of anonymous 'Runnable'.
				@Override
				public void run() {
					System.out.println("x");
				}
			};
		}
	}
}
// === end ===

// === case: type_shadowing_runnable_declared_in_a_sibling_class ===
class InputPreferLambdaTypeShadowingRunnableDeclaredInASiblingClassSliceViolation {
	static class Holder {
		Runnable m() {
			return new Runnable() { // violation: Use a lambda expression instead of anonymous 'Runnable'.
				@Override
				public void run() {
					System.out.println("x");
				}
			};
		}
	}

	static class Other {
		abstract static class Runnable {
		}
	}
}
// === end ===