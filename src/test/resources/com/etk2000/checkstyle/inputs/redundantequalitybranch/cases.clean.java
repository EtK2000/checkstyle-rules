package com.etk2000.checkstyle.inputs.redundantequalitybranch;

import static com.etk2000.checkstyle.inputs.redundantequalitybranch.InputRedundantEqualityBranchClean.Color.RED;

class InputRedundantEqualityBranchClean {
	static class Box<T> {
		T value;
	}

	static class Cell {
		static final int DERIVED = counter + 1;

		int f;
	}

	enum Color {
		GREEN,
		RED
	}

	static class Holder {
		static final int CAST = (int) 4.5;
		static final int HALF = 8 / 2;
		static final int HALF2 = 2;
		static final int LEN = "abc".length();
		static final int PICK = 1 > 0 ? 1 : 2;
		static final int QUAL = Holder.HALF2 + 1;
		static final int REM = 9 % 4;
		static final Object BOXED = "o";
		static final int BLANK;
		static int counter;

		static {
			BLANK = 1;
		}
	}

	static class VolBase {
		volatile int v;
	}

	static class VolSub extends VolBase {
		int droppedInheritedVolatileField(int b) {
			if (v == b)
				return v;
			return b;
		}

		int droppedSuperVolatileField(int v) {
			if (super.v == v)
				return super.v;
			return v;
		}
	}

	static int counter;

	volatile int flag;

	int assignElseThrows(int a, int b) {
		final int r;
		if (a == b)
			r = a;
		else
			throw new IllegalStateException();
		return r;
	}

	int assignNoElse(int a, int b) {
		var r = b;
		if (a == b)
			r = a;
		return r;
	}

	int assignThenReturnElse(int a, int b) {
		var r = b;
		if (a == b)
			r = a;
		else
			return b;
		return r;
	}

	Integer boxedAgainstPrimitive(Integer a, int b) {
		if (a == b)
			return a;
		return b;
	}

	int boxedAgainstPrimitiveIntoPrimitive(Integer a, int b) {
		if (a == b)
			return a;
		return b;
	}

	Integer boxedAgainstZeroLiteral(Integer a) {
		if (a == 0)
			return a;
		return 0;
	}

	Double boxedFloatingAgainstPrimitive(Double a, double b) {
		if (a == b)
			return a;
		return b;
	}

	int branchValueIsConstant(int a, int b) {
		final int r;
		if (a == b)
			r = 0;
		else
			r = b;
		return r;
	}

	int branchValueNotOperand(int a, int b, int c) {
		final int r;
		if (a == b)
			r = c;
		else
			r = b;
		return r;
	}

	int castOperand(long x, int b) {
		if ((int) x == b)
			return (int) x;
		return b;
	}

	void commentInMultilineTarget(int[] arr, int i, int a, int b) {
		if (a == b)
			arr[i /* k */
					+ 1] = a;
		else
			arr[i /* k */
					+ 1] = b;
	}

	int commentInsideRefusedOperand(int[] arr, int i, int b) {
		if (arr[/* i */ i] == b)
			return arr[/* i */ i];
		return b;
	}

	int differentTargets(int a, int b) {
		var r1 = 0;
		var r2 = 0;
		if (a == b)
			r1 = a;
		else
			r2 = b;
		return r1 + r2;
	}

	int droppedArrayIndexOperand(int[] arr, int i, int b) {
		if (arr[i] == b)
			return arr[i];
		return b;
	}

	int droppedArrayLengthOperand(int[] arr, int b) {
		if (arr.length == b)
			return arr.length;
		return b;
	}

	int droppedBlankFinalStatic(int b) {
		if (Holder.BLANK == b)
			return Holder.BLANK;
		return b;
	}

	int droppedCallInitializerStatic(int b) {
		if (Holder.LEN == b)
			return Holder.LEN;
		return b;
	}

	int droppedCastInitializerStatic(int b) {
		if (Holder.CAST == b)
			return Holder.CAST;
		return b;
	}

	int droppedConditionalInitializerStatic(int b) {
		if (Holder.PICK == b)
			return Holder.PICK;
		return b;
	}

	int droppedDivisionInitializerStatic(int b) {
		if (Holder.HALF == b)
			return Holder.HALF;
		return b;
	}

	Color droppedEnumConstantOperand(Color e) {
		if (Color.RED == e)
			return Color.RED;
		return e;
	}

	int droppedFieldAccessOperand(Cell c, int b) {
		if (c.f == b)
			return c.f;
		return b;
	}

	int droppedNonConstantInitializerStatic(int b) {
		if (Cell.DERIVED == b)
			return Cell.DERIVED;
		return b;
	}

	int droppedNonConstantStaticOperand(int b) {
		if (Holder.counter == b)
			return Holder.counter;
		return b;
	}

	Object droppedObjectTypedStaticFinal(Object b) {
		if (Holder.BOXED == b)
			return Holder.BOXED;
		return b;
	}

	int droppedQualifiedInitializerStatic(int b) {
		if (Holder.QUAL == b)
			return Holder.QUAL;
		return b;
	}

	int droppedRemainderInitializerStatic(int b) {
		if (Holder.REM == b)
			return Holder.REM;
		return b;
	}

	Color droppedStaticImportedEnumConstant(Color e) {
		if (RED == e)
			return RED;
		return e;
	}

	int droppedUnaryMinusArrayIndex(int[] arr, int i, int b) {
		if (-arr[i] == b)
			return -arr[i];
		return b;
	}

	int droppedUnqualifiedNonConstantStatic(int b) {
		if (counter == b)
			return counter;
		return b;
	}

	int droppedVolatileFieldOperand(int b) {
		if (flag == b)
			return flag;
		return b;
	}

	int droppedVolatileThisField(int flag) {
		if (this.flag == flag)
			return this.flag;
		return flag;
	}

	int elseIfChain(int a, int b, int c) {
		if (a == b)
			return a;
		else if (a > 0)
			return b;
		else
			return c;
	}

	double floatingDoubleReturnTrailing(double a, double b) {
		if (a == b)
			return a;
		return b;
	}

	float floatingFloatAssign(float a, float b) {
		final float r;
		if (a == b)
			r = a;
		else
			r = b;
		return r;
	}

	double floatingNegativeZeroLiteral(double d) {
		if (d == -0.0)
			return d;
		return -0.0;
	}

	double floatingZeroLiteral(double d) {
		if (d == 0.0)
			return d;
		return 0.0;
	}

	int impureOperand() {
		final int r;
		if (next() == next())
			r = next();
		else
			r = 0;
		return r;
	}

	int impureRhs(int a, int b) {
		final int r;
		if (a == b)
			r = next();
		else
			r = b;
		return r;
	}

	double leftFloating(double a, int b) {
		if (a == b)
			return a;
		return b;
	}

	double mixedIntAndDouble(int a, double b) {
		if (a == b)
			return a;
		return b;
	}

	Object mixedPrimitiveWidthsAssignObject(long a, int b) {
		final Object r;
		if (a == b)
			r = a;
		else
			r = b;
		return r;
	}

	Object mixedPrimitiveWidthsReturnObject(long a, int b) {
		if (a == b)
			return a;
		return b;
	}

	int multilineConditionRefusedOperand(int[] arr, int i, int b) {
		if (arr[i]
				== b)
			return arr[i];
		return b;
	}

	int multiStatementBlock(int a, int b) {
		final int r;
		if (a == b) {
			System.out.println(a);
			r = a;
		}
		else
			r = b;
		return r;
	}

	void nestedThenIf(int a, int b, int[] out) {
		if (a == b) {
			if (a > 0)
				out[0] = a;
		}
		else
			out[0] = b;
	}

	int next() {
		return 42;
	}

	int nonEqualityCondition(int a, int b) {
		final int r;
		if (a > b)
			r = a;
		else
			r = b;
		return r;
	}

	int parenthesizedOperand(int a, int b) {
		if ((a) == b)
			return a;
		return b;
	}

	Integer primitiveAgainstBoxed(int a, Integer b) {
		if (a == b)
			return a;
		return b;
	}

	void renderAliasedTargets(Integer a, Integer b) {
		if (a == b)
			new Box<Integer>().value = a;
		else
			new Box<Object>().value = b;
	}

	int returnElseThrows(int a, int b) {
		if (a == b)
			return a;
		else
			throw new IllegalStateException();
	}

	int returnLiteralValues(int a, int b) {
		if (a == b)
			return 42;
		else
			return 0;
	}

	int returnNoTrailingStatement(int a, int b) {
		if (a == b)
			return a;
	}

	int returnThenAssignElse(int a, int b) {
		var r = a;
		if (a == b)
			return a;
		else
			r = b;
		return r;
	}

	int returnTrailingLiteralValues(int a, int b) {
		if (a != b)
			return 42;
		return 0;
	}

	int returnTrailingNotReturn(int a, int b) {
		if (a == b)
			return a;
		System.out.println(a);
		return b;
	}

	Object signedByteDroppedIntoObjectReturn(byte a, byte b) {
		if (-a == b)
			return -a;
		return b;
	}

	Object signedByteKeptIntoObjectReturn(byte a, byte b) {
		if (b == -a)
			return b;
		return -a;
	}

	Object signedCharDroppedIntoObjectTarget(char c, char d) {
		final Object r;
		if (+c == d)
			r = +c;
		else
			r = d;
		return r;
	}

	Object signedCharKeptIntoObjectTarget(char c, char d) {
		final Object r;
		if (d == +c)
			r = d;
		else
			r = +c;
		return r;
	}

	void textBlockTarget(int[] arr, int a, int b) {
		if (a == b)
			arr["""
					k""".length()] = a;
		else
			arr["""
					k""".length()] = b;
	}

	int thenThrows(int a, int b) {
		if (a == b)
			throw new IllegalStateException();
		return b;
	}

	int trailingReturnNotMatching(int a, int b, int c) {
		if (a == b)
			return a;
		return c;
	}

	int unaryMinusBoxedOperands(Integer a, Integer b) {
		if (-a == -b)
			return -a;
		return -b;
	}

	Object wildcardMemberSurvivingUnproven(Box<?> box, Object o) {
		if (o == box.value)
			return o;
		return box.value;
	}
}