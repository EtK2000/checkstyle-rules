package com.etk2000.checkstyle.inputs.preferspecificapi;

import static com.etk2000.checkstyle.testhelpers.ClasspathDocSource.*;
import static com.nonexistent.Headings.*;
import static com.nonexistent.Texts.label;

import com.etk2000.checkstyle.testhelpers.ClasspathDoc;
import com.etk2000.checkstyle.testhelpers.ClasspathDocProvider;
import com.etk2000.checkstyle.testhelpers.ClasspathDocSource;

import java.security.KeyStore;
import java.security.KeyStore.Entry;
import java.util.AbstractMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Call receivers not shown to return a String: a same-file method reached at an arity only its
 * varargs or receiver parameter admits, a super call reaching a same-file supertype's method, and a
 * call on a receiver of unknown type, whatever a same-named method in this file returns.
 */
class InputSpecificApiCallReceiverClean {
	static class Base {
		Template template() {
			return new Template();
		}

		Text text() {
			return new Text();
		}
	}

	static class Derived extends Base {
		Template superCallReplaceAll() {
			return super.template().replaceAll("x", "y");
		}

		boolean superCallStripIsEmpty() {
			return super.text().strip().isEmpty();
		}
	}

	static class Row {
		Template receiverParameterReplaceAll() {
			return template().replaceAll("x", "y");
		}

		boolean receiverParameterStripIsEmpty() {
			return text().strip().isEmpty();
		}

		Template template(Row this) {
			return new Template();
		}

		Text text(Row this) {
			return new Text();
		}
	}

	static class Template {
		Template replaceAll(String regex, String replacement) {
			return this;
		}
	}

	static class Text {
		boolean isEmpty() {
			return true;
		}

		Text strip() {
			return this;
		}
	}

	String foreignCallReplaceAllBesideASameFileMethod(Attribute attribute) {
		return attribute.getValue().replaceAll("x", "y");
	}

	boolean foreignCallStripIsEmptyBesideASameFileMethod(Holder holder) {
		return holder.source().strip().isEmpty();
	}

	Integer getValue() {
		return null;
	}

	void lambdaParameterCallReplaceAll(List<Source> sources) {
		sources.forEach(source -> System.out.println(source.template().replaceAll("x", "y")));
	}

	void lambdaParameterCallStripIsEmpty(List<Source> sources) {
		sources.forEach(source -> System.out.println(source.text().strip().isEmpty()));
	}

	Text source() {
		return new Text();
	}

	Template template(String... parts) {
		return new Template();
	}

	Text text(String... parts) {
		return new Text();
	}

	void varargsCallReplaceAll() {
		System.out.println(template().replaceAll("x", "y"));
		System.out.println(template("a").replaceAll("x", "y"));
		System.out.println(template("a", "b").replaceAll("x", "y"));
	}

	void varargsCallStripIsEmpty() {
		System.out.println(text().strip().isEmpty());
		System.out.println(text("a").strip().isEmpty());
		System.out.println(text("a", "b").strip().isEmpty());
	}
}

/**
 * Calls whose nearest same-file level returns a String while a supertype further up declares an
 * overload of the same arity that does not, which {@code text("k")} binds to, and a record accessor
 * that does not beside a varargs overload that does, which {@code text()} binds the accessor over.
 */
class InputSpecificApiOverloadFurtherUpClean {
	static class Base {
		Doc text(String key) {
			return new Doc();
		}
	}

	static class Derived extends Base {
		Doc nearestLevelReplaceAll() {
			return text("k").replaceAll("x", "y");
		}

		boolean nearestLevelStripIsEmpty() {
			return text("k").strip().isEmpty();
		}

		String text(int index) {
			return "";
		}
	}

	static class Doc {
		boolean isEmpty() {
			return true;
		}

		Doc replaceAll(String regex, String replacement) {
			return this;
		}

		Doc strip() {
			return this;
		}
	}

	static class Leaf extends Derived {
		Doc bareReplaceAll() {
			return text("k").replaceAll("x", "y");
		}

		boolean bareStripIsEmpty() {
			return text("k").strip().isEmpty();
		}

		Doc superReplaceAll() {
			return super.text("k").replaceAll("x", "y");
		}

		boolean superStripIsEmpty() {
			return super.text("k").strip().isEmpty();
		}

		Doc thisReplaceAll(String text) {
			return this.text("k").replaceAll("x", "y");
		}

		boolean thisStripIsEmpty(String text) {
			return this.text("k").strip().isEmpty();
		}
	}

	record Labelled(Doc text) {
		Doc accessorReplaceAll() {
			return text().replaceAll("x", "y");
		}

		boolean accessorStripIsEmpty() {
			return text().strip().isEmpty();
		}

		String text(String... parts) {
			return "";
		}
	}
}

class InputSpecificApiOverloadSpelledLikeAnOverrideClean {
	static class Base<T> {
		Doc text(T value) {
			return new Doc();
		}
	}

	static class Doc {
		boolean isEmpty() {
			return true;
		}

		Doc replaceAll(String regex, String replacement) {
			return this;
		}

		Doc strip() {
			return this;
		}
	}

	static class KeyedBase {
		static class Key {
		}

		Doc text(Key key) {
			return new Doc();
		}
	}

	static class KeyedDerived extends KeyedBase {
		static class Key {
		}

		Doc nestedKeyReplaceAll(KeyedBase.Key key) {
			return text(key).replaceAll("x", "y");
		}

		boolean nestedKeyStripIsEmpty(KeyedBase.Key key) {
			return text(key).strip().isEmpty();
		}

		String text(Key key) {
			return "";
		}
	}

	static class TypedDerived<T extends CharSequence> extends Base<Integer> {
		String text(T value) {
			return "";
		}

		Doc typeVariableReplaceAll() {
			return text(5).replaceAll("x", "y");
		}

		boolean typeVariableStripIsEmpty() {
			return text(5).strip().isEmpty();
		}
	}
}

class InputSpecificApiOverrideOfATypeVariableClean {
	static class Base<T> {
		<U> CharSequence label(U key) {
			return "";
		}

		CharSequence source(T key) {
			return "";
		}
	}

	static class Derived<T> extends Base<T> {
		String genericMethodReplaceAll(T key) {
			return label(key).replaceAll("x", "y");
		}

		boolean genericMethodStripIsEmpty(T key) {
			return label(key).strip().isEmpty();
		}

		@Override
		<U> String label(U key) {
			return "";
		}

		@Override
		String source(T key) {
			return "";
		}
	}
}

class InputSpecificApiClasspathMemberImportClean {
	static class Base {
		Doc text(Entry entry) {
			return new Doc();
		}
	}

	static class Doc {
		boolean isEmpty() {
			return true;
		}

		Doc replaceAll(String regex, String replacement) {
			return this;
		}

		Doc strip() {
			return this;
		}
	}

	abstract static class EntryMapOuter implements Map<String, String> {
		static class Base {
			Doc text(Entry entry) {
				return new Doc();
			}
		}
	}

	abstract static class MapDerived extends Base implements Map<String, String> {
		Doc importEntryReplaceAll(KeyStore.Entry entry) {
			return text(entry).replaceAll("x", "y");
		}

		boolean importEntryStripIsEmpty(KeyStore.Entry entry) {
			return text(entry).strip().isEmpty();
		}

		String text(Entry entry) {
			return "";
		}
	}

	abstract static class MapMid extends Base implements Map<String, String> {
	}

	abstract static class MidDerived extends MapMid {
		Doc importEntryReplaceAll(KeyStore.Entry entry) {
			return text(entry).replaceAll("x", "y");
		}

		boolean importEntryStripIsEmpty(KeyStore.Entry entry) {
			return text(entry).strip().isEmpty();
		}

		String text(Entry entry) {
			return "";
		}
	}

	static class OuterDerived extends EntryMapOuter.Base {
		Doc mapEntryReplaceAll(Map.Entry<String, String> entry) {
			return text(entry).replaceAll("x", "y");
		}

		boolean mapEntryStripIsEmpty(Map.Entry<String, String> entry) {
			return text(entry).strip().isEmpty();
		}

		String text(Entry entry) {
			return "";
		}
	}

	Map<String, String> anonymousMap() {
		return new AbstractMap<>() {
			class Derived extends Base {
				Doc importEntryReplaceAll(KeyStore.Entry entry) {
					return text(entry).replaceAll("x", "y");
				}

				boolean importEntryStripIsEmpty(KeyStore.Entry entry) {
					return text(entry).strip().isEmpty();
				}

				String text(Entry entry) {
					return "";
				}
			}

			@Override
			public Set<Entry<String, String>> entrySet() {
				return Set.of();
			}
		};
	}
}

class InputSpecificApiClasspathMemberEnumClean {
	static class Doc {
		boolean isEmpty() {
			return true;
		}

		Doc replaceAll(String regex, String replacement) {
			return this;
		}

		Doc strip() {
			return this;
		}
	}

	static class EnumDesc {
	}

	enum Kind implements Source {
		ONE;

		Doc sameFileDescReplaceAll(InputSpecificApiClasspathMemberEnumClean.EnumDesc desc) {
			return text(desc).replaceAll("x", "y");
		}

		boolean sameFileDescStripIsEmpty(InputSpecificApiClasspathMemberEnumClean.EnumDesc desc) {
			return text(desc).strip().isEmpty();
		}

		public String text(EnumDesc desc) {
			return "";
		}
	}

	interface Source {
		default Doc text(EnumDesc desc) {
			return new Doc();
		}
	}
}

class InputSpecificApiClasspathMemberSameFileClean {
	static class Base {
		Doc text(Entry entry) {
			return new Doc();
		}
	}

	static class Doc {
		boolean isEmpty() {
			return true;
		}

		Doc replaceAll(String regex, String replacement) {
			return this;
		}

		Doc strip() {
			return this;
		}
	}

	static class Entry {
	}

	abstract static class MapDerived extends Base implements Map<String, String> {
		Doc sameFileEntryReplaceAll(InputSpecificApiClasspathMemberSameFileClean.Entry entry) {
			return text(entry).replaceAll("x", "y");
		}

		boolean sameFileEntryStripIsEmpty(InputSpecificApiClasspathMemberSameFileClean.Entry entry) {
			return text(entry).strip().isEmpty();
		}

		String text(Entry entry) {
			return "";
		}
	}
}

class InputSpecificApiClasspathMemberTypeVariableClean<Entry> {
	class Base {
		Doc text(Entry entry) {
			return new Doc();
		}
	}

	static class Doc {
		boolean isEmpty() {
			return true;
		}

		Doc replaceAll(String regex, String replacement) {
			return this;
		}

		Doc strip() {
			return this;
		}
	}

	abstract class MapDerived extends Base implements Map<String, String> {
		String text(Entry entry) {
			return "";
		}

		Doc typeVariableReplaceAll() {
			return text(held).replaceAll("x", "y");
		}

		boolean typeVariableStripIsEmpty() {
			return text(held).strip().isEmpty();
		}
	}

	Entry held;
}

class InputSpecificApiClasspathSupertypeCallClean {
	enum Constant implements ClasspathDocProvider {
		INDEXED {
			ClasspathDoc docReplaceAll() {
				return doc(5).replaceAll("x", "y");
			}
		};

		String doc(String key) {
			return key;
		}
	}

	static class Deep extends Mid {
		ClasspathDoc textReplaceAll() {
			return text().replaceAll("x", "y");
		}
	}

	static class Leaf extends ClasspathDocSource {
		class Inner {
			ClasspathDoc enclosingTextReplaceAll() {
				return text().replaceAll("x", "y");
			}
		}

		ClasspathDoc createReplaceAll() {
			return create().replaceAll("x", "y");
		}

		ClasspathDoc sourceReplaceAll() {
			return source().replaceAll("x", "y");
		}

		boolean sourceStripIsEmpty() {
			return source().strip().isEmpty();
		}

		ClasspathDoc superTextReplaceAll() {
			return super.text().replaceAll("x", "y");
		}

		boolean superTextStripIsEmpty() {
			return super.text().strip().isEmpty();
		}

		ClasspathDoc textReplaceAll() {
			return text().replaceAll("x", "y");
		}

		boolean textStripIsEmpty() {
			return text().strip().isEmpty();
		}

		boolean textStripLengthIsZero() {
			return text().strip().length() == 0;
		}

		ClasspathDoc thisTextReplaceAll(String text) {
			return this.text().replaceAll("x", "y");
		}

		boolean thisTextStripIsEmpty(String text) {
			return this.text().strip().isEmpty();
		}
	}

	static class Mid extends ClasspathDocSource {
	}

	static class Overload extends ClasspathDocSource {
		String text(String key) {
			return key;
		}

		ClasspathDoc textReplaceAll() {
			return text(5).replaceAll("x", "y");
		}

		boolean textStripIsEmpty() {
			return text(5).strip().isEmpty();
		}
	}

	static class Provided implements ClasspathDocProvider {
		ClasspathDoc docReplaceAll() {
			return doc().replaceAll("x", "y");
		}

		boolean docStripIsEmpty() {
			return doc().strip().isEmpty();
		}
	}

	static class Shadow {
		class Inner extends ClasspathDocSource {
			ClasspathDoc textReplaceAll() {
				return text().replaceAll("x", "y");
			}
		}

		String text() {
			return "";
		}
	}

	ClasspathDocSource anonymousTextReplaceAll() {
		return new ClasspathDocSource() {
			ClasspathDoc textReplaceAll() {
				return text().replaceAll("x", "y");
			}
		};
	}
}