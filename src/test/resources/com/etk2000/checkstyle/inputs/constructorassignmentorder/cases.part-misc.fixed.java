// === case: no_shadow_dependency_returns_skip ===
// skip-reason: cannot reorder assignments: an assignment reads a field written after it, and moving that write up would change the value read
class InputConstructorAssignNoShadowDependencyReturnsSkipSliceViolation {
	int alpha, beta;

	InputConstructorAssignNoShadowDependencyReturnsSkipSliceViolation() {
		this.beta = alpha + 1;
		this.alpha = 5;
	}
}
// === end ===

// === case: tail_local_reads_qualified_field_returns_skip ===
// skip-reason: cannot reorder assignments: moving a local past a write of the field it reads would change its value
class InputConstructorAssignTailLocalReadsQualifiedFieldSliceViolation {
	int alpha, beta;

	InputConstructorAssignTailLocalReadsQualifiedFieldSliceViolation(int x) {
		final var snapshot = beta;
		this.beta = x;
		this.alpha = x;
	}
}
// === end ===