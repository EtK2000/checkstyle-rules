// === case: replace_all_bare_call_inherited_from_a_qualified_jdk_supertype_returning_its_string_type_argument ===
// imports: java.util.ArrayList
class InputSpecificApiReplaceAllBareCallInheritedFromAQualifiedJdkSupertypeReturningItsStringTypeArgumentSliceViolation extends ArrayList<String> {
	String m() {
		return get(0).replace("x", "y");
	}
}
// === end ===

// === case: replace_all_bare_call_inherited_from_an_anonymous_qualified_jdk_supertype_returning_its_string_type_argument ===
// imports: java.util.ArrayList
class InputSpecificApiReplaceAllBareCallInheritedFromAnAnonymousQualifiedJdkSupertypeReturningItsStringTypeArgumentSliceViolation {
	Object m() {
		return new ArrayList<String>() {
			String first() {
				return get(0).replace("x", "y");
			}
		};
	}
}
// === end ===