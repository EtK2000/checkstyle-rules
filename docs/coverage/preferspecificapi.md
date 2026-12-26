# PreferSpecificApiCheck auto-fix coverage

Detection paths grouped by version gate: the Android API level (`minSdk`) and the Java release
(`javaRelease`) that added the replacement, both of which must hold. Patterns that require
structural changes are skipped.

For the assert rules, a static import for the replacement method is added only when the call is
unqualified (resolves via a static import). Qualified calls (`org.junit.Assert.assertEquals(...)`,
`Assertions.assertEquals(...)`) keep their receiver after the rewrite, so no import is added.

The assert rules report only when the call binds to `org.junit.Assert` or
`org.junit.jupiter.api.Assertions`, as javac binds it. A qualified call must name one of them in
full, or as a bare `Assert`/`Assertions` that a single-type import of the JUnit class brings in;
`com.example.Helper.assertEquals(null, x)`, `com.example.Assertions.assertEquals(null, x)`, a bare
`Assert` imported from `org.testng`, one named only through `import org.junit.*;` (a class of that
name in the file's own package would shadow it), one a type in scope shadows (JLS 6.4.1: a class,
interface, enum or record of that name the file declares, a member type an enclosing class
inherits), and one a variable of that name obscures (JLS 6.4.2: a local, a parameter, a lambda or
catch parameter, a resource, a pattern, a field, an enum constant or a record component) are not
reported. A local class of that name declared in another method, or later in the same block (JLS
6.3), is not in scope, so the call beside it is still reported. An unqualified call binds through
the static imports (JLS 6.4.1): a single static import of its own name decides, and is reported only
when every such import names the same JUnit class; failing one, exactly one JUnit static wildcard
decides, and only when every other static wildcard loads and declares no method of that name. So
both JUnit wildcards, a TestNG or other-class single import beside a JUnit one, a wildcard that
cannot be loaded or declares the name, a JUnit import of a different member, JUnit 3
(`junit.framework.Assert`), a non-static `import org.junit.*;`, and JUnit import text inside a
comment or text block are not reported. Neither is a call an enclosing class takes first (JLS
15.12.1): one declaring or inheriting a method of that name, in the file
(`static void assertEquals(Object, Object)` on the class or an outer one, a nested superclass's) or
on the classpath (`extends Assertions`), or whose superclass cannot be read (`extends Assert`, which
the check's classpath does not hold).

The replacement is imported from the class the call binds to, read from the parse, so an import
wrapped across lines, two imports on one line, one after a comment that closes on its line, or one
with a comment inside its name is read as javac reads it. Nothing is added when a single static
import of the replacement from that class is there, or its wildcard is and no other static wildcard
may declare the replacement. A static import of the replacement shadows every static wildcard, so
the fix refuses ("Reported but not fixed") rather than add one when it would move another call: a
single static import of the replacement from another class, an unqualified call of the replacement
that another wildcard may bind today, or any static import from the other JUnit class, since a
second fix in the same pass could import the same name from there.

The literal is only read from the two arguments that hold the compared values. In a 3-arg call that
depends on the class: JUnit 4 (`org.junit.Assert`) puts the message first, so the literal is read
from the 2nd or 3rd argument; JUnit 5 (`org.junit.jupiter.api.Assertions`) puts it last, so the
literal is read from the 1st or 2nd. A `true`/`false` literal is reported only when the other
compared value is proven `boolean` (see "Not flagged by check (assertions)"). A literal in
parentheses (`assertEquals((true), flag)`) counts, and its parentheses go with it.

A pattern that appears only inside a string, char literal, or comment is never mistaken for a call
site.

Interior whitespace is irrelevant: `list.stream() .count()`, `list.get( 0 )` and
`Collections . emptyList()` are all rewritten. An argument
list broken across lines survives for the rules that stop the rewrite at the call's `(`; a rule
that replaces the whole call refuses instead.

A comment is never deleted. A rewrite may carry one along (the argument text it copies is verbatim,
so `s.replaceAll(/*c*/"x", "y")` keeps it), but a rewrite that would discard one refuses: collapsing
`list.stream()/*c*/.count()` to `list.size()` has nowhere to put the comment, so the violation is
left unfixed.

A line carrying several candidates rewrites only the one the check accepted: a `File.length() == 0`
beside a `List.size() == 0`, or a `Map.get(0)` beside a `List.get(0)`.

## No version gate

| Pattern | Replacement | Auto-fix |
| --- | --- | --- |
| `assertEquals(true/false/null, x)` | `assertTrue`/`assertFalse`/`assertNull(x)` | Yes (2-arg and 3-arg forms; `true`/`false` only when `x` is proven `boolean`) |
| `assertNotEquals(true/false/null, x)` | Inverted assertion | Yes (2-arg and 3-arg forms; `true`/`false` only when `x` is proven `boolean`) |
| `assertSame(null, x)` / `assertNotSame(null, x)` | `assertNull`/`assertNotNull(x)` | Yes (2-arg and 3-arg forms) |
| `.equals("")` | `.isEmpty()` | Yes, when the receiver is proven to be a `String` (see "Proving a `String` receiver" below) |
| `.indexOf(str) != -1` / `>= 0` etc. | `.contains(str)` / `!.contains(str)` | No (see "Reported but not fixed") |
| `.indexOf("x")` / `.lastIndexOf("x")` (length-1) | `.indexOf('x')` / `.lastIndexOf('x')` | Yes, when the receiver declares the `char` overload (see "Not flagged by check"), and the one character has a char spelling |
| `.keySet().contains(k)` | `.containsKey(k)` | Yes |
| `.replaceAll("literal", "replacement")` | `.replace("literal", "replacement")` | Yes, when the receiver is proven to be a `String` (see "Proving a `String` receiver" below). A `\` escaping a character is dropped and `$0` (with any `0`s after it) becomes the pattern, since that is what `replaceAll` inserts: `replaceAll("x", "a\\\\b")` becomes `replace("x", "a\\b")` and `replaceAll("foo", "[$0]")` becomes `replace("foo", "[foo]")`. Every other spelling is kept as written. A text block or a concatenation of literals is rewritten only when it spells no `\` or `$` (see "Not flagged by check (`replaceAll` replacement)") |
| `.size() == 0` / `.length() == 0` etc. | `.isEmpty()` / `!.isEmpty()` | Yes (any receiver shape outside grouping parens), including a `trim()` receiver (`s.trim().length() == 0` becomes `s.trim().isEmpty()`). A `CharSequence` receiver that is not a `String` is only reported at API 35+ and Java 15+ |
| `.stream().count()` | `.size()` | Yes |
| `.stream().findFirst().isPresent()` | `!receiver.isEmpty()` | Yes (any receiver shape outside grouping parens) |
| `.values().contains(v)` | `.containsValue(v)` | Yes |

## API 24+, Java 8+ (`List.sort`, `Iterable.forEach`)

| Pattern | Replacement | Auto-fix |
| --- | --- | --- |
| `Collections.sort(list)` | `list.sort(null)` | Yes; the list argument is parenthesized when it is not a primary expression, because the rewrite moves it into receiver position (`Collections.sort((List<String>) o)` -> `((List<String>) o).sort(null)`) |
| `Collections.sort(list, cmp)` | `list.sort(cmp)` | Yes, same parenthesization |
| `.stream().forEach(...)` | `.forEach(...)` | Yes |

## API 30+, Java 9+ (`List.of`, `Set.of`, `Map.of`)

| Pattern | Replacement | Auto-fix |
| --- | --- | --- |
| `Arrays.asList(...)` | `List.of(...)` | Yes, when every element is proven non-null, there are at most ten of them, a sole argument is no array but a fresh one (a one-dimensional primitive array, or one with at most two elements: `Arrays.asList(new String[]{"a", "b",})` counts two, see "Not supported"), and the list is only read (see "Not flagged by check (runtime behavior)") |
| `Collections.emptyList()` | `List.of()` | Yes, when the list is only read (same section) |
| `Collections.emptyMap()` | `Map.of()` | Yes, when the map is only read (same section) |
| `Collections.emptySet()` | `Set.of()` | Yes, when the set is only read (same section) |
| `Collections.singleton(x)` | `Set.of(x)` | Yes, when `x` is proven non-null and no array, and the set is only read (same section) |
| `Collections.singletonList(x)` | `List.of(x)` | Yes, when `x` is proven non-null and no array, and the list is only read (same section) |
| `Collections.singletonMap(k, v)` | `Map.of(k, v)` | Yes, when `k` and `v` are proven non-null and the map is only read (same section) |

## API 31+, Java 10+ (`List.copyOf`, `Set.copyOf`, `Map.copyOf`)

| Pattern | Replacement | Auto-fix |
| --- | --- | --- |
| `Collections.unmodifiableList(List.of(...))` / `Collections.unmodifiableList(List.copyOf(list))` | `List.copyOf(...)` | Yes, when the result is only read; any other argument is not reported (see "Not flagged by check (runtime behavior)") |
| `Collections.unmodifiableList(Arrays.asList(...))` | `List.of(...)` | Yes, when the `Arrays.asList` rewrite would be (at most ten proven elements, no array but a fresh one that is a one-dimensional primitive array or has at most two elements: `Collections.unmodifiableList(Arrays.asList(new int[]{1, 2, 3}))` -> `List.of(new int[]{1, 2, 3})`) and the list is only read (same section) |
| `Collections.unmodifiableMap(Map.of(...))` / `Map.ofEntries(...)` / `Map.copyOf(map)` | `Map.copyOf(...)` | Yes, when the map is only read; any other argument is not reported (same section) |
| `Collections.unmodifiableSet(Set.of(...))` / `Set.copyOf(set)` | `Set.copyOf(...)` | Yes, when the set is only read; any other argument is not reported (same section) |

## API 33+, Java 11+ (`String.isBlank`, `Collection.toArray(IntFunction)`)

| Pattern | Replacement | Auto-fix |
| --- | --- | --- |
| `.toArray(new Type[0])` | `.toArray(Type[]::new)` | Yes (skips multi-dimensional and annotated types) |
| `.strip().isEmpty()` | `.isBlank()` | Yes, when the receiver is proven to be a `String` (see "Proving a `String` receiver" below) |
| `.strip().length() == 0` | `.isBlank()` | Yes (including reversed `0 == ...` form), same receiver gate |
| `.strip().length() <= 0` | `.isBlank()` | Yes, same receiver gate |
| `.strip().length() != 0` / `> 0` | `!receiver.isBlank()` | Yes, same receiver gate |
| Reversed strip forms (`0 != ...` etc.) | `.isBlank()` or negated | Yes, same receiver gate |

## API 34+ (`String.formatted`: Java 15+, `Stream.toList`: Java 16+)

| Pattern | Replacement | Auto-fix |
| --- | --- | --- |
| `String.format("literal", args)` | `"literal".formatted(args)` | Yes, from Java 15 |
| `String.format("literal")` (single argument, a string literal whose decoded characters hold no `%`) | the literal directly | Yes, from Java 15 |
| `.collect(Collectors.toUnmodifiableList())` | `.toList()` | From Java 16. Yes, when the stream is proven to hold no null, the list is only read, and a local it initializes is written `var` or with the stream's own element type (see "Not flagged by check (runtime behavior)") |

## API 35+, Java 21+ (`getFirst`, `getLast`, `removeFirst`, `removeLast`)

| Pattern | Replacement | Auto-fix |
| --- | --- | --- |
| `.get(0)` | `.getFirst()` | Yes |
| `.get(size() - 1)` | `.getLast()` | Yes (receivers must textually match, and the receiver must be side-effect free) |
| `.remove(0)` | `.removeFirst()` | Yes, when the receiver is a `java.util.List` (see "Not flagged by check") |
| `.remove(size() - 1)` | `.removeLast()` | Yes, same gate (receivers must textually match, and the receiver must be side-effect free) |
| Any of the four inside a `try` (its block or its resources) whose catch clauses send `IndexOutOfBoundsException` and `NoSuchElementException` to different handlers: `catch (IndexOutOfBoundsException e)` or `catch (ArrayIndexOutOfBoundsException e)` alone, `catch (NoSuchElementException e)` alone, or `catch (IndexOutOfBoundsException e)` ahead of `catch (RuntimeException e)`. Also a call in a lambda, an anonymous class or a local class, record, enum or interface inside such a `try` (`lines.stream().map(line -> header.get(0) + line)`, `lines.forEach(...)`, `new Thread() { ... }.run()`, `class Printer { void print() { ... list.get(0) ... } }`), and one in a lambda or anonymous class passed beside a class literal that takes only one of the two (`assertThrows(IndexOutOfBoundsException.class, () -> list.get(0))`, `ArrayIndexOutOfBoundsException.class`, `NoSuchElementException.class`), or beside any of these in `assertThrowsExactly`, `RuntimeException.class` included, and one in a method whose annotation expects a type that takes only one of the two (`@Test(expected = IndexOutOfBoundsException.class)`, `@Test(expectedExceptions = {IllegalStateException.class, IndexOutOfBoundsException.class})`) | n/a | No, the check does not flag it: on an empty list the positional call throws `IndexOutOfBoundsException` and the rewrite `NoSuchElementException`, which another handler, or none, would take. A lambda or anonymous class may run inside the `try` it is written in, so it is refused too, a false negative for one that only runs later (`return () -> list.get(0);`). One clause taking both (`catch (RuntimeException e)`, `catch (IndexOutOfBoundsException \| NoSuchElementException e)`, also around a lambda), a nested `try` whose own clause takes both before the outer one is reached, a `try` with only a `finally`, a call in a catch block, and a lambda beside a class literal that takes both (`assertThrows(RuntimeException.class, ...)`) or neither (`String.class`), and a method annotated `@Test(expected = RuntimeException.class)`, are reported and fixed. A catch type and a class literal are read by their simple name, so a nested `Errors.IndexOutOfBoundsException.class` is refused too |

## Not supported

| Pattern | Reason |
| --- | --- |
| `Arrays.asList(new String[]{"a", "b", "c"})`, `Arrays.asList((new String[]{"a", "b", "c"}))`, `Arrays.asList(new int[][]{{1}, {2}, {3}})` and `Collections.unmodifiableList(Arrays.asList(new String[]{"a", "b", "c"}))`: a sole fresh array of references with three or more elements, parenthesized or not | Reported as a warning, never fixed: `Consider using 'List.of(...)' instead of 'Arrays.asList(...)'.` (`... instead of 'Collections.unmodifiableList(...)'.` for the wrapped form). `List.of` takes the array as its varargs array and copies it from three elements on, where `Arrays.asList` only views it. Two elements (`new String[]{"a", "b"}`) are kept without a copy, and a one-dimensional primitive array (`new int[]{1, 2, 3}`) is a single element of the list, so both are fixed. In the full fix run the redundant array creation fix first turns an unparenthesized `new String[]{"a", "b", "c"}` into `"a", "b", "c"`, which is then fixed as a literal list. The fixer, handed one directly, refuses it: `cannot rewrite: List.of would copy the elements the call only views, so the call is only a warning` |
| `Arrays.asList("a", "b", "c", "d", "e", "f", "g", "h", "i", "j", "k")` and `Collections.unmodifiableList(Arrays.asList(...))` around the same eleven elements: more than ten elements | Reported as a warning, never fixed, with the same messages and skip reason. `List.of` has fixed-arity overloads for up to ten elements only, so eleven go through its varargs overload, which copies the array `Arrays.asList` views. Ten elements are fixed |
| `.indexOf(str) != -1` and its five other comparison forms | `contains` takes the needle, not the comparison, so the edit restructures the expression rather than substituting a span |
| A call or comparison whose rewritten span crosses a line break (`list.size()\n== 0`, `Collections.sort(\n list\n)`) | the replacement would have to collapse lines, which can push the result past the line limit and contend with the formatting fixers; the reported-but-unfixed shapes include `.stream()` chains, zero-comparisons, `Collections.sort`, `String.format` and `findFirst().isPresent()` broken across lines |
| `r.get(r.size() - 1)` / `r.remove(r.size() - 1)` where `r` has side effects (`getList().get(getList().size() - 1)`) | the source evaluates `r` twice and `getLast()` evaluates it once, so the rewrite would change how many times the receiver runs |
| A receiver written inside grouping parens (`((List<?>) o).stream().findFirst().isPresent()`) | the receiver cannot be re-emitted with its grouping intact. Whitespace between the receiver and its `.` is fine (`list .size() == 0` is rewritten) |
| A rewrite that would discard a comment written inside the span it replaces | the comment has nowhere to go once the span collapses |
| An unqualified assertion whose enclosing class, or a class enclosing that one, declares or inherits a method named like the replacement (`static void assertNull(int code)` beside `assertEquals(null, value)`, or a `void assertNull(Object)` the class inherits from `Outer<Object>.Inner`) | the bare replacement would bind to that method rather than to JUnit's (JLS 15.12.1). A static `assertNull` on an interface the class implements is not inherited (JLS 8.4.8), so it does not block the fix |
| An unqualified assertion whose replacement needs a static import while the file statically imports anything from the other JUnit class (`import static org.junit.Assert.assertNotEquals;` beside `Assertions.assertEquals`), a single static import brings the replacement in from another class, or another static wildcard may declare the replacement and the file already calls it unqualified | the import would make two calls of one name bind to different classes, or move a call that binds elsewhere today |
| An assertion whose literal is not on the call's line (`assertEquals(` with `true,` and a multi-line `switch` on the lines below) | the rewrite drops the literal's argument from the call's own line |

Known limitation: the literal forms with three to ten elements (`Arrays.asList("a", "b", "c")` ->
`List.of("a", "b", "c")`) are fixed because a current JDK (27) and Android 36 keep the array a
fixed-arity `List.of` overload builds, with no copy. Older runtimes copy it: OpenJDK 11's
`List.of(e1, e2, e3)` copies its elements into a new array (as reported, not verified against the
JDK 11 sources), and Android releases whose `List.of` came from that code (API 30+) may do the same.
There the fixed code allocates one extra array of the element references.

## Proving a `String` receiver

The `replaceAll`, strip and `.equals("")` rewrites bind to `String`'s own methods, so they fire only
on a receiver the syntax tree and the classpath prove to be a `String`; one whose type is unknown is
refused. A receiver is proven when it is:

- a string literal or text block;
- a name with a written `String` type: a parameter, a local, a field (`this.label`, `holder.name`
  for a same-file `Holder`), an `instanceof` pattern (`o instanceof String s`), an explicit
  for-each variable (`for (String n : names)`) or an explicitly typed lambda parameter;
- a `var` local whose initializer is proven (`var t = "  "`, `var t = String.valueOf(value)`),
  a copy of another name included (`var t = text` for a `String text` parameter), which takes that
  name's type as javac gives it;
- a `var` for-each variable over a `String[]` or an iterable whose proven type gives `String` as its
  element through its `Iterable` supertype (JLS 14.14.2: `for (var s : names)` over a
  `List<String> names`, or over a same-file `class Names implements Iterable<String>`); a wildcard
  element (`List<? extends String>`) proves nothing, nor does an iterable that reaches `Iterable`
  through a raw type, whose element javac reads as `Object`;
- a cast to `String` (one bound only), `new String(...)`, or an element of a `String[]`;
- a `+` with a `String` operand (`(a + b).strip()` for `String a, b`), which concatenates whatever
  the other operand is (JLS 15.18.1);
- a call whose receiver's own type is proven and whose every candidate returns `String`: a classpath
  method read by reflection with the receiver's type arguments substituted (`map.get(k)` on a
  `Map<String, String>`, `getName()` in a `Thread` subclass, `super.toString()` through
  `java.lang.Object` when the class extends nothing), a same-file method, or both, a covariant
  override read at its own return type (`String source(T)` over `CharSequence source(T)` in
  `Derived<T> extends Base<T>`, `String subSequence(int, int)` in a `CharSequence` implementation).
  A bare call binds in the innermost enclosing class that has a method of that name (JLS 15.12.1),
  a private method or an interface's static method of a supertype not counting, and only failing one
  through the static imports.

An implicitly typed lambda parameter reads the type the functional interface the lambda targets gives
it (`names.replaceAll(name -> name.replaceAll("x", "y"))` resolves `name` to `String` through
`UnaryOperator<E>`), whether the lambda is assigned, cast, returned, passed as an argument, written
as an element of an array initializer written without `new T[]`, written as an arm of a conditional,
or nested in another lambda. An element of a `new T[]{...}` and an arm of a switch expression prove
nothing: neither hands the lambda a target down. A parameter the interface's method types without
its type variables reads that type under a wildcard target too, and its erasure under a raw one: with
`interface Sam<T> { Object m(String text, T value); }`, `text.replaceAll("x", "y")` is reported in a
raw `Sam` or a `Sam<?>` lambda, and so is `parts[0].replaceAll("x", "y")` in a raw or wildcard
lambda of a classpath `ArraySam<T>` whose method writes `String[] parts`.

Refused: a lambda parameter the interface's method types with one of its type variables, where the
target spells a wildcard for it or is raw, since the variable then binds to nothing this file can
name (`names.removeIf(n -> n.strip().isEmpty())`, where `removeIf` takes a `Predicate<? super E>`,
and `value.replaceAll("x", "y")` in a `Sam<? extends String>` lambda), a constructor argument, which
no reflection here reads (`new Thread(() -> run())`), an interface this file declares that leaves
more than one method abstract or inherits the one it leaves abstract, an annotation type, which no
lambda implements, an array type, which declares no method of its own however its element type
reads, a classpath interface whose one abstract method names a type absent from checkstyle's
classpath, a `var` local whose initializer is not proven (`var t = attr.getValue()`), and a call
into a supertype or a static-import owner that reflection cannot load (`name()` in
`extends UnresolvableBase`, `label()` with `import static com.nonexistent.Texts.label`,
single-member or on demand), since the unread class may declare it with another return type. A name
is refused where something the file does not show may bind it instead of the declaration it shows:
an `instanceof` or record pattern of the enclosing method, constructor, initializer or field
initializer declaring that name anywhere outside the scopes read (JLS 6.3.1, 6.3.2: an `if`'s
then-branch, an `&&`'s right operand, the statements after a negated `if` that cannot complete
normally, that `if`'s `else`, an `\|\|`'s right operand after a negated pattern, a conditional's
arm, a `while` body, a `for` body and update under its condition, the statements after a `while`,
`for` or `do` loop whose condition is false only when the pattern matches and that no `break`
leaves, and a `case` rule or statement group under its label's pattern, record components and guard;
a labeled statement introduces what its statement does unless a `break` of its label leaves it, and
a labeled `break` leaves such a loop only when its label sits outside the loop's body), or read in a
class body nested in such a scope, whose own member may hide the pattern, and a non-private field of
that name on a classpath supertype of a class the name is read inside, or any supertype nothing
resolves (see the table below). So is a receiver whose proof
would read more than 256 nested expressions (a chain of that many calls, or of `var` locals each
initialized by the last), or whose type spells out to more than 4096 characters (a type argument
that doubles at every supertype, `C1<T> extends C0<Map<T, T>>`). A simple type name is resolved the
way Java scopes it, a member type an enclosing class inherits from a classpath supertype included
(`Entry` inside a class implementing `Map`, `EnumDesc` inside an enum, and a package-private one
when the supertype is in this file's package, so `String` inside a subclass of a same-package class
declaring a package-private `String` is not `java.lang.String`), so a parameter type spelled like an
import is not mistaken for it.

A class this file's package declares in another file takes its simple name ahead of `java.lang` and
every on-demand import (JLS 6.4.1, 7.5.2), so the check looks for a `<Name>.java` source file beside
the file: where one sits and no single-type import names the JDK class, a receiver typed with that
name (`String text` beside `String.java`, `LinkedList list` beside `LinkedList.java` under
`java.util.*`), a class receiver (`String.format` beside `String.java`), and a call chain read
through that name (`properties.getProperty("key").length() == 0`, `.get(0)` or
`.indexOf("value") >= 0` beside `Properties.java`) are not the JDK's, and the rule is silent. So is
a `List.of`, `Map.of`, `Set.of`, `List.copyOf`, `Map.copyOf` or `Set.copyOf` replacement beside a
`List.java`, `Map.java` or `Set.java`, which the inserted import would shadow file-wide.

Known limitation: only a source file named `<Name>.java` in the checked file's own directory is
seen. A same-package class in another source root (`src/main/java` beside `src/test/java`, a
generated-sources directory), or a top-level class declared in a file named after another class,
still takes the name at compile time and is not looked for.

## Not flagged by check (assertions)

| Pattern | Reason |
| --- | --- |
| JUnit 4 3-arg call with the literal first (`assertEquals(null, "foo", result)`, `assertEquals(null, result, true)` with an `Object` `result`) | The first argument is the message, so `assertNull("foo", result)` would assert that `result` is null |
| `assertEquals`/`assertNotEquals` with `true`/`false` beside a `Boolean` (`assertNotEquals(true, boxed)`, `assertEquals(true, boxed)`, `Boolean.valueOf(s)`, a `var` local holding one, `(Boolean) x`) | `assertTrue`/`assertFalse` unbox it: `assertNotEquals(true, null)` passes while `assertFalse(null)` throws, and `assertEquals(true, null)` would fail with a `NullPointerException` instead of an `AssertionError` |
| ...beside a value that is not `boolean` (`json.get("k")` on a `Map<String, Object>`, an `Object` on either side of the literal, `int` or `String`, a type variable `T`) | `assertTrue(Object)` does not compile |
| ...beside a value whose type is not proven (a call or field of a class the classpath does not hold, a generic call such as `Objects.requireNonNull(boxed)`) | It cannot be shown to be `boolean` |
| ...beside `a & b`, `a \| b` or `a ^ b` unless each operand is proven `boolean` or `Boolean` (`p & boxed` and `boxed \| other` are reported), or beside `~a` | On `int` operands these are `int` |
| ...beside a conditional whose arms are both `Boolean` (`pick ? boxed : other`) | Its type is `Boolean` |
| ...beside a conditional with a parenthesized condition or arm (`(pick) ? flag : other`, `pick ? (flag) : other`) | Its arms are not read, so its type is not proven |
| ...beside a `switch` expression mixing `boolean` and `Boolean` results | Passed as an argument, a `switch` takes its target's type, so its `Boolean` result is not unboxed |
| A literal behind a cast (`assertEquals((Boolean) true, flag)`) | Not a literal |
| `Assert.assertEquals(null, value)` with `import org.junit.Assert;` beside a static on-demand import of a class that cannot be read (`import static com.nonexistent.Holder.*;`), or in a class whose supertype cannot be read (`extends com.nonexistent.Base`) | That class may declare a member type `Assert`, which would take the name, and the assertion rule reports only a JUnit holder it can prove. The class-receiver rules read such a name as the JDK class instead (see "Not flagged by check (receiver resolution)") |
| `Assert.assertEquals(null, value)` where a single static import brings in a member type named `Assert` (`import static com.example.Types.Assert;` beside `import org.junit.*;`) | The call binds to that member type. A static on-demand import of the same class beside `import org.junit.Assert;` does not take the name from the single-type import, and a single static import of a member type with another name (`com.example.ArraysHolder.Arrays`) takes nothing, so both of those calls are reported and fixed |
| An unqualified `assertEquals(null, value)` in a class extending an inner class of a generic class (`Sub extends Outer<Object>.Inner`) whose `Inner` declares `assertEquals` | The call binds to the inherited method. With no such method on `Inner`, the call is reported and fixed, as is `Assert.assertEquals(null, value)` there |

## Not flagged by check (receiver resolution)

The collection-shape rules (`contains`, `getFirst`, `getLast`, `removeFirst`, `removeLast`) only
fire when reflection can confirm the receiver's type actually declares the target method. Guessing
would rewrite to a method that does not exist.

`.remove(0)` and `.remove(size() - 1)` go further and require the receiver to be a
`java.util.List`. The method name alone is not enough: `Deque` declares `remove(Object)`, so
`pending.remove(0)` removes the *value* `0` while `pending.removeFirst()` removes the first
element, which compiles and silently differs. The erased signature alone is not enough either:
`java.awt.Container` and `javax.swing.DefaultListModel` both declare a positional `remove(int)`
without declaring `removeFirst()`, so gating on `remove(int)` emits a call that does not compile.
`List` is the only JDK interface that answers both halves, since `remove(int)` is positional there
by contract and `removeFirst()`/`removeLast()` are guaranteed at the API level this section
asserts. Asking the receiver rather than asking reflection for `removeFirst()` also keeps the rule
independent of the JDK Gradle runs on, where `List.removeFirst()` only exists from 21.

`.indexOf("x")` confirms the erased *signature* rather than the method name, because it retypes its
argument and so changes which overload the call selects: it requires `indexOf(int)`
(`indexOf(int, int)` for the 2-argument form). `List.indexOf(Object)` takes a `char` as a boxed
`Character` and answers `-1`, and `StringBuilder.indexOf(String)` stops compiling.

Both rules therefore also refuse a receiver they cannot resolve, where `getFirst`/`getLast` fall
open: a wrong `getFirst()` has no overload to land on and fails to compile, so it is loud rather
than silent.

| Pattern | Reason |
| --- | --- |
| Receiver whose type resolves to a type this file declares (or is otherwise off the checkstyle classpath) | Check does not fire: reflection cannot load the type, so the target method cannot be confirmed |
| Receiver variable typed with a same-file type that takes the JDK type's simple name where the variable's type is written, which is where that name is read, not at the call: a nested class of the enclosing class (`text.length() == 0` or `text.indexOf("xy") != -1` with a nested `static class String`, `items.get(0)` with a nested `static class List`), a type parameter (`<String extends CharSequence> boolean empty(String text)`, `<List extends ArrayList<String>> String first(List items)`), or a local class declared earlier in the same method (`class String {}` then `final String s = new String(); s.equals("")`) | Check does not fire: the simple name binds to that declaration, not to `java.lang.String` or `java.util.List` (JLS 6.4.1) |
| A static call whose qualifier names a type this file nests in the enclosing class (`String.format("a %s", value)`, `Collections.emptyList()`, `Collections.sort(names)`, `Collections.unmodifiableList(...)`, `Arrays.asList("a", "b")`, `.collect(Collectors.toUnmodifiableList())`, each beside a nested class of that name), or a variable of that name (`Object text(Helper String, Object value)` then `String.format(...)`, likewise a parameter named `Collections`, `Arrays` or `Collectors`) | Check does not fire: the nested class shadows the import or `java.lang` type (JLS 6.4.1) and a variable obscures it (JLS 6.4.2), so the call is not the JDK method |
| The same uses where the same-named type is not in scope: declared nested in a sibling class (`static class Other { static class String {} }` beside the method in `Holder`), a local class in another method (`class String {}` in `declares()`, `s.equals("")` in `m`), a local class declared later in the same method than the use (JLS 6.3), or a nested type with a different name (`Text`, `Grid`, `Lists`, `Sorter`, `Wrapper`, `Lister`, `Gatherers`) | Not this table: reported and fixed as usual, the collection rewrites where the result is only read (`s.isEmpty()`, `"a %s".formatted(value)`, `items.getFirst()`, `List.of().size()`, `names.sort(null)`, `List.of("a", "b").size()`, `names.stream().filter(Objects::nonNull).toList().size()`), and `.indexOf("xy") != -1` is reported but not fixed like any other `contains` form |
| A record component typed by a member type of its record named like the JDK type, or one the record inherits from an interface it implements, in the file or on the classpath (`record R(String text) { static class String {...} }`, `record Entry(String text) implements Named` with `class String` on `Named`): read bare, as `this.text` beside a parameter of that name, through a `var` copy, in a compact constructor, through the accessor (`entry.text().equals("")`), with a second component, an annotation or a type parameter on the record, and in a nested or local record | Check does not fire: a record's member types are in scope in its header (JLS 6.3), so the component's type is that member. Reported and fixed as usual: a member type with another name (`Text`), a `String` nested one level deeper (`Holder.String`), a local `class String` in a method, a component written `java.lang.String`, an implemented interface without the member, and `text.length() == 0` beside an interface nothing resolves (`implements com.nonexistent.Named`). `text.equals("")` there is not reported, since `String` is not proven |
| `String` inside a class extending an inner class of a generic class whose inner class declares a member type `String`, however the supertype is written: `Outer<Object>.Inner`, raw `Outer.Inner`, `Outer<Object>.Mid<Object>.Inner`, `Outer.Mid<Object>.Inner`, simply `Inner` from a subclass of `Outer<Object>`, or a classpath one (`LibOuter<Object>.StringInner`); likewise `Arrays.asList(...)` where the classpath inner class declares a field named `Arrays` | Check does not fire: the member type (or field) is inherited whatever type arguments the qualifier carries. Reported and fixed as usual: an inner class declaring `Text` instead, a `String` only the outer class declares (an inner class's supertype does not inherit from its enclosing class), a qualifier class nothing resolves (`extends com.nonexistent.Outer<Object>.Inner`), a classpath inner class without the field (`LibOuter<Object>.Inner`), an outer `String` field read there, and a same-file inherited `String name()` (`name().equals("")`) |
| `.equals("")` on a call inherited from an inner class of a generic class returning the outer class's type variable (`value()` in `Sub extends Outer<String>.Inner` with `T value()`, same-file or a classpath `LibOuter<String>.Inner`) | Check does not fire: the qualifier's type arguments are not read as binding the inherited method's return type, so it is not proven `String` |
| `Arrays.asList`, `Collections.emptyList()`, `.collect(Collectors.toUnmodifiableList())` or `String.format` where the name is bound by something other than the JDK class: a single-type import of another class of that name, loadable or not, a `java.` package other than the JDK class's own included (`import com.example.ArraysHolder.Arrays;`, `import com.nonexistent.Collectors;`; the import must name exactly `java.util.Arrays`, `java.util.Collections`, `java.util.stream.Collectors` or `java.lang.String`), a single static import of a member type or a field of that name, or one whose owner cannot be read (`import static com.nonexistent.Holder.Arrays;`), a static on-demand import of a class declaring a visible field (classpath or same file) or a member type of that name, or of a class that cannot be read (`import static com.nonexistent.Holder.*;`), which may bring in such a field, and a field obscures the type even beside a single-type import of it (JLS 6.4.2), a type on-demand import of a class declaring that member type, a type on-demand import of a package nothing resolves with no JDK import of the name (`import com.nonexistent.*;`), or a `<Name>.java` beside the file (`Arrays`, `Collections`, `Collectors`, `String`) | Check does not fire: that declaration takes the name (JLS 6.4.1, 7.5). Reported and fixed as usual: a JDK single-type import beside a type or static on-demand import that also supplies the name, or beside a `<Name>.java` (a single-type import wins), `java.util.*` beside an unresolved `com.nonexistent.*`, a static on-demand import of a class whose field of that name is private. A JDK call inside a call to a sibling `Collections.java` (`Collections.unmodifiableList(Arrays.asList("a", "b")).size()`) is not reported either: the wrapper is not the JDK's, so it does not collapse, and the list is handed to a method that may mutate it (see "Not flagged by check (runtime behavior)"); the fixer reads the same sibling files and finds nothing to rewrite there |
| `Collections.emptyList()`, `emptyMap()`, `emptySet()`, `singleton*`, `unmodifiable*` or `Arrays.asList` where the replacement's `List`, `Map` or `Set` would not be `java.util`'s at the call: a single-type import of another class of that name (`import java.awt.List;`), an on-demand import of a package holding one (`import java.awt.*;`, unless a single-type import of `java.util.List` beats it), a static import of a field of that name, or a nested class, parameter or type parameter of that name in scope | Check does not fire: the rewrite would name that class or variable, or its inserted `java.util` import would collide with the single-type one (JLS 7.5.1). A replacement through a name that is still free is reported as usual where the result is only read (`Collections.emptyMap().size()` beside `import java.awt.List;` becomes `Map.of().size()`) |
| `get(0)` on a name an `instanceof` pattern binds anywhere in the file, outside the scopes read (see "Proving a `String` receiver"): a pattern in another method beside a `var` local of the same name (`var m = List.of("a")`), a pattern whose scope is not modelled (a `do` body, the statements after a loop a `break` may leave), a record pattern's `var` component of a generic record whose pattern writes no type arguments (`o instanceof Box(var m)` on a `record Box<T>(List<T> m)`), which javac infers, or a read inside a class body nested in a scope the pattern governs (`if (o instanceof List<?> m) return new Object() { final Map<Integer, String> m = ...; Object first() { return m.get(0); } };`) | Check does not fire: there the name may be the pattern or what its reads cannot tell apart, and a member of the nested class may hide it (JLS 6.4.1). A false negative where the pattern is a `List`. The same `var` local is reported once no pattern of its name is in the file. Inside the scopes read, the pattern's type decides: `if (o instanceof List<?> m) return m.get(0);`, `o instanceof List<?> m && m.get(0) != null`, `if (!(o instanceof List<?> m)) return null; return m.get(0);`, `case List<?> m -> m.get(0)`, a record component (`o instanceof Box(List<String> m)`), a record pattern's `var` component typed from the component the same-file record declares (`o instanceof Box(var m)` on a `record Box(List<String> m)`, `Box<String>(var m)` on a `record Box<T>(List<T> m)`), the statements after a `while`, `for` or `do` loop whose condition `!(o instanceof List<?> m)` no `break` escapes (a loop whose whole body is `break;` is escaped, so `items.get(0)` after `while (!(o instanceof List<?> items)) break;` reads a `Box items` field and is not reported), a `for` body under `o instanceof List<?> m`, `m.get(m.size() - 1)`, `s.indexOf("ab") >= 0` on a `String s` pattern, a capitalized `List<?> List` pattern, a read in a lambda, and a `List` pattern hiding a `Map` field are reported (the `indexOf` one is left for a manual fix, like every `indexOf` comparison) and the rest fixed, while a `Map` pattern (`if (o instanceof Map<?, ?> m) return m.get(0);`, the same after a negated early return, in a `case` or as a record component, also hiding a `List` field) and a `StringBuilder` pattern are not. The other receiver gates read a pattern in scope the same way: `m.remove(0)` and `m.remove(m.size() - 1)` on a `List` pattern (from API 35), `m.size() == 0` on a `List` pattern, `s.indexOf("a")` and `s.length() == 0` on a `String` pattern, and `sb.length() == 0` on a `StringBuilder` pattern (from API 35) are reported and fixed. `m.remove(0)` on a record pattern's `var` component is not, a false negative: the `java.util.List` gate of `remove(0)` does not type a `var` component |
| `get(0)`, `get(size() - 1)` or `remove(0)` on a name a pattern binds while a `List<String>` field has that name (`if (!(o instanceof Map<?, ?> value)) return null; return value.get(0);`, the same in scope), on a capitalized pattern name read as a type (`Map<?, ?> List` then `List.get(0)` / `List.remove(0)`), or at the start of a call chain (`items.subList(0, 1).get(0)` where a pattern `Grid items` hides `List<String> items`) | Check does not fire: where the pattern is in scope it hides the field (JLS 6.4.1), so the receiver is the pattern's type, which need not have `getFirst` or `removeFirst`. Where the pattern is not in scope, any pattern of that name in the enclosing method, constructor, initializer or field initializer is enough, a false negative where the pattern is itself a `List`; where it is in scope, a `List` pattern is reported and fixed. The field read in another method, beside a pattern of its name there, is reported and fixed (`value.getFirst()`) |
| `List.get(0)` where `List` is a field a single or on-demand static import brings in (`import static com.example.Statics.List;`) | Check does not fire: the field obscures the type (JLS 6.4.2), and its own `get` has no `getFirst`. `items.get(0)` on a `List<String>` parameter beside that import is reported and fixed |
| `get(0)` on a name a local of an earlier `case` statement group declares while a `List<String>` field has that name (`case 1: Box names = new Box(); break; case 2: names = new Box(); return names.get(0);`) | Check does not fire: a switch block's local stays in scope in every later statement group (javac), so the name is the local. A local of a switch rule (`case 1 -> { ... }`) or of a block inside a group is out of scope there and leaves the field |
| `Items.get(0)` or `Items.get(Items.size() - 1)` where `Items` is a classpath member type a single static import brings in (`import static com.example.Statics.Items;`) | Check does not fire: the name is that class, whose static `get` is not a `List` method, rather than a variable whose type is not written down, so `getFirst`/`getLast` do not fall open on it (JLS 6.4.1) |
| The class-receiver rules (`Collections.sort`, `Collections.unmodifiableList(Arrays.asList(...))`, `.collect(Collectors.toUnmodifiableList())`, as well as `Arrays.asList`, `Collections.emptyList()` and `String.format`) inside a class whose supertype nothing resolves (`extends com.nonexistent.Base`) | Not this table: reported and fixed as usual, since an unresolved supertype is not taken to declare a member type named like a JDK class |
| `length() == 0` on a `var` copy of an outer field, one or two hops long, read in an inner class declaring `class String`, on a `var` copy of an `instanceof String text` pattern read after a local `class String`, and on `this.text` read after a local `class String` beside an `Object text` parameter | Not this table: reported and fixed, since the copy takes the type its source was declared with. A `var` copy of, or `this.` read of, an inherited field whose type an outer class's member `String` names is not reported |
| An enum constant of an enum this file declares: bare inside the enum (`A.get(0)`), qualified (`Mode.A.get(0)`), statically imported by a single or on-demand import (`dim.get(0)`), or copied into a `var` local | Check does not fire: the constant's type is its enum (JLS 8.9.1), which reflection cannot load, so `get(0)` is the enum's own method. A constant statically imported from a classpath enum is read by reflection, so `plain.indexOf("x")` becomes `plain.indexOf('x')` when its enum declares `indexOf(int)`, and `plain.indexOf("xy") != -1` is reported when it declares `contains` and not when it lacks it. A local of the constant's name hides the import and is read instead (`final var warm = names` then `warm.get(0)` is reported) |
| A statically imported enum constant read inside a class that has, directly, through a same-file supertype or through an enclosing class, a supertype this file does not declare, an anonymous class's `new` type included (`plain.indexOf("x")` in `extends PlainFieldBase`, a classpath class whose `StringBuilder plain` javac reads instead, or in `extends com.nonexistent.Base`) | That supertype may pass down a field of that name, which shadows the import (JLS 6.4.1), and its fields are not read, so the name is read like any name whose binding the file does not show: the rules that confirm the receiver's method (`indexOf` to a `char`, `remove`) do not fire, and `getFirst`, `getLast` and `contains` fall open as described above. A constant of an enum this file declares is never reported there either, since its enum cannot be loaded. Same-file supertypes alone pass nothing down from outside, so `plain.indexOf("x")` in `Leaf extends Base implements Named, Sized` or in `new Base() { ... }` is still reported |
| `super.label` where the nearest supertype declaring `label` gives it a type nothing resolves, while one further up declares a `String label` (`Leaf extends Middle extends Base`, with `Label label` on `Middle`), in a class or an enum constant's body | Check does not fire: `super.label` reads the nearest declaration (JLS 15.11.2), whose type is unknown. With a resolvable type on `Middle`, that type is the one read |
| Bare name receiver whose type is not written down: a `var` local, an implicitly typed lambda parameter, a name nothing in the file binds | `getFirst`/`getLast`/`contains` are checked against the type its initializer or target type proves, and not reported when that type lacks the method (`var m = Map.of(0, "a")` then `m.get(0)` or `m.get(m.size() - 1)`, `var sb = new StringBuilder("ab").append('c')` then `sb.indexOf("a") >= 0`, `m.get(0)` in a `Function<Map<Integer, String>, String>` lambda). A proven type this file declares, or a type variable (the parameter of a lambda passed to a generic method, `apply(list, l -> l.get(0))` for `<T> void apply(T value, Function<T, String> f)`), is not reported either, a false negative where it is a `List`. A `var` local (in a block, a `for` init, a for-each or a resource) whose type nothing proves is not reported: `var m = flag ? new HashMap<>() : new TreeMap<>()`, `Collections.<Integer, String>emptyMap()`, `List.of("a")` naming a homonym of a JDK class beside the file, a copy of a field inherited from a supertype this check cannot read, a call into such a supertype, and `for (var row : rows)` over an iterable that gives no exact element type (`List<? extends List<String>>`, a raw `List`, an unproven iterable), a false negative where the element is a `List`. Over a `List<List<String>> rows` the element is proven, so `row.get(0)` is reported and fixed, while over a `List<Map<Integer, String>> rows` it is not. An implicitly typed lambda parameter (`l -> ...`, `(l, m) -> ...`, `(var l) -> ...`) whose target nothing proves, and a name nothing in the file binds (a field inherited from such a supertype), fire anyway: the type is unknown rather than known-unsuitable, so the rule falls open. `remove`/`indexOf`/`size() == 0` do not fire on any of these, proven or not: they read only a type the declaration writes or copies from a typed name (`var copy = names`), and an unknown type cannot show the overload they would bind to exists. A false negative for a proven `List` (`var l = new ArrayList<>(source).subList(0, 1)` then `l.remove(0)`) |
| Call receiver whose return type cannot be read: a method of a class beside the file (`registry.grid().get(0)`, several links deep, inherited as `grid().get(0)`, or statically imported as `make().get(0)`), a chain through a JDK-named class beside the file (`properties.getProperty("key").get(0)` beside `Properties.java`), a method returning a member type this file declares (`box().get(0)`), or a type variable read at its erasure `Object` (`Objects.requireNonNull(list).get(0)`, `map.get("key").get(0)`) | `getFirst`/`getLast`/`contains` do not fire: the callee may return a type that lacks the method. A call whose return type is read is reported: a JDK method through reflection, one link or several (`list.subList(0, 2).subList(0, 1).get(0)`, `text.strip().indexOf("key") >= 0`), and a method this file declares or a statically imported JDK method at the type it is proven to return (`names().get(0)` for `List<String> names()`, `synchronizedList(list).get(0)`) |
| Receiver that resolves to anything but a `java.util.List` (`Deque`, `Set`, `Collection`, and the positional-but-not-a-`List` `java.awt.Container` and `javax.swing.DefaultListModel`) | `remove` does not fire: the rewrite would either select a different overload or name a method the receiver does not declare |
| Receiver that resolves but declares no `indexOf(int)` (`List`, `StringBuilder`) | `indexOf` does not fire: the rewrite would select a different overload |
| `.indexOf("x")` with three or more arguments | Check does not fire: no `char` overload of that arity is confirmed |
| `.indexOf` of a one-character literal spelled with a unicode escape and more, such as a backslash written as a unicode escape before an `n` | Check does not fire: javac reads the char literal copied from it as one character, but checkstyle's lexer does not, so the rewritten file would no longer parse |
| `.equals("")` on a receiver that is not a `String` (`StringBuilder`, `StringBuffer`, `CharBuffer`, `CharSequence`, `List`, `Map`, `Optional`), or is not proven to be one ("Proving a `String` receiver") | Check does not fire: `equals("")` is only true for a `String`, so on an empty `StringBuilder` it is `false` where `isEmpty()` is `true`. A field read through a same-file variable (`other.name.equals("")`) and a same-file call returning `String` (`getName().equals("")`) are proven and reported |
| `.replaceAll`, a strip form or `.equals("")` on a name an `instanceof` or record pattern of the enclosing method declares, beside a `String text` field: in a scope the pattern governs, where it hides the field (`if (!(value instanceof Doc text)) return;` then `text.strip().isEmpty()`), outside every scope read (after an unrelated `if (o instanceof Doc text) { ... }` whose then-branch completes), or in a class body nested in such a scope that declares its own `text` (`if (value instanceof String text) return new Object() { final Doc text = ...; ... text.strip().isEmpty() ... };`) | Check does not fire: in scope the receiver is the pattern, and `Doc` has no `isBlank`; outside, any pattern of that name in the enclosing method, constructor, initializer or field initializer is enough to refuse, since the read may be either. A `String` pattern in a scope read is reported (`value instanceof String text && text.strip().isEmpty()`, and the same after `if (!(value instanceof String text)) return;`) |
| `.replaceAll`, a strip form or `.equals("")` on an outer variable read inside a class whose classpath supertype has a non-private field of that name, or whose supertype nothing resolves (`text.strip().isEmpty()` in `Inner extends DocField`, with `protected Doc text` on the classpath class `DocField`, or in `Inner extends UnresolvableBase`) | Check does not fire: the inherited field shadows the outer variable (JLS 6.4.1), and nothing in the file shows it. An outer name the classpath supertypes do not declare is reported (`label.strip().isEmpty()` in the same `Inner`) |
| `.replaceAll` or a strip form on an intersection cast (`((String & Comparable<String>) value).strip()`) | Check does not fire: a cast with more than one bound is not read as any one of them |
| `.replaceAll` on a written type that is not `String`, such as a type this file declares with a `replaceAll` of its own, or on a bare or `this`-qualified call to a method this file declares returning one (`text().replaceAll(...)`) | Check does not fire: only `String`'s `replaceAll` is known to mean what `replace` does. A bare or `this`-qualified same-file call is read through its declared return type, so one returning `String` is still reported |
| `.strip().isEmpty()` and the other strip forms on a receiver that is not a `String` or cannot be shown to be one: a type this file declares (`value.strip()` for a `Text value`, a `Text` constant), a bare or `this`-qualified call to a method this file declares returning one (its own, a record component's accessor or one inherited from a same-file supertype) | Check does not fire: only `String`'s `strip` and `isEmpty` are known to mean what `isBlank` does, and a receiver whose type is written somewhere the check does not read could be anything. A field read through a same-file variable (`holder.name.strip()`), an array element, a cast and `new String(chars)` are proven and reported, and so is a `var` local whose initializer is proven; an implicitly typed lambda parameter is not |
| `.replaceAll` or a strip form on a call that is not shown to return `String`: one made on a receiver whose type nothing resolves (`attribute.getValue().replaceAll(...)`, `holder.source().strip()`, `h.source().strip()` on a lambda parameter), a same-file call reached at an arity only its varargs or receiver parameter admits (`template()`, `template("a")` or `template("a", "b")` for `Template template(String... parts)`, `label()` for `Text label(Row this)`), or a `super`-qualified call to a same-file supertype's method (`super.source()` for `Text source()`) | Check does not fire: the rewrite binds to the returned type's own method, which need not exist, so `h.source().isBlank()` would not compile. A varargs parameter takes any number of arguments from none up and a receiver parameter takes none, so a same-file method is matched at every arity it admits, and a `super` call is read through every same-file supertype of the enclosing type. A same-file method returning `String` at any of those arities, and a `super` call no supertype declares (`super.toString()`), are still reported |
| `.replaceAll` or a strip form on a bare, `this`-qualified or `super`-qualified call to a method inherited from a supertype this file does not declare that returns anything but `String` (`text().replaceAll(...)` in `Leaf extends DocSource`, with `Doc text()` on the classpath type `DocSource`): the class's own supertype or one reached through a same-file supertype, an enclosing class, an anonymous class's `new` type or an implemented interface's default method, protected and static methods included | Check does not fire: reflection reads the inherited method's return type, and `Doc` need not have `replace` or `isBlank`. A bare call binds in the innermost enclosing class with a method of that name, of any arity (JLS 15.12.1), where those methods are read beside the same-file ones, so a same-file `String text(String)` does not make `text(5)` reportable beside an inherited `Doc text(int)`, and a nested class's inherited `text()` hides an enclosing class's `String text()`. A same-file override narrowing such a method's return type to `String` overrides it, the same parameter types, and is reported. An inherited method of another arity is not read, so `text("a", "b")` with a same-file `String text(String, String)` is reported |
| `.replaceAll` or a strip form on a bare, `this`-qualified or `super`-qualified call to a method inherited from a supertype this file does not declare that returns a type variable not shown to be `String`: one the supertype binds to another type (`value()` in `Docs extends Source<Doc>`, `get(0)` in `extends ArrayList<Template>` with `Template` a same-file class, `get()` in `ThreadLocal<Doc>`, `AtomicReference<Doc>` or `WeakReference<Doc>`, `get("k")` in `HashMap<String, Doc>`), to a type parameter nothing binds (`get(0)` in `Bounded<T extends Doc> extends ArrayList<T>`), through a same-file supertype (`Substituted extends Base<Doc>`), or one no argument binds: a diamond anonymous class (`new ArrayList<>() { ... }`) or a method's own type variable (`invokeAny(tasks)` in an `AbstractExecutorService` subclass) | Check does not fire: the call returns what the variable is bound to, and `Doc.replace` or `Template.isBlank` need not exist. A type argument naming a same-file type, a type parameter or nothing at all is never read as `String`. The inherited method also hides an enclosing class's method of that name, so a `String get(int)` around `Inner extends ArrayList<Doc>` does not make `get(0)` reportable |
| `.replaceAll` or a strip form on a bare call no enclosing class declares that a static import brings in returning anything but `String`: a method's own type variable (`requireNonNull(doc)` with `java.util.Objects.requireNonNull` imported), or another type (`create()` with `DocSource.*` imported and `static Doc create()` on `DocSource`) | Check does not fire: the call binds to the imported method (JLS 15.12.1), whose type variable is inferred from the argument or target, which is not read, so even `requireNonNull(text)` on a `String` is not reported. A class's own method of that name hides the import and is read instead, so `requireNonNull(value)` beside a same-file `String requireNonNull(Object)` is reported, while a call imported from a class reflection cannot load is not, since that class may declare it with another return type |
| `.replaceAll` or a strip form on a bare call to a method a supertype declares but a subtype does not inherit, a same-file private method or an interface's static method, same-file or classpath (`make()` in `Inner extends Base` with `private String make()` on `Base`, or in `Inner implements Maker` with `static String make()` or `private String make()` on `Maker`), beside an enclosing class's `Doc make()` | Check does not fire: neither is a member of the subtype (JLS 8.4.8), so the call binds to the enclosing class's method, whose `Doc` has no `replace` or `isBlank`. An enclosing `String make()` there is reported, and so are a superclass's static method, which is inherited, and a class's or interface's own private or static method |
| `.replaceAll` or a strip form on a bare, `this`-qualified or `super`-qualified call whose nearest same-file class returns `String` at the call's arity while a supertype further up declares an overload of that arity that does not (`text("k").replaceAll(...)` in `Leaf extends Derived`, with `String text(int)` on `Derived` and `Doc text(String)` on `Base`) | Check does not fire: the call may bind to the overload further up, since every level's overloads at that arity are read, and `Doc.replace` would not exist. A supertype's method is dropped only when a nearer level declares the same parameter types naming the same types from both declarations, which overrides it, so a covariant override (`String text(String)` over `CharSequence text(String)`, also typed by a same-file class or an enclosing class's type variable both levels see) is read at its most derived return type and still reported, as is a call whose every level returns `String`. A record component's accessor is read beside an overload whose varargs parameter takes no argument too, so `text()` on `record Labelled(Doc text)` with `String text(String... parts)` is not reported, while on `record Named(String text)` it is |
| `.replaceAll` or a strip form on a bare call whose nearest same-file class declares parameter types spelled like a supertype's method's but naming different types: the class's own type variable (`String text(T)` in `Derived<T extends CharSequence> extends Base<Integer>` beside `Doc text(T)` on `Base<T>`), or a member type each level nests under one simple name (`String text(Key)` beside `Doc text(Key)`, each `Key` its own class's) | Check does not fire: the spelling alone does not show an override, so both methods are read and the call may bind to the supertype's (`text(5)` selects `Base.text(Integer)`), whose `Doc` has no `replace` or `isBlank`. Each parameter type has to name the same type from both declarations: the same type parameter, the same same-file class or the same classpath class; a name nothing resolves is never taken to be the same. A real override typed by a type variable the hierarchy passes through is read as one and reported (`String source(T)` in `Derived<T> extends Base<T>` over `CharSequence source(T)`), while a generic method's own type variable is never proven, so `<U> String label(U)` over `<U> CharSequence label(U)` is not |
| `.replaceAll` or a strip form on a bare call whose nearest same-file class declares parameter types spelled like a supertype's method's while either declaration sees a supertype this file does not declare, through its own class, a same-file supertype of it, or a class enclosing either (`String text(Entry)` in `Derived extends Base implements Map<String, String>` beside `Doc text(Entry)` on `Base`, with `KeyStore.Entry` imported), an enum included | Check does not fire: a member type that supertype declares (`Map.Entry`, and `Enum.EnumDesc` in an enum) is in scope there under its simple name and shadows an import, a same-file type or a type variable of that name further out, which nothing in this file can see, so the two methods may be overloads and the call may bind to `Base.text`, whose `Doc` has no `replace` or `isBlank`. The member types a classpath supertype brings in are read by reflection, so a real covariant override is reported when no such member type shadows its parameter types (`String source(String)` over `CharSequence source(String)` in `Derived extends Base implements Runnable`) |
| `.replaceAll` or a strip form on a bare call whose same-file overloads at the call's arity disagree on the return type (`text(1).strip()` with `Text text(int)` and `String text(String)`) | Check does not fire: the overload the call selects is not resolved, so unless every overload of that arity returns `String` the receiver may be another type, and `text(1).isBlank()` would not compile. Overloads that all return `String`, or one of another arity, are still reported |
| `.trim().isEmpty()` | Check does not fire: `trim` strips every char up to U+0020 while `isBlank` tests for whitespace, so a string of only U+0001 or only an em space (U+2003) answers differently, and `isEmpty` is already the specific call |
| `.trim().length() == 0` and the other comparisons on a receiver whose type cannot be resolved (`getText().trim()`, `obj.name.trim()`, `(a + b).trim()`) | Check does not fire: the `isEmpty` rule confirms the receiver declares it, as for any `length()` comparison |
| `.indexOf("\u0027")`, and the same shape for `\u005C` | Check does not fire: JLS 3.3 translates a unicode escape before tokenization, while checkstyle's lexer leaves it as written, so copying the escape into `'...'` hands javac `'''` or `'\'` and neither closes. Only these two characters are affected, and only in the unicode spelling: an octal escape is decoded with the token rather than ahead of it, so `.indexOf("\47")` still becomes `.indexOf('\47')`, and `.indexOf("\u0041")` still becomes `.indexOf('\u0041')` |

## Not flagged by check (single-argument `String.format`)

`String.format(value)` is not the identity: with nothing to substitute the format string is still
processed, so `String.format("%n")` yields a line separator and `String.format("50%% off")` yields
`50% off`. Only an argument the check can read and show to carry no conversion is reported.

The literal is decoded before the `%` is looked for, because a `%` can be spelled as an escape that
a scan of the source text does not see: `"\045"` is an octal `%`, and `"\u0025"` is a unicode one.
Escapes that decode to anything else are no reason to refuse, so `String.format("a\n")` is the
identity and is reported.

| Pattern | Reason |
| --- | --- |
| `String.format("%n")`, `String.format("50%% off")`, `String.format("%")` | the literal spells a conversion, so handing back the literal changes the result (or stops it throwing) |
| `String.format("50\045 off")`, `String.format("\u0025")` | the escape decodes to a `%`, which is a conversion however it is spelled |
| `String.format("\z")` | the escapes do not decode, so the characters cannot be read; no parseable file can carry one, since the lexer rejects it first |
| `String.format(fmt)`, `String.format(obj.toString())`, `String.format((String) obj)`, `String.format(a + b)` | a non-literal argument cannot be read at all, so it can never be shown to carry no conversion |
| `String.format("""...""")` | a text block is a different token, and is refused with the rest |
| `String.format` of a literal whose `%` is an octal escape begun by a backslash written as a unicode escape | javac translates the unicode escape first, so the backslash still begins the octal escape and the literal holds a `%` |

## Not flagged by check (`replaceAll` replacement)

`replaceAll` reads its replacement as a template, where `replace` inserts it as written: a `\`
escapes the next character and `$n` inserts group `n`. Only a replacement whose characters can be
read and whose template can be spelled for `replace` is reported.

| Pattern | Reason |
| --- | --- |
| A replacement that is not one literal: a variable, a constant, a call, a cast, a ternary, `null`, a parenthesized literal, or a concatenation with anything but literals | its characters cannot be read, so a `\` or `$` in it cannot be ruled out |
| A text block or a concatenation of literals that spells a `\` or `$` (`"a" + "\\$"`) | an escape can span the operands, which no single operand's rewrite can see |
| A replacement `replaceAll` throws on: `$` last or before anything but a digit (`"a$"`, `"$a"`, `"$$"`), `${name}`, a group above 0 (`"$1"`, `"$10"`), or a `\` last (`"a\\"`), however each is spelled | `replace` would return a value where `replaceAll` throws |

## Not flagged by check (runtime behavior)

The collections the API 30+, 31+ and 34+ rules rewrite to are not drop-in replacements. `List.of`,
`Set.of`, `Map.of` and the `copyOf`s throw `NullPointerException` on a null element, key or value
and on a null query (`contains(null)`). They throw `UnsupportedOperationException` on every
mutation, including the ones `Arrays.asList` supports (`set`, `sort`) and the no-ops the empty and
singleton collections accept (`Collections.emptyList().clear()`). They copy where
`Arrays.asList(array)` and `Collections.unmodifiableList(list)` are views, and `List.of()` is one
shared instance where `Arrays.asList()` is a new one. `Stream.toList()` in turn accepts a null
element and a null query that `Collectors.toUnmodifiableList()` throws on. So a rewrite is reported,
and fixed, only where it keeps what the code does:

- Every value it stores is proven non-null: a literal (`"a"`, `'a'`, `1`, `1L`, `1.5f`, `1.5`,
  `0xFF`, `-1`, `true`, `false`, a text block), `this` or `Outer.this`, a class literal, a `new`
  object or array, a lambda or method reference under a cast, an operator's result (`"a" + s`,
  `n + 1`, `n > 1`, `!flag`, `++i`, `o instanceof String`, `text += "x"`, also over an operand of
  unknown type), a value of a primitive type (an `int` parameter or field, `s.length()`,
  `Double.NaN`), a conditional both of whose arms are, a `switch` expression whose every arm is a
  proven value or a `throw` (`switch (code) { case 1 -> "a"; default -> "b"; }`), a cast of one, a
  constant (`static final String CONSTANT = "c"`, also initialized to `1 > 0 ? "a" : "b"`,
  `"a" + 1`, `"a" + 'c'`, `"a" + 1.5F`, `"a" + (1 - 2)`, `"a" + (int) 1.5`, a text block or another
  constant, qualified or not (`Names.FIRST`, `"a" + Integer.MAX_VALUE`), an interface's or
  annotation's field with no `final` written (`String FIRST = "f";`, implicitly `final`, JLS 9.3), a
  classpath one such as `JarFile.MANIFEST_NAME`), an enum constant read outside the body of its enum
  (`TimeUnit.SECONDS`, `Color.RED`, `Thread.State.NEW`, a statically imported `A` in another class of
  the file), a local never assigned again whose value is proven (`final var local = "x"`, or
  `var local = "x"` left effectively final; `++count` leaves an `Integer count = 1` proven), a type
  pattern's variable never assigned again (`o instanceof String text`), a record pattern's component
  of a primitive type (`o instanceof Size(int w, var h)`), or `String.valueOf(...)`,
  `String.join(...)` and `Integer.valueOf(...)`.
- A sole argument of `Arrays.asList`, `Collections.singletonList` or `Collections.singleton` is
  proven to be no array, since `List.of(array)` and `Set.of(array)` spread it into its elements.
  `Arrays.asList` also takes an array created right there, which nothing else holds: one whose
  elements are proven (`new Object[]{"a", "b"}`), or a one-dimensional primitive array
  (`new int[]{1, 2}`, `new int[3]`), which is one element of either list.
- The result is only read: a discarded statement (`Arrays.asList("a", "b");`, in a block or as the
  unbraced body of an `if`, `else` or loop), the receiver of a read-only call, a for-each's iterable,
  an operand of a string concatenation or what `text += ...` appends, the argument of a JDK copy
  constructor with no class body (`new ArrayList<>(...)`, `LinkedList`, `ArrayDeque`, `HashSet`,
  `LinkedHashSet`, `TreeSet`, `HashMap`, `LinkedHashMap`, `TreeMap`, each named by a single-type
  import), the iterable of `String.join(",", ...)`, an argument of JUnit's `assertEquals` or
  `assertIterableEquals` (`org.junit.Assert` or `org.junit.jupiter.api.Assertions`, qualified or
  statically imported), or the initializer of a local whose every read is one of these, also in a
  lambda, an anonymous class, a constructor, an initializer or a `switch` rule
  (`final var names = Arrays.asList("a", "b");` then `System.out.println(names.size());`). The
  read-only calls on a list or set are `size()`, `isEmpty()`, `get(1)`, `contains("a")`,
  `indexOf("zz")`, `lastIndexOf("zz")`, `stream()`, `forEach(...)`, `toString()`, `hashCode()`,
  `equals(...)`, `toArray(String[]::new)`, `getFirst()` and `getLast()`; on a map they are
  `size()`, `isEmpty()`, `get("k")`, `containsKey("k")`, `containsValue("v")`,
  `getOrDefault("k", null)`, `forEach(...)`, `toString()`, `hashCode()` and `equals(...)`. A query's
  argument has to be proven non-null too. A name a nested class or local record declares for
  itself (a field `names`, a component `names`) is not a read of the local.
- `Collections.unmodifiableList/Set/Map(x)` is reported only when `x` is an inline call of a static
  factory of the same interface (`List.of("a", "b")`, `List.copyOf(list)`, `Set.of(...)`,
  `Map.of(...)`, `Map.ofEntries(...)`), whose result `copyOf` hands back as is, so nothing was a
  view; then it is reported where its result is only read, as above
  (`Collections.unmodifiableList(List.of("a", "b")).size()`), since `List.copyOf(List.of())` is the
  shared empty instance where the wrapper was a new object.
- `.collect(Collectors.toUnmodifiableList())` is reported only on a stream proven to hold no null:
  `Stream.of(...)` of proven elements, a primitive stream's `boxed()`, `filter(Objects::nonNull)`,
  or `distinct()`, `filter(...)`, `limit(...)`, `skip(...)` or `sorted()` over one of those. What
  `filter(Objects::nonNull)` filters has to be proven a `java.util.stream.Stream`: a value of that
  type, a collection's `stream()`, `Stream.of(...)`, `Arrays.stream(...)`, a primitive stream's
  `mapToObj(...)`, or a stream step over one (`names.stream().map(name -> name.trim())`). A local the
  call initializes has to be written `var`, or with the stream's own element type
  (`final List<String> kept = names.stream()...` for a `List<String> names`).

| Pattern | Reason |
| --- | --- |
| An `Arrays.asList` element not proven non-null: `Arrays.asList(s, "b")` for a `String s` parameter (annotated or not), `Arrays.asList(s)`, `Arrays.asList("a", null, "c")`, `(String) null`, `(String) o`, a field (`field`, `box.label`), `values[0]`, a call (`s.trim()`, a bare `label()`, `String.copyValueOf(...)`, a same-file `Text.valueOf(1)`), `flag ? "a" : null`, `flag ? s : "a"`, a boxed `Integer` parameter, a type variable `T`, `text = "x"`, a constant whose value is a call or `null` (`String.valueOf(1)`, `"a" + String.valueOf(1)`, `File.separator`) or that adds a non-final field or a boxing cast (`"a" + notFinal`, `"a" + (Integer) 1`), `flag ? 1 : null`, a blank, non-final or non-`String` static field, a for-each variable, a local that is reassigned (`local = null`, `(local) = null`, `((local)) = null`, `text += "b"`, also from a later case group) or holds a parameter, a type pattern's variable assigned again (`(text) = null`), a local whose name a pattern binds elsewhere in the method (`if (o instanceof Integer text)` ahead of `final var text = "x";`), and a local read inside an anonymous class whose classpath superclass has a field of that name (`in` inside `new FilterInputStream(stream) { ... }`, also an enum constant `in` a static import brings in) | `List.of` throws `NullPointerException` on a null element, and none of these is proven non-null; the field the anonymous class inherits takes the name ahead of the local or the import |
| A record pattern's component as an element: `Arrays.asList("label", value)` after `o instanceof Box(var value)` or `o instanceof Box(String value)`, `Arrays.asList(v, w)` after `o instanceof Pair(Box(var v), var w)`, `case Box(var v) -> Collections.singletonList(v).size();` | A record pattern binds whatever the component holds, null included; only a type pattern's variable (`o instanceof String text`) is proven non-null |
| An enum constant read inside the body of its own enum: `Arrays.asList(A, B)` or `Arrays.asList(Mode.A, Mode.B)` in a static method of `Mode`, `Arrays.asList(A, "b")` in an instance method | While the enum initializes, its constructor may run code that reads a constant not yet created, which is still null. The same `Arrays.asList(Mode.A, Mode.B)` in another class is reported |
| A constant of a same-package class that shadows a JDK one: `Arrays.asList(Integer.MAX_VALUE, 2)` beside an `Integer.java`, `Arrays.asList(TimeUnit.SECONDS, TimeUnit.MINUTES)` beside a `TimeUnit.java` under `import java.util.concurrent.*;` | The class beside the file takes the name ahead of `java.lang` and every on-demand import (JLS 6.4.1, 7.5.2), and its fields may be null. With `import java.util.concurrent.TimeUnit;` the JDK enum is named and the call is reported |
| A value of a same-package class that shadows a JDK one, wherever the file names it: `Arrays.asList(period.getDays(), 7)` for a `Period period` beside a `Period.java` under `import java.time.*;`, `Stream.of("a")` beside a `Stream.java` | The class beside the file is the one read, and what it answers may be null. With `import java.time.Period;` the JDK class is named and the call is reported |
| A JDK enum constant a static import brings in: `Arrays.asList(SECONDS, "b")` under `import static java.util.concurrent.TimeUnit.SECONDS;` | The bare name is not read through the import, a false negative; `TimeUnit.SECONDS` is reported |
| A proof deeper than 16 steps: a conditional nested 17 deep or 17 casts as an element (16 is reported), the last of 17 locals each holding the one before (16 is reported), a constant concatenated from 17 parts (16 is reported) or initialized to conditionals nested 15 deep (14 is reported), 17 stream steps over `Stream.of` (16 is reported), 18 `map(x -> x)` steps before `filter(Objects::nonNull)` (17 is reported) | The proof stops there, a false negative |
| `Arrays.asList(Outer.this)`, `Arrays.asList(flag ? "a" : 1)`, or `Arrays.asList(text)` after `o instanceof String text` inside a class whose supertype nothing resolves, as the sole argument | Its type is not proven to be no array, a false negative; `Arrays.asList(text, "b")` is reported |
| A `switch` expression with a block arm (`case 1 -> { yield "a"; }`) or `:` case groups as an element | The `yield`s are not read, a false negative |
| A catch parameter, a `try` resource or a record component as an element: `Arrays.asList(e, "b")` in `catch (IllegalStateException e)`, `Arrays.asList(reader, "b")` in `try (var reader = new StringReader("a"))`, `Arrays.asList(text, "b")` in `record Label(String text)` | A record component may be null; the other two never are, a false negative |
| A local whose name a parameter or local of a nested class's method reuses: `void reset(List<String> names) { names.clear(); }` in an anonymous class below `final var names = Arrays.asList("a", "b");` | The inner name is taken to read the outer local, a false negative; only a nested class's field or a local record's component is told apart |
| `Arrays.asList(values)` with one array-typed argument: a `String[]`, `int[]` or varargs parameter, a `final String[] values = {"a", "b"}` local, `new String[2]`, `new int[2][]`, and an `Object` or `T` parameter | `asList(array)` is a view that writes through to the array, where `List.of(array)` copies it; a sized reference array holds nulls, and an `Object` value is not proven non-null |
| The result returned, yielded by a `switch` arm, assigned to a field, the expression body of a lambda, an arm of a conditional, cast (`(Object) Arrays.asList("a")`), passed to any other method or constructor (`use(...)`, a same-file `Text.join(...)`, an unqualified `join(...)`, `String.valueOf(...)`, `new Vector<>(...)`, an anonymous `new ArrayList<>(...) { ... }`, a same-file `ArrayList` beside `import java.util.ArrayList;`, `new ArrayList<>(...)` under `import java.util.*;` alone, `new java.util.ArrayList<>(...)`), the initializer of a field or a `for` loop's local, or held in a local that is reassigned, aliased (`final var other = names;`), assigned to a field, passed on, returned, compared with `==`, locked on (`synchronized (names)`), read through a method reference (`names::size`), read as a field (`names.size`), or mutated in a lambda (`() -> names.set(0, "c")`), an anonymous class or a local class (`names.set(0, "c")` in its method) or through parentheses (`(names).set(0, "c")`, `(names)::set`), the detail of an `assert`, the selector of a `switch`, or the body of a `switch` statement's `->` | The code it reaches may mutate the collection, query it with a null or compare it by identity, all of which the rewrite changes |
| A mutation of the result: `names.set(0, "c")`, `sort(null)`, `replaceAll(...)`, `add`, `addAll`, `remove`, `removeIf`, `clear`, `retainAll`, `removeAll`, also on a `Collections.emptyList()` local (`none.clear()`, `none.addAll(List.of())`), a `singletonList("a")` one (`one.sort(null)`), a `singleton("a")` one (`one.remove("b")`, `one.retainAll(...)`) and an `emptyMap()` or `singletonMap` one (`none.putAll(Map.of())`, `one.remove("x")`), and `Arrays.asList("b", "a").sort(null)` | `Arrays.asList` supports `set` and `sort`, and the empty and singleton collections accept these as no-ops, where the `of` collections throw `UnsupportedOperationException` |
| A read that is not on the list: `iterator()`, `listIterator()`, `subList(0, 1)`, `parallelStream()`, `toArray()`, `containsAll(...)`, and a map's `keySet()`, `entrySet()` and `values()` | Not shown to answer alike; a view hands out the collection itself, and `toArray()` may return a typed array on older Android |
| A null query: `contains(null)`, `indexOf(null)`, `contains(s)`, `indexOf(s)` or `lastIndexOf(s)` for a parameter, and on a map `get(null)`, `get(key)`, `containsKey(null)`, `containsValue(null)` or `getOrDefault(null, "d")` | The `of` and `copyOf` collections throw `NullPointerException` on a null query, where `Arrays.asList` and the `Collections` ones answer `false`, `-1` or `null` |
| `Collections.singletonList(values)` / `singleton(values)` with an array: a parameter, a `final String[]` local, `new String[]{"a"}` | `List.of(array)` and `Set.of(array)` spread the array into its elements, where `singletonList` holds the array itself |
| `Collections.singletonList(s)`, `singleton(null)`, `singletonMap(key, "v")`, `singletonMap("k", value)`, `singletonMap(null, "v")`, `singletonMap("k", null)` | The `of` factories throw on a null element, key or value |
| `Collections.unmodifiableList(names)` for a parameter, `unmodifiableList(source)` for a local holding `List.of("a")`, `unmodifiableList(new ArrayList<>(names))`, `unmodifiableList(names.stream().toList())`, a same-file `Lists.of("a")`, `of("a")` through `import static java.util.List.of;`, a bare `source()`; `unmodifiableSet(set)`, `unmodifiableSet(new LinkedHashSet<>(set))`, `unmodifiableSet(new TreeSet<>(Comparator.reverseOrder()))`; `unmodifiableMap(map)`, `unmodifiableMap(new LinkedHashMap<>(map))` | `copyOf` takes a snapshot where the wrapper is a view, throws on a null element, key or value, and `Set.copyOf` / `Map.copyOf` drop the source's order and comparator; `List.copyOf` may also hand back a local's immutable list itself |
| `Collections.unmodifiableList(List.of("a", "b"))`, `unmodifiableSet(Set.of(...))` or `unmodifiableMap(Map.of(...))` returned, or held in a field compared with `==` (`static final List<String> UNSET = Collections.unmodifiableList(List.of());`) | `copyOf` hands back the factory's collection itself, and `List.of()` is one shared instance, where the wrapper was a new object each time, so an identity comparison the code it reaches makes answers differently |
| `Collections.unmodifiableList(Arrays.asList(...))` with an unproven element (`Arrays.asList(s, "b")`, `Arrays.asList(null, "b")`), an array argument (`Arrays.asList(values)`), returned, mutated (`one.set(0, "c")`) or queried with a null (`one.contains(null)`) | The collapse to `List.of(...)` stores the same elements, so it is read like the `Arrays.asList` rule |
| `.collect(Collectors.toUnmodifiableList())` on a stream not proven null-free: `names.stream().sorted()`, `filter(name -> name != null)`, `filter(keep)`, `filter(Objects::isNull)`, a same-file `Checks::nonNull`, `names.stream().boxed()`, `Stream.of(s)`, `Stream.of("a", s)`, `Stream.of(values)`, `Stream.of()`, a same-file `Streams.of("a")`, a stream held in a local, a bare `source()`; or a null-free result returned or queried with `contains(null)` | `Stream.toList()` accepts a null element and answers `contains(null)` with `false`, where `toUnmodifiableList` throws, so the rewrite would stop the code throwing |
| `.collect(Collectors.toUnmodifiableList())` into a local written with another element type than the stream's: `final List<Object> kept = names.stream()...` for a `List<String> names`, `List<Number>` from `boxed()` or from a `List<? extends Number>`, `List<CharSequence>` from `Stream.of("a", "b")` | The collector's element type is inferred from the local's, where `Stream.toList()` always answers the stream's own, so the rewrite would not compile |
| `.collect(Collectors.toUnmodifiableList())` into a local written with a type where the stream's element type is not proven: after `map(...)` with a lambda or method reference, from `Stream.of(1, 2)` (`List<Integer>`), or inside a class whose supertype nothing resolves | The two types cannot be compared, a false negative; with `var` it is reported |
| `filter(Objects::nonNull)` on a receiver not proven a `java.util.stream.Stream`: a same-file `Source<String>` with a `filter` and a `collect` of its own, a bare `source()` | Another library's type may filter alike and have no `toList()`; a false negative where it is a `Stream` after all |
| `Arrays.asList()` compared with `==` or sorted (`none.sort(null)`) | `List.of()` is one shared instance, and it throws on `sort` |
| An argument of `assertSame` or `assertNotSame`, of a same-file `assertEquals` (`Checks.assertEquals(...)`, or a class's own `assertEquals` beside a static import of JUnit's), or of an `assertEquals` statically imported from another class (`import static com.example.Checks.assertEquals;`) | Identity assertions compare the instances, and only JUnit's `assertEquals` and `assertIterableEquals` are known to compare with `equals` |
| `asList("a", "b")` through `import static java.util.Arrays.asList;`, `java.util.Arrays.asList("a")`, `Collections.<String>emptyList()` | The rules read `Arrays` and `Collections` written as a class receiver without a type witness, a false negative |
| A list's `get(5)` inside a `try` whose `catch (ArrayIndexOutOfBoundsException e)` comes alone or ahead of `catch (IndexOutOfBoundsException e)`, in a lambda beside `ArrayIndexOutOfBoundsException.class` in `assertThrows` or beside `IndexOutOfBoundsException.class` in `assertThrowsExactly`, or in a method annotated `@Test(expected = ArrayIndexOutOfBoundsException.class)` | Out of range, `Arrays.asList` and `List.of()` throw `ArrayIndexOutOfBoundsException`, while `List.of` with one or two elements and `Collections.emptyList()` throw a plain `IndexOutOfBoundsException`, so another handler, or none, would take it. A `try` whose one clause takes both (`catch (IndexOutOfBoundsException e)`) is reported |

Known limitation: an enum constant read from another class is taken as proven, but the enum's own
constructor may reach that class while the enum initializes, before the constant is created, and
then it reads null.

## Not flagged by check (`Stream.toList()`)

| Pattern | Reason |
| --- | --- |
| `.collect(Collectors.toList())` | Its list is mutable in practice, while `Stream.toList()` returns an unmodifiable one, so a caller that adds to the result would throw |
| `.collect(Collectors.toUnmodifiableList())` below API 34 | `Stream.toList()` arrived in API 34 |

Part of [auto-fix coverage](../auto-fix-coverage.md).