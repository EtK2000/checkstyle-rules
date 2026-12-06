# UnusedImportsCheck auto-fix coverage

Deletes the unused import line (the check has already decided the import is removable).
`java.lang.<SimpleName>` imports are deleted unconditionally; other imports are re-verified against
the file body before deletion (guarding against a same-pass interaction with another fixer), and a
residual blank line is swept. An import that opens the file
takes the blank line below it along, so the file does not start with a blank line; one below a
header comment leaves that blank line in place.

## Not supported

| Pattern | Reason |
| --- | --- |
| The body still uses the simple name | Deleting the import would break compilation |
| Line doesn't parse as `import [static] X.Y;` | Malformed import, not safely removable (single-line `//` and `/* */` comments on the import line are stripped first, so a commented-but-otherwise-valid import is still removed) |
| A trailing block comment opens on the import line but closes on a later line | Deleting only the import line would orphan the comment continuation |
| A wildcard import (`import java.util.*;`, `import static java.util.Map.*;`), used or not | `cannot remove the import: a wildcard import may supply a name the file uses, and the fixer cannot tell which`. The check does not report a wildcard, so this is reached only when a position no longer holds the import it was reported for |

Part of [auto-fix coverage](../auto-fix-coverage.md).