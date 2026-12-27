# PreferStaticImportCheck auto-fix coverage

The fixer replaces the text from the receiver naming the class up to the method name it qualifies,
and adds `import static <fqcn>.<method>;`. Everything written between the two names goes with the
class name: whitespace, a block comment, or a line break. The fixer locates the call the same way
the check does, so it supports exactly the calls the check reports and no others.

## Candidate classes

Candidate classes and their minimum API levels:

| Class | Methods | minSdk | javaRelease |
| --- | --- | --- | --- |
| `java.util.Objects` | `requireNonNull` | 19 | 7 |
| `java.util.Objects` | `isNull`, `nonNull` | 24 | 8 |
| `java.util.Objects` | `requireNonNullElse`, `requireNonNullElseGet` | 30 | 9 |
| `java.util.stream.Collectors` | every public static method except `toList`, `toUnmodifiableList` and the ones below | 24 | 8 |
| `java.util.stream.Collectors` | `filtering`, `flatMapping` | 33 | 9 |
| `java.util.stream.Collectors` | `toUnmodifiableMap`, `toUnmodifiableSet` | 33 | 10 |
| `java.util.stream.Collectors` | `teeing` | 35 | 12 |
| `java.util.function.Predicate` | `not` | 33 | 11 |

`Collectors.toList` and `Collectors.toUnmodifiableList` are excluded here because
`PreferSpecificApiCheck` rewrites them to `stream.toList()` instead.

## Supported (auto-fixable)

| Pattern | Fix | Notes |
| --- | --- | --- |
| `Objects.isNull(a)` and the other `Objects` methods above | `isNull(a)` + `import static java.util.Objects.isNull` | One static import per distinct method |
| `Collectors.joining()` and the other `Collectors` methods | `joining()` + `import static java.util.stream.Collectors.joining` | |
| `Predicate.not(x)` | `not(x)` + `import static java.util.function.Predicate.not` | |
| A call reached through a wildcard `import java.util.*;` | Same rewrite | The check decides reachability; the fixer only rewrites what it reports |
| A chained call whose receiver is the candidate class (`Collectors.joining(", ")` inside a longer expression) | Only the `Class.` prefix is removed; the rest of the line is untouched | |
| A violation line carrying a supplementary character before the receiver | Same rewrite | The reported column counts code points, so it is converted to a character index before the line is indexed |
| Whitespace around the `.` (`Objects . isNull(a)`, and either side alone) | `isNull(a)` | The separator is part of the span, so it goes with the class name |
| A block comment between the two names on one line (`Objects/* c */.isNull(a)`, `Objects./* c */isNull(a)`, or both) | `/* c */ isNull(a)` | The comment was written against the text being removed, so it moves to the front of the method name, in source order and spaced away from whatever it lands against. A comment on a span that crosses lines is a skip instead, below |
| A call split across lines with no comment in the span, with the break on either side of the `.` | Folded onto one line, however long the joined line gets | The span covers the break. A joined line past the line length limit (`return first.toString() + second + Objects.` / `requireNonNull(first);`) is left to the long-line re-wrap, which breaks it at its operators (`return first.toString() + second` / `+ requireNonNull(first);`). A tool directive trailing the line (`requireNonNull(first); // NOSONAR`) keeps it long |
| A call on one line whose comments in the span grow it past the line length limit: twelve `/**/` between `Objects` and `.isNull(a)` on a 117-column line become 121 columns | `/**/ /**/ ... isNull(a)`, 121 columns | Each comment is re-emitted with a space around it, so enough of them lengthen the line instead of shortening it. The long-line re-wrap then moves each comment onto a line of its own above the statement. The same line at 116 columns lands on exactly 120, the default line limit, and stays as written |
| Text after the call on the same line, including a trailing comment | Left byte for byte | Only the span is replaced |
| Two calls on one line, or one nested in the other's arguments | Both rewritten in one pass | Violations are applied right to left, so an earlier fix cannot move a later one's column |

## Not supported

| Pattern | Behavior | Reason |
| --- | --- | --- |
| Any comment on a line of a span that crosses lines, whether `//` or a block comment, and whether or not it closes | Skips with a reason | The fold puts the two names on one line, and a `//` would take the rest of that line into the comment |
| The reported position does not name the start of a candidate receiver | `cannot fix: nothing the check recognizes sits at the reported position` | Covers a column that is negative, inside the receiver, on the `.`, on the method name, or past the end of the line, and a line other than the one reported. All of them mean a sibling fix rewrote the line earlier in the same pass, and nothing at that position is a call the check saw |
| The buffer does not parse | `cannot fix: the file does not parse` | There is no tree to locate the call in |

The check itself declines in several more cases, so no violation reaches the fixer at all: fewer
than `minOccurrences` uses of the same `Class.method` in the file (default 2), a target API level
below the method's minimum, a call written fully qualified (`java.util.Objects.isNull(x)`, which
`PreferImportCheck` covers instead), a candidate class that is shadowed by a same-file type, a
sibling `.java` file, or another explicit import, a local variable, field, parameter or enum
constant in scope that shares the class's simple name (an enum's `Objects` constant blocks the calls
inside that enum, not those in a class around it), and a local method or conflicting static import
that would capture the bare name. A static wildcard import from a non-candidate class
(`import static com.foo.Bar.*;`) blocks every candidate method, not just a same-named one. A sibling
`.java` file only blocks the wildcard path: a class named outright by a single-type import outranks
a same-package class. A static `isNull` on an interface the enclosing class implements captures
nothing, since no implementor inherits it (JLS 8.4.8), so `Objects.isNull(a)` there is still
reported.

A same-file type named like the candidate class blocks the call only where it is in scope at the
call (JLS 6.4.1), and then under a single-type import too: a member class of the enclosing class
(`static class Objects`), or a local class declared earlier in the same method, takes the simple
name, so `Objects.isNull(a)` names that class and is not reported. A same-named type that is not in
scope at the call does not shadow it, so the call is still reported and fixed to `isNull(a)` with
`import static java.util.Objects.isNull`: a local class in another method, a local class declared
later in the same method than the calls (JLS 6.3), or a class nested in a sibling class that does
not enclose the call.

A call inside a class extending an inner class of a generic class (`Sub extends Outer<Object>.Inner`
in the file, or `LibOuter<Object>.Inner` on the classpath) whose inner class declares
nothing named `Objects` or `isNull` (a member `static class Text` only) is reported and fixed to
`isNull(a)` with `import static java.util.Objects.isNull`: the supertype is read through the inner
class however its qualifier is parameterized.

A call carrying an explicit type witness (`Collectors.<K, V>toMap(...)`) is never reported, and that
is deliberate rather than an oversight. An unqualified method invocation has no syntactic slot for
explicit type arguments (JLS 15.12), so there is no static-import form of such a call: reporting it
would ask for a rewrite that does not compile.

Part of [auto-fix coverage](../auto-fix-coverage.md).