# JitInefficiencyCheck auto-fix coverage

The fixer rewrites the simpler patterns; structural cases (loop-bound and others) are recognized
but not auto-fixed; the reason is shown in the Not supported table below.

A rewrite that replaces only a sub-span leaves everything around it, including a line break,
exactly as written.

## Supported (auto-fixable)

| Pattern | Replacement | Auto-fix |
| --- | --- | --- |
| `"" + x` / `x + ""` | `String.valueOf(x)` | Yes |
| `"" + a + b` (the check reports the inner `+`) | `String.valueOf(a) + b` | Yes |
| `a + b + ""` (the check reports the outer `+`) | `String.valueOf(a + b)` | Yes |
| `"" + expr` with a `//` line comment after the expression on that line | `String.valueOf(expr) // comment`, the comment left where it was written | Yes |
| `"" +/*c*/x` (a block comment abutting the `+`) | `String.valueOf(/*c*/x)`: the operand's text is copied verbatim, so the comment rides along | Yes |
| `arr[i].name + ""` / `get().name + ""` (a dotted field access on a call or index result) | `String.valueOf(arr[i].name)` | Yes |
| `"" + (a + b)` (parenthesized operand) | `String.valueOf((a + b))`, parens kept | Yes |
| `"" + t` for a type parameter, `"" + w()` for a call into a class the classpath does not carry, `"" + (flag ? chars : name)` for a ternary whose branches disagree, `"" + new char[]{'h'}`, `"" + rows.get(0)` for a `List<char[]>`, `"" + switch (k) {...}`, `"" + Outer.this.pick()`, `"" + this.pick()` where `pick` comes from a supertype the file does not declare | (rewritten: no type resolves, and the gate fails open by design. Each of these is a genuine `char[]` the rewrite renders differently, so this is the residual of the rule above, not a claim that they are safe) | Yes |
| `"" + (char[][]) o`, `"" + (String[]) o`, `"" + grid[0][0]`, `"" + strs[0]`, `"" + (char) c` | (rewritten: `valueOf` has no overload for any of these, so both forms reach `valueOf(Object)` or the matching scalar overload and render identically) | Yes |
| `new String("literal")` | `"literal"` | Yes |
| `new String(stringVar)` (a `String` name, a `var` copy of one included) | `stringVar` | Yes |
| `new String(/* comment */ arg)` (a comment inside the constructor argument) | `/* comment */ arg`: the argument's text between the parens is copied verbatim | Yes |
| `new java.lang.String("literal")` (fully qualified) | `"literal"` | Yes |
| `new StringBuffer(...)` (local declared with `var`) | `new StringBuilder(...)`. A local whose type is spelled out (`StringBuffer sb = new StringBuffer();`) is skipped, since only the class name inside the `new` is replaced and the declaration would no longer match | Yes |
| `new java.lang.StringBuffer(...)` (fully qualified) | `new StringBuilder(...)` | Yes |
| `new Boolean(true)` / `new Boolean(false)` | `Boolean.TRUE` / `Boolean.FALSE` | Yes |
| `new Boolean(expr)` (non-literal) | `Boolean.valueOf(expr)` | Yes |
| `new Integer/Long/Double/Short/Byte/Character(x)` (also handles `new java.lang.T(x)` FQN form) | `T.valueOf(x)` | Yes |
| `new Integer (42)` (whitespace between the type and its `(`) | `Integer.valueOf(42)` | Yes |
| `new Float(1.5f)` / `new Float(1)` / `new Float("1.5")` | `Float.valueOf(...)` | Yes |
| `.toArray(new T[c.size()])` where `c` is the collection the call is made on | `.toArray(new T[0])`: only the size expression is replaced, so the element type, its annotations and the spacing around the brackets all survive, and the size may sit on its own line | Yes |
| `sb.append(a + b + ...)` where the innermost pair is already a String concatenation | `sb.append(a).append(b).append(...)` | Yes |
| `sb.append('a' + "x")`, `sb.append(-1 + "x")`, `sb.append(.5 + "x")` (numeric or char first operand, String second) | `sb.append('a').append("x")`: `StringBuilder.append` renders a number and a char the way the concatenation does, so the split preserves the value | Yes |
| `sb.append(a + b)` (both operands `String`-typed, no literal anywhere) | `sb.append(a).append(b)` | Yes |
| `sb.append("a" + ++i)` (unary or increment operand) | `sb.append("a").append(++i)`: the operand is appended whole, so it is still evaluated once | Yes |
| `sb.append(x).append("y" + z)` (chained receiver) | `sb.append(x).append("y").append(z)` | Yes |
| `((StringBuilder) o).append("a" + b)` or `(sb).append("a" + b)` or `sb . append("a" + b)` | `((StringBuilder) o).append("a").append(b)`: the receiver is kept whatever shape it has | Yes |
| String `+=` / `s = s + ...` inside a loop | multi-line `StringBuilder` rewrite (see the string-concat-in-loop detail below, which also lists the bail shapes) | Yes |
| The same patterns where the same-named class is nested in a sibling class that does not enclose the use (`static class Other { static class StringBuilder {} }` beside `Holder`), the nested class has another name (`Sink`, `Text`, `Regex`), a local class of that name is declared after the use (JLS 6.3), the class extends an inner class of a generic class whose `Inner` declares only another name (`Text`, `Regex`), or a record's member type has another name (`record R(StringBuilder out) { static class Text {} }`) | Reported and handled exactly as without it (`out.append(a).append(b)`, `String.valueOf(x)`, `"x"`; `.matches` in a loop, `Pattern.compile` and the boxed accumulator stay manual) | Yes, where the base pattern is fixed |
| The same patterns inside a class whose supertype nothing resolves (`extends Base` with `import com.nonexistent.Base`), in a class nested in one, in an anonymous class inside one or an anonymous class of an unresolved type, or in a class whose same-file supertype declares no such member | Reported and handled exactly as without it: an unresolved supertype is not taken to declare a member type named like a JDK class | Yes, where the base pattern is fixed |
| A variable receiver whose type is written where the name means the JDK type, read where a class of that name shadows it: an outer `StringBuilder sb` field read as `sb` or `Outer.this.sb` from an inner class declaring `class StringBuilder`, `this.sb` after a local `class StringBuilder` (beside an `Object sb` parameter), `super.sb` in a subclass nesting `StringBuilder`, `holder.sb` read in a class nesting `StringBuilder` while `Holder` does not, a `String text` outer field read in an inner class declaring `class String` (`text.matches` in a loop, `out.append(text + 1)`), and a `String[] parts` parameter whose element is concatenated in a loop inside a block declaring a local `class String` | Reported and handled as without the shadowing class (`Outer.this.sb.append(a).append(b)`, `super.sb.append(a).append(b)`; `parts[0] = parts[0] + "x"` becomes the `StringBuilder` rewrite, writing `sb.toString()` back to `parts[0]`; `.matches` in a loop stays manual), since the variable's type is judged where it is declared | Yes, where the base pattern is fixed |
| `"" + Character.toChars(65)` where `Character` is a field a single static import brings in (`import static com.example.Statics.Character;`, whose `toChars` returns `Object`) | `String.valueOf(Character.toChars(65))`: the field obscures the type (JLS 6.4.2), so the operand is not the JDK's `char[]`. Without that import the operand is `char[]` and the rewrite is skipped (see the `char[]` row under Not supported) | Yes |

## Not supported

| Pattern | Reason |
| --- | --- |
| `"" + null` | Skipped: `"" + null` is the text `null`, while `String.valueOf(null)` binds to `valueOf(char[])` and throws a `NullPointerException` |
| any operand whose type resolves to `char[]` | Skipped: `"" + chars` is the array's `toString()` (`[C@1b6d`), while `String.valueOf(char[])` returns its contents. The shapes that resolve are a name, a field, a dotted chain, a cast, an array access, a ternary whose branches agree, a varargs parameter or record component, a `var` taking its type from its initializer, an `instanceof` pattern variable, a record component read either by its accessor or by its simple name inside the record, and a call's return. A field or a method inherited from a same-file supertype resolves at any depth, through `extends` and `implements` alike, in the bare and `this.`-qualified spellings; an owner written qualified, as `Outer.Inner`, resolves too. A field additionally resolves through the `Outer.this` and named-type qualifiers, but a method does not (see the fail-open row under Supported) |
| `("") + value` (the empty literal in grouping parens) | Skipped: the rewrite would emit `String.valueOf((""))` and delete `value` |
| `new Float(1.5)` / `new Float(1.5d)` / `new Float(someDouble)` / `new Float(someFloat)` | Skipped: `Float` is the one boxed type whose factory is narrower than its constructor. `new Float(double)` exists and `Float.valueOf(double)` does not, so the rewrite would not compile. The literal's suffix decides it; an identifier is refused rather than resolved, which also turns away the `float` variable that would have been safe |
| `new <pkg>.T(x)`, `new <pkg>.String(x)`, `new <pkg>.StringBuffer()` where `<pkg>` is not `java.lang` | Skipped: the check names a class by its simple name, so a user-defined `Foreign.Integer` is reported too, and rewriting it would swap in a different class |
| `.toArray(new T[5])` / `new T[0x0F]` (`F` is a hex digit, so the size is 15) / `new T[n]` / `new T[this.n]` / `new T[arr.length]` / `new T[other.size()]` | Skipped: `Collection.toArray(T[] a)` hands back `a` itself whenever `a.length >= size`, padding the tail with nulls. Measured on a three-element list, `toArray(new String[16])` has length 16 with `[3] == null` while `toArray(new String[0])` has length 3, so any size not provably the collection's own count can change what the call returns. The check still reports these: the performance advice holds, and whether the padding is load-bearing is the developer's to know |
| `.toArray(new T[next()])` / `new T[n++]` / `new T[n + 1]` / `new T[(int) d]` / `new T[c ? n : 1]` / `new T[-1]` | Skipped by the same rule: none of these is the collection's count, and several would additionally drop a side effect or turn a `NegativeArraySizeException` into silent success |
| `sb.append(1 + 2 + "x")` or `sb.append('a' + 'b' + "x")` (the innermost pair is arithmetic) | Skipped: `1 + 2` is `3` before anything is appended, so the split would write `12x` where the concatenation writes `3x` |
| `sb.append(prefix + chars)` where an operand's type resolves to `char[]`, or is a bare `null` | Skipped: each operand is appended on its own, and `append(char[])` writes the characters where the concatenation writes the array's `toString()`; a bare `null` cannot pick an overload at all. The same two divergences the `String.valueOf` rewrite refuses, resolved through the same shapes |
| `"" + pick()` or `"" + this.pick()` inside an anonymous class body or an enum constant body that declares its own `pick()` | Skipped: the frame is the class body, so a method that body declares hides the same-named one on the class around it, exactly as a field does. A body declaring no such method continues outward, and `"" + pick()` there reads the enclosing class's |
| `"" + super.pick()` inside an enum constant body, where the enum declares `char[] pick()` | Skipped: a constant's body subclasses the enum, so `super.` names the enum's own method |
| `sb.append(sb.length() + "x")` or `sb.append("a" + sb.length() + "b")` (an operand reads the receiver) | Skipped: the chain writes each operand into the receiver before evaluating the next, so the read would observe a half-built value |
| `this.sb.append(x + this.sb.length())` (the same field reached through `this` on both sides) | Skipped: `this.f` and `super.f` are compared by the field they name, not by their spelling, so a `this.` stripped from one side earlier in the same pass does not hide the read |
| any of the six single-line rewrites whose own span crosses a line break (`new Integer(\n\t42)`, `"" + foo\n\t\t.trim()`, `sb.append("a"\n\t\t+ x)`) | Skipped: joining the lines would move code the fixer was not asked to touch. Note this is the span the rewrite replaces, not the construct: a wrapped `toArray` call and a `"" + foo\n + bar` chain both still fix, because the part being replaced is on one line |
| a violation whose position no longer resolves, because an earlier fix in the same pass left the buffer unparseable | `cannot fix: the file does not parse` |
| String `+=` / `s = s + ...` inside a loop, in one of the bail shapes listed under the string-concat-in-loop detail below | `cannot rewrite the string concatenation in a loop: this shape is not supported` |
| A loop that may append nothing, with a field or array-element accumulator (`for (var x : list) this.f = this.f + x;`, `for (var x : list) arr[0] = arr[0] + x;`) or a local one whose initializer may be null (`String s = compute(); for (...) s = s + x;`, `String s = otherVar;`, `String names = list.get(0);`) | `cannot rewrite the string concatenation in a loop: it may never run, but the rewrite reads the target up front, which can throw or turn null into "null"`. The builder is seeded from the accumulator above the loop and a field or array element is written back below it, so a loop that runs zero times still reads a null array or receiver, and a null seed comes back as the text `null`. It is rewritten when the concatenation is the first statement of a `do` body (`do {` / `this.f = this.f + "x";` / `log();` / `} while (more());`, not after another statement), when the statement right before the loop stores a value that cannot be null into the same target (`obj.f = ""; for (...) obj.f = obj.f + x;`, not with a statement between, not a value that may be null like `this.f = compute();`, and not one spelled differently from the loop's target like `f = "";` before `this.f = this.f + x;`), or for a local whose initializer is a string literal, a text block, a concatenation, a `new`, or a conditional of those (`String s = open ? "<" + tag : tag + ">";`) |
| `.matches(...)` / `.replaceAll(...)` in loop, and `.split(...)` in loop with any regex the fast-path row under Not flagged does not cover (a constant, a parenthesized or concatenated literal, a text block, `""`, `"\\d"`, `"ab"`), on a string literal or on a variable that is a `String` or whose type is not proven | Manual: hoist `Pattern.compile` |
| `Map.keySet()` for-each + `map.get(key)` body | Manual: iterate `.entrySet()` |
| `Enum.values()` in loop | Manual: cache to static final |
| Double-brace initialization | Manual: use `List.of(...)`/constructor |
| `Pattern.compile / DateTimeFormatter.ofPattern / new SimpleDateFormat / DecimalFormat` with constant arg in method body | Manual: hoist to static final |
| Boxed numeric accumulator modified in loop | Manual: change type to primitive |
| Explicit iterator `while (it.hasNext())` | Manual: convert to enhanced `for` |
| The non-shadowing, unresolved-supertype and declared-where-JDK shapes from the three "handled as without it" rows under Supported, on a pattern that is manual (`.matches` in a loop, `Pattern.compile`, the boxed accumulator) | Reported and left manual, as the base pattern is |

## Not flagged by check (correct behavior, not a limitation)

| Pattern | Reason |
| --- | --- |
| `"" + expr` with an unterminated `/*` block comment opening on that line | Nothing after the opener parses |
| `.toArray(new T[0x0])` (any int zero spelling) | The size is already zero |
| `.toArray(new T[a][b])` (multi-dimensional) | Only a one-dimensional array is reported |
| `buf().append("a" + b)` or `this.out.append("a" + b)` where the receiver's type is not `StringBuilder`/`StringBuffer` | The receiver gate is affirmative. It resolves a name (a `var` copy of a builder included), a dotted chain, `super.f`, `Outer.this.f`, a cast, a `new` of either builder and a chained `append`, and refuses anything it cannot prove is a builder |
| `super.sb.append(a + b)` where the subclass declares its own `sb` of a different type | `super.f` is resolved on the supertype rather than here, because a field the subclass redeclares shadows the one `super.` actually reads |
| `this.sb.append(a + b)` inside an anonymous class body that declares its own `sb` | `this` names that body, not the class around it, so the field is read off the nearest enclosing body. An enum constant's body does read the enum's fields, since it subclasses the enum. An anonymous body that declares no such field reads it off the type its `new` names, which is what it actually extends, rather than off the class it sits in |
| `.split(...)` / `.split(..., limit)` in loop whose regex is a string literal that both the JDK and Android split on without compiling a `Pattern`: one char other than `.$\|()[]{}^?*+\` and not a lone surrogate (`","`, `"\t"`), or a backslash before one of `\?*+[](){}^$.\|` (`"\\."`) | No `Pattern` is compiled. `"]"`, `"}"` and `"\\,"` take the fast path on the JDK only, so they are still reported |
| `.matches(...)` / `.replaceAll(...)` / `.split(...)` in loop on an enum constant (`plain.matches("a+")` inside `enum Mode`, which declares its own `matches`) | The constant's type is its enum (JLS 8.9.1), not `String` |
| Any of the patterns above where the JDK type's simple name binds to a class nested in the enclosing class: a nested `StringBuilder` (`out.append(a + b)` on a `StringBuilder out` parameter, on a `var` local initialized by `new StringBuilder()`, on a `StringBuilder out` field, on a cast `((StringBuilder) o)`, or on `new StringBuilder().append(a + b)`), a nested `Integer` (`new Integer(42)`, or a boxed accumulator `total = total.next()` in a loop), a nested `String` (`"" + x`, `new String("x")`, `text.matches("a+")` in a loop on a `String text` parameter), a nested `StringBuffer` (`new StringBuffer()`), a nested `Pattern` or `DateTimeFormatter` (`Pattern.compile("a+")`, `DateTimeFormatter.ofPattern(...)`), a nested `SimpleDateFormat`, or a nested `HashMap` (double-brace initialization) | The simple name binds to the nested class, not to the JDK type (JLS 6.4.1) |
| The same patterns where the name binds to a local class declared earlier in the same method (`class Pattern {}` before `Pattern.compile`, a local `Integer` before the accumulator loop), or to a member type the class inherits: from a same-file supertype, including one an enclosing class extends (`"" + x` in `Sub.Middle.Leaf` where `Sub extends Base` and `Base` declares `String`), from a classpath supertype (`extends com.example.Members.PatternHolder`, whose `PatternHolder` declares `Pattern`), or from an inner class of a generic class however the supertype is written (`Sub extends Outer<Object>.Inner` whose `Inner` declares `String` or `Pattern`: `"" + x`, `Pattern.compile("a+")`) | The local or inherited class takes the name (JLS 6.3, 8.5) |
| `"" + x` in a class whose classpath supertype inherits two different member types named `String` (`extends com.example.AmbiguousBase`) | The name is ambiguous there (JLS 8.5), so `String.valueOf(x)` would not compile |
| A variable receiver whose type is written where the name means the nested class, read where it does not: a `StringBuilder sb` field of a holder class nesting `StringBuilder`, read as `holder.sb`; a `StringBuilder sb` field of a same-file supertype typed beside its outer class's nested `StringBuilder`, read from a subclass as `sb`, `this.sb` (beside an `Object sb` parameter) or `super.sb`; a field typed beside a nested `StringBuilder` read as `Outer.this.sb` from an inner class; an inherited `String text` typed the same way, read in a `.matches` loop | A variable's type is judged where it is declared, not where it is read |
| A record component typed by a member type of its record named like the JDK type (`record R(StringBuilder out) { static class StringBuilder {...} }`, `out.append(a + b)` or `this.out.append(a + b)` beside an `Object out` parameter; `record R(String text)` with a nested `String`, `text.matches("a+")` in a loop) | A record's member types are in scope in its header (JLS 6.3), so the component's type is that member |
| `new java.lang.Integer(42)` / `new java.lang.Boolean(true)` / `new java.lang.String("x")` / `new java.lang.StringBuffer()` (fully qualified) beside a nested or local class of the same simple name, including a `String` an inner class declares around `new java.lang.String(text)` | Every rewrite of a `java.lang` constructor is quiet where a type in scope takes its simple name: a replacement naming it bare (`Integer.valueOf(42)`, `Boolean.TRUE`) would bind to that class (JLS 6.4.1) |
| A boxed field of a local or anonymous class (`new Object() { Integer total = 0; }`, `class Local { Integer total = 0; }`, `Integer count = 0, total = 0;`), or a boxed for-each variable (`for (Integer total : values)`), beside a `total += i` loop in the method | Only a local declared in a block is an accumulator candidate. The loop scan matches by name across the whole method, so it would pair the field with an unrelated local of the same name |
| `"" + value` where `String` is a classpath member type a single static import brings in (`import static com.example.Members.StringHolder.String;`) | `String.valueOf` there would bind to the member type rather than `java.lang.String`, JLS 6.4.1 |
| A regex method call in a loop whose arguments fit no `String` overload: `tokenizer.split(',')`, `tokenizer.split()`, `tokenizer.split(",", 2, 3)`, `matches` without exactly one argument, `replaceAll` without exactly two | `String` declares `matches(regex)`, `replaceAll(regex, replacement)` and `split(regex)` / `split(regex, limit)`, none taking a `char`, so the receiver is not a `String` |
| A regex method call in a loop on a variable whose type is proven not to be `String`: `pattern.split(row)` or `matcher.matches(path)` on a written type, on a `var` from `Pattern.compile(regex)`, `getPathMatcher(...)`, a same-file factory, a cast, an array element or a ternary, on a copy of one, on a for-each variable over `List<Pattern>` or `Pattern[]`, on a `Consumer<Pattern>` lambda's parameter, or on a record pattern's component. A `var` from `Pattern.compile(regex)` counts in a class whose supertype cannot be loaded too, and so does one from an imported `Pattern` that cannot be loaded itself. A field a JDK or library supertype passes down is read ahead of an outer variable of its name (JLS 6.4.1), so inside `new StreamTokenizer(reader) {...}` the name `sval` is that class's `String` field and is reported | The method called is not one of `String`'s, and compiles no regex on each call |
| `Pattern.compile("a+")` where `Pattern` is a variable (`Object m(Compiler Pattern)`) | The variable takes the name ahead of the class (JLS 6.4.2) |
| `new Gson()` / `new ObjectMapper()` | The detector requires a constructor whose first argument is a string literal, and neither library offers one, so these two set members only fire for a same-named user class taking a literal |

Known limitation: a class named `String` that this file's package declares in another file shadows
`java.lang.String` (JLS 6.4.1), and the check reads one file at a time, so it never sees that class.
`new String(...)` and a `String`-typed operand are still read as `java.lang.String` there. Likewise a
supertype declared in another file of the same package, which the classpath does not carry, is read as
declaring no member types, so a nested `String` (or `StringBuilder`, `Pattern`, ...) it passes down
does not stop the report, and the rewrite can name the wrong class. A class of the package named like
any other JDK class is read as that JDK class too: `var info = process.info();` on a same-package
`Process` whose `info()` returns a `String` takes the type of `java.lang.Process.info()`, so
`info.matches(regex)` in a loop is not reported (a false negative).

Known limitation: a regex method call in a loop on a variable whose type is not proven is reported
even when it is no `String`: the parameter of `patterns.forEach(pattern -> {...})`, a `var` from
`Objects.requireNonNull(pattern)` or from a class the classpath lacks (other than a `Pattern` with a
`compile` factory), and one from a static factory other than `Pattern.compile` in a class whose
supertype cannot be loaded (`var matcher = FileSystems.getDefault().getPathMatcher(glob);`). So is a
`var` typed by a type variable, whatever its bound (`for (var matcher : matchers)` over a `List<T>`
with `<T extends PathMatcher>`), since the bound may be `String`.

## String-concat-in-loop fixer detail

The multi-line `StringBuilder` rewrite handles all of the following shapes
beyond the canonical `String s = ""; for (...) s += x; return s;`. Output
uses `final var <name> = sb.toString();` (or `<this.f|obj.f> = sb.toString();`
for field LHS) to satisfy `PreferVarCheck` and `FinalLocalVariableCheck`.

The builder is named `sb`, or when that is used, `stringBuilder`, then `sb2`, `sb3`, ... (the first
unused name). A name counts as used when it appears as a whole token anywhere in the file's code,
even in a scope that could not actually collide; occurrences inside strings, char literals, text
blocks, and comments do not count. Two rewritten loops in one method get distinct names, the lower
loop taking the shorter one.

| Pattern | Replacement | Auto-fix |
| --- | --- | --- |
| Canonical `String s = ""; for (...) s += x;` | `final var sb = new StringBuilder(); ...` | Yes |
| Operand containing bracketed arithmetic (`s = s + data[i + 1]`, `sb.append("row " + data[i + 1])`) | the operand is kept whole; an inner `+` is not read as a separator | Yes |
| `String s = "prefix"; ...` (a non-empty initializer that cannot be null: a string literal, a text block, a concatenation, a `new`, or a conditional of those, such as `open ? "<" + tag : tag + ">"`; any initializer when the loop is a `do` whose body starts with the concatenation) | `sb.append(<initExpr>);` after SB construction | Yes |
| Decl with unrelated stmts between decl and loop top (no `s` use) | middle lines pass through unchanged | Yes |
| `for (...) if (cond) s = s + x;` (single-if loop body) | `if (cond) sb.append(x);` | Yes |
| Multi-stmt loop body with the assignment buried (possibly nested if) | sibling stmts pass through; only assign rewrites | Yes |
| Reverse `s = x + s` / mid `s = a + s + b` | `sb.insert(0, ...)` / `sb.insert(0, a).append(b)` | Yes |
| `s += "a" + buf` or `s = a + buf + s` where an operand is `char[]` | `sb.append("a" + buf)` / `sb.insert(0, a + buf)`: a `+=` right-hand side is spliced whole and several prepends are joined into one `insert`, so the argument is a `String` however the parts render. Only an operand emitted on its own is at risk | Yes |
| `this.<field>` LHS, when the statement right before the loop stores a value that cannot be null into it (`this.f = "";`) or the loop is a `do` whose body starts with the concatenation | seeded `sb.append(this.f); ... this.f = sb.toString();` | Yes |
| `obj.<field>` LHS (qualified, non-`this`, simple receiver chain), under the same condition (`obj.f = "";` right before the loop) | seeded `sb.append(obj.f); ... obj.f = sb.toString();` | Yes |
| `this.a.b` / deeper field access (simple receiver chain), under the same condition | seeded `sb.append(this.a.b); ... this.a.b = sb.toString();` | Yes |
| `arr[i]` / `arr[0]` / `this.arr[k]` / `arr[i][j]` LHS, indices loop-stable, the array a local, a field or a parameter, varargs ones (`String... arr`, `String[]... arr`) included, under the same condition (`arr[k] = "";` right before the loop) | seeded `sb.append(arr[i]); ... arr[i] = sb.toString();` | Yes |
| Mid-loop reads of `s.length()` / `s.charAt(0)` / etc. (whitelist) | rewritten to `sb.<method>(...)` | Yes, unless the read sits in an append that is not evaluated first (see the bail table) |
| Pre-test `while`/`for` condition reading the accumulator through a whitelisted method (`while (s.length() < 10)`) | header rewritten to `while (sb.length() < 10)` | Yes |
| Loop header wrapping across lines, with its `{` on a later line (`for (int i = 0;\n\t\ti < n; ++i) {`) | the loop is still recognised as braced and the write-back follows its closing `}` | Yes |
| Trailing comment after the header's `{` (`for (var x : list) { // accumulate`) | the loop is still recognised as braced | Yes |
| First body statement packed onto the header line (`while (it.hasNext()) { var e = it.next();`) | the loop is still recognised as braced and the `sb.toString()` write-back follows its closing `}` instead of landing inside the body | Yes |
| Brace group inside the header (`for (var x : new String[]{"a", "b"}) {`) | the header's own braces are not counted | Yes |
| Tier-2 do-while (`do <body>; while(...);`), incl. array LHS | tier-2 if body becomes single non-chained call, else tier-3 | Yes |
| Do-while terminator cuddled onto the body's closing brace (`do {\n\ts += x;\n} while (c);`, `do\n\tif (c) {\n\t\ts += x;\n\t} while (c);`) | the loop ends on that line, so the `sb.toString()` write-back follows it rather than a later statement's `while` | Yes |
| Multi-line block comment inside the braced loop body (e.g. `/* old code: } */`) | comment-region braces ignored; matching loop close found despite comments/literals | Yes |
| Multi-line block comment inside the for-header (comment closes within the header) | rewritten normally | Yes |
| Block comment closing on the line directly above the loop header (`/* note` then `*/`, with the header on its own line below) | rewritten normally, the comment preserved verbatim | Yes |
| Whitelisted accumulator read packed onto the loop's closing-brace line (`} log(s.length());`) | the call is rewritten against the builder on that line, like any other in-loop read | Yes |
| Unsafe accumulator use packed onto the loop's closing-brace line (`} log(s.equals(t));`) | (skipped: the read is not one the builder can answer) | No |
| Loop that is a controller's unbraced body or follows a statement label (`if (c)` / `outer:` above the loop header), with a field or array-element LHS | (skipped: the construction is spliced above the loop header, where it would become the controller's body or take the label) | No |
| Closed block comment on the loop's last line (`} /* trailing */`) | the line leaves no literal open, so the `sb.toString()` write-back still follows it and the comment is preserved | Yes |

When the rewrite bails on one of the shapes below, the fixer leaves the
code alone (reason: `cannot rewrite the string concatenation in a loop: this shape is not supported`).

| Bail (no fix; check still fires) | Reason |
| --- | --- |
| The accumulator read in the loop under its other spelling: `this.f` with a bare `f`, `holder.value` with `this.holder.value`, `this.arr[k]` with `arr[k]`, or an operand on the assignment's own line (`this.f = this.f + f.length()`) | Only the spelling the assignment used is redirected to the builder, and the write-back lands after the loop, so a read through the other one sees the pre-loop value on every iteration. Both directions are covered, with any trailing chain or index carried along. A local that merely shares a name with a field is refused too, which is a lost rewrite rather than a wrong one |
| A field accumulator written by its bare name (`f = f + x;` in the loop, even right after `this.f = "";`) | A bare name is read as a local accumulator, and no local declaration of it sits above the loop |
| `s += buf` / `s = s + buf` / `s = buf + s` where the operand's type resolves to `char[]` | Each of these emits the operand as its own `append(...)` or `insert(0, ...)`, and the array overload writes the characters where the concatenation writes the array's `toString()`. The same gate the `String.valueOf` and `.append()` rewrites use, applied at the emission site rather than to the right-hand side as a whole |
| `s += null` / `s = s + null` / `s = null + s` | A bare `null` picks no `append`/`insert` overload (`append(CharSequence)` and `append(char[])` both match), so the emitted source does not compile |
| `String s = null;` as the accumulator's declaration | The initializer is spliced into its own `sb.append(null)`, with the same ambiguity. A `char[]` initializer cannot reach here, because a `String` variable cannot be initialized from one |
| `arr[i]` where index is the loop iteration variable | Each iteration writes a different slot, so single-StringBuilder accumulation is wrong |
| `arr[i]` where index variable is mutated in the loop body | Index changes during the loop, same aliasing concern as above |
| `arr[k.field]` / `arr[k + 1]` (non-trivial index expression) | Index analysis only handles a single identifier or integer-literal index |
| Method-call array receiver (e.g. `getArr()[i]`) | Not reported at all: the check only accepts an assignment target rooted at a plain name or `this`, since a call in the receiver could have side effects |
| Array variable / chain mutated inside the loop (incl. via method call args) | `arr` reassigned, or passed to a mutator like `Arrays.fill(arr, ...)` |
| Any dotted-receiver prefix mutated in the loop (e.g. `obj = newObj()`, `this.matrix = newMatrix()` for `obj.f[i]` / `this.matrix.cells[i]` LHS) | Reassignment of any prefix (including the leftmost segment) invalidates the post-loop write |
| Index identifier appears as live code on any line of the for-header (for-init / for-each binding, including multi-line headers; a mention only inside a header comment or string literal is ignored and the rewrite still proceeds) | Index would be undefined outside the loop where the post-rewrite reassignment runs |
| Body line packs a second statement after the accumulator assignment | Any top-level `;` in the RHS region bails, whatever the packed statement does and whatever the LHS is: a non-mutating `arr[k] = arr[k] + x; log(k);` and a plain-variable LHS are refused alongside the mutating `arr[k] = arr[k] + x; ++k;` and `this.m.c[i] = this.m.c[i] + x; this.m = newM();` |
| Receiver chain contains a method call (e.g. `getSelf().f`) | Not reported at all, for the same reason as a method-call array receiver |
| `s = s + s` (LHS appears > once in chain) | Pathological / ambiguous |
| An assignment nested inside the outer chain (`a = a + (s = s + x);`), at the inner violation's position | The rewrite would target the outer assignment to `a` rather than the reported one to `s`, so it is refused |
| `String s = "", t = "x";` (multi-variable decl) | Splitting the decl is unsafe |
| Decl with intervening `s` use between decl and loop | Pre-loop read/write not preserved by rewrite |
| Decl in a different brace scope from the loop (e.g. another method) | Cross-scope rewrite would corrupt unrelated code |
| `if/else` around the assign | Else branch handling would require non-trivial flow analysis |
| Mid-loop unsafe-method call on `s` (`equals`, `replace`, `substring`, etc.) | StringBuilder semantics differ |
| Unsafe-method call on `s` in a pre-test `while`/`for` condition (`while (s.equals(t))`) | The condition is evaluated every iteration, so it is validated like any in-loop reference; StringBuilder semantics differ |
| `s.isEmpty()` read anywhere in the loop below `minSdk` 35 or `javaRelease` 15 (`s = s + s.isEmpty() + x;`, `s += s.isEmpty() ? x : x.trim();`) | Reported as a warning instead of an error, so it is not fixed: the rewrite would read it as `sb.isEmpty()`, which is `CharSequence.isEmpty` and only exists from Android API 35. At `minSdk` 35 and `javaRelease` 15 and above it is an error and is rewritten like a `length()` read. An `isEmpty()` call on another string (`other.isEmpty()`) does not count |
| Accumulator written again after the loop, anywhere in the enclosing scope (`s = s.trim();` below the loop), or a text block below the loop that could hide such a write | The rewrite replaces the declaration with `final var s = sb.toString();`, so a later write would target a final variable and no longer compile |
| Operand contains unsafe-method call on `s` (e.g. `s + s.replace(...)`) | Same: would compile-fail or change semantics |
| Text block (`"""..."""`) in the loop on or below the assignment's line, or in the for-header; for an array-element LHS, anywhere in the loop scope | Line-based fixer can't reason about multi-line literals. For any other LHS, a text block in the body above the assignment is not refused and the loop is rewritten around it |
| Block comment (`/* ... */`) in the gap between decl and loop top | Multi-line literal/comment tracking not done at the gap-scan layer |
| `var s = method()`, even when `method` is a same-file helper returning `String` | A `var` accumulator is only trusted when its initializer visibly contains a string literal, so a call initializer is refused whatever it returns |
| Do-while condition spanning more than one line (`while (a\n\t\t&& b);`) | The loop's last line is not the one carrying `while`, so the write-back would land inside the condition |
| Do-while terminator sharing its line with a closing comment or text-block delimiter (`/* note\n*/ while (c);`) | Only a closing brace may precede the `while`: comment or literal text ahead of it would be misread as code |
| Whitelisted read of the accumulator in an append that is not evaluated first (`s = s + "-" + s.length()`; with a prepend present every append counts, as in `s = p + s + s.length()`) | Each emitted op but the first runs against a partially built builder, so the read would observe the accumulator mid-rewrite rather than its pre-statement value: `sb.append("-").append(sb.length())` counts the `-` it just added. A lone append that reads the accumulator (`s = s + s.length()`) is still rewritten, because its argument is evaluated before the call |
| Unary or increment operand (`s = s + ++i`, `s = s + +b`) | The rewrite would emit an argument-less `.append()` |
| Initializer containing a generic type argument with a comma (`String s = new HashMap<String, Integer>().toString();`) | A type-argument comma reads as a declarator separator, so the declaration is refused. Relational operators are unaffected: `String s = a < b ? "x" : "y";` is still rewritten |
| Declaration line carrying a packed second statement (`String s = ""; boolean first = true;`) | The whole declaration line is replaced, so splicing the init region into `sb.append(...)` would emit unparseable Java and drop the second statement's declaration |
| `"" + x` or `sb.append(a + "x")` written inside a block comment or text block carried from an earlier line | Not reported at all: the construct has no node, so the check never sees it |
| `s += "x"` in a loop, written inside a block comment or text block carried from an earlier line | Same again on the loop-rewrite path, and the damage is larger: the commented-out assignment becomes an `sb.append(...)` and a live `StringBuilder` construction plus `toString()` write-back are spliced around the loop |
| Loop header line beginning inside a block comment or text block carried from an earlier line (`/* note\n*/ for (...)`, with the accumulator assignment below it) | For a field accumulator the `StringBuilder` construction is spliced immediately above the loop header, so it would land inside the carried literal and be commented out while the body's `sb.append(...)` and the write-back stay live |
| Loop's last line leaving a block comment or text block open (`} /* trailing`) | The `toString()` write-back is emitted after that line, so the literal swallows it: a local accumulator loses its `final var s = ...` declaration and every later reference fails to compile, while a field accumulator's assignment is silently dropped and the field keeps its pre-loop value |

Part of [auto-fix coverage](../auto-fix-coverage.md).