// === case: runtime_collect_into_written_types ===
// imports: java.util.Collection
// imports: java.util.List
// imports: java.util.Objects
// imports: java.util.stream.Collectors
// imports: java.util.stream.IntStream
// imports: java.util.stream.Stream
class InputSpecificApiRuntimeCollectIntoWrittenTypesSliceViolation {
	int boxedSame() {
		final var kept = IntStream.range(0, 3).boxed().toList();
		return kept.size();
	}

	int boxedWidened() {
		final List<Number> kept = IntStream.range(0, 3).boxed().collect(Collectors.toUnmodifiableList());
		return kept.size();
	}

	int captured(List<? extends Number> source) {
		final List<Number> kept = source.stream().filter(Objects::nonNull).collect(Collectors.toUnmodifiableList());
		return kept.size();
	}

	int capturedVar(List<? extends Number> source) {
		final var kept = source.stream().filter(Objects::nonNull).toList();
		return kept.size();
	}

	int collection(List<String> names) {
		final Collection<String> kept = names.stream().filter(Objects::nonNull).sorted().toList();
		return kept.size();
	}

	int mapped(List<String> names) {
		final List<Object> kept = names.stream().map(String::trim).filter(Objects::nonNull).collect(Collectors.toUnmodifiableList());
		return kept.size();
	}

	int same(List<String> names) {
		final List<String> kept = names.stream().filter(Objects::nonNull).toList();
		return kept.size();
	}

	int streamOfSame() {
		final Collection<String> kept = Stream.of("a", "b").limit(1).toList();
		return kept.size();
	}

	int streamOfWidened() {
		final List<CharSequence> kept = Stream.of("a", "b").collect(Collectors.toUnmodifiableList());
		return kept.size();
	}

	int widened(List<String> names) {
		final List<Object> kept = names.stream().filter(Objects::nonNull).collect(Collectors.toUnmodifiableList());
		return kept.size();
	}
}
// === end ===