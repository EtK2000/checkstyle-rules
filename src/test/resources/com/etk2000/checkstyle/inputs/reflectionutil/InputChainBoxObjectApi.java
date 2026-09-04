package com.etk2000.checkstyle;

import com.etk2000.checkstyle.testhelpers.ClasspathBoxSam;
import com.etk2000.checkstyle.testhelpers.ClasspathObjectSam;
import com.etk2000.checkstyle.testhelpers.ClasspathSecondBoxSam;

public interface InputChainBoxObjectApi<T extends U, U> extends ClasspathBoxSam<T>, ClasspathSecondBoxSam<U>, ClasspathObjectSam {}