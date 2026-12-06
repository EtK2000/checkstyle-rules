package com.etk2000.checkstyle;

import java.util.List;

public interface InputWildVarPickForge<T> {
	String pick(List<? extends T> values);
}