package com.etk2000.checkstyle.gradle;

import com.etk2000.checkstyle.gradle.fix.CheckstyleFixTask;
import com.etk2000.checkstyle.gradle.fix.LineLength;

import org.gradle.api.Action;
import org.gradle.api.DefaultTask;
import org.gradle.api.GradleException;
import org.gradle.api.Plugin;
import org.gradle.api.Project;
import org.gradle.api.Task;
import org.gradle.api.artifacts.Configuration;
import org.gradle.api.file.FileCollection;
import org.gradle.api.file.RegularFileProperty;
import org.gradle.api.plugins.AppliedPlugin;
import org.gradle.api.plugins.JavaBasePlugin;
import org.gradle.api.plugins.quality.Checkstyle;
import org.gradle.api.plugins.quality.CheckstyleExtension;
import org.gradle.api.provider.Provider;
import org.gradle.api.tasks.ClasspathNormalizer;
import org.gradle.api.tasks.OutputFile;
import org.gradle.api.tasks.SourceSet;
import org.gradle.api.tasks.SourceSetContainer;
import org.gradle.api.tasks.TaskAction;
import org.gradle.work.DisableCachingByDefault;
import org.jetbrains.annotations.VisibleForTesting;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.regex.Pattern;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

public class CheckstylePlugin implements Plugin<Project> {
	@DisableCachingByDefault(
			because = "Extracts a static resource from the plugin JAR; no trackable inputs to cache against"
	)
	public abstract static class ExtractCheckstyleConfig extends DefaultTask {
		@TaskAction
		public void extract() {
			final var outputFile = getOutputFile().get().getAsFile();
			try (var in = CheckstylePlugin.class.getResourceAsStream("/com/etk2000/checkstyle/checkstyle.xml")) {
				if (in == null)
					throw new IllegalStateException("Bundled checkstyle.xml not found in plugin JAR");

				final var parent = outputFile.getParentFile();
				if (parent != null)
					Files.createDirectories(parent.toPath());
				try (var out = Files.newOutputStream(outputFile.toPath())) {
					in.transferTo(out);
				}
			}
			catch (IOException e) {
				throw new RuntimeException("Failed to extract checkstyle.xml", e);
			}
		}

		@OutputFile
		public abstract RegularFileProperty getOutputFile();
	}

	private static final Pattern MANIFEST_MIN_SDK = Pattern.compile(
			"android:minSdkVersion\\s*=\\s*\"(\\d+)\""
	);
	private static final Pattern XML_ATTR_MESSAGE = Pattern.compile("message=\"([^\"]+)\"");
	private static final Pattern XML_ATTR_SEVERITY = Pattern.compile("severity=\"([^\"]+)\"");
	private static final Pattern XML_ATTR_SOURCE = Pattern.compile("source=\"([^\"]+)\"");
	private static final Pattern XML_ERROR = Pattern.compile("<error\\b[^>]*/>");
	private static final String BOOT_CLASSPATH_UNAVAILABLE = "AGP gave no Android boot classpath";
	private static final String CHECKSTYLE_MAIN = "checkstyleMain";
	/** What Gradle's checkstyle plugin names a source set's checkstyle task after. */
	private static final String CHECKSTYLE_TASK_VERB = "checkstyle";
	private static final String CHECKSTYLE_TEST = "checkstyleTest";
	private static final String FIX_HINT = "checkstyleFixHint";
	static final String MIN_SDK = "minSdk";
	/** The config property the bundled {@code checkstyle.xml} reads its {@link HandProjectClasspath} file from. */
	static final String PROJECT_CLASSPATH_FILE_PROPERTY = "projectClasspathFile";
	private static final String CHECKSTYLE_VERSION;

	static {
		final var props = new Properties();
		try (var in = CheckstylePlugin.class.getResourceAsStream("/com/etk2000/checkstyle/plugin.properties")) {
			if (in == null)
				throw new IllegalStateException("plugin.properties not found in plugin JAR");
			props.load(in);
		}
		catch (IOException e) {
			throw new RuntimeException("Failed to load plugin.properties", e);
		}
		CHECKSTYLE_VERSION = props.getProperty("checkstyle.version");
	}

	private static void addDependencies(@Nonnull Project project, @Nonnull Configuration checkstyleConfig) {
		checkstyleConfig.getDependencies().add(
				project.getDependencies().create("com.puppycrawl.tools:checkstyle:" + CHECKSTYLE_VERSION)
		);

		// Add this plugin's own JAR to the checkstyle classpath so custom check classes are available
		URI pluginJar = null;
		try {
			pluginJar = CheckstylePlugin.class.getProtectionDomain().getCodeSource().getLocation().toURI();
		}
		catch (Exception ignored) {
		}
		if (pluginJar != null) {
			checkstyleConfig.getDependencies().add(
					project.getDependencies().create(project.files(new File(pluginJar)))
			);
		}
	}

	/**
	 * Keeps a task that ran without Android types, since AGP gave no boot classpath, from being
	 * cached, taken as up to date or stored in the configuration cache, so the next build asks AGP
	 * again.
	 */
	private static void bootClasspathUnavailable(@Nonnull Task task) {
		task.getOutputs().doNotCacheIf(BOOT_CLASSPATH_UNAVAILABLE, t -> true);
		task.getOutputs().upToDateWhen(t -> false);
		task.notCompatibleWithConfigurationCache(BOOT_CLASSPATH_UNAVAILABLE);
	}

	/**
	 * The config properties {@code extension} holds when this is called, none when a script set them to
	 * null. A map without a {@code minSdk} gets {@code resolvedMinSdk}, once the module is evaluated:
	 * a script replacing the map in its own {@code afterEvaluate} drops the one the plugin put in it.
	 */
	@CheckReturnValue
	@Nonnull
	private static Map<String, Object> configProperties(
			@Nonnull CheckstyleExtension extension, @Nonnull Provider<String> resolvedMinSdk
	) {
		final var configured = extension.getConfigProperties();
		final var properties =
				configured == null ? new LinkedHashMap<String, Object>() : new LinkedHashMap<>(configured);
		if (resolvedMinSdk.isPresent())
			properties.putIfAbsent(MIN_SDK, resolvedMinSdk.get());
		return properties;
	}

	/** The value of {@code name} in {@code properties} when the provider is queried, absent when it holds none. */
	@CheckReturnValue
	@Nonnull
	private static Provider<String> configProperty(
			@Nonnull Provider<Map<String, Object>> properties, @Nonnull String name
	) {
		return properties.map(values -> {
			final var value = values.get(name);
			return value == null ? null : String.valueOf(value);
		});
	}

	/**
	 * Counts total and fixable violations in a Checkstyle XML report file.
	 * Returns {total, fixable}. Only error-severity violations are counted as
	 * fixable, matching the fix task's behavior. TreeWalker violations are
	 * matched by source name; regexp-based violations are matched by message
	 * (since their XML source is the generic RegexpMultiline/RegexpSingleline
	 * class name).
	 */
	@Nonnull
	@VisibleForTesting
	static int[] countViolations(
			@Nonnull File xmlReport,
			@Nonnull Set<String> fixableNames,
			@Nonnull Set<String> fixableMessages
	) {
		if (!xmlReport.exists())
			return new int[]{0, 0};
		try {
			final var content = Files.readString(xmlReport.toPath());
			final var errorMatcher = XML_ERROR.matcher(content);
			var total = 0;
			var fixable = 0;
			while (errorMatcher.find()) {
				final var element = errorMatcher.group();
				++total;

				final var severityMatcher = XML_ATTR_SEVERITY.matcher(element);
				if (!severityMatcher.find() || !"error".equals(severityMatcher.group(1)))
					continue;

				final var sourceMatcher = XML_ATTR_SOURCE.matcher(element);
				if (sourceMatcher.find() && fixableNames.contains(sourceMatcher.group(1)))
					++fixable;
				else {
					final var messageMatcher = XML_ATTR_MESSAGE.matcher(element);
					if (messageMatcher.find() && fixableMessages.contains(messageMatcher.group(1)))
						++fixable;
				}
			}
			return new int[]{total, fixable};
		}
		catch (IOException e) {
			return new int[]{0, 0};
		}
	}

	/**
	 * Fails, saying to apply {@code java} first, when this plugin already registered {@code taskName},
	 * which the {@code java} plugin's checkstyle plugin is about to register for a source set: the
	 * script looked it up before applying {@code java}, so this plugin's rule registered its own, and
	 * Gradle cannot unregister a task, so the two cannot be reconciled.
	 */
	private static void failOnTaskClash(@Nonnull Project project, @Nonnull String taskName) {
		if (project.getTasks().getNames().contains(taskName)) {
			throw new GradleException(
					"Apply the java plugin before looking up " + taskName
							+ ": the lookup came first, so com.etk2000.checkstyle registered its own for a module without it"
			);
		}
	}

	/**
	 * Fails when {@code task} was given {@code configProperties} of its own that set
	 * {@code maxLineLength} to another value than {@code extensionProperties} hold, the default when
	 * they hold none, compared by their string forms: the fix tasks read the limit off the extension,
	 * so a task holding another would report lines the fix tasks never wrap.
	 */
	static void failOnTaskMaxLineLength(@Nonnull Checkstyle task, @Nonnull Map<String, Object> extensionProperties) {
		final var own = task.getConfigProperties();
		if (own == null || !own.containsKey(LineLength.MAX_LINE_LENGTH_PROPERTY))
			return;
		final var extensionMax = extensionProperties.get(LineLength.MAX_LINE_LENGTH_PROPERTY);
		final var expected = String.valueOf(extensionMax == null ? LineLength.DEFAULT_MAX_LINE_LENGTH : extensionMax);
		final var taskMax = String.valueOf(own.get(LineLength.MAX_LINE_LENGTH_PROPERTY));
		if (!taskMax.equals(expected)) {
			throw new GradleException(
					"Task " + task.getName() + " sets " + LineLength.MAX_LINE_LENGTH_PROPERTY + " to " + taskMax
							+ " in its own configProperties, but the checkstyle extension sets it to " + expected
							+ ": " + LineLength.MAX_LINE_LENGTH_PROPERTY + " is set once, on the checkstyle extension"
			);
		}
	}

	@VisibleForTesting
	static String readMinSdkFromManifest(@Nonnull Project project) {
		final var manifest = new File(project.getProjectDir(), "src/main/AndroidManifest.xml");
		if (!manifest.exists())
			return null;

		try {
			final var content = Files.readString(manifest.toPath());
			final var matcher = MANIFEST_MIN_SDK.matcher(content);
			if (matcher.find())
				return matcher.group(1);
		}
		catch (IOException ignored) {
		}
		return null;
	}

	/**
	 * Registers this plugin's tasks, and has every checkstyle task, the plugin's own, a {@code java}
	 * source set's or one the consumer registers, resolve types from what the sources it checks
	 * compile against: a {@code java} source set's checkstyle task from that source set's, the
	 * plugin's own {@value #CHECKSTYLE_TEST} from the test sources', any other from the main
	 * sources'. Each source set's classpath is built once, and shared by every task reading it.
	 */
	private static void registerTasks(
			@Nonnull Project project,
			@Nonnull String extractTaskName,
			@Nonnull Configuration checkstyleConfig,
			@Nonnull CheckstyleExtension extension,
			@Nonnull Provider<String> resolvedMinSdk
	) {
		// read when queried rather than now, since a build assigning configProperties replaces the map
		final var properties = project.getProviders().provider(() -> configProperties(extension, resolvedMinSdk));
		final var boot = new AtomicReference<BootClasspath>();
		final Supplier<BootClasspath> bootLookup =
				() -> boot.updateAndGet(looked -> looked != null ? looked : ProjectClasspaths.bootClasspath(project));
		final var bootClasspath = project.files((Callable<List<File>>) () -> bootLookup.get().files());
		// AGP's boot classpath is only final once every project is evaluated, and a failed lookup must not outlive this build
		project.getGradle().projectsEvaluated(gradle -> {
			if (bootLookup.get().unavailable()) {
				project.getTasks().withType(Checkstyle.class).configureEach(CheckstylePlugin::bootClasspathUnavailable);
				project.getTasks().withType(CheckstyleFixTask.class).configureEach(
						CheckstylePlugin::bootClasspathUnavailable
				);
			}
		});
		final var classpaths = new HashMap<String, FileCollection>();
		final Function<String, FileCollection> classpathOf =
				sourceSet -> classpaths.computeIfAbsent(sourceSet, name -> ProjectClasspaths.of(project, name));
		final var mainClasspath = classpathOf.apply(SourceSet.MAIN_SOURCE_SET_NAME);
		final var testClasspath = classpathOf.apply(SourceSet.TEST_SOURCE_SET_NAME);
		final var sourceSetOfTask = new HashMap<String, String>();
		final Action<AppliedPlugin> mapSourceSetTasks = java -> project.getExtensions().getByType(
				SourceSetContainer.class
		).all(sourceSet ->
				sourceSetOfTask.put(sourceSet.getTaskName(CHECKSTYLE_TASK_VERB, null), sourceSet.getName())
		);
		project.getPluginManager().withPlugin("java", mapSourceSetTasks);

		project.getTasks().withType(Checkstyle.class).configureEach(task -> {
			final var sourceSet = sourceSetOfTask.getOrDefault(task.getName(), SourceSet.MAIN_SOURCE_SET_NAME);
			final var projectClasspath = classpathOf.apply(sourceSet);
			task.dependsOn(extractTaskName);
			task.doFirst(new HandProjectClasspath(
					properties, bootClasspath, projectClasspath, ProjectClasspaths.sourceRoots(project, sourceSet)
			));
			task.getInputs().files(bootClasspath, projectClasspath).withPropertyName("projectClasspath").withNormalizer(
					ClasspathNormalizer.class
			);
			// the task's own config properties, already an input, lack it once a script drops it from the extension's
			task.getInputs().property(MIN_SDK, configProperty(properties, MIN_SDK)).optional(true);
			if (CHECKSTYLE_MAIN.equals(task.getName()) || CHECKSTYLE_TEST.equals(task.getName()))
				task.finalizedBy(FIX_HINT);
		});

		final var configDirectory = extension.getConfigDirectory();
		project.getTasks().withType(CheckstyleFixTask.class).configureEach(task -> {
			task.getBootClasspath().from(bootClasspath);
			task.getCheckstyleClasspath().from(checkstyleConfig);
			task.getConfigDirectory().set(configDirectory);
			task.getMaxLineLength().set(
					configProperty(properties, LineLength.MAX_LINE_LENGTH_PROPERTY).orElse(
							String.valueOf(LineLength.DEFAULT_MAX_LINE_LENGTH)
					)
			);
			task.getMinSdk().set(configProperty(properties, MIN_SDK));
		});
		project.getTasks().register(
				"checkstyleFix",
				CheckstyleFixTask.class,
				task -> {
					task.setDescription("Auto-fix simple checkstyle violations in main sources.");
					task.setGroup("verification");
					task.getProjectClasspath().from(mainClasspath);
					task.getSource().set(project.file("src/main/java"));
				}
		);

		final var testDir = project.file("src/test/java");
		project.getTasks().register(
				"checkstyleFixAll",
				DefaultTask.class,
				task -> {
					task.dependsOn("checkstyleFix", "checkstyleFixTest");
					task.setDescription("Auto-fix simple checkstyle violations in all sources.");
					task.setGroup("verification");
				}
		);

		project.getTasks().register(
				"checkstyleFixTest",
				CheckstyleFixTask.class,
				task -> {
					task.setDescription("Auto-fix simple checkstyle violations in test sources.");
					task.setGroup("verification");
					task.getProjectClasspath().from(testClasspath);
					task.onlyIf(t -> testDir.exists());
					task.getSource().set(testDir);
				}
		);

		final var reportsDir =
				new File(project.getLayout().getBuildDirectory().getAsFile().get(), "reports/checkstyle");
		project.getTasks().register(
				FIX_HINT,
				CheckstyleFixTask.class,
				task -> {
					task.mustRunAfter(CHECKSTYLE_MAIN, CHECKSTYLE_TEST);
					task.getOutputs().upToDateWhen(t -> false);
					task.getDryRun().set(true);
					// one run counts main and test sources together, so it sees what either compiles against
					task.getProjectClasspath().from(mainClasspath, testClasspath);
					task.getSource().set(project.file("src/main/java"));
					final var testSrcDir = project.file("src/test/java");
					if (testSrcDir.isDirectory())
						task.getTestSource().set(testSrcDir);
					task.doFirst(t -> {
						final var fixableMessages = FixableCheckNames.FIXABLE_MESSAGES;
						final var fixableNames = FixableCheckNames.all();
						final var mainCounts =
								countViolations(new File(reportsDir, "main.xml"), fixableNames, fixableMessages);
						final var testCounts =
								countViolations(new File(reportsDir, "test.xml"), fixableNames, fixableMessages);
						final var total = mainCounts[0] + testCounts[0];
						final var mainFixable = mainCounts[1];
						final var testFixable = testCounts[1];
						final var taskName = selectFixTaskName(mainFixable, testFixable);
						task.getDryRunTotal().set(total);
						task.getDryRunTaskName().set(taskName);
					});
				}
		);

		// the java plugin's checkstyle plugin registers these for its source sets, whether it comes before
		// or after this plugin, so a rule registers the plugin's own only once a lookup finds neither.
		// It must create the task, not just register it, as findByName misses a task a rule only registered
		sourceSetOfTask.put(CHECKSTYLE_TEST, SourceSet.TEST_SOURCE_SET_NAME);
		project.getTasks().addRule(
				CHECKSTYLE_MAIN + ", " + CHECKSTYLE_TEST
						+ ": check src/main/java, src/test/java in a module without the java plugin",
				name -> {
					if (CHECKSTYLE_MAIN.equals(name)) {
						project.getTasks().register(
								CHECKSTYLE_MAIN,
								Checkstyle.class,
								task -> {
									task.include("**/*.java");
									task.setClasspath(project.files());
									task.setSource(project.fileTree("src/main/java"));
								}
						).get();
					}
					else if (CHECKSTYLE_TEST.equals(name)) {
						project.getTasks().register(
								CHECKSTYLE_TEST,
								Checkstyle.class,
								task -> {
									task.include("**/*.java");
									task.onlyIf(t -> testDir.exists());
									task.setClasspath(project.files());
									task.setSource(project.fileTree("src/test/java"));
								}
						).get();
					}
				}
		);

		project.afterEvaluate(p -> {
			// a name in dependsOn or mustRunAfter never consults rules, so both must exist once the script ran
			final var checkstyleMain = p.getTasks().named(CHECKSTYLE_MAIN);
			final var checkstyleTest = p.getTasks().named(CHECKSTYLE_TEST);
			final var checkTask = p.getTasks().findByName("check");
			if (checkTask != null)
				checkTask.dependsOn(checkstyleMain, checkstyleTest);
		});
	}

	/**
	 * Defaults {@code maxLineLength} in {@code configProperties} when the build sets none, never
	 * replacing the build's own, and fails the build on one that is not a positive integer, which every
	 * check reading it would otherwise reject on its own.
	 */
	@VisibleForTesting
	static void resolveMaxLineLength(@Nonnull Map<String, Object> configProperties) {
		final var configured = configProperties.putIfAbsent(
				LineLength.MAX_LINE_LENGTH_PROPERTY,
				String.valueOf(LineLength.DEFAULT_MAX_LINE_LENGTH)
		);
		if (configured == null)
			return;
		try {
			LineLength.parseMaxLineLength(String.valueOf(configured));
		}
		catch (IllegalArgumentException e) {
			throw new GradleException(e.getMessage(), e);
		}
	}

	@VisibleForTesting
	static String resolveMinSdk(@Nonnull Project project) {
		final var android = project.getExtensions().findByName("android");
		final var defaultConfig = android == null ? null : ProjectClasspaths.getter(android, "getDefaultConfig");
		final var minSdk = defaultConfig == null ? null : ProjectClasspaths.getter(defaultConfig, "getMinSdk");
		if (minSdk != null)
			return minSdk.toString();

		final var manifestMinSdk = readMinSdkFromManifest(project);
		if (manifestMinSdk != null)
			return manifestMinSdk;

		// non-Android: assume latest Java (all APIs available)
		return String.valueOf(Integer.MAX_VALUE);
	}

	@CheckReturnValue
	@Nonnull
	@VisibleForTesting
	static String selectFixTaskName(int mainFixable, int testFixable) {
		if (mainFixable > 0 && testFixable <= 0)
			return "checkstyleFix";
		if (mainFixable <= 0 && testFixable > 0)
			return "checkstyleFixTest";
		return "checkstyleFixAll";
	}

	@Override
	public void apply(@Nonnull Project project) {
		// ahead of the checkstyle plugin's own hook, so this fails first when java comes after the plugin's own tasks
		final Action<JavaBasePlugin> guardTaskNames = javaBase -> project.getExtensions().getByType(
				SourceSetContainer.class
		).all(sourceSet ->
				failOnTaskClash(project, sourceSet.getTaskName(CHECKSTYLE_TASK_VERB, null))
		);
		project.getPlugins().withType(JavaBasePlugin.class, guardTaskNames);
		project.getPluginManager().apply("checkstyle");

		final var configFile =
				new File(project.getLayout().getBuildDirectory().getAsFile().get(), "checkstyle/checkstyle.xml");

		final var extractTask = project.getTasks().register(
				"extractCheckstyleConfig",
				ExtractCheckstyleConfig.class,
				task -> task.getOutputFile().set(configFile)
		);

		final var ext = project.getExtensions().getByType(CheckstyleExtension.class);
		ext.getConfigDirectory().set(project.file("config/checkstyle"));
		ext.setConfigFile(configFile);
		ext.setToolVersion(CHECKSTYLE_VERSION);

		final var checkstyleConfig = project.getConfigurations().getByName("checkstyle");
		addDependencies(project, checkstyleConfig);

		final var resolvedMinSdk = project.getObjects().property(String.class);
		project.afterEvaluate(p -> {
			// a Kotlin DSL mapOf(...) hands the extension an immutable map, so the copy replaces it
			final var properties = configProperties(ext, resolvedMinSdk);
			resolveMaxLineLength(properties);
			final var minSdk = resolveMinSdk(p);
			properties.put(MIN_SDK, minSdk);
			resolvedMinSdk.set(minSdk);
			ext.setConfigProperties(properties);
			// once the script ran, so a task it configures has its own properties by the time this looks
			p.getTasks().withType(Checkstyle.class).configureEach(task ->
					failOnTaskMaxLineLength(task, configProperties(ext, resolvedMinSdk))
			);
		});

		registerTasks(project, extractTask.getName(), checkstyleConfig, ext, resolvedMinSdk);
	}
}