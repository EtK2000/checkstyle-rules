package com.etk2000.checkstyle.gradle;

import org.gradle.api.Project;
import org.gradle.api.artifacts.Configuration;
import org.gradle.api.artifacts.ProjectDependency;
import org.gradle.api.attributes.Category;
import org.jetbrains.annotations.VisibleForTesting;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * The minSdk a module's code runs at: the lowest of its own and that of every Android module reaching
 * it through declared project dependencies, followed transitively, since a library an app with minSdk
 * 21 depends on runs on API 21 whatever its own build says. Reads only what each build script
 * declared, never resolving a configuration, so it is exact once every module is evaluated.
 * {@code consumers} maps each module to the modules declaring a main dependency on it, and
 * {@code levels} each module with a readable minSdk to it. {@code substituted} is whether a main
 * configuration has a dependency substitution rule that may turn a declared module dependency into
 * a project one, which a declaration cannot show.
 */
record ConsumerMinSdk(
		@Nonnull Map<Project, List<Project>> consumers,
		@Nonnull Map<Project, Integer> levels,
		boolean substituted
) {
	/** The dependency declarations that put a module's code on another module's main runtime. */
	private static final List<String> MAIN_CONFIGURATIONS =
			List.of("api", "compileOnly", "implementation", "runtimeOnly");
	/** How a variant's form of one of {@link #MAIN_CONFIGURATIONS} ends ({@code debugImplementation}). */
	private static final List<String> MAIN_SUFFIXES =
			MAIN_CONFIGURATIONS.stream().map(ProjectClasspaths::capitalize).toList();
	/** Prefixes of the configurations that only feed tests, which never ship to a device. */
	private static final List<String> TEST_PREFIXES = List.of("androidTest", "test");

	/**
	 * Whether a dependency declared in {@code configuration} reaches the declaring module's main code:
	 * one of {@link #MAIN_CONFIGURATIONS}, or a variant's form of one ({@code debugImplementation},
	 * {@code testnetImplementation}), never a test one ({@code testImplementation},
	 * {@code androidTestApi}), whose prefix is followed by the capitalized rest of the name.
	 */
	@CheckReturnValue
	static boolean isMainConfiguration(@Nonnull String configuration) {
		for (var prefix : TEST_PREFIXES) {
			if (configuration.startsWith(prefix) && (configuration.length() == prefix.length()
					|| Character.isUpperCase(configuration.charAt(prefix.length()))))
				return false;
		}
		return MAIN_CONFIGURATIONS.contains(configuration) || MAIN_SUFFIXES.stream().anyMatch(configuration::endsWith);
	}

	/** {@code project}'s own minSdk as a number, null when it has none or one too large to be a level. */
	@CheckReturnValue
	@Nullable
	private static Integer level(@Nonnull Project project) {
		try {
			final var level = Integer.parseInt(CheckstylePlugin.resolveMinSdk(project));
			return level == Integer.MAX_VALUE ? null : level;
		}
		catch (NumberFormatException e) {
			return null;
		}
	}

	/** Whether {@code configuration} has a substitution rule that may hand it a project dependency. */
	@CheckReturnValue
	private static boolean mayAddProjectDependency(@Nonnull Configuration configuration) {
		final var substitutions = configuration.getResolutionStrategy().getDependencySubstitution();
		return Boolean.TRUE.equals(ProjectClasspaths.getter(substitutions, "rulesMayAddProjectDependency"));
	}

	/**
	 * What {@code read} answers, null when this Gradle lacks an API it calls, such as
	 * {@code ProjectDependency.getPath}, which is Gradle 8.11.
	 */
	@CheckReturnValue
	@Nullable
	@VisibleForTesting
	static <T> T orUnreadable(@Nonnull Supplier<T> read) {
		try {
			return read.get();
		}
		catch (NoClassDefFoundError | NoSuchMethodError e) {
			return null;
		}
	}

	/**
	 * The declared main dependencies of every module under {@code root}, read once, null when this
	 * Gradle lacks an API the read calls ({@code ProjectDependency.getPath} is Gradle 8.11).
	 */
	@CheckReturnValue
	@Nullable
	static ConsumerMinSdk read(@Nonnull Project root) {
		return orUnreadable(() -> {
			final var consumers = new HashMap<Project, List<Project>>();
			final var levels = new HashMap<Project, Integer>();
			var substituted = false;
			for (var project : root.getAllprojects()) {
				final var level = level(project);
				if (level != null)
					levels.put(project, level);
				final var configurations = project.getConfigurations();
				for (var name : configurations.getNames()) {
					if (!isMainConfiguration(name))
						continue;
					final var configuration = configurations.getByName(name);
					substituted |= mayAddProjectDependency(configuration);
					for (var dependency : configuration.getDependencies().withType(ProjectDependency.class)) {
						final var category = dependency.getAttributes().getAttribute(Category.CATEGORY_ATTRIBUTE);
						final var platform = category != null && (Category.REGULAR_PLATFORM.equals(category.getName())
								|| Category.ENFORCED_PLATFORM.equals(category.getName()));
						final var module = platform ? null : root.findProject(dependency.getPath());
						if (module != null)
							consumers.computeIfAbsent(module, key -> new ArrayList<>()).add(project);
					}
				}
			}
			return new ConsumerMinSdk(consumers, levels, substituted);
		});
	}

	/**
	 * The lowest of {@code target}'s own minSdk ({@link CheckstylePlugin#resolveMinSdk}) and the minSdk
	 * of every module whose main dependencies reach {@code target}, its own when none is lower. A
	 * consumer without a readable minSdk contributes nothing. Null when a substitution rule may hide a
	 * consumer, and another module has a minSdk to pass on.
	 */
	@CheckReturnValue
	@Nullable
	String lowest(@Nonnull Project target) {
		if (substituted && levels.keySet().stream().anyMatch(project -> project != target))
			return null;

		var lowest = levels.getOrDefault(target, Integer.MAX_VALUE);
		var lowered = false;
		final var queue = new ArrayDeque<Project>();
		final var seen = new HashSet<Project>();
		queue.add(target);
		seen.add(target);
		while (!queue.isEmpty()) {
			for (var consumer : consumers.getOrDefault(queue.poll(), List.of())) {
				if (!seen.add(consumer))
					continue;
				queue.add(consumer);
				final var level = levels.get(consumer);
				if (level != null && level < lowest) {
					lowest = level;
					lowered = true;
				}
			}
		}
		// the own value as the module declared it, which a level read back as a number may not spell
		return lowered ? String.valueOf(lowest) : CheckstylePlugin.resolveMinSdk(target);
	}
}