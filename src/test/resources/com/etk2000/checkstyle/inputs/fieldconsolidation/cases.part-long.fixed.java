// === case: long_initializer_interleaved_runs_fold ===
class InputFieldConsolidationViolationLongInitializerInterleavedRunsFold {
	int alpha, gamma;
	int beta = 1_000_000 + 2_000_000 + 3_000_000;
	String first, second;
}
// === end ===

// === case: long_initializer_middle_name_of_declaration_between ===
class InputFieldConsolidationViolationLongInitializerMiddleNameOfDeclarationBetween {
	int alpha, delta;
	int beta, epsilon, gamma = 1_000_000 + 2_000_000 + 3_000_000;
}
// === end ===