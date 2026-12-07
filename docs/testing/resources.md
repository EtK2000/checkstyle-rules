# Test resources and cross-check rules

Part of the [testing guide](../testing.md). Read this when adding or moving fixture cases
(`cases.*.java`), registering a new check in `checkstyle.xml`, or testing checks that share token
types.

## Cross-check testing (for related checks that partition contexts)

When two or more checks divide responsibility over the same token types (e.g. one handles stacked
annotations on declarations, another handles inline annotations on parameters), run every test
resource file from each check against ALL related checks. Every file must produce zero violations
from the other check. This catches context-detection bugs where one check fires in the other's
territory.

```java
// AnnotationOwnLineCheck must not fire on any SameLine test files
assertTrue(BaseCheckTest.runCheck(AnnotationOwnLineCheck.class, SAME_DIR + "cases.clean.java").isEmpty());
assertTrue(BaseCheckTest.runCheck(AnnotationOwnLineCheck.class, SAME_DIR + "cases.in.java").isEmpty());
// ... and vice versa for every file
```

## Cross-check impact of new checks

When registering a new check or extending an existing one in `checkstyle.xml`, it immediately
fires on ALL source files AND test resources via `checkstyleTestResources`. Before running
`./gradlew check`:

1. Search existing test resources for patterns your check would flag (e.g. `grep -r
   "Arrays.asList"` for a new Arrays.asList check)
2. Add cross-check suppressions in `suppressions-test-resources.xml` for test directories where
   the pattern appears legitimately
3. Check if your new detection overlaps with an existing detection on the same code pattern
   (e.g. `Arrays.asList` inside `Collections.unmodifiableList` is caught by both the copyOf check
   and the Arrays.asList check, need parent-chain exclusion to prevent double-firing)

## Test resource consolidation

Never create a violation file with only one violation. Group related violations into shared files by
rule category (e.g. all stream simplifications in one file, all Collections factory replacements in
one file). This keeps the test suite manageable and makes it obvious when a rule fires on the wrong
input.

When violations in the same file have different minSdk gates, the minSdk boundary tests must account
for the ungated violations still firing. For example, a file with both `stream().count()` (no gate)
and `stream().forEach()` (API 24+) should expect 2 violations at minSdk 23 (only forEach suppressed)
and 3 at minSdk 24 (all fire).

## Multi-file scenarios

A test that needs several files on disk (a sibling class, a dependency, `A.java` beside `B.java`,
or a file a slice cannot hold verbatim, such as one with a BOM) keeps each scenario in its own
directory, `inputs/<topic>/<scenario>/<File>.java`, with subdirectories as the test needs them.
`TestResources.writeScenario(topic, scenario, dir)` copies the tree into `dir` byte for byte and
returns the written files. Scenario files are linted like every other fixture. Add a suppression
only when the scenario has to break a rule, scoped to that scenario's directory.

## File formatting in test resources

New test resource files must comply with the project's formatting rules:

- No trailing newline at end of file (use `perl -pi -e 'chomp if eof'` after creating)
- Methods alphabetically ordered
- TAB indentation, no spaces
- LF line endings
- No unused imports
- Inner classes at top of class body (per ClassStructureOrderCheck)