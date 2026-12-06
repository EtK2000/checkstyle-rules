package com.etk2000.checkstyle;

import java.util.List;

/** {@link InputForgeDiamond} binding its first half's type variable to a wildcard-bounded list. */
public interface InputForgeWildArgDiamond extends InputForgeWildArgHalf<List<? extends Number>>, InputForgeOther {}