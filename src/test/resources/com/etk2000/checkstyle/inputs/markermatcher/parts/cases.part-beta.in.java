package com.etk2000.checkstyle.inputs.markermatcher.parts;

// === case: beta_predicate_not ===
// imports: java.util.function.Predicate
// imports: java.util.stream.Stream
class InputPartsBetaPredicateNotSliceViolation {
	void singleUse(Stream<String> stream) {
		final var filtered = stream.filter(Predicate.not(String::isEmpty)); // violation [minOccurrences==1]: Replace 'Predicate.not' with a static import of 'not'.
		System.out.println(filtered);
	}
}
// === end ===