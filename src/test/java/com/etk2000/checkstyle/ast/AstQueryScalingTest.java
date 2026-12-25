package com.etk2000.checkstyle.ast;

import static com.etk2000.checkstyle.ScalingAssertions.assertScalesLinearly;
import static com.etk2000.checkstyle.ast.AstTestSupport.parseSource;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Isolated;

import java.util.List;

import javax.annotation.Nonnull;

@Isolated
public class AstQueryScalingTest {
	private record Methods(@Nonnull DetailAST root, @Nonnull List<DetailAST> defs) {}

	@AfterEach
	public void clearPositionIndex() {
		AstQuery.clearPositionIndex();
	}

	/**
	 * A walk per lookup is quadratic. The registration is dropped at the start of every run so the
	 * index's build is timed too, and the parse stays outside the measure since checkstyle's own is
	 * superlinear in the members of one class.
	 */
	@Test
	public void testFindNodeAtOnARegisteredRootScalesLinearly() throws Exception {
		assertScalesLinearly(
				500,
				4000,
				size -> {
					final var source = new StringBuilder("class T {\n");
					for (var i = 0; i < size; ++i)
						source.append("\tvoid m").append(i).append("() {}\n");
					final var root = parseSource(source.append('}').toString());
					return new Methods(
							root, AstQuery.collectMatching(root, node -> node.getType() == TokenTypes.METHOD_DEF)
					);
				},
				(size, methods) -> {
					AstQuery.clearPositionIndex();
					final var start = System.nanoTime();
					AstQuery.indexPositions(methods.root());
					for (var def : methods.defs()) {
						assertSame(
								def,
								AstQuery.findNodeAt(
										methods.root(),
										def.getLineNo() - 1,
										def.getColumnNo(),
										node -> node.getType() == TokenTypes.METHOD_DEF
								)
						);
					}
					return System.nanoTime() - start;
				}
		);
	}
}