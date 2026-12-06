package com.etk2000.checkstyle;

import java.lang.reflect.Type;

import javax.annotation.Nonnull;

/**
 * A functional interface candidate's return type read at the interface itself: what it names once
 * every supertype's type arguments are followed down, either a type variable of the interface or a
 * type, and the array dimensions wrapped around that on the way.
 */
record SamReturn(@Nonnull Type component, int dimensions) {}