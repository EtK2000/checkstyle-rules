package com.etk2000.checkstyle.inputs.jitinefficiency;

import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

class InputJitInefficiencyClean {
	enum Color {
		BLUE,
		GREEN,
		RED
	}

	record Rule(Pattern separator, String label) {}

	static class Log {
		void append(String s) {
			System.out.println(s);
		}
	}

	static class Splitter<T> {
		static <T> Splitter<T> on(T separator) {
			System.out.println(separator);
			return new Splitter<>();
		}

		String[] split(String row) {
			return new String[]{row};
		}
	}

	private static final Color[] CACHED_VALUES = Color.values();
	private static final Pattern P = Pattern.compile("\\d+");
	private static final Pattern STATIC_INIT_PATTERN;
	private static StringBuffer SHARED_BUFFER;

	static {
		STATIC_INIT_PATTERN = Pattern.compile("[a-z]+");
	}

	private final StringBuffer sharedBuffer = new StringBuffer();
	private final Pattern instancePattern;
	private Integer fieldTotal;

	{
		instancePattern = Pattern.compile("[A-Z]+");
	}

	void appendChained(StringBuilder sb, String key, String value) {
		sb.append(key).append('=').append(value);
		sb.append("plain");
	}

	// the receiver gate is affirmative: a call result is not provably a builder, so the concat is
	// not reported rather than reported and refused. Moved here from a skip-slice when the gate
	// changed, because a void `append` on a user class produced `out.append(a).append(b)`
	void appendCallReceiverIsClean() {
		buf().append("len=" + buf().length());
	}

	void appendIndexedBuilderReceiverIsClean(StringBuilder[] bufs, String a, String b) {
		// an array element is not one of the receiver shapes the gate proves, so it is not reported
		bufs[0].append(a + b);
	}

	void appendNonBuilderReceiverIsClean(Log out, String a, String b) {
		out.append(a + b);
	}

	void appendNumericAddIsClean(StringBuilder sb, int a, int b) {
		sb.append(a + b);
	}

	void appendTextBlockIsClean(StringBuilder sb) {
		sb.append("""prefix""" + 42);
	}

	Object newNonBoxedTypeIsClean() {
		return new Foo(42);
	}

	Object newStringBufferInputStreamIsClean(byte[] bytes) {
		return new StringBufferInputStream(bytes);
	}

	String newStringComplexArgIsClean() {
		return new String(getValue());
	}

	String newStringEmptyArgIsClean() {
		return new String();
	}

	void boxedFactories() {
		final var a = Integer.valueOf(42);
		final var b = Long.valueOf(100L);
		final var c = Boolean.TRUE;
		final var d = Boolean.FALSE;
		final var e = Boolean.valueOf(false);
		final var f = Double.valueOf(3.14);
		final var g = Float.valueOf(1.5f);
		final var h = Short.valueOf((short) 1);
		final var i = Byte.valueOf((byte) 1);
		final var j = Character.valueOf('c');
		System.out.println(a + " " + b + " " + c + " " + d + " " + e + " " + f + " " + g + " " + h + " " + i + " " + j);
	}

	void boxedParseAndArrays() {
		final var n = Long.parseLong("100");
		final var arr = new Integer[5];
		final var multi = new String[3][];
		System.out.println(n + arr.length + multi.length);
	}

	StringBuffer fieldAssignBufferIsClean() {
		SHARED_BUFFER = new StringBuffer();
		return SHARED_BUFFER;
	}

	StringBuffer fieldInitBufferIsClean() {
		return sharedBuffer;
	}

	void boxedFieldAccumulatedInLoopIsClean(int n) {
		for (var i = 0; i < n; ++i)
			fieldTotal += 1;
		System.out.println(fieldTotal);
	}

	void boxedForInitAccumulatedInLoopIsClean(int n) {
		for (Integer i = 0; i < n; ++i)
			System.out.println(i);
	}

	void mapValuesInLoopIsClean(Map<String, Integer> map, int n) {
		for (var i = 0; i < n; ++i)
			System.out.println(map.values().size());
	}

	void matcherMatchesInLoopIsClean(Matcher matcher, int n) {
		for (var i = 0; i < n; ++i)
			System.out.println(matcher.matches());
	}

	String newStringFromByteArrayIsClean(byte[] data) {
		return new String(data);
	}

	void finalBoxedNotModified() {
		final var fixed = compute();
		System.out.println(fixed);
	}

	void iteratorWhileWithRemove(List<String> list) {
		final var it = list.iterator();
		while (it.hasNext()) {
			final var x = it.next();
			if (x.isEmpty())
				it.remove();
		}
	}

	void keySetWithoutGet(Map<String, Integer> map) {
		for (var key : map.keySet())
			System.out.println(key);
	}

	void nestedAnonymousClassNoInit() {
		final var list = new ArrayList<String>() {
			void extra() {
				add("a");
			}
		};
		System.out.println(list);
	}

	void noEmptyStringConcat(int x) {
		final var s = String.valueOf(x);
		final var t = "label: " + x;
		final var u = " " + x;
		System.out.println(s + t + u);
	}

	void plainStringValueAndCharsetCtor(byte[] data) {
		final var s = "hello";
		final var copy = s;
		final var multi = new String(data, java.nio.charset.StandardCharsets.UTF_8);
		System.out.println(copy + multi);
	}

	void primitiveAccumulator(List<Long> nums) {
		var sum = 0L;
		for (var v : nums)
			sum += v;
		System.out.println(sum);
	}

	void regexCachedOutsideLoop(List<String> lines) {
		for (var line : lines) {
			if (P.matcher(line).matches())
				System.out.println(line);
		}
	}

	void regexOutsideLoop(String s) {
		final var ok = s.matches("\\d+");
		System.out.println(ok);
	}

	void stringConcatOutsideLoop() {
		var s = "a";
		s += "b";
		System.out.println(s);
	}

	void toArrayHexZero(List<String> list) {
		final var a = list.toArray(new String[0x0]);
		System.out.println(a.length);
	}

	void toArrayZero(List<String> list) {
		final var a = list.toArray(new String[0]);
		final var b = list.toArray(String[]::new);
		final var c = list.toArray(new String[0][]);
		System.out.println(a.length + b.length + c.length);
	}

	void useEntrySet(Map<String, Integer> map) {
		for (var entry : map.entrySet())
			System.out.println(entry.getKey() + entry.getValue());
	}

	void useEnhancedFor(List<String> list) {
		for (var x : list)
			System.out.println(x);
	}

	void valuesCachedToLocal() {
		final var values = Color.values();
		for (var i = 0; i < values.length; ++i)
			System.out.println(values[i]);
	}

	void valuesOutsideLoop() {
		final var arr = Color.values();
		System.out.println(arr.length);
	}

	void booleanAccumulatorIsClean() {
		Boolean flag = false;
		for (var i = 0; i < 10; ++i)
			flag = !flag;
		System.out.println(flag);
	}

	void characterAccumulatorIsClean() {
		Character c = 'a';
		for (var i = 0; i < 5; ++i)
			c = (char) (c + 1);
		System.out.println(c);
	}

	void enumValuesInForInit() {
		for (var i = Color.values().length - 1; i >= 0; --i)
			System.out.println(i);
	}

	void splitInForEachIterable(String csv) {
		for (var part : csv.split("\\s+"))
			System.out.println(part);
	}

	void mapKeySetGetDifferentKey(java.util.Map<String, Integer> map, String otherKey) {
		for (var key : map.keySet())
			System.out.println(key + map.get(otherKey));
	}

	void mapKeySetGetDifferentMap(java.util.Map<String, Integer> map, java.util.Map<String, Integer> other) {
		for (var key : map.keySet())
			System.out.println(key + other.get(key));
	}

	void iteratorWhileWithListIteratorMethod(java.util.ListIterator<String> it) {
		while (it.hasNext()) {
			final var x = it.next();
			it.set(x.toUpperCase());
		}
	}

	void appendOnStringBufferIsClean(StringBuffer buf, String x, String y) {
		buf.append(x).append(y);
	}

	void anonymousClassNonCollectionWithInit() {
		final var r = new Runnable() {
			{
				System.out.println("setup");
			}

			@Override
			public void run() {
			}
		};
		r.run();
	}

	void uppercaseReceiverNotString() {
		System.out.println(java.util.regex.Pattern.matches("\\d+", "x"));
	}

	void noArgRegexMethodOnString() {
		final var s = "x".toUpperCase();
		System.out.println(s);
	}

	void appendChainedDifferentReceiverIsClean(StringBuilder a, StringBuilder b, String value) {
		a.append(value);
		b.append(value);
	}

	void regexInLambdaInsideLoop(java.util.List<String> lines) {
		for (var line : lines) {
			final Runnable r = () -> System.out.println(line.matches("\\d+"));
			r.run();
		}
	}

	void regexInAnonymousClassInsideLoop(java.util.List<String> lines) {
		for (var line : lines) {
			System.out.println(new Object() {
				@Override
				public String toString() {
					return Boolean.toString(line.matches("\\d+"));
				}
			});
		}
	}

	void multiDimSizedToArrayIsClean(List<String> list) {
		final var multi = list.toArray(new String[5][3]);
		System.out.println(multi.length);
	}

	void assignWithoutSelfReadIsClean(int n, Integer source) {
		Integer x = 0;
		for (var i = 0; i < n; ++i)
			x = source;
		System.out.println(x);
	}

	void byteAccumulatorClean(byte b) {
		final Byte fixed = b;
		for (var i = 0; i < 5; ++i)
			System.out.println(fixed);
	}

	void shortAccumulatorClean(short s) {
		final Short fixed = s;
		for (var i = 0; i < 5; ++i)
			System.out.println(fixed);
	}

	void appendConcatOnResolvedResourceReceiverIsClean(String value) throws Exception {
		try (var writer = new java.io.CharArrayWriter()) {
			writer.append(value + "!");
		}
	}

	void matchesAndReplaceAllArityProvesANonStringReceiver() throws Exception {
		try (var tokenizer = InputJitInefficiencyTokenizerFactory.make()) {
			for (var i = 0; i < 3; ++i) {
				tokenizer.matches();
				tokenizer.replaceAll("\\s+");
			}
		}
	}

	void matcherFromPatternInLoopIsClean(List<String> rows) {
		for (var row : rows) {
			final var matcher = P.matcher(row);
			if (matcher.matches())
				System.out.println(matcher.replaceAll(""));
		}
	}

	void otherPatternFactoriesAreClean() {
		System.out.println(DateTimeFormatter.ofLocalizedPattern("yMMM"));
		System.out.println(Pattern.quote("a.b"));
	}

	void regexInLoopOnCompiledUnprovenArgumentIsClean(com.nonexistent.Config config, List<String> rows) {
		final var pattern = Pattern.compile(config.regex());
		for (var row : rows)
			System.out.println(pattern.split(row).length);
	}

	void regexInLoopOnForEachReceiverIsClean(List<Pattern> patterns, Pattern[] others, String row) {
		for (var pattern : patterns)
			System.out.println(pattern.split(row).length);
		for (var other : others)
			System.out.println(other.split(row).length);
	}

	void regexInLoopOnGenericReceiverWithAnUnprovenArgumentIsClean(List<String> rows) {
		final var splitter = Splitter.on("x");
		for (var row : rows)
			System.out.println(splitter.split(row).length);
	}

	void regexInLoopOnPathMatcherReceiverIsClean(List<Path> paths) {
		final var matcher = FileSystems.getDefault().getPathMatcher("glob:*.java");
		for (var path : paths)
			System.out.println(matcher.matches(path));
	}

	void regexInLoopOnPatternVariableReceiverIsClean(Object o, List<String> rows) {
		if (o instanceof Pattern pattern) {
			for (var row : rows)
				System.out.println(pattern.split(row).length);
		}
		if (o instanceof Rule(var separator, var label)) {
			for (var row : rows)
				System.out.println(label + separator.split(row).length);
		}
	}

	void regexInLoopOnReceiverReusingAPatternVariablesNameIsClean(Object o, String separator, List<String> rows) {
		if (o instanceof String text)
			System.out.println(text);
		final var text = Pattern.compile(separator);
		for (var row : rows)
			System.out.println(text.split(row).length);
	}

	void regexInLoopOnReceiverFromAnExpressionIsClean(Object o, Pattern[] patterns, boolean first, List<String> rows) {
		final var cast = (Pattern) o;
		final var element = patterns[0];
		final var chosen = first ? cast : element;
		for (var row : rows) {
			System.out.println(cast.split(row).length);
			System.out.println(element.split(row).length);
			System.out.println(chosen.split(row).length);
		}
	}

	void regexInLoopOnResolvedResourceReceiverIsClean() throws Exception {
		try (var tokenizer = new InputJitInefficiencyTokenizer()) {
			for (var i = 0; i < 3; ++i)
				tokenizer.split("\\s+");
		}
	}

	void regexInLoopOnSameFileMethodReceiverIsClean(List<String> rows, String separator) {
		final var bare = compiled(separator);
		final var qualified = this.compiled(separator);
		for (var row : rows) {
			System.out.println(bare.split(row).length);
			System.out.println(qualified.split(row).length);
		}
	}

	void regexInLoopOnSameFileResourceReceiverIsClean(List<String> rows) {
		try (var tokenizer = InputJitInefficiencyTokenizer.open()) {
			for (var row : rows) {
				tokenizer.split(row);
				System.out.println(tokenizer.replaceAll("\\s+", row));
			}
		}
	}

	void regexInLoopOnStaticFactoryReceiverIsClean(List<String> rows, String separator) {
		final var pattern = Pattern.compile(separator);
		final var copy = pattern;
		for (var row : rows) {
			System.out.println(pattern.split(row).length);
			System.out.println(pattern.split(row, 2).length);
			System.out.println(copy.split(row).length);
		}
	}

	void regexInLoopOnTypedLambdaParameterIsClean(List<String> rows) {
		final var byParts = Comparator.comparing((Pattern pattern) -> {
			var parts = 0;
			for (var row : rows)
				parts += pattern.split(row).length;
			return parts;
		});
		System.out.println(byParts);
	}

	void regexInLoopOnUntypedLambdaParameterIsClean(List<String> rows) {
		final Consumer<Pattern> naked = pattern -> {
			for (var row : rows)
				System.out.println(pattern.split(row).length);
		};
		final Consumer<Pattern> annotated = (@Deprecated var pattern) -> {
			for (var row : rows)
				System.out.println(pattern.split(row).length);
		};
		System.out.println(naked.andThen(annotated));
	}

	void regexInLoopOnWrittenTypeReceiverIsClean(com.nonexistent.Tokenizer tokenizer, List<String> rows) {
		for (var row : rows) {
			tokenizer.split(row);
			System.out.println(instancePattern.split(row).length);
		}
	}

	void splitCharLiteralArgumentProvesANonStringReceiver() throws Exception {
		try (var tokenizer = InputJitInefficiencyTokenizerFactory.make()) {
			for (var i = 0; i < 3; ++i)
				tokenizer.split(',');
		}
	}

	void splitFastPathEscapedBackslash(String s) {
		for (var i = 0; i < 10; ++i)
			System.out.println(s.split("\\\\").length);
	}

	void splitFastPathEscapedDot(String s) {
		for (var i = 0; i < 10; ++i)
			System.out.println(s.split("\\.").length);
	}

	void splitFastPathInDoWhile(String s) {
		var i = 0;
		do {
			System.out.println(s.split(",").length);
			++i;
		}
		while (i < 5);
	}

	void splitFastPathInForCondition(String s) {
		for (var i = 0; s.split(",").length > i; ++i)
			System.out.println(i);
	}

	void splitFastPathInForIterator(String s) {
		for (var i = 0; i < 10; s = s.split(",")[0])
			System.out.println(i);
	}

	void splitFastPathInLoopInsideLambda(List<String> lines) {
		final Runnable r = () -> {
			for (var line : lines)
				System.out.println(line.split(",").length);
		};
		r.run();
	}

	void splitFastPathInWhile(String s, int n) {
		var i = 0;
		while (i < n) {
			System.out.println(s.split(",").length);
			++i;
		}
	}

	void splitFastPathNonAsciiLetter(String s) {
		for (var i = 0; i < 10; ++i)
			System.out.println(s.split("é").length);
	}

	void splitFastPathOctalEscapeComma(String s) {
		for (var i = 0; i < 10; ++i)
			System.out.println(s.split("\54").length);
	}

	void splitFastPathPlainComma(String s) {
		for (var i = 0; i < 10; ++i)
			System.out.println(s.split(",").length);
	}

	void splitFastPathStringLiteralReceiver(int n) {
		for (var i = 0; i < n; ++i)
			System.out.println("a,b".split(",").length);
	}

	void splitFastPathTabEscape(String s) {
		for (var i = 0; i < 10; ++i)
			System.out.println(s.split("\t").length);
	}

	void splitFastPathUnresolvableResourceReceiver() throws Exception {
		try (var tokenizer = InputJitInefficiencyCleanTokenizerFactory.make()) {
			for (var i = 0; i < 3; ++i)
				tokenizer.split(",");
		}
	}

	void splitFastPathVarReceiverInForEachBody(List<String> lines) {
		for (var line : lines)
			System.out.println(line.split(",").length);
	}

	void splitFastPathWithLimit(String s) {
		for (var i = 0; i < 10; ++i)
			System.out.println(s.split(",", 2).length);
	}

	void splitSlowRegexInLambdaInsideLoop(List<String> lines) {
		for (var line : lines) {
			final Runnable r = () -> System.out.println(line.split("\\s+").length);
			r.run();
		}
	}

	void splitThreeArgumentsProveANonStringReceiver() throws Exception {
		try (var tokenizer = InputJitInefficiencyTokenizerFactory.make()) {
			for (var i = 0; i < 3; ++i)
				tokenizer.split(",", 2, 3);
		}
	}

	void splitZeroArgumentsProveANonStringReceiver() throws Exception {
		try (var tokenizer = InputJitInefficiencyTokenizerFactory.make()) {
			for (var i = 0; i < 3; ++i)
				tokenizer.split();
		}
	}

	private StringBuilder buf() {
		return new StringBuilder();
	}

	private Pattern compiled(String separator) {
		return Pattern.compile(separator);
	}

	private Long compute() {
		return 0L;
	}
}

class InputJitInefficiencyAnonymousThisOuter {
	// `this` inside an anonymous body names that body, not the class around it. Resolving the
	// field against the enclosing class typed a void-returning append as a builder and emitted
	// `this.sb.append(a).append(b)`, which fails with "void cannot be dereferenced"
	private final StringBuilder sb = new StringBuilder();

	Runnable make(String a, String b) {
		return new Runnable() {
			private final InputJitInefficiencySuperReceiverBase.Sink sb
					= new InputJitInefficiencySuperReceiverBase.Sink();

			@Override
			public void run() {
				this.sb.append(a + b);
			}
		};
	}

	StringBuilder own() {
		return sb;
	}
}

class InputJitInefficiencyAnonymousSuperBase {
	protected final InputJitInefficiencySuperReceiverBase.Sink sb = new InputJitInefficiencySuperReceiverBase.Sink();

	void go(String a, String b) {
		System.out.println(a + b);
	}
}

class InputJitInefficiencyAnonymousSuperOuter extends InputJitInefficiencySuperBuilderBase {
	// `super.sb` inside the anonymous body reads the type it extends, not this class's supertype.
	// Reading the outer one typed a void-returning Sink.append as a builder and emitted
	// `super.sb.append(a).append(b)`, which fails with "void cannot be dereferenced"
	InputJitInefficiencyAnonymousSuperBase make() {
		return new InputJitInefficiencyAnonymousSuperBase() {
			@Override
			void go(String a, String b) {
				super.sb.append(a + b);
			}
		};
	}
}

class InputJitInefficiencySuperBuilderBase {
	protected final StringBuilder sb = new StringBuilder();
}

class InputJitInefficiencyUnboundReceiverClean extends InputJitInefficiencyUnboundReceiverOffFileStandIn {
	// `holder` has no declaration this file can see, so its type is unknown. Only `this` reads its
	// fields off the enclosing class; letting an unresolved name share that path typed `holder.sb`
	// from the same-named field below and emitted `holder.sb.append(a).append(b)`
	private final StringBuilder sb = new StringBuilder();

	void unboundReceiverIsClean(String a, String b) {
		holder.sb.append(a + b);
	}

	StringBuilder own() {
		return sb;
	}
}

class InputJitInefficiencyEnumConstantSuperOuter extends InputJitInefficiencySuperBuilderBase {
	// an enum constant's body extends the enum, not this class, so `super.sb` names nothing here.
	// Reading the enclosing class's supertype emitted `super.sb.append(a).append(b)`, which fails
	// with "cannot find symbol: sb"
	enum E {
		A {
			@Override
			void go(String a, String b) {
				super.sb.append(a + b);
			}
		};

		final StringBuilder sb = new StringBuilder();

		void go(String a, String b) {
			System.out.println(a + b);
		}
	}
}

class InputJitInefficiencySuperReceiverBase {
	static class Sink {
		void append(String s) {
			System.out.println(s);
		}
	}

	protected final Sink sb = new Sink();
}

class InputJitInefficiencySuperReceiverClean extends InputJitInefficiencySuperReceiverBase {
	// `super.sb` is resolved on the supertype, so the subclass field shadowing it does not make a
	// non-builder look like a builder
	private final StringBuilder sb = new StringBuilder();

	void shadowedSuperReceiverIsClean(String a, String b) {
		super.sb.append(a + b);
	}

	void ownBuilderStillReads(String a) {
		System.out.println(sb.length() + a);
	}
}

class InputJitInefficiencyTokenizer implements AutoCloseable {
	static InputJitInefficiencyTokenizer open() {
		return new InputJitInefficiencyTokenizer();
	}

	@Override
	public void close() {
	}

	String replaceAll(String regex, String replacement) {
		return regex + replacement;
	}

	void split(String separator) {
		System.out.println(separator);
	}
}

class InputJitInefficiencyExplicitFormClean {
	static class SomeUnknownType {
		Object field;
	}

	int n;
	String f;

	void explicitArrayElementNonString(int n) {
		final var arr = new int[3];
		for (var i = 0; i < n; ++i)
			arr[i] = arr[i] + 1;
	}

	void explicitArrayRebindInRhsIsClean(List<String> list) {
		var arr = new String[3];
		arr[0] = "";
		for (var x : list)
			arr[0] = (arr = getArr())[0] + x;
	}

	void explicitCrossMethodScopedVarIsClean(List<String> list) {
		for (var x : list)
			s = s + x;
	}

	void explicitCrossMethodScopedVarSource() {
		final String s = "in source";
		System.out.println(s);
	}

	void explicitArrayLhsNotBare(int n) {
		final var arr = new String[3];
		for (var i = 0; i < n; ++i)
			arr[i] = arr[i].trim() + "!";
	}

	void explicitDifferentVar(int n) {
		String s = "";
		final var t = "x";
		for (var i = 0; i < n; ++i)
			s = t + i;
		System.out.println(s);
	}

	void explicitFieldNonString(int times) {
		this.n = 0;
		for (var i = 0; i < times; ++i)
			this.n = this.n + 1;
		System.out.println(this.n);
	}

	void explicitNonString(int times) {
		int n = 0;
		for (var i = 0; i < times; ++i)
			n = n + 1;
		System.out.println(n);
	}

	void explicitNotBare(List<String> list) {
		String s = "abc";
		for (var x : list)
			s = s.trim() + x;
		System.out.println(s);
	}

	void explicitOutsideLoop() {
		var s = "a";
		s = s + "b";
		System.out.println(s);
	}

	void explicitRhsMethodCall(int n) {
		String s = "";
		for (var i = 0; i < n; ++i)
			s = compute();
		System.out.println(s);
	}

	void explicitTernaryRhs(int n, boolean flag) {
		String s = "";
		for (var i = 0; i < n; ++i)
			s = flag ? s : "x";
		System.out.println(s);
	}

	void explicitLambdaInLoop(List<String> list) {
		for (var x : list) {
			final Runnable r = () -> {
				String t = "";
				t = t + x;
				System.out.println(t);
			};
			r.run();
		}
	}

	void explicitMethodCallArrayReceiverLhs(List<String> list) {
		for (var x : list)
			getArr()[0] = getArr()[0] + x;
	}

	void explicitMethodCallReceiverLhs(List<String> list) {
		for (var x : list)
			getSelf().f = getSelf().f + x;
	}

	void explicitUnresolvableMiddleSegment(SomeUnknownType obj, List<String> list) {
		for (var x : list)
			obj.field.value = obj.field.value + x;
	}

	void explicitVarFromUnknownMethod(List<String> list) {
		var result = list.get(0).toUpperCase();
		for (var x : list)
			result = result + x;
		System.out.println(result);
	}

	private String compute() {
		return "x";
	}

	private String[] getArr() {
		return new String[]{"a"};
	}

	private InputJitInefficiencyExplicitFormClean getSelf() {
		return this;
	}
}