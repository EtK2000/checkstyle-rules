package com.etk2000.checkstyle.inputs.fieldsorting;

// === case: enum_constant_bare_forward_read_after_runner_warns ===
enum InputFieldSortingEnumConstantBareForwardReadAfterRunnerWarnsSliceViolation {
	MID(null, Integer.parseInt("1")),
	ZED(new Object() { // violation (warning): Enum constant 'ZED' should appear after 'ALPHA' (dependency order).
		final Object parent = ALPHA;
	}, 0),
	ALPHA(null, 0); // violation (warning): Enum constant 'ALPHA' should appear before 'ZED' (alphabetical order).

	InputFieldSortingEnumConstantBareForwardReadAfterRunnerWarnsSliceViolation(Object parent, int id) {
	}
}
// === end ===

// === case: enum_constant_bare_forward_read_by_a_runner_keeps_its_place_warns ===
enum InputFieldSortingEnumConstantBareForwardReadByARunnerKeepsItsPlaceWarnsSliceViolation {
	ZED(null, 0),
	YEW(null, 0), // violation (warning): Enum constant 'YEW' should appear before 'ZED' (alphabetical order).
	BETA(new Object() { // violation (warning): Enum constant 'BETA' should appear after 'ALPHA' (dependency order). // violation (warning): Enum constant 'BETA' should appear before 'YEW' (alphabetical order).
		final Object parent = ALPHA;
	}, Integer.parseInt("1")),
	ALPHA(null, 0); // violation (warning): Enum constant 'ALPHA' should appear before 'BETA' (alphabetical order).

	InputFieldSortingEnumConstantBareForwardReadByARunnerKeepsItsPlaceWarnsSliceViolation(Object parent, int id) {
	}
}
// === end ===

// === case: enum_constant_bare_forward_read_warns ===
enum InputFieldSortingEnumConstantBareForwardReadWarnsSliceViolation {
	ZED(new Object() { // violation (warning): Enum constant 'ZED' should appear after 'ALPHA' (dependency order).
		final Object parent = ALPHA;
	}),
	ALPHA(null); // violation (warning): Enum constant 'ALPHA' should appear before 'ZED' (alphabetical order).

	InputFieldSortingEnumConstantBareForwardReadWarnsSliceViolation(Object parent) {
	}
}
// === end ===

// === case: enum_constant_bodies_with_fields_warns ===
enum InputFieldSortingEnumConstantBodiesWithFieldsWarnsSliceViolation {
	ZETA {
		final int depth = 2;
	},
	ALPHA { // violation (warning): Enum constant 'ALPHA' should appear before 'ZETA' (alphabetical order).
		final int width = 1;
	}
}
// === end ===

// === case: enum_constant_body_static_constant_warns ===
enum InputFieldSortingEnumConstantBodyStaticConstantWarnsSliceViolation {
	ZETA {
		static final int DEPTH = 2;
	},
	ALPHA { // violation (warning): Enum constant 'ALPHA' should appear before 'ZETA' (alphabetical order).
		static final int WIDTH = 1;
	}
}
// === end ===

// === case: enum_constant_order_unobserved_by_a_maps_values_warns ===
enum InputFieldSortingEnumConstantOrderUnobservedByAMapsValuesWarnsSliceViolation {
	ZETA,
	ALPHA; // violation (warning): Enum constant 'ALPHA' should appear before 'ZETA' (alphabetical order).

	static final Object V = java.util.Map.of(1, 2).values();
}
// === end ===

// === case: enum_constant_order_unobserved_by_its_methods_warns ===
enum InputFieldSortingEnumConstantOrderUnobservedByItsMethodsWarnsSliceViolation {
	LOW,
	HIGH; // violation (warning): Enum constant 'HIGH' should appear before 'LOW' (alphabetical order).

	String label() {
		return name();
	}
}
// === end ===

// === case: enum_constant_reads_earlier_constant_qualified_warns ===
enum InputFieldSortingEnumConstantReadsEarlierConstantQualifiedWarnsSliceViolation {
	ROOT(null),
	ELECTRONICS(InputFieldSortingEnumConstantReadsEarlierConstantQualifiedWarnsSliceViolation.ROOT), // violation (warning): Enum constant 'ELECTRONICS' should appear before 'ROOT' (alphabetical order).
	BOOKS(InputFieldSortingEnumConstantReadsEarlierConstantQualifiedWarnsSliceViolation.ROOT); // violation (warning): Enum constant 'BOOKS' should appear before 'ELECTRONICS' (alphabetical order).

	private final InputFieldSortingEnumConstantReadsEarlierConstantQualifiedWarnsSliceViolation parent;

	InputFieldSortingEnumConstantReadsEarlierConstantQualifiedWarnsSliceViolation(InputFieldSortingEnumConstantReadsEarlierConstantQualifiedWarnsSliceViolation parent) {
		this.parent = parent;
	}
}
// === end ===

// === case: enum_constant_reads_earlier_constant_warns ===
enum InputFieldSortingEnumConstantReadsEarlierConstantWarnsSliceViolation {
	ROOT(null),
	ELECTRONICS(ROOT), // violation (warning): Enum constant 'ELECTRONICS' should appear before 'ROOT' (alphabetical order).
	BOOKS(ROOT); // violation (warning): Enum constant 'BOOKS' should appear before 'ELECTRONICS' (alphabetical order).

	private final InputFieldSortingEnumConstantReadsEarlierConstantWarnsSliceViolation parent;

	InputFieldSortingEnumConstantReadsEarlierConstantWarnsSliceViolation(InputFieldSortingEnumConstantReadsEarlierConstantWarnsSliceViolation parent) {
		this.parent = parent;
	}
}
// === end ===

// === case: enum_constant_reads_nothing_warns ===
enum InputFieldSortingEnumConstantReadsNothingWarnsSliceViolation {
	ROOT(null),
	ELECTRONICS(null), // violation (warning): Enum constant 'ELECTRONICS' should appear before 'ROOT' (alphabetical order).
	BOOKS(null); // violation (warning): Enum constant 'BOOKS' should appear before 'ELECTRONICS' (alphabetical order).

	private final InputFieldSortingEnumConstantReadsNothingWarnsSliceViolation parent;

	InputFieldSortingEnumConstantReadsNothingWarnsSliceViolation(InputFieldSortingEnumConstantReadsNothingWarnsSliceViolation parent) {
		this.parent = parent;
	}
}
// === end ===

// === case: enum_order_kept_body_static_field_running_code_warns ===
enum InputFieldSortingEnumOrderKeptBodyStaticFieldRunningCodeWarnsSliceViolation {
	ZETA {
		static final Object TAG = System.getProperty("zeta");
	},
	ALPHA { // violation (warning): Enum constant 'ALPHA' should appear before 'ZETA' (alphabetical order).
		static final Object TAG = System.getProperty("alpha");
	}
}
// === end ===

// === case: enum_order_kept_body_static_initializer_warns ===
enum InputFieldSortingEnumOrderKeptBodyStaticInitializerWarnsSliceViolation {
	ZETA {
		static {
			System.out.println("zeta");
		}
	},
	ALPHA { // violation (warning): Enum constant 'ALPHA' should appear before 'ZETA' (alphabetical order).
		static {
			System.out.println("alpha");
		}
	}
}
// === end ===

// === case: enum_order_kept_compare_to_in_method_warns ===
enum InputFieldSortingEnumOrderKeptCompareToInMethodWarnsSliceViolation {
	LOW,
	HIGH; // violation (warning): Enum constant 'HIGH' should appear before 'LOW' (alphabetical order).

	boolean atLeast(InputFieldSortingEnumOrderKeptCompareToInMethodWarnsSliceViolation other) {
		return compareTo(other) >= 0;
	}
}
// === end ===

// === case: enum_order_kept_constant_body_method_reads_later_constant_warns ===
enum InputFieldSortingEnumOrderKeptConstantBodyMethodReadsLaterConstantWarnsSliceViolation {
	ZED {
		@Override
		Object next() {
			return ALPHA;
		}
	},
	ALPHA; // violation (warning): Enum constant 'ALPHA' should appear before 'ZED' (alphabetical order).

	Object next() {
		return null;
	}
}
// === end ===

// === case: enum_order_kept_constant_qualified_forward_read_warns ===
enum InputFieldSortingEnumOrderKeptConstantQualifiedForwardReadWarnsSliceViolation {
	ZED(new Object() {
		final Object parent = InputFieldSortingEnumOrderKeptConstantQualifiedForwardReadWarnsSliceViolation.ALPHA;
	}),
	ALPHA(null); // violation (warning): Enum constant 'ALPHA' should appear before 'ZED' (alphabetical order).

	InputFieldSortingEnumOrderKeptConstantQualifiedForwardReadWarnsSliceViolation(Object parent) {
	}
}
// === end ===

// === case: enum_order_kept_constant_reads_earlier_constant_warns ===
enum InputFieldSortingEnumOrderKeptConstantReadsEarlierConstantWarnsSliceViolation {
	ROOT(null),
	BOOKS(ROOT); // violation (warning): Enum constant 'BOOKS' should appear before 'ROOT' (alphabetical order).

	private final InputFieldSortingEnumOrderKeptConstantReadsEarlierConstantWarnsSliceViolation parent;

	InputFieldSortingEnumOrderKeptConstantReadsEarlierConstantWarnsSliceViolation(InputFieldSortingEnumOrderKeptConstantReadsEarlierConstantWarnsSliceViolation parent) {
		this.parent = parent;
	}
}
// === end ===

// === case: enum_order_kept_constructor_registers_warns ===
enum InputFieldSortingEnumOrderKeptConstructorRegistersWarnsSliceViolation {
	TITLE("Title"),
	AUTHOR("Author"); // violation (warning): Enum constant 'AUTHOR' should appear before 'TITLE' (alphabetical order).

	private final int index;

	InputFieldSortingEnumOrderKeptConstructorRegistersWarnsSliceViolation(String header) {
		index = header.length();
	}
}
// === end ===

// === case: enum_order_kept_enum_map_warns ===
enum InputFieldSortingEnumOrderKeptEnumMapWarnsSliceViolation {
	ZETA,
	ALPHA; // violation (warning): Enum constant 'ALPHA' should appear before 'ZETA' (alphabetical order).

	static final Object LABELS = new java.util.EnumMap<InputFieldSortingEnumOrderKeptEnumMapWarnsSliceViolation, String>(InputFieldSortingEnumOrderKeptEnumMapWarnsSliceViolation.class);
}
// === end ===

// === case: enum_order_kept_enum_set_complement_warns ===
enum InputFieldSortingEnumOrderKeptEnumSetComplementWarnsSliceViolation {
	ZETA,
	ALPHA; // violation (warning): Enum constant 'ALPHA' should appear before 'ZETA' (alphabetical order).

	static final Object REST = java.util.EnumSet.complementOf(java.util.EnumSet.of(ZETA));
}
// === end ===

// === case: enum_order_kept_enum_set_copy_warns ===
enum InputFieldSortingEnumOrderKeptEnumSetCopyWarnsSliceViolation {
	ZETA,
	ALPHA; // violation (warning): Enum constant 'ALPHA' should appear before 'ZETA' (alphabetical order).

	static final Object SOME = java.util.EnumSet.copyOf(java.util.List.of(ZETA, ALPHA));
}
// === end ===

// === case: enum_order_kept_enum_set_of_warns ===
enum InputFieldSortingEnumOrderKeptEnumSetOfWarnsSliceViolation {
	ZETA,
	ALPHA; // violation (warning): Enum constant 'ALPHA' should appear before 'ZETA' (alphabetical order).

	static final Object SOME = java.util.EnumSet.of(ZETA, ALPHA);
}
// === end ===

// === case: enum_order_kept_get_enum_constants_warns ===
enum InputFieldSortingEnumOrderKeptGetEnumConstantsWarnsSliceViolation {
	ZETA,
	ALPHA; // violation (warning): Enum constant 'ALPHA' should appear before 'ZETA' (alphabetical order).

	static final Object FIRST = InputFieldSortingEnumOrderKeptGetEnumConstantsWarnsSliceViolation.class.getEnumConstants()[0];
}
// === end ===

// === case: enum_order_kept_jdk_call_in_args_warns ===
enum InputFieldSortingEnumOrderKeptJdkCallInArgsWarnsSliceViolation {
	B(Math.max(1, 2)),
	A(3); // violation (warning): Enum constant 'A' should appear before 'B' (alphabetical order).

	InputFieldSortingEnumOrderKeptJdkCallInArgsWarnsSliceViolation(int value) {
	}
}
// === end ===

// === case: enum_order_kept_natural_order_warns ===
enum InputFieldSortingEnumOrderKeptNaturalOrderWarnsSliceViolation {
	ZETA,
	ALPHA; // violation (warning): Enum constant 'ALPHA' should appear before 'ZETA' (alphabetical order).

	static final Object ORDER = java.util.Comparator.naturalOrder();
}
// === end ===

// === case: enum_order_kept_nested_parens_call_in_args_warns ===
enum InputFieldSortingEnumOrderKeptNestedParensCallInArgsWarnsSliceViolation {
	B(foo(1, 2)),
	A(3); // violation (warning): Enum constant 'A' should appear before 'B' (alphabetical order).

	static int foo(int a, int b) {
		return a + b;
	}

	InputFieldSortingEnumOrderKeptNestedParensCallInArgsWarnsSliceViolation(int value) {
	}
}
// === end ===

// === case: enum_order_kept_own_qualified_values_warns ===
enum InputFieldSortingEnumOrderKeptOwnQualifiedValuesWarnsSliceViolation {
	ZETA,
	ALPHA; // violation (warning): Enum constant 'ALPHA' should appear before 'ZETA' (alphabetical order).

	static final Object LAST = InputFieldSortingEnumOrderKeptOwnQualifiedValuesWarnsSliceViolation.values()[1];
}
// === end ===

// === case: enum_order_kept_sorted_warns ===
enum InputFieldSortingEnumOrderKeptSortedWarnsSliceViolation {
	ZETA,
	ALPHA; // violation (warning): Enum constant 'ALPHA' should appear before 'ZETA' (alphabetical order).

	static final Object FIRST = java.util.stream.Stream.of(ZETA, ALPHA).sorted().findFirst();
}
// === end ===

// === case: enum_order_kept_tree_set_warns ===
enum InputFieldSortingEnumOrderKeptTreeSetWarnsSliceViolation {
	ZETA,
	ALPHA; // violation (warning): Enum constant 'ALPHA' should appear before 'ZETA' (alphabetical order).

	static final Object SET = new java.util.TreeSet<>(java.util.List.of(ZETA, ALPHA));
}
// === end ===

// === case: enum_order_kept_values_in_static_field_warns ===
enum InputFieldSortingEnumOrderKeptValuesInStaticFieldWarnsSliceViolation {
	DEBUG,
	INFO,
	WARN,
	ERROR; // violation (warning): Enum constant 'ERROR' should appear before 'WARN' (alphabetical order).

	static final InputFieldSortingEnumOrderKeptValuesInStaticFieldWarnsSliceViolation DEFAULT = values()[1];
}
// === end ===

// === case: enum_pin_constrained_warns ===
enum InputFieldSortingEnumPinConstrainedWarnsSliceViolation {
	ZETA(Integer.parseInt("1")),
	BETA(2), // violation (warning): Enum constant 'BETA' should appear before 'ZETA' (alphabetical order).
	ALPHA(3); // violation (warning): Enum constant 'ALPHA' should appear before 'BETA' (alphabetical order).

	InputFieldSortingEnumPinConstrainedWarnsSliceViolation(int value) {
	}
}
// === end ===

// === case: enum_pin_runner_kept_last_warns ===
enum InputFieldSortingEnumPinRunnerKeptLastWarnsSliceViolation {
	BETA(2),
	ALPHA(3), // violation (warning): Enum constant 'ALPHA' should appear before 'BETA' (alphabetical order).
	ZETA(Integer.parseInt("1"));

	InputFieldSortingEnumPinRunnerKeptLastWarnsSliceViolation(int value) {
	}
}
// === end ===

// === case: enumconstant_annotated_after_previous ===
enum InputFieldSortingEnumConstantAnnotatedAfterPreviousSliceViolation {
	ZETA, @Deprecated ALPHA // violation: Enum constant 'ALPHA' must be on its own line. // violation (warning): Enum constant 'ALPHA' should appear before 'ZETA' (alphabetical order).
}
// === end ===

// === case: enumconstant_annotated_after_previous_comment ===
enum InputFieldSortingEnumConstantAnnotatedAfterPreviousCommentSliceViolation {
	ZETA, /* mid */ @Deprecated ALPHA // violation: Enum constant 'ALPHA' must be on its own line. // violation (warning): Enum constant 'ALPHA' should appear before 'ZETA' (alphabetical order).
}
// === end ===

// === case: enumconstant_annotated_same_line ===
enum InputFieldSortingEnumConstantAnnotatedSameLineSliceViolation {
	@Deprecated ZETA,
	ALPHA // violation (warning): Enum constant 'ALPHA' should appear before 'ZETA' (alphabetical order).
}
// === end ===

// === case: enumconstant_annotated_same_line_leading_comment ===
enum InputFieldSortingEnumConstantAnnotatedSameLineLeadingCommentSliceViolation {
	/* keep */ @Deprecated ZETA,
	ALPHA // violation (warning): Enum constant 'ALPHA' should appear before 'ZETA' (alphabetical order).
}
// === end ===

// === case: enumconstant_basic ===
enum InputFieldSortingEnumConstantBasicSliceViolation {
	ZEBRA,
	ALPHA; // violation (warning): Enum constant 'ALPHA' should appear before 'ZEBRA' (alphabetical order).

	static final int MAX = 10;
	static final int MIN = 1;
}

@SuppressWarnings("FieldSorting")
enum InputFieldSortingEnumConstantViolationSuppressedSibling {
	ZEBRA,
	ALPHA
}
// === end ===

// === case: enumconstant_body_with_text_block ===
enum InputFieldSortingEnumConstantBodyWithTextBlockSliceViolation {
	INSTANCE {
		String docs = """
				contains ; and } fake terminators
				second line
				""";
		String name;
		int count; // violation: Field 'count' (type 'int') must appear before 'name' (type 'String').
	}
}
// === end ===

// === case: enumconstant_inner ===
class InputFieldSortingEnumConstantInnerSliceViolation {
	enum Misordered {
		SECOND,
		FIRST // violation (warning): Enum constant 'FIRST' should appear before 'SECOND' (alphabetical order).
	}
}
// === end ===

// === case: enumconstant_multiple ===
enum InputFieldSortingEnumConstantMultipleSliceViolation {
	CHARLIE,
	BRAVO, // violation (warning): Enum constant 'BRAVO' should appear before 'CHARLIE' (alphabetical order).
	ALPHA // violation (warning): Enum constant 'ALPHA' should appear before 'BRAVO' (alphabetical order).
}
// === end ===

// === case: enumconstant_outer_enum ===
enum InputFieldSortingEnumConstantOuterEnumSliceViolation {
	ALPHA,
	BETA;

	enum InnerMisordered {
		YELLOW,
		XENON // violation (warning): Enum constant 'XENON' should appear before 'YELLOW' (alphabetical order).
	}
}
// === end ===

// === case: enumconstant_single_then_fields_reorder ===
enum InputFieldSortingEnumConstantSingleThenFieldsReorderSliceViolation {
	A;
	int beta = 1;
	int alpha = 2; // violation: Field 'alpha' must appear before 'beta' (alphabetical order, same type).
}
// === end ===

// === case: enumconstant_with_bodies ===
enum InputFieldSortingEnumConstantWithBodiesSliceViolation {
	SUBTRACT {
		@Override
		int apply(int a, int b) {
			return a - b;
		}
	},
	ADD { // violation (warning): Enum constant 'ADD' should appear before 'SUBTRACT' (alphabetical order).
		@Override
		int apply(int a, int b) {
			return a + b;
		}
	};

	abstract int apply(int a, int b);
}
// === end ===

// === case: enumconstant_with_members ===
enum InputFieldSortingEnumConstantWithMembersSliceViolation {
	CHERRY("red"),
	BANANA("yellow"), // violation (warning): Enum constant 'BANANA' should appear before 'CHERRY' (alphabetical order).
	APPLE("green"); // violation (warning): Enum constant 'APPLE' should appear before 'BANANA' (alphabetical order).

	final String color;

	InputFieldSortingEnumConstantWithMembersSliceViolation(String color) {
		this.color = color;
	}

	String getColor() {
		return color;
	}
}
// === end ===

// === case: enumconstant_wrong_key ===
@SuppressWarnings("unused")
enum InputFieldSortingEnumConstantWrongKeySliceViolation {
	ZEBRA,
	ALPHA // violation (warning): Enum constant 'ALPHA' should appear before 'ZEBRA' (alphabetical order).
}
// === end ===

// === case: enumconstant_wrong_key_explicit ===
@SuppressWarnings(value = "unused")
enum InputFieldSortingEnumConstantWrongKeyExplicitSliceViolation {
	ZEBRA,
	ALPHA // violation (warning): Enum constant 'ALPHA' should appear before 'ZEBRA' (alphabetical order).
}
// === end ===

// === case: enumkeyword_in_block_comment ===
/*
 * Doc paragraph mentioning enum constants
 * spanning multiple lines.
 */
class InputFieldSortingEnumKeywordInBlockCommentSliceViolation {
	final int beta = 1;
	final int alpha = 2; // violation: Field 'alpha' must appear before 'beta' (alphabetical order, same type).
}
// === end ===

// === case: enumkeyword_in_block_comment_with_braces ===
/*
 * Doc paragraph with example: { not real brace } and another { } pair
 * spanning multiple lines.
 */
class InputFieldSortingEnumKeywordInBlockCommentWithBracesSliceViolation {
	final int beta = 1;
	final int alpha = 2; // violation: Field 'alpha' must appear before 'beta' (alphabetical order, same type).
}
// === end ===

// === case: enumkeyword_in_string_initializer ===
class InputFieldSortingEnumKeywordInStringInitializerSliceViolation {
	final String docs = "enum constants list";
	final String alpha = "one"; // violation: Field 'alpha' must appear before 'docs' (alphabetical order, same type).
}
// === end ===