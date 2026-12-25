package com.etk2000.checkstyle.inputs.multilinecallformatting;

class InputMultilineCallGetQuantityStringNotContext {
	void bareGetResourcesReceiver() {
		method(
				getResources().getQuantityString(
						1,
						2
				)
		);
	}

	Object getBundle() {
		return null;
	}

	Object getResources() {
		return null;
	}

	void method(Object a) {
	}

	void noGetResourcesInChain(Context ctx) {
		method(
				ctx.getQuantityString(
						1,
						2
				)
		);
	}

	void nonContextParameterGetResources(String notContext) {
		method(
				notContext.getResources().getQuantityString(
						1,
						2
				)
		);
	}

	void unknownReceiverGetResources() {
		final var bundle = getBundle();
		method(
				bundle.getResources().getQuantityString(
						1,
						2
				)
		);
	}
}

class InputMultilineCallGetStringNotContext {
	void bareGetString() {
		method(
				getString(
						1
				)
		);
	}

	void contextArrayParameterGetString(Context[] arrayCtx) {
		method(
				arrayCtx.getString(
						1
				)
		);
	}

	void dottedNonContextMethodGetString() {
		method(
				something.notAContextMethod().getString(
						1
				)
		);
	}

	void dottedTypeNotContextParameterGetString(content.Context.Inner innerCtx) {
		method(
				innerCtx.getString(
						1
				)
		);
	}

	Object getBundle() {
		return null;
	}

	Object getResources() {
		return null;
	}

	String getString(int id) {
		return null;
	}

	void method(Object a) {
	}

	void nonContextAssignmentGetString() {
		final var res = getResources();
		method(
				res.getString(
						1
				)
		);
	}

	void nonContextParameterGetString(String notContext) {
		method(
				notContext.getString(
						1
				)
		);
	}

	void nonContextParameterSharingAContextNameGetString(String ctx) {
		method(
				ctx.getString(
						1
				)
		);
	}

	void unknownReceiverGetString() {
		final var bundle = getBundle();
		method(
				bundle.getString(
						"key"
				)
		);
	}

	void varargsContextParameterGetString(Context... varargsCtx) {
		method(
				varargsCtx.getString(
						1
				)
		);
	}
}

class InputMultilineCallTextBlockSuperOwner extends Exception {
	InputMultilineCallTextBlockSuperOwner() {
		super("""
				message""");
	}
}

class InputMultilineCallTernaryOperandInParentheses {
	static class InSuper extends Taker {
		InSuper(boolean a, boolean b, int x, int y) {
			super((a && b)
					? x
					: y
			);
		}
	}

	static class Taker {
		Taker(int value) {
		}
	}

	void parenthesizedCondition(boolean a, boolean b, int x, int y) {
		take((a && b)
				? x
				: y
		);
	}

	void parenthesizedConditionAfterResourceId(boolean a, boolean b, int x, int y) {
		take(R.string.ok, (a && b)
				? x
				: y
		);
	}

	void parenthesizedConditionAfterThis(boolean a, boolean b, int x, int y) {
		take(this, (a && b)
				? x
				: y
		);
	}

	void parenthesizedConditionCloseOnOwnLine(boolean a, boolean b, int x, int y) {
		take((a
						&& b
				)
				? x
				: y
		);
	}

	void parenthesizedConditionInNew(boolean a, boolean b, int x, int y) {
		new Taker((a && b)
				? x
				: y
		);
	}

	void parenthesizedConditionNested(boolean a, boolean b, int x, int y) {
		take(((a && b))
				? x
				: y
		);
	}

	void parenthesizedConditionOverLines(boolean a, boolean b, int x, int y) {
		take((a
						&& b)
				? x
				: y
		);
	}

	void parenthesizedConditionOverLinesRestOnLine(boolean a, boolean b, int x, int y) {
		take((a
				&& b) ? x : y);
	}

	void parenthesizedFalseBranchOverLines(boolean a, int x, int y, int z) {
		take(a
				? x
				: (y
						+ z)
		);
	}

	void parenthesizedTrueBranchOverLines(boolean a, int x, int y, int z) {
		take(a
				? (x
						+ z)
				: y
		);
	}

	void partlyParenthesizedConditionFirstOperand(boolean a, boolean b, int x, int y) {
		take((a) && b
				? x
				: y
		);
	}

	void partlyParenthesizedConditionGroupFirst(boolean a, boolean b, boolean c, int x, int y) {
		take((a && b) || c
				? x
				: y
		);
	}

	void partlyParenthesizedConditionNegated(boolean a, boolean b, int x, int y) {
		take(!(a && b)
				? x
				: y
		);
	}

	void take(int value) {
	}

	void take(Object first, int value) {
	}
}

class InputMultilineCallCleanSuper {
	static class Base {
		Base(int a, int b, int c) {}
	}

	static class CleanSuperCall extends Base {
		CleanSuperCall() {
			super(
					1,
					2,
					3
			);
		}
	}

	static class LambdaBase {
		LambdaBase(Runnable r) {}
	}

	static class CleanSuperWithLambda extends LambdaBase {
		CleanSuperWithLambda() {
			super(() -> {
				System.out.println("hello");
			});
		}
	}
}

class InputMultilineCallCleanSuperParenthesizedOuter {
	class Base {
		Base(int a, int b) {}
	}

	static class CleanSuperCall extends Base {
		CleanSuperCall(InputMultilineCallCleanSuperParenthesizedOuter outer) {
			(outer).super(
					1,
					2
			);
		}
	}

	class TaskBase {
		TaskBase(Object task) {}
	}

	static class CleanSuperWithAnonymousClass extends TaskBase {
		CleanSuperWithAnonymousClass(InputMultilineCallCleanSuperParenthesizedOuter outer) {
			(outer).super(new Object() {
				@Override
				public String toString() {
					return "hello";
				}
			});
		}
	}
}