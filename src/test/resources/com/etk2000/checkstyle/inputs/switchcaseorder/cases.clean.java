package com.etk2000.checkstyle.inputs.switchcaseorder;

class InputSwitchOrderClean {
	static final char CHAR_CONST = 'x';
	static final int ALPHA = 1;
	static final int BETA = 2;

	String alphaSorted(String s) {
		return switch (s) {
			case "alpha" -> "a";
			case "beta" -> "b";
			case "gamma" -> "g";
			default -> "?";
		};
	}

	String alphaWithDigits(String s) {
		return switch (s) {
			case "0123" -> "num";
			case "999" -> "high";
			case "ABC" -> "upper";
			case "abc" -> "letters";
			default -> "?";
		};
	}

	int binaryAllOnesBeforeZero(int x) {
		return switch (x) {
			case 0b11111111111111111111111111111111 -> -1;
			case 0 -> 0;
			default -> 1;
		};
	}

	long binaryLongAllOnesBeforeZero(long x) {
		return switch (x) {
			case 0b1111111111111111111111111111111111111111111111111111111111111111L -> -1;
			case 0L -> 0;
			default -> 1;
		};
	}

	int binarySorted(int x) {
		return switch (x) {
			case 0b0001 -> 1;
			case 0b0010 -> 2;
			case 0b1010 -> 10;
			default -> 0;
		};
	}

	int charDigitBeforeLetter(char c) {
		return switch (c) {
			case '0' -> 0;
			case '9' -> 9;
			case 'A' -> 1;
			case 'b' -> 2;
			case 'z' -> 26;
			default -> 0;
		};
	}

	int charNamedBeforeDigitBeforeLetter(char c) {
		return switch (c) {
			case CHAR_CONST -> 99;
			case '0' -> 0;
			case 'a' -> 1;
			default -> -1;
		};
	}

	int commaNamedBeforeNumeric(int x) {
		return switch (x) {
			case ALPHA, 100 -> 10;
			default -> 0;
		};
	}

	int commaSorted(int x) {
		return switch (x) {
			case 1, 2 -> 10;
			case 3, 4, 5 -> 20;
			default -> 0;
		};
	}

	int commaSortedDigitBeforeLetter(char c) {
		return switch (c) {
			case '0', 'a' -> 1;
			default -> 0;
		};
	}

	int cycleSorted(int x) {
		return switch (x) {
			case 9 -> 1;
			case 10 -> 2;
			case '5' -> 3;
			default -> 0;
		};
	}

	int decimalIntMinBeforeMinusOne(int x) {
		return switch (x) {
			case -2147483648 -> 1;
			case -1 -> 2;
			default -> 0;
		};
	}

	long decimalLongMinBeforeMinusOne(long x) {
		return switch (x) {
			case -9223372036854775808L -> 1;
			case -1L -> 2;
			default -> 0;
		};
	}

	int digitLedStringBinaryPrefix(String s) {
		return switch (s) {
			case "0b2", "1" -> 1;
			default -> 0;
		};
	}

	int digitLedStringsNotNumbers(String s) {
		return switch (s) {
			case "1080p" -> 1;
			case "4k" -> 2;
			default -> 0;
		};
	}

	int doubleSorted(double x) {
		return switch (x) {
			case 9.5 -> 1;
			case 10.0 -> 2;
			default -> 0;
		};
	}

	int emptyStringFirst(String s) {
		return switch (s) {
			case "" -> 1;
			case "b" -> 2;
			default -> 0;
		};
	}

	void emptySwitch(int x) {
		switch (x) {
		}
	}

	int enumSorted(Thread.State state) {
		return switch (state) {
			case BLOCKED -> 1;
			case NEW -> 2;
			case TERMINATED -> 3;
			default -> 0;
		};
	}

	int fallThroughSorted(int x) {
		switch (x) {
			case 1:
			case 2:
				return 10;
			case 3:
			case 4:
				return 20;
			default:
				return 0;
		}
	}

	int floatSorted(float x) {
		return switch (x) {
			case 9.5f, 10f -> 1;
			default -> 0;
		};
	}

	int hexAllOnesBeforeZero(int x) {
		return switch (x) {
			case 0xFFFFFFFF -> -1;
			case 0 -> 0;
			default -> 1;
		};
	}

	int hexIntMinBeforeIntMax(int x) {
		return switch (x) {
			case 0x80000000, 0x7FFFFFFF -> 1;
			default -> 0;
		};
	}

	long hexLongAllOnesBeforeZero(long x) {
		return switch (x) {
			case 0xFFFFFFFFFFFFFFFFL -> -1;
			case 0L -> 0;
			default -> 1;
		};
	}

	long hexLongMinBeforeLongMax(long x) {
		return switch (x) {
			case 0x8000000000000000L -> 1;
			case 0x7FFFFFFFFFFFFFFFL -> 2;
			default -> 0;
		};
	}

	long hexLongSuffixKeepsUnsignedValue(long x) {
		return switch (x) {
			case 0L -> 0;
			case 0xFFFFFFFFL -> 1;
			default -> 2;
		};
	}

	int hexSorted(int x) {
		return switch (x) {
			case 0x0A -> 10;
			case 0x0F -> 15;
			case 0xFF -> 255;
			default -> 0;
		};
	}

	int intLabelBeforeDigitChar(int x) {
		return switch (x) {
			case 10 -> 1;
			case '9' -> 2;
			default -> 0;
		};
	}

	int intLabelBeforeLowerDigitChar(int x) {
		return switch (x) {
			case 9 -> 1;
			case '5' -> 2;
			default -> 0;
		};
	}

	int leadingDotSorted(double x) {
		return switch (x) {
			case .5, 1.0 -> 1;
			default -> 0;
		};
	}

	int leadingDotSortsByValueNotText(double x) {
		return switch (x) {
			case 0.25, .5 -> 1;
			default -> 0;
		};
	}

	long longSuffixSorted(long x) {
		return switch (x) {
			case 1L -> 1;
			case 10L -> 10;
			case 100L -> 100;
			default -> 0;
		};
	}

	int mixedIntegralFloatingSorted(double x) {
		return switch (x) {
			case 9.5, 10 -> 1;
			default -> 0;
		};
	}

	int namedBeforeNumeric(int x) {
		switch (x) {
			case ALPHA:
			case BETA:
				return 10;
			case 100:
			case 200:
				return 20;
			default:
				return 0;
		}
	}

	int negatedHexAllOnesAfterZero(int x) {
		return switch (x) {
			case 0, -0xFFFFFFFF -> 1;
			default -> 0;
		};
	}

	int negatedHexIntMinBeforeMinusOne(int x) {
		return switch (x) {
			case -0x80000000 -> 1;
			case -1 -> 2;
			default -> 0;
		};
	}

	int negativeFractionsSortByValue(double x) {
		return switch (x) {
			case -.5, -.25 -> 1;
			default -> 0;
		};
	}

	int negativeMixedRadix(int x) {
		return switch (x) {
			case -0xFF -> -255;
			case -077 -> -63;
			case -0b1010 -> -10;
			case -1 -> -1;
			case 0 -> 0;
			case 1 -> 1;
			default -> 0;
		};
	}

	int numericSorted(int x) {
		switch (x) {
			case -2:
				return -2;
			case -1:
				return -1;
			case 0:
				return 0;
			case 1:
				return 1;
			case 10:
				return 10;
			default:
				return -99;
		}
	}

	int octalAllOnesBeforeZero(int x) {
		return switch (x) {
			case 037777777777 -> -1;
			case 0 -> 0;
			default -> 1;
		};
	}

	int octalIntMinFallThrough(int x) {
		switch (x) {
			case 020000000000:
			case 0:
				return 1;
			default:
				return 0;
		}
	}

	long octalLongAllOnesBeforeZero(long x) {
		return switch (x) {
			case 01777777777777777777777L -> -1;
			case 0L -> 0;
			default -> 1;
		};
	}

	int octalSorted(int x) {
		return switch (x) {
			case 010 -> 8;
			case 012 -> 10;
			case 017 -> 15;
			default -> 0;
		};
	}

	int onlyDefault(int x) {
		switch (x) {
			default:
				return 0;
		}
	}

	int patternLabelsAreSkipped(Object o) {
		return switch (o) {
			case Integer i -> 1;
			case String s -> 2;
			default -> 0;
		};
	}

	int signedZeroSorted(double x) {
		return switch (x) {
			case -0.0, 0.0 -> 1;
			default -> 0;
		};
	}

	int stringDigitsSortAsText(String s) {
		return switch (s) {
			case "10" -> 1;
			case "9" -> 2;
			default -> 0;
		};
	}

	int stringFractionsSortAsText(String s) {
		return switch (s) {
			case "10.5", "9.5" -> 1;
			default -> 0;
		};
	}

	int stringHexSortsAsText(String s) {
		return switch (s) {
			case "0x10", "9.5" -> 1;
			default -> 0;
		};
	}

	int stringNonNumberAfterNumberSortsAsText(String s) {
		return switch (s) {
			case "10" -> 1;
			case "9abc" -> 2;
			default -> 0;
		};
	}

	int stringOctalSortsAsText(String s) {
		return switch (s) {
			case "010", "7" -> 1;
			default -> 0;
		};
	}

	int tieSortsAsText(int x) {
		return switch (x) {
			case 0x0A, 10 -> 1;
			default -> 0;
		};
	}

	int unaryPlusSortsByValue(int x) {
		return switch (x) {
			case 9, +10 -> 1;
			default -> 0;
		};
	}

	int underscoreSorted(int x) {
		return switch (x) {
			case 100 -> 100;
			case 1_000 -> 1000;
			case 10_000 -> 10000;
			default -> 0;
		};
	}

	int unparseableSortsAsText(int x) {
		return switch (x) {
			case 0x100000000, 0x2 -> 1;
			default -> 0;
		};
	}
}