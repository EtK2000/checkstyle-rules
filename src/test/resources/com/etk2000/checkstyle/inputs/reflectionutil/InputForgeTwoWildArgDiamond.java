package com.etk2000.checkstyle;

import java.util.List;

/** {@link InputForgeDiamond} binding both halves' type variables, to lists bounded the two ways. */
public interface InputForgeTwoWildArgDiamond extends InputForgeTwoWildArgHalf<List<? extends Number>>, InputForgeGenericOther<List<? super Integer>> {}