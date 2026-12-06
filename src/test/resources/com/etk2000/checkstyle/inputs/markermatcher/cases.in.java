package com.etk2000.checkstyle.inputs.markermatcher;

// === case: multi_fix_dead_directive ===
// multi-fix-expected
class InputMarkerMatcherMultiFixDeadDirective {
	int x;

	void m() {
		System.out.println(this.x); // violation: Remove the unnecessary 'this.' from 'this.x' (only needed when shadowing or assigning a field).
		System.out.println(this.x); // violation: Remove the unnecessary 'this.' from 'this.x' (only needed when shadowing or assigning a field).
	}
}
// === end ===

// === case: multi_fix_one_line ===
// multi-fix-expected
class InputMarkerMatcherMultiFixOneLine {
	int x;

	void m() {
		System.out.println(this.x); // violation: Remove the unnecessary 'this.' from 'this.x' (only needed when shadowing or assigning a field).
	}
}
// === end ===

// === case: multi_fix_skip ===
// skip-reason: cannot remove the 'this.' qualifier: the text between it and the member cannot be folded onto one line without losing a comment
class InputMarkerMatcherMultiFixSkip {
	int x;

	int a() {
		return this /* a
				b */ .x; // violation: Remove the unnecessary 'this.' from 'this.x' (only needed when shadowing or assigning a field).
	}

	int b() {
		return this /* c
				d */ .x; // violation: Remove the unnecessary 'this.' from 'this.x' (only needed when shadowing or assigning a field).
	}
}
// === end ===

// === case: multi_fix_stale_out ===
class InputMarkerMatcherMultiFixStaleOut {
	int x;

	void m() {
		System.out.println(this.x); // violation: Remove the unnecessary 'this.' from 'this.x' (only needed when shadowing or assigning a field).
		System.out.println(this.x); // violation: Remove the unnecessary 'this.' from 'this.x' (only needed when shadowing or assigning a field).
	}
}
// === end ===

// === case: multi_fix_up_to_date_out ===
class InputMarkerMatcherMultiFixUpToDateOut {
	int x;

	void m() {
		System.out.println(this.x); // violation: Remove the unnecessary 'this.' from 'this.x' (only needed when shadowing or assigning a field).
		System.out.println(this.x); // violation: Remove the unnecessary 'this.' from 'this.x' (only needed when shadowing or assigning a field).
	}
}
// === end ===

// === case: wrong_message ===
class InputMarkerMatcherWrongMessage {
	int x;

	void m() {
		System.out.println(this.x); // violation: completely wrong message text that the check will never emit
	}
}
// === end ===