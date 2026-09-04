// === case: default_package_emits_simple_name_only ===
class T {
	private static final int X = Foo.X;
}
// === end ===

// === case: explicit_import_wins_over_sibling ===
package x;
import other.Foo;
class T {
	private static final int X = Foo.X;
}
// === end ===

// === case: multi_var_alias_qualified_by_same_package_class_in_kept_initializer ===
package x.y;
import foo.Foo;
class T {
	private static final int A = Foo.A, C = Helper.A + 1;
}
// === end ===

// === case: multi_var_partial_keep_on_bom_line_rebuilds_at_member_indent ===
﻿class T { private static final int X = Integer.MAX_VALUE, y = 1;
}
// === end ===

// === case: package_line_with_trailing_comment_recognized ===
package foo.bar; // a trailing comment
class T {
	private static final int X = Foo.X;
}
// === end ===

// === case: package_with_internal_whitespace_is_sanitized ===
package foo . bar;
class T {
	private static final int X = Foo.X;
}
// === end ===

// === case: same_package_helper ===
package x.y; class Helper { static final int MAX = 100; }
// === end ===

// === case: same_package_resolution_uses_sibling_file ===
package x.y;
class T {
	private static final int MAX = Helper.MAX;
}
// === end ===

// === case: same_package_resolution_with_leading_bom_uses_sibling_file ===
﻿package x.y;
class T {
	private static final int MAX = Helper.MAX;
}
// === end ===

// === case: sibling_foo ===
class Foo {}
// === end ===

// === case: sibling_wins_over_wildcard ===
package x;
import wild.*;
class T {
	private static final int X = Foo.X;
}
// === end ===
