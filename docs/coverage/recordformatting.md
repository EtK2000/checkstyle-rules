# RecordFormattingCheck auto-fix coverage

The fixer handles brace formatting and component layout for record declarations. Brace
formatting: collapses non-canonical spacing between the anchor token (closing paren or end of
`implements` clause) and the opening brace, joining empty-body braces onto the anchor line, and
splitting non-empty single-line bodies onto multiple lines. Component layout: rebuilds the
record header to single-line form when components fit in the configured line limit (120 by
default), or to multi-line form
(each component on its own line) when they don't.

A comment between the braces is body content: a comment-only body is non-empty and splits like any
other, and the empty-body collapse never applies to it. A comment outside the braces is not body
content, so `record R(int a) /* c */ {}` stays an empty body.

## Supported (auto-fixable)

| Pattern | Replacement | Notes |
| --- | --- | --- |
| `record R(...){}` (zero space) | `record R(...) {}` | No space before brace |
| `record R(...)  {}` (multiple spaces) | `record R(...) {}` | Extra space before brace |
| `record R(...)\t{}` (tab) | `record R(...) {}` | Tab before brace |
| `record R(...)\n{}` (newline) | `record R(...) {}` | Brace not on the anchor line |
| `record R(...) {\n}` (empty split) | `record R(...) {}` | Empty body split across lines |
| `record R(...) { body; }` | `record R(...) {\n\tbody;\n}` | Non-empty body inline; split onto its own lines |
| `record R(...) { /* note */ }` (comment-only body) | `record R(...) {\n\t/* note */\n}` | A comment between the braces is body content, so the inline form splits like any other body. Only a block comment can reach this shape; a `//` body cannot share the line with the `}` |
| `record R(...) /* c */{}` (comment then zero space) | `record R(...) /* c */ {}` | A comment before the `{` does not change the spacing rule |
| `record R(...) implements Foo{}` | `record R(...) implements Foo {}` | No space before brace (implements anchor) |
| `record R(...) implements Foo\n{}` | `record R(...) implements Foo {}` | Brace not on anchor line (implements anchor) |
| `record R(...) implements\n\tFoo\n{}` | `record R(...) implements\n\tFoo {}` | Brace not on anchor line (multi-line implements) |
| `record R(...)\n\n{}` (blank lines before the brace) | `record R(...) {}` | Brace not on the anchor line |
| `record R(...)\n/* c */ {}` or `record R(...)\n/* c */\n{}` | `record R(...) /* c */ {}` | Single-line block comments between the anchor and the brace move up with it, in order (`/* c */ /* d */`), including one already on the anchor line |
| `record R(...) implements Foo\n/* c */ {}` | `record R(...) implements Foo /* c */ {}` | Same, implements anchor |
| `record R(...)\n{\n}` | `record R(...) {}` | Brace off the anchor line and empty body split, both settled in one pass |
| `record R(...)\n{ body; }` | `record R(...) {\n\tbody;\n}` | Brace off the anchor line and non-empty body inline, both settled in one pass |
| `record R(a,\n\t\tb) { body; }` (body on a continuation `)` line) | `record R(a, b) {\n\tbody;\n}` | The split body is indented from the `record` line, not from the `)` line |
| `record R(a,\n\tb) {}` (mixed, fits) | `record R(a, b) {}` | Component-layout: collapses to single-line form if the `(` line is within the line limit |
| `record R(<too long for one line>) {}` | `record R(\n\t\ta,\n\t\tb,\n\t\t...\n) {}` | Component-layout: expands to multi-line form if the `(` line would exceed the line limit |
| `record R(\n\ta, b\n) {}` (multi-per-line, fits) | `record R(a, b) {}` | Component-layout: collapses a multi-per-line header to single line if it fits |
| `record\nR(a,\n\tb) {}`, `record R\n\t(a,\n\tb) {}`, `record R<A,\n\tB>(a,\n\tb) {}` | `record\nR(a, b) {}`, `record R\n\t(a, b) {}`, `record R<A,\n\tB>(a, b) {}` | Component-layout: only the component list is re-laid-out; lines before the `(` stay as written, and the width is measured on the `(` line |
| A component, or an annotation element, named `record` (`int record`, `@A(record = 1)`) | Laid out like any other component | Annotation arguments keep their own spacing |
| A record declared on another record's `)` line (`int b) { record S(int c) {}`) | The reported record's header is the one rewritten | Also nested records that both violate |
| A component wrapped across lines (`@A(\n\t1) int a`, `java\n\t.util.List<String> b`, `java.\n\tutil.List<String> b`) | `@A(1) int a`, `java.util.List<String> b` | No space is added after `(` or a member-access `.`, or before `)` or `.`; an ellipsis keeps its space (`int... rest`) |
| A block comment after `(`, before a `,`, before `)`, or on its own line between components | Kept where it was relative to its component | Single-line block comments only |
| A `//` comment after the `)` or before the `(` | Kept as written | Outside the component list |
| Compact or canonical constructors, varargs, annotation array values, strings holding `)` or `,`, intersection bounds, `>>>` type arguments, local records | Laid out like any other header | |

## Not supported

| Pattern | Reason |
| --- | --- |
| `{` whose anchor line ends in a `//` comment, unterminated `/*`, or unterminated literal, or with a `//` comment on its own line between the anchor and the `{` | Joining the line would swallow the `{` into the comment or literal; bail to avoid invalid source |
| A block comment spanning lines between the anchor and the `{` | Moving the brace would have to reflow the comment |
| `}` whose own line carries other content before or after it (e.g. `} // note`), or which is preceded by lines holding non-whitespace, non-`{` content | Cannot collapse to empty-body form without losing that content |
| A `//` comment between the `(` and the `)` of a multi-line header | Collapsing would either swallow code into the comment or silently drop the comment |
| A block comment or text block spanning lines between the `(` and the `)` (opens on one line, closes on a later one) | The header cannot be collapsed safely |
| Record header already in canonical single-line or multi-line form | Nothing to change; reported as no change |

Part of [auto-fix coverage](../auto-fix-coverage.md).