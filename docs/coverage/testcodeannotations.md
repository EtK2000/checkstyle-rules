# TestCodeAnnotationsCheck auto-fix coverage

The check applies the main-code annotation rules to test code: a file counts as test code when its
path contains a `src/test/` directory with no other `src` directory below it (the `testPathPattern`
property changes that), so a checkout sitting under some `/home/u/src/test/` still keeps its
`src/main/java` files out. In such a file
every non-primitive parameter of a helper method or of a `@ParameterizedTest` needs a nullness
annotation, and a helper returning a value from a body without side effects needs
`@CheckReturnValue`. The fixer inserts the missing annotation at its alphabetical place among the
declaration's own annotations: inline before a parameter, on a line of its own above a method.

## Annotation families

The fixer picks the annotation from the family the file already imports one of, and imports it when
the file does not have it yet:

| Family the file imports from | Non-null | Nullable | Check return value |
| --- | --- | --- | --- |
| none, or `javax.annotation` | `@Nonnull` | `@Nullable` | `@CheckReturnValue` |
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
| Generic pure helper (`<T> T id(T value) { return value; }`) | `@CheckReturnValue` above, `@Nonnull T value` |

## Not supported

| Pattern | Reason |
| --- | --- |
| Text before the method's first token on its line (`/* c */ String text() {`), including an earlier annotation of the method sharing that line (`@AnyThread String text() {`) | `cannot add the annotation: no annotation slot of the method starts its own line, so it has no line of its own to go on` |
| The name is imported from another package (`import lombok.NonNull;` in an androidx file, `import org.jspecify.annotations.Nullable;` with no family import), two families' wildcards both spell it (`androidx.annotation.*` and `javax.annotation.*` for `@Nullable`), or a family wildcard sits beside a wildcard of a package outside `java.*` (`lombok.*`) | `cannot add the annotation: its simple name already names another type in the file, through an import from another package or two on-demand imports`; the written annotation would bind to the other type, or not compile |
| `@CheckReturnValue` in a jetbrains file whose classpath has jetbrains annotations older than 25 and no `javax.annotation.CheckReturnValue` | `cannot add the annotation: the classpath's org.jetbrains.annotations has no CheckReturnValue, and javax.annotation.CheckReturnValue is not on it either` |

## Not flagged by check (correct behavior, not a limitation)

| Pattern | Reason |
| --- | --- |
| A file outside `src/test/` (`src/main/java`, `src/testFixtures/java`, `/home/u/src/test/app/src/main/java`) | not test code |
| `@Test`, `@RepeatedTest`, `@TestFactory`, `@TestTemplate` methods, also written qualified (`@org.junit.jupiter.api.Test`) | tests, whose parameters the framework injects (`@TempDir Path dir`) |
| `@BeforeEach`, `@AfterEach`, `@BeforeAll`, `@AfterAll` and the JUnit 4 and TestNG lifecycle methods | lifecycle methods |
| A method `@MethodSource` names (`"p"`, `{"p", "q"}`, `value = "p"`, `value = {"p", "q"}`, `"Other#p"`, `"p(java.lang.String)"`, `""` or bare for the test's own name), `@Parameters` and `@DataProvider` methods | argument providers |
| `@Override` methods | the overridden method owns the contract |
| A parameter with `@Nonnull`, `@NonNull`, `@NotNull`, `@Nullable` or `@CheckForNull`, also written qualified (`@javax.annotation.Nonnull`), or a type-use one (`String @Nonnull [] values`, `java.lang.@Nonnull String s`) | already annotated |
| Primitive parameters (`int a`) | cannot be null |
| A receiver parameter (`void m(Outer this)`) | the instance itself, never null |
| A class, interface, enum, record or annotation type annotated `@ParametersAreNonnullByDefault` or `@NotNullByDefault`, and the types nested in it | the default covers the parameters |
| A method with `@CheckReturnValue` or `@CheckResult`, or in a class, interface, enum, record or annotation type annotated `@CheckReturnValue` | already annotated |
| `void` methods, methods without a body | nothing to check the return value of |
| A body with any call, constructor, assignment or increment (`return list.size();`, `return ++x;`, `return new Object();`, `throw new IllegalStateException();`) | may have a side effect |
| Constructor, record component, lambda and `catch` parameters | not method parameters |

Known limitation: a local variable's initializer counts as an assignment, so
`int localVariable() { final var y = 1; return y; }` is not reported although it has no side effect.

Known limitation: a file with a `@MethodSource` value that is not a string literal
(`@MethodSource(PROVIDER)`) is not reported at all, since its providers cannot be told apart from
helpers.

Known limitation: a provider named by a `@MethodSource` in another file is reported as a helper.

Known limitation: a `@MethodSource` naming a provider in another class (`"com.example.Other#external"`)
also exempts a method of the same name in this file (`static String[] external(String s)`), since
only the name after `#` is compared.

Part of [auto-fix coverage](../auto-fix-coverage.md).