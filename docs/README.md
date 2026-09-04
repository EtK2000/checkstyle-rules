# Docs index

One hook line per doc, so finding prior art costs one read instead of a blind glob over the tree.

**Keep this current.** A new doc must be added here in the same commit. `docs/adding-a-check.md`
and `docs/adding-a-fixer.md` both point here.

Layout:

| Directory | What lives there | Read it? |
| --------- | ---------------- | -------- |
| `docs/*.md` | core reference: how to add things, how tests work, AST facts | yes, on demand |
| `docs/coverage/` | per-check auto-fix coverage, one file per topic | yes, the relevant one |
| `docs/gaps/` | per-check gaps found by `test-coverage-auditor` | yes, the relevant one |
| `docs/todo/` | planning and backlog prose, not current behavior | rarely, and never as spec |

`docs/todo/` is the largest directory by far and describes work that mostly has not happened. Do
not treat anything there as a description of how the code behaves today.

## Source navigation

Two read-only tools cut what a task has to load. Reach for them before a full `Read`.

| Command | What it prints |
| ------- | -------------- |
| `tools/outline <file\|Class>` | every member of a Java file: line, span, visibility, signature |
| `tools/outline calls <file\|Class>` | the file's internal call graph, both directions |
| `tools/outline callers <Class.member>` | files calling it, and what else each uses from that class |
| `tools/outline find <pattern>` | member names matching a regex, across main and test |
| `tools/slice ...` | one fixture case instead of a whole fixture file; see [testing.md](testing.md) |

## Core reference

- [adding-a-check.md](adding-a-check.md) - how to add a custom checkstyle rule to the plugin
- [adding-a-fixer.md](adding-a-fixer.md) - how to add auto-fix support to the `checkstyleFix` task
- [ast-structure.md](ast-structure.md) - checkstyle AST shapes that do not match intuition
- [auto-fix-coverage.md](auto-fix-coverage.md) - index of fixer coverage; links into `coverage/`
- [testing.md](testing.md) - how tests work, the fixture layout, `tools/slice`, coverage process,
  and the index of the detail files below
  - [testing/matrix.md](testing/matrix.md) - dimensions a test matrix must enumerate
  - [testing/fixers.md](testing/fixers.md) - fixer coverage: three layers, integration, regex robustness
  - [testing/resources.md](testing/resources.md) - fixture and cross-check rules, fragment-migration
    guard
  - [testing/audit.md](testing/audit.md) - the 6-step exhaustive audit and per-branch rules
- [syntax-permutation-catalogue.md](syntax-permutation-catalogue.md) - Java variants sharing an AST
  skeleton that a check or fixer must distinguish
- [suppress-warnings.md](suppress-warnings.md) - which checks honour `@SuppressWarnings`, per type
- [c-style-array-fixer.md](c-style-array-fixer.md) - the two array-declaration syntaxes in
  `FieldConsolidationFixer`

## Per-check coverage (`docs/coverage/`)

What each fixer does and does not handle, with a reason for every refusal. One file per fixture
topic, named after the directory under `src/test/resources/.../inputs/`. Reached from
[auto-fix-coverage.md](auto-fix-coverage.md); read the single relevant file, never the set.

annotationownline, annotationsameline, arraytypestyle, avoidnoargumentsuperconstructorcall,
braceownline, constructorassignmentorder, controlflowbraces, emptybody, explicitinitialization,
fieldconsolidation, fieldsorting, finallocalvariable, jitinefficiency, lambdaparametertype,
multilinecallformatting, noblanklinebetweensinglecases, nounnecessarythis, preferbulkoperation,
prefercollectioninterface, preferdirectbooleanreturn, preferdowhile, preferexactassertion,
preferimport, preferlambda, preferliteralsuffix, prefermathmethod, preferspecificapi,
preferstandardcharsets, preferstaticimport, preferstaticimportconstant, prefervar,
recordformatting, redundantannotationsyntax, redundantarraycreation, redundantcast,
redundantequalitybranch, redundantmodifier, redundantnumericsuffix, unusedimports

## Coverage gaps and backlog (`docs/gaps/`, `docs/todo/`)

These two folders hold audit findings and planning notes, not reference docs, so this index does not
link into them. Each keeps its own index: `docs/gaps/README.md` lists the per-check coverage gaps,
and `docs/todo/README.md` lists the backlog by area.