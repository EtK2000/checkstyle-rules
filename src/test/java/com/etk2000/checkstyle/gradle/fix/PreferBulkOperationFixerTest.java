package com.etk2000.checkstyle.gradle.fix;

import static com.etk2000.checkstyle.gradle.fix.FixerTestUtil.assertSkipResult;
import static java.util.Objects.requireNonNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class PreferBulkOperationFixerTest {
	private static final String TOPIC = "preferbulkoperation";

	private final CheckstyleFixer fixer = new PreferBulkOperationFixer();

	@Test
	public void testArrayCopyIdentSuffixedRhsRejected() throws Exception {
		assertSkipResult(fixer, TOPIC, "array_copy_ident_suffixed_rhs_rejected", SkipMessages.FIX_UNPARSEABLE);
	}

	@Test
	public void testArrayCopyUnmatchedCloseBracketRejected() throws Exception {
		assertSkipResult(fixer, TOPIC, "array_copy_unmatched_close_bracket_rejected", SkipMessages.FIX_UNPARSEABLE);
	}

	@Test
	public void testArrayFillEmptyValueReturnsNull() throws Exception {
		assertSkipResult(fixer, TOPIC, "array_fill_empty_value_returns_null", SkipMessages.FIX_UNPARSEABLE);
	}

	/**
	 * The positive partner of {@link #testSiblingHomonymsLeaveNothingToRewrite}: a single-type import
	 * names the JDK class outright (JLS 7.5.1), so the fixer handed the file's path still rewrites
	 * every loop beside the sibling homonyms.
	 */
	@Test
	public void testExplicitImportBeatsSiblingHomonym() throws Exception {
		final var resource = "/com/etk2000/checkstyle/inputs/" + TOPIC + "/siblinghomonym/InputExplicitImportBeatsSiblingHomonym.java";
		final var file = Path.of(requireNonNull(PreferBulkOperationFixerTest.class.getResource(resource)).toURI());
		final var lines = Files.readAllLines(file, StandardCharsets.UTF_8);
		final var imports = new ArrayList<Set<String>>();
		FixContext.setFilePath(file.toString());
		try {
			for (var line = 0; line < lines.size(); ++line) {
				final var column = lines.get(line).indexOf("for (");
				if (column < 0)
					continue;
				imports.add(assertInstanceOf(FixResult.class, fixer.fix(lines, line, column), lines.get(line)).importsToAdd());
			}
		}
		finally {
			FixContext.clearFilePath();
		}
		assertEquals(4, imports.size(), "the fixture lost its loops, the assertion would be vacuous");
		assertEquals(
				List.of(Set.of(), Set.of("java.util.Collections"), Set.of(), Set.of("java.util.Arrays")),
				imports,
				"one entry per loop in file order: addAll, addArray, addFrom, fill"
		);
	}

	@Test
	public void testForEachAddAllBracelessMissingCloseParenReturnsNull() throws Exception {
		assertSkipResult(
				fixer,
				TOPIC,
				"for_each_add_all_braceless_missing_close_paren_returns_null",
				SkipMessages.FIX_UNPARSEABLE
		);
	}

	@Test
	public void testForEachAddAllBracelessMissingTargetReturnsNull() throws Exception {
		assertSkipResult(
				fixer, TOPIC, "for_each_add_all_braceless_missing_target_returns_null", SkipMessages.FIX_UNPARSEABLE
		);
	}

	@Test
	public void testForEachLambdaBailsOnEmptyBlockBodyBeforePut() throws Exception {
		assertSkipResult(
				fixer, TOPIC, "for_each_lambda_bails_on_empty_block_body_before_put", SkipMessages.FIX_UNPARSEABLE
		);
	}

	@Test
	public void testForEachLambdaEmptySourceReturnsNull() throws Exception {
		assertSkipResult(fixer, TOPIC, "for_each_lambda_empty_source_returns_null", SkipMessages.FIX_UNPARSEABLE);
	}

	@Test
	public void testForEachLambdaReturnNullMultiLineUnclosed() throws Exception {
		assertSkipResult(fixer, TOPIC, "for_each_lambda_return_null_multi_line_unclosed", SkipMessages.FIX_UNPARSEABLE);
	}

	@Test
	public void testForEachLambdaSourceEndsWithDotReturnsNull() throws Exception {
		assertSkipResult(
				fixer, TOPIC, "for_each_lambda_source_ends_with_dot_returns_null", SkipMessages.FIX_UNPARSEABLE
		);
	}

	@Test
	public void testForEachLambdaSourceStartsWithDotReturnsNull() throws Exception {
		assertSkipResult(
				fixer, TOPIC, "for_each_lambda_source_starts_with_dot_returns_null", SkipMessages.FIX_UNPARSEABLE
		);
	}

	@Test
	public void testForEachMethodRefEmptyTargetReturnsNull() throws Exception {
		assertSkipResult(fixer, TOPIC, "for_each_method_ref_empty_target_returns_null", SkipMessages.FIX_UNPARSEABLE);
	}

	@Test
	public void testForEachMethodRefNoCloseParenReturnsNull() throws Exception {
		assertSkipResult(fixer, TOPIC, "for_each_method_ref_no_close_paren_returns_null", SkipMessages.FIX_UNPARSEABLE);
	}

	@Test
	public void testGuardBracedUnclosed() throws Exception {
		assertSkipResult(fixer, TOPIC, "guard_braced_unclosed", SkipMessages.FIX_UNPARSEABLE);
	}

	@Test
	public void testGuardBracelessNoSemicolon() throws Exception {
		assertSkipResult(fixer, TOPIC, "guard_braceless_no_semicolon", SkipMessages.FIX_UNPARSEABLE);
	}

	@Test
	public void testIndexedAddAllMissingTargetReturnsNull() throws Exception {
		assertSkipResult(fixer, TOPIC, "indexed_add_all_missing_target_returns_null", SkipMessages.FIX_UNPARSEABLE);
	}

	@Test
	public void testPutAllEntrySetMissingTargetReturnsNull() throws Exception {
		assertSkipResult(fixer, TOPIC, "put_all_entry_set_missing_target_returns_null", SkipMessages.FIX_UNPARSEABLE);
	}

	/**
	 * The sibling {@code ArrayList.java}, {@code Arrays.java}, {@code Collections.java} and
	 * {@code System.java} take those names beside the file, so the fixer, handed the file's path as
	 * the pipeline hands it, finds no loop to rewrite. Without a path it rewrites each one.
	 */
	@Test
	public void testSiblingHomonymsLeaveNothingToRewrite() throws Exception {
		final var resource = "/com/etk2000/checkstyle/inputs/" + TOPIC + "/siblinghomonym/cases.clean.java";
		final var file = Path.of(requireNonNull(PreferBulkOperationFixerTest.class.getResource(resource)).toURI());
		final var lines = Files.readAllLines(file, StandardCharsets.UTF_8);
		for (var line = 0; line < lines.size(); ++line) {
			final var column = lines.get(line).indexOf("for (");
			if (column < 0)
				continue;
			assertInstanceOf(FixResult.class, fixer.fix(lines, line, column), lines.get(line));
			FixContext.setFilePath(file.toString());
			try {
				assertEquals(new SkipResult(SkipMessages.FIX_NO_TARGET), fixer.fix(lines, line, column), lines.get(line));
			}
			finally {
				FixContext.clearFilePath();
			}
		}
	}
}