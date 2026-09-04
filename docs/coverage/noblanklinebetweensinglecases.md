# NoBlankLineBetweenSingleCasesCheck auto-fix coverage

`NoBlankLineBetweenSingleCasesFixer` removes the blank lines between the reported case and the code
above it. It serves both messages: a blank line between two single-line cases, and a blank line
after a braced case. Comments in the gap are kept, and only blank lines outside a comment are
removed. A blank line inside a block or Javadoc comment is part of the comment, so the check does
not count it and the fixer does not remove it.

## Supported (auto-fixable)

| Pattern | Result | Notes |
| --- | --- | --- |
| `case 1:\n\treturn 1;\n\ncase 2:` | blank line removed | Both the `case X:` and `case X ->` forms |
| several blank lines, or whitespace-only lines, in the gap | all of them removed | |
| `}\n\ncase 2: {` / `}\n\ncase 2 -> 2;` after a braced case | blank line removed | |
| `\n// note\ncase 2:` | `// note\ncase 2:` | Line comments in the gap are kept in place |
| `\n/* a\n\nb */\ncase 2:` | `/* a\n\nb */\ncase 2:` | The blank line inside the comment is kept, wherever the comment opens (its own line, or trailing the line above as in `return 1; /* a`) or closes (its own line, or on the case line as in `b */ case 2:`) |
| a `/*` inside a string, a text block or a line comment above the gap | the gap's blank line is removed | Only a real comment shields a blank line |
| two reported gaps in one switch | both closed in one pass | |

## Not supported

| Pattern | Reason |
| --- | --- |
| The gap above the case no longer holds a blank line outside a comment | A sibling fix in the same pass rewrote the lines above the case, so nothing is left to remove |

## Not flagged by check (correct behavior, not a limitation)

| Pattern | Reason |
| --- | --- |
| `case 1:\n\treturn 1;\n/* a\n\nb */\ncase 2:` (the only blank line is inside a comment) | Removing it would change the comment's text |

Part of [auto-fix coverage](../auto-fix-coverage.md).