package com.etk2000.checkstyle.inputs.fieldconsolidation;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.IntSupplier;

class InputFieldConsolidationCleanGenericMismatch {
	List<Integer> numbers;
	List<String> words;
}

class InputFieldConsolidationCleanSingle {
	int only;
}

class InputFieldConsolidationCleanArrayDimension {
	int[] flat;
	int[][] matrix;
}

class InputFieldConsolidationCleanCompoundArrayMismatch {
	String[] flat;
	String[] compound[];
}

class InputFieldConsolidationCleanBracketedSecondaryOnCurr {
	int alpha;
	int zebra, beta[];
}

class InputFieldConsolidationCleanBracketedSecondaryOnPrev {
	int alpha, beta[];
	int[] zebra;
}

class InputFieldConsolidationCleanPlainSecondaryOnCurr {
	int alpha[];
	int zebra[], gamma;
}

class InputFieldConsolidationCleanPlainSecondaryOnPrev {
	int alpha[], beta;
	int zebra;
}

enum InputFieldConsolidationCleanEnumConstantBodies {
	A {
		int x;
	},
	B {
		int x;
	}
}

enum InputFieldConsolidationCleanEnumSeparated {
	A,
	B;

	int beta;

	void doSomething() {}
}

class InputFieldConsolidationCleanFqnVsSimple {
	java.util.List<String> alpha;
	List<String> beta;
}

class InputFieldConsolidationCleanFqnVsSimpleNoGenerics {
	java.lang.String first;
	String second;
}

class InputFieldConsolidationCleanDifferentWildcards {
	List<? extends Number> bounded;
	List<? super Number> lower;
}

class InputFieldConsolidationCleanWildcardVsConcrete {
	List<Number> concrete;
	List<? extends Number> wildcard;
}

class InputFieldConsolidationCleanNestedGenericMismatch {
	Map<String, List<Integer>> intMap;
	Map<String, List<String>> strMap;
}

class InputFieldConsolidationCleanFqnAnnotation {
	@java.lang.Deprecated
	int alpha, beta;
}

class InputFieldConsolidationCleanUnboundedVsBounded {
	List<? extends Number> bounded;
	List<?> unbounded;
}

class InputFieldConsolidationCleanMethodBetween {
	int alpha;

	void doSomething() {}

	int beta;
}

class InputFieldConsolidationCleanConstructorBetween {
	int alpha;

	InputFieldConsolidationCleanConstructorBetween() {}

	int beta;
}

class InputFieldConsolidationCleanStaticInitBetween {
	static int alpha;

	static {
		System.out.println();
	}

	static int beta;
}

class InputFieldConsolidationCleanInstanceInitBetween {
	int alpha;

	{
		System.out.println();
	}

	int beta;
}

class InputFieldConsolidationCleanStraySemicolonBetween {
	int alpha;;
	int beta;
}

class InputFieldConsolidationCleanGenericArrayVsPlain {
	List<String[]> array;
	List<String> plain;
}

class InputFieldConsolidationCleanMultiLineDeclaration {
	boolean areInvestmentFundsTreatedAsPensionLiquidity,
			arePensionsTreatedAsSeparateLiquidity,
			areUnvestedRsusExcludedFromSum,
			areUnvestedRsusTreatedAsSeparateLiquidity;
}

class InputFieldConsolidationCleanMultiVarThenDifferentType {
	int alpha, beta;
	String gamma;
}

class InputFieldConsolidationCleanWrappedTwoPerLine {
	boolean areInvestmentFundsTreatedAsPensionLiquidity, arePensionsTreatedAsSeparateLiquidity,
			areUnvestedRsusExcludedFromSum, areUnvestedRsusTreatedAsSeparateLiquidity;
}

class InputFieldConsolidationCleanSameLinePair {
	int alpha; int beta;
}

class InputFieldConsolidationCleanContinuationSemicolonFollowedByDeclaration {
	int alpha;
	int beta,
			gamma; int delta;
}

class InputFieldConsolidationCleanMultilineGenericSharedLine {
	Map<String, Integer> alpha; Map<String,
			Integer> beta;
}

class InputFieldConsolidationCleanPrevLineHoldsAnotherDeclaration {
	String s = "x"; int zebra;
	int alpha;
}

class InputFieldConsolidationCleanLineSecondDeclarationAfterSemicolon {
	int alpha;
	int beta; int gamma;
}

class InputFieldConsolidationCleanVolatileDiffers {
	volatile int alpha;
	int beta;
}

class InputFieldConsolidationCleanNoInitializerThenLong {
	int alpha;
	int beta = 1_000_000 + 2_000_000 + 3_000_000;
}

class InputFieldConsolidationCleanNoInitializerThenMultiLine {
	String alpha;
	String beta = """
			text
			""";
}

class InputFieldConsolidationCleanShortThenLong {
	int alpha = 1;
	int beta = 1_000_000 + 2_000_000 + 3_000_000;
}

class InputFieldConsolidationCleanShortThenMultiLine {
	int alpha = 1;
	int beta = 1 // c
			+ 2;
}

class InputFieldConsolidationCleanLongThenNoInitializer {
	int alpha = 1_000_000 + 2_000_000 + 3_000_000;
	int beta;
}

class InputFieldConsolidationCleanLongThenShort {
	int alpha = 1_000_000 + 2_000_000 + 3_000_000;
	int beta = 1;
}

class InputFieldConsolidationCleanLongThenLong {
	int alpha = 1_000_000 + 2_000_000 + 3_000_000, beta = 1_000_000 + 2_000_000 + 3_000_000;
	int gamma = 1_000_000 + 2_000_000 + 3_000_000;
}

class InputFieldConsolidationCleanLongThenMultiLine {
	int alpha = 1_000_000 + 2_000_000 + 3_000_000;
	int beta = 1 // c
			+ 2;
}

class InputFieldConsolidationCleanMultiLineThenNoInitializer {
	String beta = """
			text
			""";
	String alpha;
}

class InputFieldConsolidationCleanMultiLineThenShort {
	Runnable alpha = () -> {
		System.gc();
	};
	Runnable beta = () -> {};
}

class InputFieldConsolidationCleanMultiLineThenLong {
	Runnable alpha = () -> {
		System.gc();
	};
	Runnable beta = () -> System.out.println("hello");
}

class InputFieldConsolidationCleanMultiLineThenMultiLine {
	Runnable alpha = () -> {
		System.gc();
	};
	Runnable beta = () -> {
		System.gc();
	};
}

class InputFieldConsolidationCleanMultiLineCommentInsideLaterInitializer {
	int alpha;
	int beta
			= /* a
			b */ 1;
}

class InputFieldConsolidationCleanSplitBlockCommentInValue {
	int alpha;
	int beta = 1 /* c */
			+ 2;
}

class InputFieldConsolidationCleanSplitSwitchExpression {
	int alpha;
	int beta = switch (alpha) {
		default -> 1;
	};
}

class InputFieldConsolidationCleanSplitAnonymousClassBody {
	final Object alpha = new Object() {};
	final Object beta = new Object() {
		int counter;
	};
}

class InputFieldConsolidationCleanLongAnonymousClassRunsCodeBetweenBound {
	final Object first = new Object() {
	};
	final Object second = new Object() {
		int counter;
	};
	final Object third = new Object() {
	};
}

class InputFieldConsolidationCleanLongSingleLineAnonymousClassRunsCodeBetweenBound {
	final Object first = new Object() {};
	final Object second = new Object() { int counter; };
	final Object third = new Object() {};
}

class InputFieldConsolidationCleanLongBetweenDependentReader {
	int alpha;
	int beta = 1_000_000 + 2_000_000 + 3_000_000;
	int gamma = beta;
}

class InputFieldConsolidationCleanLongReaderInitForwardRead {
	int alpha;
	int total = this.count * 2 + 10_000_000;
	int count = 3;
}

class InputFieldConsolidationCleanPinnedLongRunsBetween {
	private int base = 1;
	private int mid = Integer.parseInt("1234567890");
	private int max = 2;
}

@SuppressWarnings("FieldSorting")
class InputFieldConsolidationCleanSortingSuppressedLongBetween {
	int alpha;
	int beta = 1_000_000 + 2_000_000 + 3_000_000;
	int gamma;
}

class InputFieldConsolidationCleanLongFirstNameOfDeclarationThenShort {
	int alpha = 1_000_000 + 2_000_000 + 3_000_000, beta;
	int gamma;
}

class InputFieldConsolidationCleanLongLastNameOfDeclarationThenShort {
	int alpha, beta = 1_000_000 + 2_000_000 + 3_000_000;
	int gamma;
}

class InputFieldConsolidationCleanShortThenLongFirstNameOfDeclaration {
	int gamma;
	int alpha = 1_000_000 + 2_000_000 + 3_000_000, beta;
}

class InputFieldConsolidationCleanLongBetweenCommentLine {
	int alpha;
	// note
	int beta = 1_000_000 + 2_000_000 + 3_000_000;
	int gamma;
}

class InputFieldConsolidationCleanLongBetweenThenMethod {
	int alpha;
	int beta = 1_000_000 + 2_000_000 + 3_000_000;

	void method() {
	}

	int gamma;
}

class InputFieldConsolidationCleanInitForwardReadQualifiedStringConstantLong {
	private static final java.lang.String total = InputFieldConsolidationCleanInitForwardReadQualifiedStringConstantLong.label + "x";
	private static final java.lang.String label = "w";
}

class InputFieldConsolidationCleanInitForwardReadAnonymousFieldInitializerShort {
	private int t = new Object() { int s = c; }.s;
	private int c = 3;
}

class InputFieldConsolidationCleanInitForwardReadInLambdaShort {
	static class Q {
		static IntSupplier total = () -> Q.count.getAsInt();
		static IntSupplier count = () -> 3;
	}
}

class InputFieldConsolidationCleanInitForwardReadStaticQualifiedShort {
	static class Q {
		private static int total = Q.count * 2;
		private static int count = 3;
	}
}

class InputFieldConsolidationCleanLengthBoundaryArrayInitializer {
	int[] alpha;
	int[] abcd = {1, 2, 3, 4, 5, 6, 7, 8, 9};
}

class InputFieldConsolidationCleanLengthBoundaryCStyleBracketsNotCounted {
	int[] alpha;
	int n12345678901234567890123456[] = {12};
}

class InputFieldConsolidationCleanLengthBoundaryCast {
	int alpha;
	int n1234567890123 = (int) 123456789.0;
}

class InputFieldConsolidationCleanLengthBoundaryCharEscape {
	char alpha;
	char n12345678901234567890123456 = '\n';
}

class InputFieldConsolidationCleanLengthBoundaryCommentCounted {
	int alpha;
	int n12345678901234567 = 1 /* c */ + 2;
}

class InputFieldConsolidationCleanLengthBoundaryDiamond {
	List<String> first;
	List<String> n1234567890123 = new ArrayList<>();
}

class InputFieldConsolidationCleanLengthBoundaryFirstDeclaration {
	String s = "1234567890123456789012345678";
	String t;
}

class InputFieldConsolidationCleanLengthBoundaryHexLiteral {
	int alpha;
	int n1234567890123456789 = 0xFF_FF_FFF;
}

class InputFieldConsolidationCleanLengthBoundaryLambda {
	Runnable first;
	Runnable r = () -> System.out.println("hi");
}

class InputFieldConsolidationCleanLengthBoundaryLeadingCommentCounted {
	int alpha;
	int n123456789012345678901 = /* c */ 1;
}

class InputFieldConsolidationCleanLengthBoundaryLongName {
	int alpha;
	int n1234567890123456789012345678 = 12;
}

class InputFieldConsolidationCleanLengthBoundaryMethodCall {
	String first;
	String s = String.valueOf(1234567890123L);
}

class InputFieldConsolidationCleanLengthBoundaryMethodReference {
	Runnable first;
	Runnable printerRefsX = System.out::println;
}

class InputFieldConsolidationCleanLengthBoundaryNewWithArguments {
	Object first;
	Object o = new StringBuilder("123456789");
}

class InputFieldConsolidationCleanLengthBoundaryNumericSuffix {
	long alpha;
	long n123456789012345 = 99_999_999_999L;
}

class InputFieldConsolidationCleanLengthBoundaryOneCharName {
	String first;
	String s = "1234567890123456789012345678";
}

class InputFieldConsolidationCleanLengthBoundaryQualifiedConstant {
	int alpha;
	int n12345678901 = Thread.MAX_PRIORITY;
}

class InputFieldConsolidationCleanLengthBoundarySingleLineAnonymousClass {
	final Object first = new Object() {};
	final Object n123456789012345 = new Object() {};
}

class InputFieldConsolidationCleanLengthBoundarySplitValueJoined {
	String first;
	String s = "1234567890123456789012"
			+ "x";
}

class InputFieldConsolidationCleanLengthBoundarySplitCommentBetweenNameAndEquals {
	int alpha;
	int beta /* c */
			= 5;
}

class InputFieldConsolidationCleanLengthBoundarySplitValueTightJoin {
	String first;
	String b = "123456789012345678901"
			.trim();
}

class InputFieldConsolidationCleanLengthBoundaryStringEscapes {
	String first;
	String s = "\n\n\n\n\n\n\n\n\n\n\n\n\n\n";
}

class InputFieldConsolidationCleanLengthBoundarySupplementaryCodePoints {
	String first;
	String s = "𝑥𝑥𝑥𝑥𝑥𝑥𝑥𝑥𝑥𝑥𝑥𝑥𝑥𝑥𝑥𝑥𝑥𝑥𝑥𝑥𝑥𝑥𝑥𝑥𝑥𝑥𝑥𝑥";
}

class InputFieldConsolidationCleanLengthBoundaryTernary {
	int alpha;
	int n123 = 1 > 0 ? 1_000_000 : 999_999;
}

class InputFieldConsolidationCleanLengthBoundaryTypeWitness {
	List<Integer> first;
	List<Integer> n12345678 = List.<Integer>of(1, 2);
}

class InputFieldConsolidationCleanLengthBoundaryUnderscores {
	int alpha;
	int n12345678901234 = 100_000 + 10_000;
}

class InputFieldConsolidationCleanLengthBoundaryWhitespaceAroundEquals {
	int alpha;
	int n1234567890123456789012345678=12;
}

class InputFieldConsolidationCleanConstants {
	static final int ALPHA = 1;
	static final int BETA = 2;
}

class InputFieldConsolidationCleanConstantVisibilities {
	private static final int A = 1;
	private static final int B = 2;
	protected static final int C = 3;
	protected static final int D = 4;
	public static final int E = 5;
	public static final int F = 6;
}

class InputFieldConsolidationCleanConstantTransient {
	private static final transient int A = 1;
	private static final transient int B = 2;
}

class InputFieldConsolidationCleanConstantAnnotated {
	@Deprecated static final int A = 1;
	@Deprecated static final int B = 2;
}

class InputFieldConsolidationCleanConstantMultiNameFirst {
	static final int A = 1, B = 2;
	static final int C = 3;
}

class InputFieldConsolidationCleanConstantMultiNameLast {
	static final int A = 1;
	static final int B = 2, C = 3;
}

class InputFieldConsolidationCleanConstantFirstOfMixedDeclaration {
	static final int A = 1, B;
	static final int C;

	static {
		B = 2;
		C = 3;
	}
}

class InputFieldConsolidationCleanConstantLastOfMixedDeclaration {
	static final int B, A = 1;
	static final int C;

	static {
		B = 2;
		C = 3;
	}
}

class InputFieldConsolidationCleanConstantBeforeNonConstants {
	static final int A = 1;
	static final int B;
	static int c = 1;
	final int d = 1;

	static {
		B = 2;
	}
}

class InputFieldConsolidationCleanConstantAfterNonConstants {
	final int d = 1;
	static int c = 1;
	static final int B;
	static final int A = 1;

	static {
		B = 2;
	}
}

class InputFieldConsolidationCleanConstantObjects {
	static final Object LOCK = new Object();
	static final Object OTHER = new Object();
}

class InputFieldConsolidationCleanConstantReadAtInitBlocksMerge {
	static int alpha;
	static final int LIMIT = InputFieldConsolidationCleanConstantReadAtInitBlocksMerge.gamma + 1;
	static int gamma = 2;
}

class InputFieldConsolidationCleanConstantReadByRunMemberBlocksMerge {
	static int alpha;
	static final int LIMIT = 5;
	static int gamma = LIMIT + 1;
}

class InputFieldConsolidationCleanConstantRunningCodePinsInitializedNeighbour {
	static int alpha = 1;
	static final int LIMIT = Integer.parseInt("5");
	static int gamma = 2;
}

@SuppressWarnings("FieldSorting")
class InputFieldConsolidationCleanConstantBetweenInOrder {
	static int beta;
	static final int LIMIT = 5;
	static int alpha;
}

class InputFieldConsolidationCleanConstantJavadocEndsStretch {
	static int alpha;
	/** The limit. */
	static final int LIMIT = 5;
	static int gamma;
}

interface InputFieldConsolidationCleanInterfaceConstants {
	int ALPHA = 1;
	int BETA = 2;
}

interface InputFieldConsolidationCleanInterfaceConstantsMultiName {
	int A = 1, B = 2;
	int C = 3;
}

interface InputFieldConsolidationCleanInterfaceConstantsGeneric {
	List<String> NAMES = List.of("a");
	List<String> OTHERS = List.of("b");
}

interface InputFieldConsolidationCleanInterfaceExplicitConstants {
	public static final int A = 1;
	public static final int B = 2;
}

@interface InputFieldConsolidationCleanAnnotationTypeConstants {
	int ALPHA = 1;
	int BETA = 2;
}

@interface InputFieldConsolidationCleanAnnotationTypeConstantsBesideElement {
	int ALPHA = 1;
	int BETA = 2;

	int value() default 0;
}

class InputFieldConsolidationCleanInterfaceNestedInClass {
	interface Nested {
		int A = 1;
		int B = 2;
	}
}

enum InputFieldConsolidationCleanEnumConstants {
	ONE;

	static final int MAX = 10;
	static final int MIN = 1;
}

enum InputFieldConsolidationCleanEnumConstantBodyConstants {
	ONE {
		static final int A = 1;
		static final int B = 2;
	}
}

record InputFieldConsolidationCleanRecordConstants(int x) {
	static final int A = 1;
	static final int B = 2;
}

class InputFieldConsolidationCleanLocalClassConstants {
	void run() {
		class Local {
			static final int A = 1;
			static final int B = 2;
		}
	}
}

class InputFieldConsolidationCleanAnonymousBodyConstants {
	Object holder = new Object() {
		static final int A = 1;
		static final int B = 2;
	};
}

interface InputFieldConsolidationCleanClassNestedInInterfaceConstants {
	class Impl {
		static final int A = 1;
		static final int B = 2;
	}
}

class InputFieldConsolidationCleanConstantCStyleBrackets {
	static final int A[] = {1};
	static final int[] B = {2};
}

class InputFieldConsolidationCleanConstantSplit {
	static final int A =
			1;
	static final int B = 2;
}

class InputFieldConsolidationCleanConstantAnonymousValues {
	static final Object FIRST = new Object() {
	};
	static final Object SECOND = new Object() {
	};
}

class InputFieldConsolidationCleanConstantFinalStaticOrder {
	final static int A = 1;
	final static int B = 2;
}

class InputFieldConsolidationCleanConstantMixedModifierOrder {
	static final int A = 1;
	final static int B = 2;
}

class InputFieldConsolidationCleanInitForwardReadQualifiedStringConstant {
	static class Q {
		private static final java.lang.String total = Q.label + "x";
		private static final java.lang.String label = "w";
	}
}

class InputFieldConsolidationCleanPinnedJdkCallBetween {
	private int base = 1;
	private String label = String.valueOf(1);
	private int max = 3;
}

class InputFieldConsolidationCleanLambdaLocalWithNamedAnnotationElement {
	private final Runnable task = () -> {
		@SuppressWarnings(value = "unused") final var unused = 0;
	};
	private final Runnable other = () -> {
	};
}

final class InputFieldConsolidationCleanPinnedThisInStringConcatenation {
	private final String user = System.getProperty("user.name");
	private final Object lock = new Object();
	private final String tag = "session:" + this;

	@Override
	public String toString() {
		return user + lock;
	}
}