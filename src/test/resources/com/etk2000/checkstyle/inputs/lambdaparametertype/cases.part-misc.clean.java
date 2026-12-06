package com.etk2000.checkstyle.inputs.lambdaparametertype;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.UnaryOperator;

@interface A {
	String value() default "";
}

@interface B {}

class InputLambdaParamClean {
	void annotatedMultiParam(List<String> list) {
		list.sort((@A var x, @B var y) -> x.compareTo(y));
	}

	void annotatedSecondOnly(List<String> list) {
		list.sort((var x, @A var y) -> x.compareTo(y));
	}

	void annotatedVar(List<String> list) {
		list.forEach((@A var s) -> System.out.println(s));
	}

	void annotatedVarMultiAnnotation(List<String> list) {
		list.forEach((@A @B var s) -> System.out.println(s));
	}

	void catchParam() {
		try {
			Thread.sleep(1);
		}
		catch (Exception e) {
			e.printStackTrace();
		}
	}

	void comparatorOfAnExplicitTypeChainedWithoutATarget(List<String> list) {
		list.sort(Comparator.comparing((String s) -> s.length()).reversed());
	}

	void comparatorOfAnExplicitTypeInAVarInitializer() {
		final var byLength = Comparator.comparing((String s) -> s.length());
		byLength.toString();
	}

	void constructorParam() {
		new Thread(() -> System.out.println("thread"));
	}

	void methodParam(String param) {
		System.out.println(param);
	}

	void multiImplicitParam(List<String> list) {
		list.sort((x, y) -> x.compareTo(y));
	}

	void multilineAnnotatedVarAlreadyClean() {
		final Comparator<String> c = (@A var x,
				@B var y) -> x.compareTo(y);
		c.toString();
	}

	void multilineBudgetRefusesAnnotatedByOneColumnOverTheWidestLastLine() {
		final Comparator<Map<Character, String>> cc = (
				@A Map<Character, String> firstParameterPaddedTo37CharactersAbc, @B Map<Character, String> secondParameterPaddedTo37CharsAbcdefg) -> 0;
		cc.toString();
	}

	void multilineBudgetRefusesByOneColumnOverTheFirstLine() {
		final Comparator<String> c = (String firstParameterPaddedTo37CharactersAbc, String secondParameterPaddedTo37CharsAbcdefg
		) -> 0 + 12345;
		c.toString();
	}

	void multilineBudgetRefusesByOneColumnOverTheWidestInteriorLine() {
		final Comparator<Map<Integer, Integer>> cc = (
				Map<Integer, Integer> firstParameterPaddedTo37CharactersAbc, Map<Integer, Integer> secondParameterPaddedTo37CharsAbcdefg
		) -> 0;
		cc.toString();
	}

	void multilineBudgetRefusesByOneColumnOverTheWidestLastLine() {
		final Comparator<Set<Character>> cc = (
				Set<Character> firstParameterPaddedTo37CharactersAbc, Set<Character> secondParameterPaddedTo37CharsAbcdefg) -> 0;
		cc.toString();
	}

	void multilineBudgetRefusesDespiteAWiderLineAboveTheList() {
		System.out.println("xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx");
		final Comparator<String> c = (String firstParameterPaddedTo37CharactersAbc,
				String secondParameterPaddedTo37CharsAbcdefg) -> 0;
		c.toString();
	}

	void multilineBudgetRefusesDespiteAWiderLineBelowTheList() {
		final Comparator<String> c = (String firstParameterPaddedTo37CharactersAbc,
				String secondParameterPaddedTo37CharsAbcdefg) -> 0;
		System.out.println("xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx");
		c.toString();
	}

	void multilineBudgetRefusesFold() {
		final Comparator<String> c = (String firstParameterPaddedTo37CharactersAbc,
				String secondParameterPaddedTo37CharsAbcdefg) -> 0;
		c.toString();
	}

	void multilineBudgetRefusesWiderThanTheWidestLine() {
		final Comparator<String> c = (
				String firstParameterWithAnExtremelyLongDescriptiveNameHere, String secondParameterWithALongName
		) -> 0;
		c.toString();
	}

	void multilineDirectiveCommentRefusesFold() {
		final Comparator<String> c = (String x, // NOSONAR
				String y) -> x.compareTo(y);
		c.toString();
	}

	void multilineImplicitParamsAlreadyClean() {
		final Comparator<String> c = (x,
				y) -> x.compareTo(y);
		c.toString();
	}

	void multilineSingleNakedParamArrowOnNextLine() {
		final UnaryOperator<String> u = x
				-> x;
		u.toString();
	}

	void multilineStringLiteralInsideList() {
		final Comparator<String> c = (@A("x") String s,
				@A("y") String t) -> 0;
		c.toString();
	}

	void nakedParam(List<String> list) {
		list.forEach(x -> System.out.println(x));
	}

	void noParam() {
		final Runnable r = () -> System.out.println("hello");
		r.run();
	}
}