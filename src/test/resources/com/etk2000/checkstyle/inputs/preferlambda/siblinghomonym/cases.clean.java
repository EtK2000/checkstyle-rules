package com.etk2000.checkstyle.inputs.preferlambda.siblinghomonym;

import java.util.function.*;

class InputPreferLambdaSiblingHomonymClean {
	Object supplier() {
		return new Supplier<String>() {
			@Override
			String get() {
				return "a";
			}
		};
	}

	Object task() {
		return new Runnable() {
			@Override
			void run() {
			}
		};
	}
}