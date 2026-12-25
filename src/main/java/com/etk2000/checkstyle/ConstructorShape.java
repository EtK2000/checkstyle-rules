package com.etk2000.checkstyle;

import java.util.List;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

/**
 * A constructor as a diamond's inference reads it: the {@link ProvenTypes} key of each parameter's
 * erasure in order, {@link ReflectionUtil#UNKNOWN_TYPE_KEY} where it cannot be read, whether a
 * parameter type mentions a type variable of the class it constructs, which lets an argument pin
 * that variable, and whether it takes a variable number of arguments.
 */
record ConstructorShape(@Nonnull List<String> parameters, boolean mentionsTypeVariable, boolean varargs) {
	/**
	 * Whether a call with arguments of the types {@code argumentKeys} may select this fixed-arity
	 * constructor ({@link ReflectionUtil#argumentMayApply}). A null key is an argument whose type is
	 * not proven, which may take any parameter.
	 */
	@CheckReturnValue
	boolean mayTake(@Nonnull List<String> argumentKeys) {
		if (argumentKeys.size() != parameters.size())
			return false;

		for (var i = 0; i < parameters.size(); ++i) {
			final var argument = argumentKeys.get(i);
			if (argument != null && !ReflectionUtil.argumentMayApply(parameters.get(i), argument))
				return false;
		}
		return true;
	}
}