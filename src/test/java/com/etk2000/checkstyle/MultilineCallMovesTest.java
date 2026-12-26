package com.etk2000.checkstyle;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etk2000.checkstyle.MultilineCallMoves.ClosingParenMove;
import com.puppycrawl.tools.checkstyle.JavaParser;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.FileContents;
import com.puppycrawl.tools.checkstyle.api.FileText;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.List;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class MultilineCallMovesTest {
	@Nonnull
	private static ClosingParenMove closingParenMoveOfFirstCall(@Nonnull String source) throws Exception {
		final var root = parse(source);
		final var rparen = findFirst(root, TokenTypes.METHOD_CALL).findFirstToken(TokenTypes.RPAREN);
		final var move =
				MultilineCallMoves.closingParenMove(root, lines(source), rparen.getLineNo() - 1, rparen.getColumnNo());
		assertNotNull(move);
		return move;
	}

	@CheckReturnValue
	@Nullable
	private static DetailAST findFirst(@Nullable DetailAST root, int tokenType) {
		for (var node = root; node != null; node = node.getNextSibling()) {
			if (node.getType() == tokenType)
				return node;
			final var child = findFirst(node.getFirstChild(), tokenType);
			if (child != null)
				return child;
		}
		return null;
	}

	@CheckReturnValue
	@Nonnull
	private static List<String> lines(@Nonnull String source) {
		return List.of(source.split("\n", -1));
	}

	@CheckReturnValue
	@Nonnull
	private static DetailAST parse(@Nonnull String source) throws Exception {
		return JavaParser.parse(new FileContents(new FileText(new File("T.java"), lines(source))));
	}

	@Test
	public void argListResolversReturnNullForTextBlockOnParenLines() throws Exception {
		final var source = "class T {\n\tvoid m() {\n\t\tmethod(\"\"\"\n\t\t\t\ttext\"\"\");\n\t}\n}\n";
		final var root = parse(source);
		final var call = findFirst(root, TokenTypes.METHOD_CALL);
		final var rparen = call.findFirstToken(TokenTypes.RPAREN);
		for (var coordinate : List.of(new int[]{call.getLineNo() - 1, call.getColumnNo()}, new int[]{rparen.getLineNo() - 1, rparen.getColumnNo()})) {
			assertNull(MultilineCallMoves.closingParenMove(root, lines(source), coordinate[0], coordinate[1]));
			assertNull(MultilineCallMoves.openingParenMove(root, lines(source), coordinate[0], coordinate[1]));
			assertNull(MultilineCallMoves.resolvableArgListOwner(root, lines(source), coordinate[0], coordinate[1]));
			assertNull(MultilineCallMoves.resolvableSharedLineArgs(root, lines(source), coordinate[0], coordinate[1]));
		}
	}

	@Test
	public void closingAndOpeningMovesReturnNullForTheOpenClosePair() throws Exception {
		final var source =
				"class T {\n\tvoid m() {\n\t\tmethod(1,\n\t\t\t\t2);\n\t}\n\tvoid method(int a, int b) {\n\t}\n}\n";
		final var root = parse(source);
		final var call = findFirst(root, TokenTypes.METHOD_CALL);
		final var rparen = call.findFirstToken(TokenTypes.RPAREN);
		assertNull(
				MultilineCallMoves.closingParenMove(root, lines(source), rparen.getLineNo() - 1, rparen.getColumnNo())
		);
		assertNull(MultilineCallMoves.openingParenMove(root, lines(source), call.getLineNo() - 1, call.getColumnNo()));
		assertNull(
				MultilineCallMoves.openingParenMove(root, lines(source), rparen.getLineNo() - 1, rparen.getColumnNo())
		);
	}

	@Test
	public void closingParenMoveComparesRawLeadingWhitespace() throws Exception {
		final var spacesCloser =
				"class T {\n\tvoid m() {\n\t\tstage.addActor(new Dialog(\n\t\t\t\t\"aaa\"\n        ).fadeIn());\n\t}\n}\n";
		final var move = closingParenMoveOfFirstCall(spacesCloser);
		assertFalse(move.pullUp());
		assertTrue(move.realign());
	}

	@Test
	public void closingParenMoveDoesNotRealignAGenericClosingViolation() throws Exception {
		final var operatorAfterCloser = "class T {\n\tvoid m() {\n\t\tcheck(map.get(\n\t\t\t\tkey\n\t\t) != null);\n\t}\n}\n";
		final var move = closingParenMoveOfFirstCall(operatorAfterCloser);
		assertFalse(move.pullUp());
		assertFalse(move.realign());
	}

	@Test
	public void closingParenMoveRealignsOnlyAStackedCloserFromTheOpeningLine() throws Exception {
		final var openerOnOpeningLine =
				"class T {\n\tvoid m() {\n\t\tstage.addActor(new Dialog(\n\t\t\t\t\"aaa\"\n\t\t\t).fadeIn());\n\t}\n}\n";
		final var openerOnLaterLine = "class T {\n\tvoid m() {\n\t\tstage.addActor(new Dialog()\n"
				+ "\t\t\t\t.with(\n\t\t\t\t\t\t\"aaa\"\n\t\t).fadeIn());\n\t}\n}\n";
		assertTrue(closingParenMoveOfFirstCall(openerOnOpeningLine).realign());
		assertFalse(closingParenMoveOfFirstCall(openerOnLaterLine).realign());
	}

	@Test
	public void closingParenMoveReturnsNullForSplitCollapsiblePut() throws Exception {
		final var source = "class T {\n\tvoid m() {\n\t\tnew JSONObject()\n\t\t\t\t.put(\"k\", 1);\n\t}\n}\n";
		final var root = parse(source);
		final var putCall = findFirst(root, TokenTypes.METHOD_CALL);
		final var rparen = putCall.findFirstToken(TokenTypes.RPAREN);
		assertNull(
				MultilineCallMoves.closingParenMove(root, lines(source), rparen.getLineNo() - 1, rparen.getColumnNo())
		);
	}

	@Test
	public void openingParenMoveFiresForTextBlockKeyWithInteriorSlashes() throws Exception {
		final var source =
				"class T {\n\tvoid m() {\n\t\tcache.put(\n\t\t\t\t\"\"\"\n\t\t\t\ta // b\n\t\t\t\t\"\"\",\n\t\t\t\tnew JSONObject()\n\t\t\t\t\t\t.put(\"x\", 1)\n\t\t\t\t\t\t.put(\"y\", 2)\n\t\t);\n\t}\n}\n";
		final var root = parse(source);
		final var putCall = findFirst(root, TokenTypes.METHOD_CALL);
		assertNotNull(
				MultilineCallMoves.openingParenMove(root, lines(source), putCall.getLineNo() - 1, putCall.getColumnNo())
		);
	}

	@Test
	public void openingParenMoveReturnsNullForSplitCollapsiblePut() throws Exception {
		final var source = "class T {\n\tvoid m() {\n\t\tnew JSONObject()\n\t\t\t\t.put(\"k\", 1);\n\t}\n}\n";
		final var root = parse(source);
		final var putCall = findFirst(root, TokenTypes.METHOD_CALL);
		assertNull(
				MultilineCallMoves.openingParenMove(root, lines(source), putCall.getLineNo() - 1, putCall.getColumnNo())
		);
	}

	@Test
	public void openingParenMoveReturnsNullWhenBlockCommentThenLineCommentInfeasible() throws Exception {
		final var source =
				"class T {\n\tvoid m() {\n\t\tcache.put(\n\t\t\t\t\"k\", /* c */ // note\n\t\t\t\tnew JSONObject()\n\t\t\t\t\t\t.put(\"a\", 1)\n\t\t\t\t\t\t.put(\"b\", 2)\n\t\t);\n\t}\n}\n";
		final var root = parse(source);
		final var putCall = findFirst(root, TokenTypes.METHOD_CALL);
		assertNull(
				MultilineCallMoves.openingParenMove(root, lines(source), putCall.getLineNo() - 1, putCall.getColumnNo())
		);
	}

	@Test
	public void openingParenMoveReturnsNullWhenCommentInfeasible() throws Exception {
		final var source =
				"class T {\n\tvoid m() {\n\t\tcache.put(\n\t\t\t\t\"k\", // note\n\t\t\t\tnew JSONObject()\n\t\t\t\t\t\t.put(\"a\", 1)\n\t\t\t\t\t\t.put(\"b\", 2)\n\t\t);\n\t}\n}\n";
		final var root = parse(source);
		final var putCall = findFirst(root, TokenTypes.METHOD_CALL);
		assertNull(
				MultilineCallMoves.openingParenMove(root, lines(source), putCall.getLineNo() - 1, putCall.getColumnNo())
		);
	}

	@Test
	public void openingParenMoveReturnsNullWhenLengthInfeasible() throws Exception {
		final var source =
				"class T {\n\tvoid m() {\n\t\tcache.put(\n\t\t\t\t\"aKeyNameLongEnoughToPushTheCollapsedFormPastOneHundredTwentyColumnsWithRoom\",\n\t\t\t\tnew JSONObject().put(\"k\", 1)\n\t\t);\n\t}\n}\n";
		final var root = parse(source);
		final var putCall = findFirst(root, TokenTypes.METHOD_CALL);
		assertNull(
				MultilineCallMoves.openingParenMove(root, lines(source), putCall.getLineNo() - 1, putCall.getColumnNo())
		);
	}

	@Test
	public void openingParenMoveReturnsNullWhenOpeningNotSoleViolation() throws Exception {
		final var source =
				"class T {\n\tvoid m() {\n\t\tmethod(1,\n\t\t\t\t2, 3);\n\t}\n\tvoid method(int a, int b, int c) {\n\t}\n}\n";
		final var root = parse(source);
		final var call = findFirst(root, TokenTypes.METHOD_CALL);
		assertNull(MultilineCallMoves.openingParenMove(root, lines(source), call.getLineNo() - 1, call.getColumnNo()));
	}

	@Test
	public void openingSuppressedClosingResolvableWhenCommentInfeasible() throws Exception {
		final var source =
				"class T {\n\tvoid m() {\n\t\tcache.put(\n\t\t\t\t\"k\", // note\n\t\t\t\tnew JSONObject()\n\t\t\t\t\t\t.put(\"a\", 1)\n\t\t\t\t\t\t.put(\"b\", 2));\n\t}\n}\n";
		final var root = parse(source);
		final var putCall = findFirst(root, TokenTypes.METHOD_CALL);
		final var rparen = putCall.findFirstToken(TokenTypes.RPAREN);
		assertNull(
				MultilineCallMoves.openingParenMove(root, lines(source), putCall.getLineNo() - 1, putCall.getColumnNo())
		);
		final var move =
				MultilineCallMoves.closingParenMove(root, lines(source), rparen.getLineNo() - 1, rparen.getColumnNo());
		assertNotNull(move);
		assertFalse(move.pullUp());
	}

	@Test
	public void resolvableArgListOwnerReturnsNullWhenASharedLineAccompaniesThePair() throws Exception {
		final var source =
				"class T {\n\tvoid m() {\n\t\tmethod(1,\n\t\t\t\t2, 3);\n\t}\n\tvoid method(int a, int b, int c) {\n\t}\n}\n";
		final var root = parse(source);
		final var call = findFirst(root, TokenTypes.METHOD_CALL);
		final var rparen = call.findFirstToken(TokenTypes.RPAREN);
		assertNull(
				MultilineCallMoves.resolvableArgListOwner(root, lines(source), call.getLineNo() - 1, call.getColumnNo())
		);
		assertNull(
				MultilineCallMoves.resolvableArgListOwner(
						root, lines(source), rparen.getLineNo() - 1, rparen.getColumnNo()
				)
		);
	}

	@Test
	public void resolvableArgListOwnerReturnsTheOwnerForTheOpenClosePairAtBothCoordinates() throws Exception {
		final var source =
				"class T {\n\tvoid m() {\n\t\tmethod(1,\n\t\t\t\t2);\n\t}\n\tvoid method(int a, int b) {\n\t}\n}\n";
		final var root = parse(source);
		final var call = findFirst(root, TokenTypes.METHOD_CALL);
		final var rparen = call.findFirstToken(TokenTypes.RPAREN);
		assertSame(
				call,
				MultilineCallMoves.resolvableArgListOwner(root, lines(source), call.getLineNo() - 1, call.getColumnNo())
		);
		assertSame(
				call,
				MultilineCallMoves.resolvableArgListOwner(
						root, lines(source), rparen.getLineNo() - 1, rparen.getColumnNo()
				)
		);
	}
}