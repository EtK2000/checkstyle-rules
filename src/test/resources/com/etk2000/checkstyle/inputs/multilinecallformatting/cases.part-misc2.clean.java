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