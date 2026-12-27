package com.etk2000.checkstyle.inputs.preferimport;

// === case: add_import_annotation_array_value ===
// imports: java.util.List
// imports: java.util.Set
class InputPreferImportAddImportAnnotationArrayValueSliceViolation {
	@interface Refs {
		Class<?>[] value();
	}

	@Refs({List.class, Set.class})
	static class Marked {}
}
// === end ===

// === case: add_import_annotation_class_literal ===
// imports: java.util.List
class InputPreferImportAddImportAnnotationClassLiteralSliceViolation {
	@interface Ref {
		Class<?> value();
	}

	@Ref(List.class)
	static class Marked {}
}
// === end ===

// === case: add_import_annotation_constant ===
// imports: java.util.Calendar
class InputPreferImportAddImportAnnotationConstantSliceViolation {
	@interface Field {
		int value();
	}

	@Field(Calendar.YEAR)
	static class Marked {}
}
// === end ===

// === case: add_import_annotation_name ===
// imports: javax.annotation.Nullable
class InputPreferImportAddImportAnnotationNameSliceViolation {
	void accept(@Nullable String text) {}
}
// === end ===

// === case: add_import_anonymous_new ===
// imports: java.util.TimerTask
class InputPreferImportAddImportAnonymousNewSliceViolation {
	Object task = new TimerTask() {
		@Override
		public void run() {}
	};
}
// === end ===

// === case: add_import_array ===
// imports: java.util.List
class InputPreferImportAddImportArraySliceViolation {
	List<String>[] lists;
}
// === end ===

// === case: add_import_array_two_dims ===
// imports: java.util.List
class InputPreferImportAddImportArrayTwoDimsSliceViolation {
	List<String>[][] grid;
}
// === end ===

// === case: add_import_beside_unreadable_static_on_demand ===
// imports: static com.unknown.Missing.*
// imports: java.util.List
class InputPreferImportAddImportBesideUnreadableStaticOnDemandSliceViolation {
	List<String> names;
}
// === end ===

// === case: add_import_bitwise_or_operands ===
// imports: java.util.Calendar
class InputPreferImportAddImportBitwiseOrOperandsSliceViolation {
	int mask(int flags) {
		return Integer.MAX_VALUE | flags | Calendar.YEAR;
	}
}
// === end ===

// === case: add_import_bitwise_or_variable_head ===
// imports: com.foo.Font
// imports: java.awt.*
class InputPreferImportAddImportBitwiseOrVariableHeadSliceViolation {
	Font site;

	int mask(Dimension Font) {
		return Font.width | 1;
	}
}
// === end ===

// === case: add_import_block_comment_non_use ===
// imports: java.awt.*
// imports: java.util.List
class InputPreferImportAddImportBlockCommentNonUseSliceViolation {
	/* List awt; */
	List<String> names;
}
// === end ===

// === case: add_import_call_type_witness ===
// imports: java.util.Optional
class InputPreferImportAddImportCallTypeWitnessSliceViolation {
	Object empty = Optional.<String>empty();
}
// === end ===

// === case: add_import_cast ===
// imports: java.util.List
class InputPreferImportAddImportCastSliceViolation {
	Object cast(Object source) {
		return (List<?>) source;
	}
}
// === end ===

// === case: add_import_catch ===
// imports: java.io.UncheckedIOException
class InputPreferImportAddImportCatchSliceViolation {
	void read(Runnable task) {
		try {
			task.run();
		}
		catch (UncheckedIOException e) {
			throw new IllegalStateException(e);
		}
	}
}
// === end ===

// === case: add_import_class_literal_expression ===
// imports: java.util.List
class InputPreferImportAddImportClassLiteralExpressionSliceViolation {
	Class<?> type = List.class;
}
// === end ===

// === case: add_import_comment_import_not_competing ===
// imports: com.foo.Widget
class InputPreferImportAddImportCommentImportNotCompetingSliceViolation {
	/* import com.bar.Widget; */
	Widget widget;
}
// === end ===

// === case: add_import_constructor_ref ===
// imports: java.util.ArrayList
// imports: java.util.function.Supplier
class InputPreferImportAddImportConstructorRefSliceViolation {
	Supplier<Object> make = ArrayList::new;
}
// === end ===

// === case: add_import_deep_type_arg ===
// imports: java.util.List
// imports: java.util.Map
class InputPreferImportAddImportDeepTypeArgSliceViolation {
	Map<String, Map<String, List<String>>> deep;
}
// === end ===

// === case: add_import_doubly_nested_class_site ===
// imports: java.util.List
class InputPreferImportAddImportDoublyNestedClassSiteSliceViolation {
	static class Outer {
		static class Inner {
			List<String> names;
		}
	}
}
// === end ===

// === case: add_import_e1_non_use_unchanged ===
// imports: java.util.List
class InputPreferImportAddImportE1NonUseUnchangedSliceViolation {
	List<String> names;

	void read(Runnable task) {
		try {
			task.run();
		}
		catch (IllegalStateException List) {
			throw List;
		}
	}
}
// === end ===

// === case: add_import_e4_bare_invisible_same_type ===
// package: com.etk2000.checkstyle.inputs.preferimport
class InputPreferImportAddImportE4BareInvisibleSameTypeSliceViolation {
	boolean debug = Unknown.DEBUG;
	Unknown thing;
}
// === end ===

// === case: add_import_e4_non_use ===
// package: com.etk2000.checkstyle.inputs.preferimport
class InputPreferImportAddImportE4NonUseSliceViolation {
	Unknown thing;

	void read(Runnable task) {
		try {
			task.run();
		}
		catch (IllegalStateException Unknown) {
			throw Unknown;
		}
	}
}
// === end ===

// === case: add_import_e4_same_package_unloadable ===
// package: com.etk2000.checkstyle.inputs.preferimport
class InputPreferImportAddImportE4SamePackageUnloadableSliceViolation {
	Unknown thing;
}
// === end ===

// === case: add_import_enum_constant_arg ===
// imports: java.time.Instant
class InputPreferImportAddImportEnumConstantArgSliceViolation {
	enum Clock {
		NOW(Instant.now());

		Clock(Object start) {}
	}
}
// === end ===

// === case: add_import_enum_constant_named_like_type ===
// imports: java.awt.*
// imports: java.util.List
class InputPreferImportAddImportEnumConstantNamedLikeTypeSliceViolation {
	enum Kind {
		List
	}

	List<String> names;
}
// === end ===

// === case: add_import_extends ===
// imports: java.util.AbstractList
class InputPreferImportAddImportExtendsSliceViolation {
	abstract static class Names extends AbstractList<String> {}
}
// === end ===

// === case: add_import_field_named_like_type ===
// imports: java.awt.*
// imports: java.util.List
class InputPreferImportAddImportFieldNamedLikeTypeSliceViolation {
	int List;
	List<String> names;
}
// === end ===

// === case: add_import_fold_under_directive ===
// imports: java.util.List
class InputPreferImportAddImportFoldUnderDirectiveSliceViolation {
	Object value =
			List.of(); // NOSONAR
}
// === end ===

// === case: add_import_for_each_element ===
// imports: java.time.Instant
// imports: java.util.List
class InputPreferImportAddImportForEachElementSliceViolation {
	void each(List<Instant> instants) {
		for (Instant instant : instants)
			use(instant);
	}
}
// === end ===

// === case: add_import_generic_constructor_type_arg ===
// imports: java.util.List
class InputPreferImportAddImportGenericConstructorTypeArgSliceViolation {
	Object box = new <List<String>> Box();
}
// === end ===

// === case: add_import_generic_record ===
// imports: java.util.List
class InputPreferImportAddImportGenericRecordSliceViolation {
	record Box<T>(List<T> items) {}
}
// === end ===

// === case: add_import_ignored_literal_beside_plain_site ===
// imports: com.etk2000.jia.Import
// imports: java.util.List
@Import(type = java.util.List.class, as = "L")
class InputPreferImportAddImportIgnoredLiteralBesidePlainSiteSliceViolation {
	List<String> names;
}
// === end ===

// === case: add_import_implements ===
// imports: java.io.Serializable
class InputPreferImportAddImportImplementsSliceViolation {
	static class Token implements Serializable {}
}
// === end ===

// === case: add_import_inherited_bare_use_elsewhere ===
// imports: com.foo.State
// imports: java.util.concurrent.Future
class InputPreferImportAddImportInheritedBareUseElsewhereSliceViolation {
	abstract static class Task implements Future<String> {
		State running;
	}

	State state;
}
// === end ===

// === case: add_import_instanceof ===
// imports: java.util.List
class InputPreferImportAddImportInstanceofSliceViolation {
	boolean isList(Object source) {
		return source instanceof List<?>;
	}
}
// === end ===

// === case: add_import_instanceof_pattern ===
// imports: java.util.List
class InputPreferImportAddImportInstanceofPatternSliceViolation {
	boolean isEmptyList(Object source) {
		return source instanceof List<?> list && list.isEmpty();
	}
}
// === end ===

// === case: add_import_intersection_cast ===
// imports: java.io.Serializable
class InputPreferImportAddImportIntersectionCastSliceViolation {
	Object cast(Object source) {
		return (Serializable & Runnable) source;
	}
}
// === end ===

// === case: add_import_java_lang_nested ===
// imports: java.lang.Thread.State
class InputPreferImportAddImportJavaLangNestedSliceViolation {
	State state;
}
// === end ===

// === case: add_import_javadoc_link_non_use ===
// imports: java.awt.*
// imports: java.util.List
class InputPreferImportAddImportJavadocLinkNonUseSliceViolation {
	/** See {@link List}. */
	List<String> names;
}
// === end ===

// === case: add_import_label_named_like_type ===
// imports: java.awt.*
// imports: java.util.List
class InputPreferImportAddImportLabelNamedLikeTypeSliceViolation {
	List<String> names;

	void loop() {
		List:
		for (var i = 0; i < 2; ++i)
			break List;
	}
}
// === end ===

// === case: add_import_line_comment_non_use ===
// imports: java.awt.*
// imports: java.util.List
class InputPreferImportAddImportLineCommentNonUseSliceViolation {
	// List awt;
	List<String> names;
}
// === end ===

// === case: add_import_loadable_field ===
// imports: java.util.List
class InputPreferImportAddImportLoadableFieldSliceViolation {
	List<String> names;
}
// === end ===

// === case: add_import_local ===
// imports: java.util.List
class InputPreferImportAddImportLocalSliceViolation {
	Object read() {
		final List<String> names = source();
		return names;
	}
}
// === end ===

// === case: add_import_method_named_like_type ===
// imports: java.awt.*
// imports: java.util.List
class InputPreferImportAddImportMethodNamedLikeTypeSliceViolation {
	List<String> names;

	void List() {}
}
// === end ===

// === case: add_import_method_ref ===
// imports: java.util.Objects
// imports: java.util.function.Predicate
class InputPreferImportAddImportMethodRefSliceViolation {
	Predicate<Object> isNull = Objects::isNull;
}
// === end ===

// === case: add_import_method_ref_named_like_type ===
// imports: java.awt.*
// imports: java.util.List
class InputPreferImportAddImportMethodRefNamedLikeTypeSliceViolation {
	List<String> names;
	Runnable task = this::List;

	void List() {}
}
// === end ===

// === case: add_import_method_type_witness ===
// imports: java.util.List
class InputPreferImportAddImportMethodTypeWitnessSliceViolation {
	Object chosen = this.<List<String>>pick();

	<T> T pick() {
		return null;
	}
}
// === end ===

// === case: add_import_multi_catch ===
// imports: java.io.UncheckedIOException
// imports: java.util.ConcurrentModificationException
class InputPreferImportAddImportMultiCatchSliceViolation {
	void read(Runnable task) {
		try {
			task.run();
		}
		catch (UncheckedIOException | ConcurrentModificationException e) {
			throw new IllegalStateException(e);
		}
	}
}
// === end ===

// === case: add_import_multi_declarator ===
// imports: java.util.List
class InputPreferImportAddImportMultiDeclaratorSliceViolation {
	List<String> first, second;
}
// === end ===

// === case: add_import_nested_annotation_value ===
// imports: java.util.List
class InputPreferImportAddImportNestedAnnotationValueSliceViolation {
	@interface Ref {
		Class<?> value();
	}

	@interface Refs {
		Ref value();
	}

	@Refs(@Ref(List.class))
	static class Marked {}
}
// === end ===

// === case: add_import_nested_class_literal_field_named_like_member ===
// imports: com.etk2000.checkstyle.testhelpers.FieldNamedLikeMember.Inner
// imports: java.util.function.Supplier
class InputPreferImportAddImportNestedClassLiteralFieldNamedLikeMemberSliceViolation {
	Object type = Inner.class;
	Supplier<Object> make = Inner::new;
}
// === end ===

// === case: add_import_nested_plain ===
// imports: java.util.Map.Entry
class InputPreferImportAddImportNestedPlainSliceViolation {
	Entry<String, String> entry;
}
// === end ===

// === case: add_import_nested_static_call ===
// imports: java.util.Map.Entry
class InputPreferImportAddImportNestedStaticCallSliceViolation {
	Object order = Entry.comparingByKey();
}
// === end ===

// === case: add_import_nested_static_call_field_named_like_member ===
// imports: com.etk2000.checkstyle.testhelpers.FieldNamedLikeMember
class InputPreferImportAddImportNestedStaticCallFieldNamedLikeMemberSliceViolation {
	int length = FieldNamedLikeMember.Inner.length();
}
// === end ===

// === case: add_import_nested_static_call_package_private_field_named_like_member ===
// package: com.etk2000.checkstyle.testhelpers
class InputPreferImportAddImportNestedStaticCallPackagePrivateFieldNamedLikeMemberSliceViolation {
	int length = FieldNamedLikeMember.Packaged.length();
}
// === end ===

// === case: add_import_nested_static_call_private_field_named_like_member ===
// imports: com.etk2000.checkstyle.testhelpers.FieldNamedLikeMember.Hidden
class InputPreferImportAddImportNestedStaticCallPrivateFieldNamedLikeMemberSliceViolation {
	int length = Hidden.length();
}
// === end ===

// === case: add_import_nested_static_call_two_levels ===
// imports: java.lang.ProcessBuilder.Redirect.Type
class InputPreferImportAddImportNestedStaticCallTwoLevelsSliceViolation {
	Object type = Type.valueOf("PIPE");
}
// === end ===

// === case: add_import_nested_unrelated_java_on_demand ===
// imports: java.io.*
// imports: java.util.Map.Entry
class InputPreferImportAddImportNestedUnrelatedJavaOnDemandSliceViolation {
	Entry<String, Integer> entry;
}
// === end ===

// === case: add_import_nested_with_fqn_type_arg ===
// imports: java.util.List
// imports: java.util.Map.Entry
class InputPreferImportAddImportNestedWithFqnTypeArgSliceViolation {
	Entry<String, List<String>> pair;
}
// === end ===

// === case: add_import_new ===
// imports: java.util.ArrayList
class InputPreferImportAddImportNewSliceViolation {
	Object made = new ArrayList<String>();
}
// === end ===

// === case: add_import_new_diamond ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferImportAddImportNewDiamondSliceViolation {
	List<String> names = new ArrayList<>();
}
// === end ===

// === case: add_import_outer_and_nested ===
// imports: java.util.Map
// imports: java.util.Map.Entry
class InputPreferImportAddImportOuterAndNestedSliceViolation {
	Entry<String, String> entry;
	Map<String, String> map;
}
// === end ===

// === case: add_import_parameter ===
// imports: java.util.List
class InputPreferImportAddImportParameterSliceViolation {
	void accept(List<String> names) {}
}
// === end ===

// === case: add_import_raw_type ===
// imports: java.util.List
class InputPreferImportAddImportRawTypeSliceViolation {
	List names;
}
// === end ===

// === case: add_import_record_component ===
// imports: java.util.List
class InputPreferImportAddImportRecordComponentSliceViolation {
	record Holder(List<String> names) {}
}
// === end ===

// === case: add_import_return_type ===
// imports: java.util.List
class InputPreferImportAddImportReturnTypeSliceViolation {
	List<String> make() {
		return null;
	}
}
// === end ===

// === case: add_import_same_fqn_same_line ===
// imports: java.util.List
// imports: java.util.Map
class InputPreferImportAddImportSameFqnSameLineSliceViolation {
	Map<List<String>, List<Integer>> pairs;
}
// === end ===

// === case: add_import_same_fqn_two_declarations ===
// imports: java.util.List
class InputPreferImportAddImportSameFqnTwoDeclarationsSliceViolation {
	List<String> first;

	void accept(List<String> second) {}
}
// === end ===

// === case: add_import_same_fqn_type_and_expression ===
// imports: java.util.List
class InputPreferImportAddImportSameFqnTypeAndExpressionSliceViolation {
	List<String> names = List.of();
}
// === end ===

// === case: add_import_same_fqn_warning_site_stays ===
// imports: java.lang.Thread.State
class InputPreferImportAddImportSameFqnWarningSiteStaysSliceViolation {
	abstract static class Sub extends MissingSupertype {
		java.lang.Thread.State inner;
	}

	State outer;
}
// === end ===

// === case: add_import_same_package_prefix_nested ===
// package: com.etk2000.checkstyle.inputs.preferimport
// imports: com.etk2000.checkstyle.inputs.preferimport.Holder.Inner
class InputPreferImportAddImportSamePackagePrefixNestedSliceViolation {
	Inner inner;
}
// === end ===

// === case: add_import_static_call ===
// imports: java.time.Instant
class InputPreferImportAddImportStaticCallSliceViolation {
	Object now = Instant.now();
}
// === end ===

// === case: add_import_static_call_chain ===
// imports: java.time.Instant
class InputPreferImportAddImportStaticCallChainSliceViolation {
	String text = Instant.now().toString();
}
// === end ===

// === case: add_import_static_field ===
// imports: java.util.Calendar
class InputPreferImportAddImportStaticFieldSliceViolation {
	int year = Calendar.YEAR;
}
// === end ===

// === case: add_import_static_field_import_not_competing ===
// imports: com.foo.RED
// imports: static java.awt.Color.RED
class InputPreferImportAddImportStaticFieldImportNotCompetingSliceViolation {
	Object color = RED;
	RED red;
}
// === end ===

// === case: add_import_string_non_use ===
// imports: java.awt.*
// imports: java.util.List
class InputPreferImportAddImportStringNonUseSliceViolation {
	List<String> names;
	String label = "List awt;";
}
// === end ===

// === case: add_import_switch_pattern ===
// imports: java.util.List
class InputPreferImportAddImportSwitchPatternSliceViolation {
	int size(Object source) {
		return switch (source) {
			case List<?> list -> list.size();
			default -> 0;
		};
	}
}
// === end ===

// === case: add_import_text_block_import_not_competing ===
// imports: com.foo.Widget
class InputPreferImportAddImportTextBlockImportNotCompetingSliceViolation {
	String source = """
			import com.bar.Widget;
			""";
	Widget widget;
}
// === end ===

// === case: add_import_text_block_non_use ===
// imports: java.awt.*
// imports: java.util.List
class InputPreferImportAddImportTextBlockNonUseSliceViolation {
	List<String> names;
	String body = """
			List awt;
			""";
}
// === end ===

// === case: add_import_throws ===
// imports: java.io.IOException
class InputPreferImportAddImportThrowsSliceViolation {
	void read() throws IOException {}
}
// === end ===

// === case: add_import_try_resource_two_sites ===
// imports: java.io.Reader
// imports: java.io.StringReader
class InputPreferImportAddImportTryResourceTwoSitesSliceViolation {
	int read(String text) throws Exception {
		try (Reader reader = new StringReader(text)) {
			return reader.read();
		}
	}
}
// === end ===

// === case: add_import_two_fqns ===
// imports: java.util.List
// imports: java.util.Set
class InputPreferImportAddImportTwoFqnsSliceViolation {
	List<String> names;
	Set<String> tags;
}
// === end ===

// === case: add_import_type_arg ===
// imports: java.util.List
// imports: java.util.Map
class InputPreferImportAddImportTypeArgSliceViolation {
	Map<String, List<String>> byName;
}
// === end ===

// === case: add_import_unrelated_java_on_demand ===
// imports: java.io.*
// imports: java.util.List
class InputPreferImportAddImportUnrelatedJavaOnDemandSliceViolation {
	List<String> names;
}
// === end ===

// === case: add_import_varargs ===
// imports: java.util.List
class InputPreferImportAddImportVarargsSliceViolation {
	void accept(List<String>... lists) {}
}
// === end ===

// === case: add_import_variable_expression_head ===
// imports: java.awt.*
// imports: java.util.List
class InputPreferImportAddImportVariableExpressionHeadSliceViolation {
	List<String> names;

	void read(Runnable task) {
		try {
			task.run();
		}
		catch (IllegalStateException List) {
			throw new IllegalArgumentException(List.getMessage());
		}
	}
}
// === end ===

// === case: add_import_variable_method_ref_head ===
// imports: java.awt.*
// imports: java.util.List
// imports: java.util.function.Supplier
class InputPreferImportAddImportVariableMethodRefHeadSliceViolation {
	List<String> names;

	Supplier<String> dotted(GridBagConstraints List) {
		return List.insets::toString;
	}

	Supplier<String> plain(Object List) {
		return List::toString;
	}

	Supplier<String> split(Object List) {
		return List::
				toString;
	}

	Supplier<String> witness(Object List) {
		return List::<String>toString;
	}
}
// === end ===

// === case: add_import_variable_named_like_type ===
// imports: java.awt.*
// imports: java.util.List
class InputPreferImportAddImportVariableNamedLikeTypeSliceViolation {
	List<String> names;

	void read(Runnable task) {
		try {
			task.run();
		}
		catch (IllegalStateException List) {
			throw List;
		}
	}
}
// === end ===

// === case: add_import_wildcard_lower ===
// imports: java.math.BigInteger
// imports: java.util.List
class InputPreferImportAddImportWildcardLowerSliceViolation {
	List<? super BigInteger> sink;
}
// === end ===

// === case: add_import_wildcard_upper ===
// imports: java.io.Serializable
// imports: java.util.List
class InputPreferImportAddImportWildcardUpperSliceViolation {
	List<? extends Serializable> items;
}
// === end ===

// === case: line_count_prefer_import_refused ===
// imports: java.util.List
class InputPreferImportLineCountPreferImportRefusedSliceViolation {
	// CHECKSTYLE IGNORE MagicNumber FOR NEXT 1 LINES
	int alpha = 1;
	List<String> names;
}
// === end ===