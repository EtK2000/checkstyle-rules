package com.etk2000.checkstyle.inputs.preferimport;

// === case: add_import_annotation_array_value ===
class InputPreferImportAddImportAnnotationArrayValueSliceViolation {
	@interface Refs {
		Class<?>[] value();
	}

	@Refs({java.util.List.class, java.util.Set.class}) // violation: Use an import instead of fully qualified name 'java.util.List'. // violation: Use an import instead of fully qualified name 'java.util.Set'.
	static class Marked {}
}
// === end ===

// === case: add_import_annotation_class_literal ===
class InputPreferImportAddImportAnnotationClassLiteralSliceViolation {
	@interface Ref {
		Class<?> value();
	}

	@Ref(java.util.List.class) // violation: Use an import instead of fully qualified name 'java.util.List'.
	static class Marked {}
}
// === end ===

// === case: add_import_annotation_constant ===
class InputPreferImportAddImportAnnotationConstantSliceViolation {
	@interface Field {
		int value();
	}

	@Field(java.util.Calendar.YEAR) // violation: Use an import instead of fully qualified name 'java.util.Calendar'.
	static class Marked {}
}
// === end ===

// === case: add_import_annotation_name ===
class InputPreferImportAddImportAnnotationNameSliceViolation {
	void accept(@javax.annotation.Nullable String text) {} // violation: Use an import instead of fully qualified name 'javax.annotation.Nullable'.
}
// === end ===

// === case: add_import_anonymous_new ===
class InputPreferImportAddImportAnonymousNewSliceViolation {
	Object task = new java.util.TimerTask() { // violation: Use an import instead of fully qualified name 'java.util.TimerTask'.
		@Override
		public void run() {}
	};
}
// === end ===

// === case: add_import_array ===
class InputPreferImportAddImportArraySliceViolation {
	java.util.List<String>[] lists; // violation: Use an import instead of fully qualified name 'java.util.List'.
}
// === end ===

// === case: add_import_array_two_dims ===
class InputPreferImportAddImportArrayTwoDimsSliceViolation {
	java.util.List<String>[][] grid; // violation: Use an import instead of fully qualified name 'java.util.List'.
}
// === end ===

// === case: add_import_beside_unreadable_static_on_demand ===
// imports: static com.unknown.Missing.*
class InputPreferImportAddImportBesideUnreadableStaticOnDemandSliceViolation {
	java.util.List<String> names; // violation: Use an import instead of fully qualified name 'java.util.List'.
}
// === end ===

// === case: add_import_bitwise_or_operands ===
class InputPreferImportAddImportBitwiseOrOperandsSliceViolation {
	int mask(int flags) {
		return java.lang.Integer.MAX_VALUE | flags | java.util.Calendar.YEAR; // violation: Use an import instead of fully qualified name 'java.lang.Integer'. // violation: Use an import instead of fully qualified name 'java.util.Calendar'.
	}
}
// === end ===

// === case: add_import_bitwise_or_variable_head ===
// imports: java.awt.*
class InputPreferImportAddImportBitwiseOrVariableHeadSliceViolation {
	com.foo.Font site; // violation: Use an import instead of fully qualified name 'com.foo.Font'.

	int mask(Dimension Font) {
		return Font.width | 1;
	}
}
// === end ===

// === case: add_import_block_comment_non_use ===
// imports: java.awt.*
class InputPreferImportAddImportBlockCommentNonUseSliceViolation {
	/* List awt; */
	java.util.List<String> names; // violation: Use an import instead of fully qualified name 'java.util.List'.
}
// === end ===

// === case: add_import_call_type_witness ===
class InputPreferImportAddImportCallTypeWitnessSliceViolation {
	Object empty = java.util.Optional.<String>empty(); // violation: Use an import instead of fully qualified name 'java.util.Optional'.
}
// === end ===

// === case: add_import_cast ===
class InputPreferImportAddImportCastSliceViolation {
	Object cast(Object source) {
		return (java.util.List<?>) source; // violation: Use an import instead of fully qualified name 'java.util.List'.
	}
}
// === end ===

// === case: add_import_catch ===
class InputPreferImportAddImportCatchSliceViolation {
	void read(Runnable task) {
		try {
			task.run();
		}
		catch (java.io.UncheckedIOException e) { // violation: Use an import instead of fully qualified name 'java.io.UncheckedIOException'.
			throw new IllegalStateException(e);
		}
	}
}
// === end ===

// === case: add_import_class_literal_expression ===
class InputPreferImportAddImportClassLiteralExpressionSliceViolation {
	Class<?> type = java.util.List.class; // violation: Use an import instead of fully qualified name 'java.util.List'.
}
// === end ===

// === case: add_import_comment_import_not_competing ===
class InputPreferImportAddImportCommentImportNotCompetingSliceViolation {
	/* import com.bar.Widget; */
	com.foo.Widget widget; // violation: Use an import instead of fully qualified name 'com.foo.Widget'.
}
// === end ===

// === case: add_import_constructor_ref ===
// imports: java.util.function.Supplier
class InputPreferImportAddImportConstructorRefSliceViolation {
	Supplier<Object> make = java.util.ArrayList::new; // violation: Use an import instead of fully qualified name 'java.util.ArrayList'.
}
// === end ===

// === case: add_import_deep_type_arg ===
// imports: java.util.Map
class InputPreferImportAddImportDeepTypeArgSliceViolation {
	Map<String, Map<String, java.util.List<String>>> deep; // violation: Use an import instead of fully qualified name 'java.util.List'.
}
// === end ===

// === case: add_import_doubly_nested_class_site ===
class InputPreferImportAddImportDoublyNestedClassSiteSliceViolation {
	static class Outer {
		static class Inner {
			java.util.List<String> names; // violation: Use an import instead of fully qualified name 'java.util.List'.
		}
	}
}
// === end ===

// === case: add_import_e1_non_use_unchanged ===
// imports: java.util.List
class InputPreferImportAddImportE1NonUseUnchangedSliceViolation {
	java.util.List<String> names; // violation: Use an import instead of fully qualified name 'java.util.List'.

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
	com.etk2000.checkstyle.inputs.preferimport.Unknown thing; // violation: Use an import instead of fully qualified name 'com.etk2000.checkstyle.inputs.preferimport.Unknown'.
}
// === end ===

// === case: add_import_e4_non_use ===
// package: com.etk2000.checkstyle.inputs.preferimport
class InputPreferImportAddImportE4NonUseSliceViolation {
	com.etk2000.checkstyle.inputs.preferimport.Unknown thing; // violation: Use an import instead of fully qualified name 'com.etk2000.checkstyle.inputs.preferimport.Unknown'.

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
	com.etk2000.checkstyle.inputs.preferimport.Unknown thing; // violation: Use an import instead of fully qualified name 'com.etk2000.checkstyle.inputs.preferimport.Unknown'.
}
// === end ===

// === case: add_import_enum_constant_arg ===
class InputPreferImportAddImportEnumConstantArgSliceViolation {
	enum Clock {
		NOW(java.time.Instant.now()); // violation: Use an import instead of fully qualified name 'java.time.Instant'.

		Clock(Object start) {}
	}
}
// === end ===

// === case: add_import_enum_constant_named_like_type ===
// imports: java.awt.*
class InputPreferImportAddImportEnumConstantNamedLikeTypeSliceViolation {
	enum Kind {
		List
	}

	java.util.List<String> names; // violation: Use an import instead of fully qualified name 'java.util.List'.
}
// === end ===

// === case: add_import_extends ===
class InputPreferImportAddImportExtendsSliceViolation {
	abstract static class Names extends java.util.AbstractList<String> {} // violation: Use an import instead of fully qualified name 'java.util.AbstractList'.
}
// === end ===

// === case: add_import_field_named_like_type ===
// imports: java.awt.*
class InputPreferImportAddImportFieldNamedLikeTypeSliceViolation {
	int List;
	java.util.List<String> names; // violation: Use an import instead of fully qualified name 'java.util.List'.
}
// === end ===

// === case: add_import_fold_under_directive ===
class InputPreferImportAddImportFoldUnderDirectiveSliceViolation {
	Object value = java.util. // violation: Use an import instead of fully qualified name 'java.util.List'.
			List.of(); // NOSONAR
}
// === end ===

// === case: add_import_for_each_element ===
// imports: java.util.List
class InputPreferImportAddImportForEachElementSliceViolation {
	void each(List<java.time.Instant> instants) { // violation: Use an import instead of fully qualified name 'java.time.Instant'.
		for (java.time.Instant instant : instants) // violation: Use an import instead of fully qualified name 'java.time.Instant'.
			use(instant);
	}
}
// === end ===

// === case: add_import_generic_constructor_type_arg ===
class InputPreferImportAddImportGenericConstructorTypeArgSliceViolation {
	Object box = new <java.util.List<String>> Box(); // violation: Use an import instead of fully qualified name 'java.util.List'.
}
// === end ===

// === case: add_import_generic_record ===
class InputPreferImportAddImportGenericRecordSliceViolation {
	record Box<T>(java.util.List<T> items) {} // violation: Use an import instead of fully qualified name 'java.util.List'.
}
// === end ===

// === case: add_import_ignored_literal_beside_plain_site ===
// imports: com.etk2000.jia.Import
@Import(type = java.util.List.class, as = "L")
class InputPreferImportAddImportIgnoredLiteralBesidePlainSiteSliceViolation {
	java.util.List<String> names; // violation: Use an import instead of fully qualified name 'java.util.List'.
}
// === end ===

// === case: add_import_implements ===
class InputPreferImportAddImportImplementsSliceViolation {
	static class Token implements java.io.Serializable {} // violation: Use an import instead of fully qualified name 'java.io.Serializable'.
}
// === end ===

// === case: add_import_inherited_bare_use_elsewhere ===
// imports: java.util.concurrent.Future
class InputPreferImportAddImportInheritedBareUseElsewhereSliceViolation {
	abstract static class Task implements Future<String> {
		State running;
	}

	com.foo.State state; // violation: Use an import instead of fully qualified name 'com.foo.State'.
}
// === end ===

// === case: add_import_instanceof ===
class InputPreferImportAddImportInstanceofSliceViolation {
	boolean isList(Object source) {
		return source instanceof java.util.List<?>; // violation: Use an import instead of fully qualified name 'java.util.List'.
	}
}
// === end ===

// === case: add_import_instanceof_pattern ===
class InputPreferImportAddImportInstanceofPatternSliceViolation {
	boolean isEmptyList(Object source) {
		return source instanceof java.util.List<?> list && list.isEmpty(); // violation: Use an import instead of fully qualified name 'java.util.List'.
	}
}
// === end ===

// === case: add_import_intersection_cast ===
class InputPreferImportAddImportIntersectionCastSliceViolation {
	Object cast(Object source) {
		return (java.io.Serializable & Runnable) source; // violation: Use an import instead of fully qualified name 'java.io.Serializable'.
	}
}
// === end ===

// === case: add_import_java_lang_nested ===
class InputPreferImportAddImportJavaLangNestedSliceViolation {
	java.lang.Thread.State state; // violation: Use an import instead of fully qualified name 'java.lang.Thread.State'.
}
// === end ===

// === case: add_import_javadoc_link_non_use ===
// imports: java.awt.*
class InputPreferImportAddImportJavadocLinkNonUseSliceViolation {
	/** See {@link List}. */
	java.util.List<String> names; // violation: Use an import instead of fully qualified name 'java.util.List'.
}
// === end ===

// === case: add_import_label_named_like_type ===
// imports: java.awt.*
class InputPreferImportAddImportLabelNamedLikeTypeSliceViolation {
	java.util.List<String> names; // violation: Use an import instead of fully qualified name 'java.util.List'.

	void loop() {
		List:
		for (var i = 0; i < 2; ++i)
			break List;
	}
}
// === end ===

// === case: add_import_line_comment_non_use ===
// imports: java.awt.*
class InputPreferImportAddImportLineCommentNonUseSliceViolation {
	// List awt;
	java.util.List<String> names; // violation: Use an import instead of fully qualified name 'java.util.List'.
}
// === end ===

// === case: add_import_loadable_field ===
class InputPreferImportAddImportLoadableFieldSliceViolation {
	java.util.List<String> names; // violation: Use an import instead of fully qualified name 'java.util.List'.
}
// === end ===

// === case: add_import_local ===
class InputPreferImportAddImportLocalSliceViolation {
	Object read() {
		final java.util.List<String> names = source(); // violation: Use an import instead of fully qualified name 'java.util.List'.
		return names;
	}
}
// === end ===

// === case: add_import_method_named_like_type ===
// imports: java.awt.*
class InputPreferImportAddImportMethodNamedLikeTypeSliceViolation {
	java.util.List<String> names; // violation: Use an import instead of fully qualified name 'java.util.List'.

	void List() {}
}
// === end ===

// === case: add_import_method_ref ===
// imports: java.util.function.Predicate
class InputPreferImportAddImportMethodRefSliceViolation {
	Predicate<Object> isNull = java.util.Objects::isNull; // violation: Use an import instead of fully qualified name 'java.util.Objects'.
}
// === end ===

// === case: add_import_method_ref_named_like_type ===
// imports: java.awt.*
class InputPreferImportAddImportMethodRefNamedLikeTypeSliceViolation {
	java.util.List<String> names; // violation: Use an import instead of fully qualified name 'java.util.List'.
	Runnable task = this::List;

	void List() {}
}
// === end ===

// === case: add_import_method_type_witness ===
class InputPreferImportAddImportMethodTypeWitnessSliceViolation {
	Object chosen = this.<java.util.List<String>>pick(); // violation: Use an import instead of fully qualified name 'java.util.List'.

	<T> T pick() {
		return null;
	}
}
// === end ===

// === case: add_import_multi_catch ===
class InputPreferImportAddImportMultiCatchSliceViolation {
	void read(Runnable task) {
		try {
			task.run();
		}
		catch (java.io.UncheckedIOException | java.util.ConcurrentModificationException e) { // violation: Use an import instead of fully qualified name 'java.io.UncheckedIOException'. // violation: Use an import instead of fully qualified name 'java.util.ConcurrentModificationException'.
			throw new IllegalStateException(e);
		}
	}
}
// === end ===

// === case: add_import_multi_declarator ===
class InputPreferImportAddImportMultiDeclaratorSliceViolation {
	java.util.List<String> first, second; // violation: Use an import instead of fully qualified name 'java.util.List'.
}
// === end ===

// === case: add_import_nested_annotation_value ===
class InputPreferImportAddImportNestedAnnotationValueSliceViolation {
	@interface Ref {
		Class<?> value();
	}

	@interface Refs {
		Ref value();
	}

	@Refs(@Ref(java.util.List.class)) // violation: Use an import instead of fully qualified name 'java.util.List'.
	static class Marked {}
}
// === end ===

// === case: add_import_nested_class_literal_field_named_like_member ===
// imports: java.util.function.Supplier
class InputPreferImportAddImportNestedClassLiteralFieldNamedLikeMemberSliceViolation {
	Object type = com.etk2000.checkstyle.testhelpers.FieldNamedLikeMember.Inner.class; // violation: Use an import instead of fully qualified name 'com.etk2000.checkstyle.testhelpers.FieldNamedLikeMember.Inner'.
	Supplier<Object> make = com.etk2000.checkstyle.testhelpers.FieldNamedLikeMember.Inner::new; // violation: Use an import instead of fully qualified name 'com.etk2000.checkstyle.testhelpers.FieldNamedLikeMember.Inner'.
}
// === end ===

// === case: add_import_nested_plain ===
class InputPreferImportAddImportNestedPlainSliceViolation {
	java.util.Map.Entry<String, String> entry; // violation: Use an import instead of fully qualified name 'java.util.Map.Entry'.
}
// === end ===

// === case: add_import_nested_static_call ===
class InputPreferImportAddImportNestedStaticCallSliceViolation {
	Object order = java.util.Map.Entry.comparingByKey(); // violation: Use an import instead of fully qualified name 'java.util.Map.Entry'.
}
// === end ===

// === case: add_import_nested_static_call_field_named_like_member ===
class InputPreferImportAddImportNestedStaticCallFieldNamedLikeMemberSliceViolation {
	int length = com.etk2000.checkstyle.testhelpers.FieldNamedLikeMember.Inner.length(); // violation: Use an import instead of fully qualified name 'com.etk2000.checkstyle.testhelpers.FieldNamedLikeMember'.
}
// === end ===

// === case: add_import_nested_static_call_package_private_field_named_like_member ===
// package: com.etk2000.checkstyle.testhelpers
class InputPreferImportAddImportNestedStaticCallPackagePrivateFieldNamedLikeMemberSliceViolation {
	int length = com.etk2000.checkstyle.testhelpers.FieldNamedLikeMember.Packaged.length(); // violation: Use an import instead of fully qualified name 'com.etk2000.checkstyle.testhelpers.FieldNamedLikeMember'.
}
// === end ===

// === case: add_import_nested_static_call_private_field_named_like_member ===
class InputPreferImportAddImportNestedStaticCallPrivateFieldNamedLikeMemberSliceViolation {
	int length = com.etk2000.checkstyle.testhelpers.FieldNamedLikeMember.Hidden.length(); // violation: Use an import instead of fully qualified name 'com.etk2000.checkstyle.testhelpers.FieldNamedLikeMember.Hidden'.
}
// === end ===

// === case: add_import_nested_static_call_two_levels ===
class InputPreferImportAddImportNestedStaticCallTwoLevelsSliceViolation {
	Object type = java.lang.ProcessBuilder.Redirect.Type.valueOf("PIPE"); // violation: Use an import instead of fully qualified name 'java.lang.ProcessBuilder.Redirect.Type'.
}
// === end ===

// === case: add_import_nested_unrelated_java_on_demand ===
// imports: java.io.*
class InputPreferImportAddImportNestedUnrelatedJavaOnDemandSliceViolation {
	java.util.Map.Entry<String, Integer> entry; // violation: Use an import instead of fully qualified name 'java.util.Map.Entry'.
}
// === end ===

// === case: add_import_nested_with_fqn_type_arg ===
class InputPreferImportAddImportNestedWithFqnTypeArgSliceViolation {
	java.util.Map.Entry<String, java.util.List<String>> pair; // violation: Use an import instead of fully qualified name 'java.util.Map.Entry'. // violation: Use an import instead of fully qualified name 'java.util.List'.
}
// === end ===

// === case: add_import_new ===
class InputPreferImportAddImportNewSliceViolation {
	Object made = new java.util.ArrayList<String>(); // violation: Use an import instead of fully qualified name 'java.util.ArrayList'.
}
// === end ===

// === case: add_import_new_diamond ===
// imports: java.util.List
class InputPreferImportAddImportNewDiamondSliceViolation {
	List<String> names = new java.util.ArrayList<>(); // violation: Use an import instead of fully qualified name 'java.util.ArrayList'.
}
// === end ===

// === case: add_import_outer_and_nested ===
class InputPreferImportAddImportOuterAndNestedSliceViolation {
	java.util.Map.Entry<String, String> entry; // violation: Use an import instead of fully qualified name 'java.util.Map.Entry'.
	java.util.Map<String, String> map; // violation: Use an import instead of fully qualified name 'java.util.Map'.
}
// === end ===

// === case: add_import_parameter ===
class InputPreferImportAddImportParameterSliceViolation {
	void accept(java.util.List<String> names) {} // violation: Use an import instead of fully qualified name 'java.util.List'.
}
// === end ===

// === case: add_import_raw_type ===
class InputPreferImportAddImportRawTypeSliceViolation {
	java.util.List names; // violation: Use an import instead of fully qualified name 'java.util.List'.
}
// === end ===

// === case: add_import_record_component ===
class InputPreferImportAddImportRecordComponentSliceViolation {
	record Holder(java.util.List<String> names) {} // violation: Use an import instead of fully qualified name 'java.util.List'.
}
// === end ===

// === case: add_import_return_type ===
class InputPreferImportAddImportReturnTypeSliceViolation {
	java.util.List<String> make() { // violation: Use an import instead of fully qualified name 'java.util.List'.
		return null;
	}
}
// === end ===

// === case: add_import_same_fqn_same_line ===
// imports: java.util.Map
class InputPreferImportAddImportSameFqnSameLineSliceViolation {
	Map<java.util.List<String>, java.util.List<Integer>> pairs; // violation: Use an import instead of fully qualified name 'java.util.List'. // violation: Use an import instead of fully qualified name 'java.util.List'.
}
// === end ===

// === case: add_import_same_fqn_two_declarations ===
class InputPreferImportAddImportSameFqnTwoDeclarationsSliceViolation {
	java.util.List<String> first; // violation: Use an import instead of fully qualified name 'java.util.List'.

	void accept(java.util.List<String> second) {} // violation: Use an import instead of fully qualified name 'java.util.List'.
}
// === end ===

// === case: add_import_same_fqn_type_and_expression ===
class InputPreferImportAddImportSameFqnTypeAndExpressionSliceViolation {
	java.util.List<String> names = java.util.List.of(); // violation: Use an import instead of fully qualified name 'java.util.List'. // violation: Use an import instead of fully qualified name 'java.util.List'.
}
// === end ===

// === case: add_import_same_fqn_warning_site_stays ===
class InputPreferImportAddImportSameFqnWarningSiteStaysSliceViolation {
	abstract static class Sub extends MissingSupertype {
		java.lang.Thread.State inner; // violation (warning): Consider an import instead of fully qualified name 'java.lang.Thread.State'; a class this file cannot read may give the short name another meaning.
	}

	java.lang.Thread.State outer; // violation: Use an import instead of fully qualified name 'java.lang.Thread.State'.
}
// === end ===

// === case: add_import_same_package_prefix_nested ===
// package: com.etk2000.checkstyle.inputs.preferimport
class InputPreferImportAddImportSamePackagePrefixNestedSliceViolation {
	com.etk2000.checkstyle.inputs.preferimport.Holder.Inner inner; // violation: Use an import instead of fully qualified name 'com.etk2000.checkstyle.inputs.preferimport.Holder.Inner'.
}
// === end ===

// === case: add_import_static_call ===
class InputPreferImportAddImportStaticCallSliceViolation {
	Object now = java.time.Instant.now(); // violation: Use an import instead of fully qualified name 'java.time.Instant'.
}
// === end ===

// === case: add_import_static_call_chain ===
class InputPreferImportAddImportStaticCallChainSliceViolation {
	String text = java.time.Instant.now().toString(); // violation: Use an import instead of fully qualified name 'java.time.Instant'.
}
// === end ===

// === case: add_import_static_field ===
class InputPreferImportAddImportStaticFieldSliceViolation {
	int year = java.util.Calendar.YEAR; // violation: Use an import instead of fully qualified name 'java.util.Calendar'.
}
// === end ===

// === case: add_import_static_field_import_not_competing ===
// imports: static java.awt.Color.RED
class InputPreferImportAddImportStaticFieldImportNotCompetingSliceViolation {
	Object color = RED;
	com.foo.RED red; // violation: Use an import instead of fully qualified name 'com.foo.RED'.
}
// === end ===

// === case: add_import_string_non_use ===
// imports: java.awt.*
class InputPreferImportAddImportStringNonUseSliceViolation {
	java.util.List<String> names; // violation: Use an import instead of fully qualified name 'java.util.List'.
	String label = "List awt;";
}
// === end ===

// === case: add_import_switch_pattern ===
class InputPreferImportAddImportSwitchPatternSliceViolation {
	int size(Object source) {
		return switch (source) {
			case java.util.List<?> list -> list.size(); // violation: Use an import instead of fully qualified name 'java.util.List'.
			default -> 0;
		};
	}
}
// === end ===

// === case: add_import_text_block_import_not_competing ===
class InputPreferImportAddImportTextBlockImportNotCompetingSliceViolation {
	String source = """
			import com.bar.Widget;
			""";
	com.foo.Widget widget; // violation: Use an import instead of fully qualified name 'com.foo.Widget'.
}
// === end ===

// === case: add_import_text_block_non_use ===
// imports: java.awt.*
class InputPreferImportAddImportTextBlockNonUseSliceViolation {
	java.util.List<String> names; // violation: Use an import instead of fully qualified name 'java.util.List'.
	String body = """
			List awt;
			""";
}
// === end ===

// === case: add_import_throws ===
class InputPreferImportAddImportThrowsSliceViolation {
	void read() throws java.io.IOException {} // violation: Use an import instead of fully qualified name 'java.io.IOException'.
}
// === end ===

// === case: add_import_try_resource_two_sites ===
class InputPreferImportAddImportTryResourceTwoSitesSliceViolation {
	int read(String text) throws Exception {
		try (java.io.Reader reader = new java.io.StringReader(text)) { // violation: Use an import instead of fully qualified name 'java.io.Reader'. // violation: Use an import instead of fully qualified name 'java.io.StringReader'.
			return reader.read();
		}
	}
}
// === end ===

// === case: add_import_two_fqns ===
class InputPreferImportAddImportTwoFqnsSliceViolation {
	java.util.List<String> names; // violation: Use an import instead of fully qualified name 'java.util.List'.
	java.util.Set<String> tags; // violation: Use an import instead of fully qualified name 'java.util.Set'.
}
// === end ===

// === case: add_import_type_arg ===
// imports: java.util.Map
class InputPreferImportAddImportTypeArgSliceViolation {
	Map<String, java.util.List<String>> byName; // violation: Use an import instead of fully qualified name 'java.util.List'.
}
// === end ===

// === case: add_import_unrelated_java_on_demand ===
// imports: java.io.*
class InputPreferImportAddImportUnrelatedJavaOnDemandSliceViolation {
	java.util.List<String> names; // violation: Use an import instead of fully qualified name 'java.util.List'.
}
// === end ===

// === case: add_import_varargs ===
class InputPreferImportAddImportVarargsSliceViolation {
	void accept(java.util.List<String>... lists) {} // violation: Use an import instead of fully qualified name 'java.util.List'.
}
// === end ===

// === case: add_import_variable_expression_head ===
// imports: java.awt.*
class InputPreferImportAddImportVariableExpressionHeadSliceViolation {
	java.util.List<String> names; // violation: Use an import instead of fully qualified name 'java.util.List'.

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
// imports: java.util.function.Supplier
class InputPreferImportAddImportVariableMethodRefHeadSliceViolation {
	java.util.List<String> names; // violation: Use an import instead of fully qualified name 'java.util.List'.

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
class InputPreferImportAddImportVariableNamedLikeTypeSliceViolation {
	java.util.List<String> names; // violation: Use an import instead of fully qualified name 'java.util.List'.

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
// imports: java.util.List
class InputPreferImportAddImportWildcardLowerSliceViolation {
	List<? super java.math.BigInteger> sink; // violation: Use an import instead of fully qualified name 'java.math.BigInteger'.
}
// === end ===

// === case: add_import_wildcard_upper ===
// imports: java.util.List
class InputPreferImportAddImportWildcardUpperSliceViolation {
	List<? extends java.io.Serializable> items; // violation: Use an import instead of fully qualified name 'java.io.Serializable'.
}
// === end ===

// === case: line_count_prefer_import_refused ===
class InputPreferImportLineCountPreferImportRefusedSliceViolation {
	// CHECKSTYLE IGNORE MagicNumber FOR NEXT 1 LINES
	int alpha = 1;
	java.util.List<String> names; // violation: Use an import instead of fully qualified name 'java.util.List'.
}
// === end ===