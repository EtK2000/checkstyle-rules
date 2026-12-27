# PreferImportCheck auto-fix coverage

`PreferImportFixer` strips a flagged fully-qualified type name down to its simple name. Where nothing
in the file binds that simple name yet, it also adds `import <FQN>;`, once however many sites ask for
it, sorted into the file's imports. It strips only to a single simple segment: a nested type gets an
import of its own (`java.util.Map.Entry` -> `import java.util.Map.Entry;` + `Entry`), never a
still-qualified `Map.Entry`, which the check would re-flag.

The check flags FQNs in type positions (fields, parameters, returns, locals, generics, casts,
`extends`/`implements`/`throws`, `new`, annotation types) and in these expression positions: static
method-call receivers (`java.util.List.of(...)`, including a `<T>` type witness), method references
(`java.lang.Thread::yield`), static field/constant access (`java.lang.Integer.MAX_VALUE`), class
literals (`java.util.List.class`), and FQNs in annotation argument values
(`@Cap(java.lang.Integer.MAX_VALUE)`). A bare simple-name receiver (`SimpleClass.method()`) is not
flagged here; that is `PreferStaticImportCheck`'s domain.

What is written in front of a type name does not matter: an annotation (`(@Ann Holder.Inner) value`,
`value instanceof @Ann Holder.Inner`, `new @Ann Holder.Inner[1]`, `@Ann Holder.Row<String>::new`) or a
constructor's type arguments (`new <String>java.util.ArrayList<Integer>()`) leaves it reported as it
would be without them. A bare name counts as a use of the name the same way: with
`import java.util.*;`, `@Ann Vector::new` keeps `com.foo.Vector` elsewhere in the file from being
reported. Only a type fits there, as in `Vector::new`, `Iterator<String>::hasNext` or
`UUID[]::hashCode`, so that holds even next to a variable of that name. `List::toString` next to a
variable `List` reads the variable, and is no use of the type.

Generic type arguments are flagged in every context they appear in (declared types, `new`
expressions, method-call and method-reference type witnesses, and casts), including wildcard bounds
(`? extends java.util.Map`), an off-classpath one included (`new ArrayList<com.foo.Unknown>()` ->
`import com.foo.Unknown;` + `new ArrayList<Unknown>()`).

A qualified name whose leading segment names an enclosing type (`Enclosing.Nested` used inside
`Enclosing`) is not flagged, since the simple name already denotes that type.

When a segment before the last carries type arguments (a diamond counts), only the part up to and
including the first such segment is reported: `com.foo.Outer<String>.Inner` reports `com.foo.Outer`,
`Chain.Mid<String>.Leaf` reports the nested type `Mid` qualified through `Chain`, and
`Box<String>.Item` is not reported, since importing `Item` would name the raw owner's member type.
Type arguments on the last segment alone do not change which part is reported. A method reference
whose qualifier carries type arguments on any segment, the last included
(`com.foo.Outer<String>.Inner::value`, `java.util.List<String>::size`), names a type, so it is
reported the same way as a type position, even next to a variable of the shortened name.

An expression-position qualifier (static call receiver, static field access, method reference,
annotation argument value) is not flagged where a variable named like its simple name is in scope.
Java reads the shortened name as that variable (JLS 6.4.2 obscuring), so `Charset.defaultCharset()`
with a local `Charset` would not compile, and `Integer.MAX_VALUE` with an `Integer Integer` local
would quietly read the static through the variable. The qualified name is what the code needs there,
and no import can change that. A variable named like the name's first segment counts too: with a
field or parameter `Root java` in scope, `java.net.URLEncoder.encode("x")` reads `java` as that
variable (JLS 6.5.2), so it is a field access, not the JDK class. These count as variables:

- locals, including one whose own initializer or annotation holds the qualifier, and one declared in
  an earlier group of a `case:` switch
- method, constructor, lambda and catch parameters, seen from the method's and the parameter's own
  annotations too, as javac does
- `for`, for-each and try-with-resources variables
- fields of an enclosing type or of a supertype declared in the same file, interface constants,
  record components and the enum constants of an enclosing enum
- a pattern variable in an enum constant's arguments
- a field passed down by a supertype declared outside the file (an `extends`/`implements` type, or
  the type an anonymous class extends) when that supertype loads on the checkstyle classpath: a
  public one, a protected one, or a package-private one declared in this file's package; a private
  one never. A supertype's simple name is read the way javac reads it, nearest scope first: a local
  class declared earlier in an enclosing block, then each enclosing class body from the inside out,
  where a member type the body declares or inherits from a supertype in this file or on the
  classpath counts (`static class Mid extends LibOuter { static class Sub extends Inner {} }`, with
  `LibOuter` on the classpath, names `LibOuter.Inner` even when an outer class or the file's top
  level declares an `Inner`), then a single-type import, a top-level type of the file, a static
  member type a single static import brings in, from a classpath class or one declared in this file
  (`import static a.Outer.Inner;` + `extends Inner`, and
  `import static java.awt.geom.Point2D.Double;` + `extends Double` names `Point2D.Double`, not
  `java.lang.Double`), then the package, and last the on-demand imports, `java.lang` and the static
  member types a static on-demand import brings in, together. An anonymous class's type is read from
  the scope of its `new`. A single static import of a field or method of the name names no type, so
  the next one is read. An enclosing body whose supertype cannot be read, a static-import class that
  cannot be read, or two different answers at the on-demand level leave the supertype unknown. A
  dotted name (`LibOuter.Inner`, `Enclosing.Holder.Inner`) is read through its head
- a field or member type of the name a single static import brings in, from a class it can read
  (one whose class cannot be read leaves the qualifier a warning, see below)
- a static field a static on-demand import (`import static a.B.*;`) brings in, when `B` loads: a
  public one, or a protected or package-private one declared in this file's package. When `B` is
  declared in this file, any field or enum constant of the name it declares counts, and so does a
  field its supertypes pass down, read the same way

When the answer depends on a class the check cannot read, the name is reported as the warning
`Consider an import instead of fully qualified name '...'; a class this file cannot read may give the
short name another meaning.`, which the fixer leaves alone. A class cannot be read when its name does
not resolve, it does not load (any class of the project's own sources, which are not on the checkstyle
classpath), or it loads with member or field types missing. At every position, type positions and
class literals included, that happens when an enclosing body has a supertype that cannot be read and
no body nearer the site has a member type of the simple name, when a single static import of the
simple name names a class that cannot be read, and when a static on-demand import's class cannot be
read and an on-demand import brings in the name itself (the `java.lang` type of its simple name, or
`import java.util.*;` + `java.util.Map`). For an expression qualifier it also
happens when nothing above already binds a variable of the name and a supertype of an enclosing body,
or a static import's class, cannot be read the same way. A proven binder still wins: a single-type
import of the name beside the static import (`import java.lang.Thread.State;` +
`import static com.example.Missing.State;` + `java.lang.Thread.State` is still stripped), a
same-package type beside a static on-demand import, a nearer body that reads (`java.lang.Thread.State`
in `static class Worker extends java.lang.Thread` nested in a class extending an unreadable one is
still stripped), and, for an expression qualifier, a local or parameter of the name or a readable
supertype passing the field down, which leave it unreported. A type position beside such a local is
still the warning, since a variable never takes over a type name.

A type-import-on-demand (`import java.util.*;`, `import java.util.Map.*;`) never counts as taking the
short name, but it decides two answers, at every position. Only an on-demand import of a package or
class in `java.*` can be read, since no class outside the JDK may be declared there: it lacks the name
when no such class loads. Where an on-demand import brings in the reported name itself, an import of
its own package or class, or the implicit `java.lang` one for a `java.lang` type, the name is an error
and stripped when every other on-demand import provably lacks the name (`import java.util.*;` +
`java.util.Map`, `import java.io.*;` + `import java.util.*;` + `java.util.Map`, `import java.util.*;` +
`@java.lang.SuppressWarnings`, `import java.util.Map.*;` + `java.util.Map.Entry`), and the warning
when another one may bring in a type of the name: one outside `java.*` (`import foo.*;`,
`import javax.annotation.*;` + `java.lang.Runnable`), one that holds another type of the name
(`import java.awt.*;` + `import java.util.*;` + `java.util.List`), or a static on-demand import
whose class cannot be read. Where no on-demand import brings the name in, it is the usual error,
whatever other on-demand imports the file has (`import java.awt.*;` + `java.util.List`), unless no
prefix of the name loads as a class, its first segment does not start with a lowercase letter, and
an on-demand import outside `java.*` may hold a type named like that segment, which would make the
name a member type reached through that type (`import foo.*;` + `Map.Entry`, `_x.example.Widget` or
`$x.example.Widget`): the warning. A first segment starting lowercase is taken as a package, by
naming convention, so `import foo.*;` + `com.example.Widget` is the usual error. A static on-demand
import is no type-import-on-demand, and an `import` line inside a comment or text block is no import.

A name that needs a new import is held to the uses of its simple name the file writes bare elsewhere,
since the import would take each of them over. A bare use that a variable, a type of the file, a
member type a supertype passes down or a single-type import already binds does not count. Where a
type-import-on-demand provably gives one of the others that name (`import java.awt.*;` +
`List awtList;` + `java.util.List<String> names;`), and no variable of it may be in scope there, the
qualified name is not reported: the import would turn the bare `List` into `java.util.List`. Where
the binding of such a bare use cannot be decided, the name is the `prefer.import.warning` warning
instead: an on-demand import whose package cannot be read (`import foo.*;` + `Widget bare;` +
`com.unknown.Widget`), a class this file cannot see that binds it (`BuildConfig.DEBUG` +
`com.foo.BuildConfig`, a `permits Circle` clause + `com.foo.Circle`), a supertype that cannot be read
(a `Widget` field inside `class Sub extends Missing`), or a static on-demand import whose class
cannot be read, which may bring in a field named like the head of a bare dotted use
(`import java.awt.*;` + `import static com.unknown.Missing.*;` + `List.TOP_ALIGNMENT` +
`java.util.List`). A static on-demand import whose class cannot be read with no bare use leaves the
name the usual error (`import static com.unknown.Missing.*;` + `java.util.List<String> names;`). A
name whose first segment is a type rather than a package and whose prefix does not load
(`MissingOwner.Inner`, `Map.Entry` beside `import java.util.*;` alone) is the warning too, since that
type cannot be resolved. Bare uses count at every position: a field, local, parameter or return type,
a type argument or bound, an array, a cast, `instanceof`, `extends`, `implements`, `permits`,
`throws`, `catch`, `new`, an annotation, a class literal, a method reference, the head of a call or
field access, and inside lambdas, anonymous classes and initializers, above or below the site. A
method named like it (`this::List` + `void List() {}`) is no bare use.

In an Android module, a reported class named `R` (`android.R` in `android.R.id.content`,
`com.google.android.material.R`) that no file of the module imports is reported as the warning
`Consider an import instead of fully qualified name '...'; no file in this project imports it, the
usual Android way to keep it apart from the app's R.`, which the fixer leaves alone. Android code
keeps such an `R` qualified so it never clashes with the app's own `R`. A module is Android when
`android.R` loads from its classpath or it has a `src/main/AndroidManifest.xml`. Once any file in any
of the module's `src/<set>/java` roots imports that `R` or one of its member types
(`import android.R;`, `import android.R.id;`, `import android.R.*;`), the checked file's own imports
included, it is the usual error again. A static import of its members
(`import static android.R.id.content;`) does not count, since it never names `R` or its member
types. Each `R` counts on its own: importing `com.google.android.material.R` leaves `android.R` a
warning. Outside an Android module a class named
`R` is an error like any other, and so is a name only close to it (`com.lib.Rs`, `com.lib.r`,
`com.lib.R.Inner`). An `R` the file imports binds the short name, so the other one stays unreported
as above (`import com.example.app.R;` + `android.R`). In an Android module, a file that writes a
bare `R` no single-type import binds, as a type or at the head of a dotted name (`R.layout.main`,
`R main;`), uses the app's own `R` from its package, which the build generates and the check usually
cannot load, so a reported class named `R` there is not reported at all, even once the module
imports it: importing it would shadow the app's `R`. A declaration named `R` (`int R = 0;`) does not
count, nor does an import or package name starting with it (`import R.util.Foo;`), and neither does a
name only close to it (`Rs.layout.main`). Nor does a bare `R` that a type
parameter in scope (`<R> R first(List<R> list)`, `class Box<R> { R value; }`) or a type the file
declares or inherits (a member or local class `R`) binds where it is written, since that `R` is the
other type; one bare `R` left unbound anywhere in the file is enough.

In an expression, a member type a static field of the same name hides is no type: after a type name a
field outranks a member type (JLS 6.5.2). So the reported part of an expression qualifier stops at the
owner when the next segment is also a field this file can see
(`com.example.Holder.Inner.length()`, `Holder` holding both a `public static String Inner` and a
member class `Inner`, the shape a Kotlin companion compiles to): `Holder.Inner.length()` +
`import com.example.Holder;`. A private field of the name hides nothing, so the member type is reported
(`com.example.Holder.Hidden.length()` -> `Hidden.length()`). Where the owner's fields cannot be read,
the owner is the `prefer.import.warning` warning instead.

Class literals (`java.nio.charset.Charset.class`), constructor references
(`java.lang.StringBuilder::new`) and method references through a qualifier carrying type arguments
(`java.util.List<String>::size`) name a type outright, so they are still flagged next to such a
variable, as is every type position (`a.b.C x`, `new a.b.C()`, casts, `instanceof`, generics,
annotation types, `extends`/`implements`/`throws`). The other usages in the file are unaffected:
each site is reported and shortened on its own, through an import the file has or the fix adds, so
a site left qualified still compiles beside a shortened one.

## Supported (auto-fixable)

| Pattern | Replacement | Notes |
| --- | --- | --- |
| Simple name has an existing single-type import (`import java.util.Map;` + `java.util.Map<...>`) | Strip to `Map` | The matching import is kept |
| The single-type import written across lines or sharing its line with another import (`import com.foo.` / `Thread;` + `com.foo.Thread worker;`, `import java.util.List; import java.util.concurrent.Future;` + `java.util.concurrent.Future<List<String>>`) | Strip to `Thread`, `Future<List<String>>` | The import is read as javac reads it, so it outranks a `java.lang`, sibling-source or dependency type of the name as usual. A name the import binds to another type (`com.bar.Thread` beside it) is not reported |
| Nested type with an exact nested-type import (`import java.util.Map.Entry;` + `java.util.Map.Entry`) | Strip to `Entry` | The exact nested import only; an outer-only import is not enough (see skips) |
| Same-package type with a sibling source in the same package (`Foo.java` alongside) | Strip to `Foo` | No import needed |
| Same-package type contributed by a dependency (`pkg.Foo` where the file is in `pkg`) | Strip to `Foo` | No import needed; a dependency class in the same package counts too, also one named like a `java.lang` type (`pkg.Process` -> `Process`), which it outranks (JLS 6.4.1) |
| A type of the file's own package that cannot be loaded (`com.example.app.Unknown` in package `com.example.app`), or a name whose simple name already names that same type where it is written: a member type the enclosing class inherits (`java.lang.Thread.State` inside `class Worker extends Thread`, also beside `import com.foo.State;`) or one a static on-demand import brings in (`import static java.util.Map.*;` + `java.util.Map.Entry`, `java.util.Map.Entry.comparingByKey()`), also beside on-demand imports that provably lack the name or bring in that same type (`import java.io.*;`, `import static java.lang.Math.*;`, `import static java.util.AbstractMap.*;`) | Strip to `Unknown`, `State`, `Entry` | No import added. The inherited member type outranks the import of another `State` (JLS 6.4.1), so that import stays and none goes in beside it |
| A name whose same-package namesake has a source file named like no type (`_Widget.java` or `widget.java` beside `com.other._Widget widget;`) | `_Widget widget;` + `import com.other._Widget;` | Such a file is no same-package type to the check, so the single-type import goes in and outranks it |
| `java.lang` type (`@java.lang.SuppressWarnings`, `java.lang.Runnable`), also beside type-imports-on-demand that all provably lack the name (`import java.util.*;` + `@java.lang.SuppressWarnings`, `import java.util.Map.*;` + `java.lang.Runnable`) or a static on-demand import that brings in no member type of the name (`import static java.lang.Math.*;`) | Strip to simple name | `java.lang` is implicitly imported; no import added |
| Type with a type-import-on-demand of its own package or class, every other on-demand import provably lacking the name (`import java.util.*;` + `java.util.Map<String, Integer>`, also beside `import java.io.*;`; `import java.util.Map.*;` + `java.util.Map.Entry`; `import java.lang.Thread.*;` + `import java.util.Map.*;` + `java.lang.Thread.State`) | Strip to `Map`, `Entry`, `State` | No import added. A single-type import of the name outranks every on-demand import (`import java.util.Map;` + `import foo.*;` + `java.util.Map` -> `Map`) |
| No single-type import, same-package type, `java.lang` type or on-demand import binds the simple name, whatever other on-demand imports the file has (`java.util.List<String> names;`, `import java.awt.*;` + `java.util.List`, `com.foo.Outer<String>.Inner`, `java.time.Instant.now()`, `@javax.annotation.Nullable`, `throws java.io.IOException`) | `List<String> names;` + `import java.util.List;`, `Outer<String>.Inner` + `import com.foo.Outer;`, `Instant.now()` + `import java.time.Instant;` | The import goes into the group of its first package segment, sorted, or opens a new group; in a file with no imports it goes below the `package` line, a blank line on each side, and in a `package-info.java` below the annotated `package` line. Every site of the same type shares the one import (`java.util.List<String> first;` + `java.util.List<String> m(java.util.List<String> items)` -> one `import java.util.List;`) |
| Nested type whose simple name nothing binds, the outer type imported or not (`java.util.Map.Entry` with only `import java.util.Map;`, `com.foo.Outer.Mid<String>.Leaf` with only `import com.foo.Outer;`) | `Entry` + `import java.util.Map.Entry;`, `Mid<String>.Leaf` + `import com.foo.Outer.Mid;` | The nested type's import sorts above its owner's. An owner import nothing uses any more is removed in the next pass (`import java.util.Map;` + `java.util.Map.Entry<String, String> entry;` -> `import java.util.Map.Entry;` + `Entry<String, String> entry;`) |
| Simple name declared as a type or type parameter in this file that does not bind it at the site: the name is the type itself (`com.example.Outer.Leaf leaf;` inside `Outer`, which declares `Leaf`, at any depth, or `com.example.Sprocket` beside a top-level `class Sprocket {}`, or a record's member type in its components, which outranks a type parameter of the same name: `record R<Node>(com.example.R.Node node) { static class Node {} }`), or the declaration is out of scope there (a member type of another class: `class Holder { static class Entry {} }` + `java.util.Map.Entry<String, String> entry;` in a sibling class, also beside a bare `Entry` inside `Holder`; a member type in its own class's `extends` or `implements` clause: `implements Comparable<java.util.Map.Entry<String, String>>` beside a member `Entry`; a local class declared after the site; another method's type parameter) | `Leaf leaf;`, `Sprocket`, `Node node`, `Entry<String, String> entry;` + `import java.util.Map.Entry;` | The import binds only where no nearer declaration of the name does (JLS 6.4.1), so a bare `Entry` inside `Holder` still names `Holder.Entry` |
| Multiple FQNs on one line (`java.util.List<java.util.Map<...>>`) | Each stripped | One violation per site |
| Any alternative of a multi-catch (`catch (IllegalStateException \| java.io.UncheckedIOException e)`, `catch (java.io.UncheckedIOException \| java.util.ConcurrentModificationException e)`) | `catch (IllegalStateException \| UncheckedIOException e)` + `import java.io.UncheckedIOException;`, `catch (UncheckedIOException \| ConcurrentModificationException e)` + both imports | Each alternative is judged on its own, so one may be a warning or stay qualified beside a shortened one |
| Qualifier carrying type arguments with the reported part imported (`import com.foo.Outer;` + `com.foo.Outer<String>.Inner`) | Strip to `Outer<String>.Inner` | Only the reported part loses its package; type arguments and the rest of the path are kept |
| A comment naming a type between `new` or `@` and the reported name (`new /* was java.util.List */ java.util.ArrayList<String>()`, `@/* see java.lang.Override */ java.lang.Deprecated`) | Strip the reported name only: `new /* was java.util.List */ ArrayList<String>()` | The comment is left exactly as written |
| A line break outside the reported name: between `new` / `@` and the name (`new` / `java.util.ArrayList<String>()`, `@` / `java.lang.Deprecated`), after the reported part (`com.foo.Outer<String>` / `.Inner`), or after the type a member is read from (`java.lang.Integer.` / `MAX_VALUE`, `java.util.Collections.` / `<String>emptyList()`) | Strip the reported name on its own line: `Outer<String>` / `.Inner`, `Integer.` / `MAX_VALUE` | The line break is left as written |
| A comment inside the reported name on one line (`java.util.Map./* owner */Entry`, `java/* a */.util.List`, `com.foo/* c */.Outer<String>.Inner`, `java/* a */./* b */util/* c */./* d */List`) | `/* owner */ Entry`, `/* a */ List`, `/* c */ Outer<String>.Inner`, `/* a */ /* b */ /* c */ /* d */ List` | Every comment inside the name moves in front of the simple name, in source order, each followed by a space and spaced from a `/` it would otherwise join (`total /java.lang./* c */Integer.MAX_VALUE` -> `total / /* c */ Integer.MAX_VALUE`). A comment outside the name stays where it is (`/* c */java.util.List` -> `/* c */List`). A doc comment where the name starts a member or top-level declaration goes after the simple name instead, since in front it would document the declaration (`java.util./** doc */List a;` -> `List /** doc */ a;`, `com.foo./** doc */@Ann` / `Outer field;` -> `@Ann` / `Outer /** doc */ field;`), along with the other comments inside the name; after a modifier or an annotation it stays in front (`private java.util./** x */List a;` -> `private /** x */ List a;`), and so does an empty `/**/`. A statement in a method body documents nothing, so there it stays in front too (`java.util./** doc */Collections.shuffle(names);` -> `/** doc */ Collections.shuffle(names);`) |
| Whitespace inside the reported name (`java . util . List`, `java.util .List`, `java. util.Set`, a tab after a `.`) | `List`, `Set` | |
| A line break inside the reported name, before or after a `.`, over any number of lines, blank ones included, reported on its first or a later line (`java.util.Map.` / `Entry<String, String> entry;`, `java.util.Map` / `.Entry<String, String> entry;`, `com.foo` / `.Outer<String>.Inner wrapped;`, `java.` / `util.` / `List field;`) | Folded onto the name's first line: `Entry<String, String> entry;`, `Outer<String>.Inner wrapped;` | The text before the name on its first line and after it on its last line is kept as written (`Object field = new` / `java.util.` / `ArrayList<String>();` -> `Object field = new` / `ArrayList<String>();`, `java.util.` / `List.of("""` -> `List.of("""`). The folded line may end up longer than the line limit. When folding would put code under a tool directive acting on the line it is written on, one trailing the name's last line (`Object value = java.util.` / `List.of(); // NOSONAR`, also `// NOPMD`, `// CHECKSTYLE.SUPPRESS: X`, `/* NOSONAR */`) or a block comment in front of the name on its first line (`/* NOSONAR */ Object value = java.util.` / `List.of();`, also one closing there, `/* NOSONAR` / ` */ Object value = java.util.` / `List.of();`), the line break stays and only the name is rewritten: `Object value =` / `List.of(); // NOSONAR`. So does a directive right after the name with no space between (`List/* NOSONAR */.of();`). One on a later line than the name's last folds as usual (`Object value = java.util.` / `List.of("""` / `body` / `"""); // NOSONAR` -> `Object value = List.of("""`), and so does a trailing comment that is no directive, a folding-region marker included (`List.of(); // region Tuning` -> `Object value = List.of(); // region Tuning`). The first line keeps what came before the name, without trailing whitespace, and the name's `//` comments; its block comments go in front of the simple name on the last line. With nothing but indentation before the name it folds as usual (`java.util.` / `List field; // NOSONAR` -> `List field; // NOSONAR`) |
| A comment inside a reported name written across lines (`java.util.Map. // owner` / `Entry<String, String> entry;`, `java.util.` / `/* owner */` / `Map.Entry<String, String> entry;`, `java./* a */util. // b` / `Map.Entry<String, String> entry;`) | `Entry<String, String> entry; // owner`, `/* owner */ Entry<String, String> entry;`, `/* a */ Entry<String, String> entry; // b` | A block comment goes in front of the simple name, its lines joined with a single space (`java.util./* first` / `second */List field;` -> `/* first second */ List field;`). The `//` comments become one trailing comment at the end of the folded line, after any comment already there (`List field; /* closed */ // owner`, `java. // a` / `util. // b` / `List field;` -> `List field; // a b`). When the folded line leaves a block comment open or opens a text block, that comment goes on its own line above the statement the name is in, at the statement's indentation (`java.util. // owner` / `List field; /* starts` / `ends */` -> `// owner` / `List field; /* starts` / `ends */`, `final Object text =` / `java.util. // owner` / `List.of("""` -> `// owner` / `final Object text =` / `List.of("""`), and above a block comment that statement's first line starts inside. For a name in a top-level type's header or annotations, the statement is that type, so the comment goes above its first line, its annotations included, never above the `package` line or the imports (`@Schema(type = java.lang. // boxed` / `Integer.class) /* starts` -> `// boxed` / `@Schema(type = Integer.class) /* starts`). It also goes above the tool directives on lines of their own right above the statement that act on it, blank lines and other comments between included (`// language=JSON`, `//noinspection unused`, `//noinspection unused` / blank line / `java.util. // owner` -> `// owner` / `//noinspection unused` / blank line / `List field; /* starts`), so they still act on the statement: `// owner` / `// language=JSON` / `Object text = List.of("""`. A directive that does not act on the lines below, one switching a tool off or on (`// @formatter:off`), stays above the comment. The statement is the whole statement of a block, a braceless body included (`if (flag)` / `text = java.util. // owner` / `List.of("""` -> `// owner` / `if (flag)` / `text = List.of("""`), and one starting on a text block's closing line starts with that text block's statement (`String lead = """` / `a` / `"""; Object text = java.util. // owner` -> `// owner` above `String lead = """`). A file holding a Checkstyle suppression comment counting lines (`// CHECKSTYLE IGNORE MagicNumber FOR NEXT 1 LINES`) is not fixed at all (see [auto-fix coverage](../auto-fix-coverage.md)) |
| A type-use annotation on the reported name's last segment (`List<java.util.@Ann Map>`, `new java.util.@Ann ArrayList<String>()`, `void m(com.foo.@A @B Outer outer)`, `com.foo.@Ann` / `Outer<String>.Inner annotated;`, `com.foo.Outer.@Ann` / `Inner field;`) | `List<@Ann Map>`, `new @Ann ArrayList<String>()`, `void m(@A @B Outer outer)`, `@Ann` / `Outer<String>.Inner annotated;`, `@Ann` / `Inner field;` | The annotation still sits on the same type. Everything from its `@` to the end of the name is kept as written, comments and line breaks included (`void m(com.foo./* a */@Ann /* b */Outer outer)` -> `void m(/* a */ @Ann /* b */Outer outer)`). Its `@Target` does not matter, in a declaration's type too (`com.foo.@Ann Outer field;` -> `@Ann Outer field;`): javac applies the annotation to the type there, and to the declaration as well when its `@Target` allows both (JLS 9.7.4) |

## Not supported

| Case | Why |
| --- | --- |
| A name an on-demand import brings in, beside another on-demand import that may bring in a type of the same simple name (`import foo.*;` + `java.lang.Runnable`, `import javax.annotation.*;` + `java.lang.Runnable`, `import foo.*;` + `import java.util.*;` + `java.util.Map` and `java.util.Map.class`, `import java.awt.*;` + `import java.util.*;` + `java.util.List`, `import java.lang.Thread.*;` + `import java.util.concurrent.Future.*;` + `java.lang.Thread.State`), or beside a static on-demand import whose class cannot be read (`import static com.example.Missing.*;` + `import java.util.*;` + `java.util.Map`). The same holds for a member type a static on-demand import brings in, at any position, beside a type-import-on-demand that may bring in another type of the name (`import com.example.*;` or `import java.security.KeyStore.*;` + `import static java.util.Map.*;` + `java.util.Map.Entry` and `java.util.Map.Entry.comparingByKey()`) or another static on-demand import whose class cannot be read, listed before or after it (`import static com.example.Missing.*;` + `import static java.util.Map.*;` + `java.util.Map.Entry`, `java.util.Map.Entry.comparingByKey()` and `java.util.Map.Entry.class`) | Reported as the `prefer.import.warning` warning and not fixed: an on-demand import outside `java.*` cannot be read, and two on-demand imports bringing in the same simple name make it ambiguous |
| A member type written through a class or interface that inherits it rather than declares it, at a type position (`java.util.HashMap.Entry<String, String> entry;`, `java.util.SortedMap.Entry`, `java.util.LinkedHashMap.SimpleEntry`, `new java.util.HashMap.SimpleEntry<>("a", "b")`, `Comparable<java.util.HashMap.Entry<String, String>>`, `implements java.util.HashMap.Entry<String, String>`, `extends java.util.HashMap.SimpleEntry<String, String>`, a method reference with type arguments `java.util.HashMap.Entry<String, String>::hashCode`, the same through a subclass on the classpath, or beside `import java.util.HashMap.*;`, which javac reads as bringing in only the member types `HashMap` declares) | Reported as the `prefer.import.noncanonical.warning` warning and not fixed: an import has to spell the type's canonical name (`java.util.Map.Entry`), not the name written (JLS 7.5.1). The canonical name written out is the usual error, fixed with an import (`new java.util.AbstractMap.SimpleEntry<>("a", "b")` -> `new SimpleEntry<>("a", "b")` + `import java.util.AbstractMap.SimpleEntry;`), also when its simple name starts lowercase (`com.example.Outer.inner value;` -> `inner value;` + `import com.example.Outer.inner;`). A name past a classpath class whose member types cannot be read (one of them needs a class missing from the classpath) may be either, so it is the `prefer.import.warning` warning, as is a noncanonical name beside a bare use of its simple name that an on-demand import outside `java.*` may bind (`import com.other.*;` + `Entry<String, String> bare;`). At an expression position only the owner that loads is reported, the usual error (`java.util.HashMap.Entry.comparingByKey()`, `java.util.HashMap.Entry.class`, `java.util.HashMap.SimpleEntry::new` -> `HashMap.Entry.comparingByKey()` + `import java.util.HashMap;`) |
| A name no prefix of which loads as a class and whose first segment does not start with a lowercase letter, beside an on-demand import outside `java.*` (`import foo.*;` + `Map.Entry`, `_x.example.Widget`, `$x.example.Widget`) | Reported as the `prefer.import.warning` warning and not fixed: the on-demand import may bring in a type named like the first segment, making the name a member type reached through it. A lowercase first segment is taken as a package by naming convention (`import foo.*;` + `com.example.Widget` is the usual error, fixed with an import). Beside only `java.*` on-demand imports that lack it (`import java.io.*;` + `Map.Entry`) it is the usual error too |
| A multi-catch alternative after the first with an annotation on its last segment (`catch (IllegalStateException \| java.util.@Ann NoSuchElementException e)`, `\| java.lang.@Ann IllegalStateException`, `\| com.foo.@Ann Outer.@Ann Failure`) | Reported as the `prefer.import.annotated.warning` warning and not fixed: Checkstyle does not see an annotation written right after a `\|`, so once the name is shortened to `\| @Ann NoSuchElementException`, `UnusedImportsCheck` would report the import of `Ann`. The first alternative is still fixed (`catch (java.io.@Ann UncheckedIOException \| ...)` -> `catch (@Ann UncheckedIOException \| ...)`) |
| Type-use annotation on a segment before the last of the reported name (`com.foo.@Ann Outer.Inner` with `import com.foo.Outer.Inner;`, also when the last segment is annotated too) | `cannot shorten the name: a type annotation sits on an enclosing segment, which the short name would drop`, also when only the owner is imported (`com.foo.@Ann Outer.Inner` with only `import com.foo.Outer;`) |
| An annotation on the reported name's last segment that is also written in front of it (`@Both` / `java.util.@Both List<String> field;`, `<T> @Both java.util.@Both List<T> make()`, `void m(@Both java.util.@Both List<String> names)`, `record R(@Both java.util.@Both List<String> names) {}`, `catch (@Both java.io.@Both UncheckedIOException e)`), compared by simple name | `cannot shorten the name: an annotation on its last segment is also written in front of it, and the two would end up on the same type`: in front of a package the first one applies to the declaration alone, but in front of the short name to the type as well (JLS 9.7.4), and javac rejects one annotation written twice there unless it is repeatable. One written on an array dimension (`java.util.@Both List<String> @Both []`) or around a type argument (`@Both` / `java.util.Map<String, java.util.@Both List<String>> field;`) is not in the way |
| A tool directive comment inside a reported name written across lines, where folding the name would join it to another line (`java.util. // NOSONAR` / `List field;`, `java.util./* NOSONAR */` / `List field;`), a folding-region marker among them (`java.util. // region Tuning` / `List field;`), and a Checkstyle `CHECKSTYLE:OFF` / `CHECKSTYLE:ON` comment inside the name even on one line (`java.util./* CHECKSTYLE:OFF */List field; /* CHECKSTYLE:ON */`) | `cannot shorten the name: a tool directive comment inside the name cannot be moved without changing what it applies to`. `SuppressionCommentFilter` compares its tags with a violation by column as well as line, so moving one along its line changes what it covers. Any other directive on one line moves in front of the simple name like any comment (`java.util./* NOSONAR */List field;` -> `/* NOSONAR */ List field;`), and one ahead of an annotated last segment stays with the annotation (`com.foo./* NOSONAR */@Ann` / `Outer field;` -> `/* NOSONAR */ @Ann` / `Outer field;`), since the line break before the type stays |
| A `//` comment inside a reported name written across lines, holding a unicode escape that reads as a line break (`java.util. // owner \u000A` / `List field;`) | `cannot fix: a Unicode escape in the file ends a comment or a literal early or keeps one open, so javac reads other code there than the fixers do, and no fixer runs on the file` |
| Expression qualifier, with no variable of its simple name in scope, inside a type whose supertype cannot be read, or next to a static import of that name or a static on-demand import whose class cannot be read (the name does not resolve, the class is not on the checkstyle classpath, or its field types are missing) | Reported as the `prefer.import.warning` warning and not fixed: the unread class may declare a field of that name, which would take over the short name |
| A name at any position inside a type whose nearest enclosing body with a member type of that name, or with a supertype that cannot be read, has such a supertype, even when a class further out passes down a readable one (`java.lang.Thread.State` and `java.lang.Thread.State.class` inside `static class Sub extends Missing`, and `extends java.util.ArrayList<String>` on a class nested in one extending `Missing`) | Reported as the `prefer.import.warning` warning and not fixed: that supertype may pass down a member type of the same name. A nearer body that reads decides instead (see the warning paragraph above) |
| A class named `R` in an Android module that no file of the module imports (`android.R.id.content`, `com.google.android.material.R.attr.colorPrimary`) | Reported as the `prefer.import.r.warning` warning and not fixed: keeping it qualified is how Android code tells it apart from the app's own `R` (see the Android paragraph above) |
| A name next to a single static import of its simple name whose class cannot be read (does not load, or is declared in this file with a supertype that cannot be read), at any position (`import static com.example.Shapes.Double;` + `java.lang.Double field;`, `java.lang.Double.MAX_VALUE`, `java.lang.Double.class`; `import static com.example.Missing.Entry;` + `com.example.Entry` in package `com.example`), or a name an on-demand import brings in next to a static on-demand import whose class cannot be read (`import static com.example.Missing.*;` + `java.lang.Double`) | Reported as the `prefer.import.warning` warning and not fixed: the unread class may bring in a member type of the same name, which a single static import ranks above the package and `java.lang`, and a static on-demand one beside `java.lang`. A single-type import of the name outranks both, and a same-package type outranks a static on-demand import, so those sites are still errors and stripped (`com.example.Entry` next to `import static com.example.Missing.*;` in package `com.example` -> `Entry`; `import java.util.List;` + `import static com.example.Shapes.List;` + `java.util.List.class` -> `List.class`). An expression qualifier there (`java.util.List.of()`) stays the warning, since a field the single static import may bring in would obscure the type (JLS 6.4.2) |

## Not flagged by check (shortening would compile)

The scope rules above lean towards leaving a qualified name alone. These sites are not reported
even though the short form would compile:

| Case | Why |
| --- | --- |
| A pattern variable of that name anywhere in the enclosing method, constructor, initializer or field initializer, even where it is out of scope (the `else` of a positive `instanceof`, another `case`, the right of a non-short-circuit `&`, the `then` of a negated `instanceof`) | Pattern scoping is followed only into an `if`'s `then` branch and an `&&`; anywhere else the pattern may be the variable in scope |
| The iterable expression of a for-each loop whose variable has that name | The loop variable is treated as in scope for the whole loop header |
| A field of that name a same-file static on-demand owner declares as an instance field | Any field the same-file owner declares counts, static or not |
| A class nested in one whose supertype cannot be read, extending a type by its simple name (`class A extends Unreadable { static class B extends LibType {} }`), reported as the warning rather than the error, even when a class further out passes down a readable member type of that name | The unread supertype may pass down a member type of that name, so `B`'s own supertype is not known either |
| A field of that name a supertype declared in this file declares privately | Any field a same-file supertype declares counts, private or not |
| A supertype named after a `java.lang` or on-demand imported type (`extends Thread`) in a file with a static on-demand import whose class cannot be read, reported as the warning rather than the error | The unread class may bring in a static member type of that name, which would make the name ambiguous |

## Not flagged by check (the name is not the imported type)

| Case | Why |
| --- | --- |
| A dotted name whose head names an enclosing type, even where the whole name also loads as a class (`java.lang.Runnable f` inside `static class java { static class lang { static class Runnable {} } }`) | The enclosing type obscures the package of the same name (JLS 6.4.2), so the name is that class's own member type, never the JDK's `Runnable`, and an import would make it name another type |

## Not flagged by check (no import can name it)

| Case | Why |
| --- | --- |
| In a file of the unnamed package, a member type written through a class of that package that loads, at any position (`Outer.Inner site;`, `Outer.Inner.class`, `new Outer.Inner()`, `Outer.Inner.make()`, `Outer.Mid.Leaf`, `Comparable<Outer.Inner>`, `extends Outer.Inner`, `Outer.Inner::new`) | No import can name a type of the unnamed package (JLS 7.5). The other names on the line are still reported (`java.util.function.Supplier<Object> site = Outer.Inner::new;` reports `java.util.function.Supplier`), as is a name through a class of a named package there (`lib.Thing`, `java.util.Map.Entry`). Where `Outer` does not load, a type-position name is the `prefer.import.warning` warning, since its first segment is a type that cannot be resolved, while a call through it (`Outer.Inner.make()`) is not reported |

## Not flagged by check (the short name names another type)

| Case | Why |
| --- | --- |
| A name, at any position, whose simple name already names another type where it is written, read nearest scope first (JLS 6.4.1, 6.5.5.1): a type parameter in scope (`class Box<Optional> { java.util.Optional<String> o; }`), also in its declaration's own annotations, as javac reads them (`@java.lang.Deprecated` on `<Deprecated> void method()`), a member type of a record in that record's components (`record R(java.lang.String text) { static class String {} }`), a local class declared earlier or the one the name is in, a member type of this file an enclosing body declares or inherits from a supertype in this file, two such member types (the name is then ambiguous), a single-type import (`import java.util.List;` + `com.foo.List`), a top-level type of this file, a same-package type, or a `java.lang` type (`com.foo.Thread`) | No import could make the simple name mean the qualified type, so there is nothing to shorten. A declaration out of scope at the site, or one that is the qualified type itself, does not count, and those names are still reported and fixed |
| A name, at any position, whose simple name is a member type a supertype declared outside the file passes down to the nearest enclosing body that has a member type of that name (`java.lang.Thread.State` inside a class implementing `java.util.concurrent.Future`, which passes down `Future.State`; `com.example.EnumDesc` anywhere inside an enum, its constant bodies, nested and local classes included, since every enum extends `java.lang.Enum`, which declares `EnumDesc` (JLS 8.9); one that is public, protected, or package-private and declared in this file's package, so `java.lang.Byte` inside a subclass of a same-package class with a package-private `Byte` too), or two different member types of that name reaching the body, at one depth or at two, one of them perhaps declared in this file (`java.lang.Thread.State` inside a subclass of a class that extends `Thread` and implements `Future`) | Inside that body the short name reads as the inherited member type, or is ambiguous. Only a different class counts: `java.lang.Thread.State` inside a subclass of `Thread` is still reported and stripped, as is `java.util.concurrent.Future.State` that reaches the body along two paths (`RunnableScheduledFuture`), and a member type that a supertype's own member type of the name hides does not count, whatever that declaration's access (`java.security.KeyStore.Entry` inside a `java.util.LinkedHashMap` subclass in another package is stripped: `LinkedHashMap`'s package-private `Entry` hides `Map.Entry`). A private member type, or a package-private one of another package, is not passed down. Only the nearest enclosing body that has a member type of that name counts: `java.lang.Thread.State` in `static class Worker extends Thread` nested in a `Future` implementor is stripped |
| A name, at any position, whose simple name a static import brings in as a member type of another type, from a classpath class or one declared in this file (`import static java.awt.geom.Point2D.*;` or `import static java.awt.geom.Point2D.Double;` + `java.lang.Double`, `import static a.B.*;` bringing in `B.Widget` + `c.Widget`), unless a single-type import, a same-package type or a nearer scope decides first | A single static import outranks the package and `java.lang`, so the short name reads as the imported member type; a static on-demand one sits beside `java.lang`, which makes a `java.lang` name ambiguous. A same-package type outranks a static on-demand import and a single-type import outranks both, so those are still reported and stripped, as is a name whose static member type is not imported: a non-static one, one hidden by a non-static member type of the same name, a private one, or a protected or package-private one of a class in another package. A protected or package-private one declared in this file's package is imported (`import static p.Holder.*;` + `java.lang.Byte` inside package `p` is not reported). A single static import of a field of the name names no type, so the name is still reported at a type position and as a class literal, and stripped (`import static a.B.Double;` naming a field + `java.lang.Double value;` -> `Double value;`) |

## Not flagged by check (homonyms)

| Case | Why |
| --- | --- |
| A name the file would report, as the error or as the `prefer.import.warning`, `prefer.import.annotated.warning` or `prefer.import.noncanonical.warning` warning, beside another reported name of the same simple name but a different type, at any positions (`com.a.Widget` + `com.b.Widget`, `java.lang.reflect.Proxy.isProxyClass(c)` + `java.net.Proxy p`, `java.lang.annotation.Annotation.class` + `new java.text.Annotation("x")`, `java.util.Map.Entry` + `java.security.KeyStore.Entry`, `java.util.HashMap.Entry` + `java.security.KeyStore.Entry`, `com.a.Outer<String>.Inner` + `com.b.Outer`, a name inside a class whose supertype cannot be read + the same simple name elsewhere, `android.R` + another class named `R` outside an Android module, `Holder.Leaf` beside `import com.foo.*;` + `com.b.Leaf`), however many of each and in whichever classes of the file | Only one of them could be imported, so neither import is the fix. The same type written twice is no homonym (`java.util.Vector<String> a;` + `java.util.Vector.class` both stay reported), even through a type that inherits it (`java.util.HashMap.Entry` keeps its `prefer.import.noncanonical.warning` beside `java.util.Map.Entry`, which is fixed with an import), and simple names are compared case-sensitively (`com.a.Token` + `com.b.token` both stay reported). A name silent for another reason does not count (one a variable of the name obscures, one bound to another type where it is written, a class literal inside an ignored annotation), nor does a nested type flagged with `prefer.import.nested`, nor an import line, nor text in a comment or string. An `R` that keeps the Android warning (an Android module, no file of it importing that `R`) is left out entirely: it keeps its warning beside another `R` and holds no other `R` back (`android.R` + `com.google.android.material.R` -> two warnings), while an `R` a file of the module imports is an ordinary name. A name whose simple name already names it where it is written (a single-type import, an on-demand import of its package, `java.lang`, a same-package or top-level type, a static import's member type, or a member type in scope, declared in this file or passed down) is still reported beside a homonym, and stripped where the fixer can (`import java.util.List;` + `java.util.List<String> a;` + `java.awt.List b;` -> `List<String> a;`; `b` is not reported, since the import binds `List` to another type there); only its homonym goes silent |

## Not flagged by check (bare uses)

| Case | Why |
| --- | --- |
| A name needing a new import whose simple name the file also writes bare, where a type-import-on-demand provably gives that bare use the name (`import java.awt.*;` + `List awtList;` + `java.util.List<String> names;`, the bare use at any position, above or below the site, and the site a type position or an expression one, `java.util.List.class` or `java.util.List.of()`) | The import would make the bare use name the qualified type instead, so the file would change meaning or stop compiling. A bare use a variable binds (`List.of()` with a local `List`), or one a type of the file, a member type a supertype passes down or a single-type import already binds, does not count. A method of the name (`this::List`) is no bare use, so the import still goes in |
| An expression qualifier whose first segment a variable in scope is named like (`Root java;` + `java.net.URLEncoder.encode("x")`, also a parameter or local `java`) | The written name is a field access through that variable (JLS 6.5.2), not the JDK class, so there is nothing to shorten |

## Not flagged by check (ignored annotations)

The `ignoredAnnotations` property lists annotations by fully qualified name, comma-separated. Its
default is `com.etk2000.jia.Import,com.etk2000.jia.Imports`, and an empty value turns it off.

| Case | Why |
| --- | --- |
| A class literal anywhere inside the arguments of a listed annotation (`@Import(type = java.util.List.class, as = "L")`, `@Imports({@Import(type = java.util.Set.class, as = "A"), @Import(type = java.util.Map.class, as = "B")})`, `@Imports(@Import(...))`, `@Imports(value = {...})`, a repeated `@Import`, or `@Wrapper(@Import(...))` where `Wrapper` is not listed) | Such an annotation names types for a tool, not for this code. The annotation is matched by name: a single-type import of it, an on-demand import of its package (`import com.etk2000.jia.*;`), its name written out, or a file in its package. A type of the same simple name that takes the name over (an in-file `@interface Import`, or a single-type import of `com.other.Import` beside `import com.etk2000.jia.*;`) does not match. Still reported: a constant expression inside the arguments (`as = "L" + java.lang.Integer.MAX_VALUE`), a class literal outside them (in the annotated class's body, or an annotation element's `default`), and the listed annotation's own name written out (`@com.etk2000.jia.Import(...)`), unless the file also reports another type named `Import` (`@com.other.Import(...)`), which makes both homonyms |

Known limitation: some type positions are never reported, a false negative: a `permits` clause
(`sealed interface Shape permits com.foo.Circle {}`) and a type parameter's bound
(`<T extends java.util.Deque<String>> void bounded(T items)`).

Known limitation: Checkstyle does not see an annotation written right after a `|` in a multi-catch, so
the bare `Ann` in `catch (IllegalStateException | @Ann ArithmeticException e)` does not count as a use
of the name. With `import com.other.*;` bringing it in, `@com.foo.Ann` elsewhere in the file is the
usual error rather than the `prefer.import.warning` warning, and the `import com.foo.Ann;` the fixer
adds takes over the one in the catch.

Known limitation: a repeatable annotation written several times on one side of the qualifier with its
container on the other (`@Boths({@Both, @Both})` / `java.util.@Both @Both List<String> field;`, or
`<T> @Boths({@Both, @Both}) java.util.@Both @Both List<T> make()`) is still shortened, and javac
rejects the result, since a type cannot carry a container beside several of its elements
(JLS 9.7.5).

Known limitation: a source file beside the checked one counts as a same-package type of its name,
so the check and the fixer assume a file's directory holds only its package. The checked file
itself does not count: `Stack.java` declaring only `class Holder` proves no type `Stack`, so the
fixer still strips `java.lang.Thread` in a `Thread.java` declaring only `class Holder`.

Known limitation: a member type written through a subclass declared in source rather than loaded
from the classpath (`com.example.Holder.Entry`, where `Holder extends java.util.HashMap` is declared
in the checked file or beside it) is still the usual error, and the fixer adds
`import com.example.Holder.Entry;`, which javac rejects, since only a class that loads shows that
the member type is inherited rather than declared.

Known limitation: `java.lang` classes are read from the JDK the check runs on, not the project's
target, so an enum in a project whose `java.lang.Enum` has no `EnumDesc` (an Android or pre-12
target) still leaves `com.example.EnumDesc` unreported inside it, a false negative.

Part of [auto-fix coverage](../auto-fix-coverage.md).