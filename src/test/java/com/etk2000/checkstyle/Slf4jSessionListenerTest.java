package com.etk2000.checkstyle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.platform.launcher.LauncherSessionListener;
import org.slf4j.spi.SLF4JServiceProvider;

import java.util.List;
import java.util.ServiceLoader;
import java.util.ServiceLoader.Provider;

public class Slf4jSessionListenerTest {
	@Test
	public void testGradlesProviderIsTheOnlySlf4jProvider() {
		assertEquals(
				List.of("org.gradle.internal.logging.slf4j.StaticLoggerProvider"),
				ServiceLoader.load(SLF4JServiceProvider.class).stream().map(provider ->
						provider.type().getName()
				).toList()
		);
	}

	@Test
	public void testListenerIsRegisteredWithTheLauncher() {
		assertTrue(
				ServiceLoader.load(LauncherSessionListener.class).stream().map(Provider::type).anyMatch(
						Slf4jSessionListener.class::equals
				)
		);
	}
}