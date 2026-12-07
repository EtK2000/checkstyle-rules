package com.etk2000.checkstyle.inputs.markermatcher.severity;

// === case: mixed_severity ===
class InputSeverityMixedSeverity {
	int a;

	int twice() {
		final var first = a;
		return first + a;
	}
}
// === end ===

// === case: warning_only_multi_fix ===
class InputSeverityWarningOnlyMultiFix {
	int a;

	int get() {
		return a;
	}
}
// === end ===