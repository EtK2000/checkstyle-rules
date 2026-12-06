package com.etk2000.checkstyle.inputs.prefervar;

// === case: exact_declaration_annotation_converts ===
// imports: java.util.ArrayList
class InputPreferVarExactDeclarationAnnotationConvertsSliceViolation {
	void m() {
		@Deprecated
		final var items = new ArrayList<String>();
		System.out.println(items);
	}
}
// === end ===

// === case: exact_field_access_converts ===
// imports: java.util.ArrayList
class InputPreferVarExactFieldAccessConvertsSliceViolation {
	final ArrayList<String> items = new ArrayList<>();

	void m(String items) {
		final var copy = this.items;
		System.out.println(copy + items);
	}
}
// === end ===

// === case: exact_identifier_with_a_written_type_converts ===
// imports: java.util.ArrayList
class InputPreferVarExactIdentifierWithAWrittenTypeConvertsSliceViolation {
	void m(ArrayList<String> source) {
		final var copy = source;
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
				final var items = new ArrayList<String>();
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
				final var items = new ArrayList<String>();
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
			final var items = new ArrayList<String>();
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
			final var items = new ArrayList<String>();
			System.out.println(items);
		}
	}
}
// === end ===

// === case: exact_in_static_initializer_converts ===
// imports: java.util.ArrayList
class InputPreferVarExactInStaticInitializerConvertsSliceViolation {
	static {
		final var items = new ArrayList<String>();
		System.out.println(items);
	}
}
// === end ===

// === case: exact_qualified_declared_simple_new_converts ===
// imports: java.util.ArrayList
class InputPreferVarExactQualifiedDeclaredSimpleNewConvertsSliceViolation {
	void m() {
		final var items = new ArrayList<String>();
		System.out.println(items);
	}
}
// === end ===

// === case: exact_record_new_converts ===
class InputPreferVarExactRecordNewConvertsSliceViolation {
	record Point(int x, int y) {}

	void m() {
		final var point = new Point(1, 2);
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
		Base item = makeDerived();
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
		var item = makeBase();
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
		List<String> items = new ArrayList<>();
		System.out.println(items);
	}
}
// === end ===

// === case: final_class_shortcut_conditional_name_arms_warns ===
class InputPreferVarFinalClassShortcutConditionalNameArmsWarnsSliceViolation {
	record Label(String text) {}

	void m(boolean flag, Holder holder, Label fallback) {
		final Label label = flag ? holder.label : fallback;
		System.out.println(label.text());
	}
}
// === end ===

// === case: final_class_shortcut_fully_qualified_warns ===
class InputPreferVarFinalClassShortcutFullyQualifiedWarnsSliceViolation {
	void m(Holder holder) {
		final java.time.Duration total = holder.total;
		System.out.println(total);
	}
}
// === end ===

// === case: final_class_shortcut_java_lang_module_warns ===
class InputPreferVarFinalClassShortcutJavaLangModuleWarnsSliceViolation {
	void m(Holder holder) {
		final Module module = holder.module;
		System.out.println(module);
	}
}
// === end ===

// === case: final_class_shortcut_java_lang_string_builder_warns ===
class InputPreferVarFinalClassShortcutJavaLangStringBuilderWarnsSliceViolation {
	void m(Holder holder) {
		final StringBuilder builder = holder.builder;
		System.out.println(builder);
	}
}
// === end ===

// === case: final_class_shortcut_java_lang_string_proven_initializers_convert ===
class InputPreferVarFinalClassShortcutJavaLangStringProvenInitializersConvertSliceViolation {
	void m(char[] chars, Object source, String typed) {
		final var literal = "x";
		final var created = new String(chars);
		final var cast = (String) source;
		final var name = typed;
		final var call = typed.substring(1);
		System.out.println(literal + created + cast + name + call);
	}
}
// === end ===

// === case: final_class_shortcut_java_lang_string_warns ===
class InputPreferVarFinalClassShortcutJavaLangStringWarnsSliceViolation {
	void m(Holder holder) {
		final String text = holder.text;
		System.out.println(text);
	}
}
// === end ===

// === case: final_class_shortcut_name_argument_warns ===
// imports: java.util.Objects
class InputPreferVarFinalClassShortcutNameArgumentWarnsSliceViolation {
	record Label(String text) {}

	void m(Holder holder) {
		final Label label = Objects.requireNonNull(holder.label);
		System.out.println(label.text());
	}
}
// === end ===

// === case: final_class_shortcut_on_demand_import_warns ===
// imports: java.time.*
class InputPreferVarFinalClassShortcutOnDemandImportWarnsSliceViolation {
	void m(Holder holder) {
		final Duration total = holder.total;
		System.out.println(total);
	}
}
// === end ===

// === case: final_class_shortcut_single_type_import_warns ===
// imports: java.time.Duration
class InputPreferVarFinalClassShortcutSingleTypeImportWarnsSliceViolation {
	void m(Holder holder) {
		final Duration total = holder.total;
		System.out.println(total.compareTo(Duration.ZERO));
	}
}
// === end ===

// === case: final_class_shortcut_this_in_a_final_class_warns ===
class InputPreferVarFinalClassShortcutThisInAFinalClassWarnsSliceViolation {
	static final class Node {
		void m() {
			final Node self = this;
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
				final Mode chosen = flag ? this : null;
				final Mode checked = Objects.requireNonNull(this);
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
				final Mode current = self;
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
				Mode current = this;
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
		final var x = 5;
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
				final var source = stream;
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
				final Closeable source = in;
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
			final int first = a;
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
		final var trimmed = copy.trim();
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
			final var shade = LIGHT;
			final var other = DARK;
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
		final var x = 42;
		final var s = "hello";
		final List<Integer> list = List.of(1, 2, 3);
		final String[] names = {"a", "b"};
		final String[] numbers = {"1"};
		final int[][] matrix = {{1}, {2}};
		final var parenArr = (new String[]{"x"});
	}
}
// === end ===

// === case: method_call_and_chain ===
class InputPreferVarMethodCallAndChainSliceViolation {
	void m() {
		final var s = String.valueOf(42);
		final var trimmed = "  hello  ".trim().toLowerCase();
	}
}
// === end ===

// === case: mixed_qualified_and_bare_object_type_args ===
// imports: java.util.HashMap
class InputPreferVarDiamondMixedQualifiedAndBareObjectTypeArgsSliceViolation {
	void m() {
		final var map = new HashMap<>();
	}
}
// === end ===

// === case: multi_dim_array ===
class InputPreferVarMultiDimArraySliceViolation {
	void m() {
		var m = new int[3][3];
	}
}
// === end ===

// === case: multi_var_supplementary_before_type_warns ===
class InputPreferVarMultiVarSupplementaryBeforeTypeSliceViolation {
	void m() {
		/* 𝛼 */ final int x = 1, y = 2;
		System.out.println(x + y);
	}
}
// === end ===

// === case: multi_var_ternary_initializer_warns ===
class InputPreferVarMultiVarTernaryInitializerSliceViolation {
	void m(boolean cond, int a, int b, int d) {
		final int x = cond ? a : b, y = d;
	}
}
// === end ===

// === case: multi_var_warns ===
class InputPreferVarMultiVarSliceViolation {
	void m() {
		final int x = 1, y = 2;
	}
}
// === end ===

// === case: multi_variable_declarations ===
// imports: javax.annotation.Nonnull
class InputPreferVarMultiVarViolation {
	void multiVarAnnotated() {
		@Nonnull
		final int x = 1, y = 2;
	}

	void multiVarForInit() {
		for (int i = 0, j = 10; i < j; ++i)
			System.out.println(i);
	}

	void multiVarForInitAnnotated() {
		for (@Nonnull int i = 0, j = 10; i < j; ++i)
			System.out.println(i);
	}

	void multiVarFourVariables() {
		final int w = 1, x = 2, y = 3, z = 4;
	}

	void multiVarLocal() {
		final int x = 1, y = 2;
		final String a = "a", b = "b";
	}

	void multiVarMixedInit() {
		final int x = Integer.parseInt("5"), y = 2;
	}

	void multiVarPartialInit() {
		final int x = 1, y = x;
	}

	void multiVarThreeVariables() {
		final int x = 1, y = 2, z = 3;
	}
}
// === end ===

// === case: multiple_object_type_args ===
// imports: java.util.HashMap
class InputPreferVarDiamondMultipleObjectTypeArgsSliceViolation {
	void m() {
		final var map = new HashMap<>();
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
		final var values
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
		final List<@Ann String> items = new ArrayList<>();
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
		final Base item = (Derived) source;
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
		final Closeable in = Files.newInputStream(path);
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
		final List<String> items = new ArrayList<>();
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
		final Base item = makeDerived();
		System.out.println(item);
	}
}
// === end ===

// === case: narrowing_identifier_with_a_written_subtype_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarNarrowingIdentifierWithAWrittenSubtypeWarnsSliceViolation {
	void m(ArrayList<String> source) {
		final List<String> view = source;
		System.out.println(view);
	}
}
// === end ===

// === case: narrowing_multi_var_first_declarator_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferVarNarrowingMultiVarFirstDeclaratorWarnsSliceViolation {
	void m() {
		final List<String> first = new ArrayList<>(), second = null;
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
		final List<String> items = new ArrayList<>();
		System.out.println(items);
	}
}
// === end ===

// === case: nested_ternary_initializer ===
class InputPreferVarNestedTernaryInitializerSliceViolation {
	void m(boolean cond, boolean flag, String a, String b, String c) {
		final var x = cond ? a : flag ? b : c;
		System.out.println(x);
	}
}
// === end ===

// === case: nested_ternary_multi_var_warns ===
class InputPreferVarNestedTernaryMultiVarSliceViolation {
	void m(boolean cond, boolean flag, int a, int b, int c, int d) {
		final int x = cond ? a : flag ? b : c, y = d;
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
		final var b = Boolean.parseBoolean("true");
	}
}
// === end ===

// === case: parse_byte ===
class InputPreferVarLiteralMismatchParseByteSliceViolation {
	void m() {
		final var b = Byte.parseByte("5");
		final double bd = Byte.parseByte("5");
		final float bf = Byte.parseByte("5");
		final int bi = Byte.parseByte("5");
		final long bl = Byte.parseByte("5");
		final short bs = Byte.parseByte("5");
	}
}
// === end ===

// === case: parse_double ===
class InputPreferVarLiteralMismatchParseDoubleSliceViolation {
	void m() {
		final var d = Double.parseDouble("5.0");
	}
}
// === end ===

// === case: parse_float ===
class InputPreferVarLiteralMismatchParseFloatSliceViolation {
	void m() {
		final var f = Float.parseFloat("5.0");
		final double fd = Float.parseFloat("5.0");
	}
}
// === end ===

// === case: parse_int ===
class InputPreferVarLiteralMismatchParseIntSliceViolation {
	void m() {
		final var i = Integer.parseInt("5");
		final double id = Integer.parseInt("5");
		final float ifl = Integer.parseInt("5");
		final long il = Integer.parseInt("5");
	}
}
// === end ===

// === case: parse_long ===
class InputPreferVarLiteralMismatchParseLongSliceViolation {
	void m() {
		final var l = Long.parseLong("5");
		final double ld = Long.parseLong("5");
		final float lf = Long.parseLong("5");
	}
}
// === end ===

// === case: parse_short ===
class InputPreferVarLiteralMismatchParseShortSliceViolation {
	void m() {
		final var s = Short.parseShort("5");
		final double sd = Short.parseShort("5");
		final float sf = Short.parseShort("5");
		final int si = Short.parseShort("5");
		final long sl = Short.parseShort("5");
	}
}
// === end ===