package com.etk2000.checkstyle.inputs.preferspecificapi;

import static com.etk2000.checkstyle.testhelpers.ClasspathDocSource.*;
import static com.nonexistent.Headings.*;
import static com.nonexistent.Texts.label;
import static java.util.Objects.requireNonNull;

import com.etk2000.checkstyle.testhelpers.ClasspathDoc;
import com.etk2000.checkstyle.testhelpers.ClasspathDocField;
import com.etk2000.checkstyle.testhelpers.ClasspathDocSource;
import com.etk2000.checkstyle.testhelpers.ClasspathStringLabelInterface;
import com.etk2000.checkstyle.testhelpers.ClasspathValueSource;

import java.lang.annotation.ElementType;
import java.lang.annotation.Target;
import java.lang.ref.WeakReference;
import java.nio.CharBuffer;
import java.util.ArrayList;
import java.util.Collection;
import java.util.concurrent.AbstractExecutorService;
import java.util.concurrent.Callable;
import java.util.concurrent.atomic.AtomicReference;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Calls inherited from a classpath supertype whose method returns its type variable, bound to a
 * type that is not {@code String}, to a same-file type, to a type parameter nothing binds, or left
 * to inference by a diamond or by the method's own type variable.
 */
class InputSpecificApiClasspathTypeArgumentClean {
	static class Atomic extends AtomicReference<ClasspathDoc> {
		ClasspathDoc getReplaceAll() {
			return get().replaceAll("x", "y");
		}
	}

	static class Base<T> extends ArrayList<T> {
	}

	static class Bounded<T extends ClasspathDoc> extends ArrayList<T> {
		ClasspathDoc firstReplaceAll() {
			return get(0).replaceAll("x", "y");
		}
	}

	static class Docs extends ClasspathValueSource<ClasspathDoc> {
		ClasspathDoc valueReplaceAll() {
			return value().replaceAll("x", "y");
		}

		boolean valueStripIsEmpty() {
			return value().strip().isEmpty();
		}

		boolean valueStripLengthIsZero() {
			return value().strip().length() == 0;
		}
	}

	abstract static class Executor extends AbstractExecutorService {
		ClasspathDoc invokeAnyReplaceAll(List<Callable<ClasspathDoc>> tasks) throws Exception {
			return invokeAny(tasks).replaceAll("x", "y");
		}
	}

	static class Keyed extends HashMap<String, ClasspathDoc> {
		ClasspathDoc getReplaceAll() {
			return get("k").replaceAll("x", "y");
		}
	}

	static class Local extends ThreadLocal<ClasspathDoc> {
		ClasspathDoc getReplaceAll() {
			return get().replaceAll("x", "y");
		}
	}

	static class Shadow {
		class Inner extends ArrayList<ClasspathDoc> {
			ClasspathDoc firstReplaceAll() {
				return get(0).replaceAll("x", "y");
			}
		}

		String get(int index) {
			return "";
		}
	}

	static class Substituted extends Base<ClasspathDoc> {
		ClasspathDoc firstReplaceAll() {
			return get(0).replaceAll("x", "y");
		}
	}

	static class Template {
		boolean isEmpty() {
			return true;
		}

		Template replaceAll(String regex, String replacement) {
			return this;
		}

		Template strip() {
			return this;
		}
	}

	static class Templates extends ArrayList<Template> {
		Template firstReplaceAll() {
			return get(0).replaceAll("name", "x");
		}

		boolean firstStripIsEmpty() {
			return get(0).strip().isEmpty();
		}

		Template superFirstReplaceAll() {
			return super.get(0).replaceAll("name", "x");
		}

		Template thisFirstReplaceAll(String get) {
			return this.get(0).replaceAll("name", "x");
		}
	}

	static class Weak extends WeakReference<ClasspathDoc> {
		Weak() {
			super(null);
		}

		ClasspathDoc getReplaceAll() {
			return get().replaceAll("x", "y");
		}
	}

	List<ClasspathDoc> diamondFirstReplaceAll() {
		return new ArrayList<>() {
			private ClasspathDoc firstReplaceAll() {
				return get(0).replaceAll("x", "y");
			}
		};
	}
}

/**
 * Bare calls past a supertype's method that a subtype does not inherit, a same-file private one or
 * an interface's static one, same-file or classpath, which bind to an enclosing class's method that
 * does not return {@code String}.
 */
class InputSpecificApiNonInheritedMemberClean {
	static class Base {
		private String make() {
			return "";
		}
	}

	class Extended extends Base {
		ClasspathDoc makeReplaceAll() {
			return make().replaceAll("x", "y");
		}

		boolean makeStripIsEmpty() {
			return make().strip().isEmpty();
		}
	}

	class ImplementsClasspathStatic implements ClasspathStringLabelInterface {
		ClasspathDoc labelReplaceAll() {
			return label().replaceAll("x", "y");
		}
	}

	class ImplementsPrivate implements PrivateMaker {
		ClasspathDoc makeReplaceAll() {
			return make().replaceAll("x", "y");
		}
	}

	class ImplementsStatic implements StaticMaker {
		ClasspathDoc makeReplaceAll() {
			return make().replaceAll("x", "y");
		}

		boolean makeStripIsEmpty() {
			return make().strip().isEmpty();
		}
	}

	interface PrivateMaker {
		private String make() {
			return "";
		}
	}

	interface StaticMaker {
		static String make() {
			return "";
		}
	}

	ClasspathDoc label() {
		return new ClasspathDoc();
	}

	ClasspathDoc make() {
		return new ClasspathDoc();
	}
}

/**
 * Bare calls no enclosing class declares, bound to a static import whose method returns a type
 * variable the call infers, or a type that is not {@code String}.
 */
class InputSpecificApiStaticImportClean {
	ClasspathDoc createReplaceAll() {
		return create().replaceAll("x", "y");
	}

	boolean createStripIsEmpty() {
		return create().strip().isEmpty();
	}

	ClasspathDoc requireNonNullReplaceAll(ClasspathDoc doc) {
		return requireNonNull(doc).replaceAll("x", "y");
	}

	boolean requireNonNullStripIsEmpty(ClasspathDoc doc) {
		return requireNonNull(doc).strip().isEmpty();
	}
}

/**
 * Bare calls inherited from a classpath supertype written with a type-use annotation, simple or
 * qualified, beside an enclosing class's method returning {@code String} that they hide.
 */
class InputSpecificApiAnnotatedSupertypeClean {
	class Qualified extends com.etk2000.checkstyle.testhelpers.@Mark ClasspathDocSource {
		ClasspathDoc textReplaceAll() {
			return text().replaceAll("x", "y");
		}
	}

	class Simple extends @Mark ClasspathDocSource {
		ClasspathDoc textReplaceAll() {
			return text().replaceAll("x", "y");
		}

		boolean textStripIsEmpty() {
			return text().strip().isEmpty();
		}
	}

	@Target(ElementType.TYPE_USE)
	@interface Mark {}

	String text() {
		return "";
	}
}

class InputSpecificApiTrimFormsClean {
	static class Holder {
		String name;
	}

	static class PaddedText {
		int length() {
			return 0;
		}

		PaddedText trim() {
			return this;
		}
	}

	Holder obj;

	String getText() {
		return "";
	}

	boolean literalReceiverTrimLength() {
		return "  ".trim().length() == 0;
	}

	boolean parenReceiverTrimLength(String a, String b) {
		return (a + b).trim().length() == 0;
	}

	boolean sameFileTypeTrimLength(PaddedText text) {
		return text.trim().length() == 0;
	}

	boolean ternaryReceiverTrimLength(boolean flag, String a, String b) {
		return (flag ? a : b).trim().length() == 0;
	}

	boolean trimIsEmpty(String s) {
		return s.trim().isEmpty();
	}

	boolean trimIsEmptyDottedReceiver() {
		return obj.name.trim().isEmpty();
	}

	boolean trimIsEmptyMethodReceiver() {
		return getText().trim().isEmpty();
	}

	boolean trimIsEmptyNegated(String s) {
		return !s.trim().isEmpty();
	}

	boolean trimIsEmptyPatternInString(String s) {
		return ".trim().isEmpty()".isEmpty() || s.trim().isEmpty();
	}

	boolean trimLengthGreaterThanZeroDottedReceiver() {
		return obj.name.trim().length() > 0;
	}

	boolean trimLengthGreaterThanZeroMethodReceiver() {
		return getText().trim().length() > 0;
	}

	boolean trimLengthReversedMethodReceiver() {
		return 0 == getText().trim().length();
	}
}

class InputSpecificApiEqualsEmptyNonStringReceiverClean {
	static class TextSequence implements CharSequence {
		@Override
		public char charAt(int index) {
			return 'a';
		}

		@Override
		public int length() {
			return 0;
		}

		@Override
		public CharSequence subSequence(int start, int end) {
			return this;
		}
	}

	final StringBuilder builder = new StringBuilder();

	String name = "";

	void castReceiverEqualsEmpty(Object o) {
		System.out.println(((StringBuilder) o).equals(""));
	}

	void charBufferEqualsEmpty(CharBuffer buffer) {
		System.out.println(buffer.equals(""));
	}

	void charSequenceEqualsEmpty(CharSequence cs) {
		System.out.println(cs.equals(""));
	}

	void collectionEqualsEmpty(Collection<String> values) {
		System.out.println(values.equals(""));
	}

	String getName() {
		return name;
	}

	void listEqualsEmpty(List<String> values) {
		System.out.println(values.equals(""));
	}

	void mapEqualsEmpty(Map<String, String> values) {
		System.out.println(values.equals(""));
	}

	void optionalEqualsEmpty(Optional<String> value) {
		System.out.println(value.equals(""));
	}

	void qualifiedStringBuilderEqualsEmpty(java.lang.StringBuilder sb) {
		System.out.println(sb.equals(""));
	}

	void sameFileCharSequenceEqualsEmpty(TextSequence text) {
		System.out.println(text.equals(""));
	}

	void stringBufferEqualsEmpty(StringBuffer sb) {
		System.out.println(sb.equals(""));
	}

	void stringBuilderAppendChainEqualsEmpty(StringBuilder sb) {
		System.out.println(sb.append("x").equals(""));
	}

	void stringBuilderEqualsEmpty(StringBuilder sb) {
		System.out.println(sb.equals(""));
	}

	void thisStringBuilderFieldEqualsEmpty(StringBuilder builder) {
		System.out.println(this.builder.equals(""));
	}

	<T extends CharSequence> void typeVariableEqualsEmpty(T text) {
		System.out.println(text.equals(""));
	}
}

/**
 * Single-argument {@code String.format} shapes the check stops short of: the format string is
 * still processed when there is nothing to substitute, and none of these arguments can be read
 * well enough to show it carries no conversion.
 */
class InputSpecificApiFormatStripNonLiteralClean {
	String msg;

	void formatSingleCast(Object obj) {
		final var s = String.format((String) obj);
	}

	void formatSingleMethodCall(Object obj) {
		final var s = String.format(obj.toString());
	}

	void formatSingleVariable(String fmt) {
		final var s = String.format(fmt);
	}

	void formatStripAssignmentRightHandSide(String a, String b) {
		msg = String.format(a + b);
	}

	String formatStripParenthesizesNonPrimary(String a, String b) {
		return String.format(a + b).trim();
	}
}

/**
 * A receiver that is itself an unqualified call carries no type at all, so the rules that confirm
 * an erased signature before rewriting have nothing to confirm against and stay silent. Declaring
 * {@code getList} and {@code getName} here would not change that: the resolver reads a chain
 * through a dotted receiver, and a bare call has none.
 */
class InputSpecificApiUnwrittenReceiverClean {
	void chainedCallIndexOfChar() {
		System.out.println(getName().indexOf("x"));
	}

	void chainedCallRemoveFirst() {
		getList().remove(0);
	}

	void chainedCallRemoveLast() {
		getList().remove(getList().size() - 1);
	}
}

/**
 * Shapes the check deliberately stays silent on, migrated from fragments when the fixer stopped
 * matching text: every literal notation other than exactly "0"/"1" is a non-match, a negation
 * binds tighter than the comparison, and a receiver whose type cannot be confirmed is refused.
 */
class InputSpecificApiLiteralBoundaryClean {
	static class Holder {
		String name;
	}

	Holder obj;

	String foo() {
		return "";
	}

	String getStr() {
		return "";
	}

	void lengthAlreadyNegated(String str) {
		if (!str.length() > 0)
			return;
	}

	void lengthComplexReceiver() {
		if (getStr().length() > 0)
			return;
	}

	void lengthDottedReceiver() {
		if (obj.name.length() > 0)
			return;
	}

	void lengthEqualsZeroFollowedByLetter(String s) {
		if (s.length() == 0xF)
			return;
	}

	void lengthLessThanFollowedByDigit(String s) {
		if (s.length() < 10)
			return;
	}

	void lengthLessThanOneFollowedByDecimal(String s) {
		if (s.length() < 1.5)
			return;
	}

	void lengthLessThanOneFollowedByUnderscore(String s) {
		if (s.length() < 1_0)
			return;
	}

	void lengthReversedAfterDigitsRejected(String s) {
		if (300 == s.length())
			return;
	}

	void lengthReversedMethodReceiver() {
		if (0 == foo().length())
			return;
	}

	void stripLengthAlreadyNegated(String s) {
		if (!s.strip().length() > 0)
			return;
	}

	void stripLengthEqualsZeroFollowedByLetter(String s) {
		if (s.strip().length() == 0xF)
			return;
	}

	void stripLengthLessThanFollowedByDigit(String s) {
		if (s.strip().length() < 10)
			return;
	}

	void stripLengthLessThanOneFollowedByDecimal(String s) {
		if (s.strip().length() < 1.5)
			return;
	}

	void stripLengthLessThanOneFollowedByUnderscore(String s) {
		if (s.strip().length() < 1_0)
			return;
	}

	void stripLengthReversedAfterDigitsRejected(String s) {
		if (300 == s.strip().length())
			return;
	}

	void trimLengthAlreadyNegated(String s) {
		if (!s.trim().length() > 0)
			return;
	}

	void trimLengthEqualsZeroFollowedByLetter(String s) {
		if (s.trim().length() == 0xF)
			return;
	}

	void trimLengthLessThanFollowedByDigit(String s) {
		if (s.trim().length() < 10)
			return;
	}

	void trimLengthLessThanOneFollowedByDecimal(String s) {
		if (s.trim().length() < 1.5)
			return;
	}

	void trimLengthLessThanOneFollowedByUnderscore(String s) {
		if (s.trim().length() < 1_0)
			return;
	}

	void trimLengthReversedAfterDigitsRejected(String s) {
		if (300 == s.trim().length())
			return;
	}
}

class InputSpecificApiBareCallInheritedFromAnUnresolvableSupertypeClean extends InputSpecificApiUnresolvableBase {
	String replaceAllOnTheInheritedCall() {
		return name().replaceAll("x", "y");
	}

	boolean stripIsEmptyOnTheInheritedCall() {
		return name().strip().isEmpty();
	}
}

class InputSpecificApiBareCallStaticImportedFromAnUnresolvableOwnerClean {
	String replaceAllOnTheImportedCall() {
		return label().replaceAll("x", "y");
	}

	String replaceAllOnTheImportedOnDemandCall() {
		return title().replaceAll("x", "y");
	}

	boolean stripIsEmptyOnTheImportedCall() {
		return label().strip().isEmpty();
	}
}

// removeIf takes a Predicate<? super E>, and a wildcard argument binds the parameter to nothing
// this file can name, so the lambda's own parameter stays unproven
class InputSpecificApiLambdaParameterReceiverClean {
	boolean stripIsEmptyOnALambdaParameter(List<String> names) {
		return names.removeIf(name -> name.strip().isEmpty());
	}

	boolean stripLengthIsZeroOnALambdaParameter(List<String> names) {
		return names.removeIf(name -> name.strip().length() == 0);
	}

	boolean stripLengthIsZeroReversedOnALambdaParameter(List<String> names) {
		return names.removeIf(name -> 0 == name.strip().length());
	}
}

class InputSpecificApiUnprovenVarClean {
	String replaceAllOnAVarLocalWithAnUnprovenInitializer(Attr attr) {
		final var text = attr.getValue();
		return text.replaceAll("x", "y");
	}

	boolean stripIsEmptyOnAVarLocalWithAnUnprovenInitializer(Attr attr) {
		final var text = attr.getValue();
		return text.strip().isEmpty();
	}
}

class InputSpecificApiShadowedStringReceiverClean {
	class ClasspathFieldSubclass extends ClasspathDocField {
		ClasspathDoc replaceAllOnTheInheritedField() {
			return text.replaceAll("x", "y");
		}

		boolean stripIsEmptyOnTheInheritedField() {
			return text.strip().isEmpty();
		}
	}

	class UnresolvableSubclass extends InputSpecificApiUnresolvableBase {
		boolean stripIsEmptyOnAnOuterField() {
			return text.strip().isEmpty();
		}
	}

	String text = "";

	void equalsEmptyAfterANegatedPattern(Object value) {
		if (!(value instanceof ClasspathDoc text))
			return;
		System.out.println(text.equals(""));
	}

	ClasspathDoc replaceAllAfterANegatedPattern(Object value) {
		if (!(value instanceof ClasspathDoc text))
			return null;
		return text.replaceAll("x", "y");
	}

	void stripIsEmptyAfterANegatedPattern(Object value) {
		if (!(value instanceof ClasspathDoc text))
			return;
		System.out.println(text.strip().isEmpty());
	}

	boolean stripIsEmptyInACase(Object value) {
		return switch (value) {
			case ClasspathDoc text -> text.strip().isEmpty();
			default -> value == null;
		};
	}

	boolean stripIsEmptyInAConditionalArm(Object value) {
		return value instanceof ClasspathDoc text ? text.strip().isEmpty() : value == null;
	}

	void stripIsEmptyInANegatedPatternElse(Object value) {
		if (!(value instanceof ClasspathDoc text))
			System.out.println(value);
		else
			System.out.println(text.strip().isEmpty());
	}

	boolean stripIsEmptyInAnOrRightOperand(Object value) {
		return !(value instanceof ClasspathDoc text) || text.strip().isEmpty();
	}

	boolean stripIsEmptyOnAnIntersectionCast(Object value) {
		return ((String & Comparable<String>) value).strip().isEmpty();
	}
}