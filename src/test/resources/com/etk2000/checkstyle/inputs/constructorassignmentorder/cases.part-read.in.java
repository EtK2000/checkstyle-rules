package com.etk2000.checkstyle.inputs.constructorassignmentorder;

// === case: effect_array_element_field_read_warns ===
class InputConstructorAssignEffectArrayElementFieldReadSliceViolation {
	static class Counter {
		int value;

		int increment() {
			return ++value;
		}
	}

	int alpha, beta;

	InputConstructorAssignEffectArrayElementFieldReadSliceViolation(Counter[] cells) {
		this.beta = cells[0].increment();
		this.alpha = cells[1].value; // violation (warning): Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_array_length_read_warns ===
class InputConstructorAssignEffectArrayLengthReadSliceViolation {
	static class Sink {
		int fill(int[] target) {
			target[0] = 1;
			return 1;
		}
	}

	int alpha, beta;

	InputConstructorAssignEffectArrayLengthReadSliceViolation(Sink sink, int[] counts) {
		this.beta = sink.fill(counts);
		this.alpha = counts.length; // violation (warning): Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_array_read_disjoint_receiver_moves ===
class InputConstructorAssignEffectArrayReadDisjointReceiverSliceViolation {
	static class Sink {
		int fill(int[] target) {
			target[0] = 1;
			return 1;
		}
	}

	int alpha, beta;

	InputConstructorAssignEffectArrayReadDisjointReceiverSliceViolation(Sink sink, int[] first, int[] second) {
		this.beta = sink.fill(first);
		this.alpha = second[0]; // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_array_read_shared_receiver_read_moves ===
class InputConstructorAssignEffectArrayReadSharedReceiverReadSliceViolation {
	int alpha, beta;

	InputConstructorAssignEffectArrayReadSharedReceiverReadSliceViolation(int[] counts) {
		this.beta = counts[1];
		this.alpha = counts[0]; // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_array_read_shared_receiver_warns ===
class InputConstructorAssignEffectArrayReadSharedReceiverSliceViolation {
	static class Sink {
		int fill(int[] target) {
			target[0] = 1;
			return 1;
		}
	}

	int alpha, beta;

	InputConstructorAssignEffectArrayReadSharedReceiverSliceViolation(Sink sink, int[] counts) {
		this.beta = sink.fill(counts);
		this.alpha = counts[0]; // violation (warning): Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_bare_reference_read_moves ===
class InputConstructorAssignEffectBareReferenceReadSliceViolation {
	static class Counter {
		int value;

		int increment() {
			return ++value;
		}
	}

	int beta;
	Counter alpha;

	InputConstructorAssignEffectBareReferenceReadSliceViolation(Counter counter) {
		this.beta = counter.increment();
		this.alpha = counter; // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_chained_field_read_warns ===
class InputConstructorAssignEffectChainedFieldReadSliceViolation {
	static class Counter {
		int value;
		Counter next;

		int increment() {
			return ++value;
		}
	}

	int alpha, beta;

	InputConstructorAssignEffectChainedFieldReadSliceViolation(Counter counter) {
		this.beta = counter.next.increment();
		this.alpha = counter.next.value; // violation (warning): Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_class_literal_argument_moves ===
class InputConstructorAssignEffectClassLiteralArgumentSliceViolation {
	static class Other {
		static int count;

		static int bump() {
			return ++count;
		}
	}

	int beta;
	String alpha;

	InputConstructorAssignEffectClassLiteralArgumentSliceViolation() {
		this.beta = Other.bump();
		this.alpha = String.valueOf(Other.class); // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_class_literal_read_moves ===
class InputConstructorAssignEffectClassLiteralReadSliceViolation {
	static class Other {
		static int count;

		static int bump() {
			return ++count;
		}
	}

	int beta;
	Class<?> alpha;

	InputConstructorAssignEffectClassLiteralReadSliceViolation() {
		this.beta = Other.bump();
		this.alpha = Other.class; // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_field_read_before_shared_call_warns ===
class InputConstructorAssignEffectFieldReadBeforeSharedCallSliceViolation {
	static class Counter {
		int value;

		int increment() {
			return ++value;
		}
	}

	int alpha, beta;

	InputConstructorAssignEffectFieldReadBeforeSharedCallSliceViolation(Counter counter) {
		this.beta = counter.value;
		this.alpha = counter.increment(); // violation (warning): Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_field_read_disjoint_receiver_moves ===
class InputConstructorAssignEffectFieldReadDisjointReceiverSliceViolation {
	static class Counter {
		int value;

		int increment() {
			return ++value;
		}
	}

	int alpha, beta;

	InputConstructorAssignEffectFieldReadDisjointReceiverSliceViolation(Counter first, Counter second) {
		this.beta = first.increment();
		this.alpha = second.value; // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_field_read_in_anonymous_initializer_warns ===
class InputConstructorAssignEffectFieldReadInAnonymousInitializerSliceViolation {
	static class Counter {
		int value;

		int increment() {
			return ++value;
		}
	}

	int beta;
	Object gamma;

	InputConstructorAssignEffectFieldReadInAnonymousInitializerSliceViolation(Counter counter) {
		this.gamma = new Object() {
			final int seen = counter.value;
		};
		this.beta = counter.increment(); // violation (warning): Simple assignment 'this.beta' must appear before multi-line assignments.
	}
}
// === end ===

// === case: effect_field_read_in_argument_warns ===
class InputConstructorAssignEffectFieldReadInArgumentSliceViolation {
	static class Counter {
		int value;

		int increment() {
			return ++value;
		}
	}

	int beta;
	String alpha;

	InputConstructorAssignEffectFieldReadInArgumentSliceViolation(Counter counter) {
		this.beta = counter.increment();
		this.alpha = String.valueOf(counter.value); // violation (warning): Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_field_read_in_index_warns ===
class InputConstructorAssignEffectFieldReadInIndexSliceViolation {
	static class Counter {
		int value;

		int increment() {
			return ++value;
		}
	}

	int alpha, beta;

	InputConstructorAssignEffectFieldReadInIndexSliceViolation(Counter counter, int[] counts) {
		this.beta = counter.increment();
		this.alpha = counts[counter.value]; // violation (warning): Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_field_read_in_lambda_body_warns ===
// imports: java.util.function.IntSupplier
class InputConstructorAssignEffectFieldReadInLambdaBodySliceViolation {
	static class Counter {
		int value;

		int increment() {
			return ++value;
		}
	}

	int beta;
	IntSupplier alpha;

	InputConstructorAssignEffectFieldReadInLambdaBodySliceViolation(Counter counter) {
		this.beta = counter.increment();
		this.alpha = () -> counter.value; // violation (warning): Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_field_read_in_operand_warns ===
class InputConstructorAssignEffectFieldReadInOperandSliceViolation {
	static class Counter {
		int value;

		int increment() {
			return ++value;
		}
	}

	int alpha, beta;

	InputConstructorAssignEffectFieldReadInOperandSliceViolation(Counter counter) {
		this.beta = counter.increment();
		this.alpha = counter.value * 2; // violation (warning): Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_field_read_in_ternary_condition_warns ===
class InputConstructorAssignEffectFieldReadInTernaryConditionSliceViolation {
	static class Counter {
		int value;

		int increment() {
			return ++value;
		}
	}

	int alpha, beta;

	InputConstructorAssignEffectFieldReadInTernaryConditionSliceViolation(Counter counter) {
		this.beta = counter.increment();
		this.alpha = counter.value > 0 ? 1 : 2; // violation (warning): Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_field_read_shared_receiver_read_moves ===
class InputConstructorAssignEffectFieldReadSharedReceiverReadSliceViolation {
	static class Point {
		int x, y;
	}

	int alpha, beta;

	InputConstructorAssignEffectFieldReadSharedReceiverReadSliceViolation(Point other) {
		this.beta = other.y;
		this.alpha = other.x; // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_field_read_shared_receiver_warns ===
class InputConstructorAssignEffectFieldReadSharedReceiverSliceViolation {
	static class Counter {
		int value;

		int increment() {
			return ++value;
		}
	}

	int alpha, beta;

	InputConstructorAssignEffectFieldReadSharedReceiverSliceViolation(Counter counter) {
		this.beta = counter.increment();
		this.alpha = counter.value; // violation (warning): Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_local_initializer_shared_read_moves ===
class InputConstructorAssignEffectLocalInitializerSharedReadSliceViolation {
	static class Point {
		int x, y;
	}

	int alpha, beta, gamma;

	InputConstructorAssignEffectLocalInitializerSharedReadSliceViolation(Point other) {
		final var head = other.x;
		this.gamma = other.y;
		this.beta = 1; // violation: Assignment 'this.beta' must appear before 'this.gamma' (alphabetical order).
		this.alpha = head;
	}
}
// === end ===

// === case: effect_multi_dim_array_read_warns ===
class InputConstructorAssignEffectMultiDimArrayReadSliceViolation {
	static class Sink {
		int fillGrid(int[][] target) {
			target[0][1] = 1;
			return 1;
		}
	}

	int alpha, beta;

	InputConstructorAssignEffectMultiDimArrayReadSliceViolation(Sink sink, int[][] grid) {
		this.beta = sink.fillGrid(grid);
		this.alpha = grid[0][1]; // violation (warning): Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_new_expression_field_read_moves ===
class InputConstructorAssignEffectNewExpressionFieldReadSliceViolation {
	static class Counter {
		int value;

		int increment() {
			return ++value;
		}
	}

	int alpha, beta;

	InputConstructorAssignEffectNewExpressionFieldReadSliceViolation(Counter counter) {
		this.beta = counter.increment();
		this.alpha = new Counter().value; // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_qualified_cast_type_moves ===
class InputConstructorAssignEffectQualifiedCastTypeSliceViolation {
	static class Holder {
		static class First {}

		static int count;

		static int bump() {
			return ++count;
		}
	}

	int beta;
	Holder.First alpha;

	InputConstructorAssignEffectQualifiedCastTypeSliceViolation(Object source) {
		this.beta = Holder.bump();
		this.alpha = (Holder.First) source; // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_qualified_this_value_moves ===
class InputConstructorAssignEffectQualifiedThisValueSliceViolation {
	class Inner {
		int beta;
		InputConstructorAssignEffectQualifiedThisValueSliceViolation alpha;

		Inner() {
			this.beta = 1;
			this.alpha = InputConstructorAssignEffectQualifiedThisValueSliceViolation.this; // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
		}
	}
}
// === end ===

// === case: effect_qualified_type_in_annotation_moves ===
class InputConstructorAssignEffectQualifiedTypeInAnnotationSliceViolation {
	static class Holder {
		@interface Marker {}

		static int count;

		static int bump() {
			return ++count;
		}
	}

	int beta;
	Object gamma;

	InputConstructorAssignEffectQualifiedTypeInAnnotationSliceViolation() {
		this.gamma = new Object() {
			@Holder.Marker
			int run() {
				return 1;
			}
		};
		this.beta = Holder.bump(); // violation: Simple assignment 'this.beta' must appear before multi-line assignments.
	}
}
// === end ===

// === case: effect_qualified_type_in_annotation_value_moves ===
class InputConstructorAssignEffectQualifiedTypeInAnnotationValueSliceViolation {
	@interface Marker {
		int value();
	}

	static class Holder {
		static final int LIMIT = 1;
		static int count;

		static int bump() {
			return ++count;
		}
	}

	int beta;
	Object gamma;

	InputConstructorAssignEffectQualifiedTypeInAnnotationValueSliceViolation() {
		this.gamma = new Object() {
			@Marker(Holder.LIMIT)
			int run() {
				return 1;
			}
		};
		this.beta = Holder.bump(); // violation: Simple assignment 'this.beta' must appear before multi-line assignments.
	}
}
// === end ===

// === case: effect_qualified_type_in_array_class_literal_moves ===
class InputConstructorAssignEffectQualifiedTypeInArrayClassLiteralSliceViolation {
	static class Holder {
		static class Inner {}

		static int count;

		static int bump() {
			return ++count;
		}
	}

	int beta;
	Object alpha;

	InputConstructorAssignEffectQualifiedTypeInArrayClassLiteralSliceViolation() {
		this.beta = Holder.bump();
		this.alpha = Holder.Inner[].class; // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_qualified_type_in_constructor_ref_moves ===
// imports: java.util.function.Supplier
class InputConstructorAssignEffectQualifiedTypeInConstructorRefSliceViolation {
	static class Holder {
		static class Inner {}

		static int count;

		static int bump() {
			return ++count;
		}
	}

	int beta;
	Supplier<Holder.Inner> alpha;

	InputConstructorAssignEffectQualifiedTypeInConstructorRefSliceViolation() {
		this.beta = Holder.bump();
		this.alpha = Holder.Inner::new; // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_qualified_type_in_extends_clause_moves ===
class InputConstructorAssignEffectQualifiedTypeInExtendsClauseSliceViolation {
	static class Holder {
		static class Base {}

		static int count;

		static int bump() {
			return ++count;
		}
	}

	int beta;
	Object gamma;

	InputConstructorAssignEffectQualifiedTypeInExtendsClauseSliceViolation() {
		this.gamma = new Object() {
			class Local extends Holder.Base {}
		};
		this.beta = Holder.bump(); // violation: Simple assignment 'this.beta' must appear before multi-line assignments.
	}
}
// === end ===

// === case: effect_qualified_type_in_generic_call_moves ===
// imports: java.util.Collections
// imports: java.util.List
class InputConstructorAssignEffectQualifiedTypeInGenericCallSliceViolation {
	static class Holder {
		static class Inner {}

		static int count;

		static int bump() {
			return ++count;
		}
	}

	int beta;
	List<Holder.Inner> alpha;

	InputConstructorAssignEffectQualifiedTypeInGenericCallSliceViolation() {
		this.beta = Holder.bump();
		this.alpha = Collections.<Holder.Inner>emptyList(); // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_qualified_type_in_implements_clause_moves ===
class InputConstructorAssignEffectQualifiedTypeInImplementsClauseSliceViolation {
	static class Holder {
		interface Api {}

		static int count;

		static int bump() {
			return ++count;
		}
	}

	int beta;
	Object gamma;

	InputConstructorAssignEffectQualifiedTypeInImplementsClauseSliceViolation() {
		this.gamma = new Object() {
			class Local implements Holder.Api {}
		};
		this.beta = Holder.bump(); // violation: Simple assignment 'this.beta' must appear before multi-line assignments.
	}
}
// === end ===

// === case: effect_qualified_type_in_method_ref_moves ===
// imports: java.util.function.Supplier
class InputConstructorAssignEffectQualifiedTypeInMethodRefSliceViolation {
	static class Holder {
		static class Inner {
			static Inner create() {
				return new Inner();
			}
		}

		static int count;

		static int bump() {
			return ++count;
		}
	}

	int beta;
	Supplier<Holder.Inner> alpha;

	InputConstructorAssignEffectQualifiedTypeInMethodRefSliceViolation() {
		this.beta = Holder.bump();
		this.alpha = Holder.Inner::create; // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_qualified_type_in_second_catch_alternative_moves ===
class InputConstructorAssignEffectQualifiedTypeInSecondCatchAlternativeSliceViolation {
	static class Holder {
		static class Failure extends RuntimeException {}

		static int count;

		static int bump() {
			return ++count;
		}
	}

	int beta;
	Runnable gamma;

	InputConstructorAssignEffectQualifiedTypeInSecondCatchAlternativeSliceViolation(Runnable task) {
		this.gamma = () -> {
			try {
				task.run();
			}
			catch (IllegalStateException | Holder.Failure e) {
				throw e;
			}
		};
		this.beta = Holder.bump(); // violation: Simple assignment 'this.beta' must appear before multi-line assignments.
	}
}
// === end ===

// === case: effect_qualified_type_in_throws_clause_moves ===
class InputConstructorAssignEffectQualifiedTypeInThrowsClauseSliceViolation {
	static class Holder {
		static class Failure extends Exception {}

		static int count;

		static int bump() {
			return ++count;
		}
	}

	int beta;
	Object gamma;

	InputConstructorAssignEffectQualifiedTypeInThrowsClauseSliceViolation() {
		this.gamma = new Object() {
			int run() throws Holder.Failure {
				return 1;
			}
		};
		this.beta = Holder.bump(); // violation: Simple assignment 'this.beta' must appear before multi-line assignments.
	}
}
// === end ===

// === case: effect_qualified_type_in_type_argument_moves ===
// imports: java.util.ArrayList
class InputConstructorAssignEffectQualifiedTypeInTypeArgumentSliceViolation {
	static class Holder {
		static class Inner {}

		static int count;

		static int bump() {
			return ++count;
		}
	}

	int beta;
	Object alpha;

	InputConstructorAssignEffectQualifiedTypeInTypeArgumentSliceViolation() {
		this.beta = Holder.bump();
		this.alpha = new ArrayList<Holder.Inner>(); // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_qualified_type_in_type_parameter_bound_moves ===
class InputConstructorAssignEffectQualifiedTypeInTypeParameterBoundSliceViolation {
	static class Holder {
		static class Base {}

		static int count;

		static int bump() {
			return ++count;
		}
	}

	int beta;
	Object gamma;

	InputConstructorAssignEffectQualifiedTypeInTypeParameterBoundSliceViolation() {
		this.gamma = new Object() {
			<T extends Holder.Base> T pick(T value) {
				return value;
			}
		};
		this.beta = Holder.bump(); // violation: Simple assignment 'this.beta' must appear before multi-line assignments.
	}
}
// === end ===

// === case: effect_qualified_type_in_wildcard_bound_moves ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputConstructorAssignEffectQualifiedTypeInWildcardBoundSliceViolation {
	static class Holder {
		static class Inner {}

		static int count;

		static int bump() {
			return ++count;
		}
	}

	int beta;
	Object alpha;

	InputConstructorAssignEffectQualifiedTypeInWildcardBoundSliceViolation() {
		this.beta = Holder.bump();
		this.alpha = new ArrayList<List<? extends Holder.Inner>>(); // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_qualified_type_names_move ===
class InputConstructorAssignEffectQualifiedTypeNamesSliceViolation {
	static class Holder {
		static class Second {}

		static int count;

		static int bump() {
			return ++count;
		}
	}

	int beta;
	Object alpha;

	InputConstructorAssignEffectQualifiedTypeNamesSliceViolation() {
		this.beta = Holder.bump();
		this.alpha = new Holder.Second(); // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_qualified_value_method_ref_warns ===
// imports: java.util.function.IntSupplier
class InputConstructorAssignEffectQualifiedValueMethodRefSliceViolation {
	static class Counter {
		int value;
		Counter inner;

		int get() {
			return value;
		}

		int increment() {
			return ++value;
		}
	}

	int beta;
	IntSupplier alpha;

	InputConstructorAssignEffectQualifiedValueMethodRefSliceViolation(Counter counter) {
		this.beta = counter.increment();
		this.alpha = counter.inner::get; // violation (warning): Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_static_field_read_other_class_moves ===
class InputConstructorAssignEffectStaticFieldReadOtherClassSliceViolation {
	static class Another {
		static int bump() {
			return 1;
		}
	}

	static class Other {
		static int count;
	}

	int alpha, beta;

	InputConstructorAssignEffectStaticFieldReadOtherClassSliceViolation() {
		this.beta = Another.bump();
		this.alpha = Other.count; // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_static_field_read_shared_class_read_moves ===
class InputConstructorAssignEffectStaticFieldReadSharedClassReadSliceViolation {
	enum Mode {
		A,
		B
	}

	Mode alpha, beta;

	InputConstructorAssignEffectStaticFieldReadSharedClassReadSliceViolation() {
		this.beta = Mode.B;
		this.alpha = Mode.A; // violation: Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_static_field_read_shared_class_warns ===
class InputConstructorAssignEffectStaticFieldReadSharedClassSliceViolation {
	static class Other {
		static int count;

		static int bump() {
			return ++count;
		}
	}

	int alpha, beta;

	InputConstructorAssignEffectStaticFieldReadSharedClassSliceViolation() {
		this.beta = Other.bump();
		this.alpha = Other.count; // violation (warning): Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
	}
}
// === end ===

// === case: effect_super_chained_field_read_warns ===
class InputConstructorAssignEffectSuperChainedFieldReadSliceViolation {
	static class Base {
		Counter counter = new Counter();
	}

	static class Counter {
		int value;

		int increment() {
			return ++value;
		}
	}

	static class Sub extends Base {
		int alpha, beta;

		Sub() {
			this.beta = counter.increment();
			this.alpha = super.counter.value; // violation (warning): Assignment 'this.alpha' must appear before 'this.beta' (alphabetical order).
		}
	}
}
// === end ===

// === case: effect_var_group_field_read_warns ===
class InputConstructorAssignEffectVarGroupFieldReadSliceViolation {
	static class Counter {
		int value;

		int increment() {
			return ++value;
		}
	}

	int alpha, beta;

	InputConstructorAssignEffectVarGroupFieldReadSliceViolation(Counter counter, int x, int y) {
		final var seen = x;
		final var count = y;
		this.alpha = count + counter.increment();
		this.beta = seen + counter.value; // violation (warning): Assignment 'this.beta' must appear before 'this.alpha' (variable declaration order).
	}
}
// === end ===