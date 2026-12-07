# OneStatementPerLineCheck auto-fix coverage

Checkstyle's built-in `OneStatementPerLine` reports a statement that starts on the line the previous
statement ended on. The fixer breaks the line just ahead of that statement and indents the moved
part with tabs at the depth the statement belongs to. Whatever trails the previous statement on the
line, a comment included, stays with it. One fix splits every statement the check reported on that
line. A block opened on the line around the split is expanded rather than cut in half: its `{` ends
its line, each statement inside gets its own line and its `}` gets a line of its own.

## Supported (auto-fixable)

| Pattern | Replacement | Notes |
| --- | --- | --- |
| `a(); b();` | `a();` / `b();` | Also with a tab or no space between (`a();\tb();`, `a();b();`); the line left behind has no trailing whitespace |
| `a(); b(); c();` | `a();` / `b();` / `c();` | Every reported statement on the line in one fix |
| `a(); final var y = b();`, `final int y = a(), z = b(); c(y, z);`, `a(); return y;` | Second statement on its own line | Declarations, a declaration of several variables, `return`; `x++` and `break` too |
| `int count; String name;`, `void a(); void b();`, `ALPHA; static final int VAL = 1;` | One member per line | Fields, interface methods, an enum's constants and the member after them |
| `import java.util.List; import java.util.Map;` | One import per line | |
| `case 1:` / `a(); b();` | `a();` / `b();` at the case body's depth | Colon case groups |
| `if (flag) a(); b();`, `a(); if (flag) b();`, `a(); for (var item : items) b(item);` | The statement before or after the one-line control statement moves to its own line | [ControlFlowBraces](controlflowbraces.md) then moves the body to its own line |
| `if (flag) a(); else b();` | `if (flag) a();` / `else b();` | |
| `do a(); while (b());`, `a(); do b(); while (c());` | `do a();` / `while (b());` | |
| `do {` / `a(x); b(y); } while (x > y);` | `a(x);` / `b(y);` / `} while (x > y);` | The `}` leaves the statement's line and stays cuddled with `while` |
| `try { a(); } catch (RuntimeException e) { b(e); }` | `try { a(); }` / `catch (RuntimeException e) { b(e); }` | A `try` block closing on its last statement's line puts its `}` and the `catch` on lines of their own |
| `if (flag) { a(); b(); }`, `void m() { a(); b(); }`, `run(() -> { a(); b(); });` | `{` / `a();` / `b();` / `}` | A one-line block is expanded. A `{` opening its own line (GNU style) keeps its indentation offset, so [BraceOwnLine](braceownline.md) can pull it up |
| `try (var in = open(); var out = open()) { a(in, out); }`, also `try (var in = open();) { a(in); }` | `try (var in = open(); var out = open()) {` / `a(in, out);` / `}` | The `;` between or after the resources is the previous statement: the try block is expanded and its `{` stays on the `try` line |
| `final var o = new Object() { int f; };` | `new Object() {` / `int f;` / `};` | The reported statement encloses the previous one: the anonymous class body is expanded, also in a declaration of several variables |
| `final var v = switch (x) { case 1 -> 1; default -> 2; };` | `switch (x) {` / `case 1 -> 1;` / `default -> 2;` / `};` | An expanded switch gives each case its own line |
| `a(); b(); // note`, `a(); /* note */ b();` | `a();` / `b(); // note`, `a(); /* note */` / `b();` | A comment between the statements stays with the first one; a trailing comment stays on the last statement's line |
| `/* start` / `end */ a(); b();` | `end */ a();` / `b();` | The line opens inside a block comment |
| `a("x; y();"); b();`, `a(';'); b();` | Split before `b` only | A `;` inside a string, char or comment is never a split point |
| `""";  b(s);` | `""";` / `b(s);` | Text block closing line; the text block is unchanged |
| `a(); final var z = b(y)` / `+ c(y);` | `a();` / `final var z = b(y)` / `+ c(y);` | Reported on the wrapped line, split on the line the statement starts on |
| `final var z = a(y)` / `+ b(y); c(z);` | `+ b(y);` / `c(z);` at the statement's depth | Split on a continuation line |
| Space indent `    a(); b();` | The moved statement gets tabs | The line left behind keeps its own indentation |

## Not flagged by check (correct behavior, not a limitation)

| Pattern | Reason |
| --- | --- |
| `for (int i = 0, j = 9; i < j; ++i, --j) {` | The `;`s of a `for` header |
| `try (var in = open(); var out = open()) {` | Resources of a try-with-resources |
| `a(); run(() -> { b(); });`, `a(); run(() -> b());` | The first statement of a lambda body, and a statement whose line holds a lambda's `->` |
| `case 1 -> a(); case 2 -> b();` | Arrow cases of a switch statement on one line |
| `final int y = a(), z = b();` | One declaration of several variables |
| `a(); // b(); c();`, `a("x; y();");` | A `;` inside a comment or a string |
| `a(); /* x` / `*/ b();` | The second statement starts on another line |
| `a(); if (flag) {` / `b();` / `c();` / `}`, `a(); {` / `b();` / `}` | A compound statement whose body spans lines ends on another line, so it is not reported: a false negative |

Known limitation: splitting two members onto their own lines does not add the blank line
EmptyLineSeparator wants between methods (`void a();` / `void b();`), and a one-line `try { a(); }`
kept whole still has the `}` RightCurly wants alone on its line. Neither check has a fixer.

Known limitation: the split runs before ControlFlowBraces reshapes a do-while on the same line, so a
do-while whose body ControlFlowBraces then braces keeps its `while` on its own line (`}` /
`while (a);`).

Part of [auto-fix coverage](../auto-fix-coverage.md).