package com.etk2000.checkstyle.inputs.multilinecallformatting;

import java.util.Arrays;
import java.util.List;

class InputMultilineCallStackedCloserClean {
	Object arg1, arg2;

	void arraysAsListStackedCloserMisaligned() {
		method(Arrays.asList(
				1, 2, 3
			));
	}

	void bracelessLambdaBodyCallStackedCloser() {
		run(v -> consume(
				v,
				v
		));
	}

	Object bracelessLambdaStackedCloserContinuationOpeningLine(Group root) {
		return root.getChildren().stream()
				.flatMap(child -> Stream.concat(
						Stream.of(child),
						child instanceof Group group ? getAllDescendants(group) : Stream.empty()
				));
	}

	void bracelessLambdaStackedCloserOuterChain() {
		final var out = list.stream().map(v -> convert(
				v,
				v
		)).toList();
		method(out);
	}

	void bracelessLambdaTripleStackedCloser() {
		run(v -> consume(wrap(
				v
		)));
	}

	void chainedConstructorChainCallStackedCloser() {
		method(new Foo().with(
				arg1,
				arg2
		));
	}

	void chainedConstructorStackedCloserAssignmentHost() {
		final var shown = show(new Dialog(
				"aaa",
				"bbb"
		).fadeIn());
		method(shown);
	}

	void chainedConstructorStackedCloserNestedArgHost() {
		outer(show(new Dialog(
				"aaa",
				"bbb"
		).fadeIn()));
	}

	void chainedConstructorStackedCloserOuterChain() {
		method(new Foo(
				arg1
		).bar()).baz();
	}

	Object chainedConstructorStackedCloserReturnHost() {
		return show(new Dialog(
				"aaa",
				"bbb"
		).fadeIn());
	}

	void chainedConstructorStackedCloserThenChain() {
		stage.addActor(new Dialog(
				"aaa",
				"bbb"
		).fadeIn());
	}

	void chainedConstructorStackedCloserTrailingComment() {
		stage.addActor(new Dialog(
				"aaa",
				"bbb"
		).fadeIn()); // shown
	}

	void chainedConstructorStackedCloserTwoChains() {
		stage.addActor(new Dialog(
				"aaa",
				"bbb"
		).fadeIn().show());
	}

	void chainedConstructorTripleStackedCloser() {
		method(new Foo(wrap(
				arg1
		)).bar());
	}

	void constructorStackedCloserOpenerOnLaterLine() {
		method(new Dialog(wrap(arg1)
				.with(
						arg2
			)));
	}

	void getStringStackedCloserMisaligned(Context context) {
		method(context.getString(
				R.string.app_name
			));
	}

	void listOfStackedCloserMisaligned() {
		method(List.of(
				1, 2, 3
			));
	}

	void resourceIdAndBracelessLambdaStackedCloser() {
		method(R.id.button, v -> consume(
				v,
				v
		));
	}

	void thisAndChainedConstructorStackedCloser() {
		method(this, new Dialog(
				"aaa",
				"bbb"
		).fadeIn());
	}
}