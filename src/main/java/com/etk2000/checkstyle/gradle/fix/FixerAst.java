package com.etk2000.checkstyle.gradle.fix;

import com.etk2000.checkstyle.JavaLineScanner;
import com.etk2000.checkstyle.JavaLineScanner.LexerState;
import com.etk2000.checkstyle.LineText;
import com.etk2000.checkstyle.ast.AstQuery;
import com.puppycrawl.tools.checkstyle.api.CheckstyleException;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import java.util.List;
import java.util.Set;
import java.util.function.Function;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Shared AST entry point for the fixers. A fixer may parse a candidate it builds to
 * test a rewrite, or a file that never parsed, so a parse failure is an ordinary
 * state rather than an error: every caller needs the same
 * firewall, degrading to "no AST" and its text fallback instead of aborting the
 * fix pass. Reuse this rather than re-deriving the catch list, which has to cover
 * {@code StackOverflowError} and {@code AssertionError} from the parser as well as
 * the declared exception.
 *
 * <p>That firewall covers the parse alone. A classifier handed the parsed root is the
 * caller's own code, and a throw from it is a bug rather than a state, so no arm of
 * {@link #withAst}, {@link #withAstUncached}, {@link #locate} or
 * {@link #holdsOrFails} swallows it: it travels out, the checked one wrapped in an
 * {@code IllegalStateException} naming the file. {@code applyFixes} is the one driver with the
 * matching arm, reporting {@link SkipMessages#FIX_ERROR} and moving to the next
 * violation; another driver must supply its own, and must call {@link #clearCache} in
 * a {@code finally} or leave a whole AST pinned to its thread.
 */
final class FixerAst {
	/**
	 * A computation over a parsed buffer that may fail the way checkstyle's own
	 * AST readers can.
	 */
	@FunctionalInterface
	interface AstFunction<T> {
		@Nullable
		T apply(@Nonnull DetailAST root) throws CheckstyleException;
	}

	/**
	 * A check's positional classifier: whatever it recognizes at {@code (line, column)}, or null
	 * when nothing it recognizes sits there. {@code line} is a 0-based line index and {@code column}
	 * a 0-based code-point column, the pair {@code AstQuery.findNodeAt} takes and every locator in
	 * the repo is written against.
	 */
	@FunctionalInterface
	interface Locator<T> {
		@Nullable
		T locate(@Nonnull DetailAST root, int line, int column) throws CheckstyleException;
	}

	/**
	 * A parser that may fail the way checkstyle's does. Exists so the firewall's
	 * error arms can be driven in a test without a buffer that provokes each one
	 * from the real parser.
	 */
	@FunctionalInterface
	interface ThrowingParser {
		@Nonnull
		DetailAST parse(@Nonnull List<String> lines) throws CheckstyleException;
	}

	/**
	 * The classes {@code List.of} and {@code List.copyOf} return, whose contents cannot change under
	 * the same reference. Collected through {@code Set.copyOf} because a JDK may share one class
	 * between sizes.
	 */
	private static final Set<Class<?>> UNMODIFIABLE_LISTS =
			Set.copyOf(List.of(List.of().getClass(), List.of("").getClass(), List.of("", "", "").getClass()));
	/**
	 * The buffer the cached root was parsed from, held as an immutable copy so a
	 * later in-place edit to the caller's list cannot make it silently match.
	 */
	private static final ThreadLocal<List<String>> CACHED_LINES = new ThreadLocal<>();
	private static final ThreadLocal<List<String>> CACHED_MASK = new ThreadLocal<>();
	private static final ThreadLocal<List<String>> CACHED_MASK_LINES = new ThreadLocal<>();
	// the caller's own list the mask was taken from, trusted without comparing lines when unmodifiable
	private static final ThreadLocal<List<String>> CACHED_MASK_SOURCE = new ThreadLocal<>();
	// the buffer version the mask's source list was at, which settles a modifiable one inside applyFixes
	private static final ThreadLocal<Integer> CACHED_MASK_VERSION = new ThreadLocal<>();
	private static final ThreadLocal<ThrowingParser> CACHED_PARSER = new ThreadLocal<>();
	private static final ThreadLocal<DetailAST> CACHED_ROOT = new ThreadLocal<>();
	// the caller's own list the cached root was parsed from, and its buffer version then
	private static final ThreadLocal<List<String>> CACHED_SOURCE = new ThreadLocal<>();
	// the lexer state each line of the masked buffer begins in, plus the state after the last
	private static final ThreadLocal<LexerState[]> CACHED_STATES = new ThreadLocal<>();
	private static final ThreadLocal<Integer> CACHED_VERSION = new ThreadLocal<>();
	private static final ThreadLocal<List<String>> JUDGED_SOURCE = new ThreadLocal<>();
	private static final ThreadLocal<Boolean> JUDGED_SOURCE_PARSES = new ThreadLocal<>();

	// held as a constant rather than a fresh method reference per call so the cache
	// can compare parser identity without missing on every production lookup
	static final ThrowingParser DEFAULT_PARSER = PreferStaticImportConstantFixer::parseLinesToAst;

	/**
	 * Drops this thread's cached parse. The cache only has to outlive one file's
	 * fix loop; a Gradle worker thread is pooled for the daemon's lifetime, so a
	 * root left behind pins a whole AST and, through it, this class's loader.
	 */
	static void clearCache() {
		AstQuery.clearPositionIndex();
		CACHED_LINES.remove();
		CACHED_MASK.remove();
		CACHED_MASK_LINES.remove();
		CACHED_MASK_SOURCE.remove();
		CACHED_MASK_VERSION.remove();
		CACHED_PARSER.remove();
		CACHED_ROOT.remove();
		CACHED_SOURCE.remove();
		CACHED_STATES.remove();
		CACHED_VERSION.remove();
		JUDGED_SOURCE.remove();
		JUDGED_SOURCE_PARSES.remove();
	}

	/**
	 * The lexer state line {@code index} of {@code lines} begins in, as
	 * {@code SpanReformat.lexerStateAt} folds it and total in {@code index} the same way, served from
	 * the cache {@link #maskAll} fills: folding from the top of the buffer for every line asked about
	 * makes a pass cost O(violations x file size).
	 */
	@CheckReturnValue
	@Nonnull
	static LexerState entryState(@Nonnull List<String> lines, int index) {
		refreshMask(lines);
		final var states = CACHED_STATES.get();
		return states[Math.clamp(index, 0, states.length - 1)];
	}

	/**
	 * {@code root}, unless it is a failed parse of the live buffer after a fix landed in it though
	 * the buffer parsed before the pass. Every fix must leave the file parseable, so an earlier fix
	 * broke it and the run fails. A candidate a fixer builds to test a rewrite, and a buffer that
	 * never parsed, still answer null.
	 */
	@CheckReturnValue
	@Nullable
	private static DetailAST failIfFixBrokeParse(
			@Nonnull List<String> lines,
			@Nonnull ThrowingParser parser,
			@Nullable DetailAST root
	) {
		if (root != null || parser != DEFAULT_PARSER)
			return root;
		final var source = FixContext.liveSourceOf(lines);
		final var version = FixContext.getBufferVersion();
		if (source == null || version == null || version == 0 || !sourceParses(source))
			return null;
		final var path = FixContext.getFilePath();
		final var named = path == null ? CheckstyleFixAction.UNNAMED_FILE : path;
		throw new FixBrokeParseError("The buffer stopped parsing after " + version + " fixes in " + named);
	}

	/**
	 * Whether an empty statement's {@code ;} is written in {@code [from, to)} of line {@code lineIndex}.
	 * A comment moved onto that line would mark it as deliberate. {@code node} is any node of the
	 * tree {@code lines} parses to.
	 */
	@CheckReturnValue
	static boolean holdsEmptyStatement(
			@Nonnull List<String> lines, @Nonnull DetailAST node, int lineIndex, int from, int to
	) {
		final var line = lines.get(lineIndex);
		final var masked = maskAll(lines).get(lineIndex);
		for (var i = masked.indexOf(';', from); i >= 0 && i < to; i = masked.indexOf(';', i + 1)) {
			final var column = LineText.columnOfCharIndex(line, i);
			if (AstQuery.findNodeAt(node, lineIndex, column, at -> at.getType() == TokenTypes.EMPTY_STAT) != null)
				return true;
		}
		return false;
	}

	/**
	 * Whether {@code guard} holds over the parsed buffer, or cannot tell: false only when it answers
	 * false, true when it answers true or answers null, and when the buffer does not parse, without
	 * asking it. For a guard that stops a fix whose premise may be gone, where a classifier that
	 * answered nothing, or a buffer it cannot read, is no evidence the premise still holds
	 * ({@link #withAst} reads both as null): the fix is skipped.
	 *
	 * <p>A guard that throws is a bug rather than an answer, so the throw travels out of here the
	 * way {@link #withAst} lets it travel, and {@code applyFixes} reports
	 * {@link SkipMessages#FIX_ERROR} and moves on, which skips the fix too.
	 */
	@CheckReturnValue
	static boolean holdsOrFails(@Nonnull List<String> lines, @Nonnull AstFunction<Boolean> guard) {
		return parseOrNull(lines) == null || !Boolean.FALSE.equals(withAst(lines, guard));
	}

	/**
	 * True when {@code lines} is the buffer the cached root was parsed from: the same list at the
	 * same {@linkplain FixContext#getBufferVersion buffer version} inside {@code applyFixes}, which
	 * edits only through applied fixes, else equal line for line. Comparing every line on every
	 * event would make a pass over a file with many refused violations cost O(violations x lines).
	 */
	@CheckReturnValue
	private static boolean isCachedBuffer(@Nonnull List<String> lines) {
		final var version = FixContext.getBufferVersion();
		if (version != null && CACHED_SOURCE.get() == lines && version.equals(CACHED_VERSION.get()))
			return true;
		final var cachedLines = CACHED_LINES.get();
		if (cachedLines == null || !cachedLines.equals(lines))
			return false;
		CACHED_SOURCE.set(lines);
		CACHED_VERSION.set(version);
		return true;
	}

	/**
	 * True when {@code lines} is the buffer the cached mask was taken from: the same unmodifiable
	 * list, the same list at the same {@linkplain FixContext#getBufferVersion buffer version} inside
	 * {@code applyFixes} (as {@link #isCachedBuffer} settles it), else equal line for line. Comparing
	 * every line on every call is what the cache exists to avoid.
	 */
	@CheckReturnValue
	private static boolean isMaskedBuffer(@Nonnull List<String> lines) {
		final var cachedLines = CACHED_MASK_LINES.get();
		if (cachedLines == null)
			return false;

		final var version = FixContext.getBufferVersion();
		if (CACHED_MASK_SOURCE.get() == lines
				&& (UNMODIFIABLE_LISTS.contains(lines.getClass())
						|| version != null && version.equals(CACHED_MASK_VERSION.get())))
			return true;
		if (!cachedLines.equals(lines))
			return false;
		CACHED_MASK_SOURCE.set(lines);
		CACHED_MASK_VERSION.set(version);
		return true;
	}

	/**
	 * What {@code locator} recognizes at the violation's position, or null when the position names
	 * no line of {@code lines}, the buffer does not parse, or the locator recognizes nothing there.
	 *
	 * <p>The prologue every fixer dispatching on a check's locator shares. {@code charColumn} arrives
	 * as an index into the line's chars while an AST position counts code points, so the conversion
	 * happens here, exactly once, and the line is handed on 0-based so every locator agrees on the
	 * base. The {@code lineIndex} test comes first because {@code lines.get} would throw ahead of
	 * either.
	 *
	 * <p>A negative column is refused rather than converted, because
	 * {@link LineText#columnOfCharIndex} clamps it to the start of the line and the locator would
	 * then be asked about whatever sits at column 0. That is not a refusal, it is a fix applied to
	 * the wrong construct.
	 */
	@CheckReturnValue
	@Nullable
	static <T> T locate(@Nonnull List<String> lines, int lineIndex, int charColumn, @Nonnull Locator<T> locator) {
		if (lineIndex < 0 || lineIndex >= lines.size() || charColumn < 0)
			return null;
		final var column = LineText.columnOfCharIndex(lines.get(lineIndex), charColumn);
		return withAst(lines, root -> locator.locate(root, lineIndex, column));
	}

	/**
	 * {@link JavaLineScanner#maskAll} over {@code lines}, served from a cache when the buffer is
	 * unchanged. Cached for the same reason {@link #parseOrNull} caches its AST: the pipeline calls a
	 * fixer once per violation, so re-masking the whole file each time makes a pass cost
	 * O(violations x file size). Keyed on buffer equality rather than an invalidation call, so a
	 * stale mask cannot outlive an edit. The result is immutable: masked lines are read-only to every
	 * caller, and sharing one instance is what makes the cache worth having.
	 */
	@CheckReturnValue
	@Nonnull
	static List<String> maskAll(@Nonnull List<String> lines) {
		refreshMask(lines);
		return CACHED_MASK.get();
	}

	/**
	 * Why {@link #locate} answered null at this position, as a reason a fixer can return. Asked
	 * only after {@code locate} came back null, and the two cannot disagree because this tests
	 * {@code locate}'s own causes in {@code locate}'s own order.
	 *
	 * <p>A column past the end of its line is not one of those causes, and a fixer reaching here
	 * with one gets {@link SkipMessages#FIX_NO_TARGET} rather than a bounds reason. A check logs a
	 * column to say which violation this is, and a locator matches it against positions it
	 * re-derives from the tree instead of reading the character there, so a column the line is too
	 * short to hold still names a target: {@code AnnotationOwnLineCheck} logs its blank-line
	 * layouts at column 0 of a blank line and at the annotation's own column on a shorter last
	 * line. A fixer that indexes its line with the column guards that itself and answers
	 * {@link SkipMessages#FIX_POSITION_BOUNDS}, so the two kinds answer differently for the same
	 * input because the column means different things to them.
	 *
	 * <p>Throws {@link FixBrokeParseError} rather than answering, for the reason
	 * {@link #parseOrNull} does: an earlier fix in this pass broke the live buffer, which is a
	 * fixer bug to report rather than a position to refuse.
	 */
	@CheckReturnValue
	@Nonnull
	static SkipResult noTarget(@Nonnull List<String> lines, int lineIndex, int charColumn) {
		if (lineIndex < 0 || lineIndex >= lines.size())
			return new SkipResult(SkipMessages.FIX_BOUNDS);
		if (charColumn < 0)
			return new SkipResult(SkipMessages.FIX_POSITION_BOUNDS);
		return new SkipResult(parseOrNull(lines) == null
				? SkipMessages.FIX_UNPARSEABLE
				: SkipMessages.FIX_NO_TARGET
		);
	}

	/**
	 * The parsed buffer, or {@code null} when it does not parse. Callers that
	 * locate a node by the reported position must also handle a non-null root that
	 * no longer has their node there, since the position predates any sibling
	 * fix applied to the same line.
	 *
	 * <p>Repeats against an unchanged buffer are served from a cache, because the
	 * pipeline calls a fixer once per violation and re-parsing a whole compilation
	 * unit each time makes a fix pass cost O(violations x file size). The cache is
	 * keyed on buffer equality rather than an invalidation call so a stale AST
	 * cannot outlive an edit, and it is thread-confined to match {@link FixContext}.
	 * Inside the pipeline the buffer version settles it without comparing lines
	 * ({@link #isCachedBuffer}).
	 *
	 * <p>Throws {@link FixBrokeParseError} instead of answering null when an earlier fix in the
	 * pass broke the live buffer ({@link #failIfFixBrokeParse}).
	 */
	@CheckReturnValue
	@Nullable
	static DetailAST parseOrNull(@Nonnull List<String> lines) {
		return parseOrNull(lines, DEFAULT_PARSER);
	}

	@CheckReturnValue
	@Nullable
	static DetailAST parseOrNull(@Nonnull List<String> lines, @Nonnull ThrowingParser parser) {
		// the parser is part of the key: keyed on the buffer alone, an injected parser
		// would be served an AST it never produced, and its result would then be handed
		// back to the production path for the same buffer
		if (CACHED_PARSER.get() == parser && isCachedBuffer(lines))
			return failIfFixBrokeParse(lines, parser, CACHED_ROOT.get());

		final var root = parseUncached(lines, parser);
		// a failed parse is cached too: the pipeline retries every violation in the
		// file, and re-failing costs as much as succeeding
		CACHED_LINES.set(List.copyOf(lines));
		CACHED_PARSER.set(parser);
		CACHED_ROOT.set(root);
		CACHED_SOURCE.set(lines);
		CACHED_VERSION.set(FixContext.getBufferVersion());
		// every locator on the cached root asks AstQuery.findNodeAt, and walking the whole tree per
		// event makes a pass cost O(violations x nodes)
		if (root == null)
			AstQuery.clearPositionIndex();
		else
			AstQuery.indexPositions(root);
		return failIfFixBrokeParse(lines, parser, root);
	}

	@CheckReturnValue
	@Nullable
	private static DetailAST parseUncached(@Nonnull List<String> lines, @Nonnull ThrowingParser parser) {
		try {
			return parser.parse(lines);
		}
		catch (CheckstyleException | RuntimeException | StackOverflowError | AssertionError ignored) {
			return null;
		}
	}

	private static void refreshMask(@Nonnull List<String> lines) {
		if (isMaskedBuffer(lines))
			return;
		final var states = new LexerState[lines.size() + 1];
		states[0] = LexerState.NONE;
		for (var i = 0; i < lines.size(); ++i)
			states[i + 1] = JavaLineScanner.stateAfter(lines.get(i), states[i]);
		CACHED_MASK.set(List.copyOf(JavaLineScanner.maskAll(lines)));
		CACHED_MASK_LINES.set(List.copyOf(lines));
		CACHED_MASK_SOURCE.set(lines);
		CACHED_MASK_VERSION.set(FixContext.getBufferVersion());
		CACHED_STATES.set(states);
	}

	@CheckReturnValue
	private static boolean sourceParses(@Nonnull List<String> source) {
		if (JUDGED_SOURCE.get() != source) {
			// judged before either is set, so an error out of the parse cannot leave a source without a verdict
			final var parses = parseUncached(source, DEFAULT_PARSER) != null;
			JUDGED_SOURCE.set(source);
			JUDGED_SOURCE_PARSES.set(parses);
		}
		return JUDGED_SOURCE_PARSES.get();
	}

	/**
	 * The result of {@code action} over the parsed buffer, or {@code null} when the
	 * buffer does not parse.
	 *
	 * <p>A throw from {@code action} is not a null. A buffer that does not parse is an ordinary
	 * state a caller reports as a refusal, while a classifier that throws is a bug, and answering
	 * null for both made the bug indistinguishable from the commonest ordinary refusal ("no node at
	 * that position"). The throw travels to {@code applyFixes}, which reports it as
	 * {@link SkipMessages#FIX_ERROR} and moves to the next violation, so one broken classifier
	 * still does not abandon the file.
	 */
	@CheckReturnValue
	@Nullable
	static <T> T withAst(@Nonnull List<String> lines, @Nonnull AstFunction<T> action) {
		return withParse(lines, action, FixerAst::parseOrNull);
	}

	/**
	 * {@link #withAst} over a fresh parse that leaves the cache alone, for a synthetic buffer a
	 * fixer builds to probe a rewrite: caching it would evict the live buffer's parse, and the next
	 * violation would pay for the whole file again. The live buffer itself still goes through
	 * {@link #withAst}, which keeps it cached and checked for a fix that broke it.
	 */
	@CheckReturnValue
	@Nullable
	static <T> T withAstUncached(@Nonnull List<String> lines, @Nonnull AstFunction<T> action) {
		return FixContext.liveSourceOf(lines) != null
				? withAst(lines, action)
				: withParse(lines, action, synthetic -> parseUncached(synthetic, DEFAULT_PARSER));
	}

	@CheckReturnValue
	@Nullable
	private static <T> T withParse(
			@Nonnull List<String> lines,
			@Nonnull AstFunction<T> action,
			@Nonnull Function<List<String>, DetailAST> parse
	) {
		try {
			final var root = parse.apply(lines);
			return root == null ? null : action.apply(root);
		}
		// only the checked exception needs wrapping; the rest already reach the pipeline's own arm,
		// which reports FIX_ERROR and moves to the next violation
		catch (CheckstyleException e) {
			throw new IllegalStateException("AST classifier failed for " + FixContext.getFilePath(), e);
		}
	}

	private FixerAst() {
	}
}