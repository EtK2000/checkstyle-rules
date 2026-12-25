package com.etk2000.checkstyle.gradle.fix;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import com.etk2000.checkstyle.BaseCheckTest;
import com.etk2000.checkstyle.PreferCollectionInterfaceCheck;
import com.etk2000.checkstyle.TestResources;
import com.puppycrawl.tools.checkstyle.api.AuditEvent;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

class PreferCollectionInterfaceFixerTest {
	private static final PreferCollectionInterfaceFixer FIXER = new PreferCollectionInterfaceFixer();
	private static final String TOPIC = "prefercollectioninterface";

	/**
	 * {@code assertCaseSkip} only ever drives {@code violations.getFirst()}, which on a record pair
	 * is the component half, so the accessor half's deferral has to be driven by hand.
	 */
	@Test
	public void testRecordPairAccessorHalfDefers() throws Exception {
		final var slice = TestResources.loadCaseSlice(
				TOPIC, "record_accessor_with_a_split_qualifier_rewrites_with_its_component"
		);
		final var source = FullPipelineRunner.stripViolationComments(String.join("\n", slice.inputLines()));
		final var violations = BaseCheckTest.runCheckInline(PreferCollectionInterfaceCheck.class, source);
		assertEquals(2, violations.size());
		final var accessor = violations.stream().max(Comparator.comparingInt(AuditEvent::getLine)).orElseThrow();
		final var lines = new ArrayList<>(List.of(source.split("\n", -1)));
		final var lineIndex = accessor.getLine() - 1;
		final var column = CheckstyleFixAction.eventCharIndex(lines.get(lineIndex), accessor);
		final var result = assertInstanceOf(SkipResult.class, FIXER.fix(lines, lineIndex, column));
		assertEquals(SkipMessages.RECORD_PAIR_DEFERRED, result.reason());
	}
}