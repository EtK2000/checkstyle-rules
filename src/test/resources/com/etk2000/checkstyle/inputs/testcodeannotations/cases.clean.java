package com.etk2000.checkstyle.inputs.testcodeannotations;

import java.util.List;

class InputTestCodeAnnotationsClean {
	@CheckReturnValue
	abstract static class ClassLevelCheckReturnValue {
		@Nonnull
		abstract String abstractText();

		int pure() {
			return 1;
		}
	}

	@ParametersAreNonnullByDefault
	static class ClassLevelNonnull {
		static class Nested {
			void nested(String s) {}
		}

		void parameter(String s) {}
	}

	@MethodSource
	@interface BareSourceOnAnnotationType {}

	@CheckReturnValue
	@interface CheckedAnnotationType {
		class Nested {
			int pure() {
				return 1;
			}
		}
	}

	@CheckReturnValue
	enum CheckedEnum {
		A;

		int pure() {
			return 1;
		}
	}

	@CheckReturnValue
	interface CheckedInterface {
		default int pure() {
			return 1;
		}
	}

	@CheckReturnValue
	record CheckedRecord(int x) {
		int pure() {
			return 1;
		}
	}

	interface Contract {
		@Nonnull
		String abstractText(@Nonnull String s);
	}

	@MethodSource("")
	@interface EmptySourceOnAnnotationType {}

	@ParametersAreNonnullByDefault
	enum NonnullEnum {
		A;

		void parameter(String s) {}
	}

	@ParametersAreNonnullByDefault
	interface NonnullInterface {
		default void parameter(String s) {}
	}

	@NotNullByDefault
	@interface NonnullAnnotationType {
		class Nested {
			void parameter(String s) {}
		}
	}

	@ParametersAreNonnullByDefault
	record NonnullRecord(String name) {
		void parameter(String s) {}
	}

	@NotNullByDefault
	static class NotNullDefaults {
		String field;

		NotNullDefaults(String s) {
			field = s;
		}

		@CheckReturnValue
		String text() {
			return "a";
		}
	}

	@ParametersAreNonnullByDefault
	static class ParameterDefaults {
		ParameterDefaults(String s) {
			System.out.println(s);
		}
	}

	@NotNullByDefault
	record NotNullRecord(String name) {}

	record AnnotatedComponents(@Nonnull String name, String @Nonnull [] values, int count) {
		@Override
		public String name() {
			return name;
		}
	}

	static class AnnotatedConstructor {
		AnnotatedConstructor(@Nullable String s, int count) {
			System.out.println(s + count);
		}
	}

	interface Constants {
		String NAME = "a";
	}

	@interface WithElement {
		String value();
	}

	static final String STATIC_FINAL_INLINE = "a";

	@AfterAll
	static void afterAll(String s) {}

	@AfterClass
	static void afterClass(String s) {}

	@BeforeAll
	static void beforeAll(String s) {}

	@BeforeClass
	static void beforeClass(String s) {}

	@DataProvider
	static Object[] dataProvider() {
		return new Object[]{1};
	}

	static String[] defaultSource() {
		return new String[]{"a"};
	}

	static String[] emptySource() {
		return new String[]{"a"};
	}

	static String[] external(String s) {
		return new String[]{"a"};
	}

	static String[] first() {
		return new String[]{"a"};
	}

	@Parameters
	static Object[] parameters() {
		return new Object[]{1};
	}

	static String[] second() {
		return new String[]{"a"};
	}

	static String[] signature(String s) {
		return new String[]{"a"};
	}

	final int finalCount = 1;
	final String finalInline = "a";
	int count;
	@Nonnull
	String annotated = "a";
	@Nullable
	String nullable;
	String @Nonnull [] typeUse = {"a"};

	@After
	void after(String s) {}

	@AfterEach
	void afterEach(TestInfo info) {}

	@AfterGroups
	void afterGroups(String s) {}

	@AfterMethod
	void afterMethod(String s) {}

	@AfterSuite
	void afterSuite(String s) {}

	@AfterTest
	void afterTest(String s) {}

	void annotatedParameters(@CheckForNull String a, @NonNull String b, @Nonnull String c, @NotNull String d, @Nullable String e) {}

	void anonymousOverride() {
		System.out.println(new Object() {
			@Override
			public String toString() {
				return "a";
			}
		});
	}

	@Before
	void before(String s) {}

	@BeforeEach
	int beforeEach() {
		return 1;
	}

	@BeforeGroups
	void beforeGroups(String s) {}

	@BeforeMethod
	void beforeMethod(String s) {}

	@BeforeSuite
	void beforeSuite(String s) {}

	@BeforeTest
	void beforeTest(String s) {}

	int callResult(@Nonnull List<String> list) {
		return list.size();
	}

	@CheckResult
	int checkResult() {
		return 1;
	}

	@CheckReturnValue
	int checkReturnValue() {
		return 1;
	}

	@MethodSource
	@ParameterizedTest
	void defaultSource(@Nonnull String s) {}

	@MethodSource("")
	@ParameterizedTest
	void emptySource(@Nonnull String s) {}

	@MethodSource("com.example.Other#external")
	@ParameterizedTest
	void externalSource(@Nonnull String s) {}

	<T> void generic(@Nullable T value) {}

	int increment(int x) {
		return ++x;
	}

	int localVariable() {
		final var y = 1;
		return y;
	}

	@MethodSource({"first", "second"})
	@ParameterizedTest
	void multipleSources(@Nonnull String s) {}

	@Nonnull
	Object newObject() {
		return new Object();
	}

	void primitives(boolean a, byte b, char c, double d, float e, int f, long g, short h) {}

	void receiver(InputTestCodeAnnotationsClean this) {}

	@RepeatedTest(2)
	int repeated(RepetitionInfo info) {
		return 1;
	}

	@MethodSource("signature(java.lang.String)")
	@ParameterizedTest
	void signatureSource(@Nonnull String s) {}

	@Test
	int test(@TempDir Path dir) {
		return 1;
	}

	@TestFactory
	String[] testFactory(TestInfo info) {
		return new String[]{"a"};
	}

	@TestTemplate
	void testTemplate(String s) {}

	int throwing() {
		throw new IllegalStateException();
	}

	@Override
	public String toString() {
		return "a";
	}

	void typeUseOnArray(String @Nonnull [] values) {}

	@CheckReturnValue
	String @Nonnull [] typeUseReturn() {
		return new String[]{"a"};
	}

	void unchecked(@Nonnull List<String> list) {
		list.forEach(item -> System.out.println(item));
		try {
			System.out.println(list);
		}
		catch (RuntimeException e) {
			System.out.println(e);
		}
	}

	void varargs(@Nonnull String... values) {}
}