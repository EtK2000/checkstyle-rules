package com.etk2000.checkstyle.inputs.lambdaparametertype;

import java.util.Comparator;
import java.util.function.BinaryOperator;
import java.util.function.IntFunction;
import java.util.function.IntUnaryOperator;

public class InputLocatorPositions {
	@interface A {}

	Comparator<String> commentInsideAnnotatedList() {
		return (String x, // first
				@A String y) -> x.compareTo(y);
	}

	BinaryOperator<String> continuationLine() {
		return (String alpha,
				String beta) -> alpha + beta;
	}

	IntFunction<IntUnaryOperator> nestedOnOneLine() {
		return (int outer) -> (int inner) -> outer + inner;
	}

	IntUnaryOperator[] sameColumnPair() {
		return new IntUnaryOperator[]{
				(int alpha) -> alpha,
				(int beta) -> beta
		};
	}

	BinaryOperator<String> threeLineList() {
		return (String gamma,
				String delta
		) -> gamma + delta;
	}

	IntUnaryOperator unnecessaryParens() {
		return (x) -> x;
	}
}