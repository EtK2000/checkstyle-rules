# FinalLocalVariableCheck auto-fix coverage

The fixer inserts `final` right before the declaration's type, which puts the modifier after any
leading annotation (`@Nonnull Runnable r` -> `@Nonnull final Runnable r`;
`AnnotationOwnLineCheck` then moves the annotation onto its own line).

## Supported (auto-fixable)

| Pattern | Replacement |
| --- | --- |
| Single-line decl (`int x = 5;`) | `final int x = 5;` |
| Multi-var single-line where every variable was reported (`int x, y;`) | `final int x, y;` (one insertion covers both variables) |
| Split decl, type on its own line (`List<String>` / `l = x;`) | `final` inserted on the type line |
| Split decl with blank line(s) between type and name | `final` inserted on the type line |
| Split decl with a comment between the type and the name | `final` inserted on the type line, the comment untouched |
| Split multi-var where every variable was reported (`Runnable s,` / `other;`) | `final` inserted on the type line |
| Decl preceded by another statement on the same line (`X = a; int y = 0;`) | `final` inserted before the declaration's own type (`X = a; final int y = 0;`) |
| Type spanning lines (`Map<String,` / `List<Integer>> m = ...`) | `final` inserted on the type's first line, not the name's |

## Not supported

| Pattern | Skip reason |
| --- | --- |
| Already `final`, however it is spelled or laid out across lines | `cannot add 'final': the declaration already has it` |
| Multi-var declaration where the check reported only some of the variables | `cannot add 'final': not every variable of the declaration was reported` |
| No local variable declaration at the reported position (a sibling fixer collapsed the line, or the position names a field) | `cannot add 'final': no local variable declaration at the reported position` |
| The file does not parse | `cannot add 'final': the file could not be parsed to locate the declaration` |

`final` binds the whole declaration, so a run of declarators can only take it when every one of them
is effectively final. The check reports exactly the variables that are, so a declaration is fixed
only when every one of its variables was reported: `int x = 5, y = 6;` followed by `y = 7;` is left
alone, since `final` there would stop the file compiling.

Part of [auto-fix coverage](../auto-fix-coverage.md).