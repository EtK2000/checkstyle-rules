package com.etk2000.checkstyle;

/**
 * Where an API a check suggests first exists: the Android API level, and the Java release
 * ({@code javac --release}) it was added in.
 */
record ApiLevel(int minSdk, int javaRelease) {}