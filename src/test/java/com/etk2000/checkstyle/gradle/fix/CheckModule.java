package com.etk2000.checkstyle.gradle.fix;

import com.puppycrawl.tools.checkstyle.api.AuditEvent;

import java.io.File;
import java.nio.file.Files;
import java.util.List;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/**
 * The module a fixture topic drives, run alone: a TreeWalker check keyed by its class, or one of
 * the fix pipeline's regex rules keyed by its module id.
 */
public sealed interface CheckModule permits RegexRule, TreeWalkerCheck {
	/** The name container labels and failure messages show. */
	@CheckReturnValue
	@Nonnull
	String name();

	@Nonnull
	List<AuditEvent> run(@Nonnull File file, @Nonnull String... properties) throws Exception;

	@Nonnull
	default List<AuditEvent> runInline(@Nonnull String content, @Nonnull String... properties) throws Exception {
		final var file = File.createTempFile("checkstyle-module-test", ".java");
		try {
			Files.writeString(file.toPath(), content);
			return run(file, properties);
		}
		finally {
			file.delete();
		}
	}

	@CheckReturnValue
	@Nonnull
	String topic();
}