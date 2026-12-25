# RedundantAnnotationSyntaxCheck auto-fix coverage

Removes empty parens (`@A()` / `@A ()` / `@A( )` -> `@A`) and a redundant `value =` key
(`@A(value = x)` -> `@A(x)`). Both boundaries come from node positions: the end of the annotation's
name, the closing parenthesis, the `value` identifier and the start of the value. Nothing is matched
against the line text, so the annotation's name may be spelled any way the language allows: with
whitespace or a comment after the `@`, with a package qualifier, with that qualifier split across
lines, or with characters outside ASCII.

Removing the parens inserts a separating space when that would otherwise fuse the name, or a
preserved comment, into what follows (`@A()String` -> `@A String`, `@A()@B` -> `@A @B`,
`@B(/* c */)String` -> `@B /* c */ String`), but not before whitespace, punctuation or end of line.
A comment inside the parens, or between the name and them, is re-emitted after the name
(`@A(/* c */)` -> `@A /* c */`).

An annotation written across lines is folded onto one when that is safe. For empty parens, a
comment-only line between `@A(` and `)` folds after the name in source order; a `//` comment folds
too, but only as the last content on the merged line, otherwise the annotation is left alone so a
later comment or trailing code is not swallowed. For a `value =` written across lines the whole
annotation collapses onto one line, with comments on either side of the value kept on the side they
were written; when that collapse is refused, only `value = ` is stripped and the annotation keeps
the lines it had, also when the value starts on the line below the key (`@A(value =` /
`"x" // note` / `)` -> `@A(` / `"x" // note` / `)`). A comment between `value` and its value on a
line below then stays where it was written, and only the `value` and `=` tokens go with the
whitespace beside them: a `//` comment after the key or after the `=`, a tool directive included
(`@A(value = // note` / `"x")` -> `@A( // note` / `"x")`, `value = // NOSONAR` / `"x"` ->
`// NOSONAR` / `"x"`), a comment on a line of its own between them, and a block comment running
across lines (`value = /*` / `note */ "x"` -> `/*` / `note */ "x"`). A comment left right after the
`(` keeps one space off it, also when none was written (`@A(value =// note` -> `@A( // note`), and
a line the removal leaves empty goes, a blank line between the key and the `=` too (`value` / `=`
/ `"x" // note` and `value` / (blank) / `= "x" // note` -> `@A(` / `"x" // note` / `)`, while
without the `// note` both collapse to `@A("x")`). A block comment written right before the `=`
stays right before the value (`@A(value` / `/* c */= "x" // note` -> `@A(` / `/* c */"x" // note`,
or `@A(/* c */ "x")` when the collapse is made). That collapse is also not made when the joined
line would pass the configured line limit (120 by default) and be wider than every line it joins.
Empty parentheses always come off, however long the folded line gets (`@B( /* a long comment */` /
`) int field;` -> `@B /* a long comment */ int field;`), and a line past the limit is left to the
long-line re-wrap, which moves the comment above the declaration once `@B` has its own line. A tool
directive trailing the line (`) int field; // NOSONAR`) keeps the comment there, so the line stays
long.

Decoy `@X()` / `(value =` / `value =` sequences inside a string, comment or text block are never
matched, because nothing is matched: they are not annotations in the parse. A `value = ...`
statement below a closed annotation is likewise untouched.

## Not supported

| Pattern | Reason |
| --- | --- |
| Multiline empty parens where a `//` line comment is not the last content on the merged line | A later comment, or code after the `)`, would be swallowed |
| Multiline empty parens with a block comment spanning line boundaries between the parens | It cannot be written on one line |
| Multiline `value =` holding a `//` comment or a line-crossing block comment | The collapse is refused; only `value = ` is stripped, leaving the annotation multiline |
| Multiline `value =` whose value is a text block | A text block's opening delimiter has to be the last thing on its line, so collapsing would delete the line break it depends on. Only `value = ` is stripped |
| Multiline `value =` whose collapse would pass the line limit and be wider than every line it joins | The collapse is not made; only `value = ` is stripped, so the annotation keeps its lines and the fixer never joins lines into one longer than any it replaced. With the value on the line below `value =` (`@SomeAnnotation(value =` / `"<long>"` / `)`), `value =` goes and the value stays on its own line (`@SomeAnnotation(` / `"<long>"` / `)`). A collapse no wider than a joined line already past the limit is made |
| A position whose text has moved under an earlier fix in the same pass | Nothing the check recognises sits at the reported position any more, so the fix is left for the next pass |
| A buffer that does not parse | The classifier needs the parse. The fix is retried once the buffer parses |

Part of [auto-fix coverage](../auto-fix-coverage.md).