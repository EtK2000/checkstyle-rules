// === case: array_list_to_list_fqn_warns ===
// imports: java.util.ArrayList
class InputCollectionInterfaceArrayListFqnSliceViolation {
	ArrayList<String> m() { return null; }
}
// === end ===

// === case: array_list_to_list_with_a_type_use_annotation_on_a_qualified_name_warns ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// imports: java.util.ArrayList
class InputCollectionInterfaceQualifiedTypeUseAnnotationSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	void f(@Ann ArrayList<String> rows) {
		System.out.println(rows);
	}
}
// === end ===

// === case: concurrent_hash_map_fqn_warns ===
// imports: java.util.concurrent.ConcurrentHashMap
class InputCollectionInterfaceConcurrentHashMapFqnSliceViolation {
	ConcurrentHashMap<String, Integer> lookup() { return null; }
}
// === end ===

// === case: constructor_collapse_ignores_a_supertype_constructor ===
// imports: java.util.List
class InputCollectionInterfaceCtorCollapseBase {
	InputCollectionInterfaceCtorCollapseBase(List<String> values) {
		System.out.println(values);
	}
}

class InputCollectionInterfaceCtorCollapseSliceViolation extends InputCollectionInterfaceCtorCollapseBase {
	InputCollectionInterfaceCtorCollapseSliceViolation(List<String> values) {
		super(values);
	}
}
// === end ===

// === case: enum_owner_splits_the_two_tiers ===
// imports: java.util.ArrayList
// imports: java.util.Set
enum InputCollectionInterfaceEnumOwnerSliceViolation {
	;

	ArrayList<String> f(Set<Integer> items) {
		return null;
	}
}
// === end ===

// === case: final_owner_splits_the_two_tiers ===
// imports: java.util.ArrayList
// imports: java.util.Set
final class InputCollectionInterfaceFinalOwnerSliceViolation {
	ArrayList<String> f(Set<Integer> items) {
		return null;
	}
}
// === end ===

// === case: hash_map_to_map_fqn_warns ===
// imports: java.util.HashMap
class InputCollectionInterfaceHashMapToMapFqnWarnSliceViolation {
	void f(HashMap<String, Integer> items) {}
}
// === end ===

// === case: private_return_type_ignores_an_import_in_a_block_comment ===
// imports: java.util.*
class InputCollectionInterfaceBlockCommentImportSliceViolation {
	/*
	import com.foo.ArrayList;
	*/
	private List<String> m() {
		return null;
	}
}
// === end ===

// === case: same_file_override_pair_is_flagged_on_both_sides_warns ===
// imports: java.util.ArrayList
class InputCollectionInterfaceOverridePairBase {
	void f(ArrayList<String> values) {
		System.out.println(values);
	}
}

class InputCollectionInterfaceOverridePairSliceViolation extends InputCollectionInterfaceOverridePairBase {
	@Override
	void f(ArrayList<String> values) {
		System.out.println(values);
	}
}
// === end ===

// === case: unloadable_supertype_still_flags_warns ===
// imports: java.util.ArrayList
class InputCollectionInterfaceUnloadableSupertypeSliceViolation extends UnknownForeignBase {
	ArrayList<String> rows(ArrayList<String> values) {
		return values;
	}
}
// === end ===