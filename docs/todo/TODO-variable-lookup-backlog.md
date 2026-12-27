# TODO: variable and type lookup backlog

Found while making `AstResolve`'s lookups linear (2026-12-25). Delete an entry once it is fixed.

## Wrong answers

Each snippet is the body of a class `T`, with `probe(Object)` declared in it. javac accepts all three,
and the "Today" answers come from running them.

| Snippet | Asked with | Today | Java |
|---|---|---|---|
| `static class Deep { String items; }` / `interface Face { class Deep { char[] items; } }` / `static class Holder implements Face { static class Inner extends Deep { void m() { probe(items); } } }` | `resolveVariableType` | `String` | `char[]` |
| `static class Box { static char[] items; }` / `void m() { class Box { static String items; } probe(Box.items); }` | `expressionTypeName` | `char[]` | `String` |
| `interface Box { char[] ITEMS = {}; }` / `static class Holder { @interface Box { String ITEMS = ""; } void m() { probe(Box.ITEMS); } }` | `expressionTypeName` | `char[]` | `String` |

1. `sameFileTypeBody` tries every declared type, however far out, before any inherited member type.
2. `sameFileClassDef` never looks at local classes.
3. `sameFileClassDef` skips annotation types, so it finds one further out.

## Unknown where Java knows

Pinned as unknown by `AstResolveTest.testInheritedFieldOfASupertypeThatIsNotResolved` and two rows of
`expressionTypeNameProvider`: member types inherited through an anonymous class, through a supertype
that is itself inherited, or named as `Sub.Deep`, and `Type.field` on a local class or an inherited
member type.

## Still quadratic

Found by reading the code, not measured.

- n reads of `var x = mk();` in a class of n methods: `mk`'s return type is searched for on each read.
- `expressionTypeName` on n unbound names: each scans the enclosing subtrees for patterns.
- `VariableScope.lookupVariable` from n `case` groups: its own walk over the earlier groups.
