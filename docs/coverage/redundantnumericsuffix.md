# RedundantNumericSuffixCheck auto-fix coverage

Deletes the literal's last character, the suffix the check reported. Nothing else on the line moves,
so a trailing comment stays where it was (`long x = 100L; // keep me` becomes
`long x = 100; // keep me`). Where the literal ends comes from the parse, so a suffix behind a signed
exponent (`1e+2d`, `0x1p-3d`) needs nothing special.

A suffix is reported only where removing it keeps both the literal's value and the type the value
ends up with:

- `d`/`D` on a literal with a decimal point or an exponent, anywhere: such a literal is a `double`
  without it.
- Any other suffix (`L`/`l`, `f`/`F`, `d`/`D` on an integer spelling) only when the unsuffixed
  literal is an `int` of the same value and the value lands in a target this file proves to be a
  numeric primitive. Boxing has no widening step (JLS 5.2), so a reference target binds the
  literal's own type: `Object o = 1L` holds a `Long`, `Object o = 1` an `Integer`.

The message is `Remove the redundant 'L' suffix.`, naming the suffix as written.

## Supported (auto-fixable)

| Pattern | Fix |
| --- | --- |
| `d` on a decimal or exponent literal in any position: `1.d`, `.5d`, `3.14D`, `1e+2d`, `4.9e-324d`, `010.5d`, `09.0d`, `010e1d`, `-0e0d`, `0x1p-3d`, `0X1P3D`, `0x1.0p10d`, `1e10d`, `-0.0d`, including an arithmetic operand (`1.0 + 0.0d`), a method argument (`takesDouble(0.0d)`), a `var` local (`final var x = 0.0d`) and a `for`-init local | Suffix removed (`1.`, `.5`, `1e+2`, `0x1p-3`) |
| An integer-valued `L`, `f` or `d` on a field, static field, interface constant or array element initializer of a primitive type (`long x = 0L`, `float x = 100F`, `double d = 0d`, `long[] a = {0L, 1L}`, `long a[] = {1L}`, `long[][] f = {{1L}, {2L}}`, `long @A [] g = {1L}`) | Suffix removed |
| Every integer spelling whose value fits `int`: hex (`0xFFL`, `0x7FFF_FFFFL`), octal (`07L`, `017_777_777_777L`), binary (`0b1010L`, a 31-bit `0b111...1L`), underscored (`2_147_483_647L`), lowercase `l` (`100l`) | Suffix removed, digits kept as written |
| A widening primitive target (`double a = 1L`, `float b = 1L`, `double c = 1f`) | Suffix removed |
| Assignment to a proven primitive: a field, `this.x`, a static field qualified by its class (`Holder.count = 1L`), a parameter, a local, a `var` local (`var v = 0L; v = 1L;`), a `var` for-each variable over `long[]`, an array element (`a[0] = 1L`, `longs()[0] = 1L`), a chained assignment (`o = l = 1L`), an assignment used as an argument (`println(x = 1L)`), a `for` init expression (`i = 1L`), in static and instance initializers, constructors, a record's compact constructor, and lambda bodies (`() -> x = 4L`), and a lambda parameter reassigned (`v -> { v = 1L; ... }`, `(var v) -> ...`) | Suffix removed |
| Assignment to a `long` field of an enum constant (`LIGHT.total = 5L;` inside the enum) | `LIGHT.total = 5;` |
| Compound assignment whose left side already promotes at least as wide as the literal: every operator on a `long` (`x += 1L` through `x ^= 1L`, `x <<= 1L`), `d += 1L`, `d -= 1f`, `d /= 2D`, `f += 1L`, `f *= 2f`, an array element, `this.f`, a `for` update (`i += 2L`), a zero divisor (`l /= 0L`, `d /= 0f`) | Suffix removed |
| A primitive cast (`(byte) 1L`, `(char) 1f`, `(int) 1d`, every primitive with every suffix), an annotated cast (`(@A long) 1L`), a cast of a cast (`(int) (long) 1L`), a cast inside a negation (`-(double) 0f`), a primitive cast whose result goes to `Object`, an argument or an index (`a[(int) 1L]`) | Suffix removed; the cast stays |
| A `return` in a method returning a numeric primitive, including widening (`double a() { return 1L; }`), a generic method, an enum constant body, an interface default method and an anonymous class | Suffix removed |
| `new long[]{1L}` and other primitive array creations, wherever they sit (initializer, `Object` target, argument, `return`, for-each source, index `new long[]{1L}[0]`, lambda body, nested `new long[][]{{1L}}`, annotated `new @A long[]{1L}`), including mixed suffixes into `double[]` (`{1f, 1L, 1d}`) | Suffix removed |
| Annotation element values and `default` values of a numeric type (`@Single(1L)`, `@Element(v = 1L)`, `@Array({1L, 2L})`, `@Single(-1L)`, `@Nested(@Single(1L))`, `@Element(d = 1f)`, `long v() default 1L;`, `long p() default (1L);`, `long[] vs() default {1L, 2L};`) | Suffix removed |
| A literal behind parentheses, signs or `~` (`((1L))`, `+1L`, `-1L`, `~1L`, `-~1L`) on a field | Suffix removed |
| Conditional and switch-expression arms with a proven primitive target: `flag ? 1L : 2L` in a field, array element, `return` or a `long` local, nested conditionals, arms split across lines, `x = switch (k) { case 1 -> 1L; default -> 2L; }`, a switch in a `return` (`default -> -2L`) | Each arm's suffix removed |
| An `f` arm of a conditional with a `float` target (`float floatArm = flag ? 1f : i`), and the positive arm next to a negative zero (`flag ? -0f : 1f`, `-(flag ? 0f : 1f)`) | Suffix removed from the positive arm; `-0f` keeps its suffix |
| A lambda body whose target interface returns a numeric primitive: an expression body (`LongSupplier x = () -> 0L`, `DoubleSupplier x = () -> 0.0d`), a `return` in a block body, a lambda passed where the called method's parameter names the interface (`takes(() -> 1L)` with `takes(LongSupplier)`), an element of an array initializer (`LongSupplier[] s = {() -> 1L}`), both arms of a conditional of lambdas, and a lambda nested in another lambda, on the outer lambda's return type (`Supplier<LongSupplier> s = () -> () -> 1L`) | Suffix removed |
| Integer-valued `f`/`d` at the edges of what an `int` spells exactly (`16777216f`, `16777218f`, `2147483520f`, `2147483647d`, `00f`, `0_0f`, `1_000f`, `1_0d`, `1D`, `-1f`) | Suffix removed |
| A long literal one inside `int` range after the minus (`-2_147_483_647L`) and a negative long zero (`-0L`) | Suffix removed |
| A multi-variable local or `for`-init declaration (`final long a = 0L, b = 1L;`, `for (long i = 0L, n = total; ...)`) | Suffix removed: a multi-variable declaration never becomes `var`. In `final long a = 2_147_483_648L, b = 0L;` only `0L` is reported |
| A ternary inside a `long` local (`final long x = flag ? 0L : 1L;`) | Suffix removed from both arms: the literal is not the whole initializer, so its type is decided by promotion and the declaration is never converted to `var` |

In the full pipeline other fixers act on the result: `return (long) 0L;` ends as `return 0;` once
[RedundantCast](redundantcast.md) drops the now redundant cast, `long x = 0L;` ends as `long x;`
through [ExplicitInitialization](explicitinitialization.md), and fields of one type are merged by
[FieldConsolidation](fieldconsolidation.md).

## Not supported

| Pattern | Reason |
| --- | --- |
| A buffer that does not parse | `cannot fix: the file does not parse`. The literal is located from the parse, so the fix waits for a pass where the buffer parses |

## Not flagged by check (correct behavior, not a limitation)

| Pattern | Reason |
| --- | --- |
| A long literal past `int` range (`3_000_000_000L`, `9_223_372_036_854_775_807L`, `0x1_0000_0000L`, `0x8000_0000L`, `0xFFFF_FFFFL`, `020_000_000_000L`, a 33-bit binary literal, `-9_223_372_036_854_775_808L`), including the enum constant field assignment `LIGHT.total = 3000000000L;` | Without the suffix the literal does not compile, or spells another value (`0xFFFFFFFF` is -1) |
| `-2_147_483_648L` | The minus is its own operator, so the literal is `2147483648L`, which is past `int` range, although the negated value is exactly the `int` minimum |
| An `f` on a decimal or exponent literal (`1.5f`, `3.14f`, `1e2f`, `0x1.0p10f`) | Without it the literal is a `double` |
| `f`/`d` on a value an `int` literal cannot spell the same: past `int` range (`2147483648f`, `99999999999d`), not exact in `float` (`16777217f`, also into a `double` target, a `new double[]`, a cast or an annotation default; `2147483647f`), an octal-looking mantissa (`010d` is 10.0, `010` is 8; `09f` and `08D` do not compile without the suffix; `0_1f`) | Removing the suffix changes the value or breaks compilation |
| A negative zero (`-0f`, `-0d`, `-0F`, `-00d`, `-(0f)`, `new float[]{-0f}`, `return -0f;`, `x += -0f`, an annotation value `-0f`) | The minus keeps a floating-point zero negative, but the `int` zero has no sign |
| A literal without a suffix (`1.`, `.5`, `1e+2`, `0.0`, `0`) | Nothing to remove |
| A boxed or reference target: `Long`/`Float`/`Double` fields, returns and array elements, `Object`, `Number`, `Serializable`, `Comparable<Long>`, `Object[]`, `new Long[]{1L}`, a `GenericBox<Long>` field, a record component of type `Object`, a local of type `Object` shadowing a `long` field, an `Object` field written through `this.` while a `long` parameter shares its name, a `var` local bound by a generic call, a `List<Long>` for-each variable, a reference cast (`(Long) 1L`, `(Object) 1L`, `(Number) 1f`, an intersection cast) | Boxing has no widening step, so the suffix decides which box the value goes into |
| A literal passed as an argument (`takesLong(0L)`, an overloaded, generic or varargs parameter, a constructor or `super(1L)` argument, an enum constant argument `SMALL(1L)`) | The overload the call binds to may change. A lambda passed as an argument is judged on its own target instead (see Supported) |
| A lambda whose target is raw or a wildcard (`Supplier r = () -> 1L`, `Supplier<?> w = () -> 1L`), a lambda passed where the parameter returns a box (`Supplier<Long>`), and a lambda passed to a constructor (`new LongHolder(() -> 1L)`) | The lambda's return type is not a proven primitive |
| A lambda written as an element of a `new T[]{...}` (`new LongSupplier[] {() -> 1L}`) or as an arm of a switch expression (`case 1 -> () -> 1L;`) | Neither position hands the lambda a target down, so its return type is not proven |
| An arithmetic, bitwise, shift or comparison operand (`Integer.MAX_VALUE + 1L`, `value - 1L`, `0xFFFF & 0xFFL`, `1L << 32`, `value == 1L`, `(int) value == 16777216f`), string concatenation (`"a" + 1f`), an `assert` message, a cast receiver (`((Object) 1L).equals(1L)`) | The suffix decides the operation's type |
| A compound assignment narrower than the literal (`int += 1L`, `int += 1f`, `char += 1d`, `long += 1f`, `float += 1d`), or whose left side is boxed or a `String` | The operation would run in a different type |
| An `f` arm of a conditional or switch for a target other than `float` (`double d = flag ? 1f : intTarget`, a `(double)` cast of one, a switch with a `1f` arm into a `double`, a `return` of one from a `double` method, `doubleTarget += flag ? 1f : intTarget`) | A numeric conditional takes the arms' promoted type first (JLS 15.25), so `flag ? 1f : i` rounds `i` through `float` before the `double` widening |
| A conditional or switch arm whose target is `Object` (`Object o = flag ? 1L : 2L`, `target = switch (k) { ... -> 2L; }`, `return flag ? 1L : 2L;` from an `Object` method) | Boxed target, as above |
| The whole initializer of a single-variable local or `for`-init declaration, behind any `-`, `+`, `~` or parentheses (`final long a = 0L`, `final long negated = -1L`, `final long parenWrapped = (0L)`, `for (long i = 0L; ...)`, `for (float f = 1f; ...)`, `final double intValued = 0d`), and any `var` initializer (`final var a = 0L`, `final var x = flag ? 0L : 1`) | The local must become `var` (see [PreferVar](prefervar.md)), and `var` binds the literal's own type, so `long l = 5L` would become an `int` once the suffix went. A `d` on a decimal literal is still reported there, since it does not change the type |
| A `d` arm of a conditional or switch whose target is not `double`, or beside an arm that is not proven a `byte`, `char`, `short`, `int`, `long` or `double` (`(float) (flag ? 1d : wide)` on a `long wide`, `double d = flag ? 16777217d : narrow` on a `float narrow`, the same as a switch arm) | Without the suffix the conditional takes the other arms' type first (JLS 15.25): `flag ? 16777217 : narrow` rounds `16777217` through `float`, and `(float) (flag ? 1 : wide)` converts `wide` to `float` directly instead of through `double`. `double doubleArm = flag ? 1d : i` on an `int i` is reported and fixed |
| A `yield` inside a switch block arm (`default -> { ...; yield 1L; }` in a `long` method's `return`) | Only an arm's direct value hands the target down; a `yield` statement does not |
| An annotation default or value built by arithmetic (`default 1L << 2`, `@GatedDefaults(1L + 1)`, `default "a" + 1L`) or an `f` arm for a non-`float` element (`@GatedDefaults(NEVER ? 1f : 16777217)`) | Same operand and arm rules as above |
| A field target read through a type a `<Name>.java` source file beside the checked file declares, with no single-type import of the JDK type (`point.x = 5L` on a `Point2D.Double point` beside `Point2D.java` under `java.awt.geom.*`) | The file's own package declares that type, which takes the name ahead of every on-demand import and `java.lang` (JLS 6.4.1, 7.5.2). Until the module's compiled classes hold it ("Type resolution" in the README), the target is unproven: there `x` may be an `Object` the suffix decides the box of. Once they do, its own field decides, so a `long x` is reported as usual. With `import java.awt.geom.Point2D;` the suffix is reported as usual |

Known limitation: a class that this file's package declares in another file shadows a type of the
same simple name that an import-on-demand or `java.lang` brings in (JLS 6.4.1), and the check reads
one file at a time. Only a `<Name>.java` in the checked file's own directory is looked for, so a
same-package class in another source root, or one declared in a file named after another class, is
seen only once the module's compiled classes hold it. Until then, a target whose type the check
proves through such a name (a field read through a receiver of that type, or a lambda's functional
interface) is still read as the imported type there.

Part of [auto-fix coverage](../auto-fix-coverage.md).