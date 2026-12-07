package com.etk2000.checkstyle.inputs.testcodeannotations;

// === case: method_source_across_local_scope ===
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsMethodSourceAcrossLocalScopeSliceViolation {
	static final String SOURCE = "numbers";

	void m() {
		class Local {
			String[] numbers() {
				return new String[]{"a"};
			}

			String[] other() {
				return new String[]{"a"};
			}

			@MethodSource(SOURCE)
			@ParameterizedTest
			void test(@Nonnull String s) {}

			void use(@Nonnull String s) {}
		}

		System.out.println(new Local());
	}
}
// === end ===

// === case: method_source_class_level_constant ===
// imports: javax.annotation.CheckReturnValue
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsMethodSourceClassLevelConstantSliceViolation {
	@MethodSource(SOURCE)
	@ParameterizedClass
	static class Nested {
		static String[] numbers() {
			return new String[]{"a"};
		}

		@CheckReturnValue
		@Nonnull
		static String[] other() {
			return new String[]{"a"};
		}
	}

	static final String SOURCE = "numbers";
}
// === end ===

// === case: method_source_constant ===
// imports: javax.annotation.CheckReturnValue
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsMethodSourceConstantSliceViolation {
	static final String SOURCE = "numbers";

	static String[] numbers() {
		return new String[]{"a"};
	}

	@CheckReturnValue
	@Nonnull
	static String[] other() {
		return new String[]{"a"};
	}

	@MethodSource(SOURCE)
	@ParameterizedTest
	void test(@Nonnull String s) {}
}
// === end ===

// === case: method_source_constant_after_class_prefix ===
// imports: javax.annotation.CheckReturnValue
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsMethodSourceConstantAfterClassPrefixSliceViolation {
	static final String NAME = "numbers";

	static String[] numbers() {
		return new String[]{"a"};
	}

	@CheckReturnValue
	@Nonnull
	static String[] other() {
		return new String[]{"a"};
	}

	@MethodSource("com.example.Other#" + NAME)
	@ParameterizedTest
	void test(@Nonnull String s) {}
}
// === end ===

// === case: method_source_constant_chain ===
// imports: javax.annotation.CheckReturnValue
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsMethodSourceConstantChainSliceViolation {
	static final String BASE = "num";
	static final String SOURCE = BASE + "bers";

	static String[] numbers() {
		return new String[]{"a"};
	}

	@CheckReturnValue
	@Nonnull
	static String[] other() {
		return new String[]{"a"};
	}

	@MethodSource(SOURCE)
	@ParameterizedTest
	void test(@Nonnull String s) {}
}
// === end ===

// === case: method_source_constant_concatenation ===
// imports: javax.annotation.CheckReturnValue
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsMethodSourceConstantConcatenationSliceViolation {
	static final String BASE = "num";

	static String[] numbers() {
		return new String[]{"a"};
	}

	@CheckReturnValue
	@Nonnull
	static String[] other() {
		return new String[]{"a"};
	}

	@MethodSource(BASE + "bers")
	@ParameterizedTest
	void test(@Nonnull String s) {}
}
// === end ===

// === case: method_source_constant_in_array ===
// imports: javax.annotation.CheckReturnValue
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsMethodSourceConstantInArraySliceViolation {
	static final String SOURCE = "numbers";

	static String[] numbers() {
		return new String[]{"a"};
	}

	@CheckReturnValue
	@Nonnull
	static String[] other() {
		return new String[]{"a"};
	}

	static String[] second() {
		return new String[]{"a"};
	}

	@MethodSource({SOURCE, "second"})
	@ParameterizedTest
	void test(@Nonnull String s) {}
}
// === end ===

// === case: method_source_declared_beside_supertype ===
// imports: javax.annotation.CheckReturnValue
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsMethodSourceDeclaredBesideSupertypeSliceViolation {
	static class Inner extends Base {
		static final String SOURCE = "numbers";

		static String[] numbers() {
			return new String[]{"a"};
		}

		@CheckReturnValue
		@Nonnull
		static String[] other() {
			return new String[]{"a"};
		}

		@MethodSource(SOURCE)
		@ParameterizedTest
		void test(@Nonnull String s) {}
	}
}
// === end ===

// === case: method_source_empty_constant ===
// imports: javax.annotation.CheckReturnValue
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsMethodSourceEmptyConstantSliceViolation {
	static final String EMPTY = "";

	@CheckReturnValue
	@Nonnull
	static String[] other() {
		return new String[]{"a"};
	}

	static String[] test() {
		return new String[]{"a"};
	}

	@MethodSource(EMPTY)
	@ParameterizedTest
	void test(@Nonnull String s) {}
}
// === end ===

// === case: method_source_in_local_class_declared ===
// imports: javax.annotation.CheckReturnValue
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsMethodSourceInLocalClassDeclaredSliceViolation {
	void m() {
		class Local {
			final String source = "numbers";

			String[] numbers() {
				return new String[]{"a"};
			}

			@CheckReturnValue
			@Nonnull
			String[] other() {
				return new String[]{"a"};
			}

			@MethodSource(source)
			@ParameterizedTest
			void test(@Nonnull String s) {}
		}

		System.out.println(new Local());
	}
}
// === end ===

// === case: method_source_inherited_may_shadow ===
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsMethodSourceInheritedMayShadowSliceViolation {
	static class Inner extends Base {
		static String[] numbers() {
			return new String[]{"a"};
		}

		static String[] other() {
			return new String[]{"a"};
		}

		@MethodSource(SOURCE)
		@ParameterizedTest
		void test(@Nonnull String s) {}

		void use(@Nonnull String s) {}
	}

	static final String SOURCE = "numbers";
}
// === end ===

// === case: method_source_instance_constant ===
// imports: javax.annotation.CheckReturnValue
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsMethodSourceInstanceConstantSliceViolation {
	static String[] numbers() {
		return new String[]{"a"};
	}

	@CheckReturnValue
	@Nonnull
	static String[] other() {
		return new String[]{"a"};
	}

	final String source = "numbers";

	@MethodSource(source)
	@ParameterizedTest
	void test(@Nonnull String s) {}
}
// === end ===

// === case: method_source_literal_concatenation ===
// imports: javax.annotation.CheckReturnValue
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsMethodSourceLiteralConcatenationSliceViolation {
	static String[] numbers() {
		return new String[]{"a"};
	}

	@CheckReturnValue
	@Nonnull
	static String[] other() {
		return new String[]{"a"};
	}

	@MethodSource("num" + "bers")
	@ParameterizedTest
	void test(@Nonnull String s) {}
}
// === end ===

// === case: method_source_non_string_operand ===
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsMethodSourceNonStringOperandSliceViolation {
	static String[] numbers1() {
		return new String[]{"a"};
	}

	static String[] other() {
		return new String[]{"a"};
	}

	@MethodSource("numbers" + 1)
	@ParameterizedTest
	void test(@Nonnull String s) {}

	void use(@Nonnull String s) {}
}
// === end ===

// === case: method_source_parenthesized ===
// imports: javax.annotation.CheckReturnValue
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsMethodSourceParenthesizedSliceViolation {
	static final String SOURCE = "numbers";

	static String[] numbers() {
		return new String[]{"a"};
	}

	@CheckReturnValue
	@Nonnull
	static String[] other() {
		return new String[]{"a"};
	}

	@MethodSource((SOURCE))
	@ParameterizedTest
	void test(@Nonnull String s) {}
}
// === end ===

// === case: method_source_qualified_ambiguous ===
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsMethodSourceQualifiedAmbiguousSliceViolation {
	static class Holder {
		static final String SOURCE = "first";
	}

	static class Inner {
		static class Holder {
			static final String SOURCE = "numbers";
		}

		static String[] numbers() {
			return new String[]{"a"};
		}

		static String[] other() {
			return new String[]{"a"};
		}

		@MethodSource(Holder.SOURCE)
		@ParameterizedTest
		void test(@Nonnull String s) {}

		void use(@Nonnull String s) {}
	}
}
// === end ===

// === case: method_source_qualified_constant ===
// imports: javax.annotation.CheckReturnValue
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsMethodSourceQualifiedConstantSliceViolation {
	static class Holder {
		static final String SOURCE = "numbers";
	}

	static String[] numbers() {
		return new String[]{"a"};
	}

	@CheckReturnValue
	@Nonnull
	static String[] other() {
		return new String[]{"a"};
	}

	@MethodSource(Holder.SOURCE)
	@ParameterizedTest
	void test(@Nonnull String s) {}
}
// === end ===

// === case: method_source_qualified_external ===
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsMethodSourceQualifiedExternalSliceViolation {
	static String[] numbers() {
		return new String[]{"a"};
	}

	@MethodSource(Sources.NUMBERS)
	@ParameterizedTest
	void test(@Nonnull String s) {}

	void use(@Nonnull String s) {}
}
// === end ===

// === case: method_source_unresolved_constant ===
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsMethodSourceUnresolvedConstantSliceViolation {
	static String[] numbers() {
		return new String[]{"a"};
	}

	static String[] other() {
		return new String[]{"a"};
	}

	@Nonnull
	String text;

	InputTestCodeAnnotationsMethodSourceUnresolvedConstantSliceViolation(@Nonnull String text) {
		this.text = text;
	}

	@MethodSource(UNDECLARED)
	@ParameterizedTest
	void test(@Nonnull String s) {}

	void use(@Nonnull String s) {}
}
// === end ===

// === case: method_source_unresolved_known_suffix ===
// imports: javax.annotation.CheckReturnValue
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsMethodSourceUnresolvedKnownSuffixSliceViolation {
	@CheckReturnValue
	@Nonnull
	static String[] numberCase() {
		return new String[]{"a"};
	}

	static String[] numberCases() {
		return new String[]{"a"};
	}

	@MethodSource(PREFIX + "Cases")
	@ParameterizedTest
	void test(@Nonnull String s) {}
}
// === end ===

// === case: method_source_unresolved_suffix_with_delimiter ===
// imports: javax.annotation.Nonnull
class InputTestCodeAnnotationsMethodSourceUnresolvedSuffixWithDelimiterSliceViolation {
	static String[] other() {
		return new String[]{"a"};
	}

	@MethodSource(PREFIX + "(int)")
	@ParameterizedTest
	void test(@Nonnull String s) {}

	void use(@Nonnull String s) {}
}
// === end ===