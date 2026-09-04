---
name: writing-docs
description: Conventions for writing or editing this project's markdown docs (docs/**, README.md), especially the per-check coverage docs in docs/coverage/ and their rows in README.md and docs/auto-fix-coverage.md. Use before creating or changing any of those files, including when a check or fixer change needs its docs updated.
---

# Writing docs

`DocLintTest` (run by `./gradlew check`) enforces the mechanical rules below. This skill covers
those plus the judgment calls a test cannot make. Read it before writing, not after a red build.

## Which files

- **Linted:** `README.md`, `docs/*.md`, `docs/coverage/*.md` and `docs/testing/*.md`.
- **Not linted:** `docs/todo/` and `docs/gaps/` (planning and audit notes), `docs/TODO-*.md`, and
  `.claude/**`. Never link to them from a linted doc: they are not a description of current
  behavior, and most of them are not committed. Each of the two folders keeps its own index
  (`docs/gaps/README.md`, `docs/todo/README.md`); a new planning doc gets a line there.
- **Links:** a linted doc links only to files git tracks. A link to a new file passes once that
  file is staged.

## Keep the three views in sync

A check's behavior is described in up to three places. A change to one is a change to all of them:

1. Its row in the `README.md` checks table: what the check reports, in one paragraph.
2. Its row in `docs/auto-fix-coverage.md`: what the fixer does, plus `See [sub-rules](coverage/<topic>.md)`.
3. `docs/coverage/<topic>.md`: the full detail.

A claim in one view that the others contradict, or leave out, is a bug. The README links a coverage
doc only from an auto-fixable row (`[Auto-fixable](docs/coverage/<topic>.md)`).

A new doc gets a line in `docs/README.md` (the index) in the same change. The comma-separated topic
list under `## Per-check coverage` must name every `docs/coverage/*.md` exactly once, and nothing
else.

## Coverage docs: what goes in

Coverage docs say *what* is fixed, refused or not reported, and *why* in terms a user of the rule
understands. They are not design notes.

Leave out:
- **Mechanism:** AST node or token names (`SUPER_CTOR_CALL`, `MODIFIERS`), parse modes
  (`WITHOUT_COMMENTS`), internal classes and methods (`FixContext`, `locateAt`, `SpanRewrite`).
  Say what happens instead ("the fixer deletes the call and its `;`").
- **History:** "before this was modelled...", "this used to...". The git log holds that.
- **Roadmap:** TODOs, planned work, links to backlog docs.
- **Test-fixture names:** `ClasspathStaticImportBindings`, `InputFooViolation`. Use a neutral
  placeholder (`com.example.Statics`, `Outer`, `LibOuter<T>.Inner`) and say in words what it is ("a
  classpath class whose static field `Objects`...").

Keep:
- Concrete Java snippets in backticks for every pattern (`int x[] = a;`, not "C-style arrays").
- The exact skip reason, quoted from `src/main/resources/.../messages.properties`. Copy it, never
  paraphrase it.
- JLS section numbers where the reason is a language rule (`(JLS 6.4.1)`).
- The boundary partner of a rule when it is not obvious (`0x0F` is 15, so it is not reported, while
  `0x0` is).

## Coverage docs: structure

```
# <Name>Check auto-fix coverage          (a check with no fixer: "# <Name>Check coverage";
                                         a fixer shared by several checks: "# <Name>Fixer auto-fix coverage")

<one or two paragraphs: what the fixer does, in plain terms>

## Supported (auto-fixable)
| Pattern | Replacement | ...

## Not supported
| Pattern | Reason |                     (reason = the quoted skip message, then why)

## Not flagged by check (correct behavior, not a limitation)
| Pattern | Reason |

Known limitation: <one paragraph per limitation>

Part of [auto-fix coverage](../auto-fix-coverage.md).
```

- Use these headings exactly. Extra sections for a check's own axes are fine (`## API 33+`,
  `## Proving a \`String\` receiver`). `## Not supported` may take a qualifier in parentheses, and
  `## Not flagged by check` must take one (`## Not flagged by check (assertions)`). The lint rejects
  any other spelling of the three, and the synonyms "Reported but not fixed", "Fixer-side skips"
  (use `## Not supported`), "Patterns deliberately not flagged", "Known limitations" and "Missed by
  check" (use `Known limitation:` paragraphs, or `## Not flagged by check (false negatives)` for a
  table).
- Every table sits under a `##` heading. A reference table that is not one of the three sections
  gets a short heading of its own (`## Candidate classes`).
- A table under `## Supported` holds only fixed patterns. A row whose outcome is `No`, `n/a`,
  `Skipped`, `Deferred`, `Not reported` or `Not flagged` goes to `## Not supported` or
  `## Not flagged by check (...)`. Never keep one mixed table with a Yes/No column.
- "Not supported" is something the check reports but the fixer refuses. "Not flagged by check" is
  something the check deliberately stays silent on. A false negative the check would ideally report
  is a "Known limitation", or says "a false negative" in its row.
- The footer is the file's last line, with no newline after it.

## Every row is verified

- A row describes behavior a test asserts. Before adding one, find that test (`tools/slice find`,
  or a grep of the `*Test.java` files) and make the snippet match it.
- No test? Probe it (scratchpad pipeline probe, see project memory) and say so in your summary,
  so the missing fixture gets added. Never document from reading the code alone.
- Removing a row, or turning a "Not supported" row into a "Supported" one, needs the user's OK
  first.

## Prose style

- No emdash (`—`). Use a comma, a colon, parentheses or a new sentence.
- Wrap prose at about 100 columns, rewrapping the whole paragraph after an edit. Never leave a long
  line beside a short stub line. The lint rejects any line over 110 code points outside tables and
  fenced blocks.
- A count in prose ("three things stop it") must match the list after it. Recount after an edit.
- Table rows stay on one line however long they get.
- `->` for "becomes" in tables, `/` between alternatives (`List<String>` / `l = x;` for a line
  break inside a snippet).
- No trailing newline at end of file. Line endings are LF.
- Write like a developer, not a book: short declarative sentences, no "Note that", no
  "It's worth mentioning".

## After editing

Run `./gradlew check`. `DocLintTest` names the file, line and rule for every violation.
