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
 * Enters the {@link ProjectTypes} the Gradle plugin lists in {@link ProjectClasspathFile its
 * classpath file} before the checks run, and closes that scope when the run ends, handing back
 * whatever the thread had entered before. Its {@code file} property is blank outside the plugin (an
 * IDE, the Checkstyle CLI), and the checks then look types up through this plugin's own loader.
 */
public class ProjectClasspath extends AbstractFileSetCheck {
	@Nullable
	private ProjectTypesScope scope;
	@Nonnull
	private String file = "";

	@Override
	public void beginProcessing(@Nullable String charset) {
		// a Checker.process that threw skipped destroy, so the scope it entered is still open
		closeScope();
		if (file.isBlank())
			return;

		final var path = Path.of(file);
		if (!Files.isRegularFile(path))
			return;

		try {
			scope = ProjectTypes.enter(ProjectClasspathFile.read(path));
		}
		catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	private void closeScope() {
		if (scope != null) {
			scope.close();
			scope = null;
		}
	}

	@Override
	public void destroy() {
		closeScope();
		super.destroy();
	}

	@Override
	protected void processFiltered(@Nonnull File file, @Nonnull FileText fileText) {
	}

	public void setFile(@Nonnull String file) {
		this.file = file;
	}
}