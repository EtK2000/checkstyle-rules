package com.etk2000.checkstyle.inputs.preferpatternmatchinginstanceof;

// === case: main ===
class InputPatternInstanceofViolation {
	// &&: cast in if-body, instanceof in && condition
	void andCastInBody(Object obj) {
		if (obj instanceof String && !((String) obj).isEmpty()) { // violation [javaRelease>=16]: Use pattern matching 'instanceof String name' instead of a cast after the 'instanceof' check.
			System.out.println(((String) obj).length()); // also a cast in body
		}
	}

	// &&: cast in right operand of && (only executes when instanceof is true)
	void andCastInCondition(Object obj) {
		if (obj instanceof String && ((String) obj).isEmpty()) // violation [javaRelease>=16]: Use pattern matching 'instanceof String name' instead of a cast after the 'instanceof' check.
			System.out.println("empty string");
	}

	void castDeepInBody(Object obj) {
		if (obj instanceof Number) { // violation [javaRelease>=16]: Use pattern matching 'instanceof Number name' instead of a cast after the 'instanceof' check.
			System.out.println("found number");
			final var n = (Number) obj;
			System.out.println(n.intValue());
		}
	}

	void castInArgument(Object obj) {
		if (obj instanceof String) { // violation [javaRelease>=16]: Use pattern matching 'instanceof String name' instead of a cast after the 'instanceof' check.
			System.out.println((String) obj);
		}
	}

	void castToLocal(Object obj) {
		if (obj instanceof String) { // violation [javaRelease>=16]: Use pattern matching 'instanceof String name' instead of a cast after the 'instanceof' check.
			final var s = (String) obj;
			System.out.println(s);
		}
	}

	void inlineCast(Object obj) {
		if (obj instanceof String) { // violation [javaRelease>=16]: Use pattern matching 'instanceof String name' instead of a cast after the 'instanceof' check.
			System.out.println(((String) obj).length());
		}
	}

	// nested ternary: inner ternary has instanceof + cast
	String nestedTernaryCast(boolean flag, Object obj) {
		return flag ? (obj instanceof String ? ((String) obj) : "") : ""; // violation [javaRelease>=16]: Use pattern matching 'instanceof String name' instead of a cast after the 'instanceof' check.
	}

	// ternary: instanceof as condition with cast in true-branch
	int ternaryCast(Object obj) {
		return obj instanceof String ? ((String) obj).length() : -1; // violation [javaRelease>=16]: Use pattern matching 'instanceof String name' instead of a cast after the 'instanceof' check.
	}
}
// === end ===

// === case: parenthesized ===
class InputPatternInstanceofParenthesizedViolation {
	// &&: parenthesizing the left operand puts an LPAREN first under LAND
	boolean andParenthesized(Object obj) {
		return (obj instanceof String) && ((String) obj).isEmpty(); // violation [javaRelease>=16]: Use pattern matching 'instanceof String name' instead of a cast after the 'instanceof' check.
	}

	// &&: both operands parenthesized, so the right one is not the next sibling either
	boolean andParenthesizedBothOperands(Object obj) {
		return (obj instanceof String) && (((String) obj).isEmpty()); // violation [javaRelease>=16]: Use pattern matching 'instanceof String name' instead of a cast after the 'instanceof' check.
	}

	// ternary: parenthesizing the condition puts an LPAREN first under QUESTION
	int ternaryParenthesized(Object obj) {
		return (obj instanceof String) ? ((String) obj).length() : -1; // violation [javaRelease>=16]: Use pattern matching 'instanceof String name' instead of a cast after the 'instanceof' check.
	}
}
// === end ===