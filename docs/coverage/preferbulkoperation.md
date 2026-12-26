# PreferBulkOperationCheck auto-fix coverage

The fixer replaces the flagged loop in place, so it preserves any leading or trailing text on the
loop's lines (a guarding `if`, an enclosing block or call, a following statement) and rewrites the
call even when it is nested inside another expression (e.g. `if (flag) source.forEach(...)` becomes
`if (flag) target.putAll(source);`). The receiver, target, source, and value text are copied
verbatim, so any shape (qualified name, generics, cast, ternary, method-ref qualifier) is preserved
exactly.

Every `;` written right after a `for` loop on the loop's last line (`for (...) { ... };;`) is
absorbed, so the bulk call ends with exactly one. A `;` on a line of its own, or one after a comment
(`};; /* c */ ;` becomes `Arrays.fill(arr, 0); /* c */ ;`), stays where it is for the empty-statement
fix to remove, and a statement after the loop on the same line (`};; arr[0] = 1;`) is kept as is. A
`forEach` call keeps a `;` written after its own (`source.forEach(target::put);;` becomes
`target.putAll(source);;`), which the empty-statement fix also removes.

When a sliced operand (the value, receiver, or source) itself spans more than one line, the lines
are rejoined without a stray space; but if a comment or a text block falls inside the operand's own
span, the check does not fire at all (no auto-fix), since collapsing it to one line would comment out
the trailing tokens, or strip the line terminator a text block's opening delimiter requires. A
comment that precedes the operand's first token (e.g. `for (var x : /* c */ src` on the opening line)
is outside the operand span and does not block the fix.

The `addAll`/`putAll` rewrites additionally require both operands' types to resolve through the
file's imports and package: the source assignable to `Collection` (or `Map`), and the target
declaring the bulk method. A shape match alone is not enough, because the same loop over an array,
an `Iterable`, a `Stream`, or a type that merely has `add` would produce a call that does not
compile. The `System.arraycopy` and `Arrays.fill` rewrites likewise require the arrays' component
types to be proven and to store what the loop stores: an `arraycopy` needs both components the
same primitive or both references, and a fill needs the value to reach the component without the
constant narrowing only an assignment performs (JLS 5.2 vs 5.3).

An `addAll` rewrite is fixed only when the target is declared as one of six JDK classes whose
`addAll` adds the source's elements one at a time: `HashSet`, `LinkedHashSet`, `TreeSet`,
`ArrayDeque`, `PriorityQueue` and `EnumSet` (`HashSet<String> target`). `ArrayList.addAll`,
`LinkedList.addAll` and `CopyOnWriteArraySet.addAll` copy their argument into an array before adding
it, so the rewrite would trade the loop for an extra copy of the source. Every other target is
reported as a warning and left as written (see "Not supported"): a `List` type, an interface
(`Set<String> target`, `Deque<String> target`, `Queue<String> target`, `Collection<String>
target`), which may hold any implementation at runtime, `CopyOnWriteArraySet`, and a subclass of a
listed class (`JobStateReasons`, a `HashSet`), which may override `addAll`. Every `addAll` row below
is for a target the fix allows. The `Collections.addAll`, `putAll`, `System.arraycopy` and
`Arrays.fill` rewrites are not affected.

Where the destination is shorter than the source, the two differ in what they leave behind, and
nothing here can tell: a loop copies until it runs off the end, so it throws with the elements it
already wrote in place, while `System.arraycopy` checks the lengths before it writes and throws with
the destination untouched (measured: `[7, 7, 7, 7]` against `[0, 0, 0, 0]` for a 10-element source
and a 4-element destination). The input is an already-broken program either way, and array lengths
are not known statically, so the rewrite is still offered.

## Supported (auto-fixable)

| Pattern | Replacement | Auto-fix |
| --- | --- | --- |
| `for (var x : source) target.add(x)` with a `HashSet<String>`, `LinkedHashSet<String>`, `TreeSet<String>`, `ArrayDeque<String>`, `PriorityQueue<String>` or `EnumSet<TimeUnit>` target | `target.addAll(source)` | Yes |
| A parenthesized target or source (`for (var item : source) (target).add(item);`, `(source).forEach(target::add);`) | `(target).addAll(source);`, `target.addAll((source));`: the parens are kept | Yes |
| `for (var x : objectArray) target.add(x)` | `Collections.addAll(target, objectArray)` (import added) | Yes |
| `for (var x : varargsParam) target.add(x)` | `Collections.addAll(target, varargsParam)` (import added) | Yes |
| `for (var x : varargsParam) target.add(x)` where the parameter is declared `Foo[]...` or `int[]...` | `Collections.addAll(target, varargsParam)` (import added) | Yes |
| `for (var x : component) target.add(x)` where `component` is a `Foo...` record component | `Collections.addAll(target, component)` (import added) | Yes |
| `for (var x : objectArray2d) target.add(x)` | `Collections.addAll(target, objectArray2d)` (import added) | Yes |
| `for (var x : call()) target.add(x)` where `call()` returns an object array | `Collections.addAll(target, call())` (import added) | Yes |
| `for (var x : local) target.add(x)` where `local` is a `var` whose initializer spells no readable type (`var local = csv.split(",")`) | `Collections.addAll(target, local)` (import added) | Yes |
| `for (var x : copy) target.add(x)` where `copy` is a `var` copy of an object array or varargs parameter (`final var source = parts`) | `Collections.addAll(target, copy)` (import added) | Yes |
| `for (var x : Type.field) target.add(x)` where `Type` is a same-file class with a static object-array field (`Square.r` for `static String[] r`) | `Collections.addAll(target, Type.field)` (import added) | Yes |
| `for (var row : grid) for (var cell : row) target.add(cell)` (the inner loop, whose source is the outer loop's for-each element) | `Collections.addAll(target, row)` (import added) | Yes |
| `if (o instanceof String[] arr) for (var x : arr) target.add(x)` (a pattern variable read where its own condition governs) | `Collections.addAll(target, arr)` (import added) | Yes |
| `for (var i = 0; i < source.size(); ++i) target.add(source.get(i))` | `target.addAll(source)` | Yes |
| `for (var e : source.entrySet()) target.put(e.getKey(), e.getValue())` | `target.putAll(source)` | Yes |
| `source.forEach((k, v) -> target.put(k, v))` | `target.putAll(source)` | Yes |
| `source.forEach(target::put)` | `target.putAll(source)` | Yes |
| `list.forEach(item -> other.add(item))` | `other.addAll(list)` | Yes |
| `list.forEach(other::add)` | `other.addAll(list)` | Yes |
| `for (var i = 0; i < src.length; ++i) dst[i] = src[i]` | `System.arraycopy(src, 0, dst, 0, src.length)` | Yes |
| The same copy between two `byte[]`, two `int[][]`, two `String[]`, or from a `String[]` into an `Object[]` | `System.arraycopy(src, 0, dst, 0, src.length)` | Yes |
| `arr[i] = value` fill where the value's type is the component's (`boolean`, a `byte` or `short` variable into its own array, `Byte` into `Byte[]`, `null` or a `String` into `String[]`, `T` into `T[]`), widens to it (`int` into `long[]` or `double[]`, `long` into `float[]`, `char` into `int[]`), unboxes to it (`Integer` into `int[]`), or boxes to a supertype of it (`int` into `Integer[]` or `Number[]`), with a unary `+`/`-` read as its promoted type (`-other[0]` of a `short[]` into `Integer[]`, of a `byte[]` into `int[]`, `+other[0]` of a `char[]` into `int[]`, `-other[0]` of a `long[]`, `float[]` or `double[]` into its own array or its box's, `-+other[0]` of a `byte[]` into `long[]`) | `Arrays.fill(arr, value)` (import added) | Yes |
| The same fill where the value's type is not proven, into a reference array that is no `Byte[]`, `Short[]` or `Character[]` (`item` of an `Outer<Integer>` type variable read through an inherited inner class, into `Integer[]`) | `Arrays.fill(arr, item)` (import added) | Yes |
| `for (var i = 0; i < arr.length; ++i) arr[i] = value` | `Arrays.fill(arr, value)` (import added) | Yes |
| Any indexed loop above starting at another int zero spelling (`var i = 0x0`, `0b0`, `0_0`) | same as the `0` start | Yes |
| Single-line block-body lambda (e.g. `-> { target.put(k, v); }`) | `target.putAll(source)` | Yes |
| Multi-line block-body lambda (`-> {` line + body + `});` line) | `target.putAll(source)` | Yes |
| `synchronized (lock) { source.forEach(target::put); }` (embedded in an inline block) | `synchronized (lock) { target.putAll(source); }` | Yes |
| `consume(source.forEach(target::put))` (embedded as a call argument) | `consume(target.putAll(source))` | Yes |
| `source/* c */.forEach(target::put)` (block comment inside a replaced call on one line) | `target.putAll(source) /* c */`: the comment follows the bulk call. One after the statement stays where it was: `source.forEach(target::put); /* copy */` -> `target.putAll(source); /* copy */` | Yes |
| A comment inside a loop or lambda body that spans several lines (a `//` or `/* */` comment above `target.put(k, v);` in a `forEach` lambda) | the bulk call, with the comments' text joined into one trailing comment in source order: `target.putAll(source); // first comment second comment`, `Arrays.fill(arr, 0); // grid`. A comment whose text the bulk call repeats inside a string literal still moves (`/* x */` with `arr[i] = "/* x */";` -> `Arrays.fill(arr, "/* x */"); // x`) | Yes |
| Multi-line receiver (`source` alone, `.forEach(...)` on the next line) | `target.putAll(source)` (collapsed to one line) | Yes |
| A resolved receiver written inside grouping parens (`(source).entrySet()`) | `target.putAll(source)`, with the redundant parens dropped | Yes |
| A `forEach` receiver or a target written inside grouping parens (`(source).forEach(target::add)`, `(target).add(item)`) | `target.addAll((source))` / `(target).addAll(source)`, parens preserved verbatim, since dropping parens around a target would change what the call binds to | Yes |
| A type witness on the per-element call or on `forEach` (`target.<String>add(x)`, `source.<String>forEach(...)`, `target::<K, V>put`) | `target.addAll(source)` / `target.putAll(source)`, witness dropped (the bulk methods are not generic) | Yes |
| A fold that pushes its line past the configured line limit (120 by default), also one past it only after tab expansion | The bulk call on one line, left to the long-line re-wrap, which splits its arguments (`System.arraycopy(` / `source, 0, destination, 0, source.length` / `);`). A tool directive after the loop's body (`destination[i] = source[i]; // NOSONAR`) stays at the end of the folded line, which the re-wrap then leaves long | Yes |

## Not supported

| Pattern | Skip reason |
| --- | --- |
| An `addAll` loop whose target is declared as anything but a listed class: a `List`, `ArrayList` or `LinkedList`, an interface (`Collection`, `Set`, `Queue`, `Deque`), a `CopyOnWriteArraySet`, or a JDK subclass of a listed class (`JobStateReasons target`, a `HashSet<JobStateReason>`), in every form: for-each (`for (var item : source) target.add(item)`), indexed (`target.add(source.get(i))`), `forEach` lambda or method reference (`list.forEach(other::add)`), nested `forEach` (`map.forEach((k, v) -> v.forEach(item -> target.add(item)))`, also on `Outer<StringJoiner>.Inner<List<String>> lists` with `class Inner<V> extends ArrayList<V>`), and a loop in an anonymous class body whose target is a field of the same-file type the `new` names | Reported as a warning, never fixed: `Consider using 'target.addAll(source)' instead of a loop that adds elements one at a time, though addAll may copy 'source' into an array first.` The fixer, handed one directly, refuses it: `cannot use the bulk operation: the target's addAll may copy the source into an array first, so the loop is only a warning` |
| A comment inside a loop across lines that is a tool directive (`for (var i = 0; i < arr.length; ++i) // @formatter:off`, `// CHECKSTYLE:OFF`, `// NOSONAR`) or spells a line break as a unicode escape | `cannot use the bulk operation: a comment inside the loop is a tool directive or holds an escaped line break, which merging it into one trailing comment would change` |

## Not flagged by check (correct behavior, not a limitation)

Each row is a loop the check matches by shape but does not report, because the bulk call would not
compile or would behave differently. A row that says "a false negative" is one the check could
report.

| Pattern | Reason |
| --- | --- |
| Source is an `Iterable`, `Stream` or any other non-`Collection` | `Collection.addAll` takes a `Collection` |
| Source is a `Map`-shaped type that is not a `Map` (`SparseArray`) on a `putAll` path | `Map.putAll` takes a `Map` |
| Target does not declare the bulk method (`SparseArray`, `ContentValues`) | the method does not exist on that type |
| Source is a bare name nothing in the file binds | its type could only be guessed from an `instanceof` anywhere in the method, which may not be the one in scope |
| Source is a pattern variable read where its scope is not modelled: a `do` body, or the statements after a loop a `break` may leave | read as unbound here, so a missed fix rather than a wrong one. The JLS 6.3.1 and 6.3.2 scopes are recognised and fixed (`Collections.addAll(target, arr)`): an `if` then-branch, an `&&` right operand, the statements after a negated guard (`if (!(o instanceof String[] arr)) return;`), an `else` after a negated test, a `while` body, a `for` body under its condition, the statements after a `while`, `for` or `do` loop whose condition `!(o instanceof String[] arr)` no `break` escapes, a `case` rule, and a record deconstruction component (`o instanceof Holder(String[] arr)`). A labeled statement introduces what its statement does, unless a `break` of its label leaves it (`check: if (!(o instanceof String[] arr)) return;`), and a labeled `break` escapes such a loop only when its label sits outside the loop's body |
| Target of a `Collections.addAll` rewrite that is not a `java.util.Collection`, even when it declares `add` and `addAll(Collection)` | `Collections.addAll` is declared `addAll(Collection<? super T>, T...)`, so declaring the method is not the same as being one |
| An indexed loop whose `size()` and `get(i)` receivers differ | the loop does not copy one collection, so no bulk call describes it |
| An indexed loop starting at `0x0F` | `F` is a hex digit, so the start is 15, not zero |
| Source is a primitive array (`int[]`) or varargs with a scalar primitive element (`int...`) | no boxing-free bulk API exists; an *object* array becomes `Collections.addAll` instead. `int[]...` is flagged, because its component `int[]` is a reference type |
| Either operand's type is declared in the same file, even when it declares the bulk method (`Names target` with a nested `static class Names extends HashSet<String>`) | the classpath cannot confirm a same-file type's members, so the rewrite is refused rather than guessed |
| Either operand's type does not resolve through this file's imports and package | same |
| Target typed with a class nested in the enclosing class under a JDK collection's simple name (`ArrayList<String> target` beside a nested `static class ArrayList<E>` that declares only `add`, then `for (var item : source) target.add(item);`) | the name binds to the nested class (JLS 6.4.1), which has no `addAll`. An `ArrayList` nested in a sibling class that does not enclose the loop, or a nested class with another name (`Bag`), leaves `java.util.ArrayList` in charge, so the loop is still reported, as the `List` warning |
| Source is a field read through a name a variable in scope obscures (`Circle.r` after `final var Circle = source.get()`, beside a same-file `record Circle(String[] r)`) | the name is the variable (JLS 6.4.2), so the field is the variable's type's (`int[] r` on `Shape`), never the one on the type the name also spells |
| A rewrite to `System.arraycopy`, `Collections.addAll` or `Arrays.fill` where that class name means something else at the loop: a local or parameter of that name (`final Object System = dst`, an `Object Arrays` parameter), a field or member type a static import brings in (`import static com.example.Statics.Collections;` for a field, `import static com.example.CollectionsHolder.Collections;` for a member type), or a class the file declares in scope (`static class Arrays {}`) | the inserted call would bind to that variable or class instead of the JDK one (JLS 6.4.1, 6.4.2) |
| A rewrite to `System.arraycopy`, `Collections.addAll` or `Arrays.fill` where an import resolves that name to another class: a single-type import of another `System`, `Collections` or `Arrays`, or an on-demand import of a package holding one | the inserted call would name that class, or the inserted import would collide with the single-type one (JLS 7.5.1) |
| A rewrite to `System.arraycopy`, `Collections.addAll` or `Arrays.fill`, or an `addAll` onto an `ArrayList` target, where a `System.java`, `Collections.java`, `Arrays.java` or `ArrayList.java` source file sits beside the checked file and no single-type import names the JDK class | the file's own package declares that class, which takes the name ahead of `java.lang` and every on-demand import (JLS 6.4.1, 7.5.2). The same holds for a source written `ArrayList` beside `ArrayList.java` (`for (var item : source) target.add(item)` with an `ArrayList source` parameter). With a single-type import of the JDK class the loop is reported and fixed as usual. Once the module's compiled classes hold the class ("Type resolution" in the README) it is read like any class that loads, so an `ArrayList` declaring `addAll` there is reported again. Only a `<Name>.java` in the checked file's own directory is looked for: a same-package class in another source root, or one declared in a file named after another class, is seen only through the module's compiled classes |
| `System.arraycopy` between differing primitive components (`int[]` into `long[]`, `char[]` into `int[]`), or between a primitive and a reference component (`int[]` into `Integer[]` or `Object[]`, `Integer[]` into `int[]`) | the loop widens, boxes or unboxes each element, while `arraycopy` throws `ArrayStoreException` |
| `System.arraycopy` where either array's type is not proven (a `var` copy through `Objects.requireNonNull`) | the component types cannot be compared |
| `System.arraycopy` or `Arrays.fill` whose source, destination or filled array is a call (`dst[i] = next()[i]` bounded by `next().length`, `next()[i] = src[i]`, `get()[i] = 0`) | the loop calls it on every iteration and the bulk call once, so a call returning a different array each time, or with a side effect, behaves differently |
| An array or receiver the rewrite hoists out of the loop that reads the loop variable: the filled array, the copy's source or destination (`grid[i][i] = 0`, `dst[i] = src[i][i]`, `dst[i][i] = src[i]`), an indexed `addAll`'s source or target (`target.add(sources[i].get(i))`, `buckets[i].add(source.get(i))`), or the target of a for-each or `forEach` lambda that reads the element, key or value (`for (var index : indices) buckets[index].add(index);`, `map.forEach((key, value) -> key.put(key, value))`, `for (var entry : source.entrySet()) targets.get(entry.getKey()).put(entry.getKey(), entry.getValue());`) | the rewrite evaluates that expression once, outside the loop, where the variable is not declared or holds a single value, while the loop reads a different array or collection on every iteration. Any name in the target counts, a member selected after a dot included, so `this.index.add(index)` over `for (var index : indices)` with a `List<Integer> index` field is not flagged either, a false negative |
| A target, or an indexed loop's source, that is not a pure expression: a call (`nextBucket().add(item)`, `super.target().add(item)`, `target.add(nextBucket().get(i))` bounded by `nextBucket().size()`), a cast (`((List) o).add(item)`) or a conditional (`(cond ? a : b).put(k, v)`) | the loop evaluates it on every element and the bulk call once, so a call with a side effect, or returning a different collection each time, behaves differently. A false negative for a cast or a conditional of pure operands. A plain name, a field (`this.items`), a parenthesized name and an array element whose index is not the loop variable (`buckets[row].add(index)`, `targets[row].put(key, value)`, `target.add(sources[row].get(i))`) are pure, and are reported |
| `source.forEach((k, v) -> (cond ? a : b).put(k, v))` (a conditional or cast target) | the target is not a pure expression, as in the row above |
| A loop in an enum constant body whose target is `super.accessor()` on the enclosing enum | the target is a call, which is not a pure expression |
| A target written the same as the source (`list.add(list.get(i))` bounded by `list.size()`, `for (var item : list) list.add(item)`, `list.forEach(item -> list.add(item))`, `list.forEach(list::add)`, `for (var entry : map.entrySet()) map.put(entry.getKey(), entry.getValue())`, `map.forEach((key, value) -> map.put(key, value))`) | the loop over a list it adds to never ends or throws `ConcurrentModificationException`, while `list.addAll(list)` copies it once; a map put into itself is refused alike, a parenthesized method reference qualifier included (`list.forEach((list)::add)`, `map.forEach((map)::put)`). The same collection written two ways (`this.list.add(list.get(i))` where `list` is the field) is not recognised, and is still flagged |
| A source with a side effect beside a target that is not a local or a parameter: a field, `this.f` or an array element (`for (var name : seeded()) names.add(name)` with a `names` field `seeded()` replaces, `lists[next++].forEach(item -> names.add(item))`, `for (var entry : maps[next++].entrySet()) out.put(...)`, `maps[next++].forEach((key, value) -> out.put(key, value))`), and a method reference whose qualifier and source each read what the other may change (`lists[next++].forEach(names::add)` with a `names` field, `items.forEach(replaceItems()::add)` with an `items` field `replaceItems()` replaces) | the loop evaluates the source first (JLS 15.12.4: the `forEach` receiver before its argument, whose qualifier is evaluated once, as the reference is, JLS 15.13.3), while the bulk call evaluates the target first, so a source that replaces the target's field leaves the loop adding to the new collection and the rewrite to the old one. A local or parameter target nothing in the source assigns cannot change, so `copy.addAll(seeded())`, `names.addAll(lists[next++])`, `out.putAll(maps[next++])` and, for a method reference, `nextBucket().addAll(source)` over a `source` parameter are reported (an `addAll` into a `List` as a warning). A source that assigns the local target (`for (var item : lists[(out = other).size() - 1]) out.add(item)`) is refused. A JDK call on the source (`map.values()`) counts as a side effect: the receiver's runtime class may be user code |
| A target that is a local or a parameter given the `null` literal anywhere: its initializer (`final List<String> out = null;`, parens included), or an assignment (`out = null;`, including one in the body of the `for` loop whose header declares the target, or in a later `switch` group than the target's declaration), for a for-each, indexed, `entrySet` or `forEach` lambda loop | the loop over an empty source never touches the target, while the bulk call throws `NullPointerException`. Every definition counts, so `List<String> out = null; out = new ArrayList<>();` before the loop is refused too, a false negative. A method reference (`extras.forEach(out::add)`) is reported: evaluating `out::add` throws on a `null` `out` before `forEach` runs, as the rewrite does. A target that is unmodifiable, or a `null` field, still throws only in the rewrite over an empty source; neither is detected |
| `Arrays.fill` whose value reads the array being filled (`arr[i] = -arr[0]`, `arr[i] = +lut[arr[0]]`), or any name the array expression is written with (`holder.arr[i] = -arr[0]`, `holder.arr[i] = -holder.arr[0]`) | the loop re-reads the value after each store, so its first iteration changes what the later ones store (`{5, 7, 9}` becomes `{-5, 5, 5}`), while `Arrays.fill` reads it once (`{-5, -5, -5}`). A false negative where the shared name is a different variable |
| `Arrays.fill` into an array whose component type is not proven (`box.items` of a `Box<?>` with a `T[] items` field) | nothing shows the value reaches the component. A false negative for a `null` value |
| `Arrays.fill` of an `int` constant into `byte[]`, `short[]` or `char[]` (`0`, `-1`, a `char` literal into `byte[]`), or into `Byte[]`, `Short[]` or `Character[]` | the loop's assignment narrows the constant (JLS 5.2), which a method argument never does (JLS 5.3): the primitive fill does not compile, and the boxed one stores an `Integer` and throws `ArrayStoreException` |
| `Arrays.fill` where the array's type is not proven (a name a pattern of the method may bind outside every scope it is read in, as a field read after `if (o instanceof byte[] arr) { ... }` whose then-branch completes, beside an `int[] arr` field, a field inherited from a supertype this check cannot read, a field a static import brings in), or the value's type is not proven into a primitive array or into `Byte[]`, `Short[]` or `Character[]` | nothing shows the value reaches the component without narrowing: `Arrays.fill(arr, 0)` on a `byte[]` pattern does not compile. Where the pattern is in scope (JLS 6.3.1: after `if (!(o instanceof byte[] arr)) return;`, in a `case` rule, as a record component), it hides the field and its own type decides: a `byte[]` pattern filled with `0` is left alone as a narrowing, while an `int[]` pattern beside a `byte[] arr` field is reported and fixed after a negated early return, in a `case int[] arr ->` rule and as a record component (`o instanceof Holder(int[] arr)`). A false negative where the name is in fact the field (a pattern bound only inside an earlier `if`), or where the value is in fact an `Integer` read through an inherited inner class of `Outer<Integer>` into `int[]`, or a `Byte`, `Short` or `Character` read the same way into its own box's array |
| `Arrays.fill` with a cast, `~` or parenthesized value (`(byte) 0`, `~mask`, `-(-other[0])`) | the value is not a pure expression, which the fill match requires. A false negative for a cast and for parentheses |
| Source is a same-file `enum`'s `values()` | resolves to a same-file type, and is an array besides |
| Source is a type variable at one dimension (`T[]`, `T...`, or a `T...` record component) | a type parameter's name resolves to nothing on the classpath, which is the same refusal as any unknown name. A false negative: `Collections.addAll` accepts all three. `T[]...` *is* flagged, because its component `T[]` is a reference type whatever `T` resolves to |
| Source is a fully qualified static call (`java.time.DayOfWeek.values()`) | a multi-segment qualifier is not resolved to a receiver type |
| The `forEach` receiver is itself a method call | the chain's element type is not read |
| A `forEach` lambda parameter whose receiver is raw, is itself a call, or whose type argument is a wildcard | there is nothing to infer the parameter's type from |
| A `forEach` lambda parameter whose receiver's last type argument lacks the bulk method, while its qualifier's has it (`joiner` on `Outer<List<String>>.Inner<StringJoiner> joiners`) | the parameter is a `StringJoiner`, which declares no `addAll`; the qualifier's `List<String>` types the enclosing instance, not the elements |
| A lambda parameter whose enclosing call is not `forEach` (`computeIfAbsent`, `merge`) | only `forEach` passes the receiver's type arguments to the lambda in declaration order |
| Ternary operand whose branches resolve to different types | neither branch describes every value the operand can take |
| A multi-line operand containing a text block | collapsing it to one line strips the line terminator the opening `"""` requires |
| `System.arraycopy` or `Arrays.fill` whose destination or filled array is a local or a parameter given the `null` literal (`final int[] dst = null;` then `dst[i] = src[i];`) | the loop over an empty source never touches it, while the bulk call throws `NullPointerException` on an argument it evaluates first, the same rule as for the add/put kinds |
| `System.arraycopy` from an array into itself (`arr[i] = arr[i]`) | the copy's source and destination are written the same, which the shared target rule refuses for every kind. A false negative here, since `System.arraycopy(arr, 0, arr, 0, arr.length)` is a legal self-copy with the loop's semantics |
| A nested `forEach` whose outer receiver's type reorders or adds type parameters on the way to `Iterable` or `Map` (`lists.forEach(list -> list.forEach(item -> target.add(item)))` on `Tagged<List<String>, Iterable<String>> lists` with `class Tagged<K, V> extends ArrayList<V>`, or `(k, v)` on `class Swapped<V, K> extends HashMap<K, V>`) | The lambda parameter takes the argument the receiver's type passes to `Iterable` or `Map`, read through its supertypes, not its own n-th type argument. Here `list` is an `Iterable<String>`, so `target.addAll(list)` would not compile |
| A nested `forEach` whose outer receiver's type is not proven, such as an inner class of a generic class written qualified whose declaration reads the enclosing class's type parameter (`Mixed<List<String>>.Inner<StringJoiner> lists` with `class Inner<V> extends ArrayList<Q>`) | A false negative: the type's key carries no arguments for the enclosing instance, so the inner loop's source type is unknown |
| A block-body `forEach` lambda holding more than one statement, a stray `;` after the call included (`(k, v) -> { target.put(k, v);; }`) | the body is not a single per-element call, so the loop may do more than the bulk call would. Once the empty-statement fix removes the `;`, the loop is reported and fixed on a later pass |

Part of [auto-fix coverage](../auto-fix-coverage.md).