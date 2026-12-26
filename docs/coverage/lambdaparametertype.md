# LambdaParameterTypeCheck auto-fix coverage

The fixer handles all three violation types in a single pass.

## Supported (auto-fixable)

| Violation type | Pattern | Replacement |
| --- | --- | --- |
| Unnecessary parens | `(x) ->` | `x ->` |
| Use implicit (single) | `(String x) ->` / `(var x) ->` | `x ->` |
| Use implicit (multi) | `(String x, int y) ->` / `(var x, var y) ->` | `(x, y) ->` |
| Use var (single) | `(@A String x) ->` | `(@A var x) ->` |
| Use var (multi mixed) | `(@A String x, String y) ->` | `(@A var x, var y) ->` |
| Use var (multi both) | `(@A String x, @B String y) ->` | `(@A var x, @B var y) ->` |
| Use var (`final` beside an annotation, in either order or on another parameter) | `(@A final String x, String y) ->`, `(final @A String x, String y) ->`, `(@A String x, final String y) ->` | `(@A final var x, var y) ->`, `(final @A var x, var y) ->`, `(@A var x, final var y) ->` |
| Use implicit (C-style array) | `(int a[], int y) ->` / `(int a[][], int y) ->` / `(int a [], int y) ->` | `(a, y) ->` |
| Use var (C-style array) | `(@A int a[], String y) ->` | `(@A var a, var y) ->` |
| Use implicit (list across lines) | `(String x,`<br>`String y) ->` | `(x, y) ->` on the list's first line |
| Use var (list across lines) | `(@A String x,`<br>`@B String y) ->` | `(@A var x, @B var y) ->` on the first line |
| Unnecessary parens (list across lines) | `(`<br>`x) ->` | `x ->` on the first line |
| Use implicit (list across lines holding comments) | `(String x, // first`<br>`String y) -> x.compareTo(y);`, `(`<br>`/* note */ String x,`<br>`String y`<br>`) ->`, `(String x,`<br>`String y /* note */) ->` | `(x, y) -> x.compareTo(y); // first`: the comments move to one trailing `//` comment at the end of the folded line, which counts toward the configured line limit (120 by default) |

A parameter list written across lines is folded onto the line its `(` sits on, and the text before
the `(` and after the `)` is carried through verbatim, including comments on either side of the list
(`/* note */ (String x,` ... `String y) ->` keeps `/* note */`). The break may fall anywhere: after
the `(`, after a comma, before the `)`, or with the `->` on a line of its own after the `)`. When the
`->` is on a later line than the list, only the list is rewritten and the arrow's line is untouched.

Removing the explicit type from a lambda parameter drops any trailing C-style array brackets too
(`int a[]` -> `a`, not `a[]`), regardless of whitespace before the bracket. Java-style brackets on
the type (`int[] a`) are unaffected since they precede the name.

A `->`, `(`, `)`, or `,` inside a string/char literal or comment on the lambda line (e.g. an
annotation argument like `@A(")")` or a block comment between the parens and the type) does not
misdirect the fix; the literal content is preserved verbatim in the output. The list is split only on commas
outside type arguments, annotation arguments and array brackets, so `(Map<String, Integer> m,
Integer x) ->` becomes `(m, x) ->` and `(@A(x = 1, y = 2) Map<String, Integer> m, Integer x) ->`
becomes `(@A(x = 1, y = 2) var m, var x) ->`.

A block comment between the type and the name, or trailing the name, is not mistaken for the name
itself.

**A comment inside a parameter is kept when the type goes**: the rewritten list is followed by it,
so `(String x /* c */) ->` becomes `x /* c */ ->`, `(/* c */ String x) ->` becomes `x /* c */ ->`,
`(@A String x /* c */) ->` becomes `(@A var x) /* c */ ->` and `(String x, String y /* c */) ->`
becomes `(x, y) /* c */ ->`. A comment *before the annotations* of an annotated parameter stays where
it was (`(/* c */ @A String x) ->` becomes `(/* c */ @A var x) ->`).

## Not supported

Each pattern below is left alone by the fixer, and goes unreported by the check when the file
reaches it already in that shape, so it usually costs no violation rather than one that cannot be
cleared. The fixer re-decides against the buffer earlier fixes in the same pass have been editing,
so a sibling fix that creates one of these shapes mid-pass does leave a reported violation, refused
with the reason named below.

| Pattern | Reason |
| --- | --- |
| A string literal inside a list written across lines (`(@A("x") String x,`) | `cannot drop the parameter types: the list cannot be folded onto one line`: folding would move the literal's line away. A literal whose content is only whitespace (`@A(" ")`) is folded normally |
| A list across lines holding a tool directive comment (`(String x, // NOSONAR`, `// CHECKSTYLE:OFF`) or a comment spelling a line break as a unicode escape | Same message: merged into one trailing comment, a directive would act on other lines, and an escaped line break would end the `//` comment and turn the rest into code |
| A list, on one line or across lines, holding a block comment whose `*/` is spelled with unicode escapes | Same message: the compiler ends the comment at the escapes and reads the rest as code, possibly another parameter |
| A fold that would exceed the line limit, the comments it moves to the end of the line included | Same message, unless the folded line is no wider than the widest line of the list it replaces, in which case it is folded even past the limit: the file's widest line never grows |
| A list already written exactly as the fix would write it (a group fix earlier in the pass rewrote it) | `cannot drop the parameter types: the list is already in the form the check asks for` |
| An annotation whose text cannot be sliced out of its span | `cannot drop the parameter types: an annotation's text cannot be sliced out` |
| Buffer does not parse | `cannot fix: the file does not parse` |
| No reportable parameter list at the position | `cannot fix: nothing the check recognizes sits at the reported position` |

A list already on one line is never refused for a literal: nothing is folded, and a comment there
follows the rewritten list (see above). It is still held to the line limit, because `var` is
wider than a one-character type name: `(@A T t) ->` grows to `(@A var t) ->`.

## Not flagged by check (correct behavior, not a limitation)

| Pattern | Reason |
| --- | --- |
| Written parameter types of a lambda passed to a bare or type-qualified call whose result has no target type: it is the receiver of another call or initializes a `var` (`Comparator.comparing((String s) -> s.length()).reversed()`, `var byLength = Comparator.comparing((String s) -> s.length())`) | Only the written types tell javac what the call's type parameter is: an implicitly typed lambda is not pertinent to applicability (JLS 15.12.2.2), so `s -> s.length()` there leaves it `Object` and the body stops compiling. With a target (`Comparator<String> c = Comparator.comparing((String s) -> s.length())`) it is reported and fixed |
| Any parameter whose type carries a type-use annotation, on a qualified name's segment, an array dimension, varargs or a type argument (`(Outer.@A Inner o) ->`, `(String @A [] s) ->`, `(String @A ... parts) ->`, `(List<@A String> l) ->`, `(@B Outer.@A Inner o) ->`), in any position of the list | Neither an implicit type nor `var` can carry the annotation, so the rewrite would delete it. Java needs one form across the list, so the other parameters keep their types too |
| An annotated parameter's explicit type below `javaRelease` 11 (`(@A String x) ->`) | A lambda parameter can be `var` from Java 11 only. The implicit-type and parentheses rules still apply |

Part of [auto-fix coverage](../auto-fix-coverage.md).