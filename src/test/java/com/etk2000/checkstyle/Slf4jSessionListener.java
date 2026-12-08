package com.etk2000.checkstyle;

import org.junit.platform.launcher.LauncherSession;
import org.junit.platform.launcher.LauncherSessionListener;
import org.slf4j.LoggerFactory;

import javax.annotation.Nonnull;

/**
 * Starts SLF4J once, before any test runs. Otherwise the first {@code new Checker()} starts it
 * through commons-logging on whichever test thread gets there first, and while that start runs SLF4J
 * hands every other thread a substitute logger. Gradle's {@code Logging.getLogger} casts that to its
 * own logger type, so a {@code ProjectBuilder} first built in the window fails for the rest of the
 * run.
 */
public class Slf4jSessionListener implements LauncherSessionListener {
	@Override
	public void launcherSessionOpened(@Nonnull LauncherSession session) {
		LoggerFactory.getILoggerFactory();
	}
}