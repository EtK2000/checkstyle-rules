package com.etk2000.checkstyle.inputs.preferimport;

import static java.awt.geom.Point2D.Double;

import com.etk2000.checkstyle.testhelpers.ClasspathLinkedEntryMap;
import com.etk2000.checkstyle.testhelpers.ClasspathMemberTypes;
import com.etk2000.checkstyle.testhelpers.ClasspathThreadFuture;
import com.etk2000.checkstyle.testhelpers.ClasspathThreadRunnableFuture;

import java.lang.Thread.State;
import java.security.KeyStore.Entry;
import java.util.HashMap;
import java.util.concurrent.Future;
import java.util.concurrent.FutureTask;

class InputPreferImportEnumImplicitSupertypeClean {
	enum Color {
		RED {
			com.example.EnumDesc constantDesc;
		};

		interface Shape {
			com.example.EnumDesc desc();
		}

		static class Holder {
			com.example.EnumDesc desc;
		}

		com.example.EnumDesc desc;

		void m() {
			class Local {
				com.example.EnumDesc desc;
			}
		}
	}
}

class InputPreferImportInheritedMemberTypeAccessClean {
	static class Sub extends ClasspathMemberTypes {
		java.lang.Short protectedMember;
	}
}

class InputPreferImportInheritedMemberTypeAmbiguousSameFileAndClasspathClean {
	interface Local {
		class State {}
	}

	abstract static class Mixed extends Thread implements Local {
		java.lang.Thread.State state;
	}
}

class InputPreferImportInheritedMemberTypeAmbiguousClean {
	abstract static class DifferentDepth extends ClasspathThreadRunnableFuture {
		java.lang.Thread.State state;
	}

	abstract static class SameDepth extends ClasspathThreadFuture {
		abstract static class NestedHeader implements Comparable<java.lang.Thread.State> {}

		java.lang.Thread.State state;

		Object classLiteral() {
			return java.lang.Thread.State.class;
		}

		Object constant() {
			return java.lang.Thread.State.NEW;
		}

		Object local() {
			class Local {
				java.lang.Thread.State state;
			}

			return new Local();
		}
	}

	State used() {
		return null;
	}
}

class InputPreferImportInheritedMemberTypeInaccessibleHiderOtherPathClean {
	static class Linked extends ClasspathLinkedEntryMap<String, String> {
		java.security.KeyStore.Entry entry;
	}

	static class Plain extends HashMap<String, String> {
		java.security.KeyStore.Entry entry;
	}

	Entry used() {
		return null;
	}
}

class InputPreferImportInheritedMemberTypeExpressionPositionsClean {
	abstract static class Task implements Future<String> {
		Object classLiteral() {
			return java.lang.Thread.State.class;
		}

		Object field() {
			return java.lang.Thread.State.NEW;
		}
	}
}

class InputPreferImportInheritedMemberTypeTypePositionsClean {
	abstract static class Implements implements Future<String> {
		java.lang.Thread.State state;
	}

	static class Leaf extends Middle {
		java.lang.Thread.State state;
	}

	static class Middle extends FutureTask<String> {
		Middle() {
			super(() -> "");
		}
	}

	abstract static class Task implements Future<String> {
		abstract static class Header implements Comparable<java.lang.Thread.State> {}

		static class Nested {
			java.lang.Thread.State state;
		}
	}

	abstract static class Worker extends Thread implements Future<String> {
		java.lang.Thread.State state;
	}

	Object anonymous() {
		return new FutureTask<String>(() -> "") {
			java.lang.Thread.State state;
		};
	}
}

class InputPreferImportInheritedMemberTypeStaticImportedSupertypeClean {
	static class Shape extends Double {
		java.lang.Float value;
	}
}