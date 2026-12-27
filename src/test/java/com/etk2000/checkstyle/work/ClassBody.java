package com.etk2000.checkstyle.work;

import com.puppycrawl.tools.checkstyle.DetailAstImpl;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/** Class bodies built by hand, for the tests of the counter, which need a tree of a known shape. */
public final class ClassBody {
	private static void addChild(@Nonnull DetailAstImpl parent, int type, @Nonnull String text) {
		final var child = new DetailAstImpl();
		child.initialize(type, text);
		parent.addChild(child);
	}

	@CheckReturnValue
	@Nonnull
	public static DetailAST ofFields(int fields) {
		final var body = new DetailAstImpl();
		body.initialize(TokenTypes.OBJBLOCK, "OBJBLOCK");
		addChild(body, TokenTypes.LCURLY, "{");
		for (var i = 0; i < fields; ++i)
			addChild(body, TokenTypes.VARIABLE_DEF, "VARIABLE_DEF");
		addChild(body, TokenTypes.RCURLY, "}");
		return body;
	}

	private ClassBody() {
	}
}