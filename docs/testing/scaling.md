# Scaling tests

Part of the [testing guide](../testing.md). Read this when writing a test that code does work linear
in its input, or when one fails.

A scaling test runs the code at sizes that double (n, 2n, 4n, ...) and fails when a doubling takes 2.2
times the work or more. Linear code takes about 2 times, quadratic code 4 times. The work is counted,
not timed: the `scalingTest` task runs the tests under an agent that makes the production classes
count as they run, so the numbers are the same on every run and every machine.

## When to write one

- The code looks something up, scans, or climbs the tree once per node, token, line or violation.
- A cache or an index is what keeps it linear. Without the test, nothing fails when it stops working.
- A slow file was reported. Reproduce its shape at growing sizes first.

A test that code finishes at all (no endless loop, no exponential blowup) is a `@Timeout` instead.

## Writing one

```java
@Scaling
@Test
public void testFooScalesLinearly() throws Exception {
	assertScalesLinearly(
			128,
			1024,
			size -> parse(sourceOf(size)),
			(size, root) -> {
				ProvenTypes.clearForRoot();
				final var start = WorkCounter.count();
				final var found = Foo.find(root);
				final var work = WorkCounter.count() - start;
				assertEquals(size, found.size());
				return work;
			}
	);
}
```

- **`@Scaling`** goes on every method that reaches `assertScalesLinearly`, and on no other.
  `ScalingTagTest` checks both. It also carries the timeout, so add none.
- **Count only the code under test.** Building the input goes in the third argument, and assertions
  come after the count is read. Checkstyle's own parse is not counted, but it grows quadratically in a
  long list of siblings, so sizes past a few thousand only make the test slow.
- **Drop the caches first.** The smallest size runs once uncounted, to load its classes, and that
  leaves caches full. Clear every cache the code fills (`ProvenTypes.clearForRoot()`,
  `FixerAst.clearCache()`, `ReflectionUtil.clearCache()`) before reading the count, or the first size
  counts cache hits and the second looks like a jump.
- **Assert the answer at every size.** Code that gives up early is linear too.
- **Pick a smallest size that already does the full work.** A line that still fits, or a list too
  short to be split, makes the first doubling look worse than it is.
- **See it fail first.** Run the test against the slow code, or break the cache it guards, and check
  that the ratio goes over the limit. A test that passes on quadratic code proves nothing.

## What counts

Each method entry and each loop iteration in a production class counts one. So does each step of the
library calls that hide a loop, as `WorkInstrumenter.CHARGED` lists them: the scanning
`DetailAST` methods (`findFirstToken`, `getLastChild`, `getChildCount(int)`), searching, cutting and
trimming a `String`, searching a `List` or inserting and removing in its middle, `List.copyOf`,
`StringBuilder.toString()`, and every character a regex reads, backtracking included. Reading a
`BigInteger` counts the square of its digits.

These do not count, so a quadratic hidden in one passes:

- A library call that is not on the list (`String.replace`, `Collections.sort`, a stream's own work).
- A listed call made through a method reference (`String::strip`), or through a type the list does not
  name (`Collection.contains`).
- `text += part` in a loop, which copies the whole text each time.
- Code that is slower by a constant factor at every size.

When the slow part of what a test guards is such a call, add the call to `CHARGED`, a method of the same
name to `WorkCounter`, and rows for it to `WorkCounterTest`. A test then fails when the call comes back.

## When one fails

`size 256 took 599808 steps of work after 152448 at half the size` is a ratio of 3.9: quadratic work.

1. Rerun it alone: `./gradlew scalingTest --tests '*FooScalingTest'`. The numbers do not change, so a
   rerun never makes it pass.
2. A ratio near 4 at every size is a real quadratic. One just over 2.2 that keeps rising with the size
   is a small quadratic term, which takes over on a larger input.
3. A ratio that is high only at the first doubling points at the test: a warm cache, or a smallest size
   that skips part of the work.
4. Fix the code. The limit is not there to be raised.

`counted no work: run it through the scalingTest task` means the agent is missing, as in an IDE that
runs the test without Gradle.