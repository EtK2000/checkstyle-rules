package com.etk2000.checkstyle.inputs.redundantequalitybranch;

import static com.etk2000.checkstyle.testhelpers.ClasspathFieldStability.COMPUTED;
import static com.etk2000.checkstyle.testhelpers.ClasspathFieldStability.counter;

import com.etk2000.checkstyle.testhelpers.ClasspathFieldStability;
import com.etk2000.checkstyle.testhelpers.ClasspathMarkedFailureA;
import com.etk2000.checkstyle.testhelpers.ClasspathMarkedFailureB;

class InputRedundantEqualityBranchClasspathClean {
	static class Holder {
		static final int NEAR = COMPUTED - 1;
	}

	static class Stability extends ClasspathFieldStability {
		int droppedInheritedMutableStatic(int b) {
			if (counter == b)
				return counter;
			return b;
		}

		int droppedInheritedProtectedMutableStatic(int b) {
			if (guardedCounter == b)
				return guardedCounter;
			return b;
		}

		int droppedInheritedProtectedVolatileField(int b) {
			if (guardedFlag == b)
				return guardedFlag;
			return b;
		}

		int droppedInheritedVolatileField(int b) {
			if (flag == b)
				return flag;
			return b;
		}

		int droppedThisVolatileField(int flag) {
			if (this.flag == flag)
				return this.flag;
			return flag;
		}
	}

	int droppedComputedStaticImport(int b) {
		if (COMPUTED == b)
			return COMPUTED;
		return b;
	}

	int droppedConstantOfNonConstant(int b) {
		if (Holder.NEAR == b)
			return Holder.NEAR;
		return b;
	}

	int droppedQualifiedComputed(int b) {
		if (ClasspathFieldStability.COMPUTED == b)
			return ClasspathFieldStability.COMPUTED;
		return b;
	}

	int droppedStaticImportMutable(int b) {
		if (counter == b)
			return counter;
		return b;
	}

	Object intersectionMultiCatchParameter(Object t) {
		try {
			return t.toString();
		}
		catch (ClasspathMarkedFailureA | ClasspathMarkedFailureB e) {
			if (e == t)
				return e;
			return t;
		}
	}

	Object varArithmeticIntoObject(long y, int a) {
		final var b = y + 1;
		if (a == b)
			return a;
		return b;
	}
}