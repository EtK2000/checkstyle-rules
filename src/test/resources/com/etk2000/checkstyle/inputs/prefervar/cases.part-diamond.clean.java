package com.etk2000.checkstyle.inputs.prefervar;

import com.etk2000.checkstyle.testhelpers.ClasspathOuterWithGenericInner;
import com.etk2000.checkstyle.testhelpers.ClasspathTypeVariableConstructors;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.function.Supplier;

import javax.annotation.Nonnull;

class InputPreferVarPartDiamondClean {
	static class GenericOuter<T> {
		class Slot<U> {
			Slot(U seed) {
			}
		}

		void diamondWithConstructorArgumentsOfAnInnerClassMentioningItsOwnTypeVariable(T seed) {
			final var slot = new Slot<Object>(seed);
		}
	}

	static class InnerBoxes extends ClasspathOuterWithGenericInner {
		void diamondWithConstructorArgumentsOfAClasspathInnerClass(@Nonnull List<String> names) {
			final var copied = new Box<Object>(names);
		}
	}

	static class Linked<T> {
		class Node {
		}

		Linked(@Nonnull Node node) {
		}
	}

	static class Res<T> implements AutoCloseable {
		Res(int n) {
		}

		@Override
		public void close() {
		}
	}

	static class Rows extends ArrayList<String> {
	}

	void declaredObjectTypeArgumentsTheCheckLeavesAlone(boolean flag) {
		final HashMap<Object, Object> anonymous = new HashMap<>(8, 0.5f) {
			@Override
			public int size() {
				return 0;
			}
		};
		final ArrayBlockingQueue<Object> either = flag ? new ArrayBlockingQueue<>(4) : new ArrayBlockingQueue<>(4, true);
		final ArrayBlockingQueue<?> wildcard = new ArrayBlockingQueue<>(4);
	}

	void diamondWithConstructorArgumentsOfAClasspathClass() {
		final var ownTypeVariable = new ClasspathTypeVariableConstructors<Object>("s");
		final var unloadableArgument = new ArrayList<Object>(new Rows());
	}

	void diamondWithConstructorArgumentsOfASameFileClass(
			@Nonnull Supplier<String> supplier,
			@Nonnull List<String> names,
			@Nonnull Map<String, List<String>> grouped,
			@Nonnull String[] labels,
			@Nonnull Object first,
			@Nonnull Linked<String>.Node node
	) {
		class Overloaded<T> {
			Overloaded(int n) {
			}

			Overloaded(T seed) {
			}
		}

		class PrivateOverload<T> {
			PrivateOverload(int n) {
			}

			private PrivateOverload(T seed) {
			}
		}

		class TakesSupplier<T> {
			TakesSupplier(Supplier<T> source) {
			}
		}

		class TakesExtends<T> {
			TakesExtends(List<? extends T> source) {
			}
		}

		class TakesSuper<T> {
			TakesSuper(Map<String, ? super T> target) {
			}
		}

		class TakesNested<T> {
			TakesNested(Map<String, List<T>> source) {
			}
		}

		class TakesArray<T> {
			TakesArray(T[] source) {
			}
		}

		class Bounded<T> {
			<U extends T> Bounded(U value) {
			}
		}

		class ArrayDeque<T> {
			ArrayDeque(T seed) {
			}
		}

		record Pair<T>(T first) {}

		class Slots<T> {
			Slots(boolean ordered, T seed) {
			}

			Slots(int n, String label) {
			}
		}

		record Tag<T>(int id) {
			Tag(T seed) {
				this(0);
			}
		}

		class Widening<T> {
			Widening(int n, String label) {
			}

			Widening(long n, T seed) {
			}
		}

		final var overloaded = new Overloaded<Object>(4);
		final var privateOverload = new PrivateOverload<Object>(4);
		final var supplied = new TakesSupplier<Object>(supplier);
		final var extended = new TakesExtends<Object>(names);
		final var superBound = new TakesSuper<Object>(null);
		final var nested = new TakesNested<Object>(grouped);
		final var array = new TakesArray<Object>(labels);
		final var bounded = new Bounded<Object>("s");
		final var shadowsJdk = new ArrayDeque<Object>(16);
		final var pair = new Pair<Object>(first);
		final var widened = new Widening<Object>(4, "a");
		final var unboxed = new Widening<Object>(Integer.valueOf(4), "a");
		final var ownerMention = new Linked<Object>(node);
		final var partlyProven = new Slots<Object>(4, null);
		final var canonicalBeside = new Tag<Object>(4);
	}

	void diamondWithConstructorArgumentsOfASameFileVarargsClass() {
		class Bag<T> {
			Bag(int n) {
			}

			Bag(String... names) {
			}
		}

		class Spread<T> {
			Spread(T... items) {
			}
		}

		class Tail<T> {
			Tail(int n) {
			}

			Tail(int a, int b, String... rest) {
			}
		}

		record Many<T>(String... names) {}

		final var bag = new Bag<Object>(4);
		final var spread = new Spread<Object>(4);
		final var tail = new Tail<Object>(4);
		final var many = new Many<Object>("a");
	}

	void objectTypeArgumentsOnAVarResource() {
		try (var res = new Res<Object>(4)) {
			System.out.println(res);
		}
	}
}