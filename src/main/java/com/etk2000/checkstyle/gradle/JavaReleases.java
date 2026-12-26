package com.etk2000.checkstyle.gradle;

import org.gradle.api.JavaVersion;
import org.gradle.api.Project;
import org.gradle.api.plugins.JavaPluginExtension;
import org.gradle.api.tasks.SourceSetContainer;
import org.gradle.api.tasks.compile.JavaCompile;

import java.util.List;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * The Java release a source set compiles at, which the Java-version rules are gated on: the compile
 * task's {@code options.release}, else a {@code --release} in its {@code options.compilerArgs},
 * else its {@code sourceCompatibility}, else the toolchain's language version. Never
 * {@code targetCompatibility}, which can sit above the source level and so would offer APIs and
 * syntax the sources cannot use.
 */
public final class JavaReleases {
	/** What AGP compiles Java sources at when {@code android.compileOptions} sets no source level. */
	private static final String ANDROID_DEFAULT_SOURCE = "8";
	private static final String RELEASE_FLAG = "--release";

	/**
	 * The source level {@code android.compileOptions.sourceCompatibility} sets,
	 * {@link #ANDROID_DEFAULT_SOURCE} when it sets none or an AGP this plugin does not know hides it.
	 */
	@CheckReturnValue
	@Nonnull
	private static String android(@Nonnull Object android) {
		final var compileOptions = ProjectClasspaths.getter(android, "getCompileOptions");
		final var source =
				compileOptions == null ? null : ProjectClasspaths.getter(compileOptions, "getSourceCompatibility");
		return source == null ? ANDROID_DEFAULT_SOURCE : normalize(source);
	}

	/** The release a {@code --release N} or {@code --release=N} in {@code arguments} sets, null when none does. */
	@CheckReturnValue
	@Nullable
	private static String compilerArgsRelease(@Nonnull List<String> arguments) {
		for (var i = arguments.size() - 1; i >= 0; --i) {
			final var argument = arguments.get(i);
			if (argument.startsWith(RELEASE_FLAG + '='))
				return normalize(argument.substring(RELEASE_FLAG.length() + 1));
			if (argument.equals(RELEASE_FLAG) && i + 1 < arguments.size())
				return normalize(arguments.get(i + 1));
		}
		return null;
	}

	@CheckReturnValue
	@Nonnull
	static String lower(@Nonnull String first, @Nonnull String second) {
		return Integer.parseInt(first) <= Integer.parseInt(second) ? first : second;
	}

	/**
	 * {@code release} as the number Checkstyle reads it as: {@code 1.8}, as Gradle's
	 * {@code JavaVersion.VERSION_1_8} spells it, is release 8.
	 */
	@CheckReturnValue
	@Nonnull
	public static String normalize(@Nonnull Object release) {
		final var text = String.valueOf(release);
		try {
			Integer.parseInt(text);
			return text;
		}
		catch (NumberFormatException e) {
			return JavaVersion.toVersion(release).getMajorVersion();
		}
	}

	/**
	 * The release {@code project}'s {@code sourceSet} compiles at, {@link CheckstylePlugin#UNLIMITED}
	 * for one without that source set. An Android module compiles every source set at its
	 * {@code android.compileOptions} source level, against the APIs its minSdk gates.
	 */
	@CheckReturnValue
	@Nonnull
	static String of(@Nonnull Project project, @Nonnull String sourceSet) {
		final var android = project.getExtensions().findByName("android");
		if (android != null)
			return android(android);

		final var sourceSets = project.getExtensions().findByType(SourceSetContainer.class);
		final var set = sourceSets == null ? null : sourceSets.findByName(sourceSet);
		if (set == null)
			return CheckstylePlugin.UNLIMITED;

		final var compile = project.getTasks().withType(JavaCompile.class).findByName(set.getCompileJavaTaskName());
		if (compile == null)
			return CheckstylePlugin.UNLIMITED;

		final var release = compile.getOptions().getRelease();
		if (release.isPresent())
			return String.valueOf(release.get());

		final var argsRelease = compilerArgsRelease(compile.getOptions().getCompilerArgs());
		if (argsRelease != null)
			return argsRelease;

		final var source = sourceCompatibility(compile);
		if (source != null)
			return normalize(source);

		final var toolchain =
				project.getExtensions().getByType(JavaPluginExtension.class).getToolchain().getLanguageVersion();
		return toolchain.isPresent() ? String.valueOf(toolchain.get().asInt()) : CheckstylePlugin.UNLIMITED;
	}

	/**
	 * {@code compile}'s {@code sourceCompatibility}, null when it has none: without a value of its own
	 * the task asks its toolchain, and resolving one that is not installed throws, which a checkstyle
	 * run that never compiles must not.
	 */
	@CheckReturnValue
	@Nullable
	private static String sourceCompatibility(@Nonnull JavaCompile compile) {
		try {
			return compile.getSourceCompatibility();
		}
		catch (RuntimeException e) {
			return null;
		}
	}

	private JavaReleases() {
	}
}