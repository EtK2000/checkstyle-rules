package com.etk2000.checkstyle;

import com.puppycrawl.tools.checkstyle.api.AbstractFileSetCheck;
import com.puppycrawl.tools.checkstyle.api.FileText;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Installs the {@link ProjectTypes} the Gradle plugin lists in {@link ProjectClasspathFile its
 * classpath file} before the checks run, and uninstalls them when the run ends. Its
 * {@code file} property is blank outside the plugin (an IDE, the Checkstyle CLI), and the checks
 * then look types up through this plugin's own loader.
 */
public class ProjectClasspath extends AbstractFileSetCheck {
	private boolean installed;
	@Nonnull
	private String file = "";

	@Override
	public void beginProcessing(@Nullable String charset) {
		if (file.isBlank())
			return;

		final var path = Path.of(file);
		if (!Files.isRegularFile(path))
			return;

		try {
			ProjectTypes.install(ProjectClasspathFile.read(path));
		}
		catch (IOException e) {
			throw new UncheckedIOException(e);
		}
		installed = true;
	}

	@Override
	public void destroy() {
		if (installed) {
			installed = false;
			ProjectTypes.uninstall();
		}
		super.destroy();
	}

	@Override
	protected void processFiltered(@Nonnull File file, @Nonnull FileText fileText) {
	}

	public void setFile(@Nonnull String file) {
		this.file = file;
	}
}