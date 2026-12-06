package com.etk2000.checkstyle;

import com.etk2000.checkstyle.testhelpers.ClasspathBoxSam;

/** Probe whose class Signature the test forges to list the interface itself ahead of its real supertype. */
public interface InputSelfListingApi extends ClasspathBoxSam<String> {}