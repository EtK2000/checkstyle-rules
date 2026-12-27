package com.etk2000.checkstyle.inputs.preferstaticimport;

// === case: collectors_filtering_two_uses ===
// imports: java.util.Set
// imports: java.util.stream.Collector
// imports: java.util.stream.Collectors
// imports: java.util.stream.Stream
class InputPreferStaticImportCollectorsFilteringTwoUsesSliceViolation {
	boolean filteringTwoUses(Stream<String> a, Stream<String> b, Collector<String, ?, Set<String>> downstream) {
		final var setA = a.collect(Collectors.filtering(String::isEmpty, downstream)); // violation [javaRelease>=9][minSdk>=33]: Replace 'Collectors.filtering' with a static import of 'filtering'.
		final var setB = b.collect(Collectors.filtering(String::isBlank, downstream)); // violation [javaRelease>=9][minSdk>=33]: Replace 'Collectors.filtering' with a static import of 'filtering'.
		return setA.containsAll(setB);
	}
}
// === end ===

// === case: collectors_grouping_by_two_uses ===
// imports: java.util.List
// imports: java.util.Map
// imports: java.util.stream.Collectors
// imports: java.util.stream.Stream
class InputPreferStaticImportCollectorsGroupingByTwoUsesSliceViolation {
	Map<Integer, List<String>> mixedCollectorsTwoUses(Stream<String> a, Stream<String> b) {
		final var groupA = a.collect(Collectors.groupingBy(String::length)); // violation [javaRelease>=8][minSdk>=24]: Replace 'Collectors.groupingBy' with a static import of 'groupingBy'.
		final var groupB = b.collect(Collectors.groupingBy(String::length)); // violation [javaRelease>=8][minSdk>=24]: Replace 'Collectors.groupingBy' with a static import of 'groupingBy'.
		groupA.putAll(groupB);
		return groupA;
	}
}
// === end ===

// === case: collectors_joining_two_uses ===
// imports: java.util.stream.Collectors
// imports: java.util.stream.Stream
class InputPreferStaticImportCollectorsJoiningTwoUsesSliceViolation {
	String joiningTwoUses(Stream<String> a, Stream<String> b) {
		final var s1 = a.collect(Collectors.joining(", ")); // violation [javaRelease>=8][minSdk>=24]: Replace 'Collectors.joining' with a static import of 'joining'.
		final var s2 = b.collect(Collectors.joining("/")); // violation [javaRelease>=8][minSdk>=24]: Replace 'Collectors.joining' with a static import of 'joining'.
		return s1 + s2;
	}
}
// === end ===

// === case: collectors_teeing_two_uses ===
// imports: java.util.stream.Collector
// imports: java.util.stream.Collectors
// imports: java.util.stream.Stream
class InputPreferStaticImportCollectorsTeeingTwoUsesSliceViolation {
	long teeingTwoUses(Stream<String> a, Stream<String> b, Collector<String, ?, Long> counter) {
		final var totalA = a.collect(Collectors.teeing(counter, counter, Long::sum)); // violation [javaRelease>=12][minSdk>=35]: Replace 'Collectors.teeing' with a static import of 'teeing'.
		final var totalB = b.collect(Collectors.teeing(counter, counter, Long::max)); // violation [javaRelease>=12][minSdk>=35]: Replace 'Collectors.teeing' with a static import of 'teeing'.
		return totalA + totalB;
	}
}
// === end ===

// === case: collectors_to_set_two_uses ===
// imports: java.util.Set
// imports: java.util.stream.Collectors
// imports: java.util.stream.Stream
class InputPreferStaticImportCollectorsToSetTwoUsesSliceViolation {
	Set<String> toSetTwoUses(Stream<String> a, Stream<String> b) {
		final var setA = a.collect(Collectors.toSet()); // violation [javaRelease>=8][minSdk>=24]: Replace 'Collectors.toSet' with a static import of 'toSet'.
		final var setB = b.collect(Collectors.toSet()); // violation [javaRelease>=8][minSdk>=24]: Replace 'Collectors.toSet' with a static import of 'toSet'.
		setA.addAll(setB);
		return setA;
	}
}
// === end ===

// === case: collectors_to_unmodifiable_set_two_uses ===
// imports: java.util.stream.Collectors
// imports: java.util.stream.Stream
class InputPreferStaticImportCollectorsToUnmodifiableSetTwoUsesSliceViolation {
	boolean toUnmodifiableSetTwoUses(Stream<String> a, Stream<String> b) {
		final var setA = a.collect(Collectors.toUnmodifiableSet()); // violation [javaRelease>=10][minSdk>=33]: Replace 'Collectors.toUnmodifiableSet' with a static import of 'toUnmodifiableSet'.
		final var setB = b.collect(Collectors.toUnmodifiableSet()); // violation [javaRelease>=10][minSdk>=33]: Replace 'Collectors.toUnmodifiableSet' with a static import of 'toUnmodifiableSet'.
		return setA.containsAll(setB);
	}
}
// === end ===