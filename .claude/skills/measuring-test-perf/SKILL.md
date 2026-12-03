---
name: measuring-test-perf
description: How to measure `./gradlew check` and JUnit wall clock in this project without misreading the numbers. Use before claiming a change made tests faster or slower, or when looking for the slow tests.
---

# Measuring test performance

## Running it

- Wrap the run in `timeout 1800` and write the full log to a file before filtering it.
- Pass `--no-watch-fs` so a missed file event can't serve a stale build.
- In Gradle 9.6, `./gradlew check --rerun` only reruns the empty `check` task. To force real work, put `--rerun` on each task: `./gradlew checkstyleMain --rerun checkstyleTest --rerun checkstyleTestResources --rerun checkstyleImportControl --rerun test --rerun check`.
- `--profile` writes per-task durations to `build/reports/profile`.

- To simulate a smaller CI box: `--max-workers` does NOT cap JUnit's threads. Pass `-XX:ActiveProcessorCount=N` through an init script's `projectsEvaluated` (build.gradle's `test {}` overrides an earlier `configureEach`). The OS still schedules on all cores, so this understates how slow real low-core CI is.
- A single run can be far off (1m50s once vs ~100s in repeat warm runs). Always take 2 warm runs before calling a regression.

## Reading it

- `:test` is the critical path. The checkstyle tasks run alongside it and add only about 5s of wall clock.
- Use the task-level `:test` duration as the number to compare. Per-class times in the test-result XML come from a parallel run (about 4x concurrency on 14 cores): classes that ran at the same time report nearly equal times. Use per-class times only to rank where to look.
- Classes that sweep the whole fixture corpus are the long pole, at 12-27s each: `TestResourcesParseTest`, the `*LocatorTest` corpus tests, `AbstractResolvingCheckTest`, `JitInefficiencyCheckTest`. A fixture change that adds corpus size costs time in every one of them.

## Baseline (2026-12-03, warm daemon)

- 50,541 tests, `:test` 98-104s, `check` total about 1m40s.
- Target: full JUnit run under 2 minutes.
