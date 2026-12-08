# RedundantEqualityBranchCheck auto-fix coverage

For `==` the surviving value is the else-branch's; for `!=` it's the then-branch's.

## Supported (auto-fixable)

| Pattern | Replacement | Auto-fix |
| --- | --- | --- |
| `final int r; if (a == b) r = a; else r = b; return r;` | `return b;` | Yes |
| `if (a == b) r = a; else r = b;` (no decl/return: bare collapse) | `r = b;` | Yes |
| `if (a == b) return a; else return b;` | `return b;` | Yes |
| `if (a == b) return a; return b;` (trailing return) | `return b;` | Yes |
| `if (a != b) ...` (`!=` instead of `==`) | uses then-value | Yes |
| Braced branches (`if (a == b) { r = a; } else { r = b; }`), one or both sides | `r = b;` | Yes |
| Braced decl-collapse (`final int r; if (a == b) { r = a; } else { r = b; } return r;`) | `return b;` | Yes |
| Multi-line condition (`if (a\n== b) ...`) | collapses to the surviving statement | Yes |
| Non-identifier assign target (`arr[i]`, `this.x`, `(this).x`, `super.x`, `((Foo) o).f`, `((int[]) o)[i]`, `new Foo().f`, `(new Foo()).f`, `(new int[2])[i]`, `h.get(k).f`, `self().arr[i]`, `arr[h.size()]`, or one spanning lines) | `arr[i] = b;`, the target taken verbatim from the source and a multi-line one joined onto one line (`arr[i\n+ 1]` -> `arr[i + 1] = b;`) | Yes |
| Non-identifier operand and branch value (`if (super.x != b) out[0] = super.x; else out[0] = b;`, also `this.x`, `arr[i]`, a field access) | `out[0] = super.x;` | Yes |
| If-line trailing line comment (`if (a == b) // note`) | `r = b; // note` (comment relocated) | Yes |
| If-line trailing block comment (`if (a == b) /* note */`) | `r = b; /* note */` (comment relocated) | Yes |
| The collapse is the body of code ahead of it on its first line (`else if (a == b)`, `} else if (a == b) {`, `out: if (a == b)`, `if (c) if (a == b)`, `do if (a == b) r = a; else r = b; while (r < 0);`, `void m(int a, int b) { if (a == b) r = a; else r = b; }`, `int m(int a, int b) { final int r;` above the decl-collapse) | that code kept on a line of its own, the collapsed statement one level in below it (`else` / `r = b;`) | Yes |
| A statement ahead of the collapse on its first line (`r = 1; if (a == b)`, or a text block's closing `""";`) | that statement kept on a line of its own, the collapsed statement below it at that statement's indent, not the line's (`"""` closers sit deeper); a comment on the if-line is found after the text block, not taken as text | Yes |
| Code after the collapse on its last line (`else r = b; }`, `return r; }`, `if (a == b) r = a; else r = b; ++count; // note`) | kept after the collapsed statement (`r = b; }`, `r = b; ++count; // note`), ahead of a relocated if-line comment (`r = b; } // note`) | Yes |
| A comment anywhere else in the if-else: on a body line (`// note` above `r = a;`), before an inline body (`if (a == b) /* note */ r = a;`), or several across the span (`if (a == b) // note` ... `r = b; // trailing`) | A lone comment trails the collapsed statement (`r = b; // note`, `r = b; /* note */`); several, one beside a comment the code kept after the collapse already ends in, or one after code that opens a text block (`r = b; s = """`), each go on a line of their own above it (`// note` / `r = b; // trailing`). A comment ahead of the `if` on its line stays there (`/* note */` / `r = b;`), and one after the collapse's last token stays with it, even a block comment running on below (`return b; /* dangling` / `comment */`) | Yes |

## Not supported

The fixer collapses every shape the check fires on, with one exception: a block comment the collapse
would cut apart, where it skips the fix and leaves the violation for the developer. Every other
comment is kept (see the comment row above). The remaining rows describe shapes the check never
fires on. A row naming `cannot fix: the file does not parse` is a buffer the fixer reaches only
after an earlier fix in the same pass broke it; every other row has no fix attempted.

| Pattern | Reason |
| --- | --- |
| A block comment that starts inside the collapsed code, or ahead of the `if` on its line, and runs on past that line (`if (a == b) /* note` / `*/ r = a;`), or a collapse whose first line begins inside a block comment | Skipped (`cannot collapse the if-else: a comment in it would be lost`): the collapse would keep one part of the comment and discard the other |
| Non-equality condition (`if (a > b)`) or non-if line | The condition must be `==` / `!=`; the check doesn't fire otherwise |
| If-line is the last line of the method body | Skipped (`cannot fix: the file does not parse`): no body line follows the if, so the buffer is incomplete |
| Then-line is neither an assignment nor a return (e.g. `throw new ...;`) | The then-branch is neither an assignment nor a return |
| Assign form: the if-else is truncated / incomplete | Skipped (`cannot fix: the file does not parse`): invalid Java, so there is no tree to classify |
| Assign form: no `else` line directly below | No `else` line where the assign form expects it |
| Assign form: else body is not an assignment (e.g. `throw new ...;`) | The else-branch is not an assignment |
| Then/else assign targets differ (`r = a;` then `s = b;`) | The then and else branches assign to different targets |
| Assign form: the target spans lines and holds a text block or a comment (`arr["""`, then `k""".length()] = a;`) | The target is taken verbatim from the source, and joining those lines onto one would strip the line terminator the text block's opening delimiter requires or comment out the code after the marker, so the slice refuses and the check does not fire |
| A branch value is neither equality operand (e.g. `r = c;`) | One branch value isn't `a` or `b` |
| Return form (if-else): else body is not a return statement | The else-branch is not a return statement |
| Return form (if-else): a returned value is neither equality operand | A returned value isn't `a` or `b` |
| Return form (trailing): line after the if is not a return statement | The line after the if is not a return statement |
| Return form (trailing): a returned value is neither equality operand | A returned value isn't `a` or `b` |
| Return form: no else and no trailing return below | No `else` and no trailing return after the if |

## Not flagged by check (correct behavior, not a limitation)

| Pattern | Reason |
| --- | --- |
| Branches use a third operand (e.g. `r = c;`) | The check doesn't fire |
| Operands or branch values impure (method calls, increments) | The check doesn't fire |

## Degrades to bare collapse (fixer fixes, but to a less-collapsed form)

When the optional uninitialized `T r;` decl (`final` or not) and `return r;` trailing return aren't present
(or don't match), the fixer collapses just the if-else and leaves the decl/return
for the developer:

| Pattern | Replacement |
| --- | --- |
| Statement above the if isn't an uninitialized `T r;` decl (e.g. `int r = 0;`, or no decl) | Bare-collapse `r = b;`; decl/return untouched |
| Trailing line below the else doesn't match `return r;` | Same fall-through |
| Decl line variable name differs from the then-target | Same fall-through |
| Trailing return variable differs from the then-target | Same fall-through |
| The declaration names another variable too (`int s = compute(), r;`, `int r, s;` with `s` the target) | Same fall-through: deleting the statement would drop the other name and its initializer |
| The declaration sits straight in an old-style `case` group (`case 1: int r; ...`) | Same fall-through: the later cases share its scope and may use the variable (`case 2: r = 5;`). A `case 1 -> { ... }` block is a scope of its own and collapses |
| The declaration carries an annotation (`@SuppressWarnings("unused") final int r;`) | Same fall-through: deleting it would drop the annotation |
| The declared type is not the enclosing method's return type (`double r;` in a method returning `Object`), or the code sits in a lambda, constructor or initializer | Same fall-through: returning the value directly could convert it differently than assigning it did (`Integer` instead of `Double`) |
| The declared type differs from the return type as written, in a name segment, array dimension, type argument, wildcard bound or type annotation (`A.BC r;` in a method returning `AB.C`, `Object[] r;` returning `Object`, `Comparable<Integer> r;` returning `Comparable<? extends Number>`, `Comparable<? extends Number> r;` returning `Comparable<?>`, `Comparable<@A String> r;` returning `Comparable<String>`) | Same fall-through: the two types are compared as written, so only a declaration spelled exactly like the return type (`int[]`, `Outer.Inner`, `Comparable<Comparable<? super Integer>>`, `Comparable<@A String>`) goes |

Part of [auto-fix coverage](../auto-fix-coverage.md).