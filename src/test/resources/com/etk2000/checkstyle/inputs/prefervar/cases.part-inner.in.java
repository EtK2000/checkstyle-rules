package com.etk2000.checkstyle.inputs.prefervar;

// === case: inherited_classpath_field_shadows_an_outer_field_in_a_named_inner_class_warns ===
// imports: java.io.Closeable
// imports: java.io.FilterInputStream
// imports: java.io.IOException
// imports: java.io.InputStream
class InputPreferVarInheritedClasspathFieldShadowsAnOuterFieldInANamedInnerClassWarnsSliceViolation {
	class Wrapped extends FilterInputStream {
		Wrapped(InputStream raw) {
			super(raw);
		}

		@Override
		public int read() throws IOException {
			final Closeable source = in; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
			System.out.println(source);
			return super.read();
		}
	}

	Closeable in;
}
// === end ===

// === case: inner_class_of_a_generic_class_inherited_warns ===
class InputPreferVarInnerClassOfAGenericClassInheritedWarnsSliceViolation {
	static class Outer<T> {
		final class Inner {
		}

		Inner inner() {
			return new Inner();
		}
	}

	static class Strings extends Outer<String> {
		void m() {
			final Inner mine = inner(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
			System.out.println(mine);
		}
	}
}
// === end ===

// === case: inner_class_of_a_generic_class_written_inside_a_class_nested_in_a_raw_subclass_warns ===
class InputPreferVarInnerClassOfAGenericClassWrittenInsideAClassNestedInARawSubclassWarnsSliceViolation {
	static class Outer<T> {
		final class Inner {
		}

		void run(Inner given) {
			new Outer() {
				void use() {
					new Object() {
						void nested() {
							Inner copy = given; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
							copy = new Outer<Integer>().new Inner();
							System.out.println(copy);
						}
					};
				}
			};
		}
	}
}
// === end ===

// === case: inner_class_of_a_generic_class_written_inside_a_raw_subclass_beside_another_declaring_class ===
class InputPreferVarInnerClassOfAGenericClassWrittenInsideARawSubclassBesideAnotherDeclaringClassSliceViolation {
	static class Outer<T> {
		final class Inner {
		}

		class Mid<U> {
			final class MidInner {
			}

			void run(Inner given, MidInner givenMid) {
				new Outer() {
					void use() {
						final Inner copy = given; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
						final MidInner kept = givenMid; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
						System.out.println(copy);
						System.out.println(kept);
					}
				};
				new Outer() {
					void use() {
						final MidInner kept = givenMid; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
						final Inner copy = given; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
						System.out.println(copy);
						System.out.println(kept);
					}
				};
			}
		}
	}
}
// === end ===

// === case: inner_class_of_a_generic_class_written_inside_a_raw_subclass_warns ===
class InputPreferVarInnerClassOfAGenericClassWrittenInsideARawSubclassWarnsSliceViolation {
	static class Outer<T> {
		final class Inner {
			T value() {
				return null;
			}
		}

		class Raw extends Outer {
			Inner held;
		}

		void run(Inner given, Raw raw) {
			new Outer() {
				void use() {
					Inner copy = given; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
					copy = new Outer<Integer>().new Inner();
					System.out.println(copy);
				}
			};
			final Inner held = raw.held; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
			System.out.println(held.value());
		}
	}
}
// === end ===

// === case: inner_class_of_a_generic_class_written_inside_a_subclass_of_its_own_type_converts ===
class InputPreferVarInnerClassOfAGenericClassWrittenInsideASubclassOfItsOwnTypeConvertsSliceViolation {
	static class Outer<T> {
		final class Inner {
		}

		class Typed extends Outer<T> {
			Inner held;
		}

		void run(Inner given, Typed typed) {
			new Outer<T>() {
				void use() {
					final Inner copy = given; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
					System.out.println(copy);
				}
			};
			new Object() {
				void use() {
					final Inner copy = given; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
					System.out.println(copy);
				}
			};
			final Inner held = typed.held; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
			System.out.println(held);
		}
	}
}
// === end ===

// === case: inner_class_of_a_generic_class_written_inside_a_subclass_with_an_unresolvable_supertype_warns ===
class InputPreferVarInnerClassOfAGenericClassWrittenInsideASubclassWithAnUnresolvableSupertypeWarnsSliceViolation {
	static class Outer<T> {
		final class Inner {
		}

		interface Marker extends MissingBase {
		}

		class Typed extends Outer<T> implements Marker {
			Inner held;
		}

		void run(Typed typed) {
			final Inner held = typed.held; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
			System.out.println(held);
		}
	}
}
// === end ===

// === case: inner_class_of_a_generic_class_written_inside_a_subclass_with_other_type_arguments_warns ===
class InputPreferVarInnerClassOfAGenericClassWrittenInsideASubclassWithOtherTypeArgumentsWarnsSliceViolation {
	static class Outer<T> {
		final class Inner {
		}

		void run() {
			new Outer<String>() {
				void use() {
					final Inner made = new Inner(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
					System.out.println(made);
				}
			};
		}
	}
}
// === end ===

// === case: inner_class_of_a_generic_class_written_inside_an_indirect_subclass_warns ===
class InputPreferVarInnerClassOfAGenericClassWrittenInsideAnIndirectSubclassWarnsSliceViolation {
	static class Outer<T> {
		final class Inner {
		}

		class Middle extends Outer<T> {
		}

		class Typed extends Middle {
			Inner held;
		}

		void run(Typed typed) {
			final Inner held = typed.held; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
			System.out.println(held);
		}
	}
}
// === end ===

// === case: inner_class_of_a_generic_class_written_inside_it_converts ===
class InputPreferVarInnerClassOfAGenericClassWrittenInsideItConvertsSliceViolation {
	static class Outer<T> {
		final class Inner {
		}

		Inner field = new Inner();

		Inner inner() {
			return new Inner();
		}

		void m() {
			final Inner called = inner(); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
			final Inner created = new Inner(); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
			final Inner read = field; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
			System.out.println(called);
			System.out.println(created);
			System.out.println(read);
		}
	}
}
// === end ===

// === case: inner_class_of_a_generic_class_written_raw_warns ===
class InputPreferVarInnerClassOfAGenericClassWrittenRawWarnsSliceViolation {
	static class Outer<T> {
		final class Inner {
			T value() {
				return null;
			}
		}

		Inner field = new Inner();

		Inner inner() {
			return new Inner();
		}
	}

	void m() {
		final Outer<String> strings = new Outer<>(); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		Outer.Inner raw = strings.inner(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		raw = new Outer<Integer>().inner();
		final Outer.Inner read = strings.field; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(raw.value());
		System.out.println(read.value());
	}
}
// === end ===

// === case: inner_class_of_a_generic_record_written_raw_warns ===
class InputPreferVarInnerClassOfAGenericRecordWrittenRawWarnsSliceViolation {
	record Pair<A>(A first) {
		final class Inner {
		}

		Inner inner() {
			return new Inner();
		}
	}

	void m(Pair<String> pair) {
		final Pair.Inner inner = pair.inner(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(inner);
	}
}
// === end ===

// === case: inner_class_of_a_non_generic_class_written_qualified_converts ===
class InputPreferVarInnerClassOfANonGenericClassWrittenQualifiedConvertsSliceViolation {
	class Plain {
		final class Inner {
		}

		Inner inner() {
			return new Inner();
		}
	}

	void m(Plain plain) {
		final Plain.Inner inner = plain.inner(); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		System.out.println(inner);
	}
}
// === end ===

// === case: inner_class_of_an_inner_class_of_a_generic_class_written_inside_it_converts ===
class InputPreferVarInnerClassOfAnInnerClassOfAGenericClassWrittenInsideItConvertsSliceViolation {
	static class Outer<T> {
		final class Inner {
			final class Deeper {
			}

			Deeper deeper() {
				return new Deeper();
			}

			void m() {
				final Deeper own = deeper(); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
				System.out.println(own);
			}
		}
	}
}
// === end ===

// === case: inner_class_of_an_inner_class_of_a_generic_class_written_raw_warns ===
class InputPreferVarInnerClassOfAnInnerClassOfAGenericClassWrittenRawWarnsSliceViolation {
	static class Outer<T> {
		final class Inner {
			final class Deeper {
			}

			Deeper deeper() {
				return new Deeper();
			}
		}
	}

	void m(Outer<String>.Inner typed) {
		final Outer.Inner.Deeper deeper = typed.deeper(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(deeper);
	}
}
// === end ===

// === case: raw_inner_of_generic_supertype_member_reads_its_erasure_warns ===
// imports: java.util.List
class InputPreferVarRawInnerOfGenericSupertypeMemberReadsItsErasureWarnsSliceViolation {
	static class Outer<T> {
		class Inner {
			List<String> field;

			List<String> names() {
				return null;
			}
		}
	}

	static class ParameterizedSub extends Outer<String>.Inner {
		ParameterizedSub(Outer<String> outer) {
			outer.super();
		}

		void m() {
			final List<String> names = names(); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
			final List<String> copy = field; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
			System.out.println(names);
			System.out.println(copy);
		}
	}

	static class RawSub extends Outer.Inner {
		RawSub(Outer<?> outer) {
			outer.super();
		}

		void m() {
			final List<String> names = names(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
			final List<String> copy = field; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
			System.out.println(names);
			System.out.println(copy);
		}
	}
}
// === end ===