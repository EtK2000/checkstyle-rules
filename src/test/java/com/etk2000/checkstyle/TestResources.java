package com.etk2000.checkstyle;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public final class TestResources {
	public record CaseSlice(
			@Nonnull String caseName,
			@Nonnull List<String> inputLines,
			@Nonnull List<String> fixedLines
	) {}

	public record FullFixture(@Nonnull List<String> inputLines, @Nonnull List<String> fixedLines) {
		@CheckReturnValue
		public boolean hasFixed() {
			return !fixedLines.isEmpty();
		}
	}

	public record SnippetFixture(
			@Nonnull List<List<String>> states,
			@Nonnull List<TargetPoint> targets,
			boolean expectsFix
	) {
		@CheckReturnValue
		@Nonnull
		public TargetPoint firstTarget() {
			return targets.getFirst();
		}

		@CheckReturnValue
		@Nonnull
		public List<String> fixedLines() {
			if (!expectsFix) {
				throw new IllegalStateException(
						"Snippet has no fixed entry; fixedLines() is undefined."
				);
			}
			return states.getLast();
		}

		@CheckReturnValue
		@Nonnull
		public List<String> inputLines() {
			return states.getFirst();
		}
	}

	public record TargetPoint(int line, int column) {}

	private record ParsedTopic(
			@Nonnull Map<String, List<String>> inputCases,
			@Nonnull Map<String, List<String>> outputCases
	) {}

	private record StripResult(@Nonnull List<String> lines, @Nonnull List<TargetPoint> targets) {}

	private static final Map<String, CaseSlice> CASE_SLICE_CACHE = new ConcurrentHashMap<>();
	private static final Map<String, List<String>> RESOURCE_LINES_CACHE = new ConcurrentHashMap<>();
	private static final Map<String, ParsedTopic> TOPIC_CACHE = new ConcurrentHashMap<>();
	private static final Pattern PART_SEGMENT = Pattern.compile("part-[a-z0-9]+");
	private static final String CASE_MARKER = "// === case:";
	private static final String CASES_PREFIX = "cases.";
	private static final String END_MARKER = "// === end ===";
	private static final String FRAGMENTS_IN = "fragments.in.java";
	private static final String FRAGMENTS_OUT = "fragments.out.java";
	private static final String IMPORTS_DIRECTIVE_PREFIX = "// imports: ";
	private static final String INPUT_SUFFIX = ".in.java";
	private static final String INPUTS_BASE = "/com/etk2000/checkstyle/inputs/";
	private static final String PACKAGE_DIRECTIVE_PREFIX = "// package: ";
	private static final String TARGET_COL_PREFIX = "// target: col=";
	private static final String TARGET_LINE_PREFIX = "// target: line=";

	@CheckReturnValue
	@Nonnull
	public static List<String> caseNames(@Nonnull String topic) {
		final var names = new ArrayList<>(loadTopic(topic).inputCases().keySet());
		names.sort(null);
		return List.copyOf(names);
	}

	/**
	 * Lists the {@code // === case: NAME ===} slice names in file order. Lines
	 * without a {@code ===} terminator or with an empty name are skipped, so
	 * callers can scan a raw {@code cases.*.in.java} (or {@code .out}/{@code
	 * .fixed}) without first validating marker syntax.
	 */
	@CheckReturnValue
	@Nonnull
	public static List<String> caseNamesIn(@Nonnull List<String> lines) {
		final var names = new ArrayList<String>();
		for (var line : lines) {
			final var trimmed = line.trim();
			if (!trimmed.startsWith(CASE_MARKER))
				continue;
			final var afterPrefix = trimmed.substring(CASE_MARKER.length()).trim();
			final var endIdx = afterPrefix.indexOf("===");
			if (endIdx < 0)
				continue;
			final var name = afterPrefix.substring(0, endIdx).trim();
			if (!name.isEmpty())
				names.add(name);
		}
		return List.copyOf(names);
	}

	/**
	 * Copies every file under {@code source}, subdirectories included, to the same relative path
	 * under {@code target}, byte for byte, and returns the copies in relative-path order. An existing
	 * file at a destination fails the copy rather than being overwritten.
	 */
	@Nonnull
	static List<Path> copyScenario(@Nonnull Path source, @Nonnull Path target) throws IOException {
		if (!Files.isDirectory(source))
			throw new IllegalStateException("Scenario is not a directory: " + source);
		final List<Path> files;
		try (var paths = Files.walk(source)) {
			files = paths.filter(Files::isRegularFile).map(source::relativize).sorted().toList();
		}
		if (files.isEmpty())
			throw new IllegalStateException("Scenario directory holds no files: " + source);
		final var written = new ArrayList<Path>(files.size());
		for (var relative : files) {
			final var destination = target.resolve(relative.toString());
			Files.createDirectories(destination.getParent());
			written.add(Files.copy(source.resolve(relative), destination));
		}
		return written;
	}

	@CheckReturnValue
	@Nonnull
	static List<String> findOrphanOutputCases(
			@Nonnull Map<String, List<String>> inputCases,
			@Nonnull Map<String, List<String>> outputCases
	) {
		final var orphans = new ArrayList<String>();
		for (var name : outputCases.keySet()) {
			if (!inputCases.containsKey(name))
				orphans.add(name);
		}
		return orphans;
	}

	/**
	 * The fixture {@code <stem>.<kind>.java} in {@code topicDir} and its parts
	 * {@code <stem>.part-<concern>.<kind>.java} ({@code <concern>} is {@code [a-z0-9]+}), those that
	 * exist: the base first, then the parts in name order. A topic's slices are the union of these files.
	 */
	@CheckReturnValue
	@Nonnull
	static List<String> fixtureGroup(@Nonnull Path topicDir, @Nonnull String stem, @Nonnull String kind) throws IOException {
		final var tail = "." + kind + ".java";
		final var names = new ArrayList<String>();
		if (Files.exists(topicDir.resolve(stem + tail)))
			names.add(stem + tail);
		try (var files = Files.list(topicDir)) {
			files.map(path -> path.getFileName().toString())
					.filter(name -> isPartName(name, stem + ".", tail))
					.sorted()
					.forEach(names::add);
		}
		return names;
	}

	/** {@link #fixtureGroup(Path, String, String)} for {@code inputs/<topic>}, empty when the topic does not exist. */
	@CheckReturnValue
	@Nonnull
	public static List<String> fixtureGroup(@Nonnull String topic, @Nonnull String stem, @Nonnull String kind) throws IOException, URISyntaxException {
		final var url = TestResources.class.getResource(INPUTS_BASE + topic + "/");
		return url == null ? List.of() : fixtureGroup(Path.of(url.toURI()), stem, kind);
	}

	/** The middle slot of {@code cases.<middle>.in.java}; empty for {@code cases.in.java} and for any other name. */
	@CheckReturnValue
	@Nonnull
	public static String inputMiddle(@Nonnull String inputFileName) {
		final var end = inputFileName.length() - INPUT_SUFFIX.length();
		if (!inputFileName.startsWith(CASES_PREFIX) || !inputFileName.endsWith(INPUT_SUFFIX) || end <= CASES_PREFIX.length())
			return "";
		return inputFileName.substring(CASES_PREFIX.length(), end);
	}

	/**
	 * The fixture key or property variant an input file belongs to: its {@link #inputMiddle} without a
	 * trailing {@code part-<concern>} segment, so {@code cases.part-loop.in.java} belongs to the base
	 * fixture and {@code cases.objects.part-loop.in.java} to {@code objects}.
	 */
	@CheckReturnValue
	@Nonnull
	public static String inputVariant(@Nonnull String inputFileName) {
		final var middle = inputMiddle(inputFileName);
		if (PART_SEGMENT.matcher(middle).matches())
			return "";
		final var lastDot = middle.lastIndexOf('.');
		if (lastDot >= 0 && PART_SEGMENT.matcher(middle.substring(lastDot + 1)).matches())
			return middle.substring(0, lastDot);
		return middle;
	}

	@CheckReturnValue
	private static boolean isPartName(@Nonnull String name, @Nonnull String prefix, @Nonnull String tail) {
		if (!name.startsWith(prefix) || !name.endsWith(tail) || name.length() <= prefix.length() + tail.length())
			return false;
		return PART_SEGMENT.matcher(name.substring(prefix.length(), name.length() - tail.length())).matches();
	}

	@CheckReturnValue
	static boolean isViolationFile(@Nonnull Path p) {
		final var name = p.getFileName().toString();
		return name.startsWith(CASES_PREFIX) && name.endsWith(INPUT_SUFFIX);
	}

	@CheckReturnValue
	@Nonnull
	public static FullFixture loadCase(@Nonnull String topic, @Nonnull String caseName) {
		final var parsed = loadTopic(topic);
		final var inputBody = parsed.inputCases().get(caseName);
		if (inputBody == null) {
			throw new IllegalStateException(
					"Case '" + topic + "/" + caseName + "' not found in fragments.in.java"
			);
		}
		final var outputBody = parsed.outputCases().get(caseName);
		return new FullFixture(List.copyOf(inputBody), outputBody == null ? List.of() : List.copyOf(outputBody));
	}

	// Deprecated for removal: migrate call sites to case slices (cases.*.in.java and
	// cases.*.out.java) read through loadCaseSlice.
	@CheckReturnValue
	@Deprecated(forRemoval = true)
	@Nullable
	public static String loadCaseExpected(@Nonnull String topic, @Nonnull String caseName) {
		final var parsed = loadTopic(topic);
		final var body = parsed.outputCases().get(caseName);
		if (body == null)
			return null;
		return String.join("\n", body);
	}

	@CheckReturnValue
	@Nonnull
	public static CaseSlice loadCaseSlice(@Nonnull String topic, @Nonnull String caseName) throws IOException, URISyntaxException {
		return loadCaseSlice(topic, caseName, "");
	}

	@CheckReturnValue
	@Nonnull
	public static CaseSlice loadCaseSlice(@Nonnull String topic, @Nonnull String caseName, @Nonnull String variantSuffix) throws IOException, URISyntaxException {
		final var cacheKey = topic + '\0' + variantSuffix + '\0' + caseName;
		final var cached = CASE_SLICE_CACHE.get(cacheKey);
		if (cached != null)
			return cached;
		final var topicResource = INPUTS_BASE + topic + "/";
		final var topicUrl = TestResources.class.getResource(topicResource);
		if (topicUrl == null)
			throw new IllegalStateException("Topic resources not found: " + topic);
		final var topicDir = Path.of(topicUrl.toURI());

		try (var stream = Files.list(topicDir)) {
			final var violationFiles = stream
					.filter(TestResources::isViolationFile)
					.toList();
			for (var violationPath : violationFiles) {
				final var slice = tryLoadSliceFromInput(violationPath, caseName, topicDir, variantSuffix);
				if (slice != null) {
					CASE_SLICE_CACHE.put(cacheKey, slice);
					return slice;
				}
			}
		}
		throw new IllegalStateException("Case '" + caseName + "' not found in any cases.*.in.java under " + topic);
	}

	// Deprecated for removal: migrate call sites to case slices (cases.*.in.java and
	// cases.*.out.java) read through loadCaseSlice.
	@CheckReturnValue
	@Deprecated(forRemoval = true)
	@Nonnull
	public static String loadCaseSource(@Nonnull String topic, @Nonnull String caseName) {
		final var parsed = loadTopic(topic);
		final var body = parsed.inputCases().get(caseName);
		if (body == null) {
			throw new IllegalStateException(
					"Case '" + topic + "/" + caseName + "' not found in fragments.in.java"
			);
		}
		return String.join("\n", stripDirectives(body).lines());
	}

	// Deprecated for removal: migrate call sites (transitively via assertSimpleFix)
	// to slice-based fixtures and assertCaseFix.
	@CheckReturnValue
	@Deprecated(forRemoval = true)
	@Nonnull
	public static SnippetFixture loadSnippet(@Nonnull String topic, @Nonnull String snippetName) throws IOException, URISyntaxException {
		final var parsed = loadTopic(topic);
		final var inputBody = parsed.inputCases().get(snippetName);
		if (inputBody == null) {
			throw new IllegalStateException(
					"Snippet '" + topic + "/" + snippetName + "' not found in fragments.in.java"
			);
		}
		final var stripped = stripDirectives(inputBody);
		requireSingleTarget(stripped, topic, snippetName);

		final var states = new ArrayList<List<String>>();
		states.add(stripped.lines());

		final var outputBody = parsed.outputCases().get(snippetName);
		if (outputBody == null)
			return new SnippetFixture(List.copyOf(states), List.copyOf(stripped.targets()), false);

		states.add(List.copyOf(outputBody));
		return new SnippetFixture(List.copyOf(states), List.copyOf(stripped.targets()), true);
	}

	@CheckReturnValue
	@Nonnull
	private static ParsedTopic loadTopic(@Nonnull String topic) {
		return TOPIC_CACHE.computeIfAbsent(topic, t -> {
			try {
				final var inputPath = INPUTS_BASE + t + "/" + FRAGMENTS_IN;
				if (TestResources.class.getResource(inputPath) == null)
					throw new IllegalStateException("Topic '" + t + "' not found: " + inputPath);
				final var inputCases = parseFragmentFile(inputPath);
				final var outputCases = parseFragmentFile(INPUTS_BASE + t + "/" + FRAGMENTS_OUT);
				final var orphans = findOrphanOutputCases(inputCases, outputCases);
				if (!orphans.isEmpty()) {
					throw new IllegalStateException(
							"Orphan case(s) in " + INPUTS_BASE + t + "/" + FRAGMENTS_OUT
									+ " with no matching case in " + FRAGMENTS_IN + ": " + orphans
					);
				}
				return new ParsedTopic(inputCases, outputCases);
			}
			catch (IOException | URISyntaxException e) {
				throw new IllegalStateException("Failed to load fragments for topic '" + t + "'", e);
			}
		});
	}

	@CheckReturnValue
	@Nonnull
	private static String parseCaseName(@Nonnull String markerLine) {
		final var content = markerLine.substring(CASE_MARKER.length()).trim();
		final var end = content.indexOf("===");
		final var name = end < 0 ? content : content.substring(0, end).trim();
		if (name.isEmpty())
			throw new IllegalStateException("Empty case name in marker: " + markerLine);
		return name;
	}

	@CheckReturnValue
	@Nullable
	private static TargetPoint parseExplicitTarget(@Nonnull String line) {
		final var trimmed = line.trim();
		if (!trimmed.startsWith(TARGET_LINE_PREFIX))
			return null;
		final var rest = trimmed.substring(TARGET_LINE_PREFIX.length()).trim();
		final var colIdx = rest.indexOf("col=");
		if (colIdx < 0)
			return null;
		final var lineStr = rest.substring(0, colIdx).trim();
		final var colStr = rest.substring(colIdx + "col=".length()).trim();
		try {
			return new TargetPoint(Integer.parseInt(lineStr), Integer.parseInt(colStr));
		}
		catch (NumberFormatException ignored) {
			return null;
		}
	}

	@CheckReturnValue
	@Nonnull
	private static Map<String, List<String>> parseFragmentFile(@Nonnull String resourcePath) throws IOException, URISyntaxException {
		final var url = TestResources.class.getResource(resourcePath);
		if (url == null)
			return Map.of();
		final var lines = Files.readAllLines(Path.of(url.toURI()));
		final var result = new LinkedHashMap<String, List<String>>();
		String currentName = null;
		String previousCaseName = null;
		var currentBody = new ArrayList<String>();
		var seenAnyCase = false;
		var blanksSincePreviousEnd = 0;
		var nonBlanksSincePreviousEnd = 0;
		for (var i = 0; i < lines.size(); ++i) {
			final var line = lines.get(i);
			final var trimmed = line.trim();
			if (trimmed.startsWith(CASE_MARKER)) {
				if (currentName != null) {
					throw new IllegalStateException(
							"Case '" + currentName + "' in " + resourcePath + " missing '" + END_MARKER + "' terminator before next case"
					);
				}
				final var name = parseCaseName(trimmed);
				final var canonical = CASE_MARKER + " " + name + " ===";
				if (!line.equals(canonical)) {
					throw new IllegalStateException(
							"Malformed case marker in " + resourcePath + " at line " + (i + 1)
									+ ": expected exactly '" + canonical + "', got '" + line + "'"
					);
				}
				if (seenAnyCase && (blanksSincePreviousEnd != 1 || nonBlanksSincePreviousEnd != 0)) {
					throw new IllegalStateException(
							"Expected exactly one blank line between '" + END_MARKER + "' and next case in "
									+ resourcePath + " (line " + (i + 1) + "); found "
									+ blanksSincePreviousEnd + " blank line(s) and "
									+ nonBlanksSincePreviousEnd + " non-blank line(s)"
					);
				}
				if (previousCaseName != null && name.compareTo(previousCaseName) < 0) {
					throw new IllegalStateException(
							"Case '" + name + "' in " + resourcePath + " (line " + (i + 1)
									+ ") must come before '" + previousCaseName
									+ "', cases must be alphabetically sorted"
					);
				}
				previousCaseName = name;
				seenAnyCase = true;
				currentName = name;
				currentBody = new ArrayList<>();
			}
			else if (trimmed.equals(END_MARKER)) {
				if (!line.equals(END_MARKER)) {
					throw new IllegalStateException(
							"Malformed end marker in " + resourcePath + " at line " + (i + 1)
									+ ": expected exactly '" + END_MARKER + "', got '" + line + "'"
					);
				}
				if (currentName == null) {
					throw new IllegalStateException(
							"Unexpected '" + END_MARKER + "' with no open case in " + resourcePath
					);
				}
				result.put(currentName, List.copyOf(currentBody));
				currentName = null;
				blanksSincePreviousEnd = 0;
				nonBlanksSincePreviousEnd = 0;
			}
			else if (currentName != null) {
				if (trimmed.startsWith(IMPORTS_DIRECTIVE_PREFIX)) {
					throw new IllegalStateException(
							"Snippet '" + currentName + "' in " + resourcePath
									+ " contains '" + IMPORTS_DIRECTIVE_PREFIX.trim()
									+ "' directive, which is only supported in case slices (cases.*.in.java). "
									+ "Move this case to a cases.in.java + cases.out.java slice."
					);
				}
				if ((trimmed.startsWith(TARGET_COL_PREFIX) || trimmed.startsWith(TARGET_LINE_PREFIX)) && !currentBody.isEmpty()) {
					throw new IllegalStateException(
							"Target directive in case '" + currentName + "' in " + resourcePath
									+ " (line " + (i + 1) + ") must be the first line after the case marker"
					);
				}
				currentBody.add(line);
			}
			else if (!seenAnyCase) {
				throw new IllegalStateException(
						"Content before first '" + CASE_MARKER + " ... ===' marker in " + resourcePath
								+ " (line " + (i + 1) + ")"
				);
			}
			else if (trimmed.isEmpty())
				++blanksSincePreviousEnd;
			else
				++nonBlanksSincePreviousEnd;
		}
		if (currentName != null) {
			throw new IllegalStateException(
					"Unclosed case '" + currentName + "' in " + resourcePath
			);
		}
		if (seenAnyCase && (blanksSincePreviousEnd > 0 || nonBlanksSincePreviousEnd > 0)) {
			throw new IllegalStateException(
					"Content after last '" + END_MARKER + "' marker in " + resourcePath
							+ " (" + blanksSincePreviousEnd + " blank line(s), "
							+ nonBlanksSincePreviousEnd + " non-blank line(s))"
			);
		}
		return Map.copyOf(result);
	}

	@CheckReturnValue
	private static int parseTargetCol(@Nonnull String line) {
		final var trimmed = line.trim();
		if (!trimmed.startsWith(TARGET_COL_PREFIX))
			return Integer.MIN_VALUE;
		final var numStr = trimmed.substring(TARGET_COL_PREFIX.length()).trim();
		if (numStr.isEmpty())
			return Integer.MIN_VALUE;
		try {
			return Integer.parseInt(numStr);
		}
		catch (NumberFormatException ignored) {
			return Integer.MIN_VALUE;
		}
	}

	@CheckReturnValue
	@Nonnull
	private static List<String> readResourceLines(@Nonnull Path path) {
		return RESOURCE_LINES_CACHE.computeIfAbsent(path.toString(), p -> {
			try {
				return List.copyOf(Files.readAllLines(path));
			}
			catch (IOException e) {
				throw new IllegalStateException("Failed to read test resource: " + path, e);
			}
		});
	}

	/**
	 * Cached line read for a classpath resource path (e.g.
	 * {@code /com/etk2000/checkstyle/inputs/<topic>/cases.in.java}). Shares
	 * {@link #RESOURCE_LINES_CACHE} with the slice loader, so a file read here
	 * and one read while slicing the same file collapse to a single read.
	 */
	@CheckReturnValue
	@Nonnull
	public static List<String> readResourceLines(@Nonnull String resourcePath) throws URISyntaxException {
		return readResourceLines(resolveResource(resourcePath));
	}

	private static void requireSingleTarget(
			@Nonnull StripResult stripped,
			@Nonnull String topic,
			@Nonnull String snippetName
	) {
		if (stripped.targets().size() == 1)
			return;
		throw new IllegalStateException(
				"Snippet '" + topic + "/" + snippetName
						+ "' must have exactly one '// target:' directive (found "
						+ stripped.targets().size() + ")."
		);
	}

	@CheckReturnValue
	@Nonnull
	private static Path resolveFixedPath(@Nonnull Path violationPath, @Nonnull Path topicDir, @Nonnull String variantSuffix) {
		final var inputFileName = violationPath.getFileName().toString();
		final var propSuffix = stripFixtureKeySuffix(variantSuffix, inputFileName);
		if (!propSuffix.isEmpty()) {
			final var variantReplacement = ".out." + propSuffix + ".java";
			final var variantPath = topicDir.resolve(StringUtil.replaceSuffix(inputFileName, INPUT_SUFFIX, variantReplacement));
			if (Files.exists(variantPath))
				return variantPath;
		}
		return topicDir.resolve(StringUtil.replaceSuffix(inputFileName, INPUT_SUFFIX, ".out.java"));
	}

	@CheckReturnValue
	@Nonnull
	private static Path resolveResource(@Nonnull String resourcePath) throws URISyntaxException {
		final var url = TestResources.class.getResource(resourcePath);
		Objects.requireNonNull(url, "Test resource not found: " + resourcePath);
		return Path.of(url.toURI());
	}

	@CheckReturnValue
	@Nullable
	public static List<String> sliceCase(@Nonnull List<String> allLines, @Nonnull String caseName) {
		final var openMarker = CASE_MARKER + " " + caseName + " ===";
		var start = -1;
		for (var i = 0; i < allLines.size(); ++i) {
			if (allLines.get(i).trim().equals(openMarker)) {
				start = i + 1;
				break;
			}
		}
		if (start < 0)
			return null;
		for (var i = start; i < allLines.size(); ++i) {
			if (allLines.get(i).trim().equals(END_MARKER))
				return translateDirectives(allLines.subList(start, i));
		}
		throw new IllegalStateException("Case '" + caseName + "' has open marker but no '" + END_MARKER + "' terminator");
	}

	@CheckReturnValue
	@Nonnull
	private static StripResult stripDirectives(@Nonnull List<String> raw) {
		final var out = new ArrayList<String>();
		final var targets = new ArrayList<TargetPoint>();
		var hasExplicitLine = false;
		for (var line : raw) {
			final var explicit = parseExplicitTarget(line);
			if (explicit != null) {
				targets.add(explicit);
				hasExplicitLine = true;
				continue;
			}
			final var col = parseTargetCol(line);
			if (col == Integer.MIN_VALUE)
				out.add(line);
			else
				targets.add(new TargetPoint(out.size(), col));
		}
		if (!hasExplicitLine && !targets.isEmpty() && targets.getLast().line() >= out.size()) {
			throw new IllegalStateException(
					"'// target:' directive must be followed by a target line (directive on last line of case is not allowed)."
			);
		}
		return new StripResult(List.copyOf(out), List.copyOf(targets));
	}

	@CheckReturnValue
	@Nonnull
	private static String stripFixtureKeySuffix(@Nonnull String variantSuffix, @Nonnull String inputFileName) {
		final var middle = inputVariant(inputFileName);
		if (variantSuffix.isEmpty() || middle.isEmpty())
			return variantSuffix;
		if (variantSuffix.equals(middle))
			return "";
		final var suffix = "." + middle;
		if (variantSuffix.endsWith(suffix))
			return variantSuffix.substring(0, variantSuffix.length() - suffix.length());
		return variantSuffix;
	}

	/**
	 * Every fixture under {@code inputs/<topic>}, subdirectories included, as a path relative to
	 * {@code inputs/}, sorted. The {@code fragments.*} files are left out, since a fragment need not
	 * compile.
	 */
	@CheckReturnValue
	@Nonnull
	public static List<String> topicFixtures(@Nonnull String topic) throws IOException, URISyntaxException {
		final var inputs = resolveResource(INPUTS_BASE);
		try (var paths = Files.walk(inputs.resolve(topic))) {
			return paths.filter(path -> path.toString().endsWith(".java") && !path.getFileName().toString().startsWith("fragments."))
					.map(path -> inputs.relativize(path).toString().replace('\\', '/'))
					.sorted()
					.toList();
		}
	}

	/**
	 * Expands the per-slice header directives into the Java lines the slice's
	 * input/fixed body actually presents to the check and fixer, leaving every
	 * other line verbatim:
	 * <ul>
	 *   <li>{@code // package: x} becomes {@code package x;}. Kept as a comment in
	 *       the physical {@code cases.*.java} file (which already declares one
	 *       file-level package and must parse as a single compilation unit), it
	 *       lets a slice that needs its own package context (a check that only
	 *       fires on a package-qualified reference) carry one without a second
	 *       real {@code package} declaration in the file.</li>
	 *   <li>{@code // imports: foo.Foo} becomes {@code import foo.Foo;} (a bare
	 *       FQCN, the common case). When the directive value is instead a full
	 *       import line, one that begins with {@code import } or with a leading
	 *       block comment {@code /*}, it is emitted verbatim, so a slice can carry
	 *       an import line bearing a comment ({@code import foo.Foo; // note},
	 *       {@code /* legacy *&#47; import foo.Foo;}) that a physical import line
	 *       in the linted file could not.</li>
	 * </ul>
	 */
	@CheckReturnValue
	@Nonnull
	public static List<String> translateDirectives(@Nonnull List<String> rawLines) {
		final var bareImports = IMPORTS_DIRECTIVE_PREFIX.trim();
		final var barePackage = PACKAGE_DIRECTIVE_PREFIX.trim();
		final var result = new ArrayList<String>(rawLines.size());
		for (var line : rawLines) {
			final var trimmed = line.trim();
			if (trimmed.startsWith(PACKAGE_DIRECTIVE_PREFIX))
				result.add("package " + trimmed.substring(PACKAGE_DIRECTIVE_PREFIX.length()).trim() + ";");
			else if (trimmed.equals(barePackage)) {
				throw new IllegalStateException(
						"translateDirectives: '" + barePackage
								+ "' directive with empty package name: '" + line + "'"
				);
			}
			else if (trimmed.startsWith(barePackage)) {
				throw new IllegalStateException(
						"translateDirectives: malformed directive (expected '"
								+ PACKAGE_DIRECTIVE_PREFIX + "<package>'): '" + line + "'"
				);
			}
			else if (trimmed.startsWith(IMPORTS_DIRECTIVE_PREFIX)) {
				final var value = trimmed.substring(IMPORTS_DIRECTIVE_PREFIX.length()).trim();
				if (value.startsWith("import ") || value.startsWith("/*"))
					result.add(value);
				else if (value.contains("//") || value.contains("/*")) {
					throw new IllegalStateException(
							"translateDirectives: bare FQCN carries a comment, which would comment out the"
									+ " generated ';'; write it as a full import line instead ('"
									+ IMPORTS_DIRECTIVE_PREFIX + "import " + value + "'): '" + line + "'"
					);
				}
				else
					result.add("import " + value + ";");
			}
			else if (trimmed.equals(bareImports)) {
				throw new IllegalStateException(
						"translateDirectives: '" + bareImports
								+ "' directive with empty FQCN: '" + line + "'"
				);
			}
			else if (trimmed.startsWith(bareImports)) {
				throw new IllegalStateException(
						"translateDirectives: malformed directive (expected '"
								+ IMPORTS_DIRECTIVE_PREFIX + "<fqcn>'): '" + line + "'"
				);
			}
			else
				result.add(line);
		}
		return result;
	}

	@CheckReturnValue
	@Nullable
	private static CaseSlice tryLoadSliceFromInput(
			@Nonnull Path violationPath,
			@Nonnull String caseName,
			@Nonnull Path topicDir,
			@Nonnull String variantSuffix
	) {
		final var inputSlice = sliceCase(readResourceLines(violationPath), caseName);
		if (inputSlice == null)
			return null;
		final var fixedPath = resolveFixedPath(violationPath, topicDir, variantSuffix);
		if (!Files.exists(fixedPath))
			throw new IllegalStateException("Missing Fixed sibling for case '" + caseName + "': " + fixedPath);
		final var fixedSlice = sliceCase(readResourceLines(fixedPath), caseName);
		if (fixedSlice == null)
			throw new IllegalStateException("Case '" + caseName + "' present in Violation but not in Fixed: " + fixedPath);
		return new CaseSlice(caseName, List.copyOf(inputSlice), List.copyOf(fixedSlice));
	}

	/**
	 * Writes the multi-file scenario {@code inputs/<topic>/<scenario>/} into {@code target}: one
	 * directory per scenario, every file copied verbatim (a BOM, CRLF line ends or a trailing newline
	 * survive) at its path inside the scenario. Returns the written files in relative-path order.
	 */
	@Nonnull
	public static List<Path> writeScenario(@Nonnull String topic, @Nonnull String scenario, @Nonnull Path target) throws IOException, URISyntaxException {
		final var resource = INPUTS_BASE + topic + "/" + scenario + "/";
		final var url = TestResources.class.getResource(resource);
		if (url == null)
			throw new IllegalStateException("Scenario directory not found: " + resource);
		return copyScenario(Path.of(url.toURI()), target);
	}

	private TestResources() {
	}
}