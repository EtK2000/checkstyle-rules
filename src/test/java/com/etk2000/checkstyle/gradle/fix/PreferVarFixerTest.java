package com.etk2000.checkstyle.gradle.fix;

import static com.etk2000.checkstyle.gradle.fix.FixerTestUtil.assertSimpleFix;
import static com.etk2000.checkstyle.gradle.fix.FixerTestUtil.assertSkipResult;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.etk2000.checkstyle.BaseCheckTest;
import com.etk2000.checkstyle.PreferVarCheck;
import com.etk2000.checkstyle.TestResources;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.annotation.Nonnull;

public class PreferVarFixerTest {
	private static final String TOPIC = "prefervar";

	/**
	 * One production pass of the fixer over the slice {@code caseName}, which must yield its {@code .out}
	 * with {@code skips} refused. For a slice holding a fix and a skip together, which the slice
	 * harness cannot check, since its multi-violation sweep requires every error to be fixed.
	 */
	private static void assertOnePass(@Nonnull String caseName, @Nonnull List<String> skips) throws Exception {
		final var slice = TestResources.loadCaseSlice(TOPIC, caseName);
		final var input = FullPipelineRunner.stripViolationComments(String.join("\n", slice.inputLines()));
		final var events = BaseCheckTest.runCheckInline(PreferVarCheck.class, input);
		final var lines = new ArrayList<>(List.of(input.split("\n", -1)));
		final var result = CheckstyleFixAction.applyFixes(lines, new ArrayList<>(events), CheckstyleFixAction.FIXERS, CheckstyleFixAction.MODULE_ID_FIXERS);
		assertEquals(slice.fixedLines(), lines);
		assertEquals(Map.of("PreferVarCheck", skips), result.skippedReasons());
	}

	private final CheckstyleFixer fixer = new PreferVarFixer();

	@Test
	public void testArrayInitBeforeReportedDeclaration() throws Exception {
		assertSimpleFix(fixer, TOPIC, "array_init_before_reported_declaration");
	}

	@Test
	public void testAtPrefixedOpenParenDoesNotJoin() throws Exception {
		// can't migrate: unparseable Java fragment (unclosed `@Foo(` annotation on prev line)
		assertSimpleFix(fixer, TOPIC, "at_prefixed_open_paren_does_not_join");
	}

	@Test
	public void testChainReceiverDiamondWithoutAnAst() throws Exception {
		assertSkipResult(fixer, TOPIC, "chain_receiver_diamond_without_an_ast", SkipMessages.PREFER_VAR_SKIP_UNREACHABLE_DIAMOND);
	}

	@Test
	public void testColumnAtExactEnd() throws Exception {
		assertSkipResult(fixer, TOPIC, "column_at_exact_end", SkipMessages.PREFER_VAR_SKIP_STALE_COLUMN);
	}

	@Test
	public void testColumnAtNonIdentifier() throws Exception {
		assertSkipResult(fixer, TOPIC, "column_at_non_identifier", SkipMessages.PREFER_VAR_SKIP_UNRECOGNIZED);
	}

	@Test
	public void testColumnMidIdentifier() throws Exception {
		assertSkipResult(fixer, TOPIC, "column_mid_identifier", SkipMessages.PREFER_VAR_SKIP_UNRECOGNIZED);
	}

	@Test
	public void testDeclarationTypeInsideStringLiteral() throws Exception {
		assertSkipResult(fixer, TOPIC, "declaration_type_inside_string_literal", SkipMessages.PREFER_VAR_SKIP_UNRECOGNIZED);
	}

	@Test
	public void testDiamondNoNewKeyword() throws Exception {
		assertSkipResult(fixer, TOPIC, "diamond_no_new_keyword", SkipMessages.PREFER_VAR_ALREADY_VAR);
	}

	@Test
	public void testDiamondUnbalancedAngleBrackets() throws Exception {
		assertSkipResult(fixer, TOPIC, "diamond_unbalanced_angle_brackets", SkipMessages.PREFER_VAR_ALREADY_VAR);
	}

	@Test
	public void testDottedExpressionIsNotADeclaration() throws Exception {
		assertSkipResult(fixer, TOPIC, "dotted_expression_is_not_a_declaration", SkipMessages.PREFER_VAR_SKIP_UNRECOGNIZED);
	}

	@Test
	public void testDoubleEqualsAfterName() throws Exception {
		assertSkipResult(fixer, TOPIC, "double_equals_after_name", SkipMessages.PREFER_VAR_SKIP_UNRECOGNIZED);
	}

	@Test
	public void testEqualsAtLineEnd() throws Exception {
		// can't migrate: unparseable Java fragment (incomplete `int[] a =`)
		assertSimpleFix(fixer, TOPIC, "equals_at_line_end");
	}

	@Test
	public void testEqualsOnlyDoubleEquals() throws Exception {
		assertSkipResult(fixer, TOPIC, "equals_only_double_equals", SkipMessages.PREFER_VAR_ALREADY_VAR);
	}

	@Test
	public void testMultiVarTextFallback() throws Exception {
		assertSkipResult(fixer, TOPIC, "multi_var_text_fallback", SkipMessages.PREFER_VAR_SKIP_UNRECOGNIZED);
	}

	@Test
	public void testTryResourceInsideAWrappedExplicitArrayInitializerConverts() throws Exception {
		assertOnePass(
				"try_resource_inside_a_wrapped_explicit_array_initializer_converts",
				List.of(SkipMessages.PREFER_VAR_SKIP_SPLIT_ARRAY_INITIALIZER)
		);
	}

	/**
	 * The pipeline hands a fixer errors only, so the warning is driven here directly, the way a quick fix
	 * offered on it would be.
	 */
	@Test
	public void testTypeArgumentsWarningSkips() throws Exception {
		final var input = FixerTestUtil.strippedSlice(TOPIC, "generic_return_on_an_enclosing_type_qualified_call_warns");
		final var events = BaseCheckTest.runCheckInline(PreferVarCheck.class, String.join("\n", input)).stream()
				.filter(event -> PreferVarCheck.MSG_TYPE_ARGS.equals(event.getViolation().getKey()))
				.toList();
		assertEquals(1, events.size());
		final var event = events.getFirst();
		final var lineIndex = event.getLine() - 1;
		FixContext.setBufferVersion(0);
		FixContext.setViolation(event.getViolation());
		try {
			assertEquals(
					new SkipResult(SkipMessages.PREFER_VAR_SKIP_TYPE_ARGS),
					fixer.fix(new ArrayList<>(input), lineIndex, CheckstyleFixAction.eventCharIndex(input.get(lineIndex), event))
			);
		}
		finally {
			FixContext.clearBufferVersion();
			FixContext.clearViolation();
		}
	}

	@Test
	public void testUnterminatedGenericDeclaration() throws Exception {
		assertSkipResult(fixer, TOPIC, "unterminated_generic_declaration", SkipMessages.PREFER_VAR_SKIP_UNREACHABLE_DIAMOND);
	}

	@Test
	public void testVarDeclarationAfterReportedDeclaration() throws Exception {
		assertSimpleFix(fixer, TOPIC, "var_declaration_after_reported_declaration");
	}
}