package com.etk2000.checkstyle;

import org.jetbrains.annotations.TestOnly;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.lang.invoke.MethodType;
import java.lang.reflect.Executable;
import java.lang.reflect.Field;
import java.lang.reflect.GenericArrayType;
import java.lang.reflect.GenericSignatureFormatError;
import java.lang.reflect.MalformedParameterizedTypeException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;
import java.lang.reflect.WildcardType;
import java.nio.charset.Charset;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.Queue;
import java.util.Set;
import java.util.StringJoiner;
import java.util.TreeSet;
import java.util.function.BiFunction;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Utility for resolving class names and inspecting method signatures
 * via reflection. Designed for use by checkstyle checks that need
 * type information beyond what the AST provides.
 */
public final class ReflectionUtil {
	/** The first four bytes of every class file (JVMS 4.1). */
	private static final int CLASS_FILE_MAGIC = 0xCAFEBABE;
	/** The most dimensions an array type may have (JVMS 4.4.1). */
	private static final int MAX_ARRAY_DIMENSIONS = 255;
	private static final int MAX_INNER_CLASS_DEPTH = 10;
	/**
	 * The bytes each constant pool entry holds after its tag, indexed by the tag (JVMS 4.4). Zero
	 * marks a tag with no fixed size: {@code CONSTANT_Utf8} (1), which spells its own length, and
	 * any tag the JVMS does not define.
	 */
	private static final int[] CONSTANT_POOL_ENTRY_SIZES =
			{0, 0, 0, 4, 4, 8, 8, 2, 2, 4, 4, 4, 4, 0, 0, 3, 2, 4, 4, 2, 2};

	/**
	 * Atomic because the same daemon runs several checkstyle tasks against one
	 * loaded copy of this class, and lost increments make the assertions flaky.
	 */
	@TestOnly
	static final AtomicInteger classForNameCallCount = new AtomicInteger();

	/** What {@link #inheritedMemberClass} answers when two different member types of the name reach the class. */
	static final String AMBIGUOUS_TYPE_KEY = "<ambiguous>";
	/** The attribute javac gives a constant variable's field, and reads back to inline it (JVMS 4.7.2). */
	private static final String CONSTANT_VALUE_ATTRIBUTE = "ConstantValue";
	/**
	 * What a {@link #declaredKey} spells before a wildcard's bound and before a parameterized owner
	 * type. {@link Class#getName} never holds it, as the JVM forbids it in a class name's segments
	 * (JVMS 4.2.2) and the name spells its package with dots, so no class name reads alike.
	 */
	private static final String DECLARED_TYPE_MARKER = "/";
	/**
	 * The characters a type key spells type arguments and unknown parts with. The JVM defines a
	 * class whose name holds one, which no source can name, so {@link #keyName} refuses it.
	 */
	private static final String KEY_SYNTAX = "*,<>";
	/**
	 * What {@link #selectSam} binds a class's own type variable to, followed by its index, so two
	 * distinct ones read as distinct keys. The JVM forbids this character in a class name (JVMS
	 * 4.2.2), so no parameter type reads alike, javac-compiled or not.
	 */
	private static final String OPAQUE_TYPE_KEY = ";";
	/** The part of an exact type key ({@link #exactMethods}) that cannot be told. */
	static final String UNKNOWN_TYPE_KEY = "*";

	@CheckReturnValue
	private static boolean acceptsArgCount(@Nonnull Method method, int argCount) {
		final var declared = method.getParameterCount();
		return method.isVarArgs() ? argCount >= declared - 1 : argCount == declared;
	}

	/**
	 * Whether every parameter of the keys {@code parameterKeys} but the one at {@code skippedIndex}
	 * may take its argument ({@link #argumentMayApply}), an argument whose type is not proven
	 * ({@code null}) taking any.
	 */
	@CheckReturnValue
	static boolean acceptsArguments(
			@Nonnull List<String> parameterKeys, int skippedIndex, @Nonnull List<String> argumentKeys
	) {
		for (var i = 0; i < parameterKeys.size(); ++i) {
			final var argumentKey = argumentKeys.get(i);
			if (i != skippedIndex && argumentKey != null && !argumentMayApply(parameterKeys.get(i), argumentKey))
				return false;
		}
		return true;
	}

	/**
	 * Whether a target declared as {@code targetFqcn} accepts a value of {@code valueFqcn}. Either
	 * name being unloadable answers no, so a caller deciding whether a rewrite keeps compiling
	 * refuses rather than guesses.
	 */
	@CheckReturnValue
	static boolean acceptsValueOfType(@Nonnull String targetFqcn, @Nonnull String valueFqcn) {
		final var target = loadClass(targetFqcn);
		final var value = loadClass(valueFqcn);
		if (target == null || value == null)
			return false;

		try {
			return target.isAssignableFrom(value);
		}
		catch (LinkageError e) {
			return false;
		}
	}

	/**
	 * Whether {@code caller} may call {@code method} through its class or a subclass, as javac
	 * decides it (JLS 6.6.1, 6.6.2): a public one, a protected one from a subclass
	 * ({@code inherited}) or the declaring class's package, and a package-private one from that
	 * package when each class from the receiver's up to the declaring one sits there too
	 * ({@code inPackage}), since a class of another package between them inherits it no further
	 * (JLS 8.4.8). {@link Caller#UNKNOWN} sees the public ones, the protected ones from a subclass,
	 * and, looking for {@code statics}, every non-private one. A private method is never called from
	 * another class.
	 */
	@CheckReturnValue
	private static boolean accessible(
			@Nonnull Method method, boolean statics, boolean inherited, boolean inPackage, @Nonnull Caller caller
	) {
		final var modifiers = method.getModifiers();
		if (Modifier.isPublic(modifiers))
			return true;
		if (Modifier.isPrivate(modifiers))
			return false;
		if (!caller.known())
			return statics || inherited && Modifier.isProtected(modifiers);
		if (Modifier.isProtected(modifiers))
			return inherited || caller.inPackageOf(method.getDeclaringClass());
		return inPackage;
	}

	/**
	 * Whether one of {@code candidates}, the abstract methods of one SAM signature, is
	 * return-type-substitutable for every other (JLS 9.9) when the returns that load erase to
	 * {@code narrowest} or wider, whatever the interface's type variables that {@code keys} leaves
	 * unbound stand for. Each return that cannot be told ({@code erasures} null), read at
	 * {@code clazz} ({@link #samReturn}), must either take {@code narrowest}, or erase under it; of
	 * those only erasing under it, one must sit under all the others.
	 */
	@CheckReturnValue
	private static boolean admitsNarrowest(
			@Nonnull Class<?> clazz,
			@Nonnull List<Method> candidates,
			@Nonnull List<Class<?>> erasures,
			@Nonnull Class<?> narrowest,
			@Nonnull Map<TypeVariable<?>, String> keys
	) {
		final var under = new ArrayList<SamReturn>();
		for (var i = 0; i < candidates.size(); ++i) {
			if (erasures.get(i) != null)
				continue;

			final var candidate = candidates.get(i);
			// selectSam refused every candidate whose declaredSignature was null, but declaredSignature
			// skips this walk for a candidate reachedRaw answers true for, so bytecode whose Signature
			// hides the way above a raw use still reaches here. Refusing is the safe answer
			final var bindings =
					supertypeBindings(clazz, candidate.getDeclaringClass(), Map.of(), ReflectionUtil::samReturn);
			if (bindings == null)
				return false;

			final var unknown = samReturn(candidate.getGenericReturnType(), bindings);
			if (samReturnTakes(unknown, narrowest, keys))
				continue;
			if (!samReturnFitsUnder(unknown, narrowest, keys))
				return false;

			under.add(unknown);
		}
		for (var lowest : under) {
			var underAll = true;
			for (var other : under)
				underAll = underAll && samReturnUnder(lowest, other);
			if (underAll)
				return true;
		}
		return under.isEmpty();
	}

	/**
	 * Returns {@code fqcn} with dots between adjacent uppercase-starting
	 * segments (after the first uppercase segment) rewritten to {@code $}.
	 * Returns {@code fqcn} unchanged if any segment after the first uppercase
	 * one starts non-uppercase.
	 */
	@CheckReturnValue
	@Nonnull
	static String applyJavaNamingHeuristic(@Nonnull String fqcn) {
		var pastFirstClass = false;
		for (var i = 0; i < fqcn.length(); ++i) {
			if (i == 0 || fqcn.charAt(i - 1) == '.') {
				if (JavaNaming.looksLikeType(fqcn, i))
					pastFirstClass = true;
				else if (pastFirstClass)
					return fqcn;
			}
		}

		final var sb = new StringBuilder(fqcn.length());
		var seenFirstClass = false;
		for (var i = 0; i < fqcn.length(); ++i) {
			final var c = fqcn.charAt(i);
			if ((i == 0 || fqcn.charAt(i - 1) == '.') && JavaNaming.looksLikeType(fqcn, i))
				seenFirstClass = true;
			if (c == '.' && seenFirstClass && JavaNaming.looksLikeType(fqcn, i + 1))
				sb.append('$');
			else
				sb.append(c);
		}
		return sb.toString();
	}

	/**
	 * Whether an argument of the type {@code argumentKey} may be passed to a parameter whose erasure
	 * is {@code parameterKey} in a loose invocation context (JLS 5.3): a widening, a boxing or an
	 * unboxing conversion, each followed by a widening one. {@code "null"}, a null literal, needs a
	 * reference parameter. Yes whenever either type does not load, as a type this file declares or a
	 * type variable does not, so no overload that may apply is left out.
	 */
	@CheckReturnValue
	static boolean argumentMayApply(@Nonnull String parameterKey, @Nonnull String argumentKey) {
		try {
			if ("null".equals(argumentKey)) {
				final var parameter = keyErasure(parameterKey);
				return parameter == null || !parameter.isPrimitive();
			}

			final var parameter = keyErasure(parameterKey);
			final var argument = keyErasure(argumentKey);
			if (parameter == null || argument == null)
				return true;

			if (!parameter.isPrimitive())
				return parameter.isAssignableFrom(MethodType.methodType(argument).wrap().returnType());

			final var unboxed = MethodType.methodType(argument).unwrap().returnType();
			return unboxed == parameter
					|| unboxed.isPrimitive() && RedundantCastCheck.isWideningPrimitive(unboxed.getName(), parameter.getName());
		}
		catch (LinkageError | StackOverflowError | UnsupportedOperationException e) {
			return true;
		}
	}

	/**
	 * The binary name {@code fqcn} loads as, or null when nothing loads. One nested type has several
	 * source spellings ({@code java.util.Map.Entry}, {@code java.util.Map$Entry}), and a caller
	 * comparing two of them as strings needs the single form the JVM gives back.
	 */
	@CheckReturnValue
	@Nullable
	static String binaryName(@Nonnull String fqcn) {
		final var clazz = loadClass(fqcn);
		return clazz == null ? null : clazz.getName();
	}

	/**
	 * What {@code fqcn} loads as ({@link #resolveAndLoad}) from the {@link ProjectTypes} in use,
	 * cached with them: empty when it does not load, which spares a known-absent name another scan,
	 * or null when an overflow cut the lookup short. That is no answer, so it is not cached: the
	 * name may load fine with stack to spare. The cache is filled with a plain {@code putIfAbsent}
	 * rather than {@code computeIfAbsent}, since an overflow inside the latter can leave its bin
	 * reserved for good, so every later lookup landing there throws.
	 */
	@CheckReturnValue
	@Nullable
	private static Optional<Class<?>> cachedLoad(@Nonnull String fqcn) {
		final var types = ProjectTypes.current();
		final var cached = types.cache.get(fqcn);
		if (cached != null)
			return cached;

		final var loaded = resolveAndLoad(fqcn, types.loader);
		if (loaded != null)
			types.cache.putIfAbsent(fqcn, loaded);
		return loaded;
	}

	/**
	 * The methods a call through {@code clazz} from {@code caller} may bind to
	 * ({@link #accessible}). With {@code statics}, its static methods and those it inherits from a
	 * superclass. Otherwise its public methods, then the other ones of it and its superclasses that
	 * the caller, a subclass when {@code inherited}, may call, nearest first. A superinterface's
	 * static method is no member of {@code clazz} (JLS 8.4.8), nor, when {@code inherited}, of a
	 * subclass of the interface {@code clazz} itself, and a bridge or synthetic method restates a
	 * signature the real one carries, so none of these is listed.
	 */
	@CheckReturnValue
	@Nonnull
	private static List<Method> callableMethods(
			@Nonnull Class<?> clazz, boolean statics, boolean inherited, @Nonnull Caller caller
	) {
		final var methods = new ArrayList<Method>();
		if (!statics)
			methods.addAll(List.of(methodsOf(clazz)));
		var inPackage = true;
		for (var owner = clazz; owner != null; owner = owner.getSuperclass()) {
			inPackage &= caller.inPackageOf(owner);
			for (var method : declaredMethodsOf(owner)) {
				final var modifiers = method.getModifiers();
				final var wanted = (statics ? Modifier.isStatic(modifiers) : !Modifier.isPublic(modifiers))
						&& accessible(method, statics, inherited, inPackage, caller);
				if (wanted)
					methods.add(method);
			}
		}
		final var callable = new ArrayList<Method>();
		for (var method : methods) {
			final var interfaceStatic = Modifier.isStatic(method.getModifiers())
					&& method.getDeclaringClass().isInterface()
					&& (inherited || method.getDeclaringClass() != clazz);
			if (!method.isBridge() && !method.isSynthetic() && !interfaceStatic)
				callable.add(method);
		}
		return callable;
	}

	/**
	 * The sibling overload of the given method that replaces the parameter at
	 * {@code stringIndex} with {@code Charset}, keeping all other parameters the
	 * same, or null when there is none. {@code methods} comes from {@link #executablesOf}, so it
	 * holds one kind only, all methods or all constructors.
	 */
	@CheckReturnValue
	@Nullable
	private static Executable charsetOverload(
			@Nonnull Executable[] methods, @Nonnull Executable method, int stringIndex
	) {
		final var params = method.getParameterTypes();
		for (var candidate : methods) {
			if (candidate == method)
				continue;
			if (candidate instanceof Method m && !m.getName().equals(((Method) method).getName()))
				continue;

			final var candidateParams = candidate.getParameterTypes();
			if (candidateParams.length != params.length)
				continue;

			var match = true;
			for (var i = 0; i < params.length; ++i) {
				if (i == stringIndex) {
					if (candidateParams[i] != Charset.class) {
						match = false;
						break;
					}
				}
				else if (candidateParams[i] != params[i]) {
					match = false;
					break;
				}
			}
			if (match)
				return candidate;
		}
		return null;
	}

	/**
	 * Whether replacing the charset name with a {@code Charset} could add a checked exception the
	 * call did not throw before: some {@code String} charset overload of {@code methodName} on
	 * {@code fqcn} ({@code new} for the constructors) that the known argument types allow has a
	 * {@code Charset} sibling declaring a checked exception its own throws clause does not cover
	 * ({@code PrintStream(File, Charset)} throws {@code IOException} where
	 * {@code PrintStream(File, String)} throws {@code FileNotFoundException}).
	 *
	 * @param argumentTypes per argument, the fully qualified type, the primitive's name, {@code "null"}
	 *                      for a null literal, or null when unknown, which every parameter accepts
	 */
	@CheckReturnValue
	static boolean charsetOverloadWidensCheckedExceptions(
			@Nonnull String fqcn,
			@Nonnull String methodName,
			int charsetIndex,
			@Nonnull List<String> argumentTypes
	) {
		final var clazz = loadClass(fqcn);
		if (clazz == null)
			return false;

		final var methods = executablesOf(clazz, "new".equals(methodName));
		for (var method : methods) {
			if (!"new".equals(methodName) && !method.getName().equals(methodName))
				continue;
			final var params = method.getParameterTypes();
			if (params.length != argumentTypes.size() || params[charsetIndex] != String.class)
				continue;
			final var overload = charsetOverload(methods, method, charsetIndex);
			if (overload == null)
				continue;
			final var parameterKeys = Arrays.stream(params).map(Class::getTypeName).toList();
			if (!acceptsArguments(parameterKeys, charsetIndex, argumentTypes))
				continue;
			for (var thrown : overload.getExceptionTypes()) {
				if (isChecked(thrown)
						&& Arrays.stream(method.getExceptionTypes()).noneMatch(covered ->
								covered.isAssignableFrom(thrown)
						))
					return true;
			}
		}
		return false;
	}

	@TestOnly
	static void clearCache() {
		ProjectTypes.current().cache.clear();
		ProjectTypes.current().constructorShapes.clear();
	}

	/**
	 * The fully qualified name of the collection interface {@code fqcn} is best declared as: the
	 * interface itself when it already is one, or the one {@link #findCollectionInterface} picks.
	 */
	@CheckReturnValue
	@Nullable
	static String collectionInterfaceFqcn(@Nonnull String fqcn) {
		final var clazz = loadClass(fqcn);
		if (clazz == null)
			return null;
		if (clazz.isInterface())
			return clazz.getName();

		final var iface = findCollectionInterface(fqcn);
		if (iface == null)
			return null;

		return switch (iface) {
			case "Collection" -> Collection.class.getName();
			case "Deque" -> Deque.class.getName();
			case "List" -> List.class.getName();
			case "Map" -> Map.class.getName();
			case "Queue" -> Queue.class.getName();
			case "Set" -> Set.class.getName();
			default -> null;
		};
	}

	private static void collectMethodLevelTypeVars(@Nonnull Type type, @Nonnull Set<String> typeVars) {
		switch (type) {
			case TypeVariable<?> tv when tv.getGenericDeclaration() instanceof Method ->
					typeVars.add(tv.getName());
			case ParameterizedType pt -> {
				for (var arg : pt.getActualTypeArguments())
					collectMethodLevelTypeVars(arg, typeVars);
			}
			case WildcardType wt -> {
				for (var bound : wt.getUpperBounds())
					collectMethodLevelTypeVars(bound, typeVars);
				for (var bound : wt.getLowerBounds())
					collectMethodLevelTypeVars(bound, typeVars);
			}
			// a varargs parameter is an array of the type variable, so without this the
			// element type is never collected and the method looks target-typed
			case GenericArrayType ga -> collectMethodLevelTypeVars(ga.getGenericComponentType(), typeVars);
			default -> {
			}
		}
	}

	/**
	 * The constructors {@code fqcn} declares, whatever their access ({@link ConstructorShape}), or
	 * null when the class does not load or a constructor's types cannot be read. An inner class's
	 * constructor takes the enclosing instance as a leading parameter its generic signature may
	 * leave out, so only the erasures its generic parameter types pair up with, the trailing ones,
	 * stand for the arguments of a call. Cached with the {@link ProjectTypes} in use, except an
	 * overflow, which is no answer ({@link #cachedLoad}).
	 */
	@CheckReturnValue
	@Nullable
	static List<ConstructorShape> constructorShapes(@Nonnull String fqcn) {
		final var cache = ProjectTypes.current().constructorShapes;
		final var cached = cache.get(fqcn);
		if (cached != null)
			return cached.orElse(null);

		final var clazz = loadClass(fqcn);
		if (clazz == null)
			return null;

		try {
			final var typeVariables = Set.<TypeVariable<?>>of(clazz.getTypeParameters());
			final var shapes = new ArrayList<ConstructorShape>();
			for (var constructor : clazz.getDeclaredConstructors()) {
				if (constructor.isSynthetic())
					continue;

				final var erasures = constructor.getParameterTypes();
				final var generic = constructor.getGenericParameterTypes();
				var mentions = false;
				for (var type : generic)
					mentions |= mentionsTypeVariable(type, typeVariables);

				final var parameters = new ArrayList<String>();
				for (var i = erasures.length - generic.length; i < erasures.length; ++i)
					parameters.add(erasures[i].getTypeName());
				shapes.add(new ConstructorShape(parameters, mentions, constructor.isVarArgs()));
			}
			final var read = List.copyOf(shapes);
			cache.putIfAbsent(fqcn, Optional.of(read));
			return read;
		}
		catch (StackOverflowError e) {
			return null;
		}
		catch (IllegalArgumentException | IndexOutOfBoundsException | LinkageError
				| MalformedParameterizedTypeException | TypeNotPresentException e) {
			cache.putIfAbsent(fqcn, Optional.empty());
			return null;
		}
	}

	/**
	 * {@code type} as {@link #exactKey} spells it, except that a wildcard spells its bound, {@code ?}
	 * as {@code ? extends Object}, and a parameterized owner type is spelled in full, each after
	 * {@link #DECLARED_TYPE_MARKER}: these keys tell whether two declarations are one type, which
	 * {@link #UNKNOWN_TYPE_KEY} cannot. Throws what reading a wildcard's bound throws, what
	 * {@link #erasureOf} throws for an undeclared type variable, and
	 * {@link OversizedKeyException} past the key cap. Only a parameterized type and a generic array
	 * check the cap: a wildcard sits inside an argument list that checks it, a binding was capped
	 * when it was spelled, and a class spells the same {@link #exactKey} the caller reads next.
	 */
	@CheckReturnValue
	@Nonnull
	private static String declaredKey(@Nonnull Type type, @Nonnull Map<TypeVariable<?>, String> bindings) {
		return switch (type) {
			case Class<?> clazz -> clazz.isArray() ? declaredKey(clazz.getComponentType(), bindings) + "[]" : clazz.getName();
			case GenericArrayType array -> withinKeyCap(declaredKey(array.getGenericComponentType(), bindings) + "[]");
			case ParameterizedType parameterized -> {
				final var arguments = new StringJoiner(",", "<", ">");
				for (var argument : parameterized.getActualTypeArguments()) {
					if (arguments.add(declaredKey(argument, bindings)).length() > ProvenTypes.MAX_KEY_LENGTH)
						throw OversizedKeyException.INSTANCE;
				}
				final var owner = parameterized.getOwnerType() instanceof ParameterizedType parameterizedOwner
						? DECLARED_TYPE_MARKER + declaredKey(parameterizedOwner, bindings)
						: "";
				yield withinKeyCap(declaredKey(parameterized.getRawType(), bindings) + owner + arguments);
			}
			case TypeVariable<?> variable -> bindings.getOrDefault(variable, UNKNOWN_TYPE_KEY);
			case WildcardType wildcard -> {
				final var lower = wildcard.getLowerBounds();
				yield lower.length > 0
						? DECLARED_TYPE_MARKER + '-' + declaredKey(lower[0], bindings)
						: DECLARED_TYPE_MARKER + '+' + declaredKey(wildcard.getUpperBounds()[0], bindings);
			}
			case null -> throw new GenericSignatureFormatError();
			default -> UNKNOWN_TYPE_KEY;
		};
	}

	/**
	 * {@code clazz.getDeclaredMethods()}, or empty when a type named in a method descriptor is
	 * absent. See {@link #methodsOf} for why that is not the same question as loading the class.
	 */
	@CheckReturnValue
	@Nonnull
	private static Method[] declaredMethodsOf(@Nonnull Class<?> clazz) {
		try {
			return clazz.getDeclaredMethods();
		}
		catch (LinkageError e) {
			return new Method[0];
		}
	}

	/**
	 * Whether {@code getDeclaredMethods()} fails on {@code clazz} or a superclass, which
	 * {@link #declaredMethodsOf} reads as having none. {@code getMethods()} links only public
	 * signatures, so a private method naming an absent type leaves it working while the protected
	 * overloads {@link #callableMethods} reads alongside it go unseen.
	 */
	@CheckReturnValue
	private static boolean declaredMethodsUnreadable(@Nonnull Class<?> clazz) {
		try {
			for (var owner = clazz; owner != null; owner = owner.getSuperclass())
				owner.getDeclaredMethods();
			return false;
		}
		catch (LinkageError e) {
			return true;
		}
	}

	/**
	 * {@code method}'s parameter types as {@link #declaredKey} keys, read through {@code clazz} with
	 * its own type variables bound by {@code opaque}. A member reached through a raw supertype reads
	 * as its erasure (JLS 4.8, {@link #reachedRaw}). Null when no generic supertype of {@code clazz}
	 * leads to the declaring class, as only a class Signature attribute disagreeing with the
	 * interfaces the class implements can make it, since nothing then tells what its type variables
	 * are bound to.
	 */
	@CheckReturnValue
	@Nullable
	private static List<String> declaredSignature(
			@Nonnull Class<?> clazz,
			@Nonnull Method method,
			@Nonnull Map<TypeVariable<?>, String> opaque
	) {
		final var keys = new ArrayList<String>();
		if (reachedRaw(clazz, method.getDeclaringClass())) {
			for (var erasure : signatureErasures(method))
				keys.add(exactKey(erasure, Map.of()));
			return keys;
		}

		final var bindings = exactSupertypeBindings(clazz, method.getDeclaringClass(), opaque, true);
		if (bindings == null)
			return null;

		for (var parameter : method.getGenericParameterTypes())
			keys.add(declaredKey(parameter, bindings));
		return keys;
	}

	@CheckReturnValue
	static int declaredTypeParameterCount(@Nonnull String fqcn) {
		final var clazz = loadClass(fqcn);
		if (clazz == null)
			return -1;

		try {
			return clazz.getTypeParameters().length;
		}
		catch (LinkageError | TypeNotPresentException | MalformedParameterizedTypeException e) {
			// a generic signature naming an absent type answers nothing about the arity
			return -1;
		}
	}

	/**
	 * Whether {@code fqcn} or a supertype of it has a field named {@code fieldName} that a subclass in
	 * {@code fromPackage} (null for the default package) may inherit: a public one of a class or an
	 * interface, a protected one of a superclass, or a package-private one of a superclass in
	 * {@code fromPackage}. Null when the class does not load or its fields cannot be read, since an
	 * unread field may be that one.
	 */
	@CheckReturnValue
	@Nullable
	static Boolean declaresFieldNamed(@Nonnull String fqcn, @Nonnull String fieldName, @Nullable String fromPackage) {
		final var clazz = loadClass(fqcn);
		if (clazz == null)
			return null;

		final var caller = Caller.in(fromPackage);
		try {
			for (var field : clazz.getFields()) {
				if (field.getName().equals(fieldName))
					return true;
			}
			for (var owner = clazz; owner != null; owner = owner.getSuperclass()) {
				for (var field : owner.getDeclaredFields()) {
					final var modifiers = field.getModifiers();
					if (field.getName().equals(fieldName) && !Modifier.isPrivate(modifiers)
							&& (Modifier.isProtected(modifiers) || caller.inPackageOf(owner)))
						return true;
				}
			}
			return false;
		}
		catch (LinkageError e) {
			return null;
		}
	}

	/**
	 * Whether {@code fqcn} or a supertype of it declares a method named {@code methodName} whose
	 * erased parameter types are exactly {@code parameterFqcns}. Parameter types are compared as
	 * canonical names, so an array reads as {@code Foo[]} rather than the JVM's {@code [LFoo;},
	 * matching the check's own spelling.
	 *
	 * <p>Private supertype methods are excluded: they are not inherited and so cannot collide.
	 */
	@CheckReturnValue
	static boolean declaresMethodErasure(
			@Nonnull String fqcn,
			@Nonnull String methodName,
			@Nonnull List<String> parameterFqcns
	) {
		final var clazz = loadClass(fqcn);
		if (clazz == null)
			return false;

		for (var method : methodsOf(clazz)) {
			if (matchesErasure(method, methodName, parameterFqcns))
				return true;
		}
		for (var current = clazz; current != null; current = current.getSuperclass()) {
			for (var method : declaredMethodsOf(current)) {
				if (!Modifier.isPrivate(method.getModifiers())
						&& matchesErasure(method, methodName, parameterFqcns))
					return true;
			}
		}
		return false;
	}

	/**
	 * Whether {@code fqcn} has a method named {@code methodName} of any arity that a call through
	 * it, or a static import from it, may reach ({@link #callableMethods}): its public methods, an
	 * interface's own static ones included, and its superclasses' protected ones. Null when the class
	 * does not load or its members cannot be read, since an unread member may be that one.
	 */
	@CheckReturnValue
	@Nullable
	static Boolean declaresMethodNamed(@Nonnull String fqcn, @Nonnull String methodName) {
		final var clazz = loadClass(fqcn);
		// an interface has no superclass, so reading it as inherited would only drop its own statics
		return clazz == null
				? null
				: hasMethodNamed(fqcn, clazz, methodName, !clazz.isInterface(), Set.of(), Caller.UNKNOWN);
	}

	/**
	 * Whether {@code fqcn} or a supertype of it declares a method named {@code methodName} that a
	 * call of {@code argCount} arguments could select. A variable-arity method is applicable to every count
	 * from one below its declared one upward, so the counts need not match for one overload to take
	 * a call from another.
	 */
	@CheckReturnValue
	static boolean declaresOverloadAt(@Nonnull String fqcn, @Nonnull String methodName, int argCount) {
		final var clazz = loadClass(fqcn);
		if (clazz == null)
			return false;

		for (var method : methodsOf(clazz)) {
			// an implementor does not inherit an interface's static method, so it is not in the
			// overload set a call through this type resolves against
			if (!method.getName().equals(methodName)
					|| (Modifier.isStatic(method.getModifiers()) && method.getDeclaringClass().isInterface()))
				continue;

			final var declared = method.getParameterCount();
			if (declared == argCount || (method.isVarArgs() && argCount >= declared - 1))
				return true;
		}

		// getMethods sees only public members, so a protected or package-private supertype overload
		// is invisible there while still being in the overload set a call resolves against
		for (var current = clazz; current != null; current = current.getSuperclass()) {
			for (var method : declaredMethodsOf(current)) {
				if (Modifier.isPrivate(method.getModifiers()) || !method.getName().equals(methodName)
						|| (Modifier.isStatic(method.getModifiers()) && current.isInterface()))
					continue;

				// a package-private member of a supertype in another package is not inherited, so it
				// is not in the overload set either
				if (!Modifier.isPublic(method.getModifiers()) && !Modifier.isProtected(method.getModifiers())
						&& !current.isInterface()
						&& !current.getPackageName().equals(clazz.getPackageName()))
					continue;

				final var declared = method.getParameterCount();
				if (declared == argCount || (method.isVarArgs() && argCount >= declared - 1))
					return true;
			}
		}
		return false;
	}

	/**
	 * The binary name of the enum whose constant {@code fqcn} declares as {@code name}, or null when
	 * it declares no such constant or does not load. A field that is not an enum constant answers
	 * null too, whatever its type.
	 */
	@CheckReturnValue
	@Nullable
	public static String enumConstantTypeName(@Nonnull String fqcn, @Nonnull String name) {
		final var clazz = loadClass(fqcn);
		if (clazz == null)
			return null;

		try {
			for (var field : clazz.getFields()) {
				if (field.isEnumConstant() && field.getName().equals(name))
					return field.getType().getName();
			}
		}
		catch (LinkageError e) {
			return null;
		}
		return null;
	}

	/**
	 * The erasure of the type {@code key}, a {@link #declaredKey}, spells: its type arguments and
	 * owner dropped. A class type variable bound to {@link #OPAQUE_TYPE_KEY} keeps its key, since
	 * javac never reads one as its bound to make two declarations a subsignature of each other.
	 */
	@CheckReturnValue
	@Nonnull
	private static String erasedKey(@Nonnull String key) {
		var suffixStart = key.length();
		while (key.startsWith("[]", suffixStart - 2))
			suffixStart -= 2;
		var end = 0;
		while (end < suffixStart && key.charAt(end) != '<' && !key.startsWith(DECLARED_TYPE_MARKER, end))
			++end;
		return key.substring(0, end) + key.substring(suffixStart);
	}

	@CheckReturnValue
	@Nonnull
	private static List<String> erasedSignature(@Nonnull List<String> keys) {
		final var erased = new ArrayList<String>();
		for (var key : keys)
			erased.add(erasedKey(key));
		return erased;
	}

	/**
	 * The class {@code type} erases to (JLS 4.6), a type variable by its first bound. Only a class, a
	 * parameterized type, a type variable or a generic array stands where a parameter, a supertype,
	 * its type argument or a bound is read, so anything else erases to {@code Object}. So does a type
	 * variable whose bounds loop back to it ({@code <T extends U, U extends T>}), which javac rejects
	 * but other bytecode may carry. Throws {@link GenericSignatureFormatError} for the null core
	 * reflection reads a type variable no enclosing declaration declares as, which javac rejects too.
	 */
	@CheckReturnValue
	@Nonnull
	private static Class<?> erasureOf(@Nonnull Type type) {
		final var visited = new HashSet<TypeVariable<?>>();
		var current = type;
		while (current instanceof TypeVariable<?> variable && visited.add(variable))
			current = variable.getBounds()[0];
		return switch (current) {
			case Class<?> clazz -> clazz;
			case GenericArrayType array -> erasureOf(array.getGenericComponentType()).arrayType();
			case ParameterizedType parameterized -> erasureOf(parameterized.getRawType());
			case null -> throw new GenericSignatureFormatError();
			default -> Object.class;
		};
	}

	/** The exact type of {@code field} read through {@code clazz}, as {@link #exactInheritedFieldType} reads it. */
	@CheckReturnValue
	@Nonnull
	private static String exactFieldKey(
			@Nonnull Class<?> clazz, @Nonnull Field field, @Nullable List<String> typeArguments
	) {
		if (Modifier.isStatic(field.getModifiers()))
			return exactKey(field.getGenericType(), Map.of());

		final var declaring = field.getDeclaringClass();
		final var erased =
				typeArguments == null && readsRaw(clazz) ? readsRaw(declaring) : reachedRaw(clazz, declaring);
		return erased
				? exactKey(field.getType(), Map.of())
				: exactKey(field.getGenericType(), memberBindings(clazz, declaring, typeArguments));
	}

	/**
	 * The exact type of the field {@code fieldName} that a subclass of {@code fqcn} in
	 * {@code fromPackage} inherits ({@link #inheritedField}), as an {@link #exactMethods} key, or null
	 * when the class does not load, no field is inherited or its fields cannot be read. Null
	 * {@code typeArguments} is a raw receiver as there, and an instance field it, or a raw supertype
	 * on the way, erases reads as its erasure.
	 */
	@CheckReturnValue
	@Nullable
	static String exactInheritedFieldType(
			@Nonnull String fqcn,
			@Nonnull String fieldName,
			@Nullable List<String> typeArguments,
			@Nullable String fromPackage
	) {
		final var clazz = loadClass(fqcn);
		if (clazz == null)
			return null;

		try {
			final var field = inheritedField(clazz, fieldName, Caller.in(fromPackage));
			return field == null ? null : exactFieldKey(clazz, field, typeArguments);
		}
		catch (IllegalArgumentException | LinkageError | MalformedParameterizedTypeException | OversizedKeyException | SecurityException
				| StackOverflowError | TypeNotPresentException | UnsupportedOperationException e) {
			return null;
		}
	}

	/**
	 * {@code type} as an {@link #exactMethods} key, a type variable read through
	 * {@code bindings}. A wildcard, a type variable {@code bindings} lacks, and a member type of a
	 * parameterized type, whose arguments its own key cannot carry, read as
	 * {@link #UNKNOWN_TYPE_KEY}. Throws {@link OversizedKeyException} when the key, or the argument
	 * list on its way to one, grows past {@link ProvenTypes#MAX_KEY_LENGTH}, and, as
	 * {@link #erasureOf} does, {@link GenericSignatureFormatError} for an undeclared type variable.
	 */
	@CheckReturnValue
	@Nonnull
	private static String exactKey(@Nonnull Type type, @Nonnull Map<TypeVariable<?>, String> bindings) {
		return switch (type) {
			case Class<?> clazz -> withinKeyCap(clazz.isArray()
					? exactKey(clazz.getComponentType(), bindings) + "[]"
					: keyName(clazz)
			);
			case GenericArrayType array -> withinKeyCap(exactKey(array.getGenericComponentType(), bindings) + "[]");
			case ParameterizedType parameterized -> {
				if (parameterized.getOwnerType() instanceof ParameterizedType)
					yield UNKNOWN_TYPE_KEY;

				final var arguments = new StringJoiner(",", "<", ">");
				for (var argument : parameterized.getActualTypeArguments()) {
					if (arguments.add(exactKey(argument, bindings)).length() > ProvenTypes.MAX_KEY_LENGTH)
						throw OversizedKeyException.INSTANCE;
				}
				yield withinKeyCap(exactKey(parameterized.getRawType(), bindings) + arguments);
			}
			case TypeVariable<?> variable -> withinKeyCap(bindings.getOrDefault(variable, UNKNOWN_TYPE_KEY));
			case null -> throw new GenericSignatureFormatError();
			default -> UNKNOWN_TYPE_KEY;
		};
	}

	/**
	 * Each method named {@code methodName} that a call of {@code argCount} arguments through
	 * {@code fqcn}, made in {@code fromPackage} (null for the default package), may select
	 * ({@link #callableMethods}), its types read as keys: the binary name,
	 * then any type arguments between angle brackets, then a {@code []} per array dimension. A class
	 * type variable reads what {@code typeArguments}, in order, binds {@code fqcn}'s type parameters
	 * to, carried up through the supertypes to the class declaring the method; anything else that
	 * cannot be told, a method's own type variable and a wildcard included, reads as
	 * {@link #UNKNOWN_TYPE_KEY}. Null {@code typeArguments} on a generic class, or on an inner class
	 * of one, is a raw receiver, so a caller reading an inner class through a parameterized
	 * enclosing instance passes an empty list; a raw receiver's instance members are erased where
	 * {@link #readsRaw} says so (JLS 4.8), as are those
	 * reached through a raw supertype ({@link #reachedRaw}); a static member never is. Null when the
	 * class does not load or its members cannot be read, so an unread overload is never taken to be
	 * absent.
	 *
	 * <p>A method is read as javac reads it, by its Signature attribute where one disagrees with the
	 * descriptor ({@link #readsAsVarargs}). Null as well when a call of {@code argCount} arguments fits
	 * only the descriptor of an overload, or reaches one whose varargs flag its Signature contradicts,
	 * as javac rejects the first and fails on the second.
	 */
	@CheckReturnValue
	@Nullable
	static List<ExactMethod> exactMethods(
			@Nonnull String fqcn,
			@Nonnull String methodName,
			int argCount,
			@Nullable List<String> typeArguments,
			boolean statics,
			boolean inherited,
			@Nullable String fromPackage
	) {
		final var clazz = loadClass(fqcn);
		if (clazz == null)
			return null;

		try {
			if (hasUnreadableMembers(fqcn) || declaredMethodsUnreadable(clazz))
				return null;

			final var raw = typeArguments == null && !statics && readsRaw(clazz);
			final var methods = new ArrayList<ExactMethod>();
			final var callable = callableMethods(clazz, statics, inherited, Caller.in(fromPackage));
			for (var method : nearestOverloads(callable, methodName, argCount)) {
				if (method.isVarArgs() != readsAsVarargs(method) || !signatureAcceptsArgCount(method, argCount))
					return null;

				final var declaring = method.getDeclaringClass();
				final var erased = !Modifier.isStatic(method.getModifiers())
						&& (raw ? readsRaw(declaring) : reachedRaw(clazz, declaring));
				final Map<TypeVariable<?>, String> bindings =
						erased ? Map.of() : memberBindings(clazz, declaring, typeArguments);
				final var parameters = new ArrayList<String>();
				for (var parameter : erased ? signatureErasures(method) : method.getGenericParameterTypes())
					parameters.add(exactKey(parameter, bindings));
				final var returnType = exactKey(
						erased ? erasureOf(method.getGenericReturnType()) : method.getGenericReturnType(), bindings
				);
				methods.add(new ExactMethod(parameters, returnType, method.isVarArgs()));
			}
			return methods;
		}
		catch (IllegalArgumentException | LinkageError | MalformedParameterizedTypeException | OversizedKeyException
				| StackOverflowError | TypeNotPresentException | UnsupportedOperationException e) {
			return null;
		}
	}

	/**
	 * The single abstract method of the functional interface {@code fqcn} ({@link #samCandidates},
	 * folded by {@link #selectSam} when there are several), its types read as {@link #exactMethods}
	 * keys through {@code typeArguments}. Null when the class does not load, is not an interface, declares anything
	 * other than one abstract method, or has members that cannot be read, so an unread interface is
	 * never taken to have no method.
	 *
	 * <p>A type variable the target leaves unbound reads as {@link #UNKNOWN_TYPE_KEY}, which covers
	 * both a raw target and a wildcard-parameterised one. A raw target does not read as its erasure,
	 * since a lambda typed by one would hand its parameters a type the target never spelled.
	 */
	@CheckReturnValue
	@Nullable
	static ExactMethod exactSam(@Nonnull String fqcn, @Nullable List<String> typeArguments) {
		final var clazz = loadClass(fqcn);
		if (clazz == null || !clazz.isInterface())
			return null;

		try {
			final var candidates = samCandidates(clazz);
			if (candidates.isEmpty())
				return null;
			if (candidates.size() > 1)
				return selectSam(clazz, candidates, typeArguments);

			return exactSignature(clazz, candidates.getFirst(), typeArguments);
		}
		catch (IllegalArgumentException | LinkageError | MalformedParameterizedTypeException | OversizedKeyException
				| StackOverflowError | TypeNotPresentException | UnsupportedOperationException e) {
			return null;
		}
	}

	/**
	 * {@code method}'s types read as {@link #exactKey} keys through a receiver of {@code clazz}
	 * written with {@code typeArguments} ({@link #memberBindings}), from its Signature attribute as
	 * javac reads it ({@link #readsAsVarargs}), or as its erasure when reached through a raw
	 * supertype ({@link #reachedRaw}). Throws what reading a generic signature throws, and
	 * {@link OversizedKeyException} past the key cap.
	 */
	@CheckReturnValue
	@Nonnull
	private static ExactMethod exactSignature(
			@Nonnull Class<?> clazz,
			@Nonnull Method method,
			@Nullable List<String> typeArguments
	) {
		final var parameters = new ArrayList<String>();
		if (reachedRaw(clazz, method.getDeclaringClass())) {
			for (var erasure : signatureErasures(method))
				parameters.add(exactKey(erasure, Map.of()));
			return new ExactMethod(
					parameters, exactKey(erasureOf(method.getGenericReturnType()), Map.of()), readsAsVarargs(method)
			);
		}

		final var bindings = memberBindings(clazz, method.getDeclaringClass(), typeArguments);
		for (var parameter : method.getGenericParameterTypes())
			parameters.add(exactKey(parameter, bindings));
		return new ExactMethod(parameters, exactKey(method.getGenericReturnType(), bindings), readsAsVarargs(method));
	}

	/**
	 * What {@code target}'s type parameters are bound to as {@link #exactKey} keys, or as
	 * {@link #declaredKey} keys when {@code declared}, seen from {@code current}, a subtype of it
	 * whose own are bound by {@code bindings} ({@link #supertypeBindings}).
	 */
	@CheckReturnValue
	@Nullable
	private static Map<TypeVariable<?>, String> exactSupertypeBindings(
			@Nonnull Class<?> current,
			@Nonnull Class<?> target,
			@Nonnull Map<TypeVariable<?>, String> bindings,
			boolean declared
	) {
		return declared
				? supertypeBindings(current, target, bindings, (type, outer) -> withinKeyCap(declaredKey(type, outer)))
				: supertypeBindings(current, target, bindings, ReflectionUtil::exactKey);
	}

	/**
	 * {@code clazz.getConstructors()} or {@code getMethods()}, or empty when a descriptor type is
	 * absent. See {@link #methodsOf}.
	 */
	@CheckReturnValue
	@Nonnull
	private static Executable[] executablesOf(@Nonnull Class<?> clazz, boolean constructors) {
		try {
			return constructors ? clazz.getConstructors() : clazz.getMethods();
		}
		catch (LinkageError e) {
			return new Executable[0];
		}
	}

	/**
	 * The declared type of the field {@code fieldName} that code in {@code fromPackage} reads through
	 * {@code fqcn} ({@link #inheritedField}), or null when the class does not load, no such field is
	 * visible there or its fields cannot be read.
	 */
	@CheckReturnValue
	@Nullable
	static String fieldTypeName(@Nonnull String fqcn, @Nonnull String fieldName, @Nullable String fromPackage) {
		final var clazz = loadClass(fqcn);
		if (clazz == null)
			return null;

		try {
			final var field = inheritedField(clazz, fieldName, Caller.in(fromPackage));
			return field == null ? null : field.getType().getName();
		}
		catch (LinkageError | SecurityException e) {
			return null;
		}
	}

	/**
	 * The {@code String} parameter of a {@code methodName} overload on {@code fqcn} taking
	 * {@code argCount} arguments that has a {@code Charset} sibling overload, with the class
	 * declaring that sibling, or null when there is none. {@code "new"} names the constructors.
	 */
	@CheckReturnValue
	@Nullable
	static CharsetParameter findCharsetParameter(@Nonnull String fqcn, @Nonnull String methodName, int argCount) {
		final var clazz = loadClass(fqcn);
		if (clazz == null)
			return null;

		final var methods = executablesOf(clazz, "new".equals(methodName));

		for (var method : methods) {
			if (!"new".equals(methodName) && !method.getName().equals(methodName))
				continue;
			final var params = method.getParameterTypes();
			if (params.length != argCount)
				continue;

			for (var i = 0; i < params.length; ++i) {
				if (params[i] != String.class)
					continue;
				final var overload = charsetOverload(methods, method, i);
				if (overload != null)
					return new CharsetParameter(i, overload.getDeclaringClass().getName());
			}
		}
		return null;
	}

	/**
	 * Given a FQCN, returns the simple name of the most specific collection
	 * interface the class implements (List, Set, Map, Deque, Queue, Collection),
	 * or {@code null} if the class is not a concrete collection type.
	 */
	@CheckReturnValue
	@Nullable
	public static String findCollectionInterface(@Nonnull String fqcn) {
		final var clazz = loadClass(fqcn);
		if (clazz == null || clazz.isInterface() || Modifier.isAbstract(clazz.getModifiers()))
			return null;

		try {
			if (List.class.isAssignableFrom(clazz) && Deque.class.isAssignableFrom(clazz))
				return null;

			if (Deque.class.isAssignableFrom(clazz))
				return "Deque";
			if (List.class.isAssignableFrom(clazz))
				return "List";
			if (Map.class.isAssignableFrom(clazz))
				return "Map";
			if (Queue.class.isAssignableFrom(clazz))
				return "Queue";
			if (Set.class.isAssignableFrom(clazz))
				return "Set";
			if (Collection.class.isAssignableFrom(clazz))
				return "Collection";
		}
		catch (LinkageError e) {
			// a supertype missing from the classpath makes isAssignableFrom throw rather than
			// answer, and an Error escaping a check aborts the run instead of failing one file
			return null;
		}
		return null;
	}

	@CheckReturnValue
	private static boolean fitsUnder(@Nonnull Class<?> erasure, @Nonnull Set<Class<?>> erasures) {
		for (var other : erasures) {
			if (!other.isAssignableFrom(erasure))
				return false;
		}
		return true;
	}

	/**
	 * The return type name of the public method on {@code fqcn} named {@code methodName}
	 * that accepts {@code argCount} arguments, or null when there is no such method or the
	 * surviving overloads disagree on the return type.
	 *
	 * <p>Bridge and synthetic methods are skipped: {@code getMethods()} lists the bridge
	 * for a covariant override first, so reading the first name match answers
	 * {@code AbstractStringBuilder} for {@code StringBuilder.append}.
	 *
	 * @return the JVM <em>binary</em> name, so an array comes back as {@code [C} or
	 *         {@code [Ljava.lang.String;} and a nested type as {@code Foo$Bar}. Never text to emit
	 *         into source.
	 */
	@CheckReturnValue
	@Nullable
	public static String getMethodReturnTypeName(@Nonnull String fqcn, @Nonnull String methodName, int argCount) {
		final var clazz = loadClass(fqcn);
		if (clazz == null)
			return null;

		String found = null;
		for (var method : methodsOf(clazz)) {
			if (method.isBridge() || method.isSynthetic())
				continue;
			if (!method.getName().equals(methodName) || !acceptsArgCount(method, argCount))
				continue;

			final var returnType = method.getReturnType().getName();
			if (found == null)
				found = returnType;
			else if (!found.equals(returnType))
				return null;
		}
		return found;
	}

	/**
	 * If at least one public method (or constructor when {@code methodName}
	 * is {@code "new"}) with the given name and parameter count is varargs,
	 * and no competing non-varargs overload exists, returns the component
	 * type of the varargs array parameter. Otherwise returns {@code null}.
	 *
	 * <p>A non-varargs overload "competes" only when its last parameter
	 * can accept an array argument (e.g. {@code Object} or {@code Object[]}).
	 * Non-varargs overloads whose last parameter cannot accept arrays
	 * (e.g. {@code Iterable}, {@code List}) are ignored because the
	 * compiler cannot select them when the call site passes an explicit
	 * array.
	 *
	 * <p>A varargs overload with fewer parameters also takes the call, by
	 * variable arity, with the array as one of its elements:
	 * {@code String.format("%s", x, new Object[]{})} binds to
	 * {@code format(String, Object...)}, since {@code "%s"} is not the
	 * {@code Locale} that {@code format(Locale, String, Object...)} takes
	 * first. The argument types decide between the two, so neither is
	 * known and this returns {@code null}.
	 */
	@CheckReturnValue
	@Nullable
	static Class<?> getVarArgsComponentType(@Nonnull String fqcn, @Nonnull String methodName, int argCount) {
		if (argCount <= 0)
			return null;

		final var clazz = loadClass(fqcn);
		if (clazz == null)
			return null;

		final var methods = executablesOf(clazz, "new".equals(methodName));

		Class<?> componentType = null;
		for (var method : methods) {
			if (!"new".equals(methodName) && !method.getName().equals(methodName))
				continue;
			if (method.isVarArgs() && method.getParameterCount() < argCount)
				return null;
			if (method.getParameterCount() != argCount)
				continue;

			final var params = method.getParameterTypes();
			final var lastParam = params[params.length - 1];
			if (method.isVarArgs()) {
				final var lastParamComponent = lastParam.getComponentType();
				if (componentType == null)
					componentType = lastParamComponent;
				else if (componentType != lastParamComponent)
					return null;
			}
			else if (lastParam.isArray() || lastParam.isAssignableFrom(Object[].class))
				return null;
		}
		return componentType;
	}

	/**
	 * Whether the class file of {@code owner} gives its field {@code fieldName} a
	 * {@code ConstantValue} attribute (JVMS 4.7.2), which javac writes for a constant variable
	 * (JLS 4.12.4) and reads back to inline every use of it. False when the class file cannot be
	 * read, so an unread field never passes for a constant.
	 */
	@CheckReturnValue
	private static boolean hasConstantValue(@Nonnull Class<?> owner, @Nonnull String fieldName) {
		final var binaryName = owner.getName();
		final var classFile = binaryName.substring(binaryName.lastIndexOf('.') + 1) + JavaFiles.CLASS_SUFFIX;
		try (var stream = owner.getResourceAsStream(classFile)) {
			if (stream == null)
				return false;

			final var in = new DataInputStream(new BufferedInputStream(stream));
			if (in.readInt() != CLASS_FILE_MAGIC)
				return false;
			// the minor and major version
			in.skipNBytes(4);
			final var poolCount = in.readUnsignedShort();
			final var utf8 = new String[poolCount];
			var index = 1;
			while (index < poolCount) {
				final var tag = in.readUnsignedByte();
				if (tag == 1)
					utf8[index] = in.readUTF();
				else if (tag >= CONSTANT_POOL_ENTRY_SIZES.length || CONSTANT_POOL_ENTRY_SIZES[tag] == 0)
					return false;
				else
					in.skipNBytes(CONSTANT_POOL_ENTRY_SIZES[tag]);
				// a long or a double takes two entries (JVMS 4.4.5)
				index += CONSTANT_POOL_ENTRY_SIZES[tag] == 8 ? 2 : 1;
			}
			// the access flags, this class and its superclass, then the interfaces
			in.skipNBytes(6);
			in.skipNBytes(2L * in.readUnsignedShort());
			final var fieldCount = in.readUnsignedShort();
			for (var i = 0; i < fieldCount; ++i) {
				in.skipNBytes(2);
				final var matches = fieldName.equals(utf8[in.readUnsignedShort()]);
				in.skipNBytes(2);
				final var attributeCount = in.readUnsignedShort();
				for (var j = 0; j < attributeCount; ++j) {
					final var attribute = utf8[in.readUnsignedShort()];
					if (matches && CONSTANT_VALUE_ATTRIBUTE.equals(attribute))
						return true;
					in.skipNBytes(Integer.toUnsignedLong(in.readInt()));
				}
				if (matches)
					return false;
			}
			return false;
		}
		catch (IOException | IndexOutOfBoundsException e) {
			return false;
		}
	}

	/**
	 * Checks whether every overload of the named method on the given class
	 * accepting {@code argCount} arguments returns a method-level
	 * {@link TypeVariable} (one declared on the method itself, not the class)
	 * that none of its parameters supply. Class-level type parameters
	 * like {@code List<E>.get()} are excluded because {@code var} correctly
	 * infers the type from the receiver.
	 *
	 * <p>An overload is read as javac reads it, by its Signature attribute ({@link #readsAsVarargs}).
	 * False when the call reaches one whose varargs flag its Signature contradicts, which javac fails
	 * on, or when any overload of the name has a Signature that cannot be read, as its arity cannot
	 * be told. A synthetic method is no overload, since javac ignores it: a bridge such as
	 * {@code Object read()} for an override binding the type parameter that bounds {@code T read()}
	 * has no Signature and would otherwise refute the generic one.
	 */
	@CheckReturnValue
	static boolean hasGenericReturnType(@Nonnull String fqcn, @Nonnull String methodName, int argCount) {
		final var clazz = loadClass(fqcn);
		if (clazz == null)
			return false;

		var hasAnyOverload = false;
		for (var method : methodsOf(clazz)) {
			if (method.isSynthetic() || !method.getName().equals(methodName))
				continue;

			try {
				if (!signatureAcceptsArgCount(method, argCount))
					continue;

				if (method.isVarArgs() != readsAsVarargs(method))
					return false;
			}
			catch (IllegalArgumentException | LinkageError | MalformedParameterizedTypeException | StackOverflowError
					| TypeNotPresentException | UnsupportedOperationException e) {
				return false;
			}

			if (!needsTargetTypeInference(method, argCount))
				return false;

			hasAnyOverload = true;
		}
		return hasAnyOverload;
	}

	@CheckReturnValue
	static boolean hasMethod(@Nonnull String fqcn, @Nonnull String methodName) {
		final var clazz = loadClass(fqcn);
		if (clazz == null)
			return false;

		for (var method : methodsOf(clazz)) {
			if (method.getName().equals(methodName))
				return true;
		}
		return false;
	}

	/**
	 * Whether {@link #callableMethods} of {@code clazz}, loaded from {@code fqcn}, for
	 * {@code caller}, holds a method named {@code methodName} that a class outside
	 * {@code ignoredDeclarers} declares. Null when its members cannot be read.
	 */
	@CheckReturnValue
	@Nullable
	private static Boolean hasMethodNamed(
			@Nonnull String fqcn,
			@Nonnull Class<?> clazz,
			@Nonnull String methodName,
			boolean inherited,
			@Nonnull Set<String> ignoredDeclarers,
			@Nonnull Caller caller
	) {
		try {
			if (hasUnreadableMembers(fqcn) || declaredMethodsUnreadable(clazz))
				return null;

			for (var method : callableMethods(clazz, false, inherited, caller)) {
				if (method.getName().equals(methodName)
						&& !ignoredDeclarers.contains(method.getDeclaringClass().getName()))
					return true;
			}
			return false;
		}
		catch (StackOverflowError e) {
			return null;
		}
	}

	/**
	 * Whether {@code fqcn} loads but its members cannot be read, because a type named in a method
	 * descriptor is absent. {@link #methodsOf} folds that into an empty array, which is the right
	 * answer for "does this declare X" and the wrong one for "is it safe to rewrite against this",
	 * where an unreadable type has to count as unknown rather than as declaring nothing.
	 */
	@CheckReturnValue
	static boolean hasUnreadableMembers(@Nonnull String fqcn) {
		final var clazz = loadClass(fqcn);
		if (clazz == null)
			return false;

		try {
			clazz.getMethods();
			return false;
		}
		catch (LinkageError e) {
			return true;
		}
	}

	/**
	 * The field named {@code fieldName} that a subclass of {@code clazz} written by {@code caller}
	 * inherits (JLS 8.3): the nearest declaration up its superclasses, which hides every farther one,
	 * when it is public or protected, or package-private with each class from {@code clazz} up to its
	 * declarer in the caller's package; failing any such declaration, a public field of an interface.
	 * Null when the nearest declaration is private or package-private elsewhere, which no subclass
	 * there inherits, or when no type has the field.
	 */
	@CheckReturnValue
	@Nullable
	private static Field inheritedField(@Nonnull Class<?> clazz, @Nonnull String fieldName, @Nonnull Caller caller) {
		var inPackage = true;
		for (var owner = clazz; owner != null; owner = owner.getSuperclass()) {
			inPackage &= caller.inPackageOf(owner);
			for (var field : owner.getDeclaredFields()) {
				if (!field.getName().equals(fieldName))
					continue;
				final var modifiers = field.getModifiers();
				return Modifier.isPublic(modifiers) || Modifier.isProtected(modifiers)
						|| inPackage && !Modifier.isPrivate(modifiers)
						? field
						: null;
			}
		}
		for (var field : clazz.getFields()) {
			if (field.getName().equals(fieldName))
				return field;
		}
		return null;
	}

	/**
	 * The canonical name of the member type {@code qualifiedName} names through a type that inherits
	 * it rather than declares it ({@link #inheritedMemberClass}), such as {@code java.util.Map.Entry}
	 * for {@code java.util.HashMap.Entry}: the only name an import of it may spell (JLS 6.7, 7.5.1).
	 * Null when {@code qualifiedName} is that canonical name, whether it loads as written or not, when
	 * no prefix of it loads, or when a segment past its longest prefix that loads names no member type
	 * or two. {@link #UNKNOWN_TYPE_KEY} when a class along the way cannot be read, since the name may
	 * be either.
	 */
	@CheckReturnValue
	@Nullable
	static String inheritedMemberCanonicalName(@Nonnull String qualifiedName, @Nullable String fromPackage) {
		var owner = loadClass(qualifiedName);
		if (owner != null)
			return null;
		var end = qualifiedName.length();
		while (owner == null) {
			end = qualifiedName.lastIndexOf('.', end - 1);
			if (end < 0)
				return null;
			owner = loadClass(qualifiedName.substring(0, end));
		}
		var member = owner.getName();
		for (var segment : qualifiedName.substring(end + 1).split("\\.")) {
			member = inheritedMemberClass(member, segment, false, fromPackage);
			if (member == null || AMBIGUOUS_TYPE_KEY.equals(member))
				return null;
			if (UNKNOWN_TYPE_KEY.equals(member))
				return UNKNOWN_TYPE_KEY;
		}
		final var memberClass = loadClass(member);
		if (memberClass == null)
			return UNKNOWN_TYPE_KEY;
		final var canonical = memberClass.getCanonicalName();
		return qualifiedName.equals(canonical) ? null : canonical;
	}

	/**
	 * The binary name of the member class or interface named {@code simpleName} that a subclass of
	 * {@code fqcn} in {@code fromPackage} (null for the default package) inherits (JLS 8.5), or, with
	 * {@code staticOnly}, that a static import of {@code fqcn} there brings in (JLS 7.5.3), along every
	 * path through its superclasses and superinterfaces. One counts when code in {@code fromPackage}
	 * may access it: a public one, a non-private one declared in {@code fromPackage}, or, by
	 * inheritance only, a protected one; with {@code staticOnly} only a static one. Any declaration of
	 * the name, counted or not, hides its declaring class's supertypes' member types of the name, so
	 * the path stops there. Null when there is none, {@link #AMBIGUOUS_TYPE_KEY} when two different
	 * ones remain, and {@link #UNKNOWN_TYPE_KEY} when the class does not load or its members cannot be
	 * read, since an unread member type may be that one.
	 */
	@CheckReturnValue
	@Nullable
	static String inheritedMemberClass(
			@Nonnull String fqcn, @Nonnull String simpleName, boolean staticOnly, @Nullable String fromPackage
	) {
		final var clazz = loadClass(fqcn);
		if (clazz == null)
			return UNKNOWN_TYPE_KEY;

		final var caller = Caller.in(fromPackage);
		final var found = new HashSet<String>();
		try {
			final var pending = new ArrayDeque<Class<?>>();
			final var visited = new HashSet<Class<?>>();
			pending.add(clazz);
			while (!pending.isEmpty()) {
				final var owner = pending.poll();
				if (!visited.add(owner))
					continue;

				var hides = false;
				for (var member : owner.getDeclaredClasses()) {
					if (!member.getSimpleName().equals(simpleName))
						continue;
					hides = true;
					final var modifiers = member.getModifiers();
					if (Modifier.isPrivate(modifiers) || staticOnly && !Modifier.isStatic(modifiers))
						continue;
					if (Modifier.isPublic(modifiers) || caller.inPackageOf(owner)
							|| !staticOnly && Modifier.isProtected(modifiers))
						found.add(member.getName());
				}
				if (hides)
					continue;
				if (owner.getSuperclass() != null)
					pending.add(owner.getSuperclass());
				pending.addAll(List.of(owner.getInterfaces()));
			}
		}
		catch (LinkageError | SecurityException e) {
			return UNKNOWN_TYPE_KEY;
		}
		if (found.size() > 1)
			return AMBIGUOUS_TYPE_KEY;
		return found.isEmpty() ? null : found.iterator().next();
	}

	/**
	 * Whether a subclass of {@code fqcn} in {@code fromPackage} (null for the default package)
	 * inherits a method named {@code methodName} of any arity ({@link #callableMethods}), which is
	 * what makes the class the one a bare call of that name binds in (JLS 15.12.1). An interface's
	 * static method is never inherited (JLS 8.4.8), and one a class in {@code ignoredDeclarers}
	 * declares does not count. Null when the class does not load or its members cannot be read, since
	 * an unread member may be that one.
	 */
	@CheckReturnValue
	@Nullable
	static Boolean inheritsMethodNamed(
			@Nonnull String fqcn,
			@Nonnull String methodName,
			@Nonnull Set<String> ignoredDeclarers,
			@Nullable String fromPackage
	) {
		final var clazz = loadClass(fqcn);
		return clazz == null
				? null
				: hasMethodNamed(fqcn, clazz, methodName, true, ignoredDeclarers, Caller.in(fromPackage));
	}

	/** Whether {@code fqcn} loads ({@link #loadClass}) as an annotation type. */
	@CheckReturnValue
	static boolean isAnnotationType(@Nonnull String fqcn) {
		final var clazz = loadClass(fqcn);
		return clazz != null && clazz.isAnnotation();
	}

	@CheckReturnValue
	static boolean isCharSequenceNotString(@Nonnull String fqcn) {
		if ("java.lang.String".equals(fqcn))
			return false;

		final var clazz = loadClass(fqcn);
		if (clazz == null)
			return false;

		try {
			return CharSequence.class.isAssignableFrom(clazz);
		}
		catch (LinkageError e) {
			return false;
		}
	}

	@CheckReturnValue
	private static boolean isChecked(@Nonnull Class<?> thrown) {
		return Exception.class.isAssignableFrom(thrown) && !RuntimeException.class.isAssignableFrom(thrown);
	}

	/**
	 * Whether {@code field} is a constant variable (JLS 4.12.4): {@code final}, and given a
	 * {@code ConstantValue} by its class file ({@link #hasConstantValue}), so javac inlines a read of
	 * it rather than reaching its class.
	 */
	@CheckReturnValue
	private static boolean isConstantField(@Nonnull Field field) {
		return Modifier.isFinal(field.getModifiers()) && hasConstantValue(field.getDeclaringClass(), field.getName());
	}

	/**
	 * Whether the field {@code fieldName} that code of {@code fromPackage} reads through {@code fqcn}
	 * ({@link #inheritedField}) is a constant variable ({@link #isConstantField(Field)}).
	 */
	@CheckReturnValue
	static boolean isConstantField(@Nonnull String fqcn, @Nonnull String fieldName, @Nullable String fromPackage) {
		final var clazz = loadClass(fqcn);
		if (clazz == null)
			return false;

		try {
			final var field = inheritedField(clazz, fieldName, Caller.in(fromPackage));
			return field != null && isConstantField(field);
		}
		catch (LinkageError | SecurityException e) {
			return false;
		}
	}

	/**
	 * Whether {@code supertype} is a proper supertype of {@code clazz} by its descriptors. A class
	 * Signature listing anything else, {@code clazz} itself included, is forged, and following it can
	 * cycle, so the supertype walks skip it.
	 */
	@CheckReturnValue
	private static boolean isDescriptorSupertype(@Nonnull Class<?> supertype, @Nonnull Class<?> clazz) {
		return supertype != clazz && supertype.isAssignableFrom(clazz);
	}

	/**
	 * Whether a read of the field {@code fieldName} that code of {@code fromPackage} reads through
	 * {@code fqcn} ({@link #inheritedField}) can be dropped with nothing lost: an instance field that is
	 * not {@code volatile}, whose read has no happens-before edge, or a constant variable
	 * ({@link #isConstantField(Field)}), whose read initializes no class. Any other static read may be
	 * the one that initializes its class (JLS 12.4.1). False when the class does not load, has no such
	 * field or its fields cannot be read.
	 */
	@CheckReturnValue
	static boolean isDroppableFieldRead(@Nonnull String fqcn, @Nonnull String fieldName, @Nullable String fromPackage) {
		final var clazz = loadClass(fqcn);
		if (clazz == null)
			return false;

		try {
			final var field = inheritedField(clazz, fieldName, Caller.in(fromPackage));
			if (field == null)
				return false;
			return Modifier.isStatic(field.getModifiers())
					? isConstantField(field)
					: !Modifier.isVolatile(field.getModifiers());
		}
		catch (LinkageError | SecurityException e) {
			return false;
		}
	}

	/**
	 * Whether a lambda can implement {@code fqcn}: an interface with one abstract method
	 * ({@link #samCandidates}, folded by {@link #selectSam} when there are several) whose descriptor
	 * takes no type parameters of its own. JLS 9.8
	 * counts a generic method as a functional interface's one method, but JLS 15.27.3 gives a lambda
	 * no way to declare one, so {@code <T> T convert(Object)} takes an anonymous class and no lambda.
	 */
	@CheckReturnValue
	static boolean isFunctionalInterface(@Nonnull String fqcn) {
		final var clazz = loadClass(fqcn);
		if (clazz == null || !clazz.isInterface())
			return false;

		try {
			final var candidates = samCandidates(clazz);
			if (candidates.isEmpty())
				return false;

			return candidates.size() == 1
					? candidates.getFirst().getTypeParameters().length == 0
					: selectSam(clazz, candidates, null) != null;
		}
		catch (IllegalArgumentException | LinkageError | MalformedParameterizedTypeException | OversizedKeyException
				| StackOverflowError | TypeNotPresentException | UnsupportedOperationException e) {
			return false;
		}
	}

	/**
	 * Whether {@code clazz} is an inner class (JLS 8.1.3) of a generic class: a member class that is
	 * not static, enclosed by a generic class directly or through further inner classes. Its type
	 * takes the type arguments of that enclosing instance, which its name does not carry.
	 */
	@CheckReturnValue
	private static boolean isInnerClassOfGeneric(@Nonnull Class<?> clazz) {
		var inner = clazz;
		while (inner.isMemberClass() && !Modifier.isStatic(inner.getModifiers())) {
			final var enclosing = inner.getEnclosingClass();
			if (enclosing.getTypeParameters().length > 0)
				return true;
			inner = enclosing;
		}
		return false;
	}

	/** {@link #isInnerClassOfGeneric(Class)} on {@code fqcn}, true as well when an enclosing class cannot be read, since it may be generic. */
	@CheckReturnValue
	static boolean isInnerClassOfGeneric(@Nonnull String fqcn) {
		try {
			final var clazz = loadClass(fqcn);
			return clazz != null && isInnerClassOfGeneric(clazz);
		}
		catch (LinkageError e) {
			return true;
		}
	}

	@CheckReturnValue
	public static boolean isResolvableClass(@Nonnull String fqn) {
		return loadClass(fqn) != null;
	}

	/**
	 * What an {@link #exactKey} erases to, or null when the key names no loadable type. Throws
	 * {@link StackOverflowError} when loading it overflowed ({@link #cachedLoad}): read as a type that
	 * does not load, it would let a wider return outrank it. Throws
	 * {@link UnsupportedOperationException} for an array of {@code void} or of more than
	 * {@link #MAX_ARRAY_DIMENSIONS}, whether or not its element loads, which only type arguments no
	 * compiling source writes can spell: read as an unloadable type, the key itself would win the
	 * ranking.
	 */
	@CheckReturnValue
	@Nullable
	private static Class<?> keyErasure(@Nonnull String key) {
		var erased = key;
		var dimensions = 0;
		while (erased.endsWith("[]")) {
			erased = erased.substring(0, erased.length() - 2);
			++dimensions;
		}
		if (dimensions > MAX_ARRAY_DIMENSIONS)
			throw new UnsupportedOperationException();

		final var arguments = erased.indexOf('<');
		if (arguments >= 0)
			erased = erased.substring(0, arguments);

		final Class<?> loaded = switch (erased) {
			case "boolean" -> boolean.class;
			case "byte" -> byte.class;
			case "char" -> char.class;
			case "double" -> double.class;
			case "float" -> float.class;
			case "int" -> int.class;
			case "long" -> long.class;
			case "short" -> short.class;
			case "void" -> void.class;
			default -> {
				final var found = cachedLoad(erased);
				if (found == null)
					throw new StackOverflowError();
				yield found.orElse(null);
			}
		};
		if (loaded == null)
			return null;

		var answer = loaded;
		for (var i = 0; i < dimensions; ++i)
			answer = answer.arrayType();
		return answer;
	}

	/** {@code clazz}'s binary name, throwing {@link TypeNotPresentException} when it holds {@link #KEY_SYNTAX}. */
	@CheckReturnValue
	@Nonnull
	private static String keyName(@Nonnull Class<?> clazz) {
		final var name = clazz.getName();
		for (var i = 0; i < name.length(); ++i) {
			if (KEY_SYNTAX.indexOf(name.charAt(i)) >= 0)
				throw new TypeNotPresentException(name, null);
		}
		return name;
	}

	/**
	 * The least upper bound (JLS 4.10.4) of the classes {@code fqcns} name, where it is one class: the
	 * only minimal type among the supertypes they all share. Null when there are none, a class does
	 * not load, or they share a supertype that the nearest shared class lacks, which makes the bound
	 * an intersection, or that class is generic, whose arguments the bound would have to infer.
	 */
	@CheckReturnValue
	@Nullable
	static String leastUpperBound(@Nonnull List<String> fqcns) {
		final var shared = new HashSet<Class<?>>();
		for (var i = 0; i < fqcns.size(); ++i) {
			final var clazz = loadClass(fqcns.get(i));
			if (clazz == null)
				return null;

			final var supertypes = new HashSet<Class<?>>();
			final var pending = new ArrayDeque<Class<?>>();
			pending.add(clazz);
			try {
				while (!pending.isEmpty()) {
					final var type = pending.poll();
					if (!supertypes.add(type))
						continue;
					if (type.getSuperclass() != null)
						pending.add(type.getSuperclass());
					pending.addAll(List.of(type.getInterfaces()));
				}
			}
			catch (LinkageError e) {
				return null;
			}
			if (i == 0)
				shared.addAll(supertypes);
			else
				shared.retainAll(supertypes);
		}

		Class<?> minimal = null;
		for (var candidate : shared) {
			if (shared.stream().anyMatch(other -> other != candidate && candidate.isAssignableFrom(other)))
				continue;
			if (minimal != null)
				return null;
			minimal = candidate;
		}
		try {
			return minimal == null || minimal.getTypeParameters().length > 0 ? null : keyName(minimal);
		}
		catch (GenericSignatureFormatError | TypeNotPresentException e) {
			return null;
		}
	}

	/** The class {@code fqcn} names ({@link #cachedLoad}), or null when it does not load or the attempt overflowed. */
	@CheckReturnValue
	@Nullable
	private static Class<?> loadClass(@Nonnull String fqcn) {
		final var loaded = cachedLoad(fqcn);
		return loaded == null ? null : loaded.orElse(null);
	}

	@CheckReturnValue
	private static boolean matchesErasure(
			@Nonnull Method method,
			@Nonnull String methodName,
			@Nonnull List<String> parameterFqcns
	) {
		// a bridge or synthetic method restates a signature the declared one already carries, and an
		// implementor does not inherit an interface's static method, so neither can collide
		if (method.isBridge() || method.isSynthetic()
				|| (Modifier.isStatic(method.getModifiers()) && method.getDeclaringClass().isInterface()))
			return false;

		if (!method.getName().equals(methodName))
			return false;

		final var params = method.getParameterTypes();
		if (params.length != parameterFqcns.size())
			return false;

		try {
			for (var i = 0; i < params.length; ++i) {
				final var canonical = params[i].getCanonicalName();
				if (canonical == null || !canonical.equals(parameterFqcns.get(i)))
					return false;
			}
		}
		catch (LinkageError e) {
			// a parameter type whose enclosing class is absent cannot show the erasures match
			return false;
		}
		return true;
	}

	/**
	 * What a member {@code declaring} declares reads its class's type variables as through a
	 * receiver of {@code clazz} written with {@code typeArguments}: {@code clazz}'s own bound to them
	 * in order, none when the counts differ, then carried up ({@link #exactSupertypeBindings}).
	 */
	@CheckReturnValue
	@Nonnull
	private static Map<TypeVariable<?>, String> memberBindings(
			@Nonnull Class<?> clazz,
			@Nonnull Class<?> declaring,
			@Nullable List<String> typeArguments
	) {
		final var parameters = clazz.getTypeParameters();
		final var bindings = new HashMap<TypeVariable<?>, String>();
		if (typeArguments != null && typeArguments.size() == parameters.length) {
			for (var i = 0; i < parameters.length; ++i)
				bindings.put(parameters[i], typeArguments.get(i));
		}

		final var declared = exactSupertypeBindings(clazz, declaring, bindings, false);
		return declared == null ? Map.of() : declared;
	}

	/**
	 * Whether {@code type} mentions one of {@code typeVariables}, directly, through a type argument,
	 * a wildcard bound or an array component, or through the bound of a type variable it names that
	 * the constructor or method declares.
	 */
	@CheckReturnValue
	private static boolean mentionsTypeVariable(@Nonnull Type type, @Nonnull Set<TypeVariable<?>> typeVariables) {
		final var visited = new HashSet<TypeVariable<?>>();
		final var pending = new ArrayDeque<Type>();
		pending.push(type);
		while (!pending.isEmpty()) {
			switch (pending.pop()) {
				case GenericArrayType array -> pending.push(array.getGenericComponentType());
				case ParameterizedType parameterized -> {
					pending.addAll(List.of(parameterized.getActualTypeArguments()));
					if (parameterized.getOwnerType() != null)
						pending.push(parameterized.getOwnerType());
				}
				case TypeVariable<?> variable -> {
					if (typeVariables.contains(variable))
						return true;
					if (visited.add(variable))
						pending.addAll(List.of(variable.getBounds()));
				}
				case WildcardType wildcard -> {
					pending.addAll(List.of(wildcard.getUpperBounds()));
					pending.addAll(List.of(wildcard.getLowerBounds()));
				}
				default -> {
				}
			}
		}
		return false;
	}

	/**
	 * What two {@link #exactKey}s that erase to the same type say together, or null when they
	 * disagree. A raw spelling carries no type arguments and {@link #UNKNOWN_TYPE_KEY} tells nothing,
	 * so each yields to what the other spells, type argument by type argument; two different concrete
	 * arguments at one position contradict each other.
	 */
	@CheckReturnValue
	@Nullable
	private static String mergedKey(@Nonnull String first, @Nonnull String second) {
		if (first.equals(second) || UNKNOWN_TYPE_KEY.equals(second))
			return first;
		if (UNKNOWN_TYPE_KEY.equals(first))
			return second;
		if (first.endsWith("[]") && second.endsWith("[]")) {
			final var component =
					mergedKey(first.substring(0, first.length() - 2), second.substring(0, second.length() - 2));
			return component == null ? null : component + "[]";
		}

		final var firstArguments = ProvenTypes.arguments(first);
		final var secondArguments = ProvenTypes.arguments(second);
		if ((firstArguments != null && !first.endsWith(">")) || (secondArguments != null && !second.endsWith(">")))
			return null;

		final var base = firstArguments == null ? first : first.substring(0, first.indexOf('<'));
		if (!base.equals(secondArguments == null ? second : second.substring(0, second.indexOf('<'))))
			return null;
		if (firstArguments == null)
			return second;
		if (secondArguments == null)
			return first;
		if (firstArguments.size() != secondArguments.size())
			return null;

		final var merged = new StringJoiner(",", "<", ">");
		for (var i = 0; i < firstArguments.size(); ++i) {
			final var argument = mergedKey(firstArguments.get(i), secondArguments.get(i));
			if (argument == null)
				return null;
			merged.add(argument);
		}
		return base + merged;
	}

	/**
	 * {@code clazz.getMethods()}, or empty when a type named in a method descriptor is missing from
	 * the classpath. Loading a class does not resolve its members' descriptor types, so a class that
	 * loaded cleanly still throws here, and an {@code Error} escaping a check aborts the whole
	 * checkstyle run rather than failing one file. Empty is the right answer either way: an absent
	 * descriptor type says nothing about the question being asked.
	 */
	@CheckReturnValue
	@Nonnull
	private static Method[] methodsOf(@Nonnull Class<?> clazz) {
		try {
			return clazz.getMethods();
		}
		catch (LinkageError e) {
			return new Method[0];
		}
	}

	/**
	 * The methods among {@code candidates} named {@code methodName} that a call with
	 * {@code argCount} arguments may select by their descriptor or by their Signature attribute,
	 * each descriptor read at its first candidate, which a caller lists nearest first.
	 */
	@CheckReturnValue
	@Nonnull
	private static Collection<Method> nearestOverloads(
			@Nonnull List<Method> candidates, @Nonnull String methodName, int argCount
	) {
		final var nearest = new LinkedHashMap<List<Class<?>>, Method>();
		for (var method : candidates) {
			if (!method.isBridge() && !method.isSynthetic() && method.getName().equals(methodName)
					&& (acceptsArgCount(method, argCount) || signatureAcceptsArgCount(method, argCount)))
				nearest.putIfAbsent(List.of(method.getParameterTypes()), method);
		}
		return nearest.values();
	}

	/**
	 * Checks whether the method has method-level type variables in its
	 * return type that do NOT appear in any of its parameter types.
	 * Such methods require target type inference from the left-hand side,
	 * meaning {@code var} would lose type information.
	 */
	@CheckReturnValue
	private static boolean needsTargetTypeInference(@Nonnull Method method, int argCount) {
		final var returnTypeVars = new HashSet<String>();
		try {
			collectMethodLevelTypeVars(method.getGenericReturnType(), returnTypeVars);
			if (returnTypeVars.isEmpty())
				return false;

			// a varargs parameter given no variadic argument supplies nothing to infer from,
			// so `List.of()` still needs its target type even though `of(E...)` mentions E
			final var params = method.getGenericParameterTypes();
			final var inferable = method.isVarArgs() && argCount < params.length ? params.length - 1 : params.length;
			for (var i = 0; i < inferable; ++i) {
				final var paramTypeVars = new HashSet<String>();
				collectMethodLevelTypeVars(params[i], paramTypeVars);
				returnTypeVars.removeAll(paramTypeVars);
			}
			return !returnTypeVars.isEmpty();
		}
		catch (IllegalArgumentException | LinkageError | MalformedParameterizedTypeException | StackOverflowError
				| TypeNotPresentException | UnsupportedOperationException e) {
			// a generic signature naming an absent, pathologically nested or over-deep array type
			// cannot show the return needs inference.
			// The bound walks throw it too, so they sit inside the guard rather than after it
			return false;
		}
	}

	/**
	 * Whether widening the argument at {@code index} from {@code concreteFqcn} to {@code valueFqcn}
	 * leaves a call to {@code methodName} on {@code fqcn} binding as it does today. Every overload
	 * that could take the concrete type there must also take the widened one: those are exactly the
	 * candidates the call selects among now, so if any stops accepting, the selection changes or the
	 * call fails to bind at all. {@code "new"} asks about constructors. A protected or package-private
	 * overload, declared on the class or a superclass, is one a call from a subclass or the package
	 * binds to, so it is weighed too, and a class whose declared members cannot all be read answers
	 * no.
	 */
	@CheckReturnValue
	static boolean parameterAcceptsType(
			@Nonnull String fqcn,
			@Nonnull String methodName,
			int argCount,
			int index,
			@Nonnull String concreteFqcn,
			@Nonnull String valueFqcn
	) {
		final var clazz = loadClass(fqcn);
		final var concrete = loadClass(concreteFqcn);
		final var value = loadClass(valueFqcn);
		if (clazz == null || concrete == null || value == null)
			return false;

		final var constructors = "new".equals(methodName);
		final var executables = new ArrayList<Executable>(List.of(executablesOf(clazz, constructors)));
		try {
			if (constructors)
				executables.addAll(List.of(clazz.getDeclaredConstructors()));
			else {
				for (var owner = clazz; owner != null; owner = owner.getSuperclass())
					executables.addAll(List.of(owner.getDeclaredMethods()));
			}
		}
		catch (LinkageError e) {
			// an overload this cannot read may be the one the call binds to
			return false;
		}
		var candidates = 0;
		for (var candidate : executables) {
			if (!constructors && !candidate.getName().equals(methodName))
				continue;

			final var params = candidate.getParameterTypes();
			if (index >= params.length || (params.length != argCount && !candidate.isVarArgs()))
				continue;

			try {
				if (!params[index].isAssignableFrom(concrete))
					continue;
				if (!params[index].isAssignableFrom(value))
					return false;

				++candidates;
			}
			catch (LinkageError e) {
				// an unresolvable parameter type cannot show the call still binds
				return false;
			}
		}
		return candidates > 0;
	}

	/**
	 * The return type {@code candidates}, abstract methods of one signature read through their
	 * {@code signatures}, declare together, or null when no one of them is return-type-substitutable
	 * for all. Throws what {@link #keyErasure} throws. Every candidate whose erasure is assignable to
	 * every other that loaded is return-type-substitutable for all of them (JLS 8.4.5), and their
	 * keys merge ({@link #mergedKey}), so the answer does not depend on the order
	 * {@code getMethods()} lists them in; when none is narrowest, the candidates agree only if they
	 * spell one key. A key that names no loadable type ranks by what its candidate's declaration
	 * erases to instead: it wins when that erasure fits under every return that loads, which proves
	 * the type it names does too, and no loadable key outranks it, since nothing tells how the two
	 * relate. Two such keys spelled differently, or one beside a key whose type is
	 * {@link #UNKNOWN_TYPE_KEY}, give null.
	 *
	 * <p>A {@link #UNKNOWN_TYPE_KEY} return ranks by its Signature's erasure too, which is what
	 * javac reads through a raw target: that erasure is the answer when it fits under every other
	 * return and is narrower than each one spelled otherwise, so {@code T m()} with
	 * {@code T extends Number} beside {@code Object m()} answers {@code Number}. A loaded key of the
	 * same erasure keeps its spelling, and candidates whose returns are all unknown and erase alike
	 * keep the unknown key. Through a wildcard the answer may be wider than the capture javac reads,
	 * and a bound with type arguments ({@code T extends List<String>}) reads raw. Otherwise the
	 * narrowest return that loads answers only when it fits beside every unknown one as
	 * {@link #admitsNarrowest} reads them at {@code clazz}, by the bounds of the type variables
	 * {@code clazz} declares, so a forged half returning {@code T extends Number} reached through an
	 * unbounded {@code D<T>} beside {@code String m()} gives null, as javac refuses that diamond.
	 */
	@CheckReturnValue
	@Nullable
	private static String rankedReturn(
			@Nonnull Class<?> clazz,
			@Nonnull List<Method> candidates,
			@Nonnull List<ExactMethod> signatures,
			@Nullable List<String> typeArguments
	) {
		final var erasures = new ArrayList<Class<?>>();
		final var loaded = new HashSet<Class<?>>();
		for (var signature : signatures) {
			final var erasure = keyErasure(signature.returnType());
			erasures.add(erasure);
			if (erasure != null)
				loaded.add(erasure);
		}

		String unloadable = null;
		var unknown = false;
		for (var i = 0; i < signatures.size(); ++i) {
			final var key = signatures.get(i).returnType();
			if (erasures.get(i) != null)
				continue;

			if (UNKNOWN_TYPE_KEY.equals(ProvenTypes.base(key)))
				unknown = true;
			else if (unloadable == null)
				unloadable = key;
			else if (!unloadable.equals(key))
				return null;
		}
		if (unloadable != null) {
			if (unknown)
				return null;

			final var tried = new HashSet<Class<?>>();
			for (var i = 0; i < signatures.size(); ++i) {
				final var declared = candidates.get(i).getReturnType();
				if (erasures.get(i) == null && tried.add(declared) && fitsUnder(declared, loaded))
					return unloadable;
			}
			return null;
		}

		final var bounds = new HashSet<Class<?>>();
		Class<?> bound = null;
		for (var i = 0; i < signatures.size(); ++i) {
			if (erasures.get(i) != null)
				continue;

			final var declared = erasureOf(candidates.get(i).getGenericReturnType());
			bounds.add(declared);
			if (bound == null || bound.isAssignableFrom(declared))
				bound = declared;
		}
		if (bound != null && !loaded.contains(bound) && (!loaded.isEmpty() || bounds.size() > 1)
				&& fitsUnder(bound, loaded) && fitsUnder(bound, bounds))
			return exactKey(bound, Map.of());

		Class<?> narrowest = null;
		for (var erasure : loaded) {
			if (narrowest == null || narrowest.isAssignableFrom(erasure))
				narrowest = erasure;
		}
		final var fits = narrowest != null && fitsUnder(narrowest, loaded);
		String returnType = null;
		for (var i = 0; i < signatures.size(); ++i) {
			if (!fits || erasures.get(i) != narrowest)
				continue;

			final var key = signatures.get(i).returnType();
			returnType = returnType == null ? key : mergedKey(returnType, key);
			if (returnType == null)
				return null;

			returnType = withinKeyCap(returnType);
		}
		if (returnType != null) {
			return admitsNarrowest(clazz, candidates, erasures, narrowest, memberBindings(clazz, clazz, typeArguments))
					? returnType
					: null;
		}

		final var only = signatures.getFirst().returnType();
		for (var signature : signatures) {
			if (!signature.returnType().equals(only))
				return null;
		}
		return only;
	}

	/**
	 * Whether the path {@link #exactSupertypeBindings} walks from {@code current} up to
	 * {@code target} passes through a raw use of a generic type, which erases the members of every
	 * generic type above it (JLS 4.8), even one an {@code extends} clause further up binds. False
	 * for a {@code target} whose members a raw use leaves alone ({@link #readsRaw}).
	 */
	@CheckReturnValue
	private static boolean reachedRaw(@Nonnull Class<?> current, @Nonnull Class<?> target) {
		if (current == target || !readsRaw(target))
			return false;

		final var supertypes = new ArrayList<Type>(List.of(current.getGenericInterfaces()));
		if (current.getGenericSuperclass() != null)
			supertypes.add(current.getGenericSuperclass());
		for (var supertype : supertypes) {
			final var raw = erasureOf(supertype);
			if (target.isAssignableFrom(raw) && isDescriptorSupertype(raw, current)) {
				return supertype instanceof Class<?> clazz && clazz.getTypeParameters().length > 0
						|| reachedRaw(raw, target);
			}
		}
		return false;
	}

	/** Whether {@code from} is {@code to} or bounded by it through a chain of type variable bounds, {@code visited} cutting a cycle a forged Signature can spell. */
	@CheckReturnValue
	private static boolean reaches(
			@Nonnull TypeVariable<?> from, @Nonnull TypeVariable<?> to, @Nonnull Set<TypeVariable<?>> visited
	) {
		if (from.equals(to))
			return true;
		if (!visited.add(from))
			return false;

		for (var bound : from.getBounds()) {
			if (bound instanceof TypeVariable<?> next && reaches(next, to, visited))
				return true;
		}
		return false;
	}

	/**
	 * Whether javac reads {@code method} as variable arity: its descriptor carries the varargs flag
	 * and the last parameter its Signature attribute lists is an array.
	 */
	@CheckReturnValue
	private static boolean readsAsVarargs(@Nonnull Method method) {
		final var parameters = method.getGenericParameterTypes();
		return method.isVarArgs() && parameters.length > 0 && erasureOf(parameters[parameters.length - 1]).isArray();
	}

	/**
	 * Whether {@code fqcn} loads and its public constructors (with {@code constructors}) or methods
	 * can be read, so finding no overload among them ({@link #findCharsetParameter}) is an answer
	 * rather than a gap: {@link #executablesOf} folds an unreadable descriptor type into none.
	 */
	@CheckReturnValue
	static boolean readsExecutables(@Nonnull String fqcn, boolean constructors) {
		final var clazz = loadClass(fqcn);
		if (clazz == null)
			return false;

		try {
			if (constructors)
				clazz.getConstructors();
			else
				clazz.getMethods();
			return true;
		}
		catch (LinkageError e) {
			return false;
		}
	}

	/**
	 * Whether a raw use erases the instance members {@code clazz} declares (JLS 4.8): only those of a
	 * generic class, or of an inner class of one, whose types can name a type variable.
	 */
	@CheckReturnValue
	private static boolean readsRaw(@Nonnull Class<?> clazz) {
		return clazz.getTypeParameters().length > 0 || isInnerClassOfGeneric(clazz);
	}

	/**
	 * Resolves an FQN to a {@link Class} accounting for inner-class names that
	 * use {@code .} in source but {@code $} in JVM form. Null when an attempt overflowed the
	 * stack ({@link #tryLoadClass}), so the answer is not known.
	 */
	@Nullable
	private static Optional<Class<?>> resolveAndLoad(@Nonnull String fqcn, @Nonnull ClassLoader loader) {
		final var heuristic = applyJavaNamingHeuristic(fqcn);
		if (!heuristic.equals(fqcn)) {
			final var loaded = tryLoadClass(heuristic, loader);
			if (loaded == null || loaded.isPresent())
				return loaded;
		}

		var name = fqcn;
		for (var attempt = 0; attempt <= MAX_INNER_CLASS_DEPTH; ++attempt) {
			final var loaded = tryLoadClass(name, loader);
			if (loaded == null || loaded.isPresent())
				return loaded;
			final var lastDot = name.lastIndexOf('.');
			if (lastDot < 0 || !JavaNaming.looksLikeType(name, lastDot + 1))
				return Optional.empty();
			name = name.substring(0, lastDot) + '$' + name.substring(lastDot + 1);
		}
		return Optional.empty();
	}

	/**
	 * Resolves a simple class name to a fully qualified class name using
	 * the provided imports, package name, and java.lang fallback.
	 *
	 * @return the FQCN, or {@code null} if it cannot be resolved
	 */
	@CheckReturnValue
	@Nullable
	public static String resolveClassName(
			@Nonnull String simpleName, @Nullable String packageName, @Nonnull Set<String> imports
	) {
		if (simpleName.isEmpty())
			return null;

		// arrays don't have method overloads our checks care about, and JVM array
		// notation differs from Java's (`[Ljava.lang.String;` vs `String[]`),
		// so reject them early instead of letting Class.forName fail.
		if (simpleName.endsWith("]"))
			return null;

		if (simpleName.contains("."))
			return simpleName;

		for (var imp : imports) {
			if (imp.endsWith("." + simpleName))
				return imp;
		}

		// a type in the current package outranks any import-on-demand (JLS 6.5.5), so it is tried
		// before the wildcards rather than after them
		if (packageName != null) {
			final var candidate = packageName + "." + simpleName;
			if (loadClass(candidate) != null)
				return candidate;
		}

		// sorted so two wildcards offering the same simple name resolve the same way every run;
		// that input is a compile error either way, but an arbitrary answer is not worth having
		for (var imp : new TreeSet<>(imports)) {
			if (imp.endsWith(".*")) {
				final var candidate = imp.substring(0, imp.length() - 1) + simpleName;
				if (loadClass(candidate) != null)
					return candidate;
			}
		}

		final var candidate = JavaLangClasses.PACKAGE_PREFIX + simpleName;
		if (loadClass(candidate) != null)
			return candidate;

		return null;
	}

	/**
	 * Whether every public method of {@code fqcn} named {@code methodName} that takes
	 * {@code argCount} arguments returns a type written without type variables or type arguments,
	 * so a call's type does not depend on what it is passed: {@code String.valueOf} does, while
	 * {@code Objects.requireNonNull} and {@code List.of} return a type the call infers. False when
	 * the class cannot be read or has no such method.
	 */
	@CheckReturnValue
	static boolean returnsPlainType(@Nonnull String fqcn, @Nonnull String methodName, int argCount) {
		final var clazz = loadClass(fqcn);
		if (clazz == null)
			return false;

		var found = false;
		for (var method : methodsOf(clazz)) {
			if (method.isBridge() || method.isSynthetic() || !method.getName().equals(methodName)
					|| !acceptsArgCount(method, argCount))
				continue;
			if (!(method.getGenericReturnType() instanceof Class<?>))
				return false;
			found = true;
		}
		return found;
	}

	/**
	 * Whether every overload a call of {@code methodName} with {@code argCount} arguments could
	 * select on {@code concreteFqcn} also exists on {@code ifaceFqcn} with the same erased parameter
	 * types AND the same erased return type. Both halves matter: an overload the interface lacks
	 * makes the call stop binding, and a covariant override changes what it yields, so
	 * {@code ConcurrentHashMap.keySet()} hands back a {@code KeySetView} where {@code Map.keySet()}
	 * hands back a {@code Set} and whatever stored the result stops compiling.
	 *
	 * <p>Matched per overload rather than by collapsing the whole name and arity into one answer,
	 * so a concrete type declaring {@code remove(int)} beside {@code remove(Object)} is decided
	 * pairwise instead of the two poisoning each other. A static method the call could select on
	 * {@code concreteFqcn} answers false, since javac calls one through an instance receiver and no
	 * call through {@code ifaceFqcn} reaches it, and a static method on {@code ifaceFqcn} never
	 * matches.
	 */
	@CheckReturnValue
	static boolean returnsTheSameType(
			@Nonnull String concreteFqcn,
			@Nonnull String ifaceFqcn,
			@Nonnull String methodName,
			int argCount
	) {
		final var concrete = loadClass(concreteFqcn);
		final var iface = loadClass(ifaceFqcn);
		if (concrete == null || iface == null)
			return false;

		final var ifaceMethods = methodsOf(iface);
		var matched = 0;
		for (var candidate : methodsOf(concrete)) {
			if (!selectableAt(candidate, methodName, argCount))
				continue;

			if (Modifier.isStatic(candidate.getModifiers()))
				return false;

			var found = false;
			for (var declared : ifaceMethods) {
				if (Modifier.isStatic(declared.getModifiers()) || !selectableAt(declared, methodName, argCount)
						|| !sameErasedOverload(declared, candidate))
					continue;

				if (!declared.getReturnType().equals(candidate.getReturnType()))
					return false;

				found = true;
				break;
			}
			if (!found)
				return false;

			++matched;
		}
		return matched > 0;
	}

	/**
	 * The abstract methods {@code clazz} leaves for an implementation to write. A method
	 * {@link Object} already declares is not one: a functional interface may restate {@code equals}
	 * or {@code toString} abstractly (JLS 9.8) and an instance still inherits those, so an
	 * implementation never writes them. The match reads the Signature attribute's erasures as javac
	 * does, so a stale one listing {@code toString()} on a descriptor of {@code toString(Object)}
	 * names {@link Object}'s method.
	 *
	 * <p>An abstract bridge does count. javac writes the bridge a narrowing subinterface needs as a
	 * {@code default} method, but other compilers spell it abstractly, and javac then reads those
	 * class files as having multiple non-overriding abstract methods and refuses a lambda for them. A
	 * synthetic method that is no bridge counts for the same reason, which is the shape r8 writes.
	 *
	 * <p>An annotation type has none either. It is an interface, and the three {@link Object}
	 * methods {@link java.lang.annotation.Annotation} declares are skipped above, so its implicit
	 * {@code annotationType()} would otherwise be left standing as its one abstract method; no lambda
	 * may target an annotation type (JLS 15.27.3). A sealed interface has none for the same reason:
	 * javac refuses a lambda for one however few abstract methods it leaves.
	 */
	@CheckReturnValue
	@Nonnull
	private static List<Method> samCandidates(@Nonnull Class<?> clazz) {
		if (clazz.isAnnotation() || clazz.isSealed())
			return List.of();

		final var candidates = new ArrayList<Method>();
		for (var method : methodsOf(clazz)) {
			if (!Modifier.isAbstract(method.getModifiers()))
				continue;
			try {
				Object.class.getMethod(method.getName(), signatureErasures(method));
				continue;
			}
			catch (NoSuchMethodException ignored) {
			}
			candidates.add(method);
		}
		return candidates;
	}

	/**
	 * Whether {@code declared} and {@code candidate} are the same overload once the receiver widens.
	 * Positions are compared by assignability rather than identity because a bounded type variable
	 * erases more narrowly on the concrete type than on the interface: {@code EnumMap.put} erases to
	 * {@code put(Enum, Object)} where {@code Map.put} erases to {@code put(Object, Object)}, and
	 * those are still the one overload a call selects.
	 */
	@CheckReturnValue
	private static boolean sameErasedOverload(@Nonnull Method declared, @Nonnull Method candidate) {
		final var declaredParams = declared.getParameterTypes();
		final var candidateParams = candidate.getParameterTypes();
		if (declaredParams.length != candidateParams.length)
			return false;

		for (var i = 0; i < declaredParams.length; ++i) {
			if (!declaredParams[i].isAssignableFrom(candidateParams[i]))
				return false;
		}
		return true;
	}

	/** {@code type} read through {@code bindings}, what a subtype binds its declaring class's type variables to ({@link #supertypeBindings}). */
	@CheckReturnValue
	@Nonnull
	private static SamReturn samReturn(@Nonnull Type type, @Nonnull Map<TypeVariable<?>, SamReturn> bindings) {
		if (type instanceof GenericArrayType array) {
			final var inner = samReturn(array.getGenericComponentType(), bindings);
			return new SamReturn(inner.component(), inner.dimensions() + 1);
		}
		return type instanceof TypeVariable<?> variable && bindings.containsKey(variable)
				? bindings.get(variable)
				: new SamReturn(type, 0);
	}

	/**
	 * Whether {@code samReturn} is a subtype of {@code erasure} whatever the type variables
	 * {@code keys} leaves unbound stand for. A dimension {@code erasure} lacks takes it only when
	 * every reference array does.
	 */
	@CheckReturnValue
	private static boolean samReturnFitsUnder(
			@Nonnull SamReturn samReturn,
			@Nonnull Class<?> erasure,
			@Nonnull Map<TypeVariable<?>, String> keys
	) {
		var target = erasure;
		for (var i = 0; i < samReturn.dimensions(); ++i) {
			if (!target.isArray())
				return target.isAssignableFrom(Object[].class);

			target = target.getComponentType();
		}
		return typeFitsUnder(samReturn.component(), target, keys, new HashSet<>());
	}

	/**
	 * Whether {@code erasure} is a subtype of {@code samReturn} whatever the type variables
	 * {@code keys} leaves unbound stand for. A type whose key cannot be told, a member type of a
	 * parameterized owner, takes it by erasure; a type variable only when it bounds another bound to
	 * a supertype of {@code erasure}.
	 */
	@CheckReturnValue
	private static boolean samReturnTakes(
			@Nonnull SamReturn samReturn,
			@Nonnull Class<?> erasure,
			@Nonnull Map<TypeVariable<?>, String> keys
	) {
		var source = erasure;
		for (var i = 0; i < samReturn.dimensions(); ++i) {
			if (!source.isArray())
				return false;

			source = source.getComponentType();
		}
		if (samReturn.component() instanceof Class<?> || samReturn.component() instanceof ParameterizedType)
			return erasureOf(samReturn.component()).isAssignableFrom(source);
		if (!(samReturn.component() instanceof TypeVariable<?> variable))
			return false;

		for (var entry : keys.entrySet()) {
			final var bound = keyErasure(entry.getValue());
			if (bound != null && bound.isAssignableFrom(source) && reaches(entry.getKey(), variable, new HashSet<>()))
				return true;
		}
		return false;
	}

	/** Whether {@code lower} is {@code upper}, or its type variable is bounded by {@code upper}'s through a chain of bounds. */
	@CheckReturnValue
	private static boolean samReturnUnder(@Nonnull SamReturn lower, @Nonnull SamReturn upper) {
		return lower.equals(upper) || lower.dimensions() == upper.dimensions()
				&& lower.component() instanceof TypeVariable<?> from
				&& upper.component() instanceof TypeVariable<?> to
				&& reaches(from, to, new HashSet<>());
	}

	/**
	 * Whether code in {@code fromPackage} (null for the default package) sees a field named
	 * {@code fieldName} that {@code fqcn} has, so that the name reads as that field. By inheritance
	 * ({@code staticImport} false): a public field of the class, its superclasses or interfaces, a
	 * protected one of a superclass, or a package-private one declared in {@code fromPackage}. Through
	 * a static on-demand import of the class: its static fields only, public ones or ones declared in
	 * {@code fromPackage}, since a protected one of another package is not accessible there. Never a
	 * private one. Null when the class does not load or its fields cannot be read.
	 */
	@CheckReturnValue
	@Nullable
	static Boolean seesField(
			@Nonnull String fqcn, @Nonnull String fieldName, @Nullable String fromPackage, boolean staticImport
	) {
		final var clazz = loadClass(fqcn);
		if (clazz == null)
			return null;

		final var caller = Caller.in(fromPackage);
		try {
			for (var field : clazz.getFields()) {
				if (field.getName().equals(fieldName) && (!staticImport || Modifier.isStatic(field.getModifiers())))
					return true;
			}
			for (var owner = clazz; owner != null; owner = owner.getSuperclass()) {
				for (var field : owner.getDeclaredFields()) {
					final var modifiers = field.getModifiers();
					if (!field.getName().equals(fieldName) || Modifier.isPrivate(modifiers)
							|| staticImport && !Modifier.isStatic(modifiers))
						continue;
					if (caller.inPackageOf(owner) || !staticImport && Modifier.isProtected(modifiers))
						return true;
				}
			}
			return false;
		}
		catch (LinkageError e) {
			return null;
		}
	}

	/**
	 * Whether a single static import of {@code methodName} from {@code fqcn}, written in
	 * {@code fromPackage} (null for the default package), brings in a static method. javac then hides
	 * every method of that name a static on-demand import brings in, whatever its signature. Only a
	 * member counts: one {@code fqcn} or a superclass declares, never an interface's static method
	 * {@code fqcn} only implements (JLS 8.4.8). It must also be accessible: a public one, or one
	 * declared in {@code fromPackage}, since a package-private or protected method of another package
	 * is not. Null when the class does not load or its methods cannot be read.
	 */
	@CheckReturnValue
	@Nullable
	static Boolean seesStaticMethod(@Nonnull String fqcn, @Nonnull String methodName, @Nullable String fromPackage) {
		final var clazz = loadClass(fqcn);
		if (clazz == null || hasUnreadableMembers(fqcn) || declaredMethodsUnreadable(clazz))
			return null;

		for (var method : callableMethods(clazz, true, false, Caller.in(fromPackage))) {
			if (method.getName().equals(methodName))
				return true;
		}
		return false;
	}

	/**
	 * Whether {@code method} is one a call of {@code methodName} with {@code argCount} arguments
	 * could bind to. javac never resolves a call to a synthetic method, which is what a bridge it
	 * writes also is, but does resolve one to a bridge that is not synthetic, and to a class's
	 * static method through an instance receiver.
	 */
	@CheckReturnValue
	private static boolean selectableAt(@Nonnull Method method, @Nonnull String methodName, int argCount) {
		return !method.isSynthetic() && method.getName().equals(methodName) && acceptsArgCount(method, argCount);
	}

	/**
	 * The one method {@code candidates}, two or more abstract methods of {@code clazz}, describe
	 * together, read through a receiver written with {@code typeArguments}, or null when they are
	 * not one method. Throws what reading a generic signature throws,
	 * {@link OversizedKeyException} past the key cap, {@link StackOverflowError} when loading a
	 * return key overflowed, and {@link UnsupportedOperationException} for a return key no array
	 * type can carry ({@link #keyErasure}).
	 *
	 * <p>The candidates are judged on the declaration ({@link #declaredSignature}), each of
	 * {@code clazz}'s own type variables bound to a distinct {@link #OPAQUE_TYPE_KEY}, never on the
	 * use site: javac refuses a lambda for {@code K<T> extends Sink<T>, StringSink} even where it is
	 * written {@code K<String>}, and for {@code m(T)} beside {@code m(U extends Number)}. A type
	 * variable an {@code extends} clause binds is substituted, so {@code void m(T)} inherited through
	 * {@code A<String>} is the same method as {@code void m(String)}. They are one method when one
	 * candidate's signature is a subsignature of every other's and each pair is one a subsignature
	 * of the other (JLS 8.4.2, 9.9): {@code m(List)} beside {@code m(List<String>)} is, beside
	 * {@code m(List<String>)} and {@code m(List<Integer>)} is not, and {@code m(Object)} beside
	 * {@code m(T)} is not either, as javac never erases a class type variable to make one. A
	 * candidate declaring its own type parameters refuses the whole interface, as JLS 15.27.3 gives a
	 * lambda no way to declare them. Since a subsignature erases to the same signature as the other,
	 * candidates that pair up this way spell at most two signatures, one the other's erasure, so a
	 * third refuses at once.
	 *
	 * <p>The parameters are the subsignature candidate's, read through {@code typeArguments}. Its
	 * return is ranked against the candidates spelling its signature ({@link #rankedReturn}), and
	 * must erase to a subtype of every other candidate's erased return, as javac requires only of
	 * a candidate whose signature differs; where either erasure cannot be told, as for a return
	 * through a raw or wildcarded {@code T}, the answer is null, although javac may accept: the
	 * key cannot tell a raw target from a wildcard capture whose bound is narrower than the
	 * declaring interface's. Ranking also refuses some folds javac accepts: {@code Gone}
	 * bound to {@code T extends Number} where the half returning {@code T} is declared by an
	 * unbounded {@code Box<T>}, an array component bound only at the use site, and a type variable
	 * whose declared erasure is its first bound while another half returns a later one. The answer
	 * is varargs when any candidate is, since a lambda for it implements every one.
	 */
	@CheckReturnValue
	@Nullable
	private static ExactMethod selectSam(
			@Nonnull Class<?> clazz,
			@Nonnull List<Method> candidates,
			@Nullable List<String> typeArguments
	) {
		final var opaque = new HashMap<TypeVariable<?>, String>();
		final var typeParameters = clazz.getTypeParameters();
		for (var i = 0; i < typeParameters.length; ++i)
			opaque.put(typeParameters[i], OPAQUE_TYPE_KEY + i);

		final var first = candidates.getFirst();
		final var declared = new ArrayList<List<String>>();
		final var lastIndexes = new LinkedHashMap<List<String>, Integer>();
		for (var i = 0; i < candidates.size(); ++i) {
			final var candidate = candidates.get(i);
			if (!candidate.getName().equals(first.getName()) || candidate.getTypeParameters().length > 0)
				return null;

			final var own = declaredSignature(clazz, candidate, opaque);
			if (own == null)
				return null;

			declared.add(own);
			lastIndexes.put(own, i);
			if (lastIndexes.size() > 2)
				return null;
		}

		final int subsignature;
		final var earlier = lastIndexes.firstEntry();
		final var later = lastIndexes.lastEntry();
		if (lastIndexes.size() == 1 || earlier.getKey().equals(erasedSignature(later.getKey())))
			subsignature = earlier.getValue();
		else if (later.getKey().equals(erasedSignature(earlier.getKey())))
			subsignature = later.getValue();
		else
			return null;

		final var signatures = new ArrayList<ExactMethod>();
		var varargs = false;
		for (var candidate : candidates) {
			final var signature = exactSignature(clazz, candidate, typeArguments);
			signatures.add(signature);
			varargs = varargs || signature.varargs();
		}

		final var ranked = new ArrayList<Method>();
		final var rankedSignatures = new ArrayList<ExactMethod>();
		final var others = new ArrayList<ExactMethod>();
		for (var i = 0; i < candidates.size(); ++i) {
			if (declared.get(i).equals(declared.get(subsignature))) {
				ranked.add(candidates.get(i));
				rankedSignatures.add(signatures.get(i));
			}
			else
				others.add(signatures.get(i));
		}

		final var returnType = rankedReturn(clazz, ranked, rankedSignatures, typeArguments);
		if (returnType == null)
			return null;

		final var erasure = keyErasure(returnType);
		for (var other : others) {
			final var otherErasure = keyErasure(other.returnType());
			if (erasure == null || otherErasure == null || !otherErasure.isAssignableFrom(erasure))
				return null;
		}
		return new ExactMethod(signatures.get(subsignature).parameters(), returnType, varargs);
	}

	/** Whether a call of {@code argCount} arguments fits {@code method} as javac reads it, by its Signature attribute ({@link #readsAsVarargs}). */
	@CheckReturnValue
	private static boolean signatureAcceptsArgCount(@Nonnull Method method, int argCount) {
		final var declared = method.getGenericParameterTypes().length;
		return readsAsVarargs(method) ? argCount >= declared - 1 : argCount == declared;
	}

	/**
	 * The erasures of the parameters {@code method}'s Signature attribute lists, which javac reads
	 * where a stale one disagrees with the descriptor's.
	 */
	@CheckReturnValue
	@Nonnull
	private static Class<?>[] signatureErasures(@Nonnull Method method) {
		final var parameters = method.getGenericParameterTypes();
		final var erasures = new Class<?>[parameters.length];
		for (var i = 0; i < parameters.length; ++i)
			erasures[i] = erasureOf(parameters[i]);
		return erasures;
	}

	/**
	 * The type arguments the class {@code fqcn}, written with {@code typeArguments}, passes to its
	 * supertype {@code targetFqcn}, as {@link #exactMethods} keys in the order the target declares
	 * its type parameters. Null when either class does not load or its signature cannot be read,
	 * when {@code fqcn} is no subtype of the target, and when the way to it is raw (JLS 4.8):
	 * {@code fqcn} itself read raw, or a raw supertype on the way ({@link #reachedRaw}).
	 */
	@CheckReturnValue
	@Nullable
	static List<String> supertypeArguments(
			@Nonnull String fqcn, @Nullable List<String> typeArguments, @Nonnull String targetFqcn
	) {
		final var clazz = loadClass(fqcn);
		final var target = loadClass(targetFqcn);
		try {
			if (clazz == null || target == null || !target.isAssignableFrom(clazz))
				return null;
			if (typeArguments == null && readsRaw(clazz) || reachedRaw(clazz, target))
				return null;

			final var bindings = memberBindings(clazz, target, typeArguments);
			final var arguments = new ArrayList<String>();
			for (var parameter : target.getTypeParameters())
				arguments.add(exactKey(parameter, bindings));
			return arguments;
		}
		catch (IllegalArgumentException | LinkageError | MalformedParameterizedTypeException | OversizedKeyException
				| StackOverflowError | TypeNotPresentException | UnsupportedOperationException e) {
			return null;
		}
	}

	/**
	 * What {@code target}'s type parameters are bound to, seen from {@code current}, a subtype of it
	 * whose own are bound by {@code bindings}: each supertype on the way passes its type arguments
	 * down, each read by {@code read} against what the subtype passing it binds, and a raw one binds
	 * nothing. Null when no supertype of {@code current} leads to {@code target}.
	 */
	@CheckReturnValue
	@Nullable
	private static <V> Map<TypeVariable<?>, V> supertypeBindings(
			@Nonnull Class<?> current,
			@Nonnull Class<?> target,
			@Nonnull Map<TypeVariable<?>, V> bindings,
			@Nonnull BiFunction<Type, Map<TypeVariable<?>, V>, V> read
	) {
		if (current == target)
			return bindings;

		final var supertypes = new ArrayList<Type>(List.of(current.getGenericInterfaces()));
		if (current.getGenericSuperclass() != null)
			supertypes.add(current.getGenericSuperclass());
		for (var supertype : supertypes) {
			final var raw = erasureOf(supertype);
			if (!target.isAssignableFrom(raw) || !isDescriptorSupertype(raw, current))
				continue;

			final var next = new HashMap<TypeVariable<?>, V>();
			if (supertype instanceof ParameterizedType parameterized) {
				final var parameters = raw.getTypeParameters();
				final var arguments = parameterized.getActualTypeArguments();
				for (var i = 0; i < parameters.length && i < arguments.length; ++i)
					next.put(parameters[i], read.apply(arguments[i], bindings));
			}
			return supertypeBindings(raw, target, next, read);
		}
		return null;
	}

	/**
	 * The class {@code name} loads as from {@code loader}, empty when it does not, or null when the
	 * attempt overflowed the stack, which says nothing about the name. A boot classpath class in a
	 * package only the JDK may define ({@code java.*}) throws {@link SecurityException}, and does not
	 * load either.
	 */
	@CheckReturnValue
	@Nullable
	private static Optional<Class<?>> tryLoadClass(@Nonnull String name, @Nonnull ClassLoader loader) {
		classForNameCallCount.incrementAndGet();
		try {
			return Optional.of(Class.forName(name, false, loader));
		}
		catch (ClassNotFoundException | LinkageError | SecurityException e) {
			return Optional.empty();
		}
		catch (StackOverflowError e) {
			return null;
		}
	}

	/**
	 * Whether {@code type} is a subtype of {@code erasure} whatever the type variables {@code keys}
	 * leaves unbound stand for: a type by its erasure, a type variable by what {@code keys} binds it
	 * to or by any of its bounds, {@code visited} cutting a cycle a forged Signature can spell.
	 */
	@CheckReturnValue
	private static boolean typeFitsUnder(
			@Nonnull Type type,
			@Nonnull Class<?> erasure,
			@Nonnull Map<TypeVariable<?>, String> keys,
			@Nonnull Set<TypeVariable<?>> visited
	) {
		if (type instanceof Class<?> || type instanceof ParameterizedType)
			return erasure.isAssignableFrom(erasureOf(type));
		if (!(type instanceof TypeVariable<?> variable) || !visited.add(variable))
			return false;

		final var key = keys.get(variable);
		final var bound = key == null ? null : keyErasure(key);
		if (bound != null && erasure.isAssignableFrom(bound))
			return true;

		for (var declared : variable.getBounds()) {
			if (typeFitsUnder(declared, erasure, keys, visited))
				return true;
		}
		return false;
	}

	@CheckReturnValue
	@Nonnull
	private static String withinKeyCap(@Nonnull String key) {
		if (key.length() > ProvenTypes.MAX_KEY_LENGTH)
			throw OversizedKeyException.INSTANCE;
		return key;
	}

	private ReflectionUtil() {
	}
}