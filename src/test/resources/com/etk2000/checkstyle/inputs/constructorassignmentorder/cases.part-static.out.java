package com.etk2000.checkstyle.inputs.constructorassignmentorder;

// === case: effect_boolean_get_boolean_after_set_property_warns ===
class InputConstructorAssignEffectBooleanGetBooleanAfterSetPropertySliceViolation {
	boolean alpha;
	String beta;

	InputConstructorAssignEffectBooleanGetBooleanAfterSetPropertySliceViolation() {
		this.beta = System.setProperty("k", "true");
		this.alpha = Boolean.getBoolean("k");
	}
}
// === end ===

// === case: effect_boolean_get_boolean_warns ===
class InputConstructorAssignEffectBooleanGetBooleanSliceViolation {
	boolean alpha, beta;

	InputConstructorAssignEffectBooleanGetBooleanSliceViolation() {
		this.beta = Boolean.getBoolean("b");
		this.alpha = Boolean.getBoolean("a");
	}
}
// === end ===

// === case: effect_declared_same_name_method_warns ===
// imports: static java.util.Objects.requireNonNull
class InputConstructorAssignEffectDeclaredSameNameMethodSliceViolation {
	private static String requireNonNull(String value) {
		return value.strip();
	}

	String alpha, beta;

	InputConstructorAssignEffectDeclaredSameNameMethodSliceViolation(String alpha, String beta) {
		this.beta = requireNonNull(beta);
		this.alpha = requireNonNull(alpha);
	}
}
// === end ===

// === case: effect_imported_non_jdk_objects_warns ===
// imports: com.example.Objects
class InputConstructorAssignEffectImportedNonJdkObjectsSliceViolation {
	String alpha, beta;

	InputConstructorAssignEffectImportedNonJdkObjectsSliceViolation(String alpha, String beta) {
		this.beta = Objects.requireNonNull(beta);
		this.alpha = Objects.requireNonNullElse(alpha, "");
	}
}
// === end ===

// === case: effect_inherited_same_file_method_warns ===
// imports: static java.util.Objects.requireNonNull
class InputConstructorAssignEffectInheritedSameFileMethodSliceViolation {
	static class Base {
		String requireNonNull(String value) {
			return value.strip();
		}
	}

	static class Sub extends Base {
		String alpha, beta;

		Sub(String alpha, String beta) {
			this.beta = requireNonNull(beta);
			this.alpha = requireNonNull(alpha);
		}
	}
}
// === end ===

// === case: effect_instance_init_static_import_moves ===
// imports: static java.util.Objects.requireNonNull
class InputConstructorAssignEffectInstanceInitStaticImportSliceViolation {
	static final String SEED_A = "a", SEED_B = "b";

	String alpha, beta;

	{
		this.alpha = requireNonNull(SEED_A);
		this.beta = requireNonNull(SEED_B);
	}
}
// === end ===

// === case: effect_integer_get_integer_after_set_property_warns ===
class InputConstructorAssignEffectIntegerGetIntegerAfterSetPropertySliceViolation {
	Integer alpha;
	String beta;

	InputConstructorAssignEffectIntegerGetIntegerAfterSetPropertySliceViolation() {
		this.beta = System.setProperty("k", "1");
		this.alpha = Integer.getInteger("k");
	}
}
// === end ===

// === case: effect_integer_get_integer_warns ===
class InputConstructorAssignEffectIntegerGetIntegerSliceViolation {
	Integer alpha, beta;

	InputConstructorAssignEffectIntegerGetIntegerSliceViolation() {
		this.beta = Integer.getInteger("b");
		this.alpha = Integer.getInteger("a");
	}
}
// === end ===

// === case: effect_integer_parse_int_after_set_property_moves ===
class InputConstructorAssignEffectIntegerParseIntAfterSetPropertySliceViolation {
	int alpha;
	String beta;

	InputConstructorAssignEffectIntegerParseIntAfterSetPropertySliceViolation(String text) {
		this.alpha = Integer.parseInt(text);
		this.beta = System.setProperty("k", "1");
	}
}
// === end ===

// === case: effect_jdk_supertype_static_import_moves ===
// imports: static java.util.Objects.requireNonNull
class InputConstructorAssignEffectJdkSupertypeStaticImportSliceViolation extends Thread {
	String alpha, beta;

	InputConstructorAssignEffectJdkSupertypeStaticImportSliceViolation(String alpha, String beta) {
		this.alpha = requireNonNull(alpha);
		this.beta = requireNonNull(beta);
	}
}
// === end ===

// === case: effect_long_get_long_after_set_property_warns ===
class InputConstructorAssignEffectLongGetLongAfterSetPropertySliceViolation {
	Long alpha;
	String beta;

	InputConstructorAssignEffectLongGetLongAfterSetPropertySliceViolation() {
		this.beta = System.setProperty("k", "1");
		this.alpha = Long.getLong("k");
	}
}
// === end ===

// === case: effect_long_get_long_warns ===
class InputConstructorAssignEffectLongGetLongSliceViolation {
	Long alpha, beta;

	InputConstructorAssignEffectLongGetLongSliceViolation() {
		this.beta = Long.getLong("b");
		this.alpha = Long.getLong("a");
	}
}
// === end ===

// === case: effect_math_calls_move ===
class InputConstructorAssignEffectMathCallsSliceViolation {
	long alpha, beta;

	InputConstructorAssignEffectMathCallsSliceViolation(long x, long y, long z) {
		this.alpha = Math.max(y, z);
		this.beta = Math.abs(x);
	}
}
// === end ===

// === case: effect_math_field_read_moves ===
class InputConstructorAssignEffectMathFieldReadSliceViolation {
	double alpha;
	long beta;

	InputConstructorAssignEffectMathFieldReadSliceViolation(long x) {
		this.alpha = Math.PI;
		this.beta = Math.abs(x);
	}
}
// === end ===

// === case: effect_math_random_after_set_property_moves ===
class InputConstructorAssignEffectMathRandomAfterSetPropertySliceViolation {
	double alpha;
	String beta;

	InputConstructorAssignEffectMathRandomAfterSetPropertySliceViolation() {
		this.alpha = Math.random();
		this.beta = System.setProperty("k", "1");
	}
}
// === end ===

// === case: effect_math_random_warns ===
class InputConstructorAssignEffectMathRandomSliceViolation {
	double alpha, beta;

	InputConstructorAssignEffectMathRandomSliceViolation() {
		this.beta = Math.random();
		this.alpha = Math.random();
	}
}
// === end ===

// === case: effect_nested_class_same_name_method_moves ===
// imports: static java.util.Objects.requireNonNull
class InputConstructorAssignEffectNestedClassSameNameMethodSliceViolation {
	static class Helper {
		static String requireNonNull(String value) {
			return value.strip();
		}
	}

	String alpha, beta;

	InputConstructorAssignEffectNestedClassSameNameMethodSliceViolation(String alpha, String beta) {
		this.alpha = requireNonNull(alpha);
		this.beta = requireNonNull(beta);
	}
}
// === end ===

// === case: effect_objects_without_import_warns ===
class InputConstructorAssignEffectObjectsWithoutImportSliceViolation {
	String alpha, beta;

	InputConstructorAssignEffectObjectsWithoutImportSliceViolation(String alpha, String beta) {
		this.beta = Objects.requireNonNull(beta);
		this.alpha = Objects.requireNonNullElse(alpha, "");
	}
}
// === end ===

// === case: effect_obscured_objects_variable_warns ===
// imports: java.util.Objects
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathStaticImportBindings.Objects
class InputConstructorAssignEffectObscuredObjectsVariableSliceViolation {
	int alpha, beta;

	InputConstructorAssignEffectObscuredObjectsVariableSliceViolation(Object[] first, Object[] second) {
		this.beta = Objects.hash(first);
		this.alpha = Objects.hash(second);
	}
}
// === end ===

// === case: effect_on_demand_mixed_owners_warns ===
// imports: static java.lang.System.*
// imports: static java.util.Objects.*
class InputConstructorAssignEffectOnDemandMixedOwnersSliceViolation {
	String alpha, beta;

	InputConstructorAssignEffectOnDemandMixedOwnersSliceViolation(String alpha, String beta) {
		this.beta = requireNonNull(beta);
		this.alpha = requireNonNull(alpha);
	}
}
// === end ===

// === case: effect_on_demand_whitelisted_owners_moves ===
// imports: static java.lang.Math.*
// imports: static java.util.Objects.*
class InputConstructorAssignEffectOnDemandWhitelistedOwnersSliceViolation {
	String alpha, beta;

	InputConstructorAssignEffectOnDemandWhitelistedOwnersSliceViolation(String alpha, String beta) {
		this.alpha = requireNonNull(alpha);
		this.beta = requireNonNull(beta);
	}
}
// === end ===

// === case: effect_outer_class_same_name_method_warns ===
// imports: static java.util.Objects.requireNonNull
class InputConstructorAssignEffectOuterClassSameNameMethodSliceViolation {
	class Inner {
		String alpha, beta;

		Inner(String alpha, String beta) {
			this.beta = requireNonNull(beta);
			this.alpha = requireNonNull(alpha);
		}
	}

	String requireNonNull(String value) {
		return value.strip();
	}
}
// === end ===

// === case: effect_qualified_objects_moves ===
// imports: java.util.Objects
class InputConstructorAssignEffectQualifiedObjectsSliceViolation {
	String alpha, beta;

	InputConstructorAssignEffectQualifiedObjectsSliceViolation(String alpha, String beta) {
		this.alpha = Objects.requireNonNullElse(alpha, "");
		this.beta = Objects.requireNonNull(beta);
	}
}
// === end ===

// === case: effect_qualified_user_class_warns ===
class InputConstructorAssignEffectQualifiedUserClassSliceViolation {
	static class Registry {
		static int count;

		static int register(String value) {
			return ++count + value.length();
		}
	}

	int alpha, beta;

	InputConstructorAssignEffectQualifiedUserClassSliceViolation(String first, String second) {
		this.beta = Registry.register(first);
		this.alpha = Registry.register(second);
	}
}
// === end ===

// === case: effect_shadowed_math_class_warns ===
class InputConstructorAssignEffectShadowedMathClassSliceViolation {
	static class Math {
		static int calls;

		static long abs(long value) {
			++calls;
			return value;
		}

		static long max(long left, long right) {
			++calls;
			return left;
		}
	}

	long alpha, beta;

	InputConstructorAssignEffectShadowedMathClassSliceViolation(long x, long y, long z) {
		this.beta = Math.abs(x);
		this.alpha = Math.max(y, z);
	}
}
// === end ===

// === case: effect_single_static_import_beats_on_demand_moves ===
// imports: static java.lang.System.*
// imports: static java.util.Objects.requireNonNull
class InputConstructorAssignEffectSingleStaticImportBeatsOnDemandSliceViolation {
	String alpha, beta;

	InputConstructorAssignEffectSingleStaticImportBeatsOnDemandSliceViolation(String alpha, String beta) {
		this.alpha = requireNonNull(alpha);
		this.beta = requireNonNull(beta);
	}
}
// === end ===

// === case: effect_static_import_and_bound_chain_read_moves ===
// imports: static com.example.Util.bump
class InputConstructorAssignEffectStaticImportAndBoundChainReadSliceViolation {
	static class Holder {
		int count;
		Holder inner;
	}

	int alpha, beta;

	InputConstructorAssignEffectStaticImportAndBoundChainReadSliceViolation(Holder holder) {
		this.alpha = holder.inner.count;
		this.beta = bump();
	}
}
// === end ===

// === case: effect_static_import_and_qualified_objects_moves ===
// imports: java.util.Objects
// imports: static java.util.Objects.requireNonNull
class InputConstructorAssignEffectStaticImportAndQualifiedObjectsSliceViolation {
	String alpha, beta;

	InputConstructorAssignEffectStaticImportAndQualifiedObjectsSliceViolation(String alpha, String beta) {
		this.alpha = Objects.requireNonNullElse(alpha, "");
		this.beta = requireNonNull(beta);
	}
}
// === end ===

// === case: effect_static_import_and_qualified_stateful_class_warns ===
// imports: static java.lang.System.nanoTime
class InputConstructorAssignEffectStaticImportAndQualifiedStatefulClassSliceViolation {
	long alpha, beta;

	InputConstructorAssignEffectStaticImportAndQualifiedStatefulClassSliceViolation() {
		this.beta = nanoTime();
		this.alpha = System.currentTimeMillis();
	}
}
// === end ===

// === case: effect_static_import_and_resolved_nested_read_moves ===
// imports: static com.example.Util.bump
class InputConstructorAssignEffectStaticImportAndResolvedNestedReadSliceViolation {
	static class Holder {
		static class Inner {
			static int count;
		}
	}

	int alpha, beta;

	InputConstructorAssignEffectStaticImportAndResolvedNestedReadSliceViolation() {
		this.alpha = Holder.Inner.count;
		this.beta = bump();
	}
}
// === end ===

// === case: effect_static_import_and_unresolved_nested_read_warns ===
// imports: static com.example.Outer.Inner.bump
class InputConstructorAssignEffectStaticImportAndUnresolvedNestedReadSliceViolation {
	int alpha, beta;

	InputConstructorAssignEffectStaticImportAndUnresolvedNestedReadSliceViolation() {
		this.beta = bump();
		this.alpha = Outer.Inner.count;
	}
}
// === end ===

// === case: effect_static_import_and_unresolved_qualified_call_warns ===
// imports: static com.example.Util.bump
class InputConstructorAssignEffectStaticImportAndUnresolvedQualifiedCallSliceViolation {
	int alpha, beta;

	InputConstructorAssignEffectStaticImportAndUnresolvedQualifiedCallSliceViolation() {
		this.beta = bump();
		this.alpha = com.example.Util.peek();
	}
}
// === end ===

// === case: effect_static_import_and_unresolved_qualified_read_warns ===
// imports: static com.example.Util.bump
class InputConstructorAssignEffectStaticImportAndUnresolvedQualifiedReadSliceViolation {
	int alpha, beta;

	InputConstructorAssignEffectStaticImportAndUnresolvedQualifiedReadSliceViolation() {
		this.beta = bump();
		this.alpha = com.example.Util.count;
	}
}
// === end ===

// === case: effect_static_import_call_in_lambda_moves ===
// imports: java.util.List
// imports: static java.util.Objects.requireNonNull
class InputConstructorAssignEffectStaticImportCallInLambdaSliceViolation {
	int beta;
	long alpha;

	InputConstructorAssignEffectStaticImportCallInLambdaSliceViolation(List<String> first, List<String> second) {
		this.alpha = second.stream().map(v -> requireNonNull(v, "v")).count();
		this.beta = first.size();
	}
}
// === end ===

// === case: effect_static_import_call_passing_this_warns ===
// imports: static java.util.Objects.requireNonNull
class InputConstructorAssignEffectStaticImportCallPassingThisSliceViolation {
	int alpha, beta;

	InputConstructorAssignEffectStaticImportCallPassingThisSliceViolation() {
		this.beta = 1;
		this.alpha = requireNonNull(this).hashCode();
	}
}
// === end ===

// === case: effect_static_import_call_shared_argument_warns ===
// imports: java.util.List
// imports: static java.util.Objects.requireNonNull
class InputConstructorAssignEffectStaticImportCallSharedArgumentSliceViolation {
	boolean alpha;
	int beta;

	InputConstructorAssignEffectStaticImportCallSharedArgumentSliceViolation(List<String> items) {
		this.beta = requireNonNull(items).size();
		this.alpha = items.add("x");
	}
}
// === end ===

// === case: effect_static_import_get_integer_after_set_property_warns ===
// imports: static java.lang.Integer.getInteger
class InputConstructorAssignEffectStaticImportGetIntegerAfterSetPropertySliceViolation {
	Integer alpha;
	String beta;

	InputConstructorAssignEffectStaticImportGetIntegerAfterSetPropertySliceViolation() {
		this.beta = System.setProperty("k", "1");
		this.alpha = getInteger("k");
	}
}
// === end ===

// === case: effect_static_import_math_moves ===
// imports: static java.lang.Math.abs
// imports: static java.lang.Math.max
class InputConstructorAssignEffectStaticImportMathSliceViolation {
	long alpha, beta;

	InputConstructorAssignEffectStaticImportMathSliceViolation(long x, long y, long z) {
		this.alpha = max(y, z);
		this.beta = abs(x);
	}
}
// === end ===

// === case: effect_static_import_math_random_warns ===
// imports: static java.lang.Math.random
class InputConstructorAssignEffectStaticImportMathRandomSliceViolation {
	double alpha, beta;

	InputConstructorAssignEffectStaticImportMathRandomSliceViolation() {
		this.beta = random();
		this.alpha = random();
	}
}
// === end ===

// === case: effect_static_import_on_demand_objects_moves ===
// imports: static java.util.Objects.*
class InputConstructorAssignEffectStaticImportOnDemandObjectsSliceViolation {
	String alpha, beta;

	InputConstructorAssignEffectStaticImportOnDemandObjectsSliceViolation(String alpha, String beta) {
		this.alpha = requireNonNull(alpha);
		this.beta = requireNonNull(beta);
	}
}
// === end ===

// === case: effect_static_import_on_demand_stateful_class_warns ===
// imports: static java.lang.System.*
class InputConstructorAssignEffectStaticImportOnDemandStatefulClassSliceViolation {
	long alpha, beta;

	InputConstructorAssignEffectStaticImportOnDemandStatefulClassSliceViolation() {
		this.beta = nanoTime();
		this.alpha = currentTimeMillis();
	}
}
// === end ===

// === case: effect_static_import_require_non_null_moves ===
// imports: static java.util.Objects.requireNonNull
class InputConstructorAssignEffectStaticImportRequireNonNullSliceViolation {
	String alpha, beta;

	InputConstructorAssignEffectStaticImportRequireNonNullSliceViolation(String alpha, String beta) {
		this.alpha = requireNonNull(alpha);
		this.beta = requireNonNull(beta);
	}
}
// === end ===

// === case: effect_static_import_stateful_class_warns ===
// imports: static java.lang.System.currentTimeMillis
// imports: static java.lang.System.nanoTime
class InputConstructorAssignEffectStaticImportStatefulClassSliceViolation {
	long alpha, beta;

	InputConstructorAssignEffectStaticImportStatefulClassSliceViolation() {
		this.beta = nanoTime();
		this.alpha = currentTimeMillis();
	}
}
// === end ===

// === case: effect_static_import_unrelated_bare_call_warns ===
// imports: static java.util.Objects.requireNonNull
class InputConstructorAssignEffectStaticImportUnrelatedBareCallSliceViolation {
	int alpha, beta;

	InputConstructorAssignEffectStaticImportUnrelatedBareCallSliceViolation() {
		this.beta = 1;
		this.alpha = compute();
	}
}
// === end ===

// === case: effect_static_import_user_class_warns ===
// imports: static com.etk2000.checkstyle.inputs.constructorassignmentorder.InputConstructorAssignEffectStaticImportUserClassSliceViolation.Registry.register
class InputConstructorAssignEffectStaticImportUserClassSliceViolation {
	static class Registry {
		static int count;

		static int register(String value) {
			return ++count + value.length();
		}
	}

	int alpha, beta;

	InputConstructorAssignEffectStaticImportUserClassSliceViolation(String first, String second) {
		this.beta = register(first);
		this.alpha = register(second);
	}
}
// === end ===

// === case: effect_strict_math_calls_move ===
class InputConstructorAssignEffectStrictMathCallsSliceViolation {
	double alpha, beta;

	InputConstructorAssignEffectStrictMathCallsSliceViolation(double x, double y) {
		this.alpha = StrictMath.cbrt(y);
		this.beta = StrictMath.sqrt(x);
	}
}
// === end ===

// === case: effect_strict_math_random_warns ===
class InputConstructorAssignEffectStrictMathRandomSliceViolation {
	double alpha, beta;

	InputConstructorAssignEffectStrictMathRandomSliceViolation() {
		this.beta = StrictMath.random();
		this.alpha = StrictMath.random();
	}
}
// === end ===

// === case: effect_unresolved_class_call_result_read_moves ===
class InputConstructorAssignEffectUnresolvedClassCallResultReadSliceViolation {
	int alpha, beta;

	InputConstructorAssignEffectUnresolvedClassCallResultReadSliceViolation() {
		this.alpha = Util.make().count;
		this.beta = 1;
	}
}
// === end ===

// === case: effect_unresolved_class_read_moves ===
class InputConstructorAssignEffectUnresolvedClassReadSliceViolation {
	int alpha, beta;

	InputConstructorAssignEffectUnresolvedClassReadSliceViolation() {
		this.alpha = Util.count;
		this.beta = 1;
	}
}
// === end ===

// === case: effect_unseen_supertype_static_import_warns ===
// imports: static java.util.Objects.requireNonNull
class InputConstructorAssignEffectUnseenSupertypeStaticImportSliceViolation extends InputConstructorAssignUnseenBase {
	String alpha, beta;

	InputConstructorAssignEffectUnseenSupertypeStaticImportSliceViolation(String alpha, String beta) {
		this.beta = requireNonNull(beta);
		this.alpha = requireNonNull(alpha);
	}
}
// === end ===

// === case: effect_whitelist_arrays_moves ===
// imports: java.util.Arrays
class InputConstructorAssignEffectWhitelistArraysSliceViolation {
	int beta;
	String alpha;

	InputConstructorAssignEffectWhitelistArraysSliceViolation(int[] first, int[] second) {
		this.alpha = Arrays.toString(second);
		this.beta = Arrays.hashCode(first);
	}
}
// === end ===

// === case: effect_whitelist_arrays_view_argument_warns ===
// imports: java.util.Arrays
class InputConstructorAssignEffectWhitelistArraysViewArgumentSliceViolation {
	String alpha, beta;

	InputConstructorAssignEffectWhitelistArraysViewArgumentSliceViolation(String[] items) {
		this.beta = Arrays.asList(items).set(0, "x");
		this.alpha = items[0];
	}
}
// === end ===

// === case: effect_whitelist_boolean_statics_moves ===
class InputConstructorAssignEffectWhitelistBooleanStaticsSliceViolation {
	boolean beta;
	String alpha;

	InputConstructorAssignEffectWhitelistBooleanStaticsSliceViolation(boolean flag, String text) {
		this.alpha = Boolean.toString(flag);
		this.beta = Boolean.parseBoolean(text);
	}
}
// === end ===

// === case: effect_whitelist_byte_statics_moves ===
class InputConstructorAssignEffectWhitelistByteStaticsSliceViolation {
	byte beta;
	String alpha;

	InputConstructorAssignEffectWhitelistByteStaticsSliceViolation(String text, byte value) {
		this.alpha = Byte.toString(value);
		this.beta = Byte.parseByte(text);
	}
}
// === end ===

// === case: effect_whitelist_character_statics_moves ===
class InputConstructorAssignEffectWhitelistCharacterStaticsSliceViolation {
	boolean alpha;
	char beta;

	InputConstructorAssignEffectWhitelistCharacterStaticsSliceViolation(char letter, char symbol) {
		this.alpha = Character.isDigit(symbol);
		this.beta = Character.toUpperCase(letter);
	}
}
// === end ===

// === case: effect_whitelist_collection_factories_moves ===
// imports: java.util.List
class InputConstructorAssignEffectWhitelistCollectionFactoriesSliceViolation {
	List<String> alpha, beta;

	InputConstructorAssignEffectWhitelistCollectionFactoriesSliceViolation(String first, List<String> items) {
		this.alpha = List.copyOf(items);
		this.beta = List.of(first);
	}
}
// === end ===

// === case: effect_whitelist_comparator_statics_moves ===
// imports: java.util.Comparator
class InputConstructorAssignEffectWhitelistComparatorStaticsSliceViolation {
	Comparator<String> alpha, beta;

	InputConstructorAssignEffectWhitelistComparatorStaticsSliceViolation() {
		this.alpha = Comparator.naturalOrder();
		this.beta = Comparator.reverseOrder();
	}
}
// === end ===

// === case: effect_whitelist_double_statics_moves ===
class InputConstructorAssignEffectWhitelistDoubleStaticsSliceViolation {
	double beta;
	String alpha;

	InputConstructorAssignEffectWhitelistDoubleStaticsSliceViolation(String text, double value) {
		this.alpha = Double.toString(value);
		this.beta = Double.parseDouble(text);
	}
}
// === end ===

// === case: effect_whitelist_float_statics_moves ===
class InputConstructorAssignEffectWhitelistFloatStaticsSliceViolation {
	float beta;
	String alpha;

	InputConstructorAssignEffectWhitelistFloatStaticsSliceViolation(String text, float value) {
		this.alpha = Float.toString(value);
		this.beta = Float.parseFloat(text);
	}
}
// === end ===

// === case: effect_whitelist_long_statics_moves ===
class InputConstructorAssignEffectWhitelistLongStaticsSliceViolation {
	long beta;
	String alpha;

	InputConstructorAssignEffectWhitelistLongStaticsSliceViolation(String text, long value) {
		this.alpha = Long.toHexString(value);
		this.beta = Long.parseLong(text);
	}
}
// === end ===

// === case: effect_whitelist_map_entry_moves ===
// imports: java.util.Map
class InputConstructorAssignEffectWhitelistMapEntrySliceViolation {
	Object alpha, beta;

	InputConstructorAssignEffectWhitelistMapEntrySliceViolation(String first, String second) {
		this.alpha = Map.of(second, "b");
		this.beta = Map.entry(first, "a");
	}
}
// === end ===

// === case: effect_whitelist_method_refs_move ===
// imports: java.util.Objects
// imports: java.util.Optional
class InputConstructorAssignEffectWhitelistMethodRefsSliceViolation {
	Optional<String> alpha, beta;

	InputConstructorAssignEffectWhitelistMethodRefsSliceViolation(Optional<Object> first, Optional<Object> second) {
		this.alpha = second.map(Objects::toString);
		this.beta = first.map(Objects::toString);
	}
}
// === end ===

// === case: effect_whitelist_optional_statics_moves ===
// imports: java.util.Optional
class InputConstructorAssignEffectWhitelistOptionalStaticsSliceViolation {
	Optional<String> alpha, beta;

	InputConstructorAssignEffectWhitelistOptionalStaticsSliceViolation(String first) {
		this.alpha = Optional.empty();
		this.beta = Optional.of(first);
	}
}
// === end ===

// === case: effect_whitelist_set_factories_moves ===
// imports: java.util.Set
class InputConstructorAssignEffectWhitelistSetFactoriesSliceViolation {
	Set<String> alpha, beta;

	InputConstructorAssignEffectWhitelistSetFactoriesSliceViolation(String first, Set<String> items) {
		this.alpha = Set.copyOf(items);
		this.beta = Set.of(first);
	}
}
// === end ===

// === case: effect_whitelist_short_statics_moves ===
class InputConstructorAssignEffectWhitelistShortStaticsSliceViolation {
	short beta;
	String alpha;

	InputConstructorAssignEffectWhitelistShortStaticsSliceViolation(String text, short value) {
		this.alpha = Short.toString(value);
		this.beta = Short.parseShort(text);
	}
}
// === end ===

// === case: effect_whitelist_string_statics_moves ===
// imports: java.util.List
class InputConstructorAssignEffectWhitelistStringStaticsSliceViolation {
	String alpha, beta;

	InputConstructorAssignEffectWhitelistStringStaticsSliceViolation(int value, List<String> parts) {
		this.alpha = String.join(",", parts);
		this.beta = String.valueOf(value);
	}
}
// === end ===

// === case: effect_whitelist_wrapper_statics_moves ===
class InputConstructorAssignEffectWhitelistWrapperStaticsSliceViolation {
	int beta;
	String alpha;

	InputConstructorAssignEffectWhitelistWrapperStaticsSliceViolation(String text, int value) {
		this.alpha = Integer.toHexString(value);
		this.beta = Integer.parseInt(text);
	}
}
// === end ===