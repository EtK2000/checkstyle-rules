# PreferExactAssertionCheck auto-fix coverage

The check fires on `assertTrue`/`assertFalse` whose argument is a comparison operator, an
`instanceof` expression, or a top-level negation (`!x`). A negation is read as a whole `!` chain
(`!!x`, `!(!x)`): an odd chain flips the method, an even one keeps it and is reported as
"Remove the redundant negations from the 'assertTrue' argument.". The `instanceof` form is
framework-gated: JUnit 4's `Assert` has no `assertInstanceOf`, so the
check suppresses the violation when the call resolves to JUnit 4. Resolution rule: a receiver
written with its package is matched against the holder's full name (`org.junit.Assert` ->
suppress, `org.junit.jupiter.api.Assertions` -> fire); a receiver written as a bare name carries
no package, so its simple name is all there is to go on (`Assert` -> suppress, `Assertions` ->
fire), unless the file declares that name itself, which then is not JUnit's class (nothing is
reported); an unqualified call requires a static import whose class is
`org.junit.jupiter.api.Assertions` with none whose class is `org.junit.Assert`.
The comparison and negation forms are not framework-gated (`assertEquals` /
`assertTrue` / `assertFalse` exist under both frameworks). Only static imports count;
non-static type imports don't enable unqualified method resolution and are ignored.

An unqualified call inside a class that extends JUnit's own holder, directly, through a same-file
or classpath subclass, or around a nested class, binds to that holder whatever the file imports
(JLS 15.12.1), so it is reported with no static import, or with one from the other framework
(`class T extends Assertions` under `import static org.junit.Assert.assertTrue;`). The
replacement is inherited from the same holder, so the fix adds no import. `Assert` has no
`assertInstanceOf`, so a class extending it gets the `instanceof` rewrite only under a static
import from `Assertions`, which the fix draws the replacement from.

The holder is matched by full name, never by a suffix, because a class called `Assertions` or
`Assert` in some other package is a different class that need not declare the same methods.
`com.example.Assertions.assertTrue(...)`, and an unqualified call under
`import static com.example.Assertions.assertTrue;`, are therefore invisible to both the check and
the fix: nothing proves the call is a JUnit assertion, so nothing is reported. The one spelling
this cannot see through is a bare receiver brought in by a type import
(`import com.example.Assertions;` then `Assertions.assertTrue(...)`), which would need the type
imports resolved to tell apart from JUnit's.

Which imports are in scope is read from the parse, not from the import lines' text, so how an import
is written does not change what it means: a comment before `import`, after the `;` or between the
name's tokens, JLS-legal whitespace inside the qualified name (`import static a . b . C . m ;`), and
a line break anywhere in the declaration all read the same, and the import a fix adds always names
the collapsed, comment-free FQN. An `import` written *inside* a block comment or a text block is
content rather than an import: it neither supplies the class an added static import is drawn from
nor counts toward the both-frameworks ambiguity.

The check also measures the replacement it is asking for: `assertInstanceOf(Y.class, x)` is longer
than the `assertTrue(x instanceof Y)` it replaces, and a multi-line call folds onto one line, so an
`instanceof` or negation violation whose rewrite would exceed the line-length budget is left
unreported rather than reported and then refused. A negation chain is measured with the whole chain
stripped, which is the form the fix emits. Comparison violations are exempt, since no rewrite
is offered for them under any width.

The budget does not change which rule applies. An over-budget `instanceof` rewrite drops the report
rather than falling through to the negation rule, so `assertTrue(!(longChain() instanceof Y))` is
reported once as an `instanceof` violation or not at all, never as "a negated argument" at the same
site.

## Supported (auto-fixable)

| Pattern | Replacement | Notes |
| --- | --- | --- |
| `assertTrue(x instanceof Y)` | `assertInstanceOf(Y.class, x)` | Unqualified, JUnit 5 static import in scope |
| `assertFalse(!(x instanceof Y))` | `assertInstanceOf(Y.class, x)` | Single negation cancels with `assertFalse` |
| `assertTrue(!!(x instanceof Y))` | `assertInstanceOf(Y.class, x)` | Double-negation parity |
| `assertTrue(o instanceof java.lang.String)` | `assertInstanceOf(java.lang.String.class, o)` | Fully-qualified type preserved |
| `assertTrue(o instanceof java.util.Map.Entry)` | `assertInstanceOf(java.util.Map.Entry.class, o)` | Nested type |
| `assertTrue(ex.getCause() instanceof RuntimeException)` | `assertInstanceOf(RuntimeException.class, ex.getCause())` | Complex LHS preserved |
| `assertTrue("msg", o instanceof Y)` | `assertInstanceOf(Y.class, o, "msg")` | JUnit 4 message-first form |
| `assertTrue(o instanceof Y, "msg")` | `assertInstanceOf(Y.class, o, "msg")` | JUnit 5 message-last form |
| `Assertions.assertTrue(o instanceof Y)` | `Assertions.assertInstanceOf(Y.class, o)` | Qualifier preserved, no import added |
| `org.junit.jupiter.api.Assertions.assertTrue(o instanceof Y)` | `org.junit.jupiter.api.Assertions.assertInstanceOf(Y.class, o)` | Fully-qualified qualifier preserved |
| `assertTrue((o instanceof Y))` | `assertInstanceOf(Y.class, o)` | Outer parens stripped before classification |
| `assertTrue((!(o instanceof Y)))` | `assertFalse(o instanceof Y)` | Parens around negation, stripped by the negation rewrite |
| `assertTrue(\n  o instanceof Y\n);` (multi-line call) | `assertInstanceOf(Y.class, o);` | Collapses multi-line shape. Supports `(` and/or `;` on their own lines |
| `assertTrue("""text""", o instanceof Y)` (text-block message) | `assertInstanceOf(Y.class, o, """text""")` | Text block preserved verbatim |
| `assertFalse(!!(o instanceof Y))` (polarity FALSE via parity) | `assertFalse(o instanceof Y)` | Reported as redundant negations: the even chain keeps `assertFalse`, and JUnit has no `assertNotInstanceOf` |
| `assertTrue(!(x instanceof Y))`, `assertTrue(!!!(x instanceof Y))`, `assertTrue(!(x instanceof Y y))` (the call asserts the `instanceof` false) | `assertFalse(x instanceof Y)`, `assertFalse(x instanceof Y y)` | Negation rewrite: JUnit has no `assertNotInstanceOf`, so the `!` chain is what goes |
| `assertTrue(!flag)` | `assertFalse(flag)` | Negation rewrite. Adds `static <SameClass>.assertFalse` where `<SameClass>` matches the existing static-imported assertion class. No import added when a wildcard or explicit `assertFalse` import already covers the call |
| `assertFalse(!flag)` | `assertTrue(flag)` | Mirror polarity |
| `assertTrue(!list.isEmpty())` | `assertFalse(list.isEmpty())` | Method-call inner preserved |
| `assertTrue(!(a && b))` | `assertFalse(a && b)` | Inner outer parens stripped on rewrite |
| `assertTrue((!flag))` | `assertFalse(flag)` | Outer parens around the negation also stripped |
| `assertTrue(!flag, "msg")` / `assertTrue("msg", !flag)` | `assertFalse(flag, "msg")` / `assertFalse("msg", flag)` | JUnit 5 message-last and JUnit 4 message-first preserved |
| `assertTrue(!!!flag)` / `assertFalse(!!!flag)` (odd `!` chain of any length) | `assertFalse(flag)` / `assertTrue(flag)` | The whole chain is stripped in one fix, so the call reaches its final form in one pass |
| `assertTrue(!!flag)` / `assertFalse(!!!!flag)` (even `!` chain) | `assertTrue(flag)` / `assertFalse(flag)` | Reported as "Remove the redundant negations from the 'assertTrue' argument.". The method is kept, so nothing is imported, and the fix applies even under static imports of both frameworks or of a member the fixer does not know |
| `assertTrue(!!flag, "msg")` / `assertTrue("msg", !!!flag)` | `assertTrue(flag, "msg")` / `assertFalse("msg", flag)` | Chains in JUnit 5 message-last and JUnit 4 message-first calls |
| `assertTrue(!(!flag))`, `assertTrue(!(!(flag)))`, `assertTrue(!((!flag)))`, `assertTrue((!!flag))`, `assertFalse(!(!(!flag)))` | `assertTrue(flag)` | Grouping parentheses between, around and inside the links are stripped with the chain |
| `assertTrue(! ! flag)` | `assertTrue(flag)` | Whitespace between the links |
| `assertTrue(!(!a && b))` | `assertFalse(!a && b)` | The chain stops at the first operand that is not a `!` |
| `assertTrue(!!(a && b))`, `assertTrue(!!(ready ? a : b))` | `assertTrue(a && b)`, `assertTrue(ready ? a : b)` | The parentheses the last link wrapped go too |
| `assertTrue(!!list.isEmpty())`, `assertTrue(!!state.ready)`, `assertTrue(!!flags[0])` | `assertTrue(list.isEmpty())`, `assertTrue(state.ready)`, `assertTrue(flags[0])` | Method call, field access and array element operands |
| `assertTrue(!!(Boolean) o)`, `assertTrue(!!(list).isEmpty())` | `assertTrue((Boolean) o)`, `assertTrue((list).isEmpty())` | Parentheses that belong to the operand (a cast, a parenthesized receiver) are kept, for a single `!` as well |
| `assertTrue(! /* why */ !flag)`, `assertTrue(!(/* why */ !flag))`, `assertTrue(!(!(flag) /* why */))` | `assertTrue(flag); // why` | A comment on the stripped chain is relocated to the trailing comment |
| `assertTrue(/* a */ ! /* b */ !flag)` | `assertTrue(flag); // a b` | Several relocated comments merge into one |
| `assertTrue(\n  ! // why\n  !flag\n);` | `assertTrue(flag); // why` | A line comment between the links is relocated too |
| `assertTrue(!!(/* why */ flag))`, `assertTrue(!!(flag /* why */))` | `assertTrue(/* why */ flag)`, `assertTrue(flag /* why */)` | A comment beside the kept operand stays where it was written |
| `assertTrue(\n  !!flag\n);`, `assertTrue(\n  !\n  !flag\n);`, `assertTrue(\n  !!(\n    flag\n  )\n);` | `assertTrue(flag);` | The chain's layout does not matter, since the chain is structure the rewrite drops |
| `assertTrue(\n  !!list\n      .isEmpty()\n);` (operand spanning lines) | `assertTrue(list\n      .isEmpty());` | The operand is carried over verbatim, its own line break and indentation included |
| `assertTrue(!!(o instanceof Y y))` / `assertFalse(!!!(o instanceof Y y))` (polarity TRUE binding) | `assertTrue(o instanceof Y y)` | The instanceof rule keeps the binding; the negation rule strips the whole chain |
| `org.junit.Assert.assertTrue(!!(o instanceof Y))` / `org.junit.Assert.assertFalse(!!!(o instanceof Y))` | `org.junit.Assert.assertTrue(o instanceof Y)` | The JUnit 4 negation fallback strips the whole chain |
| `Assertions.assertTrue(!!flag)`, `org.junit.jupiter.api.Assertions.assertTrue(!!!flag)` | `Assertions.assertTrue(flag)`, `org.junit.jupiter.api.Assertions.assertFalse(flag)` | Qualified calls keep their qualifier |
| `Assertions.assertTrue(!!(a == b))` / `Assertions.assertTrue(!!!(a == b))` | `Assertions.assertTrue(a == b)` / `Assertions.assertFalse(a == b)` | The comparison is left for the comparison rule, which reports it and refuses it as below |
| `assertFalse(!(o instanceof Y y))` (polarity TRUE binding) | `assertTrue(o instanceof Y y)` | Instanceof rule keeps the binding (polarity TRUE); negation rule simplifies the `!` |
| `assertTrue(!(o instanceof Y))` under JUnit-4-only static imports | `assertFalse(o instanceof Y)` (negation fallback) | Instanceof rewrite blocked because JUnit 4 has no `assertInstanceOf`; falls back to the negation rewrite |
| `assertFalse(!(o instanceof Y))` under JUnit-4-only static imports | `assertTrue(o instanceof Y)` (negation fallback) | Mirror: same fallback applies for the assertFalse polarity |
| `Assert.assertTrue(!(o instanceof Y))` (qualified JUnit 4) | `Assert.assertFalse(o instanceof Y)` (negation fallback) | Qualifier `Assert` means `assertInstanceOf` doesn't exist on the call's class; falls back to negation, preserving the qualifier |
| `Assert.assertFalse(!(o instanceof Y))` (qualified JUnit 4) | `Assert.assertTrue(o instanceof Y)` (negation fallback) | Mirror: same fallback applies for the assertFalse polarity |
| `Assert. assertTrue(!(o instanceof Y))` (whitespace between dot and method) | `Assert.assertFalse(o instanceof Y)` (negation fallback) | Whitespace-tolerant qualified detection; the whitespace between the qualifier dot and the method is normalized away (`Qualifier. method` -> `Qualifier.method`) |
| `Assert\n.assertTrue(!(o instanceof Y))` (multi-line qualifier) | `Assert\n.assertFalse(o instanceof Y)` (negation fallback) | A receiver written on an earlier line is left where the author put it |
| `stmt(); assertTrue(o instanceof Y);` (leading code/comment shares the line) | `stmt();` then `assertInstanceOf(Y.class, o);` on its own line | A leading statement or comment sharing the assert's physical line is moved onto its own line above the rewritten assert, keeping the indentation |
| `assertTrue(x instanceof Y)` with `import static com.example.Assertions.assertEquals;` above `import static org.junit.jupiter.api.Assertions.assertTrue;` | `assertInstanceOf(Y.class, x)` + `import static org.junit.jupiter.api.Assertions.assertInstanceOf;` | The class the replacement is drawn from is matched by full name, so an assert-named class from another package never donates, wherever it sits in the import list |
| `assertTrue(!flag)` with `import static com.example.Assertions.*;` beside a real JUnit 5 import | `assertFalse(flag)` + `import static org.junit.jupiter.api.Assertions.assertFalse;` | A look-alike wildcard no longer reads as "already in scope" |
| `assertTrue(x instanceof Y)` / `assertTrue(!flag)` with `import static com.foo.Assert.*;` beside a real JUnit 5 import | `assertInstanceOf(Y.class, x)` / `assertFalse(flag)` | A look-alike `Assert` does not count as JUnit 4, so neither the instanceof suppression nor the both-frameworks ambiguity applies |
| `assertTrue(!flag)` with a look-alike `Assertions` beside `import static org.junit.Assert.assertTrue;` | `assertFalse(flag)` + `import static org.junit.Assert.assertFalse;` | Mirror for the JUnit 4 side |
| `assertTrue(!flag)` with `import static com.foo.Assert.assertNotNull;` beside a real JUnit import | `assertFalse(flag)` + the replacement drawn from the real holder | The exact-member spelling of a look-alike `Assert` behaves like its wildcard: it neither counts as JUnit 4 nor donates the replacement |
| `assertTrue(x instanceof Y)` with `import static com.example.Assertions.assertThrowsExactly;` beside a real JUnit 5 import | `assertInstanceOf(Y.class, x)` + `import static org.junit.jupiter.api.Assertions.assertInstanceOf;` | A look-alike import is skipped on its class before its member is considered, so an unknown member there does not stop the real import donating |
| `new org.junit.Assert().assertTrue(!flag)` (instance-expression receiver) | `new org.junit.Assert().assertFalse(flag)` | The receiver resolves to the holder's full name, so it is matched like any other qualified receiver; `new Helper()` and `helpers[0]` resolve to neither holder and stay untouched |
| `assertTrue(o instanceof Y); stmt();` (code shares the line after the assert) | `assertInstanceOf(Y.class, o);` then `stmt();` on its own line | The mirror of the row above. The trailing statement is excluded from the line-length budget, since moving it to the shared indent can only make it narrower than it already was |
| `if (flag) assertTrue(o instanceof Y);` (the assert IS a control-flow or lambda body) | `if (flag) assertInstanceOf(Y.class, o);` | Neither split applies: the text sharing the line is a header the assert belongs to, not a sibling statement, and hoisting it would leave the body at the header's own indent |
| `assertTrue(o/* c */instanceof Y)`, `assertTrue(o instanceof/*c*/Y)` | `assertInstanceOf(Y.class, o/* c */)`, `assertInstanceOf(/*c*/Y.class, o)` | A comment abutting the keyword stays with whichever side it was written on |
| `assertTrue(o instanceof Y) /* note */ ;` | `assertInstanceOf(Y.class, o); // note` | A comment the rewrite cannot leave in place is relocated to one trailing `//` comment, except as the next row says |
| `runLater(() -> assertTrue(/* why */ !flag)); /* tail` (text left on the line opens a block comment or text block) | `runLater(() -> assertFalse(flag)); /* tail` | The relocated comment is **dropped** rather than appended: an open block comment would swallow it, and a terminator inside it would close that comment early and turn the prose after it back into code. Only whitespace may follow a text block's opening delimiter, so appending there would not compile |
| `assertTrue(!flag // note\n);` (structural line comment in the args) | `assertFalse(flag); // note` | A `//` comment inside the argument list is relocated rather than refused; left in place it would comment out the rewritten `);` |
| `assertTrue(Map.<String, Integer>of() instanceof Map)` | `assertInstanceOf(Map.class, Map.<String, Integer>of())` | Explicit type arguments stay with the operand rather than splitting the arguments |
| `assertTrue(!(\n  o instanceof Y\n));` (multi-line negated argument) | `assertFalse(o instanceof Y);` | The `!` chain is structure the rewrite drops, so its layout does not matter |
| `assertTrue\n(o instanceof Y);` (name and `(` on separate lines) | `assertInstanceOf(Y.class, o);` | |
| `runLater(() -> assertTrue(o instanceof Y))` (lambda body) | `runLater(() -> assertInstanceOf(Y.class, o))` | An assertion that is an expression rather than a statement has no `;`, and none is emitted |

## Not supported

| Pattern | Skip reason | Why |
| --- | --- | --- |
| `assertTrue(a == b)`, `assertTrue(a > b)`, ... | `cannot rewrite the assertion: a comparison needs the operand types to rewrite` | The operand types decide whether the rewrite is even equivalent; see the comparison section below |
| `assertTrue(o instanceof List<X>)` | `cannot rewrite the assertion: the instanceof type is generic` | Generics can't appear in a `.class` literal |
| `assertTrue(o instanceof @A Y)` | `cannot rewrite the assertion: the instanceof type is annotated` | The annotation has no place on the `.class` literal |
| `assertTrue(o instanceof Pt(int x, int y))` (record pattern) | `cannot rewrite the assertion: record pattern with bindings` | The check's binding gate does not see a record pattern's bindings, so the check fires; dropping the pattern would drop bindings the code may still use |
| `assertTrue(o instanceof Y, "msg", "extra")`, `assertTrue(!!flag, "msg", "extra")` (3+ args, in a class whose supertype the classpath cannot load) | `cannot rewrite the assertion: it has more arguments than a condition and a message` | Beyond the JUnit 4/5 1- and 2-arg shapes, so no replacement overload is known to exist. Such a call compiles only when it binds to a method the unloadable supertype declares, which the check cannot see |
| Two violations reported at one position (`Assertions.assertTrue(!flag, a == b)` or `Assertions.assertTrue(!!flag, a == b)` on a user-defined holder) | `cannot rewrite the assertion: more than one assertion violation at this position` | The fixer cannot tell which of the two violations it is fixing |
| Unqualified negation call with an odd `!` chain, static import of both `Assert` and `Assertions` | `cannot rewrite the assertion: both JUnit 4 and JUnit 5 assertions are statically imported` | Swap would change which framework resolves the unqualified call, and there is no telling which import to add. An even chain keeps the method and is fixed |
| Unqualified call whose only JUnit static import names a member the fixer does not know (`import static …Assertions.assertThrowsExactly;`, in a class whose supertype the classpath cannot load) | `cannot rewrite the assertion: no static import says which class the replacement comes from` | The check's gate is the class, the fix's is the member, so no import resolves the class to draw the replacement from. Emitting the rewrite would call a method nothing imports. An even `!` chain keeps the method and is fixed |
| `assertTrue(! /* NOSONAR */ !flag)`, `assertTrue(!flag); /* why */ // NOSONAR`, a multi-line call the rewrite folds onto one line (`assertTrue(` / `o instanceof String` / `); // NOSONAR`) | `cannot fix: a comment the fix moves is a tool directive or holds an escaped line break, which merging it into one line comment would change` | Merged into the trailing comment, the directive would act on other code, or share one comment with another. A folded call would put the code of its earlier lines beside the directive too. A directive alone at the end of a one-line call is kept: `assertTrue(!flag); // NOSONAR` -> `assertFalse(flag); // NOSONAR`. So is one ending a multi-line call whose last line the rewrite keeps as written, as a text block message's does: `assertTrue(o instanceof String, """` / `should be a string"""); // CHECKSTYLE:OFF` -> `assertInstanceOf(String.class, o, """` / `should be a string"""); // CHECKSTYLE:OFF` |
| A call whose source span does not resolve against the buffer | `cannot rewrite the assertion: its call span does not resolve` | A span the rewrite cannot slice, e.g. after an earlier fix in the same pass moved the text |
| A buffer that does not parse as a compilation unit | `cannot fix: the file does not parse` | The check never reports inside a file that does not parse, so a position there is reached only from a direct call or after an earlier fix in the same pass broke the buffer |
| A reported position no assertion starts at any more | `cannot fix: nothing the check recognizes sits at the reported position` | An earlier fix in the same pass moved or rewrote the text, so nothing there is an assertion, or none the check's rules recognize |

### Also rewritten

A source-level Unicode escape outside a literal
(`assertTrue(o instanceof String /* \uXXXX */)`) is rewritten.

### Not fixable, but not refused either

| Pattern | Reason |
| --- | --- |
| `assertTrue(o instanceof Y y)` (pattern binding, polarity TRUE) | The check does not report it: the binding is reachable at runtime, so stripping it would silently drop a referenced variable |
| `assertFalse(!(o instanceof Y y))` (instanceof side only) | Same: effective polarity TRUE keeps the binding. The negation rule still fires and simplifies the `!` |
| Unqualified instanceof call outside a class inheriting a JUnit holder, with no static import of `Assertions`, or static imports of both `Assert` and `Assertions` | The check does not report it: the rewrite to unqualified `assertInstanceOf` would resolve through JUnit 4 or not at all |
| Unqualified negation call, no static import of `Assert` or `Assertions` | The check does not report it: nothing proves the call is a JUnit assertion |

## Not flagged by check (correct behavior, not a limitation)

| Pattern | Reason |
| --- | --- |
| `Assert.assertTrue(o instanceof Y)` (qualifier `Assert`) | JUnit 4 has no `assertInstanceOf`, so the instanceof rule is suppressed (negation rule fires only when there's a top-level `!`) |
| Unqualified `assertTrue(o instanceof Y)` under JUnit 4 static only | Same: instanceof rule resolves through JUnit 4 |
| Chained-receiver `helper().assertTrue(o instanceof Y)` | Receiver's runtime type is unknown; suppress conservatively |
| `helper.assertTrue(!(o instanceof Y))` (qualifier not `Assert`/`Assertions`) | No evidence the receiver has `assertFalse`; skipping avoids breaking the build |
| `helper.assertTrue(!flag)` (qualifier not `Assert`/`Assertions`) | Same: no evidence the receiver has `assertFalse` |
| `helper.assertTrue(a == b)` (qualifier not `Assert`/`Assertions`) | Same: no evidence the receiver has `assertEquals`/`assertNotEquals` |
| `(helper).assertTrue(...)` / `getHelper().assertTrue(...)` (chained receiver) | Receiver can't be resolved to a known class; same gate as `helper.` above |
| Unqualified `assertTrue(!flag)` / `assertTrue(a == b)` with no JUnit static import | No JUnit `Assert`/`Assertions` in scope; the rewrite has no class to add an import for |
| `assertTrue(o instanceof Y y && y.length() > 0)` (pattern binding inside compound) | Top-level is `&&`, not a comparison/instanceof/negation |
| `assertTrue(a > 0 && b > 0)` (compound boolean) | Top-level is `&&`/`\|\|`, not a comparison/instanceof/negation |
| `assertTrue(!!a && b)` (negation chain inside a compound) | Same: the `!` chain is not the top-level operand |
| `helper.assertTrue(!!flag)`, or an unqualified `assertTrue(!!flag)` with no JUnit static import | Same receiver gate as a single `!`: nothing proves the call is a JUnit assertion |
| `assertTrue(flag)` (plain identifier, no `!`) | Already specific: no simpler form |
| `assertFalse(x instanceof Y)`, `assertFalse((x instanceof Y))`, `assertFalse(x instanceof Y y)`, `Assertions.assertFalse(x instanceof Y)` | JUnit has no `assertNotInstanceOf`, and with no `!` there is no negation to drop |
| Unqualified call whose only static import is of an assert-named class from another package (`com.example.Assertions`, `com.foo.Assert`, exact or wildcard) | Nothing proves the call is a JUnit assertion: the import's class is neither `org.junit.Assert` nor `org.junit.jupiter.api.Assertions` |
| Unqualified call under a static import that names no package (`import static Assertions.assertTrue;`) | Same: a class with no package is not either holder |
| A bare `Assertions` or `Assert` receiver when the file itself declares that name, as a class, a local class, an interface, an enum, a record, an annotation, a type parameter or a variable (`private static class Assertions { ... }` then `Assertions.assertTrue(a == b)`) | The declaration in the file shadows or obscures JUnit's class (JLS 6.4.1, 6.4.2), and its `assertTrue` need not have an `assertEquals` beside it. A holder from outside the file, such as a member type a classpath supertype passes down, is still trusted by its name |
| `com.example.Assertions.assertTrue(o instanceof Y)` (qualified with a look-alike's package) | The receiver names its package, so it is matched in full and resolves to neither holder |
| Unqualified `assertTrue(o instanceof Y)` / `assertTrue(!flag)` inside a class, inner class or anonymous class body that declares a method named `assertTrue` (`void assertTrue(boolean condition) { }`), whatever its parameters, or inherits one from a same-file or classpath supertype, an interface default method or a class's static method included (`class T extends Helper`) | The call binds to that method, not to the static import (JLS 6.4.1, 15.12.1). The same holds for `assertFalse`. A method of that name in a sibling or nested class that does not enclose the call, a field named `assertTrue`, or a qualified `Assertions.assertTrue(...)` does not stop the report, and neither does a classpath supertype declaring neither name. Nor does an interface's static `assertTrue`, which no implementor inherits (JLS 8.4.8), or the `assertTrue` JUnit's own `Assertions` or `Assert` passes down (`class T extends Assertions`), whatever the file imports, since the call then binds to the JUnit assertion itself. A class between the holder and the call that declares its own `assertTrue` does stop it. A supertype the classpath cannot load is taken to declare neither, so the call is still reported there |
| Unqualified `assertTrue(o instanceof Y)` / `assertTrue(!flag)` / `assertTrue(a == b)` inside a type that declares or inherits a method named as the replacement (`assertInstanceOf`, `assertFalse`, `assertEquals`, `assertNotEquals`) | The rewritten unqualified call would bind to that method instead of JUnit's. An even `!` chain keeps `assertTrue`, so a declared `assertFalse` does not stop `assertTrue(!!flag)` -> `assertTrue(flag)`; a replacement-named method in a sibling class, an interface's static one, the one JUnit's own holder passes down to a class whose call binds to that holder, or a qualified `Assertions.assertTrue(...)`, does not stop the report either. A class between the holder and the call that declares the replacement (`static void assertFalse(boolean condition)`) does |

## Comparison form (not fixable)

`assertTrue(a == b)`, `assertTrue(a > b)`, etc. The exact expected value depends on domain
knowledge (`assertEquals` needs the expected literal; `assertTrue(a > b)` could mean any of
`assertEquals(b + 1, a)`, `assertEquals(specificValue, a)`, etc.). The check fires under any
framework (JUnit 4 also has `assertEquals`/`assertSame`/etc.) but no auto-fix is provided.

`assertTrue(Double.NaN == x)` fails
while `assertEquals(Double.NaN, x)` passes, and `assertTrue(0.0d == -0.0d)` passes while
`assertEquals(0.0d, -0.0d)` fails, so `==`/`!=` cannot be rewritten without type information;
`>`/`>=`/`<`/`<=` have no JUnit counterpart at all, so their report asks for `assertEquals` against an
exact expected value rather than naming a direct replacement.

Comparison form fires under every receiver shape the check accepts: unqualified (with a
`Assert`/`Assertions` static import in scope, or inherited from either), qualified `Assert.<call>`, qualified
`Assertions.<call>`, and fully-qualified `org.junit.[jupiter.api.]<class>.<call>`. The
qualified shapes are not framework-gated, because both `Assert` and `Assertions` have
`assertEquals`/`assertNotEquals`.

Part of [auto-fix coverage](../auto-fix-coverage.md).