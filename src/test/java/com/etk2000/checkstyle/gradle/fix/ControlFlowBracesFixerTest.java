package com.etk2000.checkstyle.gradle.fix;

import static com.etk2000.checkstyle.gradle.fix.FixerTestUtil.assertSkipResult;

import org.junit.jupiter.api.Test;

public class ControlFlowBracesFixerTest {
	private static final String TOPIC = "controlflowbraces";

	private final CheckstyleFixer fixer = new ControlFlowBracesFixer();

	@Test
	public void testCuddledElseUnparseableBufferRefused() throws Exception {
		assertSkipResult(fixer, TOPIC, "cuddled_else_unparseable_buffer_refused", SkipMessages.CONTROL_FLOW_SKIP_NO_BODY);
	}

	@Test
	public void testElseIfSplitUnparseableBufferRefused() throws Exception {
		assertSkipResult(fixer, TOPIC, "else_if_split_unparseable_buffer_refused", SkipMessages.CONTROL_FLOW_SKIP_NO_BODY);
	}

	/** An {@code else} that is already {@code else if}: what a merged split's sibling event finds. */
	@Test
	public void testElseIfStalePositionRefused() throws Exception {
		assertSkipResult(fixer, TOPIC, "else_if_stale_position_refused", SkipMessages.CONTROL_FLOW_SKIP_STALE_POSITION);
	}

	@Test
	public void testForKeywordUnparseableBufferRefused() throws Exception {
		assertSkipResult(fixer, TOPIC, "for_keyword_unparseable_buffer_refused", SkipMessages.CONTROL_FLOW_SKIP_NO_BODY);
	}

	@Test
	public void testKeywordPrefixedIdentifiersRefused() throws Exception {
		assertSkipResult(fixer, TOPIC, "keyword_prefixed_identifiers_refused", SkipMessages.CONTROL_FLOW_SKIP_NO_KEYWORD);
	}

	@Test
	public void testNoControlFlowKeywordRefused() throws Exception {
		assertSkipResult(fixer, TOPIC, "no_control_flow_keyword_refused", SkipMessages.CONTROL_FLOW_SKIP_NO_KEYWORD);
	}

	@Test
	public void testNonDoWhileStalePositionRefused() throws Exception {
		assertSkipResult(fixer, TOPIC, "non_do_while_stale_position_refused", SkipMessages.CONTROL_FLOW_SKIP_STALE_POSITION);
	}

	@Test
	public void testNonDoWhileUnparseableBufferRefused() throws Exception {
		assertSkipResult(fixer, TOPIC, "non_do_while_unparseable_buffer_refused", SkipMessages.CONTROL_FLOW_SKIP_NO_BODY);
	}

	@Test
	public void testUnparseableBufferRefused() throws Exception {
		assertSkipResult(fixer, TOPIC, "unparseable_buffer_refused", SkipMessages.CONTROL_FLOW_SKIP_NO_TIER);
	}

	@Test
	public void testWhileKeywordUnparseableBufferRefused() throws Exception {
		assertSkipResult(fixer, TOPIC, "while_keyword_unparseable_buffer_refused", SkipMessages.CONTROL_FLOW_SKIP_NO_BODY);
	}
}