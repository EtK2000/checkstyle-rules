# PreferMathMethodCheck auto-fix coverage

A qualified receiver such as `MyMath.max(` is not taken for a `Math.max(` clamp.

## Supported (auto-fixable)

| Pattern | Replacement | Auto-fix |
| --- | --- | --- |
| Multiline ternary (`?` or `:` opening its own line) | `Math.max(a, b)` | Yes, folded onto the line the expression starts on |
| Multiline ternary whose folded line passes the configured line limit (120 by default, tabs counting as 4), also one with a line already past it (`return first + second + (alpha > beta` / `? alpha` / `: beta) + padding;`) | `return first + second + (Math.max(alpha, beta)) + padding;` | Yes; the long-line re-wrap then breaks it at its operators (`return first + second + (Math.max(alpha, beta))` / `+ padding;`). A tool directive trailing the line (`: beta) + padding; // NOSONAR`) keeps it long |

## Not supported

| Pattern | Skip reason |
| --- | --- |
| Multiline ternary with a comment inside the span | `cannot rewrite the expression: nothing here is a supported Math shape, or folding it would lose a comment`. Folding into `Math.max(a, b)` would move code onto the comment's line |
| Ternary split by a comment between its operands (`a /* n */ > b ? a : b`) | Refused so the comment survives, rather than rewritten to `Math.max(a, b)` |
| `a < 0.0 ? -a : a` (floating-point zero, any spelling including `0e5` and `0x0p5f`) | `cannot rewrite the comparison: Math.abs and the branches it replaces differ on -0.0, so a floating-point zero is left alone`. The check still reports it, but it is not rewritten to `Math.abs(a)` |

## Not flagged by check (correct behavior, not a limitation)

| Pattern | Reason |
| --- | --- |
| Ternary-shaped text in a comment or string literal on the reported line | Never matched |
| A clamp bound that is not a numeric literal (`Math.max(lo, Math.min(255, v))`, `Math.max(bar(x, y), Math.min(255, v))`, `Math.max((0), Math.min(255, v))`) | Only two literal bounds tell the value apart from the inner bound and prove `lo <= hi`, which `Math.clamp` needs: it throws on `lo > hi`, where the nested calls return `lo` |
| Clamp bounds out of order (`Math.max(10, Math.min(5, v))`, `Math.min(5, Math.max(10, v))`, `Math.max(0.0, Math.min(-0.0, d))`) | `Math.clamp` throws on these bounds, and it counts `0.0` as greater than `-0.0` |
| A clamp shape with no single value (`Math.max(0, Math.min(255, 7))`, `Math.max(0, Math.min(a, b))`) | Both or neither inner argument is a literal, so no argument is the value |

## Ternary (max/min/abs)

| Pattern | Replacement | Auto-fix |
| --- | --- | --- |
| `a > b ? a : b` (4 operator variants) | `Math.max(a, b)` | Yes |
| `a < b ? a : b` (4 operator variants) | `Math.min(a, b)` | Yes |
| `a < 0 ? -a : a` (8 variants) | `Math.abs(a)` | Yes |
| `--a > b ? a : b` (prefix mutation) | `Math.max(--a, b)` | Yes |
| `(a) > (b) ? (a) : (b)` (parenthesized) | n/a | No, the check does not flag parenthesized operands or a parenthesized condition |
| `a > ++b ? a : b` (mutation on either operand) | `Math.max(a, ++b)` | Yes |
| `a > -b ? a : -b` (signed operand) | `Math.max(a, -b)` | Yes |
| `super.x > b ? super.x : b` (a field, array element or `super` field as an operand) | `Math.max(super.x, b)` | Yes |
| `aB_1 > b ? aB_1 : b` (uppercase, underscore) | `Math.max(aB_1, b)` | Yes |
| Operand with a non-ASCII identifier character | `Math.max(α, b)` | Yes, the operand class is the parser's |
| `c > 'a' ? c : 'a'` (char-literal operand) | `Math.max(c, 'a')` | Yes |
| `a > 1.5e-3 ? a : 1.5e-3` (signed exponent) | `Math.max(a, 1.5e-3)` | Yes |
| `a < 0x0 ? -a : a` (any integral zero spelling: hex, binary, underscores, `0L`) | `Math.abs(a)` | Yes |
| `a < 0x0F ? -a : a` (`F` is a hex digit, so the literal is 15, not zero) | n/a | No, the check does not flag it |
| `0x0F > 0 ? 0x0F : -0x0F` (a hex literal as the abs operand) | `Math.abs(0x0F)` | Yes |
| Chained `a > b ? a : b > c ? b : c`, inner ternary reported | `Math.max(b, c)` | Yes, the inner ternary is rewritten in place |

## Clamp (minSdk >= 35, javaRelease >= 21)

| Pattern | Replacement | Auto-fix |
| --- | --- | --- |
| `Math.max(0, Math.min(255, v))` (literal bounds, lower bound first) | `Math.clamp(v, 0, 255)` | Yes |
| `Math.min(255, Math.max(0, v))` | `Math.clamp(v, 0, 255)` | Yes |
| Reversed arg order, inner call first (`Math.max(Math.min(255, v), 0)`, `Math.min(Math.max(0, v), 255)`) | `Math.clamp(v, 0, 255)` | Yes |
| A call, cast, ternary or parenthesized expression as the value (`Math.max(0, Math.min(255, foo(a, b)))`, `(int) v`, `cond ? a : b`, `(v + 1)`) | `Math.clamp(foo(a, b), 0, 255)` and so on | Yes |
| Value written first in the inner call (`Math.max(0, Math.min(v, 255))`, `Math.min(255, Math.max(v, 0))`) | `Math.clamp(v, 0, 255)` | Yes |
| Negative, hex, `double`, `float` or equal literal bounds (`Math.max(-1, Math.min(1, v))`, `0x0`/`0xFF`, `0.5`/`1.5`, `0.5f`/`1.5f`, `5`/`5`, `-0.0`/`0.0`) | `Math.clamp(v, -1, 1)` and so on | Yes |

The clamp rewrite applies no purity or type test to the value, so two divergences are accepted
rather than gated: argument **evaluation order** changes from `A, B, C` to `C, A, B`, and a
**`long` value with `int` bounds** narrows the expression's static type to `int`. Inverted bounds,
where `Math.clamp` would throw, are not reported (see above).

The clamp value may be an arbitrary expression (casts and ternaries included), while both bounds
are numeric literals. The applied fix reproduces the arguments verbatim from the source, including
a comment written between an argument and its comma, which travels with the argument to its new
position. The violation message re-renders them from the parsed form, which is faithful for
ordinary casts and ternaries but imprecise for exotic value syntax: an `instanceof`-pattern
ternary, an intersection/annotated cast type, a call with explicit type arguments (`this.<T>foo()`
reads `this.<T>()`), an array creation (`new int[]{1, 2}[0]`), a `new` with type arguments or an
anonymous body (`new Foo<>(a)` reads `new Foo(a)`), and a lambda argument (`f(x -> x)` reads `f()`).
This affects the message text only, never the applied fix.

## If-else (max/min/abs)

| Pattern | Replacement | Auto-fix |
| --- | --- | --- |
| `if (a > b) r += a; else r += b;` (compound assign: `+=`, `-=`, `*=`, `/=`, `%=`, `&=`, `\|=`, `^=`, `<<=`, `>>=`, `>>>=`) | `r += Math.max(a, b);` | Yes |
| `var r = b; if (a > b) r = a; return r;` (init-overwrite + trailing return) | `return Math.max(a, b);` | Yes |
| `var r = b; if (a > b) r = a;` (init-overwrite, no trailing return) | `var r = Math.max(a, b);` | Yes |
| `int r; if (a > b) r = a; else r = b; return r;` (decl + assign + return) | `return Math.max(a, b);` | Yes |
| `if (a > b) r = a; else r = b;` (bare assign, no decl/return) | `r = Math.max(a, b);` | Yes |
| `if (a > b) return a; else return b;` (if-else return) | `return Math.max(a, b);` | Yes |
| `if (a > b) return a; return b;` (trailing return, no else) | `return Math.max(a, b);` | Yes |
| `int s = a, r = b; if (a > b) r = a; ...` (multi-declarator above the if) | n/a | No (skipped: `cannot rewrite the if-else: this shape is not supported`), because every declarator of such a statement shares the one type's position, so rewriting any but the first would delete the others. When the target is not the last declarator (`int r = b, s = a;`) the check does not flag it |
| `int r = 7; if (a > b) r = a; else r = b; return r;` (declaration above carries an initializer) | `r = Math.max(a, b);` | Yes, but the declaration stays: only one the if-else assigns in every branch is folded away |
| `if (a > b) r = a; else r = b; return r + 1;` (the following return is not of the target) | `r = Math.max(a, b);` | Yes, without collapsing |
| Field/array assignment target (`this.x`, `arr[i]`) | same as above | Yes |
| Field, array element or `super` field as an operand (`x > other.x`, `super.x > b`) | same as above | Yes |
| `else if (a > b) return a; else return b;` | `return Math.max(a, b);` | Yes, with the `else` kept on its own line |
| A fold whose line passes the configured line limit (120 by default, tabs counting as 4), wider than every line of the `if` or not (`if (a                     < 0)` padded past the limit, `if (first > second)` already past it) | `return Math.abs(a);` / `return Math.max(first, second);` | Yes; the long-line re-wrap then splits its arguments (`return Math.max(` / `first, second` / `);`, one per line when they do not fit on one). After a kept `else` the split body gains braces (`else {` / `return Math.max(` / ... / `}`) |
| `if (a < 0x0) r = -a; else r = a;` (any integral zero spelling: hex, binary, underscores, `0L`) | `r = Math.abs(a);` | Yes |
| `if (a < 0x0F) r = -a; else r = a;` (`F` is a hex digit, so the literal is 15, not zero) | n/a | No, the check does not flag it |
| `double a; if (a < 0.0) r = -a; else r = a;` (floating-point zero, any spelling including `0e5` and `0x0p5f`) | `Math.abs(a)` | No (skipped: `cannot rewrite the comparison: Math.abs and the branches it replaces differ on -0.0, so a floating-point zero is left alone`) |
| `double a, b; if (a > b) r = a; else r = b;` (floating-point max/min) | `r = Math.max(a, b);` | Yes, **and divergent**: the if-else yields `-0.0` for `(0.0, -0.0)` and the non-NaN operand for a NaN pair, where `Math.max` yields `0.0` and `NaN`. No type test gates it |

All if-else patterns above accept any single-statement body under any brace layout, the
`{` cuddled or on its own line on either side, and the condition or a branch value may run
across lines: the construct is resolved from the parse rather than from the lines it occupies,
and the replacement is folded onto the line the statement starts on. A blank line anywhere
inside the span (before the `else`, before the trailing `return`, between the declaration and
the `if`) is absorbed. Multi-statement bodies are not flagged by the check.

Every comment the fold would otherwise lose is merged, in source order, into one `//` comment
trailing the emitted statement; a comment after the last branch is pulled in the same way, and
one written *above* the span stays where it is. This includes a comment written between the
condition's own operands, which the expression forms refuse rather than relocate: a ternary's
replacement is an expression that may sit anywhere on its line, while the if-else's is a whole
statement with a line of its own to trail a comment on. The only refusals are these:

| Refusal | Why |
| --- | --- |
| Code before the `if` on its own line (a labelled statement, a nested one-line `if`) | the replacement would be cuddled with a statement this fixer did not write. An `else`, with or without the previous branch's closing `}` cuddled ahead of it, is the one exception, and keeps its line |
| A multi-declarator declaration the rewrite would have to consume | see the table row above |
| A declaration head or assignment target split across lines by a comment (`var /* n */` then `r = b;`, `r[/* i */` then `i] = a;`) | that text is copied verbatim into the replacement, and joining it onto one line would lose the comment |
| A comment inside the construct when the span's own last line opens a block comment or text block | the relocated comment has nowhere to go: appending it after an open literal would swallow it |
| A comment to relocate that is a tool directive (`if (a /* NOSONAR */ > b)`) or holds an escaped line break | `cannot fix: a comment the fix moves is a tool directive or holds an escaped line break, which merging it into one line comment would change`. Merged into the trailing comment, the directive would act on other lines or other code |

An `if` whose block belongs to an old-style `switch` label is rewritten, but its declaration and
trailing `return` are never folded away: such a block is not a scope of its own, so a later label
can still name a local the `return` makes unreachable there.

Known limitation: an own-line comment between the folded declaration and the `if` becomes a trailing
comment on the emitted line. `var r = b;` / `// start from b` / `if (a > b)` / `r = a;` /
`return r;` becomes `return Math.max(a, b); // start from b`. No text is lost and the result
compiles.

Part of [auto-fix coverage](../auto-fix-coverage.md).