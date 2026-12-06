package com.etk2000.checkstyle.inputs.markermatcher;

// === case: multi_fix_dead_directive ===
class InputMarkerMatcherMultiFixDeadDirective {
	int x;

	void m() {
		System.out.println(x);
		System.out.println(x);
	}
}
// === end ===

// === case: multi_fix_one_line ===
// multi-fix-expected
class InputMarkerMatcherMultiFixOneLine {
	int x;

	void m() {
		System.out.println(x);
	}
}
// === end ===

// === case: multi_fix_skip ===
// skip-reason: cannot remove the 'this.' qualifier: the text between it and the member cannot be folded onto one line without losing a comment
class InputMarkerMatcherMultiFixSkip {
	int x;

	int a() {
		return this /* a
				b */ .x;
	}

	int b() {
		return this /* c
				d */ .x;
	}
}
// === end ===

// === case: multi_fix_stale_out ===
class InputMarkerMatcherMultiFixStaleOut {
	int x;

	void m() {
		System.out.println(x);
		System.out.println(this.x);
	}
}
// === end ===

// === case: multi_fix_up_to_date_out ===
class InputMarkerMatcherMultiFixUpToDateOut {
	int x;

	void m() {
		System.out.println(x);
		System.out.println(x);
	}
}
// === end ===

// === case: wrong_message ===
class InputMarkerMatcherWrongMessage {
	int x;

	void m() {
		System.out.println(x);
	}
}
// === end ===