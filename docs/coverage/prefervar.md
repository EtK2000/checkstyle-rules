# PreferVarCheck auto-fix coverage

Replaces an explicit local, for-each or try-with-resources type with `var`, moving the declared type
arguments onto every diamond initializer on the line so nothing is inferred away
(`List<String> l = new ArrayList<>()` -> `var l = new ArrayList<String>()`; each arm of a ternary or
single-line switch initializer receives them, since any arm may supply the value). Also converts an
explicit array initializer to the implicit form and replaces `<Object>` with `<>` on a `var`
declaration whose constructor arguments cannot infer another type (see "`<Object>` type
arguments"). The implicit form creates an array of the declared type (JLS 10.6), so it is used only
when the `new` creates exactly that type, written the same way or resolving to the same one
(`final java.lang.String[] a = new String[]{"a"}` and `final String a[] = new String[]{"a"}`
convert), or under `var` (`final var rows = new int[][]{{1}}` becomes `final int[][] rows = {{1}}`),
a single `for`-init declarator included (`for (int[] counter = new int[]{0}; ...)` becomes
`for (int[] counter = {0}; ...)`); any other creation is refused below. An array creation used as a
receiver or indexed (`final int[] copy = new int[]{1, 2}.clone()`, `new int[][]{{1}}[0]`, on one
line or with the `}` and the `.clone()` on later lines) has no `{...}` shorthand, so a proven one
converts the declared type instead (`final var copy = new int[]{1, 2}.clone()`).

Below `javaRelease` 10, which added `var`, no local, for-each or try-with-resources declaration is
reported or converted. The diamond, explicit-array and type-argument rules do not need `var` and
still apply.

A primitive declaration whose initializer the check cannot type is reported as a warning
(`should use 'var'`) and never fixed, since `var` may bind a narrower type (`long total = count()`
with an `int` method). An initializer proven to have exactly the declared primitive type is
converted: a call whose every candidate returns it (`int n = text.length()`,
`long t = System.nanoTime()`, `double r = sqrt(d)` through a static import, or a method of a class
another file of the module declares, read from the module's compiled classes), a field
(`int n = values.length`, `int max = Integer.MAX_VALUE`, `int max = MAX_VALUE` through a static
import, `int value = super.count`), a name, an implicitly typed lambda parameter included, an array
element, a conditional or switch whose arms all prove it (`int max = flag ? a : b`, a braced
switch arm through its `yield`), and arithmetic, shift and bitwise operators through numeric
promotion (JLS 5.6; `int sum = a + small` and `int negated = -small` with a `short small`,
`double half = a / 2.0`, `int shifted = a << l` with a `long l`). A widening
(`long l = text.length()`, `int c = text.charAt(0)`, `double q = a / 2`,
`int mixed = flag ? a : small`, `long first = values[0]` on an `int[]`), an unboxing
(`int v = Integer.valueOf(s)`, `int f = ints.get(1)`, `int max = Collections.max(ints)`), overloads
returning different types (`long m = Math.min(i, l)`, `int a = abs(x)`), and a sign on a narrower
constant (`short s = -SMALL`, an `int` constant the declaration narrows, JLS 5.2) stay a warning.
The candidates of a call are the methods javac lets the call see (JLS 6.6): a package-private
overload counts only from the declaring class's package and a protected one from there or a
subclass, so `long v = meter.read("ms")`, with a public `long read(Object)` beside a
package-private `int read(String)`, is a warning in that package and converted elsewhere, where
only the public one is visible. A module class compiled before its source last changed, or in the
same instant, or whose `.java` source the module's source directories do not hold (Kotlin, an
Android variant's own directory), is read as missing ("Type resolution" in the README), so calls
on it prove nothing. A checkout restoring an older file (`git stash pop`) makes its classes read as
missing until the next compile, a false negative. A `final` local converted keeps `final`, so it
stays a constant variable (JLS 4.12.4): `final short limit = Lim.S` becomes
`final var limit = Lim.S`, which a `case limit ->` and `byte b = limit` still accept. A literal
initializer keeps the literal rules ("Not flagged by check" below). A `boolean` is proven the same
way: its initializer is proven `boolean`, which is a comparison, `!`, `&&`, `||` or `instanceof`
(`boolean b = x == y`), a `&`, `|` or `^` whose operands are each proven `boolean` or `Boolean`
(`flag & boxed`, `boxed | other`: JLS 15.22.2 makes it `boolean` either way), a `boolean` name or
a call returning `boolean` (`boolean b = list.isEmpty()`), a conditional whose arms are `boolean`,
or `boolean` and `Boolean` (`boolean b = pick ? flag : boxed`, which unboxes either way), or a
switch whose arms are all `boolean`. A `Boolean` initializer (`boolean b = boxed`), a `&` with an
operand proven neither (`(flag) & Objects.requireNonNull(boxed)`), a switch mixing `boolean` and
`Boolean` arms, and a conditional with a parenthesized condition or arm (`(pick) ? flag : boxed`),
whose arms are not read, stay a warning.

A primitive array is a reference type, and needs a proven initializer like any other ("Proving the
declared type" below). `int[][] m = new int[3][3]`, a cast (`(int[]) source`), an `int[]` name, an
element of an `int[][]` and a proven call (`byte[] all = in.readAllBytes()`, `values.clone()`)
convert. A generic call such as `Objects.requireNonNull(values)`, a field read off a receiver
nothing resolves (`holder.values`), and a conditional or switch with an arm that proves nothing (an
unproven call, or a `null` arm beside another: `flag ? null : other`) are warnings. A same-file
generic call (`final int[] ids = cache.get("ids")` with `<T> T get(String)`, on a variable, a
type-variable receiver or without arguments), which binds `Object` under `var`, and a conditional
or switch whose every arm is `null` or throws (`switch (kind) { case 1 -> null; default -> throw
...; }`), which gives `var` nothing but `null` to infer, are not reported.

A reference declaration is converted only when the syntax tree and the classpath prove that `var`
binds exactly the declared type ("Proving the declared type" below). One that is not proven, or is
proven narrower than the declared type, is reported as a warning (`should use 'var'`) and never
fixed: under `var` the variable takes the narrower type, and every use of it rebinds, which nothing
here can see.

The check refuses wherever `var` would bind a type other than the one written. Those refusals are
grouped below by what drives them.

## The initializer binds a different type

| Pattern | Reason |
| --- | --- |
| Boxed declaration whose initializer is not itself the box (`Byte b = 0`, `Integer i = Integer.parseInt(s)`) | `var` binds the primitive. `Integer.valueOf(...)` and `new Integer(...)` still convert |
| Widening literal (`long x = 1`, `double d = 5f`, `float f = 5.0`) | `var` binds the literal's own type, and no fixer rewrites the literal to carry the suffix |
| Signed `char` literal into a `char` (`char c = +'a'`) | A sign promotes the `char` to `int` (JLS 5.6.1), so the initializer is an `int` constant the declaration narrows and `var` would bind `int`. `int x = -'a'` is converted, and `char c = 'a'` too |
| Declared supertype (`Object o = "x"`, `Object o = compute()`) | `var` binds the value's own type. An array of a supertype is its own type rather than a widening, so `Object[] a = new String[0]` stays as written while `Object[] a = list.toArray()` converts |
| Explicit array creation of another array type (`Object[] a = new String[]{"a"}`, `Number[] n = new Integer[]{1}`, `Object[] rows = new int[][]{{1}}`, `Object[] rows = new Object[][]{{1}}`, `Object o = new int[]{1}`, `Cloneable c = new int[]{1}`, `List<String>[] l = new List[]{list}`) | The `{...}` shorthand would create the declared type instead: `Object[] a = {"a"}` is an `Object[]`, so a later `(String[]) a` throws and storing a non-`String` no longer does, while `Object[] rows = {{1}}` and `List<String>[] l = {list}` do not compile. The declaration takes the same path as any other initializer: silent where the rows above already refuse it (a supertype element, a widening declared type), and otherwise a warning, since `var` would bind the narrower created type (`Object[] rows = new int[][]{{1}}`, `Cloneable c = new int[]{1}`, `Object[] rows = new Object[][]{{1}}`, `List<String>[] l = new List[]{list}`) |
| Explicit array creation of a wildcard element type (`List<?>[] l = new List<?>[]{list}`) | A wildcard has no proven type, so the creation is not shown to be the declared type and the shorthand is not reported, although `List<?>[] l = {list}` would compile. The wildcard refusal below then leaves the declaration silent. Under `var` the creation names the type itself, so `final var l = new List<?>[]{list}` still becomes `final List<?>[] l = {list}`, and a raw array (`final List[] raws = new List[]{list}`) takes the shorthand |
| Widened type argument (`Map<String, Object> m = Map.of(...)`) | The arguments are inferred from the call and the deliberate widening is lost. A `new` is exempt, since its diamond receives them |
| Wildcard (`List<?> w = ...`) | `var` binds the inferred arguments, losing the wildcard |
| Multi-member anonymous class body | `var` cannot name the type. The single-method form is deferred to `PreferLambdaCheck` |
| Qualifier carrying its own arguments (`Outer<String>.Inner`, at any depth) | Those bind the enclosing instance rather than the declared type |
| `null` initializer of a try-with-resources variable (`try (Closeable c = null)`) | `var` cannot take `null`, the same as a local |

A qualified declared type is treated identically to its imported form, so `java.util.List<?>` and
`Api.Cache<K, V>` get the same refusals as `List<?>` and `Cache<K, V>`. A qualified type *argument*,
by contrast, only counts as widening when its full name does (`java.lang.Object`, `java.lang.Number`,
`java.lang.CharSequence`, `java.lang.Comparable`, `java.io.Serializable`), so an application type
sharing the simple name (`Map<String, Types.Number>`) converts while `Map<String, Number>` does not.

## Conditional initializers

A conditional or switch-expression initializer is converted only when every arm proves the declared
type, since under `var` the arms no longer share the declaration as a target type. With type
arguments, every arm has to be a `new` of the declared class, whose diamond receives them
(`ArrayList<String> v = flag ? new ArrayList<>() : new ArrayList<>(16)` converts, each arm getting
`<String>`); without them any arm that proves the type will do (`Derived item = flag ? makeDerived()
: new Derived()` converts).

| Pattern | Reason |
| --- | --- |
| Any arm that is not a `new`, on a declaration with type arguments (`flag ? new ArrayList<>() : Collections.emptyList()`) | That arm infers on its own, so the variable binds the arms' least upper bound. Not reported |
| Colon-form switch | It yields through statements the arm walk cannot follow. Not reported |
| Braced rule body (`case 1 -> { yield new ArrayList<>(); }`) | The value is hidden behind a block. Not reported |
| Parenthesised condition (`(flag) ? ... : ...`) | The parens shift the arms out of the positions the walk reads. Not reported |
| Arms of different classes, or an arm narrower than the declared type (`List<String> v = flag ? new ArrayList<>() : new LinkedList<>()`, `Base item = flag ? makeDerived() : new Derived()`) | They bind the arms' least upper bound, narrower than the declared type. A warning, never fixed |

## For-each element types

A for-each variable is converted only when its element type is proven to be the declared one: an
array's element type, or the one argument of the `java.lang.Iterable` supertype of the iterable's
proven type (JLS 14.14.2; `for (String s : names)` with `List<String> names`, a same-file
`class Rows implements Iterable<String>`, or `java.nio.file.Path`, an `Iterable<Path>`). Anything
else is reported as a warning (`For-each variable should use 'var'`) and never fixed: a declared
supertype of the element (`for (Closeable c : streams)` over a `List<InputStream>`,
`for (Collection<String> c : lists)` over a `List<List<String>>`), a wildcard element
(`List<? extends InputStream>`), and an iterable whose type is not proven (`List.of("a")`, a `var`
initialized by a generic call), since under `var` the variable takes the element type and every use
rebinds. The rows below are not reported at all.

| Pattern | Reason |
| --- | --- |
| Widening supertype of the element type (`for (Object o : strings)`), including an array of one (`for (Object[] row : listOfStringArrays)`) | `var` binds the element type, which the declaration deliberately is not |
| Primitive or boxed element type, unless the iterable is an array of exactly that type | Boxing and unboxing both retype the variable: `for (int n : listOfIntegers)` rebinds to `Integer`, where `==` compares references and arithmetic runs in int space, and `for (Integer n : intArray)` rebinds to `int`, where a null check stops compiling. `for (int n : intArray)` still converts |

## Proving the declared type

A reference declaration that none of the rules above or below refuses is converted when its
initializer is proven to have exactly the declared type, type arguments included, and is otherwise
reported as a warning (`should use 'var'`) and never fixed. A primitive array takes this proof too,
while a primitive declaration keeps the literal rules at the top. Later uses never change the
outcome: a proven declaration converts however it is reassigned (`ArrayList<String> l = new
ArrayList<>()` / `l = other;`), since `var` takes the declared type and accepts every value it does.

| Initializer | Proven when |
| --- | --- |
| `new` (`ArrayList<String> l = new ArrayList<>()`) | It constructs the declared class, written the same way or resolving to the same one (`java.util.ArrayList<String> l = new ArrayList<>()` converts), with the same type arguments, or with a diamond that receives the declared ones. A raw declaration's diamond infers arguments the declaration does not have, so `List raw = new ArrayList<>()` warns |
| Array creation (`String[] a = new String[1]`) | The element type and dimensions are the declared ones |
| String literal or text block | The declared type is `String` |
| Cast (`(String) o`, `(List<String>) o`) | The cast names the declared type, written the same way or resolving to the same one. A cast with more than one bound (`(Comparator<String> & Serializable) (a, b) -> ...`) proves nothing, since its type is the intersection, and neither does a `var` local it initializes |
| Conditional or switch expression | Every arm proves it (see "Conditional initializers") |
| A name: a parameter, a local, a field, `this.f`, `Outer.this.f`, a record component, an `instanceof` pattern, an enum constant (`TimeUnit.SECONDS`, or `light` brought in by a static import of a same-file enum's constant), an implicitly typed lambda parameter | Its written type is the declared one, read where it is written, and an enum constant's is its enum. An implicitly typed lambda parameter's is the one the method of the interface the lambda targets gives it (`final String text = value` in a lambda typed `Mapper<String>`, a classpath interface whose method takes a `T value`, converts). A `var` local takes its initializer's proven type, a copy of another name included (`final var copy = text` makes `copy.trim()` a proven `String`), and a `var` for-each variable its element type: an array's, or the type argument of the iterable's proven `Iterable` type (`final List<String> copy = row` in `for (var row : rows)` over a `List<List<String>> rows` converts), while a wildcard element (`List<? extends List<String>>`) proves nothing and warns. A name proves nothing where something the file does not show may bind it instead: an `instanceof` or record pattern of that name in the enclosing method, constructor, initializer or field initializer, unless the read sits in a scope that pattern governs (JLS 6.3.1): an `if`'s then-branch, an `&&`'s right operand, the statements after `if (!(cause instanceof IOException error)) return;` (or a `throw`, `break`, `continue`, `yield`, or a block or `if`-`else` none of whose paths completes), that negated `if`'s `else`, the `\|\|`'s right operand after a negated pattern, a conditional's arm, a `while` body, a `for` body and update under its condition, the statements after a `while`, `for` or `do` loop whose condition is false only when the pattern matches and that no `break` leaves (`while (!(cause instanceof IOException error)) cause = cause.getCause();`; a labeled `break` leaves it only when its label sits outside the body), what a labeled statement's statement introduces there unless a `break` of its label leaves it (`check: if (!(cause instanceof IOException error)) return;`), a `case` label's pattern or record component and its guard, in that `case`'s rule or statement group. There `final IOException shown = error` converts, while `final Exception shown = error` warns as a narrowing. Elsewhere (a `do` body, after a loop a `break` may leave) and in a class body nested in the pattern's scope, whose own member may hide the pattern, the name proves nothing. Nor does it where a non-private field of that name on a classpath supertype of a class the read sits in, or on any supertype nothing resolves, may bind it (`in` inside a `FilterInputStream` subclass is the inherited `InputStream in`, not an outer `Closeable in`) |
| Array element (`lists[0]`) | The array's proven element type is the declared one |
| Call | Its receiver's own type is proven (a written type, a class name, `this`, `super`, `Outer.this`, a `new`, a cast or a proven call), and every method the call may bind to returns exactly the declared type. A classpath method's class type variable is read through the receiver's type arguments (`Iterator<String> it = list.iterator()` on a `List<String>` converts) and a method's own type variable is never proven (`List<Integer> l = List.of(1, 2)`, `List<String> l = wrap("a")` warn). A bare call binds in the innermost enclosing class with a method of that name (JLS 15.12.1), its same-file and classpath supertypes read alike, and only failing one through the static imports; `super.m()` reaches `java.lang.Object` when the class extends nothing. A nearer method with the same exact parameter types overrides a farther one, so a covariant override is read at its own return type; every other candidate has to agree. A call with a lambda, a method reference, `null`, a diamond `new`, an unproven call, or a conditional or switch whose arms do not all prove one type among its arguments is never proven, since a poly expression can steer the overload or the inference (`String s = String.valueOf(flag ? x : make())` warns, `List<Runnable> t = List.of(() -> run())` is not reported, see "Target-typed calls", while `String.valueOf(flag ? x : y)` with `Object x, y` converts) |
| Anything else: `this`, string concatenation, a name nothing resolves | Never proven, except `this` inside an enum constant's body, which is proven to be the constant's own class, a subclass of the enum, so `Mode current = this` there warns |

| Pattern | Reason |
| --- | --- |
| Declared type a proper supertype of the proven type (`List<String> l = new ArrayList<>()`, `Closeable c = Files.newInputStream(path)`, `Base b = (Derived) o`, `Base b = makeDerived()`, `Map<Object, Object> p = new Properties()`, `Function<String, Integer> f = new MyFunc<>()`, `Api.Cache<String, Integer> c = new Impl.Cache<>()`) | Under `var` the variable takes the narrower type, and every use rebinds: the overload a call it is passed to selects, a member reached through it, a later reassignment. A warning whatever the uses are |
| Initializer not proven (`List<String> l = raw` with `var raw = registry.load()`, `List<String> names = registry.names` with `registry` of a class nothing resolves, `Base self = this`, `Base b = make(1)` beside `Base make(int)` and `Derived make(String)`) | `var` may bind a narrower type. A warning |
| An instance member of a generic class read through a raw type (JLS 4.8): a call or field on a raw receiver (`List<String> names = box.names()` with `Box box`), a generic method's included, inherited through a raw supertype (`Sub extends Base`), through a raw inner class of a generic class (`Sub extends Outer.Inner`), or in an anonymous class of a raw type (`new Base() { ... }`), same-file or classpath (`ArrayList`), and an implicitly typed parameter of a lambda whose target is a raw generic interface (`List<String> copy = names` in a lambda typed by a raw `Mapper`, whose method writes `List<String> names`) | The member reads as its erasure, so `var` binds `List` rather than `List<String>`, and the type arguments the member writes are dropped. A warning. Converted as usual: a member whose type writes no type arguments (`String name = box.name()`), a static member read through the raw type, which is not erased, a member of a non-generic supertype of a raw type, and the same reads through a parameterized or wildcard type (`Box<Integer> box`, `Box<?> box`, `Sub extends Base<Integer>`, `Sub extends Outer<String>.Inner`, a `Mapper<String>` or `Mapper<?>` lambda target). A supertype whose type argument names a type the file cannot read (`Base<Missing>`) is not raw: its members keep the arguments they write |

A final declared type takes the same proof as any other. A final class, a record or an enum has no
subclass a variable of it could hold, but that says nothing about the initializer's own type, which
`var` takes: a same-file generic method called on a variable, a `new` or a cast
(`String name = registry.get("name")` with `<T> T get(String)`) binds `Object`, and so does a
conditional argument (`Objects.requireNonNull(flag ? get("a") : get("b"))`), so neither is
reported; `this` in an enum constant's body (`Mode m = flag ? this : null`,
`Objects.requireNonNull(this)`) binds the constant's own class; and `flag ? null : null` gives
`var` nothing to infer, so it is not reported either. So `final String text = holder.text`,
`final Label label = holder.label` and `final Duration total = holder.total` warn when `holder` is of
a class nothing resolves, whatever the declared name resolves to, and so do `final Node self = this`
in a final class and a type variable bounded by a final class (`<T extends Label> void m(T t) {
final Label l = t; }`). A string literal, a `new`, a cast, a name of the written type and a proven
call still convert (`final String s = "x"`, `new String(chars)`, `(String) source`, a `String`
parameter, `typed.substring(1)`).

An inner class of a generic class (a member class that is not static, enclosed by a generic class
directly or through further inner classes) takes the type arguments of its enclosing instance, which
no proof carries. It is proven only written as a simple name inside the body of the class declaring
it, where no class in between inherits that class other than as its own type (`new Outer<T>() { ... }`
still does), so `Inner` names that body's own instance type (`Inner` inside `Outer<T>` is
`Outer<T>.Inner`), and read through an instance typed with the class's own type parameters
(`inner()`, `new Inner()`, a field of the class, `other.inner()` on an `Outer<T> other`), so those
convert. Each of these is a warning instead:

- written raw (`Outer.Inner raw = strings.inner()` with `Outer<String> strings`, where `var` binds
  `Outer<String>.Inner` and a later `raw = new Outer<Integer>().inner()` stops compiling), at any depth
  (`Outer.Inner.Deeper`), and for a generic record's inner class too;
- written as a simple name inside a class or anonymous class that extends the enclosing class raw
  (`new Outer() { Inner copy = given; }`, or a class nested inside that one), where it names the raw
  type, or with other type arguments
  (`final Inner made = new Inner()` inside a `new Outer<String>() { ... }`, although both sides bind
  `Outer<String>.Inner` there); likewise inside one that reaches it through another class
  (`Typed extends Middle`, `Middle extends Outer<T>`), whose type arguments are not followed, or that
  has a supertype nothing resolves;
- reached through a supertype (`Inner` inside a class extending `Outer<String>`), and a classpath
  inner class, whether written raw or inherited by a same-file class;
- read through an instance of the enclosing class typed with other type arguments (`raw.inner()`,
  `raw.field` or `raw.new Inner()` on a raw `Outer`), and created on any qualifying instance
  (`other.new Inner()` on an `Outer<T> other` too);
- a raw cast (`(Outer.Inner) source`), although raw to raw would bind the same.

A static member class, an enum, a record or an interface member of a generic class, an inner class of
a non-generic class and a local class all still convert (`final Outer.Nested n = strings.nested()`).

A proof that would read more than 256 nested expressions (a chain of that many calls, or of `var`
locals each initialized by the last) or spell a type longer than 4096 characters (a type argument
that doubles at every supertype, `C1<T> extends C0<Map<T, T>>`) is no proof, so such a declaration is
a warning.

Simple type names are resolved the way Java scopes them: a type parameter, a type declared in an
enclosing block, body or the file, or a member type an enclosing class inherits, from this file or
from a classpath supertype (`Entry` inside a class implementing `Map`, including a package-private
one when the supertype is in this file's package), ahead of the imports. A
supertype nothing resolves on the way makes every name below it unknown, since it may declare a
member type of that name. A record's member types are in scope in its header (JLS 6.3), so a
component written `String` in `record R(String text) { static class String {} }` names the member,
and `final String copy = text` there converts to `final var copy = text`.

## Unresolvable call targets

A declaration whose initializer is a call is not reported at all when the class declaring that method
cannot be determined: the method may be target-typed, and the conversion would drop the declared
arguments it infers from, so `List<String> l = emptyList()` would bind `List<Object>`.

The declaring class is looked for on every enclosing class in the file, on a same-file supertype, on
a static import's owner, on a qualified receiver (`java.util.Collections.emptyList()`), on a receiver
that names its own type (a string or text block, a `new`, a cast, `this`/`super`, and through a chain
to its base), and on a receiver naming a variable whose type the file declares or the classpath holds,
including an array element's array, a primitive array, a type variable's erasure, and the class a
`var` initializer spells (`var r = new Registry()`). A variable of a class the classpath does not hold
does not resolve, as a local, field, parameter, array element, `var` or type variable bounded by it,
since `registry.lookup("k")` may be a `<T> T lookup(String)` that `var` would bind to `Object`. Neither
does a variable whose type is never spelled: an implicitly typed lambda parameter, whatever its target
(`final String trimmed = text.trim()` in a `UnaryOperator<String>` lambda, or a `forEach` lambda's
parameter), a `var` for-each variable, or a `var` initialized by a call (`var list = List.of("a")`).
A call none of those resolve stays as written. A class-named receiver that a static import binds to
a field is that field, not the class (JLS 6.4.2), so `final int code = Objects.hash(new Object[] {"a"})`
beside `import static com.example.Statics.Objects;` (a classpath field whose `hash` returns
`Integer`) is not reported, while beside only `import java.util.Objects;` it is converted, since
`java.util.Objects.hash` returns the declared `int`.

A same-file declaration answers only a call made on an enclosing body (bare, or qualified by `this`
or `super`), and a static import only a bare call: a foreign receiver's same-named method is an
unrelated one. So `Registry.lookup("k")`, with `Registry` nowhere to be found, stays as written beside
a same-file `lookup`, and so does `Registry.valueOf(1)` beside `import static java.lang.String.valueOf`.
A class imported by name that the classpath does not hold (`import com.example.Registry;`) does not
resolve its static calls either, the same as a qualified name nothing loads, and neither does a
same-file type that does not enclose the call (`Util.make()`). Nor does a class-named receiver whose
source file sits beside the checked file with no single-type import of the JDK class: the file's own
package declares that class, which takes the name ahead of `java.lang` and every on-demand import
(JLS 6.4.1), so `long value = Math.abs(input)` beside a `Math.java` whose `abs` returns `int` stays as
written, where `var` would narrow the local, and so does `long size = Files.size(path)` beside a
`Files.java` under `import java.nio.file.*;`. Once the module's compiled classes hold that class
(see "Type resolution" in the README), the name resolves to it and its methods are read like any
other's: `long value = Math.abs(input)` is then a warning, and `int damage = Math.abs(5L)` is
converted. With `import java.nio.file.Files;` the JDK's `size` returns the declared `long`, so it is
converted. Only a `<Name>.java` in the checked file's own directory is looked for. A call's return
type is proven under the same rule ("Proving the declared type"), so a homonym does not stand in for
the return type of `other.get("k")` on a classpath receiver.

## Target-typed calls

| Pattern | Reason |
| --- | --- |
| A same-file method whose return type mentions, anywhere, a type variable it declares that no parameter mentions (`<T> T make()`, `<T> List<T> empty()`, `<T> Optional<T> find()`, `<K, V> Map<K, V> newMap()`, `<K, V> Map<K, V> keyed(K)`, `<T> List<? extends T> items()`, `<T> List<T>[] buckets()`, `<T> java.util.List<T> empty()`) | Only the declaration infers the type variable, so `var` would bind what the call infers alone (`Object`, `List<Object>`). The explicit declaration is not reported and a `var` one gets the generic-type-info warning; with explicit type arguments (`Outer.<String>make()`) it gets the type-arguments warning. A type variable a parameter mentions is inferred from the argument (`<T> List<T> wrap(T)`, `<K, V> Map<K, V> pair(K, V)`), and a return type that does not mention it (`<T> List<String> labels()`) binds the same, so both still convert |
| Such a method called on a receiver whose type this file declares, a type variable bounded by one included (`final int[] ids = cache.get("ids")` on a same-file `Cache` with `<T> T get(String)`, `bundle.get("k")` on `<B extends Bundle> B bundle`, `((Registry) source).get("name")`, `new Registry().get("name")`) | The same inference: under `var` the call infers `Object`, and `ids.length` stops compiling. Not reported |
| An initializer that hands a lambda, a method reference, or such a call to a call whose own type is not proven, or holds one in a conditional or switch arm (`List<Runnable> tasks = List.of(() -> run())`, `Label label = get(Owner::make)`, `int[] values = Objects.requireNonNull(flag ? make() : null)`, `Label label = flag ? make() : fallback`, `wrap(() -> { ... })`) | Under `var` the call or the arm has no target to infer from, so it infers `Object` or does not compile. Not reported. A call whose overloads all return a type written without type variables (`String.valueOf(flag ? first : make())`) keeps its type and still warns |
| An initializer whose every conditional or switch arm is `null` or throws (`flag ? null : null`, `switch (kind) { case 1 -> null; default -> throw ...; }`), and an explicit array creation of a generic type written raw (`List<String>[] lists = new List[]{list}`) | `var` refuses the null type (JLS 14.4.1), and would bind the raw `List[]`. Not reported |
| Such a method reached by a call qualified by `this`/`super`, `Outer.this`/`Iface.super` or an enclosing type's name (`Outer.make()`, `Top.Outer.make()`), or from an anonymous class or enum constant body that inherits it | Each form invokes the same-file declaration a bare call would. A variable that shares the enclosing type's name obscures it (JLS 6.4.2), so `Box.trim()` on a `String Box` parameter reads the variable and converts |

## Try-with-resources

Refused on the same initializer grounds as a local (the first two sections), and held to the same
proof ("Proving the declared type"): `try (StringReader r = new StringReader(t))` converts, while a
declared supertype of what it constructs or returns (`try (InputStream in = new
ByteArrayInputStream(bytes))`, `try (Closeable c = openReader())`) is reported as a warning
(`Try-with-resources variable should use 'var'`) and never fixed, since the body is written against
the declared type, and rebinding to the concrete one can reselect an overload or make an enclosing
`catch` unreachable when the subtype's `close()` throws less. A `null` initializer is not reported,
since `var` cannot take one. A resource inside a lambda in another declaration's initializer (an
explicit array creation, or a primitive local's call argument) is read as its own declaration and
converts like any other.

The unresolvable-call and target-typed-call rules apply too, so `try (BufferedReader r = acquire())`
with a generic `acquire()` is not reported, and with explicit type arguments
(`Util.<BufferedReader>acquire()`) it gets the type-arguments warning instead.

A resource or for-each variable written below a `try (` or `for (` line, with only blank,
annotation or `final` lines between, is joined onto that line (`try (` / `@Nonnull` /
`ByteArrayInputStream in = ...) {` becomes `try (@Nonnull var in = ...) {`). When the joined line
would pass the configured line limit (120 by default), the declaration is converted where it stands
instead and keeps its own line.

## `<Object>` type arguments

Bare `Object` type arguments (every one written `Object` or `java.lang.Object`) are what a diamond
infers under `var` unless a constructor argument pins a type variable. So `var q = new
ArrayBlockingQueue<Object>(4)` is reported and becomes `var q = new ArrayBlockingQueue<>(4)`, and an
exact declaration drops them rather than moving them onto its diamond (`final
ArrayBlockingQueue<Object> q = new ArrayBlockingQueue<>(args.length)` -> `final var q = new
ArrayBlockingQueue<>(args.length)`). The arguments count only the constructors their proven types
may call, with boxing, unboxing and widening: `new ArrayList<Object>(16)` reaches only
`ArrayList(int)` and drops them, while `new ArrayList<Object>(names)` reaches
`ArrayList(Collection<? extends E>)` and keeps them. When an argument's type is not proven (a
generic `<V> V pick()`, `null`, a lambda, `String.class`), every constructor taking that many
arguments counts. Boxing counts even where javac would first pick a constructor without it (JLS
15.12.2), so a same-file `Box(T seed)` beside `Box(int n)` keeps them for `new Box<Object>(4)`, a
false negative. No constructor counted may mention a type variable of the class in its parameter
types: directly, in a type argument, a wildcard bound or an array (`T[]`), through the bound of the
constructor's own type variable (`<U extends T> Box(U value)`), or by naming an inner class of it
(`Linked(Node node)` in `class Linked<T> { class Node {} }`, where `Node` stands for
`Linked<T>.Node`, JLS 8.1.3), while a static member class or interface does not. One with an
unrelated type variable of its own (`<U> Holder(U value)`, `<U extends Comparable<U>> Ranked(U
value)`) does not pin the class's. A class this file declares is read from its constructors there,
a record from its components too, and a superclass's constructors are not counted (JLS 8.8). A
classpath inner class's constructors are read without the enclosing instance they take first, so in
a subclass of `Outer`, with `Outer.Box<T>` declaring `Box(int capacity)` and `Box(Collection<?
extends T> items)`, `new Box<Object>(4)` drops them and `new Box<Object>(names)` keeps them. A
try-with-resources declaration drops them the same way (`try (Res<Object> res = new Res<>(4))` ->
`try (var res = new Res<>(4))`).

| Pattern | Reason |
| --- | --- |
| A constructor counted mentions a type variable (`new ArrayList<Object>(names)`, `new AtomicReference<Object>(seed)`, `new ArrayList<Object>(pick())`, `new ArrayList<Object>(new Rows())` with a same-file `Rows extends ArrayList<String>`, a same-file `Box(T seed)` beside `Box(int n)` with `new Box<Object>(4)`, `Slots(boolean ordered, T seed)` beside `Slots(int n, String label)` with `new Slots<Object>(4, null)`, a classpath inner `Box(Collection<? extends T> items)` with `new Box<Object>(names)`) | The diamond may infer from the argument, so `var` would bind `ArrayList<String>` for `names`. Not reported under `var`, and an exact declaration moves the arguments onto its diamond (`final var copy = new ArrayList<Object>(names)`) |
| A varargs constructor (`Bag(String... names)` beside `Bag(int n)`, `Bag(T... items)`), on the classpath or in the file | It takes any number of arguments, so their count selects nothing. Kept the same way |
| A class nothing resolves (`new Widget<Object>(4)` with no `Widget` on the classpath or in the file), or a classpath class whose constructors name a type missing from the classpath | Its constructors cannot be read. Kept the same way |
| An anonymous class body with arguments (`new HashMap<Object, Object>(8, 0.5f) { ... }`) | Not reported under `var`, and an exact declaration is not reported at all. Without arguments the `<>` rewrite still applies (`new Comparator<Object>() { ... }`) |
| Constructor type arguments (`new <String> ArrayList<Object>()`) | A diamond beside them does not compile (JLS 15.9). Not reported |
| A conditional of diamonds declared with `Object` (`final ArrayBlockingQueue<Object> q = flag ? new ArrayBlockingQueue<>(4) : new ArrayBlockingQueue<>(4, true)`) | Not reported, a false negative: a declared `Object` type argument counts as a widening that a non-`new` initializer would lose (see "The initializer binds a different type") |
| A `var` resource with `Object` type arguments (`try (var res = new Res<Object>(4))`) | Not reported, a false negative: only a local `var` declaration is read for them |

## Not supported

| Pattern | Reason |
| --- | --- |
| Column out of range, or resolving to a field, a bare assignment, or a position inside an initializer (`int[] b = new int[]{2}; Object[] c = new String[]{"x"};` with the column shifted onto `b`'s `new int`) | A sibling fixer shifted the line earlier in the pass, so the reported column no longer names a convertible declaration: `var` is illegal on a field or an assignment, and a position inside an initializer names no declared type, so reading on from it would take a later declaration's `=` and `new` for this one's |
| Column landing mid-identifier, on a non-identifier, inside a string or char literal, or on a name followed by `==` | Replacing from that offset would leave the token's head behind, splice `var` into a literal, or rewrite a comparison |
| C-style array declarator (`String x[] = new String[0];`) | `var x[]` is not legal Java. In the full pipeline `ArrayTypeStyleFixer` normalises the declaration first, after which it converts |
| Explicit array initializer split across lines: the name and `=` (`final String[]` / `names = new String[]{"a"};`), the `new` (`final String[] names =` / `new String[]{"a"};`), the created type (`= new` / `int[]{1};`), its dimensions or type arguments (`new int` / `[]{1};`, `new List<` / `?>[]{list};`) or the `{` (`new int[]` / `{1, 2, 3};`) on a later line than the reported type (`does not resolve on the reported line`) | The text rewrite works on the reported line only. Skipped rather than falling through to the type-to-`var` rewrite, which would leave the violation standing |
| Explicit array initializer whose text the rewrite would drop or misread (`a comment, parenthesis, annotation or spacing`): a comment or a parenthesis between the `=` and the `new` (`= /* keep */ new int[]{1}`, `= (new int[]{1})`), a type-use annotation on the creation (`new @Ann String[]{"a"}`, `new String @Ann []{"b"}`), spacing inside the creation (`new String [] {"a"}`, a tab after `new`), a comment between the `[]` and the `{` (`new String[] /* {"z"} */ {"a"}`), or a comment inside the declared brackets (`String[/* c */] names`) | Splicing from the `=` to the `{` would delete the comment or leave the parenthesis unbalanced, and the text scan reads `Type[]` only when it is written as one run. An annotation on the declared dimensions is kept (`final String @Ann [] declared = new String[]{"d"}` becomes `final String @Ann [] declared = {"d"}`) |
| Explicit array initializer the current text no longer proves (`no longer creates the declared array type`): one that no longer creates the declared array type (`final Object[] values = new String[]{"a"}` reached with the event of a `String[]` declaration), one a sibling rewrote (`new int[]{1}.clone()`), one whose reported column a sibling shifted off the type, or a buffer that no longer parses | The check's own proof is re-read on the current text with the file's own imports: the text rewrite reads only the spelling, and would make `values` an `Object[]`. The type-to-`var` paths answer a different violation, so the event is skipped rather than handed to them |
| `<Object>` type arguments wrapped onto a later line (`final var map = new HashMap<Object,` / `Object>();`) | The list does not close on the reported line, and reading to the line end would take `Object` for the whole list and splice away the comma. The declaration already uses `var`, so it is skipped as such |
| Declared type arguments that wrap onto a later line (`Map<String,` / `Integer> m = ...`) | The `<...>` never closes on the reported line, so consuming to end-of-line would delete the rest of the declaration |
| Declared type arguments whose diamond sits on a continuation line, or whose only diamond is nested in a call argument | Only a diamond on the reported line can receive them; dropping them binds the constructor to `Object`, and moving them into a nested call would retype that call. Declared arguments that are all `Object` are dropped wherever the diamond sits when it infers `Object` on its own (`final Sized<Object> sized =` / `new Sized<>(n);` with only `Sized(int n)` becomes `final var sized =` / `new Sized<>(n);`) |
| Declared type arguments on a declaration whose buffer no longer parses | The target cannot be verified: splicing into a chain receiver's diamond retypes that receiver, and dropping them rebinds the variable |
| Multi-line block comment between the type and the name, or between the name and its `=` | The comment does not close on the reported line, so the declaration shape cannot be confirmed |
| Multi-variable declaration (`int a = 1, b = 2;`, which the check reports only as a warning) | One `var` cannot serve several declarators |
| A required conversion of a primitive declaration whose initializer no longer pins its type (`final long y = x;` with `int x`, once a sibling fix removed the `(long)` the check saw) | `var` would make `y` an `int`, so the explicit type stays. On the next run the declaration is reported as a suggestion instead |
| A required conversion of a reference declaration, a primitive array included, whose initializer no longer proves the declared type (`final List raw = typed;` with `List<String> typed`, once a sibling fix removed the `(List)` the check saw) | `var` would bind `List<String>` rather than the raw `List`, so the explicit type stays. The proof is re-read on the current text with the file's own imports, and for this row and the one above, a re-read that throws or overflows, or a buffer that no longer parses, counts as no proof, so the type stays then too and the conversion is retried on the next pass. In the full pipeline the cast removal already holds the conversion back to the next pass, where it is a suggestion, so this guards a fixer call made on the stale event |
| Declaration already uses `var` | Nothing to convert: the `<Object>` diamond or explicit-array rewrite did not apply (`var x = factory<Object>()` has no `new`, or a sibling fix in the same pass turned `new Slots<Object>(4, "a")` into `new Slots<Object>(true, "a")`, whose argument now reaches `Slots(boolean ordered, T seed)`; the check's proof is re-read on the current text), and the advisory generic-type-info warning never reaches the fixer |
| Non-`Object` generic type arguments (`<String>`) | The diamond rewrite only collapses `<Object>` |
| The type-arguments warning, driven directly (`final String typed = Outer.<String>make();`) | `cannot use 'var': the warning asks for an explicit type in place of the type arguments, not for 'var'`. A fix run never hands a warning to the fixer, so this applies only to a caller that drives the fixer itself, such as an IDE quick fix |
| Open-paren join: trailing content on the `(` line, a `(` that is only a comment's own trailing character, a `(` line that starts with an annotation, or non-annotation content between the `(` and the declaration | Joining would swallow the clause into a comment or move the declaration inside one |

Part of [auto-fix coverage](../auto-fix-coverage.md).