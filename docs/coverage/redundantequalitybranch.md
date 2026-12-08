# RedundantEqualityBranchCheck auto-fix coverage

For `==` the surviving value is the else-branch's; for `!=` it's the then-branch's. The other
operand, the dropped one, is no longer evaluated at all, so the check only fires when losing that
evaluation, and swapping one operand for the other, provably changes nothing.

## Supported (auto-fixable)

| Pattern | Replacement | Auto-fix |
| --- | --- | --- |
| `final int r; if (a == b) r = a; else r = b; return r;` | `return b;` | Yes |
| `if (a == b) r = a; else r = b;` (no decl/return: bare collapse) | `r = b;` | Yes |
| The whole target parenthesized, on one or both branches (`(r) = r;` then `(r) = b;`, `((r)) = a;`, `(r) = a;` then `r = b;`), also in the decl-collapse (`final int r; if (a == b) (r) = a; else (r) = b; return r;`) | `r = b;` (the grouping parentheses dropped), `return b;` | Yes |
| `if (a == b) return a; else return b;` | `return b;` | Yes |
| `if (a == b) return a; return b;` (trailing return) | `return b;` | Yes |
| `if (a != b) ...` (`!=` instead of `==`) | uses then-value | Yes |
| Braced branches (`if (a == b) { r = a; } else { r = b; }`), one or both sides | `r = b;` | Yes |
| Braced decl-collapse (`final int r; if (a == b) { r = a; } else { r = b; } return r;`) | `return b;` | Yes |
| Multi-line condition (`if (a\n== b) ...`) | collapses to the surviving statement | Yes |
| Non-identifier assign target (`arr[i]`, `this.x`, `(this).x`, `super.x`, `((Foo) o).f`, `((int[]) o)[i]`, `new Foo().f`, `(new Foo()).f`, `(new int[2])[i]`, `h.get(k).f`, `self().arr[i]`, `arr[h.size()]`, or one spanning lines), including one that writes a name neither value reads (`arr[i++]`, `arr[this.i++]`, `(new int[2])[i++] = count;`), or that calls a method or constructor while both values are literals or locals (`arr[h.size()] = 1;`, a local, parameter, pattern variable or lambda parameter) | `arr[i] = b;`, the target taken verbatim from the source and a multi-line one joined onto one line (`arr[i\n+ 1]` -> `arr[i + 1] = b;`) | Yes |
| Non-identifier operand and branch value as the surviving operand (`if (super.x != b) out[0] = super.x; else out[0] = b;`, also `if (a == arr[i]) return a; return arr[i];`, `if (arr[i] != b) return arr[i]; return b;`, `c.f`, `Holder.counter`, `Color.RED`, a `volatile` field) | `out[0] = super.x;`, `return arr[i];` | Yes |
| Two reference operands, compared by identity (`Integer a == Integer b`, `Double a == Double b`, `String`, `Object` against `Integer`, `int[]`, a type variable, `x == null`, `this == o`, a multi-catch parameter `catch (IllegalArgumentException \| IllegalStateException e)`, whose type is their common superclass, JLS 14.20) | `return b;`, `return null;`, `return o;`, `return t;` | Yes |
| Two `boolean`, `char` or integral primitives of one type, or of two types collapsing into a primitive destination (`char a == int b` assigned to an `int`, `long a == int b` returned from a `long` method, `byte` against `short`). A sign promotes a `byte`, `short` or `char` to `int` (JLS 15.15.3-4), so `+c == d` with `char c, d` counts as `int` against `char` (`final int r; if (+c == d) r = +c; else r = d; return r;`, `if (b == -a) return b; return -a;` with `byte a, b` in an `int` method), and `+c == +d` returned as `Object` is one type. A `var` local takes its initializer's type, arithmetic included (`final var b = y + 1;` with `int y` is an `int`, JLS 5.6.2) | `return d;`, `return -a;`, `return +d;`, `return b;` | Yes |
| A dropped operand that cannot throw or initialize a class: a literal (`if (a == 0) return 0; return a;`, `'x'`, `-1`, `3000000000L`, `null`, `true`, `false`), `this`, a local, parameter (`-a`, `+a`), pattern, `switch` pattern, for-each, catch, resource or lambda parameter (`p ->`, `(p, q) ->`), or a `var` local | `return a;` | Yes |
| A dropped field of this file that is not `volatile`: bare (`plain`, or one inherited from a same-file supertype), `this.plain`, `Outer.this.plain`, `super.x`, `Outer.super.x`, `super.x` in an anonymous class or an enum constant's body, or a record component. An outer field read bare from a subclass of a classpath class counts too when that class declares the name only as a field the subclass does not inherit (`private int hidden;`, or `int packaged;` in another package, JLS 8.3), so the name binds the outer field | `return b;` | Yes |
| A dropped same-file constant, bare or qualified (`static final int LIMIT = 1 << 4;`, `Holder.LIMIT`, an interface field `int LIMIT = 16;`, `LIMIT = BASE * 2 + BASE`, `(BASE + 1) * 2`, `BASE - 1`, `static final String NAME = "n";`, `static final char MARK = 'm';`, `static final boolean ON = true;`, `static final long BIG = 3000000000L;`) | `return b;` | Yes |
| A dropped or surviving classpath field: a constant through a single or on-demand static import or qualified (`MAX_VALUE`, `MIN_VALUE` under `import static java.lang.Short.*;`, `Integer.MAX_VALUE`), a same-file constant over one (`static final int NEAR_MAX = MAX_VALUE - 1;`, `NEAR = GUARDED - 1` over an inherited protected constant), and a field inherited from a classpath supertype, read bare, as `this.y` or as `super.x`, that is public, protected, or package-private in a supertype of the same package, and is not `volatile` (`y` in a subclass of `java.awt.Point`, `count` in a subclass of `java.io.ByteArrayOutputStream`) or is a constant | `return b;`, `return y;`, `return MAX_VALUE;` | Yes. A classpath field counts as a constant only when its class file marks it as one, which javac does for exactly the fields it inlines (JLS 4.12.4) |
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
| Then/else assign targets read alike but differ (`new Box<Integer>().value = a;` then `new Box<Object>().value = b;`) | The targets are compared as written, type arguments included, so these are two different targets and the collapse would delete one of them |
| A then-branch and an else-branch of different kinds (`r = a;` then `return b;`, or `return a;` then `r = b;`) | One branch assigns and the other returns, so no single statement replaces both |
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
| Operands or branch values impure (method calls, increments, a cast, a parenthesized operand) | The check doesn't fire |
| An assign target whose evaluation may change a branch value: a write in it to a name a value reads (`arr[a++] = a;` then `arr[a++] = b;`, `arr[--b]`, `arr[a += 1]`, `arr[b = 0]`, `arr[this.count++] = count;`) or to an array element (`arr[idx[0]++]`), or a call or constructor in it while a value reads a field, a record component or an array element (`arr[h.size()] = count;`, `box.count`, `vals[0]`, `new Cell().x = count;`) | The target runs after the condition and before the value (JLS 15.26.1), so the value the collapse stores may no longer be the one the matching branch stored |
| A field read through `super` that the class's own interface also declares (`super.f` with a boxed `Integer f` in the superclass and `int f = 0;` in an interface the class implements, or a `volatile` superclass field) | `super.f` reads the superclass's field, never the interface's (JLS 15.11.2), so the box or the `volatile` read keeps the check silent |
| A classpath field hidden by a package-private one of another type, read from that package through a static import or qualified (`import static p.Consts.X;` where `Consts` declares `static final long X = 1;` and its public superclass `int X = 2`) | The name reads the hiding `long`, so the collapse would box a `Long` in one branch and an `Integer` in the other |
| `float` / `double` operands, either side (`double pick(double a, double b) { if (a == b) return a; return b; }`, `d == 0.0`, `d == -0.0`, `int a == double b`, `double a == int b`) | `-0.0 == 0.0` is true, but the two are distinguishable (`1.0 / x`, `Double.equals`), so the operands are not interchangeable |
| A primitive against a box (`Integer a == int b`, either order, whatever the destination; `Integer a == 0`; `Double a == double b`) | The comparison unboxes, so dropping the boxed operand drops its `NullPointerException`, and the collapse re-boxes instead of keeping the caller's box |
| Two different primitive types into a boxing destination (`Object r; if (a == b) r = a; else r = b;` with `long a`, `int b`, or the same as a return from a method returning `Object`), a sign's promotion included (`+c == d` with `char c, d` into an `Object`, `if (-a == b) return -a; return b;` with `byte a, b` in a method returning `Object`, the signed side dropped or kept) | One branch boxes a `Long`, the other an `Integer`, so the collapse changes the class of the result (`+c` boxes an `Integer`, `d` a `Character`) |
| A sign over a box (`if (-a == -b)` with `Integer a, b`) | The sign unboxes, so the operand's type is not proven |
| A dropped operand that can throw: `arr[i]`, `-arr[i]`, `arr.length`, `c.f` (`if (arr[i] == b) return arr[i]; return b;`) | Its `NullPointerException` or `ArrayIndexOutOfBoundsException` would disappear with it |
| A dropped static read that may initialize a class: a non-constant static of this file, bare or qualified (`counter`, `Holder.counter`), an enum constant (`Color.RED`, or `RED` through a static import), a classpath static that is not a constant, mutable or `final` (`static int counter;`, `static final int COMPUTED = Integer.parseInt("4");`, through a static import, qualified or inherited), or a static final that is not provably a constant (`static final int BLANK;` set in a static block, `static final Object BOXED = "o";`, `static final int HALF = 8 / 2;`, `REM = 9 % 4`, `NEAR = COMPUTED - 1` over a classpath non-constant, `CAST = (int) 4.5`, `PICK = 1 > 0 ? 1 : 2`, `LEN = "abc".length()`, `QUAL = Holder.HALF2 + 1` over a qualified same-file constant, `DERIVED = counter + 1` over a non-final static) | The class initialization would disappear with it. A constant initializer is only proven over literals, operators and bare names of other constants. Division and remainder are refused, since `1 / 0` is no constant and throws, and so are a cast, `?:`, a call and a qualified name, which the proof does not read |
| A dropped `volatile` field (`flag`, `this.flag`, or one inherited from a same-file supertype, bare or as `super.v`, or from a classpath one, public or protected, bare or as `this.flag`) | Dropping a volatile read drops its happens-before edge and its fresh read |
| An operand whose type is not proven: a member read through a wildcard (`box.value` with `Box<?> box`), or a multi-catch parameter whose alternatives share an interface their common superclass lacks, or that names a class of this file (`catch (MarkedA \| MarkedB e)`) | Without a proven type, neither the floating-point nor the unboxing question can be answered. A wildcard member reads as a fresh capture type on every read, which no single type stands for, and the shared interface makes a multi-catch parameter's type an intersection (JLS 4.10.4) rather than one class; only classpath alternatives are read. A false negative |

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
| The declared type is not the enclosing method's return type (`double r;` in a method returning `Object`), or the code sits in a lambda | Same fall-through: returning the value directly could convert it differently than assigning it did (`Integer` instead of `Double`) |
| The declared type differs from the return type as written, in a name segment, array dimension, type argument, wildcard bound or type annotation (`A.BC r;` in a method returning `AB.C`, `Object[] r;` returning `Object`, `Comparable<Integer> r;` returning `Comparable<? extends Number>`, `Comparable<? extends Number> r;` returning `Comparable<?>`, `Comparable<@A String> r;` returning `Comparable<String>`) | Same fall-through: the two types are compared as written, so only a declaration spelled exactly like the return type (`int[]`, `int r[];` in a method returning `int[]`, `Outer.Inner`, `Comparable<Comparable<? super Integer>>`, `Comparable<@A String>`) goes |

Part of [auto-fix coverage](../auto-fix-coverage.md).