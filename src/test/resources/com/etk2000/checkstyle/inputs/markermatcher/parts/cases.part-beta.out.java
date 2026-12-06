package com.etk2000.checkstyle.inputs.markermatcher.parts;

// === case: beta_predicate_not ===
// imports: java.util.function.Predicate
// imports: java.util.stream.Stream
// imports: static java.util.function.Predicate.not
class InputPartsBetaPredicateNotSliceViolation {
	void singleUse(Stream<String> stream) {
		final var filtered = stream.filter(not(String::isEmpty));
		System.out.println(filtered);
	}
}
// === end ===