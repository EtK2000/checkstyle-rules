# AvoidNoArgumentSuperConstructorCallCheck auto-fix coverage

The fixer deletes the reported `super()` call together with its terminating `;`, so a fix never
leaves a stray semicolon. What remains of the line is rejoined at the line's own indentation; when
nothing remains, the line goes.

## Supported (auto-fixable)

| Pattern | Replacement |
| --- | --- |
| The call alone on its line (`super();`) | the line is deleted |
| Any spacing inside the call (`super( )`, `super ()`, `super() ;`) | deleted |
| The call sharing its line (`X() { super(); }`) | `X() { }` |
| Code after the call (`super(); x = 1;`) | `x = 1;`, at the original indentation |
| A trailing comment after the call (`super(); // needed`) | `// needed` is kept, at the original indentation |
| The call spanning lines (`super(`/`);`) | every line of the span is deleted |
| A commented-out `super();` | never matched |
| A bare `super();` sharing its line with a qualified `outer.super()` | only the bare call is deleted |

## Not supported

| Pattern | Skip reason |
| --- | --- |
| A comment between the call's own tokens (`super( /* keep */ );`, `super() /* keep */ ;`) | `cannot remove the super() call: a comment sits inside it` (deleting the span would take the comment with it) |
| No zero-argument `super()` at the reported position: a qualified `outer.super()`, a `this()` delegation, a `super(args)` call, or a line a sibling fixer rewrote | `cannot remove the super() call: no zero-argument super() call at the reported position` |
| The file does not parse | `cannot remove the super() call: the file could not be parsed to locate it` |

A qualified `outer.super()` supplies the enclosing instance an inner class's constructor needs, so
it is required rather than redundant and the check never reports one. The fixer still refuses it,
since a position an earlier fix in the same pass moved can land there.

Part of [auto-fix coverage](../auto-fix-coverage.md).