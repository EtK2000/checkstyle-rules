package com.etk2000.checkstyle.inputs.switchcaseorder;

// === case: charliteral ===
class InputSwitchOrderCharLiteralViolation {
	static final char CHAR_CONST = 'x';

	int charDigitBeforeNamed(char c) {
		return switch (c) {
			case '0' -> 0;
			case CHAR_CONST -> 99; // violation: Case 'CHAR_CONST' must appear before '0'.
			default -> -1;
		};
	}

	int charMixedCase(char c) {
		return switch (c) {
			case 'b' -> 2;
			case 'A' -> 1; // violation: Case 'A' must appear before 'b'.
			default -> 0;
		};
	}

	int charUnsorted(char c) {
		return switch (c) {
			case 'z' -> 26;
			case 'a' -> 1; // violation: Case 'a' must appear before 'z'.
			default -> 0;
		};
	}

	int letterBeforeDigit(char c) {
		return switch (c) {
			case 'a' -> 1;
			case '0' -> 0; // violation: Case '0' must appear before 'a'.
			default -> -1;
		};
	}

	int uppercaseBeforeDigit(char c) {
		return switch (c) {
			case 'A' -> 1;
			case '0' -> 0; // violation: Case '0' must appear before 'A'.
			default -> -1;
		};
	}
}
// === end ===

// === case: default ===
class InputSwitchOrderViolation {
	static final int ALPHA = 1;

	String alphaWrong(String s) {
		return switch (s) {
			case "beta" -> "b";
			case "alpha" -> "a"; // violation: Case 'alpha' must appear before 'beta'.
			default -> "?";
		};
	}

	int defaultNotLast(int x) {
		switch (x) {
			default:
				return -1;
			case 1: // violation: Case '1' must appear before 'default'.
				return 1;
		}
	}

	String letterBeforeDigitString(String s) {
		return switch (s) {
			case "abc" -> "letters";
			case "0123" -> "num"; // violation: Case '0123' must appear before 'abc'.
			default -> "?";
		};
	}

	int numericBeforeNamed(int x) {
		switch (x) {
			case 100:
				return 20;
			case ALPHA: // violation: Case 'ALPHA' must appear before '100'.
				return 10;
			default:
				return 0;
		}
	}

	int numericWrong(int x) {
		switch (x) {
			case 10:
				return 10;
			case 2: // violation: Case '2' must appear before '10'.
				return 2;
			default:
				return 0;
		}
	}
}
// === end ===

// === case: default_first ===
class InputSwitchOrderDefaultFirstViolation {
	int enhanced(int x) {
		return switch (x) {
			default -> -1;
			case 1 -> 1; // violation: Case '1' must appear before 'default'.
			case 2 -> 2;
		};
	}

	int middleAscending(int x) {
		return switch (x) {
			case 1 -> 1;
			default -> -1;
			case 2 -> 2; // violation: Case '2' must appear before 'default'.
		};
	}

	int middleDescending(int x) {
		switch (x) {
			case 5:
				return 5;
			default:
				return -1;
			case 1: // violation: Case '1' must appear before '5'. // violation: Case '1' must appear before 'default'.
				return 1;
		}
	}

	int traditional(int x) {
		switch (x) {
			default:
				return -1;
			case 1: // violation: Case '1' must appear before 'default'.
				return 1;
			case 2:
				return 2;
		}
	}
}
// === end ===

// === case: digit_led_strings ===
class InputSwitchOrderDigitLedStringsViolation {
	int digitLedStringBinaryPrefixUnsorted(String s) {
		return switch (s) {
			case "1", "0b2" -> 1; // violation: Label '0b2' must appear before '1'.
			default -> 0;
		};
	}

	int digitLedStringsNotNumbersUnsorted(String s) {
		return switch (s) {
			case "4k" -> 2;
			case "1080p" -> 1; // violation: Case '1080p' must appear before '4k'.
			default -> 0;
		};
	}

	int stringDigitsUnsortedAsText(String s) {
		return switch (s) {
			case "9" -> 1;
			case "10" -> 2; // violation: Case '10' must appear before '9'.
			default -> 0;
		};
	}

	int stringNonNumberBeforeNumberSortsAsText(String s) {
		return switch (s) {
			case "9abc" -> 1;
			case "10" -> 2; // violation: Case '10' must appear before '9abc'.
			default -> 0;
		};
	}

	int stringOctalUnsortedAsText(String s) {
		return switch (s) {
			case "7", "010" -> 1; // violation: Label '010' must appear before '7'.
			default -> 0;
		};
	}
}
// === end ===

// === case: empty_string_label ===
class InputSwitchOrderEmptyStringLabelViolation {
	int emptyAfterDefault(String s) {
		return switch (s) {
			default -> 0;
			case "" -> 1; // violation: Case '' must appear before 'default'.
		};
	}

	int emptyAfterLetter(String s) {
		return switch (s) {
			case "b" -> 1;
			case "" -> 2; // violation: Case '' must appear before 'b'.
			default -> 0;
		};
	}
}
// === end ===

// === case: floating_labels ===
class InputSwitchOrderFloatingLabelsViolation {
	int doubleUnsorted(double x) {
		return switch (x) {
			case 10.0 -> 1;
			case 9.5 -> 2; // violation: Case '9.5' must appear before '10.0'.
			default -> 0;
		};
	}

	int floatUnsorted(float x) {
		return switch (x) {
			case 10f, 9.5f -> 1; // violation: Label '9.5f' must appear before '10f'.
			default -> 0;
		};
	}

	int leadingDotUnsorted(double x) {
		return switch (x) {
			case 1.0, .5 -> 1; // violation: Label '.5' must appear before '1.0'.
			default -> 0;
		};
	}

	int mixedIntegralFloating(double x) {
		return switch (x) {
			case 10, 9.5 -> 1; // violation: Label '9.5' must appear before '10'.
			default -> 0;
		};
	}

	int negativeLeadingDotUnsorted(double x) {
		return switch (x) {
			case 0.0, -.5 -> 1; // violation: Label '-.5' must appear before '0.0'.
			default -> 0;
		};
	}

	int signedZero(double x) {
		return switch (x) {
			case 0.0, -0.0 -> 1; // violation: Label '-0.0' must appear before '0.0'.
			default -> 0;
		};
	}
}
// === end ===

// === case: internal ===
class InputSwitchOrderInternalViolation {
	static final int ALPHA = 1;

	int fallThroughWrong(int x) {
		switch (x) {
			case 1: // violation: Label '2' must appear before '3'.
			case 3:
			case 2:
				return 10;

			case 4:
				return 40;

			default:
				return 0;
		}
	}

	String internalAlphaWrong(String s) {
		return switch (s) {
			case "alpha", "beta" -> "ab";
			case "gamma", "delta" -> "gd"; // violation: Label 'delta' must appear before 'gamma'.
			default -> "?";
		};
	}

	int internalLetterBeforeDigit(char c) {
		return switch (c) {
			case 'a', '0' -> 1; // violation: Label '0' must appear before 'a'.
			default -> 0;
		};
	}

	int internalNumericBeforeNamed(int x) {
		return switch (x) {
			case 100, ALPHA -> 10; // violation: Label 'ALPHA' must appear before '100'.
			default -> 0;
		};
	}

	int internalWrong(int x) {
		return switch (x) {
			case 3, 1 -> 10; // violation: Label '1' must appear before '3'.
			case 4, 5 -> 20;
			default -> 0;
		};
	}
}
// === end ===

// === case: mixed_label_kinds ===
class InputSwitchOrderMixedLabelKindsViolation {
	int cycleOrderReportsTheInt(int x) {
		return switch (x) {
			case 10 -> 1;
			case '5' -> 2;
			case 9 -> 3; // violation: Case '9' must appear before '5'.
			default -> 0;
		};
	}

	int intLabelAfterDigitChar(int x) {
		return switch (x) {
			case '9' -> 2;
			case 10 -> 1; // violation: Case '10' must appear before '9'.
			default -> 0;
		};
	}
}
// === end ===

// === case: numeric_edge ===
class InputSwitchOrderNumericEdgeViolation {
	int binaryWrong(int x) {
		return switch (x) {
			case 0b1010 -> 10;
			case 0b0001 -> 1; // violation: Case '0b0001' must appear before '0b1010'.
			default -> 0;
		};
	}

	int hexWrong(int x) {
		return switch (x) {
			case 0xFF -> 255;
			case 0x0A -> 10; // violation: Case '0x0A' must appear before '0xFF'.
			default -> 0;
		};
	}

	long longWrong(long x) {
		return switch (x) {
			case 100L -> 100;
			case 10L -> 10; // violation: Case '10L' must appear before '100L'.
			default -> 0;
		};
	}

	int octalWrong(int x) {
		return switch (x) {
			case 017 -> 15;
			case 010 -> 8; // violation: Case '010' must appear before '017'.
			default -> 0;
		};
	}

	int underscoreWrong(int x) {
		return switch (x) {
			case 1_000 -> 1000;
			case 999 -> 999; // violation: Case '999' must appear before '1_000'.
			default -> 0;
		};
	}
}
// === end ===

// === case: numeric_width_wrap ===
class InputSwitchOrderNumericWidthWrapViolation {
	int binaryAllOnesAfterZero(int x) {
		return switch (x) {
			case 0 -> 0;
			case 0b11111111111111111111111111111111 -> -1; // violation: Case '0b11111111111111111111111111111111' must appear before '0'.
			default -> 1;
		};
	}

	long binaryLongAllOnesAfterZero(long x) {
		return switch (x) {
			case 0L -> 0;
			case 0b1111111111111111111111111111111111111111111111111111111111111111L -> -1; // violation: Case '0b1111111111111111111111111111111111111111111111111111111111111111L' must appear before '0L'.
			default -> 1;
		};
	}

	int decimalIntMinAfterMinusOne(int x) {
		return switch (x) {
			case -1 -> 1;
			case -2147483648 -> 2; // violation: Case '-2147483648' must appear before '-1'.
			default -> 0;
		};
	}

	long decimalLongMinAfterMinusOne(long x) {
		return switch (x) {
			case -1L -> 1;
			case -9223372036854775808L -> 2; // violation: Case '-9223372036854775808L' must appear before '-1L'.
			default -> 0;
		};
	}

	int hexAllOnesAfterZero(int x) {
		return switch (x) {
			case 0 -> 0;
			case 0xFFFFFFFF -> -1; // violation: Case '0xFFFFFFFF' must appear before '0'.
			default -> 1;
		};
	}

	int hexIntMaxBeforeIntMin(int x) {
		return switch (x) {
			case 0x7FFFFFFF, 0x80000000 -> 1; // violation: Label '0x80000000' must appear before '0x7FFFFFFF'.
			default -> 0;
		};
	}

	long hexLongAllOnesAfterZero(long x) {
		return switch (x) {
			case 0L -> 0;
			case 0xFFFFFFFFFFFFFFFFL -> -1; // violation: Case '0xFFFFFFFFFFFFFFFFL' must appear before '0L'.
			default -> 1;
		};
	}

	long hexLongMaxBeforeLongMin(long x) {
		return switch (x) {
			case 0x7FFFFFFFFFFFFFFFL -> 1;
			case 0x8000000000000000L -> 2; // violation: Case '0x8000000000000000L' must appear before '0x7FFFFFFFFFFFFFFFL'.
			default -> 0;
		};
	}

	long hexLongSuffixZeroAfterUnsigned(long x) {
		return switch (x) {
			case 0xFFFFFFFFL -> 1;
			case 0L -> 0; // violation: Case '0L' must appear before '0xFFFFFFFFL'.
			default -> 2;
		};
	}

	int negatedHexAllOnesBeforeZero(int x) {
		return switch (x) {
			case -0xFFFFFFFF, 0 -> 1; // violation: Label '0' must appear before '-0xFFFFFFFF'.
			default -> 0;
		};
	}

	int negatedHexIntMinAfterMinusOne(int x) {
		return switch (x) {
			case -1 -> 1;
			case -0x80000000 -> 2; // violation: Case '-0x80000000' must appear before '-1'.
			default -> 0;
		};
	}

	int octalAllOnesAfterZero(int x) {
		return switch (x) {
			case 0 -> 0;
			case 037777777777 -> -1; // violation: Case '037777777777' must appear before '0'.
			default -> 1;
		};
	}

	int octalIntMinFallThroughUnsorted(int x) {
		switch (x) {
			case 0: // violation: Label '020000000000' must appear before '0'.
			case 020000000000:
				return 1;
			default:
				return 0;
		}
	}

	long octalLongAllOnesAfterZero(long x) {
		return switch (x) {
			case 0L -> 0;
			case 01777777777777777777777L -> -1; // violation: Case '01777777777777777777777L' must appear before '0L'.
			default -> 1;
		};
	}

	int tieFallsBackToText(int x) {
		return switch (x) {
			case 10, 0x0A -> 1; // violation: Label '0x0A' must appear before '10'.
			default -> 0;
		};
	}

	int unaryPlusUnsorted(int x) {
		return switch (x) {
			case +10, 9 -> 1; // violation: Label '9' must appear before '10'.
			default -> 0;
		};
	}
}
// === end ===

// === case: pattern_labels ===
class InputSwitchOrderPatternLabelsViolation {
	record Point(int x, int y) {}

	int guardedPatternBetweenConstantsUnsorted(Object o) {
		return switch (o) {
			case Thread.State.NEW -> 1;
			case Integer i when i > 0 -> 2;
			case Thread.State.BLOCKED -> 3; // violation: Case 'BLOCKED' must appear before 'NEW'.
			default -> 0;
		};
	}

	int patternBetweenConstantsUnsorted(Object o) {
		return switch (o) {
			case Thread.State.NEW -> 1;
			case Integer i -> 2;
			case Thread.State.BLOCKED -> 3; // violation: Case 'BLOCKED' must appear before 'NEW'.
			default -> 0;
		};
	}

	int recordPatternBetweenConstantsUnsorted(Object o) {
		return switch (o) {
			case Thread.State.NEW -> 1;
			case Point(int x, int y) -> 2;
			case Thread.State.BLOCKED -> 3; // violation: Case 'BLOCKED' must appear before 'NEW'.
			default -> 0;
		};
	}
}
// === end ===