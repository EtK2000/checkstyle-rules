package com.etk2000.checkstyle.gradle.fix;

import com.etk2000.checkstyle.CheckerCache;
import com.puppycrawl.tools.checkstyle.Checker;
import com.puppycrawl.tools.checkstyle.DefaultConfiguration;
import com.puppycrawl.tools.checkstyle.api.AuditEvent;
import com.puppycrawl.tools.checkstyle.api.CheckstyleException;

import java.io.File;
import java.util.Arrays;
import java.util.List;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/**
 * A regex rule of the fix pipeline, keyed by its module id. It runs as the pipeline configures it
 * (format, message, and the Checker's charset and tab width), so the messages and columns a slice
 * asserts are the ones the fix task reports.
 */
public record RegexRule(@Nonnull String id, @Nonnull String topic) implements CheckModule {
	private static final String ID = "id";

	@CheckReturnValue
	@Nonnull
	DefaultConfiguration checkerConfig() throws CheckstyleException {
		final var checker = CheckstyleFixAction.createCheckerConfig(String.valueOf(Integer.MAX_VALUE));
		var found = false;
		for (var child : checker.getChildren()) {
			if (List.of(child.getPropertyNames()).contains(ID) && id.equals(child.getProperty(ID)))
				found = true;
			else
				checker.removeChild(child);
		}
		if (!found)
			throw new IllegalStateException("The fix pipeline configures no regex rule with id '" + id + "'");
		return checker;
	}

	@CheckReturnValue
	@Nonnull
	@Override
	public String name() {
		return id;
	}

	@Nonnull
	@Override
	public List<AuditEvent> run(@Nonnull File file, @Nonnull String... properties) throws Exception {
		if (properties.length > 0) {
			throw new IllegalArgumentException(
					"Regex rule '" + id + "' takes no properties, got " + Arrays.toString(properties)
			);
		}
		return CheckerCache.process(checkerConfig(), Checker.class.getClassLoader(), file);
	}
}