# RedundantModifierFixer auto-fix coverage

Shared fixer for `NoFinalParametersCheck` and `RedundantModifierCheck`; it removes a single
modifier keyword. It acts only on the 12 JLS modifier keywords (`abstract`, `default`, `final`,
`native`, `private`, `protected`, `public`, `static`, `strictfp`, `synchronized`, `transient`,
`volatile`); any other identifier run is left alone, guarding against code that an earlier fix
in the same pass changed at the violation column.

## Supported (auto-fixable)

| Pattern | Replacement | Notes |
| --- | --- | --- |
| Modifier keyword + single space (`abstract void m();`) | Remove keyword and the trailing space | Standard case |
| Modifier keyword + tab separator (`final\tint x;`) | Remove keyword and the trailing tab | Tab-indented codebases produce tab separators after column-aligned modifiers |
| Modifier at end-of-line with no trailing whitespace (`int abstract`) | Remove keyword; line keeps any prefix text | No trailing whitespace to remove |
| Resulting line is blank after the splice (`public` alone on the line) | Empty replacement (whole line removed) | The line is deleted entirely |
| Keyword in the middle of multi-modifier declaration (`public static final int X`) | Removes only the flagged keyword | Other modifiers on the line are untouched; `RedundantModifierCheck` may fire on each separately and process them in subsequent iterations |

## Not supported

| Pattern | Reason |
| --- | --- |
| Text at the violation column is not a whole JLS modifier keyword: another word (`compareTo`, `return`, `sealed`), a keyword inside a longer name (`final_count`, `static2`, `isstatic`), or no letter at all (`123`) | `cannot remove the modifier: the reported column does not start a whole-word JLS modifier keyword, so the code there changed earlier in this pass` |

Known limitation: code that changed at the violation column can hold a *different* valid modifier
than the one the upstream check intended. The whitelist confirms "*a* modifier" but cannot confirm
"*the* modifier flagged."

Known limitation: non-ASCII Unicode letters at the violation column form identifier runs like any
other; the whitelist closes the corruption path, since such a run never matches a JLS keyword.

Part of [auto-fix coverage](../auto-fix-coverage.md).