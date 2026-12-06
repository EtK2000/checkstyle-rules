package com.etk2000.checkstyle;

/**
 * Template for a forged diamond: the test renames both supertypes to the two halves it forged and
 * this type to one name per variant, as a class name can only be defined once per JVM.
 */
public interface InputForgeDiamond extends InputForgeHalf, InputForgeOther {}