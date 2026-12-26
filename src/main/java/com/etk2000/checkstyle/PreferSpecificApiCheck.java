package com.etk2000.checkstyle;

import com.etk2000.checkstyle.ast.AstQuery;
import com.etk2000.checkstyle.ast.AstResolve;
import com.etk2000.checkstyle.ast.AstText;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.FullIdent;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import java.io.File;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Checkstyle check that flags generic API calls where a more specific
 * method is available. Currently detects:
 * <ul>
 *     <li>{@code assertEquals(true/false, x)} -> use {@code assertTrue(x)} / {@code assertFalse(x)}</li>
 *     <li>{@code assertEquals(null, x)} -> use {@code assertNull(x)}</li>
 *     <li>{@code assertNotEquals(true/false, x)} -> use {@code assertFalse(x)} / {@code assertTrue(x)}</li>
 *     <li>{@code assertNotEquals(null, x)} -> use {@code assertNotNull(x)}</li>
 *     <li>{@code assertSame(null, x)} -> use {@code assertNull(x)}</li>
 *     <li>{@code assertNotSame(null, x)} -> use {@code assertNotNull(x)}</li>
 *     <li>{@code Collections.sort(list)} -> use {@code list.sort(...)} (API 24+)</li>
 *     <li>{@code Collections.emptyList()} -> use {@code List.of()} (API 30+)</li>
 *     <li>{@code Collections.emptyMap()} -> use {@code Map.of()} (API 30+)</li>
 *     <li>{@code Collections.emptySet()} -> use {@code Set.of()} (API 30+)</li>
 *     <li>{@code Collections.singleton(x)} -> use {@code Set.of(x)} (API 30+)</li>
 *     <li>{@code Collections.singletonList(x)} -> use {@code List.of(x)} (API 30+)</li>
 *     <li>{@code Collections.singletonMap(k, v)} -> use {@code Map.of(k, v)} (API 30+)</li>
 *     <li>{@code Collections.unmodifiableList(x)} -> use {@code List.copyOf(x)} (API 31+)</li>
 *     <li>{@code Collections.unmodifiableMap(x)} -> use {@code Map.copyOf(x)} (API 31+)</li>
 *     <li>{@code Collections.unmodifiableSet(x)} -> use {@code Set.copyOf(x)} (API 31+)</li>
 *     <li>{@code .collect(Collectors.toUnmodifiableList())} -> use {@code .toList()} (API 34+). Not
 *     {@code Collectors.toList()}, whose list is mutable where {@code Stream.toList()}'s is not</li>
 *     <li>{@code .equals("")} -> use {@code .isEmpty()} (only when the receiver is a {@code String})</li>
 *     <li>{@code .get(0)} -> use {@code .getFirst()}</li>
 *     <li>{@code .get(size() - 1)} -> use {@code .getLast()}</li>
 *     <li>{@code .remove(0)} -> use {@code .removeFirst()} (only when the receiver is a {@code List})</li>
 *     <li>{@code .remove(size() - 1)} -> use {@code .removeLast()} (same)</li>
 *     <li>{@code .indexOf(str) != -1} / {@code >= 0} / {@code > -1} -> use {@code .contains(str)}</li>
 *     <li>{@code .indexOf(str) == -1} / {@code < 0} / {@code <= -1} -> use {@code !.contains(str)}</li>
 *     <li>{@code .indexOf("x")} / {@code .lastIndexOf("x")} -> use the {@code char} overload {@code .indexOf('x')} (only when the receiver declares it)</li>
 *     <li>{@code .keySet().contains(k)} -> use {@code .containsKey(k)}</li>
 *     <li>{@code .replaceAll("literal", x)} -> use {@code .replace("literal", x)} (when no regex chars)</li>
 *     <li>{@code .size() == 0} / {@code .size() != 0} / {@code .length() == 0} / {@code .length() != 0} -> use {@code .isEmpty()} / {@code !.isEmpty()}</li>
 *     <li>{@code .stream().count()} -> use {@code .size()}</li>
 *     <li>{@code .stream().findFirst().isPresent()} -> use {@code !.isEmpty()}</li>
 *     <li>{@code .stream().forEach(...)} -> use {@code .forEach(...)} (API 24+)</li>
 *     <li>{@code .toArray(new Type[0])} -> use {@code .toArray(Type[]::new)} (API 33+)</li>
 *     <li>{@code .strip().isEmpty()} -> use {@code .isBlank()} (API 33+)</li>
 *     <li>{@code .strip().length() == 0} -> use {@code .isBlank()} (API 33+)</li>
 *     <li>{@code .values().contains(v)} -> use {@code .containsValue(v)}</li>
 *     <li>{@code Collections.unmodifiableList(Arrays.asList(...))} -> use {@code List.of(...)}</li>
 *     <li>{@code Arrays.asList(...)} -> use {@code List.of(...)} (API 30+)</li>
 *     <li>{@code String.format("...", args)} -> use {@code "...".formatted(args)} (API 34+)</li>
 *     <li>{@code String.format("...")} -> use the literal directly, when it spells no {@code %} (API 34+)</li>
 * </ul>
 * The collection factory rules ({@code Arrays.asList}, {@code Collections.empty*},
 * {@code singleton*} and {@code unmodifiable*}, {@code toUnmodifiableList}) report only a rewrite
 * that keeps the code's runtime behavior ({@link CollectionRewriteSafety}).
 * <p>
 * Suppresses {@code .get(0)} when the same receiver also calls
 * {@code .get(N)} with other indices in the same method scope
 * (sequential access pattern).
 * <p>
 * The collection-shape rules ({@code contains}, {@code getFirst}, {@code getLast},
 * {@code removeFirst}, {@code removeLast}) use reflection to verify the receiver's type declares
 * the suggested method, or for {@code remove} is a {@code java.util.List}, before flagging. The
 * assertion, {@code Collections}, {@code Arrays.asList} and {@code String.format} rules name the
 * class they rewrite, so they have no receiver to verify.
 */
public class PreferSpecificApiCheck extends AbstractResolvingCheck {
	/**
	 * Which rewrite the check reported at a position. The fixer dispatches on this, so two rewrites
	 * that read differently must never share a constant.
	 */
	public enum ApiRule {
		ARRAYS_AS_LIST,
		ASSERT,
		COLLECT_TO_LIST,
		COLLECTIONS_COPY_OF,
		COLLECTIONS_FACTORY,
		COLLECTIONS_SORT,
		EQUALS_EMPTY,
		GET_FIRST,
		GET_LAST,
		INDEX_OF_CHAR,
		INDEX_OF_CONTAINS,
		MAP_CHAIN,
		REMOVE_FIRST,
		REMOVE_LAST,
		REPLACE_ALL,
		SIZE_IS_EMPTY,
		STREAM_COUNT,
		STREAM_FIND_FIRST,
		STREAM_FOR_EACH,
		STRING_FORMAT_FORMATTED,
		STRING_FORMAT_STRIP,
		STRIP_IS_BLANK,
		STRIP_LENGTH_IS_BLANK,
		TO_ARRAY_GENERATOR,
		UNMODIFIABLE_AS_LIST
	}

	/**
	 * The rewrite the check reported at a position, and the node it reported on: a
	 * {@code METHOD_CALL} positioned on its own {@code (}, or a comparison positioned on its
	 * operator. Those two characters never coincide, which is what lets one position name one rule.
	 *
	 * <p>{@code replacement} is the target spelling for the rules whose own detector already
	 * computes it, and null for the rules whose rewrite is fixed by the constant alone.
	 *
	 * @see #locateAt
	 */
	public record ApiTarget(
			@Nonnull ApiRule rule,
			@Nonnull DetailAST node,
			@Nullable String replacement,
			@Nullable DetailAST argument
	) {}

	/** What an unqualified assertion's rewrite needs from the static imports ({@link #assertImportFor}). */
	public enum AssertImport {
		/** A single static import of the replacement from the call's holder. */
		ADD,
		/** Nothing the rewrite can add keeps every call binding where it does. */
		CONFLICT,
		/** The replacement already binds to the holder. */
		NONE,
		/** An enclosing class may declare or inherit a method of the replacement's name, which a bare call of it would bind to. */
		SHADOWED
	}

	/**
	 * How a simplifiable assertion rewrites: the method to call instead, the literal spelling the
	 * message quotes, and the {@code ELIST} child holding that literal, which the rewrite drops.
	 */
	private record AssertSimplification(
			@Nonnull String replacement,
			@Nonnull String literal,
			@Nonnull DetailAST argument
	) {}

	private static final ApiLevel API_CHAR_SEQUENCE_IS_EMPTY = new ApiLevel(35, 15);
	private static final ApiLevel API_COLLECTION_FACTORY = new ApiLevel(30, 9);
	private static final ApiLevel API_COPY_OF = new ApiLevel(31, 10);
	private static final ApiLevel API_FOR_EACH = new ApiLevel(24, 8);
	private static final ApiLevel API_FORMATTED = new ApiLevel(34, 15);
	private static final ApiLevel API_GET_FIRST_LAST = new ApiLevel(35, 21);
	private static final ApiLevel API_IS_BLANK = new ApiLevel(33, 11);
	private static final ApiLevel API_STREAM_TO_LIST = new ApiLevel(34, 16);
	private static final ApiLevel API_TO_ARRAY_GENERATOR = new ApiLevel(33, 11);
	private static final List<String> INT_INT_PARAMETERS = List.of("int", "int");
	private static final List<String> INT_PARAMETER = List.of("int");
	/** The annotation members that name the exceptions a test method has to throw ({@link #expectsApart}). */
	private static final Set<String> EXPECTING_MEMBERS = Set.of("expected", "expectedExceptions");
	/**
	 * The catch types that may take what a positional {@code get}/{@code remove} on an empty list throws:
	 * {@link IndexOutOfBoundsException}, its {@link ArrayIndexOutOfBoundsException} from an array-backed
	 * list, and their supertypes ({@link #catchesIndexErrorApart}).
	 */
	private static final Set<String> INDEX_ERROR_CATCHERS = Set.of(
			"ArrayIndexOutOfBoundsException",
			"Exception",
			"IndexOutOfBoundsException",
			"RuntimeException",
			"Throwable"
	);
	/** The catch types that take what {@code getFirst()} and its kin throw on an empty list ({@link #catchesIndexErrorApart}). */
	private static final Set<String> NO_SUCH_ELEMENT_CATCHERS =
			Set.of("Exception", "NoSuchElementException", "RuntimeException", "Throwable");
	/**
	 * The catch types that take an {@link IndexOutOfBoundsException} that is no
	 * {@link ArrayIndexOutOfBoundsException} ({@link #catchesArrayIndexErrorApart}).
	 */
	private static final Set<String> PLAIN_INDEX_ERROR_CATCHERS =
			Set.of("Exception", "IndexOutOfBoundsException", "RuntimeException", "Throwable");
	/** The {@code java.util} interfaces a rewrite calls through ({@link #replacementWhereNameFree}). */
	private static final Set<String> REPLACEMENT_TYPE_NAMES = Set.of("List", "Map", "Set");
	private static final String ARRAYS_FQCN = "java.util.Arrays";
	private static final String COLLECTIONS_FQCN = "java.util.Collections";
	private static final String COLLECTORS_FQCN = "java.util.stream.Collectors";
	private static final String JAVA_UTIL_PREFIX = "java.util.";
	private static final String LIST_FQCN = "java.util.List";
	private static final String MSG_ASSERT = "prefer.api.assert";
	private static final String MSG_METHOD = "prefer.replacement";
	private static final String MSG_METHOD_WARNING = "prefer.replacement.warning";

	@CheckReturnValue
	private static int argumentCount(@Nullable DetailAST elist) {
		return elist == null ? 0 : AstQuery.countArguments(elist);
	}

	/** The first of {@code slots} whose expression, parentheses aside, is a literal of {@code type}. */
	@CheckReturnValue
	@Nullable
	private static DetailAST argumentWithLiteral(@Nonnull List<DetailAST> slots, int type) {
		for (var argument : slots) {
			final var inner = AstQuery.unwrapParensAndExpr(argument);
			if (inner != null && inner.getType() == type)
				return argument;
		}
		return null;
	}

	/**
	 * What rewriting the unqualified assertion {@code call}, whose holder is {@link #junitHolderFqcn},
	 * to {@code replacement} needs from the static imports, so the replacement binds to that holder
	 * and no other call of that name moves:
	 * <ul>
	 *     <li>{@link AssertImport#NONE} when a single static import of it from the holder is there, or
	 *     the holder's wildcard is and no other static wildcard may declare it.</li>
	 *     <li>{@link AssertImport#ADD} otherwise: a single static import shadows every static wildcard
	 *     (JLS 6.4.1), which also settles a name another wildcard may declare.</li>
	 *     <li>{@link AssertImport#CONFLICT} when a single static import brings the name from another
	 *     class, since the call would then bind among both; when adding the import would move a call
	 *     of the same name that another wildcard may bind today; and when an import is needed while
	 *     the file imports anything from the other JUnit class. One fix pass sees only the imports it
	 *     started from, so a second fix could add the same name from that class, and two single
	 *     static imports of one name make each call of it ambiguous.</li>
	 *     <li>{@link AssertImport#SHADOWED}, before any of those, when an enclosing class may declare
	 *     or inherit the name (JLS 15.12.1): the bare replacement would bind there, whatever is
	 *     imported.</li>
	 * </ul>
	 */
	@CheckReturnValue
	@Nonnull
	public static AssertImport assertImportFor(@Nonnull DetailAST call, @Nonnull String replacement) {
		if (ProvenTypes.forRoot(AstQuery.fileRoot(call)).enclosingClassMayDeclare(call, replacement))
			return AssertImport.SHADOWED;

		final var holder = junitHolderFqcn(call);
		final var other = PreferExactAssertionCheck.ASSERT_FQCN.equals(holder)
				? PreferExactAssertionCheck.ASSERTIONS_FQCN
				: PreferExactAssertionCheck.ASSERT_FQCN;
		var imported = false;
		var otherJunit = false;
		var shadowed = false;
		var wildcard = false;
		for (var fqn : PreferExactAssertionCheck.staticImportFqns(call)) {
			final var owner = PreferExactAssertionCheck.staticImportClassFqn(fqn);
			final var member = PreferExactAssertionCheck.staticImportMember(fqn);
			if (member == null) {
				if (holder.equals(owner))
					wildcard = true;
				else if (other.equals(owner)) {
					otherJunit = true;
					shadowed = true;
				}
				else if (!Boolean.FALSE.equals(ReflectionUtil.declaresMethodNamed(owner, replacement)))
					shadowed = true;
			}
			else if (member.equals(replacement)) {
				if (!holder.equals(owner))
					return AssertImport.CONFLICT;
				imported = true;
			}
			else if (other.equals(owner))
				otherJunit = true;
		}
		if (imported || wildcard && !shadowed)
			return AssertImport.NONE;
		return otherJunit || shadowed && hasBareCall(call, replacement) ? AssertImport.CONFLICT : AssertImport.ADD;
	}

	/**
	 * How a call like {@code assertEquals(true, x)} or {@code assertNotEquals(null, x)} simplifies,
	 * or {@code null} if the call is not a simplifiable assertion. Handles both static-import
	 * ({@code assertEquals}) and qualified ({@code Assert.assertEquals}) forms, as well as
	 * {@code assertSame}/{@code assertNotSame} with {@code null}.
	 *
	 * <p>The literal is looked for only in the two slots that hold the compared values, which in a
	 * 3-arg call depends on the holder: JUnit 4 puts the message first, JUnit 5 last. A call that
	 * does not resolve to either has no simplification. A {@code true}/{@code false} literal needs
	 * the other compared value to be proven {@code boolean}: {@code assertTrue}/{@code assertFalse}
	 * take nothing else, and a {@code Boolean} would trade {@code assertNotEquals}' pass on null for
	 * an unboxing exception.
	 *
	 * <p>{@code argument} is returned from here rather than re-found by the caller because which
	 * argument matched is a precedence decision (null before true before false, and within each, the
	 * expected slot before the actual), and a second copy of that precedence would be a second thing
	 * to keep in step.
	 */
	@CheckReturnValue
	@Nullable
	private static AssertSimplification assertionSimplification(
			@Nonnull DetailAST methodCall, @Nonnull ProvenTypes types
	) {
		final var methodName = AstQuery.getMethodName(methodCall);
		if (methodName == null)
			return null;

		final var isEquals = "assertEquals".equals(methodName) || "assertSame".equals(methodName);
		final var isNotEquals = "assertNotEquals".equals(methodName) || "assertNotSame".equals(methodName);
		if (!isEquals && !isNotEquals)
			return null;

		final var isSame = "assertSame".equals(methodName) || "assertNotSame".equals(methodName);

		final var arguments = AstQuery.argumentsIn(methodCall);
		if (arguments.size() != 2 && arguments.size() != 3)
			return null;
		if (argumentWithLiteral(arguments, TokenTypes.LITERAL_NULL) == null
				&& argumentWithLiteral(arguments, TokenTypes.LITERAL_TRUE) == null
				&& argumentWithLiteral(arguments, TokenTypes.LITERAL_FALSE) == null)
			return null;

		final var holder = junitHolderFqcn(methodCall);
		if (holder == null || !bindsToImports(methodCall, methodName, types))
			return null;

		final List<DetailAST> slots;
		if (arguments.size() == 2)
			slots = arguments;
		else if (PreferExactAssertionCheck.ASSERTIONS_FQCN.equals(holder))
			slots = arguments.subList(0, 2);
		else
			slots = arguments.subList(1, 3);

		final var nullArg = argumentWithLiteral(slots, TokenTypes.LITERAL_NULL);
		if (nullArg != null)
			return new AssertSimplification(isEquals ? "assertNull" : "assertNotNull", "null", nullArg);

		if (isSame)
			return null;

		final var trueArg = argumentWithLiteral(slots, TokenTypes.LITERAL_TRUE);
		if (trueArg != null) {
			return otherSlotIsBoolean(slots, trueArg, types)
					? new AssertSimplification(isEquals ? "assertTrue" : "assertFalse", "true", trueArg)
					: null;
		}

		final var falseArg = argumentWithLiteral(slots, TokenTypes.LITERAL_FALSE);
		return falseArg != null && otherSlotIsBoolean(slots, falseArg, types)
				? new AssertSimplification(isEquals ? "assertFalse" : "assertTrue", "false", falseArg)
				: null;
	}

	/**
	 * Whether {@code argument} is a method call argument beside a class literal whose simple name is
	 * in only one of {@code oneCatchers} and {@code otherCatchers} ({@link #catchesApart}), or, for
	 * {@code assertThrowsExactly}, which takes no subclass, in either.
	 */
	@CheckReturnValue
	private static boolean besideClassLiteralTakingOne(
			@Nonnull DetailAST argument,
			@Nonnull Set<String> oneCatchers,
			@Nonnull Set<String> otherCatchers
	) {
		final var elist = argument.getParent();
		if (elist.getType() != TokenTypes.ELIST || elist.getParent().getType() != TokenTypes.METHOD_CALL)
			return false;

		final var exactly = "assertThrowsExactly".equals(AstQuery.getMethodName(elist.getParent()));
		for (var sibling = elist.getFirstChild(); sibling != null; sibling = sibling.getNextSibling()) {
			final var name = sibling.getType() == TokenTypes.EXPR ? classLiteralName(sibling.getFirstChild()) : null;
			if (name != null
					&& (oneCatchers.contains(name) != otherCatchers.contains(name)
							|| exactly && oneCatchers.contains(name)))
				return true;
		}
		return false;
	}

	/**
	 * Whether nothing in scope at {@code methodCall} takes its name before the imports
	 * {@link #junitHolderFqcn} reads: for an unqualified call, no enclosing class may declare
	 * {@code methodName} (JLS 15.12.1), and for a bare receiver, no variable or type in scope is
	 * named like it ({@link ProvenTypes#namesImportedType}). A receiver written in full has no
	 * import to be shadowed.
	 */
	@CheckReturnValue
	static boolean bindsToImports(
			@Nonnull DetailAST methodCall, @Nonnull String methodName, @Nonnull ProvenTypes types
	) {
		final var first = methodCall.getFirstChild();
		if (first.getType() == TokenTypes.IDENT)
			return !types.enclosingClassMayDeclare(methodCall, methodName);

		final var receiver = first.getFirstChild();
		return receiver.getType() != TokenTypes.IDENT || types.namesImportedType(receiver, methodCall);
	}

	/**
	 * The rewrite a {@code METHOD_CALL} carries, or null for a call no rule accepts.
	 *
	 * <p>The detectors below are disjoint on method name except where noted, so the order is for
	 * reading rather than precedence. The two that genuinely overlap are split on their own detector's
	 * answer rather than on position: a {@code Collections.unmodifiableList} wrapping an
	 * {@code Arrays.asList} collapses instead of copying, and {@code String.format} strips instead
	 * of reformatting when it has one argument.
	 */
	@CheckReturnValue
	@Nullable
	private static ApiTarget callRuleFor(
			@Nonnull DetailAST call, @Nonnull ProvenTypes types, @Nonnull Set<String> siblingTypes
	) {
		final var assertion = assertionSimplification(call, types);
		if (assertion != null)
			return new ApiTarget(ApiRule.ASSERT, call, assertion.replacement(), assertion.argument());
		if (isCollectToUnmodifiableListCall(call, siblingTypes))
			return whereBehaviorKept(new ApiTarget(ApiRule.COLLECT_TO_LIST, call, null, null), siblingTypes);
		if (isEqualsEmptyString(call))
			return new ApiTarget(ApiRule.EQUALS_EMPTY, call, null, null);
		if (isIndexOfSingleCharStringCall(call)) {
			final var literal = unwrapArgument(call.findFirstToken(TokenTypes.ELIST).getFirstChild());
			return new ApiTarget(ApiRule.INDEX_OF_CHAR, call, null, literal);
		}
		if (mapChainReplacement(call) != null)
			return new ApiTarget(ApiRule.MAP_CHAIN, call, mapChainReplacement(call), null);
		if (isReplaceAllWithLiteral(call)) {
			final var pattern = replaceAllLiteralPattern(call);
			final var replacement = replaceAllReplacementArgument(call);
			final var respelled = pattern != null && replacement.getType() == TokenTypes.STRING_LITERAL
					? replaceAllRespelling(pattern, replacement.getText())
					: null;
			return respelled == null || respelled.equals(replacement.getText())
					? new ApiTarget(ApiRule.REPLACE_ALL, call, null, null)
					: new ApiTarget(ApiRule.REPLACE_ALL, call, respelled, replacement);
		}
		if (isStreamTerminalCall(call, "count"))
			return new ApiTarget(ApiRule.STREAM_COUNT, call, null, null);
		if (isStreamFindFirstIsPresentCall(call))
			return new ApiTarget(ApiRule.STREAM_FIND_FIRST, call, null, null);
		if (isCollectionsSortCall(call, siblingTypes))
			return new ApiTarget(ApiRule.COLLECTIONS_SORT, call, null, null);
		if (isStreamForEachCall(call))
			return new ApiTarget(ApiRule.STREAM_FOR_EACH, call, null, null);
		if (isStandaloneArraysAsListCall(call, siblingTypes))
			return whereBehaviorKept(new ApiTarget(ApiRule.ARRAYS_AS_LIST, call, "List.of", null), siblingTypes);

		final var factory = collectionsFactoryReplacement(call, siblingTypes);
		if (factory != null)
			return whereBehaviorKept(new ApiTarget(ApiRule.COLLECTIONS_FACTORY, call, factory, null), siblingTypes);

		final var copyOf = collectionsCopyOfReplacement(call, siblingTypes);
		if (copyOf != null)
			return whereBehaviorKept(new ApiTarget(copyOfRule(copyOf), call, copyOf, null), siblingTypes);

		if (isStripIsEmptyCall(call))
			return new ApiTarget(ApiRule.STRIP_IS_BLANK, call, null, stripCall(call));

		final var arrayType = toArrayNewZeroType(call);
		if (arrayType != null)
			return new ApiTarget(ApiRule.TO_ARRAY_GENERATOR, call, arrayType, null);

		if (isStringFormatCall(call, siblingTypes)) {
			return argumentCount(call.findFirstToken(TokenTypes.ELIST)) == 1
					? new ApiTarget(ApiRule.STRING_FORMAT_STRIP, call, null, null)
					: new ApiTarget(ApiRule.STRING_FORMAT_FORMATTED, call, null, null);
		}

		return indexedAccessRuleFor(call);
	}

	/**
	 * Whether a {@code try} around {@code call} would hand an exception that the catch types
	 * {@code oneCatchers} may take to another handler than one that {@code otherCatchers} may take:
	 * the first catch clause that may take the one is not the first that takes the other. Only a
	 * {@code try} whose block or resources hold the call counts, up to the nearest member type or
	 * top-level type body. A lambda, anonymous class or local type does not stop the search, since it
	 * may run inside the {@code try} it is written in. A lambda or anonymous class that is a method
	 * call argument also counts as caught apart beside a class literal that tells the two exceptions
	 * apart, as in {@code assertThrows} ({@link #besideClassLiteralTakingOne}), and so does a method
	 * annotated to expect only one of them ({@link #expectsApart}). A catch type is read by its
	 * simple name.
	 */
	@CheckReturnValue
	private static boolean catchesApart(
			@Nonnull DetailAST call, @Nonnull Set<String> oneCatchers, @Nonnull Set<String> otherCatchers
	) {
		var previous = call;
		for (var scope = call.getParent(); scope != null && (scope.getType() != TokenTypes.OBJBLOCK || runsInEnclosingCode(scope));
				previous = scope, scope = scope.getParent()) {
			if (scope.getType() == TokenTypes.METHOD_DEF && expectsApart(scope, oneCatchers, otherCatchers)
					|| scope.getType() == TokenTypes.LAMBDA
							&& besideClassLiteralTakingOne(scope, oneCatchers, otherCatchers)
					|| scope.getType() == TokenTypes.OBJBLOCK && scope.getParent().getType() == TokenTypes.LITERAL_NEW
					&& besideClassLiteralTakingOne(scope.getParent().getParent(), oneCatchers, otherCatchers))
				return true;
			if (scope.getType() != TokenTypes.LITERAL_TRY
					|| previous.getType() != TokenTypes.SLIST
							&& previous.getType() != TokenTypes.RESOURCE_SPECIFICATION)
				continue;

			DetailAST oneHandler = null;
			DetailAST otherHandler = null;
			for (var clause = scope.findFirstToken(TokenTypes.LITERAL_CATCH); clause != null; clause = clause.getNextSibling()) {
				if (clause.getType() != TokenTypes.LITERAL_CATCH)
					continue;

				final var caught = new HashSet<String>();
				final var stack = new ArrayDeque<DetailAST>();
				stack.push(clause.findFirstToken(TokenTypes.PARAMETER_DEF).findFirstToken(TokenTypes.TYPE));
				while (!stack.isEmpty()) {
					final var node = stack.pop();
					if (node.getType() == TokenTypes.IDENT)
						caught.add(node.getText());
					for (var child = node.getFirstChild(); child != null; child = child.getNextSibling())
						stack.push(child);
				}
				if (oneHandler == null && !Collections.disjoint(caught, oneCatchers))
					oneHandler = clause;
				if (otherHandler == null && !Collections.disjoint(caught, otherCatchers))
					otherHandler = clause;
			}
			if (oneHandler != otherHandler)
				return true;
			if (oneHandler != null)
				return false;
		}
		return false;
	}

	/**
	 * Whether a {@code try} around {@code call}, a positional {@code get}, tells the
	 * {@link ArrayIndexOutOfBoundsException} an array-backed list throws apart from the plain
	 * {@link IndexOutOfBoundsException} another throws ({@link #catchesApart}): which of the two a
	 * list throws changes with a collection rewrite.
	 */
	@CheckReturnValue
	static boolean catchesArrayIndexErrorApart(@Nonnull DetailAST call) {
		return catchesApart(call, INDEX_ERROR_CATCHERS, PLAIN_INDEX_ERROR_CATCHERS);
	}

	/**
	 * Whether a {@code try} around {@code call} would hand the {@link IndexOutOfBoundsException} a
	 * positional {@code get}/{@code remove} throws on an empty list to another handler than the
	 * {@code NoSuchElementException} its {@code getFirst()}-style rewrite throws ({@link #catchesApart}).
	 */
	@CheckReturnValue
	private static boolean catchesIndexErrorApart(@Nonnull DetailAST call) {
		return catchesApart(call, INDEX_ERROR_CATCHERS, NO_SUCH_ELEMENT_CATCHERS);
	}

	/** The simple name of the class {@code expression} is the literal of ({@code a.b.Foo.class}), or null for anything else. */
	@CheckReturnValue
	@Nullable
	private static String classLiteralName(@Nonnull DetailAST expression) {
		if (expression.getType() != TokenTypes.DOT || expression.getLastChild().getType() != TokenTypes.LITERAL_CLASS)
			return null;

		final var named = expression.getFirstChild();
		return named.getType() == TokenTypes.DOT ? named.getLastChild().getText() : named.getText();
	}

	/**
	 * Returns the replacement for a {@code Collections.unmodifiableXxx(x)} call,
	 * e.g. {@code "List.copyOf"} for {@code Collections.unmodifiableList(x)},
	 * or {@code null} if the call is not a match or the interface the replacement
	 * calls through would not be the JDK's there ({@link #replacementWhereNameFree}).
	 *
	 * <p>{@code unmodifiableList(Arrays.asList(...))} is the one shape that does not map to a
	 * {@code copyOf}: it answers {@code "List.of"}, since copying the intermediate list is waste.
	 */
	@CheckReturnValue
	@Nullable
	private static String collectionsCopyOfReplacement(
			@Nonnull DetailAST methodCall, @Nonnull Set<String> siblingTypes
	) {
		final var dot = methodCall.findFirstToken(TokenTypes.DOT);
		if (dot == null)
			return null;

		final var receiver = dot.getFirstChild();
		final var method = receiver != null ? receiver.getNextSibling() : null;
		if (receiver == null || method == null)
			return null;

		if (!isClassReceiver(receiver, COLLECTIONS_FQCN, methodCall, siblingTypes))
			return null;
		if (method.getType() != TokenTypes.IDENT)
			return null;

		final var elist = methodCall.findFirstToken(TokenTypes.ELIST);
		if (elist == null || elist.getChildCount() != 1)
			return null;

		if ("unmodifiableList".equals(method.getText()) && isArraysAsListCall(elist.getFirstChild(), siblingTypes))
			return replacementWhereNameFree(methodCall, "List.of", siblingTypes);

		final var prefix = switch (method.getText()) {
			case "unmodifiableList" -> "List.copyOf";
			case "unmodifiableMap" -> "Map.copyOf";
			case "unmodifiableSet" -> "Set.copyOf";
			default -> null;
		};
		return replacementWhereNameFree(methodCall, prefix, siblingTypes);
	}

	/**
	 * Returns the replacement prefix for a {@code Collections} factory call,
	 * e.g. {@code "List.of"} for {@code Collections.emptyList()} or
	 * {@code Collections.singletonList(x)}, or {@code null} if not a match or the
	 * interface the replacement calls through would not be the JDK's there
	 * ({@link #replacementWhereNameFree}).
	 */
	@CheckReturnValue
	@Nullable
	private static String collectionsFactoryReplacement(
			@Nonnull DetailAST methodCall, @Nonnull Set<String> siblingTypes
	) {
		final var dot = methodCall.findFirstToken(TokenTypes.DOT);
		if (dot == null)
			return null;

		final var receiver = dot.getFirstChild();
		final var method = receiver != null ? receiver.getNextSibling() : null;
		if (receiver == null || method == null)
			return null;

		if (!isClassReceiver(receiver, COLLECTIONS_FQCN, methodCall, siblingTypes))
			return null;
		if (method.getType() != TokenTypes.IDENT)
			return null;

		final var elist = methodCall.findFirstToken(TokenTypes.ELIST);
		final var hasArgs = elist != null && elist.getChildCount() > 0;

		final var prefix = switch (method.getText()) {
			case "emptyList" -> hasArgs ? null : "List.of";
			case "emptyMap" -> hasArgs ? null : "Map.of";
			case "emptySet" -> hasArgs ? null : "Set.of";
			case "singleton" -> hasArgs ? "Set.of" : null;
			case "singletonList" -> hasArgs ? "List.of" : null;
			case "singletonMap" -> hasArgs ? "Map.of" : null;
			default -> null;
		};
		return replacementWhereNameFree(methodCall, prefix, siblingTypes);
	}

	/**
	 * The rewrite a comparison carries, or null. The three detectors are disjoint by construction:
	 * {@link #isSizeCall} refuses a {@code length()} whose receiver is a {@code strip} call, which
	 * is the only shape {@link #stripLengthZeroReplacement} accepts, and both require a
	 * {@code size}/{@code length} call where {@link #indexOfContainsReplacement} requires an
	 * {@code indexOf}.
	 */
	@CheckReturnValue
	@Nullable
	private static ApiTarget comparisonRuleFor(@Nonnull DetailAST comparison) {
		final var stripLength = stripLengthZeroReplacement(comparison);
		if (stripLength != null)
			return new ApiTarget(ApiRule.STRIP_LENGTH_IS_BLANK, comparison, stripLength, stripCall(comparison));

		final var isEmpty = isEmptyReplacement(comparison);
		if (isEmpty != null)
			return new ApiTarget(ApiRule.SIZE_IS_EMPTY, comparison, isEmpty, sizeCallFromComparison(comparison));

		final var contains = indexOfContainsReplacement(comparison);
		return contains == null ? null : new ApiTarget(ApiRule.INDEX_OF_CONTAINS, comparison, contains, null);
	}

	/**
	 * The rule a {@link #collectionsCopyOfReplacement} answer rewrites by: an {@code Arrays.asList}
	 * the wrapper holds collapses into {@code List.of}, anything else is copied.
	 */
	@CheckReturnValue
	@Nonnull
	private static ApiRule copyOfRule(@Nonnull String replacement) {
		return "List.of".equals(replacement) ? ApiRule.UNMODIFIABLE_AS_LIST : ApiRule.COLLECTIONS_COPY_OF;
	}

	/**
	 * Whether the types an annotation of {@code methodDef} says the method has to throw take the
	 * exception of {@code oneCatchers} but not that of {@code otherCatchers}, or the other way
	 * around ({@link #catchesApart}): JUnit 4's {@code expected} or TestNG's {@code expectedExceptions}.
	 */
	@CheckReturnValue
	private static boolean expectsApart(
			@Nonnull DetailAST methodDef, @Nonnull Set<String> oneCatchers, @Nonnull Set<String> otherCatchers
	) {
		final var expected = new HashSet<String>();
		for (var member : AstQuery.collectMatching(
				methodDef.findFirstToken(TokenTypes.MODIFIERS),
				node -> node.getType() == TokenTypes.ANNOTATION_MEMBER_VALUE_PAIR
		)) {
			if (!EXPECTING_MEMBERS.contains(member.findFirstToken(TokenTypes.IDENT).getText()))
				continue;
			for (var dot : AstQuery.collectMatching(member, node -> node.getType() == TokenTypes.DOT)) {
				final var name = classLiteralName(dot);
				if (name != null)
					expected.add(name);
			}
		}
		return Collections.disjoint(expected, oneCatchers) != Collections.disjoint(expected, otherCatchers);
	}

	/** Whether the file holding {@code node} makes an unqualified call of {@code methodName}. */
	@CheckReturnValue
	private static boolean hasBareCall(@Nonnull DetailAST node, @Nonnull String methodName) {
		final var calls = AstQuery.collectMatching(
				AstQuery.fileRoot(node),
				n -> n.getType() == TokenTypes.METHOD_CALL
						&& n.getFirstChild().getType() == TokenTypes.IDENT
						&& methodName.equals(n.getFirstChild().getText())
		);
		return !calls.isEmpty();
	}

	/**
	 * The JUnit holder a single-type import of {@code simpleName} brings into the file holding
	 * {@code node}, or null when it brings in another class or there is none. An on-demand import
	 * is not enough: a class of that name in the file's own package would shadow it, and the
	 * package's other source files are not here to rule that out. Whether something in scope at
	 * the call shadows the import is the caller's to ask ({@link ProvenTypes#namesImportedType}).
	 */
	@CheckReturnValue
	@Nullable
	private static String importedJunitType(@Nonnull DetailAST node, @Nonnull String simpleName) {
		String single = null;
		for (var top = AstQuery.fileRoot(node).getFirstChild(); top != null; top = top.getNextSibling()) {
			if (top.getType() != TokenTypes.IMPORT)
				continue;

			final var imported = FullIdent.createFullIdentBelow(top).getText();
			if (imported.endsWith('.' + simpleName))
				single = imported;
		}
		return PreferExactAssertionCheck.isJunitAssertFqcn(single) ? single : null;
	}

	/**
	 * The rewrite a single-argument {@code get}/{@code remove} call carries, or null. The index
	 * decides which end: the literal {@code 0} for the first element, {@code receiver.size() - 1}
	 * for the last, and anything else is not a rewrite at all.
	 */
	@CheckReturnValue
	@Nullable
	private static ApiTarget indexedAccessRuleFor(@Nonnull DetailAST call) {
		final var isGet = isGetCall(call);
		if (!isGet && !isRemoveCall(call))
			return null;

		final var dot = call.findFirstToken(TokenTypes.DOT);
		final var elist = call.findFirstToken(TokenTypes.ELIST);
		if (dot == null || elist == null || elist.getChildCount() != 1)
			return null;

		final var arg = elist.getFirstChild();
		if (isLiteralZero(arg))
			return new ApiTarget(isGet ? ApiRule.GET_FIRST : ApiRule.REMOVE_FIRST, call, null, null);
		if (isSizeMinusOne(arg, dot))
			return new ApiTarget(isGet ? ApiRule.GET_LAST : ApiRule.REMOVE_LAST, call, null, null);
		return null;
	}

	@CheckReturnValue
	@Nonnull
	private static DetailAST indexOfCallFromComparison(@Nonnull DetailAST comparison) {
		final var left = comparison.getFirstChild();
		final var right = left != null ? left.getNextSibling() : null;
		if (left != null && isIndexOfStringCall(left))
			return left.getType() == TokenTypes.EXPR ? left.getFirstChild() : left;
		return right != null && right.getType() == TokenTypes.EXPR ? right.getFirstChild() : right;
	}

	/**
	 * Detects comparisons equivalent to contains/!contains using indexOf
	 * and returns {@code ".contains(...)"} or {@code "!.contains(...)"}
	 * accordingly, or {@code null} if the AST is not an indexOf comparison.
	 */
	@CheckReturnValue
	@Nullable
	private static String indexOfContainsReplacement(@Nonnull DetailAST ast) {
		final var left = ast.getFirstChild();
		final var right = left != null ? left.getNextSibling() : null;
		if (left == null || right == null)
			return null;

		final boolean indexOfOnLeft;
		if (isIndexOfStringCall(left) && (isLiteralNegativeOne(right) || isLiteralZero(right)))
			indexOfOnLeft = true;
		else if (isIndexOfStringCall(right) && (isLiteralNegativeOne(left) || isLiteralZero(left)))
			indexOfOnLeft = false;
		else
			return null;

		final var literal = indexOfOnLeft ? right : left;
		final var isNegOne = isLiteralNegativeOne(literal);

		final var normalizedOp = indexOfOnLeft
				? ast.getType()
				: switch (ast.getType()) {
			case TokenTypes.GE -> TokenTypes.LE;
			case TokenTypes.GT -> TokenTypes.LT;
			case TokenTypes.LE -> TokenTypes.GE;
			case TokenTypes.LT -> TokenTypes.GT;
			default -> ast.getType();
		};

		return switch (normalizedOp) {
			case TokenTypes.EQUAL -> isNegOne ? "!.contains(...)" : null;
			case TokenTypes.GE -> !isNegOne ? ".contains(...)" : null;
			case TokenTypes.GT -> isNegOne ? ".contains(...)" : null;
			case TokenTypes.LE -> isNegOne ? "!.contains(...)" : null;
			case TokenTypes.LT -> !isNegOne ? "!.contains(...)" : null;
			case TokenTypes.NOT_EQUAL -> isNegOne ? ".contains(...)" : null;
			default -> null;
		};
	}

	@CheckReturnValue
	private static boolean isArraysAsListCall(@Nonnull DetailAST ast, @Nonnull Set<String> siblingTypes) {
		final var inner = ast.getType() == TokenTypes.EXPR ? ast.getFirstChild() : ast;
		if (inner == null || inner.getType() != TokenTypes.METHOD_CALL)
			return false;
		final var dot = inner.findFirstToken(TokenTypes.DOT);
		if (dot == null)
			return false;
		final var receiver = dot.getFirstChild();
		final var method = receiver != null ? receiver.getNextSibling() : null;
		return receiver != null && method != null
				&& isClassReceiver(receiver, ARRAYS_FQCN, inner, siblingTypes)
				&& method.getType() == TokenTypes.IDENT && "asList".equals(method.getText());
	}

	/**
	 * Whether {@code receiver}, written before a member of {@code call}, is the simple name of the
	 * JDK class {@code fqcn} denoting that class, as the imports or {@code java.lang} bring it in: no
	 * variable obscures it (JLS 6.4.2), no type in scope shadows it (JLS 6.4.1), and the imports
	 * resolve the name to that very class ({@link ProvenTypes#namesImportedJdkType}). When
	 * {@code siblingTypes} holds the name, a class of the file's package takes it unless a
	 * single-type import names it (JLS 7.5.1).
	 */
	@CheckReturnValue
	static boolean isClassReceiver(
			@Nonnull DetailAST receiver,
			@Nonnull String fqcn,
			@Nonnull DetailAST call,
			@Nonnull Set<String> siblingTypes
	) {
		final var className = fqcn.substring(fqcn.lastIndexOf('.') + 1);
		if (receiver.getType() != TokenTypes.IDENT || !className.equals(receiver.getText()))
			return false;

		final var types = ProvenTypes.forRoot(AstQuery.fileRoot(call));
		return (!siblingTypes.contains(className) || types.importsSingleType(call, className))
				&& types.namesImportedJdkType(receiver, call, fqcn);
	}

	@CheckReturnValue
	private static boolean isCollectionsSortCall(@Nonnull DetailAST methodCall, @Nonnull Set<String> siblingTypes) {
		final var dot = methodCall.findFirstToken(TokenTypes.DOT);
		if (dot == null)
			return false;
		final var receiver = dot.getFirstChild();
		final var method = receiver != null ? receiver.getNextSibling() : null;
		if (receiver == null || method == null)
			return false;
		if (!isClassReceiver(receiver, COLLECTIONS_FQCN, methodCall, siblingTypes))
			return false;
		if (method.getType() != TokenTypes.IDENT || !"sort".equals(method.getText()))
			return false;
		final var elist = methodCall.findFirstToken(TokenTypes.ELIST);
		if (elist == null)
			return false;
		final var argCount = argumentCount(elist);
		return argCount == 1 || argCount == 2;
	}

	private static boolean isCollectToUnmodifiableListCall(
			@Nonnull DetailAST methodCall, @Nonnull Set<String> siblingTypes
	) {
		final var dot = methodCall.findFirstToken(TokenTypes.DOT);
		if (dot == null)
			return false;

		var last = dot.getFirstChild();
		while (last.getNextSibling() != null)
			last = last.getNextSibling();
		if (!"collect".equals(last.getText()))
			return false;

		final var elist = methodCall.findFirstToken(TokenTypes.ELIST);
		if (elist == null || elist.getChildCount() != 1)
			return false;

		final var arg = elist.getFirstChild();
		final var inner = arg.getType() == TokenTypes.EXPR ? arg.getFirstChild() : arg;
		if (inner == null || inner.getType() != TokenTypes.METHOD_CALL)
			return false;

		final var innerDot = inner.findFirstToken(TokenTypes.DOT);
		if (innerDot == null)
			return false;

		final var receiver = innerDot.getFirstChild();
		final var method = receiver != null ? receiver.getNextSibling() : null;
		return receiver != null && method != null
				&& isClassReceiver(receiver, COLLECTORS_FQCN, inner, siblingTypes)
				&& method.getType() == TokenTypes.IDENT
				&& "toUnmodifiableList".equals(method.getText());
	}

	/**
	 * Detects comparisons equivalent to isEmpty/!isEmpty and returns
	 * {@code ".isEmpty()"} or {@code "!.isEmpty()"} accordingly,
	 * or {@code null} if the AST is not a size/length-vs-zero comparison.
	 */
	@CheckReturnValue
	@Nullable
	private static String isEmptyReplacement(@Nonnull DetailAST ast) {
		final var left = ast.getFirstChild();
		final var right = left != null ? left.getNextSibling() : null;
		if (left == null || right == null)
			return null;

		return switch (ast.getType()) {
			case TokenTypes.EQUAL -> {
				if ((isSizeCall(left) && isLiteralZero(right))
						|| (isLiteralZero(left) && isSizeCall(right)))
					yield ".isEmpty()";
				yield null;
			}
			case TokenTypes.GE -> {
				if (isSizeCall(left) && isLiteralOne(right))
					yield "!.isEmpty()";
				if (isLiteralZero(left) && isSizeCall(right))
					yield ".isEmpty()";
				yield null;
			}
			case TokenTypes.GT -> {
				if (isSizeCall(left) && isLiteralZero(right))
					yield "!.isEmpty()";
				if (isLiteralOne(left) && isSizeCall(right))
					yield ".isEmpty()";
				yield null;
			}
			case TokenTypes.LE -> {
				if (isSizeCall(left) && isLiteralZero(right))
					yield ".isEmpty()";
				if (isLiteralOne(left) && isSizeCall(right))
					yield "!.isEmpty()";
				yield null;
			}
			case TokenTypes.LT -> {
				if (isSizeCall(left) && isLiteralOne(right))
					yield ".isEmpty()";
				if (isLiteralZero(left) && isSizeCall(right))
					yield "!.isEmpty()";
				yield null;
			}
			case TokenTypes.NOT_EQUAL -> {
				if ((isSizeCall(left) && isLiteralZero(right))
						|| (isLiteralZero(left) && isSizeCall(right)))
					yield "!.isEmpty()";
				yield null;
			}
			default -> null;
		};
	}

	/**
	 * Checks whether the METHOD_CALL is {@code receiver.equals("")}
	 * where the argument is an empty string literal. Does NOT match
	 * the {@code "".equals(receiver)} form (null-safe idiom).
	 */
	@CheckReturnValue
	private static boolean isEqualsEmptyString(@Nonnull DetailAST methodCall) {
		final var dot = methodCall.findFirstToken(TokenTypes.DOT);
		if (dot == null)
			return false;

		var last = dot.getFirstChild();
		while (last.getNextSibling() != null)
			last = last.getNextSibling();
		if (!"equals".equals(last.getText()))
			return false;

		final var receiver = dot.getFirstChild();
		if (receiver != null && receiver.getType() == TokenTypes.STRING_LITERAL)
			return false;

		final var elist = methodCall.findFirstToken(TokenTypes.ELIST);
		if (elist == null || elist.getChildCount() != 1)
			return false;

		final var arg = elist.getFirstChild();
		final var inner = arg.getType() == TokenTypes.EXPR ? arg.getFirstChild() : arg;
		return inner != null
				&& inner.getType() == TokenTypes.STRING_LITERAL
				&& "\"\"".equals(inner.getText());
	}

	/**
	 * Whether {@code argument} is the one single-argument form {@code String.format} hands back
	 * unchanged: a string literal spelling no {@code %}.
	 *
	 * <p>With nothing to substitute the format string is still processed, so {@code "%n"} becomes a
	 * line separator and {@code "50%% off"} becomes {@code 50% off}.
	 */
	@CheckReturnValue
	private static boolean isFormatFreeStringLiteral(@Nonnull DetailAST argument) {
		final var inner = unwrapArgument(argument);
		if (inner == null || inner.getType() != TokenTypes.STRING_LITERAL)
			return false;

		final var decoded = JavaStringLiterals.value(inner.getText());
		return decoded != null && decoded.indexOf('%') < 0;
	}

	@CheckReturnValue
	private static boolean isGetCall(@Nonnull DetailAST methodCall) {
		final var dot = methodCall.findFirstToken(TokenTypes.DOT);
		if (dot == null)
			return false;

		var last = dot.getFirstChild();
		while (last.getNextSibling() != null)
			last = last.getNextSibling();
		return "get".equals(last.getText());
	}

	/**
	 * Checks whether the call is {@code .indexOf(str)} or {@code .lastIndexOf(str)}
	 * (also 2-arg overloads) where the first argument is a STRING_LITERAL that decodes to
	 * exactly one character, so a length-1 escape sequence such as {@code "\n"} counts.
	 */
	@CheckReturnValue
	private static boolean isIndexOfSingleCharStringCall(@Nonnull DetailAST methodCall) {
		final var dot = methodCall.findFirstToken(TokenTypes.DOT);
		if (dot == null)
			return false;
		var last = dot.getFirstChild();
		while (last.getNextSibling() != null)
			last = last.getNextSibling();
		final var name = last.getText();
		if (!"indexOf".equals(name) && !"lastIndexOf".equals(name))
			return false;
		final var elist = methodCall.findFirstToken(TokenTypes.ELIST);
		if (elist == null)
			return false;
		final var firstArg = elist.getFirstChild();
		if (firstArg == null)
			return false;
		final var inner = firstArg.getType() == TokenTypes.EXPR ? firstArg.getFirstChild() : firstArg;
		if (inner == null || inner.getType() != TokenTypes.STRING_LITERAL)
			return false;

		final var decoded = JavaStringLiterals.value(inner.getText());
		return decoded != null && decoded.length() == 1;
	}

	@CheckReturnValue
	private static boolean isIndexOfStringCall(@Nonnull DetailAST ast) {
		final var inner = ast.getType() == TokenTypes.EXPR ? ast.getFirstChild() : ast;
		if (inner == null || inner.getType() != TokenTypes.METHOD_CALL)
			return false;

		final var dot = inner.findFirstToken(TokenTypes.DOT);
		if (dot == null)
			return false;

		var last = dot.getFirstChild();
		while (last.getNextSibling() != null)
			last = last.getNextSibling();
		if (!"indexOf".equals(last.getText()))
			return false;

		final var elist = inner.findFirstToken(TokenTypes.ELIST);
		if (elist == null || elist.getChildCount() != 1)
			return false;

		final var arg = elist.getFirstChild();
		final var argInner = arg.getType() == TokenTypes.EXPR ? arg.getFirstChild() : arg;
		return argInner != null && argInner.getType() == TokenTypes.STRING_LITERAL;
	}

	@CheckReturnValue
	private static boolean isLiteralNegativeOne(@Nonnull DetailAST expr) {
		final var inner = expr.getType() == TokenTypes.EXPR ? expr.getFirstChild() : expr;
		if (inner == null || inner.getType() != TokenTypes.UNARY_MINUS)
			return false;
		final var num = inner.getFirstChild();
		return num != null && num.getType() == TokenTypes.NUM_INT && "1".equals(num.getText());
	}

	@CheckReturnValue
	private static boolean isLiteralOne(@Nonnull DetailAST expr) {
		final var inner = expr.getType() == TokenTypes.EXPR ? expr.getFirstChild() : expr;
		return inner != null
				&& inner.getType() == TokenTypes.NUM_INT
				&& "1".equals(inner.getText());
	}

	@CheckReturnValue
	private static boolean isLiteralZero(@Nonnull DetailAST expr) {
		final var inner = expr.getType() == TokenTypes.EXPR ? expr.getFirstChild() : expr;
		return inner != null
				&& inner.getType() == TokenTypes.NUM_INT
				&& "0".equals(inner.getText());
	}

	/**
	 * Whether {@code replacement} is a text block or a concatenation of string literals and text
	 * blocks that spells no {@code \} or {@code $}, so {@code replace} takes it as {@code replaceAll}
	 * does. A concatenation needing either is refused rather than respelled: an escape can span
	 * its operands ({@code "\\" + "$"}), which no single operand's rewrite can see.
	 */
	@CheckReturnValue
	private static boolean isPlainReplacement(@Nonnull DetailAST replacement) {
		return switch (replacement.getType()) {
			case TokenTypes.PLUS -> isPlainReplacement(replacement.getFirstChild())
					&& isPlainReplacement(replacement.getFirstChild().getNextSibling());
			case TokenTypes.STRING_LITERAL -> {
				final var value = JavaStringLiterals.value(replacement.getText());
				yield value != null && value.indexOf('\\') < 0 && value.indexOf('$') < 0;
			}
			case TokenTypes.TEXT_BLOCK_LITERAL_BEGIN -> {
				final var content = replacement.findFirstToken(TokenTypes.TEXT_BLOCK_CONTENT);
				yield content == null || (content.getText().indexOf('\\') < 0 && content.getText().indexOf('$') < 0);
			}
			default -> false;
		};
	}

	@CheckReturnValue
	private static boolean isRemoveCall(@Nonnull DetailAST methodCall) {
		final var dot = methodCall.findFirstToken(TokenTypes.DOT);
		if (dot == null)
			return false;

		var last = dot.getFirstChild();
		while (last.getNextSibling() != null)
			last = last.getNextSibling();
		return "remove".equals(last.getText());
	}

	/**
	 * Whether the call is {@code replaceAll(pattern, replacement)} with a regex-free literal
	 * pattern and a replacement {@code replace} takes the same way, once {@link #replaceAllRespelling}
	 * has rewritten a literal one. {@code replaceAll} reads {@code \} and {@code $} in its
	 * replacement as escapes and group references, where {@code replace} inserts it as written.
	 */
	@CheckReturnValue
	private static boolean isReplaceAllWithLiteral(@Nonnull DetailAST methodCall) {
		final var pattern = replaceAllLiteralPattern(methodCall);
		if (pattern == null)
			return false;

		final var replacement = replaceAllReplacementArgument(methodCall);
		return replacement.getType() == TokenTypes.STRING_LITERAL
				? replaceAllRespelling(pattern, replacement.getText()) != null
				: isPlainReplacement(replacement);
	}

	@CheckReturnValue
	private static boolean isSizeCall(@Nonnull DetailAST ast) {
		final var inner = ast.getType() == TokenTypes.EXPR ? ast.getFirstChild() : ast;
		if (inner == null || inner.getType() != TokenTypes.METHOD_CALL)
			return false;

		final var dot = inner.findFirstToken(TokenTypes.DOT);
		if (dot == null)
			return false;

		var last = dot.getFirstChild();
		while (last.getNextSibling() != null)
			last = last.getNextSibling();
		if (!"length".equals(last.getText()) && !"size".equals(last.getText()))
			return false;

		final var elist = inner.findFirstToken(TokenTypes.ELIST);
		if (elist != null && elist.getChildCount() > 0)
			return false;

		// skip .strip().length(), handled by isBlank detection
		if ("length".equals(last.getText())) {
			final var receiver = dot.getFirstChild();
			if (receiver != null && receiver.getType() == TokenTypes.METHOD_CALL && isStripCall(receiver))
				return false;
		}
		return true;
	}

	@CheckReturnValue
	private static boolean isSizeMinusOne(@Nonnull DetailAST expr, @Nonnull DetailAST dot) {
		final var inner = expr.getType() == TokenTypes.EXPR ? expr.getFirstChild() : expr;
		if (inner == null || inner.getType() != TokenTypes.MINUS)
			return false;

		final var left = inner.getFirstChild();
		final var right = left != null ? left.getNextSibling() : null;
		if (left == null || right == null)
			return false;

		if (right.getType() != TokenTypes.NUM_INT || !"1".equals(right.getText()))
			return false;

		if (left.getType() != TokenTypes.METHOD_CALL)
			return false;

		final var sizeDot = left.findFirstToken(TokenTypes.DOT);
		if (sizeDot == null)
			return false;

		var sizeName = sizeDot.getFirstChild();
		while (sizeName.getNextSibling() != null)
			sizeName = sizeName.getNextSibling();
		if (!"size".equals(sizeName.getText()))
			return false;

		final var getReceiver = receiverText(dot);
		final var sizeReceiver = receiverText(sizeDot);
		return !getReceiver.isEmpty() && getReceiver.equals(sizeReceiver);
	}

	/**
	 * Checks whether the METHOD_CALL is a standalone {@code Arrays.asList(...)} call
	 * that is NOT nested inside {@code Collections.unmodifiableList()} (which is
	 * already handled by the copyOf detection), and whose {@code List.of} names
	 * {@code java.util.List} there ({@link #replacementWhereNameFree}).
	 */
	@CheckReturnValue
	private static boolean isStandaloneArraysAsListCall(
			@Nonnull DetailAST methodCall, @Nonnull Set<String> siblingTypes
	) {
		final var dot = methodCall.findFirstToken(TokenTypes.DOT);
		if (dot == null)
			return false;

		final var receiver = dot.getFirstChild();
		final var method = receiver != null ? receiver.getNextSibling() : null;
		if (receiver == null || method == null)
			return false;

		if (!isClassReceiver(receiver, ARRAYS_FQCN, methodCall, siblingTypes))
			return false;
		if (method.getType() != TokenTypes.IDENT || !"asList".equals(method.getText()))
			return false;

		final var parent = methodCall.getParent();
		if (parent != null && parent.getType() == TokenTypes.EXPR) {
			final var grandparent = parent.getParent();
			if (grandparent != null && grandparent.getType() == TokenTypes.ELIST) {
				final var outerCall = grandparent.getParent();
				if (outerCall != null && outerCall.getType() == TokenTypes.METHOD_CALL) {
					final var outerDot = outerCall.findFirstToken(TokenTypes.DOT);
					if (outerDot != null) {
						final var outerReceiver = outerDot.getFirstChild();
						final var outerMethod = outerReceiver != null ? outerReceiver.getNextSibling() : null;
						if (outerReceiver != null && outerMethod != null
								&& isClassReceiver(outerReceiver, COLLECTIONS_FQCN, outerCall, siblingTypes)
								&& "unmodifiableList".equals(outerMethod.getText()))
							return false;
					}
				}
			}
		}
		return replacementWhereNameFree(methodCall, "List.of", siblingTypes) != null;
	}

	@CheckReturnValue
	private static boolean isStreamFindFirstIsPresentCall(@Nonnull DetailAST methodCall) {
		final var dot = methodCall.findFirstToken(TokenTypes.DOT);
		if (dot == null)
			return false;
		var last = dot.getFirstChild();
		while (last.getNextSibling() != null)
			last = last.getNextSibling();
		if (!"isPresent".equals(last.getText()))
			return false;
		final var isPresentElist = methodCall.findFirstToken(TokenTypes.ELIST);
		if (isPresentElist != null && isPresentElist.getChildCount() > 0)
			return false;
		final var findFirstCall = dot.getFirstChild();
		if (findFirstCall == null || findFirstCall.getType() != TokenTypes.METHOD_CALL)
			return false;
		return isStreamTerminalCall(findFirstCall, "findFirst");
	}

	private static boolean isStreamForEachCall(@Nonnull DetailAST methodCall) {
		final var dot = methodCall.findFirstToken(TokenTypes.DOT);
		if (dot == null)
			return false;

		var last = dot.getFirstChild();
		while (last.getNextSibling() != null)
			last = last.getNextSibling();
		if (!"forEach".equals(last.getText()))
			return false;

		final var receiver = dot.getFirstChild();
		if (receiver == null || receiver.getType() != TokenTypes.METHOD_CALL)
			return false;

		final var streamDot = receiver.findFirstToken(TokenTypes.DOT);
		if (streamDot == null)
			return false;

		var streamMethodName = streamDot.getFirstChild();
		while (streamMethodName.getNextSibling() != null)
			streamMethodName = streamMethodName.getNextSibling();
		if (!"stream".equals(streamMethodName.getText()))
			return false;

		final var streamElist = receiver.findFirstToken(TokenTypes.ELIST);
		return streamElist == null || streamElist.getChildCount() == 0;
	}

	@CheckReturnValue
	private static boolean isStreamTerminalCall(@Nonnull DetailAST methodCall, @Nonnull String terminalName) {
		final var dot = methodCall.findFirstToken(TokenTypes.DOT);
		if (dot == null)
			return false;
		var last = dot.getFirstChild();
		while (last.getNextSibling() != null)
			last = last.getNextSibling();
		if (!terminalName.equals(last.getText()))
			return false;
		final var terminalElist = methodCall.findFirstToken(TokenTypes.ELIST);
		if (terminalElist != null && terminalElist.getChildCount() > 0)
			return false;
		final var receiver = dot.getFirstChild();
		if (receiver == null || receiver.getType() != TokenTypes.METHOD_CALL)
			return false;
		final var streamDot = receiver.findFirstToken(TokenTypes.DOT);
		if (streamDot == null)
			return false;
		var streamMethodName = streamDot.getFirstChild();
		while (streamMethodName.getNextSibling() != null)
			streamMethodName = streamMethodName.getNextSibling();
		if (!"stream".equals(streamMethodName.getText()))
			return false;
		final var streamElist = receiver.findFirstToken(TokenTypes.ELIST);
		return streamElist == null || streamElist.getChildCount() == 0;
	}

	/**
	 * Detects {@code String.format(...)} calls that can be simplified: single-arg calls whose
	 * argument {@link #isFormatFreeStringLiteral} accepts, and multi-arg calls where the first
	 * arg is a string literal.
	 */
	@CheckReturnValue
	private static boolean isStringFormatCall(@Nonnull DetailAST methodCall, @Nonnull Set<String> siblingTypes) {
		final var dot = methodCall.findFirstToken(TokenTypes.DOT);
		if (dot == null)
			return false;

		final var receiver = dot.getFirstChild();
		final var method = receiver != null ? receiver.getNextSibling() : null;
		if (receiver == null || method == null)
			return false;

		if (!isClassReceiver(receiver, ProvenTypes.STRING_FQCN, methodCall, siblingTypes))
			return false;
		if (method.getType() != TokenTypes.IDENT || !"format".equals(method.getText()))
			return false;

		final var elist = methodCall.findFirstToken(TokenTypes.ELIST);
		if (elist == null || elist.getChildCount() == 0)
			return false;

		if (AstQuery.countArguments(elist) == 1)
			return isFormatFreeStringLiteral(elist.getFirstChild());

		final var firstArg = elist.getFirstChild();
		final var inner = firstArg.getType() == TokenTypes.EXPR ? firstArg.getFirstChild() : firstArg;
		return inner != null && inner.getType() == TokenTypes.STRING_LITERAL;
	}

	@CheckReturnValue
	private static boolean isStripCall(@Nonnull DetailAST methodCall) {
		final var dot = methodCall.findFirstToken(TokenTypes.DOT);
		if (dot == null)
			return false;

		var last = dot.getFirstChild();
		while (last.getNextSibling() != null)
			last = last.getNextSibling();
		if (!"strip".equals(last.getText()))
			return false;

		final var elist = methodCall.findFirstToken(TokenTypes.ELIST);
		return elist == null || elist.getChildCount() == 0;
	}

	@CheckReturnValue
	private static boolean isStripIsEmptyCall(@Nonnull DetailAST methodCall) {
		final var dot = methodCall.findFirstToken(TokenTypes.DOT);
		if (dot == null)
			return false;

		var last = dot.getFirstChild();
		while (last.getNextSibling() != null)
			last = last.getNextSibling();
		if (!"isEmpty".equals(last.getText()))
			return false;

		final var elist = methodCall.findFirstToken(TokenTypes.ELIST);
		if (elist != null && elist.getChildCount() > 0)
			return false;

		final var receiver = dot.getFirstChild();
		return receiver != null && receiver.getType() == TokenTypes.METHOD_CALL && isStripCall(receiver);
	}

	@CheckReturnValue
	private static boolean isStripLengthCall(@Nonnull DetailAST ast) {
		final var inner = ast.getType() == TokenTypes.EXPR ? ast.getFirstChild() : ast;
		if (inner == null || inner.getType() != TokenTypes.METHOD_CALL)
			return false;

		final var dot = inner.findFirstToken(TokenTypes.DOT);
		if (dot == null)
			return false;

		var last = dot.getFirstChild();
		while (last.getNextSibling() != null)
			last = last.getNextSibling();
		if (!"length".equals(last.getText()))
			return false;

		final var elist = inner.findFirstToken(TokenTypes.ELIST);
		if (elist != null && elist.getChildCount() > 0)
			return false;

		final var receiver = dot.getFirstChild();
		return receiver != null && receiver.getType() == TokenTypes.METHOD_CALL && isStripCall(receiver);
	}

	/**
	 * Whether {@code declarator} is a local typed {@code var}: in a block, a {@code for} init, a
	 * for-each or a resource. A lambda parameter written {@code var} is not one.
	 */
	@CheckReturnValue
	static boolean isVarLocal(@Nullable DetailAST declarator) {
		if (declarator == null
				|| declarator.getType() != TokenTypes.VARIABLE_DEF && declarator.getType() != TokenTypes.RESOURCE)
			return false;

		final var type = declarator.findFirstToken(TokenTypes.TYPE);
		final var written = type == null ? null : type.getFirstChild();
		return written != null && written.getType() == TokenTypes.IDENT && "var".equals(written.getText())
				&& written.getNextSibling() == null;
	}

	/**
	 * The JUnit assertion holder {@code methodCall} resolves to, {@code org.junit.Assert} or
	 * {@code org.junit.jupiter.api.Assertions}, the only classes the replacement assertion is known
	 * to exist on; null for any other, and wherever the file leaves it open. A qualified call must
	 * name one: in full when its receiver carries a package, so {@code com.example.Helper.assertEquals}
	 * is not one, and through the file's imports when it is a bare name ({@link #importedJunitType}).
	 *
	 * <p>An unqualified call binds as JLS 6.4.1 says. A single static import of its own name
	 * shadows every static wildcard, so when there is one, the call's holder is the class every such
	 * import names, provided that is a JUnit one. Otherwise exactly one static wildcard of a JUnit
	 * class decides, and only if every other static wildcard loads and declares nothing of that name,
	 * since one that does would leave the call ambiguous or bound elsewhere. Whether an enclosing
	 * class declares the name first (JLS 15.12.1) is the caller's to ask, through {@link ProvenTypes}.
	 */
	@CheckReturnValue
	@Nullable
	public static String junitHolderFqcn(@Nonnull DetailAST methodCall) {
		final var dot = methodCall.findFirstToken(TokenTypes.DOT);
		if (dot != null) {
			final var name = FullIdent.createFullIdent(dot.getFirstChild()).getText();
			if (name.indexOf('.') >= 0)
				return PreferExactAssertionCheck.isJunitAssertFqcn(name) ? name : null;
			return importedJunitType(methodCall, name);
		}

		final var methodName = AstQuery.getMethodName(methodCall);
		final var singles = new HashSet<String>();
		final var wildcards = new HashSet<String>();
		for (var fqn : PreferExactAssertionCheck.staticImportFqns(methodCall)) {
			final var member = PreferExactAssertionCheck.staticImportMember(fqn);
			if (member == null)
				wildcards.add(PreferExactAssertionCheck.staticImportClassFqn(fqn));
			else if (member.equals(methodName))
				singles.add(PreferExactAssertionCheck.staticImportClassFqn(fqn));
		}
		if (!singles.isEmpty())
			return soleJunitHolder(singles);

		final var junitWildcards = new HashSet<String>();
		for (var wildcard : wildcards) {
			if (PreferExactAssertionCheck.isJunitAssertFqcn(wildcard))
				junitWildcards.add(wildcard);
			else if (!Boolean.FALSE.equals(ReflectionUtil.declaresMethodNamed(wildcard, methodName)))
				return null;
		}
		return soleJunitHolder(junitWildcards);
	}

	/**
	 * Whether the {@code List.of} that {@code rule} rewrites {@code call} into copies an array the
	 * replaced call only views ({@link CollectionRewriteSafety#listOfCopiesArray}), which the check
	 * reports as a warning, so the fixer must leave it.
	 */
	@CheckReturnValue
	public static boolean listOfCopiesArray(@Nonnull ApiRule rule, @Nonnull DetailAST call) {
		return CollectionRewriteSafety.listOfCopiesArray(rule, call);
	}

	/**
	 * The rewrite this check reported at {@code line}:{@code column} (both 0-based, the column
	 * counting <em>code points</em> as {@link DetailAST#getColumnNo} does), or null when no node
	 * there carries one.
	 *
	 * <p>Deliberately re-applies none of the check's refusal gates: the minSdk and javaRelease floors, the
	 * reflective receiver checks, the refusal of a positional call whose exceptions are caught apart
	 * ({@link #catchesIndexErrorApart}) and {@code visitMethodScope}'s scope-wide suppression of a
	 * {@code get(0)} whose receiver indexes elsewhere. The fixer runs only where the check already
	 * logged, so all of them are already satisfied at every position it is given. The consequence is
	 * that {@code locateAt} answers for strictly more positions than the check reports; that is sound
	 * for a fixer and wrong for a detector, so this must not become one.
	 *
	 * <p>The assertion rule is the exception, because its gates decide the rewrite and not only
	 * whether there is one: the JUnit holder picks the slots the literal is dropped from, and the
	 * other slot's type decides whether {@code true}/{@code false} has one at all. Those are re-read
	 * here against {@code root}. So are the same-package source files next to the file
	 * ({@code siblingTypes}, from {@link #siblingTypesBeside}): a sibling wrapper does not only
	 * refuse its own rewrite, it hands the rule to the call it wraps.
	 *
	 * <p>The collection rewrites are the other exception: whether one keeps what the code does at
	 * runtime ({@link CollectionRewriteSafety#preservesBehavior}) is part of the rule, so it is read
	 * here against {@code root} too, and a buffer that no longer proves it has no rule there.
	 *
	 * @see com.etk2000.checkstyle.gradle.fix.CheckstyleFixAction#tabColumnToCodePointColumn
	 */
	@CheckReturnValue
	@Nullable
	public static ApiTarget locateAt(@Nonnull DetailAST root, int line, int column, @Nonnull Set<String> siblingTypes) {
		final var types = ProvenTypes.forRoot(root);
		final var node =
				AstQuery.findNodeAt(root, line, column, candidate -> ruleFor(candidate, types, siblingTypes) != null);
		return node == null ? null : ruleFor(node, types, siblingTypes);
	}

	@CheckReturnValue
	@Nullable
	private static String mapChainReplacement(@Nonnull DetailAST methodCall) {
		final var dot = methodCall.findFirstToken(TokenTypes.DOT);
		if (dot == null)
			return null;
		var last = dot.getFirstChild();
		while (last.getNextSibling() != null)
			last = last.getNextSibling();
		if (!"contains".equals(last.getText()))
			return null;
		final var elist = methodCall.findFirstToken(TokenTypes.ELIST);
		if (elist == null || elist.getChildCount() != 1)
			return null;
		final var receiver = dot.getFirstChild();
		if (receiver == null || receiver.getType() != TokenTypes.METHOD_CALL)
			return null;
		final var receiverDot = receiver.findFirstToken(TokenTypes.DOT);
		if (receiverDot == null)
			return null;
		var receiverMethod = receiverDot.getFirstChild();
		while (receiverMethod.getNextSibling() != null)
			receiverMethod = receiverMethod.getNextSibling();
		final var receiverElist = receiver.findFirstToken(TokenTypes.ELIST);
		if (receiverElist != null && receiverElist.getChildCount() > 0)
			return null;
		// the bare method name, not the display form: the fixer splices it into source, and the
		// message decorates it at the log site
		return switch (receiverMethod.getText()) {
			case "keySet" -> "containsKey";
			case "values" -> "containsValue";
			default -> null;
		};
	}

	/** Whether the one of the two {@code slots} that is not {@code literal} is proven {@code boolean}. */
	@CheckReturnValue
	private static boolean otherSlotIsBoolean(
			@Nonnull List<DetailAST> slots,
			@Nonnull DetailAST literal,
			@Nonnull ProvenTypes types
	) {
		final var other = slots.getFirst() == literal ? slots.getLast() : slots.getFirst();
		return ProvenTypes.BOOLEAN.equals(types.keyOf(other));
	}

	@CheckReturnValue
	@Nonnull
	private static String receiverText(@Nonnull DetailAST dot) {
		final var sb = new StringBuilder();
		for (var child = dot.getFirstChild(); child != null; child = child.getNextSibling()) {
			if (child.getNextSibling() == null)
				break;
			if (!sb.isEmpty())
				sb.append('.');
			sb.append(AstText.exprText(child));
		}
		return sb.toString();
	}

	/**
	 * The pattern of a two-argument {@code replaceAll} whose pattern is a string literal spelling
	 * no regex metacharacter and no backslash, so its source text is the text every match reads;
	 * null for any other call.
	 */
	@CheckReturnValue
	@Nullable
	private static String replaceAllLiteralPattern(@Nonnull DetailAST methodCall) {
		final var dot = methodCall.findFirstToken(TokenTypes.DOT);
		if (dot == null)
			return null;
		var last = dot.getFirstChild();
		while (last.getNextSibling() != null)
			last = last.getNextSibling();
		if (!"replaceAll".equals(last.getText()) || argumentCount(methodCall.findFirstToken(TokenTypes.ELIST)) != 2)
			return null;

		final var inner = unwrapArgument(methodCall.findFirstToken(TokenTypes.ELIST).getFirstChild());
		if (inner == null || inner.getType() != TokenTypes.STRING_LITERAL)
			return null;
		final var text = inner.getText();
		final var content = text.substring(1, text.length() - 1);
		for (var i = 0; i < content.length(); ++i) {
			if (".*()+?[]{}|^$\\".indexOf(content.charAt(i)) >= 0)
				return null;
		}
		return content;
	}

	@CheckReturnValue
	@Nonnull
	private static DetailAST replaceAllReplacementArgument(@Nonnull DetailAST methodCall) {
		final var comma = methodCall.findFirstToken(TokenTypes.ELIST).findFirstToken(TokenTypes.COMMA);
		return unwrapArgument(comma.getNextSibling());
	}

	/**
	 * {@code literalText}, the replacement literal of a {@code replaceAll} whose literal pattern is
	 * {@code pattern}, spelled so {@code replace} inserts what {@code replaceAll} does, or null when
	 * {@code replaceAll} would throw on it. A {@code \} escaping the next character is dropped and
	 * that character kept as written; {@code $0}, with any {@code 0}s after it, becomes the pattern,
	 * since it is the whole match and a literal pattern has no other group. Every other character
	 * keeps its own spelling, unicode and octal escapes included.
	 *
	 * <p>{@code replaceAll} throws on a {@code \} or {@code $} that ends the replacement, on
	 * {@code $} before anything but a digit, and on a group above 0. Rewriting any of those to
	 * {@code replace} would turn the throw into a result, so those are refused. The respelling is
	 * decoded again and compared against what {@code replaceAll} inserts before it is trusted.
	 */
	@CheckReturnValue
	@Nullable
	private static String replaceAllRespelling(@Nonnull String pattern, @Nonnull String literalText) {
		if (literalText.length() < 2 || literalText.charAt(0) != '"')
			return null;
		final var content = literalText.substring(1, literalText.length() - 1);
		final var units = JavaStringLiterals.decode(content);
		if (units == null)
			return null;

		final var spelled = new StringBuilder();
		final var inserted = new StringBuilder();
		var i = 0;
		while (i < units.size()) {
			final var unit = units.get(i);
			if (unit.value() == '\\') {
				if (i + 1 >= units.size())
					return null;
				final var escaped = units.get(i + 1);
				spelled.append(content, escaped.start(), escaped.end());
				inserted.append(escaped.value());
				i += 2;
			}
			else if (unit.value() == '$') {
				if (i + 1 >= units.size() || units.get(i + 1).value() != '0')
					return null;
				i += 2;
				// Matcher reads further digits while the group number stays within the group
				// count, which is 0 here, so only more 0s belong to the reference
				while (i < units.size() && units.get(i).value() == '0')
					++i;
				spelled.append(pattern);
				inserted.append(pattern);
			}
			else {
				spelled.append(content, unit.start(), unit.end());
				inserted.append(unit.value());
				++i;
			}
		}

		final var respelled = '"' + spelled.toString() + '"';
		return inserted.toString().equals(JavaStringLiterals.value(respelled)) ? respelled : null;
	}

	/**
	 * {@code prefix} ({@code "List.of"}), or null when the {@code java.util} interface it calls
	 * through, which the fixer imports where the file does not, would not be that interface at
	 * {@code call} ({@link ProvenTypes#mayImportJdkType}). When {@code siblingTypes} holds its name,
	 * a class of the file's package takes it unless a single-type import names it (JLS 7.5.1), and
	 * the inserted import would rebind every other use of the name.
	 */
	@CheckReturnValue
	@Nullable
	private static String replacementWhereNameFree(
			@Nonnull DetailAST call, @Nullable String prefix, @Nonnull Set<String> siblingTypes
	) {
		if (prefix == null)
			return null;

		final var className = prefix.substring(0, prefix.indexOf('.'));
		final var types = ProvenTypes.forRoot(AstQuery.fileRoot(call));
		return (!siblingTypes.contains(className) || types.importsSingleType(call, className))
				&& types.mayImportJdkType(call, JAVA_UTIL_PREFIX + className)
				? prefix
				: null;
	}

	/**
	 * The rewrite {@code node} carries, dispatching on the two node types the check logs on: a
	 * {@code METHOD_CALL}, positioned on its own {@code (}, and a comparison, positioned on its
	 * operator.
	 */
	@CheckReturnValue
	@Nullable
	private static ApiTarget ruleFor(
			@Nonnull DetailAST node, @Nonnull ProvenTypes types, @Nonnull Set<String> siblingTypes
	) {
		return switch (node.getType()) {
			case TokenTypes.EQUAL, TokenTypes.GE, TokenTypes.GT,
					TokenTypes.LE, TokenTypes.LT, TokenTypes.NOT_EQUAL -> comparisonRuleFor(node);
			case TokenTypes.METHOD_CALL -> callRuleFor(node, types, siblingTypes);
			default -> null;
		};
	}

	/**
	 * Whether the code in the type body {@code objBlock} may run inside the statement that declares
	 * it: an anonymous class's, or a local class's, record's, enum's or interface's.
	 */
	@CheckReturnValue
	private static boolean runsInEnclosingCode(@Nonnull DetailAST objBlock) {
		final var owner = objBlock.getParent();
		return owner.getType() == TokenTypes.LITERAL_NEW || owner.getParent().getType() == TokenTypes.SLIST;
	}

	/**
	 * Which names a source file next to {@code filePath}, other than its own, declares: a class of
	 * the file's package, which the checkstyle classpath cannot load and which takes the name ahead
	 * of every on-demand import and {@code java.lang} (JLS 6.4.1, 7.5.2). The names looked for are
	 * {@link #REPLACEMENT_TYPE_NAMES} and every name in {@code root} that looks like a type's: a
	 * rule's receiver ({@link #isClassReceiver}), a qualifier ({@code TimeUnit.SECONDS}) or the type
	 * of a variable or method alike, since the runtime gate reads constants and return types through
	 * them ({@link CollectionRewriteSafety}). Empty without a path to look beside.
	 */
	@CheckReturnValue
	@Nonnull
	public static Set<String> siblingTypesBeside(@Nullable String filePath, @Nonnull DetailAST root) {
		if (filePath == null)
			return Set.of();

		final var candidates = new HashSet<>(REPLACEMENT_TYPE_NAMES);
		for (var ident : AstQuery.collectMatching(root, node -> node.getType() == TokenTypes.IDENT && JavaNaming.looksLikeType(node.getText())))
			candidates.add(ident.getText());

		final var own = new File(filePath).getName();
		final var siblings = new HashSet<String>();
		for (var name : candidates) {
			if (!own.equals(name + JavaFiles.JAVA_SUFFIX) && siblingSourceFileExists(filePath, name))
				siblings.add(name);
		}
		return Set.copyOf(siblings);
	}

	@CheckReturnValue
	@Nullable
	private static DetailAST sizeCallFromComparison(@Nonnull DetailAST comparison) {
		final var left = comparison.getFirstChild();
		final var right = left != null ? left.getNextSibling() : null;
		if (left != null && isSizeCall(left))
			return left.getType() == TokenTypes.EXPR ? left.getFirstChild() : left;
		return right != null && right.getType() == TokenTypes.EXPR ? right.getFirstChild() : right;
	}

	/** The one class of {@code owners} when there is exactly one and it is a JUnit assertion holder, else null. */
	@CheckReturnValue
	@Nullable
	private static String soleJunitHolder(@Nonnull Set<String> owners) {
		final var only = owners.size() == 1 ? owners.iterator().next() : null;
		return PreferExactAssertionCheck.isJunitAssertFqcn(only) ? only : null;
	}

	/**
	 * The char literal spelling the one character {@code stringLiteral} stands for, or null when
	 * that character has no char spelling copied from the string's own.
	 *
	 * <p>A character spelled with a unicode escape and more (a backslash written as a unicode
	 * escape before an {@code n}) is refused: javac reads it as one char, but checkstyle's lexer
	 * does not, so the file the rewrite leaves no longer parses.
	 */
	@CheckReturnValue
	@Nullable
	public static String stringLiteralToCharLiteral(@Nonnull String stringLiteral) {
		if (stringLiteral.length() < 3)
			return null;
		final var content = stringLiteral.substring(1, stringLiteral.length() - 1);
		final var translated = JavaStringLiterals.translateUnicodeEscapes(content);
		if (translated == null || (translated.size() < content.length() && translated.size() != 1))
			return null;
		// special cases: single quote needs escaping in char; \" escape in string -> plain " in char
		if ("'".equals(content))
			return "'\\''";
		if ("\\\"".equals(content))
			return "'\"'";
		return unicodeEscapeBreaksCharLiteral(content) ? null : "'" + content + "'";
	}

	/**
	 * The {@code strip()} call itself, reached either from the {@code isEmpty()} call chained onto
	 * it or from the comparison its {@code length()} appears in.
	 */
	@CheckReturnValue
	@Nonnull
	private static DetailAST stripCall(@Nonnull DetailAST detectedNode) {
		if (detectedNode.getType() == TokenTypes.METHOD_CALL)
			return detectedNode.findFirstToken(TokenTypes.DOT).getFirstChild();

		final var left = detectedNode.getFirstChild();
		final var side = isStripLengthCall(left) ? left : left.getNextSibling();
		final var inner = unwrapArgument(side);
		return inner.findFirstToken(TokenTypes.DOT).getFirstChild();
	}

	/**
	 * Detects comparisons equivalent to isBlank/!isBlank using strip().length() and returns
	 * {@code ".isBlank()"} or {@code "!.isBlank()"} accordingly, or {@code null} if the AST is not
	 * a strip().length() comparison. A trim().length() comparison is not one: trim strips every
	 * char up to U+0020 while isBlank tests for whitespace, so the two disagree on control chars
	 * and on non-ASCII spaces.
	 */
	@CheckReturnValue
	@Nullable
	private static String stripLengthZeroReplacement(@Nonnull DetailAST ast) {
		final var left = ast.getFirstChild();
		final var right = left != null ? left.getNextSibling() : null;
		if (left == null || right == null)
			return null;

		return switch (ast.getType()) {
			case TokenTypes.EQUAL -> {
				if ((isStripLengthCall(left) && isLiteralZero(right))
						|| (isLiteralZero(left) && isStripLengthCall(right)))
					yield ".isBlank()";
				yield null;
			}
			case TokenTypes.GE -> {
				if (isStripLengthCall(left) && isLiteralOne(right))
					yield "!.isBlank()";
				if (isLiteralZero(left) && isStripLengthCall(right))
					yield ".isBlank()";
				yield null;
			}
			case TokenTypes.GT -> {
				if (isStripLengthCall(left) && isLiteralZero(right))
					yield "!.isBlank()";
				if (isLiteralOne(left) && isStripLengthCall(right))
					yield ".isBlank()";
				yield null;
			}
			case TokenTypes.LE -> {
				if (isStripLengthCall(left) && isLiteralZero(right))
					yield ".isBlank()";
				if (isLiteralOne(left) && isStripLengthCall(right))
					yield "!.isBlank()";
				yield null;
			}
			case TokenTypes.LT -> {
				if (isStripLengthCall(left) && isLiteralOne(right))
					yield ".isBlank()";
				if (isLiteralZero(left) && isStripLengthCall(right))
					yield "!.isBlank()";
				yield null;
			}
			case TokenTypes.NOT_EQUAL -> {
				if ((isStripLengthCall(left) && isLiteralZero(right))
						|| (isLiteralZero(left) && isStripLengthCall(right)))
					yield "!.isBlank()";
				yield null;
			}
			default -> null;
		};
	}

	/**
	 * Returns the array element type name from a {@code .toArray(new Type[0])} call,
	 * or {@code null} if the METHOD_CALL is not a matching toArray call.
	 */
	@CheckReturnValue
	@Nullable
	private static String toArrayNewZeroType(@Nonnull DetailAST methodCall) {
		final var dot = methodCall.findFirstToken(TokenTypes.DOT);
		if (dot == null)
			return null;

		var last = dot.getFirstChild();
		while (last.getNextSibling() != null)
			last = last.getNextSibling();
		if (!"toArray".equals(last.getText()))
			return null;

		final var elist = methodCall.findFirstToken(TokenTypes.ELIST);
		if (elist == null || elist.getChildCount() != 1)
			return null;

		final var arg = elist.getFirstChild();
		final var inner = arg.getType() == TokenTypes.EXPR ? arg.getFirstChild() : arg;
		if (inner == null || inner.getType() != TokenTypes.LITERAL_NEW)
			return null;

		final var typeName = AstText.findNewClassName(inner);
		if (typeName == null)
			return null;

		var arrayDeclCount = 0;
		for (var child = inner.getFirstChild(); child != null; child = child.getNextSibling()) {
			if (child.getType() == TokenTypes.ARRAY_DECLARATOR)
				++arrayDeclCount;
		}
		if (arrayDeclCount != 1)
			return null;

		final var arrayDecl = inner.findFirstToken(TokenTypes.ARRAY_DECLARATOR);
		if (arrayDecl == null)
			return null;

		final var sizeExpr = arrayDecl.findFirstToken(TokenTypes.EXPR);
		if (sizeExpr == null)
			return null;

		final var sizeNum = sizeExpr.getFirstChild();
		if (sizeNum == null || sizeNum.getType() != TokenTypes.NUM_INT || !"0".equals(sizeNum.getText()))
			return null;

		if (inner.findFirstToken(TokenTypes.ANNOTATIONS) != null)
			return null;

		return typeName;
	}

	/**
	 * Whether {@code content}, the text between a string literal's quotes, is a unicode escape that
	 * JLS 3.3 translates into a character a char literal cannot carry bare. Checkstyle's lexer
	 * leaves the escape as written, so copying it into {@code '...'} hands javac {@code '''} or
	 * {@code '\'} once it does that translation, and neither closes.
	 *
	 * <p>Only the unicode form is affected: that translation runs before tokenization, while an
	 * octal escape is decoded with the token, which leaves {@code '\47'} a well-formed apostrophe.
	 */
	@CheckReturnValue
	static boolean unicodeEscapeBreaksCharLiteral(@Nonnull String content) {
		if (content.isEmpty() || content.charAt(0) != '\\')
			return false;

		var digits = 1;
		while (digits < content.length() && content.charAt(digits) == 'u')
			++digits;
		if (digits == 1 || content.length() != digits + 4)
			return false;

		final var value = content.substring(digits);
		return "0027".equals(value) || "005C".equalsIgnoreCase(value);
	}

	/** The expression inside an argument, which the parser wraps in an {@code EXPR} in most positions. */
	@CheckReturnValue
	@Nullable
	private static DetailAST unwrapArgument(@Nonnull DetailAST argument) {
		return argument.getType() == TokenTypes.EXPR ? argument.getFirstChild() : argument;
	}

	/**
	 * {@code target}, or null where its collection rewrite would change what the code does at
	 * runtime ({@link CollectionRewriteSafety#preservesBehavior}).
	 */
	@CheckReturnValue
	@Nullable
	private static ApiTarget whereBehaviorKept(@Nonnull ApiTarget target, @Nonnull Set<String> siblingTypes) {
		return CollectionRewriteSafety.preservesBehavior(target.rule(), target.node(), siblingTypes) ? target : null;
	}

	@Nonnull
	private Set<String> siblingTypes = Set.of();
	@Nonnull
	private ProvenTypes types = new ProvenTypes(this::resolve, null);

	@Override
	protected void beginFile(@Nullable DetailAST rootAST) {
		types = new ProvenTypes(this::resolve, packageName());
		// a file with no compilation unit has no receiver to read, so its siblings are not probed
		if (rootAST != null)
			siblingTypes = siblingTypesBeside(getFilePath(), rootAST);
	}

	/**
	 * Checkstyle reuses one check instance across files, so {@code types} left populated would pin
	 * the finished file's whole AST through the declarations it has keyed.
	 */
	@Override
	protected void finishFile(@Nullable DetailAST rootAST) {
		siblingTypes = Set.of();
		types = new ProvenTypes(this::resolve, null);
	}

	@Nonnull
	@Override
	public int[] getDefaultTokens() {
		return new int[]{
				TokenTypes.COMPACT_CTOR_DEF,
				TokenTypes.CTOR_DEF,
				TokenTypes.INSTANCE_INIT,
				TokenTypes.METHOD_DEF,
				TokenTypes.STATIC_INIT
		};
	}

	private void logCollectionRewrite(
			@Nonnull ApiRule rule, @Nonnull DetailAST call, @Nonnull String replacement, @Nonnull String replaced
	) {
		if (listOfCopiesArray(rule, call))
			logWarning(call, MSG_METHOD_WARNING, replacement, replaced);
		else
			log(call, MSG_METHOD, replacement, replaced);
	}

	/**
	 * Whether {@link ProvenTypes} proves {@code expression}'s type to be a class on the classpath
	 * that has {@code methodName}. A type this file declares, a type variable and an unproven type
	 * answer false.
	 */
	@CheckReturnValue
	private boolean provenTypeHasMethod(@Nonnull DetailAST expression, @Nonnull String methodName) {
		final var key = types.keyOf(expression);
		return key != null && ReflectionUtil.hasMethod(ProvenTypes.base(key), methodName);
	}

	/**
	 * Whether {@code methodCall}'s receiver names a type we can confirm declares
	 * {@code methodName} with exactly {@code parameterFqcns} as its erased parameters.
	 *
	 * <p>The gate {@link #receiverHasMethod} applies, tightened from the name to the signature.
	 * A rewrite that retypes an argument selects a different overload, so the name alone answers
	 * the wrong question: {@code List.indexOf(Object)} takes the argument the call passes today
	 * without declaring the overload the rewrite would bind to.
	 */
	@CheckReturnValue
	private boolean receiverDeclaresMethod(
			@Nonnull DetailAST methodCall,
			@Nonnull String methodName,
			@Nonnull List<String> parameterFqcns
	) {
		final var fqcn = receiverFqcn(methodCall);
		return fqcn != null && ReflectionUtil.declaresMethodErasure(fqcn, methodName, parameterFqcns);
	}

	/**
	 * The fully qualified name of {@code methodCall}'s receiver type, or null when nothing names it.
	 * A receiver, or the bare name a chain of calls starts from, that a pattern in scope binds
	 * ({@link AstResolve#patternVariableInScope}) reads the pattern's type. Otherwise null when it is
	 * a name a pattern of an enclosing method, constructor, initializer or field initializer declares
	 * ({@link ProvenTypes#mayBindPattern}): the receiver reading takes a field of that name, which a
	 * pattern in scope hides (JLS 6.4.1), and the pattern's scope is not modelled closely enough to
	 * tell where it is.
	 */
	@CheckReturnValue
	@Nullable
	private String receiverFqcn(@Nonnull DetailAST methodCall) {
		var receiver = methodCall;
		while (receiver.getType() == TokenTypes.METHOD_CALL) {
			final var dot = receiver.getFirstChild();
			if (dot.getType() != TokenTypes.DOT)
				break;
			receiver = dot.getFirstChild();
		}
		if (receiver.getType() == TokenTypes.IDENT
				&& AstResolve.patternVariableInScope(receiver, receiver.getText()) == null
				&& types.mayBindPattern(methodCall, receiver.getText()))
			return null;

		final var receiverTypeName = receiverTypeName(methodCall);
		return receiverTypeName == null ? null : resolveAt(AstResolve.receiverTypeSite(methodCall), receiverTypeName);
	}

	/**
	 * Whether {@code methodCall}'s receiver names a type we can confirm declares
	 * {@code methodName}.
	 *
	 * <p>A named type that resolves to nothing answers false. The analysed
	 * project's own classes are never on the checkstyle classpath, so a
	 * same-package receiver always lands there, and guessing would have the fixer
	 * rewrite {@code grid.get(0)} to a method that does not exist.
	 */
	@CheckReturnValue
	private boolean receiverHasMethod(@Nonnull DetailAST methodCall, @Nonnull String methodName) {
		final var fqcn = receiverFqcn(methodCall);
		return fqcn != null && ReflectionUtil.hasMethod(fqcn, methodName);
	}

	/**
	 * Checks whether the receiver's {@code isEmpty()} comes from
	 * {@link CharSequence} (API 35) rather than {@link String} (API 1).
	 * Returns {@code false} if the receiver type can't be resolved.
	 */
	@CheckReturnValue
	private boolean receiverIsCharSequenceNotString(@Nonnull DetailAST methodCall) {
		final var fqcn = receiverFqcn(methodCall);
		return fqcn != null && ReflectionUtil.isCharSequenceNotString(fqcn);
	}

	/**
	 * Whether {@code methodCall}'s receiver names a {@link List}. That is the only JDK interface
	 * where {@code remove(int)} is positional by contract, and the one that guarantees
	 * {@code removeFirst()}/{@code removeLast()} at the API level {@link #API_GET_FIRST_LAST}
	 * already asserts, so it answers both halves of the question the rewrite asks:
	 * {@code java.awt.Container} and {@code javax.swing.DefaultListModel} declare a positional
	 * {@code remove(int)} without declaring the method the rewrite binds to.
	 *
	 * <p>Asking the receiver rather than asking reflection for {@code removeFirst()} keeps the
	 * answer independent of the JDK Gradle runs on, where {@code List.removeFirst()} only exists
	 * from 21. A receiver that resolves to nothing answers false.
	 */
	@CheckReturnValue
	private boolean receiverIsList(@Nonnull DetailAST methodCall) {
		final var fqcn = receiverFqcn(methodCall);
		return fqcn != null && ReflectionUtil.acceptsValueOfType(LIST_FQCN, fqcn);
	}

	@CheckReturnValue
	private boolean receiverIsProvenString(@Nonnull DetailAST methodCall) {
		final var dot = methodCall.findFirstToken(TokenTypes.DOT);
		final var receiver = dot == null ? null : dot.getFirstChild();
		return receiver != null && ProvenTypes.STRING_FQCN.equals(types.keyOf(receiver));
	}

	/**
	 * Like {@link #receiverHasMethod}, but answers true for a bare name receiver whose type is
	 * not written down anywhere and nothing proves ({@link #receiverNameMayHaveMethod}). Used where
	 * staying silent on those would drop the common case.
	 *
	 * <p>A bare name a pattern in scope binds ({@link AstResolve#patternVariableInScope}) is read at
	 * the pattern's type, which hides a field of that name (JLS 6.4.1), so
	 * {@code if (o instanceof List<?> m) return m.get(0);} has {@code getFirst}.
	 *
	 * <p>A call receiver is read at the type {@link ProvenTypes} proves for it, as a method this
	 * file declares returns, and answers false when nothing proves one: a callee in a class this
	 * check cannot read, a same-package one or a homonym of a JDK class beside the file, may
	 * return a type that lacks the method the rewrite binds to.
	 *
	 * <p>Unresolvability alone is not enough: a receiver written as {@code this.field},
	 * {@code Owner.CONSTANT} or {@code array[i]} names a type this file declares, so
	 * failing open there would let the fixer rewrite {@code this.byId.get(0)} on a
	 * {@code Map} into a method that does not exist.
	 */
	@CheckReturnValue
	private boolean receiverMayHaveMethod(@Nonnull DetailAST methodCall, @Nonnull String methodName) {
		final var dot = methodCall.getFirstChild();
		final var receiver = dot == null || dot.getType() != TokenTypes.DOT ? null : dot.getFirstChild();
		if (receiver != null && receiver.getType() == TokenTypes.IDENT
				&& AstResolve.patternVariableInScope(receiver, receiver.getText()) != null)
			return provenTypeHasMethod(receiver, methodName);

		if (receiverTypeName(methodCall) != null)
			return receiverHasMethod(methodCall, methodName);
		if (receiver == null)
			return false;

		return switch (receiver.getType()) {
			case TokenTypes.IDENT -> receiverNameMayHaveMethod(methodCall, receiver, methodName);
			case TokenTypes.METHOD_CALL -> provenTypeHasMethod(receiver, methodName);
			default -> false;
		};
	}

	/**
	 * Whether the bare name {@code receiver} of {@code methodCall}, whose declaration does not write
	 * its type, may have {@code methodName}. A type {@link ProvenTypes} proves for it answers as a
	 * call receiver's does, so {@code var m = Map.of(0, "a")} lacks {@code getFirst}. Failing that, a
	 * {@code var} local ({@link #isVarLocal}) answers false, since its initializer may be of any type,
	 * a homonym of a JDK class beside the file included, while an implicitly typed lambda parameter
	 * nothing types, or a name nothing in the file binds, answers true.
	 *
	 * <p>A bare name that no declaration in scope binds but a static import may bring in as a field
	 * (JLS 6.4.2) or as a member type (JLS 6.4.1) answers false: its type is written on that field,
	 * or it is that type, neither of which this check reads ({@link AstResolve#staticImportMayBind}).
	 * So does a name a pattern anywhere in the file binds
	 * ({@link AstResolve#patternVariableIsBound}), before anything proves its type: the pattern's
	 * scope is not modelled closely enough to tell its reads from those of a static import of the
	 * name.
	 */
	@CheckReturnValue
	private boolean receiverNameMayHaveMethod(
			@Nonnull DetailAST methodCall,
			@Nonnull DetailAST receiver,
			@Nonnull String methodName
	) {
		final var name = receiver.getText();
		if (AstResolve.patternVariableIsBound(methodCall, name))
			return false;
		if (types.keyOf(receiver) != null)
			return provenTypeHasMethod(receiver, methodName);
		if (isVarLocal(AstResolve.variableDeclarator(methodCall, name)))
			return false;
		return AstResolve.variableIsBound(methodCall, name) || !AstResolve.staticImportMayBind(methodCall, name);
	}

	private void visitArraysAsList(@Nonnull DetailAST ast) {
		final var calls = AstQuery.collectMatching(
				ast, n -> n.getType() == TokenTypes.METHOD_CALL && isStandaloneArraysAsListCall(n, siblingTypes)
		);
		for (var call : calls) {
			if (!CollectionRewriteSafety.preservesBehavior(ApiRule.ARRAYS_AS_LIST, call, siblingTypes))
				continue;

			final var elist = call.findFirstToken(TokenTypes.ELIST);
			final var hasArgs = elist != null && elist.getChildCount() > 0;
			final var argText = hasArgs ? "(...)" : "()";
			logCollectionRewrite(ApiRule.ARRAYS_AS_LIST, call, "List.of" + argText, "Arrays.asList" + argText);
		}
	}

	private void visitAssertions(@Nonnull DetailAST ast) {
		for (var call : AstQuery.collectMatching(ast, n -> n.getType() == TokenTypes.METHOD_CALL)) {
			final var simplification = assertionSimplification(call, types);
			if (simplification != null) {
				log(
						call,
						MSG_ASSERT,
						simplification.replacement(),
						AstQuery.getMethodName(call),
						simplification.literal()
				);
			}
		}
	}

	private void visitCollectionsCopyOf(@Nonnull DetailAST ast) {
		final var calls = AstQuery.collectMatching(
				ast, n -> n.getType() == TokenTypes.METHOD_CALL && collectionsCopyOfReplacement(n, siblingTypes) != null
		);
		for (var call : calls) {
			final var prefix = collectionsCopyOfReplacement(call, siblingTypes);
			final var rule = copyOfRule(prefix);
			if (!CollectionRewriteSafety.preservesBehavior(rule, call, siblingTypes))
				continue;

			final var dot = call.findFirstToken(TokenTypes.DOT);
			final var method = dot.getFirstChild().getNextSibling();
			logCollectionRewrite(rule, call, prefix + "(...)", "Collections." + method.getText() + "(...)");
		}
	}

	private void visitCollectionsFactory(@Nonnull DetailAST ast) {
		final var calls = AstQuery.collectMatching(
				ast,
				n -> n.getType() == TokenTypes.METHOD_CALL && collectionsFactoryReplacement(n, siblingTypes) != null
		);
		for (var call : calls) {
			if (!CollectionRewriteSafety.preservesBehavior(ApiRule.COLLECTIONS_FACTORY, call, siblingTypes))
				continue;

			final var prefix = collectionsFactoryReplacement(call, siblingTypes);
			final var dot = call.findFirstToken(TokenTypes.DOT);
			final var method = dot.getFirstChild().getNextSibling();
			final var elist = call.findFirstToken(TokenTypes.ELIST);
			final var hasArgs = elist != null && elist.getChildCount() > 0;
			final var argText = hasArgs ? "(...)" : "()";
			log(call, MSG_METHOD, prefix + argText, "Collections." + method.getText() + argText);
		}
	}

	private void visitCollectionsSort(@Nonnull DetailAST ast) {
		final var calls = AstQuery.collectMatching(
				ast, n -> n.getType() == TokenTypes.METHOD_CALL && isCollectionsSortCall(n, siblingTypes)
		);
		for (var call : calls)
			log(call, MSG_METHOD, ".sort(...)", "Collections.sort(...)");
	}

	private void visitCollectToList(@Nonnull DetailAST ast) {
		final var calls = AstQuery.collectMatching(
				ast, n -> n.getType() == TokenTypes.METHOD_CALL && isCollectToUnmodifiableListCall(n, siblingTypes)
		);
		for (var call : calls) {
			if (!CollectionRewriteSafety.preservesBehavior(ApiRule.COLLECT_TO_LIST, call, siblingTypes))
				continue;

			final var elist = call.findFirstToken(TokenTypes.ELIST);
			final var argExpr = elist.getFirstChild();
			final var innerCall = argExpr.getType() == TokenTypes.EXPR ? argExpr.getFirstChild() : argExpr;
			final var innerDot = innerCall.findFirstToken(TokenTypes.DOT);
			final var collectorMethod = innerDot.getFirstChild().getNextSibling();
			log(call, MSG_METHOD, ".toList()", ".collect(Collectors." + collectorMethod.getText() + "())");
		}
	}

	private void visitEqualsEmptyString(@Nonnull DetailAST ast) {
		final var calls =
				AstQuery.collectMatching(ast, n -> n.getType() == TokenTypes.METHOD_CALL && isEqualsEmptyString(n));
		for (var call : calls) {
			if (receiverIsProvenString(call))
				log(call, MSG_METHOD, ".isEmpty()", ".equals(\"\")");
		}
	}

	private void visitIndexOfChar(@Nonnull DetailAST ast) {
		final var calls = AstQuery.collectMatching(
				ast, n -> n.getType() == TokenTypes.METHOD_CALL && isIndexOfSingleCharStringCall(n)
		);
		for (var call : calls) {
			final var dot = call.findFirstToken(TokenTypes.DOT);
			var methodIdent = dot.getFirstChild();
			while (methodIdent.getNextSibling() != null)
				methodIdent = methodIdent.getNextSibling();
			final var methodName = methodIdent.getText();
			final var elist = call.findFirstToken(TokenTypes.ELIST);

			final var argCount = argumentCount(elist);
			if (argCount > 2
					|| !receiverDeclaresMethod(call, methodName, argCount == 1 ? INT_PARAMETER : INT_INT_PARAMETERS))
				continue;

			final var firstArg = elist.getFirstChild();
			final var inner = firstArg.getType() == TokenTypes.EXPR ? firstArg.getFirstChild() : firstArg;
			final var literalText = inner.getText();
			final var charLiteral = stringLiteralToCharLiteral(literalText);
			if (charLiteral == null)
				continue;
			log(call, MSG_METHOD, methodName + "(" + charLiteral + ")", methodName + "(" + literalText + ")");
		}
	}

	private void visitIndexOfContains(@Nonnull DetailAST ast) {
		final var comparisons = AstQuery.collectMatching(ast, n -> indexOfContainsReplacement(n) != null);
		for (var comparison : comparisons) {
			final var indexOfCall = indexOfCallFromComparison(comparison);
			if (!receiverMayHaveMethod(indexOfCall, "contains"))
				continue;

			final var replacement = indexOfContainsReplacement(comparison);
			final var left = comparison.getFirstChild();
			final var right = left.getNextSibling();
			final var op = switch (comparison.getType()) {
				case TokenTypes.EQUAL -> "==";
				case TokenTypes.GE -> ">=";
				case TokenTypes.GT -> ">";
				case TokenTypes.LE -> "<=";
				case TokenTypes.LT -> "<";
				case TokenTypes.NOT_EQUAL -> "!=";
				default -> "?";
			};
			final var indexOfText = ".indexOf(...)";
			final var indexOfOnLeft = isIndexOfStringCall(left);
			final var literalSide = indexOfOnLeft ? right : left;
			final var literalText = isLiteralNegativeOne(literalSide) ? "-1" : AstText.exprText(literalSide);
			final var actual = indexOfOnLeft
					? indexOfText + " " + op + " " + literalText
					: literalText + " " + op + " " + indexOfText;
			log(comparison, MSG_METHOD, replacement, actual);
		}
	}

	private void visitMapChain(@Nonnull DetailAST ast) {
		final var calls = AstQuery.collectMatching(
				ast, n -> n.getType() == TokenTypes.METHOD_CALL && mapChainReplacement(n) != null
		);
		for (var call : calls) {
			final var replacement = mapChainReplacement(call);
			final var dot = call.findFirstToken(TokenTypes.DOT);
			final var receiver = dot.getFirstChild();
			final var receiverDot = receiver.findFirstToken(TokenTypes.DOT);
			var receiverMethod = receiverDot.getFirstChild();
			while (receiverMethod.getNextSibling() != null)
				receiverMethod = receiverMethod.getNextSibling();
			log(call, MSG_METHOD, "." + replacement + "(...)", "." + receiverMethod.getText() + "().contains(...)");
		}
	}

	private void visitMethodScope(@Nonnull DetailAST ast) {
		visitAssertions(ast);
		visitEqualsEmptyString(ast);
		visitIndexOfChar(ast);
		visitIndexOfContains(ast);
		visitMapChain(ast);
		visitReplaceAllLiteral(ast);
		visitSizeEqualsZero(ast);
		visitStreamCount(ast);
		visitStreamFindFirstIsPresent(ast);

		if (available(API_FOR_EACH)) {
			visitCollectionsSort(ast);
			visitStreamForEach(ast);
		}

		if (available(API_COLLECTION_FACTORY)) {
			visitArraysAsList(ast);
			visitCollectionsFactory(ast);
		}

		if (available(API_COPY_OF))
			visitCollectionsCopyOf(ast);

		if (available(API_IS_BLANK))
			visitStripIsBlank(ast);

		if (available(API_TO_ARRAY_GENERATOR))
			visitToArrayNewZero(ast);

		if (available(API_FORMATTED))
			visitStringFormat(ast);

		if (available(API_STREAM_TO_LIST))
			visitCollectToList(ast);

		if (!available(API_GET_FIRST_LAST))
			return;

		final var getCalls = AstQuery.collectMatching(ast, n -> n.getType() == TokenTypes.METHOD_CALL && isGetCall(n));

		final var zeroGets = new ArrayList<DetailAST>();
		final var lastGets = new ArrayList<DetailAST>();
		final var receiversWithOtherIndices = new HashMap<String, Boolean>();

		for (var call : getCalls) {
			final var dot = call.findFirstToken(TokenTypes.DOT);
			if (dot == null)
				continue;

			final var receiver = receiverText(dot);
			final var elist = call.findFirstToken(TokenTypes.ELIST);
			if (elist == null || elist.getChildCount() != 1)
				continue;

			final var arg = elist.getFirstChild();
			if (isLiteralZero(arg))
				zeroGets.add(call);
			else if (isSizeMinusOne(arg, dot))
				lastGets.add(call);
			else
				receiversWithOtherIndices.put(receiver, Boolean.TRUE);
		}

		for (var call : zeroGets) {
			final var dot = call.findFirstToken(TokenTypes.DOT);
			final var receiver = receiverText(dot);
			if (!receiversWithOtherIndices.containsKey(receiver) && !catchesIndexErrorApart(call)
					&& receiverMayHaveMethod(call, "getFirst"))
				log(call, MSG_METHOD, ".getFirst()", ".get(0)");
		}

		for (var call : lastGets) {
			final var dot = call.findFirstToken(TokenTypes.DOT);
			final var receiver = receiverText(dot);
			if (!receiversWithOtherIndices.containsKey(receiver) && !catchesIndexErrorApart(call)
					&& receiverMayHaveMethod(call, "getLast"))
				log(call, MSG_METHOD, ".getLast()", ".get(size() - 1)");
		}

		// unlike get, remove is gated on the receiver being a List rather than on the method name:
		// removeFirst() on a Deque silently takes a different element where getFirst() on a
		// non-List would not have compiled
		final var removeCalls =
				AstQuery.collectMatching(ast, n -> n.getType() == TokenTypes.METHOD_CALL && isRemoveCall(n));
		if (removeCalls.isEmpty())
			return;

		final var zeroRemoves = new ArrayList<DetailAST>();
		final var lastRemoves = new ArrayList<DetailAST>();
		final var removeReceiversWithOtherIndices = new HashMap<String, Boolean>();

		for (var call : removeCalls) {
			final var dot = call.findFirstToken(TokenTypes.DOT);
			if (dot == null)
				continue;

			final var receiver = receiverText(dot);
			final var elist = call.findFirstToken(TokenTypes.ELIST);
			if (elist == null || elist.getChildCount() != 1)
				continue;

			final var arg = elist.getFirstChild();
			if (isLiteralZero(arg))
				zeroRemoves.add(call);
			else if (isSizeMinusOne(arg, dot))
				lastRemoves.add(call);
			else
				removeReceiversWithOtherIndices.put(receiver, Boolean.TRUE);
		}

		for (var call : zeroRemoves) {
			final var dot = call.findFirstToken(TokenTypes.DOT);
			final var receiver = receiverText(dot);
			if (!removeReceiversWithOtherIndices.containsKey(receiver) && !catchesIndexErrorApart(call)
					&& receiverIsList(call))
				log(call, MSG_METHOD, ".removeFirst()", ".remove(0)");
		}

		for (var call : lastRemoves) {
			final var dot = call.findFirstToken(TokenTypes.DOT);
			final var receiver = receiverText(dot);
			if (!removeReceiversWithOtherIndices.containsKey(receiver) && !catchesIndexErrorApart(call)
					&& receiverIsList(call))
				log(call, MSG_METHOD, ".removeLast()", ".remove(size() - 1)");
		}
	}

	private void visitReplaceAllLiteral(@Nonnull DetailAST ast) {
		final var calls =
				AstQuery.collectMatching(ast, n -> n.getType() == TokenTypes.METHOD_CALL && isReplaceAllWithLiteral(n));
		for (var call : calls) {
			if (receiverIsProvenString(call))
				log(call, MSG_METHOD, ".replace(...)", ".replaceAll(...)");
		}
	}

	@Override
	protected void visitScopedToken(@Nonnull DetailAST ast) {
		visitMethodScope(ast);
	}

	private void visitSizeEqualsZero(@Nonnull DetailAST ast) {
		final var comparisons = AstQuery.collectMatching(ast, n -> isEmptyReplacement(n) != null);
		for (var comparison : comparisons) {
			final var sizeCall = sizeCallFromComparison(comparison);
			if (sizeCall == null || !receiverHasMethod(sizeCall, "isEmpty"))
				continue;

			if (!available(API_CHAR_SEQUENCE_IS_EMPTY) && receiverIsCharSequenceNotString(sizeCall))
				continue;

			final var replacement = isEmptyReplacement(comparison);
			final var dot = sizeCall.findFirstToken(TokenTypes.DOT);
			if (dot == null)
				continue;
			var methodName = dot.getFirstChild();
			while (methodName.getNextSibling() != null)
				methodName = methodName.getNextSibling();

			final var left = comparison.getFirstChild();
			final var right = left.getNextSibling();
			final var op = switch (comparison.getType()) {
				case TokenTypes.EQUAL -> "==";
				case TokenTypes.GE -> ">=";
				case TokenTypes.GT -> ">";
				case TokenTypes.LE -> "<=";
				case TokenTypes.LT -> "<";
				case TokenTypes.NOT_EQUAL -> "!=";
				default -> "?";
			};
			final var sizeText = "." + methodName.getText() + "()";
			final var actual = isSizeCall(left)
					? sizeText + " " + op + " " + AstText.exprText(right)
					: AstText.exprText(left) + " " + op + " " + sizeText;
			log(comparison, MSG_METHOD, replacement, actual);
		}
	}

	private void visitStreamCount(@Nonnull DetailAST ast) {
		final var calls = AstQuery.collectMatching(
				ast, n -> n.getType() == TokenTypes.METHOD_CALL && isStreamTerminalCall(n, "count")
		);
		for (var call : calls)
			log(call, MSG_METHOD, ".size()", ".stream().count()");
	}

	private void visitStreamFindFirstIsPresent(@Nonnull DetailAST ast) {
		final var calls = AstQuery.collectMatching(
				ast, n -> n.getType() == TokenTypes.METHOD_CALL && isStreamFindFirstIsPresentCall(n)
		);
		for (var call : calls)
			log(call, MSG_METHOD, "!.isEmpty()", ".stream().findFirst().isPresent()");
	}

	private void visitStreamForEach(@Nonnull DetailAST ast) {
		final var calls =
				AstQuery.collectMatching(ast, n -> n.getType() == TokenTypes.METHOD_CALL && isStreamForEachCall(n));
		for (var call : calls)
			log(call, MSG_METHOD, ".forEach(...)", ".stream().forEach(...)");
	}

	private void visitStringFormat(@Nonnull DetailAST ast) {
		final var calls = AstQuery.collectMatching(
				ast, n -> n.getType() == TokenTypes.METHOD_CALL && isStringFormatCall(n, siblingTypes)
		);
		for (var call : calls) {
			if (argumentCount(call.findFirstToken(TokenTypes.ELIST)) == 1)
				log(call, MSG_METHOD, "the value directly", "String.format(value)");
			else
				log(call, MSG_METHOD, ".formatted(...)", "String.format(...)");
		}
	}

	private void visitStripIsBlank(@Nonnull DetailAST ast) {
		final var calls = AstQuery.collectMatching(
				ast,
				n -> (n.getType() == TokenTypes.METHOD_CALL && isStripIsEmptyCall(n))
						|| stripLengthZeroReplacement(n) != null
		);
		for (var node : calls) {
			if (!receiverIsProvenString(stripCall(node)))
				continue;

			if (node.getType() == TokenTypes.METHOD_CALL)
				log(node, MSG_METHOD, ".isBlank()", ".strip().isEmpty()");
			else {
				final var replacement = stripLengthZeroReplacement(node);
				final var left = node.getFirstChild();
				final var right = left.getNextSibling();
				final var op = switch (node.getType()) {
					case TokenTypes.EQUAL -> "==";
					case TokenTypes.GE -> ">=";
					case TokenTypes.GT -> ">";
					case TokenTypes.LE -> "<=";
					case TokenTypes.LT -> "<";
					case TokenTypes.NOT_EQUAL -> "!=";
					default -> "?";
				};
				final var stripLengthOnLeft = isStripLengthCall(left);
				final var literalSide = stripLengthOnLeft ? right : left;
				final var literalText = AstText.exprText(literalSide);
				final var actual = stripLengthOnLeft
						? ".strip().length() " + op + " " + literalText
						: literalText + " " + op + " .strip().length()";
				log(node, MSG_METHOD, replacement, actual);
			}
		}
	}

	private void visitToArrayNewZero(@Nonnull DetailAST ast) {
		final var calls = AstQuery.collectMatching(
				ast, n -> n.getType() == TokenTypes.METHOD_CALL && toArrayNewZeroType(n) != null
		);
		for (var call : calls) {
			final var typeName = toArrayNewZeroType(call);
			log(call, MSG_METHOD, typeName + "[]::new", "new " + typeName + "[0]");
		}
	}
}