---
name: authoring-slices
description: How to write a test case slice (`// === case: name ===` in inputs/<topic>/cases.*.java) that reaches the code under test and passes the fixture lint. Use when adding a regression case, migrating a fragment, or proving a fix with a fail-then-pass slice.
---

# Authoring slices

## Before writing

- Look for prior coverage with `tools/slice find <pattern>`, and read neighboring cases with `tools/slice show <topic> <case>`. Never Read a whole fixture file.
- Get the exact violation messages and lines from a scratchpad pipeline probe (`FullPipelineRunner.runChecks` / `runFixToFixedPoint`). Don't guess them. A crashing fix stops the probe at that file, so put crashing candidates in their own directory.

## Reaching the code under test

- A shared helper (reindenter, reformatter) is reached through a host that calls it. Example: postDelayed's multi-statement fallback reindents the whole lambda body, but it refuses any `//` comment or text block in its span, so use `/* */` comments and paren expressions there.
- When no slice host can reach a pure helper with that input, add a unit-test row next to the helper's existing rows instead.

## Passing the fixture lint

- Every `cases.*.java` is linted with the project's own rules (`checkstyleTestResources`). Don't add helper methods a slice doesn't need: a `void a()` declared after `m()` fails MethodAlphabeticalOrder. Calls to undeclared methods are fine, because the fixture only has to parse.
- Multi-line fixtures need an assignment host, not a call argument (see memory: multiline fixture host shape).

- The lint rejects a literal `true ? a : b` (SimplifyBooleanExpression); write `1 > 0 ? a : b`.
- The full pipeline strips `final` from for-each variables, so leave it out of for-each slices.

- A slice expected to be silent must also be clean for the FULL pipeline, or FullPipelineRegressionTest drifts. Example: write `if (a)` / `return b;` on two lines, and use `box.count`, not `this.box.count`.
- Whole-file tests (`runCheck` on cases.in.java) inline `// imports:` markers. A helper that parses the raw file doesn't, so type-resolving checks disagree with it.
- Dropping a slice to ONE violation line adds the per-fixer `fix` sub-test and its fixed-point assert. A legitimate two-step cascade then needs `// multi-fix-expected`, and the `.out` keeps that directive line.

- The lint also rejects `+=` on a String in a loop and an unbraced case-group local.
- A fix that deletes a field after a nested type leaves a blank line before `}` in the per-fixer `.out`, which the full pipeline drops. Add a `.fixed` entry for it.
- `FullPipelineRunner.runFixToFixedPoint` rewrites its input file in place, so recreate probe inputs before probing again.

- The `.out` is linted too. A fix that leaves an uninitialized `int` after a `String` field fails FieldSorting there, so pick a type that sorts after it (e.g. `String value = null`).
- A qualified `Map.Entry` in a fixture fails the lint as a PreferImport error. Use a same-file `Outer.Holder` instead.
- The full pipeline can hide a per-fixer bug, because another fixer may fix the input first (NoArrayTrailingComma handled `{,}`). Check the per-fixer `.out`, not only `.fixed`.

- A concat in a single-line slice's initializer cascades into APPEND_CONCAT and breaks the fixed-point assert. Use a ternary arm instead.
- Every multi-violation slice gets the `fix-multi` sub-test: its fixer sweeps all errors bottom-up to a fixed point, the result must equal the `.out`, and no errors may remain. `.out` must NOT carry `// multi-fix-expected`, which only matters on one-line slices.
- A slice that fixes some sites and refuses others needs `// skip-reason:` with the refused site's reason (`fix-multi-skip`: every remaining error must be refused). The variant `cases.out.minSdk-N.java` files keep that line too.
- Adding a directive line shifts hard-coded `FixResult` line numbers in that fixer test's `eachEventResults` assertions.
- Check a specific skip key last, so the earlier guards stay tested: if one of them regresses, the slice shows the generic skip reason instead.

- Clean files are linted as a whole: 2+ `Objects.requireNonNull` uses trip PreferStaticImport, so use a static import.
- Adding a slice shifts hard-coded line numbers in cross-check tests (e.g. PreferExactAssertionCheckTest).
- Silencing a shape can flip "converts"/"fixed" slices in OTHER topics. Run FullPipelineRegressionTest across every topic, not just your own.

- A slice that drops to ONE error under a minSdk variant switches to the single-fix sub-test. That variant's `.out` keeps `// multi-fix-expected`, and an added import lands where it was inserted, not in sorted order.
- A `.fixed` override that ends up equal to `.out` fails `overrideCasesMustDifferFromBase`. Delete the override.
- Before adding a slice, grep its topic across ALL of `src/test/java`: BaseCheckTestTest, the locator tests and FixerTestUtilTest hard-code line numbers and counts.

- Adding fieldsorting or fieldconsolidation slices shifts the `*.fieldconsolidation.events` snapshots. Regenerate them with `-PupdateSnapshots`, then diff the multisets with line numbers stripped to prove only lines moved.
- FieldRewriteVerifier can hide a fixer guard in the full pipeline. Only StandardCheckTests' `fix-skip` sub-test catches it, so run both harnesses when proving a guard.

- FullPipelineRegressionTest's synthesizer and canonicalize decide the import layout of both the expected and actual output. A change to import-insertion layout needs the synthesizer changed, not the slices.

## Resolver fixes

- A lambda parameter or a `var` declaration has no written type, so a resolver slice built on one can't show the bug. Use explicit types.

- A resolver slice has to make the wrong answer observable. Declare compiling code where the wrong proof equals the declared type and the real type is a subtype of it. Otherwise the check stays silent both before and after the fix.

## Proving a fix

- Quick fail-then-pass across every topic: temporarily break the fixed line with Edit (e.g. append `&& x == null`), run `--tests StandardCheckTests --tests FullPipelineRegressionTest` (about 25s), then restore the line.

- Write the slice first and run it against the old code. It must fail for the stated reason. Then fix, and confirm it passes.
- Pair each failing input with a boundary case: a nearby input that must stay unchanged.
