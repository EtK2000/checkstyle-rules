package com.etk2000.checkstyle.inputs.preferimport;

import com.etk2000.checkstyle.testhelpers.ClasspathGenericOuter;
import com.etk2000.checkstyle.testhelpers.ClasspathGenericOuter.Inner;

import java.io.IOException;
import java.io.Serializable;
import java.lang.annotation.ElementType;
import java.lang.annotation.Target;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.function.IntUnaryOperator;
import java.util.function.Supplier;

@SuppressWarnings("unused")
class InputPreferImportClean
		extends ArrayList<String>
		implements Serializable {
	@interface Ann {}

	static class Base {}

	static class Boom extends RuntimeException {}

	static class Chain {
		Chain java, lang, String;

		int valueOf(int i) {
			return i;
		}
	}

	static class Holder {
		Holder Integer;

		int parseInt(String s) {
			return s.length();
		}
	}

	interface Iface {}

	static class Impl implements InputPreferImportClean.Iface {}

	static class Inner {}

	static class Middle {
		static class Leaf {}

		Middle.Leaf leaf;
	}

	@interface SelfAnnotation {
		class N {}

		SelfAnnotation.N value();
	}

	enum SelfEnum {
		CONSTANT;

		class N {}

		SelfEnum.N value() {
			return null;
		}
	}

	interface SelfInterface {
		class N {}

		SelfInterface.N get();
	}

	record SelfRecord() {
		class N {}

		SelfRecord.N value() {
			return null;
		}
	}

	static class Sub extends InputPreferImportClean.Base {}

	List<String> field;
	List<? super Set> lowerBound;
	List<Map<String, Integer>> nested;
	List<InputPreferImportClean.Inner> selfQualified;
	List<?> unbounded;
	List<? extends Map> upperBound;
	Map<List, Set> multiArg;

	void castAndInstanceof(Object obj) {
		if (obj instanceof List)
			System.out.println((List<?>) obj);
	}

	@InputPreferImportClean.Ann
	InputPreferImportClean.Inner enclosingSelfReferences() throws InputPreferImportClean.Boom {
		return new InputPreferImportClean.Inner();
	}

	Chain get() {
		return null;
	}

	void impureReceivers(Holder[] arr, Object x) {
		System.out.println(arr[0].Integer.parseInt("1"));
		System.out.println(((Chain) x).java.lang.String.valueOf(1));
		System.out.println(get().java.lang.String.valueOf(1));
		final IntUnaryOperator op = ((Chain) x).java.lang.String::valueOf;
		System.out.println(op.applyAsInt(1));
	}

	List<String> method(Set<Integer> param)
			throws IOException {
		final var local = List.of("a");
		return local;
	}

	void nestedExpressionReceivers() {
		Map.Entry.comparingByKey();
		System.out.println(Map.Entry.class);
		final Runnable r = Map.Entry::comparingByKey;
		r.run();
	}

	void newAndWitness() {
		new ArrayList<Map>();
		this.<Map>pick();
	}

	<T> T pick() {
		return null;
	}
}

class InputPreferImportEnclosingTypeCollisionClean {
	static class java {
		static class lang {
			static class Runnable {
			}
		}

		java.lang.Runnable f;
	}

	static class com {
		static class etk2000 {
			static class checkstyle {
				static class testhelpers {
					static class ClasspathGenericOuter<T> {
						class Inner {
						}
					}
				}
			}
		}

		com.etk2000.checkstyle.testhelpers.ClasspathGenericOuter<String>.Inner collision;
	}
}

@SuppressWarnings("unused")
class InputPreferImportParameterisedQualifierClean {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	static class Box<V> {
		class Item {
			class Part {}

			void receiver(@Ann Box<V>.Item this) {}
		}

		Box<String>.Item self;
	}

	static class Chain {
		static class Mid<B> {
			class Leaf {}
		}

		Chain.Mid<String>.Leaf enclosingSelf;
	}

	static class Holder<V> {
		interface Iface {}

		static class Ex extends Exception {}

		static class Nested {}
	}

	class IfaceImpl implements Holder<String>.Iface {}

	record ItemRecord(Box<String>.Item item) {}

	class ItemSub extends Box<String>.Item {
		ItemSub(Box<String> box) {
			box.super();
		}
	}

	static class Pair<A> {
		class Item<B> {}
	}

	interface Sink {
		void m(Box<String>.Item item);
	}

	static class Tri<A> {
		class Mid<B> {
			class Leaf {}
		}
	}

	static class TriAll<A> {
		class Mid<B> {
			class Leaf<C> {}
		}
	}

	Box<String>.Item first, second;

	Box<String>.Item annotatedCast(Object obj) {
		return (@Ann Box<String>.Item) obj;
	}

	<T extends Box<String>.Item> void bounded(T value) {}

	Box<String>.Item cast(Object obj) {
		return (Box<String>.Item) obj;
	}

	List<Object> create(Box<String> box) {
		return List.of(
				new Box<String>().new Item(),
				box.new Item(),
				new Box<>().new Item(),
				new <String>Box<String>().new Item(),
				new Box<String>().new Item() {},
				new Box<String>.Item(),
				new Box<>.Item(),
				this.<Box<String>.Item>pick(),
				new ArrayList<Box<String>.Item>()
		);
	}

	Object generics(Object obj) {
		return (List<Box<String>.Item>) obj;
	}

	Runnable intersection(Object obj) {
		return (Box<String>.Item & Runnable) obj;
	}

	boolean isItem(Object obj) {
		return obj instanceof Box<?>.Item;
	}

	boolean isNamedItem(Object obj) {
		return obj instanceof Box<?>.Item item && item.hashCode() > 0;
	}

	<T> Box<T>.Item make() {
		return null;
	}

	<T> T pick() {
		return null;
	}

	List<Object> references() {
		return List.of(
				(Function<Box<String>.Item, String>) Box<String>.Item::toString,
				(Supplier<Box<String>.Item>) Box<String>.Item::new,
				(Supplier<List<Box<String>.Item>>) ArrayList::<Box<String>.Item>new
		);
	}

	Box<String>.Item returned() {
		return null;
	}

	void types(
			Box<String>.Item field,
			Box<String>.Item[] items,
			Box<String>.Item[][] grid,
			Box<? extends CharSequence>.Item bounded,
			Box<? super Integer>.Item lower,
			Box<List<String>>.Item nestedArg,
			Box<Box<String>.Item>.Item recursive,
			Box<String>.Item.Part part,
			Pair<String>.Item<Integer> ownerAndLast,
			Tri<String>.Mid<Integer>.Leaf ownerMiddle,
			TriAll<String>.Mid<Integer>.Leaf<Long> all,
			Holder<String>.Nested staticMember,
			ClasspathGenericOuter<String>.Inner imported,
			Inner importedMember,
			MissingOwner<String>.Inner unresolved,
			List<Box<String>.Item> args,
			List<? extends Box<String>.Item> upper,
			List<? super Box<String>.Item> lowerArg,
			@Deprecated Box<String>.Item deprecated,
			Box<@Ann String>.Item annotatedArg,
			Box<String>.@Ann Item annotatedSegment,
			List<@Ann Box<String>.Item> annotatedOwnerArg,
			Box<String>/* c */.Item commented
	) {}

	void varargs(Box<String>.Item... items) {}
}

class InputPreferImportTextBlockClean {
	String describe() {
		final var textBlock = """
				in text block
				""";
		return textBlock.trim();
	}
}

class InputPreferImportPackageHeadVariableClean {
	static class Encoder {
		String encode(String s) {
			return s;
		}
	}

	static class FieldHolder {
		Root java;

		String m() {
			return java.net.URLEncoder.encode("x");
		}
	}

	static class LocalHolder {
		String m(Root root) {
			final var java = root;
			return java.net.URLEncoder.encode("x");
		}
	}

	static class Net {
		Encoder URLEncoder;
	}

	static class ParameterHolder {
		String m(Root java) {
			return java.net.URLEncoder.encode("x");
		}
	}

	static class Root {
		Net net;
	}
}

class InputPreferImportTypeParameterBoundNotReportedClean {
	sealed interface Shape permits com.foo.Circle {}

	<T extends java.util.Deque<String>> void bounded(T items) {}
}