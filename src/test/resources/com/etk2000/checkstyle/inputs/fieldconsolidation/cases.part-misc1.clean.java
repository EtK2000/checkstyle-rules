package com.etk2000.checkstyle.inputs.fieldconsolidation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Repeatable;
import java.lang.annotation.Target;
import java.util.List;
import java.util.function.IntSupplier;

class L<T> {
	class Inner<U> {
		class Leaf {
		}
	}
}

@interface CleanMulti {
	int a() default 0;
	int b() default 0;
}

class InputFieldConsolidationCleanAlreadyCombined {
	int height, width;
}

@interface CleanAnnotationType {
	int alpha() default 0;
	int beta() default 0;
}

class InputFieldConsolidationCleanDifferentTypes {
	int count;
	String name;
}

class InputFieldConsolidationCleanFinalValueSplit {
	final int alpha = 1;
	final int beta;

	InputFieldConsolidationCleanFinalValueSplit() {
		beta = 0;
	}
}

class InputFieldConsolidationCleanDependencyCrossing {
	int alpha = 1;
	String label = "v" + alpha;
	int beta = label.length();
}

class InputFieldConsolidationCleanAnonymousClassBoundApart {
	final Object first = new Object() {
	};
	final Object plain = "p";
}

class InputFieldConsolidationCleanAnonymousClassReaderBoundApart {
	final Object first = new Object() {
	};
	final Object reader = first.toString(), plain = "p";
}

class InputFieldConsolidationCleanDependencyCrossingReader {
	int alpha;
	String label = "v" + this.beta;
	int beta = 2;
}

class InputFieldConsolidationCleanInitForwardRead {
	private int total = this.count * 2;
	private int count = 3;
}

class InputFieldConsolidationCleanInitForwardReadAnonymousFieldInitializer {
	private int total = new Object() {
		final int seen = InputFieldConsolidationCleanInitForwardReadAnonymousFieldInitializer.this.count;
	}.seen;
	private int count = 3;
}

class InputFieldConsolidationCleanPinnedRunsBetween {
	private int base = 10;
	private String report = new Report().text();
	private int max = 100;

	private class Report {
		String text() {
			return base + ".." + max;
		}
	}
}

class InputFieldConsolidationCleanPinnedRunsJoinerPastLiteral {
	private int base;
	private String label = "v";
	private int max = Integer.parseInt("5");
}

class InputFieldConsolidationCleanPinnedRunsJoinerPastRuns {
	private int base = Integer.parseInt("1");
	private String report = String.join("..", "a");
	private int max = Integer.parseInt("2");
}

class InputFieldConsolidationCleanPinnedLaterDeclaratorRunsBetween {
	private int base = 1;
	private String label = "x", report = String.join("..", "a");
	private int max = 2;
}

class InputFieldConsolidationCleanPinnedLastNameOfJoinerRunsBetween {
	private int base = 1;
	private String report = String.join("..", "a");
	private int max, zeta = Integer.parseInt("2");
}

class InputFieldConsolidationCleanPinnedFirstNameOfJoinerRunsBetween {
	private int base = 1;
	private String report = String.join("..", "a");
	private int max = 2, zeta;
}

class InputFieldConsolidationCleanPinnedRunStartWouldFreezeJoinerSortingAbove {
	private String report = String.join("..", "a");
	private int max = Integer.parseInt("2");
	private int alpha;
}

class InputFieldConsolidationCleanPinnedAnonymousClassBoundRunsMergeApart {
	final Object first = new Object() {
	};
	final Object plain = "p";
	final Object second = new Object() {
	};
	final Object label = "l";
}

class InputFieldConsolidationCleanInitForwardReadInLambda {
	static IntSupplier total = () -> InputFieldConsolidationCleanInitForwardReadInLambda.count.getAsInt();
	static IntSupplier count = () -> 3;
}

class InputFieldConsolidationCleanInitForwardReadSameDeclaration {
	private int total = this.count * 2, count = 3;
	private int other;
}

class InputFieldConsolidationCleanInitForwardReadStaticQualified {
	private static int total = InputFieldConsolidationCleanInitForwardReadStaticQualified.count * 2;
	private static int count = 3;
}

class InputFieldConsolidationCleanFinalMixedValueDeclaration {
	final int alpha = 1, beta;
	final int gamma = 2;

	InputFieldConsolidationCleanFinalMixedValueDeclaration() {
		beta = 0;
	}
}

class InputFieldConsolidationCleanFirstFieldOnHeaderLine { int alpha;
	int beta;
}

class InputFieldConsolidationCleanLastFieldOnClosingBraceLine {
	int alpha;
	int beta; }

class InputFieldConsolidationCleanRecordComponentsAndLocals {
	record Pair(int alpha, int beta) {}

	void m() {
		final int alpha;
		final int beta;
		alpha = 1;
		beta = 2;
		System.out.println(alpha + beta);
	}
}

@SuppressWarnings("FieldSorting")
class InputFieldConsolidationCleanSortingSuppressedInterleaved {
	int alpha;
	String first;
	int beta;
	String second;
}

@SuppressWarnings("FieldSorting")
class InputFieldConsolidationCleanSortingSuppressedDocumentedBetween {
	int beta;
	/** The gamma. */
	int gamma;
	int alpha;
}

@SuppressWarnings("FieldSorting")
class InputFieldConsolidationCleanSortingSuppressedSharedLineBetween {
	int beta;
	int gamma; int delta;
	int alpha;
}

@SuppressWarnings("FieldSorting")
class InputFieldConsolidationCleanSortingSuppressedCommentLineBetween {
	int beta;
	// note
	int alpha;
}

@SuppressWarnings("FieldSorting")
class InputFieldConsolidationCleanSortingSuppressedFinalSplit {
	final int alpha = 1;
	final int beta;

	InputFieldConsolidationCleanSortingSuppressedFinalSplit() {
		beta = 0;
	}
}

@SuppressWarnings("FieldSorting")
class InputFieldConsolidationCleanSortingSuppressedAnonymousSplit {
	final Object holder = new Object() {
	};
	final Object label = "w";
}

class InputFieldConsolidationCleanDirectiveInDocComment {
	int alpha;
	/** NOSONAR */ int beta;
}

class InputFieldConsolidationCleanDirectiveCheckstyleNextLinesAboveBase {
	// CHECKSTYLE IGNORE MagicNumber FOR NEXT 1 LINES
	private int a = 1;
	private int b = 2;
}

class InputFieldConsolidationCleanDirectiveCheckstyleNextLinesClosingOnBaseLine {
	/* CHECKSTYLE IGNORE MagicNumber FOR NEXT 1 LINES
	 */ private int a = 7;
	private int b = 8;
}

class InputFieldConsolidationCleanDirectiveLanguageAboveBase {
	// language=SQL
	private String query = "select 1";
	private String label = "x";
}

class InputFieldConsolidationCleanDirectiveStatementScopedAboveBase {
	//noinspection unused
	int alpha;
	int beta;
}

class InputFieldConsolidationCleanDirectiveStatementScopedAboveCarriedBlockComment {
	//noinspection unused
	/* legacy
	 */ int alpha;
	int beta;
}

class InputFieldConsolidationCleanDirectiveStatementScopedAboveSupplementaryCharComment {
	//noinspection unused
	/* 𝑥 */ int alpha;
	int beta;
}

class InputFieldConsolidationCleanDirectiveStatementScopedBetweenAnnotationAndType {
	@Deprecated
	//noinspection unused
	private String alpha;
	@Deprecated
	private String beta;
}

class InputFieldConsolidationCleanDirectiveLanguageBetweenAnnotationAndType {
	@Deprecated
	// language=SQL
	private String alpha = "select 1";
	@Deprecated
	private String beta = "x";
}

class InputFieldConsolidationCleanDirectiveNosonarBetweenAnnotationAndType {
	@Deprecated
	// NOSONAR
	private String alpha;
	@Deprecated
	private String beta;
}

class InputFieldConsolidationCleanDirectiveStatementScopedOnFirstAnnotationLine {
	@Deprecated //noinspection unused
	int alpha;
	@Deprecated
	int beta;
}

class InputFieldConsolidationCleanDirectiveStatementScopedTrailingLineAbove {
	String label; //noinspection unused
	int alpha;
	int beta;
}

class InputFieldConsolidationCleanDirectiveStatementScopedAboveBlankLine {
	//noinspection unused

	int alpha;
	int beta;
}

class InputFieldConsolidationCleanVisibility {
	private int priv;
	int pub;
}

class InputFieldConsolidationCleanStatic {
	static int shared;

	int local;
}

class InputFieldConsolidationCleanFinal {
	final int fixed;
	int flex;

	InputFieldConsolidationCleanFinal(int fixed) {
		this.fixed = fixed;
	}
}

class InputFieldConsolidationCleanDifferentAnnotations {
	@Deprecated
	int newer;
	@SuppressWarnings("unused")
	int old;
}

class InputFieldConsolidationCleanDifferentParams {
	@SuppressWarnings("a")
	int first;
	@SuppressWarnings("b")
	int second;
}

class InputFieldConsolidationCleanDifferentNamedParams {
	@CleanMulti(a = 1, b = 2)
	int first;
	@CleanMulti(a = 1, b = 3)
	int second;
}

class InputFieldConsolidationCleanSwappedArrayParam {
	@SuppressWarnings({"all", "unused"})
	int first;
	@SuppressWarnings({"unused", "all"})
	int second;
}

@Target(ElementType.TYPE_USE)
@interface CleanValue {
	int value();
}

class InputFieldConsolidationCleanNegatedAnnotationValue {
	@CleanValue(-1)
	int alpha;
	@CleanValue(1)
	int beta;
}

class InputFieldConsolidationCleanAnnotationValueSumVsLiteral {
	@CleanValue(1 + 2)
	int alpha;
	@CleanValue(12)
	int beta;
}

class InputFieldConsolidationCleanNegatedNamedAnnotationValue {
	@CleanMulti(a = -5)
	int alpha;
	@CleanMulti(a = 5)
	int beta;
}

class InputFieldConsolidationCleanQualifiedVsSimpleAnnotation {
	@Deprecated
	int alpha;
	@java.lang.Deprecated
	int beta;
}

class InputFieldConsolidationCleanSameSimpleNameAnnotations {
	@javax.annotation.Nullable
	String alpha;
	@org.jetbrains.annotations.Nullable
	String beta;
}

@Repeatable(CleanTags.class)
@interface CleanTag {
	String value();
}

@interface CleanTags {
	CleanTag[] value();
}

class InputFieldConsolidationCleanRepeatedAnnotationOrder {
	@CleanTag("x")
	@CleanTag("y")
	int alpha;
	@CleanTag("y")
	@CleanTag("x")
	int beta;
}

class InputFieldConsolidationCleanAnnotationMismatch {
	int plain;
	@Deprecated
	int annotated;
}

class InputFieldConsolidationCleanBlockCommentBetween {
	int alpha;
	/* separator */
	int beta;
}

class InputFieldConsolidationCleanJavadocBetween {
	int x;
	/** The Y coordinate */
	int y;
}

class InputFieldConsolidationCleanJavadocOnPrev {
	/** Height in pixels. */
	private int height;
	private int width;
}

class InputFieldConsolidationCleanSameLineJavadocOnPrev {
	/** Height in pixels. */ private int height;
	private int width;
}

class InputFieldConsolidationCleanJavadocBlankLineOnPrev {
	/** Height in pixels. */

	private int height;
	private int width;
}

class InputFieldConsolidationCleanDeprecatedJavadocOnPrev {
	/**
	 * Height in pixels.
	 *
	 * @deprecated use a size instead
	 */
	@Deprecated
	private int height;
	@Deprecated
	private int width;
}

class InputFieldConsolidationCleanJavadocOnClassHeaderLine { /** The alpha. */
	int alpha;
	int beta;
}

class InputFieldConsolidationCleanEmptyBlockCommentThenJavadocOnPrev {
	/**/ /** d */
	private int alpha;
	private int beta;
}

class InputFieldConsolidationCleanJavadocThenBlockCommentOnPrev {
	/** Width. */
	/* px */
	private int alpha;
	private int beta;
}

class InputFieldConsolidationCleanJavadocThenLineCommentOnPrev {
	/** d */
	// x
	private int alpha;
	private int beta;
}

class InputFieldConsolidationCleanMultiLineJavadocClosingOnPrevLine {
	/** a
	 b */ private int alpha;
	private int beta;
}

class InputFieldConsolidationCleanStarredJavadocOnPrev {
	/***/
	private int alpha;
	private int beta;
}

class InputFieldConsolidationCleanMarkdownDocCommentOnPrev {
	/// d
	private int alpha;
	private int beta;
}

class InputFieldConsolidationCleanQuadSlashDocCommentOnPrev {
	//// d
	private int alpha;
	private int beta;
}

class InputFieldConsolidationCleanMarkdownDocCommentOnCurr {
	private int alpha;
	/// d
	private int beta;
}

class InputFieldConsolidationCleanTrailingJavadocOnPrevLine {
	private int zeta; /**< the alpha */
	private int alpha;
}

class InputFieldConsolidationCleanSameLineJavadocAfterSupplementaryCharacter {
	/** 🔥🔥🔥 */ private int alpha;
	private int beta;
}

class InputFieldConsolidationCleanSameLineJavadocOnCurr {
	private int height;
	/** Width in pixels. */ private int width;
}

class InputFieldConsolidationCleanLineCommentBetween {
	int alpha;
	// separator comment
	int beta;
}

class InputFieldConsolidationCleanMultiLineBlockCommentBetween {
	int alpha;
	/*
	 * Multi-line separator
	 */
	int beta;
}

class InputFieldConsolidationCleanMultiLineBlockCommentNoStar {
	int alpha;
	/*
	   continued without star prefix
	*/
	int beta;
}

class InputFieldConsolidationCleanArrayMismatch {
	int scalar;
	int[] vector;
}

class InputFieldConsolidationCleanInnerTypeBetween {
	int alpha;

	static class Inner {}

	int beta;
}

@Target(ElementType.TYPE_USE)
@interface TypeAnn {}

class Outer {
	static class Inner {
	}

	static class Middle {
		class Inner {
		}
	}
}

class InputFieldConsolidationCleanTypeUseAnnotation {
	List<String> plain;
	List<@TypeAnn String> annotated;
}

class InputFieldConsolidationCleanAnnotatedDimensionMismatch {
	String @TypeAnn [] alpha;
	String @CleanInner [] beta;
}

class InputFieldConsolidationCleanAnnotatedDimensionOrder {
	String @TypeAnn [] @CleanInner [] alpha;
	String @CleanInner [] @TypeAnn [] beta;
}

class InputFieldConsolidationCleanQualifiedTypeAnnotationMismatch {
	Outer.@TypeAnn Inner alpha;
	Outer.@CleanInner Inner beta;
}

class InputFieldConsolidationCleanQualifiedTypeArgumentAnnotationMismatch {
	List<Outer.@TypeAnn Inner> alpha;
	List<Outer.@CleanInner Inner> beta;
}

class InputFieldConsolidationCleanParameterizedQualifierMismatch {
	L<String>.Inner<String> alpha;
	L<String>.Inner<Integer> beta;
}

class InputFieldConsolidationCleanParameterizedQualifierArgumentMismatch {
	L<String>.Inner<Integer> alpha;
	L<Long>.Inner<Integer> beta;
}

class InputFieldConsolidationCleanParameterizedQualifierNestedMismatch {
	L<String>.Inner<Integer>.Leaf alpha;
	L<Long>.Inner<Integer>.Leaf beta;
}

class InputFieldConsolidationCleanAnnotatedDimensionVsPlain {
	String @TypeAnn [] alpha;
	String[] beta;
}

class InputFieldConsolidationCleanQualifiedTypeAnnotationVsPlain {
	Outer.@TypeAnn Inner alpha;
	Outer.Inner beta;
}

class InputFieldConsolidationCleanNestedQualifierAnnotationMismatch {
	Outer.@TypeAnn Middle.Inner alpha;
	Outer.@CleanInner Middle.Inner beta;
}

class InputFieldConsolidationCleanDeepQualifiedTypeAnnotationMismatch {
	Outer.Middle.@TypeAnn Inner alpha;
	Outer.Middle.@CleanInner Inner beta;
}

class InputFieldConsolidationCleanAnnotatedDimensionPosition {
	String @TypeAnn [][] alpha;
	String[] @TypeAnn [] beta;
}

class InputFieldConsolidationCleanTypeUseAnnotationValueMismatch {
	String @CleanValue(-1) [] alpha;
	String @CleanValue(1) [] beta;
}

class InputFieldConsolidationCleanCStyleAfterAnnotatedTypeDimension {
	int @TypeAnn [] alpha[];
	int @TypeAnn [][] beta;
}

// the same type as `int[] @TypeAnn []`, but not reported: see the coverage doc
class InputFieldConsolidationCleanCStyleAfterAnnotatedTypeDimensionSameType {
	int @TypeAnn [] alpha[];
	int[] @TypeAnn [] beta;
}

class InputFieldConsolidationCleanAnnotatedCStylePrevDeclarator {
	int alpha @TypeAnn [];
	int @TypeAnn [] beta;
}

class InputFieldConsolidationCleanAnnotatedCStyleCurrDeclarator {
	int @TypeAnn [] alpha;
	int beta @TypeAnn [];
}

class InputFieldConsolidationCleanAnnotatedCStyleSecondaryDeclarator {
	int @TypeAnn [] alpha;
	int @TypeAnn [] beta, gamma @TypeAnn [];
}

@Target(ElementType.TYPE_USE)
@interface CleanInner {}

@interface CleanOtherInner {}

@interface CleanContainer {
	CleanInner value();
}

@interface CleanContainerOther {
	CleanOtherInner value();
}

class InputFieldConsolidationCleanNestedAnnotationDiff {
	@CleanContainer(@CleanInner)
	int alpha;
	@CleanContainerOther(@CleanOtherInner)
	int beta;
}

class InputFieldConsolidationCleanNestedSameSimpleNameAnnotations {
	@CleanContainer(@first.CleanInner)
	int alpha;
	@CleanContainer(@second.CleanInner)
	int beta;
}

class InputFieldConsolidationCleanNestedMemberValueSameSimpleNameAnnotations {
	@CleanContainer(value = @first.CleanInner)
	int alpha;
	@CleanContainer(value = @second.CleanInner)
	int beta;
}

class InputFieldConsolidationCleanTypeArgumentSameSimpleNameAnnotations {
	List<@first.TypeAnn String> alpha;
	List<@second.TypeAnn String> beta;
}

class InputFieldConsolidationCleanDimensionSameSimpleNameAnnotations {
	String @first.TypeAnn [] alpha;
	String @second.TypeAnn [] beta;
}

class InputFieldConsolidationCleanQualifiedSegmentSameSimpleNameAnnotations {
	Outer.@first.TypeAnn Inner alpha;
	Outer.@second.TypeAnn Inner beta;
}

class InputFieldConsolidationCleanWildcardBoundSameSimpleNameAnnotations {
	List<? extends @first.TypeAnn Number> alpha;
	List<? extends @second.TypeAnn Number> beta;
}

class InputFieldConsolidationCleanStackedDimensionAnnotationOrder {
	String @TypeAnn @CleanInner [] alpha;
	String @CleanInner @TypeAnn [] beta;
}

class InputFieldConsolidationCleanAnnotatedCStylePrevDeclaratorVsPlain {
	int alpha @TypeAnn [];
	int[] beta;
}

class InputFieldConsolidationCleanAnnotatedCStyleCurrDeclaratorVsPlain {
	int[] alpha;
	int beta @TypeAnn [];
}

class InputFieldConsolidationCleanCStyleOnLaterLineAfterAnnotatedTypeDimension {
	int @TypeAnn [][] alpha;
	int @TypeAnn [] beta
			[];
}

class InputFieldConsolidationCleanAnnotatedBoundMismatch {
	List<? extends Number> plain;
	List<? extends @TypeAnn Number> annotated;
}

class InputFieldConsolidationCleanAnnotatedLowerBoundMismatch {
	List<? super Number> plain;
	List<? super @TypeAnn Number> annotated;
}

class InputFieldConsolidationCleanTypeDepthAboveCap {
	L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<String>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>> alpha;
	L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<L<String>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>> beta;
}

class InputFieldConsolidationCleanInnerClassConstants {
	class Inner {
		static final int A = 1;
		static final int B = 2;
	}
}