package com.etk2000.checkstyle.inputs.fieldsorting;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TimerTask;
import java.util.function.Supplier;

enum InputFieldSortingCleanEnum {
	ALPHA,
	BETA,
	GAMMA;

	static final int MAX = 10;
	static final int MIN = 1;
}

enum InputFieldSortingCleanEnumOuter {
	ALPHA,
	BETA;

	enum Inner {
		FIRST,
		SECOND
	}
}

enum InputFieldSortingCleanEnumSingle {
	ONLY_ONE
}

enum InputFieldSortingCleanEnumSortedShapes {
	/* c */ ALPHA,
	ZETA
}

enum InputFieldSortingCleanEnumSortedJavadoc {
	/**
	 * alpha.
	 */
	ALPHA,
	/**
	 * zeta.
	 */
	ZETA
}

enum InputFieldSortingCleanEnumSortedAnnotationForms {
	@Deprecated
	ALPHA,
	@SuppressWarnings("/* not a comment */")
	BETA,
	@SuppressWarnings({"a", "b"})
	GAMMA,
	@SuppressWarnings(value = "unused")
	ZETA
}

enum InputFieldSortingCleanEnumSortedNestedTypeAfterTerminator {
	ALPHA,
	ZETA;

	interface Marker {
	}
}

enum InputFieldSortingCleanEnumSortedConstantBodies {
	ALPHA {
		// a note
	},
	ZETA {
		// z note
	}
}

enum InputFieldSortingCleanEnumWithBodies {
	ADD {
		@Override
		int apply(int a, int b) {
			return a + b;
		}
	},
	SUBTRACT {
		@Override
		int apply(int a, int b) {
			return a - b;
		}
	};

	abstract int apply(int a, int b);
}

enum InputFieldSortingCleanEnumWithMembers {
	APPLE("red"),
	BANANA("yellow"),
	CHERRY("red");

	final String color;

	InputFieldSortingCleanEnumWithMembers(String color) {
		this.color = color;
	}

	String getColor() {
		return color;
	}
}

enum InputFieldSortingCleanEnumWithSeparators {
	ALPHA,

	// Beta is the second letter
	BETA,

	@Deprecated
	GAMMA
}

enum InputFieldSortingCleanEnumWithTrailingComments {
	ALPHA, // first
	BETA; /* last */

	static final int MAX = 10;
}

enum InputFieldSortingCleanEnumWithHeaderComment { // note
	ALPHA,
	BETA
}

enum InputFieldSortingCleanEnumWithAnnotationComment {
	@Deprecated
	// note
	ALPHA,
	BETA
}

enum InputFieldSortingCleanEnumWithStructuralAnnotationArg {
	@SuppressWarnings("{ } , // /*")
	ALPHA,
	BETA
}

enum InputFieldSortingCleanEnumWithTextBlockArg {
	ALPHA("""
			x
			"""),
	BETA("""
			y
			""");

	InputFieldSortingCleanEnumWithTextBlockArg(String value) {
	}
}

class InputFieldSortingClean {
	enum InnerSorted {
		FIRST,
		SECOND,
		THIRD
	}

	static final int ALPHA = 1;
	static final int BETA = 2;
	static final long NOW = System.currentTimeMillis();
	static final long FUTURE = NOW + 1000;
	static final long PAST = NOW - 1000;
	static final String GAMMA = "g";
	static final Runnable STATIC_TASK = new Runnable() {
		@Override
		public void run() {
			System.out.println(GAMMA);
		}
	};

	static int delta;

	final int count = 0;
	final String name = "default";
	final Comparable<String> comparator = new Comparable<>() {
		@Override
		public int compareTo(String o) {
			return name.compareTo(o);
		}
	};
	final Runnable task = new Runnable() {
		@Override
		public void run() {
			System.out.println(name);
		}
	};

	final List<String> items;
	final Map<String, Integer> lookup;

	boolean active;
	byte flags;
	char letter;
	double ratio;
	double[] ratios;
	float scale;
	int index;
	int elements[];
	int[] indices;
	int[][] matrix;
	long timestamp;
	short code;
	java.util.concurrent.atomic.AtomicInteger counter;
	List<String> data;
	String label;
	String[] labels;

	InputFieldSortingClean(List<String> items, Map<String, Integer> lookup) {
		this.items = items;
		this.lookup = lookup;
	}
}

class InputFieldSortingCleanAnonAfterFieldTypeAgrees {
	final Object data = "x";
	final Runnable action = new Runnable() {
		@Override
		public void run() {
			System.out.println("hi");
		}
	};
}

class InputFieldSortingCleanAnonAfterFieldTypeOverridden {
	final Runnable data = () -> System.out.println("x");
	final Comparable<Integer> action = new Comparable<>() {
		@Override
		public int compareTo(Integer o) {
			return 0;
		}
	};
}

class InputFieldSortingCleanAnonBodyReferencesEarlierField {
	final Map<String, Object> data = new HashMap<>();
	final Runnable action = new Runnable() {
		@Override
		public void run() {
			data.clear();
		}
	};
}

class InputFieldSortingCleanAnonNestedGenerics {
	final Map<String, Object> data = new HashMap<>();
	final Object action = new HashMap<String, List<Integer>>() {
		@Override
		public void clear() {
			data.clear();
		}
	};
}

class InputFieldSortingCleanAnonCtorArgReadsEarlierPlain {
	final String label = "w";
	final Thread worker = new Thread(label) {
	};
}

class InputFieldSortingCleanAnonReadByLaterPlain {
	final Thread worker = new Thread() {
	};
	final String label = worker.getName();
}

class InputFieldSortingCleanAnonPairBodyForwardReference {
	final int count = 0;
	final Runnable alpha = new Runnable() {
		@Override
		public void run() {
			beta.run();
		}
	};
	final Runnable beta = new Runnable() {
		@Override
		public void run() {
			System.out.println("beta");
		}
	};
}

class InputFieldSortingCleanAnonPairCtorArgDependencyOverType {
	final TimerTask job = new TimerTask() {
		@Override
		public void run() {
		}
	};
	final Thread worker = new Thread(job) {
	};
}

class InputFieldSortingCleanAnonBodyReadsNonFinal {
	final String name = "x";
	final Runnable task = new Runnable() {
		@Override
		public void run() {
			++counter;
		}
	};

	int counter;
}

class InputFieldSortingCleanAnonChunks {
	final String label = "w";
	final Thread worker = new Thread() {
	};

	String note;
	Thread pending = new Thread() {
	};
}

class InputFieldSortingCleanAnonStatic {
	static final String LABEL = "w";
	static final Thread WORKER = new Thread() {
	};
	static final String WORKER_NAME = WORKER.getName();

	final Thread worker = new Thread() {
	};
}

class InputFieldSortingCleanAnonAfterSeveralPlains {
	final String alpha = "a";
	final String beta = "b";
	final Thread task = new Thread() {
	};
}

class InputFieldSortingCleanAnonEachReadByOwnPlain {
	final Runnable a = new Runnable() {
		@Override
		public void run() {
		}
	};
	final String ra = String.valueOf(a);
	final Runnable b = new Runnable() {
		@Override
		public void run() {
		}
	};
	final String rb = String.valueOf(b);
}

class InputFieldSortingCleanAnonTransitiveChain {
	final Thread worker = new Thread() {
	};
	final String label = worker.getName();
	final String name = label + "!";
}

class InputFieldSortingCleanAnonTransitiveThroughAnon {
	final Thread worker = new Thread() {
	};
	final Thread helper = new Thread(worker) {
	};
	final String label = helper.getName();
}

class InputFieldSortingCleanAnonFreePlainFirst {
	final String name = "n";
	final Thread worker = new Thread() {
	};
	final String label = worker.getName();
}

class InputFieldSortingCleanAnonOverridesAnnotation {
	@Deprecated
	final Runnable alpha = () -> System.out.println("a");
	final Runnable beta = new Thread() {
	};
}

class InputFieldSortingCleanAnonOverridesName {
	final Runnable beta = () -> System.out.println("b");
	final Runnable alpha = new Thread() {
	};
}

class InputFieldSortingCleanAnonBoundaries {
	final Object lock = new Object();
	final Runnable hook = () -> System.out.println("h");
	final Runnable printer = System.out::println;
	final String label = "w";
}

class InputFieldSortingCleanAnonMultiVarPlainFirst {
	final Object label = "w", task = new Thread() {
	};
}

class InputFieldSortingCleanAnonMultiVarReadByPlain {
	final Object label = "w", task = new Thread() {
	};
	final String name = String.valueOf(task);
}

@SuppressWarnings("FieldSorting")
class InputFieldSortingCleanAnonSuppressed {
	final Thread worker = new Thread() {
	};
	final String label = "w";
}

class InputFieldSortingCleanAnonConstructionTimeReadOverridesName {
	final Object beta = new Object() {
	};
	final Object alpha = new Object() {
		final String snapshot = String.valueOf(beta);
	};
}

class InputFieldSortingCleanAnonConstructionTimeReads {
	static final String LABEL = "w";
	static final Object STATIC_FIELD_HOLDER = new Object() {
		static final String COPY = LABEL;
	};
	static final Object STATIC_INIT_HOLDER = new Object() {
		static {
			System.out.println(LABEL);
		}
	};

	final String label = "w";
	final Object fieldHolder = new Object() {
		final String copy = label;
	};
	final Object initHolder = new Object() {
		final int seed = 1;

		{
			System.out.println(label);
		}
	};
	final Object lambdaHolder = new Object() {
		final Supplier<String> copy = () -> label;
	};
	final Object nestedHolder = new Object() {
		final Object inner = new Object() {
			final String copy = label;
		};
	};
}

class InputFieldSortingCleanAnonShadowRemovesLaterChunkDependency {
	final Object holder = new Object() {
		final long counter = 1;
		final long seed = counter;
	};

	long counter;
}

class InputFieldSortingCleanAnonShadowedMemberAfterField {
	final String label = "w";
	final Object holder = new Object() {
		final String label = "inner";
		final String copy = label;
	};
}

class InputFieldSortingCleanAnonMultiVarAllReadersViaSibling {
	final Object anon = new Object() {
	};
	final int a = anon.hashCode(), b = a + 1;
}

@SuppressWarnings("FieldSorting")
enum InputFieldSortingCleanSuppressedEnum {
	ZEBRA,
	ALPHA
}

@SuppressWarnings({"FieldSorting"})
enum InputFieldSortingCleanSuppressedArrayEnum {
	ZEBRA,
	ALPHA
}

@SuppressWarnings({"FieldSorting", "unused"})
enum InputFieldSortingCleanSuppressedMixedEnum {
	ZEBRA,
	ALPHA
}

@SuppressWarnings("FieldSorting")
class InputFieldSortingCleanSuppressedClass {
	static String z;
	static int a;
	String name;
	int count;
}

@SuppressWarnings({"unused", "FieldSorting"})
enum InputFieldSortingCleanSuppressedKeySecond {
	ZEBRA,
	ALPHA
}

class InputFieldSortingCleanSuppressedOuter {
	@SuppressWarnings("FieldSorting")
	enum Inner {
		ZEBRA,
		ALPHA
	}
}

@SuppressWarnings(value = "FieldSorting")
enum InputFieldSortingCleanSuppressedExplicitValue {
	ZEBRA,
	ALPHA
}

@SuppressWarnings(value = {"FieldSorting"})
enum InputFieldSortingCleanSuppressedExplicitValueArray {
	ZEBRA,
	ALPHA
}

@SuppressWarnings(value = {"FieldSorting", "unused"})
enum InputFieldSortingCleanSuppressedExplicitValueMixed {
	ZEBRA,
	ALPHA
}

@SuppressWarnings(value = {"unused", "FieldSorting"})
enum InputFieldSortingCleanSuppressedExplicitValueMixedSecond {
	ZEBRA,
	ALPHA
}

@java.lang.SuppressWarnings("FieldSorting")
enum InputFieldSortingCleanSuppressedQualified {
	ZEBRA,
	ALPHA
}

enum InputFieldSortingCleanSuppressedConstantBody {
	@SuppressWarnings("FieldSorting")
	INSTANCE {
		String name;
		int count;
	}
}