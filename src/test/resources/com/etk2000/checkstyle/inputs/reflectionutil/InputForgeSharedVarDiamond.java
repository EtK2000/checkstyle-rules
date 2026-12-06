package com.etk2000.checkstyle;

/** {@link InputForgeDiamond} passing its own type variable to both halves. */
public interface InputForgeSharedVarDiamond<T> extends InputForgeSharedVarHalf<T>, InputForgeGenericOther<T> {}