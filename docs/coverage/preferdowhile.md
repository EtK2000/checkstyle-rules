# PreferDoWhileCheck auto-fix coverage

Collapses a duplicated pre-loop statement plus its `while` loop into a `do-while`.

## Emitted do-while form

Which of the three do-while forms is emitted is `ControlFlowBracesCheck`'s rule, read off the
loop's own body:

| Body | Form |
| --- | --- |
| Tier 2 on one line: `++i;`, `i += 2;`, `arr[i] = 0;`, `list.add(1);`, `node = node.next();` | `do <body>` on the `do` line, `while (cond);` next |
| Tier 3 on one line: binary right-hand side (`i = i + 1;`), `new` expression (`sb = new StringBuilder();`), chained call (`sb.append("a").append("b");`) | `do`, body on its own line indented one more, `while (cond);` |
| Written across lines, any tier: `tasks.add(new Thread() {` ... `});`, `x = a` / `+ b;`, `x +=` / `step;`, even `++i` / `;` | `do {`, the body's lines, `} while (cond);` |

A body on one line never takes braces; the tier only decides whether it shares the `do` line. A
body written across lines keeps its lines. The first goes one level deeper than `do`, and each
later line keeps its indent relative to the first, written with tabs: spaces past a whole tab are
dropped, except inside a block comment, where they align its `*`, and a line that would land left
of column 0 starts at column 0. When code, or the end of a block comment opened on an earlier line,
comes before the body on its first line (`&& !cancelled) sb.insert(`, `inserting */ sb.insert(`),
the later lines keep their indent relative to the `while` line's instead, or to the loop's own
indent when the `while` itself follows other code (`+ second; while (i < 10) total = first` /
`+ second;` -> `total = first` / `+ second;` two tabs deeper). A comment opened and closed on that
line (`/* keep */ sb.insert(`) does not count, so the body's own line is the reference there. The
content of a text block is copied as written, since its whitespace is part of the string, while
the line opening it moves with the body (`sb.append(` / `"""` keeps `line` and the closing `"""` as
written).

The rewrite replaces everything from the pre-statement's first token to the loop's last, keeping
only the condition and the body. The emitted indentation is the statement's canonical one rather
than a copy of the replaced text's, so a pre-statement or loop written at the wrong indent is
corrected, not reproduced. The loop body's spelling, and its layout when it spans lines, is the
one emitted, since the check fires on structural equality and two statements differing only in
spacing are the same statement.

## Supported (auto-fixable)

| Pattern | Result |
| --- | --- |
| Pre-statement and body differing only in whitespace | Fixed, emitting the body's spelling |
| Pre-statement or loop at an unexpected indent | Fixed at the indent the statement belongs at |
| Blank line between the pre-statement and the loop | Fixed; the blank line is absorbed |
| Multi-line `while` condition | Fixed; the condition is folded onto the emitted `while (cond);` |
| Pre-statement written across lines | Fixed; the loop body's spelling is emitted (`sb.append(` / `text` / `);` before `while (i < 10) sb.append(text);` -> `do sb.append(text);`) |
| Body written across lines, in a braced loop or not, starting on its own line, on the `while` line or on the loop's `{` line | Fixed; `do {` / the body's lines re-indented under `do` / `} while (cond);`, whatever the pre-statement's layout |
| Comment inside the collapsed region outside the body: on the pre-statement, on the `while` line, between the two, or inside a braced loop's braces around the statement | Fixed; the displaced comments merge into one comment. A body on one line takes it trailing the emitted `while (cond);`. A body written across lines takes it on its own line above `do {` (`// keep inserting` / `do {`, `// inserted done` / `do {` for `// inserted` after the statement and `} // done`). A block comment written across lines merges line by line, a `//` inside it kept as its text (`/* advance` / `// until done */` -> `while (i < 10); // advance // until done`, or `// advance // until done` above `do {`) |
| Comment or text block inside a body written across lines | Fixed; it stays where it is in the body, a tool directive included (`process(); // NOSONAR`) |
| Comment between the body's last token and the body's `;` | Fixed; it stays where it is, since the body is copied through its terminator rather than displaced (`++i // why` / `;` keeps both lines) |
| Comment after the body's `;` or after a braced body's `}` | Fixed; it joins the displaced comments: trailing `while (cond);` for a body on one line (`++i; // comment` -> `while (i < 10); // comment`), above `do {` for one written across lines (`}); // done` -> `// done` / `do {`) |
| Tool directive trailing the last line of a body written across lines (`}); // NOSONAR`, also inside a braced loop: `); // NOSONAR` / `}`) | Fixed; it stays on that line, which the do-while keeps (`}); // NOSONAR` / `} while (tasks.size() < limit);`) |
| Code after the loop on its last line (`); System.out.println(i);`, also followed by a directive: `); System.out.println(i); // NOSONAR`) | Fixed; it stays after the emitted `while (cond);` (`} while (i < 10); System.out.println(i); // NOSONAR`) |
| A block comment or text block opened after the loop (`++i; /* open` / `close */`, `++i; final var text = """`) | Fixed; it stays after the emitted `while (cond);`, and the displaced comments go on their own line above `do` (`++i; // advance` -> `// advance` / `do ++i;` / `while (i < 10); /* open`, `} /* open` after a braced body -> `} while (i < 10); /* open`) |
| Braced body whose `}` is at an unexpected indent or carries trailing content | Fixed |
| Something ahead of the pre-statement on its line (a `case` label, an earlier statement) | Fixed; that line is kept and the do-while starts below it |
| That kept line is itself longer than the configured line limit | Fixed; the kept line is left to the long-line re-wrap |
| An emitted line longer than the configured line limit (120 by default, tabs counting as 4): the `do x += step;` line, the body line (`do` / `total += first + second + ... + 1000000;` / `while (total < limit);`) or the `while (cond);` line | Fixed; the long-line re-wrap then shortens the line, breaking the body or condition at its operators (`total += first + second + ... + first` / `+ 1000000;`, `while (i < first && ... && i < fourth` / `&& i < margin);`) or the `do` line after its `=` (`total +=` / `step;`), and the do-while gains braces once its body spans lines |
| An emitted body line exactly as it was written in the loop (a one-line body past the limit already) | Fixed; that line stays long, since the re-wrap leaves alone a line that reads as it did before the fix |
| A line of a body written across lines past the limit | Fixed; a line the shift under `do` moved past the limit is re-wrapped (`process(first, second, ...);` one tab deeper -> `process(` / `first, second, ...` / `);`), while one kept exactly as written stays long |
| The `} while (cond);` line of a body written across lines past the limit | Fixed; the re-wrap breaks the condition at its operators, the `}` kept as the line's head (`} while (i < firstLimitValue && ... && i < margin` / `&& i < firstLimitValue + 1);`) |

## Not supported

| Pattern | Reason |
| --- | --- |
| Buffer does not parse | `cannot fix: the file does not parse` |
| No reportable `while` at the position | `cannot fix: nothing the check recognizes sits at the reported position` |
| The loop body has no terminating `;` as its sibling | `cannot convert to do-while: the loop body has no terminating semicolon` |
| Comment or text block inside a condition written across lines (`while (i < 10` / `// both bounds matter` / `&& j > 0)`, `&& text.equals("""` / `x"""))`) | Folding the condition onto `while (cond);` would comment out the code after the comment, or strip the line break the text block's opening delimiter needs (`cannot convert to do-while: a text block or comment inside the loop condition cannot survive the collapse`) |
| A comment the collapse moves that is a tool directive (`while (i < 10) // NOSONAR`, `process(); // NOSONAR` inside a pre-statement written across lines, or a block comment opened after a braced body's last line: `); /* NOSONAR` / `*/` / `}`) or holds an escaped line break | `cannot fix: a comment the fix moves is a tool directive or holds an escaped line break, which merging it into one line comment would change`. The directive would end up trailing `while (cond);` or above `do {`, away from the code it was written beside. A directive trailing the last line of a body written across lines does not move, so it is fixed (see above) |

Part of [auto-fix coverage](../auto-fix-coverage.md).