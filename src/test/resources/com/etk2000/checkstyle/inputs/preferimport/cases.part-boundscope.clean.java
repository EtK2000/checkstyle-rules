package com.etk2000.checkstyle.inputs.preferimport;

import java.util.Map.Entry;

enum InputPreferImportEnumImplicitSupertypeLoadableClean {
	ONLY;

	com.etk2000.checkstyle.testhelpers.EnumDesc desc;
}

class InputPreferImportShadowAnnotationTypeClean {
	@interface Map {}

	java.util.Map<String, Integer> field;
}

class InputPreferImportShadowEnumTypeClean {
	enum Map { A }

	java.util.Map<String, Integer> field;
}

class InputPreferImportShadowInterfaceTypeClean {
	interface List {}

	java.util.List<String> field;
}

class InputPreferImportShadowNestedTypeClean {
	static final class List {}

	java.util.List<String> field;
}

class InputPreferImportShadowRecordTypeClean {
	record List() {}

	java.util.List<String> field;
}

class InputPreferImportShadowTypeParamClean<List> {
	java.util.List<String> field;
}

class InputPreferImportObscureBoundaryTypeParameterIsNotVariableClean {
	<Integer> int max() {
		return java.lang.Integer.MAX_VALUE;
	}
}

class Stack {}

class InputPreferImportBoundScopeTopLevelSiblingClean {
	java.util.Stack<String> stack;
}

class InputPreferImportBoundScopeOwnEnclosingTypeClean {
	static class Vector {
		java.util.Vector<String> self;
	}
}

class InputPreferImportBoundScopeOuterMemberBeatsImportClean {
	static class Middle {
		static class Entry {}

		static class Inner {
			java.util.Map.Entry<String, String> pair;
		}
	}

	Entry imported;
}

class InputPreferImportBoundScopeLocalClassClean {
	Object local(Object arg) {
		class Optional {}

		return (java.util.Optional<?>) arg;
	}
}

class InputPreferImportBoundScopeLocalClassOwnNameClean {
	Object local() {
		class Optional {
			java.util.Optional<String> self;
		}

		return new Optional();
	}
}

class InputPreferImportBoundScopeLocalClassOwnAnnotationClean {
	void local() {
		@java.lang.Deprecated
		class Deprecated {}

		new Deprecated().hashCode();
	}
}

class InputPreferImportBoundScopeEnumConstantBodyMemberClean {
	enum Kind {
		VALUE {
			class Random {}

			java.util.Random random;
		}
	}
}

class InputPreferImportBoundScopeNewestJavaLangNameClean {
	com.foo.ScopedValue scoped;
}

class InputPreferImportBoundScopeAnonymousMemberClean {
	Object anonymous = new Object() {
		class Random {}

		java.util.Random random;
	};
}

class InputPreferImportBoundScopeMethodTypeParameterClean {
	<Date> void method(java.util.Date date) {}
}

class InputPreferImportBoundScopeConstructorTypeParameterClean {
	<BitSet> InputPreferImportBoundScopeConstructorTypeParameterClean(java.util.BitSet bits) {}
}

record InputPreferImportBoundScopeRecordTypeParameterClean<Currency>(java.util.Currency currency) {}

record InputPreferImportBoundScopeRecordComponentMemberTypeClean(java.lang.String text) {
	static class String {}
}

record InputPreferImportBoundScopeRecordComponentAnnotationMemberTypeClean(@java.lang.Deprecated int value) {
	@interface Deprecated {}
}

interface InputPreferImportBoundScopeRecordComponentPassedDownHolder {
	class Entry {}
}

record InputPreferImportBoundScopeRecordComponentPassedDownMemberClean(java.util.Map.Entry<String, String> entry) implements InputPreferImportBoundScopeRecordComponentPassedDownHolder {}

interface InputPreferImportBoundScopeInterfaceTypeParameterClean<UUID> {
	java.util.UUID id();
}

abstract class InputPreferImportBoundScopeClassHeaderTypeParameterClean<Calendar> implements Comparable<java.util.Calendar> {}

@java.lang.Deprecated
class InputPreferImportBoundScopeClassTypeParameterOwnAnnotationClean<Deprecated> {}

class InputPreferImportBoundScopeMethodTypeParameterOwnAnnotationClean {
	@java.lang.Deprecated
	<Deprecated> void method() {}
}

class InputPreferImportBoundScopeMemberAnnotationInGenericClassClean<Deprecated> {
	@java.lang.Deprecated
	void method() {}
}

class InputPreferImportBoundScopePassedDownMemberClean {
	static class Base {
		static class Scanner {}
	}

	static class Derived extends Base {
		java.util.Scanner scanner;
	}
}

class InputPreferImportBoundScopeAmbiguousSameFileMemberClean {
	interface First {
		class LinkedList {}
	}

	interface Second {
		class LinkedList {}
	}

	static class Both implements First, Second {
		java.util.LinkedList<String> names;

		java.util.LinkedList<String> copy() {
			return names;
		}
	}
}

class InputPreferImportBoundScopeClassLiteralClean {
	static class Properties {}

	Object type = java.util.Properties.class;
}

class InputPreferImportBoundScopeJavaLangTypeClean {
	com.foo.Thread thread;
}

class InputPreferImportBoundScopeJavaLangExpressionClean {
	Object type = java.awt.geom.Point2D.Double.class;

	double distance() {
		return java.awt.geom.Point2D.Double.distance(0, 0, 3, 4);
	}
}