// === case: directive_ahead_of_rebuilt_wrapped_first_declaration_skips ===
// skip-reason: cannot consolidate: a tool directive acting on its own line would end up on a line holding names it was not written for
class InputFieldConsolidationViolationDirectiveAheadOfRebuiltWrappedFirstDeclarationSkips {
	int alpha;
	/* NOSONAR */ int zeta,
			beta;
}
// === end ===

// === case: directive_inside_rebuilt_first_initializer_skips ===
// skip-reason: cannot consolidate: a tool directive acting on its own line would end up on a line holding names it was not written for
class InputFieldConsolidationViolationDirectiveInsideRebuiltFirstInitializerSkips {
	int alpha;
	int zeta = /* NOSONAR */ 1;
}
// === end ===

// === case: directive_inside_rebuilt_first_initializer_sorted_after_initialized_skips ===
// skip-reason: cannot consolidate: a tool directive acting on its own line would end up on a line holding names it was not written for
class InputFieldConsolidationViolationDirectiveInsideRebuiltFirstInitializerSortedAfterInitializedSkips {
	int alpha = 2;
	int zeta = /* NOSONAR */ 1;
}
// === end ===

// === case: directive_on_rebuilt_first_declaration_skips ===
// skip-reason: cannot consolidate: a comment that has to move above the merged declaration is a tool directive acting on its own line
class InputFieldConsolidationViolationDirectiveOnRebuiltFirstDeclarationSkips {
	int alpha;
	int zeta /* NOSONAR */;
}
// === end ===