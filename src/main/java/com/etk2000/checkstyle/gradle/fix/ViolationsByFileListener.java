package com.etk2000.checkstyle.gradle.fix;

import com.puppycrawl.tools.checkstyle.api.AuditEvent;
import com.puppycrawl.tools.checkstyle.api.Filter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/**
 * Variant of {@link ViolationCollectingListener} that groups events by the
 * source file name {@code event.getFileName()}. Used by
 * {@code CheckstyleFixAction.doExecute} where a single Checker run produces
 * violations for many files and each file's events need to be applied
 * independently.
 *
 * <p>Applies the run's Checker-level {@code filters} itself, in place of the
 * Checker, so an event they drop is not lost: it never reaches
 * {@link #getViolationsByFile()}, but its check and line are kept for
 * {@link #dropped}.
 *
 * <p>Overrides {@code addError} completely; the inherited flat list stays
 * empty so callers always read via {@link #getViolationsByFile()}.
 */
class ViolationsByFileListener extends ViolationCollectingListener {
	/** File name, then the check's class name, to the lines it had an event dropped on. */
	@Nonnull
	private final Map<String, Map<String, Set<Integer>>> droppedByFile = new HashMap<>();
	@Nonnull
	private final Map<String, List<AuditEvent>> violationsByFile = new HashMap<>();
	@Nonnull
	private final Filter filters;

	ViolationsByFileListener(@Nonnull Filter filters) {
		this.filters = filters;
	}

	@Override
	public void addError(@Nonnull AuditEvent event) {
		if (filters.accept(event)) {
			violationsByFile.computeIfAbsent(event.getFileName(), k -> new ArrayList<>()).add(event);
			return;
		}
		final var linesBySource = droppedByFile.computeIfAbsent(event.getFileName(), k -> new HashMap<>());
		linesBySource.computeIfAbsent(event.getSourceName(), k -> new HashSet<>()).add(event.getLine());
	}

	/** Whether the filters dropped an event of {@code check} at 1-based {@code line} of {@code fileName}. */
	@CheckReturnValue
	boolean dropped(@Nonnull String fileName, @Nonnull Class<?> check, int line) {
		return droppedByFile.getOrDefault(fileName, Map.of()).getOrDefault(check.getName(), Set.of()).contains(line);
	}

	@CheckReturnValue
	@Nonnull
	public Map<String, List<AuditEvent>> getViolationsByFile() {
		return violationsByFile;
	}
}