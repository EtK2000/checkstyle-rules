# Code Style Conventions

## Threading & Annotations

- All classes must have a thread annotation (`@MainThread`, `@AnyThread`, etc.)
- All non-primitive fields and parameters must be annotated with `@NonNull`/`@Nullable`, except
  final fields initialized inline (at definition), which don't need `@NonNull`. Final fields set in
  constructors DO need it
- Always add `@CheckResult` on methods that return a value without side effects
- Always add `@Override` on overriding methods, including explicitly declared record accessors
- Annotations are always sorted alphabetically, whether stacked (on methods/classes, each on its own
  line) or inline (on parameters, e.g. `@NonNull @NonUiContext Context ctx`)
- Modifiers in JLS order: `public`/`protected`/`private`, `abstract`, `static`, `final`,
  `transient`, `volatile`, `synchronized`, `native`, `strictfp`
- No redundant modifiers (e.g. `public` on interface methods, `static` on interface fields)

## Class Structure (top to bottom, separated by blank lines)

1. Inner classes/enums/records (at top of class)
2. Static fields
3. Static initializers
4. Static methods
5. Instance fields
6. Instance initializers/constructors
7. Instance methods

## Prefer

- Record classes over classes with all final fields
- Package-private classes in separate files over inner classes. When the same class is needed by
  multiple sub-packages, place it in the shared parent package with `public` visibility instead of
  duplicating it
- Consolidate similar classes into one (e.g. via overloaded constructors, generics, or extra
  parameters) rather than keeping near-duplicates, the same principle as consolidating correlated
  constants across classes. This applies to inner classes too: when multiple classes share the same
  inner class pattern, extract a parameterized standalone class
- `var` whenever possible, especially in for-each and try-with-resource. With `var`, omit `<Object>`
  in generic constructors (e.g. `var x = new LinkedHashSet<>()` not `new LinkedHashSet<Object>()`)
- Pattern matching in `instanceof` when the new type is used
- Pattern matching switches where applicable
- Switches over large if-else chains (especially on enums)
- Prefix increment/decrement (`++i`, `--i`)
- Least accessible visibility (private > package-private > protected > public)
- Specific API methods over generic ones when available (e.g. `.getFirst()` over `.get(0)`), as long
  as there are no compatibility issues (e.g. Android SDK min version)
- `StandardCharsets` constants over charset name strings (e.g. `StandardCharsets.UTF_8` over
  `"UTF-8"`). Requires Android API 19+
- Lambda expressions over anonymous classes for functional interfaces
- Literal suffix over widening cast (e.g. `100L` over `(long) 100`)
- Imports over fully qualified names
- `.equals()` over `==` for String comparisons
- Reuse existing code or extract utilities over duplication

## Fields Sorting (within static or instance group)

1. finals with inline values first, then finals without inline values, then non-finals
2. Within each immutability group, sort by type in two tiers:
   a. Primitives, sorted by type name (boolean, byte, char, double, float, int, long, short)
   b. Every other type, sorted case-insensitively by simple type name: type arguments and
      qualifiers don't count (`List<String>` and `java.util.List` sort as `List`, `Map.Entry` as
      `Entry`), so `Abc`, `abd`, `ABE` is in order
   Array types sort right after their base type (`int`, then `int[]`, then `int[][]`, then `long`).
   This applies within each tier (primitive arrays stay with primitives, reference arrays stay
   with reference types).
   Visibility (public/private) does NOT affect ordering.
3. Multiple fields of the same type and modifiers on a single line, sorted alphabetically by field
   name (initialized or not). Annotations must match too. The fields don't need to be adjacent, but
   a merge never crosses the `final` split in item 1 (finals with inline values stay apart from
   finals without) or a dependency (item 4). A Javadoc (`/** */` or `///`) keeps its field apart.
   Only short fields merge: no value, or name + value (comments included) at most 30 characters
   on one line. A value written across lines is measured joined onto one line, and merges joined
   that way (`beta =` / `12` becomes `beta = 12`), unless it cannot become one line (a comment, a
   text block, or a line break inside a non-empty class body, block or switch). A field with a
   longer value keeps its own declaration.
   When a merged declaration exceeds the line length, it wraps after a comma, never inside
   `name = value`. Constants (a field with a value written `static final`, and any field of an
   interface or annotation type) are exempt: on their own lines or merged by hand, both are fine,
   and they are never merged automatically. A multi-name declaration sorts among the other fields
   by its first name
4. Exception: when a field's value depends on another field, keep the dependency order instead of
   alphabetical. This applies to all fields (static finals, instance fields, locals, etc.).
   Example: `NOW` before `FUTURE = NOW + ...` before `PAST = NOW - ...`. `FUTURE` and `PAST`
   depend on `NOW`, so `NOW` must come first despite alphabetical order

## Method Sorting

- Methods sorted alphabetically by name within their section (static methods, instance methods)
- Overloads: fewer params first; when param counts are equal, sort by parameter types left-to-right
  following field sorting rules (primitives before reference types, alphabetical within each group).
  When types also match, called-by-others above callers
- Example: `func(int a)` before `func(Object a)`, `func(int a)` before `func(int a, int b)`,
  `func(char a)` before `func(int a)`

## Formatting

- TABs for indentation (not spaces)
- No final comma after last enum/array value
- No blank line at start or end of a class/file
- No blank line immediately before a closing brace
- Never double blank lines
- Blank line separating the groups in class structure and between functions
- No braces around single-line ifs/whiles/fors/do-whiles, but if the body spans multiple lines (even
  if it's a single expression), use braces. Each level is evaluated independently: only the levels
  whose own body is multi-line need braces. Example:
  ```java
  for (...) {
      if (...)
          stmt;
  }
  ```
  The `for` body is two lines (`if` + `stmt`), so it needs braces, but the `if` body is one line
  (`stmt`), so it doesn't
- Never one-line simple ifs/whiles/fors. Do-while has tier-based formatting:
  - Tier 2 (body on do line, while on next): simple body (increment/decrement, simple
    assignment/compound-assignment, single non-chained method call).
    `do --x;\nwhile (x > 0);`, `do list.add(x);\nwhile (x > 0);`
  - Tier 3 (body on own line): chained calls, new expressions, complex RHS.
    `do\n\tcomplex();\nwhile (x > 0);`
  When body is on the `do` line (tier 2), never use braces
- In switch statements: blank line after `break;` before the next case; no blank line between
  single-line cases (case label + one statement like `return`/`throw`/`yield`). No blank line
  after a braced case (the closing brace provides visual separation)
- No braces on `case`/`default` blocks unless required (i.e. a variable is defined in the case's
  direct scope)
- Switch cases sorted: alphabetically for names, numerically for literals. Named constants
  sort before numeric literals. Numeric/digit content sorts before alphabetic content in
  char/string literals. For fall-through labels (`case A: case B:`), sort by the first
  label. For comma-separated labels (`case A, B ->`), sort within the list AND sort cases by
  their first label. `default` must always be last
- Prefer enhanced (arrow) switch syntax (`case X ->`) over traditional (`case X:`) when each
  case has a single statement (with break), return, throw, or yield. Fall-through labels
  (no body) are fine, they become comma-separated in enhanced syntax
- `else`/`catch`/`finally` on their own line, not cuddled with the closing brace (i.e. `}\nelse`,
  not `} else`)
- LF line endings
- One statement per line
- No unused imports
- No unused local variables
- No trailing whitespace
- Blank lines must be completely empty
- No trailing newline at end of file
- No redundant casts
- No redundant `super()` calls (implicit when no-arg)
- No explicit initialization to default values (`int x = 0` -> `int x`,
  `Object o = null` -> `Object o`)
- No reassignment of pattern variables from `instanceof`
- No redundant null checks with `instanceof` (`x != null && x instanceof Foo` ->
  `x instanceof Foo`)
- Simplify boolean expressions (`b == true` -> `b`, `b == false` -> `!b`, `!false` -> `true`)
- No emoji or special Unicode symbols in code
- Uppercase hex digits (`0xFF` not `0xff`), lowercase `0x`/`0b` prefixes, uppercase `L` suffix
- Only use `this.XXX` when required (e.g. shadowing) or when assigning an instance field
- Method parameters are never `final`; local variables are `final` wherever possible (except
  for-each iteration variables and variables declared in a `for` loop's init, like `i` in
  `for (var i = 0; ...)`)
- Method/constructor signatures and calls: prefer single line. When too long, break to multi-line
  with no arguments on the opening or closing paren lines. If all arguments fit on a single line
  (just not with the call), they may share that line; otherwise each argument goes on its own line.
  Exception ("ternary"): when a call has exactly one argument that is a ternary expression, the
  condition stays on the opening paren line, `?` on the next line (with the true branch), `:` on
  the line after that (with the false branch), and the closing paren on its own line. Example:
  `method(condition\n\t\t? trueValue\n\t\t: falseValue\n);`
  If the entire ternary fits on one line, keep the closing paren on that line too:
  `method(condition ? trueValue : falseValue);`
  Exception ("inline block"): when a call has exactly one argument that is a lambda, anonymous
  class, constructor call (`new XXX(...)`), or special processing method (`List.of`, `Map.of`,
  `Arrays.asList`, `Context.getString`, `Context.getResources().getQuantityString`), the argument
  stays on the opening paren line and its
  closing brace/paren stays on the closing paren line. For braceless (expression) lambdas that
  extend past the opening line, the closing paren goes on its own line instead.
  Examples: `method(x -> {\n\tbody;\n});`, `method(v ->\n\t\texpr\n);`,
  `list.add(new Foo(\n\targ1,\n\targ2\n));`
  For constructor args with method chaining (`new Foo().bar()`), the constructor starts on the
  opening paren line and the closing paren goes on its own line (like braceless lambdas).
  Exception to both: when the argument's last line starts with a closer whose opener is on the
  opening paren line, and that line has the same leading whitespace as the opening paren line, the
  closing paren stacks onto it (`stage.addActor(new Dialog(\n\t\targ\n).fadeIn());`,
  `.flatMap(v -> Stream.concat(\n\t\ta,\n\t\tb\n));`). A stacked closer at any other indent is a
  violation, after a plain constructor too (`list.add(new Foo(\n\t\targ\n\t));`).
  Exception ("text block"): when the last argument is a bare text block whose opening `"""` is on
  the opening paren line and whose closing `"""` is on the closing paren line, both stay there
  (`log("""\n\t\ttext\n\t\t""");`, `assertEquals(expected, """\n\t\ttext\n\t\t""");`). A text block
  wrapped in a call, cast, operator or parentheses (`""".formatted(x)`, `""" + x`) does not count.
  Both ternary and inline block exceptions also apply when there are exactly two arguments and the
  first is `this` or an Android resource identifier (`R.xxx.yyy` or `android.R.xxx.yyy`).
  Example: `method(this, x -> {\n\tbody;\n});`
  The inline block exception also applies to `Handler.postDelayed` with a braced lambda as the
  first argument and the delay as the second.
  The inline block exception also applies to `computeIfAbsent` with a braced lambda as the second
  argument (the key stays on the opening paren line, the lambda's closing brace/paren on the
  closing paren line). This is gated on the method name, not on any two-argument call with a
  lambda, because a `computeIfAbsent` key is short while an arbitrary method's first argument may
  be long. Example: `map.computeIfAbsent(key, k -> {\n\tbody;\n});`
  The inline block exception also applies to a two-argument `put` whose second argument is an inline
  block (a chained constructor like `new JSONObject().put(...)`, a lambda, or an anonymous class):
  the key stays on the opening paren line and the value's closing brace/paren on the closing paren
  line. Like `computeIfAbsent` this is gated on the method name, because a `put` key is short.
  Example: `obj.put("View", new JSONObject()\n\t\t.put("key", value)\n);`
  `getString` is only recognized with a known Context receiver (parameter typed as `Context`,
  variable assigned from `requireContext()`/`getContext()`/`requireActivity()`/`getActivity()`, or
  calling directly on one of those)
- No empty switch statements, if bodies, else bodies, loop bodies, or stray `;` statements. Remove
  them, but preserve any side effects in the condition/expression. Example: `if (++i < 5);` becomes
  `++i;`, `switch (a.mutate()) {}` becomes `a.mutate();`
  - Exception: a clause body written as a bare `;` is fine when a comment sits on the semicolon's
    own line, because the `;` is load-bearing (the clause cannot be written without it) and the
    comment is what marks the no-op deliberate. Applies to `if`, `else`, `while`, `for` and `do`:
    `if (x > 0)` / newline / tab / `; // handled by the caller`. A block comment on that line
    (`; /* handled by the caller */`) counts too; a comment on the line *above* does not
  - The exception does not exist for `{ }`: `;` plus a comment is the sanctioned form, so an empty
    braced body is a violation commented or not. It does not exist for a `switch`, a `static`
    initializer or an instance initializer either, since none of them has a `;` spelling
  - It also does not apply to a stray `;` (one that is not a required clause body). That semicolon
    is not needed at all, so it goes and any comment on its line stays
- Early returns and guard clauses preferred over deep nesting

## Naming & Comments

- Always use understandable variable names (except `i`, `j`, `k` for index iteration)
- No slop comments. A comment is slop if the same information is already conveyed by the method
  name, variable names, Javadoc, test name, class name, or surrounding code. This includes
  section headers that summarize what a Javadoc already says, test markers that restate fixture
  method names, and parsing comments on self-evident patterns (indexOf, depth-tracking loops).
  Only TODOs (FIXME for high priority) or explanations of genuinely non-obvious logic. If the
  code is clear without a comment, don't add one
- Magic numbers/strings should be `static final` variables, consolidated if correlated across
  classes

## Constructor/Initializer Assignments

- Assign fields alphabetically in 2 chunks: (1) simple one-line assignments, then (2) multi-line
  assignments
- Exception: if assignments have dependencies between them or their calculations, group dependent
  assignments together in their own chunk, still alphabetical within each chunk
- Exception: when the statement right after the assignments reads a field one of them assigns
  (`this.env = new Env();` then `env.define(...);`), that assignment is pinned last, beside the
  statement that sets it up. Local declarations right after the assignments count too (their
  initializers, and the statement after them), and a statement reading two such fields pins both,
  in their input order

## Ordering (when order doesn't matter)

- Alphabetize variable/field access
- Alphabetize function calls: implicit `this` calls first, then by full name
    - Example: `func()`, `a.b()`, `b.a()`, `b.b()`

## Resources

- Icon drawables must be named `icon_XXX.xml`, not `ic_XXX.xml`

## Edge Cases & Testing

- Always think about weird input or edge cases
- Tests should cover all such cases
- Check `docs/` for project-specific testing guides. If a `docs/testing.md` exists, read it before
  writing any code and follow it as a driving process, not a post-hoc audit. Its coverage checklist
  names a `docs/testing/*.md` detail file for each step; reading that file is part of the step. Use
  `docs/README.md` (the index) to find the right doc instead of globbing and reading blind
- Never Read a whole fixture file to inspect a case. `tools/slice show <topic> <case>` prints the
  in/out/fixed versions with line ranges, `tools/slice list <topic>` inventories a topic, and
  `tools/slice find <pattern>` searches case names across all topics. Full Reads are for when you
  genuinely need the whole file (e.g. reordering cases)
- Before writing code: list every input category, plan clean/violation/boundary tests for each, and
  write the coverage matrix. Every cell must be filled before declaring done
- While writing code: test each branch immediately after writing it, not after finishing all code
- After writing code: trace every matrix cell to a test method, verify every branch has both-path
  tests, verify assertions are exact (counts, positions, messages), then run the full test suite
- Branch coverage: every conditional/guard must have a dedicated test that exercises it
- Boundary pairing: for every accepted value, write a rejection test with a "nearby" invalid value
- Axis coverage: when code handles multiple independent dimensions, test each axis individually.
  Cross-axis tests are only needed when axes interact in the code
- Cross-check tests: when related components partition the same input space, test every input file
  against all related components, asserting zero false positives
- Integration tests: every entry in a dispatch map/registry must have an end-to-end test asserting
  exact full output, not just spot-checks with contains/assertFalse
- Only add messages to assertions when they provide non-obvious context (e.g. guard assertions).
  Don't add messages when the test name already describes the expected behavior
- Never remove test cases without asking. When logic changes cause a test to change behavior (e.g.
  clean becomes violation), move it to the correct file rather than deleting it
- Never remove or rewrite code the user asked for just because it causes a test/check failure. Fix
  the underlying issue instead. If a new test case exposes a bug in another check, fix that check
- Never suppress warnings/errors or add any type of suppressions without asking the user
  first. If an issue is found on any file, investigate whether the check has a bug (missing
  context handling) before reaching for a suppression
- After ANY code change (including test resources, comments, reordering), run the full test/check
  suite: `./gradlew check`, never a subset like `test`
- Assume the codebase has zero pre-existing compilation errors, test failures, or checkstyle
  violations. If checks fail after your changes, the failure is caused by your changes.
  Do not try to verify whether it was pre-existing

# Writing Style

- No emdashes. Write like a normal developer, not a book author. Use commas, periods, or just
  restructure the sentence