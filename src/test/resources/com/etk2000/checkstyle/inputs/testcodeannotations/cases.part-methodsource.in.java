package com.etk2000.checkstyle.inputs.testcodeannotations;

// === case: method_source_across_local_scope ===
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

			void use(String s) {} // violation: Parameter 's' of method 'use' must be annotated as non-null or nullable.
		}

		System.out.println(new Local());
	}
}
// === end ===

// === case: method_source_class_level_constant ===
class InputTestCodeAnnotationsMethodSourceClassLevelConstantSliceViolation {
	@MethodSource(SOURCE)
	@ParameterizedClass
	static class Nested {
		static String[] numbers() {
			return new String[]{"a"};
		}

		static String[] other() { // violation: Method 'other' returns a value without side effects, so it must be annotated with '@CheckReturnValue' or '@CheckResult'. // violation: Return type of method 'other' must be annotated as non-null or nullable.
			return new String[]{"a"};
		}
	}

	static final String SOURCE = "numbers";
}
// === end ===

// === case: method_source_constant ===
class InputTestCodeAnnotationsMethodSourceConstantSliceViolation {
	static final String SOURCE = "numbers";

	static String[] numbers() {
		return new String[]{"a"};
	}

	static String[] other() { // violation: Method 'other' returns a value without side effects, so it must be annotated with '@CheckReturnValue' or '@CheckResult'. // violation: Return type of method 'other' must be annotated as non-null or nullable.
		return new String[]{"a"};
	}

	@MethodSource(SOURCE)
	@ParameterizedTest
	void test(@Nonnull String s) {}
}
// === end ===

// === case: method_source_constant_after_class_prefix ===
class InputTestCodeAnnotationsMethodSourceConstantAfterClassPrefixSliceViolation {
	static final String NAME = "numbers";

	static String[] numbers() {
		return new String[]{"a"};
	}

	static String[] other() { // violation: Method 'other' returns a value without side effects, so it must be annotated with '@CheckReturnValue' or '@CheckResult'. // violation: Return type of method 'other' must be annotated as non-null or nullable.
		return new String[]{"a"};
	}

	@MethodSource("com.example.Other#" + NAME)
	@ParameterizedTest
	void test(@Nonnull String s) {}
}
// === end ===

// === case: method_source_constant_chain ===
class InputTestCodeAnnotationsMethodSourceConstantChainSliceViolation {
	static final String BASE = "num";
	static final String SOURCE = BASE + "bers";

	static String[] numbers() {
		return new String[]{"a"};
	}

	static String[] other() { // violation: Method 'other' returns a value without side effects, so it must be annotated with '@CheckReturnValue' or '@CheckResult'. // violation: Return type of method 'other' must be annotated as non-null or nullable.
		return new String[]{"a"};
	}

	@MethodSource(SOURCE)
	@ParameterizedTest
	void test(@Nonnull String s) {}
}
// === end ===

// === case: method_source_constant_concatenation ===
class InputTestCodeAnnotationsMethodSourceConstantConcatenationSliceViolation {
	static final String BASE = "num";

	static String[] numbers() {
		return new String[]{"a"};
	}

	static String[] other() { // violation: Method 'other' returns a value without side effects, so it must be annotated with '@CheckReturnValue' or '@CheckResult'. // violation: Return type of method 'other' must be annotated as non-null or nullable.
		return new String[]{"a"};
	}

	@MethodSource(BASE + "bers")
	@ParameterizedTest
	void test(@Nonnull String s) {}
}
// === end ===

// === case: method_source_constant_in_array ===
class InputTestCodeAnnotationsMethodSourceConstantInArraySliceViolation {
	static final String SOURCE = "numbers";

	static String[] numbers() {
		return new String[]{"a"};
	}

	static String[] other() { // violation: Method 'other' returns a value without side effects, so it must be annotated with '@CheckReturnValue' or '@CheckResult'. // violation: Return type of method 'other' must be annotated as non-null or nullable.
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
class InputTestCodeAnnotationsMethodSourceDeclaredBesideSupertypeSliceViolation {
	static class Inner extends Base {
		static final String SOURCE = "numbers";

		static String[] numbers() {
			return new String[]{"a"};
		}

		static String[] other() { // violation: Method 'other' returns a value without side effects, so it must be annotated with '@CheckReturnValue' or '@CheckResult'. // violation: Return type of method 'other' must be annotated as non-null or nullable.
			return new String[]{"a"};
		}

		@MethodSource(SOURCE)
		@ParameterizedTest
		void test(@Nonnull String s) {}
	}
}
// === end ===

// === case: method_source_empty_constant ===
class InputTestCodeAnnotationsMethodSourceEmptyConstantSliceViolation {
	static final String EMPTY = "";

	static String[] other() { // violation: Method 'other' returns a value without side effects, so it must be annotated with '@CheckReturnValue' or '@CheckResult'. // violation: Return type of method 'other' must be annotated as non-null or nullable.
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
class InputTestCodeAnnotationsMethodSourceInLocalClassDeclaredSliceViolation {
	void m() {
		class Local {
			final String source = "numbers";

			String[] numbers() {
				return new String[]{"a"};
			}

			String[] other() { // violation: Method 'other' returns a value without side effects, so it must be annotated with '@CheckReturnValue' or '@CheckResult'. // violation: Return type of method 'other' must be annotated as non-null or nullable.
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

		void use(String s) {} // violation: Parameter 's' of method 'use' must be annotated as non-null or nullable.
	}

	static final String SOURCE = "numbers";
}
// === end ===

// === case: method_source_instance_constant ===
class InputTestCodeAnnotationsMethodSourceInstanceConstantSliceViolation {
	static String[] numbers() {
		return new String[]{"a"};
	}

	static String[] other() { // violation: Method 'other' returns a value without side effects, so it must be annotated with '@CheckReturnValue' or '@CheckResult'. // violation: Return type of method 'other' must be annotated as non-null or nullable.
		return new String[]{"a"};
	}

	final String source = "numbers";

	@MethodSource(source)
	@ParameterizedTest
	void test(@Nonnull String s) {}
}
// === end ===

// === case: method_source_literal_concatenation ===
class InputTestCodeAnnotationsMethodSourceLiteralConcatenationSliceViolation {
	static String[] numbers() {
		return new String[]{"a"};
	}

	static String[] other() { // violation: Method 'other' returns a value without side effects, so it must be annotated with '@CheckReturnValue' or '@CheckResult'. // violation: Return type of method 'other' must be annotated as non-null or nullable.
		return new String[]{"a"};
	}

	@MethodSource("num" + "bers")
	@ParameterizedTest
	void test(@Nonnull String s) {}
}
// === end ===

// === case: method_source_non_string_operand ===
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

	void use(String s) {} // violation: Parameter 's' of method 'use' must be annotated as non-null or nullable.
}
// === end ===

// === case: method_source_parenthesized ===
class InputTestCodeAnnotationsMethodSourceParenthesizedSliceViolation {
	static final String SOURCE = "numbers";

	static String[] numbers() {
		return new String[]{"a"};
	}

	static String[] other() { // violation: Method 'other' returns a value without side effects, so it must be annotated with '@CheckReturnValue' or '@CheckResult'. // violation: Return type of method 'other' must be annotated as non-null or nullable.
		return new String[]{"a"};
	}

	@MethodSource((SOURCE))
	@ParameterizedTest
	void test(@Nonnull String s) {}
}
// === end ===

// === case: method_source_qualified_ambiguous ===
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

		void use(String s) {} // violation: Parameter 's' of method 'use' must be annotated as non-null or nullable.
	}
}
// === end ===

// === case: method_source_qualified_constant ===
class InputTestCodeAnnotationsMethodSourceQualifiedConstantSliceViolation {
	static class Holder {
		static final String SOURCE = "numbers";
	}

	static String[] numbers() {
		return new String[]{"a"};
	}

	static String[] other() { // violation: Method 'other' returns a value without side effects, so it must be annotated with '@CheckReturnValue' or '@CheckResult'. // violation: Return type of method 'other' must be annotated as non-null or nullable.
		return new String[]{"a"};
	}

	@MethodSource(Holder.SOURCE)
	@ParameterizedTest
	void test(@Nonnull String s) {}
}
// === end ===

// === case: method_source_qualified_external ===
class InputTestCodeAnnotationsMethodSourceQualifiedExternalSliceViolation {
	static String[] numbers() {
		return new String[]{"a"};
	}

	@MethodSource(Sources.NUMBERS)
	@ParameterizedTest
	void test(@Nonnull String s) {}

	void use(String s) {} // violation: Parameter 's' of method 'use' must be annotated as non-null or nullable.
}
// === end ===

// === case: method_source_unresolved_constant ===
class InputTestCodeAnnotationsMethodSourceUnresolvedConstantSliceViolation {
	static String[] numbers() {
		return new String[]{"a"};
	}

	static String[] other() {
		return new String[]{"a"};
	}

	String text; // violation: Field 'text' must be annotated as non-null or nullable.

	InputTestCodeAnnotationsMethodSourceUnresolvedConstantSliceViolation(String text) { // violation: Parameter 'text' of constructor 'InputTestCodeAnnotationsMethodSourceUnresolvedConstantSliceViolation' must be annotated as non-null or nullable.
		this.text = text;
	}

	@MethodSource(UNDECLARED)
	@ParameterizedTest
	void test(String s) {} // violation: Parameter 's' of method 'test' must be annotated as non-null or nullable.

	void use(String s) {} // violation: Parameter 's' of method 'use' must be annotated as non-null or nullable.
}
// === end ===

// === case: method_source_unresolved_known_suffix ===
class InputTestCodeAnnotationsMethodSourceUnresolvedKnownSuffixSliceViolation {
	static String[] numberCase() { // violation: Method 'numberCase' returns a value without side effects, so it must be annotated with '@CheckReturnValue' or '@CheckResult'. // violation: Return type of method 'numberCase' must be annotated as non-null or nullable.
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
class InputTestCodeAnnotationsMethodSourceUnresolvedSuffixWithDelimiterSliceViolation {
	static String[] other() {
		return new String[]{"a"};
	}

	@MethodSource(PREFIX + "(int)")
	@ParameterizedTest
	void test(@Nonnull String s) {}

	void use(String s) {} // violation: Parameter 's' of method 'use' must be annotated as non-null or nullable.
}
// === end ===