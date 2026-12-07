package com.etk2000.checkstyle.inputs.markermatcher.severity;

// === case: mixed_severity ===
class InputSeverityMixedSeverity {
	int a;

	int twice() {
		final var first = a; // violation: an error marker no check emits
		return first + a; // violation (warning): a warning marker no check emits
	}
}
// === end ===

// === case: warning_only_multi_fix ===
// multi-fix-expected
class InputSeverityWarningOnlyMultiFix {
	int a;

	int get() {
		return a; // violation (warning): a warning marker no check emits
	}
}
// === end ===