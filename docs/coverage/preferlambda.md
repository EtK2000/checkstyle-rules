# PreferLambdaCheck coverage

Reports an anonymous class that a lambda can replace: its type is a functional interface on the
classpath, its body declares exactly one method and nothing else, and that method reads neither
`super` nor an unqualified `this`. The message names the type as written:
`Use a lambda expression instead of anonymous 'Runnable'.`

Nothing is auto-fixed. Turning an anonymous class into a lambda is a structural rewrite: a qualified
`Outer.this` has to survive, and a lambda body shares the enclosing scope, so a method parameter
named like an enclosing local would no longer compile. In the full pipeline other fixers still run
over the reported code, so `new java.lang.Runnable() { ... }` becomes `new Runnable() { ... }`
through [PreferImport](preferimport.md) and stays an anonymous class.

## Reported

| Pattern | Notes |
| --- | --- |
| `new Runnable() { public void run() { ... } }` as an initializer, and as an argument (`new Thread(new Runnable() { ... })`) | The basic shape |
| A diamond anonymous class (`new Supplier<>() { public String get() { ... } }`) | The type arguments do not matter |
| Constructor type arguments (`new <String>Runnable() { ... }`, `new <String>Supplier<String>() { ... }`) | They do not stop the report |
| A fully qualified type (`new java.lang.Runnable() { ... }`) | The message names `java.lang.Runnable` |
| A body that reads a qualified `Outer.this` (`Outer.this.toString()`) | A lambda's `this` already means the enclosing instance, so the qualified form keeps its meaning |
| An interface whose single method is inherited from two superinterfaces that javac reads as one: `Object m()` beside `String m()`, `Object[] m()` beside `List<String>[] m()`, a raw `List[] m()` beside `List<String>[] m()`, `List<? extends Number> m()` beside `List<Integer> m()`, `void m(T)` from `Box<String>` beside `void m(String)`, and `T m()` from two superinterfaces both bound to the interface's own `T` | Same name and parameters, and one return type every other one is substitutable for, so the interface is functional (JLS 9.8) and a lambda can implement it |
| An inherited `T m()` whose `T` the interface bounds (`D<T extends Number>`) beside `Object m()` or `Number m()`, also as an array (`T[] m()` beside `Number[] m()`), and `T m()` with `T extends String` beside `String m()` | A return through a type parameter ranks by the bound the interface declares for it, so the descriptor reads `Number` (or `String`) |
| `new Runnable() { ... }` beside a nested class with another name (`abstract static class Task`), where a class named `Runnable` is nested in a sibling class that does not enclose the use (`static class Other { abstract static class Runnable {} }` beside `Holder`), where a local class `Runnable` is declared after the `new` (JLS 6.3), or in a class extending an inner class of a generic class whose `Inner` declares only another name (`Sub extends Outer<Object>.Inner` with `Task`) | None of these declarations is in scope at the `new`, so `Runnable` is still `java.lang.Runnable` |
| `new Runnable() { ... }` in a class whose supertype nothing resolves (`extends Base` with `import com.nonexistent.Base`), in a class nested in one, in an anonymous class inside one, or in a class whose same-file supertype declares no `Runnable` | An unresolved supertype is not taken to declare a member type named `Runnable`, so the report stands |

## Not flagged by check (correct behavior, not a limitation)

| Pattern | Reason |
| --- | --- |
| An anonymous subclass of an abstract class (`new AbstractClass() { void doWork() { ... } }`) | A lambda can only implement an interface |
| An anonymous annotation implementation (`new Override() { ... }`) | An annotation type is not a functional interface |
| A body with a member besides the one method (a field `int count;` next to `run()`) | A lambda has nowhere to put it |
| A body with more than one method (`new Iterator<String>() { hasNext(); next(); }`) | Not a single-method implementation |
| A body that reads an unqualified `this` (`func(this)`) or `super` (`super.toString()`) | In a lambda both bind to the enclosing instance instead of the anonymous object |
| An interface whose one abstract method declares a type parameter (`<T> T convert(Object)`), directly or inherited beside `Object m()` (`<T> T m()`) | JLS 9.8 counts it as the interface's method, but JLS 15.27.3 gives a lambda no way to declare a type parameter, so only an anonymous class can implement it |
| A sealed interface, even one with a single method | javac refuses a lambda for a sealed interface |
| An interface inheriting `void m(T)` and `void m(U)` with `U extends Number` (`Sinks<T, U extends Number>`), used as `<Integer, Integer>` | The two methods erase differently on the declaration, so the interface is not functional however a use site binds its type parameters |
| An interface inheriting `void m(T)` from `Box<T>` beside `void m(String)` (`Sinks<T>`), used as `<String>` | Same: functionality is judged on the declaration, not on the use site's type arguments |
| A classpath interface, compiled by something other than javac, inheriting `T m()` beside `String m()` where it leaves `T` unbounded (`D<T>`) | `T` is not bounded under `String`, so the returns are not substitutable and javac refuses a lambda for it. With `T extends String` declared on the interface it is reported |
| `new Runnable() { ... }` where `Runnable` is a class nested in the enclosing class (`abstract static class Runnable { abstract void run(); }`), a local class declared earlier in the method, a member type a classpath supertype declares, or a member type an inner class of a generic class declares (`Sub extends Outer<Object>.Inner` whose `Inner` declares `abstract static class Runnable`) | The simple name binds to that class (JLS 6.3, 6.4.1, 8.5), which is a class, not `java.lang.Runnable` |
| An existing lambda (`Runnable r = () -> ...`) | Nothing to replace |

A class named `Runnable` that this file's package declares in another file shadows
`java.lang.Runnable` (JLS 6.4.1). Where a `Runnable.java` source file sits beside the checked file,
`new Runnable() { ... }` is not reported, and likewise `new Supplier<String>() { ... }` beside a
`Supplier.java` under `import java.util.function.*;`. With a single-type import of the JDK interface
(`import java.util.function.Supplier;`) the anonymous class is reported as usual.

Known limitation: only a source file named `Runnable.java` in the checked file's own directory is
seen. A same-package `Runnable` in another source root, or declared in a file named after another
class, is still read as `java.lang.Runnable` and reported, even when it is an abstract class a
lambda cannot implement. Likewise a supertype declared in another file of the same package, which
the classpath does not carry, is read as declaring no member types, so a nested `Runnable` class it
passes down does not stop the report.

Known limitation: an interface inheriting a method that returns its own type parameter beside a
same-name method whose parameter differs only by being raw (`T m(List)` from `Box<T>` beside
`Object m(List<String>)`, or `T m(List<String>)` beside `Object m(List)`) is not reported, although
javac accepts a lambda for it.

Part of [auto-fix coverage](../auto-fix-coverage.md).