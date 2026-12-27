package com.etk2000.checkstyle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etk2000.checkstyle.ReflectionUtilTest.TwoLevelOuter.TwoLevelMid.TwoLevelLeaf;
import com.etk2000.checkstyle.testhelpers.ClasspathArrayArrayDiamond;
import com.etk2000.checkstyle.testhelpers.ClasspathArrayBoxSam;
import com.etk2000.checkstyle.testhelpers.ClasspathBoundedSinksDiamond;
import com.etk2000.checkstyle.testhelpers.ClasspathBoxArrayNumberDiamond;
import com.etk2000.checkstyle.testhelpers.ClasspathBoxArraySam;
import com.etk2000.checkstyle.testhelpers.ClasspathBoxNumberDiamond;
import com.etk2000.checkstyle.testhelpers.ClasspathBoxSam;
import com.etk2000.checkstyle.testhelpers.ClasspathBridgedCloseableSource;
import com.etk2000.checkstyle.testhelpers.ClasspathCharsetCountOverloads;
import com.etk2000.checkstyle.testhelpers.ClasspathFieldStability;
import com.etk2000.checkstyle.testhelpers.ClasspathGenericSam;
import com.etk2000.checkstyle.testhelpers.ClasspathIntegerCallable;
import com.etk2000.checkstyle.testhelpers.ClasspathIntegerListSam;
import com.etk2000.checkstyle.testhelpers.ClasspathListArrayDiamond;
import com.etk2000.checkstyle.testhelpers.ClasspathListArraySam;
import com.etk2000.checkstyle.testhelpers.ClasspathMethodGenericDiamond;
import com.etk2000.checkstyle.testhelpers.ClasspathMethodGenericReturnSam;
import com.etk2000.checkstyle.testhelpers.ClasspathNumberArraySam;
import com.etk2000.checkstyle.testhelpers.ClasspathNumberBoxDiamond;
import com.etk2000.checkstyle.testhelpers.ClasspathNumberSam;
import com.etk2000.checkstyle.testhelpers.ClasspathObjectArraySam;
import com.etk2000.checkstyle.testhelpers.ClasspathObjectSam;
import com.etk2000.checkstyle.testhelpers.ClasspathObjectStringDiamond;
import com.etk2000.checkstyle.testhelpers.ClasspathParamBoxSam;
import com.etk2000.checkstyle.testhelpers.ClasspathParamNumberBoxSam;
import com.etk2000.checkstyle.testhelpers.ClasspathParamStringSam;
import com.etk2000.checkstyle.testhelpers.ClasspathParamSubstitutedDiamond;
import com.etk2000.checkstyle.testhelpers.ClasspathPlainCloseableSource;
import com.etk2000.checkstyle.testhelpers.ClasspathRawListArrayDiamond;
import com.etk2000.checkstyle.testhelpers.ClasspathRawListArraySam;
import com.etk2000.checkstyle.testhelpers.ClasspathSealedDiamond;
import com.etk2000.checkstyle.testhelpers.ClasspathSecondBoxSam;
import com.etk2000.checkstyle.testhelpers.ClasspathSharedBoxDiamond;
import com.etk2000.checkstyle.testhelpers.ClasspathSharedVarargsBoxDiamond;
import com.etk2000.checkstyle.testhelpers.ClasspathSiblingBranchDiamond;
import com.etk2000.checkstyle.testhelpers.ClasspathSiblingBranchNarrowFirstDiamond;
import com.etk2000.checkstyle.testhelpers.ClasspathStringSam;
import com.etk2000.checkstyle.testhelpers.ClasspathUseSiteSubstitutedDiamond;
import com.etk2000.checkstyle.testhelpers.ClasspathVarargsArrayDiamond;
import com.etk2000.checkstyle.testhelpers.ClasspathVarargsBoxSam;
import com.etk2000.checkstyle.testhelpers.ClasspathWildcardListDiamond;
import com.etk2000.checkstyle.testhelpers.ClasspathWildcardListSam;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.Serializable;
import java.lang.Thread.State;
import java.lang.annotation.Annotation;
import java.lang.annotation.ElementType;
import java.lang.annotation.Target;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.GenericSignatureFormatError;
import java.lang.reflect.MalformedParameterizedTypeException;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.WildcardType;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.AbstractCollection;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.tools.ToolProvider;

public class ReflectionUtilTest {
	public static class ConflictingVarargs {
		@CheckReturnValue
		public int m(@Nonnull int... values) {
			return values.length;
		}

		@CheckReturnValue
		public int m(@Nonnull String... values) {
			return values.length;
		}
	}

	public static class VarargsArity {
		@CheckReturnValue
		@Nullable
		public <T> T pick() {
			return null;
		}

		@CheckReturnValue
		@Nonnull
		public <T> T pick(@Nonnull T seed, @Nonnull Object... rest) {
			return seed;
		}
	}

	public static class PrivateMethodHolder {
		private int hidden(@Nonnull String value) {
			return value.length();
		}

		public int size(@Nonnull String value) {
			return hidden(value);
		}
	}

	public static class InheritsFieldStability extends ClasspathFieldStability {}

	public static class WidePublicField {
		public long wide;
	}

	public static class NarrowProtectedField extends WidePublicField {
		protected int wide;
	}

	public interface InheritedVarargs {
		@CheckReturnValue
		default int join(@Nonnull String... parts) {
			return parts.length;
		}
	}

	public static class InheritedVarargsUser implements InheritedVarargs {}

	public interface VarargsSam {
		int join(@Nonnull String... parts);
	}

	public interface InheritedVarargsSam extends VarargsSam {}

	public interface GenericVarargsSam<T> {
		@Nonnull
		T pick(@Nonnull T seed, @Nonnull T... rest);
	}

	public interface MethodGenericSam {
		@Nonnull
		<T> T identity(@Nonnull T value);
	}

	public interface StringFunctionSam extends Function<String, Integer> {}

	public interface GenericFunctionSam<T> extends Function<T, String> {}

	public interface GridSam {
		@Nonnull
		String[][] grid(@Nonnull int[][] cells);
	}

	public interface WideSam {
		@Nonnull
		Object m();
	}

	public interface NarrowSam {
		@Nonnull
		String m();
	}

	public interface DiamondSam extends WideSam, NarrowSam {}

	/**
	 * Two abstract methods alike in everything but their names, so only the name test refuses them: equal parameter
	 * signatures leave the fold nothing to pair off, and equal returns leave the ranking nothing to reject.
	 */
	public interface TwoNamedSam {
		@Nonnull
		String first();

		@Nonnull
		String second();
	}

	/** {@code T <: U} makes the declaration legal whatever type arguments a test binds. */
	@FunctionalInterface
	public interface ChainBoxDiamond<T extends U, U> extends ClasspathBoxSam<T>, ClasspathSecondBoxSam<U> {}

	public interface ThirdBoxSam<T> {
		@Nonnull
		T m();
	}

	@FunctionalInterface
	public interface ChainTripleBoxDiamond<T extends U, U extends V, V> extends ClasspathBoxSam<T>, ClasspathSecondBoxSam<U>, ThirdBoxSam<V> {}

	public interface SecondParamBoxSam<T> {
		void m(@Nonnull T value);
	}

	public interface IntegerParamSam {
		void m(@Nonnull Integer value);
	}

	public interface NoArgVoidSam {
		void m();
	}

	public interface RawListSinkSam {
		void m(@Nonnull List values);
	}

	public interface OuterItemSinkSam {
		void m(@Nonnull OuterBox<String>.Item item);
	}

	public interface SecondOuterItemSinkSam {
		void m(@Nonnull OuterBox<String>.Item item);
	}

	public interface TwoParamBoxSam<T, U> {
		void m(@Nonnull T first, @Nonnull U second);
	}

	public interface SecondTwoParamBoxSam<T, U> {
		void m(@Nonnull T first, @Nonnull U second);
	}

	public interface StringIntegerSinkSam {
		void m(@Nonnull String first, @Nonnull Integer second);
	}

	public interface StringLongSinkSam {
		void m(@Nonnull String first, @Nonnull Long second);
	}

	public interface IntegerStringSinkSam {
		void m(@Nonnull Integer first, @Nonnull String second);
	}

	public interface LongStringSinkSam {
		void m(@Nonnull Long first, @Nonnull String second);
	}

	public interface BoundedSecondTwoParamBoxSam<T, U extends Number> {
		void m(@Nonnull T first, @Nonnull U second);
	}

	public interface ArrayParamBoxSam<T> {
		void m(@Nonnull T[] values);
	}

	public interface ArrayParamNumberBoxSam<U extends Number> {
		void m(@Nonnull U[] values);
	}

	/** {@link ClasspathBoundedSinksDiamond} with its supertypes listed the other way; javac refuses a lambda for it. */
	public interface BoundedSinksReversedDiamond<T, U extends Number> extends ClasspathParamNumberBoxSam<U>, ClasspathParamBoxSam<T> {}

	/** {@link ClasspathUseSiteSubstitutedDiamond} with its supertypes listed the other way; javac refuses a lambda for it. */
	public interface UseSiteSubstitutedReversedDiamond<T> extends ClasspathParamStringSam, ClasspathParamBoxSam<T> {}

	@FunctionalInterface
	public interface SameSinkDiamond<T> extends ClasspathParamBoxSam<T>, SecondParamBoxSam<T> {}

	/** Its halves erase {@code m} to {@code (Object)} and {@code (Number)}, yet both declare {@code m(T)}: one method. */
	@FunctionalInterface
	public interface SharedBoundedSinkDiamond<T extends Number> extends ClasspathParamBoxSam<T>, ClasspathParamNumberBoxSam<T> {}

	@FunctionalInterface
	public interface NestedSinkDiamond<T> extends ClasspathParamBoxSam<List<T>>, SecondParamBoxSam<List<T>> {}

	@FunctionalInterface
	public interface ArraySinkDiamond<T> extends ClasspathParamBoxSam<T[]>, SecondParamBoxSam<T[]> {}

	@FunctionalInterface
	public interface PairSinkDiamond<T, U extends Number> extends TwoParamBoxSam<T, U>, SecondTwoParamBoxSam<T, U> {}

	@FunctionalInterface
	public interface RawSinkDiamond extends ClasspathParamBoxSam, SecondParamBoxSam {}

	/** Raw supertypes erasing {@code m} to {@code (Object)} and {@code (Number)}, two methods javac refuses a lambda for. */
	public interface RawBoundedSinkDiamond extends ClasspathParamBoxSam, ClasspathParamNumberBoxSam {}

	public interface RawBoundedArraySinkDiamond extends ArrayParamBoxSam, ArrayParamNumberBoxSam {}

	public interface RawBoundedPairSinkDiamond extends TwoParamBoxSam, BoundedSecondTwoParamBoxSam {}

	@FunctionalInterface
	public interface OwnerTypeSinkDiamond extends OuterItemSinkSam, SecondOuterItemSinkSam {}

	@FunctionalInterface
	public interface RawParamListDiamond extends ClasspathParamBoxSam<List<String>>, RawListSinkSam {}

	/** Overloads, which javac refuses a lambda for, as are the three below. */
	public interface OverloadDiamond extends ClasspathParamStringSam, IntegerParamSam {}

	public interface ArityOverloadDiamond extends ClasspathParamStringSam, NoArgVoidSam {}

	public interface LastParamOverloadDiamond extends StringIntegerSinkSam, StringLongSinkSam {}

	public interface FirstParamOverloadDiamond extends IntegerStringSinkSam, LongStringSinkSam {}

	/** {@code ClasspathMethodGenericDiamond} with the generic half listed second; javac refuses a lambda for it. */
	public interface MethodGenericReversedDiamond extends ClasspathObjectSam, ClasspathMethodGenericReturnSam {}

	@FunctionalInterface
	public interface SharedBoxReversedDiamond<T> extends ClasspathSecondBoxSam<T>, ClasspathBoxSam<T> {}

	@FunctionalInterface
	public interface SharedVarargsBoxReversedDiamond<T> extends ClasspathArrayBoxSam<T>, ClasspathVarargsBoxSam<T> {}

	public interface RawListVarargsSam {
		@Nonnull
		List m(@Nonnull String... parts);
	}

	public interface StringListArrayParamSam {
		@Nonnull
		List<String> m(@Nonnull String[] parts);
	}

	public interface StringListVarargsSam {
		@Nonnull
		List<String> m(@Nonnull String... parts);
	}

	public interface RawListArrayParamSam {
		@Nonnull
		List m(@Nonnull String[] parts);
	}

	@FunctionalInterface
	public interface RawVarargsFirstDiamond extends RawListVarargsSam, StringListArrayParamSam {}

	@FunctionalInterface
	public interface RawVarargsLastDiamond extends StringListArrayParamSam, RawListVarargsSam {}

	@FunctionalInterface
	public interface StringVarargsFirstDiamond extends StringListVarargsSam, RawListArrayParamSam {}

	@FunctionalInterface
	public interface StringVarargsLastDiamond extends RawListArrayParamSam, StringListVarargsSam {}

	@FunctionalInterface
	public interface RawListBothDiamond extends RawListVarargsSam, RawListArrayParamSam {}

	public interface ObjectVarargsSam {
		@Nonnull
		Object m(@Nonnull String... parts);
	}

	public interface StringArrayParamSam {
		@Nonnull
		String m(@Nonnull String[] parts);
	}

	@FunctionalInterface
	public interface DominatedVarargsDiamond extends ObjectVarargsSam, StringArrayParamSam {}

	@FunctionalInterface
	public interface ListArrayReversedDiamond extends ClasspathListArraySam, ClasspathObjectArraySam {}

	public interface ObjectGridSam {
		@Nonnull
		Object[][] m();
	}

	public interface ListGridSam {
		@Nonnull
		List<String>[][] m();
	}

	@FunctionalInterface
	public interface ListGridDiamond extends ObjectGridSam, ListGridSam {}

	@FunctionalInterface
	public interface ListGridOverArrayDiamond extends ClasspathObjectArraySam, ListGridSam {}

	public interface ArrayArgListArraySam {
		@Nonnull
		List<String[]>[] m();
	}

	@FunctionalInterface
	public interface ArrayArgListArrayDiamond extends ClasspathObjectArraySam, ArrayArgListArraySam {}

	public interface MapArraySam {
		@Nonnull
		Map<String, List<Integer>>[] m();
	}

	@FunctionalInterface
	public interface MapArrayDiamond extends ClasspathObjectArraySam, MapArraySam {}

	public interface ThreadStateSam {
		@Nonnull
		State m();
	}

	@FunctionalInterface
	public interface ThreadStateDiamond extends ClasspathObjectSam, ThreadStateSam {}

	public interface ThreadStateArraySam {
		@Nonnull
		State[] m();
	}

	@FunctionalInterface
	public interface ThreadStateArrayDiamond extends ClasspathObjectArraySam, ThreadStateArraySam {}

	public interface EntrySam {
		@Nonnull
		Entry<String, Integer> m();
	}

	@FunctionalInterface
	public interface EntryDiamond extends ClasspathObjectSam, EntrySam {}

	public interface LeafSam {
		@Nonnull
		TwoLevelLeaf m();
	}

	@FunctionalInterface
	public interface LeafDiamond extends ClasspathObjectSam, LeafSam {}

	public interface StringGridSam {
		@Nonnull
		String[][] m();
	}

	@FunctionalInterface
	public interface StringGridDiamond extends ObjectGridSam, StringGridSam {}

	public interface IntGridSam {
		@Nonnull
		int[][] m();
	}

	@FunctionalInterface
	public interface IntGridDiamond extends ClasspathObjectArraySam, IntGridSam {}

	public interface BooleanSam {
		boolean m();
	}

	public interface SecondBooleanSam {
		boolean m();
	}

	@FunctionalInterface
	public interface BooleanDiamond extends BooleanSam, SecondBooleanSam {}

	public interface ByteSam {
		byte m();
	}

	public interface SecondByteSam {
		byte m();
	}

	@FunctionalInterface
	public interface ByteDiamond extends ByteSam, SecondByteSam {}

	public interface CharSam {
		char m();
	}

	public interface SecondCharSam {
		char m();
	}

	@FunctionalInterface
	public interface CharDiamond extends CharSam, SecondCharSam {}

	public interface DoubleSam {
		double m();
	}

	public interface SecondDoubleSam {
		double m();
	}

	@FunctionalInterface
	public interface DoubleDiamond extends DoubleSam, SecondDoubleSam {}

	public interface FloatSam {
		float m();
	}

	public interface SecondFloatSam {
		float m();
	}

	@FunctionalInterface
	public interface FloatDiamond extends FloatSam, SecondFloatSam {}

	public interface IntSam {
		int m();
	}

	public interface SecondIntSam {
		int m();
	}

	@FunctionalInterface
	public interface IntDiamond extends IntSam, SecondIntSam {}

	public interface LongSam {
		long m();
	}

	public interface SecondLongSam {
		long m();
	}

	@FunctionalInterface
	public interface LongDiamond extends LongSam, SecondLongSam {}

	public interface ShortSam {
		short m();
	}

	public interface SecondShortSam {
		short m();
	}

	@FunctionalInterface
	public interface ShortDiamond extends ShortSam, SecondShortSam {}

	@FunctionalInterface
	public interface BoundedBoxNumberDiamond<T extends Number> extends ClasspathBoxSam<T>, ClasspathNumberSam {}

	@FunctionalInterface
	public interface BoundedBoxNumberReversedDiamond<T extends Number> extends ClasspathNumberSam, ClasspathBoxSam<T> {}

	public interface NumberBoxSam<T extends Number> {
		@Nonnull
		T m();
	}

	public interface IntegerSam {
		@Nonnull
		Integer m();
	}

	public interface IntersectionBoxSam<T extends Comparable<T> & Serializable> {
		@Nonnull
		T m();
	}

	public interface RawComparableSam {
		@Nonnull
		Comparable m();
	}

	public interface SerializableSam {
		@Nonnull
		Serializable m();
	}

	@FunctionalInterface
	public interface BoxObjectDiamond<T> extends ClasspathBoxSam<T>, ClasspathObjectSam {}

	@FunctionalInterface
	public interface BoxObjectReversedDiamond<T> extends ClasspathObjectSam, ClasspathBoxSam<T> {}

	@FunctionalInterface
	public interface StringBoundBoxDiamond<T extends String> extends ClasspathBoxSam<T>, ClasspathStringSam {}

	@FunctionalInterface
	public interface StringBoundBoxReversedDiamond<T extends String> extends ClasspathStringSam, ClasspathBoxSam<T> {}

	@FunctionalInterface
	public interface NumberBoxNumberDiamond<T extends Number> extends NumberBoxSam<T>, ClasspathNumberSam {}

	@FunctionalInterface
	public interface NumberBoxNumberReversedDiamond<T extends Number> extends ClasspathNumberSam, NumberBoxSam<T> {}

	@FunctionalInterface
	public interface NumberBoxIntegerDiamond<T extends Integer> extends NumberBoxSam<T>, IntegerSam {}

	@FunctionalInterface
	public interface NumberBoxIntegerReversedDiamond<T extends Integer> extends IntegerSam, NumberBoxSam<T> {}

	@FunctionalInterface
	public interface NumberBoxObjectDiamond<T extends Number> extends NumberBoxSam<T>, ClasspathObjectSam {}

	@FunctionalInterface
	public interface NumberBoxObjectReversedDiamond<T extends Number> extends ClasspathObjectSam, NumberBoxSam<T> {}

	public interface StringBoxSam<T extends String> {
		@Nonnull
		T m();
	}

	@FunctionalInterface
	public interface StringBoxSplitDiamond<T extends String> extends StringBoxSam<T>, RawComparableSam, SerializableSam {}

	@FunctionalInterface
	public interface StringBoxSplitReversedDiamond<T extends String> extends RawComparableSam, SerializableSam, StringBoxSam<T> {}

	public interface ComparableBoxSam<T extends Comparable<T>> {
		@Nonnull
		T m();
	}

	public interface SerializableBoxSam<T extends Serializable> {
		@Nonnull
		T m();
	}

	@FunctionalInterface
	public interface IntersectionSplitDiamond<T extends Comparable<T> & Serializable> extends ComparableBoxSam<T>, SerializableBoxSam<T> {}

	@FunctionalInterface
	public interface IntersectionSplitReversedDiamond<T extends Comparable<T> & Serializable> extends SerializableBoxSam<T>, ComparableBoxSam<T> {}

	public interface StringListBoxSam<T extends List<String>> {
		@Nonnull
		T m();
	}

	public interface StringListSam {
		@Nonnull
		List<String> m();
	}

	@FunctionalInterface
	public interface StringListTieDiamond<T extends List<String>> extends StringListBoxSam<T>, StringListSam {}

	@FunctionalInterface
	public interface StringListBoxObjectDiamond<T extends List<String>> extends StringListBoxSam<T>, ClasspathObjectSam {}

	@FunctionalInterface
	public interface StringListBoxObjectReversedDiamond<T extends List<String>> extends ClasspathObjectSam, StringListBoxSam<T> {}

	public interface NumberArrayBoxSam<T extends Number> {
		@Nonnull
		T[] m();
	}

	@FunctionalInterface
	public interface NumberArrayBoxDiamond<T extends Number> extends NumberArrayBoxSam<T>, ClasspathObjectArraySam {}

	@FunctionalInterface
	public interface NumberArrayBoxReversedDiamond<T extends Number> extends ClasspathObjectArraySam, NumberArrayBoxSam<T> {}

	@FunctionalInterface
	public interface NumberChainBoxDiamond<T extends Number, U extends T> extends NumberBoxSam<U>, ClasspathBoxSam<T> {}

	@FunctionalInterface
	public interface NumberChainBoxReversedDiamond<T extends Number, U extends T> extends ClasspathBoxSam<T>, NumberBoxSam<U> {}

	@FunctionalInterface
	public interface MixedBoundTripleDiamond<T extends Number, U extends T> extends NumberBoxSam<U>, ClasspathBoxSam<T>, ClasspathNumberSam {}

	@FunctionalInterface
	public interface MixedBoundTripleReversedDiamond<T extends Number, U extends T> extends ClasspathNumberSam, ClasspathBoxSam<T>, NumberBoxSam<U> {}

	@FunctionalInterface
	public interface ListOfBoxDiamond<T> extends ClasspathBoxSam<List<T>>, RawListSam {}

	@FunctionalInterface
	public interface ListOfBoxReversedDiamond<T> extends RawListSam, ClasspathBoxSam<List<T>> {}

	@FunctionalInterface
	public interface ListBoundBoxDiamond<T extends List<?>> extends ClasspathBoxSam<T>, RawListSam {}

	@FunctionalInterface
	public interface ListBoundBoxReversedDiamond<T extends List<?>> extends RawListSam, ClasspathBoxSam<T> {}

	@FunctionalInterface
	public interface BoxArrayObjectArrayDiamond<T> extends ClasspathBoxArraySam<T>, ClasspathObjectArraySam {}

	@FunctionalInterface
	public interface BoxArrayObjectArrayReversedDiamond<T> extends ClasspathObjectArraySam, ClasspathBoxArraySam<T> {}

	@FunctionalInterface
	public interface BoundedBoxArrayNumberDiamond<T extends Number> extends ClasspathBoxArraySam<T>, ClasspathNumberArraySam {}

	@FunctionalInterface
	public interface BoundedBoxArrayNumberReversedDiamond<T extends Number> extends ClasspathNumberArraySam, ClasspathBoxArraySam<T> {}

	@FunctionalInterface
	public interface IntersectionComparableDiamond<T extends Comparable<T> & Serializable> extends IntersectionBoxSam<T>, RawComparableSam {}

	@FunctionalInterface
	public interface IntersectionComparableReversedDiamond<T extends Comparable<T> & Serializable> extends RawComparableSam, IntersectionBoxSam<T> {}

	@FunctionalInterface
	public interface IntersectionSerializableDiamond<T extends Comparable<T> & Serializable> extends IntersectionBoxSam<T>, SerializableSam {}

	@FunctionalInterface
	public interface IntersectionSerializableReversedDiamond<T extends Comparable<T> & Serializable> extends SerializableSam, IntersectionBoxSam<T> {}

	public interface UnboundedListSinkSam {
		void m(@Nonnull List<?> values);
	}

	public interface SecondUnboundedListSinkSam {
		void m(@Nonnull List<?> values);
	}

	public interface ObjectBoundListSinkSam {
		void m(@Nonnull List<? extends Object> values);
	}

	public interface NumberBoundListSinkSam {
		void m(@Nonnull List<? extends Number> values);
	}

	public interface SecondNumberBoundListSinkSam {
		void m(@Nonnull List<? extends Number> values);
	}

	public interface IntegerFloorListSinkSam {
		void m(@Nonnull List<? super Integer> values);
	}

	public interface SecondIntegerFloorListSinkSam {
		void m(@Nonnull List<? super Integer> values);
	}

	public interface WildBoundBoxSam<T> {
		void m(@Nonnull List<? extends T> values);
	}

	public interface WildFloorBoxSam<T> {
		void m(@Nonnull List<? super T> values);
	}

	public interface OuterVarItemSinkSam<T> {
		void m(@Nonnull OuterBox<T>.Item item);
	}

	public interface StringListGridSinkSam {
		void m(@Nonnull List<String>[][] values);
	}

	public interface SecondWildBoundBoxSam<T> {
		void m(@Nonnull List<? extends T> values);
	}

	public interface StringBoundListSinkSam {
		void m(@Nonnull List<? extends String> values);
	}

	public interface IntegerBoundListSinkSam {
		void m(@Nonnull List<? extends Integer> values);
	}

	public interface NestedWildListSinkSam {
		void m(@Nonnull List<List<? extends Number>> values);
	}

	public interface SecondNestedWildListSinkSam {
		void m(@Nonnull List<List<? extends Number>> values);
	}

	public interface WildListArraySinkSam {
		void m(@Nonnull List<? extends Number>[] values);
	}

	public interface SecondWildListArraySinkSam {
		void m(@Nonnull List<? extends Number>[] values);
	}

	public interface WildListVarargsSinkSam {
		void m(@Nonnull List<? extends Number>... values);
	}

	public interface SecondWildListVarargsSinkSam {
		void m(@Nonnull List<? extends Number>... values);
	}

	public interface WildTripleSinkSam {
		void m(@Nonnull List<? extends Number> first, @Nonnull List<? super Integer> second, @Nonnull List<?> third);
	}

	public interface SecondWildTripleSinkSam {
		void m(@Nonnull List<? extends Number> first, @Nonnull List<? super Integer> second, @Nonnull List<?> third);
	}

	public interface WildMapSinkSam {
		void m(@Nonnull Map<? extends Number, ? super Integer> values);
	}

	public interface SecondWildMapSinkSam {
		void m(@Nonnull Map<? extends Number, ? super Integer> values);
	}

	public interface AnnotatedWildListSinkSam {
		void m(@Nonnull List<@TypeUseMarker ? extends Number> values);
	}

	public interface AnnotatedBoundListSinkSam {
		void m(@Nonnull List<? extends @TypeUseMarker Number> values);
	}

	public interface RecursiveWildBoundSam<T extends Comparable<T>> {
		void m(@Nonnull List<? extends Comparable<? super T>> values);
	}

	public interface SecondRecursiveWildBoundSam<T extends Comparable<T>> {
		void m(@Nonnull List<? extends Comparable<? super T>> values);
	}

	public interface OwnerWildListSinkSam {
		void m(@Nonnull List<? extends OuterBox<String>.Item> values);
	}

	public interface SecondOwnerWildListSinkSam {
		void m(@Nonnull List<? extends OuterBox<String>.Item> values);
	}

	public interface WildArrayBoundListSinkSam {
		void m(@Nonnull List<? extends Number[]> values);
	}

	public interface SecondWildArrayBoundListSinkSam {
		void m(@Nonnull List<? extends Number[]> values);
	}

	public interface WildRawBoxSam<T> {
		void m(@Nonnull List<? extends Number> values);
	}

	public interface StringListSinkSam {
		void m(@Nonnull List<String> values);
	}

	public interface SecondStringListSinkSam {
		void m(@Nonnull List<String> values);
	}

	public interface StringCollectionSinkSam {
		void m(@Nonnull Collection<String> values);
	}

	public interface NumberParamSam {
		void m(@Nonnull Number value);
	}

	public interface ObjectParamSam {
		void m(@Nonnull Object value);
	}

	public interface ComparableParamSam {
		void m(@Nonnull Comparable value);
	}

	public interface ListBoxSam<T> {
		void m(@Nonnull List<T> values);
	}

	public interface RawStringListBoxSam<T> {
		void m(@Nonnull List<String> values);
	}

	public interface RawIntegerListBoxSam<T> {
		void m(@Nonnull List<Integer> values);
	}

	public interface RawListArraySinkSam {
		void m(@Nonnull List[] values);
	}

	public interface StringListArraySinkSam {
		void m(@Nonnull List<String>[] values);
	}

	public interface RawListVarargsSinkSam {
		void m(@Nonnull List... values);
	}

	public interface StringListVarargsSinkSam {
		void m(@Nonnull List<String>... values);
	}

	public interface RawListGridSinkSam {
		void m(@Nonnull List[][] values);
	}

	public interface ObjectArraySinkSam {
		void m(@Nonnull Object[] values);
	}

	public interface StringListWildClassSinkSam {
		void m(@Nonnull List<String> values, @Nonnull Class<?> type);
	}

	public interface RawListRawClassSinkSam {
		void m(@Nonnull List values, @Nonnull Class type);
	}

	public interface RawOwnerItemSinkSam {
		void m(@Nonnull OuterBox.Item item);
	}

	public interface ObjectStringListSam {
		@Nonnull
		Object m(@Nonnull List<String> values);
	}

	public interface StringRawListSam {
		@Nonnull
		String m(@Nonnull List values);
	}

	public interface StringStringListSam {
		@Nonnull
		String m(@Nonnull List<String> values);
	}

	public interface ObjectRawListSam {
		@Nonnull
		Object m(@Nonnull List values);
	}

	public interface StringListStringListSam {
		@Nonnull
		List<String> m(@Nonnull List<String> values);
	}

	public interface RawListRawListSam {
		@Nonnull
		List m(@Nonnull List values);
	}

	public interface BoxStringListSam<T> {
		@Nonnull
		T m(@Nonnull List<String> values);
	}

	public interface BoxRawListSam<T> {
		@Nonnull
		T m(@Nonnull List values);
	}

	/** javac accepts it raw, wildcarded and as {@code <Object>}, and refuses {@code <String>}: {@code Object} must erase to a subtype of the other return. */
	@FunctionalInterface
	public interface UnknownReturnOtherDiamond<T> extends BoxStringListSam<T>, ObjectRawListSam {}

	/** javac accepts it raw, wildcarded and as {@code <String>}, where its lambda returns a {@code String}. */
	@FunctionalInterface
	public interface UnknownReturnSubsignatureDiamond<T> extends BoxRawListSam<T>, ObjectStringListSam {}

	/** Binds {@link ClasspathParamBoxSam} to {@code String}, which a raw use of it erases away again (JLS 4.8). */
	public interface StringBoxMidSam<U> extends ClasspathParamBoxSam<String> {}

	public interface RawStringBoxMidChild extends StringBoxMidSam {}

	public interface RawStringListBoxChild extends RawStringListBoxSam {}

	public interface RawBoxChild extends ClasspathBoxSam {}

	public interface RawBoxGrandchild extends RawBoxChild {}

	public interface RawBelowParamMid<U> extends ClasspathParamBoxSam {}

	public interface ParamOverRawChild extends RawBelowParamMid<String> {}

	public interface RawGenericVarargsChild extends GenericVarargsSam {}

	public static class StaticListBox<T> {
		@CheckReturnValue
		@Nonnull
		public static List<String> m(@Nonnull List<String> values) {
			return values;
		}

		@CheckReturnValue
		@Nonnull
		public List<String> i(@Nonnull List<String> values) {
			return values;
		}
	}

	/** A raw superclass erases its instance members but not its static ones (JLS 4.8). */
	public static class RawStaticListChild extends StaticListBox {}

	public static class ListFieldBox<T> {
		public class Inner {
			@Nullable
			public List<String> names;
		}

		@Nullable
		public static List<String> shared;

		@Nullable
		public List<String> items;
	}

	/** A raw superclass erases its instance fields but not its static ones (JLS 4.8). */
	public static class RawListFieldChild extends ListFieldBox {}

	public static class StringListFieldChild extends ListFieldBox<String> {}

	public static class PlainListFieldBase {
		@Nullable
		public List<String> plain;
	}

	public static class GenericOverPlainListField<T> extends PlainListFieldBase {}

	public interface GenericOverStringListSink<T> extends StringListSinkSam {}

	public interface RawOverStringListSinkChild extends GenericOverStringListSink {}

	@FunctionalInterface
	public interface RawOverStringListSinkDiamond extends GenericOverStringListSink, SecondStringListSinkSam {}

	public static class GenericOuter<T> {
		public abstract class Inner {
			@Nonnull
			public abstract List<String> get();
		}

		public interface Nested {
			@Nonnull
			List<String> get();
		}
	}

	public abstract static class RawInnerChild<U> extends GenericOuter<U>.Inner {
		RawInnerChild(@Nonnull GenericOuter<U> outer) {
			outer.super();
		}
	}

	public abstract static class RawInnerGrandchild extends RawInnerChild {
		RawInnerGrandchild(@Nonnull GenericOuter<?> outer) {
			super(outer);
		}
	}

	public interface NestedChild<U> extends GenericOuter.Nested {}

	public interface RawNestedGrandchild extends NestedChild {}

	public interface OuterInnerSam {
		@Nonnull
		GenericOuter<String>.Inner m();
	}

	public interface InnerChildSam {
		@Nonnull
		RawInnerChild<String> m();
	}

	public interface RawInnerSam {
		@Nonnull
		GenericOuter.Inner m();
	}

	@FunctionalInterface
	public interface InnerChildDiamond extends OuterInnerSam, InnerChildSam {}

	@FunctionalInterface
	public interface InnerChildReversedDiamond extends InnerChildSam, OuterInnerSam {}

	@FunctionalInterface
	public interface RawInnerDiamond extends OuterInnerSam, RawInnerSam {}

	@FunctionalInterface
	public interface RawInnerReversedDiamond extends RawInnerSam, OuterInnerSam {}

	@FunctionalInterface
	public interface UnboundedSinkDiamond extends UnboundedListSinkSam, SecondUnboundedListSinkSam {}

	@FunctionalInterface
	public interface ObjectBoundSinkDiamond extends UnboundedListSinkSam, ObjectBoundListSinkSam {}

	@FunctionalInterface
	public interface ObjectBoundSinkReversedDiamond extends ObjectBoundListSinkSam, UnboundedListSinkSam {}

	@FunctionalInterface
	public interface NumberBoundSinkDiamond extends NumberBoundListSinkSam, SecondNumberBoundListSinkSam {}

	@FunctionalInterface
	public interface IntegerFloorSinkDiamond extends IntegerFloorListSinkSam, SecondIntegerFloorListSinkSam {}

	@FunctionalInterface
	public interface WildBoundBoxDiamond<T> extends WildBoundBoxSam<T>, SecondWildBoundBoxSam<T> {}

	@FunctionalInterface
	public interface SubstitutedWildBoundDiamond extends WildBoundBoxSam<String>, StringBoundListSinkSam {}

	@FunctionalInterface
	public interface SubstitutedWildFloorDiamond extends WildFloorBoxSam<Integer>, IntegerFloorListSinkSam {}

	@FunctionalInterface
	public interface NestedWildSinkDiamond extends NestedWildListSinkSam, SecondNestedWildListSinkSam {}

	@FunctionalInterface
	public interface WildListArraySinkDiamond extends WildListArraySinkSam, SecondWildListArraySinkSam {}

	@FunctionalInterface
	public interface WildListVarargsSinkDiamond extends WildListVarargsSinkSam, SecondWildListVarargsSinkSam {}

	@FunctionalInterface
	public interface WildTripleSinkDiamond extends WildTripleSinkSam, SecondWildTripleSinkSam {}

	@FunctionalInterface
	public interface WildMapSinkDiamond extends WildMapSinkSam, SecondWildMapSinkSam {}

	@FunctionalInterface
	public interface WildArgSinkDiamond extends ClasspathParamBoxSam<List<? extends Number>>, SecondParamBoxSam<List<? extends Number>> {}

	@FunctionalInterface
	public interface WildArgMixedSinkDiamond extends ClasspathParamBoxSam<List<? extends Number>>, NumberBoundListSinkSam {}

	@FunctionalInterface
	public interface WildArgMixedSinkReversedDiamond extends NumberBoundListSinkSam, ClasspathParamBoxSam<List<? extends Number>> {}

	@FunctionalInterface
	public interface AnnotatedWildSinkDiamond extends AnnotatedWildListSinkSam, NumberBoundListSinkSam {}

	@FunctionalInterface
	public interface AnnotatedBoundSinkDiamond extends AnnotatedBoundListSinkSam, NumberBoundListSinkSam {}

	@FunctionalInterface
	public interface RecursiveWildBoundDiamond<T extends Comparable<T>> extends RecursiveWildBoundSam<T>, SecondRecursiveWildBoundSam<T> {}

	@FunctionalInterface
	public interface OwnerTypeWildSinkDiamond extends OwnerWildListSinkSam, SecondOwnerWildListSinkSam {}

	@FunctionalInterface
	public interface SubstitutedOwnerVarDiamond extends OuterVarItemSinkSam<String>, OuterItemSinkSam {}

	@FunctionalInterface
	public interface WildBoundArraySinkDiamond extends WildArrayBoundListSinkSam, SecondWildArrayBoundListSinkSam {}

	@FunctionalInterface
	public interface RawUnboundedSinkDiamond extends RawListSinkSam, UnboundedListSinkSam {}

	@FunctionalInterface
	public interface RawUnboundedSinkReversedDiamond extends UnboundedListSinkSam, RawListSinkSam {}

	@FunctionalInterface
	public interface RawWildBoxDiamond extends WildRawBoxSam, IntegerBoundListSinkSam {}

	@FunctionalInterface
	public interface RawWildBoxEqualDiamond extends WildRawBoxSam, NumberBoundListSinkSam {}

	@FunctionalInterface
	public interface RawWildBoxReversedDiamond extends IntegerBoundListSinkSam, WildRawBoxSam {}

	@FunctionalInterface
	public interface RawStringListSinkDiamond extends RawListSinkSam, StringListSinkSam {}

	@FunctionalInterface
	public interface RawStringListSinkReversedDiamond extends StringListSinkSam, RawListSinkSam {}

	@FunctionalInterface
	public interface RawBoundedWildSinkDiamond extends RawListSinkSam, NumberBoundListSinkSam {}

	@FunctionalInterface
	public interface RawBoundedWildSinkReversedDiamond extends NumberBoundListSinkSam, RawListSinkSam {}

	@FunctionalInterface
	public interface RawVarListSinkDiamond<T> extends RawListSinkSam, ClasspathParamBoxSam<List<T>> {}

	public interface RawCollectionOverloadDiamond extends RawListSinkSam, StringCollectionSinkSam {}

	@FunctionalInterface
	public interface RawNumberBoxMatchDiamond extends ClasspathParamNumberBoxSam, NumberParamSam {}

	@FunctionalInterface
	public interface RawNumberBoxMatchReversedDiamond extends NumberParamSam, ClasspathParamNumberBoxSam {}

	public interface RawNumberBoxConflictDiamond extends ClasspathParamNumberBoxSam, IntegerParamSam {}

	@FunctionalInterface
	public interface RawBoxObjectDiamond extends ClasspathParamBoxSam, ObjectParamSam {}

	@FunctionalInterface
	public interface RawBoxObjectReversedDiamond extends ObjectParamSam, ClasspathParamBoxSam {}

	public interface RawBoxListBoxDiamond extends ClasspathParamBoxSam, ListBoxSam {}

	@FunctionalInterface
	public interface RawListBoxStringDiamond extends ListBoxSam, ClasspathParamBoxSam<List<String>> {}

	@FunctionalInterface
	public interface RawListBoxStringReversedDiamond extends ClasspathParamBoxSam<List<String>>, ListBoxSam {}

	public interface RawBoxVarListDiamond<T> extends ClasspathParamBoxSam, ListBoxSam<T> {}

	@FunctionalInterface
	public interface RawListPairBoxDiamond extends RawStringListBoxSam, RawIntegerListBoxSam {}

	/** javac reads {@code m(T)} beside {@code m(Object)} as no function type: a class type variable never erases to make a subsignature. */
	public interface ErasedVarSinkDiamond<T> extends ClasspathParamBoxSam<T>, ObjectParamSam {}

	public interface ErasedVarSinkReversedDiamond<T> extends ObjectParamSam, ClasspathParamBoxSam<T> {}

	public interface BoundedErasedVarSinkDiamond<T extends Number> extends ClasspathParamBoxSam<T>, NumberParamSam {}

	public interface IntersectionErasedVarDiamond<T extends Number & Comparable<T>> extends ClasspathParamBoxSam<T>, NumberParamSam {}

	public interface IntersectionSecondBoundDiamond<T extends Number & Comparable<T>> extends ClasspathParamBoxSam<T>, ComparableParamSam {}

	public interface ErasedVarArraySinkDiamond<T> extends ArrayParamBoxSam<T>, ObjectArraySinkSam {}

	@FunctionalInterface
	public interface RawArraySinkDiamond extends RawListArraySinkSam, StringListArraySinkSam {}

	@FunctionalInterface
	public interface RawArraySinkReversedDiamond extends StringListArraySinkSam, RawListArraySinkSam {}

	@FunctionalInterface
	public interface RawVarargsListSinkDiamond extends RawListVarargsSinkSam, StringListArraySinkSam {}

	@FunctionalInterface
	public interface StringVarargsRawArrayDiamond extends StringListVarargsSinkSam, RawListArraySinkSam {}

	public interface RawGridArrayOverloadDiamond extends RawListGridSinkSam, StringListArraySinkSam {}

	@FunctionalInterface
	public interface RawGridSinkDiamond extends RawListGridSinkSam, StringListGridSinkSam {}

	@FunctionalInterface
	public interface RawGridSinkReversedDiamond extends StringListGridSinkSam, RawListGridSinkSam {}

	@FunctionalInterface
	public interface RawArrayBoxObjectDiamond extends ArrayParamBoxSam, ObjectArraySinkSam {}

	@FunctionalInterface
	public interface RawClassPairDiamond extends StringListWildClassSinkSam, RawListRawClassSinkSam {}

	@FunctionalInterface
	public interface RawClassPairReversedDiamond extends RawListRawClassSinkSam, StringListWildClassSinkSam {}

	@FunctionalInterface
	public interface RawOwnerItemSinkDiamond extends RawOwnerItemSinkSam, OuterItemSinkSam {}

	@FunctionalInterface
	public interface RawOwnerItemSinkReversedDiamond extends OuterItemSinkSam, RawOwnerItemSinkSam {}

	@FunctionalInterface
	public interface TripleRawFirstDiamond extends RawListSinkSam, StringListSinkSam, SecondStringListSinkSam {}

	@FunctionalInterface
	public interface TripleRawMiddleDiamond extends StringListSinkSam, RawListSinkSam, SecondStringListSinkSam {}

	@FunctionalInterface
	public interface TripleRawLastDiamond extends StringListSinkSam, SecondStringListSinkSam, RawListSinkSam {}

	@FunctionalInterface
	public interface ReturnFromSubsignatureDiamond extends ObjectStringListSam, StringRawListSam {}

	@FunctionalInterface
	public interface ReturnFromSubsignatureReversedDiamond extends StringRawListSam, ObjectStringListSam {}

	public interface ReturnNotSubstitutableDiamond extends StringStringListSam, ObjectRawListSam {}

	/** javac refuses both orders: the subsignature's {@code Object} return fits under one other candidate's but not the next's. */
	public interface OthersOrderDiamond extends ObjectRawListSam, ObjectStringListSam, StringStringListSam {}

	public interface OthersOrderReversedDiamond extends ObjectRawListSam, StringStringListSam, ObjectStringListSam {}

	@FunctionalInterface
	public interface RankedPairOtherDiamond extends StringRawListSam, ObjectRawListSam, ObjectStringListSam {}

	@FunctionalInterface
	public interface RankedPairOtherReversedDiamond extends ObjectRawListSam, StringRawListSam, ObjectStringListSam {}

	@FunctionalInterface
	public interface RawReturnFromSubsignatureDiamond extends StringListStringListSam, RawListRawListSam {}

	@FunctionalInterface
	public interface RawReturnFromSubsignatureReversedDiamond extends RawListRawListSam, StringListStringListSam {}

	public interface RawThroughBoundDiamond extends StringBoxMidSam, ClasspathParamStringSam {}

	@FunctionalInterface
	public interface RawThroughBoundObjectDiamond extends StringBoxMidSam, ObjectParamSam {}

	@FunctionalInterface
	public interface RawListArrayReversedDiamond extends ClasspathListArraySam, ClasspathRawListArraySam {}

	public interface RawListGridSam {
		@Nonnull
		List[][] m();
	}

	@FunctionalInterface
	public interface RawListGridDiamond extends RawListGridSam, ListGridSam {}

	public interface WildListArraySam {
		@Nonnull
		List<?>[] m();
	}

	@FunctionalInterface
	public interface WildListArrayDiamond extends WildListArraySam, ClasspathListArraySam {}

	@FunctionalInterface
	public interface WildcardListReversedDiamond extends ClasspathIntegerListSam, ClasspathWildcardListSam {}

	public interface SuperListSam {
		@Nonnull
		List<? super Integer> m();
	}

	@FunctionalInterface
	public interface SuperListDiamond extends SuperListSam, ClasspathIntegerListSam {}

	public interface UnboundedListSam {
		@Nonnull
		List<?> m();
	}

	@FunctionalInterface
	public interface UnboundedListDiamond extends UnboundedListSam, ClasspathIntegerListSam {}

	public interface WildMapSam {
		@Nonnull
		Map<?, ?> m();
	}

	public interface NestedLastMapSam {
		@Nonnull
		Map<String, Map<Integer, Long>> m();
	}

	@FunctionalInterface
	public interface NestedLastMapDiamond extends WildMapSam, NestedLastMapSam {}

	public interface NestedFirstMapSam {
		@Nonnull
		Map<Map<Integer, Long>, String> m();
	}

	@FunctionalInterface
	public interface NestedFirstMapDiamond extends WildMapSam, NestedFirstMapSam {}

	public interface ArrayArgMapSam {
		@Nonnull
		Map<String[], List<Integer>[]> m();
	}

	@FunctionalInterface
	public interface ArrayArgMapDiamond extends WildMapSam, ArrayArgMapSam {}

	public interface StringWildMapSam {
		@Nonnull
		Map<String, ?> m();
	}

	public interface StringListMapSam {
		@Nonnull
		Map<String, List<Integer>> m();
	}

	@FunctionalInterface
	public interface PartialWildMapDiamond extends StringWildMapSam, StringListMapSam {}

	/** A lambda may not target it, being sealed, while its permitted subinterface is open to one. */
	public sealed interface SealedSam permits NonSealedSamChild {
		@Nonnull
		String m();
	}

	@FunctionalInterface
	public non-sealed interface NonSealedSamChild extends SealedSam {}

	/** {@code clone} is protected in {@link Object}, so a public abstract restatement is no method an instance inherits. */
	@FunctionalInterface
	public interface CloneSam {
		@Nonnull
		Object clone();
	}

	@FunctionalInterface
	public interface EqualsStringSam {
		boolean equals(@Nonnull String other);
	}

	public interface EqualsObjectOnly {
		@Override
		boolean equals(Object other);
	}

	public interface HashCodeObjectOnly {
		@Override
		int hashCode();
	}

	@Target(ElementType.TYPE_USE)
	public @interface TypeUseMarker {}

	public interface AnnotatedStringListSam {
		@Nonnull
		List<@TypeUseMarker String> m();
	}

	public interface RawListSam {
		@Nonnull
		List m();
	}

	@FunctionalInterface
	public interface AnnotatedListDiamond extends AnnotatedStringListSam, RawListSam {}

	public interface ReceiverSam {
		void m(ReceiverSam this, @Nonnull String value);
	}

	@FunctionalInterface
	public interface ReceiverDiamond extends ReceiverSam, ClasspathParamStringSam {}

	public static class ProtectedVarargsHolder {
		@CheckReturnValue
		protected int gather(@Nonnull String first, @Nonnull Object... rest) {
			return rest.length;
		}
	}

	public static class StringBag extends AbstractCollection<String> {
		@Override
		public Iterator<String> iterator() {
			return null;
		}

		@Override
		public int size() {
			return 0;
		}
	}

	public static class TwoLevelOuter {
		public static class TwoLevelMid {
			public static class TwoLevelLeaf {
				@CheckReturnValue
				@Nonnull
				public String getValue() {
					return "";
				}
			}
		}
	}

	public static class OuterBox<T> {
		public class Item {
			public class Part {}

			@CheckReturnValue
			@Nullable
			public T value() {
				return null;
			}
		}
	}

	public class PlainInner {}

	@FunctionalInterface
	public interface ListParamSam<T> {
		void accept(@Nonnull List<T> values);
	}

	@FunctionalInterface
	public interface MapParamSam<T> {
		void accept(@Nonnull Map<T, T> values);
	}

	@FunctionalInterface
	public interface ArrayReturnSam<T> {
		@Nonnull
		T[] get();
	}

	@FunctionalInterface
	public interface ObjectGetSam {
		@Nonnull
		Object get();
	}

	@FunctionalInterface
	public interface DoublingSam0<T> {
		@Nonnull
		T get();
	}

	@FunctionalInterface
	public interface DoublingSam1<T> extends DoublingSam0<Map<T, T>> {}

	@FunctionalInterface
	public interface DoublingSam2<T> extends DoublingSam1<Map<T, T>> {}

	@FunctionalInterface
	public interface DoublingSam3<T> extends DoublingSam2<Map<T, T>> {}

	@FunctionalInterface
	public interface DoublingSam4<T> extends DoublingSam3<Map<T, T>> {}

	@FunctionalInterface
	public interface DoublingSam5<T> extends DoublingSam4<Map<T, T>> {}

	@FunctionalInterface
	public interface DoublingSam6<T> extends DoublingSam5<Map<T, T>> {}

	@FunctionalInterface
	public interface DoublingSam7<T> extends DoublingSam6<Map<T, T>> {}

	@FunctionalInterface
	public interface DoublingSam8<T> extends DoublingSam7<Map<T, T>> {}

	@FunctionalInterface
	public interface DoublingDiamond7<T> extends DoublingSam7<T>, ObjectGetSam {}

	@FunctionalInterface
	public interface DoublingDiamond8<T> extends DoublingSam8<T>, ObjectGetSam {}

	public interface WildDoublingSam0<T> {
		void m(@Nonnull T value);
	}

	public interface WildDoublingSam1<T> extends WildDoublingSam0<Map<? extends T, ? extends T>> {}

	public interface WildDoublingSam2<T> extends WildDoublingSam1<Map<? extends T, ? extends T>> {}

	public interface WildDoublingSam3<T> extends WildDoublingSam2<Map<? extends T, ? extends T>> {}

	public interface WildDoublingSam4<T> extends WildDoublingSam3<Map<? extends T, ? extends T>> {}

	public interface WildDoublingSam5<T> extends WildDoublingSam4<Map<? extends T, ? extends T>> {}

	public interface WildDoublingSam6<T> extends WildDoublingSam5<Map<? extends T, ? extends T>> {}

	public interface WildDoublingSam7<T> extends WildDoublingSam6<Map<? extends T, ? extends T>> {}

	public interface WildDoublingSam8<T> extends WildDoublingSam7<Map<? extends T, ? extends T>> {}

	public interface SecondWildDoublingSam0<T> {
		void m(@Nonnull T value);
	}

	public interface SecondWildDoublingSam1<T> extends SecondWildDoublingSam0<Map<? extends T, ? extends T>> {}

	public interface SecondWildDoublingSam2<T> extends SecondWildDoublingSam1<Map<? extends T, ? extends T>> {}

	public interface SecondWildDoublingSam3<T> extends SecondWildDoublingSam2<Map<? extends T, ? extends T>> {}

	public interface SecondWildDoublingSam4<T> extends SecondWildDoublingSam3<Map<? extends T, ? extends T>> {}

	public interface SecondWildDoublingSam5<T> extends SecondWildDoublingSam4<Map<? extends T, ? extends T>> {}

	public interface SecondWildDoublingSam6<T> extends SecondWildDoublingSam5<Map<? extends T, ? extends T>> {}

	public interface SecondWildDoublingSam7<T> extends SecondWildDoublingSam6<Map<? extends T, ? extends T>> {}

	public interface SecondWildDoublingSam8<T> extends SecondWildDoublingSam7<Map<? extends T, ? extends T>> {}

	@FunctionalInterface
	public interface WildDoublingDiamond7<T> extends WildDoublingSam7<T>, SecondWildDoublingSam7<T> {}

	/** javac accepts a lambda for it; its halves' wildcard bounds spell a key past the cap, a deliberate false negative. */
	@FunctionalInterface
	public interface WildDoublingDiamond8<T> extends WildDoublingSam8<T>, SecondWildDoublingSam8<T> {}

	public static class DoublingField0<T> {
		@Nullable
		public T value;
	}

	public static class DoublingField1<T> extends DoublingField0<Map<T, T>> {}

	public static class DoublingField2<T> extends DoublingField1<Map<T, T>> {}

	public static class DoublingField3<T> extends DoublingField2<Map<T, T>> {}

	public static class DoublingField4<T> extends DoublingField3<Map<T, T>> {}

	public static class DoublingField5<T> extends DoublingField4<Map<T, T>> {}

	public static class DoublingField6<T> extends DoublingField5<Map<T, T>> {}

	public static class DoublingField7<T> extends DoublingField6<Map<T, T>> {}

	public static class DoublingField8<T> extends DoublingField7<Map<T, T>> {}

	public static class ArrayField<T> {
		@Nullable
		public T[] values;
	}

	public static class WildField {
		@Nullable
		public List<? extends Number> values;
	}

	public interface StringEcho {
		@Nonnull
		String m(@Nonnull String value);
	}

	public interface StaticIntegerEcho {
		@CheckReturnValue
		@Nonnull
		static Object m(@Nonnull Integer value) {
			return value;
		}

		@Nonnull
		String m(@Nonnull String value);
	}

	public static class InstanceIntegerOverloadEcho implements StringEcho {
		@CheckReturnValue
		@Nonnull
		public Object m(@Nonnull Integer value) {
			return value;
		}

		@Override
		public String m(String value) {
			return value;
		}
	}

	public static class StaticIntegerOverloadEcho implements StringEcho {
		@CheckReturnValue
		@Nonnull
		public static Object m(@Nonnull Integer value) {
			return value;
		}

		@Override
		public String m(String value) {
			return value;
		}
	}

	public interface ObjectEcho {
		@Nonnull
		Object m(@Nonnull Object value);
	}

	public static class StaticNarrowerOverloadEcho implements ObjectEcho {
		@CheckReturnValue
		@Nonnull
		public static Object m(@Nonnull Integer value) {
			return value;
		}

		@Override
		public Object m(Object value) {
			return value;
		}
	}

	public interface StringSupplierEcho {
		@Nonnull
		String m();
	}

	public abstract static class BridgedEchoBase<T> {
		@Nonnull
		public abstract T m();
	}

	public static class BridgedEcho extends BridgedEchoBase<String> implements StringSupplierEcho {
		@Override
		public String m() {
			return "";
		}
	}

	private record NestedMapType(@Nonnull String key, @Nonnull String signature) {}

	private static final char CONSTANT_UTF8 = 1;
	private static final int ACC_BRIDGE = 0x0040;
	private static final int ACC_SYNTHETIC = 0x1000;
	private static final int ACC_VARARGS = 0x0080;
	private static final int CONSTANT_CLASS = 7;
	private static final int CONSTANT_DOUBLE = 6;
	private static final int CONSTANT_LONG = 5;
	private static final int CONSTANT_METHOD_HANDLE = 15;
	private static final int CONSTANT_METHOD_TYPE = 16;
	private static final int CONSTANT_MODULE = 19;
	private static final int CONSTANT_PACKAGE = 20;
	private static final int CONSTANT_STRING = 8;
	private static final Path LINKAGE_PROBE_SOURCES =
			Path.of("src", "test", "resources", "com", "etk2000", "checkstyle", "inputs", "reflectionutil");
	private static final String ABSENT_ARGUMENT_LIST_PARAMETER_SIGNATURE =
			"(Ljava/util/List<Lnope/Gone;>;)Ljava/lang/String;";
	private static final String GENERIC_RETURN_SIGNATURE = "<U:Ljava/lang/Object;>(TU;)TU;";
	private static final String GENERIC_VARARGS_RETURN_SIGNATURE = "<U:Ljava/lang/Object;>([TU;)TU;";
	private static final String MALFORMED_SAM_PARAMETER_SIGNATURE = "(Ljava/util/List<X";
	private static final String SAM_LIST_PARAMETER_SIGNATURE =
			"(Ljava/util/List<Ljava/lang/String;>;)Ljava/lang/String;";
	private static final String SAM_PARAMETER_SIGNATURE = "(TT;)Ljava/lang/String;";
	private static final String STALE_SAM_PARAMETER_SIGNATURE = "(TT;TT;)Ljava/lang/String;";
	private static final String TWO_ARGUMENT_LIST_PARAMETER_SIGNATURE =
			"(Ljava/util/List<Ljava/lang/String;Ljava/lang/Integer;>;)Ljava/lang/String;";
	private static final String VARARGS_SAM_PARAMETER_SIGNATURE = "([TT;)Ljava/lang/String;";
	private static final String WILD_LIST_SIGNATURE = "(Ljava/util/List<+Ljava/lang/Number;>;)Ljava/lang/String;";
	private static boolean linkageProbesDefined;

	@CheckReturnValue
	private static int abstractMethodsNamed(@Nonnull Class<?> clazz, @Nonnull String name) {
		var count = 0;
		for (var method : clazz.getMethods()) {
			if (name.equals(method.getName()) && Modifier.isAbstract(method.getModifiers()))
				++count;
		}
		return count;
	}

	private static Stream<Arguments> applyJavaNamingHeuristicProvider() {
		return Stream.of(
				Arguments.of("", ""),
				Arguments.of(".", "."),
				Arguments.of(".A", ".A"),
				Arguments.of("A.", "A."),
				Arguments.of("A..B", "A..B"),
				Arguments.of("Foo", "Foo"),
				Arguments.of("foo", "foo"),
				Arguments.of("Foo.", "Foo."),
				Arguments.of("foo.", "foo."),
				Arguments.of("a.B", "a.B"),
				Arguments.of("a.B.C", "a.B$C"),
				Arguments.of("A.B", "A$B"),
				Arguments.of("A.B.C", "A$B$C"),
				Arguments.of("com.foo.Bar", "com.foo.Bar"),
				Arguments.of("java.util.Map.Entry", "java.util.Map$Entry"),
				Arguments.of("java.util.AbstractMap.SimpleEntry", "java.util.AbstractMap$SimpleEntry"),
				Arguments.of("com.Foo.bar.Baz", "com.Foo.bar.Baz"),
				Arguments.of("pkg.Outer.lower.Inner", "pkg.Outer.lower.Inner"),
				Arguments.of("Foo.bar", "Foo.bar"),
				Arguments.of("Foo.bar.Baz", "Foo.bar.Baz"),
				Arguments.of("Outer.lower.Inner", "Outer.lower.Inner"),
				Arguments.of("Outer.lower.A.B.C", "Outer.lower.A.B.C"),
				Arguments.of("Outer.A.lower.Inner", "Outer.A.lower.Inner"),
				Arguments.of("Foo.0Bad", "Foo.0Bad"),
				Arguments.of("java.util._NoSuch", "java.util._NoSuch"),
				Arguments.of("java.util.$NoSuch", "java.util.$NoSuch"),
				Arguments.of("java.util.Map$Entry", "java.util.Map$Entry")
		);
	}

	private static Stream<Arguments> collectionInterfaceFqcnTypes() {
		return Stream.of(
				Arguments.of("java.util.List", "java.util.List"),
				Arguments.of("java.util.Map", "java.util.Map"),
				Arguments.of("java.util.ArrayDeque", "java.util.Deque"),
				Arguments.of("java.util.ArrayList", "java.util.List"),
				Arguments.of("java.util.HashMap", "java.util.Map"),
				Arguments.of("java.util.HashSet", "java.util.Set"),
				Arguments.of("java.util.PriorityQueue", "java.util.Queue"),
				Arguments.of("java.util.TreeMap", "java.util.Map"),
				Arguments.of("java.lang.String", null),
				Arguments.of("com.nonexistent.FakeClass", null),
				Arguments.of("com.etk2000.checkstyle.ReflectionUtilTest$StringBag", "java.util.Collection")
		);
	}

	private static void compileProbes(@Nonnull Path dir, @Nonnull String... probes) {
		final var arguments = new ArrayList<String>(List.of("-d", dir.toString()));
		for (var probe : new LinkedHashSet<>(List.of(probes)))
			arguments.add(LINKAGE_PROBE_SOURCES.resolve(probe + ".java").toString());
		assertEquals(0, ToolProvider.getSystemJavaCompiler().run(null, null, null, arguments.toArray(String[]::new)));
	}

	/**
	 * Compiles {@code probe} and defines it renamed with {@code variant} appended, as a class name
	 * defines once per JVM, each constant pool string that is a key of {@code forges} replaced by its
	 * value.
	 */
	@CheckReturnValue
	@Nonnull
	private static Class<?> defineForged(
			@Nonnull Path dir, @Nonnull String probe, @Nonnull String variant, @Nonnull Map<String, String> forges
	) throws Exception {
		compileProbes(dir, probe);
		return MethodHandles.lookup().defineClass(
				rewriteUtf8(forged(probeBytes(dir, probe), forges), renaming(Map.of(probe, probe + variant)))
		);
	}

	@CheckReturnValue
	@Nonnull
	private static Class<?> defineForgedDiamond(
			@Nonnull Path dir,
			@Nonnull String variant,
			@Nonnull String diamond,
			@Nonnull String half,
			@Nonnull String other,
			@Nonnull Map<String, String> halfForges
	) throws Exception {
		return defineForgedDiamond(dir, variant, diamond, half, other, halfForges, Map.of());
	}

	/**
	 * Compiles the forge templates and defines a diamond of {@code half} and {@code other} under
	 * names {@code variant} makes unique, as a class name defines once per JVM. {@code half} gets
	 * each of {@code halfForges}' constant pool strings rewritten first, and {@code other} each of
	 * {@code otherForges}'. {@code diamond} names the template, which extends the matching
	 * {@code Half} placeholder and {@code InputForgeOther} or {@code InputForgeGenericOther} in the
	 * order its name implies.
	 */
	@CheckReturnValue
	@Nonnull
	private static Class<?> defineForgedDiamond(
			@Nonnull Path dir,
			@Nonnull String variant,
			@Nonnull String diamond,
			@Nonnull String half,
			@Nonnull String other,
			@Nonnull Map<String, String> halfForges,
			@Nonnull Map<String, String> otherForges
	) throws Exception {
		return defineForgedDiamond(dir, variant, diamond, half, other, halfForges, otherForges, Map.of());
	}

	/** {@link #defineForgedDiamond} with the diamond's own constant pool strings, its class Signature among them, rewritten by {@code diamondForges} before the renaming. */
	@CheckReturnValue
	@Nonnull
	private static Class<?> defineForgedDiamond(
			@Nonnull Path dir,
			@Nonnull String variant,
			@Nonnull String diamond,
			@Nonnull String half,
			@Nonnull String other,
			@Nonnull Map<String, String> halfForges,
			@Nonnull Map<String, String> otherForges,
			@Nonnull Map<String, String> diamondForges
	) throws Exception {
		final var halfSlot = diamond.replace("Diamond", "Half");
		compileProbes(dir, diamond, halfSlot, "InputForgeOther", "InputForgeGenericOther", half, other);
		final var halfName = half + variant + "Half";
		final var otherName = other + variant + "Other";

		final var lookup = MethodHandles.lookup();
		lookup.defineClass(rewriteUtf8(forged(probeBytes(dir, half), halfForges), renaming(Map.of(half, halfName))));
		lookup.defineClass(
				rewriteUtf8(forged(probeBytes(dir, other), otherForges), renaming(Map.of(other, otherName)))
		);
		return lookup.defineClass(rewriteUtf8(
				forged(probeBytes(dir, diamond), diamondForges),
				renaming(Map.of(
						diamond,
						"InputForgeDiamond" + variant,
						halfSlot,
						halfName,
						"InputForgeOther",
						otherName,
						"InputForgeGenericOther",
						otherName
				))
		));
	}

	/**
	 * {@link #defineForgedDiamond} with three halves, all compiled from {@code forge}, each with its
	 * own constant pool strings rewritten, in {@code InputForgeTripleDiamond}'s order.
	 */
	@CheckReturnValue
	@Nonnull
	private static Class<?> defineForgedTriple(
			@Nonnull Path dir,
			@Nonnull String variant,
			@Nonnull String forge,
			@Nonnull List<Map<String, String>> forges
	) throws Exception {
		final var slots = List.of("InputForgeTripleHalf", "InputForgeOther", "InputForgeThird");
		compileProbes(dir, "InputForgeTripleDiamond", slots.getFirst(), slots.get(1), slots.get(2), forge);
		final var lookup = MethodHandles.lookup();
		final var names = new HashMap<String, String>(Map.of("InputForgeTripleDiamond", "InputForgeDiamond" + variant));
		for (var i = 0; i < slots.size(); ++i) {
			final var name = forge + variant + "Slot" + i;
			lookup.defineClass(
					rewriteUtf8(forged(probeBytes(dir, forge), forges.get(i)), renaming(Map.of(forge, name)))
			);
			names.put(slots.get(i), name);
		}
		return lookup.defineClass(rewriteUtf8(probeBytes(dir, "InputForgeTripleDiamond"), renaming(names)));
	}

	/**
	 * Compiles the probe classes into {@code dir} and defines the field-type holder and the outer
	 * class without the types they name, once per JVM: defining a class a second time fails.
	 */
	private static synchronized void defineLinkageProbes(@Nonnull Path dir) throws Exception {
		if (linkageProbesDefined)
			return;
		final var compiled = ToolProvider.getSystemJavaCompiler().run(
				null,
				null,
				null,
				"-d",
				dir.toString(),
				LINKAGE_PROBE_SOURCES.resolve("InputLinkageProbeMissing.java").toString(),
				LINKAGE_PROBE_SOURCES.resolve("InputLinkageProbeFieldTypeHolder.java").toString(),
				LINKAGE_PROBE_SOURCES.resolve("InputLinkageProbeOuter.java").toString()
		);
		assertEquals(0, compiled);
		final var lookup = MethodHandles.lookup();
		lookup.defineClass(
				Files.readAllBytes(dir.resolve("com/etk2000/checkstyle/InputLinkageProbeFieldTypeHolder.class"))
		);
		lookup.defineClass(Files.readAllBytes(dir.resolve("com/etk2000/checkstyle/InputLinkageProbeOuter.class")));
		linkageProbesDefined = true;
	}

	@CheckReturnValue
	@Nonnull
	private static Class<?> defineLongNamed(
			@Nonnull Path dir, @Nonnull String probe, @Nonnull String letter, int nameLength
	) throws Exception {
		final var renamed = defineRewritten(
				dir, probe, renaming(Map.of(probe, letter.repeat(nameLength - "com.etk2000.checkstyle.".length())))
		);
		assertEquals(nameLength, renamed.getName().length());
		return renamed;
	}

	@CheckReturnValue
	@Nonnull
	private static Class<?> defineRewritten(
			@Nonnull Path dir, @Nonnull String probe, @Nonnull UnaryOperator<String> rewrite
	) throws Exception {
		compileProbes(dir, probe);
		return MethodHandles.lookup().defineClass(rewriteUtf8(probeBytes(dir, probe), rewrite));
	}

	@CheckReturnValue
	@Nonnull
	private static Class<?> defineWithForgedMethodFlag(
			@Nonnull Path dir, @Nonnull String probe, int flag, @Nonnull Set<String> methods
	) throws Exception {
		return defineWithForgedMethodFlag(dir, probe, flag, methods, UnaryOperator.identity());
	}

	/**
	 * Compiles {@code probe} and defines it with {@code flag} OR-ed into the {@code access_flags} of
	 * the first method named each of {@code methods}, so the class file carries a flag combination
	 * javac never writes, and every constant pool string passed through {@code rewrite}. The names
	 * are matched before the rewrite.
	 */
	@CheckReturnValue
	@Nonnull
	private static Class<?> defineWithForgedMethodFlag(
			@Nonnull Path dir,
			@Nonnull String probe,
			int flag,
			@Nonnull Set<String> methods,
			@Nonnull UnaryOperator<String> rewrite
	) throws Exception {
		compileProbes(dir, probe);
		final var bytes = probeBytes(dir, probe);
		final var buffer = ByteBuffer.wrap(bytes);
		buffer.position(Integer.BYTES * 2);
		final var count = Short.toUnsignedInt(buffer.getShort());
		final var utf8 = new HashMap<Integer, String>();
		for (var i = 1; i < count; ++i) {
			switch (Byte.toUnsignedInt(buffer.get())) {
				case CONSTANT_CLASS, CONSTANT_METHOD_TYPE, CONSTANT_MODULE, CONSTANT_PACKAGE, CONSTANT_STRING -> buffer.position(
						buffer.position() + Short.BYTES
				);
				case CONSTANT_DOUBLE, CONSTANT_LONG -> {
					buffer.position(buffer.position() + Long.BYTES);
					++i;
				}
				case CONSTANT_METHOD_HANDLE -> buffer.position(buffer.position() + 3);
				case CONSTANT_UTF8 -> {
					final var length = Short.toUnsignedInt(buffer.getShort(buffer.position()));
					utf8.put(i, new DataInputStream(new ByteArrayInputStream(bytes, buffer.position(), Short.BYTES + length))
							.readUTF()
					);
					buffer.position(buffer.position() + Short.BYTES + length);
				}
				default -> buffer.position(buffer.position() + Integer.BYTES);
			}
		}
		buffer.position(buffer.position() + Short.BYTES * 3);
		final var interfaces = Short.toUnsignedInt(buffer.getShort());
		buffer.position(buffer.position() + Short.BYTES * interfaces);
		final var fields = Short.toUnsignedInt(buffer.getShort());
		for (var i = 0; i < fields; ++i) {
			buffer.position(buffer.position() + Short.BYTES * 3);
			skipAttributes(buffer);
		}
		final var pending = new HashSet<>(methods);
		final var methodCount = Short.toUnsignedInt(buffer.getShort());
		for (var i = 0; i < methodCount; ++i) {
			final var access = buffer.position();
			buffer.position(access + Short.BYTES);
			final var name = utf8.get(Short.toUnsignedInt(buffer.getShort()));
			buffer.position(buffer.position() + Short.BYTES);
			skipAttributes(buffer);
			if (pending.remove(name))
				buffer.putShort(access, (short) (buffer.getShort(access) | flag));
		}
		assertEquals(Set.of(), pending, "methods the probe does not declare");
		return MethodHandles.lookup().defineClass(rewriteUtf8(bytes, rewrite));
	}

	private static Stream<Arguments> diamondErasedReturnsProvider() {
		final var comparable = "java.lang.Comparable";
		final var integer = "java.lang.Integer";
		final var list = "java.util.List";
		final var number = "java.lang.Number";
		final var object = "java.lang.Object";
		final var objects = "java.lang.Object[]";
		return Stream.of(
				Arguments.of(ChainBoxDiamond.class, List.of(object, object)),
				Arguments.of(ChainTripleBoxDiamond.class, List.of(object, object, object)),
				Arguments.of(BoxObjectDiamond.class, List.of(object, object)),
				Arguments.of(StringBoundBoxDiamond.class, List.of(object, "java.lang.String")),
				Arguments.of(BoundedBoxNumberDiamond.class, List.of(number, object)),
				Arguments.of(NumberBoxNumberDiamond.class, List.of(number, number)),
				Arguments.of(NumberBoxIntegerDiamond.class, List.of(integer, number)),
				Arguments.of(NumberBoxObjectDiamond.class, List.of(number, object)),
				Arguments.of(NumberChainBoxDiamond.class, List.of(number, object)),
				Arguments.of(MixedBoundTripleDiamond.class, List.of(number, number, object)),
				Arguments.of(ListOfBoxDiamond.class, List.of(object, list)),
				Arguments.of(ListBoundBoxDiamond.class, List.of(object, list)),
				Arguments.of(BoxArrayObjectArrayDiamond.class, List.of(objects, objects)),
				Arguments.of(BoundedBoxArrayNumberDiamond.class, List.of("java.lang.Number[]", objects)),
				Arguments.of(IntersectionComparableDiamond.class, List.of(comparable, comparable)),
				Arguments.of(IntersectionSerializableDiamond.class, List.of("java.io.Serializable", comparable))
		);
	}

	private static Stream<Arguments> diamondHalvesProvider() {
		final var threeHalves = Set.of(
				ChainTripleBoxDiamond.class.getName(),
				ClasspathSiblingBranchDiamond.class.getName(),
				ClasspathSiblingBranchNarrowFirstDiamond.class.getName(),
				MixedBoundTripleDiamond.class.getName(),
				MixedBoundTripleReversedDiamond.class.getName(),
				StringBoxSplitDiamond.class.getName(),
				StringBoxSplitReversedDiamond.class.getName()
		);
		return Stream.concat(functionalDiamondProvider(), refusedDiamondProvider())
				.filter(fqcn -> !ClasspathIntegerCallable.class.getName().equals(fqcn))
				.map(fqcn -> Arguments.of(fqcn, threeHalves.contains(fqcn) ? 3 : 2));
	}

	/** The key {@code DoublingSam<depth>} or {@code DoublingField<depth>} reads with {@code leaf} as its argument. */
	@CheckReturnValue
	@Nonnull
	private static String doubledKey(@Nonnull String leaf, int depth) {
		var key = leaf;
		for (var i = 0; i < depth; ++i)
			key = "java.util.Map<%s,%s>".formatted(key, key);
		return key;
	}

	private static Stream<Arguments> erasureEdgePairProvider() {
		final var object = "java.lang.Object";
		final var widest = "java.lang.String" + "[]".repeat(255);
		return Stream.of(
				Arguments.of("boolean", object, null),
				Arguments.of("byte", object, null),
				Arguments.of("char", object, null),
				Arguments.of("double", object, null),
				Arguments.of("float", object, null),
				Arguments.of("int", object, null),
				Arguments.of("long", object, null),
				Arguments.of("short", object, null),
				Arguments.of("void", object, null),
				Arguments.of("int[]", object, "int[]"),
				Arguments.of("void[]", object, null),
				Arguments.of(widest, object, widest),
				Arguments.of(widest + "[]", object, null),
				Arguments.of(ReflectionUtil.UNKNOWN_TYPE_KEY + "[]", object, object)
		);
	}

	private static Stream<Arguments> exactSamProvider() {
		final var unknown = ReflectionUtil.UNKNOWN_TYPE_KEY;
		return Stream.of(
				Arguments.of("java.lang.Runnable", null, List.of(), "void", false),
				Arguments.of(
						"java.lang.annotation.Annotation", null, List.of(), "java.lang.Class<" + unknown + '>', false
				),
				Arguments.of(
						"java.util.Comparator",
						List.of("java.lang.String"),
						List.of("java.lang.String", "java.lang.String"),
						"int",
						false
				),
				Arguments.of("java.util.Comparator", List.of(), List.of(unknown, unknown), "int", false),
				Arguments.of("java.util.Comparator", null, List.of(unknown, unknown), "int", false),
				Arguments.of(
						"java.util.function.Function",
						List.of("java.lang.String", "java.lang.Integer"),
						List.of("java.lang.String"),
						"java.lang.Integer",
						false
				),
				Arguments.of(
						"java.util.function.Function", List.of("java.lang.String"), List.of(unknown), unknown, false
				),
				Arguments.of(MethodGenericSam.class.getName(), null, List.of(unknown), unknown, false),
				Arguments.of(VarargsSam.class.getName(), null, List.of("java.lang.String[]"), "int", true),
				Arguments.of(InheritedVarargsSam.class.getName(), null, List.of("java.lang.String[]"), "int", true),
				Arguments.of(
						GenericVarargsSam.class.getName(),
						List.of("java.lang.String"),
						List.of("java.lang.String", "java.lang.String[]"),
						"java.lang.String",
						true
				),
				Arguments.of(
						StringFunctionSam.class.getName(), null, List.of("java.lang.String"), "java.lang.Integer", false
				),
				Arguments.of(
						GenericFunctionSam.class.getName(),
						List.of("java.lang.Integer"),
						List.of("java.lang.Integer"),
						"java.lang.String",
						false
				),
				Arguments.of(GenericFunctionSam.class.getName(), null, List.of(unknown), "java.lang.String", false),
				Arguments.of(GridSam.class.getName(), null, List.of("int[][]"), "java.lang.String[][]", false),
				Arguments.of(DiamondSam.class.getName(), null, List.of(), "java.lang.String", false),
				Arguments.of(ClasspathObjectStringDiamond.class.getName(), null, List.of(), "java.lang.String", false),
				Arguments.of(ClasspathBoxNumberDiamond.class.getName(), null, List.of(), "java.lang.Integer", false),
				Arguments.of(ClasspathNumberBoxDiamond.class.getName(), null, List.of(), "java.lang.Integer", false),
				Arguments.of(
						ClasspathBoxArrayNumberDiamond.class.getName(), null, List.of(), "java.lang.Integer[]", false
				),
				Arguments.of(ClasspathSiblingBranchDiamond.class.getName(), null, List.of(), "java.lang.String", false),
				Arguments.of(
						ClasspathSiblingBranchNarrowFirstDiamond.class.getName(),
						null,
						List.of(),
						"java.lang.String",
						false
				),
				Arguments.of(ClasspathIntegerCallable.class.getName(), null, List.of(), "java.lang.Integer", false),
				Arguments.of(
						ClasspathParamSubstitutedDiamond.class.getName(),
						null,
						List.of("java.lang.String"),
						"void",
						false
				),
				Arguments.of(
						ClasspathVarargsArrayDiamond.class.getName(), null, List.of("java.lang.String[]"), "void", true
				),
				Arguments.of(
						ClasspathArrayArrayDiamond.class.getName(), null, List.of("java.lang.String[]"), "void", true
				),
				Arguments.of(ClasspathGenericSam.class.getName(), null, List.of("java.lang.Object"), unknown, false),
				Arguments.of(SameSinkDiamond.class.getName(), null, List.of(unknown), "void", false),
				Arguments.of(
						SameSinkDiamond.class.getName(),
						List.of("java.lang.String"),
						List.of("java.lang.String"),
						"void",
						false
				),
				Arguments.of(NestedSinkDiamond.class.getName(), null, List.of("java.util.List<*>"), "void", false),
				Arguments.of(
						NestedSinkDiamond.class.getName(),
						List.of("java.lang.String"),
						List.of("java.util.List<java.lang.String>"),
						"void",
						false
				),
				Arguments.of(NumberBoundListSinkSam.class.getName(), null, List.of("java.util.List<*>"), "void", false),
				Arguments.of(ArraySinkDiamond.class.getName(), null, List.of("*[]"), "void", false),
				Arguments.of(
						ArraySinkDiamond.class.getName(),
						List.of("java.lang.String"),
						List.of("java.lang.String[]"),
						"void",
						false
				),
				Arguments.of(
						PairSinkDiamond.class.getName(),
						List.of("java.lang.String", "java.lang.Integer"),
						List.of("java.lang.String", "java.lang.Integer"),
						"void",
						false
				),
				Arguments.of(RawSinkDiamond.class.getName(), null, List.of("java.lang.Object"), "void", false),
				Arguments.of(RawStringBoxMidChild.class.getName(), null, List.of("java.lang.Object"), "void", false),
				Arguments.of(RawStringListBoxChild.class.getName(), null, List.of("java.util.List"), "void", false),
				Arguments.of(
						RawOverStringListSinkChild.class.getName(),
						null,
						List.of("java.util.List<java.lang.String>"),
						"void",
						false
				),
				Arguments.of(
						RawNestedGrandchild.class.getName(), null, List.of(), "java.util.List<java.lang.String>", false
				),
				Arguments.of(RawBoxChild.class.getName(), null, List.of(), "java.lang.Object", false),
				Arguments.of(RawBoxGrandchild.class.getName(), null, List.of(), "java.lang.Object", false),
				Arguments.of(ParamOverRawChild.class.getName(), null, List.of("java.lang.Object"), "void", false),
				Arguments.of(
						RawGenericVarargsChild.class.getName(),
						null,
						List.of("java.lang.Object", "java.lang.Object[]"),
						"java.lang.Object",
						true
				),
				Arguments.of(OwnerTypeSinkDiamond.class.getName(), null, List.of(unknown), "void", false),
				Arguments.of(ClasspathSharedBoxDiamond.class.getName(), null, List.of(), unknown, false),
				Arguments.of(
						ClasspathSharedBoxDiamond.class.getName(),
						List.of("java.lang.String"),
						List.of(),
						"java.lang.String",
						false
				),
				Arguments.of(ClasspathSharedBoxDiamond.class.getName(), List.of(unknown), List.of(), unknown, false),
				Arguments.of(SharedBoxReversedDiamond.class.getName(), null, List.of(), unknown, false),
				Arguments.of(
						ClasspathSharedVarargsBoxDiamond.class.getName(),
						null,
						List.of("java.lang.String[]"),
						unknown,
						true
				),
				Arguments.of(
						SharedVarargsBoxReversedDiamond.class.getName(),
						null,
						List.of("java.lang.String[]"),
						unknown,
						true
				),
				Arguments.of(
						ClasspathSharedVarargsBoxDiamond.class.getName(),
						List.of("java.lang.String"),
						List.of("java.lang.String[]"),
						"java.lang.String",
						true
				),
				Arguments.of(
						SharedVarargsBoxReversedDiamond.class.getName(),
						List.of("java.lang.String"),
						List.of("java.lang.String[]"),
						"java.lang.String",
						true
				),
				Arguments.of(
						ClasspathSharedVarargsBoxDiamond.class.getName(),
						List.of("com.nonexistent.Gone"),
						List.of("java.lang.String[]"),
						"com.nonexistent.Gone",
						true
				),
				Arguments.of(
						SharedVarargsBoxReversedDiamond.class.getName(),
						List.of("com.nonexistent.Gone"),
						List.of("java.lang.String[]"),
						"com.nonexistent.Gone",
						true
				),
				Arguments.of(ChainBoxDiamond.class.getName(), null, List.of(), unknown, false),
				Arguments.of(ChainBoxDiamond.class.getName(), List.of("java.lang.String"), List.of(), unknown, false),
				Arguments.of(
						RawVarargsFirstDiamond.class.getName(),
						null,
						List.of("java.lang.String[]"),
						"java.util.List<java.lang.String>",
						true
				),
				Arguments.of(
						RawVarargsLastDiamond.class.getName(),
						null,
						List.of("java.lang.String[]"),
						"java.util.List<java.lang.String>",
						true
				),
				Arguments.of(
						StringVarargsFirstDiamond.class.getName(),
						null,
						List.of("java.lang.String[]"),
						"java.util.List<java.lang.String>",
						true
				),
				Arguments.of(
						StringVarargsLastDiamond.class.getName(),
						null,
						List.of("java.lang.String[]"),
						"java.util.List<java.lang.String>",
						true
				),
				Arguments.of(
						RawListBothDiamond.class.getName(), null, List.of("java.lang.String[]"), "java.util.List", true
				),
				Arguments.of(
						DominatedVarargsDiamond.class.getName(),
						null,
						List.of("java.lang.String[]"),
						"java.lang.String",
						true
				),
				Arguments.of(
						ClasspathListArrayDiamond.class.getName(),
						null,
						List.of(),
						"java.util.List<java.lang.String>[]",
						false
				),
				Arguments.of(
						ListArrayReversedDiamond.class.getName(),
						null,
						List.of(),
						"java.util.List<java.lang.String>[]",
						false
				),
				Arguments.of(
						ListGridDiamond.class.getName(), null, List.of(), "java.util.List<java.lang.String>[][]", false
				),
				Arguments.of(
						ListGridOverArrayDiamond.class.getName(),
						null,
						List.of(),
						"java.util.List<java.lang.String>[][]",
						false
				),
				Arguments.of(
						ArrayArgListArrayDiamond.class.getName(),
						null,
						List.of(),
						"java.util.List<java.lang.String[]>[]",
						false
				),
				Arguments.of(
						MapArrayDiamond.class.getName(),
						null,
						List.of(),
						"java.util.Map<java.lang.String,java.util.List<java.lang.Integer>>[]",
						false
				),
				Arguments.of(ThreadStateDiamond.class.getName(), null, List.of(), "java.lang.Thread$State", false),
				Arguments.of(
						ThreadStateArrayDiamond.class.getName(), null, List.of(), "java.lang.Thread$State[]", false
				),
				Arguments.of(
						EntryDiamond.class.getName(),
						null,
						List.of(),
						"java.util.Map$Entry<java.lang.String,java.lang.Integer>",
						false
				),
				Arguments.of(LeafDiamond.class.getName(), null, List.of(), TwoLevelLeaf.class.getName(), false),
				Arguments.of(StringGridDiamond.class.getName(), null, List.of(), "java.lang.String[][]", false),
				Arguments.of(IntGridDiamond.class.getName(), null, List.of(), "int[][]", false),
				Arguments.of(BooleanDiamond.class.getName(), null, List.of(), "boolean", false),
				Arguments.of(ByteDiamond.class.getName(), null, List.of(), "byte", false),
				Arguments.of(CharDiamond.class.getName(), null, List.of(), "char", false),
				Arguments.of(DoubleDiamond.class.getName(), null, List.of(), "double", false),
				Arguments.of(FloatDiamond.class.getName(), null, List.of(), "float", false),
				Arguments.of(IntDiamond.class.getName(), null, List.of(), "int", false),
				Arguments.of(LongDiamond.class.getName(), null, List.of(), "long", false),
				Arguments.of(ShortDiamond.class.getName(), null, List.of(), "short", false),
				Arguments.of(
						BoundedBoxNumberDiamond.class.getName(),
						List.of("java.lang.Integer"),
						List.of(),
						"java.lang.Integer",
						false
				),
				Arguments.of(BoundedBoxNumberDiamond.class.getName(), null, List.of(), "java.lang.Number", false),
				Arguments.of(BoundedBoxNumberDiamond.class.getName(), List.of(), List.of(), "java.lang.Number", false),
				Arguments.of(
						BoundedBoxNumberDiamond.class.getName(),
						List.of("java.lang.Integer", "java.lang.Integer"),
						List.of(),
						"java.lang.Number",
						false
				),
				Arguments.of(
						ClasspathRawListArrayDiamond.class.getName(),
						null,
						List.of(),
						"java.util.List<java.lang.String>[]",
						false
				),
				Arguments.of(
						RawListArrayReversedDiamond.class.getName(),
						null,
						List.of(),
						"java.util.List<java.lang.String>[]",
						false
				),
				Arguments.of(
						RawListGridDiamond.class.getName(),
						null,
						List.of(),
						"java.util.List<java.lang.String>[][]",
						false
				),
				Arguments.of(
						WildListArrayDiamond.class.getName(),
						null,
						List.of(),
						"java.util.List<java.lang.String>[]",
						false
				),
				Arguments.of(
						ClasspathWildcardListDiamond.class.getName(),
						null,
						List.of(),
						"java.util.List<java.lang.Integer>",
						false
				),
				Arguments.of(
						WildcardListReversedDiamond.class.getName(),
						null,
						List.of(),
						"java.util.List<java.lang.Integer>",
						false
				),
				Arguments.of(
						SuperListDiamond.class.getName(), null, List.of(), "java.util.List<java.lang.Integer>", false
				),
				Arguments.of(
						UnboundedListDiamond.class.getName(),
						null,
						List.of(),
						"java.util.List<java.lang.Integer>",
						false
				),
				Arguments.of(
						NestedLastMapDiamond.class.getName(),
						null,
						List.of(),
						"java.util.Map<java.lang.String,java.util.Map<java.lang.Integer,java.lang.Long>>",
						false
				),
				Arguments.of(
						NestedFirstMapDiamond.class.getName(),
						null,
						List.of(),
						"java.util.Map<java.util.Map<java.lang.Integer,java.lang.Long>,java.lang.String>",
						false
				),
				Arguments.of(
						ArrayArgMapDiamond.class.getName(),
						null,
						List.of(),
						"java.util.Map<java.lang.String[],java.util.List<java.lang.Integer>[]>",
						false
				),
				Arguments.of(
						PartialWildMapDiamond.class.getName(),
						null,
						List.of(),
						"java.util.Map<java.lang.String,java.util.List<java.lang.Integer>>",
						false
				),
				Arguments.of(NonSealedSamChild.class.getName(), null, List.of(), "java.lang.String", false),
				Arguments.of(CloneSam.class.getName(), null, List.of(), "java.lang.Object", false),
				Arguments.of(EqualsStringSam.class.getName(), null, List.of("java.lang.String"), "boolean", false),
				Arguments.of(
						AnnotatedListDiamond.class.getName(), null, List.of(), "java.util.List<java.lang.String>", false
				),
				Arguments.of(ReceiverDiamond.class.getName(), null, List.of("java.lang.String"), "void", false),
				Arguments.of(
						ClasspathBoxSam.class.getName(),
						List.of("com.nonexistent.Gone"),
						List.of(),
						"com.nonexistent.Gone",
						false
				),
				Arguments.of(BoxObjectDiamond.class.getName(), null, List.of(), "java.lang.Object", false),
				Arguments.of(StringBoundBoxDiamond.class.getName(), null, List.of(), "java.lang.String", false),
				Arguments.of(NumberBoxNumberDiamond.class.getName(), null, List.of(), "java.lang.Number", false),
				Arguments.of(NumberBoxIntegerDiamond.class.getName(), null, List.of(), "java.lang.Integer", false),
				Arguments.of(NumberBoxObjectDiamond.class.getName(), null, List.of(), "java.lang.Number", false),
				Arguments.of(
						NumberBoxObjectDiamond.class.getName(), List.of(unknown), List.of(), "java.lang.Number", false
				),
				Arguments.of(StringBoxSplitDiamond.class.getName(), null, List.of(), "java.lang.String", false),
				Arguments.of(
						StringListTieDiamond.class.getName(),
						List.of(unknown),
						List.of(),
						"java.util.List<java.lang.String>",
						false
				),
				Arguments.of(IntersectionSplitDiamond.class.getName(), null, List.of(), unknown, false),
				Arguments.of(
						IntersectionSplitDiamond.class.getName(),
						List.of("java.lang.String"),
						List.of(),
						"java.lang.String",
						false
				),
				Arguments.of(IntersectionSplitReversedDiamond.class.getName(), null, List.of(), unknown, false),
				Arguments.of(StringListBoxObjectDiamond.class.getName(), null, List.of(), "java.util.List", false),
				Arguments.of(
						StringListBoxObjectDiamond.class.getName(), List.of(unknown), List.of(), "java.util.List", false
				),
				Arguments.of(NumberArrayBoxDiamond.class.getName(), null, List.of(), "java.lang.Number[]", false),
				Arguments.of(NumberChainBoxDiamond.class.getName(), null, List.of(), "java.lang.Number", false),
				Arguments.of(NumberChainBoxReversedDiamond.class.getName(), null, List.of(), "java.lang.Number", false),
				Arguments.of(MixedBoundTripleDiamond.class.getName(), null, List.of(), "java.lang.Number", false),
				Arguments.of(
						ListOfBoxDiamond.class.getName(), null, List.of(), "java.util.List<" + unknown + '>', false
				),
				Arguments.of(ListBoundBoxDiamond.class.getName(), null, List.of(), "java.util.List", false),
				Arguments.of(BoxArrayObjectArrayDiamond.class.getName(), null, List.of(), "java.lang.Object[]", false),
				Arguments.of(
						BoundedBoxArrayNumberDiamond.class.getName(), null, List.of(), "java.lang.Number[]", false
				),
				Arguments.of(
						IntersectionComparableDiamond.class.getName(), null, List.of(), "java.lang.Comparable", false
				),
				Arguments.of(
						IntersectionSerializableDiamond.class.getName(), null, List.of(), "java.io.Serializable", false
				),
				Arguments.of(
						InnerChildDiamond.class.getName(),
						null,
						List.of(),
						RawInnerChild.class.getName() + "<java.lang.String>",
						false
				),
				Arguments.of(
						RawInnerDiamond.class.getName(),
						null,
						List.of(),
						"com.etk2000.checkstyle.ReflectionUtilTest$GenericOuter$Inner",
						false
				)
		);
	}

	private static Stream<Arguments> findCollectionInterfaceConcreteTypes() {
		return Stream.of(
				Arguments.of("java.util.ArrayDeque", "Deque"),
				Arguments.of("java.util.ArrayList", "List"),
				Arguments.of("java.util.HashMap", "Map"),
				Arguments.of("java.util.HashSet", "Set"),
				Arguments.of("java.util.Hashtable", "Map"),
				Arguments.of("java.util.IdentityHashMap", "Map"),
				Arguments.of("java.util.LinkedHashMap", "Map"),
				Arguments.of("java.util.LinkedHashSet", "Set"),
				Arguments.of("java.util.PriorityQueue", "Queue"),
				Arguments.of("java.util.Stack", "List"),
				Arguments.of("java.util.TreeMap", "Map"),
				Arguments.of("java.util.TreeSet", "Set"),
				Arguments.of("java.util.Vector", "List"),
				Arguments.of("java.util.WeakHashMap", "Map"),
				Arguments.of("java.util.concurrent.ArrayBlockingQueue", "Queue"),
				Arguments.of("java.util.concurrent.ConcurrentHashMap", "Map"),
				Arguments.of("java.util.concurrent.ConcurrentLinkedDeque", "Deque"),
				Arguments.of("java.util.concurrent.ConcurrentLinkedQueue", "Queue"),
				Arguments.of("java.util.concurrent.ConcurrentSkipListMap", "Map"),
				Arguments.of("java.util.concurrent.ConcurrentSkipListSet", "Set"),
				Arguments.of("java.util.concurrent.CopyOnWriteArrayList", "List"),
				Arguments.of("java.util.concurrent.CopyOnWriteArraySet", "Set"),
				Arguments.of("java.util.concurrent.DelayQueue", "Queue"),
				Arguments.of("java.util.concurrent.LinkedBlockingDeque", "Deque"),
				Arguments.of("java.util.concurrent.LinkedBlockingQueue", "Queue"),
				Arguments.of("java.util.concurrent.LinkedTransferQueue", "Queue"),
				Arguments.of("java.util.concurrent.PriorityBlockingQueue", "Queue"),
				Arguments.of("java.util.concurrent.SynchronousQueue", "Queue"),
				Arguments.of("java.util.EnumMap", "Map"),
				Arguments.of("com.etk2000.checkstyle.ReflectionUtilTest$StringBag", "Collection")
		);
	}

	/**
	 * The {@link #exactSamProvider} subjects no diamond provider lists, so that the two answers are
	 * held together for them too. They cannot join {@link #functionalDiamondProvider}, which also
	 * feeds {@code diamondHalvesProvider} and its premise that every row lists halves named
	 * {@code m}.
	 */
	private static Stream<String> foldedSamProvider() {
		return Stream.of(
				Annotation.class,
				ClasspathBoxSam.class,
				DiamondSam.class,
				GenericFunctionSam.class,
				GenericVarargsSam.class,
				GridSam.class,
				InheritedVarargsSam.class,
				ParamOverRawChild.class,
				RawBoxChild.class,
				RawBoxGrandchild.class,
				RawGenericVarargsChild.class,
				RawNestedGrandchild.class,
				RawOverStringListSinkChild.class,
				RawStringBoxMidChild.class,
				RawStringListBoxChild.class,
				StringFunctionSam.class,
				VarargsSam.class
		).map(Class::getName);
	}

	/** {@code classBytes} with each of {@code forges}' keys, a constant pool string javac must have written, rewritten to its value. */
	@CheckReturnValue
	@Nonnull
	private static byte[] forged(@Nonnull byte[] classBytes, @Nonnull Map<String, String> forges) {
		var text = new String(classBytes, StandardCharsets.ISO_8859_1);
		for (var forge : forges.entrySet()) {
			assertTrue(
					text.contains(utf8Constant(forge.getKey())),
					"javac no longer writes the signature this rewrites: " + forge.getKey()
			);
			text = text.replace(utf8Constant(forge.getKey()), utf8Constant(forge.getValue()));
		}
		return text.getBytes(StandardCharsets.ISO_8859_1);
	}

	/**
	 * Diamonds javac refuses to declare, so only a forged class file reaches the arms that refuse
	 * them: each row rewrites one half's return and names the type it then reads.
	 */
	private static Stream<Arguments> forgedRefusedDiamondProvider() {
		return Stream.of(
				Arguments.of("R1", "InputIntForge", "InputIntForge", Map.of("()I", "()J"), "long"),
				Arguments.of(
						"R2", "InputObjectForge", "InputObjectForge", Map.of("()Ljava/lang/Object;", "()V"), "void"
				),
				Arguments.of(
						"R3",
						"InputIntForge",
						"InputIntForge",
						Map.of("()I", "()Ljava/lang/Integer;"),
						"java.lang.Integer"
				),
				Arguments.of(
						"R4",
						"InputStringArrayForge",
						"InputStringArrayForge",
						Map.of("()[Ljava/lang/String;", "()[[Ljava/lang/String;"),
						"java.lang.String[][]"
				),
				Arguments.of(
						"R5",
						"InputStringListForge",
						"InputStringListForge",
						Map.of("()Ljava/util/List<Ljava/lang/String;>;", "()Ljava/util/List<Ljava/lang/Integer;>;"),
						"java.util.List<java.lang.Integer>"
				),
				Arguments.of(
						"R6",
						"InputStringListForge",
						"InputRawListForge",
						Map.of(
								"()Ljava/util/List;",
								"()[Ljava/util/List;",
								"()Ljava/util/List<Ljava/lang/String;>;",
								"()[Ljava/util/List<Ljava/lang/String;>;"
						),
						"java.util.List<java.lang.String>[]"
				)
		);
	}

	/** Signatures that throw each way a generic signature can, written on a parameter or on the return. */
	private static Stream<Arguments> forgedSignatureProvider() {
		final var parameter = "InputMalformedSamSignatureApi";
		final var returned = "InputSamForgeReturn";
		final var listReturn = "(Ljava/lang/String;)Ljava/util/List<Ljava/lang/String;>;";
		return Stream.of(
				Arguments.of(
						"S1",
						parameter,
						SAM_LIST_PARAMETER_SIGNATURE,
						MALFORMED_SAM_PARAMETER_SIGNATURE,
						GenericSignatureFormatError.class,
						false
				),
				Arguments.of(
						"S2",
						parameter,
						SAM_LIST_PARAMETER_SIGNATURE,
						TWO_ARGUMENT_LIST_PARAMETER_SIGNATURE,
						MalformedParameterizedTypeException.class,
						false
				),
				Arguments.of(
						"S3",
						parameter,
						SAM_LIST_PARAMETER_SIGNATURE,
						ABSENT_ARGUMENT_LIST_PARAMETER_SIGNATURE,
						TypeNotPresentException.class,
						false
				),
				Arguments.of(
						"S5",
						returned,
						listReturn,
						"(Ljava/lang/String;)Ljava/util/List<Ljava/lang/String;Ljava/lang/Integer;>;",
						MalformedParameterizedTypeException.class,
						true
				),
				Arguments.of(
						"S6",
						returned,
						listReturn,
						"(Ljava/lang/String;)Ljava/util/List<Lnope/Gone;>;",
						TypeNotPresentException.class,
						true
				)
		);
	}

	/**
	 * Three {@code InputWildListPickForge} or {@code InputMalformedSamSignatureApi} halves, each
	 * forged, javac's verdict on each pinned by a stale-class probe.
	 */
	private static Stream<Arguments> forgedTripleWildcardDiamondProvider() {
		final Map<String, String> none = Map.of();
		final var lower = Map.of(WILD_LIST_SIGNATURE, wildListSignature("-Ljava/lang/Integer;"));
		final var raw = Map.of(SAM_LIST_PARAMETER_SIGNATURE, "(Ljava/util/List;)Ljava/lang/String;");
		final var integers =
				Map.of(SAM_LIST_PARAMETER_SIGNATURE, "(Ljava/util/List<Ljava/lang/Integer;>;)Ljava/lang/String;");
		final var wild = "InputWildListPickForge";
		final var strings = "InputMalformedSamSignatureApi";
		return Stream.of(
				Arguments.of("WT77", wild, List.of(lower, none, none), null),
				Arguments.of("WT78", wild, List.of(none, lower, none), null),
				Arguments.of("WT79", wild, List.of(none, none, lower), null),
				Arguments.of(
						"WT80",
						wild,
						List.of(none, none, none),
						new ExactMethod(List.of("java.util.List<*>"), "java.lang.String", false)
				),
				Arguments.of("WT116", strings, List.of(raw, none, integers), null),
				Arguments.of("WT117", strings, List.of(none, raw, integers), null),
				Arguments.of("WT118", strings, List.of(none, integers, raw), null)
		);
	}

	/**
	 * Diamonds javac can only see as compiled against an older half: their halves are one method
	 * only as wildcard bounds, owner types and subsignatures (JLS 8.4.2) read them, each verdict
	 * javac's, measured by a stale-class probe.
	 */
	private static Stream<Arguments> forgedWildcardDiamondProvider() {
		final Map<String, String> none = Map.of();
		final var diamond = "InputForgeDiamond";
		final var wild = "InputWildListPickForge";
		final var integer = "Ljava/lang/Integer;";
		final var number = "Ljava/lang/Number;";
		final var object = "Ljava/lang/Object;";
		final var outer = "Lcom/etk2000/checkstyle/ReflectionUtilTest$OuterBox<";
		final var stringItem = outer + "Ljava/lang/String;>.Item;";
		final var integerItem = outer + integer + ">.Item;";
		final var string = "java.lang.String";
		final var wildList = new ExactMethod(List.of("java.util.List<*>"), string, false);
		final var array = "([Ljava/util/List<+Ljava/lang/Number;>;)Ljava/lang/String;";
		final var triple =
				"(Ljava/util/List<+Ljava/lang/Number;>;Ljava/util/List<+Ljava/lang/Number;>;Ljava/util/List<+Ljava/lang/Number;>;)Ljava/lang/String;";
		final var map = "(Ljava/util/Map<+Ljava/lang/Number;+Ljava/lang/Number;>;)Ljava/lang/String;";
		final var variable = "(Ljava/util/List<+TT;>;)Ljava/lang/String;";
		final var listClass = "(Ljava/util/List<Ljava/lang/String;>;Ljava/lang/Class<*>;)Ljava/lang/String;";
		final var listReturn = "(Ljava/util/List<Ljava/lang/String;>;)Ljava/util/List<Ljava/lang/String;>;";
		final var rawListReturn = Map.of(listReturn, "(Ljava/util/List;)Ljava/util/List<Ljava/lang/Integer;>;");
		final var rawDescriptor = "(Ljava/util/List;)Ljava/lang/String;";
		final var itemDescriptor = "(Lcom/etk2000/checkstyle/ReflectionUtilTest$OuterBox$Item;)Ljava/lang/String;";
		return Stream.of(
				Arguments.of("W64", diamond, wild, none, wild, none, null, wildList),
				Arguments.of("W65", diamond, wild, wildListForge("-" + integer), wild, none, null, null),
				Arguments.of("W66", diamond, wild, none, wild, wildListForge("-" + integer), null, null),
				Arguments.of("W67", diamond, wild, wildListForge("+" + integer), wild, none, null, null),
				Arguments.of("W67r", diamond, wild, none, wild, wildListForge("+" + integer), null, null),
				Arguments.of("W68", diamond, wild, wildListForge("-" + number), wild, none, null, null),
				Arguments.of("W68r", diamond, wild, none, wild, wildListForge("-" + number), null, null),
				Arguments.of("W69", diamond, wild, wildListForge("*"), wild, none, null, null),
				Arguments.of("W69r", diamond, wild, none, wild, wildListForge("*"), null, null),
				Arguments.of("W70", diamond, wild, wildListForge("*"), wild, wildListForge("-" + integer), null, null),
				Arguments.of("W70r", diamond, wild, wildListForge("-" + integer), wild, wildListForge("*"), null, null),
				Arguments.of(
						"W71",
						diamond,
						wild,
						wildListForge("-" + integer),
						wild,
						wildListForge("-" + number),
						null,
						null
				),
				Arguments.of(
						"W71r",
						diamond,
						wild,
						wildListForge("-" + number),
						wild,
						wildListForge("-" + integer),
						null,
						null
				),
				Arguments.of(
						"W72",
						diamond,
						wild,
						wildListForge("-" + integer),
						wild,
						wildListForge("-" + integer),
						null,
						wildList
				),
				Arguments.of(
						"W73", diamond, wild, wildListForge("*"), wild, wildListForge("+" + object), null, wildList
				),
				Arguments.of(
						"W73r", diamond, wild, wildListForge("+" + object), wild, wildListForge("*"), null, wildList
				),
				Arguments.of("W74", diamond, wild, wildListForge("*"), wild, wildListForge("-" + object), null, null),
				Arguments.of("W74r", diamond, wild, wildListForge("-" + object), wild, wildListForge("*"), null, null),
				Arguments.of(
						"W74b",
						diamond,
						wild,
						wildListForge("+" + object),
						wild,
						wildListForge("-" + object),
						null,
						null
				),
				Arguments.of("W74c", diamond, wild, wildListForge("+" + object), wild, none, null, null),
				Arguments.of(
						"W74d", diamond, wild, wildListForge("*"), wild, wildListForge("Ljava/lang/String;"), null, null
				),
				Arguments.of(
						"W74dr",
						diamond,
						wild,
						wildListForge("Ljava/lang/String;"),
						wild,
						wildListForge("*"),
						null,
						null
				),
				Arguments.of("W74e", diamond, wild, none, wild, wildListForge(number), null, null),
				Arguments.of("W74er", diamond, wild, wildListForge(number), wild, none, null, null),
				Arguments.of(
						"W74f", diamond, wild, wildListForge("-" + integer), wild, wildListForge(number), null, null
				),
				Arguments.of(
						"W48b",
						diamond,
						wild,
						wildListForge("Ljava/util/List<+" + integer + ">;"),
						wild,
						wildListForge("Ljava/util/List<+" + number + ">;"),
						null,
						null
				),
				Arguments.of(
						"W49",
						diamond,
						wild,
						wildListForge("Ljava/util/List<+" + number + ">;"),
						wild,
						wildListForge("Ljava/util/List<+" + number + ">;"),
						null,
						new ExactMethod(List.of("java.util.List<java.util.List<*>>"), string, false)
				),
				Arguments.of(
						"W50",
						diamond,
						wild,
						wildListForge("+Ljava/util/List<+" + integer + ">;"),
						wild,
						wildListForge("+Ljava/util/List<+" + number + ">;"),
						null,
						null
				),
				Arguments.of(
						"W51",
						diamond,
						wild,
						wildListForge("+Ljava/util/List<+" + number + ">;"),
						wild,
						wildListForge("+Ljava/util/List<+" + number + ">;"),
						null,
						wildList
				),
				Arguments.of(
						"W52",
						diamond,
						wild,
						wildListForge("+[" + integer),
						wild,
						wildListForge("+[" + number),
						null,
						null
				),
				Arguments.of(
						"W53",
						diamond,
						"InputWildListArrayPickForge",
						Map.of(array, "([Ljava/util/List<+Ljava/lang/Integer;>;)Ljava/lang/String;"),
						"InputWildListArrayPickForge",
						none,
						null,
						null
				),
				Arguments.of(
						"W54",
						diamond,
						"InputWildListArrayPickForge",
						none,
						"InputWildListArrayPickForge",
						none,
						null,
						new ExactMethod(List.of("java.util.List<*>[]"), string, false)
				),
				Arguments.of(
						"W55",
						diamond,
						"InputWildListVarargsPickForge",
						Map.of(array, "([Ljava/util/List<+Ljava/lang/Integer;>;)Ljava/lang/String;"),
						"InputWildListVarargsPickForge",
						none,
						null,
						null
				),
				Arguments.of(
						"W56",
						diamond,
						"InputWildListVarargsPickForge",
						none,
						"InputWildListVarargsPickForge",
						none,
						null,
						new ExactMethod(List.of("java.util.List<*>[]"), string, true)
				),
				Arguments.of(
						"W57",
						diamond,
						"InputWildListTriplePickForge",
						Map.of(triple, triple.replaceFirst("Number", "Integer")),
						"InputWildListTriplePickForge",
						none,
						null,
						null
				),
				Arguments.of(
						"W58",
						diamond,
						"InputWildListTriplePickForge",
						Map.of(
								triple,
								"(Ljava/util/List<+Ljava/lang/Number;>;Ljava/util/List<+Ljava/lang/Integer;>;Ljava/util/List<+Ljava/lang/Number;>;)Ljava/lang/String;"
						),
						"InputWildListTriplePickForge",
						none,
						null,
						null
				),
				Arguments.of(
						"W59",
						diamond,
						"InputWildListTriplePickForge",
						Map.of(
								triple,
								"(Ljava/util/List<+Ljava/lang/Number;>;Ljava/util/List<+Ljava/lang/Number;>;Ljava/util/List<+Ljava/lang/Integer;>;)Ljava/lang/String;"
						),
						"InputWildListTriplePickForge",
						none,
						null,
						null
				),
				Arguments.of(
						"W60",
						diamond,
						"InputWildListTriplePickForge",
						Map.of(triple, triple.replace("Number", "Integer")),
						"InputWildListTriplePickForge",
						none,
						null,
						null
				),
				Arguments.of(
						"W61",
						diamond,
						"InputWildListTriplePickForge",
						none,
						"InputWildListTriplePickForge",
						none,
						null,
						new ExactMethod(
								List.of("java.util.List<*>", "java.util.List<*>", "java.util.List<*>"), string, false
						)
				),
				Arguments.of(
						"W62",
						diamond,
						"InputWildMapPickForge",
						Map.of(map, map.replaceFirst("Number", "Integer")),
						"InputWildMapPickForge",
						none,
						null,
						null
				),
				Arguments.of(
						"W63",
						diamond,
						"InputWildMapPickForge",
						Map.of(map, "(Ljava/util/Map<+Ljava/lang/Number;+Ljava/lang/Integer;>;)Ljava/lang/String;"),
						"InputWildMapPickForge",
						none,
						null,
						null
				),
				Arguments.of(
						"W63c",
						diamond,
						"InputWildMapPickForge",
						none,
						"InputWildMapPickForge",
						none,
						null,
						new ExactMethod(List.of("java.util.Map<*,*>"), string, false)
				),
				Arguments.of("WV65", "InputForgeVarDiamond", "InputWildVarPickForge", none, wild, none, null, null),
				Arguments.of(
						"WV65n",
						"InputForgeVarDiamond",
						"InputWildVarPickForge",
						none,
						wild,
						none,
						List.of("java.lang.Number"),
						null
				),
				Arguments.of(
						"WV67",
						"InputForgeSharedVarDiamond",
						"InputWildVarPickForge",
						none,
						"InputWildVarPickForge",
						none,
						null,
						wildList
				),
				Arguments.of(
						"WV67i",
						"InputForgeSharedVarDiamond",
						"InputWildVarPickForge",
						none,
						"InputWildVarPickForge",
						none,
						List.of("java.lang.Integer"),
						wildList
				),
				Arguments.of(
						"WV68",
						"InputForgeSharedVarDiamond",
						"InputWildVarPickForge",
						Map.of(variable, "(Ljava/util/List<-TT;>;)Ljava/lang/String;"),
						"InputWildVarPickForge",
						none,
						null,
						null
				),
				Arguments.of(
						"WV69",
						"InputForgeSharedVarDiamond",
						"InputWildVarPickForge",
						Map.of(variable, "(Ljava/util/List<TT;>;)Ljava/lang/String;"),
						"InputWildVarPickForge",
						none,
						null,
						null
				),
				Arguments.of(
						"WV70",
						"InputForgeGenericDiamond",
						"InputWildVarPickForge",
						none,
						wild,
						wildListForge("+Ljava/lang/String;"),
						null,
						wildList
				),
				Arguments.of("WV71", "InputForgeGenericDiamond", "InputWildVarPickForge", none, wild, none, null, null),
				Arguments.of(
						"WV72",
						"InputForgeWildArgDiamond",
						"InputStaleSamSignatureApi",
						none,
						wild,
						none,
						null,
						wildList
				),
				Arguments.of(
						"WV73",
						"InputForgeWildArgDiamond",
						"InputStaleSamSignatureApi",
						none,
						wild,
						wildListForge("-" + integer),
						null,
						null
				),
				Arguments.of(
						"WV74",
						"InputForgeTwoWildArgDiamond",
						"InputStaleSamSignatureApi",
						none,
						"InputStaleSamSignatureApi",
						none,
						null,
						null
				),
				Arguments.of(
						"WO75",
						diamond,
						wild,
						wildListForge("+" + stringItem),
						wild,
						wildListForge("+" + integerItem),
						null,
						null
				),
				Arguments.of("WO76", diamond, wild, wildListForge("+" + stringItem), wild, none, null, null),
				Arguments.of(
						"WO76c",
						diamond,
						wild,
						wildListForge("+" + stringItem),
						wild,
						wildListForge("+" + stringItem),
						null,
						wildList
				),
				Arguments.of(
						"WO123",
						diamond,
						wild,
						Map.of(
								rawDescriptor,
								itemDescriptor,
								WILD_LIST_SIGNATURE,
								"(" + outer + "+Ljava/lang/Integer;>.Item;)Ljava/lang/String;"
						),
						wild,
						Map.of(
								rawDescriptor,
								itemDescriptor,
								WILD_LIST_SIGNATURE,
								"(" + outer + "+Ljava/lang/Number;>.Item;)Ljava/lang/String;"
						),
						null,
						null
				),
				Arguments.of(
						"WO124",
						diamond,
						wild,
						Map.of(
								rawDescriptor,
								itemDescriptor,
								WILD_LIST_SIGNATURE,
								"(" + outer + "+Ljava/lang/Integer;>.Item;)Ljava/lang/String;"
						),
						wild,
						Map.of(
								rawDescriptor,
								itemDescriptor,
								WILD_LIST_SIGNATURE,
								"(" + outer + "+Ljava/lang/Integer;>.Item;)Ljava/lang/String;"
						),
						null,
						new ExactMethod(List.of(ReflectionUtil.UNKNOWN_TYPE_KEY), string, false)
				),
				Arguments.of(
						"WO120",
						diamond,
						wild,
						Map.of(
								rawDescriptor,
								itemDescriptor,
								WILD_LIST_SIGNATURE,
								"(" + stringItem + ")Ljava/lang/String;"
						),
						wild,
						Map.of(
								rawDescriptor,
								itemDescriptor,
								WILD_LIST_SIGNATURE,
								"(" + integerItem + ")Ljava/lang/String;"
						),
						null,
						null
				),
				Arguments.of(
						"WO121",
						diamond,
						wild,
						Map.of(
								rawDescriptor,
								itemDescriptor,
								WILD_LIST_SIGNATURE,
								"(" + stringItem + ")Ljava/lang/String;"
						),
						wild,
						Map.of(
								rawDescriptor,
								itemDescriptor,
								WILD_LIST_SIGNATURE,
								"(" + stringItem + ")Ljava/lang/String;"
						),
						null,
						new ExactMethod(List.of(ReflectionUtil.UNKNOWN_TYPE_KEY), string, false)
				),
				Arguments.of(
						"WS119",
						diamond,
						"InputListClassPickForge",
						Map.of(listClass, "(Ljava/util/List<Ljava/lang/String;>;Ljava/lang/Class;)Ljava/lang/String;"),
						"InputListClassPickForge",
						Map.of(listClass, "(Ljava/util/List;Ljava/lang/Class<*>;)Ljava/lang/String;"),
						null,
						null
				),
				Arguments.of(
						"WS122",
						diamond,
						"InputMalformedSamSignatureApi",
						Map.of(
								SAM_LIST_PARAMETER_SIGNATURE,
								"(Ljava/util/List<Ljava/lang/Integer;>;)Ljava/lang/String;"
						),
						"InputMalformedSamSignatureApi",
						none,
						null,
						null
				),
				Arguments.of(
						"WS131",
						diamond,
						"InputListPickReturnForge",
						rawListReturn,
						"InputListPickReturnForge",
						none,
						null,
						new ExactMethod(List.of("java.util.List"), "java.util.List<java.lang.Integer>", false)
				),
				Arguments.of(
						"WS132",
						diamond,
						"InputListPickReturnForge",
						none,
						"InputListPickReturnForge",
						rawListReturn,
						null,
						new ExactMethod(List.of("java.util.List"), "java.util.List<java.lang.Integer>", false)
				)
		);
	}

	private static Stream<String> functionalDiamondProvider() {
		return Stream.of(
				ArrayArgListArrayDiamond.class,
				ArrayArgMapDiamond.class,
				ArraySinkDiamond.class,
				AnnotatedListDiamond.class,
				BooleanDiamond.class,
				BoundedBoxArrayNumberDiamond.class,
				BoundedBoxArrayNumberReversedDiamond.class,
				BoundedBoxNumberDiamond.class,
				BoundedBoxNumberReversedDiamond.class,
				BoxArrayObjectArrayDiamond.class,
				BoxArrayObjectArrayReversedDiamond.class,
				BoxObjectDiamond.class,
				BoxObjectReversedDiamond.class,
				ByteDiamond.class,
				ChainBoxDiamond.class,
				ChainTripleBoxDiamond.class,
				CharDiamond.class,
				ClasspathArrayArrayDiamond.class,
				ClasspathBoxArrayNumberDiamond.class,
				ClasspathBoxNumberDiamond.class,
				ClasspathIntegerCallable.class,
				ClasspathListArrayDiamond.class,
				ClasspathNumberBoxDiamond.class,
				ClasspathObjectStringDiamond.class,
				ClasspathParamSubstitutedDiamond.class,
				ClasspathRawListArrayDiamond.class,
				ClasspathSharedBoxDiamond.class,
				ClasspathSharedVarargsBoxDiamond.class,
				ClasspathSiblingBranchDiamond.class,
				ClasspathSiblingBranchNarrowFirstDiamond.class,
				ClasspathVarargsArrayDiamond.class,
				ClasspathWildcardListDiamond.class,
				DominatedVarargsDiamond.class,
				DoubleDiamond.class,
				EntryDiamond.class,
				FloatDiamond.class,
				InnerChildDiamond.class,
				InnerChildReversedDiamond.class,
				IntDiamond.class,
				IntGridDiamond.class,
				IntersectionComparableDiamond.class,
				IntersectionComparableReversedDiamond.class,
				IntersectionSerializableDiamond.class,
				IntersectionSerializableReversedDiamond.class,
				IntersectionSplitDiamond.class,
				IntersectionSplitReversedDiamond.class,
				LeafDiamond.class,
				ListArrayReversedDiamond.class,
				ListBoundBoxDiamond.class,
				ListBoundBoxReversedDiamond.class,
				ListGridDiamond.class,
				ListGridOverArrayDiamond.class,
				ListOfBoxDiamond.class,
				ListOfBoxReversedDiamond.class,
				LongDiamond.class,
				MapArrayDiamond.class,
				MixedBoundTripleDiamond.class,
				MixedBoundTripleReversedDiamond.class,
				NestedFirstMapDiamond.class,
				NestedLastMapDiamond.class,
				NestedSinkDiamond.class,
				NumberArrayBoxDiamond.class,
				NumberArrayBoxReversedDiamond.class,
				NumberBoxIntegerDiamond.class,
				NumberBoxIntegerReversedDiamond.class,
				NumberBoxNumberDiamond.class,
				NumberBoxNumberReversedDiamond.class,
				NumberBoxObjectDiamond.class,
				NumberBoxObjectReversedDiamond.class,
				NumberChainBoxDiamond.class,
				NumberChainBoxReversedDiamond.class,
				OwnerTypeSinkDiamond.class,
				PairSinkDiamond.class,
				PartialWildMapDiamond.class,
				RawInnerDiamond.class,
				RawInnerReversedDiamond.class,
				RawListArrayReversedDiamond.class,
				RawListBothDiamond.class,
				RawListGridDiamond.class,
				RawSinkDiamond.class,
				RawVarargsFirstDiamond.class,
				RawVarargsLastDiamond.class,
				ReceiverDiamond.class,
				SameSinkDiamond.class,
				SharedBoundedSinkDiamond.class,
				SharedBoxReversedDiamond.class,
				SharedVarargsBoxReversedDiamond.class,
				ShortDiamond.class,
				StringBoundBoxDiamond.class,
				StringBoundBoxReversedDiamond.class,
				StringBoxSplitDiamond.class,
				StringBoxSplitReversedDiamond.class,
				StringGridDiamond.class,
				StringListBoxObjectDiamond.class,
				StringListBoxObjectReversedDiamond.class,
				StringListTieDiamond.class,
				StringVarargsFirstDiamond.class,
				StringVarargsLastDiamond.class,
				SuperListDiamond.class,
				ThreadStateArrayDiamond.class,
				ThreadStateDiamond.class,
				UnboundedListDiamond.class,
				WildcardListReversedDiamond.class,
				WildListArrayDiamond.class
		).map(Class::getName);
	}

	/**
	 * Recurses until the stack overflows, then on the way back up asks for {@code name} at every
	 * frame, each with a little more stack than the one below it, so some ask overflows inside the
	 * class lookup itself. {@code outcomes[0]} counts the overflows that reached here, and
	 * {@code outcomes[1]} the asks answered with nothing.
	 */
	static void loadOnTheWayBack(@Nonnull String name, @Nonnull int[] outcomes) {
		try {
			loadOnTheWayBack(name, outcomes);
		}
		catch (StackOverflowError e) {
			++outcomes[0];
		}
		try {
			if (ReflectionUtil.binaryName(name) == null)
				++outcomes[1];
		}
		catch (StackOverflowError e) {
			++outcomes[0];
		}
	}

	/**
	 * {@link #loadOnTheWayBack} for the lookups that read a loaded class's members, so an ask overflows
	 * inside the signature walk their catch lists guard rather than inside the class lookup.
	 * {@code outcomes[0]} counts the overflows that reached here and {@code outcomes[1]} the asks
	 * answered with nothing. Neither count is asserted, here or for {@link #loadOnTheWayBack}: the
	 * unbounded dive always overflows, so the first cannot fail, and the window where an ask runs out
	 * of stack inside a walk rather than at the call that enters it is a few frames wide and moves
	 * with the worker's stack budget, so a count taken from it is not an invariant.
	 */
	private static void lookupOnTheWayBack(@Nonnull int[] outcomes) {
		try {
			lookupOnTheWayBack(outcomes);
		}
		catch (StackOverflowError e) {
			++outcomes[0];
		}
		try {
			if (ReflectionUtil.exactSam("java.util.Comparator", null) == null)
				++outcomes[1];
			if (ReflectionUtil.exactMethods("java.util.ArrayList", "get", 1, null, false, true, null) == null)
				++outcomes[1];
			if (ReflectionUtil.exactInheritedFieldType("java.lang.System", "out", null, null) == null)
				++outcomes[1];
			if (!ReflectionUtil.isFunctionalInterface("java.util.Comparator"))
				++outcomes[1];
			if (ReflectionUtil.exactSam(ClasspathObjectStringDiamond.class.getName(), null) == null)
				++outcomes[1];
			if (!ReflectionUtil.isFunctionalInterface(ClasspathObjectStringDiamond.class.getName()))
				++outcomes[1];
		}
		catch (StackOverflowError e) {
			++outcomes[0];
		}
	}

	private static Stream<Arguments> mergedArgumentPairProvider() {
		final var map = "java.util.Map<java.lang.String,java.lang.Integer>";
		final var nested = "java.util.Map<java.lang.String,java.util.Map<java.lang.Integer,java.lang.Long>>";
		final var nestedFirst = "java.util.Map<java.util.Map<java.lang.Integer,java.lang.Long>,java.lang.String>";
		final var stringListGrid = "java.util.List<java.lang.String>[][]";
		final var arrayArguments = "java.util.Map<java.lang.String[],java.util.List<java.lang.Integer>[]>";
		final var listMap = "java.util.Map<java.lang.String,java.util.List<java.lang.Integer>>";
		return Stream.of(
				Arguments.of("java.util.Map<*,*>", map, map),
				Arguments.of("java.util.Map<*,java.lang.Integer>", map, map),
				Arguments.of("java.util.Map<java.lang.String,*>", map, map),
				Arguments.of("java.util.Map<java.lang.String,java.lang.Long>", map, null),
				Arguments.of("java.util.Map<java.lang.Long,java.lang.Integer>", map, null),
				Arguments.of("java.util.Map<java.lang.String>", map, null),
				Arguments.of("java.util.Map<java.lang.String,java.lang.Integer,java.lang.Long>", map, null),
				Arguments.of("java.util.Map<*>", map, null),
				Arguments.of("java.util.Map", map, map),
				Arguments.of("java.util.Map<java.util.List<*>,java.lang.Integer>", map, null),
				Arguments.of("java.util.Map<*,java.lang.Integer>", "java.util.Map<java.lang.String,*>", map),
				Arguments.of("java.util.Map<java.lang.String,java.util.List<*>>", listMap, listMap),
				Arguments.of("java.util.Map<*,java.util.Map<java.lang.Integer,java.lang.Long>>", nested, nested),
				Arguments.of(
						"java.util.Map<java.util.Map<java.lang.Integer,java.lang.Long>,*>", nestedFirst, nestedFirst
				),
				Arguments.of("java.util.Map<*,java.util.List<java.lang.Integer>[]>", arrayArguments, arrayArguments),
				Arguments.of("java.util.List<java.lang.String>", "java.util.List<java.lang.StringBuilder>", null),
				Arguments.of("java.util.Map<*,*>", "java.util.Map<*,*>", "java.util.Map<*,*>"),
				Arguments.of("java.util.List<*>[][]", stringListGrid, stringListGrid),
				Arguments.of("java.util.List[][]", stringListGrid, stringListGrid),
				Arguments.of("java.util.List<java.lang.String>junk", "java.util.List", null),
				Arguments.of("java.util.List<java.lang.Integer>[]", "java.util.List<java.lang.String>[]", null),
				Arguments.of(
						nested, "java.util.Map<java.lang.String,java.util.Map<java.lang.Integer,java.lang.Short>>", null
				),
				Arguments.of(nested, "java.util.Map<java.lang.String,java.util.Map>", nested)
		);
	}

	/** A type whose exact key is {@code keyLength} characters, widened one character at a time by spelling an outer key {@code Integer}. */
	@CheckReturnValue
	@Nonnull
	private static NestedMapType nestedMapType(int keyLength) {
		final var leaf = "java.lang.String";
		final var level = "java.util.Map<java.lang.String,>".length();
		final var levels = (keyLength - leaf.length()) / level;
		final var widened = keyLength - leaf.length() - levels * level;
		final var key = new StringBuilder();
		final var signature = new StringBuilder();
		for (var i = 0; i < levels; ++i) {
			final var integer = i < widened;
			key.append("java.util.Map<").append(integer ? "java.lang.Integer" : "java.lang.String").append(',');
			signature.append("Ljava/util/Map<").append(integer ? "Ljava/lang/Integer;" : "Ljava/lang/String;");
		}
		key.append(leaf).append(">".repeat(levels));
		signature.append("Ljava/lang/String;").append(">;".repeat(levels));
		assertEquals(keyLength, key.length());
		return new NestedMapType(key.toString(), signature.toString());
	}

	@CheckReturnValue
	@Nonnull
	private static byte[] probeBytes(@Nonnull Path dir, @Nonnull String probe) throws IOException {
		return Files.readAllBytes(dir.resolve("com/etk2000/checkstyle/" + probe + ".class"));
	}

	private static Stream<String> refusedDiamondProvider() {
		return Stream.of(
				ArityOverloadDiamond.class,
				BoundedSinksReversedDiamond.class,
				ClasspathBoundedSinksDiamond.class,
				ClasspathMethodGenericDiamond.class,
				ClasspathSealedDiamond.class,
				ClasspathUseSiteSubstitutedDiamond.class,
				FirstParamOverloadDiamond.class,
				LastParamOverloadDiamond.class,
				MethodGenericReversedDiamond.class,
				OverloadDiamond.class,
				RawBoundedArraySinkDiamond.class,
				RawBoundedPairSinkDiamond.class,
				RawBoundedSinkDiamond.class,
				UseSiteSubstitutedReversedDiamond.class
		).map(Class::getName);
	}

	/** Use sites that bind a refused declaration's type variables so its candidates read alike or near it. */
	private static Stream<Arguments> refusedWithTypeArgumentsProvider() {
		return Stream.of(
				Arguments.of(
						ClasspathBoundedSinksDiamond.class.getName(), List.of("java.lang.Integer", "java.lang.Integer")
				),
				Arguments.of(
						ClasspathBoundedSinksDiamond.class.getName(),
						List.of(ReflectionUtil.UNKNOWN_TYPE_KEY, ReflectionUtil.UNKNOWN_TYPE_KEY)
				),
				Arguments.of(
						ClasspathBoundedSinksDiamond.class.getName(), List.of("java.lang.String", "java.lang.Integer")
				),
				Arguments.of(ClasspathBoundedSinksDiamond.class.getName(), List.of("java.lang.Integer")),
				Arguments.of(
						BoundedSinksReversedDiamond.class.getName(), List.of("java.lang.Integer", "java.lang.Integer")
				),
				Arguments.of(ClasspathUseSiteSubstitutedDiamond.class.getName(), List.of("java.lang.String")),
				Arguments.of(ClasspathUseSiteSubstitutedDiamond.class.getName(), List.of("java.lang.Integer")),
				Arguments.of(UseSiteSubstitutedReversedDiamond.class.getName(), List.of("java.lang.String")),
				Arguments.of(BoundedBoxNumberDiamond.class.getName(), List.of("java.lang.String"))
		);
	}

	/**
	 * Renames each of {@code simpleNames}' probe classes wherever a constant pool string names it, a
	 * signature included, matching whole names only, as one probe's name may be another's prefix.
	 */
	@CheckReturnValue
	@Nonnull
	private static UnaryOperator<String> renaming(@Nonnull Map<String, String> simpleNames) {
		final var patterns = new LinkedHashMap<Pattern, String>();
		for (var name : simpleNames.entrySet()) {
			patterns.put(
					Pattern.compile(Pattern.quote("com/etk2000/checkstyle/" + name.getKey()) + "(?![\\w$])"),
					Matcher.quoteReplacement("com/etk2000/checkstyle/" + name.getValue())
			);
		}
		return text -> {
			var renamed = text;
			for (var pattern : patterns.entrySet())
				renamed = pattern.getKey().matcher(renamed).replaceAll(pattern.getValue());
			return renamed;
		};
	}

	private static Stream<Arguments> returnKeyPairProvider() {
		final var object = "java.lang.Object";
		final var string = "java.lang.String";
		final var raw = "java.util.List";
		final var strings = "java.util.List<java.lang.String>";
		final var wild = "java.util.List<*>";
		final var integers = "java.util.List<java.lang.Integer>";
		final var unknown = ReflectionUtil.UNKNOWN_TYPE_KEY;
		final var absent = "com.nonexistent.Gone";
		final var objects = "java.lang.Object[]";
		final var raws = "java.util.List[]";
		final var stringLists = "java.util.List<java.lang.String>[]";
		return Stream.of(
				Arguments.of(object, object, object),
				Arguments.of(object, string, string),
				Arguments.of(object, raw, raw),
				Arguments.of(object, strings, strings),
				Arguments.of(object, wild, wild),
				Arguments.of(object, integers, integers),
				Arguments.of(object, unknown, object),
				Arguments.of(object, absent, absent),
				Arguments.of(object, objects, objects),
				Arguments.of(object, raws, raws),
				Arguments.of(object, stringLists, stringLists),
				Arguments.of(string, string, string),
				Arguments.of(string, raw, null),
				Arguments.of(string, strings, null),
				Arguments.of(string, wild, null),
				Arguments.of(string, integers, null),
				Arguments.of(string, unknown, string),
				Arguments.of(string, absent, null),
				Arguments.of(string, objects, null),
				Arguments.of(string, raws, null),
				Arguments.of(string, stringLists, null),
				Arguments.of(raw, raw, raw),
				Arguments.of(raw, strings, strings),
				Arguments.of(raw, wild, wild),
				Arguments.of(raw, integers, integers),
				Arguments.of(raw, unknown, raw),
				Arguments.of(raw, absent, null),
				Arguments.of(raw, objects, null),
				Arguments.of(raw, raws, null),
				Arguments.of(raw, stringLists, null),
				Arguments.of(strings, strings, strings),
				Arguments.of(strings, wild, strings),
				Arguments.of(strings, integers, null),
				Arguments.of(strings, unknown, strings),
				Arguments.of(strings, absent, null),
				Arguments.of(strings, objects, null),
				Arguments.of(strings, raws, null),
				Arguments.of(strings, stringLists, null),
				Arguments.of(wild, wild, wild),
				Arguments.of(wild, integers, integers),
				Arguments.of(wild, unknown, wild),
				Arguments.of(wild, absent, null),
				Arguments.of(wild, objects, null),
				Arguments.of(wild, raws, null),
				Arguments.of(wild, stringLists, null),
				Arguments.of(integers, integers, integers),
				Arguments.of(integers, unknown, integers),
				Arguments.of(integers, absent, null),
				Arguments.of(integers, objects, null),
				Arguments.of(integers, raws, null),
				Arguments.of(integers, stringLists, null),
				Arguments.of(unknown, unknown, unknown),
				Arguments.of(unknown, absent, null),
				Arguments.of(unknown, objects, objects),
				Arguments.of(unknown, raws, raws),
				Arguments.of(unknown, stringLists, stringLists),
				Arguments.of(absent, absent, absent),
				Arguments.of(absent, objects, null),
				Arguments.of(absent, raws, null),
				Arguments.of(absent, stringLists, null),
				Arguments.of(objects, objects, objects),
				Arguments.of(objects, raws, raws),
				Arguments.of(objects, stringLists, stringLists),
				Arguments.of(raws, raws, raws),
				Arguments.of(raws, stringLists, stringLists),
				Arguments.of(stringLists, stringLists, stringLists)
		);
	}

	/**
	 * {@code classBytes} with every {@code CONSTANT_Utf8_info} passed through {@code rewrite}. The
	 * pool is walked entry by entry because a rewrite changes a string's length, and only a utf8
	 * entry carries one.
	 */
	@CheckReturnValue
	@Nonnull
	private static byte[] rewriteUtf8(
			@Nonnull byte[] classBytes, @Nonnull UnaryOperator<String> rewrite
	) throws IOException {
		final var in = new DataInputStream(new ByteArrayInputStream(classBytes));
		final var out = new ByteArrayOutputStream();
		final var data = new DataOutputStream(out);
		data.write(in.readNBytes(Integer.BYTES * 2));
		final var count = in.readUnsignedShort();
		data.writeShort(count);
		for (var i = 1; i < count; ++i) {
			final var tag = in.readUnsignedByte();
			data.writeByte(tag);
			switch (tag) {
				case CONSTANT_CLASS, CONSTANT_METHOD_TYPE, CONSTANT_MODULE, CONSTANT_PACKAGE, CONSTANT_STRING -> data.write(
						in.readNBytes(Short.BYTES)
				);
				case CONSTANT_DOUBLE, CONSTANT_LONG -> {
					data.write(in.readNBytes(Long.BYTES));
					++i;
				}
				case CONSTANT_METHOD_HANDLE -> data.write(in.readNBytes(3));
				case CONSTANT_UTF8 -> data.writeUTF(rewrite.apply(in.readUTF()));
				default -> data.write(in.readNBytes(Integer.BYTES));
			}
		}
		data.write(in.readAllBytes());
		return out.toByteArray();
	}

	private static void skipAttributes(@Nonnull ByteBuffer buffer) {
		final var count = Short.toUnsignedInt(buffer.getShort());
		for (var i = 0; i < count; ++i) {
			buffer.position(buffer.position() + Short.BYTES);
			final var length = buffer.getInt();
			buffer.position(buffer.position() + length);
		}
	}

	/**
	 * A static {@code <U> U pick} whose Signature lists other parameters than its descriptor, each
	 * measured against javac: a call it accepts needs its target type exactly when no argument it
	 * reads by the Signature mentions {@code U}. A call fitting only the descriptor is rejected, and
	 * one to a method whose varargs flag its Signature contradicts crashes javac, so neither needs it.
	 */
	private static Stream<Arguments> staleGenericReturnProvider() {
		final var fixed = "InputStaleGenericReturnApi";
		final var varargs = "InputStaleGenericVarargsReturnApi";
		final Function<String, Map<String, String>> fixedForge =
				parameters -> Map.of(GENERIC_RETURN_SIGNATURE, "<U:Ljava/lang/Object;>" + parameters + "TU;");
		final Function<String, Map<String, String>> varargsForge =
				parameters -> Map.of(GENERIC_VARARGS_RETURN_SIGNATURE, "<U:Ljava/lang/Object;>" + parameters + "TU;");
		final var strings = "(Ljava/lang/String;Ljava/lang/String;)";
		final var empty = "()";
		final var leadingString = "(Ljava/lang/String;[TU;)";
		final var overloads = "InputStaleGenericOverloadReturnApi";
		final var contradicted = Map.of(
				"<U:Ljava/lang/Object;>(Ljava/lang/String;[TU;)TU;", "<U:Ljava/lang/Object;>(Ljava/lang/String;TU;)TU;"
		);
		return Stream.of(
				Arguments.of("B1a", fixed, Map.of(), 0, false),
				Arguments.of("B1b", fixed, Map.of(), 1, false),
				Arguments.of("B1c", fixed, Map.of(), 2, false),
				Arguments.of("B2a", fixed, fixedForge.apply("(TU;TU;)"), 1, false),
				Arguments.of("B2b", fixed, fixedForge.apply("(TU;TU;)"), 2, false),
				Arguments.of("B3a", fixed, fixedForge.apply(strings), 2, true),
				Arguments.of("B3b", fixed, fixedForge.apply(strings), 1, false),
				Arguments.of("B3c", fixed, fixedForge.apply("(Ljava/lang/String;TU;)"), 2, false),
				Arguments.of("B4a", fixed, fixedForge.apply(empty), 0, true),
				Arguments.of("B4b", fixed, fixedForge.apply(empty), 1, false),
				Arguments.of("B5", fixed, fixedForge.apply("(Ljava/lang/String;)"), 1, true),
				Arguments.of("B12a", fixed, fixedForge.apply("([TU;)"), 0, false),
				Arguments.of("B12b", fixed, fixedForge.apply("([TU;)"), 1, false),
				Arguments.of("B12c", fixed, fixedForge.apply("([Ljava/lang/String;)"), 1, true),
				Arguments.of("B6a", varargs, Map.of(), 0, true),
				Arguments.of("B6b", varargs, Map.of(), 1, false),
				Arguments.of("B6c", varargs, Map.of(), 3, false),
				Arguments.of("B7a", varargs, varargsForge.apply(leadingString), 0, false),
				Arguments.of("B7b", varargs, varargsForge.apply(leadingString), 1, true),
				Arguments.of("B7c", varargs, varargsForge.apply(leadingString), 2, false),
				Arguments.of("B8", varargs, varargsForge.apply("(TU;[TU;)"), 1, false),
				Arguments.of("B9a", varargs, varargsForge.apply(empty), 0, false),
				Arguments.of("B9b", varargs, varargsForge.apply(empty), 1, false),
				Arguments.of("B10a", varargs, varargsForge.apply("([TU;TU;)"), 2, false),
				Arguments.of("B10b", varargs, varargsForge.apply("([Ljava/lang/String;TU;)"), 1, false),
				Arguments.of("B10c", varargs, varargsForge.apply("(Ljava/lang/String;)"), 1, false),
				Arguments.of("B13a", overloads, contradicted, 0, true),
				Arguments.of("B13b", overloads, contradicted, 1, false),
				Arguments.of("B13c", overloads, contradicted, 2, false)
		);
	}

	/**
	 * Diamonds whose half lists another parameter count in its Signature than in its descriptor, read
	 * as javac reads them: by the Signature, against the other half.
	 */
	private static Stream<Arguments> staleHalfSignatureProvider() {
		final var string = "java.lang.String";
		final var stringList = "java.util.List<java.lang.String>";
		final var wildcardList = "java.util.List<*>";
		final var over = Map.of(SAM_PARAMETER_SIGNATURE, STALE_SAM_PARAMETER_SIGNATURE);
		final var under = Map.of(SAM_PARAMETER_SIGNATURE, "()Ljava/lang/String;");
		final var twoLists = Map.of(
				SAM_LIST_PARAMETER_SIGNATURE,
				"(Ljava/util/List<Ljava/lang/String;>;Ljava/util/List<Ljava/lang/String;>;)Ljava/lang/String;"
		);
		final var generic = "InputForgeGenericDiamond";
		final var otherFirst = "InputForgeGenericOtherFirstDiamond";
		final var stale = "InputStaleSamSignatureApi";
		return Stream.of(
				Arguments.of("Z1", generic, stale, over, "InputStringPickForge", Map.of(), null),
				Arguments.of("Z1r", otherFirst, stale, over, "InputStringPickForge", Map.of(), null),
				Arguments.of("Z2", generic, stale, under, "InputStringPickForge", Map.of(), null),
				Arguments.of(
						"Z3",
						generic,
						stale,
						over,
						"InputTwoStringPickForge",
						Map.of(),
						new ExactMethod(List.of(string, string), string, false)
				),
				Arguments.of(
						"Z3r",
						otherFirst,
						stale,
						over,
						"InputTwoStringPickForge",
						Map.of(),
						new ExactMethod(List.of(string, string), string, false)
				),
				Arguments.of(
						"Z4",
						generic,
						stale,
						under,
						"InputNoArgPickForge",
						Map.of(),
						new ExactMethod(List.of(), string, false)
				),
				Arguments.of(
						"Z4r",
						otherFirst,
						stale,
						under,
						"InputNoArgPickForge",
						Map.of(),
						new ExactMethod(List.of(), string, false)
				),
				Arguments.of(
						"Z5",
						generic,
						stale,
						Map.of(SAM_PARAMETER_SIGNATURE, "(TT;Ljava/lang/Integer;)Ljava/lang/String;"),
						"InputTwoStringPickForge",
						Map.of(),
						null
				),
				Arguments.of(
						"Z6",
						generic,
						stale,
						Map.of(SAM_PARAMETER_SIGNATURE, "(TT;Ljava/util/List<*>;)Ljava/lang/String;"),
						"InputStringWildcardListPickForge",
						Map.of(),
						new ExactMethod(List.of(string, wildcardList), string, false)
				),
				Arguments.of(
						"Z6b",
						generic,
						stale,
						Map.of(SAM_PARAMETER_SIGNATURE, "(Ljava/util/List<*>;TT;)Ljava/lang/String;"),
						"InputWildcardListStringPickForge",
						Map.of(),
						new ExactMethod(List.of(wildcardList, string), string, false)
				),
				Arguments.of(
						"Z7",
						"InputForgeDiamond",
						"InputMalformedSamSignatureApi",
						twoLists,
						"InputMalformedSamSignatureApi",
						twoLists,
						new ExactMethod(List.of(stringList, stringList), string, false)
				),
				Arguments.of(
						"Z8",
						"InputForgeDiamond",
						"InputMalformedSamSignatureApi",
						Map.of(SAM_LIST_PARAMETER_SIGNATURE, "()Ljava/lang/String;"),
						"InputMalformedSamSignatureApi",
						Map.of(SAM_LIST_PARAMETER_SIGNATURE, "()Ljava/lang/String;"),
						new ExactMethod(List.of(), string, false)
				),
				Arguments.of(
						"Z9",
						"InputForgeDiamond",
						"InputMalformedSamSignatureApi",
						twoLists,
						"InputMalformedSamSignatureApi",
						Map.of(SAM_LIST_PARAMETER_SIGNATURE, "()Ljava/lang/String;"),
						null
				),
				Arguments.of(
						"Z10",
						"InputForgeDiamond",
						"InputMalformedSamSignatureApi",
						twoLists,
						"InputMalformedSamSignatureApi",
						Map.of(
								SAM_LIST_PARAMETER_SIGNATURE,
								"(Ljava/util/List<Ljava/lang/Integer;>;Ljava/util/List<Ljava/lang/Integer;>;)Ljava/lang/String;"
						),
						null
				),
				Arguments.of(
						"Z11",
						generic,
						stale,
						Map.of(SAM_PARAMETER_SIGNATURE, "<U:Ljava/lang/Object;>(TU;TU;)Ljava/lang/String;"),
						"InputTwoStringPickForge",
						Map.of(),
						null
				),
				Arguments.of(
						"Z12",
						generic,
						"InputStaleVarargsSamApi",
						Map.of(VARARGS_SAM_PARAMETER_SIGNATURE, "(TT;[TT;)Ljava/lang/String;"),
						"InputStringVarargsPickForge",
						Map.of(),
						new ExactMethod(List.of(string, "java.lang.String[]"), string, true)
				),
				Arguments.of(
						"Z13",
						generic,
						"InputStaleVarargsSamApi",
						Map.of(VARARGS_SAM_PARAMETER_SIGNATURE, "([TT;TT;)Ljava/lang/String;"),
						"InputStringArrayStringPickForge",
						Map.of(),
						new ExactMethod(List.of("java.lang.String[]", string), string, false)
				),
				Arguments.of(
						"Z14",
						"InputForgeDiamond",
						"InputStaleTwoArgSamApi",
						Map.of(STALE_SAM_PARAMETER_SIGNATURE, SAM_PARAMETER_SIGNATURE),
						"InputStaleSamSignatureApi",
						Map.of("<T:Ljava/lang/Object;>Ljava/lang/Object;", "<T:Ljava/lang/Number;>Ljava/lang/Object;"),
						null
				),
				Arguments.of(
						"Z14c",
						"InputForgeDiamond",
						"InputStaleTwoArgSamApi",
						Map.of(STALE_SAM_PARAMETER_SIGNATURE, SAM_PARAMETER_SIGNATURE),
						"InputStaleSamSignatureApi",
						Map.of(),
						new ExactMethod(List.of("java.lang.Object"), string, false)
				)
		);
	}

	/**
	 * {@link ReflectionUtil#exactMethods} calls of {@code pick} through a forged Signature, beside
	 * unforged controls. javac binds a call at the Signature's arity only, and fails on one whose
	 * varargs flag the Signature contradicts.
	 */
	private static Stream<Arguments> staleMethodsProvider() {
		final var integer = "java.lang.Integer";
		final var integers = List.of(integer);
		final var object = "java.lang.Object";
		final var string = "java.lang.String";
		final var api = "InputStaleSamSignatureApi";
		final var over = Map.of(SAM_PARAMETER_SIGNATURE, STALE_SAM_PARAMETER_SIGNATURE);
		final var under = Map.of(SAM_PARAMETER_SIGNATURE, "()Ljava/lang/String;");
		final var trailingArray = Map.of(SAM_PARAMETER_SIGNATURE, "(TT;[TT;)Ljava/lang/String;");
		final var varargs = "InputStaleVarargsSamApi";
		final var varargsOver = Map.of(VARARGS_SAM_PARAMETER_SIGNATURE, "(TT;[TT;)Ljava/lang/String;");
		final var varargsLeading = Map.of(VARARGS_SAM_PARAMETER_SIGNATURE, "([TT;TT;)Ljava/lang/String;");
		final var varargsEmpty = Map.of(VARARGS_SAM_PARAMETER_SIGNATURE, "()Ljava/lang/String;");
		final var statics = "InputStaleStaticApi";
		final var staticOver = Map.of(
				"<U:Ljava/lang/Object;>(TU;)Ljava/lang/String;", "<U:Ljava/lang/Object;>(TU;TU;)Ljava/lang/String;"
		);
		final var unknown = ReflectionUtil.UNKNOWN_TYPE_KEY;
		return Stream.of(
				Arguments.of("M1", api, over, 1, integers, false, null),
				Arguments.of(
						"M2",
						api,
						over,
						2,
						integers,
						false,
						List.of(new ExactMethod(List.of(integer, integer), string, false))
				),
				Arguments.of("M3", api, over, 1, null, false, null),
				Arguments.of(
						"M4",
						api,
						over,
						2,
						null,
						false,
						List.of(new ExactMethod(List.of(object, object), string, false))
				),
				Arguments.of("M5", api, under, 1, integers, false, null),
				Arguments.of("M6", api, under, 0, integers, false, List.of(new ExactMethod(List.of(), string, false))),
				Arguments.of("M7", api, under, 1, null, false, null),
				Arguments.of("M8", api, under, 0, null, false, List.of(new ExactMethod(List.of(), string, false))),
				Arguments.of("M9a", varargs, varargsOver, 0, integers, false, null),
				Arguments.of(
						"M9b",
						varargs,
						varargsOver,
						1,
						integers,
						false,
						List.of(new ExactMethod(List.of(integer, integer + "[]"), string, true))
				),
				Arguments.of(
						"M9c",
						varargs,
						varargsOver,
						3,
						integers,
						false,
						List.of(new ExactMethod(List.of(integer, integer + "[]"), string, true))
				),
				Arguments.of(
						"M9d",
						varargs,
						Map.of(),
						0,
						integers,
						false,
						List.of(new ExactMethod(List.of(integer + "[]"), string, true))
				),
				Arguments.of(
						"M9e",
						varargs,
						Map.of(VARARGS_SAM_PARAMETER_SIGNATURE, "([Ljava/util/List<TT;>;)Ljava/lang/String;"),
						1,
						null,
						false,
						List.of(new ExactMethod(List.of("java.util.List[]"), string, true))
				),
				Arguments.of(
						"M10a", api, Map.of(), 1, integers, false, List.of(new ExactMethod(integers, string, false))
				),
				Arguments.of(
						"M10b", api, Map.of(), 1, null, false, List.of(new ExactMethod(List.of(object), string, false))
				),
				Arguments.of("M11", statics, staticOver, 1, null, true, null),
				Arguments.of(
						"M12",
						statics,
						staticOver,
						2,
						null,
						true,
						List.of(new ExactMethod(List.of(unknown, unknown), string, false))
				),
				Arguments.of(
						"M12c",
						statics,
						Map.of(),
						1,
						null,
						true,
						List.of(new ExactMethod(List.of(unknown), string, false))
				),
				Arguments.of(
						"M13",
						api,
						Map.of(SAM_PARAMETER_SIGNATURE, "(Ljava/lang/Integer;)Ljava/lang/String;"),
						1,
						null,
						false,
						List.of(new ExactMethod(integers, string, false))
				),
				Arguments.of(
						"M14",
						"InputStaleNoArgSamApi",
						Map.of("()TT;", "()Ljava/lang/Integer;"),
						0,
						null,
						false,
						List.of(new ExactMethod(List.of(), integer, false))
				),
				Arguments.of(
						"M14c",
						"InputStaleNoArgSamApi",
						Map.of(),
						0,
						null,
						false,
						List.of(new ExactMethod(List.of(), object, false))
				),
				Arguments.of(
						"MC",
						api,
						Map.of(SAM_PARAMETER_SIGNATURE, "<U:[TU;>(TU;)Ljava/lang/String;"),
						1,
						null,
						false,
						null
				),
				Arguments.of(
						"MD1",
						api,
						Map.of(SAM_PARAMETER_SIGNATURE, "(" + "[".repeat(256) + "TT;)Ljava/lang/String;"),
						1,
						null,
						false,
						null
				),
				Arguments.of(
						"MD1i",
						api,
						Map.of(SAM_PARAMETER_SIGNATURE, "(" + "[".repeat(256) + "I)Ljava/lang/String;"),
						1,
						integers,
						false,
						null
				),
				Arguments.of(
						"MV1b",
						api,
						trailingArray,
						2,
						integers,
						false,
						List.of(new ExactMethod(List.of(integer, integer + "[]"), string, false))
				),
				Arguments.of("MV1c", api, trailingArray, 3, integers, false, List.of()),
				Arguments.of("MV2a", varargs, varargsLeading, 1, integers, false, null),
				Arguments.of("MV2b", varargs, varargsLeading, 2, integers, false, null),
				Arguments.of("MV3a", varargs, varargsEmpty, 0, integers, false, null),
				Arguments.of("MV3b", varargs, varargsEmpty, 1, integers, false, null)
		);
	}

	/**
	 * Lone SAMs with a forged Signature, beside unforged controls. Each was measured against javac,
	 * which reads the Signature.
	 */
	private static Stream<Arguments> staleSignatureProvider() {
		final var integer = "java.lang.Integer";
		final var integers = List.of(integer);
		final var string = "java.lang.String";
		final var unknown = ReflectionUtil.UNKNOWN_TYPE_KEY;
		final var api = "InputStaleSamSignatureApi";
		final var over = Map.of(SAM_PARAMETER_SIGNATURE, STALE_SAM_PARAMETER_SIGNATURE);
		final var under = Map.of(SAM_PARAMETER_SIGNATURE, "()Ljava/lang/String;");
		final var varargs = "InputStaleVarargsSamApi";
		return Stream.of(
				Arguments.of("C1", api, Map.of(), 1, integers, new ExactMethod(integers, string, false), true),
				Arguments.of(
						"C3",
						"InputStaleNoArgSamApi",
						Map.of(),
						0,
						integers,
						new ExactMethod(List.of(), integer, false),
						true
				),
				Arguments.of(
						"C4",
						"InputStaleTwoArgSamApi",
						Map.of(),
						2,
						integers,
						new ExactMethod(List.of(integer, integer), string, false),
						true
				),
				Arguments.of(
						"D0",
						api,
						Map.of(SAM_PARAMETER_SIGNATURE, "(" + "[".repeat(255) + "TT;)Ljava/lang/String;"),
						1,
						integers,
						new ExactMethod(List.of(integer + "[]".repeat(255)), string, false),
						true
				),
				Arguments.of(
						"D0i",
						api,
						Map.of(SAM_PARAMETER_SIGNATURE, "(" + "[".repeat(255) + "I)Ljava/lang/String;"),
						1,
						integers,
						new ExactMethod(List.of("int" + "[]".repeat(255)), string, false),
						true
				),
				Arguments.of(
						"D1",
						api,
						Map.of(SAM_PARAMETER_SIGNATURE, "(" + "[".repeat(256) + "TT;)Ljava/lang/String;"),
						1,
						integers,
						null,
						false
				),
				Arguments.of(
						"D1i",
						api,
						Map.of(SAM_PARAMETER_SIGNATURE, "(" + "[".repeat(256) + "I)Ljava/lang/String;"),
						1,
						integers,
						null,
						false
				),
				Arguments.of(
						"E1",
						api,
						Map.of(SAM_PARAMETER_SIGNATURE, "(Ljava/lang/Integer;)Ljava/lang/String;"),
						1,
						null,
						new ExactMethod(integers, string, false),
						true
				),
				Arguments.of(
						"G1",
						api,
						Map.of(SAM_PARAMETER_SIGNATURE, "<U:Ljava/lang/Object;>(TU;TU;)Ljava/lang/String;"),
						1,
						null,
						new ExactMethod(List.of(unknown, unknown), string, false),
						false
				),
				Arguments.of(
						"G2",
						api,
						Map.of(SAM_PARAMETER_SIGNATURE, "<U:Ljava/lang/Object;>()Ljava/lang/String;"),
						1,
						null,
						new ExactMethod(List.of(), string, false),
						false
				),
				Arguments.of(
						"L1a", api, over, 1, null, new ExactMethod(List.of(unknown, unknown), string, false), true
				),
				Arguments.of(
						"L1b", api, over, 1, List.of(), new ExactMethod(List.of(unknown, unknown), string, false), true
				),
				Arguments.of(
						"L1c", api, over, 1, integers, new ExactMethod(List.of(integer, integer), string, false), true
				),
				Arguments.of("L2a", api, under, 1, null, new ExactMethod(List.of(), string, false), true),
				Arguments.of("L2b", api, under, 1, List.of(), new ExactMethod(List.of(), string, false), true),
				Arguments.of("L2c", api, under, 1, integers, new ExactMethod(List.of(), string, false), true),
				Arguments.of(
						"L3",
						"InputStaleNoArgSamApi",
						Map.of("()TT;", "(TT;)TT;"),
						0,
						integers,
						new ExactMethod(integers, integer, false),
						true
				),
				Arguments.of(
						"L4",
						"InputStaleTwoArgSamApi",
						Map.of(STALE_SAM_PARAMETER_SIGNATURE, SAM_PARAMETER_SIGNATURE),
						2,
						integers,
						new ExactMethod(integers, string, false),
						true
				),
				Arguments.of("O1", "InputStaleToStringSamApi", under, 1, null, null, false),
				Arguments.of(
						"O2", "InputArrayEqualsSamApi", Map.of("([TT;)Z", "(Ljava/lang/Object;)Z"), 1, null, null, false
				),
				Arguments.of(
						"O3",
						"InputArrayEqualsSamApi",
						Map.of(),
						1,
						null,
						new ExactMethod(List.of(unknown + "[]"), "boolean", false),
						true
				),
				Arguments.of(
						"V0",
						varargs,
						Map.of(),
						1,
						integers,
						new ExactMethod(List.of(integer + "[]"), string, true),
						true
				),
				Arguments.of(
						"V1",
						varargs,
						Map.of(VARARGS_SAM_PARAMETER_SIGNATURE, "(TT;[TT;)Ljava/lang/String;"),
						1,
						integers,
						new ExactMethod(List.of(integer, integer + "[]"), string, true),
						true
				),
				Arguments.of(
						"V1b",
						api,
						Map.of(SAM_PARAMETER_SIGNATURE, "(TT;[TT;)Ljava/lang/String;"),
						1,
						integers,
						new ExactMethod(List.of(integer, integer + "[]"), string, false),
						true
				),
				Arguments.of(
						"V2",
						varargs,
						Map.of(VARARGS_SAM_PARAMETER_SIGNATURE, "([TT;TT;)Ljava/lang/String;"),
						1,
						integers,
						new ExactMethod(List.of(integer + "[]", integer), string, false),
						true
				),
				Arguments.of(
						"V3",
						varargs,
						Map.of(VARARGS_SAM_PARAMETER_SIGNATURE, "()Ljava/lang/String;"),
						1,
						integers,
						new ExactMethod(List.of(), string, false),
						true
				)
		);
	}

	/** Diamonds whose halves are one method only as wildcards and subsignatures (JLS 8.4.2) read them, each verdict javac's. */
	private static Stream<Arguments> subsignatureDiamondProvider() {
		final var list = "java.util.List";
		final var wild = "java.util.List<*>";
		final Function<List<String>, ExactMethod> sink = parameters -> new ExactMethod(parameters, "void", false);
		return Stream.of(
				Arguments.of(UnboundedSinkDiamond.class, null, sink.apply(List.of(wild))),
				Arguments.of(ObjectBoundSinkDiamond.class, null, sink.apply(List.of(wild))),
				Arguments.of(ObjectBoundSinkReversedDiamond.class, null, sink.apply(List.of(wild))),
				Arguments.of(NumberBoundSinkDiamond.class, null, sink.apply(List.of(wild))),
				Arguments.of(IntegerFloorSinkDiamond.class, null, sink.apply(List.of(wild))),
				Arguments.of(WildBoundBoxDiamond.class, null, sink.apply(List.of(wild))),
				Arguments.of(WildBoundBoxDiamond.class, List.of("java.lang.Integer"), sink.apply(List.of(wild))),
				Arguments.of(SubstitutedWildBoundDiamond.class, null, sink.apply(List.of(wild))),
				Arguments.of(SubstitutedWildFloorDiamond.class, null, sink.apply(List.of(wild))),
				Arguments.of(
						RawOverStringListSinkDiamond.class,
						null,
						sink.apply(List.of("java.util.List<java.lang.String>"))
				),
				Arguments.of(
						NestedWildSinkDiamond.class, null, sink.apply(List.of("java.util.List<java.util.List<*>>"))
				),
				Arguments.of(WildListArraySinkDiamond.class, null, sink.apply(List.of(wild + "[]"))),
				Arguments.of(
						WildListVarargsSinkDiamond.class, null, new ExactMethod(List.of(wild + "[]"), "void", true)
				),
				Arguments.of(WildTripleSinkDiamond.class, null, sink.apply(List.of(wild, wild, wild))),
				Arguments.of(WildMapSinkDiamond.class, null, sink.apply(List.of("java.util.Map<*,*>"))),
				Arguments.of(WildArgSinkDiamond.class, null, sink.apply(List.of(wild))),
				Arguments.of(WildArgMixedSinkDiamond.class, null, sink.apply(List.of(wild))),
				Arguments.of(WildArgMixedSinkReversedDiamond.class, null, sink.apply(List.of(wild))),
				Arguments.of(AnnotatedWildSinkDiamond.class, null, sink.apply(List.of(wild))),
				Arguments.of(AnnotatedBoundSinkDiamond.class, null, sink.apply(List.of(wild))),
				Arguments.of(RecursiveWildBoundDiamond.class, null, sink.apply(List.of(wild))),
				Arguments.of(OwnerTypeWildSinkDiamond.class, null, sink.apply(List.of(wild))),
				Arguments.of(
						SubstitutedOwnerVarDiamond.class, null, sink.apply(List.of(ReflectionUtil.UNKNOWN_TYPE_KEY))
				),
				Arguments.of(WildBoundArraySinkDiamond.class, null, sink.apply(List.of(wild))),
				Arguments.of(RawUnboundedSinkDiamond.class, null, sink.apply(List.of(list))),
				Arguments.of(RawUnboundedSinkReversedDiamond.class, null, sink.apply(List.of(list))),
				Arguments.of(RawWildBoxDiamond.class, null, sink.apply(List.of(list))),
				Arguments.of(RawWildBoxEqualDiamond.class, null, sink.apply(List.of(list))),
				Arguments.of(RawWildBoxReversedDiamond.class, null, sink.apply(List.of(list))),
				Arguments.of(RawStringListSinkDiamond.class, null, sink.apply(List.of(list))),
				Arguments.of(RawStringListSinkReversedDiamond.class, null, sink.apply(List.of(list))),
				Arguments.of(RawBoundedWildSinkDiamond.class, null, sink.apply(List.of(list))),
				Arguments.of(RawBoundedWildSinkReversedDiamond.class, null, sink.apply(List.of(list))),
				Arguments.of(RawVarListSinkDiamond.class, null, sink.apply(List.of(list))),
				Arguments.of(RawVarListSinkDiamond.class, List.of("java.lang.String"), sink.apply(List.of(list))),
				Arguments.of(RawParamListDiamond.class, null, sink.apply(List.of(list))),
				Arguments.of(RawCollectionOverloadDiamond.class, null, null),
				Arguments.of(RawNumberBoxMatchDiamond.class, null, sink.apply(List.of("java.lang.Number"))),
				Arguments.of(RawNumberBoxMatchReversedDiamond.class, null, sink.apply(List.of("java.lang.Number"))),
				Arguments.of(RawNumberBoxConflictDiamond.class, null, null),
				Arguments.of(RawBoxObjectDiamond.class, null, sink.apply(List.of("java.lang.Object"))),
				Arguments.of(RawBoxObjectReversedDiamond.class, null, sink.apply(List.of("java.lang.Object"))),
				Arguments.of(RawBoxListBoxDiamond.class, null, null),
				Arguments.of(RawListBoxStringDiamond.class, null, sink.apply(List.of(list))),
				Arguments.of(RawListBoxStringReversedDiamond.class, null, sink.apply(List.of(list))),
				Arguments.of(RawBoxVarListDiamond.class, null, null),
				Arguments.of(RawBoxVarListDiamond.class, List.of("java.lang.String"), null),
				Arguments.of(RawListPairBoxDiamond.class, null, sink.apply(List.of(list))),
				Arguments.of(ErasedVarSinkDiamond.class, null, null),
				Arguments.of(ErasedVarSinkDiamond.class, List.of("java.lang.String"), null),
				Arguments.of(ErasedVarSinkReversedDiamond.class, null, null),
				Arguments.of(BoundedErasedVarSinkDiamond.class, null, null),
				Arguments.of(IntersectionErasedVarDiamond.class, null, null),
				Arguments.of(IntersectionSecondBoundDiamond.class, null, null),
				Arguments.of(ErasedVarArraySinkDiamond.class, null, null),
				Arguments.of(RawArraySinkDiamond.class, null, sink.apply(List.of(list + "[]"))),
				Arguments.of(RawArraySinkReversedDiamond.class, null, sink.apply(List.of(list + "[]"))),
				Arguments.of(
						RawVarargsListSinkDiamond.class, null, new ExactMethod(List.of(list + "[]"), "void", true)
				),
				Arguments.of(
						StringVarargsRawArrayDiamond.class, null, new ExactMethod(List.of(list + "[]"), "void", true)
				),
				Arguments.of(RawGridArrayOverloadDiamond.class, null, null),
				Arguments.of(RawGridSinkDiamond.class, null, sink.apply(List.of(list + "[][]"))),
				Arguments.of(RawGridSinkReversedDiamond.class, null, sink.apply(List.of(list + "[][]"))),
				Arguments.of(RawArrayBoxObjectDiamond.class, null, sink.apply(List.of("java.lang.Object[]"))),
				Arguments.of(RawClassPairDiamond.class, null, sink.apply(List.of(list, "java.lang.Class"))),
				Arguments.of(RawClassPairReversedDiamond.class, null, sink.apply(List.of(list, "java.lang.Class"))),
				Arguments.of(RawOwnerItemSinkDiamond.class, null, sink.apply(List.of(OuterBox.Item.class.getName()))),
				Arguments.of(
						RawOwnerItemSinkReversedDiamond.class, null, sink.apply(List.of(OuterBox.Item.class.getName()))
				),
				Arguments.of(TripleRawFirstDiamond.class, null, sink.apply(List.of(list))),
				Arguments.of(TripleRawMiddleDiamond.class, null, sink.apply(List.of(list))),
				Arguments.of(TripleRawLastDiamond.class, null, sink.apply(List.of(list))),
				Arguments.of(
						ReturnFromSubsignatureDiamond.class,
						null,
						new ExactMethod(List.of(list), "java.lang.String", false)
				),
				Arguments.of(
						ReturnFromSubsignatureReversedDiamond.class,
						null,
						new ExactMethod(List.of(list), "java.lang.String", false)
				),
				Arguments.of(ReturnNotSubstitutableDiamond.class, null, null),
				Arguments.of(OthersOrderDiamond.class, null, null),
				Arguments.of(OthersOrderReversedDiamond.class, null, null),
				Arguments.of(
						RankedPairOtherDiamond.class, null, new ExactMethod(List.of(list), "java.lang.String", false)
				),
				Arguments.of(
						RankedPairOtherReversedDiamond.class,
						null,
						new ExactMethod(List.of(list), "java.lang.String", false)
				),
				Arguments.of(RawReturnFromSubsignatureDiamond.class, null, new ExactMethod(List.of(list), list, false)),
				Arguments.of(
						RawReturnFromSubsignatureReversedDiamond.class,
						null,
						new ExactMethod(List.of(list), list, false)
				),
				Arguments.of(UnknownReturnOtherDiamond.class, null, null),
				Arguments.of(UnknownReturnOtherDiamond.class, List.of(ReflectionUtil.UNKNOWN_TYPE_KEY), null),
				Arguments.of(
						UnknownReturnOtherDiamond.class,
						List.of("java.lang.Object"),
						new ExactMethod(List.of(list), "java.lang.Object", false)
				),
				Arguments.of(UnknownReturnOtherDiamond.class, List.of("java.lang.String"), null),
				Arguments.of(UnknownReturnSubsignatureDiamond.class, null, null),
				Arguments.of(UnknownReturnSubsignatureDiamond.class, List.of("com.nonexistent.Gone"), null),
				Arguments.of(
						UnknownReturnSubsignatureDiamond.class,
						List.of("java.lang.String"),
						new ExactMethod(List.of(list), "java.lang.String", false)
				),
				Arguments.of(RawThroughBoundDiamond.class, null, null),
				Arguments.of(RawThroughBoundObjectDiamond.class, null, sink.apply(List.of("java.lang.Object")))
		);
	}

	private static Stream<Arguments> threeReturnKeyProvider() {
		final var object = "java.lang.Object";
		final var string = "java.lang.String";
		final var raw = "java.util.List";
		final var strings = "java.util.List<java.lang.String>";
		final var wild = "java.util.List<*>";
		final var integers = "java.util.List<java.lang.Integer>";
		final var unknown = ReflectionUtil.UNKNOWN_TYPE_KEY;
		final var absent = "com.nonexistent.Gone";
		final var lost = "com.nonexistent.Lost";
		return Stream.of(
				Arguments.of(List.of(absent, object, object), absent),
				Arguments.of(List.of(object, absent, object), absent),
				Arguments.of(List.of(object, object, absent), absent),
				Arguments.of(List.of(absent, string, object), null),
				Arguments.of(List.of(string, absent, object), null),
				Arguments.of(List.of(object, string, absent), null),
				Arguments.of(List.of(absent, absent, object), absent),
				Arguments.of(List.of(absent, object, absent), absent),
				Arguments.of(List.of(absent, lost, object), null),
				Arguments.of(List.of(absent, absent, lost), null),
				Arguments.of(List.of(absent, absent, string), null),
				Arguments.of(List.of(unknown, absent, object), null),
				Arguments.of(List.of(absent, unknown, object), null),
				Arguments.of(List.of(strings, unknown, unknown), strings),
				Arguments.of(List.of(unknown, strings, unknown), strings),
				Arguments.of(List.of(unknown, unknown, strings), strings),
				Arguments.of(List.of(strings, raw, wild), strings),
				Arguments.of(List.of(raw, wild, strings), strings),
				Arguments.of(List.of(wild, strings, raw), strings),
				Arguments.of(List.of(integers, strings, raw), null),
				Arguments.of(List.of(strings, raw, integers), null),
				Arguments.of(List.of(raw, integers, strings), null),
				Arguments.of(List.of(wild, integers, strings), null),
				Arguments.of(List.of(raw, wild, integers), integers),
				Arguments.of(List.of(raw, integers, wild), integers),
				Arguments.of(List.of(unknown, unknown, unknown), unknown),
				Arguments.of(List.of(unknown, "com.nonexistent.Gone", unknown), null),
				Arguments.of(
						List.of("com.nonexistent.Gone", "com.nonexistent.Gone", "com.nonexistent.Gone"),
						"com.nonexistent.Gone"
				),
				Arguments.of(List.of(string, object, object), string),
				Arguments.of(List.of(object, string, object), string),
				Arguments.of(List.of(object, object, string), string),
				Arguments.of(List.of(string, object, integers), null),
				Arguments.of(List.of(unknown, object, string), string)
		);
	}

	/** {@link #forgedSignatureProvider}'s templates left as javac writes them, so a forge row cannot pass by never reaching the fold. */
	private static Stream<Arguments> unforgedSignatureProvider() {
		return Stream.of(
				Arguments.of(
						"S0",
						"InputMalformedSamSignatureApi",
						List.of("java.util.List<java.lang.String>"),
						"java.lang.String"
				),
				Arguments.of(
						"S4", "InputSamForgeReturn", List.of("java.lang.String"), "java.util.List<java.lang.String>"
				)
		);
	}

	/**
	 * A forged diamond whose type parameters, written as a class Signature lists them, disagree with
	 * the {@code T extends Number} its half returns, beside a half returning {@code other}: each row
	 * measured against javac on the source spelling of the diamond's own bounds, which decide. A
	 * wildcard passed to the half, which no source can write, tells nothing and refuses. Every row
	 * with type arguments refuses without them, its unknown variables then all unbound.
	 */
	private static Stream<Arguments> unknownReturnBoundProvider() {
		final var unbound = "<T:Ljava/lang/Object;>";
		final var chained = "<T:TU;U:Ljava/lang/Object;>";
		final var string = "Ljava/lang/String;";
		final var charSequence = "Ljava/lang/CharSequence;";
		final var intersection = "<T:Ljava/lang/Number;:Ljava/lang/CharSequence;>";
		final var any = ReflectionUtil.UNKNOWN_TYPE_KEY;
		return Stream.of(
				Arguments.of("IB1", unbound, "TT;", string, null, null),
				Arguments.of("IB2", "<T:Ljava/lang/String;>", "TT;", string, null, "java.lang.String"),
				Arguments.of("IB3", intersection, "TT;", string, null, null),
				Arguments.of("IB4", intersection, "TT;", charSequence, null, "java.lang.CharSequence"),
				Arguments.of("IB5", "<T:TU;U:Ljava/lang/String;>", "TT;", string, null, "java.lang.String"),
				Arguments.of(
						"IB6",
						"<T:TU;:Ljava/lang/CharSequence;U:TT;>",
						"TT;",
						charSequence,
						null,
						"java.lang.CharSequence"
				),
				Arguments.of("IB7", chained, "TU;", string, List.of("java.lang.String", any), "java.lang.String"),
				Arguments.of(
						"IB8",
						"<T:TV;:TU;U:Ljava/lang/Object;V:TT;>",
						"TU;",
						string,
						List.of("java.lang.String", any, any),
						"java.lang.String"
				),
				Arguments.of("IB9", chained, "TU;", string, List.of("java.lang.Integer", any), null),
				Arguments.of("IB10", unbound, "[TT;", "Ljava/lang/Cloneable;", null, "java.lang.Cloneable"),
				Arguments.of("IB11", unbound, "[TT;", string, null, null),
				Arguments.of(
						"IB12",
						chained,
						"[TU;",
						"[Ljava/lang/String;",
						List.of("java.lang.String", any),
						"java.lang.String[]"
				),
				Arguments.of("IB13", unbound, "[[TT;", "[Ljava/lang/Cloneable;", null, "java.lang.Cloneable[]"),
				Arguments.of("IB14", unbound, "*", string, null, null)
		);
	}

	private static Stream<Arguments> unloadableBoundProvider() {
		final var absent = "com.nonexistent.Gone";
		final var integer = "java.lang.Integer";
		final var string = "java.lang.String";
		final var strings = "java.lang.String[]";
		return Stream.of(
				Arguments.of(BoxObjectDiamond.class, BoxObjectReversedDiamond.class, List.of(absent), absent),
				Arguments.of(BoxObjectDiamond.class, BoxObjectReversedDiamond.class, List.of(string), string),
				Arguments.of(StringBoundBoxDiamond.class, StringBoundBoxReversedDiamond.class, List.of(absent), null),
				Arguments.of(StringBoundBoxDiamond.class, StringBoundBoxReversedDiamond.class, List.of(string), string),
				Arguments.of(
						BoundedBoxNumberDiamond.class, BoundedBoxNumberReversedDiamond.class, List.of(absent), null
				),
				Arguments.of(
						BoundedBoxNumberDiamond.class, BoundedBoxNumberReversedDiamond.class, List.of(integer), integer
				),
				Arguments.of(
						NumberBoxNumberDiamond.class, NumberBoxNumberReversedDiamond.class, List.of(absent), absent
				),
				Arguments.of(
						NumberBoxNumberDiamond.class, NumberBoxNumberReversedDiamond.class, List.of(integer), integer
				),
				Arguments.of(
						NumberBoxIntegerDiamond.class, NumberBoxIntegerReversedDiamond.class, List.of(absent), null
				),
				Arguments.of(
						NumberBoxIntegerDiamond.class, NumberBoxIntegerReversedDiamond.class, List.of(integer), integer
				),
				Arguments.of(
						NumberBoxObjectDiamond.class, NumberBoxObjectReversedDiamond.class, List.of(absent), absent
				),
				Arguments.of(
						NumberChainBoxDiamond.class,
						NumberChainBoxReversedDiamond.class,
						List.of("com.nonexistent.Lost", absent),
						null
				),
				Arguments.of(
						NumberChainBoxDiamond.class,
						NumberChainBoxReversedDiamond.class,
						List.of(absent, absent),
						absent
				),
				Arguments.of(
						NumberChainBoxDiamond.class, NumberChainBoxReversedDiamond.class, List.of(absent, integer), null
				),
				Arguments.of(
						NumberChainBoxDiamond.class,
						NumberChainBoxReversedDiamond.class,
						List.of(integer, integer),
						integer
				),
				Arguments.of(
						MixedBoundTripleDiamond.class,
						MixedBoundTripleReversedDiamond.class,
						List.of(absent, absent),
						absent
				),
				Arguments.of(
						MixedBoundTripleDiamond.class,
						MixedBoundTripleReversedDiamond.class,
						List.of("java.lang.Number", absent),
						absent
				),
				Arguments.of(
						MixedBoundTripleDiamond.class,
						MixedBoundTripleReversedDiamond.class,
						List.of("com.nonexistent.Lost", absent),
						null
				),
				Arguments.of(
						MixedBoundTripleDiamond.class,
						MixedBoundTripleReversedDiamond.class,
						List.of(integer, absent),
						null
				),
				Arguments.of(
						ListOfBoxDiamond.class,
						ListOfBoxReversedDiamond.class,
						List.of(absent),
						"java.util.List<" + absent + '>'
				),
				Arguments.of(ListBoundBoxDiamond.class, ListBoundBoxReversedDiamond.class, List.of(absent), null),
				Arguments.of(
						BoxArrayObjectArrayDiamond.class,
						BoxArrayObjectArrayReversedDiamond.class,
						List.of(absent),
						absent + "[]"
				),
				Arguments.of(
						BoxArrayObjectArrayDiamond.class,
						BoxArrayObjectArrayReversedDiamond.class,
						List.of(string),
						strings
				),
				Arguments.of(
						BoundedBoxArrayNumberDiamond.class,
						BoundedBoxArrayNumberReversedDiamond.class,
						List.of(absent),
						null
				),
				Arguments.of(
						BoundedBoxArrayNumberDiamond.class,
						BoundedBoxArrayNumberReversedDiamond.class,
						List.of(integer),
						integer + "[]"
				),
				Arguments.of(
						IntersectionComparableDiamond.class,
						IntersectionComparableReversedDiamond.class,
						List.of(absent),
						absent
				),
				Arguments.of(
						IntersectionSerializableDiamond.class,
						IntersectionSerializableReversedDiamond.class,
						List.of(absent),
						null
				)
		);
	}

	private static Stream<Arguments> unloadableReturnKeyPairProvider() {
		final var object = "java.lang.Object";
		final var string = "java.lang.String";
		final var absent = "com.nonexistent.Gone";
		final var absents = absent + "[]";
		final var absentStrings = absent + "<java.lang.String>";
		final var absentList = "java.util.List<" + absent + '>';
		final var absentWild = absent + "<*>";
		final var declaration = "#12:4";
		final var widest = "[]".repeat(255);
		return Stream.of(
				Arguments.of("java.lang.Number", absent, null),
				Arguments.of("com.nonexistent.Lost", absent, null),
				Arguments.of("int", absent, null),
				Arguments.of(absents, object, absents),
				Arguments.of(absents, "java.lang.Object[]", null),
				Arguments.of(absents, absents, absents),
				Arguments.of(absents, absent, null),
				Arguments.of(absentList, object, absentList),
				Arguments.of(absentList, string, null),
				Arguments.of(absentList, "java.util.List", absentList),
				Arguments.of(absentList, "java.util.List<java.lang.String>", null),
				Arguments.of(absentList, "java.util.List<*>", absentList),
				Arguments.of(absentList, absent, null),
				Arguments.of(absentStrings, object, absentStrings),
				Arguments.of(absentStrings, string, null),
				Arguments.of(absentStrings, absent + "<java.lang.Integer>", null),
				Arguments.of(absent, absentStrings, null),
				Arguments.of(absentWild, object, absentWild),
				Arguments.of(absentWild, string, null),
				Arguments.of(absentWild, absentStrings, null),
				Arguments.of(declaration, object, declaration),
				Arguments.of(declaration, string, null),
				Arguments.of("'12:4", object, "'12:4"),
				Arguments.of("'12:4", string, null),
				Arguments.of(absent + widest, object, absent + widest),
				Arguments.of(absent + widest + "[]", object, null),
				Arguments.of(declaration + widest + "[]", object, null),
				Arguments.of("'12:4" + widest + "[]", object, null)
		);
	}

	/** With no {@code thrown}, the parameters read and the throw comes later, from erasing one or from reading the return. */
	private static Stream<Arguments> unreadableGenericReturnProvider() {
		final var fixed = "InputStaleGenericReturnApi";
		final var absent = "<U:Ljava/lang/Object;>(Ljava/util/List<Lnope/Gone;>;)TU;";
		final var overDeep = "[".repeat(256);
		return Stream.of(
				Arguments.of(
						"B11f",
						fixed,
						GENERIC_RETURN_SIGNATURE,
						"<U:Ljava/lang/Object;>(" + overDeep + "I)TU;",
						Object.class,
						IllegalArgumentException.class
				),
				Arguments.of(
						"B11h",
						fixed,
						GENERIC_RETURN_SIGNATURE,
						"<U:Ljava/lang/Object;>(TU;)" + overDeep + "I",
						Object.class,
						null
				),
				Arguments.of(
						"B11g",
						"InputStaleGenericVarargsReturnApi",
						GENERIC_VARARGS_RETURN_SIGNATURE,
						"<U:Ljava/lang/Object;>(" + overDeep + "TU;)TU;",
						Object[].class,
						null
				),
				Arguments.of(
						"B11a",
						fixed,
						GENERIC_RETURN_SIGNATURE,
						"<U:Ljava/lang/Object;>(Ljava/util/List<X",
						Object.class,
						GenericSignatureFormatError.class
				),
				Arguments.of(
						"B11b",
						fixed,
						GENERIC_RETURN_SIGNATURE,
						"<U:Ljava/lang/Object;>(Ljava/util/List<Ljava/lang/String;Ljava/lang/Integer;>;)TU;",
						Object.class,
						MalformedParameterizedTypeException.class
				),
				Arguments.of(
						"B11c", fixed, GENERIC_RETURN_SIGNATURE, absent, Object.class, TypeNotPresentException.class
				),
				Arguments.of(
						"B11e",
						fixed,
						GENERIC_RETURN_SIGNATURE,
						"<U:Ljava/lang/Object;>(" + "La<".repeat(12_000) + "La;" + ">;".repeat(12_000) + ")TU;",
						Object.class,
						StackOverflowError.class
				),
				Arguments.of(
						"B11d",
						"InputStaleGenericVarargsReturnApi",
						GENERIC_VARARGS_RETURN_SIGNATURE,
						"<U:Ljava/lang/Object;>([Ljava/util/List<Lnope/Gone;>;)TU;",
						Object[].class,
						TypeNotPresentException.class
				)
		);
	}

	private static Stream<Arguments> unreadableSamSignatureProvider() {
		return Stream.of(
				Arguments.of("Mpte", TWO_ARGUMENT_LIST_PARAMETER_SIGNATURE, MalformedParameterizedTypeException.class),
				Arguments.of("Tnpe", ABSENT_ARGUMENT_LIST_PARAMETER_SIGNATURE, TypeNotPresentException.class)
		);
	}

	/** Wildcard bounds that throw only once read, which javac rejects a lambda over ("cannot access Gone"). */
	private static Stream<Arguments> unreadableWildcardBoundProvider() {
		final var absentUpper = wildListForge("+Lnope/Gone;");
		return Stream.of(
				Arguments.of("WU81", absentUpper, Map.of(), TypeNotPresentException.class),
				Arguments.of("WU82", absentUpper, absentUpper, TypeNotPresentException.class),
				Arguments.of(
						"WU83",
						wildListForge("+Ljava/util/Map<Ljava/lang/String;>;"),
						wildListForge("+Ljava/util/Map<Ljava/lang/String;>;"),
						MalformedParameterizedTypeException.class
				),
				Arguments.of(
						"WU84",
						wildListForge("-Lnope/Gone;"),
						wildListForge("-Lnope/Gone;"),
						TypeNotPresentException.class
				)
		);
	}

	/** A class file's {@code CONSTANT_Utf8_info} entry holding {@code text}, which is ASCII. */
	@CheckReturnValue
	@Nonnull
	private static String utf8Constant(@Nonnull String text) {
		return new String(new char[]{CONSTANT_UTF8, (char) (text.length() >> Byte.SIZE), (char) (text.length() & 0xFF)})
				+ text;
	}

	/** Rewrites {@code InputWildListPickForge}'s {@code List<? extends Number>} to a {@code List} of {@code argument}, a signature type argument. */
	@CheckReturnValue
	@Nonnull
	private static Map<String, String> wildListForge(@Nonnull String argument) {
		return Map.of(WILD_LIST_SIGNATURE, wildListSignature(argument));
	}

	@CheckReturnValue
	@Nonnull
	private static String wildListSignature(@Nonnull String argument) {
		return "(Ljava/util/List<" + argument + ">;)Ljava/lang/String;";
	}

	@Test
	public void testAcceptsValueOfType() {
		assertTrue(ReflectionUtil.acceptsValueOfType("java.util.List", "java.util.ArrayList"));
		assertTrue(ReflectionUtil.acceptsValueOfType("java.lang.Object", "java.util.List"));
		assertTrue(ReflectionUtil.acceptsValueOfType("java.util.List", "java.util.List"));
		assertFalse(ReflectionUtil.acceptsValueOfType("java.util.ArrayList", "java.util.List"));
		assertFalse(ReflectionUtil.acceptsValueOfType("java.util.List", "java.util.Set"));
	}

	@Test
	public void testAcceptsValueOfTypeUnknownClass() {
		assertFalse(ReflectionUtil.acceptsValueOfType("does.not.Exist", "java.util.List"));
		assertFalse(ReflectionUtil.acceptsValueOfType("java.util.List", "does.not.Exist"));
	}

	@MethodSource("applyJavaNamingHeuristicProvider")
	@ParameterizedTest
	public void testApplyJavaNamingHeuristic(@Nonnull String input, @Nonnull String expected) {
		assertEquals(expected, ReflectionUtil.applyJavaNamingHeuristic(input));
	}

	@Test
	public void testArgumentMayApplyPastTheArrayDimensionLimit() {
		assertTrue(ReflectionUtil.argumentMayApply("int", "java.lang.String" + "[]".repeat(256)));
		assertFalse(ReflectionUtil.argumentMayApply("int", "java.lang.String" + "[]".repeat(255)));
	}

	@Test
	public void testBinaryName() {
		assertEquals("java.util.List", ReflectionUtil.binaryName("java.util.List"));
		assertEquals("java.util.Map$Entry", ReflectionUtil.binaryName("java.util.Map.Entry"));
		assertEquals("java.util.Map$Entry", ReflectionUtil.binaryName("java.util.Map$Entry"));
	}

	@Test
	public void testBinaryNameUnknownClass() {
		assertNull(ReflectionUtil.binaryName("does.not.Exist"));
	}

	/**
	 * A primitive parameter takes a boxed or narrower argument by unboxing or widening (JLS 15.12.2.2-3),
	 * so the {@code String} overload binds and its {@code Charset} sibling's {@code IOException} is
	 * weighed; only a {@code null} argument cannot reach a primitive.
	 */
	@CsvSource(delimiter = '|', value = {
			"true  | int",
			"true  | java.lang.Integer",
			"true  | short",
			"false | null"
	})
	@ParameterizedTest
	public void testCharsetOverloadWidensCheckedExceptionsThroughAPrimitiveParameter(
			boolean expected, @Nonnull String countType
	) {
		final var argumentTypes = List.of(countType, "java.lang.String");
		assertEquals(
				expected,
				ReflectionUtil.charsetOverloadWidensCheckedExceptions(
						ClasspathCharsetCountOverloads.class.getName(), "write", 1, argumentTypes
				)
		);
	}

	@MethodSource("collectionInterfaceFqcnTypes")
	@ParameterizedTest
	public void testCollectionInterfaceFqcn(@Nonnull String fqcn, @Nullable String expected) {
		assertEquals(expected, ReflectionUtil.collectionInterfaceFqcn(fqcn));
	}

	@Test
	public void testDeclaredTypeParameterCount() {
		assertEquals(1, ReflectionUtil.declaredTypeParameterCount("java.util.List"));
		assertEquals(2, ReflectionUtil.declaredTypeParameterCount("java.util.Map"));
		assertEquals(0, ReflectionUtil.declaredTypeParameterCount("java.lang.String"));
	}

	@Test
	public void testDeclaredTypeParameterCountUnknownClass() {
		assertEquals(-1, ReflectionUtil.declaredTypeParameterCount("does.not.Exist"));
	}

	@CsvSource(delimiter = '|', nullValues = "null", value = {
			"true | java.io.FilterInputStream | in | null",
			"true | java.io.BufferedInputStream | in | null",
			"true | java.lang.Integer | MAX_VALUE | null",
			"true | java.io.ObjectOutputStream | TC_NULL | null",
			"true | com.etk2000.checkstyle.testhelpers.ClasspathFieldStability | packaged | com.etk2000.checkstyle.testhelpers",
			"true | com.etk2000.checkstyle.testhelpers.ClasspathFieldStability | plain | com.etk2000.checkstyle",
			"false | java.lang.Integer | value | null",
			"false | java.io.FilterInputStream | stream | null",
			"false | com.etk2000.checkstyle.testhelpers.ClasspathFieldStability | packaged | com.etk2000.checkstyle",
			"false | com.etk2000.checkstyle.testhelpers.ClasspathFieldStability | hidden | com.etk2000.checkstyle.testhelpers"
	})
	@ParameterizedTest
	public void testDeclaresFieldNamed(
			boolean expected, @Nonnull String fqcn, @Nonnull String fieldName, @Nullable String fromPackage
	) {
		assertEquals(expected, ReflectionUtil.declaresFieldNamed(fqcn, fieldName, fromPackage));
	}

	@Test
	public void testDeclaresFieldNamedUnknownClass() {
		assertNull(ReflectionUtil.declaresFieldNamed("does.not.Exist", "in", null));
	}

	@Test
	public void testDeclaresMethodErasureArityMismatch() {
		assertFalse(ReflectionUtil.declaresMethodErasure("java.util.AbstractMap", "putAll", List.of()));
	}

	@Test
	public void testDeclaresMethodErasureArrayParameterType() {
		assertTrue(ReflectionUtil.declaresMethodErasure("java.lang.String", "valueOf", List.of("char[]")));
	}

	@Test
	public void testDeclaresMethodErasureBridgeMethodExcluded() {
		assertFalse(ReflectionUtil.declaresMethodErasure("java.lang.String", "compareTo", List.of("java.lang.Object")));
		assertTrue(ReflectionUtil.declaresMethodErasure("java.lang.String", "compareTo", List.of("java.lang.String")));
	}

	@Test
	public void testDeclaresMethodErasureInheritedFromSupertype() {
		assertTrue(ReflectionUtil.declaresMethodErasure("java.util.EnumMap", "putAll", List.of("java.util.Map")));
	}

	@Test
	public void testDeclaresMethodErasureMatchesMultipleParameters() {
		assertTrue(ReflectionUtil.declaresMethodErasure(
				"java.lang.String", "regionMatches", List.of("int", "java.lang.String", "int", "int")
		));
		assertFalse(ReflectionUtil.declaresMethodErasure(
				"java.lang.String", "regionMatches", List.of("java.lang.String", "int", "int", "int")
		));
	}

	@Test
	public void testDeclaresMethodErasureMatchesParameterType() {
		assertTrue(ReflectionUtil.declaresMethodErasure("java.util.AbstractMap", "putAll", List.of("java.util.Map")));
	}

	@Test
	public void testDeclaresMethodErasurePrivateMethodExcluded() {
		final var fqcn = "com.etk2000.checkstyle.ReflectionUtilTest$PrivateMethodHolder";
		assertFalse(ReflectionUtil.declaresMethodErasure(fqcn, "hidden", List.of("java.lang.String")));
		assertTrue(ReflectionUtil.declaresMethodErasure(fqcn, "size", List.of("java.lang.String")));
	}

	@Test
	public void testDeclaresMethodErasureProtectedOnTheDeclaringClass() {
		assertTrue(
				ReflectionUtil.declaresMethodErasure("java.util.AbstractList", "removeRange", List.of("int", "int"))
		);
	}

	@Test
	public void testDeclaresMethodErasureStaticInterfaceMethodExcluded() {
		assertFalse(ReflectionUtil.declaresMethodErasure("java.util.List", "of", List.of()));
		assertTrue(ReflectionUtil.declaresMethodErasure("java.util.List", "clear", List.of()));
	}

	@Test
	public void testDeclaresMethodErasureUnknownClass() {
		assertFalse(
				ReflectionUtil.declaresMethodErasure("com.nonexistent.FakeClass", "putAll", List.of("java.util.Map"))
		);
	}

	@Test
	public void testDeclaresMethodErasureUnknownMethodName() {
		assertFalse(
				ReflectionUtil.declaresMethodErasure("java.util.AbstractMap", "storeAll", List.of("java.util.Map"))
		);
	}

	@Test
	public void testDeclaresMethodErasureWrongParameterType() {
		assertFalse(ReflectionUtil.declaresMethodErasure("java.util.AbstractMap", "putAll", List.of("java.util.List")));
	}

	@Test
	public void testDeclaresMethodNamedAndExactMethodsReadAProtectedOverload() {
		assertTrue(ReflectionUtil.declaresMethodNamed("java.util.AbstractList", "removeRange"));
		final var methods = ReflectionUtil.exactMethods(
				"java.util.AbstractList", "removeRange", 2, List.of("java.lang.String"), false, true, null
		);
		assertEquals(List.of(new ExactMethod(List.of("int", "int"), "void", false)), methods);
		assertEquals(
				List.of(),
				ReflectionUtil.exactMethods(
						"java.util.AbstractList", "removeRange", 2, List.of("java.lang.String"), false, false, null
				)
		);
	}

	@Test
	public void testDeclaresMethodNamedAndExactMethodsWithAnUnreadableDeclaredMethod(
			@TempDir Path dir
	) throws Exception {
		final var compiled = ToolProvider.getSystemJavaCompiler().run(
				null,
				null,
				null,
				"-d",
				dir.toString(),
				LINKAGE_PROBE_SOURCES.resolve("InputLinkageProbeMissing.java").toString(),
				LINKAGE_PROBE_SOURCES.resolve("InputLinkageProbeProtectedOverloadApi.java").toString()
		);
		assertEquals(0, compiled);

		final var api = MethodHandles.lookup().defineClass(
				Files.readAllBytes(dir.resolve("com/etk2000/checkstyle/InputLinkageProbeProtectedOverloadApi.class"))
		);
		assertFalse(ReflectionUtil.hasUnreadableMembers(api.getName()), "getMethods() must still read the probe");
		assertNull(ReflectionUtil.declaresMethodNamed(api.getName(), "pick"));
		assertNull(ReflectionUtil.exactMethods(api.getName(), "pick", 1, null, false, true, null));
		assertNull(ReflectionUtil.exactMethods(api.getName(), "pick", 1, null, false, false, null));
		assertNull(ReflectionUtil.inheritsMethodNamed(api.getName(), "pick", Set.of(), null));
	}

	@Test
	public void testDeclaresMethodNamedKeepsAnInterfaceOwnStaticThatNoImplementorInherits() {
		final var iface = "com.etk2000.checkstyle.testhelpers.ClasspathStringLabelInterface";
		assertEquals(true, ReflectionUtil.declaresMethodNamed(iface, "label"));
		assertEquals(false, ReflectionUtil.inheritsMethodNamed(iface, "label", Set.of(), null));
		assertEquals(
				List.of(new ExactMethod(List.of(), "java.lang.String", false)),
				ReflectionUtil.exactMethods(iface, "label", 0, null, true, false, null)
		);
		assertEquals(List.of(), ReflectionUtil.exactMethods(iface, "label", 0, null, true, true, null));
	}

	@Test
	public void testDeclaresOverloadAtChainCrossPackagePackagePrivateExcluded() {
		assertFalse(ReflectionUtil.declaresOverloadAt("java.io.IOException", "setCause", 1));
		assertTrue(ReflectionUtil.declaresOverloadAt("java.lang.Exception", "setCause", 1));
	}

	@Test
	public void testDeclaresOverloadAtChainPrivateExcluded() {
		final var fqcn = "com.etk2000.checkstyle.ReflectionUtilTest$PrivateMethodHolder";
		assertFalse(ReflectionUtil.declaresOverloadAt(fqcn, "hidden", 1));
		assertTrue(ReflectionUtil.declaresOverloadAt(fqcn, "size", 1));
	}

	@Test
	public void testDeclaresOverloadAtChainProtectedSupertypeMethod() {
		assertTrue(ReflectionUtil.declaresOverloadAt("java.util.Stack", "removeRange", 2));
		assertFalse(ReflectionUtil.declaresOverloadAt("java.util.Stack", "removeRange", 1));
	}

	@Test
	public void testDeclaresOverloadAtChainVarargs() {
		final var fqcn = "com.etk2000.checkstyle.ReflectionUtilTest$ProtectedVarargsHolder";
		assertTrue(ReflectionUtil.declaresOverloadAt(fqcn, "gather", 1));
		assertTrue(ReflectionUtil.declaresOverloadAt(fqcn, "gather", 5));
		assertFalse(ReflectionUtil.declaresOverloadAt(fqcn, "gather", 0));
	}

	@Test
	public void testDeclaresOverloadAtExactArity() {
		assertTrue(ReflectionUtil.declaresOverloadAt("java.lang.String", "substring", 1));
		assertTrue(ReflectionUtil.declaresOverloadAt("java.lang.String", "substring", 2));
	}

	@Test
	public void testDeclaresOverloadAtInheritedInterfaceDefault() {
		assertTrue(ReflectionUtil.declaresOverloadAt("java.util.ArrayList", "stream", 0));
	}

	@Test
	public void testDeclaresOverloadAtInheritedInterfaceVarargs() {
		final var fqcn = "com.etk2000.checkstyle.ReflectionUtilTest$InheritedVarargsUser";
		assertTrue(ReflectionUtil.declaresOverloadAt(fqcn, "join", 0));
		assertTrue(ReflectionUtil.declaresOverloadAt(fqcn, "join", 3));
	}

	@Test
	public void testDeclaresOverloadAtNoSuchArity() {
		assertFalse(ReflectionUtil.declaresOverloadAt("java.lang.String", "substring", 0));
		assertFalse(ReflectionUtil.declaresOverloadAt("java.lang.String", "substring", 3));
	}

	@Test
	public void testDeclaresOverloadAtStaticInterfaceMethodExcluded() {
		assertFalse(ReflectionUtil.declaresOverloadAt("java.util.Comparator", "comparing", 1));
		assertTrue(ReflectionUtil.declaresOverloadAt("java.util.Comparator", "compare", 2));
	}

	@Test
	public void testDeclaresOverloadAtUnknownClass() {
		assertFalse(ReflectionUtil.declaresOverloadAt("com.nonexistent.FakeClass", "size", 0));
	}

	@Test
	public void testDeclaresOverloadAtUnknownMethodName() {
		assertFalse(ReflectionUtil.declaresOverloadAt("java.lang.String", "storeAll", 1));
	}

	@Test
	public void testDeclaresOverloadAtVarargs() {
		assertTrue(ReflectionUtil.declaresOverloadAt("java.util.Arrays", "asList", 0));
		assertTrue(ReflectionUtil.declaresOverloadAt("java.util.Arrays", "asList", 1));
		assertTrue(ReflectionUtil.declaresOverloadAt("java.util.Arrays", "asList", 12));
	}

	@MethodSource({"foldedSamProvider", "functionalDiamondProvider", "refusedDiamondProvider"})
	@ParameterizedTest
	public void testDiamondAnswersAgree(@Nonnull String fqcn) {
		assertEquals(ReflectionUtil.isFunctionalInterface(fqcn), ReflectionUtil.exactSam(fqcn, null) != null);
	}

	/**
	 * The bound rows rank each half by the return its declaring interface erases to, so a helper
	 * edited to declare a different bound would let them pass by accident.
	 */
	@MethodSource("diamondErasedReturnsProvider")
	@ParameterizedTest
	public void testDiamondHalvesEraseToTheirBounds(@Nonnull Class<?> diamond, @Nonnull List<String> expected) {
		final var erased = new ArrayList<String>();
		for (var method : diamond.getMethods()) {
			if ("m".equals(method.getName()))
				erased.add(method.getReturnType().getTypeName());
		}
		erased.sort(null);
		assertEquals(expected, erased);
	}

	/**
	 * The diamond rows only exercise the collapse while {@code getMethods()} actually lists both
	 * halves of a covariant pair. Were a JDK to dedupe them to the most specific return, or spell one
	 * {@code default}, those rows would answer correctly without reaching the collapse at all, so the
	 * premise is asserted rather than assumed.
	 */
	@MethodSource("diamondHalvesProvider")
	@ParameterizedTest
	public void testDiamondListsEveryAbstractHalf(@Nonnull String fqcn, int halves) throws Exception {
		final var listed = new ArrayList<String>();
		for (var method : Class.forName(fqcn).getMethods()) {
			if ("m".equals(method.getName())) {
				assertTrue(Modifier.isAbstract(method.getModifiers()), method + " must still be abstract");
				listed.add(method.getGenericReturnType().getTypeName());
			}
		}
		assertEquals(halves, listed.size(), "getMethods() must still list every half the collapse ranks: " + listed);
	}

	@Test
	public void testEnumConstantTypeNameWithAnUnreadablePublicFieldType(@TempDir Path dir) throws Exception {
		final var probe = "InputLinkageProbePublicFieldTypeHolder";
		compileProbes(dir, "InputLinkageProbeMissing", probe);
		final var holder = MethodHandles.lookup().defineClass(
				rewriteUtf8(probeBytes(dir, probe), renaming(Map.of(probe, probe + "ForEnums")))
		);
		assertTrue(ReflectionUtil.isResolvableClass(holder.getName()), "ReflectionUtil must load the defined holder");
		assertThrows(LinkageError.class, holder::getFields);
		assertNull(ReflectionUtil.enumConstantTypeName(holder.getName(), "missing"));
	}

	@CsvSource(delimiter = '|', nullValues = "null", value = {
			"int | java.io.ByteArrayOutputStream | count | null",
			"int | java.awt.Point | y | null",
			"int | javax.swing.JLabel | CENTER | null",
			"int | com.etk2000.checkstyle.testhelpers.ClasspathFieldStability | packaged | com.etk2000.checkstyle.testhelpers",
			"int | com.etk2000.checkstyle.ReflectionUtilTest$NarrowProtectedField | wide | null",
			"null | com.etk2000.checkstyle.testhelpers.ClasspathFieldStability | packaged | com.etk2000.checkstyle",
			"null | com.etk2000.checkstyle.testhelpers.ClasspathFieldStability | hidden | com.etk2000.checkstyle.testhelpers",
			"null | com.etk2000.checkstyle.ReflectionUtilTest$InheritsFieldStability | packaged | com.etk2000.checkstyle.testhelpers",
			"null | java.lang.Integer | missing | null",
			"null | com.nonexistent.Gone | y | null"
	})
	@ParameterizedTest
	public void testExactInheritedFieldType(
			@Nullable String expected, @Nonnull String fqcn, @Nonnull String fieldName, @Nullable String fromPackage
	) {
		assertEquals(expected, ReflectionUtil.exactInheritedFieldType(fqcn, fieldName, null, fromPackage));
	}

	@Test
	public void testExactInheritedFieldTypeCapsAClassArrayKey(@TempDir Path dir) throws Exception {
		final var fitting =
				defineLongNamed(dir, "InputLongNameFieldForge", "E", ProvenTypes.MAX_KEY_LENGTH - "[]".length());
		final var overlong =
				defineLongNamed(dir, "InputLongNameFieldForge", "G", ProvenTypes.MAX_KEY_LENGTH - "[".length());
		assertEquals(
				fitting.getName() + "[]",
				ReflectionUtil.exactInheritedFieldType(fitting.getName(), "selves", null, null)
		);
		assertNull(ReflectionUtil.exactInheritedFieldType(overlong.getName(), "selves", null, null));
	}

	@Test
	public void testExactInheritedFieldTypeCapsADoublingKey() {
		final var string = List.of("java.lang.String");
		assertEquals(
				doubledKey("java.lang.String", 7),
				ReflectionUtil.exactInheritedFieldType(DoublingField7.class.getName(), "value", string, null)
		);
		assertNull(ReflectionUtil.exactInheritedFieldType(DoublingField8.class.getName(), "value", string, null));
		assertEquals(
				"java.lang.Object",
				ReflectionUtil.exactInheritedFieldType(DoublingField8.class.getName(), "value", null, null)
		);
	}

	@Test
	public void testExactInheritedFieldTypeCapsAGenericArrayKey() {
		final var fits = "a".repeat(ProvenTypes.MAX_KEY_LENGTH - "[]".length());
		assertEquals(
				fits + "[]",
				ReflectionUtil.exactInheritedFieldType(ArrayField.class.getName(), "values", List.of(fits), null)
		);
		assertNull(
				ReflectionUtil.exactInheritedFieldType(ArrayField.class.getName(), "values", List.of(fits + "a"), null)
		);
	}

	@Test
	public void testExactInheritedFieldTypeCapsALongClassName(@TempDir Path dir) throws Exception {
		final var fitting = defineLongNamed(dir, "InputLongNameFieldForge", "C", ProvenTypes.MAX_KEY_LENGTH);
		final var overlong = defineLongNamed(dir, "InputLongNameFieldForge", "D", ProvenTypes.MAX_KEY_LENGTH + 1);
		assertEquals(fitting.getName(), ReflectionUtil.exactInheritedFieldType(fitting.getName(), "self", null, null));
		assertNull(ReflectionUtil.exactInheritedFieldType(overlong.getName(), "self", null, null));
	}

	@Test
	public void testExactInheritedFieldTypeCapsAStaticFieldKey(@TempDir Path dir) throws Exception {
		final var written = "Ljava/util/Map<Ljava/lang/String;Ljava/lang/String;>;";
		final var fits = nestedMapType(ProvenTypes.MAX_KEY_LENGTH);
		final var over = nestedMapType(ProvenTypes.MAX_KEY_LENGTH + 1);
		final UnaryOperator<String> fittingRewrite = text -> written.equals(
				text
		) ? fits.signature() : renaming(Map.of("InputStaticMapFieldForge", "InputStaticMapFieldForgeK1")).apply(text);
		final UnaryOperator<String> overlongRewrite = text -> written.equals(
				text
		) ? over.signature() : renaming(Map.of("InputStaticMapFieldForge", "InputStaticMapFieldForgeK2")).apply(text);
		final var fitting = defineRewritten(dir, "InputStaticMapFieldForge", fittingRewrite);
		final var overlong = defineRewritten(dir, "InputStaticMapFieldForge", overlongRewrite);
		assertEquals(fits.key(), ReflectionUtil.exactInheritedFieldType(fitting.getName(), "values", null, null));
		assertNull(ReflectionUtil.exactInheritedFieldType(overlong.getName(), "values", null, null));
	}

	@Test
	public void testExactInheritedFieldTypeCapsATypeVariableKey() {
		final var fits = "a".repeat(ProvenTypes.MAX_KEY_LENGTH);
		assertEquals(
				fits,
				ReflectionUtil.exactInheritedFieldType(DoublingField0.class.getName(), "value", List.of(fits), null)
		);
		assertNull(
				ReflectionUtil.exactInheritedFieldType(
						DoublingField0.class.getName(), "value", List.of(fits + "a"), null
				)
		);
	}

	@Test
	public void testExactInheritedFieldTypeKeepsAFieldNoRawUseErases() {
		assertEquals(
				"java.util.List<java.lang.String>",
				ReflectionUtil.exactInheritedFieldType(GenericOverPlainListField.class.getName(), "plain", null, null)
		);
	}

	@Test
	public void testExactInheritedFieldTypeOfAnEnumConstant() {
		assertEquals(
				"java.lang.Thread$State",
				ReflectionUtil.exactInheritedFieldType("java.lang.Thread$State", "NEW", null, null)
		);
	}

	@Test
	public void testExactInheritedFieldTypeOfAWildcardField() {
		assertEquals(
				"java.util.List<*>",
				ReflectionUtil.exactInheritedFieldType(WildField.class.getName(), "values", null, null)
		);
	}

	/**
	 * Null type arguments read a generic class, or an inner class of one, as a raw type, whose
	 * instance fields, its supertypes' included, read as their erasure (JLS 4.8); an empty list reads
	 * the inner class through a parameterised enclosing instance.
	 */
	@Test
	public void testExactInheritedFieldTypeReadsARawUseAsItsErasure() {
		final var strings = "java.util.List<java.lang.String>";
		assertEquals(
				"java.util.List",
				ReflectionUtil.exactInheritedFieldType(ListFieldBox.class.getName(), "items", null, null)
		);
		assertEquals(
				strings,
				ReflectionUtil.exactInheritedFieldType(
						ListFieldBox.class.getName(), "items", List.of("java.lang.Integer"), null
				)
		);
		assertEquals(
				strings, ReflectionUtil.exactInheritedFieldType(ListFieldBox.class.getName(), "shared", null, null)
		);
		assertEquals(
				"java.util.List",
				ReflectionUtil.exactInheritedFieldType(RawListFieldChild.class.getName(), "items", null, null)
		);
		assertEquals(
				strings, ReflectionUtil.exactInheritedFieldType(RawListFieldChild.class.getName(), "shared", null, null)
		);
		assertEquals(
				strings,
				ReflectionUtil.exactInheritedFieldType(StringListFieldChild.class.getName(), "items", null, null)
		);
		assertEquals(
				"java.util.List",
				ReflectionUtil.exactInheritedFieldType(ListFieldBox.Inner.class.getName(), "names", null, null)
		);
		assertEquals(
				strings,
				ReflectionUtil.exactInheritedFieldType(ListFieldBox.Inner.class.getName(), "names", List.of(), null)
		);
	}

	@Test
	public void testExactInheritedFieldTypeWithAnOverDeepFieldSignature(@TempDir Path dir) throws Exception {
		final var written = "Ljava/util/Map<Ljava/lang/String;Ljava/lang/String;>;";
		final var forged = "Ljava/util/Map<" + "[".repeat(256) + "ILjava/lang/String;>;";
		final UnaryOperator<String> rewrite = text -> written.equals(
				text
		) ? forged : renaming(Map.of("InputStaticMapFieldForge", "InputStaticMapFieldForgeT3")).apply(text);
		final var holder = defineRewritten(dir, "InputStaticMapFieldForge", rewrite);
		assertThrows(IllegalArgumentException.class, holder.getField("values")::getGenericType);
		assertNull(ReflectionUtil.exactInheritedFieldType(holder.getName(), "values", null, null));
	}

	@CsvSource({
			"T1, Ljava/util/Map<Ljava/lang/String;>;, java.lang.reflect.MalformedParameterizedTypeException",
			"T2, Ljava/util/Map<Lnope/Gone;Ljava/lang/String;>;, java.lang.TypeNotPresentException"
	})
	@ParameterizedTest
	public void testExactInheritedFieldTypeWithAnUnreadableFieldSignature(
			@Nonnull String variant,
			@Nonnull String forged,
			@Nonnull Class<? extends Throwable> thrown,
			@Nonnull @TempDir Path dir
	) throws Exception {
		final var written = "Ljava/util/Map<Ljava/lang/String;Ljava/lang/String;>;";
		final UnaryOperator<String> rewrite = text -> written.equals(
				text
		) ? forged : renaming(Map.of("InputStaticMapFieldForge", "InputStaticMapFieldForge" + variant)).apply(text);
		final var holder = defineRewritten(dir, "InputStaticMapFieldForge", rewrite);
		assertThrows(thrown, holder.getField("values")::getGenericType);
		assertEquals(
				"java.util.Map",
				ReflectionUtil.fieldTypeName(holder.getName(), "values", null),
				"the holder's fields must still be read"
		);
		assertNull(ReflectionUtil.exactInheritedFieldType(holder.getName(), "values", null, null));
	}

	@Test
	public void testExactInheritedFieldTypeWithAnUnreadableFieldType(@TempDir Path dir) throws Exception {
		final var probe = "InputLinkageProbePublicFieldTypeHolder";
		compileProbes(dir, "InputLinkageProbeMissing", probe);
		final var holder = MethodHandles.lookup().defineClass(
				rewriteUtf8(probeBytes(dir, probe), renaming(Map.of(probe, probe + "ForInherited")))
		);
		assertThrows(LinkageError.class, holder::getDeclaredFields);
		assertNull(ReflectionUtil.exactInheritedFieldType(holder.getName(), "missing", null, null));
		assertNull(ReflectionUtil.fieldTypeName(holder.getName(), "missing", null));
		assertFalse(ReflectionUtil.isConstantField(holder.getName(), "missing", null));
		assertFalse(ReflectionUtil.isDroppableFieldRead(holder.getName(), "missing", null));
	}

	@Test
	public void testExactLookupsOnTheWayBackAnswerNothingRatherThanThrowing() {
		final var outcomes = new int[2];
		lookupOnTheWayBack(outcomes);
		assertEquals(
				"java.lang.String",
				ReflectionUtil.exactSam("java.util.Comparator", List.of("java.lang.String")).parameters().getFirst()
		);
		assertEquals(
				new ExactMethod(List.of(), "java.lang.String", false),
				ReflectionUtil.exactSam(ClasspathObjectStringDiamond.class.getName(), null)
		);
	}

	@Test
	public void testExactMethodsAndDeclaresMethodNamedWithUnreadableInheritedMembers(
			@TempDir Path dir
	) throws Exception {
		compileProbes(
				dir,
				"InputLinkageProbeMissing",
				"InputLinkageProbeUnreadableSamApi",
				"InputLinkageProbeUnreadableSubApi"
		);
		final var lookup = MethodHandles.lookup();
		final var rename = renaming(Map.of("InputLinkageProbeUnreadableSamApi", "InputLinkageProbeUnreadableBaseApi"));
		lookup.defineClass(rewriteUtf8(probeBytes(dir, "InputLinkageProbeUnreadableSamApi"), rename));
		final var sub = lookup.defineClass(rewriteUtf8(probeBytes(dir, "InputLinkageProbeUnreadableSubApi"), rename));
		assertTrue(
				ReflectionUtil.hasUnreadableMembers(sub.getName()), "getMethods() must fail on the inherited member"
		);
		assertEquals(
				0,
				sub.getDeclaredMethods().length,
				"getDeclaredMethods() must still read the subinterface, so only hasUnreadableMembers decides"
		);
		assertNull(ReflectionUtil.exactMethods(sub.getName(), "item", 0, null, false, true, null));
		assertNull(ReflectionUtil.declaresMethodNamed(sub.getName(), "item"));
	}

	@Test
	public void testExactMethodsCapsAClassArrayKey(@TempDir Path dir) throws Exception {
		final var fitting = defineLongNamed(dir, "InputLongNameForge", "A", ProvenTypes.MAX_KEY_LENGTH - "[]".length());
		final var overlong = defineLongNamed(dir, "InputLongNameForge", "B", ProvenTypes.MAX_KEY_LENGTH - "[".length());
		assertEquals(
				List.of(new ExactMethod(List.of(), fitting.getName() + "[]", false)),
				ReflectionUtil.exactMethods(fitting.getName(), "selves", 0, null, false, true, null)
		);
		assertNull(
				ReflectionUtil.exactMethods(overlong.getName(), "selves", 0, null, false, true, null),
				"the element name fits, only the array suffix overflows"
		);
	}

	@Test
	public void testExactMethodsCapsADoublingKey() {
		final var string = List.of("java.lang.String");
		assertEquals(
				List.of(new ExactMethod(List.of(), doubledKey("java.lang.String", 7), false)),
				ReflectionUtil.exactMethods(DoublingSam7.class.getName(), "get", 0, string, false, true, null)
		);
		assertNull(ReflectionUtil.exactMethods(DoublingSam8.class.getName(), "get", 0, string, false, true, null));
		assertEquals(
				List.of(new ExactMethod(List.of(), "java.lang.Object", false)),
				ReflectionUtil.exactMethods(DoublingSam8.class.getName(), "get", 0, null, false, true, null)
		);
	}

	@Test
	public void testExactMethodsCapsAGenericArrayKey() {
		final var fits = "a".repeat(ProvenTypes.MAX_KEY_LENGTH - "[]".length());
		assertEquals(
				List.of(new ExactMethod(List.of(), fits + "[]", false)),
				ReflectionUtil.exactMethods(ArrayReturnSam.class.getName(), "get", 0, List.of(fits), false, true, null)
		);
		assertNull(
				ReflectionUtil.exactMethods(ArrayReturnSam.class.getName(), "get", 0, List.of(fits + "a"), false, true, null)
		);
	}

	@Test
	public void testExactMethodsCapsALongClassName(@TempDir Path dir) throws Exception {
		final var fitting = defineLongNamed(dir, "InputLongNameForge", "F", ProvenTypes.MAX_KEY_LENGTH);
		final var overlong = defineLongNamed(dir, "InputLongNameForge", "O", ProvenTypes.MAX_KEY_LENGTH + 1);
		assertEquals(
				List.of(new ExactMethod(List.of(), fitting.getName(), false)),
				ReflectionUtil.exactMethods(fitting.getName(), "self", 0, null, false, true, null)
		);
		assertNull(ReflectionUtil.exactMethods(overlong.getName(), "self", 0, null, false, true, null));
	}

	@Test
	public void testExactMethodsCapsAParameterizedKey() {
		final var fits = "a".repeat(ProvenTypes.MAX_KEY_LENGTH - "java.util.List<>".length());
		assertEquals(
				List.of(new ExactMethod(List.of("java.util.List<" + fits + ">"), "void", false)),
				ReflectionUtil.exactMethods(ListParamSam.class.getName(), "accept", 1, List.of(fits), false, true, null)
		);
		assertNull(
				ReflectionUtil.exactMethods(ListParamSam.class.getName(), "accept", 1, List.of(fits + "a"), false, true, null)
		);
	}

	@Test
	public void testExactMethodsCapsATypeVariableKey() {
		final var fits = "a".repeat(ProvenTypes.MAX_KEY_LENGTH);
		assertEquals(
				List.of(new ExactMethod(List.of(), fits, false)),
				ReflectionUtil.exactMethods(DoublingSam0.class.getName(), "get", 0, List.of(fits), false, true, null)
		);
		assertNull(
				ReflectionUtil.exactMethods(DoublingSam0.class.getName(), "get", 0, List.of(fits + "a"), false, true, null)
		);
	}

	@Test
	public void testExactMethodsKeepsAMemberNoRawUseErases() {
		final var strings = "java.util.List<java.lang.String>";
		final var box = List.of(new ExactMethod(List.of(strings), strings, false));
		assertEquals(box, ReflectionUtil.exactMethods(RawStaticListChild.class.getName(), "m", 1, null, true, false, null));
		assertEquals(box, ReflectionUtil.exactMethods(RawStaticListChild.class.getName(), "m", 1, null, false, false, null));
		assertEquals(box, ReflectionUtil.exactMethods(StaticListBox.class.getName(), "m", 1, null, false, false, null));
		assertEquals(
				List.of(new ExactMethod(List.of(strings), "void", false)),
				ReflectionUtil.exactMethods(GenericOverStringListSink.class.getName(), "m", 1, null, false, true, null)
		);
		assertEquals(
				List.of(new ExactMethod(List.of(), strings, false)),
				ReflectionUtil.exactMethods(RawNestedGrandchild.class.getName(), "get", 0, null, false, true, null)
		);
	}

	@Test
	public void testExactMethodsKeepsWildcardKeys() {
		assertEquals(
				List.of(new ExactMethod(List.of("java.util.Collection<*>"), "boolean", false)),
				ReflectionUtil.exactMethods(
						"java.util.Collection", "addAll", 1, List.of("java.lang.String"), false, false, null
				)
		);
	}

	/** A package-private method stays a member only while each class down from its declarer sits in its package (JLS 8.4.8). */
	@CsvSource({
			"ClasspathChainBase, false, false, true",
			"ClasspathChainBase, true, false, true",
			"ClasspathChainDirectSub, false, false, true",
			"ClasspathChainDirectSub, false, true, true",
			"ClasspathChainDirectSub, true, false, true",
			"chain.ClasspathChainMiddle, false, false, false",
			"chain.ClasspathChainMiddle, true, false, false",
			"ClasspathChainSub, false, false, false",
			"ClasspathChainSub, false, true, false",
			"ClasspathChainSub, true, false, false"
	})
	@ParameterizedTest
	public void testExactMethodsPackagePrivatePastAnotherPackage(
			@Nonnull String simpleName, boolean statics, boolean inherited, boolean expected
	) {
		final var packageName = "com.etk2000.checkstyle.testhelpers";
		assertEquals(
				expected ? List.of(new ExactMethod(List.of("java.lang.String"), "int", false)) : List.of(),
				ReflectionUtil.exactMethods(
						packageName + '.' + simpleName,
						statics ? "measureStatic" : "measure",
						1,
						null,
						statics,
						inherited,
						packageName
				)
		);
	}

	/** Null type arguments read an inner class of a generic class as raw (JLS 4.8), an empty list through a parameterised enclosing instance. */
	@Test
	public void testExactMethodsReadARawInnerClassAsItsErasure() {
		assertEquals(
				List.of(new ExactMethod(List.of(), "java.util.List", false)),
				ReflectionUtil.exactMethods(GenericOuter.Inner.class.getName(), "get", 0, null, false, true, null)
		);
		assertEquals(
				List.of(new ExactMethod(List.of(), "java.util.List<java.lang.String>", false)),
				ReflectionUtil.exactMethods(GenericOuter.Inner.class.getName(), "get", 0, List.of(), false, true, null)
		);
	}

	@Test
	public void testExactMethodsReadARawReachedMemberAsItsErasure() {
		assertEquals(
				List.of(new ExactMethod(List.of("java.lang.Object"), "void", false)),
				ReflectionUtil.exactMethods(RawStringBoxMidChild.class.getName(), "m", 1, null, false, false, null)
		);
		assertEquals(
				List.of(new ExactMethod(List.of("java.util.List"), "void", false)),
				ReflectionUtil.exactMethods(RawStringListBoxChild.class.getName(), "m", 1, null, false, false, null)
		);
		assertEquals(
				List.of(new ExactMethod(List.of("java.util.List"), "java.util.List", false)),
				ReflectionUtil.exactMethods(RawStaticListChild.class.getName(), "i", 1, null, false, false, null)
		);
		assertEquals(
				List.of(new ExactMethod(List.of(), "java.util.List", false)),
				ReflectionUtil.exactMethods(RawInnerGrandchild.class.getName(), "get", 0, null, false, true, null)
		);
	}

	@MethodSource("staleMethodsProvider")
	@ParameterizedTest
	public void testExactMethodsReadTheSignature(
			@Nonnull String variant,
			@Nonnull String probe,
			@Nonnull Map<String, String> forges,
			int argCount,
			@Nullable List<String> typeArguments,
			boolean statics,
			@Nullable List<ExactMethod> expected,
			@Nonnull @TempDir Path dir
	) throws Exception {
		final var api = defineForged(dir, probe, variant, forges);
		assertEquals(
				expected, ReflectionUtil.exactMethods(api.getName(), "pick", argCount, typeArguments, statics, false, null)
		);
	}

	@Test
	public void testExactMethodsStaticsOnAGenericClassAreNotRaw() {
		final var unknown = ReflectionUtil.UNKNOWN_TYPE_KEY;
		assertEquals(
				List.of(new ExactMethod(List.of(unknown), "java.util.Optional<" + unknown + '>', false)),
				ReflectionUtil.exactMethods("java.util.Optional", "of", 1, null, true, false, null)
		);
	}

	@Test
	public void testExactMethodsUnknownClass() {
		assertNull(ReflectionUtil.exactMethods("com.nonexistent.FakeClass", "size", 0, null, false, true, null));
	}

	@MethodSource("exactSamProvider")
	@ParameterizedTest
	public void testExactSam(
			@Nonnull String fqcn,
			@Nullable List<String> typeArguments,
			@Nonnull List<String> parameters,
			@Nonnull String returnType,
			boolean varargs
	) {
		assertEquals(new ExactMethod(parameters, returnType, varargs), ReflectionUtil.exactSam(fqcn, typeArguments));
	}

	@Test
	public void testExactSamCapsAClassArrayKey(@TempDir Path dir) throws Exception {
		final var fitting =
				defineLongNamed(dir, "InputLongNameArraySamForge", "J", ProvenTypes.MAX_KEY_LENGTH - "[]".length());
		final var overlong =
				defineLongNamed(dir, "InputLongNameArraySamForge", "K", ProvenTypes.MAX_KEY_LENGTH - "[".length());
		assertEquals(
				new ExactMethod(List.of(), fitting.getName() + "[]", false),
				ReflectionUtil.exactSam(fitting.getName(), null)
		);
		assertNull(ReflectionUtil.exactSam(overlong.getName(), null));
		assertTrue(ReflectionUtil.isFunctionalInterface(overlong.getName()), "a lone candidate's key is never read");
	}

	@Test
	public void testExactSamCapsADoublingDiamondKey() {
		final var string = List.of("java.lang.String");
		assertEquals(
				new ExactMethod(List.of(), doubledKey("java.lang.String", 7), false),
				ReflectionUtil.exactSam(DoublingDiamond7.class.getName(), string)
		);
		assertNull(
				ReflectionUtil.exactSam(DoublingDiamond7.class.getName(), List.of("java.lang.Integer")),
				"one character more at depth 7 overflows only the typed pass"
		);
		assertNull(ReflectionUtil.exactSam(DoublingDiamond8.class.getName(), string));
	}

	@Test
	public void testExactSamCapsADoublingKey() {
		final var string = List.of("java.lang.String");
		assertEquals(
				new ExactMethod(List.of(), doubledKey("java.lang.String", 7), false),
				ReflectionUtil.exactSam(DoublingSam7.class.getName(), string)
		);
		assertNull(ReflectionUtil.exactSam(DoublingSam8.class.getName(), string));
		assertEquals(
				new ExactMethod(List.of(), doubledKey(ReflectionUtil.UNKNOWN_TYPE_KEY, 7), false),
				ReflectionUtil.exactSam(DoublingSam7.class.getName(), null)
		);
		assertNull(
				ReflectionUtil.exactSam(DoublingSam8.class.getName(), null),
				"a raw target reads unknown rather than erasing, so the walk still doubles"
		);
	}

	@Test
	public void testExactSamCapsADoublingWildcardKey() {
		final var maps = new ExactMethod(List.of("java.util.Map<*,*>"), "void", false);
		assertEquals(maps, ReflectionUtil.exactSam(WildDoublingDiamond7.class.getName(), null));
		assertTrue(ReflectionUtil.isFunctionalInterface(WildDoublingDiamond7.class.getName()));
		assertNull(ReflectionUtil.exactSam(WildDoublingDiamond8.class.getName(), null));
		assertFalse(ReflectionUtil.isFunctionalInterface(WildDoublingDiamond8.class.getName()));
		assertEquals(
				List.of(maps),
				ReflectionUtil.exactMethods(
						WildDoublingSam8.class.getName(), "m", 1, List.of("java.lang.String"), false, true, null
				)
		);
	}

	@Test
	public void testExactSamCapsAGenericArrayKey() {
		final var fits = "a".repeat(ProvenTypes.MAX_KEY_LENGTH - "[]".length());
		assertEquals(
				new ExactMethod(List.of(), fits + "[]", false),
				ReflectionUtil.exactSam(ArrayReturnSam.class.getName(), List.of(fits))
		);
		assertNull(ReflectionUtil.exactSam(ArrayReturnSam.class.getName(), List.of(fits + "a")));
	}

	@Test
	public void testExactSamCapsALongClassName(@TempDir Path dir) throws Exception {
		final var fitting = defineLongNamed(dir, "InputLongNameSamForge", "H", ProvenTypes.MAX_KEY_LENGTH);
		final var overlong = defineLongNamed(dir, "InputLongNameSamForge", "I", ProvenTypes.MAX_KEY_LENGTH + 1);
		assertEquals(
				new ExactMethod(List.of(), fitting.getName(), false), ReflectionUtil.exactSam(fitting.getName(), null)
		);
		assertNull(ReflectionUtil.exactSam(overlong.getName(), null));
		assertTrue(ReflectionUtil.isFunctionalInterface(overlong.getName()), "a lone candidate's key is never read");
	}

	@Test
	public void testExactSamCapsAMergedReturnKey(@TempDir Path dir) throws Exception {
		final var written = "()Ljava/util/Map<Ljava/lang/String;*>;";
		final var merged = "java.util.Map<,java.lang.String>".length();
		final var fits = nestedMapType(ProvenTypes.MAX_KEY_LENGTH - merged);
		final var oneOver = nestedMapType(ProvenTypes.MAX_KEY_LENGTH + 1 - merged);
		final var over = nestedMapType(ProvenTypes.MAX_KEY_LENGTH - "java.util.Map<,*>".length());
		final var fitting = defineForgedDiamond(
				dir,
				"K1",
				"InputForgeDiamond",
				"InputMapKeyForge",
				"InputMapValueForge",
				Map.of(written, "()Ljava/util/Map<" + fits.signature() + "*>;")
		);
		final var overlong = defineForgedDiamond(
				dir,
				"K2",
				"InputForgeDiamond",
				"InputMapKeyForge",
				"InputMapValueForge",
				Map.of(written, "()Ljava/util/Map<" + over.signature() + "*>;")
		);
		final var justOver = defineForgedDiamond(
				dir,
				"K3",
				"InputForgeDiamond",
				"InputMapKeyForge",
				"InputMapValueForge",
				Map.of(written, "()Ljava/util/Map<" + oneOver.signature() + "*>;")
		);
		assertEquals(
				new ExactMethod(List.of(), "java.util.Map<" + fits.key() + ",java.lang.String>", false),
				ReflectionUtil.exactSam(fitting.getName(), null)
		);
		assertTrue(ReflectionUtil.isFunctionalInterface(fitting.getName()));
		assertNull(
				ReflectionUtil.exactSam(overlong.getName(), null),
				"the key half sits exactly at the cap, only the merge outgrows it"
		);
		assertFalse(ReflectionUtil.isFunctionalInterface(overlong.getName()));
		assertNull(ReflectionUtil.exactSam(justOver.getName(), null));
		assertFalse(ReflectionUtil.isFunctionalInterface(justOver.getName()));
	}

	@Test
	public void testExactSamCapsAnArgumentListPartway() {
		final var fits = "a".repeat((ProvenTypes.MAX_KEY_LENGTH - "java.util.Map<,>".length()) / 2);
		assertEquals(
				new ExactMethod(List.of("java.util.Map<" + fits + "," + fits + ">"), "void", false),
				ReflectionUtil.exactSam(MapParamSam.class.getName(), List.of(fits))
		);
		assertNull(ReflectionUtil.exactSam(MapParamSam.class.getName(), List.of(fits + "a")));
		assertNull(
				ReflectionUtil.exactSam(
						MapParamSam.class.getName(), List.of("a".repeat(ProvenTypes.MAX_KEY_LENGTH / 2))
				),
				"the list alone outgrows the cap, which only stops the walk early: the whole key would be refused anyway"
		);
	}

	@Test
	public void testExactSamCapsAParameterizedKey() {
		final var fits = "a".repeat(ProvenTypes.MAX_KEY_LENGTH - "java.util.List<>".length());
		assertEquals(
				new ExactMethod(List.of("java.util.List<" + fits + ">"), "void", false),
				ReflectionUtil.exactSam(ListParamSam.class.getName(), List.of(fits))
		);
		assertNull(ReflectionUtil.exactSam(ListParamSam.class.getName(), List.of(fits + "a")));
	}

	@Test
	public void testExactSamCapsATypeVariableKey() {
		final var fits = "a".repeat(ProvenTypes.MAX_KEY_LENGTH);
		assertEquals(
				new ExactMethod(List.of(), fits, false),
				ReflectionUtil.exactSam(DoublingSam0.class.getName(), List.of(fits))
		);
		assertNull(ReflectionUtil.exactSam(DoublingSam0.class.getName(), List.of(fits + "a")));
	}

	/** Only a forged class Signature binds a type variable straight to a wildcard. */
	@Test
	public void testExactSamCapsAWildcardBinding(@TempDir Path dir) throws Exception {
		final var template = "InputForgeTwoWildArgDiamond";
		final var half = "InputStaleSamSignatureApi";
		final Map<String, String> none = Map.of();
		final var written =
				"Ljava/lang/Object;Lcom/etk2000/checkstyle/InputForgeTwoWildArgHalf<Ljava/util/List<+Ljava/lang/Number;>;>;Lcom/etk2000/checkstyle/InputForgeGenericOther<Ljava/util/List<-Ljava/lang/Integer;>;>;";
		final Function<NestedMapType, Map<String, String>> bindingBoth = bound -> Map.of(
				written,
				"Ljava/lang/Object;Lcom/etk2000/checkstyle/InputForgeTwoWildArgHalf<+" + bound.signature()
						+ ">;Lcom/etk2000/checkstyle/InputForgeGenericOther<+" + bound.signature() + ">;"
		);
		final var wrapping = "/+".length();
		final var fitting = defineForgedDiamond(
				dir,
				"WB1",
				template,
				half,
				half,
				none,
				none,
				bindingBoth.apply(nestedMapType(ProvenTypes.MAX_KEY_LENGTH - wrapping))
		);
		final var overlong = defineForgedDiamond(
				dir,
				"WB2",
				template,
				half,
				half,
				none,
				none,
				bindingBoth.apply(nestedMapType(ProvenTypes.MAX_KEY_LENGTH + 1 - wrapping))
		);
		assertEquals(
				new ExactMethod(List.of(ReflectionUtil.UNKNOWN_TYPE_KEY), "java.lang.String", false),
				ReflectionUtil.exactSam(fitting.getName(), null)
		);
		assertTrue(ReflectionUtil.isFunctionalInterface(fitting.getName()));
		assertNull(
				ReflectionUtil.exactSam(overlong.getName(), null),
				"the bound fits, only the wildcard around it outgrows the cap"
		);
		assertFalse(ReflectionUtil.isFunctionalInterface(overlong.getName()));
	}

	@Test
	public void testExactSamCapsAWildcardBoundArrayKey(@TempDir Path dir) throws Exception {
		final var template = "InputWildListArrayPickForge";
		final var written = "([Ljava/util/List<+Ljava/lang/Number;>;)Ljava/lang/String;";
		final var wrapping = "java.util.List</+>[]".length();
		final var fits = Map.of(
				written,
				"([Ljava/util/List<+" + nestedMapType(ProvenTypes.MAX_KEY_LENGTH - wrapping).signature()
						+ ">;)Ljava/lang/String;"
		);
		final var over = Map.of(
				written,
				"([Ljava/util/List<+" + nestedMapType(ProvenTypes.MAX_KEY_LENGTH + 1 - wrapping).signature()
						+ ">;)Ljava/lang/String;"
		);
		final var fitting = defineForgedDiamond(dir, "WK1", "InputForgeDiamond", template, template, fits, fits);
		final var overlong = defineForgedDiamond(dir, "WK2", "InputForgeDiamond", template, template, over, over);
		assertEquals(
				new ExactMethod(List.of("java.util.List<*>[]"), "java.lang.String", false),
				ReflectionUtil.exactSam(fitting.getName(), null)
		);
		assertTrue(ReflectionUtil.isFunctionalInterface(fitting.getName()));
		assertNull(
				ReflectionUtil.exactSam(overlong.getName(), null),
				"the element key fits, only the array suffix outgrows the cap"
		);
		assertFalse(ReflectionUtil.isFunctionalInterface(overlong.getName()));
	}

	@Test
	public void testExactSamCapsAWildcardBoundListKey(@TempDir Path dir) throws Exception {
		final var template = "InputWildListPickForge";
		final var wrapping = "java.util.List</+>".length();
		final var fits = wildListForge("+" + nestedMapType(ProvenTypes.MAX_KEY_LENGTH - wrapping).signature());
		final var over = wildListForge("+" + nestedMapType(ProvenTypes.MAX_KEY_LENGTH + 1 - wrapping).signature());
		final var fitting = defineForgedDiamond(dir, "WK3", "InputForgeDiamond", template, template, fits, fits);
		final var overlong = defineForgedDiamond(dir, "WK4", "InputForgeDiamond", template, template, over, over);
		assertEquals(
				new ExactMethod(List.of("java.util.List<*>"), "java.lang.String", false),
				ReflectionUtil.exactSam(fitting.getName(), null)
		);
		assertTrue(ReflectionUtil.isFunctionalInterface(fitting.getName()));
		assertNull(
				ReflectionUtil.exactSam(overlong.getName(), null),
				"the argument list fits, only the raw type outgrows the cap"
		);
		assertFalse(ReflectionUtil.isFunctionalInterface(overlong.getName()));
	}

	/** {@code Class.getMethods()} promises no order, so each pair spells one shape's supertypes both ways. */
	@CsvSource({
			"com.etk2000.checkstyle.testhelpers.ClasspathBoxNumberDiamond,com.etk2000.checkstyle.testhelpers.ClasspathNumberBoxDiamond",
			"com.etk2000.checkstyle.testhelpers.ClasspathSiblingBranchDiamond,com.etk2000.checkstyle.testhelpers.ClasspathSiblingBranchNarrowFirstDiamond",
			"com.etk2000.checkstyle.testhelpers.ClasspathVarargsArrayDiamond,com.etk2000.checkstyle.testhelpers.ClasspathArrayArrayDiamond",
			"com.etk2000.checkstyle.testhelpers.ClasspathMethodGenericDiamond,com.etk2000.checkstyle.ReflectionUtilTest$MethodGenericReversedDiamond",
			"com.etk2000.checkstyle.testhelpers.ClasspathSharedBoxDiamond,com.etk2000.checkstyle.ReflectionUtilTest$SharedBoxReversedDiamond",
			"com.etk2000.checkstyle.testhelpers.ClasspathSharedVarargsBoxDiamond,com.etk2000.checkstyle.ReflectionUtilTest$SharedVarargsBoxReversedDiamond",
			"com.etk2000.checkstyle.ReflectionUtilTest$RawVarargsFirstDiamond,com.etk2000.checkstyle.ReflectionUtilTest$RawVarargsLastDiamond",
			"com.etk2000.checkstyle.ReflectionUtilTest$StringVarargsFirstDiamond,com.etk2000.checkstyle.ReflectionUtilTest$StringVarargsLastDiamond",
			"com.etk2000.checkstyle.testhelpers.ClasspathListArrayDiamond,com.etk2000.checkstyle.ReflectionUtilTest$ListArrayReversedDiamond",
			"com.etk2000.checkstyle.testhelpers.ClasspathRawListArrayDiamond,com.etk2000.checkstyle.ReflectionUtilTest$RawListArrayReversedDiamond",
			"com.etk2000.checkstyle.testhelpers.ClasspathWildcardListDiamond,com.etk2000.checkstyle.ReflectionUtilTest$WildcardListReversedDiamond",
			"com.etk2000.checkstyle.testhelpers.ClasspathBoundedSinksDiamond,com.etk2000.checkstyle.ReflectionUtilTest$BoundedSinksReversedDiamond",
			"com.etk2000.checkstyle.testhelpers.ClasspathUseSiteSubstitutedDiamond,com.etk2000.checkstyle.ReflectionUtilTest$UseSiteSubstitutedReversedDiamond",
			"com.etk2000.checkstyle.ReflectionUtilTest$BoxObjectDiamond,com.etk2000.checkstyle.ReflectionUtilTest$BoxObjectReversedDiamond",
			"com.etk2000.checkstyle.ReflectionUtilTest$StringBoundBoxDiamond,com.etk2000.checkstyle.ReflectionUtilTest$StringBoundBoxReversedDiamond",
			"com.etk2000.checkstyle.ReflectionUtilTest$BoundedBoxNumberDiamond,com.etk2000.checkstyle.ReflectionUtilTest$BoundedBoxNumberReversedDiamond",
			"com.etk2000.checkstyle.ReflectionUtilTest$NumberBoxNumberDiamond,com.etk2000.checkstyle.ReflectionUtilTest$NumberBoxNumberReversedDiamond",
			"com.etk2000.checkstyle.ReflectionUtilTest$NumberBoxIntegerDiamond,com.etk2000.checkstyle.ReflectionUtilTest$NumberBoxIntegerReversedDiamond",
			"com.etk2000.checkstyle.ReflectionUtilTest$NumberBoxObjectDiamond,com.etk2000.checkstyle.ReflectionUtilTest$NumberBoxObjectReversedDiamond",
			"com.etk2000.checkstyle.ReflectionUtilTest$StringBoxSplitDiamond,com.etk2000.checkstyle.ReflectionUtilTest$StringBoxSplitReversedDiamond",
			"com.etk2000.checkstyle.ReflectionUtilTest$NumberArrayBoxDiamond,com.etk2000.checkstyle.ReflectionUtilTest$NumberArrayBoxReversedDiamond",
			"com.etk2000.checkstyle.ReflectionUtilTest$IntersectionSplitDiamond,com.etk2000.checkstyle.ReflectionUtilTest$IntersectionSplitReversedDiamond",
			"com.etk2000.checkstyle.ReflectionUtilTest$StringListBoxObjectDiamond,com.etk2000.checkstyle.ReflectionUtilTest$StringListBoxObjectReversedDiamond",
			"com.etk2000.checkstyle.ReflectionUtilTest$NumberChainBoxDiamond,com.etk2000.checkstyle.ReflectionUtilTest$NumberChainBoxReversedDiamond",
			"com.etk2000.checkstyle.ReflectionUtilTest$MixedBoundTripleDiamond,com.etk2000.checkstyle.ReflectionUtilTest$MixedBoundTripleReversedDiamond",
			"com.etk2000.checkstyle.ReflectionUtilTest$ListOfBoxDiamond,com.etk2000.checkstyle.ReflectionUtilTest$ListOfBoxReversedDiamond",
			"com.etk2000.checkstyle.ReflectionUtilTest$ListBoundBoxDiamond,com.etk2000.checkstyle.ReflectionUtilTest$ListBoundBoxReversedDiamond",
			"com.etk2000.checkstyle.ReflectionUtilTest$BoxArrayObjectArrayDiamond,com.etk2000.checkstyle.ReflectionUtilTest$BoxArrayObjectArrayReversedDiamond",
			"com.etk2000.checkstyle.ReflectionUtilTest$BoundedBoxArrayNumberDiamond,com.etk2000.checkstyle.ReflectionUtilTest$BoundedBoxArrayNumberReversedDiamond",
			"com.etk2000.checkstyle.ReflectionUtilTest$IntersectionComparableDiamond,com.etk2000.checkstyle.ReflectionUtilTest$IntersectionComparableReversedDiamond",
			"com.etk2000.checkstyle.ReflectionUtilTest$IntersectionSerializableDiamond,com.etk2000.checkstyle.ReflectionUtilTest$IntersectionSerializableReversedDiamond",
			"com.etk2000.checkstyle.ReflectionUtilTest$InnerChildDiamond,com.etk2000.checkstyle.ReflectionUtilTest$InnerChildReversedDiamond",
			"com.etk2000.checkstyle.ReflectionUtilTest$RawInnerDiamond,com.etk2000.checkstyle.ReflectionUtilTest$RawInnerReversedDiamond"
	})
	@ParameterizedTest
	public void testExactSamOnADiamondIsOrderIndependent(@Nonnull String first, @Nonnull String second) {
		assertEquals(ReflectionUtil.exactSam(first, null), ReflectionUtil.exactSam(second, null));
		assertEquals(ReflectionUtil.isFunctionalInterface(first), ReflectionUtil.isFunctionalInterface(second));
	}

	@MethodSource("subsignatureDiamondProvider")
	@ParameterizedTest
	public void testExactSamOnASubsignatureDiamond(
			@Nonnull Class<?> diamond,
			@Nullable List<String> typeArguments,
			@Nullable ExactMethod expected
	) {
		assertEquals(
				diamond.getInterfaces().length,
				abstractMethodsNamed(diamond, "m"),
				"getMethods() must still list every half the fold ranks"
		);
		assertEquals(expected, ReflectionUtil.exactSam(diamond.getName(), typeArguments));
		assertEquals(
				ReflectionUtil.exactSam(diamond.getName(), null) != null,
				ReflectionUtil.isFunctionalInterface(diamond.getName())
		);
	}

	/** The probe the malformed-signature tests forge reads as a SAM unforged, so their refusals come from the forge. */
	@Test
	public void testExactSamOnTheUnforgedMalformedSignatureProbe(@TempDir Path dir) throws Exception {
		final var probe = "InputMalformedSamSignatureApi";
		final var api = defineRewritten(dir, probe, renaming(Map.of(probe, probe + "Unforged")));
		final var sam = new ExactMethod(List.of("java.util.List<java.lang.String>"), "java.lang.String", false);
		assertTrue(ReflectionUtil.isFunctionalInterface(api.getName()));
		assertEquals(sam, ReflectionUtil.exactSam(api.getName(), null));
		assertEquals(List.of(sam), ReflectionUtil.exactMethods(api.getName(), "pick", 1, null, false, true, null));
	}

	/**
	 * A half returning its own {@code T}, reached through a diamond that leaves it unbound, ranked by
	 * the bound its Signature erases to, as javac reads it: forged from {@code Number} to
	 * {@code Integer}, it reads {@code Integer}.
	 */
	@CsvSource({
			"UB1, false, java.lang.Number",
			"UB2, true, java.lang.Integer"
	})
	@ParameterizedTest
	public void testExactSamRanksAnUnknownReturnByItsSignatureBound(
			@Nonnull String variant,
			boolean forgeInteger,
			@Nonnull String expected,
			@Nonnull @TempDir Path dir
	) throws Exception {
		final var forges = forgeInteger
				? Map.of("<T:Ljava/lang/Number;>Ljava/lang/Object;", "<T:Ljava/lang/Integer;>Ljava/lang/Object;")
				: Map.<String, String>of();
		final var diamond = defineForgedDiamond(
				dir, variant, "InputForgeVarDiamond", "InputNumberBoxForge", "InputObjectForge", forges
		);
		assertEquals(new ExactMethod(List.of(), expected, false), ReflectionUtil.exactSam(diamond.getName(), null));
		assertTrue(ReflectionUtil.isFunctionalInterface(diamond.getName()));
	}

	@MethodSource("unknownReturnBoundProvider")
	@ParameterizedTest
	public void testExactSamRanksAnUnknownReturnByTheInterfaceBounds(
			@Nonnull String variant,
			@Nonnull String typeParameters,
			@Nonnull String halfArgument,
			@Nonnull String otherReturn,
			@Nullable List<String> typeArguments,
			@Nullable String expected,
			@Nonnull @TempDir Path dir
	) throws Exception {
		final var answer = expected == null ? null : new ExactMethod(List.of(), expected, false);
		final var half = "Lcom/etk2000/checkstyle/InputForgeVar%sHalf<TT;>;";
		final var other = "Lcom/etk2000/checkstyle/InputForgeOther;";
		final var orders = Map.of(
				"InputForgeVarDiamond",
				half.formatted("") + other,
				"InputForgeVarOtherFirstDiamond",
				other + half.formatted("OtherFirst")
		);
		for (var order : orders.entrySet()) {
			final var written = "<T:Ljava/lang/Object;>Ljava/lang/Object;" + order.getValue();
			final var forged = typeParameters
					+ written.substring(written.indexOf('>') + 1).replace("<TT;>", '<' + halfArgument + '>');
			final var diamond = defineForgedDiamond(
					dir,
					variant + order.getKey(),
					order.getKey(),
					"InputNumberBoxForge",
					"InputObjectForge",
					Map.of(),
					Map.of("()Ljava/lang/Object;", "()" + otherReturn),
					Map.of(written, forged)
			);
			assertEquals(answer, ReflectionUtil.exactSam(diamond.getName(), typeArguments));
			final var raw = typeArguments == null ? answer : null;
			assertEquals(raw, ReflectionUtil.exactSam(diamond.getName(), null));
			assertEquals(raw != null, ReflectionUtil.isFunctionalInterface(diamond.getName()));
		}
	}

	@MethodSource("unloadableBoundProvider")
	@ParameterizedTest
	public void testExactSamRanksAnUnloadableReturnByItsBound(
			@Nonnull Class<?> forward,
			@Nonnull Class<?> reversed,
			@Nonnull List<String> typeArguments,
			@Nullable String expected
	) {
		final var answer = expected == null ? null : new ExactMethod(List.of(), expected, false);
		assertEquals(answer, ReflectionUtil.exactSam(forward.getName(), typeArguments));
		assertEquals(answer, ReflectionUtil.exactSam(reversed.getName(), typeArguments));
	}

	@MethodSource(
			{"erasureEdgePairProvider", "mergedArgumentPairProvider", "returnKeyPairProvider", "unloadableReturnKeyPairProvider"}
	)
	@ParameterizedTest
	public void testExactSamRanksAReturnKeyPair(
			@Nonnull String first, @Nonnull String second, @Nullable String expected
	) {
		final var answer = expected == null ? null : new ExactMethod(List.of(), expected, false);
		assertEquals(answer, ReflectionUtil.exactSam(ChainBoxDiamond.class.getName(), List.of(first, second)));
		assertEquals(answer, ReflectionUtil.exactSam(ChainBoxDiamond.class.getName(), List.of(second, first)));
	}

	@MethodSource("threeReturnKeyProvider")
	@ParameterizedTest
	public void testExactSamRanksThreeReturnKeys(@Nonnull List<String> typeArguments, @Nullable String expected) {
		final var answer = expected == null ? null : new ExactMethod(List.of(), expected, false);
		assertEquals(answer, ReflectionUtil.exactSam(ChainTripleBoxDiamond.class.getName(), typeArguments));
		assertEquals(answer, ReflectionUtil.exactSam(ChainTripleBoxDiamond.class.getName(), typeArguments.reversed()));
	}

	@Test
	public void testExactSamReadsAnUnreadableWildcardBoundOnASingleCandidate(@TempDir Path dir) throws Exception {
		final var api = defineForged(dir, "InputWildListPickForge", "WU92", wildListForge("+Lnope/Gone;"));
		final var parameter = (ParameterizedType) api.getMethods()[0].getGenericParameterTypes()[0];
		assertThrows(
				TypeNotPresentException.class, ((WildcardType) parameter.getActualTypeArguments()[0])::getUpperBounds
		);
		assertEquals(
				new ExactMethod(List.of("java.util.List<*>"), "java.lang.String", false),
				ReflectionUtil.exactSam(api.getName(), null)
		);
	}

	@MethodSource("staleSignatureProvider")
	@ParameterizedTest
	public void testExactSamReadsTheSignature(
			@Nonnull String variant,
			@Nonnull String probe,
			@Nonnull Map<String, String> forges,
			int descriptorArity,
			@Nullable List<String> typeArguments,
			@Nullable ExactMethod expected,
			boolean functional,
			@Nonnull @TempDir Path dir
	) throws Exception {
		final var api = defineForged(dir, probe, variant, forges);
		assertEquals(descriptorArity, api.getDeclaredMethods()[0].getParameterCount());
		assertEquals(functional, ReflectionUtil.isFunctionalInterface(api.getName()));
		assertEquals(expected, ReflectionUtil.exactSam(api.getName(), typeArguments));
	}

	@ParameterizedTest
	@ValueSource(strings = {
			"",
			"com.etk2000.checkstyle.ReflectionUtilTest$EqualsObjectOnly",
			"com.etk2000.checkstyle.ReflectionUtilTest$HashCodeObjectOnly",
			"com.etk2000.checkstyle.ReflectionUtilTest$InheritedVarargs",
			"com.etk2000.checkstyle.ReflectionUtilTest$SealedSam",
			"com.etk2000.checkstyle.ReflectionUtilTest$TwoNamedSam",
			"com.etk2000.checkstyle.testhelpers.ClasspathMethodGenericDiamond",
			"com.etk2000.checkstyle.testhelpers.ClasspathSealedDiamond",
			"com.nonexistent.Fake",
			"int",
			"java.lang.Override",
			"java.lang.Runnable[]",
			"java.lang.String",
			"java.util.List"
	})
	public void testExactSamRefused(@Nonnull String fqcn) {
		assertNull(ReflectionUtil.exactSam(fqcn, null));
	}

	@MethodSource("refusedWithTypeArgumentsProvider")
	@ParameterizedTest
	public void testExactSamRefusedWithTypeArguments(@Nonnull String fqcn, @Nonnull List<String> typeArguments) {
		assertNull(ReflectionUtil.exactSam(fqcn, typeArguments));
	}

	@MethodSource("refusedDiamondProvider")
	@ParameterizedTest
	public void testExactSamRefusesADiamond(@Nonnull String fqcn) {
		assertNull(ReflectionUtil.exactSam(fqcn, null));
	}

	/**
	 * Two halves returning {@code T} and {@code U} beside {@code Object m()}: with {@code T extends U}
	 * the {@code T} half is substitutable for both others, as javac reads it. With the bound forged
	 * away, or the first half forged to return {@code U[]}, neither is, a shape javac refuses to
	 * declare.
	 */
	@CsvSource(value = {
			"Unforged, <T:TU;U:Ljava/lang/Object;>, TT;, java.lang.Object",
			"Unrelated, <T:Ljava/lang/Object;U:Ljava/lang/Object;>, TT;, NULL",
			"ArrayOfTheOther, <T:TU;U:Ljava/lang/Object;>, [TU;, NULL"
	}, nullValues = "NULL")
	@ParameterizedTest
	public void testExactSamRefusesTwoUnrelatedUnknownReturns(
			@Nonnull String variant,
			@Nonnull String typeParameters,
			@Nonnull String boxArgument,
			@Nullable String expected,
			@Nonnull @TempDir Path dir
	) throws Exception {
		final var box = "Ljava/lang/Object;Lcom/etk2000/checkstyle/testhelpers/ClasspathBoxSam<%s>;";
		final var rest =
				"Lcom/etk2000/checkstyle/testhelpers/ClasspathSecondBoxSam<TU;>;Lcom/etk2000/checkstyle/testhelpers/ClasspathObjectSam;";
		final var written = "<T:TU;U:Ljava/lang/Object;>" + box.formatted("TT;") + rest;
		final var api = defineForged(
				dir,
				"InputChainBoxObjectApi",
				variant,
				Map.of(written, typeParameters + box.formatted(boxArgument) + rest)
		);
		assertEquals(
				expected == null ? null : new ExactMethod(List.of(), expected, false),
				ReflectionUtil.exactSam(api.getName(), null)
		);
		assertEquals(expected != null, ReflectionUtil.isFunctionalInterface(api.getName()));
	}

	/** Followed, the self-listing would recurse until the stack overflowed and answer null. */
	@Test
	public void testExactSamSkipsASignatureListingItsOwnClass(@TempDir Path dir) throws Exception {
		final var probe = "InputSelfListingApi";
		final var box = "Lcom/etk2000/checkstyle/testhelpers/ClasspathBoxSam<Ljava/lang/String;>;";
		final var api = defineForged(
				dir,
				probe,
				"S1",
				Map.of("Ljava/lang/Object;" + box, "Ljava/lang/Object;Lcom/etk2000/checkstyle/" + probe + ';' + box)
		);
		assertEquals(2, api.getGenericInterfaces().length);
		assertEquals(
				new ExactMethod(List.of(), "java.lang.String", false), ReflectionUtil.exactSam(api.getName(), null)
		);
	}

	@Test
	public void testExactSamWithAbsentReturnType(@TempDir Path dir) throws Exception {
		final var compiled = ToolProvider.getSystemJavaCompiler().run(
				null,
				null,
				null,
				"-d",
				dir.toString(),
				LINKAGE_PROBE_SOURCES.resolve("InputLinkageProbeMissing.java").toString(),
				LINKAGE_PROBE_SOURCES.resolve("InputLinkageProbeFunctionalApi.java").toString()
		);
		assertEquals(0, compiled);

		final var api = MethodHandles.lookup().defineClass(
				Files.readAllBytes(dir.resolve("com/etk2000/checkstyle/InputLinkageProbeFunctionalApi.class"))
		);
		assertTrue(ReflectionUtil.isFunctionalInterface(api.getName()), "getMethods() must still read the probe");
		assertNull(ReflectionUtil.exactSam(api.getName(), null));
	}

	/**
	 * A single abstract method whose signature parses but names an unusable type. Only its
	 * parameter list is unreadable, so {@code isFunctionalInterface} still answers true.
	 */
	@MethodSource("unreadableSamSignatureProvider")
	@ParameterizedTest
	public void testExactSamWithAnUnreadableSamSignature(
			@Nonnull String variant,
			@Nonnull String forged,
			@Nonnull Class<? extends Throwable> thrown,
			@Nonnull @TempDir Path dir
	) throws Exception {
		final var probe = "InputMalformedSamSignatureApi";
		compileProbes(dir, probe);
		final var text = new String(probeBytes(dir, probe), StandardCharsets.ISO_8859_1);
		final var written = utf8Constant(SAM_LIST_PARAMETER_SIGNATURE);
		assertTrue(text.contains(written), "javac no longer writes the signature this rewrites");

		final var api = MethodHandles.lookup().defineClass(rewriteUtf8(
				text.replace(written, utf8Constant(forged)).getBytes(StandardCharsets.ISO_8859_1),
				renaming(Map.of(probe, probe + variant))
		));
		assertThrows(thrown, api.getMethods()[0]::getGenericParameterTypes);
		assertFalse(ReflectionUtil.isFunctionalInterface(api.getName()));
		assertNull(ReflectionUtil.exactSam(api.getName(), null));
		assertNull(ReflectionUtil.exactMethods(api.getName(), "pick", 1, null, false, true, null));
	}

	@Test
	public void testExactSamWithUnreadableMembers(@TempDir Path dir) throws Exception {
		final var compiled = ToolProvider.getSystemJavaCompiler().run(
				null,
				null,
				null,
				"-d",
				dir.toString(),
				LINKAGE_PROBE_SOURCES.resolve("InputLinkageProbeMissing.java").toString(),
				LINKAGE_PROBE_SOURCES.resolve("InputLinkageProbeUnreadableSamApi.java").toString()
		);
		assertEquals(0, compiled);

		final var api = MethodHandles.lookup().defineClass(
				Files.readAllBytes(dir.resolve("com/etk2000/checkstyle/InputLinkageProbeUnreadableSamApi.class"))
		);
		assertTrue(ReflectionUtil.hasUnreadableMembers(api.getName()), "getMethods() must fail on the probe");
		assertFalse(ReflectionUtil.isFunctionalInterface(api.getName()));
		assertNull(ReflectionUtil.exactSam(api.getName(), null));
	}

	@CsvSource(delimiter = '|', nullValues = "null", value = {
			"java.io.PrintStream | java.lang.System | out | null",
			"int | java.lang.Integer | MAX_VALUE | null",
			"int | javax.swing.JLabel | CENTER | null",
			"com.etk2000.checkstyle.testhelpers.ClasspathSinkHolder$ArrayListSink | com.etk2000.checkstyle.testhelpers.ClasspathSinkHolderChild | SINK | com.etk2000.checkstyle.testhelpers",
			"com.etk2000.checkstyle.testhelpers.ClasspathSinkHolder$ListSink | com.etk2000.checkstyle.testhelpers.ClasspathSinkHolderChild | GUARDED_SINK | com.etk2000.checkstyle",
			"null | com.etk2000.checkstyle.testhelpers.ClasspathSinkHolderChild | SINK | com.etk2000.checkstyle",
			"null | java.lang.Integer | value | null",
			"null | java.lang.System | notAField | null",
			"null | does.not.Exist | out | null"
	})
	@ParameterizedTest
	public void testFieldTypeName(
			@Nullable String expected, @Nonnull String fqcn, @Nonnull String fieldName, @Nullable String fromPackage
	) {
		assertEquals(expected, ReflectionUtil.fieldTypeName(fqcn, fieldName, fromPackage));
	}

	@Test
	public void testFindCharsetParameterConstructorOwnerIsItsClass() {
		assertEquals(
				new CharsetParameter(1, "java.util.Scanner"),
				ReflectionUtil.findCharsetParameter("java.util.Scanner", "new", 2)
		);
	}

	@Test
	public void testFindCharsetParameterConstructors() {
		assertEquals(1, ReflectionUtil.findCharsetParameter("java.lang.String", "new", 2).index());
		assertEquals(3, ReflectionUtil.findCharsetParameter("java.lang.String", "new", 4).index());
		assertEquals(1, ReflectionUtil.findCharsetParameter("java.io.InputStreamReader", "new", 2).index());
		assertEquals(1, ReflectionUtil.findCharsetParameter("java.io.OutputStreamWriter", "new", 2).index());
		assertEquals(1, ReflectionUtil.findCharsetParameter("java.io.PrintStream", "new", 2).index());
		assertEquals(2, ReflectionUtil.findCharsetParameter("java.io.PrintStream", "new", 3).index());
		assertEquals(1, ReflectionUtil.findCharsetParameter("java.io.PrintWriter", "new", 2).index());
		assertEquals(1, ReflectionUtil.findCharsetParameter("java.util.Scanner", "new", 2).index());
	}

	@Test
	public void testFindCharsetParameterInheritedOverloadOwnerIsTheDeclaringSuperclass() {
		assertEquals(
				new CharsetParameter(2, "java.util.Properties"),
				ReflectionUtil.findCharsetParameter("java.security.Provider", "storeToXML", 3)
		);
	}

	@Test
	public void testFindCharsetParameterMethods() {
		assertEquals(0, ReflectionUtil.findCharsetParameter("java.lang.String", "getBytes", 1).index());
		assertEquals(1, ReflectionUtil.findCharsetParameter("java.net.URLEncoder", "encode", 2).index());
		assertEquals(1, ReflectionUtil.findCharsetParameter("java.net.URLDecoder", "decode", 2).index());
		assertEquals(0, ReflectionUtil.findCharsetParameter("java.io.ByteArrayOutputStream", "toString", 1).index());
	}

	@Test
	public void testFindCharsetParameterNoCharsetOverload() {
		assertNull(ReflectionUtil.findCharsetParameter("java.nio.charset.Charset", "forName", 1));
		assertNull(ReflectionUtil.findCharsetParameter("java.lang.String", "valueOf", 1));
	}

	@Test
	public void testFindCharsetParameterNoConstructorWithThatCount() {
		assertNull(ReflectionUtil.findCharsetParameter("java.io.PrintWriter", "new", 3));
	}

	@Test
	public void testFindCharsetParameterUnknownClass() {
		assertNull(ReflectionUtil.findCharsetParameter("com.nonexistent.FakeClass", "method", 1));
	}

	@Test
	public void testFindCharsetParameterWrongArgCount() {
		assertNull(ReflectionUtil.findCharsetParameter("java.lang.String", "getBytes", 3));
		assertNull(ReflectionUtil.findCharsetParameter("java.lang.String", "new", 5));
	}

	@MethodSource("findCollectionInterfaceConcreteTypes")
	@ParameterizedTest
	public void testFindCollectionInterfaceConcrete(@Nonnull String fqcn, @Nonnull String expected) {
		assertEquals(expected, ReflectionUtil.findCollectionInterface(fqcn));
	}

	@ParameterizedTest
	@ValueSource(strings = {
			"com.nonexistent.FakeClass",
			"java.lang.Integer",
			"java.lang.String",
			"java.util.AbstractList",
			"java.util.EnumSet",
			"java.util.LinkedList",
			"java.util.AbstractMap",
			"java.util.AbstractSet",
			"java.util.List",
			"java.util.Map",
			"java.util.Set"
	})
	public void testFindCollectionInterfaceNull(@Nonnull String fqcn) {
		assertNull(ReflectionUtil.findCollectionInterface(fqcn));
	}

	@Test
	public void testGetMethodReturnTypeName() {
		assertEquals(
				"java.util.List", ReflectionUtil.getMethodReturnTypeName("java.util.Collections", "unmodifiableList", 1)
		);
		assertEquals(
				"java.util.Map", ReflectionUtil.getMethodReturnTypeName("java.util.Collections", "unmodifiableMap", 1)
		);
		assertEquals("int", ReflectionUtil.getMethodReturnTypeName("java.util.List", "size", 0));
	}

	@Test
	public void testGetMethodReturnTypeNameArityDistinguishesOverloads() {
		assertEquals(
				"java.util.concurrent.ConcurrentHashMap$KeySetView",
				ReflectionUtil.getMethodReturnTypeName("java.util.concurrent.ConcurrentHashMap", "keySet", 0)
		);
		assertEquals(
				"java.util.concurrent.ConcurrentHashMap$KeySetView",
				ReflectionUtil.getMethodReturnTypeName("java.util.concurrent.ConcurrentHashMap", "keySet", 1)
		);
		assertEquals("[C", ReflectionUtil.getMethodReturnTypeName("java.lang.Character", "toChars", 1));
		assertEquals("int", ReflectionUtil.getMethodReturnTypeName("java.lang.Character", "toChars", 3));
	}

	@Test
	public void testGetMethodReturnTypeNameArrayReturn() {
		assertEquals("[C", ReflectionUtil.getMethodReturnTypeName("java.lang.String", "toCharArray", 0));
		assertEquals("[Ljava.lang.String;", ReflectionUtil.getMethodReturnTypeName("java.lang.String", "split", 1));
	}

	@Test
	public void testGetMethodReturnTypeNameSkipsBridgeMethod() {
		assertEquals(
				"java.lang.StringBuilder",
				ReflectionUtil.getMethodReturnTypeName("java.lang.StringBuilder", "append", 1)
		);
	}

	@Test
	public void testGetMethodReturnTypeNameUnknownClass() {
		assertNull(ReflectionUtil.getMethodReturnTypeName("com.nonexistent.FakeClass", "method", 0));
	}

	@Test
	public void testGetMethodReturnTypeNameUnknownMethod() {
		assertNull(ReflectionUtil.getMethodReturnTypeName("java.lang.String", "nonexistentMethod", 0));
	}

	@Test
	public void testGetVarArgsComponentTypeConflictingVarargsReturnsNull() {
		assertNull(
				ReflectionUtil.getVarArgsComponentType(
						"com.etk2000.checkstyle.ReflectionUtilTest$ConflictingVarargs", "m", 1
				)
		);
	}

	@Test
	public void testGetVarArgsComponentTypeConstructor() {
		assertEquals(String.class, ReflectionUtil.getVarArgsComponentType("java.lang.ProcessBuilder", "new", 1));
	}

	@Test
	public void testGetVarArgsComponentTypeFewerParameterVarargsOverloadBlocks() {
		assertNull(ReflectionUtil.getVarArgsComponentType("java.lang.String", "format", 3));
	}

	@Test
	public void testGetVarArgsComponentTypeFormatWithoutALocale() {
		assertEquals(Object.class, ReflectionUtil.getVarArgsComponentType("java.lang.String", "format", 2));
	}

	@Test
	public void testGetVarArgsComponentTypeNegativeArgCount() {
		assertNull(ReflectionUtil.getVarArgsComponentType("java.util.Arrays", "asList", -1));
	}

	@Test
	public void testGetVarArgsComponentTypeNonVarargsArrayOverloadBlocks() {
		assertNull(ReflectionUtil.getVarArgsComponentType("java.util.Arrays", "sort", 1));
	}

	@Test
	public void testGetVarArgsComponentTypeNonVarargsOverloadBlocks() {
		assertNull(ReflectionUtil.getVarArgsComponentType("java.util.List", "of", 1));
	}

	@Test
	public void testGetVarArgsComponentTypeNonVarargsOverloadNonArrayDoesNotBlock() {
		assertEquals(CharSequence.class, ReflectionUtil.getVarArgsComponentType("java.lang.String", "join", 2));
	}

	@Test
	public void testGetVarArgsComponentTypeUnknownClass() {
		assertNull(ReflectionUtil.getVarArgsComponentType("com.nonexistent.FakeClass", "method", 1));
	}

	@Test
	public void testGetVarArgsComponentTypeVarargs() {
		assertEquals(Object.class, ReflectionUtil.getVarArgsComponentType("java.util.Arrays", "asList", 1));
	}

	@Test
	public void testGetVarArgsComponentTypeWrongArgCount() {
		assertNull(ReflectionUtil.getVarArgsComponentType("java.util.Arrays", "asList", 5));
	}

	@Test
	public void testGetVarArgsComponentTypeZeroArgCount() {
		assertNull(ReflectionUtil.getVarArgsComponentType("java.util.Arrays", "asList", 0));
	}

	@Test
	public void testHasGenericReturnTypeAritySelectsOverload() {
		assertTrue(ReflectionUtil.hasGenericReturnType("java.util.List", "of", 0));
		assertFalse(ReflectionUtil.hasGenericReturnType("java.util.List", "of", 1));
		assertFalse(ReflectionUtil.hasGenericReturnType("java.util.List", "of", 2));
		assertTrue(ReflectionUtil.hasGenericReturnType("java.util.Map", "of", 0));
		assertFalse(ReflectionUtil.hasGenericReturnType("java.util.Map", "of", 2));
		assertTrue(ReflectionUtil.hasGenericReturnType("java.util.Set", "of", 0));
		assertFalse(ReflectionUtil.hasGenericReturnType("java.util.Set", "of", 1));
		assertFalse(ReflectionUtil.hasGenericReturnType("java.util.List", "of", 11));
		assertFalse(ReflectionUtil.hasGenericReturnType("java.util.Arrays", "asList", 2));
	}

	@Test
	public void testHasGenericReturnTypeClassLevelTypeParam() {
		assertFalse(ReflectionUtil.hasGenericReturnType("java.util.List", "get", 1));
		assertFalse(ReflectionUtil.hasGenericReturnType("java.util.List", "iterator", 0));
		assertFalse(ReflectionUtil.hasGenericReturnType("java.util.Map", "get", 1));
	}

	@ParameterizedTest
	@ValueSource(ints = {0, 1, 2})
	public void testHasGenericReturnTypeIgnoresAJavacBridge(int argCount) {
		var bridges = 0;
		for (var method : ClasspathBridgedCloseableSource.class.getMethods()) {
			if (method.isBridge())
				++bridges;
		}
		assertEquals(2, bridges);
		assertTrue(
				ReflectionUtil.hasGenericReturnType(ClasspathBridgedCloseableSource.class.getName(), "read", argCount)
		);
		assertTrue(
				ReflectionUtil.hasGenericReturnType(ClasspathPlainCloseableSource.class.getName(), "read", argCount)
		);
	}

	@Test
	public void testHasGenericReturnTypeInferableFromArgs() {
		assertFalse(ReflectionUtil.hasGenericReturnType("java.util.Collections", "min", 1));
		assertFalse(ReflectionUtil.hasGenericReturnType("java.lang.Class", "cast", 1));
	}

	@Test
	public void testHasGenericReturnTypeNeedsTargetType() {
		assertTrue(ReflectionUtil.hasGenericReturnType("java.util.Collections", "emptyList", 0));
		assertTrue(ReflectionUtil.hasGenericReturnType("java.util.Collections", "emptySet", 0));
		assertTrue(ReflectionUtil.hasGenericReturnType("java.util.Optional", "empty", 0));
	}

	@Test
	public void testHasGenericReturnTypeNonGenericMethod() {
		assertFalse(ReflectionUtil.hasGenericReturnType("java.lang.String", "valueOf", 1));
		assertFalse(ReflectionUtil.hasGenericReturnType("java.lang.String", "length", 0));
		assertFalse(ReflectionUtil.hasGenericReturnType("java.util.List", "size", 0));
	}

	/**
	 * javac ignores a synthetic method, so a flag combination it never writes on a callable method
	 * leaves {@code alone} with no overload and {@code fetch(Integer)} and {@code pick(Integer)} out
	 * of the count, even when the varargs flag contradicts the method's parameters or its Signature
	 * cannot be read.
	 */
	@CsvSource({
			"Unforged, 0, true, false",
			"Bridge, 64, true, false",
			"Synthetic, 4096, false, true",
			"SyntheticVarargs, 4224, false, true"
	})
	@ParameterizedTest
	public void testHasGenericReturnTypeReadsAForgedFlag(
			@Nonnull String variant,
			int flag,
			boolean alone,
			boolean overloads,
			@Nonnull @TempDir Path dir
	) throws Exception {
		final var probe = "InputSyntheticGenericReturnApi";
		final var readable = "<T:Ljava/lang/Object;>(Ljava/lang/Integer;)TT;";
		final var rename = renaming(Map.of(probe, probe + variant));
		final UnaryOperator<String> rewrite =
				text -> readable.equals(text) ? readable.substring(0, readable.length() - 1) : rename.apply(text);
		final var api = defineWithForgedMethodFlag(dir, probe, flag, Set.of("alone", "fetch", "pick"), rewrite);
		assertEquals((flag & ACC_SYNTHETIC) != 0, api.getMethod("fetch", Integer.class).isSynthetic());
		assertEquals((flag & ACC_VARARGS) != 0, api.getMethod("alone").isVarArgs());
		assertThrows(GenericSignatureFormatError.class, api.getMethod("pick", Integer.class)::getGenericParameterTypes);
		assertEquals(alone, ReflectionUtil.hasGenericReturnType(api.getName(), "alone", 0));
		assertEquals(overloads, ReflectionUtil.hasGenericReturnType(api.getName(), "fetch", 1));
		assertEquals(overloads, ReflectionUtil.hasGenericReturnType(api.getName(), "pick", 1));
	}

	@MethodSource("staleGenericReturnProvider")
	@ParameterizedTest
	public void testHasGenericReturnTypeReadsTheSignature(
			@Nonnull String variant,
			@Nonnull String probe,
			@Nonnull Map<String, String> forges,
			int argCount,
			boolean expected,
			@Nonnull @TempDir Path dir
	) throws Exception {
		final var api = defineForged(dir, probe, variant, forges);
		assertEquals(expected, ReflectionUtil.hasGenericReturnType(api.getName(), "pick", argCount));
	}

	@Test
	public void testHasGenericReturnTypeUnknownArity() {
		assertFalse(ReflectionUtil.hasGenericReturnType("java.util.Collections", "emptyList", 3));
	}

	@Test
	public void testHasGenericReturnTypeUnknownClass() {
		assertFalse(ReflectionUtil.hasGenericReturnType("com.nonexistent.FakeClass", "method", 0));
	}

	@Test
	public void testHasGenericReturnTypeUnknownMethod() {
		assertFalse(ReflectionUtil.hasGenericReturnType("java.lang.String", "nonexistentMethod", 0));
	}

	@Test
	public void testHasGenericReturnTypeVarargsArityBounds() {
		final var fqcn = "com.etk2000.checkstyle.ReflectionUtilTest$VarargsArity";
		assertTrue(ReflectionUtil.hasGenericReturnType(fqcn, "pick", 0));
		assertFalse(ReflectionUtil.hasGenericReturnType(fqcn, "pick", 1));
		assertFalse(ReflectionUtil.hasGenericReturnType(fqcn, "pick", 5));
	}

	@MethodSource("unreadableGenericReturnProvider")
	@ParameterizedTest
	public void testHasGenericReturnTypeWithAnUnreadableSignature(
			@Nonnull String variant,
			@Nonnull String probe,
			@Nonnull String written,
			@Nonnull String forged,
			@Nonnull Class<?> parameterType,
			@Nullable Class<? extends Throwable> thrown,
			@Nonnull @TempDir Path dir
	) throws Exception {
		final var api = defineForged(dir, probe, variant, Map.of(written, forged));
		final var pick = api.getMethod("pick", parameterType);
		// on a default stack, a JIT-compiled signature parser fits B11e's nesting and throws TypeNotPresentException instead
		final var readsGeneric = SupertypeChain.onSmallStack(() -> {
			if (thrown == null)
				assertEquals(1, pick.getGenericParameterTypes().length);
			else
				assertThrows(thrown, pick::getGenericParameterTypes);
			return ReflectionUtil.hasGenericReturnType(api.getName(), "pick", 1);
		});
		assertFalse(readsGeneric);
	}

	@Test
	public void testHasMethodCachedSuccess() {
		for (var i = 0; i < 5; ++i)
			assertTrue(ReflectionUtil.hasMethod("java.util.ArrayList", "add"));
	}

	@Test
	public void testHasMethodDepthCapExhausted() {
		assertFalse(ReflectionUtil.hasMethod("A.B.C.D.E.F.G.H.I.J.K.L", "x"));
	}

	@Test
	public void testHasMethodDigitSegmentNotSubstituted() {
		assertFalse(ReflectionUtil.hasMethod("java.util.0NoSuch", "x"));
	}

	@Test
	public void testHasMethodDollarSegmentNotSubstituted() {
		assertFalse(ReflectionUtil.hasMethod("java.util.$NoSuch", "x"));
	}

	@Test
	public void testHasMethodExists() {
		assertTrue(ReflectionUtil.hasMethod("java.util.List", "getFirst"));
		assertTrue(ReflectionUtil.hasMethod("java.util.List", "getLast"));
		assertTrue(ReflectionUtil.hasMethod("java.util.List", "get"));
	}

	@Test
	public void testHasMethodInnerClassDollarForm() {
		assertTrue(ReflectionUtil.hasMethod("java.util.Map$Entry", "getKey"));
	}

	@Test
	public void testHasMethodInnerClassDottedName() {
		assertTrue(ReflectionUtil.hasMethod("java.util.AbstractMap.SimpleEntry", "getValue"));
		assertTrue(ReflectionUtil.hasMethod("java.util.AbstractMap.SimpleEntry", "getKey"));
		assertTrue(ReflectionUtil.hasMethod("java.util.Map.Entry", "getKey"));
	}

	@Test
	public void testHasMethodInnerClassNonexistent() {
		assertFalse(ReflectionUtil.hasMethod("java.util.HashMap.NoSuchInner", "anything"));
	}

	@Test
	public void testHasMethodLowercaseSegmentNoSubstitution() {
		assertFalse(ReflectionUtil.hasMethod("java.util.nonexistent", "x"));
	}

	@Test
	public void testHasMethodMissing() {
		assertFalse(ReflectionUtil.hasMethod("java.util.Map", "getFirst"));
		assertFalse(ReflectionUtil.hasMethod("java.util.Map", "getLast"));
	}

	@Test
	public void testHasMethodMixedCaseLowercaseInMiddle() {
		assertFalse(ReflectionUtil.hasMethod("pkg.Outer.lower.Inner", "x"));
	}

	@Test
	public void testHasMethodNoDotsBareName() {
		assertFalse(ReflectionUtil.hasMethod("Bareword", "method"));
	}

	@Test
	public void testHasMethodTrailingDot() {
		assertFalse(ReflectionUtil.hasMethod("java.util.", "x"));
	}

	@Test
	public void testHasMethodTwoLevelInnerClass() {
		assertTrue(ReflectionUtil.hasMethod(
				"com.etk2000.checkstyle.ReflectionUtilTest.TwoLevelOuter.TwoLevelMid.TwoLevelLeaf",
				"getValue"
		));
	}

	@Test
	public void testHasMethodUnderscoreSegmentNotSubstituted() {
		assertFalse(ReflectionUtil.hasMethod("java.util._NoSuch", "x"));
	}

	@Test
	public void testHasMethodUnknownClass() {
		assertFalse(ReflectionUtil.hasMethod("com.nonexistent.FakeClass", "method"));
	}

	@Test
	public void testHasMethodUnknownClassMultiDot() {
		assertFalse(ReflectionUtil.hasMethod("java.util.NoSuch.AlsoNoSuch.AlsoMissing", "x"));
	}

	@Test
	public void testHasMethodUnknownClassRepeatedCallsCached() {
		for (var i = 0; i < 5; ++i)
			assertFalse(ReflectionUtil.hasMethod("com.nonexistent.RepeatedFake", "method"));
	}

	@Test
	public void testHasUnreadableMembers() {
		assertFalse(ReflectionUtil.hasUnreadableMembers("java.util.List"));
		assertFalse(ReflectionUtil.hasUnreadableMembers("java.lang.String"));
	}

	@Test
	public void testHasUnreadableMembersUnknownClass() {
		assertFalse(ReflectionUtil.hasUnreadableMembers("does.not.Exist"));
	}

	/**
	 * A member type written through a type that inherits it, from a class one or two supertypes up or
	 * from an interface, at any segment of the name, names its declaring type's canonical name. One
	 * that loads as written, one declared where it is written under a name that does not load as
	 * written, one two member types of the name pass down to, and one whose segment past the loading
	 * prefix names no member type have none.
	 */
	@CsvSource({
			"java.util.HashMap.Entry, , java.util.Map.Entry",
			"java.util.LinkedHashMap.SimpleEntry, , java.util.AbstractMap.SimpleEntry",
			"java.util.SortedMap.Entry, , java.util.Map.Entry",
			"java.awt.Point.Double.Float, , java.awt.geom.Point2D.Float",
			"java.awt.geom.Point2D.Double.Float, , java.awt.geom.Point2D.Float",
			"com.etk2000.checkstyle.testhelpers.ClasspathLowercaseMemberType.inner, , ",
			"com.etk2000.checkstyle.testhelpers.ClasspathLinkedEntryMap.Entry, com.etk2000.checkstyle.testhelpers, java.util.Map.Entry",
			"com.etk2000.checkstyle.testhelpers.ClasspathLinkedEntryMap.Entry, java.util, ",
			"java.util.Map.Entry, , ",
			"java.util.HashMap.Missing, , ",
			"java.util.HashMap.Entry.Missing, , ",
			"com.unknown.Sub.Inner, , "
	})
	@ParameterizedTest
	public void testInheritedMemberCanonicalName(
			@Nonnull String qualifiedName, @Nullable String fromPackage, @Nullable String expected
	) {
		assertEquals(expected, ReflectionUtil.inheritedMemberCanonicalName(qualifiedName, fromPackage));
	}

	@Test
	public void testInheritedMemberCanonicalNameWithAnUnreadableMemberType(@TempDir Path dir) throws Exception {
		defineLinkageProbes(dir);
		assertEquals(
				ReflectionUtil.UNKNOWN_TYPE_KEY,
				ReflectionUtil.inheritedMemberCanonicalName(
						"com.etk2000.checkstyle.InputLinkageProbeOuter.Anything", null
				)
		);
	}

	/** An empty package is the default package. */
	@CsvSource({
			"java.util.concurrent.FutureTask, State, false, , java.util.concurrent.Future$State",
			"java.lang.Thread, State, false, , java.lang.Thread$State",
			"java.util.AbstractMap, Entry, false, , java.util.Map$Entry",
			"java.util.HashMap, SimpleEntry, false, , java.util.AbstractMap$SimpleEntry",
			"java.util.ArrayList, State, false, , ",
			"java.util.ArrayList, Itr, false, , ",
			"java.util.HashMap, Node, false, , ",
			"java.lang.Thread, State, true, , java.lang.Thread$State",
			"java.util.AbstractMap, Entry, true, , java.util.Map$Entry",
			"java.util.concurrent.RunnableScheduledFuture, State, false, , java.util.concurrent.Future$State",
			"java.util.HashMap, Entry, false, , java.util.Map$Entry",
			"java.awt.Component, AccessibleAWTComponent, false, , java.awt.Component$AccessibleAWTComponent",
			"java.awt.Component, AccessibleAWTComponent, true, , ",
			"java.awt.geom.Point2D, Double, true, , java.awt.geom.Point2D$Double",
			"com.etk2000.checkstyle.testhelpers.ClasspathHidingFuture, State, false, , com.etk2000.checkstyle.testhelpers.ClasspathHidingFuture$State",
			"com.etk2000.checkstyle.testhelpers.ClasspathInnerDoublePoint, Double, false, , com.etk2000.checkstyle.testhelpers.ClasspathInnerDoublePoint$Double",
			"com.etk2000.checkstyle.testhelpers.ClasspathInnerDoublePoint, Double, true, , ",
			"com.etk2000.checkstyle.testhelpers.ClasspathMemberTypes, Integer, true, , com.etk2000.checkstyle.testhelpers.ClasspathMemberTypes$Integer",
			"com.etk2000.checkstyle.testhelpers.ClasspathMemberTypes, Deprecated, true, , com.etk2000.checkstyle.testhelpers.ClasspathMemberTypes$Deprecated",
			"com.etk2000.checkstyle.testhelpers.ClasspathMemberTypes, Short, true, com.etk2000.checkstyle.testhelpers, com.etk2000.checkstyle.testhelpers.ClasspathMemberTypes$Short",
			"com.etk2000.checkstyle.testhelpers.ClasspathMemberTypes, Byte, true, , ",
			"com.etk2000.checkstyle.testhelpers.ClasspathMemberTypes, Character, true, , ",
			"com.etk2000.checkstyle.testhelpers.ClasspathMemberTypes, Double, true, , ",
			"com.etk2000.checkstyle.testhelpers.ClasspathMemberTypes, Double, false, , com.etk2000.checkstyle.testhelpers.ClasspathMemberTypes$Double",
			"com.etk2000.checkstyle.testhelpers.ClasspathMemberTypes, Short, true, , ",
			"com.etk2000.checkstyle.testhelpers.ClasspathMemberTypes, Short, true, com.etk2000.checkstyle.inputs.preferimport, ",
			"com.etk2000.checkstyle.testhelpers.ClasspathMemberTypes, Short, false, com.etk2000.checkstyle.inputs.preferimport, com.etk2000.checkstyle.testhelpers.ClasspathMemberTypes$Short",
			"com.etk2000.checkstyle.testhelpers.ClasspathMemberTypes, Byte, true, com.etk2000.checkstyle.testhelpers, com.etk2000.checkstyle.testhelpers.ClasspathMemberTypes$Byte",
			"com.etk2000.checkstyle.testhelpers.ClasspathMemberTypes, Byte, false, com.etk2000.checkstyle.testhelpers, com.etk2000.checkstyle.testhelpers.ClasspathMemberTypes$Byte",
			"com.etk2000.checkstyle.testhelpers.ClasspathMemberTypes, Byte, false, com.etk2000.checkstyle.inputs.preferimport, ",
			"com.etk2000.checkstyle.testhelpers.ClasspathMemberTypes, Character, false, com.etk2000.checkstyle.testhelpers, ",
			"com.etk2000.checkstyle.testhelpers.ClasspathMemberTypes, Character, true, com.etk2000.checkstyle.testhelpers, ",
			"com.etk2000.checkstyle.testhelpers.ClasspathMemberTypes, Integer, true, com.etk2000.checkstyle.inputs.preferimport, com.etk2000.checkstyle.testhelpers.ClasspathMemberTypes$Integer",
			"java.util.HashMap, Node, false, java.util, java.util.HashMap$Node",
			"java.util.HashMap, KeySet, false, java.util, java.util.HashMap$KeySet",
			"java.util.HashMap, KeySet, true, java.util, ",
			"java.util.LinkedHashMap, Entry, false, , ",
			"java.util.LinkedHashMap, Entry, false, java.util, java.util.LinkedHashMap$Entry",
			"java.util.LinkedHashMap, Entry, true, java.util, java.util.LinkedHashMap$Entry",
			"java.util.WeakHashMap, Entry, false, java.util, ",
			"java.util.Properties, Entry, false, , ",
			"com.etk2000.checkstyle.testhelpers.ClasspathLinkedEntryMap, Entry, false, com.etk2000.checkstyle.testhelpers, java.util.Map$Entry"
	})
	@ParameterizedTest
	public void testInheritedMemberClass(
			@Nonnull String fqcn,
			@Nonnull String simpleName,
			boolean staticOnly,
			@Nullable String fromPackage,
			@Nullable String expected
	) {
		assertEquals(expected, ReflectionUtil.inheritedMemberClass(fqcn, simpleName, staticOnly, fromPackage));
	}

	/**
	 * Two different member types of the name pass down, at one depth or at two, or along two paths
	 * one of which a member type the package may access hides.
	 */
	@CsvSource({
			"com.etk2000.checkstyle.testhelpers.ClasspathThreadFuture, State, false, ",
			"com.etk2000.checkstyle.testhelpers.ClasspathThreadFuture, State, true, ",
			"com.etk2000.checkstyle.testhelpers.ClasspathThreadRunnableFuture, State, false, ",
			"com.etk2000.checkstyle.testhelpers.ClasspathLinkedEntryMap, Entry, false, java.util"
	})
	@ParameterizedTest
	public void testInheritedMemberClassAmbiguous(
			@Nonnull String fqcn, @Nonnull String simpleName, boolean staticOnly, @Nullable String fromPackage
	) {
		assertEquals(
				ReflectionUtil.AMBIGUOUS_TYPE_KEY,
				ReflectionUtil.inheritedMemberClass(fqcn, simpleName, staticOnly, fromPackage)
		);
	}

	@Test
	public void testInheritedMemberClassUnloadableIsUnknown() {
		assertEquals(
				ReflectionUtil.UNKNOWN_TYPE_KEY,
				ReflectionUtil.inheritedMemberClass("com.unknown.Missing", "State", false, null)
		);
	}

	@Test
	public void testInheritedMemberClassWithAnUnreadableMemberType(@TempDir Path dir) throws Exception {
		defineLinkageProbes(dir);
		assertEquals(
				ReflectionUtil.UNKNOWN_TYPE_KEY,
				ReflectionUtil.inheritedMemberClass(
						"com.etk2000.checkstyle.InputLinkageProbeOuter", "Anything", false, null
				)
		);
	}

	@CsvSource({
			"ClasspathAssertionsChild, '', true",
			"ClasspathAssertionsChild, org.junit.jupiter.api.Assertions, false",
			"ClasspathAssertionsChild, org.junit.Assert, true",
			"ClasspathAssertionsHidingChild, org.junit.jupiter.api.Assertions, true"
	})
	@ParameterizedTest
	public void testInheritsMethodNamedPassesOverAnIgnoredDeclarer(
			@Nonnull String helper, @Nonnull String ignored, boolean expected
	) {
		final var ignoredDeclarers = ignored.isEmpty() ? Set.<String>of() : Set.of(ignored);
		assertEquals(
				expected,
				ReflectionUtil.inheritsMethodNamed(
						"com.etk2000.checkstyle.testhelpers." + helper, "assertTrue", ignoredDeclarers, null
				)
		);
	}

	@Test
	public void testInheritsMethodNamedUnloadableIsUnknown() {
		assertNull(ReflectionUtil.inheritsMethodNamed("com.nonexistent.FakeClass", "assertTrue", Set.of(), null));
	}

	@CsvSource({
			"java.lang.Deprecated, true",
			"javax.annotation.Nonnull, true",
			"java.lang.String, false",
			"java.lang.Runnable, false",
			"com.nonexistent.FakeAnnotation, false"
	})
	@ParameterizedTest
	public void testIsAnnotationType(@Nonnull String fqcn, boolean expected) {
		assertEquals(expected, ReflectionUtil.isAnnotationType(fqcn));
	}

	@ParameterizedTest
	@ValueSource(strings = {
			"java.lang.String",
			"java.lang.Object",
			"java.io.File",
			"java.util.ArrayList",
			"com.nonexistent.FakeClass"
	})
	public void testIsCharSequenceNotStringFalse(@Nonnull String fqcn) {
		assertFalse(ReflectionUtil.isCharSequenceNotString(fqcn));
	}

	@ParameterizedTest
	@ValueSource(strings = {
			"java.lang.CharSequence",
			"java.lang.StringBuffer",
			"java.lang.StringBuilder",
			"java.nio.CharBuffer",
			"javax.lang.model.element.Name",
			"javax.swing.text.Segment"
	})
	public void testIsCharSequenceNotStringTrue(@Nonnull String fqcn) {
		assertTrue(ReflectionUtil.isCharSequenceNotString(fqcn));
	}

	/** {@code JLabel.CENTER} is declared by the interface {@code SwingConstants}, whose class file is the one read. */
	@CsvSource(delimiter = '|', value = {
			"true | java.lang.Integer | MAX_VALUE",
			"true | javax.swing.JLabel | CENTER",
			"true | com.etk2000.checkstyle.testhelpers.ClasspathFieldStability | CONSTANT",
			"true | com.etk2000.checkstyle.testhelpers.ClasspathFieldStability | GUARDED_CONSTANT",
			"false | com.etk2000.checkstyle.testhelpers.ClasspathFieldStability | COMPUTED",
			"false | com.etk2000.checkstyle.testhelpers.ClasspathFieldStability | counter",
			"false | com.etk2000.checkstyle.testhelpers.ClasspathFieldStability | guardedCounter",
			"false | com.etk2000.checkstyle.testhelpers.ClasspathFieldStability | plain",
			"false | java.lang.System | out",
			"false | java.lang.Integer | missing",
			"false | com.nonexistent.Gone | MAX_VALUE"
	})
	@ParameterizedTest
	public void testIsConstantField(boolean expected, @Nonnull String fqcn, @Nonnull String fieldName) {
		assertEquals(expected, ReflectionUtil.isConstantField(fqcn, fieldName, null));
	}

	@CsvSource(delimiter = '|', nullValues = "null", value = {
			"true | com.etk2000.checkstyle.testhelpers.ClasspathFieldStability | CONSTANT | null",
			"true | com.etk2000.checkstyle.testhelpers.ClasspathFieldStability | GUARDED_CONSTANT | null",
			"true | com.etk2000.checkstyle.testhelpers.ClasspathFieldStability | guarded | null",
			"true | com.etk2000.checkstyle.testhelpers.ClasspathFieldStability | packaged | com.etk2000.checkstyle.testhelpers",
			"true | com.etk2000.checkstyle.testhelpers.ClasspathFieldStability | plain | null",
			"true | java.awt.Point | y | null",
			"true | java.io.ByteArrayOutputStream | count | null",
			"true | javax.swing.JLabel | CENTER | null",
			"false | com.etk2000.checkstyle.testhelpers.ClasspathFieldStability | COMPUTED | null",
			"false | com.etk2000.checkstyle.testhelpers.ClasspathFieldStability | counter | null",
			"false | com.etk2000.checkstyle.testhelpers.ClasspathFieldStability | flag | null",
			"false | com.etk2000.checkstyle.testhelpers.ClasspathFieldStability | guardedCounter | null",
			"false | com.etk2000.checkstyle.testhelpers.ClasspathFieldStability | guardedFlag | null",
			"false | com.etk2000.checkstyle.testhelpers.ClasspathFieldStability | hidden | com.etk2000.checkstyle.testhelpers",
			"false | com.etk2000.checkstyle.testhelpers.ClasspathFieldStability | packaged | com.etk2000.checkstyle",
			"false | com.etk2000.checkstyle.ReflectionUtilTest$InheritsFieldStability | packaged | com.etk2000.checkstyle.testhelpers",
			"false | java.lang.Integer | missing | null",
			"false | com.nonexistent.Gone | y | null"
	})
	@ParameterizedTest
	public void testIsDroppableFieldRead(
			boolean expected, @Nonnull String fqcn, @Nonnull String fieldName, @Nullable String fromPackage
	) {
		assertEquals(expected, ReflectionUtil.isDroppableFieldRead(fqcn, fieldName, fromPackage));
	}

	@Test
	public void testIsFunctionalInterfaceCapsAClassArrayKey(@TempDir Path dir) throws Exception {
		final var fits = defineLongNamed(dir, "InputLongNameForge", "N", ProvenTypes.MAX_KEY_LENGTH - "[]".length());
		final var over = defineLongNamed(dir, "InputLongNameForge", "P", ProvenTypes.MAX_KEY_LENGTH - "[".length());
		final var fitting = defineForgedDiamond(
				dir,
				"KA",
				"InputForgeDiamond",
				"InputObjectForge",
				"InputObjectForge",
				Map.of("()Ljava/lang/Object;", "()[L" + fits.getName().replace('.', '/') + ";")
		);
		final var overlong = defineForgedDiamond(
				dir,
				"KB",
				"InputForgeDiamond",
				"InputObjectForge",
				"InputObjectForge",
				Map.of("()Ljava/lang/Object;", "()[L" + over.getName().replace('.', '/') + ";")
		);
		assertTrue(ReflectionUtil.isFunctionalInterface(fitting.getName()));
		assertEquals(
				new ExactMethod(List.of(), fits.getName() + "[]", false),
				ReflectionUtil.exactSam(fitting.getName(), null)
		);
		assertFalse(ReflectionUtil.isFunctionalInterface(overlong.getName()));
		assertNull(ReflectionUtil.exactSam(overlong.getName(), null));
	}

	@Test
	public void testIsFunctionalInterfaceCapsADoublingKey() {
		assertTrue(ReflectionUtil.isFunctionalInterface(DoublingDiamond7.class.getName()));
		assertFalse(ReflectionUtil.isFunctionalInterface(DoublingDiamond8.class.getName()));
		assertTrue(ReflectionUtil.isFunctionalInterface(DoublingSam8.class.getName()));
	}

	@Test
	public void testIsFunctionalInterfaceCapsAGenericArrayKey(@TempDir Path dir) throws Exception {
		final var written = "()Ljava/util/Map<Ljava/lang/String;*>;";
		final var fits = nestedMapType(ProvenTypes.MAX_KEY_LENGTH - "[]".length());
		final var over = nestedMapType(ProvenTypes.MAX_KEY_LENGTH + 1 - "[]".length());
		final var fitting = defineForgedDiamond(
				dir,
				"K6",
				"InputForgeDiamond",
				"InputMapKeyForge",
				"InputObjectForge",
				Map.of("()Ljava/util/Map;", "()[Ljava/util/Map;", written, "()[" + fits.signature())
		);
		final var overlong = defineForgedDiamond(
				dir,
				"K7",
				"InputForgeDiamond",
				"InputMapKeyForge",
				"InputObjectForge",
				Map.of("()Ljava/util/Map;", "()[Ljava/util/Map;", written, "()[" + over.signature())
		);
		assertTrue(ReflectionUtil.isFunctionalInterface(fitting.getName()));
		assertEquals(
				new ExactMethod(List.of(), fits.key() + "[]", false), ReflectionUtil.exactSam(fitting.getName(), null)
		);
		assertFalse(ReflectionUtil.isFunctionalInterface(overlong.getName()));
		assertNull(ReflectionUtil.exactSam(overlong.getName(), null));
	}

	@Test
	public void testIsFunctionalInterfaceCapsALongClassName(@TempDir Path dir) throws Exception {
		final var fits = defineLongNamed(dir, "InputLongNameForge", "L", ProvenTypes.MAX_KEY_LENGTH);
		final var over = defineLongNamed(dir, "InputLongNameForge", "M", ProvenTypes.MAX_KEY_LENGTH + 1);
		final var fitting = defineForgedDiamond(
				dir,
				"K8",
				"InputForgeDiamond",
				"InputObjectForge",
				"InputObjectForge",
				Map.of("()Ljava/lang/Object;", "()L" + fits.getName().replace('.', '/') + ";")
		);
		final var overlong = defineForgedDiamond(
				dir,
				"K9",
				"InputForgeDiamond",
				"InputObjectForge",
				"InputObjectForge",
				Map.of("()Ljava/lang/Object;", "()L" + over.getName().replace('.', '/') + ";")
		);
		assertTrue(ReflectionUtil.isFunctionalInterface(fitting.getName()));
		assertEquals(
				new ExactMethod(List.of(), fits.getName(), false), ReflectionUtil.exactSam(fitting.getName(), null)
		);
		assertFalse(ReflectionUtil.isFunctionalInterface(overlong.getName()));
		assertNull(ReflectionUtil.exactSam(overlong.getName(), null));
	}

	@Test
	public void testIsFunctionalInterfaceCapsAParameterizedKey(@TempDir Path dir) throws Exception {
		final var written = "()Ljava/util/Map<Ljava/lang/String;*>;";
		final var fits = nestedMapType(ProvenTypes.MAX_KEY_LENGTH);
		final var over = nestedMapType(ProvenTypes.MAX_KEY_LENGTH + 1);
		final var fitting = defineForgedDiamond(
				dir,
				"K4",
				"InputForgeDiamond",
				"InputMapKeyForge",
				"InputObjectForge",
				Map.of(written, "()" + fits.signature())
		);
		final var overlong = defineForgedDiamond(
				dir,
				"K5",
				"InputForgeDiamond",
				"InputMapKeyForge",
				"InputObjectForge",
				Map.of(written, "()" + over.signature())
		);
		assertTrue(ReflectionUtil.isFunctionalInterface(fitting.getName()));
		assertEquals(new ExactMethod(List.of(), fits.key(), false), ReflectionUtil.exactSam(fitting.getName(), null));
		assertFalse(ReflectionUtil.isFunctionalInterface(overlong.getName()));
		assertNull(ReflectionUtil.exactSam(overlong.getName(), null));
	}

	@Test
	public void testIsFunctionalInterfaceCountsAnAbstractBridge(@TempDir Path dir) throws Exception {
		final var api = defineWithForgedMethodFlag(dir, "InputAbstractBridgeApi", ACC_BRIDGE, Set.of("bridged"));
		final var forged = api.getMethod("bridged");
		assertTrue(forged.isBridge());
		assertTrue(Modifier.isAbstract(forged.getModifiers()));
		assertFalse(ReflectionUtil.isFunctionalInterface(api.getName()));
		assertNull(ReflectionUtil.exactSam(api.getName(), null));
	}

	/** Both flags together is what javac writes for a real bridge, which neither single-flag probe can tell from the other. */
	@Test
	public void testIsFunctionalInterfaceCountsAnAbstractBridgeSynthetic(@TempDir Path dir) throws Exception {
		final var probe = "InputAbstractBridgeApi";
		final var api = defineWithForgedMethodFlag(
				dir, probe, ACC_BRIDGE | ACC_SYNTHETIC, Set.of("bridged"), renaming(Map.of(probe, probe + "Both"))
		);
		final var forged = api.getMethod("bridged");
		assertTrue(forged.isBridge());
		assertTrue(forged.isSynthetic());
		assertTrue(Modifier.isAbstract(forged.getModifiers()));
		assertFalse(ReflectionUtil.isFunctionalInterface(api.getName()));
		assertNull(ReflectionUtil.exactSam(api.getName(), null));
	}

	@Test
	public void testIsFunctionalInterfaceCountsAnAbstractSynthetic(@TempDir Path dir) throws Exception {
		final var api = defineWithForgedMethodFlag(dir, "InputAbstractSyntheticApi", ACC_SYNTHETIC, Set.of("bridged"));
		final var forged = api.getMethod("bridged");
		assertTrue(forged.isSynthetic());
		assertFalse(forged.isBridge());
		assertFalse(ReflectionUtil.isFunctionalInterface(api.getName()));
		assertNull(ReflectionUtil.exactSam(api.getName(), null));
	}

	@Test
	public void testIsFunctionalInterfaceFalseAnnotationType() {
		assertFalse(ReflectionUtil.isFunctionalInterface("java.lang.Override"));
	}

	@Test
	public void testIsFunctionalInterfaceFalseGenericMethod() {
		assertFalse(ReflectionUtil.isFunctionalInterface(MethodGenericSam.class.getName()));
		assertNotNull(ReflectionUtil.exactSam(MethodGenericSam.class.getName(), null));
		assertFalse(ReflectionUtil.isFunctionalInterface(ClasspathGenericSam.class.getName()));
		assertNotNull(
				ReflectionUtil.exactSam(ClasspathGenericSam.class.getName(), null),
				"the preferlambda clean file's genericSam() case is only silent for the right reason while this loads"
		);
	}

	@Test
	public void testIsFunctionalInterfaceFalseMultipleMethods() {
		assertFalse(ReflectionUtil.isFunctionalInterface("java.util.List"));
		assertFalse(ReflectionUtil.isFunctionalInterface(TwoNamedSam.class.getName()));
	}

	@Test
	public void testIsFunctionalInterfaceFalseNoAbstractMethods() {
		assertFalse(ReflectionUtil.isFunctionalInterface("java.io.Serializable"));
	}

	@Test
	public void testIsFunctionalInterfaceFalseNotInterface() {
		assertFalse(ReflectionUtil.isFunctionalInterface("java.lang.String"));
	}

	@Test
	public void testIsFunctionalInterfaceFalseUnknownClass() {
		assertFalse(ReflectionUtil.isFunctionalInterface("com.nonexistent.FakeClass"));
	}

	@MethodSource("functionalDiamondProvider")
	@ParameterizedTest
	public void testIsFunctionalInterfaceOnADiamond(@Nonnull String fqcn) {
		assertTrue(ReflectionUtil.isFunctionalInterface(fqcn));
	}

	/**
	 * An abstract bridge named like the method it bridges, the shape a non-javac compiler writes.
	 * javac accepts a lambda for it, measured on JDK 21 with only a warning that the method
	 * implemented is a bridge, so the bridge folds into the narrower method like any other half.
	 */
	@Test
	public void testIsFunctionalInterfaceOnASameNameAbstractBridge(@TempDir Path dir) throws Exception {
		final var api = defineWithForgedMethodFlag(
				dir,
				"InputSameNameBridgeApi",
				ACC_BRIDGE,
				Set.of("bridgedM"),
				text -> "bridgedM".equals(text) ? "m" : text
		);
		var bridges = 0;
		var listed = 0;
		for (var method : api.getMethods()) {
			if ("m".equals(method.getName())) {
				++listed;
				if (method.isBridge())
					++bridges;
			}
		}
		assertEquals(2, listed, "getMethods() must list the bridge beside the method it bridges");
		assertEquals(1, bridges);
		assertTrue(ReflectionUtil.isFunctionalInterface(api.getName()));
		assertEquals(
				new ExactMethod(List.of(), "java.lang.String", false), ReflectionUtil.exactSam(api.getName(), null)
		);
	}

	@ParameterizedTest
	@ValueSource(
			classes = {CloneSam.class, EqualsStringSam.class, NonSealedSamChild.class, NumberBoundListSinkSam.class}
	)
	public void testIsFunctionalInterfaceOnASingleCandidate(@Nonnull Class<?> clazz) {
		assertTrue(ReflectionUtil.isFunctionalInterface(clazz.getName()));
	}

	@MethodSource("refusedDiamondProvider")
	@ParameterizedTest
	public void testIsFunctionalInterfaceRefusesADiamond(@Nonnull String fqcn) {
		assertFalse(ReflectionUtil.isFunctionalInterface(fqcn));
	}

	/**
	 * The dimension ceiling on a ranked <em>return</em>, where the stale-signature rows walk it on a
	 * parameter. It is the fold that refuses, not the key cap: a 256-deep {@link String} key is far
	 * shorter than {@link ProvenTypes#MAX_KEY_LENGTH}, so the pair differs in nothing but depth. The
	 * descriptor stays legal because the class-file format caps a descriptor's dimensions too
	 * (JVMS 4.4.1), so only the Signature is forged.
	 */
	@Test
	public void testIsFunctionalInterfaceRefusesAnOverDeepReturnArray(@TempDir Path dir) throws Exception {
		final var written = "()Ljava/util/Map<Ljava/lang/String;*>;";
		final var fits = defineForgedDiamond(
				dir,
				"UO0",
				"InputForgeDiamond",
				"InputMapKeyForge",
				"InputObjectForge",
				Map.of(
						"()Ljava/util/Map;",
						"()[Ljava/util/Map;",
						written,
						"()" + "[".repeat(255) + "Ljava/lang/String;"
				)
		);
		final var over = defineForgedDiamond(
				dir,
				"UO1",
				"InputForgeDiamond",
				"InputMapKeyForge",
				"InputObjectForge",
				Map.of(
						"()Ljava/util/Map;",
						"()[Ljava/util/Map;",
						written,
						"()" + "[".repeat(256) + "Ljava/lang/String;"
				)
		);
		assertEquals(2, abstractMethodsNamed(fits, "m"));
		assertEquals(2, abstractMethodsNamed(over, "m"));
		assertTrue(ReflectionUtil.isFunctionalInterface(fits.getName()));
		assertEquals(
				new ExactMethod(List.of(), "java.lang.String" + "[]".repeat(255), false),
				ReflectionUtil.exactSam(fits.getName(), null)
		);
		assertFalse(ReflectionUtil.isFunctionalInterface(over.getName()));
		assertNull(ReflectionUtil.exactSam(over.getName(), null));
	}

	@ParameterizedTest
	@ValueSource(classes = {EqualsObjectOnly.class, HashCodeObjectOnly.class, SealedSam.class})
	public void testIsFunctionalInterfaceRefusesASingleCandidate(@Nonnull Class<?> clazz) {
		assertFalse(ReflectionUtil.isFunctionalInterface(clazz.getName()));
	}

	@Test
	public void testIsFunctionalInterfaceTrue() {
		assertTrue(ReflectionUtil.isFunctionalInterface("java.lang.Runnable"));
		assertTrue(ReflectionUtil.isFunctionalInterface("java.util.Comparator"));
		assertTrue(ReflectionUtil.isFunctionalInterface("java.util.function.Function"));
		assertTrue(ReflectionUtil.isFunctionalInterface("java.util.function.Supplier"));
	}

	@Test
	public void testIsFunctionalInterfaceWithAMalformedMethodSignature(@TempDir Path dir) throws Exception {
		final var compiled = ToolProvider.getSystemJavaCompiler().run(
				null,
				null,
				null,
				"-d",
				dir.toString(),
				LINKAGE_PROBE_SOURCES.resolve("InputMalformedSamSignatureApi.java").toString()
		);
		assertEquals(0, compiled);

		final var text = new String(
				Files.readAllBytes(dir.resolve("com/etk2000/checkstyle/InputMalformedSamSignatureApi.class")),
				StandardCharsets.ISO_8859_1
		);
		final var written = utf8Constant(SAM_LIST_PARAMETER_SIGNATURE);
		assertTrue(text.contains(written), "javac no longer writes the signature this rewrites");

		final var api = MethodHandles.lookup().defineClass(
				text.replace(written, utf8Constant(MALFORMED_SAM_PARAMETER_SIGNATURE)).getBytes(
						StandardCharsets.ISO_8859_1
				)
		);
		assertTrue(ReflectionUtil.hasMethod(api.getName(), "pick"), "getMethods() must still read the probe");
		assertFalse(ReflectionUtil.isFunctionalInterface(api.getName()));
		assertNull(ReflectionUtil.exactSam(api.getName(), null));
		assertNull(ReflectionUtil.exactMethods(api.getName(), "pick", 1, null, false, true, null));
	}

	@ParameterizedTest
	@ValueSource(strings = {
			"com.etk2000.checkstyle.ReflectionUtilTest$PlainInner",
			"com.etk2000.checkstyle.ReflectionUtilTest$TwoLevelOuter$TwoLevelMid$TwoLevelLeaf",
			"java.util.HashMap$Node",
			"java.util.Map$Entry",
			"java.lang.String",
			"com.nonexistent.FakeClass"
	})
	public void testIsInnerClassOfGenericFalse(@Nonnull String fqcn) {
		assertFalse(ReflectionUtil.isInnerClassOfGeneric(fqcn));
	}

	@ParameterizedTest
	@ValueSource(strings = {
			"com.etk2000.checkstyle.ReflectionUtilTest$OuterBox$Item",
			"com.etk2000.checkstyle.ReflectionUtilTest$OuterBox$Item$Part",
			"java.util.ArrayList$Itr"
	})
	public void testIsInnerClassOfGenericTrue(@Nonnull String fqcn) {
		assertTrue(ReflectionUtil.isInnerClassOfGeneric(fqcn));
	}

	@Test
	public void testIsInnerClassOfGenericWithAnAbsentEnclosingClass(@TempDir Path dir) throws Exception {
		final var compiled = ToolProvider.getSystemJavaCompiler().run(
				null,
				null,
				null,
				"-d",
				dir.toString(),
				LINKAGE_PROBE_SOURCES.resolve("InputLinkageProbeGenericOuter.java").toString()
		);
		assertEquals(0, compiled);

		final var inner = MethodHandles.lookup().defineClass(
				Files.readAllBytes(dir.resolve("com/etk2000/checkstyle/InputLinkageProbeGenericOuter$Inner.class"))
		);
		assertTrue(ReflectionUtil.isInnerClassOfGeneric(inner.getName()));
	}

	@Test
	public void testIsResolvableClassResolvable() {
		assertTrue(ReflectionUtil.isResolvableClass("java.lang.String"));
		assertTrue(ReflectionUtil.isResolvableClass("java.util.Map"));
	}

	@Test
	public void testIsResolvableClassUnresolvable() {
		assertFalse(ReflectionUtil.isResolvableClass("com.etk2000.checkstyle.NoSuchClass"));
		assertFalse(ReflectionUtil.isResolvableClass("totally.bogus.Type"));
	}

	@Test
	public void testKeyCapKeepsNoSuppressedException() {
		OversizedKeyException.INSTANCE.addSuppressed(new IllegalStateException());
		assertEquals(0, OversizedKeyException.INSTANCE.getSuppressed().length);
	}

	@Test
	public void testKeyCapThrowsAStacklessException() {
		assertEquals(0, OversizedKeyException.INSTANCE.getStackTrace().length);
	}

	/** A shared interface the nearest shared class lacks makes the bound an intersection, which no one class is. */
	@CsvSource(delimiter = '|', nullValues = "null", value = {
			"java.lang.RuntimeException | java.lang.IllegalArgumentException, java.lang.IllegalStateException",
			"java.lang.RuntimeException | java.lang.IllegalArgumentException, java.lang.IllegalStateException, java.lang.ArithmeticException",
			"java.lang.Exception | java.io.IOException, java.sql.SQLException",
			"java.lang.IllegalStateException | java.lang.IllegalStateException",
			"null | com.etk2000.checkstyle.testhelpers.ClasspathMarkedFailureA, com.etk2000.checkstyle.testhelpers.ClasspathMarkedFailureB",
			"null | java.lang.IllegalStateException, com.nonexistent.Gone",
			"null | java.util.ArrayList, java.util.LinkedList"
	})
	@ParameterizedTest
	public void testLeastUpperBound(@Nullable String expected, @Nonnull String fqcns) {
		assertEquals(expected, ReflectionUtil.leastUpperBound(List.of(fqcns.split(", "))));
	}

	@Test
	public void testLeastUpperBoundOfNothing() {
		assertNull(ReflectionUtil.leastUpperBound(List.of()));
	}

	/**
	 * The {@code MixedBoundTriple [Gone, Gone]} row reaches the half that fits only past one that
	 * does not while a host lists the {@code Object}-erased half first; {@code getMethods()} promises
	 * no order, so the premise is asserted rather than assumed.
	 */
	@Test
	public void testMixedBoundTripleListsAnUnfittingHalfFirst() {
		var unfittingFirst = false;
		for (var diamond : List.of(MixedBoundTripleDiamond.class, MixedBoundTripleReversedDiamond.class)) {
			final var declaring = new ArrayList<Class<?>>();
			for (var method : diamond.getMethods()) {
				if ("m".equals(method.getName()))
					declaring.add(method.getDeclaringClass());
			}
			unfittingFirst = unfittingFirst
					|| declaring.indexOf(ClasspathBoxSam.class) < declaring.indexOf(NumberBoxSam.class);
		}
		assertTrue(unfittingFirst);
	}

	@Test
	public void testParameterAcceptsTypeCandidateRejects() {
		assertTrue(ReflectionUtil.parameterAcceptsType(
				"java.io.PrintStream", "println", 1, 0, "java.util.ArrayList", "java.util.List"
		));
	}

	@Test
	public void testParameterAcceptsTypeConstructor() {
		assertTrue(ReflectionUtil.parameterAcceptsType(
				"java.util.ArrayList", "new", 1, 0, "java.util.ArrayList", "java.util.List"
		));
	}

	@Test
	public void testParameterAcceptsTypeIndexPastArity() {
		assertFalse(ReflectionUtil.parameterAcceptsType(
				"java.io.PrintStream", "println", 1, 3, "java.util.ArrayList", "java.util.List"
		));
	}

	@Test
	public void testParameterAcceptsTypeNoCandidate() {
		assertFalse(ReflectionUtil.parameterAcceptsType(
				"java.io.PrintStream", "notAMethod", 1, 0, "java.util.ArrayList", "java.util.List"
		));
	}

	@Test
	public void testParameterAcceptsTypeUnknownClass() {
		assertFalse(ReflectionUtil.parameterAcceptsType(
				"does.not.Exist", "println", 1, 0, "java.util.ArrayList", "java.util.List"
		));
		assertFalse(ReflectionUtil.parameterAcceptsType(
				"java.io.PrintStream", "println", 1, 0, "does.not.Exist", "java.util.List"
		));
	}

	/**
	 * A protected or package-private overload taking the concrete type is the one a call from a
	 * subclass or the package binds to, so widening the argument moves the call off it, through an
	 * inheriting subclass and for a constructor alike. With only a public overload the call stays.
	 */
	@CsvSource(delimiter = '|', value = {
			"true  | ClasspathNonPublicCollectionOverloads     | add",
			"false | ClasspathNonPublicCollectionOverloads     | pack",
			"false | ClasspathNonPublicCollectionOverloads     | put",
			"false | ClasspathNonPublicCollectionOverloads     | new",
			"false | ClasspathNonPublicCollectionOverloads$Sub | put"
	})
	@ParameterizedTest
	public void testParameterAcceptsTypeWeighsNonPublicOverloads(
			boolean expected, @Nonnull String simpleName, @Nonnull String methodName
	) {
		final var fqcn = "com.etk2000.checkstyle.testhelpers." + simpleName;
		assertEquals(
				expected,
				ReflectionUtil.parameterAcceptsType(fqcn, methodName, 1, 0, "java.util.ArrayList", "java.util.List")
		);
	}

	@Test
	public void testParameterAcceptsTypeWidenedRejected() {
		assertFalse(ReflectionUtil.parameterAcceptsType(
				"java.util.Collections", "unmodifiableSortedSet", 1, 0, "java.util.TreeSet", "java.util.Set"
		));
	}

	@Test
	public void testParameterAcceptsTypeWithAnUnreadableDeclaredMethod(@TempDir Path dir) throws Exception {
		final var probe = "InputLinkageProbeProtectedOverloadApi";
		compileProbes(dir, "InputLinkageProbeMissing", probe);
		final var api = MethodHandles.lookup().defineClass(
				rewriteUtf8(probeBytes(dir, probe), renaming(Map.of(probe, probe + "Widened")))
		);
		assertFalse(ReflectionUtil.hasUnreadableMembers(api.getName()), "getMethods() must still read the probe");
		assertFalse(
				ReflectionUtil.parameterAcceptsType(
						api.getName(), "pick", 1, 0, "java.util.ArrayList", "java.util.List"
				)
		);
	}

	@Test
	public void testReadsExecutables() {
		assertTrue(ReflectionUtil.readsExecutables("java.util.Formatter", true));
		assertTrue(ReflectionUtil.readsExecutables("java.net.URLEncoder", false));
	}

	@Test
	public void testReadsExecutablesUnknownClass() {
		assertFalse(ReflectionUtil.readsExecutables("does.not.Exist", true));
		assertFalse(ReflectionUtil.readsExecutables("does.not.Exist", false));
	}

	@Test
	public void testReadsExecutablesWithUnreadableMembers(@TempDir Path dir) throws Exception {
		final var probe = "InputLinkageProbeUnreadableEncoderApi";
		compileProbes(dir, "InputLinkageProbeMissing", probe);
		final var api = MethodHandles.lookup().defineClass(
				rewriteUtf8(probeBytes(dir, probe), renaming(Map.of(probe, probe + "Reads")))
		);
		assertFalse(ReflectionUtil.readsExecutables(api.getName(), true));
		assertFalse(ReflectionUtil.readsExecutables(api.getName(), false));
	}

	@Test
	public void testReadsExecutablesWithUnreadableMethodsOnly(@TempDir Path dir) throws Exception {
		final var probe = "InputLinkageProbeUnreadableSamApi";
		compileProbes(dir, "InputLinkageProbeMissing", probe);
		final var api = MethodHandles.lookup().defineClass(
				rewriteUtf8(probeBytes(dir, probe), renaming(Map.of(probe, probe + "Reads")))
		);
		assertTrue(ReflectionUtil.readsExecutables(api.getName(), true));
		assertFalse(ReflectionUtil.readsExecutables(api.getName(), false));
	}

	@Test
	public void testResolveClassNameAlreadyQualified() {
		assertEquals(
				"java.util.List",
				ReflectionUtil.resolveClassName("java.util.List", null, Set.of())
		);
	}

	@Test
	public void testResolveClassNameEmpty() {
		assertNull(ReflectionUtil.resolveClassName("", null, Set.of()));
	}

	@Test
	public void testResolveClassNameExplicitImport() {
		assertEquals(
				"java.util.Collections",
				ReflectionUtil.resolveClassName("Collections", null, Set.of("java.util.Collections"))
		);
	}

	@Test
	public void testResolveClassNameJavaLangFallback() {
		assertEquals("java.lang.String", ReflectionUtil.resolveClassName("String", null, Set.of()));
		assertEquals("java.lang.Integer", ReflectionUtil.resolveClassName("Integer", null, Set.of()));
	}

	@ParameterizedTest
	@ValueSource(strings = {
			"String[]",
			"String[][]",
			"int[]",
			"int[][]",
			"java.lang.String[]",
			"java.util.List[][]"
	})
	public void testResolveClassNameRejectsArrayTypes(@Nonnull String typeName) {
		assertNull(ReflectionUtil.resolveClassName(typeName, null, Set.of()));
	}

	@Test
	public void testResolveClassNameSamePackage() {
		assertEquals(
				"java.util.List",
				ReflectionUtil.resolveClassName("List", "java.util", Set.of())
		);
	}

	@Test
	public void testResolveClassNameUnresolvable() {
		assertNull(ReflectionUtil.resolveClassName("NonexistentClass", null, Set.of()));
	}

	@Test
	public void testResolveClassNameWildcardImport() {
		assertEquals(
				"java.util.Collections",
				ReflectionUtil.resolveClassName("Collections", null, Set.of("java.util.*"))
		);
	}

	@Test
	public void testResolveClassNameWildcardImportMissesFallsThroughToJavaLang() {
		assertEquals(
				"java.lang.String",
				ReflectionUtil.resolveClassName("String", null, Set.of("com.bogus.*"))
		);
	}

	@Test
	public void testReturnsPlainTypeMissingMethod() {
		assertFalse(ReflectionUtil.returnsPlainType("java.lang.String", "noSuchMethod", 1));
	}

	@Test
	public void testReturnsPlainTypeNonGeneric() {
		assertTrue(ReflectionUtil.returnsPlainType("java.lang.String", "valueOf", 1));
	}

	@Test
	public void testReturnsPlainTypeParameterizedReturn() {
		assertFalse(ReflectionUtil.returnsPlainType("java.util.List", "of", 1));
	}

	@Test
	public void testReturnsPlainTypeTypeVariableReturn() {
		assertFalse(ReflectionUtil.returnsPlainType("java.util.Objects", "requireNonNull", 1));
	}

	@Test
	public void testReturnsPlainTypeUnknownClass() {
		assertFalse(ReflectionUtil.returnsPlainType("com.nonexistent.FakeClass", "valueOf", 1));
	}

	@Test
	public void testReturnsTheSameTypeAbsentOnTheInterface() {
		assertFalse(ReflectionUtil.returnsTheSameType(
				"java.util.Vector", "java.util.List", "indexOf", 2
		));
	}

	@Test
	public void testReturnsTheSameTypeCovariantReturnDiffers() {
		assertFalse(ReflectionUtil.returnsTheSameType(
				"java.util.concurrent.ConcurrentHashMap", "java.util.Map", "keySet", 0
		));
	}

	@Test
	public void testReturnsTheSameTypeMatchesPerOverload() {
		assertTrue(ReflectionUtil.returnsTheSameType(
				"java.util.ArrayList", "java.util.List", "remove", 1
		));
	}

	@Test
	public void testReturnsTheSameTypeNoSuchMethod() {
		assertFalse(ReflectionUtil.returnsTheSameType(
				"java.util.ArrayList", "java.util.List", "ensureCapacity", 1
		));
	}

	/** A flag javac never writes alone, forged onto an overload {@code StringEcho} lacks. */
	@CsvSource({
			"Bridge, 64, false, true",
			"Synthetic, 4096, true, false"
	})
	@ParameterizedTest
	public void testReturnsTheSameTypeReadsAForgedFlag(
			@Nonnull String variant,
			int flag,
			boolean asConcrete,
			boolean asInterface,
			@Nonnull @TempDir Path dir
	) throws Exception {
		final var probe = "InputSelectableFlagApi";
		final var forged =
				defineWithForgedMethodFlag(dir, probe, flag, Set.of("m"), renaming(Map.of(probe, probe + variant)));
		final var plain = defineRewritten(dir, probe, renaming(Map.of(probe, probe + variant + "Plain")));
		final var flagged = forged.getMethod("m", Integer.class);
		assertEquals(flag == ACC_BRIDGE, flagged.isBridge());
		assertEquals(flag == ACC_SYNTHETIC, flagged.isSynthetic());
		assertEquals(2, forged.getMethods().length);
		assertFalse(ReflectionUtil.returnsTheSameType(plain.getName(), StringEcho.class.getName(), "m", 1));
		assertTrue(ReflectionUtil.returnsTheSameType(plain.getName(), plain.getName(), "m", 1));
		assertEquals(
				asConcrete, ReflectionUtil.returnsTheSameType(forged.getName(), StringEcho.class.getName(), "m", 1)
		);
		assertEquals(asInterface, ReflectionUtil.returnsTheSameType(plain.getName(), forged.getName(), "m", 1));
	}

	@Test
	public void testReturnsTheSameTypeSimpleMatch() {
		assertTrue(ReflectionUtil.returnsTheSameType("java.util.ArrayList", "java.util.List", "add", 1));
		assertTrue(ReflectionUtil.returnsTheSameType("java.util.ArrayList", "java.util.List", "size", 0));
	}

	@Test
	public void testReturnsTheSameTypeSkipsAJavacBridge() throws NoSuchMethodException {
		final var bridge = BridgedEcho.class.getMethod("m");
		assertEquals(String.class, bridge.getReturnType());
		var bridges = 0;
		for (var method : BridgedEcho.class.getMethods()) {
			if ("m".equals(method.getName()) && method.isBridge() && method.isSynthetic())
				++bridges;
		}
		assertEquals(1, bridges);
		assertTrue(
				ReflectionUtil.returnsTheSameType(
						BridgedEcho.class.getName(), StringSupplierEcho.class.getName(), "m", 0
				)
		);
	}

	@Test
	public void testReturnsTheSameTypeStaticOverloads() throws NoSuchMethodException {
		assertTrue(Modifier.isStatic(StaticIntegerEcho.class.getMethod("m", Integer.class).getModifiers()));
		final var instance = InstanceIntegerOverloadEcho.class.getName();
		assertFalse(ReflectionUtil.returnsTheSameType(instance, StringEcho.class.getName(), "m", 1));
		assertTrue(ReflectionUtil.returnsTheSameType(instance, instance, "m", 1));
		assertFalse(
				ReflectionUtil.returnsTheSameType(
						StaticIntegerOverloadEcho.class.getName(), StringEcho.class.getName(), "m", 1
				)
		);
		assertFalse(ReflectionUtil.returnsTheSameType(instance, StaticIntegerEcho.class.getName(), "m", 1));
		assertFalse(
				ReflectionUtil.returnsTheSameType(StaticIntegerEcho.class.getName(), StringEcho.class.getName(), "m", 1)
		);
		final var staticOverload = StaticIntegerOverloadEcho.class.getName();
		assertFalse(ReflectionUtil.returnsTheSameType(staticOverload, staticOverload, "m", 1));
		final var objectEcho = ObjectEcho.class.getName();
		assertTrue(ReflectionUtil.returnsTheSameType(objectEcho, objectEcho, "m", 1));
		assertFalse(ReflectionUtil.returnsTheSameType(StaticNarrowerOverloadEcho.class.getName(), objectEcho, "m", 1));
	}

	@Test
	public void testReturnsTheSameTypeUnknownClass() {
		assertFalse(ReflectionUtil.returnsTheSameType("does.not.Exist", "java.util.List", "add", 1));
		assertFalse(ReflectionUtil.returnsTheSameType("java.util.ArrayList", "does.not.Exist", "add", 1));
	}

	/**
	 * {@code ClasspathScopeBase} declares one field per visibility, static and instance; the other
	 * package is the preferimport fixtures', and an empty package is the default one.
	 */
	@CsvSource({
			"ClasspathScopeBase, Float, com.etk2000.checkstyle.inputs.preferimport, false, true",
			"ClasspathScopeBase, Float, com.etk2000.checkstyle.testhelpers, false, true",
			"ClasspathScopeBase, Float, , false, true",
			"ClasspathScopeBase, Integer, com.etk2000.checkstyle.inputs.preferimport, false, true",
			"ClasspathScopeBase, Integer, com.etk2000.checkstyle.testhelpers, false, true",
			"ClasspathScopeBase, Integer, , false, true",
			"ClasspathScopeBase, Short, com.etk2000.checkstyle.inputs.preferimport, false, false",
			"ClasspathScopeBase, Short, com.etk2000.checkstyle.testhelpers, false, true",
			"ClasspathScopeBase, Short, , false, false",
			"ClasspathScopeBase, Double, com.etk2000.checkstyle.inputs.preferimport, false, false",
			"ClasspathScopeBase, Double, com.etk2000.checkstyle.testhelpers, false, false",
			"ClasspathScopeBase, Double, , false, false",
			"ClasspathScopeBase, Boolean, com.etk2000.checkstyle.inputs.preferimport, false, true",
			"ClasspathScopeBase, Boolean, com.etk2000.checkstyle.testhelpers, false, true",
			"ClasspathScopeBase, Boolean, , false, true",
			"ClasspathScopeBase, Long, com.etk2000.checkstyle.inputs.preferimport, false, true",
			"ClasspathScopeBase, Long, com.etk2000.checkstyle.testhelpers, false, true",
			"ClasspathScopeBase, Long, , false, true",
			"ClasspathScopeBase, Byte, com.etk2000.checkstyle.inputs.preferimport, false, false",
			"ClasspathScopeBase, Byte, com.etk2000.checkstyle.testhelpers, false, true",
			"ClasspathScopeBase, Byte, , false, false",
			"ClasspathScopeBase, Character, com.etk2000.checkstyle.inputs.preferimport, false, false",
			"ClasspathScopeBase, Character, com.etk2000.checkstyle.testhelpers, false, false",
			"ClasspathScopeBase, Character, , false, false",
			"ClasspathScopeBase, Float, com.etk2000.checkstyle.inputs.preferimport, true, false",
			"ClasspathScopeBase, Float, com.etk2000.checkstyle.testhelpers, true, false",
			"ClasspathScopeBase, Float, , true, false",
			"ClasspathScopeBase, Integer, com.etk2000.checkstyle.inputs.preferimport, true, false",
			"ClasspathScopeBase, Integer, com.etk2000.checkstyle.testhelpers, true, false",
			"ClasspathScopeBase, Integer, , true, false",
			"ClasspathScopeBase, Short, com.etk2000.checkstyle.inputs.preferimport, true, false",
			"ClasspathScopeBase, Short, com.etk2000.checkstyle.testhelpers, true, false",
			"ClasspathScopeBase, Short, , true, false",
			"ClasspathScopeBase, Double, com.etk2000.checkstyle.inputs.preferimport, true, false",
			"ClasspathScopeBase, Double, com.etk2000.checkstyle.testhelpers, true, false",
			"ClasspathScopeBase, Double, , true, false",
			"ClasspathScopeBase, Boolean, com.etk2000.checkstyle.inputs.preferimport, true, true",
			"ClasspathScopeBase, Boolean, com.etk2000.checkstyle.testhelpers, true, true",
			"ClasspathScopeBase, Boolean, , true, true",
			"ClasspathScopeBase, Long, com.etk2000.checkstyle.inputs.preferimport, true, false",
			"ClasspathScopeBase, Long, com.etk2000.checkstyle.testhelpers, true, true",
			"ClasspathScopeBase, Long, , true, false",
			"ClasspathScopeBase, Byte, com.etk2000.checkstyle.inputs.preferimport, true, false",
			"ClasspathScopeBase, Byte, com.etk2000.checkstyle.testhelpers, true, true",
			"ClasspathScopeBase, Byte, , true, false",
			"ClasspathScopeBase, Character, com.etk2000.checkstyle.inputs.preferimport, true, false",
			"ClasspathScopeBase, Character, com.etk2000.checkstyle.testhelpers, true, false",
			"ClasspathScopeBase, Character, , true, false",
			"ClasspathScopeBase, Thread, com.etk2000.checkstyle.inputs.preferimport, false, false",
			"ClasspathScopeBase, Thread, com.etk2000.checkstyle.inputs.preferimport, true, false",
			"ClasspathScopeMiddle, Integer, com.etk2000.checkstyle.inputs.preferimport, false, true",
			"ClasspathScopeMiddle, Short, com.etk2000.checkstyle.testhelpers, false, true",
			"ClasspathScopeMiddle, Short, com.etk2000.checkstyle.inputs.preferimport, false, false",
			"ClasspathScopeMiddle, Double, com.etk2000.checkstyle.testhelpers, false, false",
			"ClasspathScopeMiddle, Boolean, com.etk2000.checkstyle.inputs.preferimport, true, true",
			"ClasspathScopeMiddle, Long, com.etk2000.checkstyle.testhelpers, true, true",
			"ClasspathScopeMiddle, Long, com.etk2000.checkstyle.inputs.preferimport, true, false",
			"ClasspathScopeMiddle, Byte, com.etk2000.checkstyle.testhelpers, true, true",
			"ClasspathScopeConstants, System, com.etk2000.checkstyle.inputs.preferimport, false, true",
			"ClasspathScopeConstants, System, com.etk2000.checkstyle.inputs.preferimport, true, true",
			"ClasspathScopeGenericBase, String, com.etk2000.checkstyle.inputs.preferimport, false, true",
			"ClasspathScopeOuter.Inner, Thread, com.etk2000.checkstyle.inputs.preferimport, false, true",
			"ClasspathScopeOuter.Inner, Thread, com.etk2000.checkstyle.inputs.preferimport, true, false",
			"ClasspathScopeOuter.Inner, Runtime, com.etk2000.checkstyle.inputs.preferimport, true, true"
	})
	@ParameterizedTest
	public void testSeesFieldOfTestHelper(
			@Nonnull String simpleName,
			@Nonnull String fieldName,
			@Nullable String fromPackage,
			boolean staticImport,
			boolean expected
	) {
		assertEquals(
				expected,
				ReflectionUtil.seesField(
						"com.etk2000.checkstyle.testhelpers." + simpleName, fieldName, fromPackage, staticImport
				)
		);
	}

	@CsvSource({
			"java.util.ArrayList, modCount, false, true",
			"java.lang.Integer, value, false, false",
			"java.lang.Integer, MAX_VALUE, true, true",
			"javax.swing.text.StyleConstants, TabSet, true, true",
			"java.lang.Math, Integer, true, false"
	})
	@ParameterizedTest
	public void testSeesFieldOnJdkClasses(
			@Nonnull String fqcn, @Nonnull String fieldName, boolean staticImport, boolean expected
	) {
		assertEquals(
				expected,
				ReflectionUtil.seesField(fqcn, fieldName, "com.etk2000.checkstyle.inputs.preferimport", staticImport)
		);
	}

	@ParameterizedTest
	@ValueSource(booleans = {false, true})
	public void testSeesFieldReadsAPublicFieldBeforeAnUnreadableOne(
			boolean staticImport, @Nonnull @TempDir Path dir
	) throws Exception {
		defineLinkageProbes(dir);
		assertEquals(
				Boolean.TRUE,
				ReflectionUtil.seesField(
						"com.etk2000.checkstyle.InputLinkageProbeFieldTypeHolder",
						"Integer",
						"com.etk2000.checkstyle.inputs.preferimport",
						staticImport
				)
		);
	}

	@ParameterizedTest
	@ValueSource(booleans = {false, true})
	public void testSeesFieldUnloadableClassIsUnknown(boolean staticImport) {
		assertNull(
				ReflectionUtil.seesField(
						"com.unknown.Missing", "Integer", "com.etk2000.checkstyle.inputs.preferimport", staticImport
				)
		);
	}

	@CsvSource({
			"UUID, false",
			"UUID, true",
			"Absent, false",
			"Absent, true"
	})
	@ParameterizedTest
	public void testSeesFieldWithAnUnreadableFieldType(
			@Nonnull String fieldName, boolean staticImport, @Nonnull @TempDir Path dir
	) throws Exception {
		defineLinkageProbes(dir);
		assertNull(
				ReflectionUtil.seesField(
						"com.etk2000.checkstyle.InputLinkageProbeFieldTypeHolder",
						fieldName,
						"com.etk2000.checkstyle.inputs.preferimport",
						staticImport
				)
		);
	}

	/** Rows W65 and W66 forge opposite halves, so the fold meets the forged one first in one and second in the other. */
	@Test
	public void testSelectSamForgedWildcardOrderReachesBothFirsts(@TempDir Path dir) throws Exception {
		final var wild = "InputWildListPickForge";
		final var lower = wildListForge("-Ljava/lang/Integer;");
		final var forgedFirst = defineForgedDiamond(dir, "WF65", "InputForgeDiamond", wild, wild, lower, Map.of());
		final var forgedSecond = defineForgedDiamond(dir, "WF66", "InputForgeDiamond", wild, wild, Map.of(), lower);
		assertEquals(forgedFirst.getInterfaces()[0], forgedFirst.getMethods()[0].getDeclaringClass());
		assertEquals(forgedSecond.getInterfaces()[0], forgedSecond.getMethods()[0].getDeclaringClass());
	}

	@MethodSource("forgedRefusedDiamondProvider")
	@ParameterizedTest
	public void testSelectSamOnAForgedRefusedDiamond(
			@Nonnull String variant,
			@Nonnull String half,
			@Nonnull String other,
			@Nonnull Map<String, String> forges,
			@Nonnull String forgedReturn,
			@Nonnull @TempDir Path dir
	) throws Exception {
		final var diamond = defineForgedDiamond(dir, variant, "InputForgeDiamond", half, other, forges);
		assertEquals(forgedReturn, diamond.getInterfaces()[0].getMethod("m").getGenericReturnType().getTypeName());
		assertEquals(2, abstractMethodsNamed(diamond, "m"));
		assertFalse(ReflectionUtil.isFunctionalInterface(diamond.getName()));
		assertNull(ReflectionUtil.exactSam(diamond.getName(), null));
	}

	@MethodSource("forgedTripleWildcardDiamondProvider")
	@ParameterizedTest
	public void testSelectSamOnAForgedTripleWildcardDiamond(
			@Nonnull String variant,
			@Nonnull String forge,
			@Nonnull List<Map<String, String>> forges,
			@Nullable ExactMethod expected,
			@Nonnull @TempDir Path dir
	) throws Exception {
		final var diamond = defineForgedTriple(dir, variant, forge, forges);
		assertEquals(3, abstractMethodsNamed(diamond, "pick"));
		assertEquals(expected != null, ReflectionUtil.isFunctionalInterface(diamond.getName()));
		assertEquals(expected, ReflectionUtil.exactSam(diamond.getName(), null));
	}

	@MethodSource("forgedWildcardDiamondProvider")
	@ParameterizedTest
	public void testSelectSamOnAForgedWildcardDiamond(
			@Nonnull String variant,
			@Nonnull String template,
			@Nonnull String half,
			@Nonnull Map<String, String> halfForges,
			@Nonnull String other,
			@Nonnull Map<String, String> otherForges,
			@Nullable List<String> typeArguments,
			@Nullable ExactMethod expected,
			@Nonnull @TempDir Path dir
	) throws Exception {
		final var diamond = defineForgedDiamond(dir, variant, template, half, other, halfForges, otherForges);
		assertEquals(2, abstractMethodsNamed(diamond, "pick"));
		assertEquals(
				ReflectionUtil.exactSam(diamond.getName(), null) != null,
				ReflectionUtil.isFunctionalInterface(diamond.getName())
		);
		assertEquals(expected, ReflectionUtil.exactSam(diamond.getName(), typeArguments));
	}

	@MethodSource("unforgedSignatureProvider")
	@ParameterizedTest
	public void testSelectSamOnAnUnforgedSignatureDiamond(
			@Nonnull String variant,
			@Nonnull String half,
			@Nonnull List<String> parameters,
			@Nonnull String returnType,
			@Nonnull @TempDir Path dir
	) throws Exception {
		final var diamond = defineForgedDiamond(dir, variant, "InputForgeDiamond", half, half, Map.of());
		assertEquals(2, abstractMethodsNamed(diamond, "pick"));
		assertTrue(ReflectionUtil.isFunctionalInterface(diamond.getName()));
		assertEquals(new ExactMethod(parameters, returnType, false), ReflectionUtil.exactSam(diamond.getName(), null));
	}

	@Test
	public void testSelectSamOnAnUnforgedStaleHalfDiamond(@TempDir Path dir) throws Exception {
		final var diamond = defineForgedDiamond(
				dir, "Z0", "InputForgeGenericDiamond", "InputStaleSamSignatureApi", "InputStringPickForge", Map.of()
		);
		assertEquals(2, abstractMethodsNamed(diamond, "pick"));
		assertTrue(ReflectionUtil.isFunctionalInterface(diamond.getName()));
		assertEquals(
				new ExactMethod(List.of("java.lang.String"), "java.lang.String", false),
				ReflectionUtil.exactSam(diamond.getName(), null)
		);
	}

	@MethodSource("unreadableWildcardBoundProvider")
	@ParameterizedTest
	public void testSelectSamOnAnUnreadableWildcardBound(
			@Nonnull String variant,
			@Nonnull Map<String, String> halfForges,
			@Nonnull Map<String, String> otherForges,
			@Nonnull Class<? extends Throwable> thrown,
			@Nonnull @TempDir Path dir
	) throws Exception {
		final var wild = "InputWildListPickForge";
		final var diamond = defineForgedDiamond(dir, variant, "InputForgeDiamond", wild, wild, halfForges, otherForges);
		assertEquals(2, abstractMethodsNamed(diamond, "pick"));
		final var parameter =
				(ParameterizedType) diamond.getInterfaces()[0].getMethods()[0].getGenericParameterTypes()[0];
		final var bound = (WildcardType) parameter.getActualTypeArguments()[0];
		assertThrows(
				thrown,
				() -> {
					bound.getUpperBounds();
					bound.getLowerBounds();
				}
		);
		assertFalse(ReflectionUtil.isFunctionalInterface(diamond.getName()));
		assertNull(ReflectionUtil.exactSam(diamond.getName(), null));
	}

	@Test
	public void testSelectSamRefusesAClassSignatureMissingItsHalves(@TempDir Path dir) throws Exception {
		final var diamond = "InputForgeGenericDiamond";
		final var half = "InputWildVarPickForge";
		final Map<String, String> none = Map.of();
		final var written =
				"Ljava/lang/Object;Lcom/etk2000/checkstyle/InputForgeGenericHalf<Ljava/lang/String;>;Lcom/etk2000/checkstyle/InputForgeOther;";
		final var unforged = defineForgedDiamond(dir, "CS1", diamond, half, half, none, none);
		final var forged = defineForgedDiamond(
				dir, "CS2", diamond, half, half, none, none, Map.of(written, "Ljava/lang/Object;Ljava/lang/Runnable;")
		);
		assertEquals(List.of(Runnable.class), List.of(forged.getGenericInterfaces()));
		assertEquals(2, abstractMethodsNamed(forged, "pick"));
		assertEquals(
				new ExactMethod(List.of("java.util.List"), "java.lang.String", false),
				ReflectionUtil.exactSam(unforged.getName(), null)
		);
		assertNull(ReflectionUtil.exactSam(forged.getName(), null));
		assertFalse(ReflectionUtil.isFunctionalInterface(forged.getName()));
	}

	@Test
	public void testSelectSamRefusesAKeySyntaxClassName(@TempDir Path dir) throws Exception {
		final var written = "(Ljava/lang/String;)Ljava/lang/String;";
		final var half = "InputStringPickForge";
		defineRewritten(dir, "InputObjectForge", renaming(Map.of("InputObjectForge", "AngleName")));
		for (var name : List.of("AngleName<x>", "AngleName*", "AngleName,x", "AngleName>")) {
			final var odd = defineRewritten(dir, "InputObjectForge", renaming(Map.of("InputObjectForge", name)));
			final var variant = "KS" + name.length() + name.charAt("AngleName".length());
			final var diamond = defineForgedDiamond(
					dir,
					variant,
					"InputForgeDiamond",
					half,
					half,
					Map.of(written, "(Lcom/etk2000/checkstyle/AngleName;)Ljava/lang/String;"),
					Map.of(written, "(L" + odd.getName().replace('.', '/') + ";)Ljava/lang/String;")
			);
			assertEquals(2, abstractMethodsNamed(diamond, "pick"));
			assertFalse(ReflectionUtil.isFunctionalInterface(diamond.getName()), name);
			assertNull(ReflectionUtil.exactSam(diamond.getName(), null), name);
			assertNull(ReflectionUtil.exactSam(diamond.getInterfaces()[1].getName(), null), name);
		}
	}

	@Test
	public void testSelectSamRefusesAnUndeclaredTypeVariable(@TempDir Path dir) throws Exception {
		final var wild = "InputWildListPickForge";
		final var diamond = defineForgedDiamond(
				dir, "UV1", "InputForgeDiamond", wild, wild, wildListForge("+TZ;"), wildListForge("+TZ;")
		);
		final var parameter =
				(ParameterizedType) diamond.getInterfaces()[0].getMethods()[0].getGenericParameterTypes()[0];
		assertNull(((WildcardType) parameter.getActualTypeArguments()[0]).getUpperBounds()[0]);
		assertFalse(ReflectionUtil.isFunctionalInterface(diamond.getName()));
		assertNull(ReflectionUtil.exactSam(diamond.getName(), null));

		final var bare = defineForged(
				dir, "InputStaleSamSignatureApi", "UV2", Map.of("(TT;)Ljava/lang/String;", "(TZ;)Ljava/lang/String;")
		);
		assertNull(bare.getMethods()[0].getGenericParameterTypes()[0]);
		assertFalse(ReflectionUtil.isFunctionalInterface(bare.getName()));
		assertNull(ReflectionUtil.exactSam(bare.getName(), null));
		assertNull(ReflectionUtil.exactMethods(bare.getName(), "pick", 1, null, false, true, null));

		final var argument = defineForged(dir, wild, "UV3", wildListForge("TZ;"));
		assertNull(
				((ParameterizedType) argument.getMethods()[0].getGenericParameterTypes()[0]).getActualTypeArguments()[0]
		);
		assertNull(ReflectionUtil.exactSam(argument.getName(), null));
		assertNull(ReflectionUtil.exactMethods(argument.getName(), "pick", 1, null, false, true, null));
	}

	@MethodSource("forgedSignatureProvider")
	@ParameterizedTest
	public void testSelectSamWithAForgedSignature(
			@Nonnull String variant,
			@Nonnull String half,
			@Nonnull String written,
			@Nonnull String forged,
			@Nonnull Class<? extends Throwable> thrown,
			boolean onReturn,
			@Nonnull @TempDir Path dir
	) throws Exception {
		final var diamond = defineForgedDiamond(dir, variant, "InputForgeDiamond", half, half, Map.of(written, forged));
		assertEquals(2, abstractMethodsNamed(diamond, "pick"));
		final var forgedMethod = diamond.getInterfaces()[0].getMethods()[0];
		assertThrows(thrown, onReturn ? forgedMethod::getGenericReturnType : forgedMethod::getGenericParameterTypes);
		assertFalse(ReflectionUtil.isFunctionalInterface(diamond.getName()));
		assertNull(ReflectionUtil.exactSam(diamond.getName(), null));
	}

	@MethodSource("staleHalfSignatureProvider")
	@ParameterizedTest
	public void testSelectSamWithAStaleHalfSignature(
			@Nonnull String variant,
			@Nonnull String template,
			@Nonnull String half,
			@Nonnull Map<String, String> halfForges,
			@Nonnull String other,
			@Nonnull Map<String, String> otherForges,
			@Nullable ExactMethod expected,
			@Nonnull @TempDir Path dir
	) throws Exception {
		final var diamond = defineForgedDiamond(dir, variant, template, half, other, halfForges, otherForges);
		final var halfFirst = !template.contains("OtherFirst");
		final var forgedMethod = diamond.getInterfaces()[halfFirst ? 0 : 1].getMethods()[0];
		assertNotEquals(forgedMethod.getParameterCount(), forgedMethod.getGenericParameterTypes().length);
		assertEquals(
				halfFirst,
				diamond.getMethods()[0].getDeclaringClass() == forgedMethod.getDeclaringClass(),
				"getMethods() lists the halves in extends order"
		);
		assertEquals(2, abstractMethodsNamed(diamond, "pick"));
		assertEquals(expected != null, ReflectionUtil.isFunctionalInterface(diamond.getName()));
		assertEquals(expected, ReflectionUtil.exactSam(diamond.getName(), null));
	}

	/**
	 * A supertype's type arguments read through the subtype's, up the classpath hierarchy, beside a
	 * raw subtype, a raw supertype on the way ({@code BeanContext extends Collection}), no subtype,
	 * and a class that does not load.
	 */
	@Test
	public void testSupertypeArguments() {
		final var iterable = "java.lang.Iterable";
		assertEquals(
				List.of("java.lang.String"),
				ReflectionUtil.supertypeArguments("java.util.ArrayList", List.of("java.lang.String"), iterable)
		);
		assertEquals(
				List.of("java.lang.String", "java.lang.Integer"),
				ReflectionUtil.supertypeArguments(
						"java.util.HashMap", List.of("java.lang.String", "java.lang.Integer"), "java.util.Map"
				)
		);
		assertEquals(
				List.of("java.nio.file.Path"), ReflectionUtil.supertypeArguments("java.nio.file.Path", null, iterable)
		);
		assertEquals(
				List.of("java.lang.String"),
				ReflectionUtil.supertypeArguments(iterable, List.of("java.lang.String"), iterable)
		);
		assertNull(ReflectionUtil.supertypeArguments("java.util.ArrayList", null, iterable));
		assertNull(ReflectionUtil.supertypeArguments("java.beans.beancontext.BeanContextSupport", null, iterable));
		assertNull(ReflectionUtil.supertypeArguments("java.lang.String", null, iterable));
		assertNull(ReflectionUtil.supertypeArguments("does.not.Exist", null, iterable));
		assertNull(
				ReflectionUtil.supertypeArguments("java.util.ArrayList", List.of("java.lang.String"), "does.not.Exist")
		);
	}
}