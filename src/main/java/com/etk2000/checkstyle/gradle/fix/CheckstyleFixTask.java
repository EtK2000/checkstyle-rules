package com.etk2000.checkstyle.gradle.fix;

import com.etk2000.checkstyle.gradle.JavaReleases;

import org.gradle.api.DefaultTask;
import org.gradle.api.file.ConfigurableFileCollection;
import org.gradle.api.file.DirectoryProperty;
import org.gradle.api.provider.Property;
import org.gradle.api.tasks.Classpath;
import org.gradle.api.tasks.Input;
import org.gradle.api.tasks.Internal;
import org.gradle.api.tasks.TaskAction;
import org.gradle.work.DisableCachingByDefault;
import org.gradle.workers.WorkerExecutor;

import java.io.File;

import javax.annotation.Nonnull;
import javax.inject.Inject;

/**
 * Thin Gradle task that delegates to {@link CheckstyleFixAction} via the
 * Worker API with classloader isolation.  This class intentionally has no
 * checkstyle API imports so Gradle can decorate it on the buildscript
 * classpath without requiring checkstyle.
 */
@DisableCachingByDefault(because = "Modifies source files in place")
public abstract class CheckstyleFixTask extends DefaultTask {
	private static final String CLASSPATH_FILE_NAME = "classpath.txt";

	@TaskAction
	public void fix() {
		getWorkerExecutor().classLoaderIsolation(spec ->
				spec.getClasspath().from(getCheckstyleClasspath())
		).submit(CheckstyleFixAction.class, this::populate);
	}

	/** An Android project's {@code android.jar}, which the checks resolve types from first; empty otherwise. */
	@Classpath
	public abstract ConfigurableFileCollection getBootClasspath();

	@Classpath
	public abstract ConfigurableFileCollection getCheckstyleClasspath();

	/** Where the user's {@code suppressions.xml} lives, as the checkstyle tasks read it. */
	@Internal
	public abstract DirectoryProperty getConfigDirectory();

	@Internal
	public abstract Property<Boolean> getDryRun();

	@Internal
	public abstract Property<String> getDryRunTaskName();

	@Internal
	public abstract Property<Integer> getDryRunTotal();

	@Input
	public abstract Property<String> getJavaRelease();

	@Input
	public abstract Property<String> getMaxLineLength();

	@Input
	public abstract Property<String> getMinSdk();

	/**
	 * The directories of the module's own classes, which the checks resolve types from ahead of
	 * {@link #getProjectClasspath}. Never an input: they are read as the last compile left them, so
	 * this task neither runs the compile tasks nor has to run after them.
	 */
	@Internal
	public abstract ConfigurableFileCollection getModuleClasses();

	/**
	 * The source directories the module's own classes were compiled from, against which a class
	 * older than its source reads as missing.
	 */
	@Internal
	public abstract ConfigurableFileCollection getModuleSourceRoots();

	/** What the sources compile against, which the checks resolve types from. */
	@Classpath
	public abstract ConfigurableFileCollection getProjectClasspath();

	@Internal
	public abstract DirectoryProperty getSource();

	/** {@link #getModuleClasses} for the test sources. */
	@Internal
	public abstract ConfigurableFileCollection getTestModuleClasses();

	/** {@link #getProjectClasspath} for the test sources. */
	@Classpath
	public abstract ConfigurableFileCollection getTestProjectClasspath();

	@Internal
	public abstract DirectoryProperty getTestSource();

	@Inject
	public abstract WorkerExecutor getWorkerExecutor();

	/** Hands the worker this task's inputs, an optional one only when it is set. */
	void populate(@Nonnull CheckstyleFixAction.Params params) {
		params.getBootClasspath().from(getBootClasspath());
		params.getClasspathFile().set(new File(getTemporaryDir(), CLASSPATH_FILE_NAME));
		if (getConfigDirectory().isPresent())
			params.getConfigDirectory().set(getConfigDirectory());
		params.getJavaRelease().set(getJavaRelease().map(JavaReleases::normalize));
		params.getMaxLineLength().set(getMaxLineLength());
		params.getMinSdk().set(getMinSdk());
		params.getModuleClasses().from(getModuleClasses());
		params.getModuleSourceRoots().from(getModuleSourceRoots());
		params.getProjectClasspath().from(getProjectClasspath());
		params.getSource().set(getSource());
		params.getTestModuleClasses().from(getTestModuleClasses());
		params.getTestProjectClasspath().from(getTestProjectClasspath());
		if (getDryRun().isPresent()) {
			params.getDryRun().set(getDryRun());
			params.getDryRunTaskName().set(getDryRunTaskName());
			params.getDryRunTotal().set(getDryRunTotal());
		}
		if (getTestSource().isPresent())
			params.getTestSource().set(getTestSource());
	}
}