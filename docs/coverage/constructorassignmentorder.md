# ConstructorAssignmentOrderCheck auto-fix coverage

The fixer groups the `this.xxx = ...` assignments of constructor and instance initializer bodies
(simple single-line, multi-line, variable-dependent) and sorts within each group. Local variable
declarations are placed before the assignments that reference them.

## Supported (auto-fixable)

| Violation type | Pattern | Auto-fix | Notes |
| --- | --- | --- | --- |
| Alphabetical order | `this.beta = b; this.alpha = a;` | Yes | Swaps/sorts by field name |
| Simple before multi-line | Multi-line before `this.alpha = a;` | Yes | Moves simple group before multi group |
| Non-var before var-dependent | Var-dependent before `this.beta = x;` | Yes | Moves non-var groups before var group |
| Var sub-group order | `this.beta = second; this.alpha = first;` | Yes | Sorts by variable declaration order |
| Field-to-field dependency | `this.zeta = x;` / `this.beta = zeta;` / `this.alpha = x;` | Yes | Respects dependency: a field written above an assignment that reads it stays above it while the rest is sorted (`this.alpha = x;` / `this.zeta = x;` / `this.beta = zeta;`). Both `this.field` and bare `field` references count. A read of a field written further down is refused instead (see Not supported) |
| Shadowed bare reference | ctor param/local `value`, `this.tracks = value + 1;` | Yes | A bare name shadowed by a parameter or local isn't a field dependency; alphabetical order applies |
| Member/method sharing a name | `this.beta = other.value;` / `this.beta = value();` | Yes | `other.value` and `value()` aren't bare field references, so no dependency is inferred |
| Lambda parameter or `case` name sharing a field's name | `this.zeta = names.stream().filter(alpha -> alpha.length() > 1).toList();` / `case alpha, beta -> 1;` / `case String alpha -> alpha.length();` | Yes | A lambda parameter or `case` pattern binding is no field read inside its own lambda or rule, and a `case` constant never is, so alphabetical order applies. A bare `alpha` outside that scope (`alpha + names.stream().filter(alpha -> ...)`, `default -> alpha;`) is still a dependency |
| Assignment split before its `=` | `this.beta` / `= 1;` before `this.alpha = 2;` | Yes | Counts as a multi-line assignment and moves as a whole, both lines together |
| Multi-line alphabetical | Two multi-line anonymous class assignments out of order | Yes | |
| Text blocks in assignments | `this.x = """\n...\n""";` | Yes | Reordered as a multi-line assignment; braces, quotes, semicolons and names inside a string, char, comment or text block are never read as code |
| Multi-line local var decl, referenced by an assignment | `final var x =\n\t\tcompute(a);\n\tthis.f = x;` | Yes | The full multi-line declaration span is carried and emitted just before the assignment that reads it |
| Local var used by another local var | `final var a = f(); final var b = a + 1; this.x = b;` | Yes | A var whose initializer reads another local var is emitted after the var it depends on, so relocation never creates a forward reference |
| Nested generics in local var | `Map<String, List<Integer>> m = ...` | Yes | The declaration is carried verbatim |

## Not supported

| Pattern | Skip reason |
| --- | --- |
| Read before write: `this.beta = alpha; this.alpha = 3;`, `this.zeta = names.stream().filter(n -> n.equals(alpha)).toList(); this.alpha = a;`, `this.alpha = () -> System.out.println(value); this.value = seed;` | `cannot reorder assignments: an assignment reads a field written after it, and moving that write up would change the value read`. The read sees the field's old value (`0`, `null`) before the fix and the written one after it, so the result still compiles but runs differently. A lambda counts too, since a later assignment could call it. A read of a field written earlier (`this.zeta = x; this.beta = zeta; this.alpha = x;`) keeps its order and the rest is sorted around it |
| Circular dependencies beside another reported violation: `this.a = b + 1; this.b = c + 1; this.c = a + 1; this.z = 1; this.d = 2;` | `cannot reorder assignments: a field dependency cycle has no valid order`. A cycle on its own, of two fields or more (`this.a = b + 1; this.b = c + 1; this.c = a + 1;`), is not flagged at all, since no order satisfies it |
| Multiple statements on one line: `this.b = 2; this.a = 1;` (two assignments, or an assignment and another statement, on one physical line) | `cannot reorder assignments: multiple statements share a line`. A whole-line move would duplicate or drop the shared line |
| Field assigned more than once: `this.x = 1; this.y = x; this.x = 2;` | `cannot reorder assignments: a field is assigned more than once`. Sorting by field name would change which value a later read sees |
| Interleaved comment: standalone `//` or `/* */` comment between the reordered assignments | `cannot reorder assignments: an interleaved comment would be lost` |
| Interleaved statement: `System.out.println()` or another non-assignment statement between the reordered assignments | `cannot reorder assignments: an interleaved statement would change execution order` |
| Fewer than two field assignments: a body at the reported position holding one `this.x = ...` or none | `cannot reorder assignments: the body at the reported position holds fewer than two field assignments`. The check never reports such a body, so only a position an earlier fix in this pass moved, or a direct caller, reaches it |
| Unreferenced local var with a side-effecting initializer: `final var x =\n\t\tcompute(a);` (no assignment reads `x`) | `cannot reorder assignments: relocating an unused local would move its initializer's side effects`. An unread var whose initializer is side-effect-free, e.g. `x + 1`, is still moved after every assignment, unless it reads a field written after it (next row) |
| Local var reading a field the reorder moves it past: `final var snapshot = beta; this.beta = x; this.alpha = x;`, or `final var snapshot = alpha; this.zeta = snapshot; this.alpha = x;` | `cannot reorder assignments: moving a local past a write of the field it reads would change its value`. `this.beta` counts the same as `beta`, and so does a bare `beta` that a local declared further down shares a name with, since that local is not in scope yet. A parameter named `beta` shadows the field, and a local declared after the write (`this.beta = x; final var snapshot = beta;`) stays after it, so both still reorder |

Part of [auto-fix coverage](../auto-fix-coverage.md).