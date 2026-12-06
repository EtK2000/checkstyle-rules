package com.etk2000.checkstyle.inputs.fieldsorting;

// === case: enum_constant_bare_forward_read_after_runner_warns ===
enum InputFieldSortingEnumConstantBareForwardReadAfterRunnerWarnsSliceViolation {
	MID(null, Integer.parseInt("1")),
	ZED(new Object() {
		final Object parent = ALPHA;
	}, 0),
	ALPHA(null, 0);

	InputFieldSortingEnumConstantBareForwardReadAfterRunnerWarnsSliceViolation(Object parent, int id) {
	}
}
// === end ===

// === case: enum_constant_bare_forward_read_by_a_runner_keeps_its_place_warns ===
enum InputFieldSortingEnumConstantBareForwardReadByARunnerKeepsItsPlaceWarnsSliceViolation {
	ZED(null, 0),
	YEW(null, 0),
	BETA(new Object() {
		final Object parent = ALPHA;
	}, Integer.parseInt("1")),
	ALPHA(null, 0);

	InputFieldSortingEnumConstantBareForwardReadByARunnerKeepsItsPlaceWarnsSliceViolation(Object parent, int id) {
	}
}
// === end ===

// === case: enum_constant_bare_forward_read_warns ===
enum InputFieldSortingEnumConstantBareForwardReadWarnsSliceViolation {
	ZED(new Object() {
		final Object parent = ALPHA;
	}),
	ALPHA(null);

	InputFieldSortingEnumConstantBareForwardReadWarnsSliceViolation(Object parent) {
	}
}
// === end ===

// === case: enum_constant_bodies_with_fields_warns ===
enum InputFieldSortingEnumConstantBodiesWithFieldsWarnsSliceViolation {
	ZETA {
		final int depth = 2;
	},
	ALPHA {
		final int width = 1;
	}
}
// === end ===

// === case: enum_constant_body_static_constant_warns ===
enum InputFieldSortingEnumConstantBodyStaticConstantWarnsSliceViolation {
	ZETA {
		static final int DEPTH = 2;
	},
	ALPHA {
		static final int WIDTH = 1;
	}
}
// === end ===

// === case: enum_constant_order_unobserved_by_a_maps_values_warns ===
enum InputFieldSortingEnumConstantOrderUnobservedByAMapsValuesWarnsSliceViolation {
	ZETA,
	ALPHA;

	static final Object V = java.util.Map.of(1, 2).values();
}
// === end ===

// === case: enum_constant_order_unobserved_by_its_methods_warns ===
enum InputFieldSortingEnumConstantOrderUnobservedByItsMethodsWarnsSliceViolation {
	LOW,
	HIGH;

	String label() {
		return name();
	}
}
// === end ===

// === case: enum_constant_reads_earlier_constant_qualified_warns ===
enum InputFieldSortingEnumConstantReadsEarlierConstantQualifiedWarnsSliceViolation {
	ROOT(null),
	ELECTRONICS(InputFieldSortingEnumConstantReadsEarlierConstantQualifiedWarnsSliceViolation.ROOT),
	BOOKS(InputFieldSortingEnumConstantReadsEarlierConstantQualifiedWarnsSliceViolation.ROOT);

	private final InputFieldSortingEnumConstantReadsEarlierConstantQualifiedWarnsSliceViolation parent;

	InputFieldSortingEnumConstantReadsEarlierConstantQualifiedWarnsSliceViolation(InputFieldSortingEnumConstantReadsEarlierConstantQualifiedWarnsSliceViolation parent) {
		this.parent = parent;
	}
}
// === end ===

// === case: enum_constant_reads_earlier_constant_warns ===
enum InputFieldSortingEnumConstantReadsEarlierConstantWarnsSliceViolation {
	ROOT(null),
	ELECTRONICS(ROOT),
	BOOKS(ROOT);

	private final InputFieldSortingEnumConstantReadsEarlierConstantWarnsSliceViolation parent;

	InputFieldSortingEnumConstantReadsEarlierConstantWarnsSliceViolation(InputFieldSortingEnumConstantReadsEarlierConstantWarnsSliceViolation parent) {
		this.parent = parent;
	}
}
// === end ===

// === case: enum_constant_reads_nothing_warns ===
enum InputFieldSortingEnumConstantReadsNothingWarnsSliceViolation {
	ROOT(null),
	ELECTRONICS(null),
	BOOKS(null);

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
	ALPHA {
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
	ALPHA {
		static {
			System.out.println("alpha");
		}
	}
}
// === end ===

// === case: enum_order_kept_compare_to_in_method_warns ===
enum InputFieldSortingEnumOrderKeptCompareToInMethodWarnsSliceViolation {
	LOW,
	HIGH;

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
	ALPHA;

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
	ALPHA(null);

	InputFieldSortingEnumOrderKeptConstantQualifiedForwardReadWarnsSliceViolation(Object parent) {
	}
}
// === end ===

// === case: enum_order_kept_constant_reads_earlier_constant_warns ===
enum InputFieldSortingEnumOrderKeptConstantReadsEarlierConstantWarnsSliceViolation {
	ROOT(null),
	BOOKS(ROOT);

	private final InputFieldSortingEnumOrderKeptConstantReadsEarlierConstantWarnsSliceViolation parent;

	InputFieldSortingEnumOrderKeptConstantReadsEarlierConstantWarnsSliceViolation(InputFieldSortingEnumOrderKeptConstantReadsEarlierConstantWarnsSliceViolation parent) {
		this.parent = parent;
	}
}
// === end ===

// === case: enum_order_kept_constructor_registers_warns ===
enum InputFieldSortingEnumOrderKeptConstructorRegistersWarnsSliceViolation {
	TITLE("Title"),
	AUTHOR("Author");

	private final int index;

	InputFieldSortingEnumOrderKeptConstructorRegistersWarnsSliceViolation(String header) {
		index = header.length();
	}
}
// === end ===

// === case: enum_order_kept_enum_map_warns ===
enum InputFieldSortingEnumOrderKeptEnumMapWarnsSliceViolation {
	ZETA,
	ALPHA;

	static final Object LABELS = new java.util.EnumMap<InputFieldSortingEnumOrderKeptEnumMapWarnsSliceViolation, String>(InputFieldSortingEnumOrderKeptEnumMapWarnsSliceViolation.class);
}
// === end ===

// === case: enum_order_kept_enum_set_complement_warns ===
enum InputFieldSortingEnumOrderKeptEnumSetComplementWarnsSliceViolation {
	ZETA,
	ALPHA;

	static final Object REST = java.util.EnumSet.complementOf(java.util.EnumSet.of(ZETA));
}
// === end ===

// === case: enum_order_kept_enum_set_copy_warns ===
enum InputFieldSortingEnumOrderKeptEnumSetCopyWarnsSliceViolation {
	ZETA,
	ALPHA;

	static final Object SOME = java.util.EnumSet.copyOf(java.util.List.of(ZETA, ALPHA));
}
// === end ===

// === case: enum_order_kept_enum_set_of_warns ===
enum InputFieldSortingEnumOrderKeptEnumSetOfWarnsSliceViolation {
	ZETA,
	ALPHA;

	static final Object SOME = java.util.EnumSet.of(ZETA, ALPHA);
}
// === end ===

// === case: enum_order_kept_get_enum_constants_warns ===
enum InputFieldSortingEnumOrderKeptGetEnumConstantsWarnsSliceViolation {
	ZETA,
	ALPHA;

	static final Object FIRST = InputFieldSortingEnumOrderKeptGetEnumConstantsWarnsSliceViolation.class.getEnumConstants()[0];
}
// === end ===

// === case: enum_order_kept_jdk_call_in_args_warns ===
enum InputFieldSortingEnumOrderKeptJdkCallInArgsWarnsSliceViolation {
	B(Math.max(1, 2)),
	A(3);

	InputFieldSortingEnumOrderKeptJdkCallInArgsWarnsSliceViolation(int value) {
	}
}
// === end ===

// === case: enum_order_kept_natural_order_warns ===
enum InputFieldSortingEnumOrderKeptNaturalOrderWarnsSliceViolation {
	ZETA,
	ALPHA;

	static final Object ORDER = java.util.Comparator.naturalOrder();
}
// === end ===

// === case: enum_order_kept_nested_parens_call_in_args_warns ===
enum InputFieldSortingEnumOrderKeptNestedParensCallInArgsWarnsSliceViolation {
	B(foo(1, 2)),
	A(3);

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
	ALPHA;

	static final Object LAST = InputFieldSortingEnumOrderKeptOwnQualifiedValuesWarnsSliceViolation.values()[1];
}
// === end ===

// === case: enum_order_kept_sorted_warns ===
enum InputFieldSortingEnumOrderKeptSortedWarnsSliceViolation {
	ZETA,
	ALPHA;

	static final Object FIRST = java.util.stream.Stream.of(ZETA, ALPHA).sorted().findFirst();
}
// === end ===

// === case: enum_order_kept_tree_set_warns ===
enum InputFieldSortingEnumOrderKeptTreeSetWarnsSliceViolation {
	ZETA,
	ALPHA;

	static final Object SET = new java.util.TreeSet<>(java.util.List.of(ZETA, ALPHA));
}
// === end ===

// === case: enum_order_kept_values_in_static_field_warns ===
enum InputFieldSortingEnumOrderKeptValuesInStaticFieldWarnsSliceViolation {
	DEBUG,
	INFO,
	WARN,
	ERROR;

	static final InputFieldSortingEnumOrderKeptValuesInStaticFieldWarnsSliceViolation DEFAULT = values()[1];
}
// === end ===

// === case: enum_pin_constrained_warns ===
enum InputFieldSortingEnumPinConstrainedWarnsSliceViolation {
	ZETA(Integer.parseInt("1")),
	BETA(2),
	ALPHA(3);

	InputFieldSortingEnumPinConstrainedWarnsSliceViolation(int value) {
	}
}
// === end ===

// === case: enum_pin_runner_kept_last_warns ===
enum InputFieldSortingEnumPinRunnerKeptLastWarnsSliceViolation {
	BETA(2),
	ALPHA(3),
	ZETA(Integer.parseInt("1"));

	InputFieldSortingEnumPinRunnerKeptLastWarnsSliceViolation(int value) {
	}
}
// === end ===

// === case: enumconstant_annotated_after_previous ===
enum InputFieldSortingEnumConstantAnnotatedAfterPreviousSliceViolation {
	ZETA,
	@Deprecated
	ALPHA
}
// === end ===

// === case: enumconstant_annotated_after_previous_comment ===
enum InputFieldSortingEnumConstantAnnotatedAfterPreviousCommentSliceViolation {
	ZETA,
	/* mid */ @Deprecated
	ALPHA
}
// === end ===

// === case: enumconstant_annotated_same_line ===
enum InputFieldSortingEnumConstantAnnotatedSameLineSliceViolation {
	@Deprecated ZETA,
	ALPHA
}
// === end ===

// === case: enumconstant_annotated_same_line_leading_comment ===
enum InputFieldSortingEnumConstantAnnotatedSameLineLeadingCommentSliceViolation {
	/* keep */ @Deprecated ZETA,
	ALPHA
}
// === end ===

// === case: enumconstant_basic ===
enum InputFieldSortingEnumConstantBasicSliceViolation {
	ZEBRA,
	ALPHA;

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
		int count;
		String docs = """
				contains ; and } fake terminators
				second line
				""";
		String name;
	}
}
// === end ===

// === case: enumconstant_inner ===
class InputFieldSortingEnumConstantInnerSliceViolation {
	enum Misordered {
		SECOND,
		FIRST
	}
}
// === end ===

// === case: enumconstant_multiple ===
enum InputFieldSortingEnumConstantMultipleSliceViolation {
	CHARLIE,
	BRAVO,
	ALPHA
}
// === end ===

// === case: enumconstant_outer_enum ===
enum InputFieldSortingEnumConstantOuterEnumSliceViolation {
	ALPHA,
	BETA;

	enum InnerMisordered {
		YELLOW,
		XENON
	}
}
// === end ===

// === case: enumconstant_single_then_fields_reorder ===
enum InputFieldSortingEnumConstantSingleThenFieldsReorderSliceViolation {
	A;
	int alpha = 2, beta = 1;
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
	ADD {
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
	BANANA("yellow"),
	APPLE("green");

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
	ALPHA
}
// === end ===

// === case: enumconstant_wrong_key_explicit ===
@SuppressWarnings(value = "unused")
enum InputFieldSortingEnumConstantWrongKeyExplicitSliceViolation {
	ZEBRA,
	ALPHA
}
// === end ===

// === case: enumkeyword_in_block_comment ===
/*
 * Doc paragraph mentioning enum constants
 * spanning multiple lines.
 */
class InputFieldSortingEnumKeywordInBlockCommentSliceViolation {
	final int alpha = 2, beta = 1;
}
// === end ===

// === case: enumkeyword_in_block_comment_with_braces ===
/*
 * Doc paragraph with example: { not real brace } and another { } pair
 * spanning multiple lines.
 */
class InputFieldSortingEnumKeywordInBlockCommentWithBracesSliceViolation {
	final int alpha = 2, beta = 1;
}
// === end ===

// === case: enumkeyword_in_string_initializer ===
class InputFieldSortingEnumKeywordInStringInitializerSliceViolation {
	final String alpha = "one", docs = "enum constants list";
}
// === end ===