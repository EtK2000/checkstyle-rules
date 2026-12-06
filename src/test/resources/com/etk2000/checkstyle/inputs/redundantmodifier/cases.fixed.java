package com.etk2000.checkstyle.inputs.redundantmodifier;

// === case: remove_final_from_resource_explicit_type ===
class InputRedundantModifierFinalResourceExplicitTypeSliceViolation {
	void m(AutoCloseable closeable) throws Exception {
		try (var resource = closeable) {
			resource.toString();
		}
	}
}
// === end ===