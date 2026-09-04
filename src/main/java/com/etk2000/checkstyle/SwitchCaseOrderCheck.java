package com.etk2000.checkstyle;

import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Checkstyle check that enforces sorted case labels in switch statements.
 * Named constants sort alphabetically first, then numeric literals and labels starting with a digit
 * (numeric literals ahead of strings and chars), then the rest alphabetically. Default must be last. Two numeric
 * literals compare by their value ({@code 0xFFFFFFFF} is -1), while a string or char label
 * compares by its text, digits or not.
 */
public class SwitchCaseOrderCheck extends AbstractAstCheck {
	private record Label(@Nonnull String text, boolean namedConstant, boolean numericToken) {}

	private static final String MSG_ORDER = "switch.case.order";

	@CheckReturnValue
	private static int compareLabels(@Nonnull Label a, @Nonnull Label b) {
		if (a.namedConstant != b.namedConstant)
			return a.namedConstant ? -1 : 1;

		if (!a.namedConstant) {
			final var aNumeric = a.numericToken || isNumericLabel(a.text);
			final var bNumeric = b.numericToken || isNumericLabel(b.text);
			if (aNumeric != bNumeric)
				return aNumeric ? -1 : 1;
			// a number would compare by value against another number but by text against a char, so
			// mixing them in one order has no consistent answer
			if (a.numericToken != b.numericToken)
				return a.numericToken ? -1 : 1;

			if (a.numericToken && b.numericToken) {
				final var byValue = compareValues(a.text, b.text);
				if (byValue != 0)
					return byValue;
			}
		}

		return a.text.compareToIgnoreCase(b.text);
	}

	/**
	 * Orders two numeric literals by value, exactly when both are integral, or 0 when they tie or
	 * either is not a literal javac would accept.
	 */
	@CheckReturnValue
	private static int compareValues(@Nonnull String a, @Nonnull String b) {
		final var aIntegral = JavaNumericLiterals.integralValue(a);
		final var bIntegral = JavaNumericLiterals.integralValue(b);
		if (aIntegral != null && bIntegral != null)
			return Long.compare(aIntegral, bIntegral);
		final var aValue = aIntegral != null ? Double.valueOf(aIntegral) : JavaNumericLiterals.floatingValue(a);
		final var bValue = bIntegral != null ? Double.valueOf(bIntegral) : JavaNumericLiterals.floatingValue(b);
		return aValue == null || bValue == null ? 0 : Double.compare(aValue, bValue);
	}

	@CheckReturnValue
	@Nonnull
	private static Label extractLabel(@Nonnull DetailAST expr) {
		return new Label(extractLabelText(expr), isNamedConstant(expr), isNumericToken(expr));
	}

	@CheckReturnValue
	@Nonnull
	private static String extractLabelText(@Nonnull DetailAST expr) {
		return switch (expr.getType()) {
			case TokenTypes.CHAR_LITERAL, TokenTypes.STRING_LITERAL -> {
				final var text = expr.getText();
				yield text.length() >= 2 ? text.substring(1, text.length() - 1) : text;
			}
			case TokenTypes.DOT -> {
				var last = expr.getFirstChild();
				while (last.getNextSibling() != null)
					last = last.getNextSibling();
				yield last.getText();
			}
			case TokenTypes.EXPR -> extractLabelText(expr.getFirstChild());
			case TokenTypes.IDENT, TokenTypes.NUM_DOUBLE,
			     TokenTypes.NUM_FLOAT, TokenTypes.NUM_INT, TokenTypes.NUM_LONG -> expr.getText();
			case TokenTypes.UNARY_MINUS -> "-" + extractLabelText(expr.getFirstChild());
			case TokenTypes.UNARY_PLUS -> extractLabelText(expr.getFirstChild());
			default -> expr.getText();
		};
	}

	@CheckReturnValue
	@Nullable
	private static DetailAST findFirstCaseExpr(@Nonnull DetailAST literalCase) {
		for (var child = literalCase.getFirstChild(); child != null; child = child.getNextSibling()) {
			if (child.getType() == TokenTypes.EXPR)
				return child;
		}
		return null;
	}

	/** The first constant label, or null for a case of patterns alone, which has no place in the order. */
	@CheckReturnValue
	@Nullable
	private static Label getFirstLabel(@Nonnull DetailAST caseGroupOrRule) {
		for (var child = caseGroupOrRule.getFirstChild(); child != null; child = child.getNextSibling()) {
			if (child.getType() == TokenTypes.LITERAL_CASE) {
				final var firstExpr = findFirstCaseExpr(child);
				if (firstExpr != null)
					return extractLabel(firstExpr);
			}
		}
		return null;
	}

	@CheckReturnValue
	@Nonnull
	private static List<Label> getLabels(@Nonnull DetailAST caseGroupOrRule) {
		final var labels = new ArrayList<Label>();
		for (var child = caseGroupOrRule.getFirstChild(); child != null; child = child.getNextSibling()) {
			if (child.getType() == TokenTypes.LITERAL_CASE) {
				for (var expr = child.getFirstChild(); expr != null; expr = expr.getNextSibling()) {
					if (expr.getType() == TokenTypes.EXPR)
						labels.add(extractLabel(expr));
				}
			}
		}
		return labels;
	}

	@CheckReturnValue
	private static boolean hasDefault(@Nonnull DetailAST caseGroupOrRule) {
		for (var child = caseGroupOrRule.getFirstChild(); child != null; child = child.getNextSibling()) {
			if (child.getType() == TokenTypes.LITERAL_DEFAULT)
				return true;
		}
		return false;
	}

	@CheckReturnValue
	private static boolean isNamedConstant(@Nonnull DetailAST expr) {
		return switch (expr.getType()) {
			case TokenTypes.DOT, TokenTypes.IDENT -> true;
			case TokenTypes.EXPR -> isNamedConstant(expr.getFirstChild());
			default -> false;
		};
	}

	@CheckReturnValue
	private static boolean isNumericLabel(@Nonnull String label) {
		if (label.isEmpty())
			return false;

		final var first = label.charAt(0);
		return first == '-' ? label.length() > 1 && Character.isDigit(label.charAt(1)) : Character.isDigit(first);
	}

	@CheckReturnValue
	private static boolean isNumericToken(@Nonnull DetailAST expr) {
		return switch (expr.getType()) {
			case TokenTypes.EXPR, TokenTypes.UNARY_MINUS, TokenTypes.UNARY_PLUS -> isNumericToken(expr.getFirstChild());
			case TokenTypes.NUM_DOUBLE, TokenTypes.NUM_FLOAT, TokenTypes.NUM_INT, TokenTypes.NUM_LONG -> true;
			default -> false;
		};
	}

	@Nonnull
	@Override
	public int[] getDefaultTokens() {
		return new int[]{TokenTypes.LITERAL_SWITCH};
	}

	@Override
	public void visitToken(@Nonnull DetailAST ast) {
		Label prevLabel = null;
		var prevWasDefault = false;

		for (var child = ast.getFirstChild(); child != null; child = child.getNextSibling()) {
			if (child.getType() != TokenTypes.CASE_GROUP && child.getType() != TokenTypes.SWITCH_RULE)
				continue;

			final var isDefault = hasDefault(child);

			if (prevWasDefault && !isDefault) {
				final var currentLabel = getFirstLabel(child);
				if (currentLabel != null)
					log(child, MSG_ORDER, "Case", currentLabel.text, "default");
			}

			if (!isDefault) {
				final var currentLabel = getFirstLabel(child);

				if (prevLabel != null && currentLabel != null && compareLabels(prevLabel, currentLabel) > 0)
					log(child, MSG_ORDER, "Case", currentLabel.text, prevLabel.text);

				final var labels = getLabels(child);
				for (var i = 1; i < labels.size(); ++i) {
					if (compareLabels(labels.get(i - 1), labels.get(i)) > 0)
						log(child, MSG_ORDER, "Label", labels.get(i).text, labels.get(i - 1).text);
				}

				prevLabel = currentLabel == null ? prevLabel : currentLabel;
			}

			prevWasDefault = isDefault;
		}
	}
}