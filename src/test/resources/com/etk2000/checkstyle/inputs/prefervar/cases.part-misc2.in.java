package com.etk2000.checkstyle.inputs.prefervar;

// === case: exact_declaration_annotation_converts ===
// imports: java.util.ArrayList
class InputPreferVarExactDeclarationAnnotationConvertsSliceViolation {
	void m() {
		@Deprecated
		final ArrayList<String> items = new ArrayList<>(); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		System.out.println(items);
	}
}
// === end ===

// === case: exact_field_access_converts ===
// imports: java.util.ArrayList
class InputPreferVarExactFieldAccessConvertsSliceViolation {
	final ArrayList<String> items = new ArrayList<>();

	void m(String items) {
		final ArrayList<String> copy = this.items; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		System.out.println(copy + items);
	}
}
// === end ===

// === case: exact_identifier_with_a_written_type_converts ===
// imports: java.util.ArrayList
class InputPreferVarExactIdentifierWithAWrittenTypeConvertsSliceViolation {
	void m(ArrayList<String> source) {
		final ArrayList<String> copy = source; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		System.out.println(copy);
	}
}
// === end ===

// === case: exact_in_anonymous_body_converts ===
// imports: java.util.ArrayList
class InputPreferVarExactInAnonymousBodyConvertsSliceViolation {
	void m() {
		new Thread() {
			@Override
			public void run() {
				final ArrayList<String> items = new ArrayList<>(); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
				System.out.println(items);
			}
		}.start();
	}
}
// === end ===

// === case: exact_in_enum_constant_body_converts ===
// imports: java.util.ArrayList
class InputPreferVarExactInEnumConstantBodyConvertsSliceViolation {
	enum Kind {
		ONE {
			@Override
			void run() {
				final ArrayList<String> items = new ArrayList<>(); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
				System.out.println(items);
			}
		};

		abstract void run();
	}
}
// === end ===

// === case: exact_in_lambda_body_converts ===
// imports: java.util.ArrayList
class InputPreferVarExactInLambdaBodyConvertsSliceViolation {
	void m() {
		final Runnable task = () -> {
			final ArrayList<String> items = new ArrayList<>(); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
			System.out.println(items);
		};
		task.run();
	}
}
// === end ===

// === case: exact_in_record_compact_constructor_converts ===
// imports: java.util.ArrayList
class InputPreferVarExactInRecordCompactConstructorConvertsSliceViolation {
	record Point(int x, int y) {
		Point {
			final ArrayList<String> items = new ArrayList<>(); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
			System.out.println(items);
		}
	}
}
// === end ===

// === case: exact_in_static_initializer_converts ===
// imports: java.util.ArrayList
class InputPreferVarExactInStaticInitializerConvertsSliceViolation {
	static {
		final ArrayList<String> items = new ArrayList<>(); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		System.out.println(items);
	}
}
// === end ===

// === case: exact_qualified_declared_simple_new_converts ===
// imports: java.util.ArrayList
class InputPreferVarExactQualifiedDeclaredSimpleNewConvertsSliceViolation {
	void m() {
		final java.util.ArrayList<String> items = new ArrayList<>(); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		System.out.println(items);
	}
}
// === end ===

// === case: exact_record_new_converts ===
class InputPreferVarExactRecordNewConvertsSliceViolation {
	record Point(int x, int y) {}

	void m() {
		final Point point = new Point(1, 2); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		System.out.println(point);
	}
}
// === end ===

// === case: factory_initializer_reassigned_beyond_the_returned_type_warns ===
class InputPreferVarFactoryInitializerReassignedBeyondTheReturnedTypeSliceViolation {
	static class Base {
	}

	static class Derived extends Base {
	}

	static Derived makeDerived() {
		return new Derived();
	}

	void m(boolean flag) {
		Base item = makeDerived(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		if (flag)
			item = new Base();
		System.out.println(item);
	}
}
// === end ===

// === case: factory_initializer_reassigned_to_the_returned_type ===
class InputPreferVarFactoryInitializerReassignedToTheReturnedTypeSliceViolation {
	static class Base {
	}

	static class Derived extends Base {
	}

	static Base makeBase() {
		return new Base();
	}

	void m(boolean flag) {
		Base item = makeBase(); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		if (flag)
			item = new Derived();
		System.out.println(item);
	}
}
// === end ===

// === case: field_assigned_above_shadowing_local ===
// imports: java.util.ArrayList
// imports: java.util.LinkedList
// imports: java.util.List
class InputPreferVarFieldAssignedAboveShadowingLocalSliceViolation {
	private List<String> items = new ArrayList<>();

	void m() {
		items = new LinkedList<>();
		List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(items);
	}
}
// === end ===

// === case: final_class_shortcut_conditional_name_arms_warns ===
class InputPreferVarFinalClassShortcutConditionalNameArmsWarnsSliceViolation {
	record Label(String text) {}

	void m(boolean flag, Holder holder, Label fallback) {
		final Label label = flag ? holder.label : fallback; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(label.text());
	}
}
// === end ===

// === case: final_class_shortcut_fully_qualified_warns ===
class InputPreferVarFinalClassShortcutFullyQualifiedWarnsSliceViolation {
	void m(Holder holder) {
		final java.time.Duration total = holder.total; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(total);
	}
}
// === end ===

// === case: final_class_shortcut_java_lang_module_warns ===
class InputPreferVarFinalClassShortcutJavaLangModuleWarnsSliceViolation {
	void m(Holder holder) {
		final Module module = holder.module; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(module);
	}
}
// === end ===

// === case: final_class_shortcut_java_lang_string_builder_warns ===
class InputPreferVarFinalClassShortcutJavaLangStringBuilderWarnsSliceViolation {
	void m(Holder holder) {
		final StringBuilder builder = holder.builder; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(builder);
	}
}
// === end ===

// === case: final_class_shortcut_java_lang_string_proven_initializers_convert ===
class InputPreferVarFinalClassShortcutJavaLangStringProvenInitializersConvertSliceViolation {
	void m(char[] chars, Object source, String typed) {
		final String literal = "x"; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final String created = new String(chars); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final String cast = (String) source; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final String name = typed; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final String call = typed.substring(1); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		System.out.println(literal + created + cast + name + call);
	}
}
// === end ===

// === case: final_class_shortcut_java_lang_string_warns ===
class InputPreferVarFinalClassShortcutJavaLangStringWarnsSliceViolation {
	void m(Holder holder) {
		final String text = holder.text; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(text);
	}
}
// === end ===

// === case: final_class_shortcut_name_argument_warns ===
// imports: java.util.Objects
class InputPreferVarFinalClassShortcutNameArgumentWarnsSliceViolation {
	record Label(String text) {}

	void m(Holder holder) {
		final Label label = Objects.requireNonNull(holder.label); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(label.text());
	}
}
// === end ===

// === case: final_class_shortcut_on_demand_import_warns ===
// imports: java.time.*
class InputPreferVarFinalClassShortcutOnDemandImportWarnsSliceViolation {
	void m(Holder holder) {
		final Duration total = holder.total; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(total);
	}
}
// === end ===

// === case: final_class_shortcut_single_type_import_warns ===
// imports: java.time.Duration
class InputPreferVarFinalClassShortcutSingleTypeImportWarnsSliceViolation {
	void m(Holder holder) {
		final Duration total = holder.total; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(total.compareTo(Duration.ZERO));
	}
}
// === end ===

// === case: final_class_shortcut_this_in_a_final_class_warns ===
class InputPreferVarFinalClassShortcutThisInAFinalClassWarnsSliceViolation {
	static final class Node {
		void m() {
			final Node self = this; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
			System.out.println(self);
		}
	}
}
// === end ===

// === case: final_class_shortcut_this_in_an_enum_constant_body_through_a_conditional_and_a_call_warns ===
// imports: java.util.Objects
class InputPreferVarFinalClassShortcutThisInAnEnumConstantBodyThroughAConditionalAndACallWarnsSliceViolation {
	enum Mode {
		FAST {
			@Override
			void run(boolean flag) {
				final Mode chosen = flag ? this : null; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
				final Mode checked = Objects.requireNonNull(this); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
				System.out.println(chosen);
				System.out.println(checked);
			}
		},
		SLOW {
			@Override
			void run(boolean flag) {
				System.out.println(this);
			}
		};

		abstract void run(boolean flag);
	}
}
// === end ===

// === case: final_class_shortcut_this_in_an_enum_constant_body_through_a_var_warns ===
class InputPreferVarFinalClassShortcutThisInAnEnumConstantBodyThroughAVarWarnsSliceViolation {
	enum Mode {
		FAST {
			@Override
			void run() {
				final var self = this;
				final Mode current = self; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
				System.out.println(current);
			}
		},
		SLOW {
			@Override
			void run() {
				System.out.println(this);
			}
		};

		abstract void run();
	}
}
// === end ===

// === case: final_class_shortcut_this_in_an_enum_constant_body_warns ===
class InputPreferVarFinalClassShortcutThisInAnEnumConstantBodyWarnsSliceViolation {
	enum Mode {
		FAST {
			@Override
			void run() {
				Mode current = this; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
				current = SLOW;
				System.out.println(current);
			}
		},
		SLOW {
			@Override
			void run() {
				System.out.println(this);
			}
		};

		abstract void run();
	}
}
// === end ===

// === case: final_column_at_final ===
class InputPreferVarFinalColumnAtFinalSliceViolation {
	void m() {
		final int x = 5; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
	}
}
// === end ===

// === case: inherited_classpath_field_of_another_name_converts ===
// imports: java.io.Closeable
// imports: java.io.FilterInputStream
// imports: java.io.IOException
// imports: java.io.InputStream
class InputPreferVarInheritedClasspathFieldOfAnotherNameConvertsSliceViolation {
	Closeable stream;

	InputStream wrap(InputStream raw) {
		return new FilterInputStream(raw) {
			@Override
			public int read() throws IOException {
				final Closeable source = stream; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
				System.out.println(source);
				return super.read();
			}
		};
	}
}
// === end ===

// === case: inherited_classpath_field_shadows_an_outer_field_in_an_anonymous_class_warns ===
// imports: java.io.Closeable
// imports: java.io.FilterInputStream
// imports: java.io.IOException
// imports: java.io.InputStream
class InputPreferVarInheritedClasspathFieldShadowsAnOuterFieldInAnAnonymousClassWarnsSliceViolation {
	Closeable in;

	InputStream wrap(InputStream raw) {
		return new FilterInputStream(raw) {
			@Override
			public int read() throws IOException {
				final Closeable source = in; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
				System.out.println(source);
				return super.read();
			}
		};
	}
}
// === end ===

// === case: lambda_parameter_typed_local ===
// imports: java.util.function.IntBinaryOperator
class InputPreferVarLambdaParameterTypedLocalSliceViolation {
	void m() {
		final IntBinaryOperator pick = (a, b) -> {
			final int first = a; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
			return first + b;
		};
		System.out.println(pick);
	}
}
// === end ===

// === case: local_from_a_call_on_a_var_alias ===
class InputPreferVarLocalFromACallOnAVarAliasSliceViolation {
	String m(String text) {
		final var copy = text;
		final String trimmed = copy.trim(); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		return trimmed;
	}
}
// === end ===

// === case: local_holding_an_enum_constant ===
class InputPreferVarLocalHoldingAnEnumConstantSliceViolation {
	enum Palette {
		DARK {
		},
		LIGHT;

		static void m() {
			final Palette shade = LIGHT; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
			final Palette other = DARK; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
			System.out.println(shade);
			System.out.println(other);
		}
	}
}
// === end ===

// === case: local_variables ===
// skip-reason: cannot rewrite the declaration: a comment, parenthesis, annotation or spacing in the array declaration would be lost or misread
// imports: java.util.List
class InputPreferVarLocalVariablesSliceViolation {
	void m() {
		final int x = 42; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final String s = "hello"; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final List<Integer> list = List.of(1, 2, 3); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		final var names = new String[]{"a", "b"}; // violation: Use an implicit array initializer ('Type[] x = {...}') instead of 'new Type[]{...}'.
		final String[] numbers = new String[]{"1"}; // violation: Use an implicit array initializer ('Type[] x = {...}') instead of 'new Type[]{...}'.
		final int[][] matrix = new int[][]{{1}, {2}}; // violation: Use an implicit array initializer ('Type[] x = {...}') instead of 'new Type[]{...}'.
		final var parenArr = (new String[]{"x"}); // violation: Use an implicit array initializer ('Type[] x = {...}') instead of 'new Type[]{...}'.
	}
}
// === end ===

// === case: method_call_and_chain ===
class InputPreferVarMethodCallAndChainSliceViolation {
	void m() {
		final String s = String.valueOf(42); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final String trimmed = "  hello  ".trim().toLowerCase(); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
	}
}
// === end ===

// === case: mixed_qualified_and_bare_object_type_args ===
// imports: java.util.HashMap
class InputPreferVarDiamondMixedQualifiedAndBareObjectTypeArgsSliceViolation {
	void m() {
		final var map = new HashMap<Object, java.lang.Object>(); // violation: Use the diamond operator '<>' instead of explicit '<Object>' with 'var'.
	}
}
// === end ===

// === case: multi_dim_array ===
class InputPreferVarMultiDimArraySliceViolation {
	void m() {
		int[][] m = new int[3][3]; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
	}
}
// === end ===

// === case: multi_var_supplementary_before_type_warns ===
class InputPreferVarMultiVarSupplementaryBeforeTypeSliceViolation {
	void m() {
		/* 𝛼 */ final int x = 1, y = 2; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(x + y);
	}
}
// === end ===

// === case: multi_var_ternary_initializer_warns ===
class InputPreferVarMultiVarTernaryInitializerSliceViolation {
	void m(boolean cond, int a, int b, int d) {
		final int x = cond ? a : b, y = d; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
	}
}
// === end ===

// === case: multi_var_warns ===
class InputPreferVarMultiVarSliceViolation {
	void m() {
		final int x = 1, y = 2; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
	}
}
// === end ===

// === case: multi_variable_declarations ===
// imports: javax.annotation.Nonnull
class InputPreferVarMultiVarViolation {
	void multiVarAnnotated() {
		@Nonnull
		final int x = 1, y = 2; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
	}

	void multiVarForInit() {
		for (int i = 0, j = 10; i < j; ++i) // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
			System.out.println(i);
	}

	void multiVarForInitAnnotated() {
		for (@Nonnull int i = 0, j = 10; i < j; ++i) // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
			System.out.println(i);
	}

	void multiVarFourVariables() {
		final int w = 1, x = 2, y = 3, z = 4; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
	}

	void multiVarLocal() {
		final int x = 1, y = 2; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		final String a = "a", b = "b"; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
	}

	void multiVarMixedInit() {
		final int x = Integer.parseInt("5"), y = 2; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
	}

	void multiVarPartialInit() {
		final int x = 1, y = x; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
	}

	void multiVarThreeVariables() {
		final int x = 1, y = 2, z = 3; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
	}
}
// === end ===

// === case: multiple_object_type_args ===
// imports: java.util.HashMap
class InputPreferVarDiamondMultipleObjectTypeArgsSliceViolation {
	void m() {
		final var map = new HashMap<Object, Object>(); // violation: Use the diamond operator '<>' instead of explicit '<Object>' with 'var'.
	}
}
// === end ===

// === case: name_ends_line_assignment_below ===
// imports: java.util.List
class InputPreferVarNameEndsLineAssignmentBelowSliceViolation {
	static List<String> build() {
		return null;
	}

	void m() {
		final List<String> values // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
				= build();
		System.out.println(values);
	}
}
// === end ===

// === case: narrowing_annotated_type_argument_warns ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarNarrowingAnnotatedTypeArgumentWarnsSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Ann {
	}

	void m() {
		final List<@Ann String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(items);
	}
}
// === end ===

// === case: narrowing_cast_warns ===
class InputPreferVarNarrowingCastWarnsSliceViolation {
	static class Base {
	}

	static class Derived extends Base {
	}

	void m(Object source) {
		final Base item = (Derived) source; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(item);
	}
}
// === end ===

// === case: narrowing_classpath_call_warns ===
// imports: java.io.Closeable
// imports: java.io.IOException
// imports: java.nio.file.Files
// imports: java.nio.file.Path
class InputPreferVarNarrowingClasspathCallWarnsSliceViolation {
	void m(Path path) throws IOException {
		final Closeable in = Files.newInputStream(path); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(in);
	}
}
// === end ===

// === case: narrowing_declaration_annotation_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarNarrowingDeclarationAnnotationWarnsSliceViolation {
	void m() {
		@Deprecated
		final List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(items);
	}
}
// === end ===

// === case: narrowing_factory_final_warns ===
class InputPreferVarNarrowingFactoryFinalWarnsSliceViolation {
	static class Base {
	}

	static class Derived extends Base {
	}

	static Derived makeDerived() {
		return new Derived();
	}

	void m() {
		final Base item = makeDerived(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(item);
	}
}
// === end ===

// === case: narrowing_identifier_with_a_written_subtype_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarNarrowingIdentifierWithAWrittenSubtypeWarnsSliceViolation {
	void m(ArrayList<String> source) {
		final List<String> view = source; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(view);
	}
}
// === end ===

// === case: narrowing_multi_var_first_declarator_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarNarrowingMultiVarFirstDeclaratorWarnsSliceViolation {
	void m() {
		final List<String> first = new ArrayList<>(), second = null; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(first);
		System.out.println(second);
	}
}
// === end ===

// === case: narrowing_new_without_uses_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarNarrowingNewWithoutUsesWarnsSliceViolation {
	void m() {
		final List<String> items = new ArrayList<>(); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(items);
	}
}
// === end ===

// === case: nested_ternary_initializer ===
class InputPreferVarNestedTernaryInitializerSliceViolation {
	void m(boolean cond, boolean flag, String a, String b, String c) {
		final String x = cond ? a : flag ? b : c; // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		System.out.println(x);
	}
}
// === end ===

// === case: nested_ternary_multi_var_warns ===
class InputPreferVarNestedTernaryMultiVarSliceViolation {
	void m(boolean cond, boolean flag, int a, int b, int c, int d) {
		final int x = cond ? a : flag ? b : c, y = d; // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		System.out.println(x + y);
	}
}
// === end ===

// === case: object_local_holding_an_enum_constant_not_reported ===
class InputPreferVarObjectLocalHoldingAnEnumConstantNotReportedSliceViolation {
	enum Palette {
		LIGHT;

		static void m() {
			final Object shade = LIGHT;
			System.out.println(shade);
		}
	}
}
// === end ===

// === case: parse_boolean ===
class InputPreferVarLiteralMismatchParseBooleanSliceViolation {
	void m() {
		final boolean b = Boolean.parseBoolean("true"); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
	}
}
// === end ===

// === case: parse_byte ===
class InputPreferVarLiteralMismatchParseByteSliceViolation {
	void m() {
		final byte b = Byte.parseByte("5"); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final double bd = Byte.parseByte("5"); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		final float bf = Byte.parseByte("5"); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		final int bi = Byte.parseByte("5"); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		final long bl = Byte.parseByte("5"); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		final short bs = Byte.parseByte("5"); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
	}
}
// === end ===

// === case: parse_double ===
class InputPreferVarLiteralMismatchParseDoubleSliceViolation {
	void m() {
		final double d = Double.parseDouble("5.0"); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
	}
}
// === end ===

// === case: parse_float ===
class InputPreferVarLiteralMismatchParseFloatSliceViolation {
	void m() {
		final float f = Float.parseFloat("5.0"); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final double fd = Float.parseFloat("5.0"); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
	}
}
// === end ===

// === case: parse_int ===
class InputPreferVarLiteralMismatchParseIntSliceViolation {
	void m() {
		final int i = Integer.parseInt("5"); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final double id = Integer.parseInt("5"); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		final float ifl = Integer.parseInt("5"); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		final long il = Integer.parseInt("5"); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
	}
}
// === end ===

// === case: parse_long ===
class InputPreferVarLiteralMismatchParseLongSliceViolation {
	void m() {
		final long l = Long.parseLong("5"); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final double ld = Long.parseLong("5"); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		final float lf = Long.parseLong("5"); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
	}
}
// === end ===

// === case: parse_short ===
class InputPreferVarLiteralMismatchParseShortSliceViolation {
	void m() {
		final short s = Short.parseShort("5"); // violation [javaRelease>=10]: Local variable must use 'var' instead of an explicit type.
		final double sd = Short.parseShort("5"); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		final float sf = Short.parseShort("5"); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		final int si = Short.parseShort("5"); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
		final long sl = Short.parseShort("5"); // violation (warning) [javaRelease>=10]: Local variable should use 'var' instead of an explicit type.
	}
}
// === end ===