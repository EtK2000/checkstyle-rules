package com.etk2000.checkstyle;

import static com.etk2000.checkstyle.ScalingAssertions.assertScalesLinearly;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.etk2000.checkstyle.ast.AstQuery;
import com.puppycrawl.tools.checkstyle.JavaParser;
import com.puppycrawl.tools.checkstyle.api.FileText;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Isolated;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Map;

@Isolated
public class VariableScopeScalingTest {
	private static final int ANNOTATION_LINE = 2;

	/**
	 * Reading every child of each frame the lookup climbs through is quadratic in a wide annotation
	 * array, which repeats the fixture's one class literal. The parse stays outside the measure, since
	 * checkstyle's own is superlinear in a long sibling list, and the scope is built inside it, so its
	 * caches start empty every run.
	 */
	@Test
	public void testLookupTypeInWideAnnotationArrayScalesLinearly() throws Exception {
		final var fixture = TestResources.readResourceLines(
				"/com/etk2000/checkstyle/inputs/preferimport/InputPreferImportWideAnnotationArray.java"
		);
		assertScalesLinearly(
				500,
				4000,
				size -> {
					final var lines = new ArrayList<>(fixture);
					final var annotation = lines.get(ANNOTATION_LINE);
					final var literal = annotation.substring(annotation.indexOf('{') + 1, annotation.indexOf('}'));
					lines.set(
							ANNOTATION_LINE,
							annotation.replace(literal, String.join(", ", Collections.nCopies(size, literal)))
					);
					final var root = JavaParser.parseFileText(
							new FileText(new File("T.java"), lines), JavaParser.Options.WITHOUT_COMMENTS
					);
					return Map.entry(
							root,
							AstQuery.collectMatching(
									root,
									node -> node.getType() == TokenTypes.DOT
											&& node.getLastChild().getType() == TokenTypes.LITERAL_CLASS
							)
					);
				},
				(size, parsed) -> {
					final var start = System.nanoTime();
					final var scope = new VariableScope(parsed.getKey(), null, name -> null);
					for (var literal : parsed.getValue())
						assertEquals(TypeBinding.NONE, scope.lookupType(literal, "java.util.List", name -> false));
					return System.nanoTime() - start;
				}
		);
	}
}