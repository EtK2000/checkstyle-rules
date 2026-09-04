package com.etk2000.checkstyle.inputs.avoidnoargumentsuperconstructorcall;

class InputAvoidNoArgumentSuperConstructorCallClean {
	int value;

	InputAvoidNoArgumentSuperConstructorCallClean() {
		value = 5;
	}
}

class InputAvoidNoArgumentSuperCallCleanBase {
	int value;

	InputAvoidNoArgumentSuperCallCleanBase(int value) {
		this.value = value;
	}
}

class InputAvoidNoArgumentSuperCallCleanArgs extends InputAvoidNoArgumentSuperCallCleanBase {
	InputAvoidNoArgumentSuperCallCleanArgs() {
		super(5);
	}
}

class InputAvoidNoArgumentSuperCallCleanSuperMethod {
	@Override
	public String toString() {
		return super.toString();
	}
}

class InputAvoidNoArgumentSuperCallCleanOuter {
	class Inner {
	}
}

class InputAvoidNoArgumentSuperCallCleanQualified extends InputAvoidNoArgumentSuperCallCleanOuter.Inner {
	InputAvoidNoArgumentSuperCallCleanQualified(InputAvoidNoArgumentSuperCallCleanOuter outer) {
		outer.super();
	}
}