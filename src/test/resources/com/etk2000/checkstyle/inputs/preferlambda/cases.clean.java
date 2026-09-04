package com.etk2000.checkstyle.inputs.preferlambda;

import com.etk2000.checkstyle.testhelpers.ClasspathBoundedSinksDiamond;
import com.etk2000.checkstyle.testhelpers.ClasspathGenericSam;
import com.etk2000.checkstyle.testhelpers.ClasspathMethodGenericDiamond;
import com.etk2000.checkstyle.testhelpers.ClasspathSealedDiamond;
import com.etk2000.checkstyle.testhelpers.ClasspathUseSiteSubstitutedDiamond;

import java.lang.annotation.Annotation;
import java.util.Iterator;
import java.util.function.Supplier;

class InputPreferLambdaClean {
	void abstractClass() {
		final var obj = new AbstractClass() {
			@Override
			public void doWork() {
				System.out.println("work");
			}
		};
	}

	void annotationType() {
		final var marker = new Override() {
			@Override
			public Class<? extends Annotation> annotationType() {
				return Override.class;
			}
		};
	}

	void boundedSinksDiamond() {
		final var sink = new ClasspathBoundedSinksDiamond<Integer, Integer>() {
			@Override
			public void m(Integer value) {
				System.out.println(value);
			}
		};
	}

	void complexAnonymous() {
		final var r = new Runnable() {
			int count;

			@Override
			public void run() {
				System.out.println(count);
			}
		};
	}

	void genericSam() {
		final var converter = new ClasspathGenericSam() {
			@Override
			public <T> T convert(Object raw) {
				return null;
			}
		};
	}

	void lambdas() {
		final Runnable r = () -> System.out.println("hello");
		final Supplier<String> s = () -> "world";
	}

	void methodGenericDiamond() {
		final var generic = new ClasspathMethodGenericDiamond() {
			@Override
			public <T> T m() {
				return null;
			}
		};
	}

	void methodReferenceToThis() {
		final Runnable r = new Runnable() {
			@Override
			public void run() {
				func(this);
			}
		};
	}

	void methodUsingSuper() {
		final Runnable r = new Runnable() {
			@Override
			public void run() {
				super.toString();
			}
		};
	}

	void nonFunctionalInterface() {
		final var it = new Iterator<String>() {
			@Override
			public boolean hasNext() {
				return false;
			}

			@Override
			public String next() {
				return null;
			}
		};
	}

	void sealedDiamond() {
		final var sealed = new ClasspathSealedDiamond() {
			@Override
			public String m() {
				return "";
			}
		};
	}

	void useSiteSubstitutedDiamond() {
		final var sink = new ClasspathUseSiteSubstitutedDiamond<String>() {
			@Override
			public void m(String value) {
				System.out.println(value);
			}
		};
	}
}

abstract class AbstractClass {
	abstract void doWork();
}