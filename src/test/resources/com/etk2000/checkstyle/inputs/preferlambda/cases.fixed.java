// === case: main ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathListArrayDiamond
// imports: com.etk2000.checkstyle.testhelpers.ClasspathObjectStringDiamond
// imports: com.etk2000.checkstyle.testhelpers.ClasspathParamSubstitutedDiamond
// imports: com.etk2000.checkstyle.testhelpers.ClasspathRawListArrayDiamond
// imports: com.etk2000.checkstyle.testhelpers.ClasspathSharedBoxDiamond
// imports: com.etk2000.checkstyle.testhelpers.ClasspathWildcardListDiamond
// imports: java.util.List
// imports: java.util.function.Supplier
class InputPreferLambdaViolation {
	void constructorTypeArgs() {
		final Runnable r = new <String>Runnable() {
			@Override
			public void run() {
				System.out.println("constructor type args");
			}
		};
	}

	void constructorTypeArgsBothLevels() {
		final Supplier<String> s = new <String>Supplier<String>() {
			@Override
			public String get() {
				return "both levels";
			}
		};
	}

	void covariantDiamond() {
		final ClasspathObjectStringDiamond d = new ClasspathObjectStringDiamond() {
			@Override
			public String m() {
				return "covariant";
			}
		};
	}

	void genericArrayDiamond() {
		final ClasspathListArrayDiamond d = new ClasspathListArrayDiamond() {
			@Override
			public List<String>[] m() {
				return null;
			}
		};
	}

	void lambdaCandidates() {
		final Runnable r = new Runnable() {
			@Override
			public void run() {
				System.out.println("hello");
			}
		};
		final Supplier<String> s = new Supplier<>() {
			@Override
			public String get() {
				return "world";
			}
		};
		final var t = new Thread(new Runnable() {
			@Override
			public void run() {
				System.out.println("argument");
			}
		});
	}

	void paramSubstitutedDiamond() {
		final ClasspathParamSubstitutedDiamond d = new ClasspathParamSubstitutedDiamond() {
			@Override
			public void m(String value) {
				System.out.println(value);
			}
		};
	}

	void qualifiedAnonymousClass() {
		final Runnable r = new Runnable() {
			@Override
			public void run() {
				System.out.println("qualified");
			}
		};
	}

	void qualifiedThis() {
		final Runnable r = new Runnable() {
			@Override
			public void run() {
				System.out.println(InputPreferLambdaViolation.this.toString());
			}
		};
	}

	void rawArrayDiamond() {
		final ClasspathRawListArrayDiamond d = new ClasspathRawListArrayDiamond() {
			@Override
			public List<String>[] m() {
				return null;
			}
		};
	}

	void sharedTypeVariableDiamond() {
		final ClasspathSharedBoxDiamond<String> s = new ClasspathSharedBoxDiamond<>() {
			@Override
			public String m() {
				return "shared";
			}
		};
	}

	void wildcardArgumentDiamond() {
		final ClasspathWildcardListDiamond d = new ClasspathWildcardListDiamond() {
			@Override
			public List<Integer> m() {
				return null;
			}
		};
	}
}
// === end ===