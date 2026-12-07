# TestCodeAnnotationsCheck auto-fix coverage

The check applies the main-code annotation rules to test code: a file counts as test code when its
path contains a `src/test/` directory with no other `src` directory below it (the `testPathPattern`
property changes that), so a checkout sitting under some `/home/u/src/test/` still keeps its
`src/main/java` files out. In such a file a nullness annotation is needed on every non-primitive:

- parameter of a helper method, of a `@ParameterizedTest` or of a constructor
- return type of a helper method
- field, except a `final` one with an inline value
- record component

A helper returning a value from a body without side effects also needs `@CheckReturnValue`. The
fixer inserts the missing annotation at its alphabetical place among the declaration's own
annotations: inline before a parameter or record component, on a line of its own above a method
or field. It writes `@Nullable` when the code compares the declaration with `null` (a parameter in
its body, a field or record component in its type's body, which may also assign the field `null`),
or when the method returns `null`, and the non-null annotation otherwise.

## Annotation families

The fixer picks the annotation from the family the file already imports one of, and imports it when
the file does not have it yet. A file importing none writes from the first family whose non-null
annotation is on the classpath, in this order: `javax.annotation`, `androidx.annotation`,
`android.support.annotation`, `org.jetbrains.annotations`. So an Android build without jsr305 gets
`@NonNull` from `androidx.annotation`, and a build with jsr305 keeps `@Nonnull`. When the file
imports no family and none is on the classpath, the check still reports the missing annotation,
since any family satisfies it, but the fixer refuses to write an import that would not compile.

| Family the file imports from | Non-null | Nullable | Check return value |
| --- | --- | --- | --- |
| `javax.annotation` | `@Nonnull` | `@Nullable` | `@CheckReturnValue` |
| `androidx.annotation` or `android.support.annotation` | `@NonNull` | `@Nullable` | `@CheckResult` |
| `org.jetbrains.annotations` | `@NotNull` | `@Nullable` | `@CheckReturnValue` |

A wildcard import of a family's package (`import androidx.annotation.*;`) counts as importing all
three, so nothing is added.

On a classpath whose `org.jetbrains.annotations` loads without `CheckReturnValue` (a version before
25), a jetbrains file gets `@javax.annotation.CheckReturnValue` instead, imported, when that loads.

## Supported (auto-fixable)

| Pattern | Replacement |
| --- | --- |
| `void use(String s) {}` | `void use(@Nonnull String s) {}`, importing `javax.annotation.Nonnull` |
| Parameter compared with `null` in the body (`if (s == null)`, `if (null != s)`, `if ((s) == null)`) | `@Nullable String s` |
| A `final` parameter (`void use(final String s)`) | `void use(@Nonnull final String s)` |
| Parameter compared with another parameter only (`if (a == b)`) | `@Nonnull` on both |
| Array, primitive array, varargs and primitive varargs (`int[] a`, `String... b`, `int... c`) | `@Nonnull int[] a`, `@Nonnull String... b`, `@Nonnull int... c` |
| Type variable, generic and qualified types (`T value`, `List<String> values`, `Outer.Holder holder`) | the annotation goes before the type's first token |
| Only a type argument annotated (`List<@Nonnull String> values`) | `@Nonnull List<@Nonnull String> values` |
| Another parameter annotation sorting first or last (`@Deprecated String s`, `@SuppressWarnings("unused") String s`) | `@Deprecated @Nonnull String s`, `@Nonnull @SuppressWarnings("unused") String s` |
| Several parameters on one line or across lines | each one reported and fixed in the same pass |
| Abstract or interface method (`void use(String s);`) | `void use(@Nonnull String s);` |
| `@ParameterizedTest void test(String s) {}`, also when a bare `@MethodSource` names the test itself | `void test(@Nonnull String s) {}` |
| Pure helper (`int sum(int a, int b) { return a + b; }`, `String text() { return "a"; }`, `int[] values() { return new int[]{1}; }`) | `@CheckReturnValue` on its own line above the method |
| Method with annotations (`@AnyThread`, `@Nonnull`, `@Deprecated`) | inserted between the ones sorting before and after it |
| Method with modifiers or a Javadoc (`static int one()`, `default int one()`) | inserted above the modifiers, below the Javadoc |
| Methods of nested, inner, local and anonymous classes, enums, interfaces and records | same as a top-level class |
| Generic pure helper (`<T> T id(T value) { return value; }`) | `@CheckReturnValue` and `@Nonnull` above, `@Nonnull T value` |
| Helper returning a reference type, array or boxed primitive (`String text()`, `int[] values()`, `Integer boxed()`, `String text();` in an interface) | `@Nonnull` on its own line above the method, after `@CheckReturnValue` when both are missing |
| Return of `null` in the method's own body (`return null;`, `return flag ? null : "a";`) | `@Nullable` above the method; a `return null;` inside a lambda of the body does not count |
| Field (`String text;`, `String text = "a";`, `static String cache;`, `final String text;` set in a constructor, initializer or static initializer) | `@Nonnull` on its own line above the field |
| Field compared with or assigned `null` in its type (`if (text == null)`, `if (this.text == null)`, `text = null;`, `String text = null;`) | `@Nullable` above the field |
| Several fields in one declaration (`String first, second;`, `final String a = "x", b;`) | each name reported, one annotation above the declaration |
| Field with a Javadoc or other annotations (`@Deprecated`, `@SuppressWarnings("unused")`, `@TempDir`) | below the Javadoc, at its alphabetical place among the annotations |
| Constructor parameter (`A(String s)`, also of an enum, a nested class, an explicit canonical record constructor and a `@Deprecated` constructor) | `A(@Nonnull String s)` |
| Constructor parameter compared with `null` in the body | `@Nullable String s` |
| Record component (`record R(String name)`, `record R<T>(T value)`, nested and local records) | `record R(@Nonnull String name)` |
| Record component compared with `null` in the record body (`if (name == null)` in a compact constructor) | `@Nullable String name` |
| Record component with another annotation (`@Deprecated String name`) | `@Deprecated @Nonnull String name` |

## Not supported

| Pattern | Reason |
| --- | --- |
| Text before the method's or field's first token on its line (`/* c */ String text() {`, `int count; String text;`), including an earlier annotation of the declaration sharing that line (`@AnyThread String text() {`, `@Deprecated String text;`) | `cannot add the annotation: no annotation slot of the declaration starts its own line, so it has no line of its own to go on` |
| The name is imported from another package (`import lombok.NonNull;` in an androidx file, `import org.jspecify.annotations.Nullable;` with no family import), two families' wildcards both spell it (`androidx.annotation.*` and `javax.annotation.*` for `@Nullable`), or a family wildcard sits beside a wildcard of a package outside `java.*` (`lombok.*`) | `cannot add the annotation: its simple name already names another type in the file, through an import from another package or two on-demand imports`; the written annotation would bind to the other type, or not compile |
| A file importing no family, on a classpath without `javax.annotation.Nonnull`, `androidx.annotation.NonNull`, `android.support.annotation.NonNull` or `org.jetbrains.annotations.NotNull` | `cannot add the annotation: the file imports no nullness annotation family, and none of javax.annotation, androidx.annotation, android.support.annotation or org.jetbrains.annotations is on the classpath` |
| `@CheckReturnValue` in a jetbrains file whose classpath has jetbrains annotations older than 25 and no `javax.annotation.CheckReturnValue` | `cannot add the annotation: the classpath's org.jetbrains.annotations has no CheckReturnValue, and javax.annotation.CheckReturnValue is not on it either` |

## Not flagged by check (correct behavior, not a limitation)

| Pattern | Reason |
| --- | --- |
| A file outside `src/test/` (`src/main/java`, `src/testFixtures/java`, `/home/u/src/test/app/src/main/java`) | not test code |
| `@Test`, `@RepeatedTest`, `@TestFactory`, `@TestTemplate` methods, also written qualified (`@org.junit.jupiter.api.Test`) | tests, whose parameters the framework injects (`@TempDir Path dir`) |
| `@BeforeEach`, `@AfterEach`, `@BeforeAll`, `@AfterAll` and the JUnit 4 and TestNG lifecycle methods | lifecycle methods |
| A method `@MethodSource` names (`"p"`, `{"p", "q"}`, `value = "p"`, `value = {"p", "q"}`, `"Other#p"`, `"p(java.lang.String)"`, `""` or bare for the test's own name, or a constant spelling one of these, see above), `@Parameters` and `@DataProvider` methods | argument providers |
| A method returning a value in a file with a `@MethodSource` value the file cannot read (see above) | it may be the provider that value names |
| `@Override` methods, their parameters and return type, including a record accessor (`@Override public String name()`) | the overridden method owns the contract |
| A parameter, return type, field or record component with `@Nonnull`, `@NonNull`, `@NotNull`, `@Nullable` or `@CheckForNull`, also written qualified (`@javax.annotation.Nonnull`), or a type-use one (`String @Nonnull [] values`, `java.lang.@Nonnull String s`) | already annotated |
| Primitive parameters, returns, fields and record components (`int a`, `int one()`, `int count;`, `record R(int count)`) | cannot be null |
| `void` methods, tests, lifecycle methods and providers | no return value a caller reads |
| A `final` field with an inline value (`final String text = "a";`, `static final String TEXT = "a";`), and every interface or annotation-type field (`String NAME = "a";`) | the value is fixed where it is declared |
| Enum constants, annotation-type elements (`String value();`) and local variables | not fields, parameters or return types of a method |
| A receiver parameter (`void m(Outer this)`, `Inner(Outer Outer.this)`) | the instance itself, never null |
| A class, interface, enum, record or annotation type annotated `@NotNullByDefault`, and the types nested in it | the default covers every site |
| A class, interface, enum, record or annotation type annotated `@ParametersAreNonnullByDefault`, and the types nested in it | the default covers method and constructor parameters and record components, but not return types or fields, which stay reported |
| A method with `@CheckReturnValue` or `@CheckResult`, or in a class, interface, enum, record or annotation type annotated `@CheckReturnValue` | already annotated |
| `void` methods, methods without a body | nothing to check the return value of |
| A body with any call, constructor, assignment or increment (`return list.size();`, `return ++x;`, `return new Object();`, `throw new IllegalStateException();`) | may have a side effect |
| Lambda and `catch` parameters (constructor parameters and record components are reported, see above) | not method or constructor parameters |

Known limitation: a local variable's initializer counts as an assignment, so
`int localVariable() { final var y = 1; return y; }` is not reported although it has no side effect.

## Reading a `@MethodSource` value

A `@MethodSource` value names its provider through a compile-time constant, which the check reads
from the file itself:

| Value | Provider named |
| --- | --- |
| A string literal (`"numbers"`), a concatenation of literals (`"num" + "bers"`) or a parenthesized value (`(SOURCE)`) | `numbers` |
| A constant the file declares, read by its simple name from an enclosing class (`static final String SOURCE = "numbers";`, also `final String source = "numbers";`, also from a nested or local class declaring it) | `numbers` |
| A constant built from other constants (`SOURCE = BASE + "bers"`, `BASE + "bers"`, `"com.example.Other#" + NAME`) | `numbers` |
| A constant of a type the file declares once, read through it (`Holder.SOURCE`) | `numbers` |
| An array of these (`{SOURCE, "second"}`), or a constant holding `""` | each, or the annotated method itself |

A value the file alone cannot read leaves its provider unknown, and the check then treats as a
possible provider every method that returns a value, as a provider must. It goes on reporting
`void` helpers, `@ParameterizedTest` parameters, fields, constructor parameters and record
components, and the methods that cannot have the provider's name. These values stay unread:

- a constant the file does not declare (`UNDECLARED`, through a static import or another file)
- a type the file does not declare, or declares twice (`Sources.NUMBERS`, `Holder.SOURCE` with a
  `Holder` in two classes)
- a simple name read from inside a class with a supertype that does not declare it itself, since
  an inherited field would win over the enclosing class's (`class Inner extends Base`)
- a simple name read from a local or anonymous class whose own body does not declare it, since a
  local variable may win (JLS 6.4.1)
- a concatenation with a non-string operand (`"numbers" + 1`)
- a string literal with an escape (`"\163econd"`, which is `"second"`)
- constants that read each other in a cycle

When an unread value is a concatenation ending in a readable part with no `#`, `(` or `)`
(`PREFIX + "Cases"`), only the methods whose name ends with that part (`numberCases()`, not
`numberCase()`) are possible providers. A last part holding one of those characters
(`PREFIX + "(int)"`) could put the name anywhere, so every method returning a value is.

Known limitation: a provider named by a `@MethodSource` in another file is reported as a helper.

Known limitation: a `@MethodSource` naming a provider in another class (`"com.example.Other#external"`)
also exempts a method of the same name in this file (`static String[] external(String s)`), since
only the name after `#` is compared.

Part of [auto-fix coverage](../auto-fix-coverage.md).